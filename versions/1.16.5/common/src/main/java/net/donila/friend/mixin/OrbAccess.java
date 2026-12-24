/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.mixin;

import net.minecraft.entity.ExperienceOrbEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={ExperienceOrbEntity.class})
public interface OrbAccess {
    @Accessor(value="amount")
    @Mutable
    public void mcfriendExperience(int var1);
}

