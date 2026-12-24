package net.donila.friend.debug;

import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

/**
 * Клавиша «отметка»: снимок состояния в лог. Полная детализация (дом/мешок/фразы/злые/ОтметкаМир)
 * из репозитория будет добавлена отдельным проходом; сейчас снимок пишет базовое состояние.
 */
public final class Mark {
    private static final AtomicInteger NUMBER = new AtomicInteger();

    private Mark() {
    }

    public static int next() {
        return NUMBER.incrementAndGet();
    }

    public static void snapshot(MinecraftServer server, int number) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            ServerWorld world3 = player.getServerWorld();
            lines(number, String.format(Locale.ROOT, "ты: %.1f %.1f %.1f, здоровье %.1f, день %d, время %d, %s",
                    player.getX(), player.getY(), player.getZ(), player.getHealth(),
                    world3.getTimeOfDay() / 24000L, world3.getTimeOfDay() % 24000L,
                    world3.isThundering() ? "гроза" : (world3.isRaining() ? "дождь" : "ясно")));
        }
        int struggle = 0;
        for (ServerWorld world3 : server.getWorlds()) {
            for (net.minecraft.entity.Entity boryaE : world3.getEntitiesByType(ModEntities.BORYA, who2 -> true)) {
                BoryaEntity borya = (BoryaEntity) boryaE;
                struggle++;
                lines(number, String.format(Locale.ROOT, "Боря: %.1f %.1f %.1f, здоровье %.1f",
                        borya.getX(), borya.getY(), borya.getZ(), borya.getHealth()));
            }
        }
        if (struggle == 0) {
            lines(number, "Боря: рядом с тобой его нет, мир вокруг него не загружен");
        }
    }

    public static void text(int number, String text) {
        String word = text.strip().replaceAll("\\s*\\R\\s*", " / ");
        lines(number, word.isEmpty() ? "окно закрыто без слов" : "написал: " + word);
    }

    private static void lines(int number, String what) {
        McFriend.LOGGER.info("ОТМЕТКА {} | {}", number, what);
    }
}