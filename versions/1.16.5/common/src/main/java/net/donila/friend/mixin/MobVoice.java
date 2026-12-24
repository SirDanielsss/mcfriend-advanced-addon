/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.mixin;

import net.donila.friend.task.Enemies;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.sound.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={MobEntity.class})
public abstract class MobVoice
implements Enemies.Voice {
    @Unique
    private long mcfriendSounded = Long.MIN_VALUE;

    @Shadow
    protected abstract SoundEvent getAmbientSound();

    @Inject(method={"playAmbientSound"}, at={@At(value="HEAD")})
    private void mcfriendAlongGaveVoice(CallbackInfo info) {
        MobEntity self = (MobEntity)(Object)this;
        if (!self.getEntityWorld().isClient && !self.isSilent() && this.getAmbientSound() != null) {
            this.mcfriendSounded = self.getEntityWorld().getTime();
        }
    }

    @Inject(method={"playHurtSound"}, at={@At(value="HEAD")})
    private void mcfriendShouted(DamageSource fromWhere, CallbackInfo info) {
        MobEntity self = (MobEntity)(Object)this;
        if (!self.getEntityWorld().isClient && !self.isSilent()) {
            this.mcfriendSounded = self.getEntityWorld().getTime();
        }
    }

    @Override
    public long mcfriendSounded() {
        return this.mcfriendSounded;
    }
}

