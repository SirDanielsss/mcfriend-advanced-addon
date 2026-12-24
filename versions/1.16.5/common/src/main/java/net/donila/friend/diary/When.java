/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.diary;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public final class When {
    private When() {
    }

    public static String word(World world3, BlockPos where) {
        String timeTo = When.timeTo(world3.getTimeOfDay());
        String weather = When.weather(world3, where);
        return weather.isEmpty() ? timeTo : timeTo + ", " + weather;
    }

    public static String timeTo(long clock) {
        long tr = Math.floorMod(clock, 24000L);
        if (tr < 500L || tr >= 23000L) {
            return "рассвет";
        }
        if (tr < 4000L) {
            return "утро";
        }
        if (tr < 5500L) {
            return "почти день";
        }
        if (tr < 7500L) {
            return "день";
        }
        if (tr < 10500L) {
            return "вторая половина дня";
        }
        if (tr < 13000L) {
            return "вечер";
        }
        return tr < 22000L ? "ночь" : "перед рассветом";
    }

    static String weather(World world3, BlockPos where) {
        if (!world3.getLevelProperties().isRaining()) {
            return "";
        }
        Biome.Precipitation precipitation = ((Biome)world3.getBiome(where)).getPrecipitation();
        if (precipitation == Biome.Precipitation.NONE) {
            return "";
        }
        if (precipitation == Biome.Precipitation.SNOW) {
            return "снег";
        }
        return world3.getLevelProperties().isThundering() ? "гроза" : "дождь";
    }
}

