package net.donila.friend.mixin;

import net.donila.friend.home.NightSkip;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 1.16.5: SleepManager (1.17+) нет — ночной скип считается в ServerWorld.updateSleepingPlayers. */
@Mixin(ServerWorld.class)
public abstract class SkipNightWithBorya {

    @Shadow
    private boolean allPlayersSleeping;

    @Inject(method = "updateSleepingPlayers", at = @At("RETURN"))
    private void mcfriendAndBoryaSleep(CallbackInfo ci) {
        if (this.allPlayersSleeping) {
            this.allPlayersSleeping = NightSkip.may((ServerWorld) (Object) this);
        }
    }
}