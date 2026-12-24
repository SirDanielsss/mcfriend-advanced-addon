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
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;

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
    private final ServerLevel world3;
    private final BoryaEntity who;
    private final OwnMine mine;
    private final BlockPos startN;
    private final List<HostileMove> move22;
    private final List<Vec3> angry2;
    private final Heat heat;
    private final Placed your;
    private final PriorityQueue<Passage.Node> queue = new PriorityQueue<>();
    private final Map<Long, Integer> best = new HashMap<>();
    private final Map<Long, Long> fromWhere = new HashMap<>();
    private final Map<Long, Integer> empty = new HashMap<>();
    private final Map<Long, Integer> floor22 = new HashMap<>();
    private final Map<Long, Integer> top2 = new HashMap<>();
    private final MutableBlockPos cell = new MutableBlockPos();
    private int number;
    private int node;
    private boolean ready;
    private List<BlockPos> path;
    private boolean toGround;
    private long height = -1L;
    private int heightY;

    Passage(ServerLevel world3, BoryaEntity who, OwnMine mine, BlockPos startN, List<HostileMove> move22, List<Vec3> angry2) {
        this.world3 = world3;
        this.who = who;
        this.mine = mine;
        this.startN = startN.immutable();
        this.move22 = List.copyOf(move22);
        this.angry2 = List.copyOf(angry2);
        this.heat = Heat.of(world3);
        this.your = Placed.of(world3);
        this.heightY = startN.getY();
        long key = this.key(startN.getX(), startN.getY(), startN.getZ());
        this.best.put(key, 0);
        this.queue.add(new Passage.Node(this.rate(startN.getX(), startN.getY(), startN.getZ()), 0, key, this.number++));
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
        for (int i = 0; i < budget && !this.ready; i++) {
            Passage.Node by = this.queue.poll();
            if (by == null || this.node++ > 150000) {
                if (this.height >= 0L && this.heightY >= this.startN.getY() + 6) {
                    this.withTake(this.height);
                } else {
                    this.ready = true;
                    this.path = null;
                }

                return true;
            }

            if (this.best.getOrDefault(by.key, Integer.MAX_VALUE) >= by.price) {
                int x = this.x(by.key);
                int y = this.y(by.key);
                int z = this.z(by.key);
                if (this.onPrepGround(x, y, z)) {
                    this.toGround = true;
                    this.withTake(by.key);
                    return true;
                }

                if (y > this.heightY) {
                    this.heightY = y;
                    this.height = by.key;
                }

                if (x == this.startN.getX() && z == this.startN.getZ() && y <= this.startN.getY()) {
                    int block = this.empty(x, y - 1, z);
                    if (block != -1 && this.floor2(x, y - 1, z) == 0 && !this.heat2(x, y - 1, z)) {
                        this.opens2(by, x, y - 1, z, by.price + block + 6 + 20);
                    }
                }

                for (int[] with : SIDES) {
                    int nx = x + with[0];
                    int nz = z + with[1];
                    if (Math.abs(nx - this.startN.getX()) <= 40 && Math.abs(nz - this.startN.getZ()) <= 40) {
                        int feet = this.empty(nx, y, nz);
                        int head = this.empty(nx, y + 1, nz);
                        if (feet != -1 && head != -1) {
                            int floor2 = this.floor2(nx, y, nz);
                            if (floor2 != -1 && !this.heat2(nx, y, nz)) {
                                this.opens2(by, nx, y, nz, by.price + feet + head + floor2 + 6);
                            }
                        }

                        if (head != -1
                            && (
                                by.key != this.key(this.startN.getX(), this.startN.getY(), this.startN.getZ())
                                    || !this.spills(x, y + 2, z) && !this.spills(x, y + 3, z)
                            )) {
                            int aboveSelf = this.empty(x, y + 2, z);
                            int higher = this.empty(nx, y + 2, nz);
                            if (aboveSelf != -1 && higher != -1) {
                                int floor2 = this.floor2(nx, y + 1, nz);
                                if (floor2 != -1 && !this.heat2(nx, y + 1, nz)) {
                                    this.opens2(by, nx, y + 1, nz, by.price + aboveSelf + head + higher + floor2 + 6);
                                }
                            }
                        }

                        if (feet != -1 && head != -1) {
                            int lower = this.empty(nx, y - 1, nz);
                            if (lower != -1) {
                                int floor2 = this.floor2(nx, y - 1, nz);
                                if (floor2 != -1 && !this.heat2(nx, y - 1, nz)) {
                                    this.opens2(by, nx, y - 1, nz, by.price + feet + head + lower + floor2 + 6);
                                }
                            }
                        }
                    }
                }
            }
        }

        return this.ready;
    }

    private void opens2(Passage.Node offFrom, int x, int y, int z, int price) {
        long key = this.key(x, y, z);
        if (price < this.best.getOrDefault(key, Integer.MAX_VALUE)) {
            this.best.put(key, price);
            this.fromWhere.put(key, offFrom.key);
            this.queue.add(new Passage.Node(price + this.rate(x, y, z), price, key, this.number++));
        }
    }

    private int rate(int x, int y, int z) {
        return Math.max(0, this.top(x, z) - y) * 110;
    }

    private void withTake(long key) {
        List<BlockPos> path = new ArrayList<>();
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
        return (long)(x - this.startN.getX() + 64) << 32 | (long)(z - this.startN.getZ() + 64) << 16 | y + 128;
    }

    private int x(long key) {
        return (int)(key >> 32 & 65535L) - 64 + this.startN.getX();
    }

    private int z(long key) {
        return (int)(key >> 16 & 65535L) - 64 + this.startN.getZ();
    }

    private int y(long key) {
        return (int)(key) - 128;
    }

    private int top(int x, int z) {
        long key = (long)x << 32 ^ z & 4294967295L;
        Integer wasThere = this.top2.get(key);
        if (wasThere != null) {
            return wasThere;
        }

        int top = this.world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        this.top2.put(key, top);
        return top;
    }

    private boolean onPrepGround(int x, int y, int z) {
        if (y >= this.top(x, z) && y >= Where.terrain(this.world3, x, z, Types.OCEAN_FLOOR_WG)) {
            for (Vec3 z2 : this.angry2) {
                if (z2.distanceToSqr(x + 0.5, y, z + 0.5) < 144.0) {
                    return false;
                }
            }

            for (HostileMove move2 : this.move22) {
                if (move2.toCell(x, y, z) < 8.0) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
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
        MutableBlockPos p = this.cell.set(x, y, z);
        if (y - 1 > this.world3.getMinBuildHeight() && y + 2 < this.world3.getMaxBuildHeight() && this.world3.isLoaded(p)) {
            BlockState s = this.world3.getBlockState(p);
            if (!s.getFluidState().isEmpty()) {
                return -1;
            }

            if (Route.empty(this.world3, p, s)) {
                if (Route.harms(s)) {
                    return -1;
                }

                for (HostileMove move2 : this.move22) {
                    if (move2.exists(p)) {
                        return -1;
                    }
                }

                return 0;
            } else {
                return !Route.breaks(this.world3, this.who, this.mine, this.your, p, s, true) ? -1 : 6 + (int)(s.getDestroySpeed(this.world3, p) * 8.0F);
            }
        } else {
            return -1;
        }
    }

    private int floor2(int x, int y, int z) {
        long key = this.key(x, y, z);
        Integer was = this.floor22.get(key);
        if (was != null) {
            return was;
        }

        MutableBlockPos p = this.cell.set(x, y - 1, z);
        BlockState floor2 = this.world3.getBlockState(p);
        int price;
        if (!floor2.getFluidState().isEmpty() || floor2.is(Blocks.MAGMA_BLOCK)) {
            price = -1;
        } else if (floor2.isFaceSturdy(this.world3, p, Direction.UP)) {
            price = 0;
        } else {
            price = Route.empty(this.world3, p, floor2) ? 30 : -1;
        }

        this.floor22.put(key, price);
        return price;
    }

    private boolean spills(int x, int y, int z) {
        return this.world3.getBlockState(this.cell.set(x, y, z)).getBlock() instanceof FallingBlock;
    }

    private boolean heat2(int x, int y, int z) {
        for (int yy = y; yy <= y + 1; yy++) {
            if (Route.heatAfter(this.world3, this.heat, this.cell.set(x, yy, z)) <= 3) {
                return true;
            }
        }

        return false;
    }

    private record Node(int rate, int price, long key, int number) implements Comparable<Passage.Node> {
        public int compareTo(Passage.Node other) {
            return this.rate != other.rate ? Integer.compare(this.rate, other.rate) : Integer.compare(this.number, other.number);
        }
    }
}
