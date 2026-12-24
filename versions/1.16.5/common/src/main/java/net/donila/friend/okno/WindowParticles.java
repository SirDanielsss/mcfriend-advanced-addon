/*
 * Порт 1.21.1 -> 1.16.5 (yarn), сверено javap:
 * - ClientboundLevelParticlesPacket -> ParticleS2CPacket(ParticleEffect, boolean, double×3, float×4, int);
 *   ClientboundLevelEventPacket -> WorldEventS2CPacket(int, BlockPos, int, boolean).
 * - ParticleOptions -> ParticleEffect; ServerLevel.players() -> ServerWorld.getPlayers();
 *   connection.send -> networkHandler.sendPacket; containerMenu -> currentScreenHandler.
 * - distanceToSqr -> squaredDistanceTo; level() -> getEntityWorld().
 */
package net.donila.friend.okno;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldEventS2CPacket;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class WindowParticles {
    static final double BY_BORYA = 30.0;
    static final double GAME_PARTICLE = 32.0;
    static final double GAME_EVENT = 64.0;

    private WindowParticles() {
    }

    public static <T extends ParticleEffect> void particle(
        ServerWorld world3, T what, double x, double y, double z, int howMany, double dx, double dy, double dz, double speed
    ) {
        for (ServerPlayerEntity player : world3.getPlayers()) {
            if (look3(player, world3, x, y, z, 32.0)) {
                player.networkHandler.sendPacket(new ParticleS2CPacket(what, true, x, y, z, (float)dx, (float)dy, (float)dz, (float)speed, howMany));
            }
        }
    }

    public static void event(ServerWorld world3, int kind, BlockPos where, int data) {
        for (ServerPlayerEntity player : world3.getPlayers()) {
            if (look3(player, world3, where.getX() + 0.5, where.getY() + 0.5, where.getZ() + 0.5, 64.0)) {
                player.networkHandler.sendPacket(new WorldEventS2CPacket(kind, where, data, false));
            }
        }
    }

    private static boolean look3(ServerPlayerEntity player, ServerWorld world3, double x, double y, double z, double gameSends) {
        // 1.21: окно.чей() instanceof BoryaEntity боря — безусловный паттерн, в -source 16 запрещён;
        // чей() уже возвращает BoryaEntity, эквивалент — проверка на null.
        if (!(player.currentScreenHandler instanceof BoryaWindow window)) {
            return false;
        }
        BoryaEntity borya = window.whose();
        return borya != null && borya.getEntityWorld() == world3
            ? borya.squaredDistanceTo(x, y, z) <= 900.0 && player.squaredDistanceTo(x, y, z) > gameSends * gameSends && WorldAroundBorya.sawBorya(borya, x, y, z)
            : false;
    }
}