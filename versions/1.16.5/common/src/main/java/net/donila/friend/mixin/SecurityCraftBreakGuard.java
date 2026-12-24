package net.donila.friend.mixin;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.module.SecurityCraftProtection;
import net.minecraft.util.math.BlockPos;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
abstract class SecurityCraftBreakGuard {
    @Inject(method = "breakBlock(Lnet/minecraft/util/math/BlockPos;ZLnet/minecraft/entity/Entity;I)Z",
        at = @At("HEAD"), cancellable = true)
    private void mcfriend$protectSecurityCraftBlock(BlockPos pos, boolean drops, Entity breaker, int depth,
                                                    CallbackInfoReturnable<Boolean> callback) {
        if (!(breaker instanceof BoryaEntity) || !SecurityCraftProtection.active()) return;
        World world = (World) (Object) this;
        if (SecurityCraftProtection.protectedObject(world.getBlockState(pos).getBlock())
                || SecurityCraftProtection.protectedObject(world.getBlockEntity(pos))) {
            callback.setReturnValue(false);
        }
    }
}
