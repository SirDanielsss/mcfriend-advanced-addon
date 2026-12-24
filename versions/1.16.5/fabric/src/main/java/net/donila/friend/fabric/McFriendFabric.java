package net.donila.friend.fabric;

import net.donila.friend.McFriend;
import net.donila.friend.platform.Platform;
import net.fabricmc.api.ModInitializer;

/** Fabric entrypoint: install the platform, then run the shared mod init. */
public final class McFriendFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        Platform.install(new FabricPlatform());
        new McFriend().onInitialize();
    }
}