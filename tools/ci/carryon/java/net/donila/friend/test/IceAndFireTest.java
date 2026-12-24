package net.donila.friend.test;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.module.WildlifeModule;
import net.donila.friend.task.IntegrationWorld;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.Event;

final class IceAndFireTest {
    private IceAndFireTest() {}

    static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("mcfriend_icefire_test")
            .requires(source -> source.hasPermission(4))
            .executes(context -> {
                var source = context.getSource();
                check(source.getLevel(), source.getPosition());
                source.sendSuccess(() -> Component.literal("CI_ICE_AND_FIRE_OK"), false);
                return 1;
            }));
    }

    private static void check(ServerLevel world, Vec3 point) {
        BoryaEntity borya = ModEntities.BORYA.create(world);
        Entity dragonEntity = BuiltInRegistries.ENTITY_TYPE.get(new ResourceLocation("iceandfire", "fire_dragon")).create(world);
        if (borya == null || !(dragonEntity instanceof TamableAnimal dragon)) throw new IllegalStateException("Missing dragon fixture");
        Entity companion = borya;
        companion.setPos(point.x, point.y, point.z);
        dragon.setPos(point.x + 7, point.y, point.z);
        world.addFreshEntity(companion);
        world.addFreshEntity(dragon);
        try {
            var retreat = IntegrationWorld.class.getDeclaredMethod("retreatFrom", BoryaEntity.class);
            retreat.setAccessible(true);
            require(retreat.invoke(null, borya) == dragon, "wild dragon must cause retreat");
            dragon.setTame(true);
            require(retreat.invoke(null, borya) != dragon, "tame dragon should not cause retreat on sight");

            Class<?> type = Class.forName("com.github.alexthe666.iceandfire.api.event.DragonFireEvent");
            Class<?> base = Class.forName("com.github.alexthe666.iceandfire.entity.EntityDragonBase");
            Event fire = (Event) type.getConstructor(base, double.class, double.class, double.class)
                .newInstance(dragon, point.x, point.y, point.z);
            MinecraftForge.EVENT_BUS.post(fire);
            require(WildlifeModule.fireThreat(borya) == dragon, "breath event near Borya must cause retreat");
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Ice and Fire test bridge failed", error);
        } finally {
            companion.discard();
            dragon.discard();
        }
    }

    private static void require(boolean condition, String reason) {
        if (!condition) throw new IllegalStateException("Ice and Fire: " + reason);
    }
}
