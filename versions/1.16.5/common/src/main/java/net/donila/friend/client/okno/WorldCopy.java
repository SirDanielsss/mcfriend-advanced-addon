/*
 * Decompiled with CFR 0.152.
 * Порт 1.21.1 -> 1.16.5 (yarn), сверено javap:
 * - ChunkSection(Registry<Biome>) (1.21) -> ChunkSection(int yOffset); readDataPacket -> fromPacket.
 *   В 1.16.5 секции НЕ хранят биомы (биомы на уровне чанка, BiomeArray); пакет секции = только блоки.
 *   место(): биом берётся из клиентского мира (getBiomeAccess) — отклонение, помечено в отчёте.
 * - ChunkNibbleArray(int) в 1.16.5 protected и принимает РАЗМЕР, не значение заполнения;
 *   заполнение нибблом делается вручную byte[2048].
 * - BlockView 1.16.5 без getBottomY; ColorResolver = net.minecraft.world.level.ColorResolver.
 * - blocksMovement() в 1.16.5 на Material, не на BlockState.
 * - MatchException (Java 21) не компилируется под release 16 -> обычный switch.
 * - RegistryKeys.BIOME (1.21) -> Registry.BIOME_KEY.
 */
package net.donila.friend.client.okno;

import net.donila.friend.platform.ClientOnly;

import io.netty.buffer.Unpooled;
import java.util.Arrays;
import java.util.Iterator;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongCollection;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.donila.friend.okno.BoryaWindowWorld;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.fluid.FluidState;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockRenderView;
import net.minecraft.world.LightType;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkNibbleArray;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.light.LightingProvider;
import net.minecraft.world.level.ColorResolver;

@ClientOnly
public final class WorldCopy
implements BlockRenderView {
    public static final WorldCopy HE = new WorldCopy();
    private final Long2ObjectOpenHashMap<Piece> piece2 = new Long2ObjectOpenHashMap();
    final LongOpenHashSet dirty = new LongOpenHashSet();
    final LongArrayList cleared = new LongArrayList();
    private final Long2IntOpenHashMap top2 = new Long2IntOpenHashMap();
    private int borya = -1;
    private long lastWhere = Long.MIN_VALUE;
    private Piece last;

    private WorldCopy() {
    }

    static void accepted2(BoryaWindowWorld m) {
        MinecraftClient game = MinecraftClient.getInstance();
        if (game.world == null || !(game.currentScreen instanceof BoryaWindowScreen)) {
            return;
        }
        HE.take2(m, (Registry<Biome>)game.world.getRegistryManager().get(Registry.BIOME_KEY));
    }

    /*
     * Параметр места сохранён для совместимости формы; в 1.16.5 ChunkSection биомов не содержит,
     * биом для место() читается из клиентского мира (та же карта вокруг Бори).
     */
    void take2(BoryaWindowWorld m, Registry<Biome> place2) {
        if (m.borya() != this.borya) {
            this.clearAway();
            this.borya = m.borya();
        }
        for (long where : m.byTake()) {
            if (this.piece2.remove(where) == null) continue;
            this.cleared.add(where);
            this.dirty.remove(where);
            this.neighbor(where);
        }
        Iterator<BoryaWindowWorld.Piece> iterator = m.piece2().iterator();
        while (iterator.hasNext()) {
            BoryaWindowWorld.Piece toward = iterator.next();
            ChunkSection section = new ChunkSection(ChunkSectionPos.unpackY(toward.where()));
            try {
                section.fromPacket(new PacketByteBuf(Unpooled.wrappedBuffer((byte[])toward.block2())));
            }
            catch (RuntimeException e) {
                continue;
            }
            this.piece2.put(toward.where(), new Piece(section, WorldCopy.layer2(toward.sky()), WorldCopy.layer2(toward.lightN())));
            this.dirty.add(toward.where());
            this.neighbor(toward.where());
        }
        this.lastWhere = Long.MIN_VALUE;
        this.last = null;
        this.top2.clear();
    }

    private void neighbor(long where) {
        for (Direction d : Direction.values()) {
            long neighbor = ChunkSectionPos.offset(where, d);
            if (!this.piece2.containsKey(neighbor)) continue;
            this.dirty.add(neighbor);
        }
    }

    /*
     * 1.16.5: ChunkNibbleArray(byte[2048]) публичный; заполняющий конструктор protected и про размер.
     * Семантика 1.21 (заполнить нибблом значения) воспроизводится вручную.
     */
    private static ChunkNibbleArray layer2(byte[] b) {
        if (b.length == 2048) {
            return new ChunkNibbleArray(b);
        }
        int v = b.length > 0 ? b[0] & 0xF : 0;
        byte[] full = new byte[2048];
        Arrays.fill(full, (byte)((v << 4) | v));
        return new ChunkNibbleArray(full);
    }

    void clearAway() {
        this.cleared.addAll((LongCollection)this.piece2.keySet());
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

    ChunkSection section(long where) {
        Piece toward = (Piece)this.piece2.get(where);
        return toward == null ? null : toward.block2;
    }

    private Piece piece3(int x, int y, int z) {
        long where = ChunkSectionPos.asLong(x >> 4, y >> 4, z >> 4);
        if (where != this.lastWhere) {
            this.last = (Piece)this.piece2.get(where);
            this.lastWhere = where;
        }
        return this.last;
    }

    int top(int x, int z) {
        long key = (long)x << 32 ^ (long)z & 0xFFFFFFFFL;
        if (this.top2.containsKey(key)) {
            return this.top2.get(key);
        }
        int sx = x >> 4;
        int sz = z >> 4;
        int lower = Integer.MAX_VALUE;
        int top = Integer.MIN_VALUE;
        LongIterator longIterator = this.piece2.keySet().iterator();
        while (longIterator.hasNext()) {
            long where = (Long)longIterator.next();
            if (ChunkSectionPos.unpackX(where) != sx || ChunkSectionPos.unpackZ(where) != sz) continue;
            lower = Math.min(lower, ChunkSectionPos.unpackY(where));
            top = Math.max(top, ChunkSectionPos.unpackY(where));
        }
        int answer = lower == Integer.MAX_VALUE ? Integer.MIN_VALUE : lower << 4;
        block1: for (int sy = top; sy >= lower && lower != Integer.MAX_VALUE; --sy) {
            Piece toward = (Piece)this.piece2.get(ChunkSectionPos.asLong(sx, sy, sz));
            if (toward == null) continue;
            for (int ly = 15; ly >= 0; --ly) {
                BlockState block = toward.block2.getBlockState(x & 0xF, ly, z & 0xF);
                if (!block.getMaterial().blocksMovement() && block.getFluidState().isEmpty()) continue;
                answer = (sy << 4) + ly + 1;
                break block1;
            }
        }
        this.top2.put(key, answer);
        return answer;
    }

    /*
     * Отклонение 1.16.5: биомов в пакете секций нет (секции 1.16.5 хранят только блоки);
     * биом читается из клиентского мира в той же точке. Для другого измерения Бори биом
     * может не совпасть с серверным (влияет только на цвет неба/воды/осадки в окне).
     */
    Biome place3(int x, int y, int z) {
        Piece toward = this.piece3(x, y, z);
        if (toward == null) {
            return null;
        }
        MinecraftClient game = MinecraftClient.getInstance();
        if (game.world == null) {
            return null;
        }
        return game.world.getBiomeAccess().getBiome(new BlockPos(x, y, z));
    }

    public boolean exists(BlockPos p) {
        return this.piece3(p.getX(), p.getY(), p.getZ()) != null;
    }

    public BlockState getBlockState(BlockPos pos) {
        Piece toward = this.piece3(pos.getX(), pos.getY(), pos.getZ());
        return toward == null ? Blocks.AIR.getDefaultState() : toward.block2.getBlockState(pos.getX() & 0xF, pos.getY() & 0xF, pos.getZ() & 0xF);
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

    public float getBrightness(Direction direction, boolean shaded) {
        if (!shaded) {
            return 1.0f;
        }
        switch (direction) {
            case DOWN: return 0.5f;
            case UP: return 1.0f;
            case NORTH:
            case SOUTH: return 0.8f;
            case WEST:
            case EAST: return 0.6f;
            default: throw new IllegalStateException("неизвестное направление: " + direction);
        }
    }

    public LightingProvider getLightingProvider() {
        MinecraftClient game = MinecraftClient.getInstance();
        return game.world != null ? game.world.getLightingProvider() : null;
    }

    public int getLightLevel(LightType type, BlockPos pos) {
        Piece toward = this.piece3(pos.getX(), pos.getY(), pos.getZ());
        if (toward == null) {
            return type == LightType.SKY ? 15 : 0;
        }
        return (type == LightType.SKY ? toward.sky : toward.lightN).get(pos.getX() & 0xF, pos.getY() & 0xF, pos.getZ() & 0xF);
    }

    public int getBaseLightLevel(BlockPos pos, int ambientDarkness) {
        return Math.max(this.getLightLevel(LightType.BLOCK, pos), this.getLightLevel(LightType.SKY, pos) - ambientDarkness);
    }

    public int getColor(BlockPos pos, ColorResolver colorResolver) {
        int r = 0;
        int g = 0;
        int b = 0;
        int n = 0;
        for (int dx = -2; dx <= 2; ++dx) {
            for (int dz = -2; dz <= 2; ++dz) {
                Biome place3 = this.place3(pos.getX() + dx, pos.getY(), pos.getZ() + dz);
                if (place3 == null) continue;
                int c = colorResolver.getColor(place3, (double)(pos.getX() + dx), (double)(pos.getZ() + dz));
                r += c >> 16 & 0xFF;
                g += c >> 8 & 0xFF;
                b += c & 0xFF;
                ++n;
            }
        }
        if (n == 0) {
            return 0xFFFFFF;
        }
        return r / n << 16 | g / n << 8 | b / n;
    }

    @ClientOnly
    private record Piece(ChunkSection block2, ChunkNibbleArray sky, ChunkNibbleArray lightN) {
    }
}
