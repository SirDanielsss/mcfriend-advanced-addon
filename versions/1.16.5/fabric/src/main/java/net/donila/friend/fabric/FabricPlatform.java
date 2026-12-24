package net.donila.friend.fabric;

import java.nio.file.Path;
import net.donila.friend.net.CustomPayload;
import net.donila.friend.platform.Client;
import net.donila.friend.platform.Events;
import net.donila.friend.platform.Network;
import net.donila.friend.platform.Platform;
import net.donila.friend.platform.Registry;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.network.ServerPlayerEntity;

/** Fabric implementation of the platform SPI (1.16.5). */
public final class FabricPlatform implements Platform {

    private final FabricNetwork network = new FabricNetwork();
    private final FabricEvents events = new FabricEvents();
    private final FabricRegistry registry = new FabricRegistry();
    // Lazy: FabricClient references client-only classes (Screen). Instantiating it
    // in a field initializer forces those classes to load on the dedicated server
    // and crashes with NoClassDefFoundError. Create it only when client() is called.
    private Client client;

    @Override
    public Path gameDir() {
        return FabricLoader.getInstance().getGameDir();
    }

    @Override
    public boolean isDevelopment() {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public Path configDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public String modVersion() {
        return FabricLoader.getInstance().getModContainer("mcfriend")
                .map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("?");
    }

    @Override
    public boolean isClient() {
        return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
    }

    @Override
    public Network network() {
        return network;
    }

    @Override
    public Events events() {
        return events;
    }

    @Override
    public Registry registry() {
        return registry;
    }

    @Override
    public Client client() {
        if (client == null) {
            client = new FabricClient();
        }
        return client;
    }

    @Override
    public void sendToPlayer(ServerPlayerEntity player, CustomPayload payload) {
        network.sendToPlayer(player, payload);
    }

    @Override
    public boolean canSend(ServerPlayerEntity player, CustomPayload.Id<?> type) {
        return network.canSend(player, type);
    }

    @Override
    public void sendToServer(CustomPayload payload) {
        network.sendToServer(payload);
    }

    @Override
    public boolean canSendToServer(CustomPayload.Id<?> type) {
        return network.canSendToServer(type);
    }
}