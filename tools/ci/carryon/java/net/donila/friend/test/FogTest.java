package net.donila.friend.test;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.module.FriendModules;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;

final class FogTest {
    private FogTest() {}

    static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("mcfriend_fog_test")
            .requires(source -> source.hasPermission(4))
            .executes(context -> {
                var source = context.getSource();
                check(source.getLevel(), source.getPosition());
                source.sendSuccess(() -> Component.literal("CI_FOG_SIGNALS_OK"), false);
                return 1;
            }));
    }

    private static void check(ServerLevel world, Vec3 point) {
        require(FriendModules.enabled("watching"), "integration loaded");
        require(world.getServer().getAdvancements().getAdvancement(
            new ResourceLocation("watching", "main/spotted_herobrine")) != null, "upstream advancement exists");
        BoryaEntity borya = ModEntities.BORYA.create(world);
        Entity visible = EntityType.ARMOR_STAND.create(world);
        Entity hidden = EntityType.ARMOR_STAND.create(world);
        require(borya != null && visible != null && hidden != null, "fixtures created");
        Entity companion = borya;
        companion.setPos(point.x, point.y, point.z);
        hidden.setPos(point.x + 2, point.y, point.z);
        visible.setPos(point.x + 3, point.y, point.z);
        hidden.addTag("herobrineEntity");
        hidden.setInvisible(true);
        world.addFreshEntity(companion);
        world.addFreshEntity(hidden);
        world.addFreshEntity(visible);
        try {
            var scan = Class.forName("net.donila.friend.task.FogRetreat").getDeclaredMethod("canSeeAppearance", BoryaEntity.class);
            scan.setAccessible(true);
            require(Boolean.FALSE.equals(scan.invoke(null, borya)), "hidden marker and ordinary stand are ignored");
            visible.addTag("herobrineEntity");
            require(Boolean.TRUE.equals(scan.invoke(null, borya)), "visible apparition nearby is noticed");
            visible.setPos(point.x + 22, point.y, point.z);
            require(Boolean.FALSE.equals(scan.invoke(null, borya)), "distant apparition is ignored");
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("From The Fog test bridge failed", error);
        } finally {
            companion.discard();
            visible.discard();
            hidden.discard();
        }
    }

    private static void require(boolean condition, String reason) {
        if (!condition) throw new IllegalStateException("From The Fog: " + reason);
    }
}
