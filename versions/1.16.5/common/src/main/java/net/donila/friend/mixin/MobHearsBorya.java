/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.mixin;

import java.util.ArrayList;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mixin.LookAtPlayerGoalAccess;
import net.donila.friend.talk.HearBorya;
import net.donila.friend.talk.Hears;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Threat;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.brain.EntityLookTarget;
import net.minecraft.entity.ai.brain.MemoryModuleState;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.GoalSelector;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.PrioritizedGoal;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={MobEntity.class})
public abstract class MobHearsBorya
implements Hears {
    @Shadow
    @Final
    protected GoalSelector goalSelector;
    @Unique
    private BoryaEntity mcfriendBorya;
    @Unique
    private long mcfriendTo;

    @Inject(method={"<init>"}, at={@At(value="TAIL")})
    private void mcfriendNoticedBorya(EntityType<? extends MobEntity> type, World level, CallbackInfo info) {
        MobEntity self = (MobEntity)(Object)this;
        if (level == null || level.isClient || !Lines.know((Entity)self)) {
            return;
        }
        ArrayList<PrioritizedGoal> onPrepPlayer = new ArrayList<PrioritizedGoal>();
        for (PrioritizedGoal task2 : ((GoalSelectorAccess)this.goalSelector).mcfriend$getGoals()) {
            if (task2.getGoal().getClass() != LookAtEntityGoal.class || ((LookAtPlayerGoalAccess)task2.getGoal()).mcfriendOnPrepWhomGen() != PlayerEntity.class) continue;
            onPrepPlayer.add(task2);
        }
        for (PrioritizedGoal task2 : onPrepPlayer) {
            LookAtPlayerGoalAccess numbers = (LookAtPlayerGoalAccess)task2.getGoal();
            this.goalSelector.add(task2.getPriority(), (Goal)new LookAtEntityGoal(self, BoryaEntity.class, numbers.mcfriendHowFar(), numbers.mcfriendOften()));
        }
        this.goalSelector.add(1, (Goal)new HearBorya(self));
    }

    @Override
    public void mcfriendListen(BoryaEntity borya, long to) {
        this.mcfriendBorya = borya;
        this.mcfriendTo = to;
        Brain brain = ((MobEntity)(Object)this).getBrain();
        if (brain.isMemoryInState(MemoryModuleType.LOOK_TARGET, MemoryModuleState.REGISTERED) && !Threat.occupied((MobEntity)(Object)this)) {
            brain.remember(MemoryModuleType.LOOK_TARGET, new EntityLookTarget((Entity)borya, true));
        }
    }

    @Override
    public BoryaEntity mcfriendWhomGen() {
        MobEntity self = (MobEntity)(Object)this;
        BoryaEntity borya = this.mcfriendBorya;
        if (borya == null || !borya.isAlive() || borya.getEntityWorld() != self.getEntityWorld() || self.getEntityWorld().getTime() > this.mcfriendTo) {
            this.mcfriendBorya = null;
            return null;
        }
        return borya;
    }
}

