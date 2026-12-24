package net.donila.friend.mixin;

import net.donila.friend.perception.Weather;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.Precipitation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Biome.class)
public abstract class BiomeForced {
    @Inject(method = "hasPrecipitation", at = @At("HEAD"), cancellable = true)
    private void mcfriend$existsPrecipitation(CallbackInfoReturnable<Boolean> cir) {
        if (Weather.imposed != null) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getPrecipitationAt", at = @At("HEAD"), cancellable = true)
    private void mcfriend$whichPrecipitation(BlockPos pos, CallbackInfoReturnable<Precipitation> cir) {
        Precipitation imposed = Weather.imposed;
        if (imposed != null) {
            cir.setReturnValue(imposed);
        }
    }
}
