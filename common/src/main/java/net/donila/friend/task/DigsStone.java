package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class DigsStone implements Task {
    static final int RANK = 1;
    static final int TO_STONE = 8;
    static final int ASIDE = 10;
    static final double SEARCH_TO = 64.0;
    static final int WILL_REACH = 1200;
    static final int WITHOUT_SENSE = 600;
    static final double GO_STEP_AWAY = 1.5;
    static final int NEARBY_SAY_AGAIN = 600;
    static final int ASIDE_NEARBY = 8;
    static final int PLACE_SEARCH = 150;
    static final double STOCK_OFF_FROM_HOME = 3.0;
    static final double YOU_LEAVE = 8.0;
    public static BiConsumer<BlockPos, BlockState> dig;
    private DigsStone.Step step2;
    private boolean ended;
    private Player you;
    private BlockPos top;
    private Direction whereTo;
    private int step;
    private final List<BlockPos> cell2 = new ArrayList<>();
    private Set<Long> own = new HashSet<>();
    private String whySoNo = "";
    private final List<BlockPos> stands2 = new ArrayList<>();
    private int number;
    private BlockPos goals2;
    private BlockPos became;
    private int trip = -1;
    private BlockPos sentOff;
    private long goNotEarly;
    private int notLeftPlace;
    private long stepWith;
    private long diggingOutIn;
    private int diggingOut;
    private int stoneDiggingOut;
    private int stoneWas;
    private int must;
    private Vec3 goFromWhere;
    private long nearbyWillSayIn = -600L;

    @Override
    public String name() {
        return this.step2 == DigsStone.Step.GO ? "идёт за камнем" : "копает себе камень";
    }

    @Override
    public String doing() {
        return (this.you != null ? "рядом с тобой, " : "")
            + "надо "
            + this.must
            + ", выкопал камня "
            + this.stoneDiggingOut
            + " (блоков "
            + this.diggingOut
            + "), клетка "
            + this.number
            + "/"
            + this.cell2.size()
            + (this.goals2 == null ? "" : " " + this.goals2.toShortString());
    }

    @Override
    public int rank() {
        return 1;
    }

    static boolean digNearbyWithYou(BoryaEntity who) {
        return who.tasks().current() instanceof DigsStone toward && toward.you != null;
    }

    static boolean youLeave(BoryaEntity who) {
        return who.tasks().current() instanceof DigsStone toward && toward.youFar(who);
    }

    private boolean youFar(BoryaEntity who) {
        return this.you != null && this.top != null && who.distanceTo(this.you) > 8.0 && this.you.position().distanceTo(Vec3.atBottomCenterOf(this.top)) > 8.0;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.level() instanceof ServerLevel world3
            && WoodenThings.mines2()
            && !who.ordered()
            && !who.isSleeping()
            && !who.isInWater()
            && !who.inFaint()
            && !who.angry()
            && Pickaxe.tierPickaxe() >= 1
            && who.existsPickaxe()) {
            WoodStock z2 = who.stockTree();
            if (who.home().home() == null) {
                this.you = z2.stoneNearby() ? z2.youStands() : null;
                return this.you != null;
            } else if (z2.digStone() <= 0) {
                return false;
            } else {
                Task now2 = who.tasks().current();
                if (now2 != null && !(now2 instanceof NothingToDo) && !(now2 instanceof HomeIdle)) {
                    return false;
                } else if (BlockStock.day(world3) && !Wood.rain(world3, who) && !Sleep.youLayDown(world3, who) && !(who.meters().value("энергия") < 5.0)) {
                    this.you = null;
                    return true;
                } else {
                    return false;
                }
            }
        } else {
            return false;
        }
    }

    @Override
    public void begin(BoryaEntity who) {
        this.ended = false;
        this.number = 0;
        this.goals2 = null;
        this.became = null;
        this.trip = -1;
        this.sentOff = null;
        this.notLeftPlace = 0;
        this.goNotEarly = 0L;
        this.diggingOut = 0;
        this.stoneDiggingOut = 0;
        this.goFromWhere = null;
        this.cell2.clear();
        this.stands2.clear();
        if (who.level() instanceof ServerLevel world3) {
            WoodStock var5 = who.stockTree();
            this.stepWith = world3.getGameTime();
            this.diggingOutIn = this.stepWith;
            this.stoneWas = WoodenThings.stoneByHim(who);
            int decided = var5.digStone();
            this.must = decided > 0 ? decided : WoodenThings.stoneOnPrep(WoodenThings.waitStone(WoodenThings.need2(who), this.stoneWas));
            var5.digStone(0);
            if (this.you != null && this.must <= 0) {
                McFriend.LOGGER.info("Боря: камень — рядом с тобой: камня уже хватает ({}), не копаю", this.stoneWas);
                var5.stoneNearbyGrip();
                this.ended = true;
            } else {
                who.building3(who.existsThanBuilding());
                who.digBehindBlock(true);
                if (this.you != null) {
                    if (!this.ladderNearby(world3, who)) {
                        McFriend.LOGGER.info("Боря: камень — рядом с тобой до {} вниз камня нет, тут не копаю", 8);
                        var5.stoneNearbyEmpty();
                        this.ended = true;
                        return;
                    }

                    this.step2 = DigsStone.Step.DIG;
                    if (this.stepWith - this.nearbyWillSayIn >= 600L) {
                        this.nearbyWillSayIn = this.stepWith;
                        who.answer2(Lines.STONE_NEARBY, this.you);
                    }
                } else {
                    if (!this.ladderHome(world3, who)) {
                        this.ended = true;
                        return;
                    }

                    this.step2 = DigsStone.Step.GO;
                    this.goFromWhere = who.position();
                }

                McFriend.LOGGER
                    .info(
                        "Боря: камень — {}: копаю себе {} камня, лесенка от {} на {}, ступеней {}, клеток в плане {}",
                        new Object[]{
                            this.you != null ? "рядом с тобой" : "дома",
                            this.must,
                            this.top.toShortString(),
                            this.whereTo,
                            this.step == 0 ? "до камня" : this.step,
                            this.cell2.size()
                        }
                    );
            }
        } else {
            this.ended = true;
        }
    }

    private boolean ladderHome(ServerLevel world3, BoryaEntity who) {
        WoodStock z2 = who.stockTree();
        HomeMemory.Home home = who.home().home();
        if (z2.ladder() != null) {
            BlockPos b = z2.ladder();
            boolean loaded = world3.isLoaded(b);
            boolean notByHome2 = BlockStock.offFromEdgeHome(home, b.getX() + 0.5, b.getZ() + 0.5) > 32.0;
            boolean plan = loaded && notByHome2 && this.planIt(world3, b, z2.ladderWhereTo(), home, z2.ladderDeeper());
            boolean existsWhat = plan && this.existsWhatDig(world3);
            if (existsWhat) {
                return true;
            }

            McFriend.LOGGER
                .info(
                    "Боря: камень — своя лесенка {} больше не годится ({}), ищу другое место",
                    b.toShortString(),
                    !loaded
                        ? "не загружена"
                        : (!notByHome2 ? "у дома" : (!plan ? "план не вышел: " + this.whySoNo : "всё выкопано, клеток " + this.cell2.size()))
                );
            z2.withoutStone.add(b);
            z2.ladder(null, Direction.NORTH, 0);
        }

        BlockStock.Pit place3 = who.stockBlock().place3(who, world3, home);
        if (place3 != null && this.tryName(world3, who, home, top(world3, place3.center.getX(), place3.center.getZ()))) {
            return true;
        }

        int cx = (int)Math.floor(home.x());
        int cz = (int)Math.floor(home.z());
        List<BlockPos> place2 = new ArrayList<>();
        int far = 88;

        for (int dx = -far; dx <= far; dx += 4) {
            for (int dz = -far; dz <= far; dz += 4) {
                int x = cx + dx;
                int z = cz + dz;
                double offFrom = BlockStock.offFromEdgeHome(home, x + 0.5, z + 0.5);
                if (offFrom > 35.0 && offFrom <= 64.0 && world3.hasChunkAt(new BlockPos(x, 0, z))) {
                    place2.add(new BlockPos(x, 0, z));
                }
            }
        }

        place2.sort(Comparator.comparingDouble(px -> BlockStock.offFromEdgeHome(home, px.getX() + 0.5, px.getZ() + 0.5)));

        for (BlockPos p : place2.subList(0, Math.min(place2.size(), 150))) {
            BlockPos in = top(world3, p.getX(), p.getZ());
            if (in != null && this.tryName(world3, who, home, in)) {
                return true;
            }
        }

        z2.stoneNoNearby(world3);
        return false;
    }

    private boolean tryName(ServerLevel world3, BoryaEntity who, HomeMemory.Home home, BlockPos in) {
        WoodStock z2 = who.stockTree();
        if (in != null
            && !z2.withoutStone.stream().anyMatch(b -> b.distSqr(in) < 16.0)
            && fitTop(world3, in, home)
            && !(BlockStock.offFromEdgeHome(home, in.getX() + 0.5, in.getZ() + 0.5) <= 35.0)) {
            for (Direction d : sides(in.getX() + 0.5 - home.x(), in.getZ() + 0.5 - home.z())) {
                if (this.planIt(world3, in, d, home, 0)) {
                    z2.ladder(in, d, this.step);
                    return true;
                }
            }

            z2.withoutStone.add(in);
            return false;
        } else {
            return false;
        }
    }

    private boolean ladderNearby(ServerLevel world3, BoryaEntity who) {
        BlockPos there = this.you.blockPosition();
        List<BlockPos> place2 = new ArrayList<>();

        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                if (Math.abs(dx) > 1 || Math.abs(dz) > 1) {
                    BlockPos in = top(world3, there.getX() + dx, there.getZ() + dz);
                    if (in != null
                        && Math.abs(in.getY() - (there.getY() - 1)) <= 2
                        && fitTop(world3, in, null)
                        && who.stockTree().withoutStone.stream().noneMatch(b -> b.distSqr(in) < 9.0)) {
                        place2.add(in);
                    }
                }
            }
        }

        place2.sort(Comparator.comparingDouble(p -> p.distToCenterSqr(who.position())));

        for (BlockPos in : place2) {
            for (Direction d : sides(in.getX() + 0.5 - this.you.getX(), in.getZ() + 0.5 - this.you.getZ())) {
                if (this.planIt(world3, in, d, null, 0)) {
                    return true;
                }
            }
        }

        return false;
    }

    private static BlockPos top(ServerLevel world3, int x, int z) {
        if (!world3.hasChunkAt(new BlockPos(x, 0, z))) {
            return null;
        }

        int y = world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
        return new BlockPos(x, y, z);
    }

    private static boolean fitTop(ServerLevel world3, BlockPos in, HomeMemory.Home home) {
        BlockState s = world3.getBlockState(in);
        if (s.getFluidState().isEmpty()
            && !(s.getBlock() instanceof FallingBlock)
            && (s.is(BlockTags.DIRT) || s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(Blocks.COBBLESTONE) || s.is(Blocks.SNOW_BLOCK))) {
            return !Placed.of(world3).existsNearby(in, 2) && (home == null || !BoryaBed.inHome(home, in)) ? Terrain.standable(world3, in.above(), 1.8) : false;
        } else {
            return false;
        }
    }

    private static List<Direction> sides(double dx, double dz) {
        List<Direction> all = new ArrayList<>(net.minecraft.core.Direction.Plane.HORIZONTAL.stream().toList());
        all.sort(Comparator.comparingDouble(d -> -(d.getStepX() * dx + d.getStepZ() * dz)));
        return all;
    }

    private boolean planIt(ServerLevel world3, BlockPos in, Direction d, HomeMemory.Home home, int step) {
        this.cell2.clear();
        this.stands2.clear();
        boolean first = step <= 0;
        List<BlockPos> cell2 = new ArrayList<>();
        List<BlockPos> stands2 = new ArrayList<>();
        List<BlockPos> floor22 = new ArrayList<>();
        BlockPos pillar2 = in;
        int feet = in.getY() + 1;
        int tier = 0;
        boolean stone2 = false;

        while (first ? !stone2 : tier < step) {
            if (++tier > 8) {
                this.whySoNo = "камня до 8 ступеней нет";
                return false;
            }

            BlockPos with = pillar2.relative(d);
            BlockPos stay = new BlockPos(pillar2.getX(), feet, pillar2.getZ());
            int n2 = feet - 1;
            BlockPos floor2 = new BlockPos(with.getX(), n2 - 1, with.getZ());

            for (int h = 2; h >= 0; h--) {
                cell2.add(new BlockPos(with.getX(), n2 + h, with.getZ()));
                stands2.add(stay);
                floor22.add(floor2);
            }

            stone2 = giveStone(world3.getBlockState(new BlockPos(with.getX(), n2 + 1, with.getZ())));
            pillar2 = with;
            feet = n2;
        }

        int stepCell = cell2.size();

        for (int j = 0; j < (home == null ? 8 : 10); j++) {
            BlockPos with = pillar2.relative(d);
            BlockPos stay = new BlockPos(pillar2.getX(), feet, pillar2.getZ());
            BlockPos floor2 = new BlockPos(with.getX(), feet - 1, with.getZ());
            cell2.add(new BlockPos(with.getX(), feet + 1, with.getZ()));
            stands2.add(stay);
            floor22.add(floor2);
            cell2.add(new BlockPos(with.getX(), feet, with.getZ()));
            stands2.add(stay);
            floor22.add(floor2);
            pillar2 = with;
        }

        Set<Long> plan = new HashSet<>();

        for (BlockPos toward : cell2) {
            plan.add(toward.asLong());
        }

        Placed setDown = Placed.of(world3);
        int fit = cell2.size();

        for (int i = 0; i < cell2.size(); i++) {
            if (!fit(world3, cell2.get(i), home, setDown, plan, first) || !hard(world3, floor22.get(i))) {
                if (i < stepCell) {
                    this.whySoNo = "ступень "
                        + (i / 3 + 1)
                        + ", клетка "
                        + cell2.get(i).toShortString()
                        + " "
                        + world3.getBlockState(cell2.get(i)).getBlock()
                        + ", пол "
                        + world3.getBlockState(floor22.get(i)).getBlock();
                    return false;
                }

                fit = stepCell + (i - stepCell) / 2 * 2;
                break;
            }
        }

        this.cell2.addAll(cell2.subList(0, fit));
        this.stands2.addAll(stands2.subList(0, fit));
        this.own = new HashSet<>();

        for (BlockPos toward : this.cell2) {
            this.own.add(toward.asLong());
        }

        this.top = in;
        this.whereTo = d;
        this.step = tier;
        return true;
    }

    private boolean existsWhatDig(ServerLevel world3) {
        for (BlockPos toward : this.cell2) {
            if (!empty(world3, toward)) {
                return true;
            }
        }

        return false;
    }

    static boolean giveStone(BlockState s) {
        return s.is(Blocks.STONE) || s.is(Blocks.COBBLESTONE) || s.is(Blocks.DEEPSLATE) || s.is(Blocks.COBBLED_DEEPSLATE) || s.is(Blocks.BLACKSTONE);
    }

    private static boolean empty(ServerLevel world3, BlockPos toward) {
        BlockState s = world3.getBlockState(toward);
        return s.isAir() || s.canBeReplaced() && s.getFluidState().isEmpty() && s.getCollisionShape(world3, toward).isEmpty();
    }

    private static boolean hard(ServerLevel world3, BlockPos toward) {
        BlockState s = world3.getBlockState(toward);
        return s.getFluidState().isEmpty() && !s.getCollisionShape(world3, toward).isEmpty();
    }

    private static boolean aboveGround(ServerLevel world3, BlockPos toward) {
        return toward.getY() >= world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, toward.getX(), toward.getZ());
    }

    private static boolean fit(ServerLevel world3, BlockPos toward, HomeMemory.Home home, Placed setDown, Set<Long> plan, boolean first) {
        if (!world3.isLoaded(toward)) {
            return false;
        }

        BlockState s = world3.getBlockState(toward);
        if (empty(world3, toward)) {
            return !first || aboveGround(world3, toward);
        }

        if (s.getFluidState().isEmpty()
            && !(s.getBlock() instanceof FallingBlock)
            && !(s.getBlock() instanceof InfestedBlock)
            && !s.hasBlockEntity()
            && !setDown.exists(toward)
            && (home == null || !BoryaBed.inHome(home, toward))) {
            float hardness = s.getDestroySpeed(world3, toward);
            if (!(hardness < 0.0F) && !(hardness > 3.5F) && (s.is(BlockTags.MINEABLE_WITH_PICKAXE) || s.is(BlockTags.MINEABLE_WITH_SHOVEL))) {
                if (world3.getBlockState(toward.above()).getBlock() instanceof FallingBlock) {
                    return false;
                }

                for (Direction with : Direction.values()) {
                    BlockPos r2 = toward.relative(with);
                    BlockState rs = world3.getBlockState(r2);
                    if (!rs.getFluidState().isEmpty()) {
                        return false;
                    }

                    if (!plan.contains(r2.asLong()) && empty(world3, r2) && !aboveGround(world3, r2)) {
                        return false;
                    }
                }

                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        if (who.level() instanceof ServerLevel world3 && !this.ended) {
            long now2 = world3.getGameTime();
            this.goSay(who);
            if (this.goals2 != null && !empty(world3, this.goals2) && !fit(world3, this.goals2, who.home().home(), Placed.of(world3), this.own, false)) {
                McFriend.LOGGER.info("Боря: камень — клетку {} копать уже нельзя, кончаю", this.goals2.toShortString());
                world3.destroyBlockProgress(who.getId(), this.goals2, -1);
                this.ended = true;
            } else {
                if (this.goals2 == null) {
                    if (!who.onGround()) {
                        return;
                    }

                    if (this.grip(who)) {
                        McFriend.LOGGER.info("Боря: камень — хватает: выкопал камня {}, у меня {}", this.stoneDiggingOut, WoodenThings.stoneByHim(who));
                        if (this.you != null) {
                            who.stockTree().stoneNearbyGrip();
                        }

                        this.ended = true;
                        return;
                    }

                    if (this.step2 == DigsStone.Step.DIG && now2 - this.diggingOutIn > 600L || this.step2 == DigsStone.Step.GO && now2 - this.stepWith > 1200L
                        )
                     {
                        McFriend.LOGGER
                            .info(
                                "Боря: камень — {} с без толку ({}), бросаю это место",
                                (now2 - Math.max(this.diggingOutIn, this.stepWith)) / 20L,
                                this.step2 == DigsStone.Step.GO ? "не дошёл" : "ни блока"
                            );
                        this.bad(who);
                        this.ended = true;
                        return;
                    }

                    while (this.number < this.cell2.size() && empty(world3, this.cell2.get(this.number))) {
                        this.number++;
                    }

                    if (this.number >= this.cell2.size()) {
                        McFriend.LOGGER.info("Боря: камень — лесенка {} кончилась: выкопал камня {}", this.top.toShortString(), this.stoneDiggingOut);
                        who.stockTree().withoutStone.add(this.top);
                        if (this.you == null) {
                            who.stockTree().ladder(null, Direction.NORTH, 0);
                        }

                        this.ended = true;
                        return;
                    }

                    this.goals2 = this.cell2.get(this.number);
                    this.became = this.stands2.get(this.number);
                }

                BlockPos b = this.goals2;

                for (Player player : world3.players()) {
                    if (player.getBoundingBox().intersects(new AABB(b).inflate(0.0, 1.0, 0.0))) {
                        return;
                    }
                }

                if (who.onGround() && net.donila.friend.task.Blocks.tookOut(world3, who.position(), who.getEyePosition(), b)) {
                    if (this.trip >= 0 && who.trip() == this.trip) {
                        who.stop();
                    }

                    this.trip = -1;
                    if (this.step2 == DigsStone.Step.GO) {
                        this.step2 = DigsStone.Step.DIG;
                        this.diggingOutIn = now2;
                    }

                    who.digDoes();
                    BlockState was = world3.getBlockState(b);
                    boolean stone2 = giveStone(was);
                    ItemStack hand = who.getMainHandItem();
                    if (dig != null) {
                        dig.accept(b.immutable(), was);
                    }

                    if (Burrow.diggingOut(who, world3, b, this)) {
                        this.diggingOut++;
                        this.diggingOutIn = now2;
                        this.goals2 = null;
                        if (stone2) {
                            this.stoneDiggingOut++;
                        }

                        if (was.is(BlockTags.MINEABLE_WITH_PICKAXE) && hand == who.getMainHandItem() && hand.getItem() instanceof PickaxeItem) {
                            hand.hurtAndBreak(1, who, EquipmentSlot.MAINHAND);
                        }
                    }
                } else {
                    this.alongWillReach(who, world3, this.became, now2);
                }
            }
        }
    }

    private boolean grip(BoryaEntity who) {
        return this.stoneDiggingOut >= this.must || WoodenThings.waitStone(WoodenThings.need2(who), WoodenThings.stoneByHim(who)).isEmpty();
    }

    private void goSay(BoryaEntity who) {
        if (this.goFromWhere != null) {
            if (this.step2 != DigsStone.Step.GO) {
                this.goFromWhere = null;
            } else if (!(Math.hypot(who.getX() - this.goFromWhere.x, who.getZ() - this.goFromWhere.z) < 1.5)) {
                this.goFromWhere = null;
                if (WoodenThings.youNearby(who) != null) {
                    Object sign = new Object();
                    who.lookForNowSay(Vec3.atCenterOf(this.top.above()), sign);
                    Remark.say2(who, Lines.STONE_GO, sign);
                }
            }
        }
    }

    private void bad(BoryaEntity who) {
        if (this.you != null) {
            who.stockTree().stoneNearbyEmpty();
        } else {
            who.stockTree().withoutStone.add(this.top);
            who.stockTree().ladder(null, Direction.NORTH, 0);
        }
    }

    private void alongWillReach(BoryaEntity who, ServerLevel world3, BlockPos whereTo, long now2) {
        boolean go2 = this.trip >= 0 && who.trip() == this.trip;
        boolean went = this.sentOff == null || !this.sentOff.equals(whereTo);
        if ((!go2 || went) && now2 >= this.goNotEarly) {
            if (!go2 && !went && this.trip >= 0) {
                this.notLeftPlace++;
            }

            if (this.notLeftPlace >= 3) {
                McFriend.LOGGER.info("Боря: камень — до {} трижды не дошёл, бросаю это место", whereTo.toShortString());
                this.bad(who);
                this.ended = true;
                return;
            }

            who.swimming(true);
            who.hurry(this.step2 == DigsStone.Step.GO && who.distanceToSqr(Vec3.atCenterOf(whereTo)) > 256.0);
            if (who.sendTo(whereTo)) {
                this.trip = who.trip();
                this.sentOff = whereTo.immutable();
            } else {
                this.notLeftPlace++;
            }

            this.goNotEarly = now2 + 20L;
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        if (!(!this.ended && who.level() instanceof ServerLevel world3)) {
            return true;
        } else if (BlockStock.sunset(world3)
            || Sleep.youLayDown(world3, who)
            || who.meters().value("энергия") < 3.0
            || !who.existsPickaxe() && this.goals2 != null && giveStone(world3.getBlockState(this.goals2))) {
            return true;
        } else if (world3.isRaining() && world3.isRainingAt(who.blockPosition().above())) {
            return true;
        } else {
            return this.you == null ? false : !this.you.isAlive() || this.you.isSpectator() || who.distanceTo(this.you) > 24.0 || this.youFar(who);
        }
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }

        if (this.goals2 != null) {
            who.level().destroyBlockProgress(who.getId(), this.goals2, -1);
        }

        if (this.you != null && this.you.isAlive() && who.distanceTo(this.you) <= 24.0 && this.youFar(who)) {
            who.answer2(Lines.STONE_BY_RUN, this.you);
        }

        if (this.diggingOut > 0) {
            McFriend.LOGGER
                .info(
                    "Боря: камень — выкопал {} блоков, камня {}, у меня камня {}",
                    new Object[]{this.diggingOut, this.stoneDiggingOut, WoodenThings.stoneByHim(who)}
                );
        }

        who.hurry(false);
        who.building3(false);
        who.digBehindBlock(false);
        this.trip = -1;
        this.goals2 = null;
        this.you = null;
        this.step2 = null;
    }

    private enum Step {
        GO,
        DIG;
    }
}
