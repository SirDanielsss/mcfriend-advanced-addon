package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class Building {
    static final int REMEMBERS = 512;
    private final List<BlockPos> block2 = new ArrayList<>();

    public void placed(BlockPos where) {
        this.block2.remove(where);
        this.block2.add(where.immutable());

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

    static boolean stands(Level world3, BlockPos where) {
        BlockState s = world3.getBlockState(where);
        return s.is(Blocks.COBBLESTONE) || s.is(Blocks.DIRT);
    }

    public void save(CompoundTag tag) {
        long[] all = new long[this.block2.size()];

        for (int i = 0; i < all.length; i++) {
            all[i] = this.block2.get(i).asLong();
        }

        tag.putLongArray("Постройка", all);
    }

    public void load(CompoundTag tag) {
        this.block2.clear();

        for (long where : tag.getLongArray("Постройка")) {
            this.block2.add(BlockPos.of(where));
        }
    }
}
