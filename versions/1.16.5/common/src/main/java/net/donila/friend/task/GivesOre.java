/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.minecraft.util.math.Vec3d;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Task;
import net.donila.friend.task.Underground;
import net.donila.friend.task.Parcel;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

public final class GivesOre
implements Task {
    static final int RANK = 11;
    static final double NEAREST = 2.5;
    static final int LONG = 300;
    private PlayerEntity you;
    private int with;
    private final Parcel parcel = new Parcel();
    private int trip = -1;
    private boolean ended;

    @Override
    public String name() {
        return "отдаёт твою руду";
    }

    @Override
    public String doing() {
        return "несёт тебе руду";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.tasks().current() == this) {
            return !this.ended;
        }
        return who.underGround().timeToFromGive(who) && Underground.free(who);
    }

    @Override
    public void begin(BoryaEntity who) {
        this.you = Underground.youForOre(who);
        this.with = who.age;
        this.parcel.reset();
        this.trip = -1;
        this.ended = this.you == null;
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.ended || this.you == null) {
            return;
        }
        if ((double)who.distanceTo((Entity)this.you) <= 2.5) {
            who.stop();
            Gaze.at((MobEntity)who, new Vec3d(this.you.getX(), this.you.getEyeY(), this.you.getZ()));
            who.underGround().fromGive(who, this.you);
            this.ended = true;
            return;
        }
        if (this.parcel.timeTo(who, this.you.getPos(), 2.0)) {
            BlockPos toward = Spots.near((BlockView)who.getEntityWorld(), Spots.of(who.getEntityWorld()), this.you.getBlockPos(), 1, 2, 2, 2, who.getBlockPos(), who.getHeight());
            this.parcel.towardYouDat(who, toward != null ? toward : this.you.getBlockPos(), this.you.getPos(), 2.0);
            this.trip = who.trip();
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended || this.you == null || !this.you.isAlive() || who.age - this.with > 300;
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        Gaze.release2(who, this.you != null ? new Vec3d(this.you.getX(), this.you.getEyeY(), this.you.getZ()) : null);
        this.you = null;
        this.trip = -1;
    }
}

