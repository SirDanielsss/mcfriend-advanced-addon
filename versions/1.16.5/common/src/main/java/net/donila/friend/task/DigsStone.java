/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.minecraft.block.OreBlock;
import net.minecraft.block.Material;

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
import net.donila.friend.task.Burrow;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.donila.friend.task.Wood;
import net.donila.friend.task.Blocks;
import net.donila.friend.task.WoodenThings;
import net.donila.friend.task.BlockStock;
import net.donila.friend.task.WoodStock;
import net.donila.friend.task.Pickaxe;
import net.minecraft.block.BlockState;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.InfestedBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PickaxeItem;
import net.minecraft.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

public final class DigsStone
implements Task {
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
    private Step step2;
    private boolean ended;
    private PlayerEntity you;
    private BlockPos top;
    private Direction whereTo;
    private int step;
    private final List<BlockPos> cell2 = new ArrayList<BlockPos>();
    private Set<Long> own = new HashSet<Long>();
    private String whySoNo = "";
    private final List<BlockPos> stands2 = new ArrayList<BlockPos>();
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
    private Vec3d goFromWhere;
    private long nearbyWillSayIn = -600L;

    @Override
    public String name() {
        return this.step2 == Step.GO ? "идёт за камнем" : "копает себе камень";
    }

    @Override
    public String doing() {
        return (this.you != null ? "рядом с тобой, " : "") + "надо " + this.must + ", выкопал камня " + this.stoneDiggingOut + " (блоков " + this.diggingOut + "), клетка " + this.number + "/" + this.cell2.size() + (String)(this.goals2 == null ? "" : " " + this.goals2.toShortString());
    }

    @Override
    public int rank() {
        return 1;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    static boolean digNearbyWithYou(BoryaEntity who) {
        Task task = who.tasks().current();
        if (!(task instanceof DigsStone)) return false;
        DigsStone toward = (DigsStone)task;
        if (toward.you == null) return false;
        return true;
    }

    static boolean youLeave(BoryaEntity who) {
        DigsStone toward;
        Task task = who.tasks().current();
        return task instanceof DigsStone && (toward = (DigsStone)task).youFar(who);
    }

    private boolean youFar(BoryaEntity who) {
        return this.you != null && this.top != null && (double)who.distanceTo((Entity)this.you) > 8.0 && this.you.getPos().distanceTo(Vec3d.ofBottomCenter((Vec3i)this.top)) > 8.0;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        ServerWorld world3;
        block8: {
            block7: {
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block7;
                world3 = (ServerWorld)world;
                if (WoodenThings.mines2() && !who.ordered() && !who.isSleeping() && !who.isTouchingWater() && !who.inFaint() && !who.angry() && Pickaxe.tierPickaxe() >= 1 && who.existsPickaxe()) break block8;
            }
            return false;
        }
        WoodStock z2 = who.stockTree();
        if (who.home().home() == null) {
            this.you = z2.stoneNearby() ? z2.youStands() : null;
            return this.you != null;
        }
        if (z2.digStone() <= 0) {
            return false;
        }
        Task now2 = who.tasks().current();
        if (now2 != null && !(now2 instanceof NothingToDo) && !(now2 instanceof HomeIdle)) {
            return false;
        }
        if (!BlockStock.day(world3) || Wood.rain(world3, who) || Sleep.youLayDown(world3, who) || who.meters().value("энергия") < 5.0) {
            return false;
        }
        this.you = null;
        return true;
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
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            this.ended = true;
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        WoodStock z2 = who.stockTree();
        this.diggingOutIn = this.stepWith = world3.getTime();
        this.stoneWas = WoodenThings.stoneByHim(who);
        int decided = z2.digStone();
        this.must = decided > 0 ? decided : WoodenThings.stoneOnPrep(WoodenThings.waitStone(WoodenThings.need2(who), this.stoneWas));
        z2.digStone(0);
        if (this.you != null && this.must <= 0) {
            McFriend.LOGGER.info("Боря: камень — рядом с тобой: камня уже хватает ({}), не копаю", this.stoneWas);
            z2.stoneNearbyGrip();
            this.ended = true;
            return;
        }
        who.building3(who.existsThanBuilding());
        who.digBehindBlock(true);
        if (this.you != null) {
            if (!this.ladderNearby(world3, who)) {
                McFriend.LOGGER.info("Боря: камень — рядом с тобой до {} вниз камня нет, тут не копаю", 8);
                z2.stoneNearbyEmpty();
                this.ended = true;
                return;
            }
            this.step2 = Step.DIG;
            if (this.stepWith - this.nearbyWillSayIn >= 600L) {
                this.nearbyWillSayIn = this.stepWith;
                who.answer2(Lines.STONE_NEARBY, this.you);
            }
        } else {
            if (!this.ladderHome(world3, who)) {
                this.ended = true;
                return;
            }
            this.step2 = Step.GO;
            this.goFromWhere = who.getPos();
        }
        McFriend.LOGGER.info("Боря: камень — {}: копаю себе {} камня, лесенка от {} на {}, ступеней {}, клеток в плане {}", new Object[]{this.you != null ? "рядом с тобой" : "дома", this.must, this.top.toShortString(), this.whereTo, this.step == 0 ? "до камня" : Integer.valueOf(this.step), this.cell2.size()});
    }

    private boolean ladderHome(ServerWorld world3, BoryaEntity who) {
        BlockStock.Pit place3;
        WoodStock z2 = who.stockTree();
        HomeMemory.Home home = who.home().home();
        if (z2.ladder() != null) {
            boolean existsWhat;
            BlockPos b = z2.ladder();
            boolean loaded = world3.canSetBlock(b);
            boolean notByHome2 = BlockStock.offFromEdgeHome(home, (double)b.getX() + 0.5, (double)b.getZ() + 0.5) > 32.0;
            boolean plan = loaded && notByHome2 && this.planIt(world3, b, z2.ladderWhereTo(), home, z2.ladderDeeper());
            boolean bl = existsWhat = plan && this.existsWhatDig(world3);
            if (existsWhat) {
                return true;
            }
            McFriend.LOGGER.info("Боря: камень — своя лесенка {} больше не годится ({}), ищу другое место", b.toShortString(), !loaded ? "не загружена" : (!notByHome2 ? "у дома" : (!plan ? "план не вышел: " + this.whySoNo : "всё выкопано, клеток " + this.cell2.size())));
            z2.withoutStone.add(b);
            z2.ladder(null, Direction.NORTH, 0);
        }
        if ((place3 = who.stockBlock().place3(who, world3, home)) != null && this.tryName(world3, who, home, DigsStone.top(world3, place3.center.getX(), place3.center.getZ()))) {
            return true;
        }
        int cx = (int)Math.floor(home.x());
        int cz = (int)Math.floor(home.z());
        ArrayList<BlockPos> place2 = new ArrayList<BlockPos>();
        int far = 88;
        for (int dx = -far; dx <= far; dx += 4) {
            for (int dz = -far; dz <= far; dz += 4) {
                int x = cx + dx;
                int z = cz + dz;
                double offFrom = BlockStock.offFromEdgeHome(home, (double)x + 0.5, (double)z + 0.5);
                if (!(offFrom > 35.0) || !(offFrom <= 64.0) || !world3.isChunkLoaded(new BlockPos(x, 0, z))) continue;
                place2.add(new BlockPos(x, 0, z));
            }
        }
        place2.sort(Comparator.comparingDouble(p -> BlockStock.offFromEdgeHome(home, (double)p.getX() + 0.5, (double)p.getZ() + 0.5)));
        for (BlockPos p2 : place2.subList(0, Math.min(place2.size(), 150))) {
            BlockPos in = DigsStone.top(world3, p2.getX(), p2.getZ());
            if (in == null || !this.tryName(world3, who, home, in)) continue;
            return true;
        }
        z2.stoneNoNearby(world3);
        return false;
    }

    private boolean tryName(ServerWorld world3, BoryaEntity who, HomeMemory.Home home, BlockPos in) {
        WoodStock z2 = who.stockTree();
        if (in == null || z2.withoutStone.stream().anyMatch(b -> b.getSquaredDistance((Vec3i)in) < 16.0) || !DigsStone.fitTop(world3, in, home) || BlockStock.offFromEdgeHome(home, (double)in.getX() + 0.5, (double)in.getZ() + 0.5) <= 35.0) {
            return false;
        }
        for (Direction d : DigsStone.sides((double)in.getX() + 0.5 - home.x(), (double)in.getZ() + 0.5 - home.z())) {
            if (!this.planIt(world3, in, d, home, 0)) continue;
            z2.ladder(in, d, this.step);
            return true;
        }
        z2.withoutStone.add(in);
        return false;
    }

    private boolean ladderNearby(ServerWorld world3, BoryaEntity who) {
        BlockPos there = this.you.getBlockPos();
        ArrayList<BlockPos> place2 = new ArrayList<BlockPos>();
        for (int dx = -4; dx <= 4; ++dx) {
            for (int dz = -4; dz <= 4; ++dz) {
                BlockPos in;
                if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1 || (in = DigsStone.top(world3, there.getX() + dx, there.getZ() + dz)) == null || Math.abs(in.getY() - (there.getY() - 1)) > 2 || !DigsStone.fitTop(world3, in, null) || !who.stockTree().withoutStone.stream().noneMatch(b -> b.getSquaredDistance((Vec3i)in) < 9.0)) continue;
                place2.add(in);
            }
        }
        place2.sort(Comparator.comparingDouble(p -> p.getSquaredDistance(who.getBlockPos())));
        for (BlockPos in : place2) {
            for (Direction d : DigsStone.sides((double)in.getX() + 0.5 - this.you.getX(), (double)in.getZ() + 0.5 - this.you.getZ())) {
                if (!this.planIt(world3, in, d, null, 0)) continue;
                return true;
            }
        }
        return false;
    }

    private static BlockPos top(ServerWorld world3, int x, int z) {
        if (!world3.isChunkLoaded(new BlockPos(x, 0, z))) {
            return null;
        }
        int y = world3.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
        return new BlockPos(x, y, z);
    }

    private static boolean fitTop(ServerWorld world3, BlockPos in, HomeMemory.Home home) {
        BlockState s = world3.getBlockState(in);
        if (!s.getFluidState().isEmpty() || s.getBlock() instanceof FallingBlock || !(s.isOf(net.minecraft.block.Blocks.DIRT) || s.isOf(net.minecraft.block.Blocks.GRASS_BLOCK) || s.isOf(net.minecraft.block.Blocks.COARSE_DIRT) || s.isOf(net.minecraft.block.Blocks.PODZOL)) && !s.getBlock().isIn(BlockTags.BASE_STONE_OVERWORLD) && !s.isOf(net.minecraft.block.Blocks.COBBLESTONE) && !s.isOf(net.minecraft.block.Blocks.SNOW_BLOCK)) {
            return false;
        }
        if (Placed.of(world3).existsNearby(in, 2) || home != null && BoryaBed.inHome(home, in)) {
            return false;
        }
        return Terrain.standable((BlockView)world3, in.up(), 1.8);
    }

    private static List<Direction> sides(double dx, double dz) {
        ArrayList<Direction> all = new ArrayList<Direction>(Direction.Type.HORIZONTAL.stream().toList());
        all.sort(Comparator.comparingDouble(d -> -((double)d.getOffsetX() * dx + (double)d.getOffsetZ() * dz)));
        return all;
    }

    private boolean planIt(ServerWorld world3, BlockPos in, Direction d, HomeMemory.Home home, int step) {
        this.cell2.clear();
        this.stands2.clear();
        boolean first = step <= 0;
        ArrayList<BlockPos> cell2 = new ArrayList<BlockPos>();
        ArrayList<BlockPos> stands2 = new ArrayList<BlockPos>();
        ArrayList<BlockPos> floor22 = new ArrayList<BlockPos>();
        BlockPos pillar2 = in;
        int feet = in.getY() + 1;
        int tier = 0;
        boolean stone2 = false;
        while (first ? !stone2 : tier < step) {
            if (++tier > 8) {
                this.whySoNo = "камня до 8 ступеней нет";
                return false;
            }
            BlockPos with = pillar2.offset(d);
            BlockPos stay = new BlockPos(pillar2.getX(), feet, pillar2.getZ());
            int n2 = feet - 1;
            BlockPos floor2 = new BlockPos(with.getX(), n2 - 1, with.getZ());
            for (int h = 2; h >= 0; --h) {
                cell2.add(new BlockPos(with.getX(), n2 + h, with.getZ()));
                stands2.add(stay);
                floor22.add(floor2);
            }
            stone2 = DigsStone.giveStone(world3.getBlockState(new BlockPos(with.getX(), n2 + 1, with.getZ())));
            pillar2 = with;
            feet = n2;
        }
        int stepCell = cell2.size();
        for (int j = 0; j < (home == null ? 8 : 10); ++j) {
            BlockPos with = pillar2.offset(d);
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
        HashSet<Long> plan = new HashSet<Long>();
        for (BlockPos toward : cell2) {
            plan.add(toward.asLong());
        }
        Placed setDown = Placed.of(world3);
        int fit = cell2.size();
        for (int i = 0; i < cell2.size(); ++i) {
            if (DigsStone.fit(world3, (BlockPos)cell2.get(i), home, setDown, plan, first) && DigsStone.hard(world3, (BlockPos)floor22.get(i))) continue;
            if (i < stepCell) {
                this.whySoNo = "ступень " + (i / 3 + 1) + ", клетка " + ((BlockPos)cell2.get(i)).toShortString() + " " + String.valueOf(world3.getBlockState((BlockPos)cell2.get(i)).getBlock()) + ", пол " + String.valueOf(world3.getBlockState((BlockPos)floor22.get(i)).getBlock());
                return false;
            }
            fit = stepCell + (i - stepCell) / 2 * 2;
            break;
        }
        this.cell2.addAll(cell2.subList(0, fit));
        this.stands2.addAll(stands2.subList(0, fit));
        this.own = new HashSet<Long>();
        for (BlockPos toward : this.cell2) {
            this.own.add(toward.asLong());
        }
        this.top = in;
        this.whereTo = d;
        this.step = tier;
        return true;
    }

    private boolean existsWhatDig(ServerWorld world3) {
        for (BlockPos toward : this.cell2) {
            if (DigsStone.empty(world3, toward)) continue;
            return true;
        }
        return false;
    }

    static boolean giveStone(BlockState s) {
        return s.isOf(net.minecraft.block.Blocks.STONE) || s.isOf(net.minecraft.block.Blocks.COBBLESTONE) || s.isOf(net.minecraft.block.Blocks.BLACKSTONE);
    }

    private static boolean empty(ServerWorld world3, BlockPos toward) {
        BlockState s = world3.getBlockState(toward);
        return s.isAir() || s.getMaterial().isReplaceable() && s.getFluidState().isEmpty() && s.getCollisionShape((BlockView)world3, toward).isEmpty();
    }

    private static boolean hard(ServerWorld world3, BlockPos toward) {
        BlockState s = world3.getBlockState(toward);
        return s.getFluidState().isEmpty() && !s.getCollisionShape((BlockView)world3, toward).isEmpty();
    }

    private static boolean aboveGround(ServerWorld world3, BlockPos toward) {
        return toward.getY() >= world3.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, toward.getX(), toward.getZ());
    }

    private static boolean fit(ServerWorld world3, BlockPos toward, HomeMemory.Home home, Placed setDown, Set<Long> plan, boolean first) {
        if (!world3.canSetBlock(toward)) {
            return false;
        }
        BlockState s = world3.getBlockState(toward);
        if (DigsStone.empty(world3, toward)) {
            return !first || DigsStone.aboveGround(world3, toward);
        }
        if (!s.getFluidState().isEmpty() || s.getBlock() instanceof FallingBlock || s.getBlock() instanceof InfestedBlock || s.getBlock().hasBlockEntity() || setDown.exists(toward) || home != null && BoryaBed.inHome(home, toward)) {
            return false;
        }
        float hardness = s.getHardness((BlockView)world3, toward);
        if (hardness < 0.0f || hardness > 3.5f || !(s.getMaterial() == Material.STONE || s.getMaterial() == Material.METAL || s.getBlock() instanceof OreBlock) && !(s.getMaterial() == Material.SOIL || s.getMaterial() == Material.AGGREGATE || s.getMaterial() == Material.SOLID_ORGANIC || s.getMaterial() == Material.ORGANIC_PRODUCT)) {
            return false;
        }
        if (world3.getBlockState(toward.up()).getBlock() instanceof FallingBlock) {
            return false;
        }
        for (Direction with : Direction.values()) {
            BlockPos r2 = toward.offset(with);
            BlockState rs = world3.getBlockState(r2);
            if (!rs.getFluidState().isEmpty()) {
                return false;
            }
            if (plan.contains(r2.asLong()) || !DigsStone.empty(world3, r2) || DigsStone.aboveGround(world3, r2)) continue;
            return false;
        }
        return true;
    }

    @Override
    public void tick(BoryaEntity who) {
        ServerWorld world3;
        block21: {
            block20: {
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block20;
                world3 = (ServerWorld)world;
                if (!this.ended) break block21;
            }
            return;
        }
        long now2 = world3.getTime();
        this.goSay(who);
        if (this.goals2 != null && !DigsStone.empty(world3, this.goals2) && !DigsStone.fit(world3, this.goals2, who.home().home(), Placed.of(world3), this.own, false)) {
            McFriend.LOGGER.info("Боря: камень — клетку {} копать уже нельзя, кончаю", this.goals2.toShortString());
            world3.setBlockBreakingInfo(who.getEntityId(), this.goals2, -1);
            this.ended = true;
            return;
        }
        if (this.goals2 == null) {
            if (!who.isOnGround()) {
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
            if (this.step2 == Step.DIG && now2 - this.diggingOutIn > 600L || this.step2 == Step.GO && now2 - this.stepWith > 1200L) {
                McFriend.LOGGER.info("Боря: камень — {} с без толку ({}), бросаю это место", ((now2 - Math.max(this.diggingOutIn, this.stepWith)) / 20L), (this.step2 == Step.GO ? "не дошёл" : "ни блока"));
                this.bad(who);
                this.ended = true;
                return;
            }
            while (this.number < this.cell2.size() && DigsStone.empty(world3, this.cell2.get(this.number))) {
                ++this.number;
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
        for (PlayerEntity player : world3.getPlayers()) {
            if (!player.getBoundingBox().intersects(new Box(b).expand(0.0, 1.0, 0.0))) continue;
            return;
        }
        if (who.isOnGround() && Blocks.tookOut(world3, who.getPos(), new Vec3d(who.getX(), who.getEyeY(), who.getZ()), b)) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
            }
            this.trip = -1;
            if (this.step2 == Step.GO) {
                this.step2 = Step.DIG;
                this.diggingOutIn = now2;
            }
            who.digDoes();
            BlockState was = world3.getBlockState(b);
            boolean stone2 = DigsStone.giveStone(was);
            ItemStack hand = who.getMainHandStack();
            if (dig != null) {
                dig.accept(b.toImmutable(), was);
            }
            if (Burrow.diggingOut(who, world3, b, this)) {
                ++this.diggingOut;
                this.diggingOutIn = now2;
                this.goals2 = null;
                if (stone2) {
                    ++this.stoneDiggingOut;
                }
                if ((was.getMaterial() == Material.STONE || was.getMaterial() == Material.METAL || was.getBlock() instanceof OreBlock) && hand == who.getMainHandStack() && hand.getItem() instanceof PickaxeItem) {
                    hand.damage(1, who.getEntityWorld().random, null);
                }
            }
            return;
        }
        this.alongWillReach(who, world3, this.became, now2);
    }

    private boolean grip(BoryaEntity who) {
        return this.stoneDiggingOut >= this.must || WoodenThings.waitStone(WoodenThings.need2(who), WoodenThings.stoneByHim(who)).isEmpty();
    }

    private void goSay(BoryaEntity who) {
        if (this.goFromWhere == null) {
            return;
        }
        if (this.step2 != Step.GO) {
            this.goFromWhere = null;
            return;
        }
        if (Math.hypot(who.getX() - this.goFromWhere.x, who.getZ() - this.goFromWhere.z) < 1.5) {
            return;
        }
        this.goFromWhere = null;
        if (WoodenThings.youNearby(who) == null) {
            return;
        }
        Object sign = new Object();
        who.lookForNowSay(Vec3d.ofCenter((Vec3i)this.top.up()), sign);
        Remark.say2(who, Lines.STONE_GO, sign);
    }

    private void bad(BoryaEntity who) {
        if (this.you != null) {
            who.stockTree().stoneNearbyEmpty();
            return;
        }
        who.stockTree().withoutStone.add(this.top);
        who.stockTree().ladder(null, Direction.NORTH, 0);
    }

    private void alongWillReach(BoryaEntity who, ServerWorld world3, BlockPos whereTo, long now2) {
        boolean went;
        boolean go2 = this.trip >= 0 && who.trip() == this.trip;
        boolean bl = went = this.sentOff == null || !this.sentOff.equals(whereTo);
        if ((!go2 || went) && now2 >= this.goNotEarly) {
            if (!go2 && !went && this.trip >= 0) {
                ++this.notLeftPlace;
            }
            if (this.notLeftPlace >= 3) {
                McFriend.LOGGER.info("Боря: камень — до {} трижды не дошёл, бросаю это место", whereTo.toShortString());
                this.bad(who);
                this.ended = true;
                return;
            }
            who.swimming(true);
            who.hurry(this.step2 == Step.GO && who.squaredDistanceTo(Vec3d.ofCenter((Vec3i)whereTo)) > 256.0);
            if (who.WalkTo(whereTo)) {
                this.trip = who.trip();
                this.sentOff = whereTo.toImmutable();
            } else {
                ++this.notLeftPlace;
            }
            this.goNotEarly = now2 + 20L;
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        World world;
        if (this.ended || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return true;
        }
        ServerWorld world3 = (ServerWorld)world;
        if (BlockStock.sunset(world3) || Sleep.youLayDown(world3, who) || who.meters().value("энергия") < 3.0 || !who.existsPickaxe() && this.goals2 != null && DigsStone.giveStone(world3.getBlockState(this.goals2))) {
            return true;
        }
        if (world3.isRaining() && world3.hasRain(who.getBlockPos().up())) {
            return true;
        }
        if (this.you == null) {
            return false;
        }
        return !this.you.isAlive() || this.you.isSpectator() || (double)who.distanceTo((Entity)this.you) > 24.0 || this.youFar(who);
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        if (this.goals2 != null) {
            who.getEntityWorld().setBlockBreakingInfo(who.getEntityId(), this.goals2, -1);
        }
        if (this.you != null && this.you.isAlive() && (double)who.distanceTo((Entity)this.you) <= 24.0 && this.youFar(who)) {
            who.answer2(Lines.STONE_BY_RUN, this.you);
        }
        if (this.diggingOut > 0) {
            McFriend.LOGGER.info("Боря: камень — выкопал {} блоков, камня {}, у меня камня {}", new Object[]{this.diggingOut, this.stoneDiggingOut, WoodenThings.stoneByHim(who)});
        }
        who.hurry(false);
        who.building3(false);
        who.digBehindBlock(false);
        this.trip = -1;
        this.goals2 = null;
        this.you = null;
        this.step2 = null;
    }

    private static enum Step {
        GO,
        DIG;

    }
}

