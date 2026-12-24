package net.donila.friend.module;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.WeakHashMap;
import net.donila.friend.McFriend;

/** Reads the installed Serene Seasons API without linking it into McFriend. */
public final class SeasonAccess {
    private static final String PREFIX = "sereneseasons.";
    private static final Map<Object, Sample> samples = new WeakHashMap<>();
    private static Api api;
    private static boolean unavailable;

    private SeasonAccess() {}

    public static void reset() {
        samples.clear();
    }

    public static Calendar calendar(Object level, Object dimension, long gameTime, boolean legacy) {
        if (unavailable) return null;
        Sample sample = samples.get(level);
        if (sample != null && gameTime >= sample.time && gameTime - sample.time < 100) return sample.calendar;
        try {
            Api a = api(legacy);
            Object config = a.seasons == null ? null : a.seasons.get(null);
            Calendar calendar = null;
            if (Boolean.TRUE.equals(a.dimension.invoke(config, dimension))) {
                Object state = a.state.invoke(null, level);
                if (state != null) {
                    calendar = new Calendar((Integer)a.clock.invoke(state), name(a.season.invoke(state)),
                        name(a.subSeason.invoke(state)), name(a.tropicalSeason.invoke(state)));
                }
            }
            samples.put(level, new Sample(gameTime, calendar));
            return calendar;
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            fail(e);
            return null;
        }
    }

    public static boolean legacyBiome(Object biomeKey, boolean tropical) {
        if (unavailable || biomeKey == null) return false;
        try {
            return Boolean.TRUE.equals((tropical ? api(true).tropicalBiome : api(true).enabledBiome).invoke(null, biomeKey));
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            fail(e);
            return false;
        }
    }

    public static boolean fertile(String crop, Object state, Object level, Object pos, boolean legacy) {
        if (unavailable) return true;
        try {
            Api a = api(legacy);
            return (a.crop != null && !Boolean.TRUE.equals(a.crop.invoke(null, state)))
                || Boolean.TRUE.equals(a.fertile.invoke(null, crop, level, pos));
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            fail(e);
            return true;
        }
    }

    public static Object greenhouseTag(boolean legacy) {
        if (unavailable) return null;
        try {
            Field greenhouse = api(legacy).greenhouse;
            return greenhouse == null ? null : greenhouse.get(null);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            fail(e);
            return null;
        }
    }

    public static String precipitation(Object level, Object biome, Object biomeKey, Object pos, String vanilla, boolean legacy) {
        if (unavailable) return vanilla;
        try {
            Api a = api(legacy);
            Object config = a.seasons == null ? null : a.seasons.get(null);
            Object snow = a.snow.get(config);
            boolean seasonalSnow = legacy ? Boolean.TRUE.equals(snow.getClass().getMethod("get").invoke(snow))
                : Boolean.TRUE.equals(snow);
            if (!legacy) {
                String seasonal = name(a.precipitation.invoke(null, level, biome, pos));
                return seasonalSnow || "NONE".equals(seasonal) || "NONE".equals(vanilla) ? seasonal : vanilla;
            }
            if (!"SNOW".equals(vanilla)
                    && (biomeKey == null || !Boolean.TRUE.equals(a.rain.invoke(null, level, biomeKey)))) return "NONE";
            if (!seasonalSnow) return "SNOW".equals(vanilla) ? "SNOW" : "RAIN";
            return ((Float)a.precipitation.invoke(null, biome, pos, level)) < 0.15F ? "SNOW" : "RAIN";
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            fail(e);
            return vanilla;
        }
    }

    private static Api api(boolean legacy) throws ReflectiveOperationException {
        if (api == null) api = new Api(legacy);
        return api;
    }

    private static void fail(Throwable error) {
        if (unavailable) return;
        unavailable = true;
        samples.clear();
        McFriend.LOGGER.warn("Serene Seasons API unavailable; using ordinary Borya behavior", error);
    }

    private static String name(Object value) {
        return ((Enum<?>)value).name();
    }

    private static Method method(Class<?> type, String name, int params, boolean isStatic) throws NoSuchMethodException {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == params
                    && Modifier.isStatic(method.getModifiers()) == isStatic) return method;
        }
        throw new NoSuchMethodException(type.getName() + "." + name);
    }

    private static final class Api {
        final Method state, season, subSeason, tropicalSeason, clock, dimension, crop, fertile, enabledBiome, tropicalBiome;
        final Method precipitation, rain;
        final Field seasons, greenhouse, snow;

        private static Field greenhouseField(boolean legacy) throws ReflectiveOperationException {
            try {
                return Class.forName(PREFIX + "init.ModTags$Blocks")
                    .getField(legacy ? "greenhouse_glass" : "GREENHOUSE_GLASS");
            } catch (ClassNotFoundException | NoSuchFieldException e) {
                if (legacy) return null;
                throw e;
            }
        }

        Api(boolean legacy) throws ReflectiveOperationException {
            Class<?> helper = Class.forName(PREFIX + "api.season.SeasonHelper");
            Class<?> calendar = Class.forName(PREFIX + "api.season.ISeasonState");
            Class<?> fertility = Class.forName(PREFIX + "init.ModFertility");
            Class<?> config = Class.forName(PREFIX + "config.SeasonsConfig");
            state = method(helper, "getSeasonState", 1, true);
            season = calendar.getMethod("getSeason");
            subSeason = calendar.getMethod("getSubSeason");
            tropicalSeason = calendar.getMethod("getTropicalSeason");
            clock = calendar.getMethod("getSeasonCycleTicks");
            dimension = method(config, "isDimensionWhitelisted", 1, legacy);
            seasons = legacy ? null : Class.forName(PREFIX + "init.ModConfig").getField("seasons");
            crop = legacy ? null : method(fertility, "isCrop", 1, true);
            fertile = method(fertility, "isCropFertile", 3, true);
            greenhouse = greenhouseField(legacy);
            snow = config.getField("generateSnowAndIce");
            Class<?> weather = Class.forName(PREFIX + "season.SeasonHooks");
            precipitation = method(weather, legacy ? "getBiomeTemperatureHook" : "getPrecipitationAtSeasonal", 3, true);
            rain = legacy ? method(weather, "shouldRainInBiomeInSeason", 2, true) : null;
            Class<?> biomes = legacy ? Class.forName(PREFIX + "config.BiomeConfig") : null;
            enabledBiome = legacy ? method(biomes, "enablesSeasonalEffects", 1, true) : null;
            tropicalBiome = legacy ? method(biomes, "usesTropicalSeasons", 1, true) : null;
        }
    }

    private static final class Sample {
        final long time;
        final Calendar calendar;

        Sample(long time, Calendar calendar) {
            this.time = time;
            this.calendar = calendar;
        }
    }

    public static final class Calendar {
        public final int clock;
        public final String season;
        public final String subSeason;
        public final String tropical;

        Calendar(int clock, String season, String subSeason, String tropical) {
            this.clock = clock;
            this.season = season;
            this.subSeason = subSeason;
            this.tropical = tropical.endsWith("_DRY") ? "DRY" : "WET";
        }
    }
}
