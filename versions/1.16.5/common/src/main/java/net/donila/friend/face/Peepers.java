/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.face;
import net.donila.friend.platform.Platform;

import net.donila.friend.McFriend;
import net.donila.friend.face.EyeWand;
import net.donila.friend.face.FacePanel;
import net.donila.friend.face.Peeper;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemGroup;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.RegistryKey;
import net.minecraft.util.Identifier;

public final class Peepers {
    public static final EntityType<Peeper> PEEPER = (EntityType)Platform.get().registry().register((Registry)Registry.ENTITY_TYPE, (Identifier)McFriend.id("lupoglazych"), EntityType.Builder.create(Peeper::new, (SpawnGroup)SpawnGroup.CREATURE).setDimensions(0.6f, 1.8f).build("lupoglazych"));
    public static final Item GAZE = (Item)Platform.get().registry().register((Registry)Registry.ITEM, (Identifier)McFriend.id("gaze"), (new EyeWand(new Item.Settings().maxCount(1))));
    private static final ItemGroup TOOLS = ItemGroup.TOOLS;

    private Peepers() {
    }

    public static void register() {
        Platform.get().registry().entityAttributes(PEEPER, () -> Peeper.createAttributes());
        Platform.get().registry().creativeTab(TOOLS, sink -> sink.accept(GAZE));
        FacePanel.start();
    }
}

