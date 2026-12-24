/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class Parcel {
    static final int NOT_OFTEN = 20;
    static final double THING = 1.5;
    static final double YOU = 2.0;
    private int sentOffIn = -1073741824;
    private int trip = -1;
    private Vec3d where;

    public void reset() {
        this.sentOffIn = -1073741824;
        this.trip = -1;
        this.where = null;
    }

    public boolean go2(BoryaEntity who) {
        return this.trip >= 0 && who.trip() == this.trip && who.goalsMove() != null;
    }

    public boolean timeTo(BoryaEntity who, Vec3d goals2, double shift) {
        if (who.age - this.sentOffIn < 20) {
            return false;
        }
        return !this.go2(who) || this.where == null || this.where.distanceTo(goals2) > shift;
    }

    public void noteDown(BoryaEntity who) {
        this.sentOffIn = who.age;
    }

    public void sentOff(BoryaEntity who, Vec3d goals2) {
        this.sentOffIn = who.age;
        this.trip = who.trip();
        this.where = goals2;
    }

    public boolean toward(BoryaEntity who, BlockPos whereTo, Vec3d goals2, double shift) {
        if (!this.timeTo(who, goals2, shift)) {
            return false;
        }
        boolean iWillGo = who.WalkTo(whereTo);
        this.sentOff(who, goals2);
        return iWillGo;
    }

    public void towardYouDat(BoryaEntity who, BlockPos whereTo, Vec3d you, double shift) {
        if (!this.timeTo(who, you, shift)) {
            return;
        }
        if (!this.go2(who) || !who.reaim(whereTo, false)) {
            who.WalkTo(whereTo);
        }
        this.sentOff(who, you);
    }
}

