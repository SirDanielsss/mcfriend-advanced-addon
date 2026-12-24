package net.donila.friend.platform;

import java.nio.file.Path;
import net.donila.friend.net.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Everything the shared code needs from the mod loader (1.16.5 / yarn names).
 * common/ never imports a loader API; the wrapper installs its implementation once.
 */
public interface Platform {

    Path gameDir();

    boolean isDevelopment();

    boolean isModLoaded(String modId);

    Path configDir();

    String modVersion();

    /** True on the physical client side; false on a dedicated server. */
    boolean isClient();

    Network network();

    Events events();

    Registry registry();

    Client client();

    void sendToPlayer(ServerPlayerEntity player, CustomPayload payload);

    boolean canSend(ServerPlayerEntity player, CustomPayload.Id<?> type);

    void sendToServer(CustomPayload payload);

    boolean canSendToServer(CustomPayload.Id<?> type);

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

    final class Holder {
        private static Platform INSTANCE;

        private Holder() {
        }
    }
}