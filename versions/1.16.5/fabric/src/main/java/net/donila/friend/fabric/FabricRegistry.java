package net.donila.friend.fabric;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.collection.DefaultedList;
import net.donila.friend.platform.Registry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.screenhandler.v1.ScreenHandlerRegistry;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.item.ItemGroup;
import net.minecraft.tag.Tag;
import net.minecraft.util.Identifier;

/** Fabric loader-side registrations (1.16.5). */
public final class FabricRegistry implements Registry {

    // 1.16.5 Fabric API 0.42 lacks ItemGroupEvents / ConventionalBlockTags — local equivalents.
    private static final Map<ItemGroup, List<TabEntries>> TAB_CALLBACKS = new ConcurrentHashMap<>();
    private static final Tag<Block> ORES = Tag.of(new HashSet<>(Arrays.asList(
            Blocks.COAL_ORE, Blocks.IRON_ORE, Blocks.GOLD_ORE, Blocks.REDSTONE_ORE, Blocks.LAPIS_ORE,
            Blocks.DIAMOND_ORE, Blocks.EMERALD_ORE, Blocks.NETHER_QUARTZ_ORE, Blocks.NETHER_GOLD_ORE, Blocks.ANCIENT_DEBRIS)));

    public static void fireTab(ItemGroup group, DefaultedList<ItemStack> stacks) {
        List<TabEntries> callbacks = TAB_CALLBACKS.get(group);
        if (callbacks == null) return;
        for (TabEntries callback : callbacks) {
            callback.modify(item -> stacks.add(new ItemStack(item)));
        }
    }

    @Override
    public <T> T register(net.minecraft.util.registry.Registry<T> registry, Identifier id, T value) {
        return net.minecraft.util.registry.Registry.register(registry, id, value);
    }

    @Override
    public void entityAttributes(EntityType<? extends LivingEntity> type, Supplier<DefaultAttributeContainer.Builder> attributes) {
        FabricDefaultAttributeRegistry.register(type, attributes.get());
    }

    @Override
    public void creativeTab(ItemGroup tab, TabEntries callback) {
        TAB_CALLBACKS.computeIfAbsent(tab, k -> new CopyOnWriteArrayList<>()).add(callback);
    }

    @Override
    public Tag<Block> conventionalOres() {
        return ORES;
    }

    @Override
    public <T extends net.minecraft.screen.ScreenHandler> net.minecraft.screen.ScreenHandlerType<T> screenHandler(Identifier id, SimpleFactory<T> factory) {
        return ScreenHandlerRegistry.registerSimple(id, factory::create);
    }
}