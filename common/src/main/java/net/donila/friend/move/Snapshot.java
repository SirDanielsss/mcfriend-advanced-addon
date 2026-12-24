package net.donila.friend.move;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class Snapshot implements BlockGetter {
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final BlockState UNKNOWN = Blocks.BARRIER.defaultBlockState();
    private final Map<Long, LevelChunk> chunks;
    private final Map<Long, BlockState> sable;
    private final Map<Long, VoxelShape> sableShapes;
    private final int minY;
    private final int height;
    private final boolean ultraWarm;
    private int unknown;
    private LevelChunk recent;
    private long recentKey = Long.MIN_VALUE;

    private Snapshot(Map<Long, LevelChunk> chunks, Map<Long, BlockState> sable, Map<Long, VoxelShape> sableShapes, int minY, int height, boolean ultraWarm) {
        this.chunks = chunks;
        this.sable = sable;
        this.sableShapes = sableShapes;
        this.minY = minY;
        this.height = height;
        this.ultraWarm = ultraWarm;
    }

    public boolean ultraWarm() {
        return this.ultraWarm;
    }

    public LevelChunkSection section(int sectionX, int sectionY, int sectionZ) {
        LevelChunk chunk = this.chunkAt(sectionX, sectionZ);
        if (chunk == null) {
            return null;
        } else {
            LevelChunkSection[] sections = chunk.getSections();
            int index = chunk.getSectionIndexFromSectionY(sectionY);
            if (index >= 0 && index < sections.length) {
                LevelChunkSection section = sections[index];
                return section != null && !section.hasOnlyAir() ? section : null;
            } else {
                return null;
            }
        }
    }

    public static Snapshot around(Level level, BlockPos centre, int radius) {
        return around(level, centre, radius, net.donila.friend.module.SableTerrain.Patch.EMPTY);
    }

    public static Snapshot around(Level level, BlockPos centre, int radius, Map<Long, BlockState> sable) {
        return around(level, centre, radius, new net.donila.friend.module.SableTerrain.Patch(sable, Map.of()));
    }

    public static Snapshot around(Level level, BlockPos centre, int radius, net.donila.friend.module.SableTerrain.Patch patch) {
        Map<Long, BlockState> sable = patch.states();
        Map<Long, VoxelShape> sableShapes = patch.shapes();
        int fromX = centre.getX() - radius >> 4;
        int toX = centre.getX() + radius >> 4;
        int fromZ = centre.getZ() - radius >> 4;
        int toZ = centre.getZ() + radius >> 4;
        Map<Long, LevelChunk> taken = new HashMap<>();

        for (int x = fromX; x <= toX; x++) {
            for (int z = fromZ; z <= toZ; z++) {
                ChunkAccess chunk = level.getChunkSource().getChunk(x, z, false);
                if (chunk instanceof LevelChunk full) {
                    taken.put(key(x, z), full);
                }
            }
        }

        return new Snapshot(taken, sable, sableShapes, level.getMinBuildHeight(), level.getHeight(), level.dimensionType().ultraWarm());
    }

    public boolean sable(BlockPos pos) {
        return !this.sable.isEmpty() && this.sable.containsKey(pos.asLong());
    }

    public VoxelShape sableShape(BlockPos pos) {
        return this.sableShapes.isEmpty() ? null : this.sableShapes.get(pos.asLong());
    }

    public int unknown() {
        return this.unknown;
    }

    public int size() {
        return this.chunks.size();
    }

    private static long key(int chunkX, int chunkZ) {
        return (long)chunkX << 32 ^ chunkZ & 4294967295L;
    }

    public BlockState getBlockState(BlockPos pos) {
        if (!this.sable.isEmpty()) {
            BlockState over = this.sable.get(pos.asLong());
            if (over != null) return over;
        }
        int y = pos.getY();
        if (y >= this.minY && y < this.minY + this.height) {
            LevelChunk chunk = this.chunkAt(pos.getX() >> 4, pos.getZ() >> 4);
            if (chunk == null) {
                this.unknown++;
                return UNKNOWN;
            } else {
                LevelChunkSection[] sections = chunk.getSections();
                int index = chunk.getSectionIndex(y);
                if (index >= 0 && index < sections.length) {
                    LevelChunkSection section = sections[index];
                    return section != null && !section.hasOnlyAir() ? section.getBlockState(pos.getX() & 15, y & 15, pos.getZ() & 15) : AIR;
                } else {
                    return AIR;
                }
            }
        } else {
            return AIR;
        }
    }

    public FluidState getFluidState(BlockPos pos) {
        return this.getBlockState(pos).getFluidState();
    }

    public BlockEntity getBlockEntity(BlockPos pos) {
        return null;
    }

    public int getMinBuildHeight() {
        return this.minY;
    }

    public int getHeight() {
        return this.height;
    }

    public int top(int x, int z) {
        LevelChunk chunk = this.chunkAt(x >> 4, z >> 4);
        return chunk == null ? Integer.MIN_VALUE : chunk.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x & 15, z & 15) + 1;
    }

    private LevelChunk chunkAt(int chunkX, int chunkZ) {
        long want = key(chunkX, chunkZ);
        if (want == this.recentKey) {
            return this.recent;
        }

        LevelChunk found = this.chunks.get(want);
        this.recentKey = want;
        this.recent = found;
        return found;
    }
}
