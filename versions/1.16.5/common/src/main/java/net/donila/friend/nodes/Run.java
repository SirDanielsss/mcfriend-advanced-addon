/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.nodes;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class Run {
    BoryaEntity who;
    ServerWorld level;
    BlockPos chest;
    PlayerEntity player;
    Entity lookAt;
    ItemStack gift = ItemStack.EMPTY;
    PlayerEntity giver;

    void bind(BoryaEntity who) {
        ServerWorld server;
        this.who = who;
        World world = who.getEntityWorld();
        this.level = world instanceof ServerWorld ? (server = (ServerWorld)world) : null;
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

    public ServerWorld level() {
        return this.level;
    }

    public BlockPos chest() {
        return this.chest;
    }

    public PlayerEntity player() {
        return this.player;
    }

    public ItemStack gift() {
        return this.gift;
    }

    public PlayerEntity giver() {
        return this.giver;
    }

    public void gift(ItemStack what) {
        this.gift(what, null);
    }

    public void gift(ItemStack what, PlayerEntity from) {
        this.gift = what == null ? ItemStack.EMPTY : what;
        this.giver = from;
    }
}

