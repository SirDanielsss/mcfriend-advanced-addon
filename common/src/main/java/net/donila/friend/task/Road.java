package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

final class Road {
    private static final int[] TOWARD_YOU_DAT = new int[]{0, -1, 1, 2, 3};
    private static final int[] OFF_FROM_HIM = new int[]{0, 1, -1, -2, -3};
    private static final int SPACE = 512;
    private static final int[][] SIDES = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    private Road() {
    }

    static Road.Answer askedQuestion(BoryaEntity who, Player you) {
        Level world3 = who.level();
        double growth = who.getBbHeight();
        BlockPos your = Terrain.footing(world3, you.blockPosition(), growth);
        BlockPos HIS = Terrain.footing(world3, who.blockPosition(), growth);
        if (Terrain.standable(world3, your, growth) && Terrain.standable(world3, HIS, growth)) {
            Road.Result fromThere = goAround(world3, your, growth, TOWARD_YOU_DAT, 512, true, cell -> true, cell -> nearby(cell, HIS));
            if (fromThere == Road.Result.CLOSES) {
                return Road.Answer.NO;
            } else if (fromThere == Road.Result.STEPPED_TO) {
                return Road.Answer.EXISTS;
            } else {
                return goAround(world3, HIS, growth, OFF_FROM_HIM, 512, true, cell -> true, cell -> nearby(cell, your)) == Road.Result.CLOSES
                    ? Road.Answer.NO
                    : Road.Answer.EXISTS;
            }
        } else {
            return Road.Answer.NOT_UNDERSTAND;
        }
    }

    private static boolean nearby(BlockPos cell, BlockPos goals2) {
        return cell.getX() == goals2.getX() && cell.getZ() == goals2.getZ() && Math.abs(cell.getY() - goals2.getY()) <= 1;
    }

    static Road.Result goAround(Level world3, BlockPos offFrom, double growth, int[] step, int bound, boolean water, Predicate<BlockPos> may, Predicate<BlockPos> goals2) {
        Spots.Columns columns = Spots.of(world3);
        ArrayDeque<BlockPos> queue = new ArrayDeque<>(List.of(offFrom));
        Set<BlockPos> were = new HashSet<>(List.of(offFrom));

        while (!queue.isEmpty()) {
            BlockPos here = queue.poll();

            for (int[] with : SIDES) {
                int x = here.getX() + with[0];
                int z = here.getZ() + with[1];
                if (may.test(new BlockPos(x, here.getY(), z))) {
                    if (!columns.loaded(x, z)) {
                        return Road.Result.OPENS;
                    }

                    for (int dy : step) {
                        BlockPos thereTo = new BlockPos(x, here.getY() + dy, z);
                        if (fit(world3, thereTo, growth, water) && were.add(thereTo)) {
                            if (goals2.test(thereTo)) {
                                return Road.Result.STEPPED_TO;
                            }

                            queue.add(thereTo);
                        }
                    }
                }
            }

            for (BlockPos thereTo : List.of(here.above(), here.below())) {
                if ((Terrain.climbable(world3, here) || Terrain.climbable(world3, thereTo)) && fit(world3, thereTo, growth, water) && were.add(thereTo)) {
                    if (goals2.test(thereTo)) {
                        return Road.Result.STEPPED_TO;
                    }

                    queue.add(thereTo);
                }
            }

            if (were.size() >= bound) {
                return Road.Result.OPENS;
            }
        }

        return Road.Result.CLOSES;
    }

    private static boolean fit(Level world3, BlockPos where, double growth, boolean water) {
        BlockState there2 = world3.getBlockState(where);
        return !water && Terrain.wet(there2) ? false : Terrain.standable(world3, where, growth, there2) || Terrain.shutGate(world3, where);
    }

    enum Result {
        STEPPED_TO,
        CLOSES,
        OPENS;
    }

    enum Answer {
        NO,
        EXISTS,
        NOT_UNDERSTAND;
    }
}
