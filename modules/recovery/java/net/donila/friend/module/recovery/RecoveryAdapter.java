package net.donila.friend.module.recovery;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.minecraft.world.item.ItemStack;

final class RecoveryAdapter {
    static final String GRAVE = "de.maxhenkel.gravestone.tileentity.GraveStoneTileEntity";
    static final String CORPSE = "de.maxhenkel.corpse.entities.CorpseEntity";

    private final String id;
    private final Class<?> targetType;
    private final Method getDeath;
    private final Method deathId;
    private final Method owner;
    private final Method corpseOwner;
    private final List<Method> itemLists;
    private final Method equipment;
    private final Method updateEquipment;
    private boolean failed;

    RecoveryAdapter(String id) throws ReflectiveOperationException {
        this.id = id;
        boolean corpse = id.equals("corpse");
        targetType = Class.forName(corpse ? CORPSE : GRAVE, false, RecoveryAdapter.class.getClassLoader());
        getDeath = targetType.getMethod("getDeath");
        Class<?> death = getDeath.getReturnType();
        deathId = death.getMethod("getId");
        owner = death.getMethod("getPlayerUUID");
        corpseOwner = corpse ? targetType.getMethod("getCorpseUUID") : null;
        itemLists = corpse ? List.of(death.getMethod("getMainInventory"), death.getMethod("getArmorInventory"),
            death.getMethod("getOffHandInventory"), death.getMethod("getAdditionalItems")) : List.of();
        equipment = corpse ? death.getMethod("getEquipment") : null;
        updateEquipment = corpse ? targetType.getMethod("setEquipment", equipment.getReturnType()) : null;
    }

    record Identity(UUID owner, UUID death) {}

    boolean available() {
        return !failed;
    }

    Identity identify(Object target) {
        if (failed || !targetType.isInstance(target)) return null;
        try {
            Object death = getDeath.invoke(target);
            if (death == null) return null;
            UUID player = (UUID) owner.invoke(death);
            UUID identity = (UUID) deathId.invoke(death);
            if (player == null || identity == null) return null;
            if (corpseOwner != null && !Optional.of(player).equals(corpseOwner.invoke(target))) return null;
            return new Identity(player, identity);
        } catch (ReflectiveOperationException | ClassCastException failure) {
            fail(failure);
            return null;
        }
    }

    List<List<ItemStack>> contents(Object corpse) throws ReflectiveOperationException {
        Object death = getDeath.invoke(corpse);
        return List.of(items(death, itemLists.get(0)), items(death, itemLists.get(1)),
            items(death, itemLists.get(2)), items(death, itemLists.get(3)));
    }

    @SuppressWarnings("unchecked")
    private static List<ItemStack> items(Object death, Method accessor) throws ReflectiveOperationException {
        return (List<ItemStack>) accessor.invoke(death);
    }

    void updateEquipment(Object corpse) throws ReflectiveOperationException {
        updateEquipment.invoke(corpse, equipment.invoke(getDeath.invoke(corpse)));
    }

    void fail(Exception failure) {
        if (failed) return;
        failed = true;
        McFriend.LOGGER.warn("Could not read the {} recovery target", id, failure);
    }
}
