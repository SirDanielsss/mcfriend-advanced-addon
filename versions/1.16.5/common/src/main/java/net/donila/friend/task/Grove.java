/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.donila.friend.shim.ItemOwner;

import java.util.ArrayList;
import java.util.Comparator;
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
import net.donila.friend.task.Gaze;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.donila.friend.task.Wood;
import net.donila.friend.task.BlockStock;
import net.donila.friend.wood.Trees;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.enums.ChestType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.ItemTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.property.Property;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import java.util.Random;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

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
    private final List<Felled> logHouse2 = new ArrayList<Felled>();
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
        return this.corner2 != null && p.getX() >= this.corner2.getX() && p.getX() < this.corner2.getX() + 20 && p.getZ() >= this.corner2.getZ() && p.getZ() < this.corner2.getZ() + 20;
    }

    public boolean own(Trees.Tree d3) {
        return d3 != null && !Grove.off() && this.inGrove(d3.lower());
    }

    public boolean giant(Trees.Tree d3) {
        return d3 != null && d3.giant() && !this.own(d3);
    }

    public static boolean byHome(BoryaEntity who) {
        HomeMemory.Home home = who.home().home();
        return home != null && BlockStock.offFromEdgeHome(home, who.getX(), who.getZ()) <= 64.0;
    }

    public void logHouse(ServerWorld world3, Trees.Tree d3) {
        if (d3 == null || Grove.off()) {
            return;
        }
        long now2 = world3.getTime();
        this.logHouse2.removeIf(with -> with.lower().equals(d3.lower()) || now2 - with.whenName() >= 6000L || with.whenName() > now2);
        this.logHouse2.add(new Felled(d3.lower().toImmutable(), d3.frameBox(), now2, this.inGrove(d3.lower()), 0));
        while (this.logHouse2.size() > 12) {
            this.logHouse2.remove(0);
        }
        McFriend.LOGGER.info("Боря: роща — срубил дерево {}{}, через минуту за саженцами", d3.lower().toShortString(), (this.inGrove(d3.lower()) ? " (в роще)" : ""));
    }

    List<Felled> call(ServerWorld world3, BoryaEntity who) {
        boolean second;
        long now2 = world3.getTime();
        this.logHouse2.removeIf(with -> now2 - with.whenName() >= 6000L || with.whenName() > now2);
        long last2 = Long.MIN_VALUE;
        long earlySecond = Long.MAX_VALUE;
        for (Felled with2 : this.logHouse2) {
            last2 = Math.max(last2, with2.whenName());
            if (with2.call() <= 0) continue;
            earlySecond = Math.min(earlySecond, with2.whenName());
        }
        boolean first = last2 != Long.MIN_VALUE && now2 - last2 >= 1200L;
        boolean bl = second = earlySecond != Long.MAX_VALUE && (now2 - earlySecond >= 4800L || !this.leafHang(world3));
        if (second) {
            this.logHouse2.removeIf(with -> with.call() > 0 && world3.canSetBlock(with.lower()) && !Grove.saplingLying(world3, with));
        }
        ArrayList<Felled> whereTo = new ArrayList<Felled>();
        for (Felled with3 : this.logHouse2) {
            if (!(with3.call() == 0 ? first : second) || !world3.canSetBlock(with3.lower()) || Math.sqrt(who.squaredDistanceTo(Vec3d.ofBottomCenter((Vec3i)with3.lower()))) > 64.0) continue;
            whereTo.add(with3);
        }
        if (whereTo.stream().noneMatch(with -> Grove.saplingLying(world3, with))) {
            return List.of();
        }
        whereTo.sort(Comparator.comparingDouble(with -> who.squaredDistanceTo(Vec3d.ofBottomCenter((Vec3i)with.lower()))));
        return whereTo;
    }

    private boolean leafHang(ServerWorld world3) {
        for (Felled with : this.logHouse2) {
            if (with.call() == 0 || !world3.canSetBlock(with.lower())) continue;
            Box r2 = with.frameBox();
            for (BlockPos p : BlockPos.iterate((int)MathHelper.floor((double)r2.minX), (int)MathHelper.floor((double)r2.minY), (int)MathHelper.floor((double)r2.minZ), (int)(MathHelper.ceil((double)r2.maxX) - 1), (int)(MathHelper.ceil((double)r2.maxY) - 1), (int)(MathHelper.ceil((double)r2.maxZ) - 1))) {
                BlockState s = world3.getBlockState(p);
                if (!(s.getBlock() instanceof LeavesBlock) || ((Boolean)s.get((Property)LeavesBlock.PERSISTENT)).booleanValue() || (Integer)s.get((Property)LeavesBlock.DISTANCE) < 7) continue;
                return true;
            }
        }
        return false;
    }

    static List<ItemEntity> lying(ServerWorld world3, Felled with) {
        return world3.getEntitiesByClass(ItemEntity.class, with.frameBox(), e -> e.isAlive() && Wood.fallenWithTree(e.getStack()) && !(ItemOwner.of(e) instanceof PlayerEntity) && Grove.onPrepGround(world3, e, with));
    }

    private static boolean onPrepGround(ServerWorld world3, ItemEntity e, Felled with) {
        if (e.getY() > (double)with.lower().getY() + 1.5) {
            return false;
        }
        BlockPos under = new BlockPos((double)e.getX(), (double)(e.getY() - 0.2), (double)e.getZ());
        return !world3.getBlockState(under).isIn(BlockTags.LEAVES);
    }

    static boolean saplingLying(ServerWorld world3, Felled with) {
        return Grove.lying(world3, with).stream().anyMatch(e -> e.getStack().getItem().isIn(ItemTags.SAPLINGS));
    }

    void withTake(List<Felled> which) {
        for (Felled with : which) {
            int i = this.logHouse2.indexOf(with);
            if (i < 0) continue;
            if (with.call() == 0) {
                this.logHouse2.set(i, new Felled(with.lower(), with.frameBox(), with.whenName(), with.inGrove(), 1));
                continue;
            }
            this.logHouse2.remove(i);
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

    boolean timeToPlanted(ServerWorld world3, BoryaEntity who) {
        HomeMemory.Home home = who.home().home();
        if (home == null || !Grove.mayGo(world3, who)) {
            return false;
        }
        int exists = Grove.inChest(world3, home) + Grove.inSack(who);
        if (!(exists >= 10 || this.plantMore && exists > 0)) {
            return false;
        }
        return this.place3(world3, who) && !Grove.pours(world3, this.middle()) && this.must(world3) > 0;
    }

    boolean plantMoreStill(ServerWorld world3) {
        return this.plantMore && this.corner2 != null && this.must(world3) > 0;
    }

    boolean nearby(BoryaEntity who) {
        if (who.stockBlock().byOwnHome(who)) {
            return true;
        }
        BlockPos ts = this.corner2 == null ? null : this.middle();
        return ts != null && Math.hypot(who.getX() - ((double)ts.getX() + 0.5), who.getZ() - ((double)ts.getZ() + 0.5)) <= 20.0;
    }

    static int cellInSack(BoryaEntity who) {
        int dark = net.donila.friend.box.Box.count(who.bag(), s -> s.getItem() == Items.DARK_OAK_SAPLING);
        return Grove.inSack(who) - dark + dark / 4;
    }

    static List<BlockPos> chest2(ServerWorld world3, HomeMemory.Home home) {
        ArrayList<BlockPos> all = new ArrayList<BlockPos>();
        int cx = MathHelper.floor((double)home.x());
        int cz = MathHelper.floor((double)home.z());
        for (BlockPos p : BlockPos.iterate((int)(cx - 24), (int)(home.lower() - 1), (int)(cz - 24), (int)(cx + 24), (int)(home.top() + 1), (int)(cz + 24))) {
            BlockState s;
            if (!world3.canSetBlock(p) || !((s = world3.getBlockState(p)).getBlock() instanceof ChestBlock) || net.donila.friend.box.Box.trapped((World)world3, p) || !BoryaBed.inHome(home, p) || s.contains((Property)ChestBlock.CHEST_TYPE) && s.get((Property)ChestBlock.CHEST_TYPE) == ChestType.LEFT || net.donila.friend.box.Box.at((World)world3, p) == null) continue;
            all.add(p.toImmutable());
        }
        return all;
    }

    static boolean sapling(ItemStack s) {
        return !s.isEmpty() && (DynamicTreesModule.seed(s.getItem()) || s.getItem().isIn(ItemTags.SAPLINGS) && s.getItem() instanceof BlockItem);
    }

    static int inChest(ServerWorld world3, HomeMemory.Home home) {
        int n = 0;
        for (BlockPos p : Grove.chest2(world3, home)) {
            n += net.donila.friend.box.Box.count(net.donila.friend.box.Box.at((World)world3, p), Grove::sapling);
        }
        return n;
    }

    static int inSack(BoryaEntity who) {
        return net.donila.friend.box.Box.count(who.bag(), Grove::sapling);
    }

    static boolean placeExists(Inventory boxN) {
        if (boxN == null) {
            return false;
        }
        for (int i = 0; i < boxN.size(); ++i) {
            ItemStack s = boxN.getStack(i);
            if (!s.isEmpty() && (!Grove.sapling(s) || s.getCount() >= s.getMaxCount())) continue;
            return true;
        }
        return false;
    }

    static BlockPos chestWithPlace(ServerWorld world3, BoryaEntity who, HomeMemory.Home home) {
        BlockPos nearest = null;
        double far = Double.MAX_VALUE;
        for (BlockPos p : Grove.chest2(world3, home)) {
            double d = who.squaredDistanceTo(Vec3d.ofCenter((Vec3i)p));
            if (!(d < far) || !Grove.placeExists(net.donila.friend.box.Box.at((World)world3, p))) continue;
            nearest = p;
            far = d;
        }
        return nearest;
    }

    static BlockPos chestSapling(ServerWorld world3, HomeMemory.Home home) {
        BlockPos better = null;
        int more = 0;
        for (BlockPos p : Grove.chest2(world3, home)) {
            int n = net.donila.friend.box.Box.count(net.donila.friend.box.Box.at((World)world3, p), Grove::sapling);
            if (n <= more) continue;
            better = p;
            more = n;
        }
        return better;
    }

    static int take2(BoryaEntity who, Inventory boxN, int cell2) {
        int take = 0;
        int remained = cell2;
        for (int i = 0; i < boxN.size() && remained > 0; ++i) {
            int must;
            ItemStack s = boxN.getStack(i);
            if (!Grove.sapling(s)) continue;
            Item what = s.getItem();
            int n = must = what == Items.DARK_OAK_SAPLING ? Math.min(s.getCount() / 4, remained) * 4 : Math.min(s.getCount(), remained);
            if (must <= 0) continue;
            int n2 = net.donila.friend.box.Box.move(boxN, who.bag(), x -> x.getItem() == what, must);
            take += n2;
            remained -= what == Items.DARK_OAK_SAPLING ? n2 / 4 : n2;
        }
        boxN.markDirty();
        who.bag().markDirty();
        return take;
    }

    boolean place3(ServerWorld world3, BoryaEntity who) {
        long now2;
        HomeMemory.Home home = who.home().home();
        if (home == null) {
            return false;
        }
        if (this.corner2 != null) {
            double offFrom = BlockStock.offFromEdgeHome(home, (double)this.corner2.getX() + 10.0, (double)this.corner2.getZ() + 10.0);
            if (offFrom > 32.0 && offFrom <= 104.0) {
                return true;
            }
            McFriend.LOGGER.info("Боря: роща — дом теперь в {} блоках от неё, ищу новое место", Math.round(offFrom));
            this.corner2 = null;
            this.top = null;
            this.planted2 = false;
            this.plantMore = false;
        }
        if ((now2 = world3.getTime()) - this.searchIn < 1200L) {
            return false;
        }
        this.searchIn = now2;
        return this.found(world3, who, home);
    }

    private boolean found(ServerWorld world3, BoryaEntity who, HomeMemory.Home home) {
        double minX = home.x();
        double maxX = home.x();
        double minZ = home.z();
        double maxZ = home.z();
        for (float x : home.cornerX()) {
            minX = Math.min(minX, (double)x);
            maxX = Math.max(maxX, (double)x);
        }
        for (float z : home.cornerZ()) {
            minZ = Math.min(minZ, (double)z);
            maxZ = Math.max(maxZ, (double)z);
        }
        ArrayList<double[]> candidate = new ArrayList<double[]>();
        for (int x = MathHelper.floor((double)(minX - 64.0 - 20.0)); x <= MathHelper.ceil((double)(maxX + 64.0)); x += 4) {
            for (int z = MathHelper.floor((double)(minZ - 64.0 - 20.0)); z <= MathHelper.ceil((double)(maxZ + 64.0)); z += 4) {
                double ts = BlockStock.offFromEdgeHome(home, (double)x + 10.0, (double)z + 10.0);
                if (ts > 64.0 || BlockStock.offFromEdgeHome(home, x, z) < 32.0 || BlockStock.offFromEdgeHome(home, x + 20, z) < 32.0 || BlockStock.offFromEdgeHome(home, x, z + 20) < 32.0 || BlockStock.offFromEdgeHome(home, x + 20, z + 20) < 32.0 || BlockStock.offFromEdgeHome(home, (double)x + 10.0, z) < 32.0 || BlockStock.offFromEdgeHome(home, (double)x + 10.0, z + 20) < 32.0 || BlockStock.offFromEdgeHome(home, x, (double)z + 10.0) < 32.0 || BlockStock.offFromEdgeHome(home, x + 20, (double)z + 10.0) < 32.0) continue;
                candidate.add(new double[]{x, z, ts});
            }
        }
        candidate.sort((a, b) -> Double.compare(a[2], b[2]));
        BlockStock.Pit pit = who.stockBlock().place3();
        int checked = 0;
        for (double[] toward : candidate) {
            int[] height;
            if (checked++ >= 400) break;
            int x = (int)toward[0];
            int z = (int)toward[1];
            if (pit != null && pit.center.getX() > x - 12 && pit.center.getX() < x + 20 + 12 && pit.center.getZ() > z - 12 && pit.center.getZ() < z + 20 + 12 || (height = Grove.tookOff(world3, x, z)) == null) continue;
            this.corner2 = new BlockPos(x, height[0], z);
            this.top = height;
            this.planted2 = false;
            McFriend.LOGGER.info("Боря: роща — место {} … {}, середина в {} блоках от края дома", new Object[]{this.corner2.toShortString(), new BlockPos(x + 20 - 1, height[height.length - 1], z + 20 - 1).toShortString(), Math.round(toward[2])});
            return true;
        }
        McFriend.LOGGER.info("Боря: роща — места нет (кандидатов {}, проверил {})", candidate.size(), Math.min(checked, candidate.size()));
        return false;
    }

    private static int[] tookOff(ServerWorld world3, int x0, int z0) {
        for (int i = 0; i < 5; ++i) {
            for (int j = 0; j < 5; ++j) {
                if (Grove.pillarFit(world3, x0 + i * 4 + 1, z0 + j * 4 + 1)) continue;
                return null;
            }
        }
        int[] top = new int[400];
        int bad = 0;
        int lower = Integer.MAX_VALUE;
        int height = Integer.MIN_VALUE;
        for (int dx = 0; dx < 20; ++dx) {
            for (int dz = 0; dz < 20; ++dz) {
                int y;
                int x = x0 + dx;
                int z = z0 + dz;
                if (!world3.canSetBlock(new BlockPos(x, 0, z))) {
                    return null;
                }
                top[dx * 20 + dz] = y = BlockStock.Pit.topPillar(world3, x, z);
                if (!Grove.pillarFit(world3, x, z)) {
                    if (++bad <= 24) continue;
                    return null;
                }
                lower = Math.min(lower, y);
                height = Math.max(height, y);
            }
        }
        BlockPos ts = new BlockPos(x0 + 10, (lower + height) / 2, z0 + 10);
        if (Placed.of(world3).existsNearby(ts, 16)) {
            return null;
        }
        for (BlockPos p : BlockPos.iterate((int)(x0 - 4), (int)(lower - 1), (int)(z0 - 4), (int)(x0 + 20 + 3), (int)(height + 1), (int)(z0 + 20 + 3))) {
            if (!world3.getBlockState(p).isOf(Blocks.FARMLAND)) continue;
            return null;
        }
        return top;
    }

    private static boolean pillarFit(ServerWorld world3, int x, int z) {
        if (!world3.canSetBlock(new BlockPos(x, 0, z))) {
            return false;
        }
        BlockPos ground = new BlockPos(x, BlockStock.Pit.topPillar(world3, x, z), z);
        if (!BlockStock.Pit.ground(world3.getBlockState(ground))) {
            return false;
        }
        BlockPos above = ground.up();
        return BlockStock.Pit.withTopMay(world3.getBlockState(above)) && world3.getFluidState(above).isEmpty() && world3.isSkyVisible(above.up());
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

    Cell cell(ServerWorld world3, int i, int j) {
        for (int dx = 0; dx < 4; ++dx) {
            for (int dz = 0; dz < 4; ++dz) {
                int z;
                int x = this.corner2.getX() + i * 4 + dx;
                BlockPos above = new BlockPos(x, this.top(x, z = this.corner2.getZ() + j * 4 + dz) + 1, z);
                if (!world3.canSetBlock(above)) {
                    return Cell.CANNOT;
                }
                BlockState s = world3.getBlockState(above);
                if (!s.getBlock().isIn(BlockTags.SAPLINGS) && !s.getBlock().isIn(BlockTags.LOGS)) continue;
                return Cell.OCCUPIED;
            }
        }
        return Cell.EMPTY;
    }

    int must(ServerWorld world3) {
        if (this.corner2 == null) {
            return 25;
        }
        int n = 0;
        for (int i = 0; i < 5; ++i) {
            for (int j = 0; j < 5; ++j) {
                if (this.cell(world3, i, j) != Cell.EMPTY) continue;
                ++n;
            }
        }
        return n;
    }

    List<SeedHole> plan(ServerWorld world3, BoryaEntity who, Random caseName) {
        ArrayList<SeedHole> plan = new ArrayList<SeedHole>();
        if (this.corner2 == null) {
            return plan;
        }
        ArrayList<int[]> free = new ArrayList<int[]>();
        for (int i = 0; i < 5; ++i) {
            for (int j = 0; j < 5; ++j) {
                if (this.cell(world3, i, j) != Cell.EMPTY) continue;
                free.add(new int[]{i, j});
            }
        }
        Grove.shuffle(free, caseName);
        ArrayList<Item> singles = new ArrayList<Item>();
        int dark = 0;
        Inventory sack = who.bag();
        for (int k = 0; k < sack.size(); ++k) {
            ItemStack s = sack.getStack(k);
            if (!Grove.sapling(s)) continue;
            if (s.getItem() == Items.DARK_OAK_SAPLING) {
                dark += s.getCount();
                continue;
            }
            for (int c = 0; c < s.getCount(); ++c) {
                singles.add(s.getItem());
            }
        }
        Grove.shuffle(singles, caseName);
        int quad = dark / 4;
        ArrayList<int[]> darkCell = new ArrayList<int[]>();
        for (int[] toward : free) {
            Item what;
            BlockPos p;
            BlockPos p2;
            if (quad == 0 && singles.isEmpty()) break;
            if (quad > 0 && (singles.isEmpty() || caseName.nextInt(quad + singles.size()) < quad) && !this.darkerNearby(world3, toward[0], toward[1], darkCell) && (p2 = this.seedHole(world3, toward[0], toward[1], true, Blocks.DARK_OAK_SAPLING.getDefaultState(), caseName)) != null) {
                plan.add(new SeedHole(List.of(p2, p2.east(), p2.south(), p2.south().east()), Items.DARK_OAK_SAPLING));
                darkCell.add(toward);
                --quad;
                continue;
            }
            if (singles.isEmpty() || (p = this.seedHole(world3, toward[0], toward[1], false, saplingState(what = singles.get(singles.size() - 1)), caseName)) == null) continue;
            plan.add(new SeedHole(List.of(p), what));
            singles.remove(singles.size() - 1);
        }
        return plan;
    }

    private boolean darkerNearby(ServerWorld world3, int i, int j, List<int[]> inPlan) {
        for (int[] toward : inPlan) {
            if (Math.abs(toward[0] - i) > 1 || Math.abs(toward[1] - j) > 1) continue;
            return true;
        }
        for (int di = -1; di <= 1; ++di) {
            for (int dj = -1; dj <= 1; ++dj) {
                int ci = i + di;
                int cj = j + dj;
                if (di == 0 && dj == 0 || ci < 0 || cj < 0 || ci >= 5 || cj >= 5) continue;
                for (int dx = 0; dx < 4; ++dx) {
                    for (int dz = 0; dz < 4; ++dz) {
                        int z;
                        int x = this.corner2.getX() + ci * 4 + dx;
                        BlockState s = world3.getBlockState(new BlockPos(x, this.top(x, z = this.corner2.getZ() + cj * 4 + dz) + 1, z));
                        if (!s.isOf(Blocks.DARK_OAK_SAPLING) && !s.isOf(Blocks.DARK_OAK_LOG)) continue;
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private BlockPos seedHole(ServerWorld world3, int i, int j, boolean quad, BlockState sapling, Random caseName) {
        ArrayList<int[]> shift = new ArrayList<int[]>(quad ? List.of(new int[]{0, 0}) : List.of(new int[]{0, 0}, new int[]{0, 1}, new int[]{1, 0}, new int[]{1, 1}));
        Grove.shuffle(shift, caseName);
        for (int[] with : shift) {
            int z;
            int x = this.corner2.getX() + i * 4 + with[0];
            BlockPos p = new BlockPos(x, this.top(x, z = this.corner2.getZ() + j * 4 + with[1]) + 1, z);
            if (!Grove.fit(world3, p, sapling)) continue;
            if (quad) {
                boolean all = true;
                for (BlockPos q : List.of(p.east(), p.south(), p.south().east())) {
                    if (this.top(q.getX(), q.getZ()) + 1 == p.getY() && Grove.fit(world3, q, sapling)) continue;
                    all = false;
                    break;
                }
                if (!all) continue;
            }
            return p;
        }
        return null;
    }

    static boolean fit(ServerWorld world3, BlockPos p, BlockState sapling) {
        return world3.canSetBlock(p) && BlockStock.Pit.withTopMay(world3.getBlockState(p)) && world3.getFluidState(p).isEmpty() && sapling.canPlaceAt((WorldView)world3, p) && world3.getBlockState(p.up()).getCollisionShape((BlockView)world3, p.up()).isEmpty();
    }

    private static BlockState saplingState(Item item) {
        return DynamicTreesModule.seed(item) ? DynamicTreesModule.sapling(item)
            : ((BlockItem)item).getBlock().getDefaultState();
    }

    boolean planted(ServerWorld world3, BoryaEntity who, SeedHole l) {
        BlockState s = saplingState(l.what());
        if (s.isAir()) return false;
        for (BlockPos p : l.where()) {
            if (Grove.fit(world3, p, s)) continue;
            return false;
        }
        if (net.donila.friend.box.Box.count(who.bag(), x -> x.getItem() == l.what()) < l.where().size()) {
            return false;
        }
        if (DynamicTreesModule.seed(l.what())) {
            if (l.where().size() != 1 || !DynamicTreesModule.plant(who, world3, l.where().get(0), new ItemStack(l.what()))) {
                return false;
            }
            Toss.take(who.bag(), new ItemStack(l.what()), 1);
            who.bag().markDirty();
            this.planted2 = true;
            return true;
        }

        Toss.take(who.bag(), new ItemStack((ItemConvertible)l.what()), l.where().size());
        who.bag().markDirty();
        for (BlockPos p : l.where()) {
            world3.setBlockState(p, s, 3);
            /* 1.16.5: emitGameEvent вырезан (game events нет) */;
        }
        world3.playSound(null, l.where().get(0), s.getSoundGroup().getPlaceSound(), SoundCategory.BLOCKS, 1.0f, 0.8f);
        who.swingHand(Hand.MAIN_HAND);
        Gaze.eye3(who, Vec3d.ofCenter((Vec3i)((Vec3i)l.where().get(0))));
        this.planted2 = true;
        McFriend.LOGGER.info("Боря: роща — посадил {} в {}", Registry.ITEM.getId(l.what()).getPath(), l.where().get(0).toShortString());
        return true;
    }

    private static <T> void shuffle(List<T> what, Random caseName) {
        for (int i = what.size() - 1; i > 0; --i) {
            int j = caseName.nextInt(i + 1);
            T t = what.get(i);
            what.set(i, what.get(j));
            what.set(j, t);
        }
    }

    public void tick(BoryaEntity who) {
        int must;
        ServerWorld world3;
        block10: {
            block9: {
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block9;
                world3 = (ServerWorld)world;
                if (who.age % 5 == 0 && !Grove.off()) break block10;
            }
            return;
        }
        BoryaEntity.PickedUp p = who.pickedUp();
        if (p == null || p == this.answerOnPrep) {
            return;
        }
        this.answerOnPrep = p;
        if (p.offFrom() == null || !Grove.sapling(p.what())) {
            return;
        }
        HomeMemory.Home home = who.home().home();
        if (home == null) {
            return;
        }
        int was = Grove.inSack(who) - p.what().getCount() + Grove.inChest(world3, home);
        if (was < (must = this.must(world3))) {
            who.answer2(Lines.SAPLING_THANKS, p.offFrom(), this.mark2());
        } else if (was >= must + 64) {
            who.answer2(Lines.SAPLING_MANY, p.offFrom(), this.mark2());
        }
    }

    static boolean free(BoryaEntity who) {
        if (Grove.off() || who.ordered() || who.isSleeping() || who.isTouchingWater() || who.inFaint()) {
            return false;
        }
        Task task2 = who.tasks().current();
        return task2 == null || task2 instanceof NothingToDo || task2 instanceof HomeIdle;
    }

    static boolean mayGo(ServerWorld world3, BoryaEntity who) {
        return BlockStock.day(world3) && !Sleep.youLayDown(world3, who) && who.meters().value("энергия") >= 5.0;
    }

    static boolean timeToThrow(ServerWorld world3, BoryaEntity who) {
        return BlockStock.sunset(world3) || Sleep.youLayDown(world3, who) || who.meters().value("энергия") < 3.0;
    }

    static boolean pours(ServerWorld world3, BlockPos where) {
        return where != null && world3.isRaining() && world3.hasRain(where.up(2));
    }

    static boolean youNearby(BoryaEntity who) {
        PlayerEntity you = who.getEntityWorld().getClosestPlayer((Entity)who, 16.0);
        return you != null && !you.isSpectator();
    }

    public void saved(NbtCompound tag) {
        if (this.corner2 != null && this.top != null) {
            tag.putLong("РощаУгол", this.corner2.asLong());
            tag.putIntArray("РощаВерх", this.top);
        }
        tag.putBoolean("РощаСажал", this.planted2);
        tag.putBoolean("РощаДосадить", this.plantMore);
        NbtList list2 = new NbtList();
        for (Felled with : this.logHouse2) {
            NbtCompound t = new NbtCompound();
            t.putLong("Низ", with.lower().asLong());
            t.putLong("Когда", with.whenName());
            t.putBoolean("ВРоще", with.inGrove());
            t.putInt("Заходов", with.call());
            Box r2 = with.frameBox();
            t.putDouble("X0", r2.minX);
            t.putDouble("Y0", r2.minY);
            t.putDouble("Z0", r2.minZ);
            t.putDouble("X1", r2.maxX);
            t.putDouble("Y1", r2.maxY);
            t.putDouble("Z1", r2.maxZ);
            list2.add(t);
        }
        tag.put("РощаСрубленные", (NbtElement)list2);
    }

    public void readIt(NbtCompound tag, long now2) {
        int[] in;
        this.corner2 = null;
        this.top = null;
        if (tag.contains("РощаУгол") && tag.contains("РощаВерх") && (in = tag.getIntArray("РощаВерх")).length == 400) {
            this.corner2 = BlockPos.fromLong((long)tag.getLong("РощаУгол"));
            this.top = in;
        }
        this.planted2 = tag.getBoolean("РощаСажал");
        this.plantMore = tag.getBoolean("РощаДосадить");
        this.logHouse2.clear();
        NbtList list2 = tag.getList("РощаСрубленные", 10);
        for (int i = 0; i < list2.size(); ++i) {
            NbtCompound t = list2.getCompound(i);
            Box r2 = new Box(t.getDouble("X0"), t.getDouble("Y0"), t.getDouble("Z0"), t.getDouble("X1"), t.getDouble("Y1"), t.getDouble("Z1"));
            this.logHouse2.add(new Felled(BlockPos.fromLong((long)t.getLong("Низ")), r2, Math.min(t.getLong("Когда"), now2), t.getBoolean("ВРоще"), t.getInt("Заходов")));
        }
    }

    public void setDownForCheck(ServerWorld world3, BlockPos corner2, boolean planted2) {
        int[] in = new int[400];
        for (int dx = 0; dx < 20; ++dx) {
            for (int dz = 0; dz < 20; ++dz) {
                in[dx * 20 + dz] = BlockStock.Pit.topPillar(world3, corner2.getX() + dx, corner2.getZ() + dz);
            }
        }
        this.corner2 = new BlockPos(corner2.getX(), in[0], corner2.getZ());
        this.top = in;
        this.planted2 = planted2;
    }

    public void logHouseForCheck(ServerWorld world3, BlockPos lower) {
        Box frameBox = new Box(lower).stretch(0.0, 6.0, 0.0).expand(4.0, 3.0, 4.0);
        this.logHouse2.add(new Felled(lower.toImmutable(), frameBox, world3.getTime() - 1200L, this.inGrove(lower), 0));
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

    public boolean foundForCheck(ServerWorld world3, BoryaEntity who) {
        this.searchIn = -4611686018427387904L;
        return this.place3(world3, who);
    }

    public static int sides() {
        return 20;
    }

    public String forMark(ServerWorld world3, BoryaEntity who) {
        HomeMemory.Home home = who.home().home();
        long search = world3.getTime() - this.searchIn;
        String searching = this.corner2 != null ? "" : (this.searchIn <= -2305843009213693952L ? ", место ещё не искал" : ", места нет (искал " + search / 20L + " с назад)");
        return this.brief() + searching + "; саженцев в сундуках дома " + String.valueOf(home == null ? "— (дома нет)" : Integer.valueOf(Grove.inChest(world3, home))) + ", с собой " + Grove.inSack(who) + (Grove.off() ? "; роща выключена (стенд)" : "");
    }

    public String brief() {
        return this.corner2 == null ? "рощи нет" : "роща " + this.corner2.toShortString() + (this.planted2 ? ", сажал" : ", ещё не сажал") + ", срубленных " + this.logHouse2.size();
    }

    record Felled(BlockPos lower, Box frameBox, long whenName, boolean inGrove, int call) {
    }

    static enum Cell {
        EMPTY,
        OCCUPIED,
        CANNOT;

    }

    record SeedHole(List<BlockPos> where, Item what) {
    }
}

