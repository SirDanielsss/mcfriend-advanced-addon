package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;

public final class AsksIntoMine implements Task {
    static final int RANK = 10;
    static final double ALONG_STEPPED_TO = 4.0;
    static final double ALONG_WILL_REACH = 5.0;
    static final double LEAVE = 24.0;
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
        return who.level() instanceof ServerLevel && who.mine().asked2() && !who.isSleeping() && !who.inFaint() && !who.perished();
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
        this.behindBackNIn = -1073741824;
        this.makes = who.mine().waitAnswer() ? "ждёт ответа" : "идёт к тебе";
        McFriend.LOGGER.info("Боря: ты в шахте без кнопки — {}", who.mine().waitAnswer() ? "жду ответа: «Пошли» или «Нет»" : "иду к тебе, попрошусь с тобой");
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.you == null || !this.you.isAlive() || this.you.level() != who.level()) {
            this.you = nearest2(who);
        }

        if (this.you == null) {
            who.mine().notAnswer(who, "тебя нет");
        } else {
            double to = who.distanceTo(this.you);
            if (who.mine().waitAnswer()) {
                this.makes = "ждёт ответа";
                if (to > 24.0) {
                    who.mine().notAnswer(who, "не ответил и ушёл дальше 24 блоков");
                } else if (who.mine().waitLong(who.level().getGameTime())) {
                    who.mine().keptQuiet(who);
                } else {
                    Gaze.at(who, this.you.getEyePosition());
                    this.stands2(who);
                }
            } else if (to > 40.0) {
                who.mine().notAnswer(who, "ты ушёл, пока я шёл к тебе");
            } else {
                if (to < this.nearest - 1.0) {
                    this.nearest = to;
                    this.nearestIn = who.tickCount;
                }

                boolean cannotReach = who.tickCount - this.nearestIn > 200;
                if (!(to <= 4.0) && !cannotReach && this.sayTo < 0) {
                    if (who.tickCount - this.behindBackNIn >= 20) {
                        this.behindBackNIn = who.tickCount;
                        if (Teleport.behindBackN(who, this.you, 4.0)) {
                            this.stands2(who);
                            this.nearest = who.distanceTo(this.you);
                            this.nearestIn = who.tickCount;
                            return;
                        }
                    }

                    this.makes = "идёт к тебе";
                    this.go(who);
                } else {
                    this.stands2(who);
                    Gaze.eye3(who, this.you);
                    this.makes = "просится";
                    if (this.sayTo < 0) {
                        this.sayTo = who.tickCount + 40;
                    }

                    boolean willSay = Remark.say2(who, Lines.MINE_ASKED, this);
                    if (willSay || who.tickCount >= this.sayTo) {
                        who.mine().asked();
                        McFriend.LOGGER
                            .info(
                                "Боря: {} — прошусь с тобой в шахту{}, жду ответа колесом",
                                cannotReach && to > 4.0 ? "не дойти до тебя, прошу отсюда" : "подошёл",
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
        return !who.mine().asked2();
    }

    @Override
    public void end(BoryaEntity who) {
        this.stands2(who);
        Gaze.release2(who, this.you);
        Task who2 = who.tasks().pushesOut();
        if (who.mine().asked2()
            && (
                who2 instanceof Foe
                    || who2 instanceof Fight
                    || who2 instanceof Fear
                    || who2 instanceof Boom
                    || who2 instanceof Faint
                    || who2 instanceof Fallen
                    || who2 instanceof GoesOut
                    || who2 instanceof Ashore
                    || who2 instanceof WalledIn
            )) {
            who.mine().askedAgain();
            McFriend.LOGGER.info("Боря: просился с тобой — перебили ({}), потом попрошусь снова", who2.name());
        }

        this.you = null;
    }
}
