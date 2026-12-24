/*
 * Decompiled with CFR 0.152.
 */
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
import net.donila.friend.move.Terrain;
import net.donila.friend.task.Cramped;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

final class AlongTunnel {
    static final int FAR = 12;
    static final int CELL2 = 400;
    private final World world3;
    private final double growth;
    private final BlockPos you;
    private final Long2IntOpenHashMap step2 = new Long2IntOpenHashMap();
    private final Long2LongOpenHashMap fromWhere = new Long2LongOpenHashMap();
    private final LongOpenHashSet acrossPrepHim = new LongOpenHashSet();

    private AlongTunnel(World world3, BlockPos you, double growth) {
        this.world3 = world3;
        this.you = you;
        this.growth = growth;
        this.step2.defaultReturnValue(-1);
    }

    static AlongTunnel offFrom(World world3, BlockPos you, BlockPos he, double growth) {
        AlongTunnel d3 = new AlongTunnel(world3, you, growth);
        ArrayDeque<BlockPos> queue = new ArrayDeque<BlockPos>();
        d3.step2.put(you.asLong(), 0);
        queue.add(you);
        if (you.equals(he)) {
            d3.acrossPrepHim.add(you.asLong());
        }
        while (!queue.isEmpty() && d3.step2.size() < 400) {
            BlockPos toward = (BlockPos)queue.poll();
            long cl = toward.asLong();
            int howMany = d3.step2.get(cl);
            if (howMany >= 12) continue;
            for (BlockPos with : AlongTunnel.neighbor(world3, toward, growth)) {
                long sl = with.asLong();
                if (d3.step2.containsKey(sl)) continue;
                d3.step2.put(sl, howMany + 1);
                d3.fromWhere.put(sl, cl);
                if (d3.acrossPrepHim.contains(cl) || with.equals(he)) {
                    d3.acrossPrepHim.add(sl);
                }
                queue.add(with);
            }
        }
        return d3;
    }

    static BlockPos cell(World world3, BlockPos feet, double growth) {
        for (BlockPos toward : List.of(feet, feet.down(), feet.up())) {
            if (!Terrain.standable((BlockView)world3, toward, growth)) continue;
            return toward;
        }
        return null;
    }

    static List<BlockPos> neighbor(World world3, BlockPos toward, double growth) {
        ArrayList<BlockPos> here = new ArrayList<BlockPos>(4);
        boolean aboveHead = Terrain.passable((BlockView)world3, toward.up(2));
        for (Direction sides : Direction.Type.HORIZONTAL) {
            BlockPos r2 = toward.offset(sides);
            if (Terrain.standable((BlockView)world3, r2, growth)) {
                here.add(r2);
                continue;
            }
            if (aboveHead && Terrain.standable((BlockView)world3, r2.up(), growth)) {
                here.add(r2.up());
                continue;
            }
            if (!Terrain.passable((BlockView)world3, r2) || !Terrain.passable((BlockView)world3, r2.up()) || !Terrain.standable((BlockView)world3, r2.down(), growth)) continue;
            here.add(r2.down());
        }
        return here;
    }

    int step2(BlockPos toward) {
        return this.step2.get(toward.asLong());
    }

    List<BlockPos> pathPast(Vec3d move2) {
        long best = 0L;
        int far2 = -1;
        double alongMove = -1.7976931348623157E308;
        Vec3d whereTo = move2.lengthSquared() < 1.0E-6 ? Vec3d.ZERO : move2.normalize();
        LongIterator longIterator = this.acrossPrepHim.iterator();
        while (longIterator.hasNext()) {
            long cl = (Long)longIterator.next();
            int howMany = this.step2.get(cl);
            BlockPos toward = BlockPos.fromLong((long)cl);
            double x = (double)(toward.getX() - this.you.getX()) * whereTo.x + (double)(toward.getZ() - this.you.getZ()) * whereTo.z;
            if (howMany <= far2 && (howMany != far2 || !(x > alongMove))) continue;
            far2 = howMany;
            alongMove = x;
            best = cl;
        }
        if (far2 < 0) {
            return List.of();
        }
        LinkedList<BlockPos> path = new LinkedList<BlockPos>();
        long toward = best;
        for (int step2 = 0; toward != this.you.asLong() && step2 <= 13; ++step2) {
            path.addFirst(BlockPos.fromLong((long)toward));
            toward = this.fromWhere.get(toward);
        }
        path.addFirst(this.you);
        return new ArrayList<BlockPos>(path);
    }

    BlockPos fromTheSide(List<BlockPos> path, int he, int AHEAD) {
        HashSet<BlockPos> onPrepPath = new HashSet<BlockPos>(path);
        for (int j = he; j <= Math.min(he + AHEAD, path.size() - 1); ++j) {
            for (BlockPos with : AlongTunnel.neighbor(this.world3, path.get(j), this.growth)) {
                if (onPrepPath.contains(with) || Cramped.underStalactite(this.world3, with)) continue;
                return with;
            }
        }
        return null;
    }
}

