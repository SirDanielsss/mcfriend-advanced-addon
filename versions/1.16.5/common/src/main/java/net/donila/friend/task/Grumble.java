/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;

public final class Grumble
implements Task {
    static final int RANK = 1;
    private PlayerEntity who2;
    private boolean caughtUp;
    private BlockPos whereTo;
    private int sentOffIn;

    @Override
    public String name() {
        return "ворчит на тебя";
    }

    @Override
    public int rank() {
        return 1;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        return (who.grumblingOnPrep() != null || who.changeDueWait()) && !who.isSleeping();
    }

    @Override
    public void begin(BoryaEntity who) {
        this.who2 = who.grumblingOnPrep();
        who.stop();
    }

    @Override
    public void tick(BoryaEntity who) {
        PlayerEntity you;
        PlayerEntity playerEntity = you = who.grumblingOnPrep() != null ? who.grumblingOnPrep() : who.changeDueWhomDat();
        if (you != null) {
            this.who2 = you;
            Gaze.eye3(who, (Entity)you);
        }
        if (who.changeDueCaughtUp() && you != null && !who.mine().cannotBehindByYou()) {
            BlockPos where = you.getBlockPos();
            if (!this.caughtUp || who.age - this.sentOffIn >= 10 && where.getSquaredDistance((Vec3i)this.whereTo) > 2.25) {
                who.hurry(true);
                who.WalkTo(where);
                this.caughtUp = true;
                this.whereTo = where;
                this.sentOffIn = who.age;
            }
        } else if (this.caughtUp) {
            this.stop(who);
        }
    }

    private void stop(BoryaEntity who) {
        who.hurry(false);
        who.stop();
        this.caughtUp = false;
        this.whereTo = null;
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.caughtUp) {
            this.stop(who);
        }
        Gaze.release2(who, this.who2);
        this.who2 = null;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return who.grumblingOnPrep() == null && !who.changeDueWait();
    }
}

