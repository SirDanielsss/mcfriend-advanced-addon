package net.donila.friend.forge;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.donila.friend.platform.Network;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.Connection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Forge implementation of the networking services used by the shared code.
 *
 * <p>1.20.1 has no payload types: a message is a class plus a sequential index inside one
 * channel, and the index is handed out as the message is declared. The shared code declares
 * types and handlers separately, so both halves are collected here and joined in
 * {@link #finish()}, which the entrypoint calls once the shared code has finished initialising.
 */
public final class ForgeNetwork implements Network {

    private static final Logger LOGGER = LoggerFactory.getLogger("mcfriend");

    private static final ResourceLocation CHANNEL_ID = new ResourceLocation(McFriendForge.MOD_ID, "main");
    /**
     * Wire version of the channel, compared during login.
     *
     * <p>Forge does not compare mod versions, only this string, and messages travel by index
     * without their id. Bump it on any change to a message's format or to the message list
     * (added, removed or reordered declarations), otherwise mixed versions misread each other.
     * "2": home skill state got a short mask and the building points byte.
     */
    private static final String PROTOCOL_VERSION = "2";

    /**
     * Version check for the channel.
     *
     * <p>A peer without the channel is accepted: the channel is optional in the same sense the
     * 1.21 builder expressed, so a client can still join a server that does not run the mod and
     * the shared code decides through {@code canSend}/{@code canSendToServer} what it may send.
     * A peer with the channel must have exactly {@link #PROTOCOL_VERSION}.
     */
    private static final Predicate<String> ACCEPTED_VERSION = NetworkRegistry.acceptMissingOr(PROTOCOL_VERSION);

    private final List<Declaration> declarations = new ArrayList<>();
    private final Map<Class<?>, Handler<?>> clientHandlers = new LinkedHashMap<>();
    private final Map<Class<?>, Handler<?>> serverHandlers = new LinkedHashMap<>();
    private final Map<Class<?>, Integer> indices = new LinkedHashMap<>();
    private final Set<ResourceLocation> declaredIds = new LinkedHashSet<>();

    private SimpleChannel channel;
    private int nextIndex;

    /** One message joined with the index and the direction it travels under, ready for Forge. */
    private record Declaration(Class<Payload> message, ResourceLocation id, int index, Reader<Payload> reader, boolean clientbound) {
    }

    @Override
    public <T extends Payload> void s2c(Type<T> type) {
        declare(type, true);
    }

    @Override
    public <T extends Payload> void c2s(Type<T> type) {
        declare(type, false);
    }

    @Override
    public <T extends Payload> void onServer(Class<T> message, Handler<T> handler) {
        serverHandlers.put(message, handler);
    }

    @Override
    public <T extends Payload> void onClient(Class<T> message, Handler<T> handler) {
        clientHandlers.put(message, handler);
    }

    @SuppressWarnings("unchecked")
    private <T extends Payload> void declare(Type<T> type, boolean clientbound) {
        Class<Payload> message = (Class<Payload>) type.message();
        if (indices.containsKey(message)) {
            // Forge keys the channel by class, so one class can only travel under one index.
            LOGGER.warn("mcfriend: message {} was declared twice, the second declaration is ignored", message.getName());
            return;
        }

        int index = nextIndex++;
        indices.put(message, index);
        declaredIds.add(type.id());
        declarations.add(new Declaration(message, type.id(), index, (Reader<Payload>) type.reader(), clientbound));
    }

    /** Build the channel once every message type and handler has been declared. */
    void finish() {
        if (channel != null) {
            return;
        }

        channel = NetworkRegistry.newSimpleChannel(CHANNEL_ID, () -> PROTOCOL_VERSION, ACCEPTED_VERSION, ACCEPTED_VERSION);
        declarations.forEach(this::register);
    }

    private void register(Declaration declaration) {
        channel.messageBuilder(declaration.message(), declaration.index())
                .encoder((message, buf) -> message.write(buf))
                .decoder(declaration.reader()::read)
                .consumerMainThread((message, contextSupplier) -> dispatch(declaration, message, contextSupplier.get()))
                // Nothing ever answers one of these messages, which 1.20.1 has to be told
                // explicitly; the 1.21 payload registration carries no such flag.
                .noResponse()
                .add();
    }

    /** Hand a decoded message to the shared handler of the side it arrived on, if there is one. */
    private void dispatch(Declaration declaration, Payload message, NetworkEvent.Context context) {
        Handler<Payload> handler = handlerFor(declaration);
        if (handler != null) {
            handler.handle(message, new ForgeContext(context));
        }
    }

    @SuppressWarnings("unchecked")
    private Handler<Payload> handlerFor(Declaration declaration) {
        return (Handler<Payload>) (declaration.clientbound() ? clientHandlers : serverHandlers).get(declaration.message());
    }

    /** True when this side has a channel to send on and the message was declared for it. */
    private boolean prepared(Payload payload) {
        if (channel == null) {
            return false;
        }
        if (!indices.containsKey(payload.getClass())) {
            LOGGER.error("mcfriend: {} was never declared on the channel and is dropped", payload.getClass().getName());
            return false;
        }
        return true;
    }

    void sendToPlayer(ServerPlayer player, Payload payload) {
        if (!prepared(payload)) {
            return;
        }
        channel.send(PacketDistributor.PLAYER.with(() -> player), payload);
    }

    boolean canSend(ServerPlayer player, ResourceLocation id) {
        if (channel == null || !declaredIds.contains(id)) {
            return false;
        }
        Connection connection = player.connection == null ? null : player.connection.connection;
        return connection != null && channel.isRemotePresent(connection);
    }

    void sendToServer(Payload payload) {
        if (!prepared(payload)) {
            return;
        }
        channel.send(PacketDistributor.SERVER.noArg(), payload);
    }

    boolean canSendToServer(ResourceLocation id) {
        if (channel == null || !FMLEnvironment.dist.isClient() || !declaredIds.contains(id)) {
            return false;
        }
        ClientPacketListener listener = Minecraft.getInstance().getConnection();
        Connection connection = listener == null ? null : listener.getConnection();
        return connection != null && channel.isRemotePresent(connection);
    }

    /** Payload context expressed in the loader-neutral shape the shared code expects. */
    private record ForgeContext(NetworkEvent.Context context) implements Network.Context {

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
            } else if (FMLEnvironment.dist.isClient()) {
                Minecraft.getInstance().execute(task);
            } else {
                // No server, no client: nothing owns a thread for this task, so it runs inline
                // instead of being dropped.
                LOGGER.warn("mcfriend: packet task arrived with neither server nor client, running inline");
                task.run();
            }
        }
    }
}
