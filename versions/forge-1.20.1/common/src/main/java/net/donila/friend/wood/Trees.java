package net.donila.friend.wood;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.donila.friend.home.Placed;
import net.donila.friend.home.Structures;
import net.donila.friend.module.dynamictrees.DynamicTreesModule;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;

public final class Trees {
    private static final int LOG_MAX = 400;
    private static final int ASIDE = 12;
    private static final int LEAF_MIN = 4;
    private static final int HIVE = 4;
    private static final int CROWN = 6;

    private Trees() {
    }

    public static boolean log(BlockState s) {
        return s.is(BlockTags.LOGS) || DynamicTreesModule.active() && DynamicTreesModule.branch(s);
    }

    private static boolean harvestLog(BlockState state) {
        return DynamicTreesModule.active() ? DynamicTreesModule.branch(state) : log(state);
    }

    private static boolean harvestBase(ServerLevel level, BlockPos pos, BlockState state) {
        return DynamicTreesModule.active() ? DynamicTreesModule.trunkBase(level, pos, state)
            : !level.getBlockState(pos.below()).is(state.getBlock());
    }

    public static boolean aliveLeaf(BlockState s) {
        return DynamicTreesModule.leaves(s) || s.getBlock() instanceof LeavesBlock && s.hasProperty(LeavesBlock.PERSISTENT) && !(Boolean)s.getValue(LeavesBlock.PERSISTENT);
    }

    public static Trees.Tree lookOver(ServerLevel world3, BlockPos log, StringBuilder whySo) {
        return lookOver(world3, log, whySo, false);
    }

    public static Trees.Tree lookOver(ServerLevel world3, BlockPos log, StringBuilder whySo, boolean begun) {
        BlockState first = world3.getBlockState(log);
        if (DynamicTreesModule.active()) {
            if (!DynamicTreesModule.trunkBase(world3, log, first)) {
                return refusal(whySo, "не основание Dynamic Trees");
            }
            List<BlockPos> base = List.of(log.immutable());
            Placed mark = Placed.of(world3);
            if (mark.exists(log) || inBuilding(world3, base) || hiveNearby(world3, base)) {
                return refusal(whySo, "основание дерева защищено");
            }
            for (Direction side : Direction.values()) {
                BlockPos neighbor = log.relative(side);
                if (mark.exists(neighbor) && !torch(world3.getBlockState(neighbor))) {
                    return refusal(whySo, "к основанию прижат блок игрока");
                }
            }
            return new Tree(base.get(0), first.getBlock(), base, false, mark.grow(log));
        }
        if (!log(first)) {
            return refusal(whySo, "не бревно");
        }

        Block species = first.getBlock();
        LongOpenHashSet saw = new LongOpenHashSet();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        List<BlockPos> log2 = new ArrayList<>();
        queue.add(log.immutable());
        saw.add(log.asLong());

        while (!queue.isEmpty()) {
            BlockPos b = queue.poll();
            log2.add(b);
            if (log2.size() > 400) {
                return refusal(whySo, "брёвен больше 400 — не дерево");
            }

            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        BlockPos with = b.offset(dx, dy, dz);
                        if (Math.abs(with.getX() - log.getX()) <= 12
                            && Math.abs(with.getZ() - log.getZ()) <= 12
                            && saw.add(with.asLong())
                            && world3.isLoaded(with)
                            && world3.getBlockState(with).is(species)) {
                            queue.add(with);
                        }
                    }
                }
            }
        }

        log2.sort(Comparator.<BlockPos>comparingInt(b -> b.getY()).thenComparingInt(b -> b.getX()).thenComparingInt(b -> b.getZ()));
        BlockPos lower = log2.get(0);
        BlockState under = world3.getBlockState(lower.below());
        boolean hangs = under.isAir() || under.getBlock() instanceof LiquidBlock;
        Placed mark = Placed.of(world3);
        boolean your = false;
        int foliage = 0;

        for (BlockPos b : log2) {
            if (mark.exists(b)) {
                return refusal(whySo, "бревно поставил игрок: " + b.toShortString());
            }

            your |= mark.grow(b);

            for (Direction toward : Direction.values()) {
                BlockPos with = b.relative(toward);
                if (mark.exists(with) && !world3.getBlockState(with).is(BlockTags.SAPLINGS) && !torch(world3.getBlockState(with))) {
                    return refusal(whySo, "к дереву прижат блок игрока: " + with.toShortString());
                }

                if (aliveLeaf(world3.getBlockState(with))) {
                    foliage++;
                }
            }
        }

        if (foliage < 4 && !begun) {
            return refusal(whySo, hangs ? "ствол не на земле, живой листвы " + foliage + " — остатки" : "живой листвы у брёвен " + foliage + " — не дерево");
        }

        BlockPos onPrepCrown = yourOnPrepCrown(world3, mark, log2);
        if (onPrepCrown != null) {
            return refusal(whySo, "на кроне твоя постройка: " + onPrepCrown.toShortString());
        }

        if (inBuilding(world3, log2) && touchesBuilding(world3, log2)) {
            return refusal(whySo, "в постройке игры");
        }

        if (hiveNearby(world3, log2)) {
            return refusal(whySo, "рядом улей");
        }

        boolean giant = false;

        for (BlockPos b : log2) {
            if (b.getY() > lower.getY() + 3) {
                break;
            }

            if (world3.getBlockState(b.east()).is(species) && world3.getBlockState(b.south()).is(species) && world3.getBlockState(b.east().south()).is(species)) {
                giant = true;
                lower = b;
                break;
            }
        }

        return new Trees.Tree(lower, species, List.copyOf(log2), giant, your);
    }

    private static BlockPos yourOnPrepCrown(ServerLevel world3, Placed mark, List<BlockPos> log2) {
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
            BlockPos your = BlockPos.of(toward);
            if (your.getX() >= x0 - d3
                && your.getX() <= x1 + d3
                && your.getY() >= y0 - d3
                && your.getY() <= y1 + d3
                && your.getZ() >= z0 - d3
                && your.getZ() <= z1 + d3) {
                BlockState s = world3.getBlockState(your);
                if (!s.isAir() && !s.is(BlockTags.SAPLINGS) && !torch(s)) {
                    for (Direction sides : Direction.values()) {
                        BlockPos with = your.relative(sides);
                        if (!mark.exists(with) && aliveLeaf(world3.getBlockState(with)) && hold(world3, with, own)) {
                            return your;
                        }
                    }
                }
            }
        }

        return null;
    }

    private static boolean hold(ServerLevel world3, BlockPos leaf, LongOpenHashSet own) {
        LongOpenHashSet saw = new LongOpenHashSet();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        ArrayDeque<Integer> step = new ArrayDeque<>();
        saw.add(leaf.asLong());
        queue.add(leaf);
        step.add(0);

        while (!queue.isEmpty()) {
            BlockPos b = queue.poll();
            int step2 = step.poll();

            for (Direction sides : Direction.values()) {
                BlockPos with = b.relative(sides);
                if (own.contains(with.asLong())) {
                    return true;
                }

                if (step2 + 1 < 6 && saw.add(with.asLong()) && world3.isLoaded(with) && world3.getBlockState(with).getBlock() instanceof LeavesBlock) {
                    queue.add(with);
                    step.add(step2 + 1);
                }
            }
        }

        return false;
    }

    private static Trees.Tree refusal(StringBuilder whySo, String what) {
        if (whySo != null) {
            whySo.setLength(0);
            whySo.append(what);
        }

        return null;
    }

    private static boolean inBuilding(ServerLevel world3, List<BlockPos> log2) {
        for (BlockPos b : log2) {
            if (Structures.existsParts(world3, b)) {
                return true;
            }
        }

        return false;
    }

    private static boolean touchesBuilding(ServerLevel world3, List<BlockPos> log2) {
        for (BlockPos b : log2) {
            for (Direction toward : Direction.values()) {
                if (building(world3.getBlockState(b.relative(toward)))) {
                    return true;
                }
            }
        }

        return false;
    }

    static boolean building(BlockState s) {
        return !s.isAir()
            && !s.is(BlockTags.LOGS)
            && !s.is(BlockTags.LEAVES)
            && !s.canBeReplaced()
            && !s.is(BlockTags.DIRT)
            && !s.is(BlockTags.SAND)
            && !s.is(BlockTags.BASE_STONE_OVERWORLD)
            && !s.is(BlockTags.SAPLINGS)
            && !s.is(BlockTags.FLOWERS)
            && !s.is(BlockTags.CROPS)
            && s.getFluidState().isEmpty()
            && !s.is(Blocks.GRAVEL)
            && !s.is(Blocks.FARMLAND)
            && !s.is(Blocks.DIRT_PATH)
            && !s.is(Blocks.SNOW_BLOCK)
            && !s.is(Blocks.ICE)
            && !s.is(Blocks.VINE)
            && !s.is(Blocks.COCOA)
            && !s.is(Blocks.BEE_NEST);
    }

    static boolean torch(BlockState s) {
        return s.is(Blocks.TORCH) || s.is(Blocks.WALL_TORCH) || s.is(Blocks.SOUL_TORCH) || s.is(Blocks.SOUL_WALL_TORCH);
    }

    private static boolean hiveNearby(ServerLevel world3, List<BlockPos> log2) {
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

        for (BlockPos with : BlockPos.betweenClosed(x0 - 4 - 2, lower.getY() - 1, z0 - 4 - 2, x1 + 4 + 2, top.getY() + 4, z1 + 4 + 2)) {
            if (world3.isLoaded(with) && world3.getBlockState(with).is(BlockTags.BEEHIVES)) {
                return true;
            }
        }

        return false;
    }

    public record Tree(BlockPos lower, Block species, List<BlockPos> log2, boolean giant, boolean your) {
        public int remained(ServerLevel world3) {
            int n = 0;

            for (BlockPos b : this.log2) {
                if (world3.getBlockState(b).is(this.species)) {
                    n++;
                }
            }

            return n;
        }

        public AABB frameBox() {
            AABB r2 = new AABB(this.lower);

            for (BlockPos b : this.log2) {
                r2 = r2.minmax(new AABB(b));
            }

            return r2.inflate(4.0, 3.0, 4.0);
        }
    }

    public static final class Search {
        static final int BEHIND_TICK = 12;
        private final BlockPos center;
        private final int radius;
        private final List<ChunkPos> piece2 = new ArrayList<>();
        private int next;
        private final LongOpenHashSet trunk2 = new LongOpenHashSet();
        private final List<Trees.Tree> found = new ArrayList<>();
        private final Map<String, Integer> unfit = new TreeMap<>();

        public Search(BlockPos center, int radius) {
            this.center = center.immutable();
            this.radius = radius;
            int toward = (radius >> 4) + 1;
            ChunkPos middle = new ChunkPos(center);

            for (int dx = -toward; dx <= toward; dx++) {
                for (int dz = -toward; dz <= toward; dz++) {
                    this.piece2.add(new ChunkPos(middle.x + dx, middle.z + dz));
                }
            }

            this.piece2.sort(Comparator.comparingDouble(ch -> Math.hypot(ch.getMiddleBlockX() - center.getX(), ch.getMiddleBlockZ() - center.getZ())));
        }

        public boolean step2(ServerLevel world3) {
            for (int n = 0; n < 12 && this.next < this.piece2.size(); n++) {
                this.piece3(world3, this.piece2.get(this.next++));
            }

            return this.ready();
        }

        public boolean ready() {
            return this.next >= this.piece2.size();
        }

        public List<Trees.Tree> found() {
            return this.found;
        }

        public String unfit() {
            return this.unfit.toString();
        }

        private void piece3(ServerLevel world3, ChunkPos ch) {
            LevelChunk piece3 = world3.getChunkSource().getChunkNow(ch.x, ch.z);
            if (piece3 != null) {
                LevelChunkSection[] sections = piece3.getSections();

                for (int i = 0; i < sections.length; i++) {
                    LevelChunkSection section = sections[i];
                    if (section != null && !section.hasOnlyAir() && section.maybeHas(Trees::harvestLog)) {
                        int y0 = SectionPos.sectionToBlockCoord(piece3.getSectionYFromSectionIndex(i));

                        for (int y = 0; y < 16; y++) {
                            for (int z = 0; z < 16; z++) {
                                for (int x = 0; x < 16; x++) {
                                    BlockState s = section.getBlockState(x, y, z);
                                    if (harvestLog(s)) {
                                        BlockPos where = new BlockPos(ch.getMinBlockX() + x, y0 + y, ch.getMinBlockZ() + z);
                                        if (!(Math.hypot(where.getX() - this.center.getX(), where.getZ() - this.center.getZ()) > this.radius)
                                            && harvestBase(world3, where, s)) {
                                            this.trunk(world3, where);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        private void trunk(ServerLevel world3, BlockPos where) {
            if (!this.trunk2.contains(where.asLong())) {
                StringBuilder whySo = new StringBuilder();
                Trees.Tree d3 = Trees.lookOver(world3, where, whySo);
                if (d3 == null) {
                    this.trunk2.add(where.asLong());
                    this.unfit.merge(whySo.toString().replaceAll(":.*$", ""), 1, Integer::sum);
                } else {
                    for (BlockPos b : d3.log2()) {
                        if (!world3.getBlockState(b.below()).is(d3.species())) {
                            this.trunk2.add(b.asLong());
                        }
                    }

                    this.found.add(d3);
                }
            }
        }
    }
}
