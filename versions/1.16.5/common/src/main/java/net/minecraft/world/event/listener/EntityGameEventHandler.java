package net.minecraft.world.event.listener;

import java.util.function.BiConsumer;
import net.minecraft.server.world.ServerWorld;

/**
 * 1.16.5 compatibility shim for the 1.17+ entity game event handler.
 */
public class EntityGameEventHandler<T extends GameEventListener> {
    private final T listener;

    public EntityGameEventHandler(T listener) {
        this.listener = listener;
    }

    public T getEventListener() {
        return this.listener;
    }

    public void handle(ServerWorld world, Object event, Object emitter, Object pos) {
    }

    public void updateRegistration(BiConsumer<EntityGameEventHandler<?>, ServerWorld> callback) {
    }
}
