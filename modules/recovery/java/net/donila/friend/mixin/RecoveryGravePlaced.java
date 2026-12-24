package net.donila.friend.mixin;

import net.donila.friend.module.recovery.RecoveryModule;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "de.maxhenkel.gravestone.tileentity.GraveStoneTileEntity", remap = false)
public abstract class RecoveryGravePlaced {
    @Inject(method = "setDeath", at = @At("RETURN"), remap = false, require = 0)
    private void mcfriend$rememberGrave(CallbackInfo callback) {
        RecoveryModule.gravePlaced((BlockEntity) (Object) this);
    }
}
