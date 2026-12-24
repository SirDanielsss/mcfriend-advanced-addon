package net.donila.friend.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.donila.friend.module.FriendModules;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

@Pseudo
@Mixin(targets = "tschipp.carryon.common.carry.PickupHandler", remap = false)
public abstract class CarryOnPickup {
    @Inject(method = "tryPickupEntity", at = @At("HEAD"), cancellable = true, remap = false)
    private static void mcfriend$owner(ServerPlayer player, Entity target, java.util.function.Function<Entity, Boolean> callback, CallbackInfoReturnable<Boolean> result) {
        if (target instanceof BoryaEntity && !FriendModules.canPickUp((BoryaEntity) target, player.getUUID())) {
            result.setReturnValue(false);
        }
    }
}
