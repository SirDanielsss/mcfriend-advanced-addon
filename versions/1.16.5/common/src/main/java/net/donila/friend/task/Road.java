/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Iterator;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.function.Predicate;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.donila.friend.task.Spots;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

final class Road {
    private static final int[] TOWARD_YOU_DAT = new int[]{0, -1, 1, 2, 3};
    private static final int[] OFF_FROM_HIM = new int[]{0, 1, -1, -2, -3};
    private static final int SPACE = 512;
    private static final int[][] SIDES = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    private Road() {
    }

    static Answer askedQuestion(BoryaEntity who, PlayerEntity you) {
        World world3 = who.getEntityWorld();
        double growth = who.getHeight();
        BlockPos your = Terrain.footing((BlockView)world3, you.getBlockPos(), growth);
        BlockPos HIS = Terrain.footing((BlockView)world3, who.getBlockPos(), growth);
        if (!Terrain.standable((BlockView)world3, your, growth) || !Terrain.standable((BlockView)world3, HIS, growth)) {
            return Answer.NOT_UNDERSTAND;
        }
        Result fromThere = Road.goAround(world3, your, growth, TOWARD_YOU_DAT, 512, true, cell -> true, cell -> Road.nearby(cell, HIS));
        if (fromThere == Result.CLOSES) {
            return Answer.NO;
        }
        if (fromThere == Result.STEPPED_TO) {
            return Answer.EXISTS;
        }
        return Road.goAround(world3, HIS, growth, OFF_FROM_HIM, 512, true, cell -> true, cell -> Road.nearby(cell, your)) == Result.CLOSES ? Answer.NO : Answer.EXISTS;
    }

    private static boolean nearby(BlockPos cell, BlockPos goals2) {
        return cell.getX() == goals2.getX() && cell.getZ() == goals2.getZ() && Math.abs(cell.getY() - goals2.getY()) <= 1;
    }

    static Result goAround(World world3, BlockPos offFrom, double growth, int[] step, int bound, boolean water, Predicate<BlockPos> may, Predicate<BlockPos> goals2) {
        Spots.Columns columns = Spots.of(world3);
        ArrayDeque<BlockPos> queue = new ArrayDeque<BlockPos>(List.of(offFrom));
        HashSet<BlockPos> were = new HashSet<BlockPos>(List.of(offFrom));
        while (!queue.isEmpty()) {
            BlockPos here = queue.poll();
            for (int[] with : SIDES) {
                int x = here.getX() + with[0];
                int z = here.getZ() + with[1];
                if (!may.test(new BlockPos(x, here.getY(), z))) continue;
                if (!columns.loaded(x, z)) {
                    return Result.OPENS;
                }
                for (int dy : step) {
                    BlockPos thereTo = new BlockPos(x, here.getY() + dy, z);
                    if (!Road.fit(world3, thereTo, growth, water) || !were.add(thereTo)) continue;
                    if (goals2.test(thereTo)) {
                        return Result.STEPPED_TO;
                    }
                    queue.add(thereTo);
                }
            }
            Iterator<BlockPos> iterator = List.of(here.up(), here.down()).iterator();
            while (iterator.hasNext()) {
                BlockPos thereTo = iterator.next();
                if (!Terrain.climbable((BlockView)world3, here) && !Terrain.climbable((BlockView)world3, thereTo) || !Road.fit(world3, thereTo, growth, water) || !were.add(thereTo)) continue;
                if (goals2.test(thereTo)) {
                    return Result.STEPPED_TO;
                }
                queue.add(thereTo);
            }
            if (were.size() < bound) continue;
            return Result.OPENS;
        }
        return Result.CLOSES;
    }

    private static boolean fit(World world3, BlockPos where, double growth, boolean water) {
        BlockState there2 = world3.getBlockState(where);
        if (!water && Terrain.wet(there2)) {
            return false;
        }
        return Terrain.standable((BlockView)world3, where, growth, there2) || Terrain.shutGate((BlockView)world3, where);
    }

    static enum Answer {
        NO,
        EXISTS,
        NOT_UNDERSTAND;

    }

    static enum Result {
        STEPPED_TO,
        CLOSES,
        OPENS;

    }
}

