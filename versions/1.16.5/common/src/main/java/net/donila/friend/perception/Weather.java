/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.perception;

import java.util.HashMap;
import java.util.Locale;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.module.FriendModules;
import net.donila.friend.module.SeasonAccess;
import net.minecraft.block.BlockState;
import net.minecraft.block.LeavesBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public final class Weather {
    public static volatile Biome.Precipitation imposed;
    public static final int FAR = 32;
    static final int INSPECTS = 20;
    private Summary now2 = Summary.CLEARLY;
    private Pillar around;
    private int toInspects;

    public void tick(BoryaEntity who) {
        World world3 = who.getEntityWorld();
        BlockPos feet = who.getBlockPos();
        if (--this.toInspects <= 0) {
            this.toInspects = 20;
            this.around = Weather.nearest2(world3, feet);
        }
        this.now2 = Weather.rate(world3, feet, Weather.head(who), this.around);
    }

    public Summary now2() {
        return this.now2;
    }

    public boolean outsideRain() {
        Precipitation what = this.now2.what();
        Where where = this.now2.where();
        return !(what != Precipitation.RAIN && what != Precipitation.STORM || where != Where.ON_PREP_HIM_LOC && where != Where.SHELTERED);
    }

    public boolean inSheltered() {
        return this.outsideRain() && this.now2.where() == Where.SHELTERED;
    }

    public boolean inDryByRain() {
        Precipitation what = this.now2.what();
        return this.inSheltered() || (what == Precipitation.RAIN || what == Precipitation.STORM) && this.now2.where() == Where.NEARBY;
    }

    public static BlockPos head(BoryaEntity who) {
        BlockPos feet = who.getBlockPos();
        return new BlockPos((double)feet.getX(), (double)who.getBoundingBox().maxY, (double)feet.getZ());
    }

    public static Summary rate(World world3, BlockPos feet, BlockPos head) {
        return Weather.rate(world3, feet, head, Weather.nearest2(world3, feet));
    }

    private static Summary rate(World world3, BlockPos feet, BlockPos head, Pillar around) {
        if (!Weather.happensWeather(world3) || !world3.isRaining()) {
            return Summary.CLEARLY;
        }
        Biome.Precipitation onPrepFeet = Weather.falls(world3, feet);
        Biome.Precipitation onPrepHead = Weather.falls(world3, head);
        Biome.Precipitation onPrepHim = onPrepFeet == Biome.Precipitation.RAIN || onPrepHead == Biome.Precipitation.RAIN ? Biome.Precipitation.RAIN : (onPrepFeet != Biome.Precipitation.NONE ? onPrepFeet : onPrepHead);
        if (onPrepHim != Biome.Precipitation.NONE) {
            return new Summary(Weather.precipitation(world3, onPrepHim), Where.ON_PREP_HIM_LOC, Roof.NO, 0.0);
        }
        BlockPos top = world3.getTopPosition(Heightmap.Type.MOTION_BLOCKING, feet);
        Biome.Precipitation there = top.getY() > feet.getY() ? precipitationAt(world3, top) : Biome.Precipitation.NONE;
        double toTop = top.getY() - feet.getY();
        if (there != Biome.Precipitation.NONE && (toTop <= 32.0 || around != null)) {
            return new Summary(Weather.precipitation(world3, there), Where.SHELTERED, Weather.roof(world3, feet, head, top), toTop);
        }
        if (there == Biome.Precipitation.NONE && around != null) {
            return new Summary(Weather.precipitation(world3, around.precipitation()), Where.NEARBY, Roof.NO, around.far());
        }
        return Summary.CLEARLY;
    }

    private static boolean happensWeather(World world3) {
        return world3.getDimension().hasSkyLight() && !world3.getDimension().hasCeiling();
    }

    public static Biome.Precipitation falls(World world3, BlockPos where) {
        if (!world3.isRaining() || !world3.isSkyVisible(where) || world3.getTopPosition(Heightmap.Type.MOTION_BLOCKING, where).getY() > where.getY()) {
            return Biome.Precipitation.NONE;
        }
        return precipitationAt(world3, where);
    }

    private static Biome.Precipitation precipitationAt(World world, BlockPos pos) {
        Biome biome = world.getBiome(pos);
        Biome.Precipitation vanilla = biome.getPrecipitation();
        if (world.isClient || !FriendModules.enabled("sereneseasons")
                || SeasonAccess.calendar(world, world.getRegistryKey(), world.getTime(), true) == null) return vanilla;
        Object key = world.getRegistryManager().get(Registry.BIOME_KEY).getKey(biome).orElse(null);
        return Biome.Precipitation.valueOf(SeasonAccess.precipitation(world, biome, key, pos, vanilla.name(), true));
    }

    private static Precipitation precipitation(World world3, Biome.Precipitation what) {
        if (what == Biome.Precipitation.SNOW) {
            return Precipitation.SNOW;
        }
        return world3.isThundering() ? Precipitation.STORM : Precipitation.RAIN;
    }

    private static Roof roof(World world3, BlockPos feet, BlockPos head, BlockPos top) {
        BlockPos.Mutable where = new BlockPos.Mutable();
        for (int y = Math.max(feet.getY() + 1, head.getY()); y < top.getY(); ++y) {
            BlockState block = world3.getBlockState((BlockPos)where.set(feet.getX(), y, feet.getZ()));
            if (block.getBlock() instanceof LeavesBlock) {
                return Roof.LEAF;
            }
            if (!block.getFluidState().isEmpty()) {
                return Roof.WATER;
            }
            if (!block.getMaterial().blocksMovement()) continue;
            return Roof.ROOF;
        }
        return Roof.ROOF;
    }

    static Pillar nearest2(World world3, BlockPos feet) {
        if (!Weather.happensWeather(world3) || !world3.isRaining()) {
            return null;
        }
        Pillar best2 = null;
        BlockPos.Mutable where = new BlockPos.Mutable();
        HashMap<Long, Biome.Precipitation> pieces = new HashMap<Long, Biome.Precipitation>();
        for (int dx = -32; dx <= 32; ++dx) {
            for (int dz = -32; dz <= 32; ++dz) {
                int y;
                int dy;
                double far;
                int z;
                int x;
                if (dx * dx + dz * dz > 1024 || !world3.isChunkLoaded((x = feet.getX() + dx) >> 4, (z = feet.getZ() + dz) >> 4) || (far = Math.sqrt(dx * dx + dz * dz + (dy = (y = world3.getTopY(Heightmap.Type.MOTION_BLOCKING, x, z)) - feet.getY()) * dy)) > 32.0 || best2 != null && far >= best2.far()) continue;
                where.set(x, y, z);
                Biome.Precipitation what = pieces.computeIfAbsent(BlockPos.asLong((int)(x >> 2), (int)(y >> 2), (int)(z >> 2)), toward -> ((Biome)world3.getBiomeForNoiseGen(x >> 2, y >> 2, z >> 2)).getPrecipitation());
                if (what == Biome.Precipitation.NONE) continue;
                best2 = new Pillar(where.toImmutable(), what, far);
            }
        }
        return best2;
    }

    public record Summary(Precipitation what, Where where, Roof than, double far) {
        public static final Summary CLEARLY = new Summary(Precipitation.CLEARLY, Where.NO, Roof.NO, -1.0);

        public String word() {
            return switch (this.where.ordinal()) {
                default -> throw new IllegalStateException(null, null);
                case 0 -> this.what.word2;
                case 1 -> this.what.word2 + ", " + this.where.word2;
                case 2 -> this.what.word2 + ", " + this.where.word2 + " " + this.than.word2;
                case 3 -> String.format(java.util.Locale.ROOT, "%s рядом, %.0f бл", this.what.word2, this.far);
            };
        }

        public boolean thatSame(Summary other) {
            return this.what == other.what && this.where == other.where && this.than == other.than;
        }
    }

    record Pillar(BlockPos top, Biome.Precipitation precipitation, double far) {
    }

    public static enum Precipitation {
        CLEARLY("ясно"),
        RAIN("дождь"),
        STORM("гроза"),
        SNOW("снег");

        public final String word2;

        private Precipitation(String word2) {
            this.word2 = word2;
        }
    }

    public static enum Where {
        NO(""),
        ON_PREP_HIM_LOC("льёт на меня"),
        SHELTERED("в укрытии"),
        NEARBY("рядом");

        public final String word2;

        private Where(String word2) {
            this.word2 = word2;
        }
    }

    public static enum Roof {
        NO(""),
        ROOF("крышей"),
        LEAF("листвой"),
        WATER("водой");

        public final String word2;

        private Roof(String word2) {
            this.word2 = word2;
        }
    }
}

