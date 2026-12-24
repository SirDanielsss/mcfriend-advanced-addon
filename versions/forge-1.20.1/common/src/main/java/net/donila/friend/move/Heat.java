package net.donila.friend.move;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.core.SectionPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public final class Heat implements Hazard {
    public static final int REACH = 3;
    public static final int MARGIN = 5;
    public static final int COLD = 6;
    private static final int AHEAD_TICKS = 60;
    private static final double[] TOLL = new double[]{100.0, 20.0, 8.0, 3.0};
    public static final Heat NONE = new Heat(null, null, false);
    private static final Predicate<BlockState> HOT = Heat::hot;
    private static final byte[] COLD_FIELD = new byte[0];
    private static final long[] NOTHING = new long[0];
    private final BlockGetter level;
    private final Heat.Sections sections;
    private final int dropOff;
    private final int steps;
    private final Map<Long, long[]> sources = new HashMap<>();
    private final Set<Long> future = new HashSet<>();
    private final Map<Long, byte[]> fields = new HashMap<>();

    private Heat(BlockGetter level, Heat.Sections sections, boolean ultraWarm) {
        this.level = level;
        this.sections = sections;
        this.dropOff = ultraWarm ? 1 : 2;
        this.steps = Math.max(1, 60 / (ultraWarm ? 10 : 30));
    }

    public static Heat of(BlockGetter level) {
        if (level instanceof Snapshot snapshot) {
            return new Heat(level, snapshot::section, snapshot.ultraWarm());
        } else {
            return level instanceof Level live && !live.isClientSide()
                ? new Heat(level, (x, y, z) -> section(live, x, y, z), live.dimensionType().ultraWarm())
                : NONE;
        }
    }

    private static LevelChunkSection section(Level level, int sectionX, int sectionY, int sectionZ) {
        ChunkAccess chunk = level.getChunkSource().getChunk(sectionX, sectionZ, false);
        if (!(chunk instanceof LevelChunk full)) {
            return null;
        } else {
            LevelChunkSection[] all = full.getSections();
            int index = full.getSectionIndexFromSectionY(sectionY);
            if (index >= 0 && index < all.length) {
                LevelChunkSection section = all[index];
                return section != null && !section.hasOnlyAir() ? section : null;
            } else {
                return null;
            }
        }
    }

    private static boolean hot(BlockState state) {
        return state.getFluidState().is(FluidTags.LAVA) || state.is(Blocks.FIRE) || state.is(Blocks.SOUL_FIRE);
    }

    public int at(BlockPos pos) {
        if (this.sections == null) {
            return 6;
        }

        byte[] field = this.field(pos.getX() >> 4, pos.getY() >> 4, pos.getZ() >> 4);
        return field == COLD_FIELD ? 6 : field[index(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15)];
    }

    @Override
    public int body(BlockPos feet) {
        return Math.min(this.at(feet), this.at(feet.above()));
    }

    @Override
    public double toll(BlockPos feet, double walkCost) {
        int heat = this.body(feet);
        return heat > 3 ? 0.0 : TOLL[heat] * walkCost;
    }

    private static int index(int x, int y, int z) {
        return y << 8 | z << 4 | x;
    }

    private byte[] field(int sectionX, int sectionY, int sectionZ) {
        long key = SectionPos.asLong(sectionX, sectionY, sectionZ);
        byte[] known = this.fields.get(key);
        if (known != null) {
            return known;
        }

        int pad = 6;
        int size = 16 + 2 * pad;
        int baseX = (sectionX << 4) - pad;
        int baseY = (sectionY << 4) - pad;
        int baseZ = (sectionZ << 4) - pad;
        byte[] far = null;
        byte[] open = null;
        IntArrayList[] wave = null;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    for (long packed : this.sources(sectionX + dx, sectionY + dy, sectionZ + dz)) {
                        int x = BlockPos.getX(packed) - baseX;
                        int y = BlockPos.getY(packed) - baseY;
                        int z = BlockPos.getZ(packed) - baseZ;
                        if (x >= 0 && y >= 0 && z >= 0 && x < size && y < size && z < size) {
                            if (far == null) {
                                far = new byte[size * size * size];
                                open = new byte[far.length];
                                Arrays.fill(far, (byte)6);
                                wave = new IntArrayList[6];

                                for (int i = 0; i <= 5; i++) {
                                    wave[i] = new IntArrayList();
                                }
                            }

                            int start = this.future.contains(packed) ? 1 : 0;
                            int i = (y * size + z) * size + x;
                            if (start < far[i]) {
                                far[i] = (byte)start;
                                wave[start].add(i);
                            }
                        }
                    }
                }
            }
        }

        if (far == null) {
            this.fields.put(key, COLD_FIELD);
            return COLD_FIELD;
        }

        MutableBlockPos cell = new MutableBlockPos();

        for (int level = 0; level < 5; level++) {
            IntArrayList now = wave[level];

            for (int k = 0; k < now.size(); k++) {
                int i = now.getInt(k);
                if (far[i] == level) {
                    int x = i % size;
                    int z = i / size % size;
                    int y = i / (size * size);

                    for (int ox = -1; ox <= 1; ox++) {
                        for (int oy = -1; oy <= 1; oy++) {
                            for (int oz = -1; oz <= 1; oz++) {
                                int nx = x + ox;
                                int ny = y + oy;
                                int nz = z + oz;
                                if (nx >= 0 && ny >= 0 && nz >= 0 && nx < size && ny < size && nz < size) {
                                    int n = (ny * size + nz) * size + nx;
                                    if (far[n] > level + 1) {
                                        if (open[n] == 0) {
                                            cell.set(baseX + nx, baseY + ny, baseZ + nz);
                                            BlockState state = this.level.getBlockState(cell);
                                            open[n] = (byte)(state.getCollisionShape(this.level, cell).isEmpty() ? 1 : 2);
                                        }

                                        if (open[n] == 1) {
                                            far[n] = (byte)(level + 1);
                                            wave[level + 1].add(n);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        byte[] field = null;

        for (int y = 0; y < 16; y++) {
            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    byte heat = far[((y + pad) * size + z + pad) * size + x + pad];
                    if (heat < 6) {
                        if (field == null) {
                            field = new byte[4096];
                            Arrays.fill(field, (byte)6);
                        }

                        field[index(x, y, z)] = heat;
                    }
                }
            }
        }

        byte[] made = field == null ? COLD_FIELD : field;
        this.fields.put(key, made);
        return made;
    }

    private long[] sources(int sectionX, int sectionY, int sectionZ) {
        long key = SectionPos.asLong(sectionX, sectionY, sectionZ);
        long[] known = this.sources.get(key);
        if (known != null) {
            return known;
        }

        LevelChunkSection section = this.sections.at(sectionX, sectionY, sectionZ);
        if (section != null && section.maybeHas(HOT)) {
            LongArrayList found = new LongArrayList();
            List<Heat.Flow> flows = new ArrayList<>();
            int baseX = sectionX << 4;
            int baseY = sectionY << 4;
            int baseZ = sectionZ << 4;
            MutableBlockPos cell = new MutableBlockPos();

            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    for (int x = 0; x < 16; x++) {
                        BlockState state = section.getBlockState(x, y, z);
                        if (hot(state)) {
                            cell.set(baseX + x, baseY + y, baseZ + z);
                            FluidState fluid = state.getFluidState();
                            if (!fluid.is(FluidTags.LAVA)) {
                                found.add(cell.asLong());
                            } else if (!this.buried(cell)) {
                                found.add(cell.asLong());
                                flows.add(new Heat.Flow(cell.immutable(), fluid.isSource() ? 8 : fluid.getAmount(), fluid.isSource()));
                            }
                        }
                    }
                }
            }

            this.spread(flows, found);
            long[] made = found.toLongArray();
            this.sources.put(key, made);
            return made;
        } else {
            this.sources.put(key, NOTHING);
            return NOTHING;
        }
    }

    private boolean buried(BlockPos cell) {
        for (Direction side : Direction.values()) {
            if (!this.level.getFluidState(cell.relative(side)).is(FluidTags.LAVA)) {
                return false;
            }
        }

        return true;
    }

    private void spread(List<Heat.Flow> flows, LongArrayList found) {
        Set<Long> seen = new HashSet<>();
        List<Heat.Flow> frontier = flows;

        for (int step = 0; step < this.steps && !frontier.isEmpty(); step++) {
            List<Heat.Flow> next = new ArrayList<>();
            Iterator var7 = frontier.iterator();

            label44:
            while (true) {
                if (var7.hasNext()) {
                    Heat.Flow flow = (Heat.Flow)var7.next();
                    BlockPos below = flow.pos().below();
                    boolean falls = this.holds(below);
                    if (falls) {
                        this.reach(below, 8, seen, found, next);
                    }

                    if (falls && !flow.source()) {
                        continue;
                    }

                    int left = flow.amount() - this.dropOff;
                    if (left <= 0) {
                        continue;
                    }

                    Iterator var12 = Plane.HORIZONTAL.iterator();

                    while (true) {
                        if (!var12.hasNext()) {
                            continue label44;
                        }

                        Direction side = (Direction)var12.next();
                        BlockPos aside = flow.pos().relative(side);
                        if (this.holds(aside)) {
                            this.reach(aside, left, seen, found, next);
                        }
                    }
                }

                frontier = next;
                break;
            }
        }
    }

    private void reach(BlockPos pos, int amount, Set<Long> seen, LongArrayList found, List<Heat.Flow> next) {
        long packed = pos.asLong();
        if (seen.add(packed)) {
            found.add(packed);
            this.future.add(packed);
            next.add(new Heat.Flow(pos, amount, false));
        }
    }

    private boolean holds(BlockPos pos) {
        BlockState state = this.level.getBlockState(pos);
        return !state.getFluidState().isEmpty() ? false : state.canBeReplaced(Fluids.LAVA);
    }

    private record Flow(BlockPos pos, int amount, boolean source) {
    }

    @FunctionalInterface
    private interface Sections {
        LevelChunkSection at(int var1, int var2, int var3);
    }
}
