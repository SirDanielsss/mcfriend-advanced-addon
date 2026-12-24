package net.minecraft.world.event.listener;
import net.minecraft.world.event.GameEvent;

import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

/**
 * 1.16.5 compatibility shim for the 1.17+ game event listener API.
 */
public interface GameEventListener {
    default boolean listen(ServerWorld world, RegistryEntry<GameEvent> event, GameEvent.Emitter emitter, Vec3d emitterPos) {
        return false;
    }

    default void onGameEvent(RegistryEntry<GameEvent> event, Vec3d emitterPos) {
        this.listen(null, event, GameEvent.Emitter.of((net.minecraft.entity.Entity)null), emitterPos);
    }
}
