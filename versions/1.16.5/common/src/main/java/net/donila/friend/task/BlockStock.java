/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.lang.invoke.LambdaMetafactory;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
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
import net.donila.friend.task.Follow;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.donila.friend.task.Blocks;
import net.donila.friend.task.WoodStock;
import net.donila.friend.task.AtEntrance;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.tag.FluidTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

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
    private Pit place3;
    private boolean moveHouse;
    private boolean willSayDeparture;
    private boolean nowhere;
    private boolean unclear;
    private long searchIn = -1200L;
    private final List<BlockPos> bad = new ArrayList<BlockPos>();
    private boolean asked2;
    private BoryaEntity.PickedUp sawGift;
    private PlayerEntity youNearest;
    private Vec3d youWhere;
    private long youStandsWith;
    private boolean nearby;
    private boolean byEntrance;
    private boolean there;
    private Vec3d thereEmptyWhere;
    private long thereIn = -1L;
    private BlockPos thereWhere;
    private long thereSearchIn;
    private Vec3d nearbyEmptyWhere;
    private long nearbyWillSayIn = -600L;
    private long releaseIn;
    private boolean release2;
    private Pit pitEntrance;
    private BlockPos entrancePit;
    private long searchEntranceIn = -1200L;
    static final long THERE_BETWEEN = 400L;
    private static final int[][] NEIGHBOR_THERE = new int[][]{{5, 0}, {-5, 0}, {0, 5}, {0, -5}, {4, 4}, {4, -4}, {-4, 4}, {-4, -4}};
    static final int GO_AROUND = 60000;

    static boolean off() {
        return WALL && !onPrepWall;
    }

    public static int all2(BoryaEntity who) {
        Inventory inventory = who.bag();
        if (!(inventory instanceof BoryaSack)) {
            return 0;
        }
        BoryaSack sack = (BoryaSack)inventory;
        ItemStack hand = who.getMainHandStack();
        return sack.blockInCell() + sack.blockInSack() + (BoryaSack.block(hand) ? hand.getCount() : 0);
    }

    public boolean need() {
        return this.need;
    }

    public float shareInWindow(BoryaEntity who) {
        return this.need ? Math.min(1.0f, (float)BlockStock.all2(who) / 128.0f) : -1.0f;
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
        this.thereEmptyWhere = who.getPos();
        this.there = false;
    }

    public void release() {
        this.release2 = true;
        this.releaseIn = 0L;
        this.thereIn = -1L;
        McFriend.LOGGER.info("Боря: блоки — ты отпустил: не в походе, рядом с тобой не копаю");
    }

    PlayerEntity youNearest() {
        return this.youNearest;
    }

    Pit place3() {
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
        int all2;
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        if (BlockStock.off()) {
            Inventory inventory;
            if (who.age % 10 == 0 && (inventory = who.bag()) instanceof BoryaSack) {
                BoryaSack sack = (BoryaSack)inventory;
                sack.collectMoreBlock();
            }
            this.need = false;
            this.nearby = false;
            this.byEntrance = false;
            this.there = false;
            return;
        }
        BoryaEntity.PickedUp p = who.pickedUp();
        if (p != null && p != this.sawGift) {
            this.sawGift = p;
            this.gift2(who, p);
        }
        if (who.age % 10 != 0) {
            return;
        }
        Inventory inventory = who.bag();
        if (inventory instanceof BoryaSack) {
            BoryaSack sack = (BoryaSack)inventory;
            sack.collectMoreBlock();
        }
        if ((all2 = BlockStock.all2(who)) < 16 && !this.need) {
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
            this.releaseIn = world3.getTime();
        }
        if (this.release2 && (who.switched("ходить за мной") || who.tasks().current() instanceof Follow) && world3.getTime() - this.releaseIn > 40L) {
            this.release2 = false;
            McFriend.LOGGER.info("Боря: блоки — снова за тобой: поход");
        }
        if (!who.mine().waitEntrance(who)) {
            this.pitEntrance = null;
            this.entrancePit = null;
        }
        long now2 = world3.getTime();
        this.youStands(world3, who, now2);
        this.nearby = this.countsNearby(world3, who, now2);
        this.byEntrance = this.countsEntrance(world3, who);
        this.there = this.countsThere(world3, who);
        if (this.there || Blocks.digThere(who)) {
            this.thereIn = now2;
        }
        this.asked(world3, who);
    }

    private boolean countsThere(ServerWorld world3, BoryaEntity who) {
        if (!this.need || !this.release2 || this.byOwnHome(who) || who.ordered() || who.isSleeping() || who.isTouchingWater() || who.inFaint()) {
            return false;
        }
        if (!BlockStock.day(world3) || Sleep.youLayDown(world3, who) || who.meters().value("энергия") < 5.0 || world3.isRaining() && world3.hasRain(who.getBlockPos().up())) {
            return false;
        }
        Task task2 = who.tasks().current();
        if (task2 != null && !(task2 instanceof NothingToDo) && !(task2 instanceof Blocks)) {
            return false;
        }
        BlockPos feet = who.getBlockPos();
        if (this.mayThereWhere(world3, who, feet)) {
            this.thereWhere = feet;
            return true;
        }
        long now2 = world3.getTime();
        if (now2 - this.thereSearchIn < 20L) {
            return false;
        }
        this.thereSearchIn = now2;
        for (int[] with : NEIGHBOR_THERE) {
            int z;
            int x = feet.getX() + with[0];
            BlockPos where = new BlockPos(x, world3.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z = feet.getZ() + with[1]), z);
            if (Math.abs(where.getY() - feet.getY()) > 3 || !this.mayThereWhere(world3, who, where)) continue;
            this.thereWhere = where;
            return true;
        }
        return false;
    }

    private boolean mayThereWhere(ServerWorld world3, BoryaEntity who, BlockPos where) {
        if (this.thereEmptyWhere != null && Vec3d.ofBottomCenter((Vec3i)where).distanceTo(this.thereEmptyWhere) < 3.0) {
            return false;
        }
        return Pit.nearby(world3, where).fit(world3, who.home().home(), null, 4) >= 4;
    }

    BlockPos thereWhere() {
        return this.thereWhere;
    }

    private void youStands(ServerWorld world3, BoryaEntity who, long now2) {
        PlayerEntity you = world3.getClosestPlayer((Entity)who, 8.0);
        if (you == null || you.isSpectator()) {
            this.youNearest = null;
            this.youWhere = null;
            return;
        }
        if (you != this.youNearest || this.youWhere == null || you.getPos().distanceTo(this.youWhere) > 1.0) {
            this.youNearest = you;
            this.youWhere = you.getPos();
            this.youStandsWith = now2;
        }
    }

    private boolean countsNearby(ServerWorld world3, BoryaEntity who, long now2) {
        Follow behind;
        if (!this.need || this.release2 || this.youNearest == null || now2 - this.youStandsWith < 60L || this.youWhere == this.nearbyEmptyWhere) {
            return false;
        }
        if (who.ordered() || who.isSleeping() || who.isTouchingWater() || who.inFaint() || this.byOwnHome(who) || (double)who.distanceTo((Entity)this.youNearest) > 6.0) {
            return false;
        }
        if (!BlockStock.day(world3) || Sleep.youLayDown(world3, who) || who.meters().value("энергия") < 5.0 || world3.isRaining() && world3.hasRain(this.youNearest.getBlockPos().up())) {
            return false;
        }
        Task task2 = who.tasks().current();
        if (!(task2 == null || task2 instanceof NothingToDo || task2 instanceof Blocks || task2 instanceof Follow && (behind = (Follow)task2).standsNearby(who))) {
            return false;
        }
        return Pit.nearby(world3, this.youNearest.getBlockPos()).fit(world3, who.home().home(), this.youNearest, 4) >= 4;
    }

    private boolean countsEntrance(ServerWorld world3, BoryaEntity who) {
        Task task2 = who.tasks().current();
        if (!this.need || !(task2 instanceof AtEntrance) && !(task2 instanceof Blocks) || !who.mine().waitEntrance(who) || who.isTouchingWater()) {
            return false;
        }
        if (!BlockStock.day(world3) || who.meters().value("энергия") < 5.0 || world3.isRaining() && world3.hasRain(who.getBlockPos().up())) {
            return false;
        }
        return this.pitEntrance(world3, who) != null;
    }

    Pit pitEntrance(ServerWorld world3, BoryaEntity who) {
        Pit there;
        BlockPos entrance = who.mine().entrance();
        if (entrance == null) {
            return null;
        }
        if (this.pitEntrance != null && entrance.equals(this.entrancePit) && !this.pitEntrance.ended) {
            return this.pitEntrance;
        }
        long now2 = world3.getTime();
        if (now2 - this.searchEntranceIn < 1200L) {
            return null;
        }
        this.searchEntranceIn = now2;
        this.pitEntrance = null;
        BlockPos ts = this.foundPlace(world3, who, who.home().home(), entrance);
        if (ts == null && (there = Pit.byFeet(world3, who.getBlockPos(), 8, 2, 2)).fit(world3, who.home().home(), null, 4) >= 4) {
            this.pitEntrance = there;
            this.entrancePit = entrance.toImmutable();
            McFriend.LOGGER.info("Боря: блоки — у входа {} места нет, копаю ямой вокруг себя", entrance.toShortString());
            return this.pitEntrance;
        }
        if (ts == null) {
            if (this.unclear) {
                this.searchEntranceIn = now2 - 1200L + 200L;
                McFriend.LOGGER.info("Боря: блоки — у входа {} не понял, куда дойду, жду", entrance.toShortString());
            } else {
                McFriend.LOGGER.info("Боря: блоки — у входа {} земли до {} блоков нет", entrance.toShortString(), 64);
            }
            return null;
        }
        this.pitEntrance = Pit.tookOff(world3, ts, 8, 2, 2);
        this.entrancePit = entrance.toImmutable();
        McFriend.LOGGER.info("Боря: блоки — место у входа в шахту {}, от входа {} бл", ts.toShortString(), String.format("%.0f", Math.hypot(ts.getX() - entrance.getX(), ts.getZ() - entrance.getZ())));
        return this.pitEntrance;
    }

    private void asked(ServerWorld world3, BoryaEntity who) {
        if (this.asked2 || !this.nowhere || BlockStock.all2(who) >= 16 || who.angry() || who.age % 40 != 0) {
            return;
        }
        Task task2 = who.tasks().current();
        if (!(task2 == null || task2 instanceof NothingToDo || task2 instanceof HomeIdle || task2 instanceof Follow)) {
            return;
        }
        PlayerEntity you = world3.getClosestPlayer((Entity)who, 8.0);
        if (!(you instanceof ServerPlayerEntity) || you.isSpectator() || !who.canSee((Entity)you)) {
            return;
        }
        if (who.answer2(Lines.BLOCK_GIVE, you)) {
            this.asked2 = true;
            McFriend.LOGGER.info("Боря: блоки — земли рядом нет, попросил у тебя");
        }
    }

    private void gift2(BoryaEntity who, BoryaEntity.PickedUp p) {
        if (p.offFrom() == null || !BoryaSack.block(p.what())) {
            return;
        }
        int to = BlockStock.all2(who) - p.what().getCount();
        if (WoodStock.stoneNotGrip(who, p, who.stockTree().need2())) {
            McFriend.LOGGER.info("Боря: блоки — ты дал {} {}, было {}: спасибо — за камень на вещи", new Object[]{p.what().getCount(), p.what().getItem(), to});
            return;
        }
        World world = who.getEntityWorld();
        if (world instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            if (who.stockIron().stoneOnPrepFurnace(who, world3, p)) {
                McFriend.LOGGER.info("Боря: блоки — ты дал {} {}, было {}: спасибо — за булыжник на печку", new Object[]{p.what().getCount(), p.what().getItem(), to});
                return;
            }
        }
        if (to < 128) {
            who.answer2(Lines.BLOCK_THANKS, p.offFrom());
        } else if (to >= 192) {
            who.answer2(Lines.BLOCK_MANY, p.offFrom());
        }
        McFriend.LOGGER.info("Боря: блоки — ты дал {} {}, было {}", new Object[]{p.what().getCount(), p.what().getItem(), to});
    }

    static boolean day(ServerWorld world3) {
        long t = world3.getTimeOfDay() % 24000L;
        return t < 11000L || t >= 23460L;
    }

    static boolean sunset(ServerWorld world3) {
        long t = world3.getTimeOfDay() % 24000L;
        return t >= 11500L && t < 23460L;
    }

    boolean byOwnHome(BoryaEntity who) {
        HomeMemory.Home home = who.home().home();
        if (home == null) {
            return false;
        }
        if (BlockStock.offFromEdgeHome(home, who.getX(), who.getZ()) <= 32.0) {
            return true;
        }
        return this.place3 != null && Math.hypot(who.getX() - ((double)this.place3.center.getX() + 0.5), who.getZ() - ((double)this.place3.center.getZ() + 0.5)) <= (double)(this.place3.radius + 8);
    }

    public static double offFromEdgeHome(HomeMemory.Home home, double x, double z) {
        float[] xs = home.cornerX();
        float[] zs = home.cornerZ();
        int n = xs.length;
        if (n < 3) {
            return Math.hypot(x - home.x(), z - home.z());
        }
        boolean inside = true;
        for (int i = 0; i < n; ++i) {
            int j = (i + 1) % n;
            if (!((double)(xs[j] - xs[i]) * (z - (double)zs[i]) - (double)(zs[j] - zs[i]) * (x - (double)xs[i]) < -1.0E-9)) continue;
            inside = false;
            break;
        }
        if (inside) {
            return 0.0;
        }
        double nearest = Double.MAX_VALUE;
        for (int i = 0; i < n; ++i) {
            int j = (i + 1) % n;
            double bx = xs[j];
            double ax = xs[i];
            double dx = bx - ax;
            double bz = zs[j];
            double az = zs[i];
            double dz = bz - az;
            double length = dx * dx + dz * dz;
            double t = length <= 1.0E-9 ? 0.0 : MathHelper.clamp((double)(((x - ax) * dx + (z - az) * dz) / length), (double)0.0, (double)1.0);
            nearest = Math.min(nearest, Math.hypot(x - (ax + t * dx), z - (az + t * dz)));
        }
        return nearest;
    }

    Pit place3(BoryaEntity who, ServerWorld world3, HomeMemory.Home home) {
        long now2;
        if (this.place3 != null) {
            if (BlockStock.offFromEdgeHome(home, (double)this.place3.center.getX() + 0.5, (double)this.place3.center.getZ() + 0.5) <= 32.0) {
                McFriend.LOGGER.info("Боря: блоки — дом подрос, моё место {} теперь у дома, ищу новое", this.place3.center.toShortString());
                this.place3 = null;
                this.moveHouse = true;
                this.searchIn = -1200L;
            } else if (this.place3.ended) {
                McFriend.LOGGER.info("Боря: блоки — место {} выкопано, ищу новое", this.place3.center.toShortString());
                this.place3 = null;
                this.searchIn = -1200L;
            } else {
                return this.place3;
            }
        }
        if ((now2 = world3.getTime()) - this.searchIn < 1200L) {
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
        }
        this.nowhere = false;
        this.place3 = Pit.tookOff(world3, ts, 8, 2, 2);
        McFriend.LOGGER.info("Боря: блоки — место копать {}, от дома {} бл", ts.toShortString(), String.format("%.0f", BlockStock.offFromEdgeHome(home, (double)ts.getX() + 0.5, (double)ts.getZ() + 0.5)));
        return this.place3;
    }

    /*
     * Unable to fully structure code
     */
    private BlockPos foundPlace(ServerWorld world3, BoryaEntity who, HomeMemory.Home home, BlockPos fromWhere) {
        this.unclear = false;
        BlockPos startN = null;
        if (home != null && (BoryaBed.inHome(home, who.getBlockPos()) || BlockStock.offFromEdgeHome(home, who.getX(), who.getZ()) <= 0.0) && (startN = BlockStock.behindDoor(world3, who, home)) == null) {
            this.unclear = true;
            return null;
        }
        double x0;
        double x1;
        double z0;
        double z1;
        if (fromWhere != null) {
            x0 = x1 = (double)fromWhere.getX();
            z0 = z1 = (double)fromWhere.getZ();
        } else {
            float[] xs = home.cornerX();
            float[] zs = home.cornerZ();
            x0 = home.x() - 8.0;
            x1 = home.x() + 8.0;
            z0 = home.z() - 8.0;
            z1 = home.z() + 8.0;
            for (int i = 0; i < xs.length; ++i) {
                x0 = Math.min(x0, (double)xs[i]);
                x1 = Math.max(x1, (double)xs[i]);
                z0 = Math.min(z0, (double)zs[i]);
                z1 = Math.max(z1, (double)zs[i]);
            }
        }
        int ox0 = MathHelper.floor(x0 - 64.0 - 8.0);
        int ox1 = MathHelper.ceil(x1 + 64.0 + 8.0);
        int oz0 = MathHelper.floor(z0 - 64.0 - 8.0);
        int oz1 = MathHelper.ceil(z1 + 64.0 + 8.0);
        LongOpenHashSet willReach = fromWhere != null ? null : BlockStock.goAround(world3, who, home, ox0, ox1, oz0, oz1, startN);
        if (willReach != null && willReach.size() < 100) {
            this.unclear = true;
            return null;
        }
        ArrayList<double[]> candidate = new ArrayList<double[]>();
        for (int x = MathHelper.floor(x0 - 64.0); x <= MathHelper.ceil(x1 + 64.0); x += 4) {
            for (int z = MathHelper.floor(z0 - 64.0); z <= MathHelper.ceil(z1 + 64.0); z += 4) {
                double d3 = fromWhere != null ? Math.hypot(x - fromWhere.getX(), z - fromWhere.getZ()) : BlockStock.offFromEdgeHome(home, (double)x + 0.5, (double)z + 0.5);
                // Оба перехода CFR вели к уДома = false; проверка дома закрывает NPE.
                boolean byHome = home != null && (fromWhere == null ? d3 : BlockStock.offFromEdgeHome(home, (double)x + 0.5, (double)z + 0.5)) <= 35.0;
                if (byHome || d3 > 64.0 || willReach != null && !willReach.contains(BlockStock.pillar2(x, z))) continue;
                boolean bad = false;
                for (BlockPos p : this.bad) {
                    if (Math.abs(p.getX() - x) > 8 || Math.abs(p.getZ() - z) > 8) continue;
                    bad = true;
                    break;
                }
                if (bad) continue;
                candidate.add(new double[]{x, z, d3});
            }
        }
        candidate.sort((a, b) -> Double.compare(a[2], b[2]));
        Placed setDown = Placed.of(world3);
        BlockPos best = null;
        double firstD = 0.0;
        int bestSlope = -1;
        int checked = 0;
        int x;
        int z;
        BlockPos top;
        int fit;
        int lower;
        int height;
        int SLOPE;
        BlockPos cell;
        for (double[] toward : candidate) {
            if (best != null && toward[2] > firstD + 8.0 || ++checked > 120) break;
            x = (int)toward[0];
            z = (int)toward[1];
            top = new BlockPos(x, Pit.topPillar(world3, x, z), z);
            if (!Pit.ground(world3.getBlockState(top))) continue;
            fit = 0;
            lower = 0x7FFFFFFF;
            height = -2147483648;
            for (int dx = -2; dx <= 2; ++dx) {
                for (int dz = -2; dz <= 2; ++dz) {
                    cell = new BlockPos(x + dx, Pit.topPillar(world3, x + dx, z + dz), z + dz);
                    if (!Pit.mayDig(world3, cell, home, null)) continue;
                    ++fit;
                    lower = Math.min(lower, cell.getY());
                    height = Math.max(height, cell.getY());
                }
            }
            if (fit < 15 || setDown.existsNearby(top, 8)) continue;
            SLOPE = height - lower;
            if (best == null) {
                firstD = toward[2];
            }
            if (best != null && SLOPE <= bestSlope) continue;
            best = top;
            bestSlope = SLOPE;
        }
        return best;
    }

    static BlockPos behindDoor(ServerWorld world3, BoryaEntity who, HomeMemory.Home home) {
        BlockPos where;
        float[] xs = home.cornerX();
        float[] zs = home.cornerZ();
        if (xs.length < 3) {
            return null;
        }
        int x0 = Integer.MAX_VALUE;
        int x1 = Integer.MIN_VALUE;
        int z0 = Integer.MAX_VALUE;
        int z1 = Integer.MIN_VALUE;
        for (int i = 0; i < xs.length; ++i) {
            x0 = Math.min(x0, MathHelper.floor((float)xs[i]));
            x1 = Math.max(x1, MathHelper.ceil((float)xs[i]));
            z0 = Math.min(z0, MathHelper.floor((float)zs[i]));
            z1 = Math.max(z1, MathHelper.ceil((float)zs[i]));
        }
        BlockPos door = null;
        BlockPos OPENING = null;
        double doorNearest = Double.MAX_VALUE;
        double openingNearest = Double.MAX_VALUE;
        for (int y = home.lower() - 1; y <= home.lower() + 2; ++y) {
            for (int x = x0 - 1; x <= x1 + 1; ++x) {
                for (int z = z0 - 1; z <= z1 + 1; ++z) {
                    BlockPos p = new BlockPos(x, y, z);
                    BlockState s = world3.getBlockState(p);
                    if (s.getBlock() instanceof DoorBlock && s.get((Property)DoorBlock.HALF) == DoubleBlockHalf.LOWER) {
                        Direction toward = (Direction)s.get((Property)DoorBlock.FACING);
                        for (BlockPos by : new BlockPos[]{p.offset(toward), p.offset(toward.getOpposite())}) {
                            double d3;
                            BlockPos feet = BlockStock.outsideGettingUp(world3, home, by);
                            double d = d3 = feet == null ? Double.MAX_VALUE : who.squaredDistanceTo(Vec3d.ofBottomCenter((Vec3i)feet));
                            if (!(d3 < doorNearest)) continue;
                            doorNearest = d3;
                            door = feet;
                        }
                        continue;
                    }
                    if (door != null || !BoryaBed.inHome(home, p) || !BlockStock.gettingUp(world3, p)) continue;
                    for (Direction toward : Direction.Type.HORIZONTAL) {
                        BlockPos feet = BlockStock.outsideGettingUp(world3, home, p.offset(toward));
                        double d = feet == null ? Double.MAX_VALUE : who.squaredDistanceTo(Vec3d.ofBottomCenter((Vec3i)feet));
                        double d3 = d;
                        if (!(d3 < openingNearest)) continue;
                        openingNearest = d3;
                        OPENING = feet;
                    }
                }
            }
        }
        BlockPos blockPos = where = door != null ? door : OPENING;
        if (where != null) {
            McFriend.LOGGER.info("Боря: блоки — я в доме, место ищу от {} {}", (door != null ? "двери" : "проёма"), where.toShortString());
        }
        return where;
    }

    private static BlockPos outsideGettingUp(ServerWorld world3, HomeMemory.Home home, BlockPos by) {
        if (BoryaBed.inHome(home, by) || BlockStock.offFromEdgeHome(home, (double)by.getX() + 0.5, (double)by.getZ() + 0.5) <= 0.0) {
            return null;
        }
        for (int down = 0; down <= 2; ++down) {
            BlockPos feet = by.down(down);
            if (BlockStock.gettingUp(world3, feet)) {
                return feet;
            }
            if (world3.getBlockState(feet).getCollisionShape((BlockView)world3, feet).isEmpty()) continue;
            return null;
        }
        return null;
    }

    private static boolean gettingUp(ServerWorld world3, BlockPos feet) {
        return world3.getBlockState(feet).getCollisionShape((BlockView)world3, feet).isEmpty() && world3.getFluidState(feet).isEmpty() && world3.getBlockState(feet.up()).getCollisionShape((BlockView)world3, feet.up()).isEmpty() && !world3.getBlockState(feet.down()).getCollisionShape((BlockView)world3, feet.down()).isEmpty();
    }

    private static long pillar2(int x, int z) {
        return (long)x << 32 | (long)z & 0xFFFFFFFFL;
    }

    private static LongOpenHashSet goAround(ServerWorld world3, BoryaEntity who, HomeMemory.Home home, int x0, int x1, int z0, int z1, BlockPos startN) {
        LongOpenHashSet wasThere = new LongOpenHashSet();
        ArrayDeque<int[]> queue = new ArrayDeque<int[]>();
        int sx = startN != null ? startN.getX() : who.getBlockPos().getX();
        int sz = startN != null ? startN.getZ() : who.getBlockPos().getZ();
        int sy = startN != null ? startN.getY() - 1 : MathHelper.floor((double)(who.getY() + 0.01)) - 1;
        wasThere.add(BlockStock.pillar2(sx, sz));
        queue.add(new int[]{sx, sz, sy});
        if (world3.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, sx, sz) - 1 > sy + 1) {
            for (int dx = -6; dx <= 6; ++dx) {
                for (int dz = -6; dz <= 6; ++dz) {
                    int y;
                    int x = sx + dx;
                    int z = sz + dz;
                    if (x < x0 || x > x1 || z < z0 || z > z1 || !world3.isChunkLoaded(new BlockPos(x, 0, z)) || Math.abs((y = world3.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z) - 1) - sy) > 1 || !wasThere.add(BlockStock.pillar2(x, z))) continue;
                    queue.add(new int[]{x, z, y});
                }
            }
        }
        int[][] sides = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        Placed setDown = Placed.of(world3);
        while (!queue.isEmpty() && wasThere.size() < 60000) {
            int[] toward = (int[])queue.poll();
            for (int[] with : sides) {
                int ny;
                BlockPos top;
                int nx = toward[0] + with[0];
                int nz = toward[1] + with[1];
                if (nx < x0 || nx > x1 || nz < z0 || nz > z1 || wasThere.contains(BlockStock.pillar2(nx, nz)) || !world3.isChunkLoaded(new BlockPos(nx, 0, nz)) || world3.getFluidState(top = new BlockPos(nx, ny = world3.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, nx, nz) - 1, nz)).isIn(FluidTags.LAVA) || home != null && BoryaBed.inHome(home, new BlockPos(nx, home.lower(), nz)) || (ny - toward[2] > 1 || toward[2] - ny > 3) && (!Terrain.natural(world3.getBlockState(top)) || setDown.exists(top))) continue;
                wasThere.add(BlockStock.pillar2(nx, nz));
                queue.add(new int[]{nx, nz, ny});
            }
        }
        return wasThere;
    }

    public void saved(NbtCompound tag) {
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

    public void readIt(NbtCompound tag) {
        int n;
        int[] top;
        this.need = tag.getBoolean("БлокиНужда");
        this.willSayDeparture = tag.getBoolean("БлокиСказалУход");
        this.moveHouse = tag.getBoolean("БлокиПереехало");
        this.release2 = tag.getBoolean("БлокиОтпущен");
        this.releaseIn = 0L;
        this.place3 = null;
        if (tag.contains("БлокиМесто") && tag.contains("БлокиВерх") && (top = tag.getIntArray("БлокиВерх")).length == (n = 17) * n) {
            this.place3 = new Pit(BlockPos.fromLong((long)tag.getLong("БлокиМесто")), 8, 2, top, Math.max(2, tag.getInt("БлокиРадиус")));
        }
    }

    static final class Pit {
        final BlockPos center;
        final int bound;
        final int layer;
        final int[] top;
        int radius;
        boolean ended;
        final Set<Long> skipped = new HashSet<Long>();
        static final int NEARBY_ALONG_HEIGHT = 2;

        Pit(BlockPos center, int bound, int layer, int[] top, int radius) {
            this.center = center.toImmutable();
            this.bound = bound;
            this.layer = layer;
            this.top = top;
            this.radius = Math.min(radius, bound);
        }

        static Pit tookOff(ServerWorld world3, BlockPos center, int bound, int layer, int radius) {
            int n = 2 * bound + 1;
            int[] top = new int[n * n];
            for (int dx = -bound; dx <= bound; ++dx) {
                for (int dz = -bound; dz <= bound; ++dz) {
                    int z;
                    int x = center.getX() + dx;
                    top[(dx + bound) * n + dz + bound] = world3.isChunkLoaded(new BlockPos(x, 0, z = center.getZ() + dz)) ? Pit.topPillar(world3, x, z) : Integer.MIN_VALUE;
                }
            }
            return new Pit(center, bound, layer, top, radius);
        }

        static Pit nearby(ServerWorld world3, BlockPos where) {
            return Pit.byFeet(world3, where, 5, 1, 5);
        }

        static Pit byFeet(ServerWorld world3, BlockPos where, int bound, int layer, int radius) {
            Pit ya = Pit.tookOff(world3, where, bound, layer, radius);
            for (int i = 0; i < ya.top.length; ++i) {
                if (ya.top[i] == Integer.MIN_VALUE || Math.abs(ya.top[i] - (where.getY() - 1)) <= 2) continue;
                ya.top[i] = Integer.MIN_VALUE;
            }
            return ya;
        }

        static int topPillar(ServerWorld world3, int x, int z) {
            int y = world3.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
            if (world3.getBlockState(new BlockPos(x, y, z)).isOf(net.minecraft.block.Blocks.SNOW)) {
                --y;
            }
            return y;
        }

        static boolean ground(BlockState s) {
            return s.isOf(net.minecraft.block.Blocks.GRASS_BLOCK) || s.isOf(net.minecraft.block.Blocks.DIRT) || s.isOf(net.minecraft.block.Blocks.PODZOL) || s.isOf(net.minecraft.block.Blocks.MYCELIUM);
        }

        static boolean withTopMay(BlockState s) {
            return s.isAir() || s.isOf(net.minecraft.block.Blocks.SNOW) || s.isOf(net.minecraft.block.Blocks.GRASS) || s.isOf(net.minecraft.block.Blocks.TALL_GRASS) || s.isOf(net.minecraft.block.Blocks.FERN) || s.isOf(net.minecraft.block.Blocks.LARGE_FERN) || s.isOf(net.minecraft.block.Blocks.DEAD_BUSH);
        }

        static boolean mayDig(ServerWorld world3, BlockPos toward, HomeMemory.Home home, PlayerEntity you) {
            if (!(world3.canSetBlock(toward) && Pit.ground(world3.getBlockState(toward)) && Pit.withTopMay(world3.getBlockState(toward.up())))) {
                return false;
            }
            int sky = world3.getTopY(Heightmap.Type.MOTION_BLOCKING, toward.getX(), toward.getZ());
            for (int y = toward.getY() + 2; y < sky && y < toward.getY() + 24; ++y) {
                if (Pit.withTopMay(world3.getBlockState(new BlockPos(toward.getX(), y, toward.getZ())))) continue;
                return false;
            }
            BlockPos under = toward.down();
            if (world3.getBlockState(under).getCollisionShape((BlockView)world3, under).isEmpty()) {
                return false;
            }
            for (int dx = -1; dx <= 1; ++dx) {
                for (int dy = -1; dy <= 1; ++dy) {
                    for (int dz = -1; dz <= 1; ++dz) {
                        if (world3.getFluidState(toward.add(dx, dy, dz)).isEmpty()) continue;
                        return false;
                    }
                }
            }
            Placed setDown = Placed.of(world3);
            if (setDown.existsNearby(toward, 1)) {
                return false;
            }
            if (home != null && (BoryaBed.inHome(home, toward) || BlockStock.offFromEdgeHome(home, (double)toward.getX() + 0.5, (double)toward.getZ() + 0.5) <= 32.0)) {
                return false;
            }
            return you == null || Math.abs((double)toward.getX() + 0.5 - you.getX()) >= 1.3 || Math.abs((double)toward.getZ() + 0.5 - you.getZ()) >= 1.3 || (double)toward.getY() >= you.getY() || (double)toward.getY() < you.getY() - 3.0;
        }

        private int top(int dx, int dz) {
            int n = 2 * this.bound + 1;
            return this.top[(dx + this.bound) * n + dz + this.bound];
        }

        BlockPos next(ServerWorld world3, BoryaEntity who, HomeMemory.Home home, PlayerEntity you) {
            while (true) {
                BlockPos best = null;
                double nearest = Double.MAX_VALUE;
                for (int layer2 = 0; layer2 < this.layer; ++layer2) {
                    int r = this.radius - layer2;
                    for (int dx = -r; dx <= r; ++dx) {
                        for (int dz = -r; dz <= r; ++dz) {
                            double d3;
                            BlockPos toward;
                            int in = this.top(dx, dz);
                            if (in == Integer.MIN_VALUE || this.skipped.contains((toward = new BlockPos(this.center.getX() + dx, in - layer2, this.center.getZ() + dz)).asLong()) || !Pit.mayDig(world3, toward, home, you) || !((d3 = who.squaredDistanceTo(Vec3d.ofCenter((Vec3i)toward))) < nearest)) continue;
                            nearest = d3;
                            best = toward;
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
                ++this.radius;
            }
        }

        int fit(ServerWorld world3, HomeMemory.Home home, PlayerEntity you, int grip2) {
            int fit = 0;
            for (int layer2 = 0; layer2 < this.layer; ++layer2) {
                int r = this.radius - layer2;
                for (int dx = -r; dx <= r; ++dx) {
                    for (int dz = -r; dz <= r; ++dz) {
                        int in = this.top(dx, dz);
                        if (in == Integer.MIN_VALUE || !Pit.mayDig(world3, new BlockPos(this.center.getX() + dx, in - layer2, this.center.getZ() + dz), home, you) || ++fit < grip2) continue;
                        return fit;
                    }
                }
            }
            return fit;
        }
    }
}

