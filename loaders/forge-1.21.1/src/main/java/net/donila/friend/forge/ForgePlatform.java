package net.donila.friend.forge;

import java.nio.file.Path;
import net.donila.friend.platform.Client;
import net.donila.friend.platform.Events;
import net.donila.friend.platform.Network;
import net.donila.friend.platform.Platform;
import net.donila.friend.platform.Registry;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;

/** Forge implementation of the loader services used by the shared code. */
public final class ForgePlatform implements Platform {

    private final ForgeNetwork network = new ForgeNetwork();
    private final ForgeEvents events = new ForgeEvents();
    private final ForgeRegistry registry = new ForgeRegistry();

    /**
     * Client services, installed only when the client distribution is running.
     *
     * <p>Deliberately typed as the loader-neutral {@link Client}: the Forge client class must
     * never be loaded on a dedicated server, so only the client branch of the entrypoint
     * names it.
     */
    private Client client;

    void installClient(Client client) {
        this.client = client;
    }

    ForgeNetwork forgeNetwork() {
        return network;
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
        return client;
    }

    @Override
    public Path gameDir() {
        return FMLPaths.GAMEDIR.get();
    }

    @Override
    public boolean isDevelopment() {
        return !FMLEnvironment.production;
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
        return ModList.get()
                .getModContainerById(McFriendForge.MOD_ID)
                .map(container -> container.getModInfo().getVersion().toString())
                .orElse("?");
    }

    @Override
    public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        network.sendToPlayer(player, payload);
    }

    @Override
    public boolean canSend(ServerPlayer player, CustomPacketPayload.Type<?> type) {
        return network.canSend(player);
    }

    @Override
    public void sendToServer(CustomPacketPayload payload) {
        network.sendToServer(payload);
    }

    @Override
    public boolean canSendToServer(CustomPacketPayload.Type<?> type) {
        return network.canSendToServer();
    }
}
