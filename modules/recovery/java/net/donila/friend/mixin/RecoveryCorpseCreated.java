package net.donila.friend.mixin;

import net.donila.friend.module.recovery.RecoveryModule;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "de.maxhenkel.corpse.entities.CorpseEntity", remap = false)
public abstract class RecoveryCorpseCreated {
    @Inject(method = "createFromDeath", at = @At("RETURN"), remap = false, require = 0)
    private static void mcfriend$rememberCorpse(CallbackInfoReturnable<Entity> callback) {
        RecoveryModule.corpseCreated(callback.getReturnValue());
    }
}
