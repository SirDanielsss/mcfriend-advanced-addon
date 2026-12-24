package net.donila.friend.platform;

import java.nio.file.Path;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerPlayer;

/**
 * Everything the shared code needs from the mod loader.
 *
 * <p>The shared sources ({@code common/}) never import a loader API. Each loader project
 * installs its own implementation once, at the very start of its entrypoint, and the rest
 * of the mod talks to {@link #get()}. That is what lets the same code be compiled by both
 * the Fabric and the Forge build.
 */
public interface Platform {

    /** Directory the game was started from; the mod keeps its own files below it. */
    Path gameDir();

    /** True in a dev environment (runClient / IDE), false in a shipped instance. */
    boolean isDevelopment();

    /** True when another mod with this id is present. */
    boolean isModLoaded(String modId);

    /** Directory the loader keeps config files in. */
    Path configDir();

    /** Human-readable version of this mod, or {@code "?"} when the loader cannot tell. */
    String modVersion();

    /** Packet registration and delivery. */
    Network network();

    /** Server game events. */
    Events events();

    /** Loader-side registrations. */
    Registry registry();

    /** Client-side services; only reachable from {@link ClientOnly} code. */
    Client client();

    /** Send a message to one player, if that player's client can receive it. */
    void sendToPlayer(ServerPlayer player, Network.Payload payload);

    /** True when the given player's client has this message id registered. */
    boolean canSend(ServerPlayer player, ResourceLocation id);

    /** Client side: send a message to the server. */
    void sendToServer(Network.Payload payload);

    /**
     * Move an entity into another dimension and put it down exactly at {@code where}.
     *
     * <p>1.21 hands the whole landing spot to {@code Entity.changeDimension}; in 1.20.1 the spot
     * is chosen by the loader, so the loaders do the placement themselves.
     */
    Entity moveToDimension(Entity who, ServerLevel level, Vec3 where, float yaw, float pitch);

    /** Client side: true when the server accepts this message id. */
    boolean canSendToServer(ResourceLocation id);

    static Platform get() {
        Platform platform = Holder.INSTANCE;
        if (platform == null) {
            throw new IllegalStateException("no Platform installed - the loader entrypoint must call Platform.install() first");
        }
        return platform;
    }

    static void install(Platform platform) {
        Holder.INSTANCE = platform;
    }

    /** Holder keeps the mutable static out of the interface itself. */
    final class Holder {
        private static Platform INSTANCE;

        private Holder() {
        }
    }
}
