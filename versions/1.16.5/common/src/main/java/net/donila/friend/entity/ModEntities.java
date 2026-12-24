/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;
import net.donila.friend.platform.Platform;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.FriendEntity;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.Identifier;

public class ModEntities {
    public static final EntityType<FriendEntity> FRIEND = (EntityType)Platform.get().registry().register((Registry)Registry.ENTITY_TYPE, (Identifier)McFriend.id("friend"), EntityType.Builder.create(FriendEntity::new, (SpawnGroup)SpawnGroup.CREATURE).setDimensions(0.6f, 1.8f).build("friend"));
    public static final EntityType<WalkerEntity> WALKER = (EntityType)Platform.get().registry().register((Registry)Registry.ENTITY_TYPE, (Identifier)McFriend.id("walker"), EntityType.Builder.create(WalkerEntity::new, (SpawnGroup)SpawnGroup.CREATURE).setDimensions(0.6f, 1.8f).build("walker"));
    public static final EntityType<BoryaEntity> BORYA = (EntityType)Platform.get().registry().register((Registry)Registry.ENTITY_TYPE, (Identifier)McFriend.id("borya"), EntityType.Builder.create(BoryaEntity::new, (SpawnGroup)SpawnGroup.CREATURE).setDimensions(0.6f, 1.8f).maxTrackingRange(10).build("borya"));

    public static void register() {
        Platform.get().registry().entityAttributes(FRIEND, () -> FriendEntity.createAttributes());
        Platform.get().registry().entityAttributes(WALKER, () -> WalkerEntity.createAttributes());
        Platform.get().registry().entityAttributes(BORYA, () -> WalkerEntity.createAttributes());
    }
}

