/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Task;
import net.minecraft.util.math.BlockPos;

final class WalkHome
implements Task {
    static final int RANK = 12;
    static final int AGAIN = 40;
    private int trip = -1;
    private int stands;

    WalkHome() {
    }

    @Override
    public String name() {
        return "домой пешком";
    }

    @Override
    public String doing() {
        return "идёт домой пешком";
    }

    @Override
    public int rank() {
        return 12;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        return who.otherWorld().homeOnFoot() && who.otherWorld().whereTo() != null && !who.isSleeping() && !who.inFaint() && !who.ordered();
    }

    @Override
    public void begin(BoryaEntity who) {
        this.trip = -1;
        this.stands = 0;
        this.iWillGo(who);
    }

    private void iWillGo(BoryaEntity who) {
        BlockPos whereTo = who.otherWorld().whereTo();
        if (whereTo == null) {
            return;
        }
        who.hurry(true);
        who.swimming(true);
        who.building3(true);
        who.WalkTo(whereTo);
        this.trip = who.trip();
        McFriend.LOGGER.info("Боря: иду домой пешком — {}, {} бл", whereTo.toShortString(), String.format(Locale.ROOT, "%.0f", Math.sqrt(whereTo.getSquaredDistance(who.getBlockPos()))));
    }

    @Override
    public void tick(BoryaEntity who) {
        if (who.trip() != this.trip || who.goalsMove() == null) {
            if (++this.stands >= 40) {
                this.stands = 0;
                this.iWillGo(who);
            }
        } else {
            this.stands = 0;
        }
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        this.trip = -1;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return !who.otherWorld().homeOnFoot();
    }
}

