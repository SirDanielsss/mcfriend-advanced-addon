package net.donila.friend.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.WeakHashMap;
import net.donila.friend.mind.Settings;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class HostilesAroundBorya {
    private static final double PLAYER_NEAREST = 128.0;
    private static final int PIECE_ON_PREP_BOUND = 289;
    private static final Map<ServerLevel, List<Vec3>> WHERE = new WeakHashMap<>();
    public static long gave;

    private HostilesAroundBorya() {
    }

    public static double nearest(double player, Level world3, double x, double y, double z) {
        List<Vec3> BORYA = world3 instanceof ServerLevel with ? WHERE.get(with) : null;
        if (BORYA == null) {
            return player;
        }

        double d = player;

        for (Vec3 b : BORYA) {
            d = Math.min(d, b.distanceToSqr(x, y, z));
        }

        return d;
    }

    public static void tick(ServerLevel world3) {
        List<? extends BoryaEntity> BORYA = world3.getEntities(ModEntities.BORYA, b -> b.isAlive());
        if (BORYA.isEmpty()) {
            WHERE.remove(world3);
        } else {
            List<Vec3> where = new ArrayList<>(BORYA.size());

            for (BoryaEntity b : BORYA) {
                where.add(b.position());
            }

            WHERE.put(world3, where);
            if (world3.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)
                && world3.getDifficulty() != Difficulty.PEACEFUL
                && world3.getServer().isSpawningMonsters()) {
                Set<Long> piece2 = piece2(world3, BORYA);
                if (!piece2.isEmpty()) {
                    int bound = MobCategory.MONSTER.getMaxInstancesPerChunk() * piece2.size() / 289;
                    int[] angry = new int[]{angry(world3, piece2)};
                    if (angry[0] < bound) {
                        List<Long> orderly = new ArrayList<>(piece2);
                        Collections.shuffle(orderly, new Random(world3.random.nextLong()));

                        for (long toward : orderly) {
                            if (angry[0] >= bound) {
                                break;
                            }

                            LevelChunk piece3 = world3.getChunkSource().getChunkNow(ChunkPos.getX(toward), ChunkPos.getZ(toward));
                            if (piece3 != null) {
                                NaturalSpawner.spawnCategoryForChunk(MobCategory.MONSTER, world3, piece3, (type, place3, ch) -> angry[0] < bound, (mob, ch) -> {
                                    angry[0]++;
                                    gave++;
                                });
                            }
                        }
                    }
                }
            }
        }
    }

    public static Set<Long> piece2(ServerLevel world3, List<? extends BoryaEntity> BORYA) {
        int radius = Math.max(0, Settings.get().ownLoading() - 2);
        Set<Long> piece2 = new LinkedHashSet<>();

        for (BoryaEntity b : BORYA) {
            ChunkPos ts = b.chunkPosition();

            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    ChunkPos toward = new ChunkPos(ts.x + dx, ts.z + dz);
                    if (!playerNearest(world3, toward) && world3.isNaturalSpawningAllowed(toward) && world3.getWorldBorder().isWithinBounds(toward)) {
                        piece2.add(toward.toLong());
                    }
                }
            }
        }

        return piece2;
    }

    private static boolean playerNearest(ServerLevel world3, ChunkPos toward) {
        double x = toward.getMiddleBlockX();
        double z = toward.getMiddleBlockZ();

        for (ServerPlayer player : world3.players()) {
            double dx = x - player.getX();
            double dz = z - player.getZ();
            if (!player.isSpectator() && dx * dx + dz * dz < 16384.0) {
                return true;
            }
        }

        return false;
    }

    public static int angry(ServerLevel world3, Set<Long> piece2) {
        int x0 = Integer.MAX_VALUE;
        int z0 = Integer.MAX_VALUE;
        int x1 = Integer.MIN_VALUE;
        int z1 = Integer.MIN_VALUE;

        for (long toward : piece2) {
            x0 = Math.min(x0, ChunkPos.getX(toward));
            z0 = Math.min(z0, ChunkPos.getZ(toward));
            x1 = Math.max(x1, ChunkPos.getX(toward));
            z1 = Math.max(z1, ChunkPos.getZ(toward));
        }

        AABB frameBox = new AABB(x0 * 16.0, world3.getMinBuildHeight(), z0 * 16.0, (x1 + 1) * 16.0, world3.getMaxBuildHeight(), (z1 + 1) * 16.0);
        return world3.getEntitiesOfClass(
                Mob.class,
                frameBox,
                m -> m.getType().getCategory() == MobCategory.MONSTER
                    && !m.isPersistenceRequired()
                    && !m.requiresCustomPersistence()
                    && piece2.contains(ChunkPos.asLong(m.blockPosition()))
            )
            .size();
    }
}
