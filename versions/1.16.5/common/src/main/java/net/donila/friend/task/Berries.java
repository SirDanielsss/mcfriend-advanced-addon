/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.donila.friend.shim.Stacks;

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
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Pillar;
import net.donila.friend.task.Task;
import net.donila.friend.task.Underground;
import net.donila.friend.task.Eat;
import net.donila.friend.task.Parcel;
import net.donila.friend.task.Cramped;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.SweetBerryBushBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

public final class Berries
implements Task {
    static final int RANK = 11;
    static final int VINE_FAR = 8;
    static final double WILL_REACH_FOR = 2.6;
    static final int LONG = 800;
    static final int THEN_TIME_N_FROM = 3;
    static final int PILLAR_TO = 6;
    static final long NOT_TOOK_OUT_TICK = 1200L;
    private static final Map<BlockPos, Long> NOT_TOOK_OUT = new HashMap<BlockPos, Long>();
    private Step step2 = Step.GO;
    private BlockPos vine;
    private PlayerEntity you;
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
    private static final Map<BoryaEntity, long[]> NEARBY = new WeakHashMap<BoryaEntity, long[]>();
    private int searchIn = -1073741824;
    private boolean found2;

    @Override
    public String name() {
        return "рвёт ягоды";
    }

    @Override
    public String doing() {
        return switch (this.step2.ordinal()) {
            default -> throw new IllegalStateException(null, null);
            case 0 -> "идёт к ягодам";
            case 1 -> "строит столб к ягодам";
            case 2 -> {
                if (this.ate2) {
                    yield "съел ягоду";
                }
                yield "рвёт";
            }
            case 3 -> "поднимает ягоду";
            case 4 -> "жуёт ягоду";
            case 5 -> "разбирает столб";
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

    static boolean hungerTowardBerries(BoryaEntity who, ServerWorld world3) {
        if (!Berries.hunger(who) || !Cramped.underGround((World)world3, who.getBlockPos())) {
            return false;
        }
        long[] was = NEARBY.get(who);
        if (was != null && (long)who.age - was[0] < 10L && (long)who.age >= was[0]) {
            return was[1] != 0L;
        }
        boolean exists = Berries.vine(world3, who) != null;
        NEARBY.put(who, new long[]{who.age, exists ? 1L : 0L});
        return exists;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        boolean tryName;
        ServerWorld world3;
        if (who.tasks().current() == this) {
            return !this.ended;
        }
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld && Cramped.underGround((World)(world3 = (ServerWorld)world), who.getBlockPos()) && Underground.free(who))) {
            return false;
        }
        if (Lines.MINE_LUSH.equals(Underground.cave((World)world3, who.getBlockPos())) && who.met().met2(Lines.MINE_LUSH) == 0) {
            return false;
        }
        PlayerEntity you = Underground.you(who);
        boolean bl = tryName = Berries.firstTime(who) && you != null && (double)who.distanceTo((Entity)you) <= 8.0;
        if (!tryName && !Berries.hunger(who)) {
            return false;
        }
        if (who.age - this.searchIn >= 10 || who.age < this.searchIn) {
            this.searchIn = who.age;
            this.found2 = Berries.vine(world3, who) != null;
        }
        return this.found2;
    }

    static BlockPos vine(ServerWorld world3, BoryaEntity who) {
        long now2 = world3.getTime();
        NOT_TOOK_OUT.values().removeIf(to -> to <= now2);
        BlockPos ya = who.getBlockPos();
        Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        BlockPos best = null;
        double nearest = Double.MAX_VALUE;
        for (BlockPos toward : BlockPos.iterate((BlockPos)ya.add(-8, -2, -8), (BlockPos)ya.add(8, 9, 8))) {
            Vec3d berry;
            double far;
            BlockState what = world3.getBlockState(toward);
            if (!(what.getBlock() instanceof SweetBerryBushBlock) || what.get(SweetBerryBushBlock.AGE) < 2 || NOT_TOOK_OUT.containsKey(toward) || (far = (berry = Vec3d.ofCenter((Vec3i)toward)).squaredDistanceTo(eye2)) >= nearest || world3.raycast(new RaycastContext(eye2, berry, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, (Entity)who)).getType() != HitResult.Type.MISS) continue;
            nearest = far;
            best = toward.toImmutable();
        }
        return best;
    }

    @Override
    public void begin(BoryaEntity who) {
        BlockPos blockPos;
        World world = who.getEntityWorld();
        if (world instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            blockPos = Berries.vine(world3, who);
        } else {
            blockPos = null;
        }
        this.vine = blockPos;
        this.you = Underground.you(who);
        this.with = who.age;
        this.firstTime = Berries.firstTime(who);
        this.food = Berries.hunger(who);
        this.ate = 0;
        this.ended = this.vine == null;
        this.towardVine();
        if (this.ended) {
            this.found2 = false;
            this.searchIn = who.age;
        }
        if (!this.ended) {
            who.building3(true);
            who.digBehindBlock(true);
            McFriend.LOGGER.info("Боря: под землёй {} — рву светящиеся ягоды, {}", (this.firstTime ? "впервые вижу" : "голоден"), this.vine.toShortString());
        }
    }

    private void towardVine() {
        this.step2 = Step.GO;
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
        BlockPos toward;
        World world;
        if (this.ended || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        if (who.age - this.with > 800 && this.step2 != Step.TAKES_APART) {
            this.food = false;
            if (this.pillar2 != null) {
                this.step2 = Step.TAKES_APART;
            } else {
                this.ended = true;
            }
            return;
        }
        if (this.step2 == Step.TAKES_APART) {
            if (this.pillar2 == null || this.pillar2.takesApart(who, world3)) {
                this.pillar2 = null;
                if (this.berryDown) {
                    this.berryDown = false;
                    this.step2 = Step.PICKS_UP;
                    this.liftsWith = world3.getTime();
                    return;
                }
                this.far2(who, world3);
            }
            return;
        }
        if (this.ate2) {
            if (!who.bubble().my(this)) {
                this.climbedDownOr(who, world3);
            }
            return;
        }
        if (this.step2 == Step.PICKS_UP) {
            this.picksUp(who, world3);
            return;
        }
        if (this.step2 == Step.CHEW) {
            this.chew2(who, world3);
            return;
        }
        if (this.firstTime && this.you != null && (double)who.distanceTo((Entity)this.you) > 8.0 && !who.bubble().my(this)) {
            McFriend.LOGGER.info("Боря: ягоды впервые — ты в {} бл, бросаю, иду к тебе", String.format(Locale.ROOT, "%.0f", Float.valueOf(who.distanceTo((Entity)this.you))));
            this.throwName2(who, world3);
            return;
        }
        BlockState what = world3.getBlockState(this.vine);
        if (!(what.getBlock() instanceof SweetBerryBushBlock) || what.get(SweetBerryBushBlock.AGE) < 2) {
            this.climbedDownOr(who, world3);
            return;
        }
        Vec3d berry = Vec3d.ofCenter((Vec3i)this.vine);
        Gaze.eye3(who, berry);
        if (new Vec3d(who.getX(), who.getEyeY(), who.getZ()).distanceTo(berry) <= 2.6 && (this.step2 != Step.BUILDING || who.isOnGround())) {
            this.dashed(who, world3, what);
            return;
        }
        if (this.step2 == Step.BUILDING) {
            if (this.pillar2.ready()) {
                this.pillar2.hold(who);
                if (++this.onPrepTop > 15) {
                    this.cannotReach2(who, world3, "достроил столб, а не дотянуться");
                }
            } else if (!this.pillar2.building3(who, world3)) {
                this.cannotReach2(who, world3, "столб не строится");
            }
            return;
        }
        if (!this.parcel.timeTo(who, berry, 1.5)) {
            return;
        }
        this.parcel.noteDown(who);
        BlockPos blockPos = toward = this.lower == null ? this.whereGettingUp(world3, who) : null;
        if (toward != null && who.WalkTo(toward)) {
            this.trip = who.trip();
            this.parcel.sentOff(who, berry);
            return;
        }
        if (this.lower == null) {
            this.lower = this.underVine(world3, who);
            if (this.lower == null) {
                this.cannotReach2(who, world3, "под лозой встать негде");
                return;
            }
        }
        if (who.getBlockPos().equals(this.lower) && who.isOnGround()) {
            int height = MathHelper.ceil((double)((double)this.vine.getY() + 0.5 - 2.3000000000000003 - (double)((float)this.lower.getY() + who.getStandingEyeHeight())));
            Pillar pillar = this.pillar2 = height > 6 ? null : Pillar.up(who, world3, Math.max(1, height));
            if (this.pillar2 == null) {
                this.cannotReach2(who, world3, (String)(height > 6 ? "высоко, столб в " + height : "столб не поставить"));
                return;
            }
            who.stop();
            this.step2 = Step.BUILDING;
            McFriend.LOGGER.info("Боря: ягоды высоко — строю столб в {} под лозой, {}", height, this.lower.toShortString());
            return;
        }
        if (!who.WalkTo(this.lower)) {
            this.cannotReach2(who, world3, "под лозу не дойти");
            return;
        }
        this.trip = who.trip();
        this.parcel.sentOff(who, berry);
    }

    private void dashed(BoryaEntity who, ServerWorld world3, BlockState what) {
        if (this.step2 != Step.BUILDING || this.pillar2 == null) {
            who.stop();
        } else {
            this.pillar2.hold(who);
        }
        if (!this.askedQuestion) {
            this.askedQuestion = true;
            if (Berries.firstTime(who)) {
                Set<String> mark2;
                this.willGlow = who.getEntityWorld().random.nextInt(6) == 0;
                Set<String> set = mark2 = this.willGlow ? Set.of("засвечусь") : Set.of();
                if (Remark.say2(who, Lines.MINE_BERRY_WHAT, this, mark2, mark2)) {
                    return;
                }
                this.willGlow = false;
            }
        }
        if (who.bubble().my(this)) {
            return;
        }
        this.withBeat(world3, who, what);
    }

    private void climbedDownOr(BoryaEntity who, ServerWorld world3) {
        if (this.pillar2 != null) {
            this.step2 = Step.TAKES_APART;
            return;
        }
        this.far2(who, world3);
    }

    private void far2(BoryaEntity who, ServerWorld world3) {
        BlockPos next;
        double sated = Eat.satiety(who);
        boolean more = this.food && sated < 7.0 && Eat.choice(who, sated).isEmpty() && who.age - this.with < 800;
        BlockPos blockPos = next = more ? Berries.vine(world3, who) : null;
        if (next == null) {
            this.ended = true;
            return;
        }
        this.vine = next;
        this.firstTime = false;
        this.towardVine();
    }

    private void throwName2(BoryaEntity who, ServerWorld world3) {
        this.firstTime = false;
        this.food = false;
        if (this.pillar2 != null) {
            this.step2 = Step.TAKES_APART;
            return;
        }
        this.ended = true;
    }

    private void cannotReach2(BoryaEntity who, ServerWorld world3, String whySo) {
        NOT_TOOK_OUT.put(this.vine, world3.getTime() + 1200L);
        McFriend.LOGGER.info("Боря: до ягод в {} не достать — {}", this.vine.toShortString(), whySo);
        if (this.pillar2 != null && !this.pillar2.block2.isEmpty()) {
            this.step2 = Step.TAKES_APART;
            return;
        }
        this.pillar2 = null;
        this.far2(who, world3);
    }

    private BlockPos whereGettingUp(ServerWorld world3, BoryaEntity who) {
        BlockPos best = null;
        for (BlockPos toward : BlockPos.iterate((BlockPos)this.vine.add(-2, -4, -2), (BlockPos)this.vine.add(2, 0, 2))) {
            if (!Terrain.standable((BlockView)world3, toward, who.getHeight()) || Vec3d.ofBottomCenter((Vec3i)toward).add(0.0, (double)who.getStandingEyeHeight(), 0.0).distanceTo(Vec3d.ofCenter((Vec3i)this.vine)) > 2.4 || best != null && !(toward.getSquaredDistance((Vec3i)who.getBlockPos()) < best.getSquaredDistance((Vec3i)who.getBlockPos()))) continue;
            best = toward.toImmutable();
        }
        return best;
    }

    private BlockPos underVine(ServerWorld world3, BoryaEntity who) {
        for (int dy = 1; dy <= 12; ++dy) {
            BlockPos toward = this.vine.down(dy);
            if (Terrain.standable((BlockView)world3, toward, who.getHeight())) {
                return toward.toImmutable();
            }
            if (world3.getBlockState(toward).getCollisionShape((BlockView)world3, toward).isEmpty()) continue;
            return null;
        }
        return null;
    }

    private void withBeat(ServerWorld world3, BoryaEntity who, BlockState what) {
        who.swingHand(Hand.MAIN_HAND);
        // 1.16.5: светящихся ягод/пещерных лоз нет — аналог сладкие ягоды (куст).
        Block.dropStack((World)world3, (BlockPos)this.vine, new ItemStack(Items.SWEET_BERRIES, 1 + world3.getRandom().nextInt(2)));
        world3.setBlockState((BlockPos)this.vine, what.with(SweetBerryBushBlock.AGE, 1));
        this.liftsWith = this.knockedIn = world3.getTime();
        this.berryDown = false;
        this.step2 = Step.PICKS_UP;
        Vec3d fromWhere = Vec3d.ofCenter((Vec3i)this.vine);
        who.wanted(WANTED, lying -> lying.getStack().getItem() == Items.SWEET_BERRIES && lying.getPos().distanceTo(fromWhere) <= 6.0, this.knockedIn + 800L);
        McFriend.LOGGER.info("Боря: сбил светящуюся ягоду с лозы {} — подниму и съем", this.vine.toShortString());
    }

    private ItemEntity fallen(ServerWorld world3, BoryaEntity who) {
        Vec3d fromWhere = Vec3d.ofCenter((Vec3i)this.vine);
        ItemEntity best = null;
        for (ItemEntity lying : world3.getEntitiesByClass(ItemEntity.class, new Box(this.vine).expand(6.0), l -> l.isAlive() && l.getStack().getItem() == Items.SWEET_BERRIES && l.getPos().distanceTo(fromWhere) <= 6.0)) {
            if (best != null && !(lying.squaredDistanceTo((Entity)who) < best.squaredDistanceTo((Entity)who))) continue;
            best = lying;
        }
        return best;
    }

    private void picksUp(BoryaEntity who, ServerWorld world3) {
        BoryaEntity.PickedUp p;
        if (this.pillar2 != null) {
            this.pillar2.hold(who);
        }
        if ((p = who.pickedUp()) != null && p.what().getItem() == Items.SWEET_BERRIES && p.whenName() >= this.knockedIn) {
            who.notWanted(WANTED);
            this.beganChew(who, world3);
            return;
        }
        ItemEntity lying = this.fallen(world3, who);
        long wait2 = world3.getTime() - this.liftsWith;
        if (lying == null && wait2 > 20L || wait2 > 160L) {
            who.notWanted(WANTED);
            McFriend.LOGGER.info("Боря: сбитую ягоду не поднял — {}", lying == null ? "её нет" : "не достать, в " + lying.getBlockPos().toShortString());
            this.climbedDownOr(who, world3);
            return;
        }
        if (lying == null) {
            return;
        }
        Gaze.eye3(who, (Entity)lying);
        if (!lying.isOnGround()) {
            return;
        }
        if (this.pillar2 != null) {
            if (lying.getY() < who.getY() - 0.6) {
                McFriend.LOGGER.info("Боря: ягода упала мимо столба — слезаю за ней");
                this.berryDown = true;
                this.step2 = Step.TAKES_APART;
            }
            return;
        }
        if ((double)who.distanceTo((Entity)lying) > 1.2 && this.parcel.timeTo(who, lying.getPos(), 1.5)) {
            this.parcel.noteDown(who);
            if (who.WalkTo(lying.getBlockPos())) {
                this.trip = who.trip();
                this.parcel.sentOff(who, lying.getPos());
            }
        }
    }

    private void beganChew(BoryaEntity who, ServerWorld world3) {
        ItemStack notFits;
        this.inSack = ItemStack.EMPTY;
        Inventory sack = who.bag();
        for (int i = 0; i < sack.size(); ++i) {
            if (!(sack.getStack(i).getItem() == Items.SWEET_BERRIES)) continue;
            this.inSack = sack.getStack(i);
            break;
        }
        if (this.inSack.isEmpty()) {
            McFriend.LOGGER.info("Боря: поднятой ягоды в мешке нет — без неё");
            this.climbedDownOr(who, world3);
            return;
        }
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
            this.trip = -1;
        }
        this.step2 = Step.CHEW;
        this.inHand = false;
        this.costume = ItemStack.EMPTY;
        ItemStack held = who.getMainHandStack();
        ItemStack itemStack = notFits = held.isEmpty() ? ItemStack.EMPTY : who.stow(held);
        if (notFits.isEmpty()) {
            this.costume = Stacks.copyWithCount(this.inSack, 1);
            who.setStackInHand(Hand.MAIN_HAND, this.costume);
            who.setEquipmentDropChance(EquipmentSlot.MAINHAND, 0.0f);
            this.inHand = true;
        } else {
            who.setStackInHand(Hand.MAIN_HAND, notFits);
        }
        this.pause = Settings.get().eatPause();
        this.wait = 0;
        this.chew = 0;
        this.chew2 = Math.max(1, Food.chewTicks(this.inSack) - 1);
        McFriend.LOGGER.info("Боря: поднял светящуюся ягоду — жую");
    }

    private void chew2(BoryaEntity who, ServerWorld world3) {
        boolean afterQuestion;
        if (this.pillar2 != null) {
            this.pillar2.hold(who);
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
            this.tookOffCostume(who);
            this.ate2 = true;
            this.step2 = Step.DASHED;
            return;
        }
        if (this.inHand) {
            who.clearActiveItem();
        }
        double give = Food.eat(who.bag(), this.inSack);
        Meter satiety = who.meters().get("сытость");
        if (satiety != null) {
            satiety.add(give);
        }
        who.tired().ate(who);
        world3.playSound(null, who.getX(), who.getY(), who.getZ(), SoundEvents.ENTITY_PLAYER_BURP, SoundCategory.NEUTRAL, 0.4f, 1.0f);
        this.tookOffCostume(who);
        this.ate2 = true;
        ++this.ate;
        this.step2 = Step.DASHED;
        McFriend.LOGGER.info("Боря: съел светящуюся ягоду — сытости прибыло {}, стало {}", String.format(Locale.ROOT, "%.1f", give), String.format(Locale.ROOT, "%.1f", Eat.satiety(who)));
        boolean bl = afterQuestion = who.met().met2(Lines.MINE_BERRY_ATE) == 0 || this.willGlow;
        if (afterQuestion || who.getEntityWorld().random.nextInt(3) == 0) {
            Set<String> mark2 = this.willGlow ? Set.of("засвечусь") : Set.of();
            Remark.say2(who, Lines.MINE_BERRY_ATE, this, mark2, mark2);
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended || who.age - this.with > 800 && this.pillar2 == null;
    }

    private void tookOffCostume(BoryaEntity who) {
        this.inSack = ItemStack.EMPTY;
        if (!this.inHand) {
            return;
        }
        this.inHand = false;
        if (who.isUsingItem()) {
            who.clearActiveItem();
        }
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

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        who.notWanted(WANTED);
        this.tookOffCostume(who);
        who.building3(false);
        who.digBehindBlock(false);
        if (this.vine != null) {
            Gaze.release2(who, Vec3d.ofCenter((Vec3i)this.vine));
        }
        this.vine = null;
        this.you = null;
        this.trip = -1;
        this.pillar2 = null;
        this.lower = null;
    }

    private static enum Step {
        GO,
        BUILDING,
        DASHED,
        PICKS_UP,
        CHEW,
        TAKES_APART;

    }
}

