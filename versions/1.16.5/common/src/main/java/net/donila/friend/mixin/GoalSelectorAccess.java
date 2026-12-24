package net.donila.friend.mixin;

import java.util.Set;
import net.minecraft.entity.ai.goal.GoalSelector;
import net.minecraft.entity.ai.goal.PrioritizedGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 1.16.5: GoalSelector.getGoals() нет — доступ к приватному полю goals. */
@Mixin(GoalSelector.class)
public interface GoalSelectorAccess {
    @Accessor("goals")
    Set<PrioritizedGoal> mcfriend$getGoals();
}