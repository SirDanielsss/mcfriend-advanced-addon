package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.debug.FromWhere;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.face.Aim;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Terrain;
import net.donila.friend.perception.Ears;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Evoker;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

public final class Foe implements Task {
    static final int RANK = 55;
    static final double DANGEROUS_NEAREST = 16.0;
    static final double BACKS_AWAY = 20.0;
    static final double BACKS_AWAY_TO = 22.0;
    static final double RUN = 10.0;
    static final double TOWARD_YOU_DAT = 32.0;
    static final double HOME = 100.0;
    static final double HOME_SELF = 30.0;
    public static double homeSelfConduct = 30.0;
    public static double homeSelf = 100.0;
    static final int YOU_RUN = 20;
    static final double YOU_RUN_STEP = 2.4;
    static final int ON_PREP_MOAN = 25;
    static final int HOME_LOOK = 50;
    static final double MOAN_CORNER = 70.0;
    static final int HOME_FAR = 12;
    static final double SHOUTED_NEAREST = 7.0;
    static final int THERE_WAIT = 40;
    static final int THERE_RECENTLY = 100;
    static final double FROM_DIG_NEAREST = 8.0;
    static final int LEFT_PLACE_GO = 100;
    static final int BY_KNOW_ANGRY = 10;
    static final double LEAVE_OFF_FROM_BURROW = 10.0;
    static final double NEARBY_WITH_BY_YOU = 8.0;
    static final int LOOK = 30;
    static final int SURPRISE = 12;
    static final int LOOKED_AROUND = 30;
    static final int WATCHED_UNTIL = 6;
    static final double RUN_AT_ONCE_NOW = 8.0;
    static final double CLOSE = 3.0;
    static final int BACKS_AWAY_TICK = 200;
    static final int QUIET = 200;
    static final double BEHIND_BACK_N = 2.0;
    static final int BEHIND_BACK_N_HEIGHT = 1;
    static final double STEPPED_TO = 1.6;
    static final double LAGGED = 3.0;
    static final int CALM = 40;
    static final int CALM_KILLED = 20;
    static final int BEHIND_BACK_N_SAY = 100;
    static final int AWAY = 14;
    static final double[] AWAY_FAN = new double[]{0.0, 0.5, -0.5, 1.0, -1.0, 1.5, -1.5, 2.0, -2.0};
    static final int AWAY_HEIGHT = 8;
    static final int AWAY_THINKS = 10;
    static final int AWAY_THINKS_TO = 80;
    static final double PILLAR_BREAKAWAY = 8.0;
    static final int HOME_NOT_TRUSTS = 1200;
    static final int HOME_TICK = 600;
    static final int DOOR_TICK = 200;
    static final double BY_DOOR = 1.6;
    static final double BY_DOOR_ALMOST = 2.2;
    static final int FLOOD = 10;
    static final int DOOR = 4;
    static final double YOU_BY_DOOR = 2.0;
    static final double ROOM_FAR = 16.0;
    static final int ROOM = 6;
    static final double NOT_PAST = 2.0;
    static final double OVERTOOK = 2.0;
    static final double CREEPER_NEAREST = 8.0;
    private static final Set<Foe.Step> LISTEN_ON_PREP_RUN = EnumSet.of(Foe.Step.TOWARD_YOU_DAT, Foe.Step.BEHIND_BACK_N, Foe.Step.HOME2, Foe.Step.BURROW, Foe.Step.AWAY);
    static final double OFF_FROM_CREEPER = 8.0;
    static final int OFF_FROM_CREEPER_TICK = 120;
    static final double SHIELD_OFF_FROM_CREEPER = 6.0;
    static final int SHELTERED_SEARCH = 10;
    static final double ALONG_STEPPED_TO = 4.0;
    static final double LEAVE = 24.0;
    static final int QUIET_EXIT = 100;
    static final int SEND_NOT_OFTEN = 20;
    static final int NOT_PASSED = 3;
    static final int TOWARD_YOU_DAT_CANNOT = 600;
    static final int BEAT_BY_YOU_DAT = 40;
    static final double BY_YOU_DAT = 4.0;
    private Foe.Step step2 = Foe.Step.NO;
    private static final Set<Foe.Step> HID = EnumSet.of(
        Foe.Step.BACKS_AWAY,
        Foe.Step.TOWARD_YOU_DAT,
        Foe.Step.BEHIND_BACK_N,
        Foe.Step.HOME2,
        Foe.Step.HOME,
        Foe.Step.DOOR,
        Foe.Step.IN_ROOM,
        Foe.Step.BURROW,
        Foe.Step.PILLAR,
        Foe.Step.ON_PREP_PILLAR,
        Foe.Step.BOX,
        Foe.Step.IN_BOX,
        Foe.Step.IN_BURROW,
        Foe.Step.AWAY,
        Foe.Step.OFF_FROM_CREEPER,
        Foe.Step.SHELTERED,
        Foe.Step.OFF_FROM_SUMMONER
    );
    private Mob mob;
    private int tick2;
    private int trip = -1;
    private BlockPos whereTo;
    private Burrow burrow;
    private boolean burrowUnderGround;
    private boolean lying2;
    private boolean willSay;
    private int arrived = -1;
    private String fromWhereStep;
    private BlockPos acrossPrep;
    private boolean withoutGoAround;
    private long lookedAroundIn = -1L;
    private long lookedAroundIn2;
    private Mob look;
    private Player behindWhom;
    private Set<BlockPos> home = Set.of();
    private boolean closesDoor;
    private ArrayDeque<BlockPos[]> room2;
    private Foe.Search roomSearching;
    private BlockPos door;
    private BlockPos byDoor;
    private boolean closes;
    private final Set<BlockPos> notLeftPlace = new HashSet<>();
    private long floodIn;
    private boolean hole2;
    private BlockPos waitBy;
    private long calmWith = -1L;
    private long awayIn;
    private int awayShift;
    private long homeNotTrustsTo = Long.MIN_VALUE;
    private BlockPos[] towardRoom;
    private Set<BlockPos> hitHome;
    private int towardRoomTick;
    private long hitHomeIn;
    private long towardYouDatCannotTo = Long.MIN_VALUE;
    private long sentOffIn = -4611686018427387904L;
    private int notSteppedTo;
    private boolean driven;
    private long burrowAgainIn = -4611686018427387904L;
    private boolean backsAwayBehindByYou;
    private int pushed;
    private long pushedIn = -4611686018427387904L;
    private long moanWas = Long.MIN_VALUE;
    private List<BlockPos> opening;
    private Vec3 homeWhereTo;
    private long homeTo;
    private Vec3 youWas;
    private long youWasIn;
    private long youRunWith = -1L;
    private boolean selfHome;
    private boolean roomChoice;
    private boolean towardBurrowWent;
    private boolean towardBurrowAlongSteppedTo;
    private boolean shoutedThere;
    private boolean shoutedHeThere;
    private long nearestWith = -1L;
    private long shoutedThereIn = -4611686018427387904L;
    private boolean atYouDat;
    private boolean sayBurrowed;
    private boolean burrowedWillSay;
    private long wentIn = -4611686018427387904L;
    private Pillar pillar2;
    private Bunker box;
    static final double BOX_NOT_NEAREST = 1.5;
    static final double BY_BOX = 16.0;
    private boolean sayNoticed;
    static final int SAY_NOT_LATER = 15;
    static final int LOOKED_AROUND_EVERY = 50;
    static final int LOOKED_AROUND_ON_PREP = 10;
    static final double GO_AROUND = 2.0;
    static final double GO_AROUND_FROM_THE_SIDE = 3.0;
    static final double RAN_TO = 6.0;
    static final double PRESSED_TO = 1.0;
    static final double PLACE_DROVE_OFF = 1.0;
    static final double PLACE_STEPPED_TO = 0.5;
    static final double ARROW_TO_YOU_DAT = 8.0;
    private static final BlockPos[] SEARCH = new BlockPos[0];
    private Foe.Search searching;
    static final double BY_PILLAR = 4.0;
    private float sidesInBurrow;
    private int sidesInBurrowTo;
    private int inBurrowWas = -1000;
    static final int BURROW_AGAIN = 100;
    static final int UNREACHED_IN_BURROW = 900;
    static final double ANGRY_ON_PREP_APPROACH = 8.0;
    static final double DRIVEN_NEAREST = 4.0;
    static final double SUMMONER_TOOK_OUT = 22.0;
    static final double SUMMONER_FAR = 26.0;
    static final double SUMMONER_NOT_FAR = 42.0;
    static final double SUMMONER_FORGETS = 48.0;
    private double offFromSummonerFar = 26.0;
    private int offFromSummonerHit;
    static final double FROM_THE_SIDE = 2.0;
    static final double STANDS_NEARBY = 3.0;
    static final double YOU_GO = 0.04;
    private Vec3 conductWas;
    private long conductWasIn;
    private Vec3 conductWent;
    static final double NOT_THERE_TO = 16.0;
    static final double CONDUCT_RUN = 6.0;
    private double toHomeAtFirst = -1.0;
    private boolean notThereToWillSay;
    private HomeMemory.Home homeConduct;
    private long conductWith;
    private boolean askedAgain;
    private boolean atOnceNowGo;
    static final int ALONG_ROAD_NOT_EARLY = 600;
    private static final double BY_HOME = 24.0;
    static final int BRAWL = 100;

    public boolean conduct2() {
        return this.step2 == Foe.Step.CONDUCT;
    }

    public static boolean lying(BoryaEntity who) {
        return who.tasks().current() instanceof Foe task2 && task2.lying2;
    }

    public static boolean sidHome(BoryaEntity who) {
        return who.tasks().current() instanceof Foe task2 && task2.step2 == Foe.Step.HOME;
    }

    public static Player hidBehind(BoryaEntity who) {
        return who.tasks().current() instanceof Foe task2 && task2.step2 == Foe.Step.BEHIND_BACK_N ? task2.behindWhom : null;
    }

    public static boolean runTowardYou(BoryaEntity who) {
        return who.tasks().current() instanceof Foe task2 && task2.step2 == Foe.Step.TOWARD_YOU_DAT;
    }

    static boolean behindBackN(BoryaEntity who) {
        return who.tasks().current() instanceof Foe task2 && task2.step2 == Foe.Step.BEHIND_BACK_N;
    }

    @Override
    public String name() {
        return "враг атакует";
    }

    @Override
    public int rank() {
        return 55;
    }

    @Override
    public String doing() {
        return this.step2.label;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (!(who.level() instanceof ServerLevel) || !who.isAlive() || who.perished() || who.isSleeping()) {
            return false;
        } else if (!who.burrowOpens().isEmpty() && !who.faintSaved()) {
            return true;
        } else if (who.conduct() != BoryaEntity.SeeOff.NO) {
            return true;
        } else if (this.pillar2 != null && this.pillar2.onPrepPillar2(who)) {
            return true;
        } else if (this.box != null && this.box.onPrepPlace(who)) {
            return true;
        } else {
            Enemies enemy = who.enemy();
            if (who.inPathHome()) {
                return enemy.hisses(who, 8.0) != null || summoner(who) != null || who.wounded() && enemy.nearest2(who, 16.0) != null;
            } else if (enemy.hisses(who, 8.0) == null && summoner(who) == null && runOffFrom(who) == null && (!who.wounded() || enemy.nearest2(who, 16.0) == null)) {
                return Follow.onPrepMove(who)
                    ? false
                    : enemy.newName(who) != null
                        || enemy.heard(who) != null && !Underground.listenSelf(who) && !HimselfIntoMine.listenSelf(who)
                        || backsAway2(who) != null;
            } else {
                return true;
            }
        }
    }

    private static Mob runOffFrom(BoryaEntity who) {
        Enemies enemy = who.enemy();
        Mob arrow2 = enemy.arrow2(who);
        if (arrow2 != null && !AngryInMine.behindWall(who, arrow2)) {
            return arrow2;
        }

        Mob integrationThreat = IntegrationWorld.retreatFrom(who);
        if (integrationThreat != null) return integrationThreat;
        Mob aim = enemy.aim(who);
        return aim != null
                && (aim.distanceTo(who) <= 10.0 || who.hurtTime > 0 || nearbyWithYou(who))
                && !Fight.willTake(who, aim)
                && !AngryInMine.behindWall(who, aim)
            ? aim
            : null;
    }

    public static boolean nearbyDangerous(BoryaEntity who) {
        Enemies enemy = who.enemy();
        return who.tasks().current() instanceof Foe || enemy.aim(who) != null || enemy.nearest2(who, 16.0) != null;
    }

    public static Set<String> toneRefusal(BoryaEntity who) {
        Enemies enemy = who.enemy();
        Mob m = enemy.aim(who);
        return Set.of(Confidence.toneToBrawl(who, m != null ? m : enemy.nearest2(who, 16.0)));
    }

    @Override
    public void begin(BoryaEntity who) {
        this.reset();
        if (who.level().getGameTime() - this.wentIn > 200L) {
            this.burrowedWillSay = false;
        }

        if (this.box != null) {
            if (this.box.onPrepPlace(who)) {
                this.mob = who.enemy().aim(who);
                this.sayBurrowed = true;
                this.onPrepStep(Foe.Step.BOX);
                return;
            }

            McFriend.LOGGER.info("Боря: сбили с места — коробку бросаю");
            this.box = null;
        }

        if (!who.burrowOpens().isEmpty()) {
            McFriend.LOGGER.info("Боря: перезашли — сижу в норе дальше");
            this.lieDown(who);
            this.onPrepStep(who.burrowStands() ? Foe.Step.IN_BOX : Foe.Step.IN_BURROW);
        } else {
            if (this.pillar2 != null) {
                if (this.pillar2.onPrepPillar2(who)) {
                    this.mob = who.enemy().aim(who);
                    this.onPrepStep(this.pillar2.ready() ? Foe.Step.ON_PREP_PILLAR : Foe.Step.PILLAR);
                    return;
                }

                McFriend.LOGGER.info("Боря: сбили со столба — бросаю его");
                this.pillar2 = null;
            }

            if (this.hitHome == null || !this.afterHitHome(who)) {
                if (who.conduct() == BoryaEntity.SeeOff.ASKED) {
                    this.onPrepStep(Foe.Step.ASKED);
                    if (this.askedAgain) {
                        this.askedAgain = false;
                        McFriend.LOGGER.info("Боря: опасность кончилась — прошу снова");
                        Remark.say2(who, who.home().home() != null ? Lines.FIGHT_CONDUCT_AGAIN : Lines.FIGHT_WITH_BY_YOU_AGAIN, this);
                    }
                } else if (who.conduct() == BoryaEntity.SeeOff.CONDUCT) {
                    this.conduct2(who);
                } else {
                    Enemies enemy = who.enemy();
                    Mob creeper = enemy.hisses(who, 8.0);
                    if (creeper != null) {
                        this.offFromCreeper(who, creeper);
                    } else {
                        Mob summoner = summoner(who);
                        if (summoner != null) {
                            enemy.noticed(summoner);
                            this.offFromSummoner(who, summoner);
                        } else {
                            Mob aim = runOffFrom(who);
                            if (aim != null) {
                                if (!enemy.noticed2(aim) && !atOnceNow(who, aim)) {
                                    if (enemy.saw2(aim)) {
                                        this.noticed(who, aim);
                                    } else {
                                        this.lookedAround2(who, aim);
                                    }
                                } else {
                                    enemy.noticed(aim);
                                    this.run(who, aim, null);
                                }
                            } else {
                                Mob nearby = who.wounded() ? enemy.nearest2(who, 16.0) : null;
                                if (nearby != null) {
                                    enemy.noticed(nearby);
                                    this.run(who, nearby, Lines.FIGHT_WOUNDED);
                                } else {
                                    Mob newName = enemy.newName(who);
                                    if (newName != null) {
                                        this.noticed(who, newName);
                                    } else {
                                        Mob heard = enemy.heard(who);
                                        if (heard != null) {
                                            this.lookedAround2(who, heard);
                                        } else {
                                            Mob offFrom = backsAway2(who);
                                            if (offFrom != null) {
                                                this.backsAway2(who, offFrom);
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.step2 != Foe.Step.NO && who.level() instanceof ServerLevel world3) {
            this.wentIn = world3.getGameTime();
            if (!this.thunder(who, world3)) {
                this.tick2++;
                if (HID.contains(this.step2)) {
                    who.eyes().fight(16);
                }

                if (!this.shieldOffFromCreeper(who)) {
                    if (LISTEN_ON_PREP_RUN.contains(this.step2)) {
                        Mob creeper = who.enemy().hisses(who, 8.0);
                        if (creeper != null) {
                            who.sneaks(false);
                            this.offFromCreeper(who, creeper);
                            return;
                        }
                    }

                    who.runOffFromAngry(this.run2(who));
                    this.lookedAroundOnPrepRun(who);
                    who.closesBehindSelf(this.step2 == Foe.Step.HOME2 || this.step2 == Foe.Step.IN_ROOM);
                    switch (this.step2) {
                        case LOOK:
                            this.look(who);
                            break;
                        case LOOKED_AROUND:
                            this.lookedAround(who);
                            break;
                        case BACKS_AWAY:
                            this.backsAway(who);
                            break;
                        case TOWARD_YOU_DAT:
                        case BEHIND_BACK_N:
                            this.byYouDat(who);
                            break;
                        case HOME2:
                            this.runHome(who);
                            break;
                        case HOME:
                            this.home2(who);
                            break;
                        case DOOR:
                            this.towardDoor(who);
                            break;
                        case IN_ROOM:
                            this.inRoom(who);
                            break;
                        case BURROW:
                            this.hid(who, world3);
                            break;
                        case PILLAR:
                            this.buildingPillar(who, world3);
                            break;
                        case ON_PREP_PILLAR:
                            this.onPrepPillar2(who, world3);
                            break;
                        case CLIMBED_DOWN:
                            this.climbedDown(who, world3);
                            break;
                        case BOX:
                            this.buildingBox(who, world3);
                            break;
                        case IN_BOX:
                        case IN_BURROW:
                            this.inBurrow(who, world3);
                            break;
                        case EXIT:
                            this.exit(who, world3);
                            break;
                        case AWAY:
                            this.byRun(who);
                            break;
                        case OFF_FROM_CREEPER:
                            this.offFromCreeper(who);
                            break;
                        case SHELTERED:
                            this.inSheltered(who);
                            break;
                        case DIGGING_OUT:
                            this.diggingOut(who, world3);
                            break;
                        case LEFT_PLACE_TOWARD_YOU_DAT:
                            this.leftPlaceTowardYou(who);
                            break;
                        case ASKED:
                            this.asked3(who, world3);
                            break;
                        case CONDUCT:
                            this.conduct(who, world3);
                            break;
                        case OFF_FROM_SUMMONER:
                            this.leavingOffFromSummoner(who);
                    }
                }
            }
        }
    }

    @Override
    public void end(BoryaEntity who) {
        Task who2 = who.tasks().pushesOut();
        who.lowerItShield();
        who.closesBehindSelf(false);
        who.runOffFromAngry(false);
        who.notCloses(this.door);
        who.swimming(false);
        who.building3(false);
        who.buildingIfNo(false);
        this.acrossPrep = null;
        if (who.hurtTime > 0 && who.getLastHurtByMob() instanceof Mob) {
            boolean run2 = this.step2 == Foe.Step.IN_ROOM && this.stillRunInRoom(who);
            if (run2 || this.step2 == Foe.Step.HOME || this.step2 == Foe.Step.DOOR || this.step2 == Foe.Step.IN_ROOM) {
                this.towardRoom = run2 ? new BlockPos[]{this.door, this.byDoor} : null;
                this.hitHome = this.home;
                this.towardRoomTick = this.tick2;
                this.hitHomeIn = who.level().getGameTime();
            }
        }

        if (this.go2(who)) {
            who.stop();
        }

        this.freely(who);
        if (who.ordered()) {
            who.conduct(BoryaEntity.SeeOff.NO);
        }

        if (!(who2 instanceof Faint) && !who.burrowOpens().isEmpty() && who.level() instanceof ServerLevel world3) {
            for (BlockPos where : who.burrowOpens()) {
                world3.destroyBlock(where, true, who);
                who.underBack(where);
            }

            who.burrowOpens(List.of());
        }

        if (this.lying2) {
            this.lying2 = false;
            if (!(who2 instanceof Faint) && !(who2 instanceof Fallen)) {
                who.setPose(Pose.STANDING);
            }
        }

        this.reset();
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.step2 == Foe.Step.NO;
    }

    private void reset() {
        this.onPrepStep(Foe.Step.NO);
        this.mob = null;
        this.tick2 = 0;
        this.trip = -1;
        this.whereTo = null;
        this.burrow = null;
        this.willSay = false;
        this.arrived = -1;
        this.look = null;
        this.behindWhom = null;
        this.home = Set.of();
        this.calmWith = -1L;
        this.notSteppedTo = 0;
        this.closesDoor = false;
        this.door = null;
        this.byDoor = null;
        this.closes = false;
        this.notLeftPlace.clear();
        this.floodIn = 0L;
        this.searching = null;
        this.room2 = null;
        this.roomSearching = null;
        this.hole2 = false;
        this.waitBy = null;
        this.opening = null;
        this.homeWhereTo = null;
        this.youWas = null;
        this.youRunWith = -1L;
        this.selfHome = false;
        this.roomChoice = false;
        this.sayBurrowed = false;
        this.awayShift = 0;
        this.driven = false;
        this.burrowAgainIn = -4611686018427387904L;
        this.pushed = 0;
        this.pushedIn = -4611686018427387904L;
        this.backsAwayBehindByYou = false;
        this.fromBurrowForgets();
    }

    private void freely(BoryaEntity who) {
        who.runsAway(false);
        who.withoutShovel(false);
        who.sneaks(false);
        who.crouch(false);
        who.hurry(false);
        who.caughtUp(false);
        who.eyes().release2();
    }

    private void ended(BoryaEntity who) {
        if (this.go2(who)) {
            who.stop();
        }

        this.freely(who);
        this.onPrepStep(Foe.Step.NO);
        this.burrowedWillSay = false;
        this.driven = false;
    }

    private boolean go2(BoryaEntity who) {
        return this.trip >= 0 && who.trip() == this.trip;
    }

    private boolean sentOff2(BoryaEntity who, BlockPos goals2) {
        this.whereTo = goals2;
        this.sentOffIn = who.level().getGameTime();
        boolean swimming = this.step2 == Foe.Step.CONDUCT && !Tiredness.tired(who);
        who.swimming(swimming);
        if (swimming) {
            who.swimmingTo(who.level().getGameTime() + 40L);
        }

        who.building3(false);
        who.buildingIfNo(this.step2 == Foe.Step.TOWARD_YOU_DAT || this.step2 == Foe.Step.BEHIND_BACK_N);
        if (who.sendTo(goals2)) {
            this.trip = who.trip();
            return true;
        } else {
            this.trip = -1;
            this.notSteppedTo++;
            return false;
        }
    }

    private boolean maySend(BoryaEntity who) {
        return who.level().getGameTime() - this.sentOffIn >= 20L;
    }

    private void noticed(BoryaEntity who, Mob m) {
        who.enemy().noticed(m);
        this.onPrepStep(Foe.Step.LOOK);
        this.mob = m;
        this.tick2 = 0;
        this.arrived = -1;
        who.eyes().look2(m);
        who.enemy().guards2(m);
        flinch(who, m);
        this.willSay = false;
        this.sayNoticed = true;
        McFriend.LOGGER.info("Боря: заметил злого — {} в {} бл", m.getType().getDescription().getString(), String.format(Locale.ROOT, "%.1f", m.distanceTo(who)));
    }

    private void sayHowArrived(BoryaEntity who) {
        if (this.sayNoticed && this.mob != null && this.mob.isAlive() && (turns(who, this.mob) || this.tick2 >= 15)) {
            this.sayNoticed = false;
            this.willSay = Buildings.noticed(who, this.mob, this)
                || (
                    Underground.inDark(who, this.mob)
                        ? Underground.inDarkWillSay(who, this.mob, this)
                        : Remark.say2(who, Lines.FIGHT_NOTICED, this, noticedMark(who, this.mob))
                );
            if (this.willSay) {
                who.underGround().willSayAboutIt(this.mob);
            }
        }
    }

    public static boolean lookOnPrepAngry(BoryaEntity who) {
        return who.tasks().current() instanceof Foe task2 && (task2.step2 == Foe.Step.LOOK || task2.step2 == Foe.Step.LOOKED_AROUND);
    }

    private void look(BoryaEntity who) {
        this.jerk(who);
        this.sayHowArrived(who);
        if (!this.watchedUntil(who) || !this.runIf(who)) {
            if (this.mob != null && this.mob.isAlive()) {
                Gaze.eye3(who, this.mob);
                if (this.tick2 == 12 && !this.willSay) {
                    if (who.eyes().anticNow() == 15) {
                        who.eyes().extend(15, 1.0F);
                    } else {
                        who.eyes().antic(15, 1.0F);
                    }
                }

                if (this.tick2 >= 30) {
                    Mob offFrom = backsAway2(who);
                    if (offFrom != null) {
                        this.backsAway2(who, offFrom);
                    } else {
                        this.ended(who);
                    }
                }
            } else {
                this.ended(who);
            }
        }
    }

    private void lookedAround2(BoryaEntity who, Mob m) {
        who.enemy().lookedAround2(m);
        this.onPrepStep(Foe.Step.LOOKED_AROUND);
        this.mob = m;
        this.tick2 = 0;
        this.arrived = -1;
        boolean nearest = m.distanceTo(who) <= 8.0;
        who.eyes().look2(m.getEyePosition(), false);
        if (nearest) {
            flinch(who, m);
            this.jerk(who);
        }

        McFriend.LOGGER.info("Боря: услышал злого — {}, оборачиваюсь{}", m.getType().getDescription().getString(), nearest ? " рывком" : "");
    }

    private void jerk(BoryaEntity who) {
        Mob m = this.mob;
        if (m != null && m.isAlive() && m.distanceTo(who) <= 8.0 && !turns(who, m)) {
            who.eyes().flinch(m.getEyePosition(), 2);
        }
    }

    private void lookedAround(BoryaEntity who) {
        this.jerk(who);
        if (!this.watchedUntil(who) || !this.runIf(who)) {
            Enemies enemy = who.enemy();
            Mob newName = enemy.newName(who);
            if (newName != null) {
                this.noticed(who, newName);
            } else {
                if (this.tick2 >= 30 || this.mob == null || !this.mob.isAlive()) {
                    Mob offFrom = backsAway2(who);
                    if (offFrom != null) {
                        this.backsAway2(who, offFrom);
                    } else {
                        this.ended(who);
                    }
                }
            }
        }
    }

    static Vec3 noticedOnPrepRun(BoryaEntity who, Object whose) {
        Enemies enemy = who.enemy();
        Mob newName = enemy.newName(who);
        if (newName == null) {
            Mob heard = enemy.heard(who);
            if (heard == null) {
                return null;
            }

            enemy.lookedAround2(heard);
            if (heard.distanceTo(who) <= 8.0) {
                flinch(who, heard);
            }

            McFriend.LOGGER.info("Боря: услышал злого на бегу — {}", heard.getType().getDescription().getString());
            return heard.getEyePosition();
        } else {
            enemy.noticed(newName);
            flinch(who, newName);
            boolean willSay = Buildings.noticed(who, newName, whose)
                || (
                    Underground.inDark(who, newName)
                        ? Underground.inDarkWillSay(who, newName, whose)
                        : Remark.say2(who, Lines.FIGHT_NOTICED, whose, noticedMark(who, newName))
                );
            if (willSay) {
                who.underGround().willSayAboutIt(newName);
            }

            McFriend.LOGGER
                .info(
                    "Боря: заметил злого на бегу — {} в {} бл{}",
                    new Object[]{newName.getType().getDescription().getString(), String.format(Locale.ROOT, "%.1f", newName.distanceTo(who)), willSay ? ", сказал" : ""}
                );
            return newName.getEyePosition();
        }
    }

    private static Mob backsAway2(BoryaEntity who) {
        Enemies enemy = who.enemy();
        Mob m = nearbyWithYou(who) ? null : enemy.approach2(who, 20.0);
        if (m == null) {
            m = enemy.nearest2(who, 10.0);
            if (m != null && Threat.onPrepWhomGen(m) == who) {
                m = null;
            }
        }

        return m != null && !enemy.sides(m) && !notBacksAway(who, m) && !AngryInMine.behindWall(who, m) ? m : null;
    }

    private static boolean notBacksAway(BoryaEntity who, Mob m) {
        return Threat.onPrepWhomGen(m) == null && !Enemies.notHostileNow(m) && "уверенный".equals(Confidence.toneToBrawl(who, m));
    }

    private void backsAway2(BoryaEntity who, Mob m) {
        this.onPrepStep(Foe.Step.BACKS_AWAY);
        this.mob = m;
        this.tick2 = 0;
        if (this.go2(who)) {
            who.stop();
        }

        who.sneaks(true);
        who.eyes().look2(m);
    }

    private void backsAway(BoryaEntity who) {
        if (!this.runIf(who)) {
            Enemies enemy = who.enemy();
            Mob m = this.mob;
            boolean you = nearbyWithYou(who);
            boolean grip2 = m == null || !m.isAlive() || m.distanceTo(who) > 10.0 && (you || !enemy.approach2(m) || !(m.distanceTo(who) <= 22.0));
            if (grip2 || this.tick2 > 200 || !Fear.stepBack(who, m)) {
                who.sneaks(false);
                if (!grip2) {
                    if (Threat.onPrepWhomGen(m) == who) {
                        McFriend.LOGGER.info("Боря: пятиться {} — бегу", this.tick2 > 200 ? "долго" : "некуда");
                        enemy.noticed(m);
                        this.run(who, m, null);
                        return;
                    }

                    enemy.sides2(m);
                } else if (you && m != null && m.isAlive()) {
                    enemy.sides2(m);
                }

                this.ended(who);
            }
        }
    }

    private boolean watchedUntil(BoryaEntity who) {
        return this.watchedUntil(who, 0);
    }

    private boolean watchedUntil(BoryaEntity who, int ahead) {
        int tick2 = this.tick2 + ahead;
        Enemies enemy = who.enemy();
        Mob aim = enemy.aim(who);
        Mob close = enemy.nearest2(who, 8.0);
        boolean turnedTowardNear = this.mob != null
            && this.mob.isAlive()
            && this.mob.distanceTo(who) <= 8.0
            && turns(who, this.mob)
            && !Sights.sawParts2(who, this.mob);
        if (tick2 < 30
            && enemy.hisses(who, 8.0) == null
            && (close == null || !turns(who, close))
            && !turnedTowardNear
            && (aim == null || !atOnceNow(who, aim))) {
            if (this.arrived < 0 && this.mob != null && enemy.saw2(this.mob) && turns(who, this.mob)) {
                this.arrived = tick2;
            }

            return this.arrived >= 0 && tick2 - this.arrived >= 6;
        } else {
            return true;
        }
    }

    static boolean mayInBrawl(BoryaEntity who, Mob m) {
        if (atOnceNow(who, m)) {
            return true;
        } else {
            return !(who.tasks().current() instanceof Foe task2)
                ? who.enemy().noticed2(m)
                : task2.step2 != Foe.Step.LOOK && task2.step2 != Foe.Step.LOOKED_AROUND || task2.watchedUntil(who, 1);
        }
    }

    public static boolean hitNotKnocksOff(BoryaEntity who) {
        return who.tasks().current() instanceof Fight brawl && brawl.toDeaths()
            ? true
            : who.tasks().current() instanceof Foe task2
                && (
                    task2.driven
                        || task2.step2 == Foe.Step.TOWARD_YOU_DAT
                        || task2.go2(who) && (task2.step2 == Foe.Step.HOME2 || task2.step2 == Foe.Step.AWAY || task2.step2 == Foe.Step.OFF_FROM_CREEPER)
                );
    }

    static boolean driven(BoryaEntity who) {
        return who.tasks().current() instanceof Foe task2 && task2.driven;
    }

    private boolean run2(BoryaEntity who) {
        return (
                this.step2 == Foe.Step.TOWARD_YOU_DAT
                    || this.step2 == Foe.Step.HOME2
                    || this.step2 == Foe.Step.BURROW
                    || this.step2 == Foe.Step.AWAY
                    || this.step2 == Foe.Step.OFF_FROM_CREEPER
                    || this.step2 == Foe.Step.IN_ROOM
                    || this.step2 == Foe.Step.OFF_FROM_SUMMONER
            )
            && who.runsAwayNow()
            && this.go2(who);
    }

    private void lookedAroundOnPrepRun(BoryaEntity who) {
        boolean run2 = this.run2(who);
        Mob behind = who.enemy().aim(who);
        long now2 = who.level().getGameTime();
        if (run2 && behind != null) {
            if (this.lookedAroundIn >= 0L) {
                if (now2 - this.lookedAroundIn >= 10L) {
                    this.lookedAroundIn = -1L;
                    this.lookedAroundIn2 = now2 + 50L;
                    who.eyes().release2();
                }
            } else {
                if (now2 >= this.lookedAroundIn2) {
                    this.lookedAroundIn = now2;
                    who.eyes().look(behind.getEyePosition());
                }
            }
        } else {
            if (this.lookedAroundIn >= 0L) {
                who.eyes().release2();
            }

            this.lookedAroundIn = -1L;
            this.lookedAroundIn2 = now2 + 50L;
        }
    }

    private void onPrepStep(Foe.Step step2) {
        this.step2 = step2;
        this.fromWhereStep = FromWhere.where();
    }

    @Override
    public String fromWhere() {
        return this.fromWhereStep;
    }

    static boolean turns(BoryaEntity who, Mob m) {
        Vec3 eye2 = m.getEyePosition();
        float[] corner = Aim.pupil(who.getX(), who.getY() + 1.501, who.getZ(), eye2.x, eye2.y, eye2.z, who.getYHeadRot(), who.getXRot(), 1.0F);
        return Math.max(Math.abs(corner[0]), Math.abs(corner[1])) <= who.eyes().movePupil();
    }

    private static void flinch(BoryaEntity who, Mob m) {
        who.eyes().antic(m.distanceTo(who) < 8.0 ? 5 : 15, 1.0F);
    }

    private static boolean atOnceNow(BoryaEntity who, Mob m) {
        return m.distanceTo(who) <= 3.0 || who.hurtTime > 0;
    }

    private boolean runIf(BoryaEntity who) {
        Enemies enemy = who.enemy();
        Mob creeper = enemy.hisses(who, 8.0);
        if (creeper != null) {
            who.sneaks(false);
            this.offFromCreeper(who, creeper);
            return true;
        } else {
            Mob summoner = summoner(who);
            if (summoner != null) {
                who.sneaks(false);
                enemy.noticed(summoner);
                this.offFromSummoner(who, summoner);
                return true;
            } else {
                Mob aim = runOffFrom(who);
                if (aim != null) {
                    who.sneaks(false);
                    enemy.noticed(aim);
                    this.run(who, aim, null);
                    return true;
                } else {
                    Mob nearby = who.wounded() ? enemy.nearest2(who, 16.0) : null;
                    if (nearby != null) {
                        who.sneaks(false);
                        enemy.noticed(nearby);
                        this.run(who, nearby, Lines.FIGHT_WOUNDED);
                        return true;
                    } else {
                        return false;
                    }
                }
            }
        }
    }

    private void run(BoryaEntity who, Mob m, ResourceLocation first) {
        this.mob = m;
        this.calmWith = -1L;
        ServerLevel world3 = (ServerLevel)who.level();
        boolean homeMay = world3.getGameTime() >= this.homeNotTrustsTo;
        boolean say2 = true;
        if (AngryInMine.filledIn(who, world3, m)) {
            this.ended(who);
        } else {
            if (first == null && who.enemy().arrow2(who) != null) {
                first = Lines.FIGHT_ARROW;
            }

            if (first != null && Remark.say2(who, first, this, Enemies.aboutIt(m))) {
                say2 = false;
            }

            Set<BlockPos> place2 = homeMay ? homeNearby(who, world3) : Set.of();
            if (place2.contains(who.blockPosition())) {
                McFriend.LOGGER
                    .info(who.enemy().inHome(who, place2) == null ? "Боря: злой нацелился — я дома, сижу дома" : "Боря: злой нацелился — я дома, и он в доме");
                this.home = place2;
                this.closesDoor = true;
                this.inHome(who);
            } else {
                if (bitTowardYou(who)) {
                    McFriend.LOGGER.info("Боря: у тебя бьют, а я ранен — бегу без тебя");
                    this.towardYouDatCannotTo = world3.getGameTime() + 600L;
                }

                Player you = world3.getGameTime() >= this.towardYouDatCannotTo && !who.inPathHome() ? player(who, 32.0) : null;
                if (you != null) {
                    McFriend.LOGGER.info("Боря: злой нацелился — бегу к тебе");
                    this.onPrepStep(Foe.Step.TOWARD_YOU_DAT);
                    this.tick2 = 0;
                    this.whereTo = null;
                    if (say2 && (m.getType() != EntityType.WARDEN || !Buildings.noticed(who, m, this))) {
                        Remark.say2(who, Lines.FIGHT_TOWARD_YOU_DAT, this, Enemies.aboutIt(m));
                    }

                    who.withoutShovel(true);
                    who.runsAway(true);
                    who.eyes().release2();
                    this.acrossPrep = null;
                    this.withoutGoAround = false;
                    this.towardYouDat(who, you, true);
                } else {
                    BlockPos place3 = Burrow.middleHome(place2);
                    BlockPos inOwnMove2 = AngryInMine.whereToRun(who, world3, m);
                    if (inOwnMove2 != null && place3 != null && AngryInMine.homeOffFromEntrance(who, world3, m, inOwnMove2)) {
                        say2 = false;
                    } else if (inOwnMove2 != null) {
                        place3 = inOwnMove2;
                        place2 = Set.of();
                        say2 = false;
                    } else if (AngryInMine.own(who)) {
                        place3 = null;
                        place2 = Set.of();
                    }

                    if (place3 != null) {
                        McFriend.LOGGER.info("Боря: злой нацелился — бегу домой, {}", place3.toShortString());
                        this.onPrepStep(Foe.Step.HOME2);
                        this.tick2 = 0;
                        this.roomChoice = false;
                        if (say2) {
                            Remark.say2(who, Lines.FIGHT_HOME, this, Enemies.aboutIt(m));
                        }

                        who.withoutShovel(true);
                        who.runsAway(true);
                        who.eyes().release2();
                        this.home = place2;
                        if (this.sentOff2(who, place3)) {
                            return;
                        }

                        McFriend.LOGGER.info("Боря: домой не добежать — дальше");
                        this.homeNotTrustsTo = world3.getGameTime() + 1200L;
                    }

                    if (homeNearby(who, world3).contains(who.blockPosition()) || !this.inBox(who, world3, m, say2)) {
                        this.sayBurrowed = this.inBurrow2(who, world3, say2);
                    }
                }
            }
        }
    }

    private static BlockPos goAround(BoryaEntity who, Player you, BlockPos goals2) {
        List<Mob> nearby = new ArrayList<>();

        for (Mob m : who.enemy().angry2()) {
            if (m.isAlive() && who.enemy().know(m) && m.distanceTo(you) <= 16.0) {
                nearby.add(m);
            }
        }

        Vec3 offFrom = who.position();
        Vec3 to = Vec3.atBottomCenterOf(goals2);
        double straight = farOffFromAngry(offFrom, to, nearby);
        if (!nearby.isEmpty() && !(straight >= 2.0)) {
            double withX = 0.0;
            double withZ = 0.0;

            for (Mob m : nearby) {
                withX += m.getX();
                withZ += m.getZ();
            }

            double dx = you.getX() - withX / nearby.size();
            double dz = you.getZ() - withZ / nearby.size();
            double length = Math.hypot(dx, dz);
            if (length < 0.001) {
                return null;
            }

            dx /= length;
            dz /= length;
            Vec3 left = new Vec3(you.getX() - dz * 3.0, you.getY(), you.getZ() + dx * 3.0);
            Vec3 right = new Vec3(you.getX() + dz * 3.0, you.getY(), you.getZ() - dx * 3.0);
            double l = Math.min(farOffFromAngry(offFrom, left, nearby), farOffFromAngry(left, to, nearby));
            double p = Math.min(farOffFromAngry(offFrom, right, nearby), farOffFromAngry(right, to, nearby));
            return Math.max(l, p) <= straight ? null : BlockPos.containing(l >= p ? left : right);
        } else {
            return null;
        }
    }

    private static double farOffFromAngry(Vec3 a, Vec3 b, List<Mob> angry2) {
        double min = Double.MAX_VALUE;

        for (Mob m : angry2) {
            double inX = b.x - a.x;
            double inZ = b.z - a.z;
            double len = inX * inX + inZ * inZ;
            double k = len < 1.0E-6 ? 0.0 : Mth.clamp(((m.getX() - a.x) * inX + (m.getZ() - a.z) * inZ) / len, 0.0, 1.0);
            min = Math.min(min, Math.hypot(m.getX() - (a.x + inX * k), m.getZ() - (a.z + inZ * k)));
        }

        return min;
    }

    private static boolean behindUs(BoryaEntity who, Entity offFrom, BlockPos where) {
        double backX = who.getX() - offFrom.getX();
        double backZ = who.getZ() - offFrom.getZ();
        double kx = where.getX() + 0.5 - who.getX();
        double towardZ = where.getZ() + 0.5 - who.getZ();
        double length = Math.hypot(backX, backZ) * Math.hypot(kx, towardZ);
        return length > 0.001 && (backX * kx + backZ * towardZ) / length >= -0.1;
    }

    private static boolean angryBehindUs(BoryaEntity who, Entity offFrom) {
        double kx = who.getX() - offFrom.getX();
        double towardZ = who.getZ() - offFrom.getZ();

        for (Mob m : who.level().getEntitiesOfClass(Mob.class, who.getBoundingBox().inflate(3.0), toward -> toward != offFrom && toward.isAlive() && Enemies.angry(toward))) {
            if ((m.getX() - who.getX()) * kx + (m.getZ() - who.getZ()) * towardZ > 0.0) {
                return true;
            }
        }

        return false;
    }

    private static BlockPos behindBackN(BoryaEntity who, Player you, Mob m) {
        Vec3 offFrom = m != null && m.isAlive() ? m.position() : who.position();
        double dx = you.getX() - offFrom.x;
        double dz = you.getZ() - offFrom.z;
        double length = Math.hypot(dx, dz);
        if (length < 0.01) {
            dx = you.getX() - who.getX();
            dz = you.getZ() - who.getZ();
            length = Math.hypot(dx, dz);
        }

        if (length < 0.01) {
            return null;
        }

        int x = Mth.floor(you.getX() + dx / length * 2.0);
        int z = Mth.floor(you.getZ() + dz / length * 2.0);
        return Spots.ground(who.level(), x, z, you.getBlockY(), 1, 1, who.getBbHeight());
    }

    private void towardYouDat(BoryaEntity who, Player you, boolean atOnceNow) {
        BlockPos goals2 = this.youByRun(who) ? nearbyWithYou(who, you, 2.0) : behindBackN(who, you, this.fearN(who, you));
        if (goals2 == null) {
            goals2 = you.blockPosition();
        }

        if (this.acrossPrep != null && who.position().distanceTo(Vec3.atBottomCenterOf(this.acrossPrep)) <= 1.6) {
            this.acrossPrep = null;
            atOnceNow = true;
        }

        if (this.acrossPrep == null && !this.withoutGoAround && (atOnceNow || this.maySend(who))) {
            BlockPos acrossPrep = goAround(who, you, goals2);
            if (acrossPrep != null && this.sentOff2(who, acrossPrep)) {
                this.acrossPrep = acrossPrep;
                return;
            }
        }

        if (this.acrossPrep == null) {
            boolean gettingUp = !this.go2(who) && who.position().distanceTo(Vec3.atBottomCenterOf(goals2)) > 1.6;
            if (atOnceNow || this.maySend(who)) {
                if (atOnceNow || this.whereTo == null || goals2.distSqr(this.whereTo) > 2.25 || gettingUp) {
                    if (gettingUp && !atOnceNow) {
                        this.notSteppedTo++;
                    }

                    this.sentOff2(who, goals2);
                }
            }
        }
    }

    private Mob fearN(BoryaEntity who, Player you) {
        Enemies enemy = who.enemy();
        Mob m = enemy.arrow2(who);
        if (m == null) {
            m = enemy.aim(who);
        }

        if (m == null && you != null) {
            m = enemy.onPrepYouDat(you);
        }

        if (m == null) {
            m = enemy.nearest2(who, 16.0);
        }

        return m != null ? m : (this.mob != null && this.mob.isAlive() ? this.mob : null);
    }

    private static int calm(BoryaEntity who) {
        return who.enemy().killedLast() ? 20 : 40;
    }

    private static boolean dangerous(BoryaEntity who, Player you) {
        Enemies enemy = who.enemy();
        return enemy.angryBy(you) || who.wounded() && enemy.nearest2(who, 16.0) != null;
    }

    private static boolean bitTowardYou(BoryaEntity who) {
        Player you = player(who, 32.0);
        return you != null && who.wounded() && who.getLastHurtByMob() instanceof Mob && who.tickCount - who.getLastHurtByMobTimestamp() <= 40 && you.distanceTo(who) <= 4.0;
    }

    private boolean arrowOnPrepRun(BoryaEntity who) {
        DamageSource than = who.getLastDamageSource();
        if (than != null && who.hurtTime > 0 && than.is(DamageTypeTags.IS_PROJECTILE) && who.level() instanceof ServerLevel world3) {
            Player you = player(who, 64.0);
            if (you != null && you.distanceTo(who) <= 8.0) {
                return false;
            }

            Mob offFrom = than.getEntity() instanceof Mob arrow2 ? arrow2 : this.fearN(who, null);
            String toYou = you == null ? "—" : String.format(Locale.ROOT, "%.1f", you.distanceTo(who));
            if (!this.inBox(who, world3, offFrom, true) && !this.burrowed2(who, world3, true)) {
                return false;
            }

            McFriend.LOGGER.info("Боря: стрела на бегу к тебе, до тебя {} бл — дальше не бегу, прячусь на месте", toYou);
            this.towardYouDatCannotTo = world3.getGameTime() + 600L;
            return true;
        } else {
            return false;
        }
    }

    private void byYouDat(BoryaEntity who) {
        if (this.step2 != Foe.Step.TOWARD_YOU_DAT || !this.arrowOnPrepRun(who)) {
            if (bitTowardYou(who) && who.level().getGameTime() >= this.towardYouDatCannotTo) {
                Mob offFrom = this.fearN(who, null);
                if (offFrom != null) {
                    this.run(who, offFrom, null);
                    return;
                }
            }

            Player you = player(who, 64.0);
            if (you == null) {
                Mob m = this.fearN(who, null);
                if (m == null) {
                    this.escaped(who);
                } else {
                    this.run(who, m, null);
                }
            } else {
                long now2 = who.level().getGameTime();
                if (dangerous(who, you)) {
                    this.calmWith = -1L;
                } else if (this.calmWith < 0L) {
                    this.calmWith = now2;
                }

                if (this.calmWith >= 0L && now2 - this.calmWith >= calm(who)) {
                    this.escaped(who);
                } else {
                    Mob fearN = this.fearN(who, you);
                    this.measureYouDat(who, you, fearN);
                    if (this.youByRun(who) && you.distanceTo(who) > 24.0) {
                        McFriend.LOGGER.info("Боря: ты убежал — не догнать, бегу без тебя");
                        this.towardYouDatCannotTo = now2 + 600L;
                        Mob m = this.fearN(who, null);
                        if (m != null) {
                            this.run(who, m, null);
                        } else {
                            this.escaped(who);
                        }
                    } else {
                        if (this.step2 != Foe.Step.BEHIND_BACK_N && this.tick2 % 10 == 0) {
                            this.towardYouDat(who, you, false);
                        }

                        double toPlace2 = this.whereTo == null ? 0.0 : who.position().distanceTo(Vec3.atBottomCenterOf(this.whereTo));
                        if (this.acrossPrep == null || this.notSteppedTo < 3 && (this.go2(who) || !(toPlace2 > 1.6) || this.tick2 <= 20)) {
                            if (this.step2 == Foe.Step.TOWARD_YOU_DAT
                                && !this.go2(who)
                                && toPlace2 > 1.6
                                && this.tick2 > 20
                                && !ranTo(who, you)
                                && (who.hurtTime > 0 || who.enemy().aim(who) != null && who.enemy().aim(who).distanceTo(who) < 8.0)) {
                                this.notSteppedTo = 3;
                            }

                            if (this.notSteppedTo >= 3) {
                                if (ranTo(who, you)) {
                                    McFriend.LOGGER
                                        .info(
                                            "Боря: на место не встать, но я рядом с тобой, в {} бл — за спину",
                                            String.format(Locale.ROOT, "%.1f", you.distanceTo(who))
                                        );
                                    this.notSteppedTo = 0;
                                    this.acrossPrep = null;
                                    this.whereTo = who.blockPosition();
                                    this.onPrepStep(Foe.Step.BEHIND_BACK_N);
                                    this.tick2 = 0;
                                    this.behindWhom = you;
                                    if (this.go2(who)) {
                                        who.stop();
                                    }

                                    who.runsAway(false);
                                    this.fromGiveMob(who, you);
                                } else {
                                    McFriend.LOGGER.info("Боря: к тебе не пройти — бегу без тебя");
                                    this.towardYouDatCannotTo = now2 + 600L;
                                    this.notSteppedTo = 0;
                                    Mob m = this.fearN(who, null);
                                    if (m != null) {
                                        this.run(who, m, null);
                                    } else {
                                        this.escaped(who);
                                    }
                                }
                            } else {
                                if (toPlace2 <= 1.6) {
                                    this.notSteppedTo = 0;
                                }

                                if (this.step2 == Foe.Step.TOWARD_YOU_DAT
                                    && this.acrossPrep == null
                                    && !this.youByRun(who)
                                    && (toPlace2 <= 1.6 || !this.go2(who) && this.tick2 > 20 && ranTo(who, you))) {
                                    this.onPrepStep(Foe.Step.BEHIND_BACK_N);
                                    this.tick2 = 0;
                                    this.behindWhom = you;
                                    if (this.go2(who)) {
                                        who.stop();
                                    }

                                    who.runsAway(false);
                                    this.fromGiveMob(who, you);
                                }

                                if (this.step2 == Foe.Step.BEHIND_BACK_N) {
                                    this.behindWhom = you;
                                    if (this.tick2 % 10 == 0) {
                                        this.fromGiveMob(who, you);
                                    }

                                    Entity offFromWhomGen = fearN;
                                    BlockPos place3 = fearN != null ? behindBackN(who, you, fearN) : null;
                                    double toHim = place3 == null ? toPlace2 : who.position().distanceTo(Vec3.atBottomCenterOf(place3));
                                    boolean droveOff = toHim > 3.0;
                                    boolean place3BehindUs = place3 != null && toHim > (this.backsAwayBehindByYou ? 0.5 : 1.0) && behindUs(who, offFromWhomGen, place3);
                                    boolean mustBack = fearN != null && (you.distanceTo(who) < (this.backsAwayBehindByYou ? 1.3 : 1.0) || place3BehindUs);
                                    if (mustBack
                                        && !droveOff
                                        && place3 != null
                                        && !this.youByRun(who)
                                        && !angryBehindUs(who, offFromWhomGen)
                                        && Fear.faceSkinToward(who, offFromWhomGen, place3)) {
                                        this.backsAwayBehindByYou = true;
                                        this.whereTo = who.blockPosition();
                                        who.crouch(false);
                                    } else {
                                        this.backsAwayBehindByYou = false;
                                        if ((!droveOff && !mustBack || !this.maySend(who)) && !this.youByRun(who)) {
                                            this.lookOnPrep(who, fearN);
                                            who.crouch(!this.go2(who) && toPlace2 <= 1.6);
                                            if (fearN != null && this.tick2 >= 100) {
                                                Set<String> mark2 = new HashSet<>(Enemies.aboutIt(fearN));
                                                if (who.enemy().aim(who) != null) {
                                                    mark2.add("на меня");
                                                }

                                                Remark.say2(who, Lines.FIGHT_BEHIND_BACK_N, this, mark2);
                                            }
                                        } else {
                                            this.onPrepStep(Foe.Step.TOWARD_YOU_DAT);
                                            this.tick2 = 0;
                                            who.crouch(false);
                                            who.runsAway(true);
                                            this.lookOnPrep(who, null);
                                            this.towardYouDat(who, you, true);
                                        }
                                    }
                                }
                            }
                        } else {
                            McFriend.LOGGER.info("Боря: обход не вышел, {} — прямо к тебе", this.acrossPrep.toShortString());
                            this.acrossPrep = null;
                            this.withoutGoAround = true;
                            this.notSteppedTo = 0;
                            this.towardYouDat(who, you, true);
                        }
                    }
                }
            }
        }
    }

    private void measureYouDat(BoryaEntity who, Player you, Mob angry) {
        long now2 = who.level().getGameTime();
        if (this.youWas == null || now2 - this.youWasIn >= 10L) {
            boolean away = false;
            if (this.youWas != null && angry != null && now2 - this.youWasIn <= 15L) {
                double shX = you.getX() - this.youWas.x;
                double shZ = you.getZ() - this.youWas.z;
                double step2 = Math.hypot(shX, shZ);
                double offFromX = you.getX() - angry.getX();
                double offFromZ = you.getZ() - angry.getZ();
                double offFrom = Math.hypot(offFromX, offFromZ);
                away = step2 >= 2.4 && offFrom > 0.01 && (shX * offFromX + shZ * offFromZ) / (step2 * offFrom) >= 0.7;
            }

            if (!away) {
                this.youRunWith = -1L;
            } else if (this.youRunWith < 0L) {
                this.youRunWith = this.youWasIn;
            }

            this.youWas = you.position();
            this.youWasIn = now2;
        }
    }

    private static boolean ranTo(BoryaEntity who, Player you) {
        return you.distanceTo(who) <= 6.0 && who.hasLineOfSight(you);
    }

    private boolean youByRun(BoryaEntity who) {
        return this.youRunWith >= 0L && who.level().getGameTime() - this.youRunWith >= 20L;
    }

    private void fromGiveMob(BoryaEntity who, Player you) {
        if (you.canBeSeenAsEnemy()) {
            int howMany = 0;

            for (Mob m : who.enemy().angry2()) {
                if (m.isAlive() && m.getTarget() == who) {
                    m.setTarget(you);
                    howMany++;
                }
            }

            if (howMany > 0) {
                McFriend.LOGGER.info("Боря: добежал за спину — мобы на тебя ({})", howMany);
            }
        }
    }

    private void lookOnPrep(BoryaEntity who, Mob m) {
        if (m != null && who.enemy().saw2(m)) {
            Gaze.eye3(who, m);
            this.look = m;
        } else if (this.look != null) {
            Gaze.release2(who, this.look);
            this.look = null;
        }
    }

    private void runHome(BoryaEntity who) {
        ServerLevel world3 = (ServerLevel)who.level();
        if (AngryInMine.onPrepRun(who, world3, this.mob)) {
            this.ended(who);
        } else {
            if (!this.roomChoice && this.home.contains(who.blockPosition()) && !who.willCloseBehindSelf()) {
                this.roomChoice = true;
                Set<BlockPos> room = this.roomWhere(who.blockPosition());
                if (this.whereTo != null && !room.contains(this.whereTo)) {
                    BlockPos hereTo = Burrow.middleHome(room);
                    McFriend.LOGGER.info("Боря: вошёл, дверь за собой закрыл — вглубь не иду, встану в {}", hereTo.toShortString());
                    this.sentOff2(who, hereTo);
                }
            }

            if (!this.home.contains(who.blockPosition())
                || this.go2(who) && this.whereTo != null && (!(who.position().distanceTo(Vec3.atBottomCenterOf(this.whereTo)) <= 1.0) || who.willCloseBehindSelf())) {
                if (!this.selfHome || this.go2(who) && this.tick2 <= 600) {
                    if (!this.go2(who) || this.tick2 > 600) {
                        McFriend.LOGGER.info("Боря: до дома не добежал — дальше");
                        AngryInMine.notRanTo(who, this.whereTo);
                        this.homeNotTrustsTo = world3.getGameTime() + 1200L;
                        this.run(who, this.fearN(who, player(who, 32.0)), null);
                    }
                } else {
                    McFriend.LOGGER.info("Боря: сам до дома не дошёл — дальше как было");
                    this.ended(who);
                }
            } else if (this.selfHome) {
                McFriend.LOGGER.info("Боря: сам добежал домой");
                this.ended(who);
            } else {
                this.closesDoor = true;
                this.inHome(who);
            }
        }
    }

    private Set<BlockPos> roomWhere(BlockPos ya) {
        Set<BlockPos> room = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        room.add(ya);
        queue.add(ya);

        while (!queue.isEmpty()) {
            BlockPos toward = queue.poll();

            for (Direction move2 : Plane.HORIZONTAL) {
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos nearby = toward.relative(move2).above(dy);
                    if (this.home.contains(nearby) && room.add(nearby)) {
                        queue.add(nearby);
                    }
                }
            }
        }

        return room;
    }

    private void inHome(BoryaEntity who) {
        this.onPrepStep(Foe.Step.HOME);
        this.tick2 = 0;
        if (this.go2(who)) {
            who.stop();
        }

        who.runsAway(false);
        who.withoutShovel(false);
        this.moanWas = who.enemy().moanIn();
        this.opening = null;
        this.homeWhereTo = null;
    }

    private void home2(BoryaEntity who) {
        if (!this.dangerousHome(who) && !this.closesIf(who)) {
            Enemies enemy = who.enemy();
            Mob breaksIn = enemy.uneasy(who, 32.0);
            this.lookOnPrep(who, breaksIn);
            if (breaksIn == null) {
                this.lookedAroundHome(who);
            }

            if (enemy.quiet() >= 200L) {
                this.escaped(who);
            }
        }
    }

    private void lookedAroundHome(BoryaEntity who) {
        ServerLevel world3 = (ServerLevel)who.level();
        long now2 = world3.getGameTime();
        Enemies enemy = who.enemy();
        Vec3 groan = enemy.moanAfter(this.moanWas);
        if (groan != null) {
            this.moanWas = enemy.moanIn();
            Vec3 whereTo = this.openingToward(who, world3, groan);
            if (whereTo != null) {
                who.eyes().lookedAround2(whereTo, 25);
                this.homeWhereTo = whereTo;
                this.homeTo = now2 + 25L + 50L;
                if (who.eyes().anticNow() == 15) {
                    who.eyes().extend(15, 1.0F);
                } else if (!who.eyes().anticGo()) {
                    who.eyes().antic(15, 1.0F);
                }

                McFriend.LOGGER
                    .info(
                        "Боря: дома — стонут за стеной, гляжу на {} {}",
                        world3.getBlockState(BlockPos.containing(whereTo)).getBlock() instanceof DoorBlock ? "дверь" : "окно",
                        BlockPos.containing(whereTo).toShortString()
                    );
            }
        }

        if (this.homeWhereTo == null || now2 >= this.homeTo) {
            this.homeWhereTo = this.whereToHome(who, world3);
            this.homeTo = now2 + 50L + who.getRandom().nextInt(50);
        }

        if (this.homeWhereTo != null) {
            Gaze.eye3(who, this.homeWhereTo);
        }
    }

    private List<BlockPos> opening(BoryaEntity who, ServerLevel world3) {
        if (this.opening != null) {
            return this.opening;
        }

        Set<BlockPos> found = new LinkedHashSet<>();
        BlockPos ya = who.blockPosition();

        for (BlockPos cell : this.home) {
            if (!(cell.distSqr(ya) > 144.0)) {
                for (Direction aside : Plane.HORIZONTAL) {
                    for (int up = 0; up <= 2; up++) {
                        BlockPos where = cell.relative(aside).above(up);
                        if (!this.home.contains(where)) {
                            BlockState block = world3.getBlockState(where);
                            if (block.getBlock() instanceof DoorBlock) {
                                found.add(block.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER ? where.immutable() : where.above());
                            } else if (block.getBlock() instanceof HalfTransparentBlock || block.getBlock() instanceof IronBarsBlock) {
                                found.add(where.immutable());
                            }
                        }
                    }
                }
            }
        }

        this.opening = new ArrayList<>(found);
        return this.opening;
    }

    private Vec3 openingToward(BoryaEntity who, ServerLevel world3, Vec3 groan) {
        Vec3 eye2 = who.getEyePosition();
        double kx = groan.x - eye2.x;
        double towardZ = groan.z - eye2.z;
        double toward = Math.hypot(kx, towardZ);
        Vec3 better = null;
        double nearest = Math.cos(Math.toRadians(70.0));
        if (toward > 0.01) {
            for (BlockPos where : this.opening(who, world3)) {
                Vec3 with = Vec3.atCenterOf(where);
                double dX = with.x - eye2.x;
                double dZ = with.z - eye2.z;
                double d3 = Math.hypot(dX, dZ);
                if (!(d3 < 0.5) && !(d3 > 12.0)) {
                    double corner2 = (kx * dX + towardZ * dZ) / (toward * d3);
                    if (corner2 > nearest && Sights.sawInCell(who, where)) {
                        nearest = corner2;
                        better = with;
                    }
                }
            }
        }

        return better != null ? better : this.ownDoor(who, world3);
    }

    private Vec3 ownDoor(BoryaEntity who, ServerLevel world3) {
        Vec3 better = null;
        double nearest = Double.MAX_VALUE;

        for (BlockPos where : this.opening(who, world3)) {
            if (world3.getBlockState(where).getBlock() instanceof DoorBlock) {
                double d3 = who.getEyePosition().distanceToSqr(Vec3.atCenterOf(where));
                if (d3 < nearest && Sights.sawInCell(who, where)) {
                    nearest = d3;
                    better = Vec3.atCenterOf(where);
                }
            }
        }

        return better;
    }

    private Vec3 whereToHome(BoryaEntity who, ServerLevel world3) {
        RandomSource lot = who.getRandom();
        if (lot.nextInt(5) < 2) {
            Vec3 door = this.ownDoor(who, world3);
            if (door != null && (this.homeWhereTo == null || door.distanceToSqr(this.homeWhereTo) > 0.25)) {
                return door;
            }
        }

        List<Vec3> may = new ArrayList<>();

        for (BlockPos where : this.opening(who, world3)) {
            if (Sights.sawInCell(who, where)) {
                may.add(Vec3.atCenterOf(where));
            }
        }

        for (Sights.Notable p : Sights.landmark2(world3, who, 6, 2, lot)) {
            if ((p.kind() == Sights.Landmark.THING || p.kind() == Sights.Landmark.LIGHT_N) && this.byRoom(p.where()) && Sights.sawInCell(who, p.where())) {
                may.add(Vec3.atCenterOf(p.where()));
            }
        }

        if (this.homeWhereTo != null) {
            Vec3 was = this.homeWhereTo;
            may.removeIf(in -> in.distanceToSqr(was) < 0.25);
        }

        return may.isEmpty() ? null : may.get(lot.nextInt(may.size()));
    }

    private boolean byRoom(BlockPos where) {
        if (this.home.contains(where)) {
            return true;
        }

        for (Direction toward : Direction.values()) {
            if (this.home.contains(where.relative(toward))) {
                return true;
            }
        }

        return false;
    }

    private boolean dangerousHome(BoryaEntity who) {
        Enemies enemy = who.enemy();
        Mob inHome = enemy.inHome(who, this.home);
        Mob aim = enemy.aim(who);
        boolean OVERTOOK = aim != null && aim.distanceTo(who) < 2.0 && aim.hasLineOfSight(who);
        if (inHome == null && !OVERTOOK && this.allStillHome(who)) {
            this.room2 = null;
            return false;
        }

        Mob burstIn = inHome != null ? inHome : (OVERTOOK ? aim : null);
        if (burstIn != null && this.allStillHome(who) && who.level() instanceof ServerLevel world3) {
            if (this.room2 == null) {
                this.room2 = this.roomNearby(who, world3, burstIn);
                this.roomSearching = new Foe.Search(who, Set.of());
                this.roomSearching.accountFor(burstIn);
            }

            BlockPos[] where = this.room(world3);
            if (where == SEARCH) {
                return true;
            }

            this.room2 = null;
            if (where != null) {
                this.inRoom2(who, where, burstIn);
                return true;
            }
        }

        this.room2 = null;
        this.fromHome(who, inHome, aim, OVERTOOK);
        return true;
    }

    private boolean allStillHome(BoryaEntity who) {
        BlockPos where = who.blockPosition();
        if (this.home.contains(where)) {
            return true;
        }

        BlockState s = who.level().getBlockState(where);
        if (!(s.getBlock() instanceof DoorBlock)) {
            return false;
        }

        Direction along = (Direction)s.getValue(DoorBlock.FACING);
        return this.home.contains(where.relative(along)) || this.home.contains(where.relative(along.getOpposite()));
    }

    private void fromHome(BoryaEntity who, Mob inHome, Mob aim, boolean OVERTOOK) {
        McFriend.LOGGER.info("Боря: дома опасно ({}) — бегу дальше", inHome != null ? "злой в доме" : (OVERTOOK ? "настиг" : "я не дома"));
        this.offFromDoor(who);
        this.homeNotTrustsTo = who.level().getGameTime() + 1200L;
        this.run(who, inHome != null ? inHome : (aim != null ? aim : this.mob), inHome != null ? Lines.FIGHT_IN_HOME : null);
    }

    private ArrayDeque<BlockPos[]> roomNearby(BoryaEntity who, ServerLevel world3, Mob inHome) {
        Foe.Search searching = new Foe.Search(who, Set.of());
        searching.accountFor(inHome);
        List<Mob> angry2 = searching.angry2;
        List<BlockPos[]> all = new ArrayList<>();

        for (BlockPos by : this.home) {
            if (!(by.distSqr(who.blockPosition()) > 256.0)) {
                for (Direction toward : Plane.HORIZONTAL) {
                    BlockPos door = by.relative(toward);
                    BlockState s = world3.getBlockState(door);
                    if (Terrain.openableDoor(s)
                        && s.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER
                        && ((Direction)s.getValue(DoorBlock.FACING)).getAxis() == toward.getAxis()
                        && !this.notLeftPlace.contains(door)
                        && notPast(who, by, angry2)) {
                        all.add(new BlockPos[]{door.immutable(), by});
                    }
                }
            }
        }

        all.sort(Comparator.comparingDouble(kx -> who.distanceToSqr(Vec3.atBottomCenterOf(kx[1]))));
        return new ArrayDeque<>(all.subList(0, Math.min(6, all.size())));
    }

    private BlockPos[] room(ServerLevel world3) {
        BlockPos[] toward = this.room2.poll();
        if (toward == null) {
            return null;
        } else {
            Foe.Search p = this.roomSearching;
            Breach.Result result = Breach.found(world3, toward[1], this.home, p.where, p.falls, Set.of(toward[0]));
            if (result.kind() == Breach.Kind.CLOSES) {
                return toward;
            } else {
                return this.room2.isEmpty() ? null : SEARCH;
            }
        }
    }

    private boolean afterHitHome(BoryaEntity who) {
        Set<BlockPos> place2 = this.hitHome;
        BlockPos[] where = this.towardRoom;
        this.hitHome = null;
        this.towardRoom = null;
        if (who.level().getGameTime() - this.hitHomeIn > 40L) {
            return false;
        }

        Mob angry = who.enemy().aim(who);
        if (angry == null && who.getLastHurtByMob() instanceof Mob m && m.isAlive()) {
            angry = m;
        }

        this.home = place2;
        if (this.allStillHome(who) && angry != null) {
            Mob inHome = who.enemy().inHome(who, place2);
            boolean OVERTOOK = angry.distanceTo(who) < 2.0 && angry.hasLineOfSight(who);
            if (where != null || inHome != null || OVERTOOK) {
                this.mob = angry;
                this.closesDoor = true;
                who.enemy().noticed(angry);
                if (where == null) {
                    this.inHome(who);
                    return true;
                }

                this.inRoom2(who, where, angry);
                if (this.step2 == Foe.Step.IN_ROOM) {
                    this.tick2 = this.towardRoomTick;
                }

                return true;
            }
        }

        this.home = Set.of();
        this.homeNotTrustsTo = who.level().getGameTime() + 1200L;
        return false;
    }

    boolean inClosedShelter(BoryaEntity who) {
        if (this.step2 != Step.HOME || !this.home.contains(who.blockPosition())
                || !(who.level() instanceof ServerLevel level)) return false;

        Search search = new Search(who, Set.of());
        if (this.mob != null && this.mob.isAlive()) search.accountFor(this.mob);
        return Breach.found(level, who.blockPosition(), this.home, search.where, search.falls, Set.of()).kind()
            == Breach.Kind.CLOSES;
    }

    boolean sheltered() {
        return switch (this.step2) {
            case BURROW, PILLAR, ON_PREP_PILLAR, CLIMBED_DOWN, BOX, IN_BOX, IN_BURROW, EXIT, DIGGING_OUT -> true;
            default -> false;
        };
    }

    private boolean stillRunInRoom(BoryaEntity who) {
        BlockState s = who.level().getBlockState(this.door);
        return s.getBlock() instanceof DoorBlock && ((Boolean)s.getValue(DoorBlock.OPEN) || who.position().distanceTo(Vec3.atBottomCenterOf(this.byDoor)) > 1.6);
    }

    private static boolean notPast(BoryaEntity who, BlockPos whereTo, List<Mob> angry2) {
        Vec3 a = who.position();
        Vec3 b = Vec3.atBottomCenterOf(whereTo);

        for (Mob m : angry2) {
            if (m.position().distanceTo(a) < 2.0) {
                if (b.subtract(a).normalize().dot(m.position().subtract(a).normalize()) > 0.5) {
                    return false;
                }
            } else if (toSegment(m.position(), a, b) < 2.0) {
                return false;
            }
        }

        return true;
    }

    private static double toSegment(Vec3 tr, Vec3 a, Vec3 b) {
        double dx = b.x - a.x;
        double dz = b.z - a.z;
        double length = dx * dx + dz * dz;
        double share2 = length < 1.0E-6 ? 0.0 : Mth.clamp(((tr.x - a.x) * dx + (tr.z - a.z) * dz) / length, 0.0, 1.0);
        return Math.hypot(tr.x - (a.x + dx * share2), tr.z - (a.z + dz * share2));
    }

    private void inRoom2(BoryaEntity who, BlockPos[] where, Mob inHome) {
        McFriend.LOGGER.info("Боря: злой в доме — прячусь в другой комнате, за дверью {}", where[0].toShortString());
        who.notCloses(this.door);
        this.door = where[0];
        this.byDoor = where[1];
        this.closes = false;
        this.onPrepStep(Foe.Step.IN_ROOM);
        this.tick2 = 0;
        who.withoutShovel(true);
        who.runsAway(true);
        who.eyes().release2();
        Remark.say2(who, Lines.FIGHT_IN_HOME, this, Enemies.aboutIt(inHome));
        if (who.position().distanceTo(Vec3.atBottomCenterOf(where[1])) <= 1.0) {
            if (this.go2(who)) {
                who.stop();
            }

            this.trip = -1;
        } else if (!this.sentOff2(who, where[1])) {
            this.fromHome(who, inHome, null, false);
        }
    }

    private void inRoom(BoryaEntity who) {
        BlockState s = who.level().getBlockState(this.door);
        Mob aim = who.enemy().aim(who);
        boolean OVERTOOK = aim != null && aim.distanceTo(who) < 2.0 && aim.hasLineOfSight(who);
        boolean onPrepPlace = who.position().distanceTo(Vec3.atBottomCenterOf(this.byDoor)) <= 1.6;
        boolean close = who.closesDoor();
        if (s.getBlock() instanceof DoorBlock
            && this.tick2 <= 200
            && (!OVERTOOK || (onPrepPlace ? (Boolean)s.getValue(DoorBlock.OPEN) : notPast(who, this.byDoor, List.of(aim))))
            && (!this.closes || close || !(Boolean)s.getValue(DoorBlock.OPEN))
            && (this.go2(who) || onPrepPlace || close)) {
            if (!close) {
                if (!(Boolean)s.getValue(DoorBlock.OPEN)) {
                    if (onPrepPlace) {
                        McFriend.LOGGER.info("Боря: спрятался за дверью {}", this.door.toShortString());
                        this.notLeftPlace.add(this.door);
                        this.offFromDoor(who);
                        this.inHome(who);
                    }
                } else if (onPrepPlace && !this.closes) {
                    if (this.go2(who)) {
                        who.stop();
                    }

                    who.closesDoor2(this.door, this.byDoor);
                    this.closes = true;
                }
            }
        } else {
            this.fromHome(who, who.enemy().inHome(who, this.home), aim, OVERTOOK);
        }
    }

    private boolean closesIf(BoryaEntity who) {
        if (this.closesDoor && !who.closesDoor() && who.level() instanceof ServerLevel world3) {
            if (this.searching == null) {
                if (world3.getGameTime() < this.floodIn) {
                    return false;
                }

                this.searching = new Foe.Search(who, this.notLeftPlace);
            }

            BlockPos[] found = this.search(who, world3);
            if (found == null) {
                return false;
            }

            this.door = found[0];
            this.byDoor = found[1];
            this.closes = false;
            this.onPrepStep(Foe.Step.DOOR);
            this.tick2 = 0;
            if (toDoor(who, found[0]) <= 1.6) {
                if (this.go2(who)) {
                    who.stop();
                }

                this.trip = -1;
            } else if (!this.sentOff2(who, found[1])) {
                McFriend.LOGGER.info("Боря: к двери не пройти — сижу дома как есть");
                this.notLeftPlace.add(found[0]);
                this.offFromDoor(who);
                this.inHome(who);
            }

            return true;
        } else {
            return false;
        }
    }

    private BlockPos[] search(BoryaEntity who, ServerLevel world3) {
        Foe.Search p = this.searching;
        long with = System.nanoTime();
        Breach.Result result = Breach.found(world3, who.blockPosition(), this.home, p.where, p.falls, p.past);
        p.ns = p.ns + (System.nanoTime() - with);
        p.cell2 = p.cell2 + result.cell2();
        p.flood++;
        if (result.kind() == Breach.Kind.DOOR) {
            p.door.add(result);
            p.past.add(result.door());
            if (p.door.size() < 4) {
                return null;
            }
        } else if (result.kind() == Breach.Kind.HOLE && p.door.isEmpty() && !this.hole2 && this.home.contains(who.blockPosition())) {
            this.hole2 = true;
            McFriend.LOGGER.info("Боря: дом дырявый — с улицы дойдут мимо дверей, двери не трогаю (заливка {} клеток)", p.cell2);
        }

        this.searching = null;
        this.floodIn = world3.getGameTime() + 10L;
        return this.choice(who, world3, p);
    }

    private BlockPos[] choice(BoryaEntity who, ServerLevel world3, Foe.Search p) {
        Breach.Result better = null;
        double nearest = Double.MAX_VALUE;

        for (Breach.Result d3 : p.door) {
            Vec3 middle = Vec3.atCenterOf(d3.door());
            double me = who.position().distanceTo(middle);
            if (!p.angry2.stream().anyMatch(m -> m.position().distanceTo(middle) < me)) {
                if (youBy(world3, d3.door())) {
                    if (!d3.door().equals(this.waitBy)) {
                        this.waitBy = d3.door();
                        McFriend.LOGGER.info("Боря: ты у двери {} — жду, пока отойдёшь", d3.door().toShortString());
                    }
                } else {
                    double far = who.distanceToSqr(Vec3.atBottomCenterOf(d3.fromInside()));
                    if (far < nearest) {
                        nearest = far;
                        better = d3;
                    }
                }
            }
        }

        if (better == null) {
            return null;
        }

        this.waitBy = null;
        McFriend.LOGGER
            .info(
                "Боря: с улицы дойдут через дверь {} — иду закрыть (дверей {}, заливок {} по тику, {} клеток, {} мс)",
                new Object[]{better.door().toShortString(), p.door.size(), p.flood, p.cell2, String.format(Locale.ROOT, "%.2f", p.ns / 1000000.0)}
            );
        return new BlockPos[]{better.door(), better.fromInside()};
    }

    private static boolean youBy(ServerLevel world3, BlockPos door) {
        Vec3 middle = Vec3.atBottomCenterOf(door);

        for (Player you : world3.players()) {
            if (EntitySelector.NO_SPECTATORS.test(you)
                && you.isAlive()
                && Math.abs(you.getY() - middle.y) < 2.0
                && you.position().subtract(middle).horizontalDistance() < 2.0) {
                return true;
            }
        }

        return false;
    }

    private void towardDoor(BoryaEntity who) {
        if (!this.dangerousHome(who)) {
            BlockState s = who.level().getBlockState(this.door);
            if (s.getBlock() instanceof DoorBlock && (Boolean)s.getValue(DoorBlock.OPEN)) {
                if (who.level() instanceof ServerLevel world3 && youBy(world3, this.door)) {
                    McFriend.LOGGER.info("Боря: ты у двери {} — жду, пока отойдёшь", this.door.toShortString());
                    this.waitBy = this.door;
                    this.offFromDoor(who);
                    this.inHome(who);
                } else if (this.tick2 <= 200 && (!this.closes || who.closesDoor())) {
                    if (!this.closes) {
                        this.lookOnPrep(who, who.enemy().nearest2(who, 32.0));
                        boolean byDoor = toDoor(who, this.door) <= 1.6;
                        if (!this.go2(who) || byDoor) {
                            if (!byDoor && toDoor(who, this.door) > 2.2) {
                                McFriend.LOGGER.info("Боря: до двери {} не дошёл — сижу дома как есть", this.door.toShortString());
                                this.notLeftPlace.add(this.door);
                                this.offFromDoor(who);
                                this.inHome(who);
                            } else {
                                if (this.go2(who)) {
                                    who.stop();
                                }

                                if (this.look != null) {
                                    Gaze.release2(who, this.look);
                                    this.look = null;
                                }

                                who.closesDoor2(this.door, this.byDoor);
                                this.closes = true;
                            }
                        }
                    }
                } else {
                    McFriend.LOGGER.info("Боря: дверь {} закрыть не вышло — сижу дома как есть", this.door.toShortString());
                    this.notLeftPlace.add(this.door);
                    this.offFromDoor(who);
                    this.inHome(who);
                }
            } else {
                McFriend.LOGGER.info("Боря: дверь {} закрыта — сижу дома", this.door.toShortString());
                this.offFromDoor(who);
                this.inHome(who);
            }
        }
    }

    private static double toDoor(BoryaEntity who, BlockPos door) {
        return who.position().subtract(Vec3.atBottomCenterOf(door)).horizontalDistance();
    }

    private void offFromDoor(BoryaEntity who) {
        who.notCloses(this.door);
        this.door = null;
        this.byDoor = null;
        this.closes = false;
        this.floodIn = 0L;
        this.searching = null;
    }

    private boolean inBurrow2(BoryaEntity who, ServerLevel world3, boolean say2) {
        if (this.burrowed2(who, world3, say2)) {
            return true;
        }

        McFriend.LOGGER.info("Боря: злой нацелился — спрятаться негде, бегу прочь");
        this.away(who);
        return false;
    }

    private boolean burrowed2(BoryaEntity who, ServerLevel world3, boolean say2) {
        Burrow burrow = Burrow.foundWithoutHome(who, world3);
        if (burrow == null) {
            return false;
        }

        McFriend.LOGGER.info("Боря: злой нацелился — прячусь: {}", burrow);
        if (say2) {
            Set<String> mark2 = new HashSet<>(Enemies.aboutIt(this.mob));
            mark2.addAll(sky(who));
            Remark.say2(who, Lines.FIGHT_BURROW, this, mark2);
        }

        this.burrow = burrow;
        this.burrowUnderGround = Where.underGround(world3, who.blockPosition());
        this.onPrepStep(Foe.Step.BURROW);
        this.tick2 = 0;
        this.fromBurrowForgets();
        who.withoutShovel(true);
        who.runsAway(true);
        who.eyes().release2();
        return true;
    }

    private void hid(BoryaEntity who, ServerLevel world3) {
        Mob aim = who.enemy().aim(who);
        if (aim != null && aim.distanceTo(who) < 2.0 && !this.burrow.layDown && !this.driven) {
            this.burrow = null;
            this.mob = aim;
            if (!this.onPrepPillar(who, world3, aim)) {
                McFriend.LOGGER.info("Боря: прятался — настиг, бегу");
                this.away(who);
            }
        } else {
            if (aim != null && this.driven && !this.burrow.layDown && aim.distanceTo(who) < 2.0 && this.pushed < 2 && world3.getGameTime() >= this.pushedIn) {
                this.pushed++;
                this.pushedIn = world3.getGameTime() + 12L;
                Bunker.pushOff(who, aim);
            }

            if (!this.burrow.tick(who, world3)) {
                McFriend.LOGGER.info("Боря: спрятаться не вышло — {}", this.burrow);
                this.burrow = null;
                this.burrowAgainIn = world3.getGameTime() + 100L;
                this.away(who);
            } else {
                if (this.burrow.layDown) {
                    this.lieDown(who);
                    if (this.burrow.step2 == Burrow.Step.LYING) {
                        if (this.burrow.niche()) {
                            this.burrow.faceSkinTowardExit(who);
                        }

                        this.atYouDat = player(who, 16.0) != null;
                        this.onPrepStep(Foe.Step.IN_BURROW);
                        this.tick2 = 0;
                        this.driven = false;
                        this.burrowed(who, world3);
                    }
                }
            }
        }
    }

    private void burrowed(BoryaEntity who, ServerLevel world3) {
        if (this.sayBurrowed && !this.burrowedWillSay) {
            this.sayBurrowed = false;
            this.burrowedWillSay = true;
            Player whomDat = world3.getNearestPlayer(who.getX(), who.getY(), who.getZ(), 512.0, who2 -> who2.isAlive());
            if (whomDat != null) {
                whomDat.displayClientMessage(
                    Component.translatable(
                        who.burrowStands() ? "mcfriend.box.hid" : "mcfriend.burrow.hid", new Object[]{who.getBlockX(), who.getBlockY(), who.getBlockZ()}
                    ),
                    false
                );
            }
        }
    }

    private boolean inBox(BoryaEntity who, ServerLevel world3, Mob offFrom, boolean say2) {
        Bunker box = Bunker.around(who, world3, offFrom);
        if (box == null) {
            return false;
        }

        if (offFrom != null && offFrom.distanceTo(who) < 1.5) {
            if (this.onPrepPillar(who, world3, offFrom)) {
                return true;
            }

            if (!this.driven) {
                return false;
            }

            if (this.pushed < 2 && world3.getGameTime() >= this.pushedIn) {
                this.pushed++;
                this.pushedIn = world3.getGameTime() + 12L;
                Bunker.pushOff(who, offFrom);
            }
        }

        McFriend.LOGGER
            .info(
                "Боря: {} в {} бл — окапываюсь в {}",
                new Object[]{
                    offFrom != null ? offFrom.getType().getDescription().getString() : "злых нет",
                    offFrom != null ? String.format(Locale.ROOT, "%.1f", offFrom.distanceTo(who)) : "-",
                    box.lower.toShortString()
                }
            );
        if (say2) {
            Remark.say2(who, Lines.FIGHT_BOX, this, offFrom != null ? Enemies.aboutIt(offFrom) : Set.of());
        }

        box.pushed = this.pushed;
        this.box = box;
        this.burrowUnderGround = Where.underGround(world3, who.blockPosition());
        this.burrow = null;
        this.mob = offFrom;
        this.sayBurrowed = true;
        this.onPrepStep(Foe.Step.BOX);
        this.tick2 = 0;
        if (this.go2(who)) {
            who.stop();
        }

        who.runsAway(false);
        who.withoutShovel(false);
        who.eyes().release2();
        box.hold(who);
        return true;
    }

    private void buildingBox(BoryaEntity who, ServerLevel world3) {
        if (this.box.ready()) {
            McFriend.LOGGER.info("Боря: окопался — {} блоков, {}", this.box.setDown.size(), this.box.lower.toShortString());
            List<BlockPos> breaks2 = new ArrayList<>(who.burrowOpens());
            breaks2.addAll(this.box.whatBreaks(who, world3));
            who.burrowOpens(breaks2);
            who.burrowStands(true);
            this.box = null;
            this.driven = false;
            this.onPrepStep(Foe.Step.IN_BOX);
            this.tick2 = 0;
            this.fromBurrowForgets();
            this.burrowed(who, world3);
        } else if (this.box.onPrepPlace(who) && this.box.building3(who, world3)) {
            if (this.box.wait2()) {
                Mob aim = who.enemy().aim(who);
                if (aim != null && who.hasLineOfSight(aim)) {
                    Gaze.eye3(who, aim);
                }
            }
        } else {
            McFriend.LOGGER.info("Боря: коробка не вышла — поставил {}", this.box.setDown.size());
            this.pushed = this.box.pushed;
            this.box = null;
            Mob aim = who.enemy().aim(who);
            if (aim == null || !this.onPrepPillar(who, world3, aim)) {
                this.away(who);
            }
        }
    }

    private static boolean angryByBox(BoryaEntity who) {
        return who.enemy().reaches(who, 16.0);
    }

    private boolean pierced(BoryaEntity who, ServerLevel world3) {
        if (who.tickCount % 10 == 0 && this.hole(who, world3)) {
            Mob offFrom = who.enemy().aim(who);
            McFriend.LOGGER.info("Боря: коробку пробили");
            if (this.inBox(who, world3, offFrom, false)) {
                return true;
            }

            who.burrowOpens(List.of());
            Mob who2 = offFrom != null ? offFrom : this.mob;
            if (who2 != null && who2.isAlive()) {
                this.run(who, who2, null);
            } else {
                this.escaped(who);
            }

            return true;
        } else {
            return false;
        }
    }

    private boolean hole(BoryaEntity who, ServerLevel world3) {
        for (BlockPos where : who.burrowOpens()) {
            if (world3.getBlockState(where).isAir()) {
                return true;
            }
        }

        return false;
    }

    private boolean onPrepPillar(BoryaEntity who, ServerLevel world3, Mob offFrom) {
        Pillar pillar2 = offFrom instanceof Zombie ? Pillar.under(who, world3, offFrom) : null;
        if (pillar2 == null) {
            return false;
        }

        McFriend.LOGGER
            .info(
                "Боря: {} в {} бл — ставлю столб в {} блока",
                new Object[]{offFrom.getType().getDescription().getString(), String.format(Locale.ROOT, "%.1f", offFrom.distanceTo(who)), pillar2.height}
            );
        this.pillar2 = pillar2;
        this.onPrepStep(Foe.Step.PILLAR);
        this.tick2 = 0;
        if (this.go2(who)) {
            who.stop();
        }

        who.runsAway(false);
        pillar2.hold(who);
        return true;
    }

    private void buildingPillar(BoryaEntity who, ServerLevel world3) {
        if (this.pillar2.ready()) {
            McFriend.LOGGER.info("Боря: на столбе — сижу, пока не уйдёт");
            if (!this.pillar2.willSay) {
                this.pillar2.willSay = true;
                Remark.say2(who, Lines.FIGHT_ON_PREP_PILLAR, this, Enemies.aboutIt(this.mob));
            }

            this.onPrepStep(Foe.Step.ON_PREP_PILLAR);
            this.tick2 = 0;
        } else if (this.pillar2.onPrepPillar2(who) && this.pillar2.building3(who, world3)) {
            Mob down = who.enemy().aim(who);
            if (down != null) {
                this.mob = down;
                Gaze.eye3(who, down);
            }
        } else {
            McFriend.LOGGER.info("Боря: столб не вышел — бегу");
            this.pillar2 = null;
            this.away(who);
        }
    }

    private void onPrepPillar2(BoryaEntity who, ServerLevel world3) {
        Mob tookOut2 = Wood.tookOut2(who);
        if (this.pillar2.onPrepPillar2(who) && tookOut2 == null) {
            this.pillar2.hold(who);
            Mob down = who.enemy().aim(who);
            if (down != null) {
                this.mob = down;
                Gaze.eye3(who, down);
            } else {
                if (quietNearby(who) && !angryPillar(who)) {
                    McFriend.LOGGER.info("Боря: ушёл — слезаю, разбирая столб");
                    this.onPrepStep(Foe.Step.CLIMBED_DOWN);
                    this.tick2 = 0;
                }
            }
        } else {
            McFriend.LOGGER.info("Боря: со столба — {}", tookOut2 != null ? "достаёт " + tookOut2.getType().getDescription().getString() : "сбили");
            this.pillar2 = null;
            Mob offFrom = tookOut2 != null ? tookOut2 : who.enemy().aim(who);
            if (offFrom != null) {
                this.run(who, offFrom, null);
            } else {
                this.escaped(who);
            }
        }
    }

    private static boolean angryPillar(BoryaEntity who) {
        for (Mob m : who.enemy().angry2()) {
            if (m.isAlive() && Math.hypot(m.getX() - who.getX(), m.getZ() - who.getZ()) <= 4.0) {
                return true;
            }
        }

        return false;
    }

    private void climbedDown(BoryaEntity who, ServerLevel world3) {
        if (who.enemy().aim(who) != null) {
            McFriend.LOGGER.info("Боря: слезал — снова нацелился, наверх");
            this.onPrepStep(Foe.Step.PILLAR);
        } else {
            if (this.pillar2.takesApart(who, world3)) {
                McFriend.LOGGER.info("Боря: слез, столб разобрал");
                this.pillar2 = null;
                this.escaped(who);
            }
        }
    }

    private void lieDown(BoryaEntity who) {
        if (who.burrowStands() || (this.burrow != null ? this.burrow.niche() : Burrow.inGrowth(who))) {
            this.lying2 = false;
            if (who.hasPose(Pose.SLEEPING)) {
                who.setPose(Pose.STANDING);
            }

            Vec3 stands = who.getDeltaMovement();
            who.setDeltaMovement(0.0, stands.y, 0.0);
        } else {
            this.lying2 = true;
            who.runsAway(false);
            if (!who.hasPose(Pose.SLEEPING)) {
                who.setPose(Pose.SLEEPING);
            }

            Vec3 v = who.getDeltaMovement();
            who.setDeltaMovement(0.0, v.y, 0.0);
        }
    }

    private void afraid(BoryaEntity who) {
        if (!this.lying2) {
            who.crouch(true);
        }

        who.inspects2();
        if (who.tickCount - this.inBurrowWas > 40) {
            McFriend.LOGGER.info("Боря: в норе — {}, голова по сторонам, лицо страх", this.lying2 ? "лёжа" : "присел");
        }

        this.inBurrowWas = who.tickCount;
        if (who.tickCount >= this.sidesInBurrowTo || this.sidesInBurrowTo - who.tickCount > 120) {
            float corner2 = 20.0F + who.getRandom().nextFloat() * 40.0F;
            this.sidesInBurrow = this.sidesInBurrow > 0.0F ? -corner2 : corner2;
            float tilt = who.getRandom().nextFloat() < 0.3F ? -(5.0F + who.getRandom().nextFloat() * 15.0F) : 0.0F;
            this.sidesInBurrowTo = who.tickCount + 40 + who.getRandom().nextInt(61);
            Vec3 whereTo = who.getEyePosition().add(Vec3.directionFromRotation(tilt, who.yBodyRot + this.sidesInBurrow).scale(8.0));
            who.eyes().look2(whereTo, false);
            who.eyes().antic(16, (this.sidesInBurrowTo - who.tickCount) / 20.0F + 0.5F);
        }
    }

    private boolean nightsForBurrow(ServerLevel world3) {
        return world3.isNight() && world3.getDifficulty() != Difficulty.PEACEFUL && !this.burrowUnderGround;
    }

    private void inBurrow(BoryaEntity who, ServerLevel world3) {
        this.lieDown(who);
        this.afraid(who);
        boolean inBox = who.burrowStands();
        if (!inBox || !this.pierced(who, world3)) {
            if (inBox || !this.fromDig(who, world3)) {
                boolean quiet = this.tick2 >= 10 && quietByBurrow(who) && (!inBox || !angryByBox(who) && this.tick2 >= 100);
                boolean unreached = !quiet && this.tick2 >= UNREACHED_IN_BURROW && !who.enemy().reaches(who, 16.0);
                if (unreached) {
                    quiet = true;
                }

                this.shoutedFromBurrow(who, quiet);
                boolean inNiche = !inBox && (this.burrow != null ? this.burrow.niche() : Burrow.inGrowth(who));
                if ((inBox || inNiche) && AngryInMine.fromBoxUp(who, world3, quiet)) {
                    who.burrowOpens(List.of());
                    this.box = null;
                    this.burrow = null;
                    this.lying2 = false;
                    who.setPose(Pose.STANDING);
                    this.ended(who);
                } else if (!this.nightsForBurrow(world3) || who.inPathHome() && !who.wounded()) {
                    if (inBox ? quiet : quiet && (unreached || who.enemy().quiet() >= 200L || player(who, 4.0) != null)) {
                        if (unreached) {
                            McFriend.LOGGER.info("Боря: в норе {} с — злые рядом, но до меня не достают, вылезаю", this.tick2 / 20);
                        }

                        this.onPrepStep(Foe.Step.EXIT);
                        this.tick2 = 0;
                    }
                } else if ("провожу".equals(who.answerConduct())) {
                    who.answerConduct("");
                    this.atOnceNowGo = true;
                    this.onPrepStep(Foe.Step.DIGGING_OUT);
                    this.tick2 = 0;
                } else {
                    if (player(who, 4.0) != null && !who.refusalConduct() && quiet) {
                        this.onPrepStep(Foe.Step.DIGGING_OUT);
                        this.tick2 = 0;
                    }
                }
            }
        }
    }

    private static Set<BlockPos> homeNearby(BoryaEntity who, ServerLevel world3) {
        HomeMemory.Home home = who.home().home();
        return home != null && world3.isLoaded(BlockPos.containing(home.x(), home.lower(), home.z())) ? Burrow.placeHome(who, world3, 100.0) : Set.of();
    }

    private static boolean quietNearby(BoryaEntity who) {
        Enemies enemy = who.enemy();
        return enemy.aim(who) == null && enemy.nearest2(who, 16.0) == null && enemy.quiet() >= 100L;
    }

    private static boolean quietByBurrow(BoryaEntity who) {
        Player you = player(who, 7.0);
        return you != null ? who.enemy().byBurrow(who, you).isEmpty() : quietNearby(who);
    }

    private boolean fromDig(BoryaEntity who, ServerLevel world3) {
        Player you = player(who, 8.0);
        if (you != null && who.tickCount % 5 == 0) {
            List<BlockPos> entrance = who.burrowEntrance().isEmpty() ? who.burrowOpens() : who.burrowEntrance();
            if (entrance.stream().noneMatch(where -> world3.getBlockState(where).isAir())) {
                return false;
            } else {
                McFriend.LOGGER.info("Боря: ты меня откопал");
                List<Mob> angry2 = who.enemy().byBurrow(who, you);
                if (!angry2.isEmpty() && Burrow.inGrowth(who)) {
                    who.burrowOpens(List.of());
                    this.lying2 = false;
                    who.setPose(Pose.STANDING);
                    this.run(who, angry2.get(0), null);
                    return true;
                } else {
                    this.onPrepStep(this.nightsForBurrow(world3) && !who.refusalConduct() ? Foe.Step.DIGGING_OUT : Foe.Step.EXIT);
                    this.tick2 = 0;
                    return true;
                }
            }
        } else {
            return false;
        }
    }

    private void climbedOutTowardYou(BoryaEntity who, ServerLevel world3, Player you) {
        McFriend.LOGGER.info("Боря: вылез к тебе{}", this.atYouDat ? ", зарылся при тебе" : "");
        if (world3.getGameTime() - this.shoutedThereIn < 100L || !Remark.say2(who, Lines.FIGHT_CLIMBED_OUT, this, this.youArrivedHe())) {
            who.eyes().antic(9, 1.0F);
        }

        BlockPos place3 = Spots.near(who.level(), Spots.of(who.level()), you.blockPosition(), 1, 4, 4, 3, you.blockPosition(), who.getBbHeight());
        if (place3 != null && !place3.equals(who.blockPosition())) {
            this.onPrepStep(Foe.Step.LEFT_PLACE_TOWARD_YOU_DAT);
            this.tick2 = 0;
            who.hurry(true);
            if (!this.sentOff2(who, place3)) {
                this.ended(who);
            }
        } else {
            this.ended(who);
        }
    }

    private Set<String> youArrivedHe() {
        return this.atYouDat ? Set.of() : Set.of("ты пришёл");
    }

    private void leftPlaceTowardYou(BoryaEntity who) {
        if (!this.runIf(who)) {
            if (!this.go2(who) || this.tick2 > 100) {
                this.ended(who);
            }
        }
    }

    private void shoutedFromBurrow(BoryaEntity who, boolean quiet) {
        Player you = player(who, 16.0);
        double far = you == null ? Double.MAX_VALUE : you.distanceTo(who);
        long now2 = who.level().getGameTime();
        if (far <= 4.0) {
            this.towardBurrowAlongSteppedTo = true;
        }

        if (far <= 7.0) {
            this.towardBurrowWent = true;
            if (this.nearestWith < 0L) {
                this.nearestWith = now2;
            }

            if (quiet && !this.shoutedThere && far > 4.0 && now2 - this.nearestWith >= 40L) {
                this.shoutedThere = true;
                this.shoutedThereIn = now2;
                McFriend.LOGGER.info("Боря: из норы тебе — «я тут»");
                Remark.say2(who, Lines.FIGHT_I_THERE, this, this.youArrivedHe());
            } else if (!quiet && !this.shoutedHeThere && this.tick2 >= 10) {
                this.shoutedHeThere = true;
                int angry = who.enemy().byBurrow(who, you).size();
                McFriend.LOGGER.info("Боря: из норы тебе — «он ещё тут», злых {}", angry);
                Remark.say2(who, Lines.FIGHT_HE_THERE, this, Set.of(angry > 1 ? "много злых" : "один злой"));
            }
        } else {
            this.nearestWith = -1L;
            if (far > 10.0 && this.towardBurrowWent) {
                if (!this.towardBurrowAlongSteppedTo) {
                    McFriend.LOGGER.info("Боря: из норы тебе — «не уходи»");
                    Remark.say2(who, Lines.FIGHT_NOT_LEAVE, this);
                }

                this.fromBurrowForgets();
            }
        }
    }

    private void fromBurrowForgets() {
        this.towardBurrowWent = false;
        this.towardBurrowAlongSteppedTo = false;
        this.shoutedThere = false;
        this.shoutedHeThere = false;
        this.nearestWith = -1L;
    }

    private boolean homeSelf2(BoryaEntity who, ServerLevel world3) {
        Set<BlockPos> place2 = homeNearby(who, world3);
        BlockPos place3 = Burrow.middleHome(place2);
        if (place3 == null) {
            return false;
        }

        this.home = place2;
        this.selfHome = true;
        this.mob = null;
        this.onPrepStep(Foe.Step.HOME2);
        this.tick2 = 0;
        this.roomChoice = false;
        who.withoutShovel(true);
        who.hurry(true);
        who.caughtUp(true);
        who.eyes().release2();
        if (this.sentOff2(who, place3)) {
            return true;
        }

        this.selfHome = false;
        this.freely(who);
        return false;
    }

    private void exit(BoryaEntity who, ServerLevel world3) {
        if (who.burrowStands() && who.enemy().aim(who) != null && this.inBox(who, world3, who.enemy().aim(who), false)) {
            McFriend.LOGGER.info("Боря: выходил из коробки — снова нацелился, закрываюсь");
        } else if (!Burrow.opens2(who, world3, this)) {
            this.lieDown(who);
        } else {
            this.lying2 = false;
            who.setPose(Pose.STANDING);
            Player you = player(who, 7.0);
            if (you != null && !youBrawl(you)) {
                List<Mob> angry2 = who.enemy().byBurrow(who, you);
                if (!angry2.isEmpty()) {
                    this.run(who, angry2.get(0), null);
                } else {
                    this.climbedOutTowardYou(who, world3, you);
                }
            } else {
                this.escaped(who);
            }
        }
    }

    private void away(BoryaEntity who) {
        Mob arrow2 = who.enemy().arrow2(who);
        BlockPos sheltered2 = arrow2 != null ? sheltered2(who, arrow2) : null;
        if (sheltered2 != null) {
            McFriend.LOGGER.info("Боря: стреляют — в укрытие {}", sheltered2.toShortString());
            Remark.say2(who, Lines.FIGHT_ARROW, this);
            this.mob = arrow2;
            this.onPrepStep(Foe.Step.SHELTERED);
            this.tick2 = 0;
            this.calmWith = -1L;
            who.withoutShovel(true);
            who.runsAway(true);
            this.sentOff2(who, sheltered2);
        } else {
            Mob offFrom = this.mob != null && this.mob.isAlive() ? this.mob : who.enemy().aim(who);
            if (offFrom == null) {
                this.ended(who);
            } else {
                this.mob = offFrom;
                this.onPrepStep(Foe.Step.AWAY);
                this.tick2 = 0;
                BlockPos goals2 = awayOffFrom(who, offFrom, 14.0, this.awayShift);
                who.withoutShovel(true);
                who.runsAway(true);
                this.awayIn = who.level().getGameTime();
                if (goals2 != null) {
                    this.driven = false;
                    this.lookOnPrep(who, null);
                    this.sentOff2(who, goals2);
                } else {
                    this.nowhere(who);
                }
            }
        }
    }

    private void nowhere(BoryaEntity who) {
        ServerLevel world3 = (ServerLevel)who.level();
        boolean wasThere = this.driven;
        this.driven = true;
        this.whereTo = null;
        if (!this.inBox(who, world3, this.mob != null && this.mob.isAlive() ? this.mob : who.enemy().aim(who), false)) {
            if (world3.getGameTime() >= this.burrowAgainIn && this.burrowed2(who, world3, false)) {
                this.sayBurrowed = true;
            } else {
                who.runsAway(false);
                if (!wasThere) {
                    McFriend.LOGGER.info("Боря: бежать прочь некуда, зарыться негде — стою, гляжу на него");
                }
            }
        }
    }

    private void byRun(BoryaEntity who) {
        long now2 = who.level().getGameTime();
        Mob aim = who.enemy().aim(who);
        if (aim != null || who.wounded() && who.enemy().nearest2(who, 16.0) != null) {
            this.calmWith = -1L;
            if (aim == null
                || !who.onGround()
                || !(aim.distanceTo(who) >= 8.0)
                || !this.inBox(who, (ServerLevel)who.level(), aim, true) && !this.onPrepPillar(who, (ServerLevel)who.level(), aim)) {
                boolean go2 = this.go2(who);
                boolean thinks = go2 && who.getRoute().isEmpty();
                if (go2 && !thinks) {
                    this.awayShift = 0;
                }

                Mob angry = aim != null ? aim : who.enemy().nearest2(who, 16.0);
                boolean close = angry != null && angry.distanceTo(who) < 4.0;
                if (!go2 && !this.driven && close && this.whereTo != null && who.position().distanceTo(Vec3.atBottomCenterOf(this.whereTo)) > 1.6) {
                    this.nowhere(who);
                    if (this.step2 != Foe.Step.AWAY) {
                        return;
                    }
                }

                if (this.driven && close) {
                    if (now2 - this.awayIn >= 20L) {
                        this.awayIn = now2;
                        this.nowhere(who);
                        if (this.step2 != Foe.Step.AWAY) {
                            return;
                        }
                    }

                    if (who.hasLineOfSight(angry)) {
                        Gaze.eye3(who, angry);
                        this.look = angry;
                    }
                } else {
                    if (!go2 && now2 - this.awayIn >= 20L || thinks && now2 - this.awayIn >= Math.min(80, 10 << this.awayShift)) {
                        if (thinks) {
                            this.awayShift = (this.awayShift + 1) % AWAY_FAN.length;
                        }

                        this.mob = aim != null ? aim : this.mob;
                        this.away(who);
                    }
                }
            }
        } else {
            if (this.calmWith < 0L) {
                this.calmWith = now2;
            }

            if (now2 - this.calmWith >= calm(who)) {
                this.escaped(who);
            }
        }
    }

    private boolean thunder(BoryaEntity who, ServerLevel world3) {
        long now2 = world3.getGameTime();
        Ears.Sound BLAST = who.ears().found(now2, z2 -> z2.thisName(GameEvent.EXPLODE));
        if (BLAST == null) {
            return false;
        }

        boolean familiar = BLAST.who2() instanceof Creeper && who.enemy().remembers(BLAST.who2().getUUID());
        if (familiar && !Boom.dangerousNearby(who) && !this.claims(who)) {
            McFriend.LOGGER.info("Боря: рванул крипер, больше никого — гляну, где рванул ({})", this.step2.label);
            Player you = player(who, 16.0);
            if (you != null) {
                who.afterBrawl(you);
            } else {
                who.blewPast();
            }

            who.enemy().forgetsBrawl();
            this.ended(who);
            return true;
        } else {
            who.ears().take2(now2, z2 -> z2 == BLAST);
            McFriend.LOGGER.info("Боря: грохнуло в бою — вздрогнул ({})", this.step2.label);
            Boom.flinchBorya(who, BLAST.where());
            return false;
        }
    }

    private boolean shieldOffFromCreeper(BoryaEntity who) {
        Mob creeper = who.enemy().hisses(who, 6.0);
        if (creeper != null && !(creeper instanceof Creeper toward && Fight.willManage(who, toward)) && Gear.canShield(who) && who.gear().tookOutShield(who)) {
            if (this.go2(who)) {
                who.stop();
            }

            Fear.body(who, creeper);
            who.eyes().look2(creeper);
            who.liftsShield();
            return true;
        } else {
            who.lowerItShield();
            return false;
        }
    }

    private void offFromCreeper(BoryaEntity who, Mob creeper) {
        McFriend.LOGGER.info("Боря: крипер шипит в {} бл — прочь", String.format(Locale.ROOT, "%.1f", creeper.distanceTo(who)));
        this.onPrepStep(Foe.Step.OFF_FROM_CREEPER);
        this.mob = creeper;
        this.tick2 = 0;
        Remark.say2(who, Lines.FIGHT_CREEPER, this);
        who.withoutShovel(true);
        who.runsAway(true);
        who.eyes().release2();
        this.offFromCreeperFeet(who, creeper);
    }

    private void offFromCreeperFeet(BoryaEntity who, Mob creeper) {
        BlockPos goals2 = awayOffFrom(who, creeper, 11.0, 0);
        if (goals2 != null) {
            this.sentOff2(who, goals2);
        }
    }

    private void offFromCreeper(BoryaEntity who) {
        Mob creeper = this.mob;
        boolean far = creeper == null || !creeper.isAlive() || creeper.distanceTo(who) >= 8.0;
        if (!far && Enemies.hisses(creeper) && this.tick2 <= 120) {
            if (!this.go2(who) && this.maySend(who)) {
                this.offFromCreeperFeet(who, creeper);
            }
        } else {
            Mob aim = who.enemy().aim(who);
            if (aim != null && aim != creeper) {
                this.run(who, aim, null);
            } else if (creeper != null && creeper.isAlive() && Threat.onPrepWhomGen(creeper) == who && !far) {
                this.run(who, creeper, null);
            } else {
                this.escaped(who);
            }
        }
    }

    static Mob summoner(BoryaEntity who) {
        Mob nearest2 = null;
        double nearest = Double.MAX_VALUE;

        for (Evoker m : who.level()
            .getEntitiesOfClass(Evoker.class, who.getBoundingBox().inflate(22.0), mX -> mX.isAlive() && mX.getTarget() != null)) {
            double d3 = m.distanceTo(who);
            if (d3 <= 22.0 && d3 < nearest && !Fight.willTake(who, m)) {
                nearest2 = m;
                nearest = d3;
            }
        }

        return nearest2;
    }

    private void offFromSummoner(BoryaEntity who, Mob m) {
        if (this.step2 != Foe.Step.OFF_FROM_SUMMONER) {
            this.offFromSummonerFar = 26.0;
            this.offFromSummonerHit = who.getLastHurtByMobTimestamp();
            McFriend.LOGGER.info("Боря: вызыватель в {} бл — отхожу от клыков", String.format(Locale.ROOT, "%.1f", m.distanceTo(who)));
        }

        this.onPrepStep(Foe.Step.OFF_FROM_SUMMONER);
        this.mob = m;
        this.tick2 = 0;
        who.runsAway(true);
        who.eyes().release2();
        this.offFromSummonerFeet(who, m);
    }

    private void offFromSummonerFeet(BoryaEntity who, Mob m) {
        double more = Math.max(4.0, this.offFromSummonerFar - m.distanceTo(who) + 2.0);
        BlockPos goals2 = awayOffFrom(who, m, more, 0);
        if (goals2 != null) {
            this.sentOff2(who, goals2);
        }
    }

    private void leavingOffFromSummoner(BoryaEntity who) {
        Enemies enemy = who.enemy();
        Mob creeper = enemy.hisses(who, 8.0);
        if (creeper != null) {
            this.offFromCreeper(who, creeper);
        } else {
            Mob other = summoner(who);
            if (other != null) {
                this.mob = other;
            }

            if (!(
                this.mob instanceof Evoker summoner
                    && summoner.isAlive()
                    && summoner.level() == who.level()
                    && !(summoner.distanceTo(who) > 48.0)
                    && (summoner.getTarget() != null || !(summoner.distanceTo(who) > 22.0))
            )) {
                McFriend.LOGGER.info("Боря: вызывателя не стало — дальше как было");
                who.runsAway(false);
                this.ended(who);
            } else if (who.getLastHurtByMobTimestamp() != this.offFromSummonerHit && who.getLastHurtByMob() instanceof Evoker) {
                this.offFromSummonerHit = who.getLastHurtByMobTimestamp();
                this.offFromSummonerFar = Math.min(42.0, this.offFromSummonerFar + 8.0);
                McFriend.LOGGER.info("Боря: клыки задели и тут — отхожу дальше, на {} бл", (int)this.offFromSummonerFar);
                who.runsAway(true);
                this.offFromSummonerFeet(who, summoner);
            } else if (summoner.distanceTo(who) >= this.offFromSummonerFar - 2.0) {
                if (this.go2(who)) {
                    who.stop();
                }

                who.runsAway(false);
                who.eyes().look2(summoner);
            } else {
                if (!this.go2(who) && this.maySend(who)) {
                    who.runsAway(true);
                    this.offFromSummonerFeet(who, summoner);
                }
            }
        }
    }

    static BlockPos awayOffFrom(BoryaEntity who, Mob offFrom, double far, int shift) {
        double dx = who.getX() - offFrom.getX();
        double dz = who.getZ() - offFrom.getZ();
        double corner2 = Math.hypot(dx, dz) < 0.01 ? who.getRandom().nextDouble() * Math.PI * 2.0 : Math.atan2(dz, dx);

        for (double howMany : new double[]{far, far * 0.7}) {
            for (int i = shift; i < AWAY_FAN.length; i++) {
                double whereTo = corner2 + AWAY_FAN[i];
                int x = Mth.floor(who.getX() + Math.cos(whereTo) * howMany);
                int z = Mth.floor(who.getZ() + Math.sin(whereTo) * howMany);
                BlockPos cell = Spots.ground(who.level(), x, z, who.getBlockY(), 8, 8, who.getBbHeight());
                if (cell != null && Vec3.atBottomCenterOf(cell).distanceTo(offFrom.position()) >= howMany - 1.0) {
                    return cell;
                }
            }
        }

        return null;
    }

    private static BlockPos sheltered2(BoryaEntity who, Mob arrow2) {
        BlockPos better = null;
        double nearest = Double.MAX_VALUE;
        Vec3 eye2 = arrow2.getEyePosition();

        for (int dx = -10; dx <= 10; dx++) {
            for (int dz = -10; dz <= 10; dz++) {
                double far = dx * dx + dz * dz;
                if (!(far > 100.0) && !(far >= nearest)) {
                    BlockPos cell = Spots.ground(who.level(), who.getBlockX() + dx, who.getBlockZ() + dz, who.getBlockY(), 3, 3, who.getBbHeight());
                    if (cell != null && !(Vec3.atBottomCenterOf(cell).distanceTo(arrow2.position()) < 4.0)) {
                        Vec3 lower = Vec3.atBottomCenterOf(cell);
                        if (closes2(who, eye2, lower.add(0.0, who.getEyeHeight(), 0.0), arrow2)
                            && closes2(who, eye2, lower.add(0.0, who.getBbHeight() * 0.5, 0.0), arrow2)) {
                            nearest = far;
                            better = cell;
                        }
                    }
                }
            }
        }

        return better;
    }

    private static boolean closes2(BoryaEntity who, Vec3 offFrom, Vec3 to, Mob arrow2) {
        return who.level().clip(new ClipContext(offFrom, to, Block.COLLIDER, Fluid.NONE, arrow2)).getType()
            != net.minecraft.world.phys.HitResult.Type.MISS;
    }

    private void inSheltered(BoryaEntity who) {
        long now2 = who.level().getGameTime();
        Mob arrow2 = who.enemy().arrow2(who);
        Mob aim = who.enemy().aim(who);
        if (aim != null && aim.distanceTo(who) < 3.0) {
            this.mob = aim;
            this.away(who);
        } else if (arrow2 == null && aim == null) {
            if (this.calmWith < 0L) {
                this.calmWith = now2;
            }

            if (now2 - this.calmWith >= calm(who)) {
                this.escaped(who);
            }
        } else {
            this.calmWith = -1L;
            if (arrow2 != null && !this.go2(who) && this.tick2 % 20 == 0) {
                BlockPos other = sheltered2(who, arrow2);
                if (other != null && !other.equals(this.whereTo)) {
                    who.runsAway(true);
                    this.sentOff2(who, other);
                }
            }

            if (!this.go2(who)) {
                who.runsAway(false);
                this.lookOnPrep(who, arrow2 != null ? arrow2 : aim);
            }
        }
    }

    private void diggingOut(BoryaEntity who, ServerLevel world3) {
        if (!Burrow.opens2(who, world3, this)) {
            this.lieDown(who);
        } else {
            this.lying2 = false;
            who.setPose(Pose.STANDING);
            if (this.atOnceNowGo) {
                this.atOnceNowGo = false;
                who.conduct(BoryaEntity.SeeOff.CONDUCT);
                McFriend.LOGGER.info("Боря: позвал колесом у норы — выкопался, идём");
                Remark.say2(who, Lines.FIGHT_I_WILL_GO, this);
                this.conductBegan(who);
                this.conduct2(who);
            } else {
                Player nearby = player(who, 7.0);
                if (who.switched("ходить за мной") && nearby != null) {
                    this.climbedOutTowardYou(who, world3, nearby);
                } else if (toHome(who) <= homeSelf && this.homeSelf2(who, world3)) {
                    McFriend.LOGGER.info("Боря: ночью в норе — ты пришёл, дом близко, бегу домой сам");
                    Remark.say2(who, Lines.FIGHT_FROM_BURROW_HOME, this);
                } else {
                    who.conduct(BoryaEntity.SeeOff.ASKED);
                    this.onPrepStep(Foe.Step.ASKED);
                    this.tick2 = 0;
                    McFriend.LOGGER.info("Боря: ночью в норе — ты пришёл, выкопался, прошу {}", who.home().home() != null ? "проводить" : "с тобой");
                    if (!who.throwName() || !Remark.say2(who, Lines.FIGHT_THROW2, this)) {
                        Remark.say2(who, who.home().home() != null ? Lines.FIGHT_CONDUCT : Lines.FIGHT_WITH_BY_YOU, this);
                    }
                }
            }
        }
    }

    private void asked3(BoryaEntity who, ServerLevel world3) {
        if (this.runIf(who)) {
            this.askedAgain = true;
        } else if (!world3.isNight() || !nobodyWiggle(world3)) {
            Player you = player(who, 24.0);
            if (world3.isNight() && you != null) {
                Gaze.eye3(who, you);
                String answer = who.answerConduct();
                if ("провожу".equals(answer)) {
                    who.conduct(BoryaEntity.SeeOff.CONDUCT);
                    McFriend.LOGGER.info("Боря: «Провожу» — идём домой");
                    Remark.say2(who, Lines.FIGHT_I_WILL_GO, this);
                    this.conductBegan(who);
                    this.conduct2(who);
                } else if ("не_провожу".equals(answer)) {
                    who.conduct(BoryaEntity.SeeOff.NO);
                    who.refusalConduct(true);
                    McFriend.LOGGER.info("Боря: «Нет» — зарываюсь обратно до утра");
                    Remark.say2(who, Lines.FIGHT_NOT_CONDUCT, this);
                    this.inBurrow2(who, world3, false);
                }
            } else {
                who.conduct(BoryaEntity.SeeOff.NO);
                if (world3.isNight()) {
                    McFriend.LOGGER.info("Боря: ты ушёл, не ответив — зарываюсь обратно");
                    this.inBurrow2(who, world3, false);
                } else {
                    this.ended(who);
                }
            }
        }
    }

    public static boolean inBurrow(BoryaEntity who) {
        return who.tasks().current() instanceof Foe task2 && (task2.step2 == Foe.Step.IN_BURROW || task2.step2 == Foe.Step.IN_BOX);
    }

    private void conductBegan(BoryaEntity who) {
        this.toHomeAtFirst = toHome(who);
        this.notThereToWillSay = false;
        this.conductWith = who.level().getGameTime();
    }

    private static double toHome(BoryaEntity who) {
        HomeMemory.Home home = who.home().home();
        return home == null ? Double.MAX_VALUE : Math.hypot(who.getX() - home.x(), who.getZ() - home.z());
    }

    private static boolean homeWhole(HomeMemory.Home home) {
        return home != null && (home.chance() > 0.0 || home.spendsNight());
    }

    private void refreshHome(BoryaEntity who, ServerLevel world3) {
        HomeMemory.Home d3 = who.home().home();
        if (d3 != this.homeConduct) {
            boolean wasThereEmpty = this.home.isEmpty();
            this.homeConduct = d3;
            this.home = homeWhole(d3) ? Burrow.placeHome(who, world3, Double.MAX_VALUE) : Set.of();
            if (wasThereEmpty && !this.home.isEmpty()) {
                this.toHomeAtFirst = toHome(who);
                this.notThereToWillSay = false;
                McFriend.LOGGER.info("Боря: провожаешь — дом появился, мест {}", this.home.size());
            } else if (!wasThereEmpty && this.home.isEmpty()) {
                McFriend.LOGGER.info("Боря: провожаешь — дома больше нет, иду с тобой дальше");
            }
        }
    }

    private boolean homeStands(BoryaEntity who, ServerLevel world3) {
        if (player(who, 64.0) instanceof ServerPlayer you) {
            who.home().check(who, you);
        }

        this.refreshHome(who, world3);
        return !this.home.isEmpty();
    }

    private void conduct2(BoryaEntity who) {
        ServerLevel world3 = (ServerLevel)who.level();
        this.homeConduct = who.home().home();
        this.home = homeWhole(this.homeConduct) ? Burrow.placeHome(who, world3, Double.MAX_VALUE) : Set.of();
        this.onPrepStep(Foe.Step.CONDUCT);
        this.tick2 = 0;
        this.whereTo = null;
        this.conductWas = null;
        this.conductWent = null;
        if (this.toHomeAtFirst < 0.0) {
            this.conductBegan(who);
        }

        this.freely(who);
    }

    private void conduct(BoryaEntity who, ServerLevel world3) {
        if (!this.runIf(who)) {
            if (Sleep.youLayDown(world3, who)) {
                this.conductEnded(who);
                McFriend.LOGGER.info("Боря: провожал — ты лёг, ложусь и я");
                who.throwName(false);
                this.ended(who);
            } else {
                this.refreshHome(who, world3);
                if (this.home.contains(who.blockPosition()) && this.homeStands(who, world3) && this.home.contains(who.blockPosition())) {
                    this.conductEnded(who);
                    McFriend.LOGGER.info("Боря: проводил — дома");
                    who.throwName(false);
                    Remark.say2(who, Lines.FIGHT_STEPPED_TO, this);
                    this.ended(who);
                } else if (!world3.isNight()) {
                    this.conductEnded(who);
                    McFriend.LOGGER.info("Боря: провожал — утро, дальше сам");
                    who.throwName(false);
                    Remark.say2(who, Lines.FIGHT_MORNING, this, sky(who));
                    this.ended(who);
                } else if (!nobodyWiggle(world3)) {
                    Player you = player(who, 64.0);
                    if (you == null || you.distanceTo(who) > 24.0) {
                        this.conductEnded(who);
                        McFriend.LOGGER.info("Боря: провожал — ты ушёл, не успел; зарываюсь");
                        Player far = world3.getNearestPlayer(who.getX(), who.getY(), who.getZ(), 512.0, EntitySelector.NO_SPECTATORS);
                        if (far != null) {
                            far.displayClientMessage(
                                Component.translatable("mcfriend.escort.lost", new Object[]{who.getBlockX(), who.getBlockY(), who.getBlockZ()}), false
                            );
                            who.throwName(far.isAlive());
                        }

                        this.inBurrow2(who, world3, false);
                    } else if (!this.home.isEmpty() && toHome(who) <= homeSelfConduct && quietNearby(who) && this.homeStands(who, world3) && this.homeSelf2(who, world3)) {
                        this.conductEnded(who);
                        McFriend.LOGGER.info("Боря: провожал — дом рядом, дальше сам");
                        Remark.say2(who, Lines.FIGHT_FAR_SELF, this);
                    } else {
                        if (!this.notThereToWillSay && !this.home.isEmpty() && toHome(who) >= this.toHomeAtFirst + 16.0) {
                            this.notThereToWillSay = true;
                            McFriend.LOGGER.info("Боря: провожаешь не к дому — спрашиваю");
                            Remark.say2(who, Lines.FIGHT_NOT_THERE_TO, this);
                        }

                        if (who.level().getGameTime() - this.conductWith >= 600L) {
                            Remark.say2(who, Lines.FIGHT_ALONG_ROAD, this, sky(who));
                        }

                        Enemies enemy = who.enemy();
                        Mob newName = enemy.newName(who);
                        if (newName != null) {
                            enemy.noticed(newName);
                            flinch(who, newName);
                            if (!Buildings.noticed(who, newName, this)) {
                                Remark.say2(who, Lines.FIGHT_NOTICED, this, noticedMark(who, newName));
                            }
                        }

                        Mob offFromWhomGen = backsAway2(who);
                        if (offFromWhomGen != null) {
                            McFriend.LOGGER.info("Боря: провожаешь — злой рядом, пячусь, как без проводов");
                            this.backsAway2(who, offFromWhomGen);
                        } else {
                            if (who.isInWater() && !Tiredness.tired(who)) {
                                who.swimmingTo(who.level().getGameTime() + 40L);
                            }

                            if (this.tick2 % 5 == 0 && (this.maySend(who) || this.go2(who))) {
                                long now2 = who.level().getGameTime();
                                Vec3 youNow = you.position();
                                boolean stand = true;
                                if (this.conductWas != null && now2 > this.conductWasIn) {
                                    double went = Math.hypot(youNow.x - this.conductWas.x, youNow.z - this.conductWas.z);
                                    if (went / (now2 - this.conductWasIn) >= 0.04) {
                                        stand = false;
                                        this.conductWent = new Vec3(youNow.x - this.conductWas.x, 0.0, youNow.z - this.conductWas.z);
                                    }
                                }

                                this.conductWas = youNow;
                                this.conductWasIn = now2;
                                if (!stand || !(who.distanceTo(you) <= 3.0)) {
                                    BlockPos place3 = nearbyWithYou(who, you, 2.0, stand ? null : this.conductWent);
                                    if (place3 != null) {
                                        boolean droveOff = this.whereTo == null || place3.distSqr(this.whereTo) > 2.25;
                                        boolean gettingUp = !this.go2(who) && who.position().distanceTo(Vec3.atBottomCenterOf(place3)) > 1.2;
                                        if ((droveOff || gettingUp) && this.maySend(who)) {
                                            who.hurry(true);
                                            who.caughtUp(you.isSprinting() || who.distanceTo(you) > 6.0);
                                            who.eyes().release2();
                                            this.sentOff2(who, place3);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private static Set<String> sky(BoryaEntity who) {
        Set<String> mark2 = new HashSet<>();
        if (!who.level().isRaining() && !who.level().isThundering()) {
            mark2.add("ясно");
        }

        mark2.add(who.level().canSeeSky(BlockPos.containing(who.getEyePosition())) ? "не под крышей" : "под крышей");
        return mark2;
    }

    private static Set<String> noticedMark(BoryaEntity who, Mob m) {
        Set<String> mark2 = new HashSet<>(Enemies.aboutIt(m));
        if (toHome(who) <= 24.0) {
            mark2.add("у дома");
        }

        mark2.add(Confidence.toneToBrawl(who, m));
        return mark2;
    }

    private void conductEnded(BoryaEntity who) {
        who.conduct(BoryaEntity.SeeOff.NO);
        this.toHomeAtFirst = -1.0;
        this.notThereToWillSay = false;
    }

    private static BlockPos nearbyWithYou(BoryaEntity who, Player you, double fromTheSide) {
        Vec3 gaze = you.getViewVector(1.0F);
        if (Math.hypot(gaze.x, gaze.z) < 0.01) {
            gaze = new Vec3(who.getX() - you.getX(), 0.0, who.getZ() - you.getZ());
        }

        return nearbyWithYou(who, you, fromTheSide, gaze);
    }

    private static BlockPos nearbyWithYou(BoryaEntity who, Player you, double fromTheSide, Vec3 move2) {
        double inX = move2 == null ? 0.0 : move2.x;
        double inZ = move2 == null ? 0.0 : move2.z;
        double length = Math.hypot(inX, inZ);
        double bX;
        double bZ;
        if (length < 0.01) {
            double toHim = Math.max(0.01, Math.hypot(who.getX() - you.getX(), who.getZ() - you.getZ()));
            bX = (who.getX() - you.getX()) / toHim;
            bZ = (who.getZ() - you.getZ()) / toHim;
        } else {
            bX = -inZ / length;
            bZ = inX / length;
            if (bX * (who.getX() - you.getX()) + bZ * (who.getZ() - you.getZ()) < 0.0) {
                bX = -bX;
                bZ = -bZ;
            }
        }

        int x = Mth.floor(you.getX() + bX * fromTheSide);
        int z = Mth.floor(you.getZ() + bZ * fromTheSide);
        BlockPos shoulder = Spots.ground(who.level(), x, z, you.getBlockY(), 3, 3, who.getBbHeight());
        if (shoulder != null) {
            return shoulder;
        }

        BlockPos nearby = Spots.near(who.level(), Spots.of(who.level()), you.blockPosition(), 2, 4, 4, 3, who.blockPosition(), who.getBbHeight());
        if (nearby != null) {
            return nearby;
        }

        BlockPos feet = you.blockPosition();

        for (BlockPos water : List.of(feet, feet.below())) {
            if (Terrain.wet(who.level().getBlockState(water))) {
                BlockPos top = water;

                while (Terrain.wet(who.level().getBlockState(top.above()))) {
                    top = top.above();
                }

                return top;
            }
        }

        return null;
    }

    private void escaped(BoryaEntity who) {
        McFriend.LOGGER.info("Боря: опасность кончилась ({})", this.step2.label);
        Player you = player(who, 16.0);
        if (you != null && youBrawl(you)) {
            who.afterBrawl(you);
            who.enemy().forgetsBrawl();
        } else if (!Remark.say2(who, Lines.FIGHT_ESCAPED, this)) {
            who.eyes().antic(9, 1.0F);
        }

        this.ended(who);
    }

    static boolean youBrawl(Player you) {
        return you.getLastHurtMob() instanceof Enemy && you.tickCount - you.getLastHurtMobTimestamp() <= 100;
    }

    private static boolean nobodyWiggle(ServerLevel world3) {
        return world3.getServer().getPlayerList().getPlayerCount() == 0;
    }

    static Player player(BoryaEntity who, double far) {
        return who.mine().youUnreachable()
            ? null
            : who.level().getNearestPlayer(who.getX(), who.getY(), who.getZ(), far, who2 -> EntitySelector.NO_SPECTATORS.test(who2) && who2.isAlive());
    }

    static boolean nearbyWithYou(BoryaEntity who) {
        return player(who, 8.0) != null;
    }

    private static final class Search {
        final List<Mob> angry2 = new ArrayList<>();
        final List<BlockPos> where = new ArrayList<>();
        final Set<BlockPos> past;
        final List<Breach.Result> door = new ArrayList<>();
        int falls = 3;
        int flood;
        int cell2;
        long ns;

        Search(BoryaEntity who, Set<BlockPos> notLeftPlace) {
            this.past = new HashSet<>(notLeftPlace);

            for (Mob m : who.enemy().angry2()) {
                if (m.isAlive() && who.enemy().know(m)) {
                    this.angry2.add(m);
                    this.where.add(m.blockPosition());
                    this.falls = Math.max(this.falls, m.getMaxFallDistance());
                }
            }
        }

        void accountFor(Mob m) {
            if (!this.angry2.contains(m)) {
                this.angry2.add(m);
                this.where.add(m.blockPosition());
                this.falls = Math.max(this.falls, m.getMaxFallDistance());
            }
        }
    }

    enum Step {
        LOOK("заметил злого"),
        LOOKED_AROUND("оглянулся на звук"),
        BACKS_AWAY("пятится от злого"),
        TOWARD_YOU_DAT("бежит к тебе"),
        BEHIND_BACK_N("у тебя за спиной"),
        HOME2("бежит домой"),
        HOME("прячется дома"),
        DOOR("закрывает дверь"),
        IN_ROOM("прячется в другой комнате"),
        BURROW("прячется в нору"),
        PILLAR("лезет на столб"),
        ON_PREP_PILLAR("сидит на столбе"),
        CLIMBED_DOWN("слезает со столба"),
        BOX("окапывается"),
        IN_BOX("сидит в коробке"),
        IN_BURROW("сидит в норе"),
        EXIT("выходит из норы"),
        AWAY("убегает"),
        OFF_FROM_CREEPER("убегает от крипера"),
        SHELTERED("прячется от стрел"),
        DIGGING_OUT("выкапывается к тебе"),
        LEFT_PLACE_TOWARD_YOU_DAT("вылез, идёт к тебе"),
        ASKED("просит проводить до дома"),
        CONDUCT("идёт домой с тобой"),
        OFF_FROM_SUMMONER("отходит от вызывателя"),
        NO("");

        final String label;

        Step(String label) {
            this.label = label;
        }
    }
}
