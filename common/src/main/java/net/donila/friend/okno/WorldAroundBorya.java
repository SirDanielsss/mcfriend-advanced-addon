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
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.lighting.LayerLightEventListener;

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
        WorldAroundBorya.Seen in = SAW.get(borya.getId());
        return in == null || in.saw(Mth.floor(x), Mth.floor(y), Mth.floor(z), false);
    }

    static boolean opens(ServerLevel world3, BlockState what, BlockPos where) {
        return what.isAir() || !what.getFluidState().isEmpty() || !what.isSolidRender(world3, where);
    }

    static WorldAroundBorya.Seen flood(ServerLevel world3, BoryaEntity borya, int sx, int sy, int sz) {
        int x0 = sx - 2 << 4;
        int y0 = sy - 1 << 4;
        int z0 = sz - 2 << 4;
        WorldAroundBorya.Seen in = new WorldAroundBorya.Seen(x0, y0, z0, 80, 48);
        LevelChunkSection[] sections = new LevelChunkSection[75];

        for (int dx = 0; dx <= 4; dx++) {
            for (int dz = 0; dz <= 4; dz++) {
                LevelChunk chunk = world3.getChunkSource().getChunkNow(sx - 2 + dx, sz - 2 + dz);

                for (int dy = 0; dy <= 2; dy++) {
                    int y = sy - 1 + dy;
                    if (chunk != null && y >= world3.getMinSection() && y < world3.getMaxSection()) {
                        sections[(dx * 3 + dy) * 5 + dz] = chunk.getSection(chunk.getSectionIndexFromSectionY(y));
                    }
                }
            }
        }

        int[] queue = new int[in.width * in.height * in.width];
        int head = 0;
        int tail = 0;
        MutableBlockPos p = new MutableBlockPos();

        for (BlockPos with : List.of(borya.blockPosition(), BlockPos.containing(borya.getEyePosition()))) {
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
                        LevelChunkSection section = sections[((nx >> 4) * 3 + (ny >> 4)) * 5 + (nz >> 4)];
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

    static boolean pourMore(ServerLevel world3, WorldAroundBorya.Seen in, SectionPos sp) {
        MutableBlockPos p = new MutableBlockPos();
        MutableBlockPos q = new MutableBlockPos();
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        int pourMore = 0;

        for (int y = 0; y < 16; y++) {
            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    int bx = sp.minBlockX() + x;
                    int by = sp.minBlockY() + y;
                    int bz = sp.minBlockZ() + z;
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

    private static BlockState state(ServerLevel world3, MutableBlockPos q, int x, int y, int z) {
        if (y >= world3.getMinBuildHeight() && y < world3.getMaxBuildHeight()) {
            LevelChunk chunk = world3.getChunkSource().getChunkNow(x >> 4, z >> 4);
            return chunk == null ? null : chunk.getBlockState(q.set(x, y, z));
        } else {
            return null;
        }
    }

    static LevelChunkSection hidden(ServerLevel world3, LevelChunkSection was, SectionPos sp, WorldAroundBorya.Seen in) {
        LevelChunkSection became = null;
        MutableBlockPos p = new MutableBlockPos();
        BlockState stone2 = Blocks.STONE.defaultBlockState();
        BlockState slate = Blocks.DEEPSLATE.defaultBlockState();

        for (int y = 0; y < 16; y++) {
            int by = sp.minBlockY() + y;
            BlockState inPlace = by < 0 ? slate : stone2;

            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    BlockState what = was.getBlockState(x, y, z);
                    int bx = sp.minBlockX() + x;
                    int bz = sp.minBlockZ() + z;
                    if (what != inPlace && !in.saw(bx, by, bz, opens(world3, what, p.set(bx, by, bz)))) {
                        if (became == null) {
                            became = new LevelChunkSection(own2(was.getStates()), was.getBiomes());
                        }

                        became.setBlockState(x, y, z, inPlace, false);
                    }
                }
            }
        }

        if (became == null) {
            return was;
        }

        became.recalcBlockCounts();
        return became;
    }

    private static PalettedContainer<BlockState> own2(PalettedContainer<BlockState> was) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer(was.getSerializedSize()));
        was.write(buf);
        PalettedContainer<BlockState> became = was.recreate();
        became.read(buf);
        return became;
    }

    public static BoryaWindowWorld what(WorldAroundBorya.Sent was, BoryaEntity borya) {
        if (!(borya.level() instanceof ServerLevel world3)) {
            return null;
        } else {
            if (was.borya != borya.getId() || was.world3 != world3.dimension()) {
                was.piece2.clear();
                was.borya = borya.getId();
                was.world3 = world3.dimension();
            }

            int sx = SectionPos.blockToSectionCoord(borya.getBlockX());
            int sy = SectionPos.blockToSectionCoord(borya.getBlockY());
            int sz = SectionPos.blockToSectionCoord(borya.getBlockZ());
            long now2 = world3.getGameTime();
            long stands = borya.blockPosition().asLong();
            boolean flooded = was.saw22 == null || was.sawWhere != stands || now2 - was.sawIn >= 20L || now2 < was.sawIn;
            if (flooded) {
                was.saw22 = flood(world3, borya, sx, sy, sz);
                was.sawWhere = stands;
                was.sawIn = now2;
                was.sawNumber++;
                SAW.put(borya.getId(), was.saw22);
            }

            Map<Long, BoryaWindowWorld.Piece> raw = new HashMap<>();
            boolean poured = false;

            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    LevelChunk chunk = world3.getChunkSource().getChunkNow(sx + dx, sz + dz);
                    if (chunk != null) {
                        for (int dy = -1; dy <= 1; dy++) {
                            int y = sy + dy;
                            if (y >= world3.getMinSection() && y < world3.getMaxSection()) {
                                long where = SectionPos.asLong(sx + dx, y, sz + dz);
                                BoryaWindowWorld.Piece how = tookOff(world3, where, chunk.getSection(chunk.getSectionIndexFromSectionY(y)));
                                raw.put(where, how);
                                WorldAroundBorya.Snapshot previous = was.snapshot.get(where);
                                if (!flooded && was.saw22 != null && previous != null && previous.raw() != print(how)) {
                                    poured |= pourMore(world3, was.saw22, SectionPos.of(where));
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
                    LevelChunk chunk = world3.getChunkSource().getChunkNow(sx + dx, sz + dz);
                    if (chunk != null) {
                        for (int dy = -1; dy <= 1; dy++) {
                            int y = sy + dy;
                            if (y >= world3.getMinSection() && y < world3.getMaxSection()) {
                                long where = SectionPos.asLong(sx + dx, y, sz + dz);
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

            return piece2.isEmpty() && byTake.length == 0 ? null : new BoryaWindowWorld(borya.getId(), piece2, byTake);
        }
    }

    static BoryaWindowWorld.Piece tookOffForWindow(ServerLevel world3, LevelChunk chunk, long where, WorldAroundBorya.Sent was) {
        return tookOffForWindow(world3, chunk, where, was, null);
    }

    static BoryaWindowWorld.Piece tookOffForWindow(ServerLevel world3, LevelChunk chunk, long where, WorldAroundBorya.Sent was, BoryaWindowWorld.Piece already) {
        LevelChunkSection section = chunk.getSection(chunk.getSectionIndexFromSectionY(SectionPos.y(where)));
        BoryaWindowWorld.Piece how = already != null ? already : tookOff(world3, where, section);
        int raw = print(how);
        WorldAroundBorya.Snapshot previous = was.snapshot.get(where);
        if (previous != null && previous.raw() == raw && previous.flood() == was.sawNumber) {
            return previous.piece3();
        }

        LevelChunkSection hidden = was.saw22 == null ? section : hidden(world3, section, SectionPos.of(where), was.saw22);
        BoryaWindowWorld.Piece inWindow = hidden == section ? how : tookOff(world3, where, hidden);
        was.snapshot.put(where, new WorldAroundBorya.Snapshot(raw, was.sawNumber, inWindow));
        return inWindow;
    }

    public static BoryaWindowWorld.Piece tookOff(ServerLevel world3, LevelChunk chunk, long where) {
        return tookOff(world3, where, chunk.getSection(chunk.getSectionIndexFromSectionY(SectionPos.y(where))));
    }

    static BoryaWindowWorld.Piece tookOff(ServerLevel world3, long where, LevelChunkSection section) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer(section.getSerializedSize()));
        section.write(buf);
        byte[] block2 = new byte[buf.readableBytes()];
        buf.readBytes(block2);
        SectionPos sp = SectionPos.of(where);
        return new BoryaWindowWorld.Piece(where, block2, lightN(world3, LightLayer.SKY, sp), lightN(world3, LightLayer.BLOCK, sp));
    }

    static byte[] lightN(ServerLevel world3, LightLayer layer2, SectionPos sp) {
        LayerLightEventListener listener = world3.getLightEngine().getLayerListener(layer2);
        DataLayer data = listener.getDataLayerData(sp);
        byte[] bytes;
        if (data != null) {
            if (data.isDefinitelyHomogenous()) {
                return new byte[]{(byte)data.get(0, 0, 0)};
            }

            bytes = data.copy().getData();
        } else {
            if (layer2 == LightLayer.BLOCK) {
                return new byte[]{0};
            }

            bytes = new byte[2048];
            MutableBlockPos p = new MutableBlockPos();

            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    int v = listener.getLightValue(p.set(sp.minBlockX() + x, sp.minBlockY(), sp.minBlockZ() + z));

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
        ResourceKey<Level> world3;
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
