package net.donila.friend;
import net.donila.friend.platform.Platform;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;

/** Temporary API probe for the 1.16.5 toolchain. */
public final class Probe {
    public static final Item ITEM = Platform.get().registry().register(Registry.ITEM, new Identifier("mcfriend", "probe"), new Item(new Item.Settings()));

    private Probe() {
    }

    public static World worldOf(Entity entity) {
        return entity.getEntityWorld();
    }

    public static World worldOf(PlayerEntity player) {
        return player.getEntityWorld();
    }

    public static World worldOf(ServerPlayerEntity player) {
        return player.getServerWorld();
    }
}
