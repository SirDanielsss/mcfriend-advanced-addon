package net.donila.friend.task;

import java.lang.reflect.Method;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

final class Ae2Storage {
    private final Class<?> actionHost;
    private final Method nodeForHost;
    private final Method isActive;
    private final Method gridForNode;
    private final Method storageService;
    private final Method energyService;
    private final Method inventory;
    private final Method playerAction;
    private final Method itemKey;
    private final Method insert;
    private final Method extract;

    Ae2Storage() throws ReflectiveOperationException {
        Class<?> node = type("networking.IGridNode");
        Class<?> grid = type("networking.IGrid");
        Class<?> source = type("networking.security.IActionSource");
        Class<?> helper = type("storage.StorageHelper");
        Class<?> energy = type("networking.energy.IEnergySource");
        Class<?> storage = type("storage.MEStorage");
        Class<?> key = type("stacks.AEKey");
        actionHost = type("networking.security.IActionHost");
        nodeForHost = actionHost.getMethod("getActionableNode");
        isActive = node.getMethod("isActive");
        gridForNode = node.getMethod("getGrid");
        storageService = grid.getMethod("getStorageService");
        energyService = grid.getMethod("getEnergyService");
        inventory = type("networking.storage.IStorageService").getMethod("getInventory");
        playerAction = source.getMethod("ofPlayer", Player.class, actionHost);
        itemKey = type("stacks.AEItemKey").getMethod("of", ItemStack.class);
        insert = helper.getMethod("poweredInsert", energy, storage, key, long.class, source);
        extract = helper.getMethod("poweredExtraction", energy, storage, key, long.class, source);
    }

    private static Class<?> type(String suffix) throws ClassNotFoundException {
        return Class.forName("appeng.api." + suffix);
    }

    Port port(BlockEntity host, Player player) throws ReflectiveOperationException {
        if (!actionHost.isInstance(host)) return null;
        Object node = nodeForHost.invoke(host);
        if (node == null || !Boolean.TRUE.equals(isActive.invoke(node))) return null;
        Object grid = gridForNode.invoke(node);
        return new Port(energyService.invoke(grid), inventory.invoke(storageService.invoke(grid)),
            playerAction.invoke(null, player, host));
    }

    int transfer(Port port, ItemStack stack, int count, boolean depositing) throws ReflectiveOperationException {
        Object key = itemKey.invoke(null, stack);
        if (key == null) return 0;
        Method transfer = depositing ? insert : extract;
        return Math.toIntExact((long) transfer.invoke(null, port.energy(), port.storage(), key, (long) count, port.source()));
    }

    record Port(Object energy, Object storage, Object source) {}
}
