package net.donila.friend.move;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;

public final class Campfires implements Hazard {
    private final BlockGetter level;

    public Campfires(BlockGetter level) {
        this.level = level;
    }

    @Override
    public int body(BlockPos feet) {
        return !Terrain.litCampfire(this.level.getBlockState(feet)) && !Terrain.litCampfire(this.level.getBlockState(feet.above())) ? 1 : 0;
    }

    @Override
    public double toll(BlockPos feet, double walkCost) {
        return 0.0;
    }
}
