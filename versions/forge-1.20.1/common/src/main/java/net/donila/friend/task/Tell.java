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
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

final class Tell implements Task {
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
    private Tell.Step step2 = Tell.Step.GO_IN;
    private Player player;
    private BlockPos aim;
    private Vec3 aimedFrom;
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
    private List<Tell.Gaze> gaze = List.of();
    private int number;
    private int rides;
    private int hold2;
    private boolean inspects2;
    private boolean fromHome;
    private boolean willSay;
    private HomeEvents.Said said;
    private boolean eye2;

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
        return switch (this.step2) {
            case GO_IN -> this.inRoom ? "идёт в дом" : "идёт к постройке";
            case INSPECTS -> "осматривается";
            case TOWARD_YOU_DAT -> this.rest > 0 ? "пережидает" : (this.walking ? "идёт к тебе" : "рядом");
            case TURNS -> "поворачивается к тебе";
            case SAY -> "говорит тебе";
            case DEFERRED -> "не дойти, ждёт минуту";
        };
    }

    @Override
    public boolean claims(BoryaEntity who) {
        HomeEvents events = who.eventHome();
        if (!events.wait2() || events.deferred(who.level().getGameTime())) {
            return false;
        } else if (who.angry()) {
            return false;
        } else if (!who.weather().outsideRain() && !who.weather().inDryByRain() || who.weather().inSheltered() && inHome(who, events)) {
            this.look(who);
            return this.player != null && events.youAtBuilding(this.player) && !who.bubble().say() && !who.mine().cannotBehindByYou();
        } else {
            return false;
        }
    }

    private static boolean inHome(BoryaEntity who, HomeEvents events) {
        Zones.Zone z2 = events.zones();
        return z2 != null && who.getY() >= z2.lower() - 1 && who.getY() <= z2.top() + 1 && HomeGuess.inside(z2, who.getX(), who.getZ());
    }

    @Override
    public void begin(BoryaEntity who) {
        this.step2 = Tell.Step.GO_IN;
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
            McFriend.LOGGER
                .info("Боря: иду сказать тебе — у постройки встать негде, осмотрюсь у тебя; ты в {} бл", String.format("%.0f", who.distanceTo(this.player)));
            this.step2 = Tell.Step.TOWARD_YOU_DAT;
        } else {
            McFriend.LOGGER
                .info(
                    "Боря: иду сказать тебе — сперва {} {}; ты в {} бл",
                    new Object[]{
                        this.inRoom ? "в дом, в середину, мест в комнате " + this.room.size() + ", —" : "к постройке, комнаты нет, —",
                        this.place3.toShortString(),
                        String.format("%.0f", who.distanceTo(this.player))
                    }
                );
            if (this.steppedTo2(who, false)) {
                this.inspects3(who);
            } else {
                who.withoutShovel(true);
                who.hurry(true);
                who.swimming(true);
                if (!who.sendTo(this.place3)) {
                    this.deferred3(who, "дороги нет");
                } else {
                    this.trip = who.trip();
                    this.walking = true;
                    this.walked = 0;
                }
            }
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        if (this.step2 == Tell.Step.DEFERRED) {
            return true;
        } else {
            return this.step2 == Tell.Step.SAY
                ? !this.willSay || !who.bubble().my(this)
                : this.player == null || !who.eventHome().wait2() || !who.eventHome().youAtBuilding(this.player);
        }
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
        if (this.player != null && this.player.level() != who.level()) {
            this.player = null;
        }

        this.look(who);
        if (this.player != null) {
            switch (this.step2) {
                case GO_IN:
                    this.call(who);
                    break;
                case INSPECTS:
                    this.inspects(who);
                    break;
                case TOWARD_YOU_DAT:
                    this.towardYouDat(who);
                    break;
                case TURNS:
                    this.turns(who);
                case SAY:
                case DEFERRED:
            }
        }
    }

    private void whereGettingUp(BoryaEntity who) {
        this.place3 = null;
        this.inRoom = false;
        this.room = Set.of();
        this.block2 = List.of();
        Zones.Zone z2 = who.eventHome().zones();
        if (z2 != null && who.level() instanceof ServerLevel world3) {
            List<BlockPos> place2 = HomeGuess.place2(world3, z2, who.getBbHeight());
            if (!place2.isEmpty()) {
                this.inRoom = true;
                this.room = new HashSet<>(place2);
                this.place3 = middle(place2, this.player);
            } else {
                this.block2 = block2(world3, z2);
                this.place3 = this.byBuilding(who, world3, z2);
            }
        }
    }

    private static BlockPos middle(List<BlockPos> place2, Player you) {
        double x = 0.0;
        double y = 0.0;
        double z = 0.0;

        for (BlockPos p : place2) {
            x += p.getX() + 0.5;
            y += p.getY();
            z += p.getZ() + 0.5;
        }

        x /= place2.size();
        y /= place2.size();
        z /= place2.size();
        BlockPos your2 = you == null ? null : you.blockPosition();
        BlockPos better = null;
        double nearest = Double.MAX_VALUE;

        for (BlockPos p : place2) {
            if (!p.equals(your2)) {
                double dx = p.getX() + 0.5 - x;
                double dy = p.getY() - y;
                double dz = p.getZ() + 0.5 - z;
                double far = dx * dx + dy * dy + dz * dz;
                if (far < nearest) {
                    nearest = far;
                    better = p;
                }
            }
        }

        return better;
    }

    private BlockPos byBuilding(BoryaEntity who, ServerLevel world3, Zones.Zone z2) {
        if (this.block2.isEmpty()) {
            return null;
        }

        int x0 = Integer.MAX_VALUE;
        int x1 = Integer.MIN_VALUE;
        int z0 = Integer.MAX_VALUE;
        int z1 = Integer.MIN_VALUE;
        List<BlockPos> wall2 = new ArrayList<>();

        for (BlockPos p : this.block2) {
            x0 = Math.min(x0, p.getX());
            x1 = Math.max(x1, p.getX());
            z0 = Math.min(z0, p.getZ());
            z1 = Math.max(z1, p.getZ());
            if (wall(world3, p)) {
                wall2.add(p);
            }
        }

        Vec3 with = center(this.block2);
        Spots.Columns columns = Spots.of(world3);
        BlockPos your2 = this.player == null ? null : this.player.blockPosition();
        BlockPos better = null;
        double nearest = Double.MAX_VALUE;
        double towardBorya = Double.MAX_VALUE;

        for (int x = x0 - 3; x <= x1 + 3; x++) {
            for (int z = z0 - 3; z <= z1 + 3; z++) {
                if (columns.loaded(x, z)) {
                    BlockPos feet = Spots.ground(world3, x, z, z2.lower(), 3, 1, who.getBbHeight());
                    if (feet != null && !feet.equals(your2) && to(wall2, feet, true) >= 2 && to(this.block2, feet, false) <= 3) {
                        double dx = x + 0.5 - with.x;
                        double dz = z + 0.5 - with.z;
                        double far = dx * dx + dz * dz;
                        double borya = feet.distSqr(who.blockPosition());
                        if (far < nearest - 1.0E-6 || far < nearest + 1.0E-6 && borya < towardBorya) {
                            better = feet;
                            nearest = far;
                            towardBorya = borya;
                        }
                    }
                }
            }
        }

        return better;
    }

    private static int to(List<BlockPos> block2, BlockPos feet, boolean inGrowth) {
        int nearest = Integer.MAX_VALUE;

        for (BlockPos p : block2) {
            if (!inGrowth || p.getY() >= feet.getY() && p.getY() <= feet.getY() + 1) {
                nearest = Math.min(nearest, Math.max(Math.abs(p.getX() - feet.getX()), Math.abs(p.getZ() - feet.getZ())));
            }
        }

        return nearest;
    }

    private static boolean wall(ServerLevel world3, BlockPos p) {
        BlockState s = world3.getBlockState(p);
        if (!HomeGuess.furniture(s) && !(s.getBlock() instanceof DoorBlock) && s.getLightEmission() <= 0) {
            VoxelShape form = s.getCollisionShape(world3, p);
            return !form.isEmpty() && form.max(Axis.Y) > 0.5;
        } else {
            return false;
        }
    }

    private static List<BlockPos> block2(ServerLevel world3, Zones.Zone z2) {
        Placed mark = Placed.of(world3);
        List<BlockPos> block2 = new ArrayList<>();
        int x0 = Integer.MAX_VALUE;
        int x1 = Integer.MIN_VALUE;
        int z0 = Integer.MAX_VALUE;
        int z1 = Integer.MIN_VALUE;

        for (int i = 0; i < z2.x().length; i++) {
            x0 = Math.min(x0, (int)Math.floor(z2.x()[i]));
            x1 = Math.max(x1, (int)Math.ceil(z2.x()[i]));
            z0 = Math.min(z0, (int)Math.floor(z2.z()[i]));
            z1 = Math.max(z1, (int)Math.ceil(z2.z()[i]));
        }

        for (int y = z2.lower(); y < z2.top(); y++) {
            for (int x = x0; x < x1; x++) {
                for (int z = z0; z < z1; z++) {
                    if (HomeGuess.inside(z2, x + 0.5, z + 0.5)) {
                        BlockPos p = new BlockPos(x, y, z);
                        if (mark.exists(p)) {
                            block2.add(p);
                            if (block2.size() >= 4096) {
                                return block2;
                            }
                        }
                    }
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
        } else if (!this.mine(who)) {
            this.walking = false;
            if (this.steppedTo2(who, true)) {
                this.inspects3(who);
            } else {
                this.deferred3(who, String.format("ноги встали в %.0f бл от места", Math.sqrt(who.blockPosition().distSqr(this.place3))));
            }
        } else {
            if (++this.walked > 600) {
                this.deferred3(who, "за 30 с не дошёл");
            }
        }
    }

    private boolean steppedTo2(BoryaEntity who, boolean almost) {
        if (this.place3 == null) {
            return false;
        }

        BlockPos there = who.blockPosition();
        if (this.inRoom) {
            if (!this.room.contains(there)) {
                return false;
            }

            if (almost) {
                return true;
            }
        }

        double dx = who.getX() - (this.place3.getX() + 0.5);
        double dz = who.getZ() - (this.place3.getZ() + 0.5);
        return Math.abs(there.getY() - this.place3.getY()) <= 1 && Math.hypot(dx, dz) <= (almost ? 2.5 : 0.6);
    }

    private void deferred3(BoryaEntity who, String whySo) {
        if (this.mine(who)) {
            who.stop();
        }

        this.walking = false;
        this.step2 = Tell.Step.DEFERRED;
        who.eventHome().deferred3(who.level().getGameTime());
        McFriend.LOGGER.info("Боря: {} — {}; реплика подождёт минуту", this.inRoom ? "в дом не пройти" : "к постройке не подойти", whySo);
    }

    private void inspects3(BoryaEntity who) {
        this.step2 = Tell.Step.INSPECTS;
        this.ready = who.eventHome().atReady(who);
        if (this.ready != null) {
            List<Tell.Gaze> gaze = new ArrayList<>();
            if (this.ready.phrase().onPrepThing()) {
                for (HomeEvents.Thing thing2 : this.whichThing(who)) {
                    gaze.add(new Tell.Gaze(thing2.where(), thing2));
                }

                McFriend.LOGGER.info("Боря: осматриваю новые вещи — {} из {}", gaze.size(), this.ready.thing().size());
            }

            if (gaze.isEmpty()) {
                List<Vec3> point2 = this.inRoom ? this.room2(who) : this.building(who);

                for (Vec3 point : point2) {
                    gaze.add(new Tell.Gaze(point, null));
                }

                McFriend.LOGGER.info("Боря: оглядываю {} — взглядов {}", this.inRoom ? "комнату" : "постройку", point2.size());
            }

            Vec3 eye2 = who.getEyePosition();
            Tell.Circle circle = this.circle(who);
            gaze.sort(Comparator.comparingDouble(in -> circle.where(eye2, in.where())));
            this.gaze = gaze;
            this.eye2 = true;
            this.lookOnPrep(who, 0);
        }
    }

    private List<HomeEvents.Thing> whichThing(BoryaEntity who) {
        List<HomeEvents.Thing> saw22 = new ArrayList<>();

        for (HomeEvents.Thing thing2 : this.ready.thing()) {
            if (saw(who, thing2)) {
                saw22.add(thing2);
                if (saw22.size() >= 10) {
                    break;
                }
            }
        }

        return saw22;
    }

    private static boolean saw(BoryaEntity who, HomeEvents.Thing thing2) {
        for (long cell : thing2.cell2()) {
            if (Sights.sawInCell(who, BlockPos.of(cell))) {
                return true;
            }
        }

        return false;
    }

    private List<Vec3> room2(BoryaEntity who) {
        Vec3 eye2 = who.getEyePosition();
        double towardYouDat = Math.atan2(this.player.getZ() - eye2.z, this.player.getX() - eye2.x);
        List<Vec3> point2 = new ArrayList<>();

        for (int i = 1; i <= 4; i++) {
            double corner2 = towardYouDat + i * 2.0 * Math.PI / 5.0;
            Vec3 whereTo = new Vec3(Math.cos(corner2), LIFTS[(i - 1) % LIFTS.length], Math.sin(corner2)).normalize();
            BlockHitResult wall = who.level().clip(new ClipContext(eye2, eye2.add(whereTo.scale(12.0)), Block.VISUAL, Fluid.NONE, who));
            point2.add(wall.getType() == Type.MISS ? eye2.add(whereTo.scale(6.0)) : wall.getLocation());
        }

        return point2;
    }

    private List<Vec3> building(BoryaEntity who) {
        if (this.block2.isEmpty() && who.eventHome().zones() != null && who.level() instanceof ServerLevel world3) {
            this.block2 = block2(world3, who.eventHome().zones());
        }

        if (this.block2.isEmpty()) {
            return List.of();
        }

        Vec3 eye2 = who.getEyePosition();
        Tell.Circle circle = this.circle(who);
        List<BlockPos> alongCircle = new ArrayList<>(this.block2);
        alongCircle.sort(Comparator.comparingDouble(p -> circle.where(eye2, Vec3.atCenterOf(p))));
        List<Vec3> point2 = new ArrayList<>();
        int n = alongCircle.size();

        for (int i = 0; i < 4; i++) {
            int k = n == 1 ? 0 : (int)Math.round(i * (n - 1) / 3.0);
            Vec3 point = saw2(who, alongCircle, k);
            if (point != null && !point2.contains(point)) {
                point2.add(point);
            }
        }

        return point2;
    }

    private static Vec3 saw2(BoryaEntity who, List<BlockPos> alongCircle, int k) {
        for (int step2 = 0; step2 <= 16; step2++) {
            for (int i : new int[]{k + step2, k - step2}) {
                if (i >= 0 && i < alongCircle.size() && Sights.sawInCell(who, alongCircle.get(i))) {
                    return Vec3.atCenterOf((Vec3i)alongCircle.get(i));
                }
            }
        }

        return null;
    }

    private Tell.Circle circle(BoryaEntity who) {
        Vec3 eye2 = who.getEyePosition();
        Zones.Zone z2 = who.eventHome().zones();
        boolean inside = this.inRoom || this.block2.isEmpty() || z2 != null && HomeGuess.inside(z2, who.getX(), who.getZ());
        return new Tell.Circle(corner2(eye2, inside ? this.player.position() : center(this.block2)), inside);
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
        if (this.ready != null) {
            if (this.number >= this.gaze.size()) {
                this.inspects2 = true;
                this.afterInspects(who);
            } else if (this.hold2 >= 0) {
                if (++this.hold2 >= 20) {
                    Tell.Gaze in = this.gaze.get(this.number);
                    if (in.thing2() != null) {
                        this.ready.inspects(in.thing2());
                    }

                    this.lookOnPrep(who, this.number + 1);
                }
            } else {
                if (who.eyes().onPrepGoals() || ++this.rides >= 30) {
                    this.hold2 = 0;
                }
            }
        }
    }

    private void afterInspects(BoryaEntity who) {
        if (this.nearby(who, 0.0)) {
            this.alongReturn(who, false);
        } else if (this.fromHome(who)) {
            this.alongReturn(who, true);
        } else {
            McFriend.LOGGER
                .info(
                    "Боря: осмотрелся — иду к тебе, ты в {} бл{}",
                    String.format("%.1f", who.distanceTo(this.player)),
                    who.eventHome().youInHome(this.player) ? "" : ", не в доме"
                );
            this.step2 = Tell.Step.TOWARD_YOU_DAT;
            this.releaseEye(who);
            who.withoutShovel(false);
        }
    }

    private boolean nearby(BoryaEntity who, double stock) {
        return who.distanceTo(this.player) <= 2.5 + stock && Sights.saw22(who, this.player);
    }

    private boolean fromHome(BoryaEntity who) {
        boolean inHome = who.eventHome().youInHome(this.player) || this.room.contains(this.player.blockPosition());
        return inHome && who.distanceTo(this.player) <= 8.0 && Sights.saw22(who, this.player);
    }

    private void alongReturn(BoryaEntity who, boolean fromHome) {
        this.step2 = Tell.Step.TURNS;
        this.fromHome = fromHome;
        this.eye2 = true;
        this.rides = 0;
        this.hold2 = -1;
        who.eyes().look2(this.player);
    }

    private void turns(BoryaEntity who) {
        if (this.fromHome ? this.fromHome(who) : this.nearby(who, 1.0)) {
            who.eyes().look2(this.player);
            if (this.hold2 >= 0) {
                if (++this.hold2 >= 10) {
                    this.say2(who);
                }
            } else {
                if (who.eyes().onPrepGoals() || ++this.rides >= 30) {
                    this.hold2 = 0;
                }
            }
        } else {
            this.step2 = Tell.Step.TOWARD_YOU_DAT;
            this.releaseEye(who);
            who.withoutShovel(false);
        }
    }

    private void say2(BoryaEntity who) {
        McFriend.LOGGER.info("Боря: {} — {} бл, говорю", this.fromHome ? "говорю из дома" : "дошёл до тебя", String.format("%.1f", who.distanceTo(this.player)));
        this.said = who.eventHome().sayYouDat(who, this);
        this.willSay = this.said != null;
        this.step2 = Tell.Step.SAY;
        if (this.said != null) {
            who.eventHome().say(this.said);
        }
    }

    private void scaredOff(BoryaEntity who) {
        Task who2 = who.tasks().pushesOut();
        if ((who2 instanceof Fear || who2 instanceof Boom || who2 instanceof Foe) && this.step2 != Tell.Step.DEFERRED) {
            long now2 = who.level().getGameTime();
            if (this.step2 == Tell.Step.SAY) {
                if (this.said != null) {
                    this.said.unsaid(now2);
                    McFriend.LOGGER.info("Боря: спугнули на полуслове («{}») — через минуту скажу то же", who2.name());
                }
            } else {
                if (who.eventHome().wait2()) {
                    who.eventHome().deferred3(now2);
                    McFriend.LOGGER.info("Боря: спугнули («{}») — скажу через минуту", who2.name());
                }
            }
        }
    }

    private void towardYouDat(BoryaEntity who) {
        net.donila.friend.task.Gaze.eye3(who, this.player);
        this.eye2 = true;
        if (this.rest > 0) {
            this.rest--;
        } else if (this.nearby(who, 0.0)) {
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
        } else if (this.walking && this.mine(who)) {
            this.onTheWay(who);
        } else {
            this.aimAt(who);
        }
    }

    private void onTheWay(BoryaEntity who) {
        if (++this.walked > 600) {
            McFriend.LOGGER.info("Боря: до тебя не дойти, пережду");
            this.pause(who);
        } else if (who.tickCount >= this.nextCheck) {
            this.nextCheck = who.tickCount + 10;
            if (this.aimedFrom != null && this.player.position().distanceToSqr(this.aimedFrom) > 4.0) {
                this.aimAt(who);
            }
        }
    }

    private void aimAt(BoryaEntity who) {
        Player you = this.player;
        Spots.Columns columns = Spots.of(who.level());
        BlockPos spot = Spots.near(
            who.level(), columns, you.blockPosition(), 1, 2, 4, 3, who.blockPosition(), who.getBbHeight(), place3 -> Sights.sawFromThere(who, place3, you)
        );
        if (spot == null) {
            spot = Spots.near(who.level(), columns, you.blockPosition(), 1, 2, 4, 3, who.blockPosition(), who.getBbHeight());
        }

        if (spot != null && !spot.equals(who.blockPosition())) {
            who.hurry(true);
            who.swimming(true);
            if (!who.sendTo(spot)) {
                this.pause(who);
            } else {
                this.aim = spot;
                this.aimedFrom = you.position();
                this.trip = who.trip();
                this.walking = true;
                this.walked = 0;
                this.nextCheck = who.tickCount + 10;
            }
        } else {
            this.pause(who);
        }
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

    private static double corner2(Vec3 offFrom, Vec3 to) {
        return Math.toDegrees(Math.atan2(to.z - offFrom.z, to.x - offFrom.x));
    }

    private static Vec3 center(List<BlockPos> block2) {
        double x = 0.0;
        double y = 0.0;
        double z = 0.0;

        for (BlockPos p : block2) {
            x += p.getX() + 0.5;
            y += p.getY() + 0.5;
            z += p.getZ() + 0.5;
        }

        return new Vec3(x / block2.size(), y / block2.size(), z / block2.size());
    }

    private void look(BoryaEntity who) {
        if (who.tickCount >= this.nextLook || this.player == null) {
            this.nextLook = who.tickCount + 10;
            this.player = who.level()
                .getNearestPlayer(who.getX(), who.getY(), who.getZ(), 64.0, entity -> EntitySelector.NO_SPECTATORS.test(entity) && entity.isAlive());
        }
    }

    private record Gaze(Vec3 where, HomeEvents.Thing thing2) {
    }

    private record Circle(double support, boolean circle) {
        double where(Vec3 eye2, Vec3 point) {
            double by = Mth.wrapDegrees(Tell.corner2(eye2, point) - this.support);
            return this.circle && by < 0.0 ? by + 360.0 : by;
        }
    }

    private enum Step {
        GO_IN,
        INSPECTS,
        TOWARD_YOU_DAT,
        TURNS,
        SAY,
        DEFERRED;
    }
}
