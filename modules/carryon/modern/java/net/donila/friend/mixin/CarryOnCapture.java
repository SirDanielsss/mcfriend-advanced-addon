package net.donila.friend.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import net.donila.friend.module.carryon.CarryOnModule;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "tschipp.carryon.common.carry.CarryOnData", remap = false)
public abstract class CarryOnCapture {
    @Shadow(remap = false) private CompoundTag nbt;

    @Inject(method = "setEntity", at = @At("RETURN"), remap = false)
    private void mcfriend$capture(Entity entity, CallbackInfo ci) {
        if (entity instanceof BoryaEntity) CarryOnModule.markCarried(nbt.getCompound("entity"), (BoryaEntity) entity);
    }
}
