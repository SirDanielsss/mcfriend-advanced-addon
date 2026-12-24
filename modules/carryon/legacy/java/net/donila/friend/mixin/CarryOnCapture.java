package net.donila.friend.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import net.donila.friend.module.carryon.CarryOnModule;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "tschipp.carryon.common.item.ItemCarryonEntity", remap = false)
public abstract class CarryOnCapture {
    @Inject(method = "storeEntityData", at = @At("RETURN"), remap = false)
    private static void mcfriend$capture(Entity entity, World world, ItemStack stack, CallbackInfoReturnable<Boolean> result) {
        if (entity instanceof BoryaEntity && result.getReturnValue() && stack.getTag() != null) {
            CarryOnModule.markCarried(stack.getTag().getCompound("entityData"), (BoryaEntity) entity);
        }
    }
}
