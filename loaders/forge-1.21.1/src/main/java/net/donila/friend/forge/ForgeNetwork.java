package net.donila.friend.forge;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.donila.friend.platform.Network;
import net.minecraft.client.Minecraft;
import net.minecraft.network.Connection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.payload.PayloadConnection;
import net.minecraftforge.network.payload.PayloadFlow;

/**
 * Forge implementation of the networking services used by the shared code.
 *
 * <p>Forge wants a payload type, its codec and its handler together in one registration call,
 * while the shared code declares types and handlers separately. So both halves are collected
 * here and joined in {@link #finish()}, which the entrypoint calls once the shared code has
 * finished initialising.
 */
public final class ForgeNetwork implements Network {

    private static final ResourceLocation CHANNEL_ID = ResourceLocation.fromNamespaceAndPath("mcfriend", "main");
    private static final int PROTOCOL_VERSION = 1;

    private final List<Declaration<?>> clientbound = new ArrayList<>();
    private final List<Declaration<?>> serverbound = new ArrayList<>();

    private final Map<CustomPacketPayload.Type<?>, Handler<?>> clientHandlers = new LinkedHashMap<>();
    private final Map<CustomPacketPayload.Type<?>, Handler<?>> serverHandlers = new LinkedHashMap<>();

    private Channel<CustomPacketPayload> channel;

    /** Joined payload type + codec + handler, ready to be handed to Forge. */
    private record Declaration<T extends CustomPacketPayload>(
            CustomPacketPayload.Type<T> type,
            StreamCodec<RegistryFriendlyByteBuf, T> codec,
            Handler<T> handler) {

        void register(PayloadFlow<RegistryFriendlyByteBuf, CustomPacketPayload> flow) {
            flow.addMain(type, codec, (payload, context) -> {
                if (handler != null) {
                    handler.handle(payload, new ForgeContext(context));
                }
            });
        }
    }

    @Override
    public <T extends CustomPacketPayload> void s2c(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
        pendingClientbound.put(type, codec);
    }

    @Override
    public <T extends CustomPacketPayload> void c2s(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
        pendingServerbound.put(type, codec);
    }

    @Override
    public <T extends CustomPacketPayload> void onServer(CustomPacketPayload.Type<T> type, Handler<T> handler) {
        serverHandlers.put(type, handler);
    }

    @Override
    public <T extends CustomPacketPayload> void onClient(CustomPacketPayload.Type<T> type, Handler<T> handler) {
        clientHandlers.put(type, handler);
    }

    private final Map<CustomPacketPayload.Type<?>, StreamCodec<? super RegistryFriendlyByteBuf, ?>> pendingClientbound = new LinkedHashMap<>();
    private final Map<CustomPacketPayload.Type<?>, StreamCodec<? super RegistryFriendlyByteBuf, ?>> pendingServerbound = new LinkedHashMap<>();

    /** Build the channel once every payload type and handler has been declared. */
    void finish() {
        if (channel != null) {
            return;
        }

        PayloadConnection<CustomPacketPayload> connection = ChannelBuilder
                .named(CHANNEL_ID)
                .networkProtocolVersion(PROTOCOL_VERSION)
                .optional()
                .payloadChannel();

        PayloadFlow<RegistryFriendlyByteBuf, CustomPacketPayload> clientboundFlow =
                connection.play().flow(PacketFlow.CLIENTBOUND);
        PayloadFlow<RegistryFriendlyByteBuf, CustomPacketPayload> serverboundFlow =
                clientboundFlow.flow(PacketFlow.SERVERBOUND);

        pendingClientbound.forEach((type, codec) -> {
            @SuppressWarnings("unchecked")
            CustomPacketPayload.Type<CustomPacketPayload> raw = (CustomPacketPayload.Type<CustomPacketPayload>) type;
            @SuppressWarnings("unchecked")
            StreamCodec<RegistryFriendlyByteBuf, CustomPacketPayload> rawCodec = (StreamCodec<RegistryFriendlyByteBuf, CustomPacketPayload>) codec;
            @SuppressWarnings("unchecked")
            Handler<CustomPacketPayload> rawHandler = (Handler<CustomPacketPayload>) clientHandlers.get(type);
            clientbound.add(new Declaration<>(raw, rawCodec, rawHandler));
        });

        pendingServerbound.forEach((type, codec) -> {
            @SuppressWarnings("unchecked")
            CustomPacketPayload.Type<CustomPacketPayload> raw = (CustomPacketPayload.Type<CustomPacketPayload>) type;
            @SuppressWarnings("unchecked")
            StreamCodec<RegistryFriendlyByteBuf, CustomPacketPayload> rawCodec = (StreamCodec<RegistryFriendlyByteBuf, CustomPacketPayload>) codec;
            @SuppressWarnings("unchecked")
            Handler<CustomPacketPayload> rawHandler = (Handler<CustomPacketPayload>) serverHandlers.get(type);
            serverbound.add(new Declaration<>(raw, rawCodec, rawHandler));
        });

        clientbound.forEach(declaration -> declaration.register(clientboundFlow));
        serverbound.forEach(declaration -> declaration.register(serverboundFlow));

        this.channel = serverboundFlow.build();
    }

    void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        if (channel == null) {
            return;
        }
        channel.send(payload, PacketDistributor.PLAYER.with(player));
    }

    boolean canSend(ServerPlayer player) {
        Connection connection = player.connection == null ? null : player.connection.getConnection();
        return channel != null && connection != null && channel.isRemotePresent(connection);
    }

    void sendToServer(CustomPacketPayload payload) {
        if (channel == null) {
            return;
        }
        channel.send(payload, PacketDistributor.SERVER.noArg());
    }

    boolean canSendToServer() {
        if (channel == null || !FMLEnvironment.dist.isClient()) {
            return false;
        }
        Connection connection = Minecraft.getInstance().getConnection() == null
                ? null
                : Minecraft.getInstance().getConnection().getConnection();
        return connection != null && channel.isRemotePresent(connection);
    }

    /** Payload context expressed in the loader-neutral shape the shared code expects. */
    private record ForgeContext(CustomPayloadEvent.Context context) implements Network.Context {

        @Override
        public MinecraftServer server() {
            ServerPlayer sender = context.getSender();
            return sender == null ? null : sender.server;
        }

        @Override
        public ServerPlayer player() {
            return context.getSender();
        }

        @Override
        public Minecraft client() {
            return FMLEnvironment.dist.isClient() ? Minecraft.getInstance() : null;
        }

        @Override
        public void execute(Runnable task) {
            MinecraftServer server = server();
            if (server != null) {
                server.execute(task);
            } else {
                Minecraft.getInstance().execute(task);
            }
        }
    }
}
