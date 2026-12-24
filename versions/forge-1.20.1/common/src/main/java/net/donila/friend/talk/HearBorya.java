package net.donila.friend.talk;

import java.util.EnumSet;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Threat;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

public final class HearBorya extends Goal {
    private final Mob beast;
    private BoryaEntity borya;

    public HearBorya(Mob beast) {
        this.beast = beast;
        this.setFlags(EnumSet.of(Flag.LOOK));
    }

    public boolean canUse() {
        if (Threat.occupied(this.beast)) {
            this.borya = null;
            return false;
        } else {
            this.borya = ((Hears)this.beast).mcfriend$whomGen();
            return this.borya != null;
        }
    }

    public boolean canContinueToUse() {
        return this.canUse();
    }

    public void start() {
        this.beast.getNavigation().stop();
    }

    public void stop() {
        this.borya = null;
    }

    public boolean requiresUpdateEveryTick() {
        return true;
    }

    public void tick() {
        if (this.borya != null) {
            this.beast.getLookControl().setLookAt(this.borya.getX(), this.borya.getEyeY(), this.borya.getZ());
        }
    }
}
