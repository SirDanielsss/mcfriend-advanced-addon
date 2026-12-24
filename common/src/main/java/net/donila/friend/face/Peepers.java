package net.donila.friend.face;

import net.donila.friend.platform.Platform;

import net.donila.friend.McFriend;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;

public final class Peepers {
    public static final EntityType<Peeper> PEEPER = (EntityType<Peeper>)Platform.get().registry().register(
        BuiltInRegistries.ENTITY_TYPE, McFriend.id("lupoglazych"), Builder.of(Peeper::new, MobCategory.CREATURE).sized(0.6F, 1.8F).build("lupoglazych")
    );
    public static final Item GAZE = (Item)Platform.get().registry().register(BuiltInRegistries.ITEM, McFriend.id("gaze"), new EyeWand(new Properties().stacksTo(1)));
    private static final ResourceKey<CreativeModeTab> TOOLS = ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.withDefaultNamespace("tools_and_utilities"));

    private Peepers() {
    }

    public static void register() {
        Platform.get().registry().entityAttributes(PEEPER, Peeper::createAttributes);
        Platform.get().registry().creativeTab(TOOLS, entries -> entries.accept(GAZE));
        FacePanel.start();
    }
}
