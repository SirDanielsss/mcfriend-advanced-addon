package net.donila.friend.forge.mixin;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.forge.TaczBoryaAmmoSlots;
import net.donila.friend.task.TaczCombat;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class TaczAmmoCapability {
    @Inject(method = "getCapability", at = @At("HEAD"), cancellable = true, remap = false)
    private <T> void mcfriend$ammoInventory(Capability<T> capability, Direction face,
                                           CallbackInfoReturnable<LazyOptional<T>> result) {
        if (face == null && capability == ForgeCapabilities.ITEM_HANDLER
            && (Object) this instanceof BoryaEntity borya && TaczCombat.exposesAmmo(borya)) {
            result.setReturnValue(LazyOptional.of(() -> new TaczBoryaAmmoSlots(borya)).cast());
        }
    }
}

