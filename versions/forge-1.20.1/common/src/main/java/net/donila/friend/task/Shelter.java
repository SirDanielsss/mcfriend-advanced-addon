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
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;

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
    private Shelter.Step step2 = Shelter.Step.NOT_SEARCH;
    private BlockPos fromWhere;
    private long began;
    private int ringShape2;
    private int inRingShape;
    private final List<Shelter.Place> candidate = new ArrayList<>();
    private final List<BlockPos> failure2 = new ArrayList<>();
    private final Set<BlockPos> withoutExit = new HashSet<>();
    private final Map<BlockPos, Long> bad = new HashMap<>();
    static final int BAD = 1200;
    private BlockPos hid2;
    private Thinker road;
    private Shelter.Place tryName2;
    private Shelter.Place inHome;
    private Shelter.Place found2;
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

    public Shelter.Place place3() {
        return this.step2 == Shelter.Step.FOUND ? this.found2 : null;
    }

    public boolean no() {
        return this.step2 == Shelter.Step.NO;
    }

    public boolean search2() {
        return this.step2 == Shelter.Step.HOME || this.step2 == Shelter.Step.RING_SHAPE || this.step2 == Shelter.Step.PATH;
    }

    public String word() {
        return switch (this.step2) {
            case NOT_SEARCH -> "не ищет";
            case FOUND -> this.found2.word();
            case NO -> "укрытия нет — " + this.result;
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
        this.fromWhere = who.blockPosition();
        this.began = who.level().getGameTime();
        this.ringShape2 = 0;
        this.inRingShape = 0;
        this.path = 0;
        this.pillar = 0;
        this.candidate.clear();
        this.failure2.clear();
        this.withoutExit.clear();
        this.found2 = null;
        this.inHome = null;
        long now2 = who.level().getGameTime();
        this.bad.values().removeIf(to -> to <= now2);
        this.failure2.addAll(this.bad.keySet());
        this.inHome = inHome(who);
        if (this.inHome != null && this.byFailure(this.inHome.where())) {
            this.inHome = null;
        }

        if (this.inHome != null) {
            this.tryName(who, this.inHome);
            this.step2 = Shelter.Step.HOME;
        } else if (dryThere(who)) {
            this.found2(who, new Shelter.Place(who.blockPosition(), Shelter.Kind.THERE, 0.0, 0));
        } else {
            this.step2 = Shelter.Step.RING_SHAPE;
        }
    }

    public void failure(BoryaEntity who, BlockPos where) {
        this.bad.put(where, who.level().getGameTime() + 1200L);
        this.search(who);
    }

    public void throwName2() {
        if (this.road != null) {
            this.road.drop();
            this.road = null;
        }

        this.step2 = Shelter.Step.NOT_SEARCH;
    }

    public void tick(BoryaEntity who) {
        if (who.level() instanceof ServerLevel world3) {
            Weather.Summary weather = who.weather().now2();
            boolean rain = weather.what() == Weather.Precipitation.RAIN || weather.what() == Weather.Precipitation.STORM;
            boolean need = rain && (weather.where() == Weather.Where.ON_PREP_HIM_LOC || weather.where() == Weather.Where.SHELTERED);
            if (!need) {
                if (this.step2 != Shelter.Step.NOT_SEARCH) {
                    this.throwName2();
                }

                this.hid2 = null;
            } else {
                if (this.hid2 == null && who.weather().inSheltered()) {
                    this.hid2 = who.blockPosition();
                }

                if (!(who.tasks().current() instanceof Hide)) {
                    long now2 = world3.getGameTime();
                    boolean pushedOut = this.step2 == Shelter.Step.FOUND && this.found2.kind() == Shelter.Kind.THERE && weather.where() == Weather.Where.ON_PREP_HIM_LOC;
                    boolean obsolete = this.step2 == Shelter.Step.NOT_SEARCH
                        || pushedOut
                        || (this.step2 == Shelter.Step.FOUND || this.step2 == Shelter.Step.NO)
                            && (now2 - this.began >= 200L || Math.sqrt(who.blockPosition().distSqr(this.fromWhere)) > 8.0);
                    if (obsolete) {
                        this.search(who);
                    }

                    switch (this.step2) {
                        case HOME:
                        case PATH:
                            this.waitRoad(who);
                            break;
                        case RING_SHAPE:
                            this.ringShape(who, world3);
                    }
                }
            }
        }
    }

    static Shelter.Place inHome(BoryaEntity who) {
        HomeMemory.Home home = who.home().home();
        if (home != null && who.level() instanceof ServerLevel world3) {
            double far = Math.hypot(home.x() - who.getX(), home.z() - who.getZ());
            if (far > 24.0) {
                return null;
            }

            Zones.Zone zones = new Zones.Zone(inDouble(home.cornerX()), inDouble(home.cornerZ()), home.lower(), home.top(), 0);
            List<BlockPos> place2 = new ArrayList<>();

            for (BlockPos m : HomeGuess.place2(world3, zones, who.getBbHeight())) {
                if (dry(world3, m)) {
                    place2.add(m);
                }
            }

            if (place2.isEmpty()) {
                return null;
            }

            BlockPos furnace = furnace(world3, home);
            BlockPos whereTo;
            if (furnace != null) {
                whereTo = place2.stream().min(Comparator.comparingDouble(m -> m.distSqr(furnace))).orElseThrow();
            } else {
                double x = place2.stream().mapToDouble(Vec3i::getX).average().orElse(0.0);
                double y = place2.stream().mapToDouble(Vec3i::getY).average().orElse(0.0);
                double z = place2.stream().mapToDouble(Vec3i::getZ).average().orElse(0.0);
                whereTo = place2.stream().min(Comparator.comparingDouble(m -> m.distToCenterSqr(x, y, z))).orElseThrow();
            }

            return new Shelter.Place(whereTo, furnace != null ? Shelter.Kind.HOME_BY_FURNACE : Shelter.Kind.HOME, Math.sqrt(who.blockPosition().distSqr(whereTo)), 0);
        } else {
            return null;
        }
    }

    private static double[] inDouble(float[] from) {
        double[] in = new double[from.length];

        for (int i = 0; i < from.length; i++) {
            in[i] = from[i];
        }

        return in;
    }

    public static boolean home2(BoryaEntity who) {
        HomeMemory.Home home = who.home().home();
        if (home != null && !(who.getY() < home.lower() - 1) && !(who.getY() > home.top() + 1)) {
            Zones.Zone zones = new Zones.Zone(inDouble(home.cornerX()), inDouble(home.cornerZ()), home.lower(), home.top(), 0);
            return HomeGuess.inside(zones, who.getX(), who.getZ());
        } else {
            return false;
        }
    }

    public static BlockPos furnaceHome(BoryaEntity who) {
        HomeMemory.Home home = who.home().home();
        return home != null && who.level() instanceof ServerLevel world3 ? furnace(world3, home) : null;
    }

    private static BlockPos furnace(ServerLevel world3, HomeMemory.Home home) {
        double minX = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double minZ = Double.MAX_VALUE;
        double maxZ = -Double.MAX_VALUE;

        for (int i = 0; i < home.cornerX().length; i++) {
            minX = Math.min(minX, home.cornerX()[i]);
            maxX = Math.max(maxX, home.cornerX()[i]);
            minZ = Math.min(minZ, home.cornerZ()[i]);
            maxZ = Math.max(maxZ, home.cornerZ()[i]);
        }

        BlockPos best = null;
        double better = Double.MAX_VALUE;
        MutableBlockPos where = new MutableBlockPos();

        for (int x = (int)Math.floor(minX); x <= (int)Math.ceil(maxX); x++) {
            for (int z = (int)Math.floor(minZ); z <= (int)Math.ceil(maxZ); z++) {
                for (int y = home.lower(); y <= home.top(); y++) {
                    BlockState block = world3.getBlockState(where.set(x, y, z));
                    if (FURNACE.contains(block.getBlock())) {
                        double d3 = Math.hypot(x + 0.5 - home.x(), z + 0.5 - home.z());
                        if (d3 < better) {
                            better = d3;
                            best = where.immutable();
                        }
                    }
                }
            }
        }

        return best;
    }

    private void ringShape(BoryaEntity who, ServerLevel world3) {
        int remained = 400;

        while (remained > 0) {
            if (this.ringShape2 > 100) {
                if (!this.candidate.isEmpty()) {
                    this.next(who);
                } else {
                    this.ended(who, String.format(Locale.ROOT, "искал до %d бл, столбов %d, путей %d", 100, this.pillar, this.path));
                }

                return;
            }

            int r = this.ringShape2;

            int length;
            for (length = r == 0 ? 1 : 8 * r; this.inRingShape < length && remained > 0; remained--) {
                int[] dxz = onPrepRingShape(r, this.inRingShape);
                if (dxz[0] * dxz[0] + dxz[1] * dxz[1] <= 10000) {
                    this.pillar++;
                    BlockPos dry = inPillar(world3, this.fromWhere, this.fromWhere.getX() + dxz[0], this.fromWhere.getZ() + dxz[1], who.getBbHeight());
                    if (dry != null && !this.byFailure(dry)) {
                        BlockPos DEEPER = inDeeper(world3, dry, who.getBbHeight());
                        Shelter.Kind kind = !underRoof(world3, DEEPER) ? Shelter.Kind.DRY : (underLeaf(world3, DEEPER) ? Shelter.Kind.LEAF : Shelter.Kind.ROOF);
                        this.candidate.add(new Shelter.Place(DEEPER, kind, Math.sqrt(this.fromWhere.distSqr(dry)), 0));
                    }
                }

                this.inRingShape++;
            }

            if (this.inRingShape < length) {
                return;
            }

            this.ringShape2++;
            this.inRingShape = 0;
            if (this.candidate.stream().anyMatch(m -> m.far() <= this.ringShape2)) {
                this.next(who);
                return;
            }
        }
    }

    private static int[] onPrepRingShape(int r, int i) {
        if (r == 0) {
            return new int[]{0, 0};
        }

        int sides = 2 * r;
        int facet = i / sides;
        int step2 = i % sides;

        return switch (facet) {
            case 0 -> new int[]{-r + step2, -r};
            case 1 -> new int[]{r, -r + step2};
            case 2 -> new int[]{r - step2, r};
            default -> new int[]{-r, r - step2};
        };
    }

    static BlockPos inPillar(ServerLevel world3, BlockPos fromWhere, int x, int z, double growth) {
        if (!world3.hasChunk(x >> 4, z >> 4)) {
            return null;
        }

        int top = world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        int lower = Math.max(top - 12, fromWhere.getY() - 24);
        MutableBlockPos where = new MutableBlockPos();

        for (int y = Math.min(top, fromWhere.getY() + 24); y >= lower; y--) {
            where.set(x, y, z);
            if (world3.getFluidState(where).isEmpty() && Terrain.standable(world3, where, growth) && dry(world3, where)) {
                return where.immutable();
            }
        }

        return null;
    }

    static BlockPos inDeeper(ServerLevel world3, BlockPos cell, double growth) {
        BlockPos best = cell;
        int more = dryAround(world3, cell, growth);
        double nearest = 0.0;

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos that = cell.offset(dx, dy, dz);
                    if (!that.equals(cell) && world3.getFluidState(that).isEmpty() && Terrain.standable(world3, that, growth) && dry(world3, that)) {
                        int dry = dryAround(world3, that, growth);
                        double far = Math.sqrt(that.distSqr(cell));
                        if (dry > more || dry == more && far < nearest) {
                            best = that;
                            more = dry;
                            nearest = far;
                        }
                    }
                }
            }
        }

        return best;
    }

    private static int dryAround(ServerLevel world3, BlockPos cell, double growth) {
        int dry = 0;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos neighbor = cell.offset(dx, 0, dz);
                if ((dx != 0 || dz != 0) && Terrain.standable(world3, neighbor, growth) && dry(world3, neighbor)) {
                    dry++;
                }
            }
        }

        return dry;
    }

    static boolean dry(ServerLevel world3, BlockPos feet) {
        return Weather.falls(world3, feet) == Precipitation.NONE
            && Weather.falls(world3, feet.above()) == Precipitation.NONE
            && (underRoof(world3, feet) || world3.isRaining());
    }

    static boolean underRoof(ServerLevel world3, BlockPos feet) {
        return world3.getHeightmapPos(Types.MOTION_BLOCKING, feet).getY() > feet.getY() + 1;
    }

    private static boolean dryThere(BoryaEntity who) {
        return who.level() instanceof ServerLevel world3 && dry(world3, who.blockPosition());
    }

    private static boolean underLeaf(ServerLevel world3, BlockPos feet) {
        MutableBlockPos where = new MutableBlockPos();
        int top = world3.getHeightmapPos(Types.MOTION_BLOCKING, feet).getY();

        for (int y = feet.getY() + 2; y < top; y++) {
            BlockState block = world3.getBlockState(where.set(feet.getX(), y, feet.getZ()));
            if (block.getBlock() instanceof LeavesBlock) {
                return true;
            }

            if (block.blocksMotion() || !block.getFluidState().isEmpty()) {
                return false;
            }
        }

        return false;
    }

    private boolean byFailure(BlockPos where) {
        for (BlockPos n2 : this.failure2) {
            if (n2.distManhattan(where) <= 3) {
                return true;
            }
        }

        return false;
    }

    private void next(BoryaEntity who) {
        while (true) {
            this.candidate.removeIf(mX -> this.byFailure(mX.where()));
            this.candidate.sort(Comparator.comparingDouble(Shelter.Place::far));
            boolean ringShapeMore = this.ringShape2 <= 100;
            if (this.candidate.isEmpty() || ringShapeMore && this.candidate.get(0).far() > this.ringShape2) {
                if (ringShapeMore) {
                    this.step2 = Shelter.Step.RING_SHAPE;
                } else {
                    this.ended(who, String.format(Locale.ROOT, "искал до %d бл, столбов %d, путей %d", 100, this.pillar, this.path));
                }

                return;
            }

            Shelter.Place m = this.candidate.get(0);
            boolean know = this.withoutExit.contains(m.where());
            if (!(who.level() instanceof ServerLevel world3 && !this.exit(world3, m.where(), who.getBbHeight()))) {
                if (this.path >= 8) {
                    this.ended(who, String.format(Locale.ROOT, "до %d ближних не дойти, столбов %d", this.path, this.pillar));
                    return;
                }

                this.tryName(who, this.candidate.remove(0));
                this.step2 = Shelter.Step.PATH;
                return;
            }

            this.candidate.remove(0);
            if (!know) {
                McFriend.LOGGER.info("Боря: укрытие {} в {} — выхода на улицу нет", m.kind().word2, m.where().toShortString());
            }
        }
    }

    private boolean exit(ServerLevel world3, BlockPos fromWhere, double growth) {
        if (this.withoutExit.contains(fromWhere)) {
            return false;
        }

        if (!underRoof(world3, fromWhere)) {
            return true;
        }

        Map<BlockPos, Integer> step2 = new HashMap<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        step2.put(fromWhere, 0);
        queue.add(fromWhere);
        boolean springy2 = false;
        List<BlockPos> whereTo = new ArrayList<>(6);

        while (!queue.isEmpty()) {
            BlockPos there = queue.poll();
            int sh = step2.get(there);
            if (sh >= 24) {
                springy2 = true;
            } else {
                whereTo.clear();

                for (Direction toward : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                    for (int dy = 1; dy >= -3; dy--) {
                        whereTo.add(there.offset(toward.getStepX(), dy, toward.getStepZ()));
                    }
                }

                whereTo.add(there.above());
                whereTo.add(there.below());

                for (BlockPos that : whereTo) {
                    if (!step2.containsKey(that)) {
                        if (!world3.hasChunk(that.getX() >> 4, that.getZ() >> 4)) {
                            springy2 = true;
                        } else if (step2(world3, there, that, growth)) {
                            if (!underRoof(world3, that)) {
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
                }
            }
        }

        if (springy2) {
            this.withoutExit.add(fromWhere);
        } else {
            this.withoutExit.addAll(step2.keySet());
        }

        return false;
    }

    private static boolean step2(ServerLevel world3, BlockPos there, BlockPos that, double growth) {
        if (!Terrain.standable(world3, that, growth)) {
            return false;
        }

        int cell2 = Math.max(1, (int)Math.ceil(growth));
        int dy = that.getY() - there.getY();
        if (that.getX() == there.getX() && that.getZ() == there.getZ()) {
            return climber(world3, that) || dy > 0 && climber(world3, there);
        }

        if (dy > 0) {
            for (int k = 1; k <= cell2; k++) {
                if (!Terrain.passable(world3, there.above(k))) {
                    return false;
                }
            }

            return true;
        } else {
            for (int y = that.getY() + cell2; y <= there.getY() + cell2 - 1; y++) {
                if (!Terrain.passable(world3, new BlockPos(that.getX(), y, that.getZ()))) {
                    return false;
                }
            }

            return true;
        }
    }

    private static boolean climber(ServerLevel world3, BlockPos where) {
        return world3.getBlockState(where).is(BlockTags.CLIMBABLE);
    }

    private void tryName(BoryaEntity who, Shelter.Place place3) {
        this.tryName2 = place3;
        this.path++;
        this.road = Thinker.start(who.level(), who.blockPosition(), place3.where(), who.body(), 0.0, false);
    }

    private void waitRoad(BoryaEntity who) {
        if (this.road != null && this.road.ready()) {
            Route answer = this.road.answer();
            this.road = null;
            if (answer.reached()) {
                this.found2(who, new Shelter.Place(this.tryName2.where(), this.tryName2.kind(), this.tryName2.far(), answer.size()));
            } else {
                McFriend.LOGGER
                    .info("Боря: укрытие {} в {} — не дойти: {}", new Object[]{this.tryName2.kind().word2, this.tryName2.where().toShortString(), answer.why()});
                this.failure2.add(this.tryName2.where());
                if (this.step2 == Shelter.Step.HOME) {
                    if (dryThere(who)) {
                        this.found2(who, new Shelter.Place(who.blockPosition(), Shelter.Kind.THERE, 0.0, 0));
                    } else {
                        this.step2 = Shelter.Step.RING_SHAPE;
                    }
                } else {
                    this.next(who);
                }
            }
        }
    }

    private void found2(BoryaEntity who, Shelter.Place place3) {
        this.found2 = place3;
        this.step2 = Shelter.Step.FOUND;
        this.result = "";
        McFriend.LOGGER
            .info("Боря: укрытие — {} ({}; столбов {}, путей {})", new Object[]{place3.word(), place3.where().toShortString(), this.pillar, this.path});
    }

    private void ended(BoryaEntity who, String whySo) {
        this.step2 = Shelter.Step.NO;
        this.result = whySo;
        McFriend.LOGGER.info("Боря: укрытия нет — {}", whySo);
    }

    public enum Kind {
        THERE("уже в укрытии"),
        HOME("дом"),
        HOME_BY_FURNACE("дом, у печки"),
        ROOF("под крышей"),
        LEAF("под листвой"),
        DRY("на сухом, где дождя нет");

        public final String word2;

        Kind(String word2) {
            this.word2 = word2;
        }
    }

    public record Place(BlockPos where, Shelter.Kind kind, double far, int move) {
        public String word() {
            return this.kind == Shelter.Kind.THERE ? this.kind.word2 : String.format(Locale.ROOT, "%s, %.0f бл, ходов %d", this.kind.word2, this.far, this.move);
        }
    }

    private enum Step {
        NOT_SEARCH,
        HOME,
        RING_SHAPE,
        PATH,
        FOUND,
        NO;
    }
}
