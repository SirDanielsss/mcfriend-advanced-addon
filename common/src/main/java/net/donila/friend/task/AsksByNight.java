package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;

public final class AsksByNight implements Task {
    static final int RANK = 11;
    static final double ALONG_STEPPED_TO = 4.0;
    static final double NOT_CAUGHT_UP = 40.0;
    static final int NOT_WILL_REACH = 200;
    static final int SAY_TRY = 40;
    private Player you;
    private int trip = -1;
    private BlockPos whereTo;
    private int sentOffIn;
    private double nearest;
    private int nearestIn;
    private int sayTo = -1;
    private String makes = "";

    @Override
    public String name() {
        return "просится тренироваться";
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
        if (who.level() instanceof ServerLevel && !who.isSleeping() && !who.inFaint() && !who.perished()) {
            AsksHimself self = who.mine().self();
            return self.askedBrawl() || self.timeToBrawl(who);
        } else {
            return false;
        }
    }

    private static Player nearest2(BoryaEntity who) {
        return who.level().getNearestPlayer(who.getX(), who.getY(), who.getZ(), -1.0, who2 -> EntitySelector.NO_SPECTATORS.test(who2) && who2.isAlive());
    }

    @Override
    public void begin(BoryaEntity who) {
        this.you = nearest2(who);
        this.trip = -1;
        this.whereTo = null;
        this.sentOffIn = 0;
        this.nearest = Double.MAX_VALUE;
        this.nearestIn = who.tickCount;
        this.sayTo = -1;
        this.makes = "идёт к тебе";
        who.mine().self().beganNights();
        McFriend.LOGGER.info("Боря: стемнело, мы наверху, я без дела — иду к тебе проситься тренироваться драться");
    }

    @Override
    public void tick(BoryaEntity who) {
        AsksHimself self = who.mine().self();
        if (this.you == null || !this.you.isAlive() || this.you.level() != who.level()) {
            this.you = nearest2(who);
        }

        if (this.you == null) {
            self.notAskedNights(who, "тебя нет");
        } else {
            double to = who.distanceTo(this.you);
            if (to > 40.0) {
                self.notAskedNights(who, "ты ушёл, пока я шёл к тебе");
            } else {
                if (to < this.nearest - 1.0) {
                    this.nearest = to;
                    this.nearestIn = who.tickCount;
                }

                boolean cannotReach = who.tickCount - this.nearestIn > 200;
                if (!(to <= 4.0) && !cannotReach && this.sayTo < 0) {
                    this.makes = "идёт к тебе";
                    this.go(who);
                } else {
                    this.stands2(who);
                    Gaze.eye3(who, this.you);
                    this.makes = "просится";
                    if (this.sayTo < 0) {
                        this.sayTo = who.tickCount + 40;
                    }

                    boolean willSay = Remark.say2(who, Lines.FIGHT_ASKED_NIGHTS, this);
                    if (willSay || who.tickCount >= this.sayTo) {
                        self.askedNights(who);
                        self.notify(who, this.you, "fight");
                        McFriend.LOGGER
                            .info(
                                "Боря: {} — прошусь тренироваться драться{}; ответа не жду, этой ночью сам не ложусь и держусь рядом",
                                cannotReach && to > 4.0 ? "не дойти до тебя, говорю отсюда" : "подошёл",
                                willSay ? "" : " (фразу сказать не вышло)"
                            );
                    }
                }
            }
        }
    }

    private void go(BoryaEntity who) {
        BlockPos where = this.you.blockPosition();
        boolean go2 = this.trip >= 0 && who.trip() == this.trip;
        if (!go2 || who.tickCount - this.sentOffIn >= 20 && (this.whereTo == null || where.distSqr(this.whereTo) > 2.25)) {
            this.trip = who.sendTo(where) ? who.trip() : -1;
            this.whereTo = where;
            this.sentOffIn = who.tickCount;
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
        return !who.mine().self().askedBrawl();
    }

    @Override
    public void end(BoryaEntity who) {
        this.stands2(who);
        Gaze.release2(who, this.you);
        if (who.mine().self().askedBrawl() && who.tasks().pushesOut() != null) {
            who.mine().self().askedNightsAgain();
            McFriend.LOGGER.info("Боря: просился тренироваться — перебили ({}), потом попрошусь снова", who.tasks().pushesOut().name());
        }

        this.you = null;
    }
}
