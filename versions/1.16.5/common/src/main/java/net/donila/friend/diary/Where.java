/*
 * Decompiled with CFR 0.152, ported to 1.16.5.
 * Логика описания места сохранена; биомы — через Biome.Category (BiomeTags нет в 1.16.5),
 * структуры — StructureFeature. Биомы 1.17+ (вишня/луг/мангр/пещерные) вырезаны.
 */
package net.donila.friend.diary;
import net.minecraft.util.registry.BuiltinRegistries;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Predicate;
import net.minecraft.block.BlockState;
import net.minecraft.block.LeavesBlock;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructureStart;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeKeys;
import net.minecraft.world.gen.feature.StructureFeature;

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
    private static final Map<ServerWorld, EnumMap<Heightmap.Type, Long2IntOpenHashMap>> TERRAIN = new WeakHashMap<ServerWorld, EnumMap<Heightmap.Type, Long2IntOpenHashMap>>();
    static final int ROOF_FAR = 64;

    private Where() {
    }

    public static String word(ServerWorld world3, BlockPos feet) {
        return Where.takesApart(world3, feet).word();
    }

    public static Place takesApart(ServerWorld world3, BlockPos feet) {
        int roof = Where.roof(world3, feet);
        int terrain = Where.terrain(world3, feet.getX(), feet.getZ(), Heightmap.Type.WORLD_SURFACE_WG);
        int lower = terrain - feet.getY();
        Biome biome = world3.getBiome(feet);
        Identifier nameBiomeId = BuiltinRegistries.BIOME.getId(biome);
        String nameBiome = nameBiomeId == null ? "?" : nameBiomeId.getPath();
        String inWater = Where.inWater(world3, feet);
        if (Where.building2(world3, feet, StructureFeature.MINESHAFT)) {
            return new Place((String)(inWater.isEmpty() ? "в заброшенной шахте" : inWater + ", в заброшенной шахте"), nameBiome, roof, lower, 0, 0, 0);
        }
        if (roof > 0) {
            if (lower >= 4) {
                int air = Where.flood(world3, feet, 2000, cell -> Math.abs(cell.getX() - feet.getX()) <= 8 && Math.abs(cell.getY() - feet.getY()) <= 8 && Math.abs(cell.getZ() - feet.getZ()) <= 8 && world3.getBlockState(cell).isAir());
                String underGround = Where.cave(biome) || air >= 150 ? "в пещере" : "под землёй";
                return new Place((String)(inWater.isEmpty() ? underGround : inWater + ", " + underGround), nameBiome, roof, lower, air, 0, 0);
            }
            ArrayList<String> parts = new ArrayList<String>();
            parts.add("под крышей");
            if (!inWater.isEmpty()) {
                parts.add(inWater);
            }
            Where.withTop(world3, feet, biome, parts, !inWater.isEmpty());
            return new Place(String.join((CharSequence)", ", parts), nameBiome, roof, lower, 0, 0, 0);
        }
        ArrayList<String> parts = new ArrayList<String>();
        if (!inWater.isEmpty()) {
            parts.add(inWater);
            Where.withTop(world3, feet, biome, parts, true);
            return new Place(String.join((CharSequence)", ", parts), nameBiome, roof, lower, 0, 0, 0);
        }
        int pit = Where.pit(world3, feet);
        if (pit >= 7) {
            parts.add("в яме");
        } else if (lower >= 8) {
            parts.add("в ущелье");
        }
        int water2 = Where.withTop(world3, feet, biome, parts, false);
        return new Place(String.join((CharSequence)", ", parts), nameBiome, roof, lower, 0, water2, pit);
    }

    private static String inWater(ServerWorld world3, BlockPos feet) {
        if (!world3.getFluidState(feet).isIn(FluidTags.WATER)) {
            return "";
        }
        int water2 = Where.flood(world3, feet, 400, where -> world3.getFluidState(where).isIn(FluidTags.WATER));
        Biome whose = world3.getBiome(feet);
        Biome.Category toward = whose.getCategory();
        String where2 = water2 < 12 ? "в луже" : (water2 < 250 ? "в пруду" : (toward == Biome.Category.OCEAN || toward == Biome.Category.BEACH || whose == BuiltinRegistries.BIOME.get(BiomeKeys.STONE_SHORE) ? "в море" : (toward == Biome.Category.RIVER ? "в реке" : "в озере")));
        return world3.getFluidState(feet.up()).isIn(FluidTags.WATER) ? "под водой, " + where2 : where2;
    }

    private static int withTop(ServerWorld world3, BlockPos feet, Biome biome, List<String> parts, boolean inWater) {
        String edge;
        if (Where.building2(world3, feet, StructureFeature.VILLAGE)) {
            parts.add("в деревне");
        }
        if (!((edge = Where.edge(biome)).isEmpty() || inWater && Where.water2(biome))) {
            parts.add(edge);
        }
        if (inWater || Where.water2(biome)) {
            return 0;
        }
        BlockPos water = Where.water(world3, feet);
        if (water == null) {
            return 0;
        }
        int water2 = Where.flood(world3, water, 400, where -> world3.getFluidState(where).isIn(FluidTags.WATER));
        if (water2 < 12) {
            parts.add("у лужи");
        } else if (water2 < 250) {
            parts.add("у пруда");
        } else {
            Biome.Category toward = world3.getBiome(water).getCategory();
            parts.add(toward == Biome.Category.OCEAN || toward == Biome.Category.BEACH ? "у моря" : (toward == Biome.Category.RIVER ? "у реки" : "у озера"));
        }
        return water2;
    }

    static String edge(Biome biome) {
        Biome.Category toward = biome.getCategory();
        if (toward == Biome.Category.RIVER) {
            return "у реки";
        }
        if (toward == Biome.Category.BEACH || biome == BuiltinRegistries.BIOME.get(BiomeKeys.STONE_SHORE)) {
            return "на берегу";
        }
        if (toward == Biome.Category.OCEAN) {
            return "у моря";
        }
        if (toward == Biome.Category.SWAMP) {
            return "на болоте";
        }
        if (Where.cave(biome)) {
            return "в пещере";
        }
        if (toward == Biome.Category.MUSHROOM) {
            return "на грибном острове";
        }
        if (toward == Biome.Category.DESERT) {
            return "в пустыне";
        }
        if (toward == Biome.Category.MESA) {
            return "в пустоши";
        }
        if (toward == Biome.Category.JUNGLE) {
            return "в джунглях";
        }
        if (toward == Biome.Category.SAVANNA) {
            return "в саванне";
        }
        if (toward == Biome.Category.EXTREME_HILLS) {
            return "в горах";
        }
        if (toward == Biome.Category.TAIGA) {
            return "в тайге";
        }
        if (toward == Biome.Category.FOREST) {
            return "в лесу";
        }
        if (toward == Biome.Category.ICY || biome == BuiltinRegistries.BIOME.get(BiomeKeys.ICE_SPIKES)) {
            return "на снежной равнине";
        }
        if (toward == Biome.Category.PLAINS) {
            return "в поле";
        }
        return "";
    }

    private static boolean water2(Biome biome) {
        Biome.Category toward = biome.getCategory();
        return toward == Biome.Category.RIVER || toward == Biome.Category.BEACH || toward == Biome.Category.OCEAN || biome == BuiltinRegistries.BIOME.get(BiomeKeys.STONE_SHORE);
    }

    // 1.16.5: пещерных биомов (dripstone/lush/deep_dark) нет; пещера определяется по воздуху.
    private static boolean cave(Biome biome) {
        return false;
    }

    private static boolean building2(ServerWorld world3, BlockPos feet, StructureFeature<?> genus) {
        StructureStart<?> began = world3.getStructureAccessor().getStructureAt(feet, true, genus);
        return began != null && began.hasChildren();
    }

    public static boolean inMine(ServerWorld world3, BlockPos feet) {
        return Where.underGround(world3, feet) || world3.getDimension().hasSkyLight() && Where.building2(world3, feet, StructureFeature.MINESHAFT);
    }

    public static boolean underGround(ServerWorld world3, BlockPos feet) {
        if (!world3.getDimension().hasSkyLight()) {
            return false;
        }
        int lower = Where.lowerTerrain(world3, feet);
        return lower >= 8 || lower >= 5 && Where.roof(world3, feet) >= 3;
    }

    public static int lowerTerrain(ServerWorld world3, BlockPos feet) {
        return Where.terrain(world3, feet.getX(), feet.getZ(), Heightmap.Type.OCEAN_FLOOR_WG) - feet.getY();
    }

    public static synchronized int terrain(ServerWorld world3, int x, int z, Heightmap.Type type) {
        long cell;
        Long2IntOpenHashMap map = TERRAIN.computeIfAbsent(world3, m -> new EnumMap<Heightmap.Type, Long2IntOpenHashMap>(Heightmap.Type.class)).computeIfAbsent(type, tr -> {
            Long2IntOpenHashMap toward = new Long2IntOpenHashMap();
            toward.defaultReturnValue(Integer.MIN_VALUE);
            return toward;
        });
        int y = map.get(cell = (long)x << 32 | (long)z & 0xFFFFFFFFL);
        if (y == Integer.MIN_VALUE) {
            y = world3.getChunkManager().getChunkGenerator().getHeight(x, z, type);
            map.put(cell, y);
        }
        return y;
    }

    public static boolean underRoof(ServerWorld world3, BlockPos feet) {
        return Where.roof(world3, feet) > 0;
    }

    private static int roof(ServerWorld world3, BlockPos feet) {
        int top = Math.min(world3.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, feet.getX(), feet.getZ()), feet.getY() + 2 + 64);
        int solid = 0;
        BlockPos.Mutable cell = new BlockPos.Mutable();
        for (int y = feet.getY() + 2; y < top; ++y) {
            BlockState block = world3.getBlockState((BlockPos)cell.set(feet.getX(), y, feet.getZ()));
            if (!block.getMaterial().blocksMovement() || block.getBlock() instanceof LeavesBlock) continue;
            ++solid;
        }
        return solid;
    }

    private static int pit(ServerWorld world3, BlockPos feet) {
        int higher = 0;
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dz = -1; dz <= 1; ++dz) {
                boolean terrain;
                if (dx == 0 && dz == 0) continue;
                int x = feet.getX() + dx * 3;
                int z = feet.getZ() + dz * 3;
                if (!world3.isChunkLoaded(new BlockPos(x, feet.getY(), z))) continue;
                boolean stands = world3.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z) >= feet.getY() + 2;
                boolean bl = terrain = Where.terrain(world3, x, z, Heightmap.Type.WORLD_SURFACE_WG) >= feet.getY() + 2;
                if (!stands || !terrain) continue;
                ++higher;
            }
        }
        return higher;
    }

    private static BlockPos water(ServerWorld world3, BlockPos feet) {
        for (BlockPos cell : BlockPos.iterateOutwards((BlockPos)feet, (int)4, (int)2, (int)4)) {
            if (!world3.isChunkLoaded(cell) || !world3.getFluidState(cell).isIn(FluidTags.WATER)) continue;
            return cell.toImmutable();
        }
        return Where.opensWater(world3, feet);
    }

    private static BlockPos opensWater(ServerWorld world3, BlockPos feet) {
        BlockPos nearest2 = null;
        double nearest = Double.MAX_VALUE;
        for (int dx = -8; dx <= 8; ++dx) {
            for (int dz = -8; dz <= 8; ++dz) {
                double far;
                BlockPos top;
                if (dx * dx + dz * dz > 64) continue;
                int x = feet.getX() + dx;
                int z = feet.getZ() + dz;
                if (!world3.isChunkLoaded(new BlockPos(x, feet.getY(), z)) || (top = new BlockPos(x, world3.getTopY(Heightmap.Type.WORLD_SURFACE, x, z) - 1, z)).getY() < feet.getY() - 20 || top.getY() > feet.getY() + 2 || !world3.getFluidState(top).isIn(FluidTags.WATER) || !((far = top.getSquaredDistance((Vec3i)feet)) < nearest)) continue;
                nearest2 = top;
                nearest = far;
            }
        }
        return nearest2;
    }

    private static int flood(ServerWorld world3, BlockPos began, int bound, Predicate<BlockPos> fit) {
        HashSet<BlockPos> was = new HashSet<BlockPos>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<BlockPos>();
        queue.add(began);
        was.add(began);
        int howMany = 0;
        while (!queue.isEmpty() && howMany < bound) {
            BlockPos cell = (BlockPos)queue.poll();
            if (!world3.isChunkLoaded(cell) || !fit.test(cell)) continue;
            ++howMany;
            for (Direction whereTo : Direction.values()) {
                BlockPos nearby = cell.offset(whereTo);
                if (!was.add(nearby)) continue;
                queue.add(nearby);
            }
        }
        return howMany;
    }

    public record Place(String word, String biome, int roof, int lower, int air, int water2, int pit) {
    }
}