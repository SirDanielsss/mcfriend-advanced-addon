/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Heat;
import net.donila.friend.move.Terrain;
import net.donila.friend.task.OwnMine;
import net.donila.friend.task.Cramped;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

final class Outing {
    static final double CRUMBS = 4.0;
    static final int GO_AROUND = 10;
    static final int CELL2 = 700;
    static final double LEASH = 48.0;
    static final int NOT_LONG = 3600;
    static final int PASSAGE_WAY = 8;
    private static final int[][] SIDES = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    final BlockPos window;
    final List<BlockPos> path = new ArrayList<BlockPos>();
    final int began;
    boolean back;

    Outing(BlockPos window, int tick) {
        this.window = window.toImmutable();
        this.began = tick;
    }

    double length() {
        double length = 0.0;
        BlockPos pastTense = this.window;
        for (BlockPos point : this.path) {
            length += Math.sqrt(point.getSquaredDistance((Vec3i)pastTense));
            pastTense = point;
        }
        return length;
    }

    static BlockPos far2(ServerWorld world3, BoryaEntity who, OwnMine sh, BlockPos offFrom, Set<BlockPos> steppedTo2, boolean began) {
        boolean passageWay;
        steppedTo2.clear();
        double growth = who.getHeight();
        Heat heat = Heat.of((BlockView)world3);
        HashMap<BlockPos, Integer> step = new HashMap<BlockPos, Integer>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<BlockPos>();
        BlockPos startN = offFrom.toImmutable();
        step.put(startN, 0);
        queue.add(startN);
        steppedTo2.add(startN);
        BlockPos best = null;
        boolean bl = passageWay = !began;
        while (!queue.isEmpty() && step.size() < 700) {
            BlockPos here = (BlockPos)queue.poll();
            int step2 = (Integer)step.get(here);
            if ((best == null && step2 >= 3 || !passageWay && step2 >= 8) && !sh.place3(here) && !sh.wasThere(here, 4.0) && !sh.dangerousNearest(here, 12.0) && !Outing.nearbyWithMine(sh, here) && Where.underGround(world3, here)) {
                if (best == null) {
                    best = here;
                }
                passageWay |= step2 >= 8;
            }
            if (step2 >= 10) continue;
            for (int[] with : SIDES) {
                for (int dy = -1; dy <= 1; ++dy) {
                    BlockPos thereTo = here.add(with[0], dy, with[1]);
                    if (step.containsKey(thereTo) || !world3.canSetBlock(thereTo) || !Outing.gettingUp(world3, heat, here, thereTo, dy, growth)) continue;
                    step.put(thereTo, step2 + 1);
                    queue.add(thereTo);
                    steppedTo2.add(thereTo);
                }
            }
        }
        return passageWay || step.size() >= 700 ? best : null;
    }

    private static boolean gettingUp(ServerWorld world3, Heat heat, BlockPos here, BlockPos thereTo, int dy, double growth) {
        if (!(Terrain.standable((BlockView)world3, thereTo, growth) && world3.getFluidState(thereTo).isEmpty() && world3.getFluidState(thereTo.up()).isEmpty())) {
            return false;
        }
        BlockPos aboveHead = dy > 0 ? here.up(2) : (dy < 0 ? thereTo.up(2) : null);
        if (aboveHead != null && !world3.getBlockState(aboveHead).getCollisionShape((BlockView)world3, aboveHead).isEmpty()) {
            return false;
        }
        return heat.body(thereTo) > 3 && !Cramped.underStalactite((World)world3, thereTo);
    }

    private static boolean nearbyWithMine(OwnMine sh, BlockPos where) {
        for (BlockPos toward : BlockPos.iterate((BlockPos)where.add(-2, -1, -2), (BlockPos)where.add(2, 1, 2))) {
            if (!sh.place3(toward)) continue;
            return true;
        }
        return false;
    }
}

