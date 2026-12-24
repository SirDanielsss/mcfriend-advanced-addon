package net.donila.friend.move;

import net.minecraft.core.BlockPos;

public interface Hazard {
    int body(BlockPos var1);

    double toll(BlockPos var1, double var2);
}
