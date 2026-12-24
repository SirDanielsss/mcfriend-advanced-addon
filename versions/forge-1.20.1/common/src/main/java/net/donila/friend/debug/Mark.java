package net.donila.friend.debug;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.home.HomeEvents;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Meter;
import net.donila.friend.talk.Bubble;
import net.donila.friend.task.Threat;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;

public final class Mark {
    private static final double AROUND = 40.0;
    private static final AtomicInteger NUMBER = new AtomicInteger();

    private Mark() {
    }

    public static int next() {
        return NUMBER.incrementAndGet();
    }

    public static void snapshot(MinecraftServer server, int number) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ServerLevel world3 = player.serverLevel();
            lines(
                number,
                String.format(
                    Locale.ROOT,
                    "ты: %s, %s, здоровье %.1f, режим %s; день %d, время %d, %s",
                    place3(player),
                    world3.dimension().location(),
                    player.getHealth(),
                    player.gameMode.getGameModeForPlayer().getName(),
                    world3.getDayTime() / 24000L,
                    world3.getDayTime() % 24000L,
                    world3.isThundering() ? "гроза" : (world3.isRaining() ? "дождь" : "ясно")
                )
            );
        }

        int struggle = 0;

        for (ServerLevel world3 : server.getAllLevels()) {
            for (BoryaEntity borya : world3.getEntities(ModEntities.BORYA, who2 -> true)) {
                struggle++;
                borya(number, world3, borya);
            }
        }

        if (struggle == 0) {
            lines(number, "Боря: рядом с тобой его нет, мир вокруг него не загружен");
        }

        WorldMark.saved(server, number);
    }

    public static void text(int number, String text) {
        String word = text.strip().replaceAll("\\s*\\R\\s*", " / ");
        lines(number, word.isEmpty() ? "окно закрыто без слов" : "написал: " + word);
    }

    private static void borya(int number, ServerLevel world3, BoryaEntity borya) {
        HomeMemory.Home home = borya.home().home();
        StringBuilder metrics = new StringBuilder();

        for (Meter metric : borya.meters().all()) {
            metrics.append(String.format(Locale.ROOT, " %s %.1f", metric.name(), metric.value()));
        }

        lines(
            number,
            String.format(
                Locale.ROOT,
                "Боря: %s, %s, дело «%s», здоровье %.1f,%s",
                place3(borya),
                world3.dimension().location(),
                borya.tasks().now(),
                borya.getHealth(),
                metrics
            )
        );
        lines(
            number,
            String.format(
                Locale.ROOT,
                "Боря: дом %s, у дома %s, проводы %s, по приказу %s, дорога ходов %d, бил его %s; в мешке: %s",
                home == null ? "нет" : String.format(Locale.ROOT, "%.0f %.0f", home.x(), home.z()),
                borya.byHome(),
                borya.conduct(),
                borya.ordered(),
                borya.getRoute().moves().size(),
                name(borya.getLastHurtByMob()),
                sack(borya)
            )
        );
        lines(number, home(world3, borya));
        long silent = borya.bubble().silent() / 20L;
        StringBuilder remarks = new StringBuilder();

        for (Bubble.Sounded f : borya.bubble().sounded2()) {
            remarks.append(remarks.isEmpty() ? "" : "; ")
                .append(
                    String.format(
                        Locale.ROOT, "«%s» %d с назад%s", f.text(), (world3.getGameTime() - f.whenName()) / 20L, f.place3() == null ? "" : " (" + f.place3() + ")"
                    )
                );
        }

        lines(number, String.format(Locale.ROOT, "Боря: молчит %d с; последние фразы: %s", silent, remarks.isEmpty() ? "нет" : remarks));
        lines(number, "Боря: " + borya.grove().forMark(world3, borya));
        lines(number, BetaLog.lines(world3, borya));
        List<Mob> angry2 = world3.getEntitiesOfClass(Mob.class, borya.getBoundingBox().inflate(40.0), m -> m.isAlive() && m != borya && Threat.threat(m));

        for (Mob angry : angry2) {
            lines(
                number,
                String.format(
                    Locale.ROOT,
                    "злой: %s%s в %.1f бл от Бори, %s, идёт на: %s",
                    name(angry),
                    angry.isBaby() ? " (мелкий)" : "",
                    angry.distanceTo(borya),
                    place3(angry),
                    name(Threat.onPrepWhomGen(angry))
                )
            );
        }

        if (angry2.isEmpty()) {
            lines(number, "злых ближе 40 блоков к Боре нет");
        }
    }

    private static String home(ServerLevel world3, BoryaEntity borya) {
        ServerPlayer you = world3.getNearestPlayer(borya, 512.0) instanceof ServerPlayer player ? player : null;
        List<HomeGuess.Score> all = HomeGuess.rate(world3, you != null ? you.blockPosition() : borya.blockPosition(), 48, you);
        HomeEvents events = borya.eventHome();
        String was = events.entry() == null ? "событий дома не было" : "последнее событие дома: «" + events.entry().name() + "»";
        if (all.isEmpty()) {
            return "Боря: дом на F9 — построек рядом с тобой нет; " + was;
        }

        HomeGuess.Score o = all.get(0);
        return String.format(
            Locale.ROOT,
            "Боря: дом на F9 — %.0f %%, ступень «%s»; улики: %s; материал: %s; зон %d; %s",
            100.0 * o.chance(),
            o.tier().word2,
            o.word(),
            o.material2(),
            all.size(),
            was
        );
    }

    private static String sack(BoryaEntity borya) {
        StringBuilder what = new StringBuilder();

        for (int i = 0; i < borya.bag().getContainerSize(); i++) {
            ItemStack thing2 = borya.bag().getItem(i);
            if (!thing2.isEmpty()) {
                what.append(what.isEmpty() ? "" : ", ").append(thing2.getHoverName().getString()).append(" ").append(thing2.getCount());
            }
        }

        return what.isEmpty() ? "пусто" : what.toString();
    }

    private static String place3(Entity who2) {
        return String.format(Locale.ROOT, "%.1f %.1f %.1f", who2.getX(), who2.getY(), who2.getZ());
    }

    private static String name(LivingEntity who2) {
        return who2 == null ? "никто" : who2.getName().getString();
    }

    private static void lines(int number, String what) {
        McFriend.LOGGER.info("ОТМЕТКА {} | {}", number, what);
    }
}
