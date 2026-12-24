package net.donila.friend.entity;

import net.donila.friend.module.emotecraft.BoryaGesture;
import net.donila.friend.module.emotecraft.EmotecraftModule;
import net.donila.friend.module.FriendModules;
import net.donila.friend.module.recovery.RecoveryModule;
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
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.donila.friend.platform.Platform;
import net.donila.friend.McFriend;
import net.donila.friend.debug.ActionLog;
import net.donila.friend.debug.Panel;
import net.donila.friend.debug.WeatherPanel;
import net.donila.friend.debug.FromWhere;
import net.donila.friend.diary.Diary;
import net.donila.friend.diary.When;
import net.donila.friend.diary.Where;
import net.donila.friend.drop.Drops;
import net.donila.friend.face.Eyes;
import net.donila.friend.face.Faced;
import net.donila.friend.glow.GlowSettings;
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
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Bubble;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Met;
import net.donila.friend.talk.PlayerLanguage;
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
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.DataValue;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.DynamicGameEventListener;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BoryaEntity extends WalkerEntity implements Faced, Speaks {
    private static final EntityDataAccessor<CompoundTag> FACE = SynchedEntityData.defineId(BoryaEntity.class, EntityDataSerializers.COMPOUND_TAG);
    private final Eyes eyes = new Eyes(this, FACE).headOwn(false);
    private static final EntityDataAccessor<CompoundTag> SAYS = SynchedEntityData.defineId(BoryaEntity.class, EntityDataSerializers.COMPOUND_TAG);
    private static final EntityDataAccessor<Integer> VEIN = SynchedEntityData.defineId(BoryaEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> VEIN_HOLD = SynchedEntityData.defineId(BoryaEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> LIE = SynchedEntityData.defineId(BoryaEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SHOWS = SynchedEntityData.defineId(BoryaEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> LOOKS = SynchedEntityData.defineId(BoryaEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> TIGHT = SynchedEntityData.defineId(BoryaEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> FALLEN_STATE = SynchedEntityData.defineId(BoryaEntity.class, EntityDataSerializers.BOOLEAN);
    private int crampedTo;
    private int inspectsTo;
    private static final EntityDataAccessor<Float> HUNT = SynchedEntityData.defineId(BoryaEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<ItemStack> HAND_LIGHT = SynchedEntityData.defineId(BoryaEntity.class, EntityDataSerializers.ITEM_STACK);
    private BoryaGesture gesture;
    private int gestureStartedAt;
    private int gestureUntil;
    private final MusicReaction music = new MusicReaction();
    private final Bubble bubble = new Bubble(this, SAYS);
    private final Said said = new Said();
    private final Met met = new Met();
    private ResourceLocation ordered2;
    private long orderedWhen;
    private boolean crouch;
    private static final double SHIFT = 0.5;
    private Vec3 whereCrouch;
    private boolean sneaks;
    ChunkPos ticketWhere;
    int ticketRadius;
    private boolean inShieldNow;
    private static final double DUST_OFF_FROM = 0.1;
    private long shieldCannotTo;
    private String shieldWhere;
    private long releaseIn = -4611686018427387904L;
    private static final String SLOW_SHIELD_NAME = "mcfriend:shield_slow";
    private static final UUID SHIELD_SLOW = UUID.nameUUIDFromBytes(SLOW_SHIELD_NAME.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    private final ArrayDeque<UUID> arrowInHim = new ArrayDeque<>();
    private long blastIn = -1000L;
    public static final float POTIONS_WEAKER = 2.5F;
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
    private Player grumblingOnPrep;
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
    private Player changeDueWhomDat;
    private long changeDueIn = -1L;
    private static final double CHANGE_DUE_TOOK_OUT = 3.5;
    private static final int CHANGE_DUE_GETTING_UP = 6;
    private static final int CHANGE_DUE_WAIT = 160;
    private static final double CHANGE_DUE_CAUGHT_UP = 16.0;
    private static final int CHANGE_DUE_CAUGHT_UP_TICK = 200;
    private long changeDueCaughtUpWith = -1L;
    private ResourceLocation youWillComeKind;
    private Player youWillComeWhomDat;
    private long youWillComeTo = -1L;
    public static final double YOU_WILL_COME_NEAREST = 5.0;
    private static final long NOT_CAUGHT_UP_REMEMBERS = 2400L;
    private Vec3 lookOnPrep;
    private Object lookWhose;
    private long lookWaitTo;
    private boolean lookBegan;
    private Object answer = new Object();
    private Player answer4;
    private long answerWith = -1L;
    private long answerArrived = -1L;
    private long answerIn = -1L;
    static final int ANSWER_WAIT = 200;
    static final int LOOK_ANSWER = 20;
    static final int LOOK_NOT_LONG = 40;
    private static final double JUMP_WITHOUT_FLIGHT = 16.0;
    private Lines.Phrase youDatPhrase;
    private Player youDatWho;
    private long youDatWith = -1L;
    private long youDatArrived = -1L;
    static final double YOU_DAT_NEARBY = 12.0;
    static final int AFTER_BRAWL_LOOK = 30;
    static final int AFTER_BRAWL_NOT_LONG = 60;
    private Player afterBrawlWho;
    private long afterBrawlWith;
    private long afterBrawlArrived = -1L;
    private boolean afterBrawlSay;
    private boolean blewPastSay;
    private final Throws throwName2 = new Throws();
    private static final ResourceKey<DamageType> CHANGE_DUE_KIND = ResourceKey.create(Registries.DAMAGE_TYPE, McFriend.id("borya_hit"));
    private static final float CHANGE_DUE_DAMAGE = 1.0F;
    private BlockPos walled;
    private UUID walledWho;
    private static final float VEIN_PULSE = 0.4F;
    private static final float VEIN_GOES_OUT = 0.2F;
    private static final int VEIN_ANGRY = 100;
    private int veinKnow = -1;
    private long veinWith;
    private float veinHold;
    private static final double LYING_LENGTH = 2.0;
    private static final double LYING_ASIDE = 0.35;
    private static final double LYING_EARS = 0.1;
    private boolean inBed;
    private long angryRefusalTo = -1L;
    private UUID reviving;
    private int revivalTick = -1;
    private static final int REVIVAL_TICKS = 30;
    private static final String[] REVIVAL_LINES = {
        "Ох… спасибо… я думал, всё… Есть хочется ужасно.",
        "Уф… живой… Спасибо, что поднял. Я еле стою.",
        "Голова кружится… Спасибо. Не найдётся чего-нибудь поесть?",
        "Ай… ну и досталось мне. Спасибо, друг."
    };
    private long sufferedIn = -4611686018427387904L;
    static final int HEALS_AFTER = 200;
    static final int HEALS_EVERY = 80;
    private BoryaEntity.SeeOff conduct = BoryaEntity.SeeOff.NO;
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
    private final DynamicGameEventListener<Ears> ears = new DynamicGameEventListener(new Ears(this));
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
    private final ArrayDeque<Vec3> youWas = new ArrayDeque<>();
    private UUID youWasWho;
    private boolean behindMeFar;
    public static final double FAR_OFF_FROM_HOME = 100.0;
    public static final double HOME_NEARBY = 32.0;
    private final Shelter sheltered2 = new Shelter();
    private final RainTalk aboutRain = new RainTalk();
    private final Diary diary = new Diary();
    private static final int GATHER_EVERY = 10;
    private int sinceGathered;
    private final Map<String, BoryaEntity.Wants> wants;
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
    public static volatile boolean HIT_NOT_KNOCKS_OFF_HOME = true;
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
    private BoryaEntity.PickedUp pickedUp;
    private final ArrayDeque<BoryaEntity.PickedUp> picksUp;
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
    private UUID guidedPlayer;
    private boolean guideStart;
    private final ArrayDeque<BlockPos> pathCrumbs = new ArrayDeque<>();
    private net.minecraft.resources.ResourceKey<Level> crumbWorld;
    private static final int MAX_CRUMBS = 120;

    public BoryaEntity(EntityType<? extends BoryaEntity> type, Level level) {
        super(type, level);
        this.diary
            .situation(
                () -> this.level() instanceof ServerLevel world3
                    ? new Diary.Situation(Where.word(world3, this.blockPosition()), When.word(world3, this.blockPosition()))
                    : Diary.Situation.NOT_KNOW
            );
        this.wants = new HashMap<>();
        this.helpNotMust = -2L;
        this.firewoodRefusal = "";
        this.foodRefusal = "";
        this.yourDeaths = -1;
        this.picksUp = new ArrayDeque<>();
        this.switches = new LinkedHashMap<>();
        this.switches.put("ходить за мной", false);
        this.switches.put("брать из моих сундуков", false);
        this.switches.put("говорить через ЛЛМ", false);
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

    public int getHeadRotSpeed() {
        return this.eyes != null && this.eyes.placesHead() ? this.eyes.getHeadRotSpeed() : super.getHeadRotSpeed();
    }

    @Override
    protected boolean lookEye(Vec3 whereTo, boolean work) {
        this.eyes.feet(whereTo, work);
        return true;
    }

    public boolean show3() {
        return (Boolean)this.entityData.get(SHOWS);
    }

    public void show2(boolean yes) {
        this.entityData.set(SHOWS, yes);
    }

    public boolean cramped() {
        return (Boolean)this.entityData.get(TIGHT);
    }

    public boolean isPushable() {
        return !this.cramped() && super.isPushable();
    }

    public boolean isPickable() {
        return !this.cramped() && super.isPickable();
    }

    protected void doPush(Entity entity) {
        if (!this.cramped()) {
            super.doPush(entity);
        }
    }

    public boolean inspects() {
        return (Boolean)this.entityData.get(LOOKS);
    }

    public void inspects2() {
        this.inspectsTo = this.tickCount + 2;
        if (!(Boolean)this.entityData.get(LOOKS)) {
            this.entityData.set(LOOKS, true);
        }
    }

    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            private int headStands;
            private float headWhere;

            public void clientTick() {
                BoryaEntity ya = BoryaEntity.this;
                double dx = ya.getX() - ya.xo;
                double dz = ya.getZ() - ya.zo;
                float bound = ya.getMaxHeadYRot();
                if (dx * dx + dz * dz > 2.5000003E-7F) {
                    ya.yBodyRot = ya.getYRot();
                    ya.yHeadRot = Mth.rotateIfNecessary(ya.yHeadRot, ya.yBodyRot, bound);
                    this.headWhere = ya.yHeadRot;
                    this.headStands = 0;
                } else if (!(ya.getFirstPassenger() instanceof Mob)) {
                    if (ya.inspects()) {
                        ya.yBodyRot = Mth.rotateIfNecessary(ya.yBodyRot, ya.yHeadRot, bound - 10.0F);
                        this.headWhere = ya.yHeadRot;
                        this.headStands = 0;
                    } else {
                        if (Math.abs(ya.yHeadRot - this.headWhere) > 15.0F) {
                            this.headStands = 0;
                            this.headWhere = ya.yHeadRot;
                            ya.yBodyRot = Mth.rotateIfNecessary(ya.yBodyRot, ya.yHeadRot, bound);
                        } else if (++this.headStands > 10) {
                            float share2 = Mth.clamp((this.headStands - 10) / 10.0F, 0.0F, 1.0F);
                            ya.yBodyRot = Mth.rotateIfNecessary(ya.yBodyRot, ya.yHeadRot, bound * (1.0F - share2));
                        }
                    }
                }
            }
        };
    }

    public float huntStrength() {
        return (Float)this.entityData.get(HUNT);
    }

    public void huntStrength(float STRENGTH) {
        if (Math.abs((Float)this.entityData.get(HUNT) - STRENGTH) >= 0.02F) {
            this.entityData.set(HUNT, STRENGTH);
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
            this.whereCrouch = this.position();
        }

        this.crouch = must;
    }

    public void sneaks(boolean must) {
        this.sneaks = must;
    }

    @Override
    protected boolean crouch() {
        if (!this.sneaks && !this.building22.crouch()) {
            if (this.crouch && this.whereCrouch != null && this.position().distanceToSqr(this.whereCrouch) > 0.25) {
                this.crouch = false;
            }

            return this.crouch;
        } else {
            return true;
        }
    }

    public void ordered2(ResourceLocation kind) {
        this.ordered2 = kind;
        this.orderedWhen = this.level().getGameTime();
    }

    public ResourceLocation ordered2() {
        ResourceLocation kind = this.ordered2;
        this.ordered2 = null;
        return kind != null && this.level().getGameTime() - this.orderedWhen > 100L ? null : kind;
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(FALLEN_STATE, false);
        this.entityData.define(FACE, Eyes.began());
        this.entityData.define(SAYS, Bubble.began());
        this.entityData.define(VEIN, 0);
        this.entityData.define(VEIN_HOLD, 0.0F);
        this.entityData.define(LIE, -1);
        this.entityData.define(SHOWS, false);
        this.entityData.define(HUNT, 0.0F);
        this.entityData.define(LOOKS, false);
        this.entityData.define(TIGHT, false);
        this.entityData.define(HAND_LIGHT, ItemStack.EMPTY);
    }

    /** Synchronizes the appearance of an item held from the bag. */
    public boolean setHandLight(ItemStack light) {
        ItemStack previous = this.entityData.get(HAND_LIGHT);
        if (previous.getItem() == light.getItem()) return false;
        this.entityData.set(HAND_LIGHT, light);
        return previous.isEmpty() && !light.isEmpty();
    }

    @Override
    public ItemStack getItemBySlot(EquipmentSlot slot) {
        ItemStack equipped = super.getItemBySlot(slot);
        if (slot == EquipmentSlot.OFFHAND && equipped.isEmpty() && this.level().isClientSide() && this.isAlive()) {
            return this.entityData.get(HAND_LIGHT);
        }
        return equipped;
    }

    @Override
    public Iterable<ItemStack> getHandSlots() {
        if (this.level().isClientSide() && !this.entityData.get(HAND_LIGHT).isEmpty()) {
            return java.util.Arrays.asList(this.getItemBySlot(EquipmentSlot.MAINHAND), this.getItemBySlot(EquipmentSlot.OFFHAND));
        }
        return super.getHandSlots();
    }

    @Override
    public void move(MoverType type, Vec3 motion) {
        if (type == MoverType.SELF && (motion.x != 0.0 || motion.z != 0.0) && this.staysDry()
                && this.entersRain(motion)) {
            Vec3 velocity = this.getDeltaMovement();
            if (motion.x != 0.0 && !this.entersRain(new Vec3(motion.x, motion.y, 0.0))) {
                motion = new Vec3(motion.x, motion.y, 0.0);
                this.setDeltaMovement(velocity.x, velocity.y, 0.0);
            } else if (motion.z != 0.0 && !this.entersRain(new Vec3(0.0, motion.y, motion.z))) {
                motion = new Vec3(0.0, motion.y, motion.z);
                this.setDeltaMovement(0.0, velocity.y, velocity.z);
            } else {
                motion = new Vec3(0.0, motion.y, 0.0);
                this.setDeltaMovement(0.0, velocity.y, 0.0);
            }
        }
        super.move(type, motion);
    }

    private boolean staysDry() {
        return !this.level().isClientSide && this.level().isRaining() && !this.isPassenger()
            && !this.fleeing() && !this.getsOut() && !this.climbsOutOfOwnMine()
            && !this.inRain(this.blockPosition(), Weather.head(this));
    }

    // Из своей шахты он выбирается в любую погоду: дождь кончится нескоро, а поход уже окончен.
    private boolean climbsOutOfOwnMine() {
        OwnMine.Expedition trip = this.ownMine.trip();
        return trip != null && trip.step2 == OwnMine.Step.UP;
    }

    private boolean entersRain(Vec3 motion) {
        int samples = Math.max(1, (int)Math.ceil(Math.max(Math.abs(motion.x), Math.abs(motion.z)) * 4.0));
        for (int step = 1; step <= samples; step++) {
            double progress = (double)step / samples;
            double x = this.getX() + motion.x * progress;
            double y = this.getY() + motion.y * progress;
            double z = this.getZ() + motion.z * progress;
            BlockPos feet = BlockPos.containing(x, y, z);
            BlockPos head = BlockPos.containing(x, y + this.getBbHeight(), z);
            if (this.inRain(feet, head)) return true;
        }
        return false;
    }

    private boolean inRain(BlockPos feet, BlockPos head) {
        return this.level().isRainingAt(feet) || this.level().isRainingAt(head);
    }

    private float headBeforeBoatPosition;

    @Override
    public double getMyRidingOffset() {
        return this.getVehicle() instanceof Boat ? -0.35 : super.getMyRidingOffset();
    }

    // Vanilla repositions the rider after tick() and aligns the head with the hull.
    @Override
    public void rideTick() {
        super.rideTick();
        if (this.getVehicle() instanceof Boat boat) {
            float yaw = boat.getYRot();
            float limit = this.getMaxHeadYRot();
            this.setYHeadRot(yaw + Mth.clamp(Mth.wrapDegrees(this.headBeforeBoatPosition - yaw), -limit, limit));
        }
    }

    @Override
    public void tick() {
        super.tick();
        this.noticeBreakage();
        if (!this.notInOwnWorld()) {
            if (!this.level().isClientSide && this.tickCount > this.inspectsTo && (Boolean)this.entityData.get(LOOKS)) {
                this.entityData.set(LOOKS, false);
            }

            if (!this.level().isClientSide
                && this.tickCount % 5 == 0
                && Cramped.narrow(this.level(), this.blockPosition())
                && Cramped.underGround(this.level(), this.blockPosition())
                && this.level().getNearestPlayer(this.getX(), this.getY(), this.getZ(), 8.0, who2 -> EntitySelector.NO_SPECTATORS.test(who2)) != null) {
                this.crampedTo = this.tickCount + 40;
            }

            if (!this.level().isClientSide && this.tickCount < this.crampedTo != (Boolean)this.entityData.get(TIGHT)) {
                this.entityData.set(TIGHT, this.tickCount < this.crampedTo);
            }

            this.eyes.tick();
            this.bubble.tick();
            if (!this.level().isClientSide) FriendModules.tick(this);
            if (!this.level().isClientSide && this.tickCount % 10 == 0 && this.withoutDoes() && !this.isSleeping()
                && !this.inFaint() && !this.dangerous() && this.getTarget() == null) {
                this.music.listen(this);
            }
            if (!this.level().isClientSide && this.angry() && this.tickCount % 100 == 0 && !this.bubble.say() && !this.isSleeping()) {
                this.vein(1.2F);
            }

            if (!this.level().isClientSide) {
                this.tickRevival();
                long now2 = this.level().getGameTime();
                boolean angry = now2 < this.hurtTo && this.isAlive() && !this.isSleeping() && !this.inFaint();
                Task task2 = this.tasks.current();
                boolean important = this.bubble.say() || task2 instanceof Boom || task2 instanceof Fear;
                this.eyes.angry2(angry ? (float)(this.hurtTo - now2) / 20.0F : 0.0F, important);
            }

            if (!this.level().isClientSide && this.isAlive()) {
                OwnLoading.hold(this);
                if (this.tickCount % 10 == 0) {
                    this.recordCrumb();
                }
            }

            if (!this.level().isClientSide && this.isLeashed()) {
                this.dropLeash(true, true);
            }

            if (!this.level().isClientSide && this.hasPose(Pose.SLEEPING)) {
                this.setYHeadRot(this.yBodyRot);
                this.yHeadRotO = this.yHeadRot;
                this.setXRot(0.0F);
                this.xRotO = 0.0F;
            }

            if (!this.level().isClientSide) {
                boolean burns = this.isOnFire() && this.isAlive();
                if (burns && !this.burns) {
                    this.caughtFire();
                }

                this.burns = burns;
            }

            if (!this.level().isClientSide) {
                ActionLog.tick(this);
            } else {
                ActionLog.tickClient(this);
            }
        }
        this.headBeforeBoatPosition = this.getYHeadRot();
    }

    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.CAT_HURT;
    }

    public void knockback(double strength, double x, double z) {
        if (!this.inShieldNow) {
            super.knockback(strength, x, z);
        }
    }

    protected void playHurtSound(DamageSource damageSource) {
        if (!this.inShieldNow) {
            super.playHurtSound(damageSource);
        }
    }

    public boolean canSpawnSprintParticle() {
        return super.canSpawnSprintParticle() && this.getDeltaMovement().horizontalDistance() > 0.1;
    }

    public boolean canBeLeashed() {
        return false;
    }

    public boolean shieldMay() {
        return this.level().getGameTime() >= this.shieldCannotTo;
    }

    public boolean shieldLifts() {
        return this.isUsingItem() && this.getUseItem().is(Items.SHIELD);
    }

    public void liftsShield() {
        if (!this.shieldLifts() && this.getOffhandItem().is(Items.SHIELD) && this.shieldMay() && !this.gear.shieldOnlyTake(this)) {
            if (this.isUsingItem()) {
                this.stopUsingItem();
            }

            this.startUsingItem(InteractionHand.OFF_HAND);
        }
    }

    public void lowerItShield() {
        if (this.shieldLifts()) {
            this.stopUsingItem();
        }
    }

    public String shieldWhere() {
        return this.shieldWhere;
    }

    public void startUsingItem(InteractionHand hand) {
        if (this.level().isClientSide || this.level().getGameTime() != this.releaseIn) {
            super.startUsingItem(hand);
            if (!this.level().isClientSide && this.shieldLifts()) {
                this.shieldWhere = FromWhere.where(BoryaEntity.class);
            }
        }
    }

    public void stopUsingItem() {
        if (!this.level().isClientSide && this.isUsingItem()) {
            this.releaseIn = this.level().getGameTime();
        }

        if (!this.level().isClientSide && this.shieldLifts()) {
            this.shieldWhere = FromWhere.where(BoryaEntity.class);
        }

        super.stopUsingItem();
    }

    @Override
    protected void roadNo(BlockPos whereTo) {
        ActionLog.roadNo(this, whereTo);
    }

    public void hurtCurrentlyUsedShield(float amount) {
        if (this.useItem.is(Items.SHIELD) && !(amount < 3.0F)) {
            InteractionHand hand = this.getUsedItemHand();
            this.useItem.hurtAndBreak(1 + Mth.floor(amount), this, e -> {});
            if (this.useItem.isEmpty()) {
                this.shieldWhere = "щит сломался";
                this.setItemSlot(hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND, ItemStack.EMPTY);
                this.useItem = ItemStack.EMPTY;
                this.playSound(SoundEvents.SHIELD_BREAK, 0.8F, 0.8F + this.level().random.nextFloat() * 0.4F);
                Remark.say2(this, Lines.FIGHT_BROKE, null, Set.of("щит"));
            }
        }
    }

    protected void blockUsingShield(LivingEntity attacker) {
        super.blockUsingShield(attacker);
        if (attacker.canDisableShield()) {
            this.shieldCannotTo = this.level().getGameTime() + 100L;
            this.stopUsingItem();
            this.level().broadcastEntityEvent(this, (byte)30);
        }
    }

    private void shieldSlows() {
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        AttributeModifier slowly = new AttributeModifier(SHIELD_SLOW, SLOW_SHIELD_NAME, -0.8, Operation.MULTIPLY_TOTAL);
        if (speed != null && this.shieldLifts() != speed.hasModifier(slowly)) {
            if (this.shieldLifts()) {
                speed.addTransientModifier(slowly);
            } else {
                speed.removeModifier(SHIELD_SLOW);
            }
        }
    }

    public boolean arrowHitIt(UUID arrow) {
        return this.arrowInHim.contains(arrow);
    }

    public long blastIn() {
        return this.blastIn;
    }

    private long nextPotionRemark;

    public void reactToPotion(MobEffect effect) {
        long now = level().getGameTime();
        if (now < nextPotionRemark || isSleeping() || inFaint()) return;
        String id = net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.getKey(effect).getPath();
        ResourceLocation kind;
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

    public boolean addEffect(MobEffectInstance effect, Entity source) {
        return super.addEffect(weaker(effect), source);
    }

    private static MobEffectInstance weaker(MobEffectInstance effect) {
        MobEffect what = effect.getEffect();
        return what.getCategory() == MobEffectCategory.HARMFUL && !what.isInstantenous() && !effect.isInfiniteDuration()
            ? new MobEffectInstance(
                what,
                Math.max(1, Math.round(effect.getDuration() / 2.5F)),
                effect.getAmplifier(),
                effect.isAmbient(),
                effect.isVisible(),
                effect.showIcon()
            )
            : effect;
    }

    public boolean notToTalk() {
        return this.isOnFire() || this.level().getGameTime() - this.painIn < 60L;
    }

    private void caughtFire() {
        boolean willSay = !this.isSleeping() && !this.inFaint() && Remark.say2(this, Lines.BURNS, null);
        McFriend.LOGGER.info("Боря: загорелся — {}", willSay ? "фраза про огонь" : "молча");
    }

    /** Реплика под вид урона; null, если на этот урон у Бори нет отдельных слов (#72). */
    private static ResourceLocation hurtLine(DamageSource source) {
        if (source.is(DamageTypes.CACTUS)) {
            return Lines.HURT_CACTUS;
        }

        if (source.is(DamageTypes.HOT_FLOOR)) {
            return Lines.HURT_MAGMA;
        }

        if (source.is(DamageTypes.FALL)) {
            return Lines.HURT_FALL;
        }

        if (source.is(DamageTypes.DROWN)) {
            return Lines.HURT_DROWN;
        }

        if (source.is(DamageTypes.FREEZE)) {
            return Lines.HURT_FREEZE;
        }

        if (source.is(DamageTypes.SWEET_BERRY_BUSH)) {
            return Lines.HURT_BERRY_BUSH;
        }

        if (source.is(DamageTypes.IN_WALL)) {
            return Lines.HURT_SUFFOCATE;
        }

        return source.is(DamageTypes.STARVE) ? Lines.HURT_STARVE : null;
    }

    private void sayAboutDamage(DamageSource source) {
        ResourceLocation kind = hurtLine(source);
        if (kind != null && this.isAlive() && !this.isSleeping() && !this.inFaint() && Remark.say2(this, kind, null)) {
            McFriend.LOGGER.info("Боря: урон «{}» — фраза {}", source.getMsgId(), kind.getPath());
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypes.MAGIC) && source.getEntity() == null && amount > 1.0F
            || source.is(DamageTypes.INDIRECT_MAGIC) && (source.getDirectEntity() instanceof ThrownPotion || source.getDirectEntity() instanceof AreaEffectCloud)) {
            amount /= 2.5F;
        }

        if (!this.level().isClientSide && source.getDirectEntity() instanceof AbstractArrow arrow) {
            this.arrowInHim.addLast(arrow.getUUID());

            while (this.arrowInHim.size() > 8) {
                this.arrowInHim.removeFirst();
            }
        }

        boolean shield = this.shieldLifts();
        int shieldTick2 = shield ? this.getTicksUsingItem() : -1;
        boolean hold2 = this.isBlocking();
        boolean inShield = !this.level().isClientSide && this.isDamageSourceBlocked(source);
        float was = this.getHealth();
        float absorption = this.getAbsorptionAmount();
        Vec3 move2To = this.getDeltaMovement();
        this.inShieldNow = inShield && amount > 0.0F;

        boolean painful;
        try {
            painful = super.hurt(source, amount);
        } finally {
            this.inShieldNow = false;
        }

        if (!this.level().isClientSide && source.getEntity() instanceof Player player && !player.isSpectator()) {
            this.pushed2(player);
        }

        if (inShield && amount > 0.0F) {
            this.playSound(SoundEvents.SHIELD_BLOCK, 1.0F, 0.8F + this.level().random.nextFloat() * 0.4F);
        }

        if (painful && !this.level().isClientSide && source.is(DamageTypeTags.IS_EXPLOSION)) {
            this.blastIn = this.level().getGameTime();
        }

        if (inShield && source.getDirectEntity() instanceof AbstractArrow && this.getRandom().nextInt(3) == 0) {
            Remark.say2(this, Lines.FIGHT_IN_SHIELD, this.tasks.current());
        }

        if (!this.level().isClientSide && (painful || inShield) && (source.getEntity() != null || source.getDirectEntity() != null)) {
            ActionLog.alongHim(this, source, was, shield, shieldTick2, hold2, inShield, this.getDeltaMovement().subtract(move2To).horizontalDistance());
        }

        if (painful && !this.level().isClientSide) {
            this.eyes.hit(source);
            this.painIn = this.level().getGameTime();
            this.crouch = false;
            if (source.getEntity() != null || source.getDirectEntity() != null) {
                this.bubble.fallSilent();
                if (!Foe.hitNotKnocksOff(this) && !this.hitNotKnocksOffRoadHome(source)) {
                    this.tasks.interrupted(this, "ударили");
                }
            }
        }

        if (painful
            && !this.level().isClientSide
            && source.is(DamageTypeTags.IS_EXPLOSION)
            && source.getEntity() instanceof Creeper creeper
            && Fight.waitBlast(creeper, this.level().getGameTime())) {
            Fight.dashedGrazes(this);
        }

        if (painful && !this.level().isClientSide) {
            if (net.donila.friend.settings.HitReactions.enabled()
                    && (this.getHealth() < was || this.getAbsorptionAmount() < absorption)
                    && source.getEntity() instanceof Player hitter) {
                this.reactToPlayerHit(hitter);
            } else {
                this.sayAboutDamage(source);
            }
        }

        return painful;
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
        super.onSyncedDataUpdated(data);
        if (this.eyes != null) {
            this.eyes.numbers2(data);
            this.bubble.numbers2(data);
        }
    }

    public void onSyncedDataUpdated(List<DataValue<?>> entries) {
        super.onSyncedDataUpdated(entries);
        if (this.eyes != null) {
            this.eyes.numbers(entries);
            this.bubble.numbers(entries);
        }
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

    public boolean grumbling2(ResourceLocation kind, Set<String> exists, Player whomDat) {
        if (!Remark.say2(this, kind, this.grumbling, exists)) {
            return false;
        }

        this.grumblingOnPrep = whomDat;
        return true;
    }

    public boolean grumblingNotLook(ResourceLocation kind) {
        this.grumblingOnPrep = null;
        return Remark.say2(this, kind, this.grumbling, Set.of());
    }

    public Player grumblingOnPrep() {
        return this.grumblingOnPrep;
    }

    private void grumbling3() {
        if (this.grumblingOnPrep != null
            && (
                !this.bubble.my(this.grumbling)
                    || !this.grumblingOnPrep.isAlive()
                    || this.grumblingOnPrep.level() != this.level()
                    || this.grumblingOnPrep.distanceTo(this) > 16.0
            )) {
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

    public boolean refusesHelp(Player player) {
        return net.donila.friend.settings.HitReactions.enabled() && this.playerHits.refuses(player.getUUID(), this.level().getGameTime());
    }

    private void reactToPlayerHit(Player player) {
        if (player.isSpectator() || !this.isAlive() || this.inFaint()) return;
        long now = this.level().getGameTime();
        int hits = this.playerHits.hit(player.getUUID(), now);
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

    public void pouts(Player onPrep, long to) {
        this.poutsOnPrep = onPrep.getUUID();
        this.poutsTo = to;
    }

    public boolean poutsOnPrep(Entity who2) {
        return who2 != null && this.poutsOnPrep != null && this.poutsOnPrep.equals(who2.getUUID()) && this.level().getGameTime() < this.poutsTo;
    }

    public Player poutsOnPrepWhomGen() {
        return this.poutsOnPrep != null && this.level().getGameTime() < this.poutsTo ? this.level().getPlayerByUUID(this.poutsOnPrep) : null;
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

    public Player pushed(long tick2) {
        return this.pushedWho != null && this.level().getGameTime() - this.pushedIn <= tick2 ? this.level().getPlayerByUUID(this.pushedWho) : null;
    }

    private void pushed2(Player who2) {
        this.pushedWho = who2.getUUID();
        this.pushedIn = this.level().getGameTime();
    }

    public void push(Entity entity) {
        if (!this.level().isClientSide && entity instanceof Player player && !player.isSpectator()) {
            this.pushed2(player);
        }

        super.push(entity);
    }

    public void willSayWhenYouWillCome(ResourceLocation kind, Player whomDat, long remembersTick2) {
        this.youWillComeKind = kind;
        this.youWillComeWhomDat = whomDat;
        this.youWillComeTo = this.level().getGameTime() + remembersTick2;
    }

    public ResourceLocation willSayWhenYouWillCome() {
        return this.youWillComeKind;
    }

    private void whenYouWillCome() {
        if (this.youWillComeKind != null) {
            Player you = this.youWillComeWhomDat;
            if (this.level().getGameTime() > this.youWillComeTo || you == null || !you.isAlive() || you.level() != this.level()) {
                this.youWillComeKind = null;
                this.youWillComeWhomDat = null;
            } else if (!(you.distanceTo(this) > 5.0) && !this.isSleeping() && !this.inFaint() && !this.bubble.say()) {
                ResourceLocation kind = this.youWillComeKind;
                this.youWillComeKind = null;
                this.youWillComeWhomDat = null;
                this.grumbling2(kind, Set.of(), you);
                McFriend.LOGGER.info("Боря: ты подошёл — «{}»", kind.getPath());
            }
        }
    }

    private void grumblingLook() {
        if (this.grumblingOnPrep != null && this.bubble.whose() == this.grumbling && !this.isSleeping() && !this.inFaint() && this.eyes().who2() != this.grumblingOnPrep) {
            this.eyes().lookedAround2(this.grumblingOnPrep.getEyePosition(), 2);
        }
    }

    public void lookForNowSay(Vec3 whereTo, Object whose) {
        this.lookOnPrep = whereTo;
        this.lookWhose = whose;
        this.lookWaitTo = this.level().getGameTime() + 600L;
        this.lookBegan = false;
    }

    public Vec3 lookUnderLineSpoken() {
        return this.lookOnPrep != null && this.bubble.whose() == this.lookWhose ? this.lookOnPrep : null;
    }

    private void lookForNowSay2() {
        if (this.lookOnPrep != null) {
            if (this.bubble.whose() == this.lookWhose) {
                this.lookBegan = true;
                if (!this.isSleeping() && !this.inFaint()) {
                    this.eyes().lookedAround2(this.lookOnPrep, 2);
                }
            } else {
                if (this.lookBegan || !this.bubble.my(this.lookWhose) || this.level().getGameTime() > this.lookWaitTo) {
                    this.lookOnPrep = null;
                    this.lookWhose = null;
                }
            }
        }
    }

    public boolean answer2(ResourceLocation kind, Player whomDat) {
        return this.answer2(kind, whomDat, Set.of());
    }

    public boolean answer2(ResourceLocation kind, Player whomDat, Set<String> exists) {
        Object sign = new Object();
        if (!Remark.say2(this, kind, sign, exists)) {
            return false;
        }

        this.answer = sign;
        this.answer4 = whomDat;
        this.answerWith = -1L;
        this.answerArrived = -1L;
        this.answerIn = this.level().getGameTime();
        return true;
    }

    public void lerpTo(double x, double y, double z, float yaw, float pitch, int interpolationSteps) {
        if (this.level().isClientSide() && this.distanceToSqr(x, y, z) > 256.0) {
            this.setPos(x, y, z);
            this.xo = this.xOld = x;
            this.yo = this.yOld = y;
            this.zo = this.zOld = z;
        }

        super.lerpTo(x, y, z, yaw, pitch, interpolationSteps, false);
    }

    public boolean answer3() {
        return this.answer4 != null || this.youDatPhrase != null && !this.dangerous();
    }

    private boolean withoutDoes() {
        Task task2 = this.tasks.current();
        return task2 == null || task2 instanceof NothingToDo || task2 instanceof HomeIdle || task2 instanceof AtEntrance || this.tasks.standsBehindByYou(this);
    }

    public void youDatSounded(Lines.Phrase phrase, Object whose) {
        if (!this.level().isClientSide() && phrase != null && !this.isSleeping() && !this.inFaint()) {
            if (!this.ownGaze(whose)) {
                if (!phrase.onPrepThing() && !phrase.hid() && !phrase.actsBrave() && !phrase.underBed() && !phrase.backsAway()) {
                    Player you = this.level().getNearestPlayer(this, 12.0);
                    if (you != null && !you.isSpectator()) {
                        this.youDatPhrase = phrase;
                        this.youDatWho = you;
                        this.youDatWith = this.level().getGameTime();
                        this.youDatArrived = -1L;
                    }
                }
            }
        }
    }

    public boolean phraseYouDat() {
        Object whose = this.bubble.whose();
        if (whose == null) {
            return false;
        } else if (whose != this.answer && whose != this.grumbling) {
            Lines.Phrase f = this.bubble.phraseNow();
            return f != null && f.youDat();
        } else {
            return true;
        }
    }

    public boolean youDatNotSaw(Object whose) {
        if (this.level().isClientSide()
            || this.isSleeping()
            || this.inFaint()
            || this.fightHim
            || this.dangerous()
            || this.tasks.current() instanceof Foe
            || whose instanceof Foe
            || whose instanceof Fight) {
            return false;
        }

        if (this.tasks.current() instanceof WalledIn) {
            return false;
        }

        Player you = this.level().getNearestPlayer(this, 64.0);
        return you != null && !you.isSpectator() && !Sights.sawYouDat(this, you);
    }

    private void youDatLook() {
        if (this.youDatPhrase != null) {
            long now2 = this.level().getGameTime();
            Player you = this.youDatWho;
            if (this.bubble.phraseNow() == this.youDatPhrase
                && you != null
                && you.isAlive()
                && you.level() == this.level()
                && !this.isSleeping()
                && !this.inFaint()
                && (this.lookWhose == null || this.bubble.whose() != this.lookWhose)) {
                if (!this.fightHim && !Foe.lookOnPrepAngry(this)) {
                    double aside = Gaze.asideTo(this, you.getEyePosition());
                    if (this.youDatArrived < 0L && aside <= this.eyes().movePupil()) {
                        this.youDatArrived = now2;
                    }

                    boolean grip2 = !this.withoutDoes() && (this.youDatArrived >= 0L ? now2 - this.youDatArrived >= 20L : now2 - this.youDatWith >= 40L);
                    if (grip2) {
                        this.youDatPhrase = null;
                        this.youDatWho = null;
                    } else if (this.dangerous()) {
                        if (aside <= this.eyes().movePupil()) {
                            this.eyes().lookedAround2(you.getEyePosition(), 2);
                        }
                    } else {
                        this.eyes().lookHead(you.getEyePosition(), 2);
                    }
                }
            } else {
                this.youDatPhrase = null;
                this.youDatWho = null;
            }
        }
    }

    public void afterBrawl(Player you) {
        if (!this.level().isClientSide() && you != null && !this.isSleeping() && !this.inFaint()) {
            McFriend.LOGGER.info("Боря: после драки — гляжу на тебя");
            this.afterBrawlWho = you;
            this.afterBrawlWith = this.level().getGameTime();
            this.afterBrawlArrived = -1L;
            this.afterBrawlSay = true;
        }
    }

    public void blewPast() {
        this.blewPastSay = true;
    }

    private void afterBrawlLook() {
        if (this.blewPastSay && !Boom.lookOnPrepBlast(this)) {
            this.blewPastSay = false;
            if (!this.isSleeping() && !this.inFaint() && !Remark.say2(this, Lines.FIGHT_ESCAPED, null)) {
                this.eyes().antic(9, 1.0F);
            }
        }

        Player you = this.afterBrawlWho;
        if (you != null) {
            long now2 = this.level().getGameTime();
            if (Boom.lookOnPrepBlast(this)) {
                this.afterBrawlWith = now2;
                this.afterBrawlArrived = -1L;
            } else if (you.isAlive() && you.level() == this.level() && !this.isSleeping() && !this.inFaint() && !(you.distanceTo(this) > 24.0)) {
                double aside = Gaze.asideTo(this, you.getEyePosition());
                if (this.afterBrawlArrived < 0L && aside <= this.eyes().movePupil()) {
                    this.afterBrawlArrived = now2;
                    if (this.afterBrawlSay) {
                        this.afterBrawlSay = false;
                        Remark.say2(this, Lines.FIGHT_ESCAPED, null);
                    }
                }

                boolean grip2 = this.afterBrawlArrived >= 0L ? now2 - this.afterBrawlArrived >= 30L : now2 - this.afterBrawlWith >= 60L;
                if (grip2) {
                    this.afterBrawlWho = null;
                } else {
                    this.eyes().lookedAround2(you.getEyePosition(), 2);
                }
            } else {
                McFriend.LOGGER
                    .info(
                        "Боря: после драки глядеть не вышло — {}",
                        !you.isAlive() ? "тебя нет" : (this.isSleeping() ? "спит" : (this.inFaint() ? "в обмороке" : "ты далеко"))
                    );
                this.afterBrawlWho = null;
            }
        }
    }

    private boolean ownGaze(Object whose) {
        return whose != null && (whose == this.answer || whose == this.grumbling || whose == this.lookWhose);
    }

    public boolean guardsMay() {
        return !this.isSleeping()
            && !this.inFaint()
            && !this.dangerous()
            && this.youDatPhrase == null
            && (this.answer4 == null || this.answerWith < 0L)
            && (this.lookWhose == null || this.bubble.whose() != this.lookWhose);
    }

    public String whySoNotGuards() {
        if (this.isSleeping()) {
            return "спит";
        } else if (this.inFaint()) {
            return "в обмороке";
        } else if (this.dangerous()) {
            return this.runsAway ? "удирает" : "опасно";
        } else if (this.youDatPhrase != null) {
            return "фраза тебе";
        } else if (this.answer4 != null && this.answerWith >= 0L) {
            return "отвечает тебе";
        } else {
            return this.lookWhose != null && this.bubble.whose() == this.lookWhose ? "смотрит, пока говорит" : "";
        }
    }

    private boolean dangerous() {
        Task task2 = this.tasks.current();
        return task2 instanceof Fear
            || task2 instanceof Ashore
            || task2 instanceof Boom
            || task2 instanceof Faint
            || this.runsAway
            || this.isOnFire()
            || this.isInLava();
    }

    private boolean standsLook() {
        if (this.tasks.leadInTunnel(this)) {
            return false;
        }

        boolean look = this.youDatPhrase != null || this.answer4 != null && this.answerWith >= 0L || this.afterBrawlWho != null;
        return look && !this.fightHim && !this.dangerous() && this.onGround() && !this.isInWater() && !this.onClimbable();
    }

    private void answerLook() {
        if (this.answer4 != null) {
            long now2 = this.level().getGameTime();
            boolean sounded = this.bubble.whose() == this.answer;
            if (sounded && this.answerWith < 0L) {
                this.answerWith = now2;
            }

            if (sounded && this.answerArrived < 0L && Gaze.asideTo(this, this.answer4.getEyePosition()) <= this.eyes().movePupil()) {
                this.answerArrived = now2;
            }

            boolean wait2 = this.answerWith < 0L && this.bubble.my(this.answer) && now2 - this.answerIn <= 200L;
            boolean grip2 = !this.withoutDoes() && (this.answerArrived >= 0L ? now2 - this.answerArrived >= 20L : now2 - this.answerWith >= 40L);
            if ((wait2 || sounded && !grip2) && this.answer4.isAlive() && this.answer4.level() == this.level() && !this.isSleeping() && !this.inFaint()) {
                if (sounded && !this.fightHim && !Foe.lookOnPrepAngry(this)) {
                    this.eyes().lookHead(this.answer4.getEyePosition(), 2);
                }
            } else {
                this.answer4 = null;
            }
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
        ItemEntity e = this.throwName2.look(this.level().getGameTime());
        if (e != null && !this.isSleeping() && !this.inFaint() && !this.fightHim) {
            this.eyes().lookedAround2(e.position().add(0.0, 0.2, 0.0), 2);
        }
    }

    public void giveChangeDue(Player whomDat) {
        this.changeDueWhomDat = whomDat;
        this.changeDueIn = this.level().getGameTime();
    }

    public boolean changeDueWait() {
        return this.changeDueWhomDat != null;
    }

    public Player changeDueWhomDat() {
        return this.changeDueWhomDat;
    }

    public boolean changeDueCaughtUp() {
        return this.changeDueWhomDat != null && this.changeDueCaughtUpWith >= 0L;
    }

    public boolean angry() {
        return this.level().getGameTime() < this.hurtTo;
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
        if (!this.level().isClientSide) {
            this.entityData.set(VEIN_HOLD, Math.max(1.2F, seconds));
            this.entityData.set(VEIN, (Integer)this.entityData.get(VEIN) + 1);
        }
    }

    public int veinNumber() {
        return (Integer)this.entityData.get(VEIN);
    }

    public float veinScale() {
        int number = (Integer)this.entityData.get(VEIN);
        if (this.veinKnow < 0) {
            this.veinKnow = number;
            return 0.0F;
        }

        if (number != this.veinKnow) {
            this.veinKnow = number;
            this.veinWith = System.nanoTime();
            this.veinHold = (Float)this.entityData.get(VEIN_HOLD);
        }

        if (this.veinWith == 0L) {
            return 0.0F;
        }

        double pastTense = (System.nanoTime() - this.veinWith) / 1.0E9;
        if (pastTense >= this.veinHold + 0.2F) {
            return 0.0F;
        }

        float scale = 1.0F;
        if (pastTense < 1.2F) {
            double share2 = pastTense % 0.4F / 0.4F;
            scale += 0.25F * (float)Math.sin(share2 * Math.PI);
        }

        if (pastTense > this.veinHold) {
            scale *= (float)(1.0 - (pastTense - this.veinHold) / 0.2F);
        }

        return scale;
    }

    public void startSleeping(BlockPos pos) {
        this.inBed = true;

        try {
            super.startSleeping(pos);
        } finally {
            this.inBed = false;
        }
    }

    public void setPose(Pose pose) {
        super.setPose(pose);
        if (!this.level().isClientSide) {
            if (pose != Pose.SLEEPING) {
                this.entityData.set(LIE, -1);
            } else if (!this.inBed && this.getSleepingPos().isEmpty() && (Integer)this.entityData.get(LIE) < 0) {
                this.entityData.set(LIE, this.lieDownWhereTo().get2DDataValue());
            }
        }
    }

    public Direction getBedOrientation() {
        Direction bed = super.getBedOrientation();
        if (bed == null && this.hasPose(Pose.SLEEPING) && !this.getSleepingPos().isPresent()) {
            int whereTo = (Integer)this.entityData.get(LIE);
            return whereTo >= 0 ? Direction.from2DDataValue(whereTo) : null;
        } else {
            return bed;
        }
    }

    private Direction lieDownWhereTo() {
        Direction faceSkin = Direction.fromYRot(this.yBodyRot);
        Direction[] orderly = new Direction[]{faceSkin, faceSkin.getOpposite(), faceSkin.getClockWise(), faceSkin.getCounterClockWise()};
        Vec3 there = this.position();
        Vec3 middle = new Vec3(Math.floor(there.x) + 0.5, there.y, Math.floor(there.z) + 0.5);

        for (double ears : new double[]{0.0, 0.1}) {
            for (Vec3 where : new Vec3[]{there, middle}) {
                for (Direction whereTo : orderly) {
                    if (this.level().noCollision(this, this.lyingBody(where, whereTo, ears))) {
                        if (where != there) {
                            this.setPos(where.x, where.y, where.z);
                            McFriend.LOGGER.info("Боря: лёг — сдвинулся на середину клетки");
                        }

                        return whereTo;
                    }
                }
            }
        }

        Direction better = faceSkin;
        int less = Integer.MAX_VALUE;

        for (Direction whereTo : orderly) {
            int springy2 = 0;

            for (VoxelShape form : this.level().getBlockCollisions(this, this.lyingBody(there, whereTo, 0.1))) {
                if (!form.isEmpty()) {
                    springy2++;
                }
            }

            if (springy2 < less) {
                less = springy2;
                better = whereTo;
            }
        }

        McFriend.LOGGER.info("Боря: лёг — тесно со всех сторон, головой на {} (упёрся в {})", better.getName(), less);
        return better;
    }

    private AABB lyingBody(Vec3 where, Direction whereTo, double ears) {
        double back = this.getEyeHeight(Pose.STANDING) - 0.1;
        double offFrom = -back + 0.05;
        double to = 2.0 - back - ears;
        double x1 = where.x + whereTo.getStepX() * offFrom;
        double x2 = where.x + whereTo.getStepX() * to;
        double z1 = where.z + whereTo.getStepZ() * offFrom;
        double z2 = where.z + whereTo.getStepZ() * to;
        if (whereTo.getAxis() == Axis.X) {
            z1 = where.z - 0.35;
            z2 = where.z + 0.35;
        } else {
            x1 = where.x - 0.35;
            x2 = where.x + 0.35;
        }

        return new AABB(Math.min(x1, x2), where.y + 0.1, Math.min(z1, z2), Math.max(x1, x2), where.y + 0.25, Math.max(z1, z2));
    }

    public Object grumbling() {
        return this.grumbling;
    }

    public boolean angryRefusal() {
        return this.level().getGameTime() < this.angryRefusalTo;
    }

    public void angryRefusal(long to) {
        this.angryRefusalTo = to;
    }

    private void changeDue() {
        if (this.changeDueWhomDat != null) {
            long pastTense = this.level().getGameTime() - this.changeDueIn;
            if (pastTense >= 6L && (!this.bubble.my(this.grumbling) || pastTense >= 160L)) {
                Object whose = this.bubble.whose();
                if ((whose == null || whose == this.grumbling) && !this.inFaint() && !this.isSleeping()) {
                    Player whomDat = this.changeDueWhomDat;
                    if (whomDat.isAlive() && whomDat.level() == this.level()) {
                        double far = whomDat.distanceTo(this);
                        if (far > 3.5) {
                            long now2 = this.level().getGameTime();
                            if (this.changeDueCaughtUpWith < 0L) {
                                this.changeDueCaughtUpWith = now2;
                            }

                            if (far > 16.0 || now2 - this.changeDueCaughtUpWith > 200L) {
                                this.changeDueWhomDat = null;
                                this.changeDueCaughtUpWith = -1L;
                                this.willSayWhenYouWillCome(Lines.NOT_CAUGHT_UP, whomDat, 2400L);
                                McFriend.LOGGER.info("Боря: сдачи — не догнал ({} бл)", String.format(Locale.ROOT, "%.1f", far));
                            }
                        } else {
                            this.changeDueWhomDat = null;
                            this.changeDueCaughtUpWith = -1L;
                            Gaze.eye3(this, whomDat);
                            this.swing(InteractionHand.MAIN_HAND);
                            boolean wounded = whomDat.getHealth() > 2.0F && whomDat.hurt(this.changeDueHit(), 1.0F);
                            if (!wounded) {
                                whomDat.knockback(0.4, this.getX() - whomDat.getX(), this.getZ() - whomDat.getZ());
                                whomDat.hurtMarked = true;
                            }

                            McFriend.LOGGER.info("Боря: третий удар во сне — дал сдачи{}", wounded ? "" : " (толчком, без урона)");
                        }
                    } else {
                        this.changeDueWhomDat = null;
                        this.changeDueCaughtUpWith = -1L;
                    }
                } else {
                    this.changeDueWhomDat = null;
                    this.changeDueCaughtUpWith = -1L;
                    McFriend.LOGGER.info("Боря: сдачи — не стал: «Ах так?!» оборвали или упал");
                }
            }
        }
    }

    private DamageSource changeDueHit() {
        return this.level()
            .registryAccess()
            .registryOrThrow(Registries.DAMAGE_TYPE)
            .getHolder(CHANGE_DUE_KIND)
            .map(kind -> new DamageSource(kind, this))
            .orElseGet(() -> this.damageSources().mobAttack(this));
    }

    @Override
    protected boolean withoutConsciousness() {
        return Faint.lying(this) || this.perished() || Foe.lying(this);
    }

    public boolean perished() {
        return this.entityData.get(FALLEN_STATE);
    }

    public BoryaEntity.SeeOff conduct() {
        return this.conduct;
    }

    public void conduct(BoryaEntity.SeeOff how) {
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

    public void lookFar(Vec3 whereTo, Object whose) {
        if (this.lookWhose == whose && this.lookOnPrep != null) {
            this.lookOnPrep = whereTo;
        }
    }

    public boolean dampensVibrations() {
        return true;
    }

    public boolean canUsePortal(boolean allowVehicles) {
        return false;
    }

    public boolean canChangeDimensions() {
        return true;
    }

    public Entity changeDimension(ServerLevel newName) {
        if (!OtherWorld.top(newName)) {
            McFriend.LOGGER
                .info(
                    "Боря: в {} меня не перенести — порталы и переносы в другой мир на меня не работают",
                    newName.dimension().location().getPath()
                );
            return null;
        } else {
            return super.changeDimension(newName);
        }
    }

    private boolean notInOwnWorld() {
        if (!(this.level() instanceof ServerLevel world3 && !OtherWorld.top(world3))) {
            return false;
        } else if (!this.fromWritten) {
            McFriend.LOGGER.info("Боря: появиться в {} не могу — только в обычном мире", world3.dimension().location().getPath());
            this.discard();
            return true;
        } else {
            ServerLevel top = world3.getServer().overworld();
            HomeMemory.Home home = this.home().home();
            BlockPos whereTo = home != null ? BlockPos.containing(home.x(), home.lower(), home.z()) : top.getSharedSpawnPos();
            top.getChunk(whereTo);
            int y = top.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, whereTo.getX(), whereTo.getZ());
            McFriend.LOGGER.info("Боря: я в {} — назад в обычный мир, {}", world3.dimension().location().getPath(), whereTo.toShortString());
            Platform.get()
                .moveToDimension(
                    this,
                    top,
                    new Vec3(whereTo.getX() + 0.5, home != null ? whereTo.getY() : y, whereTo.getZ() + 0.5),
                    this.getYRot(),
                    this.getXRot()
                );
            return true;
        }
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

    public void hurtArmor(DamageSource source, float amount) {
        super.hurtArmor(source, amount);
    }

    /**
     * Reaction to a piece of equipment that just broke.
     *
     * <p>1.21 tells the entity about a broken equipped item; 1.20.1 has no such hook, so the
     * break is noticed by comparing the equipment between two ticks (see {@link #noticeBreakage}).
     */
    public void broken(Item item, EquipmentSlot slot) {
        if (!this.level().isClientSide && slot.getType() == net.minecraft.world.entity.EquipmentSlot.Type.ARMOR) {
            McFriend.LOGGER.info("Боря: сломалась броня — {}", item);
            Remark.say2(this, Lines.FIGHT_BROKE, null, Set.of("броня"));
            Gear.wearIt(this);
        }

        if (!this.level().isClientSide && slot == EquipmentSlot.MAINHAND) {
            this.pickaxe.broke(this, item);
        }
    }

    /** Slots whose contents are watched for a break: both hands and the four armour pieces. */
    private static final EquipmentSlot[] TRACKING = new EquipmentSlot[]{
        EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND, EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD
    };

    private ItemStack[] was = null;
    private Item[] wasItem = null;
    private int[] wasDamage = null;

    // hurtAndBreak ломает предмет на месте: тот же стек в слоте становится пустым, а его износ сбрасывается в 0.
    // Так поломка отличается от предмета, который просто убрали из руки в сумку (тот стек не пустеет).
    private void noticeBreakage() {
        if (this.level().isClientSide) {
            return;
        }

        ItemStack[] now2 = new ItemStack[TRACKING.length];
        Item[] nowItem = new Item[TRACKING.length];
        int[] nowDamage = new int[TRACKING.length];
        for (int i = 0; i < TRACKING.length; i++) {
            now2[i] = this.getItemBySlot(TRACKING[i]);
            nowItem[i] = now2[i].isDamageableItem() ? now2[i].getItem() : null;
            nowDamage[i] = now2[i].getDamageValue();
        }

        if (this.was != null) {
            for (int i = 0; i < TRACKING.length; i++) {
                ItemStack previous = this.was[i];
                if (this.wasItem[i] != null && previous.isEmpty() && this.wasDamage[i] > 0 && previous.getDamageValue() == 0) {
                    this.broken(this.wasItem[i], TRACKING[i]);
                }
            }
        }

        this.was = now2;
        this.wasItem = nowItem;
        this.wasDamage = nowDamage;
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

    private static final String[] NEW_SKILL = new String[]{
        "О! Кажется, я чему-то новому научился!",
        "Эй, у меня новое очко навыка! Посмотри, чему меня научить.",
        "Чувствую себя умнее. Глянь навыки, когда сможешь!",
        "Ого, я стал опытнее! Можешь открыть мне новый навык.",
        "У меня очко навыка появилось! Не забудь заглянуть."
    };
    private static final String[] SKILL_REMINDER = new String[]{
        "Кстати, у меня всё ещё лежит очко навыка…",
        "Если что, я готов чему-нибудь научиться. Очко навыка ещё есть.",
        "Я тут подумал… может, прокачаешь мне навык?",
        "У меня очко навыка пылится, между прочим.",
        "Когда будет время — загляни в мои навыки, ладно?"
    };
    private long remindSkillAfter = -1L;

    private void waitAnswer() {
        if (this.tickCount % 40 == 0) {
            if (Wheel.waitAnswer(this)) {
                if (this.level()
                    .getNearestPlayer(this.getX(), this.getY(), this.getZ(), 32.0, who2 -> EntitySelector.NO_SPECTATORS.test(who2) && who2.isAlive()) instanceof ServerPlayer player
                    )
                 {
                    player.displayClientMessage(
                        Component.translatable("mcfriend.wheel.waiting", new Object[]{Component.keybind("key.mcfriend.wheel")}),
                        true
                    );
                }
            }

            this.remindSkill();
        }
    }

    private void remindSkill() {
        boolean hasPoints = FightProgress.existsOnPrepWhatSpend()
            || BoryaProgress.existsOnPrepWhatSpend()
            || MineProgress.existsOnPrepWhatSpend()
            || BranchPoints.existsOnPrepWhatSpend(OpenSkills.GARDEN)
            || BranchPoints.existsOnPrepWhatSpend(OpenSkills.HERD);
        if (!hasPoints) {
            this.remindSkillAfter = -1L;
            return;
        }

        long now2 = this.level().getGameTime();
        if (this.remindSkillAfter < 0L) {
            this.remindSkillAfter = now2 + 2400L;
            return;
        }

        if (now2 < this.remindSkillAfter) {
            return;
        }

        if (!this.isAlive() || this.isSleeping() || this.inFaint() || this.fightHim || this.bubble.say()) {
            return;
        }

        if (this.level()
            .getNearestPlayer(this.getX(), this.getY(), this.getZ(), 16.0, who2 -> EntitySelector.NO_SPECTATORS.test(who2) && who2.isAlive()) != null) {
            this.bubble.say2(SKILL_REMINDER[this.random.nextInt(SKILL_REMINDER.length)]);
            this.remindSkillAfter = now2 + 7200L + this.random.nextInt(4800);
        }
    }

    private void pointsBorya() {
        if (this.level() instanceof ServerLevel world3) {
            BoryaProgress.boryaExists(world3);
            if (this.tickCount % 20 == 0 && !world3.players().stream().noneMatch(playerEntity -> playerEntity.distanceTo(this) <= 32.0)) {
                int point = BoryaProgress.newPoints();
                if (point > 0) {
                    if (!BoryaProgress.existsOnPrepWhatSpend()) {
                        McFriend.LOGGER
                            .info("Боря: новое очко ветки Бори, заработано {}, неистрачено {} — потратить не на что, молчу", point, BoryaProgress.points());
                    } else {
                        McFriend.LOGGER.info("Боря: новое очко ветки Бори, заработано {}, неистрачено {}", point, BoryaProgress.points());
                        world3.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + 1.0, this.getZ(), 40, 0.5, 0.9, 0.5, 0.05);
                        this.showLevelN();

                        for (Player player : world3.players()) {
                            if (player.distanceTo(this) <= 32.0) {
                                player.displayClientMessage(Component.translatable("mcfriend.borya.point"), true);
                                player.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.0F);
                                player.playNotifySound((SoundEvent)SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 0.8F, 1.0F);
                                player.displayClientMessage(
                                    Component.translatable("mcfriend.borya.point_chat", new Object[]{Component.keybind("key.mcfriend.skills")})
                                        .withStyle(ChatFormatting.GREEN),
                                    false
                                );
                            }
                        }
                    }
                }
                BranchPoints.tickReaction(this);
            }
        }
    }

    public void showLevelN() {
        this.levelNShowTo = this.tickCount + 60;
        long now2 = this.level().getGameTime();
        this.remindSkillAfter = now2 + 7200L + this.random.nextInt(2400);
        if (!this.level().isClientSide && this.isAlive() && !this.isSleeping() && !this.inFaint() && !this.bubble.say()) {
            this.bubble.say2(NEW_SKILL[this.random.nextInt(NEW_SKILL.length)]);
        }
    }

    public boolean wounded() {
        return this.getHealth() < this.getMaxHealth() / 2.0F;
    }

    private void heals() {
        if (!this.perished()
            && this.isAlive()
            && !this.isSleeping()
            && !this.inFaint()
            && !(this.getHealth() >= this.getMaxHealth())
            && !(this.meters.value("сытость") < 5.0)) {
            if (this.level().getGameTime() - this.sufferedIn >= 200L && this.tickCount % 80 == 0) {
                this.heal(1.0F);
            }
        }
    }

    protected void actuallyHurt(DamageSource source, float amount) {
        if (!(source.getEntity() instanceof Player)) {
            float was = this.getHealth();
            super.actuallyHurt(source, amount);
            if (this.getHealth() < was) {
                this.sufferedIn = this.level().getGameTime();
            }
        }
    }

    public void die(DamageSource damageSource) {
        if (!this.level().isClientSide && !damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            this.setHealth(1.0F);
            if (!this.perished()) {
                this.perished2();
            }
        } else {
            super.die(damageSource);
        }
    }

    private void perished2() {
        this.entityData.set(FALLEN_STATE, true);
        Component reason = this.getCombatTracker().getDeathMessage();
        BlockPos where = this.blockPosition();
        this.bubble.fallSilent();
        if (this.firewood != null && !this.firewood.question.isEmpty() && this.firewood.answer.isEmpty()) {
            this.firewood.question = "";
            this.firewood.waitTo = -1L;
        }
        this.tasks.interrupted(this, "здоровье кончилось");
        this.stop();
        this.diary.write(this.level().getGameTime(), "без сознания", "упал без сознания", "", 1, "без сознания", reason.getString());
        if (this.level() instanceof ServerLevel world3) {
            world3.getServer().getPlayerList().broadcastSystemMessage(Component.translatable("mcfriend.fell", new Object[]{reason, where.getX(), where.getY(), where.getZ()}), false);
        }

        McFriend.LOGGER.info("Боря: ЗДОРОВЬЕ КОНЧИЛОСЬ — без сознания, {} ({})", where.toShortString(), reason.getString());
    }

    public void wakeUp() {
        if (this.perished()) {
            this.entityData.set(FALLEN_STATE, false);
            this.reviving = null;
            this.revivalTick = -1;
            this.setHealth(this.getMaxHealth());
            this.sufferedIn = -4611686018427387904L;
            McFriend.LOGGER.info("Боря: очнулся (/borya wakeup)");
        }
    }

    public String revivalUnavailable(Player player) {
        String recoveryBlock = RecoveryModule.revivalBlock(player);
        if (!recoveryBlock.isEmpty()) {
            return recoveryBlock;
        }
        if (player.distanceTo(this) > 4.5) {
            return PlayerLanguage.tr(player, "Подойди к нему");
        }
        if (!player.getAbilities().instabuild && player.getHealth() <= 2.0F) {
            return PlayerLanguage.tr(player, "Нужно больше 1 сердца");
        }
        return "";
    }

    public boolean startRevival(Player player) {
        if (!this.perished() || this.revivalTick >= 0) {
            return false;
        }
        String unavailable = revivalUnavailable(player);
        if (!unavailable.isEmpty()) {
            player.displayClientMessage(Component.literal(unavailable), true);
            return false;
        }
        this.reviving = player.getUUID();
        this.revivalTick = 0;
        if (this.level() instanceof ServerLevel world3) {
            world3.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.7F, 0.7F);
        }
        return true;
    }

    private void tickRevival() {
        if (this.revivalTick < 0 || !this.perished() || !(this.level() instanceof ServerLevel world3)) {
            this.reviving = null;
            this.revivalTick = -1;
            return;
        }

        Player who2 = this.reviving == null ? null : world3.getPlayerByUUID(this.reviving);
        if (who2 == null || !who2.isAlive() || who2.distanceTo(this) > 6.0 || !RecoveryModule.revivalBlock(who2).isEmpty()) {
            this.reviving = null;
            this.revivalTick = -1;
            return;
        }

        Vec3 offFrom = who2.position().add(0.0, 1.1, 0.0);
        Vec3 toward = this.position().add(0.0, 0.45, 0.0);
        DustParticleOptions redColor = new DustParticleOptions(new Vector3f(0.95F, 0.1F, 0.15F), 1.35F);

        double step2 = (double)this.revivalTick / REVIVAL_TICKS;
        for (int s = 0; s < 3; s++) {
            double t = Math.max(0.0, Math.min(1.0, step2 - s * 0.08));
            double px = Mth.lerp(t, offFrom.x, toward.x) + (this.random.nextDouble() - 0.5) * 0.18;
            double py = Mth.lerp(t, offFrom.y, toward.y) + Math.sin(t * Math.PI) * 0.55 + (this.random.nextDouble() - 0.5) * 0.12;
            double pz = Mth.lerp(t, offFrom.z, toward.z) + (this.random.nextDouble() - 0.5) * 0.18;
            world3.sendParticles(redColor, px, py, pz, 2, 0.03, 0.03, 0.03, 0.0);
        }

        if (this.revivalTick % 6 == 0) {
            double px = Mth.lerp(step2, offFrom.x, toward.x);
            double py = Mth.lerp(step2, offFrom.y, toward.y) + Math.sin(step2 * Math.PI) * 0.55;
            double pz = Mth.lerp(step2, offFrom.z, toward.z);
            world3.sendParticles(ParticleTypes.HEART, px, py, pz, 1, 0.05, 0.05, 0.05, 0.0);
        }

        this.revivalTick++;
        if (this.revivalTick >= REVIVAL_TICKS) {
            this.reviving = null;
            this.revivalTick = -1;
            if (!who2.getAbilities().instabuild && !who2.isInvulnerable()) {
                float newHealth = Math.max(1.0F, who2.getHealth() - 2.0F);
                who2.hurt(world3.damageSources().magic(), 0.01F);
                who2.setHealth(newHealth);
            }

            this.entityData.set(FALLEN_STATE, false);
            this.setHealth(4.0F);
            this.meters.set("сытость", 2.0);
            this.sufferedIn = world3.getGameTime();
            world3.sendParticles(redColor, this.getX(), this.getY() + 0.8, this.getZ(), 28, 0.4, 0.5, 0.4, 0.02);
            world3.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + 1.2, this.getZ(), 6, 0.35, 0.3, 0.35, 0.02);
            world3.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.2F);
            // Fallen.begin заглушил пузырь, а Fallen.end снимет это только на следующем тике: без этого фраза теряется.
            this.bubble.sleep(false);
            this.bubble.say2(REVIVAL_LINES[this.random.nextInt(REVIVAL_LINES.length)]);
            McFriend.LOGGER.info("Боря: ожил от игрока {} (4 HP, сытость 2.0)", who2.getName().getString());
        }
    }

    public boolean isInvulnerableTo(DamageSource damageSource) {
        return this.perished() && !damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || super.isInvulnerableTo(damageSource);
    }

    public boolean canBeSeenAsEnemy() {
        return !this.perished() && super.canBeSeenAsEnemy();
    }

    public Notes notes() {
        return this.notes;
    }

    public Enemies enemy() {
        return this.enemy;
    }

    public Ears ears() {
        return (Ears)this.ears.getListener();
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
        Player you = this.level()
            .getNearestPlayer(this.getX(), this.getY(), this.getZ(), -1.0, who2 -> EntitySelector.NO_SPECTATORS.test(who2) && who2.isAlive());
        if (you == null) {
            this.youWas.clear();
            this.youWasWho = null;
        } else {
            if (!you.getUUID().equals(this.youWasWho)) {
                this.youWas.clear();
                this.youWasWho = you.getUUID();
            }

            this.youWas.addLast(you.position());

            while (this.youWas.size() > 6) {
                this.youWas.removeFirst();
            }
        }
    }

    public boolean youStopped() {
        if (this.youWas.size() < 6) {
            return false;
        }

        Vec3 was = this.youWas.peekFirst();
        Vec3 became = this.youWas.peekLast();
        return Math.hypot(became.x - was.x, became.z - was.z) < 10.0;
    }

    private void behindMeFarCheck() {
        if (this.level() instanceof ServerLevel world3) {
            HomeMemory.Home var9 = this.home.home();
            boolean button = this.switched("ходить за мной") || this.firewood != null && this.firewood.behindMe || this.foundFood != null && this.foundFoodBehindMe;
            Player you = world3.getNearestPlayer(
                this.getX(), this.getY(), this.getZ(), -1.0, who2 -> EntitySelector.NO_SPECTATORS.test(who2) && who2.isAlive()
            );
            if (var9 != null && button && you != null) {
                double you2 = Math.hypot(you.getX() - var9.x(), you.getZ() - var9.z());
                double he = Math.hypot(this.getX() - var9.x(), this.getZ() - var9.z());
                if (!this.behindMeFar && you2 > 100.0 && he > 100.0) {
                    this.behindMeFar = true;
                    McFriend.LOGGER
                        .info(
                            "Боря: мы с кнопкой далеко от дома (ты в {} бл, я в {} бл) — «Иди за мной» заперта, пока оба не вернёмся к дому",
                            String.format(Locale.ROOT, "%.0f", you2),
                            String.format(Locale.ROOT, "%.0f", he)
                        );
                } else if (this.behindMeFar && you2 <= 32.0 && he <= 32.0) {
                    this.behindMeFar = false;
                    McFriend.LOGGER.info("Боря: мы оба у дома — «Иди за мной» снова можно выключить");
                }
            } else {
                if (this.behindMeFar) {
                    this.behindMeFar = false;
                    McFriend.LOGGER
                        .info(
                            "Боря: кнопка «Иди за мной» далеко от дома больше не заперта — {}",
                            var9 == null ? "дома нет" : (!button ? "кнопка выключена" : "тебя в этом мире нет")
                        );
                }
            }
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

    public void updateDynamicGameEventListener(BiConsumer<DynamicGameEventListener<?>, ServerLevel> callback) {
        if (this.level() instanceof ServerLevel world3) {
            callback.accept(this.ears, world3);
        }
    }

    public Diary diary() {
        return this.diary;
    }

    @Override
    protected void given(Player who, ItemStack what) {
        super.given(who, what);
        this.noteGift(what, who);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.perished() && hand == InteractionHand.MAIN_HAND) {
            if (!this.level().isClientSide) {
                this.startRevival(player);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (!this.level().isClientSide && hand == InteractionHand.MAIN_HAND && player.getItemInHand(hand).isEmpty()
                && this.homeBuilding.interact(this, player)) return InteractionResult.CONSUME;
        return InteractionResult.PASS;
    }

    private long nextOverflowRemark;

    public boolean hasBagOverflow() {
        return ((BoryaSack) this.bag()).hasOverflow();
    }

    private void gather() {
        if (this.hasBagOverflow()) {
            long now = this.level().getGameTime();
            if (now >= this.nextOverflowRemark && !this.isSleeping() && !this.inFaint()) {
                this.nextOverflowRemark = now + 600L;
                Player nearby = Inventory.you(this);
                if (nearby != null) this.answer2(McFriend.id("inventory_overflow"), nearby);
            }
            return;
        }
        if (!this.hasPose(Pose.SLEEPING)) {
            if (++this.sinceGathered >= 10) {
                this.sinceGathered = 0;
                double reach = Settings.get().pickupReach();
                AABB box = this.getBoundingBox().inflate(reach, 0.5, reach);
                Predicate<ItemEntity> TAKE = Drops.AGED.and(item -> !this.tasks.reservesCarcass(item.getItem()))
                    .and(
                        lying -> this.askedTask(lying)
                            || Drops.notFrom(this).test(lying)
                                && (
                                    throwByYou(lying) && !this.flowerTrash(lying) && !this.throwName2.waitJudgment(lying) && !Underground.excessStone(this, lying)
                                        || this.wantsLifts(lying)
                                )
                    );

                for (Drops.Taken taken : Drops.gather(this, box, this::stow, TAKE)) {
                    this.take(taken);
                }

                this.inventory.picksUp(this, box, TAKE);
            }
        }
    }

    private void take(Drops.Taken taken) {
        long whenName = this.level().getGameTime();
        this.noteGift(taken.what(), taken.from());
        this.pickedUp = new BoryaEntity.PickedUp(taken.what().copy(), taken.from(), whenName, whenName - taken.age());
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

        for (Drops.Taken taken : Drops.gather(this, lying.getBoundingBox(), this::stow, Drops.AGED.and(e -> e == lying))) {
            this.take(taken);
            take = true;
        }

        return take;
    }

    private boolean wantsLifts(ItemEntity lying) {
        long now2 = this.level().getGameTime();
        this.wants.values().removeIf(xValue -> xValue.to() < now2);

        for (BoryaEntity.Wants x : this.wants.values()) {
            if (x.what().test(lying)) {
                return true;
            }
        }

        return false;
    }

    private static boolean throwByYou(ItemEntity lying) {
        return lying.getOwner() instanceof Player;
    }

    private boolean askedTask(ItemEntity lying) {
        return this.wants.containsKey("обратно") && this.wants.get("обратно").what().test(lying) && this.wants.get("обратно").to() >= this.level().getGameTime();
    }

    public void wanted(String why, Predicate<ItemEntity> what, long to) {
        this.wants.put(why, new BoryaEntity.Wants(what, to));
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
        this.requestWordBedTo = this.level().getGameTime() + tick2;
    }

    public boolean askedBed2() {
        return this.level().getGameTime() < this.requestWordBedTo;
    }

    public void resetRequestWordBed() {
        this.requestWordBedTo = 0L;
    }

    public void askedBeast(int tick2) {
        this.requestWordBeastTo = this.level().getGameTime() + tick2;
    }

    public boolean askedBeast2() {
        return this.level().getGameTime() < this.requestWordBeastTo;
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
        return this.byHome && this.level().getNearestPlayer(this, 24.0) == null;
    }

    private boolean hitNotKnocksOffRoadHome(DamageSource fromWhere) {
        return HIT_NOT_KNOCKS_OFF_HOME && !(fromWhere.getEntity() instanceof Player) && this.tasks.current() instanceof HomeIdle && this.inPathHome();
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
        boolean atAngry = WAY_ANGRY == 2 && this.inPathHome() && this.angryNearby().exists();
        if ((this.tasks().behindByYou() || atAngry) && !(from.distSqr(where) <= 4096.0) && !underGround(this.level(), from)) {
            HomeMemory.Home home = this.home().home();
            return home == null || Math.hypot(from.getX() + 0.5 - home.x(), from.getZ() + 0.5 - home.z()) > 32.0;
        } else {
            return false;
        }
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
        if (this.tickCount % 20 == 0 && this.level() instanceof ServerLevel world3) {
            if (!this.foodRefusal.isEmpty() && ("устал".equals(this.foodRefusal) ? !Tiredness.tired(this) : !Wood.rain(world3, this))) {
                this.foodRefusal = "";
            }

            if (!this.firewoodRefusal.isEmpty()) {
                boolean pastTense = "дождь".equals(this.firewoodRefusal) ? !Wood.rain(world3, this) : !Tiredness.tired(this);
                if (pastTense) {
                    this.firewoodRefusal = "";
                }
            }
        }
    }

    private void byHomeCheck() {
        Task now2 = this.tasks.current();
        boolean occupied = now2 != null
            && !(now2 instanceof NothingToDo)
            && !"ходить за мной".equals(now2.name())
            && !(now2 instanceof HomeIdle)
            && !(now2 instanceof AtEntrance);
        Player you = this.level()
            .getNearestPlayer(this.getX(), this.getY(), this.getZ(), -1.0, who2 -> EntitySelector.NO_SPECTATORS.test(who2) && who2.isAlive());
        boolean inMine = this.mine.cannotBehindByYou();
        boolean nearby = you != null && this.distanceTo(you) <= 60.0 && !inMine;
        boolean homeExists = this.home.home() != null;
        boolean watch = you == null && this.level().players().stream().anyMatch(Player::isSpectator);
        boolean died = you == null && this.level().players().stream().anyMatch(p -> !p.isAlive() && !p.isSpectator());
        if (this.homeAlongButton) {
            double to = you == null ? Double.MAX_VALUE : this.distanceTo(you);
            if (to > 60.0) {
                this.homeParted = true;
            }

            if (homeExists && !this.switched("ходить за мной") && (!this.homeParted || !(to <= (this.homeSteppedTo ? 60.0 : 20.0)))) {
                this.byHome = true;
                this.wasOccupied = occupied;
                return;
            }

            this.homeAlongButton = false;
            this.homeParted = false;
            McFriend.LOGGER.info("Боря: «Иди домой» — всё, {}", !homeExists ? "дома нет" : (this.switched("ходить за мной") ? "«Иди за мной»" : "ты пришёл"));
        }

        if ((this.wasOccupied || watch || this.mine.timeToHome(this) || SeasonalWork.earlyHome(this))
            && !occupied
            && !nearby
            && homeExists
            && !this.switched("ходить за мной")
            && !this.byHome
            && !died
            && !this.onFootAfterDeaths
            && !this.ownMine.inTrip()) {
            this.byHome = true;
            McFriend.LOGGER.info("Боря: освободился без тебя — буду у дома");
        }

        if (this.byHome && (nearby || this.switched("ходить за мной") || !homeExists)) {
            this.byHome = false;
            McFriend.LOGGER.info("Боря: у дома — всё, {}", nearby ? "ты пришёл" : (this.switched("ходить за мной") ? "«Иди за мной»" : "дома нет"));
        }

        this.wasOccupied = occupied;
    }

    public boolean wasNearby() {
        return this.wasNearby;
    }

    public void onFootTowardYou() {
        this.onFootAfterDeaths = true;
        this.wasNearby = false;
        if (!this.level().isClientSide) {
            OwnLoading.hold(this);
        }
    }

    public boolean onFootAfterDeaths() {
        return this.onFootAfterDeaths || this.otherWorld.homeOnFoot();
    }

    private void afterDeathsCheck() {
        if (this.level() instanceof ServerLevel world3) {
            if (world3.getNearestPlayer(this.getX(), this.getY(), this.getZ(), -1.0, who2 -> EntitySelector.NO_SPECTATORS.test(who2) && who2.isAlive()) instanceof ServerPlayer player
                )
             {
                int deaths = player.getStats().getValue(Stats.CUSTOM.get(Stats.DEATHS));
                double far = this.distanceTo(player);
                if (this.yourDeaths < 0 || deaths < this.yourDeaths) {
                    this.yourDeaths = deaths;
                } else if (deaths > this.yourDeaths) {
                    this.yourDeaths = deaths;
                    if (far > 60.0) {
                        this.onFootAfterDeaths = true;
                        this.wasNearby = false;
                        McFriend.LOGGER
                            .info(
                                "Боря: ты умер — иду к тебе пешком, без телепорта, пока не подойду ближе {} (ты в {} бл)",
                                String.format("%.0f", 60.0),
                                String.format("%.0f", far)
                            );
                    }
                }

                if (this.onFootAfterDeaths && far <= 60.0) {
                    this.onFootAfterDeaths = false;
                    McFriend.LOGGER.info("Боря: дошёл до тебя после твоей смерти (в {} бл) — телепорт снова можно", String.format("%.0f", far));
                }
            }
        }
    }

    private void nearbyCheck() {
        Task now2 = this.tasks.current();
        boolean free = !this.ordered()
            && (now2 == null || now2 instanceof NothingToDo || now2 instanceof AtEntrance || "ходить за мной".equals(now2.name()));
        if (free) {
            if (!this.wasNearby) {
                Player you = this.level()
                    .getNearestPlayer(this.getX(), this.getY(), this.getZ(), -1.0, who2 -> EntitySelector.NO_SPECTATORS.test(who2) && who2.isAlive());
                if (you != null && this.distanceTo(you) <= 60.0) {
                    this.wasNearby = true;
                    McFriend.LOGGER.info("Боря: рядом с тобой — отстану, догоню телепортом");
                }
            }
        } else {
            boolean errandWithButton = this.firewood != null && this.firewood.behindMe || this.foundFood != null && this.foundFoodBehindMe;
            if (this.wasNearby
                && !this.switched("ходить за мной")
                && !errandWithButton
                && (!(now2 instanceof Eat) || !this.switched("ходить за мной"))
                && !(now2 instanceof Fight)
                && !(now2 instanceof Foe)) {
                this.wasNearby = false;
            }
        }
    }

    public BoryaEntity.PickedUp pickedUp() {
        return this.pickedUp;
    }

    public Collection<BoryaEntity.PickedUp> picksUp() {
        return Collections.unmodifiableCollection(this.picksUp);
    }

    private void noteGift(ItemStack what, Player from) {
        if (from != null && !what.isEmpty()) {
            Task now = this.tasks.current();
            this.diary
                .write(
                    this.level().getGameTime(),
                    "игрок дал",
                    what.getHoverName().getString(),
                    BuiltInRegistries.ITEM.getKey(what.getItem()).toString(),
                    what.getCount(),
                    now == null ? "" : now.name()
                );
            Talk.gift(this, from, what);
            EmotecraftModule.play(this, BoryaGesture.CHEER);
        }
    }

    @Override
    public void stopSleeping() {
        boolean wasSleeping = this.isSleeping();
        super.stopSleeping();
        if (wasSleeping && !this.isSleeping()) EmotecraftModule.play(this, BoryaGesture.STRETCH);
    }

    public boolean startGesture(BoryaGesture gesture) {
        if (this.level().isClientSide || this.tickCount < this.gestureUntil) return false;
        this.gestureUntil = this.tickCount + gesture.duration();
        this.level().broadcastEntityEvent(this, gesture.event());
        return true;
    }

    @Override
    public void handleEntityEvent(byte event) {
        BoryaGesture received = BoryaGesture.fromEvent(event);
        if (received == null) {
            super.handleEntityEvent(event);
            return;
        }
        this.gesture = received;
        this.gestureStartedAt = this.tickCount;
        this.gestureUntil = this.tickCount + received.duration();
    }

    public BoryaGesture currentGesture() {
        return this.tickCount < this.gestureUntil ? this.gesture : null;
    }

    public int gestureStartedAt() {
        return this.gestureStartedAt;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.notes.tidy(this.level().getGameTime());
        this.gather();
        this.homeBuilding.offer(this);

        for (Panel.Flip flip : Panel.flips(this.getId())) {
            this.flip(flip.name(), flip.on());
        }

        TalkPanel.take(this);

        for (Panel.Edit edit : Panel.take(this.getId())) {
            this.meters.set(edit.meter(), edit.value());
        }

        for (Panel.Forget forget : Panel.forgets(this.getId())) {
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
            this.onPrepStep("устал");
        }

        for (Meters.Change change : this.meters.tick()) {
            McFriend.LOGGER
                .info(
                    "Боря: {} {} — пояс {} из {}",
                    new Object[]{change.meter().name(), change.down() ? "упало до" : "поднялось до", change.to(), change.meter().levels() - 1}
                );
        }

        this.ears().sky(this);
        this.ears().blast(this);
        this.watched.tick(this);
        this.weather.tick(this);
        this.sheltered2.tick(this);
        WeatherPanel.borya(this);
        if (this.home.tick(this)) {
            this.eventHome.check(this, this.home.player(), this.home.last());
            this.bed.check(this);
        }

        if (this.tickCount % 20 == 0) {
            this.bed.look(this);
        }

        if (this.tickCount % 20 == 0) {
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
        if (this.greet && this.tickCount % 5 == 0) {
            Appearance.greet(this);
        }

        this.firewoodRefusalCheck();
        this.nearbyCheck();
        if (this.tickCount % 20 == 0) {
            this.behindMeFarCheck();
            this.youWasWritten();
        }

        this.enemy.tick(this);
        this.heals();
        if (this.refusalConduct && this.level().isDay()) {
            this.refusalConduct = false;
        }

        if (this.switched("ходить за мной") && Appearance.firstBottom(this.level())) {
            this.flip("ходить за мной", false);
        }

        if (this.throwName && this.level().isDay()) {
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
            this.stopSleeping();
            this.bubble.sleep(false);
        } else if (this.isSleeping()) {
            this.getSleepingPos().ifPresent(toward -> {
                this.setPos(toward.getX() + 0.5, toward.getY() + 0.6875, toward.getZ() + 0.5);
                this.setDeltaMovement(Vec3.ZERO);
            });
        }

        this.water.tick(this);
        this.aboutRain.tick(this);
        this.aboutTired.tick(this);
        if (Panel.running() && ++this.sinceShown >= 5) {
            this.sinceShown = 0;
            Panel.publish(this.getId(), this.snapshot());
        }
    }

    private String snapshot() {
        StringBuilder json = new StringBuilder();
        json.append("{\"кто\":")
            .append(this.getId())
            .append(",\"имя\":")
            .append(Panel.quote(this.getName().getString()))
            .append(",\"где\":")
            .append(Panel.quote(String.format("%d, %d, %d", this.blockPosition().getX(), this.blockPosition().getY(), this.blockPosition().getZ())))
            .append(",\"дело\":")
            .append(Panel.quote(this.ordered ? "приказ человека" : this.tasks.now()))
            .append(",\"здоровье\":")
            .append(Panel.quote(String.format(Locale.ROOT, "%.1f из %.0f", this.getHealth(), this.getMaxHealth())))
            .append(",\"погода\":")
            .append(Panel.quote(this.weather.now2().word()))
            .append(",\"мокрый\":")
            .append(this.water.wet3() ? this.water.levelN() : 0)
            .append(",\"вВоде\":")
            .append(this.water.inWater())
            .append(",\"укрытие\":")
            .append(Panel.quote(this.sheltered2.word()))
            .append(",\"показатели\":[");
        boolean first = true;

        for (Meter meter : this.meters.all()) {
            if (!first) {
                json.append(',');
            }

            first = false;
            json.append("{\"имя\":")
                .append(Panel.quote(meter.name()))
                .append(",\"число\":")
                .append(round(meter.value()))
                .append(",\"низ\":")
                .append(round(meter.min()))
                .append(",\"верх\":")
                .append(round(meter.max()))
                .append(",\"пояс\":")
                .append(meter.level())
                .append(",\"поясов\":")
                .append(meter.levels())
                .append(",\"заминуту\":")
                .append(round(meter.perMinute()))
                .append(",\"границы\":[");
            double[] edges = meter.edges();

            for (int i = 0; i < edges.length; i++) {
                if (i > 0) {
                    json.append(',');
                }

                json.append(round(edges[i]));
            }

            json.append("]}");
        }

        json.append("],\"выключатели\":[");
        boolean firstSwitch = true;

        for (Entry<String, Boolean> one : this.switches.entrySet()) {
            if (!firstSwitch) {
                json.append(',');
            }

            firstSwitch = false;
            json.append("{\"имя\":").append(Panel.quote(one.getKey())).append(",\"включён\":").append(one.getValue()).append('}');
        }

        json.append("],\"журнал\":[");
        long now = this.level().getGameTime();
        boolean firstEntry = true;

        for (Diary.Entry entry : this.diary.all(now)) {
            if (!firstEntry) {
                json.append(',');
            }

            firstEntry = false;
            json.append("{\"номер\":")
                .append(entry.id())
                .append(",\"назад\":")
                .append((now - entry.when()) / 20L)
                .append(",\"что\":")
                .append(Panel.quote(entry.what()))
                .append(",\"с\":")
                .append(Panel.quote(entry.detail()))
                .append(",\"вещь\":")
                .append(Panel.quote(entry.thing()))
                .append(",\"сколько\":")
                .append(entry.count())
                .append(",\"дело\":")
                .append(Panel.quote(entry.chapter()))
                .append(",\"почему\":")
                .append(Panel.quote(entry.why()))
                .append(",\"кому\":")
                .append(Panel.quote(entry.whom()))
                .append(",\"где\":")
                .append(Panel.quote(entry.place()))
                .append(",\"когда\":")
                .append(Panel.quote(entry.daytime()))
                .append(",\"класс\":")
                .append(Panel.quote(Diary.categoryEvent(entry.what()).name))
                .append('}');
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

        if ("ходить за мной".equals(name)) {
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
        } else if (this.ordered) {
            return super.runsNow();
        } else {
            return !this.runsAway && !this.caughtUp ? this.hurry && super.runsNow() : true;
        }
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
        return Tiredness.step(this) && !this.runsAway ? false : this.ordered || this.hurry;
    }

    @Override
    public boolean sendTo(BlockPos destination, Player owner) {
        if (owner != null && this.refusesHelp(owner)) {
            this.answer2(McFriend.id("player_hit_refuse"), owner);
            return false;
        }
        if (this.staysDry() && this.inRain(destination, destination.offset(0, Weather.head(this).getY() - this.blockPosition().getY(), 0))) {
            return false;
        }
        if (owner != null && this.perished()) {
            return false;
        } else if (owner == null || !Tiredness.withoutStrength(this) && !this.inFaint()) {
            this.ordered = owner != null;
            this.digging = false;
            this.underOneself = false;
            this.underGroundDig = false;
            this.upWaitWith = -1L;
            this.trip++;
            this.crouch = false;
            return super.sendTo(destination, owner);
        } else {
            McFriend.LOGGER.info("Боря: приказ не беру — сил нет");
            Remark.say2(this, Lines.NOT_I_WILL_GO, null);
            return false;
        }
    }

    @Override
    public void stop() {
        super.stop();
        this.ordered = false;
        this.digging = false;
        this.underOneself = false;
        this.underGroundDig = false;
        this.upWaitWith = -1L;
        this.trip++;
    }

    @Override
    protected void fled() {
        this.trip++;
        this.crouch = false;
    }

    public void teleportTo(double destX, double destY, double destZ) {
        super.teleportTo(destX, destY, destZ);
        this.holdAfterTransfer();
    }

    public boolean teleportTo(ServerLevel world, double destX, double destY, double destZ, Set<RelativeMovement> flags, float yaw, float pitch) {
        boolean cameOut = super.teleportTo(world, destX, destY, destZ, flags, yaw, pitch);
        this.holdAfterTransfer();
        return cameOut;
    }

    private void holdAfterTransfer() {
        if (this.level() instanceof ServerLevel world3 && this.isAlive() && !this.isRemoved()) {
            world3.getChunk(this.chunkPosition().x, this.chunkPosition().z);
            OwnLoading.hold(this);
        }
    }

    public void aimedIn(BlockPos cell) {
        this.aimedIn = cell.immutable();
        this.aimedWhen = this.level().getGameTime();
    }

    public BlockPos aimedIn() {
        return this.aimedIn;
    }

    public long aimedWhen() {
        return this.aimedWhen;
    }

    public void brokeNearby(BlockPos block) {
        this.brokeWhere = block.immutable();
        this.brokeWhen = this.level().getGameTime();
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
        this.standsOnPrepSoundTo = this.tickCount + tick2;
    }

    private boolean standsOnPrepSound() {
        return this.tickCount < this.standsOnPrepSoundTo && this.onGround() && !this.isInWater() && !this.onClimbable();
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

        List<Vec3> where = new ArrayList<>();

        for (Mob m : this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(48.0), mX -> mX instanceof Enemy && mX.isAlive())) {
            boolean hit = m == this.getLastHurtByMob() && this.tickCount - this.getLastHurtByMobTimestamp() <= 40;
            if (this.enemy.know(m) || m.getTarget() == this || hit) {
                where.add(m.position());
            }
        }

        return where.isEmpty() ? Danger.NONE : new Danger(List.copyOf(where));
    }

    @Override
    protected boolean detourAngry() {
        return this.tasks.current() instanceof HomeIdle;
    }

    @Override
    public Moves.Body body() {
        Moves.Body body = super.body();
        body = body.digging(body.digging().withShaft());
        if (this.underOneself) {
            Moves.Digging dig2 = this.ordered ? body.digging() : body.digging().only(Moves.Only.NATURE).own(this.building2.block2());
            if (this.digBehindBlock && !this.ordered) {
                dig2 = dig2.foreign(this.yourNearby());
            }

            Moves.Body last2 = body.digging(dig2.lastResort()).laying(Moves.Laying.NO);
            return !this.ordered && !this.swimming ? last2.afraidOfWater() : last2;
        } else {
            if (this.ordered) {
                return body;
            }

            Moves.Laying spreads = !this.building3 && !this.underGroundDig ? Moves.Laying.NO : body.laying().cautious();
            boolean inMine = this.inMineDig();
            Moves.Digging dig2 = !this.underGroundDig && !inMine
                ? body.digging().only(Moves.Only.NATURE).own(this.building2.block2())
                : body.digging().only(this.existsPickaxe() ? Moves.Only.ANY : Moves.Only.SOFT).own(this.building2.block2()).foreign(this.yourNearby());
            if (this.digBehindBlock) {
                dig2 = dig2.foreign(this.yourNearby());
            }

            Moves.Body self = body.digging(!this.digging && !inMine && !this.getsOutOutward() ? dig2.underfootOnly() : dig2).laying(spreads);
            Moves.Body result = this.swimming ? self : self.afraidOfWater();
            return result.danger(this.angryNearby());
        }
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
        if (!(this.level() instanceof ServerLevel world3)) {
            return Set.of();
        } else {
            HashSet var8 = new HashSet();

            for (long toward : Placed.of(world3).nearby(this.blockPosition(), 72)) {
                var8.add(BlockPos.of(toward));
            }

            var8.addAll(this.ownMine().notDig());
            return var8;
        }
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
        return super.brick(stack) && (this.ordered || stack.is(Items.COBBLESTONE) || stack.is(Items.DIRT));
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
        return this.level().getGameTime() < this.swimmingTo;
    }

    public void withoutShovel(boolean cannot) {
        this.withoutShovel = cannot;
    }

    public boolean underGroundDig() {
        return this.underGroundDig;
    }

    private boolean inMineDig() {
        return !this.onFoot && this.level() instanceof ServerLevel world3 && Where.underGround(world3, this.blockPosition());
    }

    public void onFoot(boolean only) {
        this.onFoot = only;
    }

    private boolean underGroundDigExists() {
        if (this.getsOutOutward()) {
            return true;
        } else {
            Task task2 = this.tasks().current();
            if (task2 != null && !(task2 instanceof ShowsOre) && !(task2 instanceof LooksOver) && !(task2 instanceof NothingToDo)) {
                BlockPos goals2 = this.goalsMove();
                return goals2 != null
                    && this.level().getNearestPlayer(goals2.getX() + 0.5, goals2.getY(), goals2.getZ() + 0.5, 8.0, who2 -> !who2.isSpectator() && who2.isAlive())
                        != null;
            } else {
                return false;
            }
        }
    }

    public void leadHome(Player player) {
        if (player == null) {
            return;
        }
        this.guidedPlayer = player.getUUID();
        this.guideStart = true;
    }

    public boolean guidingHome() {
        return this.guidedPlayer != null;
    }

    public UUID guidedHomePlayer() {
        return this.guidedPlayer;
    }

    public boolean firstTimeGuidingHome() {
        if (this.guideStart) {
            this.guideStart = false;
            return true;
        }
        return false;
    }

    public void cancelGuideHome() {
        this.guidedPlayer = null;
        this.guideStart = false;
    }

    public List<BlockPos> pathCrumbs() {
        return new ArrayList<>(this.pathCrumbs);
    }

    private void recordCrumb() {
        net.minecraft.resources.ResourceKey<Level> dim = this.level().dimension();
        if (this.crumbWorld != dim) {
            this.crumbWorld = dim;
            this.pathCrumbs.clear();
        }
        BlockPos there = this.blockPosition();
        BlockPos last2 = this.pathCrumbs.peekLast();
        if (last2 == null || last2.distSqr(there) >= 16.0) {
            this.pathCrumbs.addLast(there.immutable());
            while (this.pathCrumbs.size() > MAX_CRUMBS) {
                this.pathCrumbs.pollFirst();
            }
        }
    }

    @Override
    protected boolean upWithoutPickaxe(BlockPos from) {
        if (this.guidingHome()) {
            return false;
        }
        if (!this.existsPickaxe() && this.level() instanceof ServerLevel world3) {
            long var8 = world3.getGameTime();
            if (this.upWaitWith >= 0L && var8 - this.upWaitWith > 600L) {
                return false;
            }

            int x = from.getX();
            int z = from.getZ();
            world3.getChunk(x >> 4, z >> 4);
            BlockPos above = new BlockPos(x, world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            if (Teleport.up(this, above)) {
                this.upWaitWith = -1L;
                McFriend.LOGGER
                    .info(
                        "Боря: выбираюсь наверх, а кирки нет — камень рукой не ломаю: наверх над собой, в {}, дальше пешком",
                        this.blockPosition().toShortString()
                    );
                return true;
            }

            if (this.upWaitWith < 0L) {
                this.upWaitWith = var8;
                McFriend.LOGGER.info("Боря: выбираюсь наверх, а кирки нет — наверх перенестись не вышло (ты видишь или места нет): жду");
            }

            return true;
        } else {
            return false;
        }
    }

    public boolean existsPickaxe() {
        if (!pickaxe(this.getMainHandItem()) && !pickaxe(this.getOffhandItem())) {
            for (int i = 0; i < this.bag().getContainerSize(); i++) {
                if (pickaxe(this.bag().getItem(i))) {
                    return true;
                }
            }

            return false;
        } else {
            return true;
        }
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
        if (!this.usuallyEmpty() && !this.longAgoNotNearest()) {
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
        } else {
            return false;
        }
    }

    @Override
    protected boolean tryHarder(String why) {
        if (this.onFoot) {
            return false;
        } else if (this.buildingIfNo && !this.building3 && !this.underOneself) {
            this.building3 = true;
            McFriend.LOGGER.info("Боря: {} — пешком к тебе не пройти, строю дорогу", why);
            return true;
        } else if (!this.underGroundDig
            && !this.underOneself
            && this.level() instanceof ServerLevel worldUnderGround
            && Where.underGround(worldUnderGround, this.blockPosition())
            && this.underGroundDigExists()) {
            this.underGroundDig = true;
            this.digging = true;
            McFriend.LOGGER
                .info(
                    "Боря: {} — под землёй дороги нет: копаю {}, строю тем, что есть, твоё не трогаю",
                    why,
                    this.existsPickaxe() ? "всё, кроме твоего" : "рукой (земля, песок, гравий)"
                );
            return true;
        } else if (this.withoutShovel || this.underOneself) {
            return false;
        } else if (this.ordered || this.digging) {
            this.underOneself = true;
            McFriend.LOGGER.info("Боря: {} — последняя попытка: копать под себя, без стройки", why);
            return true;
        } else if (this.digBehindBlock) {
            this.digging = true;
            McFriend.LOGGER.info("Боря: {} — иду за блоками: прокапываю природное, твоё не трогаю", why);
            return true;
        } else if (!this.stuck()) {
            McFriend.LOGGER.info("Боря: {} — но я не застрял, копать не стану", why);
            return false;
        } else {
            this.digging = true;
            McFriend.LOGGER.info("Боря: {} — застрял, пробую ещё раз, с лопатой (только природное)", why);
            return true;
        }
    }

    private boolean stuck() {
        Level world3 = this.level();
        Spots.Columns columns = Spots.of(world3);
        double growth = this.getBbHeight();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> were = new HashSet<>();
        queue.add(this.blockPosition());
        were.add(this.blockPosition());
        int[][] sides = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        int[] height = new int[]{0, 1, -1, -2, -3};

        while (!queue.isEmpty()) {
            BlockPos here = queue.poll();

            for (int[] with : sides) {
                int x = here.getX() + with[0];
                int z = here.getZ() + with[1];
                if (!columns.loaded(x, z)) {
                    return false;
                }

                for (int dy : height) {
                    BlockPos thereTo = new BlockPos(x, here.getY() + dy, z);
                    BlockState there2 = world3.getBlockState(thereTo);
                    if (!Terrain.wet(there2) && Terrain.standable(world3, thereTo, growth, there2)) {
                        if (were.add(thereTo)) {
                            if (were.size() >= 64) {
                                return false;
                            }

                            queue.add(thereTo);
                        }
                        break;
                    }
                }
            }
        }

        return true;
    }

    public void remove(RemovalReason reason) {
        if (!this.level().isClientSide) {
            OwnLoading.release2(this, reason);
            if (reason.shouldDestroy()) {
                this.otherWorld.release2(this);
            }
        }

        super.remove(reason);
        Panel.forget(this.getId());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        this.tasks.loadCarcasses(nbt);
        SeasonalWork.load(this, nbt);
        this.bubble.readHistory(nbt);
        this.foundFood = nbt.hasUUID("НайдиЕды") ? nbt.getUUID("НайдиЕды") : null;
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
        this.entityData.set(FALLEN_STATE, nbt.getBoolean("Погиб"));
        int conduct = nbt.getInt("Проводы");
        this.conduct = conduct >= 0 && conduct < BoryaEntity.SeeOff.values().length ? BoryaEntity.SeeOff.values()[conduct] : BoryaEntity.SeeOff.NO;
        this.refusalConduct = nbt.getBoolean("ПроводыОтказ");
        this.throwName = nbt.getBoolean("ПроводыБросили");
        this.walled = nbt.contains("Замуровал") ? BlockPos.of(nbt.getLong("Замуровал")) : null;
        this.walledWho = nbt.hasUUID("ЗамуровалКто") ? nbt.getUUID("ЗамуровалКто") : null;
        this.gear.readIt(nbt);
        this.stockBlock.readIt(nbt);
        this.stockTree.readIt(nbt, this.level().getGameTime());
        this.stockIron.readIt(nbt);
        this.grove.readIt(nbt, this.level().getGameTime());
        this.behindMePlace = nbt.contains("ЗаМнойМесто") ? BlockPos.of(nbt.getLong("ЗаМнойМесто")) : null;
        this.behindMeWith = nbt.getLong("ЗаМнойС");
        this.wokeHimIn = nbt.contains("РазбудилиВ") ? Math.min(nbt.getLong("РазбудилиВ"), this.level().getGameTime()) : -1L;
        this.wokeHimToMorning = nbt.getBoolean("РазбудилиДоУтра");
        this.wokeHimWithoutStrength = nbt.getBoolean("РазбудилиБезСил");
        this.hurtTo = nbt.contains("ОбиделсяДо") ? Math.min(nbt.getLong("ОбиделсяДо"), this.level().getGameTime() + 1200L) : -1L;
        this.hurtBehindWallTo = nbt.getBoolean("ОбидаЗаСтену") ? this.hurtTo : -1L;
        this.hitInSleep2 = nbt.getInt("УдаровВоСне");
        this.hitInSleepWith = nbt.contains("УдарыВоСнеС") ? Math.min(nbt.getLong("УдарыВоСнеС"), this.level().getGameTime()) : -1L;
        List<BlockPos> burrow = new ArrayList<>();

        for (long where : nbt.getLongArray("НораОткрыть")) {
            burrow.add(BlockPos.of(where));
        }

        this.burrowOpens = List.copyOf(burrow);
        this.burrowStands = nbt.getBoolean("НораСтоя") && !burrow.isEmpty();
        List<BlockPos> entrance = new ArrayList<>();

        for (long where : nbt.getLongArray("НораВход")) {
            entrance.add(BlockPos.of(where));
        }

        this.burrowEntrance = burrow.isEmpty() ? List.of() : List.copyOf(entrance);
        this.notes.load(nbt);
        this.diary.load(nbt);
        this.home.load(nbt);
        this.bed.load(nbt);
        this.eventHome.load(nbt, this.level().getGameTime());
        this.met.load(nbt);
        this.said.load(nbt, this.level().getGameTime());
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
        this.ownMine.load(nbt, this.level().getGameTime());
        this.parting.load(nbt);
        this.longRun.load(nbt);
        this.underGround.load(nbt);
        this.pickaxe.load(nbt);
        this.building22.load(nbt);
        this.otherWorld.load(nbt);
        this.fromWritten = true;
        this.hunger.load(nbt, this.level().getGameTime());
        this.building2.load(nbt);
        java.util.Map<UUID, Long> hitRefusals = new java.util.HashMap<>();
        ListTag refusals = nbt.getList("PlayerHitRefusals", 10);
        for (int i = 0; i < refusals.size(); i++) {
            CompoundTag entry = refusals.getCompound(i);
            if (entry.hasUUID("Player")) hitRefusals.put(entry.getUUID("Player"), entry.getLong("Until"));
        }
        this.playerHits.restore(hitRefusals, this.level().getGameTime());
        this.poutsOnPrep = nbt.hasUUID("ДуетсяНа") ? nbt.getUUID("ДуетсяНа") : null;
        this.poutsTo = nbt.contains("ДуетсяДо") ? Math.min(nbt.getLong("ДуетсяДо"), this.level().getGameTime() + 1200L) : -1L;
        this.firewoodRefusal = nbt.getString("ДроваОтказ");
        if (nbt.contains("Выключатели")) {
            CompoundTag mine = nbt.getCompound("Выключатели");

            for (String name : this.switches.keySet()) {
                if (mine.contains(name)) {
                    this.switches.put(name, mine.getBoolean(name));
                }
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        this.tasks.saveCarcasses(nbt);
        SeasonalWork.save(this, nbt);
        nbt.put("SpeechHistory", this.bubble.historySnapshot());
        this.flowers.save(nbt);
        this.fish.save(nbt);
        this.meters.save(nbt);
        this.tired.save(nbt);
        nbt.putBoolean("Обморок", this.inFaint() || this.faintSaved);
        nbt.putBoolean("Погиб", this.perished());
        if (this.foundFood != null) {
            nbt.putUUID("НайдиЕды", this.foundFood);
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
            nbt.putUUID("ЗамуровалКто", this.walledWho);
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
            nbt.put("Дрова", this.firewood.save());
        }

        nbt.put("Инвентарь", this.inventory.save());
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
        ListTag hitRefusals = new ListTag();
        this.playerHits.activeRefusals(this.level().getGameTime()).forEach((player, until) -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("Player", player);
            entry.putLong("Until", until);
            hitRefusals.add(entry);
        });
        if (!hitRefusals.isEmpty()) nbt.put("PlayerHitRefusals", hitRefusals);
        if (this.poutsOnPrep != null) {
            nbt.putUUID("ДуетсяНа", this.poutsOnPrep);
            nbt.putLong("ДуетсяДо", this.poutsTo);
        }

        nbt.putString("ДроваОтказ", this.firewoodRefusal);
        CompoundTag mine = new CompoundTag();

        for (Entry<String, Boolean> one : this.switches.entrySet()) {
            mine.putBoolean(one.getKey(), one.getValue());
        }

        nbt.put("Выключатели", mine);
    }

    @Override
    public int getTeamColor() {
        if (this.level().isClientSide && this.isCurrentlyGlowing()) {
            return 0xFF000000 | GlowSettings.glow();
        }
        return super.getTeamColor();
    }

    static {
        Diary.category2("сказал игроку", Diary.Category.YOU_AND_HE);
        Diary.category2("сказал зверю игрока", Diary.Category.YOU_AND_HE);
        Diary.category2("сказал зверю", Diary.Category.IMPRESSIONS);
        Diary.category2("сказал про небо", Diary.Category.IMPRESSIONS);
        Diary.category2("бросил разговор", Diary.Category.DANGER);
        Diary.category2("сказал про грохот", Diary.Category.DANGER);
        Diary.category2("вздрогнул", Diary.Category.DANGER);
        Diary.category2("игрок поджёг динамит", Diary.Category.YOU_AND_HE);
        Diary.category2("без сознания", Diary.Category.DANGER);
    }

    public record PickedUp(ItemStack what, Player offFrom, long whenName, long throwName3) {
    }

    public enum SeeOff {
        NO,
        ASKED,
        CONDUCT;
    }

    public record Wants(Predicate<ItemEntity> what, long to) {
    }
}
