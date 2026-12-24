package net.donila.friend.mixin;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AreaEffectCloudEntity.class)
public abstract class CloudPotionReaction {
    @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;addStatusEffect(Lnet/minecraft/entity/effect/StatusEffectInstance;)Z"))
    private boolean mcfriend$lasting(LivingEntity target, StatusEffectInstance effect) {
        boolean applied = target.addStatusEffect(effect);
        if (applied && target instanceof BoryaEntity && ((AreaEffectCloudEntity) (Object) this).getOwner() instanceof PlayerEntity) {
            ((BoryaEntity) target).reactToPotion(effect.getEffectType());
        }
        return applied;
    }

    @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/effect/StatusEffect;applyInstantEffect(Lnet/minecraft/entity/Entity;Lnet/minecraft/entity/Entity;Lnet/minecraft/entity/LivingEntity;ID)V"))
    private void mcfriend$instant(StatusEffect effect, Entity source, Entity owner, LivingEntity target, int amplifier, double strength) {
        effect.applyInstantEffect(source, owner, target, amplifier, strength);
        if (target instanceof BoryaEntity && owner instanceof PlayerEntity) {
            ((BoryaEntity) target).reactToPotion(effect);
        }
    }
}
