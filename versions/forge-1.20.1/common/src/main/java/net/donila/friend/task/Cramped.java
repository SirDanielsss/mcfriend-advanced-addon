package net.donila.friend.task;

import net.donila.friend.diary.Where;
import net.donila.friend.move.Terrain;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class Cramped {
    static final int PASSAGE_WAY = 3;
    static final int CEILING = 4;
    static final int STALACTITE_HIGHER = 12;

    private Cramped() {
    }

    public static boolean narrow(Level world3, BlockPos feet) {
        int PASSAGE_WAY = 0;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx != 0 || dz != 0) {
                    BlockPos toward = feet.offset(dx, 0, dz);
                    if (Terrain.passable(world3, toward) && Terrain.passable(world3, toward.above())) {
                        if (++PASSAGE_WAY > 3) {
                            return false;
                        }
                    }
                }
            }
        }

        for (int h = 2; h <= 4; h++) {
            if (!Terrain.passable(world3, feet.above(h))) {
                return true;
            }
        }

        return false;
    }

    public static boolean underStalactite(Level world3, BlockPos feet) {
        for (int h = 2; h <= 12; h++) {
            BlockState what = world3.getBlockState(feet.above(h));
            if (!what.isAir()) {
                return what.is(Blocks.POINTED_DRIPSTONE) && what.getValue(PointedDripstoneBlock.TIP_DIRECTION) == Direction.DOWN;
            }
        }

        return false;
    }

    public static boolean underGround(Level world3, BlockPos feet) {
        return !OpenSkills.mine() ? false : world3 instanceof ServerLevel server && Where.underGround(server, feet);
    }
}
