package net.donila.friend.neoforge;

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
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * NeoForge-реализация регистраций на стороне загрузчика.
 *
 * <p>NeoForge замораживает ванильные реестры раньше, чем создаёт моды, и открывает их снова
 * только на свою стадию регистрации, поэтому записи копятся здесь и проигрываются на
 * {@link RegisterEvent}.
 */
public final class NeoRegistry implements Registry {

    private static final Map<EntityType<? extends LivingEntity>, Supplier<AttributeSupplier.Builder>> ATTRIBUTES = new LinkedHashMap<>();
    private static final Map<ResourceKey<CreativeModeTab>, TabEntries> TABS = new LinkedHashMap<>();
    private static final List<Pending<?>> PENDING = new ArrayList<>();

    private record Pending<T>(net.minecraft.core.Registry<T> registry, ResourceLocation id, T value) {

        @SuppressWarnings({"unchecked", "rawtypes"})
        void apply(RegisterEvent event) {
            if (event.getRegistryKey().equals(registry.key())) {
                // Тип ключа — это capture от "? extends Registry<T>", который событие само к типу значения
                // привязать не может.
                event.register((ResourceKey) registry.key(), id, () -> value);
            }
        }
    }

    static void init(IEventBus modBus) {
        modBus.addListener((RegisterEvent event) -> PENDING.forEach(pending -> pending.apply(event)));

        modBus.addListener((EntityAttributeCreationEvent event) ->
                ATTRIBUTES.forEach((type, attributes) -> event.put(type, attributes.get().build())));

        modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            TabEntries callback = TABS.get(event.getTabKey());
            if (callback != null) {
                // У NeoForge событие само является приёмником значений вкладки (CreativeModeTab.Output),
                // поставщика, как в Forge, у него нет.
                callback.modify(entry -> event.accept(entry));
            }
        });
    }

    /**
     * Ванильные реестры заморожены уже к конструктору мода: их морозит Bootstrap, а NeoForge
     * размораживает обратно лишь после создания всех модов, перед собственным RegisterEvent.
     * Общий код строит {@code EntityType} и {@code Item} сразу, а их конструкторы вешают на реестр
     * intrusive holder — на замороженном реестре это IllegalStateException. Поэтому нужные реестры
     * открываются на время общего init.
     *
     * <p>Обратно их закрывает сам NeoForge (GameData.freezeData) после стадии регистрации: ручная
     * заморозка здесь сломала бы регистрацию остальным модам и проверку нераспределённых holder'ов.
     */
    static void openRegistries() {
        open(BuiltInRegistries.ENTITY_TYPE);
        open(BuiltInRegistries.ATTRIBUTE);
        open(BuiltInRegistries.ITEM);
        open(BuiltInRegistries.MENU);
        open(BuiltInRegistries.SOUND_EVENT);
    }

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
