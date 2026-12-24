package net.donila.friend.home;

import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.donila.friend.move.Terrain;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.Plane;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Container;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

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

    public static HomeGuess.Tier tier(double p) {
        HomeGuess.Tier result = HomeGuess.Tier.BUILDING;

        for (HomeGuess.Tier with : HomeGuess.Tier.values()) {
            if (p >= with.offFrom) {
                result = with;
            }
        }

        return result;
    }

    public static HomeGuess.Tier tier(double p, HomeGuess.Tier was) {
        if (was == null) {
            return tier(p);
        }

        HomeGuess.Tier[] all = HomeGuess.Tier.values();
        int i = was.ordinal();

        while (i + 1 < all.length && p >= all[i + 1].offFrom + 0.05) {
            i++;
        }

        while (i > 0 && p < all[i].offFrom - 0.05) {
            i--;
        }

        return all[i];
    }

    public static String word(int clue) {
        StringBuilder s = new StringBuilder();

        for (HomeGuess.Clue by : HomeGuess.Clue.values()) {
            if ((clue & by.bit()) != 0) {
                s.append(s.isEmpty() ? "" : ", ").append(by.word2);
            }
        }

        return s.toString();
    }

    public static String material2(float[] share) {
        List<HomeGuess.Material> orderly = new ArrayList<>(List.of(HomeGuess.Material.values()));
        orderly.sort(Comparator.<HomeGuess.Material>comparingDouble(mX -> share[mX.ordinal()]).reversed());
        StringBuilder s = new StringBuilder();

        for (HomeGuess.Material m : orderly) {
            if (share[m.ordinal()] >= 0.05F) {
                s.append(s.isEmpty() ? "" : ", ").append(String.format(Locale.ROOT, "%s %.0f%%", m.word2, share[m.ordinal()] * 100.0F));
            }
        }

        return s.toString();
    }

    public static double chance(HomeGuess.Features p) {
        double sum = -2.74;

        for (HomeGuess.Clue by : HomeGuess.Clue.values()) {
            if (p.exists(by)) {
                sum += by.weight;
            }
        }

        for (HomeGuess.Material m : HomeGuess.Material.values()) {
            sum += m.weight * p.share2(m);
        }

        sum += -0.33 * p.nature();
        sum += 1.2 * p.livedIn();
        return 1.0 / (1.0 + Math.exp(-sum));
    }

    public static List<HomeGuess.Score> rate(ServerLevel level, BlockPos center, int radius) {
        return rate(level, center, radius, null);
    }

    public static List<HomeGuess.Score> rate(ServerLevel level, BlockPos center, int radius, ServerPlayer player) {
        LongOpenHashSet cell2 = cell2(level, center, radius);
        List<HomeGuess.Score> all = new ArrayList<>();

        for (Zones.Zone zones : Zones.zones2(cell2)) {
            HomeGuess.Features p = features(level, zones, cell2, player);
            all.add(new HomeGuess.Score(zones, p, chance(p)));
        }

        all.sort(Comparator.comparingDouble(HomeGuess.Score::chance).reversed());
        return all;
    }

    public static Optional<HomeGuess.Score> home(ServerLevel level, BlockPos center, int radius) {
        return home(level, center, radius, null);
    }

    public static Optional<HomeGuess.Score> home(ServerLevel level, BlockPos center, int radius, ServerPlayer player) {
        List<HomeGuess.Score> all = rate(level, center, radius, player);
        return !all.isEmpty() && all.get(0).home() ? Optional.of(all.get(0)) : Optional.empty();
    }

    private static LongOpenHashSet cell2(ServerLevel level, BlockPos center, int radius) {
        Placed mark = Placed.of(level);
        LongOpenHashSet cell2 = new LongOpenHashSet(mark.nearby(center, radius));
        LongArrayList queue = new LongArrayList();
        LongIterator neighbor = cell2.iterator();

        while (neighbor.hasNext()) {
            long toward = (Long)neighbor.next();
            if (Math.abs(BlockPos.getX(toward) - center.getX()) == radius
                || Math.abs(BlockPos.getY(toward) - center.getY()) == radius
                || Math.abs(BlockPos.getZ(toward) - center.getZ()) == radius) {
                queue.add(toward);
            }
        }

        MutableBlockPos neighborValue = new MutableBlockPos();

        while (!queue.isEmpty() && cell2.size() < 32768) {
            long toward = queue.removeLong(queue.size() - 1);
            int x = BlockPos.getX(toward);
            int y = BlockPos.getY(toward);
            int z = BlockPos.getZ(toward);

            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        long with = BlockPos.asLong(x + dx, y + dy, z + dz);
                        if (!cell2.contains(with) && mark.exists(neighborValue.set(x + dx, y + dy, z + dz))) {
                            cell2.add(with);
                            queue.add(with);
                        }
                    }
                }
            }
        }

        return cell2;
    }

    public static HomeGuess.Features features(ServerLevel level, Zones.Zone zones, LongOpenHashSet cell2) {
        return features(level, zones, cell2, null);
    }

    public static HomeGuess.Features features(ServerLevel level, Zones.Zone zones, LongOpenHashSet cell2, ServerPlayer player) {
        int clue = HomeGuess.Clue.WALL.bit();
        int[] material = new int[HomeGuess.Material.values().length];
        int x0 = (int)Math.floor(min(zones.x()));
        int x1 = (int)Math.ceil(max(zones.x())) - 1;
        int z0 = (int)Math.floor(min(zones.z()));
        int z1 = (int)Math.ceil(max(zones.z())) - 1;
        MutableBlockPos pos = new MutableBlockPos();
        LongIterator box = cell2.iterator();

        while (box.hasNext()) {
            long toward = (Long)box.next();
            int x = BlockPos.getX(toward);
            int y = BlockPos.getY(toward);
            int z = BlockPos.getZ(toward);
            if (y >= zones.lower() && y < zones.top() && inside(zones, x + 0.5, z + 0.5)) {
                LevelChunk piece3 = level.getChunkSource().getChunkNow(x >> 4, z >> 4);
                if (piece3 != null) {
                    pos.set(x, y, z);
                    BlockState state = piece3.getBlockState(pos);
                    Block block = state.getBlock();
                    if (block instanceof DoorBlock) {
                        clue |= HomeGuess.Clue.DOOR.bit();
                    } else if (block instanceof BedBlock) {
                        clue |= HomeGuess.Clue.BED.bit();
                    } else if (block instanceof ChestBlock || block instanceof BarrelBlock) {
                        clue |= HomeGuess.Clue.CHEST.bit();
                        if (piece3.getBlockEntity(pos) instanceof Container boxN && !boxN.isEmpty()) {
                            clue |= HomeGuess.Clue.THING.bit();
                        }
                    } else if (furnace2(state)) {
                        clue |= HomeGuess.Clue.FURNACE.bit();
                    } else if (work(state)) {
                        clue |= HomeGuess.Clue.CRAFTING_TABLE.bit();
                    } else if (state.getLightEmission() > 0) {
                        clue |= HomeGuess.Clue.LIGHT_N.bit();
                    } else if (block instanceof HalfTransparentBlock || block instanceof IronBarsBlock) {
                        clue |= HomeGuess.Clue.WINDOW.bit();
                    } else if (decor(state)) {
                        clue |= HomeGuess.Clue.DECOR.bit();
                    } else if (!state.getCollisionShape(piece3, pos).isEmpty()) {
                        material[material(state).ordinal()]++;
                    }
                }
            }
        }

        if ((clue & HomeGuess.Clue.DECOR.bit()) == 0
            && !level.getEntitiesOfClass(
                    HangingEntity.class, new AABB(x0, zones.lower(), z0, x1 + 1, zones.top(), z1 + 1), thing2 -> inside(zones, thing2.getX(), thing2.getZ())
                )
                .isEmpty()) {
            clue |= HomeGuess.Clue.DECOR.bit();
        }

        int boxValue = 0;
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
        MutableBlockPos feet = new MutableBlockPos();
        MutableBlockPos head = new MutableBlockPos();
        int topFeet = Math.max(zones.top() - 2, zones.lower());
        LongOpenHashSet look = new LongOpenHashSet();
        LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
        double middleX = 0.0;
        double middleZ = 0.0;

        for (int i = 0; i < zones.x().length; i++) {
            middleX += zones.x()[i] / zones.x().length;
            middleZ += zones.z()[i] / zones.z().length;
        }

        boolean holey = Structures.existsParts(level, BlockPos.containing(middleX, zones.lower(), middleZ));

        for (int y = zones.lower(); y <= topFeet; y++) {
            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) {
                    if (inside(zones, x + 0.5, z + 0.5)) {
                        long toward = BlockPos.asLong(x, y, z);
                        look.add(toward);
                        queue.enqueue(toward);
                    }
                }
            }
        }

        while (!queue.isEmpty()) {
            long toward = queue.dequeueLong();
            int x = BlockPos.getX(toward);
            int y = BlockPos.getY(toward);
            int z = BlockPos.getZ(toward);
            head.set(x, y + 1, z);
            if (form(level, head).isEmpty()) {
                boolean underSummary = summary(level, head);
                int hit2 = round(level, zones, head, cell2, holey && underSummary ? 1 : 0);
                if (hit2 >= 0 || underSummary) {
                    for (Direction aside : Plane.HORIZONTAL) {
                        int nx = x + aside.getStepX();
                        int nz = z + aside.getStepZ();
                        if (nearby(zones, nx + 0.5, nz + 0.5, 5)) {
                            for (int ny = Math.max(zones.lower(), y - 1); ny <= Math.min(topFeet, y + 1); ny++) {
                                long neighbor = BlockPos.asLong(nx, ny, nz);
                                if (look.add(neighbor)) {
                                    queue.enqueue(neighbor);
                                }
                            }
                        }
                    }

                    if (hit2 >= 0) {
                        int column = (x - ex0) * width + (z - ez0);
                        if (column >= 0 && column < column2.length && !column2[column]) {
                            column2[column] = true;
                            area++;
                        }

                        feet.set(x, y, z);
                        boolean stands2 = gettingUp(level, feet);
                        if (stands2 || furniture(level.getBlockState(feet))) {
                            boxValue++;
                            natural += hit2 & 7;
                            foreign2 += hit2 >> 3;
                            if (roof(level, zones, head, cell2)) {
                                underRoof++;
                            }

                            if (!exit && stands2 && !wentAround.contains(feet.asLong()) && passed(level, feet, head)) {
                                exit = exit(level, zones, feet, wentAround);
                            }

                            if (boxValue >= 2 && underRoof >= 2 && area > 3 && exit) {
                                break;
                            }
                        }
                    }
                }
            }
        }

        if (boxValue >= 2) {
            clue |= HomeGuess.Clue.BOX.bit();
            if (area <= 3) {
                clue |= HomeGuess.Clue.CRAMPED.bit();
            }

            if (!exit) {
                clue |= HomeGuess.Clue.WALLED.bit();
            }
        }

        if (underRoof >= 2) {
            clue |= HomeGuess.Clue.ROOF.bit();
        }

        int all2 = 0;

        for (int n : material) {
            all2 += n;
        }

        float[] share = new float[material.length];

        for (int i = 0; i < material.length && all2 > 0; i++) {
            share[i] = (float)material[i] / all2;
        }

        float nature = boxValue >= 2 ? natural / (4.0F * boxValue) : 0.0F;
        float foreign = boxValue >= 2 ? foreign2 / (4.0F * boxValue) : 0.0F;
        float livedIn = 0.0F;
        if (player != null) {
            BlockPos bed = player.getRespawnPosition();
            if (bed != null
                && player.getRespawnDimension() == level.dimension()
                && bed.getY() >= zones.lower() - 1
                && bed.getY() <= zones.top()
                && nearby(zones, bed.getX() + 0.5, bed.getZ() + 0.5, 1)) {
                clue |= HomeGuess.Clue.SPENDS_NIGHT.bit();
            }

            double seconds = Presence.of(level).howMany(player.getUUID(), zones, 2, level.getGameTime());
            livedIn = (float)(1.0 - Math.exp(-seconds / 1200.0));
        }

        return new HomeGuess.Features(clue, share, area, nature, livedIn, foreign);
    }

    public static HomeGuess.Material material(BlockState state) {
        if (state.is(BlockTags.MINEABLE_WITH_SHOVEL) || state.is(Blocks.NETHERRACK)) {
            return HomeGuess.Material.HANDY;
        } else if (state.is(BlockTags.BASE_STONE_OVERWORLD)
            || state.is(BlockTags.BASE_STONE_NETHER)
            || state.is(Blocks.COBBLESTONE)
            || state.is(Blocks.MOSSY_COBBLESTONE)
            || state.is(Blocks.COBBLED_DEEPSLATE)) {
            return HomeGuess.Material.STONE;
        } else {
            return !state.is(BlockTags.LOGS)
                    && !state.is(BlockTags.PLANKS)
                    && !state.is(BlockTags.WOODEN_SLABS)
                    && !state.is(BlockTags.WOODEN_STAIRS)
                    && !state.is(BlockTags.WOODEN_FENCES)
                ? HomeGuess.Material.PROCESSED
                : HomeGuess.Material.TREE;
        }
    }

    public static boolean furniture(BlockState state) {
        Block block = state.getBlock();
        return block instanceof BedBlock || block instanceof ChestBlock || block instanceof BarrelBlock || work(state) || decor(state);
    }

    private static boolean decor(BlockState state) {
        return state.is(BlockTags.WOOL_CARPETS)
            || state.is(BlockTags.FLOWER_POTS)
            || state.is(BlockTags.BANNERS)
            || state.is(BlockTags.CANDLES)
            || state.is(BlockTags.ALL_SIGNS)
            || state.is(Blocks.BOOKSHELF)
            || state.is(Blocks.CHISELED_BOOKSHELF)
            || state.is(Blocks.DECORATED_POT)
            || state.is(Blocks.LECTERN)
            || state.is(Blocks.JUKEBOX)
            || state.is(Blocks.CAKE)
            || state.getBlock() instanceof AbstractSkullBlock;
    }

    public static List<BlockPos> place2(ServerLevel level, Zones.Zone zones, double growth) {
        int x0 = (int)Math.floor(min(zones.x()));
        int x1 = (int)Math.ceil(max(zones.x())) - 1;
        int z0 = (int)Math.floor(min(zones.z()));
        int z1 = (int)Math.ceil(max(zones.z())) - 1;
        int topFeet = Math.max(zones.top() - 2, zones.lower());
        double middleX = 0.0;
        double middleZ = 0.0;

        for (int i = 0; i < zones.x().length; i++) {
            middleX += zones.x()[i] / zones.x().length;
            middleZ += zones.z()[i] / zones.z().length;
        }

        boolean holey = Structures.existsParts(level, BlockPos.containing(middleX, zones.lower(), middleZ));
        LongOpenHashSet nobodys = new LongOpenHashSet();
        LongOpenHashSet look = new LongOpenHashSet();
        LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
        List<BlockPos> place2 = new ArrayList<>();
        List<BlockPos> passages = new ArrayList<>();
        MutableBlockPos head = new MutableBlockPos();

        for (int y = zones.lower(); y <= topFeet; y++) {
            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) {
                    if (inside(zones, x + 0.5, z + 0.5)) {
                        long toward = BlockPos.asLong(x, y, z);
                        look.add(toward);
                        queue.enqueue(toward);
                    }
                }
            }
        }

        while (!queue.isEmpty() && look.size() < 16384) {
            long toward = queue.dequeueLong();
            int x = BlockPos.getX(toward);
            int y = BlockPos.getY(toward);
            int z = BlockPos.getZ(toward);
            if (level.getChunkSource().getChunkNow(x >> 4, z >> 4) != null) {
                head.set(x, y + 1, z);
                if (form(level, head).isEmpty()) {
                    boolean underSummary = summary(level, head);
                    int hit2 = round(level, zones, head, nobodys, holey && underSummary ? 1 : 0);
                    if (hit2 >= 0 || underSummary) {
                        for (Direction aside : Plane.HORIZONTAL) {
                            int nx = x + aside.getStepX();
                            int nz = z + aside.getStepZ();
                            if (nearby(zones, nx + 0.5, nz + 0.5, 5)) {
                                for (int ny = Math.max(zones.lower(), y - 1); ny <= Math.min(topFeet, y + 1); ny++) {
                                    long neighbor = BlockPos.asLong(nx, ny, nz);
                                    if (look.add(neighbor)) {
                                        queue.enqueue(neighbor);
                                    }
                                }
                            }
                        }

                        BlockPos feet = new BlockPos(x, y, z);
                        BlockState state = block(level, feet);
                        if (gettingUp(level, feet) && !Terrain.wet(state) && Terrain.standable(level, feet, growth, state)) {
                            (hit2 < 0 ? passages : place2).add(feet);
                        }
                    }
                }
            }
        }

        if (!place2.isEmpty() && !passages.isEmpty()) {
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
                if (p.getX() >= mX0 && p.getX() <= mX1 && p.getY() >= mY0 && p.getY() <= mY1 && p.getZ() >= mZ0 && p.getZ() <= mZ1) {
                    place2.add(p);
                }
            }

            return place2;
        } else {
            return place2;
        }
    }

    private static boolean exit(ServerLevel level, Zones.Zone zones, BlockPos fromWhere, LongOpenHashSet wentAround) {
        LongArrayList queue = new LongArrayList();
        queue.add(fromWhere.asLong());
        wentAround.add(fromWhere.asLong());
        MutableBlockPos feet = new MutableBlockPos();
        MutableBlockPos head = new MutableBlockPos();
        int bypassed = 0;

        while (!queue.isEmpty()) {
            if (++bypassed > 4096) {
                return true;
            }

            long toward = queue.removeLong(queue.size() - 1);
            int x = BlockPos.getX(toward);
            int y = BlockPos.getY(toward);
            int z = BlockPos.getZ(toward);

            for (Direction sides : Plane.HORIZONTAL) {
                int nx = x + sides.getStepX();
                int nz = z + sides.getStepZ();
                boolean outside = !nearby(zones, nx + 0.5, nz + 0.5, 3);

                for (int dy = -1; dy <= 1; dy++) {
                    int ny = y + dy;
                    feet.set(nx, ny, nz);
                    head.set(nx, ny + 1, nz);
                    if (outside) {
                        if (passed(level, feet, head)) {
                            return true;
                        }
                    } else {
                        long with = feet.asLong();
                        if (ny >= zones.lower() - 1 - 3 && ny <= zones.top() && !wentAround.contains(with) && passed(level, feet, head)) {
                            wentAround.add(with);
                            queue.add(with);
                        }
                    }
                }

                feet.set(nx, y, nz);
                head.set(nx, y + 1, nz);
                if (form(level, feet).isEmpty() && form(level, head).isEmpty()) {
                    for (int k = 2; k <= 3; k++) {
                        int ny = y - k;
                        feet.set(nx, ny, nz);
                        head.set(nx, ny + 1, nz);
                        if (!form(level, head).isEmpty()) {
                            break;
                        }

                        if (passed(level, feet, head)) {
                            if (outside) {
                                return true;
                            }

                            long with = feet.asLong();
                            if (ny >= zones.lower() - 1 - 3 && wentAround.add(with)) {
                                queue.add(with);
                            }
                            break;
                        }
                    }
                }
            }
        }

        return false;
    }

    private static boolean passed(ServerLevel level, BlockPos feet, BlockPos head) {
        Block n2 = block(level, feet).getBlock();
        Block b = block(level, head).getBlock();
        boolean headYes = b instanceof DoorBlock || form(level, head).isEmpty();
        if (!(n2 instanceof DoorBlock) && !(n2 instanceof FenceGateBlock)) {
            VoxelShape lower = form(level, feet);
            return !lower.isEmpty() ? lower.max(Axis.Y) <= 0.5 && headYes : !form(level, feet.below()).isEmpty() && headYes;
        } else {
            return headYes;
        }
    }

    private static boolean gettingUp(ServerLevel level, BlockPos feet) {
        VoxelShape lower = form(level, feet);
        return lower.isEmpty() || lower.max(Axis.Y) <= 0.5;
    }

    private static int round(ServerLevel level, Zones.Zone zones, BlockPos cell, LongOpenHashSet cell2, int tolerance) {
        int natural = 0;
        int foreign2 = 0;
        int past = 0;

        for (Direction sides : Plane.HORIZONTAL) {
            MutableBlockPos ray = cell.mutable();
            boolean springy2 = false;

            for (int step2 = 0; step2 < 256; step2++) {
                ray.move(sides);
                if (!nearby(zones, ray.getX() + 0.5, ray.getZ() + 0.5, 5)) {
                    break;
                }

                if (hard(level, ray)) {
                    springy2 = true;
                    if (!cell2.contains(ray.asLong())) {
                        natural++;
                        if (!nature(block(level, ray))) {
                            foreign2++;
                        }
                    }
                    break;
                }
            }

            if (!springy2) {
                if (++past > tolerance) {
                    return -1;
                }
            }
        }

        return natural + 8 * foreign2;
    }

    public static boolean nature(BlockState state) {
        return state.is(BlockTags.BASE_STONE_OVERWORLD)
            || state.is(BlockTags.BASE_STONE_NETHER)
            || state.is(BlockTags.MINEABLE_WITH_SHOVEL)
            || state.is(BlockTags.COAL_ORES)
            || state.is(BlockTags.IRON_ORES)
            || state.is(BlockTags.COPPER_ORES)
            || state.is(BlockTags.GOLD_ORES)
            || state.is(BlockTags.REDSTONE_ORES)
            || state.is(BlockTags.LAPIS_ORES)
            || state.is(BlockTags.DIAMOND_ORES)
            || state.is(BlockTags.EMERALD_ORES)
            || state.is(Blocks.SANDSTONE)
            || state.is(Blocks.RED_SANDSTONE)
            || state.is(Blocks.OBSIDIAN)
            || state.is(Blocks.BEDROCK)
            || state.is(Blocks.CALCITE)
            || state.is(Blocks.DRIPSTONE_BLOCK)
            || state.is(Blocks.AMETHYST_BLOCK)
            || state.is(Blocks.MOSS_BLOCK)
            || state.is(Blocks.ICE)
            || state.is(Blocks.PACKED_ICE)
            || state.is(Blocks.BLUE_ICE);
    }

    private static boolean roof(ServerLevel level, Zones.Zone zones, BlockPos head, LongOpenHashSet cell2) {
        MutableBlockPos ray = head.mutable();
        int toSummary = head.getY() + 3;

        for (int y = head.getY() + 1; y <= Math.max(zones.top(), toSummary); y++) {
            ray.setY(y);
            if (hard(level, ray) && (y <= zones.top() || !cell2.contains(ray.asLong()) && y <= toSummary)) {
                return true;
            }
        }

        return false;
    }

    static boolean nearby(Zones.Zone zones, double px, double pz, int radius) {
        if (inside(zones, px, pz)) {
            return true;
        }

        double[] x = zones.x();
        double[] z = zones.z();
        int n = x.length;
        double nearest = Double.MAX_VALUE;

        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            double dx = x[j] - x[i];
            double dz = z[j] - z[i];
            double length = dx * dx + dz * dz;
            double t = length == 0.0 ? 0.0 : Math.max(0.0, Math.min(1.0, ((px - x[i]) * dx + (pz - z[i]) * dz) / length));
            double qx = x[i] + t * dx - px;
            double qz = z[i] + t * dz - pz;
            nearest = Math.min(nearest, qx * qx + qz * qz);
        }

        return nearest <= radius * radius;
    }

    private static BlockState block(ServerLevel level, BlockPos pos) {
        LevelChunk piece3 = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
        return piece3 == null ? Blocks.AIR.defaultBlockState() : piece3.getBlockState(pos);
    }

    private static VoxelShape form(ServerLevel level, BlockPos pos) {
        return block(level, pos).getCollisionShape(level, pos);
    }

    private static boolean hard(ServerLevel level, BlockPos pos) {
        return !form(level, pos).isEmpty();
    }

    private static boolean summary(ServerLevel level, BlockPos head) {
        MutableBlockPos ray = head.mutable();

        for (int i = 1; i <= 3; i++) {
            ray.setY(head.getY() + i);
            if (hard(level, ray)) {
                return true;
            }
        }

        return false;
    }

    static boolean furnace2(BlockState state) {
        return state.getBlock() instanceof AbstractFurnaceBlock;
    }

    static boolean work(BlockState state) {
        return state.is(Blocks.CRAFTING_TABLE)
            || state.getBlock() instanceof AbstractFurnaceBlock
            || state.is(Blocks.ANVIL)
            || state.is(Blocks.CHIPPED_ANVIL)
            || state.is(Blocks.DAMAGED_ANVIL)
            || state.is(Blocks.SMITHING_TABLE)
            || state.is(Blocks.STONECUTTER)
            || state.is(Blocks.LOOM)
            || state.is(Blocks.CARTOGRAPHY_TABLE)
            || state.is(Blocks.FLETCHING_TABLE)
            || state.is(Blocks.BREWING_STAND)
            || state.is(Blocks.ENCHANTING_TABLE)
            || state.is(Blocks.GRINDSTONE);
    }

    public static boolean inside(Zones.Zone zones, double px, double pz) {
        double[] x = zones.x();
        double[] z = zones.z();
        int n = x.length;

        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            if ((x[j] - x[i]) * (pz - z[i]) - (z[j] - z[i]) * (px - x[i]) < -1.0E-9) {
                return false;
            }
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
        double m = -Double.MAX_VALUE;

        for (double v : a) {
            m = Math.max(m, v);
        }

        return m;
    }

    public enum Material {
        HANDY("подручное", -0.74),
        STONE("камень", -0.08),
        TREE("дерево", 0.0),
        PROCESSED("обработанное", 0.53);

        public final String word2;
        public final double weight;

        Material(String word2, double weight) {
            this.word2 = word2;
            this.weight = weight;
        }
    }

    public record Score(Zones.Zone zones, HomeGuess.Features features, double chance) {
        public int clue() {
            return this.features.clue();
        }

        public HomeGuess.Tier tier() {
            return HomeGuess.tier(this.chance);
        }

        public boolean home() {
            return this.tier() == HomeGuess.Tier.HOME;
        }

        public boolean exists(HomeGuess.Clue by) {
            return this.features.exists(by);
        }

        public String word() {
            return HomeGuess.word(this.clue());
        }

        public String material2() {
            return HomeGuess.material2(this.features.share());
        }
    }

    public record Features(int clue, float[] share, int area, float nature, float livedIn, float foreign) {
        public boolean exists(HomeGuess.Clue by) {
            return (this.clue & by.bit()) != 0;
        }

        public float share2(HomeGuess.Material m) {
            return this.share[m.ordinal()];
        }
    }

    public enum Tier {
        BUILDING("ПОСТРОЙКА", "просто постройка", 0.0),
        SHACK("ВРЕМЯНКА", "времянка", 0.2),
        ALMOST_HOME("ПОЧТИ_ДОМ", "почти дом", 0.5),
        HOME("ДОМ", "дом", 0.8);

        public final String savedName;

        public static Tier fromSavedName(String name) {
            for (Tier value : values()) {
                if (value.savedName.equals(name)) {
                    return value;
                }
            }
            return valueOf(name);
        }

        public final String word2;
        public final double offFrom;

        Tier(String savedName, String word2, double offFrom) {
            this.savedName = savedName;
            this.word2 = word2;
            this.offFrom = offFrom;
        }
    }

    public enum Clue {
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

        Clue(String word2, double weight) {
            this.word2 = word2;
            this.weight = weight;
        }

        public int bit() {
            return 1 << this.ordinal();
        }
    }
}
