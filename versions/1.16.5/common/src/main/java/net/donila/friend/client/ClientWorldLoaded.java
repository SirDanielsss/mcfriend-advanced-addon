/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;


import net.donila.friend.platform.Platform;
import net.donila.friend.entity.WorldLoaded;
import net.minecraft.client.MinecraftClient;

@ClientOnly
public final class ClientWorldLoaded {
    private static Object said;

    private ClientWorldLoaded() {
    }

    public static void tick(MinecraftClient game) {
        if (game.player == null || game.world == null) {
            said = null;
            return;
        }
        if (said == game.world || game.currentScreen != null || !Platform.get().canSendToServer(WorldLoaded.TYPE)) {
            return;
        }
        said = game.world;
        Platform.get().sendToServer(new WorldLoaded());
    }
}
