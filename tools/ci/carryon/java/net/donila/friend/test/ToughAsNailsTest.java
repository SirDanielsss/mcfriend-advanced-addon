package net.donila.friend.test;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.UUID;
import net.donila.friend.module.FriendModules;
import net.donila.friend.module.ToughAsNailsAccess;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.RegisterCommandsEvent;

final class ToughAsNailsTest {
    private ToughAsNailsTest() {}

    static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("mcfriend_tough_as_nails_test")
            .requires(source -> source.hasPermission(4))
            .executes(context -> {
                run(context.getSource().getLevel());
                context.getSource().sendSuccess(() -> Component.literal("CI_TAN_PLAYER_STATUS_OK"), false);
                return 1;
            }));
    }

    private static void run(ServerLevel world) throws CommandSyntaxException {
        require(FriendModules.enabled("toughasnails"), "module enabled");
        Player player = FakePlayerFactory.get(world, new GameProfile(UUID.randomUUID(), "ClimateProbe"));
        ToughAsNailsAccess api = new ToughAsNailsAccess();
        api.bind(true);
        try {
            var thirstHelper = Class.forName("toughasnails.api.thirst.ThirstHelper");
            var getThirst = thirstHelper.getMethod("getThirst", Player.class);
            Object thirst = getThirst.invoke(null, player);
            var setThirst = getThirst.getReturnType().getMethod("setThirst", int.class);
            setThirst.invoke(thirst, 4);
            require(api.thirsty(player), "low thirst is detected");
            setThirst.invoke(thirst, 20);
            require(!api.thirsty(player), "full thirst meter produces no warning");

            var temperatureHelper = Class.forName("toughasnails.api.temperature.TemperatureHelper");
            var getData = temperatureHelper.getMethod("getTemperatureData", Player.class);
            Object temperature = getData.invoke(null, player);
            Class<?> level = getData.getReturnType().getMethod("getLevel").getReturnType();
            var setLevel = getData.getReturnType().getMethod("setLevel", level);
            setLevel.invoke(temperature, level.getField("HOT").get(null));
            require("tan_player_hot".equals(api.temperature(player, world, BlockPos.ZERO)), "overheating is detected");
            setLevel.invoke(temperature, level.getField("ICY").get(null));
            require("tan_player_cold".equals(api.temperature(player, world, BlockPos.ZERO)), "freezing is detected");
        } catch (ReflectiveOperationException failure) {
            throw new SimpleCommandExceptionType(Component.literal(failure.toString())).create();
        }
    }

    private static void require(boolean condition, String detail) throws CommandSyntaxException {
        if (!condition) throw new SimpleCommandExceptionType(Component.literal("Tough As Nails: " + detail)).create();
    }
}
