/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.WeakHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.mind.Settings;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.SpawnHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

public final class HostilesAroundBorya {
    private static final double PLAYER_NEAREST = 128.0;
    private static final int PIECE_ON_PREP_BOUND = 289;
    private static final Map<ServerWorld, List<Vec3d>> WHERE = new WeakHashMap<ServerWorld, List<Vec3d>>();
    public static long gave;

    private HostilesAroundBorya() {
    }

    public static double nearest(double player, World world3, double x, double y, double z) {
        List<Vec3d> BORYA;
        if (world3 instanceof ServerWorld) {
            ServerWorld with = (ServerWorld)world3;
            BORYA = WHERE.get(with);
        } else {
            BORYA = null;
        }
        if (BORYA == null) {
            return player;
        }
        double d = player;
        for (Vec3d b : BORYA) {
            d = Math.min(d, b.squaredDistanceTo(x, y, z));
        }
        return d;
    }

    public static void tick(ServerWorld world3) {
        // 1.16.5: глобальный поиск по списку сущностей (2-arg), не по гигантскому Box (зависал сервер).
        List<BoryaEntity> BORYA = new ArrayList<BoryaEntity>();
        for (net.minecraft.entity.Entity e : world3.getEntitiesByType(ModEntities.BORYA, b -> b.isAlive())) {
            if (e instanceof BoryaEntity) BORYA.add((BoryaEntity) e);
        }
        if (BORYA.isEmpty()) {
            WHERE.remove(world3);
            return;
        }
        ArrayList<Vec3d> where = new ArrayList<Vec3d>(BORYA.size());
        for (BoryaEntity b2 : BORYA) {
            where.add(b2.getPos());
        }
        WHERE.put(world3, where);
        if (!world3.getGameRules().getBoolean(GameRules.DO_MOB_SPAWNING) || world3.getDifficulty() == Difficulty.PEACEFUL || false /* 1.16.5: isMonsterSpawningEnabled protected */) {
            return;
        }
        Set<Long> piece2 = HostilesAroundBorya.piece2(world3, BORYA);
        if (piece2.isEmpty()) {
            return;
        }
        int bound = SpawnGroup.MONSTER.getCapacity() * piece2.size() / 289;
        int[] angry = new int[]{HostilesAroundBorya.angry(world3, piece2)};
        if (angry[0] >= bound) {
            return;
        }
        ArrayList<Long> orderly = new ArrayList<Long>(piece2);
        Collections.shuffle(orderly, new Random(world3.random.nextLong()));
        Iterator iterator = orderly.iterator();
        while (iterator.hasNext()) {
            long toward = (Long)iterator.next();
            if (angry[0] >= bound) break;
            WorldChunk piece3 = world3.getChunkManager().getWorldChunk(ChunkPos.getPackedX((long)toward), ChunkPos.getPackedZ((long)toward));
            if (piece3 == null) continue;
            SpawnHelper.spawnEntitiesInChunk((SpawnGroup)SpawnGroup.MONSTER, (ServerWorld)world3, (WorldChunk)piece3, (type, place3, ch) -> angry[0] < bound, (mob, ch) -> {
                angry[0] = angry[0] + 1;
                ++gave;
            });
        }
    }

    public static Set<Long> piece2(ServerWorld world3, List<? extends BoryaEntity> BORYA) {
        int radius = Math.max(0, Settings.get().ownLoading() - 2);
        LinkedHashSet<Long> piece2 = new LinkedHashSet<Long>();
        for (BoryaEntity boryaEntity : BORYA) {
            ChunkPos ts = new ChunkPos(boryaEntity.getBlockPos());
            for (int dx = -radius; dx <= radius; ++dx) {
                for (int dz = -radius; dz <= radius; ++dz) {
                    ChunkPos toward = new ChunkPos(ts.x + dx, ts.z + dz);
                    if (HostilesAroundBorya.playerNearest(world3, toward) || !world3.isChunkLoaded(toward.x, toward.z) || !world3.getWorldBorder().contains(toward)) continue;
                    piece2.add(toward.toLong());
                }
            }
        }
        return piece2;
    }

    private static boolean playerNearest(ServerWorld world3, ChunkPos toward) {
        double x = (toward.x * 16 + 8);
        double z = (toward.z * 16 + 8);
        for (ServerPlayerEntity player : world3.getPlayers()) {
            double dx = x - player.getX();
            double dz = z - player.getZ();
            if (player.isSpectator() || !(dx * dx + dz * dz < 16384.0)) continue;
            return true;
        }
        return false;
    }

    public static int angry(ServerWorld world3, Set<Long> piece2) {
        int x0 = Integer.MAX_VALUE;
        int z0 = Integer.MAX_VALUE;
        int x1 = Integer.MIN_VALUE;
        int z1 = Integer.MIN_VALUE;
        for (long toward : piece2) {
            x0 = Math.min(x0, ChunkPos.getPackedX((long)toward));
            z0 = Math.min(z0, ChunkPos.getPackedZ((long)toward));
            x1 = Math.max(x1, ChunkPos.getPackedX((long)toward));
            z1 = Math.max(z1, ChunkPos.getPackedZ((long)toward));
        }
        Box frameBox = new Box((double)x0 * 16.0, (double)0, (double)z0 * 16.0, (double)(x1 + 1) * 16.0, (double)world3.getHeight(), (double)(z1 + 1) * 16.0);
        return world3.getEntitiesByClass(MobEntity.class, frameBox, m -> m.getType().getSpawnGroup() == SpawnGroup.MONSTER && !m.isPersistent() && !m.cannotDespawn() && piece2.contains(new ChunkPos(m.getBlockPos()).toLong())).size();
    }
}

