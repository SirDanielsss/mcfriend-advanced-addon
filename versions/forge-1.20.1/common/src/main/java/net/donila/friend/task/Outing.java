package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Heat;
import net.donila.friend.move.Terrain;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

final class Outing {
    static final double CRUMBS = 4.0;
    static final int GO_AROUND = 10;
    static final int CELL2 = 700;
    static final double LEASH = 48.0;
    static final int NOT_LONG = 3600;
    static final int PASSAGE_WAY = 8;
    private static final int[][] SIDES = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    final BlockPos window;
    final List<BlockPos> path = new ArrayList<>();
    final int began;
    boolean back;

    Outing(BlockPos window, int tick) {
        this.window = window.immutable();
        this.began = tick;
    }

    double length() {
        double length = 0.0;
        BlockPos pastTense = this.window;

        for (BlockPos point : this.path) {
            length += Math.sqrt(point.distSqr(pastTense));
            pastTense = point;
        }

        return length;
    }

    static BlockPos far2(ServerLevel world3, BoryaEntity who, OwnMine sh, BlockPos offFrom, Set<BlockPos> steppedTo2, boolean began) {
        steppedTo2.clear();
        double growth = who.getBbHeight();
        Heat heat = Heat.of(world3);
        Map<BlockPos, Integer> step = new HashMap<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        BlockPos startN = offFrom.immutable();
        step.put(startN, 0);
        queue.add(startN);
        steppedTo2.add(startN);
        BlockPos best = null;
        boolean passageWay = !began;

        while (!queue.isEmpty() && step.size() < 700) {
            BlockPos here = queue.poll();
            int step2 = step.get(here);
            if ((best == null && step2 >= 3 || !passageWay && step2 >= 8)
                && !sh.place3(here)
                && !sh.wasThere(here, 4.0)
                && !sh.dangerousNearest(here, 12.0)
                && !nearbyWithMine(sh, here)
                && Where.underGround(world3, here)) {
                if (best == null) {
                    best = here;
                }

                passageWay |= step2 >= 8;
            }

            if (step2 < 10) {
                for (int[] with : SIDES) {
                    for (int dy = -1; dy <= 1; dy++) {
                        BlockPos thereTo = here.offset(with[0], dy, with[1]);
                        if (!step.containsKey(thereTo) && world3.isLoaded(thereTo) && gettingUp(world3, heat, here, thereTo, dy, growth)) {
                            step.put(thereTo, step2 + 1);
                            queue.add(thereTo);
                            steppedTo2.add(thereTo);
                        }
                    }
                }
            }
        }

        return !passageWay && step.size() < 700 ? null : best;
    }

    private static boolean gettingUp(ServerLevel world3, Heat heat, BlockPos here, BlockPos thereTo, int dy, double growth) {
        if (Terrain.standable(world3, thereTo, growth) && world3.getFluidState(thereTo).isEmpty() && world3.getFluidState(thereTo.above()).isEmpty()) {
            BlockPos aboveHead = dy > 0 ? here.above(2) : (dy < 0 ? thereTo.above(2) : null);
            return aboveHead != null && !world3.getBlockState(aboveHead).getCollisionShape(world3, aboveHead).isEmpty()
                ? false
                : heat.body(thereTo) > 3 && !Cramped.underStalactite(world3, thereTo);
        } else {
            return false;
        }
    }

    private static boolean nearbyWithMine(OwnMine sh, BlockPos where) {
        for (BlockPos toward : BlockPos.betweenClosed(where.offset(-2, -1, -2), where.offset(2, 1, 2))) {
            if (sh.place3(toward)) {
                return true;
            }
        }

        return false;
    }
}
