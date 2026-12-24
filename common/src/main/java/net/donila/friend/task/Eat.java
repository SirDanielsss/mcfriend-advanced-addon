package net.donila.friend.task;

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
import java.util.Map.Entry;
import java.util.regex.Pattern;
import net.donila.friend.McFriend;
import net.donila.friend.module.FriendModules;
import net.donila.friend.box.Box;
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
import net.donila.friend.wood.Axes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.FoodProperties.PossibleEffect;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class Eat implements Task {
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
    static final long NO_ROOM_BREAK_TIME = 1200L;
    private long chestNoRoomTo;
    static final String WANTED = "голод: охота";
    private VillagerHome.Chest foreign;
    private long foreignWith;
    private boolean willSayForeign;
    private final Map<Long, Long> foreignCannotReach = new HashMap<>();
    static final long UP_AGAIN = 1200L;
    private long upNotTo;
    static final double GO_AROUND_WITHOUT_YOU_DAT = 64.0;
    static final double GO_AROUND_WITH_BY_YOU = 48.0;
    static final int GO_AROUND_POINT = 8;
    static final int GO_AROUND_TO_POINT = 600;
    public static final double HOME_LOWER = 3.0;
    static final int FAR_LONG = 6000;
    static final double ARRIVED_HE = 48.0;
    private Eat.Plan plan = Eat.Plan.NOTHING;
    private long planTo;
    private Eat.Step step2 = Eat.Step.FOOD;
    private boolean ended;
    private long stepWith;
    private BlockPos chest;
    private BlockPos opens;
    private boolean take;
    private long pauseTo;
    private Animal beast;
    private Vec3 whereKilled;
    private boolean hunt2;
    private boolean byTakeAxe;
    private long readyIn;
    private int notSteppedTo;
    private long byShoreWith = -1L;
    static final int BY_SHORE = 40;
    private BlockPos whereTo;
    private long sentOffIn;
    private ServerPlayer you;
    private boolean askedQuestion;
    private boolean nearbyAsked;
    private double nearestAll;
    private long nearestWith = -1L;
    static final long NOT_NEAREST_TICK = 300L;
    private long askedQuestionIn;
    private long waitTo;
    private long takeTo;
    private final List<BoryaEntity.PickedUp> atOnce = new ArrayList<>();
    private long atOnceWith;
    static final long WAIT_AT_ONCE = 80L;
    private boolean reminded;
    private boolean thank;
    private boolean own;
    private final Object huntWhose = new Object();
    private final Map<UUID, ItemEntity> mines2 = new HashMap<>();
    private final Map<UUID, Map<Item, Integer>> wasTowardYou = new HashMap<>();
    static final double PICKED_UP_YOU = 3.0;
    static final long POUTS = 1200L;
    private Vec3 goAroundWith;
    private ServerPlayer goAroundYou;
    private double goAroundCorner;
    private int goAroundPoint;
    private long pointWith;
    private BlockPos pointWhereTo;
    private double pointWas;
    private long pointCheck;
    private ServerPlayer towardYouDat;
    private Object gaze;
    private int trip = -1;
    private BlockPos sentOff;
    private final Map<UUID, Long> cannotReach2 = new HashMap<>();
    private final Set<UUID> inWater = new HashSet<>();
    private final Map<UUID, Eat.Pen> pen3 = new HashMap<>();
    private ItemStack food = ItemStack.EMPTY;
    private ItemStack costume = ItemStack.EMPTY;
    private boolean inHand;
    private int pause;
    private int wait;
    private int chew;
    private int chew2;
    private boolean towardThrowWent;
    private long towardThrowSentOff;
    static final long CANNOT_TAKE = 200L;
    static final long CANNOT_TAKE_BREAK_TIME = 1200L;
    private final Map<UUID, Long> cannotTake = new HashMap<>();
    private UUID reaches;
    private long reachesWith;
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
    private ServerPlayer deferredWhomDat;
    private long deferredWith;
    private static final Pattern WORD_FROM_GIVE = Pattern.compile("(^|[^а-яё])(держи|на|вот|бери|возьми|угощайся|забери)([^а-яё]|$)");
    private boolean foodSelf;
    private long fromGiveWith;
    private long threwIn;
    private boolean far;
    private boolean atMet;
    private long atMetFor;
    static final double AT_MET_FAR = 60.0;
    private Vec3 orderWhereYou;
    private double nearestToward = Double.MAX_VALUE;
    private long nearestIn;
    private ResourceLocation requestWord;
    private long requestWordTo;
    private static final Set<Item> RAW = Set.of(Items.BEEF, Items.PORKCHOP, Items.MUTTON, Items.CHICKEN, Items.RABBIT, Items.COD, Items.SALMON);
    private ItemStack back = ItemStack.EMPTY;
    private ServerPlayer whomDat;
    private long backWith;

    public boolean asked3() {
        return this.step2 == Eat.Step.ASKED;
    }

    private boolean notNearest(BoryaEntity who, ServerPlayer you, long now2) {
        double d = who.distanceTo(you);
        if (this.nearestWith >= 0L && !(d < this.nearestAll - 1.0)) {
            if (now2 - this.nearestWith >= 300L && (!(d <= 3.0) || !Sights.sawYouDat(who, you))) {
                if (!Cramped.underGround(who.level(), who.blockPosition()) && !Cramped.underGround(who.level(), you.blockPosition())) {
                    return false;
                }

                this.nearestWith = now2;
                McFriend.LOGGER.info("Боря: голоден — {} с не ближе к тебе ({} бл), под землёй: переношусь к тебе", 15L, String.format(Locale.ROOT, "%.0f", d));
                return true;
            } else {
                return false;
            }
        } else {
            this.nearestAll = d;
            this.nearestWith = now2;
            return false;
        }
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
        if (this.towardThrowWent) {
            return "берёт еду, что ты кинул";
        }

        return switch (this.step2) {
            case FOOD -> "ест";
            case TOWARD_CHEST, CHEST -> this.foreign != null ? "ворует еду в доме жителя" : "за едой в сундук";
            case HUNT -> "охотится";
            case PICKS_UP -> "подбирает добычу";
            case ASKED -> "просит еду";
            case GO_AROUND -> "обходит округу, ищет зверя";
            case HOME2 -> "идёт домой за едой";
            case TOWARD_YOU_DAT -> "идёт к тебе за едой";
            case GIVES -> "несёт тебе еду";
            case UP -> "выбирается наверх за едой";
        };
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.level() instanceof ServerLevel world3 && !who.perished() && !who.inFaint() && !who.isSleeping()) {
            double sated = satiety(who);
            if (FriendModules.ridingWithPlayer(who)) {
                return sated < FOOD_LOWER && !choice(who, sated).isEmpty();
            }
            this.deferred(who);
            this.alongTheWay(who, world3, sated);
            if (who.hunger().pieceFar() != null) {
                return true;
            }

            if (who.foundFood() != null && (sated >= 7.0 || sated >= 5.0 && choice(who, sated).isEmpty())) {
                return this.order(who, world3);
            }

            if (sated >= 7.0) {
                return false;
            }

            if (!choice(who, sated).isEmpty()) {
                return true;
            }

            if (sated >= 5.0) {
                return false;
            }

            if (Berries.hungerTowardBerries(who, world3)) {
                return false;
            }

            long now2 = world3.getGameTime();
            if (now2 >= this.planTo) {
                this.planTo = now2 + 20L;
                this.plan = this.planIt(who, world3, sated);
                who.hunger().nowhere(this.plan == Eat.Plan.NOTHING && !who.inPathHome());
            }

            return this.plan != Eat.Plan.NOTHING;
        } else {
            return false;
        }
    }

    @Override
    public void begin(BoryaEntity who) {
        ServerLevel world3 = (ServerLevel)who.level();
        this.ended = false;
        this.stepWith = world3.getGameTime();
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
        this.towardThrowWent = false;
        this.reaches = null;
        long now = world3.getGameTime();
        this.cannotTake.values().removeIf(to -> to <= now);
        double sated = satiety(who);
        if (FriendModules.ridingWithPlayer(who)) {
            ItemStack meal = choice(who, sated);
            if (meal.isEmpty()) {
                this.ended = true;
            } else {
                this.beganExists(who, meal);
            }
            return;
        }
        BoryaEntity.PickedUp piece = who.hunger().takePiece();
        if (piece != null) {
            ItemStack inSack = inSack(who, piece.what());
            if (!inSack.isEmpty()) {
                this.thank = true;
                this.beganExists(who, inSack);
                McFriend.LOGGER.info("Боря: ем, что ты дал на «дашь откусить?» — {}", inSack.getHoverName().getString());
            } else {
                Remark.say2(who, Lines.FOOD_THANKS, null);
                this.ended = true;
            }
        } else {
            ItemStack own = choice(who, sated);
            if (own.isEmpty() || who.foundFood() != null && !(sated < 7.0)) {
                this.fromGiveWith = 0L;
                this.threwIn = 0L;
                switch (this.plan) {
                    case CHEST:
                        this.step2 = Eat.Step.TOWARD_CHEST;
                        this.leave(who);
                        break;
                    case HUNT:
                        this.step2 = Eat.Step.HUNT;
                        this.leave(who);
                        this.takeWeapon(who);
                        if (!who.switched("ходить за мной")) {
                            Remark.say2(who, Lines.FOOD_HUNT, this.huntWhose, Set.of("охота"));
                        }
                        break;
                    case ASKED:
                        this.step2 = Eat.Step.ASKED;
                        break;
                    case GO_AROUND:
                        this.step2 = Eat.Step.GO_AROUND;
                        this.beganGoAround(who, world3);
                        break;
                    case HOME2:
                        this.step2 = Eat.Step.HOME2;
                        Remark.say2(who, Lines.FOOD_HOME, null);
                        break;
                    case TOWARD_YOU_DAT:
                        this.step2 = Eat.Step.TOWARD_YOU_DAT;
                        this.asked2(Lines.FOOD_ARRIVED_HE, world3.getGameTime() + 6000L);
                        break;
                    case FROM_GIVE:
                        this.step2 = Eat.Step.GIVES;
                        break;
                    case VILLAGE:
                        this.chest = this.foreign.where();
                        this.step2 = Eat.Step.TOWARD_CHEST;
                        this.foreignWith = world3.getGameTime();
                        this.willSayForeign = false;
                        this.leave(who);
                        McFriend.LOGGER
                            .info(
                                "Боря: голоден, еды нигде нет — иду в дом жителя к сундуку {}{}",
                                this.chest.toShortString(),
                                this.foreign.your() ? " (сундук поставил игрок)" : ""
                            );
                        break;
                    case UP:
                        this.step2 = Eat.Step.UP;
                        break;
                    default:
                        this.ended = true;
                }

                McFriend.LOGGER.info("Боря: голоден, сытость {} — {}", String.format(Locale.ROOT, "%.1f", sated), this.doing());
            } else {
                this.beganExists(who, own);
            }
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!this.ended && who.level() instanceof ServerLevel world3) {
            long var5 = world3.getGameTime();
            this.show(who, var5);
            this.deferred(who);
            if (this.step2 != Eat.Step.ASKED && who.pickedUp() != null) {
                this.takeTo = Math.max(this.takeTo, who.pickedUp().whenName());
            }

            if (!this.searchOneself(who) || !this.towardThrow(who, world3, var5)) {
                if (this.foreign == null || !this.fromVillage(who, world3, var5)) {
                    if (who.foundFood() != null && who.foundFoodCalledOver() && this.step2 != Eat.Step.GIVES && this.step2 != Eat.Step.FOOD) {
                        McFriend.LOGGER.info("Боря: «Найди еды» — ты позвал, бросаю «{}», несу тебе, что добыл", this.doing());
                        if (this.trip >= 0 && who.trip() == this.trip) {
                            who.stop();
                        }

                        this.trip = -1;
                        this.step2 = Eat.Step.GIVES;
                        this.fromGiveWith = 0L;
                        this.threwIn = 0L;
                    }

                    switch (this.step2) {
                        case FOOD:
                            this.exists(who);
                            break;
                        case TOWARD_CHEST:
                        case CHEST:
                            this.towardChest(who, world3, var5);
                            break;
                        case HUNT:
                            this.hunt(who, world3, var5);
                            break;
                        case PICKS_UP:
                            this.picksUp(who, world3, var5);
                            break;
                        case ASKED:
                            this.asked2(who, world3, var5);
                            break;
                        case GO_AROUND:
                            this.goAround(who, world3, var5);
                            break;
                        case HOME2:
                            this.home2(who, world3, var5);
                            break;
                        case TOWARD_YOU_DAT:
                            this.towardYouDat(who, world3, var5);
                            break;
                        case GIVES:
                            this.fromGive(who, world3, var5);
                            break;
                        case UP:
                            this.up(who, world3, var5);
                    }
                }
            }
        }
    }

    boolean searchOneself(BoryaEntity who) {
        return (
                this.step2 == Eat.Step.HUNT
                    || this.step2 == Eat.Step.GO_AROUND
                    || this.step2 == Eat.Step.TOWARD_CHEST
                    || this.step2 == Eat.Step.CHEST
                    || this.step2 == Eat.Step.HOME2
                    || this.step2 == Eat.Step.TOWARD_YOU_DAT
                    || this.step2 == Eat.Step.UP
            )
            && (who.foundFood() == null || satiety(who) < 7.0);
    }

    private boolean towardThrow(BoryaEntity who, ServerLevel world3, long now2) {
        if (this.towardThrowWent) {
            ItemStack own = choice(who, satiety(who));
            if (!own.isEmpty()) {
                this.towardThrowWent = false;
                McFriend.LOGGER.info("Боря: голоден, искал еду — поднял, что ты кинул: ем {}", own.getHoverName().getString());
                this.beganExists(who, own);
                return true;
            }
        }

        ItemEntity thing2 = null;

        for (ItemEntity e : world3.getEntitiesOfClass(
            ItemEntity.class,
            who.getBoundingBox().inflate(8.0),
            ex -> ex.isAlive() && ex.getOwner() instanceof ServerPlayer && Pickup.lying(ex) && !who.flowerTrash(ex) && mayFromHand(ex.getItem())
                && this.mayTake(ex, now2)
        )) {
            if (thing2 == null || e.distanceToSqr(who) < thing2.distanceToSqr(who)) {
                thing2 = e;
            }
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
        } else {
            if (!this.towardThrowWent) {
                McFriend.LOGGER.info("Боря: голоден, ищу еду — ты кинул {}, беру", thing2.getItem().getHoverName().getString());
            }

            this.towardThrowWent = true;
            this.look2(who, thing2);
            if (Pickup.tookOut2(who, thing2)) {
                if (this.trip >= 0 && who.trip() == this.trip) {
                    who.stop();
                    this.trip = -1;
                }

                if (thing2.hasPickUpDelay()) {
                    thing2.setNoPickUpDelay();
                }

                if (!who.pull(thing2) && this.cannotTake(who, thing2, now2)) {
                    this.towardThrowWent = false;
                    return false;
                }

                return true;
            } else {
                if (now2 - this.towardThrowSentOff >= 20L || who.goalsMove() == null) {
                    this.towardThrowSentOff = now2;
                    if (who.sendTo(thing2.blockPosition())) {
                        this.trip = who.trip();
                    }
                }

                return true;
            }
        }
    }

    // Кинутую вещь рукой достать, а поднять не выходит: мешок забит, и место сделать не вышло. Раньше Боря
    // молча стоял над едой, пока не оголодает. Через 10 с бросаю эту вещь на минуту и решаю, как быть, заново.
    private boolean cannotTake(BoryaEntity who, ItemEntity thing2, long now2) {
        if (!thing2.getUUID().equals(this.reaches)) {
            this.reaches = thing2.getUUID();
            this.reachesWith = now2;
            return false;
        }

        if (now2 - this.reachesWith < CANNOT_TAKE) {
            return false;
        }

        this.reaches = null;
        this.cannotTake.put(thing2.getUUID(), now2 + CANNOT_TAKE_BREAK_TIME);
        McFriend.LOGGER
            .info(
                "Боря: голоден — {} рядом, а поднять не могу {} с (мешок {}), минуту её не жду",
                new Object[]{thing2.getItem().getHoverName().getString(), CANNOT_TAKE / 20L, Excess.packed(who) ? "забит" : "не берёт"}
            );
        return true;
    }

    private boolean mayTake(ItemEntity e, long now2) {
        Long to = this.cannotTake.get(e.getUUID());
        return to == null || now2 >= to;
    }

    private boolean fromVillage(BoryaEntity who, ServerLevel world3, long now2) {
        if (!who.switched("ходить за мной")) {
            return false;
        } else if (now2 - this.foreignWith > 600L) {
            McFriend.LOGGER.info("Боря: в доме жителя уже 30 с — бросаю, к тебе");
            this.ended = true;
            return true;
        } else if (VillagerHome.angryNearby(world3, who.position())) {
            McFriend.LOGGER.info("Боря: в деревне злой — бросаю поход за едой, к тебе");
            VillagerHome.towardYouDat(who);
            this.ended = true;
            return true;
        } else {
            return false;
        }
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
        if (this.inHand) {
            who.stopUsingItem();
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
        if (this.opens != null && who.level() instanceof ServerLevel world3) {
            Box.close(world3, this.opens);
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
        who.notWanted("голод: охота");
        this.look2(who, null);
        if (this.byTakeAxe) {
            ItemStack hand = who.getMainHandItem();
            if (Axes.tier(hand) > 0) {
                who.setItemInHand(InteractionHand.MAIN_HAND, who.stow(hand));
            }

            this.byTakeAxe = false;
        }

        this.planTo = 0L;
        this.beast = null;
        this.you = null;
    }

    private Eat.Plan planIt(BoryaEntity who, ServerLevel world3, double sated) {
        Eat.Plan p = this.choicePlan(who, world3, sated);
        return this.firstOfAllUp(who, world3, p) ? Eat.Plan.UP : p;
    }

    private boolean firstOfAllUp(BoryaEntity who, ServerLevel world3, Eat.Plan p) {
        return (p == Eat.Plan.CHEST || p == Eat.Plan.VILLAGE || p == Eat.Plan.HUNT || p == Eat.Plan.GO_AROUND || p == Eat.Plan.HOME2)
            && world3.getGameTime() >= this.upNotTo
            && !WalkerEntity.choice(world3, who.blockPosition())
            && !who.mine().deeper(who);
    }

    private Eat.Plan choicePlan(BoryaEntity who, ServerLevel world3, double sated) {
        this.chest = null;
        this.beast = null;
        this.you = null;
        this.foreign = null;
        if (!free(who, sated)) {
            return Eat.Plan.NOTHING;
        }

        if (who.mine().deeper(who)) {
            this.you = whomGen(who, world3, world3.getGameTime());
            return this.you != null ? Eat.Plan.ASKED : Eat.Plan.NOTHING;
        }

        if (who.inPathHome()) {
            if (mayHunt(who, world3, sated)) {
                this.beast = this.foundBeast(who, world3, 16, world3.getGameTime());
                if (this.beast != null) {
                    return Eat.Plan.HUNT;
                }
            }

            return Eat.Plan.NOTHING;
        } else {
            boolean button = who.switched("ходить за мной");
            long now2 = world3.getGameTime();
            this.chest = now2 < this.chestNoRoomTo ? null : chestGreyHaired(who, world3, button ? 32 : 64);
            if (this.chest != null) {
                return Eat.Plan.CHEST;
            }

            ServerPlayer you = whomGen(who, world3, now2);
            if (you != null && who.weather().outsideRain() && (!who.weather().inSheltered() || you.distanceTo(who) > 6.0)) {
                you = null;
            }

            if (you != null && who.hunger().atOnceNowAsked()) {
                this.you = you;
                this.asked2(Lines.FOOD_LAZY, now2 + 600L);
                return Eat.Plan.ASKED;
            }

            boolean hunt = mayHunt(who, world3, sated);
            if (hunt) {
                this.beast = this.foundBeast(who, world3, button ? 16 : 64, now2);
                if (this.beast != null) {
                    return Eat.Plan.HUNT;
                }
            }

            if (button) {
                if (this.inVillage(who, world3, true, now2)) {
                    return Eat.Plan.VILLAGE;
                }

                this.you = you;
                return you != null ? Eat.Plan.ASKED : Eat.Plan.NOTHING;
            } else {
                ServerPlayer nearby = nearby(who, world3);
                HomeMemory.Home home = who.home().home();
                if (nearby == null && sated < 3.0) {
                    if (this.inVillage(who, world3, false, now2)) {
                        return Eat.Plan.VILLAGE;
                    }

                    if (home != null && inFarOffFromHome(who)) {
                        return Eat.Plan.HOME2;
                    }

                    if (home == null) {
                        this.towardYouDat = whoSome(who, world3);
                        if (this.towardYouDat != null) {
                            return Eat.Plan.TOWARD_YOU_DAT;
                        }
                    }
                }

                if (hunt && !who.hunger().goAroundRecently(now2) && !who.getTags().contains("голод_без_обхода")) {
                    return Eat.Plan.GO_AROUND;
                }

                if (this.inVillage(who, world3, false, now2)) {
                    return Eat.Plan.VILLAGE;
                }

                if (you != null) {
                    this.you = you;
                    return Eat.Plan.ASKED;
                }

                if (nearby == null && hunt) {
                    this.towardYouDat = whoSome(who, world3);
                    if (this.towardYouDat != null) {
                        return Eat.Plan.TOWARD_YOU_DAT;
                    }
                }

                return Eat.Plan.NOTHING;
            }
        }
    }

    private boolean inVillage(BoryaEntity who, ServerLevel world3, boolean button, long now2) {
        this.foreign = VillagerHome.found(who, world3, button, this.foreignCannotReach, now2);
        return this.foreign != null;
    }

    private static boolean inFarOffFromHome(BoryaEntity who) {
        HomeMemory.Home home = who.home().home();
        return home == null || Math.hypot(who.getX() - home.x(), who.getZ() - home.z()) > 64.0;
    }

    static ServerPlayer nearby(BoryaEntity who, ServerLevel world3) {
        if (who.mine().youUnreachable()) {
            return null;
        }

        ServerPlayer nearest2 = null;
        double nearest = 4096.0;

        for (ServerPlayer p : world3.players()) {
            double d = p.distanceToSqr(who);
            if (p.isAlive() && !p.isSpectator() && d <= nearest) {
                nearest2 = p;
                nearest = d;
            }
        }

        return nearest2;
    }

    private static ServerPlayer whoSome(BoryaEntity who, ServerLevel world3) {
        if (who.mine().youUnreachable()) {
            return null;
        }

        ServerPlayer nearest2 = null;
        double nearest = Double.MAX_VALUE;

        for (ServerPlayer p : world3.players()) {
            double d = p.distanceToSqr(who);
            if (p.isAlive() && !p.isSpectator() && d < nearest) {
                nearest2 = p;
                nearest = d;
            }
        }

        return nearest2;
    }

    private static boolean mayHunt(BoryaEntity who, ServerLevel world3, double sated) {
        return sated < 2.0 || !who.weather().outsideRain() && !Sleep.nights(world3) && !Tiredness.tired(who);
    }

    private static boolean free(BoryaEntity who, double sated) {
        Task task2 = who.tasks().current();
        if (task2 instanceof Eat) {
            return true;
        } else if (Sleep.timeToSleep(who)) {
            return false;
        } else {
            return task2 != null
                    && !(task2 instanceof NothingToDo)
                    && !(task2 instanceof HomeIdle)
                    && !(task2 instanceof AtEntrance)
                    && !(task2 instanceof Follow)
                    && !(task2 instanceof Hide)
                    && !(task2 instanceof Blocks)
                ? sated < (inFarOffFromHome(who) ? 3.0 : 2.0)
                : true;
        }
    }

    private static ServerPlayer whomGen(BoryaEntity who, ServerLevel world3, long now2) {
        if (!who.angry() && who.hunger().mayAsked(who, now2) && !who.mine().youUnreachable()) {
            ServerPlayer nearest2 = null;
            double nearest = 4096.0;

            for (ServerPlayer p : world3.players()) {
                if (p.isAlive() && !p.isSpectator()) {
                    double d = p.distanceToSqr(who);
                    if (d <= nearest) {
                        nearest2 = p;
                        nearest = d;
                    }
                }
            }

            return nearest2;
        } else {
            return null;
        }
    }

    private void leave(BoryaEntity who) {
        if (who.switched("ходить за мной")) {
            this.leaveWithButton = true;
            if (!who.hunger().leaveWithButton()) {
                who.hunger().leaveWithButton(true);
                Remark.say2(who, Lines.FOOD_DESCENTS, null);
            }
        }
    }

    static double satiety(BoryaEntity who) {
        return who.meters().value("сытость");
    }

    static boolean bad(ItemStack s) {
        FoodProperties food = (FoodProperties)s.get(DataComponents.FOOD);
        if (food != null && !s.is(Items.CHICKEN)) {
            for (PossibleEffect what : food.effects()) {
                if (!((MobEffect)what.effect().getEffect().value()).isBeneficial()) {
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    static boolean special(ItemStack s) {
        return s.is(Items.GOLDEN_APPLE)
            || s.is(Items.ENCHANTED_GOLDEN_APPLE)
            || s.is(Items.GOLDEN_CARROT)
            || s.is(Items.CHORUS_FRUIT)
            || s.is(Items.SUSPICIOUS_STEW);
    }

    public static boolean maySelf(ItemStack s) {
        return Food.edible(s) && !bad(s) && !special(s);
    }

    static boolean mayFromHand(ItemStack s) {
        return maySelf(s) || s.is(Items.GOLDEN_CARROT);
    }

    // Голоден, а съесть из мешка нечего: ради еды можно разгрузиться или выкинуть лишнее.
    static boolean hungryWithoutFood(BoryaEntity who) {
        double sated = satiety(who);
        return sated < FOOD_LOWER && choice(who, sated).isEmpty();
    }

    public static ItemStack choice(BoryaEntity who, double sated) {
        Meter satiety = who.meters().get("сытость");
        double place3 = (satiety == null ? 10.0 : satiety.max()) - sated;
        ItemStack best = ItemStack.EMPTY;
        double less = Double.MAX_VALUE;
        Container sack = who.bag();

        for (int i = 0; i < sack.getContainerSize(); i++) {
            ItemStack s = sack.getItem(i);
            if (maySelf(s)) {
                double give = Food.restores(s);
                if (give <= place3 && give < less) {
                    best = s;
                    less = give;
                }
            }
        }

        return best;
    }

    public static double stock(BoryaEntity who) {
        double all2 = 0.0;
        Container sack = who.bag();

        for (int i = 0; i < sack.getContainerSize(); i++) {
            ItemStack s = sack.getItem(i);
            if (maySelf(s)) {
                all2 += Food.restores(s) * s.getCount();
            }
        }

        return all2;
    }

    private void beganExists(BoryaEntity who, ItemStack what) {
        this.step2 = Eat.Step.FOOD;
        this.food = what;
        this.requestWord = null;
        if (who.foundFood() != null) {
            this.foodSelf = true;
            Remark.say2(who, Lines.FOUND_ATE, null, Set.of("охота"));
        } else if (RAW.contains(what.getItem()) && who.getRandom().nextFloat() < 0.3F) {
            Remark.say2(who, Lines.FOOD_RAW, null);
        }

        this.inHand = false;
        this.costume = ItemStack.EMPTY;
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
            this.trip = -1;
        }

        ItemStack held = who.getMainHandItem();
        ItemStack notFits = held.isEmpty() ? ItemStack.EMPTY : who.stow(held);
        if (notFits.isEmpty()) {
            this.costume = what.copyWithCount(1);
            who.setItemInHand(InteractionHand.MAIN_HAND, this.costume);
            who.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
            this.inHand = true;
        } else {
            who.setItemInHand(InteractionHand.MAIN_HAND, notFits);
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
        } else if (this.wait < this.pause) {
            this.wait++;
            if (this.wait == this.pause && this.inHand) {
                who.startUsingItem(InteractionHand.MAIN_HAND);
            }
        } else if (++this.chew >= this.chew2) {
            if (this.inHand && !who.isUsingItem()) {
                this.tookOff(who);
                this.ate(who);
            } else {
                if (this.inHand) {
                    who.stopUsingItem();
                }

                String name = this.food.getHoverName().getString();
                ItemStack portion = this.food.copyWithCount(1);
                double give = Food.eat(who.bag(), this.food);
                if (give > 0 && net.donila.friend.module.delight.DelightModule.ate(who, portion)) {
                    var properties = portion.get(net.minecraft.core.component.DataComponents.FOOD);
                    if (properties != null) properties.usingConvertsTo().ifPresent(stack -> HouseholdChests.placedThing(who, stack));
                }
                Meter satiety = who.meters().get("сытость");
                if (satiety != null) {
                    satiety.add(give);
                }

                who.tired().ate(who);
                who.level().playSound(null, who.getX(), who.getY(), who.getZ(), SoundEvents.PLAYER_BURP, SoundSource.NEUTRAL, 0.4F, 1.0F);
                McFriend.LOGGER
                    .info(
                        "Боря: съел {} — сытости прибыло {}, теперь {}",
                        new Object[]{name, String.format(Locale.ROOT, "%.1f", give), String.format(Locale.ROOT, "%.1f", satiety(who))}
                    );
                this.tookOff(who);
                this.ate(who);
            }
        }
    }

    private void ate(BoryaEntity who) {
        double sated = satiety(who);
        if (this.thank) {
            this.thank = false;
            Remark.say2(who, this.own ? Lines.FOOD_MY_THANKS : Lines.FOOD_THANKS, null);
        }

        if (sated >= 5.0 && who.hunger().leaveWithButton()) {
            who.hunger().leaveWithButton(false);
            who.hunger().ateWithButton(who.switched("ходить за мной"));
        }

        ItemStack more = sated < 7.0 ? choice(who, sated) : ItemStack.EMPTY;
        if (!more.isEmpty()) {
            this.beganExists(who, more);
        } else if (!this.hunt2 || !(who.level() instanceof ServerLevel world3 && this.huntFar(who, world3, world3.getGameTime()))) {
            this.ended = true;
        }
    }

    private void tookOff(BoryaEntity who) {
        this.food = ItemStack.EMPTY;
        if (this.inHand) {
            this.inHand = false;
            if (who.getMainHandItem() == this.costume) {
                who.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                who.setDropChance(EquipmentSlot.MAINHAND, 2.0F);
            } else {
                Container sack = who.bag();

                for (int i = 0; i < sack.getContainerSize(); i++) {
                    if (sack.getItem(i) == this.costume) {
                        sack.setItem(i, ItemStack.EMPTY);
                        break;
                    }
                }
            }

            this.costume = ItemStack.EMPTY;
        }
    }

    // Еда дома - в сундуке или в бочке: разгружается Боря и в бочки (Excess.storage), значит и еду там ищет.
    static BlockPos chestGreyHaired(BoryaEntity who, ServerLevel world3, int far) {
        HomeMemory.Home home = who.home().home();
        if (home != null && !(Math.hypot(who.getX() - home.x(), who.getZ() - home.z()) > far + 24)) {
            int cx = Mth.floor(home.x());
            int cz = Mth.floor(home.z());
            BlockPos best2 = null;
            double nearest = (double)far * far;

            for (BlockPos p : BlockPos.betweenClosed(cx - 24, home.lower() - 1, cz - 24, cx + 24, home.top() + 1, cz + 24)) {
                if (world3.isLoaded(p)
                    && (world3.getBlockState(p).getBlock() instanceof ChestBlock || world3.getBlockState(p).getBlock() instanceof BarrelBlock)
                    && !Box.trapped(world3, p)
                    && BoryaBed.inHome(home, p)) {
                    double d = who.distanceToSqr(Vec3.atCenterOf(p));
                    if (!(d > nearest)) {
                        Container boxN = Box.at(world3, p);
                        if (boxN != null && Box.has(boxN, Eat::maySelf)) {
                            best2 = p.immutable();
                            nearest = d;
                        }
                    }
                }
            }

            return best2;
        } else {
            return null;
        }
    }

    private void towardChest(BoryaEntity who, ServerLevel world3, long now2) {
        if (this.chest == null) {
            this.ended = true;
        } else if (this.step2 == Eat.Step.TOWARD_CHEST) {
            if (this.alongWillReach(who, this.chest, 1.8)) {
                if (this.foreign != null && !this.foreign.your() && !this.willSayForeign) {
                    this.willSayForeign = true;
                    Remark.say2(who, Lines.FOOD_VILLAGER, null);
                }

                who.stop();
                this.trip = -1;
                Box.open(world3, this.chest);
                this.opens = this.chest;
                this.look2(who, Vec3.atCenterOf(this.chest));
                this.step2 = Eat.Step.CHEST;
                this.pauseTo = now2 + 10L;
            } else {
                if (this.foreign != null && now2 - this.stepWith > 300L) {
                    McFriend.LOGGER.info("Боря: голоден — до сундука в доме жителя {} не дошёл за 15 с, 5 минут к нему не иду", this.chest.toShortString());
                    this.foreignCannotReach.put(this.chest.asLong(), now2 + 6000L);
                    this.ended = true;
                } else if (now2 - this.stepWith > 1200L) {
                    McFriend.LOGGER.info("Боря: голоден — до сундука {} не дошёл", this.chest.toShortString());
                    this.ended = true;
                }
            }
        } else {
            this.look2(who, Vec3.atCenterOf(this.chest));
            if (now2 >= this.pauseTo) {
                if (!this.take) {
                    this.takeRides(who, world3);
                    who.swing(InteractionHand.MAIN_HAND);
                    this.take = true;
                    this.pauseTo = now2 + 10L;
                } else {
                    Box.close(world3, this.chest);
                    this.opens = null;
                    this.look2(who, null);
                    this.ate(who);
                }
            }
        }
    }

    private void takeRides(BoryaEntity who, ServerLevel world3) {
        Container boxN = Box.at(world3, this.chest);
        if (boxN != null) {
            double exists = stock(who);
            List<Integer> place2 = new ArrayList<>();

            for (int i = 0; i < boxN.getContainerSize(); i++) {
                if (maySelf(boxN.getItem(i))) {
                    place2.add(i);
                }
            }

            place2.sort(Comparator.comparingDouble(ix -> Food.restores(boxN.getItem(ix))));
            int take = 0;
            boolean noRoom = false;

            for (int i : place2) {
                ItemStack stack;
                for (stack = boxN.getItem(i); exists < 10.0 && !stack.isEmpty(); take++) {
                    ItemStack one = stack.split(1);
                    if (!who.stow(one).isEmpty()) {
                        stack.grow(1);
                        exists = 10.0;
                        noRoom = true;
                        break;
                    }

                    exists += Food.restores(one);
                }

                boxN.setItem(i, stack.isEmpty() ? ItemStack.EMPTY : stack);
                if (exists >= 10.0) {
                    break;
                }
            }

            boxN.setChanged();
            McFriend.LOGGER.info("Боря: голоден — взял из сундука {} шт. еды, в кармане на {} сытости", take, String.format(Locale.ROOT, "%.1f", stock(who)));
            if (take == 0 && noRoom) {
                this.noRoomForFood(who, world3);
            }
        }
    }

    // Еда в сундуке есть, а взять некуда: мешок забит. Без этого Боря раз в секунду брал «0 шт.» и шёл снова.
    // Сначала место (лишнее в сундук или выкинуть дешёвое); не выходит - минуту к сундукам за едой не хожу,
    // пусть просит или охотится.
    private void noRoomForFood(BoryaEntity who, ServerLevel world3) {
        long now2 = world3.getGameTime();
        if (!who.inventory().roomForFood(who, world3, now2)) {
            this.chestNoRoomTo = now2 + NO_ROOM_BREAK_TIME;
            McFriend.LOGGER.info("Боря: голоден — к сундукам за едой {} с не хожу, места в мешке не сделать", NO_ROOM_BREAK_TIME / 20L);
        }
    }

    static boolean fit(Animal a) {
        EntityType<?> tr = a.getType();
        return (tr == EntityType.COW || tr == EntityType.PIG || tr == EntityType.CHICKEN || tr == EntityType.SHEEP)
            && a.isAlive()
            && !a.isBaby()
            && !a.hasCustomName()
            && !a.isLeashed();
    }

    private Animal foundBeast(BoryaEntity who, ServerLevel world3, int far, long now2) {
        this.cannotReach2.values().removeIf(to -> to < now2);
        this.pen3.values().removeIf(z2 -> z2.to() < now2);
        Animal best2 = null;
        double nearest = (double)far * far;

        for (Animal a : world3.getEntitiesOfClass(Animal.class, who.getBoundingBox().inflate(far, 8.0, far), Eat::fit)) {
            double d = who.distanceToSqr(a);
            if (this.inWater.contains(a.getUUID())) {
                if (a.isInWater()) {
                    continue;
                }

                this.inWater.remove(a.getUUID());
            }

            if (!(d > nearest) && !this.cannotReach2.containsKey(a.getUUID()) && !this.inPen(world3, a, now2)) {
                best2 = a;
                nearest = d;
            }
        }

        return best2;
    }

    private boolean inPen(ServerLevel world3, Animal a, long now2) {
        Eat.Pen was = this.pen3.get(a.getUUID());
        if (was != null && was.where().distManhattan(a.blockPosition()) <= 2) {
            return was.yes();
        }

        boolean yes = pen2(world3, a.blockPosition());
        this.pen3.put(a.getUUID(), new Eat.Pen(yes, a.blockPosition(), now2 + 600L));
        McFriend.LOGGER
            .info(
                "Боря: голоден — {} {}: {}", new Object[]{a.getName().getString(), a.blockPosition().toShortString(), yes ? "в загоне, не трогаю" : "не в загоне"}
            );
        return yes;
    }

    static boolean pen2(ServerLevel world3, BlockPos startN) {
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<Long> were = new HashSet<>();
        queue.add(startN);
        were.add(startN.asLong());
        boolean fence = false;
        int cell2 = 0;

        while (!queue.isEmpty()) {
            BlockPos p = queue.poll();
            if (Math.abs(p.getX() - startN.getX()) > 16 || Math.abs(p.getZ() - startN.getZ()) > 16 || ++cell2 > 400) {
                return false;
            }

            for (Direction sides : Plane.HORIZONTAL) {
                BlockPos q = p.relative(sides);
                if (were.add(q.asLong())) {
                    if (!world3.isLoaded(q)) {
                        return true;
                    }

                    BlockState feet = world3.getBlockState(q);
                    if (fence(feet) || fence(world3.getBlockState(q.above()))) {
                        fence = true;
                    } else if (feet.getCollisionShape(world3, q).isEmpty()) {
                        queue.add(q);
                    }
                }
            }
        }

        return fence;
    }

    private static boolean fence(BlockState s) {
        return s.is(BlockTags.FENCES) || s.is(BlockTags.WALLS) || s.is(BlockTags.FENCE_GATES);
    }

    private void takeWeapon(BoryaEntity who) {
        if (!Gear.bestSword(who).isEmpty()) {
            who.gear().tookOutSword(who, null);
        } else {
            ItemStack axe = Axes.best2(who);
            if (!axe.isEmpty() && axe != who.getMainHandItem()) {
                Container sack = who.bag();

                for (int i = 0; i < sack.getContainerSize(); i++) {
                    if (sack.getItem(i) == axe) {
                        sack.setItem(i, who.getMainHandItem());
                        who.setItemInHand(InteractionHand.MAIN_HAND, axe);
                        this.byTakeAxe = true;
                        return;
                    }
                }
            }
        }
    }

    private void hunt(BoryaEntity who, ServerLevel world3, long now2) {
        Animal z2 = this.beast;
        if (z2 == null) {
            this.ended = true;
        } else if (!z2.isAlive()) {
            if (z2.getLastHurtByMob() == who) {
                McFriend.LOGGER.info("Боря: голоден — добыл {}", z2.getName().getString());
                Remark.say2(who, Lines.FOOD_MINES, this.huntWhose);
                this.nearestToward = Double.MAX_VALUE;
                this.nearestIn = now2;
                this.whereKilled = z2.position();
                this.step2 = Eat.Step.PICKS_UP;
                this.stepWith = now2;
                Vec3 there2 = this.whereKilled;
                who.wanted("голод: охота", e -> e.position().distanceToSqr(there2) < 64.0 && withHunt(e.getItem()), now2 + 400L + 40L);
            } else {
                this.beast = null;
                if (!this.huntFar(who, world3, now2)) {
                    this.ended = true;
                }
            }
        } else if (now2 - this.stepWith > 600L) {
            McFriend.LOGGER.info("Боря: голоден — {} не догнать, бросаю", z2.getName().getString());
            Remark.say2(who, Lines.FOOD_BY_RUN, null);
            this.asked2(Lines.FOOD_HUNT_NOT_LEFT_PLACE, now2 + 600L);
            this.cannotReach2.put(z2.getUUID(), now2 + 1200L);
            this.ended = true;
        } else {
            who.gear().fightHim(who);
            this.look2(who, z2);
            if (!(who.distanceTo(z2) > 2.6) && who.hasLineOfSight(z2)) {
                this.notSteppedTo = 0;
                this.byShoreWith = -1L;
                if (this.trip >= 0 && who.trip() == this.trip) {
                    who.stop();
                    this.trip = -1;
                }

                if (now2 >= this.readyIn) {
                    this.hit(who, z2, now2);
                }
            } else {
                this.caughtUp(who, world3, z2, now2);
            }
        }
    }

    private void caughtUp(BoryaEntity who, ServerLevel world3, Animal z2, long now2) {
        BlockPos there2 = z2.blockPosition();
        boolean leave2 = this.whereTo == null || there2.distSqr(this.whereTo) > 2.25;
        boolean stands = this.trip < 0 || who.trip() != this.trip;
        if (z2.isInWater() && stands && this.whereTo != null && !who.isInWater()) {
            this.trip = -1;
            if (this.byShoreWith < 0L) {
                this.byShoreWith = now2;
                McFriend.LOGGER
                    .info("Боря: голоден — {} {} в воде, с берега не достаю, смотрю пару секунд", z2.getName().getString(), z2.blockPosition().toShortString());
            }

            if (now2 - this.byShoreWith >= 40L) {
                this.byShoreWith = -1L;
                McFriend.LOGGER
                    .info(
                        "Боря: голоден — {} {} в воде, с берега не достать, бросаю, пока не выйдет на сушу",
                        z2.getName().getString(),
                        z2.blockPosition().toShortString()
                    );
                this.inWater.add(z2.getUUID());
                Remark.say2(who, Lines.FOOD_BEAST_IN_WATER, null);
                if (!this.huntFar(who, world3, now2)) {
                    this.ended = true;
                }
            }
        } else {
            this.byShoreWith = -1L;
            if (this.trip >= 0 && who.trip() != this.trip) {
                this.trip = -1;
                if (z2.isInWater()) {
                    McFriend.LOGGER
                        .info(
                            "Боря: голоден — {} {} в воде, с берега не достать, бросаю, пока не выйдет на сушу",
                            z2.getName().getString(),
                            z2.blockPosition().toShortString()
                        );
                    this.inWater.add(z2.getUUID());
                    Remark.say2(who, Lines.FOOD_BEAST_IN_WATER, null);
                    if (!this.huntFar(who, world3, now2)) {
                        this.ended = true;
                    }

                    return;
                }

                if (!leave2 && ++this.notSteppedTo >= 2) {
                    McFriend.LOGGER.info("Боря: голоден — до {} {} не дойти, бросаю", z2.getName().getString(), there2.toShortString());
                    this.notTookOut(who, z2, now2);
                    this.cannotReach2.put(z2.getUUID(), now2 + 1200L);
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
                who.caughtUp(who.distanceTo(z2) > 6.0);
                if (who.sendTo(there2)) {
                    this.trip = who.trip();
                }
            }
        }
    }

    private ServerPlayer whoTookAway(ServerLevel world3, List<ItemEntity> lying) {
        ServerPlayer tookAway = null;
        Set<UUID> exists = new HashSet<>();

        for (ItemEntity e : lying) {
            exists.add(e.getUUID());
        }

        Iterator<Entry<UUID, ItemEntity>> it = this.mines2.entrySet().iterator();

        while (it.hasNext()) {
            Entry<UUID, ItemEntity> was = it.next();
            if (!exists.contains(was.getKey())) {
                it.remove();
                ItemEntity e = was.getValue();
                if (tookAway == null) {
                    Item what = e.getItem().getItem();

                    for (ServerPlayer you : world3.players()) {
                        Map<Item, Integer> was2 = this.wasTowardYou.get(you.getUUID());
                        if (!you.isSpectator()
                            && you.position().distanceTo(e.position()) <= 3.0
                            && was2 != null
                            && you.getInventory().countItem(what) > was2.getOrDefault(what, 0)) {
                            tookAway = you;
                            break;
                        }
                    }
                }
            }
        }

        for (ItemEntity e : lying) {
            if (this.mines2.putIfAbsent(e.getUUID(), e) == null) {
                Item what = e.getItem().getItem();

                for (ServerPlayer you : world3.players()) {
                    if (you.distanceTo(e) <= 32.0) {
                        this.wasTowardYou.computeIfAbsent(you.getUUID(), toward -> new HashMap<>()).putIfAbsent(what, you.getInventory().countItem(what));
                    }
                }
            }
        }

        return tookAway;
    }

    private void hit(BoryaEntity who, Animal z2, long now2) {
        this.readyIn = now2 + 12L;
        who.swing(InteractionHand.MAIN_HAND);
        ItemStack hand = who.getMainHandItem();
        boolean weapon = Gear.tierSword(hand) > 0 || Axes.tier(hand) > 0;
        float STRENGTH = weapon ? Gear.damage(hand, z2) : 2.0F;
        if (z2.hurt(who.damageSources().mobAttack(who), STRENGTH)) {
            who.setLastHurtMob(z2);
            who.playSound(weapon ? SoundEvents.PLAYER_ATTACK_STRONG : SoundEvents.PLAYER_ATTACK_WEAK, 1.0F, 1.0F);
            if (weapon) {
                hand.hurtAndBreak(1, who, EquipmentSlot.MAINHAND);
            }
        }
    }

    static boolean withHunt(ItemStack s) {
        return Food.edible(s) || s.is(Items.LEATHER) || s.is(Items.FEATHER) || s.is(ItemTags.WOOL);
    }

    private void picksUp(BoryaEntity who, ServerLevel world3, long now2) {
        List<ItemEntity> lying = world3.getEntitiesOfClass(
            ItemEntity.class, new net.minecraft.world.phys.AABB(BlockPos.containing(this.whereKilled)).inflate(8.0), ex -> ex.isAlive() && withHunt(ex.getItem())
        );
        ServerPlayer tookAway = this.whoTookAway(world3, lying);
        if (tookAway != null) {
            McFriend.LOGGER.info("Боря: голоден — ты подобрал мою добычу, прошу назад");
            who.bubble().breakOff(this.huntWhose);
            who.notWanted("голод: охота");
            this.look2(who, null);
            this.you = tookAway;
            this.own = true;
            this.askedQuestion = false;
            this.reminded = false;
            this.step2 = Eat.Step.ASKED;
            this.stepWith = now2;
            this.mines2.clear();
            this.wasTowardYou.clear();
        } else {
            boolean pulled = false;

            for (ItemEntity e : lying) {
                if (e.isAlive() && e.isInWater() && !Pickup.tookOut2(who, e) && e.distanceTo(who) <= 4.0 && who.hasLineOfSight(e) && who.pull(e)) {
                    McFriend.LOGGER
                        .info(
                            "Боря: голоден — добыча {} на воде в {} бл: притянул к себе",
                            e.getItem().getHoverName().getString(),
                            String.format(Locale.ROOT, "%.1f", e.distanceTo(who))
                        );
                    pulled = true;
                }
            }

            if (pulled) {
                lying = lying.stream().filter(Entity::isAlive).toList();
            }

            ItemEntity nearest = lying.stream().min(Comparator.comparingDouble(ex -> ex.distanceToSqr(who))).orElse(null);
            if (nearest != null && !Pickup.tookOut2(who, nearest)) {
                double d3 = nearest.distanceTo(who);
                if (d3 < this.nearestToward - 0.5) {
                    this.nearestToward = d3;
                    this.nearestIn = now2;
                } else if (now2 - this.nearestIn > 100L) {
                    McFriend.LOGGER
                        .info(
                            "Боря: голоден — к добыче {} не подойти 5 с, бросаю{}",
                            nearest.blockPosition().toShortString(),
                            nearest.isInWater() ? " (в воде)" : ""
                        );
                    if (nearest.isInWater()) {
                        Remark.say2(who, Lines.FOOD_MEAT_IN_WATER, null);
                    }

                    lying = List.of();
                }
            }

            if (!lying.isEmpty() && now2 - this.stepWith <= 400L) {
                ItemEntity nearest2 = lying.get(0);

                for (ItemEntity e : lying) {
                    if (e.distanceToSqr(who) < nearest2.distanceToSqr(who)) {
                        nearest2 = e;
                    }
                }

                this.look2(who, nearest2);
                if (Pickup.tookOut2(who, nearest2)) {
                    if (this.trip >= 0 && who.trip() == this.trip) {
                        who.stop();
                        this.trip = -1;
                    }
                } else {
                    if (now2 - this.sentOffIn >= 20L
                        && (who.goalsMove() == null || this.whereTo == null || nearest2.blockPosition().distSqr(this.whereTo) > 2.25)) {
                        this.sentOffIn = now2;
                        this.whereTo = nearest2.blockPosition();
                        if (who.sendTo(nearest2.blockPosition())) {
                            this.trip = who.trip();
                        }
                    }
                }
            } else {
                who.notWanted("голод: охота");
                this.look2(who, null);
                this.hunt2 = true;
                this.ate(who);
            }
        }
    }

    private boolean huntFar(BoryaEntity who, ServerLevel world3, long now2) {
        if (!(stock(who) >= 10.0) && mayHunt(who, world3, satiety(who))) {
            Animal more = this.foundBeast(who, world3, who.switched("ходить за мной") ? 16 : 64, now2);
            if (more == null) {
                return false;
            }

            this.beast = more;
            this.step2 = Eat.Step.HUNT;
            this.stepWith = now2;
            this.whereTo = null;
            this.notSteppedTo = 0;
            this.byShoreWith = -1L;
            this.trip = -1;
            this.takeWeapon(who);
            return true;
        } else {
            return false;
        }
    }

    private void beganGoAround(BoryaEntity who, ServerLevel world3) {
        this.goAroundYou = nearby(who, world3);
        this.goAroundWith = this.goAroundYou != null ? this.goAroundYou.position() : who.position();
        Vec3 toward = who.position().subtract(this.goAroundWith);
        this.goAroundCorner = toward.horizontalDistanceSqr() < 1.0 ? who.getRandom().nextDouble() * Math.PI * 2.0 : Math.atan2(toward.z, toward.x);
        this.goAroundPoint = 0;
        this.trip = -1;
        McFriend.LOGGER.info("Боря: голоден — зверей в {} бл нет, обхожу округу {}", 64, this.goAroundYou != null ? "вокруг тебя" : "вокруг себя");
    }

    private void goAround(BoryaEntity who, ServerLevel world3, long now2) {
        if (!this.beastAlongPath(who, world3, now2, false)) {
            if (this.goAroundPoint >= 8) {
                who.hunger().goAround(now2);
                McFriend.LOGGER.info("Боря: голоден — обошёл округу, зверей нет");
                this.asked2(Lines.FOOD_GO_AROUND, now2 + 600L);
                this.ended = true;
            } else if (this.trip >= 0) {
                boolean go2 = who.trip() == this.trip;
                boolean far = this.goAroundYou != null
                    && this.goAroundYou.isAlive()
                    && this.goAroundYou.level() == world3
                    && who.distanceTo(this.goAroundYou) > 64.0 * (this.goAroundWidth ? 2.0 : 1.0);
                boolean stands = false;
                if (go2 && now2 - this.pointCheck >= 60L) {
                    double d3 = who.position().distanceTo(Vec3.atBottomCenterOf(this.pointWhereTo));
                    stands = d3 > this.pointWas - 2.0;
                    this.pointWas = d3;
                    this.pointCheck = now2;
                }

                if (!go2 || far || stands || now2 - this.pointWith >= 600L) {
                    if (go2) {
                        who.stop();
                    }

                    if (far || stands) {
                        McFriend.LOGGER
                            .info("Боря: голоден — обход: к точке {} {}, дальше", this.goAroundPoint + 1, far ? "ушёл бы от тебя дальше 64" : "не подойти");
                    }

                    this.trip = -1;
                    this.goAroundPoint++;
                }
            } else {
                boolean aroundYou = this.goAroundYou != null && this.goAroundYou.isAlive() && this.goAroundYou.level() == world3;
                Vec3 center = aroundYou ? this.goAroundYou.position() : this.goAroundWith;
                double radius = (this.goAroundYou != null ? 48.0 : 64.0) * (this.goAroundWidth ? 2.0 : 1.0);
                double corner2 = this.goAroundCorner + this.goAroundPoint * (Math.PI / 4);
                BlockPos whereTo = null;

                for (double r : new double[]{radius, radius - 12.0, radius - 24.0, radius + 12.0}) {
                    whereTo = onPrepGround(world3, Mth.floor(center.x + Math.cos(corner2) * r), Mth.floor(center.z + Math.sin(corner2) * r));
                    if (whereTo != null) {
                        break;
                    }
                }

                if (whereTo == null) {
                    McFriend.LOGGER.info("Боря: голоден — обход: точка {} из {} в воде, в лаве или не загружена, дальше", this.goAroundPoint + 1, 8);
                    this.goAroundPoint++;
                } else {
                    McFriend.LOGGER.info("Боря: голоден — обход: точка {} из {}, {}", new Object[]{this.goAroundPoint + 1, 8, whereTo.toShortString()});
                    who.hurry(false);
                    who.swimming(false);
                    who.building3(false);
                    if (who.sendTo(whereTo)) {
                        this.trip = who.trip();
                        this.pointWith = now2;
                        this.pointWhereTo = whereTo;
                        this.pointWas = who.position().distanceTo(Vec3.atBottomCenterOf(whereTo));
                        this.pointCheck = now2;
                    } else {
                        this.goAroundPoint++;
                    }
                }
            }
        }
    }

    private void home2(BoryaEntity who, ServerLevel world3, long now2) {
        HomeMemory.Home home = who.home().home();
        if (home == null || now2 - this.stepWith > 6000L || Math.hypot(who.getX() - home.x(), who.getZ() - home.z()) <= 48.0) {
            this.ended = true;
        } else if (!this.beastAlongPath(who, world3, now2, true)) {
            this.goFar(who, BlockPos.containing(home.x(), home.lower() + 1, home.z()), now2);
        }
    }

    private void towardYouDat(BoryaEntity who, ServerLevel world3, long now2) {
        ServerPlayer you = this.towardYouDat;
        if (you == null
            || !you.isAlive()
            || you.level() != world3
            || you.isSpectator()
            || now2 - this.stepWith > 6000L
            || who.distanceTo(you) <= 48.0
            || who.mine().youUnreachable()) {
            this.ended = true;
        } else if (!this.beastAlongPath(who, world3, now2, true)) {
            this.goFar(who, you.blockPosition(), now2);
        }
    }

    private void goFar(BoryaEntity who, BlockPos whereTo, long now2) {
        boolean go2 = this.trip >= 0 && who.trip() == this.trip;
        if ((!go2 || this.whereTo != null && !(this.whereTo.distSqr(whereTo) < 64.0)) && now2 - this.sentOffIn >= 40L) {
            this.sentOffIn = now2;
            this.whereTo = whereTo;
            who.hurry(true);
            who.swimming(true);
            who.building3(false);
            if (who.sendTo(whereTo)) {
                this.trip = who.trip();
            }
        }
    }

    private boolean beastAlongPath(BoryaEntity who, ServerLevel world3, long now2, boolean hurries) {
        if ((now2 - this.stepWith) % 20L == 0L && (mayHunt(who, world3, satiety(who)) || hurries && satiety(who) < 3.0)) {
            Animal z2 = this.foundBeast(who, world3, 64, now2);
            if (z2 == null) {
                return false;
            }

            McFriend.LOGGER.info("Боря: голоден — по пути нашёл {} {}, охочусь", z2.getName().getString(), z2.blockPosition().toShortString());
            if (who.hasLineOfSight(z2)) {
                Remark.say2(who, Lines.FOOD_NOTICED, null);
            }

            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
            }

            this.beast = z2;
            this.step2 = Eat.Step.HUNT;
            this.stepWith = now2;
            this.whereTo = null;
            this.notSteppedTo = 0;
            this.trip = -1;
            this.leave(who);
            this.takeWeapon(who);
            return true;
        } else {
            return false;
        }
    }

    private static BlockPos onPrepGround(ServerLevel world3, int x, int z) {
        BlockPos lower = new BlockPos(x, world3.getMinBuildHeight(), z);
        if (!world3.hasChunkAt(lower)) {
            return null;
        }

        BlockPos feet = new BlockPos(x, world3.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
        return world3.getFluidState(feet).isEmpty() && world3.getFluidState(feet.below()).isEmpty() && !Terrain.burning(world3, feet.below()) ? feet : null;
    }

    private void asked2(BoryaEntity who, ServerLevel world3, long now2) {
        ServerPlayer you = this.you;
        if (you == null || !you.isAlive() || you.level() != world3 || you.isSpectator()) {
            this.ended = true;
        } else if (who.mine().youUnreachable()) {
            McFriend.LOGGER.info("Боря: голоден — ты в шахте, вниз просить не иду");
            who.hunger().notWait();
            if (this.askedQuestion) {
                who.hunger().didNotAsk();
            }

            this.ended = true;
        } else {
            long to = this.takeTo;

            for (BoryaEntity.PickedUp p : who.picksUp()) {
                if (p.whenName() > this.takeTo) {
                    to = Math.max(to, p.whenName());
                    if (p.offFrom() == you) {
                        if (this.atOnce.isEmpty()) {
                            this.atOnceWith = now2;
                        }

                        this.atOnce.add(p);
                    }
                }
            }

            this.takeTo = to;
            if (!this.atOnce.isEmpty()) {
                BoryaEntity.PickedUp answer = answer(this.atOnce);
                if (!mayFromHand(answer.what()) && now2 - this.atOnceWith < 80L && foodInPlace(who, world3, you, this.atOnce, now2)) {
                    this.wait2(who, world3, you, now2);
                    return;
                }

                if (this.atOnce.size() > 1) {
                    McFriend.LOGGER
                        .info("Боря: голоден — ты кинул разом {} вещей: отвечаю на {}, прочее молча себе", this.atOnce.size(), answer.what().getHoverName().getString());
                }

                this.atOnce.clear();
                if (this.askedQuestion
                    || this.reminded
                    || mayFromHand(answer.what())
                    || answer.what().is(Items.GOLDEN_APPLE)
                    || answer.what().is(Items.ENCHANTED_GOLDEN_APPLE)) {
                    this.askedQuestion = false;
                    who.hunger().notWait();
                    this.far2(who, you, answer.what(), now2);
                    return;
                }
            }

            if (!this.askedQuestion) {
                double d = who.distanceTo(you);
                if (!(d > 80.0) && now2 - this.stepWith <= 1200L) {
                    if (d <= 10.0) {
                        this.nearbyAsked = true;
                    } else if (d > 16.0) {
                        this.nearbyAsked = false;
                    }

                    if (this.notNearest(who, you, now2) && Teleport.towardYouDatNoRoad(who, you, "голоден, иду просить еду")) {
                        this.nearestWith = -1L;
                    } else if (!this.nearbyAsked) {
                        this.alongWillReach(who, you.blockPosition(), 3.0);
                    } else if (!Sights.sawYouDat(who, you)) {
                        BlockPos fromWhere = Sights.fromWhereSaw(who, you);
                        this.alongWillReach(who, fromWhere != null ? fromWhere : you.blockPosition(), fromWhere != null ? 1.0 : 3.0);
                    } else {
                        if (this.trip >= 0 && who.trip() == this.trip) {
                            who.stop();
                            this.trip = -1;
                        }

                        this.look2(who, you);
                        if (!who.bubble().say() || now2 - this.stepWith >= 100L) {
                            ResourceLocation kind = this.own ? Lines.FOOD_MY : (this.reminded ? Lines.FOOD_REMINDED : this.requestWord(who, now2));
                            if (!Remark.say2(who, kind, this)) {
                                who.bubble().say2(phrase(who, kind), "спокойно", this);
                            }

                            this.askedQuestion = true;
                            this.askedQuestionIn = now2;
                            this.waitTo = now2 + (this.reminded ? 30 : 10) * 20L;
                            who.hunger().wait2(you.getUUID());
                            who.hunger().asked(now2);
                            McFriend.LOGGER.info("Боря: голоден — прошу у тебя еду ({}), жду ответа колесом", kind.getPath());
                        }
                    }
                } else {
                    this.ended = true;
                }
            } else if (who.weather().outsideRain() && !who.weather().inSheltered()) {
                McFriend.LOGGER.info("Боря: голоден — пошёл дождь, ждать ответа не стал, прячусь");
                who.hunger().notWait();
                who.hunger().didNotAsk();
                this.ended = true;
            } else {
                boolean no = who.hunger().answerNo2();
                if (!no && now2 <= this.waitTo) {
                    this.wait2(who, world3, you, now2);
                } else if (!no && !this.reminded && !this.own) {
                    McFriend.LOGGER.info("Боря: голоден — ты промолчал, напоминаю");
                    this.reminded = true;
                    this.askedQuestion = false;
                    this.stepWith = now2 - 100L;
                } else {
                    McFriend.LOGGER.info("Боря: голоден — ты {}", no ? "ответил «Нет»" : "промолчал");
                    who.hunger().notWait();
                    if (this.own) {
                        Remark.say2(who, Lines.FOOD_MY_NO, null);
                        who.pouts(you, now2 + 1200L);
                        who.hurtBehindMines(now2 + 1200L);
                    } else {
                        Remark.say2(who, Lines.FOOD_WELL_THEN_ALRIGHT, null);
                    }

                    this.ended = true;
                }
            }
        }
    }

    static String phrase(BoryaEntity who, ResourceLocation kind) {
        Lines.Phrase f = Lines.aboutIt(kind, who, who.met(), who.getRandom());
        if (!f.empty()) {
            return f.text();
        } else {
            return Lines.FOOD_REMINDED.equals(kind) ? "дай пожалуйста еды чувак" : "есть что поесть?";
        }
    }

    private void wait2(BoryaEntity who, ServerLevel world3, ServerPlayer you, long now2) {
        ItemEntity thing2 = this.throwName3(who, world3, you, now2);
        if (thing2 == null) {
            this.look2(who, you);
            if (who.switched("ходить за мной")) {
                if (this.alongWillReach(who, you.blockPosition(), 3.0) && this.trip >= 0 && who.trip() == this.trip) {
                    who.stop();
                    this.trip = -1;
                }
            } else {
                if (this.trip >= 0 && who.trip() == this.trip) {
                    who.stop();
                    this.trip = -1;
                }
            }
        } else {
            this.waitTo++;
            this.look2(who, thing2);
            if (Pickup.tookOut2(who, thing2)) {
                if (this.trip >= 0 && who.trip() == this.trip) {
                    who.stop();
                    this.trip = -1;
                }

                // Поднимает сам сбор вещей; если не выходит, ожидание ответа больше не продлеваю.
                this.cannotTake(who, thing2, now2);
            } else {
                if (now2 - this.sentOffIn >= 20L && (who.goalsMove() == null || this.whereTo == null || thing2.blockPosition().distSqr(this.whereTo) > 2.25)) {
                    this.sentOffIn = now2;
                    this.whereTo = thing2.blockPosition();
                    if (who.sendTo(thing2.blockPosition())) {
                        this.trip = who.trip();
                    }
                }
            }
        }
    }

    private ItemEntity throwName3(BoryaEntity who, ServerLevel world3, ServerPlayer you, long now2) {
        ItemEntity nearest2 = null;

        for (ItemEntity e : world3.getEntitiesOfClass(
            ItemEntity.class,
            who.getBoundingBox().inflate(8.0),
            ex -> ex.isAlive() && ex.getOwner() == you && Pickup.lying(ex) && !who.flowerTrash(ex) && this.mayTake(ex, now2)
        )) {
            if (nearest2 == null || e.distanceToSqr(who) < nearest2.distanceToSqr(who)) {
                nearest2 = e;
            }
        }

        return nearest2;
    }

    private static BoryaEntity.PickedUp answer(List<BoryaEntity.PickedUp> atOnce) {
        for (BoryaEntity.PickedUp p : atOnce) {
            if (mayFromHand(p.what())) {
                return p;
            }
        }

        for (BoryaEntity.PickedUp p : atOnce) {
            if (p.what().is(Items.GOLDEN_APPLE) || p.what().is(Items.ENCHANTED_GOLDEN_APPLE)) {
                return p;
            }
        }

        return atOnce.get(0);
    }

    private static boolean foodInPlace(BoryaEntity who, ServerLevel world3, ServerPlayer you, List<BoryaEntity.PickedUp> atOnce, long now2) {
        long with = Long.MAX_VALUE;
        long along = Long.MIN_VALUE;

        for (BoryaEntity.PickedUp p : atOnce) {
            with = Math.min(with, p.throwName3());
            along = Math.max(along, p.throwName3());
        }

        for (ItemEntity e : world3.getEntitiesOfClass(
            ItemEntity.class, who.getBoundingBox().inflate(8.0), ex -> ex.isAlive() && ex.getOwner() == you && mayFromHand(ex.getItem())
        )) {
            long throwName = now2 - e.getAge();
            if (throwName >= with - 30L && throwName <= along + 30L) {
                return true;
            }
        }

        return false;
    }

    private void far2(BoryaEntity who, ServerPlayer you, ItemStack far2, long now2) {
        if (Food.brew(far2)) {
            return;
        }
        McFriend.LOGGER.info("Боря: голоден — ты дал {}", far2.getHoverName().getString());
        if (mayFromHand(far2)) {
            ItemStack inSack = inSack(who, far2);
            if (!inSack.isEmpty()) {
                this.thank = true;
                this.beganExists(who, inSack);
            } else {
                Remark.say2(who, this.own ? Lines.FOOD_MY_THANKS : Lines.FOOD_THANKS, null);
                this.ended = true;
            }
        } else if (!far2.is(Items.GOLDEN_APPLE) && !far2.is(Items.ENCHANTED_GOLDEN_APPLE)) {
            this.show2(who, Toss.take(who.bag(), far2, far2.getCount()), you, now2);
            Remark.say2(who, Lines.FOOD_NOT_FOOD, null);
            if (!this.reminded) {
                this.reminded = true;
                this.stepWith = now2;
            } else {
                this.ended = true;
            }
        } else {
            if (!Remark.say2(who, Lines.FOOD_GOLD_IN_PLACE, this)) {
                who.bubble().say2(phrase(who, Lines.FOOD_REMINDED), "спокойно", this);
            }

            this.reminded = true;
            this.askedQuestion = true;
            this.askedQuestionIn = now2;
            this.waitTo = now2 + 600L;
            who.hunger().wait2(you.getUUID());
            McFriend.LOGGER.info("Боря: голоден — ты дал яблоко вместо еды: сберегу, жду обычную еду");
        }
    }

    private static ItemStack inSack(BoryaEntity who, ItemStack how) {
        Container sack = who.bag();

        for (int i = 0; i < sack.getContainerSize(); i++) {
            ItemStack s = sack.getItem(i);
            if (!s.isEmpty() && ItemStack.isSameItemSameComponents(s, how)) {
                return s;
            }
        }

        return ItemStack.EMPTY;
    }

    private boolean alongWillReach(BoryaEntity who, BlockPos whereTo, double nearest) {
        double dx = who.getX() - (whereTo.getX() + 0.5);
        double dz = who.getZ() - (whereTo.getZ() + 0.5);
        if (Math.hypot(dx, dz) <= nearest && Math.abs(who.getY() - whereTo.getY()) < 2.5) {
            return true;
        }

        boolean go2 = this.trip >= 0 && who.trip() == this.trip;
        boolean went = this.sentOff == null || this.sentOff.distSqr(whereTo) > 9.0;
        if (!go2 || went) {
            who.swimming(true);
            who.building3(false);
            who.hurry(true);
            if (who.sendTo(whereTo)) {
                this.trip = who.trip();
                this.sentOff = whereTo.immutable();
            }
        }

        return false;
    }

    private void alongTheWay(BoryaEntity who, ServerLevel world3, double sated) {
        if (who.tickCount % 20 == 0) {
            long now2 = world3.getGameTime();
            if (who.getHealth() < who.getMaxHealth() * 0.35F && now2 >= this.goldIn) {
                for (int i = 0; i < who.bag().getContainerSize(); i++) {
                    ItemStack s = who.bag().getItem(i);
                    if (s.is(Items.GOLDEN_APPLE) || s.is(Items.ENCHANTED_GOLDEN_APPLE)) {
                        who.eat(world3, s.copyWithCount(1), (FoodProperties)s.get(DataComponents.FOOD));
                        s.shrink(1);
                        this.goldIn = now2 + 600L;
                        Remark.say2(who, Lines.FOOD_GOLD_ATE, null);
                        McFriend.LOGGER.info("Боря: съел золотое яблоко от беды, здоровье {}", who.getHealth());
                        return;
                    }
                }
            }

            if (who.switched("ходить за мной") && sated >= 5.0 && sated < 7.0 && now2 >= this.grumbleIn) {
                if (this.grumbleIn != 0L) {
                    Remark.say2(who, Lines.FOOD_GRUMBLE, null);
                }

                this.grumbleIn = now2 + (this.grumbleIn == 0L ? 600 + who.getRandom().nextInt(600) : 2400 + who.getRandom().nextInt(1200));
            }

            if (world3.getNearestPlayer(who, 8.0) instanceof ServerPlayer you && !you.isSpectator() && who.hasLineOfSight(you)) {
                if (you.getFoodData().getFoodLevel() <= 6 && now2 >= this.fromGaveOwnIn && !who.angry()) {
                    for (int i = 0; i < who.bag().getContainerSize(); i++) {
                        ItemStack s = who.bag().getItem(i);
                        if (Food.edible(s) && !s.is(Items.GOLDEN_APPLE) && !s.is(Items.ENCHANTED_GOLDEN_APPLE)) {
                            this.fromGaveOwnIn = now2 + 6000L;
                            Remark.say2(who, Lines.FOOD_GIVES_OWN, null);
                            this.deferred3(1, you, now2);
                            McFriend.LOGGER.info("Боря: у тебя полоска еды почти пустая — отдал своё");
                            return;
                        }
                    }
                }

                if (youFood(you) && askedWouldPiece(who, sated) && who.hunger().mayPiece(now2) && Remark.say2(who, Lines.FOOD_YOU_FOOD, null)) {
                    who.hunger().piece(you.getUUID(), now2);
                }
            }
        }
    }

    static boolean youFood(Player you) {
        return you.isUsingItem() && Food.edible(you.getUseItem());
    }

    static boolean askedWouldPiece(BoryaEntity who, double sated) {
        return sated < 7.0 && stock(who) <= 0.0 && !(who.tasks().current() instanceof Eat p && p.step2 == Eat.Step.FOOD);
    }

    private void deferred3(int howMany, ServerPlayer whomDat, long now2) {
        this.deferred2 = howMany;
        this.deferredWhomDat = whomDat;
        this.deferredWith = now2;
    }

    private void deferred(BoryaEntity who) {
        if (this.deferred2 != 0 && this.deferredWhomDat != null) {
            long now2 = who.level().getGameTime();
            String text = who.bubble().text();
            boolean word2 = text != null && WORD_FROM_GIVE.matcher(text.toLowerCase(Locale.ROOT)).find();
            if (now2 - this.deferredWith >= 5L && (word2 || !who.bubble().say() || now2 - this.deferredWith >= 100L)) {
                for (int i = 0; i < who.bag().getContainerSize() && this.deferred2 != 0; i++) {
                    ItemStack s = who.bag().getItem(i);
                    if (Food.edible(s) && !s.is(Items.GOLDEN_APPLE) && !s.is(Items.ENCHANTED_GOLDEN_APPLE)) {
                        int howMany = this.deferred2 < 0 ? s.getCount() : Math.min(this.deferred2, s.getCount());
                        Toss.underFeet(who, s.split(howMany), this.deferredWhomDat.position());
                        if (this.deferred2 > 0) {
                            this.deferred2 -= howMany;
                        }
                    }
                }

                this.deferred2 = 0;
                this.deferredWhomDat = null;
            }
        }
    }

    private boolean order(BoryaEntity who, ServerLevel world3) {
        long now2 = world3.getGameTime();
        ServerPlayer you = world3.getServer().getPlayerList().getPlayer(who.foundFood());
        if (this.atMet && this.atMetFor != who.foundFoodWith()) {
            this.atMet = false;
        }

        if (you != null && (now2 - who.foundFoodWith() <= 12000L || this.atMet)) {
            if (this.atMet) {
                if (you.level() == world3 && !(who.distanceTo(you) > 60.0)) {
                    this.atMet = false;
                    this.you = you;
                    this.plan = Eat.Plan.FROM_GIVE;
                    McFriend.LOGGER.info("Боря: «Найди еды» — ты ближе {} блоков, несу и отдаю", 60);
                    return true;
                } else {
                    return false;
                }
            } else {
                if (who.foundFoodCalledOver()) {
                    this.you = you;
                    this.plan = Eat.Plan.FROM_GIVE;
                    return true;
                }

                if (who.weather().outsideRain()) {
                    return false;
                }

                if (now2 < this.planTo) {
                    return this.plan != Eat.Plan.NOTHING;
                }

                this.planTo = now2 + 20L;
                if (this.orderWith != who.foundFoodWith()) {
                    this.orderWith = who.foundFoodWith();
                    this.orderWhereYou = you.position();
                    this.orderGoals = 4 + who.getRandom().nextInt(4);
                    this.orderCircle = 0;
                    this.foodSelf = false;
                }

                this.you = you;
                if (food2(who) >= this.orderGoals) {
                    this.plan = Eat.Plan.FROM_GIVE;
                    return true;
                }

                if (who.mine().deeper(who)) {
                    this.plan = Eat.Plan.FROM_GIVE;
                    return true;
                }

                this.beast = this.foundBeast(who, world3, 64, now2);
                Eat.Plan p = this.beast != null ? Eat.Plan.HUNT : (this.orderCircle < 2 ? Eat.Plan.GO_AROUND : Eat.Plan.FROM_GIVE);
                if (this.firstOfAllUp(who, world3, p)) {
                    this.plan = Eat.Plan.UP;
                    return true;
                }

                if (p == Eat.Plan.GO_AROUND) {
                    this.goAroundWidth = this.orderCircle == 1;
                    this.orderCircle++;
                }

                this.plan = p;
                return true;
            }
        } else {
            McFriend.LOGGER.info("Боря: «Найди еды» — тебя нет или ищу дольше 10 минут, бросаю");
            who.foundFood(null, 0L, false);
            this.atMet = false;
            return false;
        }
    }

    private void up(BoryaEntity who, ServerLevel world3, long now2) {
        if (this.trip < 0 || who.trip() != this.trip) {
            if (WalkerEntity.choice(world3, who.blockPosition())) {
                McFriend.LOGGER.info("Боря: голоден — выбрался наверх в {}, ищу еду отсюда", who.blockPosition().toShortString());
                this.ended = true;
            } else {
                if (this.trip < 0) {
                    who.hurry(false);
                    who.swimming(true);
                    who.building3(true);
                    if (who.choiceUp()) {
                        this.trip = who.trip();
                        McFriend.LOGGER.info("Боря: голоден — под землёй ({}), за едой сперва наверх", who.blockPosition().toShortString());
                        return;
                    }
                }

                this.upNotTo = now2 + 1200L;
                this.ended = true;
                McFriend.LOGGER.info("Боря: голоден — наверх не выбрался ({}), решаю, как было", who.blockPosition().toShortString());
            }
        }
    }

    private static int food2(BoryaEntity who) {
        int all2 = 0;

        for (int i = 0; i < who.bag().getContainerSize(); i++) {
            ItemStack s = who.bag().getItem(i);
            if (Food.edible(s) && !s.is(Items.GOLDEN_APPLE) && !s.is(Items.ENCHANTED_GOLDEN_APPLE)) {
                all2 += s.getCount();
            }
        }

        return all2;
    }

    private void fromGive(BoryaEntity who, ServerLevel world3, long now2) {
        ServerPlayer you = this.you;
        if (you != null && you.isAlive() && you.level() == world3) {
            if (this.fromGiveWith == 0L) {
                this.fromGiveWith = now2;
                this.far = this.orderWhereYou != null && you.position().distanceTo(this.orderWhereYou) > 24.0;
            }

            if (this.threwIn != 0L || !(who.distanceTo(you) > 3.5) && who.hasLineOfSight(you)) {
                this.look2(who, you);
                if (this.threwIn == 0L) {
                    if (this.trip >= 0 && who.trip() == this.trip) {
                        who.stop();
                        this.trip = -1;
                    }

                    int exists = food2(who);
                    ResourceLocation kind = who.foundFoodCalledOver()
                        ? (exists == 0 ? Lines.FOUND_BEHIND_ME_EMPTY : Lines.FOUND_BEHIND_ME_HOLD)
                        : (
                            exists == 0
                                ? Lines.FOUND_NOTHING
                                : (this.far ? Lines.FOUND_FOUND_YOU_DAT : (you.getInventory().getFreeSlot() < 0 ? Lines.FOUND_FULL : Lines.FOUND_HOLD))
                        );
                    Set<String> mark2 = new HashSet<>();
                    mark2.add("охота");

                    for (int i = 0; i < who.bag().getContainerSize(); i++) {
                        if (RAW.contains(who.bag().getItem(i).getItem())) {
                            mark2.add("сырое");
                        }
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
            } else if (who.distanceTo(you) > 60.0) {
                this.atMet = true;
                this.atMetFor = who.foundFoodWith();
                this.ended = true;
                McFriend.LOGGER.info("Боря: «Найди еды» — ты дальше {} блоков, ношу с собой, отдам при встрече", 60);
            } else if (this.notNearest(who, you, now2) && Teleport.towardYouDatNoRoad(who, you, "«Найди еды», несу тебе")) {
                this.nearestWith = -1L;
            } else if (now2 - this.fromGiveWith > 6000L) {
                McFriend.LOGGER.info("Боря: «Найди еды» — до тебя не дойти, бросаю");
                who.foundFood(null, 0L, false);
                this.ended = true;
            } else {
                if (now2 % 10L == 0L || this.gaze instanceof Animal) {
                    this.look2(who, Sights.sawYouDat(who, you) ? you : null);
                }

                this.goFar(who, you.blockPosition(), now2);
            }
        } else {
            who.foundFood(null, 0L, false);
            this.ended = true;
        }
    }

    private void asked2(ResourceLocation kind, long to) {
        this.requestWord = kind;
        this.requestWordTo = to;
    }

    private ResourceLocation requestWord(BoryaEntity who, long now2) {
        ResourceLocation own2 = this.requestWord != null && now2 <= this.requestWordTo ? this.requestWord : null;
        this.requestWord = null;
        if (Lines.FOOD_ARRIVED_HE.equals(own2)) {
            who.hunger().waitedUntil(who);
            return own2;
        }

        if (!who.hunger().waitYouDat() && !who.hunger().waitWould(who, now2)) {
            return own2 != null ? own2 : Lines.FOOD_ASKED;
        }

        who.hunger().waitedUntil(who);
        return Lines.FOOD_WAIT;
    }

    private void notTookOut(BoryaEntity who, Animal z2, long now2) {
        ResourceLocation kind = z2 instanceof Cow
            ? Lines.FOOD_NOT_TOOK_OUT_COW
            : (
                z2 instanceof Pig
                    ? Lines.FOOD_NOT_TOOK_OUT_PIG
                    : (z2 instanceof Sheep ? Lines.FOOD_NOT_TOOK_OUT_SHEEP : (z2 instanceof Chicken ? Lines.FOOD_NOT_TOOK_OUT_CHICKEN : null))
            );
        double higher = z2.getY() - who.getY();
        String where = higher > 1.5 ? "выше" : (higher < -1.5 ? "ниже" : "за преградой");
        if (kind != null) {
            Remark.say2(who, kind, null, Set.of(where));
        }

        this.asked2(Lines.FOOD_HUNT_NOT_LEFT_PLACE, now2 + 600L);
    }

    private void show2(BoryaEntity who, ItemStack what, ServerPlayer you, long now2) {
        this.fromGiveBack(who);
        if (!what.isEmpty()) {
            if (!who.getOffhandItem().isEmpty()) {
                Toss.toss(who, what, you.getEyePosition());
            } else {
                this.back = what;
                this.whomDat = you;
                this.backWith = now2;
                who.setItemInHand(InteractionHand.OFF_HAND, what);
                who.show2(true);
            }
        }
    }

    private void show(BoryaEntity who, long now2) {
        if (!this.back.isEmpty()) {
            Vec3 hand = who.position().add(0.0, 1.0, 0.0).add(Vec3.directionFromRotation(0.0F, who.yBodyRot).scale(0.6));
            Gaze.eye3(who, hand);
            if (now2 - this.backWith > 20L && !who.bubble().say() || now2 - this.backWith > 80L) {
                this.fromGiveBack(who);
            }
        }
    }

    private void fromGiveBack(BoryaEntity who) {
        if (!this.back.isEmpty()) {
            ItemStack what = who.getOffhandItem();
            who.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            who.show2(false);
            Gaze.release2(who, null);
            if (!what.isEmpty()) {
                Toss.toss(who, what, this.whomDat != null ? this.whomDat.getEyePosition() : who.getEyePosition());
            }

            this.back = ItemStack.EMPTY;
            this.whomDat = null;
        }
    }

    private void look2(BoryaEntity who, Object onPrep) {
        if (this.gaze != null && this.gaze != onPrep) {
            Gaze.release2(who, this.gaze);
        }

        this.gaze = onPrep;
        if (onPrep instanceof Entity who2) {
            Gaze.eye3(who, who2);
        } else if (onPrep instanceof Vec3 point) {
            Gaze.eye3(who, point);
        }
    }

    private record Pen(boolean yes, BlockPos where, long to) {
    }

    private enum Plan {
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

    private enum Step {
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
}
