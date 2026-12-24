package net.donila.friend.forge;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;
import net.donila.friend.platform.Registry;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.tags.ITag;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;

/** Forge loader-side registrations (1.16.5, MCP names). */
public final class ForgeRegistry implements Registry {

    /** Singleton so the mod constructor can subscribe it to the mod event bus. */
    public static final ForgeRegistry INSTANCE = new ForgeRegistry();

    public static final DeferredRegister<ContainerType<?>> CONTAINERS =
            DeferredRegister.create(ForgeRegistries.CONTAINERS, McFriendForge.MOD_ID);

    private static final Map<EntityType<? extends LivingEntity>, Supplier<AttributeModifierMap.MutableAttribute>> ATTRIBUTES =
            new HashMap<>();
    private static final Map<ItemGroup, List<TabEntries>> TABS = new HashMap<>();
    private static final ITag<Block> ORES = ITag.fromSet(new HashSet<>(Arrays.asList(
            Blocks.COAL_ORE, Blocks.IRON_ORE, Blocks.GOLD_ORE, Blocks.REDSTONE_ORE, Blocks.LAPIS_ORE,
            Blocks.DIAMOND_ORE, Blocks.EMERALD_ORE, Blocks.NETHER_QUARTZ_ORE, Blocks.NETHER_GOLD_ORE,
            Blocks.ANCIENT_DEBRIS)));

    /** Called from the item-group mixin to append the shared tab entries. */
    public static void appendTab(ItemGroup group, List<ItemStack> stacks) {
        List<TabEntries> callbacks = TABS.get(group);
        if (callbacks == null) {
            return;
        }
        for (TabEntries callback : callbacks) {
            callback.modify(item -> stacks.add(new ItemStack(item)));
        }
    }

    /** Vanilla registry -> deferred register, created on first use and hooked to the mod bus. */
    private final Map<net.minecraft.util.registry.Registry<?>, DeferredRegister<?>> deferred =
            new IdentityHashMap<>();

    /** Vanilla registry -> the Forge registry that wraps it. */
    private static final Map<net.minecraft.util.registry.Registry<?>, IForgeRegistry<?>> FORGE =
            new IdentityHashMap<>();

    static {
        link(net.minecraft.util.registry.Registry.ENTITY_TYPE, ForgeRegistries.ENTITIES);
        link(net.minecraft.util.registry.Registry.ITEM, ForgeRegistries.ITEMS);
        link(net.minecraft.util.registry.Registry.BLOCK, ForgeRegistries.BLOCKS);
        link(net.minecraft.util.registry.Registry.SOUND_EVENT, ForgeRegistries.SOUND_EVENTS);
        link(net.minecraft.util.registry.Registry.ATTRIBUTE, ForgeRegistries.ATTRIBUTES);
        link(net.minecraft.util.registry.Registry.PARTICLE_TYPE, ForgeRegistries.PARTICLE_TYPES);
    }

    private static void link(net.minecraft.util.registry.Registry<?> vanilla, IForgeRegistry<?> forge) {
        FORGE.put(vanilla, forge);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <T> void registerRaw(DeferredRegister<?> holder, String name, T value) {
        ((DeferredRegister) holder).register(name, () -> value);
    }

    /**
     * Forge locks its registries before common setup, so nothing may be registered directly.
     * Values go through a DeferredRegister, which Forge applies on the matching registry event.
     */
    @Override
    public <T> T register(net.minecraft.util.registry.Registry<T> registry, ResourceLocation id, T value) {
        IForgeRegistry<?> forgeRegistry = FORGE.get(registry);
        if (forgeRegistry == null) {
            throw new IllegalStateException("mcfriend: no Forge registry for " + registry);
        }
        DeferredRegister<?> holder = deferred.get(registry);
        if (holder == null) {
            holder = DeferredRegister.create(forgeRegistry, McFriendForge.MOD_ID);
            holder.register(FMLJavaModLoadingContext.get().getModEventBus());
            deferred.put(registry, holder);
        }
        registerRaw(holder, id.getPath(), value);
        return value;
    }

    @Override
    public void entityAttributes(EntityType<? extends LivingEntity> type,
                                 Supplier<AttributeModifierMap.MutableAttribute> attributes) {
        ATTRIBUTES.put(type, attributes);
    }

    @Override
    public void creativeTab(ItemGroup tab, TabEntries callback) {
        TABS.computeIfAbsent(tab, key -> new CopyOnWriteArrayList<>()).add(callback);
    }

    @Override
    public ITag<Block> conventionalOres() {
        return ORES;
    }

    @Override
    public <T extends Container> ContainerType<T> screenHandler(ResourceLocation id, SimpleFactory<T> factory) {
        ContainerType<T> type = new ContainerType<>(factory::create);
        CONTAINERS.register(id.getPath(), () -> type);
        return type;
    }

    /** Mod-bus listener: builds the collected attribute suppliers once registry events ran. */
    @SubscribeEvent
    public void onEntityAttributes(EntityAttributeCreationEvent event) {
        for (Map.Entry<EntityType<? extends LivingEntity>,
                Supplier<AttributeModifierMap.MutableAttribute>> entry : ATTRIBUTES.entrySet()) {
            event.put(entry.getKey(), entry.getValue().get().build());
        }
    }
}
