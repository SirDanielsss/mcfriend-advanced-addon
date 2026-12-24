/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.home;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.platform.Platform;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.BoryaBeds;
import net.minecraft.entity.LivingEntity;
import net.donila.friend.net.CustomPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class BoryaBedSync {
    private static final int EVERY = 20;
    private static final Map<UUID, long[]> SENT_OFF = new HashMap<UUID, long[]>();

    private BoryaBedSync() {
    }

    public static void tick(MinecraftServer server) {
        if (server.getTicks() % 20 != 0) {
            return;
        }
        for (ServerWorld world3 : server.getWorlds()) {
            List<ServerPlayerEntity> player2 = world3.getPlayers();
            if (player2.isEmpty()) continue;
            long[] bed = BoryaBedSync.bed(world3);
            for (ServerPlayerEntity player : player2) {
                if (Arrays.equals(SENT_OFF.get(player.getUuid()), bed) || !Platform.get().canSend((ServerPlayerEntity)player, BoryaBeds.TYPE)) continue;
                Platform.get().sendToPlayer((ServerPlayerEntity)player, (CustomPayload)new BoryaBeds(bed));
                SENT_OFF.put(player.getUuid(), bed);
            }
        }
    }

    public static void forgets(ServerPlayerEntity player) {
        SENT_OFF.remove(player.getUuid());
    }

    public static long[] bed(ServerWorld world3) {
        return world3.getEntitiesByType(ModEntities.BORYA, net.minecraft.entity.Entity::isAlive).stream().map(borya -> ((BoryaEntity)borya).bed().where()).filter(where -> where != null && world3.canSetBlock(where) && BoryaBed.headboard(world3, where)).mapToLong(BlockPos::asLong).sorted().distinct().toArray();
    }
}

