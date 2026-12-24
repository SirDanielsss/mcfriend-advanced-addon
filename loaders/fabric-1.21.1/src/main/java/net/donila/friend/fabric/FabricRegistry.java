package net.donila.friend.fabric;

import java.util.function.Consumer;
import net.donila.friend.platform.Registry;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

/** Fabric implementation of the registration hooks used by the shared code. */
public final class FabricRegistry implements Registry {

    @Override
    public <T> T register(net.minecraft.core.Registry<T> registry, ResourceLocation id, T value) {
        return net.minecraft.core.Registry.register(registry, id, value);
    }

    @Override
    public void entityAttributes(EntityType<? extends LivingEntity> type, java.util.function.Supplier<AttributeSupplier.Builder> attributes) {
        FabricDefaultAttributeRegistry.register(type, attributes.get());
    }

    @Override
    public void creativeTab(ResourceKey<CreativeModeTab> tab, TabEntries callback) {
        ItemGroupEvents.modifyEntriesEvent(tab).register(fabricEntries -> callback.modify(fabricEntries::accept));
    }

    @Override
    public TagKey<Block> conventionalOres() {
        return ConventionalBlockTags.ORES;
    }
}
