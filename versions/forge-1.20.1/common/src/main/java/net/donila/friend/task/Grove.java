package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.module.dynamictrees.DynamicTreesModule;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.talk.Lines;
import net.donila.friend.wood.Trees;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class Grove {
    static final int CELL2 = 5;
    static final int CELL = 4;
    static final int SIDES = 20;
    static final double OFF_FROM_HOME = 32.0;
    static final double TO_HOME = 64.0;
    public static final double BY_HOME = 64.0;
    static final int GO_WITH = 10;
    static final long WITH_TAKE_AFTER = 1200L;
    static final long WILL_VANISH = 6000L;
    static final double BEHIND_SAPLING_TO = 64.0;
    static final int LOG_HOUSE = 12;
    static final long SEARCH_AGAIN = 1200L;
    static final int BAD = 24;
    static final int CANDIDATE = 400;
    static final int STACK = 64;
    static final double YOU_DAT_LISTEN = 16.0;
    static final int CHEST_TO = 24;
    static final long SECOND_NOT_LATER = 4800L;
    static final long HOLD = 60L;
    public static boolean onPrepWall = Boolean.getBoolean("mcfriend.grove.stand");
    private static final boolean WALL = System.getProperty("fabric-api.gametest") != null;
    private BlockPos corner2;
    private int[] top;
    private boolean planted2;
    private boolean plantMore;
    private final List<Grove.Felled> logHouse2 = new ArrayList<>();
    private long holdTo = -4611686018427387904L;
    private long searchIn = -4611686018427387904L;
    private Object answerOnPrep;

    public static boolean off() {
        return WALL && !onPrepWall;
    }

    public boolean exists() {
        return this.corner2 != null && this.planted2;
    }

    boolean plantMore() {
        return this.plantMore;
    }

    void plantMore(boolean yes) {
        this.plantMore = yes;
    }

    public Set<String> mark2() {
        return Set.of(this.exists() ? "роща есть" : "рощи нет");
    }

    public boolean inGrove(BlockPos p) {
        return this.corner2 != null
            && p.getX() >= this.corner2.getX()
            && p.getX() < this.corner2.getX() + 20
            && p.getZ() >= this.corner2.getZ()
            && p.getZ() < this.corner2.getZ() + 20;
    }

    public boolean own(Trees.Tree d3) {
        return d3 != null && !off() && this.inGrove(d3.lower());
    }

    public boolean giant(Trees.Tree d3) {
        return d3 != null && d3.giant() && !this.own(d3);
    }

    public static boolean byHome(BoryaEntity who) {
        HomeMemory.Home home = who.home().home();
        return home != null && BlockStock.offFromEdgeHome(home, who.getX(), who.getZ()) <= 64.0;
    }

    public void logHouse(ServerLevel world3, Trees.Tree d3) {
        if (d3 != null && !off()) {
            long now2 = world3.getGameTime();
            this.logHouse2.removeIf(with -> with.lower().equals(d3.lower()) || now2 - with.whenName() >= 6000L || with.whenName() > now2);
            this.logHouse2.add(new Grove.Felled(d3.lower().immutable(), d3.frameBox(), now2, this.inGrove(d3.lower()), 0));

            while (this.logHouse2.size() > 12) {
                this.logHouse2.remove(0);
            }

            McFriend.LOGGER.info("Боря: роща — срубил дерево {}{}, через минуту за саженцами", d3.lower().toShortString(), this.inGrove(d3.lower()) ? " (в роще)" : "");
        }
    }

    List<Grove.Felled> call(ServerLevel world3, BoryaEntity who) {
        long now2 = world3.getGameTime();
        this.logHouse2.removeIf(withX -> now2 - withX.whenName() >= 6000L || withX.whenName() > now2);
        long last2 = Long.MIN_VALUE;
        long earlySecond = Long.MAX_VALUE;

        for (Grove.Felled with : this.logHouse2) {
            last2 = Math.max(last2, with.whenName());
            if (with.call() > 0) {
                earlySecond = Math.min(earlySecond, with.whenName());
            }
        }

        boolean first = last2 != Long.MIN_VALUE && now2 - last2 >= 1200L;
        boolean second = earlySecond != Long.MAX_VALUE && (now2 - earlySecond >= 4800L || !this.leafHang(world3));
        if (second) {
            this.logHouse2.removeIf(withX -> withX.call() > 0 && world3.isLoaded(withX.lower()) && !saplingLying(world3, withX));
        }

        List<Grove.Felled> whereTo = new ArrayList<>();

        for (Grove.Felled with : this.logHouse2) {
            if ((with.call() == 0 ? first : second) && world3.isLoaded(with.lower()) && !(Math.sqrt(who.distanceToSqr(Vec3.atBottomCenterOf(with.lower()))) > 64.0)) {
                whereTo.add(with);
            }
        }

        if (whereTo.stream().noneMatch(withX -> saplingLying(world3, withX))) {
            return List.of();
        }

        whereTo.sort(Comparator.comparingDouble(withX -> who.distanceToSqr(Vec3.atBottomCenterOf(withX.lower()))));
        return whereTo;
    }

    private boolean leafHang(ServerLevel world3) {
        for (Grove.Felled with : this.logHouse2) {
            if (with.call() != 0 && world3.isLoaded(with.lower())) {
                AABB r2 = with.frameBox();

                for (BlockPos p : BlockPos.betweenClosed(
                    Mth.floor(r2.minX),
                    Mth.floor(r2.minY),
                    Mth.floor(r2.minZ),
                    Mth.ceil(r2.maxX) - 1,
                    Mth.ceil(r2.maxY) - 1,
                    Mth.ceil(r2.maxZ) - 1
                )) {
                    BlockState s = world3.getBlockState(p);
                    if (s.getBlock() instanceof LeavesBlock && !(Boolean)s.getValue(LeavesBlock.PERSISTENT) && (Integer)s.getValue(LeavesBlock.DISTANCE) >= 7) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    static List<ItemEntity> lying(ServerLevel world3, Grove.Felled with) {
        return world3.getEntitiesOfClass(
            ItemEntity.class, with.frameBox(), e -> e.isAlive() && Wood.fallenWithTree(e.getItem()) && !(e.getOwner() instanceof Player) && onPrepGround(world3, e, with)
        );
    }

    private static boolean onPrepGround(ServerLevel world3, ItemEntity e, Grove.Felled with) {
        if (e.getY() > with.lower().getY() + 1.5) {
            return false;
        }

        BlockPos under = BlockPos.containing(e.getX(), e.getY() - 0.2, e.getZ());
        return !world3.getBlockState(under).is(BlockTags.LEAVES);
    }

    static boolean saplingLying(ServerLevel world3, Grove.Felled with) {
        return lying(world3, with).stream().anyMatch(e -> e.getItem().is(ItemTags.SAPLINGS));
    }

    void withTake(List<Grove.Felled> which) {
        for (Grove.Felled with : which) {
            int i = this.logHouse2.indexOf(with);
            if (i >= 0) {
                if (with.call() == 0) {
                    this.logHouse2.set(i, new Grove.Felled(with.lower(), with.frameBox(), with.whenName(), with.inGrove(), 1));
                } else {
                    this.logHouse2.remove(i);
                }
            }
        }
    }

    public boolean hold2(long now2) {
        return now2 < this.holdTo;
    }

    void hold(long now2) {
        this.holdTo = now2 + 60L;
    }

    void release2() {
        this.holdTo = -4611686018427387904L;
    }

    boolean timeToPlanted(ServerLevel world3, BoryaEntity who) {
        HomeMemory.Home home = who.home().home();
        if (home != null && mayGo(world3, who)) {
            int exists = inChest(world3, home) + inSack(who);
            return exists >= 10 || this.plantMore && exists > 0 ? this.place3(world3, who) && !pours(world3, this.middle()) && this.must(world3) > 0 : false;
        } else {
            return false;
        }
    }

    boolean plantMoreStill(ServerLevel world3) {
        return this.plantMore && this.corner2 != null && this.must(world3) > 0;
    }

    boolean nearby(BoryaEntity who) {
        if (who.stockBlock().byOwnHome(who)) {
            return true;
        }

        BlockPos ts = this.corner2 == null ? null : this.middle();
        return ts != null && Math.hypot(who.getX() - (ts.getX() + 0.5), who.getZ() - (ts.getZ() + 0.5)) <= 20.0;
    }

    static int cellInSack(BoryaEntity who) {
        int dark = net.donila.friend.box.Box.count(who.bag(), s -> s.is(Items.DARK_OAK_SAPLING));
        return inSack(who) - dark + dark / 4;
    }

    static List<BlockPos> chest2(ServerLevel world3, HomeMemory.Home home) {
        List<BlockPos> all = new ArrayList<>();
        int cx = Mth.floor(home.x());
        int cz = Mth.floor(home.z());

        for (BlockPos p : BlockPos.betweenClosed(cx - 24, home.lower() - 1, cz - 24, cx + 24, home.top() + 1, cz + 24)) {
            if (world3.isLoaded(p)) {
                BlockState s = world3.getBlockState(p);
                if (s.getBlock() instanceof ChestBlock
                    && !net.donila.friend.box.Box.trapped(world3, p)
                    && BoryaBed.inHome(home, p)
                    && (!s.hasProperty(ChestBlock.TYPE) || s.getValue(ChestBlock.TYPE) != ChestType.LEFT)
                    && net.donila.friend.box.Box.at(world3, p) != null) {
                    all.add(p.immutable());
                }
            }
        }

        return all;
    }

    static boolean sapling(ItemStack s) {
        return !s.isEmpty() && (DynamicTreesModule.seed(s.getItem()) || s.is(ItemTags.SAPLINGS) && s.getItem() instanceof BlockItem);
    }

    static int inChest(ServerLevel world3, HomeMemory.Home home) {
        int n = 0;

        for (BlockPos p : chest2(world3, home)) {
            n += net.donila.friend.box.Box.count(net.donila.friend.box.Box.at(world3, p), Grove::sapling);
        }

        return n;
    }

    static int inSack(BoryaEntity who) {
        return net.donila.friend.box.Box.count(who.bag(), Grove::sapling);
    }

    static boolean placeExists(Container boxN) {
        if (boxN == null) {
            return false;
        }

        for (int i = 0; i < boxN.getContainerSize(); i++) {
            ItemStack s = boxN.getItem(i);
            if (s.isEmpty() || sapling(s) && s.getCount() < s.getMaxStackSize()) {
                return true;
            }
        }

        return false;
    }

    static BlockPos chestWithPlace(ServerLevel world3, BoryaEntity who, HomeMemory.Home home) {
        BlockPos nearest = null;
        double far = Double.MAX_VALUE;

        for (BlockPos p : chest2(world3, home)) {
            double d = who.distanceToSqr(Vec3.atCenterOf(p));
            if (d < far && placeExists(net.donila.friend.box.Box.at(world3, p))) {
                nearest = p;
                far = d;
            }
        }

        return nearest;
    }

    static BlockPos chestSapling(ServerLevel world3, HomeMemory.Home home) {
        BlockPos better = null;
        int more = 0;

        for (BlockPos p : chest2(world3, home)) {
            int n = net.donila.friend.box.Box.count(net.donila.friend.box.Box.at(world3, p), Grove::sapling);
            if (n > more) {
                better = p;
                more = n;
            }
        }

        return better;
    }

    static int take2(BoryaEntity who, Container boxN, int cell2) {
        int take = 0;
        int remained = cell2;

        for (int i = 0; i < boxN.getContainerSize() && remained > 0; i++) {
            ItemStack s = boxN.getItem(i);
            if (sapling(s)) {
                Item what = s.getItem();
                int must = what == Items.DARK_OAK_SAPLING ? Math.min(s.getCount() / 4, remained) * 4 : Math.min(s.getCount(), remained);
                if (must > 0) {
                    int n = net.donila.friend.box.Box.move(boxN, who.bag(), x -> x.is(what), must);
                    take += n;
                    remained -= what == Items.DARK_OAK_SAPLING ? n / 4 : n;
                }
            }
        }

        boxN.setChanged();
        who.bag().setChanged();
        return take;
    }

    boolean place3(ServerLevel world3, BoryaEntity who) {
        HomeMemory.Home home = who.home().home();
        if (home == null) {
            return false;
        }

        if (this.corner2 != null) {
            double offFrom = BlockStock.offFromEdgeHome(home, this.corner2.getX() + 10.0, this.corner2.getZ() + 10.0);
            if (offFrom > 32.0 && offFrom <= 104.0) {
                return true;
            }

            McFriend.LOGGER.info("Боря: роща — дом теперь в {} блоках от неё, ищу новое место", Math.round(offFrom));
            this.corner2 = null;
            this.top = null;
            this.planted2 = false;
            this.plantMore = false;
        }

        long now2 = world3.getGameTime();
        if (now2 - this.searchIn < 1200L) {
            return false;
        }

        this.searchIn = now2;
        return this.found(world3, who, home);
    }

    private boolean found(ServerLevel world3, BoryaEntity who, HomeMemory.Home home) {
        double minX = home.x();
        double maxX = home.x();
        double minZ = home.z();
        double maxZ = home.z();

        for (float x : home.cornerX()) {
            minX = Math.min(minX, x);
            maxX = Math.max(maxX, x);
        }

        for (float z : home.cornerZ()) {
            minZ = Math.min(minZ, z);
            maxZ = Math.max(maxZ, z);
        }

        List<double[]> candidate = new ArrayList<>();

        for (int x = Mth.floor(minX - 64.0 - 20.0); x <= Mth.ceil(maxX + 64.0); x += 4) {
            for (int z = Mth.floor(minZ - 64.0 - 20.0); z <= Mth.ceil(maxZ + 64.0); z += 4) {
                double ts = BlockStock.offFromEdgeHome(home, x + 10.0, z + 10.0);
                if (!(ts > 64.0)
                    && !(BlockStock.offFromEdgeHome(home, x, z) < 32.0)
                    && !(BlockStock.offFromEdgeHome(home, x + 20, z) < 32.0)
                    && !(BlockStock.offFromEdgeHome(home, x, z + 20) < 32.0)
                    && !(BlockStock.offFromEdgeHome(home, x + 20, z + 20) < 32.0)
                    && !(BlockStock.offFromEdgeHome(home, x + 10.0, z) < 32.0)
                    && !(BlockStock.offFromEdgeHome(home, x + 10.0, z + 20) < 32.0)
                    && !(BlockStock.offFromEdgeHome(home, x, z + 10.0) < 32.0)
                    && !(BlockStock.offFromEdgeHome(home, x + 20, z + 10.0) < 32.0)) {
                    candidate.add(new double[]{x, z, ts});
                }
            }
        }

        candidate.sort((a, b) -> Double.compare(a[2], b[2]));
        BlockStock.Pit pit = who.stockBlock().place3();
        int checked = 0;

        for (double[] toward : candidate) {
            if (checked++ >= 400) {
                break;
            }

            int x = (int)toward[0];
            int z = (int)toward[1];
            if (pit == null || pit.center.getX() <= x - 12 || pit.center.getX() >= x + 20 + 12 || pit.center.getZ() <= z - 12 || pit.center.getZ() >= z + 20 + 12) {
                int[] height = tookOff(world3, x, z);
                if (height != null) {
                    this.corner2 = new BlockPos(x, height[0], z);
                    this.top = height;
                    this.planted2 = false;
                    McFriend.LOGGER
                        .info(
                            "Боря: роща — место {} … {}, середина в {} блоках от края дома",
                            new Object[]{
                                this.corner2.toShortString(), new BlockPos(x + 20 - 1, height[height.length - 1], z + 20 - 1).toShortString(), Math.round(toward[2])
                            }
                        );
                    return true;
                }
            }
        }

        McFriend.LOGGER.info("Боря: роща — места нет (кандидатов {}, проверил {})", candidate.size(), Math.min(checked, candidate.size()));
        return false;
    }

    private static int[] tookOff(ServerLevel world3, int x0, int z0) {
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                if (!pillarFit(world3, x0 + i * 4 + 1, z0 + j * 4 + 1)) {
                    return null;
                }
            }
        }

        int[] top = new int[400];
        int bad = 0;
        int lower = Integer.MAX_VALUE;
        int height = Integer.MIN_VALUE;

        for (int dx = 0; dx < 20; dx++) {
            for (int dz = 0; dz < 20; dz++) {
                int x = x0 + dx;
                int z = z0 + dz;
                if (!world3.isLoaded(new BlockPos(x, 0, z))) {
                    return null;
                }

                int y = BlockStock.Pit.topPillar(world3, x, z);
                top[dx * 20 + dz] = y;
                if (!pillarFit(world3, x, z)) {
                    if (++bad > 24) {
                        return null;
                    }
                } else {
                    lower = Math.min(lower, y);
                    height = Math.max(height, y);
                }
            }
        }

        BlockPos ts = new BlockPos(x0 + 10, (lower + height) / 2, z0 + 10);
        if (Placed.of(world3).existsNearby(ts, 16)) {
            return null;
        }

        for (BlockPos p : BlockPos.betweenClosed(x0 - 4, lower - 1, z0 - 4, x0 + 20 + 3, height + 1, z0 + 20 + 3)) {
            if (world3.getBlockState(p).is(Blocks.FARMLAND)) {
                return null;
            }
        }

        return top;
    }

    private static boolean pillarFit(ServerLevel world3, int x, int z) {
        if (!world3.isLoaded(new BlockPos(x, 0, z))) {
            return false;
        }

        BlockPos ground = new BlockPos(x, BlockStock.Pit.topPillar(world3, x, z), z);
        if (!BlockStock.Pit.ground(world3.getBlockState(ground))) {
            return false;
        }

        BlockPos above = ground.above();
        return BlockStock.Pit.withTopMay(world3.getBlockState(above)) && world3.getFluidState(above).isEmpty() && world3.canSeeSky(above.above());
    }

    private int top(int x, int z) {
        return this.top[(x - this.corner2.getX()) * 20 + z - this.corner2.getZ()];
    }

    BlockPos middle() {
        if (this.corner2 == null) {
            return null;
        }

        int x = this.corner2.getX() + 10;
        int z = this.corner2.getZ() + 10;
        return new BlockPos(x, this.top(x, z) + 1, z);
    }

    Grove.Cell cell(ServerLevel world3, int i, int j) {
        for (int dx = 0; dx < 4; dx++) {
            for (int dz = 0; dz < 4; dz++) {
                int x = this.corner2.getX() + i * 4 + dx;
                int z = this.corner2.getZ() + j * 4 + dz;
                BlockPos above = new BlockPos(x, this.top(x, z) + 1, z);
                if (!world3.isLoaded(above)) {
                    return Grove.Cell.CANNOT;
                }

                BlockState s = world3.getBlockState(above);
                if (s.is(BlockTags.SAPLINGS) || s.is(Blocks.MANGROVE_PROPAGULE) || s.is(BlockTags.LOGS)) {
                    return Grove.Cell.OCCUPIED;
                }
            }
        }

        return Grove.Cell.EMPTY;
    }

    int must(ServerLevel world3) {
        if (this.corner2 == null) {
            return 25;
        }

        int n = 0;

        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                if (this.cell(world3, i, j) == Grove.Cell.EMPTY) {
                    n++;
                }
            }
        }

        return n;
    }

    List<Grove.SeedHole> plan(ServerLevel world3, BoryaEntity who, RandomSource caseName) {
        List<Grove.SeedHole> plan = new ArrayList<>();
        if (this.corner2 == null) {
            return plan;
        }

        List<int[]> free = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                if (this.cell(world3, i, j) == Grove.Cell.EMPTY) {
                    free.add(new int[]{i, j});
                }
            }
        }

        shuffle(free, caseName);
        List<Item> singles = new ArrayList<>();
        int dark = 0;
        Container sack = who.bag();

        for (int k = 0; k < sack.getContainerSize(); k++) {
            ItemStack s = sack.getItem(k);
            if (sapling(s)) {
                if (s.is(Items.DARK_OAK_SAPLING)) {
                    dark += s.getCount();
                } else {
                    for (int c = 0; c < s.getCount(); c++) {
                        singles.add(s.getItem());
                    }
                }
            }
        }

        shuffle(singles, caseName);
        int quad = dark / 4;
        List<int[]> darkCell = new ArrayList<>();

        for (int[] toward : free) {
            if (quad == 0 && singles.isEmpty()) {
                break;
            }

            if (quad > 0
                && (singles.isEmpty() || caseName.nextInt(quad + singles.size()) < quad)
                && !this.darkerNearby(world3, toward[0], toward[1], darkCell)) {
                BlockPos p = this.seedHole(world3, toward[0], toward[1], true, Blocks.DARK_OAK_SAPLING.defaultBlockState(), caseName);
                if (p != null) {
                    plan.add(new Grove.SeedHole(List.of(p, p.east(), p.south(), p.south().east()), Items.DARK_OAK_SAPLING));
                    darkCell.add(toward);
                    quad--;
                    continue;
                }
            }

            if (!singles.isEmpty()) {
                Item what = singles.get(singles.size() - 1);
                BlockPos p = this.seedHole(world3, toward[0], toward[1], false, saplingState(what), caseName);
                if (p != null) {
                    plan.add(new Grove.SeedHole(List.of(p), what));
                    singles.remove(singles.size() - 1);
                }
            }
        }

        return plan;
    }

    private boolean darkerNearby(ServerLevel world3, int i, int j, List<int[]> inPlan) {
        for (int[] toward : inPlan) {
            if (Math.abs(toward[0] - i) <= 1 && Math.abs(toward[1] - j) <= 1) {
                return true;
            }
        }

        for (int di = -1; di <= 1; di++) {
            for (int dj = -1; dj <= 1; dj++) {
                int ci = i + di;
                int cj = j + dj;
                if ((di != 0 || dj != 0) && ci >= 0 && cj >= 0 && ci < 5 && cj < 5) {
                    for (int dx = 0; dx < 4; dx++) {
                        for (int dz = 0; dz < 4; dz++) {
                            int x = this.corner2.getX() + ci * 4 + dx;
                            int z = this.corner2.getZ() + cj * 4 + dz;
                            BlockState s = world3.getBlockState(new BlockPos(x, this.top(x, z) + 1, z));
                            if (s.is(Blocks.DARK_OAK_SAPLING) || s.is(Blocks.DARK_OAK_LOG)) {
                                return true;
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    private BlockPos seedHole(ServerLevel world3, int i, int j, boolean quad, BlockState sapling, RandomSource caseName) {
        List<int[]> shift = new ArrayList<>(quad ? List.of(new int[]{0, 0}) : List.of(new int[]{0, 0}, new int[]{0, 1}, new int[]{1, 0}, new int[]{1, 1}));
        shuffle(shift, caseName);
        Iterator var8 = shift.iterator();

        BlockPos p;
        while (true) {
            if (!var8.hasNext()) {
                return null;
            }

            int[] with = (int[])var8.next();
            int x = this.corner2.getX() + i * 4 + with[0];
            int z = this.corner2.getZ() + j * 4 + with[1];
            p = new BlockPos(x, this.top(x, z) + 1, z);
            if (fit(world3, p, sapling)) {
                if (!quad) {
                    break;
                }

                boolean all = true;

                for (BlockPos q : List.of(p.east(), p.south(), p.south().east())) {
                    if (this.top(q.getX(), q.getZ()) + 1 != p.getY() || !fit(world3, q, sapling)) {
                        all = false;
                        break;
                    }
                }

                if (all) {
                    break;
                }
            }
        }

        return p;
    }

    static boolean fit(ServerLevel world3, BlockPos p, BlockState sapling) {
        return world3.isLoaded(p)
            && BlockStock.Pit.withTopMay(world3.getBlockState(p))
            && world3.getFluidState(p).isEmpty()
            && sapling.canSurvive(world3, p)
            && world3.getBlockState(p.above()).getCollisionShape(world3, p.above()).isEmpty();
    }

    private static BlockState saplingState(Item item) {
        return DynamicTreesModule.seed(item) ? DynamicTreesModule.sapling(item)
            : ((BlockItem)item).getBlock().defaultBlockState();
    }

    boolean planted(ServerLevel world3, BoryaEntity who, Grove.SeedHole l) {
        BlockState s = saplingState(l.what());
        if (s.isAir()) return false;

        for (BlockPos p : l.where()) {
            if (!fit(world3, p, s)) {
                return false;
            }
        }

        if (net.donila.friend.box.Box.count(who.bag(), x -> x.is(l.what())) < l.where().size()) {
            return false;
        }

        if (DynamicTreesModule.seed(l.what())) {
            if (l.where().size() != 1 || !DynamicTreesModule.plant(who, world3, l.where().get(0), new ItemStack(l.what()))) {
                return false;
            }
            Toss.take(who.bag(), new ItemStack(l.what()), 1);
            who.bag().setChanged();
            this.planted2 = true;
            return true;
        }

        Toss.take(who.bag(), new ItemStack(l.what()), l.where().size());
        who.bag().setChanged();

        for (BlockPos p : l.where()) {
            world3.setBlock(p, s, 3);
            world3.gameEvent(GameEvent.BLOCK_PLACE, p, Context.of(who, s));
        }

        world3.playSound(null, l.where().get(0), s.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0F, 0.8F);
        who.swing(InteractionHand.MAIN_HAND);
        Gaze.eye3(who, Vec3.atCenterOf((Vec3i)l.where().get(0)));
        this.planted2 = true;
        McFriend.LOGGER.info("Боря: роща — посадил {} в {}", BuiltInRegistries.ITEM.getKey(l.what()).getPath(), l.where().get(0).toShortString());
        return true;
    }

    private static <T> void shuffle(List<T> what, RandomSource caseName) {
        for (int i = what.size() - 1; i > 0; i--) {
            int j = caseName.nextInt(i + 1);
            T t = what.get(i);
            what.set(i, what.get(j));
            what.set(j, t);
        }
    }

    public void tick(BoryaEntity who) {
        if (who.level() instanceof ServerLevel world3 && who.tickCount % 5 == 0 && !off()) {
            BoryaEntity.PickedUp p = who.pickedUp();
            if (p != null && p != this.answerOnPrep) {
                this.answerOnPrep = p;
                if (p.offFrom() != null && sapling(p.what())) {
                    HomeMemory.Home home = who.home().home();
                    if (home != null) {
                        int was = inSack(who) - p.what().getCount() + inChest(world3, home);
                        int must = this.must(world3);
                        if (was < must) {
                            who.answer2(Lines.SAPLING_THANKS, p.offFrom(), this.mark2());
                        } else if (was >= must + 64) {
                            who.answer2(Lines.SAPLING_MANY, p.offFrom(), this.mark2());
                        }
                    }
                }
            }
        }
    }

    static boolean free(BoryaEntity who) {
        if (!off() && !who.ordered() && !who.isSleeping() && !who.isInWater() && !who.inFaint()) {
            Task task2 = who.tasks().current();
            return task2 == null || task2 instanceof NothingToDo || task2 instanceof HomeIdle;
        } else {
            return false;
        }
    }

    static boolean mayGo(ServerLevel world3, BoryaEntity who) {
        return BlockStock.day(world3) && !Sleep.youLayDown(world3, who) && who.meters().value("энергия") >= 5.0;
    }

    static boolean timeToThrow(ServerLevel world3, BoryaEntity who) {
        return BlockStock.sunset(world3) || Sleep.youLayDown(world3, who) || who.meters().value("энергия") < 3.0;
    }

    static boolean pours(ServerLevel world3, BlockPos where) {
        return where != null && world3.isRaining() && world3.isRainingAt(where.above(2));
    }

    static boolean youNearby(BoryaEntity who) {
        Player you = who.level().getNearestPlayer(who, 16.0);
        return you != null && !you.isSpectator();
    }

    public void saved(CompoundTag tag) {
        if (this.corner2 != null && this.top != null) {
            tag.putLong("РощаУгол", this.corner2.asLong());
            tag.putIntArray("РощаВерх", this.top);
        }

        tag.putBoolean("РощаСажал", this.planted2);
        tag.putBoolean("РощаДосадить", this.plantMore);
        ListTag list2 = new ListTag();

        for (Grove.Felled with : this.logHouse2) {
            CompoundTag t = new CompoundTag();
            t.putLong("Низ", with.lower().asLong());
            t.putLong("Когда", with.whenName());
            t.putBoolean("ВРоще", with.inGrove());
            t.putInt("Заходов", with.call());
            AABB r2 = with.frameBox();
            t.putDouble("X0", r2.minX);
            t.putDouble("Y0", r2.minY);
            t.putDouble("Z0", r2.minZ);
            t.putDouble("X1", r2.maxX);
            t.putDouble("Y1", r2.maxY);
            t.putDouble("Z1", r2.maxZ);
            list2.add(t);
        }

        tag.put("РощаСрубленные", list2);
    }

    public void readIt(CompoundTag tag, long now2) {
        this.corner2 = null;
        this.top = null;
        if (tag.contains("РощаУгол") && tag.contains("РощаВерх")) {
            int[] in = tag.getIntArray("РощаВерх");
            if (in.length == 400) {
                this.corner2 = BlockPos.of(tag.getLong("РощаУгол"));
                this.top = in;
            }
        }

        this.planted2 = tag.getBoolean("РощаСажал");
        this.plantMore = tag.getBoolean("РощаДосадить");
        this.logHouse2.clear();
        ListTag list2 = tag.getList("РощаСрубленные", 10);

        for (int i = 0; i < list2.size(); i++) {
            CompoundTag t = list2.getCompound(i);
            AABB r2 = new AABB(t.getDouble("X0"), t.getDouble("Y0"), t.getDouble("Z0"), t.getDouble("X1"), t.getDouble("Y1"), t.getDouble("Z1"));
            this.logHouse2
                .add(
                    new Grove.Felled(
                        BlockPos.of(t.getLong("Низ")), r2, Math.min(t.getLong("Когда"), now2), t.getBoolean("ВРоще"), t.getInt("Заходов")
                    )
                );
        }
    }

    public void setDownForCheck(ServerLevel world3, BlockPos corner2, boolean planted2) {
        int[] in = new int[400];

        for (int dx = 0; dx < 20; dx++) {
            for (int dz = 0; dz < 20; dz++) {
                in[dx * 20 + dz] = BlockStock.Pit.topPillar(world3, corner2.getX() + dx, corner2.getZ() + dz);
            }
        }

        this.corner2 = new BlockPos(corner2.getX(), in[0], corner2.getZ());
        this.top = in;
        this.planted2 = planted2;
    }

    public void logHouseForCheck(ServerLevel world3, BlockPos lower) {
        AABB frameBox = new AABB(lower).expandTowards(0.0, 6.0, 0.0).inflate(4.0, 3.0, 4.0);
        this.logHouse2.add(new Grove.Felled(lower.immutable(), frameBox, world3.getGameTime() - 1200L, this.inGrove(lower), 0));
    }

    public BlockPos cellForCheck(int i, int j) {
        if (this.corner2 == null) {
            return null;
        }

        int x = this.corner2.getX() + i * 4;
        int z = this.corner2.getZ() + j * 4;
        return new BlockPos(x, this.top(x, z) + 1, z);
    }

    public BlockPos corner2() {
        return this.corner2;
    }

    public boolean foundForCheck(ServerLevel world3, BoryaEntity who) {
        this.searchIn = -4611686018427387904L;
        return this.place3(world3, who);
    }

    public static int sides() {
        return 20;
    }

    public String forMark(ServerLevel world3, BoryaEntity who) {
        HomeMemory.Home home = who.home().home();
        long search = world3.getGameTime() - this.searchIn;
        String searching = this.corner2 != null
            ? ""
            : (this.searchIn <= -2305843009213693952L ? ", место ещё не искал" : ", места нет (искал " + search / 20L + " с назад)");
        return this.brief()
            + searching
            + "; саженцев в сундуках дома "
            + (home == null ? "— (дома нет)" : inChest(world3, home))
            + ", с собой "
            + inSack(who)
            + (off() ? "; роща выключена (стенд)" : "");
    }

    public String brief() {
        return this.corner2 == null
            ? "рощи нет"
            : "роща " + this.corner2.toShortString() + (this.planted2 ? ", сажал" : ", ещё не сажал") + ", срубленных " + this.logHouse2.size();
    }

    enum Cell {
        EMPTY,
        OCCUPIED,
        CANNOT;
    }

    record SeedHole(List<BlockPos> where, Item what) {
    }

    record Felled(BlockPos lower, AABB frameBox, long whenName, boolean inGrove, int call) {
    }
}
