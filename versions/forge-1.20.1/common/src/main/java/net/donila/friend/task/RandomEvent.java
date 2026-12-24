package net.donila.friend.task;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * Per-entity randomness.
 *
 * <p>1.21 lets any entity hand out its own {@link RandomSource}; in 1.20.1 that lives on
 * {@link LivingEntity}, so the entity's own stream is used when there is one and the level's
 * stream otherwise. For mobs — the only callers — this is the very same stream as on 1.21.
 */
public final class RandomEvent {

    private RandomEvent() {
    }

    public static RandomSource by(Entity who) {
        return who instanceof LivingEntity alive ? alive.getRandom() : who.level().getRandom();
    }
}
