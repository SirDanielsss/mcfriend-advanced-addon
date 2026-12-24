package net.donila.friend.mixin;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.module.SecurityCraftProtection;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
abstract class SecurityCraftBreakGuard {
    @Inject(method = "destroyBlock(Lnet/minecraft/core/BlockPos;ZLnet/minecraft/world/entity/Entity;I)Z",
        at = @At("HEAD"), cancellable = true)
    private void mcfriend$protectSecurityCraftBlock(BlockPos pos, boolean drops, Entity breaker, int depth,
                                                    CallbackInfoReturnable<Boolean> callback) {
        if (!(breaker instanceof BoryaEntity) || !SecurityCraftProtection.active()) return;
        Level world = (Level) (Object) this;
        if (SecurityCraftProtection.protectedObject(world.getBlockState(pos).getBlock())
                || SecurityCraftProtection.protectedObject(world.getBlockEntity(pos))) {
            callback.setReturnValue(false);
        }
    }
}
