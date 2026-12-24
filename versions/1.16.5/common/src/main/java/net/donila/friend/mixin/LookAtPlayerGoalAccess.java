/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={LookAtEntityGoal.class})
public interface LookAtPlayerGoalAccess {
    @Accessor(value="targetType")
    public Class<? extends LivingEntity> mcfriendOnPrepWhomGen();

    @Accessor(value="range")
    public float mcfriendHowFar();

    @Accessor(value="chance")
    public float mcfriendOften();
}

