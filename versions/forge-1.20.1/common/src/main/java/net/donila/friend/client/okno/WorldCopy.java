package net.donila.friend.client.okno;

import net.donila.friend.platform.ClientOnly;

import io.netty.buffer.Unpooled;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.donila.friend.okno.BoryaWindowWorld;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;

@ClientOnly
public final class WorldCopy implements BlockAndTintGetter {
    public static final WorldCopy HE = new WorldCopy();
    private final Long2ObjectOpenHashMap<WorldCopy.Piece> piece2 = new Long2ObjectOpenHashMap();
    final LongOpenHashSet dirty = new LongOpenHashSet();
    final LongArrayList cleared = new LongArrayList();
    private final Long2IntOpenHashMap top2 = new Long2IntOpenHashMap();
    private int borya = -1;
    private long lastWhere = Long.MIN_VALUE;
    private WorldCopy.Piece last;

    private WorldCopy() {
    }

    static void accepted2(BoryaWindowWorld m) {
        Minecraft game = Minecraft.getInstance();
        if (game.level != null && game.screen instanceof BoryaWindowScreen) {
            HE.take2(m, game.level.registryAccess().registryOrThrow(Registries.BIOME));
        }
    }

    void take2(BoryaWindowWorld m, Registry<Biome> place2) {
        if (m.borya() != this.borya) {
            this.clearAway();
            this.borya = m.borya();
        }

        for (long where : m.byTake()) {
            if (this.piece2.remove(where) != null) {
                this.cleared.add(where);
                this.dirty.remove(where);
                this.neighbor(where);
            }
        }

        for (BoryaWindowWorld.Piece toward : m.piece2()) {
            LevelChunkSection section = new LevelChunkSection(place2);

            try {
                section.read(new FriendlyByteBuf(Unpooled.wrappedBuffer(toward.block2())));
            } catch (RuntimeException e) {
                continue;
            }

            this.piece2.put(toward.where(), new WorldCopy.Piece(section, layer2(toward.sky()), layer2(toward.lightN())));
            this.dirty.add(toward.where());
            this.neighbor(toward.where());
        }

        this.lastWhere = Long.MIN_VALUE;
        this.last = null;
        this.top2.clear();
    }

    private void neighbor(long where) {
        for (Direction d : Direction.values()) {
            long neighbor = SectionPos.offset(where, d);
            if (this.piece2.containsKey(neighbor)) {
                this.dirty.add(neighbor);
            }
        }
    }

    private static DataLayer layer2(byte[] b) {
        return b.length == 2048 ? new DataLayer(b) : new DataLayer(b.length > 0 ? b[0] & 15 : 0);
    }

    void clearAway() {
        this.cleared.addAll(this.piece2.keySet());
        this.piece2.clear();
        this.dirty.clear();
        this.borya = -1;
        this.top2.clear();
        this.lastWhere = Long.MIN_VALUE;
        this.last = null;
    }

    boolean exists(long where) {
        return this.piece2.containsKey(where);
    }

    LevelChunkSection section(long where) {
        WorldCopy.Piece toward = (WorldCopy.Piece)this.piece2.get(where);
        return toward == null ? null : toward.block2;
    }

    private WorldCopy.Piece piece3(int x, int y, int z) {
        long where = SectionPos.asLong(x >> 4, y >> 4, z >> 4);
        if (where != this.lastWhere) {
            this.last = (WorldCopy.Piece)this.piece2.get(where);
            this.lastWhere = where;
        }

        return this.last;
    }

    int top(int x, int z) {
        long key = (long)x << 32 ^ z & 4294967295L;
        if (this.top2.containsKey(key)) {
            return this.top2.get(key);
        }

        int sx = x >> 4;
        int sz = z >> 4;
        int lower = Integer.MAX_VALUE;
        int top = Integer.MIN_VALUE;
        LongIterator answer = this.piece2.keySet().iterator();

        while (answer.hasNext()) {
            long where = (Long)answer.next();
            if (SectionPos.x(where) == sx && SectionPos.z(where) == sz) {
                lower = Math.min(lower, SectionPos.y(where));
                top = Math.max(top, SectionPos.y(where));
            }
        }

        int answerValue = lower == Integer.MAX_VALUE ? Integer.MIN_VALUE : lower << 4;

        label51:
        for (int sy = top; sy >= lower && lower != Integer.MAX_VALUE; sy--) {
            WorldCopy.Piece toward = (WorldCopy.Piece)this.piece2.get(SectionPos.asLong(sx, sy, sz));
            if (toward != null) {
                for (int ly = 15; ly >= 0; ly--) {
                    BlockState block = toward.block2.getBlockState(x & 15, ly, z & 15);
                    if (block.blocksMotion() || !block.getFluidState().isEmpty()) {
                        answerValue = (sy << 4) + ly + 1;
                        break label51;
                    }
                }
            }
        }

        this.top2.put(key, answerValue);
        return answerValue;
    }

    Biome place3(int x, int y, int z) {
        WorldCopy.Piece toward = this.piece3(x, y, z);
        // 1.20.1 не маскирует координаты внутри секции (в 1.21 маска была в самом getNoiseBiome),
          // поэтому квартирные координаты считаются от координат внутри секции, а не от мировых.
          return toward == null ? null : (Biome)toward.block2.getNoiseBiome((x & 15) >> 2, (y & 15) >> 2, (z & 15) >> 2).value();
    }

    public boolean exists(BlockPos p) {
        return this.piece3(p.getX(), p.getY(), p.getZ()) != null;
    }

    public BlockState getBlockState(BlockPos pos) {
        WorldCopy.Piece toward = this.piece3(pos.getX(), pos.getY(), pos.getZ());
        return toward == null ? Blocks.AIR.defaultBlockState() : toward.block2.getBlockState(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15);
    }

    public FluidState getFluidState(BlockPos pos) {
        return this.getBlockState(pos).getFluidState();
    }

    public BlockEntity getBlockEntity(BlockPos pos) {
        return null;
    }

    public int getHeight() {
        return 4096;
    }

    public int getMinBuildHeight() {
        return -2048;
    }

    public float getShade(Direction direction, boolean shaded) {
        if (!shaded) {
            return 1.0F;
        }

        return switch (direction) {
            case DOWN -> 0.5F;
            case UP -> 1.0F;
            case NORTH, SOUTH -> 0.8F;
            case WEST, EAST -> 0.6F;
            default -> throw new IllegalStateException("неизвестная сторона: " + direction);
        };
    }

    public LevelLightEngine getLightEngine() {
        Minecraft game = Minecraft.getInstance();
        return game.level != null ? game.level.getLightEngine() : null;
    }

    public int getBrightness(LightLayer type, BlockPos pos) {
        WorldCopy.Piece toward = this.piece3(pos.getX(), pos.getY(), pos.getZ());
        if (toward == null) {
            return type == LightLayer.SKY ? 15 : 0;
        } else {
            return (type == LightLayer.SKY ? toward.sky : toward.lightN).get(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15);
        }
    }

    public int getRawBrightness(BlockPos pos, int ambientDarkness) {
        return Math.max(this.getBrightness(LightLayer.BLOCK, pos), this.getBrightness(LightLayer.SKY, pos) - ambientDarkness);
    }

    public int getBlockTint(BlockPos pos, ColorResolver colorResolver) {
        int r = 0;
        int g = 0;
        int b = 0;
        int n = 0;

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                Biome place3 = this.place3(pos.getX() + dx, pos.getY(), pos.getZ() + dz);
                if (place3 != null) {
                    int c = colorResolver.getColor(place3, pos.getX() + dx, pos.getZ() + dz);
                    r += c >> 16 & 0xFF;
                    g += c >> 8 & 0xFF;
                    b += c & 0xFF;
                    n++;
                }
            }
        }

        return n == 0 ? 16777215 : r / n << 16 | g / n << 8 | b / n;
    }

    @ClientOnly
    private record Piece(LevelChunkSection block2, DataLayer sky, DataLayer lightN) {
    }
}
