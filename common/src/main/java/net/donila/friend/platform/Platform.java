package net.donila.friend.platform;

import java.nio.file.Path;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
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

    /** Send a payload to one player, if that player's client can receive it. */
    void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);

    /** True when the given player's client has this payload type registered. */
    boolean canSend(ServerPlayer player, CustomPacketPayload.Type<?> type);

    /** Client side: send a payload to the server. */
    void sendToServer(CustomPacketPayload payload);

    /** Client side: true when the server accepts this payload type. */
    boolean canSendToServer(CustomPacketPayload.Type<?> type);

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
