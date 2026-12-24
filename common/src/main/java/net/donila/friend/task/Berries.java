package net.donila.friend.task;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.food.Food;
import net.donila.friend.meter.Meter;
import net.donila.friend.mind.Settings;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.CaveVines;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;

public final class Berries implements Task {
    static final int RANK = 11;
    static final int VINE_FAR = 8;
    static final double WILL_REACH_FOR = 2.6;
    static final int LONG = 800;
    static final int THEN_TIME_N_FROM = 3;
    static final int PILLAR_TO = 6;
    static final long NOT_TOOK_OUT_TICK = 1200L;
    private static final Map<BlockPos, Long> NOT_TOOK_OUT = new HashMap<>();
    private Berries.Step step2 = Berries.Step.GO;
    private BlockPos vine;
    private Player you;
    private int with;
    private final Parcel parcel = new Parcel();
    private int trip = -1;
    private boolean firstTime;
    private boolean askedQuestion;
    private boolean willGlow;
    private boolean ate2;
    private boolean ended;
    private Pillar pillar2;
    private BlockPos lower;
    private int ate;
    private boolean food;
    private int onPrepTop;
    static final int ON_PREP_TOP = 15;
    static final int LIFTS_TICK = 160;
    static final double LIFTS_FAR = 6.0;
    static final String WANTED = "ягоды";
    private long knockedIn = -1L;
    private long liftsWith = -1L;
    private boolean berryDown;
    private ItemStack inSack = ItemStack.EMPTY;
    private ItemStack costume = ItemStack.EMPTY;
    private boolean inHand;
    private int wait;
    private int pause;
    private int chew;
    private int chew2;
    private static final Map<BoryaEntity, long[]> NEARBY = new WeakHashMap<>();
    private int searchIn = -1073741824;
    private boolean found2;

    @Override
    public String name() {
        return "рвёт ягоды";
    }

    @Override
    public String doing() {
        return switch (this.step2) {
            case GO -> "идёт к ягодам";
            case BUILDING -> "строит столб к ягодам";
            case DASHED -> this.ate2 ? "съел ягоду" : "рвёт";
            case PICKS_UP -> "поднимает ягоду";
            case CHEW -> "жуёт ягоду";
            case TAKES_APART -> "разбирает столб";
        };
    }

    @Override
    public int rank() {
        return 11;
    }

    static boolean firstTime(BoryaEntity who) {
        return who.met().met2(Lines.MINE_BERRY_WHAT) == 0;
    }

    static boolean hunger(BoryaEntity who) {
        double sated = Eat.satiety(who);
        return sated < 5.0 && Eat.choice(who, sated).isEmpty();
    }

    static boolean hungerTowardBerries(BoryaEntity who, ServerLevel world3) {
        if (hunger(who) && Cramped.underGround(world3, who.blockPosition())) {
            long[] was = NEARBY.get(who);
            if (was != null && who.tickCount - was[0] < 10L && who.tickCount >= was[0]) {
                return was[1] != 0L;
            }

            boolean exists = vine(world3, who) != null;
            NEARBY.put(who, new long[]{who.tickCount, exists ? 1L : 0L});
            return exists;
        } else {
            return false;
        }
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.tasks().current() == this) {
            return !this.ended;
        } else if (!(who.level() instanceof ServerLevel world3 && Cramped.underGround(world3, who.blockPosition()) && Underground.free(who))) {
            return false;
        } else {
            if (Lines.MINE_LUSH.equals(Underground.cave(world3, who.blockPosition())) && who.met().met2(Lines.MINE_LUSH) == 0) {
                return false;
            }

            Player you = Underground.you(who);
            boolean tryName = firstTime(who) && you != null && who.distanceTo(you) <= 8.0;
            if (!tryName && !hunger(who)) {
                return false;
            }

            if (who.tickCount - this.searchIn >= 10 || who.tickCount < this.searchIn) {
                this.searchIn = who.tickCount;
                this.found2 = vine(world3, who) != null;
            }

            return this.found2;
        }
    }

    static BlockPos vine(ServerLevel world3, BoryaEntity who) {
        long now2 = world3.getGameTime();
        NOT_TOOK_OUT.values().removeIf(to -> to <= now2);
        BlockPos ya = who.blockPosition();
        Vec3 eye2 = who.getEyePosition();
        BlockPos best = null;
        double nearest = Double.MAX_VALUE;

        for (BlockPos toward : BlockPos.betweenClosed(ya.offset(-8, -2, -8), ya.offset(8, 9, 8))) {
            BlockState what = world3.getBlockState(toward);
            if (what.getBlock() instanceof CaveVines && CaveVines.hasGlowBerries(what) && !NOT_TOOK_OUT.containsKey(toward)) {
                Vec3 berry = Vec3.atCenterOf(toward);
                double far = berry.distanceToSqr(eye2);
                if (!(far >= nearest) && world3.clip(new ClipContext(eye2, berry, Block.COLLIDER, Fluid.NONE, who)).getType() == Type.MISS) {
                    nearest = far;
                    best = toward.immutable();
                }
            }
        }

        return best;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.vine = who.level() instanceof ServerLevel world3 ? vine(world3, who) : null;
        this.you = Underground.you(who);
        this.with = who.tickCount;
        this.firstTime = firstTime(who);
        this.food = hunger(who);
        this.ate = 0;
        this.ended = this.vine == null;
        this.towardVine();
        if (this.ended) {
            this.found2 = false;
            this.searchIn = who.tickCount;
        }

        if (!this.ended) {
            who.building3(true);
            who.digBehindBlock(true);
            McFriend.LOGGER.info("Боря: под землёй {} — рву светящиеся ягоды, {}", this.firstTime ? "впервые вижу" : "голоден", this.vine.toShortString());
        }
    }

    private void towardVine() {
        this.step2 = Berries.Step.GO;
        this.parcel.reset();
        this.trip = -1;
        this.askedQuestion = false;
        this.willGlow = false;
        this.ate2 = false;
        this.lower = null;
        this.onPrepTop = 0;
        this.knockedIn = -1L;
        this.liftsWith = -1L;
        this.berryDown = false;
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!this.ended && who.level() instanceof ServerLevel world3) {
            if (who.tickCount - this.with > 800 && this.step2 != Berries.Step.TAKES_APART) {
                this.food = false;
                if (this.pillar2 != null) {
                    this.step2 = Berries.Step.TAKES_APART;
                } else {
                    this.ended = true;
                }
            } else if (this.step2 == Berries.Step.TAKES_APART) {
                if (this.pillar2 == null || this.pillar2.takesApart(who, world3)) {
                    this.pillar2 = null;
                    if (this.berryDown) {
                        this.berryDown = false;
                        this.step2 = Berries.Step.PICKS_UP;
                        this.liftsWith = world3.getGameTime();
                        return;
                    }

                    this.far2(who, world3);
                }
            } else if (this.ate2) {
                if (!who.bubble().my(this)) {
                    this.climbedDownOr(who, world3);
                }
            } else if (this.step2 == Berries.Step.PICKS_UP) {
                this.picksUp(who, world3);
            } else if (this.step2 == Berries.Step.CHEW) {
                this.chew2(who, world3);
            } else if (this.firstTime && this.you != null && who.distanceTo(this.you) > 8.0 && !who.bubble().my(this)) {
                McFriend.LOGGER.info("Боря: ягоды впервые — ты в {} бл, бросаю, иду к тебе", String.format(Locale.ROOT, "%.0f", who.distanceTo(this.you)));
                this.throwName2(who, world3);
            } else {
                BlockState what = world3.getBlockState(this.vine);
                if (what.getBlock() instanceof CaveVines && CaveVines.hasGlowBerries(what)) {
                    Vec3 berry = Vec3.atCenterOf(this.vine);
                    Gaze.eye3(who, berry);
                    if (who.getEyePosition().distanceTo(berry) <= 2.6 && (this.step2 != Berries.Step.BUILDING || who.onGround())) {
                        this.dashed(who, world3, what);
                    } else if (this.step2 == Berries.Step.BUILDING) {
                        if (this.pillar2.ready()) {
                            this.pillar2.hold(who);
                            if (++this.onPrepTop > 15) {
                                this.cannotReach2(who, world3, "достроил столб, а не дотянуться");
                            }
                        } else if (!this.pillar2.building3(who, world3)) {
                            this.cannotReach2(who, world3, "столб не строится");
                        }
                    } else if (this.parcel.timeTo(who, berry, 1.5)) {
                        this.parcel.noteDown(who);
                        BlockPos toward = this.lower == null ? this.whereGettingUp(world3, who) : null;
                        if (toward != null && who.sendTo(toward)) {
                            this.trip = who.trip();
                            this.parcel.sentOff(who, berry);
                        } else {
                            if (this.lower == null) {
                                this.lower = this.underVine(world3, who);
                                if (this.lower == null) {
                                    this.cannotReach2(who, world3, "под лозой встать негде");
                                    return;
                                }
                            }

                            if (who.blockPosition().equals(this.lower) && who.onGround()) {
                                int height = Mth.ceil(this.vine.getY() + 0.5 - 2.3000000000000003 - (this.lower.getY() + who.getEyeHeight()));
                                this.pillar2 = height > 6 ? null : Pillar.up(who, world3, Math.max(1, height));
                                if (this.pillar2 == null) {
                                    this.cannotReach2(who, world3, height > 6 ? "высоко, столб в " + height : "столб не поставить");
                                } else {
                                    who.stop();
                                    this.step2 = Berries.Step.BUILDING;
                                    McFriend.LOGGER.info("Боря: ягоды высоко — строю столб в {} под лозой, {}", height, this.lower.toShortString());
                                }
                            } else if (!who.sendTo(this.lower)) {
                                this.cannotReach2(who, world3, "под лозу не дойти");
                            } else {
                                this.trip = who.trip();
                                this.parcel.sentOff(who, berry);
                            }
                        }
                    }
                } else {
                    this.climbedDownOr(who, world3);
                }
            }
        }
    }

    private void dashed(BoryaEntity who, ServerLevel world3, BlockState what) {
        if (this.step2 == Berries.Step.BUILDING && this.pillar2 != null) {
            this.pillar2.hold(who);
        } else {
            who.stop();
        }

        if (!this.askedQuestion) {
            this.askedQuestion = true;
            if (firstTime(who)) {
                this.willGlow = who.getRandom().nextInt(6) == 0;
                Set<String> mark2 = this.willGlow ? Set.of("засвечусь") : Set.of();
                if (Remark.say2(who, Lines.MINE_BERRY_WHAT, this, mark2, mark2)) {
                    return;
                }

                this.willGlow = false;
            }
        }

        if (!who.bubble().my(this)) {
            this.withBeat(world3, who, what);
        }
    }

    private void climbedDownOr(BoryaEntity who, ServerLevel world3) {
        if (this.pillar2 != null) {
            this.step2 = Berries.Step.TAKES_APART;
        } else {
            this.far2(who, world3);
        }
    }

    private void far2(BoryaEntity who, ServerLevel world3) {
        double sated = Eat.satiety(who);
        boolean more = this.food && sated < 7.0 && Eat.choice(who, sated).isEmpty() && who.tickCount - this.with < 800;
        BlockPos next = more ? vine(world3, who) : null;
        if (next == null) {
            this.ended = true;
        } else {
            this.vine = next;
            this.firstTime = false;
            this.towardVine();
        }
    }

    private void throwName2(BoryaEntity who, ServerLevel world3) {
        this.firstTime = false;
        this.food = false;
        if (this.pillar2 != null) {
            this.step2 = Berries.Step.TAKES_APART;
        } else {
            this.ended = true;
        }
    }

    private void cannotReach2(BoryaEntity who, ServerLevel world3, String whySo) {
        NOT_TOOK_OUT.put(this.vine, world3.getGameTime() + 1200L);
        McFriend.LOGGER.info("Боря: до ягод в {} не достать — {}", this.vine.toShortString(), whySo);
        if (this.pillar2 != null && !this.pillar2.block2.isEmpty()) {
            this.step2 = Berries.Step.TAKES_APART;
        } else {
            this.pillar2 = null;
            this.far2(who, world3);
        }
    }

    private BlockPos whereGettingUp(ServerLevel world3, BoryaEntity who) {
        BlockPos best = null;

        for (BlockPos toward : BlockPos.betweenClosed(this.vine.offset(-2, -4, -2), this.vine.offset(2, 0, 2))) {
            if (Terrain.standable(world3, toward, who.getBbHeight())
                && !(Vec3.atBottomCenterOf(toward).add(0.0, who.getEyeHeight(), 0.0).distanceTo(Vec3.atCenterOf(this.vine)) > 2.4)
                && (best == null || toward.distSqr(who.blockPosition()) < best.distSqr(who.blockPosition()))) {
                best = toward.immutable();
            }
        }

        return best;
    }

    private BlockPos underVine(ServerLevel world3, BoryaEntity who) {
        for (int dy = 1; dy <= 12; dy++) {
            BlockPos toward = this.vine.below(dy);
            if (Terrain.standable(world3, toward, who.getBbHeight())) {
                return toward.immutable();
            }

            if (!world3.getBlockState(toward).getCollisionShape(world3, toward).isEmpty()) {
                return null;
            }
        }

        return null;
    }

    private void withBeat(ServerLevel world3, BoryaEntity who, BlockState what) {
        who.swing(InteractionHand.MAIN_HAND);
        CaveVines.use(who, what, world3, this.vine);
        this.knockedIn = world3.getGameTime();
        this.liftsWith = this.knockedIn;
        this.berryDown = false;
        this.step2 = Berries.Step.PICKS_UP;
        Vec3 fromWhere = Vec3.atCenterOf(this.vine);
        who.wanted("ягоды", lying -> lying.getItem().is(Items.GLOW_BERRIES) && lying.position().distanceTo(fromWhere) <= 6.0, this.knockedIn + 800L);
        McFriend.LOGGER.info("Боря: сбил светящуюся ягоду с лозы {} — подниму и съем", this.vine.toShortString());
    }

    private ItemEntity fallen(ServerLevel world3, BoryaEntity who) {
        Vec3 fromWhere = Vec3.atCenterOf(this.vine);
        ItemEntity best = null;

        for (ItemEntity lying : world3.getEntitiesOfClass(
            ItemEntity.class, new AABB(this.vine).inflate(6.0), l -> l.isAlive() && l.getItem().is(Items.GLOW_BERRIES) && l.position().distanceTo(fromWhere) <= 6.0
        )) {
            if (best == null || lying.distanceToSqr(who) < best.distanceToSqr(who)) {
                best = lying;
            }
        }

        return best;
    }

    private void picksUp(BoryaEntity who, ServerLevel world3) {
        if (this.pillar2 != null) {
            this.pillar2.hold(who);
        }

        BoryaEntity.PickedUp p = who.pickedUp();
        if (p != null && p.what().is(Items.GLOW_BERRIES) && p.whenName() >= this.knockedIn) {
            who.notWanted("ягоды");
            this.beganChew(who, world3);
        } else {
            ItemEntity lying = this.fallen(world3, who);
            long wait2 = world3.getGameTime() - this.liftsWith;
            if ((lying != null || wait2 <= 20L) && wait2 <= 160L) {
                if (lying != null) {
                    Gaze.eye3(who, lying);
                    if (lying.onGround()) {
                        if (this.pillar2 != null) {
                            if (lying.getY() < who.getY() - 0.6) {
                                McFriend.LOGGER.info("Боря: ягода упала мимо столба — слезаю за ней");
                                this.berryDown = true;
                                this.step2 = Berries.Step.TAKES_APART;
                            }
                        } else {
                            if (who.distanceTo(lying) > 1.2 && this.parcel.timeTo(who, lying.position(), 1.5)) {
                                this.parcel.noteDown(who);
                                if (who.sendTo(lying.blockPosition())) {
                                    this.trip = who.trip();
                                    this.parcel.sentOff(who, lying.position());
                                }
                            }
                        }
                    }
                }
            } else {
                who.notWanted("ягоды");
                McFriend.LOGGER.info("Боря: сбитую ягоду не поднял — {}", lying == null ? "её нет" : "не достать, в " + lying.blockPosition().toShortString());
                this.climbedDownOr(who, world3);
            }
        }
    }

    private void beganChew(BoryaEntity who, ServerLevel world3) {
        this.inSack = ItemStack.EMPTY;
        Container sack = who.bag();

        for (int i = 0; i < sack.getContainerSize(); i++) {
            if (sack.getItem(i).is(Items.GLOW_BERRIES)) {
                this.inSack = sack.getItem(i);
                break;
            }
        }

        if (this.inSack.isEmpty()) {
            McFriend.LOGGER.info("Боря: поднятой ягоды в мешке нет — без неё");
            this.climbedDownOr(who, world3);
        } else {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
                this.trip = -1;
            }

            this.step2 = Berries.Step.CHEW;
            this.inHand = false;
            this.costume = ItemStack.EMPTY;
            ItemStack held = who.getMainHandItem();
            ItemStack notFits = held.isEmpty() ? ItemStack.EMPTY : who.stow(held);
            if (notFits.isEmpty()) {
                this.costume = this.inSack.copyWithCount(1);
                who.setItemInHand(InteractionHand.MAIN_HAND, this.costume);
                who.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
                this.inHand = true;
            } else {
                who.setItemInHand(InteractionHand.MAIN_HAND, notFits);
            }

            this.pause = Settings.get().eatPause();
            this.wait = 0;
            this.chew = 0;
            this.chew2 = Math.max(1, Food.chewTicks(this.inSack) - 1);
            McFriend.LOGGER.info("Боря: поднял светящуюся ягоду — жую");
        }
    }

    private void chew2(BoryaEntity who, ServerLevel world3) {
        if (this.pillar2 != null) {
            this.pillar2.hold(who);
        }

        if (this.wait < this.pause) {
            this.wait++;
            if (this.wait == this.pause && this.inHand) {
                who.startUsingItem(InteractionHand.MAIN_HAND);
            }
        } else if (++this.chew >= this.chew2) {
            if (this.inHand && !who.isUsingItem()) {
                this.tookOffCostume(who);
                this.ate2 = true;
                this.step2 = Berries.Step.DASHED;
            } else {
                if (this.inHand) {
                    who.stopUsingItem();
                }

                double give = Food.eat(who.bag(), this.inSack);
                Meter satiety = who.meters().get("сытость");
                if (satiety != null) {
                    satiety.add(give);
                }

                who.tired().ate(who);
                world3.playSound(null, who.getX(), who.getY(), who.getZ(), SoundEvents.PLAYER_BURP, SoundSource.NEUTRAL, 0.4F, 1.0F);
                this.tookOffCostume(who);
                this.ate2 = true;
                this.ate++;
                this.step2 = Berries.Step.DASHED;
                McFriend.LOGGER
                    .info(
                        "Боря: съел светящуюся ягоду — сытости прибыло {}, стало {}",
                        String.format(Locale.ROOT, "%.1f", give),
                        String.format(Locale.ROOT, "%.1f", Eat.satiety(who))
                    );
                boolean afterQuestion = who.met().met2(Lines.MINE_BERRY_ATE) == 0 || this.willGlow;
                if (afterQuestion || who.getRandom().nextInt(3) == 0) {
                    Set<String> mark2 = this.willGlow ? Set.of("засвечусь") : Set.of();
                    Remark.say2(who, Lines.MINE_BERRY_ATE, this, mark2, mark2);
                }
            }
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended || who.tickCount - this.with > 800 && this.pillar2 == null;
    }

    private void tookOffCostume(BoryaEntity who) {
        this.inSack = ItemStack.EMPTY;
        if (this.inHand) {
            this.inHand = false;
            if (who.isUsingItem()) {
                who.stopUsingItem();
            }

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

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }

        who.notWanted("ягоды");
        this.tookOffCostume(who);
        who.building3(false);
        who.digBehindBlock(false);
        if (this.vine != null) {
            Gaze.release2(who, Vec3.atCenterOf(this.vine));
        }

        this.vine = null;
        this.you = null;
        this.trip = -1;
        this.pillar2 = null;
        this.lower = null;
    }

    private enum Step {
        GO,
        BUILDING,
        DASHED,
        PICKS_UP,
        CHEW,
        TAKES_APART;
    }
}
