package net.donila.friend.entity;

import net.donila.friend.module.AdAstraConditions;
import net.donila.friend.module.CreateTerrain;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.donila.friend.platform.Platform;
import net.donila.friend.McFriend;
import net.donila.friend.debug.RouteReport;
import net.donila.friend.debug.TickMeter;
import net.donila.friend.diary.Where;
import net.donila.friend.drop.Drops;
import net.donila.friend.item.FormerOwnerPickaxe;
import net.donila.friend.mind.Settings;
import net.donila.friend.move.Breaking;
import net.donila.friend.move.Danger;
import net.donila.friend.move.Escape;
import net.donila.friend.move.Flood;
import net.donila.friend.move.Hazard;
import net.donila.friend.move.Heat;
import net.donila.friend.move.Move;
import net.donila.friend.move.Moves;
import net.donila.friend.move.Route;
import net.donila.friend.move.Router;
import net.donila.friend.move.Snapshot;
import net.donila.friend.move.Surface;
import net.donila.friend.move.Terrain;
import net.donila.friend.move.Thinker;
import net.donila.friend.move.Tools;
import net.donila.friend.talk.PlayerLanguage;
import net.donila.friend.task.Pickaxe;

import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.PowderSnowBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class WalkerEntity extends PathfinderMob {
    private static final double SPEED_FACTOR = 2.158;
    public static final double SPRINT_FACTOR = 1.3;
    public static final double RUN_SPEED = 0.3606;
    public static final double DEFAULT_SPEED = 0.27738461538461534;
    public static final double WALK_SPEED = 0.3163;
    private boolean running;
    /** 0 — хвост качается, 1 — прижат к телу. tailTuckO — значение на прошлом тике, для кадра. */
    private float tailTuck;
    private float tailTuckO;
    private static final float TAIL_TUCK_STEP = 0.2F;
    private static final double ARRIVED = 0.45;
    private static final int STUCK_TICKS = 40;
    private static final double BRAKE_FROM = 0.9;
    private static final double MIN_APPROACH = 0.5;
    private static final double ASCEND_REACH = 1.4;
    private static final double STILL_BELOW = 0.3;
    private static final int SEARCH_COOLDOWN = 10;
    private static final int MAX_FRUITLESS = 3;
    private static final int MAX_FRUITLESS_AIMED = 12;
    private BlockPos goal;
    private BlockPos exitUp;
    private boolean exitSearch;
    private boolean upTrip;
    private boolean upOrder;
    private boolean exitNo;
    private Route route = Route.NONE;
    private int step;
    private int stuck;
    private BlockPos opened;
    private boolean closesBehindSelf;
    private boolean doorDoes;
    private BlockPos toPress;
    private int turning;
    private static final int TURN_TICKS = 6;
    private double closest;
    private int fruitless;
    private int sinceSearch;
    private static final double SUNK = 0.3;
    private static final float TILT_EASE = 0.25F;
    public static boolean tracing;
    private int traced;
    private BlockPos digging;
    private double digProgress;
    private int sinceSwing;
    private final List<BlockPos> breaking = new ArrayList<>(4);
    private int sinceReport;
    public static final double STEP_HEIGHT = 0.6;
    private final SimpleContainer bag = this instanceof BoryaEntity ? new BoryaSack() : new SimpleContainer(27);
    private static final int BAG_SLOTS = 27;
    private boolean held;
    private WalkerEntity.Mode mode = WalkerEntity.Mode.FULL;
    private boolean towardGoalsOrder;
    private boolean upTowardGoal;
    private boolean exactly;
    private int feetOrderedTick = Integer.MIN_VALUE;
    private final WalkerEntity.Tally tally = new WalkerEntity.Tally();
    private int digDoesIn = -100;
    private static final double RUN_FROM = 10.0;
    private static final double DETOUR_LIMIT = 2.0;
    private long nearestTick;
    private boolean usuallyEmpty;
    protected static final long LONG_NOT_NEAREST = 3600L;
    private boolean usuallyExhausted;
    private boolean startNOffFromFeet;
    private boolean upThen;
    public static volatile boolean AFTER_TRANSFER_GO = true;
    private BlockPos standInSaid;
    private int delaySearching;
    private int answerNotEarly;
    private int rejoinAt = -1;
    private Move missed;
    private final Map<Router.Leap, WalkerEntity.LeapFailure> failures = new HashMap<>();
    private static final int FAILS_TO_BAN = 3;
    private static final long BAN_TICKS = 1200L;
    private static final double REJOIN_REACH = 8.0;
    private static final int SHIFT_MOVE = 8;
    private Thinker thinking;
    private boolean thinkingRun;
    private String thinkingWhy = "";
    private boolean thinkingTrial;
    private boolean thinkingKeep;
    private BlockPos thinkingFrom;
    private BlockPos thinkingGoal;
    private Route next = Route.NONE;
    private static final double AIM_MS = 300.0;
    private static final int AIM_TICKS = 2;
    private static final int REFRESH_LOG_EVERY = 20;
    private int quietRefresh;
    private static final double AHEAD_MS = 2000.0;
    private UUID orderedBy;
    private float searchMillis;
    private int searchCells;
    private int searchesTotal;
    private double searchMillisTotal;
    private int waitStockWith = -1;
    private static final int WAIT_STOCK = 10;
    private int rowsTick = -1000;
    private static final int SWIM_DEPTH = 2;
    private boolean wasAfloat;
    private float swimPitch;
    private BlockPos closesFrom;
    private int leavingTick;
    private Vec3 leavingWhereTo;
    private static final int LEAVING = 20;
    private static final double STEP_AWAY = 1.3;
    private static final double DOOR_FORGETS = 8.0;
    private String label = "";
    private int getsOut2;
    private int gently;
    private BlockPos exit;
    private long nowhereWhen = -1000L;
    private int waitsOut = -1;
    private static final int AGAIN_WAIT = 40;
    private static final int GENTLY = 30;
    private static final int GENTLY_STICKY = 100;
    private static final int SWING_TICKS = 6;
    private static final double REACH = 3.2;
    private boolean laying;
    private int layRest;
    private static final double THIN = 0.3;
    private static final double SNOW = 1.3;
    private static final double SMALL_GAS = 0.57;
    private static final double DUCK_ROOM = 0.05;
    private static final double DUCK_SPEED = 0.08;
    public static final Map<UUID, Predicate<Move>> standAWhileOnPrepWall = new ConcurrentHashMap<>();
    private boolean standsNow;
    private int standsTick;
    private static final double SLIPPERY = 0.61;
    private static final int GLIDE_LOOK = 8;
    private static final double GLIDE_REACH = 5.0;
    private static final double SHARP_TURN = 60.0;
    private static final double SOFT_TURN = 25.0;
    private static final double SHARP_SPEED = 0.03;
    private static final double SOFT_SPEED = 0.1;
    private static final int HEAT_EVERY = 4;
    private static final int HEAT_AHEAD = 6;
    private static final int HEAT_REPLAN = 20;
    private Heat heat = Heat.NONE;
    private int heatAge = 4;
    private boolean fleeing;
    private BlockPos resumeGoal;
    private UUID resumeOwner;
    private long heatReplanAt = -1000000L;
    private BlockPos heatReplanCell;
    private boolean heatSameSaid;
    private static final int HEAT_SAME = 200;
    public static int goAroundFire;
    private long nowhereAt = -1000000L;
    private Flood flood = Flood.NONE;
    private int floodAge = 4;
    private static final int SHORE_BLOCK = 40;
    private static final int SHORE_CELL = 6000;
    private long shoreSearchIn;
    private static final double FROM_WATER_OFF_FROM_ANGRY = 8.0;
    public static volatile int WAY_ANGRY = 6;
    private static final double ALARM_N = 10.0;
    private static final double FROM_RUNS_NEAREST = 10.0;
    private static final double CLOSE_6 = 6.0;
    private static final int STOCK_MOVE = 3;
    private static final double CUT_NOT_NEAREST = 14.0;
    private double angryTo = Double.MAX_VALUE;
    private int angryToTick = -1000000;
    private static final int THREAT_EVERY = 5;
    private static final double CIRCLE_EXIT = 20.0;
    private static final double CLOSE = 8.0;
    private static final int FROM_RUNS_TO = 22;
    private static final int FROM_RUNS_BLOCK = 26;
    private static final int FROM_RUNS_CELL = 2500;
    private static final int DETOUR_NOT_OFTEN = 10;
    private static final int DETOUR_BY_GOALS_NOT_OFTEN = 60;
    private static final int FROM_RUNS_NOT_OFTEN = 20;
    private boolean detourGo;
    private boolean detourToOwn;
    private List<Move> detourTail = List.of();
    private boolean detourSteppedToWould;
    private long detourIn = -1000000L;
    private long fromRunsIn = -1000000L;
    private boolean shiftNOnPrepMove;
    private List<Move> own2 = List.of();
    private boolean ownSteppedTo;
    private boolean waitOwn;
    public int detour2;
    public int fromRuns2;
    private static final double JUMP_VELOCITY = 0.42;
    private static final double STRAIGHT_ON = 0.7;
    private static final double MIN_LEAP = 0.15;
    private static final int MAX_AIR = 40;
    private static final double ALIGN = 0.15;
    private static final double CENTER_PULL = 0.5;
    private static final double CENTER_PACE = 0.2;
    private static final double FOOTHOLD = 0.1;
    private static final double LEAP_MARGIN = 0.9;
    private boolean leaping;
    private int airTicks;
    private boolean leftGround;
    private boolean crashed;
    private double launchSpeed;
    private boolean braking;
    private double leapX;
    private double leapZ;
    private BlockPos bubble;
    private static final int AIR_SHARE = 3;
    private static final double DOWN_BEHIND_TICK = 0.19;
    private static final double UP_BEHIND_TICK = 0.15;
    private static final int ROUTE_AHEAD = 40;
    private static final int MOVE_TICK = 10;
    private static final int AIR_STOCK = 30;
    private static final int AIR_STRIPE = 20;
    private static final int WATER_FAR = 64;
    private static final int NOT_SWIM_TO = 1000000;
    private static final int SPRINGY_TICK = 20;
    private static final int SPRINGY_WAIT = 200;
    private boolean dive;
    private static final double EYE_UNDER_DOOR = 1.9;
    private int bubbleWet;
    private static final int BUBBLE_WET = 20;
    private boolean toFull;
    private double surfacedY;
    private int surfacedTick;
    private long upCloses;
    private final ArrayDeque<BlockPos> ownDoor = new ArrayDeque<>();
    private BlockPos mineWhere;
    private int mineStep;
    private int minePause;

    public static double ticksPerBlock(double attribute) {
        return attribute < 1.0E-6 ? Double.MAX_VALUE : 1.0 / (2.158 * attribute * attribute);
    }

    public void closesBehindSelf(boolean must) {
        this.closesBehindSelf = must;
    }

    public WalkerEntity(EntityType<? extends WalkerEntity> type, Level level) {
        super(type, level);
        this.moveControl = new Steering(this);
        this.jumpControl = new Hop(this);
    }

    public static Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 20.0)
            .add(Attributes.MOVEMENT_SPEED, 0.27738461538461534)
            .add(Attributes.STEP_HEIGHT, 0.6)
            .add(Attributes.MINING_EFFICIENCY)
            .add(Attributes.BLOCK_BREAK_SPEED);
    }

    protected void registerGoals() {
        this.getNavigation().setCanFloat(true);
    }

    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        this.applyDefaultSpeed();
        this.readBag(nbt);
        if (nbt.contains("Режим")) {
            this.mode = nbt.getBoolean("Режим") ? WalkerEntity.Mode.DIRECTION : WalkerEntity.Mode.FULL;
        }
    }

    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        this.writeBag(nbt);
        nbt.putBoolean("Режим", this.mode == WalkerEntity.Mode.DIRECTION);
    }

    public Container bag() {
        return this.bag;
    }

    public int howMany(Item what) {
        int found = this.getMainHandItem().is(what) ? this.getMainHandItem().getCount() : 0;

        for (int slot = 0; slot < this.bag.getContainerSize(); slot++) {
            ItemStack stack = this.bag.getItem(slot);
            if (stack.is(what)) {
                found += stack.getCount();
            }
        }

        return found;
    }

    public ItemStack stow(ItemStack stack) {
        return this.bag.addItem(stack);
    }

    private void writeBag(CompoundTag tag) {
        ListTag list = new ListTag();

        for (int slot = 0; slot < this.bag.getContainerSize(); slot++) {
            ItemStack stack = this.bag.getItem(slot);
            if (!stack.isEmpty()) {
                CompoundTag one = new CompoundTag();
                one.putByte("Место", (byte)slot);
                list.add(stack.save(this.registryAccess(), one));
            }
        }

        tag.put("Мешок", list);
    }

    private void readBag(CompoundTag tag) {
        this.bag.clearContent();
        ListTag list = tag.getList("Мешок", 10);

        for (int i = 0; i < list.size(); i++) {
            CompoundTag one = list.getCompound(i);
            int slot = one.getByte("Место") & 255;
            if (slot < this.bag.getContainerSize()) {
                ItemStack.parse(this.registryAccess(), one).ifPresent(stack -> this.bag.setItem(slot, stack));
            }
        }
    }

    private void openBag(Player player) {
        if (player instanceof ServerPlayer) {
            player.openMenu(new MenuProvider() {
                public Component getDisplayName() {
                    return Component.literal(PlayerLanguage.tr(player, "Мешок Ходока"));
                }

                public AbstractContainerMenu createMenu(int id, Inventory theirs, Player who) {
                    return new ChestMenu(MenuType.GENERIC_9x3, id, theirs, WalkerEntity.this.bag, 3) {
                        public void removed(Player player) {
                            super.removed(player);
                            if (WalkerEntity.this.goal != null) {
                                McFriend.LOGGER.info(WalkerEntity.this.label() + "Ходок: в мешке что-то поменяли — пересчитываю");
                                WalkerEntity.this.replan();
                            }
                        }
                    };
                }
            });
        }
    }

    protected boolean quietGo() {
        return false;
    }

    public void applyDefaultSpeed() {
        this.applySpeed(true);
    }

    private void applySpeed(boolean loud) {
        boolean run = this.running && !this.held && !this.quietGo();
        this.setSprinting(run);
        double base = run ? 0.27738461538461534 : 0.3163;
        AttributeInstance attribute = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (attribute != null) {
            if (!(Math.abs(attribute.getBaseValue() - base) < 1.0E-6)) {
                double effective = run ? 0.3606 : 0.3163;
                if (loud) {
                    McFriend.LOGGER
                        .info(
                            this.label() + "Ходок: {} — база {}, действует {}, {} бл/тик, {} тиков на блок",
                            new Object[]{
                                run ? "БЕГОМ" : "ШАГОМ",
                                String.format("%.4f", base),
                                String.format("%.4f", effective),
                                String.format("%.4f", 1.0 / ticksPerBlock(effective)),
                                String.format("%.2f", ticksPerBlock(effective))
                            }
                        );
                }

                attribute.setBaseValue(base);
            }
        }
    }

    private void hold(Move move) {
        Move next = this.step + 1 < this.route.size() ? this.route.move(this.step + 1) : null;
        boolean runUp = leaps(move) || leaps(next);
        this.hold(!runUp && (tricky(move) || tricky(next) || this.icy(move) || this.icy(next)));
    }

    private boolean icy(Move move) {
        return move != null && (this.slippery(move.from()) || this.slippery(move.to()));
    }

    private boolean slippery(BlockPos feet) {
        return Terrain.slippery(this.level(), feet);
    }

    private void hold(boolean want) {
        if (this.held != want) {
            this.held = want;
            this.applySpeed(false);
        }
    }

    private static boolean tricky(Move move) {
        if (move == null) {
            return false;
        }

        return switch (move.kind()) {
            case JUMP, DROP -> false;
            case ASCEND, DIG, BRIDGE, PILLAR, STEP_OUT, DRY_SHAFT -> true;
            default -> !move.breaks().isEmpty();
        };
    }

    private static boolean leaps(Move move) {
        return move != null && (move.kind() == Move.Kind.JUMP || move.kind() == Move.Kind.DROP);
    }

    public boolean removeWhenFarAway(double distanceSquared) {
        return false;
    }

    public WalkerEntity.Mode mode() {
        return this.mode;
    }

    public WalkerEntity.Mode flipMode() {
        this.mode = this.mode == WalkerEntity.Mode.FULL ? WalkerEntity.Mode.DIRECTION : WalkerEntity.Mode.FULL;
        if (this.goal != null) {
            this.replan();
        }

        return this.mode;
    }

    public boolean sendTo(BlockPos destination) {
        return this.sendTo(destination, null);
    }

    public boolean sendTo(BlockPos destination, Player owner) {
        if (!this.level().isClientSide && !this.exactly) {
            destination = Terrain.footing(this.level(), destination, this.body().height());
        }

        if (owner == null && !this.level().isClientSide) {
            destination = this.cooler(destination);
        }

        this.goal = destination;
        this.exitUp = null;
        this.exitNo = false;
        this.upTrip = this.upOrder;
        this.upTowardGoal = this.towardGoalsOrder;
        this.closest = Double.MAX_VALUE;
        this.fruitless = 0;
        this.nearestTick = this.level().getGameTime();
        this.usuallyEmpty = false;
        this.sinceSearch = 10;
        this.orderedBy = owner == null ? null : owner.getUUID();
        return this.replan();
    }

    public boolean choiceUp() {
        BlockPos there = this.blockPosition();
        Level level = this.level();
        BlockPos top = new BlockPos(there.getX(), level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, there.getX(), there.getZ()), there.getZ());
        this.upOrder = true;

        try {
            if (!underGround(level, there) && !choice(level, there)) {
                int edge = Integer.MAX_VALUE;

                for (Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                    BlockPos toward = there.relative(d);
                    edge = Math.min(edge, level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, toward.getX(), toward.getZ()));
                }

                return this.sendToExact(new BlockPos(there.getX(), edge, there.getZ()));
            } else {
                return this.sendTo(top);
            }
        } finally {
            this.upOrder = false;
        }
    }

    public boolean choiceUp(BlockPos edge) {
        this.upOrder = true;
        this.towardGoalsOrder = true;

        try {
            return this.sendTo(edge);
        } finally {
            this.upOrder = false;
            this.towardGoalsOrder = false;
        }
    }

    public boolean reaim(BlockPos destination, boolean exactly) {
        if (!this.level().isClientSide && this.goal != null && this.getsOut2 <= 0 && !this.fleeing && !this.upTrip) {
            BlockPos whereTo = exactly ? destination : Terrain.footing(this.level(), destination, this.body().height());
            whereTo = this.cooler(whereTo);
            BlockPos there = this.blockPosition();
            long dx = there.getX() - whereTo.getX();
            long dz = there.getZ() - whereTo.getZ();
            if (this.exitUp != null && dx * dx + dz * dz > 40000L && this.underGround(there)) {
                this.goal = whereTo;
                return true;
            }

            if (this.thinking == null || !this.route.isEmpty() && this.step < this.route.size()) {
                if (this.route.isEmpty() || this.step >= this.route.size()) {
                    return false;
                } else if (!this.route.reached() && !this.route.exhausted()) {
                    this.goal = whereTo;
                    this.closest = Double.MAX_VALUE;
                    this.fruitless = 0;
                    this.nearestTick = this.level().getGameTime();
                    return true;
                } else {
                    this.goal = whereTo;
                    this.exitUp = null;
                    this.exitNo = false;
                    this.closest = Double.MAX_VALUE;
                    this.fruitless = 0;
                    this.nearestTick = this.level().getGameTime();
                    this.next = Route.NONE;
                    int along = this.step + 1;
                    this.route = new Route(
                        List.copyOf(this.route.moves().subList(0, Math.min(along, this.route.size()))), false, this.route.visited(), false, this.route.clipped()
                    );
                    McFriend.LOGGER
                        .info(
                            this.label() + "Ходок: перецелился на ходу — {}, доделываю ход {} из {}, новую дорогу считаю от {}",
                            new Object[]{whereTo.toShortString(), this.step + 1, this.route.size(), this.route.target(this.route.size() - 1).toShortString()}
                        );
                    this.begin(this.runsNow(), "перецелился", false, true);
                    return true;
                }
            } else {
                this.goal = whereTo;
                this.closest = Double.MAX_VALUE;
                this.fruitless = 0;
                this.nearestTick = this.level().getGameTime();
                return true;
            }
        } else {
            return false;
        }
    }

    public boolean sendToExact(BlockPos destination) {
        this.exactly = true;

        try {
            return this.sendTo(destination, null);
        } finally {
            this.exactly = false;
        }
    }

    public void move(float AHEAD, float aside, double speed) {
        if (this.moveControl instanceof Steering rudder) {
            rudder.move(AHEAD, aside, speed);
        }
    }

    public void stop() {
        this.goal = null;
        this.exitUp = null;
        this.upTrip = false;
        this.upTowardGoal = false;
        this.leaping = false;
        this.stopDigging();
        if (this.thinking != null) {
            this.thinking.drop();
            this.thinking = null;
        }

        this.rejoinAt = -1;
        this.shiftNRoadReset();
        this.next = Route.NONE;
        this.waitStockWith = -1;
        this.route = Route.NONE;
        this.step = 0;
        this.getNavigation().stop();
        this.running = false;
        this.applyDefaultSpeed();
    }

    public Route getRoute() {
        return this.route;
    }

    public boolean searchRoad() {
        return this.thinking != null;
    }

    public BlockPos goalsMove() {
        return this.goal;
    }

    public boolean inJump() {
        return this.leaping;
    }

    public boolean crouchNow() {
        return this.crouch();
    }

    public int stuckNow() {
        return this.stuck;
    }

    public BlockPos diggingNow() {
        return this.digging;
    }

    public int tickAir() {
        return this.airTicks;
    }

    public int moveRoute() {
        return this.step;
    }

    public boolean run() {
        return this.running;
    }

    public boolean feetInRidesBody() {
        return this.feetOrderedTick >= this.tickCount - 1;
    }

    protected void roadNo(BlockPos whereTo) {
    }

    public WalkerEntity.Tally tally() {
        return this.tally;
    }

    public boolean digNow() {
        return !this.breaking.isEmpty() || this.tickCount - this.digDoesIn <= 1;
    }

    public void digDoes() {
        this.digDoesIn = this.tickCount;
    }

    public boolean putsNow() {
        return this.laying;
    }

    public int getStep() {
        return this.step;
    }

    public static Moves.Body defaultBody() {
        return defaultBody(false);
    }

    public static Moves.Body defaultBody(boolean run) {
        double attribute = run ? 0.3606 : 0.3163;
        EntityDimensions size = ModEntities.WALKER.getDimensions();
        Moves.Body body = new Moves.Body(ticksPerBlock(attribute), 0.6, size.height(), false, size.width(), run ? 1.1385 : 0.818).honestly();
        return run ? body.hopping() : body;
    }

    public Moves.Body body(boolean run) {
        return this.body(run ? 0.3606 : 0.3163, run);
    }

    private Moves.Body body(double attribute, boolean run) {
        Moves.Body body = new Moves.Body(
                ticksPerBlock(attribute),
                this.getAttributeValue(Attributes.STEP_HEIGHT),
                this.getBbHeight(),
                true,
                this.getBbWidth(),
                run ? 1.1385 : 0.818
            )
            .honestly()
            .digging(this.digs())
            .laying(this.bricks());
        return run ? body.hopping() : body;
    }

    private Moves.Laying bricks() {
        if (!this.spreadAtAll()) {
            return Moves.Laying.NO;
        }

        ItemStack found = this.brick();
        return found.isEmpty()
            ? Moves.Laying.NO
            : new Moves.Laying(true, found, ((BlockItem)found.getItem()).getBlock().defaultBlockState(), this.brick2(found));
    }

    protected boolean spreadAtAll() {
        return Settings.get().lay;
    }

    protected boolean brick(ItemStack stack) {
        return Moves.canLayWith(stack);
    }

    protected int brick2(ItemStack found) {
        return this.howMany(found.getItem());
    }

    protected void placed(BlockPos cell) {
    }

    public void toolFor(BlockState state) {
        this.takeBestFor(state);
    }

    public void underBack(BlockPos cell) {
        this.pickUp(cell);
    }

    private ItemStack brick() {
        if (this.brick(this.getMainHandItem())) {
            return this.getMainHandItem();
        }

        if (!(this.bag instanceof BoryaSack sack && (!(this instanceof BoryaEntity borya) || !borya.ordered()))) {
            for (int slot = 0; slot < this.bag.getContainerSize(); slot++) {
                ItemStack stack = this.bag.getItem(slot);
                if (this.brick(stack)) {
                    return stack;
                }
            }

            return ItemStack.EMPTY;
        } else {
            sack.completeBlock();

            for (int slot : BoryaSack.BLOCK) {
                if (this.brick(this.bag.getItem(slot))) {
                    return this.bag.getItem(slot);
                }
            }

            return ItemStack.EMPTY;
        }
    }

    private Moves.Digging digs() {
        double efficiency = Breaking.mining(this);
        ItemStack hand = this.getMainHandItem();
        return new Moves.Digging(true, hand, efficiency, Breaking.haste(this), Tools.of(hand, this.bag, efficiency, s -> !this.notAlongStrength(s)));
    }

    private boolean notAlongStrength(ItemStack s) {
        return !(this instanceof BoryaEntity borya)
            ? false
            : BoryaSack.shovelNotAlongStrength(s)
                || FormerOwnerPickaxe.hid(s)
                || s.is(ItemTags.PICKAXES) && (!BoryaSack.alongStrength(s) || !FormerOwnerPickaxe.she(s) && Pickaxe.masterNInDoes(borya));
    }

    private void takeBestFor(BlockState state) {
        double efficiency = Breaking.mining(this);
        ItemStack held = this.getMainHandItem();
        boolean heldBanned = this.notAlongStrength(held);
        double cheapest = Breaking.perHardness(state, heldBanned ? ItemStack.EMPTY : held, efficiency, 1.0, true);
        boolean mines2 = Breaking.withMines(state, heldBanned ? ItemStack.EMPTY : held);
        int take = -1;

        for (int slot = 0; slot < this.bag.getContainerSize(); slot++) {
            ItemStack stack = this.bag.getItem(slot);
            if (!stack.isEmpty() && !this.notAlongStrength(stack)) {
                double price = Breaking.perHardness(state, stack, efficiency, 1.0, true);
                boolean withMines = Breaking.withMines(state, stack);
                if (Breaking.bestForMines(withMines, price, mines2, cheapest)) {
                    cheapest = price;
                    take = slot;
                    mines2 = withMines;
                }
            }
        }

        if (take < 0) {
            if (heldBanned) {
                this.setItemInHand(InteractionHand.MAIN_HAND, this.bag.addItem(held));
            }
        } else {
            ItemStack tool = this.bag.getItem(take);
            this.bag.setItem(take, held);
            this.setItemInHand(InteractionHand.MAIN_HAND, tool);
            this.setDropChance(EquipmentSlot.MAINHAND, 2.0F);
            McFriend.LOGGER.info(this.label() + "Ходок: беру {} под {}", tool.getHoverName().getString(), state.getBlock().getName().getString());
        }
    }

    protected void dropCustomDeathLoot(ServerLevel world, DamageSource source, boolean causedByPlayer) {
        super.dropCustomDeathLoot(world, source, causedByPlayer);

        for (int slot = 0; slot < this.bag.getContainerSize(); slot++) {
            ItemStack stack = this.bag.getItem(slot);
            if (!stack.isEmpty()) {
                this.spawnAtLocation(stack);
            }
        }

        this.bag.clearContent();
    }

    private void pickUp(BlockPos cell) {
        if (this instanceof BoryaEntity borya && borya.hasBagOverflow()) return;
        Drops.gather(this, new AABB(cell).inflate(0.5), this::stow, lying -> !(lying.getOwner() instanceof Player));
    }

    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }

        if (player.isShiftKeyDown()) {
            this.openBag(player);
            return InteractionResult.SUCCESS;
        }

        ItemStack offered = player.getItemInHand(hand);
        ItemStack held = this.getMainHandItem();
        if (offered.isEmpty() && held.isEmpty()) {
            return InteractionResult.PASS;
        }

        this.setItemInHand(InteractionHand.MAIN_HAND, offered.isEmpty() ? ItemStack.EMPTY : offered.split(1));
        this.setDropChance(EquipmentSlot.MAINHAND, 2.0F);
        if (!held.isEmpty()) {
            player.getInventory().placeItemBackInInventory(held);
        }

        ItemStack now = this.getMainHandItem();
        String took = now.isEmpty() ? PlayerLanguage.tr(player, "ничего") : now.getHoverName().getString();
        player.displayClientMessage(Component.literal(String.format(Locale.ROOT, PlayerLanguage.tr(player, "[Ходок взял: %s]"), took)), true);
        if (!now.isEmpty()) {
            this.given(player, now);
        }

        if (this.goal != null) {
            this.replan();
        }

        return InteractionResult.SUCCESS;
    }

    protected void given(Player who, ItemStack what) {
    }

    public Moves.Body body() {
        return this.body(this.getAttributeValue(Attributes.MOVEMENT_SPEED), this.isSprinting());
    }

    public static boolean runsFrom(double straight) {
        return straight > 10.0;
    }

    protected boolean runsNow() {
        return runsFrom(this.away());
    }

    protected boolean tryHarder(String why) {
        return false;
    }

    protected boolean afterLast() {
        return false;
    }

    protected boolean longAgoNotNearest() {
        return this.level().getGameTime() - this.nearestTick > 3600L;
    }

    protected boolean usuallyEmpty() {
        return this.usuallyEmpty;
    }

    protected boolean usuallyExhausted() {
        return this.usuallyExhausted;
    }

    protected long nearestTick() {
        return this.nearestTick;
    }

    protected boolean mayRunInstead() {
        return true;
    }

    protected final void onPrepStep(String why) {
        if (this.running
            && this.goal != null
            && !this.fleeing
            && !this.leaping
            && !this.laying
            && this.breaking.isEmpty()
            && this.onGround()
            && this.rejoinAt < 0) {
            McFriend.LOGGER.info(this.label() + "Ходок: НА ШАГ — {}", why);
            this.begin(false, why, false);
        }
    }

    protected boolean mustReach() {
        return false;
    }

    public static boolean walkFits(Route route, double straight, Moves.Body walking) {
        return route != null && route.reached() && route.cost() <= straight * walking.walkCost() * 2.0;
    }

    private boolean replan() {
        if (this.goal == null) {
            return false;
        }

        if (this.runsNow()) {
            this.begin(true, "далеко", false);
        } else {
            this.begin(false, "близко", true);
        }

        return true;
    }

    private void begin(boolean run, String why, boolean trial) {
        this.begin(run, why, trial, false);
    }

    private void begin(boolean run, String why, boolean trial, boolean keep) {
        this.begin(run, why, trial, keep, keep ? this.route.target(this.route.size() - 1) : this.standingCell());
    }

    private BlockPos cellSupport() {
        AABB box = this.getBoundingBox();
        double growth = this.body().height();
        int y = Mth.floor(this.getY() + 0.01);
        BlockPos best = null;
        double nearest = Double.MAX_VALUE;

        for (int x = Mth.floor(box.minX + 0.001); x <= Mth.floor(box.maxX - 0.001); x++) {
            for (int z = Mth.floor(box.minZ + 0.001); z <= Mth.floor(box.maxZ - 0.001); z++) {
                for (int dy = 0; dy >= -1; dy--) {
                    BlockPos cell = new BlockPos(x, y + dy, z);
                    if (Terrain.standable(this.level(), cell, growth) && !(Math.abs(Terrain.footHeight(this.level(), cell) - this.getY()) > 0.05)) {
                        double dx = x + 0.5 - this.getX();
                        double dz = z + 0.5 - this.getZ();
                        if (dx * dx + dz * dz < nearest) {
                            nearest = dx * dx + dz * dz;
                            best = cell;
                        }
                    }
                }
            }
        }

        return best;
    }

    private BlockPos standingCell() {
        if (this.startNOffFromFeet) {
            this.startNOffFromFeet = false;
            return this.blockPosition();
        } else {
            return this.whereStands();
        }
    }

    public BlockPos whereStands() {
        BlockPos feet = this.blockPosition();
        double height = this.body().height();
        if (!Terrain.standable(this.level(), feet, height) && Terrain.standable(this.level(), feet.above(), height)) {
            return feet.above();
        }

        if (this.onGround() && !this.isInWater() && !Terrain.standable(this.level(), feet, height)) {
            BlockPos support = this.cellSupport();
            if (support != null) {
                return support;
            }
        }

        return feet;
    }

    private void begin(boolean run, String why, boolean trial, boolean keep, BlockPos from) {
        BlockPos target = this.standIn(this.goal);
        if (!keep && target != this.goal && from.equals(target)) {
            McFriend.LOGGER
                .info(this.label() + "Ходок: в клетке цели {} не встать, стою у края в {} — дошёл", this.goal.toShortString(), target.toShortString());
            this.stop();
        } else if (this.withBeganOutward(from)) {
            this.begin(run, why, trial, keep, from, this.exitUp != null ? this.exitUp : target);
        }
    }

    private boolean withBeganOutward(BlockPos from) {
        if (this.level() instanceof ServerLevel server && this.goal != null) {
            if (this.exitUp != null && !this.underGround(from)) {
                McFriend.LOGGER.info(this.label() + "Ходок: уже наверху ({}) — к цели {}", from.toShortString(), this.goal.toShortString());
                this.exitUp = null;
                this.closest = Double.MAX_VALUE;
                this.fruitless = 0;
            }

            if (this.exitUp != null || this.exitNo) {
                return true;
            }

            if (this.upTowardGoal) {
                return true;
            }

            long dx = from.getX() - this.goal.getX();
            long dz = from.getZ() - this.goal.getZ();
            if ((dx * dx + dz * dz > 40000L || this.upTrip) && this.underGround(from)) {
                BlockPos whereToWent = this.goal;
                if (this.upWithoutPickaxe(from)) {
                    if (AFTER_TRANSFER_GO && this.goal == null) {
                        this.goal = whereToWent;
                    }

                    this.upThen = true;
                    return false;
                } else if (this.exitSearch) {
                    return false;
                } else {
                    Surface.Exit close = Surface.near(server, from);
                    if (close != null) {
                        this.onPrepExit(close, from);
                        return true;
                    } else {
                        this.exitSearch = true;
                        BlockPos goals2 = this.goal;
                        McFriend.LOGGER.info(this.label() + "Ходок: под землёй, цель далеко — ищу выход наверх по карте мира");
                        Surface.farLater(server, from).thenAcceptAsync(far -> {
                            this.exitSearch = false;
                            if (this.goal != null && this.goal.equals(goals2)) {
                                if (far == null) {
                                    McFriend.LOGGER.info(this.label() + "Ходок: выхода наверх нет и по карте — иду к цели как есть");
                                    this.exitNo = true;
                                } else {
                                    this.onPrepExit(far, this.blockPosition());
                                }

                                this.replan();
                            }
                        }, server.getServer());
                        return false;
                    }
                }
            } else {
                return true;
            }
        } else {
            return true;
        }
    }

    protected boolean upWithoutPickaxe(BlockPos from) {
        return false;
    }

    protected boolean getsOutOutward() {
        return this.exitUp != null || this.upTrip;
    }

    private void onPrepExit(Surface.Exit exit, BlockPos from) {
        this.exitUp = exit.feet();
        this.closest = Double.MAX_VALUE;
        this.fruitless = 0;
        McFriend.LOGGER
            .info(
                this.label() + "Ходок: под землёй ({}), цель {} далеко — сперва наружу: {}, {}",
                new Object[]{from.toShortString(), this.goal.toShortString(), exit.how(), exit.feet().toShortString()}
            );
    }

    private boolean underGround(BlockPos feet) {
        return underGround(this.level(), feet);
    }

    public static boolean choice(Level level, BlockPos feet) {
        return !underGround(level, feet) && !inWell(level, feet);
    }

    static boolean inWell(Level level, BlockPos feet) {
        if (level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, feet.getX(), feet.getZ()) > feet.getY() + 2) {
            return false;
        }

        for (Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            BlockPos toward = feet.relative(d);
            boolean higher = empty(level, toward.above()) && empty(level, toward.above(2));
            if (empty(level, toward) && empty(level, toward.above()) && !underGround(level, toward) || higher && !underGround(level, toward.above())) {
                return false;
            }
        }

        return true;
    }

    private static boolean empty(Level level, BlockPos cell) {
        BlockState block = level.getBlockState(cell);
        return block.is(BlockTags.LEAVES) || !block.blocksMotion() && block.getFluidState().isEmpty();
    }

    public static boolean underGround(Level level, BlockPos feet) {
        int top = level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, feet.getX(), feet.getZ());

        for (int y = feet.getY() + 2; y < top; y++) {
            BlockState above = level.getBlockState(new BlockPos(feet.getX(), y, feet.getZ()));
            if (Terrain.natural(above) && !above.is(BlockTags.LEAVES)) {
                return !(level instanceof ServerLevel world3 && y >= Where.terrain(world3, feet.getX(), feet.getZ(), Types.OCEAN_FLOOR_WG));
            }
        }

        return false;
    }

    private BlockPos standIn(BlockPos goal) {
        if (goal != null && this.level().isLoaded(goal)) {
            Moves.Body body = this.body();
            if (Terrain.standable(this.level(), goal, body.height())) {
                return goal;
            }

            boolean flooded = !this.level().getFluidState(goal).isEmpty() || !this.level().getFluidState(goal.above()).isEmpty();
            if (!flooded && !this.walledOff(goal, body)) {
                return goal;
            }

            BlockPos best = null;
            double bestGap = Double.MAX_VALUE;
            boolean bestSafe = false;

            for (BlockPos cell : BlockPos.betweenClosed(goal.offset(-2, -3, -2), goal.offset(2, 2, 2))) {
                if (Terrain.standable(this.level(), cell, body.height()) && (!body.fearsWater() || !Terrain.wet(this.level(), cell))) {
                    boolean safe = !Terrain.byThorns(this.level(), cell);
                    double gap = cell.distSqr(goal);
                    if (best == null || safe && !bestSafe || safe == bestSafe && (gap < bestGap || gap == bestGap && cell.getY() < best.getY())) {
                        best = cell.immutable();
                        bestGap = gap;
                        bestSafe = safe;
                    }
                }
            }

            if (best == null) {
                return goal;
            }

            if (!best.equals(this.standInSaid)) {
                this.standInSaid = best;
                McFriend.LOGGER
                    .info(this.label() + "Ходок: в клетке цели {} не встать — иду к ближайшей рядом, {}", goal.toShortString(), best.toShortString());
            }

            return best;
        } else {
            return goal;
        }
    }

    private boolean walledOff(BlockPos goal, Moves.Body body) {
        Moves.Digging digs = body.digging();

        for (BlockPos cell : new BlockPos[]{goal, goal.above()}) {
            BlockState state = Terrain.state(this.level(), cell);
            if (Terrain.sable(this.level(), cell)
                || !Terrain.shape(this.level(), cell, state).isEmpty()
                    && (!digs.allowed() || !Breaking.breakable(this.level(), cell, state) || !digs.lets(cell, state))) {
                return true;
            }
        }

        return false;
    }

    private void begin(boolean run, String why, boolean trial, boolean keep, BlockPos from, BlockPos where) {
        if (this.running != run) {
            this.running = run;
            this.applyDefaultSpeed();
        }

        if (this.thinking != null) {
            this.thinking.drop();
        }

        boolean shortName = !trial && !keep && this.mode == WalkerEntity.Mode.FULL && where != null && this.shortFirst(from, where);
        boolean aiming = (this.mode == WalkerEntity.Mode.DIRECTION || shortName) && !trial;
        double cap = aiming ? (keep ? 2000.0 : 300.0) : 0.0;
        if (shortName) {
            McFriend.LOGGER
                .info(
                    this.label() + "Ходок: цель далеко ({} бл), не у дома — первый кусок коротко, остальное на бегу",
                    String.format("%.0f", Math.sqrt(from.distSqr(where)))
                );
        }

        long snapped = System.nanoTime();
        Set<BlockPos> gone = new HashSet<>();
        Set<BlockPos> put = new HashSet<>();
        Set<BlockPos> dry = new HashSet<>();
        if (keep) {
            this.unfinished(gone, put, dry);
        }

        this.thinking = Thinker.start(this.level(), from, where, this.body(), cap, aiming, this.stickyCells(), this.banned(), gone, put, dry);
        this.answerNotEarly = this.tickCount + this.delaySearching;
        TickMeter.searched((System.nanoTime() - snapped) / 1000000.0);
        this.thinkingRun = run;
        this.thinkingWhy = shortName ? why + ", первый кусок коротко" : why;
        this.thinkingTrial = trial;
        this.thinkingKeep = keep;
        this.thinkingFrom = from;
        this.thinkingGoal = this.goal;
        if (!keep) {
            this.route = Route.NONE;
            this.next = Route.NONE;
            this.waitStockWith = -1;
            this.step = 0;
            this.stuck = 0;
            this.sinceSearch = 0;
            this.shiftNRoadReset();
            this.traced = 0;
        }
    }

    private void ponder() {
        if (this.thinking != null && this.thinking.ready() && this.tickCount >= this.answerNotEarly) {
            this.take();
        }
    }

    public void delaySearching(int tick2) {
        this.delaySearching = Math.max(0, tick2);
    }

    private boolean rejoin() {
        if (this.thinking == null && !this.route.isEmpty()) {
            BlockPos here = this.blockPosition();
            int best = -1;
            double closest = Double.MAX_VALUE;

            for (int i = this.step; i < this.route.size(); i++) {
                double away = Math.sqrt(this.route.target(i).distSqr(here));
                if (away < closest) {
                    closest = away;
                    best = i;
                }
            }

            if (best >= 0 && !(closest > 8.0)) {
                Set<Router.Leap> ban = this.banned();
                if (!ban.isEmpty()) {
                    for (int i = best + 1; i < this.route.size(); i++) {
                        if (ban.contains(new Router.Leap(this.route.move(i).from(), this.route.move(i).to()))) {
                            return false;
                        }
                    }
                }

                if (closest < 0.5) {
                    int resume = best + 1;
                    if (resume < this.route.size()
                        && this.missed != null
                        && this.route.move(resume).from().equals(this.missed.from())
                        && this.route.move(resume).to().equals(this.missed.to())) {
                        McFriend.LOGGER.info(this.label() + "Ходок: этот ход уже не вышел — не повторяю, считаю заново");
                        return false;
                    }

                    this.step = resume;
                    this.stuck = 0;
                    McFriend.LOGGER.info(this.label() + "Ходок: сорвался, но стою на своём маршруте — иду с хода {}", this.step);
                    if (this.step >= this.route.size()) {
                        this.arrived();
                    }

                    return true;
                } else {
                    McFriend.LOGGER
                        .info(
                            this.label() + "Ходок: сорвался — возвращаюсь на маршрут, до хода {} из {} ({} бл)",
                            new Object[]{best, this.route.size(), String.format("%.1f", closest)}
                        );
                    this.rejoinAt = best;
                    this.begin(this.running, "возврат на маршрут", false, true, here, this.route.target(best));
                    return true;
                }
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private void blame(Move move, String why) {
        if (move != null) {
            Router.Leap leap = new Router.Leap(move.from(), move.to());
            long now = this.level().getGameTime();
            WalkerEntity.LeapFailure was = this.failures.get(leap);
            int times = was == null ? 1 : was.times() + 1;
            if (times < 3) {
                this.failures.put(leap, new WalkerEntity.LeapFailure(times, 0L));
            } else {
                this.failures.put(leap, new WalkerEntity.LeapFailure(times, now + 1200L));
                McFriend.LOGGER
                    .info(
                        this.label() + "Ходок: ХОД ЗАПРЕЩЁН на минуту — {} {} -> {} ({}, попыток {})",
                        new Object[]{move.kind(), move.from().toShortString(), move.to().toShortString(), why, times}
                    );
            }
        }
    }

    private Set<Router.Leap> banned() {
        if (this.failures.isEmpty()) {
            return Set.of();
        }

        long now = this.level().getGameTime();
        Set<Router.Leap> live = new HashSet<>();
        this.failures.entrySet().removeIf(seen -> {
            WalkerEntity.LeapFailure tally = seen.getValue();
            if (tally.until() > 0L && tally.until() <= now) {
                return true;
            }

            if (tally.until() > now) {
                live.add(seen.getKey());
            }

            return false;
        });
        return live;
    }

    private Set<BlockPos> stickyCells() {
        if (!this.route.isEmpty() && this.step < this.route.size()) {
            Set<BlockPos> cells = new HashSet<>();

            for (int i = this.step; i < this.route.size(); i++) {
                cells.add(this.route.target(i));
            }

            return cells;
        } else {
            return Set.of();
        }
    }

    private int withCellUnderFeet(Route road) {
        BlockPos feet = this.blockPosition();
        if (feet.equals(this.thinkingFrom)) {
            return 0;
        }

        int fromHere = 0;

        for (int i = 0; i < Math.min(road.size(), 8); i++) {
            Move move2 = road.move(i);
            if (move2.kind() != Move.Kind.WALK && move2.kind() != Move.Kind.DIAGONAL || !move2.breaks().isEmpty()) {
                break;
            }

            BlockPos cell = road.target(i);
            if (cell.getY() == feet.getY() && Math.abs(cell.getX() - feet.getX()) + Math.abs(cell.getZ() - feet.getZ()) <= 1) {
                fromHere = i;
            }
        }

        if (fromHere > 0) {
            McFriend.LOGGER.info(this.label() + "Ходок: сдвинуло, пока думал — иду с хода {} из {}, а не с начала", fromHere, road.size());
        }

        return fromHere;
    }

    private static Route withoutUnderOneself(Route found) {
        for (int i = 0; i < found.size(); i++) {
            Move move2 = found.move(i);
            if (move2.kind() == Move.Kind.DIG && move2.to().equals(move2.from().below())) {
                return new Route(List.copyOf(found.moves().subList(0, i)), false, found.visited(), true, found.clipped());
            }
        }

        return found;
    }

    private static Route withoutBuilding(Route found) {
        for (int i = 0; i < found.size(); i++) {
            if (Moves.placed(found.move(i)) != null) {
                return new Route(List.copyOf(found.moves().subList(0, i)), false, found.visited(), true, found.clipped());
            }
        }

        return found;
    }

    private void take() {
        Route found = this.thinking.answer();
        double spent = this.thinking.spent();
        int chunks = this.thinking.chunks();
        boolean edged = this.thinking.edged();
        boolean trial = this.thinkingTrial;
        boolean keep = this.thinkingKeep;
        this.thinking = null;
        this.searchMillis = (float)spent;
        this.searchCells = found.visited();
        this.searchesTotal++;
        this.searchMillisTotal += spent;
        McFriend.LOGGER
            .info(
                this.label() + "Ходок: {} {} ({}) — кусок {}, {} ходов, до цели {} бл, {} | клеток {}, {} мс В СТОРОНЕ, кусков мира {}{}",
                new Object[]{
                    this.mode == WalkerEntity.Mode.DIRECTION ? "[направление]" : "[полный]",
                    this.thinkingRun ? "БЕГОМ" : "ШАГОМ",
                    this.thinkingWhy,
                    found.isEmpty() ? "нет" : "до " + found.target(found.size() - 1).toShortString(),
                    found.size(),
                    String.format("%.0f", this.away()),
                    found.why(),
                    found.visited(),
                    String.format("%.0f", spent),
                    chunks,
                    (keep ? " (в запас)" : "") + (edged ? " · упёрся в край мира" : "")
                }
            );
        if (this.rejoinAt >= 0) {
            int back = this.rejoinAt;
            this.rejoinAt = -1;
            if (found.isEmpty()) {
                McFriend.LOGGER.info(this.label() + "Ходок: вернуться на маршрут не вышло — считаю заново");
                this.carryOn("возврат на маршрут не нашёлся");
            } else {
                this.route = found.splice(this.route, back + 1);
                this.step = 0;
                this.stuck = 0;
                this.traced = 0;
                McFriend.LOGGER.info(this.label() + "Ходок: вернулся на маршрут — {} ходов дорожки, всего {}", found.size(), this.route.size());
            }
        } else {
            if (!keep && !this.mustReach()) {
                this.usuallyEmpty = found.isEmpty();
                this.usuallyExhausted = !found.reached() && found.exhausted();
            }

            if (!found.isEmpty() && !found.reached() && this.mustReach()) {
                McFriend.LOGGER.info(this.label() + "Ходок: кусок в {} ходов до цели не доводит — в последней попытке такой не беру", found.size());
                found = Route.NONE;
            }

            if (!found.reached() && found.exhausted() && this.body().laying().careful()) {
                found = withoutBuilding(found);
            }

            if (!found.reached() && found.exhausted()) {
                found = withoutUnderOneself(found);
            }

            if (found.reached() && this.goal != null && this.thinkingGoal != null && !this.thinkingGoal.equals(this.goal) && this.exitUp == null) {
                McFriend.LOGGER
                    .info(
                        this.label() + "Ходок: досчитал к прежней цели {}, а цель уже {} — дойду и пойду дальше",
                        this.thinkingGoal.toShortString(),
                        this.goal.toShortString()
                    );
                found = new Route(found.moves(), false, found.visited(), found.exhausted(), found.clipped());
            }

            if (this.waitOwn) {
                this.waitOwn = false;
                if (!found.isEmpty() && this.goal != null) {
                    this.own2 = found.moves();
                    this.ownSteppedTo = found.reached();
                    McFriend.LOGGER.info(this.label() + "Ходок: дорога к цели досчитана, пока отбегал ({} ходов), — возвращаюсь на неё", found.size());
                    if (this.returnName()) {
                        return;
                    }

                    this.begin(true, "от злого", false, true);
                    return;
                }
            }

            if (!keep) {
                this.route = found;
                this.step = this.withCellUnderFeet(found);
                this.stuck = 0;
                this.traced = 0;
                if (trial && this.mayRunInstead() && !walkFits(this.route, this.away(), this.body())) {
                    this.begin(true, "пешком не годится", false);
                } else if (this.route.isEmpty()) {
                    if (this.tryHarder("дороги нет")) {
                        this.begin(this.thinkingRun, "вторая попытка", false);
                    } else if (this.afterLast()) {
                        this.replan();
                    } else {
                        McFriend.LOGGER.info(this.label() + "Ходок: продолжения нет, стою");
                        this.tell("Отсюда туда дороги нет");
                        this.roadNo(this.goal);
                        this.stop();
                    }
                } else {
                    this.tell(this.mode == WalkerEntity.Mode.DIRECTION ? "Иду в сторону %s" : "Иду в %s", this.goal.toShortString());
                }
            } else {
                if (this.detourGo) {
                    this.detourGo = false;
                    if (this.detourToOwn && found.reached() && !found.isEmpty()) {
                        List<Move> inPlace = new ArrayList<>(found.moves());
                        inPlace.addAll(this.detourTail);
                        found = new Route(List.copyOf(inPlace), this.detourSteppedToWould, found.visited(), false, found.clipped());
                    } else if (this.detourToOwn && found.reached()) {
                        found = new Route(this.detourTail, this.detourSteppedToWould, found.visited(), false, found.clipped());
                    } else if (this.detourToOwn) {
                        found = new Route(found.moves(), false, found.visited(), found.exhausted(), found.clipped());
                    }

                    this.detourTail = List.of();
                }

                this.next = found;
            }
        }
    }

    private void tell(String text, Object... args) {
        if (this.orderedBy != null && this.level() instanceof ServerLevel server) {
            Player player = server.getPlayerByUUID(this.orderedBy);
            if (player != null) {
                player.displayClientMessage(Component.literal(PlayerLanguage.tr(player, "[ходок] ") + String.format(Locale.ROOT, PlayerLanguage.tr(player, text), args)), true);
            }
        }
    }

    protected boolean shortFirst(BlockPos from, BlockPos where) {
        return false;
    }

    public int searchesTotal() {
        return this.searchesTotal;
    }

    public double searchMillisTotal() {
        return this.searchMillisTotal;
    }

    public Route plan() {
        return this.route;
    }

    public int planStep() {
        return this.step;
    }

    public boolean pondering() {
        return this.thinking != null;
    }

    private double away() {
        BlockPos whereTo = this.exitUp != null ? this.exitUp : this.goal;
        return whereTo == null ? 0.0 : Math.sqrt(this.blockPosition().distSqr(whereTo));
    }

    private String whoNearby() {
        List<Mob> mobs = this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(3.0), mX -> mX != this && mX.isAlive());
        if (mobs.isEmpty()) {
            return "никого";
        }

        StringBuilder with = new StringBuilder();

        for (Mob m : mobs) {
            LivingEntity onPrep = m.getTarget();
            with.append(with.length() == 0 ? "" : "; ")
                .append(m.getType().getDescription().getString())
                .append(String.format(Locale.ROOT, " %.1f %.1f %.1f (%.1f бл)", m.getX(), m.getY(), m.getZ(), m.distanceTo(this)))
                .append(onPrep == null ? ", ни на кого" : ", идёт на " + onPrep.getName().getString());
        }

        return with.toString();
    }

    private void carryOn(String why) {
        this.tally.recount.merge(why, 1, Integer::sum);
        McFriend.LOGGER
            .info(
                this.label() + "Ходок: БРОСАЮ МАРШРУТ — {} | пройдено {} из {}, до цели {} бл",
                new Object[]{why, this.step, this.route.size(), String.format("%.0f", this.away())}
            );
        McFriend.LOGGER.info(this.label() + "Ходок: рядом — {}", this.whoNearby());
        double now = this.away();
        if (this.next.isEmpty() && this.thinking != null) {
            McFriend.LOGGER.info(this.label() + "Ходок: кусок кончился, продолжение ЕЩЁ СЧИТАЕТСЯ — стою");
        }

        int patience = this.mode == WalkerEntity.Mode.DIRECTION ? 12 : 3;
        if (now < this.closest - 0.5) {
            this.closest = now;
            this.fruitless = 0;
            this.nearestTick = this.level().getGameTime();
        } else if (++this.fruitless > patience) {
            if (this.tryHarder("ближе не подобраться")) {
                this.fruitless = 0;
                this.begin(false, "вторая попытка", false);
                return;
            }

            if (this.afterLast()) {
                this.fruitless = 0;
                this.replan();
                return;
            }

            McFriend.LOGGER.info(this.label() + "Ходок: ближе {} блоков не подобраться, стою", String.format("%.0f", now));
            this.stop();
            return;
        }

        this.stockOrSearching(true);
    }

    private boolean stillSlides() {
        return !this.onGround() || this.getDeltaMovement().horizontalDistance() > 0.05;
    }

    private void stockOrSearching(boolean mayWait2) {
        if (this.next.isEmpty() && this.thinking != null && (this.thinkingKeep || this.waitOwn) && WAY_ANGRY >= 3 && this.shiftNOnPrepMove) {
            this.waitStockWith = this.tickCount;
        } else {
            if (!this.next.isEmpty()) {
                Route ready = this.next;
                boolean fits = ready.moves().get(0).from().equals(this.blockPosition());
                if (!fits && mayWait2 && this.stillSlides()) {
                    this.waitStockWith = this.tickCount;
                    McFriend.LOGGER
                        .info(
                            this.label() + "Ходок: кусок кончился, запас от {}, стою в {} — ещё скольжу, жду, пока встану",
                            ready.moves().get(0).from().toShortString(),
                            this.blockPosition().toShortString()
                        );
                    return;
                }

                this.next = Route.NONE;
                McFriend.LOGGER
                    .info(
                        this.label() + "Ходок: кусок кончился, запас {} (запас от {}, стою в {})",
                        new Object[]{
                            fits ? "ГОДЕН — иду дальше" : "не годится, считаю заново",
                            ready.moves().get(0).from().toShortString(),
                            this.blockPosition().toShortString()
                        }
                    );
                if (fits) {
                    this.route = ready;
                    this.step = 0;
                    this.stuck = 0;
                    this.traced = 0;
                    return;
                }

                if (WAY_ANGRY >= 5 && this.shiftNOnPrepMove) {
                    this.own2 = ready.moves();
                    this.ownSteppedTo = ready.reached();
                    if (this.returnName()) {
                        return;
                    }
                }
            }

            if (!this.replan()) {
                McFriend.LOGGER.info(this.label() + "Ходок: продолжения нет, стою");
                this.stop();
            }
        }
    }

    public void tick() {
        if (this.upThen && !this.level().isClientSide()) {
            this.upThen = false;
            this.replan();
        }

        super.tick();
        this.swimLook();
        if (this.swinging) {
            this.swingTime++;
            if (this.swingTime >= 6) {
                this.swingTime = 0;
                this.swinging = false;
            }
        } else {
            this.swingTime = 0;
        }

        this.attackAnim = this.swingTime / 6.0F;
        this.tickTail();
    }

    /** Сон и плавание прижимают хвост примерно за 0.25 с, обратно так же. Считается и на клиенте, и на сервере. */
    public float tailTuckAmount(float partialTick) {
        return Mth.lerp(partialTick, this.tailTuckO, this.tailTuck);
    }

    private void tickTail() {
        this.tailTuckO = this.tailTuck;
        float target = this.getPose() == Pose.SLEEPING || this.getPose() == Pose.SWIMMING ? 1.0F : 0.0F;
        this.tailTuck = Mth.approach(this.tailTuck, target, TAIL_TUCK_STEP);
    }

    protected boolean crouch() {
        return false;
    }

    private void swimLook() {
        if (!this.level().isClientSide && net.donila.friend.module.AeronauticsModule.riding(this)) {
            if (this.getPose() != Pose.SITTING) {
                this.setPose(Pose.SITTING);
            }
            return;
        }
        if (!this.level().isClientSide && !this.isSleeping() && !this.withoutConsciousness()) {
            boolean afloat = !this.isPassenger() && this.deepWater() && this.rows();
            if (afloat != this.isSwimming()) {
                this.setSwimming(afloat);
            }

            Pose want = afloat ? Pose.SWIMMING : (this.crouch() ? Pose.CROUCHING : Pose.STANDING);
            if (this.getPose() != want) {
                this.setPose(want);
            }

            this.swimTilt(afloat);
        }
    }

    private boolean rows() {
        if (!this.route.isEmpty() && this.step < this.route.size() || this.thinking != null || this.getDeltaMovement().horizontalDistanceSqr() > 9.0E-4) {
            this.rowsTick = this.tickCount;
        }

        return this.tickCount - this.rowsTick <= 20;
    }

    private boolean deepWater() {
        if (!this.isInWater()) {
            return false;
        }

        BlockPos at = this.blockPosition();
        if (!Terrain.wet(this.level(), at)) {
            at = at.below();
        }

        int deep = 0;

        while (deep < 2 && Terrain.wet(this.level(), at.below(deep))) {
            deep++;
        }

        return deep >= 2;
    }

    private void swimTilt(boolean afloat) {
        if (!afloat) {
            if (this.wasAfloat) {
                this.setXRot(0.0F);
                this.wasAfloat = false;
            }
        } else {
            if (!this.wasAfloat) {
                this.swimPitch = 0.0F;
            }

            this.wasAfloat = true;
            float want = 0.0F;
            if (!this.route.isEmpty() && this.step < this.route.size()) {
                want = this.swimWant(this.route.moves().get(this.step));
            }

            this.swimPitch = this.swimPitch + (want - this.swimPitch) * 0.25F;
            this.setXRot(this.swimPitch);
        }
    }

    private float swimWant(Move move) {
        double dx = move.to().getX() - move.from().getX();
        double dy = move.to().getY() - move.from().getY();
        double dz = move.to().getZ() - move.from().getZ();
        double flat = Math.sqrt(dx * dx + dz * dz);
        return flat < 0.01 && Math.abs(dy) < 0.01 ? this.swimPitch : (float)(-Math.toDegrees(Math.atan2(dy, flat)));
    }

    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.withoutConsciousness() || net.donila.friend.module.AeronauticsModule.riding(this)) {
            this.getNavigation().stop();
            Vec3 v = this.getDeltaMovement();
            this.setDeltaMovement(0.0, v.y, 0.0);
        } else {
            this.sinceSearch++;
            if (this.choice2()) {
                this.report();
            } else if (this.rested()) {
                this.report();
            } else {
                this.instinct();
                this.threat();
                this.ponder();
                this.walk();
                this.report();
            }
        }
    }

    private void walk() {
        this.standsNow = false;
        this.forgetsFarDoor();
        if (this.rejoinAt >= 0) {
            this.onPrepSmelter();
        } else if (!this.pressUp() && !this.leaving() && !this.closeUp() && !this.thresholdCloses()) {
            if (!this.route.isEmpty() && this.step < this.route.size()) {
                Move move = this.route.move(this.step);
                if (!this.routeAllows(move)) return;
                if (!this.leaping
                    && this.onGround()
                    && !this.isInWater()
                    && this.getY() < move.from().getY() - 0.05
                    && this.getY() < move.to().getY() - 0.05) {
                    McFriend.LOGGER
                        .info(
                            this.label() + "Ходок: ход {} начинается в {}, а я стою ниже ({}) — пересчитываю от себя",
                            new Object[]{move.kind(), move.from().toShortString(), String.format(Locale.ROOT, "%.2f", this.getY())}
                        );
                    this.startNOffFromFeet = true;
                    this.carryOn("план не там, где тело");
                } else if (Moves.WATER_REPAIRS
                    && !this.leaping
                    && this.isInWater()
                    && (
                        move.kind() == Move.Kind.WALK
                            || move.kind() == Move.Kind.DIAGONAL
                            || move.kind() == Move.Kind.ASCEND
                            || move.kind() == Move.Kind.DESCEND
                    )
                    && this.pastMove(move) > 1.3) {
                    McFriend.LOGGER
                        .info(
                            this.label() + "Ходок: в воде снесло с хода {} {} -> {} на {} бл — пересчитываю от себя",
                            new Object[]{
                                move.kind(), move.from().toShortString(), move.to().toShortString(), String.format(Locale.ROOT, "%.1f", this.pastMove(move))
                            }
                        );
                    this.carryOn("снесло с хода в воде");
                } else {
                    this.hold(move);
                    this.shutterWithRoad(move);
                    if (!this.leaping && !this.fleeing && !this.angryNearest() && this.standAWhile(move)) {
                        if (this.standsTick++ == 0) {
                            McFriend.LOGGER
                                .info(
                                    this.label() + "Ходок: СТОЮ перед ходом {} {} -> {}",
                                    new Object[]{move.kind(), move.from().toShortString(), move.to().toShortString()}
                                );
                        }

                        this.stands2(move);
                    } else {
                        if (this.standsTick > 0) {
                            McFriend.LOGGER.info(this.label() + "Ходок: постоял {} тиков, иду дальше", this.standsTick);
                            this.standsTick = 0;
                        }

                        if (move.kind() != Move.Kind.DRY_SHAFT || !this.dryShaft(move)) {
                            if (this.leaping || !this.lay(move)) {
                                if (this.leaping || !this.mine(move)) {
                                    if (!this.leaping && move.kind() != Move.Kind.JUMP && move.kind() != Move.Kind.DROP) {
                                        if (this.reached(this.route.target(this.step))
                                            && this.rungDone(move)
                                            && (!descentOnFoot(move) || this.onGround() || this.isInWater() || this.onClimbable() || !this.descentBraking())
                                            )
                                         {
                                            this.step++;
                                            this.stuck = 0;
                                            if (this.opened != null && this.route.move(this.step - 1).from().equals(this.opened)) {
                                                this.closesFrom = this.route.move(this.step - 1).to().immutable();
                                            }

                                            if (this.thresholdCloses()) {
                                                return;
                                            }

                                            if (this.step >= this.route.size()) {
                                                if (this.opened != null && this.closesFrom != null) {
                                                    this.stepAwayOffFromDoor();
                                                    return;
                                                }

                                                this.arrived();
                                                return;
                                            }

                                            this.lookAhead();
                                            if (this.route.isEmpty() || this.step >= this.route.size()) {
                                                return;
                                            }

                                            move = this.route.move(this.step);
                                            if (!this.routeAllows(move)) return;
                                            this.hold(move);
                                            if (this.lay(move)) {
                                                return;
                                            }

                                            if (this.mine(move)) {
                                                return;
                                            }

                                            if (move.kind() == Move.Kind.JUMP) {
                                                this.leap(move);
                                                return;
                                            }
                                        }

                                        this.open(move);
                                        this.drive(move);
                                    } else {
                                        this.leap(move);
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                this.hold(false);
                this.onPrepSmelter();
                if (this.waitStockWith >= 0 && (!this.stillSlides() || this.tickCount - this.waitStockWith >= 10)) {
                    this.waitStockWith = -1;
                    this.stockOrSearching(false);
                }
            }
        }
    }

    private boolean routeAllows(Move move) {
        if (this instanceof BoryaEntity borya && !this.isPassenger() && CreateTerrain.blockedNow(borya, move.to())) {
            this.stop();
            CreateTerrain.warn(borya);
            return false;
        }
        if (!(this instanceof BoryaEntity borya)
                || AdAstraConditions.breathableStep(this.level(), this.position(), move.to(), this.getEyeHeight())) {
            return true;
        }
        this.stop();
        AdAstraConditions.warnAboutOxygen(borya);
        return false;
    }

    private void open(Move move) {
        int dx = move.to().getX() - move.from().getX();
        int dz = move.to().getZ() - move.from().getZ();
        if (dx == 0 != (dz == 0)) {
            Direction side = dx != 0 ? (dx > 0 ? Direction.EAST : Direction.WEST) : (dz > 0 ? Direction.SOUTH : Direction.NORTH);
            this.open(move.from(), side);
            this.open(move.to(), side);
        }
    }

    private void open(BlockPos at, Direction side) {
        if (!(this.distanceToSqr(Vec3.atCenterOf(at)) > 9.0)) {
            BlockState state = this.level().getBlockState(at);
            if (Terrain.shut(state) || Terrain.shutGate(this.level(), at)) {
                BlockPos mech = Terrain.mechPos(this.level(), at, this.blockPosition());
                if (mech != null && !Terrain.plate(this.level().getBlockState(mech))) {
                    this.toPress = mech;
                    this.turning = 6;
                    return;
                }
            }

            if (Terrain.shutGate(this.level(), at)) {
                this.swing(InteractionHand.MAIN_HAND);
                this.level().setBlock(at, (BlockState)state.setValue(FenceGateBlock.OPEN, true), 10);
                this.level().playSound(null, at, SoundEvents.FENCE_GATE_OPEN, SoundSource.BLOCKS, 1.0F, 1.0F);
                this.opened = at.immutable();
            } else if (this.closesBehindSelf && this.opened == null && Terrain.openableDoor(state) && !Terrain.shut(state)) {
                this.opened = at.immutable();
            } else if (Terrain.openableDoor(state) && Terrain.shut(state)) {
                if (Terrain.doorBars(this.level(), at, side, true, this.getBbWidth()) || Terrain.doorBars(this.level(), at, side, false, this.getBbWidth())) {
                    this.swing(InteractionHand.MAIN_HAND);
                    ((DoorBlock)state.getBlock()).setOpen(this, this.level(), state, at, true);
                    this.opened = at.immutable();
                }
            }
        }
    }

    private boolean pressUp() {
        if (this.toPress == null || this.turning <= 0) {
            return false;
        }

        if (this.turnTo(this.toPress)) {
            return true;
        }

        BlockState state = this.level().getBlockState(this.toPress);
        this.swing(InteractionHand.MAIN_HAND);
        if (state.getBlock() instanceof ButtonBlock button) {
            button.press(state, this.level(), this.toPress, null);
            McFriend.LOGGER.info(this.label() + "Ходок: нажал кнопку {}", this.toPress.toShortString());
        } else if (state.getBlock() instanceof LeverBlock lever) {
            lever.pull(state, this.level(), this.toPress, null);
            McFriend.LOGGER.info(this.label() + "Ходок: дёрнул рычаг {}", this.toPress.toShortString());
        }

        this.toPress = null;
        return true;
    }

    private boolean turnTo(BlockPos cell) {
        this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
        this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 1.0);
        this.stuck = 0;
        Vec3 point = Vec3.atCenterOf(cell);
        double dx = point.x - this.getX();
        double dz = point.z - this.getZ();
        double flat = Math.sqrt(dx * dx + dz * dz);
        float target = (float)(Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
        float yaw = this.getYRot() + Mth.wrapDegrees(target - this.getYRot()) / this.turning;
        this.setYRot(yaw);
        this.setYBodyRot(yaw);
        if (!this.lookEye(point, true)) {
            this.yHeadRot = yaw;
        }

        double lift = point.y + 0.5 - this.getEyeY();
        this.setXRot((float)(-(Mth.atan2(lift, flat) * (180.0 / Math.PI))));
        this.turning--;
        return this.turning > 0;
    }

    private boolean thresholdCloses() {
        if (this.opened == null
            || this.closesFrom == null
            || this.leaping
            || this.step <= 0
            || this.step > this.route.size()
            || !this.route.move(this.step - 1).from().equals(this.closesFrom)) {
            return false;
        } else if (this.blockPosition().equals(this.opened)) {
            this.closesFrom = null;
            return false;
        } else {
            this.closesFrom = null;
            this.turning = 6;
            return true;
        }
    }

    private void forgetsFarDoor() {
        if (this.opened != null && this.position().distanceToSqr(Vec3.atCenterOf(this.opened)) > 64.0) {
            this.notCloses(this.opened);
        }
    }

    private void stepAwayOffFromDoor() {
        Vec3 door = Vec3.atBottomCenterOf(this.opened);
        Vec3 nearby = Vec3.atBottomCenterOf(this.closesFrom);
        this.leavingWhereTo = nearby.add(nearby.subtract(door));
        this.leavingTick = 20;
        this.closesFrom = null;
    }

    public void closesDoor2(BlockPos door, BlockPos nearby) {
        this.opened = door.immutable();
        this.closesFrom = nearby.immutable();
        this.doorDoes = true;
        this.stepAwayOffFromDoor();
    }

    public boolean willCloseBehindSelf() {
        return this.opened != null;
    }

    public boolean closesDoor() {
        return this.opened != null && (this.leavingTick > 0 || this.turning > 0 && this.toPress == null);
    }

    public void notCloses(BlockPos door) {
        if (door != null && door.equals(this.opened)) {
            this.opened = null;
            this.closesFrom = null;
            this.leavingTick = 0;
            this.leavingWhereTo = null;
            this.doorDoes = false;
            if (this.toPress == null) {
                this.turning = 0;
            }
        }
    }

    private boolean leaving() {
        if (this.leavingTick <= 0) {
            return false;
        }

        boolean stepAway = this.opened == null || this.position().subtract(Vec3.atBottomCenterOf(this.opened)).horizontalDistance() >= 1.3;
        if (!stepAway && --this.leavingTick > 0) {
            this.getMoveControl().setWantedPosition(this.leavingWhereTo.x, this.leavingWhereTo.y, this.leavingWhereTo.z, 1.0);
            return true;
        }

        this.leavingTick = 0;
        this.leavingWhereTo = null;
        if (this.opened != null) {
            this.turning = 6;
        } else if (!this.route.isEmpty() && this.step >= this.route.size()) {
            this.arrived();
            return true;
        }

        return false;
    }

    private boolean closeUp() {
        if (this.opened == null || this.turning <= 0) {
            return false;
        }

        if (this.turnTo(this.opened)) {
            return true;
        }

        BlockState state = this.level().getBlockState(this.opened);
        if (Terrain.openableDoor(state) && !Terrain.shut(state)) {
            this.swing(InteractionHand.MAIN_HAND);
            ((DoorBlock)state.getBlock()).setOpen(this, this.level(), state, this.opened, false);
            McFriend.LOGGER.info(this.label() + "Ходок: закрыл за собой дверь {}", this.opened.toShortString());
            BlockPos second = !this.closesBehindSelf && !this.doorDoes ? null : second(this.level(), this.opened, state);
            if (second != null) {
                McFriend.LOGGER.info(this.label() + "Ходок: двойная — закрываю и вторую створку {}", second.toShortString());
                this.opened = second;
                this.turning = 6;
                return true;
            }
        } else if (Terrain.openableGate(state) && !Terrain.shutGate(this.level(), this.opened)) {
            this.swing(InteractionHand.MAIN_HAND);
            this.level().setBlock(this.opened, (BlockState)state.setValue(FenceGateBlock.OPEN, false), 10);
            this.level().playSound(null, this.opened, SoundEvents.FENCE_GATE_CLOSE, SoundSource.BLOCKS, 1.0F, 1.0F);
            McFriend.LOGGER.info(this.label() + "Ходок: закрыл за собой калитку {}", this.opened.toShortString());
        }

        this.opened = null;
        this.doorDoes = false;
        if (!this.route.isEmpty() && this.step >= this.route.size()) {
            this.arrived();
        }

        return true;
    }

    private static BlockPos second(Level world3, BlockPos door, BlockState thisName) {
        if (!(thisName.getBlock() instanceof DoorBlock)) {
            return null;
        }

        Direction faceSkin = (Direction)thisName.getValue(DoorBlock.FACING);
        BlockPos lower = thisName.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER ? door.below() : door;

        for (Direction aside : new Direction[]{faceSkin.getClockWise(), faceSkin.getCounterClockWise()}) {
            BlockPos there2 = lower.relative(aside);
            BlockState that = world3.getBlockState(there2);
            if (Terrain.openableDoor(that) && !Terrain.shut(that) && that.getValue(DoorBlock.FACING) == faceSkin && that.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER) {
                AABB OPENING = new AABB(there2).expandTowards(0.0, 1.0, 0.0);
                if (world3.getEntitiesOfClass(Mob.class, OPENING, m -> m.isAlive() && m instanceof Enemy).isEmpty()) {
                    return there2.immutable();
                }
            }
        }

        return null;
    }

    private boolean rungDone(Move move) {
        if (move.kind() != Move.Kind.LADDER && move.kind() != Move.Kind.SWIM) {
            return true;
        } else {
            int dy = move.to().getY() - move.from().getY();
            if (dy > 0) {
                return this.getY() >= move.to().getY() - 0.05;
            } else {
                return dy < 0 ? this.getY() <= Moves.rungFloor(this.level(), move.to()) + 0.05 : true;
            }
        }
    }

    private void rungDrive(Move move) {
        int dy = move.to().getY() - move.from().getY();
        BlockPos column = dy > 0 ? move.from() : move.to();
        Vec3 axis = Vec3.atBottomCenterOf(column);
        double sideX = move.to().getX() - column.getX();
        double sideZ = move.to().getZ() - column.getZ();
        double aside = Math.sqrt(sideX * sideX + sideZ * sideZ);
        if (aside > 1.0E-4) {
            axis = axis.add(sideX / aside * 0.45, 0.0, sideZ / aside * 0.45);
        }

        if (dy > 0) {
            this.getJumpControl().jump();
        }

        this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 1.0);
        if (!this.lookEye(new Vec3(axis.x, this.getY() + this.getEyeHeight(), axis.z), true)) {
            this.getLookControl().setLookAt(axis.x, this.getY() + this.getEyeHeight(), axis.z);
        }

        Vec3 speed = this.getDeltaMovement();
        this.setDeltaMovement(Mth.clamp(axis.x - this.getX(), -0.1, 0.1), speed.y, Mth.clamp(axis.z - this.getZ(), -0.1, 0.1));
        if (++this.stuck > 120) {
            this.jammed(move);
            this.blame(move, "застрял на ходу");
            this.carryOn("застрял на ходу");
        }
    }

    private boolean reached(BlockPos cell) {
        Vec3 centre = Vec3.atBottomCenterOf(cell);
        double dx = this.getX() - centre.x;
        double dz = this.getZ() - centre.z;
        return dx * dx + dz * dz < 0.2025 && Math.abs(this.getY() - centre.y) < 1.0;
    }

    public void label(String which2) {
        this.label = which2 != null && !which2.isEmpty() ? "[" + which2 + "] " : "";
    }

    private String label() {
        return this.label;
    }

    private boolean choice2() {
        List<BlockPos> hinder = this.inBlock();
        boolean sticks = this.stuckSpeedMultiplier.lengthSqr() > 1.0E-7;
        BlockPos onPrepCannot = hinder.isEmpty() && !sticks ? this.standsOnPrepCannot() : null;
        if (hinder.isEmpty() && !sticks && onPrepCannot == null) {
            if (this.getsOut2 > 0) {
                McFriend.LOGGER.info(this.label() + "Ходок: выбрался за {} тиков, стою в {}", this.getsOut2, this.blockPosition().toShortString());
                this.getsOut2 = 0;
                this.gently = 0;
                this.exit = null;
                this.stopDigging();
                this.waitsOut = this.goal != null && !this.fleeing ? 0 : -1;
            }

            if (this.waitsOut >= 0) {
                if (this.goal == null || this.fleeing || !this.route.isEmpty() || this.thinking != null) {
                    this.waitsOut = -1;
                } else if (this.waitsOut < 40 && this.notSettled()) {
                    this.waitsOut++;
                } else {
                    McFriend.LOGGER.info(this.label() + "Ходок: вокруг улеглось за {} тиков — считаю путь", this.waitsOut);
                    this.waitsOut = -1;
                    this.replan();
                }
            }

            return false;
        } else {
            if (this.getsOut2++ == 0) {
                McFriend.LOGGER
                    .info(
                        this.label() + "Ходок: ЗАСТРЯЛ в {} — {}",
                        this.blockPosition().toShortString(),
                        onPrepCannot != null
                            ? "стою на " + this.level().getBlockState(onPrepCannot).getBlock().getName().getString() + ", поиску тут стоять нельзя — схожу"
                            : (
                                hinder.isEmpty()
                                    ? "вязну"
                                    : "в блоке "
                                        + this.level().getBlockState(hinder.get(0)).getBlock().getName().getString()
                                        + (hinder.size() > 1 ? " и ещё " + (hinder.size() - 1) : "")
                            )
                    );
                if (this.thinking != null) {
                    this.thinking.drop();
                    this.thinking = null;
                }

                this.route = Route.NONE;
                this.next = Route.NONE;
                this.step = 0;
                this.stuck = 0;
                this.leaping = false;
            }

            boolean onlySticks = hinder.isEmpty() && onPrepCannot == null;
            int gentlyTo = onlySticks && !this.fastBreaks(this.sticky()) ? 100 : 30;
            if (this.gently < gentlyTo) {
                this.gently++;
                if (this.exit == null) {
                    this.exit = this.whereToExit();
                }

                if (this.exit != null) {
                    Vec3 whereTo = Vec3.atBottomCenterOf(this.exit);
                    this.getNavigation().stop();
                    this.getMoveControl().setWantedPosition(whereTo.x, whereTo.y, whereTo.z, 1.0);
                    if (!this.lookEye(whereTo.add(0.0, this.getEyeHeight(), 0.0), false)) {
                        this.getLookControl().setLookAt(whereTo.x, whereTo.y + this.getEyeHeight(), whereTo.z);
                    }

                    if (this.exit.getY() > Mth.floor(this.getY() + 0.01) && this.onGround()) {
                        this.getJumpControl().jump();
                    }

                    return true;
                }
            }

            List<BlockPos> breaks2 = new ArrayList<>(hinder);
            breaks2.addAll(this.sticky());
            if (onPrepCannot != null) {
                breaks2.add(onPrepCannot);
            }

            breaks2.sort((a, b) -> Integer.compare(b.getY(), a.getY()));

            for (BlockPos cell : breaks2) {
                if (Terrain.sable(this.level(), cell)) {
                    continue;
                }
                BlockState state = Terrain.state(this.level(), cell);
                double ticks = Breaking.ticks(this.level(), cell, state, this);
                if (!(ticks >= 1000000.0)) {
                    this.diggingOut(cell, state);
                    return true;
                }
            }

            if (this.level().getGameTime() - this.nowhereWhen >= 100L) {
                this.nowhereWhen = this.level().getGameTime();
                McFriend.LOGGER.info(this.label() + "Ходок: ЗАСТРЯЛ в {} — и выбраться некуда: кругом неломаемое", this.blockPosition().toShortString());
            }

            this.getNavigation().stop();
            return true;
        }
    }

    private BlockPos standsOnPrepCannot() {
        if (this.onGround() && !this.isInWater() && !this.isInLava()) {
            BlockPos feet = this.blockPosition();
            double growth = this.body().height();
            if (!Terrain.standable(this.level(), feet, growth) && !Terrain.standable(this.level(), feet.above(), growth)) {
                BlockPos lower = feet.below();
                BlockState lowerState = Terrain.state(this.level(), lower);
                VoxelShape lowerShape = Terrain.shape(this.level(), lower, lowerState);
                if (!lowerShape.isEmpty()
                    && lowerShape.max(Axis.Y) < 1.0
                    && Terrain.standable(this.level(), lower, growth)) {
                    return null;
                }

                if (this.cellSupport() != null) {
                    return null;
                }

                BlockState feetState = Terrain.state(this.level(), feet);
                BlockPos under = Terrain.shape(this.level(), feet, feetState).isEmpty() ? feet.below() : feet;
                BlockState underState = Terrain.state(this.level(), under);
                return Terrain.shape(this.level(), under, underState).isEmpty() ? null : under;
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    private void diggingOut(BlockPos cell, BlockState state) {
        if (Terrain.sable(this.level(), cell)) {
            return;
        }
        if (!cell.equals(this.digging)) {
            this.stopDigging();
            this.digging = cell;
            this.takeBestFor(state);
            McFriend.LOGGER.info(this.label() + "Ходок: выкапываюсь — ломаю {} в {}", state.getBlock().getName().getString(), cell.toShortString());
        }

        Vec3 centre = Vec3.atCenterOf(cell);
        this.getNavigation().stop();
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.6, 1.0, 0.6));
        if (!this.lookEye(centre, true)) {
            this.getLookControl().setLookAt(centre.x, centre.y, centre.z);
        }

        double ticks = Breaking.ticks(this.level(), cell, state, this);
        if (++this.sinceSwing >= 6) {
            this.sinceSwing = 0;
            this.swing(InteractionHand.MAIN_HAND);
            SoundType sound = state.getSoundType();
            this.level().playSound(null, cell, sound.getHitSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 8.0F, sound.getPitch() * 0.5F);
            this.chips(cell, state);
        }

        this.digProgress = this.digProgress + 1.0 / Math.max(ticks, 1.0);
        this.level().destroyBlockProgress(this.getId(), cell, Math.min(9, (int)(this.digProgress * 10.0)));
        if (this.digProgress >= 1.0) {
            if (state.getDestroySpeed(this.level(), cell) > 0.0F) {
                this.getMainHandItem().hurtAndBreak(1, this, EquipmentSlot.MAINHAND);
            }

            this.level().destroyBlock(cell, true, this);
            this.pickUp(cell);
            this.stopDigging();
            this.gently = 0;
            this.exit = null;
        }
    }

    private List<BlockPos> inBlock() {
        AABB body = this.getBoundingBox().deflate(0.01);
        List<BlockPos> hinder = new ArrayList<>(2);
        CollisionContext who2 = CollisionContext.of(this);

        for (BlockPos cell : BlockPos.betweenClosed(
            Mth.floor(body.minX),
            Mth.floor(body.minY),
            Mth.floor(body.minZ),
            Mth.floor(body.maxX),
            Mth.floor(body.maxY),
            Mth.floor(body.maxZ)
        )) {
            BlockState state = this.level().getBlockState(cell);
            VoxelShape form = state.getCollisionShape(this.level(), cell, who2);
            if (!form.isEmpty()) {
                for (AABB parts2 : form.toAabbs()) {
                    if (parts2.move(cell).intersects(body)) {
                        hinder.add(cell.immutable());
                        break;
                    }
                }
            }
        }

        return hinder;
    }

    private List<BlockPos> sticky() {
        AABB body = this.getBoundingBox();
        List<BlockPos> all = new ArrayList<>(2);

        for (BlockPos cell : BlockPos.betweenClosed(
            Mth.floor(body.minX),
            Mth.floor(body.minY),
            Mth.floor(body.minZ),
            Mth.floor(body.maxX),
            Mth.floor(body.maxY),
            Mth.floor(body.maxZ)
        )) {
            Block block = this.level().getBlockState(cell).getBlock();
            if (block instanceof WebBlock || block instanceof PowderSnowBlock || block instanceof SweetBerryBushBlock) {
                all.add(cell.immutable());
            }
        }

        return all;
    }

    private BlockPos whereToExit() {
        BlockPos feet = this.blockPosition();
        double growth = this.body().height();
        BlockPos best = null;
        double nearest = Double.MAX_VALUE;
        boolean clean = false;

        for (int dy = 1; dy >= -1; dy--) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos cell = feet.offset(dx, dy, dz);
                    if ((dx != 0 || dz != 0 || dy == 1) && Terrain.standable(this.level(), cell, growth) && !Terrain.wet(this.level(), cell)) {
                        boolean safe = !Terrain.byThorns(this.level(), cell);
                        double far = Vec3.atBottomCenterOf(cell).distanceToSqr(this.position());
                        if (best == null || safe && !clean || safe == clean && far < nearest) {
                            nearest = far;
                            best = cell;
                            clean = safe;
                        }
                    }
                }
            }
        }

        return best;
    }

    public boolean getsOut() {
        return this.getsOut2 > 0;
    }

    private boolean notSettled() {
        if (this.level() instanceof ServerLevel server) {
            if (!server.getEntitiesOfClass(FallingBlockEntity.class, this.getBoundingBox().inflate(2.0, 6.0, 2.0)).isEmpty()) {
                return true;
            }

            BlockPos feet = this.blockPosition();

            for (BlockPos cell : BlockPos.betweenClosed(feet.offset(-2, -1, -2), feet.offset(2, 3, 2))) {
                BlockState state = server.getBlockState(cell);
                FluidState fluid = state.getFluidState();
                if (!fluid.isEmpty() && server.getFluidTicks().hasScheduledTick(cell, fluid.getType())) {
                    return true;
                }

                if (!state.isAir() && server.getBlockTicks().hasScheduledTick(cell, state.getBlock())) {
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    private boolean fastBreaks(List<BlockPos> cell2) {
        if (cell2.isEmpty()) {
            return false;
        }

        for (BlockPos cell : cell2) {
            BlockState state = this.level().getBlockState(cell);
            if (!(state.getDestroySpeed(this.level(), cell) <= 0.0F)) {
                boolean exists = this.getMainHandItem().getDestroySpeed(state) > 1.0F;

                for (int slot = 0; !exists && slot < this.bag.getContainerSize(); slot++) {
                    exists = this.bag.getItem(slot).getDestroySpeed(state) > 1.0F;
                }

                if (!exists) {
                    return false;
                }
            }
        }

        return true;
    }

    private void trace(String what, double gap) {
        if (tracing && this.traced < 600) {
            this.traced++;
            Vec3 v = this.getDeltaMovement();
            McFriend.LOGGER
                .info(
                    "след {} | ход {}/{} {} | скорость {} | до цели {} | земля={} | упёрся={} | смотрит {} | идёт {}",
                    new Object[]{
                        String.format("%3d", this.traced),
                        this.step,
                        this.route.size(),
                        what,
                        String.format("%.4f", Math.sqrt(v.x * v.x + v.z * v.z)),
                        String.format("%.3f", gap),
                        this.onGround(),
                        this.horizontalCollision,
                        String.format("%+.0f", this.getYRot()),
                        String.format("%+.0f", Math.toDegrees(Math.atan2(v.z, v.x)) - 90.0)
                    }
                );
        }
    }

    private boolean lay(Move move) {
        BlockPos cell = Moves.placed(move);
        if (cell == null) {
            this.laying = false;
            return false;
        }

        if (move.kind() == Move.Kind.PILLAR) {
            this.lookUnderFeet(cell);
        }

        ItemStack brick = this.brick();
        if (brick.isEmpty()) {
            McFriend.LOGGER.info(this.label() + "Ходок: стелить нечем, пересчитываю");
            this.laying = false;
            this.carryOn("блоки кончились");
            return true;
        }

        if (!this.level().getBlockState(cell).canBeReplaced()) {
            this.laying = false;
            return false;
        }

        if (this.layRest > 0) {
            this.layRest--;
            this.getNavigation().stop();
            Vec3 speed = this.getDeltaMovement();
            this.setDeltaMovement(speed.x * 0.5, speed.y, speed.z * 0.5);
            this.laying = true;
            return true;
        }

        Vec3 axis = Vec3.atBottomCenterOf(move.from());
        double off = Math.hypot(this.getX() - axis.x, this.getZ() - axis.z);
        if (move.kind() == Move.Kind.PILLAR && (this.getY() < move.from().getY() + 1.0 || this.getDeltaMovement().y > 0.0 || off > 0.3)) {
            this.laying = true;
            if (++this.stuck > 40) {
                this.laying = false;
                this.jammed(move);
                this.blame(move, "не встать к столбу");
                this.carryOn("не встать к столбу");
                return true;
            }

            this.getNavigation().stop();
            double drift = this.getDeltaMovement().horizontalDistance();
            if (!this.onGround() || !(off > 0.15) && !(drift > 0.02)) {
                this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 1.0);
                if (this.onGround()) {
                    this.setSprinting(false);
                    Vec3 speed = this.getDeltaMovement();
                    this.setDeltaMovement(0.0, speed.y, 0.0);
                    this.getJumpControl().jump();
                }

                return true;
            } else {
                this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 1.0);
                double vx = (axis.x - this.getX()) * 0.5;
                double vz = (axis.z - this.getZ()) * 0.5;
                double pace = Math.sqrt(vx * vx + vz * vz);
                if (pace > 0.2) {
                    vx *= 0.2 / pace;
                    vz *= 0.2 / pace;
                }

                this.setDeltaMovement(vx, this.getDeltaMovement().y, vz);
                return true;
            }
        } else {
            BlockPos against;
            Direction side;
            if (move.kind() == Move.Kind.STEP_OUT) {
                against = Moves.leanOn(this.level(), cell, move.from());
                side = against == null ? null : towards(against, cell);
                if (side != null && this.getBoundingBox().intersects(new AABB(cell))) {
                    Vec3 home = Vec3.atBottomCenterOf(move.from());
                    this.laying = true;
                    this.getMoveControl().setWantedPosition(home.x, this.getY(), home.z, 0.5);
                    if (++this.stuck > 40) {
                        this.laying = false;
                        this.blame(move, "не отплыть от места под блок");
                        this.carryOn("не отплыть от места под блок");
                    }

                    return true;
                }
            } else {
                against = move.from().below();
                side = move.kind() == Move.Kind.PILLAR ? Direction.UP : beside(move.from(), move.to());
            }

            if (side == null) {
                this.laying = false;
                return false;
            }

            Vec3 centre = Vec3.atCenterOf(cell);
            if (this.getEyePosition().distanceToSqr(centre) > 10.240000000000002) {
                this.laying = false;
                return false;
            }

            this.getNavigation().stop();
            if (move.kind() == Move.Kind.PILLAR) {
                this.lookUnderFeet(cell);
            } else if (!this.lookEye(centre, true)) {
                this.getLookControl().setLookAt(centre.x, centre.y, centre.z);
            }

            this.takeBrick(brick);
            if (!this.place(this.getMainHandItem(), against, side)) {
                McFriend.LOGGER.info(this.label() + "Ходок: не дал положить блок в {} — пересчитываю", cell.toShortString());
                this.laying = false;
                this.carryOn("блок не лёг");
                return true;
            } else {
                this.swing(InteractionHand.MAIN_HAND);
                McFriend.LOGGER
                    .info(
                        this.label() + "Ходок: положил блок в {} ({})",
                        cell.toShortString(),
                        move.kind() == Move.Kind.PILLAR ? "столб" : (move.kind() == Move.Kind.STEP_OUT ? "из воды" : "мост")
                    );
                this.placed(cell.immutable());
                this.laying = false;
                this.applySpeed(false);
                this.layRest = Settings.get().layPause();
                return true;
            }
        }
    }

    private void takeBrick(ItemStack want) {
        if (this.getMainHandItem() != want) {
            for (int slot = 0; slot < this.bag.getContainerSize(); slot++) {
                if (this.bag.getItem(slot) == want) {
                    ItemStack held = this.getMainHandItem();
                    this.bag.setItem(slot, held);
                    this.setItemInHand(InteractionHand.MAIN_HAND, want);
                    this.setDropChance(EquipmentSlot.MAINHAND, 2.0F);
                    return;
                }
            }
        }
    }

    private static Direction towards(BlockPos from, BlockPos to) {
        for (Direction side : Direction.values()) {
            if (from.relative(side).equals(to)) {
                return side;
            }
        }

        return null;
    }

    private static Direction beside(BlockPos from, BlockPos to) {
        for (Direction side : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            BlockPos step = from.relative(side);
            if (step.getX() == to.getX() && step.getZ() == to.getZ()) {
                return side;
            }
        }

        return null;
    }

    private boolean place(ItemStack stack, BlockPos against, Direction side) {
        if (stack.getItem() instanceof BlockItem block) {
            Vec3 var8 = new Vec3(
                against.getX() + 0.5 + side.getStepX() * 0.5, against.getY() + 0.5 + side.getStepY() * 0.5, against.getZ() + 0.5 + side.getStepZ() * 0.5
            );
            BlockHitResult hit = new BlockHitResult(var8, side, against, false);
            UseOnContext use = new UseOnContext(this.level(), null, InteractionHand.MAIN_HAND, stack, hit) {};
            return block.place(new BlockPlaceContext(use)).consumesAction();
        } else {
            return false;
        }
    }

    private boolean mine(Move move) {
        if (this.fleeing) {
            this.stopDigging();
            return false;
        }

        this.breaking.clear();
        Moves.broken(this.level(), move.from(), move.to(), this.getBbHeight(), this.getBbWidth(), move.kind(), this.breaking);
        if (this.breaking.isEmpty()) {
            this.stopDigging();
            return false;
        }

        for (BlockPos part : this.breaking) {
            if (Terrain.sable(this.level(), part)) {
                McFriend.LOGGER.info(this.label() + "Ходок: не копаю блок корабля {} — пересчитываю", part.toShortString());
                this.stopDigging();
                this.blame(move, "блок корабля не копаю");
                this.carryOn("блок корабля не копаю");
                return true;
            }
        }

        if (move.kind() == Move.Kind.LADDER && this.onClimbable()) {
            this.getJumpControl().jump();
        }

        BlockPos cell = this.breaking.get(0);

        for (BlockPos other : this.breaking) {
            if (other.getY() > cell.getY()) {
                cell = other;
            }
        }

        Vec3 centre = Vec3.atCenterOf(cell);
        if (this.getEyePosition().distanceToSqr(centre) > 10.240000000000002) {
            this.stopDigging();
            return false;
        }

        BlockState state = Terrain.state(this.level(), cell);
        if (!cell.equals(this.digging)) {
            this.stopDigging();
            this.digging = cell;
            if (move.to().equals(move.from().below())) {
                McFriend.LOGGER.info(this.label() + "Ходок: копаю ПОД СЕБЯ — {} в {}", state.getBlock().getName().getString(), cell.toShortString());
            }

            this.takeBestFor(state);
        }

        this.getNavigation().stop();
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.6, 1.0, 0.6));
        if (!this.lookEye(centre, true)) {
            this.getLookControl().setLookAt(centre.x, centre.y, centre.z);
        }

        double ticks = Breaking.ticks(this.level(), cell, state, this);
        if (ticks >= 1000000.0) {
            McFriend.LOGGER.info(this.label() + "Ходок: {} не ломается — пересчитываю", cell.toShortString());
            this.stopDigging();
            this.carryOn("блок не ломается");
            return true;
        }

        if (++this.sinceSwing >= 6) {
            this.sinceSwing = 0;
            this.swing(InteractionHand.MAIN_HAND);
            SoundType sound = state.getSoundType();
            this.level().playSound(null, cell, sound.getHitSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 8.0F, sound.getPitch() * 0.5F);
            this.chips(cell, state);
        }

        this.digProgress = this.digProgress + 1.0 / Math.max(ticks, 1.0);
        this.level().destroyBlockProgress(this.getId(), cell, Math.min(9, (int)(this.digProgress * 10.0)));
        if (this.digProgress >= 1.0) {
            boolean armed = !this.getMainHandItem().isEmpty();
            if (state.getDestroySpeed(this.level(), cell) > 0.0F) {
                this.getMainHandItem().hurtAndBreak(1, this, EquipmentSlot.MAINHAND);
            }

            this.level().destroyBlock(cell, true, this);
            this.pickUp(cell);
            this.stopDigging();
            if (armed && this.getMainHandItem().isEmpty()) {
                McFriend.LOGGER.info(this.label() + "Ходок: инструмент сломался — пересчитываю");
                if (!this.replan()) {
                    McFriend.LOGGER.info(this.label() + "Ходок: без инструмента дороги нет, стою");
                    this.stop();
                }
            }
        }

        return true;
    }

    private void stopDigging() {
        if (this.digging != null) {
            this.level().destroyBlockProgress(this.getId(), this.digging, -1);
            this.digging = null;
        }

        this.digProgress = 0.0;
        this.sinceSwing = 0;
    }

    private void chips(BlockPos cell, BlockState state) {
        if (this.level() instanceof ServerLevel level) {
            Vec3 var7 = Vec3.atCenterOf(cell);
            Vec3 toMe = this.getEyePosition().subtract(var7);
            Direction face = Direction.getNearest(toMe.x, toMe.y, toMe.z);
            level.sendParticles(
                new BlockParticleOption(ParticleTypes.BLOCK, state),
                var7.x + face.getStepX() * 0.55,
                var7.y + face.getStepY() * 0.55,
                var7.z + face.getStepZ() * 0.55,
                6,
                0.12,
                0.12,
                0.12,
                0.02
            );
        }
    }

    public void travel(Vec3 movementInput) {
        if ((this.isInWater() || this.isInLava()) && movementInput.z > 0.0) {
            super.travel(new Vec3(movementInput.x, movementInput.y, this.isInWater() && this.isSprinting() && !this.deepWater() ? 0.57 : 1.0));
        } else {
            super.travel(movementInput);
        }
    }

    public boolean updateFluidHeightAndDoFluidPushing(TagKey<Fluid> tag, double speed) {
        if (tag != FluidTags.WATER) {
            return super.updateFluidHeightAndDoFluidPushing(tag, speed);
        }

        boolean THIN = Moves.WATER_REPAIRS && this.waterAtFeet() < 0.3;
        boolean inWater;
        if (THIN) {
            inWater = super.updateFluidHeightAndDoFluidPushing(tag, 0.0);
        } else if (Moves.FLOW_ALONG_MOVE) {
            Vec3 pushed = this.pushedFlow();
            inWater = super.updateFluidHeightAndDoFluidPushing(tag, 0.0);
            Vec3 along = inWater && pushed.lengthSqr() > 1.0E-10 ? this.alongMove() : null;
            if (along != null) {
                this.setDeltaMovement(this.getDeltaMovement().add(along.scale(pushed.dot(along) * Moves.SHARE_FLOW)));
            }
        } else {
            inWater = super.updateFluidHeightAndDoFluidPushing(tag, speed * Math.min(1.0, Moves.SHARE_FLOW));
        }

        if (inWater && THIN) {
            this.fluidHeight.put(FluidTags.WATER, 0.0);
            this.resetFallDistance();
            this.clearFire();
            return false;
        } else {
            return inWater;
        }
    }

    double waterAtFeet() {
        AABB body = this.getBoundingBox();
        int x = Mth.floor(this.getX());
        int z = Mth.floor(this.getZ());
        MutableBlockPos toward = new MutableBlockPos();
        double top = Double.NEGATIVE_INFINITY;
        int lower = Mth.floor(body.minY);

        for (int y = lower; y <= Mth.floor(body.maxY); y++) {
            toward.set(x, y, z);
            FluidState water = this.level().getFluidState(toward);
            if (water.is(FluidTags.WATER)) {
                top = Math.max(top, y + water.getHeight(this.level(), toward));
            }
        }

        if (top == Double.NEGATIVE_INFINITY) {
            return 0.0;
        }

        for (int y = lower; y >= lower - 2; y--) {
            toward.set(x, y, z);
            if (!this.level().getFluidState(toward).is(FluidTags.WATER)) {
                return y == lower ? Math.max(0.0, top - (lower + 1.0)) : top - (y + 1.0);
            }
        }

        return 2.0;
    }

    Vec3 pushedFlow() {
        AABB body = this.getBoundingBox().deflate(0.001);
        Vec3 sum = Vec3.ZERO;
        int cell2 = 0;
        double DEEPER = 0.0;
        MutableBlockPos toward = new MutableBlockPos();

        for (int x = Mth.floor(body.minX); x < Mth.ceil(body.maxX); x++) {
            for (int y = Mth.floor(body.minY); y < Mth.ceil(body.maxY); y++) {
                for (int z = Mth.floor(body.minZ); z < Mth.ceil(body.maxZ); z++) {
                    toward.set(x, y, z);
                    FluidState water = this.level().getFluidState(toward);
                    if (water.is(FluidTags.WATER)) {
                        double top = y + water.getHeight(this.level(), toward);
                        if (!(top < body.minY)) {
                            DEEPER = Math.max(top - body.minY, DEEPER);
                            Vec3 flows = water.getFlow(this.level(), toward);
                            sum = sum.add(DEEPER < 0.4 ? flows.scale(DEEPER) : flows);
                            cell2++;
                        }
                    }
                }
            }
        }

        return cell2 != 0 && !(sum.length() <= 0.0) ? sum.scale(1.0 / cell2).normalize().scale(0.014) : Vec3.ZERO;
    }

    private Vec3 alongMove() {
        if (!this.route.isEmpty() && this.step < this.route.size()) {
            Move move2 = this.route.move(this.step);
            double x = move2.to().getX() - move2.from().getX();
            double z = move2.to().getZ() - move2.from().getZ();
            double along = Math.sqrt(x * x + z * z);
            if (along < 1.0E-6) {
                int y = move2.to().getY() - move2.from().getY();
                return y == 0 ? null : new Vec3(0.0, Math.signum(y), 0.0);
            } else {
                return new Vec3(x / along, 0.0, z / along);
            }
        } else {
            return null;
        }
    }

    private double pastMove(Move move2) {
        double ax = move2.from().getX() + 0.5;
        double az = move2.from().getZ() + 0.5;
        double bx = move2.to().getX() + 0.5;
        double bz = move2.to().getZ() + 0.5;
        double dx = bx - ax;
        double dz = bz - az;
        double length = dx * dx + dz * dz;
        double t = length < 1.0E-9 ? 0.0 : Mth.clamp(((this.getX() - ax) * dx + (this.getZ() - az) * dz) / length, 0.0, 1.0);
        return Math.hypot(this.getX() - (ax + dx * t), this.getZ() - (az + dz * t));
    }

    protected float getWaterSlowDown() {
        return 0.825F;
    }

    private boolean ledgeAhead(Move move) {
        BlockPos to = move.to();
        if (!Terrain.wet(this.level(), to)) {
            return false;
        }

        BlockPos under = to.below();
        VoxelShape floor = this.level().getBlockState(under).getCollisionShape(this.level(), under);
        return !floor.isEmpty() && this.getY() < under.getY() + floor.max(Axis.Y);
    }

    private boolean duck(Move move) {
        int floor = move.to().getY();
        double ceiling = Math.min(this.ceiling(this.blockPosition(), floor), this.ceiling(move.to(), floor));
        if (this.getY() + this.getBbHeight() <= ceiling - 0.05) {
            return false;
        }

        Vec3 v = this.getDeltaMovement();
        this.setDeltaMovement(v.x, Math.min(v.y, -0.08), v.z);
        return true;
    }

    private double ceiling(BlockPos column, int floor) {
        double floor2 = this.getBbWidth() / 2.0;

        for (int up = 1; up <= 3; up++) {
            BlockPos cell = new BlockPos(column.getX(), floor + up, column.getZ());
            VoxelShape shape = this.level().getBlockState(cell).getCollisionShape(this.level(), cell);
            double lower = Double.MAX_VALUE;

            for (AABB piece3 : shape.toAabbs()) {
                if (piece3.maxX > 0.5 - floor2 && piece3.minX < 0.5 + floor2 && piece3.maxZ > 0.5 - floor2 && piece3.minZ < 0.5 + floor2) {
                    lower = Math.min(lower, piece3.minY);
                }
            }

            if (lower < Double.MAX_VALUE) {
                return cell.getY() + lower;
            }
        }

        return Double.MAX_VALUE;
    }

    protected boolean standAWhile(Move move) {
        Predicate<Move> trial = standAWhileOnPrepWall.get(this.getUUID());
        return trial != null && trial.test(move);
    }

    public boolean stands() {
        return this.standsNow;
    }

    private void stands2(Move move) {
        this.standsNow = true;
        this.getNavigation().stop();
        this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 1.0);
        Vec3 axis = Vec3.atBottomCenterOf(move.from());
        double vx = (axis.x - this.getX()) * 0.5;
        double vz = (axis.z - this.getZ()) * 0.5;
        double pace = Math.sqrt(vx * vx + vz * vz);
        if (pace > 0.2) {
            vx *= 0.2 / pace;
            vz *= 0.2 / pace;
        }

        this.setDeltaMovement(vx, this.getDeltaMovement().y, vz);
    }

    protected boolean lookEye(Vec3 whereTo, boolean work) {
        return false;
    }

    protected boolean withoutConsciousness() {
        return false;
    }

    private void lookUnderFeet(BlockPos cell) {
        double yaw = Math.toRadians(this.yBodyRot);
        Vec3 at = Vec3.atCenterOf(cell).add(-Math.sin(yaw) * 0.3, 0.0, Math.cos(yaw) * 0.3);
        if (!this.lookEye(at, true)) {
            this.getLookControl().setLookAt(at.x, at.y, at.z, this.getHeadRotSpeed(), 90.0F);
        }
    }

    private boolean descentSits(Move move) {
        if (!this.onGround() && !this.isInWater() && !this.isInLava() && !this.onClimbable() && this.descentBraking()) {
            Vec3 goals2 = Vec3.atBottomCenterOf(move.to());
            double floor2 = Terrain.footHeight(this.level(), move.to());
            double height = this.getY() - floor2;
            if (!(height <= 0.02) && !(this.getY() > Terrain.footHeight(this.level(), move.from()) + 0.01)) {
                Vec3 speed = this.getDeltaMovement();
                double y = height;
                double vy = speed.y;

                int tick2;
                for (tick2 = 0; y > 0.0 && tick2 < 60; tick2++) {
                    y += vy;
                    vy = (vy - 0.08) * 0.98;
                }

                double dx = goals2.x - this.getX();
                double dz = goals2.z - this.getZ();
                double far = Math.sqrt(dx * dx + dz * dz);
                double move2 = speed.horizontalDistance();
                double need = Math.min(Math.max(move2, 0.05), far / Math.max(1, tick2));
                this.getNavigation().stop();
                this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 1.0);
                this.setDeltaMovement(far < 1.0E-4 ? 0.0 : dx / far * need, speed.y, far < 1.0E-4 ? 0.0 : dz / far * need);
                this.trace("СПУСК держу", far);
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private static boolean descentOnFoot(Move move) {
        return (move.kind() == Move.Kind.DESCEND || move.kind() == Move.Kind.DIG) && move.to().getY() < move.from().getY();
    }

    private boolean descentBraking() {
        if (this.step + 1 >= this.route.size()) {
            return true;
        }

        Move thisName = this.route.move(this.step);
        Move far2 = this.route.move(this.step + 1);
        if (far2.kind() != Move.Kind.WALK && far2.kind() != Move.Kind.DESCEND) {
            return true;
        }

        int ax = Integer.signum(thisName.to().getX() - thisName.from().getX());
        int az = Integer.signum(thisName.to().getZ() - thisName.from().getZ());
        int bx = far2.to().getX() - far2.from().getX();
        int bz = far2.to().getZ() - far2.from().getZ();
        return ax != bx || az != bz;
    }

    private void drive(Move move) {
        this.feetOrderedTick = this.tickCount;
        boolean ducking = this.isInWater() && this.duck(move);
        if (!ducking && this.isInWater() && (this.getY() < move.to().getY() - 0.3 || this.ledgeAhead(move))) {
            this.getJumpControl().jump();
        }

        if (this.isInWater() && !ducking && move.to().getY() < move.from().getY() && this.getY() > move.to().getY() + 0.05) {
            this.goDownInWater();
        }

        if (this.isInLava() && this.getY() < move.to().getY() - 0.3) {
            this.getJumpControl().jump();
        }

        if (move.kind() == Move.Kind.SWIM && move.to().getY() != move.from().getY()) {
            if (move.to().getY() > move.from().getY() && this.isInWater()) {
                this.getJumpControl().jump();
            }

            if (!this.rungDone(move)) {
                this.rungDrive(move);
                return;
            }
        }

        if (move.kind() == Move.Kind.LADDER) {
            if (move.to().getY() > move.from().getY() && this.onClimbable()) {
                this.getJumpControl().jump();
            }

            if (!this.rungDone(move)) {
                this.rungDrive(move);
                return;
            }
        }

        if (!descentOnFoot(move) || !this.descentSits(move)) {
            Vec3 centre = Vec3.atBottomCenterOf(this.route.target(this.step));
            double dx = this.getX() - centre.x;
            double dz = this.getZ() - centre.z;
            this.trace(move.kind().toString(), Math.sqrt(dx * dx + dz * dz));
            this.getMoveControl().setWantedPosition(centre.x, centre.y, centre.z, this.approach(move, dx, dz));
            if (move.kind() == Move.Kind.PILLAR) {
                this.lookUnderFeet(Moves.placed(move));
            } else {
                BlockPos ahead = this.route.target(Math.min(this.step + 2, this.route.size() - 1));
                Vec3 road = Vec3.atBottomCenterOf(ahead).add(0.0, this.getEyeHeight(), 0.0);
                Vec3 eye2 = this.getEyePosition();
                double notNearest = 3.0;
                if (road.distanceTo(eye2) < notNearest) {
                    double asideX = road.x - eye2.x;
                    double asideZ = road.z - eye2.z;
                    double aside = Math.sqrt(asideX * asideX + asideZ * asideZ);
                    if (aside < 0.3) {
                        Vec3 move2 = Vec3.directionFromRotation(0.0F, this.getYRot());
                        asideX = move2.x;
                        asideZ = move2.z;
                        aside = Math.max(1.0E-6, Math.sqrt(asideX * asideX + asideZ * asideZ));
                    }

                    road = new Vec3(eye2.x + asideX / aside * notNearest, road.y, eye2.z + asideZ / aside * notNearest);
                }

                if (!this.lookEye(road, false)) {
                    this.getLookControl().setLookAt(centre.x, centre.y + this.getEyeHeight(), centre.z);
                }
            }

            double lift = Terrain.footHeight(this.level(), this.route.target(this.step)) - this.getY();
            if (move.kind() == Move.Kind.ASCEND && this.onGround() && lift > 0.3 && dx * dx + dz * dz < 1.9599999999999997) {
                this.getJumpControl().jump();
            }

            if (++this.stuck > 40) {
                this.jammed(move);
                this.blame(move, "застрял перед прыжком");
                this.carryOn("застрял перед прыжком");
            }
        }
    }

    private void jammed(Move move) {
        BlockPos where = this.blockPosition();
        double floor = Terrain.footHeight(this.level(), where);
        double from = Terrain.footHeight(this.level(), move.from());
        double to = Terrain.footHeight(this.level(), move.to());
        double rise = to - floor;
        double dx = move.to().getX() + 0.5 - this.getX();
        double dz = move.to().getZ() + 0.5 - this.getZ();
        double gap = Math.sqrt(dx * dx + dz * dz);
        double speed = this.getDeltaMovement().horizontalDistance();
        boolean here = where.getX() == move.from().getX() && where.getZ() == move.from().getZ();
        String why;
        if (!here) {
            why = "он не в клетке, из которой ход планировался — стоит в " + where.toShortString();
        } else if (rise > 1.25) {
            why = String.format("подъём %.2f, а прыжок берёт %.2f — не допрыгнуть", rise, 1.25);
        } else if (this.horizontalCollision) {
            why = "упёрся в стену и продолжает толкаться";
        } else if (speed < 0.01) {
            why = "стоит на месте, но ни во что не упёрся — его держит что-то ещё";
        } else {
            why = "идёт, но не приближается — цель хода недостижима с этого места";
        }

        McFriend.LOGGER
            .info(
                this.label() + "Ходок: ЗАСТРЯЛ на ходу {} из {} | {} {} -> {}",
                new Object[]{this.step, this.route.size(), move.kind(), move.from().toShortString(), move.to().toShortString()}
            );
        McFriend.LOGGER.info("   где он:     {} = клетка {}", String.format("%.2f, %.2f, %.2f", this.getX(), this.getY(), this.getZ()), where.toShortString());
        McFriend.LOGGER
            .info(
                "   полы:       под ним {} | у начала хода {} | у цели {}",
                new Object[]{String.format("%.2f", floor), String.format("%.2f", from), String.format("%.2f", to)}
            );
        McFriend.LOGGER
            .info(
                "   подъём:     {} | переступает {} | прыжок берёт {}",
                new Object[]{
                    String.format("%+.2f", rise),
                    String.format("%.2f", this.getAttributeValue(Attributes.STEP_HEIGHT)),
                    String.format("%.2f", 1.25)
                }
            );
        McFriend.LOGGER
            .info(
                "   ход:        до цели {} | скорость {} | земля {} | упёрся {}",
                new Object[]{String.format("%.2f", gap), String.format("%.3f", speed), this.onGround(), this.horizontalCollision}
            );
        McFriend.LOGGER.info("   ВЫВОД:      {}", why);
    }

    private double approach(Move move, double dx, double dz) {
        if (this.glide() < 1.0) {
            return 0.0;
        }

        if (this.step < this.route.size() - 1) {
            return 1.0;
        }

        if (move.kind() == Move.Kind.JUMP) {
            return 1.0;
        }

        double gap = Math.sqrt(dx * dx + dz * dz);
        if (gap >= 0.9) {
            return 1.0;
        }

        double part = (gap - 0.45) / 0.45;
        return Mth.clamp(0.5 + 0.5 * part, 0.5, 1.0);
    }

    private double glide() {
        if (this.onGround() && !this.isInWater() && !this.route.isEmpty()) {
            double friction = this.level().getBlockState(this.getBlockPosBelowThatAffectsMyMovement()).getBlock().getFriction();
            if (friction <= 0.61) {
                return 1.0;
            }

            double keep = friction * 0.91;
            double[] stop = this.nextStop();
            if (stop == null) {
                return 1.0;
            }

            double allowed = stop[1] + stop[0] * (1.0 - keep) / keep;
            double speed = this.getDeltaMovement().horizontalDistance();
            return speed > allowed ? 0.0 : 1.0;
        } else {
            return 1.0;
        }
    }

    private double[] nextStop() {
        double lastX = this.getX();
        double lastZ = this.getZ();
        double along = 0.0;

        for (int i = this.step; i < this.route.size() && i < this.step + 8; i++) {
            Move move = this.route.move(i);
            if (move.kind() == Move.Kind.JUMP || move.kind() == Move.Kind.DROP) {
                return null;
            }

            Vec3 centre = Vec3.atBottomCenterOf(move.to());
            along += Math.sqrt((centre.x - lastX) * (centre.x - lastX) + (centre.z - lastZ) * (centre.z - lastZ));
            lastX = centre.x;
            lastZ = centre.z;
            if (along > 5.0) {
                return null;
            }

            if (i == this.route.size() - 1) {
                return this.next.isEmpty() ? new double[]{along, 0.0} : null;
            }

            double turn = turn(move, this.route.move(i + 1));
            if (turn >= 60.0) {
                return new double[]{along, 0.03};
            }

            if (turn >= 25.0) {
                return new double[]{along, 0.1};
            }
        }

        return null;
    }

    private static double turn(Move one, Move two) {
        double ax = one.to().getX() - one.from().getX();
        double az = one.to().getZ() - one.from().getZ();
        double bx = two.to().getX() - two.from().getX();
        double bz = two.to().getZ() - two.from().getZ();
        double a = Math.sqrt(ax * ax + az * az);
        double b = Math.sqrt(bx * bx + bz * bz);
        if (!(a < 1.0E-6) && !(b < 1.0E-6)) {
            double cos = Mth.clamp((ax * bx + az * bz) / (a * b), -1.0, 1.0);
            return Math.toDegrees(Math.acos(cos));
        } else {
            return 0.0;
        }
    }

    private void lookAhead() {
        if (!this.route.isEmpty() && !this.route.reached()) {
            if (this.thinking == null && this.next.isEmpty()) {
                McFriend.LOGGER
                    .info(
                        this.label() + "Ходок: кусок кончается ({} из {}) — считаю продолжение от {}",
                        new Object[]{this.step, this.route.size(), this.route.target(this.route.size() - 1).toShortString()}
                    );
                this.begin(this.running, "продолжение", false, true);
            }
        }
    }

    private void unfinished(Set<BlockPos> gone, Set<BlockPos> put, Set<BlockPos> dry) {
        if (this.route != null && !this.route.isEmpty()) {
            List<BlockPos> breaks = new ArrayList<>();
            boolean lays = this.body().laying().state() != null;

            for (int i = Math.max(0, this.step); i < this.route.size(); i++) {
                Move move = this.route.move(i);
                if (move.kind() == Move.Kind.DRY_SHAFT) {
                    gone.addAll(move.breaks());
                    put.addAll(Moves.shaftWalls(this.level(), move.from()));
                    dry.add(move.from().immutable());
                    dry.add(move.from().above().immutable());
                } else {
                    breaks.clear();
                    Moves.broken(this.level(), move.from(), move.to(), this.getBbHeight(), this.getBbWidth(), move.kind(), breaks);
                    gone.addAll(breaks);
                    BlockPos block = Moves.placed(move);
                    if (block != null && lays) {
                        put.add(block.immutable());
                    }
                }
            }
        }
    }

    private void arrived() {
        if (this.fleeing) {
            McFriend.LOGGER.info(this.label() + "Ходок: отошёл от опасности в {}", this.blockPosition().toShortString());
            this.calm();
        } else if (this.route.reached()) {
            if (this.exitUp != null && !this.upTrip) {
                McFriend.LOGGER
                    .info(this.label() + "Ходок: выбрался наверх в {} — теперь к цели {}", this.exitUp.toShortString(), this.goal.toShortString());
                this.exitUp = null;
                this.closest = Double.MAX_VALUE;
                this.fruitless = 0;
                this.replan();
            } else {
                McFriend.LOGGER.info(this.label() + "Ходок: дошёл до {}", this.goal.toShortString());
                this.stop();
            }
        } else {
            this.carryOn("маршрут кончился, до цели не дошёл");
        }
    }

    protected boolean swimAlongDoes() {
        return false;
    }

    public boolean fleeing() {
        return this.fleeing;
    }

    protected Danger angryNearby() {
        return Danger.NONE;
    }

    private boolean angryNearest() {
        return WAY_ANGRY >= 6 && this.tickCount - this.angryToTick <= 10 && this.angryTo < 16.0;
    }

    private void threat() {
        if (WAY_ANGRY >= 3 && !this.fleeing && this.goal != null && this.getsOut2 <= 0 && !this.level().isClientSide && this.tickCount % 5 == 0) {
            boolean withGround = !this.leaping && (this.onGround() || this.isInWater());
            Danger angry2 = this.detourAngry() ? this.angryNearby() : Danger.NONE;
            if (!angry2.exists()) {
                this.shiftNOnPrepMove = false;
            } else {
                long now2 = this.level().getGameTime();
                BlockPos there = this.blockPosition();
                double toMe = angry2.far(there);
                boolean go2 = !this.route.isEmpty() && this.step < this.route.size();
                this.angryTo = toMe;
                this.angryToTick = this.tickCount;
                if (!go2) {
                    if (this.rejoinAt < 0 && withGround && toMe < (WAY_ANGRY >= 6 ? 10.0 : 16.0) && now2 - this.fromRunsIn >= 20L) {
                        this.fromRuns(angry2, toMe);
                    }
                } else if (this.rejoinAt < 0) {
                    int entrance = -1;
                    double ALARM_N = WAY_ANGRY >= 6 ? 10.0 : 16.0;

                    for (int i = this.step; i < this.route.size(); i++) {
                        double d3 = angry2.far(this.route.target(i));
                        if (d3 < ALARM_N && d3 < toMe - 1.0) {
                            entrance = i;
                            break;
                        }
                    }

                    if (entrance >= 0 && !this.detourGo) {
                        if (WAY_ANGRY != 3 && (entrance != this.step || !(angry2.far(this.route.target(this.step)) < (WAY_ANGRY >= 6 ? 6.0 : 8.0)))) {
                            int exit = -1;

                            for (int i = entrance + 1; i < this.route.size(); i++) {
                                if (angry2.far(this.route.target(i)) >= 20.0) {
                                    exit = i;
                                    break;
                                }
                            }

                            if (now2 - this.detourIn >= (exit < 0 ? 60 : 10)) {
                                this.detour(entrance, exit, now2);
                            }
                        } else {
                            if (withGround && now2 - this.fromRunsIn >= 20L) {
                                this.fromRuns(angry2, toMe);
                            }
                        }
                    }
                }
            }
        }
    }

    protected boolean detourAngry() {
        return true;
    }

    private void shiftNRoadReset() {
        this.detourGo = false;
        this.detourTail = List.of();
        this.own2 = List.of();
        this.waitOwn = false;
    }

    private void detour(int entrance, int exit, long now2) {
        int cut = WAY_ANGRY >= 6 ? Math.max(this.step, Math.min(entrance - 1, this.step + 3)) : this.step;
        if (WAY_ANGRY >= 6) {
            Danger angry2 = this.angryNearby();

            while (cut > this.step && angry2.far(this.route.target(cut)) < 14.0) {
                cut--;
            }
        }

        BlockPos offFrom = this.route.target(cut);
        BlockPos whereTo = exit < 0 ? null : this.route.target(exit);
        this.detourTail = exit < 0 ? List.of() : List.copyOf(this.route.moves().subList(exit + 1, this.route.size()));
        this.detourSteppedToWould = exit >= 0 && this.route.reached();
        this.detourToOwn = exit >= 0;
        this.detourGo = true;
        this.detourIn = now2;
        this.shiftNOnPrepMove = true;
        this.detour2++;
        McFriend.LOGGER
            .info(
                this.label() + "Ходок: злой у дороги (ход {} из {}) — объезд на ходу от {} {}",
                new Object[]{
                    entrance + 1,
                    this.route.size(),
                    offFrom.toShortString(),
                    whereTo == null ? "до цели: за злым своей дороги нет" : "до своей дороги в " + whereTo.toShortString()
                }
            );
        this.next = Route.NONE;
        this.route = new Route(List.copyOf(this.route.moves().subList(0, cut + 1)), false, this.route.visited(), false, this.route.clipped());
        this.closest = Double.MAX_VALUE;
        this.fruitless = 0;
        this.nearestTick = now2;
        if (whereTo != null) {
            this.begin(this.running, "объезд", false, true, offFrom, whereTo);
        } else {
            this.begin(this.running, "объезд до цели", false, true);
        }
    }

    private void fromRuns(Danger angry2, double toMe) {
        long now2 = this.level().getGameTime();
        this.fromRunsIn = now2;
        long began = System.nanoTime();
        Route away = Escape.find(this.level(), this.blockPosition(), this.body(), angry2, WAY_ANGRY >= 6 ? 16 : 22, 26, 2500);
        double ms = (System.nanoTime() - began) / 1000000.0;
        TickMeter.searched(ms);
        if (away.moves().isEmpty()) {
            McFriend.LOGGER.info(this.label() + "Ходок: злой в {} бл, а отбежать некуда", String.format(Locale.ROOT, "%.0f", toMe));
        } else {
            boolean go2 = !this.route.isEmpty() && this.step < this.route.size();
            boolean counts = WAY_ANGRY >= 5 && !go2 && this.thinking != null && this.rejoinAt < 0 && !this.detourGo;
            if (WAY_ANGRY >= 5 && !counts) {
                if (this.detourGo) {
                    this.own2 = this.detourTail;
                    this.ownSteppedTo = this.detourSteppedToWould;
                } else if (go2) {
                    List<Move> remainder = new ArrayList<>(this.route.moves().subList(Math.min(this.step + 1, this.route.size()), this.route.size()));
                    boolean reached = this.route.reached();
                    if (!this.next.isEmpty()) {
                        remainder.addAll(this.next.moves());
                        reached = this.next.reached();
                    }

                    this.own2 = List.copyOf(remainder);
                    this.ownSteppedTo = reached;
                }
            } else if (WAY_ANGRY < 5) {
                this.own2 = List.of();
            }

            if (!counts && this.thinking != null) {
                this.thinking.drop();
                this.thinking = null;
            }

            this.waitOwn = counts;
            this.rejoinAt = -1;
            this.stopDigging();
            this.detourGo = false;
            this.detourTail = List.of();
            this.shiftNOnPrepMove = true;
            this.fromRuns2++;
            this.route = new Route(away.moves(), false, away.visited(), false, 0);
            this.next = Route.NONE;
            this.waitStockWith = -1;
            this.step = 0;
            this.stuck = 0;
            this.traced = 0;
            this.closest = Double.MAX_VALUE;
            this.fruitless = 0;
            this.nearestTick = now2;
            this.running = true;
            this.applyDefaultSpeed();
            McFriend.LOGGER
                .info(
                    this.label() + "Ходок: злой в {} бл — отбегаю в {} ({} ходов; отбег сосчитан за {} мс в тике, клеток {}), {}",
                    new Object[]{
                        String.format(Locale.ROOT, "%.0f", toMe),
                        this.route.target(this.route.size() - 1).toShortString(),
                        this.route.size(),
                        String.format(Locale.ROOT, "%.1f", ms),
                        away.visited(),
                        counts
                            ? "дорога к цели считается дальше — вернусь на неё"
                            : (!this.own2.isEmpty() ? "потом на свою дорогу" : "дорогу к цели считаю оттуда")
                    }
                );
            if (!counts) {
                if (this.own2.isEmpty() || !this.returnName()) {
                    this.begin(true, "от злого", false, true);
                }
            }
        }
    }

    private boolean returnName() {
        if (!this.own2.isEmpty() && this.goal != null) {
            Danger angry2 = this.angryNearby();
            boolean go2 = !this.route.isEmpty() && this.step < this.route.size();
            BlockPos offFrom = go2 ? this.route.target(this.route.size() - 1) : this.standingCell();
            int whereTo = -1;
            double better = Double.MAX_VALUE;

            for (int i = 0; i < this.own2.size(); i++) {
                BlockPos cell = this.own2.get(i).to();
                if (!angry2.exists() || !(angry2.far(cell) < 20.0)) {
                    double d3 = Math.sqrt(cell.distSqr(offFrom));
                    if (d3 <= better) {
                        better = d3;
                        whereTo = i;
                    }
                }
            }

            if (whereTo < 0) {
                McFriend.LOGGER.info(this.label() + "Ходок: вся своя дорога у злых ({} ходов) — считаю новую", this.own2.size());
                this.own2 = List.of();
                return false;
            }

            BlockPos cell = this.own2.get(whereTo).to();
            McFriend.LOGGER
                .info(
                    this.label() + "Ходок: на свою дорогу — от {} до её хода {} из {} в {} ({} бл)",
                    new Object[]{offFrom.toShortString(), whereTo + 1, this.own2.size(), cell.toShortString(), String.format(Locale.ROOT, "%.0f", better)}
                );
            this.detourTail = List.copyOf(this.own2.subList(whereTo + 1, this.own2.size()));
            this.detourSteppedToWould = this.ownSteppedTo;
            this.detourToOwn = true;
            this.detourGo = true;
            this.detourIn = this.level().getGameTime();
            this.shiftNOnPrepMove = true;
            this.next = Route.NONE;
            if (!go2) {
                this.waitStockWith = this.tickCount;
            }

            this.begin(true, "на свою дорогу", false, true, offFrom, cell);
            return true;
        } else {
            return false;
        }
    }

    protected void fled() {
    }

    private void instinct() {
        if (++this.heatAge >= 4) {
            this.heatAge = 0;
            this.heat = Heat.of(this.level());
        }

        if (this.fleeing) {
            if (!this.route.isEmpty()) {
                return;
            }

            if (this.thinking != null) {
                this.thinking.drop();
                this.thinking = null;
            }

            this.calm();
        }

        int here = this.heat.body(this.blockPosition());
        boolean going = !this.route.isEmpty() || this.thinking != null;
        if (this.isInLava() || here == 0) {
            this.flee(this.isInLava() ? "в лаве" : "огонь в самой клетке");
        } else if (this.onPrepDanger()) {
            this.retreatOffFromBlock("у опасного блока");
        } else if (!going && here < 3) {
            this.flee("огонь ближе трёх клеток");
        } else if (going || !this.water()) {
            if (!going || !this.flooded()) {
                if (this.goal != null && !this.route.isEmpty() && this.level().getGameTime() - this.heatReplanAt >= 20L) {
                    BlockPos hot = this.aheadHot();
                    if (hot != null
                        && this.heatReplanCell != null
                        && hot.distSqr(this.heatReplanCell) <= 4.0
                        && this.level().getGameTime() - this.heatReplanAt < 200L) {
                        if (!this.heatSameSaid) {
                            this.heatSameSaid = true;
                            McFriend.LOGGER.info(this.label() + "Ходок: у огня {} обхода нет — иду той же дорогой", hot.toShortString());
                        }
                    } else if (hot != null) {
                        this.heatReplanAt = this.level().getGameTime();
                        this.heatReplanCell = hot.immutable();
                        this.heatSameSaid = false;
                        goAroundFire++;
                        McFriend.LOGGER.info(this.label() + "Ходок: на пути огонь у {} — ищу дорогу в обход", hot.toShortString());
                        this.replan();
                    }
                }
            }
        }
    }

    private boolean onPrepDanger() {
        AABB body = this.getBoundingBox().deflate(1.0E-4);

        for (BlockPos cell : BlockPos.betweenClosed(
            BlockPos.containing(body.minX, body.minY, body.minZ), BlockPos.containing(body.maxX, body.maxY, body.maxZ)
        )) {
            if (Terrain.painIn(this.level(), cell)) {
                return true;
            }
        }

        return this.onGround() && Terrain.painUnder(this.level(), this.getOnPos());
    }

    private boolean retreatOffFromBlock(String why) {
        Hazard danger = Escape.danger(this.level());
        if (this.flee(Escape.find(this.level(), this.blockPosition(), this.body(), danger, 2), why)) {
            return true;
        }

        BlockPos here = this.blockPosition();
        if (!Terrain.painStands(this.level(), here) && Terrain.standable(this.level(), here, this.body().height())) {
            Vec3 center = Vec3.atBottomCenterOf(here);
            if (Math.hypot(this.getX() - center.x, this.getZ() - center.z) > 0.08) {
                this.getNavigation().stop();
                this.getMoveControl().setWantedPosition(center.x, center.y, center.z, 1.0);
                return true;
            }
        }

        return false;
    }

    private BlockPos aheadHot() {
        int last = Math.min(this.route.size(), this.step + 6);

        for (int i = this.step; i < last; i++) {
            BlockPos cell = this.route.target(i);
            if (this.heat.body(cell) <= 1) {
                return cell;
            }
        }

        return null;
    }

    private boolean water() {
        if (this.isInWater()) {
            if (this.swimAlongDoes()) {
                return false;
            }

            long now2 = this.level().getGameTime();
            if (now2 < this.shoreSearchIn) {
                return false;
            }

            Hazard wet = Flood.wet(this.level());
            final Danger angry2 = this.angryNearby();
            Hazard simplyWater = wet;
            if (angry2.exists()) {
                final Hazard water = wet;
                wet = new Hazard() {
                    @Override
                    public int body(BlockPos feet) {
                        return water.body(feet) >= 1 && angry2.far(feet) >= 8.0 ? 1 : 0;
                    }

                    @Override
                    public double toll(BlockPos feet, double walkCost) {
                        return water.toll(feet, walkCost) + angry2.toll(feet, walkCost);
                    }
                };
            }

            Snapshot snapshot = Snapshot.around(this.level(), this.blockPosition(), 42);
            Set<Router.Leap> cannot = Moves.WATER_REPAIRS ? this.banned() : Set.of();
            Route shore = Escape.find(snapshot, this.blockPosition(), this.body(), wet, 1, 40, 6000, cannot);
            if (shore.moves().isEmpty() && angry2.exists()) {
                shore = Escape.find(snapshot, this.blockPosition(), this.body(), simplyWater, 1, 40, 6000, cannot);
            }

            boolean stepAway = this.flee(shore, "в воде — выбираюсь на сушу");
            if (!stepAway) {
                this.shoreSearchIn = now2 + 20L;
            }

            return stepAway;
        } else {
            this.refreshFlood();
            return this.flood.flowing() && this.flood.body(this.blockPosition()) <= 1 ? this.flee(this.flood, 3, "рядом разливается вода") : false;
        }
    }

    private boolean flooded() {
        this.refreshFlood();
        return this.flood.flowing() && this.flood.body(this.blockPosition()) <= 1 && this.flee(this.flood, 3, "на пути разливается вода");
    }

    private void refreshFlood() {
        if (++this.floodAge >= 4 && this.level() instanceof ServerLevel server) {
            this.floodAge = 0;
            this.flood = Flood.around(server, this.blockPosition());
        }
    }

    private void flee(String why) {
        this.flee(this.heat, 5, why);
    }

    private boolean flee(Hazard hazard, int enough, String why) {
        return this.flee(Escape.find(this.level(), this.blockPosition(), this.body(), hazard, enough), why);
    }

    private boolean flee(Route escape, String why) {
        if (escape.moves().isEmpty()) {
            if (this.level().getGameTime() - this.nowhereAt >= 40L) {
                this.nowhereAt = this.level().getGameTime();
                McFriend.LOGGER.info(this.label() + "Ходок: ОПАСНО — {}, а отойти некуда", why);
            }

            return false;
        } else {
            if (this.goal != null && this.orderedBy != null) {
                this.resumeGoal = this.goal;
                this.resumeOwner = this.orderedBy;
            }

            if (this.thinking != null) {
                this.thinking.drop();
                this.thinking = null;
            }

            this.leaping = false;
            this.stopDigging();
            this.rejoinAt = -1;
            this.fleeing = true;
            this.goal = escape.moves().get(escape.moves().size() - 1).to();
            this.route = escape;
            this.next = Route.NONE;
            this.step = 0;
            this.stuck = 0;
            this.running = true;
            this.applyDefaultSpeed();
            this.fled();
            McFriend.LOGGER
                .info(this.label() + "Ходок: ОПАСНО — {}, отхожу в {} ({} ходов)", new Object[]{why, this.goal.toShortString(), escape.moves().size()});
            return true;
        }
    }

    private BlockPos cooler(BlockPos destination) {
        Heat around = Heat.of(this.level());
        if (around.body(destination) < 3) {
            Route aside = Escape.find(this.level(), destination, this.body(), around);
            if (!aside.moves().isEmpty()) {
                return aside.moves().get(aside.moves().size() - 1).to();
            }
        }

        if (Terrain.painStands(this.level(), destination)) {
            Route aside = Escape.find(this.level(), destination, this.body(), Escape.danger(this.level()), 2);
            if (!aside.moves().isEmpty()) {
                return aside.moves().get(aside.moves().size() - 1).to();
            }
        }

        return destination;
    }

    private void calm() {
        this.fleeing = false;
        BlockPos goal = this.resumeGoal;
        UUID owner = this.resumeOwner;
        this.resumeGoal = null;
        this.resumeOwner = null;
        this.stop();
        if (goal != null) {
            Player who = owner == null ? null : this.level().getPlayerByUUID(owner);
            McFriend.LOGGER.info(this.label() + "Ходок: продолжаю путь к {}", goal.toShortString());
            this.sendTo(goal, who);
        }
    }

    private double maxLeap() {
        Moves.Body body = this.body();
        return Math.max(1.0 / body.walkCost(), Moves.airSpeed(body));
    }

    private boolean mustBrake(double ux, double uz) {
        if (this.step + 1 >= this.route.size()) {
            return true;
        }

        Move next = this.route.move(this.step + 1);
        double nx = next.to().getX() - next.from().getX();
        double nz = next.to().getZ() - next.from().getZ();
        double len = Math.sqrt(nx * nx + nz * nz);
        return len < 1.0E-4 ? true : nx / len * ux + nz / len * uz < 0.7;
    }

    private void crash(Move move) {
        this.tally.crashed++;
        AABB box = this.getBoundingBox().inflate(0.02, 0.0, 0.02);
        List<BlockPos> touched = new ArrayList<>(2);

        for (BlockPos cell : BlockPos.betweenClosed(BlockPos.containing(box.minX, box.minY, box.minZ), BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
            BlockState state = this.level().getBlockState(cell);
            VoxelShape shape = state.getCollisionShape(this.level(), cell);
            if (!shape.isEmpty()) {
                for (AABB part : shape.toAabbs()) {
                    if (part.move(cell).intersects(box)) {
                        touched.add(cell.immutable());
                        break;
                    }
                }
            }
        }

        List<BlockPos> paid = new ArrayList<>(6);
        Moves.broken(this.level(), move.from(), move.to(), this.getBbHeight(), this.getBbWidth(), move.kind(), paid);
        BlockPos guilty = null;
        boolean known = false;

        for (BlockPos cell : touched) {
            if (paid.contains(cell)) {
                guilty = cell;
                known = true;
                break;
            }

            if (guilty == null) {
                guilty = cell;
            }
        }

        Vec3 from = Vec3.atBottomCenterOf(move.from());
        double offX = this.getX() - from.x;
        double offZ = this.getZ() - from.z;
        double along = offX * this.leapX + offZ * this.leapZ;
        double side = -offX * this.leapZ + offZ * this.leapX;
        double takeoff = Terrain.footHeight(this.level(), move.from());
        double landing = Terrain.footHeight(this.level(), move.to());
        double flat = Math.sqrt(from.distanceToSqr(Vec3.atBottomCenterOf(move.to())));
        double air = move.kind() == Move.Kind.DROP ? Moves.fallTicks(takeoff - landing) : Moves.jumpTicks(landing - takeoff);
        double planned = air <= 0.0 ? 0.0 : flat / air;
        String why;
        if (guilty == null) {
            why = "коробка ни во что не упирается — упёрся кто-то другой, не блок";
        } else if (known) {
            why = "план ЗНАЛ про эту клетку и заплатил за снос, а руки её не сломали";
        } else if (this.getY() < takeoff - 0.01) {
            why = String.format("дуга ушла ниже пола отрыва на %.2f — коридор туда не смотрит", takeoff - this.getY());
        } else if (Math.abs(side) > this.getBbWidth() / 2.0) {
            why = String.format("снесло вбок на %.2f, а коридор щупал полосу шириной %.2f", Math.abs(side), this.getBbWidth());
        } else {
            why = "ни одна из известных причин не подходит";
        }

        McFriend.LOGGER
            .info(
                this.label() + "Ходок: УДАР на тике {} | ход {} {} -> {}",
                new Object[]{this.airTicks, move.kind(), move.from().toShortString(), move.to().toShortString()}
            );
        McFriend.LOGGER.info("   задел:      {}", touched.isEmpty() ? "ничего" : touched.toString());
        if (guilty != null) {
            McFriend.LOGGER
                .info("   это:        {} | в коридоре: {}", this.level().getBlockState(guilty).getBlock().getName().getString(), known ? "ДА" : "нет");
        }

        McFriend.LOGGER
            .info(
                "   где он:     {} | вбок {} | прошёл {} из {}",
                new Object[]{
                    String.format("%.2f, %.2f, %.2f", this.getX(), this.getY(), this.getZ()),
                    String.format("%+.2f", side),
                    String.format("%.2f", along),
                    String.format("%.2f", flat)
                }
            );
        McFriend.LOGGER
            .info(
                "   высота:     ноги {} | пол отрыва {} | пол посадки {}",
                new Object[]{String.format("%.2f", this.getY()), String.format("%.2f", takeoff), String.format("%.2f", landing)}
            );
        McFriend.LOGGER.info("   скорость:   оторвался {} | план закладывал {}", String.format("%.3f", this.launchSpeed), String.format("%.3f", planned));
        McFriend.LOGGER.info("   ВЫВОД:      {}", why);
    }

    private void afloat(Move move) {
        if (this.reached(this.route.target(this.step))) {
            this.step++;
            this.stuck = 0;
            if (this.step >= this.route.size()) {
                this.arrived();
            }
        } else if (this.getY() < Math.min(Terrain.footHeight(this.level(), move.from()) - 0.5, move.from().getY() - 0.05)) {
            McFriend.LOGGER.info(this.label() + "Ходок: сорвался в воду с {} перед прыжком, пересчитываю", move.from().toShortString());
            this.blame(move, "сорвался в воду перед прыжком");
            this.carryOn("сорвался в воду перед прыжком");
        } else if (move.kind() == Move.Kind.DROP) {
            this.drive(move);
        } else {
            if (++this.stuck > 40) {
                McFriend.LOGGER.info(this.label() + "Ходок: из воды не прыгнуть на {}, пересчитываю", move.to().toShortString());
                this.blame(move, "прыжок из воды");
                this.carryOn("прыжок из воды");
            }
        }
    }

    private void leap(Move move) {
        this.feetOrderedTick = this.tickCount;
        Vec3 landing = Vec3.atBottomCenterOf(move.to());
        double dx = landing.x - this.getX();
        double dz = landing.z - this.getZ();
        double flat = Math.sqrt(dx * dx + dz * dz);
        if (!this.leaping) {
            if (!this.onGround()) {
                if (this.isInWater() || this.isInLava()) {
                    this.afloat(move);
                }
            } else if (move.kind() == Move.Kind.DROP && this.reached(this.route.target(this.step))) {
                this.step++;
                this.stuck = 0;
                if (this.step >= this.route.size()) {
                    this.arrived();
                }
            } else {
                Vec3 from = Vec3.atBottomCenterOf(move.from());
                double takeoffFloor = Math.min(Terrain.footHeight(this.level(), move.from()) - 0.5, move.from().getY() - 0.05);
                if (this.getY() < takeoffFloor) {
                    McFriend.LOGGER.info(this.label() + "Ходок: сорвался с {} перед прыжком, пересчитываю", move.from().toShortString());
                    this.blame(move, "сорвался с кромки перед прыжком");
                    this.carryOn("сорвался с кромки перед прыжком");
                } else {
                    double lineX = landing.x - from.x;
                    double lineZ = landing.z - from.z;
                    double lineLen = Math.sqrt(lineX * lineX + lineZ * lineZ);
                    double ux = lineLen < 1.0E-4 ? 0.0 : lineX / lineLen;
                    double uz = lineLen < 1.0E-4 ? 0.0 : lineZ / lineLen;
                    double offX = this.getX() - from.x;
                    double offZ = this.getZ() - from.z;
                    double along = offX * ux + offZ * uz;
                    double side = -offX * uz + offZ * ux;
                    double edge = Terrain.footingReach(this.level(), move.from(), ux, uz) + this.getBbWidth() / 2.0 - 0.1 - this.maxLeap();
                    edge = Math.max(0.0, edge);
                    double rise = Terrain.footHeight(this.level(), move.to()) - this.getY();
                    boolean sliding = move.kind() == Move.Kind.DROP;
                    double air = Math.ceil(sliding ? Moves.fallTicks(-rise) : Moves.jumpTicks(rise));
                    double ceiling = sliding ? 1.0 / this.body().walkCost() : this.maxLeap();
                    boolean enough = flat <= air * ceiling * 0.9;
                    boolean crooked = Math.abs(side) > 0.15;
                    if ((crooked || !enough) && along < edge) {
                        double aimX = from.x + ux * edge;
                        double aimZ = from.z + uz * edge;
                        this.getMoveControl().setWantedPosition(aimX, from.y, aimZ, 1.0);
                        Vec3 edgeTrim = new Vec3(aimX, from.y + this.getEyeHeight(), aimZ);
                        Vec3 eyeNow = this.getEyePosition();
                        if (edgeTrim.distanceTo(eyeNow) < 3.0) {
                            edgeTrim = new Vec3(eyeNow.x + ux * 3.0, edgeTrim.y, eyeNow.z + uz * 3.0);
                        }

                        if (!this.lookEye(edgeTrim, false)) {
                            this.getLookControl().setLookAt(edgeTrim.x, edgeTrim.y, edgeTrim.z);
                        }

                        this.trace("К КРОМКЕ до неё " + String.format("%.2f", edge - along), flat);
                    } else {
                        double need = flat / air;
                        double have = this.getDeltaMovement().horizontalDistance();
                        double landRoom = Math.max(0.0, Terrain.footingReach(this.level(), move.to(), ux, uz) + this.getBbWidth() / 2.0 - 0.1);
                        double roomy = (flat + landRoom) / air;
                        double speed = flat < 1.0E-4 ? 0.0 : Mth.clamp(Math.min(Math.max(need, have), roomy), 0.15, ceiling);
                        float yaw = (float)(Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
                        this.setYRot(yaw);
                        this.setYBodyRot(yaw);
                        if (!this.lookEye(this.getEyePosition().add(Vec3.directionFromRotation(0.0F, yaw).scale(4.0)), false)) {
                            this.yHeadRot = yaw;
                        }

                        this.setDeltaMovement(
                            flat < 1.0E-4 ? 0.0 : dx / flat * speed, sliding ? this.getDeltaMovement().y : 0.42, flat < 1.0E-4 ? 0.0 : dz / flat * speed
                        );
                        this.hasImpulse = true;
                        this.leaping = true;
                        this.airTicks = 0;
                        this.leftGround = false;
                        this.crashed = false;
                        this.launchSpeed = speed;
                        if (sliding) {
                            this.tally.descents++;
                        } else {
                            this.tally.jump++;
                        }

                        this.braking = this.mustBrake(ux, uz);
                        this.leapX = flat < 1.0E-4 ? 0.0 : dx / flat;
                        this.leapZ = flat < 1.0E-4 ? 0.0 : dz / flat;
                        this.trace("ОТРЫВ", flat);
                        McFriend.LOGGER
                            .info(
                                "Ходок: ОТРЫВ {} -> {} | мимо середины {} | вбок {} | лететь {} | скорость {} | полёт {} тиков (было бы 11,0) | тормоз={}",
                                new Object[]{
                                    move.from().toShortString(),
                                    move.to().toShortString(),
                                    String.format("%+.3f", along),
                                    String.format("%+.3f", side),
                                    String.format("%.2f", flat),
                                    String.format("%.3f", speed),
                                    String.format("%.1f", air),
                                    this.braking
                                }
                            );
                    }
                }
            }
        } else {
            this.airTicks++;
            this.trace("полёт", flat);
            if (!this.onGround()) {
                this.leftGround = true;
            }

            if ((this.onGround() || this.isInWater()) && this.airTicks > 2 && this.leftGround) {
                this.leaping = false;
                this.crashed = false;
                if (flat < 0.75) {
                    this.step++;
                    this.stuck = 0;
                    if (this.step >= this.route.size()) {
                        this.arrived();
                    }
                } else {
                    this.tally.miss++;
                    McFriend.LOGGER.info(this.label() + "Ходок: промахнулся мимо {}, не долетел {} бл", move.to().toShortString(), String.format("%.1f", flat));
                    this.missed = move;
                    this.blame(move, "промахнулся мимо посадки");
                    if (!this.rejoin()) {
                        this.carryOn("промахнулся мимо посадки");
                    }
                }
            } else if (this.airTicks > 40) {
                this.tally.stuck++;
                this.leaping = false;
                McFriend.LOGGER.info(this.label() + "Ходок: завис в воздухе, пересчитываю");
                this.carryOn("завис в воздухе");
            } else if (this.horizontalCollision && !this.crashed) {
                this.crashed = true;
                this.crash(move);
            } else if (!this.crashed) {
                double ahead = dx * this.leapX + dz * this.leapZ;
                if (ahead > 1.0E-4) {
                    double speed = this.braking ? Math.min(this.launchSpeed, ahead / 2.0) : this.launchSpeed;
                    Vec3 velocity = this.getDeltaMovement();
                    this.setDeltaMovement(this.leapX * speed, velocity.y, this.leapZ * speed);
                }
            }
        }
    }

    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide) {
            McFriend.LOGGER
                .info(
                    this.label() + "Ходок: УРОН {} от «{}» | здоровье {} -> {} | стоял {} | ход {} из {} | в прыжке={}",
                    new Object[]{
                        String.format("%.1f", amount),
                        source.getMsgId(),
                        String.format("%.1f", this.getHealth()),
                        String.format("%.1f", Math.max(0.0F, this.getHealth() - amount)),
                        this.blockPosition().toShortString(),
                        this.step,
                        this.route.size(),
                        this.leaping
                    }
                );
        }

        boolean painful = super.hurt(source, amount);
        if (painful && !this.level().isClientSide && this.isAlive() && !this.isSleeping() && !this.withoutConsciousness() && damageOffFromBlock(source)) {
            boolean need = !this.fleeing || this.route.isEmpty();
            if (!need && this.goal != null) {
                Hazard danger = Escape.danger(this.level());
                need = danger.body(this.goal) < 2 && danger.body(this.blockPosition()) < 2;
            }

            if (need && (!afterEffect(source) || this.onPrepDanger())) {
                this.retreatOffFromBlock("урон от блока «" + source.getMsgId() + "»");
            }
        }

        return painful;
    }

    private static boolean damageOffFromBlock(DamageSource source) {
        return source.is(DamageTypes.CACTUS)
            || source.is(DamageTypes.SWEET_BERRY_BUSH)
            || source.is(DamageTypes.HOT_FLOOR)
            || source.is(DamageTypes.IN_FIRE)
            || source.is(DamageTypes.CAMPFIRE)
            || source.is(DamageTypes.LAVA)
            || source.is(DamageTypes.STALAGMITE)
            || source.is(DamageTypes.FREEZE)
            || source.is(DamageTypes.WITHER) && source.getEntity() == null && source.getDirectEntity() == null;
    }

    private static boolean afterEffect(DamageSource source) {
        return source.is(DamageTypes.WITHER) || source.is(DamageTypes.FREEZE);
    }

    protected boolean hasWaterDoor() {
        return false;
    }

    private boolean rested() {
        Level level = this.level();
        if (this.bubble != null) {
            boolean whole = level.getBlockState(this.bubble).getBlock() instanceof DoorBlock;
            if (whole && this.getAirSupply() < this.getMaxAirSupply()) {
                if (this.isEyeInFluid(FluidTags.WATER)) {
                    if (++this.bubbleWet > 20) {
                        McFriend.LOGGER
                            .info(
                                this.label() + "Ходок: в пузыре {} голова в воде (воздуха {}) — пузырь не вышел, решаю заново",
                                this.bubble.toShortString(),
                                this.getAirSupply()
                            );
                        this.bubble = null;
                        this.bubbleWet = 0;
                        return false;
                    }
                } else {
                    this.bubbleWet = 0;
                }

                this.hold();
                return true;
            } else {
                McFriend.LOGGER.info(this.label() + "Ходок: {} в {} — иду дальше", whole ? "отдышался" : "пузыря нет", this.bubble.toShortString());
                this.bubble = null;
                this.bubbleWet = 0;
                this.carryOn("отдышался");
                return false;
            }
        } else {
            if (!this.hasWaterDoor()) {
                return false;
            }

            if (this.toFull) {
                if (this.getAirSupply() >= this.getMaxAirSupply() || this.onGround() && !this.isInWater()) {
                    this.toFull = false;
                    McFriend.LOGGER.info(this.label() + "Ходок: отдышался наверху ({} из {}) — снова в путь", this.getAirSupply(), this.getMaxAirSupply());
                    if (this.goal != null) {
                        this.carryOn("отдышался наверху");
                    }

                    return false;
                }

                if (!this.springyUp()) {
                    this.up();
                    return true;
                }
            }

            if (!this.isEyeInFluid(FluidTags.WATER)) {
                this.dive = false;
                return false;
            }

            int air = this.getAirSupply();
            BlockPos at = this.blockPosition();
            int bottom = this.toBottom(at);
            boolean FEW = air < this.getMaxAirSupply() / 3;
            if (!this.dive) {
                int move = this.moveToBreather();
                int alongPath = move < 0 ? 1000000 : move * 10 + 30;
                if (bottom == 0) {
                    boolean ahead = this.step < this.route.size();
                    if (!FEW && (!ahead || alongPath <= air || air >= this.getMaxAirSupply() - 20)) {
                        return false;
                    }

                    return this.bubbleThere(at, air);
                }

                if (alongPath <= air) {
                    return false;
                }
            }

            int surface = level.getGameTime() < this.upCloses ? -1 : this.toSurface(at);
            int down = bottom < 0 ? 1000000 : this.airOnPrep(bottom, 0.19);
            int up = surface < 0 ? 1000000 : this.airOnPrep(surface, 0.15);
            boolean mayDown = down < 1000000 && down <= air + (this.dive ? 30 : 0);
            boolean mayUp = up <= air;
            boolean towardBottom = this.routeDeeper(at) ? mayDown || !mayUp && down < 1000000 && down <= up : down < up && (mayDown || !mayUp);
            int must = towardBottom ? down : up;
            boolean timeTo = this.dive || FEW || must < 1000000 && air <= must + 20;
            if (!timeTo) {
                return false;
            }

            if (bottom == 0) {
                return this.bubbleThere(at, air);
            }

            if (towardBottom) {
                if (!this.dive) {
                    McFriend.LOGGER
                        .info(
                            this.label() + "Ходок: воздуха {} из {}, до дна {} бл — {}, иду ко дну за пузырём",
                            new Object[]{air, this.getMaxAirSupply(), bottom, mayDown ? "успею" : "не успеть никуда, ко дну ближе"}
                        );
                    this.dive = true;
                }

                this.towardMiddle();
                Vec3 v = this.getDeltaMovement();
                this.setDeltaMovement(v.x, Math.min(v.y, 0.0), v.z);
                this.goDownInWater();
                return true;
            } else {
                McFriend.LOGGER
                    .info(
                        this.label() + "Ходок: воздуха {} из {}, до дна {}, до поверхности {} — {}, наверх и дышать до полного",
                        new Object[]{
                            air,
                            this.getMaxAirSupply(),
                            bottom < 0 ? "не найти" : bottom + " бл",
                            surface < 0 ? "не выплыть" : surface + " бл",
                            mayUp ? "ко дну не успею" : "не успеть никуда, наверх ближе"
                        }
                    );
                this.dive = false;
                this.toFull = true;
                this.surfacedY = this.getY();
                this.surfacedTick = 0;
                this.up();
                return true;
            }
        }
    }

    private int airOnPrep(int block, double behindTick) {
        return (int)Math.ceil(block / behindTick) + 30;
    }

    private int moveToBreather() {
        int last = Math.min(this.route.size(), this.step + 40);

        for (int i = this.step; i < last; i++) {
            if (this.breather(this.route.move(i))) {
                return i - this.step + 1;
            }
        }

        return -1;
    }

    private boolean routeDeeper(BlockPos at) {
        if (!this.route.isEmpty() && this.step < this.route.size()) {
            int last = Math.min(this.route.size(), this.step + 40);

            for (int i = this.step; i < last; i++) {
                Move move = this.route.move(i);
                if (move.to().getY() < at.getY()) {
                    return true;
                }

                if (this.breather(move)) {
                    return false;
                }
            }

            return false;
        } else {
            return this.goal != null && this.goal.getY() < at.getY();
        }
    }

    private boolean breather(Move move) {
        Level level = this.level();
        BlockPos head = move.to().above();

        boolean work = switch (move.kind()) {
            case DIG, BRIDGE, PILLAR, DRY_SHAFT, DOOR -> true;
            default -> false;
        };
        return work
            || this.doorBecame(move.to())
            || level.getFluidState(head).isEmpty() && level.getBlockState(head).getCollisionShape(level, head).isEmpty();
    }

    private boolean bubbleThere(BlockPos at, int air) {
        if (this.getEyeY() > at.getY() + 1.9) {
            this.towardMiddle();
            Vec3 v = this.getDeltaMovement();
            this.setDeltaMovement(v.x, Math.min(v.y, 0.0), v.z);
            this.goDownInWater();
            return true;
        } else if (this.door(at)) {
            McFriend.LOGGER.info(this.label() + "Ходок: воздуха {} из {} — дверь-пузырь в {}", new Object[]{air, this.getMaxAirSupply(), at.toShortString()});
            this.dive = false;
            this.bubble = at;
            this.hold();
            return true;
        } else {
            this.towardMiddle();
            return true;
        }
    }

    private boolean springyUp() {
        if (!this.isEyeInFluid(FluidTags.WATER) || this.getY() > this.surfacedY + 0.3) {
            this.surfacedY = this.getY();
            this.surfacedTick = 0;
            return false;
        }

        if (++this.surfacedTick <= 20) {
            return false;
        }

        McFriend.LOGGER
            .info(
                this.label() + "Ходок: всплываю, а выше не поднимаюсь ({}, воздуха {}) — наверх тут не выплыть, ищу дно",
                this.blockPosition().toShortString(),
                this.getAirSupply()
            );
        this.upCloses = this.level().getGameTime() + 200L;
        this.toFull = false;
        this.surfacedTick = 0;
        return true;
    }

    private int toBottom(BlockPos at) {
        Level level = this.level();

        for (int d = 0; d <= 64; d++) {
            BlockPos cell = at.below(d);
            if (this.doorBecame(cell)) {
                return d;
            }

            if (level.getFluidState(cell).isEmpty() && !level.getBlockState(cell).canBeReplaced()) {
                return -1;
            }
        }

        return -1;
    }

    private int toSurface(BlockPos at) {
        Level level = this.level();

        for (int n = 0; n < 64; n++) {
            BlockPos cell = at.above(1 + n);
            if (level.getFluidState(cell).isEmpty()) {
                return level.getBlockState(cell).getCollisionShape(level, cell).isEmpty() ? n : -1;
            }
        }

        return -1;
    }

    private void towardMiddle() {
        BlockPos at = this.blockPosition();
        this.getNavigation().stop();
        this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 1.0);
        Vec3 v = this.getDeltaMovement();
        this.setDeltaMovement(
            Mth.clamp((at.getX() + 0.5 - this.getX()) * 0.5, -0.1, 0.1), v.y, Mth.clamp((at.getZ() + 0.5 - this.getZ()) * 0.5, -0.1, 0.1)
        );
    }

    private void up() {
        this.towardMiddle();
        this.getJumpControl().jump();
    }

    private void onPrepSmelter() {
        if (this.isInWater() && this.getFluidHeight(FluidTags.WATER) > this.getFluidJumpThreshold()) {
            this.getJumpControl().jump();
        }
    }

    private void hold() {
        this.getNavigation().stop();
        this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 1.0);
        Vec3 v = this.getDeltaMovement();
        this.setDeltaMovement(0.0, Math.min(v.y, 0.0), 0.0);
    }

    private boolean doorBecame(BlockPos at) {
        Level level = this.level();
        BlockPos below = at.below();
        return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)
            && (level.getBlockState(at).canBeReplaced() || !level.getFluidState(at).isEmpty())
            && (level.getBlockState(at.above()).canBeReplaced() || !level.getFluidState(at.above()).isEmpty());
    }

    private boolean door(BlockPos at) {
        Level level = this.level();
        List<AABB> exit = this.exitFromCell(at);

        for (int strictly = 1; strictly >= 0; strictly--) {
            for (Direction side : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                BlockState lower = (BlockState)((BlockState)((BlockState)Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, side))
                        .setValue(DoorBlock.OPEN, true))
                    .setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER);
                if (!this.shutterGrazes(lower, at, List.of(this.getBoundingBox().deflate(0.01))) && (strictly != 1 || !this.shutterGrazes(lower, at, exit))) {
                    level.setBlock(at, lower, 3);
                    level.setBlock(at.above(), (BlockState)lower.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), 3);
                    this.ownDoor.addLast(at.immutable());

                    while (this.ownDoor.size() > 16) {
                        this.ownDoor.removeFirst();
                    }

                    this.swing(InteractionHand.MAIN_HAND);
                    level.playSound(null, at, lower.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
                    return true;
                }
            }
        }

        return false;
    }

    private List<AABB> exitFromCell(BlockPos at) {
        int dx = 0;
        int dz = 0;

        for (int i = this.step; i < Math.min(this.route.size(), this.step + 4) && dx == 0 && dz == 0; i++) {
            BlockPos to = this.route.move(i).to();
            dx = Integer.signum(to.getX() - at.getX());
            dz = Integer.signum(to.getZ() - at.getZ());
        }

        if (dx == 0 && dz == 0 && this.goal != null) {
            dx = Integer.signum(this.goal.getX() - at.getX());
            dz = Integer.signum(this.goal.getZ() - at.getZ());
        }

        return this.stripeExit(at, dx, dz);
    }

    private List<AABB> stripeExit(BlockPos at, int dx, int dz) {
        List<AABB> zones2 = new ArrayList<>();
        double x = at.getX();
        double y = at.getY();
        double z = at.getZ();
        double floor2 = this.getBbWidth() / 2.0;
        if (dx != 0) {
            zones2.add(new AABB(dx < 0 ? x : x + 1.0 - floor2, y, z + 0.5 - floor2, dx < 0 ? x + floor2 : x + 1.0, y + 2.0, z + 0.5 + floor2));
        }

        if (dz != 0) {
            zones2.add(new AABB(x + 0.5 - floor2, y, dz < 0 ? z : z + 1.0 - floor2, x + 0.5 + floor2, y + 2.0, dz < 0 ? z + floor2 : z + 1.0));
        }

        return zones2;
    }

    private boolean shutterGrazes(BlockState lower, BlockPos at, List<AABB> boxes) {
        for (AABB shutter : lower.getCollisionShape(this.level(), at).move(at.getX(), at.getY(), at.getZ()).toAabbs()) {
            AABB top = shutter.move(0.0, 1.0, 0.0);

            for (AABB toward : boxes) {
                if (shutter.intersects(toward) || top.intersects(toward)) {
                    return true;
                }
            }
        }

        return false;
    }

    private void shutterWithRoad(Move move) {
        Level level = this.level();
        BlockPos at = this.blockPosition();
        BlockState there = level.getBlockState(at);
        if (there.is(Blocks.OAK_DOOR)) {
            BlockPos lowerWhere = there.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER ? at.below() : at;
            BlockState lower = level.getBlockState(lowerWhere);
            if (lower.is(Blocks.OAK_DOOR) && this.ownDoor.contains(lowerWhere)) {
                int dx = Integer.signum(move.to().getX() - at.getX());
                int dz = Integer.signum(move.to().getZ() - at.getZ());
                if (dx != 0 || dz != 0) {
                    List<AABB> exit = this.stripeExit(lowerWhere, dx, dz);
                    if (this.shutterGrazes(lower, lowerWhere, exit)) {
                        List<AABB> body = List.of(this.getBoundingBox().deflate(0.01));

                        for (Direction side : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                            BlockState other = (BlockState)lower.setValue(DoorBlock.FACING, side);
                            if (!this.shutterGrazes(other, lowerWhere, exit) && !this.shutterGrazes(other, lowerWhere, body)) {
                                level.setBlock(lowerWhere, other, 3);
                                level.setBlock(lowerWhere.above(), (BlockState)other.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), 3);
                                McFriend.LOGGER
                                    .info(
                                        this.label() + "Ходок: створка двери в {} на дороге ({} {}) — повернул дверь",
                                        new Object[]{lowerWhere.toShortString(), move.kind(), move.to().toShortString()}
                                    );
                                return;
                            }
                        }
                    }
                }
            }
        }
    }

    private boolean dryShaft(Move move) {
        BlockPos at = move.from();
        Level level = this.level();
        if (!at.equals(this.mineWhere)) {
            this.mineWhere = at;
            this.mineStep = 0;
            this.minePause = 0;
        }

        if (this.mineStep == 0) {
            if (level.getBlockState(at).isAir() && level.getBlockState(at.above()).isAir()) {
                this.mineStep = 3;
                return false;
            } else {
                Vec3 middle = Vec3.atBottomCenterOf(at);
                if (!this.doorBecame(at)) {
                    McFriend.LOGGER.info(this.label() + "Ходок: сухая шахта в {} — двери не на что встать, пересчитываю", at.toShortString());
                    this.carryOn("сухая шахта: двери не на что встать");
                    return true;
                } else if (!this.door(at)) {
                    this.getMoveControl().setWantedPosition(middle.x, this.getY(), middle.z, 0.5);
                    return true;
                } else {
                    McFriend.LOGGER.info(this.label() + "Ходок: сухая шахта в {} — дверь-пузырь, обкладываю землёй", at.toShortString());
                    this.mineStep = 1;
                    this.minePause = 0;
                    this.hold();
                    return true;
                }
            }
        } else if (this.mineStep == 1) {
            this.hold();
            if (++this.minePause < Settings.get().layPause()) {
                return true;
            }

            this.minePause = 0;
            List<BlockPos> wall2 = Moves.shaftWalls(level, at);
            if (!wall2.isEmpty()) {
                BlockPos wall = wall2.get(0);
                BlockState ground = Blocks.DIRT.defaultBlockState();
                level.setBlock(wall, ground, 3);
                this.swing(InteractionHand.MAIN_HAND);
                level.playSound(null, wall, ground.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0F, 0.8F);
                if (!this.lookEye(Vec3.atCenterOf(wall), true)) {
                    this.getLookControl().setLookAt(Vec3.atCenterOf(wall));
                }

                return true;
            } else {
                level.removeBlock(at, false);
                if (level.getBlockState(at.above()).getBlock() instanceof DoorBlock) {
                    level.removeBlock(at.above(), false);
                }

                this.mineStep = 2;
                return true;
            }
        } else {
            if (this.mineStep == 2) {
                if (!level.getFluidState(at).isEmpty() || !level.getFluidState(at.above()).isEmpty()) {
                    McFriend.LOGGER.info(this.label() + "Ходок: сухая шахта в {} — натекло, ещё раз", at.toShortString());
                    this.mineStep = 0;
                    return true;
                }

                McFriend.LOGGER.info(this.label() + "Ходок: сухая шахта в {} — сухо, копаю дно", at.toShortString());
                this.mineStep = 3;
            }

            return false;
        }
    }

    private void report() {
        if (++this.sinceReport >= 10 && this.level() instanceof ServerLevel server) {
            this.sinceReport = 0;
            RouteReport var5 = new RouteReport(
                this.getId(), this.route.positions(), kinds(this.route), this.step, this.goal, 0, this.searchMillis, this.searchCells
            );

            for (ServerPlayer player : server.players()) {
                if (player.distanceToSqr(this) < 4096.0) {
                    Platform.get().sendToPlayer(player, var5);
                }
            }
        }
    }

    private static List<Integer> kinds(Route route) {
        List<Integer> out = new ArrayList<>(route.size());

        for (Move move : route.moves()) {
            out.add(move.kind().ordinal());
        }

        return out;
    }

    public enum Mode {
        FULL("полный"),
        DIRECTION("по направлению");

        private final String name;

        Mode(String name) {
            this.name = name;
        }

        public String label() {
            return this.name;
        }
    }

    private record LeapFailure(int times, long until) {
    }

    public static final class Tally {
        public int jump;
        public int descents;
        public int miss;
        public int crashed;
        public int stuck;
        public final Map<String, Integer> recount = new TreeMap<>();
    }
}
