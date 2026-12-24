package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Breaking;
import net.donila.friend.move.Heat;
import net.donila.friend.move.Surface;
import net.donila.friend.move.Terrain;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class HimselfIntoMine implements Task {
    static final int RANK = 2;
    public static final String NAME = "в своей шахте";
    private static final int DRIVE = 6;
    private static final int SWING = 6;
    private static final int SEARCH_BEHIND_TICK = 1000;
    private static final int WILL_REACH = 300;
    private static final int NOT_STEPPED_TO = 3;
    private static final double YOU_NEARBY = 60.0;
    private static final double OFF_FROM_HOME = 36.0;
    private static final double OFF_FROM_HOME_TO = 64.0;
    private static final double WITHOUT_HOME_OFF_FROM = 6.0;
    private static final double WITHOUT_HOME_TO = 24.0;
    private static final double HUNGER = 3.0;
    private boolean ended;
    private String what = "";
    private int trip = -1;
    private BlockPos go2;
    private int sentOffIn;
    private int notSteppedTo;
    private Route searching;
    private final Deque<BlockPos> plan = new ArrayDeque<>();
    private int withoutRoute;
    private BlockPos candidate;
    private final Set<Long> badPlace = new HashSet<>();
    private final List<BlockPos> notWillReach = new ArrayList<>();
    private static final double NOT_WILL_REACH_NEARBY = 12.0;
    private static final int NOT_WILL_REACH_PLACE = 4;
    private long placeTrip = -1L;
    private Set<Long> back;
    private ArrayDeque<BlockPos> backQueue;
    private long backTrip = -1L;
    private boolean backReady;
    private int backTick;
    private static final int BACK_CELL = 40000;
    private static final int BACK_BEHIND_TICK = 500;
    private long hungerWith = -1L;
    private static final long HUNGER_WAIT = 600L;
    private Mines mines2;
    private Pickaxe.Vein minesOreVein;
    private int minesWith;
    private int minesWas;
    public static volatile boolean withoutMinesOnPrepWall;
    private static final int MINES_NOT_LONG = 4800;
    private BlockPos beat2;
    private double made;
    private int swing;
    private int inspectsOnPrep = -2;
    private boolean getsOut2;
    private Passage passageSearching;
    private final Deque<BlockPos> passage = new ArrayDeque<>();
    private int moveIn = -1000;
    private int passageNotEarly;
    private int passageFailures;
    private boolean passageDig;
    private int passageNo;
    private boolean withoutPassage;
    private int onPrepFloorN = -1;
    private Outing outing;
    private final Set<BlockPos> steppedTo2 = new HashSet<>();
    private BlockPos windowLook;
    private boolean springy;
    private final boolean[] storeyPassed = new boolean[3];
    private BlockPos inspectsThere;
    private int bridge;
    private boolean slippedUnder;
    private static final int BRIDGE = 10;
    private static final int EMPTY_ON_PREP_FLOOR_N = 100;
    private int empty;
    private BlockPos interruptedWhere;
    private int interruptedStorey = -1;
    private boolean interruptedInCave;
    private long droveAwayIn = -4611686018427387904L;
    public static volatile boolean WITHOUT_MANY_ANGRY;
    private static final int OFF_FROM_ANGRY_NOT_LONG = 200;
    private static final int OFF_FROM_ANGRY_NOT_OFTEN = 200;
    private BlockPos offFromAngryWhereTo;
    private int offFromAngryWith;
    private Mob offFromAngryOffFrom;
    private static final double OFF_FROM_ANGRY_HOLD = 24.0;
    private int offFromAngryNotEarly;
    private boolean offFromAngryBack;
    private static final int OFF_FROM_ANGRY_BACK = 1200;
    private BlockPos oreNotTake;
    static final int TURNED = 30;
    static final long TURNED_NOT_OFTEN = 400L;
    static final int LOOK = 20;
    private final Map<UUID, Long> listen2 = new HashMap<>();
    private long turnedIn = -4611686018427387904L;
    private int listenTo = -1073741824;
    private Vec3 lookWhereTo;
    private int lookTo2;
    private static final int WITHOUT_DOES = 400;
    private static final int WITHOUT_DOES_ON_PREP_MOVE = 1800;
    private static final double TASK_STEP = 4.0;
    private int taskIn;
    private int placeIn;
    private Vec3 taskWhere;
    private int stuck;
    private static final double GUEST_NEAREST = 10.0;
    private static final double GUEST_NEARBY = 24.0;
    private static final double GUEST_STEP_AWAY = 12.0;
    private static final int GUEST_WAIT = 100;
    private Vec3 youWas;
    private int leave2;
    private static final String[] NOT_ENTRANCE = new String[]{
        "годится",
        "не земля",
        "песок или гравий",
        "под листвой",
        "не встать",
        "твои блоки рядом",
        "вода или лава рядом",
        "уже смотрел",
        "рядом с местом, куда не дошёл",
        "мир не загружен",
        "оттуда пешком назад не дойти"
    };
    private static final int[] BACK_STEP = new int[]{0, -1, 1, 2, 3};
    private BlockPos towardStep;
    private boolean towardStepEntrance;
    private BlockPos heatFor;
    private boolean heatThere;
    private String badWhySo = "";
    private BlockPos badWhere;
    private static final int BREAKDOWNS = 2;
    private boolean alongLadder;
    private int breakdowns;
    private int steppedToTo = -1;
    private int higherAll = Integer.MAX_VALUE;
    private int withoutLifts;
    private Direction straightSide;
    private int straightFailures;
    private static final int STRAIGHT_FAILURES = 8;
    // Ступень прямой лестницы держим, пока не встанем на неё или она не станет невозможной:
    // пересчёт от blockPosition() в прыжке давал новую цель каждые полсекунды.
    private BlockPos straightStep;
    private BlockPos straightFrom;
    private static final int STRAIGHT_STALL = 600;
    private static final int STRAIGHT_STALLS = 3;
    private int straightTop;
    private int straightGainedAt;
    private int straightCalledAt = -1;
    private int straightStalls;
    private int torchAt = -100;
    private static final int NOT_LIFTS = 600;
    public static volatile boolean WITHOUT_GUARDS_LIFTS;
    private BlockPos notRepairs;
    private BlockPos repairs2;
    private BlockPos edgeWillSay;
    private static final int FLOOR_NOT_LONG = 1200;
    private static final int FLOOR_BLOCK = 8;
    private int floorWith = -1;
    private int floorPlacesIn = -1073741824;
    private static final int WEAR_STONE = 4;
    private int stone;
    public static volatile boolean UP_ALONG_OLD;
    private int stone2 = 2;
    private BlockPos towardEdgeFromWhere;
    private int towardEdgeStands;
    private boolean pitWillSay;
    private boolean pickaxeWaitLogged;
    private boolean pickaxeAsked;
    private long pickaxeWaitTrip = -1L;
    private static final int EDGE_ASIDE = 3;
    private static final int EDGE_UP = 6;
    private static final int TOWARD_EDGE_TIME_N = 5;
    private static final double CARRY_TO_TO = 8.0;
    private static final int CARRY_NOT_LONG = 1800;
    private long carryWith = -1L;
    private long carryTrip = -1L;
    private final Parcel towardYouDat = new Parcel();

    @Override
    public String name() {
        return "в своей шахте";
    }

    @Override
    public int rank() {
        return 2;
    }

    @Override
    public String doing() {
        return this.what;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.level() instanceof ServerLevel world3 && !who.isSleeping() && !who.inFaint()) {
            OwnMine.Expedition p = who.ownMine().trip();
            if (p == null || Tiredness.rested(who)) {
                return false;
            } else {
                return p.step2 != OwnMine.Step.AT_MET ? true : world3.getGameTime() >= p.notEarly && you(world3, who, p) != null;
            }
        } else {
            return false;
        }
    }

    @Override
    public void begin(BoryaEntity who) {
        this.ended = false;
        this.what = "";
        this.trip = -1;
        this.go2 = null;
        this.notSteppedTo = 0;
        this.searching = null;
        this.plan.clear();
        if (this.offFromAngryWhereTo != null && (who.tickCount - this.offFromAngryWith > 200 || who.tickCount < this.offFromAngryWith)) {
            this.offFromAngryWhereTo = null;
            this.offFromAngryOffFrom = null;
        }

        if (this.offFromAngryBack && (who.tickCount - this.offFromAngryWith > 1200 || who.tickCount < this.offFromAngryWith)) {
            this.offFromAngryBack = false;
        }

        this.passageSearching = null;
        this.passage.clear();
        this.passageNotEarly = 0;
        this.passageFailures = 0;
        this.stone2 = 2;
        if (who.ownMine().trip() == null || who.ownMine().trip().step2 != OwnMine.Step.UP) {
            this.withoutPassage = false;
            this.passageNo = 0;
            this.straightSide = null;
            this.straightFailures = 0;
            this.straightStalls = 0;
        }

        this.straightStep = null;
        this.straightFrom = null;
        this.straightCalledAt = -1;

        this.withoutRoute = 0;
        this.candidate = null;
        this.mines2 = null;
        this.minesOreVein = null;
        this.beat2 = null;
        this.inspectsOnPrep = -2;
        this.getsOut2 = false;
        this.towardStep = null;
        this.onPrepFloorN = -1;
        this.springy = false;
        this.inspectsThere = null;
        this.windowLook = null;
        this.leave2 = 0;
        this.taskWhere = null;
        this.stuck = 0;
        this.alongLadder = false;
        this.breakdowns = 0;
        this.steppedToTo = -1;
        this.notRepairs = null;
        this.repairs2 = null;
        this.towardYouDat.reset();
        if (this.outing != null) {
            this.outing.back = true;
        }

        Arrays.fill(this.storeyPassed, false);
        OwnMine.Expedition p = who.ownMine().trip();
        if (p == null || p.began != this.carryTrip) {
            this.carryWith = -1L;
        }

        if (p != null) {
            McFriend.LOGGER
                .info(
                    "Боря: своя шахта — берусь за поход: шаг {}, руды {} из {} ({}/{}/{}), ступеней {}",
                    new Object[]{p.step2, p.all2(), p.norm, p.mines[0], p.mines[1], p.mines[2], who.ownMine().step().size()}
                );
        }
    }

    @Override
    public void end(BoryaEntity who) {
        this.interruptedWhere = who.blockPosition().immutable();
        this.interruptedStorey = this.onPrepFloorN >= 0 ? this.onPrepFloorN : who.ownMine().storeyWhere(who);
        this.interruptedInCave = this.outing != null;
        if (this.mines2 != null) {
            this.mines2.end(who);
            this.mines2 = null;
            this.minesOreVein = null;
        }

        this.floorWith = -1;
        who.pickaxe().selfOffFrom = null;
        this.stands2(who);
        who.onFoot(false);
        if (this.beat2 != null && who.level() instanceof ServerLevel world3) {
            world3.destroyBlockProgress(who.getId(), this.beat2, -1);
        }

        this.beat2 = null;
        this.searching = null;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended || who.ownMine().trip() == null;
    }

    @Override
    public void tick(BoryaEntity who) {
        if (who.level() instanceof ServerLevel world3) {
            OwnMine sh = who.ownMine();
            OwnMine.Expedition p = sh.trip();
            if (p == null) {
                this.ended = true;
            } else {
                OwnMine.DroveOff droveAway2 = sh.takeDroveAway();
                if (droveAway2 != null && (p.step2 == OwnMine.Step.DOWN || p.step2 == OwnMine.Step.UP)) {
                    this.afterDanger(who, world3, sh, p, droveAway2);
                }

                if (sh.upSelf() && p.step2 == OwnMine.Step.UP && !this.getsOut2) {
                    this.outing = null;
                    this.getsOut2 = true;
                    this.sentOffIn = who.tickCount - 20;
                }

                sh.window(this.outing == null ? null : this.outing.window);
                if (p.step2 != OwnMine.Step.UP) {
                    this.higherAll = Integer.MAX_VALUE;
                    this.withoutLifts = 0;
                }

                if (p.step2 != OwnMine.Step.DOWN) {
                    this.offFromAngryWhereTo = null;
                } else if (this.offFromAngry(who, world3, sh, p)) {
                    return;
                }

                if (!this.listen(who, world3)) {
                    if (p.step2 == OwnMine.Step.DOWN) {
                        this.illuminate(who, world3, sh);
                        this.guest(who, world3, p);
                        this.guards(who, world3, sh, p);
                    }

                    if (p.step2 == OwnMine.Step.DOWN || p.step2 == OwnMine.Step.PLACE) {
                        String timeTo = this.timeToHome(who, world3, p);
                        if (timeTo != null && (this.mines2 == null || !patience(timeTo))) {
                            this.home2(who, world3, sh, p, timeTo);
                        }
                    }

                    if ((p.step2 == OwnMine.Step.DOWN || p.step2 == OwnMine.Step.PLACE) && this.hungerWith >= 0L && this.waitFood(who, world3)) {
                        this.stands2(who);
                        this.what = "хочет есть, в шахту пока не идёт";
                        this.task2(who);
                    } else {
                        switch (p.step2) {
                            case PLACE:
                                this.place3(who, world3, sh, p);
                                break;
                            case DOWN:
                                this.down(who, world3, sh, p);
                                break;
                            case UP:
                                this.up(who, world3, sh, p);
                                break;
                            case FROM_GIVE:
                            case AT_MET:
                                this.fromGive(who, world3, sh, p);
                        }
                    }
                }
            }
        }
    }

    private boolean offFromAngry(BoryaEntity who, ServerLevel world3, OwnMine sh, OwnMine.Expedition p) {
        if (WITHOUT_MANY_ANGRY) {
            return false;
        }

        if (this.offFromAngryBack) {
            Mob offFrom = this.offFromAngryOffFrom;
            if (this.outing != null
                && !sh.place3(who.blockPosition())
                && offFrom != null
                && offFrom.isAlive()
                && offFrom.level() == world3
                && !(offFrom.distanceToSqr(who) > 576.0)
                && !AngryInMine.behindWall(who, offFrom)
                && who.tickCount - this.offFromAngryWith <= 1200) {
                int wallsWas = sh.wall2().size();
                if (who.tickCount % 5 == 0 && AngryInMine.filledIn(who, world3, offFrom)) {
                    McFriend.LOGGER
                        .info(
                            "Боря: своя шахта — уходил от злых из пещеры{}; я в {}",
                            sh.wall2().size() > wallsWas ? " и проход за собой заложил" : ": до меня они уже не дойдут",
                            who.blockPosition().toShortString()
                        );
                    this.offFromAngryBack = false;
                    this.stands2(who);
                    return true;
                }

                this.outing.back = true;
                this.task2(who);
                return false;
            }

            this.offFromAngryBack = false;
        }

        if (this.offFromAngryWhereTo == null) {
            if (who.tickCount % 10 == 0 && who.tickCount >= this.offFromAngryNotEarly) {
                Mob offFrom = AngryInMine.manyAngry(who, world3);
                if (offFrom == null) {
                    return false;
                } else {
                    int howMany = AngryInMine.angryNearby(who);
                    McFriend.LOGGER
                        .info(
                            "Боря: своя шахта — злых рядом {}, ближний {} в {} бл, на меня ещё никто не идёт: в пещеру не выхожу; я в {}, на ступени {} из {}",
                            new Object[]{
                                howMany,
                                offFrom.getType().getDescription().getString(),
                                String.format(Locale.ROOT, "%.1f", offFrom.distanceTo(who)),
                                who.blockPosition().toShortString(),
                                sh.whereI(who),
                                sh.step().size()
                            }
                        );
                    this.endedMines(who, world3, p, "рядом злые");
                    this.task2(who);
                    if (AngryInMine.filledIn(who, world3, offFrom)) {
                        this.stands2(who);
                        return true;
                    } else {
                        BlockPos whereTo = AngryInMine.whereToRun(who, world3, offFrom, true);
                        if (whereTo == null && this.outing != null && !sh.place3(who.blockPosition())) {
                            this.outing.back = true;
                            this.offFromAngryBack = true;
                            this.offFromAngryOffFrom = offFrom;
                            this.offFromAngryWith = who.tickCount;
                            McFriend.LOGGER
                                .info(
                                    "Боря: своя шахта — злых рядом {}, я в пещере, свой ход далеко: дальше не иду, по своим точкам назад к окну {}; я в {}",
                                    new Object[]{howMany, this.outing.window.toShortString(), who.blockPosition().toShortString()}
                                );
                            return false;
                        } else if (whereTo == null) {
                            this.notFilledIn(who, world3, sh, offFrom, "тут не заложить, и своего хода рядом нет");
                            return false;
                        } else {
                            this.offFromAngryWhereTo = whereTo;
                            this.offFromAngryOffFrom = offFrom;
                            this.offFromAngryWith = who.tickCount;
                            this.stands2(who);
                            this.what = "отходит от злых";
                            this.go(who, whereTo, true);
                            return true;
                        }
                    }
                }
            } else {
                return false;
            }
        } else {
            Mob offFrom = this.offFromAngryOffFrom;
            if (offFrom == null || !offFrom.isAlive() || offFrom.level() != world3 || offFrom.distanceToSqr(who) > 576.0 || AngryInMine.behindWall(who, offFrom)) {
                offFrom = AngryInMine.manyAngry(who, world3);
                this.offFromAngryOffFrom = offFrom;
            }

            if (offFrom == null) {
                McFriend.LOGGER
                    .info("Боря: своя шахта — отходил от злых, а они ушли или до меня не дойдут: дальше своим ходом; я в {}", who.blockPosition().toShortString());
                this.offFromAngryWhereTo = null;
                return false;
            }

            this.task2(who);
            boolean steppedTo2 = who.blockPosition().closerThan(this.offFromAngryWhereTo, 1.5) && !this.go2(who);
            int wallsWas = sh.wall2().size();
            if ((steppedTo2 || who.tickCount % 5 == 0) && AngryInMine.filledIn(who, world3, offFrom)) {
                McFriend.LOGGER
                    .info(
                        "Боря: своя шахта — отошёл от злых{}; я в {}",
                        sh.wall2().size() > wallsWas ? " и ход заложил" : ": до меня они уже не дойдут",
                        who.blockPosition().toShortString()
                    );
                this.stands2(who);
                this.offFromAngryWhereTo = null;
                return true;
            }

            if (steppedTo2 && who.tickCount - this.offFromAngryWith <= 200) {
                int k = sh.whereI(who);
                if (k < 0) {
                    k = sh.nearest2(who);
                }

                if (k > 0) {
                    this.offFromAngryWhereTo = sh.step().get(k - 1);
                    steppedTo2 = false;
                }
            }

            if (!steppedTo2 && who.tickCount - this.offFromAngryWith <= 200) {
                this.what = "отходит от злых";
                this.go(who, this.offFromAngryWhereTo, true);
                return true;
            } else {
                this.notFilledIn(who, world3, sh, offFrom, steppedTo2 ? "поднялся до входа, а заложить ход не вышло" : "отхожу дольше десяти секунд, а заложить ход не вышло");
                return false;
            }
        }
    }

    private void notFilledIn(BoryaEntity who, ServerLevel world3, OwnMine sh, Mob offFrom, String whySo) {
        BlockPos where = offFrom.blockPosition();
        sh.dangerous(where);
        sh.droveAway(where, List.of(), world3.getGameTime());
        this.offFromAngryWhereTo = null;
        this.offFromAngryNotEarly = who.tickCount + 200;
        McFriend.LOGGER
            .info(
                "Боря: своя шахта — злых рядом несколько, {}: место запомнил, туда не пойду; злой в {}, я в {}",
                new Object[]{whySo, where.toShortString(), who.blockPosition().toShortString()}
            );
    }

    static boolean listenSelf(BoryaEntity who) {
        return who.tasks().current() instanceof HimselfIntoMine || AngryInMine.own(who);
    }

    private boolean listen(BoryaEntity who, ServerLevel world3) {
        if (this.lookWhereTo != null && who.tickCount >= this.lookTo2) {
            Gaze.release2(who, this.lookWhereTo);
            this.lookWhereTo = null;
        }

        if (who.tickCount < this.listenTo) {
            this.what = "обернулся на звук";
            return true;
        }

        if (Underground.listenSelf(who)) {
            return false;
        }

        Enemies enemy = who.enemy();
        Mob m = enemy.heard(who);
        if (m == null) {
            return false;
        }

        enemy.lookedAround2(m);
        long now2 = world3.getGameTime();
        this.listen2.values().removeIf(whenName -> now2 - whenName > 600L);
        boolean know = this.listen2.containsKey(m.getUUID());
        Vec3 where = m.getEyePosition();
        double far = m.distanceTo(who);
        boolean nearest = far < 8.0;
        String who2 = m.getType().getDescription().getString();
        if (!know && now2 - this.turnedIn >= 400L && who.onGround() && !who.isInWater() && !who.onClimbable()) {
            this.listen2.put(m.getUUID(), now2);
            this.turnedIn = now2;
            this.listenTo = who.tickCount + 30;
            who.standsOnPrepSound2(30);
            who.eyes().antic(nearest ? 5 : 15, 1.0F);
            if (nearest) {
                who.eyes().flinch(where, 30);
            } else {
                who.eyes().lookedAround2(where, 30);
            }

            this.what = "обернулся на звук";
            McFriend.LOGGER
                .info(
                    "Боря: своя шахта — услышал злого — {} в {} бл: встал, оборачиваюсь{}",
                    new Object[]{who2, String.format(Locale.ROOT, "%.1f", far), nearest ? " рывком" : ""}
                );
            return true;
        } else {
            if (know) {
                this.listen2.put(m.getUUID(), now2);
            }

            if (nearest) {
                who.eyes().antic(5, 1.0F);
            }

            this.lookWhereTo = Gaze.inBoundPupil(who, where);
            this.lookTo2 = who.tickCount + 20;
            who.eyes().look(this.lookWhereTo);
            McFriend.LOGGER.info("Боря: своя шахта — услышал злого — {} в {} бл: гляжу на ходу", who2, String.format(Locale.ROOT, "%.1f", far));
            return false;
        }
    }

    private void task2(BoryaEntity who) {
        this.taskIn = who.tickCount;
        this.placeIn = who.tickCount;
        this.taskWhere = who.position();
        this.stuck = 0;
    }

    private void guards(BoryaEntity who, ServerLevel world3, OwnMine sh, OwnMine.Expedition p) {
        if (this.taskWhere != null && this.searching == null) {
            if (who.position().distanceTo(this.taskWhere) > 4.0) {
                this.placeIn = who.tickCount;
                this.taskWhere = who.position();
            }

            boolean stands = who.tickCount - this.placeIn >= 400;
            boolean walks = who.tickCount - this.taskIn >= 1800;
            if (stands || walks) {
                this.stuck++;
                McFriend.LOGGER
                    .info(
                        "Боря: своя шахта — застрял ({} раз): {} с без дела ({}), делал «{}», шёл к {}, я в {}, на ступени {} из {}, низ {}, трасса {} ступеней, жила {}, вылазка {}",
                        new Object[]{
                            this.stuck,
                            (who.tickCount - this.taskIn) / 20,
                            stands ? "на одном месте" : "на ходу",
                            this.what,
                            this.go2 == null ? "—" : this.go2.toShortString(),
                            who.blockPosition().toShortString(),
                            sh.whereI(who),
                            sh.step().size(),
                            sh.exists() ? sh.lower().toShortString() : "—",
                            this.plan.size(),
                            this.mines2 != null,
                            this.outing != null
                        }
                    );
                if (this.stuck >= 2) {
                    this.home2(who, world3, sh, p, "застрял");
                } else {
                    this.endedMines(who, world3, p, "застрял");
                    this.stands2(who);
                    this.go2 = null;
                    this.notSteppedTo = 0;
                    this.plan.clear();
                    this.inspectsOnPrep = -2;
                    this.inspectsThere = null;
                    this.onPrepFloorN = -1;
                    if (this.outing != null) {
                        this.outing.back = true;
                    }

                    this.taskIn = who.tickCount;
                    this.placeIn = who.tickCount;
                    this.taskWhere = who.position();
                }
            }
        } else {
            int was = this.stuck;
            this.task2(who);
            this.stuck = this.searching != null ? 0 : was;
        }
    }

    private void guest(BoryaEntity who, ServerLevel world3, OwnMine.Expedition p) {
        if (who.tickCount % 10 == 0 && p.throwName.isEmpty()) {
            Player you = p.whose == null ? null : world3.getPlayerByUUID(p.whose);
            if (you != null && you.isAlive() && !you.isSpectator()) {
                double far = you.distanceTo(who);
                if (!p.guest) {
                    if (far <= 10.0 && Where.underGround(world3, who.blockPosition()) && Where.underGround(world3, you.blockPosition())) {
                        p.guest = true;
                        this.youWas = you.position();
                        this.leave2 = 0;
                        who.answer2(Lines.SELF_IN_MINE_YOU_ARRIVED_HE, you);
                        McFriend.LOGGER.info("Боря: своя шахта — ты пришёл ко мне ({} бл): рад, копаю дальше; уйдёшь — пойду с тобой", (int)far);
                    }
                } else if (!(far <= 24.0) && this.youWas != null) {
                    if (you.position().distanceTo(this.youWas) < 12.0) {
                        this.leave2 = 0;
                    } else {
                        this.leave2 += 10;
                        if (this.leave2 >= 100) {
                            p.throwName = "ты уходишь";
                            p.behindMe = true;
                            who.answer2(Lines.SELF_IN_MINE_I_WITH_BY_YOU, you);
                            McFriend.LOGGER
                                .info(
                                    "Боря: своя шахта — ты уходишь ({} бл от меня): иду с тобой, отдам, что накопал ({} из {})",
                                    new Object[]{(int)far, p.all2(), p.norm}
                                );
                        }
                    }
                } else {
                    this.youWas = you.position();
                    this.leave2 = 0;
                }
            } else {
                this.leave2 = 0;
            }
        }
    }

    private static boolean patience(String timeTo) {
        return "норма".equals(timeTo) || "20 минут".equals(timeTo);
    }

    private String timeToHome(BoryaEntity who, ServerLevel world3, OwnMine.Expedition p) {
        if (!p.throwName.isEmpty()) {
            return p.throwName;
        }

        if (p.gathered()) {
            return "норма";
        }

        if (world3.getGameTime() - p.began >= 24000L) {
            return "20 минут";
        }

        if (Tiredness.tired(who)) {
            return "устал";
        }

        if (!who.existsPickaxe()) {
            return "нет кирки";
        }

        if (p.goals2 == OwnMine.Goal.DIAMOND && !OwnMine.hasDiamondMiningPick(who)) {
            return "нет кирки";
        }

        if (who.meters().value("сытость") < 3.0) {
            if (Where.underGround(world3, who.blockPosition())) {
                return "голоден";
            }

            if (this.waitFood(who, world3) && world3.getGameTime() - this.hungerWith >= 600L) {
                McFriend.LOGGER.info("Боря: своя шахта — {} с голоден, еды с собой нет: в шахту не пойду", 30L);
                return "голоден";
            }
        } else {
            this.hungerWith = -1L;
        }

        return who.getHealth() <= who.getMaxHealth() / 2.0F ? "мало здоровья" : null;
    }

    private boolean waitFood(BoryaEntity who, ServerLevel world3) {
        if (!(who.meters().value("сытость") >= 3.0) && !Where.underGround(world3, who.blockPosition()) && !existsFood(who)) {
            if (this.hungerWith < 0L) {
                this.hungerWith = world3.getGameTime();
                McFriend.LOGGER
                    .info(
                        "Боря: своя шахта — голоден (сытость {}), еды с собой нет: в шахту пока не иду, жду еды",
                        String.format(Locale.ROOT, "%.1f", who.meters().value("сытость"))
                    );
            }

            return true;
        } else {
            this.hungerWith = -1L;
            return false;
        }
    }

    private static boolean existsFood(BoryaEntity who) {
        for (int i = 0; i < who.bag().getContainerSize(); i++) {
            ItemStack s = who.bag().getItem(i);
            if (s.has(DataComponents.FOOD) && !s.is(Items.GOLDEN_APPLE) && !s.is(Items.ENCHANTED_GOLDEN_APPLE)) {
                return true;
            }
        }

        return false;
    }

    private void home2(BoryaEntity who, ServerLevel world3, OwnMine sh, OwnMine.Expedition p, String whySo) {
        p.throwName = whySo;
        p.step2 = sh.exists() ? OwnMine.Step.UP : OwnMine.Step.FROM_GIVE;
        this.endedMines(who, world3, p, whySo);
        who.pickaxe().selfOffFrom = null;
        this.searching = null;
        this.plan.clear();
        this.notSteppedTo = 0;
        this.go2 = null;
        this.onPrepFloorN = -1;
        this.alongLadder = false;
        this.breakdowns = 0;
        this.steppedToTo = -1;
        this.notRepairs = null;
        this.repairs2 = null;
        if (this.outing != null) {
            this.outing.back = true;
        }

        if (this.beat2 != null) {
            world3.destroyBlockProgress(who.getId(), this.beat2, -1);
            this.beat2 = null;
        }

        McFriend.LOGGER
            .info(
                "Боря: своя шахта — домой ({}): руды {} из {} ({}/{}/{}), прошло {} с, я в {}",
                new Object[]{
                    whySo, p.all2(), p.norm, p.mines[0], p.mines[1], p.mines[2], (world3.getGameTime() - p.began) / 20L, who.blockPosition().toShortString()
                }
            );
    }

    private void afterDanger(BoryaEntity who, ServerLevel world3, OwnMine sh, OwnMine.Expedition p, OwnMine.DroveOff with) {
        if (world3.getGameTime() - this.droveAwayIn >= 600L) {
            p.droveAway2++;
        }

        this.droveAwayIn = world3.getGameTime();
        BlockPos ya = who.blockPosition();
        boolean wasThereInCave = this.interruptedInCave || this.outing != null;
        this.outing = null;
        BlockPos where = this.interruptedWhere != null ? this.interruptedWhere : ya;
        Pickaxe toward = who.pickaxe();
        if (toward.oreVein != null) {
            BlockPos was = toward.selfOffFrom;
            toward.selfOffFrom = was != null ? was : ya.immutable();
            toward.throwName2(world3, "опасное место");
            toward.selfOffFrom = was;
        }

        int wallOnPrep = -1;
        BlockPos wallCell = with.wall().isEmpty() ? null : with.wall().get(0);

        for (int i = 0; i < sh.step().size() && wallOnPrep < 0; i++) {
            BlockPos st = sh.step().get(i);

            for (BlockPos cl : with.wall()) {
                if (st.getX() == cl.getX() && st.getZ() == cl.getZ() && cl.getY() >= st.getY() && cl.getY() <= st.getY() + 2) {
                    wallOnPrep = i;
                    wallCell = cl;
                    break;
                }
            }
        }

        int tier = sh.whereI(who);
        int storey = tier < 0 ? sh.storeyWhere(who) : -1;
        if (tier < 0) {
            tier = storey >= 0 && sh.storey(storey).began() ? sh.step().indexOf(sh.storey(storey).platform()) : sh.nearest2(who);
        }

        boolean homeBehindWall = wallOnPrep >= 0 && (wallOnPrep < tier || wallOnPrep == tier && wallCell.getY() >= ya.getY());
        if (!homeBehindWall && wallOnPrep < 0 && wallCell != null && storey >= 0 && sh.storey(storey).began()) {
            OwnMine.Storey eh = sh.storey(storey);
            BlockPos p0 = eh.platform();
            homeBehindWall = eh.corridorWhere(wallCell) >= 0
                && eh.corridorWhere(wallCell) == eh.corridorWhere(ya)
                && wallCell.distManhattan(p0) < ya.distManhattan(p0);
        }

        if (homeBehindWall) {
            this.stone2 = 2;
            AngryInMine.moveAngry(who, world3, this.stone2);
            int throwName3 = wallOnPrep >= 1 ? sh.trim(wallOnPrep - 1) : 0;
            if (storey >= 0 && wallOnPrep < 0) {
                int corridor = sh.storey(storey).corridorWhere(ya);
                if (corridor >= 0) {
                    sh.storey(storey).closes2(corridor);
                }
            }

            McFriend.LOGGER
                .info(
                    "Боря: своя шахта — тут опасно (злой был в {}), он между мной и выходом: домой, наверх выберусь сам{}; согнали {} раз за поход; я в {}",
                    new Object[]{
                        with.angry().toShortString(), throwName3 > 0 ? ", лестницу от стены вниз бросаю (ступеней " + throwName3 + ")" : "", p.droveAway2, ya.toShortString()
                    }
                );
            this.outing = null;
            if (p.step2 == OwnMine.Step.DOWN) {
                this.home2(who, world3, sh, p, "злые");
            }

            this.outing = null;
            this.getsOut2 = true;
            sh.upSelf(true);
            this.sentOffIn = who.tickCount - 20;
        } else {
            int lower = -1;

            for (int i = tier + 1; wallOnPrep < 0 && !wasThereInCave && this.interruptedStorey < 0 && i < sh.step().size() && lower < 0; i++) {
                if (sh.step().get(i).closerThan(with.angry(), 8.0)) {
                    lower = i;
                }
            }

            String what;
            if (wallOnPrep < 0 && lower < 0) {
                if (wasThereInCave) {
                    what = "в ту пещеру больше не загляну";
                } else if (this.interruptedStorey >= 0 && sh.storey(this.interruptedStorey).began()) {
                    OwnMine.Storey eh = sh.storey(this.interruptedStorey);
                    int corridor = eh.corridorWhere(where);
                    if (corridor < 0) {
                        OwnMine.WorkingFace z2 = eh.next();
                        corridor = z2 == null ? -1 : z2.corridor();
                    }

                    if (corridor >= 0) {
                        eh.closes2(corridor);
                    }

                    what = corridor < 0
                        ? "этаж " + (this.interruptedStorey + 1) + " и так кончен"
                        : "коридор этажа "
                            + (this.interruptedStorey + 1)
                            + (corridor == 0 ? " вправо" : " влево")
                            + " от лестницы бросаю, "
                            + (eh.next() == null ? "этаж кончен" : "копаю в другую сторону");
                } else {
                    what = "туда больше не пойду";
                }
            } else {
                int to = wallOnPrep >= 0 ? Math.max(0, wallOnPrep - 1) : Math.max(0, tier);
                int throwName3 = sh.trim(to);
                this.plan.clear();
                this.searching = null;
                this.springy = false;
                this.withoutRoute = 0;
                what = "лестницу ниже ступени " + to + " бросаю (ступеней " + throwName3 + "), новую поведу в сторону";
            }

            McFriend.LOGGER
                .info(
                    "Боря: своя шахта — тут опасно (злой был в {}): {}; согнали {} раз за поход; я в {}",
                    new Object[]{with.angry().toShortString(), what, p.droveAway2, ya.toShortString()}
                );
            if (p.droveAway2 >= 3 && p.step2 == OwnMine.Step.DOWN) {
                this.home2(who, world3, sh, p, "злые");
            }
        }
    }

    private void place3(BoryaEntity who, ServerLevel world3, OwnMine sh, OwnMine.Expedition p) {
        if (sh.exists()) {
            p.step2 = OwnMine.Step.DOWN;
        } else {
            if (this.placeTrip != p.began) {
                this.placeTrip = p.began;
                this.badPlace.clear();
                this.notWillReach.clear();
            }

            if (!this.backCounted(who, world3, p)) {
                this.what = "ищет место для шахты";
                this.stands2(who);
            } else {
                if (this.candidate == null) {
                    this.candidate = this.foundPlace(who, world3);
                    if (this.candidate == null) {
                        McFriend.LOGGER
                            .info("Боря: своя шахта — места для входа нет (смотрел {} мест, не дошёл до {})", this.badPlace.size(), this.notWillReach.size());
                        this.back = null;
                        this.home2(who, world3, sh, p, "нет места");
                        return;
                    }

                    this.notSteppedTo = 0;
                    HomeMemory.Home home = who.home().home();
                    McFriend.LOGGER
                        .info(
                            "Боря: своя шахта — место входа {}, от края дома {}",
                            this.candidate.toShortString(),
                            home == null
                                ? "дома нет"
                                : String.format(Locale.ROOT, "%.0f бл", BlockStock.offFromEdgeHome(home, this.candidate.getX() + 0.5, this.candidate.getZ() + 0.5))
                        );
                }

                this.what = "ищет место для шахты";
                if (who.distanceToSqr(Vec3.atBottomCenterOf(this.candidate)) > 6.25) {
                    this.go(who, this.candidate, false);
                    if (this.notSteppedTo >= 6) {
                        McFriend.LOGGER
                            .info(
                                "Боря: своя шахта — до места {} не дойти (я в {}): рядом с ним больше не ищу; таких мест {}",
                                new Object[]{this.candidate.toShortString(), who.blockPosition().toShortString(), this.notWillReach.size() + 1}
                            );
                        this.badPlace.add(this.candidate.asLong());
                        this.notWillReach.add(this.candidate);
                        this.candidate = null;
                        this.go2 = null;
                        this.notSteppedTo = 0;
                        if (this.notWillReach.size() >= 4) {
                            McFriend.LOGGER.info("Боря: своя шахта — места для входа нет: не дошёл до {} мест", this.notWillReach.size());
                            this.home2(who, world3, sh, p, "нет места");
                        }
                    }
                } else {
                    this.stands2(who);
                    if (this.searching == null) {
                        this.searching = new Route(world3, who, sh, this.candidate, -1, -58);
                    }

                    if (this.searching.step2(1000)) {
                        List<BlockPos> path = this.searching.path();
                        int node = this.searching.node();
                        boolean toBottom = this.searching.toGoals();
                        this.searching = null;
                        if (path != null && !path.isEmpty() && path.get(path.size() - 1).getY() <= OwnMine.FLOOR_N[0]) {
                            sh.foundOn(this.candidate);
                            this.back = null;
                            this.plan.clear();
                            this.plan.addAll(path);
                            p.step2 = OwnMine.Step.DOWN;
                            McFriend.LOGGER
                                .info(
                                    "Боря: своя шахта — вход в {}, лестница {}: ступеней {}, поворотов {}, узлов поиска {}",
                                    new Object[]{
                                        this.candidate.toShortString(),
                                        toBottom ? "до дна" : "до высоты " + path.get(path.size() - 1).getY() + " (до дна не пройти)",
                                        path.size(),
                                        turns(this.candidate, path),
                                        node
                                    }
                                );
                            this.candidate = null;
                        } else {
                            McFriend.LOGGER
                                .info("Боря: своя шахта — от {} лестницу не проложить (узлов {}): ищу другое место", this.candidate.toShortString(), node);
                            this.badPlace.add(this.candidate.asLong());
                            this.candidate = null;
                            if (this.badPlace.size() >= 8) {
                                this.home2(who, world3, sh, p, "нет места");
                            }
                        }
                    }
                }
            }
        }
    }

    private static int turns(BlockPos offFrom, List<BlockPos> path) {
        int turns = 0;
        int was = -1;
        BlockPos pastTense = offFrom;

        for (BlockPos with : path) {
            int sides = Route.sides(pastTense, with);
            if (was >= 0 && sides != was) {
                turns++;
            }

            was = sides;
            pastTense = with;
        }

        return turns;
    }

    private BlockPos foundPlace(BoryaEntity who, ServerLevel world3) {
        Set<Long> back = this.back;
        BlockPos place3 = this.foundPlace(who, world3, back);
        if (back == null) {
            return place3;
        }

        BlockPos withoutRules = this.foundPlace(who, world3, (Set<Long>)null);
        if (place3 == null) {
            McFriend.LOGGER
                .info(
                    "Боря: своя шахта — мест входа, откуда дойду назад пешком, нет (клеток обхода {}): беру, как раньше, {}",
                    back.size(),
                    withoutRules == null ? "и так места нет" : withoutRules.toShortString()
                );
            return withoutRules;
        }

        if (!place3.equals(withoutRules)) {
            McFriend.LOGGER
                .info(
                    "Боря: своя шахта — место входа {} вместо ближнего {}: от ближнего пешком назад не дойти",
                    place3.toShortString(),
                    withoutRules == null ? "—" : withoutRules.toShortString()
                );
        }

        return place3;
    }

    private BlockPos foundPlace(BoryaEntity who, ServerLevel world3, Set<Long> back) {
        int[] tally = new int[NOT_ENTRANCE.length];
        BlockPos place3 = this.foundPlace(who, world3, true, tally, back);
        if (place3 != null) {
            return place3;
        }

        int[] easier = new int[NOT_ENTRANCE.length];
        place3 = this.foundPlace(who, world3, false, easier, back);
        McFriend.LOGGER
            .info(
                "Боря: своя шахта — хорошего места для входа нет ({}); {}",
                whySoNo(tally),
                place3 == null ? "и попроще нет (" + whySoNo(easier) + ")" : "беру попроще, на сыпучем или под листвой: " + place3.toShortString()
            );
        return place3;
    }

    private boolean backCounted(BoryaEntity who, ServerLevel world3, OwnMine.Expedition p) {
        if (this.backTrip == p.began && this.backReady) {
            return true;
        }

        HomeMemory.Home home = who.home().home();
        BlockPos ya = who.blockPosition();
        int cx = home != null ? (int)Math.floor(home.x()) : ya.getX();
        int cz = home != null ? (int)Math.floor(home.z()) : ya.getZ();
        int span = (home != null ? 96 : 24) + 8;
        double growth = who.getBbHeight();
        if (this.backTrip != p.began || this.backQueue == null) {
            this.backTrip = p.began;
            this.backReady = false;
            this.backTick = 0;
            this.back = new HashSet<>();
            this.backQueue = new ArrayDeque<>();
            if (Terrain.standable(world3, ya, growth) && this.back.add(ya.asLong())) {
                this.backQueue.add(ya);
            }

            for (int dx = -4; home != null && dx <= 4; dx++) {
                for (int dz = -4; dz <= 4; dz++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        BlockPos toward = BlockPos.containing(home.x() + dx, home.lower() + dy, home.z() + dz);
                        if (Math.hypot(toward.getX() + 0.5 - home.x(), toward.getZ() + 0.5 - home.z()) <= 3.5
                            && world3.hasChunkAt(toward)
                            && !Terrain.wet(world3, toward)
                            && Terrain.standable(world3, toward, growth)
                            && this.back.add(toward.asLong())) {
                            this.backQueue.add(toward);
                        }
                    }
                }
            }
        }

        ArrayDeque<BlockPos> queue = this.backQueue;
        Set<Long> were = this.back;
        int take = 0;
        this.backTick++;

        while (!queue.isEmpty() && were.size() < 40000 && take++ < 500) {
            BlockPos hereTo = queue.poll();

            for (Direction sides : Plane.HORIZONTAL) {
                for (int dy : BACK_STEP) {
                    BlockPos fromThere = hereTo.relative(sides).above(dy);
                    if (Math.abs(fromThere.getX() - cx) <= span
                        && Math.abs(fromThere.getZ() - cz) <= span
                        && !were.contains(fromThere.asLong())
                        && world3.hasChunkAt(fromThere)
                        && !Terrain.wet(world3, fromThere)
                        && Terrain.standable(world3, fromThere, growth)) {
                        boolean empty = true;

                        for (int y = 2; y <= dy + 1 && empty; y++) {
                            BlockPos above = hereTo.above(y);
                            empty = world3.getBlockState(above).getCollisionShape(world3, above).isEmpty();
                        }

                        if (empty) {
                            were.add(fromThere.asLong());
                            queue.add(fromThere);
                        }
                    }
                }
            }
        }

        if (!queue.isEmpty() && were.size() < 40000) {
            return false;
        }

        McFriend.LOGGER
            .info(
                "Боря: своя шахта — откуда дойду назад пешком: клеток {}{}, сосчитано за {} тиков",
                new Object[]{were.size(), queue.isEmpty() ? "" : " (больше не считаю)", this.backTick}
            );
        this.backReady = true;
        this.backQueue = null;
        return true;
    }

    private static String whySoNo(int[] tally) {
        StringBuilder with = new StringBuilder();

        for (int i = 1; i < tally.length; i++) {
            if (tally[i] > 0) {
                with.append(with.length() == 0 ? "" : ", ").append(NOT_ENTRANCE[i]).append(' ').append(tally[i]);
            }
        }

        return with.length() == 0 ? "клеток в кольце нет" : "клеток: " + with;
    }

    private BlockPos foundPlace(BoryaEntity who, ServerLevel world3, boolean strictly, int[] tally, Set<Long> back) {
        HomeMemory.Home home = who.home().home();
        BlockPos ya = who.blockPosition();
        int cx = home != null ? (int)Math.floor(home.x()) : ya.getX();
        int cz = home != null ? (int)Math.floor(home.z()) : ya.getZ();
        int span = home != null ? 96 : 24;
        BlockPos best = null;
        double better = Double.MAX_VALUE;
        MutableBlockPos p = new MutableBlockPos();

        for (int dx = -span; dx <= span; dx += 2) {
            for (int dz = -span; dz <= span; dz += 2) {
                int x = cx + dx;
                int z = cz + dz;
                p.set(x, ya.getY(), z);
                if (home != null) {
                    double edge = BlockStock.offFromEdgeHome(home, x + 0.5, z + 0.5);
                    if (edge < 36.0 || edge > 64.0) {
                        continue;
                    }
                } else {
                    double far = Math.hypot(dx, dz);
                    if (far < 6.0 || far > 24.0) {
                        continue;
                    }
                }

                if (!world3.isLoaded(p)) {
                    tally[9]++;
                } else {
                    int y = world3.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                    p.set(x, y, z);
                    double far = p.distSqr(ya);
                    if (!(far >= better)) {
                        if (this.badPlace.contains(p.asLong())) {
                            tally[7]++;
                        } else {
                            boolean thatOneSameShore = false;

                            for (BlockPos n2 : this.notWillReach) {
                                if (Math.hypot(n2.getX() - x, n2.getZ() - z) < 12.0) {
                                    thatOneSameShore = true;
                                    break;
                                }
                            }

                            if (thatOneSameShore) {
                                tally[8]++;
                            } else {
                                int whySo = entrance(world3, who, p, strictly);
                                if (whySo != 0) {
                                    tally[whySo]++;
                                } else if (back != null && !back.contains(p.asLong())) {
                                    tally[10]++;
                                } else {
                                    best = p.immutable();
                                    better = far;
                                }
                            }
                        }
                    }
                }
            }
        }

        return best;
    }

    private static int entrance(ServerLevel world3, BoryaEntity who, BlockPos feet, boolean strictly) {
        BlockPos floor2 = feet.below();
        BlockState ground = world3.getBlockState(floor2);
        boolean natural = Terrain.natural(ground) || ground.is(BlockTags.TERRACOTTA) || ground.is(Blocks.SANDSTONE) || ground.is(Blocks.RED_SANDSTONE);
        if (natural && ground.isFaceSturdy(world3, floor2, Direction.UP) && !ground.is(BlockTags.LEAVES)) {
            if (strictly && ground.getBlock() instanceof FallingBlock) {
                return 2;
            }

            if (strictly && !world3.canSeeSky(feet)) {
                return 3;
            }

            if (!Terrain.standable(world3, feet, who.getBbHeight())) {
                return 4;
            }

            if (Placed.of(world3).existsNearby(feet, 3)) {
                return 5;
            }

            for (BlockPos toward : BlockPos.betweenClosed(feet.offset(-4, -3, -4), feet.offset(4, 1, 4))) {
                if (!world3.getFluidState(toward).isEmpty()) {
                    return 6;
                }
            }

            return 0;
        } else {
            return 1;
        }
    }

    private void down(BoryaEntity who, ServerLevel world3, OwnMine sh, OwnMine.Expedition p) {
        if (!sh.exists()) {
            p.step2 = OwnMine.Step.PLACE;
        } else if (this.mines(who, world3, sh, p)) {
            this.alongLadder = false;
        } else if (this.outing != null) {
            this.alongLadder = false;
            this.outing(who, world3, sh, p);
        } else {
            int ya = sh.whereI(who);
            int storey = this.onPrepFloorN >= 0 ? this.onPrepFloorN : (ya < 0 ? sh.storeyWhere(who) : -1);
            if (storey >= 0 && this.storey(who, world3, sh, p, storey, ya)) {
                this.alongLadder = false;
            } else if (ya < 0) {
                this.brokeLoose(who);
                if (this.towardLadder(who, world3, sh)) {
                    this.home2(who, world3, sh, p, "до шахты не дойти");
                }
            } else {
                this.getsOut2 = false;
                this.towardStep = null;
                if (ya != this.inspectsOnPrep) {
                    this.inspectsOnPrep = ya;
                    if (this.inCave(who, world3, sh, p)) {
                        return;
                    }
                }

                BlockPos tier = sh.step().get(ya);
                int belt = OwnMine.belt(tier.getY());
                p.againCarryDown(belt);
                boolean end = ya == sh.step().size() - 1 && (tier.getY() <= -58 || this.springy);
                if (p.must(belt) && (OwnMine.heightFloorN(belt, tier.getY()) || end)) {
                    OwnMine.Storey eh = sh.storey(belt);
                    boolean newName = !eh.began()
                        ? tier.getY() == OwnMine.FLOOR_N[belt] || end
                        : !eh.platform().equals(tier)
                            && eh.next() == null
                            && (belt == 2 ? tier.getY() > eh.platform().getY() : tier.getY() < eh.platform().getY());
                    if (newName) {
                        int along = ya > 0 ? Route.sides(sh.step().get(ya - 1), tier) : 0;
                        sh.beganStorey(belt, tier, Math.max(0, along));
                        this.storeyPassed[belt] = false;
                        McFriend.LOGGER
                            .info(
                                "Боря: своя шахта — начинаю этаж пояса {} на высоте {} от площадки {}",
                                new Object[]{belt + 1, tier.getY(), tier.toShortString()}
                            );
                    }

                    if (eh.began() && eh.platform().equals(tier) && !this.storeyPassed[belt]) {
                        if (eh.next() != null) {
                            this.onPrepFloorN = belt;
                            this.empty = 0;
                            return;
                        }

                        this.storeyPassed[belt] = true;
                    }
                }

                int lower = sh.step().size() - 1;
                if (ya < lower) {
                    if (ya > this.steppedToTo) {
                        this.steppedToTo = ya;
                        this.breakdowns = 0;
                        this.task2(who);
                    }

                    if (!this.repairs(who, world3, sh, p, ya, ya + 1)) {
                        this.what = "спускается";
                        this.alongLadder = true;
                        this.go(who, sh.step().get(Math.min(lower, ya + 6)), this.breakdowns < 2);
                        if (this.notSteppedTo >= 6 || this.breakdowns >= 6) {
                            this.home2(who, world3, sh, p, "лестницу завалило");
                        }
                    }
                } else if (sh.lower().getY() > -58 && !this.springy) {
                    this.digTier(who, world3, sh, p);
                } else {
                    int last = OwnMine.belt(sh.lower().getY());
                    OwnMine.Storey lower2 = sh.storey(last);
                    if (p.must(last) && lower2.began() && lower2.next() == null) {
                        int higher = lower2.platform().getY() + 5;
                        int toward = -1;

                        for (int i = sh.step().size() - 1; i >= 0 && OwnMine.belt(higher) == last && higher <= sh.lower().getY() + 20; i--) {
                            if (sh.step().get(i).getY() == higher) {
                                toward = i;
                                break;
                            }
                        }

                        if (toward >= 0) {
                            this.what = "поднимается на этаж выше";
                            this.go(who, sh.step().get(toward), true);
                            return;
                        }
                    }

                    this.home2(who, world3, sh, p, this.springy ? "лестница упёрлась" : "дно");
                }
            }
        }
    }

    private boolean inCave(BoryaEntity who, ServerLevel world3, OwnMine sh, OwnMine.Expedition p) {
        BlockPos ya = who.blockPosition();
        if (ya.equals(this.windowLook) || !p.must(OwnMine.belt(ya.getY())) || !sh.place3(ya) || !Where.underGround(world3, ya)) {
            return false;
        }

        if (!WITHOUT_MANY_ANGRY && AngryInMine.manyAngry(who, world3) != null) {
            return false;
        }

        this.windowLook = ya.immutable();
        BlockPos whereTo = Outing.far2(world3, who, sh, ya, this.steppedTo2, true);
        if (whereTo == null) {
            return false;
        }

        this.outing = new Outing(ya, who.tickCount);
        this.outing.path.add(whereTo);
        this.notSteppedTo = 0;
        this.inspectsThere = null;
        McFriend.LOGGER
            .info("Боря: своя шахта — из {} виден проход в пещеру, где я не был: загляну (первая точка {})", ya.toShortString(), whereTo.toShortString());
        return true;
    }

    private void outing(BoryaEntity who, ServerLevel world3, OwnMine sh, OwnMine.Expedition p) {
        Outing in = this.outing;
        BlockPos ya = who.blockPosition();
        if (!in.back) {
            String grip2 = !p.must(OwnMine.belt(in.window.getY()))
                ? "доля пояса набрана"
                : (who.tickCount - in.began > 3600 ? "три минуты прошли" : (in.length() > 48.0 ? "далеко от шахты" : null));
            if (grip2 != null) {
                McFriend.LOGGER
                    .info("Боря: своя шахта — из пещеры назад ({}); точек пути {}, руды {} из {}", new Object[]{grip2, in.path.size(), p.all2(), p.norm});
                in.back = true;
            }
        }

        this.what = in.back ? "возвращается из пещеры" : "осматривает пещеру";
        BlockPos goals2 = in.path.isEmpty() ? in.window : in.path.get(in.path.size() - 1);
        boolean there = Math.abs(ya.getY() - goals2.getY()) <= 1 && who.distanceToSqr(Vec3.atBottomCenterOf(goals2)) <= 1.6900000000000002;
        if (!there) {
            this.go(who, goals2, true);
            if (this.notSteppedTo >= 3) {
                this.notSteppedTo = 0;
                this.go2 = null;
                if (in.path.isEmpty()) {
                    McFriend.LOGGER.info("Боря: своя шахта — из пещеры к окну {} не пройти; я в {}", in.window.toShortString(), ya.toShortString());
                    this.outing = null;
                } else {
                    sh.crumbs(in.path.get(in.path.size() - 1));
                    in.path.remove(in.path.size() - 1);
                }
            }
        } else {
            this.notSteppedTo = 0;
            if (in.path.isEmpty()) {
                McFriend.LOGGER
                    .info("Боря: своя шахта — вернулся из пещеры в свой ход {}; руды {} из {}", new Object[]{in.window.toShortString(), p.all2(), p.norm});
                this.outing = null;
                this.inspectsOnPrep = -2;
                this.inspectsThere = null;
            } else if (in.back) {
                sh.crumbs(goals2);
                in.path.remove(in.path.size() - 1);
            } else {
                sh.crumbs(goals2);
                this.task2(who);
                BlockPos far2 = Outing.far2(world3, who, sh, ya, this.steppedTo2, false);
                if (far2 == null) {
                    in.path.remove(in.path.size() - 1);
                } else {
                    in.path.add(far2);
                }
            }
        }
    }

    private boolean towardLadder(BoryaEntity who, ServerLevel world3, OwnMine sh) {
        boolean up = Surface.outside(world3, who.blockPosition());
        if (this.getsOut2 && !up) {
            this.what = "выбирается наверх";
            if (!this.go2(who) && who.tickCount - this.sentOffIn >= 20) {
                who.onFoot(false);
                if (who.choiceUp()) {
                    this.trip = who.trip();
                    this.sentOffIn = who.tickCount;
                }
            }

            return false;
        } else {
            if (this.getsOut2) {
                this.getsOut2 = false;
                this.notSteppedTo = 0;
                this.towardStep = null;
            }

            if (this.towardStep == null || !sh.place3(this.towardStep)) {
                int nearest2 = up ? 0 : sh.nearest2(who);
                this.towardStep = sh.step().get(nearest2);
                this.towardStepEntrance = nearest2 == 0;
            }

            this.what = this.towardStepEntrance ? "идёт к своей шахте" : "возвращается на лестницу";
            this.go(who, this.towardStep, false);
            if (this.notSteppedTo >= 3) {
                this.towardStep = null;
                if (up) {
                    return true;
                }

                McFriend.LOGGER
                    .info("Боря: своя шахта — до лестницы отсюда не дойти, выбираюсь наверх и пойду к входу; я в {}", who.blockPosition().toShortString());
                this.getsOut2 = true;
                this.notSteppedTo = 0;
                this.stands2(who);
            }

            return false;
        }
    }

    private boolean storey(BoryaEntity who, ServerLevel world3, OwnMine sh, OwnMine.Expedition p, int belt, int onPrepStep) {
        OwnMine.Storey eh = sh.storey(belt);
        if (!eh.began()) {
            this.onPrepFloorN = -1;
            return false;
        }

        this.onPrepFloorN = belt;
        BlockPos ya = who.blockPosition();
        if (!ya.equals(this.inspectsThere)) {
            this.inspectsThere = ya.immutable();
            if (this.inCave(who, world3, sh, p)) {
                return true;
            }
        }

        boolean lowerNowhere = belt == OwnMine.belt(sh.lower().getY()) && (sh.lower().getY() <= -58 || this.springy);
        if (this.empty >= 100 && !this.storeyPassed[belt] && !lowerNowhere) {
            McFriend.LOGGER
                .info(
                    "Боря: своя шахта — этаж пояса {} не даёт нужной руды ({} блоков камня подряд): иду ниже; руды {} из {} ({}/{}/{})",
                    new Object[]{belt + 1, this.empty, p.all2(), p.norm, p.mines[0], p.mines[1], p.mines[2]}
                );
            this.storeyPassed[belt] = true;
        }

        OwnMine.WorkingFace z2 = p.must(belt) && !this.storeyPassed[belt] ? eh.next() : null;
        if (z2 == null) {
            this.storeyPassed[belt] = true;
            if (onPrepStep >= 0) {
                this.onPrepFloorN = -1;
                this.notSteppedTo = 0;
                this.bridge = 0;
                McFriend.LOGGER
                    .info(
                        "Боря: своя шахта — с этажа {} вернулся на лестницу; руды {} из {} ({}/{}/{})",
                        new Object[]{belt + 1, p.all2(), p.norm, p.mines[0], p.mines[1], p.mines[2]}
                    );
                return false;
            } else {
                this.what = "возвращается на лестницу";
                this.go(who, eh.platform(), true);
                return true;
            }
        } else {
            this.what = z2.branch() < 0 ? "копает коридор" : "копает ветку";
            if (ya.equals(z2.offFrom()) || ya.getY() == z2.offFrom().getY() && who.distanceToSqr(Vec3.atBottomCenterOf(z2.offFrom())) <= 0.48999999999999994) {
                Placed your = Placed.of(world3);
                if (this.heat2(world3, z2.toward())) {
                    this.springy2(eh, z2, "лава ближе трёх клеток");
                    return true;
                }

                for (int i = 1; i >= 0; i--) {
                    BlockPos toward = z2.toward().above(i);
                    BlockState s = world3.getBlockState(toward);
                    if (!s.getFluidState().isEmpty()) {
                        this.springy2(eh, z2, "вода или лава");
                        return true;
                    }

                    if (!Route.empty(world3, toward, s)) {
                        if (!Route.breaks(world3, who, sh, your, toward, s)) {
                            this.springy2(eh, z2, "нельзя ломать");
                            return true;
                        }

                        this.stands2(who);
                        if (Underground.ore(s) != null) {
                            this.beat(who, world3, p, toward, s);
                        } else {
                            this.dig(who, world3, toward, s);
                        }

                        return true;
                    }

                    if (Route.harms(s)) {
                        this.springy2(eh, z2, "опасное");
                        return true;
                    }
                }

                BlockPos floor2 = z2.toward().below();
                BlockState underFeet = world3.getBlockState(floor2);
                if (!underFeet.getFluidState().isEmpty()) {
                    this.springy2(eh, z2, "под ходом вода или лава");
                    return true;
                }

                if (!underFeet.isFaceSturdy(world3, floor2, Direction.UP)) {
                    if (!Route.empty(world3, floor2, underFeet)) {
                        this.springy2(eh, z2, "под ходом не пол");
                        return true;
                    } else if (this.bridge >= 10) {
                        this.springy2(eh, z2, "провал длиннее 10 блоков");
                        this.bridge = 0;
                        return true;
                    } else {
                        this.stands2(who);
                        if (!Burrow.setDown2(who, world3, floor2)) {
                            this.springy2(eh, z2, "провал, а блоков нет");
                            return true;
                        } else {
                            this.bridge++;
                            this.slippedUnder = true;
                            return true;
                        }
                    }
                } else {
                    if (!this.slippedUnder) {
                        this.bridge = 0;
                    }

                    this.slippedUnder = false;
                    sh.pastTense(belt, z2);
                    this.task2(who);
                    return true;
                }
            } else {
                this.go(who, z2.offFrom(), true);
                if (this.notSteppedTo >= 6) {
                    this.springy2(eh, z2, "к забою не пройти");
                }

                return true;
            }
        }
    }

    private boolean heat2(ServerLevel world3, BlockPos feet) {
        if (!feet.equals(this.heatFor)) {
            Heat heat = Heat.of(world3);
            this.heatFor = feet.immutable();
            this.heatThere = Math.min(Route.heatAfter(world3, heat, feet), Route.heatAfter(world3, heat, feet.above())) <= 3;
        }

        return this.heatThere;
    }

    private void springy2(OwnMine.Storey eh, OwnMine.WorkingFace z2, String whySo) {
        McFriend.LOGGER.info("Боря: своя шахта — {} упёрся в {}: {}", new Object[]{z2.branch() < 0 ? "коридор" : "ветка", z2.toward().toShortString(), whySo});
        eh.springy2(z2);
        this.notSteppedTo = 0;
        this.go2 = null;
    }

    private void digTier(BoryaEntity who, ServerLevel world3, OwnMine sh, OwnMine.Expedition p) {
        BlockPos lower = sh.lower();
        if (this.plan.isEmpty()) {
            this.stands2(who);
            this.what = "думает, куда копать";
            if (this.searching == null) {
                List<BlockPos> step = sh.step();
                int sides = step.size() >= 2 ? Route.sides(step.get(step.size() - 2), lower) : -1;
                this.searching = new Route(world3, who, sh, lower, sides, -58);
            }

            if (!this.searching.step2(1000)) {
                return;
            }

            List<BlockPos> path = this.searching.path();
            int node = this.searching.node();
            this.searching = null;
            if (path == null || path.isEmpty()) {
                McFriend.LOGGER.info("Боря: своя шахта — от {} лестницу дальше не проложить (узлов {}): тут её конец", lower.toShortString(), node);
                this.springy = true;
                this.inspectsOnPrep = -2;
                return;
            }

            this.withoutRoute = 0;
            this.plan.addAll(path);
            McFriend.LOGGER
                .info(
                    "Боря: своя шахта — трасса от {}: ещё ступеней {}, поворотов {}, узлов поиска {}",
                    new Object[]{lower.toShortString(), path.size(), turns(lower, path), node}
                );
        }

        BlockPos TRACK = this.plan.peekFirst();
        if (Route.sides(lower, TRACK) >= 0 && TRACK.getY() <= lower.getY() && lower.getY() - TRACK.getY() <= 1) {
            this.what = "копает лестницу";
            switch (this.ready(who, world3, sh, p, lower, TRACK)) {
                case WORK:
                    return;
                case CANNOT:
                    this.movedOver(who, this.badWhere, this.badWhySo);
                    return;
                default:
                    sh.add(TRACK);
                    this.plan.pollFirst();
                    this.task2(who);
            }
        } else {
            this.plan.clear();
        }
    }

    private static String around(ServerLevel world3, BoryaEntity who, OwnMine sh) {
        BlockPos ya = who.blockPosition();
        StringBuilder with = new StringBuilder("ноги ").append(ya.toShortString()).append(", на земле ").append(who.onGround());

        for (int dy = 2; dy >= -2; dy--) {
            with.append(" | y").append(dy > 0 ? "+" : "").append(dy).append(":");

            for (int dz = -1; dz <= 1; dz++) {
                with.append(dz == -1 ? " " : " / ");

                for (int dx = -1; dx <= 1; dx++) {
                    BlockPos toward = ya.offset(dx, dy, dz);
                    BlockState s = world3.getBlockState(toward);
                    String name = s.isAir() ? "." : BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath();
                    with.append(dx == -1 ? "" : " ").append(sh.place3(toward) ? "(С)" : "").append(name);
                }
            }
        }

        with.append(" | рядом:");
        int nearby = 0;

        for (Entity who2 : world3.getEntities(who, who.getBoundingBox().inflate(2.0))) {
            with.append(' ').append(BuiltInRegistries.ENTITY_TYPE.getKey(who2.getType()).getPath()).append('@').append(who2.blockPosition().toShortString());
            if (++nearby >= 8) {
                break;
            }
        }

        if (nearby == 0) {
            with.append(" никого");
        }

        if (who.getVehicle() != null) {
            with.append(" | сидит в ").append(BuiltInRegistries.ENTITY_TYPE.getKey(who.getVehicle().getType()).getPath());
        }

        return with.toString();
    }

    private HimselfIntoMine.Tier cannot(BlockPos where, String whySo) {
        this.badWhere = where;
        this.badWhySo = whySo;
        return HimselfIntoMine.Tier.CANNOT;
    }

    private HimselfIntoMine.Tier ready(BoryaEntity who, ServerLevel world3, OwnMine sh, OwnMine.Expedition p, BlockPos offFrom, BlockPos TRACK) {
        return this.ready(who, world3, sh, p, offFrom, TRACK, false);
    }

    private HimselfIntoMine.Tier ready(BoryaEntity who, ServerLevel world3, OwnMine sh, OwnMine.Expedition p, BlockPos offFrom, BlockPos TRACK, boolean stock) {
        Placed your = Placed.of(world3);
        int higher = TRACK.getY() >= offFrom.getY() && !stock ? 1 : 2;
        if (this.heat2(world3, TRACK)) {
            return this.cannot(TRACK, "лава ближе трёх клеток");
        }

        List<BlockPos> cell2 = new ArrayList<>(4);
        if (TRACK.getY() > offFrom.getY()) {
            cell2.add(offFrom.above(2));
        }

        for (int i = higher; i >= 0; i--) {
            cell2.add(TRACK.above(i));
        }

        for (BlockPos toward : cell2) {
            BlockState s = world3.getBlockState(toward);
            if (!s.getFluidState().isEmpty()) {
                return this.cannot(toward, "вода или лава");
            }

            if (!Route.empty(world3, toward, s)) {
                if (!Route.breaks(world3, who, sh, your, toward, s, this.passageDig)) {
                    return this.cannot(toward, "нельзя ломать");
                }

                this.stands2(who);
                if (Underground.ore(s) != null) {
                    this.beat(who, world3, p, toward, s);
                } else {
                    this.dig(who, world3, toward, s);
                }

                return HimselfIntoMine.Tier.WORK;
            }

            if (Route.harms(s)) {
                return this.cannot(toward, "опасное");
            }
        }

        BlockPos top = TRACK.above(higher);
        if (!world3.getEntitiesOfClass(
                FallingBlockEntity.class, new AABB(TRACK.getX(), TRACK.getY(), TRACK.getZ(), TRACK.getX() + 1.0, TRACK.getY() + 16.0, TRACK.getZ() + 1.0)
            )
            .isEmpty()) {
            this.stands2(who);
            return HimselfIntoMine.Tier.WORK;
        }

        BlockPos above = top.above();
        BlockState withTop = world3.getBlockState(above);
        if (withTop.getBlock() instanceof FallingBlock
            && FallingBlock.isFree(world3.getBlockState(top))
            && Route.breaks(world3, who, sh, your, above, withTop, this.passageDig)) {
            this.stands2(who);
            this.dig(who, world3, above, withTop);
            return HimselfIntoMine.Tier.WORK;
        }

        BlockPos floor2 = TRACK.below();
        BlockState underFeet = world3.getBlockState(floor2);
        if (!underFeet.getFluidState().isEmpty()) {
            return this.cannot(floor2, "под ступенью вода или лава");
        }

        if (!underFeet.isFaceSturdy(world3, floor2, Direction.UP)) {
            if (!Route.empty(world3, floor2, underFeet)) {
                return this.cannot(floor2, "под ступенью не пол");
            }

            if (who.getBoundingBox().intersects(new AABB(floor2)) && !WITHOUT_GUARDS_LIFTS) {
                if (!who.blockPosition().equals(offFrom) && !who.whereStands().equals(offFrom)) {
                    this.go(who, offFrom, true);
                } else {
                    if (!who.blockPosition().equals(offFrom) && !offFrom.equals(this.edgeWillSay)) {
                        this.edgeWillSay = offFrom;
                        McFriend.LOGGER
                            .info(
                                "Боря: своя шахта — стою на краю своей ступени {}, серединой над {}: встаю на середину",
                                offFrom.toShortString(),
                                who.blockPosition().toShortString()
                            );
                    }

                    this.stands2(who);
                    Vec3 v = who.getDeltaMovement();
                    who.setDeltaMovement(0.0, v.y, 0.0);
                    who.moveTo(offFrom.getX() + 0.5, who.getY(), offFrom.getZ() + 0.5, who.getYRot(), who.getXRot());
                }

                return HimselfIntoMine.Tier.WORK;
            } else {
                this.stands2(who);
                if (WITHOUT_GUARDS_LIFTS && who.getBoundingBox().intersects(new AABB(floor2))) {
                    if (who.blockPosition().equals(offFrom)) {
                        Vec3 v = who.getDeltaMovement();
                        who.setDeltaMovement(0.0, v.y, 0.0);
                        who.moveTo(offFrom.getX() + 0.5, who.getY(), offFrom.getZ() + 0.5, who.getYRot(), who.getXRot());
                    } else {
                        this.go(who, offFrom, true);
                    }

                    return HimselfIntoMine.Tier.WORK;
                } else {
                    if (!Burrow.setDown2(who, world3, floor2)) {
                        McFriend.LOGGER.info("Боря: своя шахта — под ступень {} нечего подложить", TRACK.toShortString());
                        this.home2(who, world3, sh, p, "нет блоков");
                    }

                    return HimselfIntoMine.Tier.WORK;
                }
            }
        } else {
            return HimselfIntoMine.Tier.READY;
        }
    }

    private boolean repairs(BoryaEntity who, ServerLevel world3, OwnMine sh, OwnMine.Expedition p, int offFrom, int toward) {
        BlockPos there = sh.step().get(offFrom);
        BlockPos TRACK = sh.step().get(toward);
        if (!who.blockPosition().closerThan(there, 1.5)) {
            return false;
        }

        switch (this.ready(who, world3, sh, p, there, TRACK)) {
            case WORK:
                if (!TRACK.equals(this.repairs2)) {
                    this.repairs2 = TRACK;
                    McFriend.LOGGER.info("Боря: своя шахта — ступень {} не пройти: чиню её; я на ступени {}", TRACK.toShortString(), there.toShortString());
                }

                this.what = "чинит лестницу";
                return true;
            case CANNOT:
                if (!TRACK.equals(this.notRepairs)) {
                    this.notRepairs = TRACK;
                    McFriend.LOGGER
                        .info(
                            "Боря: своя шахта — ступень {} не починить: {} в {}",
                            new Object[]{TRACK.toShortString(), this.badWhySo, this.badWhere.toShortString()}
                        );
                }

                return false;
            default:
                return false;
        }
    }

    private void brokeLoose(BoryaEntity who) {
        if (this.alongLadder) {
            this.alongLadder = false;
            this.breakdowns++;
            McFriend.LOGGER.info("Боря: своя шахта — сошёл с лестницы, не дойдя ({} раз подряд); я в {}", this.breakdowns, who.blockPosition().toShortString());
        }
    }

    private void movedOver(BoryaEntity who, BlockPos where, String whySo) {
        McFriend.LOGGER.info("Боря: своя шахта — ступень не выкопать, {} в {}: ищу трассу заново", whySo, where.toShortString());
        this.plan.clear();
    }

    private boolean mines(BoryaEntity who, ServerLevel world3, OwnMine sh, OwnMine.Expedition p) {
        if (withoutMinesOnPrepWall) {
            return false;
        }

        Pickaxe toward = who.pickaxe();
        if (this.mines2 == null && this.repairsFloor(who, world3, sh)) {
            return true;
        }

        if (this.mines2 == null) {
            BlockPos ya = who.blockPosition();
            if (sh.place3(ya) || this.outing != null && this.steppedTo2.contains(ya)) {
                toward.selfOffFrom = ya.immutable();
            }

            if (toward.selfOffFrom == null) {
                return false;
            }

            if (toward.oreVein != null) {
                if (!toward.dugTo2(world3, who)) {
                    toward.throwName2(world3, "докапывать нельзя");
                } else if (!nearby(toward.oreVein, toward.selfOffFrom)) {
                    toward.dugTo(world3);
                }
            }

            BlockPos began = toward.oreVein != null ? null : toward.found(world3, who);
            if (!WITHOUT_MANY_ANGRY && (toward.oreVein != null || began != null) && AngryInMine.manyAngry(who, world3) != null) {
                BlockPos nearest2 = began != null ? began : toward.next(world3, who, null);
                if (nearest2 == null || !nearest2.equals(this.oreNotTake)) {
                    this.oreNotTake = nearest2 == null ? null : nearest2.immutable();
                    McFriend.LOGGER
                        .info(
                            "Боря: своя шахта — руда в {}, а злых рядом {}: не беру",
                            nearest2 == null ? "—" : nearest2.toShortString(),
                            AngryInMine.angryNearby(who)
                        );
                }

                if (toward.oreVein != null) {
                    toward.throwName2(world3, "рядом злые");
                } else if (nearest2 != null) {
                    toward.cannotReach2(world3, nearest2);
                }

                return false;
            }

            boolean angry2Exists = (toward.oreVein != null || began != null) && AngryInMine.angryBy(who, who.blockPosition(), 32.0) != null;
            if ((!sh.danger().isEmpty() || angry2Exists) && (toward.oreVein != null || began != null)) {
                BlockPos nearest2 = began != null ? began : toward.next(world3, who, null);
                Mob angry = nearest2 != null && angry2Exists ? AngryInMine.angryBy(who, nearest2, 10.0) : null;
                if (nearest2 != null && (angry != null || sh.dangerousNearest(nearest2, 10.0))) {
                    McFriend.LOGGER
                        .info(
                            "Боря: своя шахта — руда в {} у {}: не беру",
                            nearest2.toShortString(),
                            angry != null
                                ? "злого (" + angry.getType().getDescription().getString() + " в " + angry.blockPosition().toShortString() + ")"
                                : "опасного места"
                        );
                    if (toward.oreVein != null) {
                        toward.throwName2(world3, angry != null ? "рядом злой" : "у опасного места");
                    } else {
                        toward.cannotReach2(world3, nearest2);
                    }

                    return false;
                }
            }

            if (toward.oreVein == null && began == null) {
                return false;
            }

            this.stands2(who);
            this.mines2 = new Mines();
            this.mines2.begin(who);
            this.minesOreVein = toward.oreVein;
            this.minesWith = who.tickCount;
            this.minesWas = toward.oreVein == null ? 0 : toward.oreVein.mines;
            if (this.minesOreVein != null) {
                BlockPos where = began != null ? began : toward.next(world3, who, null);
                McFriend.LOGGER
                    .info(
                        "Боря: своя шахта — вижу руду: {} в {}, жила {} бл; я в {}, смотрю от {}{}",
                        new Object[]{
                            this.minesOreVein.which.mark,
                            where == null ? "—" : where.toShortString(),
                            this.minesOreVein.block2.size(),
                            ya.toShortString(),
                            toward.selfOffFrom.toShortString(),
                            began == null ? " (докапываю прежнюю, осталось " + toward.remained(world3) + ")" : ""
                        }
                    );
            }
        }

        if (Excess.packed(who) && Excess.tossed(who).isEmpty()) {
            p.throwName = "мешок полон";
            this.endedMines(who, world3, p, "мешок полон");
            return true;
        }

        int was = p.all2();
        this.mines2.tick(who);
        this.what = this.mines2.doing();
        this.task2(who);
        if (p.all2() > was) {
            this.empty = 0;
        }

        if (this.mines2.done(who)) {
            this.endedMines(who, world3, p, null);
        } else if (who.tickCount - this.minesWith > 4800) {
            this.endedMines(who, world3, p, "долго");
        }

        return true;
    }

    private boolean repairsFloor(BoryaEntity who, ServerLevel world3, OwnMine sh) {
        Pickaxe toward = who.pickaxe();
        if (toward.floorKnockedOut.isEmpty()) {
            this.floorWith = -1;
            return false;
        }

        toward.floorKnockedOut.removeIf(pX -> world3.getBlockState(pX).isFaceSturdy(world3, pX, Direction.UP));
        if (toward.floorKnockedOut.isEmpty()) {
            this.floorWith = -1;
            return false;
        }

        if (this.floorWith < 0) {
            this.floorWith = who.tickCount;
            McFriend.LOGGER.info("Боря: своя шахта — чиню пол своего хода: выбито {} бл, я в {}", toward.floorKnockedOut.size(), who.blockPosition().toShortString());
        }

        if (who.tickCount - this.floorWith > 1200) {
            McFriend.LOGGER
                .info(
                    "Боря: своя шахта — пол своего хода за {} с не починил, оставляю: {} бл, я в {}",
                    new Object[]{60, toward.floorKnockedOut.size(), who.blockPosition().toShortString()}
                );
            toward.floorKnockedOut.clear();
            this.floorWith = -1;
            this.stands2(who);
            return false;
        }

        this.what = "чинит свой ход";
        this.task2(who);
        BlockPos ya = Pickaxe.whereStands(world3, who);
        if (who.onGround() && sh.place3(ya) && !toward.floorKnockedOut.contains(ya.below())) {
            Vec3 eye2 = who.getEyePosition();

            for (BlockPos p : toward.floorKnockedOut) {
                AABB cell = new AABB(p);
                if (!(cell.distanceToSqr(eye2) > 20.25) && !who.getBoundingBox().intersects(cell)) {
                    this.stands2(who);
                    if (who.tickCount - this.floorPlacesIn < 8) {
                        return true;
                    }

                    BlockState there2 = world3.getBlockState(p);
                    if (there2.getFluidState().isEmpty() && Route.empty(world3, p, there2)) {
                        if (!Burrow.setDown2(who, world3, p)) {
                            McFriend.LOGGER.info("Боря: своя шахта — выбитый пол в {} нечем заделать, оставляю {} бл", p.toShortString(), toward.floorKnockedOut.size());
                            toward.floorKnockedOut.clear();
                            this.floorWith = -1;
                            return false;
                        }

                        this.floorPlacesIn = who.tickCount;
                        toward.floorKnockedOut.remove(p);
                        McFriend.LOGGER
                            .info(
                                "Боря: своя шахта — поставил блок на место выбитого пола в {}, осталось {}; я в {}",
                                new Object[]{p.toShortString(), toward.floorKnockedOut.size(), ya.toShortString()}
                            );
                        return true;
                    }

                    McFriend.LOGGER.info("Боря: своя шахта — выбитый пол в {} не поставить: там {}", p.toShortString(), there2.getBlock());
                    toward.floorKnockedOut.remove(p);
                    return true;
                }
            }
        }

        BlockPos place3 = byHole(who, world3, sh, toward.floorKnockedOut);
        if (place3 == null) {
            McFriend.LOGGER.info("Боря: своя шахта — к выбитому полу не подойти, оставляю: {} бл, я в {}", toward.floorKnockedOut.size(), ya.toShortString());
            toward.floorKnockedOut.clear();
            this.floorWith = -1;
            return false;
        } else {
            this.go(who, place3, false);
            return true;
        }
    }

    private static BlockPos byHole(BoryaEntity who, ServerLevel world3, OwnMine sh, Set<BlockPos> holes) {
        BlockPos best = null;
        double better = Double.MAX_VALUE;
        double hand = 16.0;
        BlockPos ya = who.blockPosition();

        for (BlockPos p : holes) {
            for (BlockPos toward : BlockPos.betweenClosed(p.offset(-4, -3, -4), p.offset(4, 4, 4))) {
                if (sh.place3(toward) && !holes.contains(toward.below()) && !toward.equals(p)) {
                    double d3 = toward.distSqr(ya);
                    if (!(d3 >= better) && !(new AABB(p).distanceToSqr(Pickaxe.eyeIn(who, toward)) > hand) && Terrain.standable(world3, toward, who.getBbHeight())) {
                        better = d3;
                        best = toward.immutable();
                    }
                }
            }
        }

        return best;
    }

    private static boolean nearby(Pickaxe.Vein oreVein, BlockPos offFrom) {
        for (BlockPos b : oreVein.block2) {
            if (b.distSqr(offFrom) <= 256.0) {
                return true;
            }
        }

        return false;
    }

    private void endedMines(BoryaEntity who, ServerLevel world3, OwnMine.Expedition p, String whySo) {
        if (this.mines2 != null) {
            Pickaxe toward = who.pickaxe();
            Pickaxe.Vein oreVein = this.minesOreVein;
            if (whySo != null && toward.oreVein != null) {
                toward.throwName2(world3, whySo);
            }

            this.mines2.end(who);
            this.mines2 = null;
            this.minesOreVein = null;
            if (oreVein != null) {
                int[] tally = Pickaxe.remainedOpens(world3, who, oreVein);
                McFriend.LOGGER
                    .info(
                        "Боря: своя шахта — с жилой всё ({}): взял {} из {} бл, осталось {}, открытых {} (у лавы или воды {}){}; в счёте похода {} из {}",
                        new Object[]{
                            oreVein.which.mark,
                            oreVein.mines - this.minesWas,
                            oreVein.block2.size(),
                            tally[0],
                            tally[1],
                            tally[2],
                            whySo == null ? "" : " (" + whySo + ")",
                            p.all2(),
                            p.norm
                        }
                    );
                if (tally[1] > 0) {
                    int disassembled = 0;

                    for (BlockPos b : oreVein.block2) {
                        if (disassembled >= 12) {
                            break;
                        }

                        if (Pickaxe.oreWhether(world3, b, oreVein.which) && Pickaxe.opens(world3, b)) {
                            disassembled++;
                            McFriend.LOGGER
                                .info(
                                    "Боря: своя шахта — остался открытый блок: {} в {}; я в {}: {}",
                                    new Object[]{oreVein.which.mark, b.toShortString(), who.blockPosition().toShortString(), Pickaxe.whySoRemained(world3, who, b)}
                                );
                        }
                    }
                }
            }

            this.go2 = null;
            this.notSteppedTo = 0;
            this.inspectsOnPrep = -2;
            this.inspectsThere = null;
        }
    }

    static void inTallyTrip(BoryaEntity who, BlockPos b, Underground.Ore which) {
        OwnMine.Expedition p = who.ownMine().trip();
        if (p != null) {
            int belt = OwnMine.belt(b.getY());
            boolean inTally = p.inTally(belt, which);
            if (inTally) {
                p.diggingOut(belt, which);
            }

            McFriend.LOGGER
                .info(
                    "Боря: своя шахта — выкопал {} в {} (пояс {}: {} из {}{}); всего {} из {}",
                    new Object[]{which.mark, b.toShortString(), belt + 1, p.mines[belt], p.share2[belt], inTally ? "" : ", сверх счёта", p.all2(), p.norm}
                );
        }
    }

    private void beat(BoryaEntity who, ServerLevel world3, OwnMine.Expedition p, BlockPos b, BlockState s) {
        if (!b.equals(this.beat2)) {
            this.newHit(who, world3, b);
            Pickaxe toward = who.pickaxe();
            toward.otherPickaxe = Pickaxe.masterNNotTake(who, s);
            who.toolFor(s);
            toward.otherPickaxe = false;
        }

        ItemStack pickaxe = who.getMainHandItem();
        if (!pickaxe.isCorrectToolForDrops(s)) {
            this.beat2 = null;
        } else if (this.made == 0.0 && Excess.packed(who) && Excess.tossed(who).isEmpty()) {
            p.throwName = "мешок полон";
        } else if (this.hit(who, world3, b, s)) {
            Map<Item, Integer> was = Pickaxe.oreByHim(who);
            Vec3 middle = Vec3.atCenterOf(b);
            int luck = MineProgress.luck();
            if (luck > 0 && who.getRandom().nextDouble() < Mines.LUCK[luck]) {
                for (ItemStack thing2 : Block.getDrops(s, world3, b, null, who, ItemStack.EMPTY)) {
                    Block.popResource(world3, b, thing2);
                }

                world3.sendParticles(ParticleTypes.HAPPY_VILLAGER, middle.x, middle.y, middle.z, 14, 0.45, 0.45, 0.45, 0.0);
            }

            world3.destroyBlock(b, true, who);
            who.underBack(b);
            if (pickaxe.isDamageableItem()) {
                pickaxe.hurtAndBreak(1, who, EquipmentSlot.MAINHAND);
            }

            for (Entry<Item, Integer> e : Pickaxe.oreByHim(who).entrySet()) {
                int howMany = e.getValue() - was.getOrDefault(e.getKey(), 0);
                if (howMany > 0) {
                    who.pickaxe().mines(e.getKey(), howMany);
                }
            }

            Underground.Ore which = Underground.ore(s);
            int belt = OwnMine.belt(b.getY());
            boolean inTally = p.inTally(belt, which);
            if (inTally) {
                p.diggingOut(belt, which);
                this.empty = 0;
            }

            MineProgress.addExperience(Mines.weight(which));
            McFriend.LOGGER
                .info(
                    "Боря: своя шахта — выкопал {} в {} (пояс {}: {} из {}{}); всего {} из {}",
                    new Object[]{which.mark, b.toShortString(), belt + 1, p.mines[belt], p.share2[belt], inTally ? "" : ", сверх счёта", p.all2(), p.norm}
                );
        }
    }

    private void dig(BoryaEntity who, ServerLevel world3, BlockPos where, BlockState s) {
        if (!where.equals(this.beat2)) {
            this.newHit(who, world3, where);
            who.toolFor(s);
        }

        float hardness = s.getDestroySpeed(world3, where);
        if (this.hit(who, world3, where, s)) {
            if (this.onPrepFloorN >= 0) {
                this.empty++;
            }

            boolean take2 = blockForBuilding(s) && Burrow.block(who) < 128 && !Excess.packed(who);
            world3.destroyBlock(where, take2, who);
            if (take2) {
                who.underBack(where);
            }

            ItemStack than = who.getMainHandItem();
            if (hardness > 0.0F && than.isDamageableItem() && ++this.stone % 4 == 0) {
                than.hurtAndBreak(1, who, EquipmentSlot.MAINHAND);
            }
        }
    }

    private static boolean blockForBuilding(BlockState s) {
        return s.is(BlockTags.BASE_STONE_OVERWORLD)
            || s.is(Blocks.COBBLESTONE)
            || s.is(Blocks.COBBLED_DEEPSLATE)
            || s.is(Blocks.DIRT)
            || s.is(Blocks.GRASS_BLOCK)
            || s.is(Blocks.COARSE_DIRT);
    }

    private void newHit(BoryaEntity who, ServerLevel world3, BlockPos where) {
        if (this.beat2 != null) {
            world3.destroyBlockProgress(who.getId(), this.beat2, -1);
        }

        this.beat2 = where.immutable();
        this.made = 0.0;
        this.swing = 0;
    }

    private boolean hit(BoryaEntity who, ServerLevel world3, BlockPos where, BlockState s) {
        Vec3 middle = Vec3.atCenterOf(where);
        Gaze.eye3(who, middle);
        who.digDoes();
        if (this.swing++ % 6 == 0) {
            who.swing(InteractionHand.MAIN_HAND);
            SoundType sound = s.getSoundType();
            world3.playSound(null, where, sound.getHitSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 8.0F, sound.getPitch() * 0.5F);
            world3.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, s), middle.x, middle.y, middle.z, 6, 0.3, 0.3, 0.3, 0.02);
        }

        double tick2 = Math.max(1.0, Breaking.ticksHowOnPrepGround(world3, where, s, who));
        this.made += 1.0 / tick2;
        world3.destroyBlockProgress(who.getId(), where, Math.min(9, (int)(this.made * 10.0)));
        if (this.made < 1.0) {
            return false;
        }

        world3.destroyBlockProgress(who.getId(), where, -1);
        this.beat2 = null;
        this.made = 0.0;
        this.task2(who);
        return true;
    }

    private void up(BoryaEntity who, ServerLevel world3, OwnMine sh, OwnMine.Expedition p) {
        if (this.outing != null) {
            this.outing.back = true;
            this.outing(who, world3, sh, p);
        } else {
            this.what = "поднимается из шахты";
            if (!sh.exists()) {
                p.step2 = OwnMine.Step.FROM_GIVE;
            } else {
                int ya = sh.whereI(who);
                if (ya != 0 && (!Surface.outside(world3, who.blockPosition()) || !who.blockPosition().closerThan(sh.entrance(), 6.0))) {
                    if (this.getsOut2 || this.mines2 != null || !this.repairsFloor(who, world3, sh)) {
                        if (this.getsOut2) {
                            BlockPos there = who.blockPosition();
                            boolean sky = WalkerEntity.choice(world3, there);
                            int ground = sky ? Where.terrain(world3, there.getX(), there.getZ(), net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG) : 0;
                            boolean onPrepGround = sky && (UP_ALONG_OLD || ground - who.getY() <= 0.5);
                            if (onPrepGround || !this.passage2(who, world3, sh, p)) {
                                boolean climbs = this.go2(who);
                                if (sky) {
                                    int toGround = ground - there.getY();
                                    if (!onPrepGround && climbs) {
                                        if (!this.pitWillSay) {
                                            this.pitWillSay = true;
                                            McFriend.LOGGER
                                                .info(
                                                    "Боря: своя шахта — над головой небо, а лаз не докопан (до земли {} бл): лезу дальше; я в {}",
                                                    toGround,
                                                    there.toShortString()
                                                );
                                        }
                                    } else {
                                        BlockPos edge = !onPrepGround && this.towardEdgeStands < 5 ? edge(world3, there) : null;
                                        if (edge == null) {
                                            p.step2 = OwnMine.Step.FROM_GIVE;
                                            this.getsOut2 = false;
                                            this.towardEdgeFromWhere = null;
                                            this.towardEdgeStands = 0;
                                            this.pitWillSay = false;
                                            McFriend.LOGGER
                                                .info(
                                                    "Боря: своя шахта — выбрался наверх не по лестнице, в {}; до земли тут {} бл, ходок {}{}",
                                                    new Object[]{
                                                        there.toShortString(),
                                                        Math.max(0, toGround),
                                                        climbs ? "ещё лез" : "встал",
                                                        onPrepGround ? "" : ", края рядом нет или не взять"
                                                    }
                                                );
                                        } else {
                                            if (who.tickCount - this.sentOffIn >= 20) {
                                                who.onFoot(false);
                                                this.towardEdgeStands = there.equals(this.towardEdgeFromWhere) ? this.towardEdgeStands + 1 : 0;
                                                this.towardEdgeFromWhere = there;
                                                if (who.choiceUp(edge)) {
                                                    this.trip = who.trip();
                                                    this.sentOffIn = who.tickCount;
                                                    McFriend.LOGGER
                                                        .info(
                                                            "Боря: своя шахта — лаз не докопан: над головой небо, а до земли {} бл — долезаю до края {}; я в {}, раз с этого места {}",
                                                            new Object[]{toGround, edge.toShortString(), there.toShortString(), this.towardEdgeStands + 1}
                                                        );
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    this.towardEdgeFromWhere = null;
                                    this.towardEdgeStands = 0;
                                    this.pitWillSay = false;
                                    if (!this.straightStairs(who, world3, sh, p) && !climbs && who.tickCount - this.sentOffIn >= 20) {
                                        who.onFoot(false);
                                        if (who.choiceUp()) {
                                            this.trip = who.trip();
                                            this.sentOffIn = who.tickCount;
                                        }
                                    }

                                    this.waitsPickaxe(who, p, there);
                                }
                            }
                        } else {
                            int storey = ya < 0 ? sh.storeyWhere(who) : -1;
                            if (storey >= 0 && sh.storey(storey).began()) {
                                this.alongLadder = false;
                                this.go(who, sh.storey(storey).platform(), true);
                            } else if (ya < 0) {
                                this.brokeLoose(who);
                                if (this.towardStep == null || !sh.place3(this.towardStep)) {
                                    this.towardStep = nearestWhole(who, world3, sh);
                                }

                                this.go(who, this.towardStep, false);
                            } else {
                                this.towardStep = null;
                                if (this.steppedToTo < 0 || ya < this.steppedToTo) {
                                    this.steppedToTo = ya;
                                    this.breakdowns = 0;
                                }

                                if (ya < this.higherAll) {
                                    this.higherAll = ya;
                                    this.withoutLifts = 0;
                                }

                                if (!WITHOUT_GUARDS_LIFTS && ++this.withoutLifts > 600) {
                                    McFriend.LOGGER
                                        .info(
                                            "Боря: своя шахта — {} с иду по своей лестнице, а выше ступени {} не поднялся: выбираюсь сам; я в {}",
                                            new Object[]{30, this.higherAll, who.blockPosition().toShortString()}
                                        );
                                    McFriend.LOGGER.info("Боря: своя шахта — что вокруг (сторож подъёма): {}", around(world3, who, sh));
                                    this.withoutLifts = 0;
                                    this.getsOut2 = true;
                                    this.towardStep = null;
                                    this.notSteppedTo = 0;
                                    this.breakdowns = 0;
                                    this.alongLadder = false;
                                    this.stands2(who);
                                    return;
                                }

                                if (this.repairs(who, world3, sh, p, ya, ya - 1)) {
                                    return;
                                }

                                this.alongLadder = true;
                                this.go(who, sh.step().get(Math.max(0, ya - 6)), this.breakdowns < 2);
                            }

                            if (this.notSteppedTo >= (ya < 0 && storey < 0 ? 3 : 6) || this.breakdowns >= 6) {
                                McFriend.LOGGER
                                    .info("Боря: своя шахта — по лестнице наверх не пройти, выбираюсь сам; я в {}", who.blockPosition().toShortString());
                                McFriend.LOGGER.info("Боря: своя шахта — что вокруг (не пройти): {}", around(world3, who, sh));
                                this.getsOut2 = true;
                                this.towardStep = null;
                                this.notSteppedTo = 0;
                                this.breakdowns = 0;
                                this.alongLadder = false;
                                this.stands2(who);
                            }
                        }
                    }
                } else {
                    p.step2 = OwnMine.Step.FROM_GIVE;
                    this.getsOut2 = false;
                    McFriend.LOGGER.info("Боря: своя шахта — вышел наверх в {}", who.blockPosition().toShortString());
                }
            }
        }
    }

    // Сам наверх он выбирается прямой лестницей, а её без кирки не выкопать: если и ходок никуда не ведёт,
    // он ждёт кирку. Ожидание видно в деле, пишется в лог и Боря просит кирку, когда игрок рядом.
    // Ожидание относится к одному походу: если поход кончился без кирки (его подняли наверх), в новом
    // походе ждать заново.
    private void waitsPickaxe(BoryaEntity who, OwnMine.Expedition p, BlockPos there) {
        if (p.began != this.pickaxeWaitTrip) {
            this.pickaxeWaitTrip = p.began;
            this.pickaxeWaitLogged = false;
            this.pickaxeAsked = false;
        }

        if (who.existsPickaxe()) {
            if (this.pickaxeWaitLogged) {
                McFriend.LOGGER.info("Боря: своя шахта — кирка есть, выбираюсь дальше; я в {}", there.toShortString());
            }

            this.pickaxeWaitLogged = false;
            this.pickaxeAsked = false;
            return;
        }

        if (this.go2(who)) {
            return;
        }

        this.what = "ждёт кирку: без неё наверх не выбраться";
        if (!this.pickaxeWaitLogged) {
            this.pickaxeWaitLogged = true;
            McFriend.LOGGER
                .info("Боря: своя шахта — выбираюсь сам, а кирки нет: наверх не выкопаться, жду кирку ({}); я в {}", Pickaxe.whichCan(), there.toShortString());
        }

        if (!this.pickaxeAsked && who.tickCount % 20 == 0
            && Remark.say2(who, Lines.MINE_GIVE_PICKAXE, null, Set.of(), Set.of(), Map.of("кирка", Pickaxe.whichCan()))) {
            this.pickaxeAsked = true;
            McFriend.LOGGER.info("Боря: своя шахта — без кирки наверх не выбраться: прошу у тебя ({})", Pickaxe.whichCan());
        }
    }

    private boolean passage2(BoryaEntity who, ServerLevel world3, OwnMine sh, OwnMine.Expedition p) {
        if (this.withoutPassage) {
            return false;
        }

        BlockPos there = who.blockPosition();
        if (who.tickCount - this.moveIn >= 40) {
            this.moveIn = who.tickCount;
            AngryInMine.moveAngry(who, world3, this.stone2);
        }

        if (this.passage.isEmpty() && this.passageSearching == null) {
            if (!AngryInMine.moveExists()) {
                this.stone2 = 2;
                this.passageFailures = 0;
                return false;
            }

            this.stands2(who);
            if (who.tickCount < this.passageNotEarly) {
                this.what = "ждёт в укрытии";
                return true;
            }

            this.moveIn = who.tickCount;
            AngryInMine.moveAngry(who, world3, this.stone2);
            if (!AngryInMine.moveExists()) {
                return false;
            }

            this.passageSearching = AngryInMine.passage(who, world3);
        }

        if (this.passageSearching != null) {
            this.what = "думает, куда копать";
            if (!this.passageSearching.step2(1000)) {
                return true;
            }

            List<BlockPos> path = this.passageSearching.path();
            int node = this.passageSearching.node();
            boolean toGround = this.passageSearching.toGround();
            this.passageSearching = null;
            if (path == null || path.isEmpty()) {
                if (this.stone2 > 1) {
                    this.stone2 = 1;
                    McFriend.LOGGER
                        .info(
                            "Боря: своя шахта — лаза наверх с двумя блоками камня до хода злых нет (узлов {}): тесно, держу один блок; я в {}",
                            node,
                            there.toShortString()
                        );
                    return true;
                } else {
                    this.stone2 = 2;
                    if (++this.passageNo >= 3) {
                        this.withoutPassage = true;
                        sh.ban(Set.of());
                        McFriend.LOGGER
                            .info(
                                "Боря: своя шахта — лаза наверх в обход хода злых нет третий раз подряд (узлов {}): выбираюсь напрямик, как умеет ходок; я в {}",
                                node,
                                there.toShortString()
                            );
                        return false;
                    } else {
                        this.passageNotEarly = who.tickCount + 200;
                        McFriend.LOGGER
                            .info(
                                "Боря: своя шахта — лаза наверх в обход хода злых нет (узлов {}, раз {}): камня рядом нет, жду в укрытии, через 10 с попробую снова; я в {}",
                                new Object[]{node, this.passageNo, there.toShortString()}
                            );
                        return true;
                    }
                }
            }

            this.passageNo = 0;
            int underOneself = 0;

            for (BlockPos toward : path) {
                if (toward.getX() == there.getX() && toward.getZ() == there.getZ() && toward.getY() < there.getY()) {
                    underOneself++;
                }
            }

            this.passage.addAll(path);
            BlockPos end = path.get(path.size() - 1);
            McFriend.LOGGER
                .info(
                    "Боря: своя шахта — лаз наверх в обход хода злых: клеток {}, под себя {}, {} {}, узлов поиска {}, камня до хода держу {} бл; я в {}",
                    new Object[]{
                        path.size(), underOneself, toGround ? "выйдет на землю в" : "пока до", end.toShortString(), node, this.stone2, there.toShortString()
                    }
                );
        }

        BlockPos TRACK;
        for (TRACK = this.passage.peekFirst(); TRACK != null && there.equals(TRACK); TRACK = this.passage.peekFirst()) {
            this.passage.pollFirst();
            this.passageFailures = 0;
        }

        if (TRACK == null) {
            return true;
        }

        this.what = "копает лаз наверх";
        if (TRACK.getX() == there.getX() && TRACK.getZ() == there.getZ() && TRACK.getY() == there.getY() - 1) {
            BlockState s = world3.getBlockState(TRACK);
            if (!s.getFluidState().isEmpty()) {
                this.passageAnew(who, TRACK, "под ногами вода или лава");
                return true;
            }

            if (Route.empty(world3, TRACK, s)) {
                return true;
            }

            if (!Route.breaks(world3, who, sh, Placed.of(world3), TRACK, s, true)) {
                this.passageAnew(who, TRACK, "под ногами нельзя ломать");
                return true;
            }

            this.stands2(who);
            if (Underground.ore(s) != null) {
                this.beat(who, world3, p, TRACK, s);
            } else {
                this.dig(who, world3, TRACK, s);
            }

            return true;
        } else {
            if (Route.sides(there, TRACK) < 0 || Math.abs(TRACK.getY() - there.getY()) > 1) {
                this.passageAnew(who, there, "сошёл с лаза");
                return true;
            }

            if (this.go2(who)) {
                return true;
            }

            boolean stock = false;
            Iterator<BlockPos> far2 = this.passage.iterator();
            far2.next();
            if (far2.hasNext()) {
                stock = far2.next().getY() > TRACK.getY();
            }

            this.passageDig = true;

            HimselfIntoMine.Tier tier;
            try {
                tier = this.ready(who, world3, sh, p, there, TRACK, stock);
            } finally {
                this.passageDig = false;
            }

            switch (tier) {
                case WORK:
                    return true;
                case CANNOT:
                    this.passageAnew(who, this.badWhere, this.badWhySo);
                    return true;
                default:
                    if (TRACK.equals(this.go2) && this.notSteppedTo >= 3) {
                        this.passageAnew(who, TRACK, "на готовую ступень не встал");
                        return true;
                    } else {
                        this.go(who, TRACK, true);
                        return true;
                    }
            }
        }
    }

    private void passageAnew(BoryaEntity who, BlockPos where, String whySo) {
        this.passage.clear();
        this.passageSearching = null;
        this.stands2(who);
        this.passageFailures++;
        McFriend.LOGGER
            .info(
                "Боря: своя шахта — лаз наверх заново ({} раз подряд): {} в {}; я в {}",
                new Object[]{this.passageFailures, whySo, where == null ? "—" : where.toShortString(), who.blockPosition().toShortString()}
            );
        if (this.passageFailures >= 4) {
            this.passageFailures = 0;
            this.passageNotEarly = who.tickCount + 200;
        }
    }

    private static BlockPos edge(ServerLevel world3, BlockPos there) {
        BlockPos best2 = null;
        double nearest = Double.MAX_VALUE;

        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (dx != 0 || dz != 0) {
                    int x = there.getX() + dx;
                    int z = there.getZ() + dz;
                    int top = world3.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                    BlockPos cell = new BlockPos(x, top, z);
                    int lower = Where.lowerTerrain(world3, cell);
                    if (top >= there.getY() - 3 && top <= there.getY() + 6 && lower <= 0 && lower >= -1 && gettingUp(world3, cell)) {
                        double far = cell.distSqr(there);
                        if (far < nearest) {
                            nearest = far;
                            best2 = cell;
                        }
                    }
                }
            }
        }

        return best2;
    }

    private static boolean gettingUp(ServerLevel world3, BlockPos cell) {
        BlockPos under = cell.below();
        return !world3.getBlockState(under).getCollisionShape(world3, under).isEmpty()
            && world3.getFluidState(under).isEmpty()
            && free(world3, cell)
            && free(world3, cell.above());
    }

    private static boolean free(ServerLevel world3, BlockPos cell) {
        return world3.getBlockState(cell).getCollisionShape(world3, cell).isEmpty() && world3.getFluidState(cell).isEmpty();
    }

    private static BlockPos nearestWhole(BoryaEntity who, ServerLevel world3, OwnMine sh) {
        BlockPos best = null;
        double nearest = Double.MAX_VALUE;

        for (BlockPos with : sh.step()) {
            double far = who.distanceToSqr(with.getX() + 0.5, with.getY(), with.getZ() + 0.5);
            if (far < nearest && Terrain.standable(world3, with, who.getBbHeight())) {
                nearest = far;
                best = with;
            }
        }

        return best != null ? best : sh.step().get(sh.nearest2(who));
    }

    private void fromGive(BoryaEntity who, ServerLevel world3, OwnMine sh, OwnMine.Expedition p) {
        this.what = "несёт руду";
        boolean ore = !who.pickaxe().own2(who).isEmpty();
        Player you = you(world3, who, p);
        if (you != null && ore && who.distanceTo(you) > 8.0) {
            if (this.carryWith < 0L) {
                this.carryWith = world3.getGameTime();
                this.carryTrip = p.began;
                this.towardYouDat.reset();
                McFriend.LOGGER.info("Боря: своя шахта — несу руду тебе: до тебя {} бл", (int)who.distanceTo(you));
            }

            if (world3.getGameTime() - this.carryWith <= 1800L) {
                who.onFoot(false);
                if (this.towardYouDat.timeTo(who, you.position(), 2.0)) {
                    BlockPos toward = Spots.near(world3, Spots.of(world3), you.blockPosition(), 1, 2, 2, 2, who.blockPosition(), who.getBbHeight());
                    this.towardYouDat.towardYouDat(who, toward != null ? toward : you.blockPosition(), you.position(), 2.0);
                }

                return;
            }

            McFriend.LOGGER
                .info(
                    "Боря: своя шахта — до тебя с рудой не дошёл за {} с (осталось {} бл): несу, как будто тебя нет рядом",
                    (world3.getGameTime() - this.carryWith) / 20L,
                    (int)who.distanceTo(you)
                );
            you = null;
        }

        this.stands2(who);
        if (this.towardYouDat.go2(who)) {
            who.stop();
        }

        this.carryWith = -1L;
        if (you != null) {
            if (ore) {
                OreForYou.pressed(who, you);
            }

            if (p.behindMe && !who.mine().cannotBehindByYou()) {
                who.flip("ходить за мной", true);
            }

            McFriend.LOGGER
                .info(
                    "Боря: своя шахта — поход кончен ({}), ты рядом: {}; руды {} из {} ({}/{}/{}), за {} с",
                    new Object[]{
                        p.throwName.isEmpty() ? "норма" : p.throwName,
                        ore ? "отдаю тебе" : "отдавать нечего",
                        p.all2(),
                        p.norm,
                        p.mines[0],
                        p.mines[1],
                        p.mines[2],
                        (world3.getGameTime() - p.began) / 20L
                    }
                );
            sh.ended(false);
            this.ended = true;
        } else if (who.home().home() == null && ore) {
            if (p.step2 != OwnMine.Step.AT_MET) {
                McFriend.LOGGER
                    .info(
                        "Боря: своя шахта — поход кончен ({}), ни тебя, ни дома: ношу руду с собой, отдам при встрече", p.throwName.isEmpty() ? "норма" : p.throwName
                    );
            }

            p.step2 = OwnMine.Step.AT_MET;
            p.notEarly = world3.getGameTime() + 100L;
            this.ended = true;
        } else {
            McFriend.LOGGER
                .info(
                    "Боря: своя шахта — поход кончен ({}), тебя рядом нет: {}; руды {} из {} ({}/{}/{}), за {} с",
                    new Object[]{
                        p.throwName.isEmpty() ? "норма" : p.throwName,
                        ore ? "несу домой в сундук" : "нести нечего",
                        p.all2(),
                        p.norm,
                        p.mines[0],
                        p.mines[1],
                        p.mines[2],
                        (world3.getGameTime() - p.began) / 20L
                    }
                );
            sh.ended(p.behindMe);
            this.ended = true;
        }
    }

    private static Player you(ServerLevel world3, BoryaEntity who, OwnMine.Expedition p) {
        Player you = p.whose == null ? null : world3.getPlayerByUUID(p.whose);
        return you != null && you.isAlive() && !you.isSpectator() && you.distanceTo(who) <= 60.0 ? you : null;
    }

    private boolean go2(BoryaEntity who) {
        return this.trip >= 0 && who.trip() == this.trip && who.goalsMove() != null;
    }

    private void stands2(BoryaEntity who) {
        if (this.go2(who)) {
            who.stop();
        }

        this.trip = -1;
        this.go2 = null;
    }

    private void go(BoryaEntity who, BlockPos whereTo, boolean onFoot) {
        boolean thereTo = whereTo.equals(this.go2);
        if (!thereTo) {
            this.notSteppedTo = 0;
        }

        if (!thereTo || !this.go2(who) || who.tickCount - this.sentOffIn > 300) {
            if (!thereTo || who.tickCount - this.sentOffIn >= 20) {
                if (thereTo) {
                    this.notSteppedTo++;
                }

                who.onFoot(onFoot && this.notSteppedTo < 3);
                if (who.sendTo(whereTo)) {
                    if (!thereTo) {
                        OwnMine sh = who.ownMine();
                        McFriend.LOGGER
                            .info(
                                "Боря: своя шахта — иду ({}) к {}, я в {}, на ступени {} из {}, низ {}",
                                new Object[]{
                                    this.what,
                                    whereTo.toShortString(),
                                    who.blockPosition().toShortString(),
                                    sh.whereI(who),
                                    sh.step().size(),
                                    sh.exists() ? sh.lower().toShortString() : "—"
                                }
                            );
                    }

                    this.trip = who.trip();
                    this.go2 = whereTo.immutable();
                    this.sentOffIn = who.tickCount;
                }
            }
        }
    }

    private void illuminate(BoryaEntity who, ServerLevel world3, OwnMine sh) {
        if (who.tickCount - this.torchAt < 20) {
            return;
        }
        BlockPos there = who.blockPosition();
        if (!Where.underGround(world3, there) || !world3.getBlockState(there).isAir() || !world3.getFluidState(there).isEmpty()) {
            return;
        }
        // В Minecraft 1.18+ враждебные мобы спавнятся только при block light == 0.
        // Ставим факел при block light <= 1 (раз в ~12-13 блоков в тоннеле), освещая и вход от ночного спавна.
        if (world3.getBrightness(LightLayer.BLOCK, there) > 1 || world3.getBrightness(LightLayer.SKY, there) >= 14) {
            return;
        }
        // Не ставим на месте, где моб не может заспавниться (например, низкий потолок < 2 блоков)
        if (!world3.getBlockState(there.above()).getCollisionShape(world3, there.above()).isEmpty()) {
            return;
        }
        BlockPos torchWhere = there;
        BlockState torch = Blocks.TORCH.defaultBlockState();
        if (sh.place3(there)) {
            // С нижней ступени лестница ещё пойдёт дальше, и трасса может свернуть в любую стену: ждём следующей ступени
            if (there.equals(sh.lower()) && sh.lower().getY() > OwnMine.BOTTOM && !this.springy) {
                return;
            }
            // На ступени факел на полу лежит на пути: вешаем его на стену тоннеля, на полу - только если стены нет
            torchWhere = null;
            search:
            for (int i = 1; i >= 0; i--) {
                BlockPos cell = there.above(i);
                if (!world3.getBlockState(cell).isAir() || !world3.getFluidState(cell).isEmpty()) {
                    continue;
                }
                for (Direction sides : Plane.HORIZONTAL) {
                    BlockPos wall = cell.relative(sides);
                    if (!this.keepsWall(world3, sh, wall)) {
                        continue;
                    }
                    BlockState onWall = Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, sides.getOpposite());
                    if (onWall.canSurvive(world3, cell)) {
                        torchWhere = cell;
                        torch = onWall;
                        break search;
                    }
                }
            }
        }
        if (torchWhere == null) {
            torchWhere = there;
        }
        if (torch.is(Blocks.TORCH)) {
            BlockPos floor2 = there.below();
            if (!world3.getBlockState(floor2).isFaceSturdy(world3, floor2, Direction.UP) || this.willDig(sh, floor2)) {
                return;
            }
        }
        if (!this.takeTorch(who)) {
            return;
        }
        world3.setBlock(torchWhere, torch, 3);
        world3.playSound(null, torchWhere, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.8F, 1.0F);
        who.swing(InteractionHand.MAIN_HAND);
        this.torchAt = who.tickCount;
        McFriend.LOGGER
            .info(
                "Боря: своя шахта — поставил факел в {} {} (свет был <= 1)",
                torchWhere.toShortString(),
                torch.is(Blocks.WALL_TORCH) ? "на стену" : "на пол"
            );
    }

    // Блок под настенный факел: не часть лестницы (ни выкопанной, ни намеченной трассы) и не коридор или ветка этажа,
    // не руда и не песок/гравий, иначе Боря сам его выкопает или он осыплется, и факел упадёт
    private boolean keepsWall(ServerLevel world3, OwnMine sh, BlockPos wall) {
        if (sh.own2(wall) || sh.floor2(wall) || sh.notDig().contains(wall) || this.willDig(sh, wall)) {
            return false;
        }
        BlockState s = world3.getBlockState(wall);
        return Underground.ore(s) == null && !(s.getBlock() instanceof FallingBlock);
    }

    // Блок, который Боря ещё выкопает: на намеченной трассе лестницы или в разметке коридоров и веток этажа
    private boolean willDig(OwnMine sh, BlockPos where) {
        if (sh.storeyPlanned(where)) {
            return true;
        }
        for (BlockPos TRACK : this.plan) {
            if (where.getX() == TRACK.getX() && where.getZ() == TRACK.getZ() && where.getY() >= TRACK.getY() - 1 && where.getY() <= TRACK.getY() + 2) {
                return true;
            }
        }
        return false;
    }

    private boolean takeTorch(BoryaEntity who) {
        for (int i = 0; i < 27; i++) {
            ItemStack s = who.bag().getItem(i);
            if (s.is(Items.TORCH)) {
                s.shrink(1);
                if (s.isEmpty()) {
                    who.bag().setItem(i, ItemStack.EMPTY);
                }
                who.bag().setChanged();
                return true;
            }
        }

        // Пробуем скрафтить 4 факела из угля + палки (при необходимости делаем палки из досок/брёвен)
        int coalSlot = -1;
        for (int i = 0; i < 27; i++) {
            ItemStack s = who.bag().getItem(i);
            if (s.is(Items.COAL) || s.is(Items.CHARCOAL)) {
                coalSlot = i;
                break;
            }
        }
        if (coalSlot < 0) {
            return false;
        }

        int stickSlot = findStick(who);
        if (stickSlot < 0) {
            int planksSlot = -1;
            for (int i = 0; i < 27; i++) {
                ItemStack s = who.bag().getItem(i);
                if (s.is(ItemTags.PLANKS) && s.getCount() >= 2) {
                    planksSlot = i;
                    break;
                }
            }
            if (planksSlot < 0) {
                for (int i = 0; i < 27; i++) {
                    ItemStack s = who.bag().getItem(i);
                    if (s.is(ItemTags.LOGS)) {
                        s.shrink(1);
                        if (s.isEmpty()) {
                            who.bag().setItem(i, ItemStack.EMPTY);
                        }
                        if (who.bag() instanceof net.donila.friend.entity.BoryaSack m) {
                            m.addItem(new ItemStack(Items.OAK_PLANKS, 4));
                        }
                        for (int j = 0; j < 27; j++) {
                            if (who.bag().getItem(j).is(ItemTags.PLANKS) && who.bag().getItem(j).getCount() >= 2) {
                                planksSlot = j;
                                break;
                            }
                        }
                        break;
                    }
                }
            }
            if (planksSlot >= 0) {
                ItemStack d3 = who.bag().getItem(planksSlot);
                d3.shrink(2);
                if (d3.isEmpty()) {
                    who.bag().setItem(planksSlot, ItemStack.EMPTY);
                }
                if (who.bag() instanceof net.donila.friend.entity.BoryaSack m) {
                    m.addItem(new ItemStack(Items.STICK, 4));
                }
                stickSlot = findStick(who);
            }
        }

        if (stickSlot < 0) {
            return false;
        }

        ItemStack coal = who.bag().getItem(coalSlot);
        coal.shrink(1);
        if (coal.isEmpty()) {
            who.bag().setItem(coalSlot, ItemStack.EMPTY);
        }
        ItemStack stick = who.bag().getItem(stickSlot);
        stick.shrink(1);
        if (stick.isEmpty()) {
            who.bag().setItem(stickSlot, ItemStack.EMPTY);
        }
        if (who.bag() instanceof net.donila.friend.entity.BoryaSack m) {
            m.addItem(new ItemStack(Items.TORCH, 3));
        }
        who.bag().setChanged();
        return true;
    }

    private static int findStick(BoryaEntity who) {
        for (int i = 0; i < 27; i++) {
            if (who.bag().getItem(i).is(Items.STICK)) {
                return i;
            }
        }
        return -1;
    }

    private boolean straightStairs(BoryaEntity who, ServerLevel world3, OwnMine sh, OwnMine.Expedition p) {
        if (!who.existsPickaxe() || this.straightFailures >= STRAIGHT_FAILURES) {
            return false;
        }

        BlockPos there = who.blockPosition();
        // В прыжке и в падении blockPosition() не клетка, с которой строится ступень: считаем только с земли.
        boolean onGround = who.onGround() || who.isInWater() || who.onClimbable();
        if (this.straightCalledAt < 0 || who.tickCount < this.straightCalledAt || who.tickCount - this.straightCalledAt > 20) {
            this.straightStep = null;
            this.straightFrom = null;
            this.straightTop = there.getY();
            this.straightGainedAt = who.tickCount;
        }

        this.straightCalledAt = who.tickCount;
        if (onGround && there.getY() > this.straightTop) {
            this.straightTop = there.getY();
            this.straightGainedAt = who.tickCount;
        }

        if (who.tickCount - this.straightGainedAt > STRAIGHT_STALL) {
            this.straightStalls++;
            boolean giveUp = this.straightStalls >= STRAIGHT_STALLS;
            McFriend.LOGGER
                .info(
                    "Боря: своя шахта — прямая лестница: {} с не поднялся выше y {} (ступень {}, сторона {}), раз {} из {}: {}; я в {}",
                    new Object[]{
                        STRAIGHT_STALL / 20,
                        this.straightTop,
                        this.straightStep == null ? "—" : this.straightStep.toShortString(),
                        this.straightSide,
                        this.straightStalls,
                        STRAIGHT_STALLS,
                        giveUp ? "бросаю, выбираюсь как получится" : "пробую другую сторону",
                        there.toShortString()
                    }
                );
            this.stands2(who);
            this.straightStep = null;
            this.straightFrom = null;
            this.straightTop = there.getY();
            this.straightGainedAt = who.tickCount;
            if (giveUp) {
                this.straightFailures = STRAIGHT_FAILURES;
                return false;
            }

            if (this.straightSide != null) {
                this.straightSide = this.straightSide.getClockWise();
            }
        }

        if (this.straightStep != null && onGround) {
            if (there.equals(this.straightStep) || who.whereStands().equals(this.straightStep)) {
                this.straightStep = null;
                this.straightFrom = null;
            } else if (!there.closerThan(this.straightFrom, 1.5)) {
                McFriend.LOGGER
                    .info(
                        "Боря: своя шахта — прямая лестница: сошёл со ступени {}, не встав на {}: считаю ступень заново; я в {}",
                        new Object[]{this.straightFrom.toShortString(), this.straightStep.toShortString(), there.toShortString()}
                    );
                this.straightStep = null;
                this.straightFrom = null;
            }
        }

        if (this.straightStep != null) {
            HimselfIntoMine.Tier resultCode = this.ready(who, world3, sh, p, this.straightFrom, this.straightStep, true);
            if (resultCode != HimselfIntoMine.Tier.CANNOT) {
                return this.straightGoes(who, this.straightStep, resultCode);
            }

            McFriend.LOGGER
                .info(
                    "Боря: своя шахта — прямая лестница: ступень {} не сделать, {} в {}: ищу другую",
                    new Object[]{this.straightStep.toShortString(), this.badWhySo, this.badWhere.toShortString()}
                );
            this.straightStep = null;
            this.straightFrom = null;
        }

        if (!onGround) {
            // Ступени нет, а он в воздухе: ждём приземления, иначе ступень считается на блок выше.
            return true;
        }

        if (this.straightSide == null) {
            HomeMemory.Home home = who.home().home();
            if (home != null) {
                double dx = home.x() - who.getX();
                double dz = home.z() - who.getZ();
                this.straightSide = Math.abs(dx) >= Math.abs(dz)
                    ? (dx >= 0.0 ? Direction.EAST : Direction.WEST)
                    : (dz >= 0.0 ? Direction.SOUTH : Direction.NORTH);
            } else {
                this.straightSide = who.getDirection();
            }
        }

        Direction[] orderly = new Direction[]{
            this.straightSide,
            this.straightSide.getClockWise(),
            this.straightSide.getCounterClockWise(),
            this.straightSide.getOpposite()
        };

        for (Direction d3 : orderly) {
            BlockPos TRACK = there.relative(d3).above();
            HimselfIntoMine.Tier resultCode = this.ready(who, world3, sh, p, there, TRACK, true);
            if (resultCode != HimselfIntoMine.Tier.CANNOT) {
                this.straightSide = d3;
                this.straightStep = TRACK.immutable();
                this.straightFrom = there.immutable();
                return this.straightGoes(who, TRACK, resultCode);
            }
        }

        this.straightFailures++;
        return false;
    }

    private boolean straightGoes(BoryaEntity who, BlockPos TRACK, HimselfIntoMine.Tier resultCode) {
        this.straightFailures = 0;
        if (resultCode == HimselfIntoMine.Tier.WORK) {
            this.what = "копает прямую лестницу наверх";
            return true;
        }

        this.what = "поднимается по лестнице наверх";
        // Ходок мог сказать «дошёл», а на ступень не встал: шлём снова, но не каждый тик.
        boolean goesThere = who.trip() == this.trip && TRACK.equals(who.goalsMove());
        boolean justStopped = who.goalsMove() == null && who.tickCount - this.sentOffIn < 10;
        if (!goesThere && !justStopped) {
            who.onFoot(true);
            who.building3(true);
            who.swimming(true);
            who.sendToExact(TRACK);
            this.trip = who.trip();
            this.sentOffIn = who.tickCount;
        }

        return true;
    }

    private enum Tier {
        READY,
        WORK,
        CANNOT;
    }
}
