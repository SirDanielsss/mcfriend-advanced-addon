/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.mixin;

import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Foe;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.TargetPredicate;
import net.minecraft.entity.ai.goal.FollowTargetGoal;
import net.minecraft.entity.ai.goal.TrackTargetGoal;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Box;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={FollowTargetGoal.class})
public abstract class MobTargetsBorya
extends TrackTargetGoal
implements Enemies.Goal {
    @Shadow
    @Final
    protected Class<?> targetClass;
    @Shadow
    protected LivingEntity targetEntity;
    @Shadow
    protected TargetPredicate targetPredicate;

    private MobTargetsBorya(MobEntity mob, boolean mustSee) {
        super(mob, mustSee);
    }

    @Shadow
    protected abstract Box getSearchBox(double var1);

    @Inject(method={"findClosestTarget"}, at={@At(value="TAIL")})
    private void mcfriendAndBorya(CallbackInfo info) {
        if (!this.mcfriendOnPrepPlayer() || this.mob.getEntityWorld().isClient) {
            return;
        }
        List BORYA = this.mob.getEntityWorld().getEntitiesByClass(BoryaEntity.class, this.getSearchBox(this.getFollowRange()), borya -> Foe.hidBehind(borya) == null);
        if (BORYA.isEmpty()) {
            return;
        }
        double x = this.mob.getX();
        double y = this.mob.getEyeY();
        double z = this.mob.getZ();
        BoryaEntity borya2 = (BoryaEntity)this.mob.getEntityWorld().getClosestEntity(BORYA, this.targetPredicate, (LivingEntity)(Object)this.mob, x, y, z);
        if (borya2 != null && (this.targetEntity == null || borya2.squaredDistanceTo(x, y, z) < this.targetEntity.squaredDistanceTo(x, y, z))) {
            this.targetEntity = borya2;
        }
    }

    @Override
    public boolean mcfriendOnPrepPlayer() {
        return this.targetClass == PlayerEntity.class || this.targetClass == ServerPlayerEntity.class;
    }

    @Override
    public TargetPredicate mcfriendCondition() {
        return this.targetPredicate;
    }
}

