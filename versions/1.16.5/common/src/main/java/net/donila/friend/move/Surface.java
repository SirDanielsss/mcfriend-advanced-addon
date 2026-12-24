/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.move;

import java.util.concurrent.CompletableFuture;
import net.donila.friend.move.Terrain;
import net.minecraft.fluid.FluidState;
import net.minecraft.server.world.ServerChunkManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.gen.chunk.ChunkGenerator;

public final class Surface {
    public static final int NEAR = 48;
    private static final int FAR = 512;
    private static final int FAR_STEP = 16;
    static final int SKY_NEARBY = 6;

    private Surface() {
    }

    public static Exit find(ServerWorld level, BlockPos from) {
        Exit near = Surface.near(level, from);
        return near != null ? near : Surface.fromMap(level, from);
    }

    public static Exit near(ServerWorld level, BlockPos from) {
        Exit sky = Surface.skyNearby(level, from);
        if (sky != null) {
            return sky;
        }
        if (Surface.open(level, from.getX(), from.getZ(), from.getY())) {
            return new Exit(Surface.top(level, from.getX(), from.getZ()), "свой столб");
        }
        for (int d = 1; d <= 48; ++d) {
            for (int dx = -d; dx <= d; ++dx) {
                for (int dz = -d; dz <= d; ++dz) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != d) continue;
                    int x = from.getX() + dx;
                    int z = from.getZ() + dz;
                    if (!level.getChunkManager().isChunkLoaded(x >> 4, z >> 4) || !Surface.open(level, x, z, from.getY())) continue;
                    return new Exit(Surface.top(level, x, z), "сухой столб в " + d + " бл");
                }
            }
        }
        return null;
    }

    private static Exit skyNearby(ServerWorld level, BlockPos from) {
        for (int d = 1; d <= 6; ++d) {
            for (int dx = -d; dx <= d; ++dx) {
                for (int dz = -d; dz <= d; ++dz) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != d) continue;
                    int x = from.getX() + dx;
                    int z = from.getZ() + dz;
                    if (!level.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) continue;
                    for (int dy : new int[]{0, 1, -1}) {
                        BlockPos feet = new BlockPos(x, from.getY() + dy, z);
                        if (!Surface.outside(level, feet) || !Terrain.standable((BlockView)level, feet, 1.9)) continue;
                        return new Exit(feet, "небо рядом в " + d + " бл");
                    }
                }
            }
        }
        return null;
    }

    public static CompletableFuture<Exit> farLater(ServerWorld level, BlockPos from) {
        BlockPos at = from.toImmutable();
        return CompletableFuture.supplyAsync(() -> Surface.fromMap(level, at), Util.getMainWorkerExecutor());
    }

    public static boolean outside(ServerWorld level, BlockPos feet) {
        if (!level.getFluidState(feet).isEmpty() || feet.getY() < level.getSeaLevel() - 1) {
            return false;
        }
        return feet.getY() >= level.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, feet.getX(), feet.getZ());
    }

    private static BlockPos top(ServerWorld level, int x, int z) {
        return new BlockPos(x, level.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z), z);
    }

    private static boolean open(ServerWorld level, int x, int z, int feetY) {
        int top = level.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (!level.getFluidState(new BlockPos(x, top - 1, z)).isEmpty()) {
            return false;
        }
        for (int y = feetY + 1; y < top; ++y) {
            BlockPos cell = new BlockPos(x, y, z);
            if (!level.getFluidState(cell).isEmpty()) {
                return false;
            }
            for (Direction side : Direction.Type.HORIZONTAL) {
                FluidState fluid = level.getFluidState(cell.offset(side));
                if (fluid.isEmpty() || !fluid.isStill()) continue;
                return false;
            }
        }
        return true;
    }

    private static Exit fromMap(ServerWorld level, BlockPos from) {
        ServerChunkManager source = level.getChunkManager();
        ChunkGenerator generator = source.getChunkGenerator();
        int sea = level.getSeaLevel();
        for (int d = 64; d <= 512; d += 16) {
            BlockPos best = null;
            double bestGap = Double.MAX_VALUE;
            for (int dx = -d; dx <= d; dx += 16) {
                for (int dz = -d; dz <= d; dz += 16) {
                    double gap;
                    int z;
                    int x;
                    int ground;
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != d || (ground = generator.getHeight(x = from.getX() + dx, z = from.getZ() + dz, Heightmap.Type.OCEAN_FLOOR_WG)) <= sea || !((gap = (double)dx * (double)dx + (double)dz * (double)dz) < bestGap)) continue;
                    bestGap = gap;
                    best = new BlockPos(x, ground, z);
                }
            }
            if (best == null) continue;
            return new Exit(best, "суша по карте мира в " + d + " бл");
        }
        return null;
    }

    public record Exit(BlockPos feet, String how) {
    }
}

