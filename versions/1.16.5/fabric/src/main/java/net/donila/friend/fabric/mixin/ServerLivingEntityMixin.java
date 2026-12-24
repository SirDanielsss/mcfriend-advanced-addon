package net.donila.friend.fabric.mixin;

import net.donila.friend.fabric.FabricEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 1.16.5 Fabric API 0.42 lacks ServerLivingEntityEvents — fire the SPI hooks from LivingEntity. */
@Mixin(LivingEntity.class)
public abstract class ServerLivingEntityMixin {

    @Inject(method = "damage", at = @At("RETURN"))
    private void mcfriend$afterDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!self.getEntityWorld().isClient) {
            FabricEvents.fireDamaged(self, source, amount, amount, !cir.getReturnValueZ());
        }
    }

    @Inject(method = "onDeath", at = @At("HEAD"))
    private void mcfriend$onDeath(DamageSource source, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!self.getEntityWorld().isClient) {
            FabricEvents.fireDeath(self, source);
        }
    }
}