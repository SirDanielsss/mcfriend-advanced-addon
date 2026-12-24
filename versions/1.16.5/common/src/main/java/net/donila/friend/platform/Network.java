package net.donila.friend.platform;

import net.donila.friend.net.CustomPayload;
import net.donila.friend.net.PacketCodec;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

/** Networking services; payloads stay in common, transport is loader-supplied. */
public interface Network {

    <T extends CustomPayload> void s2c(CustomPayload.Id<T> type, PacketCodec<? super PacketByteBuf, T> codec);

    <T extends CustomPayload> void c2s(CustomPayload.Id<T> type, PacketCodec<? super PacketByteBuf, T> codec);

    <T extends CustomPayload> void onServer(CustomPayload.Id<T> type, Handler<T> handler);

    <T extends CustomPayload> void onClient(CustomPayload.Id<T> type, Handler<T> handler);

    @FunctionalInterface
    interface Handler<T extends CustomPayload> {
        void handle(T payload, Context context);
    }

    interface Context {
        MinecraftServer server();

        ServerPlayerEntity player();

        MinecraftClient client();

        void execute(Runnable task);
    }
}