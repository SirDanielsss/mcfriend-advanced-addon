package net.donila.friend.mixin;

import net.donila.friend.module.exposure.ExposureModule;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "io.github.mortuusars.exposure.world.item.camera.Shutter", remap = false)
public abstract class ExposureShutter {
    @Inject(method = "open", at = @At("HEAD"), require = 0, remap = false)
    private void mcfriend$photograph(@Coerce Object holder, ServerLevel level, ItemStack camera,
                                    @Coerce Object shutterSpeed, CallbackInfo callback) {
        ExposureModule.shutter(holder, level);
    }
}
