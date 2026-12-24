package net.donila.friend.forge;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.donila.friend.platform.Registry;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.registries.RegisterEvent;

/**
 * Forge implementation of the loader-side registrations.
 *
 * <p>Forge freezes the vanilla registries before mods are constructed and opens them again only
 * for its register stage, so entries are queued here and replayed when Forge asks.
 */
public final class ForgeRegistry implements Registry {

    private static final Map<EntityType<? extends LivingEntity>, java.util.function.Supplier<AttributeSupplier.Builder>> ATTRIBUTES = new LinkedHashMap<>();
    private static final Map<ResourceKey<CreativeModeTab>, TabEntries> TABS = new LinkedHashMap<>();
    private static final List<Pending<?>> PENDING = new ArrayList<>();
    private static final Map<ResourceKey<?>, MappedRegistry<?>> OPENED = new LinkedHashMap<>();

    private record Pending<T>(net.minecraft.core.Registry<T> registry, ResourceLocation id, T value) {

        @SuppressWarnings({"unchecked", "rawtypes"})
        void apply(RegisterEvent event) {
            if (event.getRegistryKey().equals(registry.key())) {
                // The key type is a capture of "? extends Registry<T>", which the event cannot
                // bind to the value type on its own.
                event.register((ResourceKey) registry.key(), id, () -> value);
            }
        }
    }

    static void init(IEventBus modBus) {
        modBus.addListener((RegisterEvent event) -> {
            PENDING.forEach(pending -> pending.apply(event));

            // Entries are in place by now, so a registry opened for eager construction can be
            // closed again without leaving unregistered holders behind.
            MappedRegistry<?> opened = OPENED.remove(event.getRegistryKey());
            if (opened != null) {
                opened.freeze();
            }
        });

        modBus.addListener((EntityAttributeCreationEvent event) ->
                ATTRIBUTES.forEach((type, attributes) -> event.put(type, attributes.get().build())));

        modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            TabEntries callback = TABS.get(event.getTabKey());
            if (callback != null) {
                callback.modify(entry -> event.accept(() -> entry));
            }
        });

        // Safety net: every registry opened for eager construction has to end up frozen again,
        // even if Forge never fired its own register event for that registry.
        modBus.addListener((FMLLoadCompleteEvent event) -> {
            OPENED.values().forEach(MappedRegistry::freeze);
            OPENED.clear();
        });
    }

    /**
     * Forge freezes the vanilla registries before mods are constructed, but several vanilla
     * constructors ({@code EntityType}, {@code Item}) attach an intrusive holder to their registry,
     * and the shared code builds those objects eagerly. The affected registries are therefore
     * opened for the length of the shared init and closed once the entries have been replayed.
     */
    static void openRegistries() {
        open(BuiltInRegistries.ENTITY_TYPE);
        open(BuiltInRegistries.ATTRIBUTE);
        open(BuiltInRegistries.ITEM);
        open(BuiltInRegistries.MENU);
        open(BuiltInRegistries.SOUND_EVENT);
    }

    private static void open(net.minecraft.core.Registry<?> registry) {
        if (registry instanceof MappedRegistry<?> mapped) {
            mapped.unfreeze();
            OPENED.put(mapped.key(), mapped);
        }
    }

    @Override
    public <T> T register(net.minecraft.core.Registry<T> registry, ResourceLocation id, T value) {
        PENDING.add(new Pending<>(registry, id, value));
        return value;
    }

    @Override
    public void entityAttributes(EntityType<? extends LivingEntity> type, java.util.function.Supplier<AttributeSupplier.Builder> attributes) {
        ATTRIBUTES.put(type, attributes);
    }

    @Override
    public void creativeTab(ResourceKey<CreativeModeTab> tab, TabEntries callback) {
        TABS.put(tab, callback);
    }

    @Override
    public TagKey<Block> conventionalOres() {
        return Tags.Blocks.ORES;
    }
}
