/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.move;

import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

public final class Carved
implements BlockView {
    private final BlockView under;
    private final Set<BlockPos> gone;
    private final Set<BlockPos> laid;
    private final BlockState brick;
    private final Set<BlockPos> drained;

    public Carved(BlockView under, Set<BlockPos> gone) {
        this(under, gone, Set.of(), null);
    }

    Carved(BlockView under, Set<BlockPos> gone, Set<BlockPos> laid, BlockState brick) {
        this(under, gone, laid, brick, Set.of());
    }

    Carved(BlockView under, Set<BlockPos> gone, Set<BlockPos> laid, BlockState brick, Set<BlockPos> drained) {
        this.under = under;
        this.gone = gone;
        this.laid = laid;
        this.brick = brick;
        this.drained = drained;
    }

    public BlockState getBlockState(BlockPos pos) {
        if (!this.laid.isEmpty() && this.laid.contains(pos)) {
            return this.brick;
        }
        if (!this.drained.isEmpty() && this.drained.contains(pos)) {
            return Blocks.AIR.getDefaultState();
        }
        if (this.gone.contains(pos)) {
            return this.soaked(pos) ? Blocks.WATER.getDefaultState() : Blocks.AIR.getDefaultState();
        }
        return this.under.getBlockState(pos);
    }

    private boolean soaked(BlockPos pos) {
        return this.under.getFluidState(pos).isIn(FluidTags.WATER);
    }

    public FluidState getFluidState(BlockPos pos) {
        if (!this.laid.isEmpty() && this.laid.contains(pos)) {
            return this.brick.getFluidState();
        }
        if (!this.drained.isEmpty() && this.drained.contains(pos)) {
            return Fluids.EMPTY.getDefaultState();
        }
        if (this.gone.contains(pos)) {
            return this.soaked(pos) ? Fluids.WATER.getStill(false) : Fluids.EMPTY.getDefaultState();
        }
        return this.under.getFluidState(pos);
    }

    public BlockEntity getBlockEntity(BlockPos pos) {
        if (!this.laid.isEmpty() && this.laid.contains(pos)) {
            return null;
        }
        return this.gone.contains(pos) ? null : this.under.getBlockEntity(pos);
    }

    public int getHeight() {
        return this.under.getHeight();
    }

    public int getBottomY() {
        return 0;
    }
}

