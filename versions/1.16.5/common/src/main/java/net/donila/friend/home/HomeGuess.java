/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.home;
import net.minecraft.block.OreBlock;

import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.donila.friend.home.Placed;
import net.donila.friend.home.Presence;
import net.donila.friend.home.Structures;
import net.donila.friend.home.Zones;
import net.donila.friend.move.Terrain;
import net.minecraft.block.AbstractFurnaceBlock;
import net.minecraft.block.AbstractSkullBlock;
import net.minecraft.block.BarrelBlock;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.TransparentBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.decoration.AbstractDecorationEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.chunk.WorldChunk;

public final class HomeGuess {
    public static final double BASIS = -2.74;
    public static final double STOCK = 0.05;
    private static final int NEED_CELL = 2;
    private static final int CRAMPED_TO = 3;
    private static final int AROUND_SHORT = 5;
    private static final int EXIT_BEHIND = 3;
    private static final int CEILING = 3;
    public static final double NATURE = -0.33;
    public static final double LIVED_IN_WEIGHT = 1.2;
    public static final double LIVED_IN_BEHIND = 1200.0;
    private static final int LIVED_IN_STOCK = 2;
    private static final int GROW_MORE_TO = 32768;
    private static final int PLACE_TO = 16384;
    private static final int GO_AROUND_TO = 4096;
    private static final int JUMP = 3;

    private HomeGuess() {
    }

    public static Tier tier(double p) {
        Tier result = Tier.BUILDING;
        for (Tier with : Tier.values()) {
            if (!(p >= with.offFrom)) continue;
            result = with;
        }
        return result;
    }

    public static Tier tier(double p, Tier was) {
        if (was == null) {
            return HomeGuess.tier(p);
        }
        Tier[] all = Tier.values();
        int i = was.ordinal();
        while (i + 1 < all.length && p >= all[i + 1].offFrom + 0.05) {
            ++i;
        }
        while (i > 0 && p < all[i].offFrom - 0.05) {
            --i;
        }
        return all[i];
    }

    public static String word(int clue) {
        StringBuilder s = new StringBuilder();
        for (Clue by : Clue.values()) {
            if ((clue & by.bit()) == 0) continue;
            s.append(s.isEmpty() ? "" : ", ").append(by.word2);
        }
        return s.toString();
    }

    public static String material2(float[] share) {
        ArrayList<Material> orderly = new ArrayList<Material>(List.of(Material.values()));
        orderly.sort(Comparator.comparingDouble((Material m) -> share[m.ordinal()]).reversed());
        StringBuilder s = new StringBuilder();
        for (Material m2 : orderly) {
            if (!(share[m2.ordinal()] >= 0.05f)) continue;
            s.append(s.isEmpty() ? "" : ", ").append(String.format(Locale.ROOT, "%s %.0f%%", m2.word2, Float.valueOf(share[m2.ordinal()] * 100.0f)));
        }
        return s.toString();
    }

    public static double chance(Features p) {
        double sum = -2.74;
        for (Clue clue : Clue.values()) {
            if (!p.exists(clue)) continue;
            sum += clue.weight;
        }
        for (Enum enum_ : Material.values()) {
            sum += ((Material)enum_).weight * (double)p.share2((Material)enum_);
        }
        sum += -0.33 * (double)p.nature();
        return 1.0 / (1.0 + Math.exp(-(sum += 1.2 * (double)p.livedIn())));
    }

    public static List<Score> rate(ServerWorld level, BlockPos center, int radius) {
        return HomeGuess.rate(level, center, radius, null);
    }

    public static List<Score> rate(ServerWorld level, BlockPos center, int radius, ServerPlayerEntity player) {
        LongOpenHashSet cell2 = HomeGuess.cell2(level, center, radius);
        ArrayList<Score> all = new ArrayList<Score>();
        for (Zones.Zone zones : Zones.zones2(cell2)) {
            Features p = HomeGuess.features(level, zones, cell2, player);
            all.add(new Score(zones, p, HomeGuess.chance(p)));
        }
        all.sort(Comparator.comparingDouble(Score::chance).reversed());
        return all;
    }

    public static Optional<Score> home(ServerWorld level, BlockPos center, int radius) {
        return HomeGuess.home(level, center, radius, null);
    }

    public static Optional<Score> home(ServerWorld level, BlockPos center, int radius, ServerPlayerEntity player) {
        List<Score> all = HomeGuess.rate(level, center, radius, player);
        return all.isEmpty() || !all.get(0).home() ? Optional.empty() : Optional.of(all.get(0));
    }

    private static LongOpenHashSet cell2(ServerWorld level, BlockPos center, int radius) {
        long toward;
        Placed mark = Placed.of(level);
        LongOpenHashSet cell2 = new LongOpenHashSet(mark.nearby(center, radius));
        LongArrayList queue = new LongArrayList();
        LongIterator longIterator = cell2.iterator();
        while (longIterator.hasNext()) {
            toward = (Long)longIterator.next();
            if (Math.abs(BlockPos.unpackLongX((long)toward) - center.getX()) != radius && Math.abs(BlockPos.unpackLongY((long)toward) - center.getY()) != radius && Math.abs(BlockPos.unpackLongZ((long)toward) - center.getZ()) != radius) continue;
            queue.add(toward);
        }
        BlockPos.Mutable neighbor = new BlockPos.Mutable();
        while (!queue.isEmpty() && cell2.size() < 32768) {
            toward = queue.removeLong(queue.size() - 1);
            int x = BlockPos.unpackLongX((long)toward);
            int y = BlockPos.unpackLongY((long)toward);
            int z = BlockPos.unpackLongZ((long)toward);
            for (int dx = -1; dx <= 1; ++dx) {
                for (int dy = -1; dy <= 1; ++dy) {
                    for (int dz = -1; dz <= 1; ++dz) {
                        long with = BlockPos.asLong((int)(x + dx), (int)(y + dy), (int)(z + dz));
                        if (cell2.contains(with) || !mark.exists((BlockPos)neighbor.set(x + dx, y + dy, z + dz))) continue;
                        cell2.add(with);
                        queue.add(with);
                    }
                }
            }
        }
        return cell2;
    }

    public static Features features(ServerWorld level, Zones.Zone zones, LongOpenHashSet cell2) {
        return HomeGuess.features(level, zones, cell2, null);
    }

    public static Features features(ServerWorld level, Zones.Zone zones, LongOpenHashSet cell2, ServerPlayerEntity player) {
        int clue = Clue.WALL.bit();
        int[] material = new int[Material.values().length];
        int x0 = (int)Math.floor(HomeGuess.min(zones.x()));
        int x1 = (int)Math.ceil(HomeGuess.max(zones.x())) - 1;
        int z0 = (int)Math.floor(HomeGuess.min(zones.z()));
        int z1 = (int)Math.ceil(HomeGuess.max(zones.z())) - 1;
        BlockPos.Mutable pos = new BlockPos.Mutable();
        LongIterator longIterator = cell2.iterator();
        while (longIterator.hasNext()) {
            WorldChunk piece3;
            long toward = (Long)longIterator.next();
            int x = BlockPos.unpackLongX((long)toward);
            int y = BlockPos.unpackLongY((long)toward);
            int z = BlockPos.unpackLongZ((long)toward);
            if (y < zones.lower() || y >= zones.top() || !HomeGuess.inside(zones, (double)x + 0.5, (double)z + 0.5) || (piece3 = level.getChunkManager().getWorldChunk(x >> 4, z >> 4)) == null) continue;
            pos.set(x, y, z);
            BlockState state = piece3.getBlockState((BlockPos)pos);
            Block block = state.getBlock();
            if (block instanceof DoorBlock) {
                clue |= Clue.DOOR.bit();
                continue;
            }
            if (block instanceof BedBlock) {
                clue |= Clue.BED.bit();
                continue;
            }
            if (block instanceof ChestBlock || block instanceof BarrelBlock) {
                Inventory boxN;
                clue |= Clue.CHEST.bit();
                BlockEntity blockEntity = piece3.getBlockEntity((BlockPos)pos);
                if (!(blockEntity instanceof Inventory) || (boxN = (Inventory)blockEntity).isEmpty()) continue;
                clue |= Clue.THING.bit();
                continue;
            }
            if (HomeGuess.furnace2(state)) {
                clue |= Clue.FURNACE.bit();
                continue;
            }
            if (HomeGuess.work(state)) {
                clue |= Clue.CRAFTING_TABLE.bit();
                continue;
            }
            if (state.getLuminance() > 0) {
                clue |= Clue.LIGHT_N.bit();
                continue;
            }
            if (block instanceof TransparentBlock || block instanceof PaneBlock) {
                clue |= Clue.WINDOW.bit();
                continue;
            }
            if (HomeGuess.decor(state)) {
                clue |= Clue.DECOR.bit();
                continue;
            }
            if (state.getCollisionShape((BlockView)piece3, (BlockPos)pos).isEmpty()) continue;
            int n = HomeGuess.material(state).ordinal();
            material[n] = material[n] + 1;
        }
        if ((clue & Clue.DECOR.bit()) == 0 && !level.getEntitiesByClass(AbstractDecorationEntity.class, new Box((double)x0, (double)zones.lower(), (double)z0, (double)(x1 + 1), (double)zones.top(), (double)(z1 + 1)), thing2 -> HomeGuess.inside(zones, thing2.getX(), thing2.getZ())).isEmpty()) {
            clue |= Clue.DECOR.bit();
        }
        int box = 0;
        int underRoof = 0;
        int area = 0;
        int natural = 0;
        int foreign2 = 0;
        boolean exit = false;
        LongOpenHashSet wentAround = new LongOpenHashSet();
        int ex0 = x0 - 5;
        int ex1 = x1 + 5;
        int ez0 = z0 - 5;
        int ez1 = z1 + 5;
        int width = ez1 - ez0 + 1;
        boolean[] column2 = new boolean[Math.max(0, (ex1 - ex0 + 1) * width)];
        BlockPos.Mutable feet = new BlockPos.Mutable();
        BlockPos.Mutable head = new BlockPos.Mutable();
        int topFeet = Math.max(zones.top() - 2, zones.lower());
        LongOpenHashSet look = new LongOpenHashSet();
        LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
        double middleX = 0.0;
        double middleZ = 0.0;
        for (int i = 0; i < zones.x().length; ++i) {
            middleX += zones.x()[i] / (double)zones.x().length;
            middleZ += zones.z()[i] / (double)zones.z().length;
        }
        boolean holey = Structures.existsParts(level, new BlockPos((double)middleX, (double)zones.lower(), (double)middleZ));
        for (int y = zones.lower(); y <= topFeet; ++y) {
            for (int x = x0; x <= x1; ++x) {
                for (int z = z0; z <= z1; ++z) {
                    if (!HomeGuess.inside(zones, (double)x + 0.5, (double)z + 0.5)) continue;
                    long toward = BlockPos.asLong((int)x, (int)y, (int)z);
                    look.add(toward);
                    queue.enqueue(toward);
                }
            }
        }
        while (!queue.isEmpty()) {
            long toward = queue.dequeueLong();
            int x = BlockPos.unpackLongX((long)toward);
            int y = BlockPos.unpackLongY((long)toward);
            int z = BlockPos.unpackLongZ((long)toward);
            head.set(x, y + 1, z);
            if (!HomeGuess.form(level, (BlockPos)head).isEmpty()) continue;
            boolean underSummary = HomeGuess.summary(level, (BlockPos)head);
            int hit2 = HomeGuess.round(level, zones, (BlockPos)head, cell2, holey && underSummary ? 1 : 0);
            if (hit2 < 0 && !underSummary) continue;
            for (Direction aside : Direction.Type.HORIZONTAL) {
                int nz;
                int nx = x + aside.getOffsetX();
                if (!HomeGuess.nearby(zones, (double)nx + 0.5, (double)(nz = z + aside.getOffsetZ()) + 0.5, 5)) continue;
                for (int ny = Math.max(zones.lower(), y - 1); ny <= Math.min(topFeet, y + 1); ++ny) {
                    long neighbor = BlockPos.asLong((int)nx, (int)ny, (int)nz);
                    if (!look.add(neighbor)) continue;
                    queue.enqueue(neighbor);
                }
            }
            if (hit2 < 0) continue;
            int column = (x - ex0) * width + (z - ez0);
            if (column >= 0 && column < column2.length && !column2[column]) {
                column2[column] = true;
                ++area;
            }
            feet.set(x, y, z);
            boolean stands2 = HomeGuess.gettingUp(level, (BlockPos)feet);
            if (!stands2 && !HomeGuess.furniture(level.getBlockState((BlockPos)feet))) continue;
            ++box;
            natural += hit2 & 7;
            foreign2 += hit2 >> 3;
            if (HomeGuess.roof(level, zones, (BlockPos)head, cell2)) {
                ++underRoof;
            }
            if (!exit && stands2 && !wentAround.contains(feet.asLong()) && HomeGuess.passed(level, (BlockPos)feet, (BlockPos)head)) {
                exit = HomeGuess.exit(level, zones, (BlockPos)feet, wentAround);
            }
            if (box < 2 || underRoof < 2 || area <= 3 || !exit) continue;
            break;
        }
        if (box >= 2) {
            clue |= Clue.BOX.bit();
            if (area <= 3) {
                clue |= Clue.CRAMPED.bit();
            }
            if (!exit) {
                clue |= Clue.WALLED.bit();
            }
        }
        if (underRoof >= 2) {
            clue |= Clue.ROOF.bit();
        }
        int all2 = 0;
        for (int n : material) {
            all2 += n;
        }
        float[] share = new float[material.length];
        for (int i = 0; i < material.length && all2 > 0; ++i) {
            share[i] = (float)material[i] / (float)all2;
        }
        float nature = box >= 2 ? (float)natural / (4.0f * (float)box) : 0.0f;
        float foreign = box >= 2 ? (float)foreign2 / (4.0f * (float)box) : 0.0f;
        float livedIn = 0.0f;
        if (player != null) {
            BlockPos bed = player.getSpawnPointPosition();
            if (bed != null && player.getSpawnPointDimension() == level.getRegistryKey() && bed.getY() >= zones.lower() - 1 && bed.getY() <= zones.top() && HomeGuess.nearby(zones, (double)bed.getX() + 0.5, (double)bed.getZ() + 0.5, 1)) {
                clue |= Clue.SPENDS_NIGHT.bit();
            }
            double seconds = Presence.of(level).howMany(player.getUuid(), zones, 2, level.getTime());
            livedIn = (float)(1.0 - Math.exp(-seconds / 1200.0));
        }
        return new Features(clue, share, area, nature, livedIn, foreign);
    }

    public static Material material(BlockState state) {
        if ((state.isOf(Blocks.DIRT) || state.isOf(Blocks.GRASS_BLOCK) || state.isOf(Blocks.SAND) || state.isOf(Blocks.RED_SAND) || state.isOf(Blocks.GRAVEL) || state.isOf(Blocks.CLAY) || state.isOf(Blocks.SNOW_BLOCK) || state.isOf(Blocks.COARSE_DIRT) || state.isOf(Blocks.PODZOL)) || state.isOf(Blocks.NETHERRACK)) {
            return Material.HANDY;
        }
        if (state.getBlock().isIn(BlockTags.BASE_STONE_OVERWORLD) || state.getBlock().isIn(BlockTags.BASE_STONE_NETHER) || state.isOf(Blocks.COBBLESTONE) || state.isOf(Blocks.MOSSY_COBBLESTONE)) {
            return Material.STONE;
        }
        if (state.getBlock().isIn(BlockTags.LOGS) || state.getBlock().isIn(BlockTags.PLANKS) || state.getBlock().isIn(BlockTags.WOODEN_SLABS) || state.getBlock().isIn(BlockTags.WOODEN_STAIRS) || state.getBlock().isIn(BlockTags.WOODEN_FENCES)) {
            return Material.TREE;
        }
        return Material.PROCESSED;
    }

    public static boolean furniture(BlockState state) {
        Block block = state.getBlock();
        return block instanceof BedBlock || block instanceof ChestBlock || block instanceof BarrelBlock || HomeGuess.work(state) || HomeGuess.decor(state);
    }

    private static boolean decor(BlockState state) {
        return state.getBlock().isIn(BlockTags.CARPETS) || state.getBlock().isIn(BlockTags.FLOWER_POTS) || state.getBlock().isIn(BlockTags.BANNERS) || false || state.getBlock().isIn(BlockTags.SIGNS) || state.isOf(Blocks.BOOKSHELF) || false || state.isOf(Blocks.LECTERN) || state.isOf(Blocks.JUKEBOX) || state.isOf(Blocks.CAKE) || state.getBlock() instanceof AbstractSkullBlock;
    }

    public static List<BlockPos> place2(ServerWorld level, Zones.Zone zones, double growth) {
        int x0 = (int)Math.floor(HomeGuess.min(zones.x()));
        int x1 = (int)Math.ceil(HomeGuess.max(zones.x())) - 1;
        int z0 = (int)Math.floor(HomeGuess.min(zones.z()));
        int z1 = (int)Math.ceil(HomeGuess.max(zones.z())) - 1;
        int topFeet = Math.max(zones.top() - 2, zones.lower());
        double middleX = 0.0;
        double middleZ = 0.0;
        for (int i = 0; i < zones.x().length; ++i) {
            middleX += zones.x()[i] / (double)zones.x().length;
            middleZ += zones.z()[i] / (double)zones.z().length;
        }
        boolean holey = Structures.existsParts(level, new BlockPos((double)middleX, (double)zones.lower(), (double)middleZ));
        LongOpenHashSet nobodys = new LongOpenHashSet();
        LongOpenHashSet look = new LongOpenHashSet();
        LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
        ArrayList<BlockPos> place2 = new ArrayList<BlockPos>();
        ArrayList<BlockPos> passages = new ArrayList<BlockPos>();
        BlockPos.Mutable head = new BlockPos.Mutable();
        for (int y = zones.lower(); y <= topFeet; ++y) {
            for (int x = x0; x <= x1; ++x) {
                for (int z = z0; z <= z1; ++z) {
                    if (!HomeGuess.inside(zones, (double)x + 0.5, (double)z + 0.5)) continue;
                    long toward = BlockPos.asLong((int)x, (int)y, (int)z);
                    look.add(toward);
                    queue.enqueue(toward);
                }
            }
        }
        while (!queue.isEmpty() && look.size() < 16384) {
            long toward = queue.dequeueLong();
            int x = BlockPos.unpackLongX((long)toward);
            int y = BlockPos.unpackLongY((long)toward);
            int z = BlockPos.unpackLongZ((long)toward);
            if (level.getChunkManager().getWorldChunk(x >> 4, z >> 4) == null) continue;
            head.set(x, y + 1, z);
            if (!HomeGuess.form(level, (BlockPos)head).isEmpty()) continue;
            boolean underSummary = HomeGuess.summary(level, (BlockPos)head);
            int hit2 = HomeGuess.round(level, zones, (BlockPos)head, nobodys, holey && underSummary ? 1 : 0);
            if (hit2 < 0 && !underSummary) continue;
            for (Direction aside : Direction.Type.HORIZONTAL) {
                int nz;
                int nx = x + aside.getOffsetX();
                if (!HomeGuess.nearby(zones, (double)nx + 0.5, (double)(nz = z + aside.getOffsetZ()) + 0.5, 5)) continue;
                for (int ny = Math.max(zones.lower(), y - 1); ny <= Math.min(topFeet, y + 1); ++ny) {
                    long neighbor = BlockPos.asLong((int)nx, (int)ny, (int)nz);
                    if (!look.add(neighbor)) continue;
                    queue.enqueue(neighbor);
                }
            }
            BlockPos feet = new BlockPos(x, y, z);
            BlockState state = HomeGuess.block(level, feet);
            if (!HomeGuess.gettingUp(level, feet) || Terrain.wet(state) || !Terrain.standable((BlockView)level, feet, growth, state)) continue;
            (hit2 < 0 ? passages : place2).add(feet);
        }
        if (place2.isEmpty() || passages.isEmpty()) {
            return place2;
        }
        int mX0 = Integer.MAX_VALUE;
        int mX1 = Integer.MIN_VALUE;
        int mY0 = Integer.MAX_VALUE;
        int mY1 = Integer.MIN_VALUE;
        int mZ0 = Integer.MAX_VALUE;
        int mZ1 = Integer.MIN_VALUE;
        for (BlockPos p : place2) {
            mX0 = Math.min(mX0, p.getX());
            mX1 = Math.max(mX1, p.getX());
            mY0 = Math.min(mY0, p.getY());
            mY1 = Math.max(mY1, p.getY());
            mZ0 = Math.min(mZ0, p.getZ());
            mZ1 = Math.max(mZ1, p.getZ());
        }
        for (BlockPos p : passages) {
            if (p.getX() < mX0 || p.getX() > mX1 || p.getY() < mY0 || p.getY() > mY1 || p.getZ() < mZ0 || p.getZ() > mZ1) continue;
            place2.add(p);
        }
        return place2;
    }

    private static boolean exit(ServerWorld level, Zones.Zone zones, BlockPos fromWhere, LongOpenHashSet wentAround) {
        LongArrayList queue = new LongArrayList();
        queue.add(fromWhere.asLong());
        wentAround.add(fromWhere.asLong());
        BlockPos.Mutable feet = new BlockPos.Mutable();
        BlockPos.Mutable head = new BlockPos.Mutable();
        int bypassed = 0;
        while (!queue.isEmpty()) {
            if (++bypassed > 4096) {
                return true;
            }
            long toward = queue.removeLong(queue.size() - 1);
            int x = BlockPos.unpackLongX((long)toward);
            int y = BlockPos.unpackLongY((long)toward);
            int z = BlockPos.unpackLongZ((long)toward);
            block1: for (Direction sides : Direction.Type.HORIZONTAL) {
                long with;
                int ny;
                int nz;
                int nx = x + sides.getOffsetX();
                boolean outside = !HomeGuess.nearby(zones, (double)nx + 0.5, (double)(nz = z + sides.getOffsetZ()) + 0.5, 3);
                for (int dy = -1; dy <= 1; ++dy) {
                    ny = y + dy;
                    feet.set(nx, ny, nz);
                    head.set(nx, ny + 1, nz);
                    if (outside) {
                        if (!HomeGuess.passed(level, (BlockPos)feet, (BlockPos)head)) continue;
                        return true;
                    }
                    with = feet.asLong();
                    if (ny < zones.lower() - 1 - 3 || ny > zones.top() || wentAround.contains(with) || !HomeGuess.passed(level, (BlockPos)feet, (BlockPos)head)) continue;
                    wentAround.add(with);
                    queue.add(with);
                }
                feet.set(nx, y, nz);
                head.set(nx, y + 1, nz);
                if (!HomeGuess.form(level, (BlockPos)feet).isEmpty() || !HomeGuess.form(level, (BlockPos)head).isEmpty()) continue;
                for (int k = 2; k <= 3; ++k) {
                    ny = y - k;
                    feet.set(nx, ny, nz);
                    head.set(nx, ny + 1, nz);
                    if (!HomeGuess.form(level, (BlockPos)head).isEmpty()) continue block1;
                    if (!HomeGuess.passed(level, (BlockPos)feet, (BlockPos)head)) continue;
                    if (outside) {
                        return true;
                    }
                    with = feet.asLong();
                    if (ny < zones.lower() - 1 - 3 || !wentAround.add(with)) continue block1;
                    queue.add(with);
                    continue block1;
                }
            }
        }
        return false;
    }

    private static boolean passed(ServerWorld level, BlockPos feet, BlockPos head) {
        boolean headYes;
        Block n2 = HomeGuess.block(level, feet).getBlock();
        Block b = HomeGuess.block(level, head).getBlock();
        boolean bl = headYes = b instanceof DoorBlock || HomeGuess.form(level, head).isEmpty();
        if (n2 instanceof DoorBlock || n2 instanceof FenceGateBlock) {
            return headYes;
        }
        VoxelShape lower = HomeGuess.form(level, feet);
        if (!lower.isEmpty()) {
            return lower.getMax(Direction.Axis.Y) <= 0.5 && headYes;
        }
        return !HomeGuess.form(level, feet.down()).isEmpty() && headYes;
    }

    private static boolean gettingUp(ServerWorld level, BlockPos feet) {
        VoxelShape lower = HomeGuess.form(level, feet);
        return lower.isEmpty() || lower.getMax(Direction.Axis.Y) <= 0.5;
    }

    private static int round(ServerWorld level, Zones.Zone zones, BlockPos cell, LongOpenHashSet cell2, int tolerance) {
        int natural = 0;
        int foreign2 = 0;
        int past = 0;
        for (Direction sides : Direction.Type.HORIZONTAL) {
            BlockPos.Mutable ray = cell.mutableCopy();
            boolean springy2 = false;
            for (int step2 = 0; step2 < 256; ++step2) {
                ray.move(sides);
                if (!HomeGuess.nearby(zones, (double)ray.getX() + 0.5, (double)ray.getZ() + 0.5, 5)) break;
                if (!HomeGuess.hard(level, (BlockPos)ray)) continue;
                springy2 = true;
                if (cell2.contains(ray.asLong())) break;
                ++natural;
                if (HomeGuess.nature(HomeGuess.block(level, (BlockPos)ray))) break;
                ++foreign2;
                break;
            }
            if (springy2 || ++past <= tolerance) continue;
            return -1;
        }
        return natural + 8 * foreign2;
    }

    public static boolean nature(BlockState state) {
        // 1.16.5: SHOVEL_MINEABLE тега нет (аналог — явные блоки), CALCITE/DRIPSTONE/AMETHYST/MOSS вырезаны.
        return state.getBlock().isIn(BlockTags.BASE_STONE_OVERWORLD) || state.getBlock().isIn(BlockTags.BASE_STONE_NETHER) || state.isOf(Blocks.DIRT) || state.isOf(Blocks.GRASS_BLOCK) || state.isOf(Blocks.SAND) || state.isOf(Blocks.RED_SAND) || state.isOf(Blocks.GRAVEL) || state.isOf(Blocks.CLAY) || state.getBlock() instanceof OreBlock || state.isOf(Blocks.SANDSTONE) || state.isOf(Blocks.RED_SANDSTONE) || state.isOf(Blocks.OBSIDIAN) || state.isOf(Blocks.BEDROCK) || state.isOf(Blocks.ICE) || state.isOf(Blocks.PACKED_ICE) || state.isOf(Blocks.BLUE_ICE);
    }

    private static boolean roof(ServerWorld level, Zones.Zone zones, BlockPos head, LongOpenHashSet cell2) {
        BlockPos.Mutable ray = head.mutableCopy();
        int toSummary = head.getY() + 3;
        for (int y = head.getY() + 1; y <= Math.max(zones.top(), toSummary); ++y) {
            ray.setY(y);
            if (!HomeGuess.hard(level, (BlockPos)ray) || y > zones.top() && (cell2.contains(ray.asLong()) || y > toSummary)) continue;
            return true;
        }
        return false;
    }

    static boolean nearby(Zones.Zone zones, double px, double pz, int radius) {
        if (HomeGuess.inside(zones, px, pz)) {
            return true;
        }
        double[] x = zones.x();
        double[] z = zones.z();
        int n = x.length;
        double nearest = Double.MAX_VALUE;
        for (int i = 0; i < n; ++i) {
            int j = (i + 1) % n;
            double dx = x[j] - x[i];
            double dz = z[j] - z[i];
            double length = dx * dx + dz * dz;
            double t = length == 0.0 ? 0.0 : Math.max(0.0, Math.min(1.0, ((px - x[i]) * dx + (pz - z[i]) * dz) / length));
            double qx = x[i] + t * dx - px;
            double qz = z[i] + t * dz - pz;
            nearest = Math.min(nearest, qx * qx + qz * qz);
        }
        return nearest <= (double)(radius * radius);
    }

    private static BlockState block(ServerWorld level, BlockPos pos) {
        WorldChunk piece3 = level.getChunkManager().getWorldChunk(pos.getX() >> 4, pos.getZ() >> 4);
        return piece3 == null ? Blocks.AIR.getDefaultState() : piece3.getBlockState(pos);
    }

    private static VoxelShape form(ServerWorld level, BlockPos pos) {
        return HomeGuess.block(level, pos).getCollisionShape((BlockView)level, pos);
    }

    private static boolean hard(ServerWorld level, BlockPos pos) {
        return !HomeGuess.form(level, pos).isEmpty();
    }

    private static boolean summary(ServerWorld level, BlockPos head) {
        BlockPos.Mutable ray = head.mutableCopy();
        for (int i = 1; i <= 3; ++i) {
            ray.setY(head.getY() + i);
            if (!HomeGuess.hard(level, (BlockPos)ray)) continue;
            return true;
        }
        return false;
    }

    static boolean furnace2(BlockState state) {
        return state.getBlock() instanceof AbstractFurnaceBlock;
    }

    static boolean work(BlockState state) {
        return state.isOf(Blocks.CRAFTING_TABLE) || state.getBlock() instanceof AbstractFurnaceBlock || state.isOf(Blocks.ANVIL) || state.isOf(Blocks.CHIPPED_ANVIL) || state.isOf(Blocks.DAMAGED_ANVIL) || state.isOf(Blocks.SMITHING_TABLE) || state.isOf(Blocks.STONECUTTER) || state.isOf(Blocks.LOOM) || state.isOf(Blocks.CARTOGRAPHY_TABLE) || state.isOf(Blocks.FLETCHING_TABLE) || state.isOf(Blocks.BREWING_STAND) || state.isOf(Blocks.ENCHANTING_TABLE) || state.isOf(Blocks.GRINDSTONE);
    }

    public static boolean inside(Zones.Zone zones, double px, double pz) {
        double[] x = zones.x();
        double[] z = zones.z();
        int n = x.length;
        for (int i = 0; i < n; ++i) {
            int j = (i + 1) % n;
            if (!((x[j] - x[i]) * (pz - z[i]) - (z[j] - z[i]) * (px - x[i]) < -1.0E-9)) continue;
            return false;
        }
        return true;
    }

    private static double min(double[] a) {
        double m = Double.MAX_VALUE;
        for (double v : a) {
            m = Math.min(m, v);
        }
        return m;
    }

    private static double max(double[] a) {
        double m = -1.7976931348623157E308;
        for (double v : a) {
            m = Math.max(m, v);
        }
        return m;
    }

    public static enum Tier {
        BUILDING("просто постройка", 0.0),
        SHACK("времянка", 0.2),
        ALMOST_HOME("почти дом", 0.5),
        HOME("дом", 0.8);

        public final String word2;
        public final double offFrom;

        private Tier(String word2, double offFrom) {
            this.word2 = word2;
            this.offFrom = offFrom;
        }
    }

    public static enum Clue {
        WALL("стены", 0.0),
        BOX("коробка", 0.69),
        ROOF("крыша", 0.62),
        DOOR("дверь", 0.45),
        WINDOW("окна", 0.52),
        BED("кровать", 1.0),
        CHEST("сундуки", 0.79),
        THING("вещи в сундуках", 0.06),
        CRAFTING_TABLE("верстак", 0.515),
        FURNACE("печь", 0.515),
        LIGHT_N("свет", 0.26),
        DECOR("декор", 0.72),
        CRAMPED("тесно", -0.31),
        WALLED("замуровано", -0.83),
        SPENDS_NIGHT("ночует тут", 1.5);

        public final String word2;
        public final double weight;

        private Clue(String word2, double weight) {
            this.word2 = word2;
            this.weight = weight;
        }

        public int bit() {
            return 1 << this.ordinal();
        }
    }

    public static enum Material {
        HANDY("подручное", -0.74),
        STONE("камень", -0.08),
        TREE("дерево", 0.0),
        PROCESSED("обработанное", 0.53);

        public final String word2;
        public final double weight;

        private Material(String word2, double weight) {
            this.word2 = word2;
            this.weight = weight;
        }
    }

    public record Features(int clue, float[] share, int area, float nature, float livedIn, float foreign) {
        public boolean exists(Clue by) {
            return (this.clue & by.bit()) != 0;
        }

        public float share2(Material m) {
            return this.share[m.ordinal()];
        }
    }

    public record Score(Zones.Zone zones, Features features, double chance) {
        public int clue() {
            return this.features.clue();
        }

        public Tier tier() {
            return HomeGuess.tier(this.chance);
        }

        public boolean home() {
            return this.tier() == Tier.HOME;
        }

        public boolean exists(Clue by) {
            return this.features.exists(by);
        }

        public String word() {
            return HomeGuess.word(this.clue());
        }

        public String material2() {
            return HomeGuess.material2(this.features.share());
        }
    }
}

