package net.donila.friend.entity;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.JumpControl;

public final class Hop extends JumpControl {
    public Hop(Mob mob) {
        super(mob);
    }

    public boolean pressed() {
        return this.jump;
    }

    public void release() {
        this.jump = false;
    }

    public static boolean needless(Mob mob, double wantedY) {
        return mob.onClimbable() && wantedY - mob.getY() <= mob.maxUpStep();
    }
}
