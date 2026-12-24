package net.donila.friend.diary;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.StructureTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.structure.Structure;

public final class Where {
    static final int UNDER_GROUND = 4;
    static final int CAVE = 150;
    static final int GORGE = 8;
    static final int AIR_FAR = 8;
    static final int AIR_NOT_MORE = 2000;
    static final int PIT_HIGHER = 2;
    static final int PIT_FAR = 3;
    static final int PIT_SIDES = 7;
    static final int WATER_FAR = 4;
    static final int OPENS_FAR = 8;
    static final int OPENS_DOWN = 20;
    static final int PUDDLE = 12;
    static final int POND = 250;
    static final int WATER_NOT_MORE = 400;
    static final int MINE_DEEPER = 5;
    static final int MINE_ROOF = 3;
    private static final Map<ServerLevel, EnumMap<Types, Long2IntOpenHashMap>> TERRAIN = new WeakHashMap<>();
    static final int ROOF_FAR = 64;

    private Where() {
    }

    public static String word(ServerLevel world3, BlockPos feet) {
        return takesApart(world3, feet).word();
    }

    public static Where.Place takesApart(ServerLevel world3, BlockPos feet) {
        int roof = roof(world3, feet);
        int terrain = terrain(world3, feet.getX(), feet.getZ(), Types.WORLD_SURFACE_WG);
        int lower = terrain - feet.getY();
        Holder<Biome> biome = world3.getBiome(feet);
        String nameBiome = biome.unwrapKey().map(toward -> toward.location().getPath()).orElse("?");
        String inWater = inWater(world3, feet);
        if (building2(world3, feet, StructureTags.MINESHAFT)) {
            return new Where.Place(inWater.isEmpty() ? "в заброшенной шахте" : inWater + ", в заброшенной шахте", nameBiome, roof, lower, 0, 0, 0);
        }

        if (roof > 0) {
            if (lower < 4) {
                List<String> parts = new ArrayList<>();
                parts.add("под крышей");
                if (!inWater.isEmpty()) {
                    parts.add(inWater);
                }

                withTop(world3, feet, biome, parts, !inWater.isEmpty());
                return new Where.Place(String.join(", ", parts), nameBiome, roof, lower, 0, 0, 0);
            } else {
                int air = flood(
                    world3,
                    feet,
                    2000,
                    cell -> Math.abs(cell.getX() - feet.getX()) <= 8
                        && Math.abs(cell.getY() - feet.getY()) <= 8
                        && Math.abs(cell.getZ() - feet.getZ()) <= 8
                        && world3.getBlockState(cell).isAir()
                );
                String underGround = !cave(biome) && air < 150 ? "под землёй" : "в пещере";
                return new Where.Place(inWater.isEmpty() ? underGround : inWater + ", " + underGround, nameBiome, roof, lower, air, 0, 0);
            }
        } else {
            List<String> parts = new ArrayList<>();
            if (!inWater.isEmpty()) {
                parts.add(inWater);
                withTop(world3, feet, biome, parts, true);
                return new Where.Place(String.join(", ", parts), nameBiome, roof, lower, 0, 0, 0);
            }

            int pit = pit(world3, feet);
            if (pit >= 7) {
                parts.add("в яме");
            } else if (lower >= 8) {
                parts.add("в ущелье");
            }

            int water2 = withTop(world3, feet, biome, parts, false);
            return new Where.Place(String.join(", ", parts), nameBiome, roof, lower, 0, water2, pit);
        }
    }

    private static String inWater(ServerLevel world3, BlockPos feet) {
        if (!world3.getFluidState(feet).is(FluidTags.WATER)) {
            return "";
        }

        int water2 = flood(world3, feet, 400, whereX -> world3.getFluidState(whereX).is(FluidTags.WATER));
        Holder<Biome> whose = world3.getBiome(feet);
        String where = water2 < 12
            ? "в луже"
            : (
                water2 < 250
                    ? "в пруду"
                    : (
                        !whose.is(BiomeTags.IS_OCEAN) && !whose.is(BiomeTags.IS_BEACH) && !whose.is(Biomes.STONY_SHORE)
                            ? (whose.is(BiomeTags.IS_RIVER) ? "в реке" : "в озере")
                            : "в море"
                    )
            );
        return world3.getFluidState(feet.above()).is(FluidTags.WATER) ? "под водой, " + where : where;
    }

    private static int withTop(ServerLevel world3, BlockPos feet, Holder<Biome> biome, List<String> parts, boolean inWater) {
        if (building2(world3, feet, StructureTags.VILLAGE)) {
            parts.add("в деревне");
        }

        String edge = edge(biome);
        if (!edge.isEmpty() && (!inWater || !water2(biome))) {
            parts.add(edge);
        }

        if (!inWater && !water2(biome)) {
            BlockPos water = water(world3, feet);
            if (water == null) {
                return 0;
            }

            int water2 = flood(world3, water, 400, where -> world3.getFluidState(where).is(FluidTags.WATER));
            if (water2 < 12) {
                parts.add("у лужи");
            } else if (water2 < 250) {
                parts.add("у пруда");
            } else {
                Holder<Biome> whose = world3.getBiome(water);
                parts.add(!whose.is(BiomeTags.IS_OCEAN) && !whose.is(BiomeTags.IS_BEACH) ? (whose.is(BiomeTags.IS_RIVER) ? "у реки" : "у озера") : "у моря");
            }

            return water2;
        } else {
            return 0;
        }
    }

    static String edge(Holder<Biome> biome) {
        if (biome.is(BiomeTags.IS_RIVER)) {
            return "у реки";
        } else if (biome.is(BiomeTags.IS_BEACH) || biome.is(Biomes.STONY_SHORE)) {
            return "на берегу";
        } else if (biome.is(BiomeTags.IS_OCEAN)) {
            return "у моря";
        } else if (biome.is(Biomes.SWAMP) || biome.is(Biomes.MANGROVE_SWAMP)) {
            return "на болоте";
        } else if (cave(biome)) {
            return "в пещере";
        } else if (biome.is(Biomes.MUSHROOM_FIELDS)) {
            return "на грибном острове";
        } else if (biome.is(Biomes.DESERT)) {
            return "в пустыне";
        } else if (biome.is(BiomeTags.IS_BADLANDS)) {
            return "в пустоши";
        } else if (biome.is(BiomeTags.IS_JUNGLE)) {
            return "в джунглях";
        } else if (biome.is(BiomeTags.IS_SAVANNA)) {
            return "в саванне";
        } else if (biome.is(Biomes.CHERRY_GROVE)) {
            return "в вишнёвой роще";
        } else if (biome.is(Biomes.MEADOW)) {
            return "на лугу";
        } else if (biome.is(BiomeTags.IS_MOUNTAIN)) {
            return "в горах";
        } else if (biome.is(BiomeTags.IS_TAIGA)) {
            return "в тайге";
        } else if (biome.is(BiomeTags.IS_FOREST)) {
            return "в лесу";
        } else if (biome.is(BiomeTags.IS_HILL)) {
            return "на холмах";
        } else if (biome.is(Biomes.SNOWY_PLAINS) || biome.is(Biomes.ICE_SPIKES)) {
            return "на снежной равнине";
        } else {
            return !biome.is(Biomes.PLAINS) && !biome.is(Biomes.SUNFLOWER_PLAINS) ? "" : "в поле";
        }
    }

    private static boolean water2(Holder<Biome> biome) {
        return biome.is(BiomeTags.IS_RIVER) || biome.is(BiomeTags.IS_BEACH) || biome.is(Biomes.STONY_SHORE) || biome.is(BiomeTags.IS_OCEAN);
    }

    private static boolean cave(Holder<Biome> biome) {
        return biome.is(Biomes.DRIPSTONE_CAVES) || biome.is(Biomes.LUSH_CAVES) || biome.is(Biomes.DEEP_DARK);
    }

    private static boolean building2(ServerLevel world3, BlockPos feet, TagKey<Structure> genus) {
        return world3.structureManager().getStructureWithPieceAt(feet, genus).isValid();
    }

    public static boolean inMine(ServerLevel world3, BlockPos feet) {
        return underGround(world3, feet) || world3.dimensionType().hasSkyLight() && building2(world3, feet, StructureTags.MINESHAFT);
    }

    public static boolean underGround(ServerLevel world3, BlockPos feet) {
        if (!world3.dimensionType().hasSkyLight()) {
            return false;
        }

        int lower = lowerTerrain(world3, feet);
        return lower >= 8 || lower >= 5 && roof(world3, feet) >= 3;
    }

    public static int lowerTerrain(ServerLevel world3, BlockPos feet) {
        return terrain(world3, feet.getX(), feet.getZ(), Types.OCEAN_FLOOR_WG) - feet.getY();
    }

    public static synchronized int terrain(ServerLevel world3, int x, int z, Types type) {
        Long2IntOpenHashMap map = TERRAIN.computeIfAbsent(world3, m -> new EnumMap<>(Types.class)).computeIfAbsent(type, tr -> {
            Long2IntOpenHashMap toward = new Long2IntOpenHashMap();
            toward.defaultReturnValue(Integer.MIN_VALUE);
            return toward;
        });
        long cell = (long)x << 32 | z & 4294967295L;
        int y = map.get(cell);
        if (y == Integer.MIN_VALUE) {
            y = world3.getChunkSource().getGenerator().getBaseHeight(x, z, type, world3, world3.getChunkSource().randomState());
            map.put(cell, y);
        }

        return y;
    }

    public static boolean underRoof(ServerLevel world3, BlockPos feet) {
        return roof(world3, feet) > 0;
    }

    private static int roof(ServerLevel world3, BlockPos feet) {
        int top = Math.min(world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, feet.getX(), feet.getZ()), feet.getY() + 2 + 64);
        int solid = 0;
        MutableBlockPos cell = new MutableBlockPos();

        for (int y = feet.getY() + 2; y < top; y++) {
            BlockState block = world3.getBlockState(cell.set(feet.getX(), y, feet.getZ()));
            if (block.blocksMotion() && !(block.getBlock() instanceof LeavesBlock)) {
                solid++;
            }
        }

        return solid;
    }

    private static int pit(ServerLevel world3, BlockPos feet) {
        int higher = 0;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx != 0 || dz != 0) {
                    int x = feet.getX() + dx * 3;
                    int z = feet.getZ() + dz * 3;
                    if (world3.hasChunkAt(new BlockPos(x, feet.getY(), z))) {
                        boolean stands = world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z) >= feet.getY() + 2;
                        boolean terrain = terrain(world3, x, z, Types.WORLD_SURFACE_WG) >= feet.getY() + 2;
                        if (stands && terrain) {
                            higher++;
                        }
                    }
                }
            }
        }

        return higher;
    }

    private static BlockPos water(ServerLevel world3, BlockPos feet) {
        for (BlockPos cell : BlockPos.withinManhattan(feet, 4, 2, 4)) {
            if (world3.hasChunkAt(cell) && world3.getFluidState(cell).is(FluidTags.WATER)) {
                return cell.immutable();
            }
        }

        return opensWater(world3, feet);
    }

    private static BlockPos opensWater(ServerLevel world3, BlockPos feet) {
        BlockPos nearest2 = null;
        double nearest = Double.MAX_VALUE;

        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                if (dx * dx + dz * dz <= 64) {
                    int x = feet.getX() + dx;
                    int z = feet.getZ() + dz;
                    if (world3.hasChunkAt(new BlockPos(x, feet.getY(), z))) {
                        BlockPos top = new BlockPos(x, world3.getHeight(Types.WORLD_SURFACE, x, z) - 1, z);
                        if (top.getY() >= feet.getY() - 20 && top.getY() <= feet.getY() + 2 && world3.getFluidState(top).is(FluidTags.WATER)) {
                            double far = top.distSqr(feet);
                            if (far < nearest) {
                                nearest2 = top;
                                nearest = far;
                            }
                        }
                    }
                }
            }
        }

        return nearest2;
    }

    private static int flood(ServerLevel world3, BlockPos began, int bound, Predicate<BlockPos> fit) {
        Set<BlockPos> was = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(began);
        was.add(began);
        int howMany = 0;

        while (!queue.isEmpty() && howMany < bound) {
            BlockPos cell = queue.poll();
            if (world3.hasChunkAt(cell) && fit.test(cell)) {
                howMany++;

                for (Direction whereTo : Direction.values()) {
                    BlockPos nearby = cell.relative(whereTo);
                    if (was.add(nearby)) {
                        queue.add(nearby);
                    }
                }
            }
        }

        return howMany;
    }

    public record Place(String word, String biome, int roof, int lower, int air, int water2, int pit) {
    }
}
