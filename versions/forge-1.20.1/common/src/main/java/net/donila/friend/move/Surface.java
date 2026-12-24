package net.donila.friend.move;

import java.util.concurrent.CompletableFuture;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.material.FluidState;

public final class Surface {
    public static final int NEAR = 48;
    private static final int FAR = 512;
    private static final int FAR_STEP = 16;
    static final int SKY_NEARBY = 6;

    private Surface() {
    }

    public static Surface.Exit find(ServerLevel level, BlockPos from) {
        Surface.Exit near = near(level, from);
        return near != null ? near : fromMap(level, from);
    }

    public static Surface.Exit near(ServerLevel level, BlockPos from) {
        Surface.Exit sky = skyNearby(level, from);
        if (sky != null) {
            return sky;
        }

        if (open(level, from.getX(), from.getZ(), from.getY())) {
            return new Surface.Exit(top(level, from.getX(), from.getZ()), "свой столб");
        }

        for (int d = 1; d <= 48; d++) {
            for (int dx = -d; dx <= d; dx++) {
                for (int dz = -d; dz <= d; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) == d) {
                        int x = from.getX() + dx;
                        int z = from.getZ() + dz;
                        if (level.getChunkSource().hasChunk(x >> 4, z >> 4) && open(level, x, z, from.getY())) {
                            return new Surface.Exit(top(level, x, z), "сухой столб в " + d + " бл");
                        }
                    }
                }
            }
        }

        return null;
    }

    private static Surface.Exit skyNearby(ServerLevel level, BlockPos from) {
        for (int d = 1; d <= 6; d++) {
            for (int dx = -d; dx <= d; dx++) {
                for (int dz = -d; dz <= d; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) == d) {
                        int x = from.getX() + dx;
                        int z = from.getZ() + dz;
                        if (level.getChunkSource().hasChunk(x >> 4, z >> 4)) {
                            for (int dy : new int[]{0, 1, -1}) {
                                BlockPos feet = new BlockPos(x, from.getY() + dy, z);
                                if (outside(level, feet) && Terrain.standable(level, feet, 1.9)) {
                                    return new Surface.Exit(feet, "небо рядом в " + d + " бл");
                                }
                            }
                        }
                    }
                }
            }
        }

        return null;
    }

    public static CompletableFuture<Surface.Exit> farLater(ServerLevel level, BlockPos from) {
        BlockPos at = from.immutable();
        return CompletableFuture.supplyAsync(() -> fromMap(level, at), Util.backgroundExecutor());
    }

    public static boolean outside(ServerLevel level, BlockPos feet) {
        return level.getFluidState(feet).isEmpty() && feet.getY() >= level.getSeaLevel() - 1
            ? feet.getY() >= level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, feet.getX(), feet.getZ())
            : false;
    }

    private static BlockPos top(ServerLevel level, int x, int z) {
        return new BlockPos(x, level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
    }

    private static boolean open(ServerLevel level, int x, int z, int feetY) {
        int top = level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (!level.getFluidState(new BlockPos(x, top - 1, z)).isEmpty()) {
            return false;
        }

        for (int y = feetY + 1; y < top; y++) {
            BlockPos cell = new BlockPos(x, y, z);
            if (!level.getFluidState(cell).isEmpty()) {
                return false;
            }

            for (Direction side : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                FluidState fluid = level.getFluidState(cell.relative(side));
                if (!fluid.isEmpty() && fluid.isSource()) {
                    return false;
                }
            }
        }

        return true;
    }

    private static Surface.Exit fromMap(ServerLevel level, BlockPos from) {
        ServerChunkCache source = level.getChunkSource();
        ChunkGenerator generator = source.getGenerator();
        RandomState random = source.randomState();
        int sea = level.getSeaLevel();

        for (int d = 64; d <= 512; d += 16) {
            BlockPos best = null;
            double bestGap = Double.MAX_VALUE;

            for (int dx = -d; dx <= d; dx += 16) {
                for (int dz = -d; dz <= d; dz += 16) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) == d) {
                        int x = from.getX() + dx;
                        int z = from.getZ() + dz;
                        int ground = generator.getBaseHeight(x, z, Types.OCEAN_FLOOR_WG, level, random);
                        if (ground > sea) {
                            double gap = (double)dx * dx + (double)dz * dz;
                            if (gap < bestGap) {
                                bestGap = gap;
                                best = new BlockPos(x, ground, z);
                            }
                        }
                    }
                }
            }

            if (best != null) {
                return new Surface.Exit(best, "суша по карте мира в " + d + " бл");
            }
        }

        return null;
    }

    public record Exit(BlockPos feet, String how) {
    }
}
