package net.donila.friend.debug;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;
import net.donila.friend.platform.Platform;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.face.Eyes;
import net.donila.friend.face.Trick;
import net.donila.friend.move.Move;
import net.donila.friend.move.Route;
import net.donila.friend.perception.Weather;
import net.donila.friend.talk.Lines;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public final class ActionLog {
    private static final int STORAGE = 10;
    private static final int PULSE = 100;
    private static final float SHIVER = 0.3F;
    private static final double STEP2 = 0.02;
    private static final int ON_PREP_MOVE = 10;
    private static final boolean IN_DETAIL = true;
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DateTimeFormatter NAME = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
    private static final boolean OFF = System.getProperty("fabric-api.gametest") != null && System.getProperty("mcfriend.actionlog") == null;
    private static BufferedWriter writer;
    private static boolean broke;
    private static final Map<Integer, ActionLog.WasBefore> WAS = new HashMap<>();
    private static final int LONG_SEARCH = 10;
    private static BufferedWriter writerClient;
    private static boolean brokeClient;
    private static int linesClient;
    private static final Map<Integer, float[]> WAS_CLIENT = new HashMap<>();
    private static final Map<Integer, Vec3> WHERE_CLIENT = new HashMap<>();
    private static final DateTimeFormatter CLOCK_MS = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private ActionLog() {
    }

    public static boolean writer3() {
        return !OFF && !broke;
    }

    private static String fromWhere(String where) {
        return where != null && !where.isEmpty() ? "   ← " + where : "";
    }

    public static void tick(BoryaEntity who) {
        if (!OFF && !broke && !who.level().isClientSide && !who.getTags().contains("mcfriend_povtor")) {
            ActionLog.WasBefore was = WAS.computeIfAbsent(who.getId(), id -> new ActionLog.WasBefore());
            long now2 = who.level().getGameTime();
            if (was.tick0 < 0L) {
                was.tick0 = now2;
                was.where = who.position();
                was.turns = who.getYHeadRot();
                was.body = who.yBodyRot;
                was.tilt = who.getXRot();
                was.pulse = now2;
                writer2(who, was, now2, "НАЧАЛО", "Боря в " + where(who));
            }

            String task2 = who.tasks().now();
            if (!task2.equals(was.task2)) {
                was.task2 = task2;
                writer2(who, was, now2, "ДЕЛО", task2 + fromWhere(who.tasks().fromWhere()));
            }

            Object goals2 = who.eyes().who2() != null ? who.eyes().who2() : who.eyes().point();
            boolean eye3 = who.eyes().eye3();
            if (goals2 != was.goals2 || eye3 != was.eye3) {
                was.goals2 = goals2;
                was.eye3 = eye3;
                writer2(who, was, now2, "ВЗГЛЯД", gaze(who, goals2, eye3) + fromWhere(who.eyes().fromWhereGaze()));
            }

            Entity guards = who.eyes().guards();
            String whySo = guards != null ? "" : who.enemy().whySoNotGuards(who);
            if (guards != was.guards || !whySo.equals(was.whySo)) {
                was.guards = guards;
                was.whySo = whySo;
                writer2(who, was, now2, "СЛЕДИТ", guards != null ? track(who, guards) : "никого" + (whySo.isEmpty() ? "" : " — " + whySo));
            }

            boolean head = who.eyes().leadHead2();
            if (head != was.head) {
                was.head = head;
                writer2(who, was, now2, "ГОЛОВА", head ? "пошла" : "встала");
            }

            int faceSkin = Math.abs(who.eyes().face().trick());
            if (faceSkin != was.faceSkin) {
                was.faceSkin = faceSkin;
                writer2(who, was, now2, "ЛИЦО", nameFaceSkin(faceSkin) + (faceSkin == 0 ? "" : fromWhere(who.eyes().fromWhereFaceSkin())));
            }

            Lines.Phrase phrase = who.bubble().phraseNow();
            if (phrase != null && phrase != was.phrase) {
                writer2(who, was, now2, "ГОВОРИТ", "«" + phrase.text() + "»" + fromWhere(who.bubble().fromWhere()));
            }

            was.phrase = phrase;
            was.say = who.bubble().say();
            Vec3 where = who.position();
            boolean go2 = where.distanceToSqr(was.where) > 4.0E-4;
            was.where = where;
            if (go2 != was.go2) {
                was.go2 = go2;
                writer2(who, was, now2, go2 ? "ИДЁТ" : "СТОИТ", "");
            }

            boolean shield = who.shieldLifts();
            boolean hold2 = who.isBlocking();
            if (shield != was.shield) {
                was.shield = shield;
                if (shield) {
                    was.shieldWith = now2;
                    writer2(who, was, now2, "ЩИТ", "поднял" + fromWhere(who.shieldWhere()));
                } else {
                    was.shieldLowerItIn = now2;
                    writer2(who, was, now2, "ЩИТ", "опустил, был поднят " + (now2 - was.shieldWith) + " тиков" + fromWhere(who.shieldWhere()));
                }
            }

            if (hold2 != was.hold2) {
                was.hold2 = hold2;
                if (hold2) {
                    writer2(who, was, now2, "ЩИТ", "держит: поднят " + (now2 - was.shieldWith) + " тиков");
                }
            }

            boolean search2 = who.searchRoad();
            if (search2 && !was.search2) {
                was.search2 = true;
                was.searchWith = now2;
                was.longName = false;
            } else if (search2 && !was.longName && now2 - was.searchWith >= 10L) {
                was.longName = true;
                writer2(who, was, now2, "ДОРОГА", "ищет уже " + (now2 - was.searchWith) + " тиков, стоит" + to(who.goalsMove()));
            } else if (!search2 && was.search2) {
                was.search2 = false;
                if (was.longName && !who.getRoute().isEmpty()) {
                    writer2(who, was, now2, "ДОРОГА", "нашёл за " + (now2 - was.searchWith) + " тиков" + to(who.goalsMove()));
                }
            }

            Weather.Summary weather = who.weather().now2();
            if (was.weather == null || !weather.thatSame(was.weather)) {
                was.weather = weather;
                writer2(who, was, now2, "ПОГОДА", weather.word());
            }

            float turns = who.getYHeadRot();
            float body = who.yBodyRot;
            float tilt = who.getXRot();
            float dTurns = Mth.wrapDegrees(turns - was.turns);
            float dBody = Mth.wrapDegrees(body - was.body);
            float dTilt = tilt - was.tilt;
            boolean moved = Math.abs(dTurns) > 0.3F || Math.abs(dBody) > 0.3F || Math.abs(dTilt) > 0.3F;
            if (moved || go2) {
                writer2(who, was, now2, "ТИК", tick(who, turns, dTurns, body, dBody, tilt, dTilt, where, was.whereTick));
            } else if (moved && (!go2 || (now2 - was.tick0) % 10L == 0L)) {
                writer2(
                    who,
                    was,
                    now2,
                    "ПОВОРОТ",
                    String.format(Locale.ROOT, "голова %.1f (%+.1f) тело %.1f (%+.1f) наклон %.1f (%+.1f)", turns, dTurns, body, dBody, tilt, dTilt)
                );
            }

            was.whereTick = where;
            was.turns = turns;
            was.body = body;
            was.tilt = tilt;
            if (now2 - was.pulse >= 100L) {
                was.pulse = now2;
                writer2(who, was, now2, "ПУЛЬС", String.format(Locale.ROOT, "голова %.1f тело %.1f наклон %.1f · %s", turns, body, tilt, where(who)));
            }

            if ((now2 - was.tick0) % 20L == 0L) {
                reset2();
            }
        }
    }

    private static String tick(BoryaEntity who, float head, float dHead, float body, float dBody, float tilt, float dTilt, Vec3 where, Vec3 wasThere) {
        StringBuilder with = new StringBuilder(
            String.format(
                Locale.ROOT,
                "голова %.1f (%+.1f) наклон %.1f (%+.1f) тело %.1f (%+.1f) ход %.1f",
                Mth.wrapDegrees(head),
                dHead,
                tilt,
                dTilt,
                Mth.wrapDegrees(body),
                dBody,
                Mth.wrapDegrees(who.getYRot())
            )
        );
        if (wasThere != null) {
            double dx = where.x - wasThere.x;
            double dz = where.z - wasThere.z;
            double d = Math.sqrt(dx * dx + dz * dz);
            with.append(
                d > 0.005
                    ? String.format(
                        Locale.ROOT,
                        " | сдвиг %.0f° %.3f бл, вверх %+.2f",
                        Mth.wrapDegrees((float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0)),
                        d,
                        where.y - wasThere.y
                    )
                    : " | на месте"
            );
        }

        with.append(who.onGround() ? ", земля" : ", воздух");
        Vec3 goals2 = who.eyes().resultGoals();
        if (goals2 != null) {
            Vec3 eye2 = who.getEyePosition();
            double dx = goals2.x - eye2.x;
            double dy = goals2.y - eye2.y;
            double dz = goals2.z - eye2.z;
            double gor = Math.sqrt(dx * dx + dz * dz);
            float aside = Mth.wrapDegrees((float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0) - head);
            float down = (float)(-Math.toDegrees(Math.atan2(dy, gor))) - tilt;
            String past = who.eyes().resultPast();
            with.append(
                String.format(
                    Locale.ROOT,
                    " | глаза: %s%s, %.1f бл, от головы вбок %+.0f°, %s %.0f°",
                    who.eyes().resultWhose(),
                    past.isEmpty() ? "" : " (" + past + ")",
                    Math.sqrt(dx * dx + dy * dy + dz * dz),
                    aside,
                    down >= 0.0F ? "вниз" : "вверх",
                    Math.abs(down)
                )
            );
        } else {
            with.append(" | глаза: никуда");
        }

        Route route = who.getRoute();
        if (!route.isEmpty()) {
            int move2 = who.moveRoute();
            with.append(String.format(Locale.ROOT, " | маршрут %d/%d", move2, route.size()));
            if (move2 >= 0 && move2 < route.size()) {
                Move m = route.move(move2);
                with.append(' ').append(m.kind()).append(" → ").append(m.to().toShortString());
            }
        }

        if (who.inJump()) {
            with.append(" | прыжок, в воздухе ").append(who.tickAir()).append(" т");
        }

        if (who.run()) {
            with.append(" | бегом");
        }

        return with.toString();
    }

    public static void alongHim(BoryaEntity who, DamageSource fromWhere, float was, boolean shield, int shieldTick2, boolean hold2, boolean inShield, double pushed) {
        ActionLog.WasBefore b = !OFF && !broke ? WAS.get(who.getId()) : null;
        if (b != null) {
            long now2 = who.level().getGameTime();
            Entity who2 = fromWhere.getEntity();
            Entity than = fromWhere.getDirectEntity();
            String name = than != null && than != who2
                ? than.getName().getString() + (who2 != null ? " от " + who2.getName().getString() : "")
                : who2.getName().getString();
            String hit = inShield
                ? "в щит, урона нет"
                : String.format(Locale.ROOT, "урон %.1f, здоровье %.1f → %.1f", was - who.getHealth(), was, who.getHealth());
            String shield2;
            if (shield) {
                shield2 = "щит поднят " + shieldTick2 + " тиков, " + (hold2 ? "держит" : "ещё не держит");
            } else if (b.shieldLowerItIn >= 0L && now2 - b.shieldLowerItIn <= 40L) {
                shield2 = "щит опущен " + (now2 - b.shieldLowerItIn) + " тиков назад" + fromWhere(who.shieldWhere());
            } else {
                shield2 = who.getOffhandItem().is(Items.SHIELD) ? "щит в руке, опущен" : "щита в руке нет";
            }

            Vec3 point = fromWhere.getSourcePosition();
            String sides = "";
            if (point != null) {
                float thereTo = (float)Math.toDegrees(Math.atan2(point.z - who.getZ(), point.x - who.getX())) - 90.0F;
                float aside = Mth.wrapDegrees(thereTo - who.getYHeadRot());
                sides = String.format(
                    Locale.ROOT,
                    " · %s, вбок %+.0f° от головы%s",
                    Math.abs(aside) < 90.0F ? "спереди" : (Math.abs(aside) < 135.0F ? "сбоку" : "сзади"),
                    aside,
                    who2 != null ? String.format(Locale.ROOT, ", %s в %.1f бл", who2.getName().getString(), who2.distanceTo(who)) : ""
                );
            }

            writer2(who, b, now2, "ПО НЕМУ", name + " · " + hit + String.format(Locale.ROOT, ", толчок %.2f", pushed) + " · " + shield2 + sides);
        }
    }

    public static void roadNo(BoryaEntity who, BlockPos whereTo) {
        ActionLog.WasBefore b = !OFF && !broke ? WAS.get(who.getId()) : null;
        if (b != null) {
            long now2 = who.level().getGameTime();
            writer2(who, b, now2, "ДОРОГА", "нет" + to(whereTo) + (b.search2 ? ", искал " + (now2 - b.searchWith) + " тиков" : ""));
        }
    }

    public static void bounce(BoryaEntity who, Entity offFrom, BlockPos whereTo) {
        ActionLog.WasBefore b = !OFF && !broke ? WAS.get(who.getId()) : null;
        if (b != null) {
            String swollen = offFrom instanceof Creeper creeper
                ? String.format(
                    Locale.ROOT, ", раздут %.2f%s", creeper.getSwelling(1.0F), creeper.getSwellDir() <= 0 && !creeper.isIgnited() ? "" : ", шипит"
                )
                : "";
            writer2(
                who,
                b,
                who.level().getGameTime(),
                "ОТСКОК",
                String.format(Locale.ROOT, "от %s в %.1f бл%s: бегом%s", offFrom.getName().getString(), offFrom.distanceTo(who), swollen, to(whereTo))
            );
        }
    }

    public static void aside(BoryaEntity who, Entity arrow2, int pulled, String whereTo) {
        ActionLog.WasBefore b = !OFF && !broke ? WAS.get(who.getId()) : null;
        if (b != null) {
            writer2(
                who,
                b,
                who.level().getGameTime(),
                "ВБОК",
                String.format(Locale.ROOT, "от %s в %.1f бл, натягивает %d тиков: %s", arrow2.getName().getString(), arrow2.distanceTo(who), pulled, whereTo)
            );
        }
    }

    private static String to(BlockPos whereTo) {
        return whereTo == null ? "" : " до " + whereTo.getX() + " " + whereTo.getY() + " " + whereTo.getZ();
    }

    public static void beat2(BoryaEntity who, Entity whomGen, boolean landed, float was, float became, boolean inJump) {
        ActionLog.WasBefore b = !OFF && !broke ? WAS.get(who.getId()) : null;
        if (b != null) {
            String than = who.getMainHandItem().isEmpty() ? "кулаком" : who.getMainHandItem().getHoverName().getString();
            writer2(
                who,
                b,
                who.level().getGameTime(),
                "БЬЁТ",
                whomGen.getName().getString()
                    + " · "
                    + than
                    + (inJump ? " · в прыжке" : "")
                    + " · "
                    + (landed ? String.format(Locale.ROOT, "здоровье %.1f → %.1f", was, became) : "не прошёл")
            );
        }
    }

    private static String gaze(BoryaEntity who, Object goals2, boolean eye3) {
        if (goals2 == null) {
            return "никуда — прямо перед собой";
        }

        Vec3 point = goals2 instanceof Entity who2 ? who2.getEyePosition() : (Vec3)goals2;
        Vec3 eye2 = who.getEyePosition();
        double dx = point.x - eye2.x;
        double dy = point.y - eye2.y;
        double dz = point.z - eye2.z;
        double asideFar = Math.sqrt(dx * dx + dz * dz);
        float thereTo = (float)Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
        float aside = Mth.wrapDegrees(thereTo - who.getYHeadRot());
        float up = (float)Math.toDegrees(Math.atan2(dy, asideFar)) + who.getXRot();
        String what = goals2 instanceof Entity who2
            ? "на " + who2.getName().getString()
            : String.format(Locale.ROOT, "в точку %.1f %.1f %.1f", point.x, point.y, point.z);
        return String.format(
            Locale.ROOT,
            "%s — вбок %+.0f°, %s %.0f°, %.1f бл · %s",
            what,
            aside,
            up >= 0.0F ? "вверх" : "вниз",
            Math.abs(up),
            Math.sqrt(asideFar * asideFar + dy * dy),
            eye3 ? "одними глазами" : "с головой"
        );
    }

    private static String track(BoryaEntity who, Entity whomGen) {
        String gaze = gaze(who, whomGen, false);
        return gaze.substring(0, gaze.lastIndexOf(" · "));
    }

    private static String nameFaceSkin(int faceSkin) {
        return Trick.name(faceSkin);
    }

    private static String where(BoryaEntity who) {
        return String.format(Locale.ROOT, "%.1f %.1f %.1f", who.getX(), who.getY(), who.getZ());
    }

    public static void tickClient(BoryaEntity who) {
        if (!OFF && !brokeClient && who.level().isClientSide) {
            float head = who.getYHeadRot();
            float body = who.yBodyRot;
            float tilt = who.getXRot();
            float[] was = WAS_CLIENT.put(who.getId(), new float[]{head, body, tilt});
            Vec3 where = who.position();
            Vec3 wasThere = WHERE_CLIENT.put(who.getId(), where);
            if (was != null && wasThere != null) {
                float dB = Mth.wrapDegrees(head - was[0]);
                float dTr = Mth.wrapDegrees(body - was[1]);
                float dN = tilt - was[2];
                double dx = where.x - wasThere.x;
                double dz = where.z - wasThere.z;
                double d = Math.sqrt(dx * dx + dz * dz);
                if (!(Math.abs(dB) <= 0.3F) || !(Math.abs(dTr) <= 0.3F) || !(Math.abs(dN) <= 0.3F) || !(d <= 0.02)) {
                    BufferedWriter whereTo = writerClient();
                    if (whereTo != null) {
                        Eyes eye2 = who.eyes();

                        try {
                            whereTo.write(
                                String.format(
                                    Locale.ROOT,
                                    "%s т=%-7d КЛИЕНТ голова %.1f (%+.1f) наклон %.1f (%+.1f) тело %.1f (%+.1f) | %s | зрачки Л %+.2f %+.2f П %+.2f %+.2f%n",
                                    LocalTime.now().format(CLOCK_MS),
                                    who.tickCount,
                                    Mth.wrapDegrees(head),
                                    dB,
                                    tilt,
                                    dN,
                                    Mth.wrapDegrees(body),
                                    dTr,
                                    d > 0.005
                                        ? String.format(
                                            Locale.ROOT, "сдвиг %.0f° %.3f бл", Mth.wrapDegrees((float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0)), d
                                        )
                                        : "на месте",
                                    eye2.pupilH(true),
                                    eye2.pupilBy(true),
                                    eye2.pupilH(false),
                                    eye2.pupilBy(false)
                                )
                            );
                            if (++linesClient % 20 == 0) {
                                whereTo.flush();
                            }
                        } catch (IOException trouble) {
                            brokeClient = true;
                            McFriend.LOGGER.warn("Логи действий Бори (клиент) выключены: {}", trouble.toString());
                        }
                    }
                }
            }
        }
    }

    private static BufferedWriter writerClient() {
        if (writerClient == null && !brokeClient) {
            try {
                Path folder = Platform.get().gameDir().resolve("mcfriend").resolve("действия").resolve("клиент");
                Files.createDirectories(folder);

                try (Stream<Path> file = Files.list(folder)) {
                    List<Path> old = file.filter(f -> f.getFileName().toString().endsWith(".txt")).sorted().toList();

                    for (int i = 0; i + 10 - 1 < old.size(); i++) {
                        Files.deleteIfExists(old.get(i));
                    }
                }

                Path file = folder.resolve(LocalDateTime.now().format(NAME) + ".txt");
                writerClient = Files.newBufferedWriter(file, StandardCharsets.UTF_8);
                McFriend.LOGGER.info("Логи действий Бори, клиент: {}", file);
            } catch (IOException trouble) {
                brokeClient = true;
                McFriend.LOGGER.warn("Логи действий Бори (клиент) выключены: {}", trouble.toString());
            }

            return writerClient;
        } else {
            return writerClient;
        }
    }

    private static void writer2(BoryaEntity who, ActionLog.WasBefore was, long now2, String what, String IN_DETAIL) {
        BufferedWriter whereTo = writer();
        if (whereTo != null) {
            try {
                whereTo.write(
                    String.format(
                        Locale.ROOT,
                        "%s т=%-7d %s%-8s %s%n",
                        LocalTime.now().format(CLOCK),
                        now2 - was.tick0,
                        WAS.size() > 1 ? "#" + who.getId() + " " : "",
                        what,
                        IN_DETAIL
                    )
                );
            } catch (IOException trouble) {
                broke2(trouble);
            }
        }
    }

    private static void reset2() {
        if (writer != null) {
            try {
                writer.flush();
            } catch (IOException trouble) {
                broke2(trouble);
            }
        }
    }

    private static BufferedWriter writer() {
        if (writer == null && !broke) {
            try {
                Path folder = Platform.get().gameDir().resolve("mcfriend").resolve("действия");
                Files.createDirectories(folder);

                try (Stream<Path> file = Files.list(folder)) {
                    List<Path> old = file.filter(f -> f.getFileName().toString().endsWith(".txt")).sorted().toList();

                    for (int i = 0; i + 10 - 1 < old.size(); i++) {
                        Files.deleteIfExists(old.get(i));
                    }
                }

                Path file = folder.resolve(LocalDateTime.now().format(NAME) + ".txt");
                writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8);
                McFriend.LOGGER.info("Логи действий Бори: {}", file);
            } catch (IOException trouble) {
                broke2(trouble);
            }

            return writer;
        } else {
            return writer;
        }
    }

    private static void broke2(IOException trouble) {
        broke = true;
        McFriend.LOGGER.warn("Логи действий Бори выключены: {}", trouble.toString());
    }

    private static final class WasBefore {
        long tick0 = -1L;
        String task2 = "";
        Object goals2;
        boolean eye3;
        Entity guards;
        String whySo = "";
        boolean head;
        int faceSkin;
        boolean say;
        Lines.Phrase phrase;
        boolean go2;
        float turns;
        float body;
        float tilt;
        Vec3 where;
        long pulse;
        Weather.Summary weather;
        boolean shield;
        boolean hold2;
        long shieldWith = -1L;
        long shieldLowerItIn = -1L;
        boolean search2;
        long searchWith;
        boolean longName;
        Vec3 whereTick;
    }
}
