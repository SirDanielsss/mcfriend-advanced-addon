package net.donila.friend.mixin;

import net.minecraft.world.entity.ExperienceOrb;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ExperienceOrb.class)
public interface OrbAccess {
    @Accessor("value")
    @Mutable
    void mcfriend$experience(int var1);
}
