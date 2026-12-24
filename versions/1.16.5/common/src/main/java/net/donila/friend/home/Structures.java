/*
 * Decompiled with CFR 0.152, ported to 1.16.5 (StructureFeature API).
 * Логика поиска/классификации построек сохранена; ID структур — 1.16.5.
 */
package net.donila.friend.home;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.block.Blocks;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructureStart;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.gen.feature.StructureFeature;

public final class Structures {
    public static final String FOREIGN = "чужая постройка";
    public static final String CAVE = "подземелье";
    private static final int SEEDBED = 8;
    // ID структур 1.16.5 (одна village вместо вариантов 1.21; ancient_city/trail_ruins/
    // trial_chambers вырезаны — их нет в 1.16.5). Метки/группы автора сохранены.
    private static final Map<String, String[]> TABLE = Map.ofEntries(
            Map.entry("village", new String[]{"деревня", "деревня"}),
            Map.entry("pillager_outpost", new String[]{"аванпост разбойников"}),
            Map.entry("mansion", new String[]{"лесной особняк"}),
            Map.entry("jungle_pyramid", new String[]{"храм в джунглях"}),
            Map.entry("desert_pyramid", new String[]{"пирамида в пустыне"}),
            Map.entry("igloo", new String[]{"иглу"}),
            Map.entry("swamp_hut", new String[]{"хижина ведьмы"}),
            Map.entry("shipwreck", new String[]{"затонувший корабль", "корабль"}),
            Map.entry("stronghold", new String[]{"крепость"}),
            Map.entry("monument", new String[]{"подводная крепость"}),
            Map.entry("ocean_ruin", new String[]{"подводные руины"}),
            Map.entry("fortress", new String[]{"крепость Нижнего мира"}),
            Map.entry("bastion_remnant", new String[]{"бастион"}),
            Map.entry("end_city", new String[]{"город Края"}),
            Map.entry("mineshaft", new String[]{"заброшенная шахта"}),
            Map.entry("ruined_portal", new String[]{"разрушенный портал"}),
            Map.entry("buried_treasure", new String[]{"сокровище"}),
            Map.entry("nether_fossil", new String[]{"окаменелость Нижнего мира"}));

    private Structures() {
    }

    public static Set<String> name() {
        return new TreeSet<String>(TABLE.keySet());
    }

    public static boolean know(Identifier name) {
        return "minecraft".equals(name.getNamespace()) && TABLE.containsKey(name.getPath());
    }

    // 1.16.5: программная постановка структуры не портирована (вызывающих нет).
    public static StructureStart<?> setDown2(net.minecraft.server.world.ServerWorld world3, Identifier name, BlockPos where) {
        return null;
    }

    public static Set<String> mark2() {
        LinkedHashSet<String> all = new LinkedHashSet<String>();
        for (String[] m : TABLE.values()) {
            for (String one : m) {
                all.add(one);
            }
        }
        all.add(FOREIGN);
        all.add(CAVE);
        return all;
    }

    public static boolean existsParts(net.minecraft.server.world.ServerWorld world3, BlockPos where) {
        WorldChunk piece3 = world3.getChunk(where.getX() >> 4, where.getZ() >> 4);
        for (StructureFeature<?> building2 : piece3.getStructureReferences().keySet()) {
            StructureStart<?> began = world3.getStructureAccessor().getStructureAt(where, true, building2);
            if (began == null || !began.hasChildren()) continue;
            return true;
        }
        return false;
    }

    public static Building which(net.minecraft.server.world.ServerWorld world3, BlockPos where) {
        WorldChunk piece3 = world3.getChunk(where.getX() >> 4, where.getZ() >> 4);
        for (StructureFeature<?> building2 : piece3.getStructureReferences().keySet()) {
            StructureStart<?> began = world3.getStructureAccessor().getStructureAt(where, true, building2);
            if (began == null || !began.hasChildren()) continue;
            Identifier name = Registry.STRUCTURE_FEATURE.getId(building2);
            String[] m = name == null || !"minecraft".equals(name.getNamespace()) ? null : TABLE.get(name.getPath());
            String parts2 = Structures.parts2(began, where);
            if (m == null) {
                return new Building(FOREIGN, null, (name == null ? "?" : name.toString()) + " " + parts2);
            }
            return new Building(m[0], m.length > 1 ? m[1] : null, parts2);
        }
        return Structures.seedbed(world3, where) ? new Building(CAVE, null, "") : null;
    }

    public static boolean byVillage(net.minecraft.server.world.ServerWorld world3, BlockPos where, int block) {
        int cx = where.getX() >> 4;
        int cz = where.getZ() >> 4;
        int around = (block >> 4) + 1;
        double bound = (double) block * (double) block;
        for (int dx = -around; dx <= around; ++dx) {
            for (int dz = -around; dz <= around; ++dz) {
                if (!world3.isChunkLoaded(cx + dx, cz + dz)) continue;
                WorldChunk piece3 = world3.getChunk(cx + dx, cz + dz);
                for (Map.Entry<StructureFeature<?>, StructureStart<?>> recording : piece3.getStructureStarts().entrySet()) {
                    if (!village(recording.getKey())) continue;
                    StructureStart<?> began = recording.getValue();
                    if (!began.hasChildren()) continue;
                    for (StructurePiece parts2 : began.getChildren()) {
                        BlockBox r2 = parts2.getBoundingBox();
                        double x = Math.max(Math.max(r2.minX - where.getX(), 0), where.getX() - r2.maxX);
                        double z = Math.max(Math.max(r2.minZ - where.getZ(), 0), where.getZ() - r2.maxZ);
                        if (x * x + z * z < bound) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private static boolean village(StructureFeature<?> building2) {
        return building2 == StructureFeature.VILLAGE;
    }

    private static String parts2(StructureStart<?> began, BlockPos where) {
        for (StructurePiece piece3 : began.getChildren()) {
            if (!piece3.getBoundingBox().contains((Vec3i) where)) continue;
            if (piece3 instanceof PoolStructurePiece) {
                PoolStructurePiece from = (PoolStructurePiece) piece3;
                String s = from.getPoolElement().toString();
                int with = s.indexOf("Left[");
                int along = with < 0 ? -1 : s.indexOf(93, with);
                return with < 0 || along < 0 ? s : s.substring(with + 5, along).replace("minecraft:", "");
            }
            return piece3.getClass().getSimpleName();
        }
        return "";
    }

    private static boolean seedbed(net.minecraft.server.world.ServerWorld world3, BlockPos where) {
        BlockPos.Mutable p = new BlockPos.Mutable();
        for (int x = -SEEDBED; x <= SEEDBED; ++x) {
            for (int y = -SEEDBED; y <= SEEDBED; ++y) {
                for (int z = -SEEDBED; z <= SEEDBED; ++z) {
                    p.set(where.getX() + x, where.getY() + y, where.getZ() + z);
                    if (world3.getChunkManager().getWorldChunk(p.getX() >> 4, p.getZ() >> 4) == null || !world3.getBlockState((BlockPos) p).isOf(Blocks.SPAWNER)) continue;
                    return true;
                }
            }
        }
        return false;
    }

    public record Building(String mark, String group, String parts2) {
        public Set<String> mark2() {
            LinkedHashSet<String> all = new LinkedHashSet<String>();
            all.add(this.mark);
            if (this.group != null) {
                all.add(this.group);
            }
            return all;
        }
    }
}