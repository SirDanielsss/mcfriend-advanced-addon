package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public final class Parcel {
    static final int NOT_OFTEN = 20;
    static final double THING = 1.5;
    static final double YOU = 2.0;
    private int sentOffIn = -1073741824;
    private int trip = -1;
    private Vec3 where;

    public void reset() {
        this.sentOffIn = -1073741824;
        this.trip = -1;
        this.where = null;
    }

    public boolean go2(BoryaEntity who) {
        return this.trip >= 0 && who.trip() == this.trip && who.goalsMove() != null;
    }

    public boolean timeTo(BoryaEntity who, Vec3 goals2, double shift) {
        return who.tickCount - this.sentOffIn < 20 ? false : !this.go2(who) || this.where == null || this.where.distanceTo(goals2) > shift;
    }

    public void noteDown(BoryaEntity who) {
        this.sentOffIn = who.tickCount;
    }

    public void sentOff(BoryaEntity who, Vec3 goals2) {
        this.sentOffIn = who.tickCount;
        this.trip = who.trip();
        this.where = goals2;
    }

    public boolean toward(BoryaEntity who, BlockPos whereTo, Vec3 goals2, double shift) {
        if (!this.timeTo(who, goals2, shift)) {
            return false;
        }

        boolean iWillGo = who.sendTo(whereTo);
        this.sentOff(who, goals2);
        return iWillGo;
    }

    public void towardYouDat(BoryaEntity who, BlockPos whereTo, Vec3 you, double shift) {
        if (this.timeTo(who, you, shift)) {
            if (!this.go2(who) || !who.reaim(whereTo, false)) {
                who.sendTo(whereTo);
            }

            this.sentOff(who, you);
        }
    }
}
