package net.donila.friend.fabric.mixin;

import net.donila.friend.fabric.FabricEvents;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 1.16.5 Fabric API 0.42 lacks ServerEntityEvents.ENTITY_UNLOAD — fire on server entity removal. */
@Mixin(Entity.class)
public abstract class EntityUnloadMixin {

    @Inject(method = "remove", at = @At("HEAD"))
    private void mcfriend$onRemove(CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (self.getEntityWorld() instanceof ServerWorld) {
            FabricEvents.fireUnload(self, (ServerWorld) self.getEntityWorld());
        }
    }
}