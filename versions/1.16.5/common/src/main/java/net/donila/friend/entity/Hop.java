/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;

import net.minecraft.entity.ai.control.JumpControl;
import net.minecraft.entity.mob.MobEntity;

public final class Hop
extends JumpControl {
    public Hop(MobEntity mob) {
        super(mob);
    }

    public boolean pressed() {
        return this.active;
    }

    public void release() {
        this.active = false;
    }

    public static boolean needless(MobEntity mob, double wantedY) {
        return mob.isClimbing() && wantedY - mob.getY() <= (double)mob.stepHeight;
    }
}

