package net.donila.friend.platform;

import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

/**
 * Loader-side registrations the shared code needs.
 *
 * <p>Vanilla registration (items, blocks, entities) needs no loader help, but defaults such as
 * entity attributes and creative-tab contents are per-loader hooks, so they live here.
 */
public interface Registry {

    /**
     * Put a value into a vanilla registry.
     *
     * <p>Fabric registers straight away, Forge only accepts entries during its register stage,
     * so the loader decides when this actually happens. The value is returned as-is either way,
     * which lets callers keep it in a static field.
     */
    <T> T register(net.minecraft.core.Registry<T> registry, ResourceLocation id, T value);

    /** Default attributes for a mod entity. */
    void entityAttributes(EntityType<? extends LivingEntity> type, Supplier<AttributeSupplier.Builder> attributes);

    /** Add entries to a vanilla creative tab. */
    void creativeTab(ResourceKey<CreativeModeTab> tab, TabEntries callback);

    /**
     * Callback that receives a sink for creative-tab entries.
     *
     * <p>Shaped like the loaders' own hooks: the loader hands over the thing that accepts items,
     * so the shared code never names a loader-specific entry class.
     */
    @FunctionalInterface
    interface TabEntries {
        void modify(Consumer<ItemLike> sink);
    }

    /**
     * Tag holding the ores of the common convention.
     *
     * <p>The name of that tag is the one thing that genuinely differs between loaders, so the
     * shared code asks for it instead of hard-coding a namespace.
     */
    TagKey<Block> conventionalOres();
}
