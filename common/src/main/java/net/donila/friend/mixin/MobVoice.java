package net.donila.friend.mixin;

import net.donila.friend.task.Enemies;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class MobVoice implements Enemies.Voice {
    @Unique
    private long mcfriend$sounded = Long.MIN_VALUE;

    @Shadow
    protected abstract SoundEvent getAmbientSound();

    @Inject(method = "playAmbientSound", at = @At("HEAD"))
    private void mcfriend$alongGaveVoice(CallbackInfo info) {
        Mob self = (Mob)(Object)this;
        if (!self.level().isClientSide && !self.isSilent() && this.getAmbientSound() != null) {
            this.mcfriend$sounded = self.level().getGameTime();
        }
    }

    @Inject(method = "playHurtSound", at = @At("HEAD"))
    private void mcfriend$shouted(DamageSource fromWhere, CallbackInfo info) {
        Mob self = (Mob)(Object)this;
        if (!self.level().isClientSide && !self.isSilent()) {
            this.mcfriend$sounded = self.level().getGameTime();
        }
    }

    @Override
    public long mcfriend$sounded() {
        return this.mcfriend$sounded;
    }
}
