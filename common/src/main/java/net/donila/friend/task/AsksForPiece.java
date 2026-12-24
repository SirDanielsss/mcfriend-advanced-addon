package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

public final class AsksForPiece implements Task {
    static final int RANK = 11;
    static final double NEARBY = 8.0;
    static final double ALONG_WILL_REACH = 2.5;
    static final int AFTER = 30;
    private Player you;
    private int notFoodWith = -1;
    private boolean go2;
    private BlockPos whereTo;
    private int sentOffIn;

    @Override
    public String name() {
        return "просит кусочек";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public String doing() {
        return this.go2 ? "подходит к тебе" : "смотрит, как ты ешь";
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (!(who.level() instanceof ServerLevel world3 && !who.isSleeping() && !who.inFaint() && !who.perished() && !who.angry())) {
            return false;
        } else if (!who.hunger().waitAnswer() && who.hunger().pieceFar() == null) {
            Task now2 = who.tasks().current();
            return now2 != null
                    && !(now2 instanceof NothingToDo)
                    && !(now2 instanceof HomeIdle)
                    && !(now2 instanceof AtEntrance)
                    && !(now2 instanceof Follow)
                ? false
                : Eat.askedWouldPiece(who, Eat.satiety(who)) && who2(who, world3) != null;
        } else {
            return false;
        }
    }

    private static Player who2(BoryaEntity who, ServerLevel world3) {
        Player you = world3.getNearestPlayer(who, 8.0);
        return you != null && !you.isSpectator() && you.isAlive() && Eat.youFood(you) && who.hasLineOfSight(you) ? you : null;
    }

    @Override
    public void begin(BoryaEntity who) {
        ServerLevel world3 = (ServerLevel)who.level();
        this.you = who2(who, world3);
        this.notFoodWith = -1;
        this.go2 = false;
        this.whereTo = null;
        this.sentOffIn = 0;
        if (this.you != null) {
            long now2 = world3.getGameTime();
            if (who.hunger().mayPiece(now2) && Remark.say2(who, Lines.FOOD_YOU_FOOD, this)) {
                who.hunger().piece(this.you.getUUID(), now2);
            }

            McFriend.LOGGER.info("Боря: ты ешь, а я голоден и своей еды нет — подхожу, смотрю, прошу кусочек");
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.you != null && who.level() instanceof ServerLevel world3) {
            Gaze.eye3(who, this.you);
            if (Eat.youFood(this.you)) {
                this.notFoodWith = -1;
            } else if (this.notFoodWith < 0) {
                this.notFoodWith = who.tickCount;
            }

            boolean underRoof = who.weather().inSheltered() && world3.isRainingAt(this.you.blockPosition().above());
            double to = who.distanceTo(this.you);
            if (to > 3.0 && !underRoof) {
                BlockPos where = this.you.blockPosition();
                if (!this.go2 || who.tickCount - this.sentOffIn >= 10 && where.distSqr(this.whereTo) > 2.25) {
                    who.sendTo(where);
                    this.go2 = true;
                    this.whereTo = where;
                    this.sentOffIn = who.tickCount;
                }
            } else if (this.go2 && (to <= 2.5 || underRoof)) {
                who.stop();
                this.go2 = false;
                this.whereTo = null;
            }
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        if (this.you == null || !this.you.isAlive() || this.you.isSpectator() || this.you.level() != who.level()) {
            return true;
        } else if (who.hunger().pieceFar() != null || who.hunger().waitAnswer()) {
            return true;
        } else {
            return !(who.distanceTo(this.you) > 16.0) && Eat.askedWouldPiece(who, Eat.satiety(who))
                ? this.notFoodWith >= 0 && who.tickCount - this.notFoodWith > 30
                : true;
        }
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.go2) {
            who.stop();
            this.go2 = false;
        }

        Gaze.release2(who, this.you);
        this.you = null;
        this.whereTo = null;
    }
}
