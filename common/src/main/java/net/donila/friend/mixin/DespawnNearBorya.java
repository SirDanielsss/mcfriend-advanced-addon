package net.donila.friend.mixin;

import net.donila.friend.entity.HostilesAroundBorya;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Mob.class)
public abstract class DespawnNearBorya {
    @Redirect(method = "checkDespawn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;distanceToSqr(Lnet/minecraft/world/entity/Entity;)D"))
    private double mcfriend$andToBorya(Entity player, Entity ya) {
        return HostilesAroundBorya.nearest(player.distanceToSqr(ya), ya.level(), ya.getX(), ya.getY(), ya.getZ());
    }
}
