package net.donila.friend.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LookAtPlayerGoal.class)
public interface LookAtPlayerGoalAccess {
    @Accessor("lookAtType")
    Class<? extends LivingEntity> mcfriend$onPrepWhomGen();

    @Accessor("lookDistance")
    float mcfriend$howFar();

    @Accessor("probability")
    float mcfriend$often();

    @Accessor("onlyHorizontal")
    boolean mcfriend$onlyAside();
}
