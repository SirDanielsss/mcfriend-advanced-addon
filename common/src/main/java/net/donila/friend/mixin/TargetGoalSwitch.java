package net.donila.friend.mixin;

import net.donila.friend.task.Enemies;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TargetGoal.class)
public abstract class TargetGoalSwitch {
    @Shadow
    @Final
    protected Mob mob;
    @Unique
    private int mcfriend$check = -1073741824;

    @Inject(method = "canContinueToUse", at = @At("HEAD"), cancellable = true)
    private void mcfriend$towardNearest(CallbackInfoReturnable<Boolean> info) {
        if (this instanceof Enemies.Goal goals2
            && goals2.mcfriend$onPrepPlayer()
            && !this.mob.level().isClientSide
            && this.mob.tickCount - this.mcfriend$check >= 10) {
            this.mcfriend$check = this.mob.tickCount;
            LivingEntity now2 = this.mob.getTarget();
            if (now2 != null && Enemies.nearestOther(this.mob, now2, goals2.mcfriend$condition())) {
                info.setReturnValue(false);
            }
        }
    }
}
