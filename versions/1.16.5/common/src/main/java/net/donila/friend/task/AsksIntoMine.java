/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.minecraft.util.math.Vec3d;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Ashore;
import net.donila.friend.task.Boom;
import net.donila.friend.task.Faint;
import net.donila.friend.task.Fallen;
import net.donila.friend.task.Fear;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.donila.friend.task.Teleport;
import net.donila.friend.task.WalledIn;
import net.donila.friend.task.GoesOut;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;

public final class AsksIntoMine
implements Task {
    static final int RANK = 10;
    static final double ALONG_STEPPED_TO = 4.0;
    static final double ALONG_WILL_REACH = 5.0;
    static final double LEAVE = 24.0;
    static final double NOT_CAUGHT_UP = 40.0;
    static final int NOT_WILL_REACH = 200;
    static final int SAY_TRY = 40;
    private PlayerEntity you;
    private int trip = -1;
    private BlockPos whereTo;
    private int sentOffIn;
    private double nearest;
    private int nearestIn;
    private int sayTo = -1;
    private String makes = "";
    private int behindBackNIn = -1073741824;

    @Override
    public String name() {
        return "просится с тобой в шахту";
    }

    @Override
    public int rank() {
        return 10;
    }

    @Override
    public String doing() {
        return this.makes;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        return who.getEntityWorld() instanceof ServerWorld && who.mine().asked2() && !who.isSleeping() && !who.inFaint() && !who.perished();
    }

    private static PlayerEntity nearest2(BoryaEntity who) {
        return who.getEntityWorld().getClosestPlayer(who.getX(), who.getY(), who.getZ(), -1.0, who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2) && who2.isAlive());
    }

    @Override
    public void begin(BoryaEntity who) {
        this.you = AsksIntoMine.nearest2(who);
        this.trip = -1;
        this.whereTo = null;
        this.sentOffIn = 0;
        this.nearest = Double.MAX_VALUE;
        this.nearestIn = who.age;
        this.sayTo = -1;
        this.behindBackNIn = -1073741824;
        this.makes = who.mine().waitAnswer() ? "ждёт ответа" : "идёт к тебе";
        McFriend.LOGGER.info("Боря: ты в шахте без кнопки — {}", (who.mine().waitAnswer() ? "жду ответа: «Пошли» или «Нет»" : "иду к тебе, попрошусь с тобой"));
    }

    @Override
    public void tick(BoryaEntity who) {
        boolean cannotReach;
        if (this.you == null || !this.you.isAlive() || this.you.getEntityWorld() != who.getEntityWorld()) {
            this.you = AsksIntoMine.nearest2(who);
        }
        if (this.you == null) {
            who.mine().notAnswer(who, "тебя нет");
            return;
        }
        double to = who.distanceTo((Entity)this.you);
        if (who.mine().waitAnswer()) {
            this.makes = "ждёт ответа";
            if (to > 24.0) {
                who.mine().notAnswer(who, "не ответил и ушёл дальше 24 блоков");
                return;
            }
            if (who.mine().waitLong(who.getEntityWorld().getTime())) {
                who.mine().keptQuiet(who);
                return;
            }
            Gaze.at((MobEntity)who, new Vec3d(this.you.getX(), this.you.getEyeY(), this.you.getZ()));
            this.stands2(who);
            return;
        }
        if (to > 40.0) {
            who.mine().notAnswer(who, "ты ушёл, пока я шёл к тебе");
            return;
        }
        if (to < this.nearest - 1.0) {
            this.nearest = to;
            this.nearestIn = who.age;
        }
        boolean bl = cannotReach = who.age - this.nearestIn > 200;
        if (to <= 4.0 || cannotReach || this.sayTo >= 0) {
            boolean willSay;
            this.stands2(who);
            Gaze.eye3(who, (Entity)this.you);
            this.makes = "просится";
            if (this.sayTo < 0) {
                this.sayTo = who.age + 40;
            }
            if ((willSay = Remark.say2(who, Lines.MINE_ASKED, this)) || who.age >= this.sayTo) {
                who.mine().asked();
                McFriend.LOGGER.info("Боря: {} — прошусь с тобой в шахту{}, жду ответа колесом", (cannotReach && to > 4.0 ? "не дойти до тебя, прошу отсюда" : "подошёл"), (willSay ? "" : " (фразу сказать не вышло)"));
            }
            return;
        }
        if (who.age - this.behindBackNIn >= 20) {
            this.behindBackNIn = who.age;
            if (Teleport.behindBackN(who, this.you, 4.0)) {
                this.stands2(who);
                this.nearest = who.distanceTo((Entity)this.you);
                this.nearestIn = who.age;
                return;
            }
        }
        this.makes = "идёт к тебе";
        this.go(who);
    }

    private void go(BoryaEntity who) {
        boolean go2;
        BlockPos where = this.you.getBlockPos();
        boolean bl = go2 = this.trip >= 0 && who.trip() == this.trip;
        if (!go2 || who.age - this.sentOffIn >= 20 && (this.whereTo == null || where.getSquaredDistance((Vec3i)this.whereTo) > 2.25)) {
            this.trip = who.WalkTo(where) ? who.trip() : -1;
            this.whereTo = where;
            this.sentOffIn = who.age;
        }
    }

    private void stands2(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        this.trip = -1;
        this.whereTo = null;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return !who.mine().asked2();
    }

    @Override
    public void end(BoryaEntity who) {
        this.stands2(who);
        Gaze.release2(who, this.you);
        Task who2 = who.tasks().pushesOut();
        if (who.mine().asked2() && (who2 instanceof Foe || who2 instanceof Fight || who2 instanceof Fear || who2 instanceof Boom || who2 instanceof Faint || who2 instanceof Fallen || who2 instanceof GoesOut || who2 instanceof Ashore || who2 instanceof WalledIn)) {
            who.mine().askedAgain();
            McFriend.LOGGER.info("Боря: просился с тобой — перебили ({}), потом попрошусь снова", who2.name());
        }
        this.you = null;
    }
}

