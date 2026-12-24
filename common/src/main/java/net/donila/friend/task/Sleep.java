package net.donila.friend.task;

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
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class Sleep implements Task {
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
    private Player yieldsWhomDat;
    private long yieldsTo = -1L;
    private boolean yieldsWillSay;
    private Player yieldsWhomDat2;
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
    private final Set<BlockPos> bad = new HashSet<>();
    private long nightsBad = -1L;
    static final int NEARBY_TIE = 24;
    static final int SLEEP_LONG = 100;
    private boolean cannotLieDown;
    static final double MONSTER_ASIDE = 8.0;
    static final double MONSTER_HEIGHT = 5.0;
    static final double WISHED_NEARBY = 16.0;
    static final double LEAVE = 6.0;
    private Player grumblingStands;

    static boolean notLiesDown(ServerLevel world3, BoryaEntity who) {
        long in = who.wokeHimIn();
        if (in < 0L) {
            return false;
        } else {
            double strength = who.meters().value("энергия");
            long pastTense = world3.getGameTime() - in;
            if (strength < 3.0 || who.wokeHimWithoutStrength()) {
                return pastTense < 200L;
            } else if (strength < 9.0 || !who.wokeHimToMorning()) {
                return pastTense < 1200L;
            } else if (world3.isDay()) {
                who.wokeHimForgets();
                return false;
            } else {
                return true;
            }
        }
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
        } else if (this.grumbling >= 0) {
            return "ворчит: в его кровати лежат";
        } else if (this.drives >= 0) {
            return "прогоняет жителя из своей кровати";
        } else {
            return this.bed == null ? "" : (this.foreign ? "идёт в другую кровать " : "идёт к кровати ") + this.bed.toShortString();
        }
    }

    boolean occupiedBed() {
        return this.search2 || this.breaks >= 0 || this.grumbling >= 0 || this.drives >= 0 || this.yieldsTo >= 0L;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.isSleeping()) {
            return true;
        }

        if (!(who.tickCount % 20 == 0 && who.level() instanceof ServerLevel world3)) {
            return false;
        }

        if (who.inPathHome() && !Tiredness.tired(who)) {
            return false;
        }

        if (who.hurtTime > 0) {
            return false;
        }

        BlockPos wait = who.waitNightsBy();
        if (wait != null && (!Tiredness.tired(who) || !(world3.getBlockState(wait).getBlock() instanceof BedBlock))) {
            who.waitNightsBy(null);
        }

        if (!timeToAlongTime(world3, who)) {
            return false;
        } else if (who.waitNightsBy() != null && !timeToLieDown(world3, who) && (waitNearby(who) || who.tasks().current() instanceof Hide)) {
            return false;
        } else if (world3.getGameTime() < who.hurtTo()) {
            return false;
        } else if (notLiesDown(world3, who) && !youLayDown(world3, who)) {
            return false;
        } else {
            Task now2 = who.tasks().current();
            if (now2 != null && !(now2 instanceof NothingToDo) && !(now2 instanceof HomeIdle) && !Tiredness.tired(who)) {
                return false;
            } else {
                who.bed().check(who);
                who.bed().fromSack(who, world3);
                BlockPos whereTo = whereToLieDown(world3, who);
                if (whereTo != null && !this.bad(world3).contains(whereTo) && timeToSleep(who)) {
                    this.found = whereTo;
                    return true;
                } else {
                    return false;
                }
            }
        }
    }

    static boolean maySleep(ServerLevel world3) {
        return !world3.isDay();
    }

    public static boolean waitNearby(BoryaEntity who) {
        BlockPos bed = who.waitNightsBy();
        if (bed == null) {
            return false;
        }

        Vec3 toward = Vec3.atBottomCenterOf(bed);
        double dx = who.getX() - toward.x;
        double dz = who.getZ() - toward.z;
        return dx * dx + dz * dz <= 256.0;
    }

    static boolean youLayDown(ServerLevel world3, BoryaEntity who) {
        for (ServerPlayer player : world3.players()) {
            if (player.isSleeping() && player.distanceToSqr(who) <= 2304.0) {
                return true;
            }
        }

        return false;
    }

    static boolean timeToAlongTime(ServerLevel world3, BoryaEntity who) {
        if (who.ownMine().inTrip()) {
            return Tiredness.rested(who);
        }

        if (!who.mine().locked() && !who.behindMeFar()) {
            boolean behindMe = who.switched("ходить за мной");
            if (!Tiredness.rested(who) && (!Tiredness.tired(who) || behindMe)) {
                return !maySleep(world3) ? false : nights(world3) && !behindMe && !who.mine().self().trainingNights(who) || youLayDown(world3, who);
            } else {
                return true;
            }
        } else {
            return bedInMine(world3, who) != null || maySleep(world3) && youLayDown(world3, who);
        }
    }

    static boolean inPathFar(BoryaEntity who) {
        HomeMemory.Home d3 = who.home().home();
        return who.inPathHome() && d3 != null && Math.hypot(who.getX() - d3.x(), who.getZ() - d3.z()) > 32.0;
    }

    static boolean timeToLieDown(ServerLevel world3, BoryaEntity who) {
        if (!who.mine().locked() && !who.behindMeFar()) {
            if (inPathFar(who) && Tiredness.tired(who)) {
                return true;
            }

            if (Tiredness.rested(who)) {
                return true;
            }

            if (!maySleep(world3)) {
                return false;
            }

            boolean behindMe = who.switched("ходить за мной");
            return nights(world3) && !behindMe && (!who.mine().self().trainingNights(who) || Tiredness.tired(who)) || youLayDown(world3, who);
        } else {
            return bedInMine(world3, who) != null || maySleep(world3) && youLayDown(world3, who);
        }
    }

    public static boolean existsWhereLieDown(BoryaEntity who) {
        return who.level() instanceof ServerLevel world3 && whereToLieDown(world3, who) != null;
    }

    public static boolean homeVeryFar(BoryaEntity who) {
        BlockPos own2 = who.bed().where();
        return own2 != null && own2.distSqr(who.blockPosition()) > 90000.0;
    }

    static String caseSleep(BoryaEntity who, boolean withYou) {
        double strength = who.meters().value("энергия");
        return withYou ? "лёг с тобой" : (strength <= 1.0 ? "без сил" : (strength < 5.0 ? "уставший" : "бодрый"));
    }

    static BlockPos whereToLieDown(ServerLevel world3, BoryaEntity who) {
        BlockPos own2 = who.bed().where();
        long now2 = world3.getGameTime();
        if (who.mine().locked()) {
            BlockPos inMine = bedInMine(world3, who);
            if (inMine != null) {
                return inMine;
            }

            if (!youLayDown(world3, who)) {
                return null;
            }

            BlockPos TIE = tieNearby(world3, who, now2, 24, false, true);
            return TIE != null ? TIE : withVillagerNearby(world3, who, now2, 24);
        } else if (own2 == null
            || !who.bed().reachable(own2, world3)
            || who.bed().yields22(own2, now2)
            || !(own2.distSqr(who.blockPosition()) <= 2304.0)
            || !free(world3, own2)
                && !occupiedVillager(world3, own2)
                && BoryaBed.headboard(world3, own2)
                && (!occupiedPlayer(world3, own2) || whereToInPlace(world3, who, own2) == null)) {
            boolean ownNo = own2 == null || !who.bed().reachable(own2, world3) || own2.distSqr(who.blockPosition()) > 2304.0;
            if (Tiredness.tired(who)) {
                BlockPos nearby = tieNearby(world3, who, now2, 48, Tiredness.withoutStrength(who), true);
                if (nearby != null) {
                    return nearby;
                } else {
                    BlockPos withVillager = withVillagerNearby(world3, who, now2, 48);
                    if (withVillager != null) {
                        return withVillager;
                    } else if (inPathFar(who)) {
                        return null;
                    } else {
                        return own2 == null
                                || !who.bed().reachable(own2, world3)
                                || who.bed().yields22(own2, now2)
                                || !(own2.distSqr(who.blockPosition()) <= 90000.0)
                                || !free(world3, own2) && !occupiedVillager(world3, own2) && BoryaBed.headboard(world3, own2)
                            ? null
                            : own2;
                    }
                }
            } else if (ownNo || who.switched("ходить за мной") && youLayDown(world3, who)) {
                BlockPos TIE = tieNearby(world3, who, now2);
                if (TIE == null) {
                    TIE = tieNearby(world3, who, now2, 24, false, true);
                }

                return TIE != null ? TIE : withVillagerNearby(world3, who, now2, 24);
            } else {
                return null;
            }
        } else {
            return own2;
        }
    }

    public static BlockPos bedInMine(ServerLevel world3, BoryaEntity who) {
        if (who.mine().locked() && Tiredness.tired(who)) {
            BlockPos your2 = who.pickaxe().youSetDownBed(who);
            if (your2 != null && free(world3, your2) && who.bed().reachable(your2, world3)) {
                return your2;
            } else {
                return Tiredness.withoutStrength(who) ? tieNearby(world3, who, world3.getGameTime(), 24, false, false) : null;
            }
        } else {
            return null;
        }
    }

    static BlockPos tieNearby(ServerLevel world3, BoryaEntity who, long now2) {
        return tieNearby(world3, who, now2, 24, false, false);
    }

    static BlockPos tieNearby(ServerLevel world3, BoryaEntity who, long now2, int far, boolean yourMay, boolean villagerMay) {
        Set<BlockPos> player = yourMay ? Set.of() : BoryaBed.bedYour(world3, who);
        return (BlockPos)world3.getPoiManager()
            .findClosest(
                type -> type.is(PoiTypes.HOME),
                where -> free(world3, where) && !player.contains(where) && who.bed().reachable(where, world3) && !who.bed().yields22(where, now2),
                who.blockPosition(),
                far,
                villagerMay ? Occupancy.ANY : Occupancy.HAS_SPACE
            )
            .orElse(null);
    }

    static BlockPos withVillagerNearby(ServerLevel world3, BoryaEntity who, long now2, int far) {
        Set<BlockPos> player = BoryaBed.bedYour(world3, who);
        return (BlockPos)world3.getPoiManager()
            .findClosest(
                type -> type.is(PoiTypes.HOME),
                where -> occupiedVillager(world3, where) && !player.contains(where) && who.bed().reachable(where, world3) && !who.bed().yields22(where, now2),
                who.blockPosition(),
                far,
                Occupancy.ANY
            )
            .orElse(null);
    }

    static boolean occupiedVillager(ServerLevel world3, BlockPos where) {
        return occupied(world3, where) instanceof Villager;
    }

    public static boolean sleepLong(BoryaEntity who) {
        return who.isSleeping() && who.tasks().current() instanceof Sleep sleep && sleep.layDown && sleep.layDownIn >= 0L && who.level().getGameTime() - sleep.layDownIn >= 100L;
    }

    public static boolean goSleep(BoryaEntity who) {
        Task now2 = who.tasks().current();
        return who.isSleeping() || now2 instanceof Sleep || now2 instanceof BedCarry || timeToSleep(who);
    }

    public static boolean timeToSleep(BoryaEntity who) {
        return who.level() instanceof ServerLevel world3 && !who.ordered() && !who.isSleeping() && timeToAlongTime(world3, who) ? whereToLieDown(world3, who) != null : false;
    }

    static BlockPos whereToInPlace(ServerLevel world3, BoryaEntity who, BlockPos own2) {
        BlockPos pair = paired(world3, own2);
        if (pair != null && free(world3, pair)) {
            return pair;
        } else {
            long now2 = world3.getGameTime();
            BlockPos free = (BlockPos)world3.getPoiManager()
                .findClosest(
                    type -> type.is(PoiTypes.HOME),
                    where -> !where.equals(own2) && free(world3, where) && who.bed().reachable(where, world3) && !who.bed().yields22(where, now2),
                    own2,
                    48,
                    Occupancy.HAS_SPACE
                )
                .orElse(null);
            if (free != null) {
                return free;
            } else {
                return pair != null && occupiedVillager(world3, pair)
                    ? pair
                    : (BlockPos)world3.getPoiManager()
                        .findClosest(
                            type -> type.is(PoiTypes.HOME),
                            where -> !where.equals(own2) && occupiedVillager(world3, where) && who.bed().reachable(where, world3) && !who.bed().yields22(where, now2),
                            own2,
                            48,
                            Occupancy.ANY
                        )
                        .orElse(null);
            }
        }
    }

    static BlockPos paired(ServerLevel world3, BlockPos head) {
        BlockState s = world3.getBlockState(head);
        if (!(s.getBlock() instanceof BedBlock)) {
            return null;
        }

        Direction look3 = (Direction)s.getValue(BedBlock.FACING);

        for (Direction side : new Direction[]{look3.getClockWise(), look3.getCounterClockWise()}) {
            BlockPos nearby = head.relative(side);
            BlockState tr = world3.getBlockState(nearby);
            if (tr.getBlock() instanceof BedBlock && tr.getValue(BedBlock.PART) == BedPart.HEAD && tr.getValue(BedBlock.FACING) == look3) {
                return nearby;
            }
        }

        return null;
    }

    static LivingEntity occupied(ServerLevel world3, BlockPos where) {
        for (ServerPlayer player : world3.players()) {
            if (player.isSleeping() && where.equals(player.getSleepingPos().orElse(null))) {
                return player;
            }
        }

        return (LivingEntity)world3.getEntitiesOfClass(
                LivingEntity.class, new AABB(where).inflate(1.0), e -> e.isSleeping() && where.equals(e.getSleepingPos().orElse(null))
            )
            .stream()
            .findFirst()
            .orElse(null);
    }

    @Override
    public void begin(BoryaEntity who) {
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
        if (Tiredness.rested(who) && who.switched("ходить за мной") && existsWhereLieDown(who) && !who.mine().locked() && !who.behindMeFar()) {
            who.flip("ходить за мной", false);
            McFriend.LOGGER.info("Боря: сил нет — иду спать, «ходи за мной» снял");
        }

        this.layDown = who.isSleeping();
        if (this.layDown) {
            this.bed = (BlockPos)who.getSleepingPos().orElse(null);
            this.layDownIn = who.level().getGameTime();
            this.layDownDay = who.level().isDay();
            this.layDownOnTheWayThere = inPathFar(who);
            this.behindByYouLayDown = who.switched("ходить за мной") && !Tiredness.rested(who);
            this.layDownWithYou = this.behindByYouLayDown || worldStorm(who) && youLayDownNearby(who);
            this.inMine = who.mine().locked() && Tiredness.tired(who) && !youLayDownNearby(who);
            if (this.inMine) {
                this.behindByYouLayDown = false;
                this.layDownWithYou = false;
            }

            this.youSetDown = false;
            who.bubble().sleep(true);
            McFriend.LOGGER.info("Боря: сплю дальше");
        } else {
            this.bed = this.found;
            this.layDownIn = -1L;
            BlockPos inMine = who.level() instanceof ServerLevel worldSh ? bedInMine(worldSh, who) : null;
            this.inMine = inMine != null && inMine.equals(this.bed) && !youLayDownNearby(who);
            this.youSetDown = this.inMine && who.pickaxe().youSetDownBed(who) != null && this.bed.equals(who.pickaxe().youSetDownBed(who));
            this.foreign = this.bed != null && !this.bed.equals(who.bed().where());
            this.grumbling = -1;
            if (this.bed != null && who.level() instanceof ServerLevel world3) {
                if (BoryaBed.headboard(world3, this.bed) && !free(world3, this.bed)) {
                    BlockPos pair = paired(world3, this.bed);
                    if (pair != null && free(world3, pair) && !occupiedVillager(world3, this.bed)) {
                        McFriend.LOGGER.info("Боря: на моей половине двойной лежат — лягу на другую {}", pair.toShortString());
                        this.bed = pair;
                        this.foreign = true;
                        who.bed().replacement(world3, pair);
                    } else if (!occupiedPlayer(world3, this.bed) && !occupiedVillager(world3, this.bed)) {
                        this.ended = true;
                        return;
                    }
                } else if (this.foreign) {
                    who.bed().replacement(world3, this.bed);
                }

                who.withoutShovel(true);
                who.swimming(true);
                if (!who.sendTo(this.bed)) {
                    this.notPassed(who, "ноги не взяли цель");
                } else {
                    this.trip = who.trip();
                    this.goTick = 1200 + (int)(Math.sqrt(this.bed.distSqr(who.blockPosition())) / 3.0 * 20.0);
                    if (Tiredness.withoutStrength(who)) {
                        this.wished = this.wished | Remark.say2(who, Lines.WITHOUT_STRENGTH, null);
                    } else if (Tiredness.tired(who) && world3.isRainingAt(who.blockPosition().above())) {
                        this.wished = this.wished | Remark.say2(who, Lines.SLEEP_UNDER_RAIN, null);
                    } else if (nights(world3) && whomDat(world3, who) == null) {
                        this.wished = this.wished | Remark.say2(who, Lines.GO_SLEEP, GO_SLEEP_WHOSE);
                    }

                    McFriend.LOGGER.info("Боря: иду спать — кровать {}", this.bed.toShortString());
                }
            } else {
                this.ended = true;
            }
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!this.ended && this.bed != null && who.level() instanceof ServerLevel world3) {
            if (!this.layDown) {
                if (this.yieldsTo >= 0L) {
                    this.yieldsGo(who, world3);
                } else if (!timeToAlongTime(world3, who)) {
                    if (this.go2(who)) {
                        who.stop();
                    }

                    this.canopy.throwName2();
                    this.ended = true;
                    McFriend.LOGGER.info("Боря: не пора спать — не иду (утро, или ты встал)");
                } else {
                    if (this.wants) {
                        if (who.bubble().my(this)) {
                            return;
                        }

                        this.wants = false;
                    }

                    if (this.drives >= 0) {
                        this.chase(who, world3);
                    } else if (this.breaks >= 0) {
                        this.breaks2(who, world3);
                    } else if (this.search2) {
                        this.searchCanopy(who, world3);
                    } else if (this.grumbling >= 0) {
                        this.grumbling2(who, world3);
                    } else if (!this.grumblingStands2(who)) {
                        if (!this.foreign && who.tickCount % 20 == 0) {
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
                            this.foreignWholeSaw = world3.getGameTime();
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
                        } else if (!free(world3, this.bed)) {
                            if (this.foreign && !occupiedVillager(world3, this.bed)) {
                                if (this.go2(who)) {
                                    who.stop();
                                }

                                if (!this.inPlace(who, world3)) {
                                    this.notSteppedTo(who, "и эту кровать заняли, другой нет");
                                }

                                return;
                            }

                            if (!occupiedPlayer(world3, this.bed) && !occupiedVillager(world3, this.bed)) {
                                if (this.go2(who)) {
                                    who.stop();
                                }

                                this.notSteppedTo(who, "кровать занята или её нет");
                                return;
                            }
                        }

                        if (nearby(who, this.bed)) {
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
                            } else if (!timeToLieDown(world3, who)) {
                                this.wait2(who);
                            } else if (!this.foreign && occupiedPlayer(world3, this.bed)) {
                                this.grumbling = 0;
                            } else if (occupiedVillager(world3, this.bed)) {
                                this.drives = 0;
                            } else {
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
                            }
                        } else if (!this.go2(who)) {
                            this.notPassed(
                                who,
                                String.format(Locale.ROOT, "ноги встали в %.1f бл от кровати", who.position().distanceTo(Vec3.atBottomCenterOf(this.bed)))
                            );
                        } else {
                            if (++this.went > this.goTick) {
                                who.stop();
                                this.notPassed(who, "за " + this.goTick / 20 + " с не дошёл");
                            }
                        }
                    }
                }
            } else if (!who.isSleeping()) {
                this.gettingUp(who, "разбудили");
                if (who.hurtTime > 0) {
                    Remark.say2(who, Lines.HIT_DREAM, null, Set.of(caseSleep(who, this.layDownWithYou)));
                }
            } else if (this.yields) {
                this.yields3(who, world3);
            } else if (this.behindByYouLayDown && who.switched("ходить за мной") && youLeave(world3, who)) {
                who.stopSleeping();
                this.gettingUp(who, "ты встал и ушёл — иду за тобой");
                this.sayGettingUp(who, world3);
            } else if (this.inMine) {
                if (who.meters().value("энергия") >= 7.0) {
                    who.stopSleeping();
                    this.gettingUp(who, "в шахте выспался до 7");
                    who.pickaxe().wokeInMine(who, world3, this.bed);
                }
            } else {
                if (this.layDownDay && nights(world3)) {
                    this.layDownDay = false;
                }

                if (!this.aboutWet && this.layDownDry && who.tickCount % 20 == 0 && BoryaBed.underRain(world3, this.bed)) {
                    this.aboutWet = true;
                }

                if (world3.isDay()) {
                    if (this.layDownDay && (Tiredness.rested(who) || this.layDownOnTheWayThere && who.meters().value("энергия") < 5.0)) {
                        return;
                    }

                    who.stopSleeping();
                    this.gettingUp(who, this.layDownDay ? "отдохнул до 5" : "утро");
                    if (!this.layDownDay) {
                        boolean sleepless = !this.aboutWet && who.meters().value("энергия") < 5.0;
                        who.aboutTired().morning(who, sleepless ? Lines.NOT_SLEPT_WELL : (this.aboutWet ? Lines.ABOUT_WET_IN_SLEEP : Lines.MORNING));
                    }
                }
            }
        }
    }

    private void searchCanopy(BoryaEntity who, ServerLevel world3) {
        if (!free(world3, this.bed)) {
            this.search2 = false;
            this.canopy.throwName2();
            this.notSteppedTo(who, "кровать занята или её нет");
        } else if (!BoryaBed.underRain(world3, this.bed)) {
            this.search2 = false;
            this.canopy.throwName2();
            McFriend.LOGGER.info("Боря: дождь над кроватью кончился — ложусь");
            this.lieDown(who);
        } else {
            BlockState s = world3.getBlockState(this.bed);
            Vec3 middle = BoryaBed.middle(this.bed, (Direction)s.getValue(BedBlock.FACING));
            this.look(who, middle);
            this.look2++;
            this.canopy.tick(who);
            BedShelter.Place place3 = this.canopy.place3();
            if (place3 == null || this.look2 >= 8 && !(Gaze.asideTo(who, middle) > 15.0) || this.look2 >= 30) {
                if (place3 != null) {
                    this.search2 = false;
                    this.whereTo = place3;
                    this.breaks = 0;
                    Remark.say2(who, Lines.CARRY_BED, null);
                } else {
                    if (this.canopy.no() || ++this.search > 300) {
                        String whySo = this.canopy.no() ? this.canopy.result() : "искал 15 с";
                        this.search2 = false;
                        this.canopy.throwName2();
                        who.bed().wet(who, whySo);
                        this.wet = true;
                        this.lieDown(who);
                    }
                }
            }
        }
    }

    private void breaks2(BoryaEntity who, ServerLevel world3) {
        if (!free(world3, this.bed)) {
            this.cracksAway(who, world3);
            this.breaks = -1;
            this.notSteppedTo(who, "кровать занята или её нет");
        } else {
            BlockState s = world3.getBlockState(this.bed);
            Direction look3 = (Direction)s.getValue(BedBlock.FACING);
            BlockPos feet = this.bed.relative(look3.getOpposite());
            this.look(who, BoryaBed.middle(this.bed, look3));
            if (this.breaks % 6 == 0) {
                who.swing(InteractionHand.MAIN_HAND);
                SoundType sound = s.getSoundType();
                world3.playSound(null, this.bed, sound.getHitSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 8.0F, sound.getPitch() * 0.5F);
                Vec3 middle = BoryaBed.middle(this.bed, look3);
                world3.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, s), middle.x, middle.y + 0.1, middle.z, 6, 0.3, 0.05, 0.3, 0.02);
            }

            this.breaks++;
            int stage = Math.min(9, this.breaks * 10 / 30);
            world3.destroyBlockProgress(who.getId(), this.bed, stage);
            world3.destroyBlockProgress(-1 - who.getId(), feet, stage);
            who.bed().cracks(stage);
            if (this.breaks >= 30) {
                this.cracksAway(who, world3);
                this.breaks = -1;
                who.bed().check(who);
                if (!this.bed.equals(who.bed().where())) {
                    this.alreadyNotMy(who);
                } else {
                    who.bed().pastTookOff(Gaze.asideTo(who, BoryaBed.middle(this.bed, look3)));
                    who.bed().take(who, world3, this.whereTo.head(), this.whereTo.look3());
                    this.notLook(who);
                    this.bed = null;
                    this.ended = true;
                }
            }
        }
    }

    private void cracksAway(BoryaEntity who, ServerLevel world3) {
        world3.destroyBlockProgress(who.getId(), this.bed, -1);
        BlockState s = world3.getBlockState(this.bed);
        if (s.getBlock() instanceof BedBlock) {
            world3.destroyBlockProgress(-1 - who.getId(), this.bed.relative(((Direction)s.getValue(BedBlock.FACING)).getOpposite()), -1);
        }

        who.bed().cracks(-1);
    }

    private void grumbling2(BoryaEntity who, ServerLevel world3) {
        LivingEntity who2 = occupied(world3, this.bed);
        BlockState s = world3.getBlockState(this.bed);
        Vec3 look2 = who2 != null
            ? who2.getEyePosition()
            : (s.getBlock() instanceof BedBlock ? BoryaBed.middle(this.bed, (Direction)s.getValue(BedBlock.FACING)) : Vec3.atCenterOf(this.bed));
        if (who2 != null) {
            this.look(who, who2);
        } else {
            this.look(who, look2);
        }

        if (this.grumbling == 0) {
            who.bed().grumbling3(who, world3, who2 == null ? "кто-то" : (who2 instanceof ServerPlayer ? "ты" : who2.getName().getString()));
            if (!Remark.say2(who, Lines.BED_OCCUPIED, this)) {
                Sounds.voice(who, "ворчит");
            }
        }

        if (++this.grumbling >= 40) {
            this.grumbling = -1;
            who.bed().pastGrumbling(Gaze.asideTo(who, look2));
            this.notLook(who);
            if (!free(world3, this.bed)) {
                if (!this.inPlace(who, world3)) {
                    this.ended = true;
                    McFriend.LOGGER.info("Боря: в моей кровати лежат, а другой свободной нет — не сплю");
                }
            }
        }
    }

    private boolean inPlace(BoryaEntity who, ServerLevel world3) {
        BlockPos own2 = who.bed().where();
        BlockPos whereTo = own2 == null ? null : whereToInPlace(world3, who, own2);
        if (whereTo != null && !this.bad(world3).contains(whereTo)) {
            this.bed = whereTo;
            this.foreign = true;
            this.went = 0;
            who.bed().replacement(world3, whereTo);
            if (!who.sendTo(whereTo)) {
                return false;
            }

            this.trip = who.trip();
            McFriend.LOGGER.info("Боря: иду спать в другую — {}", whereTo.toShortString());
            return true;
        } else {
            return false;
        }
    }

    private Mob monsterByBed(BoryaEntity who) {
        return who.level()
            .getEntitiesOfClass(Mob.class, new AABB(this.bed).inflate(8.0, 5.0, 8.0), Enemies::angry)
            .stream()
            .min(Comparator.comparingDouble(who::distanceToSqr))
            .orElse(null);
    }

    private void lieDown(BoryaEntity who) {
        Mob monster = this.monsterByBed(who);
        if (monster != null) {
            if (!this.cannotLieDown) {
                this.cannotLieDown = true;
                McFriend.LOGGER.info("Боря: у кровати {} — не могу лечь", monster.getType().getDescription().getString());
                Remark.say2(who, Lines.FIGHT_NOT_LIE_DOWN, this);
            }

            if (who.tickCount % 60 < 20) {
                this.look(who, monster.getEyePosition());
            } else {
                this.notLook(who);
            }
        } else {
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
            } else if (!this.wished && who.level().isDay() && Tiredness.rested(who) && Remark.say2(who, Lines.SLEEP_DAY, this)) {
                this.wished = true;
                this.wants = true;
            } else {
                boolean own = who.bubble().my(this);
                if (!who.bubble().say() || own) {
                    boolean THANKS = this.youSetDown
                        && !own
                        && !this.wished
                        && !this.bed.equals(who.pickaxe().thankedBehind)
                        && Remark.say2(who, Lines.DREAM_YOU_SET_DOWN, this);
                    if (THANKS) {
                        who.pickaxe().thankedBehind = this.bed.immutable();
                    }

                    this.wished |= THANKS;
                    boolean wish = !THANKS && !own && !this.wished && this.wished2(who);
                    this.wished |= wish;
                    this.notLook(who);
                    who.startSleeping(this.bed);
                    who.wokeHimForgets();
                    who.bubble().sleep(true, wish || own || THANKS);
                    this.layDown = true;
                    this.layDownWithYou = !this.inMine && who.switched("ходить за мной") && !Tiredness.rested(who) || worldStorm(who) && youLayDownNearby(who);
                    this.layDownIn = who.level().getGameTime();
                    this.behindByYouLayDown = !this.inMine && who.switched("ходить за мной") && !Tiredness.rested(who);
                    this.layDownDay = who.level().isDay();
                    this.layDownOnTheWayThere = inPathFar(who);
                    this.layDownDry = !(who.level() instanceof ServerLevel m && BoryaBed.underRain(m, this.bed));
                    this.aboutWet = false;
                    who.waitNightsBy(null);
                    McFriend.LOGGER.info("Боря: лёг спать — кровать {}", this.bed.toShortString());
                }
            }
        }
    }

    private boolean wished2(BoryaEntity who) {
        if (!(who.level() instanceof ServerLevel world3)) {
            return false;
        } else {
            ServerPlayer var10 = whomDat(world3, who);
            long now2 = world3.getGameTime();
            BlockPos pair = paired(world3, this.bed);
            boolean nearbyOnPrepDouble = false;

            for (ServerPlayer player : world3.players()) {
                if (pair != null && player.isSleeping() && pair.equals(player.getSleepingPos().orElse(null))) {
                    var10 = player;
                    nearbyOnPrepDouble = true;
                    break;
                }
            }

            ResourceLocation kind = nearbyOnPrepDouble ? Lines.DOUBLE : (world3.isThundering() && !nights(world3) ? Lines.STORM_DAY : Lines.CALM_NIGHTS);
            if (who.mine().self().wantedBrawl(who)) {
                kind = Lines.FIGHT_WANTED_BRAWL;
            }

            if (var10 != null && Lines.know(kind) && who.said().may(kind, now2)) {
                Lines.Phrase phrase = Lines.aboutIt(kind, who, who.met(), who.getRandom());
                if (phrase.empty()) {
                    return false;
                }

                who.said().willSay(kind, now2);
                who.met().met(kind);
                who.bubble().sayWithFaceSkin(phrase, this);
                who.diary().write(now2, "сказал игроку", "«" + phrase.text() + "»", "", 1, this.name(), "ты уже лёг спать, и я лёг");
                McFriend.LOGGER.info("Боря: «{}» — ты уже лежишь", phrase.text());
                return true;
            } else {
                return false;
            }
        }
    }

    private static ServerPlayer whomDat(ServerLevel world3, BoryaEntity who) {
        for (ServerPlayer player : world3.players()) {
            if (player.isSleeping() && player.distanceTo(who) <= 16.0) {
                return player;
            }
        }

        return null;
    }

    private void chase(BoryaEntity who, ServerLevel world3) {
        if (occupied(world3, this.bed) instanceof Villager villager) {
            this.look(who, villager);
            if (this.drives == 0) {
                this.sayVillager(who, world3);
            }

            if (++this.drives >= 30) {
                villager.stopSleeping();
                villager.getBrain()
                    .getMemory(MemoryModuleType.HOME)
                    .filter(home -> home.pos().equals(this.bed) && home.dimension() == world3.dimension())
                    .ifPresent(home -> {
                        villager.getBrain().eraseMemory(MemoryModuleType.HOME);
                        world3.getPoiManager().release(this.bed);
                    });
                this.drives = -1;
                this.notLook(who);
                McFriend.LOGGER.info("Боря: прогнал жителя из {} кровати {}", this.foreign ? "чужой" : "своей", this.bed.toShortString());
            }
        } else {
            this.drives = -1;
            this.notLook(who);
        }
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

    public static boolean wokeHim(BoryaEntity who, Player you) {
        if (who.isSleeping() && who.tasks().current() instanceof Sleep sleep) {
            double var5 = who.meters().value("энергия");
            who.wokeHim(who.level().getGameTime(), var5 >= 9.0, var5 < 3.0);
            who.stopSleeping();
            sleep.gettingUp(who, "разбудил ты — колесом");
            who.grumbling2(Lines.WOKE_HIM, Set.of(Lines.markEnergy(var5)), you);
            return true;
        } else {
            return false;
        }
    }

    static boolean youLeave(ServerLevel world3, BoryaEntity who) {
        ServerPlayer nearest2 = null;
        double nearest = Double.MAX_VALUE;

        for (ServerPlayer player : world3.players()) {
            double far = player.distanceToSqr(who);
            if (!player.isSpectator() && far < nearest) {
                nearest = far;
                nearest2 = player;
            }
        }

        return nearest2 != null && !nearest2.isSleeping() && nearest > 36.0;
    }

    private void sayGettingUp(BoryaEntity who, ServerLevel world3) {
        long now2 = world3.getGameTime();
        if (Lines.know(Lines.GETTING_UP_BEHIND_BY_YOU) && who.said().may(Lines.GETTING_UP_BEHIND_BY_YOU, now2)) {
            Lines.Phrase phrase = Lines.aboutIt(Lines.GETTING_UP_BEHIND_BY_YOU, who, who.met(), who.getRandom());
            if (!phrase.empty()) {
                who.said().willSay(Lines.GETTING_UP_BEHIND_BY_YOU, now2);
                who.met().met(Lines.GETTING_UP_BEHIND_BY_YOU);
                who.bubble().sayWithFaceSkin(phrase, this);
            }
        }
    }

    private void sayVillager(BoryaEntity who, ServerLevel world3) {
        long now2 = world3.getGameTime();
        ResourceLocation kind = this.foreign ? Lines.VILLAGER_IN_FOREIGN : Lines.VILLAGER_IN_BED;
        if (Lines.know(kind) && who.said().may(kind, now2)) {
            Lines.Phrase phrase = Lines.aboutIt(kind, who, who.met(), who.getRandom());
            if (!phrase.empty()) {
                who.said().willSay(kind, now2);
                who.met().met(kind);
                who.bubble().sayWithFaceSkin(phrase, this);
                return;
            }
        }

        Sounds.voice(who, "ворчит");
    }

    public static boolean yields3(BoryaEntity who, BlockPos bed, Player you) {
        if (who.isSleeping() && bed.equals(who.getSleepingPos().orElse(null)) && who.tasks().current() instanceof Sleep sleep && sleep.layDown) {
            sleep.yields = true;
            sleep.yieldsWhomDat = you;
            return true;
        } else {
            return false;
        }
    }

    private void yields3(BoryaEntity who, ServerLevel world3) {
        this.yields = false;
        this.wants = false;
        BlockPos was = this.bed;
        who.stopSleeping();
        who.bubble().sleep(false);
        this.layDown = false;
        this.layDownIn = -1L;
        String whose = was.equals(who.bed().where()) ? "своя" : (BoryaBed.bedPlayer(world3).contains(was) ? "твоя" : "ничья");
        Player you = this.yieldsWhomDat;
        this.yieldsWhomDat = null;
        boolean willSay = you != null ? who.grumbling2(Lines.YIELDS, Set.of(whose), you) : Remark.say2(who, Lines.YIELDS, this, Set.of(whose));
        if (!willSay) {
            Sounds.voice(who, "ворчит");
        }

        long now2 = world3.getGameTime();
        who.bed().yields2(was, now2 + 200L);
        this.yieldsTo = now2 + (willSay ? 160 : 20);
        this.yieldsWillSay = willSay;
        this.yieldsWhomDat2 = you;
        this.yields2 = was;
        if (you != null) {
            this.look(who, you);
        }
    }

    private void yieldsGo(BoryaEntity who, ServerLevel world3) {
        long now2 = world3.getGameTime();
        if (now2 >= this.yieldsTo || this.yieldsWillSay && who.grumblingOnPrep() == null) {
            BlockPos was = this.yields2;
            this.yieldsTo = -1L;
            this.yieldsWhomDat2 = null;
            this.yields2 = null;
            this.notLook(who);
            BlockPos other = (BlockPos)world3.getPoiManager()
                .findClosest(
                    type -> type.is(PoiTypes.HOME),
                    where -> !where.equals(was)
                        && free(world3, where)
                        && who.bed().reachable(where, world3)
                        && !who.bed().yields22(where, now2)
                        && !this.bad(world3).contains(where),
                    was,
                    48,
                    Occupancy.HAS_SPACE
                )
                .orElse(null);
            McFriend.LOGGER
                .info(
                    "Боря: ты хочешь в кровать {}, где я сплю, — уступаю, {}",
                    was.toShortString(),
                    other == null ? "другой нет, стою" : "иду в " + other.toShortString()
                );
            if (other != null && who.sendTo(other)) {
                this.bed = other;
                this.foreign = !other.equals(who.bed().where());
                this.went = 0;
                this.trip = who.trip();
                if (this.foreign) {
                    who.bed().replacement(world3, other);
                }
            } else {
                this.ended = true;
            }
        } else {
            if (this.yieldsWhomDat2 != null && this.yieldsWhomDat2.isAlive()) {
                this.look(who, this.yieldsWhomDat2);
            }
        }
    }

    private void gettingUp(BoryaEntity who, String whySo) {
        who.bubble().sleep(false);
        this.layDown = false;
        this.ended = true;
        McFriend.LOGGER.info("Боря: проснулся — {}", whySo);
    }

    private void look(BoryaEntity who, Vec3 whereTo) {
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
        if (who.level() instanceof ServerLevel world3 && this.bed.equals(who.bed().where())) {
            who.bed().unreachable(this.bed, world3);
        }

        McFriend.LOGGER.info("Боря: до кровати {} не дошёл — {}", this.bed.toShortString(), whySo);
    }

    @Override
    public void end(BoryaEntity who) {
        if (who.isSleeping()) {
            who.stopSleeping();
        }

        who.bubble().sleep(false);
        who.bubble().breakOff(GO_SLEEP_WHOSE);
        if (this.layDown && who.hurtTime > 0) {
            long now2 = who.level().getGameTime();
            if (who.getLastHurtByMob() instanceof Player you && who.hitInSleep(now2) >= 3) {
                who.hitInSleepForgets();
                who.hurtTo(now2 + 1200L);
                who.grumbling2(Lines.GAVE_CHANGE_DUE, Set.of(), you);
                who.giveChangeDue(you);
            } else {
                Remark.say2(who, Lines.HIT_DREAM, null, Set.of(caseSleep(who, this.layDownWithYou)));
            }
        }

        if (this.go2(who)) {
            who.stop();
        }

        this.canopy.throwName2();
        this.search2 = false;
        if (this.breaks >= 0 && this.bed != null && who.level() instanceof ServerLevel world3) {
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
        Player you = who.grumblingOnPrep();
        if (you != null && who.bubble().whose() == who.grumbling()) {
            if (this.grumblingStands == null) {
                this.grumblingStands = you;
                if (this.go2(who)) {
                    who.stop();
                }
            }

            Gaze.eye3(who, you);
            return true;
        } else {
            if (this.grumblingStands == null) {
                return false;
            }

            Gaze.release2(who, this.grumblingStands);
            this.grumblingStands = null;
            if (!this.go2(who) && !nearby(who, this.bed)) {
                if (!who.sendTo(this.bed)) {
                    this.notPassed(who, "договорил — а ноги не взяли цель");
                    return true;
                }

                this.trip = who.trip();
            }

            return false;
        }
    }

    private Set<BlockPos> bad(ServerLevel world3) {
        long nightsNow = world3.getDayTime() / 24000L;
        if (nightsNow != this.nightsBad) {
            this.bad.clear();
            this.nightsBad = nightsNow;
        }

        return this.bad;
    }

    BlockPos anyNearby(ServerLevel world3, BoryaEntity who) {
        Set<BlockPos> player = BoryaBed.bedPlayer(world3);
        Set<BlockPos> NOT = this.bad(world3);
        return (BlockPos)world3.getPoiManager()
            .findClosest(
                type -> type.is(PoiTypes.HOME),
                where -> !player.contains(where) && !NOT.contains(where) && free(world3, where),
                who.blockPosition(),
                48,
                Occupancy.HAS_SPACE
            )
            .orElse(null);
    }

    static boolean occupiedPlayer(ServerLevel world3, BlockPos where) {
        return occupied(world3, where) instanceof ServerPlayer;
    }

    static boolean free(ServerLevel world3, BlockPos where) {
        BlockState s = world3.getBlockState(where);
        return s.getBlock() instanceof BedBlock && s.getValue(BedBlock.PART) == BedPart.HEAD && !(Boolean)s.getValue(BedBlock.OCCUPIED);
    }

    static boolean nearby(BoryaEntity who, BlockPos bed) {
        if (nearest(who, bed)) {
            return true;
        }

        BlockState s = who.level().getBlockState(bed);
        return s.getBlock() instanceof BedBlock && s.hasProperty(BedBlock.FACING)
            ? nearest(who, bed.relative(((Direction)s.getValue(BedBlock.FACING)).getOpposite()))
            : false;
    }

    private static boolean nearest(BoryaEntity who, BlockPos cell) {
        Vec3 toward = Vec3.atBottomCenterOf(cell);
        double dx = who.getX() - toward.x;
        double dz = who.getZ() - toward.z;
        return Math.sqrt(dx * dx + dz * dz) <= 2.0 && Math.abs(who.getY() - toward.y) <= 1.5;
    }

    private static boolean worldStorm(BoryaEntity who) {
        return who.level() instanceof ServerLevel world3 && world3.isThundering() && !nights(world3);
    }

    private static boolean youLayDownNearby(BoryaEntity who) {
        return who.level() instanceof ServerLevel world3 && youLayDown(world3, who);
    }

    static boolean nights(ServerLevel world3) {
        long t = world3.getDayTime() % 24000L;
        return t >= 12542L && t < 23460L;
    }
}
