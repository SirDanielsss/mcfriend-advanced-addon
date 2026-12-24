/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.minecraft.world.event.GameEvent;
import net.minecraft.text.TranslatableText;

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
import net.donila.friend.task.Boom;
import net.donila.friend.task.Breach;
import net.donila.friend.task.Bunker;
import net.donila.friend.task.Burrow;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Faint;
import net.donila.friend.task.Fallen;
import net.donila.friend.task.Fear;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Pillar;
import net.donila.friend.task.Sights;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Task;
import net.donila.friend.task.Threat;
import net.donila.friend.task.Wood;
import net.donila.friend.task.AngryInMine;
import net.donila.friend.task.Underground;
import net.donila.friend.task.Buildings;
import net.donila.friend.task.HimselfIntoMine;
import net.donila.friend.task.Gear;
import net.donila.friend.task.Confidence;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.TransparentBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.EvokerEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Property;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import java.util.Random;
import net.minecraft.world.BlockView;
import net.minecraft.world.Difficulty;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

public final class Foe
implements Task {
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
    private static final Set<Step> LISTEN_ON_PREP_RUN = EnumSet.of(Step.TOWARD_YOU_DAT, Step.BEHIND_BACK_N, Step.HOME2, Step.BURROW, Step.AWAY);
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
    private Step step2 = Step.NO;
    private static final Set<Step> HID = EnumSet.of(Step.BACKS_AWAY, new Step[]{Step.TOWARD_YOU_DAT, Step.BEHIND_BACK_N, Step.HOME2, Step.HOME, Step.DOOR, Step.IN_ROOM, Step.BURROW, Step.PILLAR, Step.ON_PREP_PILLAR, Step.BOX, Step.IN_BOX, Step.IN_BURROW, Step.AWAY, Step.OFF_FROM_CREEPER, Step.SHELTERED, Step.OFF_FROM_SUMMONER});
    private MobEntity mob;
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
    private MobEntity look;
    private PlayerEntity behindWhom;
    private Set<BlockPos> home = Set.of();
    private boolean closesDoor;
    private ArrayDeque<BlockPos[]> room2;
    private Search roomSearching;
    private BlockPos door;
    private BlockPos byDoor;
    private boolean closes;
    private final Set<BlockPos> notLeftPlace = new HashSet<BlockPos>();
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
    private Vec3d homeWhereTo;
    private long homeTo;
    private Vec3d youWas;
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
    private Search searching;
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
    private Vec3d conductWas;
    private long conductWasIn;
    private Vec3d conductWent;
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
        return this.step2 == Step.CONDUCT;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static boolean lying(BoryaEntity who) {
        Task task = who.tasks().current();
        if (!(task instanceof Foe)) return false;
        Foe task2 = (Foe)task;
        if (!task2.lying2) return false;
        return true;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static boolean sidHome(BoryaEntity who) {
        Task task = who.tasks().current();
        if (!(task instanceof Foe)) return false;
        Foe task2 = (Foe)task;
        if (task2.step2 != Step.HOME) return false;
        return true;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static PlayerEntity hidBehind(BoryaEntity who) {
        Task task = who.tasks().current();
        if (!(task instanceof Foe)) return null;
        Foe task2 = (Foe)task;
        if (task2.step2 != Step.BEHIND_BACK_N) return null;
        PlayerEntity playerEntity = task2.behindWhom;
        return playerEntity;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static boolean runTowardYou(BoryaEntity who) {
        Task task = who.tasks().current();
        if (!(task instanceof Foe)) return false;
        Foe task2 = (Foe)task;
        if (task2.step2 != Step.TOWARD_YOU_DAT) return false;
        return true;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    static boolean behindBackN(BoryaEntity who) {
        Task task = who.tasks().current();
        if (!(task instanceof Foe)) return false;
        Foe task2 = (Foe)task;
        if (task2.step2 != Step.BEHIND_BACK_N) return false;
        return true;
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
        if (!(who.getEntityWorld() instanceof ServerWorld) || !who.isAlive() || who.perished() || who.isSleeping()) {
            return false;
        }
        if (!who.burrowOpens().isEmpty() && !who.faintSaved()) {
            return true;
        }
        if (who.conduct() != BoryaEntity.SeeOff.NO) {
            return true;
        }
        if (this.pillar2 != null && this.pillar2.onPrepPillar2(who)) {
            return true;
        }
        if (this.box != null && this.box.onPrepPlace(who)) {
            return true;
        }
        Enemies enemy = who.enemy();
        if (who.inPathHome()) {
            return enemy.hisses(who, 8.0) != null || Foe.summoner(who) != null || who.wounded() && enemy.nearest2(who, 16.0) != null;
        }
        if (enemy.hisses(who, 8.0) != null || Foe.summoner(who) != null || Foe.runOffFrom(who) != null || who.wounded() && enemy.nearest2(who, 16.0) != null) {
            return true;
        }
        if (Follow.onPrepMove(who)) {
            return false;
        }
        return enemy.newName(who) != null || enemy.heard(who) != null && !Underground.listenSelf(who) && !HimselfIntoMine.listenSelf(who) || Foe.backsAway2(who) != null;
    }

    private static MobEntity runOffFrom(BoryaEntity who) {
        Enemies enemy = who.enemy();
        MobEntity arrow2 = enemy.arrow2(who);
        if (arrow2 != null && !AngryInMine.behindWall(who, arrow2)) {
            return arrow2;
        }
        MobEntity integrationThreat = IntegrationWorld.retreatFrom(who);
        if (integrationThreat != null) return integrationThreat;
        MobEntity aim = enemy.aim(who);
        if (aim != null && ((double)aim.distanceTo((Entity)who) <= 10.0 || who.hurtTime > 0 || Foe.nearbyWithYou(who)) && !Fight.willTake(who, aim) && !AngryInMine.behindWall(who, aim)) {
            return aim;
        }
        return null;
    }

    public static boolean nearbyDangerous(BoryaEntity who) {
        Enemies enemy = who.enemy();
        return who.tasks().current() instanceof Foe || enemy.aim(who) != null || enemy.nearest2(who, 16.0) != null;
    }

    public static Set<String> toneRefusal(BoryaEntity who) {
        Enemies enemy = who.enemy();
        MobEntity m = enemy.aim(who);
        return Set.of(Confidence.toneToBrawl(who, m != null ? m : enemy.nearest2(who, 16.0)));
    }

    @Override
    public void begin(BoryaEntity who) {
        MobEntity nearby;
        this.reset();
        if (who.getEntityWorld().getTime() - this.wentIn > 200L) {
            this.burrowedWillSay = false;
        }
        if (this.box != null) {
            if (this.box.onPrepPlace(who)) {
                this.mob = who.enemy().aim(who);
                this.sayBurrowed = true;
                this.onPrepStep(Step.BOX);
                return;
            }
            McFriend.LOGGER.info("Боря: сбили с места — коробку бросаю");
            this.box = null;
        }
        if (!who.burrowOpens().isEmpty()) {
            McFriend.LOGGER.info("Боря: перезашли — сижу в норе дальше");
            this.lieDown(who);
            this.onPrepStep(who.burrowStands() ? Step.IN_BOX : Step.IN_BURROW);
            return;
        }
        if (this.pillar2 != null) {
            if (this.pillar2.onPrepPillar2(who)) {
                this.mob = who.enemy().aim(who);
                this.onPrepStep(this.pillar2.ready() ? Step.ON_PREP_PILLAR : Step.PILLAR);
                return;
            }
            McFriend.LOGGER.info("Боря: сбили со столба — бросаю его");
            this.pillar2 = null;
        }
        if (this.hitHome != null && this.afterHitHome(who)) {
            return;
        }
        if (who.conduct() == BoryaEntity.SeeOff.ASKED) {
            this.onPrepStep(Step.ASKED);
            if (this.askedAgain) {
                this.askedAgain = false;
                McFriend.LOGGER.info("Боря: опасность кончилась — прошу снова");
                Remark.say2(who, who.home().home() != null ? Lines.FIGHT_CONDUCT_AGAIN : Lines.FIGHT_WITH_BY_YOU_AGAIN, this);
            }
            return;
        }
        if (who.conduct() == BoryaEntity.SeeOff.CONDUCT) {
            this.conduct2(who);
            return;
        }
        Enemies enemy = who.enemy();
        MobEntity creeper = enemy.hisses(who, 8.0);
        if (creeper != null) {
            this.offFromCreeper(who, creeper);
            return;
        }
        MobEntity summoner = Foe.summoner(who);
        if (summoner != null) {
            enemy.noticed(summoner);
            this.offFromSummoner(who, summoner);
            return;
        }
        MobEntity aim = Foe.runOffFrom(who);
        if (aim != null) {
            if (!enemy.noticed2(aim) && !Foe.atOnceNow(who, aim)) {
                if (enemy.saw2(aim)) {
                    this.noticed(who, aim);
                } else {
                    this.lookedAround2(who, aim);
                }
                return;
            }
            enemy.noticed(aim);
            this.run(who, aim, null);
            return;
        }
        MobEntity mobEntity = nearby = who.wounded() ? enemy.nearest2(who, 16.0) : null;
        if (nearby != null) {
            enemy.noticed(nearby);
            this.run(who, nearby, Lines.FIGHT_WOUNDED);
            return;
        }
        MobEntity newName = enemy.newName(who);
        if (newName != null) {
            this.noticed(who, newName);
            return;
        }
        MobEntity heard = enemy.heard(who);
        if (heard != null) {
            this.lookedAround2(who, heard);
            return;
        }
        MobEntity offFrom = Foe.backsAway2(who);
        if (offFrom != null) {
            this.backsAway2(who, offFrom);
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        MobEntity creeper;
        World world;
        if (this.step2 == Step.NO || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        this.wentIn = world3.getTime();
        if (this.thunder(who, world3)) {
            return;
        }
        ++this.tick2;
        if (HID.contains(this.step2)) {
            who.eyes().fight(16);
        }
        if (this.shieldOffFromCreeper(who)) {
            return;
        }
        if (LISTEN_ON_PREP_RUN.contains(this.step2) && (creeper = who.enemy().hisses(who, 8.0)) != null) {
            who.sneaks(false);
            this.offFromCreeper(who, creeper);
            return;
        }
        who.runOffFromAngry(this.run2(who));
        this.lookedAroundOnPrepRun(who);
        who.closesBehindSelf(this.step2 == Step.HOME2 || this.step2 == Step.IN_ROOM);
        switch (this.step2.ordinal()) {
            case 0: {
                this.look(who);
                break;
            }
            case 1: {
                this.lookedAround(who);
                break;
            }
            case 2: {
                this.backsAway(who);
                break;
            }
            case 3: 
            case 4: {
                this.byYouDat(who);
                break;
            }
            case 5: {
                this.runHome(who);
                break;
            }
            case 6: {
                this.home2(who);
                break;
            }
            case 7: {
                this.towardDoor(who);
                break;
            }
            case 8: {
                this.inRoom(who);
                break;
            }
            case 9: {
                this.hid(who, world3);
                break;
            }
            case 10: {
                this.buildingPillar(who, world3);
                break;
            }
            case 11: {
                this.onPrepPillar2(who, world3);
                break;
            }
            case 12: {
                this.climbedDown(who, world3);
                break;
            }
            case 13: {
                this.buildingBox(who, world3);
                break;
            }
            case 14: 
            case 15: {
                this.inBurrow(who, world3);
                break;
            }
            case 16: {
                this.exit(who, world3);
                break;
            }
            case 18: {
                this.offFromCreeper(who);
                break;
            }
            case 19: {
                this.inSheltered(who);
                break;
            }
            case 20: {
                this.diggingOut(who, world3);
                break;
            }
            case 21: {
                this.leftPlaceTowardYou(who);
                break;
            }
            case 22: {
                this.asked3(who, world3);
                break;
            }
            case 23: {
                this.conduct(who, world3);
                break;
            }
            case 17: {
                this.byRun(who);
                break;
            }
            case 24: {
                this.leavingOffFromSummoner(who);
                break;
            }
        }
    }

    @Override
    public void end(BoryaEntity who) {
        Object object;
        Task who2 = who.tasks().pushesOut();
        who.lowerItShield();
        who.closesBehindSelf(false);
        who.runOffFromAngry(false);
        who.notCloses(this.door);
        who.swimming(false);
        who.building3(false);
        who.buildingIfNo(false);
        this.acrossPrep = null;
        if (who.hurtTime > 0 && who.getAttacker() instanceof MobEntity) {
            boolean run2;
            boolean bl = run2 = this.step2 == Step.IN_ROOM && this.stillRunInRoom(who);
            if (run2 || this.step2 == Step.HOME || this.step2 == Step.DOOR || this.step2 == Step.IN_ROOM) {
                BlockPos[] blockPosArray;
                if (run2) {
                    BlockPos[] blockPosArray2 = new BlockPos[2];
                    blockPosArray2[0] = this.door;
                    blockPosArray = blockPosArray2;
                    blockPosArray2[1] = this.byDoor;
                } else {
                    blockPosArray = null;
                }
                this.towardRoom = blockPosArray;
                this.hitHome = this.home;
                this.towardRoomTick = this.tick2;
                this.hitHomeIn = who.getEntityWorld().getTime();
            }
        }
        if (this.go2(who)) {
            who.stop();
        }
        this.freely(who);
        if (who.ordered()) {
            who.conduct(BoryaEntity.SeeOff.NO);
        }
        if (!(who2 instanceof Faint) && !who.burrowOpens().isEmpty() && (object = who.getEntityWorld()) instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)object;
            for (BlockPos where : who.burrowOpens()) {
                world3.breakBlock(where, true, (Entity)who);
                who.underBack(where);
            }
            who.burrowOpens(List.of());
        }
        if (this.lying2) {
            this.lying2 = false;
            if (!(who2 instanceof Faint) && !(who2 instanceof Fallen)) {
                who.setPose(EntityPose.STANDING);
            }
        }
        this.reset();
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.step2 == Step.NO;
    }

    private void reset() {
        this.onPrepStep(Step.NO);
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
        this.onPrepStep(Step.NO);
        this.burrowedWillSay = false;
        this.driven = false;
    }

    private boolean go2(BoryaEntity who) {
        return this.trip >= 0 && who.trip() == this.trip;
    }

    private boolean sentOff2(BoryaEntity who, BlockPos goals2) {
        this.whereTo = goals2;
        this.sentOffIn = who.getEntityWorld().getTime();
        boolean swimming = this.step2 == Step.CONDUCT && !Tiredness.tired(who);
        who.swimming(swimming);
        if (swimming) {
            who.swimmingTo(who.getEntityWorld().getTime() + 40L);
        }
        who.building3(false);
        who.buildingIfNo(this.step2 == Step.TOWARD_YOU_DAT || this.step2 == Step.BEHIND_BACK_N);
        if (who.WalkTo(goals2)) {
            this.trip = who.trip();
            return true;
        }
        this.trip = -1;
        ++this.notSteppedTo;
        return false;
    }

    private boolean maySend(BoryaEntity who) {
        return who.getEntityWorld().getTime() - this.sentOffIn >= 20L;
    }

    private void noticed(BoryaEntity who, MobEntity m) {
        who.enemy().noticed(m);
        this.onPrepStep(Step.LOOK);
        this.mob = m;
        this.tick2 = 0;
        this.arrived = -1;
        who.eyes().look2((Entity)m);
        who.enemy().guards2(m);
        Foe.flinch(who, m);
        this.willSay = false;
        this.sayNoticed = true;
        McFriend.LOGGER.info("Боря: заметил злого — {} в {} бл", m.getType().getName().getString(), String.format(Locale.ROOT, "%.1f", Float.valueOf(m.distanceTo((Entity)who))));
    }

    private void sayHowArrived(BoryaEntity who) {
        if (!this.sayNoticed || this.mob == null || !this.mob.isAlive() || !Foe.turns(who, this.mob) && this.tick2 < 15) {
            return;
        }
        this.sayNoticed = false;
        boolean bl = Buildings.noticed(who, this.mob, this) || (Underground.inDark(who, this.mob) ? Underground.inDarkWillSay(who, this.mob, this) : Remark.say2(who, Lines.FIGHT_NOTICED, this, Foe.noticedMark(who, this.mob))) ? true : (this.willSay = false);
        if (this.willSay) {
            who.underGround().willSayAboutIt(this.mob);
        }
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static boolean lookOnPrepAngry(BoryaEntity who) {
        Task task = who.tasks().current();
        if (!(task instanceof Foe)) return false;
        Foe task2 = (Foe)task;
        if (task2.step2 == Step.LOOK) return true;
        if (task2.step2 != Step.LOOKED_AROUND) return false;
        return true;
    }

    private void look(BoryaEntity who) {
        this.jerk(who);
        this.sayHowArrived(who);
        if (this.watchedUntil(who) && this.runIf(who)) {
            return;
        }
        if (this.mob == null || !this.mob.isAlive()) {
            this.ended(who);
            return;
        }
        Gaze.eye3(who, (Entity)this.mob);
        if (this.tick2 == 12 && !this.willSay) {
            if (who.eyes().anticNow() == 15) {
                who.eyes().extend(15, 1.0f);
            } else {
                who.eyes().antic(15, 1.0f);
            }
        }
        if (this.tick2 < 30) {
            return;
        }
        MobEntity offFrom = Foe.backsAway2(who);
        if (offFrom != null) {
            this.backsAway2(who, offFrom);
        } else {
            this.ended(who);
        }
    }

    private void lookedAround2(BoryaEntity who, MobEntity m) {
        who.enemy().lookedAround2(m);
        this.onPrepStep(Step.LOOKED_AROUND);
        this.mob = m;
        this.tick2 = 0;
        this.arrived = -1;
        boolean nearest = (double)m.distanceTo((Entity)who) <= 8.0;
        who.eyes().look2(new Vec3d(m.getX(), m.getEyeY(), m.getZ()), false);
        if (nearest) {
            Foe.flinch(who, m);
            this.jerk(who);
        }
        McFriend.LOGGER.info("Боря: услышал злого — {}, оборачиваюсь{}", m.getType().getName().getString(), (nearest ? " рывком" : ""));
    }

    private void jerk(BoryaEntity who) {
        MobEntity m = this.mob;
        if (m != null && m.isAlive() && (double)m.distanceTo((Entity)who) <= 8.0 && !Foe.turns(who, m)) {
            who.eyes().flinch(new Vec3d(m.getX(), m.getEyeY(), m.getZ()), 2);
        }
    }

    private void lookedAround(BoryaEntity who) {
        this.jerk(who);
        if (this.watchedUntil(who) && this.runIf(who)) {
            return;
        }
        Enemies enemy = who.enemy();
        MobEntity newName = enemy.newName(who);
        if (newName != null) {
            this.noticed(who, newName);
            return;
        }
        if (this.tick2 >= 30 || this.mob == null || !this.mob.isAlive()) {
            MobEntity offFrom = Foe.backsAway2(who);
            if (offFrom != null) {
                this.backsAway2(who, offFrom);
            } else {
                this.ended(who);
            }
        }
    }

    static Vec3d noticedOnPrepRun(BoryaEntity who, Object whose) {
        Enemies enemy = who.enemy();
        MobEntity newName = enemy.newName(who);
        if (newName != null) {
            boolean willSay;
            enemy.noticed(newName);
            Foe.flinch(who, newName);
            willSay = Buildings.noticed(who, newName, whose) || (Underground.inDark(who, newName) ? Underground.inDarkWillSay(who, newName, whose) : Remark.say2(who, Lines.FIGHT_NOTICED, whose, Foe.noticedMark(who, newName)));
            if (willSay) {
                who.underGround().willSayAboutIt(newName);
            }
            McFriend.LOGGER.info("Боря: заметил злого на бегу — {} в {} бл{}", new Object[]{newName.getType().getName().getString(), String.format(Locale.ROOT, "%.1f", Float.valueOf(newName.distanceTo((Entity)who))), willSay ? ", сказал" : ""});
            return new Vec3d(newName.getX(), newName.getEyeY(), newName.getZ());
        }
        MobEntity heard = enemy.heard(who);
        if (heard == null) {
            return null;
        }
        enemy.lookedAround2(heard);
        if ((double)heard.distanceTo((Entity)who) <= 8.0) {
            Foe.flinch(who, heard);
        }
        McFriend.LOGGER.info("Боря: услышал злого на бегу — {}", heard.getType().getName().getString());
        return new Vec3d(heard.getX(), heard.getEyeY(), heard.getZ());
    }

    private static MobEntity backsAway2(BoryaEntity who) {
        MobEntity m;
        Enemies enemy = who.enemy();
        MobEntity mobEntity = m = Foe.nearbyWithYou(who) ? null : enemy.approach2(who, 20.0);
        if (m == null && (m = enemy.nearest2(who, 10.0)) != null && Threat.onPrepWhomGen(m) == who) {
            m = null;
        }
        return m == null || enemy.sides(m) || Foe.notBacksAway(who, m) || AngryInMine.behindWall(who, m) ? null : m;
    }

    private static boolean notBacksAway(BoryaEntity who, MobEntity m) {
        return Threat.onPrepWhomGen(m) == null && !Enemies.notHostileNow(m) && "уверенный".equals(Confidence.toneToBrawl(who, m));
    }

    private void backsAway2(BoryaEntity who, MobEntity m) {
        this.onPrepStep(Step.BACKS_AWAY);
        this.mob = m;
        this.tick2 = 0;
        if (this.go2(who)) {
            who.stop();
        }
        who.sneaks(true);
        who.eyes().look2((Entity)m);
    }

    private void backsAway(BoryaEntity who) {
        boolean grip2;
        if (this.runIf(who)) {
            return;
        }
        Enemies enemy = who.enemy();
        MobEntity m = this.mob;
        boolean you = Foe.nearbyWithYou(who);
        boolean bl = grip2 = m == null || !m.isAlive() || (double)m.distanceTo((Entity)who) > 10.0 && (you || !enemy.approach2(m) || !((double)m.distanceTo((Entity)who) <= 22.0));
        if (!grip2 && this.tick2 <= 200 && Fear.stepBack(who, (Entity)m)) {
            return;
        }
        who.sneaks(false);
        if (!grip2) {
            if (Threat.onPrepWhomGen(m) == who) {
                McFriend.LOGGER.info("Боря: пятиться {} — бегу", (this.tick2 > 200 ? "долго" : "некуда"));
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

    private boolean watchedUntil(BoryaEntity who) {
        return this.watchedUntil(who, 0);
    }

    private boolean watchedUntil(BoryaEntity who, int ahead) {
        boolean turnedTowardNear;
        int tick2 = this.tick2 + ahead;
        Enemies enemy = who.enemy();
        MobEntity aim = enemy.aim(who);
        MobEntity close = enemy.nearest2(who, 8.0);
        boolean bl = turnedTowardNear = this.mob != null && this.mob.isAlive() && (double)this.mob.distanceTo((Entity)who) <= 8.0 && Foe.turns(who, this.mob) && !Sights.sawParts2((Entity)who, (Entity)this.mob);
        if (tick2 >= 30 || enemy.hisses(who, 8.0) != null || close != null && Foe.turns(who, close) || turnedTowardNear || aim != null && Foe.atOnceNow(who, aim)) {
            return true;
        }
        if (this.arrived < 0 && this.mob != null && enemy.saw2(this.mob) && Foe.turns(who, this.mob)) {
            this.arrived = tick2;
        }
        return this.arrived >= 0 && tick2 - this.arrived >= 6;
    }

    static boolean mayInBrawl(BoryaEntity who, MobEntity m) {
        if (Foe.atOnceNow(who, m)) {
            return true;
        }
        Task task = who.tasks().current();
        if (task instanceof Foe) {
            Foe task2 = (Foe)task;
            return task2.step2 != Step.LOOK && task2.step2 != Step.LOOKED_AROUND || task2.watchedUntil(who, 1);
        }
        return who.enemy().noticed2(m);
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static boolean hitNotKnocksOff(BoryaEntity who) {
        Fight brawl;
        Task task = who.tasks().current();
        if (task instanceof Fight && (brawl = (Fight)task).toDeaths()) {
            return true;
        }
        task = who.tasks().current();
        if (!(task instanceof Foe)) return false;
        Foe task2 = (Foe)task;
        if (task2.driven) return true;
        if (task2.step2 == Step.TOWARD_YOU_DAT) return true;
        if (!task2.go2(who)) return false;
        if (task2.step2 == Step.HOME2) return true;
        if (task2.step2 == Step.AWAY) return true;
        if (task2.step2 != Step.OFF_FROM_CREEPER) return false;
        return true;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    static boolean driven(BoryaEntity who) {
        Task task = who.tasks().current();
        if (!(task instanceof Foe)) return false;
        Foe task2 = (Foe)task;
        if (!task2.driven) return false;
        return true;
    }

    private boolean run2(BoryaEntity who) {
        return (this.step2 == Step.TOWARD_YOU_DAT || this.step2 == Step.HOME2 || this.step2 == Step.BURROW || this.step2 == Step.AWAY || this.step2 == Step.OFF_FROM_CREEPER || this.step2 == Step.IN_ROOM || this.step2 == Step.OFF_FROM_SUMMONER) && who.runsAwayNow() && this.go2(who);
    }

    private void lookedAroundOnPrepRun(BoryaEntity who) {
        boolean run2 = this.run2(who);
        MobEntity behind = who.enemy().aim(who);
        long now2 = who.getEntityWorld().getTime();
        if (!run2 || behind == null) {
            if (this.lookedAroundIn >= 0L) {
                who.eyes().release2();
            }
            this.lookedAroundIn = -1L;
            this.lookedAroundIn2 = now2 + 50L;
            return;
        }
        if (this.lookedAroundIn >= 0L) {
            if (now2 - this.lookedAroundIn >= 10L) {
                this.lookedAroundIn = -1L;
                this.lookedAroundIn2 = now2 + 50L;
                who.eyes().release2();
            }
            return;
        }
        if (now2 >= this.lookedAroundIn2) {
            this.lookedAroundIn = now2;
            who.eyes().look(new Vec3d(behind.getX(), behind.getEyeY(), behind.getZ()));
        }
    }

    private void onPrepStep(Step step2) {
        this.step2 = step2;
        this.fromWhereStep = FromWhere.where();
    }

    @Override
    public String fromWhere() {
        return this.fromWhereStep;
    }

    static boolean turns(BoryaEntity who, MobEntity m) {
        Vec3d eye2 = new Vec3d(m.getX(), m.getEyeY(), m.getZ());
        float[] corner = Aim.pupil(who.getX(), who.getY() + 1.501, who.getZ(), eye2.x, eye2.y, eye2.z, who.getHeadYaw(), who.getPitch(0.0f), 1.0f);
        return Math.max(Math.abs(corner[0]), Math.abs(corner[1])) <= who.eyes().movePupil();
    }

    private static void flinch(BoryaEntity who, MobEntity m) {
        who.eyes().antic((double)m.distanceTo((Entity)who) < 8.0 ? 5 : 15, 1.0f);
    }

    private static boolean atOnceNow(BoryaEntity who, MobEntity m) {
        return (double)m.distanceTo((Entity)who) <= 3.0 || who.hurtTime > 0;
    }

    private boolean runIf(BoryaEntity who) {
        MobEntity nearby;
        Enemies enemy = who.enemy();
        MobEntity creeper = enemy.hisses(who, 8.0);
        if (creeper != null) {
            who.sneaks(false);
            this.offFromCreeper(who, creeper);
            return true;
        }
        MobEntity summoner = Foe.summoner(who);
        if (summoner != null) {
            who.sneaks(false);
            enemy.noticed(summoner);
            this.offFromSummoner(who, summoner);
            return true;
        }
        MobEntity aim = Foe.runOffFrom(who);
        if (aim != null) {
            who.sneaks(false);
            enemy.noticed(aim);
            this.run(who, aim, null);
            return true;
        }
        MobEntity mobEntity = nearby = who.wounded() ? enemy.nearest2(who, 16.0) : null;
        if (nearby != null) {
            who.sneaks(false);
            enemy.noticed(nearby);
            this.run(who, nearby, Lines.FIGHT_WOUNDED);
            return true;
        }
        return false;
    }

    private void run(BoryaEntity who, MobEntity m, Identifier first) {
        PlayerEntity you;
        Set<BlockPos> place2;
        this.mob = m;
        this.calmWith = -1L;
        ServerWorld world3 = (ServerWorld)who.getEntityWorld();
        boolean homeMay = world3.getTime() >= this.homeNotTrustsTo;
        boolean say2 = true;
        if (AngryInMine.filledIn(who, world3, m)) {
            this.ended(who);
            return;
        }
        if (first == null && who.enemy().arrow2(who) != null) {
            first = Lines.FIGHT_ARROW;
        }
        if (first != null && Remark.say2(who, first, this, Enemies.aboutIt(m))) {
            say2 = false;
        }
        Set<BlockPos> set = place2 = homeMay ? Foe.homeNearby(who, world3) : Set.of();
        if (place2.contains(who.getBlockPos())) {
            McFriend.LOGGER.info(who.enemy().inHome(who, place2) == null ? "Боря: злой нацелился — я дома, сижу дома" : "Боря: злой нацелился — я дома, и он в доме");
            this.home = place2;
            this.closesDoor = true;
            this.inHome(who);
            return;
        }
        if (Foe.bitTowardYou(who)) {
            McFriend.LOGGER.info("Боря: у тебя бьют, а я ранен — бегу без тебя");
            this.towardYouDatCannotTo = world3.getTime() + 600L;
        }
        PlayerEntity playerEntity = you = world3.getTime() < this.towardYouDatCannotTo || who.inPathHome() ? null : Foe.player(who, 32.0);
        if (you != null) {
            McFriend.LOGGER.info("Боря: злой нацелился — бегу к тебе");
            this.onPrepStep(Step.TOWARD_YOU_DAT);
            this.tick2 = 0;
            this.whereTo = null;
            if (say2 && (true || !Buildings.noticed(who, m, this))) {
                Remark.say2(who, Lines.FIGHT_TOWARD_YOU_DAT, this, Enemies.aboutIt(m));
            }
            who.withoutShovel(true);
            who.runsAway(true);
            who.eyes().release2();
            this.acrossPrep = null;
            this.withoutGoAround = false;
            this.towardYouDat(who, you, true);
            return;
        }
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
            this.onPrepStep(Step.HOME2);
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
            this.homeNotTrustsTo = world3.getTime() + 1200L;
        }
        if (!Foe.homeNearby(who, world3).contains(who.getBlockPos()) && this.inBox(who, world3, m, say2)) {
            return;
        }
        this.sayBurrowed = this.inBurrow2(who, world3, say2);
    }

    private static BlockPos goAround(BoryaEntity who, PlayerEntity you, BlockPos goals2) {
        double p;
        double dz;
        ArrayList<MobEntity> nearby = new ArrayList<MobEntity>();
        for (MobEntity m : who.enemy().angry2()) {
            if (!m.isAlive() || !who.enemy().know(m) || !((double)m.distanceTo((Entity)you) <= 16.0)) continue;
            nearby.add(m);
        }
        Vec3d offFrom = who.getPos();
        Vec3d to = Vec3d.ofBottomCenter((Vec3i)goals2);
        double straight = Foe.farOffFromAngry(offFrom, to, nearby);
        if (nearby.isEmpty() || straight >= 2.0) {
            return null;
        }
        double withX = 0.0;
        double withZ = 0.0;
        for (MobEntity m : nearby) {
            withX += m.getX();
            withZ += m.getZ();
        }
        double dx = you.getX() - withX / (double)nearby.size();
        double length = Math.hypot(dx, dz = you.getZ() - withZ / (double)nearby.size());
        if (length < 0.001) {
            return null;
        }
        Vec3d left = new Vec3d(you.getX() - (dz /= length) * 3.0, you.getY(), you.getZ() + (dx /= length) * 3.0);
        Vec3d right = new Vec3d(you.getX() + dz * 3.0, you.getY(), you.getZ() - dx * 3.0);
        double l = Math.min(Foe.farOffFromAngry(offFrom, left, nearby), Foe.farOffFromAngry(left, to, nearby));
        if (Math.max(l, p = Math.min(Foe.farOffFromAngry(offFrom, right, nearby), Foe.farOffFromAngry(right, to, nearby))) <= straight) {
            return null;
        }
        return new BlockPos((l >= p ? left : right));
    }

    private static double farOffFromAngry(Vec3d a, Vec3d b, List<MobEntity> angry2) {
        double min = Double.MAX_VALUE;
        for (MobEntity m : angry2) {
            double inX = b.x - a.x;
            double inZ = b.z - a.z;
            double len = inX * inX + inZ * inZ;
            double k = len < 1.0E-6 ? 0.0 : MathHelper.clamp((double)(((m.getX() - a.x) * inX + (m.getZ() - a.z) * inZ) / len), (double)0.0, (double)1.0);
            min = Math.min(min, Math.hypot(m.getX() - (a.x + inX * k), m.getZ() - (a.z + inZ * k)));
        }
        return min;
    }

    private static boolean behindUs(BoryaEntity who, Entity offFrom, BlockPos where) {
        double backX = who.getX() - offFrom.getX();
        double backZ = who.getZ() - offFrom.getZ();
        double kx = (double)where.getX() + 0.5 - who.getX();
        double towardZ = (double)where.getZ() + 0.5 - who.getZ();
        double length = Math.hypot(backX, backZ) * Math.hypot(kx, towardZ);
        return length > 0.001 && (backX * kx + backZ * towardZ) / length >= -0.1;
    }

    private static boolean angryBehindUs(BoryaEntity who, Entity offFrom) {
        double kx = who.getX() - offFrom.getX();
        double towardZ = who.getZ() - offFrom.getZ();
        for (MobEntity m : who.getEntityWorld().getEntitiesByClass(MobEntity.class, who.getBoundingBox().expand(3.0), toward -> toward != offFrom && toward.isAlive() && Enemies.angry(toward))) {
            if (!((m.getX() - who.getX()) * kx + (m.getZ() - who.getZ()) * towardZ > 0.0)) continue;
            return true;
        }
        return false;
    }

    private static BlockPos behindBackN(BoryaEntity who, PlayerEntity you, MobEntity m) {
        double dz;
        Vec3d offFrom = m != null && m.isAlive() ? m.getPos() : who.getPos();
        double dx = you.getX() - offFrom.x;
        double length = Math.hypot(dx, dz = you.getZ() - offFrom.z);
        if (length < 0.01) {
            dx = you.getX() - who.getX();
            dz = you.getZ() - who.getZ();
            length = Math.hypot(dx, dz);
        }
        if (length < 0.01) {
            return null;
        }
        int x = MathHelper.floor((double)(you.getX() + dx / length * 2.0));
        int z = MathHelper.floor((double)(you.getZ() + dz / length * 2.0));
        return Spots.ground((BlockView)who.getEntityWorld(), x, z, you.getBlockPos().getY(), 1, 1, who.getHeight());
    }

    private void towardYouDat(BoryaEntity who, PlayerEntity you, boolean atOnceNow) {
        boolean gettingUp;
        BlockPos acrossPrep;
        BlockPos goals2;
        BlockPos blockPos = goals2 = this.youByRun(who) ? Foe.nearbyWithYou(who, you, 2.0) : Foe.behindBackN(who, you, this.fearN(who, you));
        if (goals2 == null) {
            goals2 = you.getBlockPos();
        }
        if (this.acrossPrep != null && who.getPos().distanceTo(Vec3d.ofBottomCenter((Vec3i)this.acrossPrep)) <= 1.6) {
            this.acrossPrep = null;
            atOnceNow = true;
        }
        if (this.acrossPrep == null && !this.withoutGoAround && (atOnceNow || this.maySend(who)) && (acrossPrep = Foe.goAround(who, you, goals2)) != null && this.sentOff2(who, acrossPrep)) {
            this.acrossPrep = acrossPrep;
            return;
        }
        if (this.acrossPrep != null) {
            return;
        }
        boolean bl = gettingUp = !this.go2(who) && who.getPos().distanceTo(Vec3d.ofBottomCenter((Vec3i)goals2)) > 1.6;
        if (!atOnceNow && !this.maySend(who)) {
            return;
        }
        if (atOnceNow || this.whereTo == null || goals2.getSquaredDistance((Vec3i)this.whereTo) > 2.25 || gettingUp) {
            if (gettingUp && !atOnceNow) {
                ++this.notSteppedTo;
            }
            this.sentOff2(who, goals2);
        }
    }

    private MobEntity fearN(BoryaEntity who, PlayerEntity you) {
        Enemies enemy = who.enemy();
        MobEntity m = enemy.arrow2(who);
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

    private static boolean dangerous(BoryaEntity who, PlayerEntity you) {
        Enemies enemy = who.enemy();
        return enemy.angryBy(you) || who.wounded() && enemy.nearest2(who, 16.0) != null;
    }

    private static boolean bitTowardYou(BoryaEntity who) {
        PlayerEntity you = Foe.player(who, 32.0);
        return you != null && who.wounded() && who.getAttacker() instanceof MobEntity && who.age - who.getLastAttackedTime() <= 40 && (double)you.distanceTo((Entity)who) <= 4.0;
    }

    private boolean arrowOnPrepRun(BoryaEntity who) {
        String toYou;
        MobEntity arrow2;
        World world;
        DamageSource than = who.getRecentDamageSource();
        if (than == null || who.hurtTime <= 0 || !than.isProjectile() || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return false;
        }
        ServerWorld world3 = (ServerWorld)world;
        PlayerEntity you = Foe.player(who, 64.0);
        if (you != null && (double)you.distanceTo((Entity)who) <= 8.0) {
            return false;
        }
        Entity entity = than.getAttacker();
        MobEntity offFrom = entity instanceof MobEntity ? (arrow2 = (MobEntity)entity) : this.fearN(who, null);
        String string = toYou = you == null ? "—" : String.format(Locale.ROOT, "%.1f", Float.valueOf(you.distanceTo((Entity)who)));
        if (!this.inBox(who, world3, offFrom, true) && !this.burrowed2(who, world3, true)) {
            return false;
        }
        McFriend.LOGGER.info("Боря: стрела на бегу к тебе, до тебя {} бл — дальше не бегу, прячусь на месте", toYou);
        this.towardYouDatCannotTo = world3.getTime() + 600L;
        return true;
    }

    /*
     * Unable to fully structure code
     */
    private void byYouDat(BoryaEntity who) {
        MobEntity offFrom;
        MobEntity m;
        MobEntity fearN;
        MobEntity offFromWhomGen;
        Set<String> mark2;
        PlayerEntity you;
        BlockPos place3;
        double toPlace2;
        double toHim;
        long now2;
        if (this.step2 == Step.TOWARD_YOU_DAT && this.arrowOnPrepRun(who)) {
            return;
        }
        if (Foe.bitTowardYou(who) && who.getEntityWorld().getTime() >= this.towardYouDatCannotTo && (offFrom = this.fearN(who, null)) != null) {
            this.run(who, offFrom, null);
            return;
        }
        you = Foe.player(who, 64.0);
        if (you == null) {
            m = this.fearN(who, null);
            if (m == null) {
                this.escaped(who);
                return;
            }
            this.run(who, m, null);
            return;
        }
        now2 = who.getEntityWorld().getTime();
        if (Foe.dangerous(who, you)) {
            this.calmWith = -1L;
        } else if (this.calmWith < 0L) {
            this.calmWith = now2;
        }
        if (this.calmWith >= 0L && now2 - this.calmWith >= (long)Foe.calm(who)) {
            this.escaped(who);
            return;
        }
        fearN = this.fearN(who, you);
        this.measureYouDat(who, you, fearN);
        if (this.youByRun(who) && (double)you.distanceTo((Entity)who) > 24.0) {
            McFriend.LOGGER.info("Боря: ты убежал — не догнать, бегу без тебя");
            this.towardYouDatCannotTo = now2 + 600L;
            m = this.fearN(who, null);
            if (m != null) {
                this.run(who, m, null);
            } else {
                this.escaped(who);
            }
            return;
        }
        if (this.step2 != Step.BEHIND_BACK_N && this.tick2 % 10 == 0) {
            this.towardYouDat(who, you, false);
        }
        toPlace2 = this.whereTo == null ? 0.0 : who.getPos().distanceTo(Vec3d.ofBottomCenter((Vec3i)this.whereTo));
        if (this.acrossPrep != null && (this.notSteppedTo >= 3 || !this.go2(who) && toPlace2 > 1.6 && this.tick2 > 20)) {
            McFriend.LOGGER.info("Боря: обход не вышел, {} — прямо к тебе", this.acrossPrep.toShortString());
            this.acrossPrep = null;
            this.withoutGoAround = true;
            this.notSteppedTo = 0;
            this.towardYouDat(who, you, true);
            return;
        }
        if (this.step2 == Step.TOWARD_YOU_DAT && !this.go2(who) && toPlace2 > 1.6 && this.tick2 > 20 && !Foe.ranTo(who, you) && (who.hurtTime > 0 || who.enemy().aim(who) != null && (double)who.enemy().aim(who).distanceTo((Entity)who) < 8.0)) {
            this.notSteppedTo = 3;
        }
        if (this.notSteppedTo >= 3) {
            if (Foe.ranTo(who, you)) {
                McFriend.LOGGER.info("Боря: на место не встать, но я рядом с тобой, в {} бл — за спину", String.format(Locale.ROOT, "%.1f", new Object[]{Float.valueOf(you.distanceTo((Entity)who))}));
                this.notSteppedTo = 0;
                this.acrossPrep = null;
                this.whereTo = who.getBlockPos();
                this.onPrepStep(Step.BEHIND_BACK_N);
                this.tick2 = 0;
                this.behindWhom = you;
                if (this.go2(who)) {
                    who.stop();
                }
                who.runsAway(false);
                this.fromGiveMob(who, you);
                return;
            }
            McFriend.LOGGER.info("Боря: к тебе не пройти — бегу без тебя");
            this.towardYouDatCannotTo = now2 + 600L;
            this.notSteppedTo = 0;
            m = this.fearN(who, null);
            if (m != null) {
                this.run(who, m, null);
            } else {
                this.escaped(who);
            }
            return;
        }
        if (toPlace2 <= 1.6) {
            this.notSteppedTo = 0;
        }
        if (this.step2 == Step.TOWARD_YOU_DAT && this.acrossPrep == null && !this.youByRun(who) && (toPlace2 <= 1.6 || !this.go2(who) && this.tick2 > 20 && Foe.ranTo(who, you))) {
            this.onPrepStep(Step.BEHIND_BACK_N);
            this.tick2 = 0;
            this.behindWhom = you;
            if (this.go2(who)) {
                who.stop();
            }
            who.runsAway(false);
            this.fromGiveMob(who, you);
        }
        if (this.step2 != Step.BEHIND_BACK_N) {
            return;
        }
        this.behindWhom = you;
        if (this.tick2 % 10 == 0) {
            this.fromGiveMob(who, you);
        }
        offFromWhomGen = fearN;
        place3 = fearN != null ? Foe.behindBackN(who, you, fearN) : null;
        toHim = place3 == null ? toPlace2 : who.getPos().distanceTo(Vec3d.ofBottomCenter((Vec3i)place3));
        boolean droveOff = toHim > 3.0;
        // CFR не смог структурировать два перехода: оба вели к false.
        boolean place3BehindUs = place3 != null && toHim > (this.backsAwayBehindByYou ? 0.5 : 1.0) && Foe.behindUs(who, (Entity)offFromWhomGen, place3);
        boolean mustBack = fearN != null && you != null && (you.distanceTo((Entity)who) < (this.backsAwayBehindByYou ? 1.3 : 1.0) || place3BehindUs);
        if (mustBack && !droveOff && place3 != null && !this.youByRun(who) && !Foe.angryBehindUs(who, (Entity)offFromWhomGen) && Fear.faceSkinToward(who, (Entity)offFromWhomGen, place3)) {
            this.backsAwayBehindByYou = true;
            this.whereTo = who.getBlockPos();
            who.crouch(false);
            return;
        }
        this.backsAwayBehindByYou = false;
        if ((droveOff || mustBack) && this.maySend(who) || this.youByRun(who)) {
            this.onPrepStep(Step.TOWARD_YOU_DAT);
            this.tick2 = 0;
            who.crouch(false);
            who.runsAway(true);
            this.lookOnPrep(who, null);
            this.towardYouDat(who, you, true);
            return;
        }
        this.lookOnPrep(who, fearN);
        who.crouch(this.go2(who) == false && toPlace2 <= 1.6);
        if (fearN != null && this.tick2 >= 100) {
            mark2 = new HashSet<String>(Enemies.aboutIt(fearN));
            if (who.enemy().aim(who) != null) {
                mark2.add("на меня");
            }
            Remark.say2(who, Lines.FIGHT_BEHIND_BACK_N, this, mark2);
        }
    }

    private void measureYouDat(BoryaEntity who, PlayerEntity you, MobEntity angry) {
        long now2 = who.getEntityWorld().getTime();
        if (this.youWas != null && now2 - this.youWasIn < 10L) {
            return;
        }
        boolean away = false;
        if (this.youWas != null && angry != null && now2 - this.youWasIn <= 15L) {
            double shX = you.getX() - this.youWas.x;
            double shZ = you.getZ() - this.youWas.z;
            double step2 = Math.hypot(shX, shZ);
            double offFromX = you.getX() - angry.getX();
            double offFromZ = you.getZ() - angry.getZ();
            double offFrom = Math.hypot(offFromX, offFromZ);
            boolean bl = away = step2 >= 2.4 && offFrom > 0.01 && (shX * offFromX + shZ * offFromZ) / (step2 * offFrom) >= 0.7;
        }
        if (!away) {
            this.youRunWith = -1L;
        } else if (this.youRunWith < 0L) {
            this.youRunWith = this.youWasIn;
        }
        this.youWas = you.getPos();
        this.youWasIn = now2;
    }

    private static boolean ranTo(BoryaEntity who, PlayerEntity you) {
        return (double)you.distanceTo((Entity)who) <= 6.0 && who.canSee((Entity)you);
    }

    private boolean youByRun(BoryaEntity who) {
        return this.youRunWith >= 0L && who.getEntityWorld().getTime() - this.youRunWith >= 20L;
    }

    private void fromGiveMob(BoryaEntity who, PlayerEntity you) {
        if (!you.isAlive()) {
            return;
        }
        int howMany = 0;
        for (MobEntity m : who.enemy().angry2()) {
            if (!m.isAlive() || m.getTarget() != who) continue;
            m.setTarget((LivingEntity)you);
            ++howMany;
        }
        if (howMany > 0) {
            McFriend.LOGGER.info("Боря: добежал за спину — мобы на тебя ({})", howMany);
        }
    }

    private void lookOnPrep(BoryaEntity who, MobEntity m) {
        if (m != null && who.enemy().saw2(m)) {
            Gaze.eye3(who, (Entity)m);
            this.look = m;
        } else if (this.look != null) {
            Gaze.release2(who, this.look);
            this.look = null;
        }
    }

    private void runHome(BoryaEntity who) {
        ServerWorld world3 = (ServerWorld)who.getEntityWorld();
        if (AngryInMine.onPrepRun(who, world3, this.mob)) {
            this.ended(who);
            return;
        }
        if (!this.roomChoice && this.home.contains(who.getBlockPos()) && !who.willCloseBehindSelf()) {
            this.roomChoice = true;
            Set<BlockPos> room = this.roomWhere(who.getBlockPos());
            if (this.whereTo != null && !room.contains(this.whereTo)) {
                BlockPos hereTo = Burrow.middleHome(room);
                McFriend.LOGGER.info("Боря: вошёл, дверь за собой закрыл — вглубь не иду, встану в {}", hereTo.toShortString());
                this.sentOff2(who, hereTo);
            }
        }
        if (this.home.contains(who.getBlockPos()) && (!this.go2(who) || this.whereTo == null || who.getPos().distanceTo(Vec3d.ofBottomCenter((Vec3i)this.whereTo)) <= 1.0 && !who.willCloseBehindSelf())) {
            if (this.selfHome) {
                McFriend.LOGGER.info("Боря: сам добежал домой");
                this.ended(who);
                return;
            }
            this.closesDoor = true;
            this.inHome(who);
            return;
        }
        if (this.selfHome && (!this.go2(who) || this.tick2 > 600)) {
            McFriend.LOGGER.info("Боря: сам до дома не дошёл — дальше как было");
            this.ended(who);
            return;
        }
        if (!this.go2(who) || this.tick2 > 600) {
            McFriend.LOGGER.info("Боря: до дома не добежал — дальше");
            AngryInMine.notRanTo(who, this.whereTo);
            this.homeNotTrustsTo = world3.getTime() + 1200L;
            this.run(who, this.fearN(who, Foe.player(who, 32.0)), null);
        }
    }

    private Set<BlockPos> roomWhere(BlockPos ya) {
        HashSet<BlockPos> room = new HashSet<BlockPos>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<BlockPos>();
        room.add(ya);
        queue.add(ya);
        while (!queue.isEmpty()) {
            BlockPos toward = (BlockPos)queue.poll();
            for (Direction move2 : Direction.Type.HORIZONTAL) {
                for (int dy = -1; dy <= 1; ++dy) {
                    BlockPos nearby = toward.offset(move2).up(dy);
                    if (!this.home.contains(nearby) || !room.add(nearby)) continue;
                    queue.add(nearby);
                }
            }
        }
        return room;
    }

    private void inHome(BoryaEntity who) {
        this.onPrepStep(Step.HOME);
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
        if (this.dangerousHome(who) || this.closesIf(who)) {
            return;
        }
        Enemies enemy = who.enemy();
        MobEntity breaksIn = enemy.uneasy(who, 32.0);
        this.lookOnPrep(who, breaksIn);
        if (breaksIn == null) {
            this.lookedAroundHome(who);
        }
        if (enemy.quiet() >= 200L) {
            this.escaped(who);
        }
    }

    private void lookedAroundHome(BoryaEntity who) {
        ServerWorld world3 = (ServerWorld)who.getEntityWorld();
        long now2 = world3.getTime();
        Enemies enemy = who.enemy();
        Vec3d groan = enemy.moanAfter(this.moanWas);
        if (groan != null) {
            this.moanWas = enemy.moanIn();
            Vec3d whereTo = this.openingToward(who, world3, groan);
            if (whereTo != null) {
                who.eyes().lookedAround2(whereTo, 25);
                this.homeWhereTo = whereTo;
                this.homeTo = now2 + 25L + 50L;
                if (who.eyes().anticNow() == 15) {
                    who.eyes().extend(15, 1.0f);
                } else if (!who.eyes().anticGo()) {
                    who.eyes().antic(15, 1.0f);
                }
                McFriend.LOGGER.info("Боря: дома — стонут за стеной, гляжу на {} {}", (world3.getBlockState(new BlockPos(whereTo)).getBlock() instanceof DoorBlock ? "дверь" : "окно"), new BlockPos(whereTo).toShortString());
            }
        }
        if (this.homeWhereTo == null || now2 >= this.homeTo) {
            this.homeWhereTo = this.whereToHome(who, world3);
            this.homeTo = now2 + 50L + (long)who.getEntityWorld().random.nextInt(50);
        }
        if (this.homeWhereTo != null) {
            Gaze.eye3(who, this.homeWhereTo);
        }
    }

    private List<BlockPos> opening(BoryaEntity who, ServerWorld world3) {
        if (this.opening != null) {
            return this.opening;
        }
        LinkedHashSet<BlockPos> found = new LinkedHashSet<BlockPos>();
        BlockPos ya = who.getBlockPos();
        for (BlockPos cell : this.home) {
            if (cell.getSquaredDistance((Vec3i)ya) > 144.0) continue;
            for (Direction aside : Direction.Type.HORIZONTAL) {
                for (int up = 0; up <= 2; ++up) {
                    BlockPos where = cell.offset(aside).up(up);
                    if (this.home.contains(where)) continue;
                    BlockState block = world3.getBlockState(where);
                    if (block.getBlock() instanceof DoorBlock) {
                        found.add(block.get((Property)DoorBlock.HALF) == DoubleBlockHalf.UPPER ? where.toImmutable() : where.up());
                        continue;
                    }
                    if (!(block.getBlock() instanceof TransparentBlock) && !(block.getBlock() instanceof PaneBlock)) continue;
                    found.add(where.toImmutable());
                }
            }
        }
        this.opening = new ArrayList<BlockPos>(found);
        return this.opening;
    }

    private Vec3d openingToward(BoryaEntity who, ServerWorld world3, Vec3d groan) {
        Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        double kx = groan.x - eye2.x;
        double towardZ = groan.z - eye2.z;
        double toward = Math.hypot(kx, towardZ);
        Vec3d better = null;
        double nearest = Math.cos(Math.toRadians(70.0));
        if (toward > 0.01) {
            for (BlockPos where : this.opening(who, world3)) {
                double corner2;
                Vec3d with = Vec3d.ofCenter((Vec3i)where);
                double dX = with.x - eye2.x;
                double dZ = with.z - eye2.z;
                double d3 = Math.hypot(dX, dZ);
                if (d3 < 0.5 || d3 > 12.0 || !((corner2 = (kx * dX + towardZ * dZ) / (toward * d3)) > nearest) || !Sights.sawInCell((Entity)who, where)) continue;
                nearest = corner2;
                better = with;
            }
        }
        return better != null ? better : this.ownDoor(who, world3);
    }

    private Vec3d ownDoor(BoryaEntity who, ServerWorld world3) {
        Vec3d better = null;
        double nearest = Double.MAX_VALUE;
        for (BlockPos where : this.opening(who, world3)) {
            double d3;
            if (!(world3.getBlockState(where).getBlock() instanceof DoorBlock) || !((d3 = new Vec3d(who.getX(), who.getEyeY(), who.getZ()).squaredDistanceTo(Vec3d.ofCenter((Vec3i)where))) < nearest) || !Sights.sawInCell((Entity)who, where)) continue;
            nearest = d3;
            better = Vec3d.ofCenter((Vec3i)where);
        }
        return better;
    }

    private Vec3d whereToHome(BoryaEntity who, ServerWorld world3) {
        Vec3d door;
        Random lot = who.getEntityWorld().random;
        if (lot.nextInt(5) < 2 && (door = this.ownDoor(who, world3)) != null && (this.homeWhereTo == null || door.squaredDistanceTo(this.homeWhereTo) > 0.25)) {
            return door;
        }
        ArrayList<Vec3d> may = new ArrayList<Vec3d>();
        for (BlockPos where : this.opening(who, world3)) {
            if (!Sights.sawInCell((Entity)who, where)) continue;
            may.add(Vec3d.ofCenter((Vec3i)where));
        }
        for (Sights.Notable p : Sights.landmark2((World)world3, (Entity)who, 6, 2, lot)) {
            if (p.kind() != Sights.Landmark.THING && p.kind() != Sights.Landmark.LIGHT_N || !this.byRoom(p.where()) || !Sights.sawInCell((Entity)who, p.where())) continue;
            may.add(Vec3d.ofCenter((Vec3i)p.where()));
        }
        if (this.homeWhereTo != null) {
            Vec3d was = this.homeWhereTo;
            may.removeIf(in -> in.squaredDistanceTo(was) < 0.25);
        }
        return may.isEmpty() ? null : (Vec3d)may.get(lot.nextInt(may.size()));
    }

    private boolean byRoom(BlockPos where) {
        if (this.home.contains(where)) {
            return true;
        }
        for (Direction toward : Direction.values()) {
            if (!this.home.contains(where.offset(toward))) continue;
            return true;
        }
        return false;
    }

    private boolean dangerousHome(BoryaEntity who) {
        World world;
        MobEntity burstIn;
        boolean OVERTOOK;
        Enemies enemy = who.enemy();
        MobEntity inHome = enemy.inHome(who, this.home);
        MobEntity aim = enemy.aim(who);
        boolean bl = OVERTOOK = aim != null && (double)aim.distanceTo((Entity)who) < 2.0 && aim.canSee((Entity)who);
        if (inHome == null && !OVERTOOK && this.allStillHome(who)) {
            this.room2 = null;
            return false;
        }
        burstIn = inHome != null ? inHome : (OVERTOOK ? aim : null);
        if (burstIn != null && this.allStillHome(who) && (world = who.getEntityWorld()) instanceof ServerWorld) {
            BlockPos[] where;
            ServerWorld world3 = (ServerWorld)world;
            if (this.room2 == null) {
                this.room2 = this.roomNearby(who, world3, burstIn);
                this.roomSearching = new Search(who, Set.of());
                this.roomSearching.accountFor(burstIn);
            }
            if ((where = this.room(world3)) == SEARCH) {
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
        BlockPos where = who.getBlockPos();
        if (this.home.contains(where)) {
            return true;
        }
        BlockState s = who.getEntityWorld().getBlockState(where);
        if (!(s.getBlock() instanceof DoorBlock)) {
            return false;
        }
        Direction along = (Direction)s.get((Property)DoorBlock.FACING);
        return this.home.contains(where.offset(along)) || this.home.contains(where.offset(along.getOpposite()));
    }

    private void fromHome(BoryaEntity who, MobEntity inHome, MobEntity aim, boolean OVERTOOK) {
        McFriend.LOGGER.info("Боря: дома опасно ({}) — бегу дальше", (inHome != null ? "злой в доме" : (OVERTOOK ? "настиг" : "я не дома")));
        this.offFromDoor(who);
        this.homeNotTrustsTo = who.getEntityWorld().getTime() + 1200L;
        this.run(who, inHome != null ? inHome : (aim != null ? aim : this.mob), (Identifier)(inHome != null ? Lines.FIGHT_IN_HOME : null));
    }

    private ArrayDeque<BlockPos[]> roomNearby(BoryaEntity who, ServerWorld world3, MobEntity inHome) {
        Search searching = new Search(who, Set.of());
        searching.accountFor(inHome);
        List<MobEntity> angry2 = searching.angry2;
        ArrayList<BlockPos[]> all = new ArrayList<BlockPos[]>();
        for (BlockPos by : this.home) {
            if (by.getSquaredDistance((Vec3i)who.getBlockPos()) > 256.0) continue;
            for (Direction toward2 : Direction.Type.HORIZONTAL) {
                BlockPos door = by.offset(toward2);
                BlockState s = world3.getBlockState(door);
                if (!Terrain.openableDoor(s) || s.get((Property)DoorBlock.HALF) != DoubleBlockHalf.LOWER || ((Direction)s.get((Property)DoorBlock.FACING)).getAxis() != toward2.getAxis() || this.notLeftPlace.contains(door) || !Foe.notPast(who, by, angry2)) continue;
                all.add(new BlockPos[]{door.toImmutable(), by});
            }
        }
        all.sort(Comparator.comparingDouble(toward -> who.squaredDistanceTo(Vec3d.ofBottomCenter((Vec3i)toward[1]))));
        return new ArrayDeque<BlockPos[]>(all.subList(0, Math.min(6, all.size())));
    }

    private BlockPos[] room(ServerWorld world3) {
        BlockPos[] toward = this.room2.poll();
        if (toward == null) {
            return null;
        }
        Search p = this.roomSearching;
        Breach.Result result = Breach.found(world3, toward[1], this.home, p.where, p.falls, Set.of(toward[0]));
        if (result.kind() == Breach.Kind.CLOSES) {
            return toward;
        }
        return this.room2.isEmpty() ? null : SEARCH;
    }

    private boolean afterHitHome(BoryaEntity who) {
        MobEntity m;
        LivingEntity livingEntity;
        Set<BlockPos> place2 = new HashSet<BlockPos>(this.hitHome);
        BlockPos[] where = this.towardRoom;
        this.hitHome = null;
        this.towardRoom = null;
        if (who.getEntityWorld().getTime() - this.hitHomeIn > 40L) {
            return false;
        }
        MobEntity angry = who.enemy().aim(who);
        if (angry == null && (livingEntity = who.getAttacker()) instanceof MobEntity && (m = (MobEntity)livingEntity).isAlive()) {
            angry = m;
        }
        this.home = place2;
        if (this.allStillHome(who) && angry != null) {
            boolean OVERTOOK;
            MobEntity inHome = who.enemy().inHome(who, place2);
            boolean bl = OVERTOOK = (double)angry.distanceTo((Entity)who) < 2.0 && angry.canSee((Entity)who);
            if (where != null || inHome != null || OVERTOOK) {
                this.mob = angry;
                this.closesDoor = true;
                who.enemy().noticed(angry);
                if (where == null) {
                    this.inHome(who);
                    return true;
                }
                this.inRoom2(who, where, angry);
                if (this.step2 == Step.IN_ROOM) {
                    this.tick2 = this.towardRoomTick;
                }
                return true;
            }
        }
        this.home = Set.of();
        this.homeNotTrustsTo = who.getEntityWorld().getTime() + 1200L;
        return false;
    }

    boolean inClosedShelter(BoryaEntity who) {
        if (this.step2 != Step.HOME || !this.home.contains(who.getBlockPos())
                || !(who.getEntityWorld() instanceof ServerWorld)) return false;

        Search search = new Search(who, Set.of());
        if (this.mob != null && this.mob.isAlive()) search.accountFor(this.mob);
        return Breach.found((ServerWorld) who.getEntityWorld(), who.getBlockPos(), this.home, search.where,
            search.falls, Set.of()).kind() == Breach.Kind.CLOSES;
    }

    boolean sheltered() {
        return switch (this.step2.ordinal()) {
            case 9, 10, 11, 12, 13, 14, 15, 16, 20 -> true;
            default -> false;
        };
    }

    private boolean stillRunInRoom(BoryaEntity who) {
        BlockState s = who.getEntityWorld().getBlockState(this.door);
        return s.getBlock() instanceof DoorBlock && ((Boolean)s.get((Property)DoorBlock.OPEN) != false || who.getPos().distanceTo(Vec3d.ofBottomCenter((Vec3i)this.byDoor)) > 1.6);
    }

    private static boolean notPast(BoryaEntity who, BlockPos whereTo, List<MobEntity> angry2) {
        Vec3d a = who.getPos();
        Vec3d b = Vec3d.ofBottomCenter((Vec3i)whereTo);
        for (MobEntity m : angry2) {
            if (!(m.getPos().distanceTo(a) < 2.0 ? b.subtract(a).normalize().dotProduct(m.getPos().subtract(a).normalize()) > 0.5 : Foe.toSegment(m.getPos(), a, b) < 2.0)) continue;
            return false;
        }
        return true;
    }

    private static double toSegment(Vec3d tr, Vec3d a, Vec3d b) {
        double dx = b.x - a.x;
        double dz = b.z - a.z;
        double length = dx * dx + dz * dz;
        double share2 = length < 1.0E-6 ? 0.0 : MathHelper.clamp((double)(((tr.x - a.x) * dx + (tr.z - a.z) * dz) / length), (double)0.0, (double)1.0);
        return Math.hypot(tr.x - (a.x + dx * share2), tr.z - (a.z + dz * share2));
    }

    private void inRoom2(BoryaEntity who, BlockPos[] where, MobEntity inHome) {
        McFriend.LOGGER.info("Боря: злой в доме — прячусь в другой комнате, за дверью {}", where[0].toShortString());
        who.notCloses(this.door);
        this.door = where[0];
        this.byDoor = where[1];
        this.closes = false;
        this.onPrepStep(Step.IN_ROOM);
        this.tick2 = 0;
        who.withoutShovel(true);
        who.runsAway(true);
        who.eyes().release2();
        Remark.say2(who, Lines.FIGHT_IN_HOME, this, Enemies.aboutIt(inHome));
        if (who.getPos().distanceTo(Vec3d.ofBottomCenter((Vec3i)where[1])) <= 1.0) {
            if (this.go2(who)) {
                who.stop();
            }
            this.trip = -1;
        } else if (!this.sentOff2(who, where[1])) {
            this.fromHome(who, inHome, null, false);
        }
    }

    private void inRoom(BoryaEntity who) {
        boolean close;
        boolean onPrepPlace;
        BlockState s;
        block9: {
            boolean OVERTOOK;
            MobEntity aim;
            block8: {
                s = who.getEntityWorld().getBlockState(this.door);
                aim = who.enemy().aim(who);
                OVERTOOK = aim != null && (double)aim.distanceTo((Entity)who) < 2.0 && aim.canSee((Entity)who);
                onPrepPlace = who.getPos().distanceTo(Vec3d.ofBottomCenter((Vec3i)this.byDoor)) <= 1.6;
                close = who.closesDoor();
                if (!(s.getBlock() instanceof DoorBlock) || this.tick2 > 200 || OVERTOOK && (!onPrepPlace ? !Foe.notPast(who, this.byDoor, List.of(aim)) : (Boolean)s.get((Property)DoorBlock.OPEN) == false)) break block8;
                if ((!this.closes || close || !((Boolean)s.get((Property)DoorBlock.OPEN)).booleanValue()) && (this.go2(who) || onPrepPlace || close)) break block9;
            }
            this.fromHome(who, who.enemy().inHome(who, this.home), aim, OVERTOOK);
            return;
        }
        if (close) {
            return;
        }
        if (!((Boolean)s.get((Property)DoorBlock.OPEN)).booleanValue()) {
            if (onPrepPlace) {
                McFriend.LOGGER.info("Боря: спрятался за дверью {}", this.door.toShortString());
                this.notLeftPlace.add(this.door);
                this.offFromDoor(who);
                this.inHome(who);
            }
            return;
        }
        if (!onPrepPlace || this.closes) {
            return;
        }
        if (this.go2(who)) {
            who.stop();
        }
        who.closesDoor2(this.door, this.byDoor);
        this.closes = true;
    }

    private boolean closesIf(BoryaEntity who) {
        BlockPos[] found;
        World world;
        if (!this.closesDoor || who.closesDoor() || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return false;
        }
        ServerWorld world3 = (ServerWorld)world;
        if (this.searching == null) {
            if (world3.getTime() < this.floodIn) {
                return false;
            }
            this.searching = new Search(who, this.notLeftPlace);
        }
        if ((found = this.search(who, world3)) == null) {
            return false;
        }
        this.door = found[0];
        this.byDoor = found[1];
        this.closes = false;
        this.onPrepStep(Step.DOOR);
        this.tick2 = 0;
        if (Foe.toDoor(who, found[0]) <= 1.6) {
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
    }

    private BlockPos[] search(BoryaEntity who, ServerWorld world3) {
        Search p = this.searching;
        long with = System.nanoTime();
        Breach.Result result = Breach.found(world3, who.getBlockPos(), this.home, p.where, p.falls, p.past);
        p.ns += System.nanoTime() - with;
        p.cell2 += result.cell2();
        ++p.flood;
        if (result.kind() == Breach.Kind.DOOR) {
            p.door.add(result);
            p.past.add(result.door());
            if (p.door.size() < 4) {
                return null;
            }
        } else if (result.kind() == Breach.Kind.HOLE && p.door.isEmpty() && !this.hole2 && this.home.contains(who.getBlockPos())) {
            this.hole2 = true;
            McFriend.LOGGER.info("Боря: дом дырявый — с улицы дойдут мимо дверей, двери не трогаю (заливка {} клеток)", p.cell2);
        }
        this.searching = null;
        this.floodIn = world3.getTime() + 10L;
        return this.choice(who, world3, p);
    }

    private BlockPos[] choice(BoryaEntity who, ServerWorld world3, Search p) {
        Breach.Result better = null;
        double nearest = Double.MAX_VALUE;
        for (Breach.Result d3 : p.door) {
            Vec3d middle = Vec3d.ofCenter((Vec3i)d3.door());
            double me = who.getPos().distanceTo(middle);
            if (p.angry2.stream().anyMatch(m -> m.getPos().distanceTo(middle) < me)) continue;
            if (Foe.youBy(world3, d3.door())) {
                if (d3.door().equals(this.waitBy)) continue;
                this.waitBy = d3.door();
                McFriend.LOGGER.info("Боря: ты у двери {} — жду, пока отойдёшь", d3.door().toShortString());
                continue;
            }
            double far = who.squaredDistanceTo(Vec3d.ofBottomCenter((Vec3i)d3.fromInside()));
            if (!(far < nearest)) continue;
            nearest = far;
            better = d3;
        }
        if (better == null) {
            return null;
        }
        this.waitBy = null;
        McFriend.LOGGER.info("Боря: с улицы дойдут через дверь {} — иду закрыть (дверей {}, заливок {} по тику, {} клеток, {} мс)", new Object[]{better.door().toShortString(), p.door.size(), p.flood, p.cell2, String.format(Locale.ROOT, "%.2f", (double)p.ns / 1000000.0)});
        return new BlockPos[]{better.door(), better.fromInside()};
    }

    private static boolean youBy(ServerWorld world3, BlockPos door) {
        Vec3d middle = Vec3d.ofBottomCenter((Vec3i)door);
        for (PlayerEntity you : world3.getPlayers()) {
            if (!EntityPredicates.EXCEPT_SPECTATOR.test(you) || !you.isAlive() || !(Math.abs(you.getY() - middle.y) < 2.0) || !(you.getPos().subtract(middle).multiply(1.0, 0.0, 1.0).length() < 2.0)) continue;
            return true;
        }
        return false;
    }

    private void towardDoor(BoryaEntity who) {
        boolean byDoor;
        ServerWorld world3;
        if (this.dangerousHome(who)) {
            return;
        }
        BlockState s = who.getEntityWorld().getBlockState(this.door);
        if (!(s.getBlock() instanceof DoorBlock) || !((Boolean)s.get((Property)DoorBlock.OPEN)).booleanValue()) {
            McFriend.LOGGER.info("Боря: дверь {} закрыта — сижу дома", this.door.toShortString());
            this.offFromDoor(who);
            this.inHome(who);
            return;
        }
        World world = who.getEntityWorld();
        if (world instanceof ServerWorld && Foe.youBy(world3 = (ServerWorld)world, this.door)) {
            McFriend.LOGGER.info("Боря: ты у двери {} — жду, пока отойдёшь", this.door.toShortString());
            this.waitBy = this.door;
            this.offFromDoor(who);
            this.inHome(who);
            return;
        }
        if (this.tick2 > 200 || this.closes && !who.closesDoor()) {
            McFriend.LOGGER.info("Боря: дверь {} закрыть не вышло — сижу дома как есть", this.door.toShortString());
            this.notLeftPlace.add(this.door);
            this.offFromDoor(who);
            this.inHome(who);
            return;
        }
        if (this.closes) {
            return;
        }
        this.lookOnPrep(who, who.enemy().nearest2(who, 32.0));
        boolean bl = byDoor = Foe.toDoor(who, this.door) <= 1.6;
        if (this.go2(who) && !byDoor) {
            return;
        }
        if (!byDoor && Foe.toDoor(who, this.door) > 2.2) {
            McFriend.LOGGER.info("Боря: до двери {} не дошёл — сижу дома как есть", this.door.toShortString());
            this.notLeftPlace.add(this.door);
            this.offFromDoor(who);
            this.inHome(who);
            return;
        }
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

    private static double toDoor(BoryaEntity who, BlockPos door) {
        return who.getPos().subtract(Vec3d.ofBottomCenter((Vec3i)door)).multiply(1.0, 0.0, 1.0).length();
    }

    private void offFromDoor(BoryaEntity who) {
        who.notCloses(this.door);
        this.door = null;
        this.byDoor = null;
        this.closes = false;
        this.floodIn = 0L;
        this.searching = null;
    }

    private boolean inBurrow2(BoryaEntity who, ServerWorld world3, boolean say2) {
        if (this.burrowed2(who, world3, say2)) {
            return true;
        }
        McFriend.LOGGER.info("Боря: злой нацелился — спрятаться негде, бегу прочь");
        this.away(who);
        return false;
    }

    private boolean burrowed2(BoryaEntity who, ServerWorld world3, boolean say2) {
        Burrow burrow = Burrow.foundWithoutHome(who, world3);
        if (burrow == null) {
            return false;
        }
        McFriend.LOGGER.info("Боря: злой нацелился — прячусь: {}", burrow);
        if (say2) {
            HashSet<String> mark2 = new HashSet<String>(Enemies.aboutIt(this.mob));
            mark2.addAll(Foe.sky(who));
            Remark.say2(who, Lines.FIGHT_BURROW, this, mark2);
        }
        this.burrow = burrow;
        this.burrowUnderGround = Where.underGround(world3, who.getBlockPos());
        this.onPrepStep(Step.BURROW);
        this.tick2 = 0;
        this.fromBurrowForgets();
        who.withoutShovel(true);
        who.runsAway(true);
        who.eyes().release2();
        return true;
    }

    private void hid(BoryaEntity who, ServerWorld world3) {
        MobEntity aim = who.enemy().aim(who);
        if (aim != null && (double)aim.distanceTo((Entity)who) < 2.0 && !this.burrow.layDown && !this.driven) {
            this.burrow = null;
            this.mob = aim;
            if (this.onPrepPillar(who, world3, aim)) {
                return;
            }
            McFriend.LOGGER.info("Боря: прятался — настиг, бегу");
            this.away(who);
            return;
        }
        if (aim != null && this.driven && !this.burrow.layDown && (double)aim.distanceTo((Entity)who) < 2.0 && this.pushed < 2 && world3.getTime() >= this.pushedIn) {
            ++this.pushed;
            this.pushedIn = world3.getTime() + 12L;
            Bunker.pushOff(who, aim);
        }
        if (!this.burrow.tick(who, world3)) {
            McFriend.LOGGER.info("Боря: спрятаться не вышло — {}", this.burrow);
            this.burrow = null;
            this.burrowAgainIn = world3.getTime() + 100L;
            this.away(who);
            return;
        }
        if (this.burrow.layDown) {
            this.lieDown(who);
            if (this.burrow.step2 == Burrow.Step.LYING) {
                if (this.burrow.niche()) {
                    this.burrow.faceSkinTowardExit(who);
                }
                this.atYouDat = Foe.player(who, 16.0) != null;
                this.onPrepStep(Step.IN_BURROW);
                this.tick2 = 0;
                this.driven = false;
                this.burrowed(who, world3);
            }
        }
    }

    private void burrowed(BoryaEntity who, ServerWorld world3) {
        if (!this.sayBurrowed || this.burrowedWillSay) {
            return;
        }
        this.sayBurrowed = false;
        this.burrowedWillSay = true;
        PlayerEntity whomDat = world3.getClosestPlayer(who.getX(), who.getY(), who.getZ(), 512.0, who2 -> who2.isAlive());
        if (whomDat != null) {
            whomDat.sendMessage((Text)new TranslatableText((String)(who.burrowStands() ? "mcfriend.box.hid" : "mcfriend.burrow.hid"), (Object[])new Object[]{who.getBlockPos().getX(), who.getBlockPos().getY(), who.getBlockPos().getZ()}), false);
        }
    }

    private boolean inBox(BoryaEntity who, ServerWorld world3, MobEntity offFrom, boolean say2) {
        Bunker box = Bunker.around(who, world3, offFrom);
        if (box == null) {
            return false;
        }
        if (offFrom != null && (double)offFrom.distanceTo((Entity)who) < 1.5) {
            if (this.onPrepPillar(who, world3, offFrom)) {
                return true;
            }
            if (!this.driven) {
                return false;
            }
            if (this.pushed < 2 && world3.getTime() >= this.pushedIn) {
                ++this.pushed;
                this.pushedIn = world3.getTime() + 12L;
                Bunker.pushOff(who, offFrom);
            }
        }
        McFriend.LOGGER.info("Боря: {} в {} бл — окапываюсь в {}", new Object[]{offFrom != null ? offFrom.getType().getName().getString() : "злых нет", offFrom != null ? String.format(Locale.ROOT, "%.1f", Float.valueOf(offFrom.distanceTo((Entity)who))) : "-", box.lower.toShortString()});
        if (say2) {
            Remark.say2(who, Lines.FIGHT_BOX, this, offFrom != null ? Enemies.aboutIt(offFrom) : Set.of());
        }
        box.pushed = this.pushed;
        this.box = box;
        this.burrowUnderGround = Where.underGround(world3, who.getBlockPos());
        this.burrow = null;
        this.mob = offFrom;
        this.sayBurrowed = true;
        this.onPrepStep(Step.BOX);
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

    private void buildingBox(BoryaEntity who, ServerWorld world3) {
        MobEntity aim;
        if (this.box.ready()) {
            McFriend.LOGGER.info("Боря: окопался — {} блоков, {}", this.box.setDown.size(), this.box.lower.toShortString());
            ArrayList<BlockPos> breaks2 = new ArrayList<BlockPos>(who.burrowOpens());
            breaks2.addAll(this.box.whatBreaks(who, world3));
            who.burrowOpens(breaks2);
            who.burrowStands(true);
            this.box = null;
            this.driven = false;
            this.onPrepStep(Step.IN_BOX);
            this.tick2 = 0;
            this.fromBurrowForgets();
            this.burrowed(who, world3);
            return;
        }
        if (!this.box.onPrepPlace(who) || !this.box.building3(who, world3)) {
            McFriend.LOGGER.info("Боря: коробка не вышла — поставил {}", this.box.setDown.size());
            this.pushed = this.box.pushed;
            this.box = null;
            MobEntity aim2 = who.enemy().aim(who);
            if (aim2 == null || !this.onPrepPillar(who, world3, aim2)) {
                this.away(who);
            }
            return;
        }
        if (this.box.wait2() && (aim = who.enemy().aim(who)) != null && who.canSee((Entity)aim)) {
            Gaze.eye3(who, (Entity)aim);
        }
    }

    private static boolean angryByBox(BoryaEntity who) {
        return who.enemy().reaches(who, 16.0);
    }

    private boolean pierced(BoryaEntity who, ServerWorld world3) {
        MobEntity who2;
        if (who.age % 10 != 0 || !this.hole(who, world3)) {
            return false;
        }
        MobEntity offFrom = who.enemy().aim(who);
        McFriend.LOGGER.info("Боря: коробку пробили");
        if (this.inBox(who, world3, offFrom, false)) {
            return true;
        }
        who.burrowOpens(List.of());
        MobEntity mobEntity = who2 = offFrom != null ? offFrom : this.mob;
        if (who2 != null && who2.isAlive()) {
            this.run(who, who2, null);
        } else {
            this.escaped(who);
        }
        return true;
    }

    private boolean hole(BoryaEntity who, ServerWorld world3) {
        for (BlockPos where : who.burrowOpens()) {
            if (!world3.getBlockState(where).isAir()) continue;
            return true;
        }
        return false;
    }

    private boolean onPrepPillar(BoryaEntity who, ServerWorld world3, MobEntity offFrom) {
        Pillar pillar2;
        Pillar pillar = pillar2 = offFrom instanceof ZombieEntity ? Pillar.under(who, world3, offFrom) : null;
        if (pillar2 == null) {
            return false;
        }
        McFriend.LOGGER.info("Боря: {} в {} бл — ставлю столб в {} блока", new Object[]{offFrom.getType().getName().getString(), String.format(Locale.ROOT, "%.1f", Float.valueOf(offFrom.distanceTo((Entity)who))), pillar2.height});
        this.pillar2 = pillar2;
        this.onPrepStep(Step.PILLAR);
        this.tick2 = 0;
        if (this.go2(who)) {
            who.stop();
        }
        who.runsAway(false);
        pillar2.hold(who);
        return true;
    }

    private void buildingPillar(BoryaEntity who, ServerWorld world3) {
        if (this.pillar2.ready()) {
            McFriend.LOGGER.info("Боря: на столбе — сижу, пока не уйдёт");
            if (!this.pillar2.willSay) {
                this.pillar2.willSay = true;
                Remark.say2(who, Lines.FIGHT_ON_PREP_PILLAR, this, Enemies.aboutIt(this.mob));
            }
            this.onPrepStep(Step.ON_PREP_PILLAR);
            this.tick2 = 0;
            return;
        }
        if (!this.pillar2.onPrepPillar2(who) || !this.pillar2.building3(who, world3)) {
            McFriend.LOGGER.info("Боря: столб не вышел — бегу");
            this.pillar2 = null;
            this.away(who);
            return;
        }
        MobEntity down = who.enemy().aim(who);
        if (down != null) {
            this.mob = down;
            Gaze.eye3(who, (Entity)down);
        }
    }

    private void onPrepPillar2(BoryaEntity who, ServerWorld world3) {
        MobEntity tookOut2 = Wood.tookOut2(who);
        if (!this.pillar2.onPrepPillar2(who) || tookOut2 != null) {
            MobEntity offFrom;
            McFriend.LOGGER.info("Боря: со столба — {}", tookOut2 != null ? "достаёт " + tookOut2.getType().getName().getString() : "сбили");
            this.pillar2 = null;
            MobEntity mobEntity = offFrom = tookOut2 != null ? tookOut2 : who.enemy().aim(who);
            if (offFrom != null) {
                this.run(who, offFrom, null);
            } else {
                this.escaped(who);
            }
            return;
        }
        this.pillar2.hold(who);
        MobEntity down = who.enemy().aim(who);
        if (down != null) {
            this.mob = down;
            Gaze.eye3(who, (Entity)down);
            return;
        }
        if (Foe.quietNearby(who) && !Foe.angryPillar(who)) {
            McFriend.LOGGER.info("Боря: ушёл — слезаю, разбирая столб");
            this.onPrepStep(Step.CLIMBED_DOWN);
            this.tick2 = 0;
        }
    }

    private static boolean angryPillar(BoryaEntity who) {
        for (MobEntity m : who.enemy().angry2()) {
            if (!m.isAlive() || !(Math.hypot(m.getX() - who.getX(), m.getZ() - who.getZ()) <= 4.0)) continue;
            return true;
        }
        return false;
    }

    private void climbedDown(BoryaEntity who, ServerWorld world3) {
        if (who.enemy().aim(who) != null) {
            McFriend.LOGGER.info("Боря: слезал — снова нацелился, наверх");
            this.onPrepStep(Step.PILLAR);
            return;
        }
        if (this.pillar2.takesApart(who, world3)) {
            McFriend.LOGGER.info("Боря: слез, столб разобрал");
            this.pillar2 = null;
            this.escaped(who);
        }
    }

    private void lieDown(BoryaEntity who) {
        if (who.burrowStands() || (this.burrow != null ? this.burrow.niche() : Burrow.inGrowth(who))) {
            this.lying2 = false;
            if (who.getPose() == EntityPose.SLEEPING) {
                who.setPose(EntityPose.STANDING);
            }
            Vec3d stands = who.getVelocity();
            who.setVelocity(0.0, stands.y, 0.0);
            return;
        }
        this.lying2 = true;
        who.runsAway(false);
        if (who.getPose() != EntityPose.SLEEPING) {
            who.setPose(EntityPose.SLEEPING);
        }
        Vec3d v = who.getVelocity();
        who.setVelocity(0.0, v.y, 0.0);
    }

    private void afraid(BoryaEntity who) {
        if (!this.lying2) {
            who.crouch(true);
        }
        who.inspects2();
        if (who.age - this.inBurrowWas > 40) {
            McFriend.LOGGER.info("Боря: в норе — {}, голова по сторонам, лицо страх", (this.lying2 ? "лёжа" : "присел"));
        }
        this.inBurrowWas = who.age;
        if (who.age < this.sidesInBurrowTo && this.sidesInBurrowTo - who.age <= 120) {
            return;
        }
        float corner2 = 20.0f + who.getEntityWorld().random.nextFloat() * 40.0f;
        this.sidesInBurrow = this.sidesInBurrow > 0.0f ? -corner2 : corner2;
        float tilt = who.getEntityWorld().random.nextFloat() < 0.3f ? -(5.0f + who.getEntityWorld().random.nextFloat() * 15.0f) : 0.0f;
        this.sidesInBurrowTo = who.age + 40 + who.getEntityWorld().random.nextInt(61);
        Vec3d whereTo = new Vec3d(who.getX(), who.getEyeY(), who.getZ()).add(Vec3d.fromPolar((float)tilt, (float)(who.bodyYaw + this.sidesInBurrow)).multiply(8.0));
        who.eyes().look2(whereTo, false);
        who.eyes().antic(16, (float)(this.sidesInBurrowTo - who.age) / 20.0f + 0.5f);
    }

    private boolean nightsForBurrow(ServerWorld world3) {
        return world3.isNight() && world3.getDifficulty() != Difficulty.PEACEFUL && !this.burrowUnderGround;
    }

    private void inBurrow(BoryaEntity who, ServerWorld world3) {
        boolean inNiche;
        this.lieDown(who);
        this.afraid(who);
        boolean inBox = who.burrowStands();
        if (inBox && this.pierced(who, world3)) {
            return;
        }
        if (!inBox && this.fromDig(who, world3)) {
            return;
        }
        boolean quiet = this.tick2 >= 10 && Foe.quietByBurrow(who) && (!inBox || !Foe.angryByBox(who) && this.tick2 >= 100);
        boolean unreached = !quiet && this.tick2 >= UNREACHED_IN_BURROW && !who.enemy().reaches(who, 16.0);
        if (unreached) {
            quiet = true;
        }
        this.shoutedFromBurrow(who, quiet);
        inNiche = !inBox && (this.burrow != null ? this.burrow.niche() : Burrow.inGrowth(who));
        if ((inBox || inNiche) && AngryInMine.fromBoxUp(who, world3, quiet)) {
            who.burrowOpens(List.of());
            this.box = null;
            this.burrow = null;
            this.lying2 = false;
            who.setPose(EntityPose.STANDING);
            this.ended(who);
            return;
        }
        if (this.nightsForBurrow(world3) && (!who.inPathHome() || who.wounded())) {
            if ("провожу".equals(who.answerConduct())) {
                who.answerConduct("");
                this.atOnceNowGo = true;
                this.onPrepStep(Step.DIGGING_OUT);
                this.tick2 = 0;
                return;
            }
            if (Foe.player(who, 4.0) != null && !who.refusalConduct() && quiet) {
                this.onPrepStep(Step.DIGGING_OUT);
                this.tick2 = 0;
            }
            return;
        }
        if (inBox ? !quiet : !quiet || !unreached && who.enemy().quiet() < 200L && Foe.player(who, 4.0) == null) {
            return;
        }
        if (unreached) {
            McFriend.LOGGER.info("Боря: в норе {} с — злые рядом, но до меня не достают, вылезаю", this.tick2 / 20);
        }
        this.onPrepStep(Step.EXIT);
        this.tick2 = 0;
    }

    private static Set<BlockPos> homeNearby(BoryaEntity who, ServerWorld world3) {
        HomeMemory.Home home = who.home().home();
        if (home == null || !world3.canSetBlock(new BlockPos((double)home.x(), (double)home.lower(), (double)home.z()))) {
            return Set.of();
        }
        return Burrow.placeHome(who, world3, 100.0);
    }

    private static boolean quietNearby(BoryaEntity who) {
        Enemies enemy = who.enemy();
        return enemy.aim(who) == null && enemy.nearest2(who, 16.0) == null && enemy.quiet() >= 100L;
    }

    private static boolean quietByBurrow(BoryaEntity who) {
        PlayerEntity you = Foe.player(who, 7.0);
        return you != null ? who.enemy().byBurrow(who, you).isEmpty() : Foe.quietNearby(who);
    }

    private boolean fromDig(BoryaEntity who, ServerWorld world3) {
        List<BlockPos> entrance;
        PlayerEntity you = Foe.player(who, 8.0);
        if (you == null || who.age % 5 != 0) {
            return false;
        }
        List<BlockPos> list = entrance = who.burrowEntrance().isEmpty() ? who.burrowOpens() : who.burrowEntrance();
        if (entrance.stream().noneMatch(where -> world3.getBlockState(where).isAir())) {
            return false;
        }
        McFriend.LOGGER.info("Боря: ты меня откопал");
        List<MobEntity> angry2 = who.enemy().byBurrow(who, you);
        if (!angry2.isEmpty() && Burrow.inGrowth(who)) {
            who.burrowOpens(List.of());
            this.lying2 = false;
            who.setPose(EntityPose.STANDING);
            this.run(who, angry2.get(0), null);
            return true;
        }
        this.onPrepStep(this.nightsForBurrow(world3) && !who.refusalConduct() ? Step.DIGGING_OUT : Step.EXIT);
        this.tick2 = 0;
        return true;
    }

    private void climbedOutTowardYou(BoryaEntity who, ServerWorld world3, PlayerEntity you) {
        BlockPos place3;
        McFriend.LOGGER.info("Боря: вылез к тебе{}", (this.atYouDat ? ", зарылся при тебе" : ""));
        if (world3.getTime() - this.shoutedThereIn < 100L || !Remark.say2(who, Lines.FIGHT_CLIMBED_OUT, this, this.youArrivedHe())) {
            who.eyes().antic(9, 1.0f);
        }
        if ((place3 = Spots.near((BlockView)who.getEntityWorld(), Spots.of(who.getEntityWorld()), you.getBlockPos(), 1, 4, 4, 3, you.getBlockPos(), who.getHeight())) == null || place3.equals(who.getBlockPos())) {
            this.ended(who);
            return;
        }
        this.onPrepStep(Step.LEFT_PLACE_TOWARD_YOU_DAT);
        this.tick2 = 0;
        who.hurry(true);
        if (!this.sentOff2(who, place3)) {
            this.ended(who);
        }
    }

    private Set<String> youArrivedHe() {
        return this.atYouDat ? Set.of() : Set.of("ты пришёл");
    }

    private void leftPlaceTowardYou(BoryaEntity who) {
        if (this.runIf(who)) {
            return;
        }
        if (!this.go2(who) || this.tick2 > 100) {
            this.ended(who);
        }
    }

    private void shoutedFromBurrow(BoryaEntity who, boolean quiet) {
        PlayerEntity you = Foe.player(who, 16.0);
        double far = you == null ? Double.MAX_VALUE : (double)you.distanceTo((Entity)who);
        long now2 = who.getEntityWorld().getTime();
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
            return;
        }
        this.nearestWith = -1L;
        if (far > 10.0 && this.towardBurrowWent) {
            if (!this.towardBurrowAlongSteppedTo) {
                McFriend.LOGGER.info("Боря: из норы тебе — «не уходи»");
                Remark.say2(who, Lines.FIGHT_NOT_LEAVE, this);
            }
            this.fromBurrowForgets();
        }
    }

    private void fromBurrowForgets() {
        this.towardBurrowWent = false;
        this.towardBurrowAlongSteppedTo = false;
        this.shoutedThere = false;
        this.shoutedHeThere = false;
        this.nearestWith = -1L;
    }

    private boolean homeSelf2(BoryaEntity who, ServerWorld world3) {
        Set<BlockPos> place2 = Foe.homeNearby(who, world3);
        BlockPos place3 = Burrow.middleHome(place2);
        if (place3 == null) {
            return false;
        }
        this.home = place2;
        this.selfHome = true;
        this.mob = null;
        this.onPrepStep(Step.HOME2);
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

    private void exit(BoryaEntity who, ServerWorld world3) {
        if (who.burrowStands() && who.enemy().aim(who) != null && this.inBox(who, world3, who.enemy().aim(who), false)) {
            McFriend.LOGGER.info("Боря: выходил из коробки — снова нацелился, закрываюсь");
            return;
        }
        if (!Burrow.opens2(who, world3, this)) {
            this.lieDown(who);
            return;
        }
        this.lying2 = false;
        who.setPose(EntityPose.STANDING);
        PlayerEntity you = Foe.player(who, 7.0);
        if (you != null && !Foe.youBrawl(you)) {
            List<MobEntity> angry2 = who.enemy().byBurrow(who, you);
            if (!angry2.isEmpty()) {
                this.run(who, angry2.get(0), null);
            } else {
                this.climbedOutTowardYou(who, world3, you);
            }
            return;
        }
        this.escaped(who);
    }

    private void away(BoryaEntity who) {
        MobEntity offFrom;
        BlockPos sheltered2;
        MobEntity arrow2 = who.enemy().arrow2(who);
        BlockPos blockPos = sheltered2 = arrow2 != null ? Foe.sheltered2(who, arrow2) : null;
        if (sheltered2 != null) {
            McFriend.LOGGER.info("Боря: стреляют — в укрытие {}", sheltered2.toShortString());
            Remark.say2(who, Lines.FIGHT_ARROW, this);
            this.mob = arrow2;
            this.onPrepStep(Step.SHELTERED);
            this.tick2 = 0;
            this.calmWith = -1L;
            who.withoutShovel(true);
            who.runsAway(true);
            this.sentOff2(who, sheltered2);
            return;
        }
        MobEntity mobEntity = offFrom = this.mob != null && this.mob.isAlive() ? this.mob : who.enemy().aim(who);
        if (offFrom == null) {
            this.ended(who);
            return;
        }
        this.mob = offFrom;
        this.onPrepStep(Step.AWAY);
        this.tick2 = 0;
        BlockPos goals2 = Foe.awayOffFrom(who, offFrom, 14.0, this.awayShift);
        who.withoutShovel(true);
        who.runsAway(true);
        this.awayIn = who.getEntityWorld().getTime();
        if (goals2 != null) {
            this.driven = false;
            this.lookOnPrep(who, null);
            this.sentOff2(who, goals2);
        } else {
            this.nowhere(who);
        }
    }

    private void nowhere(BoryaEntity who) {
        ServerWorld world3 = (ServerWorld)who.getEntityWorld();
        boolean wasThere = this.driven;
        this.driven = true;
        this.whereTo = null;
        if (this.inBox(who, world3, this.mob != null && this.mob.isAlive() ? this.mob : who.enemy().aim(who), false)) {
            return;
        }
        if (world3.getTime() >= this.burrowAgainIn && this.burrowed2(who, world3, false)) {
            this.sayBurrowed = true;
            return;
        }
        who.runsAway(false);
        if (!wasThere) {
            McFriend.LOGGER.info("Боря: бежать прочь некуда, зарыться негде — стою, гляжу на него");
        }
    }

    private void byRun(BoryaEntity who) {
        long now2 = who.getEntityWorld().getTime();
        MobEntity aim = who.enemy().aim(who);
        if (aim != null || who.wounded() && who.enemy().nearest2(who, 16.0) != null) {
            boolean close;
            boolean thinks;
            this.calmWith = -1L;
            if (aim != null && who.isOnGround() && (double)aim.distanceTo((Entity)who) >= 8.0 && (this.inBox(who, (ServerWorld)who.getEntityWorld(), aim, true) || this.onPrepPillar(who, (ServerWorld)who.getEntityWorld(), aim))) {
                return;
            }
            boolean go2 = this.go2(who);
            boolean bl = thinks = go2 && who.getRoute().isEmpty();
            if (go2 && !thinks) {
                this.awayShift = 0;
            }
            MobEntity angry = aim != null ? aim : who.enemy().nearest2(who, 16.0);
            boolean bl2 = close = angry != null && (double)angry.distanceTo((Entity)who) < 4.0;
            if (!go2 && !this.driven && close && this.whereTo != null && who.getPos().distanceTo(Vec3d.ofBottomCenter((Vec3i)this.whereTo)) > 1.6) {
                this.nowhere(who);
                if (this.step2 != Step.AWAY) {
                    return;
                }
            }
            if (this.driven && close) {
                if (now2 - this.awayIn >= 20L) {
                    this.awayIn = now2;
                    this.nowhere(who);
                    if (this.step2 != Step.AWAY) {
                        return;
                    }
                }
                if (who.canSee((Entity)angry)) {
                    Gaze.eye3(who, (Entity)angry);
                    this.look = angry;
                }
                return;
            }
            if (!go2 && now2 - this.awayIn >= 20L || thinks && now2 - this.awayIn >= (long)Math.min(80, 10 << this.awayShift)) {
                if (thinks) {
                    this.awayShift = (this.awayShift + 1) % AWAY_FAN.length;
                }
                this.mob = aim != null ? aim : this.mob;
                this.away(who);
            }
            return;
        }
        if (this.calmWith < 0L) {
            this.calmWith = now2;
        }
        if (now2 - this.calmWith >= (long)Foe.calm(who)) {
            this.escaped(who);
        }
    }

    private boolean thunder(BoryaEntity who, ServerWorld world3) {
        boolean familiar;
        long now2 = world3.getTime();
        Ears.Sound BLAST = who.ears().found(now2, z2 -> z2.thisName((RegistryEntry.Reference<GameEvent>)GameEvent.EXPLODE));
        if (BLAST == null) {
            return false;
        }
        boolean bl = familiar = BLAST.who2() instanceof CreeperEntity && who.enemy().remembers(BLAST.who2().getUuid());
        if (familiar && !Boom.dangerousNearby(who) && !this.claims(who)) {
            McFriend.LOGGER.info("Боря: рванул крипер, больше никого — гляну, где рванул ({})", this.step2.label);
            PlayerEntity you = Foe.player(who, 16.0);
            if (you != null) {
                who.afterBrawl(you);
            } else {
                who.blewPast();
            }
            who.enemy().forgetsBrawl();
            this.ended(who);
            return true;
        }
        who.ears().take2(now2, z2 -> z2 == BLAST);
        McFriend.LOGGER.info("Боря: грохнуло в бою — вздрогнул ({})", this.step2.label);
        Boom.flinchBorya(who, BLAST.where());
        return false;
    }

    private boolean shieldOffFromCreeper(BoryaEntity who) {
        CreeperEntity toward;
        MobEntity creeper = who.enemy().hisses(who, 6.0);
        if (creeper == null || creeper instanceof CreeperEntity && Fight.willManage(who, toward = (CreeperEntity)creeper) || !Gear.canShield(who) || !who.gear().tookOutShield(who)) {
            who.lowerItShield();
            return false;
        }
        if (this.go2(who)) {
            who.stop();
        }
        Fear.body(who, (Entity)creeper);
        who.eyes().look2((Entity)creeper);
        who.liftsShield();
        return true;
    }

    private void offFromCreeper(BoryaEntity who, MobEntity creeper) {
        McFriend.LOGGER.info("Боря: крипер шипит в {} бл — прочь", String.format(Locale.ROOT, "%.1f", Float.valueOf(creeper.distanceTo((Entity)who))));
        this.onPrepStep(Step.OFF_FROM_CREEPER);
        this.mob = creeper;
        this.tick2 = 0;
        Remark.say2(who, Lines.FIGHT_CREEPER, this);
        who.withoutShovel(true);
        who.runsAway(true);
        who.eyes().release2();
        this.offFromCreeperFeet(who, creeper);
    }

    private void offFromCreeperFeet(BoryaEntity who, MobEntity creeper) {
        BlockPos goals2 = Foe.awayOffFrom(who, creeper, 11.0, 0);
        if (goals2 != null) {
            this.sentOff2(who, goals2);
        }
    }

    private void offFromCreeper(BoryaEntity who) {
        boolean far;
        MobEntity creeper = this.mob;
        boolean bl = far = creeper == null || !creeper.isAlive() || (double)creeper.distanceTo((Entity)who) >= 8.0;
        if (far || !Enemies.hisses(creeper) || this.tick2 > 120) {
            MobEntity aim = who.enemy().aim(who);
            if (aim != null && aim != creeper) {
                this.run(who, aim, null);
            } else if (creeper != null && creeper.isAlive() && Threat.onPrepWhomGen(creeper) == who && !far) {
                this.run(who, creeper, null);
            } else {
                this.escaped(who);
            }
            return;
        }
        if (!this.go2(who) && this.maySend(who)) {
            this.offFromCreeperFeet(who, creeper);
        }
    }

    static MobEntity summoner(BoryaEntity who) {
        EvokerEntity nearest2 = null;
        double nearest = Double.MAX_VALUE;
        for (EvokerEntity m2 : who.getEntityWorld().getEntitiesByClass(EvokerEntity.class, who.getBoundingBox().expand(22.0), m -> m.isAlive() && m.getTarget() != null)) {
            double d3 = m2.distanceTo((Entity)who);
            if (!(d3 <= 22.0) || !(d3 < nearest) || Fight.willTake(who, (MobEntity)m2)) continue;
            nearest2 = m2;
            nearest = d3;
        }
        return nearest2;
    }

    private void offFromSummoner(BoryaEntity who, MobEntity m) {
        if (this.step2 != Step.OFF_FROM_SUMMONER) {
            this.offFromSummonerFar = 26.0;
            this.offFromSummonerHit = who.getLastAttackedTime();
            McFriend.LOGGER.info("Боря: вызыватель в {} бл — отхожу от клыков", String.format(Locale.ROOT, "%.1f", Float.valueOf(m.distanceTo((Entity)who))));
        }
        this.onPrepStep(Step.OFF_FROM_SUMMONER);
        this.mob = m;
        this.tick2 = 0;
        who.runsAway(true);
        who.eyes().release2();
        this.offFromSummonerFeet(who, m);
    }

    private void offFromSummonerFeet(BoryaEntity who, MobEntity m) {
        double more = Math.max(4.0, this.offFromSummonerFar - (double)m.distanceTo((Entity)who) + 2.0);
        BlockPos goals2 = Foe.awayOffFrom(who, m, more, 0);
        if (goals2 != null) {
            this.sentOff2(who, goals2);
        }
    }

    private void leavingOffFromSummoner(BoryaEntity who) {
        EvokerEntity summoner;
        MobEntity m;
        Enemies enemy = who.enemy();
        MobEntity creeper = enemy.hisses(who, 8.0);
        if (creeper != null) {
            this.offFromCreeper(who, creeper);
            return;
        }
        MobEntity other = Foe.summoner(who);
        if (other != null) {
            this.mob = other;
        }
        if (!((m = this.mob) instanceof EvokerEntity) || !(summoner = (EvokerEntity)m).isAlive() || summoner.getEntityWorld() != who.getEntityWorld() || (double)summoner.distanceTo((Entity)who) > 48.0 || summoner.getTarget() == null && (double)summoner.distanceTo((Entity)who) > 22.0) {
            McFriend.LOGGER.info("Боря: вызывателя не стало — дальше как было");
            who.runsAway(false);
            this.ended(who);
            return;
        }
        if (who.getLastAttackedTime() != this.offFromSummonerHit && who.getAttacker() instanceof EvokerEntity) {
            this.offFromSummonerHit = who.getLastAttackedTime();
            this.offFromSummonerFar = Math.min(42.0, this.offFromSummonerFar + 8.0);
            McFriend.LOGGER.info("Боря: клыки задели и тут — отхожу дальше, на {} бл", ((int)this.offFromSummonerFar));
            who.runsAway(true);
            this.offFromSummonerFeet(who, (MobEntity)summoner);
            return;
        }
        if ((double)summoner.distanceTo((Entity)who) >= this.offFromSummonerFar - 2.0) {
            if (this.go2(who)) {
                who.stop();
            }
            who.runsAway(false);
            who.eyes().look2((Entity)summoner);
            return;
        }
        if (!this.go2(who) && this.maySend(who)) {
            who.runsAway(true);
            this.offFromSummonerFeet(who, (MobEntity)summoner);
        }
    }

    static BlockPos awayOffFrom(BoryaEntity who, MobEntity offFrom, double far, int shift) {
        double dz;
        double dx = who.getX() - offFrom.getX();
        double corner2 = Math.hypot(dx, dz = who.getZ() - offFrom.getZ()) < 0.01 ? who.getEntityWorld().random.nextDouble() * Math.PI * 2.0 : Math.atan2(dz, dx);
        for (double howMany : new double[]{far, far * 0.7}) {
            for (int i = shift; i < AWAY_FAN.length; ++i) {
                double whereTo = corner2 + AWAY_FAN[i];
                int x = MathHelper.floor((double)(who.getX() + Math.cos(whereTo) * howMany));
                int z = MathHelper.floor((double)(who.getZ() + Math.sin(whereTo) * howMany));
                BlockPos cell = Spots.ground((BlockView)who.getEntityWorld(), x, z, who.getBlockPos().getY(), 8, 8, who.getHeight());
                if (cell == null || !(Vec3d.ofBottomCenter((Vec3i)cell).distanceTo(offFrom.getPos()) >= howMany - 1.0)) continue;
                return cell;
            }
        }
        return null;
    }

    private static BlockPos sheltered2(BoryaEntity who, MobEntity arrow2) {
        BlockPos better = null;
        double nearest = Double.MAX_VALUE;
        Vec3d eye2 = new Vec3d(arrow2.getX(), arrow2.getEyeY(), arrow2.getZ());
        for (int dx = -10; dx <= 10; ++dx) {
            for (int dz = -10; dz <= 10; ++dz) {
                Vec3d lower;
                BlockPos cell;
                double far = dx * dx + dz * dz;
                if (far > 100.0 || far >= nearest || (cell = Spots.ground((BlockView)who.getEntityWorld(), who.getBlockPos().getX() + dx, who.getBlockPos().getZ() + dz, who.getBlockPos().getY(), 3, 3, who.getHeight())) == null || Vec3d.ofBottomCenter((Vec3i)cell).distanceTo(arrow2.getPos()) < 4.0 || !Foe.closes2(who, eye2, (lower = Vec3d.ofBottomCenter((Vec3i)cell)).add(0.0, (double)who.getStandingEyeHeight(), 0.0), arrow2) || !Foe.closes2(who, eye2, lower.add(0.0, (double)who.getHeight() * 0.5, 0.0), arrow2)) continue;
                nearest = far;
                better = cell;
            }
        }
        return better;
    }

    private static boolean closes2(BoryaEntity who, Vec3d offFrom, Vec3d to, MobEntity arrow2) {
        return who.getEntityWorld().raycast(new RaycastContext(offFrom, to, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, (Entity)arrow2)).getType() != HitResult.Type.MISS;
    }

    private void inSheltered(BoryaEntity who) {
        BlockPos other;
        long now2 = who.getEntityWorld().getTime();
        MobEntity arrow2 = who.enemy().arrow2(who);
        MobEntity aim = who.enemy().aim(who);
        if (aim != null && (double)aim.distanceTo((Entity)who) < 3.0) {
            this.mob = aim;
            this.away(who);
            return;
        }
        if (arrow2 == null && aim == null) {
            if (this.calmWith < 0L) {
                this.calmWith = now2;
            }
            if (now2 - this.calmWith >= (long)Foe.calm(who)) {
                this.escaped(who);
            }
            return;
        }
        this.calmWith = -1L;
        if (arrow2 != null && !this.go2(who) && this.tick2 % 20 == 0 && (other = Foe.sheltered2(who, arrow2)) != null && !other.equals(this.whereTo)) {
            who.runsAway(true);
            this.sentOff2(who, other);
        }
        if (!this.go2(who)) {
            who.runsAway(false);
            this.lookOnPrep(who, arrow2 != null ? arrow2 : aim);
        }
    }

    private void diggingOut(BoryaEntity who, ServerWorld world3) {
        if (!Burrow.opens2(who, world3, this)) {
            this.lieDown(who);
            return;
        }
        this.lying2 = false;
        who.setPose(EntityPose.STANDING);
        if (this.atOnceNowGo) {
            this.atOnceNowGo = false;
            who.conduct(BoryaEntity.SeeOff.CONDUCT);
            McFriend.LOGGER.info("Боря: позвал колесом у норы — выкопался, идём");
            Remark.say2(who, Lines.FIGHT_I_WILL_GO, this);
            this.conductBegan(who);
            this.conduct2(who);
            return;
        }
        PlayerEntity nearby = Foe.player(who, 7.0);
        if (who.switched("ходить за мной") && nearby != null) {
            this.climbedOutTowardYou(who, world3, nearby);
            return;
        }
        if (Foe.toHome(who) <= homeSelf && this.homeSelf2(who, world3)) {
            McFriend.LOGGER.info("Боря: ночью в норе — ты пришёл, дом близко, бегу домой сам");
            Remark.say2(who, Lines.FIGHT_FROM_BURROW_HOME, this);
            return;
        }
        who.conduct(BoryaEntity.SeeOff.ASKED);
        this.onPrepStep(Step.ASKED);
        this.tick2 = 0;
        McFriend.LOGGER.info("Боря: ночью в норе — ты пришёл, выкопался, прошу {}", (who.home().home() != null ? "проводить" : "с тобой"));
        if (!who.throwName() || !Remark.say2(who, Lines.FIGHT_THROW2, this)) {
            Remark.say2(who, who.home().home() != null ? Lines.FIGHT_CONDUCT : Lines.FIGHT_WITH_BY_YOU, this);
        }
    }

    private void asked3(BoryaEntity who, ServerWorld world3) {
        if (this.runIf(who)) {
            this.askedAgain = true;
            return;
        }
        if (world3.isNight() && Foe.nobodyWiggle(world3)) {
            return;
        }
        PlayerEntity you = Foe.player(who, 24.0);
        if (!world3.isNight() || you == null) {
            who.conduct(BoryaEntity.SeeOff.NO);
            if (world3.isNight()) {
                McFriend.LOGGER.info("Боря: ты ушёл, не ответив — зарываюсь обратно");
                this.inBurrow2(who, world3, false);
            } else {
                this.ended(who);
            }
            return;
        }
        Gaze.eye3(who, (Entity)you);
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
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static boolean inBurrow(BoryaEntity who) {
        Task task = who.tasks().current();
        if (!(task instanceof Foe)) return false;
        Foe task2 = (Foe)task;
        if (task2.step2 == Step.IN_BURROW) return true;
        if (task2.step2 != Step.IN_BOX) return false;
        return true;
    }

    private void conductBegan(BoryaEntity who) {
        this.toHomeAtFirst = Foe.toHome(who);
        this.notThereToWillSay = false;
        this.conductWith = who.getEntityWorld().getTime();
    }

    private static double toHome(BoryaEntity who) {
        HomeMemory.Home home = who.home().home();
        return home == null ? Double.MAX_VALUE : Math.hypot(who.getX() - home.x(), who.getZ() - home.z());
    }

    private static boolean homeWhole(HomeMemory.Home home) {
        return home != null && (home.chance() > 0.0 || home.spendsNight());
    }

    private void refreshHome(BoryaEntity who, ServerWorld world3) {
        HomeMemory.Home d3 = who.home().home();
        if (d3 == this.homeConduct) {
            return;
        }
        boolean wasThereEmpty = this.home.isEmpty();
        this.homeConduct = d3;
        Set<BlockPos> set = this.home = Foe.homeWhole(d3) ? Burrow.placeHome(who, world3, Double.MAX_VALUE) : Set.of();
        if (wasThereEmpty && !this.home.isEmpty()) {
            this.toHomeAtFirst = Foe.toHome(who);
            this.notThereToWillSay = false;
            McFriend.LOGGER.info("Боря: провожаешь — дом появился, мест {}", this.home.size());
        } else if (!wasThereEmpty && this.home.isEmpty()) {
            McFriend.LOGGER.info("Боря: провожаешь — дома больше нет, иду с тобой дальше");
        }
    }

    private boolean homeStands(BoryaEntity who, ServerWorld world3) {
        PlayerEntity playerEntity = Foe.player(who, 64.0);
        if (playerEntity instanceof ServerPlayerEntity) {
            ServerPlayerEntity you = (ServerPlayerEntity)playerEntity;
            who.home().check(who, you);
        }
        this.refreshHome(who, world3);
        return !this.home.isEmpty();
    }

    private void conduct2(BoryaEntity who) {
        ServerWorld world3 = (ServerWorld)who.getEntityWorld();
        this.homeConduct = who.home().home();
        this.home = Foe.homeWhole(this.homeConduct) ? Burrow.placeHome(who, world3, Double.MAX_VALUE) : Set.of();
        this.onPrepStep(Step.CONDUCT);
        this.tick2 = 0;
        this.whereTo = null;
        this.conductWas = null;
        this.conductWent = null;
        if (this.toHomeAtFirst < 0.0) {
            this.conductBegan(who);
        }
        this.freely(who);
    }

    private void conduct(BoryaEntity who, ServerWorld world3) {
        boolean gettingUp;
        double went;
        MobEntity offFromWhomGen;
        Set<String> mark2;
        Enemies enemy;
        MobEntity newName;
        if (this.runIf(who)) {
            return;
        }
        if (Sleep.youLayDown(world3, who)) {
            this.conductEnded(who);
            McFriend.LOGGER.info("Боря: провожал — ты лёг, ложусь и я");
            who.throwName(false);
            this.ended(who);
            return;
        }
        this.refreshHome(who, world3);
        if (this.home.contains(who.getBlockPos()) && this.homeStands(who, world3) && this.home.contains(who.getBlockPos())) {
            this.conductEnded(who);
            McFriend.LOGGER.info("Боря: проводил — дома");
            who.throwName(false);
            Remark.say2(who, Lines.FIGHT_STEPPED_TO, this);
            this.ended(who);
            return;
        }
        if (!world3.isNight()) {
            this.conductEnded(who);
            McFriend.LOGGER.info("Боря: провожал — утро, дальше сам");
            who.throwName(false);
            Remark.say2(who, Lines.FIGHT_MORNING, this, Foe.sky(who));
            this.ended(who);
            return;
        }
        if (Foe.nobodyWiggle(world3)) {
            return;
        }
        PlayerEntity you = Foe.player(who, 64.0);
        if (you == null || (double)you.distanceTo((Entity)who) > 24.0) {
            this.conductEnded(who);
            McFriend.LOGGER.info("Боря: провожал — ты ушёл, не успел; зарываюсь");
            PlayerEntity far = world3.getClosestPlayer(who.getX(), who.getY(), who.getZ(), 512.0, EntityPredicates.EXCEPT_SPECTATOR);
            if (far != null) {
                far.sendMessage((Text)new TranslatableText((String)"mcfriend.escort.lost", (Object[])new Object[]{who.getBlockPos().getX(), who.getBlockPos().getY(), who.getBlockPos().getZ()}), false);
                who.throwName(far.isAlive());
            }
            this.inBurrow2(who, world3, false);
            return;
        }
        if (!this.home.isEmpty() && Foe.toHome(who) <= homeSelfConduct && Foe.quietNearby(who) && this.homeStands(who, world3) && this.homeSelf2(who, world3)) {
            this.conductEnded(who);
            McFriend.LOGGER.info("Боря: провожал — дом рядом, дальше сам");
            Remark.say2(who, Lines.FIGHT_FAR_SELF, this);
            return;
        }
        if (!this.notThereToWillSay && !this.home.isEmpty() && Foe.toHome(who) >= this.toHomeAtFirst + 16.0) {
            this.notThereToWillSay = true;
            McFriend.LOGGER.info("Боря: провожаешь не к дому — спрашиваю");
            Remark.say2(who, Lines.FIGHT_NOT_THERE_TO, this);
        }
        if (who.getEntityWorld().getTime() - this.conductWith >= 600L) {
            Remark.say2(who, Lines.FIGHT_ALONG_ROAD, this, Foe.sky(who));
        }
        if ((newName = (enemy = who.enemy()).newName(who)) != null) {
            enemy.noticed(newName);
            Foe.flinch(who, newName);
            if (!Buildings.noticed(who, newName, this)) {
                Remark.say2(who, Lines.FIGHT_NOTICED, this, Foe.noticedMark(who, newName));
            }
        }
        if ((offFromWhomGen = Foe.backsAway2(who)) != null) {
            McFriend.LOGGER.info("Боря: провожаешь — злой рядом, пячусь, как без проводов");
            this.backsAway2(who, offFromWhomGen);
            return;
        }
        if (who.isTouchingWater() && !Tiredness.tired(who)) {
            who.swimmingTo(who.getEntityWorld().getTime() + 40L);
        }
        if (this.tick2 % 5 != 0 || !this.maySend(who) && !this.go2(who)) {
            return;
        }
        long now2 = who.getEntityWorld().getTime();
        Vec3d youNow = you.getPos();
        boolean stand = true;
        if (this.conductWas != null && now2 > this.conductWasIn && (went = Math.hypot(youNow.x - this.conductWas.x, youNow.z - this.conductWas.z)) / (double)(now2 - this.conductWasIn) >= 0.04) {
            stand = false;
            this.conductWent = new Vec3d(youNow.x - this.conductWas.x, 0.0, youNow.z - this.conductWas.z);
        }
        this.conductWas = youNow;
        this.conductWasIn = now2;
        if (stand && (double)who.distanceTo((Entity)you) <= 3.0) {
            return;
        }
        BlockPos place3 = Foe.nearbyWithYou(who, you, 2.0, stand ? null : this.conductWent);
        if (place3 == null) {
            return;
        }
        boolean droveOff = this.whereTo == null || place3.getSquaredDistance((Vec3i)this.whereTo) > 2.25;
        boolean bl = gettingUp = !this.go2(who) && who.getPos().distanceTo(Vec3d.ofBottomCenter((Vec3i)place3)) > 1.2;
        if ((droveOff || gettingUp) && this.maySend(who)) {
            who.hurry(true);
            who.caughtUp(you.isSprinting() || (double)who.distanceTo((Entity)you) > 6.0);
            who.eyes().release2();
            this.sentOff2(who, place3);
        }
    }

    private static Set<String> sky(BoryaEntity who) {
        HashSet<String> mark2 = new HashSet<String>();
        if (!who.getEntityWorld().isRaining() && !who.getEntityWorld().isThundering()) {
            mark2.add("ясно");
        }
        mark2.add(who.getEntityWorld().isSkyVisible(new BlockPos(new BlockPos(who.getX(), who.getEyeY(), who.getZ()))) ? "не под крышей" : "под крышей");
        return mark2;
    }

    private static Set<String> noticedMark(BoryaEntity who, MobEntity m) {
        HashSet<String> mark2 = new HashSet<String>(Enemies.aboutIt(m));
        if (Foe.toHome(who) <= 24.0) {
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

    private static BlockPos nearbyWithYou(BoryaEntity who, PlayerEntity you, double fromTheSide) {
        Vec3d gaze = you.getRotationVec(1.0f);
        if (Math.hypot(gaze.x, gaze.z) < 0.01) {
            gaze = new Vec3d(who.getX() - you.getX(), 0.0, who.getZ() - you.getZ());
        }
        return Foe.nearbyWithYou(who, you, fromTheSide, gaze);
    }

    private static BlockPos nearbyWithYou(BoryaEntity who, PlayerEntity you, double fromTheSide, Vec3d move2) {
        double bZ;
        double bX;
        double inZ;
        double inX = move2 == null ? 0.0 : move2.x;
        double length = Math.hypot(inX, inZ = move2 == null ? 0.0 : move2.z);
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
        int x = MathHelper.floor((double)(you.getX() + bX * fromTheSide));
        int z = MathHelper.floor((double)(you.getZ() + bZ * fromTheSide));
        BlockPos shoulder = Spots.ground((BlockView)who.getEntityWorld(), x, z, you.getBlockPos().getY(), 3, 3, who.getHeight());
        if (shoulder != null) {
            return shoulder;
        }
        BlockPos nearby = Spots.near((BlockView)who.getEntityWorld(), Spots.of(who.getEntityWorld()), you.getBlockPos(), 2, 4, 4, 3, who.getBlockPos(), who.getHeight());
        if (nearby != null) {
            return nearby;
        }
        BlockPos feet = you.getBlockPos();
        for (BlockPos water : List.of(feet, feet.down())) {
            if (!Terrain.wet(who.getEntityWorld().getBlockState(water))) continue;
            BlockPos top = water;
            while (Terrain.wet(who.getEntityWorld().getBlockState(top.up()))) {
                top = top.up();
            }
            return top;
        }
        return null;
    }

    private void escaped(BoryaEntity who) {
        McFriend.LOGGER.info("Боря: опасность кончилась ({})", this.step2.label);
        PlayerEntity you = Foe.player(who, 16.0);
        if (you != null && Foe.youBrawl(you)) {
            who.afterBrawl(you);
            who.enemy().forgetsBrawl();
        } else if (!Remark.say2(who, Lines.FIGHT_ESCAPED, this)) {
            who.eyes().antic(9, 1.0f);
        }
        this.ended(who);
    }

    static boolean youBrawl(PlayerEntity you) {
        return you.getAttacking() instanceof Monster && you.age - you.getLastAttackTime() <= 100;
    }

    private static boolean nobodyWiggle(ServerWorld world3) {
        return world3.getServer().getPlayerManager().getCurrentPlayerCount() == 0;
    }

    static PlayerEntity player(BoryaEntity who, double far) {
        if (who.mine().youUnreachable()) {
            return null;
        }
        return who.getEntityWorld().getClosestPlayer(who.getX(), who.getY(), who.getZ(), far, who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2) && who2.isAlive());
    }

    static boolean nearbyWithYou(BoryaEntity who) {
        return Foe.player(who, 8.0) != null;
    }

    static enum Step {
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

        private Step(String label) {
            this.label = label;
        }
    }

    private static final class Search {
        final List<MobEntity> angry2 = new ArrayList<MobEntity>();
        final List<BlockPos> where = new ArrayList<BlockPos>();
        final Set<BlockPos> past;
        final List<Breach.Result> door = new ArrayList<Breach.Result>();
        int falls = 3;
        int flood;
        int cell2;
        long ns;

        Search(BoryaEntity who, Set<BlockPos> notLeftPlace) {
            this.past = new HashSet<BlockPos>(notLeftPlace);
            for (MobEntity m : who.enemy().angry2()) {
                if (!m.isAlive() || !who.enemy().know(m)) continue;
                this.angry2.add(m);
                this.where.add(m.getBlockPos());
                this.falls = Math.max(this.falls, m.getSafeFallDistance());
            }
        }

        void accountFor(MobEntity m) {
            if (!this.angry2.contains(m)) {
                this.angry2.add(m);
                this.where.add(m.getBlockPos());
                this.falls = Math.max(this.falls, m.getSafeFallDistance());
            }
        }
    }
}

