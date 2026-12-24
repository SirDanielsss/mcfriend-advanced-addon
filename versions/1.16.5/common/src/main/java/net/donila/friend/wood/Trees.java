/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.wood;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.donila.friend.home.Placed;
import net.donila.friend.home.Structures;
import net.donila.friend.module.dynamictrees.DynamicTreesModule;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FluidBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

public final class Trees {
    private static final int LOG_MAX = 400;
    private static final int ASIDE = 12;
    private static final int LEAF_MIN = 4;
    private static final int HIVE = 4;
    private static final int CROWN = 6;

    private Trees() {
    }

    public static boolean log(BlockState s) {
        return s.getBlock().isIn(BlockTags.LOGS) || DynamicTreesModule.active() && DynamicTreesModule.branch(s);
    }

    private static boolean harvestLog(BlockState state) {
        return DynamicTreesModule.active() ? DynamicTreesModule.branch(state) : log(state);
    }

    private static boolean harvestBase(ServerWorld level, BlockPos pos, BlockState state) {
        return DynamicTreesModule.active() ? DynamicTreesModule.trunkBase(level, pos, state)
            : !level.getBlockState(pos.down()).isOf(state.getBlock());
    }

    public static boolean aliveLeaf(BlockState s) {
        return DynamicTreesModule.leaves(s) || s.getBlock() instanceof LeavesBlock && s.contains((Property)LeavesBlock.PERSISTENT) && (Boolean)s.get((Property)LeavesBlock.PERSISTENT) == false;
    }

    public static Tree lookOver(ServerWorld world3, BlockPos log, StringBuilder whySo) {
        return Trees.lookOver(world3, log, whySo, false);
    }

    public static Tree lookOver(ServerWorld world3, BlockPos log, StringBuilder whySo, boolean begun) {
        BlockPos b2;
        BlockState first = world3.getBlockState(log);
        if (DynamicTreesModule.active()) {
            if (!DynamicTreesModule.trunkBase(world3, log, first)) {
                return refusal(whySo, "не основание Dynamic Trees");
            }
            List<BlockPos> base = List.of(log.toImmutable());
            Placed mark = Placed.of(world3);
            if (mark.exists(log) || inBuilding(world3, base) || hiveNearby(world3, base)) {
                return refusal(whySo, "основание дерева защищено");
            }
            for (Direction side : Direction.values()) {
                BlockPos neighbor = log.offset(side);
                if (mark.exists(neighbor) && !torch(world3.getBlockState(neighbor))) {
                    return refusal(whySo, "к основанию прижат блок игрока");
                }
            }
            return new Tree(base.get(0), first.getBlock(), base, false, mark.grow(log));
        }
        if (!Trees.log(first)) {
            return Trees.refusal(whySo, "не бревно");
        }
        Block species = first.getBlock();
        LongOpenHashSet saw = new LongOpenHashSet();
        ArrayDeque<BlockPos> queue = new ArrayDeque<BlockPos>();
        ArrayList<BlockPos> log2 = new ArrayList<BlockPos>();
        queue.add(log.toImmutable());
        saw.add(log.asLong());
        while (!queue.isEmpty()) {
            BlockPos b3 = (BlockPos)queue.poll();
            log2.add(b3);
            if (log2.size() > 400) {
                return Trees.refusal(whySo, "брёвен больше 400 — не дерево");
            }
            for (int dx = -1; dx <= 1; ++dx) {
                for (int dy = -1; dy <= 1; ++dy) {
                    for (int dz = -1; dz <= 1; ++dz) {
                        BlockPos with = b3.add(dx, dy, dz);
                        if (Math.abs(with.getX() - log.getX()) > 12 || Math.abs(with.getZ() - log.getZ()) > 12 || !saw.add(with.asLong()) || !world3.canSetBlock(with) || !(world3.getBlockState(with).getBlock() == species)) continue;
                        queue.add(with);
                    }
                }
            }
        }
        log2.sort(Comparator.comparingInt((BlockPos b) -> b.getY()).thenComparingInt(b -> b.getX()).thenComparingInt(b -> b.getZ()));
        BlockPos lower = (BlockPos)log2.get(0);
        BlockState under = world3.getBlockState(lower.down());
        boolean hangs = under.isAir() || under.getBlock() instanceof FluidBlock;
        Placed mark = Placed.of(world3);
        boolean your = false;
        int foliage = 0;
        for (BlockPos b4 : log2) {
            if (mark.exists(b4)) {
                return Trees.refusal(whySo, "бревно поставил игрок: " + b4.toShortString());
            }
            your |= mark.grow(b4);
            for (Direction toward : Direction.values()) {
                BlockPos with = b4.offset(toward);
                if (mark.exists(with) && !world3.getBlockState(with).isIn(BlockTags.SAPLINGS) && !Trees.torch(world3.getBlockState(with))) {
                    return Trees.refusal(whySo, "к дереву прижат блок игрока: " + with.toShortString());
                }
                if (!Trees.aliveLeaf(world3.getBlockState(with))) continue;
                ++foliage;
            }
        }
        if (foliage < 4 && !begun) {
            return Trees.refusal(whySo, hangs ? "ствол не на земле, живой листвы " + foliage + " — остатки" : "живой листвы у брёвен " + foliage + " — не дерево");
        }
        BlockPos onPrepCrown = Trees.yourOnPrepCrown(world3, mark, log2);
        if (onPrepCrown != null) {
            return Trees.refusal(whySo, "на кроне твоя постройка: " + onPrepCrown.toShortString());
        }
        if (Trees.inBuilding(world3, log2) && Trees.touchesBuilding(world3, log2)) {
            return Trees.refusal(whySo, "в постройке игры");
        }
        if (Trees.hiveNearby(world3, log2)) {
            return Trees.refusal(whySo, "рядом улей");
        }
        boolean giant = false;
        Iterator iterator = log2.iterator();
        while (iterator.hasNext() && (b2 = (BlockPos)iterator.next()).getY() <= lower.getY() + 3) {
            if (!(world3.getBlockState(b2.east()).getBlock() == species) || !(world3.getBlockState(b2.south()).getBlock() == species) || !(world3.getBlockState(b2.east().south()).getBlock() == species)) continue;
            giant = true;
            lower = b2;
            break;
        }
        return new Tree(lower, species, List.copyOf(log2), giant, your);
    }

    private static BlockPos yourOnPrepCrown(ServerWorld world3, Placed mark, List<BlockPos> log2) {
        int x0 = Integer.MAX_VALUE;
        int y0 = Integer.MAX_VALUE;
        int z0 = Integer.MAX_VALUE;
        int x1 = Integer.MIN_VALUE;
        int y1 = Integer.MIN_VALUE;
        int z1 = Integer.MIN_VALUE;
        LongOpenHashSet own = new LongOpenHashSet();
        for (BlockPos b : log2) {
            x0 = Math.min(x0, b.getX());
            y0 = Math.min(y0, b.getY());
            z0 = Math.min(z0, b.getZ());
            x1 = Math.max(x1, b.getX());
            y1 = Math.max(y1, b.getY());
            z1 = Math.max(z1, b.getZ());
            own.add(b.asLong());
        }
        int d3 = 7;
        BlockPos center = new BlockPos((x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2);
        int radius = Math.max(Math.max(x1 - x0, y1 - y0), z1 - z0) / 2 + d3 + 1;
        for (long toward : mark.nearby(center, radius)) {
            BlockState s;
            BlockPos your = BlockPos.fromLong((long)toward);
            if (your.getX() < x0 - d3 || your.getX() > x1 + d3 || your.getY() < y0 - d3 || your.getY() > y1 + d3 || your.getZ() < z0 - d3 || your.getZ() > z1 + d3 || (s = world3.getBlockState(your)).isAir() || s.getBlock().isIn(BlockTags.SAPLINGS) || Trees.torch(s)) continue;
            for (Direction sides : Direction.values()) {
                BlockPos with = your.offset(sides);
                if (mark.exists(with) || !Trees.aliveLeaf(world3.getBlockState(with)) || !Trees.hold(world3, with, own)) continue;
                return your;
            }
        }
        return null;
    }

    private static boolean hold(ServerWorld world3, BlockPos leaf, LongOpenHashSet own) {
        LongOpenHashSet saw = new LongOpenHashSet();
        ArrayDeque<BlockPos> queue = new ArrayDeque<BlockPos>();
        ArrayDeque<Integer> step = new ArrayDeque<Integer>();
        saw.add(leaf.asLong());
        queue.add(leaf);
        step.add(0);
        while (!queue.isEmpty()) {
            BlockPos b = (BlockPos)queue.poll();
            int step2 = (Integer)step.poll();
            for (Direction sides : Direction.values()) {
                BlockPos with = b.offset(sides);
                if (own.contains(with.asLong())) {
                    return true;
                }
                if (step2 + 1 >= 6 || !saw.add(with.asLong()) || !world3.canSetBlock(with) || !(world3.getBlockState(with).getBlock() instanceof LeavesBlock)) continue;
                queue.add(with);
                step.add(step2 + 1);
            }
        }
        return false;
    }

    private static Tree refusal(StringBuilder whySo, String what) {
        if (whySo != null) {
            whySo.setLength(0);
            whySo.append(what);
        }
        return null;
    }

    private static boolean inBuilding(ServerWorld world3, List<BlockPos> log2) {
        for (BlockPos b : log2) {
            if (!Structures.existsParts(world3, b)) continue;
            return true;
        }
        return false;
    }

    private static boolean touchesBuilding(ServerWorld world3, List<BlockPos> log2) {
        for (BlockPos b : log2) {
            for (Direction toward : Direction.values()) {
                if (!Trees.building(world3.getBlockState(b.offset(toward)))) continue;
                return true;
            }
        }
        return false;
    }

    static boolean building(BlockState s) {
        return !s.isAir() && !s.getBlock().isIn(BlockTags.LOGS) && !s.getBlock().isIn(BlockTags.LEAVES) && !s.getMaterial().isReplaceable() && !(s.isOf(Blocks.DIRT) || s.isOf(Blocks.GRASS_BLOCK) || s.isOf(Blocks.COARSE_DIRT) || s.isOf(Blocks.PODZOL)) && !s.getBlock().isIn(BlockTags.SAND) && !s.getBlock().isIn(BlockTags.BASE_STONE_OVERWORLD) && !s.getBlock().isIn(BlockTags.SAPLINGS) && !s.getBlock().isIn(BlockTags.FLOWERS) && !s.getBlock().isIn(BlockTags.CROPS) && s.getFluidState().isEmpty() && !s.isOf(Blocks.GRAVEL) && !s.isOf(Blocks.FARMLAND) && !s.isOf(Blocks.GRASS_PATH) && !s.isOf(Blocks.SNOW_BLOCK) && !s.isOf(Blocks.ICE) && !s.isOf(Blocks.VINE) && !s.isOf(Blocks.COCOA) && !s.isOf(Blocks.BEE_NEST);
    }

    static boolean torch(BlockState s) {
        return s.isOf(Blocks.TORCH) || s.isOf(Blocks.WALL_TORCH) || s.isOf(Blocks.SOUL_TORCH) || s.isOf(Blocks.SOUL_WALL_TORCH);
    }

    private static boolean hiveNearby(ServerWorld world3, List<BlockPos> log2) {
        BlockPos lower = log2.get(0);
        BlockPos top = log2.get(log2.size() - 1);
        int x0 = Integer.MAX_VALUE;
        int x1 = Integer.MIN_VALUE;
        int z0 = Integer.MAX_VALUE;
        int z1 = Integer.MIN_VALUE;
        for (BlockPos b : log2) {
            x0 = Math.min(x0, b.getX());
            x1 = Math.max(x1, b.getX());
            z0 = Math.min(z0, b.getZ());
            z1 = Math.max(z1, b.getZ());
        }
        for (BlockPos with : BlockPos.iterate((int)(x0 - 4 - 2), (int)(lower.getY() - 1), (int)(z0 - 4 - 2), (int)(x1 + 4 + 2), (int)(top.getY() + 4), (int)(z1 + 4 + 2))) {
            if (!world3.canSetBlock(with) || !world3.getBlockState(with).isIn(BlockTags.BEEHIVES)) continue;
            return true;
        }
        return false;
    }

    public record Tree(BlockPos lower, Block species, List<BlockPos> log2, boolean giant, boolean your) {
        public int remained(ServerWorld world3) {
            int n = 0;
            for (BlockPos b : this.log2) {
                if (!(world3.getBlockState(b).getBlock() == this.species)) continue;
                ++n;
            }
            return n;
        }

        public Box frameBox() {
            Box r2 = new Box(this.lower);
            for (BlockPos b : this.log2) {
                r2 = r2.union(new Box(b));
            }
            return r2.expand(4.0, 3.0, 4.0);
        }
    }

    public static final class Search {
        static final int BEHIND_TICK = 12;
        private final BlockPos center;
        private final int radius;
        private final List<ChunkPos> piece2 = new ArrayList<ChunkPos>();
        private int next;
        private final LongOpenHashSet trunk2 = new LongOpenHashSet();
        private final List<Tree> found = new ArrayList<Tree>();
        private final Map<String, Integer> unfit = new TreeMap<String, Integer>();

        public Search(BlockPos center, int radius) {
            this.center = center.toImmutable();
            this.radius = radius;
            int toward = (radius >> 4) + 1;
            ChunkPos middle = new ChunkPos(center);
            for (int dx = -toward; dx <= toward; ++dx) {
                for (int dz = -toward; dz <= toward; ++dz) {
                    this.piece2.add(new ChunkPos(middle.x + dx, middle.z + dz));
                }
            }
            this.piece2.sort(Comparator.comparingDouble(ch -> Math.hypot((ch.x * 16 + 8) - center.getX(), (ch.z * 16 + 8) - center.getZ())));
        }

        public boolean step2(ServerWorld world3) {
            for (int n = 0; n < 12 && this.next < this.piece2.size(); ++n) {
                this.piece3(world3, this.piece2.get(this.next++));
            }
            return this.ready();
        }

        public boolean ready() {
            return this.next >= this.piece2.size();
        }

        public List<Tree> found() {
            return this.found;
        }

        public String unfit() {
            return this.unfit.toString();
        }

        private void piece3(ServerWorld world3, ChunkPos ch) {
            WorldChunk piece3 = world3.getChunkManager().getWorldChunk(ch.x, ch.z);
            if (piece3 == null) {
                return;
            }
            ChunkSection[] sections = piece3.getSectionArray();
            for (int i = 0; i < sections.length; ++i) {
                ChunkSection section = sections[i];
                if (section == null || section.isEmpty() || !section.hasAny(Trees::harvestLog)) continue;
                int y0 = ChunkSectionPos.getBlockCoord(i);
                for (int y = 0; y < 16; ++y) {
                    for (int z = 0; z < 16; ++z) {
                        for (int x = 0; x < 16; ++x) {
                            BlockPos where;
                            BlockState s = section.getBlockState(x, y, z);
                            if (!harvestLog(s) || Math.hypot((where = new BlockPos(ch.getStartX() + x, y0 + y, ch.getStartZ() + z)).getX() - this.center.getX(), where.getZ() - this.center.getZ()) > (double)this.radius || !harvestBase(world3, where, s)) continue;
                            this.trunk(world3, where);
                        }
                    }
                }
            }
        }

        private void trunk(ServerWorld world3, BlockPos where) {
            if (this.trunk2.contains(where.asLong())) {
                return;
            }
            StringBuilder whySo = new StringBuilder();
            Tree d3 = Trees.lookOver(world3, where, whySo);
            if (d3 == null) {
                this.trunk2.add(where.asLong());
                this.unfit.merge(whySo.toString().replaceAll(":.*$", ""), 1, Integer::sum);
                return;
            }
            for (BlockPos b : d3.log2()) {
                if (world3.getBlockState(b.down()).isOf(d3.species())) continue;
                this.trunk2.add(b.asLong());
            }
            this.found.add(d3);
        }
    }
}

