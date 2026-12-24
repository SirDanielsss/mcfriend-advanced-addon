/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.diary.Where;
import net.donila.friend.move.Terrain;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public final class Cramped {
    static final int PASSAGE_WAY = 3;
    static final int CEILING = 4;
    static final int STALACTITE_HIGHER = 12;

    private Cramped() {
    }

    public static boolean narrow(World world3, BlockPos feet) {
        int PASSAGE_WAY = 0;
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dz = -1; dz <= 1; ++dz) {
                BlockPos toward;
                if (dx == 0 && dz == 0 || !Terrain.passable((BlockView)world3, toward = feet.add(dx, 0, dz)) || !Terrain.passable((BlockView)world3, toward.up()) || ++PASSAGE_WAY <= 3) continue;
                return false;
            }
        }
        for (int h = 2; h <= 4; ++h) {
            if (Terrain.passable((BlockView)world3, feet.up(h))) continue;
            return true;
        }
        return false;
    }

    public static boolean underStalactite(World world3, BlockPos feet) {
        for (int h = 2; h <= 12; ++h) {
            BlockState what = world3.getBlockState(feet.up(h));
            if (what.isAir()) continue;
            return false; // 1.16.5: капели/сталактиты (1.17+) вырезаны
        }
        return false;
    }

    public static boolean underGround(World world3, BlockPos feet) {
        ServerWorld server;
        if (!OpenSkills.mine()) {
            return false;
        }
        return world3 instanceof ServerWorld && Where.underGround(server = (ServerWorld)world3, feet);
    }
}

