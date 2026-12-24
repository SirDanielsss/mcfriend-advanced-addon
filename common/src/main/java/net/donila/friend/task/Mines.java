package net.donila.friend.task;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.BooleanSupplier;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.item.FormerOwnerPickaxe;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Breaking;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RedStoneOreBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class Mines implements Task {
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
    private static final List<Mines.FirstTime> FIRST = List.of(
        new Mines.FirstTime(Items.COAL, MineProgress::firstCoal, MineProgress::firstCoalWillSay, Lines.MINE_FIRST_COAL),
        new Mines.FirstTime(Items.RAW_IRON, MineProgress::firstIron, MineProgress::firstIronSaid, Lines.MINE_FIRST_IRON),
        new Mines.FirstTime(Items.LAPIS_LAZULI, MineProgress::firstLapis, MineProgress::firstLapisWillSay, Lines.MINE_FIRST_LAPIS),
        new Mines.FirstTime(Items.RAW_GOLD, () -> MineProgress.firstWas("золото"), () -> MineProgress.firstWillSay("золото"), Lines.MINE_FIRST_GOLD),
        new Mines.FirstTime(Items.REDSTONE, () -> MineProgress.firstWas("красная"), () -> MineProgress.firstWillSay("красная"), Lines.MINE_FIRST_RED),
        new Mines.FirstTime(Items.DIAMOND, () -> MineProgress.firstWas("алмаз"), () -> MineProgress.firstWillSay("алмаз"), Lines.MINE_FIRST_DIAMOND),
        new Mines.FirstTime(Items.EMERALD, () -> MineProgress.firstWas("изумруд"), () -> MineProgress.firstWillSay("изумруд"), Lines.MINE_FIRST_EMERALD)
    );
    private Mines.Step step2 = Mines.Step.GO;
    private boolean ended;
    private BlockPos goals2;
    private BlockPos place3;
    private int towardGoalsWith;
    private int sentOffIn = -1073741824;
    private int trip = -1;
    private BlockPos sentOffWhereTo;
    private double nearest = Double.MAX_VALUE;
    private BlockPos screen;
    private final Set<Long> wasThere = new HashSet<>();
    private BlockPos towardPlace;
    private BlockPos withHand;
    private boolean onFootSentOff;
    private final Set<Long> onFootNo = new HashSet<>();
    private BlockPos onFootNoFromWhere;
    private int shiftN;
    private Boolean wentOnFoot;
    static final int SHIFT_N = 2;
    private BlockPos beat2;
    private double made;
    private int swing;
    private int beatWith;
    private Vec3 hand;

    static int weight(Underground.Ore which) {
        return switch (which) {
            case COAL -> 1;
            case IRON, RED -> 2;
            case LAPIS, GOLD -> 3;
            case DIAMOND, EMERALD -> 6;
        };
    }

    static boolean show3(ItemStack s) {
        for (Mines.FirstTime p : FIRST) {
            if (s.is(p.piece3())) {
                return true;
            }
        }

        return false;
    }

    private static BlockState light(ServerLevel world3, BlockPos b, BlockState s) {
        if (s.getBlock() instanceof RedStoneOreBlock && !(Boolean)s.getValue(RedStoneOreBlock.LIT)) {
            s = (BlockState)s.setValue(RedStoneOreBlock.LIT, true);
            world3.setBlock(b, s, 3);
        }

        return s;
    }

    @Override
    public String name() {
        return "добывает руду";
    }

    @Override
    public String doing() {
        return switch (this.step2) {
            case GO -> this.beat2 != null ? "копает руду" : (this.building ? "строит к руде" : "идёт к руде");
            case SAY -> "глядит на вещь в руке";
        };
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.tasks().current() == this) {
            return !this.ended;
        } else if (!(who.level() instanceof ServerLevel world3 && Underground.free(who) && !who.isInWater() && !who.isPassenger())) {
            return false;
        } else {
            if (who.ownMine().inTrip()) {
                return false;
            }

            if (!MineProgress.firstDigMay()) {
                if (who.tickCount % 200 == 0) {
                    McFriend.LOGGER.info("Боря: добыча — первый раз жду, пока ты не вернёшься в игру из окна шахты");
                }

                return false;
            } else {
                Pickaxe toward = who.pickaxe();
                if (toward.oreVein != null && !toward.dugTo2(world3, who)) {
                    toward.throwName2(world3, "докапывать нельзя");
                }

                return toward.oreVein != null ? true : toward.found(world3, who) != null;
            }
        }
    }

    @Override
    public void begin(BoryaEntity who) {
        this.ended = false;
        this.step2 = Mines.Step.GO;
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
        if (!(who.level() instanceof ServerLevel world3)) {
            this.ended = true;
        } else {
            Pickaxe var5 = who.pickaxe();
            who.building3(true);
            if (var5.oreVein == null) {
                BlockPos began = var5.found(world3, who);
                if (began == null || !var5.began2(world3, who, began)) {
                    this.ended = true;
                    return;
                }

                MineProgress.firstDigWas();
            }
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!this.ended && who.level() instanceof ServerLevel world3) {
            Pickaxe var6 = who.pickaxe();
            if (this.step2 == Mines.Step.SAY) {
                this.say(who);
            } else {
                Pickaxe.Vein oreVein = var6.oreVein;
                if (oreVein == null) {
                    this.ended = true;
                } else {
                    oreVein.tick2++;
                    boolean self = var6.self();
                    if (Tiredness.tired(who)) {
                        if (!self) {
                            Remark.say2(who, Lines.MINE_TIRED, null);
                        }

                        McFriend.LOGGER.info("Боря: добыча — устал посреди жилы, бросаю");
                        var6.throwName2(world3, "устал");
                        this.ended = true;
                    } else {
                        oreVein.withoutYouDat = self ? 0 : (Pickaxe.you(world3, who, 24.0) == null ? oreVein.withoutYouDat + 1 : 0);
                        if (oreVein.withoutYouDat > 600) {
                            McFriend.LOGGER.info("Боря: добыча — ты дальше {} бл, без тебя копаю уже 30 с, хватит; осталось блоков {}", 24, var6.remained(world3));
                            var6.throwName2(world3, "ты ушёл, 30 секунд");
                            this.ended = true;
                        } else if (oreVein.block2.stream().anyMatch(b -> who.underGround().youBreaksOreVein(b))) {
                            McFriend.LOGGER.info("Боря: добыча — ты ломаешь эту жилу, ухожу");
                            var6.throwName2(world3, "ты её ломаешь");
                            this.ended = true;
                        } else if (!Pickaxe.existsThan(who, oreVein.ore())) {
                            McFriend.LOGGER.info("Боря: добыча — кирки нет, жилу бросаю");
                            var6.throwName2(world3, "кирки нет");
                            this.ended = true;
                        } else {
                            if (this.goals2 == null || !Pickaxe.oreWhether(world3, this.goals2, oreVein.which)) {
                                this.goals2 = var6.next(world3, who, this.goals2);
                                this.place3 = null;
                                this.building = false;
                                this.interference = 0;
                                this.towardGoalsWith = who.tickCount;
                                this.nearest = Double.MAX_VALUE;
                                this.shiftN = 0;
                                this.wentOnFoot = null;
                                this.wasThere.clear();
                                this.screen = null;
                                this.sentOffWhereTo = null;
                                this.beat2 = null;
                                if (this.goals2 == null) {
                                    McFriend.LOGGER.info("Боря: добыча — жила кончилась, добыл блоков {}", oreVein.mines);
                                    var6.dugTo(world3);
                                    this.ended = true;
                                    return;
                                }
                            }

                            this.towardGoals(who, world3, var6);
                        }
                    }
                }
            }
        }
    }

    private void towardGoals(BoryaEntity who, ServerLevel world3, Pickaxe toward) {
        BlockPos b = this.goals2;
        BlockPos there = Pickaxe.whereStands(world3, who);
        boolean tookOut2 = who.onGround()
            && Pickaxe.willReachFor(world3, who, who.getEyePosition(), b)
            && (!b.equals(who.blockPosition().below()) || Pickaxe.mayUnderSelf(world3, b));
        if (tookOut2 && !this.building && !b.equals(this.withHand) && !Pickaxe.willReachFor(world3, who, who.getEyePosition(), b, 2.5)) {
            if (!b.equals(this.placeFor)) {
                this.place3 = Pickaxe.whereGettingUp(world3, who, b);
                this.placeFor = b.immutable();
            }

            if (this.place3 != null && who.blockPosition().equals(this.onFootNoFromWhere) && this.onFootNo.contains(this.place3.asLong())) {
                McFriend.LOGGER
                    .info(
                        "Боря: добыча — к месту поближе {} у {} пешком отсюда не дойти (уже искал), бью отсюда", this.place3.toShortString(), b.toShortString()
                    );
                this.withHand = b.immutable();
            } else {
                tookOut2 = this.place3 == null || !Pickaxe.nearest(who, this.place3, b) || there.equals(this.place3);
            }
        }

        if (tookOut2) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
                this.trip = -1;
            }

            this.beat(who, world3, toward, b);
        } else {
            this.beat2 = null;
            if (this.screen != null) {
                if (who.onGround() && new AABB(this.screen).distanceToSqr(who.getEyePosition()) <= 20.25) {
                    this.towardGoalsWith = who.tickCount;
                    if (Burrow.diggingOut(who, world3, this.screen, this)) {
                        this.interference++;
                        McFriend.LOGGER
                            .info(
                                "Боря: добыча — руду {} с моей стороны закрывал блок {}: выбил его ({} из {})",
                                new Object[]{b.toShortString(), this.screen.toShortString(), this.interference, 4}
                            );
                        this.screen = null;
                        this.place3 = null;
                        this.building = false;
                        this.placeFor = null;
                    }

                    return;
                }

                this.screen = null;
            }

            if (who.onGround() && this.interference < 4 && !Pickaxe.willReachFor(world3, who, who.getEyePosition(), b)) {
                BlockPos interference = Pickaxe.interference(world3, who, b);
                if (interference != null) {
                    if (this.trip >= 0 && who.trip() == this.trip) {
                        who.stop();
                        this.trip = -1;
                    }

                    this.towardGoalsWith = who.tickCount;
                    if (Burrow.diggingOut(who, world3, interference, this)) {
                        this.interference++;
                        this.place3 = null;
                        this.building = false;
                        this.placeFor = null;
                        McFriend.LOGGER
                            .info(
                                "Боря: добыча — руду {} закрывал блок {}: выкопал его ({} из {})",
                                new Object[]{b.toShortString(), interference.toShortString(), this.interference, 4}
                            );
                    }

                    return;
                }
            }

            double to = Math.sqrt(who.distanceToSqr(Vec3.atCenterOf(this.place3 != null ? this.place3 : b)));
            if (to < this.nearest - 0.5) {
                this.nearest = to;
                this.towardGoalsWith = who.tickCount;
            }

            if (this.trip >= 0 && who.trip() == this.trip && who.goalsMove() != null && !who.searchRoad() && this.wasThere.add(who.blockPosition().asLong())) {
                this.towardGoalsWith = who.tickCount;
            }

            if (who.tickCount - this.towardGoalsWith > 240) {
                McFriend.LOGGER.info("Боря: добыча — до {} не добраться за {} с, этот блок пока не трогаю", b.toShortString(), 12);
                toward.cannotReach2(world3, b);
                this.goals2 = null;
            } else {
                Mines.Standing stands = stands(world3, who);
                boolean fromHere = Pickaxe.willReachFor(world3, who, stands.eye2(), b) && (!b.equals(stands.support()) || Pickaxe.mayUnderSelf(world3, b));
                if (this.place3 != null
                    && this.place3.equals(this.towardPlace)
                    && this.trip >= 0
                    && who.trip() == this.trip
                    && Pickaxe.nearest(who, this.place3, b)
                    && !there.equals(this.place3)) {
                    if (fromHere && !this.onFootSentOff) {
                        who.stop();
                        this.trip = -1;
                        this.sentOffIn = -1073741824;
                    } else {
                        if (who.searchRoad()) {
                            return;
                        }

                        if (!who.getRoute().reached() && who.onGround() && fromHere) {
                            McFriend.LOGGER
                                .info(
                                    "Боря: добыча — к месту вплотную {} у {} не пройти ({}), бью отсюда",
                                    new Object[]{this.place3.toShortString(), b.toShortString(), who.getRoute().why()}
                                );
                            this.withHand = b.immutable();
                            return;
                        }
                    }
                }

                if (!this.building
                    && this.onFootSentOff
                    && this.place3 != null
                    && this.place3.equals(this.sentOffWhereTo)
                    && this.trip >= 0
                    && who.trip() != this.trip
                    && !who.searchRoad()
                    && who.onGround()
                    && fromHere
                    && !there.equals(this.place3)) {
                    McFriend.LOGGER
                        .info(
                            "Боря: добыча — к месту поближе {} у {} пешком не дойти ({}), бью отсюда",
                            new Object[]{this.place3.toShortString(), b.toShortString(), who.getRoute().why()}
                        );
                    if (!who.blockPosition().equals(this.onFootNoFromWhere)) {
                        this.onFootNo.clear();
                        this.onFootNoFromWhere = who.blockPosition().immutable();
                    }

                    this.onFootNo.add(this.place3.asLong());
                    this.withHand = b.immutable();
                    this.trip = -1;
                } else if (!this.building && this.shiftN >= 2 && fromHere && who.onGround()) {
                    McFriend.LOGGER
                        .info(
                            "Боря: добыча — к {} подходил то пешком, то с копанием ({} смены): не мечусь, бью отсюда; я в {}",
                            new Object[]{b.toShortString(), this.shiftN, who.blockPosition().toShortString()}
                        );
                    if (this.trip >= 0 && who.trip() == this.trip) {
                        who.stop();
                    }

                    this.withHand = b.immutable();
                    this.trip = -1;
                } else {
                    BlockPos whereTo = this.place3;
                    if (whereTo == null
                        || !whereTo.equals(this.sentOffWhereTo)
                        || this.trip < 0
                        || who.trip() != this.trip
                        || who.goalsMove() == null
                        || !this.building && this.onFootSentOff != fromHere) {
                        if (this.building
                            && this.place3 != null
                            && this.place3.equals(this.sentOffWhereTo)
                            && this.trip >= 0
                            && who.trip() != this.trip
                            && !who.searchRoad()
                            && who.onGround()
                            && !there.equals(this.place3)) {
                            McFriend.LOGGER
                                .info(
                                    "Боря: добыча — к точке {} у {} ходок не довёл ({}), беру другую",
                                    new Object[]{this.place3.toShortString(), b.toShortString(), who.getRoute().why()}
                                );
                            toward.badPlace2(this.place3);
                            this.place3 = null;
                            this.building = false;
                            this.sentOffWhereTo = null;
                            this.trip = -1;
                        }

                        if (this.place3 != null || who.onGround() || who.isInWater() || !b.equals(stands.support()) || !fromHere) {
                            if (who.tickCount - this.sentOffIn >= 20) {
                                this.sentOffIn = who.tickCount;
                                if (this.place3 == null) {
                                    this.place3 = Pickaxe.whereGettingUp(world3, who, b);
                                    this.building = false;
                                }

                                if (this.place3 == null) {
                                    this.place3 = Pickaxe.whereBuilding(world3, who, b);
                                    this.building = this.place3 != null;
                                    if (this.building) {
                                        McFriend.LOGGER
                                            .info(
                                                "Боря: добыча — готового места у {} нет: строю к точке {}, я в {}, блоков {}",
                                                new Object[]{
                                                    b.toShortString(), this.place3.toShortString(), who.blockPosition().toShortString(), Burrow.block(who)
                                                }
                                            );
                                    }
                                }

                                if (this.place3 == null && Pickaxe.placeLava2(world3, who, b)) {
                                    McFriend.LOGGER
                                        .info(
                                            "Боря: добыча — у {} встать можно только ближе трёх клеток к лаве: не беру, мимо; я в {}",
                                            b.toShortString(),
                                            who.blockPosition().toShortString()
                                        );
                                    toward.byLava(world3, b);
                                    this.goals2 = null;
                                } else {
                                    if (this.place3 == null && this.interference < 4) {
                                        BlockPos nearby = Pickaxe.whereGettingUpWithoutRay(world3, who, b);
                                        if (nearby != null && !there.equals(nearby)) {
                                            this.place3 = nearby;
                                            this.placeFor = b.immutable();
                                            return;
                                        }
                                    }

                                    if (this.place3 == null && who.onGround() && this.interference < 4) {
                                        BlockPos closes = Pickaxe.screen(world3, who, b);
                                        if (closes != null) {
                                            if (this.trip >= 0 && who.trip() == this.trip) {
                                                who.stop();
                                                this.trip = -1;
                                            }

                                            McFriend.LOGGER
                                                .info(
                                                    "Боря: добыча — к {} ни встать, ни построить, а с моей стороны её закрывает {}: выбиваю его, я в {}",
                                                    new Object[]{b.toShortString(), closes.toShortString(), who.blockPosition().toShortString()}
                                                );
                                            this.screen = closes;
                                            this.towardGoalsWith = who.tickCount;
                                            return;
                                        }
                                    }

                                    if (this.place3 == null) {
                                        McFriend.LOGGER
                                            .info(
                                                "Боря: добыча — к {} ни встать, ни построить ({}): пока откладываю",
                                                b.toShortString(),
                                                who.existsThanBuilding() ? "точки рядом нет" : "строить нечем"
                                            );
                                        toward.deferred3(b);
                                        this.goals2 = null;
                                    } else if (there.equals(this.place3) && who.onGround()) {
                                        toward.badPlace2(this.place3);
                                        this.place3 = null;
                                        this.building = false;
                                    } else {
                                        boolean sentOff;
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
                                                this.shiftN++;
                                            }

                                            this.wentOnFoot = fromHere;
                                            who.onFoot(fromHere);
                                            this.onFootSentOff = fromHere;
                                            if (toward.self()) {
                                                who.digBehindBlock(!fromHere);
                                                this.digOreCrude = true;
                                            }

                                            sentOff = who.sendTo(this.place3);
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
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private static Mines.Standing stands(ServerLevel world3, BoryaEntity who) {
        if (!who.onGround()) {
            BlockPos under = who.blockPosition();

            for (int i = 0; i <= 4; under = under.below()) {
                VoxelShape form = world3.getBlockState(under).getCollisionShape(world3, under);
                if (!form.isEmpty()) {
                    double top = under.getY() + form.max(Axis.Y);
                    if (top <= who.getY() + 0.01) {
                        return new Mines.Standing(new Vec3(who.getX(), top + who.getEyeHeight(), who.getZ()), under);
                    }
                }

                i++;
            }
        }

        return new Mines.Standing(who.getEyePosition(), who.blockPosition().below());
    }

    private void beat(BoryaEntity who, ServerLevel world3, Pickaxe toward, BlockPos b) {
        Pickaxe.Vein oreVein = toward.oreVein;
        Player you = Pickaxe.you(world3, who, 64.0);
        if (Pickaxe.underByYou(you, b)) {
            toward.cannotReach2(world3, b);
            this.goals2 = null;
        } else {
            if (b.equals(who.blockPosition().below())) {
                if (!Pickaxe.mayUnderSelf(world3, b)) {
                    McFriend.LOGGER.info("Боря: добыча — руда {} под ногами, а под ней лава или пусто: не бью, пока стою на ней", b.toShortString());
                    toward.deferred3(b);
                    this.goals2 = null;
                    return;
                }

                if (!b.equals(this.beat2)) {
                    McFriend.LOGGER
                        .info(
                            "Боря: добыча — руда {} под ногами: бью под собой, опущусь на её место; я в {}",
                            b.toShortString(),
                            who.blockPosition().toShortString()
                        );
                }
            }

            BlockState s = light(world3, b, world3.getBlockState(b));
            if (!b.equals(this.beat2)) {
                this.beat2 = b;
                this.made = 0.0;
                this.swing = 0;
                this.beatWith = who.tickCount;
                toward.otherPickaxe = Pickaxe.masterNNotTake(who, s);
                who.toolFor(s);
                toward.otherPickaxe = false;
            }

            ItemStack pickaxe = who.getMainHandItem();
            if (!pickaxe.isCorrectToolForDrops(s)) {
                this.beat2 = null;
            } else {
                Vec3 middle = Vec3.atCenterOf(b);
                Gaze.eye3(who, middle);
                who.digDoes();
                if (this.swing++ % 6 == 0) {
                    who.swing(InteractionHand.MAIN_HAND);
                    SoundType sound = s.getSoundType();
                    world3.playSound(null, b, sound.getHitSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 8.0F, sound.getPitch() * 0.5F);
                    world3.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, s), middle.x, middle.y, middle.z, 6, 0.3, 0.3, 0.3, 0.02);
                    if (s.getBlock() instanceof RedStoneOreBlock) {
                        world3.sendParticles(DustParticleOptions.REDSTONE, middle.x, middle.y, middle.z, 8, 0.45, 0.45, 0.45, 0.0);
                    }
                }

                double tick2 = Math.max(1.0, Breaking.ticksHowOnPrepGround(world3, b, s, who));
                this.made += 1.0 / tick2;
                world3.destroyBlockProgress(who.getId(), b, Math.min(9, (int)(this.made * 10.0)));
                if (!(this.made < 1.0)) {
                    world3.destroyBlockProgress(who.getId(), b, -1);
                    this.beat2 = null;
                    boolean owners = FormerOwnerPickaxe.she(pickaxe);
                    Map<Item, Integer> was = Pickaxe.oreByHim(who);
                    int luck = MineProgress.luck();
                    if (luck > 0 && who.getRandom().nextDouble() < LUCK[luck]) {
                        for (ItemStack thing2 : Block.getDrops(s, world3, b, null, who, ItemStack.EMPTY)) {
                            Block.popResource(world3, b, thing2);
                        }

                        world3.sendParticles(ParticleTypes.HAPPY_VILLAGER, middle.x, middle.y, middle.z, 14, 0.45, 0.45, 0.45, 0.0);
                        doubleName++;
                        McFriend.LOGGER.info("Боря: удача {} — двойная добыча в {}", luck, b.toShortString());
                    }

                    world3.destroyBlock(b, true, who);
                    who.underBack(b);
                    oreVein.mines++;
                    if (toward.self() && who.ownMine().floor2(b)) {
                        toward.floorKnockedOut.add(b.immutable());
                        McFriend.LOGGER.info("Боря: добыча — руда {} была полом моего хода: выбил, пол починю, когда кончу жилу", b.toShortString());
                    }

                    if (pickaxe.isDamageableItem()) {
                        pickaxe.hurtAndBreak(1, who, EquipmentSlot.MAINHAND);
                    }

                    Map<Item, Integer> became = Pickaxe.oreByHim(who);
                    Set<Item> arrived = new HashSet<>();

                    for (Entry<Item, Integer> e : became.entrySet()) {
                        int howMany = e.getValue() - was.getOrDefault(e.getKey(), 0);
                        if (howMany > 0) {
                            toward.mines(e.getKey(), howMany);
                            arrived.add(e.getKey());
                        }
                    }

                    int levelN = MineProgress.addExperience(weight(oreVein.which));
                    McFriend.LOGGER
                        .info(
                            "Боря: добыча — выкопал {} в {} за {} тиков (как ты: {}), +{} опыта ({} из {}{}), кирка: {}, {}, стоял в {} бл",
                            new Object[]{
                                oreVein.which.mark,
                                b.toShortString(),
                                who.tickCount - this.beatWith,
                                (int)Math.ceil(tick2),
                                weight(oreVein.which),
                                MineProgress.experience(),
                                MineProgress.needExperience(),
                                levelN > 0 ? ", уровень " + levelN : "",
                                pickaxe.isEmpty() ? "сломалась" : pickaxe.getMaxDamage() - pickaxe.getDamageValue() + " осталось",
                                FormerOwnerPickaxe.she(pickaxe) ? "хозяйки" : (pickaxe.isEmpty() ? "-" : BuiltInRegistries.ITEM.getKey(pickaxe.getItem()).getPath()),
                                String.format(Locale.ROOT, "%.1f", standsIn = Math.sqrt(new AABB(b).distanceToSqr(who.getEyePosition())))
                            }
                        );
                    if (toward.self()) {
                        HimselfIntoMine.inTallyTrip(who, b, oreVein.which);
                    } else {
                        for (Mines.FirstTime p : FIRST) {
                            if (arrived.contains(p.piece3()) && !p.was().getAsBoolean()) {
                                p.willSay().run();
                                this.show2(who, new ItemStack(p.piece3()), p.kind());
                                return;
                            }
                        }

                        if (owners && !pickaxe.isEmpty() && FormerOwnerPickaxe.remained(pickaxe) <= 5 && !toward.crackleWillSay) {
                            toward.crackleWillSay = true;
                            this.show2(who, pickaxe, Lines.MINE_PICKAXE_CRACKLE);
                        }
                    }
                }
            }
        }
    }

    private void show2(BoryaEntity who, ItemStack thing2, ResourceLocation kind) {
        ItemStack inRightSide = who.getMainHandItem();
        if (!inRightSide.isEmpty() && who.bag() instanceof SimpleContainer sack) {
            ItemStack NOT = sack.addItem(inRightSide.copy());
            if (NOT.isEmpty()) {
                who.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            } else if (NOT.getCount() != inRightSide.getCount()) {
                who.setItemInHand(InteractionHand.MAIN_HAND, NOT);
            }
        }

        who.stop();
        ItemStack inLeftSide = who.getOffhandItem();
        if (!inLeftSide.isEmpty()) {
            who.setItemSlot(EquipmentSlot.OFFHAND, who.stow(inLeftSide));
        }

        if (who.getOffhandItem().isEmpty()) {
            who.setItemSlot(EquipmentSlot.OFFHAND, thing2.copyWithCount(1));
            who.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
            who.pickaxe().show2 = thing2.getItem();
        }

        who.show2(true);
        this.hand = LearnsToDig.whereHand(who);
        who.eyes().look2(this.hand, false);
        this.step2 = Mines.Step.SAY;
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
        this.step2 = Mines.Step.GO;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended;
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }

        if (this.beat2 != null && who.level() instanceof ServerLevel world3) {
            world3.destroyBlockProgress(who.getId(), this.beat2, -1);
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

    private record FirstTime(Item piece3, BooleanSupplier was, Runnable willSay, ResourceLocation kind) {
    }

    private record Standing(Vec3 eye2, BlockPos support) {
    }

    private enum Step {
        GO,
        SAY;
    }
}
