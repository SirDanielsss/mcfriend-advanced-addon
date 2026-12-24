package net.donila.friend.task;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.Set;
import net.donila.friend.diary.Where;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap.Types;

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

    static boolean opens(ServerLevel world3, BlockPos toward) {
        return world3.isLoaded(toward) && world3.getBlockState(toward).getCollisionShape(world3, toward).isEmpty();
    }

    public static HostileMove offFrom(ServerLevel world3, BlockPos fromWhere, BlockPos borya) {
        HostileMove move2 = new HostileMove();
        LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
        MutableBlockPos toward = new MutableBlockPos();
        long feet = borya.asLong();
        long head = borya.above().asLong();

        for (int dy = 0; dy <= 1; dy++) {
            toward.set(fromWhere.getX(), fromWhere.getY() + dy, fromWhere.getZ());
            if (opens(world3, toward) && underRoof(world3, toward)) {
                move2.step.put(toward.asLong(), 0);
                queue.enqueue(toward.asLong());
            }
        }

        while (!queue.isEmpty() && move2.step.size() < 8000) {
            long there = queue.dequeueLong();
            int step2 = move2.step.get(there);
            int x = BlockPos.getX(there);
            int y = BlockPos.getY(there);
            int z = BlockPos.getZ(there);
            if (there == feet || there == head) {
                move2.common = true;
            }

            for (Direction d : Direction.values()) {
                int nx = x + d.getStepX();
                int ny = y + d.getStepY();
                int nz = z + d.getStepZ();
                if (Math.abs(nx - fromWhere.getX()) <= 24 && Math.abs(ny - fromWhere.getY()) <= 24 && Math.abs(nz - fromWhere.getZ()) <= 24) {
                    long thereTo = BlockPos.asLong(nx, ny, nz);
                    if (!move2.step.containsKey(thereTo)) {
                        toward.set(nx, ny, nz);
                        if (opens(world3, toward) && underRoof(world3, toward)) {
                            move2.step.put(thereTo, step2 + 1);
                            queue.enqueue(thereTo);
                        }
                    }
                }
            }
        }

        return move2;
    }

    private static boolean underRoof(ServerLevel world3, BlockPos toward) {
        return toward.getY() < world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, toward.getX(), toward.getZ())
            || toward.getY() < Where.terrain(world3, toward.getX(), toward.getZ(), Types.OCEAN_FLOOR_WG);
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
            LongIterator nearest = this.step.keySet().iterator();

            while (nearest.hasNext()) {
                long toward = (Long)nearest.next();
                this.pillar.add((long)BlockPos.getX(toward) << 32 | BlockPos.getZ(toward) & 4294967295L);
            }
        }

        double nearest = Double.MAX_VALUE;
        LongIterator var5 = this.pillar.iterator();

        while (var5.hasNext()) {
            long with = (Long)var5.next();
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
            double dx = BlockPos.getX(toward) - x;
            double dy = BlockPos.getY(toward) - y;
            double dz = BlockPos.getZ(toward) - z;
            nearest = Math.min(nearest, dx * dx + dy * dy + dz * dz);
        }

        return Math.sqrt(nearest);
    }

    public int step2(BlockPos toward) {
        return this.step.get(toward.asLong());
    }

    public void wall2(ServerLevel world3, int stone2, Set<BlockPos> whereTo) {
        Long2IntOpenHashMap layer2 = new Long2IntOpenHashMap();
        layer2.defaultReturnValue(-1);
        LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
        MutableBlockPos toward = new MutableBlockPos();
        LongIterator there = this.step.keySet().iterator();

        while (there.hasNext()) {
            long cell = (Long)there.next();
            queue.enqueue(cell);
            layer2.put(cell, 0);
        }

        while (!queue.isEmpty()) {
            long hereValue = queue.dequeueLong();
            int DEEPER = layer2.get(hereValue);
            if (DEEPER < stone2) {
                int x = BlockPos.getX(hereValue);
                int y = BlockPos.getY(hereValue);
                int z = BlockPos.getZ(hereValue);

                for (Direction d : Direction.values()) {
                    long thereTo = BlockPos.asLong(x + d.getStepX(), y + d.getStepY(), z + d.getStepZ());
                    if (!layer2.containsKey(thereTo)) {
                        toward.set(x + d.getStepX(), y + d.getStepY(), z + d.getStepZ());
                        if (!opens(world3, toward)) {
                            layer2.put(thereTo, DEEPER + 1);
                            queue.enqueue(thereTo);
                            whereTo.add(toward.immutable());
                        }
                    }
                }
            }
        }
    }
}
