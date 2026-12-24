/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.mixin;

import net.donila.friend.perception.Weather;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={Biome.class})
public abstract class BiomeForced {
    @Inject(method={"getPrecipitation"}, at={@At(value="HEAD")}, cancellable=true)
    private void mcfriendWhichPrecipitation(CallbackInfoReturnable<Biome.Precipitation> cir) {
        Biome.Precipitation imposed = Weather.imposed;
        if (imposed != null) {
            cir.setReturnValue(imposed);
        }
    }
}

