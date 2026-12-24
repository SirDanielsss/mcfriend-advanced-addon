/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.minecraft.text.TranslatableText;

import it.unimi.dsi.fastutil.longs.LongListIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.module.dynamictrees.DynamicTreesModule;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.food.Food;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Breaking;
import net.donila.friend.move.Moves;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Sights;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.donila.friend.task.Teleport;
import net.donila.friend.task.WoodenThings;
import net.donila.friend.task.BlockStock;
import net.donila.friend.task.Workshop;
import net.donila.friend.task.Grove;
import net.donila.friend.wood.Axes;
import net.donila.friend.wood.Chops;
import net.donila.friend.wood.Request;
import net.donila.friend.wood.Trees;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.ToolItem;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.tag.ItemTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public final class Wood
implements Task {
    static final int RANK = 2;
    static final double HAND = 4.5;
    static final double ALONG_WILL_REACH = 2.5;
    static final int WAIT_AXE = 600;
    static final int WAIT_ANSWER = 1200;
    static final int RADIUS = 128;
    public static int radius = 128;
    static final int FAR2 = 256;
    static final double YOU_FAR = 60.0;
    static final double ALONG_STEPPED_TO = 60.0;
    static final double RAIN_YOU_NEARBY = 16.0;
    static final double HOME_FAR = 100.0;
    static final double TOWARD_SHELTERED = 6.0;
    static final int PILLAR_MAX = 32;
    private static final int SWING = 5;
    static final double RESEND_FAR = 3.0;
    private Trees.Search searching;
    private int trip = -1;
    private int upTripWire = -1;
    private long upNotTo;
    static final long UP_AGAIN = 1200L;
    private BlockPos sentOff;
    private long goTo;
    private BlockPos stands2;
    private Trees.Tree tree;
    private BlockPos choppedWood2;
    private BlockPos beat2;
    private double made;
    private int swing;
    private BlockPos jumpWith;
    private boolean sid;
    private long jumpIn;
    private int notOnPrepGround;
    private long pauseTo;
    private Vec3d stepOffFrom;
    private Vec3d stepWhereTo;
    private int stepTick;
    private int stepTick2;
    private final List<ItemEntity> throwName3 = new ArrayList<ItemEntity>();
    private long throwIn = -1L;
    private long picksUpTo = -1L;
    private boolean fromGiveAgain;
    private int again;
    private BoryaEntity.PickedUp sawPicksUp;
    private boolean ended;
    private boolean yields2;
    private Request requestWord;
    static final double TOOK_OUT_HEIGHT = 2.0;
    static final double TOOK_OUT_NEARBY = 3.0;
    static final double TOOK_OUT_SPIDER = 4.0;
    public static int cubeWall = 0;
    private Workshop workshop;
    private BlockPos ownCraftingTable;
    private boolean craftGo;
    private int logToCraft;
    private int stickToCraft;
    private Request.Step afterCraft;
    private long craftNotEarly;
    private int craftNotLeftPlace2;
    static final int CRAFT_ATTEMPTS = 2;
    static final double GO_STEP_AWAY = 1.5;
    static final double ONESELF_YOU_FAR = 48.0;
    static final int ONESELF_WITHOUT_HOME = 32;
    private Request changesFor;
    private int sawChanges;
    private final LongOpenHashSet badPlace = new LongOpenHashSet();
    private int notSteppedTo;
    private static final Vec3d[] PAST = new Vec3d[]{new Vec3d(0.35, 0.0, 0.0), new Vec3d(-0.35, 0.0, 0.0), new Vec3d(0.0, 0.0, 0.35), new Vec3d(0.0, 0.0, -0.35), new Vec3d(0.0, 0.35, 0.0), new Vec3d(0.0, -0.35, 0.0)};
    private final Set<BlockPos> cannotReach2 = new HashSet<BlockPos>();
    private BlockPos cannotReachFromWhere;
    public static final String BEHIND_ME = "за мной";
    static final int HELP_WITHOUT_COUNTS = 100000;
    static final int NEARBY_WITH_BY_YOU = 16;
    static final double SAW_CHOPPED_WOOD = 24.0;
    static final long CHOPPED_WOOD_NOW = 100L;
    static final double LEAVE_FAR = 20.0;
    static final int AFTER_LOADED = 200;
    static final int FAR_OFF_FROM_YOU_DAT = 64;
    private long refusalInSeries = -1L;
    static final double WAIT_NEARBY = 3.0;
    static final int SEARCHING_AGAIN = 40;
    private boolean searchingFar;
    private boolean waitABitWillSay;
    private long waitSearchIn;
    private final List<BlockPos> yourLog = new ArrayList<BlockPos>();
    static final int YOUR_ASIDE = 2;
    static final int YOUR_UP = 14;
    static final double STEP_SPEED = 0.216;
    static final int BRIDGE_MAX = 4;
    private long remainderTo = -1L;
    private BlockPos byRemainder;
    private Object gaze;
    private Request.Step gazeStep;
    static final double LOOK_ON_PREP_APPROACH = 32.0;
    static final double LOOK_ON_PREP_TREE = 5.0;
    static final double TREE_AHEAD = 60.0;
    static final int BEFOREHAND_REMAINED = 3;
    static final double HIGHER = 1.0;
    static final long WAIT_DESCENT = 1200L;
    static final long TRY_AGAIN = 400L;
    private boolean upThrow;
    private boolean willSayGiving;
    private Vec3d youWhereThrow;
    static final double YOU_NOT_BY_RUN = 3.0;
    static final long THROW_NOT_EARLY = 20L;
    static final long THROW_NOT_LATER = 40L;
    private long throwNotEarly;
    private long throwNotLater;
    private long willReachIn;
    static final double THROW_FROM_HERE = 5.0;
    private long nearbyWith = -1L;
    static final int THROW_ACROSS_PREP = 20;
    static final int THROW_ON_PREP_MOVE = 100;
    static final int TOWARD_YOU_MAX = 16;
    static final int TOWARD_YOU_SEARCH = 6;
    static final int FAR_STANDS = 40;
    static final int UP_WAIT = 600;
    private BlockPos towardYouDatLower;
    private int towardYouDatTop;
    private long towardTopWith = -1L;
    private long standsWith = -1L;
    private Vec3d standsWhere;
    private long standsTick = -1L;
    private boolean fromAfar;
    private boolean sackFull;
    static final double PLACE_NEARBY = 16.0;
    private BlockPos chestWhereTo;
    private int chestStep;
    private boolean homeNowhere;
    private int homeTripWire = -1;
    private long homeNotEarly;
    private int homeSentOff;
    static final double HOME = 4.0;
    static final double HOME_BY_WALL = 16.0;
    static final int HOME_ATTEMPTS = 5;
    private int lyingAtQuestion = -1;
    private int glanceIn;
    private static final int GLANCE_IN_GO = 1;
    private static final int GLANCE_IN_LOOK = 2;
    private static final int EMPTY_TOWARD_YOU_DAT = 3;
    private static final double BY_CHEST = 5.0;
    private static final long EMPTY_GO_LONG = 400L;
    private long emptyGoWith = -1L;
    private BlockPos sheltered2;

    @Override
    public String name() {
        Request r2 = this.requestWord;
        if (r2 != null && r2.step2 == Request.Step.CRAFT) {
            return "делает топор";
        }
        if (r2 != null && (r2.oneself || r2.youDat >= 0 && Wood.axeInDoes(r2.step2))) {
            return "рубит себе дерево";
        }
        return "добыть дерево";
    }

    @Override
    public int rank() {
        return 2;
    }

    @Override
    public String doing() {
        Request r2 = this.requestWord;
        if (r2 == null) {
            return "";
        }
        return switch (r2.step2) {
            default -> throw new IllegalStateException(null, null);
            case AXE -> {
                if (r2.askedAxe) {
                    yield "ждёт топор";
                }
                yield "идёт просить топор";
            }
            case SEARCH -> {
                if (r2.far) {
                    yield "ищет лес";
                }
                yield "ищет дерево";
            }
            case ASKED_QUESTION -> "спрашивает про твоё дерево";
            case GO -> "идёт к дереву";
            case CHOPPED_WOOD -> (r2.help ? "помогает, " + r2.chopped : "рубит " + r2.chopped + "/" + r2.howMany) + (String)(r2.pillar2.isEmpty() ? "" : ", на столбе " + r2.pillar2.size());
            case DESCENT -> "слезает";
            case FROM_GIVE -> "несёт тебе";
            case CHEST -> "несёт в сундук";
            case HID -> "прячется от дождя";
            case REPORT -> "говорит про сундук";
            case AT_MET -> "отдаёт при встрече";
            case PLACE -> "ждёт, когда у тебя будет место";
            case WAIT -> "ждёт тебя";
            case CRAFT -> "делает топор";
        };
    }

    @Override
    public boolean claims(BoryaEntity who) {
        ServerWorld world3;
        Request r2;
        block8: {
            block7: {
                r2 = who.firewood();
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block7;
                world3 = (ServerWorld)world;
                if (!who.isSleeping() && !who.inFaint()) break block8;
            }
            return false;
        }
        if (r2 == null) {
            return Wood.help(who, world3);
        }
        if (Tiredness.rested(who)) {
            return false;
        }
        if (r2.go2()) {
            return !Sleep.youLayDown(world3, who) || Wood.onPrepHeight(r2);
        }
        ServerPlayerEntity you = Wood.whomDat(who, world3, r2);
        if (r2.step2 == Request.Step.PLACE) {
            return you != null && (double)you.distanceTo((Entity)who) <= 16.0 && world3.getTime() >= r2.waitTo && Wood.fitsWhatCarry(who, you);
        }
        return you != null && (double)you.distanceTo((Entity)who) <= 60.0 && world3.getTime() >= r2.notEarly;
    }

    static boolean givingNow(BoryaEntity who) {
        ServerWorld world3;
        Request r2;
        block5: {
            block4: {
                World world;
                r2 = who.firewood();
                if (r2 == null || r2.go2() || !((world = who.getEntityWorld()) instanceof ServerWorld)) break block4;
                world3 = (ServerWorld)world;
                if (!who.isSleeping() && !who.inFaint() && !Tiredness.rested(who)) break block5;
            }
            return false;
        }
        ServerPlayerEntity you = Wood.whomDat(who, world3, r2);
        if (r2.step2 == Request.Step.PLACE) {
            return you != null && (double)you.distanceTo((Entity)who) <= 16.0 && world3.getTime() >= r2.waitTo && Wood.fitsWhatCarry(who, you);
        }
        return r2.step2 == Request.Step.AT_MET && you != null && (double)you.distanceTo((Entity)who) <= 60.0 && world3.getTime() >= r2.notEarly;
    }

    static boolean onPrepHeight(Request r2) {
        return !r2.pillar2.isEmpty() || !r2.bridge.isEmpty();
    }

    @Override
    public void begin(BoryaEntity who) {
        boolean thatSame = this.requestWord != null && this.requestWord == who.firewood();
        this.requestWord = who.firewood();
        this.searching = null;
        this.trip = -1;
        this.upTripWire = -1;
        this.stands2 = null;
        this.tree = null;
        this.choppedWood2 = null;
        this.jumpWith = null;
        this.stepWhereTo = null;
        this.sid = false;
        this.pauseTo = 0L;
        this.throwName3.clear();
        this.throwIn = -1L;
        this.picksUpTo = -1L;
        this.fromGiveAgain = false;
        this.again = 0;
        this.nearbyWith = -1L;
        this.fromAfar = false;
        this.sackFull = false;
        this.remainderTo = -1L;
        this.byRemainder = null;
        this.lyingAtQuestion = -1;
        this.glanceIn = 0;
        this.emptyGoWith = -1L;
        this.gaze = null;
        this.gazeStep = null;
        this.cannotReach2.clear();
        this.cannotReachFromWhere = null;
        this.searchingFar = false;
        this.waitABitWillSay = false;
        this.waitSearchIn = 0L;
        this.yourLog.clear();
        this.homeTripWire = -1;
        this.standsTick = -1L;
        this.towardTopWith = -1L;
        this.throwNotLater = 0L;
        if (!thatSame) {
            this.willSayGiving = false;
            this.sawPicksUp = who.pickedUp();
            this.homeNowhere = false;
            this.homeSentOff = 0;
            this.towardYouDatLower = null;
            this.craftGo = false;
            this.craftNotLeftPlace2 = 0;
            this.craftNotEarly = 0L;
            this.afterCraft = null;
        }
        this.ended = false;
        this.yields2 = false;
        Request r2 = this.requestWord;
        if (r2 != null && (r2.step2 == Request.Step.PLACE || r2.step2 == Request.Step.AT_MET)) {
            this.willSayGiving = false;
        }
        if (r2 != null && r2.sleep && r2.go2()) {
            r2.sleep = false;
            Remark.say2(who, Lines.FIREWOOD_WILL_CHOP, this);
        }
        if (!(r2 == null || r2.step2 != Request.Step.GO && r2.step2 != Request.Step.CHOPPED_WOOD || Wood.onPrepHeight(r2))) {
            r2.step2 = Request.Step.GO;
        }
        McFriend.LOGGER.info("Боря: дрова — {} ({}/{})", new Object[]{r2 == null ? "?" : r2.step2, r2 == null ? 0 : r2.chopped, r2 == null ? 0 : r2.howMany});
    }

    @Override
    public void end(BoryaEntity who) {
        World world = who.getEntityWorld();
        if (world instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            if (this.choppedWood2 != null) {
                world3.setBlockBreakingInfo(who.getEntityId(), this.choppedWood2, -1);
            }
        }
        if ((world = who.getEntityWorld()) instanceof ServerWorld) {
            ServerWorld world22 = (ServerWorld)world;
            this.throwCraft(who, world22);
        }
        this.choppedWood2 = null;
        this.jumpWith = null;
        this.stepWhereTo = null;
        this.sid = false;
        if (this.trip >= 0 && who.trip() == this.trip || this.upTripWire >= 0 && who.trip() == this.upTripWire) {
            who.stop();
        }
        who.swimming(false);
        who.hurry(false);
        who.building3(false);
        this.trip = -1;
        this.upTripWire = -1;
        this.sentOff = null;
        this.releaseGaze(who);
        this.gazeStep = null;
        Wood.byTakeAxe(who);
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended || this.yields2 || who.firewood() == null;
    }

    @Override
    public boolean hold2(BoryaEntity who) {
        Request r2 = who.firewood();
        if (r2 == null || !Wood.onPrepHeight(r2)) {
            return false;
        }
        BlockPos under = who.getBlockPos().down();
        boolean onPrepPillar2 = this.jumpWith != null || r2.pillar2.contains(under) || r2.bridge.contains(under);
        return onPrepPillar2 && (this.jumpWith != null || Wood.tookOut2(who) == null);
    }

    static MobEntity tookOut2(BoryaEntity who) {
        Enemies enemy = who.enemy();
        MobEntity creeper = enemy.hisses(who, 8.0);
        if (creeper != null) {
            return creeper;
        }
        MobEntity arrow2 = enemy.arrow2(who);
        if (arrow2 != null) {
            return arrow2;
        }
        MobEntity m = enemy.aim(who);
        if (m == null) {
            return null;
        }
        double alongGround = Math.hypot(who.getX() - m.getX(), who.getZ() - m.getZ());
        if (m instanceof SpiderEntity && alongGround <= 4.0) {
            return m;
        }
        double growth = m.getHeight() > 0.0f ? (double)m.getHeight() : 2.0;
        return who.getY() - m.getY() >= growth || alongGround > 3.0 ? null : m;
    }

    @Override
    public void tick(BoryaEntity who) {
        World world;
        Request r2 = who.firewood();
        if (r2 == null || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            this.ended = true;
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        this.requestWord = r2;
        if (who.age < 200 && (r2.oneself ? world3.getPlayers().isEmpty() : Wood.player(world3, r2) == null)) {
            return;
        }
        this.picksUp(who, r2);
        if (this.step(who)) {
            return;
        }
        if (this.hold2(who) && this.jumpWith == null) {
            MobEntity down = who.enemy().aim(who);
            if (down != null) {
                if (!this.sid) {
                    this.sid = true;
                    McFriend.LOGGER.info("Боря: на столбе, внизу {} — сижу", down.getType().getName().getString());
                    Remark.say2(who, Lines.FIGHT_ON_PREP_PILLAR, this, Enemies.aboutIt(down));
                }
                Gaze.eye3(who, (Entity)down);
                return;
            }
            if (this.sid) {
                this.sid = false;
                who.eyes().release2();
            }
        }
        if (world3.getTime() < this.pauseTo) {
            return;
        }
        if (r2.go2()) {
            this.throwName2(who, world3, r2);
            if (this.yields2) {
                return;
            }
        }
        if ((r2.oneself || r2.youDat >= 0 || r2.shiftN) && this.oneself(who, world3, r2)) {
            return;
        }
        this.goSay(who, r2);
        if (r2.step2 != Request.Step.CRAFT && (this.workshop != null || this.ownCraftingTable != null)) {
            this.throwCraft(who, world3);
        }
        if (r2.step2 != this.gazeStep) {
            this.releaseGaze(who);
            this.gazeStep = r2.step2;
        }
        if (!Wood.axeInDoes(r2.step2)) {
            Wood.byTakeAxe(who);
        }
        switch (r2.step2) {
            case AXE: {
                this.axe(who, world3, r2);
                break;
            }
            case SEARCH: {
                this.search(who, world3, r2);
                break;
            }
            case ASKED_QUESTION: {
                this.askedQuestion(who, world3, r2);
                break;
            }
            case GO: {
                this.go(who, world3, r2);
                break;
            }
            case CHOPPED_WOOD: {
                this.choppedWood(who, world3, r2);
                break;
            }
            case DESCENT: {
                this.descent(who, world3, r2);
                break;
            }
            case FROM_GIVE: 
            case AT_MET: 
            case PLACE: {
                this.fromGive(who, world3, r2);
                break;
            }
            case CHEST: {
                this.inChest(who, world3, r2);
                break;
            }
            case HID: {
                this.hid(who, world3, r2);
                break;
            }
            case REPORT: {
                this.report(who, world3, r2);
                break;
            }
            case WAIT: {
                this.wait2(who, world3, r2);
                break;
            }
            case CRAFT: {
                this.craft(who, world3, r2);
            }
        }
    }

    private void throwName2(BoryaEntity who, ServerWorld world3, Request r2) {
        if (r2.step2 == Request.Step.FROM_GIVE || r2.step2 == Request.Step.CHEST || r2.step2 == Request.Step.HID) {
            return;
        }
        if (Sleep.youLayDown(world3, who)) {
            if (Wood.onPrepHeight(r2)) {
                r2.step2 = Request.Step.DESCENT;
                return;
            }
            r2.sleep = true;
            this.yields2 = true;
            McFriend.LOGGER.info("Боря: дрова — ты лёг, иду спать; утром дорублю ({}/{})", r2.chopped, r2.howMany);
            return;
        }
        if (r2.help && r2.behindMe && r2.throwName.isEmpty() && Wood.leaveOffFromChoppedWood(world3, r2)) {
            r2.throwName = BEHIND_ME;
            r2.leave2 = r2.takeNearby;
            McFriend.LOGGER.info("Боря: дрова — кнопка нажата, ты ушёл: бросаю и догоняю ({})", r2.chopped);
        }
        String whySo = "";
        if ("хватит".equals(r2.throwName) || "не надо".equals(r2.throwName) || BEHIND_ME.equals(r2.throwName)) {
            whySo = r2.throwName;
        } else if (Wood.rain(world3, who)) {
            whySo = "дождь";
        } else if (Tiredness.tired(who)) {
            whySo = "устал";
        }
        if (whySo.isEmpty() || whySo.equals(r2.throwName) && r2.step2 == Request.Step.DESCENT) {
            return;
        }
        if (!whySo.equals(r2.throwName)) {
            r2.throwName = whySo;
            McFriend.LOGGER.info("Боря: дрова — бросаю: {} ({}/{})", new Object[]{whySo, r2.chopped, r2.howMany});
            if ("дождь".equals(whySo)) {
                Remark.say2(who, Lines.FIREWOOD_RAIN_I_WILL_GO, this);
            }
        }
        this.releaseChoppedWood(who, world3);
        r2.step2 = Wood.onPrepHeight(r2) ? Request.Step.DESCENT : this.whereToCarry(who, world3, r2);
    }

    private int returnNotCan(BoryaEntity who, ServerPlayerEntity you) {
        Inventory sack = who.bag();
        int returned = 0;
        for (int i = 0; i < sack.size(); ++i) {
            ItemStack s = sack.getStack(i);
            if (Axes.tier(s) <= 0 || Axes.fit(s)) continue;
            sack.setStack(i, ItemStack.EMPTY);
            Toss.underFeet((LivingEntity)who, s, you.getPos());
            ++returned;
        }
        ItemStack inHand = who.getMainHandStack();
        if (Axes.tier(inHand) > 0 && !Axes.fit(inHand)) {
            who.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            Toss.underFeet((LivingEntity)who, inHand, you.getPos());
            ++returned;
        }
        return returned;
    }

    private static boolean axeInDoes(Request.Step step2) {
        return step2 == Request.Step.AXE || step2 == Request.Step.SEARCH || step2 == Request.Step.ASKED_QUESTION || step2 == Request.Step.GO || step2 == Request.Step.CHOPPED_WOOD || step2 == Request.Step.DESCENT;
    }

    private static void byTakeAxe(BoryaEntity who) {
        ItemStack inHand = who.getMainHandStack();
        if (Axes.tier(inHand) <= 0) {
            return;
        }
        who.setStackInHand(Hand.MAIN_HAND, who.stow(inHand));
    }

    private void releaseChoppedWood(BoryaEntity who, ServerWorld world3) {
        if (this.choppedWood2 != null) {
            world3.setBlockBreakingInfo(who.getEntityId(), this.choppedWood2, -1);
            this.choppedWood2 = null;
        }
    }

    public static boolean rain(ServerWorld world3, BoryaEntity who) {
        BlockPos where = who.getBlockPos().up();
        return world3.isRaining() && ((Biome)world3.getBiome(where)).getPrecipitation() == Biome.Precipitation.RAIN;
    }

    public static boolean willAskedAxe(BoryaEntity who) {
        if (!Axes.best2(who).isEmpty() || Axes.can() <= 0) {
            return false;
        }
        Request r2 = who.firewood();
        if (Wood.minesAxe(who, r2)) {
            Wood.throwCube(who, r2);
            return r2.cube == 1;
        }
        return true;
    }

    static boolean minesAxe(BoryaEntity who, Request r2) {
        return r2 != null && !r2.help && Axes.best2(who).isEmpty() && Axes.can() > 0 && WoodenThings.mines2();
    }

    static void throwCube(BoryaEntity who, Request r2) {
        ServerWorld world3;
        World world;
        if (r2.cube != 0) {
            return;
        }
        r2.cube = r2.oneself || !((world = who.getEntityWorld()) instanceof ServerWorld) || Wood.player(world3 = (ServerWorld)world, r2) == null ? 2 : (cubeWall == 1 || cubeWall == 2 ? cubeWall : (who.getEntityWorld().random.nextInt(6) == 0 ? 1 : 2));
        McFriend.LOGGER.info("Боря: дрова — топора нет, «Добыча»: {}", (r2.cube == 1 ? "попрошу (1 из 6)" : "сделаю сам в лесу"));
    }

    public static boolean givingWhenClimbedOut(BoryaEntity who) {
        return who.firewood() != null && who.home().home() == null;
    }

    private void axe(BoryaEntity who, ServerWorld world3, Request r2) {
        if (r2.help && Axes.best2(who).isEmpty()) {
            r2.hand = true;
        }
        if (!r2.hand && !r2.makesAxe && Wood.minesAxe(who, r2)) {
            Wood.throwCube(who, r2);
            if (r2.cube == 2) {
                if (WoodenThings.axeNow(who, world3) != null) {
                    r2.makesAxe = true;
                    McFriend.LOGGER.info("Боря: дрова — топора нет: сделаю сам в лесу");
                } else {
                    r2.hand = true;
                    McFriend.LOGGER.info("Боря: дрова — топора нет, а лучший здесь не сделать (камня при мне нет): рублю руками, топор потом сразу каменный");
                }
            }
        }
        if (!Axes.best2(who).isEmpty() || r2.hand || r2.makesAxe || Axes.can() <= 0) {
            this.decisionHowMany(who, r2);
            this.ownInSack(who, r2);
            r2.step2 = Request.Step.SEARCH;
            this.towardCraft(who, world3, r2, Request.Step.SEARCH);
            return;
        }
        ServerPlayerEntity you = Wood.player(world3, r2);
        if (you == null) {
            r2.hand = true;
            return;
        }
        if (!r2.askedAxe) {
            if (!this.alongWillReach(who, you.getBlockPos(), 4.0) || !this.sawYouDat(who, (PlayerEntity)you)) {
                return;
            }
            r2.askedAxe = true;
            r2.question = "топор";
            r2.waitTo = world3.getTime() + 600L;
            int returned = this.returnNotCan(who, you);
            Remark.say2(who, returned > 0 ? Lines.FIREWOOD_NOT_CAN : Lines.FIREWOOD_NO_AXE, this);
            McFriend.LOGGER.info("Боря: дрова — топора нет{}, прошу", returned > 0 ? " (таким не умею, вернул " + returned + ")" : "");
            return;
        }
        this.look2(who, new Vec3d(you.getX(), you.getEyeY(), you.getZ()));
        if ("руками".equals(r2.answer) || world3.getTime() > r2.waitTo) {
            r2.answer = "";
            r2.question = "";
            if (Wood.minesAxe(who, r2) && WoodenThings.axeNow(who, world3) != null) {
                r2.makesAxe = true;
                Remark.say2(who, Lines.TOOL_SHORT_SELF_AXE, this);
                McFriend.LOGGER.info("Боря: дрова — топора не дали: сделаю сам в лесу");
                return;
            }
            r2.hand = true;
            Remark.say2(who, Lines.FIREWOOD_HAND, this);
            McFriend.LOGGER.info("Боря: дрова — топора не дали, руками");
        }
    }

    private static boolean useful(ItemStack s) {
        return s.getItem() instanceof ToolItem || Food.edible(s);
    }

    private void decisionHowMany(BoryaEntity who, Request r2) {
        if (!r2.oneself) {
            int tier = r2.hand ? 0 : Axes.tierBy(who);
            r2.howMany = r2.help ? 100000 : Axes.howMany(tier, r2.choice);
        }
        r2.question = "";
    }

    private void ownInSack(BoryaEntity who, Request r2) {
        boolean mines2 = WoodenThings.mines2();
        r2.own = mines2 ? WoodenThings.logInSack(who) : 0;
        int n = r2.ownStick = mines2 ? net.donila.friend.box.Box.count(who.bag(), WoodenThings::stick) : 0;
        if (r2.own > 0 || r2.ownStick > 0) {
            McFriend.LOGGER.info("Боря: дрова — своих в мешке: брёвен {}, палок {} (их не отдам)", r2.own, r2.ownStick);
        }
    }

    private boolean towardCraft(BoryaEntity who, ServerWorld world3, Request r2, Request.Step after) {
        if (!r2.makesAxe || !Axes.best2(who).isEmpty() || Wood.onPrepHeight(r2) || this.jumpWith != null || world3.getTime() < this.craftNotEarly || !WoodenThings.mines2()) {
            return false;
        }
        WoodenThings.Order which2 = WoodenThings.axeNow(who, world3);
        if (which2 == null) {
            return false;
        }
        List<WoodenThings.Order> axe = List.of(which2);
        WoodenThings.Tree exists = WoodenThings.inSack(who);
        if (!WoodenThings.grip2(exists, axe, false) || !WoodenThings.grip2(exists, axe, true) && WoodenThings.craftingTableNearby(world3, who.getBlockPos()) == null && !WoodenThings.craftingTableInSack(who)) {
            return false;
        }
        this.releaseChoppedWood(who, world3);
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        this.trip = -1;
        this.afterCraft = after;
        r2.step2 = Request.Step.CRAFT;
        McFriend.LOGGER.info("Боря: дрова — дерева на топор хватает ({}): делаю топор", exists);
        return true;
    }

    private void craft(BoryaEntity who, ServerWorld world3, Request r2) {
        if (this.workshop == null) {
            BlockPos craftingTable;
            if (!Axes.best2(who).isEmpty()) {
                McFriend.LOGGER.info("Боря: дрова — топор уже есть");
                this.accountForCraft(who, r2);
                r2.makesAxe = false;
                this.afterCraft(r2);
                return;
            }
            WoodenThings.Order which2 = WoodenThings.axeNow(who, world3);
            if (which2 == null) {
                McFriend.LOGGER.info("Боря: дрова — лучший топор здесь уже не сделать: рублю руками");
                this.accountForCraft(who, r2);
                r2.makesAxe = false;
                r2.hand = true;
                this.afterCraft(r2);
                return;
            }
            if (!this.craftGo) {
                this.craftGo = true;
                this.logToCraft = WoodenThings.logInSack(who);
                this.stickToCraft = net.donila.friend.box.Box.count(who.bag(), WoodenThings::stick);
            }
            if ((craftingTable = WoodenThings.craftingTableNearby(world3, who.getBlockPos())) == null) {
                if (!WoodenThings.craftingTableInSack(who) && !WoodenThings.withDoesCraftingTable(who, world3)) {
                    this.craftNotLeftPlace(who, world3, r2, "на верстак не хватило досок");
                    return;
                }
                craftingTable = WoodenThings.whereSetDown(world3, who, who.getBlockPos());
                if (craftingTable == null || !WoodenThings.setDownCraftingTable(who, world3, craftingTable)) {
                    this.craftNotLeftPlace(who, world3, r2, "верстак поставить негде");
                    return;
                }
                this.ownCraftingTable = craftingTable;
            }
            this.workshop = new Workshop(craftingTable, List.of(which2));
            this.workshop.withoutPhrase = true;
            if (WoodenThings.youNearby(who) != null) {
                Remark.say2(who, Lines.TOOL_SHORT_AXE_IN_FOREST, this);
            }
            McFriend.LOGGER.info("Боря: дрова — делаю топор у верстака {}{}", craftingTable.toShortString(), (this.ownCraftingTable != null ? " (свой, поставил)" : ""));
        }
        if (!this.workshop.tick(who, world3, this)) {
            return;
        }
        boolean made = !this.workshop.made.isEmpty();
        String whySo = this.workshop.whySo;
        this.workshop = null;
        this.tookAwayOwnCraftingTable(who, world3);
        if (!made || Axes.best2(who).isEmpty()) {
            this.craftNotLeftPlace(who, world3, r2, whySo.isEmpty() ? "топора нет" : whySo);
            return;
        }
        this.accountForCraft(who, r2);
        r2.makesAxe = false;
        McFriend.LOGGER.info("Боря: дрова — сделал топор в лесу ({}/{})", r2.chopped, r2.howMany);
        this.afterCraft(r2);
    }

    private void accountForCraft(BoryaEntity who, Request r2) {
        if (!this.craftGo) {
            return;
        }
        this.craftGo = false;
        int went = Math.max(0, this.logToCraft - WoodenThings.logInSack(who));
        if (!r2.oneself) {
            int fromOwn = Math.min(r2.own, went);
            r2.own -= fromOwn;
            r2.chopped = Math.max(0, r2.chopped - (went - fromOwn));
        }
        r2.ownStick = Math.max(0, r2.ownStick + net.donila.friend.box.Box.count(who.bag(), WoodenThings::stick) - this.stickToCraft);
        McFriend.LOGGER.info("Боря: дрова — на топор и верстак ушло брёвен {}", went);
    }

    private void craftNotLeftPlace(BoryaEntity who, ServerWorld world3, Request r2, String whySo) {
        this.tookAwayOwnCraftingTable(who, world3);
        this.accountForCraft(who, r2);
        ++this.craftNotLeftPlace2;
        this.craftNotEarly = world3.getTime() + 400L;
        if (this.craftNotLeftPlace2 >= 2) {
            r2.makesAxe = false;
            r2.hand = true;
        }
        McFriend.LOGGER.info("Боря: дрова — топор в лесу не вышел ({}){}", whySo, (r2.hand ? ": рублю руками" : ": попробую у другого дерева"));
        this.afterCraft(r2);
    }

    private void afterCraft(Request r2) {
        r2.step2 = this.afterCraft != null ? this.afterCraft : Request.Step.GO;
        this.afterCraft = null;
        this.tree = null;
        this.stands2 = null;
    }

    private void tookAwayOwnCraftingTable(BoryaEntity who, ServerWorld world3) {
        BlockPos where = this.ownCraftingTable;
        this.ownCraftingTable = null;
        if (where == null || !world3.getBlockState(where).isOf(Blocks.CRAFTING_TABLE)) {
            return;
        }
        if (where.getSquaredDistance(who.getBlockPos()) <= 36.0 && WoodenThings.tookAwayCraftingTable(who, world3, where)) {
            McFriend.LOGGER.info("Боря: дрова — забрал свой верстак {}", where.toShortString());
            return;
        }
        who.stockTree().streetCraftingTable(where);
        McFriend.LOGGER.info("Боря: дрова — свой верстак {} остался, заберу потом", where.toShortString());
    }

    private void throwCraft(BoryaEntity who, ServerWorld world3) {
        if (this.workshop != null) {
            this.workshop.throwName2(who);
            this.workshop = null;
        }
        this.tookAwayOwnCraftingTable(who, world3);
    }

    private void goSay(BoryaEntity who, Request r2) {
        if (r2.goFromWhere == null) {
            return;
        }
        if (!r2.oneself || Wood.throwName(r2) || r2.step2 == Request.Step.CHOPPED_WOOD || !Wood.axeInDoes(r2.step2)) {
            r2.goFromWhere = null;
            return;
        }
        if (r2.step2 != Request.Step.GO || Math.hypot(who.getX() - r2.goFromWhere.x, who.getZ() - r2.goFromWhere.z) < 1.5) {
            return;
        }
        r2.goFromWhere = null;
        if (WoodenThings.youNearby(who) == null) {
            return;
        }
        Vec3d whereTo = this.tree != null ? Vec3d.ofCenter((Vec3i)this.tree.lower()).add(0.0, 1.0, 0.0) : new Vec3d(who.getX(), who.getEyeY(), who.getZ()).add(Vec3d.fromPolar((float)0.0f, (float)who.getYaw(0.0f)).multiply(8.0));
        Object sign = new Object();
        who.lookForNowSay(whereTo, sign);
        Remark.say2(who, Lines.TOOL_SHORT_GO, sign);
    }

    private boolean oneself(BoryaEntity who, ServerWorld world3, Request r2) {
        if (r2.shiftN) {
            r2.shiftN = false;
            this.searching = null;
            this.changesFor = null;
            return false;
        }
        if (r2.oneself && (r2.step2 == Request.Step.FROM_GIVE || r2.step2 == Request.Step.AT_MET || r2.step2 == Request.Step.PLACE || r2.step2 == Request.Step.REPORT || r2.step2 == Request.Step.WAIT)) {
            r2.step2 = Request.Step.CHEST;
        }
        if (r2.oneself && BEHIND_ME.equals(r2.throwName) && !Wood.onPrepHeight(r2)) {
            McFriend.LOGGER.info("Боря: дрова себе — «Иди за мной»: бросил ({}/{}), брёвна при мне", r2.chopped, r2.howMany);
            this.ready(who, r2, true);
            return true;
        }
        if (!Wood.axeInDoes(r2.step2) || Wood.throwName(r2)) {
            return false;
        }
        if (r2.oneself && who.home().home() == null && world3.getClosestPlayer((Entity)who, 48.0) == null) {
            McFriend.LOGGER.info("Боря: дрова себе — дома нет, а ты ушёл: бросаю ({}/{})", r2.chopped, r2.howMany);
            r2.throwName = "хватит";
            return false;
        }
        int changes = who.stockTree().changes();
        if (this.changesFor != r2) {
            this.changesFor = r2;
            int n = this.sawChanges = r2.changesWas >= 0 ? r2.changesWas : changes;
        }
        if (changes == this.sawChanges) {
            return false;
        }
        this.sawChanges = changes;
        List<WoodenThings.Order> need2 = WoodenThings.onPrepTree(who, world3);
        if (r2.oneself && r2.chopped == 0 && !Wood.onPrepHeight(r2) && WoodenThings.grip2(WoodenThings.own(who, world3, 0), need2, !WoodenThings.craftingTableExists(who, world3))) {
            McFriend.LOGGER.info("Боря: дрова себе — пересчёт в голове: на вещи уже хватает, а я ещё не рубил — в лес не иду");
            this.ready(who, r2, true);
            return true;
        }
        int more = WoodenThings.logOneself(who, world3, need2, r2.oneself ? 0 : Math.max(0, r2.youDat));
        if (more == 0) {
            McFriend.LOGGER.info("Боря: дрова себе — пересчёт в голове: запаса хватает ({}/{}){}", new Object[]{r2.chopped, r2.howMany, r2.oneself ? ", бросаю" : ", дорублю это дерево и несу тебе"});
            if (r2.oneself) {
                r2.throwName = "хватит";
            } else {
                r2.howMany = r2.chopped;
            }
            return false;
        }
        int howMany = r2.chopped + more;
        if (howMany != r2.howMany) {
            McFriend.LOGGER.info("Боря: дрова себе — пересчёт в голове: {} → {} брёвен ({} нарублено), иду дальше", new Object[]{r2.howMany, howMany, r2.chopped});
            r2.howMany = howMany;
            r2.oneselfMust = more;
        }
        return false;
    }

    private void oneselfAfterYour(BoryaEntity who, ServerWorld world3, Request r2) {
        if (r2.oneself || r2.help || r2.youDat >= 0 || !WoodenThings.mines2() || !BlockStock.day(world3)) {
            return;
        }
        List<WoodenThings.Order> need2 = WoodenThings.onPrepTree(who, world3);
        if (need2.isEmpty()) {
            return;
        }
        int oneself = WoodenThings.logOneself(who, world3, need2, r2.chopped);
        if (oneself <= 0) {
            return;
        }
        r2.youDat = r2.chopped;
        r2.oneselfMust = oneself;
        r2.howMany = r2.chopped + oneself;
        r2.changesWas = who.stockTree().changes();
        McFriend.LOGGER.info("Боря: дрова — твоих {} набрал; рублю себе ещё {} (нужно {})", new Object[]{r2.youDat, oneself, need2});
    }

    private void choppedWoodFar(BoryaEntity who, ServerWorld world3, Request r2) {
        if (r2.chopped >= r2.howMany && !Wood.throwName(r2)) {
            this.oneselfAfterYour(who, world3, r2);
        }
        if (r2.chopped >= r2.howMany || Wood.throwName(r2)) {
            r2.step2 = this.whereToCarry(who, world3, r2);
            return;
        }
        if (!this.towardCraft(who, world3, r2, Request.Step.SEARCH)) {
            r2.step2 = Request.Step.SEARCH;
        }
    }

    public static void oneselfIntoYours(BoryaEntity who, Request r2, ServerPlayerEntity you, int choice) {
        boolean mines2 = WoodenThings.mines2();
        r2.oneself = false;
        r2.shiftN = true;
        r2.whose = you.getUuid();
        r2.fromWhere = you.getBlockPos();
        r2.choice = choice;
        r2.chopped = 0;
        r2.youDat = -1;
        r2.oneselfMust = 0;
        r2.throwName = "";
        r2.far = false;
        r2.alreadySay = false;
        r2.own = mines2 ? WoodenThings.logInSack(who) : 0;
        r2.ownStick = mines2 ? net.donila.friend.box.Box.count(who.bag(), WoodenThings::stick) : 0;
        r2.howMany = Axes.howMany(r2.hand ? 0 : Axes.tierBy(who), choice);
        if (!Wood.axeInDoes(r2.step2) && r2.step2 != Request.Step.CRAFT) {
            r2.step2 = Wood.onPrepHeight(r2) ? Request.Step.DESCENT : Request.Step.SEARCH;
        }
        McFriend.LOGGER.info("Боря: дрова — рубил себе, ты попросил: теперь рублю тебе {} (своих брёвен {}, шаг {})", new Object[]{r2.howMany, r2.own, r2.step2});
    }

    public static void oneselfThrow(BoryaEntity who) {
        Request r2 = who.firewood();
        if (r2 == null || !r2.oneself) {
            return;
        }
        if (!Wood.onPrepHeight(r2)) {
            who.firewood(null);
            McFriend.LOGGER.info("Боря: дрова себе — «Иди за мной»: бросил ({}/{}), брёвна при мне", r2.chopped, r2.howMany);
            return;
        }
        r2.throwName = BEHIND_ME;
        r2.behindMe = false;
        McFriend.LOGGER.info("Боря: дрова себе — «Иди за мной»: слезу со столба и брошу");
    }

    private void homeOneself(BoryaEntity who, ServerWorld world3, Request r2) {
        HomeMemory.Home home = who.home().home();
        if (home != null && !this.steppedToHome(who, world3, home) && this.homeSentOff <= 5) {
            return;
        }
        McFriend.LOGGER.info("Боря: дрова себе — {}: брёвен в мешке {}", (home == null ? "дома нет, ношу с собой" : "дома"), WoodenThings.logInSack(who));
        this.ready(who, r2, true);
    }

    static int ownLog(Request r2) {
        if (r2 == null || !WoodenThings.mines2()) {
            return 0;
        }
        return Math.max(0, r2.own) + (r2.youDat >= 0 ? Math.max(0, r2.chopped - r2.youDat) : 0);
    }

    static int ownStick(Request r2) {
        return r2 == null || !WoodenThings.mines2() ? 0 : Math.max(0, r2.ownStick);
    }

    private static List<ItemStack> deferredOwn(BoryaEntity who, Request r2) {
        ArrayList<ItemStack> deferred2 = new ArrayList<ItemStack>();
        Wood.deferred3(who.bag(), WoodenThings::log, Wood.ownLog(r2), deferred2);
        Wood.deferred3(who.bag(), WoodenThings::stick, Wood.ownStick(r2), deferred2);
        return deferred2;
    }

    private static void deferred3(Inventory sack, Predicate<ItemStack> what, int howMany, List<ItemStack> whereTo) {
        int remained = howMany;
        for (int i = sack.size() - 1; i >= 0 && remained > 0; --i) {
            ItemStack s = sack.getStack(i);
            if (s.isEmpty() || !what.test(s)) continue;
            int take2 = Math.min(remained, s.getCount());
            whereTo.add(s.split(take2));
            remained -= take2;
        }
        sack.markDirty();
    }

    private static void returnOwn(BoryaEntity who, List<ItemStack> deferred2) {
        for (ItemStack s : deferred2) {
            ItemStack remainder = who.stow(s);
            if (remainder.isEmpty()) continue;
            who.dropStack(remainder);
        }
    }

    static int carryYour(BoryaEntity who, Request r2) {
        int log = 0;
        int stick = 0;
        int other = 0;
        Inventory sack = who.bag();
        for (int i = 0; i < sack.size(); ++i) {
            ItemStack s = sack.getStack(i);
            if (s.isEmpty() || !Wood.fallenWithTree(s)) continue;
            if (WoodenThings.log(s)) {
                log += s.getCount();
                continue;
            }
            if (WoodenThings.stick(s)) {
                stick += s.getCount();
                continue;
            }
            other += s.getCount();
        }
        return Math.max(0, log - Wood.ownLog(r2)) + Math.max(0, stick - Wood.ownStick(r2)) + other;
    }

    private void picksUp(BoryaEntity who, Request r2) {
        BoryaEntity.PickedUp p = who.pickedUp();
        if (p == null || p == this.sawPicksUp) {
            return;
        }
        this.sawPicksUp = p;
        if (p.what().getItem() == Items.APPLE) {
            Remark.say2(who, Lines.FIREWOOD_APPLE, this);
            return;
        }
        if (r2.step2 != Request.Step.AXE || !"топор".equals(r2.question) || p.offFrom() == null) {
            return;
        }
        if (Axes.fit(p.what())) {
            if (!who.gear().show2(who, p.what(), p.offFrom(), Lines.FIREWOOD_TAKE_AXE, Set.of())) {
                Remark.say2(who, Lines.FIREWOOD_TAKE_AXE, this);
            }
            McFriend.LOGGER.info("Боря: дрова — ты дал топор: {}", p.what().getItem());
            return;
        }
        if (Axes.tier(p.what()) > 0) {
            ServerWorld world3;
            boolean hold = false;
            World world = who.getEntityWorld();
            if (who.getEntityWorld() instanceof ServerWorld) {
                ServerPlayerEntity player = Wood.player((ServerWorld)who.getEntityWorld(), r2);
                if (player != null) {
                    hold = who.gear().alongHoldAndReturn(who, p.what(), (PlayerEntity)player);
                    if (!hold) {
                        this.returnNotCan(who, player);
                    }
                    player.sendMessage((Text)new TranslatableText((String)"mcfriend.gear.no_axe").formatted(Formatting.GRAY), false);
                }
            }
            r2.waitTo = who.getEntityWorld().getTime() + 600L;
            if (!hold) {
                Remark.say2(who, Lines.FIREWOOD_NOT_CAN, this);
            }
            McFriend.LOGGER.info("Боря: дрова — ты дал топор {}, таким не умею — {}", p.what().getItem(), (hold ? "подержу, скажу и верну" : "вернул"));
            return;
        }
        if (!Wood.useful(p.what())) {
            return;
        }
        r2.waitTo = who.getEntityWorld().getTime() + 600L;
        Remark.say2(who, Lines.FIREWOOD_THANKS_A_AXE, this);
    }

    private void search(BoryaEntity who, ServerWorld world3, Request r2) {
        ServerPlayerEntity serverPlayerEntity;
        if (this.searching == null && this.up(who, world3, r2)) {
            return;
        }
        if (r2.help && this.searching == null) {
            if (this.sessionEnded(who, world3, r2)) {
                r2.step2 = Request.Step.FROM_GIVE;
                return;
            }
            Chops.Chop you = Chops.last2(r2.whose);
            this.yourNow(world3, r2, you.where());
            this.searching = new Trees.Search(you.where(), this.searchingFar ? 64 : 16);
        }
        if (r2.help && this.waitABitWillSay && (serverPlayerEntity = Wood.player(world3, r2)) instanceof ServerPlayerEntity) {
            ServerPlayerEntity youWait = serverPlayerEntity;
            this.lookOnPrep(who, (Entity)youWait);
        }
        if (this.searching == null) {
            BlockPos where = r2.far ? who.getBlockPos() : r2.fromWhere;
            this.searching = new Trees.Search(where, Wood.radiusSearching(who, r2));
        }
        if (!this.searching.step2(world3)) {
            return;
        }
        Trees.Tree d3 = this.choice(who, world3, r2, this.searching.found());
        McFriend.LOGGER.info("Боря: дрова — найдено деревьев {}, негодных {} — выбрал {}", new Object[]{this.searching.found().size(), this.searching.unfit(), d3 == null ? "никакое" : String.valueOf(d3.species()) + " у " + d3.lower().toShortString() + (d3.giant() ? " (гигант)" : "") + (d3.your() ? " (твоё)" : "")});
        this.searching = null;
        if (d3 == null && r2.help) {
            if (!this.searchingFar) {
                this.searchingFar = true;
                return;
            }
            this.searchingFar = false;
            if (this.sessionEnded(who, world3, r2) || !this.yourStands(world3)) {
                r2.step2 = Request.Step.FROM_GIVE;
                return;
            }
            r2.step2 = Request.Step.WAIT;
            this.waitSearchIn = world3.getTime() + 40L;
            return;
        }
        this.searchingFar = false;
        this.waitABitWillSay = false;
        if (d3 == null) {
            this.noTree(who, world3, r2);
            return;
        }
        r2.tree = d3.lower();
        this.tree = d3;
        this.remember(r2, d3);
        if (r2.help) {
            this.sayAboutItTree(who, world3, r2, d3);
        }
        if (d3.your() && !r2.mayYour) {
            r2.step2 = Request.Step.ASKED_QUESTION;
            return;
        }
        r2.step2 = Request.Step.GO;
    }

    private boolean up(BoryaEntity who, ServerWorld world3, Request r2) {
        if (this.upTripWire >= 0 && who.trip() == this.upTripWire) {
            return true;
        }
        BlockPos feet = who.getBlockPos();
        if (WalkerEntity.choice((World)world3, feet)) {
            if (this.upTripWire >= 0) {
                who.building3(false);
                this.upTripWire = -1;
                r2.fromWhere = who.getBlockPos();
                McFriend.LOGGER.info("Боря: дрова — выбрался наверх в {}, ищу дерево отсюда", r2.fromWhere.toShortString());
            }
            return false;
        }
        if (this.upTripWire >= 0) {
            who.building3(false);
            this.upTripWire = -1;
            this.upNotTo = world3.getTime() + 1200L;
            McFriend.LOGGER.info("Боря: дрова — наверх не выбрался ({}), ищу дерево, как было", who.getBlockPos().toShortString());
            return false;
        }
        if (world3.getTime() < this.upNotTo) {
            return false;
        }
        who.swimming(true);
        who.hurry(true);
        who.building3(true);
        if (!who.choiceUp()) {
            who.building3(false);
            this.upNotTo = world3.getTime() + 1200L;
            return false;
        }
        this.upTripWire = who.trip();
        McFriend.LOGGER.info("Боря: дрова — под землёй ({}), сперва наверх", who.getBlockPos().toShortString());
        return true;
    }

    private Trees.Tree choice(BoryaEntity who, ServerWorld world3, Request r2, List<Trees.Tree> found) {
        List<Trees.Tree> USUALLY;
        List<Trees.Tree> choice;
        ArrayList<Trees.Tree> fit = new ArrayList<Trees.Tree>();
        for (Trees.Tree d22 : found) {
            if (r2.cannot.contains(d22.lower().asLong()) || !d22.log2().stream().noneMatch(b -> r2.cannot.contains(b.asLong()))) continue;
            fit.add(d22);
        }
        Grove grove = who.grove();
        if (!r2.help && Grove.byHome(who)) {
            List<Trees.Tree> fromGrove = fit.stream().filter(grove::own).toList();
            if (!fromGrove.isEmpty()) {
                fit = new ArrayList<Trees.Tree>(fromGrove);
            }
        }
        choice = (USUALLY = fit.stream().filter(d3 -> !grove.giant((Trees.Tree)d3)).toList()).isEmpty() ? fit : USUALLY;
        if (choice.isEmpty()) {
            return null;
        }
        Set<Block> your2 = Chops.species(world3, r2.whose);
        List<Trees.Tree> yourSpecies = choice.stream().filter(d3 -> your2.contains(d3.species())).toList();
        if (!yourSpecies.isEmpty()) {
            choice = yourSpecies;
        } else if (!your2.isEmpty() && !r2.otherWillSay) {
            r2.otherWillSay = true;
            Remark.say2(who, Lines.FIREWOOD_OTHER_SPECIES, this);
        }
        return choice.stream().min(Comparator.comparingDouble(d3 -> d3.lower().getSquaredDistance((Vec3i)who.getBlockPos()))).orElse(null);
    }

    private static int radiusSearching(BoryaEntity who, Request r2) {
        if (r2.far) {
            return 64;
        }
        return r2.oneself && who.home().home() == null ? Math.min(radius, 32) : radius;
    }

    private void noTree(BoryaEntity who, ServerWorld world3, Request r2) {
        BlockPos forest;
        boolean oneselfWithoutHome2;
        boolean bl = oneselfWithoutHome2 = r2.oneself && who.home().home() == null;
        if (!r2.far && !oneselfWithoutHome2 && (forest = Wood.forestAlongMap(world3, r2.fromWhere)) != null) {
            r2.far = true;
            Remark.say2(who, Lines.FIREWOOD_SEARCH_FAR, this);
            McFriend.LOGGER.info("Боря: дрова — рядом нет, иду к лесу у {}", forest.toShortString());
            if (this.sentOff2(who, forest)) {
                this.goTo = world3.getTime() + 2400L;
            }
            return;
        }
        if (r2.far && this.trip >= 0 && who.trip() == this.trip && world3.getTime() < this.goTo) {
            this.pauseTo = world3.getTime() + 40L;
            return;
        }
        McFriend.LOGGER.info("Боря: дрова — деревьев нет и в {} блоках", (oneselfWithoutHome2 ? 32 : 256));
        r2.throwName = "нет деревьев";
        if (r2.oneself) {
            who.stockTree().noTree(world3);
            r2.step2 = Request.Step.CHEST;
            return;
        }
        r2.step2 = Request.Step.FROM_GIVE;
    }

    static BlockPos forestAlongMap(ServerWorld world3, BlockPos fromWhere) {
        BlockPos best2 = null;
        double nearest = Double.MAX_VALUE;
        for (int dx = -256; dx <= 256; dx += 16) {
            for (int dz = -256; dz <= 256; dz += 16) {
                BlockPos where;
                Biome terrain;
                double d = Math.hypot(dx, dz);
                if (d > 256.0 || d < 32.0 || d >= nearest || (terrain = world3.getBiome(where = new BlockPos(fromWhere.getX() + dx, fromWhere.getY(), fromWhere.getZ() + dz))).getCategory() != Biome.Category.FOREST && terrain.getCategory() != Biome.Category.TAIGA && terrain.getCategory() != Biome.Category.JUNGLE && terrain.getCategory() != Biome.Category.SAVANNA) continue;
                best2 = where;
                nearest = d;
            }
        }
        return best2;
    }

    private void askedQuestion(BoryaEntity who, ServerWorld world3, Request r2) {
        ServerPlayerEntity you = Wood.player(world3, r2);
        if (you == null) {
            this.cannotThis(r2);
            return;
        }
        if (!"твоё".equals(r2.question)) {
            if (!this.alongWillReach(who, you.getBlockPos(), 4.0) || !this.sawYouDat(who, (PlayerEntity)you)) {
                return;
            }
            r2.question = "твоё";
            r2.answer = "";
            r2.waitTo = world3.getTime() + 1200L;
            Remark.say2(who, Lines.FIREWOOD_MAY_YOUR, this);
            McFriend.LOGGER.info("Боря: дрова — спрашиваю про твоё дерево у {}", (r2.tree == null ? "?" : r2.tree.toShortString()));
            return;
        }
        this.look2(who, new Vec3d(you.getX(), you.getEyeY(), you.getZ()));
        if ("можно".equals(r2.answer)) {
            r2.mayYour = true;
            r2.question = "";
            r2.answer = "";
            Remark.say2(who, Lines.FIREWOOD_MAY, this);
            r2.step2 = Request.Step.GO;
            return;
        }
        if ("нельзя".equals(r2.answer) || world3.getTime() > r2.waitTo) {
            Remark.say2(who, Lines.FIREWOOD_CANNOT, this);
            this.cannotThis(r2);
        }
    }

    private void cannotThis(Request r2) {
        if (r2.tree != null) {
            r2.cannot.add(r2.tree.asLong());
        }
        r2.tree = null;
        r2.logTree.clear();
        r2.question = "";
        r2.answer = "";
        this.tree = null;
        r2.step2 = Request.Step.SEARCH;
    }

    private void go(BoryaEntity who, ServerWorld world3, Request r2) {
        boolean steppedTo2;
        if (this.tree == null) {
            this.tree = this.fromMemory(world3, r2);
            if (this.tree == null || this.tree.remained(world3) == 0) {
                this.cannotThis(r2);
                return;
            }
        }
        if (this.stands2 == null) {
            if (who.answer3()) {
                return;
            }
            this.stands2 = Wood.whereStands(world3, this.tree, who, this.badPlace);
            if (this.stands2 == null) {
                McFriend.LOGGER.info("Боря: дрова — встать у дерева {} негде", this.tree.lower().toShortString());
                this.cannotThis(r2);
                return;
            }
            this.releaseGaze(who);
            if (!this.sentOff2(who, this.stands2)) {
                this.cannotThis(r2);
                return;
            }
            this.goTo = world3.getTime() + 400L + (long)(Math.sqrt(this.stands2.getSquaredDistance((Vec3i)who.getBlockPos())) * 10.0);
            return;
        }
        double toPlace2 = Math.hypot(who.getX() - ((double)this.stands2.getX() + 0.5), who.getZ() - ((double)this.stands2.getZ() + 0.5));
        boolean go2 = this.trip >= 0 && who.trip() == this.trip;
        boolean bl = steppedTo2 = toPlace2 < 0.6 && Math.abs(who.getY() - (double)this.stands2.getY()) < 1.0 || !go2 && toPlace2 < 1.6 && who.isOnGround() && this.nextLog(who, world3) != null;
        if (steppedTo2) {
            who.stop();
            this.trip = -1;
            who.swimming(false);
            r2.step2 = Request.Step.CHOPPED_WOOD;
            this.wantedFallen(who, world3);
            return;
        }
        if (this.trip >= 0 && who.trip() == this.trip && world3.getTime() < this.goTo) {
            Vec3d trunk = Vec3d.ofCenter((Vec3i)this.tree.lower()).add(0.0, 1.0, 0.0);
            if (toPlace2 < 5.0 && Gaze.asideTo((MobEntity)who, trunk) < 60.0) {
                this.look2(who, trunk);
            } else {
                this.releaseGaze(who);
            }
            return;
        }
        who.stop();
        this.trip = -1;
        this.badPlace.add(this.stands2.asLong());
        this.stands2 = null;
        if (++this.notSteppedTo >= 2) {
            McFriend.LOGGER.info("Боря: дрова — до дерева {} не дошёл", this.tree.lower().toShortString());
            this.notSteppedTo = 0;
            this.badPlace.clear();
            this.cannotThis(r2);
        }
    }

    static BlockPos whereStands(ServerWorld world3, Trees.Tree d3, BoryaEntity who, LongOpenHashSet bad) {
        BlockPos lower = d3.lower();
        boolean dynamic = DynamicTreesModule.branch(d3.species().getDefaultState());
        while (!dynamic && lower.getY() > 0 && world3.getBlockState(lower.down()).getCollisionShape((BlockView)world3, lower.down()).isEmpty()) {
            lower = lower.down();
        }
        ArrayList<BlockPos> trunk = new ArrayList<BlockPos>();
        trunk.add(lower);
        if (d3.giant()) {
            trunk.add(lower.east());
            trunk.add(lower.south());
            trunk.add(lower.east().south());
        }
        int growth = (int)Math.ceil(who.getHeight());
        BlockPos best = null;
        double better = Double.MAX_VALUE;
        int range = dynamic ? 4 : 3;
        for (BlockPos b : trunk) {
            for (int dx = -range; dx <= range; ++dx) {
                for (int dz = -range; dz <= range; ++dz) {
                    for (int dy = -1; dy <= 1; ++dy) {
                        BlockPos feet = b.add(dx, dy, dz);
                        if (trunk.contains(new BlockPos(feet.getX(), b.getY(), feet.getZ())) || bad.contains(feet.asLong()) || !Wood.mayStands(world3, feet, growth)) continue;
                        double toTrunk = Double.MAX_VALUE;
                        for (BlockPos with : trunk) {
                            toTrunk = Math.min(toTrunk, Math.hypot(feet.getX() - with.getX(), feet.getZ() - with.getZ()));
                        }
                        double rate = toTrunk * 100.0 + Math.sqrt(feet.getSquaredDistance((Vec3i)who.getBlockPos()));
                        if (!(rate < better)
                            || dynamic && !DynamicTreesModule.canApproach(who, world3, d3.lower(), feet)) continue;
                        best = feet;
                        better = rate;
                    }
                }
            }
        }
        if (best != null && better >= 150.0) {
            McFriend.LOGGER.info("Боря: дрова — встать вплотную нельзя ({}), встану в {} от ствола", Wood.whySoNotClose(world3, trunk, growth), String.format("%.1f", Math.floor(better / 100.0 * 10.0) / 10.0));
        }
        return best;
    }

    static String whySoNotClose(ServerWorld world3, List<BlockPos> trunk, int growth) {
        BlockPos b = trunk.get(0);
        for (Direction toward : Direction.Type.HORIZONTAL) {
            BlockPos feet = b.offset(toward);
            if (trunk.contains(feet)) continue;
            return String.valueOf(toward) + ": под ногами " + String.valueOf(world3.getBlockState(feet.down()).getBlock()) + ", в ногах " + String.valueOf(world3.getBlockState(feet).getBlock()) + ", выше " + String.valueOf(world3.getBlockState(feet.up()).getBlock()) + ", рост " + growth;
        }
        return "?";
    }

    static boolean mayStands(ServerWorld world3, BlockPos feet, int growth) {
        if (!world3.getBlockState(feet.down()).isSideSolidFullSquare((BlockView)world3, feet.down(), Direction.UP)) {
            return false;
        }
        for (int i = 0; i < growth; ++i) {
            BlockState s = world3.getBlockState(feet.up(i));
            if (s.getCollisionShape((BlockView)world3, feet.up(i)).isEmpty() && s.getFluidState().isEmpty()) continue;
            return false;
        }
        return true;
    }

    private void wantedFallen(BoryaEntity who, ServerWorld world3) {
        if (this.tree == null) {
            return;
        }
        Box frameBox = this.tree.frameBox();
        who.wanted("дерево", lying -> frameBox.contains(lying.getPos()) && Wood.fallenWithTree(lying.getStack()), world3.getTime() + 6000L);
    }

    static boolean fallenWithTree(ItemStack s) {
        return DynamicTreesModule.seed(s.getItem()) || s.getItem().isIn(ItemTags.LOGS) || s.getItem().isIn(ItemTags.SAPLINGS) || s.getItem() == Items.APPLE || s.getItem() == Items.STICK;
    }

    private void choppedWood(BoryaEntity who, ServerWorld world3, Request r2) {
        if (who.age % 200 == 0 && this.tree != null) {
            McFriend.LOGGER.info("Боря: дрова — рублю {}/{}: бревно {}, прыжок {}, на земле {}, столб {}, осталось {}, выше есть {}", new Object[]{r2.chopped, r2.howMany, this.choppedWood2 == null ? "—" : this.choppedWood2.toShortString(), this.jumpWith != null, who.isOnGround(), r2.pillar2.size(), this.tree.remained(world3), this.higherExists(who, world3)});
        }
        if (this.tree == null) {
            this.tree = this.fromMemory(world3, r2);
            if (this.tree == null) {
                r2.step2 = Wood.onPrepHeight(r2) ? Request.Step.DESCENT : Request.Step.SEARCH;
                return;
            }
        }
        this.searchBeforehand(who, world3, r2);
        if (this.jumpWith != null) {
            this.jump(who, world3, r2);
            return;
        }
        if (r2.makesAxe && who.age % 10 == 0 && this.towardCraft(who, world3, r2, Request.Step.GO)) {
            return;
        }
        if (who.answer3()) {
            return;
        }
        if (who.grove().giant(this.tree) && r2.chopped >= r2.howMany) {
            this.treeEnded(who, world3, r2);
            return;
        }
        if (this.choppedWood2 == null) {
            this.choppedWood2 = this.nextLog(who, world3);
        }
        if (this.choppedWood2 == null) {
            if (r2.bridge.isEmpty() && this.higherExists(who, world3) && r2.pillar2.size() < 32 && this.beganJump(who, world3, r2)) {
                return;
            }
            if (!r2.pillar2.isEmpty() && this.bridge(who, world3, r2)) {
                return;
            }
            if (!this.onPrepOwn(who, r2) && this.tree.remained(world3) > 0 && this.notSteppedTo < 2) {
                ++this.notSteppedTo;
                this.badPlace.add(who.getBlockPos().asLong());
                this.stands2 = null;
                r2.step2 = Request.Step.GO;
                return;
            }
            this.notSteppedTo = 0;
            this.badPlace.clear();
            this.treeEnded(who, world3, r2);
            return;
        }
        BlockState s = world3.getBlockState(this.choppedWood2);
        if (!s.isOf(this.tree.species())) {
            world3.setBlockBreakingInfo(who.getEntityId(), this.choppedWood2, -1);
            this.choppedWood2 = null;
            return;
        }
        BlockPos bothers = this.onPrepPath(who, world3, this.choppedWood2);
        if (bothers != null) {
            BlockState m = world3.getBlockState(bothers);
            if (Wood.soft(world3, bothers, m)) {
                this.hit(who, world3, bothers, m);
                return;
            }
            world3.setBlockBreakingInfo(who.getEntityId(), this.choppedWood2, -1);
            if (m.isOf(this.tree.species()) && this.tree.log2().contains(bothers) && !this.cannotReach2.contains(bothers)) {
                this.choppedWood2 = bothers;
            } else {
                this.cannotReach2.add(this.choppedWood2);
                this.choppedWood2 = null;
            }
            return;
        }
        this.takeAxe(who);
        if (this.hit(who, world3, this.choppedWood2, s)) {
            this.logHouse(who, world3, r2);
        }
    }

    private BlockPos nextLog(BoryaEntity who, ServerWorld world3) {
        Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        BlockPos best = null;
        double better = Double.MAX_VALUE;
        if (!who.getBlockPos().equals(this.cannotReachFromWhere)) {
            this.cannotReach2.clear();
            this.cannotReachFromWhere = who.getBlockPos().toImmutable();
        }
        for (BlockPos b : this.tree.log2()) {
            if (!world3.getBlockState(b).isOf(this.tree.species()) || this.cannotReach2.contains(b)) continue;
            double d = eye2.distanceTo(Vec3d.ofCenter((Vec3i)b));
            double rate = (double)b.getY() * 100.0 + d;
            if (!(d <= 4.5) || !(rate < better) || !this.mayTookOut(who, world3, b)) continue;
            best = b;
            better = rate;
        }
        return best;
    }

    private BlockPos onPrepPath(BoryaEntity who, ServerWorld world3, BlockPos goals2) {
        boolean own;
        BlockPos bothers = this.ray(who, world3, goals2, Vec3d.ofCenter((Vec3i)goals2));
        if (bothers == null) {
            return null;
        }
        BlockState m = world3.getBlockState(bothers);
        boolean bl = own = this.tree != null && m.isOf(this.tree.species()) && this.tree.log2().contains(bothers);
        if (!Wood.soft(world3, bothers, m) && !own) {
            for (Vec3d shift : PAST) {
                if (this.ray(who, world3, goals2, Vec3d.ofCenter((Vec3i)goals2).add(shift)) != null) continue;
                return null;
            }
        }
        return bothers;
    }

    private BlockPos ray(BoryaEntity who, ServerWorld world3, BlockPos goals2, Vec3d whereTo) {
        BlockHitResult ray = world3.raycast(new RaycastContext(new Vec3d(who.getX(), who.getEyeY(), who.getZ()), whereTo, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, (Entity)who));
        if (ray.getType() == HitResult.Type.MISS || ray.getBlockPos().equals(goals2)) {
            return null;
        }
        return ray.getBlockPos().toImmutable();
    }

    private boolean mayTookOut(BoryaEntity who, ServerWorld world3, BlockPos log) {
        BlockPos bothers = this.onPrepPath(who, world3, log);
        if (bothers == null) {
            return true;
        }
        BlockState s = world3.getBlockState(bothers);
        return Wood.soft(world3, bothers, s) || s.isOf(this.tree.species()) && this.tree.log2().contains(bothers);
    }

    static boolean soft(ServerWorld world3, BlockPos where, BlockState s) {
        if (Placed.of(world3).exists(where)) {
            return false;
        }
        return s.getBlock() instanceof LeavesBlock || s.getMaterial().isReplaceable() || s.isOf(Blocks.COCOA) || false || s.isOf(Blocks.SNOW);
    }

    private void remember(Request r2, Trees.Tree d3) {
        r2.logTree.clear();
        for (BlockPos b : d3.log2()) {
            r2.logTree.add(b.asLong());
        }
        r2.treeGiant = d3.giant();
        r2.treeYour = d3.your();
    }

    private Trees.Tree fromMemory(ServerWorld world3, Request r2) {
        if (DynamicTreesModule.active()) {
            Trees.Tree base = r2.tree == null ? null : Trees.lookOver(world3, r2.tree, null);
            if (base != null) {
                this.remember(r2, base);
            }
            return base;
        }
        if (r2.logTree.isEmpty()) {
            Trees.Tree d3 = r2.tree == null ? null : Trees.lookOver(world3, r2.tree, null, r2.chopped > 0);
            if (d3 != null) {
                this.remember(r2, d3);
            }
            return d3;
        }
        ArrayList<BlockPos> stand = new ArrayList<BlockPos>();
        Block species = null;
        LongListIterator longListIterator = r2.logTree.iterator();
        while (longListIterator.hasNext()) {
            long toward = (Long)longListIterator.next();
            BlockPos b2 = BlockPos.fromLong((long)toward);
            BlockState s = world3.getBlockState(b2);
            if (!Trees.log(s) || species != null && !((s.getBlock() == species))) continue;
            species = s.getBlock();
            stand.add(b2);
        }
        if (stand.isEmpty()) {
            return null;
        }
        stand.sort(Comparator.comparingInt((BlockPos b) -> b.getY()).thenComparingInt(b -> b.getX()).thenComparingInt(b -> b.getZ()));
        return new Trees.Tree((BlockPos)stand.get(0), species, List.copyOf(stand), r2.treeGiant, r2.treeYour);
    }

    private boolean higherExists(BoryaEntity who, ServerWorld world3) {
        double head = who.getEyeY();
        for (BlockPos b : this.tree.log2()) {
            if (!world3.getBlockState(b).isOf(this.tree.species()) || !((double)b.getY() + 0.5 > head) || !(Math.hypot((double)b.getX() + 0.5 - who.getX(), (double)b.getZ() + 0.5 - who.getZ()) <= 4.5)) continue;
            return true;
        }
        return false;
    }

    private void takeAxe(BoryaEntity who) {
        ItemStack best2;
        ItemStack inHand = who.getMainHandStack();
        if (Axes.tier(inHand) > 0 && !Axes.fit(inHand)) {
            Inventory sack = who.bag();
            for (int i = 0; i < sack.size(); ++i) {
                if (!sack.getStack(i).isEmpty()) continue;
                sack.setStack(i, inHand);
                who.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
                break;
            }
        }
        if ((best2 = Axes.best2(who)).isEmpty() || best2 == who.getMainHandStack()) {
            return;
        }
        Inventory sack = who.bag();
        for (int i = 0; i < sack.size(); ++i) {
            if (sack.getStack(i) != best2) continue;
            ItemStack inHand2 = who.getMainHandStack();
            who.setStackInHand(Hand.MAIN_HAND, best2);
            sack.setStack(i, inHand2);
            return;
        }
    }

    private boolean hit(BoryaEntity who, ServerWorld world3, BlockPos where, BlockState s) {
        boolean dynamicBranch = DynamicTreesModule.branch(s);
        if ((dynamicBranch || DynamicTreesModule.active() && Trees.log(s))
                && !DynamicTreesModule.trunkBase(world3, where, s)) {
            this.cannotReach2.add(where);
            this.choppedWood2 = null;
            return false;
        }
        Vec3d middle;
        if (!where.equals(this.beat2)) {
            if (dynamicBranch && !DynamicTreesModule.canStartFelling(who, world3, where)) {
                this.cannotReach2.add(where);
                this.choppedWood2 = null;
                return false;
            }
            this.beat2 = where.toImmutable();
            this.made = 0.0;
            this.swing = 0;
        }
        Vec3d whereTo = middle = Vec3d.ofCenter((Vec3i)where);
        if (Math.hypot(middle.x - who.getX(), middle.z - who.getZ()) < 0.3) {
            double turns = Math.toRadians(who.getHeadYaw());
            whereTo = new Vec3d(middle.x - Math.sin(turns) * 0.35, (double)where.getY() + 1.0, middle.z + Math.cos(turns) * 0.35);
        }
        this.look2(who, whereTo);
        who.eyes().feet(whereTo, true);
        if (this.swing++ % 5 == 0) {
            who.swingHand(Hand.MAIN_HAND);
            BlockSoundGroup sound = s.getSoundGroup();
            world3.playSound(null, where, sound.getHitSound(), SoundCategory.BLOCKS, (sound.getVolume() + 1.0f) / 8.0f, sound.getPitch() * 0.5f);
            world3.spawnParticles((ParticleEffect)new BlockStateParticleEffect(ParticleTypes.BLOCK, s), middle.x, middle.y, middle.z, 6, 0.3, 0.3, 0.3, 0.02);
        }
        double tick2 = Math.max(1.0, Breaking.ticks((BlockView)world3, where, s, (LivingEntity)who));
        this.made += 1.0 / tick2;
        world3.setBlockBreakingInfo(who.getEntityId(), where, Math.min(9, (int)(this.made * 10.0)));
        if (this.made < 1.0) {
            return false;
        }
        world3.setBlockBreakingInfo(who.getEntityId(), where, -1);
        if (dynamicBranch) {
            if (!DynamicTreesModule.fell(who, world3, where, s)) {
                this.beat2 = null;
                this.cannotReach2.add(where);
                this.choppedWood2 = null;
                return false;
            }
        } else {
            world3.breakBlock(where, true, (Entity)who);
        }
        who.underBack(where);
        this.beat2 = null;
        return true;
    }

    private void logHouse(BoryaEntity who, ServerWorld world3, Request r2) {
        ItemStack axe;
        this.choppedWood2 = null;
        ++r2.chopped;
        for (BlockPos b : this.tree.log2()) {
            if (!world3.getBlockState(b).isOf(this.tree.species())) continue;
            r2.tree = b;
            break;
        }
        if (!DynamicTreesModule.branch(this.tree.species().getDefaultState()) && Axes.tier(axe = who.getMainHandStack()) > 0) {
            axe.damage(1, who.getEntityWorld().random, null);
            if (who.getMainHandStack().isEmpty() && Axes.best2(who).isEmpty()) {
                r2.howMany = Math.min(r2.howMany, 16);
                r2.throwName = "топор";
                McFriend.LOGGER.info("Боря: дрова — топор сломался, запасного нет ({}/{})", r2.chopped, r2.howMany);
            }
        }
    }

    private void treeEnded(BoryaEntity who, ServerWorld world3, Request r2) {
        McFriend.LOGGER.info("Боря: дрова — дерево у {} всё ({}/{}), осталось брёвен {}{}", new Object[]{this.tree.lower().toShortString(), r2.chopped, r2.howMany, this.tree.remained(world3), this.tree.remained(world3) == 0 ? "" : " " + String.valueOf(this.tree.log2().stream().filter(b -> world3.getBlockState(b).isOf(this.tree.species())).limit(4L).map(Vec3i::toShortString).toList()) + ", стою " + who.getBlockPos().toShortString()});
        who.grove().logHouse(world3, this.tree);
        r2.cannot.add(this.tree.lower().asLong());
        LongListIterator longListIterator = r2.logTree.iterator();
        while (longListIterator.hasNext()) {
            long toward = (Long)longListIterator.next();
            r2.cannot.add(toward);
        }
        r2.logTree.clear();
        this.tree = null;
        this.stands2 = null;
        r2.tree = null;
        if (Wood.onPrepHeight(r2)) {
            r2.step2 = Request.Step.DESCENT;
            return;
        }
        if (r2.help) {
            r2.step2 = this.sessionEnded(who, world3, r2) || Wood.throwName(r2) ? this.whereToCarry(who, world3, r2) : Request.Step.SEARCH;
            return;
        }
        this.choppedWoodFar(who, world3, r2);
    }

    private static boolean throwName(Request r2) {
        return !r2.throwName.isEmpty() && !"топор".equals(r2.throwName);
    }

    private static boolean help(BoryaEntity who, ServerWorld world3) {
        if (who.age % 20 != 0) {
            return false;
        }
        Task now2 = who.tasks().current();
        if (now2 != null && !(now2 instanceof NothingToDo) && !(now2 instanceof Follow) || who.angry() || Tiredness.tired(who) || Wood.rain(world3, who) || who.ordered()) {
            return false;
        }
        for (ServerPlayerEntity you : world3.getPlayers()) {
            Chops.Chop r2 = Chops.last2(you.getUuid());
            if (r2 == null || world3.getTime() - r2.whenName() > 100L || r2.axe() > 2 || who.squaredDistanceTo(Vec3d.ofCenter((Vec3i)r2.where())) > 576.0 || Chops.series2(you.getUuid()) == who.helpNotMust()) continue;
            Request help = new Request(you.getUuid(), r2.where());
            help.help = true;
            help.howMany = 100000;
            help.behindMe = who.switched("ходить за мной");
            if (help.behindMe) {
                who.flip("ходить за мной", false);
            }
            who.firewood(help);
            McFriend.LOGGER.info("Боря: дрова — ты рубишь {} {}, ищу дерево рядом", r2.species(), r2.axe() == 0 ? "руками" : "топором " + r2.axe());
            return true;
        }
        return false;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static boolean helpAlongButton(BoryaEntity who) {
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) return false;
        ServerWorld world3 = (ServerWorld)world;
        if (who.firewood() != null) return false;
        if (who.mine().locked()) return false;
        if (!Wood.help(who, world3)) return false;
        return true;
    }

    private void sayAboutItTree(BoryaEntity who, ServerWorld world3, Request r2, Trees.Tree d3) {
        boolean far;
        ServerPlayerEntity you = Wood.player(world3, r2);
        boolean bl = far = you != null && Math.hypot(you.getX() - (double)d3.lower().getX(), you.getZ() - (double)d3.lower().getZ()) > 20.0;
        if (far && !r2.farWillSay) {
            r2.farWillSay = true;
            r2.takeNearby = true;
            who.answer2(Lines.FIREWOOD_FAR, (PlayerEntity)you);
            McFriend.LOGGER.info("Боря: дрова — дерево вдали, говорю и иду");
        } else if (!r2.takeNearby) {
            r2.takeNearby = true;
            if (you != null) {
                who.answer2(Lines.FIREWOOD_HELP, (PlayerEntity)you);
            }
        }
    }

    private boolean yourStands(ServerWorld world3) {
        for (BlockPos b : this.yourLog) {
            if (!Trees.log(world3.getBlockState(b))) continue;
            return true;
        }
        return false;
    }

    private void wait2(BoryaEntity who, ServerWorld world3, Request r2) {
        ServerPlayerEntity you = Wood.player(world3, r2);
        if (you == null || this.sessionEnded(who, world3, r2) || !this.yourStands(world3)) {
            r2.step2 = this.whereToCarry(who, world3, r2);
            return;
        }
        if (!this.waitABitWillSay) {
            this.waitABitWillSay = true;
            long series2 = Chops.series2(r2.whose);
            if (r2.chopped > 0) {
                Remark.say2(who, Lines.FIREWOOD_WAIT_A_BIT, this);
            } else if (series2 != this.refusalInSeries) {
                this.refusalInSeries = series2;
                Remark.say2(who, Lines.FIREWOOD_TREE_NO, this);
            }
            McFriend.LOGGER.info("Боря: дрова — помогаю, а деревьев и в {} блоках нет; жду тебя", 64);
        }
        this.lookOnPrep(who, (Entity)you);
        if (world3.getTime() >= this.waitSearchIn) {
            this.waitSearchIn = world3.getTime() + 40L;
            r2.step2 = Request.Step.SEARCH;
            return;
        }
        if (this.alongWillReach(who, you.getBlockPos(), 3.0) && this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
            this.trip = -1;
        }
    }

    private boolean sessionEnded(BoryaEntity who, ServerWorld world3, Request r2) {
        Chops.Chop you = Chops.last2(r2.whose);
        ServerPlayerEntity player = Wood.player(world3, r2);
        return you == null || player == null || world3.getTime() - you.whenName() > 600L || player.squaredDistanceTo(Vec3d.ofCenter((Vec3i)you.where())) > 1024.0;
    }

    private static boolean leaveOffFromChoppedWood(ServerWorld world3, Request r2) {
        Chops.Chop chop = Chops.last2(r2.whose);
        ServerPlayerEntity player = Wood.player(world3, r2);
        return chop != null && player != null && player.squaredDistanceTo(Vec3d.ofCenter((Vec3i)chop.where())) > 1024.0;
    }

    private void yourNow(ServerWorld world3, Request r2, BlockPos whereChop) {
        this.yourLog.clear();
        for (BlockPos p : BlockPos.iterate((BlockPos)whereChop.add(-2, -2, -2), (BlockPos)whereChop.add(2, 14, 2))) {
            if (!Trees.log(world3.getBlockState(p)) || this.yourLog.contains(p)) continue;
            Trees.Tree your = Trees.lookOver(world3, p.toImmutable(), null, true);
            if (your == null) {
                r2.cannot.add(p.asLong());
                continue;
            }
            this.yourLog.addAll(your.log2());
            r2.cannot.add(your.lower().asLong());
            for (BlockPos b : your.log2()) {
                r2.cannot.add(b.asLong());
            }
        }
    }

    private boolean beganJump(BoryaEntity who, ServerWorld world3, Request r2) {
        if (!who.isOnGround() && this.notOnPrepGround++ < 20) {
            return true;
        }
        this.notOnPrepGround = 0;
        BlockPos feet = who.getBlockPos();
        int growth = (int)Math.ceil(who.getHeight());
        for (int i = 1; i <= growth; ++i) {
            BlockPos above = feet.up(i);
            BlockState s = world3.getBlockState(above);
            if (s.getBlock() instanceof LeavesBlock) {
                this.hit(who, world3, above, s);
                return true;
            }
            if (s.getCollisionShape((BlockView)world3, above).isEmpty()) continue;
            return false;
        }
        if (Wood.thanPlaces(who, !r2.pillarTowardYou).isEmpty()) {
            McFriend.LOGGER.info("Боря: дрова — столб ставить нечем");
            return false;
        }
        who.stop();
        Vec3d middle = new Vec3d((double)feet.getX() + 0.5, who.getY(), (double)feet.getZ() + 0.5);
        if (who.getPos().distanceTo(middle) > 0.05) {
            this.step2(who, world3, middle, false);
            return true;
        }
        who.refreshPositionAndAngles(middle.x, middle.y, middle.z, who.getYaw(0.0f), who.getPitch(0.0f));
        who.getJumpControl().setActive();
        this.jumpWith = feet.toImmutable();
        this.jumpIn = world3.getTime();
        return true;
    }

    private void jump(BoryaEntity who, ServerWorld world3, Request r2) {
        boolean longName;
        BlockPos cell = this.jumpWith;
        Vec3d v = who.getVelocity();
        who.setVelocity(0.0, v.y, 0.0);
        who.refreshPositionAndAngles((double)cell.getX() + 0.5, who.getY(), (double)cell.getZ() + 0.5, who.getYaw(0.0f), who.getPitch(0.0f));
        boolean higher = who.getY() >= (double)cell.getY() + 1.0;
        boolean bl = longName = world3.getTime() - this.jumpIn > 12L;
        if (!higher && !longName) {
            return;
        }
        BlockState inFeet = world3.getBlockState(cell);
        if (!inFeet.isAir() && inFeet.getMaterial().isReplaceable()) {
            world3.breakBlock(cell, false, (Entity)who);
        }
        if (!world3.getBlockState(cell).isAir() || !this.setDown2(who, world3, cell, r2.pillar2)) {
            McFriend.LOGGER.info("Боря: дрова — столб: не поставил в {} ({}), выше {}, тиков {}", new Object[]{cell.toShortString(), world3.getBlockState(cell).getBlock(), higher, world3.getTime() - this.jumpIn});
            this.jumpWith = null;
            return;
        }
        McFriend.LOGGER.info("Боря: дрова — столб: блок {} в {} ({}, тиков {})", new Object[]{r2.pillar2.size(), cell.toShortString(), higher ? "в прыжке" : "подставил", world3.getTime() - this.jumpIn});
        if (!higher) {
            who.refreshPositionAndAngles((double)cell.getX() + 0.5, (double)cell.getY() + 1.0, (double)cell.getZ() + 0.5, who.getYaw(0.0f), who.getPitch(0.0f));
        }
        this.jumpWith = null;
        this.pauseTo = world3.getTime() + 4L;
    }

    static ItemStack thanPlaces(BoryaEntity who) {
        return Wood.thanPlaces(who, true);
    }

    static ItemStack thanPlaces(BoryaEntity who, boolean log2) {
        int i;
        Inventory sack = who.bag();
        if (log2) {
            for (i = 0; i < sack.size(); ++i) {
                if (!sack.getStack(i).getItem().isIn(ItemTags.LOGS)) continue;
                return sack.getStack(i);
            }
        }
        for (i = 0; i < sack.size(); ++i) {
            ItemStack s = sack.getStack(i);
            if (!Moves.canLayWith(s) || !log2 && s.getItem().isIn(ItemTags.LOGS)) continue;
            return s;
        }
        return ItemStack.EMPTY;
    }

    static int howManyNotLog(BoryaEntity who) {
        Inventory sack = who.bag();
        int n = 0;
        for (int i = 0; i < sack.size(); ++i) {
            ItemStack s = sack.getStack(i);
            if (!Moves.canLayWith(s) || s.getItem().isIn(ItemTags.LOGS)) continue;
            n += s.getCount();
        }
        return n;
    }

    private boolean withoutLog() {
        return this.requestWord != null && this.requestWord.pillarTowardYou;
    }

    private boolean onPrepOwn(BoryaEntity who, Request r2) {
        BlockPos under = who.getBlockPos().down();
        return r2.pillar2.contains(under) || r2.bridge.contains(under);
    }

    private void notTree(Request r2, BlockPos where) {
        if (this.tree != null && this.tree.log2().contains(where)) {
            ArrayList<BlockPos> WITHOUT = new ArrayList<BlockPos>(this.tree.log2());
            WITHOUT.remove(where);
            this.tree = new Trees.Tree(this.tree.lower(), this.tree.species(), List.copyOf(WITHOUT), this.tree.giant(), this.tree.your());
        }
        r2.logTree.rem(where.asLong());
    }

    private boolean setDown2(BoryaEntity who, ServerWorld world3, BlockPos where, List<BlockPos> whereTo) {
        Item item;
        ItemStack than = Wood.thanPlaces(who, !this.withoutLog());
        if (than.isEmpty() || !((item = than.getItem()) instanceof BlockItem)) {
            return false;
        }
        BlockItem block = (BlockItem)item;
        BlockState s = block.getBlock().getDefaultState();
        world3.setBlockState(where, s, 3);
        world3.playSound(null, where, s.getSoundGroup().getPlaceSound(), SoundCategory.BLOCKS, 1.0f, 0.8f);
        /* 1.16.5: emitGameEvent вырезан (game events нет) */;
        who.swingHand(Hand.MAIN_HAND);
        than.decrement(1);
        whereTo.add(where.toImmutable());
        if (this.requestWord != null) {
            this.notTree(this.requestWord, where);
        }
        return true;
    }

    private void descent(BoryaEntity who, ServerWorld world3, Request r2) {
        BlockState s;
        if (this.searching != null && !this.searching.ready()) {
            this.searching.step2(world3);
        }
        if (!r2.bridge.isEmpty()) {
            this.backAlongBridge(who, world3, r2);
            return;
        }
        if (r2.pillar2.isEmpty()) {
            this.climbedDown(who, world3, r2);
            return;
        }
        if (!who.isOnGround()) {
            return;
        }
        BlockPos under = who.getBlockPos().down();
        int i = r2.pillar2.indexOf(under);
        if (i < 0 && r2.pillarTowardYou) {
            BlockPos up = r2.pillar2.get(r2.pillar2.size() - 1).up();
            if (this.towardTopWith < 0L) {
                this.towardTopWith = world3.getTime();
            }
            if (Math.hypot(who.getX() - (double)up.getX() - 0.5, who.getZ() - (double)up.getZ() - 0.5) <= 1.5 && Math.abs(who.getY() - (double)up.getY()) < 0.6) {
                this.step2(who, world3, new Vec3d((double)up.getX() + 0.5, (double)up.getY(), (double)up.getZ() + 0.5), true);
                return;
            }
            if (world3.getTime() - this.towardTopWith < 600L) {
                this.alongWillReach(who, up, 0.45);
                return;
            }
            if (world3.getTime() - this.towardTopWith == 600L) {
                McFriend.LOGGER.info("Боря: дрова — к верху столба не вернуться: разбираю, что достану");
            }
        } else if (i >= 0) {
            this.towardTopWith = -1L;
        }
        if (i < 0) {
            if (this.takesApartWithGround(who, world3, r2)) {
                this.climbedDown(who, world3, r2);
            }
            return;
        }
        if (this.choppedWood2 == null || !this.choppedWood2.equals(under)) {
            this.choppedWood2 = under;
        }
        if ((s = world3.getBlockState(under)).isAir() || this.hit(who, world3, under, s)) {
            r2.pillar2.remove(i);
            this.choppedWood2 = null;
        }
    }

    private void step2(BoryaEntity who, ServerWorld world3, Vec3d whereTo, boolean faceSkin) {
        who.stop();
        this.trip = -1;
        Vec3d offFrom = who.getPos();
        double aside = Math.hypot(whereTo.x - offFrom.x, whereTo.z - offFrom.z);
        double far = aside + Math.abs(whereTo.y - offFrom.y);
        this.stepOffFrom = offFrom;
        this.stepWhereTo = whereTo;
        this.stepTick = 0;
        this.stepTick2 = Math.max(2, (int)Math.ceil(far / 0.144));
        this.pauseTo = world3.getTime() + (long)this.stepTick2 + 2L;
        if (faceSkin && aside > 0.3) {
            float corner2 = (float)(Math.atan2(whereTo.z - offFrom.z, whereTo.x - offFrom.x) * 57.29577951308232) - 90.0f;
            who.yaw = corner2;
            who.setBodyYaw(corner2);
            who.setHeadYaw(corner2);
        }
    }

    private boolean step(BoryaEntity who) {
        if (this.stepWhereTo == null) {
            return false;
        }
        ++this.stepTick;
        double t = Math.min(1.0, (double)this.stepTick / (double)this.stepTick2);
        double aside = Wood.smooth(t);
        double up = this.stepWhereTo.y >= this.stepOffFrom.y ? Wood.smooth(Math.min(1.0, 2.0 * t)) : Wood.smooth(Math.max(0.0, 2.0 * t - 1.0));
        double x = this.stepOffFrom.x + (this.stepWhereTo.x - this.stepOffFrom.x) * aside;
        double y = this.stepOffFrom.y + (this.stepWhereTo.y - this.stepOffFrom.y) * up;
        double z = this.stepOffFrom.z + (this.stepWhereTo.z - this.stepOffFrom.z) * aside;
        who.setVelocity(Vec3d.ZERO);
        who.setPosition(x, y, z);
        if (t < 1.0) {
            return true;
        }
        this.stepWhereTo = null;
        this.stepOffFrom = null;
        return false;
    }

    private static double smooth(double t) {
        return t * t * (3.0 - 2.0 * t);
    }

    private boolean bridge(BoryaEntity who, ServerWorld world3, Request r2) {
        if (r2.bridge.size() >= 4 || this.tree == null) {
            return false;
        }
        if (!who.isOnGround()) {
            if (this.notOnPrepGround >= 20) {
                McFriend.LOGGER.info("Боря: дрова — мостик: секунду не на земле, стою в {}", who.getPos());
            }
            return this.notOnPrepGround++ < 20;
        }
        this.notOnPrepGround = 0;
        BlockPos feet = who.getBlockPos();
        BlockPos goals2 = null;
        double nearest = Double.MAX_VALUE;
        for (BlockPos b : this.tree.log2()) {
            double d;
            if (!world3.getBlockState(b).isOf(this.tree.species()) || Math.abs(b.getY() - feet.getY()) > 3 || !((d = Math.hypot(b.getX() - feet.getX(), b.getZ() - feet.getZ())) < nearest)) continue;
            goals2 = b;
            nearest = d;
        }
        if (goals2 == null || nearest < 1.5) {
            if (goals2 == null && this.tree.remained(world3) > 0) {
                McFriend.LOGGER.info("Боря: дрова — мостик: веток на высоте ног ±3 нет (ноги {})", feet.toShortString());
            } else if (goals2 != null) {
                McFriend.LOGGER.info("Боря: дрова — мостик: ветка у {} рядом, а не достать", goals2.toShortString());
            }
            return false;
        }
        int dx = goals2.getX() - feet.getX();
        int dz = goals2.getZ() - feet.getZ();
        Direction toward = Math.abs(dx) >= Math.abs(dz) ? (dx > 0 ? Direction.EAST : Direction.WEST) : (dz > 0 ? Direction.SOUTH : Direction.NORTH);
        BlockPos whereTo = feet.offset(toward);
        int growth = (int)Math.ceil(who.getHeight());
        for (int k = 0; k < growth; ++k) {
            BlockPos c = whereTo.up(k);
            BlockState s = world3.getBlockState(c);
            if (s.getBlock() instanceof LeavesBlock) {
                this.hit(who, world3, c, s);
                return true;
            }
            if (s.getCollisionShape((BlockView)world3, c).isEmpty()) continue;
            McFriend.LOGGER.info("Боря: дрова — мостик: дальше {} ({})", c.toShortString(), s.getBlock());
            return false;
        }
        BlockPos support = whereTo.down();
        BlockState under = world3.getBlockState(support);
        if (under.getBlock() instanceof LeavesBlock) {
            this.hit(who, world3, support, under);
            return true;
        }
        if (under.isAir() || under.getMaterial().isReplaceable()) {
            if (!under.isAir()) {
                world3.breakBlock(support, false, (Entity)who);
            }
            if (!this.setDown2(who, world3, support, r2.bridge)) {
                return false;
            }
        } else if (!under.isSideSolidFullSquare((BlockView)world3, support, Direction.UP)) {
            McFriend.LOGGER.info("Боря: дрова — мостик: не на что встать у {} ({})", support.toShortString(), under.getBlock());
            return false;
        }
        this.step2(who, world3, new Vec3d((double)whereTo.getX() + 0.5, (double)whereTo.getY(), (double)whereTo.getZ() + 0.5), true);
        McFriend.LOGGER.info("Боря: дрова — мостик: блок {} к ветке у {}, шагаю {} тиков", new Object[]{r2.bridge.size(), goals2.toShortString(), this.stepTick2});
        return true;
    }

    private void backAlongBridge(BoryaEntity who, ServerWorld world3, Request r2) {
        if (!who.isOnGround()) {
            return;
        }
        BlockPos under = who.getBlockPos().down();
        BlockPos last = r2.bridge.get(r2.bridge.size() - 1);
        if (!r2.bridge.contains(under) && !r2.pillar2.contains(under)) {
            r2.pillar2.addAll(r2.bridge);
            r2.bridge.clear();
            return;
        }
        if (under.equals(last)) {
            BlockPos back = r2.bridge.size() >= 2 ? r2.bridge.get(r2.bridge.size() - 2) : (r2.pillar2.isEmpty() ? null : r2.pillar2.get(r2.pillar2.size() - 1));
            if (back == null) {
                r2.pillar2.addAll(r2.bridge);
                r2.bridge.clear();
                return;
            }
            this.step2(who, world3, new Vec3d((double)back.getX() + 0.5, (double)back.getY() + 1.0, (double)back.getZ() + 0.5), true);
            return;
        }
        BlockState s = world3.getBlockState(last);
        if (s.isAir() || this.hit(who, world3, last, s)) {
            r2.bridge.remove(r2.bridge.size() - 1);
            this.choppedWood2 = null;
        }
    }

    private boolean takesApartWithGround(BoryaEntity who, ServerWorld world3, Request r2) {
        boolean steppedTo2;
        BlockPos goals2;
        r2.pillar2.removeIf(b -> world3.getBlockState(b).isAir());
        if (r2.pillar2.isEmpty()) {
            this.remainderTo = -1L;
            this.byRemainder = null;
            return true;
        }
        if (this.remainderTo < 0L) {
            this.remainderTo = world3.getTime() + 400L;
            McFriend.LOGGER.info("Боря: дрова — сбили со столба, разберу остаток с земли ({} бл)", r2.pillar2.size());
        }
        if ((goals2 = this.tookOut(who, r2.pillar2)) != null) {
            BlockState s;
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
                this.trip = -1;
            }
            if (this.hit(who, world3, goals2, s = world3.getBlockState(goals2))) {
                r2.pillar2.remove(goals2);
            }
            return false;
        }
        if (this.byRemainder == null) {
            BlockPos lower = r2.pillar2.stream().min(Comparator.comparingInt(Vec3i::getY)).orElseThrow();
            this.byRemainder = Wood.nearbyFromBelow(world3, lower, who);
        }
        boolean bl = steppedTo2 = this.byRemainder != null && this.alongWillReach(who, this.byRemainder, 0.6);
        if (this.byRemainder == null || world3.getTime() > this.remainderTo || steppedTo2) {
            McFriend.LOGGER.info("Боря: дрова — остаток столба не достать, оставляю {} бл", r2.pillar2.size());
            r2.pillar2.clear();
            this.remainderTo = -1L;
            this.byRemainder = null;
            return true;
        }
        return false;
    }

    private BlockPos tookOut(BoryaEntity who, List<BlockPos> what) {
        Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        return what.stream().filter(b -> eye2.distanceTo(Vec3d.ofCenter((Vec3i)b)) <= 4.5).min(Comparator.comparingInt(Vec3i::getY)).orElse(null);
    }

    private static BlockPos nearbyFromBelow(ServerWorld world3, BlockPos lower, BoryaEntity who) {
        int growth = (int)Math.ceil(who.getHeight());
        BlockPos best = null;
        double nearest = Double.MAX_VALUE;
        for (Direction toward : Direction.Type.HORIZONTAL) {
            for (int dy = -1; dy <= 1; ++dy) {
                double d;
                BlockPos feet = lower.offset(toward).up(dy);
                if (!Wood.mayStands(world3, feet, growth) || !((d = feet.getSquaredDistance((Vec3i)who.getBlockPos())) < nearest)) continue;
                best = feet.toImmutable();
                nearest = d;
            }
        }
        return best;
    }

    private void look2(BoryaEntity who, Vec3d whereTo) {
        Gaze.eye3(who, whereTo);
        this.gaze = whereTo;
    }

    private void lookOnPrep(BoryaEntity who, Entity who2) {
        Gaze.eye3(who, who2);
        this.gaze = who2;
    }

    private void releaseGaze(BoryaEntity who) {
        if (this.gaze != null) {
            Gaze.release2(who, this.gaze);
            this.gaze = null;
        }
    }

    private void lookOnPrepApproach(BoryaEntity who, ServerPlayerEntity you) {
        if ((double)you.distanceTo((Entity)who) <= 32.0 && who.canSee((Entity)you) && Gaze.asideTo((MobEntity)who, new Vec3d(you.getX(), you.getEyeY(), you.getZ())) < 60.0) {
            this.lookOnPrep(who, (Entity)you);
        } else {
            this.releaseGaze(who);
        }
    }

    private void searchBeforehand(BoryaEntity who, ServerWorld world3, Request r2) {
        if (r2.help || this.tree == null || who.grove().giant(this.tree)) {
            return;
        }
        if (this.searching == null) {
            int remained = this.tree.remained(world3);
            if (remained > 3 || r2.chopped + remained >= r2.howMany || !r2.throwName.isEmpty() && !"топор".equals(r2.throwName)) {
                return;
            }
            BlockPos where = r2.far ? who.getBlockPos() : r2.fromWhere;
            this.searching = new Trees.Search(where, Wood.radiusSearching(who, r2));
        }
        if (!this.searching.ready()) {
            this.searching.step2(world3);
        }
    }

    private void climbedDown(BoryaEntity who, ServerWorld world3, Request r2) {
        if (r2.pillarTowardYou) {
            r2.pillarTowardYou = false;
            this.towardTopWith = -1L;
            if (!this.carryFirewood(who)) {
                McFriend.LOGGER.info("Боря: дрова — столб к тебе разобрал, всё");
                this.ready(who, r2, true);
                return;
            }
            McFriend.LOGGER.info("Боря: дрова — столб к тебе разобрал, брёвна при мне: {}", (who.home().home() != null ? "несу в сундук" : "ношу с собой"));
            r2.pastYouDat = true;
            this.inChestOrWithSelf(who, world3, r2);
            return;
        }
        if (Sleep.youLayDown(world3, who)) {
            r2.sleep = true;
            r2.step2 = Request.Step.GO;
            this.yields2 = true;
            return;
        }
        this.choppedWoodFar(who, world3, r2);
    }

    private Request.Step whereToCarry(BoryaEntity who, ServerWorld world3, Request r2) {
        ServerPlayerEntity you = Wood.whomDat(who, world3, r2);
        HomeMemory.Home home = who.home().home();
        if (r2.oneself) {
            return "дождь".equals(r2.throwName) && home != null && Math.hypot(home.x() - who.getX(), home.z() - who.getZ()) > 100.0 ? Request.Step.HID : Request.Step.CHEST;
        }
        if ("дождь".equals(r2.throwName)) {
            if (you != null && (double)you.distanceTo((Entity)who) <= 16.0) {
                return Request.Step.FROM_GIVE;
            }
            if (home != null && Math.hypot(home.x() - who.getX(), home.z() - who.getZ()) <= 100.0) {
                return you != null && BoryaBed.inHome(home, you.getBlockPos()) ? Request.Step.FROM_GIVE : Request.Step.CHEST;
            }
            return Request.Step.HID;
        }
        if (you != null && (r2.help || (double)you.distanceTo((Entity)who) <= 60.0)) {
            return Request.Step.FROM_GIVE;
        }
        return home != null ? Request.Step.CHEST : Request.Step.AT_MET;
    }

    private void fromGive(BoryaEntity who, ServerWorld world3, Request r2) {
        boolean up;
        ServerPlayerEntity you = Wood.whomDat(who, world3, r2);
        if (r2.step2 == Request.Step.FROM_GIVE && who.isTouchingWater() && !Tiredness.tired(who)) {
            who.swimmingTo(world3.getTime() + 40L);
        }
        if (this.throwIn >= 0L) {
            boolean picked;
            if (world3.getTime() - this.throwIn < 60L) {
                if (you != null) {
                    this.look2(who, new Vec3d(you.getX(), you.getEyeY(), you.getZ()));
                }
                return;
            }
            if (this.picksUpTo < 0L) {
                McFriend.LOGGER.info("Боря: дрова — брошено {}: {}", this.throwName3.size(), this.throwName3.stream().map(e -> String.valueOf(e.getStack()) + (String)(e.isAlive() ? " лежит у " + e.getBlockPos().toShortString() : " поднято")).toList());
            }
            this.throwName3.removeIf(e -> !e.isAlive());
            boolean bl = picked = this.picksUpTo >= 0L;
            if (!(this.throwName3.isEmpty() || picked && world3.getTime() >= this.picksUpTo)) {
                if (!picked) {
                    ArrayList<ItemEntity> lie = new ArrayList<ItemEntity>(this.throwName3);
                    who.wanted("обратно", lying -> lie.contains(lying), world3.getTime() + 600L);
                    this.picksUpTo = world3.getTime() + 200L;
                    this.fromGiveAgain = you != null && this.again < 2 && lie.stream().anyMatch(e -> Wood.fits(you, e.getStack()));
                    boolean bl2 = this.sackFull = you != null && lie.stream().noneMatch(e -> Wood.fits(you, e.getStack()));
                    if (this.upThrow && you != null) {
                        this.fromGiveAgain = false;
                        this.sackFull = false;
                        this.descent2(who, world3, r2, you);
                    } else if (this.fromGiveAgain) {
                        ++this.again;
                        if (this.youWhereThrow == null || you.getPos().distanceTo(this.youWhereThrow) < 3.0) {
                            Remark.say2(who, Lines.FIREWOOD_GIVING_AGAIN, this);
                        }
                        McFriend.LOGGER.info("Боря: дрова — не дотянулся до {} — подберу и отдам ещё раз", lie.size());
                    } else {
                        Remark.say2(who, Lines.FIREWOOD_NOT_LIFTS, this);
                        McFriend.LOGGER.info("Боря: дрова — ты не поднял {} — подберу", lie.size());
                    }
                }
                this.alongWillReach(who, this.throwName3.get(0).getBlockPos(), 0.6);
                return;
            }
            boolean again = this.fromGiveAgain;
            this.throwName3.clear();
            this.throwIn = -1L;
            this.picksUpTo = -1L;
            this.fromGiveAgain = false;
            this.upThrow = false;
            if (r2.waitDescentTo >= 0L) {
                return;
            }
            if (again) {
                return;
            }
            if (r2.pillarTowardYou && !r2.pillar2.isEmpty()) {
                this.sackFull = false;
                r2.step2 = Request.Step.DESCENT;
                return;
            }
            if (picked && this.sackFull && this.carryFirewood(who)) {
                if (r2.behindMe) {
                    who.flip("ходить за мной", true);
                    r2.behindMe = false;
                }
                this.sackFull = false;
                r2.step2 = Request.Step.PLACE;
                r2.waitTo = world3.getTime() + 200L;
                this.ended = true;
                McFriend.LOGGER.info("Боря: дрова — держу у себя, отдам, когда у тебя будет место");
                return;
            }
            this.ready(who, r2, !picked);
            return;
        }
        if (r2.step2 == Request.Step.PLACE && (you == null || (double)you.distanceTo((Entity)who) > 16.0 || !Wood.fitsWhatCarry(who, you))) {
            this.ended = true;
            return;
        }
        if (r2.step2 == Request.Step.AT_MET && (you == null || (double)you.distanceTo((Entity)who) > 60.0)) {
            this.ended = true;
            return;
        }
        if (r2.help && you != null && r2.step2 == Request.Step.FROM_GIVE && (double)you.distanceTo((Entity)who) > 60.0 && who.age % 20 == 0 && Teleport.alongNearest(who, (PlayerEntity)you)) {
            this.trip = -1;
            this.sentOff = null;
            r2.byRun = true;
        }
        if (you == null || !r2.help && (double)you.distanceTo((Entity)who) > 60.0 && r2.step2 == Request.Step.FROM_GIVE) {
            this.towardYouDatLower = null;
            if (r2.pillarTowardYou && !r2.pillar2.isEmpty()) {
                r2.step2 = Request.Step.DESCENT;
                return;
            }
            r2.pillarTowardYou = false;
            r2.step2 = who.home().home() != null ? Request.Step.CHEST : Request.Step.AT_MET;
            r2.waitDescentTo = -1L;
            return;
        }
        if (this.towardYouDatLower != null && !this.pillarTowardYou(who, world3, r2, you)) {
            return;
        }
        if (r2.waitDescentTo >= 0L) {
            if (world3.getTime() > r2.waitDescentTo) {
                r2.waitDescentTo = -1L;
                r2.step2 = who.home().home() != null ? Request.Step.CHEST : Request.Step.AT_MET;
                this.releaseGaze(who);
                McFriend.LOGGER.info("Боря: дрова — не спустился за минуту: {}", (r2.step2 == Request.Step.CHEST ? "несу в сундук" : "ношу с собой, отдам, когда до тебя можно будет дойти"));
                return;
            }
            this.lookOnPrep(who, (Entity)you);
            if (!this.alongWillReachTimeN(who, world3, you.getBlockPos(), 2.5)) {
                return;
            }
            r2.waitDescentTo = -1L;
        } else if (!this.alongWillReach(who, you.getBlockPos(), 2.5)) {
            this.lookOnPrepApproach(who, you);
            if (r2.waitDescent) {
                if (this.notAlongWillReach(who, world3, you)) {
                    this.nearbyWith = -1L;
                    r2.step2 = Request.Step.AT_MET;
                    r2.notEarly = world3.getTime() + 400L;
                    this.ended = true;
                    McFriend.LOGGER.info("Боря: дрова — до тебя не дойти, ношу с собой, попробую позже");
                }
                return;
            }
            if (!this.notAlongWillReach(who, world3, you)) {
                if (Math.hypot(you.getX() - who.getX(), you.getZ() - who.getZ()) > 5.0 && this.standsOnPrepPlace(who, world3, 40) && Wood.deadEnd(who)) {
                    this.towardYouDatOrChest(who, world3, r2, you);
                }
                return;
            }
            this.fromAfar = true;
        }
        this.nearbyWith = -1L;
        if (this.trip >= 0) {
            who.stop();
            this.trip = -1;
        }
        this.look2(who, new Vec3d(you.getX(), you.getEyeY(), you.getZ()));
        long now2 = world3.getTime();
        if (this.throwNotLater > 0L) {
            if (now2 < this.throwNotEarly || now2 < this.throwNotLater && who.bubble().say()) {
                return;
            }
            this.throwNotLater = 0L;
        } else if (who.bubble().say()) {
            return;
        }
        boolean bl = up = you.getY() - who.getY() > 1.0;
        if (up && this.carryFirewood(who) && !Toss.mayUp((LivingEntity)who, you.getPos())) {
            this.fromAfar = false;
            this.descent2(who, world3, r2, you);
            return;
        }
        if (!this.willSayGiving) {
            this.willSayGiving = true;
            Identifier what = this.whatSay(who, r2, up);
            this.fromAfar = false;
            if (what != null && Remark.say2(who, what, this)) {
                this.throwNotEarly = now2 + 20L;
                this.throwNotLater = now2 + 40L;
                return;
            }
        }
        List<ItemStack> own = Wood.deferredOwn(who, r2);
        int throwName = up ? this.throwUp(who, you) : this.throwYouDat(who, you);
        Wood.returnOwn(who, own);
        if (up && throwName == 0 && this.carryFirewood(who)) {
            this.descent2(who, world3, r2, you);
            return;
        }
        this.upThrow = up && throwName > 0;
        McFriend.LOGGER.info("Боря: дрова — отдал тебе {} шт. ({}/{}, {})", new Object[]{throwName, r2.chopped, r2.howMany, r2.throwName.isEmpty() ? "всё" : r2.throwName});
        if (throwName == 0) {
            if (r2.pillarTowardYou && !r2.pillar2.isEmpty()) {
                r2.step2 = Request.Step.DESCENT;
                return;
            }
            this.ready(who, r2, true);
            return;
        }
        this.throwIn = world3.getTime();
        this.youWhereThrow = you.getPos();
    }

    private Identifier whatSay(BoryaEntity who, Request r2, boolean youHigher) {
        if (r2.step2 == Request.Step.PLACE) {
            return Lines.FIREWOOD_PLACE_EXISTS;
        }
        if (r2.leave2) {
            r2.leave2 = false;
            return this.carryFirewood(who) ? Lines.FIREWOOD_YOU_LEAVE : (r2.chopped == 0 ? Lines.FIREWOOD_NOT_WILL_MANAGE : null);
        }
        if (r2.byRun && this.carryFirewood(who)) {
            r2.byRun = false;
            return Lines.FIREWOOD_YOU_BY_RUN;
        }
        if (r2.help && !this.carryFirewood(who)) {
            return null;
        }
        if ("топор".equals(r2.throwName)) {
            return Lines.FIREWOOD_AXE_BROKE;
        }
        if (this.fromAfar) {
            return youHigher ? Lines.FIREWOOD_THROW_FROM_BELOW : Lines.FIREWOOD_THROW_FROM_HERE;
        }
        if ("нет деревьев".equals(r2.throwName) && r2.chopped == 0) {
            return Lines.FIREWOOD_NOT_FOUND;
        }
        if (r2.step2 == Request.Step.AT_MET) {
            return Lines.FIREWOOD_AT_MET;
        }
        if (BEHIND_ME.equals(r2.throwName)) {
            return this.carryFirewood(who) ? Lines.FIREWOOD_HOLD : null;
        }
        if ("нет деревьев".equals(r2.throwName)) {
            return Lines.FIREWOOD_MORE_NO;
        }
        return switch (r2.throwName) {
            case "хватит", "не надо" -> Lines.FIREWOOD_GRIP;
            case "устал" -> {
                if (Tiredness.tired(who)) {
                    yield Lines.FIREWOOD_TIRED;
                }
                yield Lines.FIREWOOD_SLEPT_WELL;
            }
            case "дождь" -> Lines.FIREWOOD_RAIN_HOLD;
            case "укрытие" -> Lines.FIREWOOD_SHELTERED_HOLD;
            case "из сундука" -> Lines.FIREWOOD_FROM_CHEST;
            default -> r2.help ? Lines.FIREWOOD_HELP_HOLD : Lines.FIREWOOD_HOLD;
        };
    }

    private int throwUp(BoryaEntity who, ServerPlayerEntity you) {
        Inventory sack = who.bag();
        int all2 = 0;
        for (int i = 0; i < sack.size(); ++i) {
            ItemStack s = sack.getStack(i);
            if (s.isEmpty() || !Wood.fallenWithTree(s)) continue;
            ItemEntity e = Toss.up((LivingEntity)who, s, you.getPos());
            if (e == null) break;
            sack.setStack(i, ItemStack.EMPTY);
            all2 += s.getCount();
            this.throwName3.add(e);
        }
        return all2;
    }

    private void descent2(BoryaEntity who, ServerWorld world3, Request r2, ServerPlayerEntity you) {
        r2.waitDescent = true;
        r2.waitDescentTo = world3.getTime() + 1200L;
        this.willReachIn = world3.getTime() + 40L;
        this.lookOnPrep(who, (Entity)you);
        Remark.say2(who, Lines.FIREWOOD_DESCENT, this);
        McFriend.LOGGER.info("Боря: дрова — тебе наверх не докинуть: «спускайся», жду минуту");
    }

    private boolean alongWillReachTimeN(BoryaEntity who, ServerWorld world3, BlockPos whereTo, double nearest) {
        boolean go2;
        double dz;
        double dx = who.getX() - ((double)whereTo.getX() + 0.5);
        if (Math.hypot(dx, dz = who.getZ() - ((double)whereTo.getZ() + 0.5)) <= nearest && Math.abs(who.getY() - (double)whereTo.getY()) < 2.5) {
            return true;
        }
        boolean bl = go2 = this.trip >= 0 && who.trip() == this.trip;
        if (!go2 && world3.getTime() >= this.willReachIn) {
            this.willReachIn = world3.getTime() + 40L;
            this.sentOff2(who, whereTo);
        }
        return false;
    }

    private boolean notAlongWillReach(BoryaEntity who, ServerWorld world3, ServerPlayerEntity you) {
        double far = Math.hypot(you.getX() - who.getX(), you.getZ() - who.getZ());
        if (far > 5.0 || !who.isOnGround() || who.water().crumples() || !"НЕТ".equals(who.water().onPrepShore())) {
            this.nearbyWith = -1L;
            return false;
        }
        if (this.nearbyWith < 0L) {
            this.nearbyWith = world3.getTime();
        }
        long nearby = world3.getTime() - this.nearbyWith;
        boolean stands = this.standsOnPrepPlace(who, world3, 20);
        if (nearby < 20L || !stands && nearby < 100L) {
            return false;
        }
        McFriend.LOGGER.info("Боря: дрова — ближе к тебе не подойти, бросаю отсюда ({} бл)", String.format("%.1f", far));
        return true;
    }

    private boolean standsOnPrepPlace(BoryaEntity who, ServerWorld world3, int tick2) {
        long now2 = world3.getTime();
        boolean inARow = this.standsTick == now2 - 1L;
        this.standsTick = now2;
        if (who.water().crumples() || !inARow || !who.isOnGround() || this.standsWhere == null || who.getPos().distanceTo(this.standsWhere) > 0.5) {
            this.standsWith = now2;
            this.standsWhere = who.getPos();
            return false;
        }
        return now2 - this.standsWith >= (long)tick2;
    }

    private static boolean deadEnd(BoryaEntity who) {
        return true;
    }

    private void towardYouDatOrChest(BoryaEntity who, ServerWorld world3, Request r2, ServerPlayerEntity you) {
        this.standsTick = -1L;
        if (r2.pastYouDat) {
            McFriend.LOGGER.info("Боря: дрова — до тебя всё ещё не дойти: ношу с собой, попробую позже");
            this.carryItWithSelf(world3, r2);
            return;
        }
        if (r2.pillarTowardYou) {
            this.notLeftPlacePillar(who, world3, r2, "с крыши к тебе не дойти");
            return;
        }
        BlockPos lower = Wood.placeForPillar(world3, who, you);
        int height = lower == null ? 0 : you.getBlockPos().getY() - lower.getY();
        int block = Wood.howManyNotLog(who);
        if (lower != null && block >= height) {
            McFriend.LOGGER.info("Боря: дрова — до тебя не дойти ({} бл): ставлю столб к тебе у {}, высота {}, блоков {}", new Object[]{Math.round(you.distanceTo((Entity)who)), lower.toShortString(), height, block});
            r2.pillarTowardYou = true;
            this.towardYouDatLower = lower;
            this.towardYouDatTop = you.getBlockPos().getY();
            return;
        }
        McFriend.LOGGER.info("Боря: дрова — до тебя не дойти ({} бл), столб не поставить ({}): {}", new Object[]{Math.round(you.distanceTo((Entity)who)), lower == null ? "негде" : "блоков " + block + " из " + height, who.home().home() != null ? "несу в сундук" : "ношу с собой"});
        r2.pastYouDat = true;
        this.inChestOrWithSelf(who, world3, r2);
    }

    private boolean pillarTowardYou(BoryaEntity who, ServerWorld world3, Request r2, ServerPlayerEntity you) {
        if (you.getBlockPos().getY() < this.towardYouDatTop) {
            McFriend.LOGGER.info("Боря: дрова — ты спустился: столб к тебе не нужен");
            this.towardYouDatLower = null;
            if (r2.pillar2.isEmpty()) {
                r2.pillarTowardYou = false;
            } else {
                r2.step2 = Request.Step.DESCENT;
            }
            return false;
        }
        if (this.jumpWith != null) {
            this.jump(who, world3, r2);
            return false;
        }
        BlockPos feet = who.getBlockPos();
        boolean onPrepPillar2 = r2.pillar2.contains(feet.down());
        if (onPrepPillar2 && feet.getY() >= this.towardYouDatTop) {
            McFriend.LOGGER.info("Боря: дрова — столб к тебе: поднялся ({} бл), иду к тебе", r2.pillar2.size());
            this.towardYouDatLower = null;
            this.standsTick = -1L;
            return true;
        }
        if (!(onPrepPillar2 || feet.getX() == this.towardYouDatLower.getX() && feet.getZ() == this.towardYouDatLower.getZ())) {
            if (this.standsOnPrepPlace(who, world3, 80) && Wood.deadEnd(who)) {
                this.notLeftPlacePillar(who, world3, r2, "до подножия не дойти");
                return false;
            }
            this.alongWillReach(who, this.towardYouDatLower, 0.3);
            return false;
        }
        who.stop();
        this.trip = -1;
        if (!this.beganJump(who, world3, r2)) {
            this.notLeftPlacePillar(who, world3, r2, Wood.thanPlaces(who, false).isEmpty() ? "блоки кончились" : "выше не подняться");
        }
        return false;
    }

    private void notLeftPlacePillar(BoryaEntity who, ServerWorld world3, Request r2, String whySo) {
        McFriend.LOGGER.info("Боря: дрова — столб к тебе не вышел ({}): {}", whySo, (r2.pillar2.isEmpty() ? (who.home().home() != null ? "несу в сундук" : "ношу с собой") : "разбираю"));
        this.towardYouDatLower = null;
        r2.pastYouDat = true;
        if (!r2.pillar2.isEmpty()) {
            r2.step2 = Request.Step.DESCENT;
            return;
        }
        r2.pillarTowardYou = false;
        this.inChestOrWithSelf(who, world3, r2);
    }

    private void inChestOrWithSelf(BoryaEntity who, ServerWorld world3, Request r2) {
        if (who.home().home() != null) {
            r2.step2 = Request.Step.CHEST;
            return;
        }
        this.carryItWithSelf(world3, r2);
    }

    private void carryItWithSelf(ServerWorld world3, Request r2) {
        r2.step2 = Request.Step.AT_MET;
        r2.notEarly = world3.getTime() + 400L;
        this.ended = true;
    }

    static BlockPos placeForPillar(ServerWorld world3, BoryaEntity who, ServerPlayerEntity you) {
        BlockPos b = who.getBlockPos();
        int top = you.getBlockPos().getY();
        BlockPos best = null;
        double cheaper = Double.MAX_VALUE;
        for (int dx = -6; dx <= 6; ++dx) {
            block1: for (int dz = -6; dz <= 6; ++dz) {
                for (int dy = 2; dy >= -2; --dy) {
                    double price;
                    BlockPos lower = b.add(dx, dy, dz);
                    if (!Wood.gettingUp(world3, lower)) continue;
                    int height = top - lower.getY();
                    if (height < 1 || height > 16 || !Wood.empty(world3, lower, top + 1) || !Wood.existsRoof(world3, new BlockPos(lower.getX(), top, lower.getZ())) || !((price = (double)height * 2.0 + Math.hypot(dx, dz) + 0.5 * Math.hypot(you.getX() - (double)lower.getX() - 0.5, you.getZ() - (double)lower.getZ() - 0.5)) < cheaper)) continue block1;
                    cheaper = price;
                    best = lower.toImmutable();
                    continue block1;
                }
            }
        }
        return best;
    }

    private static boolean gettingUp(ServerWorld world3, BlockPos feet) {
        BlockPos under = feet.down();
        return world3.getBlockState(under).isSideSolidFullSquare((BlockView)world3, under, Direction.UP) && Wood.passageWay(world3, feet) && Wood.passageWay(world3, feet.up());
    }

    private static boolean passageWay(ServerWorld world3, BlockPos p) {
        BlockState s = world3.getBlockState(p);
        return s.getCollisionShape((BlockView)world3, p).isEmpty() && s.getFluidState().isEmpty();
    }

    private static boolean empty(ServerWorld world3, BlockPos lower, int toY) {
        for (int y = lower.getY(); y <= toY; ++y) {
            if (Wood.passageWay(world3, new BlockPos(lower.getX(), y, lower.getZ()))) continue;
            return false;
        }
        return true;
    }

    private static boolean existsRoof(ServerWorld world3, BlockPos top) {
        for (Direction toward : Direction.Type.HORIZONTAL) {
            if (!Wood.gettingUp(world3, top.offset(toward))) continue;
            return true;
        }
        return false;
    }

    private boolean carryFirewood(BoryaEntity who) {
        return Wood.carryYour(who, who.firewood()) > 0;
    }

    private static boolean fitsWhatCarry(BoryaEntity who, ServerPlayerEntity you) {
        if (Wood.carryYour(who, who.firewood()) <= 0) {
            return false;
        }
        for (int i = 0; i < who.bag().size(); ++i) {
            ItemStack s = who.bag().getStack(i);
            if (s.isEmpty() || !Wood.fallenWithTree(s) || !Wood.fits(you, s)) continue;
            return true;
        }
        return false;
    }

    private static boolean fits(ServerPlayerEntity you, ItemStack s) {
        return you.inventory.getEmptySlot() >= 0 || you.inventory.getOccupiedSlotWithRoomForStack(s) >= 0;
    }

    private int throwYouDat(BoryaEntity who, ServerPlayerEntity you) {
        Inventory sack = who.bag();
        int all2 = 0;
        for (int i = 0; i < sack.size(); ++i) {
            ItemStack s = sack.getStack(i);
            if (s.isEmpty() || !Wood.fallenWithTree(s)) continue;
            ItemStack inHand = s.copy();
            sack.setStack(i, ItemStack.EMPTY);
            all2 += inHand.getCount();
            ItemEntity e = Toss.underFeet((LivingEntity)who, inHand, you.getPos());
            if (e == null) continue;
            this.throwName3.add(e);
        }
        return all2;
    }

    private void ready(BoryaEntity who, Request r2, boolean clean) {
        if (r2.behindMe) {
            who.flip("ходить за мной", true);
        }
        who.firewood(null);
        this.ended = true;
        McFriend.LOGGER.info("Боря: дрова — просьба кончилась{}", (clean ? "" : " (не всё ты поднял)"));
    }

    private boolean steppedToHome(BoryaEntity who, ServerWorld world3, HomeMemory.Home home) {
        double offFromHome2 = Math.hypot(who.getX() - home.x(), who.getZ() - home.z());
        if (offFromHome2 <= 4.0 || BoryaBed.inHome(home, who.getBlockPos())) {
            this.homeTripWire = -1;
            return true;
        }
        if (this.homeTripWire >= 0 && who.trip() == this.homeTripWire) {
            return false;
        }
        if (this.homeTripWire >= 0 && offFromHome2 <= 16.0) {
            this.homeTripWire = -1;
            return true;
        }
        if (world3.getTime() >= this.homeNotEarly) {
            ++this.homeSentOff;
            this.homeNotEarly = world3.getTime() + 40L;
            this.homeTripWire = this.sentOff2(who, new BlockPos((double)home.x(), (double)home.lower(), (double)home.z())) ? who.trip() : -1;
        }
        return false;
    }

    private void inChest(BoryaEntity who, ServerWorld world3, Request r2) {
        HomeMemory.Home home = who.home().home();
        if (r2.oneself) {
            this.homeOneself(who, world3, r2);
            return;
        }
        if (home == null) {
            r2.step2 = Request.Step.AT_MET;
            return;
        }
        ServerPlayerEntity you = Wood.whomDat(who, world3, r2);
        if (!(r2.pastYouDat || "дождь".equals(r2.throwName) || this.chestWhereTo != null && this.chestStep != 0 || you == null || !((double)you.distanceTo((Entity)who) <= 60.0))) {
            McFriend.LOGGER.info("Боря: дрова — нёс в сундук, а ты в {} бл: несу тебе", Math.round(you.distanceTo((Entity)who)));
            this.chestWhereTo = null;
            r2.step2 = Request.Step.FROM_GIVE;
            return;
        }
        if (!r2.pastYouDat && you != null && BoryaBed.inHome(home, you.getBlockPos()) && (double)you.distanceTo((Entity)who) <= 60.0) {
            r2.step2 = Request.Step.FROM_GIVE;
            return;
        }
        if (this.chestWhereTo == null) {
            if (this.homeNowhere) {
                if (this.homeSentOff > 5) {
                    McFriend.LOGGER.info("Боря: дрова — домой не дойти: ношу с собой");
                    this.homeNowhere = false;
                    this.homeSentOff = 0;
                    r2.step2 = Request.Step.AT_MET;
                    return;
                }
                if (!this.steppedToHome(who, world3, home)) {
                    return;
                }
                this.homeNowhere = false;
                this.homeSentOff = 0;
            }
            this.chestWhereTo = Wood.chestInHome(world3, home, who);
            if (this.chestWhereTo == null) {
                if (!this.steppedToHome(who, world3, home)) {
                    this.homeNowhere = true;
                    McFriend.LOGGER.info("Боря: дрова — в доме нет сундука с местом: несу домой, там решу");
                    return;
                }
                McFriend.LOGGER.info("Боря: дрова — дома, сундука с местом нет, тебя нет: ношу с собой, жду у дома");
                r2.step2 = Request.Step.AT_MET;
                return;
            }
            this.chestStep = 0;
        }
        if (this.chestStep == 0) {
            if (!this.alongWillReach(who, this.chestWhereTo, 1.8)) {
                if (this.standsOnPrepPlace(who, world3, 80) && Wood.deadEnd(who)) {
                    McFriend.LOGGER.info("Боря: дрова — до сундука у {} не дойти: ношу с собой", this.chestWhereTo.toShortString());
                    this.chestWhereTo = null;
                    this.carryItWithSelf(world3, r2);
                }
                return;
            }
            who.stop();
            this.look2(who, Vec3d.ofCenter((Vec3i)this.chestWhereTo));
            net.donila.friend.box.Box.open((World)world3, this.chestWhereTo);
            this.chestStep = 1;
            this.pauseTo = world3.getTime() + 10L;
            return;
        }
        if (this.chestStep == 1) {
            int log;
            Inventory boxN = net.donila.friend.box.Box.at((World)world3, this.chestWhereTo);
            List<ItemStack> own = Wood.deferredOwn(who, r2);
            int n = log = boxN == null ? 0 : net.donila.friend.box.Box.move(who.bag(), boxN, s -> s.getItem().isIn(ItemTags.LOGS), Integer.MAX_VALUE);
            if (boxN != null) {
                net.donila.friend.box.Box.move(who.bag(), boxN, Wood::fallenWithTree, Integer.MAX_VALUE);
            }
            Wood.returnOwn(who, own);
            who.swingHand(Hand.MAIN_HAND);
            r2.chest = this.chestWhereTo;
            r2.inChest += log;
            this.chestStep = 2;
            this.pauseTo = world3.getTime() + 10L;
            McFriend.LOGGER.info("Боря: дрова — положил в сундук {} брёвен у {}", log, this.chestWhereTo.toShortString());
            return;
        }
        net.donila.friend.box.Box.close((World)world3, this.chestWhereTo);
        this.chestWhereTo = null;
        if (r2.behindMe) {
            who.flip("ходить за мной", true);
            r2.behindMe = false;
        }
        r2.step2 = r2.inChest > 0 ? Request.Step.REPORT : Request.Step.AT_MET;
        r2.question = "";
        this.ended = true;
    }

    static BlockPos chestInHome(ServerWorld world3, HomeMemory.Home home, BoryaEntity who) {
        BlockPos best2 = null;
        double nearest = Double.MAX_VALUE;
        int cx = (int)Math.floor(home.x());
        int cz = (int)Math.floor(home.z());
        int saw = 0;
        int out = 0;
        for (BlockPos p : BlockPos.iterate((int)(cx - 24), (int)(home.lower() - 1), (int)(cz - 24), (int)(cx + 24), (int)(home.top() + 1), (int)(cz + 24))) {
            double d;
            BlockState s = world3.getBlockState(p);
            if (!(s.getBlock() instanceof ChestBlock) || net.donila.friend.box.Box.trapped((World)world3, p)) continue;
            ++saw;
            if (!BoryaBed.inHome(home, p)) {
                ++out;
                continue;
            }
            Inventory boxN = net.donila.friend.box.Box.at((World)world3, p);
            if (boxN == null || !Wood.existsPlace(boxN, who.bag()) || !((d = p.getSquaredDistance((Vec3i)who.getBlockPos())) < nearest)) continue;
            best2 = p.toImmutable();
            nearest = d;
        }
        if (best2 == null) {
            McFriend.LOGGER.info("Боря: дрова — сундуков у дома {}, вне дома {}; дом {}–{} по высоте, середина {}, {}", new Object[]{saw, out, home.lower(), home.top(), String.format("%.1f", home.x()), String.format("%.1f", home.z())});
        }
        return best2;
    }

    static boolean existsPlace(Inventory boxN, Inventory sack) {
        for (int j = 0; j < sack.size(); ++j) {
            ItemStack log = sack.getStack(j);
            if (log.isEmpty() || !log.getItem().isIn(ItemTags.LOGS)) continue;
            for (int i = 0; i < boxN.size(); ++i) {
                ItemStack s = boxN.getStack(i);
                if (!s.isEmpty() && (!ItemStack.areEqual((ItemStack)s, (ItemStack)log) || s.getCount() >= s.getMaxCount())) continue;
                return true;
            }
        }
        return false;
    }

    private void report(BoryaEntity who, ServerWorld world3, Request r2) {
        ServerPlayerEntity you = Wood.whomDat(who, world3, r2);
        if (you == null) {
            this.ended = true;
            return;
        }
        if ("отдай".equals(r2.answer)) {
            this.fromChest(who, world3, r2);
            return;
        }
        if ("пусть".equals(r2.answer)) {
            if (this.glanceIn == 2 && r2.chest != null) {
                net.donila.friend.box.Box.close((World)world3, r2.chest);
            }
            McFriend.LOGGER.info("Боря: дрова — пусть лежит в сундуке");
            who.firewood(null);
            this.ended = true;
            return;
        }
        if (!"сундук".equals(r2.question)) {
            if ((double)you.distanceTo((Entity)who) > 60.0) {
                this.ended = true;
                return;
            }
            if (!this.alongWillReach(who, you.getBlockPos(), 3.5)) {
                if (this.standsOnPrepPlace(who, world3, 40) && Wood.deadEnd(who)) {
                    McFriend.LOGGER.info("Боря: дрова — сказать про сундук: до тебя не дойти, скажу позже");
                    r2.notEarly = world3.getTime() + 400L;
                    this.ended = true;
                }
                return;
            }
            if (!this.sawYouDat(who, (PlayerEntity)you)) {
                return;
            }
            who.stop();
            this.lyingAtQuestion = Wood.logIntoChest(world3, r2);
            r2.question = "сундук";
            r2.waitTo = world3.getTime() + 1200L;
            Remark.say2(who, Lines.FIREWOOD_IN_CHEST, this);
            return;
        }
        if (this.glanceIn != 0) {
            this.glanceIn(who, world3, r2, you);
            return;
        }
        this.look2(who, new Vec3d(you.getX(), you.getEyeY(), you.getZ()));
        if (world3.getTime() % 10L == 0L && this.youTake(world3, r2, you)) {
            McFriend.LOGGER.info("Боря: дрова — ты брал из сундука, пока я спрашивал: загляну");
            this.releaseGaze(who);
            this.glanceIn = 1;
            return;
        }
        if (world3.getTime() > r2.waitTo) {
            who.firewood(null);
            this.ended = true;
        }
    }

    private static int logIntoChest(ServerWorld world3, Request r2) {
        Inventory boxN;
        Inventory inventory = boxN = r2.chest == null ? null : net.donila.friend.box.Box.at((World)world3, r2.chest);
        if (boxN == null) {
            return -1;
        }
        int all2 = 0;
        for (int i = 0; i < boxN.size(); ++i) {
            if (!boxN.getStack(i).getItem().isIn(ItemTags.LOGS)) continue;
            all2 += boxN.getStack(i).getCount();
        }
        return all2;
    }

    private boolean youTake(ServerWorld world3, Request r2, ServerPlayerEntity you) {
        if (r2.chest == null || this.lyingAtQuestion < 0 || you.squaredDistanceTo(Vec3d.ofCenter((Vec3i)r2.chest)) > 25.0) {
            return false;
        }
        int now2 = Wood.logIntoChest(world3, r2);
        return now2 >= 0 && now2 < this.lyingAtQuestion;
    }

    private void glanceIn(BoryaEntity who, ServerWorld world3, Request r2, ServerPlayerEntity you) {
        switch (this.glanceIn) {
            case 1: {
                if (r2.chest == null || net.donila.friend.box.Box.at((World)world3, r2.chest) == null) {
                    this.glanceIn = 0;
                    return;
                }
                if (!this.alongWillReach(who, r2.chest, 1.8)) {
                    return;
                }
                who.stop();
                net.donila.friend.box.Box.open((World)world3, r2.chest);
                this.look2(who, Vec3d.ofCenter((Vec3i)r2.chest));
                this.glanceIn = 2;
                this.pauseTo = world3.getTime() + 10L;
                break;
            }
            case 2: {
                net.donila.friend.box.Box.close((World)world3, r2.chest);
                int remained = Wood.logIntoChest(world3, r2);
                if (remained == 0) {
                    McFriend.LOGGER.info("Боря: дрова — заглянул в сундук: пусто, ты уже забрал");
                    this.glanceIn = 3;
                    return;
                }
                McFriend.LOGGER.info("Боря: дрова — заглянул в сундук: осталось {}", remained);
                r2.inChest = Math.min(r2.inChest, Math.max(remained, 0));
                this.lyingAtQuestion = remained;
                this.glanceIn = 0;
                break;
            }
            case 3: {
                this.emptyTowardYou(who, world3, you);
                break;
            }
            default: {
                this.glanceIn = 0;
            }
        }
    }

    private void emptyTowardYou(BoryaEntity who, ServerWorld world3, ServerPlayerEntity you) {
        long now2 = world3.getTime();
        if (this.emptyGoWith < 0L) {
            this.emptyGoWith = now2;
        }
        if (you != null && (double)you.distanceTo((Entity)who) > 3.5 && now2 - this.emptyGoWith < 400L && !this.alongWillReach(who, you.getBlockPos(), 3.5)) {
            return;
        }
        who.stop();
        if (you != null) {
            this.look2(who, new Vec3d(you.getX(), you.getEyeY(), you.getZ()));
        }
        McFriend.LOGGER.info("Боря: дрова — сундук пуст, сказал тебе");
        Remark.say2(who, Lines.FIREWOOD_YOU_TOOK_AWAY, this);
        who.firewood(null);
        this.ended = true;
        this.emptyGoWith = -1L;
        this.glanceIn = 0;
    }

    private void fromChest(BoryaEntity who, ServerWorld world3, Request r2) {
        if (this.chestStep == 13) {
            this.emptyTowardYou(who, world3, Wood.whomDat(who, world3, r2));
            if (this.ended) {
                this.chestStep = 0;
            }
            return;
        }
        if (r2.chest == null) {
            r2.step2 = Request.Step.FROM_GIVE;
            return;
        }
        if (this.chestStep < 10) {
            this.chestStep = 10;
            this.releaseGaze(who);
        }
        if (this.chestStep == 10) {
            if (!this.alongWillReach(who, r2.chest, 1.8)) {
                return;
            }
            who.stop();
            net.donila.friend.box.Box.open((World)world3, r2.chest);
            this.look2(who, Vec3d.ofCenter((Vec3i)r2.chest));
            this.chestStep = 11;
            this.pauseTo = world3.getTime() + 10L;
            return;
        }
        if (this.chestStep == 11) {
            Inventory boxN = net.donila.friend.box.Box.at((World)world3, r2.chest);
            int take = boxN == null ? 0 : net.donila.friend.box.Box.move(boxN, who.bag(), s -> s.getItem().isIn(ItemTags.LOGS), r2.inChest);
            who.swingHand(Hand.MAIN_HAND);
            McFriend.LOGGER.info("Боря: дрова — взял из сундука {} брёвен", take);
            if (take == 0) {
                net.donila.friend.box.Box.close((World)world3, r2.chest);
                this.chestStep = 13;
                this.emptyGoWith = -1L;
                McFriend.LOGGER.info("Боря: дрова — пришёл к сундуку, а там пусто: иду сказать тебе");
                return;
            }
            this.chestStep = 12;
            this.pauseTo = world3.getTime() + 10L;
            return;
        }
        net.donila.friend.box.Box.close((World)world3, r2.chest);
        r2.chest = null;
        r2.inChest = 0;
        r2.answer = "";
        r2.question = "";
        r2.throwName = "из сундука";
        r2.step2 = Request.Step.FROM_GIVE;
        this.chestStep = 0;
    }

    private void hid(BoryaEntity who, ServerWorld world3, Request r2) {
        ServerPlayerEntity you = Wood.whomDat(who, world3, r2);
        if (you != null && (double)you.distanceTo((Entity)who) <= 6.0) {
            r2.throwName = "укрытие";
            r2.step2 = Request.Step.FROM_GIVE;
            return;
        }
        if (!Wood.rain(world3, who) && !world3.isRaining()) {
            r2.throwName = "дождь";
            r2.step2 = this.whereToCarry(who, world3, r2) == Request.Step.HID ? Request.Step.FROM_GIVE : this.whereToCarry(who, world3, r2);
            this.sheltered2 = null;
            return;
        }
        if (this.sheltered2 == null) {
            this.sheltered2 = Wood.whereDry(world3, who);
            if (this.sheltered2 == null) {
                return;
            }
            Remark.say2(who, Lines.FIREWOOD_HID, this);
        }
        this.alongWillReach(who, this.sheltered2, 0.8);
    }

    static BlockPos whereDry(ServerWorld world3, BoryaEntity who) {
        BlockPos best2 = null;
        double nearest = Double.MAX_VALUE;
        int growth = (int)Math.ceil(who.getHeight());
        for (BlockPos p : BlockPos.iterate((BlockPos)who.getBlockPos().add(-12, -3, -12), (BlockPos)who.getBlockPos().add(12, 3, 12))) {
            double d;
            if (world3.hasRain(p.up(growth)) || world3.isSkyVisible(p.up(growth)) || !Wood.mayStands(world3, p, growth) || !((d = p.getSquaredDistance((Vec3i)who.getBlockPos())) < nearest)) continue;
            best2 = p.toImmutable();
            nearest = d;
        }
        return best2;
    }

    private boolean sawYouDat(BoryaEntity who, PlayerEntity you) {
        if (Sights.sawYouDat((Entity)who, (Entity)you)) {
            return true;
        }
        BlockPos fromWhere = Sights.fromWhereSaw(who, (Entity)you);
        if (fromWhere != null) {
            this.alongWillReach(who, fromWhere, 1.0);
        }
        return false;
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
            this.sentOff2(who, whereTo);
        }
        return false;
    }

    private boolean sentOff2(BoryaEntity who, BlockPos whereTo) {
        who.swimming(true);
        who.hurry(true);
        if (!who.WalkTo(whereTo)) {
            return false;
        }
        this.trip = who.trip();
        this.sentOff = whereTo.toImmutable();
        return true;
    }

    static ServerPlayerEntity player(ServerWorld world3, Request r2) {
        ServerPlayerEntity p;
        PlayerEntity playerEntity;
        return r2.whose != null && (playerEntity = world3.getPlayerByUuid(r2.whose)) instanceof ServerPlayerEntity && (p = (ServerPlayerEntity)playerEntity).isAlive() ? p : null;
    }

    private static ServerPlayerEntity whomDat(BoryaEntity who, ServerWorld world3, Request r2) {
        return who.mine().youUnreachable() ? null : Wood.player(world3, r2);
    }
}

