package net.donila.friend.entity;

import net.donila.friend.platform.Platform;

import net.donila.friend.McFriend;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.entity.MobCategory;

public class ModEntities {
    public static final EntityType<FriendEntity> FRIEND = (EntityType<FriendEntity>)Platform.get().registry().register(
        BuiltInRegistries.ENTITY_TYPE, McFriend.id("friend"), Builder.of(FriendEntity::new, MobCategory.CREATURE).sized(0.6F, 1.8F).build("friend")
    );
    public static final EntityType<WalkerEntity> WALKER = (EntityType<WalkerEntity>)Platform.get().registry().register(
        BuiltInRegistries.ENTITY_TYPE, McFriend.id("walker"), Builder.of(WalkerEntity::new, MobCategory.CREATURE).sized(0.6F, 1.8F).build("walker")
    );
    public static final EntityType<BoryaEntity> BORYA = (EntityType<BoryaEntity>)Platform.get().registry().register(
        BuiltInRegistries.ENTITY_TYPE,
        McFriend.id("borya"),
        Builder.of(BoryaEntity::new, MobCategory.CREATURE).sized(0.6F, 1.8F).clientTrackingRange(10).build("borya")
    );

    public static void register() {
        Platform.get().registry().entityAttributes(FRIEND, FriendEntity::createAttributes);
        Platform.get().registry().entityAttributes(WALKER, WalkerEntity::createAttributes);
        Platform.get().registry().entityAttributes(BORYA, WalkerEntity::createAttributes);
    }
}
