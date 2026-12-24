package net.donila.friend.fabric;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.donila.friend.client.ReplayCamera;
import net.fabricmc.fabric.api.client.command.v1.ClientCommandManager;
import net.minecraft.text.LiteralText;

/**
 * Fabric-часть КамераПовтора (1.16.5): регистрация клиентской команды /camera.
 * Логика переключения и тексты ответа живут в common (КамераПовтора.переключить/установитьДаль),
 * здесь только brigadier-обвязка Fabric API v1, которой нет в SPI Client.
 * ВАЖНО: вызвать из McFriendClientFabric.onInitializeClient: КамераПовтораFabric.init();
 */
public final class FabricReplayCamera {

    private FabricReplayCamera() {
    }

    public static void init() {
        ClientCommandManager.DISPATCHER.register(ClientCommandManager.literal("camera").executes(with -> {
            with.getSource().sendFeedback(new LiteralText(ReplayCamera.againKey()));
            return 1;
        }).then(ClientCommandManager.argument("distance", DoubleArgumentType.doubleArg(2.0, 40.0)).executes(with -> {
            with.getSource().sendFeedback(new LiteralText(ReplayCamera.installFar(DoubleArgumentType.getDouble(with, "distance"))));
            return 1;
        })));
    }
}
