/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.function.Predicate;
import net.donila.friend.move.Terrain;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import java.util.Random;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public final class Spots {
    private static final int[][] ASIDE = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {2, 0}, {-2, 0}, {0, 2}, {0, -2}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

    private Spots() {
    }

    public static Columns of(World level) {
        return (x, z) -> level.getChunkManager().getWorldChunk(x >> 4, z >> 4) != null;
    }

    static BlockPos wander(BlockView level, Columns columns, Entity who, Vec3d player, double least, double most, double room, int tries, int span) {
        Random random = who.getEntityWorld().random;
        for (int attempt = 0; attempt < tries; ++attempt) {
            BlockPos spot;
            double angle = random.nextDouble() * Math.PI * 2.0;
            double reach = least + random.nextDouble() * (most - least);
            int x = MathHelper.floor((double)(who.getX() + Math.cos(angle) * reach));
            int z = MathHelper.floor((double)(who.getZ() + Math.sin(angle) * reach));
            double flat = Math.hypot((double)x + 0.5 - who.getX(), (double)z + 0.5 - who.getZ());
            if (flat < least || flat > most || Math.hypot((double)x + 0.5 - player.x, (double)z + 0.5 - player.z) > room || !columns.loaded(x, z) || (spot = Spots.ground(level, x, z, who.getBlockPos().getY(), span, span, who.getHeight())) == null || Vec3d.ofBottomCenter((Vec3i)spot).distanceTo(player) > room) continue;
            return spot;
        }
        return null;
    }

    public static BlockPos near(BlockView level, Columns columns, BlockPos centre, int inner, int outer, int down, int up, BlockPos from, double height) {
        return Spots.near(level, columns, centre, inner, outer, down, up, from, height, spot -> true);
    }

    public static BlockPos near(BlockView level, Columns columns, BlockPos centre, int inner, int outer, int down, int up, BlockPos from, double height, Predicate<BlockPos> fit) {
        BlockPos best = null;
        double closest = Double.MAX_VALUE;
        for (int dx = -outer; dx <= outer; ++dx) {
            for (int dz = -outer; dz <= outer; ++dz) {
                double away;
                BlockPos spot;
                int z;
                int x;
                int flat = dx * dx + dz * dz;
                if (flat < inner * inner || flat > outer * outer || !columns.loaded(x = centre.getX() + dx, z = centre.getZ() + dz) || (spot = Spots.ground(level, x, z, centre.getY(), down, up, height)) == null || (away = spot.getSquaredDistance((Vec3i)from)) >= closest || !fit.test(spot) || !(away < closest)) continue;
                closest = away;
                best = spot;
            }
        }
        return best;
    }

    static BlockPos aside(BlockView level, Columns columns, Entity who) {
        int i;
        BlockPos here = who.getBlockPos();
        BlockState under = level.getBlockState(here);
        if (Terrain.wet(under) || Terrain.climbable(under)) {
            return null;
        }
        double floor = Terrain.footHeight(level, here, under);
        double height = who.getHeight();
        Random random = who.getEntityWorld().random;
        int[] order = new int[ASIDE.length];
        for (i = 0; i < order.length; ++i) {
            order[i] = i;
        }
        for (i = order.length - 1; i > 0; --i) {
            int j = random.nextInt(i + 1);
            int swap = order[i];
            order[i] = order[j];
            order[j] = swap;
        }
        for (int index : order) {
            int dx = ASIDE[index][0];
            int dz = ASIDE[index][1];
            if (!Spots.clear(level, columns, here, dx, dz, floor, height)) continue;
            return here.add(dx, 0, dz);
        }
        return null;
    }

    private static boolean clear(BlockView level, Columns columns, BlockPos here, int dx, int dz, double floor, double height) {
        if (dx != 0 && dz != 0) {
            return Spots.even(level, columns, here.add(dx, 0, 0), floor, height) && Spots.even(level, columns, here.add(0, 0, dz), floor, height) && Spots.even(level, columns, here.add(dx, 0, dz), floor, height);
        }
        if (!(Math.abs(dx) != 2 && Math.abs(dz) != 2 || Spots.even(level, columns, here.add(dx / 2, 0, dz / 2), floor, height))) {
            return false;
        }
        return Spots.even(level, columns, here.add(dx, 0, dz), floor, height);
    }

    private static boolean even(BlockView level, Columns columns, BlockPos cell, double floor, double height) {
        if (!columns.loaded(cell.getX(), cell.getZ())) {
            return false;
        }
        BlockState state = level.getBlockState(cell);
        if (Terrain.wet(state) || Terrain.climbable(state) || Terrain.openableGate(state) || Terrain.plate(state) || state.getBlock() instanceof DoorBlock || Terrain.byThorns(level, cell)) {
            return false;
        }
        if (!Terrain.standable(level, cell, height, state)) {
            return false;
        }
        return Math.abs(Terrain.footHeight(level, cell, state) - floor) < 0.01;
    }

    public static BlockPos ground(BlockView level, int x, int z, int aroundY, int down, int up, double height) {
        int most = Math.max(down, up);
        for (int step = 0; step <= most; ++step) {
            for (int sign = -1; sign <= 1; sign += 2) {
                BlockPos feet;
                BlockState state;
                int y;
                int dy;
                if (step == 0 && sign > 0 || (dy = step * sign) < -down || dy > up || (y = aroundY + dy) < 0 || y >= level.getHeight() || Terrain.wet(state = level.getBlockState(feet = new BlockPos(x, y, z))) || Terrain.climbable(state) || !Terrain.standable(level, feet, height, state)) continue;
                return feet;
            }
        }
        return null;
    }

    @FunctionalInterface
    public static interface Columns {
        public boolean loaded(int var1, int var2);
    }
}

