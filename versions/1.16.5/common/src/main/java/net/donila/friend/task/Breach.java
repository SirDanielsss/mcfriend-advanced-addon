/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.List;
import java.util.Set;
import net.donila.friend.move.Terrain;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;

public final class Breach {
    static final double GROWTH = 1.95;
    static final double WIDTH = 0.6;
    static final double STEP2 = 0.6;
    static final double JUMP = 1.125;
    static final int STREET = 8;
    static final int CELL2 = 20000;

    private Breach() {
    }

    public static Result found(ServerWorld world3, BlockPos borya, Set<BlockPos> home, List<BlockPos> angry2, int falls, Set<BlockPos> past) {
        if (home.isEmpty()) {
            return new Result(Kind.CLOSES, null, null, 0);
        }
        int x0 = Integer.MAX_VALUE;
        int x1 = Integer.MIN_VALUE;
        int y0 = Integer.MAX_VALUE;
        int y1 = Integer.MIN_VALUE;
        int z0 = Integer.MAX_VALUE;
        int z1 = Integer.MIN_VALUE;
        for (BlockPos p : home) {
            x0 = Math.min(x0, p.getX());
            x1 = Math.max(x1, p.getX());
            y0 = Math.min(y0, p.getY());
            y1 = Math.max(y1, p.getY());
            z0 = Math.min(z0, p.getZ());
            z1 = Math.max(z1, p.getZ());
        }
        int[] bound = new int[]{x0 - 8, x1 + 8, y0 - 8, y1 + 8, z0 - 8, z1 + 8};
        Long2IntOpenHashMap price = new Long2IntOpenHashMap();
        price.defaultReturnValue(Integer.MAX_VALUE);
        Long2LongOpenHashMap fromWhere = new Long2LongOpenHashMap();
        Long2DoubleOpenHashMap feet = new Long2DoubleOpenHashMap();
        LongOpenHashSet ready = new LongOpenHashSet();
        LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
        long startN = borya.asLong();
        price.put(startN, 0);
        feet.put(startN, Terrain.footHeight((BlockView)world3, borya));
        queue.enqueue(startN);
        while (!queue.isEmpty()) {
            long toward = queue.dequeueLong();
            if (!ready.add(toward)) continue;
            BlockPos hereTo = BlockPos.fromLong((long)toward);
            int ts = price.get(toward);
            if (ready.size() > 20000 || Breach.street(world3, hereTo, bound, angry2)) {
                return Breach.result(world3, toward, ts, fromWhere, home, ready.size(), price);
            }
            double feetHereTo = feet.get(toward);
            for (Direction move2 : Direction.Type.HORIZONTAL) {
                if (Breach.doorBothers(world3, hereTo, move2, true)) continue;
                BlockPos column = hereTo.offset(move2.getOpposite());
                for (int dy = -1; dy <= falls + 1 && (dy < 2 || Terrain.clearBand((BlockView)world3, hereTo, feetHereTo, (double)(hereTo.getY() + dy) + 1.95)); ++dy) {
                    int newName;
                    double h;
                    double feetFromThere;
                    BlockPos fromThere = column.up(dy);
                    long o = fromThere.asLong();
                    if (ready.contains(o) || past.contains(fromThere)) continue;
                    if (feet.containsKey(o)) {
                        feetFromThere = feet.get(o);
                    } else {
                        feetFromThere = Breach.feet(world3, fromThere);
                        feet.put(o, feetFromThere);
                    }
                    if (Double.isNaN(feetFromThere) || (h = feetHereTo - feetFromThere) > 1.125 || h > 0.6 && !Terrain.clearBand((BlockView)world3, fromThere, feetFromThere, feetHereTo + 1.95) || -h > (double)falls || -h > 0.6 && !Terrain.clearBand((BlockView)world3, hereTo, feetHereTo, feetFromThere + 1.95) || Breach.doorBothers(world3, fromThere, move2, false) || (newName = ts + (Breach.doorHome(world3, fromThere, home) ? 1 : 0)) >= price.get(o)) continue;
                    price.put(o, newName);
                    fromWhere.put(o, toward);
                    if (newName == ts) {
                        queue.enqueueFirst(o);
                        continue;
                    }
                    queue.enqueue(o);
                }
            }
        }
        return new Result(Kind.CLOSES, null, null, ready.size());
    }

    private static Result result(ServerWorld world3, long end, int price, Long2LongOpenHashMap fromWhere, Set<BlockPos> home, int cell2, Long2IntOpenHashMap PRICE) {
        if (price == 0) {
            return new Result(Kind.HOLE, null, null, cell2);
        }
        long toward = end;
        while (fromWhere.containsKey(toward)) {
            BlockPos fromInside;
            BlockPos where = BlockPos.fromLong((long)toward);
            BlockPos blockPos = fromInside = Breach.doorHome(world3, where, home) ? Breach.fromInside(world3, where, home, PRICE) : null;
            if (fromInside != null) {
                return new Result(Kind.DOOR, where, fromInside, cell2);
            }
            toward = fromWhere.get(toward);
        }
        return new Result(Kind.HOLE, null, null, cell2);
    }

    private static BlockPos fromInside(ServerWorld world3, BlockPos door, Set<BlockPos> home, Long2IntOpenHashMap PRICE) {
        Direction along = (Direction)world3.getBlockState(door).get((Property)DoorBlock.FACING);
        int own2 = PRICE.get(door.asLong());
        BlockPos best = null;
        int cheaper = own2;
        for (BlockPos nearby : new BlockPos[]{door.offset(along), door.offset(along.getOpposite())}) {
            int ts = PRICE.get(nearby.asLong());
            if (!home.contains(nearby) || ts >= cheaper) continue;
            cheaper = ts;
            best = nearby;
        }
        return best;
    }

    private static boolean street(ServerWorld world3, BlockPos where, int[] bound, List<BlockPos> angry2) {
        int x = where.getX();
        int y = where.getY();
        int z = where.getZ();
        if (x < bound[0] || x > bound[1] || y < bound[2] || y > bound[3] || z < bound[4] || z > bound[5]) {
            return true;
        }
        for (BlockPos z2 : angry2) {
            if (Math.abs(x - z2.getX()) > 1 || Math.abs(z - z2.getZ()) > 1 || Math.abs(y - z2.getY()) > 2) continue;
            return true;
        }
        for (Direction toward : Direction.Type.HORIZONTAL) {
            if (world3.getChunkManager().getWorldChunk(x + toward.getOffsetX() >> 4, z + toward.getOffsetZ() >> 4) != null) continue;
            return true;
        }
        return false;
    }

    private static double feet(ServerWorld world3, BlockPos where) {
        BlockState s = world3.getBlockState(where);
        if (Breach.closesGate(s) || Breach.closesGate(world3.getBlockState(where.up())) || s.getBlock() instanceof DoorBlock && s.get((Property)DoorBlock.HALF) == DoubleBlockHalf.UPPER || world3.getBlockState(where.down()).getBlock() instanceof DoorBlock) {
            return Double.NaN;
        }
        boolean may = Terrain.wet(s) ? !Terrain.wet((BlockView)world3, where.up()) && Terrain.fits((BlockView)world3, where, 1.95, s) : Terrain.fits((BlockView)world3, where, 1.95, s) && Terrain.supported((BlockView)world3, where, s);
        return may ? Terrain.footHeight((BlockView)world3, where, s) : Double.NaN;
    }

    private static boolean closesGate(BlockState s) {
        return s.getBlock() instanceof FenceGateBlock && (Boolean)s.get((Property)FenceGateBlock.OPEN) == false;
    }

    private static boolean doorBothers(ServerWorld world3, BlockPos cell, Direction move2, boolean enters) {
        return Terrain.doorBars((BlockView)world3, cell, move2, enters, 0.6) || Terrain.doorBars((BlockView)world3, cell.up(), move2, enters, 0.6);
    }

    static boolean doorHome(ServerWorld world3, BlockPos where, Set<BlockPos> home) {
        BlockState s = world3.getBlockState(where);
        if (!Terrain.openableDoor(s) || s.get((Property)DoorBlock.HALF) != DoubleBlockHalf.LOWER || !((Boolean)s.get((Property)DoorBlock.OPEN)).booleanValue()) {
            return false;
        }
        Direction along = (Direction)s.get((Property)DoorBlock.FACING);
        return home.contains(where.offset(along)) || home.contains(where.offset(along.getOpposite()));
    }

    public record Result(Kind kind, BlockPos door, BlockPos fromInside, int cell2) {
    }

    public static enum Kind {
        CLOSES,
        HOLE,
        DOOR;

    }
}

