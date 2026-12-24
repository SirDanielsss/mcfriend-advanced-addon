/*
 * Порт 1.21.1 -> 1.16.5 (yarn), сверено javap:
 * - ServerLevel -> ServerWorld; LevelChunk -> WorldChunk; LevelChunkSection -> ChunkSection;
 *   PalettedContainer.write/read(buf) -> toPacket/fromPacket; getSerializedSize -> getPacketSize.
 * - getChunkSource().getChunkNow -> getChunkManager().getWorldChunk; getSection/getSectionIndexFromSectionY ->
 *   getSectionArray()[y] (нижняя секция 1.16.5 = 0); getMinSection/getMaxSection -> 0 / getHeight()>>4;
 *   getMinBuildHeight/getMaxBuildHeight -> 0 / getHeight() (низ мира 1.16.5 = 0, getBottomY ещё нет).
 * - new LevelChunkSection(container, biomes) -> копия секции целиком через toPacket/fromPacket
 *   (в 1.16.5 секции НЕ хранят биомы); recalcBlockCounts -> calculateCounts.
 * - Blocks.DEEPSLATE (1.17+) нет: ветка by<0 в 1.16.5 недостижима (низ мира 0), сланец = камень.
 * - DataLayer -> ChunkNibbleArray (getData -> asByteArray); isDefinitelyHomogenous флага нет —
 *   однородность проверяется сканом байт (результат тот же: {v}); LayerLightEventListener -> ChunkLightingView
 *   (getDataLayerData -> getLightSection, getLightValue -> getLightLevel); LightLayer -> LightType.
 * - SectionPos -> ChunkSectionPos (blockToSectionCoord -> getSectionCoord, asLong -> asLong, of -> from,
 *   y -> unpackY, minBlockX/Y/Z -> getMinX/Y/Z); MutableBlockPos -> BlockPos.Mutable.
 * - isSolidRender -> isOpaqueFullCube; defaultBlockState -> getDefaultState; FriendlyByteBuf -> PacketByteBuf.
 * - ResourceKey<Level> -> RegistryKey<World>; dimension() -> getRegistryKey(); getGameTime -> getTime;
 *   blockPosition -> getBlockPos; BlockPos.containing(vec) -> new BlockPos(Vec3d); getEyePosition -> getCameraPosVec(1);
 *   getId -> getEntityId; getBlockX/Y/Z -> MathHelper.floor(getX/Y/Z); Mth.floor -> MathHelper.floor.
 */
package net.donila.friend.okno;

import io.netty.buffer.Unpooled;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.RegistryKey;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkNibbleArray;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.light.ChunkLightingView;

public final class WorldAroundBorya {
    public static final int AROUND = 2;
    public static final int UP_DOWN = 1;
    static final int BOUND = 700000;
    static final long FLOOD_TIME_N_IN = 20L;
    static final Map<Integer, WorldAroundBorya.Seen> SAW = new HashMap<>();
    static final int POUR_MORE_TO = 32768;

    private WorldAroundBorya() {
    }

    public static boolean sawBorya(BoryaEntity borya, double x, double y, double z) {
        WorldAroundBorya.Seen in = SAW.get(borya.getEntityId());
        return in == null || in.saw(MathHelper.floor(x), MathHelper.floor(y), MathHelper.floor(z), false);
    }

    static boolean opens(ServerWorld world3, BlockState what, BlockPos where) {
        return what.isAir() || !what.getFluidState().isEmpty() || !what.isOpaqueFullCube(world3, where);
    }

    static WorldAroundBorya.Seen flood(ServerWorld world3, BoryaEntity borya, int sx, int sy, int sz) {
        int x0 = sx - 2 << 4;
        int y0 = sy - 1 << 4;
        int z0 = sz - 2 << 4;
        WorldAroundBorya.Seen in = new WorldAroundBorya.Seen(x0, y0, z0, 80, 48);
        ChunkSection[] sections = new ChunkSection[75];
        int maxSection = world3.getHeight() >> 4;

        for (int dx = 0; dx <= 4; dx++) {
            for (int dz = 0; dz <= 4; dz++) {
                WorldChunk chunk = world3.getChunkManager().getWorldChunk(sx - 2 + dx, sz - 2 + dz);

                for (int dy = 0; dy <= 2; dy++) {
                    int y = sy - 1 + dy;
                    if (chunk != null && y >= 0 && y < maxSection) {
                        sections[(dx * 3 + dy) * 5 + dz] = chunk.getSectionArray()[y];
                    }
                }
            }
        }

        int[] queue = new int[in.width * in.height * in.width];
        int head = 0;
        int tail = 0;
        BlockPos.Mutable p = new BlockPos.Mutable();

        for (BlockPos with : List.of(borya.getBlockPos(), new BlockPos(borya.getCameraPosVec(1.0F)))) {
            int i = in.where(with.getX(), with.getY(), with.getZ());
            if (i >= 0 && !in.flood2.get(i)) {
                in.flood2.set(i);
                queue[tail++] = i;
            }
        }

        int[][] sides = new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};

        while (head < tail) {
            int i = queue[head++];
            int dz = i % in.width;
            int dy = i / in.width % in.height;
            int dx = i / (in.width * in.height);

            for (int[] st : sides) {
                int nx = dx + st[0];
                int ny = dy + st[1];
                int nz = dz + st[2];
                if (nx >= 0 && ny >= 0 && nz >= 0 && nx < in.width && ny < in.height && nz < in.width) {
                    int j = (nx * in.height + ny) * in.width + nz;
                    if (!in.flood2.get(j)) {
                        ChunkSection section = sections[((nx >> 4) * 3 + (ny >> 4)) * 5 + (nz >> 4)];
                        if (section != null) {
                            BlockState what = section.getBlockState(nx & 15, ny & 15, nz & 15);
                            if (opens(world3, what, p.set(x0 + nx, y0 + ny, z0 + nz))) {
                                in.flood2.set(j);
                                queue[tail++] = j;
                            }
                        }
                    }
                }
            }
        }

        return in;
    }

    static boolean pourMore(ServerWorld world3, WorldAroundBorya.Seen in, ChunkSectionPos sp) {
        BlockPos.Mutable p = new BlockPos.Mutable();
        BlockPos.Mutable q = new BlockPos.Mutable();
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        int pourMore = 0;

        for (int y = 0; y < 16; y++) {
            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    int bx = sp.getMinX() + x;
                    int by = sp.getMinY() + y;
                    int bz = sp.getMinZ() + z;
                    int i = in.where(bx, by, bz);
                    if (i >= 0 && !in.flood2.get(i) && byFlood(in, bx, by, bz)) {
                        BlockState what = state(world3, q, bx, by, bz);
                        if (what != null && opens(world3, what, p.set(bx, by, bz))) {
                            in.flood2.set(i);
                            queue.add(new int[]{bx, by, bz});
                            pourMore++;
                        }
                    }
                }
            }
        }

        int[][] sides = new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};

        while (!queue.isEmpty() && pourMore < 32768) {
            int[] toward = queue.poll();

            for (int[] st : sides) {
                int nx = toward[0] + st[0];
                int ny = toward[1] + st[1];
                int nz = toward[2] + st[2];
                int j = in.where(nx, ny, nz);
                if (j >= 0 && !in.flood2.get(j)) {
                    BlockState what = state(world3, q, nx, ny, nz);
                    if (what != null && opens(world3, what, p.set(nx, ny, nz))) {
                        in.flood2.set(j);
                        queue.add(new int[]{nx, ny, nz});
                        pourMore++;
                    }
                }
            }
        }

        return pourMore > 0;
    }

    private static boolean byFlood(WorldAroundBorya.Seen in, int x, int y, int z) {
        return in.flood(x + 1, y, z) || in.flood(x - 1, y, z) || in.flood(x, y + 1, z) || in.flood(x, y - 1, z) || in.flood(x, y, z + 1) || in.flood(x, y, z - 1);
    }

    private static BlockState state(ServerWorld world3, BlockPos.Mutable q, int x, int y, int z) {
        if (y >= 0 && y < world3.getHeight()) {
            WorldChunk chunk = world3.getChunkManager().getWorldChunk(x >> 4, z >> 4);
            return chunk == null ? null : chunk.getBlockState(q.set(x, y, z));
        } else {
            return null;
        }
    }

    static ChunkSection hidden(ServerWorld world3, ChunkSection was, ChunkSectionPos sp, WorldAroundBorya.Seen in) {
        ChunkSection became = null;
        BlockPos.Mutable p = new BlockPos.Mutable();
        BlockState stone2 = Blocks.STONE.getDefaultState();
        // 1.21: DEEPSLATE для by<0. В 1.16.5 низ мира = 0, ветка недостижима; deepslate ещё не существует.
        BlockState slate = Blocks.STONE.getDefaultState();

        for (int y = 0; y < 16; y++) {
            int by = sp.getMinY() + y;
            BlockState inPlace = by < 0 ? slate : stone2;

            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    BlockState what = was.getBlockState(x, y, z);
                    int bx = sp.getMinX() + x;
                    int bz = sp.getMinZ() + z;
                    if (what != inPlace && !in.saw(bx, by, bz, opens(world3, what, p.set(bx, by, bz)))) {
                        if (became == null) {
                            became = copies(was);
                        }

                        became.setBlockState(x, y, z, inPlace, false);
                    }
                }
            }
        }

        if (became == null) {
            return was;
        }

        became.calculateCounts();
        return became;
    }

    /* 1.21: new LevelChunkSection(своя(getStates()), getBiomes()). В 1.16.5 секция без биомов,
     * конструктора от контейнера нет — копия целиком через пакетный round-trip (toPacket/fromPacket). */
    private static ChunkSection copies(ChunkSection was) {
        ChunkSection became = new ChunkSection(was.getYOffset());
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer(was.getPacketSize()));
        was.toPacket(buf);
        became.fromPacket(buf);
        return became;
    }

    public static BoryaWindowWorld what(WorldAroundBorya.Sent was, BoryaEntity borya) {
        if (!(borya.getEntityWorld() instanceof ServerWorld world3)) {
            return null;
        } else {
            if (was.borya != borya.getEntityId() || was.world3 != world3.getRegistryKey()) {
                was.piece2.clear();
                was.borya = borya.getEntityId();
                was.world3 = world3.getRegistryKey();
            }

            int sx = ChunkSectionPos.getSectionCoord(MathHelper.floor(borya.getX()));
            int sy = ChunkSectionPos.getSectionCoord(MathHelper.floor(borya.getY()));
            int sz = ChunkSectionPos.getSectionCoord(MathHelper.floor(borya.getZ()));
            long now2 = world3.getTime();
            long stands = borya.getBlockPos().asLong();
            boolean flooded = was.saw22 == null || was.sawWhere != stands || now2 - was.sawIn >= 20L || now2 < was.sawIn;
            if (flooded) {
                was.saw22 = flood(world3, borya, sx, sy, sz);
                was.sawWhere = stands;
                was.sawIn = now2;
                was.sawNumber++;
                SAW.put(borya.getEntityId(), was.saw22);
            }

            Map<Long, BoryaWindowWorld.Piece> raw = new HashMap<>();
            boolean poured = false;
            int maxSection = world3.getHeight() >> 4;

            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    WorldChunk chunk = world3.getChunkManager().getWorldChunk(sx + dx, sz + dz);
                    if (chunk != null) {
                        for (int dy = -1; dy <= 1; dy++) {
                            int y = sy + dy;
                            if (y >= 0 && y < maxSection) {
                                long where = ChunkSectionPos.asLong(sx + dx, y, sz + dz);
                                BoryaWindowWorld.Piece how = tookOff(world3, where, chunk.getSectionArray()[y]);
                                raw.put(where, how);
                                WorldAroundBorya.Snapshot previous = was.snapshot.get(where);
                                if (!flooded && was.saw22 != null && previous != null && previous.raw() != print(how)) {
                                    poured |= pourMore(world3, was.saw22, ChunkSectionPos.from(where));
                                }
                            }
                        }
                    }
                }
            }

            if (poured) {
                was.sawNumber++;
            }

            Set<Long> need2 = new HashSet<>();
            List<BoryaWindowWorld.Piece> piece2 = new ArrayList<>();
            int size = 0;

            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    WorldChunk chunk = world3.getChunkManager().getWorldChunk(sx + dx, sz + dz);
                    if (chunk != null) {
                        for (int dy = -1; dy <= 1; dy++) {
                            int y = sy + dy;
                            if (y >= 0 && y < maxSection) {
                                long where = ChunkSectionPos.asLong(sx + dx, y, sz + dz);
                                need2.add(where);
                                BoryaWindowWorld.Piece toward = tookOffForWindow(world3, chunk, where, was, raw.get(where));
                                int print = print(toward);
                                Integer previous = was.piece2.get(where);
                                if (previous == null || previous != print) {
                                    int weight = toward.block2().length + toward.sky().length + toward.lightN().length + 16;
                                    if (piece2.isEmpty() || size + weight <= 700000) {
                                        piece2.add(toward);
                                        size += weight;
                                        was.piece2.put(where, print);
                                    }
                                }
                            }
                        }
                    }
                }
            }

            long[] byTake = was.piece2.keySet().stream().filter(whereX -> !need2.contains(whereX)).mapToLong(Long::longValue).toArray();

            for (long where : byTake) {
                was.piece2.remove(where);
                was.snapshot.remove(where);
            }

            return piece2.isEmpty() && byTake.length == 0 ? null : new BoryaWindowWorld(borya.getEntityId(), piece2, byTake);
        }
    }

    static BoryaWindowWorld.Piece tookOffForWindow(ServerWorld world3, WorldChunk chunk, long where, WorldAroundBorya.Sent was) {
        return tookOffForWindow(world3, chunk, where, was, null);
    }

    static BoryaWindowWorld.Piece tookOffForWindow(ServerWorld world3, WorldChunk chunk, long where, WorldAroundBorya.Sent was, BoryaWindowWorld.Piece already) {
        ChunkSection section = chunk.getSectionArray()[ChunkSectionPos.unpackY(where)];
        BoryaWindowWorld.Piece how = already != null ? already : tookOff(world3, where, section);
        int raw = print(how);
        WorldAroundBorya.Snapshot previous = was.snapshot.get(where);
        if (previous != null && previous.raw() == raw && previous.flood() == was.sawNumber) {
            return previous.piece3();
        }

        ChunkSection hidden = was.saw22 == null ? section : hidden(world3, section, ChunkSectionPos.from(where), was.saw22);
        BoryaWindowWorld.Piece inWindow = hidden == section ? how : tookOff(world3, where, hidden);
        was.snapshot.put(where, new WorldAroundBorya.Snapshot(raw, was.sawNumber, inWindow));
        return inWindow;
    }

    public static BoryaWindowWorld.Piece tookOff(ServerWorld world3, WorldChunk chunk, long where) {
        return tookOff(world3, where, chunk.getSectionArray()[ChunkSectionPos.unpackY(where)]);
    }

    static BoryaWindowWorld.Piece tookOff(ServerWorld world3, long where, ChunkSection section) {
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer(section.getPacketSize()));
        section.toPacket(buf);
        byte[] block2 = new byte[buf.readableBytes()];
        buf.readBytes(block2);
        ChunkSectionPos sp = ChunkSectionPos.from(where);
        return new BoryaWindowWorld.Piece(where, block2, lightN(world3, LightType.SKY, sp), lightN(world3, LightType.BLOCK, sp));
    }

    static byte[] lightN(ServerWorld world3, LightType layer2, ChunkSectionPos sp) {
        ChunkLightingView listener = world3.getLightingProvider().get(layer2);
        ChunkNibbleArray data = listener.getLightSection(sp);
        byte[] bytes;
        if (data != null) {
            bytes = data.copy().asByteArray();
            // эквивалент DataLayer.isDefinitelyHomogenous: все нибблы равны -> один байт значения
            int v = bytes[0] & 15;
            boolean evenly = true;
            for (byte b : bytes) {
                if ((b & 15) != v || (b >> 4 & 15) != v) {
                    evenly = false;
                    break;
                }
            }
            if (evenly) {
                return new byte[]{(byte)v};
            }
        } else {
            if (layer2 == LightType.BLOCK) {
                return new byte[]{0};
            }

            bytes = new byte[2048];
            BlockPos.Mutable p = new BlockPos.Mutable();

            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    int v = listener.getLightLevel(p.set(sp.getMinX() + x, sp.getMinY(), sp.getMinZ() + z));

                    for (int y = 0; y < 16; y++) {
                        placed2(bytes, x, y, z, v);
                    }
                }
            }
        }

        byte first = bytes[0];
        if ((first) == (first >> 4 & 15)) {
            for (byte b : bytes) {
                if (b != first) {
                    return bytes;
                }
            }

            return new byte[]{(byte)(first)};
        } else {
            return bytes;
        }
    }

    static void placed2(byte[] bytes, int x, int y, int z, int v) {
        int i = y << 8 | z << 4 | x;
        int shift = (i) << 2;
        bytes[i >> 1] = (byte)(bytes[i >> 1] & ~(15 << shift) | (v) << shift);
    }

    static int print(BoryaWindowWorld.Piece toward) {
        return (Arrays.hashCode(toward.block2()) * 31 + Arrays.hashCode(toward.sky())) * 31 + Arrays.hashCode(toward.lightN());
    }

    static final class Seen {
        final int x0;
        final int y0;
        final int z0;
        final int width;
        final int height;
        final BitSet flood2;

        Seen(int x0, int y0, int z0, int width, int height) {
            this.x0 = x0;
            this.y0 = y0;
            this.z0 = z0;
            this.width = width;
            this.height = height;
            this.flood2 = new BitSet(width * height * width);
        }

        int where(int x, int y, int z) {
            int dx = x - this.x0;
            int dy = y - this.y0;
            int dz = z - this.z0;
            return dx >= 0 && dy >= 0 && dz >= 0 && dx < this.width && dy < this.height && dz < this.width ? (dx * this.height + dy) * this.width + dz : -1;
        }

        boolean flood(int x, int y, int z) {
            int i = this.where(x, y, z);
            return i >= 0 && this.flood2.get(i);
        }

        boolean saw(int x, int y, int z, boolean opens) {
            return this.flood(x, y, z)
                ? true
                : !opens
                    && (
                        this.flood(x + 1, y, z)
                            || this.flood(x - 1, y, z)
                            || this.flood(x, y + 1, z)
                            || this.flood(x, y - 1, z)
                            || this.flood(x, y, z + 1)
                            || this.flood(x, y, z - 1)
                    );
        }
    }

    public static final class Sent {
        int borya = -1;
        RegistryKey<World> world3;
        final Map<Long, Integer> piece2 = new HashMap<>();
        WorldAroundBorya.Seen saw22;
        long sawWhere = Long.MIN_VALUE;
        long sawIn = Long.MIN_VALUE;
        int sawNumber;
        final Map<Long, WorldAroundBorya.Snapshot> snapshot = new HashMap<>();
    }

    record Snapshot(int raw, int flood, BoryaWindowWorld.Piece piece3) {
    }
}