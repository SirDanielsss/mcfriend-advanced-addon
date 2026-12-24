package net.donila.friend.mixin;

import net.donila.friend.okno.WindowParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
public abstract class ServerLevelToWindow {
    @Inject(method = "sendParticles(Lnet/minecraft/core/particles/ParticleOptions;DDDIDDDD)I", at = @At("HEAD"))
    private void mcfriend$particleWindow(
        ParticleOptions what, double x, double y, double z, int howMany, double dx, double dy, double dz, double speed, CallbackInfoReturnable<Integer> answer
    ) {
        WindowParticles.particle((ServerLevel)(Object)this, what, x, y, z, howMany, dx, dy, dz, speed);
    }

    @Inject(method = "levelEvent", at = @At("HEAD"))
    private void mcfriend$eventWindow(@Nullable Player who2, int kind, BlockPos where, int data, CallbackInfo answer) {
        WindowParticles.event((ServerLevel)(Object)this, kind, where, data);
    }
}
