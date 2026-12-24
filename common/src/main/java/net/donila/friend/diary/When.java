package net.donila.friend.diary;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.Precipitation;

public final class When {
    private When() {
    }

    public static String word(Level world3, BlockPos where) {
        String timeTo = timeTo(world3.getDayTime());
        String weather = weather(world3, where);
        return weather.isEmpty() ? timeTo : timeTo + ", " + weather;
    }

    public static String timeTo(long clock) {
        long tr = Math.floorMod(clock, 24000L);
        if (tr < 500L || tr >= 23000L) {
            return "рассвет";
        } else if (tr < 4000L) {
            return "утро";
        } else if (tr < 5500L) {
            return "почти день";
        } else if (tr < 7500L) {
            return "день";
        } else if (tr < 10500L) {
            return "вторая половина дня";
        } else if (tr < 13000L) {
            return "вечер";
        } else {
            return tr < 22000L ? "ночь" : "перед рассветом";
        }
    }

    static String weather(Level world3, BlockPos where) {
        if (!world3.getLevelData().isRaining()) {
            return "";
        } else {
            Precipitation precipitation = ((Biome)world3.getBiome(where).value()).getPrecipitationAt(where);
            if (precipitation == Precipitation.NONE) {
                return "";
            } else if (precipitation == Precipitation.SNOW) {
                return "снег";
            } else {
                return world3.getLevelData().isThundering() ? "гроза" : "дождь";
            }
        }
    }
}
