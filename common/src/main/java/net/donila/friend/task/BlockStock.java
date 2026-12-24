package net.donila.friend.task;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.BoryaSack;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;

public final class BlockStock {
    public static final int FULL = 128;
    public static final int FEW = 16;
    public static final int STACK = 64;
    public static boolean onPrepWall = Boolean.getBoolean("mcfriend.blocks.stand");
    private static final boolean WALL = System.getProperty("fabric-api.gametest") != null;
    static final double HOME = 32.0;
    static final double SEARCH_TO = 64.0;
    static final int BOUND_HOME = 8;
    static final int RADIUS_WITH = 2;
    static final int BOUND_NEARBY = 5;
    static final int YOU_STANDS = 60;
    static final double YOU_NEARBY = 6.0;
    static final double YOU_SHIFT = 1.0;
    static final long DAY_TO = 11000L;
    static final long SUNSET = 11500L;
    static final int SEARCH_AGAIN = 1200;
    static final int FIT_BY_PLACE = 15;
    static final int FIT_NEARBY = 4;
    static final int NEARBY_SAY_AGAIN = 600;
    private boolean need;
    private BlockStock.Pit place3;
    private boolean moveHouse;
    private boolean willSayDeparture;
    private boolean nowhere;
    private boolean unclear;
    private long searchIn = -1200L;
    private final List<BlockPos> bad = new ArrayList<>();
    private boolean asked2;
    private BoryaEntity.PickedUp sawGift;
    private Player youNearest;
    private Vec3 youWhere;
    private long youStandsWith;
    private boolean nearby;
    private boolean byEntrance;
    private boolean there;
    private Vec3 thereEmptyWhere;
    private long thereIn = -1L;
    private BlockPos thereWhere;
    private long thereSearchIn;
    private Vec3 nearbyEmptyWhere;
    private long nearbyWillSayIn = -600L;
    private long releaseIn;
    private boolean release2;
    private BlockStock.Pit pitEntrance;
    private BlockPos entrancePit;
    private long searchEntranceIn = -1200L;
    static final long THERE_BETWEEN = 400L;
    private static final int[][] NEIGHBOR_THERE = new int[][]{{5, 0}, {-5, 0}, {0, 5}, {0, -5}, {4, 4}, {4, -4}, {-4, 4}, {-4, -4}};
    static final int GO_AROUND = 60000;

    static boolean off() {
        return WALL && !onPrepWall;
    }

    public static int all2(BoryaEntity who) {
        if (who.bag() instanceof BoryaSack sack) {
            ItemStack var3 = who.getMainHandItem();
            return sack.blockInCell() + sack.blockInSack() + (BoryaSack.block(var3) ? var3.getCount() : 0);
        } else {
            return 0;
        }
    }

    public boolean need() {
        return this.need;
    }

    public float shareInWindow(BoryaEntity who) {
        return this.need ? Math.min(1.0F, all2(who) / 128.0F) : -1.0F;
    }

    boolean mayNearby() {
        return this.nearby;
    }

    boolean mayEntrance() {
        return this.byEntrance;
    }

    boolean release2() {
        return this.release2;
    }

    boolean mayThere() {
        return this.there;
    }

    boolean holdThere(long now2) {
        return this.release2 && this.need && this.thereIn >= 0L && now2 - this.thereIn <= 400L;
    }

    void thereEmpty(BoryaEntity who) {
        this.thereEmptyWhere = who.position();
        this.there = false;
    }

    public void release() {
        this.release2 = true;
        this.releaseIn = 0L;
        this.thereIn = -1L;
        McFriend.LOGGER.info("Боря: блоки — ты отпустил: не в походе, рядом с тобой не копаю");
    }

    Player youNearest() {
        return this.youNearest;
    }

    BlockStock.Pit place3() {
        return this.place3;
    }

    boolean moveHouse() {
        return this.moveHouse;
    }

    boolean willSayDeparture() {
        return this.willSayDeparture;
    }

    void willSayDeparture(boolean was) {
        this.willSayDeparture = was;
        this.moveHouse = false;
    }

    void nearbyEmpty() {
        this.nearbyEmptyWhere = this.youWhere;
        this.nearby = false;
    }

    boolean nearbySay(long now2) {
        if (now2 - this.nearbyWillSayIn < 600L) {
            return false;
        }

        this.nearbyWillSayIn = now2;
        return true;
    }

    void badPlace2() {
        if (this.place3 != null) {
            this.bad.add(this.place3.center);
            McFriend.LOGGER.info("Боря: блоки — до места {} не дойти, ищу другое", this.place3.center.toShortString());
            this.place3 = null;
            this.searchIn = -1200L;
        }
    }

    void badEntrance() {
        if (this.pitEntrance != null) {
            this.bad.add(this.pitEntrance.center);
            McFriend.LOGGER.info("Боря: блоки — у входа место {} не выходит, ищу другое", this.pitEntrance.center.toShortString());
            this.pitEntrance = null;
            this.searchEntranceIn = -1200L;
        }
    }

    public void tick(BoryaEntity who) {
        if (who.level() instanceof ServerLevel world3) {
            if (off()) {
                if (who.tickCount % 10 == 0 && who.bag() instanceof BoryaSack sack) {
                    sack.collectMoreBlock();
                }

                this.need = false;
                this.nearby = false;
                this.byEntrance = false;
                this.there = false;
            } else {
                BoryaEntity.PickedUp p = who.pickedUp();
                if (p != null && p != this.sawGift) {
                    this.sawGift = p;
                    this.gift2(who, p);
                }

                if (who.tickCount % 10 == 0) {
                    if (who.bag() instanceof BoryaSack sack) {
                        sack.collectMoreBlock();
                    }

                    int all2 = all2(who);
                    if (all2 < 16 && !this.need) {
                        this.need = true;
                        McFriend.LOGGER.info("Боря: блоки — осталось {}, нужны", all2);
                    }

                    if (all2 >= 128 && this.need) {
                        this.need = false;
                        this.willSayDeparture = false;
                        McFriend.LOGGER.info("Боря: блоки — полно, {}", all2);
                    }

                    if (all2 >= 16) {
                        this.asked2 = false;
                    }

                    if (this.release2 && this.releaseIn == 0L) {
                        this.releaseIn = world3.getGameTime();
                    }

                    if (this.release2 && (who.switched("ходить за мной") || who.tasks().current() instanceof Follow) && world3.getGameTime() - this.releaseIn > 40L) {
                        this.release2 = false;
                        McFriend.LOGGER.info("Боря: блоки — снова за тобой: поход");
                    }

                    if (!who.mine().waitEntrance(who)) {
                        this.pitEntrance = null;
                        this.entrancePit = null;
                    }

                    long now2 = world3.getGameTime();
                    this.youStands(world3, who, now2);
                    this.nearby = this.countsNearby(world3, who, now2);
                    this.byEntrance = this.countsEntrance(world3, who);
                    this.there = this.countsThere(world3, who);
                    if (this.there || net.donila.friend.task.Blocks.digThere(who)) {
                        this.thereIn = now2;
                    }

                    this.asked(world3, who);
                }
            }
        }
    }

    private boolean countsThere(ServerLevel world3, BoryaEntity who) {
        if (this.need && this.release2 && !this.byOwnHome(who) && !who.ordered() && !who.isSleeping() && !who.isInWater() && !who.inFaint()) {
            if (day(world3) && !Sleep.youLayDown(world3, who) && !(who.meters().value("энергия") < 5.0) && (!world3.isRaining() || !world3.isRainingAt(who.blockPosition().above()))) {
                Task task2 = who.tasks().current();
                if (task2 != null && !(task2 instanceof NothingToDo) && !(task2 instanceof Blocks)) {
                    return false;
                }

                BlockPos feet = who.blockPosition();
                if (this.mayThereWhere(world3, who, feet)) {
                    this.thereWhere = feet;
                    return true;
                }

                long now2 = world3.getGameTime();
                if (now2 - this.thereSearchIn < 20L) {
                    return false;
                }

                this.thereSearchIn = now2;

                for (int[] with : NEIGHBOR_THERE) {
                    int x = feet.getX() + with[0];
                    int z = feet.getZ() + with[1];
                    BlockPos where = new BlockPos(x, world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
                    if (Math.abs(where.getY() - feet.getY()) <= 3 && this.mayThereWhere(world3, who, where)) {
                        this.thereWhere = where;
                        return true;
                    }
                }

                return false;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private boolean mayThereWhere(ServerLevel world3, BoryaEntity who, BlockPos where) {
        return this.thereEmptyWhere != null && Vec3.atBottomCenterOf(where).distanceTo(this.thereEmptyWhere) < 3.0
            ? false
            : BlockStock.Pit.nearby(world3, where).fit(world3, who.home().home(), null, 4) >= 4;
    }

    BlockPos thereWhere() {
        return this.thereWhere;
    }

    private void youStands(ServerLevel world3, BoryaEntity who, long now2) {
        Player you = world3.getNearestPlayer(who, 8.0);
        if (you != null && !you.isSpectator()) {
            if (you != this.youNearest || this.youWhere == null || you.position().distanceTo(this.youWhere) > 1.0) {
                this.youNearest = you;
                this.youWhere = you.position();
                this.youStandsWith = now2;
            }
        } else {
            this.youNearest = null;
            this.youWhere = null;
        }
    }

    private boolean countsNearby(ServerLevel world3, BoryaEntity who, long now2) {
        if (!this.need || this.release2 || this.youNearest == null || now2 - this.youStandsWith < 60L || this.youWhere == this.nearbyEmptyWhere) {
            return false;
        } else if (who.ordered()
            || who.isSleeping()
            || who.isInWater()
            || who.inFaint()
            || this.byOwnHome(who)
            || who.distanceTo(this.youNearest) > 6.0) {
            return false;
        } else if (day(world3)
            && !Sleep.youLayDown(world3, who)
            && !(who.meters().value("энергия") < 5.0)
            && (!world3.isRaining() || !world3.isRainingAt(this.youNearest.blockPosition().above()))) {
            Task task2 = who.tasks().current();
            return task2 == null || task2 instanceof NothingToDo || task2 instanceof Blocks || task2 instanceof Follow behind && behind.standsNearby(who)
                ? BlockStock.Pit.nearby(world3, this.youNearest.blockPosition()).fit(world3, who.home().home(), this.youNearest, 4) >= 4
                : false;
        } else {
            return false;
        }
    }

    private boolean countsEntrance(ServerLevel world3, BoryaEntity who) {
        Task task2 = who.tasks().current();
        if (!this.need || !(task2 instanceof AtEntrance) && !(task2 instanceof Blocks) || !who.mine().waitEntrance(who) || who.isInWater()) {
            return false;
        } else {
            return day(world3) && !(who.meters().value("энергия") < 5.0) && (!world3.isRaining() || !world3.isRainingAt(who.blockPosition().above()))
                ? this.pitEntrance(world3, who) != null
                : false;
        }
    }

    BlockStock.Pit pitEntrance(ServerLevel world3, BoryaEntity who) {
        BlockPos entrance = who.mine().entrance();
        if (entrance == null) {
            return null;
        }

        if (this.pitEntrance != null && entrance.equals(this.entrancePit) && !this.pitEntrance.ended) {
            return this.pitEntrance;
        }

        long now2 = world3.getGameTime();
        if (now2 - this.searchEntranceIn < 1200L) {
            return null;
        }

        this.searchEntranceIn = now2;
        this.pitEntrance = null;
        BlockPos ts = this.foundPlace(world3, who, who.home().home(), entrance);
        if (ts == null) {
            BlockStock.Pit there = BlockStock.Pit.byFeet(world3, who.blockPosition(), 8, 2, 2);
            if (there.fit(world3, who.home().home(), null, 4) >= 4) {
                this.pitEntrance = there;
                this.entrancePit = entrance.immutable();
                McFriend.LOGGER.info("Боря: блоки — у входа {} места нет, копаю ямой вокруг себя", entrance.toShortString());
                return this.pitEntrance;
            }
        }

        if (ts == null) {
            if (this.unclear) {
                this.searchEntranceIn = now2 - 1200L + 200L;
                McFriend.LOGGER.info("Боря: блоки — у входа {} не понял, куда дойду, жду", entrance.toShortString());
            } else {
                McFriend.LOGGER.info("Боря: блоки — у входа {} земли до {} блоков нет", entrance.toShortString(), 64);
            }

            return null;
        } else {
            this.pitEntrance = BlockStock.Pit.tookOff(world3, ts, 8, 2, 2);
            this.entrancePit = entrance.immutable();
            McFriend.LOGGER
                .info(
                    "Боря: блоки — место у входа в шахту {}, от входа {} бл",
                    ts.toShortString(),
                    String.format("%.0f", Math.hypot(ts.getX() - entrance.getX(), ts.getZ() - entrance.getZ()))
                );
            return this.pitEntrance;
        }
    }

    private void asked(ServerLevel world3, BoryaEntity who) {
        if (!this.asked2 && this.nowhere && all2(who) < 16 && !who.angry() && who.tickCount % 40 == 0) {
            Task task2 = who.tasks().current();
            if (task2 == null || task2 instanceof NothingToDo || task2 instanceof HomeIdle || task2 instanceof Follow) {
                Player you = world3.getNearestPlayer(who, 8.0);
                if (you instanceof ServerPlayer && !you.isSpectator() && who.hasLineOfSight(you)) {
                    if (who.answer2(Lines.BLOCK_GIVE, you)) {
                        this.asked2 = true;
                        McFriend.LOGGER.info("Боря: блоки — земли рядом нет, попросил у тебя");
                    }
                }
            }
        }
    }

    private void gift2(BoryaEntity who, BoryaEntity.PickedUp p) {
        if (p.offFrom() != null && BoryaSack.block(p.what())) {
            int to = all2(who) - p.what().getCount();
            if (WoodStock.stoneNotGrip(who, p, who.stockTree().need2())) {
                McFriend.LOGGER
                    .info("Боря: блоки — ты дал {} {}, было {}: спасибо — за камень на вещи", new Object[]{p.what().getCount(), p.what().getItem(), to});
            } else if (who.level() instanceof ServerLevel world3 && who.stockIron().stoneOnPrepFurnace(who, world3, p)) {
                McFriend.LOGGER
                    .info("Боря: блоки — ты дал {} {}, было {}: спасибо — за булыжник на печку", new Object[]{p.what().getCount(), p.what().getItem(), to});
            } else {
                if (to < 128) {
                    who.answer2(Lines.BLOCK_THANKS, p.offFrom());
                } else if (to >= 192) {
                    who.answer2(Lines.BLOCK_MANY, p.offFrom());
                }

                McFriend.LOGGER.info("Боря: блоки — ты дал {} {}, было {}", new Object[]{p.what().getCount(), p.what().getItem(), to});
            }
        }
    }

    static boolean day(ServerLevel world3) {
        long t = world3.getDayTime() % 24000L;
        return t < 11000L || t >= 23460L;
    }

    static boolean sunset(ServerLevel world3) {
        long t = world3.getDayTime() % 24000L;
        return t >= 11500L && t < 23460L;
    }

    boolean byOwnHome(BoryaEntity who) {
        HomeMemory.Home home = who.home().home();
        if (home == null) {
            return false;
        } else {
            return offFromEdgeHome(home, who.getX(), who.getZ()) <= 32.0
                ? true
                : this.place3 != null
                    && Math.hypot(who.getX() - (this.place3.center.getX() + 0.5), who.getZ() - (this.place3.center.getZ() + 0.5)) <= this.place3.radius + 8;
        }
    }

    public static double offFromEdgeHome(HomeMemory.Home home, double x, double z) {
        float[] xs = home.cornerX();
        float[] zs = home.cornerZ();
        int n = xs.length;
        if (n < 3) {
            return Math.hypot(x - home.x(), z - home.z());
        }

        boolean inside = true;

        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            if ((xs[j] - xs[i]) * (z - zs[i]) - (zs[j] - zs[i]) * (x - xs[i]) < -1.0E-9) {
                inside = false;
                break;
            }
        }

        if (inside) {
            return 0.0;
        }

        double nearest = Double.MAX_VALUE;

        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            double ax = xs[i];
            double az = zs[i];
            double bx = xs[j];
            double bz = zs[j];
            double dx = bx - ax;
            double dz = bz - az;
            double length = dx * dx + dz * dz;
            double t = length <= 1.0E-9 ? 0.0 : Mth.clamp(((x - ax) * dx + (z - az) * dz) / length, 0.0, 1.0);
            nearest = Math.min(nearest, Math.hypot(x - (ax + t * dx), z - (az + t * dz)));
        }

        return nearest;
    }

    BlockStock.Pit place3(BoryaEntity who, ServerLevel world3, HomeMemory.Home home) {
        if (this.place3 != null) {
            if (offFromEdgeHome(home, this.place3.center.getX() + 0.5, this.place3.center.getZ() + 0.5) <= 32.0) {
                McFriend.LOGGER.info("Боря: блоки — дом подрос, моё место {} теперь у дома, ищу новое", this.place3.center.toShortString());
                this.place3 = null;
                this.moveHouse = true;
                this.searchIn = -1200L;
            } else {
                if (!this.place3.ended) {
                    return this.place3;
                }

                McFriend.LOGGER.info("Боря: блоки — место {} выкопано, ищу новое", this.place3.center.toShortString());
                this.place3 = null;
                this.searchIn = -1200L;
            }
        }

        long now2 = world3.getGameTime();
        if (now2 - this.searchIn < 1200L) {
            return null;
        }

        this.searchIn = now2;
        BlockPos ts = this.foundPlace(world3, who, home, null);
        if (ts == null && this.unclear) {
            this.searchIn = now2 - 1200L + 200L;
            return null;
        }

        if (ts == null) {
            if (!this.nowhere) {
                McFriend.LOGGER.info("Боря: блоки — земли до {} блоков от дома нет", 64);
            }

            this.nowhere = true;
            return null;
        } else {
            this.nowhere = false;
            this.place3 = BlockStock.Pit.tookOff(world3, ts, 8, 2, 2);
            McFriend.LOGGER
                .info("Боря: блоки — место копать {}, от дома {} бл", ts.toShortString(), String.format("%.0f", offFromEdgeHome(home, ts.getX() + 0.5, ts.getZ() + 0.5)));
            return this.place3;
        }
    }

    private BlockPos foundPlace(ServerLevel world3, BoryaEntity who, HomeMemory.Home home, BlockPos fromWhere) {
        this.unclear = false;
        BlockPos startN = null;
        if (home != null && (BoryaBed.inHome(home, who.blockPosition()) || offFromEdgeHome(home, who.getX(), who.getZ()) <= 0.0)) {
            startN = behindDoor(world3, who, home);
            if (startN == null) {
                this.unclear = true;
                return null;
            }
        }

        double x0;
        double x1;
        double z0;
        double z1;
        if (fromWhere != null) {
            x0 = x1 = fromWhere.getX();
            z0 = z1 = fromWhere.getZ();
        } else {
            float[] xs = home.cornerX();
            float[] zs = home.cornerZ();
            x0 = home.x() - 8.0;
            x1 = home.x() + 8.0;
            z0 = home.z() - 8.0;
            z1 = home.z() + 8.0;

            for (int i = 0; i < xs.length; i++) {
                x0 = Math.min(x0, xs[i]);
                x1 = Math.max(x1, xs[i]);
                z0 = Math.min(z0, zs[i]);
                z1 = Math.max(z1, zs[i]);
            }
        }

        int ox0 = Mth.floor(x0 - 64.0 - 8.0);
        int ox1 = Mth.ceil(x1 + 64.0 + 8.0);
        int oz0 = Mth.floor(z0 - 64.0 - 8.0);
        int oz1 = Mth.ceil(z1 + 64.0 + 8.0);
        LongOpenHashSet willReach = fromWhere != null ? null : goAround(world3, who, home, ox0, ox1, oz0, oz1, startN);
        if (willReach != null && willReach.size() < 100) {
            this.unclear = true;
            return null;
        }

        List<double[]> candidate = new ArrayList<>();

        for (int x = Mth.floor(x0 - 64.0); x <= Mth.ceil(x1 + 64.0); x += 4) {
            for (int z = Mth.floor(z0 - 64.0); z <= Mth.ceil(z1 + 64.0); z += 4) {
                double d3 = fromWhere != null ? Math.hypot(x - fromWhere.getX(), z - fromWhere.getZ()) : offFromEdgeHome(home, x + 0.5, z + 0.5);
                boolean byHome = home != null && (fromWhere == null ? d3 : offFromEdgeHome(home, x + 0.5, z + 0.5)) <= 35.0;
                if (!byHome && !(d3 > 64.0) && (willReach == null || willReach.contains(pillar2(x, z)))) {
                    boolean bad = false;

                    for (BlockPos p : this.bad) {
                        if (Math.abs(p.getX() - x) <= 8 && Math.abs(p.getZ() - z) <= 8) {
                            bad = true;
                            break;
                        }
                    }

                    if (!bad) {
                        candidate.add(new double[]{x, z, d3});
                    }
                }
            }
        }

        candidate.sort((a, b) -> Double.compare(a[2], b[2]));
        Placed setDown = Placed.of(world3);
        BlockPos best = null;
        double firstD = 0.0;
        int bestSlope = -1;
        int checked = 0;

        for (double[] toward : candidate) {
            if (best != null && toward[2] > firstD + 8.0 || ++checked > 120) {
                break;
            }

            int x = (int)toward[0];
            int z = (int)toward[1];
            BlockPos top = new BlockPos(x, BlockStock.Pit.topPillar(world3, x, z), z);
            if (BlockStock.Pit.ground(world3.getBlockState(top))) {
                int fit = 0;
                int lower = Integer.MAX_VALUE;
                int height = Integer.MIN_VALUE;

                for (int dx = -2; dx <= 2; dx++) {
                    for (int dz = -2; dz <= 2; dz++) {
                        BlockPos cell = new BlockPos(x + dx, BlockStock.Pit.topPillar(world3, x + dx, z + dz), z + dz);
                        if (BlockStock.Pit.mayDig(world3, cell, home, null)) {
                            fit++;
                            lower = Math.min(lower, cell.getY());
                            height = Math.max(height, cell.getY());
                        }
                    }
                }

                if (fit >= 15 && !setDown.existsNearby(top, 8)) {
                    int SLOPE = height - lower;
                    if (best == null) {
                        firstD = toward[2];
                    }

                    if (best == null || SLOPE > bestSlope) {
                        best = top;
                        bestSlope = SLOPE;
                    }
                }
            }
        }

        return best;
    }

    static BlockPos behindDoor(ServerLevel world3, BoryaEntity who, HomeMemory.Home home) {
        float[] xs = home.cornerX();
        float[] zs = home.cornerZ();
        if (xs.length < 3) {
            return null;
        }

        int x0 = Integer.MAX_VALUE;
        int x1 = Integer.MIN_VALUE;
        int z0 = Integer.MAX_VALUE;
        int z1 = Integer.MIN_VALUE;

        for (int i = 0; i < xs.length; i++) {
            x0 = Math.min(x0, Mth.floor(xs[i]));
            x1 = Math.max(x1, Mth.ceil(xs[i]));
            z0 = Math.min(z0, Mth.floor(zs[i]));
            z1 = Math.max(z1, Mth.ceil(zs[i]));
        }

        BlockPos door = null;
        BlockPos OPENING = null;
        double doorNearest = Double.MAX_VALUE;
        double openingNearest = Double.MAX_VALUE;

        for (int y = home.lower() - 1; y <= home.lower() + 2; y++) {
            for (int x = x0 - 1; x <= x1 + 1; x++) {
                for (int z = z0 - 1; z <= z1 + 1; z++) {
                    BlockPos p = new BlockPos(x, y, z);
                    BlockState s = world3.getBlockState(p);
                    if (s.getBlock() instanceof DoorBlock && s.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER) {
                        Direction toward = (Direction)s.getValue(DoorBlock.FACING);

                        for (BlockPos by : new BlockPos[]{p.relative(toward), p.relative(toward.getOpposite())}) {
                            BlockPos feet = outsideGettingUp(world3, home, by);
                            double d3 = feet == null ? Double.MAX_VALUE : who.distanceToSqr(Vec3.atBottomCenterOf(feet));
                            if (d3 < doorNearest) {
                                doorNearest = d3;
                                door = feet;
                            }
                        }
                    } else if (door == null && BoryaBed.inHome(home, p) && gettingUp(world3, p)) {
                        for (Direction toward : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                            BlockPos feet = outsideGettingUp(world3, home, p.relative(toward));
                            double d3 = feet == null ? Double.MAX_VALUE : who.distanceToSqr(Vec3.atBottomCenterOf(feet));
                            if (d3 < openingNearest) {
                                openingNearest = d3;
                                OPENING = feet;
                            }
                        }
                    }
                }
            }
        }

        BlockPos where = door != null ? door : OPENING;
        if (where != null) {
            McFriend.LOGGER.info("Боря: блоки — я в доме, место ищу от {} {}", door != null ? "двери" : "проёма", where.toShortString());
        }

        return where;
    }

    private static BlockPos outsideGettingUp(ServerLevel world3, HomeMemory.Home home, BlockPos by) {
        if (!BoryaBed.inHome(home, by) && !(offFromEdgeHome(home, by.getX() + 0.5, by.getZ() + 0.5) <= 0.0)) {
            for (int down = 0; down <= 2; down++) {
                BlockPos feet = by.below(down);
                if (gettingUp(world3, feet)) {
                    return feet;
                }

                if (!world3.getBlockState(feet).getCollisionShape(world3, feet).isEmpty()) {
                    return null;
                }
            }

            return null;
        } else {
            return null;
        }
    }

    private static boolean gettingUp(ServerLevel world3, BlockPos feet) {
        return world3.getBlockState(feet).getCollisionShape(world3, feet).isEmpty()
            && world3.getFluidState(feet).isEmpty()
            && world3.getBlockState(feet.above()).getCollisionShape(world3, feet.above()).isEmpty()
            && !world3.getBlockState(feet.below()).getCollisionShape(world3, feet.below()).isEmpty();
    }

    private static long pillar2(int x, int z) {
        return (long)x << 32 | z & 4294967295L;
    }

    private static LongOpenHashSet goAround(ServerLevel world3, BoryaEntity who, HomeMemory.Home home, int x0, int x1, int z0, int z1, BlockPos startN) {
        LongOpenHashSet wasThere = new LongOpenHashSet();
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        int sx = startN != null ? startN.getX() : who.getBlockX();
        int sz = startN != null ? startN.getZ() : who.getBlockZ();
        int sy = startN != null ? startN.getY() - 1 : Mth.floor(who.getY() + 0.01) - 1;
        wasThere.add(pillar2(sx, sz));
        queue.add(new int[]{sx, sz, sy});
        if (world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, sx, sz) - 1 > sy + 1) {
            for (int dx = -6; dx <= 6; dx++) {
                for (int dz = -6; dz <= 6; dz++) {
                    int x = sx + dx;
                    int z = sz + dz;
                    if (x >= x0 && x <= x1 && z >= z0 && z <= z1 && world3.hasChunkAt(new BlockPos(x, 0, z))) {
                        int y = world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
                        if (Math.abs(y - sy) <= 1 && wasThere.add(pillar2(x, z))) {
                            queue.add(new int[]{x, z, y});
                        }
                    }
                }
            }
        }

        int[][] sides = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        Placed setDown = Placed.of(world3);

        while (!queue.isEmpty() && wasThere.size() < 60000) {
            int[] toward = queue.poll();

            for (int[] with : sides) {
                int nx = toward[0] + with[0];
                int nz = toward[1] + with[1];
                if (nx >= x0 && nx <= x1 && nz >= z0 && nz <= z1 && !wasThere.contains(pillar2(nx, nz)) && world3.hasChunkAt(new BlockPos(nx, 0, nz))) {
                    int ny = world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, nx, nz) - 1;
                    BlockPos top = new BlockPos(nx, ny, nz);
                    if (!world3.getFluidState(top).is(FluidTags.LAVA)
                        && (home == null || !BoryaBed.inHome(home, new BlockPos(nx, home.lower(), nz)))
                        && (ny - toward[2] <= 1 && toward[2] - ny <= 3 || Terrain.natural(world3.getBlockState(top)) && !setDown.exists(top))) {
                        wasThere.add(pillar2(nx, nz));
                        queue.add(new int[]{nx, nz, ny});
                    }
                }
            }
        }

        return wasThere;
    }

    public void saved(CompoundTag tag) {
        tag.putBoolean("БлокиНужда", this.need);
        tag.putBoolean("БлокиСказалУход", this.willSayDeparture);
        tag.putBoolean("БлокиПереехало", this.moveHouse);
        tag.putBoolean("БлокиОтпущен", this.release2);
        if (this.place3 != null) {
            tag.putLong("БлокиМесто", this.place3.center.asLong());
            tag.putIntArray("БлокиВерх", this.place3.top);
            tag.putInt("БлокиРадиус", this.place3.radius);
        }
    }

    public void readIt(CompoundTag tag) {
        this.need = tag.getBoolean("БлокиНужда");
        this.willSayDeparture = tag.getBoolean("БлокиСказалУход");
        this.moveHouse = tag.getBoolean("БлокиПереехало");
        this.release2 = tag.getBoolean("БлокиОтпущен");
        this.releaseIn = 0L;
        this.place3 = null;
        if (tag.contains("БлокиМесто") && tag.contains("БлокиВерх")) {
            int[] top = tag.getIntArray("БлокиВерх");
            int n = 17;
            if (top.length == n * n) {
                this.place3 = new BlockStock.Pit(BlockPos.of(tag.getLong("БлокиМесто")), 8, 2, top, Math.max(2, tag.getInt("БлокиРадиус")));
            }
        }
    }

    static final class Pit {
        final BlockPos center;
        final int bound;
        final int layer;
        final int[] top;
        int radius;
        boolean ended;
        final Set<Long> skipped = new HashSet<>();
        static final int NEARBY_ALONG_HEIGHT = 2;

        Pit(BlockPos center, int bound, int layer, int[] top, int radius) {
            this.center = center.immutable();
            this.bound = bound;
            this.layer = layer;
            this.top = top;
            this.radius = Math.min(radius, bound);
        }

        static BlockStock.Pit tookOff(ServerLevel world3, BlockPos center, int bound, int layer, int radius) {
            int n = 2 * bound + 1;
            int[] top = new int[n * n];

            for (int dx = -bound; dx <= bound; dx++) {
                for (int dz = -bound; dz <= bound; dz++) {
                    int x = center.getX() + dx;
                    int z = center.getZ() + dz;
                    top[(dx + bound) * n + dz + bound] = world3.hasChunkAt(new BlockPos(x, 0, z)) ? topPillar(world3, x, z) : Integer.MIN_VALUE;
                }
            }

            return new BlockStock.Pit(center, bound, layer, top, radius);
        }

        static BlockStock.Pit nearby(ServerLevel world3, BlockPos where) {
            return byFeet(world3, where, 5, 1, 5);
        }

        static BlockStock.Pit byFeet(ServerLevel world3, BlockPos where, int bound, int layer, int radius) {
            BlockStock.Pit ya = tookOff(world3, where, bound, layer, radius);

            for (int i = 0; i < ya.top.length; i++) {
                if (ya.top[i] != Integer.MIN_VALUE && Math.abs(ya.top[i] - (where.getY() - 1)) > 2) {
                    ya.top[i] = Integer.MIN_VALUE;
                }
            }

            return ya;
        }

        static int topPillar(ServerLevel world3, int x, int z) {
            int y = world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
            if (world3.getBlockState(new BlockPos(x, y, z)).is(Blocks.SNOW)) {
                y--;
            }

            return y;
        }

        static boolean ground(BlockState s) {
            return s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.DIRT) || s.is(Blocks.PODZOL) || s.is(Blocks.MYCELIUM);
        }

        static boolean withTopMay(BlockState s) {
            return s.isAir()
                || s.is(Blocks.SNOW)
                || s.is(Blocks.SHORT_GRASS)
                || s.is(Blocks.TALL_GRASS)
                || s.is(Blocks.FERN)
                || s.is(Blocks.LARGE_FERN)
                || s.is(Blocks.DEAD_BUSH);
        }

        static boolean mayDig(ServerLevel world3, BlockPos toward, HomeMemory.Home home, Player you) {
            if (world3.isLoaded(toward) && ground(world3.getBlockState(toward)) && withTopMay(world3.getBlockState(toward.above()))) {
                int sky = world3.getHeight(Types.MOTION_BLOCKING, toward.getX(), toward.getZ());

                for (int y = toward.getY() + 2; y < sky && y < toward.getY() + 24; y++) {
                    if (!withTopMay(world3.getBlockState(new BlockPos(toward.getX(), y, toward.getZ())))) {
                        return false;
                    }
                }

                BlockPos under = toward.below();
                if (world3.getBlockState(under).getCollisionShape(world3, under).isEmpty()) {
                    return false;
                }

                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        for (int dz = -1; dz <= 1; dz++) {
                            if (!world3.getFluidState(toward.offset(dx, dy, dz)).isEmpty()) {
                                return false;
                            }
                        }
                    }
                }

                Placed setDown = Placed.of(world3);
                if (setDown.existsNearby(toward, 1)) {
                    return false;
                } else {
                    return home == null || !BoryaBed.inHome(home, toward) && !(BlockStock.offFromEdgeHome(home, toward.getX() + 0.5, toward.getZ() + 0.5) <= 32.0)
                        ? you == null
                            || Math.abs(toward.getX() + 0.5 - you.getX()) >= 1.3
                            || Math.abs(toward.getZ() + 0.5 - you.getZ()) >= 1.3
                            || toward.getY() >= you.getY()
                            || toward.getY() < you.getY() - 3.0
                        : false;
                }
            } else {
                return false;
            }
        }

        private int top(int dx, int dz) {
            int n = 2 * this.bound + 1;
            return this.top[(dx + this.bound) * n + dz + this.bound];
        }

        BlockPos next(ServerLevel world3, BoryaEntity who, HomeMemory.Home home, Player you) {
            while (true) {
                BlockPos best = null;
                double nearest = Double.MAX_VALUE;

                for (int layer2 = 0; layer2 < this.layer; layer2++) {
                    int r = this.radius - layer2;

                    for (int dx = -r; dx <= r; dx++) {
                        for (int dz = -r; dz <= r; dz++) {
                            int in = this.top(dx, dz);
                            if (in != Integer.MIN_VALUE) {
                                BlockPos toward = new BlockPos(this.center.getX() + dx, in - layer2, this.center.getZ() + dz);
                                if (!this.skipped.contains(toward.asLong()) && mayDig(world3, toward, home, you)) {
                                    double d3 = who.distanceToSqr(Vec3.atCenterOf(toward));
                                    if (d3 < nearest) {
                                        nearest = d3;
                                        best = toward;
                                    }
                                }
                            }
                        }
                    }
                }

                if (best != null) {
                    return best;
                }

                if (this.radius >= this.bound) {
                    this.ended = true;
                    return null;
                }

                this.radius++;
            }
        }

        int fit(ServerLevel world3, HomeMemory.Home home, Player you, int grip2) {
            int fit = 0;

            for (int layer2 = 0; layer2 < this.layer; layer2++) {
                int r = this.radius - layer2;

                for (int dx = -r; dx <= r; dx++) {
                    for (int dz = -r; dz <= r; dz++) {
                        int in = this.top(dx, dz);
                        if (in != Integer.MIN_VALUE && mayDig(world3, new BlockPos(this.center.getX() + dx, in - layer2, this.center.getZ() + dz), home, you)) {
                            if (++fit >= grip2) {
                                return fit;
                            }
                        }
                    }
                }
            }

            return fit;
        }
    }
}
