package net.donila.friend.forge;

import java.nio.file.Path;
import net.donila.friend.net.CustomPayload;
import net.donila.friend.platform.Client;
import net.donila.friend.platform.Events;
import net.donila.friend.platform.Network;
import net.donila.friend.platform.Platform;
import net.donila.friend.platform.Registry;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.FMLPaths;

/** Forge 1.16.5 implementation of the platform SPI (MCP names). */
public final class ForgePlatform implements Platform {

    private final ForgeNetwork network = new ForgeNetwork();
    private final ForgeEvents events = new ForgeEvents();
    private final ForgeRegistry registry = ForgeRegistry.INSTANCE;
    // Lazy: ForgeClient references client-only classes; on a dedicated server the
    // class must not be loaded before client() is actually called.
    private Client client;

    @Override
    public Path gameDir() {
        return FMLPaths.GAMEDIR.get();
    }

    @Override
    public boolean isDevelopment() {
        return !FMLLoader.isProduction();
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public String modVersion() {
        return ModList.get().getModContainerById(McFriendForge.MOD_ID)
                .map(c -> c.getModInfo().getVersion().toString())
                .orElse("?");
    }

    @Override
    public boolean isClient() {
        return FMLEnvironment.dist == Dist.CLIENT;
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
            client = new ForgeClient();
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
