/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class Building {
    static final int REMEMBERS = 512;
    private final List<BlockPos> block2 = new ArrayList<BlockPos>();

    public void placed(BlockPos where) {
        this.block2.remove(where);
        this.block2.add(where.toImmutable());
        while (this.block2.size() > 512) {
            this.block2.remove(0);
        }
    }

    public List<BlockPos> block2() {
        return Collections.unmodifiableList(this.block2);
    }

    void forgets(BlockPos where) {
        this.block2.remove(where);
    }

    static boolean stands(World world3, BlockPos where) {
        BlockState s = world3.getBlockState(where);
        return s.isOf(Blocks.COBBLESTONE) || s.isOf(Blocks.DIRT);
    }

    public void save(NbtCompound tag) {
        long[] all = new long[this.block2.size()];
        for (int i = 0; i < all.length; ++i) {
            all[i] = this.block2.get(i).asLong();
        }
        tag.putLongArray("Постройка", all);
    }

    public void load(NbtCompound tag) {
        this.block2.clear();
        for (long where : tag.getLongArray("Постройка")) {
            this.block2.add(BlockPos.fromLong((long)where));
        }
    }
}

