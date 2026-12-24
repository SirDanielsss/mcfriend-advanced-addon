package net.donila.friend.forge;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;

@Mod(McFriendForge.MOD_ID)
public final class McFriendEntrypoint {
    public McFriendEntrypoint(IEventBus modBus) {
        McFriendForge.initialize(modBus);
    }
}
