/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.donila.friend.shim.Poi;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.talk.Sounds;
import net.donila.friend.task.BedCarry;
import net.donila.friend.task.BedShelter;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Hide;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Task;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.BedPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.property.Property;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraft.world.poi.PointOfInterestStorage;
import net.minecraft.world.poi.PointOfInterestType;

public final class Sleep
implements Task {
    static final int RANK = 3;
    static final int FAR = 48;
    static final double LIE_DOWN = 2.0;
    static final double LIE_DOWN_ALONG_HEIGHT = 1.5;
    static final long NIGHTS_WITH = 12542L;
    static final long NIGHTS_TO = 23460L;
    public static final int CHECK = 20;
    static final int GO = 1200;
    private int goTick = 1200;
    static final int SEARCH = 300;
    private final BedShelter canopy = new BedShelter();
    private boolean search2;
    private int search;
    private int look2;
    static final int SIGHT = 8;
    static final int BREAKS = 30;
    static final int SWING = 6;
    private int breaks = -1;
    private boolean foreign;
    private long foreignWholeSaw = -1L;
    private int grumbling = -1;
    static final int GRUMBLING = 40;
    private Object gaze;
    private long layDownIn = -1L;
    private boolean behindByYouLayDown;
    private boolean layDownWithYou;
    public static final int HOME_VERY_FAR = 300;
    private boolean layDownDay;
    private boolean layDownOnTheWayThere;
    private boolean inMine;
    private boolean youSetDown;
    static final double IN_MINE_TO = 7.0;
    private static final Object GO_SLEEP_WHOSE = new Object();
    private boolean layDownDry;
    private boolean aboutWet;
    public static final double WAIT_BY_BED = 16.0;
    public static final long WOKE_HIM = 1200L;
    static final long WOKE_HIM_WITHOUT_STRENGTH = 200L;
    static final double SLEPT_WELL = 9.0;
    private boolean wants;
    private boolean wished;
    private boolean wet;
    private boolean wetWithoutStrength;
    static final double STRENGTH_CARRY = 1.0;
    private boolean yields;
    private PlayerEntity yieldsWhomDat;
    private long yieldsTo = -1L;
    private boolean yieldsWillSay;
    private PlayerEntity yieldsWhomDat2;
    private BlockPos yields2;
    static final int YIELDS_WAIT = 160;
    private int drives = -1;
    static final int CHASE = 30;
    static final long YIELDS = 200L;
    private BedShelter.Place whereTo;
    private BlockPos bed;
    private BlockPos found;
    private boolean layDown;
    private boolean ended;
    private int trip = -1;
    private int went;
    private final Set<BlockPos> bad = new HashSet<BlockPos>();
    private long nightsBad = -1L;
    static final int NEARBY_TIE = 24;
    static final int SLEEP_LONG = 100;
    private boolean cannotLieDown;
    static final double MONSTER_ASIDE = 8.0;
    static final double MONSTER_HEIGHT = 5.0;
    static final double WISHED_NEARBY = 16.0;
    static final double LEAVE = 6.0;
    private PlayerEntity grumblingStands;

    static boolean notLiesDown(ServerWorld world3, BoryaEntity who) {
        long in = who.wokeHimIn();
        if (in < 0L) {
            return false;
        }
        double strength = who.meters().value("энергия");
        long pastTense = world3.getTime() - in;
        if (strength < 3.0 || who.wokeHimWithoutStrength()) {
            return pastTense < 200L;
        }
        if (strength < 9.0 || !who.wokeHimToMorning()) {
            return pastTense < 1200L;
        }
        if (world3.isDay()) {
            who.wokeHimForgets();
            return false;
        }
        return true;
    }

    @Override
    public String name() {
        return "спать";
    }

    @Override
    public int rank() {
        return this.layDown ? 50 : (this.occupiedBed() ? 15 : 3);
    }

    @Override
    public String doing() {
        if (this.layDown) {
            return "спит";
        }
        if (this.grumbling >= 0) {
            return "ворчит: в его кровати лежат";
        }
        if (this.drives >= 0) {
            return "прогоняет жителя из своей кровати";
        }
        return this.bed == null ? "" : (this.foreign ? "идёт в другую кровать " : "идёт к кровати ") + this.bed.toShortString();
    }

    boolean occupiedBed() {
        return this.search2 || this.breaks >= 0 || this.grumbling >= 0 || this.drives >= 0 || this.yieldsTo >= 0L;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        World world;
        if (who.isSleeping()) {
            return true;
        }
        if (who.age % 20 != 0 || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return false;
        }
        ServerWorld world3 = (ServerWorld)world;
        if (who.inPathHome() && !Tiredness.tired(who)) {
            return false;
        }
        if (who.hurtTime > 0) {
            return false;
        }
        BlockPos wait = who.waitNightsBy();
        if (!(wait == null || Tiredness.tired(who) && world3.getBlockState(wait).getBlock() instanceof BedBlock)) {
            who.waitNightsBy(null);
        }
        if (!Sleep.timeToAlongTime(world3, who)) {
            return false;
        }
        if (who.waitNightsBy() != null && !Sleep.timeToLieDown(world3, who) && (Sleep.waitNearby(who) || who.tasks().current() instanceof Hide)) {
            return false;
        }
        if (world3.getTime() < who.hurtTo()) {
            return false;
        }
        if (Sleep.notLiesDown(world3, who) && !Sleep.youLayDown(world3, who)) {
            return false;
        }
        Task now2 = who.tasks().current();
        if (!(now2 == null || now2 instanceof NothingToDo || now2 instanceof HomeIdle || Tiredness.tired(who))) {
            return false;
        }
        who.bed().check(who);
        who.bed().fromSack(who, world3);
        BlockPos whereTo = Sleep.whereToLieDown(world3, who);
        if (whereTo == null || this.bad(world3).contains(whereTo) || !Sleep.timeToSleep(who)) {
            return false;
        }
        this.found = whereTo;
        return true;
    }

    static boolean maySleep(ServerWorld world3) {
        return !world3.isDay();
    }

    public static boolean waitNearby(BoryaEntity who) {
        double dz;
        BlockPos bed = who.waitNightsBy();
        if (bed == null) {
            return false;
        }
        Vec3d toward = Vec3d.ofBottomCenter((Vec3i)bed);
        double dx = who.getX() - toward.x;
        return dx * dx + (dz = who.getZ() - toward.z) * dz <= 256.0;
    }

    static boolean youLayDown(ServerWorld world3, BoryaEntity who) {
        for (ServerPlayerEntity player : world3.getPlayers()) {
            if (!player.isSleeping() || !(player.squaredDistanceTo((Entity)who) <= 2304.0)) continue;
            return true;
        }
        return false;
    }

    static boolean timeToAlongTime(ServerWorld world3, BoryaEntity who) {
        if (who.ownMine().inTrip()) {
            return Tiredness.rested(who);
        }
        if (who.mine().locked() || who.behindMeFar()) {
            return Sleep.bedInMine(world3, who) != null || Sleep.maySleep(world3) && Sleep.youLayDown(world3, who);
        }
        boolean behindMe = who.switched("ходить за мной");
        if (Tiredness.rested(who) || Tiredness.tired(who) && !behindMe) {
            return true;
        }
        if (!Sleep.maySleep(world3)) {
            return false;
        }
        return Sleep.nights(world3) && !behindMe && !who.mine().self().trainingNights(who) || Sleep.youLayDown(world3, who);
    }

    static boolean inPathFar(BoryaEntity who) {
        HomeMemory.Home d3 = who.home().home();
        return who.inPathHome() && d3 != null && Math.hypot(who.getX() - d3.x(), who.getZ() - d3.z()) > 32.0;
    }

    static boolean timeToLieDown(ServerWorld world3, BoryaEntity who) {
        if (who.mine().locked() || who.behindMeFar()) {
            return Sleep.bedInMine(world3, who) != null || Sleep.maySleep(world3) && Sleep.youLayDown(world3, who);
        }
        if (Sleep.inPathFar(who) && Tiredness.tired(who)) {
            return true;
        }
        if (Tiredness.rested(who)) {
            return true;
        }
        if (!Sleep.maySleep(world3)) {
            return false;
        }
        boolean behindMe = who.switched("ходить за мной");
        return Sleep.nights(world3) && !behindMe && (!who.mine().self().trainingNights(who) || Tiredness.tired(who)) || Sleep.youLayDown(world3, who);
    }

    public static boolean existsWhereLieDown(BoryaEntity who) {
        ServerWorld world3;
        World world = who.getEntityWorld();
        return world instanceof ServerWorld && Sleep.whereToLieDown(world3 = (ServerWorld)world, who) != null;
    }

    public static boolean homeVeryFar(BoryaEntity who) {
        BlockPos own2 = who.bed().where();
        return own2 != null && own2.getSquaredDistance((Vec3i)who.getBlockPos()) > 90000.0;
    }

    static String caseSleep(BoryaEntity who, boolean withYou) {
        double strength = who.meters().value("энергия");
        return withYou ? "лёг с тобой" : (strength <= 1.0 ? "без сил" : (strength < 5.0 ? "уставший" : "бодрый"));
    }

    static BlockPos whereToLieDown(ServerWorld world3, BoryaEntity who) {
        boolean ownNo;
        BlockPos own2 = who.bed().where();
        long now2 = world3.getTime();
        if (who.mine().locked()) {
            BlockPos inMine = Sleep.bedInMine(world3, who);
            if (inMine != null) {
                return inMine;
            }
            if (!Sleep.youLayDown(world3, who)) {
                return null;
            }
            BlockPos TIE = Sleep.tieNearby(world3, who, now2, 24, false, true);
            return TIE != null ? TIE : Sleep.withVillagerNearby(world3, who, now2, 24);
        }
        if (own2 != null && who.bed().reachable(own2, world3) && !who.bed().yields22(own2, now2) && own2.getSquaredDistance((Vec3i)who.getBlockPos()) <= 2304.0 && (Sleep.free(world3, own2) || Sleep.occupiedVillager(world3, own2) || !BoryaBed.headboard(world3, own2) || Sleep.occupiedPlayer(world3, own2) && Sleep.whereToInPlace(world3, who, own2) != null)) {
            return own2;
        }
        boolean bl = ownNo = own2 == null || !who.bed().reachable(own2, world3) || own2.getSquaredDistance((Vec3i)who.getBlockPos()) > 2304.0;
        if (Tiredness.tired(who)) {
            BlockPos nearby = Sleep.tieNearby(world3, who, now2, 48, Tiredness.withoutStrength(who), true);
            if (nearby != null) {
                return nearby;
            }
            BlockPos withVillager = Sleep.withVillagerNearby(world3, who, now2, 48);
            if (withVillager != null) {
                return withVillager;
            }
            if (Sleep.inPathFar(who)) {
                return null;
            }
            if (own2 != null && who.bed().reachable(own2, world3) && !who.bed().yields22(own2, now2) && own2.getSquaredDistance((Vec3i)who.getBlockPos()) <= 90000.0 && (Sleep.free(world3, own2) || Sleep.occupiedVillager(world3, own2) || !BoryaBed.headboard(world3, own2))) {
                return own2;
            }
            return null;
        }
        if (ownNo || who.switched("ходить за мной") && Sleep.youLayDown(world3, who)) {
            BlockPos TIE = Sleep.tieNearby(world3, who, now2);
            if (TIE == null) {
                TIE = Sleep.tieNearby(world3, who, now2, 24, false, true);
            }
            return TIE != null ? TIE : Sleep.withVillagerNearby(world3, who, now2, 24);
        }
        return null;
    }

    public static BlockPos bedInMine(ServerWorld world3, BoryaEntity who) {
        if (!who.mine().locked() || !Tiredness.tired(who)) {
            return null;
        }
        BlockPos your2 = who.pickaxe().youSetDownBed(who);
        if (your2 != null && Sleep.free(world3, your2) && who.bed().reachable(your2, world3)) {
            return your2;
        }
        return Tiredness.withoutStrength(who) ? Sleep.tieNearby(world3, who, world3.getTime(), 24, false, false) : null;
    }

    static BlockPos tieNearby(ServerWorld world3, BoryaEntity who, long now2) {
        return Sleep.tieNearby(world3, who, now2, 24, false, true);
    }

    static BlockPos tieNearby(ServerWorld world3, BoryaEntity who, long now2, int far, boolean yourMay, boolean villagerMay) {
        Set player = yourMay ? Set.of() : BoryaBed.bedYour(world3, who);
        return Poi.nearest(world3, type -> type == PointOfInterestType.HOME, where -> Sleep.free(world3, where) && !player.contains(where) && who.bed().reachable((BlockPos)where, world3) && !who.bed().yields22((BlockPos)where, now2), who.getBlockPos(), far, villagerMay ? PointOfInterestStorage.OccupationStatus.ANY : PointOfInterestStorage.OccupationStatus.HAS_SPACE);
    }

    static BlockPos withVillagerNearby(ServerWorld world3, BoryaEntity who, long now2, int far) {
        Set<BlockPos> player = BoryaBed.bedYour(world3, who);
        return Poi.nearest(world3, type -> type == PointOfInterestType.HOME, where -> Sleep.occupiedVillager(world3, where) && !player.contains(where) && who.bed().reachable((BlockPos)where, world3) && !who.bed().yields22((BlockPos)where, now2), who.getBlockPos(), far, PointOfInterestStorage.OccupationStatus.ANY);
    }

    static boolean occupiedVillager(ServerWorld world3, BlockPos where) {
        return Sleep.occupied(world3, where) instanceof VillagerEntity;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static boolean sleepLong(BoryaEntity who) {
        if (!who.isSleeping()) return false;
        Task task = who.tasks().current();
        if (!(task instanceof Sleep)) return false;
        Sleep sleep = (Sleep)task;
        if (!sleep.layDown) return false;
        if (sleep.layDownIn < 0L) return false;
        if (who.getEntityWorld().getTime() - sleep.layDownIn < 100L) return false;
        return true;
    }

    public static boolean goSleep(BoryaEntity who) {
        Task now2 = who.tasks().current();
        return who.isSleeping() || now2 instanceof Sleep || now2 instanceof BedCarry || Sleep.timeToSleep(who);
    }

    public static boolean timeToSleep(BoryaEntity who) {
        ServerWorld world3;
        block3: {
            block2: {
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block2;
                world3 = (ServerWorld)world;
                if (!who.ordered() && !who.isSleeping() && Sleep.timeToAlongTime(world3, who)) break block3;
            }
            return false;
        }
        return Sleep.whereToLieDown(world3, who) != null;
    }

    static BlockPos whereToInPlace(ServerWorld world3, BoryaEntity who, BlockPos own2) {
        BlockPos pair = Sleep.paired(world3, own2);
        if (pair != null && Sleep.free(world3, pair)) {
            return pair;
        }
        long now2 = world3.getTime();
        BlockPos free = Poi.nearest(world3, type -> type == PointOfInterestType.HOME, where -> !where.equals(own2) && Sleep.free(world3, where) && who.bed().reachable((BlockPos)where, world3) && !who.bed().yields22((BlockPos)where, now2), own2, 48, PointOfInterestStorage.OccupationStatus.HAS_SPACE);
        if (free != null) {
            return free;
        }
        if (pair != null && Sleep.occupiedVillager(world3, pair)) {
            return pair;
        }
        return Poi.nearest(world3, type -> type == PointOfInterestType.HOME, where -> !where.equals(own2) && Sleep.occupiedVillager(world3, where) && who.bed().reachable((BlockPos)where, world3) && !who.bed().yields22((BlockPos)where, now2), own2, 48, PointOfInterestStorage.OccupationStatus.ANY);
    }

    static BlockPos paired(ServerWorld world3, BlockPos head) {
        BlockState s = world3.getBlockState(head);
        if (!(s.getBlock() instanceof BedBlock)) {
            return null;
        }
        Direction look3 = (Direction)s.get((Property)BedBlock.FACING);
        for (Direction side : new Direction[]{look3.rotateYClockwise(), look3.rotateYCounterclockwise()}) {
            BlockPos nearby = head.offset(side);
            BlockState tr = world3.getBlockState(nearby);
            if (!(tr.getBlock() instanceof BedBlock) || tr.get((Property)BedBlock.PART) != BedPart.HEAD || tr.get((Property)BedBlock.FACING) != look3) continue;
            return nearby;
        }
        return null;
    }

    static LivingEntity occupied(ServerWorld world3, BlockPos where) {
        for (ServerPlayerEntity player : world3.getPlayers()) {
            if (!player.isSleeping() || !where.equals(player.getSleepingPosition().orElse(null))) continue;
            return player;
        }
        return world3.getEntitiesByClass(LivingEntity.class, new Box(where).expand(1.0), e -> e.isSleeping() && where.equals(e.getSleepingPosition().orElse(null))).stream().findFirst().orElse(null);
    }

    @Override
    public void begin(BoryaEntity who) {
        BlockPos blockPos;
        this.ended = false;
        this.cannotLieDown = false;
        this.went = 0;
        this.trip = -1;
        this.search2 = false;
        this.breaks = -1;
        this.drives = -1;
        this.wants = false;
        this.wished = false;
        this.wet = false;
        this.wetWithoutStrength = false;
        this.yields = false;
        this.yieldsWhomDat = null;
        this.yieldsTo = -1L;
        this.yieldsWhomDat2 = null;
        this.yields2 = null;
        this.behindByYouLayDown = false;
        this.layDownWithYou = false;
        if (Tiredness.rested(who) && who.switched("ходить за мной") && Sleep.existsWhereLieDown(who) && !who.mine().locked() && !who.behindMeFar()) {
            who.flip("ходить за мной", false);
            McFriend.LOGGER.info("Боря: сил нет — иду спать, «ходи за мной» снял");
        }
        this.layDown = who.isSleeping();
        if (this.layDown) {
            this.bed = who.getSleepingPosition().orElse(null);
            this.layDownIn = who.getEntityWorld().getTime();
            this.layDownDay = who.getEntityWorld().isDay();
            this.layDownOnTheWayThere = Sleep.inPathFar(who);
            this.behindByYouLayDown = who.switched("ходить за мной") && !Tiredness.rested(who);
            this.layDownWithYou = this.behindByYouLayDown || Sleep.worldStorm(who) && Sleep.youLayDownNearby(who);
            boolean bl = this.inMine = who.mine().locked() && Tiredness.tired(who) && !Sleep.youLayDownNearby(who);
            if (this.inMine) {
                this.behindByYouLayDown = false;
                this.layDownWithYou = false;
            }
            this.youSetDown = false;
            who.bubble().sleep(true);
            McFriend.LOGGER.info("Боря: сплю дальше");
            return;
        }
        this.bed = this.found;
        this.layDownIn = -1L;
        World world = who.getEntityWorld();
        if (world instanceof ServerWorld) {
            ServerWorld worldSh = (ServerWorld)world;
            blockPos = Sleep.bedInMine(worldSh, who);
        } else {
            blockPos = null;
        }
        BlockPos inMine = blockPos;
        this.inMine = inMine != null && inMine.equals(this.bed) && !Sleep.youLayDownNearby(who);
        this.youSetDown = this.inMine && who.pickaxe().youSetDownBed(who) != null && this.bed.equals(who.pickaxe().youSetDownBed(who));
        this.foreign = this.bed != null && !this.bed.equals(who.bed().where());
        this.grumbling = -1;
        if (this.bed == null || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            this.ended = true;
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        if (BoryaBed.headboard(world3, this.bed) && !Sleep.free(world3, this.bed)) {
            BlockPos pair = Sleep.paired(world3, this.bed);
            if (pair != null && Sleep.free(world3, pair) && !Sleep.occupiedVillager(world3, this.bed)) {
                McFriend.LOGGER.info("Боря: на моей половине двойной лежат — лягу на другую {}", pair.toShortString());
                this.bed = pair;
                this.foreign = true;
                who.bed().replacement(world3, pair);
            } else if (!Sleep.occupiedPlayer(world3, this.bed) && !Sleep.occupiedVillager(world3, this.bed)) {
                this.ended = true;
                return;
            }
        } else if (this.foreign) {
            who.bed().replacement(world3, this.bed);
        }
        who.withoutShovel(true);
        who.swimming(true);
        if (!who.WalkTo(this.bed)) {
            this.notPassed(who, "ноги не взяли цель");
            return;
        }
        this.trip = who.trip();
        this.goTick = 1200 + (int)(Math.sqrt(this.bed.getSquaredDistance((Vec3i)who.getBlockPos())) / 3.0 * 20.0);
        if (Tiredness.withoutStrength(who)) {
            this.wished |= Remark.say2(who, Lines.WITHOUT_STRENGTH, null);
        } else if (Tiredness.tired(who) && world3.hasRain(who.getBlockPos().up())) {
            this.wished |= Remark.say2(who, Lines.SLEEP_UNDER_RAIN, null);
        } else if (Sleep.nights(world3) && Sleep.whomDat(world3, who) == null) {
            this.wished |= Remark.say2(who, Lines.GO_SLEEP, GO_SLEEP_WHOSE);
        }
        McFriend.LOGGER.info("Боря: иду спать — кровать {}", this.bed.toShortString());
    }

    @Override
    public void tick(BoryaEntity who) {
        World world;
        if (this.ended || this.bed == null || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        if (this.layDown) {
            if (!who.isSleeping()) {
                this.gettingUp(who, "разбудили");
                if (who.hurtTime > 0) {
                    Remark.say2(who, Lines.HIT_DREAM, null, Set.of(Sleep.caseSleep(who, this.layDownWithYou)));
                }
                return;
            }
            if (this.yields) {
                this.yields3(who, world3);
                return;
            }
            if (this.behindByYouLayDown && who.switched("ходить за мной") && Sleep.youLeave(world3, who)) {
                who.wakeUp();
                this.gettingUp(who, "ты встал и ушёл — иду за тобой");
                this.sayGettingUp(who, world3);
                return;
            }
            if (this.inMine) {
                if (who.meters().value("энергия") >= 7.0) {
                    who.wakeUp();
                    this.gettingUp(who, "в шахте выспался до 7");
                    who.pickaxe().wokeInMine(who, world3, this.bed);
                }
                return;
            }
            if (this.layDownDay && Sleep.nights(world3)) {
                this.layDownDay = false;
            }
            if (!this.aboutWet && this.layDownDry && who.age % 20 == 0 && BoryaBed.underRain(world3, this.bed)) {
                this.aboutWet = true;
            }
            if (world3.isDay()) {
                if (this.layDownDay && (Tiredness.rested(who) || this.layDownOnTheWayThere && who.meters().value("энергия") < 5.0)) {
                    return;
                }
                who.wakeUp();
                this.gettingUp(who, this.layDownDay ? "отдохнул до 5" : "утро");
                if (!this.layDownDay) {
                    boolean sleepless = !this.aboutWet && who.meters().value("энергия") < 5.0;
                    who.aboutTired().morning(who, sleepless ? Lines.NOT_SLEPT_WELL : (this.aboutWet ? Lines.ABOUT_WET_IN_SLEEP : Lines.MORNING));
                }
            }
            return;
        }
        if (this.yieldsTo >= 0L) {
            this.yieldsGo(who, world3);
            return;
        }
        if (!Sleep.timeToAlongTime(world3, who)) {
            if (this.go2(who)) {
                who.stop();
            }
            this.canopy.throwName2();
            this.ended = true;
            McFriend.LOGGER.info("Боря: не пора спать — не иду (утро, или ты встал)");
            return;
        }
        if (this.wants) {
            if (who.bubble().my(this)) {
                return;
            }
            this.wants = false;
        }
        if (this.drives >= 0) {
            this.chase(who, world3);
            return;
        }
        if (this.breaks >= 0) {
            this.breaks2(who, world3);
            return;
        }
        if (this.search2) {
            this.searchCanopy(who, world3);
            return;
        }
        if (this.grumbling >= 0) {
            this.grumbling2(who, world3);
            return;
        }
        if (this.grumblingStands2(who)) {
            return;
        }
        if (!this.foreign && who.age % 20 == 0) {
            who.bed().check(who);
            if (!this.bed.equals(who.bed().where())) {
                if (this.go2(who)) {
                    who.stop();
                }
                this.ended = true;
                if (who.bed().where() != null) {
                    Remark.say2(who, Lines.BED_SHIFT_N_IN_PATH, null);
                }
                McFriend.LOGGER.info("Боря: кровать {} больше не моя — иду к своей", this.bed.toShortString());
                return;
            }
        }
        if (BoryaBed.headboard(world3, this.bed) && this.foreign && BoryaBed.sawPlace(who, this.bed)) {
            this.foreignWholeSaw = world3.getTime();
        }
        if (!BoryaBed.headboard(world3, this.bed)) {
            if (this.foreign && BoryaBed.noticedWillVanish(who, this.bed, this.foreignWholeSaw)) {
                if (this.go2(who)) {
                    who.stop();
                }
                if (!this.inPlace(who, world3)) {
                    this.notSteppedTo(who, "кровать на ночь сломали, другой нет");
                }
                return;
            }
        } else if (!Sleep.free(world3, this.bed)) {
            if (this.foreign && !Sleep.occupiedVillager(world3, this.bed)) {
                if (this.go2(who)) {
                    who.stop();
                }
                if (!this.inPlace(who, world3)) {
                    this.notSteppedTo(who, "и эту кровать заняли, другой нет");
                }
                return;
            }
            if (!Sleep.occupiedPlayer(world3, this.bed) && !Sleep.occupiedVillager(world3, this.bed)) {
                if (this.go2(who)) {
                    who.stop();
                }
                this.notSteppedTo(who, "кровать занята или её нет");
                return;
            }
        }
        if (Sleep.nearby(who, this.bed)) {
            if (this.go2(who)) {
                who.stop();
            }
            if (!BoryaBed.headboard(world3, this.bed)) {
                if (this.foreign) {
                    if (!this.inPlace(who, world3)) {
                        this.notSteppedTo(who, "кровать на ночь сломали, другой нет");
                    }
                } else {
                    who.bed().noOnPrepPlace(who);
                    this.ended = true;
                }
                return;
            }
            if (!Sleep.timeToLieDown(world3, who)) {
                this.wait2(who);
                return;
            }
            if (!this.foreign && Sleep.occupiedPlayer(world3, this.bed)) {
                this.grumbling = 0;
                return;
            }
            if (Sleep.occupiedVillager(world3, this.bed)) {
                this.drives = 0;
                return;
            }
            if (!this.foreign && !this.wet && BoryaBed.underRain(world3, this.bed)) {
                if (who.meters().value("энергия") < 1.0) {
                    who.bed().wet(who, "сил нет переносить");
                    this.wet = true;
                    this.wetWithoutStrength = true;
                } else if (who.bed().mayAgainCarry(world3)) {
                    this.search2 = true;
                    this.search = 0;
                    this.look2 = 0;
                    this.canopy.search(who, this.bed, Set.of());
                    McFriend.LOGGER.info("Боря: на кровать {} льёт — ищу навес", this.bed.toShortString());
                    return;
                }
            }
            this.lieDown(who);
            return;
        }
        if (!this.go2(who)) {
            this.notPassed(who, String.format(Locale.ROOT, "ноги встали в %.1f бл от кровати", who.getPos().distanceTo(Vec3d.ofBottomCenter((Vec3i)this.bed))));
            return;
        }
        if (++this.went > this.goTick) {
            who.stop();
            this.notPassed(who, "за " + this.goTick / 20 + " с не дошёл");
        }
    }

    private void searchCanopy(BoryaEntity who, ServerWorld world3) {
        if (!Sleep.free(world3, this.bed)) {
            this.search2 = false;
            this.canopy.throwName2();
            this.notSteppedTo(who, "кровать занята или её нет");
            return;
        }
        if (!BoryaBed.underRain(world3, this.bed)) {
            this.search2 = false;
            this.canopy.throwName2();
            McFriend.LOGGER.info("Боря: дождь над кроватью кончился — ложусь");
            this.lieDown(who);
            return;
        }
        BlockState s = world3.getBlockState(this.bed);
        Vec3d middle = BoryaBed.middle(this.bed, (Direction)s.get((Property)BedBlock.FACING));
        this.look(who, middle);
        ++this.look2;
        this.canopy.tick(who);
        BedShelter.Place place3 = this.canopy.place3();
        if (place3 != null && (this.look2 < 8 || Gaze.asideTo((MobEntity)who, middle) > 15.0) && this.look2 < 30) {
            return;
        }
        if (place3 != null) {
            this.search2 = false;
            this.whereTo = place3;
            this.breaks = 0;
            Remark.say2(who, Lines.CARRY_BED, null);
            return;
        }
        if (this.canopy.no() || ++this.search > 300) {
            String whySo = this.canopy.no() ? this.canopy.result() : "искал 15 с";
            this.search2 = false;
            this.canopy.throwName2();
            who.bed().wet(who, whySo);
            this.wet = true;
            this.lieDown(who);
        }
    }

    private void breaks2(BoryaEntity who, ServerWorld world3) {
        if (!Sleep.free(world3, this.bed)) {
            this.cracksAway(who, world3);
            this.breaks = -1;
            this.notSteppedTo(who, "кровать занята или её нет");
            return;
        }
        BlockState s = world3.getBlockState(this.bed);
        Direction look3 = (Direction)s.get((Property)BedBlock.FACING);
        BlockPos feet = this.bed.offset(look3.getOpposite());
        this.look(who, BoryaBed.middle(this.bed, look3));
        if (this.breaks % 6 == 0) {
            who.swingHand(Hand.MAIN_HAND);
            BlockSoundGroup sound = s.getSoundGroup();
            world3.playSound(null, this.bed, sound.getHitSound(), SoundCategory.BLOCKS, (sound.getVolume() + 1.0f) / 8.0f, sound.getPitch() * 0.5f);
            Vec3d middle = BoryaBed.middle(this.bed, look3);
            world3.spawnParticles((ParticleEffect)new BlockStateParticleEffect(ParticleTypes.BLOCK, s), middle.x, middle.y + 0.1, middle.z, 6, 0.3, 0.05, 0.3, 0.02);
        }
        ++this.breaks;
        int stage = Math.min(9, this.breaks * 10 / 30);
        world3.setBlockBreakingInfo(who.getEntityId(), this.bed, stage);
        world3.setBlockBreakingInfo(-1 - who.getEntityId(), feet, stage);
        who.bed().cracks(stage);
        if (this.breaks < 30) {
            return;
        }
        this.cracksAway(who, world3);
        this.breaks = -1;
        who.bed().check(who);
        if (!this.bed.equals(who.bed().where())) {
            this.alreadyNotMy(who);
            return;
        }
        who.bed().pastTookOff(Gaze.asideTo((MobEntity)who, BoryaBed.middle(this.bed, look3)));
        who.bed().take(who, world3, this.whereTo.head(), this.whereTo.look3());
        this.notLook(who);
        this.bed = null;
        this.ended = true;
    }

    private void cracksAway(BoryaEntity who, ServerWorld world3) {
        world3.setBlockBreakingInfo(who.getEntityId(), this.bed, -1);
        BlockState s = world3.getBlockState(this.bed);
        if (s.getBlock() instanceof BedBlock) {
            world3.setBlockBreakingInfo(-1 - who.getEntityId(), this.bed.offset(((Direction)s.get((Property)BedBlock.FACING)).getOpposite()), -1);
        }
        who.bed().cracks(-1);
    }

    private void grumbling2(BoryaEntity who, ServerWorld world3) {
        LivingEntity who2 = Sleep.occupied(world3, this.bed);
        BlockState s = world3.getBlockState(this.bed);
        Vec3d look2 = s.getBlock() instanceof BedBlock ? BoryaBed.middle(this.bed, (Direction)s.get((Property)BedBlock.FACING)) : Vec3d.ofCenter((Vec3i)this.bed);
        if (who2 != null) {
            this.look(who, (Entity)who2);
        } else {
            this.look(who, look2);
        }
        if (this.grumbling == 0) {
            who.bed().grumbling3(who, world3, who2 == null ? "кто-то" : (who2 instanceof ServerPlayerEntity ? "ты" : who2.getName().getString()));
            if (!Remark.say2(who, Lines.BED_OCCUPIED, this)) {
                Sounds.voice((Entity)who, "ворчит");
            }
        }
        if (++this.grumbling < 40) {
            return;
        }
        this.grumbling = -1;
        who.bed().pastGrumbling(Gaze.asideTo((MobEntity)who, look2));
        this.notLook(who);
        if (Sleep.free(world3, this.bed)) {
            return;
        }
        if (!this.inPlace(who, world3)) {
            this.ended = true;
            McFriend.LOGGER.info("Боря: в моей кровати лежат, а другой свободной нет — не сплю");
        }
    }

    private boolean inPlace(BoryaEntity who, ServerWorld world3) {
        BlockPos whereTo;
        BlockPos own2 = who.bed().where();
        BlockPos blockPos = whereTo = own2 == null ? null : Sleep.whereToInPlace(world3, who, own2);
        if (whereTo == null || this.bad(world3).contains(whereTo)) {
            return false;
        }
        this.bed = whereTo;
        this.foreign = true;
        this.went = 0;
        who.bed().replacement(world3, whereTo);
        if (!who.WalkTo(whereTo)) {
            return false;
        }
        this.trip = who.trip();
        McFriend.LOGGER.info("Боря: иду спать в другую — {}", whereTo.toShortString());
        return true;
    }

    private MobEntity monsterByBed(BoryaEntity who) {
        return who.getEntityWorld().getEntitiesByClass(MobEntity.class, new Box(this.bed).expand(8.0, 5.0, 8.0), Enemies::angry).stream().min(Comparator.comparingDouble(arg_0 -> ((BoryaEntity)who).squaredDistanceTo(arg_0))).orElse(null);
    }

    private void lieDown(BoryaEntity who) {
        ServerWorld m;
        boolean THANKS;
        MobEntity monster = this.monsterByBed(who);
        if (monster != null) {
            if (!this.cannotLieDown) {
                this.cannotLieDown = true;
                McFriend.LOGGER.info("Боря: у кровати {} — не могу лечь", monster.getType().getName().getString());
                Remark.say2(who, Lines.FIGHT_NOT_LIE_DOWN, this);
            }
            if (who.age % 60 < 20) {
                this.look(who, new Vec3d(monster.getX(), monster.getEyeY(), monster.getZ()));
            } else {
                this.notLook(who);
            }
            return;
        }
        if (this.cannotLieDown) {
            this.cannotLieDown = false;
            this.notLook(who);
            McFriend.LOGGER.info("Боря: монстры ушли — ложусь");
        }
        if (!this.foreign) {
            who.bed().check(who);
            if (!this.bed.equals(who.bed().where())) {
                this.alreadyNotMy(who);
                return;
            }
        }
        if (!this.wished && this.wet && Remark.say2(who, this.wetWithoutStrength ? Lines.WET_WITHOUT_STRENGTH : Lines.WET, this)) {
            this.wished = true;
            this.wants = true;
            return;
        }
        if (!this.wished && who.getEntityWorld().isDay() && Tiredness.rested(who) && Remark.say2(who, Lines.SLEEP_DAY, this)) {
            this.wished = true;
            this.wants = true;
            return;
        }
        boolean own = who.bubble().my(this);
        if (who.bubble().say() && !own) {
            return;
        }
        boolean bl = THANKS = this.youSetDown && !own && !this.wished && !this.bed.equals(who.pickaxe().thankedBehind) && Remark.say2(who, Lines.DREAM_YOU_SET_DOWN, this);
        if (THANKS) {
            who.pickaxe().thankedBehind = this.bed.toImmutable();
        }
        this.wished |= THANKS;
        boolean wish = !THANKS && !own && !this.wished && this.wished2(who);
        this.wished |= wish;
        this.notLook(who);
        who.sleep(this.bed);
        who.wokeHimForgets();
        who.bubble().sleep(true, wish || own || THANKS);
        this.layDown = true;
        this.layDownWithYou = !this.inMine && who.switched("ходить за мной") && !Tiredness.rested(who) || Sleep.worldStorm(who) && Sleep.youLayDownNearby(who);
        this.layDownIn = who.getEntityWorld().getTime();
        this.behindByYouLayDown = !this.inMine && who.switched("ходить за мной") && !Tiredness.rested(who);
        this.layDownDay = who.getEntityWorld().isDay();
        this.layDownOnTheWayThere = Sleep.inPathFar(who);
        World world = who.getEntityWorld();
        this.layDownDry = !(world instanceof ServerWorld && BoryaBed.underRain(m = (ServerWorld)world, this.bed));
        this.aboutWet = false;
        who.waitNightsBy(null);
        McFriend.LOGGER.info("Боря: лёг спать — кровать {}", this.bed.toShortString());
    }

    private boolean wished2(BoryaEntity who) {
        Identifier kind;
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return false;
        }
        ServerWorld world3 = (ServerWorld)world;
        ServerPlayerEntity you = Sleep.whomDat(world3, who);
        long now2 = world3.getTime();
        BlockPos pair = Sleep.paired(world3, this.bed);
        boolean nearbyOnPrepDouble = false;
        for (ServerPlayerEntity player : world3.getPlayers()) {
            if (pair == null || !player.isSleeping() || !pair.equals(player.getSleepingPosition().orElse(null))) continue;
            you = player;
            nearbyOnPrepDouble = true;
            break;
        }
        kind = nearbyOnPrepDouble ? Lines.DOUBLE : (world3.isThundering() && !Sleep.nights(world3) ? Lines.STORM_DAY : Lines.CALM_NIGHTS);
        if (who.mine().self().wantedBrawl(who)) {
            kind = Lines.FIGHT_WANTED_BRAWL;
        }
        if (you == null || !Lines.know(kind) || !who.said().may(kind, now2)) {
            return false;
        }
        Lines.Phrase phrase = Lines.aboutIt(kind, (Entity)who, who.met(), who.getEntityWorld().random);
        if (phrase.empty()) {
            return false;
        }
        who.said().willSay(kind, now2);
        who.met().met(kind);
        who.bubble().sayWithFaceSkin(phrase, this);
        who.diary().write(now2, "сказал игроку", "«" + phrase.text() + "»", "", 1, this.name(), "ты уже лёг спать, и я лёг");
        McFriend.LOGGER.info("Боря: «{}» — ты уже лежишь", phrase.text());
        return true;
    }

    private static ServerPlayerEntity whomDat(ServerWorld world3, BoryaEntity who) {
        for (ServerPlayerEntity player : world3.getPlayers()) {
            if (!player.isSleeping() || !((double)player.distanceTo((Entity)who) <= 16.0)) continue;
            return player;
        }
        return null;
    }

    private void chase(BoryaEntity who, ServerWorld world3) {
        LivingEntity who2 = Sleep.occupied(world3, this.bed);
        if (!(who2 instanceof VillagerEntity)) {
            this.drives = -1;
            this.notLook(who);
            return;
        }
        VillagerEntity villager = (VillagerEntity)who2;
        this.look(who, (Entity)villager);
        if (this.drives == 0) {
            this.sayVillager(who, world3);
        }
        if (++this.drives < 30) {
            return;
        }
        villager.wakeUp();
        villager.getBrain().getOptionalMemory(MemoryModuleType.HOME).filter(home -> home.getPos().equals(this.bed) && home.getDimension() == world3.getRegistryKey()).ifPresent(home -> {
            villager.getBrain().forget(MemoryModuleType.HOME);
            world3.getPointOfInterestStorage().releaseTicket(this.bed);
        });
        this.drives = -1;
        this.notLook(who);
        McFriend.LOGGER.info("Боря: прогнал жителя из {} кровати {}", (this.foreign ? "чужой" : "своей"), this.bed.toShortString());
    }

    private void wait2(BoryaEntity who) {
        boolean already = this.bed.equals(who.waitNightsBy());
        who.waitNightsBy(this.bed);
        this.notLook(who);
        this.ended = true;
        McFriend.LOGGER.info("Боря: устал — жду ночи у кровати {}, брожу рядом", this.bed.toShortString());
        if (!already) {
            Remark.say2(who, Lines.WAIT_NIGHTS, null);
        }
    }

    public static boolean wokeHim(BoryaEntity who, PlayerEntity you) {
        Task task;
        if (!who.isSleeping() || !((task = who.tasks().current()) instanceof Sleep)) {
            return false;
        }
        Sleep sleep = (Sleep)task;
        double strength = who.meters().value("энергия");
        who.wokeHim(who.getEntityWorld().getTime(), strength >= 9.0, strength < 3.0);
        who.wakeUp();
        sleep.gettingUp(who, "разбудил ты — колесом");
        who.grumbling2(Lines.WOKE_HIM, Set.of(Lines.markEnergy(strength)), you);
        return true;
    }

    static boolean youLeave(ServerWorld world3, BoryaEntity who) {
        ServerPlayerEntity nearest2 = null;
        double nearest = Double.MAX_VALUE;
        for (ServerPlayerEntity player : world3.getPlayers()) {
            double far = player.squaredDistanceTo((Entity)who);
            if (player.isSpectator() || !(far < nearest)) continue;
            nearest = far;
            nearest2 = player;
        }
        return nearest2 != null && !nearest2.isSleeping() && nearest > 36.0;
    }

    private void sayGettingUp(BoryaEntity who, ServerWorld world3) {
        long now2 = world3.getTime();
        if (!Lines.know(Lines.GETTING_UP_BEHIND_BY_YOU) || !who.said().may(Lines.GETTING_UP_BEHIND_BY_YOU, now2)) {
            return;
        }
        Lines.Phrase phrase = Lines.aboutIt(Lines.GETTING_UP_BEHIND_BY_YOU, (Entity)who, who.met(), who.getEntityWorld().random);
        if (!phrase.empty()) {
            who.said().willSay(Lines.GETTING_UP_BEHIND_BY_YOU, now2);
            who.met().met(Lines.GETTING_UP_BEHIND_BY_YOU);
            who.bubble().sayWithFaceSkin(phrase, this);
        }
    }

    private void sayVillager(BoryaEntity who, ServerWorld world3) {
        Lines.Phrase phrase;
        Identifier kind;
        long now2 = world3.getTime();
        Identifier identifier = kind = this.foreign ? Lines.VILLAGER_IN_FOREIGN : Lines.VILLAGER_IN_BED;
        if (Lines.know(kind) && who.said().may(kind, now2) && !(phrase = Lines.aboutIt(kind, (Entity)who, who.met(), who.getEntityWorld().random)).empty()) {
            who.said().willSay(kind, now2);
            who.met().met(kind);
            who.bubble().sayWithFaceSkin(phrase, this);
            return;
        }
        Sounds.voice((Entity)who, "ворчит");
    }

    public static boolean yields3(BoryaEntity who, BlockPos bed, PlayerEntity you) {
        Task task = who.tasks().current();
        if (!who.isSleeping() || !bed.equals(who.getSleepingPosition().orElse(null)) || !(task instanceof Sleep)) {
            return false;
        }
        Sleep sleep = (Sleep)task;
        if (!sleep.layDown) {
            return false;
        }
        sleep.yields = true;
        sleep.yieldsWhomDat = you;
        return true;
    }

    private void yields3(BoryaEntity who, ServerWorld world3) {
        boolean willSay;
        this.yields = false;
        this.wants = false;
        BlockPos was = this.bed;
        who.wakeUp();
        who.bubble().sleep(false);
        this.layDown = false;
        this.layDownIn = -1L;
        String whose = was.equals(who.bed().where()) ? "своя" : (BoryaBed.bedPlayer(world3).contains(was) ? "твоя" : "ничья");
        PlayerEntity you = this.yieldsWhomDat;
        this.yieldsWhomDat = null;
        boolean bl = willSay = you != null ? who.grumbling2(Lines.YIELDS, Set.of(whose), you) : Remark.say2(who, Lines.YIELDS, this, Set.of(whose));
        if (!willSay) {
            Sounds.voice((Entity)who, "ворчит");
        }
        long now2 = world3.getTime();
        who.bed().yields2(was, now2 + 200L);
        this.yieldsTo = now2 + (long)(willSay ? 160 : 20);
        this.yieldsWillSay = willSay;
        this.yieldsWhomDat2 = you;
        this.yields2 = was;
        if (you != null) {
            this.look(who, (Entity)you);
        }
    }

    private void yieldsGo(BoryaEntity who, ServerWorld world3) {
        long now2 = world3.getTime();
        if (!(now2 >= this.yieldsTo || this.yieldsWillSay && who.grumblingOnPrep() == null)) {
            if (this.yieldsWhomDat2 != null && this.yieldsWhomDat2.isAlive()) {
                this.look(who, (Entity)this.yieldsWhomDat2);
            }
            return;
        }
        BlockPos was = this.yields2;
        this.yieldsTo = -1L;
        this.yieldsWhomDat2 = null;
        this.yields2 = null;
        this.notLook(who);
        BlockPos other = Poi.nearest(world3, type -> type == PointOfInterestType.HOME, where -> !where.equals(was) && Sleep.free(world3, where) && who.bed().reachable((BlockPos)where, world3) && !who.bed().yields22((BlockPos)where, now2) && !this.bad(world3).contains(where), was, 48, PointOfInterestStorage.OccupationStatus.HAS_SPACE);
        McFriend.LOGGER.info("Боря: ты хочешь в кровать {}, где я сплю, — уступаю, {}", was.toShortString(), other == null ? "другой нет, стою" : "иду в " + other.toShortString());
        if (other == null || !who.WalkTo(other)) {
            this.ended = true;
            return;
        }
        this.bed = other;
        this.foreign = !other.equals(who.bed().where());
        this.went = 0;
        this.trip = who.trip();
        if (this.foreign) {
            who.bed().replacement(world3, other);
        }
    }

    private void gettingUp(BoryaEntity who, String whySo) {
        who.bubble().sleep(false);
        this.layDown = false;
        this.ended = true;
        McFriend.LOGGER.info("Боря: проснулся — {}", whySo);
    }

    private void look(BoryaEntity who, Vec3d whereTo) {
        Gaze.eye3(who, whereTo);
        this.gaze = who.eyes().point();
    }

    private void look(BoryaEntity who, Entity who2) {
        Gaze.eye3(who, who2);
        this.gaze = who2;
    }

    private void notLook(BoryaEntity who) {
        Gaze.release2(who, this.gaze);
        this.gaze = null;
    }

    private void notPassed(BoryaEntity who, String whySo) {
        Remark.say2(who, Lines.BED_NOT_PASSED, null);
        this.notSteppedTo(who, whySo);
    }

    private void alreadyNotMy(BoryaEntity who) {
        this.ended = true;
        if (who.bed().where() != null) {
            Remark.say2(who, Lines.BED_ALREADY_NOT_MY, null);
        }
        McFriend.LOGGER.info("Боря: у самой кровати {} — уже не моя", this.bed.toShortString());
    }

    private void notSteppedTo(BoryaEntity who, String whySo) {
        this.notLook(who);
        this.ended = true;
        this.bad.add(this.bed);
        World world = who.getEntityWorld();
        if (world instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            if (this.bed.equals(who.bed().where())) {
                who.bed().unreachable(this.bed, world3);
            }
        }
        McFriend.LOGGER.info("Боря: до кровати {} не дошёл — {}", this.bed.toShortString(), whySo);
    }

    @Override
    public void end(BoryaEntity who) {
        ServerWorld world3;
        if (who.isSleeping()) {
            who.wakeUp();
        }
        who.bubble().sleep(false);
        who.bubble().breakOff(Sleep.GO_SLEEP_WHOSE);
        if (this.layDown && who.hurtTime > 0) {
            long now2 = who.getEntityWorld().getTime();
            Entity attacked = who.getAttacker();
            // CFR не связал два перехода: оба вели к общему сообщению.
            if (attacked instanceof PlayerEntity && who.hitInSleep(now2) >= 3) {
                PlayerEntity you = (PlayerEntity)attacked;
                who.hitInSleepForgets();
                who.hurtTo(now2 + 1200L);
                who.grumbling2(Lines.GAVE_CHANGE_DUE, Set.of(), you);
                who.giveChangeDue(you);
            }
            Remark.say2(who, Lines.HIT_DREAM, null, Set.of(Sleep.caseSleep(who, this.layDownWithYou)));
        }
        if (this.go2(who)) {
            who.stop();
        }
        this.canopy.throwName2();
        this.search2 = false;
        if (this.breaks >= 0 && this.bed != null && who.getEntityWorld() instanceof ServerWorld) {
            world3 = (ServerWorld)who.getEntityWorld();
            this.cracksAway(who, world3);
        }
        this.breaks = -1;
        this.grumbling = -1;
        this.drives = -1;
        this.wants = false;
        this.yields = false;
        this.yieldsWhomDat = null;
        this.yieldsTo = -1L;
        this.yieldsWhomDat2 = null;
        this.yields2 = null;
        this.layDownIn = -1L;
        this.foreign = false;
        this.notLook(who);
        who.withoutShovel(false);
        who.swimming(false);
        this.layDown = false;
        this.trip = -1;
        this.bed = null;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended;
    }

    private boolean go2(BoryaEntity who) {
        return this.trip >= 0 && who.trip() == this.trip;
    }

    private boolean grumblingStands2(BoryaEntity who) {
        PlayerEntity you = who.grumblingOnPrep();
        if (you != null && who.bubble().whose() == who.grumbling()) {
            if (this.grumblingStands == null) {
                this.grumblingStands = you;
                if (this.go2(who)) {
                    who.stop();
                }
            }
            Gaze.eye3(who, (Entity)you);
            return true;
        }
        if (this.grumblingStands == null) {
            return false;
        }
        Gaze.release2(who, this.grumblingStands);
        this.grumblingStands = null;
        if (!this.go2(who) && !Sleep.nearby(who, this.bed)) {
            if (!who.WalkTo(this.bed)) {
                this.notPassed(who, "договорил — а ноги не взяли цель");
                return true;
            }
            this.trip = who.trip();
        }
        return false;
    }

    private Set<BlockPos> bad(ServerWorld world3) {
        long nightsNow = world3.getTimeOfDay() / 24000L;
        if (nightsNow != this.nightsBad) {
            this.bad.clear();
            this.nightsBad = nightsNow;
        }
        return this.bad;
    }

    BlockPos anyNearby(ServerWorld world3, BoryaEntity who) {
        Set<BlockPos> player = BoryaBed.bedPlayer(world3);
        Set<BlockPos> NOT = this.bad(world3);
        return Poi.nearest(world3, type -> type == PointOfInterestType.HOME, where -> !player.contains(where) && !NOT.contains(where) && Sleep.free(world3, where), who.getBlockPos(), 48, PointOfInterestStorage.OccupationStatus.HAS_SPACE);
    }

    static boolean occupiedPlayer(ServerWorld world3, BlockPos where) {
        return Sleep.occupied(world3, where) instanceof ServerPlayerEntity;
    }

    static boolean free(ServerWorld world3, BlockPos where) {
        BlockState s = world3.getBlockState(where);
        return s.getBlock() instanceof BedBlock && s.get((Property)BedBlock.PART) == BedPart.HEAD && (Boolean)s.get((Property)BedBlock.OCCUPIED) == false;
    }

    static boolean nearby(BoryaEntity who, BlockPos bed) {
        if (Sleep.nearest(who, bed)) {
            return true;
        }
        BlockState s = who.getEntityWorld().getBlockState(bed);
        if (s.getBlock() instanceof BedBlock && s.contains((Property)BedBlock.FACING)) {
            return Sleep.nearest(who, bed.offset(((Direction)s.get((Property)BedBlock.FACING)).getOpposite()));
        }
        return false;
    }

    private static boolean nearest(BoryaEntity who, BlockPos cell) {
        double dz;
        Vec3d toward = Vec3d.ofBottomCenter((Vec3i)cell);
        double dx = who.getX() - toward.x;
        return Math.sqrt(dx * dx + (dz = who.getZ() - toward.z) * dz) <= 2.0 && Math.abs(who.getY() - toward.y) <= 1.5;
    }

    private static boolean worldStorm(BoryaEntity who) {
        ServerWorld world3;
        World world = who.getEntityWorld();
        return world instanceof ServerWorld && (world3 = (ServerWorld)world).isThundering() && !Sleep.nights(world3);
    }

    private static boolean youLayDownNearby(BoryaEntity who) {
        ServerWorld world3;
        World world = who.getEntityWorld();
        return world instanceof ServerWorld && Sleep.youLayDown(world3 = (ServerWorld)world, who);
    }

    static boolean nights(ServerWorld world3) {
        long t = world3.getTimeOfDay() % 24000L;
        return t >= 12542L && t < 23460L;
    }
}

