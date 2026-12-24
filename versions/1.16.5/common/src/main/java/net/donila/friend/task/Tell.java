/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeEvents;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.Placed;
import net.donila.friend.home.Zones;
import net.donila.friend.task.Boom;
import net.donila.friend.task.Fear;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Sights;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Task;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

final class Tell
implements Task {
    static final int RANK = 1;
    static final double NEAREST = 2.5;
    static final double NEAREST_STOCK = 1.0;
    static final double FROM_MIDDLE = 8.0;
    static final int INNER = 1;
    static final int OUTER = 2;
    static final int DOWN = 4;
    static final int UP = 3;
    static final int OFF_FROM_WALL = 2;
    static final int TO_BUILDING = 3;
    static final int FLOOR_LOWER = 3;
    static final double STEPPED_TO = 0.6;
    static final double ALMOST_STEPPED_TO = 2.5;
    static final int BLOCK_TO = 4096;
    static final double REAIM = 2.0;
    static final int CHECK = 10;
    static final int GIVE_UP = 600;
    static final int REST = 40;
    static final int HOLD = 20;
    static final int TURN_MORE = 30;
    static final int THING = 10;
    static final int GAZE = 4;
    private static final double[] LIFTS = new double[]{0.15, -0.1, 0.25, 0.0};
    static final double ROOM = 12.0;
    static final double IN_FAR = 6.0;
    static final int SEARCH_SAW = 16;
    static final int AFTER_GAZE = 10;
    private Step step2 = Step.GO_IN;
    private PlayerEntity player;
    private BlockPos aim;
    private Vec3d aimedFrom;
    private int trip = -1;
    private boolean walking;
    private int walked;
    private int rest;
    private int nextCheck;
    private int nextLook;
    private BlockPos place3;
    private boolean inRoom;
    private Set<BlockPos> room = Set.of();
    private List<BlockPos> block2 = List.of();
    private HomeEvents.Said ready;
    private List<Gaze> gaze = List.of();
    private int number;
    private int rides;
    private int hold2;
    private boolean inspects2;
    private boolean fromHome;
    private boolean willSay;
    private HomeEvents.Said said;
    private boolean eye2;

    Tell() {
    }

    @Override
    public String name() {
        return "сказать тебе";
    }

    @Override
    public int rank() {
        return 1;
    }

    @Override
    public String doing() {
        return switch (this.step2.ordinal()) {
            default -> throw new IllegalStateException(null, null);
            case 0 -> {
                if (this.inRoom) {
                    yield "идёт в дом";
                }
                yield "идёт к постройке";
            }
            case 1 -> "осматривается";
            case 2 -> {
                if (this.rest > 0) {
                    yield "пережидает";
                }
                if (this.walking) {
                    yield "идёт к тебе";
                }
                yield "рядом";
            }
            case 3 -> "поворачивается к тебе";
            case 4 -> "говорит тебе";
            case 5 -> "не дойти, ждёт минуту";
        };
    }

    @Override
    public boolean claims(BoryaEntity who) {
        HomeEvents events = who.eventHome();
        if (!events.wait2() || events.deferred(who.getEntityWorld().getTime())) {
            return false;
        }
        if (who.angry()) {
            return false;
        }
        if (!(!who.weather().outsideRain() && !who.weather().inDryByRain() || who.weather().inSheltered() && Tell.inHome(who, events))) {
            return false;
        }
        this.look(who);
        return this.player != null && events.youAtBuilding(this.player) && !who.bubble().say() && !who.mine().cannotBehindByYou();
    }

    private static boolean inHome(BoryaEntity who, HomeEvents events) {
        Zones.Zone z2 = events.zones();
        return z2 != null && who.getY() >= (double)(z2.lower() - 1) && who.getY() <= (double)(z2.top() + 1) && HomeGuess.inside(z2, who.getX(), who.getZ());
    }

    @Override
    public void begin(BoryaEntity who) {
        this.step2 = Step.GO_IN;
        this.aim = null;
        this.aimedFrom = null;
        this.trip = -1;
        this.walking = false;
        this.walked = 0;
        this.rest = 0;
        this.nextCheck = 0;
        this.ready = null;
        this.gaze = List.of();
        this.number = 0;
        this.inspects2 = false;
        this.fromHome = false;
        this.willSay = false;
        this.said = null;
        this.eye2 = false;
        this.whereGettingUp(who);
        if (this.place3 == null) {
            McFriend.LOGGER.info("Боря: иду сказать тебе — у постройки встать негде, осмотрюсь у тебя; ты в {} бл", String.format("%.0f", Float.valueOf(who.distanceTo((Entity)this.player))));
            this.step2 = Step.TOWARD_YOU_DAT;
            return;
        }
        McFriend.LOGGER.info("Боря: иду сказать тебе — сперва {} {}; ты в {} бл", new Object[]{this.inRoom ? "в дом, в середину, мест в комнате " + this.room.size() + ", —" : "к постройке, комнаты нет, —", this.place3.toShortString(), String.format("%.0f", Float.valueOf(who.distanceTo((Entity)this.player)))});
        if (this.steppedTo2(who, false)) {
            this.inspects3(who);
            return;
        }
        who.withoutShovel(true);
        who.hurry(true);
        who.swimming(true);
        if (!who.WalkTo(this.place3)) {
            this.deferred3(who, "дороги нет");
            return;
        }
        this.trip = who.trip();
        this.walking = true;
        this.walked = 0;
    }

    @Override
    public boolean done(BoryaEntity who) {
        if (this.step2 == Step.DEFERRED) {
            return true;
        }
        if (this.step2 == Step.SAY) {
            return !this.willSay || !who.bubble().my(this);
        }
        return this.player == null || !who.eventHome().wait2() || !who.eventHome().youAtBuilding(this.player);
    }

    @Override
    public void end(BoryaEntity who) {
        this.scaredOff(who);
        who.eventHome().finishedSaying();
        if (this.mine(who)) {
            who.stop();
        }
        who.hurry(false);
        who.swimming(false);
        who.withoutShovel(false);
        this.releaseEye(who);
        this.aim = null;
        this.aimedFrom = null;
        this.trip = -1;
        this.walking = false;
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.player != null && this.player.getEntityWorld() != who.getEntityWorld()) {
            this.player = null;
        }
        this.look(who);
        if (this.player == null) {
            return;
        }
        switch (this.step2.ordinal()) {
            case 0: {
                this.call(who);
                break;
            }
            case 1: {
                this.inspects(who);
                break;
            }
            case 2: {
                this.towardYouDat(who);
                break;
            }
            case 3: {
                this.turns(who);
                break;
            }
        }
    }

    private void whereGettingUp(BoryaEntity who) {
        World world;
        this.place3 = null;
        this.inRoom = false;
        this.room = Set.of();
        this.block2 = List.of();
        Zones.Zone z2 = who.eventHome().zones();
        if (z2 == null || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        List<BlockPos> place2 = HomeGuess.place2(world3, z2, who.getHeight());
        if (!place2.isEmpty()) {
            this.inRoom = true;
            this.room = new HashSet<BlockPos>(place2);
            this.place3 = Tell.middle(place2, this.player);
            return;
        }
        this.block2 = Tell.block2(world3, z2);
        this.place3 = this.byBuilding(who, world3, z2);
    }

    private static BlockPos middle(List<BlockPos> place2, PlayerEntity you) {
        double x = 0.0;
        double y = 0.0;
        double z = 0.0;
        for (BlockPos p : place2) {
            x += (double)p.getX() + 0.5;
            y += (double)p.getY();
            z += (double)p.getZ() + 0.5;
        }
        x /= (double)place2.size();
        y /= (double)place2.size();
        z /= (double)place2.size();
        BlockPos your2 = you == null ? null : you.getBlockPos();
        BlockPos better = null;
        double nearest = Double.MAX_VALUE;
        for (BlockPos p : place2) {
            double dz;
            double dy;
            double dx;
            double far;
            if (p.equals(your2) || !((far = (dx = (double)p.getX() + 0.5 - x) * dx + (dy = (double)p.getY() - y) * dy + (dz = (double)p.getZ() + 0.5 - z) * dz) < nearest)) continue;
            nearest = far;
            better = p;
        }
        return better;
    }

    private BlockPos byBuilding(BoryaEntity who, ServerWorld world3, Zones.Zone z2) {
        if (this.block2.isEmpty()) {
            return null;
        }
        int x0 = Integer.MAX_VALUE;
        int x1 = Integer.MIN_VALUE;
        int z0 = Integer.MAX_VALUE;
        int z1 = Integer.MIN_VALUE;
        ArrayList<BlockPos> wall2 = new ArrayList<BlockPos>();
        for (BlockPos p : this.block2) {
            x0 = Math.min(x0, p.getX());
            x1 = Math.max(x1, p.getX());
            z0 = Math.min(z0, p.getZ());
            z1 = Math.max(z1, p.getZ());
            if (!Tell.wall(world3, p)) continue;
            wall2.add(p);
        }
        Vec3d with = Tell.center(this.block2);
        Spots.Columns columns = Spots.of((World)world3);
        BlockPos your2 = this.player == null ? null : this.player.getBlockPos();
        BlockPos better = null;
        double nearest = Double.MAX_VALUE;
        double towardBorya = Double.MAX_VALUE;
        for (int x = x0 - 3; x <= x1 + 3; ++x) {
            for (int z = z0 - 3; z <= z1 + 3; ++z) {
                BlockPos feet;
                if (!columns.loaded(x, z) || (feet = Spots.ground((BlockView)world3, x, z, z2.lower(), 3, 1, who.getHeight())) == null || feet.equals(your2) || Tell.to(wall2, feet, true) < 2 || Tell.to(this.block2, feet, false) > 3) continue;
                double dx = (double)x + 0.5 - with.x;
                double dz = (double)z + 0.5 - with.z;
                double far = dx * dx + dz * dz;
                double borya = feet.getSquaredDistance((Vec3i)who.getBlockPos());
                if (!(far < nearest - 1.0E-6) && (!(far < nearest + 1.0E-6) || !(borya < towardBorya))) continue;
                better = feet;
                nearest = far;
                towardBorya = borya;
            }
        }
        return better;
    }

    private static int to(List<BlockPos> block2, BlockPos feet, boolean inGrowth) {
        int nearest = Integer.MAX_VALUE;
        for (BlockPos p : block2) {
            if (inGrowth && (p.getY() < feet.getY() || p.getY() > feet.getY() + 1)) continue;
            nearest = Math.min(nearest, Math.max(Math.abs(p.getX() - feet.getX()), Math.abs(p.getZ() - feet.getZ())));
        }
        return nearest;
    }

    private static boolean wall(ServerWorld world3, BlockPos p) {
        BlockState s = world3.getBlockState(p);
        if (HomeGuess.furniture(s) || s.getBlock() instanceof DoorBlock || s.getLuminance() > 0) {
            return false;
        }
        VoxelShape form = s.getCollisionShape((BlockView)world3, p);
        return !form.isEmpty() && form.getMax(Direction.Axis.Y) > 0.5;
    }

    private static List<BlockPos> block2(ServerWorld world3, Zones.Zone z2) {
        Placed mark = Placed.of(world3);
        ArrayList<BlockPos> block2 = new ArrayList<BlockPos>();
        int x0 = Integer.MAX_VALUE;
        int x1 = Integer.MIN_VALUE;
        int z0 = Integer.MAX_VALUE;
        int z1 = Integer.MIN_VALUE;
        for (int i = 0; i < z2.x().length; ++i) {
            x0 = Math.min(x0, (int)Math.floor(z2.x()[i]));
            x1 = Math.max(x1, (int)Math.ceil(z2.x()[i]));
            z0 = Math.min(z0, (int)Math.floor(z2.z()[i]));
            z1 = Math.max(z1, (int)Math.ceil(z2.z()[i]));
        }
        for (int y = z2.lower(); y < z2.top(); ++y) {
            for (int x = x0; x < x1; ++x) {
                for (int z = z0; z < z1; ++z) {
                    BlockPos p;
                    if (!HomeGuess.inside(z2, (double)x + 0.5, (double)z + 0.5) || !mark.exists(p = new BlockPos(x, y, z))) continue;
                    block2.add(p);
                    if (block2.size() < 4096) continue;
                    return block2;
                }
            }
        }
        return block2;
    }

    private void call(BoryaEntity who) {
        if (this.steppedTo2(who, false)) {
            if (this.mine(who)) {
                who.stop();
            }
            this.walking = false;
            this.inspects3(who);
            return;
        }
        if (!this.mine(who)) {
            this.walking = false;
            if (this.steppedTo2(who, true)) {
                this.inspects3(who);
            } else {
                this.deferred3(who, String.format("ноги встали в %.0f бл от места", Math.sqrt(who.getBlockPos().getSquaredDistance((Vec3i)this.place3))));
            }
            return;
        }
        if (++this.walked > 600) {
            this.deferred3(who, "за 30 с не дошёл");
        }
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    private boolean steppedTo2(BoryaEntity who, boolean almost) {
        if (this.place3 == null) {
            return false;
        }
        BlockPos there = who.getBlockPos();
        if (this.inRoom) {
            if (!this.room.contains(there)) {
                return false;
            }
            if (almost) {
                return true;
            }
        }
        double dx = who.getX() - ((double)this.place3.getX() + 0.5);
        double dz = who.getZ() - ((double)this.place3.getZ() + 0.5);
        if (Math.abs(there.getY() - this.place3.getY()) > 1) return false;
        double d = Math.hypot(dx, dz);
        double d2 = almost ? 2.5 : 0.6;
        if (!(d <= d2)) return false;
        return true;
    }

    private void deferred3(BoryaEntity who, String whySo) {
        if (this.mine(who)) {
            who.stop();
        }
        this.walking = false;
        this.step2 = Step.DEFERRED;
        who.eventHome().deferred3(who.getEntityWorld().getTime());
        McFriend.LOGGER.info("Боря: {} — {}; реплика подождёт минуту", (this.inRoom ? "в дом не пройти" : "к постройке не подойти"), whySo);
    }

    private void inspects3(BoryaEntity who) {
        this.step2 = Step.INSPECTS;
        this.ready = who.eventHome().atReady(who);
        if (this.ready == null) {
            return;
        }
        ArrayList<Gaze> gaze = new ArrayList<Gaze>();
        if (this.ready.phrase().onPrepThing()) {
            for (HomeEvents.Thing thing2 : this.whichThing(who)) {
                gaze.add(new Gaze(thing2.where(), thing2));
            }
            McFriend.LOGGER.info("Боря: осматриваю новые вещи — {} из {}", gaze.size(), this.ready.thing().size());
        }
        if (gaze.isEmpty()) {
            List<Vec3d> point2 = this.inRoom ? this.room2(who) : this.building(who);
            for (Vec3d point : point2) {
                gaze.add(new Gaze(point, null));
            }
            McFriend.LOGGER.info("Боря: оглядываю {} — взглядов {}", (this.inRoom ? "комнату" : "постройку"), point2.size());
        }
        Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        Circle circle = this.circle(who);
        gaze.sort(Comparator.comparingDouble(in -> circle.where(eye2, in.where())));
        this.gaze = gaze;
        this.eye2 = true;
        this.lookOnPrep(who, 0);
    }

    private List<HomeEvents.Thing> whichThing(BoryaEntity who) {
        ArrayList<HomeEvents.Thing> saw22 = new ArrayList<HomeEvents.Thing>();
        for (HomeEvents.Thing thing2 : this.ready.thing()) {
            if (!Tell.saw(who, thing2)) continue;
            saw22.add(thing2);
            if (saw22.size() < 10) continue;
            break;
        }
        return saw22;
    }

    private static boolean saw(BoryaEntity who, HomeEvents.Thing thing2) {
        for (long cell : thing2.cell2()) {
            if (!Sights.sawInCell((Entity)who, BlockPos.fromLong((long)cell))) continue;
            return true;
        }
        return false;
    }

    private List<Vec3d> room2(BoryaEntity who) {
        Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        double towardYouDat = Math.atan2(this.player.getZ() - eye2.z, this.player.getX() - eye2.x);
        ArrayList<Vec3d> point2 = new ArrayList<Vec3d>();
        for (int i = 1; i <= 4; ++i) {
            double corner2 = towardYouDat + (double)i * 2.0 * Math.PI / 5.0;
            Vec3d whereTo = new Vec3d(Math.cos(corner2), LIFTS[(i - 1) % LIFTS.length], Math.sin(corner2)).normalize();
            BlockHitResult wall = who.getEntityWorld().raycast(new RaycastContext(eye2, eye2.add(whereTo.multiply(12.0)), RaycastContext.ShapeType.VISUAL, RaycastContext.FluidHandling.NONE, (Entity)who));
            point2.add(wall.getType() == HitResult.Type.MISS ? eye2.add(whereTo.multiply(6.0)) : wall.getPos());
        }
        return point2;
    }

    private List<Vec3d> building(BoryaEntity who) {
        World world;
        if (this.block2.isEmpty() && who.eventHome().zones() != null && (world = who.getEntityWorld()) instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            this.block2 = Tell.block2(world3, who.eventHome().zones());
        }
        if (this.block2.isEmpty()) {
            return List.of();
        }
        Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        Circle circle = this.circle(who);
        ArrayList<BlockPos> alongCircle = new ArrayList<BlockPos>(this.block2);
        alongCircle.sort(Comparator.comparingDouble(p -> circle.where(eye2, Vec3d.ofCenter((Vec3i)p))));
        ArrayList<Vec3d> point2 = new ArrayList<Vec3d>();
        int n = alongCircle.size();
        for (int i = 0; i < 4; ++i) {
            int k = n == 1 ? 0 : (int)Math.round((double)(i * (n - 1)) / 3.0);
            Vec3d point = Tell.saw2(who, alongCircle, k);
            if (point == null || point2.contains(point)) continue;
            point2.add(point);
        }
        return point2;
    }

    private static Vec3d saw2(BoryaEntity who, List<BlockPos> alongCircle, int k) {
        for (int step2 = 0; step2 <= 16; ++step2) {
            for (int i : new int[]{k + step2, k - step2}) {
                if (i < 0 || i >= alongCircle.size() || !Sights.sawInCell((Entity)who, alongCircle.get(i))) continue;
                return Vec3d.ofCenter((Vec3i)((Vec3i)alongCircle.get(i)));
            }
        }
        return null;
    }

    private Circle circle(BoryaEntity who) {
        Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        Zones.Zone z2 = who.eventHome().zones();
        boolean inside = this.inRoom || this.block2.isEmpty() || z2 != null && HomeGuess.inside(z2, who.getX(), who.getZ());
        return new Circle(Tell.corner2(eye2, inside ? this.player.getPos() : Tell.center(this.block2)), inside);
    }

    private void lookOnPrep(BoryaEntity who, int number) {
        this.number = number;
        this.rides = 0;
        this.hold2 = -1;
        if (number < this.gaze.size()) {
            who.eyes().look2(this.gaze.get(number).where(), false);
        }
    }

    private void inspects(BoryaEntity who) {
        if (this.ready == null) {
            return;
        }
        if (this.number >= this.gaze.size()) {
            this.inspects2 = true;
            this.afterInspects(who);
            return;
        }
        if (this.hold2 < 0) {
            if (who.eyes().onPrepGoals() || ++this.rides >= 30) {
                this.hold2 = 0;
            }
            return;
        }
        if (++this.hold2 < 20) {
            return;
        }
        Gaze in = this.gaze.get(this.number);
        if (in.thing2() != null) {
            this.ready.inspects(in.thing2());
        }
        this.lookOnPrep(who, this.number + 1);
    }

    private void afterInspects(BoryaEntity who) {
        if (this.nearby(who, 0.0)) {
            this.alongReturn(who, false);
            return;
        }
        if (this.fromHome(who)) {
            this.alongReturn(who, true);
            return;
        }
        McFriend.LOGGER.info("Боря: осмотрелся — иду к тебе, ты в {} бл{}", String.format("%.1f", Float.valueOf(who.distanceTo((Entity)this.player))), (who.eventHome().youInHome(this.player) ? "" : ", не в доме"));
        this.step2 = Step.TOWARD_YOU_DAT;
        this.releaseEye(who);
        who.withoutShovel(false);
    }

    private boolean nearby(BoryaEntity who, double stock) {
        return (double)who.distanceTo((Entity)this.player) <= 2.5 + stock && Sights.saw22((Entity)who, (Entity)this.player);
    }

    private boolean fromHome(BoryaEntity who) {
        boolean inHome = who.eventHome().youInHome(this.player) || this.room.contains(this.player.getBlockPos());
        return inHome && (double)who.distanceTo((Entity)this.player) <= 8.0 && Sights.saw22((Entity)who, (Entity)this.player);
    }

    private void alongReturn(BoryaEntity who, boolean fromHome) {
        this.step2 = Step.TURNS;
        this.fromHome = fromHome;
        this.eye2 = true;
        this.rides = 0;
        this.hold2 = -1;
        who.eyes().look2((Entity)this.player);
    }

    private void turns(BoryaEntity who) {
        if (this.fromHome ? !this.fromHome(who) : !this.nearby(who, 1.0)) {
            this.step2 = Step.TOWARD_YOU_DAT;
            this.releaseEye(who);
            who.withoutShovel(false);
            return;
        }
        who.eyes().look2((Entity)this.player);
        if (this.hold2 < 0) {
            if (who.eyes().onPrepGoals() || ++this.rides >= 30) {
                this.hold2 = 0;
            }
            return;
        }
        if (++this.hold2 >= 10) {
            this.say2(who);
        }
    }

    private void say2(BoryaEntity who) {
        McFriend.LOGGER.info("Боря: {} — {} бл, говорю", (this.fromHome ? "говорю из дома" : "дошёл до тебя"), String.format("%.1f", Float.valueOf(who.distanceTo((Entity)this.player))));
        this.said = who.eventHome().sayYouDat(who, this);
        this.willSay = this.said != null;
        this.step2 = Step.SAY;
        if (this.said != null) {
            who.eventHome().say(this.said);
        }
    }

    private void scaredOff(BoryaEntity who) {
        Task who2 = who.tasks().pushesOut();
        if (!(who2 instanceof Fear) && !(who2 instanceof Boom) && !(who2 instanceof Foe) || this.step2 == Step.DEFERRED) {
            return;
        }
        long now2 = who.getEntityWorld().getTime();
        if (this.step2 == Step.SAY) {
            if (this.said != null) {
                this.said.unsaid(now2);
                McFriend.LOGGER.info("Боря: спугнули на полуслове («{}») — через минуту скажу то же", who2.name());
            }
            return;
        }
        if (who.eventHome().wait2()) {
            who.eventHome().deferred3(now2);
            McFriend.LOGGER.info("Боря: спугнули («{}») — скажу через минуту", who2.name());
        }
    }

    private void towardYouDat(BoryaEntity who) {
        net.donila.friend.task.Gaze.eye3(who, (Entity)this.player);
        this.eye2 = true;
        if (this.rest > 0) {
            --this.rest;
            return;
        }
        if (this.nearby(who, 0.0)) {
            if (this.mine(who)) {
                who.stop();
            }
            who.hurry(false);
            this.walking = false;
            this.aim = null;
            if (this.inspects2) {
                this.alongReturn(who, false);
            } else {
                this.inspects3(who);
            }
            return;
        }
        if (this.walking && this.mine(who)) {
            this.onTheWay(who);
            return;
        }
        this.aimAt(who);
    }

    private void onTheWay(BoryaEntity who) {
        if (++this.walked > 600) {
            McFriend.LOGGER.info("Боря: до тебя не дойти, пережду");
            this.pause(who);
            return;
        }
        if (who.age < this.nextCheck) {
            return;
        }
        this.nextCheck = who.age + 10;
        if (this.aimedFrom != null && this.player.getPos().squaredDistanceTo(this.aimedFrom) > 4.0) {
            this.aimAt(who);
        }
    }

    private void aimAt(BoryaEntity who) {
        PlayerEntity you = this.player;
        Spots.Columns columns = Spots.of(who.getEntityWorld());
        BlockPos spot = Spots.near((BlockView)who.getEntityWorld(), columns, you.getBlockPos(), 1, 2, 4, 3, who.getBlockPos(), who.getHeight(), place3 -> Sights.sawFromThere((Entity)who, place3, (Entity)you));
        if (spot == null) {
            spot = Spots.near((BlockView)who.getEntityWorld(), columns, you.getBlockPos(), 1, 2, 4, 3, who.getBlockPos(), who.getHeight());
        }
        if (spot == null || spot.equals(who.getBlockPos())) {
            this.pause(who);
            return;
        }
        who.hurry(true);
        who.swimming(true);
        if (!who.WalkTo(spot)) {
            this.pause(who);
            return;
        }
        this.aim = spot;
        this.aimedFrom = you.getPos();
        this.trip = who.trip();
        this.walking = true;
        this.walked = 0;
        this.nextCheck = who.age + 10;
    }

    private void pause(BoryaEntity who) {
        if (this.mine(who)) {
            who.stop();
        }
        who.hurry(false);
        this.walking = false;
        this.aim = null;
        this.aimedFrom = null;
        this.trip = -1;
        this.rest = 40;
    }

    private boolean mine(BoryaEntity who) {
        return this.trip >= 0 && who.trip() == this.trip;
    }

    private void releaseEye(BoryaEntity who) {
        if (this.eye2) {
            who.eyes().release2();
            this.eye2 = false;
        }
    }

    private static double corner2(Vec3d offFrom, Vec3d to) {
        return Math.toDegrees(Math.atan2(to.z - offFrom.z, to.x - offFrom.x));
    }

    private static Vec3d center(List<BlockPos> block2) {
        double x = 0.0;
        double y = 0.0;
        double z = 0.0;
        for (BlockPos p : block2) {
            x += (double)p.getX() + 0.5;
            y += (double)p.getY() + 0.5;
            z += (double)p.getZ() + 0.5;
        }
        return new Vec3d(x / (double)block2.size(), y / (double)block2.size(), z / (double)block2.size());
    }

    private void look(BoryaEntity who) {
        if (who.age < this.nextLook && this.player != null) {
            return;
        }
        this.nextLook = who.age + 10;
        this.player = who.getEntityWorld().getClosestPlayer(who.getX(), who.getY(), who.getZ(), 64.0, entity -> EntityPredicates.EXCEPT_SPECTATOR.test(entity) && entity.isAlive());
    }

    private static enum Step {
        GO_IN,
        INSPECTS,
        TOWARD_YOU_DAT,
        TURNS,
        SAY,
        DEFERRED;

    }

    private record Gaze(Vec3d where, HomeEvents.Thing thing2) {
    }

    private record Circle(double support, boolean circle) {
        double where(Vec3d eye2, Vec3d point) {
            double by = MathHelper.wrapDegrees((double)(Tell.corner2(eye2, point) - this.support));
            return this.circle && by < 0.0 ? by + 360.0 : by;
        }
    }
}

