package net.donila.friend.mixin;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.HearBorya;
import net.donila.friend.talk.Hears;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Threat;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.EntityTracker;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class MobHearsBorya implements Hears {
    @Shadow
    @Final
    protected GoalSelector goalSelector;
    @Unique
    private BoryaEntity mcfriend$borya;
    @Unique
    private long mcfriend$to;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void mcfriend$noticedBorya(EntityType<? extends Mob> type, Level level, CallbackInfo info) {
        Mob self = (Mob)(Object)this;
        if (level != null && !level.isClientSide && Lines.know(self)) {
            List<WrappedGoal> onPrepPlayer = new ArrayList<>();

            for (WrappedGoal task2 : this.goalSelector.getAvailableGoals()) {
                if (task2.getGoal().getClass() == LookAtPlayerGoal.class && ((LookAtPlayerGoalAccess)task2.getGoal()).mcfriend$onPrepWhomGen() == Player.class) {
                    onPrepPlayer.add(task2);
                }
            }

            for (WrappedGoal task2 : onPrepPlayer) {
                LookAtPlayerGoalAccess numbers = (LookAtPlayerGoalAccess)task2.getGoal();
                this.goalSelector
                    .addGoal(
                        task2.getPriority(),
                        new LookAtPlayerGoal(self, BoryaEntity.class, numbers.mcfriend$howFar(), numbers.mcfriend$often(), numbers.mcfriend$onlyAside())
                    );
            }

            this.goalSelector.addGoal(1, new HearBorya(self));
        }
    }

    @Override
    public void mcfriend$listen(BoryaEntity borya, long to) {
        this.mcfriend$borya = borya;
        this.mcfriend$to = to;
        Brain<?> brain = ((Mob)(Object)this).getBrain();
        if (brain.checkMemory(MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED) && !Threat.occupied((Mob)(Object)this)) {
            brain.setMemory(MemoryModuleType.LOOK_TARGET, new EntityTracker(borya, true));
        }
    }

    @Override
    public BoryaEntity mcfriend$whomGen() {
        Mob self = (Mob)(Object)this;
        BoryaEntity borya = this.mcfriend$borya;
        if (borya != null && borya.isAlive() && borya.level() == self.level() && self.level().getGameTime() <= this.mcfriend$to) {
            return borya;
        }

        this.mcfriend$borya = null;
        return null;
    }
}
