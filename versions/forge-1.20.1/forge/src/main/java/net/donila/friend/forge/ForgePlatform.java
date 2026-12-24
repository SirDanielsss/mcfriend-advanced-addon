package net.donila.friend.forge;

import java.nio.file.Path;
import java.util.function.Function;
import net.donila.friend.platform.Client;
import net.donila.friend.platform.Events;
import net.donila.friend.platform.Network;
import net.donila.friend.platform.Platform;
import net.donila.friend.platform.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.PortalInfo;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.ITeleporter;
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
    public void sendToPlayer(ServerPlayer player, Network.Payload payload) {
        network.sendToPlayer(player, payload);
    }

    @Override
    public boolean canSend(ServerPlayer player, ResourceLocation id) {
        return network.canSend(player, id);
    }

    @Override
    public void sendToServer(Network.Payload payload) {
        network.sendToServer(payload);
    }

    @Override
    public boolean canSendToServer(ResourceLocation id) {
        return network.canSendToServer(id);
    }

    /**
     * Move an entity into another dimension and put it down exactly at {@code where}.
     *
     * <p>1.21 does the landing spot inside {@code Entity.changeDimension}; 1.20.1 asks the
     * teleporter for it instead, so the spot is answered by {@link ExactPlacement}. The plain
     * {@code changeDimension(ServerLevel)} is not used on purpose: its teleporter is the portal
     * forcer, which searches for and, if it finds nothing, builds a portal at the scaled position.
     */
    @Override
    public Entity moveToDimension(Entity who, ServerLevel level, Vec3 where, float yaw, float pitch) {
        if (who instanceof ServerPlayer player) {
            player.teleportTo(level, where.x, where.y, where.z, yaw, pitch);
            return player;
        }

        if (who.level() == level) {
            who.moveTo(where.x, where.y, where.z, yaw, pitch);
            return who;
        }

        Entity moved = who.changeDimension(level, new ExactPlacement(where, yaw, pitch));
        if (moved == null) {
            return null;
        }

        // The spot is already right; the rotation is repeated because 1.20.1 rebuilds the entity
        // during the transfer and takes its pitch from the copy rather than from the teleporter.
        moved.setYRot(yaw);
        moved.setXRot(pitch);
        return moved;
    }

    /** Teleporter that puts the entity down exactly where it was asked to and nowhere else. */
    private static final class ExactPlacement implements ITeleporter {

        private final Vec3 where;
        private final float yaw;
        private final float pitch;

        private ExactPlacement(Vec3 where, float yaw, float pitch) {
            this.where = where;
            this.yaw = yaw;
            this.pitch = pitch;
        }

        @Override
        public PortalInfo getPortalInfo(Entity entity, ServerLevel destination, Function<ServerLevel, PortalInfo> fallback) {
            return new PortalInfo(where, Vec3.ZERO, yaw, pitch);
        }

        @Override
        public Entity placeEntity(Entity entity, ServerLevel current, ServerLevel destination, float yawRotation, Function<Boolean, Entity> reposition) {
            // false: never build the obsidian platform, not even for the End.
            return reposition.apply(false);
        }

        @Override
        public boolean isVanilla() {
            return false;
        }
    }
}
