/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.move;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

public final class Snapshot
implements BlockView {
    private static final BlockState AIR = Blocks.AIR.getDefaultState();
    private static final BlockState UNKNOWN = Blocks.BARRIER.getDefaultState();
    private final Map<Long, WorldChunk> chunks;
    private final int minY;
    private final int height;
    private final boolean ultraWarm;
    private int unknown;
    private WorldChunk recent;
    private long recentKey = Long.MIN_VALUE;

    private Snapshot(Map<Long, WorldChunk> chunks, int minY, int height, boolean ultraWarm) {
        this.chunks = chunks;
        this.minY = minY;
        this.height = height;
        this.ultraWarm = ultraWarm;
    }

    public boolean ultraWarm() {
        return this.ultraWarm;
    }

    public ChunkSection section(int sectionX, int sectionY, int sectionZ) {
        WorldChunk chunk = this.chunkAt(sectionX, sectionZ);
        if (chunk == null) {
            return null;
        }
        ChunkSection[] sections = chunk.getSectionArray();
        int index = sectionY;
        if (index < 0 || index >= sections.length) {
            return null;
        }
        ChunkSection section = sections[index];
        return section == null || section.isEmpty() ? null : section;
    }

    public static Snapshot around(World level, BlockPos centre, int radius) {
        int fromX = centre.getX() - radius >> 4;
        int toX = centre.getX() + radius >> 4;
        int fromZ = centre.getZ() - radius >> 4;
        int toZ = centre.getZ() + radius >> 4;
        HashMap<Long, WorldChunk> taken = new HashMap<Long, WorldChunk>();
        for (int x = fromX; x <= toX; ++x) {
            for (int z = fromZ; z <= toZ; ++z) {
                WorldChunk chunk = level.getChunkManager().getWorldChunk(x, z, false);
                if (!(chunk instanceof WorldChunk)) continue;
                WorldChunk full = chunk;
                taken.put(Snapshot.key(x, z), full);
            }
        }
        return new Snapshot(taken, 0, level.getHeight(), level.getDimension().isUltrawarm());
    }

    public int unknown() {
        return this.unknown;
    }

    public int size() {
        return this.chunks.size();
    }

    private static long key(int chunkX, int chunkZ) {
        return (long)chunkX << 32 ^ (long)chunkZ & 0xFFFFFFFFL;
    }

    public BlockState getBlockState(BlockPos pos) {
        int y = pos.getY();
        if (y < this.minY || y >= this.minY + this.height) {
            return AIR;
        }
        WorldChunk chunk = this.chunkAt(pos.getX() >> 4, pos.getZ() >> 4);
        if (chunk == null) {
            ++this.unknown;
            return UNKNOWN;
        }
        ChunkSection[] sections = chunk.getSectionArray();
        int index = y >> 4;
        if (index < 0 || index >= sections.length) {
            return AIR;
        }
        ChunkSection section = sections[index];
        if (section == null || section.isEmpty()) {
            return AIR;
        }
        return section.getBlockState(pos.getX() & 0xF, y & 0xF, pos.getZ() & 0xF);
    }

    public FluidState getFluidState(BlockPos pos) {
        return this.getBlockState(pos).getFluidState();
    }

    public BlockEntity getBlockEntity(BlockPos pos) {
        return null;
    }

    public int getBottomY() {
        return this.minY;
    }

    public int getHeight() {
        return this.height;
    }

    public int top(int x, int z) {
        WorldChunk chunk = this.chunkAt(x >> 4, z >> 4);
        return chunk == null ? Integer.MIN_VALUE : chunk.sampleHeightmap(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x & 0xF, z & 0xF) + 1;
    }

    private WorldChunk chunkAt(int chunkX, int chunkZ) {
        long want = Snapshot.key(chunkX, chunkZ);
        if (want == this.recentKey) {
            return this.recent;
        }
        WorldChunk found = this.chunks.get(want);
        this.recentKey = want;
        this.recent = found;
        return found;
    }
}

