/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.Placed;
import net.donila.friend.move.Heat;
import net.donila.friend.task.OwnMine;
import net.donila.friend.task.Route;
import net.donila.friend.task.HostileMove;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.Heightmap;

final class Passage {
    static final int BOX = 40;
    static final int NODE = 150000;
    static final int WEIGHT = 110;
    static final int STEP2 = 6;
    static final int SLIPPED_UNDER = 30;
    static final int UNDER_ONESELF = 20;
    static final double OFF_FROM_MOVE = 8.0;
    static final double OFF_FROM_ANGRY = 12.0;
    static final int WANTED_ON_PREP = 6;
    private static final int[][] SIDES = new int[][]{{1, 0}, {0, 1}, {-1, 0}, {0, -1}};
    private static final int CANNOT = -1;
    private final ServerWorld world3;
    private final BoryaEntity who;
    private final OwnMine mine;
    private final BlockPos startN;
    private final List<HostileMove> move22;
    private final List<Vec3d> angry2;
    private final Heat heat;
    private final Placed your;
    private final PriorityQueue<Node> queue = new PriorityQueue();
    private final Map<Long, Integer> best = new HashMap<Long, Integer>();
    private final Map<Long, Long> fromWhere = new HashMap<Long, Long>();
    private final Map<Long, Integer> empty = new HashMap<Long, Integer>();
    private final Map<Long, Integer> floor22 = new HashMap<Long, Integer>();
    private final Map<Long, Integer> top2 = new HashMap<Long, Integer>();
    private final BlockPos.Mutable cell = new BlockPos.Mutable();
    private int number;
    private int node;
    private boolean ready;
    private List<BlockPos> path;
    private boolean toGround;
    private long height = -1L;
    private int heightY;

    Passage(ServerWorld world3, BoryaEntity who, OwnMine mine, BlockPos startN, List<HostileMove> move22, List<Vec3d> angry2) {
        this.world3 = world3;
        this.who = who;
        this.mine = mine;
        this.startN = startN.toImmutable();
        this.move22 = List.copyOf(move22);
        this.angry2 = List.copyOf(angry2);
        this.heat = Heat.of((BlockView)world3);
        this.your = Placed.of(world3);
        this.heightY = startN.getY();
        long key = this.key(startN.getX(), startN.getY(), startN.getZ());
        this.best.put(key, 0);
        this.queue.add(new Node(this.rate(startN.getX(), startN.getY(), startN.getZ()), 0, key, this.number++));
    }

    boolean ready() {
        return this.ready;
    }

    List<BlockPos> path() {
        return this.path;
    }

    int node() {
        return this.node;
    }

    boolean toGround() {
        return this.toGround;
    }

    boolean step2(int budget) {
        for (int i = 0; i < budget && !this.ready; ++i) {
            int block;
            int z;
            int y;
            Node by = this.queue.poll();
            if (by == null || this.node++ > 150000) {
                if (this.height >= 0L && this.heightY >= this.startN.getY() + 6) {
                    this.withTake(this.height);
                } else {
                    this.ready = true;
                    this.path = null;
                }
                return true;
            }
            if (this.best.getOrDefault(by.key, Integer.MAX_VALUE) < by.price) continue;
            int x = this.x(by.key);
            if (this.onPrepGround(x, y = this.y(by.key), z = this.z(by.key))) {
                this.toGround = true;
                this.withTake(by.key);
                return true;
            }
            if (y > this.heightY) {
                this.heightY = y;
                this.height = by.key;
            }
            if (x == this.startN.getX() && z == this.startN.getZ() && y <= this.startN.getY() && (block = this.empty(x, y - 1, z)) != -1 && this.floor2(x, y - 1, z) == 0 && !this.heat2(x, y - 1, z)) {
                this.opens2(by, x, y - 1, z, by.price + block + 6 + 20);
            }
            for (int[] with : SIDES) {
                int floor2;
                int lower;
                int floor22;
                int nx = x + with[0];
                int nz = z + with[1];
                if (Math.abs(nx - this.startN.getX()) > 40 || Math.abs(nz - this.startN.getZ()) > 40) continue;
                int feet = this.empty(nx, y, nz);
                int head = this.empty(nx, y + 1, nz);
                if (feet != -1 && head != -1 && (floor22 = this.floor2(nx, y, nz)) != -1 && !this.heat2(nx, y, nz)) {
                    this.opens2(by, nx, y, nz, by.price + feet + head + floor22 + 6);
                }
                if (head != -1 && (by.key != this.key(this.startN.getX(), this.startN.getY(), this.startN.getZ()) || !this.spills(x, y + 2, z) && !this.spills(x, y + 3, z))) {
                    int floor3;
                    int aboveSelf = this.empty(x, y + 2, z);
                    int higher = this.empty(nx, y + 2, nz);
                    if (aboveSelf != -1 && higher != -1 && (floor3 = this.floor2(nx, y + 1, nz)) != -1 && !this.heat2(nx, y + 1, nz)) {
                        this.opens2(by, nx, y + 1, nz, by.price + aboveSelf + head + higher + floor3 + 6);
                    }
                }
                if (feet == -1 || head == -1 || (lower = this.empty(nx, y - 1, nz)) == -1 || (floor2 = this.floor2(nx, y - 1, nz)) == -1 || this.heat2(nx, y - 1, nz)) continue;
                this.opens2(by, nx, y - 1, nz, by.price + feet + head + lower + floor2 + 6);
            }
        }
        return this.ready;
    }

    private void opens2(Node offFrom, int x, int y, int z, int price) {
        long key = this.key(x, y, z);
        if (price >= this.best.getOrDefault(key, Integer.MAX_VALUE)) {
            return;
        }
        this.best.put(key, price);
        this.fromWhere.put(key, offFrom.key);
        this.queue.add(new Node(price + this.rate(x, y, z), price, key, this.number++));
    }

    private int rate(int x, int y, int z) {
        return Math.max(0, this.top(x, z) - y) * 110;
    }

    private void withTake(long key) {
        ArrayList<BlockPos> path = new ArrayList<BlockPos>();
        Long toward = key;
        while (toward != null && this.fromWhere.containsKey(toward)) {
            path.add(new BlockPos(this.x(toward), this.y(toward), this.z(toward)));
            toward = this.fromWhere.get(toward);
        }
        Collections.reverse(path);
        this.ready = true;
        this.path = path;
    }

    private long key(int x, int y, int z) {
        return (long)(x - this.startN.getX() + 64) << 32 | (long)(z - this.startN.getZ() + 64) << 16 | (long)(y + 128);
    }

    private int x(long key) {
        return (int)(key >> 32 & 0xFFFFL) - 64 + this.startN.getX();
    }

    private int z(long key) {
        return (int)(key >> 16 & 0xFFFFL) - 64 + this.startN.getZ();
    }

    private int y(long key) {
        return (int)(key & 0xFFFFL) - 128;
    }

    private int top(int x, int z) {
        long key = (long)x << 32 ^ (long)z & 0xFFFFFFFFL;
        Integer wasThere = this.top2.get(key);
        if (wasThere != null) {
            return wasThere;
        }
        int top = this.world3.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
        this.top2.put(key, top);
        return top;
    }

    private boolean onPrepGround(int x, int y, int z) {
        if (y < this.top(x, z) || y < Where.terrain(this.world3, x, z, Heightmap.Type.OCEAN_FLOOR_WG)) {
            return false;
        }
        for (Vec3d z2 : this.angry2) {
            if (!(z2.squaredDistanceTo((double)x + 0.5, (double)y, (double)z + 0.5) < 144.0)) continue;
            return false;
        }
        for (HostileMove move2 : this.move22) {
            if (!(move2.toCell(x, y, z) < 8.0)) continue;
            return false;
        }
        return true;
    }

    private int empty(int x, int y, int z) {
        long key = this.key(x, y, z);
        Integer was = this.empty.get(key);
        if (was != null) {
            return was;
        }
        int price = this.counts(x, y, z);
        this.empty.put(key, price);
        return price;
    }

    private int counts(int x, int y, int z) {
        BlockPos.Mutable p = this.cell.set(x, y, z);
        if (y - 1 <= 0 || y + 2 >= this.world3.getHeight() || !this.world3.canSetBlock((BlockPos)p)) {
            return -1;
        }
        BlockState s = this.world3.getBlockState((BlockPos)p);
        if (!s.getFluidState().isEmpty()) {
            return -1;
        }
        if (Route.empty(this.world3, (BlockPos)p, s)) {
            if (Route.harms(s)) {
                return -1;
            }
            for (HostileMove move2 : this.move22) {
                if (!move2.exists((BlockPos)p)) continue;
                return -1;
            }
            return 0;
        }
        if (!Route.breaks(this.world3, this.who, this.mine, this.your, (BlockPos)p, s, true)) {
            return -1;
        }
        return 6 + (int)(s.getHardness((BlockView)this.world3, (BlockPos)p) * 8.0f);
    }

    private int floor2(int x, int y, int z) {
        long key = this.key(x, y, z);
        Integer was = this.floor22.get(key);
        if (was != null) {
            return was;
        }
        BlockPos.Mutable p = this.cell.set(x, y - 1, z);
        BlockState floor2 = this.world3.getBlockState((BlockPos)p);
        int price = !floor2.getFluidState().isEmpty() || floor2.isOf(Blocks.MAGMA_BLOCK) ? -1 : (floor2.isSideSolidFullSquare((BlockView)this.world3, (BlockPos)p, Direction.UP) ? 0 : (Route.empty(this.world3, (BlockPos)p, floor2) ? 30 : -1));
        this.floor22.put(key, price);
        return price;
    }

    private boolean spills(int x, int y, int z) {
        return this.world3.getBlockState((BlockPos)this.cell.set(x, y, z)).getBlock() instanceof FallingBlock;
    }

    private boolean heat2(int x, int y, int z) {
        for (int yy = y; yy <= y + 1; ++yy) {
            if (Route.heatAfter(this.world3, this.heat, (BlockPos)this.cell.set(x, yy, z)) > 3) continue;
            return true;
        }
        return false;
    }

    private record Node(int rate, int price, long key, int number) implements Comparable<Node>
    {
        @Override
        public int compareTo(Node other) {
            return this.rate != other.rate ? Integer.compare(this.rate, other.rate) : Integer.compare(this.number, other.number);
        }
    }
}

