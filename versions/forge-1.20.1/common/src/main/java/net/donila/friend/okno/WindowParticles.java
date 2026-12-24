package net.donila.friend.okno;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class WindowParticles {
    static final double BY_BORYA = 30.0;
    static final double GAME_PARTICLE = 32.0;
    static final double GAME_EVENT = 64.0;

    private WindowParticles() {
    }

    public static <T extends ParticleOptions> void particle(
        ServerLevel world3, T what, double x, double y, double z, int howMany, double dx, double dy, double dz, double speed
    ) {
        for (ServerPlayer player : world3.players()) {
            if (look3(player, world3, x, y, z, 32.0)) {
                player.connection.send(new ClientboundLevelParticlesPacket(what, true, x, y, z, (float)dx, (float)dy, (float)dz, (float)speed, howMany));
            }
        }
    }

    public static void event(ServerLevel world3, int kind, BlockPos where, int data) {
        for (ServerPlayer player : world3.players()) {
            if (look3(player, world3, where.getX() + 0.5, where.getY() + 0.5, where.getZ() + 0.5, 64.0)) {
                player.connection.send(new ClientboundLevelEventPacket(kind, where, data, false));
            }
        }
    }

    private static boolean look3(ServerPlayer player, ServerLevel world3, double x, double y, double z, double gameSends) {
        if (!(player.containerMenu instanceof BoryaWindow window)) {
            return false;
        }

        BoryaEntity borya = window.whose();
        return borya != null && borya.level() == world3
            && borya.distanceToSqr(x, y, z) <= 900.0
            && player.distanceToSqr(x, y, z) > gameSends * gameSends
            && WorldAroundBorya.sawBorya(borya, x, y, z);
    }
}
