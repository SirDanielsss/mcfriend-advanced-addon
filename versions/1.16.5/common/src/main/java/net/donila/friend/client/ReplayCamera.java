/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;


import net.donila.friend.platform.Platform;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

@ClientOnly
public final class ReplayCamera {
    private static boolean on;
    private static double far;

    private ReplayCamera() {
    }

    public static void init() {
        // FABRIC-ONLY: регистрация клиентской команды /camera вынесена в fabric-обёртку
        // net.donila.friend.fabric.КамераПовтораFabric (SPI Client не имеет хука
        // клиентских команд). Обёртка обязана вызвать КамераПовтораFabric.init()
        // из клиентского entrypoint'а fabric-модуля.
        Platform.get().client().tickEnd(ReplayCamera::tick);
    }

    /** Хук для fabric-обёртки: тело команды /camera без аргументов. */
    public static String againKey() {
        on = !on;
        return on ? "Камера за Ходоком: вкл, " + (int)far + " бл. Режим наблюдателя: /gamemode spectator" : "Камера за Ходоком: выкл";
    }

    /** Хук для fabric-обёртки: тело команды /camera distance <2.0..40.0>. */
    public static String installFar(double value) {
        far = value;
        on = true;
        return "Камера за Ходоком: вкл, " + (int)far + " бл";
    }

    private static void tick(MinecraftClient mc) {
        if (!on || mc.player == null || mc.world == null) {
            return;
        }
        Entity actor = null;
        double nearest = Double.MAX_VALUE;
        for (Entity e : mc.world.getEntities()) {
            double d3;
            if (!(e instanceof WalkerEntity) || e instanceof BoryaEntity || !((d3 = e.squaredDistanceTo((Entity)mc.player)) < nearest)) continue;
            nearest = d3;
            actor = e;
        }
        if (actor == null) {
            return;
        }
        Vec3d middle = actor.getPos().add(0.0, (double)actor.getHeight() * 0.8, 0.0);
        Vec3d eye2 = middle.subtract(mc.player.getRotationVector().multiply(far));
        mc.player.setPosition(eye2.x, eye2.y - (double)mc.player.getStandingEyeHeight(), eye2.z);
        mc.player.setVelocity(Vec3d.ZERO);
    }

    static {
        far = 6.0;
    }
}
