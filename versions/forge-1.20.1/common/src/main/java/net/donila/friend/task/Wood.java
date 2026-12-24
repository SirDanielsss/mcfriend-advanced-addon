package net.donila.friend.task;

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
import net.donila.friend.box.Box;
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
import net.donila.friend.wood.Axes;
import net.donila.friend.wood.Chops;
import net.donila.friend.wood.Request;
import net.donila.friend.wood.Trees;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class Wood implements Task {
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
    private Vec3 stepOffFrom;
    private Vec3 stepWhereTo;
    private int stepTick;
    private int stepTick2;
    private final List<ItemEntity> throwName3 = new ArrayList<>();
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
    private static final Vec3[] PAST = new Vec3[]{
        new Vec3(0.35, 0.0, 0.0),
        new Vec3(-0.35, 0.0, 0.0),
        new Vec3(0.0, 0.0, 0.35),
        new Vec3(0.0, 0.0, -0.35),
        new Vec3(0.0, 0.35, 0.0),
        new Vec3(0.0, -0.35, 0.0)
    };
    private final Set<BlockPos> cannotReach2 = new HashSet<>();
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
    private final List<BlockPos> yourLog = new ArrayList<>();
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
    private Vec3 youWhereThrow;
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
    private Vec3 standsWhere;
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
        } else {
            return r2 == null || !r2.oneself && (r2.youDat < 0 || !axeInDoes(r2.step2)) ? "добыть дерево" : "рубит себе дерево";
        }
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
            case AXE -> r2.askedAxe ? "ждёт топор" : "идёт просить топор";
            case SEARCH -> r2.far ? "ищет лес" : "ищет дерево";
            case ASKED_QUESTION -> "спрашивает про твоё дерево";
            case GO -> "идёт к дереву";
            case CHOPPED_WOOD -> (r2.help ? "помогает, " + r2.chopped : "рубит " + r2.chopped + "/" + r2.howMany)
                + (r2.pillar2.isEmpty() ? "" : ", на столбе " + r2.pillar2.size());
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
        Request r2 = who.firewood();
        if (!(who.level() instanceof ServerLevel world3 && !who.isSleeping() && !who.inFaint())) {
            return false;
        } else {
            if (r2 == null) {
                return help(who, world3);
            }

            if (Tiredness.rested(who)) {
                return false;
            }

            if (r2.go2()) {
                return !Sleep.youLayDown(world3, who) || onPrepHeight(r2);
            }

            ServerPlayer you = whomDat(who, world3, r2);
            return r2.step2 == Request.Step.PLACE
                ? you != null && you.distanceTo(who) <= 16.0 && world3.getGameTime() >= r2.waitTo && fitsWhatCarry(who, you)
                : you != null && you.distanceTo(who) <= 60.0 && world3.getGameTime() >= r2.notEarly;
        }
    }

    static boolean givingNow(BoryaEntity who) {
        Request r2 = who.firewood();
        if (r2 != null && !r2.go2() && who.level() instanceof ServerLevel world3 && !who.isSleeping() && !who.inFaint() && !Tiredness.rested(who)) {
            ServerPlayer you = whomDat(who, world3, r2);
            return r2.step2 == Request.Step.PLACE
                ? you != null && you.distanceTo(who) <= 16.0 && world3.getGameTime() >= r2.waitTo && fitsWhatCarry(who, you)
                : r2.step2 == Request.Step.AT_MET && you != null && you.distanceTo(who) <= 60.0 && world3.getGameTime() >= r2.notEarly;
        } else {
            return false;
        }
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

        if (r2 != null && (r2.step2 == Request.Step.GO || r2.step2 == Request.Step.CHOPPED_WOOD) && !onPrepHeight(r2)) {
            r2.step2 = Request.Step.GO;
        }

        McFriend.LOGGER.info("Боря: дрова — {} ({}/{})", new Object[]{r2 == null ? "?" : r2.step2, r2 == null ? 0 : r2.chopped, r2 == null ? 0 : r2.howMany});
    }

    @Override
    public void end(BoryaEntity who) {
        if (who.level() instanceof ServerLevel world3 && this.choppedWood2 != null) {
            world3.destroyBlockProgress(who.getId(), this.choppedWood2, -1);
        }

        if (who.level() instanceof ServerLevel world22) {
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
        byTakeAxe(who);
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended || this.yields2 || who.firewood() == null;
    }

    @Override
    public boolean hold2(BoryaEntity who) {
        Request r2 = who.firewood();
        if (r2 != null && onPrepHeight(r2)) {
            BlockPos under = who.blockPosition().below();
            boolean onPrepPillar2 = this.jumpWith != null || r2.pillar2.contains(under) || r2.bridge.contains(under);
            return onPrepPillar2 && (this.jumpWith != null || tookOut2(who) == null);
        } else {
            return false;
        }
    }

    static Mob tookOut2(BoryaEntity who) {
        Enemies enemy = who.enemy();
        Mob creeper = enemy.hisses(who, 8.0);
        if (creeper != null) {
            return creeper;
        }

        Mob arrow2 = enemy.arrow2(who);
        if (arrow2 != null) {
            return arrow2;
        }

        Mob m = enemy.aim(who);
        if (m == null) {
            return null;
        }

        double alongGround = Math.hypot(who.getX() - m.getX(), who.getZ() - m.getZ());
        if (m instanceof Spider && alongGround <= 4.0) {
            return m;
        }

        double growth = m.getBbHeight() > 0.0F ? m.getBbHeight() : 2.0;
        return !(who.getY() - m.getY() >= growth) && !(alongGround > 3.0) ? m : null;
    }

    @Override
    public void tick(BoryaEntity who) {
        Request r2 = who.firewood();
        if (r2 != null && who.level() instanceof ServerLevel world3) {
            this.requestWord = r2;
            if (who.tickCount >= 200 || (r2.oneself ? !world3.players().isEmpty() : player(world3, r2) != null)) {
                this.picksUp(who, r2);
                if (!this.step(who)) {
                    if (this.hold2(who) && this.jumpWith == null) {
                        Mob down = who.enemy().aim(who);
                        if (down != null) {
                            if (!this.sid) {
                                this.sid = true;
                                McFriend.LOGGER.info("Боря: на столбе, внизу {} — сижу", down.getType().getDescription().getString());
                                Remark.say2(who, Lines.FIGHT_ON_PREP_PILLAR, this, Enemies.aboutIt(down));
                            }

                            Gaze.eye3(who, down);
                            return;
                        }

                        if (this.sid) {
                            this.sid = false;
                            who.eyes().release2();
                        }
                    }

                    if (world3.getGameTime() >= this.pauseTo) {
                        if (r2.go2()) {
                            this.throwName2(who, world3, r2);
                            if (this.yields2) {
                                return;
                            }
                        }

                        if (!r2.oneself && r2.youDat < 0 && !r2.shiftN || !this.oneself(who, world3, r2)) {
                            this.goSay(who, r2);
                            if (r2.step2 != Request.Step.CRAFT && (this.workshop != null || this.ownCraftingTable != null)) {
                                this.throwCraft(who, world3);
                            }

                            if (r2.step2 != this.gazeStep) {
                                this.releaseGaze(who);
                                this.gazeStep = r2.step2;
                            }

                            if (!axeInDoes(r2.step2)) {
                                byTakeAxe(who);
                            }

                            switch (r2.step2) {
                                case AXE:
                                    this.axe(who, world3, r2);
                                    break;
                                case SEARCH:
                                    this.search(who, world3, r2);
                                    break;
                                case ASKED_QUESTION:
                                    this.askedQuestion(who, world3, r2);
                                    break;
                                case GO:
                                    this.go(who, world3, r2);
                                    break;
                                case CHOPPED_WOOD:
                                    this.choppedWood(who, world3, r2);
                                    break;
                                case DESCENT:
                                    this.descent(who, world3, r2);
                                    break;
                                case FROM_GIVE:
                                case AT_MET:
                                case PLACE:
                                    this.fromGive(who, world3, r2);
                                    break;
                                case CHEST:
                                    this.inChest(who, world3, r2);
                                    break;
                                case HID:
                                    this.hid(who, world3, r2);
                                    break;
                                case REPORT:
                                    this.report(who, world3, r2);
                                    break;
                                case WAIT:
                                    this.wait2(who, world3, r2);
                                    break;
                                case CRAFT:
                                    this.craft(who, world3, r2);
                            }
                        }
                    }
                }
            }
        } else {
            this.ended = true;
        }
    }

    private void throwName2(BoryaEntity who, ServerLevel world3, Request r2) {
        if (r2.step2 != Request.Step.FROM_GIVE && r2.step2 != Request.Step.CHEST && r2.step2 != Request.Step.HID) {
            if (Sleep.youLayDown(world3, who)) {
                if (onPrepHeight(r2)) {
                    r2.step2 = Request.Step.DESCENT;
                } else {
                    r2.sleep = true;
                    this.yields2 = true;
                    McFriend.LOGGER.info("Боря: дрова — ты лёг, иду спать; утром дорублю ({}/{})", r2.chopped, r2.howMany);
                }
            } else {
                if (r2.help && r2.behindMe && r2.throwName.isEmpty() && leaveOffFromChoppedWood(world3, r2)) {
                    r2.throwName = "за мной";
                    r2.leave2 = r2.takeNearby;
                    McFriend.LOGGER.info("Боря: дрова — кнопка нажата, ты ушёл: бросаю и догоняю ({})", r2.chopped);
                }

                String whySo = "";
                if ("хватит".equals(r2.throwName) || "не надо".equals(r2.throwName) || "за мной".equals(r2.throwName)) {
                    whySo = r2.throwName;
                } else if (rain(world3, who)) {
                    whySo = "дождь";
                } else if (Tiredness.tired(who)) {
                    whySo = "устал";
                }

                if (!whySo.isEmpty() && (!whySo.equals(r2.throwName) || r2.step2 != Request.Step.DESCENT)) {
                    if (!whySo.equals(r2.throwName)) {
                        r2.throwName = whySo;
                        McFriend.LOGGER.info("Боря: дрова — бросаю: {} ({}/{})", new Object[]{whySo, r2.chopped, r2.howMany});
                        if ("дождь".equals(whySo)) {
                            Remark.say2(who, Lines.FIREWOOD_RAIN_I_WILL_GO, this);
                        }
                    }

                    this.releaseChoppedWood(who, world3);
                    r2.step2 = onPrepHeight(r2) ? Request.Step.DESCENT : this.whereToCarry(who, world3, r2);
                }
            }
        }
    }

    private int returnNotCan(BoryaEntity who, ServerPlayer you) {
        Container sack = who.bag();
        int returned = 0;

        for (int i = 0; i < sack.getContainerSize(); i++) {
            ItemStack s = sack.getItem(i);
            if (Axes.tier(s) > 0 && !Axes.fit(s)) {
                sack.setItem(i, ItemStack.EMPTY);
                Toss.underFeet(who, s, you.position());
                returned++;
            }
        }

        ItemStack inHand = who.getMainHandItem();
        if (Axes.tier(inHand) > 0 && !Axes.fit(inHand)) {
            who.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            Toss.underFeet(who, inHand, you.position());
            returned++;
        }

        return returned;
    }

    private static boolean axeInDoes(Request.Step step2) {
        return step2 == Request.Step.AXE
            || step2 == Request.Step.SEARCH
            || step2 == Request.Step.ASKED_QUESTION
            || step2 == Request.Step.GO
            || step2 == Request.Step.CHOPPED_WOOD
            || step2 == Request.Step.DESCENT;
    }

    private static void byTakeAxe(BoryaEntity who) {
        ItemStack inHand = who.getMainHandItem();
        if (Axes.tier(inHand) > 0) {
            who.setItemInHand(InteractionHand.MAIN_HAND, who.stow(inHand));
        }
    }

    private void releaseChoppedWood(BoryaEntity who, ServerLevel world3) {
        if (this.choppedWood2 != null) {
            world3.destroyBlockProgress(who.getId(), this.choppedWood2, -1);
            this.choppedWood2 = null;
        }
    }

    public static boolean rain(ServerLevel world3, BoryaEntity who) {
        BlockPos where = who.blockPosition().above();
        return world3.isRaining() && ((Biome)world3.getBiome(where).value()).getPrecipitationAt(where) == Precipitation.RAIN;
    }

    public static boolean willAskedAxe(BoryaEntity who) {
        if (Axes.best2(who).isEmpty() && Axes.can() > 0) {
            Request r2 = who.firewood();
            if (minesAxe(who, r2)) {
                throwCube(who, r2);
                return r2.cube == 1;
            } else {
                return true;
            }
        } else {
            return false;
        }
    }

    static boolean minesAxe(BoryaEntity who, Request r2) {
        return r2 != null && !r2.help && Axes.best2(who).isEmpty() && Axes.can() > 0 && WoodenThings.mines2();
    }

    static void throwCube(BoryaEntity who, Request r2) {
        if (r2.cube == 0) {
            if (r2.oneself || !(who.level() instanceof ServerLevel world3 && player(world3, r2) != null)) {
                r2.cube = 2;
            } else if (cubeWall != 1 && cubeWall != 2) {
                r2.cube = who.getRandom().nextInt(6) == 0 ? 1 : 2;
            } else {
                r2.cube = cubeWall;
            }

            McFriend.LOGGER.info("Боря: дрова — топора нет, «Добыча»: {}", r2.cube == 1 ? "попрошу (1 из 6)" : "сделаю сам в лесу");
        }
    }

    public static boolean givingWhenClimbedOut(BoryaEntity who) {
        return who.firewood() != null && who.home().home() == null;
    }

    private void axe(BoryaEntity who, ServerLevel world3, Request r2) {
        if (r2.help && Axes.best2(who).isEmpty()) {
            r2.hand = true;
        }

        if (!r2.hand && !r2.makesAxe && minesAxe(who, r2)) {
            throwCube(who, r2);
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

        if (Axes.best2(who).isEmpty() && !r2.hand && !r2.makesAxe && Axes.can() > 0) {
            ServerPlayer you = player(world3, r2);
            if (you == null) {
                r2.hand = true;
            } else if (!r2.askedAxe) {
                if (this.alongWillReach(who, you.blockPosition(), 4.0) && this.sawYouDat(who, you)) {
                    r2.askedAxe = true;
                    r2.question = "топор";
                    r2.waitTo = world3.getGameTime() + 600L;
                    int returned = this.returnNotCan(who, you);
                    Remark.say2(who, returned > 0 ? Lines.FIREWOOD_NOT_CAN : Lines.FIREWOOD_NO_AXE, this);
                    McFriend.LOGGER.info("Боря: дрова — топора нет{}, прошу", returned > 0 ? " (таким не умею, вернул " + returned + ")" : "");
                }
            } else {
                this.look2(who, you.getEyePosition());
                if ("руками".equals(r2.answer) || world3.getGameTime() > r2.waitTo) {
                    r2.answer = "";
                    r2.question = "";
                    if (minesAxe(who, r2) && WoodenThings.axeNow(who, world3) != null) {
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
        } else {
            this.decisionHowMany(who, r2);
            this.ownInSack(who, r2);
            r2.step2 = Request.Step.SEARCH;
            this.towardCraft(who, world3, r2, Request.Step.SEARCH);
        }
    }

    private static boolean useful(ItemStack s) {
        return s.getItem() instanceof TieredItem || Food.edible(s);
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
        r2.ownStick = mines2 ? Box.count(who.bag(), WoodenThings::stick) : 0;
        if (r2.own > 0 || r2.ownStick > 0) {
            McFriend.LOGGER.info("Боря: дрова — своих в мешке: брёвен {}, палок {} (их не отдам)", r2.own, r2.ownStick);
        }
    }

    private boolean towardCraft(BoryaEntity who, ServerLevel world3, Request r2, Request.Step after) {
        if (r2.makesAxe
            && Axes.best2(who).isEmpty()
            && !onPrepHeight(r2)
            && this.jumpWith == null
            && world3.getGameTime() >= this.craftNotEarly
            && WoodenThings.mines2()) {
            WoodenThings.Order which2 = WoodenThings.axeNow(who, world3);
            if (which2 == null) {
                return false;
            }

            List<WoodenThings.Order> axe = List.of(which2);
            WoodenThings.Tree exists = WoodenThings.inSack(who);
            if (WoodenThings.grip2(exists, axe, false)
                && (
                    WoodenThings.grip2(exists, axe, true)
                        || WoodenThings.craftingTableNearby(world3, who.blockPosition()) != null
                        || WoodenThings.craftingTableInSack(who)
                )) {
                this.releaseChoppedWood(who, world3);
                if (this.trip >= 0 && who.trip() == this.trip) {
                    who.stop();
                }

                this.trip = -1;
                this.afterCraft = after;
                r2.step2 = Request.Step.CRAFT;
                McFriend.LOGGER.info("Боря: дрова — дерева на топор хватает ({}): делаю топор", exists);
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private void craft(BoryaEntity who, ServerLevel world3, Request r2) {
        if (this.workshop == null) {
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
                this.stickToCraft = Box.count(who.bag(), WoodenThings::stick);
            }

            BlockPos craftingTable = WoodenThings.craftingTableNearby(world3, who.blockPosition());
            if (craftingTable == null) {
                if (!WoodenThings.craftingTableInSack(who) && !WoodenThings.withDoesCraftingTable(who, world3)) {
                    this.craftNotLeftPlace(who, world3, r2, "на верстак не хватило досок");
                    return;
                }

                craftingTable = WoodenThings.whereSetDown(world3, who, who.blockPosition());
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

            McFriend.LOGGER.info("Боря: дрова — делаю топор у верстака {}{}", craftingTable.toShortString(), this.ownCraftingTable != null ? " (свой, поставил)" : "");
        }

        if (this.workshop.tick(who, world3, this)) {
            boolean made = !this.workshop.made.isEmpty();
            String whySo = this.workshop.whySo;
            this.workshop = null;
            this.tookAwayOwnCraftingTable(who, world3);
            if (made && !Axes.best2(who).isEmpty()) {
                this.accountForCraft(who, r2);
                r2.makesAxe = false;
                McFriend.LOGGER.info("Боря: дрова — сделал топор в лесу ({}/{})", r2.chopped, r2.howMany);
                this.afterCraft(r2);
            } else {
                this.craftNotLeftPlace(who, world3, r2, whySo.isEmpty() ? "топора нет" : whySo);
            }
        }
    }

    private void accountForCraft(BoryaEntity who, Request r2) {
        if (this.craftGo) {
            this.craftGo = false;
            int went = Math.max(0, this.logToCraft - WoodenThings.logInSack(who));
            if (!r2.oneself) {
                int fromOwn = Math.min(r2.own, went);
                r2.own -= fromOwn;
                r2.chopped = Math.max(0, r2.chopped - (went - fromOwn));
            }

            r2.ownStick = Math.max(0, r2.ownStick + Box.count(who.bag(), WoodenThings::stick) - this.stickToCraft);
            McFriend.LOGGER.info("Боря: дрова — на топор и верстак ушло брёвен {}", went);
        }
    }

    private void craftNotLeftPlace(BoryaEntity who, ServerLevel world3, Request r2, String whySo) {
        this.tookAwayOwnCraftingTable(who, world3);
        this.accountForCraft(who, r2);
        this.craftNotLeftPlace2++;
        this.craftNotEarly = world3.getGameTime() + 400L;
        if (this.craftNotLeftPlace2 >= 2) {
            r2.makesAxe = false;
            r2.hand = true;
        }

        McFriend.LOGGER.info("Боря: дрова — топор в лесу не вышел ({}){}", whySo, r2.hand ? ": рублю руками" : ": попробую у другого дерева");
        this.afterCraft(r2);
    }

    private void afterCraft(Request r2) {
        r2.step2 = this.afterCraft != null ? this.afterCraft : Request.Step.GO;
        this.afterCraft = null;
        this.tree = null;
        this.stands2 = null;
    }

    private void tookAwayOwnCraftingTable(BoryaEntity who, ServerLevel world3) {
        BlockPos where = this.ownCraftingTable;
        this.ownCraftingTable = null;
        if (where != null && world3.getBlockState(where).is(Blocks.CRAFTING_TABLE)) {
            if (where.distToCenterSqr(who.position()) <= 36.0 && WoodenThings.tookAwayCraftingTable(who, world3, where)) {
                McFriend.LOGGER.info("Боря: дрова — забрал свой верстак {}", where.toShortString());
            } else {
                who.stockTree().streetCraftingTable(where);
                McFriend.LOGGER.info("Боря: дрова — свой верстак {} остался, заберу потом", where.toShortString());
            }
        }
    }

    private void throwCraft(BoryaEntity who, ServerLevel world3) {
        if (this.workshop != null) {
            this.workshop.throwName2(who);
            this.workshop = null;
        }

        this.tookAwayOwnCraftingTable(who, world3);
    }

    private void goSay(BoryaEntity who, Request r2) {
        if (r2.goFromWhere != null) {
            if (r2.oneself && !throwName(r2) && r2.step2 != Request.Step.CHOPPED_WOOD && axeInDoes(r2.step2)) {
                if (r2.step2 == Request.Step.GO && !(Math.hypot(who.getX() - r2.goFromWhere.x, who.getZ() - r2.goFromWhere.z) < 1.5)) {
                    r2.goFromWhere = null;
                    if (WoodenThings.youNearby(who) != null) {
                        Vec3 whereTo = this.tree != null
                            ? Vec3.atCenterOf(this.tree.lower()).add(0.0, 1.0, 0.0)
                            : who.getEyePosition().add(Vec3.directionFromRotation(0.0F, who.getYRot()).scale(8.0));
                        Object sign = new Object();
                        who.lookForNowSay(whereTo, sign);
                        Remark.say2(who, Lines.TOOL_SHORT_GO, sign);
                    }
                }
            } else {
                r2.goFromWhere = null;
            }
        }
    }

    private boolean oneself(BoryaEntity who, ServerLevel world3, Request r2) {
        if (r2.shiftN) {
            r2.shiftN = false;
            this.searching = null;
            this.changesFor = null;
            return false;
        }

        if (r2.oneself
            && (
                r2.step2 == Request.Step.FROM_GIVE
                    || r2.step2 == Request.Step.AT_MET
                    || r2.step2 == Request.Step.PLACE
                    || r2.step2 == Request.Step.REPORT
                    || r2.step2 == Request.Step.WAIT
            )) {
            r2.step2 = Request.Step.CHEST;
        }

        if (r2.oneself && "за мной".equals(r2.throwName) && !onPrepHeight(r2)) {
            McFriend.LOGGER.info("Боря: дрова себе — «Иди за мной»: бросил ({}/{}), брёвна при мне", r2.chopped, r2.howMany);
            this.ready(who, r2, true);
            return true;
        }

        if (!axeInDoes(r2.step2) || throwName(r2)) {
            return false;
        }

        if (r2.oneself && who.home().home() == null && world3.getNearestPlayer(who, 48.0) == null) {
            McFriend.LOGGER.info("Боря: дрова себе — дома нет, а ты ушёл: бросаю ({}/{})", r2.chopped, r2.howMany);
            r2.throwName = "хватит";
            return false;
        }

        int changes = who.stockTree().changes();
        if (this.changesFor != r2) {
            this.changesFor = r2;
            this.sawChanges = r2.changesWas >= 0 ? r2.changesWas : changes;
        }

        if (changes == this.sawChanges) {
            return false;
        }

        this.sawChanges = changes;
        List<WoodenThings.Order> need2 = WoodenThings.onPrepTree(who, world3);
        if (r2.oneself && r2.chopped == 0 && !onPrepHeight(r2) && WoodenThings.grip2(WoodenThings.own(who, world3, 0), need2, !WoodenThings.craftingTableExists(who, world3))
            )
         {
            McFriend.LOGGER.info("Боря: дрова себе — пересчёт в голове: на вещи уже хватает, а я ещё не рубил — в лес не иду");
            this.ready(who, r2, true);
            return true;
        }

        int more = WoodenThings.logOneself(who, world3, need2, r2.oneself ? 0 : Math.max(0, r2.youDat));
        if (more == 0) {
            McFriend.LOGGER
                .info(
                    "Боря: дрова себе — пересчёт в голове: запаса хватает ({}/{}){}",
                    new Object[]{r2.chopped, r2.howMany, r2.oneself ? ", бросаю" : ", дорублю это дерево и несу тебе"}
                );
            if (r2.oneself) {
                r2.throwName = "хватит";
            } else {
                r2.howMany = r2.chopped;
            }

            return false;
        } else {
            int howMany = r2.chopped + more;
            if (howMany != r2.howMany) {
                McFriend.LOGGER
                    .info("Боря: дрова себе — пересчёт в голове: {} → {} брёвен ({} нарублено), иду дальше", new Object[]{r2.howMany, howMany, r2.chopped});
                r2.howMany = howMany;
                r2.oneselfMust = more;
            }

            return false;
        }
    }

    private void oneselfAfterYour(BoryaEntity who, ServerLevel world3, Request r2) {
        if (!r2.oneself && !r2.help && r2.youDat < 0 && WoodenThings.mines2() && BlockStock.day(world3)) {
            List<WoodenThings.Order> need2 = WoodenThings.onPrepTree(who, world3);
            if (!need2.isEmpty()) {
                int oneself = WoodenThings.logOneself(who, world3, need2, r2.chopped);
                if (oneself > 0) {
                    r2.youDat = r2.chopped;
                    r2.oneselfMust = oneself;
                    r2.howMany = r2.chopped + oneself;
                    r2.changesWas = who.stockTree().changes();
                    McFriend.LOGGER.info("Боря: дрова — твоих {} набрал; рублю себе ещё {} (нужно {})", new Object[]{r2.youDat, oneself, need2});
                }
            }
        }
    }

    private void choppedWoodFar(BoryaEntity who, ServerLevel world3, Request r2) {
        if (r2.chopped >= r2.howMany && !throwName(r2)) {
            this.oneselfAfterYour(who, world3, r2);
        }

        if (r2.chopped < r2.howMany && !throwName(r2)) {
            if (!this.towardCraft(who, world3, r2, Request.Step.SEARCH)) {
                r2.step2 = Request.Step.SEARCH;
            }
        } else {
            r2.step2 = this.whereToCarry(who, world3, r2);
        }
    }

    public static void oneselfIntoYours(BoryaEntity who, Request r2, ServerPlayer you, int choice) {
        boolean mines2 = WoodenThings.mines2();
        r2.oneself = false;
        r2.shiftN = true;
        r2.whose = you.getUUID();
        r2.fromWhere = you.blockPosition();
        r2.choice = choice;
        r2.chopped = 0;
        r2.youDat = -1;
        r2.oneselfMust = 0;
        r2.throwName = "";
        r2.far = false;
        r2.alreadySay = false;
        r2.own = mines2 ? WoodenThings.logInSack(who) : 0;
        r2.ownStick = mines2 ? Box.count(who.bag(), WoodenThings::stick) : 0;
        r2.howMany = Axes.howMany(r2.hand ? 0 : Axes.tierBy(who), choice);
        if (!axeInDoes(r2.step2) && r2.step2 != Request.Step.CRAFT) {
            r2.step2 = onPrepHeight(r2) ? Request.Step.DESCENT : Request.Step.SEARCH;
        }

        McFriend.LOGGER.info("Боря: дрова — рубил себе, ты попросил: теперь рублю тебе {} (своих брёвен {}, шаг {})", new Object[]{r2.howMany, r2.own, r2.step2});
    }

    public static void oneselfThrow(BoryaEntity who) {
        Request r2 = who.firewood();
        if (r2 != null && r2.oneself) {
            if (!onPrepHeight(r2)) {
                who.firewood(null);
                McFriend.LOGGER.info("Боря: дрова себе — «Иди за мной»: бросил ({}/{}), брёвна при мне", r2.chopped, r2.howMany);
            } else {
                r2.throwName = "за мной";
                r2.behindMe = false;
                McFriend.LOGGER.info("Боря: дрова себе — «Иди за мной»: слезу со столба и брошу");
            }
        }
    }

    private void homeOneself(BoryaEntity who, ServerLevel world3, Request r2) {
        HomeMemory.Home home = who.home().home();
        if (home == null || this.steppedToHome(who, world3, home) || this.homeSentOff > 5) {
            McFriend.LOGGER.info("Боря: дрова себе — {}: брёвен в мешке {}", home == null ? "дома нет, ношу с собой" : "дома", WoodenThings.logInSack(who));
            this.ready(who, r2, true);
        }
    }

    static int ownLog(Request r2) {
        return r2 != null && WoodenThings.mines2() ? Math.max(0, r2.own) + (r2.youDat >= 0 ? Math.max(0, r2.chopped - r2.youDat) : 0) : 0;
    }

    static int ownStick(Request r2) {
        return r2 != null && WoodenThings.mines2() ? Math.max(0, r2.ownStick) : 0;
    }

    private static List<ItemStack> deferredOwn(BoryaEntity who, Request r2) {
        List<ItemStack> deferred2 = new ArrayList<>();
        deferred3(who.bag(), WoodenThings::log, ownLog(r2), deferred2);
        deferred3(who.bag(), WoodenThings::stick, ownStick(r2), deferred2);
        return deferred2;
    }

    private static void deferred3(Container sack, Predicate<ItemStack> what, int howMany, List<ItemStack> whereTo) {
        int remained = howMany;

        for (int i = sack.getContainerSize() - 1; i >= 0 && remained > 0; i--) {
            ItemStack s = sack.getItem(i);
            if (!s.isEmpty() && what.test(s)) {
                int take2 = Math.min(remained, s.getCount());
                whereTo.add(s.split(take2));
                remained -= take2;
            }
        }

        sack.setChanged();
    }

    private static void returnOwn(BoryaEntity who, List<ItemStack> deferred2) {
        for (ItemStack s : deferred2) {
            ItemStack remainder = who.stow(s);
            if (!remainder.isEmpty()) {
                who.spawnAtLocation(remainder);
            }
        }
    }

    static int carryYour(BoryaEntity who, Request r2) {
        int log = 0;
        int stick = 0;
        int other = 0;
        Container sack = who.bag();

        for (int i = 0; i < sack.getContainerSize(); i++) {
            ItemStack s = sack.getItem(i);
            if (!s.isEmpty() && fallenWithTree(s)) {
                if (WoodenThings.log(s)) {
                    log += s.getCount();
                } else if (WoodenThings.stick(s)) {
                    stick += s.getCount();
                } else {
                    other += s.getCount();
                }
            }
        }

        return Math.max(0, log - ownLog(r2)) + Math.max(0, stick - ownStick(r2)) + other;
    }

    private void picksUp(BoryaEntity who, Request r2) {
        BoryaEntity.PickedUp p = who.pickedUp();
        if (p != null && p != this.sawPicksUp) {
            this.sawPicksUp = p;
            if (p.what().is(Items.APPLE)) {
                Remark.say2(who, Lines.FIREWOOD_APPLE, this);
            } else if (r2.step2 == Request.Step.AXE && "топор".equals(r2.question) && p.offFrom() != null) {
                if (Axes.fit(p.what())) {
                    if (!who.gear().show2(who, p.what(), p.offFrom(), Lines.FIREWOOD_TAKE_AXE, Set.of())) {
                        Remark.say2(who, Lines.FIREWOOD_TAKE_AXE, this);
                    }

                    McFriend.LOGGER.info("Боря: дрова — ты дал топор: {}", p.what().getItem());
                } else if (Axes.tier(p.what()) > 0) {
                    boolean hold = false;
                    ServerPlayer you = who.level() instanceof ServerLevel world3 ? player(world3, r2) : null;
                    if (you != null) {
                        hold = who.gear().alongHoldAndReturn(who, p.what(), you);
                        if (!hold) {
                            this.returnNotCan(who, you);
                        }

                        you.displayClientMessage(Component.translatable("mcfriend.gear.no_axe").withStyle(ChatFormatting.GRAY), false);
                    }

                    r2.waitTo = who.level().getGameTime() + 600L;
                    if (!hold) {
                        Remark.say2(who, Lines.FIREWOOD_NOT_CAN, this);
                    }

                    McFriend.LOGGER
                        .info("Боря: дрова — ты дал топор {}, таким не умею — {}", p.what().getItem(), hold ? "подержу, скажу и верну" : "вернул");
                } else if (useful(p.what())) {
                    r2.waitTo = who.level().getGameTime() + 600L;
                    Remark.say2(who, Lines.FIREWOOD_THANKS_A_AXE, this);
                }
            }
        }
    }

    private void search(BoryaEntity who, ServerLevel world3, Request r2) {
        if (this.searching != null || !this.up(who, world3, r2)) {
            if (r2.help && this.searching == null) {
                if (this.sessionEnded(who, world3, r2)) {
                    r2.step2 = Request.Step.FROM_GIVE;
                    return;
                }

                Chops.Chop you = Chops.last2(r2.whose);
                this.yourNow(world3, r2, you.where());
                this.searching = new Trees.Search(you.where(), this.searchingFar ? 64 : 16);
            }

            if (r2.help && this.waitABitWillSay) {
                ServerPlayer youWait = player(world3, r2);
                if (youWait != null) {
                    this.lookOnPrep(who, youWait);
                }
            }

            if (this.searching == null) {
                BlockPos where = r2.far ? who.blockPosition() : r2.fromWhere;
                this.searching = new Trees.Search(where, radiusSearching(who, r2));
            }

            if (this.searching.step2(world3)) {
                Trees.Tree d3 = this.choice(who, world3, r2, this.searching.found());
                McFriend.LOGGER
                    .info(
                        "Боря: дрова — найдено деревьев {}, негодных {} — выбрал {}",
                        new Object[]{
                            this.searching.found().size(),
                            this.searching.unfit(),
                            d3 == null
                                ? "никакое"
                                : d3.species() + " у " + d3.lower().toShortString() + (d3.giant() ? " (гигант)" : "") + (d3.your() ? " (твоё)" : "")
                        }
                    );
                this.searching = null;
                if (d3 != null || !r2.help) {
                    this.searchingFar = false;
                    this.waitABitWillSay = false;
                    if (d3 == null) {
                        this.noTree(who, world3, r2);
                    } else {
                        r2.tree = d3.lower();
                        this.tree = d3;
                        this.remember(r2, d3);
                        if (r2.help) {
                            this.sayAboutItTree(who, world3, r2, d3);
                        }

                        if (d3.your() && !r2.mayYour) {
                            r2.step2 = Request.Step.ASKED_QUESTION;
                        } else {
                            r2.step2 = Request.Step.GO;
                        }
                    }
                } else if (!this.searchingFar) {
                    this.searchingFar = true;
                } else {
                    this.searchingFar = false;
                    if (!this.sessionEnded(who, world3, r2) && this.yourStands(world3)) {
                        r2.step2 = Request.Step.WAIT;
                        this.waitSearchIn = world3.getGameTime() + 40L;
                    } else {
                        r2.step2 = Request.Step.FROM_GIVE;
                    }
                }
            }
        }
    }

    private boolean up(BoryaEntity who, ServerLevel world3, Request r2) {
        if (this.upTripWire >= 0 && who.trip() == this.upTripWire) {
            return true;
        }

        BlockPos feet = who.blockPosition();
        if (WalkerEntity.choice(world3, feet)) {
            if (this.upTripWire >= 0) {
                who.building3(false);
                this.upTripWire = -1;
                r2.fromWhere = who.blockPosition();
                McFriend.LOGGER.info("Боря: дрова — выбрался наверх в {}, ищу дерево отсюда", r2.fromWhere.toShortString());
            }

            return false;
        } else if (this.upTripWire >= 0) {
            who.building3(false);
            this.upTripWire = -1;
            this.upNotTo = world3.getGameTime() + 1200L;
            McFriend.LOGGER.info("Боря: дрова — наверх не выбрался ({}), ищу дерево, как было", who.blockPosition().toShortString());
            return false;
        } else if (world3.getGameTime() < this.upNotTo) {
            return false;
        } else {
            who.swimming(true);
            who.hurry(true);
            who.building3(true);
            if (!who.choiceUp()) {
                who.building3(false);
                this.upNotTo = world3.getGameTime() + 1200L;
                return false;
            } else {
                this.upTripWire = who.trip();
                McFriend.LOGGER.info("Боря: дрова — под землёй ({}), сперва наверх", who.blockPosition().toShortString());
                return true;
            }
        }
    }

    private Trees.Tree choice(BoryaEntity who, ServerLevel world3, Request r2, List<Trees.Tree> found) {
        List<Trees.Tree> fit = new ArrayList<>();

        for (Trees.Tree d3 : found) {
            if (!r2.cannot.contains(d3.lower().asLong()) && d3.log2().stream().noneMatch(b -> r2.cannot.contains(b.asLong()))) {
                fit.add(d3);
            }
        }

        Grove grove = who.grove();
        if (!r2.help && Grove.byHome(who)) {
            List<Trees.Tree> fromGrove = fit.stream().filter(grove::own).toList();
            if (!fromGrove.isEmpty()) {
                fit = new ArrayList<>(fromGrove);
            }
        }

        List<Trees.Tree> USUALLY = fit.stream().filter(d3 -> !grove.giant(d3)).toList();
        List<Trees.Tree> choice = USUALLY.isEmpty() ? fit : USUALLY;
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

        return choice.stream().min(Comparator.comparingDouble(d3 -> d3.lower().distSqr(who.blockPosition()))).orElse(null);
    }

    private static int radiusSearching(BoryaEntity who, Request r2) {
        if (r2.far) {
            return 64;
        } else {
            return r2.oneself && who.home().home() == null ? Math.min(radius, 32) : radius;
        }
    }

    private void noTree(BoryaEntity who, ServerLevel world3, Request r2) {
        boolean oneselfWithoutHome2 = r2.oneself && who.home().home() == null;
        if (!r2.far && !oneselfWithoutHome2) {
            BlockPos forest = forestAlongMap(world3, r2.fromWhere);
            if (forest != null) {
                r2.far = true;
                Remark.say2(who, Lines.FIREWOOD_SEARCH_FAR, this);
                McFriend.LOGGER.info("Боря: дрова — рядом нет, иду к лесу у {}", forest.toShortString());
                if (this.sentOff2(who, forest)) {
                    this.goTo = world3.getGameTime() + 2400L;
                }

                return;
            }
        }

        if (r2.far && this.trip >= 0 && who.trip() == this.trip && world3.getGameTime() < this.goTo) {
            this.pauseTo = world3.getGameTime() + 40L;
        } else {
            McFriend.LOGGER.info("Боря: дрова — деревьев нет и в {} блоках", oneselfWithoutHome2 ? 32 : 256);
            r2.throwName = "нет деревьев";
            if (r2.oneself) {
                who.stockTree().noTree(world3);
                r2.step2 = Request.Step.CHEST;
            } else {
                r2.step2 = Request.Step.FROM_GIVE;
            }
        }
    }

    static BlockPos forestAlongMap(ServerLevel world3, BlockPos fromWhere) {
        BlockPos best2 = null;
        double nearest = Double.MAX_VALUE;

        for (int dx = -256; dx <= 256; dx += 16) {
            for (int dz = -256; dz <= 256; dz += 16) {
                double d = Math.hypot(dx, dz);
                if (!(d > 256.0) && !(d < 32.0) && !(d >= nearest)) {
                    BlockPos where = new BlockPos(fromWhere.getX() + dx, fromWhere.getY(), fromWhere.getZ() + dz);
                    Holder<Biome> terrain = world3.getBiome(where);
                    if (terrain.is(BiomeTags.IS_FOREST)
                        || terrain.is(BiomeTags.IS_TAIGA)
                        || terrain.is(BiomeTags.IS_JUNGLE)
                        || terrain.is(BiomeTags.IS_SAVANNA)) {
                        best2 = where;
                        nearest = d;
                    }
                }
            }
        }

        return best2;
    }

    private void askedQuestion(BoryaEntity who, ServerLevel world3, Request r2) {
        ServerPlayer you = player(world3, r2);
        if (you == null) {
            this.cannotThis(r2);
        } else if (!"твоё".equals(r2.question)) {
            if (this.alongWillReach(who, you.blockPosition(), 4.0) && this.sawYouDat(who, you)) {
                r2.question = "твоё";
                r2.answer = "";
                r2.waitTo = world3.getGameTime() + 1200L;
                Remark.say2(who, Lines.FIREWOOD_MAY_YOUR, this);
                McFriend.LOGGER.info("Боря: дрова — спрашиваю про твоё дерево у {}", r2.tree == null ? "?" : r2.tree.toShortString());
            }
        } else {
            this.look2(who, you.getEyePosition());
            if ("можно".equals(r2.answer)) {
                r2.mayYour = true;
                r2.question = "";
                r2.answer = "";
                Remark.say2(who, Lines.FIREWOOD_MAY, this);
                r2.step2 = Request.Step.GO;
            } else {
                if ("нельзя".equals(r2.answer) || world3.getGameTime() > r2.waitTo) {
                    Remark.say2(who, Lines.FIREWOOD_CANNOT, this);
                    this.cannotThis(r2);
                }
            }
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

    private void go(BoryaEntity who, ServerLevel world3, Request r2) {
        if (this.tree == null) {
            this.tree = this.fromMemory(world3, r2);
            if (this.tree == null || this.tree.remained(world3) == 0) {
                this.cannotThis(r2);
                return;
            }
        }

        if (this.stands2 != null) {
            double toPlace2 = Math.hypot(who.getX() - (this.stands2.getX() + 0.5), who.getZ() - (this.stands2.getZ() + 0.5));
            boolean go2 = this.trip >= 0 && who.trip() == this.trip;
            boolean steppedTo2 = toPlace2 < 0.6 && Math.abs(who.getY() - this.stands2.getY()) < 1.0
                || !go2 && toPlace2 < 1.6 && who.onGround() && this.nextLog(who, world3) != null;
            if (steppedTo2) {
                who.stop();
                this.trip = -1;
                who.swimming(false);
                r2.step2 = Request.Step.CHOPPED_WOOD;
                this.wantedFallen(who, world3);
            } else if (this.trip >= 0 && who.trip() == this.trip && world3.getGameTime() < this.goTo) {
                Vec3 trunk = Vec3.atCenterOf(this.tree.lower()).add(0.0, 1.0, 0.0);
                if (toPlace2 < 5.0 && Gaze.asideTo(who, trunk) < 60.0) {
                    this.look2(who, trunk);
                } else {
                    this.releaseGaze(who);
                }
            } else {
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
        } else if (!who.answer3()) {
            this.stands2 = whereStands(world3, this.tree, who, this.badPlace);
            if (this.stands2 == null) {
                McFriend.LOGGER.info("Боря: дрова — встать у дерева {} негде", this.tree.lower().toShortString());
                this.cannotThis(r2);
            } else {
                this.releaseGaze(who);
                if (!this.sentOff2(who, this.stands2)) {
                    this.cannotThis(r2);
                } else {
                    this.goTo = world3.getGameTime() + 400L + (long)(Math.sqrt(this.stands2.distSqr(who.blockPosition())) * 10.0);
                }
            }
        }
    }

    static BlockPos whereStands(ServerLevel world3, Trees.Tree d3, BoryaEntity who, LongOpenHashSet bad) {
        BlockPos lower = d3.lower();
        boolean dynamic = DynamicTreesModule.branch(d3.species().defaultBlockState());

        while (!dynamic && lower.getY() > world3.getMinBuildHeight() && world3.getBlockState(lower.below()).getCollisionShape(world3, lower.below()).isEmpty()) {
            lower = lower.below();
        }

        List<BlockPos> trunk = new ArrayList<>();
        trunk.add(lower);
        if (d3.giant()) {
            trunk.add(lower.east());
            trunk.add(lower.south());
            trunk.add(lower.east().south());
        }

        int growth = (int)Math.ceil(who.getBbHeight());
        BlockPos best = null;
        double better = Double.MAX_VALUE;

        int range = dynamic ? 4 : 3;
        for (BlockPos b : trunk) {
            for (int dx = -range; dx <= range; dx++) {
                for (int dz = -range; dz <= range; dz++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        BlockPos feet = b.offset(dx, dy, dz);
                        if (!trunk.contains(feet.atY(b.getY())) && !bad.contains(feet.asLong()) && mayStands(world3, feet, growth)) {
                            double toTrunk = Double.MAX_VALUE;

                            for (BlockPos with : trunk) {
                                toTrunk = Math.min(toTrunk, Math.hypot(feet.getX() - with.getX(), feet.getZ() - with.getZ()));
                            }

                            double rate = toTrunk * 100.0 + Math.sqrt(feet.distSqr(who.blockPosition()));
                            if (rate < better
                                && (!dynamic || DynamicTreesModule.canApproach(who, world3, d3.lower(), feet))) {
                                best = feet;
                                better = rate;
                            }
                        }
                    }
                }
            }
        }

        if (best != null && better >= 150.0) {
            McFriend.LOGGER
                .info(
                    "Боря: дрова — встать вплотную нельзя ({}), встану в {} от ствола",
                    whySoNotClose(world3, trunk, growth),
                    String.format("%.1f", Math.floor(better / 100.0 * 10.0) / 10.0)
                );
        }

        return best;
    }

    static String whySoNotClose(ServerLevel world3, List<BlockPos> trunk, int growth) {
        BlockPos b = trunk.get(0);

        for (Direction toward : Plane.HORIZONTAL) {
            BlockPos feet = b.relative(toward);
            if (!trunk.contains(feet)) {
                return toward
                    + ": под ногами "
                    + world3.getBlockState(feet.below()).getBlock()
                    + ", в ногах "
                    + world3.getBlockState(feet).getBlock()
                    + ", выше "
                    + world3.getBlockState(feet.above()).getBlock()
                    + ", рост "
                    + growth;
            }
        }

        return "?";
    }

    static boolean mayStands(ServerLevel world3, BlockPos feet, int growth) {
        if (!world3.getBlockState(feet.below()).isFaceSturdy(world3, feet.below(), Direction.UP)) {
            return false;
        }

        for (int i = 0; i < growth; i++) {
            BlockState s = world3.getBlockState(feet.above(i));
            if (!s.getCollisionShape(world3, feet.above(i)).isEmpty() || !s.getFluidState().isEmpty()) {
                return false;
            }
        }

        return true;
    }

    private void wantedFallen(BoryaEntity who, ServerLevel world3) {
        if (this.tree != null) {
            net.minecraft.world.phys.AABB frameBox = this.tree.frameBox();
            who.wanted("дерево", lying -> frameBox.contains(lying.position()) && fallenWithTree(lying.getItem()), world3.getGameTime() + 6000L);
        }
    }

    static boolean fallenWithTree(ItemStack s) {
        return DynamicTreesModule.seed(s.getItem()) || s.is(ItemTags.LOGS) || s.is(ItemTags.SAPLINGS) || s.is(Items.APPLE) || s.is(Items.STICK);
    }

    private void choppedWood(BoryaEntity who, ServerLevel world3, Request r2) {
        if (who.tickCount % 200 == 0 && this.tree != null) {
            McFriend.LOGGER
                .info(
                    "Боря: дрова — рублю {}/{}: бревно {}, прыжок {}, на земле {}, столб {}, осталось {}, выше есть {}",
                    new Object[]{
                        r2.chopped,
                        r2.howMany,
                        this.choppedWood2 == null ? "—" : this.choppedWood2.toShortString(),
                        this.jumpWith != null,
                        who.onGround(),
                        r2.pillar2.size(),
                        this.tree.remained(world3),
                        this.higherExists(who, world3)
                    }
                );
        }

        if (this.tree == null) {
            this.tree = this.fromMemory(world3, r2);
            if (this.tree == null) {
                r2.step2 = onPrepHeight(r2) ? Request.Step.DESCENT : Request.Step.SEARCH;
                return;
            }
        }

        this.searchBeforehand(who, world3, r2);
        if (this.jumpWith != null) {
            this.jump(who, world3, r2);
        } else if (!r2.makesAxe || who.tickCount % 10 != 0 || !this.towardCraft(who, world3, r2, Request.Step.GO)) {
            if (!who.answer3()) {
                if (who.grove().giant(this.tree) && r2.chopped >= r2.howMany) {
                    this.treeEnded(who, world3, r2);
                } else {
                    if (this.choppedWood2 == null) {
                        this.choppedWood2 = this.nextLog(who, world3);
                    }

                    if (this.choppedWood2 == null) {
                        if (!r2.bridge.isEmpty() || !this.higherExists(who, world3) || r2.pillar2.size() >= 32 || !this.beganJump(who, world3, r2)) {
                            if (r2.pillar2.isEmpty() || !this.bridge(who, world3, r2)) {
                                if (!this.onPrepOwn(who, r2) && this.tree.remained(world3) > 0 && this.notSteppedTo < 2) {
                                    this.notSteppedTo++;
                                    this.badPlace.add(who.blockPosition().asLong());
                                    this.stands2 = null;
                                    r2.step2 = Request.Step.GO;
                                } else {
                                    this.notSteppedTo = 0;
                                    this.badPlace.clear();
                                    this.treeEnded(who, world3, r2);
                                }
                            }
                        }
                    } else {
                        BlockState s = world3.getBlockState(this.choppedWood2);
                        if (!s.is(this.tree.species())) {
                            world3.destroyBlockProgress(who.getId(), this.choppedWood2, -1);
                            this.choppedWood2 = null;
                        } else {
                            BlockPos bothers = this.onPrepPath(who, world3, this.choppedWood2);
                            if (bothers != null) {
                                BlockState m = world3.getBlockState(bothers);
                                if (soft(world3, bothers, m)) {
                                    this.hit(who, world3, bothers, m);
                                } else {
                                    world3.destroyBlockProgress(who.getId(), this.choppedWood2, -1);
                                    if (m.is(this.tree.species()) && this.tree.log2().contains(bothers) && !this.cannotReach2.contains(bothers)) {
                                        this.choppedWood2 = bothers;
                                    } else {
                                        this.cannotReach2.add(this.choppedWood2);
                                        this.choppedWood2 = null;
                                    }
                                }
                            } else {
                                this.takeAxe(who);
                                if (this.hit(who, world3, this.choppedWood2, s)) {
                                    this.logHouse(who, world3, r2);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private BlockPos nextLog(BoryaEntity who, ServerLevel world3) {
        Vec3 eye2 = who.getEyePosition();
        BlockPos best = null;
        double better = Double.MAX_VALUE;
        if (!who.blockPosition().equals(this.cannotReachFromWhere)) {
            this.cannotReach2.clear();
            this.cannotReachFromWhere = who.blockPosition().immutable();
        }

        for (BlockPos b : this.tree.log2()) {
            if (world3.getBlockState(b).is(this.tree.species()) && !this.cannotReach2.contains(b)) {
                double d = eye2.distanceTo(Vec3.atCenterOf(b));
                double rate = b.getY() * 100.0 + d;
                if (d <= 4.5 && rate < better && this.mayTookOut(who, world3, b)) {
                    best = b;
                    better = rate;
                }
            }
        }

        return best;
    }

    private BlockPos onPrepPath(BoryaEntity who, ServerLevel world3, BlockPos goals2) {
        BlockPos bothers = this.ray(who, world3, goals2, Vec3.atCenterOf(goals2));
        if (bothers == null) {
            return null;
        }

        BlockState m = world3.getBlockState(bothers);
        boolean own = this.tree != null && m.is(this.tree.species()) && this.tree.log2().contains(bothers);
        if (!soft(world3, bothers, m) && !own) {
            for (Vec3 shift : PAST) {
                if (this.ray(who, world3, goals2, Vec3.atCenterOf(goals2).add(shift)) == null) {
                    return null;
                }
            }
        }

        return bothers;
    }

    private BlockPos ray(BoryaEntity who, ServerLevel world3, BlockPos goals2, Vec3 whereTo) {
        BlockHitResult ray = world3.clip(new ClipContext(who.getEyePosition(), whereTo, net.minecraft.world.level.ClipContext.Block.OUTLINE, Fluid.NONE, who));
        return ray.getType() != net.minecraft.world.phys.HitResult.Type.MISS && !ray.getBlockPos().equals(goals2) ? ray.getBlockPos().immutable() : null;
    }

    private boolean mayTookOut(BoryaEntity who, ServerLevel world3, BlockPos log) {
        BlockPos bothers = this.onPrepPath(who, world3, log);
        if (bothers == null) {
            return true;
        }

        BlockState s = world3.getBlockState(bothers);
        return soft(world3, bothers, s) || s.is(this.tree.species()) && this.tree.log2().contains(bothers);
    }

    static boolean soft(ServerLevel world3, BlockPos where, BlockState s) {
        return Placed.of(world3).exists(where)
            ? false
            : s.getBlock() instanceof LeavesBlock
                || s.canBeReplaced()
                || s.is(Blocks.COCOA)
                || s.is(Blocks.MANGROVE_PROPAGULE)
                || s.is(Blocks.MANGROVE_ROOTS)
                || s.is(Blocks.MUDDY_MANGROVE_ROOTS)
                || s.is(Blocks.MOSS_CARPET)
                || s.is(Blocks.SNOW);
    }

    private void remember(Request r2, Trees.Tree d3) {
        r2.logTree.clear();

        for (BlockPos b : d3.log2()) {
            r2.logTree.add(b.asLong());
        }

        r2.treeGiant = d3.giant();
        r2.treeYour = d3.your();
    }

    private Trees.Tree fromMemory(ServerLevel world3, Request r2) {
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
        } else {
            List<BlockPos> stand = new ArrayList<>();
            Block species = null;
            LongListIterator var5 = r2.logTree.iterator();

            while (var5.hasNext()) {
                long toward = (Long)var5.next();
                BlockPos b = BlockPos.of(toward);
                BlockState s = world3.getBlockState(b);
                if (Trees.log(s) && (species == null || s.is(species))) {
                    species = s.getBlock();
                    stand.add(b);
                }
            }

            if (stand.isEmpty()) {
                return null;
            }

            stand.sort(Comparator.<BlockPos>comparingInt(bX -> bX.getY()).thenComparingInt(bX -> bX.getX()).thenComparingInt(bX -> bX.getZ()));
            return new Trees.Tree(stand.get(0), species, List.copyOf(stand), r2.treeGiant, r2.treeYour);
        }
    }

    private boolean higherExists(BoryaEntity who, ServerLevel world3) {
        double head = who.getEyeY();

        for (BlockPos b : this.tree.log2()) {
            if (world3.getBlockState(b).is(this.tree.species())
                && b.getY() + 0.5 > head
                && Math.hypot(b.getX() + 0.5 - who.getX(), b.getZ() + 0.5 - who.getZ()) <= 4.5) {
                return true;
            }
        }

        return false;
    }

    private void takeAxe(BoryaEntity who) {
        ItemStack inHand = who.getMainHandItem();
        if (Axes.tier(inHand) > 0 && !Axes.fit(inHand)) {
            Container sack = who.bag();

            for (int i = 0; i < sack.getContainerSize(); i++) {
                if (sack.getItem(i).isEmpty()) {
                    sack.setItem(i, inHand);
                    who.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                    break;
                }
            }
        }

        ItemStack best2 = Axes.best2(who);
        if (!best2.isEmpty() && best2 != who.getMainHandItem()) {
            Container sack = who.bag();

            for (int i = 0; i < sack.getContainerSize(); i++) {
                if (sack.getItem(i) == best2) {
                    ItemStack inHand2 = who.getMainHandItem();
                    who.setItemInHand(InteractionHand.MAIN_HAND, best2);
                    sack.setItem(i, inHand2);
                    return;
                }
            }
        }
    }

    private boolean hit(BoryaEntity who, ServerLevel world3, BlockPos where, BlockState s) {
        boolean dynamicBranch = DynamicTreesModule.branch(s);
        if ((dynamicBranch || DynamicTreesModule.active() && Trees.log(s))
                && !DynamicTreesModule.trunkBase(world3, where, s)) {
            this.cannotReach2.add(where);
            this.choppedWood2 = null;
            return false;
        }
        if (!where.equals(this.beat2)) {
            if (dynamicBranch && !DynamicTreesModule.canStartFelling(who, world3, where)) {
                this.cannotReach2.add(where);
                this.choppedWood2 = null;
                return false;
            }
            this.beat2 = where.immutable();
            this.made = 0.0;
            this.swing = 0;
        }

        Vec3 middle = Vec3.atCenterOf(where);
        Vec3 whereTo = middle;
        if (Math.hypot(middle.x - who.getX(), middle.z - who.getZ()) < 0.3) {
            double turns = Math.toRadians(who.getYHeadRot());
            whereTo = new Vec3(middle.x - Math.sin(turns) * 0.35, where.getY() + 1.0, middle.z + Math.cos(turns) * 0.35);
        }

        this.look2(who, whereTo);
        who.eyes().feet(whereTo, true);
        if (this.swing++ % 5 == 0) {
            who.swing(InteractionHand.MAIN_HAND);
            SoundType sound = s.getSoundType();
            world3.playSound(null, where, sound.getHitSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 8.0F, sound.getPitch() * 0.5F);
            world3.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, s), middle.x, middle.y, middle.z, 6, 0.3, 0.3, 0.3, 0.02);
        }

        double tick2 = Math.max(1.0, Breaking.ticks(world3, where, s, who));
        this.made += 1.0 / tick2;
        world3.destroyBlockProgress(who.getId(), where, Math.min(9, (int)(this.made * 10.0)));
        if (this.made < 1.0) {
            return false;
        }

        world3.destroyBlockProgress(who.getId(), where, -1);
        if (dynamicBranch) {
            if (!DynamicTreesModule.fell(who, world3, where, s)) {
                this.beat2 = null;
                this.cannotReach2.add(where);
                this.choppedWood2 = null;
                return false;
            }
        } else {
            world3.destroyBlock(where, true, who);
        }
        who.underBack(where);
        this.beat2 = null;
        return true;
    }

    private void logHouse(BoryaEntity who, ServerLevel world3, Request r2) {
        this.choppedWood2 = null;
        r2.chopped++;

        for (BlockPos b : this.tree.log2()) {
            if (world3.getBlockState(b).is(this.tree.species())) {
                r2.tree = b;
                break;
            }
        }

        ItemStack axe = who.getMainHandItem();
        if (!DynamicTreesModule.branch(this.tree.species().defaultBlockState()) && Axes.tier(axe) > 0) {
            axe.hurtAndBreak(1, who, e -> {});
            if (who.getMainHandItem().isEmpty() && Axes.best2(who).isEmpty()) {
                r2.howMany = Math.min(r2.howMany, 16);
                r2.throwName = "топор";
                McFriend.LOGGER.info("Боря: дрова — топор сломался, запасного нет ({}/{})", r2.chopped, r2.howMany);
            }
        }
    }

    private void treeEnded(BoryaEntity who, ServerLevel world3, Request r2) {
        McFriend.LOGGER
            .info(
                "Боря: дрова — дерево у {} всё ({}/{}), осталось брёвен {}{}",
                new Object[]{
                    this.tree.lower().toShortString(),
                    r2.chopped,
                    r2.howMany,
                    this.tree.remained(world3),
                    this.tree.remained(world3) == 0
                        ? ""
                        : " "
                            + this.tree
                                .log2()
                                .stream()
                                .filter(b -> world3.getBlockState(b).is(this.tree.species()))
                                .limit(4L)
                                .map(Vec3i::toShortString)
                                .toList()
                            + ", стою "
                            + who.blockPosition().toShortString()
                }
            );
        who.grove().logHouse(world3, this.tree);
        r2.cannot.add(this.tree.lower().asLong());
        LongListIterator var4 = r2.logTree.iterator();

        while (var4.hasNext()) {
            long toward = (Long)var4.next();
            r2.cannot.add(toward);
        }

        r2.logTree.clear();
        this.tree = null;
        this.stands2 = null;
        r2.tree = null;
        if (onPrepHeight(r2)) {
            r2.step2 = Request.Step.DESCENT;
        } else if (!r2.help) {
            this.choppedWoodFar(who, world3, r2);
        } else {
            r2.step2 = !this.sessionEnded(who, world3, r2) && !throwName(r2) ? Request.Step.SEARCH : this.whereToCarry(who, world3, r2);
        }
    }

    private static boolean throwName(Request r2) {
        return !r2.throwName.isEmpty() && !"топор".equals(r2.throwName);
    }

    private static boolean help(BoryaEntity who, ServerLevel world3) {
        if (who.tickCount % 20 != 0) {
            return false;
        }

        Task now2 = who.tasks().current();
        if ((now2 == null || now2 instanceof NothingToDo || now2 instanceof Follow)
            && !who.angry()
            && !Tiredness.tired(who)
            && !rain(world3, who)
            && !who.ordered()) {
            for (ServerPlayer you : world3.players()) {
                Chops.Chop r2 = Chops.last2(you.getUUID());
                if (r2 != null
                    && world3.getGameTime() - r2.whenName() <= 100L
                    && r2.axe() <= 2
                    && !(who.distanceToSqr(Vec3.atCenterOf(r2.where())) > 576.0)
                    && Chops.series2(you.getUUID()) != who.helpNotMust()) {
                    Request help = new Request(you.getUUID(), r2.where());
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
            }

            return false;
        } else {
            return false;
        }
    }

    public static boolean helpAlongButton(BoryaEntity who) {
        return who.level() instanceof ServerLevel world3 && who.firewood() == null && !who.mine().locked() && help(who, world3);
    }

    private void sayAboutItTree(BoryaEntity who, ServerLevel world3, Request r2, Trees.Tree d3) {
        ServerPlayer you = player(world3, r2);
        boolean far = you != null && Math.hypot(you.getX() - d3.lower().getX(), you.getZ() - d3.lower().getZ()) > 20.0;
        if (far && !r2.farWillSay) {
            r2.farWillSay = true;
            r2.takeNearby = true;
            who.answer2(Lines.FIREWOOD_FAR, you);
            McFriend.LOGGER.info("Боря: дрова — дерево вдали, говорю и иду");
        } else if (!r2.takeNearby) {
            r2.takeNearby = true;
            if (you != null) {
                who.answer2(Lines.FIREWOOD_HELP, you);
            }
        }
    }

    private boolean yourStands(ServerLevel world3) {
        for (BlockPos b : this.yourLog) {
            if (Trees.log(world3.getBlockState(b))) {
                return true;
            }
        }

        return false;
    }

    private void wait2(BoryaEntity who, ServerLevel world3, Request r2) {
        ServerPlayer you = player(world3, r2);
        if (you != null && !this.sessionEnded(who, world3, r2) && this.yourStands(world3)) {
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

            this.lookOnPrep(who, you);
            if (world3.getGameTime() >= this.waitSearchIn) {
                this.waitSearchIn = world3.getGameTime() + 40L;
                r2.step2 = Request.Step.SEARCH;
            } else {
                if (this.alongWillReach(who, you.blockPosition(), 3.0) && this.trip >= 0 && who.trip() == this.trip) {
                    who.stop();
                    this.trip = -1;
                }
            }
        } else {
            r2.step2 = this.whereToCarry(who, world3, r2);
        }
    }

    private boolean sessionEnded(BoryaEntity who, ServerLevel world3, Request r2) {
        Chops.Chop you = Chops.last2(r2.whose);
        ServerPlayer player = player(world3, r2);
        return you == null || player == null || world3.getGameTime() - you.whenName() > 600L || player.distanceToSqr(Vec3.atCenterOf(you.where())) > 1024.0;
    }

    private static boolean leaveOffFromChoppedWood(ServerLevel world3, Request r2) {
        Chops.Chop chop = Chops.last2(r2.whose);
        ServerPlayer player = player(world3, r2);
        return chop != null && player != null && player.distanceToSqr(Vec3.atCenterOf(chop.where())) > 1024.0;
    }

    private void yourNow(ServerLevel world3, Request r2, BlockPos whereChop) {
        this.yourLog.clear();

        for (BlockPos p : BlockPos.betweenClosed(whereChop.offset(-2, -2, -2), whereChop.offset(2, 14, 2))) {
            if (Trees.log(world3.getBlockState(p)) && !this.yourLog.contains(p)) {
                Trees.Tree your = Trees.lookOver(world3, p.immutable(), null, true);
                if (your == null) {
                    r2.cannot.add(p.asLong());
                } else {
                    this.yourLog.addAll(your.log2());
                    r2.cannot.add(your.lower().asLong());

                    for (BlockPos b : your.log2()) {
                        r2.cannot.add(b.asLong());
                    }
                }
            }
        }
    }

    private boolean beganJump(BoryaEntity who, ServerLevel world3, Request r2) {
        if (!who.onGround() && this.notOnPrepGround++ < 20) {
            return true;
        }

        this.notOnPrepGround = 0;
        BlockPos feet = who.blockPosition();
        int growth = (int)Math.ceil(who.getBbHeight());

        for (int i = 1; i <= growth; i++) {
            BlockPos above = feet.above(i);
            BlockState s = world3.getBlockState(above);
            if (s.getBlock() instanceof LeavesBlock) {
                this.hit(who, world3, above, s);
                return true;
            }

            if (!s.getCollisionShape(world3, above).isEmpty()) {
                return false;
            }
        }

        if (thanPlaces(who, !r2.pillarTowardYou).isEmpty()) {
            McFriend.LOGGER.info("Боря: дрова — столб ставить нечем");
            return false;
        } else {
            who.stop();
            Vec3 middle = new Vec3(feet.getX() + 0.5, who.getY(), feet.getZ() + 0.5);
            if (who.position().distanceTo(middle) > 0.05) {
                this.step2(who, world3, middle, false);
                return true;
            } else {
                who.moveTo(middle.x, middle.y, middle.z, who.getYRot(), who.getXRot());
                who.getJumpControl().jump();
                this.jumpWith = feet.immutable();
                this.jumpIn = world3.getGameTime();
                return true;
            }
        }
    }

    private void jump(BoryaEntity who, ServerLevel world3, Request r2) {
        BlockPos cell = this.jumpWith;
        Vec3 v = who.getDeltaMovement();
        who.setDeltaMovement(0.0, v.y, 0.0);
        who.moveTo(cell.getX() + 0.5, who.getY(), cell.getZ() + 0.5, who.getYRot(), who.getXRot());
        boolean higher = who.getY() >= cell.getY() + 1.0;
        boolean longName = world3.getGameTime() - this.jumpIn > 12L;
        if (higher || longName) {
            BlockState inFeet = world3.getBlockState(cell);
            if (!inFeet.isAir() && inFeet.canBeReplaced()) {
                world3.destroyBlock(cell, false, who);
            }

            if (world3.getBlockState(cell).isAir() && this.setDown2(who, world3, cell, r2.pillar2)) {
                McFriend.LOGGER
                    .info(
                        "Боря: дрова — столб: блок {} в {} ({}, тиков {})",
                        new Object[]{r2.pillar2.size(), cell.toShortString(), higher ? "в прыжке" : "подставил", world3.getGameTime() - this.jumpIn}
                    );
                if (!higher) {
                    who.moveTo(cell.getX() + 0.5, cell.getY() + 1.0, cell.getZ() + 0.5, who.getYRot(), who.getXRot());
                }

                this.jumpWith = null;
                this.pauseTo = world3.getGameTime() + 4L;
            } else {
                McFriend.LOGGER
                    .info(
                        "Боря: дрова — столб: не поставил в {} ({}), выше {}, тиков {}",
                        new Object[]{cell.toShortString(), world3.getBlockState(cell).getBlock(), higher, world3.getGameTime() - this.jumpIn}
                    );
                this.jumpWith = null;
            }
        }
    }

    static ItemStack thanPlaces(BoryaEntity who) {
        return thanPlaces(who, true);
    }

    static ItemStack thanPlaces(BoryaEntity who, boolean log2) {
        Container sack = who.bag();
        if (log2) {
            for (int i = 0; i < sack.getContainerSize(); i++) {
                if (sack.getItem(i).is(ItemTags.LOGS)) {
                    return sack.getItem(i);
                }
            }
        }

        for (int i = 0; i < sack.getContainerSize(); i++) {
            ItemStack s = sack.getItem(i);
            if (Moves.canLayWith(s) && (log2 || !s.is(ItemTags.LOGS))) {
                return s;
            }
        }

        return ItemStack.EMPTY;
    }

    static int howManyNotLog(BoryaEntity who) {
        Container sack = who.bag();
        int n = 0;

        for (int i = 0; i < sack.getContainerSize(); i++) {
            ItemStack s = sack.getItem(i);
            if (Moves.canLayWith(s) && !s.is(ItemTags.LOGS)) {
                n += s.getCount();
            }
        }

        return n;
    }

    private boolean withoutLog() {
        return this.requestWord != null && this.requestWord.pillarTowardYou;
    }

    private boolean onPrepOwn(BoryaEntity who, Request r2) {
        BlockPos under = who.blockPosition().below();
        return r2.pillar2.contains(under) || r2.bridge.contains(under);
    }

    private void notTree(Request r2, BlockPos where) {
        if (this.tree != null && this.tree.log2().contains(where)) {
            List<BlockPos> WITHOUT = new ArrayList<>(this.tree.log2());
            WITHOUT.remove(where);
            this.tree = new Trees.Tree(this.tree.lower(), this.tree.species(), List.copyOf(WITHOUT), this.tree.giant(), this.tree.your());
        }

        r2.logTree.rem(where.asLong());
    }

    private boolean setDown2(BoryaEntity who, ServerLevel world3, BlockPos where, List<BlockPos> whereTo) {
        ItemStack than = thanPlaces(who, !this.withoutLog());
        if (!than.isEmpty() && than.getItem() instanceof BlockItem block) {
            BlockState var8 = block.getBlock().defaultBlockState();
            world3.setBlock(where, var8, 3);
            world3.playSound(null, where, var8.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0F, 0.8F);
            world3.gameEvent(GameEvent.BLOCK_PLACE, where, Context.of(who, var8));
            who.swing(InteractionHand.MAIN_HAND);
            than.shrink(1);
            whereTo.add(where.immutable());
            if (this.requestWord != null) {
                this.notTree(this.requestWord, where);
            }

            return true;
        } else {
            return false;
        }
    }

    private void descent(BoryaEntity who, ServerLevel world3, Request r2) {
        if (this.searching != null && !this.searching.ready()) {
            this.searching.step2(world3);
        }

        if (!r2.bridge.isEmpty()) {
            this.backAlongBridge(who, world3, r2);
        } else if (r2.pillar2.isEmpty()) {
            this.climbedDown(who, world3, r2);
        } else if (who.onGround()) {
            BlockPos under = who.blockPosition().below();
            int i = r2.pillar2.indexOf(under);
            if (i < 0 && r2.pillarTowardYou) {
                BlockPos up = r2.pillar2.get(r2.pillar2.size() - 1).above();
                if (this.towardTopWith < 0L) {
                    this.towardTopWith = world3.getGameTime();
                }

                if (Math.hypot(who.getX() - up.getX() - 0.5, who.getZ() - up.getZ() - 0.5) <= 1.5 && Math.abs(who.getY() - up.getY()) < 0.6) {
                    this.step2(who, world3, new Vec3(up.getX() + 0.5, up.getY(), up.getZ() + 0.5), true);
                    return;
                }

                if (world3.getGameTime() - this.towardTopWith < 600L) {
                    this.alongWillReach(who, up, 0.45);
                    return;
                }

                if (world3.getGameTime() - this.towardTopWith == 600L) {
                    McFriend.LOGGER.info("Боря: дрова — к верху столба не вернуться: разбираю, что достану");
                }
            } else if (i >= 0) {
                this.towardTopWith = -1L;
            }

            if (i < 0) {
                if (this.takesApartWithGround(who, world3, r2)) {
                    this.climbedDown(who, world3, r2);
                }
            } else {
                if (this.choppedWood2 == null || !this.choppedWood2.equals(under)) {
                    this.choppedWood2 = under;
                }

                BlockState s = world3.getBlockState(under);
                if (s.isAir() || this.hit(who, world3, under, s)) {
                    r2.pillar2.remove(i);
                    this.choppedWood2 = null;
                }
            }
        }
    }

    private void step2(BoryaEntity who, ServerLevel world3, Vec3 whereTo, boolean faceSkin) {
        who.stop();
        this.trip = -1;
        Vec3 offFrom = who.position();
        double aside = Math.hypot(whereTo.x - offFrom.x, whereTo.z - offFrom.z);
        double far = aside + Math.abs(whereTo.y - offFrom.y);
        this.stepOffFrom = offFrom;
        this.stepWhereTo = whereTo;
        this.stepTick = 0;
        this.stepTick2 = Math.max(2, (int)Math.ceil(far / 0.144));
        this.pauseTo = world3.getGameTime() + this.stepTick2 + 2L;
        if (faceSkin && aside > 0.3) {
            float corner2 = (float)(Math.atan2(whereTo.z - offFrom.z, whereTo.x - offFrom.x) * (180.0 / Math.PI)) - 90.0F;
            who.setYRot(corner2);
            who.setYBodyRot(corner2);
            who.setYHeadRot(corner2);
        }
    }

    private boolean step(BoryaEntity who) {
        if (this.stepWhereTo == null) {
            return false;
        }

        this.stepTick++;
        double t = Math.min(1.0, (double)this.stepTick / this.stepTick2);
        double aside = smooth(t);
        double up = this.stepWhereTo.y >= this.stepOffFrom.y ? smooth(Math.min(1.0, 2.0 * t)) : smooth(Math.max(0.0, 2.0 * t - 1.0));
        double x = this.stepOffFrom.x + (this.stepWhereTo.x - this.stepOffFrom.x) * aside;
        double y = this.stepOffFrom.y + (this.stepWhereTo.y - this.stepOffFrom.y) * up;
        double z = this.stepOffFrom.z + (this.stepWhereTo.z - this.stepOffFrom.z) * aside;
        who.setDeltaMovement(Vec3.ZERO);
        who.setPos(x, y, z);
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

    private boolean bridge(BoryaEntity who, ServerLevel world3, Request r2) {
        if (r2.bridge.size() >= 4 || this.tree == null) {
            return false;
        }

        if (!who.onGround()) {
            if (this.notOnPrepGround >= 20) {
                McFriend.LOGGER.info("Боря: дрова — мостик: секунду не на земле, стою в {}", who.position());
            }

            return this.notOnPrepGround++ < 20;
        } else {
            this.notOnPrepGround = 0;
            BlockPos feet = who.blockPosition();
            BlockPos goals2 = null;
            double nearest = Double.MAX_VALUE;

            for (BlockPos b : this.tree.log2()) {
                if (world3.getBlockState(b).is(this.tree.species()) && Math.abs(b.getY() - feet.getY()) <= 3) {
                    double d = Math.hypot(b.getX() - feet.getX(), b.getZ() - feet.getZ());
                    if (d < nearest) {
                        goals2 = b;
                        nearest = d;
                    }
                }
            }

            if (goals2 != null && !(nearest < 1.5)) {
                int dx = goals2.getX() - feet.getX();
                int dz = goals2.getZ() - feet.getZ();
                Direction toward = Math.abs(dx) >= Math.abs(dz) ? (dx > 0 ? Direction.EAST : Direction.WEST) : (dz > 0 ? Direction.SOUTH : Direction.NORTH);
                BlockPos whereTo = feet.relative(toward);
                int growth = (int)Math.ceil(who.getBbHeight());

                for (int k = 0; k < growth; k++) {
                    BlockPos c = whereTo.above(k);
                    BlockState s = world3.getBlockState(c);
                    if (s.getBlock() instanceof LeavesBlock) {
                        this.hit(who, world3, c, s);
                        return true;
                    }

                    if (!s.getCollisionShape(world3, c).isEmpty()) {
                        McFriend.LOGGER.info("Боря: дрова — мостик: дальше {} ({})", c.toShortString(), s.getBlock());
                        return false;
                    }
                }

                BlockPos support = whereTo.below();
                BlockState under = world3.getBlockState(support);
                if (under.getBlock() instanceof LeavesBlock) {
                    this.hit(who, world3, support, under);
                    return true;
                }

                if (!under.isAir() && !under.canBeReplaced()) {
                    if (!under.isFaceSturdy(world3, support, Direction.UP)) {
                        McFriend.LOGGER.info("Боря: дрова — мостик: не на что встать у {} ({})", support.toShortString(), under.getBlock());
                        return false;
                    }
                } else {
                    if (!under.isAir()) {
                        world3.destroyBlock(support, false, who);
                    }

                    if (!this.setDown2(who, world3, support, r2.bridge)) {
                        return false;
                    }
                }

                this.step2(who, world3, new Vec3(whereTo.getX() + 0.5, whereTo.getY(), whereTo.getZ() + 0.5), true);
                McFriend.LOGGER
                    .info("Боря: дрова — мостик: блок {} к ветке у {}, шагаю {} тиков", new Object[]{r2.bridge.size(), goals2.toShortString(), this.stepTick2});
                return true;
            } else {
                if (goals2 == null && this.tree.remained(world3) > 0) {
                    McFriend.LOGGER.info("Боря: дрова — мостик: веток на высоте ног ±3 нет (ноги {})", feet.toShortString());
                } else if (goals2 != null) {
                    McFriend.LOGGER.info("Боря: дрова — мостик: ветка у {} рядом, а не достать", goals2.toShortString());
                }

                return false;
            }
        }
    }

    private void backAlongBridge(BoryaEntity who, ServerLevel world3, Request r2) {
        if (who.onGround()) {
            BlockPos under = who.blockPosition().below();
            BlockPos last = r2.bridge.get(r2.bridge.size() - 1);
            if (!r2.bridge.contains(under) && !r2.pillar2.contains(under)) {
                r2.pillar2.addAll(r2.bridge);
                r2.bridge.clear();
            } else if (under.equals(last)) {
                BlockPos back = r2.bridge.size() >= 2 ? r2.bridge.get(r2.bridge.size() - 2) : (r2.pillar2.isEmpty() ? null : r2.pillar2.get(r2.pillar2.size() - 1));
                if (back == null) {
                    r2.pillar2.addAll(r2.bridge);
                    r2.bridge.clear();
                } else {
                    this.step2(who, world3, new Vec3(back.getX() + 0.5, back.getY() + 1.0, back.getZ() + 0.5), true);
                }
            } else {
                BlockState s = world3.getBlockState(last);
                if (s.isAir() || this.hit(who, world3, last, s)) {
                    r2.bridge.remove(r2.bridge.size() - 1);
                    this.choppedWood2 = null;
                }
            }
        }
    }

    private boolean takesApartWithGround(BoryaEntity who, ServerLevel world3, Request r2) {
        r2.pillar2.removeIf(b -> world3.getBlockState(b).isAir());
        if (r2.pillar2.isEmpty()) {
            this.remainderTo = -1L;
            this.byRemainder = null;
            return true;
        }

        if (this.remainderTo < 0L) {
            this.remainderTo = world3.getGameTime() + 400L;
            McFriend.LOGGER.info("Боря: дрова — сбили со столба, разберу остаток с земли ({} бл)", r2.pillar2.size());
        }

        BlockPos goals2 = this.tookOut(who, r2.pillar2);
        if (goals2 != null) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
                this.trip = -1;
            }

            BlockState s = world3.getBlockState(goals2);
            if (this.hit(who, world3, goals2, s)) {
                r2.pillar2.remove(goals2);
            }

            return false;
        } else {
            if (this.byRemainder == null) {
                BlockPos lower = r2.pillar2.stream().min(Comparator.comparingInt(Vec3i::getY)).orElseThrow();
                this.byRemainder = nearbyFromBelow(world3, lower, who);
            }

            boolean steppedTo2 = this.byRemainder != null && this.alongWillReach(who, this.byRemainder, 0.6);
            if (this.byRemainder != null && world3.getGameTime() <= this.remainderTo && !steppedTo2) {
                return false;
            }

            McFriend.LOGGER.info("Боря: дрова — остаток столба не достать, оставляю {} бл", r2.pillar2.size());
            r2.pillar2.clear();
            this.remainderTo = -1L;
            this.byRemainder = null;
            return true;
        }
    }

    private BlockPos tookOut(BoryaEntity who, List<BlockPos> what) {
        Vec3 eye2 = who.getEyePosition();
        return what.stream().filter(b -> eye2.distanceTo(Vec3.atCenterOf(b)) <= 4.5).min(Comparator.comparingInt(Vec3i::getY)).orElse(null);
    }

    private static BlockPos nearbyFromBelow(ServerLevel world3, BlockPos lower, BoryaEntity who) {
        int growth = (int)Math.ceil(who.getBbHeight());
        BlockPos best = null;
        double nearest = Double.MAX_VALUE;

        for (Direction toward : Plane.HORIZONTAL) {
            for (int dy = -1; dy <= 1; dy++) {
                BlockPos feet = lower.relative(toward).above(dy);
                if (mayStands(world3, feet, growth)) {
                    double d = feet.distSqr(who.blockPosition());
                    if (d < nearest) {
                        best = feet.immutable();
                        nearest = d;
                    }
                }
            }
        }

        return best;
    }

    private void look2(BoryaEntity who, Vec3 whereTo) {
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

    private void lookOnPrepApproach(BoryaEntity who, ServerPlayer you) {
        if (you.distanceTo(who) <= 32.0 && who.hasLineOfSight(you) && Gaze.asideTo(who, you.getEyePosition()) < 60.0) {
            this.lookOnPrep(who, you);
        } else {
            this.releaseGaze(who);
        }
    }

    private void searchBeforehand(BoryaEntity who, ServerLevel world3, Request r2) {
        if (!r2.help && this.tree != null && !who.grove().giant(this.tree)) {
            if (this.searching == null) {
                int remained = this.tree.remained(world3);
                if (remained > 3 || r2.chopped + remained >= r2.howMany || !r2.throwName.isEmpty() && !"топор".equals(r2.throwName)) {
                    return;
                }

                BlockPos where = r2.far ? who.blockPosition() : r2.fromWhere;
                this.searching = new Trees.Search(where, radiusSearching(who, r2));
            }

            if (!this.searching.ready()) {
                this.searching.step2(world3);
            }
        }
    }

    private void climbedDown(BoryaEntity who, ServerLevel world3, Request r2) {
        if (r2.pillarTowardYou) {
            r2.pillarTowardYou = false;
            this.towardTopWith = -1L;
            if (!this.carryFirewood(who)) {
                McFriend.LOGGER.info("Боря: дрова — столб к тебе разобрал, всё");
                this.ready(who, r2, true);
            } else {
                McFriend.LOGGER.info("Боря: дрова — столб к тебе разобрал, брёвна при мне: {}", who.home().home() != null ? "несу в сундук" : "ношу с собой");
                r2.pastYouDat = true;
                this.inChestOrWithSelf(who, world3, r2);
            }
        } else if (Sleep.youLayDown(world3, who)) {
            r2.sleep = true;
            r2.step2 = Request.Step.GO;
            this.yields2 = true;
        } else {
            this.choppedWoodFar(who, world3, r2);
        }
    }

    private Request.Step whereToCarry(BoryaEntity who, ServerLevel world3, Request r2) {
        ServerPlayer you = whomDat(who, world3, r2);
        HomeMemory.Home home = who.home().home();
        if (r2.oneself) {
            return "дождь".equals(r2.throwName) && home != null && Math.hypot(home.x() - who.getX(), home.z() - who.getZ()) > 100.0
                ? Request.Step.HID
                : Request.Step.CHEST;
        }

        if ("дождь".equals(r2.throwName)) {
            if (you != null && you.distanceTo(who) <= 16.0) {
                return Request.Step.FROM_GIVE;
            } else if (home != null && Math.hypot(home.x() - who.getX(), home.z() - who.getZ()) <= 100.0) {
                return you != null && BoryaBed.inHome(home, you.blockPosition()) ? Request.Step.FROM_GIVE : Request.Step.CHEST;
            } else {
                return Request.Step.HID;
            }
        } else if (you == null || !r2.help && !(you.distanceTo(who) <= 60.0)) {
            return home != null ? Request.Step.CHEST : Request.Step.AT_MET;
        } else {
            return Request.Step.FROM_GIVE;
        }
    }

    private void fromGive(BoryaEntity who, ServerLevel world3, Request r2) {
        ServerPlayer you = whomDat(who, world3, r2);
        if (r2.step2 == Request.Step.FROM_GIVE && who.isInWater() && !Tiredness.tired(who)) {
            who.swimmingTo(world3.getGameTime() + 40L);
        }

        if (this.throwIn >= 0L) {
            if (world3.getGameTime() - this.throwIn < 60L) {
                if (you != null) {
                    this.look2(who, you.getEyePosition());
                }
            } else {
                if (this.picksUpTo < 0L) {
                    McFriend.LOGGER
                        .info(
                            "Боря: дрова — брошено {}: {}",
                            this.throwName3.size(),
                            this.throwName3.stream().map(e -> e.getItem() + (e.isAlive() ? " лежит у " + e.blockPosition().toShortString() : " поднято")).toList()
                        );
                }

                this.throwName3.removeIf(e -> !e.isAlive());
                boolean picked = this.picksUpTo >= 0L;
                if (!this.throwName3.isEmpty() && (!picked || world3.getGameTime() < this.picksUpTo)) {
                    if (!picked) {
                        List<ItemEntity> lie = new ArrayList<>(this.throwName3);
                        who.wanted("обратно", lying -> lie.contains(lying), world3.getGameTime() + 600L);
                        this.picksUpTo = world3.getGameTime() + 200L;
                        this.fromGiveAgain = you != null && this.again < 2 && lie.stream().anyMatch(e -> fits(you, e.getItem()));
                        this.sackFull = you != null && lie.stream().noneMatch(e -> fits(you, e.getItem()));
                        if (this.upThrow && you != null) {
                            this.fromGiveAgain = false;
                            this.sackFull = false;
                            this.descent2(who, world3, r2, you);
                        } else if (this.fromGiveAgain) {
                            this.again++;
                            if (this.youWhereThrow == null || you.position().distanceTo(this.youWhereThrow) < 3.0) {
                                Remark.say2(who, Lines.FIREWOOD_GIVING_AGAIN, this);
                            }

                            McFriend.LOGGER.info("Боря: дрова — не дотянулся до {} — подберу и отдам ещё раз", lie.size());
                        } else {
                            Remark.say2(who, Lines.FIREWOOD_NOT_LIFTS, this);
                            McFriend.LOGGER.info("Боря: дрова — ты не поднял {} — подберу", lie.size());
                        }
                    }

                    this.alongWillReach(who, this.throwName3.get(0).blockPosition(), 0.6);
                } else {
                    boolean again = this.fromGiveAgain;
                    this.throwName3.clear();
                    this.throwIn = -1L;
                    this.picksUpTo = -1L;
                    this.fromGiveAgain = false;
                    this.upThrow = false;
                    if (r2.waitDescentTo < 0L) {
                        if (!again) {
                            if (r2.pillarTowardYou && !r2.pillar2.isEmpty()) {
                                this.sackFull = false;
                                r2.step2 = Request.Step.DESCENT;
                            } else if (picked && this.sackFull && this.carryFirewood(who)) {
                                if (r2.behindMe) {
                                    who.flip("ходить за мной", true);
                                    r2.behindMe = false;
                                }

                                this.sackFull = false;
                                r2.step2 = Request.Step.PLACE;
                                r2.waitTo = world3.getGameTime() + 200L;
                                this.ended = true;
                                McFriend.LOGGER.info("Боря: дрова — держу у себя, отдам, когда у тебя будет место");
                            } else {
                                this.ready(who, r2, !picked);
                            }
                        }
                    }
                }
            }
        } else if (r2.step2 != Request.Step.PLACE || you != null && !(you.distanceTo(who) > 16.0) && fitsWhatCarry(who, you)) {
            if (r2.step2 != Request.Step.AT_MET || you != null && !(you.distanceTo(who) > 60.0)) {
                if (r2.help && you != null && r2.step2 == Request.Step.FROM_GIVE && you.distanceTo(who) > 60.0 && who.tickCount % 20 == 0 && Teleport.alongNearest(who, you)) {
                    this.trip = -1;
                    this.sentOff = null;
                    r2.byRun = true;
                }

                if (you != null && (r2.help || !(you.distanceTo(who) > 60.0) || r2.step2 != Request.Step.FROM_GIVE)) {
                    if (this.towardYouDatLower == null || this.pillarTowardYou(who, world3, r2, you)) {
                        if (r2.waitDescentTo >= 0L) {
                            if (world3.getGameTime() > r2.waitDescentTo) {
                                r2.waitDescentTo = -1L;
                                r2.step2 = who.home().home() != null ? Request.Step.CHEST : Request.Step.AT_MET;
                                this.releaseGaze(who);
                                McFriend.LOGGER
                                    .info(
                                        "Боря: дрова — не спустился за минуту: {}",
                                        r2.step2 == Request.Step.CHEST ? "несу в сундук" : "ношу с собой, отдам, когда до тебя можно будет дойти"
                                    );
                                return;
                            }

                            this.lookOnPrep(who, you);
                            if (!this.alongWillReachTimeN(who, world3, you.blockPosition(), 2.5)) {
                                return;
                            }

                            r2.waitDescentTo = -1L;
                        } else if (!this.alongWillReach(who, you.blockPosition(), 2.5)) {
                            this.lookOnPrepApproach(who, you);
                            if (r2.waitDescent) {
                                if (this.notAlongWillReach(who, world3, you)) {
                                    this.nearbyWith = -1L;
                                    r2.step2 = Request.Step.AT_MET;
                                    r2.notEarly = world3.getGameTime() + 400L;
                                    this.ended = true;
                                    McFriend.LOGGER.info("Боря: дрова — до тебя не дойти, ношу с собой, попробую позже");
                                }

                                return;
                            }

                            if (!this.notAlongWillReach(who, world3, you)) {
                                if (Math.hypot(you.getX() - who.getX(), you.getZ() - who.getZ()) > 5.0 && this.standsOnPrepPlace(who, world3, 40) && deadEnd(who)) {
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

                        this.look2(who, you.getEyePosition());
                        long now2 = world3.getGameTime();
                        if (this.throwNotLater > 0L) {
                            if (now2 < this.throwNotEarly || now2 < this.throwNotLater && who.bubble().say()) {
                                return;
                            }

                            this.throwNotLater = 0L;
                        } else if (who.bubble().say()) {
                            return;
                        }

                        boolean up = you.getY() - who.getY() > 1.0;
                        if (up && this.carryFirewood(who) && !Toss.mayUp(who, you.position())) {
                            this.fromAfar = false;
                            this.descent2(who, world3, r2, you);
                        } else {
                            if (!this.willSayGiving) {
                                this.willSayGiving = true;
                                ResourceLocation what = this.whatSay(who, r2, up);
                                this.fromAfar = false;
                                if (what != null && Remark.say2(who, what, this)) {
                                    this.throwNotEarly = now2 + 20L;
                                    this.throwNotLater = now2 + 40L;
                                    return;
                                }
                            }

                            List<ItemStack> own = deferredOwn(who, r2);
                            int throwName = up ? this.throwUp(who, you) : this.throwYouDat(who, you);
                            returnOwn(who, own);
                            if (up && throwName == 0 && this.carryFirewood(who)) {
                                this.descent2(who, world3, r2, you);
                            } else {
                                this.upThrow = up && throwName > 0;
                                McFriend.LOGGER
                                    .info(
                                        "Боря: дрова — отдал тебе {} шт. ({}/{}, {})",
                                        new Object[]{throwName, r2.chopped, r2.howMany, r2.throwName.isEmpty() ? "всё" : r2.throwName}
                                    );
                                if (throwName != 0) {
                                    this.throwIn = world3.getGameTime();
                                    this.youWhereThrow = you.position();
                                } else if (r2.pillarTowardYou && !r2.pillar2.isEmpty()) {
                                    r2.step2 = Request.Step.DESCENT;
                                } else {
                                    this.ready(who, r2, true);
                                }
                            }
                        }
                    }
                } else {
                    this.towardYouDatLower = null;
                    if (r2.pillarTowardYou && !r2.pillar2.isEmpty()) {
                        r2.step2 = Request.Step.DESCENT;
                    } else {
                        r2.pillarTowardYou = false;
                        r2.step2 = who.home().home() != null ? Request.Step.CHEST : Request.Step.AT_MET;
                        r2.waitDescentTo = -1L;
                    }
                }
            } else {
                this.ended = true;
            }
        } else {
            this.ended = true;
        }
    }

    private ResourceLocation whatSay(BoryaEntity who, Request r2, boolean youHigher) {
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

        if ("за мной".equals(r2.throwName)) {
            return this.carryFirewood(who) ? Lines.FIREWOOD_HOLD : null;
        }

        if ("нет деревьев".equals(r2.throwName)) {
            return Lines.FIREWOOD_MORE_NO;
        }

        return switch (r2.throwName) {
            case "хватит", "не надо" -> Lines.FIREWOOD_GRIP;
            case "устал" -> Tiredness.tired(who) ? Lines.FIREWOOD_TIRED : Lines.FIREWOOD_SLEPT_WELL;
            case "дождь" -> Lines.FIREWOOD_RAIN_HOLD;
            case "укрытие" -> Lines.FIREWOOD_SHELTERED_HOLD;
            case "из сундука" -> Lines.FIREWOOD_FROM_CHEST;
            default -> r2.help ? Lines.FIREWOOD_HELP_HOLD : Lines.FIREWOOD_HOLD;
        };
    }

    private int throwUp(BoryaEntity who, ServerPlayer you) {
        Container sack = who.bag();
        int all2 = 0;

        for (int i = 0; i < sack.getContainerSize(); i++) {
            ItemStack s = sack.getItem(i);
            if (!s.isEmpty() && fallenWithTree(s)) {
                ItemEntity e = Toss.up(who, s, you.position());
                if (e == null) {
                    break;
                }

                sack.setItem(i, ItemStack.EMPTY);
                all2 += s.getCount();
                this.throwName3.add(e);
            }
        }

        return all2;
    }

    private void descent2(BoryaEntity who, ServerLevel world3, Request r2, ServerPlayer you) {
        r2.waitDescent = true;
        r2.waitDescentTo = world3.getGameTime() + 1200L;
        this.willReachIn = world3.getGameTime() + 40L;
        this.lookOnPrep(who, you);
        Remark.say2(who, Lines.FIREWOOD_DESCENT, this);
        McFriend.LOGGER.info("Боря: дрова — тебе наверх не докинуть: «спускайся», жду минуту");
    }

    private boolean alongWillReachTimeN(BoryaEntity who, ServerLevel world3, BlockPos whereTo, double nearest) {
        double dx = who.getX() - (whereTo.getX() + 0.5);
        double dz = who.getZ() - (whereTo.getZ() + 0.5);
        if (Math.hypot(dx, dz) <= nearest && Math.abs(who.getY() - whereTo.getY()) < 2.5) {
            return true;
        }

        boolean go2 = this.trip >= 0 && who.trip() == this.trip;
        if (!go2 && world3.getGameTime() >= this.willReachIn) {
            this.willReachIn = world3.getGameTime() + 40L;
            this.sentOff2(who, whereTo);
        }

        return false;
    }

    private boolean notAlongWillReach(BoryaEntity who, ServerLevel world3, ServerPlayer you) {
        double far = Math.hypot(you.getX() - who.getX(), you.getZ() - who.getZ());
        if (!(far > 5.0) && who.onGround() && !who.water().crumples() && "НЕТ".equals(who.water().onPrepShore())) {
            if (this.nearbyWith < 0L) {
                this.nearbyWith = world3.getGameTime();
            }

            long nearby = world3.getGameTime() - this.nearbyWith;
            boolean stands = this.standsOnPrepPlace(who, world3, 20);
            if (nearby >= 20L && (stands || nearby >= 100L)) {
                McFriend.LOGGER.info("Боря: дрова — ближе к тебе не подойти, бросаю отсюда ({} бл)", String.format("%.1f", far));
                return true;
            } else {
                return false;
            }
        } else {
            this.nearbyWith = -1L;
            return false;
        }
    }

    private boolean standsOnPrepPlace(BoryaEntity who, ServerLevel world3, int tick2) {
        long now2 = world3.getGameTime();
        boolean inARow = this.standsTick == now2 - 1L;
        this.standsTick = now2;
        if (!who.water().crumples() && inARow && who.onGround() && this.standsWhere != null && !(who.position().distanceTo(this.standsWhere) > 0.5)) {
            return now2 - this.standsWith >= tick2;
        }

        this.standsWith = now2;
        this.standsWhere = who.position();
        return false;
    }

    private static boolean deadEnd(BoryaEntity who) {
        return true;
    }

    private void towardYouDatOrChest(BoryaEntity who, ServerLevel world3, Request r2, ServerPlayer you) {
        this.standsTick = -1L;
        if (r2.pastYouDat) {
            McFriend.LOGGER.info("Боря: дрова — до тебя всё ещё не дойти: ношу с собой, попробую позже");
            this.carryItWithSelf(world3, r2);
        } else if (r2.pillarTowardYou) {
            this.notLeftPlacePillar(who, world3, r2, "с крыши к тебе не дойти");
        } else {
            BlockPos lower = placeForPillar(world3, who, you);
            int height = lower == null ? 0 : you.blockPosition().getY() - lower.getY();
            int block = howManyNotLog(who);
            if (lower != null && block >= height) {
                McFriend.LOGGER
                    .info(
                        "Боря: дрова — до тебя не дойти ({} бл): ставлю столб к тебе у {}, высота {}, блоков {}",
                        new Object[]{Math.round(you.distanceTo(who)), lower.toShortString(), height, block}
                    );
                r2.pillarTowardYou = true;
                this.towardYouDatLower = lower;
                this.towardYouDatTop = you.blockPosition().getY();
            } else {
                McFriend.LOGGER
                    .info(
                        "Боря: дрова — до тебя не дойти ({} бл), столб не поставить ({}): {}",
                        new Object[]{
                            Math.round(you.distanceTo(who)),
                            lower == null ? "негде" : "блоков " + block + " из " + height,
                            who.home().home() != null ? "несу в сундук" : "ношу с собой"
                        }
                    );
                r2.pastYouDat = true;
                this.inChestOrWithSelf(who, world3, r2);
            }
        }
    }

    private boolean pillarTowardYou(BoryaEntity who, ServerLevel world3, Request r2, ServerPlayer you) {
        if (you.blockPosition().getY() < this.towardYouDatTop) {
            McFriend.LOGGER.info("Боря: дрова — ты спустился: столб к тебе не нужен");
            this.towardYouDatLower = null;
            if (r2.pillar2.isEmpty()) {
                r2.pillarTowardYou = false;
            } else {
                r2.step2 = Request.Step.DESCENT;
            }

            return false;
        } else {
            if (this.jumpWith != null) {
                this.jump(who, world3, r2);
                return false;
            }

            BlockPos feet = who.blockPosition();
            boolean onPrepPillar2 = r2.pillar2.contains(feet.below());
            if (onPrepPillar2 && feet.getY() >= this.towardYouDatTop) {
                McFriend.LOGGER.info("Боря: дрова — столб к тебе: поднялся ({} бл), иду к тебе", r2.pillar2.size());
                this.towardYouDatLower = null;
                this.standsTick = -1L;
                return true;
            }

            if (onPrepPillar2 || feet.getX() == this.towardYouDatLower.getX() && feet.getZ() == this.towardYouDatLower.getZ()) {
                who.stop();
                this.trip = -1;
                if (!this.beganJump(who, world3, r2)) {
                    this.notLeftPlacePillar(who, world3, r2, thanPlaces(who, false).isEmpty() ? "блоки кончились" : "выше не подняться");
                }

                return false;
            } else if (this.standsOnPrepPlace(who, world3, 80) && deadEnd(who)) {
                this.notLeftPlacePillar(who, world3, r2, "до подножия не дойти");
                return false;
            } else {
                this.alongWillReach(who, this.towardYouDatLower, 0.3);
                return false;
            }
        }
    }

    private void notLeftPlacePillar(BoryaEntity who, ServerLevel world3, Request r2, String whySo) {
        McFriend.LOGGER
            .info(
                "Боря: дрова — столб к тебе не вышел ({}): {}",
                whySo,
                r2.pillar2.isEmpty() ? (who.home().home() != null ? "несу в сундук" : "ношу с собой") : "разбираю"
            );
        this.towardYouDatLower = null;
        r2.pastYouDat = true;
        if (!r2.pillar2.isEmpty()) {
            r2.step2 = Request.Step.DESCENT;
        } else {
            r2.pillarTowardYou = false;
            this.inChestOrWithSelf(who, world3, r2);
        }
    }

    private void inChestOrWithSelf(BoryaEntity who, ServerLevel world3, Request r2) {
        if (who.home().home() != null) {
            r2.step2 = Request.Step.CHEST;
        } else {
            this.carryItWithSelf(world3, r2);
        }
    }

    private void carryItWithSelf(ServerLevel world3, Request r2) {
        r2.step2 = Request.Step.AT_MET;
        r2.notEarly = world3.getGameTime() + 400L;
        this.ended = true;
    }

    static BlockPos placeForPillar(ServerLevel world3, BoryaEntity who, ServerPlayer you) {
        BlockPos b = who.blockPosition();
        int top = you.blockPosition().getY();
        BlockPos best = null;
        double cheaper = Double.MAX_VALUE;

        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                for (int dy = 2; dy >= -2; dy--) {
                    BlockPos lower = b.offset(dx, dy, dz);
                    if (gettingUp(world3, lower)) {
                        int height = top - lower.getY();
                        if (height >= 1 && height <= 16 && empty(world3, lower, top + 1) && existsRoof(world3, lower.atY(top))) {
                            double price = height * 2.0 + Math.hypot(dx, dz) + 0.5 * Math.hypot(you.getX() - lower.getX() - 0.5, you.getZ() - lower.getZ() - 0.5);
                            if (price < cheaper) {
                                cheaper = price;
                                best = lower.immutable();
                            }
                        }
                        break;
                    }
                }
            }
        }

        return best;
    }

    private static boolean gettingUp(ServerLevel world3, BlockPos feet) {
        BlockPos under = feet.below();
        return world3.getBlockState(under).isFaceSturdy(world3, under, Direction.UP) && passageWay(world3, feet) && passageWay(world3, feet.above());
    }

    private static boolean passageWay(ServerLevel world3, BlockPos p) {
        BlockState s = world3.getBlockState(p);
        return s.getCollisionShape(world3, p).isEmpty() && s.getFluidState().isEmpty();
    }

    private static boolean empty(ServerLevel world3, BlockPos lower, int toY) {
        for (int y = lower.getY(); y <= toY; y++) {
            if (!passageWay(world3, lower.atY(y))) {
                return false;
            }
        }

        return true;
    }

    private static boolean existsRoof(ServerLevel world3, BlockPos top) {
        for (Direction toward : Plane.HORIZONTAL) {
            if (gettingUp(world3, top.relative(toward))) {
                return true;
            }
        }

        return false;
    }

    private boolean carryFirewood(BoryaEntity who) {
        return carryYour(who, who.firewood()) > 0;
    }

    private static boolean fitsWhatCarry(BoryaEntity who, ServerPlayer you) {
        if (carryYour(who, who.firewood()) <= 0) {
            return false;
        }

        for (int i = 0; i < who.bag().getContainerSize(); i++) {
            ItemStack s = who.bag().getItem(i);
            if (!s.isEmpty() && fallenWithTree(s) && fits(you, s)) {
                return true;
            }
        }

        return false;
    }

    private static boolean fits(ServerPlayer you, ItemStack s) {
        return you.getInventory().getFreeSlot() >= 0 || you.getInventory().getSlotWithRemainingSpace(s) >= 0;
    }

    private int throwYouDat(BoryaEntity who, ServerPlayer you) {
        Container sack = who.bag();
        int all2 = 0;

        for (int i = 0; i < sack.getContainerSize(); i++) {
            ItemStack s = sack.getItem(i);
            if (!s.isEmpty() && fallenWithTree(s)) {
                ItemStack inHand = s.copy();
                sack.setItem(i, ItemStack.EMPTY);
                all2 += inHand.getCount();
                ItemEntity e = Toss.underFeet(who, inHand, you.position());
                if (e != null) {
                    this.throwName3.add(e);
                }
            }
        }

        return all2;
    }

    private void ready(BoryaEntity who, Request r2, boolean clean) {
        if (r2.behindMe) {
            who.flip("ходить за мной", true);
        }

        who.firewood(null);
        this.ended = true;
        McFriend.LOGGER.info("Боря: дрова — просьба кончилась{}", clean ? "" : " (не всё ты поднял)");
    }

    private boolean steppedToHome(BoryaEntity who, ServerLevel world3, HomeMemory.Home home) {
        double offFromHome2 = Math.hypot(who.getX() - home.x(), who.getZ() - home.z());
        if (!(offFromHome2 <= 4.0) && !BoryaBed.inHome(home, who.blockPosition())) {
            if (this.homeTripWire >= 0 && who.trip() == this.homeTripWire) {
                return false;
            }

            if (this.homeTripWire >= 0 && offFromHome2 <= 16.0) {
                this.homeTripWire = -1;
                return true;
            }

            if (world3.getGameTime() >= this.homeNotEarly) {
                this.homeSentOff++;
                this.homeNotEarly = world3.getGameTime() + 40L;
                this.homeTripWire = this.sentOff2(who, BlockPos.containing(home.x(), home.lower(), home.z())) ? who.trip() : -1;
            }

            return false;
        } else {
            this.homeTripWire = -1;
            return true;
        }
    }

    private void inChest(BoryaEntity who, ServerLevel world3, Request r2) {
        HomeMemory.Home home = who.home().home();
        if (r2.oneself) {
            this.homeOneself(who, world3, r2);
        } else if (home == null) {
            r2.step2 = Request.Step.AT_MET;
        } else {
            ServerPlayer you = whomDat(who, world3, r2);
            if (!r2.pastYouDat && !"дождь".equals(r2.throwName) && (this.chestWhereTo == null || this.chestStep == 0) && you != null && you.distanceTo(who) <= 60.0) {
                McFriend.LOGGER.info("Боря: дрова — нёс в сундук, а ты в {} бл: несу тебе", Math.round(you.distanceTo(who)));
                this.chestWhereTo = null;
                r2.step2 = Request.Step.FROM_GIVE;
            } else if (!r2.pastYouDat && you != null && BoryaBed.inHome(home, you.blockPosition()) && you.distanceTo(who) <= 60.0) {
                r2.step2 = Request.Step.FROM_GIVE;
            } else {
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

                    this.chestWhereTo = chestInHome(world3, home, who);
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
                        if (this.standsOnPrepPlace(who, world3, 80) && deadEnd(who)) {
                            McFriend.LOGGER.info("Боря: дрова — до сундука у {} не дойти: ношу с собой", this.chestWhereTo.toShortString());
                            this.chestWhereTo = null;
                            this.carryItWithSelf(world3, r2);
                        }
                    } else {
                        who.stop();
                        this.look2(who, Vec3.atCenterOf(this.chestWhereTo));
                        Box.open(world3, this.chestWhereTo);
                        this.chestStep = 1;
                        this.pauseTo = world3.getGameTime() + 10L;
                    }
                } else if (this.chestStep == 1) {
                    Container boxN = Box.at(world3, this.chestWhereTo);
                    List<ItemStack> own = deferredOwn(who, r2);
                    int log = boxN == null ? 0 : Box.move(who.bag(), boxN, s -> s.is(ItemTags.LOGS), Integer.MAX_VALUE);
                    if (boxN != null) {
                        Box.move(who.bag(), boxN, Wood::fallenWithTree, Integer.MAX_VALUE);
                    }

                    returnOwn(who, own);
                    who.swing(InteractionHand.MAIN_HAND);
                    r2.chest = this.chestWhereTo;
                    r2.inChest += log;
                    this.chestStep = 2;
                    this.pauseTo = world3.getGameTime() + 10L;
                    McFriend.LOGGER.info("Боря: дрова — положил в сундук {} брёвен у {}", log, this.chestWhereTo.toShortString());
                } else {
                    Box.close(world3, this.chestWhereTo);
                    this.chestWhereTo = null;
                    if (r2.behindMe) {
                        who.flip("ходить за мной", true);
                        r2.behindMe = false;
                    }

                    r2.step2 = r2.inChest > 0 ? Request.Step.REPORT : Request.Step.AT_MET;
                    r2.question = "";
                    this.ended = true;
                }
            }
        }
    }

    static BlockPos chestInHome(ServerLevel world3, HomeMemory.Home home, BoryaEntity who) {
        BlockPos best2 = null;
        double nearest = Double.MAX_VALUE;
        int cx = (int)Math.floor(home.x());
        int cz = (int)Math.floor(home.z());
        int saw = 0;
        int out = 0;

        for (BlockPos p : BlockPos.betweenClosed(cx - 24, home.lower() - 1, cz - 24, cx + 24, home.top() + 1, cz + 24)) {
            BlockState s = world3.getBlockState(p);
            if ((s.getBlock() instanceof ChestBlock || s.getBlock() instanceof BarrelBlock) && !Box.trapped(world3, p)) {
                saw++;
                if (!BoryaBed.inHome(home, p)) {
                    out++;
                } else {
                    Container boxN = Box.at(world3, p);
                    if (boxN != null && existsPlace(boxN, who.bag())) {
                        double d = p.distSqr(who.blockPosition());
                        if (d < nearest) {
                            best2 = p.immutable();
                            nearest = d;
                        }
                    }
                }
            }
        }

        if (best2 == null) {
            McFriend.LOGGER
                .info(
                    "Боря: дрова — сундуков у дома {}, вне дома {}; дом {}–{} по высоте, середина {}, {}",
                    new Object[]{saw, out, home.lower(), home.top(), String.format("%.1f", home.x()), String.format("%.1f", home.z())}
                );
        }

        return best2;
    }

    static boolean existsPlace(Container boxN, Container sack) {
        for (int j = 0; j < sack.getContainerSize(); j++) {
            ItemStack log = sack.getItem(j);
            if (!log.isEmpty() && log.is(ItemTags.LOGS)) {
                for (int i = 0; i < boxN.getContainerSize(); i++) {
                    ItemStack s = boxN.getItem(i);
                    if (s.isEmpty() || ItemStack.isSameItemSameTags(s, log) && s.getCount() < s.getMaxStackSize()) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private void report(BoryaEntity who, ServerLevel world3, Request r2) {
        ServerPlayer you = whomDat(who, world3, r2);
        if (you == null) {
            this.ended = true;
        } else if ("отдай".equals(r2.answer)) {
            this.fromChest(who, world3, r2);
        } else if ("пусть".equals(r2.answer)) {
            if (this.glanceIn == 2 && r2.chest != null) {
                Box.close(world3, r2.chest);
            }

            McFriend.LOGGER.info("Боря: дрова — пусть лежит в сундуке");
            who.firewood(null);
            this.ended = true;
        } else if (!"сундук".equals(r2.question)) {
            if (you.distanceTo(who) > 60.0) {
                this.ended = true;
            } else if (!this.alongWillReach(who, you.blockPosition(), 3.5)) {
                if (this.standsOnPrepPlace(who, world3, 40) && deadEnd(who)) {
                    McFriend.LOGGER.info("Боря: дрова — сказать про сундук: до тебя не дойти, скажу позже");
                    r2.notEarly = world3.getGameTime() + 400L;
                    this.ended = true;
                }
            } else if (this.sawYouDat(who, you)) {
                who.stop();
                Remark.say2(who, Lines.FIREWOOD_IN_CHEST, this);
                McFriend.LOGGER.info("Боря: дрова — сообщил, что сложил в сундук, и закончил");
                who.firewood(null);
                this.ended = true;
            }
        } else if (this.glanceIn != 0) {
            this.glanceIn(who, world3, r2, you);
        } else {
            this.look2(who, you.getEyePosition());
            if (world3.getGameTime() % 10L == 0L && this.youTake(world3, r2, you)) {
                McFriend.LOGGER.info("Боря: дрова — ты брал из сундука, пока я спрашивал: загляну");
                this.releaseGaze(who);
                this.glanceIn = 1;
            } else {
                if (world3.getGameTime() > r2.waitTo) {
                    who.firewood(null);
                    this.ended = true;
                }
            }
        }
    }

    private static int logIntoChest(ServerLevel world3, Request r2) {
        Container boxN = r2.chest == null ? null : Box.at(world3, r2.chest);
        if (boxN == null) {
            return -1;
        }

        int all2 = 0;

        for (int i = 0; i < boxN.getContainerSize(); i++) {
            if (boxN.getItem(i).is(ItemTags.LOGS)) {
                all2 += boxN.getItem(i).getCount();
            }
        }

        return all2;
    }

    private boolean youTake(ServerLevel world3, Request r2, ServerPlayer you) {
        if (r2.chest != null && this.lyingAtQuestion >= 0 && !(you.distanceToSqr(Vec3.atCenterOf(r2.chest)) > 25.0)) {
            int now2 = logIntoChest(world3, r2);
            return now2 >= 0 && now2 < this.lyingAtQuestion;
        } else {
            return false;
        }
    }

    private void glanceIn(BoryaEntity who, ServerLevel world3, Request r2, ServerPlayer you) {
        switch (this.glanceIn) {
            case 1:
                if (r2.chest == null || Box.at(world3, r2.chest) == null) {
                    this.glanceIn = 0;
                    return;
                }

                if (!this.alongWillReach(who, r2.chest, 1.8)) {
                    return;
                }

                who.stop();
                Box.open(world3, r2.chest);
                this.look2(who, Vec3.atCenterOf(r2.chest));
                this.glanceIn = 2;
                this.pauseTo = world3.getGameTime() + 10L;
                break;
            case 2:
                Box.close(world3, r2.chest);
                int remained = logIntoChest(world3, r2);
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
            case 3:
                this.emptyTowardYou(who, world3, you);
                break;
            default:
                this.glanceIn = 0;
        }
    }

    private void emptyTowardYou(BoryaEntity who, ServerLevel world3, ServerPlayer you) {
        long now2 = world3.getGameTime();
        if (this.emptyGoWith < 0L) {
            this.emptyGoWith = now2;
        }

        if (you == null || !(you.distanceTo(who) > 3.5) || now2 - this.emptyGoWith >= 400L || this.alongWillReach(who, you.blockPosition(), 3.5)) {
            who.stop();
            if (you != null) {
                this.look2(who, you.getEyePosition());
            }

            McFriend.LOGGER.info("Боря: дрова — сундук пуст, сказал тебе");
            Remark.say2(who, Lines.FIREWOOD_YOU_TOOK_AWAY, this);
            who.firewood(null);
            this.ended = true;
            this.emptyGoWith = -1L;
            this.glanceIn = 0;
        }
    }

    private void fromChest(BoryaEntity who, ServerLevel world3, Request r2) {
        if (this.chestStep == 13) {
            this.emptyTowardYou(who, world3, whomDat(who, world3, r2));
            if (this.ended) {
                this.chestStep = 0;
            }
        } else if (r2.chest == null) {
            r2.step2 = Request.Step.FROM_GIVE;
        } else {
            if (this.chestStep < 10) {
                this.chestStep = 10;
                this.releaseGaze(who);
            }

            if (this.chestStep == 10) {
                if (this.alongWillReach(who, r2.chest, 1.8)) {
                    who.stop();
                    Box.open(world3, r2.chest);
                    this.look2(who, Vec3.atCenterOf(r2.chest));
                    this.chestStep = 11;
                    this.pauseTo = world3.getGameTime() + 10L;
                }
            } else if (this.chestStep == 11) {
                Container boxN = Box.at(world3, r2.chest);
                int take = boxN == null ? 0 : Box.move(boxN, who.bag(), s -> s.is(ItemTags.LOGS), r2.inChest);
                who.swing(InteractionHand.MAIN_HAND);
                McFriend.LOGGER.info("Боря: дрова — взял из сундука {} брёвен", take);
                if (take == 0) {
                    Box.close(world3, r2.chest);
                    this.chestStep = 13;
                    this.emptyGoWith = -1L;
                    McFriend.LOGGER.info("Боря: дрова — пришёл к сундуку, а там пусто: иду сказать тебе");
                } else {
                    this.chestStep = 12;
                    this.pauseTo = world3.getGameTime() + 10L;
                }
            } else {
                Box.close(world3, r2.chest);
                r2.chest = null;
                r2.inChest = 0;
                r2.answer = "";
                r2.question = "";
                r2.throwName = "из сундука";
                r2.step2 = Request.Step.FROM_GIVE;
                this.chestStep = 0;
            }
        }
    }

    private void hid(BoryaEntity who, ServerLevel world3, Request r2) {
        ServerPlayer you = whomDat(who, world3, r2);
        if (you != null && you.distanceTo(who) <= 6.0) {
            r2.throwName = "укрытие";
            r2.step2 = Request.Step.FROM_GIVE;
        } else if (!rain(world3, who) && !world3.isRaining()) {
            r2.throwName = "дождь";
            r2.step2 = this.whereToCarry(who, world3, r2) == Request.Step.HID ? Request.Step.FROM_GIVE : this.whereToCarry(who, world3, r2);
            this.sheltered2 = null;
        } else {
            if (this.sheltered2 == null) {
                this.sheltered2 = whereDry(world3, who);
                if (this.sheltered2 == null) {
                    return;
                }

                Remark.say2(who, Lines.FIREWOOD_HID, this);
            }

            this.alongWillReach(who, this.sheltered2, 0.8);
        }
    }

    static BlockPos whereDry(ServerLevel world3, BoryaEntity who) {
        BlockPos best2 = null;
        double nearest = Double.MAX_VALUE;
        int growth = (int)Math.ceil(who.getBbHeight());

        for (BlockPos p : BlockPos.betweenClosed(who.blockPosition().offset(-12, -3, -12), who.blockPosition().offset(12, 3, 12))) {
            if (!world3.isRainingAt(p.above(growth)) && !world3.canSeeSky(p.above(growth)) && mayStands(world3, p, growth)) {
                double d = p.distSqr(who.blockPosition());
                if (d < nearest) {
                    best2 = p.immutable();
                    nearest = d;
                }
            }
        }

        return best2;
    }

    private boolean sawYouDat(BoryaEntity who, Player you) {
        if (Sights.sawYouDat(who, you)) {
            return true;
        }

        BlockPos fromWhere = Sights.fromWhereSaw(who, you);
        if (fromWhere != null) {
            this.alongWillReach(who, fromWhere, 1.0);
        }

        return false;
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
            this.sentOff2(who, whereTo);
        }

        return false;
    }

    private boolean sentOff2(BoryaEntity who, BlockPos whereTo) {
        who.swimming(true);
        who.hurry(true);
        if (!who.sendTo(whereTo)) {
            return false;
        }

        this.trip = who.trip();
        this.sentOff = whereTo.immutable();
        return true;
    }

    static ServerPlayer player(ServerLevel world3, Request r2) {
        return r2.whose != null && world3.getPlayerByUUID(r2.whose) instanceof ServerPlayer p && p.isAlive() ? p : null;
    }

    private static ServerPlayer whomDat(BoryaEntity who, ServerLevel world3, Request r2) {
        return who.mine().youUnreachable() ? null : player(world3, r2);
    }
}
