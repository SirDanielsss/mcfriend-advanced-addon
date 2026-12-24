package net.donila.friend.fabric;

import net.donila.friend.platform.Network;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** Fabric implementation of the networking services used by the shared code. */
public final class FabricNetwork implements Network {

    @Override
    public <T extends CustomPacketPayload> void s2c(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
        PayloadTypeRegistry.playS2C().register(type, codec);
    }

    @Override
    public <T extends CustomPacketPayload> void c2s(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
        PayloadTypeRegistry.playC2S().register(type, codec);
    }

    @Override
    public <T extends CustomPacketPayload> void onServer(CustomPacketPayload.Type<T> type, Handler<T> handler) {
        ServerPlayNetworking.registerGlobalReceiver(type, (payload, context) ->
                handler.handle(payload, new ServerContext(context.server(), context.player())));
    }

    @Override
    public <T extends CustomPacketPayload> void onClient(CustomPacketPayload.Type<T> type, Handler<T> handler) {
        ClientPlayNetworking.registerGlobalReceiver(type, (payload, context) ->
                handler.handle(payload, new ClientContext(context.client())));
    }

    private record ServerContext(MinecraftServer server, ServerPlayer player) implements Context {
        @Override
        public Minecraft client() {
            return null;
        }

        @Override
        public void execute(Runnable task) {
            server.execute(task);
        }
    }

    private record ClientContext(Minecraft client) implements Context {
        @Override
        public MinecraftServer server() {
            return null;
        }

        @Override
        public ServerPlayer player() {
            return null;
        }

        @Override
        public void execute(Runnable task) {
            client.execute(task);
        }
    }
}
