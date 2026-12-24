/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.talk;

import java.util.EnumSet;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Hears;
import net.donila.friend.task.Threat;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.MobEntity;

public final class HearBorya
extends Goal {
    private final MobEntity beast;
    private BoryaEntity borya;

    public HearBorya(MobEntity beast) {
        this.beast = beast;
        this.setControls(EnumSet.of(Goal.Control.LOOK));
    }

    public boolean canStart() {
        if (Threat.occupied(this.beast)) {
            this.borya = null;
            return false;
        }
        this.borya = ((Hears)this.beast).mcfriendWhomGen();
        return this.borya != null;
    }

    public boolean shouldContinue() {
        return this.canStart();
    }

    public void start() {
        this.beast.getNavigation().stop();
    }

    public void stop() {
        this.borya = null;
    }

    public boolean shouldRunEveryTick() {
        return true;
    }

    public void tick() {
        if (this.borya != null) {
            this.beast.getLookControl().lookAt(this.borya.getX(), this.borya.getEyeY(), this.borya.getZ());
        }
    }
}

