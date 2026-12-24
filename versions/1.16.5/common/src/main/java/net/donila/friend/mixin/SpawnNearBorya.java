/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.mixin;

import net.donila.friend.entity.HostilesAroundBorya;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.SpawnHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value={SpawnHelper.class})
public abstract class SpawnNearBorya {
    @Redirect(method={"spawnEntitiesInChunk(Lnet/minecraft/entity/SpawnGroup;Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/world/chunk/Chunk;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/world/SpawnHelper$Checker;Lnet/minecraft/world/SpawnHelper$Runner;)V"}, at=@At(value="INVOKE", target="Lnet/minecraft/entity/player/PlayerEntity;squaredDistanceTo(DDD)D"))
    private static double mcfriendAndToBorya(PlayerEntity player, double x, double y, double z) {
        return HostilesAroundBorya.nearest(player.squaredDistanceTo(x, y, z), player.getEntityWorld(), x, y, z);
    }
}

