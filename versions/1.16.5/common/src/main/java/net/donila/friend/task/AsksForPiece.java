/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Task;
import net.donila.friend.task.Eat;
import net.donila.friend.task.AtEntrance;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

public final class AsksForPiece
implements Task {
    static final int RANK = 11;
    static final double NEARBY = 8.0;
    static final double ALONG_WILL_REACH = 2.5;
    static final int AFTER = 30;
    private PlayerEntity you;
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
        ServerWorld world3;
        block6: {
            block5: {
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block5;
                world3 = (ServerWorld)world;
                if (!who.isSleeping() && !who.inFaint() && !who.perished() && !who.angry()) break block6;
            }
            return false;
        }
        if (who.hunger().waitAnswer() || who.hunger().pieceFar() != null) {
            return false;
        }
        Task now2 = who.tasks().current();
        if (!(now2 == null || now2 instanceof NothingToDo || now2 instanceof HomeIdle || now2 instanceof AtEntrance || now2 instanceof Follow)) {
            return false;
        }
        return Eat.askedWouldPiece(who, Eat.satiety(who)) && AsksForPiece.who2(who, world3) != null;
    }

    private static PlayerEntity who2(BoryaEntity who, ServerWorld world3) {
        PlayerEntity you = world3.getClosestPlayer((Entity)who, 8.0);
        if (you == null || you.isSpectator() || !you.isAlive() || !Eat.youFood(you) || !who.canSee((Entity)you)) {
            return null;
        }
        return you;
    }

    @Override
    public void begin(BoryaEntity who) {
        ServerWorld world3 = (ServerWorld)who.getEntityWorld();
        this.you = AsksForPiece.who2(who, world3);
        this.notFoodWith = -1;
        this.go2 = false;
        this.whereTo = null;
        this.sentOffIn = 0;
        if (this.you == null) {
            return;
        }
        long now2 = world3.getTime();
        if (who.hunger().mayPiece(now2) && Remark.say2(who, Lines.FOOD_YOU_FOOD, this)) {
            who.hunger().piece(this.you.getUuid(), now2);
        }
        McFriend.LOGGER.info("Боря: ты ешь, а я голоден и своей еды нет — подхожу, смотрю, прошу кусочек");
    }

    @Override
    public void tick(BoryaEntity who) {
        World world;
        if (this.you == null || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        Gaze.eye3(who, (Entity)this.you);
        if (Eat.youFood(this.you)) {
            this.notFoodWith = -1;
        } else if (this.notFoodWith < 0) {
            this.notFoodWith = who.age;
        }
        boolean underRoof = who.weather().inSheltered() && world3.hasRain(this.you.getBlockPos().up());
        double to = who.distanceTo((Entity)this.you);
        if (to > 3.0 && !underRoof) {
            BlockPos where = this.you.getBlockPos();
            if (!this.go2 || who.age - this.sentOffIn >= 10 && where.getSquaredDistance((Vec3i)this.whereTo) > 2.25) {
                who.WalkTo(where);
                this.go2 = true;
                this.whereTo = where;
                this.sentOffIn = who.age;
            }
        } else if (this.go2 && (to <= 2.5 || underRoof)) {
            who.stop();
            this.go2 = false;
            this.whereTo = null;
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        if (this.you == null || !this.you.isAlive() || this.you.isSpectator() || this.you.getEntityWorld() != who.getEntityWorld()) {
            return true;
        }
        if (who.hunger().pieceFar() != null || who.hunger().waitAnswer()) {
            return true;
        }
        if ((double)who.distanceTo((Entity)this.you) > 16.0 || !Eat.askedWouldPiece(who, Eat.satiety(who))) {
            return true;
        }
        return this.notFoodWith >= 0 && who.age - this.notFoodWith > 30;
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

