package net.donila.friend.perception;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.module.FriendModules;
import net.donila.friend.module.SeasonAccess;
import net.donila.friend.module.Weather2Module;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;

public final class Weather {
    public static volatile Biome.Precipitation imposed;
    public static final int FAR = 32;
    static final int INSPECTS = 20;
    private Weather.Summary now2 = Weather.Summary.CLEARLY;
    private Weather.Pillar around;
    private int toInspects;
    private boolean stormImposed;

    public void tick(BoryaEntity who) {
        Level world3 = who.level();
        BlockPos feet = who.blockPosition();
        if (--this.toInspects <= 0) {
            this.toInspects = 20;
            this.around = nearest2(world3, feet);
        }

        this.now2 = rate(world3, feet, head(who), this.around);
        this.stormImposed = !this.outsideRain() && Weather2Module.sheltering(who);
        if (this.stormImposed) {
            this.now2 = stormCover(world3, feet, head(who));
        }
    }

    public Weather.Summary now2() {
        return this.now2;
    }

    /** True while the summary comes from a Weather2 tornado rather than from vanilla rain. */
    public boolean stormImposed() {
        return this.stormImposed;
    }

    private static Weather.Summary stormCover(Level world3, BlockPos feet, BlockPos head) {
        BlockPos top = world3.getHeightmapPos(Types.MOTION_BLOCKING, feet);
        double toTop = top.getY() - feet.getY();
        if (toTop > 0.0 && toTop <= 32.0) {
            return new Weather.Summary(Weather.Precipitation.STORM, Weather.Where.SHELTERED, roof(world3, feet, head, top), toTop);
        }
        return new Weather.Summary(Weather.Precipitation.STORM, Weather.Where.ON_PREP_HIM_LOC, Weather.Roof.NO, 0.0);
    }

    public boolean outsideRain() {
        Weather.Precipitation what = this.now2.what();
        Weather.Where where = this.now2.where();
        return (what == Weather.Precipitation.RAIN || what == Weather.Precipitation.STORM) && (where == Weather.Where.ON_PREP_HIM_LOC || where == Weather.Where.SHELTERED);
    }

    public boolean inSheltered() {
        return this.outsideRain() && this.now2.where() == Weather.Where.SHELTERED;
    }

    public boolean inDryByRain() {
        Weather.Precipitation what = this.now2.what();
        return this.inSheltered() || (what == Weather.Precipitation.RAIN || what == Weather.Precipitation.STORM) && this.now2.where() == Weather.Where.NEARBY;
    }

    public static BlockPos head(BoryaEntity who) {
        BlockPos feet = who.blockPosition();
        return BlockPos.containing(feet.getX(), who.getBoundingBox().maxY, feet.getZ());
    }

    public static Weather.Summary rate(Level world3, BlockPos feet, BlockPos head) {
        return rate(world3, feet, head, nearest2(world3, feet));
    }

    private static Weather.Summary rate(Level world3, BlockPos feet, BlockPos head, Weather.Pillar around) {
        if (happensWeather(world3) && world3.isRaining()) {
            Biome.Precipitation onPrepFeet = falls(world3, feet);
            Biome.Precipitation onPrepHead = falls(world3, head);
            Biome.Precipitation onPrepHim = onPrepFeet != Biome.Precipitation.RAIN && onPrepHead != Biome.Precipitation.RAIN
                ? (onPrepFeet != Biome.Precipitation.NONE ? onPrepFeet : onPrepHead)
                : Biome.Precipitation.RAIN;
            if (onPrepHim != Biome.Precipitation.NONE) {
                return new Weather.Summary(precipitation(world3, onPrepHim), Weather.Where.ON_PREP_HIM_LOC, Weather.Roof.NO, 0.0);
            } else {
                BlockPos top = world3.getHeightmapPos(Types.MOTION_BLOCKING, feet);
                Biome.Precipitation there = top.getY() > feet.getY() ? precipitationAt(world3, top) : Biome.Precipitation.NONE;
                double toTop = top.getY() - feet.getY();
                if (there == Biome.Precipitation.NONE || !(toTop <= 32.0) && around == null) {
                    return there == Biome.Precipitation.NONE && around != null
                        ? new Weather.Summary(precipitation(world3, around.precipitation()), Weather.Where.NEARBY, Weather.Roof.NO, around.far())
                        : Weather.Summary.CLEARLY;
                } else {
                    return new Weather.Summary(precipitation(world3, there), Weather.Where.SHELTERED, roof(world3, feet, head, top), toTop);
                }
            }
        } else {
            return Weather.Summary.CLEARLY;
        }
    }

    private static boolean happensWeather(Level world3) {
        return world3.dimensionType().hasSkyLight() && !world3.dimensionType().hasCeiling();
    }

    public static Biome.Precipitation falls(Level world3, BlockPos where) {
        return world3.isRaining() && world3.canSeeSky(where) && world3.getHeightmapPos(Types.MOTION_BLOCKING, where).getY() <= where.getY()
            ? precipitationAt(world3, where)
            : Biome.Precipitation.NONE;
    }

    private static Biome.Precipitation precipitationAt(Level world, BlockPos pos) {
        var biome = world.getBiome(pos);
        Biome.Precipitation vanilla = biome.value().getPrecipitationAt(pos);
        if (world.isClientSide || !FriendModules.enabled("sereneseasons")
                || SeasonAccess.calendar(world, world.dimension(), world.getGameTime(), false) == null) return vanilla;
        return Biome.Precipitation.valueOf(SeasonAccess.precipitation(world, biome, null, pos, vanilla.name(), false));
    }

    private static Weather.Precipitation precipitation(Level world3, Biome.Precipitation what) {
        if (what == Biome.Precipitation.SNOW) {
            return Weather.Precipitation.SNOW;
        } else {
            return world3.isThundering() ? Weather.Precipitation.STORM : Weather.Precipitation.RAIN;
        }
    }

    private static Weather.Roof roof(Level world3, BlockPos feet, BlockPos head, BlockPos top) {
        MutableBlockPos where = new MutableBlockPos();

        for (int y = Math.max(feet.getY() + 1, head.getY()); y < top.getY(); y++) {
            BlockState block = world3.getBlockState(where.set(feet.getX(), y, feet.getZ()));
            if (block.getBlock() instanceof LeavesBlock) {
                return Weather.Roof.LEAF;
            }

            if (!block.getFluidState().isEmpty()) {
                return Weather.Roof.WATER;
            }

            if (block.blocksMotion()) {
                return Weather.Roof.ROOF;
            }
        }

        return Weather.Roof.ROOF;
    }

    static Weather.Pillar nearest2(Level world3, BlockPos feet) {
        if (happensWeather(world3) && world3.isRaining()) {
            Weather.Pillar best2 = null;
            MutableBlockPos where = new MutableBlockPos();
            Map<Long, Biome.Precipitation> pieces = new HashMap<>();

            for (int dx = -32; dx <= 32; dx++) {
                for (int dz = -32; dz <= 32; dz++) {
                    if (dx * dx + dz * dz <= 1024) {
                        int x = feet.getX() + dx;
                        int z = feet.getZ() + dz;
                        if (world3.hasChunk(x >> 4, z >> 4)) {
                            int y = world3.getHeight(Types.MOTION_BLOCKING, x, z);
                            int dy = y - feet.getY();
                            double far = Math.sqrt(dx * dx + dz * dz + dy * dy);
                            if (!(far > 32.0) && (best2 == null || !(far >= best2.far()))) {
                                where.set(x, y, z);
                                Biome.Precipitation what = pieces.computeIfAbsent(
                                    BlockPos.asLong(x >> 2, y >> 2, z >> 2),
                                    toward -> ((Biome)world3.getNoiseBiome(x >> 2, y >> 2, z >> 2).value()).getPrecipitationAt(where)
                                );
                                if (what != Biome.Precipitation.NONE) {
                                    best2 = new Weather.Pillar(where.immutable(), what, far);
                                }
                            }
                        }
                    }
                }
            }

            return best2;
        } else {
            return null;
        }
    }

    public enum Where {
        NO(""),
        ON_PREP_HIM_LOC("льёт на меня"),
        SHELTERED("в укрытии"),
        NEARBY("рядом");

        public final String word2;

        Where(String word2) {
            this.word2 = word2;
        }
    }

    public enum Roof {
        NO(""),
        ROOF("крышей"),
        LEAF("листвой"),
        WATER("водой");

        public final String word2;

        Roof(String word2) {
            this.word2 = word2;
        }
    }

    public enum Precipitation {
        CLEARLY("ясно"),
        RAIN("дождь"),
        STORM("гроза"),
        SNOW("снег");

        public final String word2;

        Precipitation(String word2) {
            this.word2 = word2;
        }
    }

    public record Summary(Weather.Precipitation what, Weather.Where where, Weather.Roof than, double far) {
        public static final Weather.Summary CLEARLY = new Weather.Summary(Weather.Precipitation.CLEARLY, Weather.Where.NO, Weather.Roof.NO, -1.0);

        public String word() {
            return switch (this.where) {
                case NO -> this.what.word2;
                case ON_PREP_HIM_LOC -> this.what.word2 + ", " + this.where.word2;
                case SHELTERED -> this.what.word2 + ", " + this.where.word2 + " " + this.than.word2;
                case NEARBY -> String.format(Locale.ROOT, "%s рядом, %.0f бл", this.what.word2, this.far);
            };
        }

        public boolean thatSame(Weather.Summary other) {
            return this.what == other.what && this.where == other.where && this.than == other.than;
        }
    }

    record Pillar(BlockPos top, Biome.Precipitation precipitation, double far) {
    }
}
