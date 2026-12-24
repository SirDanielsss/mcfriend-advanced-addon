package net.donila.friend.test;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.donila.friend.module.AdAstraConditions;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;

final class AdAstraTest {
    private AdAstraTest() {}

    static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("mcfriend_adastra_test")
            .requires(source -> source.hasPermission(4))
            .executes(context -> {
                var source = context.getSource();
                check(source.getLevel(), BlockPos.containing(source.getPosition()));
                source.sendSuccess(() -> Component.literal("CI_ADASTRA_OXYGEN_OK"), false);
                return 1;
            }));
    }

    private static void check(ServerLevel world, BlockPos from) throws CommandSyntaxException {
        BlockPos gap = from.east();
        BlockPos destination = gap.east();
        try {
            Class<?> type = Class.forName("earth.terrarium.adastra.api.systems.OxygenApi");
            Object api = type.getField("API").get(null);
            var set = type.getMethod("setOxygen", Level.class, BlockPos.class, boolean.class);
            set.invoke(api, world, from.above(), true);
            set.invoke(api, world, gap.above(), false);
            set.invoke(api, world, destination.above(), true);
            require(!AdAstraConditions.breathable(world, gap.above()), "Borya detects the airless cell");
            require(AdAstraConditions.breathable(world, destination.above()), "the destination has air");
            require(!AdAstraConditions.breathableStep(world, Vec3.atBottomCenterOf(from), destination, 1.65),
                "a safe destination does not permit crossing an airless gap");
            set.invoke(api, world, gap.above(), true);
            require(AdAstraConditions.breathableStep(world, Vec3.atBottomCenterOf(from), destination, 1.65),
                "the route opens once the gap is pressurised");
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Could not prepare Ad Astra oxygen cells", error);
        }
    }

    private static void require(boolean condition, String reason) throws CommandSyntaxException {
        if (!condition) throw new SimpleCommandExceptionType(Component.literal("Ad Astra: " + reason)).create();
    }
}
