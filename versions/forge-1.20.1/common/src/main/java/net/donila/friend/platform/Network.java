package net.donila.friend.platform;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * Networking services the shared code needs from the loader.
 *
 * <p>1.20.1 has no payload types and no stream codecs: a message is an id plus a buffer, and
 * each loader wraps that in its own channel machinery. So a message here declares its own id
 * and how it writes itself, and the loader supplies the transport.
 */
public interface Network {

    /** Declare a message the server may send to a client. */
    <T extends Payload> void s2c(Type<T> type);

    /** Declare a message the client may send to the server. */
    <T extends Payload> void c2s(Type<T> type);

    /**
     * Handle a message that arrived on the server.
     *
     * <p>Handlers are keyed by message class, not by id: that is what lets the compiler know
     * the type of the handler's argument.
     */
    <T extends Payload> void onServer(Class<T> message, Handler<T> handler);

    /** Handle a message that arrived on the client. */
    <T extends Payload> void onClient(Class<T> message, Handler<T> handler);

    /** A message that knows its own id and how to put itself on the wire. */
    interface Payload {

        ResourceLocation id();

        void write(FriendlyByteBuf buf);
    }

    /** One message type: its class, the id it travels under, and how to read it back. */
    record Type<T extends Payload>(Class<T> message, ResourceLocation id, Reader<T> reader) {
    }

    @FunctionalInterface
    interface Reader<T> {

        T read(FriendlyByteBuf buf);
    }

    @FunctionalInterface
    interface Handler<T> {

        void handle(T payload, Context context);
    }

    /** Side-agnostic view of the packet context, so handler bodies read the same on both sides. */
    interface Context {

        MinecraftServer server();

        ServerPlayer player();

        Minecraft client();

        /** Run on the thread that owns this side. */
        void execute(Runnable task);
    }
}
