/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Zones;
import net.donila.friend.move.Route;
import net.donila.friend.move.Terrain;
import net.donila.friend.move.Thinker;
import net.donila.friend.perception.Weather;
import net.donila.friend.task.Hide;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public final class Shelter {
    public static final double HOME = 24.0;
    public static final int FAR = 100;
    static final int BEHIND_TICK = 400;
    static final int DOWN = 12;
    static final int ALONG_HEIGHT = 24;
    static final int PATH = 8;
    static final int EXIT = 24;
    static final int EXIT_CELL = 1500;
    static final int NEARBY_WITH_FAILURE = 3;
    static final double STEP_AWAY = 8.0;
    static final int ANEW = 200;
    static final List<Block> FURNACE = List.of(Blocks.FURNACE, Blocks.SMOKER, Blocks.BLAST_FURNACE, Blocks.CAMPFIRE, Blocks.SOUL_CAMPFIRE);
    private Step step2 = Step.NOT_SEARCH;
    private BlockPos fromWhere;
    private long began;
    private int ringShape2;
    private int inRingShape;
    private final List<Place> candidate = new ArrayList<Place>();
    private final List<BlockPos> failure2 = new ArrayList<BlockPos>();
    private final Set<BlockPos> withoutExit = new HashSet<BlockPos>();
    private final Map<BlockPos, Long> bad = new HashMap<BlockPos, Long>();
    static final int BAD = 1200;
    private BlockPos hid2;
    private Thinker road;
    private Place tryName2;
    private Place inHome;
    private Place found2;
    private int path;
    private int pillar;
    private String result = "";
    static final int IN_DEEPER = 2;

    public BlockPos hid2() {
        return this.hid2;
    }

    void hid2(BlockPos where) {
        this.hid2 = where;
    }

    public Place place3() {
        return this.step2 == Step.FOUND ? this.found2 : null;
    }

    public boolean no() {
        return this.step2 == Step.NO;
    }

    public boolean search2() {
        return this.step2 == Step.HOME || this.step2 == Step.RING_SHAPE || this.step2 == Step.PATH;
    }

    public String word() {
        return switch (this.step2.ordinal()) {
            case 0 -> "не ищет";
            case 4 -> word();
            case 5 -> "укрытия нет — " + result;
            default -> String.format(Locale.ROOT, "ищет: кольцо %d, путей %d", this.ringShape2, this.path);
        };
    }

    public int path() {
        return this.path;
    }

    public int pillar() {
        return this.pillar;
    }

    public void search(BoryaEntity who) {
        this.throwName2();
        this.fromWhere = who.getBlockPos();
        this.began = who.getEntityWorld().getTime();
        this.ringShape2 = 0;
        this.inRingShape = 0;
        this.path = 0;
        this.pillar = 0;
        this.candidate.clear();
        this.failure2.clear();
        this.withoutExit.clear();
        this.found2 = null;
        this.inHome = null;
        long now2 = who.getEntityWorld().getTime();
        this.bad.values().removeIf(to -> to <= now2);
        this.failure2.addAll(this.bad.keySet());
        this.inHome = Shelter.inHome(who);
        if (this.inHome != null && this.byFailure(this.inHome.where())) {
            this.inHome = null;
        }
        if (this.inHome != null) {
            this.tryName(who, this.inHome);
            this.step2 = Step.HOME;
            return;
        }
        if (Shelter.dryThere(who)) {
            this.found2(who, new Place(who.getBlockPos(), Kind.THERE, 0.0, 0));
            return;
        }
        this.step2 = Step.RING_SHAPE;
    }

    public void failure(BoryaEntity who, BlockPos where) {
        this.bad.put(where, who.getEntityWorld().getTime() + 1200L);
        this.search(who);
    }

    public void throwName2() {
        if (this.road != null) {
            this.road.drop();
            this.road = null;
        }
        this.step2 = Step.NOT_SEARCH;
    }

    public void tick(BoryaEntity who) {
        boolean obsolete;
        boolean need;
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        Weather.Summary weather = who.weather().now2();
        boolean rain = weather.what() == Weather.Precipitation.RAIN || weather.what() == Weather.Precipitation.STORM;
        boolean bl = need = rain && (weather.where() == Weather.Where.ON_PREP_HIM_LOC || weather.where() == Weather.Where.SHELTERED);
        if (!need) {
            if (this.step2 != Step.NOT_SEARCH) {
                this.throwName2();
            }
            this.hid2 = null;
            return;
        }
        if (this.hid2 == null && who.weather().inSheltered()) {
            this.hid2 = who.getBlockPos();
        }
        if (who.tasks().current() instanceof Hide) {
            return;
        }
        long now2 = world3.getTime();
        boolean pushedOut = this.step2 == Step.FOUND && this.found2.kind() == Kind.THERE && weather.where() == Weather.Where.ON_PREP_HIM_LOC;
        boolean bl2 = obsolete = this.step2 == Step.NOT_SEARCH || pushedOut || (this.step2 == Step.FOUND || this.step2 == Step.NO) && (now2 - this.began >= 200L || Math.sqrt(who.getBlockPos().getSquaredDistance((Vec3i)this.fromWhere)) > 8.0);
        if (obsolete) {
            this.search(who);
        }
        switch (this.step2.ordinal()) {
            case 1: 
            case 3: {
                this.waitRoad(who);
                break;
            }
            case 2: {
                this.ringShape(who, world3);
                break;
            }
        }
    }

    static Place inHome(BoryaEntity who) {
        BlockPos whereTo;
        World world;
        HomeMemory.Home home = who.home().home();
        if (home == null || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return null;
        }
        ServerWorld world3 = (ServerWorld)world;
        double far = Math.hypot(home.x() - who.getX(), home.z() - who.getZ());
        if (far > 24.0) {
            return null;
        }
        Zones.Zone zones = new Zones.Zone(Shelter.inDouble(home.cornerX()), Shelter.inDouble(home.cornerZ()), home.lower(), home.top(), 0);
        ArrayList<BlockPos> place2 = new ArrayList<BlockPos>();
        for (BlockPos m2 : HomeGuess.place2(world3, zones, who.getHeight())) {
            if (!Shelter.dry(world3, m2)) continue;
            place2.add(m2);
        }
        if (place2.isEmpty()) {
            return null;
        }
        BlockPos furnace = Shelter.furnace(world3, home);
        if (furnace != null) {
            whereTo = place2.stream().min(Comparator.comparingDouble(m -> m.getSquaredDistance((Vec3i)furnace))).orElseThrow();
        } else {
            double x = place2.stream().mapToDouble(Vec3i::getX).average().orElse(0.0);
            double y = place2.stream().mapToDouble(Vec3i::getY).average().orElse(0.0);
            double z = place2.stream().mapToDouble(Vec3i::getZ).average().orElse(0.0);
            whereTo = place2.stream().min(Comparator.comparingDouble(m -> m.getSquaredDistance(x, y, z, false))).orElseThrow();
        }
        return new Place(whereTo, furnace != null ? Kind.HOME_BY_FURNACE : Kind.HOME, Math.sqrt(who.getBlockPos().getSquaredDistance((Vec3i)whereTo)), 0);
    }

    private static double[] inDouble(float[] from) {
        double[] in = new double[from.length];
        for (int i = 0; i < from.length; ++i) {
            in[i] = from[i];
        }
        return in;
    }

    public static boolean home2(BoryaEntity who) {
        HomeMemory.Home home = who.home().home();
        if (home == null || who.getY() < (double)(home.lower() - 1) || who.getY() > (double)(home.top() + 1)) {
            return false;
        }
        Zones.Zone zones = new Zones.Zone(Shelter.inDouble(home.cornerX()), Shelter.inDouble(home.cornerZ()), home.lower(), home.top(), 0);
        return HomeGuess.inside(zones, who.getX(), who.getZ());
    }

    public static BlockPos furnaceHome(BoryaEntity who) {
        BlockPos blockPos;
        World world;
        HomeMemory.Home home = who.home().home();
        if (home == null || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            blockPos = null;
        } else {
            ServerWorld world3 = (ServerWorld)world;
            blockPos = Shelter.furnace(world3, home);
        }
        return blockPos;
    }

    private static BlockPos furnace(ServerWorld world3, HomeMemory.Home home) {
        double minX = Double.MAX_VALUE;
        double maxX = -1.7976931348623157E308;
        double minZ = Double.MAX_VALUE;
        double maxZ = -1.7976931348623157E308;
        for (int i = 0; i < home.cornerX().length; ++i) {
            minX = Math.min(minX, (double)home.cornerX()[i]);
            maxX = Math.max(maxX, (double)home.cornerX()[i]);
            minZ = Math.min(minZ, (double)home.cornerZ()[i]);
            maxZ = Math.max(maxZ, (double)home.cornerZ()[i]);
        }
        BlockPos best = null;
        double better = Double.MAX_VALUE;
        BlockPos.Mutable where = new BlockPos.Mutable();
        for (int x = (int)Math.floor(minX); x <= (int)Math.ceil(maxX); ++x) {
            for (int z = (int)Math.floor(minZ); z <= (int)Math.ceil(maxZ); ++z) {
                for (int y = home.lower(); y <= home.top(); ++y) {
                    double d3;
                    BlockState block = world3.getBlockState((BlockPos)where.set(x, y, z));
                    if (!FURNACE.contains(block.getBlock()) || !((d3 = Math.hypot((double)x + 0.5 - home.x(), (double)z + 0.5 - home.z())) < better)) continue;
                    better = d3;
                    best = where.toImmutable();
                }
            }
        }
        return best;
    }

    private void ringShape(BoryaEntity who, ServerWorld world3) {
        int remained = 400;
        while (remained > 0) {
            int length;
            if (this.ringShape2 > 100) {
                if (!this.candidate.isEmpty()) {
                    this.next(who);
                } else {
                    this.ended(who, String.format(Locale.ROOT, "искал до %d бл, столбов %d, путей %d", 100, this.pillar, this.path));
                }
                return;
            }
            int r = this.ringShape2;
            int n = length = r == 0 ? 1 : 8 * r;
            while (this.inRingShape < length && remained > 0) {
                int[] dxz = Shelter.onPrepRingShape(r, this.inRingShape);
                if (dxz[0] * dxz[0] + dxz[1] * dxz[1] <= 10000) {
                    ++this.pillar;
                    BlockPos dry = Shelter.inPillar(world3, this.fromWhere, this.fromWhere.getX() + dxz[0], this.fromWhere.getZ() + dxz[1], who.getHeight());
                    if (dry != null && !this.byFailure(dry)) {
                        BlockPos DEEPER = Shelter.inDeeper(world3, dry, who.getHeight());
                        Kind kind = !Shelter.underRoof(world3, DEEPER) ? Kind.DRY : (Shelter.underLeaf(world3, DEEPER) ? Kind.LEAF : Kind.ROOF);
                        this.candidate.add(new Place(DEEPER, kind, Math.sqrt(this.fromWhere.getSquaredDistance((Vec3i)dry)), 0));
                    }
                }
                ++this.inRingShape;
                --remained;
            }
            if (this.inRingShape < length) {
                return;
            }
            ++this.ringShape2;
            this.inRingShape = 0;
            if (!this.candidate.stream().anyMatch(m -> m.far() <= (double)this.ringShape2)) continue;
            this.next(who);
            return;
        }
    }

    private static int[] onPrepRingShape(int r, int i) {
        int[] nArray;
        if (r == 0) {
            return new int[]{0, 0};
        }
        int sides = 2 * r;
        int facet = i / sides;
        int step2 = i % sides;
        switch (facet) {
            case 0: {
                int[] nArray2 = new int[2];
                nArray2[0] = -r + step2;
                nArray = nArray2;
                nArray2[1] = -r;
                break;
            }
            case 1: {
                int[] nArray3 = new int[2];
                nArray3[0] = r;
                nArray = nArray3;
                nArray3[1] = -r + step2;
                break;
            }
            case 2: {
                int[] nArray4 = new int[2];
                nArray4[0] = r - step2;
                nArray = nArray4;
                nArray4[1] = r;
                break;
            }
            default: {
                int[] nArray5 = new int[2];
                nArray5[0] = -r;
                nArray = nArray5;
                nArray5[1] = r - step2;
            }
        }
        return nArray;
    }

    static BlockPos inPillar(ServerWorld world3, BlockPos fromWhere, int x, int z, double growth) {
        if (!world3.isChunkLoaded(x >> 4, z >> 4)) {
            return null;
        }
        int top = world3.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
        int lower = Math.max(top - 12, fromWhere.getY() - 24);
        BlockPos.Mutable where = new BlockPos.Mutable();
        for (int y = Math.min(top, fromWhere.getY() + 24); y >= lower; --y) {
            where.set(x, y, z);
            if (!world3.getFluidState((BlockPos)where).isEmpty() || !Terrain.standable((BlockView)world3, (BlockPos)where, growth) || !Shelter.dry(world3, (BlockPos)where)) continue;
            return where.toImmutable();
        }
        return null;
    }

    static BlockPos inDeeper(ServerWorld world3, BlockPos cell, double growth) {
        BlockPos best = cell;
        int more = Shelter.dryAround(world3, cell, growth);
        double nearest = 0.0;
        for (int dx = -2; dx <= 2; ++dx) {
            for (int dz = -2; dz <= 2; ++dz) {
                for (int dy = -1; dy <= 1; ++dy) {
                    BlockPos that = cell.add(dx, dy, dz);
                    if (that.equals(cell) || !world3.getFluidState(that).isEmpty() || !Terrain.standable((BlockView)world3, that, growth) || !Shelter.dry(world3, that)) continue;
                    int dry = Shelter.dryAround(world3, that, growth);
                    double far = Math.sqrt(that.getSquaredDistance((Vec3i)cell));
                    if (dry <= more && (dry != more || !(far < nearest))) continue;
                    best = that;
                    more = dry;
                    nearest = far;
                }
            }
        }
        return best;
    }

    private static int dryAround(ServerWorld world3, BlockPos cell, double growth) {
        int dry = 0;
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dz = -1; dz <= 1; ++dz) {
                BlockPos neighbor = cell.add(dx, 0, dz);
                if (dx == 0 && dz == 0 || !Terrain.standable((BlockView)world3, neighbor, growth) || !Shelter.dry(world3, neighbor)) continue;
                ++dry;
            }
        }
        return dry;
    }

    static boolean dry(ServerWorld world3, BlockPos feet) {
        return Weather.falls((World)world3, feet) == Biome.Precipitation.NONE && Weather.falls((World)world3, feet.up()) == Biome.Precipitation.NONE && (Shelter.underRoof(world3, feet) || world3.isRaining());
    }

    static boolean underRoof(ServerWorld world3, BlockPos feet) {
        return world3.getTopPosition(Heightmap.Type.MOTION_BLOCKING, feet).getY() > feet.getY() + 1;
    }

    private static boolean dryThere(BoryaEntity who) {
        ServerWorld world3;
        World world = who.getEntityWorld();
        return world instanceof ServerWorld && Shelter.dry(world3 = (ServerWorld)world, who.getBlockPos());
    }

    private static boolean underLeaf(ServerWorld world3, BlockPos feet) {
        BlockPos.Mutable where = new BlockPos.Mutable();
        int top = world3.getTopPosition(Heightmap.Type.MOTION_BLOCKING, feet).getY();
        for (int y = feet.getY() + 2; y < top; ++y) {
            BlockState block = world3.getBlockState((BlockPos)where.set(feet.getX(), y, feet.getZ()));
            if (block.getBlock() instanceof LeavesBlock) {
                return true;
            }
            if (!block.getMaterial().blocksMovement() && block.getFluidState().isEmpty()) continue;
            return false;
        }
        return false;
    }

    private boolean byFailure(BlockPos where) {
        for (BlockPos n2 : this.failure2) {
            if (n2.getManhattanDistance((Vec3i)where) > 3) continue;
            return true;
        }
        return false;
    }

    private void next(BoryaEntity who) {
        while (true) {
            ServerWorld world3;
            boolean ringShapeMore;
            this.candidate.removeIf(m -> this.byFailure(m.where()));
            this.candidate.sort(Comparator.comparingDouble(Place::far));
            boolean bl = ringShapeMore = this.ringShape2 <= 100;
            if (this.candidate.isEmpty() || ringShapeMore && this.candidate.get(0).far() > (double)this.ringShape2) {
                if (ringShapeMore) {
                    this.step2 = Step.RING_SHAPE;
                } else {
                    this.ended(who, String.format(Locale.ROOT, "искал до %d бл, столбов %d, путей %d", 100, this.pillar, this.path));
                }
                return;
            }
            Place m2 = this.candidate.get(0);
            boolean know = this.withoutExit.contains(m2.where());
            World world = who.getEntityWorld();
            if (!(world instanceof ServerWorld) || this.exit(world3 = (ServerWorld)world, m2.where(), who.getHeight())) break;
            this.candidate.remove(0);
            if (know) continue;
            McFriend.LOGGER.info("Боря: укрытие {} в {} — выхода на улицу нет", m2.kind().word2, m2.where().toShortString());
        }
        if (this.path >= 8) {
            this.ended(who, String.format(Locale.ROOT, "до %d ближних не дойти, столбов %d", this.path, this.pillar));
            return;
        }
        this.tryName(who, this.candidate.remove(0));
        this.step2 = Step.PATH;
    }

    private boolean exit(ServerWorld world3, BlockPos fromWhere, double growth) {
        if (this.withoutExit.contains(fromWhere)) {
            return false;
        }
        if (!Shelter.underRoof(world3, fromWhere)) {
            return true;
        }
        HashMap<BlockPos, Integer> step2 = new HashMap<BlockPos, Integer>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<BlockPos>();
        step2.put(fromWhere, 0);
        queue.add(fromWhere);
        boolean springy2 = false;
        ArrayList<BlockPos> whereTo = new ArrayList<BlockPos>(6);
        while (!queue.isEmpty()) {
            BlockPos there = (BlockPos)queue.poll();
            int sh = (Integer)step2.get(there);
            if (sh >= 24) {
                springy2 = true;
                continue;
            }
            whereTo.clear();
            for (Direction toward : Direction.Type.HORIZONTAL) {
                for (int dy = 1; dy >= -3; --dy) {
                    whereTo.add(there.add(toward.getOffsetX(), dy, toward.getOffsetZ()));
                }
            }
            whereTo.add(there.up());
            whereTo.add(there.down());
            for (BlockPos that : whereTo) {
                if (step2.containsKey(that)) continue;
                if (!world3.isChunkLoaded(that.getX() >> 4, that.getZ() >> 4)) {
                    springy2 = true;
                    continue;
                }
                if (!Shelter.step2(world3, there, that, growth)) continue;
                if (!Shelter.underRoof(world3, that)) {
                    return true;
                }
                if (step2.size() >= 1500) {
                    this.withoutExit.add(fromWhere);
                    return false;
                }
                step2.put(that, sh + 1);
                queue.add(that);
            }
        }
        if (springy2) {
            this.withoutExit.add(fromWhere);
        } else {
            this.withoutExit.addAll(step2.keySet());
        }
        return false;
    }

    private static boolean step2(ServerWorld world3, BlockPos there, BlockPos that, double growth) {
        if (!Terrain.standable((BlockView)world3, that, growth)) {
            return false;
        }
        int cell2 = Math.max(1, (int)Math.ceil(growth));
        int dy = that.getY() - there.getY();
        if (that.getX() == there.getX() && that.getZ() == there.getZ()) {
            return Shelter.climber(world3, that) || dy > 0 && Shelter.climber(world3, there);
        }
        if (dy > 0) {
            for (int k = 1; k <= cell2; ++k) {
                if (Terrain.passable((BlockView)world3, there.up(k))) continue;
                return false;
            }
            return true;
        }
        for (int y = that.getY() + cell2; y <= there.getY() + cell2 - 1; ++y) {
            if (Terrain.passable((BlockView)world3, new BlockPos(that.getX(), y, that.getZ()))) continue;
            return false;
        }
        return true;
    }

    private static boolean climber(ServerWorld world3, BlockPos where) {
        return world3.getBlockState(where).isIn(BlockTags.CLIMBABLE);
    }

    private void tryName(BoryaEntity who, Place place3) {
        this.tryName2 = place3;
        ++this.path;
        this.road = Thinker.start(who.getEntityWorld(), who.getBlockPos(), place3.where(), who.body(), 0.0, false);
    }

    private void waitRoad(BoryaEntity who) {
        if (this.road == null || !this.road.ready()) {
            return;
        }
        Route answer = this.road.answer();
        this.road = null;
        if (answer.reached()) {
            this.found2(who, new Place(this.tryName2.where(), this.tryName2.kind(), this.tryName2.far(), answer.size()));
            return;
        }
        McFriend.LOGGER.info("Боря: укрытие {} в {} — не дойти: {}", new Object[]{this.tryName2.kind().word2, this.tryName2.where().toShortString(), answer.why()});
        this.failure2.add(this.tryName2.where());
        if (this.step2 == Step.HOME) {
            if (Shelter.dryThere(who)) {
                this.found2(who, new Place(who.getBlockPos(), Kind.THERE, 0.0, 0));
            } else {
                this.step2 = Step.RING_SHAPE;
            }
            return;
        }
        this.next(who);
    }

    private void found2(BoryaEntity who, Place place3) {
        this.found2 = place3;
        this.step2 = Step.FOUND;
        this.result = "";
        McFriend.LOGGER.info("Боря: укрытие — {} ({}; столбов {}, путей {})", new Object[]{place3.word(), place3.where().toShortString(), this.pillar, this.path});
    }

    private void ended(BoryaEntity who, String whySo) {
        this.step2 = Step.NO;
        this.result = whySo;
        McFriend.LOGGER.info("Боря: укрытия нет — {}", whySo);
    }

    private static enum Step {
        NOT_SEARCH,
        HOME,
        RING_SHAPE,
        PATH,
        FOUND,
        NO;

    }

    public record Place(BlockPos where, Kind kind, double far, int move) {
        public String word() {
            return this.kind == Kind.THERE ? this.kind.word2 : String.format(Locale.ROOT, "%s, %.0f бл, ходов %d", this.kind.word2, this.far, this.move);
        }
    }

    public static enum Kind {
        THERE("уже в укрытии"),
        HOME("дом"),
        HOME_BY_FURNACE("дом, у печки"),
        ROOF("под крышей"),
        LEAF("под листвой"),
        DRY("на сухом, где дождя нет");

        public final String word2;

        private Kind(String word2) {
            this.word2 = word2;
        }
    }
}

