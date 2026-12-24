package net.donila.friend.nodes;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class Run {
    BoryaEntity who;
    ServerLevel level;
    BlockPos chest;
    Player player;
    Entity lookAt;
    ItemStack gift = ItemStack.EMPTY;
    Player giver;

    void bind(BoryaEntity who) {
        this.who = who;
        this.level = who.level() instanceof ServerLevel server ? server : null;
    }

    void forget() {
        this.chest = null;
        this.player = null;
        this.lookAt = null;
        this.gift = ItemStack.EMPTY;
        this.giver = null;
    }

    public BoryaEntity who() {
        return this.who;
    }

    public ServerLevel level() {
        return this.level;
    }

    public BlockPos chest() {
        return this.chest;
    }

    public Player player() {
        return this.player;
    }

    public ItemStack gift() {
        return this.gift;
    }

    public Player giver() {
        return this.giver;
    }

    public void gift(ItemStack what) {
        this.gift(what, null);
    }

    public void gift(ItemStack what, Player from) {
        this.gift = what == null ? ItemStack.EMPTY : what;
        this.giver = from;
    }
}
