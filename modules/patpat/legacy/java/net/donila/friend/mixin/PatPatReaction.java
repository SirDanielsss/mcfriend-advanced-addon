package net.donila.friend.mixin;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.module.patpat.PatPatModule;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = "net.lopymine.patpat.server.packet.PatPatServerPacketManager", remap = false)
public abstract class PatPatReaction {
    // PatPat has applied its allowlist and rate limit before resolving this entity.
    @ModifyVariable(method = "handlePacket", at = @At(value = "STORE", ordinal = 0), ordinal = 0, require = 0, remap = false)
    private static Entity mcfriend$onPat(Entity entity, ServerPlayerEntity player) {
        if (entity instanceof BoryaEntity) {
            BoryaEntity borya = (BoryaEntity) entity;
            player.getServer().execute(() -> PatPatModule.patted(borya, player));
        }
        return entity;
    }
}
