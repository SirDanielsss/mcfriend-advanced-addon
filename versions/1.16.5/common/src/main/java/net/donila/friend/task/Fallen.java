/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Task;
import net.minecraft.entity.EntityPose;
import net.minecraft.util.math.Vec3d;

public final class Fallen
implements Task {
    static final int RANK = 100;

    @Override
    public String name() {
        return "без сознания";
    }

    @Override
    public int rank() {
        return 100;
    }

    @Override
    public String doing() {
        return "лежит, здоровье кончилось";
    }

    @Override
    public boolean claims(BoryaEntity who) {
        return who.perished();
    }

    @Override
    public void begin(BoryaEntity who) {
        who.stop();
        who.bubble().sleep(true);
        who.eyes().release2();
        who.setPose(EntityPose.SLEEPING);
    }

    @Override
    public void tick(BoryaEntity who) {
        if (who.getPose() != EntityPose.SLEEPING) {
            who.setPose(EntityPose.SLEEPING);
        }
        Vec3d v = who.getVelocity();
        who.setVelocity(0.0, v.y, 0.0);
        who.extinguish();
        who.setAir(who.getMaxAir());
    }

    @Override
    public void end(BoryaEntity who) {
        if (who.perished()) {
            return;
        }
        who.setPose(EntityPose.STANDING);
        who.bubble().sleep(false);
    }

    @Override
    public boolean done(BoryaEntity who) {
        return !who.perished();
    }
}

