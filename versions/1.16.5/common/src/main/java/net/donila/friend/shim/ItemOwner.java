package net.donila.friend.shim;

import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

/**
 * 1.16.5: ItemEntity.getOwner()/getThrower() возвращают UUID, а не Entity (как в 1.21).
 * Мод-логика «кто бросил предмет» сохраняется: разрешаем UUID бросившего в сущность.
 */
public final class ItemOwner {
    private ItemOwner() {}

    public static Entity of(ItemEntity item) {
        UUID uuid = item.getThrower();
        if (uuid == null) {
            return null;
        }
        World world = item.getEntityWorld();
        if (world instanceof ServerWorld) {
            return ((ServerWorld)world).getEntity(uuid);
        }
        return null;
    }
}