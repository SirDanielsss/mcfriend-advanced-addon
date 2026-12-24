/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;
import net.donila.friend.shim.ItemOwner;
import net.minecraft.item.PickaxeItem;
import net.donila.friend.platform.Platform;
import net.minecraft.text.LiteralText;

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
import java.util.concurrent.Executor;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.debug.RouteReport;
import net.donila.friend.debug.TickMeter;
import net.donila.friend.diary.Where;
import net.donila.friend.drop.Drops;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.Hop;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.entity.Steering;
import net.donila.friend.entity.BoryaSack;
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
import net.donila.friend.talk.PlayerLanguage;
import net.donila.friend.move.Surface;
import net.donila.friend.move.Terrain;
import net.donila.friend.move.Thinker;
import net.donila.friend.move.Tools;
import net.donila.friend.task.Pickaxe;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.AbstractButtonBlock;
import net.minecraft.block.CobwebBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.LeverBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.SweetBerryBushBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.control.MoveControl;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.donila.friend.net.CustomPayload;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.FluidTags;
import net.minecraft.tag.ItemTags;
import net.minecraft.tag.Tag;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.property.Property;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

public class WalkerEntity
extends PathAwareEntity {
    private static final double SPEED_FACTOR = 2.158;
    public static final double SPRINT_FACTOR = 1.3;
    public static final double RUN_SPEED = 0.3606;
    public static final double DEFAULT_SPEED = 0.27738461538461534;
    public static final double WALK_SPEED = 0.3163;
    private boolean running;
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
    private int faultTick = -1000;
    private BlockPos opened;
    private boolean closesBehindSelf;
    private boolean doorDoes;
    private BlockPos toPress;
    private int turning;
    private static final int TURN_TICKS = 6;
    private double closest;
    private int fruitless;
    private int sinceSearch;
    /** Вес позы «хвост прижат»: 0 — стойка, 1 — сон или плавание. В сохранения не пишется. */
    private float tailTuck;
    private float prevTailTuck;
    private static final double SUNK = 0.3;
    private static final float TILT_EASE = 0.25f;
    public static boolean tracing;
    private int traced;
    private BlockPos digging;
    private double digProgress;
    private int sinceSwing;
    private final List<BlockPos> breaking = new ArrayList<BlockPos>(4);
    private int sinceReport;
    public static final double STEP_HEIGHT = 0.6;
    private final SimpleInventory bag = this instanceof BoryaEntity ? new BoryaSack() : new SimpleInventory(27);
    private static final int BAG_SLOTS = 27;
    private boolean held;
    private Mode mode = Mode.FULL;
    private boolean towardGoalsOrder;
    private boolean upTowardGoal;
    private boolean exactly;
    private int feetOrderedTick = Integer.MIN_VALUE;
    private final Tally tally = new Tally();
    private int digDoesIn = -100;
    private static final double RUN_FROM = 10.0;
    private static final double DETOUR_LIMIT = 2.0;
    private long nearestTick;
    private boolean usuallyEmpty;
    protected static final long LONG_NOT_NEAREST = 3600L;
    private boolean usuallyExhausted;
    private boolean startNOffFromFeet;
    private boolean upThen;
    public static volatile boolean AFTER_TRANSFER_GO;
    private BlockPos standInSaid;
    private int delaySearching;
    private int answerNotEarly;
    private int rejoinAt = -1;
    private Move missed;
    private final Map<Router.Leap, LeapFailure> failures = new HashMap<Router.Leap, LeapFailure>();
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
    private Vec3d leavingWhereTo;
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
    public static final Map<UUID, Predicate<Move>> standAWhileOnPrepWall;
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
    public static volatile int WAY_ANGRY;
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
    private final ArrayDeque<BlockPos> ownDoor = new ArrayDeque();
    private BlockPos mineWhere;
    private int mineStep;
    private int minePause;

    public static double ticksPerBlock(double attribute) {
        return attribute < 1.0E-6 ? Double.MAX_VALUE : 1.0 / (2.158 * attribute * attribute);
    }

    public void closesBehindSelf(boolean must) {
        this.closesBehindSelf = must;
    }

    public WalkerEntity(EntityType<? extends WalkerEntity> type, World level) {
        super(type, level);
        this.moveControl = new Steering((MobEntity)this);
        this.jumpControl = new Hop((MobEntity)this);
        this.stepHeight = 0.6f;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return PathAwareEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.27738461538461534);
    }

    // 1.16.5: MobEntity.getMaxHeadRotation() нет — свой лимит поворота головы.
    public int getMaxHeadRotation() {
        return 75;
    }

    // 1.16.5: MobEntity.getMaxLookYawChange()/canHit() нет — свои.
    public int getMaxLookYawChange() {
        return 75;
    }

    public boolean canHit() {
        return this.isAlive();
    }

    protected void initGoals() {
        this.getNavigation().setCanSwim(true);
    }

    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.applyDefaultSpeed();
        this.readBag(nbt);
        if (nbt.contains("Режим")) {
            this.mode = nbt.getBoolean("Режим") ? Mode.DIRECTION : Mode.FULL;
        }
    }

    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        this.writeBag(nbt);
        nbt.putBoolean("Режим", this.mode == Mode.DIRECTION);
    }

    public Inventory bag() {
        return this.bag;
    }

    public int howMany(Item what) {
        int found = this.getMainHandStack().getItem() == what ? this.getMainHandStack().getCount() : 0;
        for (int slot = 0; slot < this.bag.size(); ++slot) {
            ItemStack stack = this.bag.getStack(slot);
            if (!((stack.getItem() == what))) continue;
            found += stack.getCount();
        }
        return found;
    }

    public ItemStack stow(ItemStack stack) {
        return this.bag.addStack(stack);
    }

    private void writeBag(NbtCompound tag) {
        NbtList list = new NbtList();
        for (int slot = 0; slot < this.bag.size(); ++slot) {
            ItemStack stack = this.bag.getStack(slot);
            if (stack.isEmpty()) continue;
            NbtCompound one = new NbtCompound();
            one.putByte("Место", (byte)slot);
            list.add(stack.writeNbt(one));
        }
        tag.put("Мешок", (NbtElement)list);
    }

    private void readBag(NbtCompound tag) {
        this.bag.clear();
        NbtList list = tag.getList("Мешок", 10);
        for (int i = 0; i < list.size(); ++i) {
            NbtCompound one = list.getCompound(i);
            int slot = one.getByte("Место") & 0xFF;
            if (slot >= this.bag.size()) continue;
            this.bag.setStack(slot, ItemStack.fromNbt(one));
        }
    }

    private void openBag(PlayerEntity player) {
        if (!(player instanceof ServerPlayerEntity)) {
            return;
        }
        player.openHandledScreen(new NamedScreenHandlerFactory(){

            public Text getDisplayName() {
                return new LiteralText(PlayerLanguage.tr(player, "Мешок Ходока"));
            }

            public ScreenHandler createMenu(int id, PlayerInventory theirs, PlayerEntity who) {
                return new GenericContainerScreenHandler(ScreenHandlerType.GENERIC_9X3, id, theirs, (Inventory)WalkerEntity.this.bag, 3){

                    public void close(PlayerEntity player) {
                        super.close(player);
                        if (WalkerEntity.this.goal != null) {
                            McFriend.LOGGER.info(WalkerEntity.this.label() + "Ходок: в мешке что-то поменяли — пересчитываю");
                            WalkerEntity.this.replan();
                        }
                    }
                };
            }
        });
    }

    protected boolean quietGo() {
        return false;
    }

    public void applyDefaultSpeed() {
        this.applySpeed(true);
    }

    private void applySpeed(boolean loud) {
        double effective;
        boolean run = this.running && !this.held && !this.quietGo();
        this.setSprinting(run);
        double base = run ? 0.27738461538461534 : 0.3163;
        EntityAttributeInstance attribute = this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        if (attribute == null) {
            return;
        }
        if (Math.abs(attribute.getBaseValue() - base) < 1.0E-6) {
            return;
        }
        double d = effective = run ? 0.3606 : 0.3163;
        if (loud) {
            McFriend.LOGGER.info(this.label() + "Ходок: {} — база {}, действует {}, {} бл/тик, {} тиков на блок", new Object[]{run ? "БЕГОМ" : "ШАГОМ", String.format("%.4f", base), String.format("%.4f", effective), String.format("%.4f", 1.0 / WalkerEntity.ticksPerBlock(effective)), String.format("%.2f", WalkerEntity.ticksPerBlock(effective))});
        }
        attribute.setBaseValue(base);
    }

    private void hold(Move move) {
        Move next = this.step + 1 < this.route.size() ? this.route.move(this.step + 1) : null;
        boolean runUp = WalkerEntity.leaps(move) || WalkerEntity.leaps(next);
        this.hold(!runUp && (WalkerEntity.tricky(move) || WalkerEntity.tricky(next) || this.icy(move) || this.icy(next)));
    }

    private boolean icy(Move move) {
        return move != null && (this.slippery(move.from()) || this.slippery(move.to()));
    }

    private boolean slippery(BlockPos feet) {
        return Terrain.slippery((BlockView)this.getEntityWorld(), feet);
    }

    private void hold(boolean want) {
        if (this.held == want) {
            return;
        }
        this.held = want;
        this.applySpeed(false);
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

    public boolean canImmediatelyDespawn(double distanceSquared) {
        return false;
    }

    public Mode mode() {
        return this.mode;
    }

    public Mode flipMode() {
        Mode mode = this.mode = this.mode == Mode.FULL ? Mode.DIRECTION : Mode.FULL;
        if (this.goal != null) {
            this.replan();
        }
        return this.mode;
    }

    public boolean sendTo(BlockPos destination) {
        return this.sendTo(destination, null);
    }

    public boolean sendTo(BlockPos destination, PlayerEntity owner) {
        if (!this.getEntityWorld().isClient && !this.exactly) {
            destination = Terrain.footing((BlockView)this.getEntityWorld(), destination, this.body().height());
        }
        if (owner == null && !this.getEntityWorld().isClient) {
            destination = this.cooler(destination);
        }
        this.goal = destination;
        this.exitUp = null;
        this.exitNo = false;
        this.upTrip = this.upOrder;
        this.upTowardGoal = this.towardGoalsOrder;
        this.closest = Double.MAX_VALUE;
        this.fruitless = 0;
        this.nearestTick = this.getEntityWorld().getTime();
        this.usuallyEmpty = false;
        this.sinceSearch = 10;
        this.orderedBy = owner == null ? null : owner.getUuid();
        return this.replan();
    }

    /**
     * Надёжный «иди туда»: проверяет цель и состояние перед тем, как считать путь.
     * Возвращает false вместо вылета, если идти сейчас нельзя.
     */
    public boolean WalkTo(BlockPos where) {
        return this.WalkTo(where, null);
    }

    public boolean WalkTo(BlockPos where, PlayerEntity who2) {
        try {
            World world3 = this.getEntityWorld();
            if (where == null || world3 == null || world3.isClient || !this.isAlive() || this.withoutConsciousness()) {
                return false;
            }
            // Цель в незагруженном чанке — частый источник NPE в поиске пути.
            if (!world3.isChunkLoaded(where.getX() >> 4, where.getZ() >> 4)) {
                return false;
            }
            return this.sendTo(where, who2);
        }
        catch (RuntimeException fault) {
            if (this.age - this.faultTick > 200) {
                this.faultTick = this.age;
                McFriend.LOGGER.error("Ходок: WalkTo в {} не удался — сбросил дорогу", where, (Throwable)fault);
            }
            this.stop();
            return false;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public boolean choiceUp() {
        BlockPos there = this.getBlockPos();
        World level = this.getEntityWorld();
        BlockPos top = new BlockPos(there.getX(), level.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, there.getX(), there.getZ()), there.getZ());
        this.upOrder = true;
        try {
            if (!WalkerEntity.underGround(level, there) && !WalkerEntity.choice(level, there)) {
                int edge = Integer.MAX_VALUE;
                for (Direction d : Direction.Type.HORIZONTAL) {
                    BlockPos toward = there.offset(d);
                    edge = Math.min(edge, level.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, toward.getX(), toward.getZ()));
                }
                boolean bl = this.sendToExact(new BlockPos(there.getX(), edge, there.getZ()));
                return bl;
            }
            boolean bl = this.sendTo(top);
            return bl;
        }
        finally {
            this.upOrder = false;
        }
    }

    public boolean choiceUp(BlockPos edge) {
        this.upOrder = true;
        this.towardGoalsOrder = true;
        try {
            boolean bl = this.sendTo(edge);
            return bl;
        }
        finally {
            this.upOrder = false;
            this.towardGoalsOrder = false;
        }
    }

    public boolean reaim(BlockPos destination, boolean exactly) {
        if (this.getEntityWorld().isClient || this.goal == null || this.getsOut2 > 0 || this.fleeing || this.upTrip) {
            return false;
        }
        BlockPos whereTo = exactly ? destination : Terrain.footing((BlockView)this.getEntityWorld(), destination, this.body().height());
        whereTo = this.cooler(whereTo);
        BlockPos there = this.getBlockPos();
        long dx = there.getX() - whereTo.getX();
        long dz = there.getZ() - whereTo.getZ();
        if (this.exitUp != null && dx * dx + dz * dz > 40000L && this.underGround(there)) {
            this.goal = whereTo;
            return true;
        }
        if (this.thinking != null && (this.route.isEmpty() || this.step >= this.route.size())) {
            this.goal = whereTo;
            this.closest = Double.MAX_VALUE;
            this.fruitless = 0;
            this.nearestTick = this.getEntityWorld().getTime();
            return true;
        }
        if (this.route.isEmpty() || this.step >= this.route.size()) {
            return false;
        }
        if (!this.route.reached() && !this.route.exhausted()) {
            this.goal = whereTo;
            this.closest = Double.MAX_VALUE;
            this.fruitless = 0;
            this.nearestTick = this.getEntityWorld().getTime();
            return true;
        }
        this.goal = whereTo;
        this.exitUp = null;
        this.exitNo = false;
        this.closest = Double.MAX_VALUE;
        this.fruitless = 0;
        this.nearestTick = this.getEntityWorld().getTime();
        this.next = Route.NONE;
        int along = this.step + 1;
        this.route = new Route(List.copyOf(this.route.moves().subList(0, Math.min(along, this.route.size()))), false, this.route.visited(), false, this.route.clipped());
        McFriend.LOGGER.info(this.label() + "Ходок: перецелился на ходу — {}, доделываю ход {} из {}, новую дорогу считаю от {}", new Object[]{whereTo.toShortString(), this.step + 1, this.route.size(), this.route.target(this.route.size() - 1).toShortString()});
        this.begin(this.runsNow(), "перецелился", false, true);
        return true;
    }

    public boolean sendToExact(BlockPos destination) {
        this.exactly = true;
        try {
            boolean bl = this.sendTo(destination, null);
            return bl;
        }
        finally {
            this.exactly = false;
        }
    }

    public void move(float AHEAD, float aside, double speed) {
        MoveControl moveControl = this.moveControl;
        if (moveControl instanceof Steering) {
            Steering rudder = (Steering)moveControl;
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
        return this.feetOrderedTick >= this.age - 1;
    }

    protected void roadNo(BlockPos whereTo) {
    }

    public Tally tally() {
        return this.tally;
    }

    public boolean digNow() {
        return !this.breaking.isEmpty() || this.age - this.digDoesIn <= 1;
    }

    public void digDoes() {
        this.digDoesIn = this.age;
    }

    public boolean putsNow() {
        return this.laying;
    }

    public int getStep() {
        return this.step;
    }

    public static Moves.Body defaultBody() {
        return WalkerEntity.defaultBody(false);
    }

    public static Moves.Body defaultBody(boolean run) {
        double attribute = run ? 0.3606 : 0.3163;
        EntityDimensions size = ModEntities.WALKER.getDimensions();
        Moves.Body body = new Moves.Body(WalkerEntity.ticksPerBlock(attribute), 0.6, size.height, false, size.width, run ? 1.1385 : 0.818).honestly();
        return run ? body.hopping() : body;
    }

    public Moves.Body body(boolean run) {
        return this.body(run ? 0.3606 : 0.3163, run);
    }

    private Moves.Body body(double attribute, boolean run) {
        Moves.Body body = new Moves.Body(WalkerEntity.ticksPerBlock(attribute), this.stepHeight, this.getHeight(), true, this.getWidth(), run ? 1.1385 : 0.818).honestly().digging(this.digs()).laying(this.bricks());
        return run ? body.hopping() : body;
    }

    private Moves.Laying bricks() {
        if (!this.spreadAtAll()) {
            return Moves.Laying.NO;
        }
        ItemStack found = this.brick();
        if (found.isEmpty()) {
            return Moves.Laying.NO;
        }
        return new Moves.Laying(true, found, ((BlockItem)found.getItem()).getBlock().getDefaultState(), this.brick2(found));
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
        if (this.brick(this.getMainHandStack())) {
            return this.getMainHandStack();
        }
        SimpleInventory object = this.bag;
        if (object instanceof BoryaSack) {
            BoryaEntity borya;
            BoryaSack sack = (BoryaSack)object;
            WalkerEntity walkerEntity = this;
            if (!(walkerEntity instanceof BoryaEntity) || !(borya = (BoryaEntity)walkerEntity).ordered()) {
                sack.completeBlock();
                for (int slot : BoryaSack.BLOCK) {
                    if (!this.brick(this.bag.getStack(slot))) continue;
                    return this.bag.getStack(slot);
                }
                return ItemStack.EMPTY;
            }
        }
        for (int slot = 0; slot < this.bag.size(); ++slot) {
            ItemStack stack = this.bag.getStack(slot);
            if (!this.brick(stack)) continue;
            return stack;
        }
        return ItemStack.EMPTY;
    }

    private Moves.Digging digs() {
        double efficiency = Breaking.mining((LivingEntity)this);
        ItemStack hand = this.getMainHandStack();
        return new Moves.Digging(true, hand, efficiency, Breaking.haste((LivingEntity)this), Tools.of(hand, (Inventory)this.bag, efficiency, s -> !this.notAlongStrength((ItemStack)s)));
    }

    private boolean notAlongStrength(ItemStack s) {
        WalkerEntity walkerEntity = this;
        if (!(walkerEntity instanceof BoryaEntity)) {
            return false;
        }
        BoryaEntity borya = (BoryaEntity)walkerEntity;
        return BoryaSack.shovelNotAlongStrength(s) || FormerOwnerPickaxe.hid(s) || s.getItem() instanceof PickaxeItem && (!BoryaSack.alongStrength(s) || !FormerOwnerPickaxe.she(s) && Pickaxe.masterNInDoes(borya));
    }

    private void takeBestFor(BlockState state) {
        double efficiency = Breaking.mining((LivingEntity)this);
        ItemStack held = this.getMainHandStack();
        boolean heldBanned = this.notAlongStrength(held);
        double cheapest = Breaking.perHardness(state, heldBanned ? ItemStack.EMPTY : held, efficiency, 1.0, true);
        boolean mines2 = Breaking.withMines(state, heldBanned ? ItemStack.EMPTY : held);
        int take = -1;
        for (int slot = 0; slot < this.bag.size(); ++slot) {
            ItemStack stack = this.bag.getStack(slot);
            if (stack.isEmpty() || this.notAlongStrength(stack)) continue;
            double price = Breaking.perHardness(state, stack, efficiency, 1.0, true);
            boolean withMines = Breaking.withMines(state, stack);
            if (!Breaking.bestForMines(withMines, price, mines2, cheapest)) continue;
            cheapest = price;
            take = slot;
            mines2 = withMines;
        }
        if (take < 0) {
            if (heldBanned) {
                this.setStackInHand(Hand.MAIN_HAND, this.bag.addStack(held));
            }
            return;
        }
        ItemStack tool = this.bag.getStack(take);
        this.bag.setStack(take, held);
        this.setStackInHand(Hand.MAIN_HAND, tool);
        this.setEquipmentDropChance(EquipmentSlot.MAINHAND, 2.0f);
        McFriend.LOGGER.info(this.label() + "Ходок: беру {} под {}", tool.getName().getString(), state.getBlock().getName().getString());
    }

    protected void dropEquipment(DamageSource source, int lootingMultiplier, boolean causedByPlayer) {
        super.dropEquipment(source, lootingMultiplier, causedByPlayer);
        for (int slot = 0; slot < this.bag.size(); ++slot) {
            ItemStack stack = this.bag.getStack(slot);
            if (stack.isEmpty()) continue;
            this.dropStack(stack);
        }
        this.bag.clear();
    }

    private void pickUp(BlockPos cell) {
        if (this instanceof BoryaEntity && ((BoryaEntity) this).hasBagOverflow()) return;
        Drops.gather((LivingEntity)this, new Box(cell).expand(0.5), this::stow, lying -> !(ItemOwner.of(lying) instanceof PlayerEntity));
    }

    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        ItemStack now;
        if (this.getEntityWorld().isClient) {
            return ActionResult.SUCCESS;
        }
        if (player.isSneaking()) {
            this.openBag(player);
            return ActionResult.SUCCESS;
        }
        ItemStack offered = player.getStackInHand(hand);
        ItemStack held = this.getMainHandStack();
        if (offered.isEmpty() && held.isEmpty()) {
            return ActionResult.PASS;
        }
        this.setStackInHand(Hand.MAIN_HAND, offered.isEmpty() ? ItemStack.EMPTY : offered.split(1));
        this.setEquipmentDropChance(EquipmentSlot.MAINHAND, 2.0f);
        if (!held.isEmpty()) {
            player.inventory.offerOrDrop(player.getEntityWorld(), held);
        }
        now = this.getMainHandStack();
        String took = now.isEmpty() ? PlayerLanguage.tr(player, "ничего") : now.getName().getString();
        player.sendMessage((Text)new LiteralText(String.format(Locale.ROOT, PlayerLanguage.tr(player, "[Ходок взял: %s]"), took)), true);
        if (!now.isEmpty()) {
            this.given(player, now);
        }
        if (this.goal != null) {
            this.replan();
        }
        return ActionResult.SUCCESS;
    }

    protected void given(PlayerEntity who, ItemStack what) {
    }

    public Moves.Body body() {
        return this.body(this.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED), this.isSprinting());
    }

    public static boolean runsFrom(double straight) {
        return straight > 10.0;
    }

    protected boolean runsNow() {
        return WalkerEntity.runsFrom(this.away());
    }

    protected boolean tryHarder(String why) {
        return false;
    }

    protected boolean afterLast() {
        return false;
    }

    protected boolean longAgoNotNearest() {
        return this.getEntityWorld().getTime() - this.nearestTick > 3600L;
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
        if (!this.running || this.goal == null || this.fleeing || this.leaping || this.laying || !this.breaking.isEmpty() || !this.isOnGround() || this.rejoinAt >= 0) {
            return;
        }
        McFriend.LOGGER.info(this.label() + "Ходок: НА ШАГ — {}", why);
        this.begin(false, why, false);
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
        // Маршрут мог быть сброшен (stop/застрял) — тогда брать последний ход не откуда.
        BlockPos from = keep && this.route != null && !this.route.isEmpty() ? this.route.target(this.route.size() - 1) : this.standingCell();
        this.begin(run, why, trial, keep, from);
    }

    private BlockPos cellSupport() {
        Box box = this.getBoundingBox();
        double growth = this.body().height();
        int y = MathHelper.floor((double)(this.getY() + 0.01));
        BlockPos best = null;
        double nearest = Double.MAX_VALUE;
        for (int x = MathHelper.floor((double)(box.minX + 0.001)); x <= MathHelper.floor((double)(box.maxX - 0.001)); ++x) {
            for (int z = MathHelper.floor((double)(box.minZ + 0.001)); z <= MathHelper.floor((double)(box.maxZ - 0.001)); ++z) {
                for (int dy = 0; dy >= -1; --dy) {
                    double dz;
                    double dx;
                    BlockPos cell = new BlockPos(x, y + dy, z);
                    if (!Terrain.standable((BlockView)this.getEntityWorld(), cell, growth) || Math.abs(Terrain.footHeight((BlockView)this.getEntityWorld(), cell) - this.getY()) > 0.05 || !((dx = (double)x + 0.5 - this.getX()) * dx + (dz = (double)z + 0.5 - this.getZ()) * dz < nearest)) continue;
                    nearest = dx * dx + dz * dz;
                    best = cell;
                }
            }
        }
        return best;
    }

    private BlockPos standingCell() {
        if (this.startNOffFromFeet) {
            this.startNOffFromFeet = false;
            return this.getBlockPos();
        }
        return this.whereStands();
    }

    public BlockPos whereStands() {
        BlockPos support;
        BlockPos feet = this.getBlockPos();
        double height = this.body().height();
        if (!Terrain.standable((BlockView)this.getEntityWorld(), feet, height) && Terrain.standable((BlockView)this.getEntityWorld(), feet.up(), height)) {
            return feet.up();
        }
        if (this.isOnGround() && !this.isTouchingWater() && !Terrain.standable((BlockView)this.getEntityWorld(), feet, height) && (support = this.cellSupport()) != null) {
            return support;
        }
        return feet;
    }

    private void begin(boolean run, String why, boolean trial, boolean keep, BlockPos from) {
        BlockPos target = this.standIn(this.goal);
        if (!keep && target != this.goal && from.equals(target)) {
            McFriend.LOGGER.info(this.label() + "Ходок: в клетке цели {} не встать, стою у края в {} — дошёл", this.goal.toShortString(), target.toShortString());
            this.stop();
            return;
        }
        if (!this.withBeganOutward(from)) {
            return;
        }
        this.begin(run, why, trial, keep, from, this.exitUp != null ? this.exitUp : target);
    }

    private boolean withBeganOutward(BlockPos from) {
        long dz;
        ServerWorld server;
        block12: {
            block11: {
                World world = this.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block11;
                server = (ServerWorld)world;
                if (this.goal != null) break block12;
            }
            return true;
        }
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
        if (dx * dx + (dz = (long)(from.getZ() - this.goal.getZ())) * dz <= 40000L && !this.upTrip || !this.underGround(from)) {
            return true;
        }
        BlockPos whereToWent = this.goal;
        if (this.upWithoutPickaxe(from)) {
            if (AFTER_TRANSFER_GO && this.goal == null) {
                this.goal = whereToWent;
            }
            this.upThen = true;
            return false;
        }
        if (this.exitSearch) {
            return false;
        }
        Surface.Exit close = Surface.near(server, from);
        if (close != null) {
            this.onPrepExit(close, from);
            return true;
        }
        this.exitSearch = true;
        BlockPos goals2 = this.goal;
        McFriend.LOGGER.info(this.label() + "Ходок: под землёй, цель далеко — ищу выход наверх по карте мира");
        Surface.farLater(server, from).thenAcceptAsync(far -> {
            this.exitSearch = false;
            if (this.goal == null || !this.goal.equals(goals2)) {
                return;
            }
            if (far == null) {
                McFriend.LOGGER.info(this.label() + "Ходок: выхода наверх нет и по карте — иду к цели как есть");
                this.exitNo = true;
            } else {
                this.onPrepExit((Surface.Exit)far, this.getBlockPos());
            }
            this.replan();
        }, (Executor)server.getServer());
        return false;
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
        McFriend.LOGGER.info(this.label() + "Ходок: под землёй ({}), цель {} далеко — сперва наружу: {}, {}", new Object[]{from.toShortString(), this.goal.toShortString(), exit.how(), exit.feet().toShortString()});
    }

    private boolean underGround(BlockPos feet) {
        return WalkerEntity.underGround(this.getEntityWorld(), feet);
    }

    public static boolean choice(World level, BlockPos feet) {
        return !WalkerEntity.underGround(level, feet) && !WalkerEntity.inWell(level, feet);
    }

    static boolean inWell(World level, BlockPos feet) {
        if (level.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, feet.getX(), feet.getZ()) > feet.getY() + 2) {
            return false;
        }
        for (Direction d : Direction.Type.HORIZONTAL) {
            boolean higher;
            BlockPos toward = feet.offset(d);
            boolean bl = higher = WalkerEntity.empty(level, toward.up()) && WalkerEntity.empty(level, toward.up(2));
            if ((!WalkerEntity.empty(level, toward) || !WalkerEntity.empty(level, toward.up()) || WalkerEntity.underGround(level, toward)) && (!higher || WalkerEntity.underGround(level, toward.up()))) continue;
            return false;
        }
        return true;
    }

    private static boolean empty(World level, BlockPos cell) {
        BlockState block = level.getBlockState(cell);
        return block.getBlock().isIn(BlockTags.LEAVES) || !block.getMaterial().blocksMovement() && block.getFluidState().isEmpty();
    }

    public static boolean underGround(World level, BlockPos feet) {
        int top = level.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, feet.getX(), feet.getZ());
        for (int y = feet.getY() + 2; y < top; ++y) {
            ServerWorld world3;
            BlockState above = level.getBlockState(new BlockPos(feet.getX(), y, feet.getZ()));
            if (!Terrain.natural(above) || above.getBlock().isIn(BlockTags.LEAVES)) continue;
            return !(level instanceof ServerWorld) || y < Where.terrain(world3 = (ServerWorld)level, feet.getX(), feet.getZ(), Heightmap.Type.OCEAN_FLOOR_WG);
        }
        return false;
    }

    private BlockPos standIn(BlockPos goal) {
        boolean flooded;
        if (goal == null || !this.getEntityWorld().canSetBlock(goal)) {
            return goal;
        }
        Moves.Body body = this.body();
        if (Terrain.standable((BlockView)this.getEntityWorld(), goal, body.height())) {
            return goal;
        }
        boolean bl = flooded = !this.getEntityWorld().getFluidState(goal).isEmpty() || !this.getEntityWorld().getFluidState(goal.up()).isEmpty();
        if (!flooded && !this.walledOff(goal, body)) {
            return goal;
        }
        BlockPos best = null;
        double bestGap = Double.MAX_VALUE;
        boolean bestSafe = false;
        for (BlockPos cell : BlockPos.iterate((BlockPos)goal.add(-2, -3, -2), (BlockPos)goal.add(2, 2, 2))) {
            if (!Terrain.standable((BlockView)this.getEntityWorld(), cell, body.height()) || body.fearsWater() && Terrain.wet((BlockView)this.getEntityWorld(), cell)) continue;
            boolean safe = !Terrain.byThorns((BlockView)this.getEntityWorld(), cell);
            double gap = cell.getSquaredDistance((Vec3i)goal);
            if (best != null && (!safe || bestSafe) && (safe != bestSafe || !(gap < bestGap) && (gap != bestGap || cell.getY() >= best.getY()))) continue;
            best = cell.toImmutable();
            bestGap = gap;
            bestSafe = safe;
        }
        if (best == null) {
            return goal;
        }
        if (!best.equals(this.standInSaid)) {
            this.standInSaid = best;
            McFriend.LOGGER.info(this.label() + "Ходок: в клетке цели {} не встать — иду к ближайшей рядом, {}", goal.toShortString(), best.toShortString());
        }
        return best;
    }

    private boolean walledOff(BlockPos goal, Moves.Body body) {
        Moves.Digging digs = body.digging();
        for (BlockPos cell : new BlockPos[]{goal, goal.up()}) {
            BlockState state = this.getEntityWorld().getBlockState(cell);
            if (state.getCollisionShape((BlockView)this.getEntityWorld(), cell).isEmpty() || digs.allowed() && Breaking.breakable((BlockView)this.getEntityWorld(), cell, state) && digs.lets(cell, state)) continue;
            return true;
        }
        return false;
    }

    private void begin(boolean run, String why, boolean trial, boolean keep, BlockPos from, BlockPos where) {
        double cap;
        boolean aiming;
        if (this.running != run) {
            this.running = run;
            this.applyDefaultSpeed();
        }
        if (this.thinking != null) {
            this.thinking.drop();
        }
        boolean shortName = !trial && !keep && this.mode == Mode.FULL && where != null && this.shortFirst(from, where);
        boolean bl = aiming = (this.mode == Mode.DIRECTION || shortName) && !trial;
        cap = aiming ? (keep ? 2000.0 : 300.0) : 0.0;
        if (shortName) {
            McFriend.LOGGER.info(this.label() + "Ходок: цель далеко ({} бл), не у дома — первый кусок коротко, остальное на бегу", String.format("%.0f", Math.sqrt(from.getSquaredDistance((Vec3i)where))));
        }
        long snapped = System.nanoTime();
        HashSet<BlockPos> gone = new HashSet<BlockPos>();
        HashSet<BlockPos> put = new HashSet<BlockPos>();
        HashSet<BlockPos> dry = new HashSet<BlockPos>();
        if (keep) {
            this.unfinished(gone, put, dry);
        }
        this.thinking = Thinker.start(this.getEntityWorld(), from, where, this.body(), cap, aiming, this.stickyCells(), this.banned(), gone, put, dry);
        this.answerNotEarly = this.age + this.delaySearching;
        TickMeter.searched((double)(System.nanoTime() - snapped) / 1000000.0);
        this.thinkingRun = run;
        this.thinkingWhy = shortName ? why + ", первый кусок коротко" : why;
        this.thinkingTrial = trial;
        this.thinkingKeep = keep;
        this.thinkingFrom = from;
        this.thinkingGoal = this.goal;
        if (keep) {
            return;
        }
        this.route = Route.NONE;
        this.next = Route.NONE;
        this.waitStockWith = -1;
        this.step = 0;
        this.stuck = 0;
        this.sinceSearch = 0;
        this.shiftNRoadReset();
        this.traced = 0;
    }

    private void ponder() {
        if (this.thinking == null || !this.thinking.ready() || this.age < this.answerNotEarly) {
            return;
        }
        this.take();
    }

    public void delaySearching(int tick2) {
        this.delaySearching = Math.max(0, tick2);
    }

    private boolean rejoin() {
        if (this.thinking != null || this.route.isEmpty()) {
            return false;
        }
        BlockPos here = this.getBlockPos();
        int best = -1;
        double closest = Double.MAX_VALUE;
        for (int i = this.step; i < this.route.size(); ++i) {
            double away = Math.sqrt(this.route.target(i).getSquaredDistance((Vec3i)here));
            if (!(away < closest)) continue;
            closest = away;
            best = i;
        }
        if (best < 0 || closest > 8.0) {
            return false;
        }
        Set<Router.Leap> ban = this.banned();
        if (!ban.isEmpty()) {
            for (int i = best + 1; i < this.route.size(); ++i) {
                if (!ban.contains(new Router.Leap(this.route.move(i).from(), this.route.move(i).to()))) continue;
                return false;
            }
        }
        if (closest < 0.5) {
            int resume = best + 1;
            if (resume < this.route.size() && this.missed != null && this.route.move(resume).from().equals(this.missed.from()) && this.route.move(resume).to().equals(this.missed.to())) {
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
        }
        McFriend.LOGGER.info(this.label() + "Ходок: сорвался — возвращаюсь на маршрут, до хода {} из {} ({} бл)", new Object[]{best, this.route.size(), String.format("%.1f", closest)});
        this.rejoinAt = best;
        this.begin(this.running, "возврат на маршрут", false, true, here, this.route.target(best));
        return true;
    }

    private void blame(Move move, String why) {
        int times;
        if (move == null) {
            return;
        }
        Router.Leap leap = new Router.Leap(move.from(), move.to());
        long now = this.getEntityWorld().getTime();
        LeapFailure was = this.failures.get(leap);
        int n = times = was == null ? 1 : was.times() + 1;
        if (times < 3) {
            this.failures.put(leap, new LeapFailure(times, 0L));
            return;
        }
        this.failures.put(leap, new LeapFailure(times, now + 1200L));
        McFriend.LOGGER.info(this.label() + "Ходок: ХОД ЗАПРЕЩЁН на минуту — {} {} -> {} ({}, попыток {})", new Object[]{move.kind(), move.from().toShortString(), move.to().toShortString(), why, times});
    }

    private Set<Router.Leap> banned() {
        if (this.failures.isEmpty()) {
            return Set.of();
        }
        long now = this.getEntityWorld().getTime();
        HashSet<Router.Leap> live = new HashSet<Router.Leap>();
        this.failures.entrySet().removeIf(seen -> {
            LeapFailure tally = (LeapFailure)seen.getValue();
            if (tally.until() > 0L && tally.until() <= now) {
                return true;
            }
            if (tally.until() > now) {
                live.add((Router.Leap)seen.getKey());
            }
            return false;
        });
        return live;
    }

    private Set<BlockPos> stickyCells() {
        if (this.route.isEmpty() || this.step >= this.route.size()) {
            return Set.of();
        }
        HashSet<BlockPos> cells = new HashSet<BlockPos>();
        for (int i = this.step; i < this.route.size(); ++i) {
            cells.add(this.route.target(i));
        }
        return cells;
    }

    private int withCellUnderFeet(Route road) {
        Move move2;
        BlockPos feet = this.getBlockPos();
        if (feet.equals(this.thinkingFrom)) {
            return 0;
        }
        int fromHere = 0;
        for (int i = 0; i < Math.min(road.size(), 8) && ((move2 = road.move(i)).kind() == Move.Kind.WALK || move2.kind() == Move.Kind.DIAGONAL) && move2.breaks().isEmpty(); ++i) {
            BlockPos cell = road.target(i);
            if (cell.getY() != feet.getY() || Math.abs(cell.getX() - feet.getX()) + Math.abs(cell.getZ() - feet.getZ()) > 1) continue;
            fromHere = i;
        }
        if (fromHere > 0) {
            McFriend.LOGGER.info(this.label() + "Ходок: сдвинуло, пока думал — иду с хода {} из {}, а не с начала", fromHere, road.size());
        }
        return fromHere;
    }

    private static Route withoutUnderOneself(Route found) {
        for (int i = 0; i < found.size(); ++i) {
            Move move2 = found.move(i);
            if (move2.kind() != Move.Kind.DIG || !move2.to().equals(move2.from().down())) continue;
            return new Route(List.copyOf(found.moves().subList(0, i)), false, found.visited(), true, found.clipped());
        }
        return found;
    }

    private static Route withoutBuilding(Route found) {
        for (int i = 0; i < found.size(); ++i) {
            if (Moves.placed(found.move(i)) == null) continue;
            return new Route(List.copyOf(found.moves().subList(0, i)), false, found.visited(), true, found.clipped());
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
        ++this.searchesTotal;
        this.searchMillisTotal += spent;
        McFriend.LOGGER.info(this.label() + "Ходок: {} {} ({}) — кусок {}, {} ходов, до цели {} бл, {} | клеток {}, {} мс В СТОРОНЕ, кусков мира {}{}", new Object[]{this.mode == Mode.DIRECTION ? "[направление]" : "[полный]", this.thinkingRun ? "БЕГОМ" : "ШАГОМ", this.thinkingWhy, found.isEmpty() ? "нет" : "до " + found.target(found.size() - 1).toShortString(), found.size(), String.format("%.0f", this.away()), found.why(), found.visited(), String.format("%.0f", spent), chunks, (keep ? " (в запас)" : "") + (edged ? " · упёрся в край мира" : "")});
        if (this.rejoinAt >= 0) {
            int back = this.rejoinAt;
            this.rejoinAt = -1;
            if (found.isEmpty()) {
                McFriend.LOGGER.info(this.label() + "Ходок: вернуться на маршрут не вышло — считаю заново");
                this.carryOn("возврат на маршрут не нашёлся");
                return;
            }
            this.route = found.splice(this.route, back + 1);
            this.step = 0;
            this.stuck = 0;
            this.traced = 0;
            McFriend.LOGGER.info(this.label() + "Ходок: вернулся на маршрут — {} ходов дорожки, всего {}", found.size(), this.route.size());
            return;
        }
        if (!keep && !this.mustReach()) {
            this.usuallyEmpty = found.isEmpty();
            boolean bl = this.usuallyExhausted = !found.reached() && found.exhausted();
        }
        if (!found.isEmpty() && !found.reached() && this.mustReach()) {
            McFriend.LOGGER.info(this.label() + "Ходок: кусок в {} ходов до цели не доводит — в последней попытке такой не беру", found.size());
            found = Route.NONE;
        }
        if (!found.reached() && found.exhausted() && this.body().laying().careful()) {
            found = WalkerEntity.withoutBuilding(found);
        }
        if (!found.reached() && found.exhausted()) {
            found = WalkerEntity.withoutUnderOneself(found);
        }
        if (found.reached() && this.goal != null && this.thinkingGoal != null && !this.thinkingGoal.equals(this.goal) && this.exitUp == null) {
            McFriend.LOGGER.info(this.label() + "Ходок: досчитал к прежней цели {}, а цель уже {} — дойду и пойду дальше", this.thinkingGoal.toShortString(), this.goal.toShortString());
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
        if (keep) {
            if (this.detourGo) {
                this.detourGo = false;
                if (this.detourToOwn && found.reached() && !found.isEmpty()) {
                    ArrayList<Move> inPlace = new ArrayList<Move>(found.moves());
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
            return;
        }
        this.route = found;
        this.step = this.withCellUnderFeet(found);
        this.stuck = 0;
        this.traced = 0;
        if (trial && this.mayRunInstead() && !WalkerEntity.walkFits(this.route, this.away(), this.body())) {
            this.begin(true, "пешком не годится", false);
            return;
        }
        if (this.route.isEmpty()) {
            if (this.tryHarder("дороги нет")) {
                this.begin(this.thinkingRun, "вторая попытка", false);
                return;
            }
            if (this.afterLast()) {
                this.replan();
                return;
            }
            McFriend.LOGGER.info(this.label() + "Ходок: продолжения нет, стою");
            this.tell("Отсюда туда дороги нет");
            this.roadNo(this.goal);
            this.stop();
            return;
        }
        this.tell(this.mode == Mode.DIRECTION ? "Иду в сторону %s" : "Иду в %s", this.goal.toShortString());
    }

    private void tell(String text, Object... args) {
        World world;
        if (this.orderedBy == null || !((world = this.getEntityWorld()) instanceof ServerWorld)) {
            return;
        }
        ServerWorld server = (ServerWorld)world;
        PlayerEntity player = server.getPlayerByUuid(this.orderedBy);
        if (player != null) {
            player.sendMessage((Text)new LiteralText(PlayerLanguage.tr(player, "[ходок] ") + String.format(Locale.ROOT, PlayerLanguage.tr(player, text), args)), true);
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
        return whereTo == null ? 0.0 : Math.sqrt(this.getBlockPos().getSquaredDistance((Vec3i)whereTo));
    }

    private String whoNearby() {
        List<MobEntity> mobs = this.getEntityWorld().getEntitiesByClass(MobEntity.class, this.getBoundingBox().expand(3.0), m -> m != this && m.isAlive());
        if (mobs.isEmpty()) {
            return "никого";
        }
        StringBuilder with = new StringBuilder();
        for (MobEntity m2 : mobs) {
            LivingEntity onPrep = m2.getTarget();
            with.append(with.length() == 0 ? "" : "; ").append(m2.getType().getName().getString()).append(String.format(Locale.ROOT, " %.1f %.1f %.1f (%.1f бл)", m2.getX(), m2.getY(), m2.getZ(), Float.valueOf(m2.distanceTo((Entity)this)))).append((String)(onPrep == null ? ", ни на кого" : ", идёт на " + onPrep.getName().getString()));
        }
        return with.toString();
    }

    private void carryOn(String why) {
        int patience;
        this.tally.recount.merge(why, 1, Integer::sum);
        McFriend.LOGGER.info(this.label() + "Ходок: БРОСАЮ МАРШРУТ — {} | пройдено {} из {}, до цели {} бл", new Object[]{why, this.step, this.route.size(), String.format("%.0f", this.away())});
        McFriend.LOGGER.info(this.label() + "Ходок: рядом — {}", this.whoNearby());
        double now = this.away();
        if (this.next.isEmpty() && this.thinking != null) {
            McFriend.LOGGER.info(this.label() + "Ходок: кусок кончился, продолжение ЕЩЁ СЧИТАЕТСЯ — стою");
        }
        int n = patience = this.mode == Mode.DIRECTION ? 12 : 3;
        if (now < this.closest - 0.5) {
            this.closest = now;
            this.fruitless = 0;
            this.nearestTick = this.getEntityWorld().getTime();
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
        return !this.isOnGround() || this.getVelocity().multiply(1.0, 0.0, 1.0).length() > 0.05;
    }

    private void stockOrSearching(boolean mayWait2) {
        if (this.next.isEmpty() && this.thinking != null && (this.thinkingKeep || this.waitOwn) && WAY_ANGRY >= 3 && this.shiftNOnPrepMove) {
            this.waitStockWith = this.age;
            return;
        }
        if (!this.next.isEmpty()) {
            Route ready = this.next;
            boolean fits = ready.moves().get(0).from().equals(this.getBlockPos());
            if (!fits && mayWait2 && this.stillSlides()) {
                this.waitStockWith = this.age;
                McFriend.LOGGER.info(this.label() + "Ходок: кусок кончился, запас от {}, стою в {} — ещё скольжу, жду, пока встану", ready.moves().get(0).from().toShortString(), this.getBlockPos().toShortString());
                return;
            }
            this.next = Route.NONE;
            McFriend.LOGGER.info(this.label() + "Ходок: кусок кончился, запас {} (запас от {}, стою в {})", new Object[]{fits ? "ГОДЕН — иду дальше" : "не годится, считаю заново", ready.moves().get(0).from().toShortString(), this.getBlockPos().toShortString()});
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

    public void tick() {
        if (this.upThen && !this.getEntityWorld().isClient()) {
            this.upThen = false;
            this.replan();
        }
        super.tick();
        this.swimLook();
        if (this.handSwinging) {
            ++this.handSwingTicks;
            if (this.handSwingTicks >= 6) {
                this.handSwingTicks = 0;
                this.handSwinging = false;
            }
        } else {
            this.handSwingTicks = 0;
        }
        this.handSwingProgress = (float)this.handSwingTicks / 6.0f;
        this.advanceTailTuck();
    }

    public float tailTuck() {
        return this.tailTuck;
    }

    public float prevTailTuck() {
        return this.prevTailTuck;
    }

    /** Кукла окна не тикает: сразу поставить вес по снимку позы. */
    public void snapTailTuck() {
        float target = this.tailTuckTarget();
        this.prevTailTuck = target;
        this.tailTuck = target;
    }

    public void advanceTailTuck() {
        this.prevTailTuck = this.tailTuck;
        float target = this.tailTuckTarget();
        if (this.tailTuck < target) {
            this.tailTuck = Math.min(target, this.tailTuck + 0.2f);
        } else if (this.tailTuck > target) {
            this.tailTuck = Math.max(target, this.tailTuck - 0.2f);
        }
    }

    private float tailTuckTarget() {
        EntityPose pose = this.getPose();
        return pose == EntityPose.SLEEPING || pose == EntityPose.SWIMMING ? 1.0f : 0.0f;
    }

    protected boolean crouch() {
        return false;
    }

    private void swimLook() {
        EntityPose want;
        boolean afloat;
        if (this.getEntityWorld().isClient || this.isSleeping() || this.withoutConsciousness()) {
            return;
        }
        boolean bl = afloat = !this.hasVehicle() && this.deepWater() && this.rows();
        if (afloat != this.isSwimming()) {
            this.setSwimming(afloat);
        }
        want = afloat ? EntityPose.SWIMMING : (this.crouch() ? EntityPose.CROUCHING : EntityPose.STANDING);
        if (this.getPose() != want) {
            this.setPose(want);
        }
        this.swimTilt(afloat);
    }

    private boolean rows() {
        if (!this.route.isEmpty() && this.step < this.route.size() || this.thinking != null || this.getVelocity().multiply(1.0, 0.0, 1.0).lengthSquared() > 9.0E-4) {
            this.rowsTick = this.age;
        }
        return this.age - this.rowsTick <= 20;
    }

    private boolean deepWater() {
        int deep;
        if (!this.isTouchingWater()) {
            return false;
        }
        BlockPos at = this.getBlockPos();
        if (!Terrain.wet((BlockView)this.getEntityWorld(), at)) {
            at = at.down();
        }
        for (deep = 0; deep < 2 && Terrain.wet((BlockView)this.getEntityWorld(), at.down(deep)); ++deep) {
        }
        return deep >= 2;
    }

    private void swimTilt(boolean afloat) {
        if (!afloat) {
            if (this.wasAfloat) {
                this.pitch = 0.0f;
                this.wasAfloat = false;
            }
            return;
        }
        if (!this.wasAfloat) {
            this.swimPitch = 0.0f;
        }
        this.wasAfloat = true;
        float want = 0.0f;
        if (!this.route.isEmpty() && this.step < this.route.size()) {
            want = this.swimWant(this.route.moves().get(this.step));
        }
        this.swimPitch += (want - this.swimPitch) * 0.25f;
        this.pitch = this.swimPitch;
    }

    private float swimWant(Move move) {
        double dx = move.to().getX() - move.from().getX();
        double dy = move.to().getY() - move.from().getY();
        double dz = move.to().getZ() - move.from().getZ();
        double flat = Math.sqrt(dx * dx + dz * dz);
        if (flat < 0.01 && Math.abs(dy) < 0.01) {
            return this.swimPitch;
        }
        return (float)(-Math.toDegrees(Math.atan2(dy, flat)));
    }

    protected void mobTick() {
        try {
            this.mobTickSafe();
        }
        catch (RuntimeException fault) {
            this.faultInMotion(fault);
        }
    }

    private void mobTickSafe() {
        super.mobTick();
        if (this.withoutConsciousness()) {
            this.getNavigation().stop();
            Vec3d v = this.getVelocity();
            this.setVelocity(0.0, v.y, 0.0);
            return;
        }
        ++this.sinceSearch;
        if (this.choice2()) {
            this.report();
            return;
        }
        if (this.rested()) {
            this.report();
            return;
        }
        this.instinct();
        this.threat();
        this.ponder();
        this.walk();
        this.report();
    }

    private void faultInMotion(RuntimeException fault) {
        if (this.age - this.faultTick > 200) {
            this.faultTick = this.age;
            McFriend.LOGGER.error("Ходок: сбой в движении — сбросил дорогу, чтобы не уронить мир", (Throwable)fault);
        }
        this.stop();
    }

    private void walk() {
        this.standsNow = false;
        this.forgetsFarDoor();
        if (this.rejoinAt >= 0) {
            this.onPrepSmelter();
            return;
        }
        if (this.pressUp() || this.leaving() || this.closeUp() || this.thresholdCloses()) {
            return;
        }
        if (this.route.isEmpty() || this.step >= this.route.size()) {
            this.hold(false);
            this.onPrepSmelter();
            if (!(this.waitStockWith < 0 || this.stillSlides() && this.age - this.waitStockWith < 10)) {
                this.waitStockWith = -1;
                this.stockOrSearching(false);
            }
            return;
        }
        Move move = this.route.move(this.step);
        if (!this.leaping && this.isOnGround() && !this.isTouchingWater() && this.getY() < Terrain.footHeight((BlockView)this.getEntityWorld(), move.from()) - 0.5 && this.getY() < Terrain.footHeight((BlockView)this.getEntityWorld(), move.to()) - 0.5) {
            McFriend.LOGGER.info(this.label() + "Ходок: ход {} начинается в {}, а я стою ниже ({}) — пересчитываю от себя", new Object[]{move.kind(), move.from().toShortString(), String.format(Locale.ROOT, "%.2f", this.getY())});
            this.startNOffFromFeet = true;
            this.carryOn("план не там, где тело");
            return;
        }
        if (Moves.WATER_REPAIRS && !this.leaping && this.isTouchingWater() && (move.kind() == Move.Kind.WALK || move.kind() == Move.Kind.DIAGONAL || move.kind() == Move.Kind.ASCEND || move.kind() == Move.Kind.DESCEND) && this.pastMove(move) > 1.3) {
            McFriend.LOGGER.info(this.label() + "Ходок: в воде снесло с хода {} {} -> {} на {} бл — пересчитываю от себя", new Object[]{move.kind(), move.from().toShortString(), move.to().toShortString(), String.format(Locale.ROOT, "%.1f", this.pastMove(move))});
            this.carryOn("снесло с хода в воде");
            return;
        }
        this.hold(move);
        this.shutterWithRoad(move);
        if (!this.leaping && !this.fleeing && !this.angryNearest() && this.standAWhile(move)) {
            if (this.standsTick++ == 0) {
                McFriend.LOGGER.info(this.label() + "Ходок: СТОЮ перед ходом {} {} -> {}", new Object[]{move.kind(), move.from().toShortString(), move.to().toShortString()});
            }
            this.stands2(move);
            return;
        }
        if (this.standsTick > 0) {
            McFriend.LOGGER.info(this.label() + "Ходок: постоял {} тиков, иду дальше", this.standsTick);
            this.standsTick = 0;
        }
        if (move.kind() == Move.Kind.DRY_SHAFT && this.dryShaft(move)) {
            return;
        }
        if (!this.leaping && this.lay(move)) {
            return;
        }
        if (!this.leaping && this.mine(move)) {
            return;
        }
        if (this.leaping || move.kind() == Move.Kind.JUMP || move.kind() == Move.Kind.DROP) {
            this.leap(move);
            return;
        }
        if (this.reached(this.route.target(this.step)) && this.rungDone(move) && (!WalkerEntity.descentOnFoot(move) || this.isOnGround() || this.isTouchingWater() || this.isClimbing() || !this.descentBraking())) {
            ++this.step;
            this.stuck = 0;
            if (this.opened != null && this.route.move(this.step - 1).from().equals(this.opened)) {
                this.closesFrom = this.route.move(this.step - 1).to().toImmutable();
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
    }

    private void open(Move move) {
        int dz;
        int dx = move.to().getX() - move.from().getX();
        if (dx == 0 == ((dz = move.to().getZ() - move.from().getZ()) == 0)) {
            return;
        }
        Direction side = dx != 0 ? (dx > 0 ? Direction.EAST : Direction.WEST) : (dz > 0 ? Direction.SOUTH : Direction.NORTH);
        this.open(move.from(), side);
        this.open(move.to(), side);
    }

    private void open(BlockPos at, Direction side) {
        BlockPos mech;
        if (this.squaredDistanceTo(Vec3d.ofCenter((Vec3i)at)) > 9.0) {
            return;
        }
        BlockState state = this.getEntityWorld().getBlockState(at);
        if ((Terrain.shut(state) || Terrain.shutGate((BlockView)this.getEntityWorld(), at)) && (mech = Terrain.mechPos((BlockView)this.getEntityWorld(), at, this.getBlockPos())) != null && !Terrain.plate(this.getEntityWorld().getBlockState(mech))) {
            this.toPress = mech;
            this.turning = 6;
            return;
        }
        if (Terrain.shutGate((BlockView)this.getEntityWorld(), at)) {
            this.swingHand(Hand.MAIN_HAND);
            this.getEntityWorld().setBlockState(at, (BlockState)state.with((Property)FenceGateBlock.OPEN, (Comparable)Boolean.valueOf(true)), 10);
            this.getEntityWorld().playSound(null, at, SoundEvents.BLOCK_FENCE_GATE_OPEN, SoundCategory.BLOCKS, 1.0f, 1.0f);
            this.opened = at.toImmutable();
            return;
        }
        if (this.closesBehindSelf && this.opened == null && Terrain.openableDoor(state) && !Terrain.shut(state)) {
            this.opened = at.toImmutable();
            return;
        }
        if (!Terrain.openableDoor(state) || !Terrain.shut(state)) {
            return;
        }
        if (!Terrain.doorBars((BlockView)this.getEntityWorld(), at, side, true, this.getWidth()) && !Terrain.doorBars((BlockView)this.getEntityWorld(), at, side, false, this.getWidth())) {
            return;
        }
        this.swingHand(Hand.MAIN_HAND);
        ((DoorBlock)state.getBlock()).setOpen(this.getEntityWorld(), state, at, true);
        this.opened = at.toImmutable();
    }

    private boolean pressUp() {
        if (this.toPress == null || this.turning <= 0) {
            return false;
        }
        if (this.turnTo(this.toPress)) {
            return true;
        }
        BlockState state = this.getEntityWorld().getBlockState(this.toPress);
        this.swingHand(Hand.MAIN_HAND);
        Block block = state.getBlock();
        if (block instanceof AbstractButtonBlock) {
            AbstractButtonBlock button = (AbstractButtonBlock)block;
            button.powerOn(state, this.getEntityWorld(), this.toPress);
            McFriend.LOGGER.info(this.label() + "Ходок: нажал кнопку {}", this.toPress.toShortString());
        } else {
            block = state.getBlock();
            if (block instanceof LeverBlock) {
                LeverBlock lever = (LeverBlock)block;
                this.getEntityWorld().setBlockState(this.toPress, (BlockState)state.cycle(LeverBlock.POWERED), 3);
                McFriend.LOGGER.info(this.label() + "Ходок: дёрнул рычаг {}", this.toPress.toShortString());
            }
        }
        this.toPress = null;
        return true;
    }

    private boolean turnTo(BlockPos cell) {
        this.setVelocity(0.0, this.getVelocity().y, 0.0);
        this.getMoveControl().moveTo(this.getX(), this.getY(), this.getZ(), 1.0);
        this.stuck = 0;
        Vec3d point = Vec3d.ofCenter((Vec3i)cell);
        double dx = point.x - this.getX();
        double dz = point.z - this.getZ();
        double flat = Math.sqrt(dx * dx + dz * dz);
        float target = (float)(MathHelper.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
        float yaw = this.getYaw(0.0f) + MathHelper.wrapDegrees((float)(target - this.getYaw(0.0f))) / (float)this.turning;
        this.yaw = yaw;
        this.setBodyYaw(yaw);
        if (!this.lookEye(point, true)) {
            this.headYaw = yaw;
        }
        double lift = point.y + 0.5 - this.getEyeY();
        this.pitch = (float)(-(MathHelper.atan2((double)lift, (double)flat) * 57.29577951308232));
        --this.turning;
        return this.turning > 0;
    }

    private boolean thresholdCloses() {
        if (this.opened == null || this.closesFrom == null || this.leaping || this.step <= 0 || this.step > this.route.size() || !this.route.move(this.step - 1).from().equals(this.closesFrom)) {
            return false;
        }
        if (this.getBlockPos().equals(this.opened)) {
            this.closesFrom = null;
            return false;
        }
        this.closesFrom = null;
        this.turning = 6;
        return true;
    }

    private void forgetsFarDoor() {
        if (this.opened != null && this.getPos().squaredDistanceTo(Vec3d.ofCenter((Vec3i)this.opened)) > 64.0) {
            this.notCloses(this.opened);
        }
    }

    private void stepAwayOffFromDoor() {
        Vec3d door = Vec3d.ofBottomCenter((Vec3i)this.opened);
        Vec3d nearby = Vec3d.ofBottomCenter((Vec3i)this.closesFrom);
        this.leavingWhereTo = nearby.add(nearby.subtract(door));
        this.leavingTick = 20;
        this.closesFrom = null;
    }

    public void closesDoor2(BlockPos door, BlockPos nearby) {
        this.opened = door.toImmutable();
        this.closesFrom = nearby.toImmutable();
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
        if (door == null || !door.equals(this.opened)) {
            return;
        }
        this.opened = null;
        this.closesFrom = null;
        this.leavingTick = 0;
        this.leavingWhereTo = null;
        this.doorDoes = false;
        if (this.toPress == null) {
            this.turning = 0;
        }
    }

    private boolean leaving() {
        boolean stepAway;
        if (this.leavingTick <= 0) {
            return false;
        }
        boolean bl = stepAway = this.opened == null || this.getPos().subtract(Vec3d.ofBottomCenter((Vec3i)this.opened)).multiply(1.0, 0.0, 1.0).length() >= 1.3;
        if (!stepAway && --this.leavingTick > 0) {
            this.getMoveControl().moveTo(this.leavingWhereTo.x, this.leavingWhereTo.y, this.leavingWhereTo.z, 1.0);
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
        BlockState state = this.getEntityWorld().getBlockState(this.opened);
        if (Terrain.openableDoor(state) && !Terrain.shut(state)) {
            BlockPos second;
            this.swingHand(Hand.MAIN_HAND);
            ((DoorBlock)state.getBlock()).setOpen(this.getEntityWorld(), state, this.opened, false);
            McFriend.LOGGER.info(this.label() + "Ходок: закрыл за собой дверь {}", this.opened.toShortString());
            BlockPos blockPos = second = this.closesBehindSelf || this.doorDoes ? WalkerEntity.second(this.getEntityWorld(), this.opened, state) : null;
            if (second != null) {
                McFriend.LOGGER.info(this.label() + "Ходок: двойная — закрываю и вторую створку {}", second.toShortString());
                this.opened = second;
                this.turning = 6;
                return true;
            }
        } else if (Terrain.openableGate(state) && !Terrain.shutGate((BlockView)this.getEntityWorld(), this.opened)) {
            this.swingHand(Hand.MAIN_HAND);
            this.getEntityWorld().setBlockState(this.opened, (BlockState)state.with((Property)FenceGateBlock.OPEN, (Comparable)Boolean.valueOf(false)), 10);
            this.getEntityWorld().playSound(null, this.opened, SoundEvents.BLOCK_FENCE_GATE_CLOSE, SoundCategory.BLOCKS, 1.0f, 1.0f);
            McFriend.LOGGER.info(this.label() + "Ходок: закрыл за собой калитку {}", this.opened.toShortString());
        }
        this.opened = null;
        this.doorDoes = false;
        if (!this.route.isEmpty() && this.step >= this.route.size()) {
            this.arrived();
        }
        return true;
    }

    private static BlockPos second(World world3, BlockPos door, BlockState thisName) {
        if (!(thisName.getBlock() instanceof DoorBlock)) {
            return null;
        }
        Direction faceSkin = (Direction)thisName.get((Property)DoorBlock.FACING);
        BlockPos lower = thisName.get((Property)DoorBlock.HALF) == DoubleBlockHalf.UPPER ? door.down() : door;
        for (Direction aside : new Direction[]{faceSkin.rotateYClockwise(), faceSkin.rotateYCounterclockwise()}) {
            Box OPENING;
            BlockPos there2 = lower.offset(aside);
            BlockState that = world3.getBlockState(there2);
            if (!Terrain.openableDoor(that) || Terrain.shut(that) || that.get((Property)DoorBlock.FACING) != faceSkin || that.get((Property)DoorBlock.HALF) != DoubleBlockHalf.LOWER || !world3.getEntitiesByClass(MobEntity.class, OPENING = new Box(there2).stretch(0.0, 1.0, 0.0), m -> m.isAlive() && m instanceof Monster).isEmpty()) continue;
            return there2.toImmutable();
        }
        return null;
    }

    private boolean rungDone(Move move) {
        if (move.kind() != Move.Kind.LADDER && move.kind() != Move.Kind.SWIM) {
            return true;
        }
        int dy = move.to().getY() - move.from().getY();
        if (dy > 0) {
            return this.getY() >= (double)move.to().getY() - 0.05;
        }
        if (dy < 0) {
            return this.getY() <= Moves.rungFloor((BlockView)this.getEntityWorld(), move.to()) + 0.05;
        }
        return true;
    }

    private void rungDrive(Move move) {
        double sideZ;
        int dy = move.to().getY() - move.from().getY();
        BlockPos column = dy > 0 ? move.from() : move.to();
        Vec3d axis = Vec3d.ofBottomCenter((Vec3i)column);
        double sideX = move.to().getX() - column.getX();
        double aside = Math.sqrt(sideX * sideX + (sideZ = (double)(move.to().getZ() - column.getZ())) * sideZ);
        if (aside > 1.0E-4) {
            axis = axis.add(sideX / aside * 0.45, 0.0, sideZ / aside * 0.45);
        }
        if (dy > 0) {
            this.getJumpControl().setActive();
        }
        this.getMoveControl().moveTo(this.getX(), this.getY(), this.getZ(), 1.0);
        if (!this.lookEye(new Vec3d(axis.x, this.getY() + (double)this.getStandingEyeHeight(), axis.z), true)) {
            this.getLookControl().lookAt(axis.x, this.getY() + (double)this.getStandingEyeHeight(), axis.z);
        }
        Vec3d speed = this.getVelocity();
        this.setVelocity(MathHelper.clamp((double)(axis.x - this.getX()), (double)-0.1, (double)0.1), speed.y, MathHelper.clamp((double)(axis.z - this.getZ()), (double)-0.1, (double)0.1));
        if (++this.stuck > 120) {
            this.jammed(move);
            this.blame(move, "застрял на ходу");
            this.carryOn("застрял на ходу");
        }
    }

    private boolean reached(BlockPos cell) {
        double dz;
        Vec3d centre = Vec3d.ofBottomCenter((Vec3i)cell);
        double dx = this.getX() - centre.x;
        return dx * dx + (dz = this.getZ() - centre.z) * dz < 0.2025 && Math.abs(this.getY() - centre.y) < 1.0;
    }

    public void label(String which2) {
        this.label = which2 == null || which2.isEmpty() ? "" : "[" + which2 + "] ";
    }

    private String label() {
        return this.label;
    }

    private boolean choice2() {
        int gentlyTo;
        BlockPos onPrepCannot;
        List<BlockPos> hinder = this.inBlock();
        boolean sticks = this.movementMultiplier.lengthSquared() > 1.0E-7;
        BlockPos blockPos = onPrepCannot = hinder.isEmpty() && !sticks ? this.standsOnPrepCannot() : null;
        if (hinder.isEmpty() && !sticks && onPrepCannot == null) {
            if (this.getsOut2 > 0) {
                McFriend.LOGGER.info(this.label() + "Ходок: выбрался за {} тиков, стою в {}", this.getsOut2, this.getBlockPos().toShortString());
                this.getsOut2 = 0;
                this.gently = 0;
                this.exit = null;
                this.stopDigging();
                int n = this.waitsOut = this.goal != null && !this.fleeing ? 0 : -1;
            }
            if (this.waitsOut >= 0) {
                if (this.goal == null || this.fleeing || !this.route.isEmpty() || this.thinking != null) {
                    this.waitsOut = -1;
                } else if (this.waitsOut < 40 && this.notSettled()) {
                    ++this.waitsOut;
                } else {
                    McFriend.LOGGER.info(this.label() + "Ходок: вокруг улеглось за {} тиков — считаю путь", this.waitsOut);
                    this.waitsOut = -1;
                    this.replan();
                }
            }
            return false;
        }
        if (this.getsOut2++ == 0) {
            McFriend.LOGGER.info(this.label() + "Ходок: ЗАСТРЯЛ в {} — {}", this.getBlockPos().toShortString(), onPrepCannot != null ? "стою на " + this.getEntityWorld().getBlockState(onPrepCannot).getBlock().getName().getString() + ", поиску тут стоять нельзя — схожу" : (hinder.isEmpty() ? "вязну" : "в блоке " + this.getEntityWorld().getBlockState(hinder.get(0)).getBlock().getName().getString() + (String)(hinder.size() > 1 ? " и ещё " + (hinder.size() - 1) : "")));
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
        int n = gentlyTo = onlySticks && !this.fastBreaks(this.sticky()) ? 100 : 30;
        if (this.gently < gentlyTo) {
            ++this.gently;
            if (this.exit == null) {
                this.exit = this.whereToExit();
            }
            if (this.exit != null) {
                Vec3d whereTo = Vec3d.ofBottomCenter((Vec3i)this.exit);
                this.getNavigation().stop();
                this.getMoveControl().moveTo(whereTo.x, whereTo.y, whereTo.z, 1.0);
                if (!this.lookEye(whereTo.add(0.0, (double)this.getStandingEyeHeight(), 0.0), false)) {
                    this.getLookControl().lookAt(whereTo.x, whereTo.y + (double)this.getStandingEyeHeight(), whereTo.z);
                }
                if (this.exit.getY() > MathHelper.floor((double)(this.getY() + 0.01)) && this.isOnGround()) {
                    this.getJumpControl().setActive();
                }
                return true;
            }
        }
        ArrayList<BlockPos> breaks2 = new ArrayList<BlockPos>(hinder);
        breaks2.addAll(this.sticky());
        if (onPrepCannot != null) {
            breaks2.add(onPrepCannot);
        }
        breaks2.sort((a, b) -> Integer.compare(b.getY(), a.getY()));
        for (BlockPos cell : breaks2) {
            BlockState state = this.getEntityWorld().getBlockState(cell);
            double ticks = Breaking.ticks((BlockView)this.getEntityWorld(), cell, state, (LivingEntity)this);
            if (ticks >= 1000000.0) continue;
            this.diggingOut(cell, state);
            return true;
        }
        if (this.getEntityWorld().getTime() - this.nowhereWhen >= 100L) {
            this.nowhereWhen = this.getEntityWorld().getTime();
            McFriend.LOGGER.info(this.label() + "Ходок: ЗАСТРЯЛ в {} — и выбраться некуда: кругом неломаемое", this.getBlockPos().toShortString());
        }
        this.getNavigation().stop();
        return true;
    }

    private BlockPos standsOnPrepCannot() {
        if (!this.isOnGround() || this.isTouchingWater() || this.isInLava()) {
            return null;
        }
        BlockPos feet = this.getBlockPos();
        double growth = this.body().height();
        if (Terrain.standable((BlockView)this.getEntityWorld(), feet, growth) || Terrain.standable((BlockView)this.getEntityWorld(), feet.up(), growth)) {
            return null;
        }
        BlockPos lower = feet.down();
        if (!this.getEntityWorld().getBlockState(lower).getCollisionShape((BlockView)this.getEntityWorld(), lower).isEmpty() && this.getEntityWorld().getBlockState(lower).getCollisionShape((BlockView)this.getEntityWorld(), lower).getMax(Direction.Axis.Y) < 1.0 && Terrain.standable((BlockView)this.getEntityWorld(), lower, growth)) {
            return null;
        }
        if (this.cellSupport() != null) {
            return null;
        }
        BlockPos under = this.getEntityWorld().getBlockState(feet).getCollisionShape((BlockView)this.getEntityWorld(), feet).isEmpty() ? feet.down() : feet;
        return this.getEntityWorld().getBlockState(under).getCollisionShape((BlockView)this.getEntityWorld(), under).isEmpty() ? null : under;
    }

    private void diggingOut(BlockPos cell, BlockState state) {
        if (!cell.equals(this.digging)) {
            this.stopDigging();
            this.digging = cell;
            this.takeBestFor(state);
            McFriend.LOGGER.info(this.label() + "Ходок: выкапываюсь — ломаю {} в {}", state.getBlock().getName().getString(), cell.toShortString());
        }
        Vec3d centre = Vec3d.ofCenter((Vec3i)cell);
        this.getNavigation().stop();
        this.setVelocity(this.getVelocity().multiply(0.6, 1.0, 0.6));
        if (!this.lookEye(centre, true)) {
            this.getLookControl().lookAt(centre.x, centre.y, centre.z);
        }
        double ticks = Breaking.ticks((BlockView)this.getEntityWorld(), cell, state, (LivingEntity)this);
        if (++this.sinceSwing >= 6) {
            this.sinceSwing = 0;
            this.swingHand(Hand.MAIN_HAND);
            BlockSoundGroup sound = state.getSoundGroup();
            this.getEntityWorld().playSound(null, cell, sound.getHitSound(), SoundCategory.BLOCKS, (sound.getVolume() + 1.0f) / 8.0f, sound.getPitch() * 0.5f);
            this.chips(cell, state);
        }
        this.digProgress += 1.0 / Math.max(ticks, 1.0);
        this.getEntityWorld().setBlockBreakingInfo(this.getEntityId(), cell, Math.min(9, (int)(this.digProgress * 10.0)));
        if (this.digProgress >= 1.0) {
            if (state.getHardness((BlockView)this.getEntityWorld(), cell) > 0.0f) {
                this.getMainHandStack().damage(1, this.getRandom(), null);
            }
            this.getEntityWorld().breakBlock(cell, true, (Entity)this);
            this.pickUp(cell);
            this.stopDigging();
            this.gently = 0;
            this.exit = null;
        }
    }

    private List<BlockPos> inBlock() {
        Box body = this.getBoundingBox().contract(0.01);
        ArrayList<BlockPos> hinder = new ArrayList<BlockPos>(2);
        ShapeContext who2 = ShapeContext.of(this);
        block0: for (BlockPos cell : BlockPos.iterate((int)MathHelper.floor((double)body.minX), (int)MathHelper.floor((double)body.minY), (int)MathHelper.floor((double)body.minZ), (int)MathHelper.floor((double)body.maxX), (int)MathHelper.floor((double)body.maxY), (int)MathHelper.floor((double)body.maxZ))) {
            BlockState state = this.getEntityWorld().getBlockState(cell);
            VoxelShape form = state.getCollisionShape((BlockView)this.getEntityWorld(), cell, who2);
            if (form.isEmpty()) continue;
            for (Box parts2 : form.getBoundingBoxes()) {
                if (!parts2.offset(cell).intersects(body)) continue;
                hinder.add(cell.toImmutable());
                continue block0;
            }
        }
        return hinder;
    }

    private List<BlockPos> sticky() {
        Box body = this.getBoundingBox();
        ArrayList<BlockPos> all = new ArrayList<BlockPos>(2);
        for (BlockPos cell : BlockPos.iterate((int)MathHelper.floor((double)body.minX), (int)MathHelper.floor((double)body.minY), (int)MathHelper.floor((double)body.minZ), (int)MathHelper.floor((double)body.maxX), (int)MathHelper.floor((double)body.maxY), (int)MathHelper.floor((double)body.maxZ))) {
            Block block = this.getEntityWorld().getBlockState(cell).getBlock();
            if (!(block instanceof CobwebBlock) && !(block instanceof SweetBerryBushBlock)) continue;
            all.add(cell.toImmutable());
        }
        return all;
    }

    private BlockPos whereToExit() {
        BlockPos feet = this.getBlockPos();
        double growth = this.body().height();
        BlockPos best = null;
        double nearest = Double.MAX_VALUE;
        boolean clean = false;
        for (int dy = 1; dy >= -1; --dy) {
            for (int dx = -1; dx <= 1; ++dx) {
                for (int dz = -1; dz <= 1; ++dz) {
                    BlockPos cell = feet.add(dx, dy, dz);
                    if (dx == 0 && dz == 0 && dy != 1 || !Terrain.standable((BlockView)this.getEntityWorld(), cell, growth) || Terrain.wet((BlockView)this.getEntityWorld(), cell)) continue;
                    boolean safe = !Terrain.byThorns((BlockView)this.getEntityWorld(), cell);
                    double far = Vec3d.ofBottomCenter((Vec3i)cell).squaredDistanceTo(this.getPos());
                    if (best != null && (!safe || clean) && (safe != clean || !(far < nearest))) continue;
                    nearest = far;
                    best = cell;
                    clean = safe;
                }
            }
        }
        return best;
    }

    public boolean getsOut() {
        return this.getsOut2 > 0;
    }

    private boolean notSettled() {
        World world = this.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return false;
        }
        ServerWorld server = (ServerWorld)world;
        if (!server.getNonSpectatingEntities(FallingBlockEntity.class, this.getBoundingBox().expand(2.0, 6.0, 2.0)).isEmpty()) {
            return true;
        }
        BlockPos feet = this.getBlockPos();
        for (BlockPos cell : BlockPos.iterate((BlockPos)feet.add(-2, -1, -2), (BlockPos)feet.add(2, 3, 2))) {
            BlockState state = server.getBlockState(cell);
            FluidState fluid = state.getFluidState();
            if (!fluid.isEmpty() && server.getFluidTickScheduler().isScheduled(cell, fluid.getFluid())) {
                return true;
            }
            if (state.isAir() || !server.getBlockTickScheduler().isScheduled(cell, state.getBlock())) continue;
            return true;
        }
        return false;
    }

    private boolean fastBreaks(List<BlockPos> cell2) {
        if (cell2.isEmpty()) {
            return false;
        }
        for (BlockPos cell : cell2) {
            BlockState state = this.getEntityWorld().getBlockState(cell);
            if (state.getHardness((BlockView)this.getEntityWorld(), cell) <= 0.0f) continue;
            boolean exists = this.getMainHandStack().getMiningSpeedMultiplier(state) > 1.0f;
            for (int slot = 0; !exists && slot < this.bag.size(); ++slot) {
                exists = this.bag.getStack(slot).getMiningSpeedMultiplier(state) > 1.0f;
            }
            if (exists) continue;
            return false;
        }
        return true;
    }

    private void trace(String what, double gap) {
        if (!tracing || this.traced >= 600) {
            return;
        }
        ++this.traced;
        Vec3d v = this.getVelocity();
        McFriend.LOGGER.info("след {} | ход {}/{} {} | скорость {} | до цели {} | земля={} | упёрся={} | смотрит {} | идёт {}", new Object[]{String.format("%3d", this.traced), this.step, this.route.size(), what, String.format("%.4f", Math.sqrt(v.x * v.x + v.z * v.z)), String.format("%.3f", gap), this.isOnGround(), this.horizontalCollision, String.format("%+.0f", Float.valueOf(this.getYaw(0.0f))), String.format("%+.0f", Math.toDegrees(Math.atan2(v.z, v.x)) - 90.0)});
    }

    private boolean lay(Move move) {
        Direction side;
        BlockPos against;
        ItemStack brick;
        BlockPos cell = Moves.placed(move);
        if (cell == null) {
            this.laying = false;
            return false;
        }
        if (move.kind() == Move.Kind.PILLAR) {
            this.lookUnderFeet(cell);
        }
        if ((brick = this.brick()).isEmpty()) {
            McFriend.LOGGER.info(this.label() + "Ходок: стелить нечем, пересчитываю");
            this.laying = false;
            this.carryOn("блоки кончились");
            return true;
        }
        if (!this.getEntityWorld().getBlockState(cell).getMaterial().isReplaceable()) {
            this.laying = false;
            return false;
        }
        if (this.layRest > 0) {
            --this.layRest;
            this.getNavigation().stop();
            Vec3d speed = this.getVelocity();
            this.setVelocity(speed.x * 0.5, speed.y, speed.z * 0.5);
            this.laying = true;
            return true;
        }
        Vec3d axis = Vec3d.ofBottomCenter((Vec3i)move.from());
        double off = Math.hypot(this.getX() - axis.x, this.getZ() - axis.z);
        if (move.kind() == Move.Kind.PILLAR && (this.getY() < (double)move.from().getY() + 1.0 || this.getVelocity().y > 0.0 || off > 0.3)) {
            this.laying = true;
            if (++this.stuck > 40) {
                this.laying = false;
                this.jammed(move);
                this.blame(move, "не встать к столбу");
                this.carryOn("не встать к столбу");
                return true;
            }
            this.getNavigation().stop();
            double drift = this.getVelocity().multiply(1.0, 0.0, 1.0).length();
            if (this.isOnGround() && (off > 0.15 || drift > 0.02)) {
                this.getMoveControl().moveTo(this.getX(), this.getY(), this.getZ(), 1.0);
                double vx = (axis.x - this.getX()) * 0.5;
                double vz = (axis.z - this.getZ()) * 0.5;
                double pace = Math.sqrt(vx * vx + vz * vz);
                if (pace > 0.2) {
                    vx *= 0.2 / pace;
                    vz *= 0.2 / pace;
                }
                this.setVelocity(vx, this.getVelocity().y, vz);
                return true;
            }
            this.getMoveControl().moveTo(this.getX(), this.getY(), this.getZ(), 1.0);
            if (this.isOnGround()) {
                this.setSprinting(false);
                Vec3d speed = this.getVelocity();
                this.setVelocity(0.0, speed.y, 0.0);
                this.getJumpControl().setActive();
            }
            return true;
        }
        if (move.kind() == Move.Kind.STEP_OUT) {
            against = Moves.leanOn((BlockView)this.getEntityWorld(), cell, move.from());
            Direction direction = side = against == null ? null : WalkerEntity.towards(against, cell);
            if (side != null && this.getBoundingBox().intersects(new Box(cell))) {
                Vec3d home = Vec3d.ofBottomCenter((Vec3i)move.from());
                this.laying = true;
                this.getMoveControl().moveTo(home.x, this.getY(), home.z, 0.5);
                if (++this.stuck > 40) {
                    this.laying = false;
                    this.blame(move, "не отплыть от места под блок");
                    this.carryOn("не отплыть от места под блок");
                }
                return true;
            }
        } else {
            against = move.from().down();
            Direction direction = side = move.kind() == Move.Kind.PILLAR ? Direction.UP : WalkerEntity.beside(move.from(), move.to());
        }
        if (side == null) {
            this.laying = false;
            return false;
        }
        Vec3d centre = Vec3d.ofCenter((Vec3i)cell);
        if (new Vec3d(this.getX(), this.getEyeY(), this.getZ()).squaredDistanceTo(centre) > 10.240000000000002) {
            this.laying = false;
            return false;
        }
        this.getNavigation().stop();
        if (move.kind() == Move.Kind.PILLAR) {
            this.lookUnderFeet(cell);
        } else if (!this.lookEye(centre, true)) {
            this.getLookControl().lookAt(centre.x, centre.y, centre.z);
        }
        this.takeBrick(brick);
        if (!this.place(this.getMainHandStack(), against, side)) {
            McFriend.LOGGER.info(this.label() + "Ходок: не дал положить блок в {} — пересчитываю", cell.toShortString());
            this.laying = false;
            this.carryOn("блок не лёг");
            return true;
        }
        this.swingHand(Hand.MAIN_HAND);
        McFriend.LOGGER.info(this.label() + "Ходок: положил блок в {} ({})", cell.toShortString(), (move.kind() == Move.Kind.PILLAR ? "столб" : (move.kind() == Move.Kind.STEP_OUT ? "из воды" : "мост")));
        this.placed(cell.toImmutable());
        this.laying = false;
        this.applySpeed(false);
        this.layRest = Settings.get().layPause();
        return true;
    }

    private void takeBrick(ItemStack want) {
        if (this.getMainHandStack() == want) {
            return;
        }
        for (int slot = 0; slot < this.bag.size(); ++slot) {
            if (this.bag.getStack(slot) != want) continue;
            ItemStack held = this.getMainHandStack();
            this.bag.setStack(slot, held);
            this.setStackInHand(Hand.MAIN_HAND, want);
            this.setEquipmentDropChance(EquipmentSlot.MAINHAND, 2.0f);
            return;
        }
    }

    private static Direction towards(BlockPos from, BlockPos to) {
        for (Direction side : Direction.values()) {
            if (!from.offset(side).equals(to)) continue;
            return side;
        }
        return null;
    }

    private static Direction beside(BlockPos from, BlockPos to) {
        for (Direction side : Direction.Type.HORIZONTAL) {
            BlockPos step = from.offset(side);
            if (step.getX() != to.getX() || step.getZ() != to.getZ()) continue;
            return side;
        }
        return null;
    }

    private boolean place(ItemStack stack, BlockPos against, Direction side) {
        Item item = stack.getItem();
        if (!(item instanceof BlockItem)) {
            return false;
        }
        BlockItem block = (BlockItem)item;
        Vec3d spot = new Vec3d((double)against.getX() + 0.5 + (double)side.getOffsetX() * 0.5, (double)against.getY() + 0.5 + (double)side.getOffsetY() * 0.5, (double)against.getZ() + 0.5 + (double)side.getOffsetZ() * 0.5);
        BlockHitResult hit = new BlockHitResult(spot, side, against, false);
        PlayerEntity player = this.getEntityWorld().getClosestPlayer((Entity)this, 8.0);
        ItemPlacementContext use = new ItemPlacementContext(this.getEntityWorld(), player, Hand.MAIN_HAND, stack, hit){};
        return block.place(use).isAccepted();
    }

    private boolean mine(Move move) {
        double ticks;
        if (this.fleeing) {
            this.stopDigging();
            return false;
        }
        this.breaking.clear();
        Moves.broken((BlockView)this.getEntityWorld(), move.from(), move.to(), this.getHeight(), this.getWidth(), move.kind(), this.breaking);
        if (this.breaking.isEmpty()) {
            this.stopDigging();
            return false;
        }
        if (move.kind() == Move.Kind.LADDER && this.isClimbing()) {
            this.getJumpControl().setActive();
        }
        BlockPos cell = this.breaking.get(0);
        for (BlockPos other : this.breaking) {
            if (other.getY() <= cell.getY()) continue;
            cell = other;
        }
        Vec3d centre = Vec3d.ofCenter((Vec3i)cell);
        if (new Vec3d(this.getX(), this.getEyeY(), this.getZ()).squaredDistanceTo(centre) > 10.240000000000002) {
            this.stopDigging();
            return false;
        }
        BlockState state = this.getEntityWorld().getBlockState(cell);
        if (!cell.equals(this.digging)) {
            this.stopDigging();
            this.digging = cell;
            if (move.to().equals(move.from().down())) {
                McFriend.LOGGER.info(this.label() + "Ходок: копаю ПОД СЕБЯ — {} в {}", state.getBlock().getName().getString(), cell.toShortString());
            }
            this.takeBestFor(state);
        }
        this.getNavigation().stop();
        this.setVelocity(this.getVelocity().multiply(0.6, 1.0, 0.6));
        if (!this.lookEye(centre, true)) {
            this.getLookControl().lookAt(centre.x, centre.y, centre.z);
        }
        if ((ticks = Breaking.ticks((BlockView)this.getEntityWorld(), cell, state, (LivingEntity)this)) >= 1000000.0) {
            McFriend.LOGGER.info(this.label() + "Ходок: {} не ломается — пересчитываю", cell.toShortString());
            this.stopDigging();
            this.carryOn("блок не ломается");
            return true;
        }
        if (++this.sinceSwing >= 6) {
            this.sinceSwing = 0;
            this.swingHand(Hand.MAIN_HAND);
            BlockSoundGroup sound = state.getSoundGroup();
            this.getEntityWorld().playSound(null, cell, sound.getHitSound(), SoundCategory.BLOCKS, (sound.getVolume() + 1.0f) / 8.0f, sound.getPitch() * 0.5f);
            this.chips(cell, state);
        }
        this.digProgress += 1.0 / Math.max(ticks, 1.0);
        this.getEntityWorld().setBlockBreakingInfo(this.getEntityId(), cell, Math.min(9, (int)(this.digProgress * 10.0)));
        if (this.digProgress >= 1.0) {
            boolean armed;
            boolean bl = armed = !this.getMainHandStack().isEmpty();
            if (state.getHardness((BlockView)this.getEntityWorld(), cell) > 0.0f) {
                this.getMainHandStack().damage(1, this.getRandom(), null);
            }
            this.getEntityWorld().breakBlock(cell, true, (Entity)this);
            this.pickUp(cell);
            this.stopDigging();
            if (armed && this.getMainHandStack().isEmpty()) {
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
            this.getEntityWorld().setBlockBreakingInfo(this.getEntityId(), this.digging, -1);
            this.digging = null;
        }
        this.digProgress = 0.0;
        this.sinceSwing = 0;
    }

    private void chips(BlockPos cell, BlockState state) {
        World world = this.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return;
        }
        ServerWorld level = (ServerWorld)world;
        Vec3d centre = Vec3d.ofCenter((Vec3i)cell);
        Vec3d toMe = new Vec3d(this.getX(), this.getEyeY(), this.getZ()).subtract(centre);
        Direction face = Direction.getFacing((double)toMe.x, (double)toMe.y, (double)toMe.z);
        level.spawnParticles((ParticleEffect)new BlockStateParticleEffect(ParticleTypes.BLOCK, state), centre.x + (double)face.getOffsetX() * 0.55, centre.y + (double)face.getOffsetY() * 0.55, centre.z + (double)face.getOffsetZ() * 0.55, 6, 0.12, 0.12, 0.12, 0.02);
    }

    public void travel(Vec3d movementInput) {
        if ((this.isTouchingWater() || this.isInLava()) && movementInput.z > 0.0) {
            super.travel(new Vec3d(movementInput.x, movementInput.y, this.isTouchingWater() && this.isSprinting() && !this.deepWater() ? 0.57 : 1.0));
            return;
        }
        super.travel(movementInput);
    }

    public boolean updateMovementInFluid(Tag<Fluid> tag, double speed) {
        boolean inWater;
        boolean THIN;
        if (tag != FluidTags.WATER) {
            return super.updateMovementInFluid(tag, speed);
        }
        boolean bl = THIN = Moves.WATER_REPAIRS && this.waterAtFeet() < 0.3;
        if (THIN) {
            inWater = super.updateMovementInFluid(tag, 0.0);
        } else if (Moves.FLOW_ALONG_MOVE) {
            Vec3d along;
            Vec3d pushed = this.pushedFlow();
            inWater = super.updateMovementInFluid(tag, 0.0);
            Vec3d vec3d = along = inWater && pushed.lengthSquared() > 1.0E-10 ? this.alongMove() : null;
            if (along != null) {
                this.setVelocity(this.getVelocity().add(along.multiply(pushed.dotProduct(along) * Moves.SHARE_FLOW)));
            }
        } else {
            inWater = super.updateMovementInFluid(tag, speed * Math.min(1.0, Moves.SHARE_FLOW));
        }
        if (inWater && THIN) {
            this.fluidHeight.put(FluidTags.WATER, 0.0);
            this.fallDistance = 0.0f;
            this.extinguish();
            return false;
        }
        return inWater;
    }

    double waterAtFeet() {
        int lower;
        int y;
        Box body = this.getBoundingBox();
        int x = MathHelper.floor((double)this.getX());
        int z = MathHelper.floor((double)this.getZ());
        BlockPos.Mutable toward = new BlockPos.Mutable();
        double top = Double.NEGATIVE_INFINITY;
        for (y = lower = MathHelper.floor((double)body.minY); y <= MathHelper.floor((double)body.maxY); ++y) {
            toward.set(x, y, z);
            FluidState water = this.getEntityWorld().getFluidState((BlockPos)toward);
            if (!water.isIn(FluidTags.WATER)) continue;
            top = Math.max(top, (double)((float)y + water.getHeight((BlockView)this.getEntityWorld(), (BlockPos)toward)));
        }
        if (top == Double.NEGATIVE_INFINITY) {
            return 0.0;
        }
        for (y = lower; y >= lower - 2; --y) {
            toward.set(x, y, z);
            if (this.getEntityWorld().getFluidState((BlockPos)toward).isIn(FluidTags.WATER)) continue;
            return y == lower ? Math.max(0.0, top - ((double)lower + 1.0)) : top - ((double)y + 1.0);
        }
        return 2.0;
    }

    Vec3d pushedFlow() {
        Box body = this.getBoundingBox().contract(0.001);
        Vec3d sum = Vec3d.ZERO;
        int cell2 = 0;
        double DEEPER = 0.0;
        BlockPos.Mutable toward = new BlockPos.Mutable();
        for (int x = MathHelper.floor((double)body.minX); x < MathHelper.ceil((double)body.maxX); ++x) {
            for (int y = MathHelper.floor((double)body.minY); y < MathHelper.ceil((double)body.maxY); ++y) {
                for (int z = MathHelper.floor((double)body.minZ); z < MathHelper.ceil((double)body.maxZ); ++z) {
                    double top;
                    toward.set(x, y, z);
                    FluidState water = this.getEntityWorld().getFluidState((BlockPos)toward);
                    if (!water.isIn(FluidTags.WATER) || (top = (double)((float)y + water.getHeight((BlockView)this.getEntityWorld(), (BlockPos)toward))) < body.minY) continue;
                    DEEPER = Math.max(top - body.minY, DEEPER);
                    Vec3d flows = water.getVelocity((BlockView)this.getEntityWorld(), (BlockPos)toward);
                    sum = sum.add(DEEPER < 0.4 ? flows.multiply(DEEPER) : flows);
                    ++cell2;
                }
            }
        }
        if (cell2 == 0 || sum.length() <= 0.0) {
            return Vec3d.ZERO;
        }
        return sum.multiply(1.0 / (double)cell2).normalize().multiply(0.014);
    }

    private Vec3d alongMove() {
        double z;
        if (this.route.isEmpty() || this.step >= this.route.size()) {
            return null;
        }
        Move move2 = this.route.move(this.step);
        double x = move2.to().getX() - move2.from().getX();
        double along = Math.sqrt(x * x + (z = (double)(move2.to().getZ() - move2.from().getZ())) * z);
        if (along < 1.0E-6) {
            int y = move2.to().getY() - move2.from().getY();
            return y == 0 ? null : new Vec3d(0.0, (double)Math.signum(y), 0.0);
        }
        return new Vec3d(x / along, 0.0, z / along);
    }

    private double pastMove(Move move2) {
        double bz;
        double dz;
        double ax = (double)move2.from().getX() + 0.5;
        double az = (double)move2.from().getZ() + 0.5;
        double bx = (double)move2.to().getX() + 0.5;
        double dx = bx - ax;
        double length = dx * dx + (dz = (bz = (double)move2.to().getZ() + 0.5) - az) * dz;
        double t = length < 1.0E-9 ? 0.0 : MathHelper.clamp((double)(((this.getX() - ax) * dx + (this.getZ() - az) * dz) / length), (double)0.0, (double)1.0);
        return Math.hypot(this.getX() - (ax + dx * t), this.getZ() - (az + dz * t));
    }

    protected float getBaseMovementSpeedMultiplier() {
        return 0.825f;
    }

    private boolean ledgeAhead(Move move) {
        BlockPos to = move.to();
        if (!Terrain.wet((BlockView)this.getEntityWorld(), to)) {
            return false;
        }
        BlockPos under = to.down();
        VoxelShape floor = this.getEntityWorld().getBlockState(under).getCollisionShape((BlockView)this.getEntityWorld(), under);
        return !floor.isEmpty() && this.getY() < (double)under.getY() + floor.getMax(Direction.Axis.Y);
    }

    private boolean duck(Move move) {
        int floor = move.to().getY();
        double ceiling = Math.min(this.ceiling(this.getBlockPos(), floor), this.ceiling(move.to(), floor));
        if (this.getY() + (double)this.getHeight() <= ceiling - 0.05) {
            return false;
        }
        Vec3d v = this.getVelocity();
        this.setVelocity(v.x, Math.min(v.y, -0.08), v.z);
        return true;
    }

    private double ceiling(BlockPos column, int floor) {
        double floor2 = (double)this.getWidth() / 2.0;
        for (int up = 1; up <= 3; ++up) {
            BlockPos cell = new BlockPos(column.getX(), floor + up, column.getZ());
            VoxelShape shape = this.getEntityWorld().getBlockState(cell).getCollisionShape((BlockView)this.getEntityWorld(), cell);
            double lower = Double.MAX_VALUE;
            for (Box piece3 : shape.getBoundingBoxes()) {
                if (!(piece3.maxX > 0.5 - floor2) || !(piece3.minX < 0.5 + floor2) || !(piece3.maxZ > 0.5 - floor2) || !(piece3.minZ < 0.5 + floor2)) continue;
                lower = Math.min(lower, piece3.minY);
            }
            if (!(lower < Double.MAX_VALUE)) continue;
            return (double)cell.getY() + lower;
        }
        return Double.MAX_VALUE;
    }

    protected boolean standAWhile(Move move) {
        Predicate<Move> trial = standAWhileOnPrepWall.get(this.getUuid());
        return trial != null && trial.test(move);
    }

    public boolean stands() {
        return this.standsNow;
    }

    private void stands2(Move move) {
        this.standsNow = true;
        this.getNavigation().stop();
        this.getMoveControl().moveTo(this.getX(), this.getY(), this.getZ(), 1.0);
        Vec3d axis = Vec3d.ofBottomCenter((Vec3i)move.from());
        double vx = (axis.x - this.getX()) * 0.5;
        double vz = (axis.z - this.getZ()) * 0.5;
        double pace = Math.sqrt(vx * vx + vz * vz);
        if (pace > 0.2) {
            vx *= 0.2 / pace;
            vz *= 0.2 / pace;
        }
        this.setVelocity(vx, this.getVelocity().y, vz);
    }

    protected boolean lookEye(Vec3d whereTo, boolean work) {
        return false;
    }

    protected boolean withoutConsciousness() {
        return false;
    }

    private void lookUnderFeet(BlockPos cell) {
        double yaw = Math.toRadians(this.bodyYaw);
        Vec3d at = Vec3d.ofCenter((Vec3i)cell).add(-Math.sin(yaw) * 0.3, 0.0, Math.cos(yaw) * 0.3);
        if (!this.lookEye(at, true)) {
            this.getLookControl().lookAt(at.x, at.y, at.z, (float)this.getMaxLookYawChange(), 90.0f);
        }
    }

    private boolean descentSits(Move move) {
        int tick2;
        if (this.isOnGround() || this.isTouchingWater() || this.isInLava() || this.isClimbing() || !this.descentBraking()) {
            return false;
        }
        Vec3d goals2 = Vec3d.ofBottomCenter((Vec3i)move.to());
        double floor2 = Terrain.footHeight((BlockView)this.getEntityWorld(), move.to());
        double height = this.getY() - floor2;
        if (height <= 0.02 || this.getY() > Terrain.footHeight((BlockView)this.getEntityWorld(), move.from()) + 0.01) {
            return false;
        }
        Vec3d speed = this.getVelocity();
        double y = height;
        double vy = speed.y;
        for (tick2 = 0; y > 0.0 && tick2 < 60; y += vy, ++tick2) {
            vy = (vy - 0.08) * 0.98;
        }
        double dx = goals2.x - this.getX();
        double dz = goals2.z - this.getZ();
        double far = Math.sqrt(dx * dx + dz * dz);
        double move2 = speed.multiply(1.0, 0.0, 1.0).length();
        double need = Math.min(Math.max(move2, 0.05), far / (double)Math.max(1, tick2));
        this.getNavigation().stop();
        this.getMoveControl().moveTo(this.getX(), this.getY(), this.getZ(), 1.0);
        this.setVelocity(far < 1.0E-4 ? 0.0 : dx / far * need, speed.y, far < 1.0E-4 ? 0.0 : dz / far * need);
        this.trace("СПУСК держу", far);
        return true;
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
        boolean ducking;
        this.feetOrderedTick = this.age;
        boolean bl = ducking = this.isTouchingWater() && this.duck(move);
        if (!ducking && this.isTouchingWater() && (this.getY() < (double)move.to().getY() - 0.3 || this.ledgeAhead(move))) {
            this.getJumpControl().setActive();
        }
        if (this.isTouchingWater() && !ducking && move.to().getY() < move.from().getY() && this.getY() > (double)move.to().getY() + 0.05) {
            this.knockDownwards();
        }
        if (this.isInLava() && this.getY() < (double)move.to().getY() - 0.3) {
            this.getJumpControl().setActive();
        }
        if (move.kind() == Move.Kind.SWIM && move.to().getY() != move.from().getY()) {
            if (move.to().getY() > move.from().getY() && this.isTouchingWater()) {
                this.getJumpControl().setActive();
            }
            if (!this.rungDone(move)) {
                this.rungDrive(move);
                return;
            }
        }
        if (move.kind() == Move.Kind.LADDER) {
            if (move.to().getY() > move.from().getY() && this.isClimbing()) {
                this.getJumpControl().setActive();
            }
            if (!this.rungDone(move)) {
                this.rungDrive(move);
                return;
            }
        }
        if (WalkerEntity.descentOnFoot(move) && this.descentSits(move)) {
            return;
        }
        Vec3d centre = Vec3d.ofBottomCenter((Vec3i)this.route.target(this.step));
        double dx = this.getX() - centre.x;
        double dz = this.getZ() - centre.z;
        this.trace(move.kind().toString(), Math.sqrt(dx * dx + dz * dz));
        this.getMoveControl().moveTo(centre.x, centre.y, centre.z, this.approach(move, dx, dz));
        if (move.kind() == Move.Kind.PILLAR) {
            this.lookUnderFeet(Moves.placed(move));
        } else {
            BlockPos ahead = this.route.target(Math.min(this.step + 2, this.route.size() - 1));
            Vec3d road = Vec3d.ofBottomCenter((Vec3i)ahead).add(0.0, (double)this.getStandingEyeHeight(), 0.0);
            Vec3d eye2 = new Vec3d(this.getX(), this.getEyeY(), this.getZ());
            double notNearest = 3.0;
            if (road.distanceTo(eye2) < notNearest) {
                double asideX = road.x - eye2.x;
                double asideZ = road.z - eye2.z;
                double aside = Math.sqrt(asideX * asideX + asideZ * asideZ);
                if (aside < 0.3) {
                    Vec3d move2 = Vec3d.fromPolar((float)0.0f, (float)this.getYaw(0.0f));
                    asideX = move2.x;
                    asideZ = move2.z;
                    aside = Math.max(1.0E-6, Math.sqrt(asideX * asideX + asideZ * asideZ));
                }
                road = new Vec3d(eye2.x + asideX / aside * notNearest, road.y, eye2.z + asideZ / aside * notNearest);
            }
            if (!this.lookEye(road, false)) {
                this.getLookControl().lookAt(centre.x, centre.y + (double)this.getStandingEyeHeight(), centre.z);
            }
        }
        double lift = Terrain.footHeight((BlockView)this.getEntityWorld(), this.route.target(this.step)) - this.getY();
        if (move.kind() == Move.Kind.ASCEND && this.isOnGround() && lift > 0.3 && dx * dx + dz * dz < 1.9599999999999997) {
            this.getJumpControl().setActive();
        }
        if (++this.stuck > 40) {
            this.jammed(move);
            this.blame(move, "застрял перед прыжком");
            this.carryOn("застрял перед прыжком");
        }
    }

    private void jammed(Move move) {
        boolean here;
        BlockPos where = this.getBlockPos();
        double floor = Terrain.footHeight((BlockView)this.getEntityWorld(), where);
        double from = Terrain.footHeight((BlockView)this.getEntityWorld(), move.from());
        double to = Terrain.footHeight((BlockView)this.getEntityWorld(), move.to());
        double rise = to - floor;
        double dx = (double)move.to().getX() + 0.5 - this.getX();
        double dz = (double)move.to().getZ() + 0.5 - this.getZ();
        double gap = Math.sqrt(dx * dx + dz * dz);
        double speed = this.getVelocity().multiply(1.0, 0.0, 1.0).length();
        boolean bl = here = where.getX() == move.from().getX() && where.getZ() == move.from().getZ();
        Object why = !here ? "он не в клетке, из которой ход планировался — стоит в " + where.toShortString() : (rise > 1.25 ? String.format("подъём %.2f, а прыжок берёт %.2f — не допрыгнуть", rise, 1.25) : (this.horizontalCollision ? "упёрся в стену и продолжает толкаться" : (speed < 0.01 ? "стоит на месте, но ни во что не упёрся — его держит что-то ещё" : "идёт, но не приближается — цель хода недостижима с этого места")));
        McFriend.LOGGER.info(this.label() + "Ходок: ЗАСТРЯЛ на ходу {} из {} | {} {} -> {}", new Object[]{this.step, this.route.size(), move.kind(), move.from().toShortString(), move.to().toShortString()});
        McFriend.LOGGER.info("   где он:     {} = клетка {}", String.format("%.2f, %.2f, %.2f", this.getX(), this.getY(), this.getZ()), where.toShortString());
        McFriend.LOGGER.info("   полы:       под ним {} | у начала хода {} | у цели {}", new Object[]{String.format("%.2f", floor), String.format("%.2f", from), String.format("%.2f", to)});
        McFriend.LOGGER.info("   подъём:     {} | переступает {} | прыжок берёт {}", new Object[]{String.format("%+.2f", rise), String.format("%.2f", this.stepHeight), String.format("%.2f", 1.25)});
        McFriend.LOGGER.info("   ход:        до цели {} | скорость {} | земля {} | упёрся {}", new Object[]{String.format("%.2f", gap), String.format("%.3f", speed), this.isOnGround(), this.horizontalCollision});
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
        return MathHelper.clamp((double)(0.5 + 0.5 * part), (double)0.5, (double)1.0);
    }

    private double glide() {
        if (!this.isOnGround() || this.isTouchingWater() || this.route.isEmpty()) {
            return 1.0;
        }
        double friction = this.getEntityWorld().getBlockState(this.getVelocityAffectingPos()).getBlock().getSlipperiness();
        if (friction <= 0.61) {
            return 1.0;
        }
        double keep = friction * 0.91;
        double[] stop = this.nextStop();
        if (stop == null) {
            return 1.0;
        }
        double allowed = stop[1] + stop[0] * (1.0 - keep) / keep;
        double speed = this.getVelocity().multiply(1.0, 0.0, 1.0).length();
        return speed > allowed ? 0.0 : 1.0;
    }

    private double[] nextStop() {
        double lastX = this.getX();
        double lastZ = this.getZ();
        double along = 0.0;
        for (int i = this.step; i < this.route.size() && i < this.step + 8; ++i) {
            Move move = this.route.move(i);
            if (move.kind() == Move.Kind.JUMP || move.kind() == Move.Kind.DROP) {
                return null;
            }
            Vec3d centre = Vec3d.ofBottomCenter((Vec3i)move.to());
            along += Math.sqrt((centre.x - lastX) * (centre.x - lastX) + (centre.z - lastZ) * (centre.z - lastZ));
            lastX = centre.x;
            lastZ = centre.z;
            if (along > 5.0) {
                return null;
            }
            if (i == this.route.size() - 1) {
                double[] dArray;
                if (this.next.isEmpty()) {
                    double[] dArray2 = new double[2];
                    dArray2[0] = along;
                    dArray = dArray2;
                    dArray2[1] = 0.0;
                } else {
                    dArray = null;
                }
                return dArray;
            }
            double turn = WalkerEntity.turn(move, this.route.move(i + 1));
            if (turn >= 60.0) {
                return new double[]{along, 0.03};
            }
            if (!(turn >= 25.0)) continue;
            return new double[]{along, 0.1};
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
        if (a < 1.0E-6 || b < 1.0E-6) {
            return 0.0;
        }
        double cos = MathHelper.clamp((double)((ax * bx + az * bz) / (a * b)), (double)-1.0, (double)1.0);
        return Math.toDegrees(Math.acos(cos));
    }

    private void lookAhead() {
        if (this.route.isEmpty() || this.route.reached()) {
            return;
        }
        if (this.thinking != null || !this.next.isEmpty()) {
            return;
        }
        McFriend.LOGGER.info(this.label() + "Ходок: кусок кончается ({} из {}) — считаю продолжение от {}", new Object[]{this.step, this.route.size(), this.route.target(this.route.size() - 1).toShortString()});
        this.begin(this.running, "продолжение", false, true);
    }

    private void unfinished(Set<BlockPos> gone, Set<BlockPos> put, Set<BlockPos> dry) {
        if (this.route == null || this.route.isEmpty()) {
            return;
        }
        ArrayList<BlockPos> breaks = new ArrayList<BlockPos>();
        boolean lays = this.body().laying().state() != null;
        for (int i = Math.max(0, this.step); i < this.route.size(); ++i) {
            Move move = this.route.move(i);
            if (move.kind() == Move.Kind.DRY_SHAFT) {
                gone.addAll(move.breaks());
                put.addAll(Moves.shaftWalls((BlockView)this.getEntityWorld(), move.from()));
                dry.add(move.from().toImmutable());
                dry.add(move.from().up().toImmutable());
                continue;
            }
            breaks.clear();
            Moves.broken((BlockView)this.getEntityWorld(), move.from(), move.to(), this.getHeight(), this.getWidth(), move.kind(), breaks);
            gone.addAll(breaks);
            BlockPos block = Moves.placed(move);
            if (block == null || !lays) continue;
            put.add(block.toImmutable());
        }
    }

    private void arrived() {
        if (this.fleeing) {
            McFriend.LOGGER.info(this.label() + "Ходок: отошёл от опасности в {}", this.getBlockPos().toShortString());
            this.calm();
            return;
        }
        if (this.route.reached()) {
            if (this.exitUp != null && !this.upTrip) {
                McFriend.LOGGER.info(this.label() + "Ходок: выбрался наверх в {} — теперь к цели {}", this.exitUp.toShortString(), (this.goal == null ? this.getBlockPos() : this.goal).toShortString());
                this.exitUp = null;
                this.closest = Double.MAX_VALUE;
                this.fruitless = 0;
                this.replan();
                return;
            }
            McFriend.LOGGER.info(this.label() + "Ходок: дошёл до {}", (this.goal == null ? this.getBlockPos() : this.goal).toShortString());
            this.stop();
            return;
        }
        this.carryOn("маршрут кончился, до цели не дошёл");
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
        return WAY_ANGRY >= 6 && this.age - this.angryToTick <= 10 && this.angryTo < 16.0;
    }

    private void threat() {
        int entrance;
        long now2;
        Danger angry2;
        block15: {
            double toMe;
            boolean withGround;
            block14: {
                if (WAY_ANGRY < 3 || this.fleeing || this.goal == null || this.getsOut2 > 0 || this.getEntityWorld().isClient || this.age % 5 != 0) {
                    return;
                }
                withGround = !this.leaping && (this.isOnGround() || this.isTouchingWater());
                Danger danger = angry2 = this.detourAngry() ? this.angryNearby() : Danger.NONE;
                if (!angry2.exists()) {
                    this.shiftNOnPrepMove = false;
                    return;
                }
                now2 = this.getEntityWorld().getTime();
                BlockPos there = this.getBlockPos();
                toMe = angry2.far(there);
                boolean go2 = !this.route.isEmpty() && this.step < this.route.size();
                this.angryTo = toMe;
                this.angryToTick = this.age;
                if (!go2) {
                    if (this.rejoinAt < 0 && withGround) {
                        double d = WAY_ANGRY >= 6 ? 10.0 : 16.0;
                        if (toMe < d && now2 - this.fromRunsIn >= 20L) {
                            this.fromRuns(angry2, toMe);
                        }
                    }
                    return;
                }
                if (this.rejoinAt >= 0) {
                    return;
                }
                entrance = -1;
                double ALARM_N = WAY_ANGRY >= 6 ? 10.0 : 16.0;
                for (int i = this.step; i < this.route.size(); ++i) {
                    double d3 = angry2.far(this.route.target(i));
                    if (!(d3 < ALARM_N) || !(d3 < toMe - 1.0)) continue;
                    entrance = i;
                    break;
                }
                if (entrance < 0 || this.detourGo) {
                    return;
                }
                if (WAY_ANGRY == 3) break block14;
                if (entrance != this.step) break block15;
                double d = angry2.far(this.route.target(this.step));
                double d2 = WAY_ANGRY >= 6 ? 6.0 : 8.0;
                if (!(d < d2)) break block15;
            }
            if (withGround && now2 - this.fromRunsIn >= 20L) {
                this.fromRuns(angry2, toMe);
            }
            return;
        }
        int exit = -1;
        for (int i = entrance + 1; i < this.route.size(); ++i) {
            if (!(angry2.far(this.route.target(i)) >= 20.0)) continue;
            exit = i;
            break;
        }
        if (now2 - this.detourIn < (long)(exit < 0 ? 60 : 10)) {
            return;
        }
        this.detour(entrance, exit, now2);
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
        int cut;
        int n = cut = WAY_ANGRY >= 6 ? Math.max(this.step, Math.min(entrance - 1, this.step + 3)) : this.step;
        if (WAY_ANGRY >= 6) {
            Danger angry2 = this.angryNearby();
            while (cut > this.step && angry2.far(this.route.target(cut)) < 14.0) {
                --cut;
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
        ++this.detour2;
        McFriend.LOGGER.info(this.label() + "Ходок: злой у дороги (ход {} из {}) — объезд на ходу от {} {}", new Object[]{entrance + 1, this.route.size(), offFrom.toShortString(), whereTo == null ? "до цели: за злым своей дороги нет" : "до своей дороги в " + whereTo.toShortString()});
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
        boolean counts;
        long now2;
        this.fromRunsIn = now2 = this.getEntityWorld().getTime();
        long began = System.nanoTime();
        Route away = Escape.find((BlockView)this.getEntityWorld(), this.getBlockPos(), this.body(), angry2, WAY_ANGRY >= 6 ? 16 : 22, 26, 2500);
        double ms = (double)(System.nanoTime() - began) / 1000000.0;
        TickMeter.searched(ms);
        if (away.moves().isEmpty()) {
            McFriend.LOGGER.info(this.label() + "Ходок: злой в {} бл, а отбежать некуда", String.format(Locale.ROOT, "%.0f", toMe));
            return;
        }
        boolean go2 = !this.route.isEmpty() && this.step < this.route.size();
        boolean bl = counts = WAY_ANGRY >= 5 && !go2 && this.thinking != null && this.rejoinAt < 0 && !this.detourGo;
        if (WAY_ANGRY >= 5 && !counts) {
            if (this.detourGo) {
                this.own2 = this.detourTail;
                this.ownSteppedTo = this.detourSteppedToWould;
            } else if (go2) {
                ArrayList<Move> remainder = new ArrayList<Move>(this.route.moves().subList(Math.min(this.step + 1, this.route.size()), this.route.size()));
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
        ++this.fromRuns2;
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
        McFriend.LOGGER.info(this.label() + "Ходок: злой в {} бл — отбегаю в {} ({} ходов; отбег сосчитан за {} мс в тике, клеток {}), {}", new Object[]{String.format(Locale.ROOT, "%.0f", toMe), (this.route.isEmpty() ? this.getBlockPos() : this.route.target(this.route.size() - 1)).toShortString(), this.route.size(), String.format(Locale.ROOT, "%.1f", ms), away.visited(), counts ? "дорога к цели считается дальше — вернусь на неё" : (!this.own2.isEmpty() ? "потом на свою дорогу" : "дорогу к цели считаю оттуда")});
        if (counts) {
            return;
        }
        if (!this.own2.isEmpty() && this.returnName()) {
            return;
        }
        this.begin(true, "от злого", false, true);
    }

    private boolean returnName() {
        if (this.own2.isEmpty() || this.goal == null) {
            return false;
        }
        Danger angry2 = this.angryNearby();
        boolean go2 = !this.route.isEmpty() && this.step < this.route.size();
        BlockPos offFrom = go2 ? this.route.target(this.route.size() - 1) : this.standingCell();
        int whereTo = -1;
        double better = Double.MAX_VALUE;
        for (int i = 0; i < this.own2.size(); ++i) {
            double d3;
            BlockPos cell = this.own2.get(i).to();
            if (angry2.exists() && angry2.far(cell) < 20.0 || !((d3 = Math.sqrt(cell.getSquaredDistance((Vec3i)offFrom))) <= better)) continue;
            better = d3;
            whereTo = i;
        }
        if (whereTo < 0) {
            McFriend.LOGGER.info(this.label() + "Ходок: вся своя дорога у злых ({} ходов) — считаю новую", this.own2.size());
            this.own2 = List.of();
            return false;
        }
        BlockPos cell = this.own2.get(whereTo).to();
        McFriend.LOGGER.info(this.label() + "Ходок: на свою дорогу — от {} до её хода {} из {} в {} ({} бл)", new Object[]{offFrom.toShortString(), whereTo + 1, this.own2.size(), cell.toShortString(), String.format(Locale.ROOT, "%.0f", better)});
        this.detourTail = List.copyOf(this.own2.subList(whereTo + 1, this.own2.size()));
        this.detourSteppedToWould = this.ownSteppedTo;
        this.detourToOwn = true;
        this.detourGo = true;
        this.detourIn = this.getEntityWorld().getTime();
        this.shiftNOnPrepMove = true;
        this.next = Route.NONE;
        if (!go2) {
            this.waitStockWith = this.age;
        }
        this.begin(true, "на свою дорогу", false, true, offFrom, cell);
        return true;
    }

    protected void fled() {
    }

    private void instinct() {
        boolean going;
        if (++this.heatAge >= 4) {
            this.heatAge = 0;
            this.heat = Heat.of((BlockView)this.getEntityWorld());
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
        int here = this.heat.body(this.getBlockPos());
        boolean bl = going = !this.route.isEmpty() || this.thinking != null;
        if (this.isInLava() || here == 0) {
            this.flee(this.isInLava() ? "в лаве" : "огонь в самой клетке");
            return;
        }
        if (this.onPrepDanger()) {
            this.retreatOffFromBlock("у опасного блока");
            return;
        }
        if (!going && here < 3) {
            this.flee("огонь ближе трёх клеток");
            return;
        }
        if (!going && this.water()) {
            return;
        }
        if (going && this.flooded()) {
            return;
        }
        if (this.goal != null && !this.route.isEmpty() && this.getEntityWorld().getTime() - this.heatReplanAt >= 20L) {
            BlockPos hot = this.aheadHot();
            if (hot != null && this.heatReplanCell != null && hot.getSquaredDistance((Vec3i)this.heatReplanCell) <= 4.0 && this.getEntityWorld().getTime() - this.heatReplanAt < 200L) {
                if (!this.heatSameSaid) {
                    this.heatSameSaid = true;
                    McFriend.LOGGER.info(this.label() + "Ходок: у огня {} обхода нет — иду той же дорогой", hot.toShortString());
                }
            } else if (hot != null) {
                this.heatReplanAt = this.getEntityWorld().getTime();
                this.heatReplanCell = hot.toImmutable();
                this.heatSameSaid = false;
                ++goAroundFire;
                McFriend.LOGGER.info(this.label() + "Ходок: на пути огонь у {} — ищу дорогу в обход", hot.toShortString());
                this.replan();
            }
        }
    }

    private boolean onPrepDanger() {
        Box body = this.getBoundingBox().contract(1.0E-4);
        for (BlockPos cell : BlockPos.iterate(new BlockPos(body.minX, body.minY, body.minZ), new BlockPos(body.maxX, body.maxY, body.maxZ))) {
            if (!Terrain.painIn((BlockView)this.getEntityWorld(), cell)) continue;
            return true;
        }
        return this.isOnGround() && Terrain.painUnder((BlockView)this.getEntityWorld(), new BlockPos(this.getX(), this.getBoundingBox().minY - 0.2, this.getZ()));
    }

    private boolean retreatOffFromBlock(String why) {
        Hazard danger = Escape.danger((BlockView)this.getEntityWorld());
        if (this.flee(Escape.find((BlockView)this.getEntityWorld(), this.getBlockPos(), this.body(), danger, 2), why)) {
            return true;
        }
        BlockPos here = this.getBlockPos();
        if (!Terrain.painStands((BlockView)this.getEntityWorld(), here) && Terrain.standable((BlockView)this.getEntityWorld(), here, this.body().height())) {
            Vec3d center = Vec3d.ofBottomCenter((Vec3i)here);
            if (Math.hypot(this.getX() - center.x, this.getZ() - center.z) > 0.08) {
                this.getNavigation().stop();
                this.getMoveControl().moveTo(center.x, center.y, center.z, 1.0);
                return true;
            }
        }
        return false;
    }

    private BlockPos aheadHot() {
        int last = Math.min(this.route.size(), this.step + 6);
        for (int i = this.step; i < last; ++i) {
            BlockPos cell = this.route.target(i);
            if (this.heat.body(cell) > 1) continue;
            return cell;
        }
        return null;
    }

    private boolean water() {
        if (this.isTouchingWater()) {
            boolean stepAway;
            if (this.swimAlongDoes()) {
                return false;
            }
            long now2 = this.getEntityWorld().getTime();
            if (now2 < this.shoreSearchIn) {
                return false;
            }
            Hazard wet = Flood.wet((BlockView)this.getEntityWorld());
            final Danger angry2 = this.angryNearby();
            Hazard simplyWater = wet;
            if (angry2.exists()) {
                final Hazard water = wet;
                wet = new Hazard(){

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
            Snapshot snapshot = Snapshot.around(this.getEntityWorld(), this.getBlockPos(), 42);
            Set<Router.Leap> cannot = Moves.WATER_REPAIRS ? this.banned() : Set.of();
            Route shore = Escape.find(snapshot, this.getBlockPos(), this.body(), wet, 1, 40, 6000, cannot);
            if (shore.moves().isEmpty() && angry2.exists()) {
                shore = Escape.find(snapshot, this.getBlockPos(), this.body(), simplyWater, 1, 40, 6000, cannot);
            }
            if (!(stepAway = this.flee(shore, "в воде — выбираюсь на сушу"))) {
                this.shoreSearchIn = now2 + 20L;
            }
            return stepAway;
        }
        this.refreshFlood();
        if (this.flood.flowing() && this.flood.body(this.getBlockPos()) <= 1) {
            return this.flee(this.flood, 3, "рядом разливается вода");
        }
        return false;
    }

    private boolean flooded() {
        this.refreshFlood();
        return this.flood.flowing() && this.flood.body(this.getBlockPos()) <= 1 && this.flee(this.flood, 3, "на пути разливается вода");
    }

    private void refreshFlood() {
        World world;
        if (++this.floodAge >= 4 && (world = this.getEntityWorld()) instanceof ServerWorld) {
            ServerWorld server = (ServerWorld)world;
            this.floodAge = 0;
            this.flood = Flood.around(server, this.getBlockPos());
        }
    }

    private void flee(String why) {
        this.flee(this.heat, 5, why);
    }

    private boolean flee(Hazard hazard, int enough, String why) {
        return this.flee(Escape.find((BlockView)this.getEntityWorld(), this.getBlockPos(), this.body(), hazard, enough), why);
    }

    private boolean flee(Route escape, String why) {
        if (escape.moves().isEmpty()) {
            if (this.getEntityWorld().getTime() - this.nowhereAt >= 40L) {
                this.nowhereAt = this.getEntityWorld().getTime();
                McFriend.LOGGER.info(this.label() + "Ходок: ОПАСНО — {}, а отойти некуда", why);
            }
            return false;
        }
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
        McFriend.LOGGER.info(this.label() + "Ходок: ОПАСНО — {}, отхожу в {} ({} ходов)", new Object[]{why, this.goal.toShortString(), escape.moves().size()});
        return true;
    }

    private BlockPos cooler(BlockPos destination) {
        Heat around = Heat.of((BlockView)this.getEntityWorld());
        if (around.body(destination) < 3) {
            Route aside = Escape.find((BlockView)this.getEntityWorld(), destination, this.body(), around);
            if (!aside.moves().isEmpty()) {
                return aside.moves().get(aside.moves().size() - 1).to();
            }
        }
        if (Terrain.painStands((BlockView)this.getEntityWorld(), destination)) {
            Route aside = Escape.find((BlockView)this.getEntityWorld(), destination, this.body(), Escape.danger((BlockView)this.getEntityWorld()), 2);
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
            PlayerEntity who = owner == null ? null : this.getEntityWorld().getPlayerByUuid(owner);
            McFriend.LOGGER.info(this.label() + "Ходок: продолжаю путь к {}", goal.toShortString());
            this.sendTo(goal, who);
        }
    }

    private double maxLeap() {
        Moves.Body body = this.body();
        return Math.max(1.0 / body.walkCost(), Moves.airSpeed(body));
    }

    private boolean mustBrake(double ux, double uz) {
        double nz;
        if (this.step + 1 >= this.route.size()) {
            return true;
        }
        Move next = this.route.move(this.step + 1);
        double nx = next.to().getX() - next.from().getX();
        double len = Math.sqrt(nx * nx + (nz = (double)(next.to().getZ() - next.from().getZ())) * nz);
        if (len < 1.0E-4) {
            return true;
        }
        return nx / len * ux + nz / len * uz < 0.7;
    }

    private void crash(Move move) {
        double planned;
        ++this.tally.crashed;
        Box box = this.getBoundingBox().expand(0.02, 0.0, 0.02);
        ArrayList<BlockPos> touched = new ArrayList<BlockPos>(2);
        block0: for (BlockPos cell : BlockPos.iterate((BlockPos)new BlockPos((double)box.minX, (double)box.minY, (double)box.minZ), (BlockPos)new BlockPos((double)box.maxX, (double)box.maxY, (double)box.maxZ))) {
            BlockState state = this.getEntityWorld().getBlockState(cell);
            VoxelShape shape = state.getCollisionShape((BlockView)this.getEntityWorld(), cell);
            if (shape.isEmpty()) continue;
            for (Box part : shape.getBoundingBoxes()) {
                if (!part.offset(cell).intersects(box)) continue;
                touched.add(cell.toImmutable());
                continue block0;
            }
        }
        ArrayList<BlockPos> paid = new ArrayList<BlockPos>(6);
        Moves.broken((BlockView)this.getEntityWorld(), move.from(), move.to(), this.getHeight(), this.getWidth(), move.kind(), paid);
        BlockPos guilty = null;
        boolean known = false;
        for (BlockPos cell : touched) {
            if (paid.contains(cell)) {
                guilty = cell;
                known = true;
                break;
            }
            if (guilty != null) continue;
            guilty = cell;
        }
        Vec3d from = Vec3d.ofBottomCenter((Vec3i)move.from());
        double offX = this.getX() - from.x;
        double offZ = this.getZ() - from.z;
        double along = offX * this.leapX + offZ * this.leapZ;
        double side = -offX * this.leapZ + offZ * this.leapX;
        double takeoff = Terrain.footHeight((BlockView)this.getEntityWorld(), move.from());
        double landing = Terrain.footHeight((BlockView)this.getEntityWorld(), move.to());
        double flat = Math.sqrt(from.squaredDistanceTo(Vec3d.ofBottomCenter((Vec3i)move.to())));
        double air = move.kind() == Move.Kind.DROP ? Moves.fallTicks(takeoff - landing) : Moves.jumpTicks(landing - takeoff);
        double d = planned = air <= 0.0 ? 0.0 : flat / air;
        String why = guilty == null ? "коробка ни во что не упирается — упёрся кто-то другой, не блок" : (known ? "план ЗНАЛ про эту клетку и заплатил за снос, а руки её не сломали" : (this.getY() < takeoff - 0.01 ? String.format("дуга ушла ниже пола отрыва на %.2f — коридор туда не смотрит", takeoff - this.getY()) : (Math.abs(side) > (double)this.getWidth() / 2.0 ? String.format("снесло вбок на %.2f, а коридор щупал полосу шириной %.2f", Math.abs(side), Float.valueOf(this.getWidth())) : "ни одна из известных причин не подходит")));
        McFriend.LOGGER.info(this.label() + "Ходок: УДАР на тике {} | ход {} {} -> {}", new Object[]{this.airTicks, move.kind(), move.from().toShortString(), move.to().toShortString()});
        McFriend.LOGGER.info("   задел:      {}", (touched.isEmpty() ? "ничего" : (touched).toString()));
        if (guilty != null) {
            McFriend.LOGGER.info("   это:        {} | в коридоре: {}", this.getEntityWorld().getBlockState(guilty).getBlock().getName().getString(), (known ? "ДА" : "нет"));
        }
        McFriend.LOGGER.info("   где он:     {} | вбок {} | прошёл {} из {}", new Object[]{String.format("%.2f, %.2f, %.2f", this.getX(), this.getY(), this.getZ()), String.format("%+.2f", side), String.format("%.2f", along), String.format("%.2f", flat)});
        McFriend.LOGGER.info("   высота:     ноги {} | пол отрыва {} | пол посадки {}", new Object[]{String.format("%.2f", this.getY()), String.format("%.2f", takeoff), String.format("%.2f", landing)});
        McFriend.LOGGER.info("   скорость:   оторвался {} | план закладывал {}", String.format("%.3f", this.launchSpeed), String.format("%.3f", planned));
        McFriend.LOGGER.info("   ВЫВОД:      {}", why);
    }

    private void afloat(Move move) {
        if (this.reached(this.route.target(this.step))) {
            ++this.step;
            this.stuck = 0;
            if (this.step >= this.route.size()) {
                this.arrived();
            }
            return;
        }
        if (this.getY() < Terrain.footHeight((BlockView)this.getEntityWorld(), move.from()) - 0.5) {
            McFriend.LOGGER.info(this.label() + "Ходок: сорвался в воду с {} перед прыжком, пересчитываю", move.from().toShortString());
            this.blame(move, "сорвался в воду перед прыжком");
            this.carryOn("сорвался в воду перед прыжком");
            return;
        }
        if (move.kind() == Move.Kind.DROP) {
            this.drive(move);
            return;
        }
        if (++this.stuck > 40) {
            McFriend.LOGGER.info(this.label() + "Ходок: из воды не прыгнуть на {}, пересчитываю", move.to().toShortString());
            this.blame(move, "прыжок из воды");
            this.carryOn("прыжок из воды");
        }
    }

    private void leap(Move move) {
        this.feetOrderedTick = this.age;
        Vec3d landing = Vec3d.ofBottomCenter((Vec3i)move.to());
        double dx = landing.x - this.getX();
        double dz = landing.z - this.getZ();
        double flat = Math.sqrt(dx * dx + dz * dz);
        if (!this.leaping) {
            boolean crooked;
            if (!this.isOnGround()) {
                if (this.isTouchingWater() || this.isInLava()) {
                    this.afloat(move);
                }
                return;
            }
            if (move.kind() == Move.Kind.DROP && this.reached(this.route.target(this.step))) {
                ++this.step;
                this.stuck = 0;
                if (this.step >= this.route.size()) {
                    this.arrived();
                }
                return;
            }
            Vec3d from = Vec3d.ofBottomCenter((Vec3i)move.from());
            if (this.getY() < Terrain.footHeight((BlockView)this.getEntityWorld(), move.from()) - 0.5) {
                McFriend.LOGGER.info(this.label() + "Ходок: сорвался с {} перед прыжком, пересчитываю", move.from().toShortString());
                this.blame(move, "сорвался с кромки перед прыжком");
                this.carryOn("сорвался с кромки перед прыжком");
                return;
            }
            double lineX = landing.x - from.x;
            double lineZ = landing.z - from.z;
            double lineLen = Math.sqrt(lineX * lineX + lineZ * lineZ);
            double ux = lineLen < 1.0E-4 ? 0.0 : lineX / lineLen;
            double uz = lineLen < 1.0E-4 ? 0.0 : lineZ / lineLen;
            double offX = this.getX() - from.x;
            double offZ = this.getZ() - from.z;
            double along = offX * ux + offZ * uz;
            double side = -offX * uz + offZ * ux;
            double edge = Terrain.footingReach((BlockView)this.getEntityWorld(), move.from(), ux, uz) + (double)this.getWidth() / 2.0 - 0.1 - this.maxLeap();
            edge = Math.max(0.0, edge);
            double rise = Terrain.footHeight((BlockView)this.getEntityWorld(), move.to()) - this.getY();
            boolean sliding = move.kind() == Move.Kind.DROP;
            double air = Math.ceil(sliding ? Moves.fallTicks(-rise) : Moves.jumpTicks(rise));
            double ceiling = sliding ? 1.0 / this.body().walkCost() : this.maxLeap();
            boolean enough = flat <= air * ceiling * 0.9;
            boolean bl = crooked = Math.abs(side) > 0.15;
            if ((crooked || !enough) && along < edge) {
                double aimX = from.x + ux * edge;
                double aimZ = from.z + uz * edge;
                this.getMoveControl().moveTo(aimX, from.y, aimZ, 1.0);
                Vec3d edgeTrim = new Vec3d(aimX, from.y + (double)this.getStandingEyeHeight(), aimZ);
                Vec3d eyeNow = new Vec3d(this.getX(), this.getEyeY(), this.getZ());
                if (edgeTrim.distanceTo(eyeNow) < 3.0) {
                    edgeTrim = new Vec3d(eyeNow.x + ux * 3.0, edgeTrim.y, eyeNow.z + uz * 3.0);
                }
                if (!this.lookEye(edgeTrim, false)) {
                    this.getLookControl().lookAt(edgeTrim.x, edgeTrim.y, edgeTrim.z);
                }
                this.trace("К КРОМКЕ до неё " + String.format("%.2f", edge - along), flat);
                return;
            }
            double need = flat / air;
            double have = this.getVelocity().multiply(1.0, 0.0, 1.0).length();
            double landRoom = Math.max(0.0, Terrain.footingReach((BlockView)this.getEntityWorld(), move.to(), ux, uz) + (double)this.getWidth() / 2.0 - 0.1);
            double roomy = (flat + landRoom) / air;
            double speed = flat < 1.0E-4 ? 0.0 : MathHelper.clamp((double)Math.min(Math.max(need, have), roomy), (double)0.15, (double)ceiling);
            float yaw = (float)(MathHelper.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
            this.yaw = yaw;
            this.setBodyYaw(yaw);
            if (!this.lookEye(new Vec3d(this.getX(), this.getEyeY(), this.getZ()).add(Vec3d.fromPolar((float)0.0f, (float)yaw).multiply(4.0)), false)) {
                this.headYaw = yaw;
            }
            this.setVelocity(flat < 1.0E-4 ? 0.0 : dx / flat * speed, sliding ? this.getVelocity().y : 0.42, flat < 1.0E-4 ? 0.0 : dz / flat * speed);
            this.velocityDirty = true;
            this.leaping = true;
            this.airTicks = 0;
            this.leftGround = false;
            this.crashed = false;
            this.launchSpeed = speed;
            if (sliding) {
                ++this.tally.descents;
            } else {
                ++this.tally.jump;
            }
            this.braking = this.mustBrake(ux, uz);
            this.leapX = flat < 1.0E-4 ? 0.0 : dx / flat;
            this.leapZ = flat < 1.0E-4 ? 0.0 : dz / flat;
            this.trace("ОТРЫВ", flat);
            McFriend.LOGGER.info("Ходок: ОТРЫВ {} -> {} | мимо середины {} | вбок {} | лететь {} | скорость {} | полёт {} тиков (было бы 11,0) | тормоз={}", new Object[]{move.from().toShortString(), move.to().toShortString(), String.format("%+.3f", along), String.format("%+.3f", side), String.format("%.2f", flat), String.format("%.3f", speed), String.format("%.1f", air), this.braking});
            return;
        }
        ++this.airTicks;
        this.trace("полёт", flat);
        if (!this.isOnGround()) {
            this.leftGround = true;
        }
        if ((this.isOnGround() || this.isTouchingWater()) && this.airTicks > 2 && this.leftGround) {
            this.leaping = false;
            this.crashed = false;
            if (flat < 0.75) {
                ++this.step;
                this.stuck = 0;
                if (this.step >= this.route.size()) {
                    this.arrived();
                }
            } else {
                ++this.tally.miss;
                McFriend.LOGGER.info(this.label() + "Ходок: промахнулся мимо {}, не долетел {} бл", move.to().toShortString(), String.format("%.1f", flat));
                this.missed = move;
                this.blame(move, "промахнулся мимо посадки");
                if (!this.rejoin()) {
                    this.carryOn("промахнулся мимо посадки");
                }
            }
            return;
        }
        if (this.airTicks > 40) {
            ++this.tally.stuck;
            this.leaping = false;
            McFriend.LOGGER.info(this.label() + "Ходок: завис в воздухе, пересчитываю");
            this.carryOn("завис в воздухе");
            return;
        }
        if (this.horizontalCollision && !this.crashed) {
            this.crashed = true;
            this.crash(move);
            return;
        }
        if (this.crashed) {
            return;
        }
        double ahead = dx * this.leapX + dz * this.leapZ;
        if (ahead > 1.0E-4) {
            double speed = this.braking ? Math.min(this.launchSpeed, ahead / 2.0) : this.launchSpeed;
            Vec3d velocity = this.getVelocity();
            this.setVelocity(this.leapX * speed, velocity.y, this.leapZ * speed);
        }
    }

    public boolean damage(DamageSource source, float amount) {
        if (!this.getEntityWorld().isClient) {
            McFriend.LOGGER.info(this.label() + "Ходок: УРОН {} от «{}» | здоровье {} -> {} | стоял {} | ход {} из {} | в прыжке={}", new Object[]{String.format("%.1f", Float.valueOf(amount)), source.getName(), String.format("%.1f", Float.valueOf(this.getHealth())), String.format("%.1f", Float.valueOf(Math.max(0.0f, this.getHealth() - amount))), this.getBlockPos().toShortString(), this.step, this.route.size(), this.leaping});
        }
        boolean painful = super.damage(source, amount);
        if (painful && !this.getEntityWorld().isClient && this.isAlive() && !this.isSleeping() && !this.withoutConsciousness() && WalkerEntity.damageOffFromBlock(source)) {
            boolean need = !this.fleeing || this.route.isEmpty();
            if (!need && this.goal != null) {
                Hazard danger = Escape.danger((BlockView)this.getEntityWorld());
                need = danger.body(this.goal) < 2 && danger.body(this.getBlockPos()) < 2;
            }
            if (need && (source != DamageSource.WITHER || this.onPrepDanger())) {
                this.retreatOffFromBlock("урон от блока «" + source.getName() + "»");
            }
        }
        return painful;
    }

    private static boolean damageOffFromBlock(DamageSource source) {
        return source == DamageSource.CACTUS
            || source == DamageSource.SWEET_BERRY_BUSH
            || source == DamageSource.HOT_FLOOR
            || source == DamageSource.IN_FIRE
            || source == DamageSource.LAVA
            || source == DamageSource.WITHER && source.getAttacker() == null && source.getSource() == null;
    }

    protected boolean hasWaterDoor() {
        return false;
    }

    private boolean rested() {
        boolean timeTo;
        boolean mayUp;
        int up;
        boolean FEW;
        World level = this.getEntityWorld();
        if (this.bubble != null) {
            boolean whole = level.getBlockState(this.bubble).getBlock() instanceof DoorBlock;
            if (!whole || this.getAir() >= this.getMaxAir()) {
                McFriend.LOGGER.info(this.label() + "Ходок: {} в {} — иду дальше", (whole ? "отдышался" : "пузыря нет"), this.bubble.toShortString());
                this.bubble = null;
                this.bubbleWet = 0;
                this.carryOn("отдышался");
                return false;
            }
            if (this.isSubmergedIn(FluidTags.WATER)) {
                if (++this.bubbleWet > 20) {
                    McFriend.LOGGER.info(this.label() + "Ходок: в пузыре {} голова в воде (воздуха {}) — пузырь не вышел, решаю заново", this.bubble.toShortString(), this.getAir());
                    this.bubble = null;
                    this.bubbleWet = 0;
                    return false;
                }
            } else {
                this.bubbleWet = 0;
            }
            this.hold();
            return true;
        }
        if (!this.hasWaterDoor()) {
            return false;
        }
        if (this.toFull) {
            if (this.getAir() >= this.getMaxAir() || this.isOnGround() && !this.isTouchingWater()) {
                this.toFull = false;
                McFriend.LOGGER.info(this.label() + "Ходок: отдышался наверху ({} из {}) — снова в путь", this.getAir(), this.getMaxAir());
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
        if (!this.isSubmergedIn(FluidTags.WATER)) {
            this.dive = false;
            return false;
        }
        int air = this.getAir();
        BlockPos at = this.getBlockPos();
        int bottom = this.toBottom(at);
        boolean bl = FEW = air < this.getMaxAir() / 3;
        if (!this.dive) {
            int alongPath;
            int move = this.moveToBreather();
            int n = alongPath = move < 0 ? 1000000 : move * 10 + 30;
            if (bottom == 0) {
                boolean ahead;
                boolean bl2 = ahead = this.step < this.route.size();
                if (FEW || ahead && alongPath > air && air < this.getMaxAir() - 20) {
                    return this.bubbleThere(at, air);
                }
                return false;
            }
            if (alongPath <= air) {
                return false;
            }
        }
        int surface = level.getTime() < this.upCloses ? -1 : this.toSurface(at);
        int down = bottom < 0 ? 1000000 : this.airOnPrep(bottom, 0.19);
        int n = up = surface < 0 ? 1000000 : this.airOnPrep(surface, 0.15);
        boolean mayDown = down < 1000000 && down <= air + (this.dive ? 30 : 0);
        boolean bl3 = mayUp = up <= air;
        boolean towardBottom = this.routeDeeper(at) ? mayDown || !mayUp && down < 1000000 && down <= up : down < up && (mayDown || !mayUp);
        int must = towardBottom ? down : up;
        boolean bl4 = timeTo = this.dive || FEW || must < 1000000 && air <= must + 20;
        if (!timeTo) {
            return false;
        }
        if (bottom == 0) {
            return this.bubbleThere(at, air);
        }
        if (towardBottom) {
            if (!this.dive) {
                McFriend.LOGGER.info(this.label() + "Ходок: воздуха {} из {}, до дна {} бл — {}, иду ко дну за пузырём", new Object[]{air, this.getMaxAir(), bottom, mayDown ? "успею" : "не успеть никуда, ко дну ближе"});
                this.dive = true;
            }
            this.towardMiddle();
            Vec3d v = this.getVelocity();
            this.setVelocity(v.x, Math.min(v.y, 0.0), v.z);
            this.knockDownwards();
            return true;
        }
        McFriend.LOGGER.info(this.label() + "Ходок: воздуха {} из {}, до дна {}, до поверхности {} — {}, наверх и дышать до полного", new Object[]{air, this.getMaxAir(), bottom < 0 ? "не найти" : bottom + " бл", surface < 0 ? "не выплыть" : surface + " бл", mayUp ? "ко дну не успею" : "не успеть никуда, наверх ближе"});
        this.dive = false;
        this.toFull = true;
        this.surfacedY = this.getY();
        this.surfacedTick = 0;
        this.up();
        return true;
    }

    private int airOnPrep(int block, double behindTick) {
        return (int)Math.ceil((double)block / behindTick) + 30;
    }

    private int moveToBreather() {
        int last = Math.min(this.route.size(), this.step + 40);
        for (int i = this.step; i < last; ++i) {
            if (!this.breather(this.route.move(i))) continue;
            return i - this.step + 1;
        }
        return -1;
    }

    private boolean routeDeeper(BlockPos at) {
        if (this.route.isEmpty() || this.step >= this.route.size()) {
            return this.goal != null && this.goal.getY() < at.getY();
        }
        int last = Math.min(this.route.size(), this.step + 40);
        for (int i = this.step; i < last; ++i) {
            Move move = this.route.move(i);
            if (move.to().getY() < at.getY()) {
                return true;
            }
            if (!this.breather(move)) continue;
            return false;
        }
        return false;
    }

    private boolean breather(Move move) {
        World level = this.getEntityWorld();
        BlockPos head = move.to().up();
        boolean work = switch (move.kind()) {
            case DIG, BRIDGE, PILLAR, DRY_SHAFT, DOOR -> true;
            default -> false;
        };
        return work || this.doorBecame(move.to()) || level.getFluidState(head).isEmpty() && level.getBlockState(head).getCollisionShape((BlockView)level, head).isEmpty();
    }

    private boolean bubbleThere(BlockPos at, int air) {
        if (this.getEyeY() > (double)at.getY() + 1.9) {
            this.towardMiddle();
            Vec3d v = this.getVelocity();
            this.setVelocity(v.x, Math.min(v.y, 0.0), v.z);
            this.knockDownwards();
            return true;
        }
        if (this.door(at)) {
            McFriend.LOGGER.info(this.label() + "Ходок: воздуха {} из {} — дверь-пузырь в {}", new Object[]{air, this.getMaxAir(), at.toShortString()});
            this.dive = false;
            this.bubble = at;
            this.hold();
            return true;
        }
        this.towardMiddle();
        return true;
    }

    private boolean springyUp() {
        if (!this.isSubmergedIn(FluidTags.WATER) || this.getY() > this.surfacedY + 0.3) {
            this.surfacedY = this.getY();
            this.surfacedTick = 0;
            return false;
        }
        if (++this.surfacedTick <= 20) {
            return false;
        }
        McFriend.LOGGER.info(this.label() + "Ходок: всплываю, а выше не поднимаюсь ({}, воздуха {}) — наверх тут не выплыть, ищу дно", this.getBlockPos().toShortString(), this.getAir());
        this.upCloses = this.getEntityWorld().getTime() + 200L;
        this.toFull = false;
        this.surfacedTick = 0;
        return true;
    }

    private int toBottom(BlockPos at) {
        World level = this.getEntityWorld();
        for (int d = 0; d <= 64; ++d) {
            BlockPos cell = at.down(d);
            if (this.doorBecame(cell)) {
                return d;
            }
            if (!level.getFluidState(cell).isEmpty() || level.getBlockState(cell).getMaterial().isReplaceable()) continue;
            return -1;
        }
        return -1;
    }

    private int toSurface(BlockPos at) {
        World level = this.getEntityWorld();
        for (int n = 0; n < 64; ++n) {
            BlockPos cell = at.up(1 + n);
            if (!level.getFluidState(cell).isEmpty()) continue;
            return level.getBlockState(cell).getCollisionShape((BlockView)level, cell).isEmpty() ? n : -1;
        }
        return -1;
    }

    private void towardMiddle() {
        BlockPos at = this.getBlockPos();
        this.getNavigation().stop();
        this.getMoveControl().moveTo(this.getX(), this.getY(), this.getZ(), 1.0);
        Vec3d v = this.getVelocity();
        this.setVelocity(MathHelper.clamp((double)(((double)at.getX() + 0.5 - this.getX()) * 0.5), (double)-0.1, (double)0.1), v.y, MathHelper.clamp((double)(((double)at.getZ() + 0.5 - this.getZ()) * 0.5), (double)-0.1, (double)0.1));
    }

    private void up() {
        this.towardMiddle();
        this.getJumpControl().setActive();
    }

    private void onPrepSmelter() {
        if (this.isTouchingWater() && this.getFluidHeight(FluidTags.WATER) > 0.4) {
            this.getJumpControl().setActive();
        }
    }

    private void hold() {
        this.getNavigation().stop();
        this.getMoveControl().moveTo(this.getX(), this.getY(), this.getZ(), 1.0);
        Vec3d v = this.getVelocity();
        this.setVelocity(0.0, Math.min(v.y, 0.0), 0.0);
    }

    private boolean doorBecame(BlockPos at) {
        BlockPos below;
        World level = this.getEntityWorld();
        return !(!level.getBlockState(below = at.down()).isSideSolidFullSquare((BlockView)level, below, Direction.UP) || !level.getBlockState(at).getMaterial().isReplaceable() && level.getFluidState(at).isEmpty() || !level.getBlockState(at.up()).getMaterial().isReplaceable() && level.getFluidState(at.up()).isEmpty());
    }

    private boolean door(BlockPos at) {
        World level = this.getEntityWorld();
        List<Box> exit = this.exitFromCell(at);
        for (int strictly = 1; strictly >= 0; --strictly) {
            for (Direction side : Direction.Type.HORIZONTAL) {
                BlockState lower = (BlockState)((BlockState)((BlockState)Blocks.OAK_DOOR.getDefaultState().with((Property)DoorBlock.FACING, (Comparable)side)).with((Property)DoorBlock.OPEN, (Comparable)Boolean.valueOf(true))).with((Property)DoorBlock.HALF, (Comparable)DoubleBlockHalf.LOWER);
                if (this.shutterGrazes(lower, at, List.of(this.getBoundingBox().contract(0.01))) || strictly == 1 && this.shutterGrazes(lower, at, exit)) continue;
                level.setBlockState(at, lower, 3);
                level.setBlockState(at.up(), (BlockState)lower.with((Property)DoorBlock.HALF, (Comparable)DoubleBlockHalf.UPPER), 3);
                this.ownDoor.addLast(at.toImmutable());
                while (this.ownDoor.size() > 16) {
                    this.ownDoor.removeFirst();
                }
                this.swingHand(Hand.MAIN_HAND);
                level.playSound(null, at, lower.getSoundGroup().getPlaceSound(), SoundCategory.BLOCKS, 1.0f, 1.0f);
                return true;
            }
        }
        return false;
    }

    private List<Box> exitFromCell(BlockPos at) {
        int dx = 0;
        int dz = 0;
        for (int i = this.step; i < Math.min(this.route.size(), this.step + 4) && dx == 0 && dz == 0; ++i) {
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

    private List<Box> stripeExit(BlockPos at, int dx, int dz) {
        ArrayList<Box> zones2 = new ArrayList<Box>();
        double x = at.getX();
        double y = at.getY();
        double z = at.getZ();
        double floor2 = (double)this.getWidth() / 2.0;
        if (dx != 0) {
            zones2.add(new Box(dx < 0 ? x : x + 1.0 - floor2, y, z + 0.5 - floor2, dx < 0 ? x + floor2 : x + 1.0, y + 2.0, z + 0.5 + floor2));
        }
        if (dz != 0) {
            zones2.add(new Box(x + 0.5 - floor2, y, dz < 0 ? z : z + 1.0 - floor2, x + 0.5 + floor2, y + 2.0, dz < 0 ? z + floor2 : z + 1.0));
        }
        return zones2;
    }

    private boolean shutterGrazes(BlockState lower, BlockPos at, List<Box> boxes) {
        for (Box shutter : lower.getCollisionShape((BlockView)this.getEntityWorld(), at).offset((double)at.getX(), (double)at.getY(), (double)at.getZ()).getBoundingBoxes()) {
            Box top = shutter.offset(0.0, 1.0, 0.0);
            for (Box toward : boxes) {
                if (!shutter.intersects(toward) && !top.intersects(toward)) continue;
                return true;
            }
        }
        return false;
    }

    private void shutterWithRoad(Move move) {
        BlockPos at;
        World level = this.getEntityWorld();
        BlockState there = level.getBlockState(at = this.getBlockPos());
        if (!there.isOf(Blocks.OAK_DOOR)) {
            return;
        }
        BlockPos lowerWhere = there.get((Property)DoorBlock.HALF) == DoubleBlockHalf.UPPER ? at.down() : at;
        BlockState lower = level.getBlockState(lowerWhere);
        if (!lower.isOf(Blocks.OAK_DOOR) || !this.ownDoor.contains(lowerWhere)) {
            return;
        }
        int dx = Integer.signum(move.to().getX() - at.getX());
        int dz = Integer.signum(move.to().getZ() - at.getZ());
        if (dx == 0 && dz == 0) {
            return;
        }
        List<Box> exit = this.stripeExit(lowerWhere, dx, dz);
        if (!this.shutterGrazes(lower, lowerWhere, exit)) {
            return;
        }
        List<Box> body = List.of(this.getBoundingBox().contract(0.01));
        for (Direction side : Direction.Type.HORIZONTAL) {
            BlockState other = (BlockState)lower.with((Property)DoorBlock.FACING, (Comparable)side);
            if (this.shutterGrazes(other, lowerWhere, exit) || this.shutterGrazes(other, lowerWhere, body)) continue;
            level.setBlockState(lowerWhere, other, 3);
            level.setBlockState(lowerWhere.up(), (BlockState)other.with((Property)DoorBlock.HALF, (Comparable)DoubleBlockHalf.UPPER), 3);
            McFriend.LOGGER.info(this.label() + "Ходок: створка двери в {} на дороге ({} {}) — повернул дверь", new Object[]{lowerWhere.toShortString(), move.kind(), move.to().toShortString()});
            return;
        }
    }

    private boolean dryShaft(Move move) {
        BlockPos at = move.from();
        World level = this.getEntityWorld();
        if (!at.equals(this.mineWhere)) {
            this.mineWhere = at;
            this.mineStep = 0;
            this.minePause = 0;
        }
        if (this.mineStep == 0) {
            if (level.getBlockState(at).isAir() && level.getBlockState(at.up()).isAir()) {
                this.mineStep = 3;
                return false;
            }
            Vec3d middle = Vec3d.ofBottomCenter((Vec3i)at);
            if (!this.doorBecame(at)) {
                McFriend.LOGGER.info(this.label() + "Ходок: сухая шахта в {} — двери не на что встать, пересчитываю", at.toShortString());
                this.carryOn("сухая шахта: двери не на что встать");
                return true;
            }
            if (!this.door(at)) {
                this.getMoveControl().moveTo(middle.x, this.getY(), middle.z, 0.5);
                return true;
            }
            McFriend.LOGGER.info(this.label() + "Ходок: сухая шахта в {} — дверь-пузырь, обкладываю землёй", at.toShortString());
            this.mineStep = 1;
            this.minePause = 0;
            this.hold();
            return true;
        }
        if (this.mineStep == 1) {
            this.hold();
            if (++this.minePause < Settings.get().layPause()) {
                return true;
            }
            this.minePause = 0;
            List<BlockPos> wall2 = Moves.shaftWalls((BlockView)level, at);
            if (!wall2.isEmpty()) {
                BlockPos wall = wall2.get(0);
                BlockState ground = Blocks.DIRT.getDefaultState();
                level.setBlockState(wall, ground, 3);
                this.swingHand(Hand.MAIN_HAND);
                level.playSound(null, wall, ground.getSoundGroup().getPlaceSound(), SoundCategory.BLOCKS, 1.0f, 0.8f);
                if (!this.lookEye(Vec3d.ofCenter((Vec3i)wall), true)) {
                    this.getLookControl().lookAt(Vec3d.ofCenter((Vec3i)wall));
                }
                return true;
            }
            level.removeBlock(at, false);
            if (level.getBlockState(at.up()).getBlock() instanceof DoorBlock) {
                level.removeBlock(at.up(), false);
            }
            this.mineStep = 2;
            return true;
        }
        if (this.mineStep == 2) {
            if (!level.getFluidState(at).isEmpty() || !level.getFluidState(at.up()).isEmpty()) {
                McFriend.LOGGER.info(this.label() + "Ходок: сухая шахта в {} — натекло, ещё раз", at.toShortString());
                this.mineStep = 0;
                return true;
            }
            McFriend.LOGGER.info(this.label() + "Ходок: сухая шахта в {} — сухо, копаю дно", at.toShortString());
            this.mineStep = 3;
        }
        return false;
    }

    private void report() {
        World world;
        if (++this.sinceReport < 10 || !((world = this.getEntityWorld()) instanceof ServerWorld)) {
            return;
        }
        ServerWorld server = (ServerWorld)world;
        this.sinceReport = 0;
        RouteReport report = new RouteReport(this.getEntityId(), this.route.positions(), WalkerEntity.kinds(this.route), this.step, this.goal, 0, this.searchMillis, this.searchCells);
        for (ServerPlayerEntity player : server.getPlayers()) {
            if (!(player.squaredDistanceTo((Entity)this) < 4096.0)) continue;
            Platform.get().sendToPlayer((ServerPlayerEntity)player, (CustomPayload)report);
        }
    }

    private static List<Integer> kinds(Route route) {
        ArrayList<Integer> out = new ArrayList<Integer>(route.size());
        for (Move move : route.moves()) {
            out.add(move.kind().ordinal());
        }
        return out;
    }

    static {
        AFTER_TRANSFER_GO = true;
        standAWhileOnPrepWall = new ConcurrentHashMap<UUID, Predicate<Move>>();
        WAY_ANGRY = 6;
    }

    public static enum Mode {
        FULL("полный"),
        DIRECTION("по направлению");

        private final String name;

        private Mode(String name) {
            this.name = name;
        }

        public String label() {
            return this.name;
        }
    }

    public static final class Tally {
        public int jump;
        public int descents;
        public int miss;
        public int crashed;
        public int stuck;
        public final Map<String, Integer> recount = new TreeMap<String, Integer>();
    }

    private record LeapFailure(int times, long until) {
    }
}

