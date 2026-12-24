package net.donila.friend.task;

import it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.List;
import java.util.Set;
import net.donila.friend.move.Terrain;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

public final class Breach {
    static final double GROWTH = 1.95;
    static final double WIDTH = 0.6;
    static final double STEP2 = 0.6;
    static final double JUMP = 1.125;
    static final int STREET = 8;
    static final int CELL2 = 20000;

    private Breach() {
    }

    public static Breach.Result found(ServerLevel world3, BlockPos borya, Set<BlockPos> home, List<BlockPos> angry2, int falls, Set<BlockPos> past) {
        if (home.isEmpty()) {
            return new Breach.Result(Breach.Kind.CLOSES, null, null, 0);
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
        feet.put(startN, Terrain.footHeight(world3, borya));
        queue.enqueue(startN);

        while (!queue.isEmpty()) {
            long toward = queue.dequeueLong();
            if (ready.add(toward)) {
                BlockPos hereTo = BlockPos.of(toward);
                int ts = price.get(toward);
                if (ready.size() > 20000 || street(world3, hereTo, bound, angry2)) {
                    return result(world3, toward, ts, fromWhere, home, ready.size(), price);
                }

                double feetHereTo = feet.get(toward);

                for (Direction move2 : Plane.HORIZONTAL) {
                    if (!doorBothers(world3, hereTo, move2, true)) {
                        BlockPos column = hereTo.relative(move2.getOpposite());

                        for (int dy = -1; dy <= falls + 1 && (dy < 2 || Terrain.clearBand(world3, hereTo, feetHereTo, hereTo.getY() + dy + 1.95)); dy++) {
                            BlockPos fromThere = column.above(dy);
                            long o = fromThere.asLong();
                            if (!ready.contains(o) && !past.contains(fromThere)) {
                                double feetFromThere;
                                if (feet.containsKey(o)) {
                                    feetFromThere = feet.get(o);
                                } else {
                                    feetFromThere = feet(world3, fromThere);
                                    feet.put(o, feetFromThere);
                                }

                                if (!Double.isNaN(feetFromThere)) {
                                    double h = feetHereTo - feetFromThere;
                                    if (!(h > 1.125)
                                        && (!(h > 0.6) || Terrain.clearBand(world3, fromThere, feetFromThere, feetHereTo + 1.95))
                                        && !(-h > falls)
                                        && (!(-h > 0.6) || Terrain.clearBand(world3, hereTo, feetHereTo, feetFromThere + 1.95))
                                        && !doorBothers(world3, fromThere, move2, false)) {
                                        int newName = ts + (doorHome(world3, fromThere, home) ? 1 : 0);
                                        if (newName < price.get(o)) {
                                            price.put(o, newName);
                                            fromWhere.put(o, toward);
                                            if (newName == ts) {
                                                queue.enqueueFirst(o);
                                            } else {
                                                queue.enqueue(o);
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return new Breach.Result(Breach.Kind.CLOSES, null, null, ready.size());
    }

    private static Breach.Result result(ServerLevel world3, long end, int price, Long2LongOpenHashMap fromWhere, Set<BlockPos> home, int cell2, Long2IntOpenHashMap PRICE) {
        if (price == 0) {
            return new Breach.Result(Breach.Kind.HOLE, null, null, cell2);
        }

        long toward = end;

        while (fromWhere.containsKey(toward)) {
            BlockPos where = BlockPos.of(toward);
            BlockPos fromInside = doorHome(world3, where, home) ? fromInside(world3, where, home, PRICE) : null;
            if (fromInside != null) {
                return new Breach.Result(Breach.Kind.DOOR, where, fromInside, cell2);
            }

            toward = fromWhere.get(toward);
        }

        return new Breach.Result(Breach.Kind.HOLE, null, null, cell2);
    }

    private static BlockPos fromInside(ServerLevel world3, BlockPos door, Set<BlockPos> home, Long2IntOpenHashMap PRICE) {
        Direction along = (Direction)world3.getBlockState(door).getValue(DoorBlock.FACING);
        int own2 = PRICE.get(door.asLong());
        BlockPos best = null;
        int cheaper = own2;

        for (BlockPos nearby : new BlockPos[]{door.relative(along), door.relative(along.getOpposite())}) {
            int ts = PRICE.get(nearby.asLong());
            if (home.contains(nearby) && ts < cheaper) {
                cheaper = ts;
                best = nearby;
            }
        }

        return best;
    }

    private static boolean street(ServerLevel world3, BlockPos where, int[] bound, List<BlockPos> angry2) {
        int x = where.getX();
        int y = where.getY();
        int z = where.getZ();
        if (x >= bound[0] && x <= bound[1] && y >= bound[2] && y <= bound[3] && z >= bound[4] && z <= bound[5]) {
            for (BlockPos z2 : angry2) {
                if (Math.abs(x - z2.getX()) <= 1 && Math.abs(z - z2.getZ()) <= 1 && Math.abs(y - z2.getY()) <= 2) {
                    return true;
                }
            }

            for (Direction toward : Plane.HORIZONTAL) {
                if (world3.getChunkSource().getChunkNow(x + toward.getStepX() >> 4, z + toward.getStepZ() >> 4) == null) {
                    return true;
                }
            }

            return false;
        } else {
            return true;
        }
    }

    private static double feet(ServerLevel world3, BlockPos where) {
        BlockState s = world3.getBlockState(where);
        if (!closesGate(s)
            && !closesGate(world3.getBlockState(where.above()))
            && (!(s.getBlock() instanceof DoorBlock) || s.getValue(DoorBlock.HALF) != DoubleBlockHalf.UPPER)
            && !(world3.getBlockState(where.below()).getBlock() instanceof DoorBlock)) {
            boolean may = Terrain.wet(s)
                ? !Terrain.wet(world3, where.above()) && Terrain.fits(world3, where, 1.95, s)
                : Terrain.fits(world3, where, 1.95, s) && Terrain.supported(world3, where, s);
            return may ? Terrain.footHeight(world3, where, s) : Double.NaN;
        } else {
            return Double.NaN;
        }
    }

    private static boolean closesGate(BlockState s) {
        return s.getBlock() instanceof FenceGateBlock && !(Boolean)s.getValue(FenceGateBlock.OPEN);
    }

    private static boolean doorBothers(ServerLevel world3, BlockPos cell, Direction move2, boolean enters) {
        return Terrain.doorBars(world3, cell, move2, enters, 0.6) || Terrain.doorBars(world3, cell.above(), move2, enters, 0.6);
    }

    static boolean doorHome(ServerLevel world3, BlockPos where, Set<BlockPos> home) {
        BlockState s = world3.getBlockState(where);
        if (Terrain.openableDoor(s) && s.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER && (Boolean)s.getValue(DoorBlock.OPEN)) {
            Direction along = (Direction)s.getValue(DoorBlock.FACING);
            return home.contains(where.relative(along)) || home.contains(where.relative(along.getOpposite()));
        } else {
            return false;
        }
    }

    public enum Kind {
        CLOSES,
        HOLE,
        DOOR;
    }

    public record Result(Breach.Kind kind, BlockPos door, BlockPos fromInside, int cell2) {
    }
}
