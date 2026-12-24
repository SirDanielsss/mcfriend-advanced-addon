package net.donila.friend.debug;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.platform.Platform;
import net.donila.friend.McFriend;
import net.donila.friend.entity.WalkerEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

public final class JumpTest {
    private static final int COUNTDOWN = 80;
    private static final double MIN_RUNUP = 5.0;
    private static final int MAX_RUNUP_TICKS = 300;
    private static final int MAX_AIR_TICKS = 60;
    private static JumpTest active;
    private final ServerPlayer player;
    private WalkerEntity walker;
    private final BlockPos startPos;
    private final Vec3 start;
    private final Vec3 axis;
    private final double runup;
    private final float yaw;
    private final List<double[]> flight = new ArrayList<>();
    private final List<String> summary = new ArrayList<>();
    private int legIndex;
    private JumpTest.Phase phase;
    private int ticks;
    private Vec3 last;
    private Vec3 launchAt;
    private boolean airborne;
    private double launchSpeed;
    private double peak;

    private static boolean isWalker(JumpTest.Leg leg) {
        return leg == JumpTest.Leg.WALKER_WALK || leg == JumpTest.Leg.WALKER_RUN;
    }

    private JumpTest(ServerPlayer player, BlockPos startPos, BlockPos linePos) {
        this.player = player;
        this.startPos = startPos;
        this.start = Vec3.atBottomCenterOf(startPos);
        Vec3 line = Vec3.atBottomCenterOf(linePos);
        Vec3 flat = new Vec3(line.x - this.start.x, 0.0, line.z - this.start.z);
        this.runup = flat.length();
        this.axis = this.runup < 1.0E-6 ? new Vec3(0.0, 0.0, 1.0) : flat.scale(1.0 / this.runup);
        this.yaw = (float)(Math.atan2(this.axis.z, this.axis.x) * (180.0 / Math.PI)) - 90.0F;
    }

    public static boolean running() {
        return active != null;
    }

    public static void start(ServerPlayer player, BlockPos from, BlockPos line) {
        JumpTest test = new JumpTest(player, from, line);
        if (test.runup < 5.0) {
            say(player, "Разбег коротковат: нужно хотя бы 5 блоков");
        } else {
            active = test;
            McFriend.LOGGER
                .info(
                    "=== ЗАМЕР ПРЫЖКА: разбег {} бл от {} до черты {} ===",
                    new Object[]{String.format("%.2f", test.runup), from.toShortString(), line.toShortString()}
                );
            McFriend.LOGGER.info("За чертой нужен ровный пол — он приземлится дальше неё");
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

    public static void tickAll() {
        if (active != null) {
            active.tick();
        }
    }

    private LivingEntity subject() {
        return (LivingEntity)(isWalker(JumpTest.Leg.values()[this.legIndex]) ? this.walker : this.player);
    }

    private WalkerEntity findWalker() {
        List<WalkerEntity> near = this.player.serverLevel().getEntitiesOfClass(WalkerEntity.class, this.player.getBoundingBox().inflate(64.0));
        return near.isEmpty() ? null : near.get(0);
    }

    private void beginLeg(int index) {
        this.legIndex = index;
        this.phase = JumpTest.Phase.COUNTDOWN;
        this.ticks = 0;
        this.flight.clear();
        this.last = null;
        this.launchAt = null;
        this.airborne = false;
        this.peak = 0.0;
        JumpTest.Leg leg = JumpTest.Leg.values()[index];
        if (isWalker(leg)) {
            if (this.walker == null) {
                this.walker = this.findWalker();
            }

            if (this.walker == null) {
                say(this.player, "Ходока рядом нет — пропускаю его отрезки");
                this.summary.add(this.name() + ": Ходок не найден");
                this.nextLeg();
                return;
            }

            this.walker
                .getAttribute(Attributes.MOVEMENT_SPEED)
                .setBaseValue(leg == JumpTest.Leg.WALKER_RUN ? 0.27738461538461534 : 0.3163);
            this.walker.setSprinting(leg == JumpTest.Leg.WALKER_RUN);
            this.walker.stop();
            this.walker.moveTo(this.start.x, this.startPos.getY(), this.start.z, this.yaw, 0.0F);
            this.walker.setYBodyRot(this.yaw);
            this.walker.setDeltaMovement(Vec3.ZERO);
            this.player
                .connection
                .teleport(this.start.x - this.axis.x * 4.0, this.startPos.getY(), this.start.z - this.axis.z * 4.0, this.yaw, 0.0F);
        } else {
            if (this.walker != null) {
                this.walker.stop();
                this.walker.setSprinting(false);
                this.walker.moveTo(this.start.x - this.axis.x * 4.0, this.startPos.getY(), this.start.z - this.axis.z * 4.0, this.yaw, 0.0F);
                this.walker.setDeltaMovement(Vec3.ZERO);
            }

            this.player.connection.teleport(this.start.x, this.startPos.getY(), this.start.z, this.yaw, 0.0F);
            this.player.setDeltaMovement(Vec3.ZERO);
        }

        say(this.player, this.name() + " — приготовься, отпусти клавиши");
    }

    private void tick() {
        this.ticks++;
        switch (this.phase) {
            case COUNTDOWN:
                this.countdown();
                break;
            case RUNUP:
                this.runup();
                break;
            case FLIGHT:
                this.fly();
        }
    }

    private void countdown() {
        if (this.ticks % 20 == 0 && this.ticks < 80) {
            say(this.player, String.valueOf((80 - this.ticks) / 20));
        }

        if (this.ticks >= 80) {
            this.phase = JumpTest.Phase.RUNUP;
            this.ticks = 0;
            this.last = this.subject().position();
            if (!isWalker(JumpTest.Leg.values()[this.legIndex])) {
                Platform.get().sendToPlayer(this.player, new HoldKeys(true, JumpTest.Leg.values()[this.legIndex] == JumpTest.Leg.SPRINT, false));
            }

            say(this.player, "РАЗБЕГ");
        }
    }

    private void runup() {
        JumpTest.Leg leg = JumpTest.Leg.values()[this.legIndex];
        Vec3 now = this.subject().position();
        if (isWalker(leg)) {
            double far = this.runup + 12.0;
            this.walker.getMoveControl().setWantedPosition(this.start.x + this.axis.x * far, this.startPos.getY(), this.start.z + this.axis.z * far, 1.0);
            this.walker.setSprinting(leg == JumpTest.Leg.WALKER_RUN);
        }

        double along = (now.x - this.start.x) * this.axis.x + (now.z - this.start.z) * this.axis.z;
        if (along >= this.runup) {
            this.launchAt = now;
            this.launchSpeed = this.speedOf(now);
            this.peak = now.y;
            if (isWalker(leg)) {
                this.walker.getJumpControl().jump();
            } else {
                Platform.get().sendToPlayer(this.player, new HoldKeys(true, leg == JumpTest.Leg.SPRINT, true));
            }

            this.phase = JumpTest.Phase.FLIGHT;
            this.ticks = 0;
            this.last = now;
        } else {
            this.last = now;
            if (this.ticks > 300) {
                say(this.player, "Разбег не дошёл до черты — обрываю");
                this.finish();
            }
        }
    }

    private void fly() {
        JumpTest.Leg leg = JumpTest.Leg.values()[this.legIndex];
        Vec3 now = this.subject().position();
        double speed = this.speedOf(now);
        if (isWalker(leg)) {
            double far = this.runup + 12.0;
            this.walker.getMoveControl().setWantedPosition(this.start.x + this.axis.x * far, this.startPos.getY(), this.start.z + this.axis.z * far, 1.0);
        } else if (this.ticks == 1) {
            Platform.get().sendToPlayer(this.player, new HoldKeys(true, leg == JumpTest.Leg.SPRINT, false));
        }

        if (!this.airborne) {
            if (this.subject().onGround()) {
                if (this.ticks > 300) {
                    say(this.player, "Прыжок не сработал — обрываю");
                    this.finish();
                }

                this.launchAt = now;
                this.launchSpeed = speed;
                this.peak = now.y;
                this.last = now;
                return;
            }

            this.airborne = true;
            this.ticks = 1;
        }

        this.peak = Math.max(this.peak, now.y);
        double gone = Math.sqrt((now.x - this.launchAt.x) * (now.x - this.launchAt.x) + (now.z - this.launchAt.z) * (now.z - this.launchAt.z));
        this.flight.add(new double[]{gone, speed, now.y - this.launchAt.y});
        this.last = now;
        boolean landed = this.subject().onGround();
        if (landed || this.ticks > 60) {
            this.report(gone, now.y - this.launchAt.y);
            this.nextLeg();
        }
    }

    private double speedOf(Vec3 now) {
        double dx = now.x - this.last.x;
        double dz = now.z - this.last.z;
        return Math.sqrt(dx * dx + dz * dz);
    }

    private void nextLeg() {
        this.release();
        if (this.legIndex + 1 >= JumpTest.Leg.values().length) {
            this.finish();
        } else {
            this.beginLeg(this.legIndex + 1);
        }
    }

    private void release() {
        Platform.get().sendToPlayer(this.player, new HoldKeys(false, false, false));
    }

    private void report(double distance, double drop) {
        McFriend.LOGGER.info("--- {} ---", this.name());
        McFriend.LOGGER.info("тик | пролетел бл | скорость бл/тик | высота над отрывом");

        for (int i = 0; i < this.flight.size(); i++) {
            double[] f = this.flight.get(i);
            McFriend.LOGGER
                .info(
                    "{} | {} | {} | {}",
                    new Object[]{String.format("%2d", i + 1), String.format("%7.3f", f[0]), String.format("%.4f", f[1]), String.format("%+.3f", f[2])}
                );
        }

        int air = this.flight.size();
        double up = this.peak - this.launchAt.y;
        McFriend.LOGGER
            .info("ИТОГ {}: скорость толчка {} бл/тик | в воздухе {} тиков", new Object[]{this.name(), String.format("%.4f", this.launchSpeed), air});
        McFriend.LOGGER
            .info(
                "улетел {} бл | поднялся на {} | сел на {} относительно отрыва",
                new Object[]{String.format("%.3f", distance), String.format("%.3f", up), String.format("%+.3f", drop)}
            );
        McFriend.LOGGER.info("скорость × тики = {} — сравни с настоящим {}", String.format("%.3f", this.launchSpeed * air), String.format("%.3f", distance));
        if (!this.flight.isEmpty()) {
            double first = this.flight.get(0)[1];
            double bonus = first - this.launchSpeed;
            McFriend.LOGGER
                .info(
                    "ПИНОК: первый тик {} против наземных {} — надбавка {} {}",
                    new Object[]{
                        String.format("%.4f", first),
                        String.format("%.4f", this.launchSpeed),
                        String.format("%+.4f", bonus),
                        bonus > 0.05 ? "← ЕСТЬ" : (bonus < -0.02 ? "← нет, наоборот просел" : "← нет")
                    }
                );
            this.summary.add(String.format("   надбавка при отрыве: %+.4f", bonus));
        }

        this.summary.add(String.format("%s: толчок %.4f бл/тик, %d тиков, улетел %.3f бл, подъём %.3f", this.name(), this.launchSpeed, air, distance, up));
    }

    private void finish() {
        McFriend.LOGGER.info("=== ЗАМЕР ПРЫЖКА ЗАКОНЧЕН ===");

        for (String line : this.summary) {
            McFriend.LOGGER.info(line);
        }

        say(this.player, "Замер прыжка закончен — числа в логе");
        this.restoreWalker();
        this.release();
        active = null;
    }

    private void restoreWalker() {
        if (this.walker != null) {
            this.walker.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.27738461538461534);
            this.walker.applyDefaultSpeed();
        }
    }

    private String name() {
        return switch (JumpTest.Leg.values()[this.legIndex]) {
            case WALK -> "ИГРОК пешком";
            case SPRINT -> "ИГРОК бегом";
            case WALKER_WALK -> "ХОДОК пешком";
            case WALKER_RUN -> "ХОДОК бегом";
        };
    }

    private static void say(ServerPlayer player, String text) {
        player.displayClientMessage(Component.literal("[прыжок] " + text), true);
    }

    private enum Leg {
        WALK,
        SPRINT,
        WALKER_WALK,
        WALKER_RUN;
    }

    private enum Phase {
        COUNTDOWN,
        RUNUP,
        FLIGHT;
    }
}
