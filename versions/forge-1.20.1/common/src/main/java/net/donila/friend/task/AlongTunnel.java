package net.donila.friend.task;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import net.donila.friend.move.Terrain;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

final class AlongTunnel {
    static final int FAR = 12;
    static final int CELL2 = 400;
    private final Level world3;
    private final double growth;
    private final BlockPos you;
    private final Long2IntOpenHashMap step2 = new Long2IntOpenHashMap();
    private final Long2LongOpenHashMap fromWhere = new Long2LongOpenHashMap();
    private final LongOpenHashSet acrossPrepHim = new LongOpenHashSet();

    private AlongTunnel(Level world3, BlockPos you, double growth) {
        this.world3 = world3;
        this.you = you;
        this.growth = growth;
        this.step2.defaultReturnValue(-1);
    }

    static AlongTunnel offFrom(Level world3, BlockPos you, BlockPos he, double growth) {
        AlongTunnel d3 = new AlongTunnel(world3, you, growth);
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        d3.step2.put(you.asLong(), 0);
        queue.add(you);
        if (you.equals(he)) {
            d3.acrossPrepHim.add(you.asLong());
        }

        while (!queue.isEmpty() && d3.step2.size() < 400) {
            BlockPos toward = queue.poll();
            long cl = toward.asLong();
            int howMany = d3.step2.get(cl);
            if (howMany < 12) {
                for (BlockPos with : neighbor(world3, toward, growth)) {
                    long sl = with.asLong();
                    if (!d3.step2.containsKey(sl)) {
                        d3.step2.put(sl, howMany + 1);
                        d3.fromWhere.put(sl, cl);
                        if (d3.acrossPrepHim.contains(cl) || with.equals(he)) {
                            d3.acrossPrepHim.add(sl);
                        }

                        queue.add(with);
                    }
                }
            }
        }

        return d3;
    }

    static BlockPos cell(Level world3, BlockPos feet, double growth) {
        for (BlockPos toward : List.of(feet, feet.below(), feet.above())) {
            if (Terrain.standable(world3, toward, growth)) {
                return toward;
            }
        }

        return null;
    }

    static List<BlockPos> neighbor(Level world3, BlockPos toward, double growth) {
        List<BlockPos> here = new ArrayList<>(4);
        boolean aboveHead = Terrain.passable(world3, toward.above(2));

        for (Direction sides : Plane.HORIZONTAL) {
            BlockPos r2 = toward.relative(sides);
            if (Terrain.standable(world3, r2, growth)) {
                here.add(r2);
            } else if (aboveHead && Terrain.standable(world3, r2.above(), growth)) {
                here.add(r2.above());
            } else if (Terrain.passable(world3, r2) && Terrain.passable(world3, r2.above()) && Terrain.standable(world3, r2.below(), growth)) {
                here.add(r2.below());
            }
        }

        return here;
    }

    int step2(BlockPos toward) {
        return this.step2.get(toward.asLong());
    }

    List<BlockPos> pathPast(Vec3 move2) {
        long best = 0L;
        int far2 = -1;
        double alongMove = -Double.MAX_VALUE;
        Vec3 whereTo = move2.lengthSqr() < 1.0E-6 ? Vec3.ZERO : move2.normalize();
        LongIterator path = this.acrossPrepHim.iterator();

        while (path.hasNext()) {
            long cl = (Long)path.next();
            int howMany = this.step2.get(cl);
            BlockPos toward = BlockPos.of(cl);
            double x = (toward.getX() - this.you.getX()) * whereTo.x + (toward.getZ() - this.you.getZ()) * whereTo.z;
            if (howMany > far2 || howMany == far2 && x > alongMove) {
                far2 = howMany;
                alongMove = x;
                best = cl;
            }
        }

        if (far2 < 0) {
            return List.of();
        }

        LinkedList<BlockPos> pathValue = new LinkedList<>();
        long toward = best;

        for (int step2 = 0; toward != this.you.asLong() && step2 <= 13; step2++) {
            pathValue.addFirst(BlockPos.of(toward));
            toward = this.fromWhere.get(toward);
        }

        pathValue.addFirst(this.you);
        return new ArrayList<>(pathValue);
    }

    BlockPos fromTheSide(List<BlockPos> path, int he, int AHEAD) {
        Set<BlockPos> onPrepPath = new HashSet<>(path);

        for (int j = he; j <= Math.min(he + AHEAD, path.size() - 1); j++) {
            for (BlockPos with : neighbor(this.world3, path.get(j), this.growth)) {
                if (!onPrepPath.contains(with) && !Cramped.underStalactite(this.world3, with)) {
                    return with;
                }
            }
        }

        return null;
    }
}
