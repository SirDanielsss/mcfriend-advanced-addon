package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;

import net.donila.friend.platform.Platform;
import net.donila.friend.entity.WorldLoaded;
import net.minecraft.client.Minecraft;

@ClientOnly
public final class ClientWorldLoaded {
    private static Object said;

    private ClientWorldLoaded() {
    }

    public static void tick(Minecraft game) {
        if (game.player == null || game.level == null) {
            said = null;
        } else if (said != game.level && game.screen == null && Platform.get().canSendToServer(WorldLoaded.TYPE)) {
            said = game.level;
            Platform.get().sendToServer(new WorldLoaded());
        }
    }
}
