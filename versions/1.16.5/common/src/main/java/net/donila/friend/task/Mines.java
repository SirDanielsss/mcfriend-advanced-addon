/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.donila.friend.shim.Boxes;
import net.donila.friend.shim.Stacks;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.item.FormerOwnerPickaxe;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Breaking;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Burrow;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.donila.friend.task.Pickaxe;
import net.donila.friend.task.Underground;
import net.donila.friend.task.HimselfIntoMine;
import net.donila.friend.task.LearnsToDig;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.RedstoneOreBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.registry.Registry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.property.Property;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public final class Mines
implements Task {
    static final int RANK = 11;
    static final double HAND = 4.5;
    private BlockPos placeFor;
    public static volatile double standsIn = -1.0;
    private boolean building;
    static final int INTERFERENCE = 4;
    private int interference;
    private boolean digOreCrude;
    static final int WILL_REACH = 240;
    static final int RESEND = 20;
    static final int SWING = 6;
    static final double[] LUCK = new double[]{0.0, 0.25, 0.3333333333333333, 0.5};
    public static volatile int doubleName;
    private static final List<FirstTime> FIRST;
    private Step step2 = Step.GO;
    private boolean ended;
    private BlockPos goals2;
    private BlockPos place3;
    private int towardGoalsWith;
    private int sentOffIn = -1073741824;
    private int trip = -1;
    private BlockPos sentOffWhereTo;
    private double nearest = Double.MAX_VALUE;
    private BlockPos screen;
    private final Set<Long> wasThere = new HashSet<Long>();
    private BlockPos towardPlace;
    private BlockPos withHand;
    private boolean onFootSentOff;
    private final Set<Long> onFootNo = new HashSet<Long>();
    private BlockPos onFootNoFromWhere;
    private int shiftN;
    private Boolean wentOnFoot;
    static final int SHIFT_N = 2;
    private BlockPos beat2;
    private double made;
    private int swing;
    private int beatWith;
    private Vec3d hand;

    static int weight(Underground.Ore which) {
        return switch (which) {
            default -> throw new IllegalStateException(null, null);
            case COAL -> 1;
            case IRON, RED -> 2;
            case LAPIS, GOLD -> 3;
            case DIAMOND, EMERALD -> 6;
        };
    }

    static boolean show3(ItemStack s) {
        for (FirstTime p : FIRST) {
            if (s.getItem() != p.piece3()) continue;
            return true;
        }
        return false;
    }

    private static BlockState light(ServerWorld world3, BlockPos b, BlockState s) {
        if (s.getBlock() instanceof RedstoneOreBlock && !((Boolean)s.get((Property)RedstoneOreBlock.LIT)).booleanValue()) {
            s = (BlockState)s.with((Property)RedstoneOreBlock.LIT, (Comparable)Boolean.valueOf(true));
            world3.setBlockState(b, s, 3);
        }
        return s;
    }

    @Override
    public String name() {
        return "добывает руду";
    }

    @Override
    public String doing() {
        return switch (this.step2.ordinal()) {
            default -> throw new IllegalStateException(null, null);
            case 0 -> {
                if (this.beat2 != null) {
                    yield "копает руду";
                }
                if (this.building) {
                    yield "строит к руде";
                }
                yield "идёт к руде";
            }
            case 1 -> "глядит на вещь в руке";
        };
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        ServerWorld world3;
        block10: {
            block9: {
                if (who.tasks().current() == this) {
                    return !this.ended;
                }
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block9;
                world3 = (ServerWorld)world;
                if (Underground.free(who) && !who.isTouchingWater() && !who.hasVehicle()) break block10;
            }
            return false;
        }
        if (who.ownMine().inTrip()) {
            return false;
        }
        if (!MineProgress.firstDigMay()) {
            if (who.age % 200 == 0) {
                McFriend.LOGGER.info("Боря: добыча — первый раз жду, пока ты не вернёшься в игру из окна шахты");
            }
            return false;
        }
        Pickaxe toward = who.pickaxe();
        if (toward.oreVein != null && !toward.dugTo2(world3, who)) {
            toward.throwName2(world3, "докапывать нельзя");
        }
        if (toward.oreVein != null) {
            return true;
        }
        return toward.found(world3, who) != null;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.ended = false;
        this.step2 = Step.GO;
        this.goals2 = null;
        this.place3 = null;
        this.building = false;
        this.beat2 = null;
        this.trip = -1;
        this.towardPlace = null;
        this.withHand = null;
        this.onFootSentOff = false;
        this.onFootNo.clear();
        this.onFootNoFromWhere = null;
        this.shiftN = 0;
        this.wentOnFoot = null;
        this.wasThere.clear();
        this.screen = null;
        this.sentOffIn = -1073741824;
        this.hand = null;
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            this.ended = true;
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        Pickaxe toward = who.pickaxe();
        who.building3(true);
        if (toward.oreVein == null) {
            BlockPos began = toward.found(world3, who);
            if (began == null || !toward.began2(world3, who, began)) {
                this.ended = true;
                return;
            }
            MineProgress.firstDigWas();
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        World world;
        if (this.ended || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        Pickaxe toward = who.pickaxe();
        if (this.step2 == Step.SAY) {
            this.say(who);
            return;
        }
        Pickaxe.Vein oreVein = toward.oreVein;
        if (oreVein == null) {
            this.ended = true;
            return;
        }
        ++oreVein.tick2;
        boolean self = toward.self();
        if (Tiredness.tired(who)) {
            if (!self) {
                Remark.say2(who, Lines.MINE_TIRED, null);
            }
            McFriend.LOGGER.info("Боря: добыча — устал посреди жилы, бросаю");
            toward.throwName2(world3, "устал");
            this.ended = true;
            return;
        }
        int n = self ? 0 : (oreVein.withoutYouDat = Pickaxe.you(world3, who, 24.0) == null ? oreVein.withoutYouDat + 1 : 0);
        if (oreVein.withoutYouDat > 600) {
            McFriend.LOGGER.info("Боря: добыча — ты дальше {} бл, без тебя копаю уже 30 с, хватит; осталось блоков {}", 24, toward.remained(world3));
            toward.throwName2(world3, "ты ушёл, 30 секунд");
            this.ended = true;
            return;
        }
        if (oreVein.block2.stream().anyMatch(b -> who.underGround().youBreaksOreVein((BlockPos)b))) {
            McFriend.LOGGER.info("Боря: добыча — ты ломаешь эту жилу, ухожу");
            toward.throwName2(world3, "ты её ломаешь");
            this.ended = true;
            return;
        }
        if (!Pickaxe.existsThan(who, oreVein.ore())) {
            McFriend.LOGGER.info("Боря: добыча — кирки нет, жилу бросаю");
            toward.throwName2(world3, "кирки нет");
            this.ended = true;
            return;
        }
        if (this.goals2 == null || !Pickaxe.oreWhether(world3, this.goals2, oreVein.which)) {
            this.goals2 = toward.next(world3, who, this.goals2);
            this.place3 = null;
            this.building = false;
            this.interference = 0;
            this.towardGoalsWith = who.age;
            this.nearest = Double.MAX_VALUE;
            this.shiftN = 0;
            this.wentOnFoot = null;
            this.wasThere.clear();
            this.screen = null;
            this.sentOffWhereTo = null;
            this.beat2 = null;
            if (this.goals2 == null) {
                McFriend.LOGGER.info("Боря: добыча — жила кончилась, добыл блоков {}", oreVein.mines);
                toward.dugTo(world3);
                this.ended = true;
                return;
            }
        }
        this.towardGoals(who, world3, toward);
    }

    private void towardGoals(BoryaEntity who, ServerWorld world3, Pickaxe toward) {
        boolean sentOff;
        BlockPos closes;
        BlockPos nearby;
        boolean fromHere;
        BlockPos interference;
        boolean tookOut2;
        BlockPos b = this.goals2;
        BlockPos there = Pickaxe.whereStands(world3, who);
        boolean bl = tookOut2 = who.isOnGround() && Pickaxe.willReachFor(world3, who, new Vec3d(who.getX(), who.getEyeY(), who.getZ()), b) && (!b.equals(who.getBlockPos().down()) || Pickaxe.mayUnderSelf(world3, b));
        if (tookOut2 && !this.building && !b.equals(this.withHand) && !Pickaxe.willReachFor(world3, who, new Vec3d(who.getX(), who.getEyeY(), who.getZ()), b, 2.5)) {
            if (!b.equals(this.placeFor)) {
                this.place3 = Pickaxe.whereGettingUp(world3, who, b);
                this.placeFor = b.toImmutable();
            }
            if (this.place3 != null && who.getBlockPos().equals(this.onFootNoFromWhere) && this.onFootNo.contains(this.place3.asLong())) {
                McFriend.LOGGER.info("Боря: добыча — к месту поближе {} у {} пешком отсюда не дойти (уже искал), бью отсюда", this.place3.toShortString(), b.toShortString());
                this.withHand = b.toImmutable();
            } else {
                boolean bl2 = tookOut2 = this.place3 == null || !Pickaxe.nearest(who, this.place3, b) || there.equals(this.place3);
            }
        }
        if (tookOut2) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
                this.trip = -1;
            }
            this.beat(who, world3, toward, b);
            return;
        }
        this.beat2 = null;
        if (this.screen != null) {
            if (who.isOnGround()) {
                Box box = new Box(this.screen);
                if (Boxes.squaredDistanceTo(box, new Vec3d(who.getX(), who.getEyeY(), who.getZ())) <= 20.25) {
                    this.towardGoalsWith = who.age;
                    if (Burrow.diggingOut(who, world3, this.screen, this)) {
                        ++this.interference;
                        McFriend.LOGGER.info("Боря: добыча — руду {} с моей стороны закрывал блок {}: выбил его ({} из {})", new Object[]{b.toShortString(), this.screen.toShortString(), this.interference, 4});
                        this.screen = null;
                        this.place3 = null;
                        this.building = false;
                        this.placeFor = null;
                    }
                    return;
                }
            }
            this.screen = null;
        }
        if (who.isOnGround() && this.interference < 4 && !Pickaxe.willReachFor(world3, who, new Vec3d(who.getX(), who.getEyeY(), who.getZ()), b) && (interference = Pickaxe.interference(world3, who, b)) != null) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
                this.trip = -1;
            }
            this.towardGoalsWith = who.age;
            if (Burrow.diggingOut(who, world3, interference, this)) {
                ++this.interference;
                this.place3 = null;
                this.building = false;
                this.placeFor = null;
                McFriend.LOGGER.info("Боря: добыча — руду {} закрывал блок {}: выкопал его ({} из {})", new Object[]{b.toShortString(), interference.toShortString(), this.interference, 4});
            }
            return;
        }
        double to = Math.sqrt(who.squaredDistanceTo(Vec3d.ofCenter((Vec3i)(this.place3 != null ? this.place3 : b))));
        if (to < this.nearest - 0.5) {
            this.nearest = to;
            this.towardGoalsWith = who.age;
        }
        if (this.trip >= 0 && who.trip() == this.trip && who.goalsMove() != null && !who.searchRoad() && this.wasThere.add(who.getBlockPos().asLong())) {
            this.towardGoalsWith = who.age;
        }
        if (who.age - this.towardGoalsWith > 240) {
            McFriend.LOGGER.info("Боря: добыча — до {} не добраться за {} с, этот блок пока не трогаю", b.toShortString(), 12);
            toward.cannotReach2(world3, b);
            this.goals2 = null;
            return;
        }
        Standing stands = Mines.stands(world3, who);
        boolean bl3 = fromHere = Pickaxe.willReachFor(world3, who, stands.eye2(), b) && (!b.equals(stands.support()) || Pickaxe.mayUnderSelf(world3, b));
        if (this.place3 != null && this.place3.equals(this.towardPlace) && this.trip >= 0 && who.trip() == this.trip && Pickaxe.nearest(who, this.place3, b) && !there.equals(this.place3)) {
            if (fromHere && !this.onFootSentOff) {
                who.stop();
                this.trip = -1;
                this.sentOffIn = -1073741824;
            } else {
                if (who.searchRoad()) {
                    return;
                }
                if (!who.getRoute().reached() && who.isOnGround() && fromHere) {
                    McFriend.LOGGER.info("Боря: добыча — к месту вплотную {} у {} не пройти ({}), бью отсюда", new Object[]{this.place3.toShortString(), b.toShortString(), who.getRoute().why()});
                    this.withHand = b.toImmutable();
                    return;
                }
            }
        }
        if (!this.building && this.onFootSentOff && this.place3 != null && this.place3.equals(this.sentOffWhereTo) && this.trip >= 0 && who.trip() != this.trip && !who.searchRoad() && who.isOnGround() && fromHere && !there.equals(this.place3)) {
            McFriend.LOGGER.info("Боря: добыча — к месту поближе {} у {} пешком не дойти ({}), бью отсюда", new Object[]{this.place3.toShortString(), b.toShortString(), who.getRoute().why()});
            if (!who.getBlockPos().equals(this.onFootNoFromWhere)) {
                this.onFootNo.clear();
                this.onFootNoFromWhere = who.getBlockPos().toImmutable();
            }
            this.onFootNo.add(this.place3.asLong());
            this.withHand = b.toImmutable();
            this.trip = -1;
            return;
        }
        if (!this.building && this.shiftN >= 2 && fromHere && who.isOnGround()) {
            McFriend.LOGGER.info("Боря: добыча — к {} подходил то пешком, то с копанием ({} смены): не мечусь, бью отсюда; я в {}", new Object[]{b.toShortString(), this.shiftN, who.getBlockPos().toShortString()});
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
            }
            this.withHand = b.toImmutable();
            this.trip = -1;
            return;
        }
        BlockPos whereTo = this.place3;
        if (whereTo != null && whereTo.equals(this.sentOffWhereTo) && this.trip >= 0 && who.trip() == this.trip && who.goalsMove() != null && (this.building || this.onFootSentOff == fromHere)) {
            return;
        }
        if (this.building && this.place3 != null && this.place3.equals(this.sentOffWhereTo) && this.trip >= 0 && who.trip() != this.trip && !who.searchRoad() && who.isOnGround() && !there.equals(this.place3)) {
            McFriend.LOGGER.info("Боря: добыча — к точке {} у {} ходок не довёл ({}), беру другую", new Object[]{this.place3.toShortString(), b.toShortString(), who.getRoute().why()});
            toward.badPlace2(this.place3);
            this.place3 = null;
            this.building = false;
            this.sentOffWhereTo = null;
            this.trip = -1;
        }
        if (this.place3 == null && !who.isOnGround() && !who.isTouchingWater() && b.equals(stands.support()) && fromHere) {
            return;
        }
        if (who.age - this.sentOffIn < 20) {
            return;
        }
        this.sentOffIn = who.age;
        if (this.place3 == null) {
            this.place3 = Pickaxe.whereGettingUp(world3, who, b);
            this.building = false;
        }
        if (this.place3 == null) {
            this.place3 = Pickaxe.whereBuilding(world3, who, b);
            boolean bl4 = this.building = this.place3 != null;
            if (this.building) {
                McFriend.LOGGER.info("Боря: добыча — готового места у {} нет: строю к точке {}, я в {}, блоков {}", new Object[]{b.toShortString(), this.place3.toShortString(), who.getBlockPos().toShortString(), Burrow.block(who)});
            }
        }
        if (this.place3 == null && Pickaxe.placeLava2(world3, who, b)) {
            McFriend.LOGGER.info("Боря: добыча — у {} встать можно только ближе трёх клеток к лаве: не беру, мимо; я в {}", b.toShortString(), who.getBlockPos().toShortString());
            toward.byLava(world3, b);
            this.goals2 = null;
            return;
        }
        if (this.place3 == null && this.interference < 4 && (nearby = Pickaxe.whereGettingUpWithoutRay(world3, who, b)) != null && !there.equals(nearby)) {
            this.place3 = nearby;
            this.placeFor = b.toImmutable();
            return;
        }
        if (this.place3 == null && who.isOnGround() && this.interference < 4 && (closes = Pickaxe.screen(world3, who, b)) != null) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
                this.trip = -1;
            }
            McFriend.LOGGER.info("Боря: добыча — к {} ни встать, ни построить, а с моей стороны её закрывает {}: выбиваю его, я в {}", new Object[]{b.toShortString(), closes.toShortString(), who.getBlockPos().toShortString()});
            this.screen = closes;
            this.towardGoalsWith = who.age;
            return;
        }
        if (this.place3 == null) {
            McFriend.LOGGER.info("Боря: добыча — к {} ни встать, ни построить ({}): пока откладываю", b.toShortString(), (who.existsThanBuilding() ? "точки рядом нет" : "строить нечем"));
            toward.deferred3(b);
            this.goals2 = null;
            return;
        }
        if (there.equals(this.place3) && who.isOnGround()) {
            toward.badPlace2(this.place3);
            this.place3 = null;
            this.building = false;
            return;
        }
        if (this.building) {
            who.onFoot(false);
            this.onFootSentOff = false;
            if (toward.self()) {
                who.digBehindBlock(true);
                this.digOreCrude = true;
            }
            sentOff = who.sendToExact(this.place3);
        } else {
            if (this.wentOnFoot != null && this.wentOnFoot != fromHere) {
                ++this.shiftN;
            }
            this.wentOnFoot = fromHere;
            who.onFoot(fromHere);
            this.onFootSentOff = fromHere;
            if (toward.self()) {
                who.digBehindBlock(!fromHere);
                this.digOreCrude = true;
            }
            sentOff = who.WalkTo(this.place3);
        }
        if (sentOff) {
            this.trip = who.trip();
            this.towardPlace = this.place3;
            this.sentOffWhereTo = this.place3;
        } else {
            toward.badPlace2(this.place3);
            this.place3 = null;
            this.building = false;
            this.placeFor = null;
        }
    }

    private static Standing stands(ServerWorld world3, BoryaEntity who) {
        if (!who.isOnGround()) {
            BlockPos under = who.getBlockPos();
            int i = 0;
            while (i <= 4) {
                double top;
                VoxelShape form = world3.getBlockState(under).getCollisionShape((BlockView)world3, under);
                if (!form.isEmpty() && (top = (double)under.getY() + form.getMax(Direction.Axis.Y)) <= who.getY() + 0.01) {
                    return new Standing(new Vec3d(who.getX(), top + (double)who.getStandingEyeHeight(), who.getZ()), under);
                }
                ++i;
                under = under.down();
            }
        }
        return new Standing(new Vec3d(who.getX(), who.getEyeY(), who.getZ()), who.getBlockPos().down());
    }

    private void beat(BoryaEntity who, ServerWorld world3, Pickaxe toward, BlockPos b) {
        ItemStack pickaxe;
        Pickaxe.Vein oreVein = toward.oreVein;
        PlayerEntity you = Pickaxe.you(world3, who, 64.0);
        if (Pickaxe.underByYou(you, b)) {
            toward.cannotReach2(world3, b);
            this.goals2 = null;
            return;
        }
        if (b.equals(who.getBlockPos().down())) {
            if (!Pickaxe.mayUnderSelf(world3, b)) {
                McFriend.LOGGER.info("Боря: добыча — руда {} под ногами, а под ней лава или пусто: не бью, пока стою на ней", b.toShortString());
                toward.deferred3(b);
                this.goals2 = null;
                return;
            }
            if (!b.equals(this.beat2)) {
                McFriend.LOGGER.info("Боря: добыча — руда {} под ногами: бью под собой, опущусь на её место; я в {}", b.toShortString(), who.getBlockPos().toShortString());
            }
        }
        BlockState s = Mines.light(world3, b, world3.getBlockState(b));
        if (!b.equals(this.beat2)) {
            this.beat2 = b;
            this.made = 0.0;
            this.swing = 0;
            this.beatWith = who.age;
            toward.otherPickaxe = Pickaxe.masterNNotTake(who, s);
            who.toolFor(s);
            toward.otherPickaxe = false;
        }
        if (!(pickaxe = who.getMainHandStack()).isSuitableFor(s)) {
            this.beat2 = null;
            return;
        }
        Vec3d middle = Vec3d.ofCenter((Vec3i)b);
        Gaze.eye3(who, middle);
        who.digDoes();
        if (this.swing++ % 6 == 0) {
            who.swingHand(Hand.MAIN_HAND);
            BlockSoundGroup sound = s.getSoundGroup();
            world3.playSound(null, b, sound.getHitSound(), SoundCategory.BLOCKS, (sound.getVolume() + 1.0f) / 8.0f, sound.getPitch() * 0.5f);
            world3.spawnParticles((ParticleEffect)new BlockStateParticleEffect(ParticleTypes.BLOCK, s), middle.x, middle.y, middle.z, 6, 0.3, 0.3, 0.3, 0.02);
            if (s.getBlock() instanceof RedstoneOreBlock) {
                world3.spawnParticles((ParticleEffect)DustParticleEffect.DEFAULT, middle.x, middle.y, middle.z, 8, 0.45, 0.45, 0.45, 0.0);
            }
        }
        double tick2 = Math.max(1.0, Breaking.ticksHowOnPrepGround((BlockView)world3, b, s, (LivingEntity)who));
        this.made += 1.0 / tick2;
        world3.setBlockBreakingInfo(who.getEntityId(), b, Math.min(9, (int)(this.made * 10.0)));
        if (this.made < 1.0) {
            return;
        }
        world3.setBlockBreakingInfo(who.getEntityId(), b, -1);
        this.beat2 = null;
        boolean owners = FormerOwnerPickaxe.she(pickaxe);
        Map<Item, Integer> was = Pickaxe.oreByHim(who);
        int luck = MineProgress.luck();
        if (luck > 0 && who.getEntityWorld().random.nextDouble() < LUCK[luck]) {
            for (ItemStack thing2 : Block.getDroppedStacks((BlockState)s, (ServerWorld)world3, (BlockPos)b, null, (Entity)who, (ItemStack)ItemStack.EMPTY)) {
                Block.dropStack((World)world3, (BlockPos)b, (ItemStack)thing2);
            }
            world3.spawnParticles((ParticleEffect)ParticleTypes.HAPPY_VILLAGER, middle.x, middle.y, middle.z, 14, 0.45, 0.45, 0.45, 0.0);
            ++doubleName;
            McFriend.LOGGER.info("Боря: удача {} — двойная добыча в {}", luck, b.toShortString());
        }
        world3.breakBlock(b, true, (Entity)who);
        who.underBack(b);
        ++oreVein.mines;
        if (toward.self() && who.ownMine().floor2(b)) {
            toward.floorKnockedOut.add(b.toImmutable());
            McFriend.LOGGER.info("Боря: добыча — руда {} была полом моего хода: выбил, пол починю, когда кончу жилу", b.toShortString());
        }
        if (pickaxe.isDamageable()) {
            pickaxe.damage(1, who.getEntityWorld().random, null);
        }
        Map<Item, Integer> became = Pickaxe.oreByHim(who);
        HashSet<Item> arrived = new HashSet<Item>();
        for (Map.Entry<Item, Integer> e : became.entrySet()) {
            int howMany = e.getValue() - was.getOrDefault(e.getKey(), 0);
            if (howMany <= 0) continue;
            toward.mines(e.getKey(), howMany);
            arrived.add(e.getKey());
        }
        int levelN = MineProgress.addExperience(Mines.weight(oreVein.which));
        Object[] objectArray = new Object[11];
        objectArray[0] = oreVein.which.mark;
        objectArray[1] = b.toShortString();
        objectArray[2] = who.age - this.beatWith;
        objectArray[3] = (int)Math.ceil(tick2);
        objectArray[4] = Mines.weight(oreVein.which);
        objectArray[5] = MineProgress.experience();
        objectArray[6] = MineProgress.needExperience();
        objectArray[7] = levelN > 0 ? ", уровень " + levelN : "";
        Object object = objectArray[8] = pickaxe.isEmpty() ? "сломалась" : pickaxe.getMaxDamage() - pickaxe.getDamage() + " осталось";
        objectArray[9] = FormerOwnerPickaxe.she(pickaxe) ? "хозяйки" : (pickaxe.isEmpty() ? "-" : Registry.ITEM.getId(pickaxe.getItem()).getPath());
        Object[] objectArray2 = new Object[1];
        standsIn = Math.sqrt(Boxes.squaredDistanceTo(new Box(b), new Vec3d(who.getX(), who.getEyeY(), who.getZ())));
        objectArray2[0] = standsIn;
        objectArray[10] = String.format(Locale.ROOT, "%.1f", objectArray2);
        McFriend.LOGGER.info("Боря: добыча — выкопал {} в {} за {} тиков (как ты: {}), +{} опыта ({} из {}{}), кирка: {}, {}, стоял в {} бл", objectArray);
        if (toward.self()) {
            HimselfIntoMine.inTallyTrip(who, b, oreVein.which);
            return;
        }
        for (FirstTime p : FIRST) {
            if (!arrived.contains(p.piece3()) || p.was().getAsBoolean()) continue;
            p.willSay().run();
            this.show2(who, new ItemStack((ItemConvertible)p.piece3()), p.kind());
            return;
        }
        if (owners && !pickaxe.isEmpty() && FormerOwnerPickaxe.remained(pickaxe) <= 5 && !toward.crackleWillSay) {
            toward.crackleWillSay = true;
            this.show2(who, pickaxe, Lines.MINE_PICKAXE_CRACKLE);
        }
    }

    private void show2(BoryaEntity who, ItemStack thing2, Identifier kind) {
        Inventory inventory;
        ItemStack inRightSide = who.getMainHandStack();
        if (!inRightSide.isEmpty() && (inventory = who.bag()) instanceof SimpleInventory) {
            SimpleInventory sack = (SimpleInventory)inventory;
            ItemStack NOT = sack.addStack(inRightSide.copy());
            if (NOT.isEmpty()) {
                who.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            } else if (NOT.getCount() != inRightSide.getCount()) {
                who.setStackInHand(Hand.MAIN_HAND, NOT);
            }
        }
        who.stop();
        ItemStack inLeftSide = who.getOffHandStack();
        if (!inLeftSide.isEmpty()) {
            who.equipStack(EquipmentSlot.OFFHAND, who.stow(inLeftSide));
        }
        if (who.getOffHandStack().isEmpty()) {
            who.equipStack(EquipmentSlot.OFFHAND, Stacks.copyWithCount(thing2, 1));
            who.setEquipmentDropChance(EquipmentSlot.OFFHAND, 0.0f);
            who.pickaxe().show2 = thing2.getItem();
        }
        who.show2(true);
        this.hand = LearnsToDig.whereHand(who);
        who.eyes().look2(this.hand, false);
        this.step2 = Step.SAY;
        if (!Remark.say2(who, kind, this)) {
            this.byTakeShow(who);
        }
    }

    private void say(BoryaEntity who) {
        if (this.hand != null) {
            who.eyes().look2(this.hand, false);
        }
        if (!who.bubble().my(this)) {
            this.byTakeShow(who);
        }
    }

    private void byTakeShow(BoryaEntity who) {
        Pickaxe.byTakeShow(who);
        if (who.pickaxe().oreVein != null) {
            who.toolFor(who.pickaxe().oreVein.ore());
        }
        if (this.hand != null) {
            Gaze.release2(who, this.hand);
        }
        this.hand = null;
        this.step2 = Step.GO;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended;
    }

    @Override
    public void end(BoryaEntity who) {
        World world;
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        if (this.beat2 != null && (world = who.getEntityWorld()) instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            world3.setBlockBreakingInfo(who.getEntityId(), this.beat2, -1);
        }
        Pickaxe.byTakeShow(who);
        if (this.hand != null) {
            Gaze.release2(who, this.hand);
        }
        who.building3(false);
        who.onFoot(false);
        if (this.digOreCrude) {
            who.digBehindBlock(false);
            this.digOreCrude = false;
        }
        this.goals2 = null;
        this.place3 = null;
        this.building = false;
        this.beat2 = null;
        this.hand = null;
        this.trip = -1;
    }

    static {
        FIRST = List.of(new FirstTime(Items.COAL, MineProgress::firstCoal, MineProgress::firstCoalWillSay, Lines.MINE_FIRST_COAL), new FirstTime(Items.IRON_ORE, MineProgress::firstIron, MineProgress::firstIronSaid, Lines.MINE_FIRST_IRON), new FirstTime(Items.LAPIS_LAZULI, MineProgress::firstLapis, MineProgress::firstLapisWillSay, Lines.MINE_FIRST_LAPIS), new FirstTime(Items.GOLD_ORE, () -> MineProgress.firstWas("золото"), () -> MineProgress.firstWillSay("золото"), Lines.MINE_FIRST_GOLD), new FirstTime(Items.REDSTONE, () -> MineProgress.firstWas("красная"), () -> MineProgress.firstWillSay("красная"), Lines.MINE_FIRST_RED), new FirstTime(Items.DIAMOND, () -> MineProgress.firstWas("алмаз"), () -> MineProgress.firstWillSay("алмаз"), Lines.MINE_FIRST_DIAMOND), new FirstTime(Items.EMERALD, () -> MineProgress.firstWas("изумруд"), () -> MineProgress.firstWillSay("изумруд"), Lines.MINE_FIRST_EMERALD));
    }

    private static enum Step {
        GO,
        SAY;

    }

    private record FirstTime(Item piece3, BooleanSupplier was, Runnable willSay, Identifier kind) {
    }

    private record Standing(Vec3d eye2, BlockPos support) {
    }
}

