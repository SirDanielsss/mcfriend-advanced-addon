package net.donila.friend.debug;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.platform.Platform;
import net.donila.friend.McFriend;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.move.Terrain;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class SpeedTest {
    private static final int COUNTDOWN = 80;
    private static final int STILL_TICKS = 5;
    private static final double STILL_SPEED = 0.004;
    private static final double ARRIVE_SLACK = 0.6;
    private static final int STOPPED_ON_TRACK = 10;
    private static final int MAX_RUN = 400;
    private static final int MAX_SETTLE = 100;
    private static final int SPRINT_AT = 25;
    private static final double[] WALKER_SPEEDS = new double[]{0.2, 0.3163, 0.3606, 0.75};
    private static SpeedTest active;
    private final ServerPlayer player;
    private final BlockPos startPos;
    private final BlockPos finishPos;
    private final Vec3 start;
    private final Vec3 axis;
    private final double length;
    private final float yaw;
    private final List<double[]> samples = new ArrayList<>();
    private final List<String> summary = new ArrayList<>();
    private final List<double[]> curve = new ArrayList<>();
    private int legIndex;
    private SpeedTest.Phase phase;
    private int ticks;
    private int stillFor;
    private Vec3 last;
    private boolean movedYet;
    private WalkerEntity walker;

    private static double attributeOf(SpeedTest.Leg leg) {
        return switch (leg) {
            case WALKER_SLOW -> WALKER_SPEEDS[0];
            case WALKER -> 0.27738461538461534;
            case WALKER_FAST -> WALKER_SPEEDS[2];
            case WALKER_FASTER -> WALKER_SPEEDS[3];
            default -> -1.0;
        };
    }

    private static boolean isWalker(SpeedTest.Leg leg) {
        return attributeOf(leg) > 0.0;
    }

    private SpeedTest(ServerPlayer player, BlockPos startPos, BlockPos finishPos) {
        this.player = player;
        this.startPos = startPos;
        this.finishPos = finishPos;
        this.start = Vec3.atBottomCenterOf(startPos);
        Vec3 end = Vec3.atBottomCenterOf(finishPos);
        Vec3 flat = new Vec3(end.x - this.start.x, 0.0, end.z - this.start.z);
        this.length = flat.length();
        this.axis = this.length < 1.0E-6 ? new Vec3(0.0, 0.0, 1.0) : flat.scale(1.0 / this.length);
        this.yaw = (float)(Math.atan2(this.axis.z, this.axis.x) * (180.0 / Math.PI)) - 90.0F;
    }

    public static boolean running() {
        return active != null;
    }

    public static void start(ServerPlayer player, BlockPos from, BlockPos to) {
        SpeedTest test = new SpeedTest(player, from, to);
        if (test.length < 8.0) {
            say(player, "Тропа коротка: нужно хотя бы 8 блоков, лучше 30");
        } else {
            active = test;
            McFriend.LOGGER
                .info(
                    "=== ЗАМЕР СКОРОСТИ: {} -> {}, длина {} бл ===", new Object[]{from.toShortString(), to.toShortString(), String.format("%.2f", test.length)}
                );
            test.beginLeg(0);
        }
    }

    public static void stop() {
        if (active != null) {
            active.restoreWalker();
            active.release();
            active = null;
        }
    }

    private void restoreWalker() {
        if (this.walker != null) {
            this.walker.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.27738461538461534);
            this.walker.applyDefaultSpeed();
            McFriend.LOGGER.info("Ходок возвращён в боевое: база {} + признак бега", String.format("%.4f", 0.27738461538461534));
        }
    }

    public static void tickAll() {
        if (active != null) {
            active.tick();
        }
    }

    private void beginLeg(int index) {
        this.legIndex = index;
        this.phase = SpeedTest.Phase.COUNTDOWN;
        this.ticks = 0;
        this.stillFor = 0;
        this.samples.clear();
        this.last = null;
        this.movedYet = false;
        SpeedTest.Leg leg = SpeedTest.Leg.values()[index];
        if (this.walker == null) {
            this.walker = this.findWalker();
        }

        if (isWalker(leg) && this.walker == null) {
            say(this.player, "Ходока рядом нет — пропускаю его прогон");
            this.summary.add("Ходок: не найден");
            this.nextLeg();
        } else {
            BlockPos aside = this.findAside();
            if (isWalker(leg)) {
                this.walker.setSprinting(false);
                this.walker.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(attributeOf(leg));
                this.walker.stop();
                this.walker.moveTo(this.start.x, this.startPos.getY(), this.start.z, this.yaw, 0.0F);
                this.walker.setYBodyRot(this.yaw);
                this.walker.setDeltaMovement(Vec3.ZERO);
                if (aside != null) {
                    this.player.connection.teleport(aside.getX() + 0.5, aside.getY(), aside.getZ() + 0.5, this.yaw, 0.0F);
                }
            } else {
                if (this.walker != null) {
                    this.walker.stop();
                    if (aside != null) {
                        this.walker.moveTo(aside.getX() + 0.5, aside.getY(), aside.getZ() + 0.5, this.yaw, 0.0F);
                        this.walker.setDeltaMovement(Vec3.ZERO);
                    }
                }

                this.player.connection.teleport(this.start.x, this.startPos.getY(), this.start.z, this.yaw, 0.0F);
            }

            this.player.setDeltaMovement(Vec3.ZERO);
            say(this.player, name(leg) + " — приготовься, отпусти клавиши");
        }
    }

    private void tick() {
        this.ticks++;
        switch (this.phase) {
            case COUNTDOWN:
                this.countdown();
                break;
            case RUNNING:
                this.run();
                break;
            case SETTLING:
                this.settle();
        }
    }

    private void countdown() {
        if (this.ticks % 20 == 0 && this.ticks < 80) {
            say(this.player, String.valueOf((80 - this.ticks) / 20));
        }

        if (this.ticks >= 80) {
            this.phase = SpeedTest.Phase.RUNNING;
            this.ticks = 0;
            this.last = this.subject().position();
            SpeedTest.Leg leg = SpeedTest.Leg.values()[this.legIndex];
            if (isWalker(leg)) {
                this.walker.sendTo(this.finishPos);
            } else {
                Platform.get().sendToPlayer(this.player, new HoldKeys(true, leg == SpeedTest.Leg.PLAYER_SPRINT, false));
            }

            say(this.player, "ПОШЁЛ");
        }
    }

    private void run() {
        double along = this.sample();
        double speed = this.samples.get(this.samples.size() - 1)[1];
        if (SpeedTest.Leg.values()[this.legIndex] == SpeedTest.Leg.WALK_TO_SPRINT && this.samples.size() == 25) {
            Platform.get().sendToPlayer(this.player, new HoldKeys(true, true, false));
            McFriend.LOGGER.info("--- НАЖАЛИ БЕГ на тике {}, скорость была {} ---", 25, String.format("%.4f", speed));
        }

        if (speed > 0.004) {
            this.movedYet = true;
        }

        this.stillFor = this.movedYet && speed < 0.004 ? this.stillFor + 1 : 0;
        boolean arrived = along >= this.length - 0.6;
        boolean stopped = this.stillFor >= 10;
        if (arrived || stopped || this.ticks > 400) {
            this.release();
            this.phase = SpeedTest.Phase.SETTLING;
            this.ticks = 0;
            this.stillFor = 0;
        }
    }

    private void settle() {
        this.sample();
        double speed = this.samples.get(this.samples.size() - 1)[1];
        this.stillFor = speed < 0.004 ? this.stillFor + 1 : 0;
        if (this.stillFor >= 5 || this.ticks > 100) {
            this.report();
            this.nextLeg();
        }
    }

    private double sample() {
        Vec3 now = this.subject().position();
        double dx = now.x - this.last.x;
        double dz = now.z - this.last.z;
        double speed = Math.sqrt(dx * dx + dz * dz);
        double along = (now.x - this.start.x) * this.axis.x + (now.z - this.start.z) * this.axis.z;
        this.samples.add(new double[]{along, speed, this.phase == SpeedTest.Phase.RUNNING ? 1.0 : 0.0});
        this.last = now;
        return along;
    }

    private Entity subject() {
        return (Entity)(isWalker(SpeedTest.Leg.values()[this.legIndex]) ? this.walker : this.player);
    }

    private void nextLeg() {
        if (this.legIndex + 1 >= SpeedTest.Leg.values().length) {
            this.finish();
        } else {
            this.beginLeg(this.legIndex + 1);
        }
    }

    private void release() {
        Platform.get().sendToPlayer(this.player, new HoldKeys(false, false, false));
    }

    private void report() {
        SpeedTest.Leg leg = SpeedTest.Leg.values()[this.legIndex];
        McFriend.LOGGER.info("--- {} ---", name(leg));
        McFriend.LOGGER.info("тик | скорость бл/тик | пройдено бл | фаза");
        double max = 0.0;

        for (double[] s : this.samples) {
            max = Math.max(max, s[2] > 0.5 ? s[1] : 0.0);
        }

        int accelTicks = -1;
        int brakeTicks = 0;
        double brakeFrom = -1.0;
        double brakeTo = 0.0;

        for (int i = 0; i < this.samples.size(); i++) {
            double[] s = this.samples.get(i);
            boolean moving = s[2] > 0.5;
            if (moving && accelTicks < 0 && s[1] >= max * 0.95) {
                accelTicks = i + 1;
            }

            if (!moving) {
                if (brakeFrom < 0.0) {
                    brakeFrom = s[0];
                }

                brakeTo = s[0];
                brakeTicks++;
            }

            McFriend.LOGGER
                .info(
                    "{} | {} | {} | {}",
                    new Object[]{String.format("%3d", i + 1), String.format("%.4f", s[1]), String.format("%7.3f", s[0]), moving ? "ход" : "торможение"}
                );
        }

        double perBlock = max < 1.0E-6 ? 0.0 : 1.0 / max;
        McFriend.LOGGER
            .info(
                "ИТОГ {}: предел {} бл/тик = {} бл/сек = {} тиков на блок",
                new Object[]{name(leg), String.format("%.4f", max), String.format("%.3f", max * 20.0), String.format("%.2f", perBlock)}
            );
        double brakeDistance = Math.max(0.0, brakeTo - brakeFrom);
        double accelBlocks = accelTicks > 0 && accelTicks <= this.samples.size() ? this.samples.get(accelTicks - 1)[0] : -1.0;
        McFriend.LOGGER
            .info(
                "разгон: до 95% предела за {} тиков = {} бл пути | торможение: {} тиков, проехал {} бл",
                new Object[]{
                    accelTicks < 0 ? "?" : accelTicks,
                    accelBlocks < 0.0 ? "?" : String.format("%.2f", accelBlocks),
                    brakeTicks,
                    String.format("%.3f", brakeDistance)
                }
            );
        if (max > 0.1 && brakeDistance < 0.15) {
            McFriend.LOGGER.info("ВНИМАНИЕ: торможение НЕ замерено — упёрся в преграду. Нужно 3-4 блока свободного пола за финишем.");
        }

        if (isWalker(leg)) {
            this.curve.add(new double[]{attributeOf(leg), max});
        }

        this.summary
            .add(
                String.format(
                    "%s: %.4f бл/тик, %.2f тиков на блок, разгон %s тиков = %s бл, юз %.2f бл",
                    name(leg),
                    max,
                    perBlock,
                    accelTicks < 0 ? "?" : String.valueOf(accelTicks),
                    accelBlocks < 0.0 ? "?" : String.format("%.2f", accelBlocks),
                    Math.max(0.0, brakeTo - brakeFrom)
                )
            );
    }

    private void finish() {
        McFriend.LOGGER.info("=== ЗАМЕР ЗАКОНЧЕН ===");

        for (String line : this.summary) {
            McFriend.LOGGER.info(line);
        }

        McFriend.LOGGER.info("В ценах сейчас стоит {} тиков на блок", String.format("%.2f", WalkerEntity.defaultBody().walkCost()));
        this.reportCurve();
        say(this.player, "Замер закончен — числа в логе");
        this.restoreWalker();
        this.release();
        active = null;
    }

    private void reportCurve() {
        if (this.curve.size() >= 2) {
            McFriend.LOGGER.info("--- Ходок: атрибут против скорости ---");
            McFriend.LOGGER.info("атрибут | бл/тик | тиков на блок | во сколько раз к атрибуту");

            for (double[] point : this.curve) {
                McFriend.LOGGER
                    .info(
                        "{} | {} | {} | {}",
                        new Object[]{
                            String.format("%7.4f", point[0]),
                            String.format("%.4f", point[1]),
                            String.format("%6.2f", point[1] < 1.0E-6 ? 0.0 : 1.0 / point[1]),
                            String.format("%.3f", point[1] / point[0])
                        }
                    );
            }

            double first = this.curve.get(0)[1] / this.curve.get(0)[0];
            double last = this.curve.get(this.curve.size() - 1)[1] / this.curve.get(this.curve.size() - 1)[0];
            boolean straight = Math.abs(first - last) / Math.max(first, last) < 0.05;
            McFriend.LOGGER.info("связь {}", straight ? "ПРЯМАЯ — можно считать делением" : "НЕ прямая — нужное значение придётся подбирать по таблице");
            McFriend.LOGGER.info("для бега нужна скорость 0.2806 бл/тик — смотри, между какими строками она лежит");
        }
    }

    private BlockPos findAside() {
        int[][] tries = new int[][]{{-3, 0}, {3, 0}, {-2, 0}, {2, 0}, {0, -3}, {0, -5}};

        for (int[] shift : tries) {
            double x = this.start.x - this.axis.z * shift[0] + this.axis.x * shift[1];
            double z = this.start.z + this.axis.x * shift[0] + this.axis.z * shift[1];
            BlockPos spot = BlockPos.containing(x, this.startPos.getY(), z);
            if (Terrain.standable(this.player.level(), spot, 1.8)) {
                return spot;
            }
        }

        McFriend.LOGGER.info("Замер: некуда отставить второго — рядом нет свободного места");
        return null;
    }

    private WalkerEntity findWalker() {
        AABB around = new AABB(this.startPos).inflate(256.0);
        List<WalkerEntity> found = ((ServerLevel)this.player.level()).getEntitiesOfClass(WalkerEntity.class, around);
        return found.isEmpty() ? null : found.get(0);
    }

    private static String name(SpeedTest.Leg leg) {
        return switch (leg) {
            case PLAYER_WALK -> "игрок пешком";
            case PLAYER_SPRINT -> "игрок бегом";
            case WALK_TO_SPRINT -> "игрок: шёл и побежал";
            default -> String.format("Ходок при атрибуте %.4f", attributeOf(leg));
        };
    }

    private static void say(ServerPlayer player, String text) {
        player.displayClientMessage(Component.literal("[замер] " + text), true);
    }

    private enum Leg {
        PLAYER_WALK,
        PLAYER_SPRINT,
        WALK_TO_SPRINT,
        WALKER_SLOW,
        WALKER,
        WALKER_FAST,
        WALKER_FASTER;
    }

    private enum Phase {
        COUNTDOWN,
        RUNNING,
        SETTLING;
    }
}
