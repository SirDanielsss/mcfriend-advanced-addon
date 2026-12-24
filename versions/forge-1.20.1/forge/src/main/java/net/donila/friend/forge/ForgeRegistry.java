package net.donila.friend.forge;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.donila.friend.platform.Registry;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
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
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegisterEvent;

/**
 * Forge implementation of the loader-side registrations.
 *
 * <p>Forge freezes the vanilla registries before mods are constructed and opens them again only
 * for its register stage, so entries are queued here and replayed when Forge asks.
 */
public final class ForgeRegistry implements Registry {

    private static final Map<EntityType<? extends LivingEntity>, Supplier<AttributeSupplier.Builder>> ATTRIBUTES = new LinkedHashMap<>();
    private static final Map<ResourceKey<CreativeModeTab>, TabEntries> TABS = new LinkedHashMap<>();
    private static final List<Pending<?>> PENDING = new ArrayList<>();

    private record Pending<T>(net.minecraft.core.Registry<T> registry, ResourceLocation id, T value) {

        void apply(RegisterEvent event) {
            if (!event.getRegistryKey().equals(registry.key())) {
                return;
            }
            // The key type is a capture of "? extends Registry<T>", which the event cannot
            // bind to the value type on its own.
            register(event);
        }

        @SuppressWarnings({"unchecked", "rawtypes"})
        private void register(RegisterEvent event) {
            event.register((ResourceKey) registry.key(), id, () -> value);
        }
    }

    static void init(IEventBus modBus) {
        // Forge dispatches each registry event to every mod bus before freezing its registries.
        // Replaying on our bus must leave the registry writable for mods that load after us.
        modBus.addListener(EventPriority.LOWEST, (RegisterEvent event) ->
                PENDING.forEach(pending -> pending.apply(event)));

        modBus.addListener((EntityAttributeCreationEvent event) ->
                ATTRIBUTES.forEach((type, attributes) -> event.put(type, attributes.get().build())));

        modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            TabEntries callback = TABS.get(event.getTabKey());
            if (callback != null) {
                callback.modify(entry -> event.accept(() -> entry));
            }
        });
    }

    /**
     * Forge freezes the vanilla registries before mods are constructed, but several vanilla
     * constructors ({@code EntityType}, {@code Item}) attach an intrusive holder to their registry,
     * and the shared code builds those objects eagerly. The affected registries are therefore
     * opened before shared init. Forge freezes them at its normal lifecycle stage.
     */
    // BuiltInRegistries is deprecated for adding entries; reading the registry object is the only
    // way to reach the instance the vanilla constructors hold, so the warning is unavoidable.
    @SuppressWarnings("deprecation")
    static void openRegistries() {
        open(BuiltInRegistries.ENTITY_TYPE);
        open(BuiltInRegistries.ATTRIBUTE);
        open(BuiltInRegistries.ITEM);
        open(BuiltInRegistries.MENU);
        open(BuiltInRegistries.SOUND_EVENT);
    }

    // Eager construction needs the vanilla registry open before Forge's registration stage.
    @SuppressWarnings("deprecation")
    private static void open(net.minecraft.core.Registry<?> registry) {
        if (registry instanceof MappedRegistry<?> mapped) {
            mapped.unfreeze();
        }
    }

    @Override
    public <T> T register(net.minecraft.core.Registry<T> registry, ResourceLocation id, T value) {
        PENDING.add(new Pending<>(registry, id, value));
        return value;
    }

    @Override
    public void entityAttributes(EntityType<? extends LivingEntity> type, Supplier<AttributeSupplier.Builder> attributes) {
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
