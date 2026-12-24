/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.move;

import java.util.List;
import net.donila.friend.move.Hazard;
import net.minecraft.util.math.BlockPos;

public final class Construction
implements Hazard {
    private final List<BlockPos> block2;

    public Construction(List<BlockPos> block2) {
        this.block2 = block2;
    }

    @Override
    public int body(BlockPos feet) {
        int nearest = Integer.MAX_VALUE;
        for (BlockPos block : this.block2) {
            nearest = Math.min(nearest, Math.max(Math.abs(block.getX() - feet.getX()), Math.max(Math.abs(block.getY() - feet.getY()), Math.abs(block.getZ() - feet.getZ()))));
        }
        return nearest;
    }

    @Override
    public double toll(BlockPos feet, double walkCost) {
        return 0.0;
    }
}

