/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.damage.DamageSource;
import net.donila.friend.shim.ItemOwner;
import net.donila.friend.shim.Stacks;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import net.donila.friend.McFriend;
import net.donila.friend.module.FriendModules;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.food.Food;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Meter;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.mind.Settings;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Hide;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Pickup;
import net.donila.friend.task.Sights;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.donila.friend.task.Teleport;
import net.donila.friend.task.Blocks;
import net.donila.friend.task.VillagerHome;
import net.donila.friend.task.Gear;
import net.donila.friend.task.Cramped;
import net.donila.friend.task.AtEntrance;
import net.donila.friend.task.Berries;
import net.donila.friend.wood.Axes;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.item.FoodComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.ItemTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

public final class Eat
implements Task {
    static final int RANK = 11;
    public static final double FOOD_LOWER = 7.0;
    public static final double MINES_LOWER = 5.0;
    static final double STOCK = 10.0;
    static final int HOME_FAR = 64;
    static final int HOME_FAR_WITH_BUTTON = 32;
    static final int BEAST_FAR = 64;
    static final int BEAST_FAR_WITH_BUTTON = 16;
    static final double YOU_FAR = 64.0;
    static final double SHOUTED_NEAREST = 10.0;
    static final int WAIT_ANSWER = 30;
    static final double WAIT_GO = 3.0;
    static final int WAIT_FIRST = 10;
    static final int MEAT_THROW = 100;
    static final double FROM_WATER = 4.0;
    static final int PLAN_EVERY = 20;
    static final int GO_LONG = 1200;
    static final int CHASE_LONG = 600;
    static final long NOT_TOOK_OUT = 1200L;
    static final int PICKS_UP = 400;
    static final double MINES_FAR = 8.0;
    static final double TOOK_OUT = 2.6;
    static final int HIT_EVERY = 12;
    static final int PEN_FAR = 16;
    static final int PEN_CELL = 400;
    static final int BY_CHEST = 10;
    static final String WANTED = "голод: охота";
    private VillagerHome.Chest foreign;
    private long foreignWith;
    private boolean willSayForeign;
    private final Map<Long, Long> foreignCannotReach = new HashMap<Long, Long>();
    static final long UP_AGAIN = 1200L;
    private long upNotTo;
    static final double GO_AROUND_WITHOUT_YOU_DAT = 64.0;
    static final double GO_AROUND_WITH_BY_YOU = 48.0;
    static final int GO_AROUND_POINT = 8;
    static final int GO_AROUND_TO_POINT = 600;
    public static final double HOME_LOWER = 3.0;
    static final int FAR_LONG = 6000;
    static final double ARRIVED_HE = 48.0;
    private Plan plan = Plan.NOTHING;
    private long planTo;
    private Step step2 = Step.FOOD;
    private boolean ended;
    private long stepWith;
    private BlockPos chest;
    private BlockPos opens;
    private boolean take;
    private long pauseTo;
    private AnimalEntity beast;
    private Vec3d whereKilled;
    private boolean hunt2;
    private boolean byTakeAxe;
    private long readyIn;
    private int notSteppedTo;
    private long byShoreWith = -1L;
    static final int BY_SHORE = 40;
    private BlockPos whereTo;
    private long sentOffIn;
    private ServerPlayerEntity you;
    private boolean askedQuestion;
    private boolean nearbyAsked;
    private double nearestAll;
    private long nearestWith = -1L;
    static final long NOT_NEAREST_TICK = 300L;
    private long askedQuestionIn;
    private long waitTo;
    private long takeTo;
    private final List<BoryaEntity.PickedUp> atOnce = new ArrayList<BoryaEntity.PickedUp>();
    private long atOnceWith;
    static final long WAIT_AT_ONCE = 80L;
    private boolean reminded;
    private boolean thank;
    private boolean own;
    private final Object huntWhose = new Object();
    private final Map<UUID, ItemEntity> mines2 = new HashMap<UUID, ItemEntity>();
    private final Map<UUID, Map<Item, Integer>> wasTowardYou = new HashMap<UUID, Map<Item, Integer>>();
    static final double PICKED_UP_YOU = 3.0;
    static final long POUTS = 1200L;
    private Vec3d goAroundWith;
    private ServerPlayerEntity goAroundYou;
    private double goAroundCorner;
    private int goAroundPoint;
    private long pointWith;
    private BlockPos pointWhereTo;
    private double pointWas;
    private long pointCheck;
    private ServerPlayerEntity towardYouDat;
    private Object gaze;
    private int trip = -1;
    private BlockPos sentOff;
    private final Map<UUID, Long> cannotReach2 = new HashMap<UUID, Long>();
    private final Set<UUID> inWater = new HashSet<UUID>();
    private final Map<UUID, Pen> pen3 = new HashMap<UUID, Pen>();
    private ItemStack food = ItemStack.EMPTY;
    private ItemStack costume = ItemStack.EMPTY;
    private boolean inHand;
    private int pause;
    private int wait;
    private int chew;
    private int chew2;
    private boolean towardThrowWent;
    private long towardThrowSentOff;
    private boolean leaveWithButton;
    private long goldIn;
    private long fromGaveOwnIn;
    private long grumbleIn;
    static final int ORDER_LONG = 12000;
    private long orderWith = -1L;
    private int orderGoals;
    private int orderCircle;
    private boolean goAroundWidth;
    private int deferred2;
    private ServerPlayerEntity deferredWhomDat;
    private long deferredWith;
    private static final Pattern WORD_FROM_GIVE = Pattern.compile("(^|[^а-яё])(держи|на|вот|бери|возьми|угощайся|забери)([^а-яё]|$)");
    private boolean foodSelf;
    private long fromGiveWith;
    private long threwIn;
    private boolean far;
    private boolean atMet;
    private long atMetFor;
    static final double AT_MET_FAR = 60.0;
    private Vec3d orderWhereYou;
    private double nearestToward = Double.MAX_VALUE;
    private long nearestIn;
    private Identifier requestWord;
    private long requestWordTo;
    private static final Set<Item> RAW = Set.of(Items.BEEF, Items.PORKCHOP, Items.MUTTON, Items.CHICKEN, Items.RABBIT, Items.COD, Items.SALMON);
    private ItemStack back = ItemStack.EMPTY;
    private ServerPlayerEntity whomDat;
    private long backWith;

    public boolean asked3() {
        return this.step2 == Step.ASKED;
    }

    private boolean notNearest(BoryaEntity who, ServerPlayerEntity you, long now2) {
        double d = who.distanceTo((Entity)you);
        if (this.nearestWith < 0L || d < this.nearestAll - 1.0) {
            this.nearestAll = d;
            this.nearestWith = now2;
            return false;
        }
        if (now2 - this.nearestWith < 300L || d <= 3.0 && Sights.sawYouDat((Entity)who, (Entity)you)) {
            return false;
        }
        if (!Cramped.underGround(who.getEntityWorld(), who.getBlockPos()) && !Cramped.underGround(who.getEntityWorld(), you.getBlockPos())) {
            return false;
        }
        this.nearestWith = now2;
        McFriend.LOGGER.info("Боря: голоден — {} с не ближе к тебе ({} бл), под землёй: переношусь к тебе", 15L, String.format(Locale.ROOT, "%.0f", d));
        return true;
    }

    @Override
    public String name() {
        return "Поесть";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public String doing() {
        return switch (this.step2.ordinal()) {
            default -> throw new IllegalStateException(null, null);
            case 0 -> "ест";
            case 1, 2 -> {
                if (this.foreign != null) {
                    yield "ворует еду в доме жителя";
                }
                yield "за едой в сундук";
            }
            case 3 -> "охотится";
            case 4 -> "подбирает добычу";
            case 9 -> "несёт тебе еду";
            case 5 -> "просит еду";
            case 6 -> "обходит округу, ищет зверя";
            case 7 -> "идёт домой за едой";
            case 8 -> "идёт к тебе за едой";
            case 10 -> "выбирается наверх за едой";
        };
    }

    @Override
    public boolean claims(BoryaEntity who) {
        ServerWorld world3;
        block11: {
            block10: {
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block10;
                world3 = (ServerWorld)world;
                if (!who.perished() && !who.inFaint() && !who.isSleeping()) break block11;
            }
            return false;
        }
        double sated = Eat.satiety(who);
        if (FriendModules.ridingWithPlayer(who)) {
            return sated < FOOD_LOWER && !Eat.choice(who, sated).isEmpty();
        }
        this.deferred(who);
        this.alongTheWay(who, world3, sated);
        if (who.hunger().pieceFar() != null) {
            return true;
        }
        if (who.foundFood() != null && (sated >= 7.0 || sated >= 5.0 && Eat.choice(who, sated).isEmpty())) {
            return this.order(who, world3);
        }
        if (sated >= 7.0) {
            return false;
        }
        if (!Eat.choice(who, sated).isEmpty()) {
            return true;
        }
        if (sated >= 5.0) {
            return false;
        }
        if (Berries.hungerTowardBerries(who, world3)) {
            return false;
        }
        long now2 = world3.getTime();
        if (now2 >= this.planTo) {
            this.planTo = now2 + 20L;
            this.plan = this.planIt(who, world3, sated);
            who.hunger().nowhere(this.plan == Plan.NOTHING && !who.inPathHome());
        }
        return this.plan != Plan.NOTHING;
    }

    @Override
    public void begin(BoryaEntity who) {
        ServerWorld world3 = (ServerWorld)who.getEntityWorld();
        this.ended = false;
        this.stepWith = world3.getTime();
        this.nearbyAsked = false;
        this.nearestWith = -1L;
        this.opens = null;
        this.take = false;
        this.whereKilled = null;
        this.hunt2 = false;
        this.byTakeAxe = false;
        this.whereTo = null;
        this.notSteppedTo = 0;
        this.byShoreWith = -1L;
        this.sentOffIn = -4611686018427387904L;
        this.askedQuestion = false;
        this.takeTo = who.pickedUp() != null ? who.pickedUp().whenName() : Long.MIN_VALUE;
        this.atOnce.clear();
        this.reminded = false;
        this.thank = false;
        this.own = false;
        this.mines2.clear();
        this.wasTowardYou.clear();
        this.trip = -1;
        this.sentOff = null;
        this.leaveWithButton = false;
        double sated = Eat.satiety(who);
        if (FriendModules.ridingWithPlayer(who)) {
            ItemStack meal = Eat.choice(who, sated);
            if (meal.isEmpty()) {
                this.ended = true;
            } else {
                this.beganExists(who, meal);
            }
            return;
        }
        BoryaEntity.PickedUp piece = who.hunger().takePiece();
        if (piece != null) {
            ItemStack inSack = Eat.inSack(who, piece.what());
            if (!inSack.isEmpty()) {
                this.thank = true;
                this.beganExists(who, inSack);
                McFriend.LOGGER.info("Боря: ем, что ты дал на «дашь откусить?» — {}", inSack.getName().getString());
                return;
            }
            Remark.say2(who, Lines.FOOD_THANKS, null);
            this.ended = true;
            return;
        }
        ItemStack own = Eat.choice(who, sated);
        if (!own.isEmpty() && (who.foundFood() == null || sated < 7.0)) {
            this.beganExists(who, own);
            return;
        }
        this.fromGiveWith = 0L;
        this.threwIn = 0L;
        switch (this.plan.ordinal()) {
            case 1: {
                this.step2 = Step.TOWARD_CHEST;
                this.leave(who);
                break;
            }
            case 8: {
                this.chest = this.foreign.where();
                this.step2 = Step.TOWARD_CHEST;
                this.foreignWith = world3.getTime();
                this.willSayForeign = false;
                this.leave(who);
                McFriend.LOGGER.info("Боря: голоден, еды нигде нет — иду в дом жителя к сундуку {}{}", this.chest.toShortString(), (this.foreign.your() ? " (сундук поставил игрок)" : ""));
                break;
            }
            case 2: {
                this.step2 = Step.HUNT;
                this.leave(who);
                this.takeWeapon(who);
                if (who.switched("ходить за мной")) break;
                Remark.say2(who, Lines.FOOD_HUNT, this.huntWhose, Set.of("охота"));
                break;
            }
            case 3: {
                this.step2 = Step.ASKED;
                break;
            }
            case 4: {
                this.step2 = Step.GO_AROUND;
                this.beganGoAround(who, world3);
                break;
            }
            case 5: {
                this.step2 = Step.HOME2;
                Remark.say2(who, Lines.FOOD_HOME, null);
                break;
            }
            case 7: {
                this.step2 = Step.GIVES;
                break;
            }
            case 6: {
                this.step2 = Step.TOWARD_YOU_DAT;
                this.asked2(Lines.FOOD_ARRIVED_HE, world3.getTime() + 6000L);
                break;
            }
            case 9: {
                this.step2 = Step.UP;
                break;
            }
            default: {
                this.ended = true;
            }
        }
        McFriend.LOGGER.info("Боря: голоден, сытость {} — {}", String.format(Locale.ROOT, "%.1f", sated), this.doing());
    }

    @Override
    public void tick(BoryaEntity who) {
        World world;
        if (this.ended || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        long now2 = world3.getTime();
        this.show(who, now2);
        this.deferred(who);
        if (this.step2 != Step.ASKED && who.pickedUp() != null) {
            this.takeTo = Math.max(this.takeTo, who.pickedUp().whenName());
        }
        if (this.searchOneself(who) && this.towardThrow(who, world3, now2)) {
            return;
        }
        if (this.foreign != null && this.fromVillage(who, world3, now2)) {
            return;
        }
        if (who.foundFood() != null && who.foundFoodCalledOver() && this.step2 != Step.GIVES && this.step2 != Step.FOOD) {
            McFriend.LOGGER.info("Боря: «Найди еды» — ты позвал, бросаю «{}», несу тебе, что добыл", this.doing());
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
            }
            this.trip = -1;
            this.step2 = Step.GIVES;
            this.fromGiveWith = 0L;
            this.threwIn = 0L;
        }
        switch (this.step2.ordinal()) {
            case 0: {
                this.exists(who);
                break;
            }
            case 1: 
            case 2: {
                this.towardChest(who, world3, now2);
                break;
            }
            case 3: {
                this.hunt(who, world3, now2);
                break;
            }
            case 4: {
                this.picksUp(who, world3, now2);
                break;
            }
            case 5: {
                this.asked2(who, world3, now2);
                break;
            }
            case 6: {
                this.goAround(who, world3, now2);
                break;
            }
            case 7: {
                this.home2(who, world3, now2);
                break;
            }
            case 8: {
                this.towardYouDat(who, world3, now2);
                break;
            }
            case 9: {
                this.fromGive(who, world3, now2);
                break;
            }
            case 10: {
                this.up(who, world3, now2);
            }
        }
    }

    boolean searchOneself(BoryaEntity who) {
        return !(this.step2 != Step.HUNT && this.step2 != Step.GO_AROUND && this.step2 != Step.TOWARD_CHEST && this.step2 != Step.CHEST && this.step2 != Step.HOME2 && this.step2 != Step.TOWARD_YOU_DAT && this.step2 != Step.UP || who.foundFood() != null && !(Eat.satiety(who) < 7.0));
    }

    private boolean towardThrow(BoryaEntity who, ServerWorld world3, long now2) {
        ItemStack own;
        if (this.towardThrowWent && !(own = Eat.choice(who, Eat.satiety(who))).isEmpty()) {
            this.towardThrowWent = false;
            McFriend.LOGGER.info("Боря: голоден, искал еду — поднял, что ты кинул: ем {}", own.getName().getString());
            this.beganExists(who, own);
            return true;
        }
        ItemEntity thing2 = null;
        for (ItemEntity e2 : world3.getEntitiesByClass(ItemEntity.class, who.getBoundingBox().expand(8.0), e -> e.isAlive() && ItemOwner.of(e) instanceof ServerPlayerEntity && Pickup.lying(e) && !who.flowerTrash((ItemEntity)e) && Eat.mayFromHand(e.getStack()))) {
            if (thing2 != null && !(e2.squaredDistanceTo((Entity)who) < thing2.squaredDistanceTo((Entity)who))) continue;
            thing2 = e2;
        }
        if (thing2 == null) {
            if (this.towardThrowWent) {
                this.towardThrowWent = false;
                if (this.trip >= 0 && who.trip() == this.trip) {
                    who.stop();
                    this.trip = -1;
                }
            }
            return false;
        }
        if (!this.towardThrowWent) {
            McFriend.LOGGER.info("Боря: голоден, ищу еду — ты кинул {}, беру", thing2.getStack().getName().getString());
        }
        this.towardThrowWent = true;
        this.look2(who, thing2);
        if (Pickup.tookOut2(who, thing2)) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
                this.trip = -1;
            }
            if (thing2.cannotPickup()) {
                thing2.resetPickupDelay();
            }
            who.pull(thing2);
            return true;
        }
        if (now2 - this.towardThrowSentOff >= 20L || who.goalsMove() == null) {
            this.towardThrowSentOff = now2;
            if (who.WalkTo(thing2.getBlockPos())) {
                this.trip = who.trip();
            }
        }
        return true;
    }

    private boolean fromVillage(BoryaEntity who, ServerWorld world3, long now2) {
        if (!who.switched("ходить за мной")) {
            return false;
        }
        if (now2 - this.foreignWith > 600L) {
            McFriend.LOGGER.info("Боря: в доме жителя уже 30 с — бросаю, к тебе");
            this.ended = true;
            return true;
        }
        if (VillagerHome.angryNearby(world3, who.getPos())) {
            McFriend.LOGGER.info("Боря: в деревне злой — бросаю поход за едой, к тебе");
            VillagerHome.towardYouDat(who);
            this.ended = true;
            return true;
        }
        return false;
    }

    void eatInPlace(BoryaEntity who) {
        if (!this.ended) this.exists(who);
    }

    boolean eatingInPlace() {
        return this.step2 == Step.FOOD && !this.hunt2;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended;
    }

    @Override
    public void end(BoryaEntity who) {
        World world;
        if (this.inHand) {
            who.clearActiveItem();
        }
        if (this.leaveWithButton && who.switched("ходить за мной")) {
            who.behindMeFromHere(null, 0L);
            McFriend.LOGGER.info("Боря: с «Иди за мной» ходил есть — полминуты стоянки считаю заново");
        }
        this.leaveWithButton = false;
        this.foreign = null;
        this.tookOff(who);
        this.fromGiveBack(who);
        this.goAroundWidth = false;
        who.hunger().notWait();
        this.askedQuestion = false;
        if (this.opens != null && (world = who.getEntityWorld()) instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            net.donila.friend.box.Box.close((World)world3, this.opens);
        }
        this.opens = null;
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        this.trip = -1;
        who.hurry(false);
        who.caughtUp(false);
        who.swimming(false);
        who.building3(false);
        who.notWanted(WANTED);
        this.look2(who, null);
        if (this.byTakeAxe) {
            ItemStack hand = who.getMainHandStack();
            if (Axes.tier(hand) > 0) {
                who.setStackInHand(Hand.MAIN_HAND, who.stow(hand));
            }
            this.byTakeAxe = false;
        }
        this.planTo = 0L;
        this.beast = null;
        this.you = null;
    }

    private Plan planIt(BoryaEntity who, ServerWorld world3, double sated) {
        Plan p = this.choicePlan(who, world3, sated);
        return this.firstOfAllUp(who, world3, p) ? Plan.UP : p;
    }

    private boolean firstOfAllUp(BoryaEntity who, ServerWorld world3, Plan p) {
        return (p == Plan.CHEST || p == Plan.VILLAGE || p == Plan.HUNT || p == Plan.GO_AROUND || p == Plan.HOME2) && world3.getTime() >= this.upNotTo && !WalkerEntity.choice((World)world3, who.getBlockPos()) && !who.mine().deeper(who);
    }

    private Plan choicePlan(BoryaEntity who, ServerWorld world3, double sated) {
        this.chest = null;
        this.beast = null;
        this.you = null;
        this.foreign = null;
        if (!Eat.free(who, sated)) {
            return Plan.NOTHING;
        }
        if (who.mine().deeper(who)) {
            this.you = Eat.whomGen(who, world3, world3.getTime());
            return this.you != null ? Plan.ASKED : Plan.NOTHING;
        }
        if (who.inPathHome()) {
            if (Eat.mayHunt(who, world3, sated)) {
                this.beast = this.foundBeast(who, world3, 16, world3.getTime());
                if (this.beast != null) {
                    return Plan.HUNT;
                }
            }
            return Plan.NOTHING;
        }
        boolean button = who.switched("ходить за мной");
        long now2 = world3.getTime();
        this.chest = Eat.chestGreyHaired(who, world3, button ? 32 : 64);
        if (this.chest != null) {
            return Plan.CHEST;
        }
        ServerPlayerEntity you = Eat.whomGen(who, world3, now2);
        if (you != null && who.weather().outsideRain() && (!who.weather().inSheltered() || (double)you.distanceTo((Entity)who) > 6.0)) {
            you = null;
        }
        if (you != null && who.hunger().atOnceNowAsked()) {
            this.you = you;
            this.asked2(Lines.FOOD_LAZY, now2 + 600L);
            return Plan.ASKED;
        }
        boolean hunt = Eat.mayHunt(who, world3, sated);
        if (hunt) {
            this.beast = this.foundBeast(who, world3, button ? 16 : 64, now2);
            if (this.beast != null) {
                return Plan.HUNT;
            }
        }
        if (button) {
            if (this.inVillage(who, world3, true, now2)) {
                return Plan.VILLAGE;
            }
            this.you = you;
            return you != null ? Plan.ASKED : Plan.NOTHING;
        }
        ServerPlayerEntity nearby = Eat.nearby(who, world3);
        HomeMemory.Home home = who.home().home();
        if (nearby == null && sated < 3.0) {
            if (this.inVillage(who, world3, false, now2)) {
                return Plan.VILLAGE;
            }
            if (home != null && Eat.inFarOffFromHome(who)) {
                return Plan.HOME2;
            }
            if (home == null) {
                this.towardYouDat = Eat.whoSome(who, world3);
                if (this.towardYouDat != null) {
                    return Plan.TOWARD_YOU_DAT;
                }
            }
        }
        if (hunt && !who.hunger().goAroundRecently(now2) && !who.getScoreboardTags().contains("голод_без_обхода")) {
            return Plan.GO_AROUND;
        }
        if (this.inVillage(who, world3, false, now2)) {
            return Plan.VILLAGE;
        }
        if (you != null) {
            this.you = you;
            return Plan.ASKED;
        }
        if (nearby == null && hunt) {
            this.towardYouDat = Eat.whoSome(who, world3);
            if (this.towardYouDat != null) {
                return Plan.TOWARD_YOU_DAT;
            }
        }
        return Plan.NOTHING;
    }

    private boolean inVillage(BoryaEntity who, ServerWorld world3, boolean button, long now2) {
        this.foreign = VillagerHome.found(who, world3, button, this.foreignCannotReach, now2);
        return this.foreign != null;
    }

    private static boolean inFarOffFromHome(BoryaEntity who) {
        HomeMemory.Home home = who.home().home();
        return home == null || Math.hypot(who.getX() - home.x(), who.getZ() - home.z()) > 64.0;
    }

    static ServerPlayerEntity nearby(BoryaEntity who, ServerWorld world3) {
        if (who.mine().youUnreachable()) {
            return null;
        }
        ServerPlayerEntity nearest2 = null;
        double nearest = 4096.0;
        for (ServerPlayerEntity p : world3.getPlayers()) {
            double d = p.squaredDistanceTo((Entity)who);
            if (!p.isAlive() || p.isSpectator() || !(d <= nearest)) continue;
            nearest2 = p;
            nearest = d;
        }
        return nearest2;
    }

    private static ServerPlayerEntity whoSome(BoryaEntity who, ServerWorld world3) {
        if (who.mine().youUnreachable()) {
            return null;
        }
        ServerPlayerEntity nearest2 = null;
        double nearest = Double.MAX_VALUE;
        for (ServerPlayerEntity p : world3.getPlayers()) {
            double d = p.squaredDistanceTo((Entity)who);
            if (!p.isAlive() || p.isSpectator() || !(d < nearest)) continue;
            nearest2 = p;
            nearest = d;
        }
        return nearest2;
    }

    private static boolean mayHunt(BoryaEntity who, ServerWorld world3, double sated) {
        return sated < 2.0 || !who.weather().outsideRain() && !Sleep.nights(world3) && !Tiredness.tired(who);
    }

    private static boolean free(BoryaEntity who, double sated) {
        Task task2 = who.tasks().current();
        if (task2 instanceof Eat) {
            return true;
        }
        if (Sleep.timeToSleep(who)) {
            return false;
        }
        if (task2 == null || task2 instanceof NothingToDo || task2 instanceof HomeIdle || task2 instanceof AtEntrance || task2 instanceof Follow || task2 instanceof Hide || task2 instanceof Blocks) {
            return true;
        }
        return sated < (Eat.inFarOffFromHome(who) ? 3.0 : 2.0);
    }

    private static ServerPlayerEntity whomGen(BoryaEntity who, ServerWorld world3, long now2) {
        if (who.angry() || !who.hunger().mayAsked(who, now2) || who.mine().youUnreachable()) {
            return null;
        }
        ServerPlayerEntity nearest2 = null;
        double nearest = 4096.0;
        for (ServerPlayerEntity p : world3.getPlayers()) {
            double d;
            if (!p.isAlive() || p.isSpectator() || !((d = p.squaredDistanceTo((Entity)who)) <= nearest)) continue;
            nearest2 = p;
            nearest = d;
        }
        return nearest2;
    }

    private void leave(BoryaEntity who) {
        if (!who.switched("ходить за мной")) {
            return;
        }
        this.leaveWithButton = true;
        if (!who.hunger().leaveWithButton()) {
            who.hunger().leaveWithButton(true);
            Remark.say2(who, Lines.FOOD_DESCENTS, null);
        }
    }

    static double satiety(BoryaEntity who) {
        return who.meters().value("сытость");
    }

    static boolean bad(ItemStack s) {
        FoodComponent food = s.getItem().getFoodComponent();
        if (food == null || s.getItem() == Items.CHICKEN) {
            return false;
        }
        for (com.mojang.datafixers.util.Pair<StatusEffectInstance, Float> what : food.getStatusEffects()) {
            if (what.getFirst().getEffectType().isBeneficial()) continue;
            return true;
        }
        return false;
    }

    static boolean special(ItemStack s) {
        return s.getItem() == Items.GOLDEN_APPLE || s.getItem() == Items.ENCHANTED_GOLDEN_APPLE || s.getItem() == Items.GOLDEN_CARROT || s.getItem() == Items.CHORUS_FRUIT || s.getItem() == Items.SUSPICIOUS_STEW;
    }

    public static boolean maySelf(ItemStack s) {
        return Food.edible(s) && !Eat.bad(s) && !Eat.special(s);
    }

    static boolean mayFromHand(ItemStack s) {
        return Eat.maySelf(s) || s.getItem() == Items.GOLDEN_CARROT;
    }

    public static ItemStack choice(BoryaEntity who, double sated) {
        Meter satiety = who.meters().get("сытость");
        double place3 = (satiety == null ? 10.0 : satiety.max()) - sated;
        ItemStack best = ItemStack.EMPTY;
        double less = Double.MAX_VALUE;
        Inventory sack = who.bag();
        for (int i = 0; i < sack.size(); ++i) {
            double give;
            ItemStack s = sack.getStack(i);
            if (!Eat.maySelf(s) || !((give = Food.restores(s)) <= place3) || !(give < less)) continue;
            best = s;
            less = give;
        }
        return best;
    }

    static double stock(BoryaEntity who) {
        double all2 = 0.0;
        Inventory sack = who.bag();
        for (int i = 0; i < sack.size(); ++i) {
            ItemStack s = sack.getStack(i);
            if (!Eat.maySelf(s)) continue;
            all2 += Food.restores(s) * (double)s.getCount();
        }
        return all2;
    }

    private void beganExists(BoryaEntity who, ItemStack what) {
        ItemStack held;
        ItemStack notFits;
        this.step2 = Step.FOOD;
        this.food = what;
        this.requestWord = null;
        if (who.foundFood() != null) {
            this.foodSelf = true;
            Remark.say2(who, Lines.FOUND_ATE, null, Set.of("охота"));
        } else if (RAW.contains(what.getItem()) && who.getEntityWorld().random.nextFloat() < 0.3f) {
            Remark.say2(who, Lines.FOOD_RAW, null);
        }
        this.inHand = false;
        this.costume = ItemStack.EMPTY;
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
            this.trip = -1;
        }
        ItemStack itemStack = notFits = (held = who.getMainHandStack()).isEmpty() ? ItemStack.EMPTY : who.stow(held);
        if (notFits.isEmpty()) {
            this.costume = Stacks.copyWithCount(what, 1);
            who.setStackInHand(Hand.MAIN_HAND, this.costume);
            who.setEquipmentDropChance(EquipmentSlot.MAINHAND, 0.0f);
            this.inHand = true;
        } else {
            who.setStackInHand(Hand.MAIN_HAND, notFits);
        }
        this.pause = Settings.get().eatPause();
        this.wait = 0;
        this.chew = 0;
        this.chew2 = Math.max(1, Food.chewTicks(what) - 1);
    }

    private void exists(BoryaEntity who) {
        if (this.food.isEmpty()) {
            this.tookOff(who);
            this.ate(who);
            return;
        }
        if (this.wait < this.pause) {
            ++this.wait;
            if (this.wait == this.pause && this.inHand) {
                who.setCurrentHand(Hand.MAIN_HAND);
            }
            return;
        }
        if (++this.chew < this.chew2) {
            return;
        }
        if (this.inHand && !who.isUsingItem()) {
            this.tookOff(who);
            this.ate(who);
            return;
        }
        if (this.inHand) {
            who.clearActiveItem();
        }
        String name = this.food.getName().getString();
        double give = Food.eat(who.bag(), this.food);
        Meter satiety = who.meters().get("сытость");
        if (satiety != null) {
            satiety.add(give);
        }
        who.tired().ate(who);
        who.getEntityWorld().playSound(null, who.getX(), who.getY(), who.getZ(), SoundEvents.ENTITY_PLAYER_BURP, SoundCategory.NEUTRAL, 0.4f, 1.0f);
        McFriend.LOGGER.info("Боря: съел {} — сытости прибыло {}, теперь {}", new Object[]{name, String.format(Locale.ROOT, "%.1f", give), String.format(Locale.ROOT, "%.1f", Eat.satiety(who))});
        this.tookOff(who);
        this.ate(who);
    }

    private void ate(BoryaEntity who) {
        ServerWorld world3;
        World world;
        ItemStack more;
        double sated = Eat.satiety(who);
        if (this.thank) {
            this.thank = false;
            Remark.say2(who, this.own ? Lines.FOOD_MY_THANKS : Lines.FOOD_THANKS, null);
        }
        if (sated >= 5.0 && who.hunger().leaveWithButton()) {
            who.hunger().leaveWithButton(false);
            who.hunger().ateWithButton(who.switched("ходить за мной"));
        }
        ItemStack itemStack = more = sated < 7.0 ? Eat.choice(who, sated) : ItemStack.EMPTY;
        if (!more.isEmpty()) {
            this.beganExists(who, more);
            return;
        }
        if (this.hunt2 && (world = who.getEntityWorld()) instanceof ServerWorld && this.huntFar(who, world3 = (ServerWorld)world, world3.getTime())) {
            return;
        }
        this.ended = true;
    }

    private void tookOff(BoryaEntity who) {
        this.food = ItemStack.EMPTY;
        if (!this.inHand) {
            return;
        }
        this.inHand = false;
        if (who.getMainHandStack() == this.costume) {
            who.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            who.setEquipmentDropChance(EquipmentSlot.MAINHAND, 2.0f);
        } else {
            Inventory sack = who.bag();
            for (int i = 0; i < sack.size(); ++i) {
                if (sack.getStack(i) != this.costume) continue;
                sack.setStack(i, ItemStack.EMPTY);
                break;
            }
        }
        this.costume = ItemStack.EMPTY;
    }

    static BlockPos chestGreyHaired(BoryaEntity who, ServerWorld world3, int far) {
        HomeMemory.Home home = who.home().home();
        if (home == null || Math.hypot(who.getX() - home.x(), who.getZ() - home.z()) > (double)(far + 24)) {
            return null;
        }
        int cx = MathHelper.floor((double)home.x());
        int cz = MathHelper.floor((double)home.z());
        BlockPos best2 = null;
        double nearest = (double)far * (double)far;
        for (BlockPos p : BlockPos.iterate((int)(cx - 24), (int)(home.lower() - 1), (int)(cz - 24), (int)(cx + 24), (int)(home.top() + 1), (int)(cz + 24))) {
            Inventory boxN;
            double d;
            if (!world3.canSetBlock(p) || !(world3.getBlockState(p).getBlock() instanceof ChestBlock) || net.donila.friend.box.Box.trapped((World)world3, p) || !BoryaBed.inHome(home, p) || (d = who.squaredDistanceTo(Vec3d.ofCenter((Vec3i)p))) > nearest || (boxN = net.donila.friend.box.Box.at((World)world3, p)) == null || !net.donila.friend.box.Box.has(boxN, Eat::maySelf)) continue;
            best2 = p.toImmutable();
            nearest = d;
        }
        return best2;
    }

    private void towardChest(BoryaEntity who, ServerWorld world3, long now2) {
        if (this.chest == null) {
            this.ended = true;
            return;
        }
        if (this.step2 == Step.TOWARD_CHEST) {
            if (!this.alongWillReach(who, this.chest, 1.8)) {
                if (this.foreign != null && now2 - this.stepWith > 300L) {
                    McFriend.LOGGER.info("Боря: голоден — до сундука в доме жителя {} не дошёл за 15 с, 5 минут к нему не иду", this.chest.toShortString());
                    this.foreignCannotReach.put(this.chest.asLong(), now2 + 6000L);
                    this.ended = true;
                } else if (now2 - this.stepWith > 1200L) {
                    McFriend.LOGGER.info("Боря: голоден — до сундука {} не дошёл", this.chest.toShortString());
                    this.ended = true;
                }
                return;
            }
            if (this.foreign != null && !this.foreign.your() && !this.willSayForeign) {
                this.willSayForeign = true;
                Remark.say2(who, Lines.FOOD_VILLAGER, null);
            }
            who.stop();
            this.trip = -1;
            net.donila.friend.box.Box.open((World)world3, this.chest);
            this.opens = this.chest;
            this.look2(who, Vec3d.ofCenter((Vec3i)this.chest));
            this.step2 = Step.CHEST;
            this.pauseTo = now2 + 10L;
            return;
        }
        this.look2(who, Vec3d.ofCenter((Vec3i)this.chest));
        if (now2 < this.pauseTo) {
            return;
        }
        if (!this.take) {
            this.takeRides(who, world3);
            who.swingHand(Hand.MAIN_HAND);
            this.take = true;
            this.pauseTo = now2 + 10L;
            return;
        }
        net.donila.friend.box.Box.close((World)world3, this.chest);
        this.opens = null;
        this.look2(who, null);
        this.ate(who);
    }

    private void takeRides(BoryaEntity who, ServerWorld world3) {
        Inventory boxN = net.donila.friend.box.Box.at((World)world3, this.chest);
        if (boxN == null) {
            return;
        }
        double exists = Eat.stock(who);
        ArrayList<Integer> place2 = new ArrayList<Integer>();
        for (int i2 = 0; i2 < boxN.size(); ++i2) {
            if (!Eat.maySelf(boxN.getStack(i2))) continue;
            place2.add(i2);
        }
        place2.sort(Comparator.comparingDouble(i -> Food.restores(boxN.getStack(i.intValue()))));
        int take = 0;
        Iterator iterator = place2.iterator();
        while (iterator.hasNext()) {
            int i3 = (Integer)iterator.next();
            ItemStack stack = boxN.getStack(i3);
            while (exists < 10.0 && !stack.isEmpty()) {
                ItemStack one = stack.split(1);
                if (!who.stow(one).isEmpty()) {
                    stack.increment(1);
                    exists = 10.0;
                    break;
                }
                exists += Food.restores(one);
                ++take;
            }
            boxN.setStack(i3, stack.isEmpty() ? ItemStack.EMPTY : stack);
            if (!(exists >= 10.0)) continue;
            break;
        }
        boxN.markDirty();
        McFriend.LOGGER.info("Боря: голоден — взял из сундука {} шт. еды, в кармане на {} сытости", take, String.format(Locale.ROOT, "%.1f", Eat.stock(who)));
    }

    static boolean fit(AnimalEntity a) {
        EntityType tr = a.getType();
        return (tr == EntityType.COW || tr == EntityType.PIG || tr == EntityType.CHICKEN || tr == EntityType.SHEEP) && a.isAlive() && !a.isBaby() && !a.hasCustomName() && !a.isLeashed();
    }

    private AnimalEntity foundBeast(BoryaEntity who, ServerWorld world3, int far, long now2) {
        this.cannotReach2.values().removeIf(to -> to < now2);
        this.pen3.values().removeIf(z2 -> z2.to() < now2);
        AnimalEntity best2 = null;
        double nearest = (double)far * (double)far;
        for (AnimalEntity a : world3.getEntitiesByClass(AnimalEntity.class, who.getBoundingBox().expand((double)far, 8.0, (double)far), Eat::fit)) {
            double d = who.squaredDistanceTo((Entity)a);
            if (this.inWater.contains(a.getUuid())) {
                if (a.isTouchingWater()) continue;
                this.inWater.remove(a.getUuid());
            }
            if (d > nearest || this.cannotReach2.containsKey(a.getUuid()) || this.inPen(world3, a, now2)) continue;
            best2 = a;
            nearest = d;
        }
        return best2;
    }

    private boolean inPen(ServerWorld world3, AnimalEntity a, long now2) {
        Pen was = this.pen3.get(a.getUuid());
        if (was != null && was.where().getManhattanDistance((Vec3i)a.getBlockPos()) <= 2) {
            return was.yes();
        }
        boolean yes = Eat.pen2(world3, a.getBlockPos());
        this.pen3.put(a.getUuid(), new Pen(yes, a.getBlockPos(), now2 + 600L));
        McFriend.LOGGER.info("Боря: голоден — {} {}: {}", new Object[]{a.getName().getString(), a.getBlockPos().toShortString(), yes ? "в загоне, не трогаю" : "не в загоне"});
        return yes;
    }

    static boolean pen2(ServerWorld world3, BlockPos startN) {
        ArrayDeque<BlockPos> queue = new ArrayDeque<BlockPos>();
        HashSet<Long> were = new HashSet<Long>();
        queue.add(startN);
        were.add(startN.asLong());
        boolean fence = false;
        int cell2 = 0;
        while (!queue.isEmpty()) {
            BlockPos p = (BlockPos)queue.poll();
            if (Math.abs(p.getX() - startN.getX()) > 16 || Math.abs(p.getZ() - startN.getZ()) > 16 || ++cell2 > 400) {
                return false;
            }
            for (Direction sides : Direction.Type.HORIZONTAL) {
                BlockPos q = p.offset(sides);
                if (!were.add(q.asLong())) continue;
                if (!world3.canSetBlock(q)) {
                    return true;
                }
                BlockState feet = world3.getBlockState(q);
                if (Eat.fence(feet) || Eat.fence(world3.getBlockState(q.up()))) {
                    fence = true;
                    continue;
                }
                if (!feet.getCollisionShape((BlockView)world3, q).isEmpty()) continue;
                queue.add(q);
            }
        }
        return fence;
    }

    private static boolean fence(BlockState s) {
        return s.getBlock().isIn(BlockTags.FENCES) || s.getBlock().isIn(BlockTags.WALLS) || s.getBlock().isIn(BlockTags.FENCE_GATES);
    }

    private void takeWeapon(BoryaEntity who) {
        if (!Gear.bestSword(who).isEmpty()) {
            who.gear().tookOutSword(who, null);
            return;
        }
        ItemStack axe = Axes.best2(who);
        if (axe.isEmpty() || axe == who.getMainHandStack()) {
            return;
        }
        Inventory sack = who.bag();
        for (int i = 0; i < sack.size(); ++i) {
            if (sack.getStack(i) != axe) continue;
            sack.setStack(i, who.getMainHandStack());
            who.setStackInHand(Hand.MAIN_HAND, axe);
            this.byTakeAxe = true;
            return;
        }
    }

    private void hunt(BoryaEntity who, ServerWorld world3, long now2) {
        AnimalEntity z2 = this.beast;
        if (z2 == null) {
            this.ended = true;
            return;
        }
        if (!z2.isAlive()) {
            if (z2.getAttacker() == who) {
                McFriend.LOGGER.info("Боря: голоден — добыл {}", z2.getName().getString());
                Remark.say2(who, Lines.FOOD_MINES, this.huntWhose);
                this.nearestToward = Double.MAX_VALUE;
                this.nearestIn = now2;
                this.whereKilled = z2.getPos();
                this.step2 = Step.PICKS_UP;
                this.stepWith = now2;
                Vec3d there2 = this.whereKilled;
                who.wanted(WANTED, e -> e.getPos().squaredDistanceTo(there2) < 64.0 && Eat.withHunt(e.getStack()), now2 + 400L + 40L);
                return;
            }
            this.beast = null;
            if (!this.huntFar(who, world3, now2)) {
                this.ended = true;
            }
            return;
        }
        if (now2 - this.stepWith > 600L) {
            McFriend.LOGGER.info("Боря: голоден — {} не догнать, бросаю", z2.getName().getString());
            Remark.say2(who, Lines.FOOD_BY_RUN, null);
            this.asked2(Lines.FOOD_HUNT_NOT_LEFT_PLACE, now2 + 600L);
            this.cannotReach2.put(z2.getUuid(), now2 + 1200L);
            this.ended = true;
            return;
        }
        who.gear().fightHim(who);
        this.look2(who, z2);
        if ((double)who.distanceTo((Entity)z2) > 2.6 || !who.canSee((Entity)z2)) {
            this.caughtUp(who, world3, z2, now2);
            return;
        }
        this.notSteppedTo = 0;
        this.byShoreWith = -1L;
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
            this.trip = -1;
        }
        if (now2 >= this.readyIn) {
            this.hit(who, z2, now2);
        }
    }

    private void caughtUp(BoryaEntity who, ServerWorld world3, AnimalEntity z2, long now2) {
        boolean stands;
        BlockPos there2 = z2.getBlockPos();
        boolean leave2 = this.whereTo == null || there2.getSquaredDistance((Vec3i)this.whereTo) > 2.25;
        boolean bl = stands = this.trip < 0 || who.trip() != this.trip;
        if (z2.isTouchingWater() && stands && this.whereTo != null && !who.isTouchingWater()) {
            this.trip = -1;
            if (this.byShoreWith < 0L) {
                this.byShoreWith = now2;
                McFriend.LOGGER.info("Боря: голоден — {} {} в воде, с берега не достаю, смотрю пару секунд", z2.getName().getString(), z2.getBlockPos().toShortString());
            }
            if (now2 - this.byShoreWith < 40L) {
                return;
            }
            this.byShoreWith = -1L;
            McFriend.LOGGER.info("Боря: голоден — {} {} в воде, с берега не достать, бросаю, пока не выйдет на сушу", z2.getName().getString(), z2.getBlockPos().toShortString());
            this.inWater.add(z2.getUuid());
            Remark.say2(who, Lines.FOOD_BEAST_IN_WATER, null);
            if (!this.huntFar(who, world3, now2)) {
                this.ended = true;
            }
            return;
        }
        this.byShoreWith = -1L;
        if (this.trip >= 0 && who.trip() != this.trip) {
            this.trip = -1;
            if (z2.isTouchingWater()) {
                McFriend.LOGGER.info("Боря: голоден — {} {} в воде, с берега не достать, бросаю, пока не выйдет на сушу", z2.getName().getString(), z2.getBlockPos().toShortString());
                this.inWater.add(z2.getUuid());
                Remark.say2(who, Lines.FOOD_BEAST_IN_WATER, null);
                if (!this.huntFar(who, world3, now2)) {
                    this.ended = true;
                }
                return;
            }
            if (!leave2 && ++this.notSteppedTo >= 2) {
                McFriend.LOGGER.info("Боря: голоден — до {} {} не дойти, бросаю", z2.getName().getString(), there2.toShortString());
                this.notTookOut(who, z2, now2);
                this.cannotReach2.put(z2.getUuid(), now2 + 1200L);
                if (!this.huntFar(who, world3, now2)) {
                    this.ended = true;
                }
                return;
            }
            leave2 = true;
        }
        if (leave2 && now2 - this.sentOffIn >= 10L) {
            this.sentOffIn = now2;
            this.whereTo = there2;
            who.hurry(true);
            who.swimming(false);
            who.building3(z2.getY() - who.getY() >= 1.0);
            who.caughtUp((double)who.distanceTo((Entity)z2) > 6.0);
            if (who.WalkTo(there2)) {
                this.trip = who.trip();
            }
        }
    }

    private ServerPlayerEntity whoTookAway(ServerWorld world3, List<ItemEntity> lying) {
        ServerPlayerEntity tookAway = null;
        HashSet<UUID> exists = new HashSet<UUID>();
        for (ItemEntity e : lying) {
            exists.add(e.getUuid());
        }
        Iterator<Map.Entry<UUID, ItemEntity>> it = this.mines2.entrySet().iterator();
        block1: while (it.hasNext()) {
            Map.Entry<UUID, ItemEntity> was = it.next();
            if (exists.contains(was.getKey())) continue;
            it.remove();
            ItemEntity e = was.getValue();
            if (tookAway != null) continue;
            Item what = e.getStack().getItem();
            for (ServerPlayerEntity you : world3.getPlayers()) {
                Map<Item, Integer> was2 = this.wasTowardYou.get(you.getUuid());
                if (you.isSpectator() || !(you.getPos().distanceTo(e.getPos()) <= 3.0) || was2 == null || you.inventory.count(what) <= was2.getOrDefault(what, 0)) continue;
                tookAway = you;
                continue block1;
            }
        }
        for (ItemEntity e : lying) {
            if (this.mines2.putIfAbsent(e.getUuid(), e) != null) continue;
            Item what = e.getStack().getItem();
            for (ServerPlayerEntity you : world3.getPlayers()) {
                if (!((double)you.distanceTo((Entity)e) <= 32.0)) continue;
                this.wasTowardYou.computeIfAbsent(you.getUuid(), toward -> new HashMap()).putIfAbsent(what, you.inventory.count(what));
            }
        }
        return tookAway;
    }

    private void hit(BoryaEntity who, AnimalEntity z2, long now2) {
        float STRENGTH;
        this.readyIn = now2 + 12L;
        who.swingHand(Hand.MAIN_HAND);
        ItemStack hand = who.getMainHandStack();
        boolean weapon = Gear.tierSword(hand) > 0 || Axes.tier(hand) > 0;
        float f = STRENGTH = weapon ? Gear.damage(hand, (Entity)z2) : 2.0f;
        if (z2.damage(DamageSource.mob((LivingEntity)who), STRENGTH)) {
            who.onAttacking((Entity)z2);
            who.playSound(weapon ? SoundEvents.ENTITY_PLAYER_ATTACK_STRONG : SoundEvents.ENTITY_PLAYER_ATTACK_WEAK, 1.0f, 1.0f);
            if (weapon) {
                hand.damage(1, who.getEntityWorld().random, null);
            }
        }
    }

    static boolean withHunt(ItemStack s) {
        return Food.edible(s) || s.getItem() == Items.LEATHER || s.getItem() == Items.FEATHER || s.getItem().isIn(ItemTags.WOOL);
    }

    private void picksUp(BoryaEntity who, ServerWorld world3, long now2) {
        ItemEntity nearest;
        List<ItemEntity> lying = world3.getEntitiesByClass(ItemEntity.class, new Box(new BlockPos(this.whereKilled)).expand(8.0), e -> e.isAlive() && Eat.withHunt(e.getStack()));
        ServerPlayerEntity tookAway = this.whoTookAway(world3, lying);
        if (tookAway != null) {
            McFriend.LOGGER.info("Боря: голоден — ты подобрал мою добычу, прошу назад");
            who.bubble().breakOff(this.huntWhose);
            who.notWanted(WANTED);
            this.look2(who, null);
            this.you = tookAway;
            this.own = true;
            this.askedQuestion = false;
            this.reminded = false;
            this.step2 = Step.ASKED;
            this.stepWith = now2;
            this.mines2.clear();
            this.wasTowardYou.clear();
            return;
        }
        boolean pulled = false;
        for (ItemEntity e2 : lying) {
            if (!e2.isAlive() || !e2.isTouchingWater() || Pickup.tookOut2(who, e2) || !((double)e2.distanceTo((Entity)who) <= 4.0) || !who.canSee((Entity)e2) || !who.pull(e2)) continue;
            McFriend.LOGGER.info("Боря: голоден — добыча {} на воде в {} бл: притянул к себе", e2.getStack().getName().getString(), String.format(Locale.ROOT, "%.1f", Float.valueOf(e2.distanceTo((Entity)who))));
            pulled = true;
        }
        if (pulled) {
            lying = lying.stream().filter(Entity::isAlive).toList();
        }
        if ((nearest = (ItemEntity)lying.stream().min(Comparator.comparingDouble(e -> e.squaredDistanceTo((Entity)who))).orElse(null)) != null && !Pickup.tookOut2(who, nearest)) {
            double d3 = nearest.distanceTo((Entity)who);
            if (d3 < this.nearestToward - 0.5) {
                this.nearestToward = d3;
                this.nearestIn = now2;
            } else if (now2 - this.nearestIn > 100L) {
                McFriend.LOGGER.info("Боря: голоден — к добыче {} не подойти 5 с, бросаю{}", nearest.getBlockPos().toShortString(), (nearest.isTouchingWater() ? " (в воде)" : ""));
                if (nearest.isTouchingWater()) {
                    Remark.say2(who, Lines.FOOD_MEAT_IN_WATER, null);
                }
                lying = List.of();
            }
        }
        if (lying.isEmpty() || now2 - this.stepWith > 400L) {
            who.notWanted(WANTED);
            this.look2(who, null);
            this.hunt2 = true;
            this.ate(who);
            return;
        }
        ItemEntity nearest2 = lying.get(0);
        for (ItemEntity e3 : lying) {
            if (!(e3.squaredDistanceTo((Entity)who) < nearest2.squaredDistanceTo((Entity)who))) continue;
            nearest2 = e3;
        }
        this.look2(who, nearest2);
        if (Pickup.tookOut2(who, nearest2)) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
                this.trip = -1;
            }
            return;
        }
        if (now2 - this.sentOffIn >= 20L && (who.goalsMove() == null || this.whereTo == null || nearest2.getBlockPos().getSquaredDistance((Vec3i)this.whereTo) > 2.25)) {
            this.sentOffIn = now2;
            this.whereTo = nearest2.getBlockPos();
            if (who.WalkTo(nearest2.getBlockPos())) {
                this.trip = who.trip();
            }
        }
    }

    private boolean huntFar(BoryaEntity who, ServerWorld world3, long now2) {
        if (Eat.stock(who) >= 10.0 || !Eat.mayHunt(who, world3, Eat.satiety(who))) {
            return false;
        }
        AnimalEntity more = this.foundBeast(who, world3, who.switched("ходить за мной") ? 16 : 64, now2);
        if (more == null) {
            return false;
        }
        this.beast = more;
        this.step2 = Step.HUNT;
        this.stepWith = now2;
        this.whereTo = null;
        this.notSteppedTo = 0;
        this.byShoreWith = -1L;
        this.trip = -1;
        this.takeWeapon(who);
        return true;
    }

    private void beganGoAround(BoryaEntity who, ServerWorld world3) {
        this.goAroundYou = Eat.nearby(who, world3);
        this.goAroundWith = this.goAroundYou != null ? this.goAroundYou.getPos() : who.getPos();
        Vec3d toward = who.getPos().subtract(this.goAroundWith);
        this.goAroundCorner = toward.multiply(1.0, 0.0, 1.0).lengthSquared() < 1.0 ? who.getEntityWorld().random.nextDouble() * Math.PI * 2.0 : Math.atan2(toward.z, toward.x);
        this.goAroundPoint = 0;
        this.trip = -1;
        McFriend.LOGGER.info("Боря: голоден — зверей в {} бл нет, обхожу округу {}", 64, (this.goAroundYou != null ? "вокруг тебя" : "вокруг себя"));
    }

    private void goAround(BoryaEntity who, ServerWorld world3, long now2) {
        double d3;
        Vec3d center;
        double radius;
        double corner2;
        BlockPos whereTo;
        if (this.beastAlongPath(who, world3, now2, false)) {
            return;
        }
            if (this.goAroundPoint >= 8) {
                who.hunger().goAround(now2);
                McFriend.LOGGER.info("Боря: голоден — обошёл округу, зверей нет");
                this.asked2(Lines.FOOD_GO_AROUND, now2 + 600L);
                this.ended = true;
                return;
            }
        if (this.trip >= 0) {
            boolean go2 = who.trip() == this.trip;
            // Оба перехода CFR вели к далёко = false.
            boolean far = this.goAroundYou != null && this.goAroundYou.isAlive() && this.goAroundYou.getEntityWorld() == world3 && who.distanceTo((Entity)this.goAroundYou) > 64.0 * (this.goAroundWidth ? 2.0 : 1.0);
            boolean stands = false;
            if (go2 && now2 - this.pointCheck >= 60L) {
                d3 = who.getPos().distanceTo(Vec3d.ofBottomCenter((Vec3i)this.pointWhereTo));
                stands = d3 > this.pointWas - 2.0;
                this.pointWas = d3;
                this.pointCheck = now2;
            }
            if (go2 && !far && !stands && now2 - this.pointWith < 600L) {
                return;
            }
            if (go2) {
                who.stop();
            }
            if (far || stands) {
                McFriend.LOGGER.info("Боря: голоден — обход: к точке {} {}, дальше", (this.goAroundPoint + 1), (far != false ? "ушёл бы от тебя дальше 64" : "не подойти"));
            }
            this.trip = -1;
            ++this.goAroundPoint;
            return;
        }
        boolean aroundYou = this.goAroundYou != null && this.goAroundYou.isAlive() && this.goAroundYou.getEntityWorld() == world3;
        center = aroundYou != false ? this.goAroundYou.getPos() : this.goAroundWith;
        radius = (this.goAroundYou != null ? 48.0 : 64.0) * (this.goAroundWidth != false ? 2.0 : 1.0);
        corner2 = this.goAroundCorner + (double)this.goAroundPoint * 0.7853981633974483;
        whereTo = null;
        for (double r : new double[]{radius, radius - 12.0, radius - 24.0, radius + 12.0}) {
            whereTo = Eat.onPrepGround(world3, MathHelper.floor((double)(center.x + Math.cos(corner2) * r)), MathHelper.floor((double)(center.z + Math.sin(corner2) * r)));
            if (whereTo != null) break;
        }
        if (whereTo == null) {
            McFriend.LOGGER.info("Боря: голоден — обход: точка {} из {} в воде, в лаве или не загружена, дальше", (this.goAroundPoint + 1), 8);
            ++this.goAroundPoint;
            return;
        }
        McFriend.LOGGER.info("Боря: голоден — обход: точка {} из {}, {}", new Object[]{this.goAroundPoint + 1, 8, whereTo.toShortString()});
        who.hurry(false);
        who.swimming(false);
        who.building3(false);
        if (who.WalkTo(whereTo)) {
            this.trip = who.trip();
            this.pointWith = now2;
            this.pointWhereTo = whereTo;
            this.pointWas = who.getPos().distanceTo(Vec3d.ofBottomCenter((Vec3i)whereTo));
            this.pointCheck = now2;
        } else {
            ++this.goAroundPoint;
        }
    }

    private void home2(BoryaEntity who, ServerWorld world3, long now2) {
        HomeMemory.Home home = who.home().home();
        if (home == null || now2 - this.stepWith > 6000L || Math.hypot(who.getX() - home.x(), who.getZ() - home.z()) <= 48.0) {
            this.ended = true;
            return;
        }
        if (this.beastAlongPath(who, world3, now2, true)) {
            return;
        }
        this.goFar(who, new BlockPos((double)home.x(), (double)(home.lower() + 1), (double)home.z()), now2);
    }

    private void towardYouDat(BoryaEntity who, ServerWorld world3, long now2) {
        ServerPlayerEntity you = this.towardYouDat;
        if (you == null || !you.isAlive() || you.getEntityWorld() != world3 || you.isSpectator() || now2 - this.stepWith > 6000L || (double)who.distanceTo((Entity)you) <= 48.0 || who.mine().youUnreachable()) {
            this.ended = true;
            return;
        }
        if (this.beastAlongPath(who, world3, now2, true)) {
            return;
        }
        this.goFar(who, you.getBlockPos(), now2);
    }

    private void goFar(BoryaEntity who, BlockPos whereTo, long now2) {
        boolean go2;
        boolean bl = go2 = this.trip >= 0 && who.trip() == this.trip;
        if (go2 && (this.whereTo == null || this.whereTo.getSquaredDistance((Vec3i)whereTo) < 64.0) || now2 - this.sentOffIn < 40L) {
            return;
        }
        this.sentOffIn = now2;
        this.whereTo = whereTo;
        who.hurry(true);
        who.swimming(true);
        who.building3(false);
        if (who.WalkTo(whereTo)) {
            this.trip = who.trip();
        }
    }

    private boolean beastAlongPath(BoryaEntity who, ServerWorld world3, long now2, boolean hurries) {
        if (!((now2 - this.stepWith) % 20L == 0L && (Eat.mayHunt(who, world3, Eat.satiety(who)) || hurries && Eat.satiety(who) < 3.0))) {
            return false;
        }
        AnimalEntity z2 = this.foundBeast(who, world3, 64, now2);
        if (z2 == null) {
            return false;
        }
        McFriend.LOGGER.info("Боря: голоден — по пути нашёл {} {}, охочусь", z2.getName().getString(), z2.getBlockPos().toShortString());
        if (who.canSee((Entity)z2)) {
            Remark.say2(who, Lines.FOOD_NOTICED, null);
        }
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        this.beast = z2;
        this.step2 = Step.HUNT;
        this.stepWith = now2;
        this.whereTo = null;
        this.notSteppedTo = 0;
        this.trip = -1;
        this.leave(who);
        this.takeWeapon(who);
        return true;
    }

    private static BlockPos onPrepGround(ServerWorld world3, int x, int z) {
        BlockPos lower = new BlockPos(x, 0, z);
        if (!world3.isChunkLoaded(lower)) {
            return null;
        }
        BlockPos feet = new BlockPos(x, world3.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z), z);
        if (!world3.getFluidState(feet).isEmpty() || !world3.getFluidState(feet.down()).isEmpty() || Terrain.burning((BlockView)world3, feet.down())) {
            return null;
        }
        return feet;
    }

    private void asked2(BoryaEntity who, ServerWorld world3, long now2) {
        ServerPlayerEntity you = this.you;
        if (you == null || !you.isAlive() || you.getEntityWorld() != world3 || you.isSpectator()) {
            this.ended = true;
            return;
        }
        if (who.mine().youUnreachable()) {
            McFriend.LOGGER.info("Боря: голоден — ты в шахте, вниз просить не иду");
            who.hunger().notWait();
            if (this.askedQuestion) {
                who.hunger().didNotAsk();
            }
            this.ended = true;
            return;
        }
        long to = this.takeTo;
        for (BoryaEntity.PickedUp p : who.picksUp()) {
            if (p.whenName() <= this.takeTo) continue;
            to = Math.max(to, p.whenName());
            if (p.offFrom() != you) continue;
            if (this.atOnce.isEmpty()) {
                this.atOnceWith = now2;
            }
            this.atOnce.add(p);
        }
        this.takeTo = to;
        if (!this.atOnce.isEmpty()) {
            BoryaEntity.PickedUp answer = Eat.answer(this.atOnce);
            if (!Eat.mayFromHand(answer.what()) && now2 - this.atOnceWith < 80L && Eat.foodInPlace(who, world3, you, this.atOnce, now2)) {
                this.wait2(who, world3, you, now2);
                return;
            }
            if (this.atOnce.size() > 1) {
                McFriend.LOGGER.info("Боря: голоден — ты кинул разом {} вещей: отвечаю на {}, прочее молча себе", this.atOnce.size(), answer.what().getName().getString());
            }
            this.atOnce.clear();
            if (this.askedQuestion || this.reminded || Eat.mayFromHand(answer.what()) || answer.what().getItem() == Items.GOLDEN_APPLE || answer.what().getItem() == Items.ENCHANTED_GOLDEN_APPLE) {
                this.askedQuestion = false;
                who.hunger().notWait();
                this.far2(who, you, answer.what(), now2);
                return;
            }
        }
        if (!this.askedQuestion) {
            Identifier kind;
            double d = who.distanceTo((Entity)you);
            if (d > 80.0 || now2 - this.stepWith > 1200L) {
                this.ended = true;
                return;
            }
            if (d <= 10.0) {
                this.nearbyAsked = true;
            } else if (d > 16.0) {
                this.nearbyAsked = false;
            }
            if (this.notNearest(who, you, now2) && Teleport.towardYouDatNoRoad(who, (PlayerEntity)you, "голоден, иду просить еду")) {
                this.nearestWith = -1L;
                return;
            }
            if (!this.nearbyAsked) {
                this.alongWillReach(who, you.getBlockPos(), 3.0);
                return;
            }
            if (!Sights.sawYouDat((Entity)who, (Entity)you)) {
                BlockPos fromWhere = Sights.fromWhereSaw(who, (Entity)you);
                this.alongWillReach(who, fromWhere != null ? fromWhere : you.getBlockPos(), fromWhere != null ? 1.0 : 3.0);
                return;
            }
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
                this.trip = -1;
            }
            this.look2(who, you);
            if (who.bubble().say() && now2 - this.stepWith < 100L) {
                return;
            }
            kind = this.own ? Lines.FOOD_MY : (this.reminded ? Lines.FOOD_REMINDED : this.requestWord(who, now2));
            if (!Remark.say2(who, kind, this)) {
                who.bubble().say2(Eat.phrase(who, kind), "спокойно", this);
            }
            this.askedQuestion = true;
            this.askedQuestionIn = now2;
            this.waitTo = now2 + (long)(this.reminded ? 30 : 10) * 20L;
            who.hunger().wait2(you.getUuid());
            who.hunger().asked(now2);
            McFriend.LOGGER.info("Боря: голоден — прошу у тебя еду ({}), жду ответа колесом", kind.getPath());
            return;
        }
        if (who.weather().outsideRain() && !who.weather().inSheltered()) {
            McFriend.LOGGER.info("Боря: голоден — пошёл дождь, ждать ответа не стал, прячусь");
            who.hunger().notWait();
            who.hunger().didNotAsk();
            this.ended = true;
            return;
        }
        boolean no = who.hunger().answerNo2();
        if (no || now2 > this.waitTo) {
            if (!(no || this.reminded || this.own)) {
                McFriend.LOGGER.info("Боря: голоден — ты промолчал, напоминаю");
                this.reminded = true;
                this.askedQuestion = false;
                this.stepWith = now2 - 100L;
                return;
            }
            McFriend.LOGGER.info("Боря: голоден — ты {}", (no ? "ответил «Нет»" : "промолчал"));
            who.hunger().notWait();
            if (this.own) {
                Remark.say2(who, Lines.FOOD_MY_NO, null);
                who.pouts((PlayerEntity)you, now2 + 1200L);
                who.hurtBehindMines(now2 + 1200L);
            } else {
                Remark.say2(who, Lines.FOOD_WELL_THEN_ALRIGHT, null);
            }
            this.ended = true;
            return;
        }
        this.wait2(who, world3, you, now2);
    }

    static String phrase(BoryaEntity who, Identifier kind) {
        Lines.Phrase f = Lines.aboutIt(kind, (Entity)who, who.met(), who.getEntityWorld().random);
        if (!f.empty()) {
            return f.text();
        }
        return Lines.FOOD_REMINDED.equals(kind) ? "дай пожалуйста еды чувак" : "есть что поесть?";
    }

    private void wait2(BoryaEntity who, ServerWorld world3, ServerPlayerEntity you, long now2) {
        ItemEntity thing2 = Eat.throwName3(who, world3, you);
        if (thing2 == null) {
            this.look2(who, you);
            if (who.switched("ходить за мной")) {
                if (this.alongWillReach(who, you.getBlockPos(), 3.0) && this.trip >= 0 && who.trip() == this.trip) {
                    who.stop();
                    this.trip = -1;
                }
                return;
            }
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
                this.trip = -1;
            }
            return;
        }
        ++this.waitTo;
        this.look2(who, thing2);
        if (Pickup.tookOut2(who, thing2)) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
                this.trip = -1;
            }
            return;
        }
        if (now2 - this.sentOffIn >= 20L && (who.goalsMove() == null || this.whereTo == null || thing2.getBlockPos().getSquaredDistance((Vec3i)this.whereTo) > 2.25)) {
            this.sentOffIn = now2;
            this.whereTo = thing2.getBlockPos();
            if (who.WalkTo(thing2.getBlockPos())) {
                this.trip = who.trip();
            }
        }
    }

    private static ItemEntity throwName3(BoryaEntity who, ServerWorld world3, ServerPlayerEntity you) {
        ItemEntity nearest2 = null;
        for (ItemEntity e2 : world3.getEntitiesByClass(ItemEntity.class, who.getBoundingBox().expand(8.0), e -> e.isAlive() && ItemOwner.of(e) == you && Pickup.lying(e) && !who.flowerTrash((ItemEntity)e))) {
            if (nearest2 != null && !(e2.squaredDistanceTo((Entity)who) < nearest2.squaredDistanceTo((Entity)who))) continue;
            nearest2 = e2;
        }
        return nearest2;
    }

    private static BoryaEntity.PickedUp answer(List<BoryaEntity.PickedUp> atOnce) {
        for (BoryaEntity.PickedUp p : atOnce) {
            if (!Eat.mayFromHand(p.what())) continue;
            return p;
        }
        for (BoryaEntity.PickedUp p : atOnce) {
            if (!(p.what().getItem() == Items.GOLDEN_APPLE) && !(p.what().getItem() == Items.ENCHANTED_GOLDEN_APPLE)) continue;
            return p;
        }
        return atOnce.get(0);
    }

    private static boolean foodInPlace(BoryaEntity who, ServerWorld world3, ServerPlayerEntity you, List<BoryaEntity.PickedUp> atOnce, long now2) {
        long with = Long.MAX_VALUE;
        long along = Long.MIN_VALUE;
        for (BoryaEntity.PickedUp p : atOnce) {
            with = Math.min(with, p.throwName3());
            along = Math.max(along, p.throwName3());
        }
        for (ItemEntity e2 : world3.getEntitiesByClass(ItemEntity.class, who.getBoundingBox().expand(8.0), e -> e.isAlive() && ItemOwner.of(e) == you && Eat.mayFromHand(e.getStack()))) {
            long throwName = now2 - (long)e2.getItemAge();
            if (throwName < with - 30L || throwName > along + 30L) continue;
            return true;
        }
        return false;
    }

    private void far2(BoryaEntity who, ServerPlayerEntity you, ItemStack far2, long now2) {
        if (Food.brew(far2)) {
            return;
        }
        McFriend.LOGGER.info("Боря: голоден — ты дал {}", far2.getName().getString());
        if (Eat.mayFromHand(far2)) {
            ItemStack inSack = Eat.inSack(who, far2);
            if (!inSack.isEmpty()) {
                this.thank = true;
                this.beganExists(who, inSack);
                return;
            }
            Remark.say2(who, this.own ? Lines.FOOD_MY_THANKS : Lines.FOOD_THANKS, null);
            this.ended = true;
            return;
        }
        if (far2.getItem() == Items.GOLDEN_APPLE || far2.getItem() == Items.ENCHANTED_GOLDEN_APPLE) {
            if (!Remark.say2(who, Lines.FOOD_GOLD_IN_PLACE, this)) {
                who.bubble().say2(Eat.phrase(who, Lines.FOOD_REMINDED), "спокойно", this);
            }
            this.reminded = true;
            this.askedQuestion = true;
            this.askedQuestionIn = now2;
            this.waitTo = now2 + 600L;
            who.hunger().wait2(you.getUuid());
            McFriend.LOGGER.info("Боря: голоден — ты дал яблоко вместо еды: сберегу, жду обычную еду");
            return;
        }
        this.show2(who, Toss.take(who.bag(), far2, far2.getCount()), you, now2);
        Remark.say2(who, Lines.FOOD_NOT_FOOD, null);
        if (!this.reminded) {
            this.reminded = true;
            this.stepWith = now2;
            return;
        }
        this.ended = true;
    }

    private static ItemStack inSack(BoryaEntity who, ItemStack how) {
        Inventory sack = who.bag();
        for (int i = 0; i < sack.size(); ++i) {
            ItemStack s = sack.getStack(i);
            if (s.isEmpty() || !ItemStack.areEqual((ItemStack)s, (ItemStack)how)) continue;
            return s;
        }
        return ItemStack.EMPTY;
    }

    private boolean alongWillReach(BoryaEntity who, BlockPos whereTo, double nearest) {
        boolean went;
        double dz;
        double dx = who.getX() - ((double)whereTo.getX() + 0.5);
        if (Math.hypot(dx, dz = who.getZ() - ((double)whereTo.getZ() + 0.5)) <= nearest && Math.abs(who.getY() - (double)whereTo.getY()) < 2.5) {
            return true;
        }
        boolean go2 = this.trip >= 0 && who.trip() == this.trip;
        boolean bl = went = this.sentOff == null || this.sentOff.getSquaredDistance((Vec3i)whereTo) > 9.0;
        if (!go2 || went) {
            who.swimming(true);
            who.building3(false);
            who.hurry(true);
            if (who.WalkTo(whereTo)) {
                this.trip = who.trip();
                this.sentOff = whereTo.toImmutable();
            }
        }
        return false;
    }

    private void alongTheWay(BoryaEntity who, ServerWorld world3, double sated) {
        ServerPlayerEntity you;
        ItemStack s;
        if (who.age % 20 != 0) {
            return;
        }
        long now2 = world3.getTime();
        if (who.getHealth() < who.getMaxHealth() * 0.35f && now2 >= this.goldIn) {
            for (int i = 0; i < who.bag().size(); ++i) {
                s = who.bag().getStack(i);
                if (!((s.getItem() == Items.GOLDEN_APPLE)) && !((s.getItem() == Items.ENCHANTED_GOLDEN_APPLE))) continue;
                who.eatFood((World)world3, Stacks.copyWithCount(s, 1));
                s.decrement(1);
                this.goldIn = now2 + 600L;
                Remark.say2(who, Lines.FOOD_GOLD_ATE, null);
                McFriend.LOGGER.info("Боря: съел золотое яблоко от беды, здоровье {}", Float.valueOf(who.getHealth()));
                return;
            }
        }
        if (who.switched("ходить за мной") && sated >= 5.0 && sated < 7.0 && now2 >= this.grumbleIn) {
            if (this.grumbleIn != 0L) {
                Remark.say2(who, Lines.FOOD_GRUMBLE, null);
            }
            this.grumbleIn = now2 + (long)(this.grumbleIn == 0L ? 600 + who.getEntityWorld().random.nextInt(600) : 2400 + who.getEntityWorld().random.nextInt(1200));
        }
        Entity who2 = world3.getClosestPlayer((Entity)who, 8.0);
        if (!(who2 instanceof ServerPlayerEntity) || (you = (ServerPlayerEntity)who2).isSpectator() || !who.canSee((Entity)you)) {
            return;
        }
        if (you.getHungerManager().getFoodLevel() <= 6 && now2 >= this.fromGaveOwnIn && !who.angry()) {
            for (int i = 0; i < who.bag().size(); ++i) {
                ItemStack s2 = who.bag().getStack(i);
                if (!(Food.edible(s2) || s2.getItem() == Items.GOLDEN_APPLE) || s2.getItem() == Items.ENCHANTED_GOLDEN_APPLE) continue;
                this.fromGaveOwnIn = now2 + 6000L;
                Remark.say2(who, Lines.FOOD_GIVES_OWN, null);
                this.deferred3(1, you, now2);
                McFriend.LOGGER.info("Боря: у тебя полоска еды почти пустая — отдал своё");
                return;
            }
        }
        if (Eat.youFood((PlayerEntity)you) && Eat.askedWouldPiece(who, sated) && who.hunger().mayPiece(now2) && Remark.say2(who, Lines.FOOD_YOU_FOOD, null)) {
            who.hunger().piece(you.getUuid(), now2);
        }
    }

    static boolean youFood(PlayerEntity you) {
        return you.isUsingItem() && Food.edible(you.getActiveItem());
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    static boolean askedWouldPiece(BoryaEntity who, double sated) {
        if (!(sated < 7.0)) return false;
        if (!(Eat.stock(who) <= 0.0)) return false;
        Task task = who.tasks().current();
        if (!(task instanceof Eat)) return true;
        Eat p = (Eat)task;
        if (p.step2 == Step.FOOD) return false;
        return true;
    }

    private void deferred3(int howMany, ServerPlayerEntity whomDat, long now2) {
        this.deferred2 = howMany;
        this.deferredWhomDat = whomDat;
        this.deferredWith = now2;
    }

    private void deferred(BoryaEntity who) {
        boolean word2;
        if (this.deferred2 == 0 || this.deferredWhomDat == null) {
            return;
        }
        long now2 = who.getEntityWorld().getTime();
        String text = who.bubble().text();
        boolean bl = word2 = text != null && WORD_FROM_GIVE.matcher(text.toLowerCase(Locale.ROOT)).find();
        if (now2 - this.deferredWith < 5L || !word2 && who.bubble().say() && now2 - this.deferredWith < 100L) {
            return;
        }
        for (int i = 0; i < who.bag().size() && this.deferred2 != 0; ++i) {
            ItemStack s = who.bag().getStack(i);
            if (!(Food.edible(s) || s.getItem() == Items.GOLDEN_APPLE) || s.getItem() == Items.ENCHANTED_GOLDEN_APPLE) continue;
            int howMany = this.deferred2 < 0 ? s.getCount() : Math.min(this.deferred2, s.getCount());
            Toss.underFeet((LivingEntity)who, s.split(howMany), this.deferredWhomDat.getPos());
            if (this.deferred2 <= 0) continue;
            this.deferred2 -= howMany;
        }
        this.deferred2 = 0;
        this.deferredWhomDat = null;
    }

    private boolean order(BoryaEntity who, ServerWorld world3) {
        Plan p;
        long now2 = world3.getTime();
        ServerPlayerEntity you = world3.getServer().getPlayerManager().getPlayer(who.foundFood());
        if (this.atMet && this.atMetFor != who.foundFoodWith()) {
            this.atMet = false;
        }
        if (you == null || now2 - who.foundFoodWith() > 12000L && !this.atMet) {
            McFriend.LOGGER.info("Боря: «Найди еды» — тебя нет или ищу дольше 10 минут, бросаю");
            who.foundFood(null, 0L, false);
            this.atMet = false;
            return false;
        }
        if (this.atMet) {
            if (you.getEntityWorld() != world3 || (double)who.distanceTo((Entity)you) > 60.0) {
                return false;
            }
            this.atMet = false;
            this.you = you;
            this.plan = Plan.FROM_GIVE;
            McFriend.LOGGER.info("Боря: «Найди еды» — ты ближе {} блоков, несу и отдаю", 60);
            return true;
        }
        if (who.foundFoodCalledOver()) {
            this.you = you;
            this.plan = Plan.FROM_GIVE;
            return true;
        }
        if (who.weather().outsideRain()) {
            return false;
        }
        if (now2 < this.planTo) {
            return this.plan != Plan.NOTHING;
        }
        this.planTo = now2 + 20L;
        if (this.orderWith != who.foundFoodWith()) {
            this.orderWith = who.foundFoodWith();
            this.orderWhereYou = you.getPos();
            this.orderGoals = 4 + who.getEntityWorld().random.nextInt(4);
            this.orderCircle = 0;
            this.foodSelf = false;
        }
        this.you = you;
        if (Eat.food2(who) >= this.orderGoals) {
            this.plan = Plan.FROM_GIVE;
            return true;
        }
        if (who.mine().deeper(who)) {
            this.plan = Plan.FROM_GIVE;
            return true;
        }
        this.beast = this.foundBeast(who, world3, 64, now2);
        p = this.beast != null ? Plan.HUNT : (this.orderCircle < 2 ? Plan.GO_AROUND : Plan.FROM_GIVE);
        if (this.firstOfAllUp(who, world3, p)) {
            this.plan = Plan.UP;
            return true;
        }
        if (p == Plan.GO_AROUND) {
            this.goAroundWidth = this.orderCircle == 1;
            ++this.orderCircle;
        }
        this.plan = p;
        return true;
    }

    private void up(BoryaEntity who, ServerWorld world3, long now2) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            return;
        }
        if (WalkerEntity.choice((World)world3, who.getBlockPos())) {
            McFriend.LOGGER.info("Боря: голоден — выбрался наверх в {}, ищу еду отсюда", who.getBlockPos().toShortString());
            this.ended = true;
            return;
        }
        if (this.trip < 0) {
            who.hurry(false);
            who.swimming(true);
            who.building3(true);
            if (who.choiceUp()) {
                this.trip = who.trip();
                McFriend.LOGGER.info("Боря: голоден — под землёй ({}), за едой сперва наверх", who.getBlockPos().toShortString());
                return;
            }
        }
        this.upNotTo = now2 + 1200L;
        this.ended = true;
        McFriend.LOGGER.info("Боря: голоден — наверх не выбрался ({}), решаю, как было", who.getBlockPos().toShortString());
    }

    private static int food2(BoryaEntity who) {
        int all2 = 0;
        for (int i = 0; i < who.bag().size(); ++i) {
            ItemStack s = who.bag().getStack(i);
            if (!(Food.edible(s) || s.getItem() == Items.GOLDEN_APPLE) || s.getItem() == Items.ENCHANTED_GOLDEN_APPLE) continue;
            all2 += s.getCount();
        }
        return all2;
    }

    private void fromGive(BoryaEntity who, ServerWorld world3, long now2) {
        ServerPlayerEntity you = this.you;
        if (you == null || !you.isAlive() || you.getEntityWorld() != world3) {
            who.foundFood(null, 0L, false);
            this.ended = true;
            return;
        }
        if (this.fromGiveWith == 0L) {
            this.fromGiveWith = now2;
            boolean bl = this.far = this.orderWhereYou != null && you.getPos().distanceTo(this.orderWhereYou) > 24.0;
        }
        if (this.threwIn == 0L && ((double)who.distanceTo((Entity)you) > 3.5 || !who.canSee((Entity)you))) {
            if ((double)who.distanceTo((Entity)you) > 60.0) {
                this.atMet = true;
                this.atMetFor = who.foundFoodWith();
                this.ended = true;
                McFriend.LOGGER.info("Боря: «Найди еды» — ты дальше {} блоков, ношу с собой, отдам при встрече", 60);
                return;
            }
            if (this.notNearest(who, you, now2) && Teleport.towardYouDatNoRoad(who, (PlayerEntity)you, "«Найди еды», несу тебе")) {
                this.nearestWith = -1L;
                return;
            }
            if (now2 - this.fromGiveWith > 6000L) {
                McFriend.LOGGER.info("Боря: «Найди еды» — до тебя не дойти, бросаю");
                who.foundFood(null, 0L, false);
                this.ended = true;
                return;
            }
            if (now2 % 10L == 0L || this.gaze instanceof AnimalEntity) {
                this.look2(who, Sights.sawYouDat((Entity)who, (Entity)you) ? you : null);
            }
            this.goFar(who, you.getBlockPos(), now2);
            return;
        }
        this.look2(who, you);
        if (this.threwIn == 0L) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
                this.trip = -1;
            }
            int exists = Eat.food2(who);
            Identifier kind = who.foundFoodCalledOver() ? (exists == 0 ? Lines.FOUND_BEHIND_ME_EMPTY : Lines.FOUND_BEHIND_ME_HOLD) : (exists == 0 ? Lines.FOUND_NOTHING : (this.far ? Lines.FOUND_FOUND_YOU_DAT : (you.inventory.getEmptySlot() < 0 ? Lines.FOUND_FULL : Lines.FOUND_HOLD)));
            HashSet<String> mark2 = new HashSet<String>();
            mark2.add("охота");
            for (int i = 0; i < who.bag().size(); ++i) {
                if (!RAW.contains(who.bag().getStack(i).getItem())) continue;
                mark2.add("сырое");
            }
            if (this.foodSelf) {
                mark2.add("ел сам");
            }
            Remark.say2(who, kind, null, mark2);
            McFriend.LOGGER.info("Боря: «Найди еды» — принёс тебе {} ({})", exists, kind.getPath());
            if (exists > 0) {
                this.deferred3(-1, you, now2);
            }
            this.threwIn = now2;
        }
        if (who.foundFoodBehindMe()) {
            who.flip("ходить за мной", true);
        }
        who.foundFood(null, 0L, false);
        this.ended = true;
    }

    private void asked2(Identifier kind, long to) {
        this.requestWord = kind;
        this.requestWordTo = to;
    }

    private Identifier requestWord(BoryaEntity who, long now2) {
        Identifier own2 = this.requestWord != null && now2 <= this.requestWordTo ? this.requestWord : null;
        this.requestWord = null;
        if (Lines.FOOD_ARRIVED_HE.equals(own2)) {
            who.hunger().waitedUntil(who);
            return own2;
        }
        if (who.hunger().waitYouDat() || who.hunger().waitWould(who, now2)) {
            who.hunger().waitedUntil(who);
            return Lines.FOOD_WAIT;
        }
        return own2 != null ? own2 : Lines.FOOD_ASKED;
    }

    private void notTookOut(BoryaEntity who, AnimalEntity z2, long now2) {
        String where;
        Identifier kind = z2 instanceof CowEntity ? Lines.FOOD_NOT_TOOK_OUT_COW : (z2 instanceof PigEntity ? Lines.FOOD_NOT_TOOK_OUT_PIG : (z2 instanceof SheepEntity ? Lines.FOOD_NOT_TOOK_OUT_SHEEP : (z2 instanceof ChickenEntity ? Lines.FOOD_NOT_TOOK_OUT_CHICKEN : null)));
        double higher = z2.getY() - who.getY();
        where = higher > 1.5 ? "выше" : (higher < -1.5 ? "ниже" : "за преградой");
        if (kind != null) {
            Remark.say2(who, kind, null, Set.of(where));
        }
        this.asked2(Lines.FOOD_HUNT_NOT_LEFT_PLACE, now2 + 600L);
    }

    private void show2(BoryaEntity who, ItemStack what, ServerPlayerEntity you, long now2) {
        this.fromGiveBack(who);
        if (what.isEmpty()) {
            return;
        }
        if (!who.getOffHandStack().isEmpty()) {
            Toss.toss((LivingEntity)who, what, new Vec3d(you.getX(), you.getEyeY(), you.getZ()));
            return;
        }
        this.back = what;
        this.whomDat = you;
        this.backWith = now2;
        who.setStackInHand(Hand.OFF_HAND, what);
        who.show2(true);
    }

    private void show(BoryaEntity who, long now2) {
        if (this.back.isEmpty()) {
            return;
        }
        Vec3d hand = who.getPos().add(0.0, 1.0, 0.0).add(Vec3d.fromPolar((float)0.0f, (float)who.bodyYaw).multiply(0.6));
        Gaze.eye3(who, hand);
        if (now2 - this.backWith > 20L && !who.bubble().say() || now2 - this.backWith > 80L) {
            this.fromGiveBack(who);
        }
    }

    private void fromGiveBack(BoryaEntity who) {
        if (this.back.isEmpty()) {
            return;
        }
        ItemStack what = who.getOffHandStack();
        who.setStackInHand(Hand.OFF_HAND, ItemStack.EMPTY);
        who.show2(false);
        Gaze.release2(who, null);
        if (!what.isEmpty()) {
            Toss.toss((LivingEntity)who, what, this.whomDat != null ? new Vec3d(this.whomDat.getX(), this.whomDat.getEyeY(), this.whomDat.getZ()) : new Vec3d(who.getX(), who.getEyeY(), who.getZ()));
        }
        this.back = ItemStack.EMPTY;
        this.whomDat = null;
    }

    private void look2(BoryaEntity who, Object onPrep) {
        if (this.gaze != null && this.gaze != onPrep) {
            Gaze.release2(who, this.gaze);
        }
        this.gaze = onPrep;
        if (onPrep instanceof Entity) {
            Entity who2 = (Entity)onPrep;
            Gaze.eye3(who, who2);
        } else if (onPrep instanceof Vec3d) {
            Vec3d point = (Vec3d)onPrep;
            Gaze.eye3(who, point);
        }
    }

    private static enum Plan {
        NOTHING,
        CHEST,
        HUNT,
        ASKED,
        GO_AROUND,
        HOME2,
        TOWARD_YOU_DAT,
        FROM_GIVE,
        VILLAGE,
        UP;

    }

    private static enum Step {
        FOOD,
        TOWARD_CHEST,
        CHEST,
        HUNT,
        PICKS_UP,
        ASKED,
        GO_AROUND,
        HOME2,
        TOWARD_YOU_DAT,
        GIVES,
        UP;

    }

    private record Pen(boolean yes, BlockPos where, long to) {
    }
}

