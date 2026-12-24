/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;

import net.donila.friend.module.emotecraft.BoryaGesture;
import net.donila.friend.module.emotecraft.EmotecraftModule;
import net.donila.friend.module.FriendModules;
import net.minecraft.util.Util;
import net.minecraft.network.MessageType;
import net.donila.friend.shim.ItemOwner;
import net.donila.friend.shim.RemovalReason;
import net.donila.friend.shim.Angles;
import net.minecraft.text.TranslatableText;

import java.lang.invoke.LambdaMetafactory;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.debug.ActionLog;
import net.donila.friend.debug.Panel;
import net.donila.friend.debug.WeatherPanel;
import net.donila.friend.debug.FromWhere;
import net.donila.friend.diary.Diary;
import net.donila.friend.diary.When;
import net.donila.friend.diary.Where;
import net.donila.friend.drop.Drops;
import net.donila.friend.entity.OwnLoading;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.entity.BoryaSack;
import net.donila.friend.entity.Appearance;
import net.donila.friend.face.Eyes;
import net.donila.friend.face.Faced;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeEvents;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.item.FormerOwnerPickaxe;
import net.donila.friend.meter.Meter;
import net.donila.friend.meter.Meters;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.mind.Settings;
import net.donila.friend.move.Danger;
import net.donila.friend.move.Move;
import net.donila.friend.move.Moves;
import net.donila.friend.move.Terrain;
import net.donila.friend.note.Notes;
import net.donila.friend.perception.Ears;
import net.donila.friend.perception.Weather;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.skills.BranchPoints;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.talk.Bubble;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Met;
import net.donila.friend.talk.Remark;
import net.donila.friend.talk.Said;
import net.donila.friend.talk.Speaks;
import net.donila.friend.talk.Talk;
import net.donila.friend.talk.TalkPanel;
import net.donila.friend.task.Ashore;
import net.donila.friend.task.Boom;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Faint;
import net.donila.friend.task.Fear;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.RainTalk;
import net.donila.friend.task.Shelter;
import net.donila.friend.task.Sights;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.SeasonalWork;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Task;
import net.donila.friend.task.Tasks;
import net.donila.friend.task.Teleport;
import net.donila.friend.task.TiredTalk;
import net.donila.friend.task.Watched;
import net.donila.friend.task.Water;
import net.donila.friend.task.Wood;
import net.donila.friend.task.Throws;
import net.donila.friend.task.Hunger;
import net.donila.friend.task.HoldsFish;
import net.donila.friend.task.LongRun;
import net.donila.friend.task.OtherWorld;
import net.donila.friend.task.WalledIn;
import net.donila.friend.task.BlockStock;
import net.donila.friend.task.WoodStock;
import net.donila.friend.task.IronStock;
import net.donila.friend.task.Inventory;
import net.donila.friend.task.HomeBuilding;
import net.donila.friend.task.Pickaxe;
import net.donila.friend.task.Underground;
import net.donila.friend.task.Eat;
import net.donila.friend.task.ShowsOre;
import net.donila.friend.task.Received;
import net.donila.friend.task.Building;
import net.donila.friend.task.Buildings;
import net.donila.friend.task.LooksOver;
import net.donila.friend.task.Separation;
import net.donila.friend.task.Grove;
import net.donila.friend.task.Fish;
import net.donila.friend.task.OwnMine;
import net.donila.friend.task.Gear;
import net.donila.friend.task.Cramped;
import net.donila.friend.task.AtEntrance;
import net.donila.friend.task.Flower;
import net.donila.friend.task.Flowers;
import net.donila.friend.task.Valuables;
import net.donila.friend.task.Mine;
import net.donila.friend.wheel.Wheel;
import net.donila.friend.wood.Request;
import net.minecraft.block.BlockState;
import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.control.BodyControl;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandler;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectType;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.thrown.PotionEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PickaxeItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtElement;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.tag.Tag;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.entity.MovementType;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.TeleportTarget;
import net.minecraft.world.World;
import net.minecraft.world.event.listener.EntityGameEventHandler;
import net.minecraft.world.event.listener.GameEventListener;

public class BoryaEntity
extends WalkerEntity
implements Faced,
Speaks {
    private static final TrackedData<NbtCompound> FACE = DataTracker.registerData(BoryaEntity.class, (TrackedDataHandler)TrackedDataHandlerRegistry.TAG_COMPOUND);
    private final Eyes eyes = new Eyes((MobEntity)this, FACE).headOwn(false);
    private static final TrackedData<NbtCompound> SAYS = DataTracker.registerData(BoryaEntity.class, (TrackedDataHandler)TrackedDataHandlerRegistry.TAG_COMPOUND);
    private static final TrackedData<Integer> VEIN = DataTracker.registerData(BoryaEntity.class, (TrackedDataHandler)TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Float> VEIN_HOLD = DataTracker.registerData(BoryaEntity.class, (TrackedDataHandler)TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Integer> LIE = DataTracker.registerData(BoryaEntity.class, (TrackedDataHandler)TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> SHOWS = DataTracker.registerData(BoryaEntity.class, (TrackedDataHandler)TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> LOOKS = DataTracker.registerData(BoryaEntity.class, (TrackedDataHandler)TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> TIGHT = DataTracker.registerData(BoryaEntity.class, (TrackedDataHandler)TrackedDataHandlerRegistry.BOOLEAN);
    private int crampedTo;
    private int faultTick = -1000;
    private int inspectsTo;
    private static final TrackedData<Float> HUNT = DataTracker.registerData(BoryaEntity.class, (TrackedDataHandler)TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<ItemStack> HAND_LIGHT = DataTracker.registerData(BoryaEntity.class, TrackedDataHandlerRegistry.ITEM_STACK);
    private BoryaGesture gesture;
    private int gestureStartedAt;
    private int gestureUntil;
    private final MusicReaction music = new MusicReaction();
    private final Bubble bubble = new Bubble((MobEntity)this, SAYS);
    private final Said said = new Said();
    private final Met met = new Met();
    private Identifier ordered2;
    private long orderedWhen;
    private boolean crouch;
    private static final double SHIFT = 0.5;
    private Vec3d whereCrouch;
    private boolean sneaks;
    ChunkPos ticketWhere;
    int ticketRadius;
    private boolean inShieldNow;
    private static final double DUST_OFF_FROM = 0.1;
    private long shieldCannotTo;
    private String shieldWhere;
    private long releaseIn = -4611686018427387904L;
    private static final java.util.UUID SHIELD_SLOW = java.util.UUID.fromString("6f9a2c10-3b4d-4e5f-8a9b-0c1d2e3f4a5b");
    private final ArrayDeque<UUID> arrowInHim = new ArrayDeque();
    private long blastIn = -1000L;
    public static final float POTIONS_WEAKER = 2.5f;
    private long painIn = -4611686018427387904L;
    private boolean burns;
    public static final int NOT_TO_TALK = 60;
    private final Meters meters = Meters.forBorya(Settings.get().satietyPerMinute(), Settings.get().attentionPerMinute(), Settings.get().energyPerMinute());
    private final Tiredness tired = new Tiredness();
    private final TiredTalk aboutTired = new TiredTalk();
    private boolean faintSaved;
    private List<BlockPos> burrowOpens = List.of();
    private List<BlockPos> burrowEntrance = List.of();
    private boolean burrowStands;
    private BlockPos waitNightsBy;
    private long wokeHimIn = -1L;
    private boolean wokeHimToMorning;
    private boolean wokeHimWithoutStrength;
    private final Object grumbling = new Object();
    private PlayerEntity grumblingOnPrep;
    private static final double GRUMBLING_FAR = 16.0;
    private int hitInSleep2;
    private long hitInSleepWith = -1L;
    private long hurtTo = -1L;
    public static final long HIT_WINDOW = 2400L;
    private final net.donila.friend.module.PlayerHits playerHits = new net.donila.friend.module.PlayerHits();
    private long nextHitRemark;
    private UUID poutsOnPrep;
    private long poutsTo = -1L;
    private long hurtBehindWallTo = -1L;
    private long hurtBehindMinesTo = -1L;
    private long hurtBehindWaterTo = -1L;
    private long hurtBehindFurnaceTo = -1L;
    private UUID pushedWho;
    private long pushedIn = -4611686018427387904L;
    private PlayerEntity changeDueWhomDat;
    private long changeDueIn = -1L;
    private static final double CHANGE_DUE_TOOK_OUT = 3.5;
    private static final int CHANGE_DUE_GETTING_UP = 6;
    private static final int CHANGE_DUE_WAIT = 160;
    private static final double CHANGE_DUE_CAUGHT_UP = 16.0;
    private static final int CHANGE_DUE_CAUGHT_UP_TICK = 200;
    private long changeDueCaughtUpWith = -1L;
    private Identifier youWillComeKind;
    private PlayerEntity youWillComeWhomDat;
    private long youWillComeTo = -1L;
    public static final double YOU_WILL_COME_NEAREST = 5.0;
    private static final long NOT_CAUGHT_UP_REMEMBERS = 2400L;
    private Vec3d lookOnPrep;
    private Object lookWhose;
    private long lookWaitTo;
    private boolean lookBegan;
    private Object answer = new Object();
    private PlayerEntity answer4;
    private long answerWith = -1L;
    private long answerArrived = -1L;
    private long answerIn = -1L;
    static final int ANSWER_WAIT = 200;
    static final int LOOK_ANSWER = 20;
    static final int LOOK_NOT_LONG = 40;
    private static final double JUMP_WITHOUT_FLIGHT = 16.0;
    private Lines.Phrase youDatPhrase;
    private PlayerEntity youDatWho;
    private long youDatWith = -1L;
    private long youDatArrived = -1L;
    static final double YOU_DAT_NEARBY = 12.0;
    static final int AFTER_BRAWL_LOOK = 30;
    static final int AFTER_BRAWL_NOT_LONG = 60;
    private PlayerEntity afterBrawlWho;
    private long afterBrawlWith;
    private long afterBrawlArrived = -1L;
    private boolean afterBrawlSay;
    private boolean blewPastSay;
    private final Throws throwName2 = new Throws();
    // 1.16.5: кастомный тип урона не регистрируется — сдачиУдар() использует DamageSource.mobAttack.
    private static final float CHANGE_DUE_DAMAGE = 1.0f;
    private BlockPos walled;
    private UUID walledWho;
    private static final float VEIN_PULSE = 0.4f;
    private static final float VEIN_GOES_OUT = 0.2f;
    private static final int VEIN_ANGRY = 100;
    private int veinKnow = -1;
    private long veinWith;
    private float veinHold;
    private static final double LYING_LENGTH = 2.0;
    private static final double LYING_ASIDE = 0.35;
    private static final double LYING_EARS = 0.1;
    private boolean inBed;
    private long angryRefusalTo = -1L;
    private boolean perished;
    private long sufferedIn = -4611686018427387904L;
    static final int HEALS_AFTER = 200;
    static final int HEALS_EVERY = 80;
    private SeeOff conduct = SeeOff.NO;
    private String answerConduct = "";
    private boolean refusalConduct;
    private final Gear gear = new Gear();
    private final Underground underGround = new Underground();
    private final Pickaxe pickaxe = new Pickaxe();
    private final Buildings building22 = new Buildings();
    private final OtherWorld otherWorld = new OtherWorld();
    private boolean fromWritten;
    private final Inventory inventory = new Inventory();
    private final BlockStock stockBlock = new BlockStock();
    private final WoodStock stockTree = new WoodStock();
    private final IronStock stockIron = new IronStock();
    private final Grove grove = new Grove();
    private boolean fightHim;
    private boolean throwName;
    private int levelNShowTo;
    private final Notes notes = new Notes();
    public static final String GAVE = "игрок дал";
    public static final String WILL_SAY = "сказал игроку";
    public static final String WILL_SAY_BEAST_PLAYER = "сказал зверю игрока";
    public static final String WILL_SAY_BEAST = "сказал зверю";
    public static final String WILL_SAY_ABOUT_IT_SKY = "сказал про небо";
    public static final String THROW_TALK = "бросил разговор";
    public static final String WILL_SAY_ABOUT_IT_THUNDER = "сказал про грохот";
    public static final String FLINCH = "вздрогнул";
    public static final String FAINT = "обморок";
    public static final String PERISHED = "без сознания";
    public static final String TNT_PLAYER = "игрок поджёг динамит";
    private final EntityGameEventHandler<Ears> ears = new EntityGameEventHandler((GameEventListener)new Ears((Entity)this));
    private final Enemies enemy = new Enemies();
    private final Watched watched = new Watched();
    private final HomeMemory home = new HomeMemory();
    private final BoryaBed bed = new BoryaBed();
    private final HomeEvents eventHome = new HomeEvents();
    private final Water water = new Water();
    private final Weather weather = new Weather();
    private final Mine mine = new Mine();
    private final Separation parting = new Separation();
    private final LongRun longRun = new LongRun();
    private final Flowers flowers = new Flowers();
    private final Valuables valuable = new Valuables();
    private final Hunger hunger = new Hunger();
    private final Fish fish = new Fish();
    private final OwnMine ownMine = new OwnMine();
    private final ArrayDeque<Vec3d> youWas = new ArrayDeque();
    private UUID youWasWho;
    private boolean behindMeFar;
    public static final double FAR_OFF_FROM_HOME = 100.0;
    public static final double HOME_NEARBY = 32.0;
    private final Shelter sheltered2 = new Shelter();
    private final RainTalk aboutRain = new RainTalk();
    private final Diary diary = new Diary();
    private static final int GATHER_EVERY = 10;
    private int sinceGathered;
    private final Map<String, Wants> wants;
    private Request firewood;
    private UUID foundFood;
    private long foundFoodWith;
    private boolean foundFoodBehindMe;
    private boolean foundFoodCalledOver;
    private boolean byHome;
    private boolean homeAlongButton;
    private boolean homeParted;
    private boolean greet;
    private boolean homeSteppedTo;
    private long helpNotMust;
    private boolean wasOccupied;
    public static final double LISTEN2 = 24.0;
    public static volatile boolean HIT_NOT_KNOCKS_OFF_HOME;
    static final double SHORT_FAR = 64.0;
    static final double SHORT_OFF_FROM_HOME = 32.0;
    private String firewoodRefusal;
    public static final String REFUSAL_RAIN = "дождь";
    public static final String REFUSAL_TIRED = "устал";
    private String foodRefusal;
    private static final double HOME_RETURN_NEAREST = 20.0;
    private boolean wasNearby;
    private boolean onFootAfterDeaths;
    private int yourDeaths;
    private PickedUp pickedUp;
    private final ArrayDeque<PickedUp> picksUp;
    static final int REMEMBERS_PICKS_UP = 32;
    private static final int EVERY = 5;
    private int sinceShown;
    public static final String BEHIND_ME = "ходить за мной";
    public static final String FROM_CHEST = "брать из моих сундуков";
    public static final String LLM = "говорить через ЛЛМ";
    private final Map<String, Boolean> switches;
    private BlockPos behindMePlace;
    private long behindMeWith;
    private final HomeBuilding homeBuilding = new HomeBuilding();
    private final Tasks tasks;
    private boolean ordered;
    private int trip;
    private boolean hurry;
    private boolean caughtUp;
    private boolean runsAway;
    private boolean runOffFromAngry;
    private BlockPos aimedIn;
    private long aimedWhen;
    private BlockPos brokeWhere;
    private long brokeWhen;
    private int standsOnPrepSoundTo;
    static final double ANGRY_FAR = 48.0;
    private boolean swimming;
    private boolean building3;
    private boolean buildingIfNo;
    private boolean digBehindBlock;
    private final Building building2;
    private long swimmingTo;
    private boolean digging;
    private boolean withoutShovel;
    private boolean underOneself;
    private boolean underGroundDig;
    private boolean onFoot;
    private static final double UNDER_GROUND_TOWARD_YOU_DAT = 8.0;
    private long upWaitWith;
    private static final long UP_WAIT = 600L;
    private int circleWithoutSense;
    private long circleNearestTick;
    private static final int SPACE = 64;

    public BoryaEntity(EntityType<? extends BoryaEntity> type, World level) {
        super(type, level);
        this.diary.situation(() -> {
            Diary.Situation situation;
            World patt0$temp = this.getEntityWorld();
            if (patt0$temp instanceof ServerWorld) {
                ServerWorld world3 = (ServerWorld)patt0$temp;
                situation = new Diary.Situation(Where.word(world3, this.getBlockPos()), When.word((World)world3, this.getBlockPos()));
            } else {
                situation = Diary.Situation.NOT_KNOW;
            }
            return situation;
        });
        this.wants = new HashMap<String, Wants>();
        this.helpNotMust = -2L;
        this.firewoodRefusal = "";
        this.foodRefusal = "";
        this.yourDeaths = -1;
        this.picksUp = new ArrayDeque();
        this.switches = new LinkedHashMap<String, Boolean>();
        this.switches.put(BEHIND_ME, false);
        this.switches.put(FROM_CHEST, false);
        this.switches.put(LLM, false);
        this.tasks = Tasks.forBorya(this.homeBuilding);
        this.aimedWhen = -1L;
        this.brokeWhen = -1L;
        this.standsOnPrepSoundTo = -1073741824;
        this.building2 = new Building();
        this.swimmingTo = Long.MIN_VALUE;
        this.upWaitWith = -1L;
        this.circleNearestTick = Long.MIN_VALUE;
    }

    @Override
    public Eyes eyes() {
        return this.eyes;
    }

    public int getMaxLookYawChange() {
        return this.eyes != null && this.eyes.placesHead() ? this.eyes.getHeadRotSpeed() : super.getMaxLookYawChange();
    }

    @Override
    protected boolean lookEye(Vec3d whereTo, boolean work) {
        this.eyes.feet(whereTo, work);
        return true;
    }

    public boolean show3() {
        return (Boolean)this.dataTracker.get(SHOWS);
    }

    public void show2(boolean yes) {
        this.dataTracker.set(SHOWS, yes);
    }

    public boolean cramped() {
        return (Boolean)this.dataTracker.get(TIGHT);
    }

    public boolean isPushable() {
        return !this.cramped() && super.isPushable();
    }

    public boolean canHit() {
        return !this.cramped() && super.canHit();
    }

    protected void pushAway(Entity entity) {
        if (!this.cramped()) {
            super.pushAway(entity);
        }
    }

    public boolean inspects() {
        return (Boolean)this.dataTracker.get(LOOKS);
    }

    public void inspects2() {
        this.inspectsTo = this.age + 2;
        if (!((Boolean)this.dataTracker.get(LOOKS)).booleanValue()) {
            this.dataTracker.set(LOOKS, true);
        }
    }

    protected BodyControl createBodyControl() {
        return new BodyControl((MobEntity)this){
            private int headStands;
            private float headWhere;

            public void tick() {
                BoryaEntity ya = BoryaEntity.this;
                double dx = ya.getX() - ya.prevX;
                double dz = ya.getZ() - ya.prevZ;
                float bound = ya.getMaxHeadRotation();
                if (dx * dx + dz * dz > 2.500000277905201E-7) {
                    ya.bodyYaw = ya.getYaw(0.0f);
                    this.headWhere = ya.headYaw = Angles.clampAngle((float)ya.headYaw, (float)ya.bodyYaw, (float)bound);
                    this.headStands = 0;
                    return;
                }
                if ((ya.getPassengerList().isEmpty() ? null : ya.getPassengerList().get(0)) instanceof MobEntity) {
                    return;
                }
                if (ya.inspects()) {
                    ya.bodyYaw = Angles.clampAngle((float)ya.bodyYaw, (float)ya.headYaw, (float)(bound - 10.0f));
                    this.headWhere = ya.headYaw;
                    this.headStands = 0;
                    return;
                }
                if (Math.abs(ya.headYaw - this.headWhere) > 15.0f) {
                    this.headStands = 0;
                    this.headWhere = ya.headYaw;
                    ya.bodyYaw = Angles.clampAngle((float)ya.bodyYaw, (float)ya.headYaw, (float)bound);
                } else if (++this.headStands > 10) {
                    float share2 = MathHelper.clamp((float)((float)(this.headStands - 10) / 10.0f), (float)0.0f, (float)1.0f);
                    ya.bodyYaw = Angles.clampAngle((float)ya.bodyYaw, (float)ya.headYaw, (float)(bound * (1.0f - share2)));
                }
            }
        };
    }

    public float huntStrength() {
        return ((Float)this.dataTracker.get(HUNT)).floatValue();
    }

    public void huntStrength(float STRENGTH) {
        if (Math.abs(((Float)this.dataTracker.get(HUNT)).floatValue() - STRENGTH) >= 0.02f) {
            this.dataTracker.set(HUNT, Float.valueOf(STRENGTH));
        }
    }

    @Override
    public Bubble bubble() {
        return this.bubble;
    }

    public Said said() {
        return this.said;
    }

    public Met met() {
        return this.met;
    }

    public void crouch(boolean must) {
        if (must && !this.crouch) {
            this.whereCrouch = this.getPos();
        }
        this.crouch = must;
    }

    public void sneaks(boolean must) {
        this.sneaks = must;
    }

    @Override
    protected boolean crouch() {
        if (this.sneaks || this.building22.crouch()) {
            return true;
        }
        if (this.crouch && this.whereCrouch != null && this.getPos().squaredDistanceTo(this.whereCrouch) > 0.25) {
            this.crouch = false;
        }
        return this.crouch;
    }

    public void ordered2(Identifier kind) {
        this.ordered2 = kind;
        this.orderedWhen = this.getEntityWorld().getTime();
    }

    public Identifier ordered2() {
        Identifier kind = this.ordered2;
        this.ordered2 = null;
        if (kind != null && this.getEntityWorld().getTime() - this.orderedWhen > 100L) {
            return null;
        }
        return kind;
    }

    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(FACE, Eyes.began());
        this.dataTracker.startTracking(SAYS, Bubble.began());
        this.dataTracker.startTracking(VEIN, 0);
        this.dataTracker.startTracking(VEIN_HOLD, Float.valueOf(0.0f));
        this.dataTracker.startTracking(LIE, -1);
        this.dataTracker.startTracking(SHOWS, false);
        this.dataTracker.startTracking(HUNT, Float.valueOf(0.0f));
        this.dataTracker.startTracking(LOOKS, false);
        this.dataTracker.startTracking(TIGHT, false);
        this.dataTracker.startTracking(HAND_LIGHT, ItemStack.EMPTY);
    }

    /** Synchronizes the appearance of an item held from the bag. */
    public boolean setHandLight(ItemStack light) {
        ItemStack previous = this.dataTracker.get(HAND_LIGHT);
        if (previous.getItem() == light.getItem()) return false;
        this.dataTracker.set(HAND_LIGHT, light);
        return previous.isEmpty() && !light.isEmpty();
    }

    @Override
    public ItemStack getEquippedStack(EquipmentSlot slot) {
        ItemStack equipped = super.getEquippedStack(slot);
        if (slot == EquipmentSlot.OFFHAND && equipped.isEmpty() && this.getEntityWorld().isClient() && this.isAlive()) {
            return this.dataTracker.get(HAND_LIGHT);
        }
        return equipped;
    }

    @Override
    public Iterable<ItemStack> getItemsHand() {
        if (this.getEntityWorld().isClient() && !this.dataTracker.get(HAND_LIGHT).isEmpty()) {
            return java.util.Arrays.asList(this.getEquippedStack(EquipmentSlot.MAINHAND), this.getEquippedStack(EquipmentSlot.OFFHAND));
        }
        return super.getItemsHand();
    }

    @Override
    public void move(MovementType type, Vec3d motion) {
        if (type == MovementType.SELF && (motion.x != 0.0 || motion.z != 0.0) && this.staysDry()
                && this.entersRain(motion)) {
            Vec3d velocity = this.getVelocity();
            if (motion.x != 0.0 && !this.entersRain(new Vec3d(motion.x, motion.y, 0.0))) {
                motion = new Vec3d(motion.x, motion.y, 0.0);
                this.setVelocity(velocity.x, velocity.y, 0.0);
            } else if (motion.z != 0.0 && !this.entersRain(new Vec3d(0.0, motion.y, motion.z))) {
                motion = new Vec3d(0.0, motion.y, motion.z);
                this.setVelocity(0.0, velocity.y, velocity.z);
            } else {
                motion = new Vec3d(0.0, motion.y, 0.0);
                this.setVelocity(0.0, velocity.y, 0.0);
            }
        }
        super.move(type, motion);
    }

    private boolean staysDry() {
        return !this.getEntityWorld().isClient && this.getEntityWorld().isRaining() && !this.hasVehicle()
            && !this.fleeing() && !this.getsOut()
            && !this.inRain(this.getBlockPos(), Weather.head(this));
    }

    private boolean entersRain(Vec3d motion) {
        int samples = Math.max(1, (int)Math.ceil(Math.max(Math.abs(motion.x), Math.abs(motion.z)) * 4.0));
        for (int step = 1; step <= samples; step++) {
            double progress = (double)step / samples;
            double x = this.getX() + motion.x * progress;
            double y = this.getY() + motion.y * progress;
            double z = this.getZ() + motion.z * progress;
            BlockPos feet = new BlockPos(x, y, z);
            BlockPos head = new BlockPos(x, y + this.getHeight(), z);
            if (this.inRain(feet, head)) return true;
        }
        return false;
    }

    private boolean inRain(BlockPos feet, BlockPos head) {
        return this.getEntityWorld().hasRain(feet) || this.getEntityWorld().hasRain(head);
    }

    private float headBeforeBoatPosition;

    @Override
    public double getHeightOffset() {
        return this.getVehicle() instanceof BoatEntity ? -0.35 : super.getHeightOffset();
    }

    // Vanilla repositions the rider after tick() and aligns the head with the hull.
    @Override
    public void tickRiding() {
        super.tickRiding();
        Entity vehicle = this.getVehicle();
        if (vehicle instanceof BoatEntity) {
            float yaw = vehicle.getYaw(0.0F);
            float limit = this.getMaxHeadRotation();
            this.setHeadYaw(yaw + MathHelper.clamp(MathHelper.wrapDegrees(this.headBeforeBoatPosition - yaw), -limit, limit));
        }
    }

    @Override
    public void tick() {
        try {
            this.tickSelf();
        }
        catch (RuntimeException fault) {
            this.faultInTick(fault);
        }
        this.headBeforeBoatPosition = this.getHeadYaw();
    }

    private void tickSelf() {
        super.tick();
        if (this.notInOwnWorld()) {
            return;
        }
        if (!this.getEntityWorld().isClient && this.age > this.inspectsTo && ((Boolean)this.dataTracker.get(LOOKS)).booleanValue()) {
            this.dataTracker.set(LOOKS, false);
        }
        if (!this.getEntityWorld().isClient && this.age % 5 == 0 && Cramped.narrow(this.getEntityWorld(), this.getBlockPos()) && Cramped.underGround(this.getEntityWorld(), this.getBlockPos()) && this.getEntityWorld().getClosestPlayer(this.getX(), this.getY(), this.getZ(), 8.0, who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2)) != null) {
            this.crampedTo = this.age + 40;
        }
        if (!this.getEntityWorld().isClient) {
            boolean cramped = this.age < this.crampedTo;
            if (cramped != ((Boolean)this.dataTracker.get(TIGHT)).booleanValue()) {
                // TIGHT зарегистрирован как BOOLEAN: писать сюда 1/0 нельзя —
                // это приводит к ClassCastException при чтении тесно().
                this.dataTracker.set(TIGHT, Boolean.valueOf(cramped));
            }
        }
        this.eyes.tick();
        this.bubble.tick();
        if (!this.getEntityWorld().isClient) FriendModules.tick(this);
        if (!this.getEntityWorld().isClient && this.age % 10 == 0 && this.withoutDoes() && !this.isSleeping()
                && !this.inFaint() && !this.dangerous() && this.getTarget() == null) {
                this.music.listen(this);
            }
        if (!this.getEntityWorld().isClient && this.angry() && this.age % 100 == 0 && !this.bubble.say() && !this.isSleeping()) {
            this.vein(1.2f);
        }
        if (!this.getEntityWorld().isClient) {
            long now2 = this.getEntityWorld().getTime();
            boolean angry = now2 < this.hurtTo && this.isAlive() && !this.isSleeping() && !this.inFaint();
            Task task2 = this.tasks.current();
            boolean important = this.bubble.say() || task2 instanceof Boom || task2 instanceof Fear;
            this.eyes.angry2(angry ? (float)(this.hurtTo - now2) / 20.0f : 0.0f, important);
        }
        if (!this.getEntityWorld().isClient && this.isAlive()) {
            OwnLoading.hold(this);
        }
        if (!this.getEntityWorld().isClient && this.isLeashed()) {
            this.detachLeash(true, true);
        }
        if (!this.getEntityWorld().isClient && this.getPose() == EntityPose.SLEEPING) {
            this.setHeadYaw(this.bodyYaw);
            this.prevHeadYaw = this.headYaw;
            this.pitch = 0.0f;
            this.prevPitch = 0.0f;
        }
        if (!this.getEntityWorld().isClient) {
            boolean burns;
            boolean bl = burns = this.isOnFire() && this.isAlive();
            if (burns && !this.burns) {
                this.caughtFire();
            }
            this.burns = burns;
        }
        if (!this.getEntityWorld().isClient) {
            ActionLog.tick(this);
        } else {
            ActionLog.tickClient(this);
        }
    }

    private void faultInTick(RuntimeException fault) {
        if (this.age - this.faultTick > 200) {
            this.faultTick = this.age;
            McFriend.LOGGER.error("Боря: сбой в тике — пропустил тик, чтобы не уронить мир", (Throwable)fault);
        }
        if (!this.getEntityWorld().isClient) {
            this.getNavigation().stop();
        }
    }

    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_CAT_HURT;
    }

    public void takeKnockback(double strength, double x, double z) {
        if (this.inShieldNow) {
            return;
        }
        super.takeKnockback((float)strength, x, z);
    }

    protected void playHurtSound(DamageSource damageSource) {
        if (this.inShieldNow) {
            return;
        }
        super.playHurtSound(damageSource);
    }

    public boolean shouldSpawnSprintingParticles() {
        return super.shouldSpawnSprintingParticles() && this.getVelocity().multiply(1.0, 0.0, 1.0).length() > 0.1;
    }

    public boolean canBeLeashed() {
        return false;
    }

    public boolean shieldMay() {
        return this.getEntityWorld().getTime() >= this.shieldCannotTo;
    }

    public boolean shieldLifts() {
        return this.isUsingItem() && this.getActiveItem().getItem() == Items.SHIELD;
    }

    public void liftsShield() {
        if (this.shieldLifts() || !(this.getOffHandStack().getItem() == Items.SHIELD) || !this.shieldMay() || this.gear.shieldOnlyTake(this)) {
            return;
        }
        if (this.isUsingItem()) {
            this.clearActiveItem();
        }
        this.setCurrentHand(Hand.OFF_HAND);
    }

    public void lowerItShield() {
        if (this.shieldLifts()) {
            this.clearActiveItem();
        }
    }

    public String shieldWhere() {
        return this.shieldWhere;
    }

    public void setCurrentHand(Hand hand) {
        if (!this.getEntityWorld().isClient && this.getEntityWorld().getTime() == this.releaseIn) {
            return;
        }
        super.setCurrentHand(hand);
        if (!this.getEntityWorld().isClient && this.shieldLifts()) {
            this.shieldWhere = FromWhere.where(BoryaEntity.class);
        }
    }

    public void clearActiveItem() {
        if (!this.getEntityWorld().isClient && this.isUsingItem()) {
            this.releaseIn = this.getEntityWorld().getTime();
        }
        if (!this.getEntityWorld().isClient && this.shieldLifts()) {
            this.shieldWhere = FromWhere.where(BoryaEntity.class);
        }
        super.clearActiveItem();
    }

    @Override
    protected void roadNo(BlockPos whereTo) {
        ActionLog.roadNo(this, whereTo);
    }

    public void damageShield(float amount) {
        if (!((this.activeItemStack.getItem() == Items.SHIELD)) || amount < 3.0f) {
            return;
        }
        Hand hand = this.getActiveHand();
        this.activeItemStack.damage(1 + MathHelper.floor((float)amount), this, e -> e.sendEquipmentBreakStatus((hand == Hand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND)));
        if (this.activeItemStack.isEmpty()) {
            this.shieldWhere = "щит сломался";
            this.equipStack(hand == Hand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            this.activeItemStack = ItemStack.EMPTY;
            this.playSound(SoundEvents.ITEM_SHIELD_BREAK, 0.8f, 0.8f + this.getEntityWorld().random.nextFloat() * 0.4f);
            Remark.say2(this, Lines.FIGHT_BROKE, null, Set.of("щит"));
        }
    }

    protected void takeShieldHit(LivingEntity attacker) {
        super.takeShieldHit(attacker);
        if ((attacker.getMainHandStack().getItem() instanceof net.minecraft.item.AxeItem)) {
            this.shieldCannotTo = this.getEntityWorld().getTime() + 100L;
            this.clearActiveItem();
            this.getEntityWorld().sendEntityStatus((Entity)this, (byte)30);
        }
    }

    private void shieldSlows() {
        EntityAttributeInstance speed = this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        if (speed == null || this.shieldLifts() == (speed.getModifier(SHIELD_SLOW) != null)) {
            return;
        }
        if (this.shieldLifts()) {
            speed.addTemporaryModifier(new EntityAttributeModifier(SHIELD_SLOW, "shield_slow", -0.8, EntityAttributeModifier.Operation.MULTIPLY_TOTAL));
        } else {
            speed.removeModifier(SHIELD_SLOW);
        }
    }

    public boolean arrowHitIt(UUID arrow) {
        return this.arrowInHim.contains(arrow);
    }

    public long blastIn() {
        return this.blastIn;
    }

    private long nextPotionRemark;

    public void reactToPotion(StatusEffect effect) {
        long now = getEntityWorld().getTime();
        if (now < nextPotionRemark || isSleeping() || inFaint()) return;
        String id = net.minecraft.util.registry.Registry.STATUS_EFFECT.getId(effect).getPath();
        Identifier kind;
        switch (id) {
            case "instant_health":
            case "regeneration": kind = Lines.POTION_HEAL; break;
            case "instant_damage": kind = Lines.POTION_HARM; break;
            case "poison":
            case "wither": kind = Lines.POTION_POISON; break;
            case "invisibility": kind = Lines.POTION_INVISIBILITY; break;
            default: kind = effect.isBeneficial() ? Lines.POTION_GOOD : Lines.POTION_SLOW;
        }
        if (Remark.say2(this, kind, this)) nextPotionRemark = now + 200;
    }

    public boolean addStatusEffect(StatusEffectInstance effect, Entity source) {
        return super.addStatusEffect(BoryaEntity.weaker(effect));
    }

    private static StatusEffectInstance weaker(StatusEffectInstance effect) {
        StatusEffect what = effect.getEffectType();
        if (what.getType() != StatusEffectType.HARMFUL || what.isInstant() || effect.isPermanent()) {
            return effect;
        }
        return new StatusEffectInstance(what, Math.max(1, Math.round((float)effect.getDuration() / 2.5f)), effect.getAmplifier(), effect.isAmbient(), effect.shouldShowParticles(), effect.shouldShowIcon());
    }

    public boolean notToTalk() {
        return this.isOnFire() || this.getEntityWorld().getTime() - this.painIn < 60L;
    }

    private void caughtFire() {
        boolean willSay = !this.isSleeping() && !this.inFaint() && Remark.say2(this, Lines.BURNS, null);
        McFriend.LOGGER.info("Боря: загорелся — {}", (willSay ? "фраза про огонь" : "молча"));
    }

    /** Реплика под вид урона; null, если на этот урон у Бори нет отдельных слов (#72). В 1.16.5 нет снежного порошка, поэтому нет и реплики про замерзание. */
    private static Identifier hurtLine(DamageSource source) {
        if (source == DamageSource.CACTUS) {
            return Lines.HURT_CACTUS;
        }
        if (source == DamageSource.HOT_FLOOR) {
            return Lines.HURT_MAGMA;
        }
        if (source == DamageSource.FALL) {
            return Lines.HURT_FALL;
        }
        if (source == DamageSource.DROWN) {
            return Lines.HURT_DROWN;
        }
        if (source == DamageSource.SWEET_BERRY_BUSH) {
            return Lines.HURT_BERRY_BUSH;
        }
        if (source == DamageSource.IN_WALL) {
            return Lines.HURT_SUFFOCATE;
        }
        return source == DamageSource.STARVE ? Lines.HURT_STARVE : null;
    }

    private void sayAboutDamage(DamageSource source) {
        Identifier kind = hurtLine(source);
        if (kind != null && this.isAlive() && !this.isSleeping() && !this.inFaint() && Remark.say2(this, kind, null)) {
            McFriend.LOGGER.info("Боря: урон «{}» — фраза {}", source.getName(), kind.getPath());
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public boolean damage(DamageSource source, float amount) {
        CreeperEntity creeper;
        PlayerEntity player;
        Entity entity;
        boolean painful;
        boolean shield;
        Entity entity2;
        if (source == DamageSource.MAGIC && source.getAttacker() == null && amount > 1.0f || source.isMagic() && (source.getSource() instanceof PotionEntity || source.getSource() instanceof AreaEffectCloudEntity)) {
            amount /= 2.5f;
        }
        if (!this.getEntityWorld().isClient && (entity2 = source.getSource()) instanceof PersistentProjectileEntity) {
            PersistentProjectileEntity arrow = (PersistentProjectileEntity)entity2;
            this.arrowInHim.addLast(arrow.getUuid());
            while (this.arrowInHim.size() > 8) {
                this.arrowInHim.removeFirst();
            }
        }
        int shieldTick2 = (shield = this.shieldLifts()) ? this.getItemUseTime() : -1;
        boolean hold2 = this.isBlocking();
        boolean inShield = !this.getEntityWorld().isClient && (this.isBlocking() && !source.isUnblockable());
        float was = this.getHealth();
        float absorption = this.getAbsorptionAmount();
        Vec3d move2To = this.getVelocity();
        this.inShieldNow = inShield && amount > 0.0f;
        try {
            painful = super.damage(source, amount);
        }
        finally {
            this.inShieldNow = false;
        }
        if (!this.getEntityWorld().isClient && (entity = source.getAttacker()) instanceof PlayerEntity && !(player = (PlayerEntity)entity).isSpectator()) {
            this.pushed2(player);
        }
        if (inShield && amount > 0.0f) {
            this.playSound(SoundEvents.ITEM_SHIELD_BLOCK, 1.0f, 0.8f + this.getEntityWorld().random.nextFloat() * 0.4f);
        }
        if (painful && !this.getEntityWorld().isClient && source.isExplosive()) {
            this.blastIn = this.getEntityWorld().getTime();
        }
        if (inShield && source.getSource() instanceof PersistentProjectileEntity && this.getRandom().nextInt(3) == 0) {
            Remark.say2(this, Lines.FIGHT_IN_SHIELD, this.tasks.current());
        }
        if (!(this.getEntityWorld().isClient || !painful && !inShield || source.getAttacker() == null && source.getSource() == null)) {
            ActionLog.alongHim(this, source, was, shield, shieldTick2, hold2, inShield, this.getVelocity().subtract(move2To).multiply(1.0, 0.0, 1.0).length());
        }
        if (painful && !this.getEntityWorld().isClient) {
            this.eyes.hit(source);
            this.painIn = this.getEntityWorld().getTime();
            this.crouch = false;
            if (source.getAttacker() != null || source.getSource() != null) {
                this.bubble.fallSilent();
                if (!Foe.hitNotKnocksOff(this) && !this.hitNotKnocksOffRoadHome(source)) {
                    this.tasks.interrupted(this, "ударили");
                }
            }
        }
        if (painful && !this.getEntityWorld().isClient && source.isExplosive() && (entity = source.getAttacker()) instanceof CreeperEntity && Fight.waitBlast((Entity)(creeper = (CreeperEntity)entity), this.getEntityWorld().getTime())) {
            Fight.dashedGrazes(this);
        }
        if (painful && !this.getEntityWorld().isClient) {
            if (net.donila.friend.settings.HitReactions.enabled()
                    && (this.getHealth() < was || this.getAbsorptionAmount() < absorption)
                    && source.getAttacker() instanceof PlayerEntity) {
                this.reactToPlayerHit((PlayerEntity)source.getAttacker());
            } else {
                this.sayAboutDamage(source);
            }
        }
        return painful;
    }

    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (this.eyes == null) {
            return;
        }
        this.eyes.numbers2(data);
        this.bubble.numbers2(data);
    }

    public Meters meters() {
        return this.meters;
    }

    public Tiredness tired() {
        return this.tired;
    }

    public TiredTalk aboutTired() {
        return this.aboutTired;
    }

    public boolean inFaint() {
        return this.tasks.current() instanceof Faint;
    }

    public boolean faintSaved() {
        return this.faintSaved;
    }

    public void faintSaved(boolean was) {
        this.faintSaved = was;
    }

    public List<BlockPos> burrowOpens() {
        return this.burrowOpens;
    }

    public void burrowOpens(List<BlockPos> what) {
        this.burrowOpens = List.copyOf(what);
        if (what.isEmpty()) {
            this.burrowStands = false;
            this.burrowEntrance = List.of();
        }
    }

    public List<BlockPos> burrowEntrance() {
        return this.burrowEntrance;
    }

    public void burrowEntrance(List<BlockPos> what) {
        this.burrowEntrance = List.copyOf(what);
    }

    public boolean burrowStands() {
        return this.burrowStands;
    }

    public void burrowStands(boolean stands) {
        this.burrowStands = stands;
    }

    public BlockPos waitNightsBy() {
        return this.waitNightsBy;
    }

    public void waitNightsBy(BlockPos bed) {
        this.waitNightsBy = bed;
    }

    public long wokeHimIn() {
        return this.wokeHimIn;
    }

    public boolean wokeHimToMorning() {
        return this.wokeHimToMorning;
    }

    public boolean wokeHimWithoutStrength() {
        return this.wokeHimWithoutStrength;
    }

    public void wokeHim(long whenName, boolean toMorning, boolean withoutStrength) {
        this.wokeHimIn = whenName;
        this.wokeHimToMorning = toMorning;
        this.wokeHimWithoutStrength = withoutStrength;
    }

    public void wokeHimForgets() {
        this.wokeHimIn = -1L;
        this.wokeHimToMorning = false;
        this.wokeHimWithoutStrength = false;
    }

    public boolean grumbling2(Identifier kind, Set<String> exists, PlayerEntity whomDat) {
        if (!Remark.say2(this, kind, this.grumbling, exists)) {
            return false;
        }
        this.grumblingOnPrep = whomDat;
        return true;
    }

    public boolean grumblingNotLook(Identifier kind) {
        this.grumblingOnPrep = null;
        return Remark.say2(this, kind, this.grumbling, Set.of());
    }

    public PlayerEntity grumblingOnPrep() {
        return this.grumblingOnPrep;
    }

    private void grumbling3() {
        if (!(this.grumblingOnPrep == null || this.bubble.my(this.grumbling) && this.grumblingOnPrep.isAlive() && this.grumblingOnPrep.getEntityWorld() == this.getEntityWorld() && !((double)this.grumblingOnPrep.distanceTo((Entity)this) > 16.0))) {
            this.grumblingOnPrep = null;
        }
    }

    public int hitInSleep(long now2) {
        if (this.hitInSleepWith < 0L || now2 - this.hitInSleepWith > 2400L) {
            this.hitInSleep2 = 0;
            this.hitInSleepWith = now2;
        }
        return ++this.hitInSleep2;
    }

    public void hitInSleepForgets() {
        this.hitInSleep2 = 0;
        this.hitInSleepWith = -1L;
    }

    public long hurtTo() {
        return this.hurtTo;
    }

    public void hurtTo(long whenName) {
        this.hurtTo = whenName;
    }

    public boolean refusesHelp(PlayerEntity player) {
        return net.donila.friend.settings.HitReactions.enabled() && this.playerHits.refuses(player.getUuid(), this.getEntityWorld().getTime());
    }

    private void reactToPlayerHit(PlayerEntity player) {
        if (player.isSpectator() || !this.isAlive() || this.inFaint()) return;
        long now = this.getEntityWorld().getTime();
        int hits = this.playerHits.hit(player.getUuid(), now);
        if (hits >= 3) {
            this.pouts(player, now + 1200L);
            if (hits == 3 && this.ordered) {
                this.ordered = false;
                this.getNavigation().stop();
            }
        }
        if (!this.isSleeping() && (hits <= 3 || now >= this.nextHitRemark)) {
            String line = hits >= 3 ? "player_hit_refuse" : hits == 2 ? "player_hit_warning" : "player_hit_first";
            if (this.answer2(McFriend.id(line), player)) this.nextHitRemark = now + 100L;
        }
    }

    public void pouts(PlayerEntity onPrep, long to) {
        this.poutsOnPrep = onPrep.getUuid();
        this.poutsTo = to;
    }

    public boolean poutsOnPrep(Entity who2) {
        return who2 != null && this.poutsOnPrep != null && this.poutsOnPrep.equals(who2.getUuid()) && this.getEntityWorld().getTime() < this.poutsTo;
    }

    public PlayerEntity poutsOnPrepWhomGen() {
        return this.poutsOnPrep == null || this.getEntityWorld().getTime() >= this.poutsTo ? null : this.getEntityWorld().getPlayerByUuid(this.poutsOnPrep);
    }

    public void hurtBehindWall(long whenName) {
        this.hurtTo = whenName;
        this.hurtBehindWallTo = whenName;
    }

    public boolean angryBehindWall() {
        return this.angry() && this.hurtTo == this.hurtBehindWallTo;
    }

    public void hurtBehindMines(long whenName) {
        this.hurtTo = whenName;
        this.hurtBehindMinesTo = whenName;
    }

    public boolean angryBehindMines() {
        return this.angry() && this.hurtTo == this.hurtBehindMinesTo;
    }

    public void hurtBehindWater(long whenName) {
        this.hurtTo = whenName;
        this.hurtBehindWaterTo = whenName;
    }

    public boolean angryBehindWater() {
        return this.angry() && this.hurtTo == this.hurtBehindWaterTo;
    }

    public void hurtBehindFurnace(long whenName) {
        this.hurtTo = whenName;
        this.hurtBehindFurnaceTo = whenName;
    }

    public boolean angryBehindFurnace() {
        return this.angry() && this.hurtTo == this.hurtBehindFurnaceTo;
    }

    public PlayerEntity pushed(long tick2) {
        if (this.pushedWho == null || this.getEntityWorld().getTime() - this.pushedIn > tick2) {
            return null;
        }
        return this.getEntityWorld().getPlayerByUuid(this.pushedWho);
    }

    private void pushed2(PlayerEntity who2) {
        this.pushedWho = who2.getUuid();
        this.pushedIn = this.getEntityWorld().getTime();
    }

    public void pushAwayFrom(Entity entity) {
        PlayerEntity player;
        if (!this.getEntityWorld().isClient && entity instanceof PlayerEntity && !(player = (PlayerEntity)entity).isSpectator()) {
            this.pushed2(player);
        }
        super.pushAwayFrom(entity);
    }

    public void willSayWhenYouWillCome(Identifier kind, PlayerEntity whomDat, long remembersTick2) {
        this.youWillComeKind = kind;
        this.youWillComeWhomDat = whomDat;
        this.youWillComeTo = this.getEntityWorld().getTime() + remembersTick2;
    }

    public Identifier willSayWhenYouWillCome() {
        return this.youWillComeKind;
    }

    private void whenYouWillCome() {
        if (this.youWillComeKind == null) {
            return;
        }
        PlayerEntity you = this.youWillComeWhomDat;
        if (this.getEntityWorld().getTime() > this.youWillComeTo || you == null || !you.isAlive() || you.getEntityWorld() != this.getEntityWorld()) {
            this.youWillComeKind = null;
            this.youWillComeWhomDat = null;
            return;
        }
        if ((double)you.distanceTo((Entity)this) > 5.0 || this.isSleeping() || this.inFaint() || this.bubble.say()) {
            return;
        }
        Identifier kind = this.youWillComeKind;
        this.youWillComeKind = null;
        this.youWillComeWhomDat = null;
        this.grumbling2(kind, Set.of(), you);
        McFriend.LOGGER.info("Боря: ты подошёл — «{}»", kind.getPath());
    }

    private void grumblingLook() {
        if (this.grumblingOnPrep != null && this.bubble.whose() == this.grumbling && !this.isSleeping() && !this.inFaint() && this.eyes().who2() != this.grumblingOnPrep) {
            this.eyes().lookedAround2(new Vec3d(this.grumblingOnPrep.getX(), this.grumblingOnPrep.getEyeY(), this.grumblingOnPrep.getZ()), 2);
        }
    }

    public void lookForNowSay(Vec3d whereTo, Object whose) {
        this.lookOnPrep = whereTo;
        this.lookWhose = whose;
        this.lookWaitTo = this.getEntityWorld().getTime() + 600L;
        this.lookBegan = false;
    }

    public Vec3d lookUnderLineSpoken() {
        return this.lookOnPrep != null && this.bubble.whose() == this.lookWhose ? this.lookOnPrep : null;
    }

    private void lookForNowSay2() {
        if (this.lookOnPrep == null) {
            return;
        }
        if (this.bubble.whose() == this.lookWhose) {
            this.lookBegan = true;
            if (!this.isSleeping() && !this.inFaint()) {
                this.eyes().lookedAround2(this.lookOnPrep, 2);
            }
            return;
        }
        if (this.lookBegan || !this.bubble.my(this.lookWhose) || this.getEntityWorld().getTime() > this.lookWaitTo) {
            this.lookOnPrep = null;
            this.lookWhose = null;
        }
    }

    public boolean answer2(Identifier kind, PlayerEntity whomDat) {
        return this.answer2(kind, whomDat, Set.of());
    }

    public boolean answer2(Identifier kind, PlayerEntity whomDat, Set<String> exists) {
        Object sign = new Object();
        if (!Remark.say2(this, kind, sign, exists)) {
            return false;
        }
        this.answer = sign;
        this.answer4 = whomDat;
        this.answerWith = -1L;
        this.answerArrived = -1L;
        this.answerIn = this.getEntityWorld().getTime();
        return true;
    }

    public void updateTrackedPositionAndAngles(double x, double y, double z, float yaw, float pitch, int interpolationSteps) {
        if (this.getEntityWorld().isClient() && this.squaredDistanceTo(x, y, z) > 256.0) {
            this.setPosition(x, y, z);
            this.prevX = this.lastRenderX = x;
            this.prevY = this.lastRenderY = y;
            this.prevZ = this.lastRenderZ = z;
        }
        super.updateTrackedPositionAndAngles(x, y, z, yaw, pitch, interpolationSteps, false);
    }

    public boolean answer3() {
        return this.answer4 != null || this.youDatPhrase != null && !this.dangerous();
    }

    private boolean withoutDoes() {
        Task task2 = this.tasks.current();
        return task2 == null || task2 instanceof NothingToDo || task2 instanceof HomeIdle || task2 instanceof AtEntrance || this.tasks.standsBehindByYou(this);
    }

    public void youDatSounded(Lines.Phrase phrase, Object whose) {
        if (this.getEntityWorld().isClient() || phrase == null || this.isSleeping() || this.inFaint()) {
            return;
        }
        if (this.ownGaze(whose)) {
            return;
        }
        if (phrase.onPrepThing() || phrase.hid() || phrase.actsBrave() || phrase.underBed() || phrase.backsAway()) {
            return;
        }
        PlayerEntity you = this.getEntityWorld().getClosestPlayer((Entity)this, 12.0);
        if (you == null || you.isSpectator()) {
            return;
        }
        this.youDatPhrase = phrase;
        this.youDatWho = you;
        this.youDatWith = this.getEntityWorld().getTime();
        this.youDatArrived = -1L;
    }

    public boolean phraseYouDat() {
        Object whose = this.bubble.whose();
        if (whose == null) {
            return false;
        }
        if (whose == this.answer || whose == this.grumbling) {
            return true;
        }
        Lines.Phrase f = this.bubble.phraseNow();
        return f != null && f.youDat();
    }

    public boolean youDatNotSaw(Object whose) {
        if (this.getEntityWorld().isClient() || this.isSleeping() || this.inFaint() || this.fightHim || this.dangerous() || this.tasks.current() instanceof Foe || whose instanceof Foe || whose instanceof Fight) {
            return false;
        }
        if (this.tasks.current() instanceof WalledIn) {
            return false;
        }
        PlayerEntity you = this.getEntityWorld().getClosestPlayer((Entity)this, 64.0);
        return you != null && !you.isSpectator() && !Sights.sawYouDat((Entity)this, (Entity)you);
    }

    private void youDatLook() {
        boolean grip2;
        if (this.youDatPhrase == null) {
            return;
        }
        long now2 = this.getEntityWorld().getTime();
        PlayerEntity you = this.youDatWho;
        if (this.bubble.phraseNow() != this.youDatPhrase || you == null || !you.isAlive() || you.getEntityWorld() != this.getEntityWorld() || this.isSleeping() || this.inFaint() || this.lookWhose != null && this.bubble.whose() == this.lookWhose) {
            this.youDatPhrase = null;
            this.youDatWho = null;
            return;
        }
        if (this.fightHim || Foe.lookOnPrepAngry(this)) {
            return;
        }
        double aside = Gaze.asideTo((MobEntity)this, new Vec3d(you.getX(), you.getEyeY(), you.getZ()));
        if (this.youDatArrived < 0L && aside <= (double)this.eyes().movePupil()) {
            this.youDatArrived = now2;
        }
        grip2 = !this.withoutDoes() && (this.youDatArrived >= 0L ? now2 - this.youDatArrived >= 20L : now2 - this.youDatWith >= 40L);
        if (grip2) {
            this.youDatPhrase = null;
            this.youDatWho = null;
            return;
        }
        if (this.dangerous()) {
            if (aside <= (double)this.eyes().movePupil()) {
                this.eyes().lookedAround2(new Vec3d(you.getX(), you.getEyeY(), you.getZ()), 2);
            }
            return;
        }
        this.eyes().lookHead(new Vec3d(you.getX(), you.getEyeY(), you.getZ()), 2);
    }

    public void afterBrawl(PlayerEntity you) {
        if (this.getEntityWorld().isClient() || you == null || this.isSleeping() || this.inFaint()) {
            return;
        }
        McFriend.LOGGER.info("Боря: после драки — гляжу на тебя");
        this.afterBrawlWho = you;
        this.afterBrawlWith = this.getEntityWorld().getTime();
        this.afterBrawlArrived = -1L;
        this.afterBrawlSay = true;
    }

    public void blewPast() {
        this.blewPastSay = true;
    }

    private void afterBrawlLook() {
        boolean grip2;
        PlayerEntity you;
        if (this.blewPastSay && !Boom.lookOnPrepBlast(this)) {
            this.blewPastSay = false;
            if (!(this.isSleeping() || this.inFaint() || Remark.say2(this, Lines.FIGHT_ESCAPED, null))) {
                this.eyes().antic(9, 1.0f);
            }
        }
        if ((you = this.afterBrawlWho) == null) {
            return;
        }
        long now2 = this.getEntityWorld().getTime();
        if (Boom.lookOnPrepBlast(this)) {
            this.afterBrawlWith = now2;
            this.afterBrawlArrived = -1L;
            return;
        }
        if (!you.isAlive() || you.getEntityWorld() != this.getEntityWorld() || this.isSleeping() || this.inFaint() || (double)you.distanceTo((Entity)this) > 24.0) {
            McFriend.LOGGER.info("Боря: после драки глядеть не вышло — {}", (!you.isAlive() ? "тебя нет" : (this.isSleeping() ? "спит" : (this.inFaint() ? "в обмороке" : "ты далеко"))));
            this.afterBrawlWho = null;
            return;
        }
        double aside = Gaze.asideTo((MobEntity)this, new Vec3d(you.getX(), you.getEyeY(), you.getZ()));
        if (this.afterBrawlArrived < 0L && aside <= (double)this.eyes().movePupil()) {
            this.afterBrawlArrived = now2;
            if (this.afterBrawlSay) {
                this.afterBrawlSay = false;
                Remark.say2(this, Lines.FIGHT_ESCAPED, null);
            }
        }
        grip2 = this.afterBrawlArrived >= 0L ? now2 - this.afterBrawlArrived >= 30L : now2 - this.afterBrawlWith >= 60L;
        if (grip2) {
            this.afterBrawlWho = null;
            return;
        }
        this.eyes().lookedAround2(new Vec3d(you.getX(), you.getEyeY(), you.getZ()), 2);
    }

    private boolean ownGaze(Object whose) {
        return whose != null && (whose == this.answer || whose == this.grumbling || whose == this.lookWhose);
    }

    public boolean guardsMay() {
        return !(this.isSleeping() || this.inFaint() || this.dangerous() || this.youDatPhrase != null || this.answer4 != null && this.answerWith >= 0L || this.lookWhose != null && this.bubble.whose() == this.lookWhose);
    }

    public String whySoNotGuards() {
        if (this.isSleeping()) {
            return "спит";
        }
        if (this.inFaint()) {
            return "в обмороке";
        }
        if (this.dangerous()) {
            return this.runsAway ? "удирает" : "опасно";
        }
        if (this.youDatPhrase != null) {
            return "фраза тебе";
        }
        if (this.answer4 != null && this.answerWith >= 0L) {
            return "отвечает тебе";
        }
        return this.lookWhose != null && this.bubble.whose() == this.lookWhose ? "смотрит, пока говорит" : "";
    }

    private boolean dangerous() {
        Task task2 = this.tasks.current();
        return task2 instanceof Fear || task2 instanceof Ashore || task2 instanceof Boom || task2 instanceof Faint || this.runsAway || this.isOnFire() || this.isInLava();
    }

    private boolean standsLook() {
        if (this.tasks.leadInTunnel(this)) {
            return false;
        }
        boolean look = this.youDatPhrase != null || this.answer4 != null && this.answerWith >= 0L || this.afterBrawlWho != null;
        return look && !this.fightHim && !this.dangerous() && this.isOnGround() && !this.isTouchingWater() && !this.isClimbing();
    }

    private void answerLook() {
        boolean grip2;
        boolean wait2;
        boolean sounded;
        if (this.answer4 == null) {
            return;
        }
        long now2 = this.getEntityWorld().getTime();
        boolean bl = sounded = this.bubble.whose() == this.answer;
        if (sounded && this.answerWith < 0L) {
            this.answerWith = now2;
        }
        if (sounded && this.answerArrived < 0L && Gaze.asideTo((MobEntity)this, new Vec3d(this.answer4.getX(), this.answer4.getEyeY(), this.answer4.getZ())) <= (double)this.eyes().movePupil()) {
            this.answerArrived = now2;
        }
        boolean bl2 = wait2 = this.answerWith < 0L && this.bubble.my(this.answer) && now2 - this.answerIn <= 200L;
        grip2 = !this.withoutDoes() && (this.answerArrived >= 0L ? now2 - this.answerArrived >= 20L : now2 - this.answerWith >= 40L);
        if (!wait2 && (!sounded || grip2) || !this.answer4.isAlive() || this.answer4.getEntityWorld() != this.getEntityWorld() || this.isSleeping() || this.inFaint()) {
            this.answer4 = null;
            return;
        }
        if (sounded && !this.fightHim && !Foe.lookOnPrepAngry(this)) {
            this.eyes().lookHead(new Vec3d(this.answer4.getX(), this.answer4.getEyeY(), this.answer4.getZ()), 2);
        }
    }

    public Throws throwName2() {
        return this.throwName2;
    }

    public boolean flowerTrash(ItemEntity e) {
        return this.throwName2.trash(e);
    }

    public Boolean judgmentGift(ItemEntity e) {
        return this.throwName2.judgment(e);
    }

    public ItemEntity throwMe() {
        return this.throwName2.nearestGift(this, s -> true);
    }

    public ItemEntity throwMe(Predicate<ItemStack> which2) {
        return this.throwName2.nearestGift(this, which2);
    }

    private void lookOnPrepThrow() {
        ItemEntity e = this.throwName2.look(this.getEntityWorld().getTime());
        if (!(e == null || this.isSleeping() || this.inFaint() || this.fightHim)) {
            this.eyes().lookedAround2(e.getPos().add(0.0, 0.2, 0.0), 2);
        }
    }

    public void giveChangeDue(PlayerEntity whomDat) {
        this.changeDueWhomDat = whomDat;
        this.changeDueIn = this.getEntityWorld().getTime();
    }

    public boolean changeDueWait() {
        return this.changeDueWhomDat != null;
    }

    public PlayerEntity changeDueWhomDat() {
        return this.changeDueWhomDat;
    }

    public boolean changeDueCaughtUp() {
        return this.changeDueWhomDat != null && this.changeDueCaughtUpWith >= 0L;
    }

    public boolean angry() {
        return this.getEntityWorld().getTime() < this.hurtTo;
    }

    public BlockPos walled() {
        return this.walled;
    }

    public UUID walledWho() {
        return this.walledWho;
    }

    public void walled(BlockPos block, UUID who2) {
        this.walled = block;
        this.walledWho = who2;
    }

    public boolean angrySilent(Object whose) {
        return this.angry() && whose != this.grumbling;
    }

    public void vein(float seconds) {
        if (this.getEntityWorld().isClient) {
            return;
        }
        this.dataTracker.set(VEIN_HOLD, Float.valueOf(Math.max(1.2f, seconds)));
        this.dataTracker.set(VEIN, ((Integer)this.dataTracker.get(VEIN) + 1));
    }

    public int veinNumber() {
        return (Integer)this.dataTracker.get(VEIN);
    }

    public float veinScale() {
        int number = (Integer)this.dataTracker.get(VEIN);
        if (this.veinKnow < 0) {
            this.veinKnow = number;
            return 0.0f;
        }
        if (number != this.veinKnow) {
            this.veinKnow = number;
            this.veinWith = System.nanoTime();
            this.veinHold = ((Float)this.dataTracker.get(VEIN_HOLD)).floatValue();
        }
        if (this.veinWith == 0L) {
            return 0.0f;
        }
        double pastTense = (double)(System.nanoTime() - this.veinWith) / 1.0E9;
        if (pastTense >= (double)(this.veinHold + 0.2f)) {
            return 0.0f;
        }
        float scale = 1.0f;
        if (pastTense < (double)1.2f) {
            double share2 = pastTense % (double)0.4f / (double)0.4f;
            scale += 0.25f * (float)Math.sin(share2 * Math.PI);
        }
        if (pastTense > (double)this.veinHold) {
            scale *= (float)(1.0 - (pastTense - (double)this.veinHold) / (double)0.2f);
        }
        return scale;
    }

    public void sleep(BlockPos pos) {
        this.inBed = true;
        try {
            super.sleep(pos);
        }
        finally {
            this.inBed = false;
        }
    }

    public void setPose(EntityPose pose) {
        super.setPose(pose);
        if (this.getEntityWorld().isClient) {
            return;
        }
        if (pose != EntityPose.SLEEPING) {
            this.dataTracker.set(LIE, -1);
        } else if (!this.inBed && this.getSleepingPosition().isEmpty() && (Integer)this.dataTracker.get(LIE) < 0) {
            this.dataTracker.set(LIE, this.lieDownWhereTo().getHorizontal());
        }
    }

    public Direction getSleepingDirection() {
        Direction bed = super.getSleepingDirection();
        if (bed != null || this.getPose() != EntityPose.SLEEPING || this.getSleepingPosition().isPresent()) {
            return bed;
        }
        int whereTo = (Integer)this.dataTracker.get(LIE);
        return whereTo >= 0 ? Direction.fromHorizontal((int)whereTo) : null;
    }

    private Direction lieDownWhereTo() {
        Direction faceSkin = Direction.fromRotation((double)this.bodyYaw);
        Direction[] orderly = new Direction[]{faceSkin, faceSkin.getOpposite(), faceSkin.rotateYClockwise(), faceSkin.rotateYCounterclockwise()};
        Vec3d there = this.getPos();
        Vec3d middle = new Vec3d(Math.floor(there.x) + 0.5, there.y, Math.floor(there.z) + 0.5);
        for (double ears : new double[]{0.0, 0.1}) {
            for (Vec3d where : new Vec3d[]{there, middle}) {
                for (Direction whereTo : orderly) {
                    if (!this.getEntityWorld().isSpaceEmpty((Entity)this, this.lyingBody(where, whereTo, ears))) continue;
                    if (where != there) {
                        this.setPosition(where.x, where.y, where.z);
                        McFriend.LOGGER.info("Боря: лёг — сдвинулся на середину клетки");
                    }
                    return whereTo;
                }
            }
        }
        Direction better = faceSkin;
        int less = Integer.MAX_VALUE;
        for (Direction whereTo : orderly) {
            int springy2 = 0;
            for (VoxelShape form : net.donila.friend.shim.Collisions.blockShapes(this.getEntityWorld(), this, this.lyingBody(there, whereTo, 0.1))) {
                if (form.isEmpty()) continue;
                ++springy2;
            }
            if (springy2 >= less) continue;
            less = springy2;
            better = whereTo;
        }
        McFriend.LOGGER.info("Боря: лёг — тесно со всех сторон, головой на {} (упёрся в {})", better.getName(), less);
        return better;
    }

    private Box lyingBody(Vec3d where, Direction whereTo, double ears) {
        double back = (double)this.getEyeHeight(EntityPose.STANDING) - 0.1;
        double offFrom = -back + 0.05;
        double to = 2.0 - back - ears;
        double x1 = where.x + (double)whereTo.getOffsetX() * offFrom;
        double x2 = where.x + (double)whereTo.getOffsetX() * to;
        double z1 = where.z + (double)whereTo.getOffsetZ() * offFrom;
        double z2 = where.z + (double)whereTo.getOffsetZ() * to;
        if (whereTo.getAxis() == Direction.Axis.X) {
            z1 = where.z - 0.35;
            z2 = where.z + 0.35;
        } else {
            x1 = where.x - 0.35;
            x2 = where.x + 0.35;
        }
        return new Box(Math.min(x1, x2), where.y + 0.1, Math.min(z1, z2), Math.max(x1, x2), where.y + 0.25, Math.max(z1, z2));
    }

    public Object grumbling() {
        return this.grumbling;
    }

    public boolean angryRefusal() {
        return this.getEntityWorld().getTime() < this.angryRefusalTo;
    }

    public void angryRefusal(long to) {
        this.angryRefusalTo = to;
    }

    private void changeDue() {
        boolean wounded;
        if (this.changeDueWhomDat == null) {
            return;
        }
        long pastTense = this.getEntityWorld().getTime() - this.changeDueIn;
        if (pastTense < 6L || this.bubble.my(this.grumbling) && pastTense < 160L) {
            return;
        }
        Object whose = this.bubble.whose();
        if (whose != null && whose != this.grumbling || this.inFaint() || this.isSleeping()) {
            this.changeDueWhomDat = null;
            this.changeDueCaughtUpWith = -1L;
            McFriend.LOGGER.info("Боря: сдачи — не стал: «Ах так?!» оборвали или упал");
            return;
        }
        PlayerEntity whomDat = this.changeDueWhomDat;
        if (!whomDat.isAlive() || whomDat.getEntityWorld() != this.getEntityWorld()) {
            this.changeDueWhomDat = null;
            this.changeDueCaughtUpWith = -1L;
            return;
        }
        double far = whomDat.distanceTo((Entity)this);
        if (far > 3.5) {
            long now2 = this.getEntityWorld().getTime();
            if (this.changeDueCaughtUpWith < 0L) {
                this.changeDueCaughtUpWith = now2;
            }
            if (far > 16.0 || now2 - this.changeDueCaughtUpWith > 200L) {
                this.changeDueWhomDat = null;
                this.changeDueCaughtUpWith = -1L;
                this.willSayWhenYouWillCome(Lines.NOT_CAUGHT_UP, whomDat, 2400L);
                McFriend.LOGGER.info("Боря: сдачи — не догнал ({} бл)", String.format(Locale.ROOT, "%.1f", far));
            }
            return;
        }
        this.changeDueWhomDat = null;
        this.changeDueCaughtUpWith = -1L;
        Gaze.eye3(this, (Entity)whomDat);
        this.swingHand(Hand.MAIN_HAND);
        boolean bl = wounded = whomDat.getHealth() > 2.0f && whomDat.damage(this.changeDueHit(), 1.0f);
        if (!wounded) {
            whomDat.takeKnockback(0.4f, this.getX() - whomDat.getX(), this.getZ() - whomDat.getZ());
            whomDat.velocityModified = true;
        }
        McFriend.LOGGER.info("Боря: третий удар во сне — дал сдачи{}", (wounded ? "" : " (толчком, без урона)"));
    }

    private DamageSource changeDueHit() {
        return DamageSource.mob(this);
    }

    @Override
    protected boolean withoutConsciousness() {
        return Faint.lying(this) || this.perished || Foe.lying(this);
    }

    public boolean perished() {
        return this.perished;
    }

    public SeeOff conduct() {
        return this.conduct;
    }

    public void conduct(SeeOff how) {
        this.conduct = how;
        this.answerConduct = "";
    }

    public String answerConduct() {
        return this.answerConduct;
    }

    public void answerConduct(String answer) {
        this.answerConduct = answer;
    }

    public boolean refusalConduct() {
        return this.refusalConduct;
    }

    public void refusalConduct(boolean was) {
        this.refusalConduct = was;
    }

    public Gear gear() {
        return this.gear;
    }

    public Underground underGround() {
        return this.underGround;
    }

    public Pickaxe pickaxe() {
        return this.pickaxe;
    }

    public Buildings building22() {
        return this.building22;
    }

    public OtherWorld otherWorld() {
        return this.otherWorld;
    }

    public void lookFar(Vec3d whereTo, Object whose) {
        if (this.lookWhose == whose && this.lookOnPrep != null) {
            this.lookOnPrep = whereTo;
        }
    }

    public boolean occludeVibrationSignals() {
        return true;
    }

    public boolean canUsePortals(boolean allowVehicles) {
        return false;
    }

    public boolean canTeleportBetween(World from, World to) {
        return OtherWorld.top(to);
    }

    @Override
    protected TeleportTarget getTeleportTarget(ServerWorld destination) {
        if (!OtherWorld.top((World)destination)) {
            McFriend.LOGGER.info("Боря: в {} меня не перенести — порталы и переносы в другой мир на меня не работают", destination.getRegistryKey().getValue().getPath());
            return null;
        }
        return super.getTeleportTarget(destination);
    }

    private boolean notInOwnWorld() {
        ServerWorld world3;
        World world = this.getEntityWorld();
        if (!(world instanceof ServerWorld) || OtherWorld.top((World)(world3 = (ServerWorld)world))) {
            return false;
        }
        if (!this.fromWritten) {
            McFriend.LOGGER.info("Боря: появиться в {} не могу — только в обычном мире", world3.getRegistryKey().getValue().getPath());
            this.remove();
            return true;
        }
        ServerWorld top = world3.getServer().getOverworld();
        HomeMemory.Home home = this.home().home();
        BlockPos whereTo = home != null ? new BlockPos((double)home.x(), (double)home.lower(), (double)home.z()) : top.getSpawnPos();
        top.getChunk(whereTo);
        int y = top.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, whereTo.getX(), whereTo.getZ());
        McFriend.LOGGER.info("Боря: я в {} — назад в обычный мир, {}", world3.getRegistryKey().getValue().getPath(), whereTo.toShortString());
        this.teleport((double)whereTo.getX() + 0.5, home != null ? (double)whereTo.getY() : (double)y, (double)whereTo.getZ() + 0.5);
        return true;
    }

    @Override
    protected boolean quietGo() {
        return this.building22.darkness();
    }

    public Inventory inventory() {
        return this.inventory;
    }

    public BlockStock stockBlock() {
        return this.stockBlock;
    }

    public WoodStock stockTree() {
        return this.stockTree;
    }

    public IronStock stockIron() {
        return this.stockIron;
    }

    public Grove grove() {
        return this.grove;
    }

    public void damageArmor(DamageSource source, float amount) {
        super.damageArmor(source, amount); // 1.16.5: damageArmor(DamageSource,float) без массива слотов
    }

    public void sendEquipmentBreakStatus(Item item, EquipmentSlot slot) {
        super.sendEquipmentBreakStatus(slot);
        if (!this.getEntityWorld().isClient && slot.getType() == EquipmentSlot.Type.ARMOR) {
            McFriend.LOGGER.info("Боря: сломалась броня — {}", item);
            Remark.say2(this, Lines.FIGHT_BROKE, null, Set.of("броня"));
            Gear.wearIt(this);
        }
        if (!this.getEntityWorld().isClient && slot == EquipmentSlot.MAINHAND) {
            this.pickaxe.broke(this, item);
        }
    }

    public boolean fightHimNow() {
        return this.fightHim;
    }

    public void fightHim(boolean yes) {
        this.fightHim = yes;
    }

    public boolean throwName() {
        return this.throwName;
    }

    public void throwName(boolean was) {
        this.throwName = was;
    }

    private void waitAnswer() {
        if (this.age % 40 != 0) {
            return;
        }
        boolean wait2 = Wheel.waitAnswer(this);
        if (!(wait2 || (FightProgress.existsOnPrepWhatSpend() || BoryaProgress.existsOnPrepWhatSpend()) && this.age >= this.levelNShowTo)) {
            return;
        }
        PlayerEntity you = this.getEntityWorld().getClosestPlayer(this.getX(), this.getY(), this.getZ(), 32.0, who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2) && who2.isAlive());
        if (you instanceof ServerPlayerEntity) {
            ServerPlayerEntity player = (ServerPlayerEntity)you;
            player.sendMessage((Text)(wait2 ? new TranslatableText((String)"mcfriend.wheel.waiting", (Object[])new Object[]{new TranslatableText((String)"key.mcfriend.wheel")}) : new TranslatableText((String)"mcfriend.fight.points")), true);
        }
    }

    private void pointsBorya() {
        World world = this.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        BoryaProgress.boryaExists(world3);
        if (this.age % 20 != 0 || world3.getPlayers().stream().noneMatch(player -> (double)player.distanceTo((Entity)this) <= 32.0)) {
            return;
        }
        BranchPoints.tickReaction(this);
        int point = BoryaProgress.newPoints();
        if (point <= 0) {
            return;
        }
        if (!BoryaProgress.existsOnPrepWhatSpend()) {
            McFriend.LOGGER.info("Боря: новое очко ветки Бори, заработано {}, неистрачено {} — потратить не на что, молчу", point, BoryaProgress.points());
            return;
        }
        McFriend.LOGGER.info("Боря: новое очко ветки Бори, заработано {}, неистрачено {}", point, BoryaProgress.points());
        world3.spawnParticles((ParticleEffect)ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + 1.0, this.getZ(), 40, 0.5, 0.9, 0.5, 0.05);
        this.showLevelN();
        for (PlayerEntity player2 : world3.getPlayers()) {
            if (!((double)player2.distanceTo((Entity)this) <= 32.0)) continue;
            player2.sendMessage((Text)new TranslatableText((String)"mcfriend.borya.point"), true);
            player2.playSound(SoundEvents.BLOCK_GLASS_STEP, SoundCategory.PLAYERS, 1.0f, 1.0f);
            player2.playSound((SoundEvent)SoundEvents.BLOCK_NOTE_BLOCK_BELL, SoundCategory.PLAYERS, 0.8f, 1.0f);
            player2.sendMessage((Text)new TranslatableText((String)"mcfriend.borya.point_chat", (Object[])new Object[]{new TranslatableText((String)"key.mcfriend.skills")}).formatted(Formatting.GREEN), false);
        }
    }

    public void showLevelN() {
        this.levelNShowTo = this.age + 60;
    }

    public boolean wounded() {
        return this.getHealth() < this.getMaxHealth() / 2.0f;
    }

    private void heals() {
        if (this.perished || !this.isAlive() || this.isSleeping() || this.inFaint() || this.getHealth() >= this.getMaxHealth() || this.meters.value("сытость") < 5.0) {
            return;
        }
        if (this.getEntityWorld().getTime() - this.sufferedIn >= 200L && this.age % 80 == 0) {
            this.heal(1.0f);
        }
    }

    protected void applyDamage(DamageSource source, float amount) {
        if (source.getAttacker() instanceof PlayerEntity) {
            return;
        }
        float was = this.getHealth();
        super.applyDamage(source, amount);
        if (this.getHealth() < was) {
            this.sufferedIn = this.getEntityWorld().getTime();
        }
    }

    public void onDeath(DamageSource damageSource) {
        if (this.getEntityWorld().isClient || damageSource.isOutOfWorld()) {
            super.onDeath(damageSource);
            return;
        }
        this.setHealth(1.0f);
        if (!this.perished) {
            this.perished2();
        }
    }

    private void perished2() {
        this.perished = true;
        Text reason = this.getDamageTracker().getDeathMessage();
        BlockPos where = this.getBlockPos();
        this.bubble.fallSilent();
        this.tasks.interrupted(this, "здоровье кончилось");
        this.stop();
        this.diary.write(this.getEntityWorld().getTime(), PERISHED, "упал без сознания", "", 1, PERISHED, reason.getString());
        World world = this.getEntityWorld();
        if (world instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            world3.getServer().getPlayerManager().broadcastChatMessage((Text)new TranslatableText((String)"mcfriend.fell", (Object[])new Object[]{reason, where.getX(), where.getY(), where.getZ()}), MessageType.CHAT, Util.NIL_UUID);
        }
        McFriend.LOGGER.info("Боря: ЗДОРОВЬЕ КОНЧИЛОСЬ — без сознания, {} ({})", where.toShortString(), reason.getString());
    }

    public void wakeUp() {
        if (!this.perished) {
            if (this.isSleeping()) {
                super.wakeUp();
                EmotecraftModule.play(this, BoryaGesture.STRETCH);
            }
            return;
        }
        this.perished = false;
        this.setHealth(this.getMaxHealth());
        this.sufferedIn = -4611686018427387904L;
        McFriend.LOGGER.info("Боря: очнулся (/borya wakeup)");
    }

    public boolean isInvulnerableTo(DamageSource damageSource) {
        return this.perished && !damageSource.isOutOfWorld() || super.isInvulnerableTo(damageSource);
    }

    public boolean canTakeDamage() {
        return !this.perished && super.isAlive();
    }

    public Notes notes() {
        return this.notes;
    }

    public Enemies enemy() {
        return this.enemy;
    }

    public Ears ears() {
        return (Ears)this.ears.getEventListener();
    }

    public Watched watched() {
        return this.watched;
    }

    public HomeMemory home() {
        return this.home;
    }

    public BoryaBed bed() {
        return this.bed;
    }

    public HomeEvents eventHome() {
        return this.eventHome;
    }

    public Water water() {
        return this.water;
    }

    public Separation parting() {
        return this.parting;
    }

    public LongRun longRun() {
        return this.longRun;
    }

    public Valuables valuable() {
        return this.valuable;
    }

    public Hunger hunger() {
        return this.hunger;
    }

    public Flowers flowers() {
        return this.flowers;
    }

    public Fish fish() {
        return this.fish;
    }

    public boolean isLeftHanded() {
        return false;
    }

    public Mine mine() {
        return this.mine;
    }

    public OwnMine ownMine() {
        return this.ownMine;
    }

    public boolean behindMeFar() {
        return this.behindMeFar;
    }

    public void behindMeFarAtOnceNow() {
        this.behindMeFarCheck();
    }

    private void youWasWritten() {
        PlayerEntity you = this.getEntityWorld().getClosestPlayer(this.getX(), this.getY(), this.getZ(), -1.0, who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2) && who2.isAlive());
        if (you == null) {
            this.youWas.clear();
            this.youWasWho = null;
            return;
        }
        if (!you.getUuid().equals(this.youWasWho)) {
            this.youWas.clear();
            this.youWasWho = you.getUuid();
        }
        this.youWas.addLast(you.getPos());
        while (this.youWas.size() > 6) {
            this.youWas.removeFirst();
        }
    }

    public boolean youStopped() {
        if (this.youWas.size() < 6) {
            return false;
        }
        Vec3d was = this.youWas.peekFirst();
        Vec3d became = this.youWas.peekLast();
        return Math.hypot(became.x - was.x, became.z - was.z) < 10.0;
    }

    private void behindMeFarCheck() {
        World world = this.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        HomeMemory.Home home = this.home.home();
        boolean button = this.switched(BEHIND_ME) || this.firewood != null && this.firewood.behindMe || this.foundFood != null && this.foundFoodBehindMe;
        PlayerEntity you = world3.getClosestPlayer(this.getX(), this.getY(), this.getZ(), -1.0, who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2) && who2.isAlive());
        if (home == null || !button || you == null) {
            if (this.behindMeFar) {
                this.behindMeFar = false;
                McFriend.LOGGER.info("Боря: кнопка «Иди за мной» далеко от дома больше не заперта — {}", (home == null ? "дома нет" : (!button ? "кнопка выключена" : "тебя в этом мире нет")));
            }
            return;
        }
        double you2 = Math.hypot(you.getX() - home.x(), you.getZ() - home.z());
        double he = Math.hypot(this.getX() - home.x(), this.getZ() - home.z());
        if (!this.behindMeFar && you2 > 100.0 && he > 100.0) {
            this.behindMeFar = true;
            McFriend.LOGGER.info("Боря: мы с кнопкой далеко от дома (ты в {} бл, я в {} бл) — «Иди за мной» заперта, пока оба не вернёмся к дому", String.format(Locale.ROOT, "%.0f", you2), String.format(Locale.ROOT, "%.0f", he));
        } else if (this.behindMeFar && you2 <= 32.0 && he <= 32.0) {
            this.behindMeFar = false;
            McFriend.LOGGER.info("Боря: мы оба у дома — «Иди за мной» снова можно выключить");
        }
    }

    public Weather weather() {
        return this.weather;
    }

    public Shelter sheltered2() {
        return this.sheltered2;
    }

    public RainTalk aboutRain() {
        return this.aboutRain;
    }

    public void updateEventHandler(BiConsumer<EntityGameEventHandler<?>, ServerWorld> callback) {
        World world = this.getEntityWorld();
        if (world instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            callback.accept(this.ears, world3);
        }
    }

    public Diary diary() {
        return this.diary;
    }

    @Override
    protected void given(PlayerEntity who, ItemStack what) {
        super.given(who, what);
        this.noteGift(what, who);
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (!this.getEntityWorld().isClient && hand == Hand.MAIN_HAND && player.getStackInHand(hand).isEmpty()
                && this.homeBuilding.interact(this, player)) return ActionResult.SUCCESS;
        return ActionResult.PASS;
    }

    private long nextOverflowRemark;

    public boolean hasBagOverflow() {
        return ((BoryaSack) this.bag()).hasOverflow();
    }

    private void gather() {
        if (this.hasBagOverflow()) {
            long now = this.getEntityWorld().getTime();
            if (now >= this.nextOverflowRemark && !this.isSleeping() && !this.inFaint()) {
                this.nextOverflowRemark = now + 600L;
                PlayerEntity nearby = Inventory.you(this);
                if (nearby != null) this.answer2(McFriend.id("inventory_overflow"), nearby);
            }
            return;
        }
        if (this.getPose() == EntityPose.SLEEPING) {
            return;
        }
        if (++this.sinceGathered < 10) {
            return;
        }
        this.sinceGathered = 0;
        double reach = Settings.get().pickupReach();
        Box box = this.getBoundingBox().expand(reach, 0.5, reach);
        Predicate<ItemEntity> TAKE = Drops.AGED.and(lying -> this.askedTask((ItemEntity)lying) || Drops.notFrom((Entity)this).test((ItemEntity)lying) && (BoryaEntity.throwByYou(lying) && !this.flowerTrash((ItemEntity)lying) && !this.throwName2.waitJudgment((ItemEntity)lying) && !Underground.excessStone(this, lying) || this.wantsLifts((ItemEntity)lying)));
        for (Drops.Taken taken : Drops.gather((LivingEntity)this, box, this::stow, TAKE)) {
            this.take(taken);
        }
        this.inventory.picksUp(this, box, TAKE);
    }

    private void take(Drops.Taken taken) {
        long whenName = this.getEntityWorld().getTime();
        this.noteGift(taken.what(), taken.from());
        this.pickedUp = new PickedUp(taken.what().copy(), taken.from(), whenName, whenName - (long)taken.age());
        this.picksUp.addLast(this.pickedUp);
        if (this.picksUp.size() > 32) {
            this.picksUp.removeFirst();
        }
        this.flowers.pickedUp(this, taken);
        this.underGround.pickedUp(this, taken);
        this.fish.pickedUp(this, taken);
        this.gear.tool().pickedUp(this, taken);
        this.valuable.pickedUp(this, taken);
    }

    public boolean pull(ItemEntity lying) {
        if (this.hasBagOverflow()) return false;
        boolean take = false;
        for (Drops.Taken taken : Drops.gather((LivingEntity)this, lying.getBoundingBox(), this::stow, Drops.AGED.and(e -> e == lying))) {
            this.take(taken);
            take = true;
        }
        return take;
    }

    private boolean wantsLifts(ItemEntity lying) {
        long now2 = this.getEntityWorld().getTime();
        this.wants.values().removeIf(x -> x.to() < now2);
        for (Wants x2 : this.wants.values()) {
            if (!x2.what().test(lying)) continue;
            return true;
        }
        return false;
    }

    private static boolean throwByYou(ItemEntity lying) {
        return ItemOwner.of(lying) instanceof PlayerEntity;
    }

    private boolean askedTask(ItemEntity lying) {
        return this.wants.containsKey("обратно") && this.wants.get("обратно").what().test(lying) && this.wants.get("обратно").to() >= this.getEntityWorld().getTime();
    }

    public void wanted(String why, Predicate<ItemEntity> what, long to) {
        this.wants.put(why, new Wants(what, to));
    }

    public void notWanted(String why) {
        this.wants.remove(why);
    }

    public UUID foundFood() {
        return this.foundFood;
    }

    public long foundFoodWith() {
        return this.foundFoodWith;
    }

    public boolean foundFoodBehindMe() {
        return this.foundFoodBehindMe;
    }

    public void foundFood(UUID whomDat, long with, boolean behindMe) {
        this.foundFood = whomDat;
        this.foundFoodWith = with;
        this.foundFoodBehindMe = behindMe;
        this.foundFoodCalledOver = false;
    }

    public boolean foundFoodCalledOver() {
        return this.foundFoodCalledOver;
    }

    public void foundFoodCalledOver2() {
        this.foundFoodCalledOver = true;
        this.foundFoodBehindMe = true;
    }

    public Request firewood() {
        return this.firewood;
    }

    public void firewood(Request requestWord) {
        this.firewood = requestWord;
    }

    public long helpNotMust() {
        return this.helpNotMust;
    }

    public void helpNotMust(long series2) {
        this.helpNotMust = series2;
    }

    private long requestWordBedTo;
    private long requestWordBeastTo;

    public void askedBed(int tick2) {
        this.requestWordBedTo = this.getEntityWorld().getTime() + (long)tick2;
    }

    public boolean askedBed2() {
        return this.getEntityWorld().getTime() < this.requestWordBedTo;
    }

    public void resetRequestWordBed() {
        this.requestWordBedTo = 0L;
    }

    public void askedBeast(int tick2) {
        this.requestWordBeastTo = this.getEntityWorld().getTime() + (long)tick2;
    }

    public boolean askedBeast2() {
        return this.getEntityWorld().getTime() < this.requestWordBeastTo;
    }

    public void resetRequestWordBeast() {
        this.requestWordBeastTo = 0L;
    }

    public boolean byHome() {
        return this.byHome;
    }

    public boolean homeAlongButton() {
        return this.homeAlongButton;
    }

    public void home2() {
        this.homeAlongButton = true;
        this.homeParted = false;
        this.homeSteppedTo = false;
        this.byHome = true;
        McFriend.LOGGER.info("Боря: «Иди домой» — иду домой сам");
    }

    public boolean silentWithoutYouDat() {
        return this.byHome && this.getEntityWorld().getClosestPlayer((Entity)this, 24.0) == null;
    }

    private boolean hitNotKnocksOffRoadHome(DamageSource fromWhere) {
        return HIT_NOT_KNOCKS_OFF_HOME && !(fromWhere.getAttacker() instanceof PlayerEntity) && this.tasks.current() instanceof HomeIdle && this.inPathHome();
    }

    public boolean inPathHome() {
        HomeMemory.Home d3 = this.home.home();
        return this.byHome && d3 != null && (!this.homeSteppedTo || Math.hypot(this.getX() - d3.x(), this.getZ() - d3.z()) > 32.0);
    }

    public void homeSteppedTo(boolean yes) {
        this.homeSteppedTo = yes;
    }

    public boolean greet() {
        return this.greet;
    }

    public void greet(boolean yes) {
        this.greet = yes;
    }

    @Override
    protected boolean shortFirst(BlockPos from, BlockPos where) {
        boolean atAngry;
        boolean bl = atAngry = WAY_ANGRY == 2 && this.inPathHome() && this.angryNearby().exists();
        if (!this.tasks().behindByYou() && !atAngry || from.getSquaredDistance((Vec3i)where) <= 4096.0 || BoryaEntity.underGround(this.getEntityWorld(), from)) {
            return false;
        }
        HomeMemory.Home home = this.home().home();
        return home == null || Math.hypot((double)from.getX() + 0.5 - home.x(), (double)from.getZ() + 0.5 - home.z()) > 32.0;
    }

    public void freed() {
        this.byHomeCheck();
    }

    public String firewoodRefusal() {
        return this.firewoodRefusal;
    }

    public void firewoodRefusal(String whySo) {
        this.firewoodRefusal = whySo;
    }

    public String foodRefusal() {
        return this.foodRefusal;
    }

    public void foodRefusal(String whySo) {
        this.foodRefusal = whySo;
    }

    private void firewoodRefusalCheck() {
        boolean pastTense;
        World world;
        if (this.age % 20 != 0 || !((world = this.getEntityWorld()) instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        if (!this.foodRefusal.isEmpty() && (REFUSAL_TIRED.equals(this.foodRefusal) ? !Tiredness.tired(this) : !Wood.rain(world3, this))) {
            this.foodRefusal = "";
        }
        if (this.firewoodRefusal.isEmpty()) {
            return;
        }
        pastTense = REFUSAL_RAIN.equals(this.firewoodRefusal) ? !Wood.rain(world3, this) : !Tiredness.tired(this);
        if (pastTense) {
            this.firewoodRefusal = "";
        }
    }

    private void byHomeCheck() {
        Task now2 = this.tasks.current();
        boolean occupied = now2 != null && !(now2 instanceof NothingToDo) && !"ходить за мной".equals(now2.name()) && !(now2 instanceof HomeIdle) && !(now2 instanceof AtEntrance);
        PlayerEntity you = this.getEntityWorld().getClosestPlayer(this.getX(), this.getY(), this.getZ(), -1.0, who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2) && who2.isAlive());
        boolean inMine = this.mine.cannotBehindByYou();
        boolean nearby = you != null && (double)this.distanceTo((Entity)you) <= 60.0 && !inMine;
        boolean homeExists = this.home.home() != null;
        boolean watch = you == null && this.getEntityWorld().getPlayers().stream().anyMatch(PlayerEntity::isSpectator);
        boolean died = you == null && this.getEntityWorld().getPlayers().stream().anyMatch(p -> !p.isAlive() && !p.isSpectator());
        if (this.homeAlongButton) {
            double to = you == null ? Double.MAX_VALUE : (double)this.distanceTo((Entity)you);
            if (to > 60.0) {
                this.homeParted = true;
            }
            // Два перехода CFR («ещё не разошлись» и «ещё далеко от дома») вели в один блок.
            if (homeExists && !this.switched("ходить за мной") && this.homeParted && to <= (this.homeSteppedTo ? 60.0 : 20.0)) {
                this.byHome = true;
                this.wasOccupied = occupied;
                return;
            }
            this.homeAlongButton = false;
            this.homeParted = false;
            McFriend.LOGGER.info("Боря: «Иди домой» — всё, {}", (homeExists == false ? "дома нет" : (this.switched("ходить за мной") != false ? "«Иди за мной»" : "ты пришёл")));
        }
        if (!(!this.wasOccupied && !watch && !this.mine.timeToHome(this) && !SeasonalWork.earlyHome(this) || occupied || nearby || !homeExists || this.switched("ходить за мной") || this.byHome || died || this.onFootAfterDeaths || this.ownMine.inTrip())) {
            this.byHome = true;
            McFriend.LOGGER.info("Боря: освободился без тебя — буду у дома");
        }
        if (this.byHome && (nearby || this.switched("ходить за мной") || !homeExists)) {
            this.byHome = false;
            McFriend.LOGGER.info("Боря: у дома — всё, {}", (nearby != false ? "ты пришёл" : (this.switched("ходить за мной") != false ? "«Иди за мной»" : "дома нет")));
        }
        this.wasOccupied = occupied;
    }

    public boolean wasNearby() {
        return this.wasNearby;
    }

    public void onFootTowardYou() {
        this.onFootAfterDeaths = true;
        this.wasNearby = false;
        if (!this.getEntityWorld().isClient) {
            OwnLoading.hold(this);
        }
    }

    public boolean onFootAfterDeaths() {
        return this.onFootAfterDeaths || this.otherWorld.homeOnFoot();
    }

    private void afterDeathsCheck() {
        World world = this.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        PlayerEntity you = world3.getClosestPlayer(this.getX(), this.getY(), this.getZ(), -1.0, who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2) && who2.isAlive());
        if (!(you instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity)you;
        int deaths = player.getStatHandler().getStat(Stats.CUSTOM.getOrCreateStat(Stats.DEATHS));
        double far = this.distanceTo((Entity)player);
        if (this.yourDeaths < 0 || deaths < this.yourDeaths) {
            this.yourDeaths = deaths;
        } else if (deaths > this.yourDeaths) {
            this.yourDeaths = deaths;
            if (far > 60.0) {
                this.onFootAfterDeaths = true;
                this.wasNearby = false;
                McFriend.LOGGER.info("Боря: ты умер — иду к тебе пешком, без телепорта, пока не подойду ближе {} (ты в {} бл)", String.format("%.0f", 60.0), String.format("%.0f", far));
            }
        }
        if (this.onFootAfterDeaths && far <= 60.0) {
            this.onFootAfterDeaths = false;
            McFriend.LOGGER.info("Боря: дошёл до тебя после твоей смерти (в {} бл) — телепорт снова можно", String.format("%.0f", far));
        }
    }

    private void nearbyCheck() {
        PlayerEntity you;
        boolean free;
        Task now2 = this.tasks.current();
        boolean bl = free = !this.ordered() && (now2 == null || now2 instanceof NothingToDo || now2 instanceof AtEntrance || BEHIND_ME.equals(now2.name()));
        if (!free) {
            boolean errandWithButton;
            boolean bl2 = errandWithButton = this.firewood != null && this.firewood.behindMe || this.foundFood != null && this.foundFoodBehindMe;
            if (!(!this.wasNearby || this.switched(BEHIND_ME) || errandWithButton || now2 instanceof Eat && this.switched(BEHIND_ME) || now2 instanceof Fight || now2 instanceof Foe)) {
                this.wasNearby = false;
            }
            return;
        }
        if (!this.wasNearby && (you = this.getEntityWorld().getClosestPlayer(this.getX(), this.getY(), this.getZ(), -1.0, who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2) && who2.isAlive())) != null && (double)this.distanceTo((Entity)you) <= 60.0) {
            this.wasNearby = true;
            McFriend.LOGGER.info("Боря: рядом с тобой — отстану, догоню телепортом");
        }
    }

    public PickedUp pickedUp() {
        return this.pickedUp;
    }

    public Collection<PickedUp> picksUp() {
        return Collections.unmodifiableCollection(this.picksUp);
    }

    private void noteGift(ItemStack what, PlayerEntity from) {
        if (from == null || what.isEmpty()) {
            return;
        }
        Task now = this.tasks.current();
        this.diary.write(this.getEntityWorld().getTime(), GAVE, what.getName().getString(), Registry.ITEM.getId(what.getItem()).toString(), what.getCount(), now == null ? "" : now.name());
        Talk.gift(this, from, what);
        EmotecraftModule.play(this, BoryaGesture.CHEER);
    }

    public boolean startGesture(BoryaGesture gesture) {
        if (this.getEntityWorld().isClient || this.age < this.gestureUntil) return false;
        this.gestureUntil = this.age + gesture.duration();
        this.getEntityWorld().sendEntityStatus(this, gesture.event());
        return true;
    }

    @Override
    public void handleStatus(byte event) {
        BoryaGesture received = BoryaGesture.fromEvent(event);
        if (received == null) {
            super.handleStatus(event);
            return;
        }
        this.gesture = received;
        this.gestureStartedAt = this.age;
        this.gestureUntil = this.age + received.duration();
    }

    public BoryaGesture currentGesture() {
        return this.age < this.gestureUntil ? this.gesture : null;
    }

    public int gestureStartedAt() {
        return this.gestureStartedAt;
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        this.notes.tidy(this.getEntityWorld().getTime());
        this.gather();
        this.homeBuilding.offer(this);
        for (Panel.Flip flip : Panel.flips(this.getEntityId())) {
            this.flip(flip.name(), flip.on());
        }
        TalkPanel.take(this);
        for (Panel.Edit edit : Panel.take(this.getEntityId())) {
            this.meters.set(edit.meter(), edit.value());
        }
        for (Panel.Forget forget : Panel.forgets(this.getEntityId())) {
            this.diary.drop(forget.entry());
        }
        this.tired.tick(this);
        if (this.ordered && Tiredness.withoutStrength(this)) {
            McFriend.LOGGER.info("Боря: сил нет — приказ бросаю");
            this.stop();
            Remark.say2(this, Lines.WITHOUT_STRENGTH, null);
        }
        this.grumbling3();
        this.changeDue();
        this.whenYouWillCome();
        this.throwName2.tick(this);
        this.lookOnPrepThrow();
        this.grumblingLook();
        this.lookForNowSay2();
        this.answerLook();
        this.youDatLook();
        this.afterBrawlLook();
        if (Tiredness.step(this) && !this.runsAway) {
            this.onPrepStep(REFUSAL_TIRED);
        }
        for (Meters.Change change : this.meters.tick()) {
            McFriend.LOGGER.info("Боря: {} {} — пояс {} из {}", new Object[]{change.meter().name(), change.down() ? "упало до" : "поднялось до", change.to(), change.meter().levels() - 1});
        }
        this.ears().sky((Entity)this);
        this.ears().blast((Entity)this);
        this.watched.tick(this);
        this.weather.tick(this);
        this.sheltered2.tick(this);
        WeatherPanel.borya(this);
        if (this.home.tick(this)) {
            this.eventHome.check(this, this.home.player(), this.home.last());
            this.bed.check(this);
        }
        if (this.age % 20 == 0) {
            this.bed.look(this);
        }
        if (this.age % 20 == 0) {
            this.bed.sayAboutItNew(this);
        }
        this.mine.tick(this);
        this.ownMine.tick(this);
        this.parting.tick(this);
        this.hunger.tick(this);
        this.afterDeathsCheck();
        this.byHomeCheck();
        boolean quiet = this.silentWithoutYouDat();
        this.met.silent(quiet);
        this.said.silent(quiet);
        if (this.greet && this.age % 5 == 0) {
            Appearance.greet(this);
        }
        this.firewoodRefusalCheck();
        this.nearbyCheck();
        if (this.age % 20 == 0) {
            this.behindMeFarCheck();
            this.youWasWritten();
        }
        this.enemy.tick(this);
        this.heals();
        if (this.refusalConduct && this.getEntityWorld().isDay()) {
            this.refusalConduct = false;
        }
        if (this.switched(BEHIND_ME) && Appearance.firstBottom(this.getEntityWorld())) {
            this.flip(BEHIND_ME, false);
        }
        if (this.throwName && this.getEntityWorld().isDay()) {
            this.throwName = false;
        }
        this.pointsBorya();
        this.waitAnswer();
        Teleport.tick(this);
        this.longRun.tick(this);
        if (!net.donila.friend.module.dynamictrees.DynamicTreesModule.waiting(this) || FriendModules.ridingWithPlayer(this)) {
            this.tasks.tick(this);
        }
        this.gear.tick(this);
        this.stockBlock.tick(this);
        this.stockTree.tick(this);
        this.stockIron.tick(this);
        this.grove.tick(this);
        this.building22.tick(this);
        this.underGround.tick(this);
        this.pickaxe.tick(this);
        this.otherWorld.tick(this);
        this.shieldSlows();
        if (this.isSleeping() && !(this.tasks.current() instanceof Sleep)) {
            this.wakeUp();
            this.bubble.sleep(false);
        } else if (this.isSleeping()) {
            this.getSleepingPosition().ifPresent(toward -> {
                this.setPosition((double)toward.getX() + 0.5, (double)toward.getY() + 0.6875, (double)toward.getZ() + 0.5);
                this.setVelocity(Vec3d.ZERO);
            });
        }
        this.water.tick(this);
        this.aboutRain.tick(this);
        this.aboutTired.tick(this);
        if (Panel.running() && ++this.sinceShown >= 5) {
            this.sinceShown = 0;
            Panel.publish(this.getEntityId(), this.snapshot());
        }
    }

    private String snapshot() {
        StringBuilder json = new StringBuilder();
        json.append("{\"кто\":").append(this.getEntityId()).append(",\"имя\":").append(Panel.quote(this.getName().getString())).append(",\"где\":").append(Panel.quote(String.format("%d, %d, %d", this.getBlockPos().getX(), this.getBlockPos().getY(), this.getBlockPos().getZ()))).append(",\"дело\":").append(Panel.quote(this.ordered ? "приказ человека" : this.tasks.now())).append(",\"здоровье\":").append(Panel.quote(String.format(Locale.ROOT, "%.1f из %.0f", Float.valueOf(this.getHealth()), Float.valueOf(this.getMaxHealth())))).append(",\"погода\":").append(Panel.quote(this.weather.now2().word())).append(",\"мокрый\":").append(this.water.wet3() ? this.water.levelN() : 0).append(",\"вВоде\":").append(this.water.inWater()).append(",\"укрытие\":").append(Panel.quote(this.sheltered2.word())).append(",\"показатели\":[");
        boolean first = true;
        for (Meter meter : this.meters.all()) {
            if (!first) {
                json.append(',');
            }
            first = false;
            json.append("{\"имя\":").append(Panel.quote(meter.name())).append(",\"число\":").append(BoryaEntity.round(meter.value())).append(",\"низ\":").append(BoryaEntity.round(meter.min())).append(",\"верх\":").append(BoryaEntity.round(meter.max())).append(",\"пояс\":").append(meter.level()).append(",\"поясов\":").append(meter.levels()).append(",\"заминуту\":").append(BoryaEntity.round(meter.perMinute())).append(",\"границы\":[");
            double[] dArray = meter.edges();
            for (int i = 0; i < dArray.length; ++i) {
                if (i > 0) {
                    json.append(',');
                }
                json.append(BoryaEntity.round(dArray[i]));
            }
            json.append("]}");
        }
        json.append("],\"выключатели\":[");
        boolean firstSwitch = true;
        for (Map.Entry<String, Boolean> entry : this.switches.entrySet()) {
            if (!firstSwitch) {
                json.append(',');
            }
            firstSwitch = false;
            json.append("{\"имя\":").append(Panel.quote(entry.getKey())).append(",\"включён\":").append(entry.getValue()).append('}');
        }
        json.append("],\"журнал\":[");
        long l = this.getEntityWorld().getTime();
        boolean firstEntry = true;
        for (Diary.Entry entry : this.diary.all(l)) {
            if (!firstEntry) {
                json.append(',');
            }
            firstEntry = false;
            json.append("{\"номер\":").append(entry.id()).append(",\"назад\":").append((l - entry.when()) / 20L).append(",\"что\":").append(Panel.quote(entry.what())).append(",\"с\":").append(Panel.quote(entry.detail())).append(",\"вещь\":").append(Panel.quote(entry.thing())).append(",\"сколько\":").append(entry.count()).append(",\"дело\":").append(Panel.quote(entry.chapter())).append(",\"почему\":").append(Panel.quote(entry.why())).append(",\"кому\":").append(Panel.quote(entry.whom())).append(",\"где\":").append(Panel.quote(entry.place())).append(",\"когда\":").append(Panel.quote(entry.daytime())).append(",\"класс\":").append(Panel.quote(Diary.categoryEvent((String)entry.what()).name)).append('}');
        }
        return json.append("]}").toString();
    }

    public boolean switched(String name) {
        return Boolean.TRUE.equals(this.switches.get(name));
    }

    public void flip(String name, boolean on) {
        if (this.switches.containsKey(name)) {
            this.switches.put(name, on);
        }
        if (BEHIND_ME.equals(name)) {
            this.behindMePlace = null;
        }
    }

    public BlockPos behindMePlace() {
        return this.behindMePlace;
    }

    public long behindMeWith() {
        return this.behindMeWith;
    }

    public void behindMeFromHere(BlockPos place3, long with) {
        this.behindMePlace = place3;
        this.behindMeWith = with;
    }

    private static String round(double raw) {
        return String.format(Locale.ROOT, "%.2f", raw);
    }

    public boolean ordered() {
        return this.ordered;
    }

    public int trip() {
        return this.trip;
    }

    public Tasks tasks() {
        return this.tasks;
    }

    public boolean hurrying() {
        return this.hurry;
    }

    public void hurry(boolean hurry) {
        this.hurry = hurry;
    }

    @Override
    protected boolean runsNow() {
        if (Tiredness.step(this) && !this.runsAway) {
            return false;
        }
        if (this.ordered) {
            return super.runsNow();
        }
        if (this.runsAway || this.caughtUp) {
            return true;
        }
        return this.hurry && super.runsNow();
    }

    public void caughtUp(boolean must) {
        this.caughtUp = must;
    }

    public boolean runsAwayNow() {
        return this.runsAway;
    }

    public void runsAway(boolean must) {
        this.runsAway = must;
    }

    public boolean runOffFromAngry() {
        return this.runOffFromAngry;
    }

    public void runOffFromAngry(boolean must) {
        if (must && !this.runOffFromAngry) {
            this.eyes().onPrepRun();
        }
        this.runOffFromAngry = must;
    }

    @Override
    protected boolean mayRunInstead() {
        if (Tiredness.step(this) && !this.runsAway) {
            return false;
        }
        return this.ordered || this.hurry;
    }

    @Override
    public boolean sendTo(BlockPos destination, PlayerEntity owner) {
        if (owner != null && this.refusesHelp(owner)) {
            this.answer2(McFriend.id("player_hit_refuse"), owner);
            return false;
        }
        if (this.staysDry() && this.inRain(destination, destination.add(0, Weather.head(this).getY() - this.getBlockPos().getY(), 0))) {
            return false;
        }
        if (owner != null && this.perished) {
            return false;
        }
        if (owner != null && (Tiredness.withoutStrength(this) || this.inFaint())) {
            McFriend.LOGGER.info("Боря: приказ не беру — сил нет");
            Remark.say2(this, Lines.NOT_I_WILL_GO, null);
            return false;
        }
        this.ordered = owner != null;
        this.digging = false;
        this.underOneself = false;
        this.underGroundDig = false;
        this.upWaitWith = -1L;
        ++this.trip;
        this.crouch = false;
        return super.sendTo(destination, owner);
    }

    @Override
    public void stop() {
        super.stop();
        this.ordered = false;
        this.digging = false;
        this.underOneself = false;
        this.underGroundDig = false;
        this.upWaitWith = -1L;
        ++this.trip;
    }

    @Override
    protected void fled() {
        ++this.trip;
        this.crouch = false;
    }

    public void requestTeleport(double destX, double destY, double destZ) {
        super.requestTeleport(destX, destY, destZ);
        this.holdAfterTransfer();
    }

    private void holdAfterTransfer() {
        World world = this.getEntityWorld();
        if (world instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            if (this.isAlive() && !this.removed) {
                world3.getChunk(new ChunkPos(this.getBlockPos()).x, new ChunkPos(this.getBlockPos()).z);
                OwnLoading.hold(this);
            }
        }
    }

    public void aimedIn(BlockPos cell) {
        this.aimedIn = cell.toImmutable();
        this.aimedWhen = this.getEntityWorld().getTime();
    }

    public BlockPos aimedIn() {
        return this.aimedIn;
    }

    public long aimedWhen() {
        return this.aimedWhen;
    }

    public void brokeNearby(BlockPos block) {
        this.brokeWhere = block.toImmutable();
        this.brokeWhen = this.getEntityWorld().getTime();
    }

    public BlockPos brokeWhere() {
        return this.brokeWhere;
    }

    public long brokeWhen() {
        return this.brokeWhen;
    }

    @Override
    protected boolean standAWhile(Move move) {
        return super.standAWhile(move) || this.water.standAWhile(this, move) || this.standsLook() || this.standsOnPrepSound();
    }

    public void standsOnPrepSound2(int tick2) {
        this.standsOnPrepSoundTo = this.age + tick2;
    }

    private boolean standsOnPrepSound() {
        return this.age < this.standsOnPrepSoundTo && this.isOnGround() && !this.isTouchingWater() && !this.isClimbing();
    }

    @Override
    protected boolean hasWaterDoor() {
        return true;
    }

    @Override
    protected Danger angryNearby() {
        if (!this.inPathHome()) {
            return Danger.NONE;
        }
        ArrayList<Vec3d> where = new ArrayList<Vec3d>();
        for (MobEntity m2 : this.getEntityWorld().getEntitiesByClass(MobEntity.class, this.getBoundingBox().expand(48.0), m -> m instanceof Monster && m.isAlive())) {
            boolean hit;
            boolean bl = hit = m2 == this.getAttacker() && this.age - this.getLastAttackedTime() <= 40;
            if (!this.enemy.know(m2) && m2.getTarget() != this && !hit) continue;
            where.add(m2.getPos());
        }
        return where.isEmpty() ? Danger.NONE : new Danger(List.copyOf(where));
    }

    @Override
    protected boolean detourAngry() {
        return this.tasks.current() instanceof HomeIdle;
    }

    @Override
    public Moves.Body body() {
        Moves.Digging dig2;
        Moves.Body body = super.body();
        body = body.digging(body.digging().withShaft());
        if (this.underOneself) {
            Moves.Digging dig22;
            Moves.Digging digging = dig22 = this.ordered ? body.digging() : body.digging().only(Moves.Only.NATURE).own(this.building2.block2());
            if (this.digBehindBlock && !this.ordered) {
                dig22 = dig22.foreign(this.yourNearby());
            }
            Moves.Body last2 = body.digging(dig22.lastResort()).laying(Moves.Laying.NO);
            return this.ordered || this.swimming ? last2 : last2.afraidOfWater();
        }
        if (this.ordered) {
            return body;
        }
        Moves.Laying spreads = this.building3 || this.underGroundDig ? body.laying().cautious() : Moves.Laying.NO;
        boolean inMine = this.inMineDig();
        dig2 = this.underGroundDig || inMine ? body.digging().only(this.existsPickaxe() ? Moves.Only.ANY : Moves.Only.SOFT).own(this.building2.block2()).foreign(this.yourNearby()) : body.digging().only(Moves.Only.NATURE).own(this.building2.block2());
        if (this.digBehindBlock) {
            dig2 = dig2.foreign(this.yourNearby());
        }
        Moves.Body self = body.digging(this.digging || inMine || this.getsOutOutward() ? dig2 : dig2.underfootOnly()).laying(spreads);
        Moves.Body result = this.swimming ? self : self.afraidOfWater();
        return result.danger(this.angryNearby());
    }

    public void swimming(boolean may) {
        this.swimming = may;
    }

    public void building3(boolean may) {
        this.building3 = may;
    }

    public void buildingIfNo(boolean may) {
        this.buildingIfNo = may;
    }

    public void digBehindBlock(boolean may) {
        this.digBehindBlock = may;
    }

    private Set<BlockPos> yourNearby() {
        World world = this.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return Set.of();
        }
        ServerWorld world3 = (ServerWorld)world;
        HashSet<BlockPos> your = new HashSet<BlockPos>();
        for (long toward : Placed.of(world3).nearby(this.getBlockPos(), 72)) {
            your.add(BlockPos.fromLong((long)toward));
        }
        your.addAll(this.ownMine().notDig());
        return your;
    }

    public boolean existsThanBuilding() {
        return this.howMany(Items.COBBLESTONE) + this.howMany(Items.DIRT) > 0;
    }

    @Override
    protected boolean spreadAtAll() {
        return !this.ordered || super.spreadAtAll();
    }

    @Override
    protected boolean brick(ItemStack stack) {
        return super.brick(stack) && (this.ordered || stack.getItem() == Items.COBBLESTONE || stack.getItem() == Items.DIRT);
    }

    @Override
    protected int brick2(ItemStack found) {
        return this.ordered ? super.brick2(found) : this.howMany(Items.COBBLESTONE) + this.howMany(Items.DIRT);
    }

    @Override
    protected void placed(BlockPos cell) {
        if (!this.ordered) {
            this.building2.placed(cell);
        }
    }

    public Building building2() {
        return this.building2;
    }

    public void swimmingTo(long to) {
        this.swimmingTo = to;
    }

    @Override
    protected boolean swimAlongDoes() {
        return this.getEntityWorld().getTime() < this.swimmingTo;
    }

    public void withoutShovel(boolean cannot) {
        this.withoutShovel = cannot;
    }

    public boolean underGroundDig() {
        return this.underGroundDig;
    }

    private boolean inMineDig() {
        ServerWorld world3;
        World world;
        return !this.onFoot && (world = this.getEntityWorld()) instanceof ServerWorld && Where.underGround(world3 = (ServerWorld)world, this.getBlockPos());
    }

    public void onFoot(boolean only) {
        this.onFoot = only;
    }

    private boolean underGroundDigExists() {
        if (this.getsOutOutward()) {
            return true;
        }
        Task task2 = this.tasks().current();
        if (task2 == null || task2 instanceof ShowsOre || task2 instanceof LooksOver || task2 instanceof NothingToDo) {
            return false;
        }
        BlockPos goals2 = this.goalsMove();
        return goals2 != null && this.getEntityWorld().getClosestPlayer((double)goals2.getX() + 0.5, (double)goals2.getY(), (double)goals2.getZ() + 0.5, 8.0, who2 -> !who2.isSpectator() && who2.isAlive()) != null;
    }

    @Override
    protected boolean upWithoutPickaxe(BlockPos from) {
        World world;
        if (this.existsPickaxe() || !((world = this.getEntityWorld()) instanceof ServerWorld)) {
            return false;
        }
        ServerWorld world3 = (ServerWorld)world;
        long now2 = world3.getTime();
        if (this.upWaitWith >= 0L && now2 - this.upWaitWith > 600L) {
            return false;
        }
        int x = from.getX();
        int z = from.getZ();
        world3.getChunk(x >> 4, z >> 4);
        BlockPos above = new BlockPos(x, world3.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z), z);
        if (Teleport.up(this, above)) {
            this.upWaitWith = -1L;
            McFriend.LOGGER.info("Боря: выбираюсь наверх, а кирки нет — камень рукой не ломаю: наверх над собой, в {}, дальше пешком", this.getBlockPos().toShortString());
            return true;
        }
        if (this.upWaitWith < 0L) {
            this.upWaitWith = now2;
            McFriend.LOGGER.info("Боря: выбираюсь наверх, а кирки нет — наверх перенестись не вышло (ты видишь или места нет): жду");
        }
        return true;
    }

    public boolean existsPickaxe() {
        if (BoryaEntity.pickaxe(this.getMainHandStack()) || BoryaEntity.pickaxe(this.getOffHandStack())) {
            return true;
        }
        for (int i = 0; i < this.bag().size(); ++i) {
            if (!BoryaEntity.pickaxe(this.bag().getStack(i))) continue;
            return true;
        }
        return false;
    }

    private static boolean pickaxe(ItemStack s) {
        return s.getItem() instanceof PickaxeItem && !FormerOwnerPickaxe.hid(s) && BoryaSack.alongStrength(s);
    }

    @Override
    protected boolean mustReach() {
        return this.underOneself;
    }

    @Override
    protected boolean afterLast() {
        if (!this.underOneself) {
            return false;
        }
        this.underOneself = false;
        if (this.usuallyEmpty() || this.longAgoNotNearest()) {
            return false;
        }
        if (this.usuallyExhausted()) {
            this.circleWithoutSense = this.nearestTick() == this.circleNearestTick ? this.circleWithoutSense + 1 : 1;
            this.circleNearestTick = this.nearestTick();
            if (this.circleWithoutSense >= 2) {
                this.circleWithoutSense = 0;
                McFriend.LOGGER.info("Боря: поиск обшарил всё, дороги нет и с копанием, второй круг подряд — сдаюсь сразу");
                return false;
            }
        } else {
            this.circleWithoutSense = 0;
        }
        McFriend.LOGGER.info("Боря: последняя попытка пути до цели не дала — снова обычный поиск");
        return true;
    }

    @Override
    protected boolean tryHarder(String why) {
        ServerWorld worldUnderGround;
        World world;
        if (this.onFoot) {
            return false;
        }
        if (this.buildingIfNo && !this.building3 && !this.underOneself) {
            this.building3 = true;
            McFriend.LOGGER.info("Боря: {} — пешком к тебе не пройти, строю дорогу", why);
            return true;
        }
        if (!this.underGroundDig && !this.underOneself && (world = this.getEntityWorld()) instanceof ServerWorld && Where.underGround(worldUnderGround = (ServerWorld)world, this.getBlockPos()) && this.underGroundDigExists()) {
            this.underGroundDig = true;
            this.digging = true;
            McFriend.LOGGER.info("Боря: {} — под землёй дороги нет: копаю {}, строю тем, что есть, твоё не трогаю", why, (this.existsPickaxe() ? "всё, кроме твоего" : "рукой (земля, песок, гравий)"));
            return true;
        }
        if (this.withoutShovel || this.underOneself) {
            return false;
        }
        if (this.ordered || this.digging) {
            this.underOneself = true;
            McFriend.LOGGER.info("Боря: {} — последняя попытка: копать под себя, без стройки", why);
            return true;
        }
        if (this.digBehindBlock) {
            this.digging = true;
            McFriend.LOGGER.info("Боря: {} — иду за блоками: прокапываю природное, твоё не трогаю", why);
            return true;
        }
        if (!this.stuck()) {
            McFriend.LOGGER.info("Боря: {} — но я не застрял, копать не стану", why);
            return false;
        }
        this.digging = true;
        McFriend.LOGGER.info("Боря: {} — застрял, пробую ещё раз, с лопатой (только природное)", why);
        return true;
    }

    private boolean stuck() {
        World world3 = this.getEntityWorld();
        Spots.Columns columns = Spots.of(world3);
        double growth = this.getHeight();
        ArrayDeque<BlockPos> queue = new ArrayDeque<BlockPos>();
        HashSet<BlockPos> were = new HashSet<BlockPos>();
        queue.add(this.getBlockPos());
        were.add(this.getBlockPos());
        int[][] sides = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        int[] height = new int[]{0, 1, -1, -2, -3};
        while (!queue.isEmpty()) {
            BlockPos here = (BlockPos)queue.poll();
            block1: for (int[] with : sides) {
                int z;
                int x = here.getX() + with[0];
                if (!columns.loaded(x, z = here.getZ() + with[1])) {
                    return false;
                }
                for (int dy : height) {
                    BlockPos thereTo = new BlockPos(x, here.getY() + dy, z);
                    BlockState there2 = world3.getBlockState(thereTo);
                    if (Terrain.wet(there2) || !Terrain.standable((BlockView)world3, thereTo, growth, there2)) continue;
                    if (!were.add(thereTo)) continue block1;
                    if (were.size() >= 64) {
                        return false;
                    }
                    queue.add(thereTo);
                    continue block1;
                }
            }
        }
        return true;
    }

    @Override
    public void remove() {
        this.removeWithReason(RemovalReason.DISCARDED);
    }

    public void removeWithReason(RemovalReason reason) {
        if (!this.getEntityWorld().isClient) {
            OwnLoading.release2(this, reason);
            if (reason.shouldDestroy()) {
                this.otherWorld.release2(this);
            }
        }
        super.remove();
        Panel.forget(this.getEntityId());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        SeasonalWork.load(this, nbt);
        this.bubble.readHistory(nbt);
        this.foundFood = nbt.containsUuid("НайдиЕды") ? nbt.getUuid("НайдиЕды") : null;
        this.foundFoodWith = nbt.getLong("НайдиЕдыС");
        this.foundFoodBehindMe = nbt.getBoolean("НайдиЕдыЗаМной");
        Flower.byTakeFromHand(this);
        HoldsFish.byTakeFromHand(this);
        Received.byTakeFromHand(this);
        this.flowers.load(nbt);
        this.fish.load(nbt);
        this.meters.load(nbt);
        this.tired.load(nbt);
        this.faintSaved = nbt.getBoolean("Обморок");
        this.perished = nbt.getBoolean("Погиб");
        int conduct = nbt.getInt("Проводы");
        this.conduct = conduct >= 0 && conduct < SeeOff.values().length ? SeeOff.values()[conduct] : SeeOff.NO;
        this.refusalConduct = nbt.getBoolean("ПроводыОтказ");
        this.throwName = nbt.getBoolean("ПроводыБросили");
        this.walled = nbt.contains("Замуровал") ? BlockPos.fromLong((long)nbt.getLong("Замуровал")) : null;
        this.walledWho = nbt.containsUuid("ЗамуровалКто") ? nbt.getUuid("ЗамуровалКто") : null;
        this.gear.readIt(nbt);
        this.stockBlock.readIt(nbt);
        this.stockTree.readIt(nbt, this.getEntityWorld().getTime());
        this.stockIron.readIt(nbt);
        this.grove.readIt(nbt, this.getEntityWorld().getTime());
        this.behindMePlace = nbt.contains("ЗаМнойМесто") ? BlockPos.fromLong((long)nbt.getLong("ЗаМнойМесто")) : null;
        this.behindMeWith = nbt.getLong("ЗаМнойС");
        this.wokeHimIn = nbt.contains("РазбудилиВ") ? Math.min(nbt.getLong("РазбудилиВ"), this.getEntityWorld().getTime()) : -1L;
        this.wokeHimToMorning = nbt.getBoolean("РазбудилиДоУтра");
        this.wokeHimWithoutStrength = nbt.getBoolean("РазбудилиБезСил");
        this.hurtTo = nbt.contains("ОбиделсяДо") ? Math.min(nbt.getLong("ОбиделсяДо"), this.getEntityWorld().getTime() + 1200L) : -1L;
        this.hurtBehindWallTo = nbt.getBoolean("ОбидаЗаСтену") ? this.hurtTo : -1L;
        this.hitInSleep2 = nbt.getInt("УдаровВоСне");
        this.hitInSleepWith = nbt.contains("УдарыВоСнеС") ? Math.min(nbt.getLong("УдарыВоСнеС"), this.getEntityWorld().getTime()) : -1L;
        ArrayList<BlockPos> burrow = new ArrayList<BlockPos>();
        for (long where : nbt.getLongArray("НораОткрыть")) {
            burrow.add(BlockPos.fromLong((long)where));
        }
        this.burrowOpens = List.copyOf(burrow);
        this.burrowStands = nbt.getBoolean("НораСтоя") && !burrow.isEmpty();
        ArrayList<BlockPos> entrance = new ArrayList<BlockPos>();
        for (long where : nbt.getLongArray("НораВход")) {
            entrance.add(BlockPos.fromLong((long)where));
        }
        this.burrowEntrance = burrow.isEmpty() ? List.of() : List.copyOf(entrance);
        this.notes.load(nbt);
        this.diary.load(nbt);
        this.home.load(nbt);
        this.bed.load(nbt);
        this.eventHome.load(nbt, this.getEntityWorld().getTime());
        this.met.load(nbt);
        this.said.load(nbt, this.getEntityWorld().getTime());
        this.firewood = nbt.contains("Дрова") ? Request.load(nbt.getCompound("Дрова")) : null;
        this.inventory.load(nbt.getCompound("Инвентарь"));
        this.byHome = nbt.getBoolean("УДома");
        this.homeAlongButton = nbt.getBoolean("ДомойПоКнопке");
        this.homeParted = nbt.getBoolean("ДомойРазошлись");
        this.greet = nbt.getBoolean("Поздороваться");
        this.wasNearby = nbt.getBoolean("БылРядом");
        this.behindMeFar = nbt.getBoolean("ЗаМнойДалеко");
        this.onFootAfterDeaths = nbt.getBoolean("ПешкомПослеСмерти");
        this.yourDeaths = nbt.contains("ТвоихСмертей") ? nbt.getInt("ТвоихСмертей") : -1;
        this.mine.load(nbt);
        this.ownMine.load(nbt, this.getEntityWorld().getTime());
        this.parting.load(nbt);
        this.longRun.load(nbt);
        this.underGround.load(nbt);
        this.pickaxe.load(nbt);
        this.building22.load(nbt);
        this.otherWorld.load(nbt);
        this.fromWritten = true;
        this.hunger.load(nbt, this.getEntityWorld().getTime());
        this.building2.load(nbt);
        java.util.Map<UUID, Long> hitRefusals = new java.util.HashMap<>();
        NbtList refusals = nbt.getList("PlayerHitRefusals", 10);
        for (int i = 0; i < refusals.size(); i++) {
            NbtCompound entry = refusals.getCompound(i);
            if (entry.containsUuid("Player")) hitRefusals.put(entry.getUuid("Player"), entry.getLong("Until"));
        }
        this.playerHits.restore(hitRefusals, this.getEntityWorld().getTime());
        this.poutsOnPrep = nbt.containsUuid("ДуетсяНа") ? nbt.getUuid("ДуетсяНа") : null;
        this.poutsTo = nbt.contains("ДуетсяДо") ? Math.min(nbt.getLong("ДуетсяДо"), this.getEntityWorld().getTime() + 1200L) : -1L;
        this.firewoodRefusal = nbt.getString("ДроваОтказ");
        if (nbt.contains("Выключатели")) {
            NbtCompound mine = nbt.getCompound("Выключатели");
            for (String name : this.switches.keySet()) {
                if (!mine.contains(name)) continue;
                this.switches.put(name, mine.getBoolean(name));
            }
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        SeasonalWork.save(this, nbt);
        nbt.put("SpeechHistory", this.bubble.historySnapshot());
        this.flowers.save(nbt);
        this.fish.save(nbt);
        this.meters.save(nbt);
        this.tired.save(nbt);
        nbt.putBoolean("Обморок", this.inFaint() || this.faintSaved);
        nbt.putBoolean("Погиб", this.perished);
        if (this.foundFood != null) {
            nbt.putUuid("НайдиЕды", this.foundFood);
            nbt.putLong("НайдиЕдыС", this.foundFoodWith);
            nbt.putBoolean("НайдиЕдыЗаМной", this.foundFoodBehindMe);
        }
        nbt.putInt("Проводы", this.conduct.ordinal());
        nbt.putBoolean("ПроводыОтказ", this.refusalConduct);
        nbt.putBoolean("ПроводыБросили", this.throwName);
        if (this.walled != null) {
            nbt.putLong("Замуровал", this.walled.asLong());
        }
        if (this.walledWho != null) {
            nbt.putUuid("ЗамуровалКто", this.walledWho);
        }
        this.gear.saved(nbt);
        this.stockBlock.saved(nbt);
        this.stockTree.saved(nbt);
        this.stockIron.saved(nbt);
        this.grove.saved(nbt);
        if (this.behindMePlace != null) {
            nbt.putLong("ЗаМнойМесто", this.behindMePlace.asLong());
        }
        nbt.putLong("ЗаМнойС", this.behindMeWith);
        nbt.putLong("РазбудилиВ", this.wokeHimIn);
        nbt.putBoolean("РазбудилиДоУтра", this.wokeHimToMorning);
        nbt.putBoolean("РазбудилиБезСил", this.wokeHimWithoutStrength);
        nbt.putLong("ОбиделсяДо", this.hurtTo);
        nbt.putBoolean("ОбидаЗаСтену", this.hurtTo == this.hurtBehindWallTo);
        nbt.putInt("УдаровВоСне", this.hitInSleep2);
        nbt.putLong("УдарыВоСнеС", this.hitInSleepWith);
        nbt.putLongArray("НораОткрыть", this.burrowOpens.stream().mapToLong(BlockPos::asLong).toArray());
        nbt.putBoolean("НораСтоя", this.burrowStands);
        nbt.putLongArray("НораВход", this.burrowEntrance.stream().mapToLong(BlockPos::asLong).toArray());
        this.notes.save(nbt);
        this.diary.save(nbt);
        this.home.save(nbt);
        this.bed.save(nbt);
        this.eventHome.save(nbt);
        this.met.save(nbt);
        this.said.save(nbt);
        if (this.firewood != null) {
            nbt.put("Дрова", (NbtElement)this.firewood.save());
        }
        nbt.put("Инвентарь", (NbtElement)this.inventory.save());
        nbt.putBoolean("УДома", this.byHome);
        nbt.putBoolean("ДомойПоКнопке", this.homeAlongButton);
        nbt.putBoolean("ДомойРазошлись", this.homeParted);
        nbt.putBoolean("Поздороваться", this.greet);
        nbt.putBoolean("БылРядом", this.wasNearby);
        nbt.putBoolean("ЗаМнойДалеко", this.behindMeFar);
        nbt.putBoolean("ПешкомПослеСмерти", this.onFootAfterDeaths);
        nbt.putInt("ТвоихСмертей", this.yourDeaths);
        this.mine.save(nbt);
        this.ownMine.save(nbt);
        this.parting.save(nbt);
        this.longRun.save(nbt);
        this.underGround.save(nbt);
        this.pickaxe.save(nbt);
        this.building22.save(nbt);
        this.otherWorld.save(nbt);
        this.hunger.save(nbt);
        this.building2.save(nbt);
        NbtList hitRefusals = new NbtList();
        this.playerHits.activeRefusals(this.getEntityWorld().getTime()).forEach((player, until) -> {
            NbtCompound entry = new NbtCompound();
            entry.putUuid("Player", player);
            entry.putLong("Until", until);
            hitRefusals.add(entry);
        });
        if (!hitRefusals.isEmpty()) nbt.put("PlayerHitRefusals", hitRefusals);
        if (this.poutsOnPrep != null) {
            nbt.putUuid("ДуетсяНа", this.poutsOnPrep);
            nbt.putLong("ДуетсяДо", this.poutsTo);
        }
        nbt.putString("ДроваОтказ", this.firewoodRefusal);
        NbtCompound mine = new NbtCompound();
        for (Map.Entry<String, Boolean> one : this.switches.entrySet()) {
            mine.putBoolean(one.getKey(), one.getValue().booleanValue());
        }
        nbt.put("Выключатели", (NbtElement)mine);
    }

    static {
        Diary.category2(WILL_SAY, Diary.Category.YOU_AND_HE);
        Diary.category2(WILL_SAY_BEAST_PLAYER, Diary.Category.YOU_AND_HE);
        Diary.category2(WILL_SAY_BEAST, Diary.Category.IMPRESSIONS);
        Diary.category2(WILL_SAY_ABOUT_IT_SKY, Diary.Category.IMPRESSIONS);
        Diary.category2(THROW_TALK, Diary.Category.DANGER);
        Diary.category2(WILL_SAY_ABOUT_IT_THUNDER, Diary.Category.DANGER);
        Diary.category2(FLINCH, Diary.Category.DANGER);
        Diary.category2(TNT_PLAYER, Diary.Category.YOU_AND_HE);
        Diary.category2(PERISHED, Diary.Category.DANGER);
        HIT_NOT_KNOCKS_OFF_HOME = true;
    }

    public static enum SeeOff {
        NO,
        ASKED,
        CONDUCT;

    }

    public record PickedUp(ItemStack what, PlayerEntity offFrom, long whenName, long throwName3) {
    }

    public record Wants(Predicate<ItemEntity> what, long to) {
    }
}

