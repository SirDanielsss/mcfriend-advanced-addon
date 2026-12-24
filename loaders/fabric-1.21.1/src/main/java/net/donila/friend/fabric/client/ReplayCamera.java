package net.donila.friend.fabric.client;

import net.donila.friend.platform.ClientOnly;

import net.donila.friend.platform.Client;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

@ClientOnly
public final class ReplayCamera {
    private static boolean on;
    private static double far = 6.0;

    private ReplayCamera() {
    }

    public static void init(Client client) {
        ClientCommandRegistrationCallback.EVENT.register(
                (ClientCommandRegistrationCallback)(commands, environment) -> commands.register(
                    (LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommandManager.literal("camera")
                            .executes(
                                with -> {
                                    on = !on;
                                    ((FabricClientCommandSource)with.getSource())
                                        .sendFeedback(
                                            Component.literal(
                                                on
                                                    ? "Камера за Ходоком: вкл, " + (int)far + " бл. Режим наблюдателя: /gamemode spectator"
                                                    : "Камера за Ходоком: выкл"
                                            )
                                        );
                                    return 1;
                                }
                            ))
                        .then(ClientCommandManager.argument("distance", DoubleArgumentType.doubleArg(2.0, 40.0)).executes(with -> {
                            far = DoubleArgumentType.getDouble(with, "distance");
                            on = true;
                            ((FabricClientCommandSource)with.getSource()).sendFeedback(Component.literal("Камера за Ходоком: вкл, " + (int)far + " бл"));
                            return 1;
                        }))
                )
            );
        client.tickEnd(ReplayCamera::tick);
    }

    private static void tick(Minecraft mc) {
        if (on && mc.player != null && mc.level != null) {
            Entity actor = null;
            double nearest = Double.MAX_VALUE;

            for (Entity e : mc.level.entitiesForRendering()) {
                if (e instanceof WalkerEntity && !(e instanceof BoryaEntity)) {
                    double d3 = e.distanceToSqr(mc.player);
                    if (d3 < nearest) {
                        nearest = d3;
                        actor = e;
                    }
                }
            }

            if (actor != null) {
                Vec3 middle = actor.position().add(0.0, actor.getBbHeight() * 0.8, 0.0);
                Vec3 eye2 = middle.subtract(mc.player.getLookAngle().scale(far));
                mc.player.setPos(eye2.x, eye2.y - mc.player.getEyeHeight(), eye2.z);
                mc.player.setDeltaMovement(Vec3.ZERO);
            }
        }
    }
}
