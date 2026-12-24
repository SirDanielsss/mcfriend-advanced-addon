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
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.Placed;
import net.donila.friend.move.Heat;
import net.donila.friend.move.Terrain;
import net.donila.friend.task.Pickaxe;
import net.donila.friend.task.Underground;
import net.donila.friend.task.OwnMine;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.FluidTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;

final class Route {
    static final int BOX = 40;
    static final int TURNS = 300;
    static final int SLIPPED_UNDER = 30;
    static final int PLATFORM = 30;
    static final int CAVE = 30;
    static final int WEIGHT = 110;
    static final int NODE = 120000;
    private static final int[][] SIDES = new int[][]{{1, 0}, {0, 1}, {-1, 0}, {0, -1}};
    private static final int CANNOT = -1;
    private final ServerWorld world3;
    private final BoryaEntity who;
    private final OwnMine mine;
    private final BlockPos startN;
    private final int goalsY;
    private final Heat heat;
    private final Placed your;
    private final PriorityQueue<Node> queue = new PriorityQueue();
    private final Map<Long, Integer> best = new HashMap<Long, Integer>();
    private final Map<Long, Long> fromWhere = new HashMap<Long, Long>();
    private final Map<Long, Integer> column2 = new HashMap<Long, Integer>();
    private final BlockPos.Mutable cell = new BlockPos.Mutable();
    private int number;
    private int node;
    private boolean ready;
    private List<BlockPos> path;
    private long deeper = -1L;
    private int deeperY;
    private boolean toGoals;

    Route(ServerWorld world3, BoryaEntity who, OwnMine mine, BlockPos startN, int dir, int goalsY) {
        this.world3 = world3;
        this.who = who;
        this.mine = mine;
        this.startN = startN.toImmutable();
        this.goalsY = goalsY;
        this.heat = Heat.of((BlockView)world3);
        this.your = Placed.of(world3);
        this.deeperY = startN.getY();
        for (int d = 0; d < 4; ++d) {
            if (dir >= 0 && d == (dir + 2) % 4) continue;
            long key = this.key(startN.getX(), startN.getY(), startN.getZ(), d, 0);
            int price = dir >= 0 && d != dir ? 300 : 0;
            this.best.put(key, price);
            this.queue.add(new Node(price + (startN.getY() - goalsY) * 110, price, key, this.number++));
        }
        if (startN.getY() <= goalsY) {
            this.ready = true;
            this.path = new ArrayList<BlockPos>();
        }
    }

    static int sides(BlockPos offFrom, BlockPos toward) {
        for (int d = 0; d < 4; ++d) {
            if (toward.getX() - offFrom.getX() != SIDES[d][0] || toward.getZ() - offFrom.getZ() != SIDES[d][1]) continue;
            return d;
        }
        return -1;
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

    boolean toGoals() {
        return this.toGoals;
    }

    boolean step2(int budget) {
        for (int i = 0; i < budget && !this.ready; ++i) {
            Node by = this.queue.poll();
            if (by == null || this.node++ > 120000) {
                if (this.deeper >= 0L && this.deeperY <= this.startN.getY() - 4) {
                    this.withTake(this.deeper);
                } else {
                    this.ready = true;
                    this.path = null;
                }
                return true;
            }
            if (this.best.getOrDefault(by.key, Integer.MAX_VALUE) < by.price) continue;
            int x = this.x(by.key);
            int y = this.y(by.key);
            int z = this.z(by.key);
            int d = (int)(by.key >> 2 & 3L);
            int evenly = (int)(by.key & 3L);
            if (y <= this.goalsY) {
                this.toGoals = true;
                this.withTake(by.key);
                return true;
            }
            if (y < this.deeperY) {
                this.deeperY = y;
                this.deeper = by.key;
            }
            for (int turns = 0; turns < 3; ++turns) {
                int straight;
                int down;
                int nd = turns == 0 ? d : (turns == 1 ? (d + 1) % 4 : (d + 3) % 4);
                int nx = x + SIDES[nd][0];
                int nz = z + SIDES[nd][1];
                if (Math.abs(nx - this.startN.getX()) > 40 || Math.abs(nz - this.startN.getZ()) > 40) continue;
                int over = turns == 0 ? 0 : 300;
                int dangerousLower = this.mine.priceDanger(nx, y - 1, nz, this.startN);
                int n = down = dangerousLower < 0 ? -1 : this.column(nx, y - 1, nz, 3);
                if (down != -1) {
                    this.opens2(by, this.key(nx, y - 1, nz, nd, 0), by.price + down + 6 + over + dangerousLower, y - 1);
                }
                if (evenly >= 3) continue;
                int dangerousThere = this.mine.priceDanger(nx, y, nz, this.startN);
                int n2 = straight = dangerousThere < 0 ? -1 : this.column(nx, y, nz, 2);
                if (straight == -1) continue;
                this.opens2(by, this.key(nx, y, nz, nd, evenly + 1), by.price + straight + 30 + over + dangerousThere, y);
            }
        }
        return this.ready;
    }

    private void opens2(Node offFrom, long key, int price, int y) {
        if (price >= this.best.getOrDefault(key, Integer.MAX_VALUE)) {
            return;
        }
        this.best.put(key, price);
        this.fromWhere.put(key, offFrom.key);
        this.queue.add(new Node(price + Math.max(0, y - this.goalsY) * 110, price, key, this.number++));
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
        this.path = this.overlapped(path) ? null : path;
    }

    private boolean overlapped(List<BlockPos> path) {
        HashMap<Long, List> pillar = new HashMap<Long, List>();
        for (BlockPos with : path) {
            pillar.computeIfAbsent((long)with.getX() << 32 ^ (long)with.getZ() & 0xFFFFFFFFL, toward -> new ArrayList()).add(with.getY());
        }
        for (List height : pillar.values()) {
            Collections.sort(height);
            for (int i = 1; i < height.size(); ++i) {
                if ((Integer)height.get(i) - (Integer)height.get(i - 1) >= 5) continue;
                return true;
            }
        }
        return false;
    }

    private long key(int x, int y, int z, int d, int evenly) {
        long dx = x - this.startN.getX() + 64;
        long dz = z - this.startN.getZ() + 64;
        long dy = y + 128;
        return dx << 24 | dz << 16 | dy << 4 | (long)d << 2 | (long)evenly;
    }

    private int x(long key) {
        return (int)(key >> 24 & 0xFFL) - 64 + this.startN.getX();
    }

    private int z(long key) {
        return (int)(key >> 16 & 0xFFL) - 64 + this.startN.getZ();
    }

    private int y(long key) {
        return (int)(key >> 4 & 0xFFFL) - 128;
    }

    private int column(int x, int y, int z, int height) {
        long key = (long)(x - this.startN.getX() + 64) << 24 | (long)(z - this.startN.getZ() + 64) << 16 | (long)(y + 128) << 4 | (long)height;
        Integer was = this.column2.get(key);
        if (was != null) {
            return was;
        }
        int price = this.counts(x, y, z, height);
        this.column2.put(key, price);
        return price;
    }

    private int counts(int x, int y, int z, int height) {
        BlockPos.Mutable p = this.cell;
        p.set(x, y, z);
        if (y - 1 <= 0 || !this.world3.canSetBlock((BlockPos)p)) {
            return -1;
        }
        int price = 0;
        for (int yy = y + height - 1; yy >= y; --yy) {
            p.set(x, yy, z);
            BlockState s = this.world3.getBlockState((BlockPos)p);
            if (!s.getFluidState().isEmpty()) {
                return -1;
            }
            if (Route.empty(this.world3, (BlockPos)p, s)) {
                if (Route.harms(s)) {
                    return -1;
                }
                price += 30;
                continue;
            }
            if (!Route.breaks(this.world3, this.who, this.mine, this.your, (BlockPos)p, s)) {
                return -1;
            }
            price += 6 + (int)(s.getHardness((BlockView)this.world3, (BlockPos)p) * 8.0f);
        }
        p.set(x, y + height, z);
        for (int i = 0; i < 12 && this.world3.getBlockState((BlockPos)p).getBlock() instanceof FallingBlock; ++i) {
            price += 18;
            p.move(Direction.UP);
        }
        p.set(x, y - 1, z);
        BlockState floor2 = this.world3.getBlockState((BlockPos)p);
        if (!floor2.getFluidState().isEmpty() || floor2.isOf(Blocks.MAGMA_BLOCK) || this.mine.own2((BlockPos)p)) {
            return -1;
        }
        if (!floor2.isSideSolidFullSquare((BlockView)this.world3, (BlockPos)p, Direction.UP)) {
            if (!Route.empty(this.world3, (BlockPos)p, floor2)) {
                return -1;
            }
            price += 30;
        }
        for (int yy = y; yy <= y + 1; ++yy) {
            p.set(x, yy, z);
            if (Route.heatAfter(this.world3, this.heat, (BlockPos)p) > 3) continue;
            return -1;
        }
        return price;
    }

    static int heatAfter(ServerWorld world3, Heat heat, BlockPos cell) {
        BlockState s = world3.getBlockState(cell);
        if (s.getFluidState().isEmpty() && Route.empty(world3, cell, s)) {
            return heat.at(cell);
        }
        int best2 = 6;
        BlockPos.Mutable neighbor = new BlockPos.Mutable();
        for (Direction d : Direction.values()) {
            neighbor.set((Vec3i)cell, d);
            BlockState with = world3.getBlockState((BlockPos)neighbor);
            if (with.getFluidState().isIn(FluidTags.LAVA)) {
                return 1;
            }
            if (!with.getFluidState().isEmpty() || !Route.empty(world3, (BlockPos)neighbor, with)) continue;
            best2 = Math.min(best2, heat.at((BlockPos)neighbor) + 1);
        }
        return best2;
    }

    static boolean empty(ServerWorld world3, BlockPos p, BlockState s) {
        return s.isAir() || s.getCollisionShape((BlockView)world3, p).isEmpty();
    }

    static boolean harms(BlockState s) {
        return s.getBlock().isIn(BlockTags.FIRE) || s.isOf(Blocks.COBWEB) || s.isOf(Blocks.SWEET_BERRY_BUSH) || s.isOf(Blocks.WITHER_ROSE) || false;
    }

    static boolean breaks(ServerWorld world3, BoryaEntity who, OwnMine mine, Placed your, BlockPos p, BlockState s) {
        return Route.breaks(world3, who, mine, your, p, s, false);
    }

    static boolean breaks(ServerWorld world3, BoryaEntity who, OwnMine mine, Placed your, BlockPos p, BlockState s, boolean ownFloor) {
        if (s.getHardness((BlockView)world3, p) < 0.0f || !ownFloor && mine.floor2(p) || your.exists(p) || mine.notDig().contains(p) || Terrain.leaky((BlockView)world3, p, s)) {
            return false;
        }
        if (Underground.ore(s) != null) {
            return Pickaxe.alongSkill(s) && Pickaxe.existsThan(who, s);
        }
        return Terrain.natural(s) || s.getBlock() == Blocks.AIR /* copper cut */ || s.isOf(Blocks.BASALT) || (s.isOf(Blocks.TERRACOTTA)) || s.isOf(Blocks.SANDSTONE) || s.isOf(Blocks.RED_SANDSTONE) || s.isOf(Blocks.COBBLESTONE);
    }

    private record Node(int rate, int price, long key, int number) implements Comparable<Node>
    {
        @Override
        public int compareTo(Node other) {
            return this.rate != other.rate ? Integer.compare(this.rate, other.rate) : Integer.compare(this.number, other.number);
        }
    }
}

