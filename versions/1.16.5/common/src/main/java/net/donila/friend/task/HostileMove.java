/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.Set;
import net.donila.friend.diary.Where;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.Heightmap;

public final class HostileMove {
    static final int FAR = 24;
    static final int CELL2 = 8000;
    public static final int STONE = 2;
    private final Long2IntOpenHashMap step = new Long2IntOpenHashMap();
    private boolean common;
    private LongOpenHashSet pillar;

    private HostileMove() {
        this.step.defaultReturnValue(-1);
    }

    static boolean opens(ServerWorld world3, BlockPos toward) {
        return world3.canSetBlock(toward) && world3.getBlockState(toward).getCollisionShape((BlockView)world3, toward).isEmpty();
    }

    public static HostileMove offFrom(ServerWorld world3, BlockPos fromWhere, BlockPos borya) {
        HostileMove move2 = new HostileMove();
        LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
        BlockPos.Mutable toward = new BlockPos.Mutable();
        long feet = borya.asLong();
        long head = borya.up().asLong();
        for (int dy = 0; dy <= 1; ++dy) {
            toward.set(fromWhere.getX(), fromWhere.getY() + dy, fromWhere.getZ());
            if (!HostileMove.opens(world3, (BlockPos)toward) || !HostileMove.underRoof(world3, (BlockPos)toward)) continue;
            move2.step.put(toward.asLong(), 0);
            queue.enqueue(toward.asLong());
        }
        while (!queue.isEmpty() && move2.step.size() < 8000) {
            long there = queue.dequeueLong();
            int step2 = move2.step.get(there);
            int x = BlockPos.unpackLongX((long)there);
            int y = BlockPos.unpackLongY((long)there);
            int z = BlockPos.unpackLongZ((long)there);
            if (there == feet || there == head) {
                move2.common = true;
            }
            for (Direction d : Direction.values()) {
                long thereTo;
                int nx = x + d.getOffsetX();
                int ny = y + d.getOffsetY();
                int nz = z + d.getOffsetZ();
                if (Math.abs(nx - fromWhere.getX()) > 24 || Math.abs(ny - fromWhere.getY()) > 24 || Math.abs(nz - fromWhere.getZ()) > 24 || move2.step.containsKey(thereTo = BlockPos.asLong((int)nx, (int)ny, (int)nz))) continue;
                toward.set(nx, ny, nz);
                if (!HostileMove.opens(world3, (BlockPos)toward) || !HostileMove.underRoof(world3, (BlockPos)toward)) continue;
                move2.step.put(thereTo, step2 + 1);
                queue.enqueue(thereTo);
            }
        }
        return move2;
    }

    private static boolean underRoof(ServerWorld world3, BlockPos toward) {
        return toward.getY() < world3.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, toward.getX(), toward.getZ()) || toward.getY() < Where.terrain(world3, toward.getX(), toward.getZ(), Heightmap.Type.OCEAN_FLOOR_WG);
    }

    public boolean empty() {
        return this.step.isEmpty();
    }

    public int cell2() {
        return this.step.size();
    }

    public boolean common() {
        return this.common;
    }

    public boolean exists(BlockPos toward) {
        return this.step.containsKey(toward.asLong());
    }

    public double toMove(int x, int z) {
        if (this.pillar == null) {
            this.pillar = new LongOpenHashSet();
            LongIterator longIterator = this.step.keySet().iterator();
            while (longIterator.hasNext()) {
                long toward = (Long)longIterator.next();
                this.pillar.add((long)BlockPos.unpackLongX((long)toward) << 32 | (long)BlockPos.unpackLongZ((long)toward) & 0xFFFFFFFFL);
            }
        }
        double nearest = Double.MAX_VALUE;
        LongIterator longIterator = this.pillar.iterator();
        while (longIterator.hasNext()) {
            long with = (Long)longIterator.next();
            double dx = (int)(with >> 32) - x;
            double dz = (int)with - z;
            nearest = Math.min(nearest, dx * dx + dz * dz);
        }
        return Math.sqrt(nearest);
    }

    public double toCell(int x, int y, int z) {
        double nearest = Double.MAX_VALUE;
        LongIterator all = this.step.keySet().iterator();
        while (all.hasNext()) {
            long toward = all.nextLong();
            double dx = BlockPos.unpackLongX((long)toward) - x;
            double dy = BlockPos.unpackLongY((long)toward) - y;
            double dz = BlockPos.unpackLongZ((long)toward) - z;
            nearest = Math.min(nearest, dx * dx + dy * dy + dz * dz);
        }
        return Math.sqrt(nearest);
    }

    public int step2(BlockPos toward) {
        return this.step.get(toward.asLong());
    }

    public void wall2(ServerWorld world3, int stone2, Set<BlockPos> whereTo) {
        Long2IntOpenHashMap layer2 = new Long2IntOpenHashMap();
        layer2.defaultReturnValue(-1);
        LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
        BlockPos.Mutable toward = new BlockPos.Mutable();
        LongIterator longIterator = this.step.keySet().iterator();
        while (longIterator.hasNext()) {
            long cell = (Long)longIterator.next();
            queue.enqueue(cell);
            layer2.put(cell, 0);
        }
        while (!queue.isEmpty()) {
            long there = queue.dequeueLong();
            int DEEPER = layer2.get(there);
            if (DEEPER >= stone2) continue;
            int x = BlockPos.unpackLongX((long)there);
            int y = BlockPos.unpackLongY((long)there);
            int z = BlockPos.unpackLongZ((long)there);
            for (Direction d : Direction.values()) {
                long thereTo = BlockPos.asLong((int)(x + d.getOffsetX()), (int)(y + d.getOffsetY()), (int)(z + d.getOffsetZ()));
                if (layer2.containsKey(thereTo)) continue;
                toward.set(x + d.getOffsetX(), y + d.getOffsetY(), z + d.getOffsetZ());
                if (HostileMove.opens(world3, (BlockPos)toward)) continue;
                layer2.put(thereTo, DEEPER + 1);
                queue.enqueue(thereTo);
                whereTo.add(toward.toImmutable());
            }
        }
    }
}

