/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.minecraft.util.math.Vec3d;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.donila.friend.task.AsksHimself;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;

public final class AsksByDay
implements Task {
    static final int RANK = 11;
    static final double ALONG_STEPPED_TO = 4.0;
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

    @Override
    public String name() {
        return "просится в шахту";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public String doing() {
        return this.makes;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (!(who.getEntityWorld() instanceof ServerWorld) || who.isSleeping() || who.inFaint() || who.perished()) {
            return false;
        }
        AsksHimself self = who.mine().self();
        return self.askedInMine() || self.timeToInMine(who);
    }

    private static PlayerEntity nearest2(BoryaEntity who) {
        return who.getEntityWorld().getClosestPlayer(who.getX(), who.getY(), who.getZ(), -1.0, who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2) && who2.isAlive());
    }

    @Override
    public void begin(BoryaEntity who) {
        this.you = AsksByDay.nearest2(who);
        this.trip = -1;
        this.whereTo = null;
        this.sentOffIn = 0;
        this.nearest = Double.MAX_VALUE;
        this.nearestIn = who.age;
        this.sayTo = -1;
        this.makes = "идёт к тебе";
        who.mine().self().began();
        McFriend.LOGGER.info("Боря: день, мы наверху, я без дела — иду к тебе проситься в шахту");
    }

    @Override
    public void tick(BoryaEntity who) {
        boolean cannotReach;
        AsksHimself self = who.mine().self();
        if (this.you == null || !this.you.isAlive() || this.you.getEntityWorld() != who.getEntityWorld()) {
            this.you = AsksByDay.nearest2(who);
        }
        if (this.you == null) {
            self.notAnswer(who, "тебя нет");
            return;
        }
        double to = who.distanceTo((Entity)this.you);
        if (self.waitAnswerInMine()) {
            this.makes = "ждёт ответа";
            if (to > 24.0) {
                self.notAnswer(who, "не ответил и ушёл дальше 24 блоков");
                return;
            }
            if (self.waitLong(who.getEntityWorld().getTime())) {
                self.keptQuiet(who);
                return;
            }
            Gaze.at((MobEntity)who, new Vec3d(this.you.getX(), this.you.getEyeY(), this.you.getZ()));
            this.stands2(who);
            return;
        }
        if (to > 40.0) {
            self.notAnswer(who, "ты ушёл, пока я шёл к тебе");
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
            if ((willSay = Remark.say2(who, Lines.MINE_DAY_ASKED, this)) || who.age >= this.sayTo) {
                self.asked();
                self.notify(who, this.you, "mine");
                McFriend.LOGGER.info("Боря: {} — прошусь в шахту{}, жду ответа колесом", (cannotReach && to > 4.0 ? "не дойти до тебя, прошусь отсюда" : "подошёл"), (willSay ? "" : " (фразу сказать не вышло)"));
            }
            return;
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
        return !who.mine().self().askedInMine();
    }

    @Override
    public void end(BoryaEntity who) {
        this.stands2(who);
        Gaze.release2(who, this.you);
        if (who.mine().self().askedInMine() && who.tasks().pushesOut() != null) {
            who.mine().self().askedAgain();
            McFriend.LOGGER.info("Боря: просился в шахту — перебили ({}), потом попрошусь снова", who.tasks().pushesOut().name());
        }
        this.you = null;
    }
}

