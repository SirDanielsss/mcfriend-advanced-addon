package net.donila.friend.mixin;

import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Foe;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NearestAttackableTargetGoal.class)
public abstract class MobTargetsBorya extends TargetGoal implements Enemies.Goal {
    @Shadow
    @Final
    protected Class<?> targetType;
    @Shadow
    protected LivingEntity target;
    @Shadow
    protected TargetingConditions targetConditions;

    private MobTargetsBorya(Mob mob, boolean mustSee) {
        super(mob, mustSee);
    }

    @Shadow
    protected abstract AABB getTargetSearchArea(double var1);

    @Inject(method = "findTarget", at = @At("TAIL"))
    private void mcfriend$andBorya(CallbackInfo info) {
        if (this.mcfriend$onPrepPlayer() && !this.mob.level().isClientSide) {
            List<BoryaEntity> BORYA = this.mob
                .level()
                .getEntitiesOfClass(BoryaEntity.class, this.getTargetSearchArea(this.getFollowDistance()), boryaX -> Foe.hidBehind(boryaX) == null);
            if (!BORYA.isEmpty()) {
                double x = this.mob.getX();
                double y = this.mob.getEyeY();
                double z = this.mob.getZ();
                BoryaEntity borya = (BoryaEntity)this.mob.level().getNearestEntity(BORYA, this.targetConditions, this.mob, x, y, z);
                if (borya != null && (this.target == null || borya.distanceToSqr(x, y, z) < this.target.distanceToSqr(x, y, z))) {
                    this.target = borya;
                }
            }
        }
    }

    @Override
    public boolean mcfriend$onPrepPlayer() {
        return this.targetType == Player.class || this.targetType == ServerPlayer.class;
    }

    @Override
    public TargetingConditions mcfriend$condition() {
        return this.targetConditions;
    }
}
