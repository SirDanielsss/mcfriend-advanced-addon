package net.donila.friend.mixin;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ThrownPotion.class)
public abstract class SplashPotionReaction {
    @Redirect(method = "applySplash", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean mcfriend$lasting(LivingEntity target, MobEffectInstance effect, Entity source) {
        boolean applied = target.addEffect(effect, source);
        if (applied && target instanceof BoryaEntity && ((ThrownPotion) (Object) this).getOwner() instanceof Player) {
            ((BoryaEntity) target).reactToPotion(effect.getEffect().value());
        }
        return applied;
    }

    @Redirect(method = "applySplash", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/effect/MobEffect;applyInstantenousEffect(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/LivingEntity;ID)V"))
    private void mcfriend$instant(MobEffect effect, Entity source, Entity owner, LivingEntity target, int amplifier, double strength) {
        effect.applyInstantenousEffect(source, owner, target, amplifier, strength);
        if (target instanceof BoryaEntity && owner instanceof Player) {
            ((BoryaEntity) target).reactToPotion(effect);
        }
    }
}
