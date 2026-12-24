/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.mixin;

import net.donila.friend.entity.HostilesAroundBorya;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value={MobEntity.class})
public abstract class DespawnNearBorya {
    @Redirect(method={"checkDespawn"}, at=@At(value="INVOKE", target="Lnet/minecraft/entity/Entity;squaredDistanceTo(Lnet/minecraft/entity/Entity;)D"))
    private double mcfriendAndToBorya(Entity player, Entity ya) {
        return HostilesAroundBorya.nearest(player.squaredDistanceTo(ya), ya.getEntityWorld(), ya.getX(), ya.getY(), ya.getZ());
    }
}

