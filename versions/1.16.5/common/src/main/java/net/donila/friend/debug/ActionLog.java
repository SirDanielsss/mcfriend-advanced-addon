/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;
import net.donila.friend.platform.Platform;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.face.Eyes;
import net.donila.friend.face.Trick;
import net.donila.friend.move.Move;
import net.donila.friend.move.Route;
import net.donila.friend.perception.Weather;
import net.donila.friend.talk.Lines;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class ActionLog {
    private static final int STORAGE = 10;
    private static final int PULSE = 100;
    private static final float SHIVER = 0.3f;
    private static final double STEP2 = 0.02;
    private static final int ON_PREP_MOVE = 10;
    private static final boolean IN_DETAIL = true;
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DateTimeFormatter NAME = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
    private static final boolean OFF = System.getProperty("fabric-api.gametest") != null && System.getProperty("mcfriend.actionlog") == null;
    private static BufferedWriter writer;
    private static boolean broke;
    private static final Map<Integer, WasBefore> WAS;
    private static final int LONG_SEARCH = 10;
    private static BufferedWriter writerClient;
    private static boolean brokeClient;
    private static int linesClient;
    private static final Map<Integer, float[]> WAS_CLIENT;
    private static final Map<Integer, Vec3d> WHERE_CLIENT;
    private static final DateTimeFormatter CLOCK_MS;

    private ActionLog() {
    }

    public static boolean writer3() {
        return !OFF && !broke;
    }

    private static String fromWhere(String where) {
        return where == null || where.isEmpty() ? "" : "   ← " + where;
    }

    public static void tick(BoryaEntity who) {
        boolean moved;
        boolean search2;
        Lines.Phrase phrase;
        int faceSkin;
        boolean head;
        Entity guards;
        String whySo;
        String task2;
        if (OFF || broke || who.getEntityWorld().isClient || who.getScoreboardTags().contains("mcfriend_povtor")) {
            return;
        }
        WasBefore was = WAS.computeIfAbsent(who.getEntityId(), id -> new WasBefore());
        long now2 = who.getEntityWorld().getTime();
        if (was.tick0 < 0L) {
            was.tick0 = now2;
            was.where = who.getPos();
            was.turns = who.getHeadYaw();
            was.body = who.bodyYaw;
            was.tilt = who.getPitch(0.0f);
            was.pulse = now2;
            ActionLog.writer2(who, was, now2, "НАЧАЛО", "Боря в " + ActionLog.where(who));
        }
        if (!(task2 = who.tasks().now()).equals(was.task2)) {
            was.task2 = task2;
            ActionLog.writer2(who, was, now2, "ДЕЛО", task2 + ActionLog.fromWhere(who.tasks().fromWhere()));
        }
        Object goals2 = who.eyes().who2() != null ? who.eyes().who2() : who.eyes().point();
        boolean eye3 = who.eyes().eye3();
        if (goals2 != was.goals2 || eye3 != was.eye3) {
            was.goals2 = goals2;
            was.eye3 = eye3;
            ActionLog.writer2(who, was, now2, "ВЗГЛЯД", ActionLog.gaze(who, goals2, eye3) + ActionLog.fromWhere(who.eyes().fromWhereGaze()));
        }
        String string = whySo = (guards = who.eyes().guards()) != null ? "" : who.enemy().whySoNotGuards(who);
        if (guards != was.guards || !whySo.equals(was.whySo)) {
            was.guards = guards;
            was.whySo = whySo;
            ActionLog.writer2(who, was, now2, "СЛЕДИТ", (String)(guards != null ? ActionLog.track(who, guards) : "никого" + (String)(whySo.isEmpty() ? "" : " — " + whySo)));
        }
        if ((head = who.eyes().leadHead2()) != was.head) {
            was.head = head;
            ActionLog.writer2(who, was, now2, "ГОЛОВА", head ? "пошла" : "встала");
        }
        if ((faceSkin = Math.abs(who.eyes().face().trick())) != was.faceSkin) {
            was.faceSkin = faceSkin;
            ActionLog.writer2(who, was, now2, "ЛИЦО", ActionLog.nameFaceSkin(faceSkin) + (faceSkin == 0 ? "" : ActionLog.fromWhere(who.eyes().fromWhereFaceSkin())));
        }
        if ((phrase = who.bubble().phraseNow()) != null && phrase != was.phrase) {
            ActionLog.writer2(who, was, now2, "ГОВОРИТ", "«" + phrase.text() + "»" + ActionLog.fromWhere(who.bubble().fromWhere()));
        }
        was.phrase = phrase;
        was.say = who.bubble().say();
        Vec3d where = who.getPos();
        boolean go2 = where.squaredDistanceTo(was.where) > 4.0E-4;
        was.where = where;
        if (go2 != was.go2) {
            was.go2 = go2;
            ActionLog.writer2(who, was, now2, go2 ? "ИДЁТ" : "СТОИТ", "");
        }
        boolean shield = who.shieldLifts();
        boolean hold2 = who.isBlocking();
        if (shield != was.shield) {
            was.shield = shield;
            if (shield) {
                was.shieldWith = now2;
                ActionLog.writer2(who, was, now2, "ЩИТ", "поднял" + ActionLog.fromWhere(who.shieldWhere()));
            } else {
                was.shieldLowerItIn = now2;
                ActionLog.writer2(who, was, now2, "ЩИТ", "опустил, был поднят " + (now2 - was.shieldWith) + " тиков" + ActionLog.fromWhere(who.shieldWhere()));
            }
        }
        if (hold2 != was.hold2) {
            was.hold2 = hold2;
            if (hold2) {
                ActionLog.writer2(who, was, now2, "ЩИТ", "держит: поднят " + (now2 - was.shieldWith) + " тиков");
            }
        }
        if ((search2 = who.searchRoad()) && !was.search2) {
            was.search2 = true;
            was.searchWith = now2;
            was.longName = false;
        } else if (search2 && !was.longName && now2 - was.searchWith >= 10L) {
            was.longName = true;
            ActionLog.writer2(who, was, now2, "ДОРОГА", "ищет уже " + (now2 - was.searchWith) + " тиков, стоит" + ActionLog.to(who.goalsMove()));
        } else if (!search2 && was.search2) {
            was.search2 = false;
            if (was.longName && !who.getRoute().isEmpty()) {
                ActionLog.writer2(who, was, now2, "ДОРОГА", "нашёл за " + (now2 - was.searchWith) + " тиков" + ActionLog.to(who.goalsMove()));
            }
        }
        Weather.Summary weather = who.weather().now2();
        if (was.weather == null || !weather.thatSame(was.weather)) {
            was.weather = weather;
            ActionLog.writer2(who, was, now2, "ПОГОДА", weather.word());
        }
        float turns = who.getHeadYaw();
        float body = who.bodyYaw;
        float tilt = who.getPitch(0.0f);
        float dTurns = MathHelper.wrapDegrees((float)(turns - was.turns));
        float dBody = MathHelper.wrapDegrees((float)(body - was.body));
        float dTilt = tilt - was.tilt;
        boolean bl = moved = Math.abs(dTurns) > 0.3f || Math.abs(dBody) > 0.3f || Math.abs(dTilt) > 0.3f;
        if (moved || go2) {
            ActionLog.writer2(who, was, now2, "ТИК", ActionLog.tick(who, turns, dTurns, body, dBody, tilt, dTilt, where, was.whereTick));
        } else if (moved && (!go2 || (now2 - was.tick0) % 10L == 0L)) {
            ActionLog.writer2(who, was, now2, "ПОВОРОТ", String.format(Locale.ROOT, "голова %.1f (%+.1f) тело %.1f (%+.1f) наклон %.1f (%+.1f)", Float.valueOf(turns), Float.valueOf(dTurns), Float.valueOf(body), Float.valueOf(dBody), Float.valueOf(tilt), Float.valueOf(dTilt)));
        }
        was.whereTick = where;
        was.turns = turns;
        was.body = body;
        was.tilt = tilt;
        if (now2 - was.pulse >= 100L) {
            was.pulse = now2;
            ActionLog.writer2(who, was, now2, "ПУЛЬС", String.format(Locale.ROOT, "голова %.1f тело %.1f наклон %.1f · %s", Float.valueOf(turns), Float.valueOf(body), Float.valueOf(tilt), ActionLog.where(who)));
        }
        if ((now2 - was.tick0) % 20L == 0L) {
            ActionLog.reset2();
        }
    }

    private static String tick(BoryaEntity who, float head, float dHead, float body, float dBody, float tilt, float dTilt, Vec3d where, Vec3d wasThere) {
        StringBuilder with = new StringBuilder(String.format(Locale.ROOT, "голова %.1f (%+.1f) наклон %.1f (%+.1f) тело %.1f (%+.1f) ход %.1f", Float.valueOf(MathHelper.wrapDegrees((float)head)), Float.valueOf(dHead), Float.valueOf(tilt), Float.valueOf(dTilt), Float.valueOf(MathHelper.wrapDegrees((float)body)), Float.valueOf(dBody), Float.valueOf(MathHelper.wrapDegrees((float)who.getYaw(0.0f)))));
        if (wasThere != null) {
            double dx = where.x - wasThere.x;
            double dz = where.z - wasThere.z;
            double d = Math.sqrt(dx * dx + dz * dz);
            with.append(d > 0.005 ? String.format(Locale.ROOT, " | сдвиг %.0f° %.3f бл, вверх %+.2f", Float.valueOf(MathHelper.wrapDegrees((float)((float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0)))), d, where.y - wasThere.y) : " | на месте");
        }
        with.append(who.isOnGround() ? ", земля" : ", воздух");
        Vec3d goals2 = who.eyes().resultGoals();
        if (goals2 != null) {
            Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
            double dx = goals2.x - eye2.x;
            double dy = goals2.y - eye2.y;
            double dz = goals2.z - eye2.z;
            double gor = Math.sqrt(dx * dx + dz * dz);
            float aside = MathHelper.wrapDegrees((float)((float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0) - head));
            float down = (float)(-Math.toDegrees(Math.atan2(dy, gor))) - tilt;
            String past = who.eyes().resultPast();
            with.append(String.format(Locale.ROOT, " | глаза: %s%s, %.1f бл, от головы вбок %+.0f°, %s %.0f°", who.eyes().resultWhose(), past.isEmpty() ? "" : " (" + past + ")", Math.sqrt(dx * dx + dy * dy + dz * dz), Float.valueOf(aside), down >= 0.0f ? "вниз" : "вверх", Float.valueOf(Math.abs(down))));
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
        String hit;
        WasBefore b;
        WasBefore was2 = b = OFF || broke ? null : WAS.get(who.getEntityId());
        if (b == null) {
            return;
        }
        long now2 = who.getEntityWorld().getTime();
        Entity who2 = fromWhere.getAttacker();
        Entity than = fromWhere.getSource();
        String name = than != null && than != who2 ? than.getName().getString() + (String)(who2 != null ? " от " + who2.getName().getString() : "") : who2.getName().getString();
        String string = hit = inShield ? "в щит, урона нет" : String.format(Locale.ROOT, "урон %.1f, здоровье %.1f → %.1f", Float.valueOf(was - who.getHealth()), Float.valueOf(was), Float.valueOf(who.getHealth()));
        Object shield2 = shield ? "щит поднят " + shieldTick2 + " тиков, " + (hold2 ? "держит" : "ещё не держит") : (b.shieldLowerItIn >= 0L && now2 - b.shieldLowerItIn <= 40L ? "щит опущен " + (now2 - b.shieldLowerItIn) + " тиков назад" + ActionLog.fromWhere(who.shieldWhere()) : (who.getOffHandStack().getItem() == Items.SHIELD ? "щит в руке, опущен" : "щита в руке нет"));
        Vec3d point = fromWhere.getPosition();
        String sides = "";
        if (point != null) {
            float thereTo = (float)Math.toDegrees(Math.atan2(point.z - who.getZ(), point.x - who.getX())) - 90.0f;
            float aside = MathHelper.wrapDegrees((float)(thereTo - who.getHeadYaw()));
            sides = String.format(Locale.ROOT, " · %s, вбок %+.0f° от головы%s", Math.abs(aside) < 90.0f ? "спереди" : (Math.abs(aside) < 135.0f ? "сбоку" : "сзади"), Float.valueOf(aside), who2 != null ? String.format(Locale.ROOT, ", %s в %.1f бл", who2.getName().getString(), Float.valueOf(who2.distanceTo((Entity)who))) : "");
        }
        ActionLog.writer2(who, b, now2, "ПО НЕМУ", name + " · " + hit + String.format(Locale.ROOT, ", толчок %.2f", pushed) + " · " + (String)shield2 + sides);
    }

    public static void roadNo(BoryaEntity who, BlockPos whereTo) {
        WasBefore b;
        WasBefore was = b = OFF || broke ? null : WAS.get(who.getEntityId());
        if (b == null) {
            return;
        }
        long now2 = who.getEntityWorld().getTime();
        ActionLog.writer2(who, b, now2, "ДОРОГА", "нет" + ActionLog.to(whereTo) + (String)(b.search2 ? ", искал " + (now2 - b.searchWith) + " тиков" : ""));
    }

    public static void bounce(BoryaEntity who, Entity offFrom, BlockPos whereTo) {
        String string;
        WasBefore b;
        WasBefore was = b = OFF || broke ? null : WAS.get(who.getEntityId());
        if (b == null) {
            return;
        }
        if (offFrom instanceof CreeperEntity) {
            CreeperEntity creeper = (CreeperEntity)offFrom;
            string = String.format(Locale.ROOT, ", раздут %.2f%s", Float.valueOf(creeper.getClientFuseTime(1.0f)), creeper.getFuseSpeed() > 0 || creeper.isIgnited() ? ", шипит" : "");
        } else {
            string = "";
        }
        String swollen = string;
        ActionLog.writer2(who, b, who.getEntityWorld().getTime(), "ОТСКОК", String.format(Locale.ROOT, "от %s в %.1f бл%s: бегом%s", offFrom.getName().getString(), Float.valueOf(offFrom.distanceTo((Entity)who)), swollen, ActionLog.to(whereTo)));
    }

    public static void aside(BoryaEntity who, Entity arrow2, int pulled, String whereTo) {
        WasBefore b;
        WasBefore was = b = OFF || broke ? null : WAS.get(who.getEntityId());
        if (b == null) {
            return;
        }
        ActionLog.writer2(who, b, who.getEntityWorld().getTime(), "ВБОК", String.format(Locale.ROOT, "от %s в %.1f бл, натягивает %d тиков: %s", arrow2.getName().getString(), Float.valueOf(arrow2.distanceTo((Entity)who)), pulled, whereTo));
    }

    private static String to(BlockPos whereTo) {
        return whereTo == null ? "" : " до " + whereTo.getX() + " " + whereTo.getY() + " " + whereTo.getZ();
    }

    public static void beat2(BoryaEntity who, Entity whomGen, boolean landed, float was, float became, boolean inJump) {
        WasBefore b;
        WasBefore was2 = b = OFF || broke ? null : WAS.get(who.getEntityId());
        if (b == null) {
            return;
        }
        String than = who.getMainHandStack().isEmpty() ? "кулаком" : who.getMainHandStack().getName().getString();
        ActionLog.writer2(who, b, who.getEntityWorld().getTime(), "БЬЁТ", whomGen.getName().getString() + " · " + than + (inJump ? " · в прыжке" : "") + " · " + (landed ? String.format(Locale.ROOT, "здоровье %.1f → %.1f", Float.valueOf(was), Float.valueOf(became)) : "не прошёл"));
    }

    private static String gaze(BoryaEntity who, Object goals2, boolean eye3) {
        String object;
        Vec3d vec3d;
        if (goals2 == null) {
            return "никуда — прямо перед собой";
        }
        if (goals2 instanceof Entity) {
            Entity who2 = (Entity)goals2;
            vec3d = new Vec3d(who2.getX(), who2.getEyeY(), who2.getZ());
        } else {
            vec3d = (Vec3d)goals2;
        }
        Vec3d point = vec3d;
        Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        double dx = point.x - eye2.x;
        double dy = point.y - eye2.y;
        double dz = point.z - eye2.z;
        double asideFar = Math.sqrt(dx * dx + dz * dz);
        float thereTo = (float)Math.toDegrees(Math.atan2(dz, dx)) - 90.0f;
        float aside = MathHelper.wrapDegrees((float)(thereTo - who.getHeadYaw()));
        float up = (float)Math.toDegrees(Math.atan2(dy, asideFar)) + who.getPitch(0.0f);
        if (goals2 instanceof Entity) {
            Entity who2 = (Entity)goals2;
            object = "на " + who2.getName().getString();
        } else {
            object = String.format(Locale.ROOT, "в точку %.1f %.1f %.1f", point.x, point.y, point.z);
        }
        String what = object;
        return String.format(Locale.ROOT, "%s — вбок %+.0f°, %s %.0f°, %.1f бл · %s", what, Float.valueOf(aside), up >= 0.0f ? "вверх" : "вниз", Float.valueOf(Math.abs(up)), Math.sqrt(asideFar * asideFar + dy * dy), eye3 ? "одними глазами" : "с головой");
    }

    private static String track(BoryaEntity who, Entity whomGen) {
        String gaze = ActionLog.gaze(who, whomGen, false);
        return gaze.substring(0, gaze.lastIndexOf(" · "));
    }

    private static String nameFaceSkin(int faceSkin) {
        return Trick.name(faceSkin);
    }

    private static String where(BoryaEntity who) {
        return String.format(Locale.ROOT, "%.1f %.1f %.1f", who.getX(), who.getY(), who.getZ());
    }

    public static void tickClient(BoryaEntity who) {
        if (OFF || brokeClient || !who.getEntityWorld().isClient) {
            return;
        }
        float head = who.getHeadYaw();
        float body = who.bodyYaw;
        float tilt = who.getPitch(0.0f);
        float[] was = WAS_CLIENT.put(who.getEntityId(), new float[]{head, body, tilt});
        Vec3d where = who.getPos();
        Vec3d wasThere = WHERE_CLIENT.put(who.getEntityId(), where);
        if (was == null || wasThere == null) {
            return;
        }
        float dB = MathHelper.wrapDegrees((float)(head - was[0]));
        float dTr = MathHelper.wrapDegrees((float)(body - was[1]));
        float dN = tilt - was[2];
        double dx = where.x - wasThere.x;
        double dz = where.z - wasThere.z;
        double d = Math.sqrt(dx * dx + dz * dz);
        if (Math.abs(dB) <= 0.3f && Math.abs(dTr) <= 0.3f && Math.abs(dN) <= 0.3f && d <= 0.02) {
            return;
        }
        BufferedWriter whereTo = ActionLog.writerClient();
        if (whereTo == null) {
            return;
        }
        Eyes eye2 = who.eyes();
        try {
            whereTo.write(String.format(Locale.ROOT, "%s т=%-7d КЛИЕНТ голова %.1f (%+.1f) наклон %.1f (%+.1f) тело %.1f (%+.1f) | %s | зрачки Л %+.2f %+.2f П %+.2f %+.2f%n", LocalTime.now().format(CLOCK_MS), who.age, Float.valueOf(MathHelper.wrapDegrees((float)head)), Float.valueOf(dB), Float.valueOf(tilt), Float.valueOf(dN), Float.valueOf(MathHelper.wrapDegrees((float)body)), Float.valueOf(dTr), d > 0.005 ? String.format(Locale.ROOT, "сдвиг %.0f° %.3f бл", Float.valueOf(MathHelper.wrapDegrees((float)((float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0)))), d) : "на месте", Float.valueOf(eye2.pupilH(true)), Float.valueOf(eye2.pupilBy(true)), Float.valueOf(eye2.pupilH(false)), Float.valueOf(eye2.pupilBy(false))));
            if (++linesClient % 20 == 0) {
                whereTo.flush();
            }
        }
        catch (IOException trouble) {
            brokeClient = true;
            McFriend.LOGGER.warn("Логи действий Бори (клиент) выключены: {}", trouble.toString());
        }
    }

    private static BufferedWriter writerClient() {
        if (writerClient != null || brokeClient) {
            return writerClient;
        }
        try {
            Path folder = Platform.get().gameDir().resolve("mcfriend").resolve("действия").resolve("клиент");
            Files.createDirectories(folder, new FileAttribute[0]);
            try (Stream<Path> file = Files.list(folder);){
                List<Path> old = file.filter(f -> f.getFileName().toString().endsWith(".txt")).sorted().toList();
                int i = 0;
                while (i + 10 - 1 < old.size()) {
                    Files.deleteIfExists(old.get(i));
                    ++i;
                }
            }
            Path file = folder.resolve(LocalDateTime.now().format(NAME) + ".txt");
            writerClient = Files.newBufferedWriter(file, StandardCharsets.UTF_8, new OpenOption[0]);
            McFriend.LOGGER.info("Логи действий Бори, клиент: {}", file);
        }
        catch (IOException trouble) {
            brokeClient = true;
            McFriend.LOGGER.warn("Логи действий Бори (клиент) выключены: {}", trouble.toString());
        }
        return writerClient;
    }

    private static void writer2(BoryaEntity who, WasBefore was, long now2, String what, String IN_DETAIL) {
        BufferedWriter whereTo = ActionLog.writer();
        if (whereTo == null) {
            return;
        }
        try {
            whereTo.write(String.format(Locale.ROOT, "%s т=%-7d %s%-8s %s%n", LocalTime.now().format(CLOCK), now2 - was.tick0, WAS.size() > 1 ? "#" + who.getEntityId() + " " : "", what, IN_DETAIL));
        }
        catch (IOException trouble) {
            ActionLog.broke2(trouble);
        }
    }

    private static void reset2() {
        if (writer == null) {
            return;
        }
        try {
            writer.flush();
        }
        catch (IOException trouble) {
            ActionLog.broke2(trouble);
        }
    }

    private static BufferedWriter writer() {
        if (writer != null || broke) {
            return writer;
        }
        try {
            Path folder = Platform.get().gameDir().resolve("mcfriend").resolve("действия");
            Files.createDirectories(folder, new FileAttribute[0]);
            try (Stream<Path> file = Files.list(folder);){
                List<Path> old = file.filter(f -> f.getFileName().toString().endsWith(".txt")).sorted().toList();
                int i = 0;
                while (i + 10 - 1 < old.size()) {
                    Files.deleteIfExists(old.get(i));
                    ++i;
                }
            }
            Path file = folder.resolve(LocalDateTime.now().format(NAME) + ".txt");
            writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8, new OpenOption[0]);
            McFriend.LOGGER.info("Логи действий Бори: {}", file);
        }
        catch (IOException trouble) {
            ActionLog.broke2(trouble);
        }
        return writer;
    }

    private static void broke2(IOException trouble) {
        broke = true;
        McFriend.LOGGER.warn("Логи действий Бори выключены: {}", trouble.toString());
    }

    static {
        WAS = new HashMap<Integer, WasBefore>();
        WAS_CLIENT = new HashMap<Integer, float[]>();
        WHERE_CLIENT = new HashMap<Integer, Vec3d>();
        CLOCK_MS = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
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
        Vec3d where;
        long pulse;
        Weather.Summary weather;
        boolean shield;
        boolean hold2;
        long shieldWith = -1L;
        long shieldLowerItIn = -1L;
        boolean search2;
        long searchWith;
        boolean longName;
        Vec3d whereTick;

        private WasBefore() {
        }
    }
}

