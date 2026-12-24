/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.mixin;

import net.donila.friend.task.Enemies;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.TrackTargetGoal;
import net.minecraft.entity.mob.MobEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={TrackTargetGoal.class})
public abstract class TargetGoalSwitch {
    @Shadow
    @Final
    protected MobEntity mob;
    @Unique
    private int mcfriendCheck = -1073741824;

    @Inject(method={"shouldContinue"}, at={@At(value="HEAD")}, cancellable=true)
    private void mcfriendTowardNearest(CallbackInfoReturnable<Boolean> info) {
        Enemies.Goal goals2;
        TargetGoalSwitch targetGoalSwitch = this;
        if (!(targetGoalSwitch instanceof Enemies.Goal) || !(goals2 = (Enemies.Goal)(targetGoalSwitch)).mcfriendOnPrepPlayer() || this.mob.getEntityWorld().isClient || this.mob.age - this.mcfriendCheck < 10) {
            return;
        }
        this.mcfriendCheck = this.mob.age;
        LivingEntity now2 = this.mob.getTarget();
        if (now2 != null && Enemies.nearestOther(this.mob, now2, goals2.mcfriendCondition())) {
            info.setReturnValue(false);
        }
    }
}

