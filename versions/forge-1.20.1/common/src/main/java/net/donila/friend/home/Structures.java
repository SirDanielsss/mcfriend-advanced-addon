package net.donila.friend.home;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;

public final class Structures {
    public static final String FOREIGN = "чужая постройка";
    public static final String CAVE = "подземелье";
    private static final int SEEDBED = 8;
    private static final Map<String, String[]> TABLE = Map.ofEntries(
        Map.entry("village_plains", new String[]{"деревня на равнине", "деревня"}),
        Map.entry("village_desert", new String[]{"деревня в пустыне", "деревня"}),
        Map.entry("village_savanna", new String[]{"деревня в саванне", "деревня"}),
        Map.entry("village_snowy", new String[]{"деревня в снегах", "деревня"}),
        Map.entry("village_taiga", new String[]{"деревня в тайге", "деревня"}),
        Map.entry("pillager_outpost", new String[]{"аванпост разбойников"}),
        Map.entry("mansion", new String[]{"лесной особняк"}),
        Map.entry("jungle_pyramid", new String[]{"храм в джунглях"}),
        Map.entry("desert_pyramid", new String[]{"пирамида в пустыне"}),
        Map.entry("igloo", new String[]{"иглу"}),
        Map.entry("swamp_hut", new String[]{"хижина ведьмы"}),
        Map.entry("shipwreck", new String[]{"затонувший корабль", "корабль"}),
        Map.entry("shipwreck_beached", new String[]{"корабль на берегу", "корабль"}),
        Map.entry("stronghold", new String[]{"крепость"}),
        Map.entry("monument", new String[]{"подводная крепость"}),
        Map.entry("ocean_ruin_cold", new String[]{"подводные руины"}),
        Map.entry("ocean_ruin_warm", new String[]{"подводные руины"}),
        Map.entry("fortress", new String[]{"крепость Нижнего мира"}),
        Map.entry("bastion_remnant", new String[]{"бастион"}),
        Map.entry("end_city", new String[]{"город Края"}),
        Map.entry("ancient_city", new String[]{"древний город"}),
        Map.entry("trail_ruins", new String[]{"руины троп"}),
        Map.entry("trial_chambers", new String[]{"испытательные палаты"}),
        Map.entry("mineshaft", new String[]{"заброшенная шахта"}),
        Map.entry("mineshaft_mesa", new String[]{"заброшенная шахта"}),
        Map.entry("ruined_portal", new String[]{"разрушенный портал"}),
        Map.entry("ruined_portal_desert", new String[]{"разрушенный портал"}),
        Map.entry("ruined_portal_jungle", new String[]{"разрушенный портал"}),
        Map.entry("ruined_portal_swamp", new String[]{"разрушенный портал"}),
        Map.entry("ruined_portal_mountain", new String[]{"разрушенный портал"}),
        Map.entry("ruined_portal_ocean", new String[]{"разрушенный портал"}),
        Map.entry("ruined_portal_nether", new String[]{"разрушенный портал"}),
        Map.entry("nether_fossil", new String[]{"окаменелость"}),
        Map.entry("buried_treasure", new String[]{"клад"})
    );

    private Structures() {
    }

    public static Set<String> name() {
        return new TreeSet<>(TABLE.keySet());
    }

    public static boolean know(ResourceLocation name) {
        return "minecraft".equals(name.getNamespace()) && TABLE.containsKey(name.getPath());
    }

    public static StructureStart setDown2(ServerLevel world3, ResourceLocation name, BlockPos where) {
        Registry<Structure> registryRef = world3.registryAccess().registryOrThrow(Registries.STRUCTURE);
        Structure building2 = (Structure)registryRef.get(name);
        if (building2 == null) {
            return null;
        }

        ChunkGenerator generator = world3.getChunkSource().getGenerator();
        StructureStart began = building2.generate(
            world3.registryAccess(),
            generator,
            generator.getBiomeSource(),
            world3.getChunkSource().randomState(),
            world3.getStructureManager(),
            world3.getSeed(),
            new ChunkPos(where),
            0,
            world3,
            biome -> true
        );
        if (!began.isValid()) {
            return null;
        }

        BoundingBox frameBox = began.getBoundingBox();
        ChunkPos offFrom = new ChunkPos(frameBox.minX() >> 4, frameBox.minZ() >> 4);
        ChunkPos to = new ChunkPos(frameBox.maxX() >> 4, frameBox.maxZ() >> 4);
        long domestic = began.getChunkPos().toLong();
        ChunkPos.rangeClosed(offFrom, to)
            .forEach(
                piece3 -> {
                    began.placeInChunk(
                        world3,
                        world3.structureManager(),
                        generator,
                        world3.getRandom(),
                        new BoundingBox(piece3.getMinBlockX(), world3.getMinBuildHeight(), piece3.getMinBlockZ(), piece3.getMaxBlockX(), world3.getMaxBuildHeight(), piece3.getMaxBlockZ()),
                        piece3
                    );
                    world3.getChunk(piece3.x, piece3.z).addReferenceForStructure(building2, domestic);
                }
            );
        world3.getChunk(began.getChunkPos().x, began.getChunkPos().z).setStartForStructure(building2, began);
        return began;
    }

    public static Set<String> mark2() {
        Set<String> all = new LinkedHashSet<>();

        for (String[] m : TABLE.values()) {
            for (String one : m) {
                all.add(one);
            }
        }

        all.add("чужая постройка");
        all.add("подземелье");
        return all;
    }

    public static boolean existsParts(ServerLevel world3, BlockPos where) {
        for (Structure building2 : world3.structureManager().getAllStructuresAt(where).keySet()) {
            StructureStart began = world3.structureManager().getStructureWithPieceAt(where, building2);
            if (began != null && began.isValid()) {
                return true;
            }
        }

        return false;
    }

    public static Structures.Building which(ServerLevel world3, BlockPos where) {
        Registry<Structure> registryRef = world3.registryAccess().registryOrThrow(Registries.STRUCTURE);

        for (Structure building2 : world3.structureManager().getAllStructuresAt(where).keySet()) {
            StructureStart began = world3.structureManager().getStructureWithPieceAt(where, building2);
            if (began != null && began.isValid()) {
                ResourceLocation name = registryRef.getKey(building2);
                String[] m = name != null && "minecraft".equals(name.getNamespace()) ? TABLE.get(name.getPath()) : null;
                String parts2 = parts2(began, where);
                if (m == null) {
                    return new Structures.Building("чужая постройка", null, (name == null ? "?" : name.toString()) + " " + parts2);
                }

                return new Structures.Building(m[0], m.length > 1 ? m[1] : null, parts2);
            }
        }

        return seedbed(world3, where) ? new Structures.Building("подземелье", null, "") : null;
    }

    public static boolean byVillage(ServerLevel world3, BlockPos where, int block) {
        Registry<Structure> registryRef = world3.registryAccess().registryOrThrow(Registries.STRUCTURE);
        int cx = where.getX() >> 4;
        int cz = where.getZ() >> 4;
        int around = (block >> 4) + 1;
        double bound = (double)block * block;

        for (int dx = -around; dx <= around; dx++) {
            for (int dz = -around; dz <= around; dz++) {
                if (world3.hasChunk(cx + dx, cz + dz)) {
                    for (StructureStart began : world3.structureManager()
                        .startsForStructure(new ChunkPos(cx + dx, cz + dz), building2 -> village(registryRef, building2))) {
                        if (began.isValid()) {
                            for (StructurePiece piece3 : began.getPieces()) {
                                BoundingBox r2 = piece3.getBoundingBox();
                                double x = Math.max(Math.max(r2.minX() - where.getX(), 0), where.getX() - r2.maxX());
                                double z = Math.max(Math.max(r2.minZ() - where.getZ(), 0), where.getZ() - r2.maxZ());
                                if (x * x + z * z < bound) {
                                    return true;
                                }
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    private static boolean village(Registry<Structure> registryRef, Structure building2) {
        ResourceLocation name = registryRef.getKey(building2);
        String[] m = name != null && "minecraft".equals(name.getNamespace()) ? TABLE.get(name.getPath()) : null;
        if (m == null) {
            return false;
        }

        for (String one : m) {
            if ("деревня".equals(one)) {
                return true;
            }
        }

        return false;
    }

    private static String parts2(StructureStart began, BlockPos where) {
        for (StructurePiece piece3 : began.getPieces()) {
            if (piece3.getBoundingBox().isInside(where)) {
                if (piece3 instanceof PoolElementStructurePiece from) {
                    String s = from.getElement().toString();
                    int with = s.indexOf("Left[");
                    int along = with < 0 ? -1 : s.indexOf(93, with);
                    return with >= 0 && along >= 0 ? s.substring(with + 5, along).replace("minecraft:", "") : s;
                }

                return piece3.getClass().getSimpleName();
            }
        }

        return "";
    }

    private static boolean seedbed(ServerLevel world3, BlockPos where) {
        MutableBlockPos p = new MutableBlockPos();

        for (int x = -8; x <= 8; x++) {
            for (int y = -8; y <= 8; y++) {
                for (int z = -8; z <= 8; z++) {
                    p.set(where.getX() + x, where.getY() + y, where.getZ() + z);
                    if (world3.getChunkSource().getChunkNow(p.getX() >> 4, p.getZ() >> 4) != null && world3.getBlockState(p).is(Blocks.SPAWNER)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public record Building(String mark, String group, String parts2) {
        public Set<String> mark2() {
            Set<String> all = new LinkedHashSet<>();
            all.add(this.mark);
            if (this.group != null) {
                all.add(this.group);
            }

            return all;
        }
    }
}
