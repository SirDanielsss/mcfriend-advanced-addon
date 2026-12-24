package net.donila.friend.platform;

import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemGroup;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.tag.Tag;
import net.minecraft.util.Identifier;

/** Loader-side registrations the shared code needs (1.16.5 / yarn). */
public interface Registry {

    <T> T register(net.minecraft.util.registry.Registry<T> registry, Identifier id, T value);

    void entityAttributes(EntityType<? extends LivingEntity> type, Supplier<DefaultAttributeContainer.Builder> attributes);

    void creativeTab(ItemGroup tab, TabEntries callback);

    @FunctionalInterface
    interface TabEntries {
        void modify(Consumer<ItemConvertible> sink);
    }

    Tag<Block> conventionalOres();

    /** Register a simple screen handler type (1.16.5 vanilla keeps this loader-side). */
    <T extends ScreenHandler> ScreenHandlerType<T> screenHandler(Identifier id, SimpleFactory<T> factory);

    @FunctionalInterface
    interface SimpleFactory<T extends ScreenHandler> {
        T create(int syncId, PlayerInventory inventory);
    }
}