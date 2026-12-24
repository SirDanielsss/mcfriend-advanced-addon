package net.donila.friend.task;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;

public final class Faint implements Task {
    static final int RANK = 60;
    static final int AFTER_HIT = 200;
    private long wakeUpOffFromHit = -1L;
    private boolean lying;
    private int falls = -1;
    static final int FALLS_LONG = 60;
    private boolean byRun;
    private long awayIn = -1L;
    private long calmWith = -1L;
    static final double THREAT_NEAREST = 12.0;
    static final int AWAY = 14;
    static final int CALM = 60;
    static final double CLOSE = 3.0;
    private Burrow burrow;
    private boolean notHid;

    public static boolean lying(BoryaEntity who) {
        return who.tasks().current() instanceof Faint FAINT && FAINT.lying && !FAINT.byRun;
    }

    @Override
    public String name() {
        return "обморок";
    }

    @Override
    public int rank() {
        return 60;
    }

    @Override
    public String doing() {
        return "лежит без сил";
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.faintSaved()) {
            if (who.meters().value("энергия") < 3.0 && who.isAlive() && !who.isSleeping()) {
                return true;
            }

            who.faintSaved(false);
        }

        if (!(who.meters().value("энергия") > 0.0) && !who.isSleeping() && who.isAlive()) {
            return this.wakeUpOffFromHit >= 0L && who.level().getGameTime() - this.wakeUpOffFromHit < 200L
                ? false
                : who.isInWater() || who.onGround() && !who.onClimbable();
        } else {
            return false;
        }
    }

    @Override
    public void begin(BoryaEntity who) {
        boolean far2 = who.faintSaved();
        who.faintSaved(false);
        this.lying = false;
        this.byRun = false;
        this.calmWith = -1L;
        who.stop();
        if (!far2 && !who.isInWater() && Remark.say2(who, Lines.FALLS, this)) {
            this.falls = 0;
            McFriend.LOGGER.info("Боря: силы кончаются — «падаю»");
        } else {
            this.fallen(who, far2);
        }
    }

    private void fallen(BoryaEntity who, boolean far2) {
        this.falls = -1;
        this.lying = true;
        who.bubble().sleep(true);
        who.setPose(Pose.SLEEPING);
        if (far2) {
            McFriend.LOGGER.info("Боря: перезашли — лежу в обмороке дальше");
        } else {
            long now2 = who.level().getGameTime();
            who.diary().write(now2, "обморок", "упал в обморок", "", 1, this.name(), who.isInWater() ? "кончились силы в воде" : "кончились силы");
            if (who.level() instanceof ServerLevel world3) {
                world3.getServer().getPlayerList().broadcastSystemMessage(Component.translatable(who.isInWater() ? "mcfriend.faint.water" : "mcfriend.faint"), false);
            }

            McFriend.LOGGER.info("Боря: ОБМОРОК — силы кончились{}", who.isInWater() ? " в воде" : "");
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.falls >= 0) {
            Vec3 stands = who.getDeltaMovement();
            who.setDeltaMovement(0.0, stands.y, 0.0);
            if (++this.falls >= 60 || !who.bubble().my(this) || who.isInWater()) {
                this.fallen(who, false);
            }
        } else if (who.level() instanceof ServerLevel world3) {
            if (this.lying && !this.byRun && !who.burrowOpens().isEmpty() && who.meters().value("энергия") >= 3.0) {
                Burrow.opens2(who, world3, this);
            } else if (this.burrow != null && this.burrow.layDown && this.burrow.step2 != Burrow.Step.LYING) {
                this.burrow.tick(who, world3);
                if (!who.hasPose(Pose.SLEEPING)) {
                    who.setPose(Pose.SLEEPING);
                }
            } else {
                boolean inBurrow = !who.burrowOpens().isEmpty() || this.burrow != null && this.burrow.step2 == Burrow.Step.LYING;
                Mob threat = inBurrow || who.tickCount % 10 != 0 && !this.byRun ? null : threat(who);
                if (this.byRun) {
                    if (this.burrow != null) {
                        this.hid(who, world3, threat);
                    } else {
                        this.runAway(who, world3, threat);
                    }
                } else if (threat != null) {
                    this.byRun = true;
                    this.calmWith = -1L;
                    who.setPose(Pose.STANDING);
                    who.bubble().sleep(false);
                    who.diary().write(who.level().getGameTime(), "обморок", "встал от угрозы", "", 1, this.name(), threat.getType().getDescription().getString());
                    if (threat.distanceTo(who) >= 3.0 && !this.notHid) {
                        this.burrow = Burrow.found(who, world3);
                    }

                    if (this.burrow != null) {
                        McFriend.LOGGER.info("Боря: в обмороке — рядом {}, встаю и прячусь: {}", threat.getType().getDescription().getString(), this.burrow);
                    } else {
                        McFriend.LOGGER.info("Боря: в обмороке — рядом {}, встаю и бегу", threat.getType().getDescription().getString());
                        this.away(who, threat);
                    }
                } else {
                    if (!who.hasPose(Pose.SLEEPING)) {
                        who.setPose(Pose.SLEEPING);
                    }

                    Vec3 v = who.getDeltaMovement();
                    who.setDeltaMovement(0.0, v.y, 0.0);
                }
            }
        }
    }

    private void hid(BoryaEntity who, ServerLevel world3, Mob threat) {
        if (threat != null && threat.distanceTo(who) < 2.0 && !this.burrow.layDown) {
            McFriend.LOGGER.info("Боря: прятался — {} настиг, бегу", threat.getType().getDescription().getString());
            this.burrow = null;
            this.away(who, threat);
        } else if (!this.burrow.tick(who, world3)) {
            McFriend.LOGGER.info("Боря: спрятаться не вышло — {}", this.burrow);
            this.burrow = null;
            this.notHid = true;
            who.stop();
        } else {
            if (this.burrow.layDown) {
                this.byRun = false;
                who.runsAway(false);
                who.bubble().sleep(true);
                who.setPose(Pose.SLEEPING);
            }
        }
    }

    private void runAway(BoryaEntity who, ServerLevel world3, Mob threat) {
        long now2 = who.level().getGameTime();
        if (threat != null) {
            this.calmWith = -1L;
            if (now2 - this.awayIn >= 40L) {
                this.away(who, threat);
            }
        } else {
            if (this.calmWith < 0L) {
                this.calmWith = now2;
            }

            if (now2 - this.calmWith >= 60L && (who.onGround() || who.isInWater())) {
                if (!this.notHid) {
                    this.burrow = Burrow.found(who, world3);
                    if (this.burrow != null) {
                        McFriend.LOGGER.info("Боря: отбежал — прячусь: {}", this.burrow);
                        return;
                    }
                }

                this.byRun = false;
                who.runsAway(false);
                who.stop();
                who.bubble().sleep(true);
                who.setPose(Pose.SLEEPING);
                McFriend.LOGGER.info("Боря: угрозы нет — снова падаю");
            }
        }
    }

    private void away(BoryaEntity who, Mob threat) {
        Vec3 offFrom = who.position().subtract(threat.position());
        Vec3 whereTo = offFrom.horizontalDistanceSqr() < 1.0E-4 ? new Vec3(1.0, 0.0, 0.0) : offFrom.normalize();
        BlockPos goals2 = BlockPos.containing(who.getX() + whereTo.x * 14.0, who.getY(), who.getZ() + whereTo.z * 14.0);
        who.runsAway(true);
        who.sendTo(goals2);
        this.awayIn = who.level().getGameTime();
    }

    private static Mob threat(BoryaEntity who) {
        return who.level()
            .getEntitiesOfClass(Mob.class, who.getBoundingBox().inflate(12.0), Threat::threat)
            .stream()
            .min(Comparator.comparingDouble(who::distanceToSqr))
            .orElse(null);
    }

    @Override
    public boolean done(BoryaEntity who) {
        return who.meters().value("энергия") >= 3.0 && who.burrowOpens().isEmpty() || !who.isAlive();
    }

    @Override
    public void end(BoryaEntity who) {
        this.falls = -1;
        this.burrow = null;
        this.notHid = false;
        if (!who.burrowOpens().isEmpty() && who.level() instanceof ServerLevel world3) {
            for (BlockPos where : who.burrowOpens()) {
                world3.destroyBlock(where, true, who);
                who.underBack(where);
            }

            who.burrowOpens(List.of());
        }

        if (this.lying) {
            this.lying = false;
            if (this.byRun) {
                this.byRun = false;
                who.runsAway(false);
            }

            who.setPose(Pose.STANDING);
            who.bubble().sleep(false);
            long now2 = who.level().getGameTime();
            boolean SLEPT_WELL = who.meters().value("энергия") >= 3.0;
            if (!SLEPT_WELL) {
                this.wakeUpOffFromHit = now2;
                if (who.isAlive()) {
                    Remark.say2(who, Lines.HIT_DREAM, null, Set.of("в обмороке"));
                }
            }

            if (SLEPT_WELL) {
                Remark.say2(who, Lines.WAKE_UP, null);
            }

            who.diary()
                .write(
                    now2,
                    "обморок",
                    SLEPT_WELL ? "очнулся" : "очнулся от удара",
                    "",
                    1,
                    this.name(),
                    String.format(Locale.ROOT, "энергия %.1f", who.meters().value("энергия"))
                );
            McFriend.LOGGER
                .info("Боря: очнулся{} — энергия {}", SLEPT_WELL ? "" : " раньше времени", String.format(Locale.ROOT, "%.1f", who.meters().value("энергия")));
        }
    }
}
