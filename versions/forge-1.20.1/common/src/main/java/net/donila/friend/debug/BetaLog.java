package net.donila.friend.debug;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import net.donila.friend.platform.Platform;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Meter;


import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

public final class BetaLog {
    static final int EVERY = 6000;
    static final long NEW = 1200L;

    private BetaLog() {
    }

    public static void underKey() {
        Platform.get().events().serverStarted(BetaLog::entered);
        Platform.get().events().serverTickEnd(BetaLog::tick);
    }

    static String assembly() {
        try (InputStream in = BetaLog.class.getClassLoader().getResourceAsStream("assets/mcfriend/beta.txt")) {
            return in == null ? "не записана (сборка разработки)" : new String(in.readAllBytes(), StandardCharsets.UTF_8).strip();
        } catch (Exception e) {
            return "не прочиталась: " + e;
        }
    }

    private static void entered(MinecraftServer server) {
        String version = Platform.get().modVersion();
        McFriend.LOGGER.info("ВЕРСИЯ | мод {}; сборка для ребят: {}", version, assembly());
        ServerLevel top = server.overworld();
        long played = top.getGameTime();
        McFriend.LOGGER
            .info(
                "МИР | «{}», зерно {}; в нём уже играли {} мин (день {}); {}",
                new Object[]{
                    server.getWorldData().getLevelName(),
                    top.getSeed(),
                    played / 1200L,
                    top.getDayTime() / 24000L + 1L,
                    played < 1200L ? "новый мир" : "старый мир"
                }
            );
    }

    private static void tick(MinecraftServer server) {
        if (server.getTickCount() % 6000 == 0) {
            for (ServerLevel world3 : server.getAllLevels()) {
                for (BoryaEntity borya : world3.getEntities(ModEntities.BORYA, who2 -> true)) {
                    McFriend.LOGGER.info("СОСТОЯНИЕ | {}", lines(world3, borya));
                }
            }
        }
    }

    public static String lines(ServerLevel world3, BoryaEntity borya) {
        HomeMemory.Home home = borya.home().home();
        StringBuilder metrics = new StringBuilder();

        for (Meter metric : borya.meters().all()) {
            metrics.append(String.format(Locale.ROOT, " %s %.0f", metric.name(), metric.value()));
        }

        Player you = world3.getNearestPlayer(borya, 512.0);
        return String.format(
            Locale.ROOT,
            "Боря %.0f %.0f %.0f, %s, дело «%s»; дом в памяти: %s; показатели:%s; молчит %d с; ты %s",
            borya.getX(),
            borya.getY(),
            borya.getZ(),
            world3.dimension().location(),
            borya.tasks().now(),
            home == null
                ? "нет"
                : String.format(Locale.ROOT, "%s, %.0f %%, середина %.0f %.0f", home.tier().word2, 100.0 * home.chance(), home.x(), home.z()),
            metrics,
            borya.bubble().silent() / 20L,
            you == null ? "далеко" : String.format(Locale.ROOT, "в %.0f бл", borya.distanceTo(you))
        );
    }
}
