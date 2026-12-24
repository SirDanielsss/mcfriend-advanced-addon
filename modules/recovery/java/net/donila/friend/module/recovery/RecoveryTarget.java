package net.donila.friend.module.recovery;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;

record RecoveryTarget(String provider, UUID owner, UUID death, ResourceLocation dimension, BlockPos pos,
                      UUID entity, boolean transferUsed) {
    RecoveryTarget used() {
        return new RecoveryTarget(provider, owner, death, dimension, pos, entity, true);
    }

    CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("provider", provider);
        tag.putUUID("owner", owner);
        tag.putUUID("death", death);
        tag.putString("dimension", dimension.toString());
        tag.putLong("pos", pos.asLong());
        if (entity != null) tag.putUUID("entity", entity);
        tag.putBoolean("transferUsed", transferUsed);
        return tag;
    }

    static Map<UUID, RecoveryTarget> loadAll(CompoundTag tag) {
        Map<UUID, RecoveryTarget> targets = new HashMap<>();
        for (var entry : tag.getList("targets", 10)) {
            if (!(entry instanceof CompoundTag saved) || !saved.hasUUID("owner") || !saved.hasUUID("death")) continue;
            String provider = saved.getString("provider");
            ResourceLocation dimension = ResourceLocation.tryParse(saved.getString("dimension"));
            if (dimension == null || (!provider.equals("corpse") && !provider.equals("gravestone"))) continue;
            UUID owner = saved.getUUID("owner");
            UUID entity = saved.hasUUID("entity") ? saved.getUUID("entity") : null;
            if (provider.equals("corpse") && entity == null) continue;
            targets.put(owner, new RecoveryTarget(provider, owner, saved.getUUID("death"), dimension,
                BlockPos.of(saved.getLong("pos")), entity, saved.getBoolean("transferUsed")));
        }
        return targets;
    }

    static CompoundTag saveAll(CompoundTag tag, Map<UUID, RecoveryTarget> targets) {
        ListTag entries = new ListTag();
        for (RecoveryTarget target : targets.values()) entries.add(target.save());
        tag.put("targets", entries);
        return tag;
    }
}
