package net.donila.friend.module.recovery;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;

final class RecoveryVersion extends SavedData {
    final Map<UUID, RecoveryTarget> targets = new HashMap<>();

    static RecoveryVersion get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
            new Factory<>(RecoveryVersion::new, (tag, lookup) -> load(tag), null), "mcfriend_recovery");
    }

    private static RecoveryVersion load(CompoundTag tag) {
        RecoveryVersion data = new RecoveryVersion();
        data.targets.putAll(RecoveryTarget.loadAll(tag));
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider lookup) {
        return RecoveryTarget.saveAll(tag, targets);
    }

    static boolean sameStack(ItemStack first, ItemStack second) {
        return ItemStack.isSameItemSameComponents(first, second);
    }
}
