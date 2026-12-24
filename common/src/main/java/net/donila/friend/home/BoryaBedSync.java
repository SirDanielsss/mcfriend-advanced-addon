package net.donila.friend.home;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.platform.Platform;
import net.donila.friend.entity.ModEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

public final class BoryaBedSync {
    private static final int EVERY = 20;
    private static final Map<UUID, long[]> SENT_OFF = new HashMap<>();

    private BoryaBedSync() {
    }

    public static void tick(MinecraftServer server) {
        if (server.getTickCount() % 20 == 0) {
            for (ServerLevel world3 : server.getAllLevels()) {
                List<ServerPlayer> player2 = world3.players();
                if (!player2.isEmpty()) {
                    long[] bed = bed(world3);

                    for (ServerPlayer player : player2) {
                        if (!Arrays.equals(SENT_OFF.get(player.getUUID()), bed) && Platform.get().canSend(player, BoryaBeds.TYPE)) {
                            Platform.get().sendToPlayer(player, new BoryaBeds(bed));
                            SENT_OFF.put(player.getUUID(), bed);
                        }
                    }
                }
            }
        }
    }

    public static void forgets(ServerPlayer player) {
        SENT_OFF.remove(player.getUUID());
    }

    public static long[] bed(ServerLevel world3) {
        return world3.getEntities(ModEntities.BORYA, LivingEntity::isAlive)
            .stream()
            .map(borya -> borya.bed().where())
            .filter(where -> where != null && world3.isLoaded(where) && BoryaBed.headboard(world3, where))
            .mapToLong(BlockPos::asLong)
            .sorted()
            .distinct()
            .toArray();
    }
}
