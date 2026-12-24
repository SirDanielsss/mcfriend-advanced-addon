package net.donila.friend.client.mixin;

import net.donila.friend.platform.ClientOnly;

import net.donila.friend.client.okno.WorldCopy;
import net.donila.friend.client.okno.BoryaWindowScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@ClientOnly
@Mixin(Particle.class)
public abstract class ParticleLightFromWindow {
    @Shadow
    protected double x;
    @Shadow
    protected double y;
    @Shadow
    protected double z;
    @Shadow
    @Final
    protected ClientLevel level;

    @Inject(method = "getLightColor", at = @At("HEAD"), cancellable = true)
    private void mcfriend$lightNWindow(float share2, CallbackInfoReturnable<Integer> answer) {
        if (Minecraft.getInstance().screen instanceof BoryaWindowScreen) {
            BlockPos where = BlockPos.containing(this.x, this.y, this.z);
            if (!this.level.hasChunkAt(where) && WorldCopy.HE.exists(where)) {
                answer.setReturnValue(LevelRenderer.getLightColor(WorldCopy.HE, where));
            }
        }
    }
}
