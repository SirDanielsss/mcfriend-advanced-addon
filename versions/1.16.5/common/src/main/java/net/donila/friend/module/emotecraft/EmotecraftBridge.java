package net.donila.friend.module.emotecraft;

import java.util.UUID;
import net.donila.friend.module.FriendModules;
import net.donila.friend.platform.Platform;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

public final class EmotecraftBridge {
    private final EmotecraftModule module = new EmotecraftModule();
    private volatile MinecraftServer server;

    public static void register() {
        if (!Platform.get().isModLoaded(EmotecraftModule.ID)) return;
        EmotecraftModule.registerOptions();
        if (!FriendModules.option(EmotecraftModule.ID, true)) return;

        EmotecraftBridge integration = new EmotecraftBridge();
        if (!EmotecraftEvents.subscribe(integration::onEmote)) return;
        Platform.get().events().serverStarted(server -> integration.server = server);
        Platform.get().events().serverStopping(server -> integration.server = null);
        FriendModules.register(EmotecraftModule.ID, EmotecraftModule.ID, () -> integration.module);
    }

    private void onEmote(UUID playerId, UUID emote) {
        MinecraftServer current = this.server;
        if (current == null) return;
        current.execute(() -> {
            if (current != this.server) return;
            ServerPlayerEntity player = current.getPlayerManager().getPlayer(playerId);
            if (player != null) this.module.playerEmoted(player, emote);
        });
    }
}
