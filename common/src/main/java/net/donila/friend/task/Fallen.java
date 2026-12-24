package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;

public final class Fallen implements Task {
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
        who.setPose(Pose.SLEEPING);
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!who.hasPose(Pose.SLEEPING)) {
            who.setPose(Pose.SLEEPING);
        }

        Vec3 v = who.getDeltaMovement();
        who.setDeltaMovement(0.0, v.y, 0.0);
        who.clearFire();
        who.setAirSupply(who.getMaxAirSupply());
    }

    @Override
    public void end(BoryaEntity who) {
        if (!who.perished()) {
            who.setPose(Pose.STANDING);
            who.bubble().sleep(false);
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return !who.perished();
    }
}
