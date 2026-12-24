package net.donila.friend.fabric;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.donila.friend.net.CustomPayload;
import net.donila.friend.net.PacketCodec;
import net.donila.friend.platform.Network;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

/** Typed payloads on top of 1.16.5 Fabric Identifier channels. */
public final class FabricNetwork implements Network {

    private final Map<Identifier, PacketCodec<?, ?>> s2c = new HashMap<>();
    private final Map<Identifier, PacketCodec<?, ?>> c2s = new HashMap<>();

    @Override
    public <T extends CustomPayload> void s2c(CustomPayload.Id<T> type, PacketCodec<? super PacketByteBuf, T> codec) {
        s2c.put(type.id(), codec);
    }

    @Override
    public <T extends CustomPayload> void c2s(CustomPayload.Id<T> type, PacketCodec<? super PacketByteBuf, T> codec) {
        c2s.put(type.id(), codec);
    }

    @SuppressWarnings("unchecked")
    private <T extends CustomPayload> T decode(PacketCodec<?, ?> codec, PacketByteBuf buf) {
        return (T) ((PacketCodec<PacketByteBuf, T>) codec).decode(buf);
    }

    @SuppressWarnings("unchecked")
    private <T extends CustomPayload> PacketByteBuf encode(CustomPayload.Id<T> type, T payload) {
        PacketByteBuf buf = PacketByteBufs.create();
        PacketCodec<PacketByteBuf, T> codec = (PacketCodec<PacketByteBuf, T>) s2c.get(type.id());
        if (codec == null) {
            codec = (PacketCodec<PacketByteBuf, T>) c2s.get(type.id());
        }
        if (codec == null) {
            throw new IllegalStateException("mcfriend: no codec registered for " + type.id());
        }
        codec.encode(buf, payload);
        return buf;
    }

    @Override
    public <T extends CustomPayload> void onServer(CustomPayload.Id<T> type, Handler<T> handler) {
        PacketCodec<?, ?> codec = c2s.get(type.id());
        if (codec == null) {
            throw new IllegalStateException("mcfriend: c2s payload not registered: " + type.id());
        }
        ServerPlayNetworking.registerGlobalReceiver(type.id(), (server, player, networkHandler, buf, sender) -> {
            T payload = decode(codec, buf);
            server.execute(() -> handler.handle(payload, new Ctx(null, player, server)));
        });
    }

    @Override
    public <T extends CustomPayload> void onClient(CustomPayload.Id<T> type, Handler<T> handler) {
        PacketCodec<?, ?> codec = s2c.get(type.id());
        if (codec == null) {
            throw new IllegalStateException("mcfriend: s2c payload not registered: " + type.id());
        }
        if (FabricLoader.getInstance().getEnvironmentType() != EnvType.CLIENT) {
            return;
        }
        ClientPlayNetworking.registerGlobalReceiver(type.id(), (client, networkHandler, buf, sender) -> {
            T payload = decode(codec, buf);
            client.execute(() -> handler.handle(payload, new Ctx(client, null, null)));
        });
    }

    @SuppressWarnings("unchecked")
    public void sendToPlayer(ServerPlayerEntity player, CustomPayload payload) {
        CustomPayload.Id<CustomPayload> type = (CustomPayload.Id<CustomPayload>) payload.getId();
        ServerPlayNetworking.send(player, type.id(), encode(type, payload));
    }

    public boolean canSend(ServerPlayerEntity player, CustomPayload.Id<?> type) {
        return ServerPlayNetworking.canSend(player, type.id());
    }

    @SuppressWarnings("unchecked")
    public void sendToServer(CustomPayload payload) {
        CustomPayload.Id<CustomPayload> type = (CustomPayload.Id<CustomPayload>) payload.getId();
        ClientPlayNetworking.send(type.id(), encode(type, payload));
    }

    public boolean canSendToServer(CustomPayload.Id<?> type) {
        return ClientPlayNetworking.canSend(type.id());
    }

    private static final class Ctx implements Context {
        private final MinecraftClient client;
        private final ServerPlayerEntity player;
        private final MinecraftServer server;

        Ctx(MinecraftClient client, ServerPlayerEntity player, MinecraftServer server) {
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
        public MinecraftClient client() {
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