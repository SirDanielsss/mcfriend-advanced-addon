/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.minecraft.util.Util;
import net.minecraft.network.MessageType;
import net.minecraft.text.TranslatableText;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Burrow;
import net.donila.friend.task.Task;
import net.donila.friend.task.Threat;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class Faint
implements Task {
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

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static boolean lying(BoryaEntity who) {
        Task task = who.tasks().current();
        if (!(task instanceof Faint)) return false;
        Faint FAINT = (Faint)task;
        if (!FAINT.lying) return false;
        if (FAINT.byRun) return false;
        return true;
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
        if (who.meters().value("энергия") > 0.0 || who.isSleeping() || !who.isAlive()) {
            return false;
        }
        if (this.wakeUpOffFromHit >= 0L && who.getEntityWorld().getTime() - this.wakeUpOffFromHit < 200L) {
            return false;
        }
        return who.isTouchingWater() || who.isOnGround() && !who.isClimbing();
    }

    @Override
    public void begin(BoryaEntity who) {
        boolean far2 = who.faintSaved();
        who.faintSaved(false);
        this.lying = false;
        this.byRun = false;
        this.calmWith = -1L;
        who.stop();
        if (!far2 && !who.isTouchingWater() && Remark.say2(who, Lines.FALLS, this)) {
            this.falls = 0;
            McFriend.LOGGER.info("Боря: силы кончаются — «падаю»");
            return;
        }
        this.fallen(who, far2);
    }

    private void fallen(BoryaEntity who, boolean far2) {
        this.falls = -1;
        this.lying = true;
        who.bubble().sleep(true);
        who.setPose(EntityPose.SLEEPING);
        if (far2) {
            McFriend.LOGGER.info("Боря: перезашли — лежу в обмороке дальше");
            return;
        }
        long now2 = who.getEntityWorld().getTime();
        who.diary().write(now2, "обморок", "упал в обморок", "", 1, this.name(), who.isTouchingWater() ? "кончились силы в воде" : "кончились силы");
        World world = who.getEntityWorld();
        if (world instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            world3.getServer().getPlayerManager().broadcastChatMessage((Text)new TranslatableText((String)(who.isTouchingWater() ? "mcfriend.faint.water" : "mcfriend.faint")), MessageType.CHAT, Util.NIL_UUID);
        }
        McFriend.LOGGER.info("Боря: ОБМОРОК — силы кончились{}", (who.isTouchingWater() ? " в воде" : ""));
    }

    @Override
    public void tick(BoryaEntity who) {
        MobEntity threat;
        if (this.falls >= 0) {
            Vec3d stands = who.getVelocity();
            who.setVelocity(0.0, stands.y, 0.0);
            if (++this.falls < 60 && who.bubble().my(this) && !who.isTouchingWater()) {
                return;
            }
            this.fallen(who, false);
            return;
        }
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        if (this.lying && !this.byRun && !who.burrowOpens().isEmpty() && who.meters().value("энергия") >= 3.0) {
            Burrow.opens2(who, world3, this);
            return;
        }
        if (this.burrow != null && this.burrow.layDown && this.burrow.step2 != Burrow.Step.LYING) {
            this.burrow.tick(who, world3);
            if (who.getPose() != EntityPose.SLEEPING) {
                who.setPose(EntityPose.SLEEPING);
            }
            return;
        }
        boolean inBurrow = !who.burrowOpens().isEmpty() || this.burrow != null && this.burrow.step2 == Burrow.Step.LYING;
        MobEntity mobEntity = threat = !inBurrow && (who.age % 10 == 0 || this.byRun) ? Faint.threat(who) : null;
        if (this.byRun) {
            if (this.burrow != null) {
                this.hid(who, world3, threat);
            } else {
                this.runAway(who, world3, threat);
            }
            return;
        }
        if (threat != null) {
            this.byRun = true;
            this.calmWith = -1L;
            who.setPose(EntityPose.STANDING);
            who.bubble().sleep(false);
            who.diary().write(who.getEntityWorld().getTime(), "обморок", "встал от угрозы", "", 1, this.name(), threat.getType().getName().getString());
            if ((double)threat.distanceTo((Entity)who) >= 3.0 && !this.notHid) {
                this.burrow = Burrow.found(who, world3);
            }
            if (this.burrow != null) {
                McFriend.LOGGER.info("Боря: в обмороке — рядом {}, встаю и прячусь: {}", threat.getType().getName().getString(), this.burrow);
                return;
            }
            McFriend.LOGGER.info("Боря: в обмороке — рядом {}, встаю и бегу", threat.getType().getName().getString());
            this.away(who, threat);
            return;
        }
        if (who.getPose() != EntityPose.SLEEPING) {
            who.setPose(EntityPose.SLEEPING);
        }
        Vec3d v = who.getVelocity();
        who.setVelocity(0.0, v.y, 0.0);
    }

    private void hid(BoryaEntity who, ServerWorld world3, MobEntity threat) {
        if (threat != null && (double)threat.distanceTo((Entity)who) < 2.0 && !this.burrow.layDown) {
            McFriend.LOGGER.info("Боря: прятался — {} настиг, бегу", threat.getType().getName().getString());
            this.burrow = null;
            this.away(who, threat);
            return;
        }
        if (!this.burrow.tick(who, world3)) {
            McFriend.LOGGER.info("Боря: спрятаться не вышло — {}", this.burrow);
            this.burrow = null;
            this.notHid = true;
            who.stop();
            return;
        }
        if (this.burrow.layDown) {
            this.byRun = false;
            who.runsAway(false);
            who.bubble().sleep(true);
            who.setPose(EntityPose.SLEEPING);
        }
    }

    private void runAway(BoryaEntity who, ServerWorld world3, MobEntity threat) {
        long now2 = who.getEntityWorld().getTime();
        if (threat != null) {
            this.calmWith = -1L;
            if (now2 - this.awayIn >= 40L) {
                this.away(who, threat);
            }
            return;
        }
        if (this.calmWith < 0L) {
            this.calmWith = now2;
        }
        if (now2 - this.calmWith < 60L || !who.isOnGround() && !who.isTouchingWater()) {
            return;
        }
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
        who.setPose(EntityPose.SLEEPING);
        McFriend.LOGGER.info("Боря: угрозы нет — снова падаю");
    }

    private void away(BoryaEntity who, MobEntity threat) {
        Vec3d offFrom = who.getPos().subtract(threat.getPos());
        Vec3d whereTo = offFrom.multiply(1.0, 0.0, 1.0).lengthSquared() < 1.0E-4 ? new Vec3d(1.0, 0.0, 0.0) : offFrom.normalize();
        BlockPos goals2 = new BlockPos((double)(who.getX() + whereTo.x * 14.0), (double)who.getY(), (double)(who.getZ() + whereTo.z * 14.0));
        who.runsAway(true);
        who.WalkTo(goals2);
        this.awayIn = who.getEntityWorld().getTime();
    }

    private static MobEntity threat(BoryaEntity who) {
        return who.getEntityWorld().getEntitiesByClass(MobEntity.class, who.getBoundingBox().expand(12.0), Threat::threat).stream().min(Comparator.comparingDouble(arg_0 -> ((BoryaEntity)who).squaredDistanceTo(arg_0))).orElse(null);
    }

    @Override
    public boolean done(BoryaEntity who) {
        return who.meters().value("энергия") >= 3.0 && who.burrowOpens().isEmpty() || !who.isAlive();
    }

    @Override
    public void end(BoryaEntity who) {
        boolean SLEPT_WELL;
        Object object;
        this.falls = -1;
        this.burrow = null;
        this.notHid = false;
        if (!who.burrowOpens().isEmpty() && (object = who.getEntityWorld()) instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)object;
            for (BlockPos where : who.burrowOpens()) {
                world3.breakBlock(where, true, (Entity)who);
                who.underBack(where);
            }
            who.burrowOpens(List.of());
        }
        if (!this.lying) {
            return;
        }
        this.lying = false;
        if (this.byRun) {
            this.byRun = false;
            who.runsAway(false);
        }
        who.setPose(EntityPose.STANDING);
        who.bubble().sleep(false);
        long now2 = who.getEntityWorld().getTime();
        boolean bl = SLEPT_WELL = who.meters().value("энергия") >= 3.0;
        if (!SLEPT_WELL) {
            this.wakeUpOffFromHit = now2;
            if (who.isAlive()) {
                Remark.say2(who, Lines.HIT_DREAM, null, Set.of("в обмороке"));
            }
        }
        if (SLEPT_WELL) {
            Remark.say2(who, Lines.WAKE_UP, null);
        }
        who.diary().write(now2, "обморок", SLEPT_WELL ? "очнулся" : "очнулся от удара", "", 1, this.name(), String.format(Locale.ROOT, "энергия %.1f", who.meters().value("энергия")));
        McFriend.LOGGER.info("Боря: очнулся{} — энергия {}", (SLEPT_WELL ? "" : " раньше времени"), String.format(Locale.ROOT, "%.1f", who.meters().value("энергия")));
    }
}

