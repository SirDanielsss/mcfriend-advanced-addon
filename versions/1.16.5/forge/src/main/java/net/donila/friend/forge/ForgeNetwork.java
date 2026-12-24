package net.donila.friend.forge;

import io.netty.buffer.Unpooled;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.donila.friend.net.CustomPayload;
import net.donila.friend.net.PacketCodec;
import net.donila.friend.platform.Network;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;

/**
 * Typed payloads on top of Forge SimpleChannel (1.16.5).
 *
 * Two channels keep the direction of every envelope unambiguous: one for
 * server-to-client payloads, one for client-to-server.
 */
public final class ForgeNetwork implements Network {

    private static final String VERSION = "1";

    private final SimpleChannel s2cChannel = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(McFriendForge.MOD_ID, "s2c"),
            () -> VERSION, VERSION::equals, VERSION::equals);
    private final SimpleChannel c2sChannel = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(McFriendForge.MOD_ID, "c2s"),
            () -> VERSION, VERSION::equals, VERSION::equals);

    private final Map<ResourceLocation, PacketCodec<?, ?>> s2cCodecs = new HashMap<>();
    private final Map<ResourceLocation, PacketCodec<?, ?>> c2sCodecs = new HashMap<>();
    private final Map<ResourceLocation, Handler<?>> serverHandlers = new HashMap<>();
    private final Map<ResourceLocation, Handler<?>> clientHandlers = new HashMap<>();

    public ForgeNetwork() {
        s2cChannel.registerMessage(0, Envelope.class, Envelope::encode, Envelope::decode,
                (message, contextSupplier) -> dispatchClient(message, contextSupplier));
        c2sChannel.registerMessage(0, Envelope.class, Envelope::encode, Envelope::decode,
                (message, contextSupplier) -> dispatchServer(message, contextSupplier));
    }

    @Override
    public <T extends CustomPayload> void s2c(CustomPayload.Id<T> type, PacketCodec<? super PacketBuffer, T> codec) {
        s2cCodecs.put(type.id(), codec);
    }

    @Override
    public <T extends CustomPayload> void c2s(CustomPayload.Id<T> type, PacketCodec<? super PacketBuffer, T> codec) {
        c2sCodecs.put(type.id(), codec);
    }

    @Override
    public <T extends CustomPayload> void onServer(CustomPayload.Id<T> type, Handler<T> handler) {
        serverHandlers.put(type.id(), handler);
    }

    @Override
    public <T extends CustomPayload> void onClient(CustomPayload.Id<T> type, Handler<T> handler) {
        clientHandlers.put(type.id(), handler);
    }

    @SuppressWarnings("unchecked")
    private void dispatchClient(Envelope message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            Handler<CustomPayload> handler = (Handler<CustomPayload>) clientHandlers.get(message.id);
            PacketCodec<?, ?> codec = s2cCodecs.get(message.id);
            if (handler == null || codec == null) {
                return;
            }
            handler.handle(decode(codec, message.data), new Ctx(Minecraft.getInstance(), null, null));
        });
        context.setPacketHandled(true);
    }

    @SuppressWarnings("unchecked")
    private void dispatchServer(Envelope message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        ServerPlayerEntity player = context.getSender();
        MinecraftServer server = player == null ? null : player.server;
        context.enqueueWork(() -> {
            Handler<CustomPayload> handler = (Handler<CustomPayload>) serverHandlers.get(message.id);
            PacketCodec<?, ?> codec = c2sCodecs.get(message.id);
            if (handler == null || codec == null) {
                return;
            }
            handler.handle(decode(codec, message.data), new Ctx(null, player, server));
        });
        context.setPacketHandled(true);
    }

    @SuppressWarnings("unchecked")
    private static <T extends CustomPayload> T decode(PacketCodec<?, ?> codec, byte[] data) {
        PacketBuffer buffer = new PacketBuffer(Unpooled.wrappedBuffer(data));
        return (T) ((PacketCodec<PacketBuffer, T>) codec).decode(buffer);
    }

    private byte[] encode(CustomPayload payload) {
        ResourceLocation id = payload.getId().id();
        @SuppressWarnings("unchecked")
        PacketCodec<PacketBuffer, CustomPayload> codec =
                (PacketCodec<PacketBuffer, CustomPayload>) s2cCodecs.get(id);
        if (codec == null) {
            codec = (PacketCodec<PacketBuffer, CustomPayload>) c2sCodecs.get(id);
        }
        if (codec == null) {
            throw new IllegalStateException("mcfriend: no codec registered for " + id);
        }
        PacketBuffer buffer = new PacketBuffer(Unpooled.buffer());
        codec.encode(buffer, payload);
        byte[] data = new byte[buffer.readableBytes()];
        buffer.readBytes(data);
        return data;
    }

    public void sendToPlayer(ServerPlayerEntity player, CustomPayload payload) {
        s2cChannel.send(PacketDistributor.PLAYER.with(() -> player),
                new Envelope(payload.getId().id(), encode(payload)));
    }

    public boolean canSend(ServerPlayerEntity player, CustomPayload.Id<?> type) {
        return player.connection != null
                && s2cChannel.isRemotePresent(player.connection.connection);
    }

    public void sendToServer(CustomPayload payload) {
        Minecraft client = Minecraft.getInstance();
        c2sChannel.sendToServer(new Envelope(payload.getId().id(), encode(payload)));
    }

    public boolean canSendToServer(CustomPayload.Id<?> type) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.getConnection() == null) {
            return false;
        }
        return c2sChannel.isRemotePresent(minecraft.getConnection().getConnection());
    }

    /** Wire envelope: payload id + encoded body. */
    public static final class Envelope {
        private final ResourceLocation id;
        private final byte[] data;

        Envelope(ResourceLocation id, byte[] data) {
            this.id = id;
            this.data = data;
        }

        static void encode(Envelope message, PacketBuffer buffer) {
            buffer.writeResourceLocation(message.id);
            buffer.writeByteArray(message.data);
        }

        static Envelope decode(PacketBuffer buffer) {
            return new Envelope(buffer.readResourceLocation(), buffer.readByteArray());
        }
    }

    private static final class Ctx implements Context {
        private final Minecraft client;
        private final ServerPlayerEntity player;
        private final MinecraftServer server;

        Ctx(Minecraft client, ServerPlayerEntity player, MinecraftServer server) {
            this.client = client;
            this.player = player;
            this.server = server;
        }

        @Override
        public MinecraftServer server() {
            return server;
        }

        @Override
        public ServerPlayerEntity player() {
            return player;
        }

        @Override
        public Minecraft client() {
            return client;
        }

        @Override
        public void execute(Runnable task) {
            if (server != null) {
                server.execute(task);
            } else if (client != null) {
                client.execute(task);
            } else {
                task.run();
            }
        }
    }
}
