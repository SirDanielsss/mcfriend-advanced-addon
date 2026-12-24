package net.donila.friend.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.donila.friend.module.FriendModules;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.entity.Entity;

@Pseudo
@Mixin(targets = "tschipp.carryon.common.handler.PickupHandler", remap = false)
public abstract class CarryOnPickup {
    @Inject(method = "canPlayerPickUpEntity", at = @At("HEAD"), cancellable = true, remap = false)
    private static void mcfriend$owner(ServerPlayerEntity player, Entity target, CallbackInfoReturnable<Boolean> result) {
        if (target instanceof BoryaEntity && !FriendModules.canPickUp((BoryaEntity) target, player.getUuid())) {
            result.setReturnValue(false);
        }
    }
}
