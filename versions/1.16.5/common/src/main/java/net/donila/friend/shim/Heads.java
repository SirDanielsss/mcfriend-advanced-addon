package net.donila.friend.shim;

import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.face.Peeper;
import net.minecraft.entity.mob.MobEntity;

/**
 * 1.16.5: MobEntity.getMaxHeadRotation() отсутствует (появился позже).
 * Мод-сущности несут свой метод; для произвольного MobEntity — дефолт 75.
 */
public final class Heads {
    private Heads() {}

    public static int maxHeadRotation(MobEntity e) {
        if (e instanceof Peeper) {
            return ((Peeper)e).getMaxHeadRotation();
        }
        if (e instanceof WalkerEntity) {
            return ((WalkerEntity)e).getMaxHeadRotation();
        }
        return 75;
    }
}