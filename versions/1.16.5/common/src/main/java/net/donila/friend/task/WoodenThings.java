/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.minecraft.item.HoeItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.AxeItem;
import net.minecraft.item.PickaxeItem;
import net.minecraft.inventory.CraftingInventory;
import net.donila.friend.shim.Stacks;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.BoryaSack;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.item.FormerOwnerPickaxe;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.IronThings;
import net.donila.friend.task.Pickaxe;
import net.donila.friend.task.Gear;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.RecipeType;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.tag.ItemTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

public final class WoodenThings {
    public static final int CRAFTING_TABLE_FAR = 32;
    public static final int ALMOST = 10;
    public static final int STOCK = 8;
    public static final int PLANK_IN_LOG = 4;
    public static final int PLANK_ON_PREP_CRAFTING_TABLE = 4;
    public static boolean minesOnPrepWall;
    public static boolean stoneOnPrepWall;
    private static final boolean WALL;
    public static boolean ironOnPrepWall;
    public static final int SET_STICK = 2;
    public static final int SET_PLANK = 3;
    public static final double YOU_NEARBY = 16.0;

    private WoodenThings() {
    }

    public static List<Order> wooden(List<Thing> thing) {
        return thing.stream().map(Order::tree).toList();
    }

    public static boolean mines2() {
        return minesOnPrepWall || OpenSkills.mines2();
    }

    public static boolean can(Thing in) {
        return WoodenThings.can(in, Tier.TREE);
    }

    public static boolean can(Thing in, Tier with) {
        if (with == Tier.STONE && !WoodenThings.stoneHowWiggle() || with == Tier.IRON && !WoodenThings.ironHowWiggle()) {
            return false;
        }
        ItemStack s = new ItemStack((ItemConvertible)in.object(with));
        return in == Thing.SWORD ? Gear.canSword2(s) : BoryaSack.alongStrength(s);
    }

    public static boolean stoneHowWiggle() {
        return !WALL || stoneOnPrepWall;
    }

    public static boolean ironHowWiggle() {
        return !WALL || ironOnPrepWall;
    }

    public static Tier best(Thing in) {
        if (WoodenThings.can(in, Tier.STONE)) {
            return Tier.STONE;
        }
        return WoodenThings.can(in, Tier.TREE) ? Tier.TREE : null;
    }

    public static boolean fit(Thing in, ItemStack s) {
        if (!in.thisShe(s) || FormerOwnerPickaxe.hid(s)) {
            return false;
        }
        return in == Thing.SWORD ? Gear.canSword2(s) : BoryaSack.alongStrength(s);
    }

    public static List<ItemStack> my(BoryaEntity who, Thing in) {
        ArrayList<ItemStack> my = new ArrayList<ItemStack>();
        for (ItemStack s : new ItemStack[]{who.getMainHandStack(), who.getOffHandStack()}) {
            if (!WoodenThings.fit(in, s)) continue;
            my.add(s);
        }
        Inventory sack = who.bag();
        for (int i = 0; i < sack.size(); ++i) {
            ItemStack s = sack.getStack(i);
            if (!WoodenThings.fit(in, s)) continue;
            my.add(s);
        }
        return my;
    }

    static int weight(Thing in, ItemStack s) {
        return in == Thing.SWORD ? Gear.tierSword(s) : BoryaSack.weightTool(s);
    }

    public static boolean worseWooden(Thing in, List<ItemStack> my) {
        return WoodenThings.worse(in, my, Tier.TREE);
    }

    public static boolean worse(Thing in, List<ItemStack> my, Tier with) {
        ItemStack newName = new ItemStack((ItemConvertible)in.object(with));
        if (in == Thing.SWORD) {
            int best2 = my.stream().mapToInt(Gear::tierSword).max().orElse(Integer.MIN_VALUE);
            return best2 < Gear.tierSword(newName);
        }
        int best = my.stream().mapToInt(s -> WoodenThings.weight(in, s)).max().orElse(Integer.MIN_VALUE);
        return best < WoodenThings.weight(in, newName);
    }

    public static boolean almostBroke(ItemStack s) {
        return s.isDamageable() && s.getMaxDamage() - s.getDamage() < 10;
    }

    public static boolean need(BoryaEntity who, Thing in) {
        return WoodenThings.whichNeed(who, in) != null;
    }

    public static Tier whichNeed(BoryaEntity who, Thing in) {
        Tier best = WoodenThings.best(in);
        if (IronThings.needIron(who, in) && IronThings.goals2(who, in)) {
            return Tier.IRON;
        }
        if (best == null) {
            return null;
        }
        List<ItemStack> my = WoodenThings.my(who, in);
        if (my.isEmpty()) {
            return best;
        }
        return WoodenThings.worse(in, my, best) || my.stream().allMatch(WoodenThings::almostBroke) ? best : null;
    }

    public static List<Order> need2(BoryaEntity who) {
        return WoodenThings.mines2() ? WoodenThings.needAlways(who) : new ArrayList<Order>();
    }

    public static List<Order> needAlways(BoryaEntity who) {
        ArrayList<Order> list2 = new ArrayList<Order>();
        for (Thing in : Thing.values()) {
            Tier with = WoodenThings.whichNeed(who, in);
            if (with == null) continue;
            list2.add(new Order(in, with));
        }
        return list2;
    }

    public static boolean stone2(ItemStack s) {
        return s.getItem().isIn(ItemTags.STONE_TOOL_MATERIALS);
    }

    public static int stoneByHim(BoryaEntity who) {
        ItemStack hand = who.getMainHandStack();
        return net.donila.friend.box.Box.count(who.bag(), WoodenThings::stone2) + (WoodenThings.stone2(hand) ? hand.getCount() : 0);
    }

    public static int stoneIntoChest(BoryaEntity who, ServerWorld world3) {
        int all2 = 0;
        for (BlockPos p : WoodenThings.chestHome(who, world3)) {
            Inventory boxN = net.donila.friend.box.Box.at((World)world3, p);
            if (boxN == null) continue;
            all2 += net.donila.friend.box.Box.count(boxN, WoodenThings::stone2);
        }
        return all2;
    }

    public static int stoneOnPrep(List<Order> order) {
        return order.stream().mapToInt(Order::stone2).sum();
    }

    public static List<Order> stone(List<Order> order) {
        return order.stream().filter(z2 -> z2.tier() == Tier.STONE).toList();
    }

    public static boolean willGetSelf(BoryaEntity who, ServerWorld world3, Tier with) {
        return with != Tier.STONE || Pickaxe.tierPickaxe() >= 1 && !who.stockTree().stoneNo(world3);
    }

    public static Order now2(BoryaEntity who, ServerWorld world3, Order goals2, int stone2Exists) {
        if (goals2.tier() == Tier.IRON) {
            return IronThings.now2(who, world3, goals2.thing2()) ? goals2 : null;
        }
        if (goals2.tier() == Tier.TREE || stone2Exists >= goals2.stone2()) {
            return goals2;
        }
        if (!WoodenThings.my(who, goals2.thing2()).isEmpty() || !WoodenThings.can(goals2.thing2(), Tier.TREE)) {
            return null;
        }
        boolean means = goals2.thing2() == goals2.tier().means;
        return means || !WoodenThings.willGetSelf(who, world3, goals2.tier()) ? Order.tree(goals2.thing2()) : null;
    }

    public static List<Order> madeFrom(BoryaEntity who, ServerWorld world3, List<Order> need2, int stone2Exists) {
        ArrayList<Order> willMake = new ArrayList<Order>();
        int stone2 = stone2Exists;
        for (Order z2 : need2) {
            Order with = WoodenThings.now2(who, world3, z2, stone2);
            if (with == null) continue;
            stone2 -= with.stone2();
            willMake.add(with);
        }
        return willMake;
    }

    public static Order axeNow(BoryaEntity who, ServerWorld world3) {
        Tier with = WoodenThings.best(Thing.AXE);
        return with == null ? null : WoodenThings.now2(who, world3, new Order(Thing.AXE, with), WoodenThings.stoneByHim(who));
    }

    public static List<Order> waitStone(List<Order> need2, int stone2Exists) {
        ArrayList<Order> wait = new ArrayList<Order>();
        int stone2 = stone2Exists;
        for (Order z2 : need2) {
            if (z2.tier() != Tier.STONE) continue;
            if (stone2 >= z2.stone2()) {
                stone2 -= z2.stone2();
                continue;
            }
            wait.add(z2);
        }
        return wait;
    }

    public static List<Order> onPrepTree(BoryaEntity who, ServerWorld world3) {
        List<Order> need2 = WoodenThings.need2(who);
        if (WoodenThings.stone(need2).isEmpty()) {
            return need2;
        }
        int stone2 = WoodenThings.stoneByHim(who) + (who.home().home() == null ? 0 : WoodenThings.stoneIntoChest(who, world3));
        ArrayList<Order> all = new ArrayList<Order>(WoodenThings.madeFrom(who, world3, need2, stone2));
        for (Order z2 : WoodenThings.waitStone(need2, stone2)) {
            if (all.contains(z2)) continue;
            all.add(z2);
        }
        return all;
    }

    static boolean takeOutStone(BoryaEntity who, int howMany) {
        if (WoodenThings.stoneByHim(who) < howMany) {
            return false;
        }
        Inventory sack = who.bag();
        int remained = howMany;
        for (int i = 0; i < sack.size() && remained > 0; ++i) {
            ItemStack s = sack.getStack(i);
            if (!WoodenThings.stone2(s)) continue;
            int take = Math.min(remained, s.getCount());
            s.decrement(take);
            remained -= take;
            if (!s.isEmpty()) continue;
            sack.setStack(i, ItemStack.EMPTY);
        }
        sack.markDirty();
        ItemStack hand = who.getMainHandStack();
        if (remained > 0 && WoodenThings.stone2(hand)) {
            hand.decrement(Math.min(remained, hand.getCount()));
        }
        return true;
    }

    public static boolean setNeed() {
        return WoodenThings.mines2() && WoodenThings.stoneHowWiggle() && Pickaxe.tierPickaxe() >= 1;
    }

    public static boolean setWithPlanks() {
        return WoodenThings.setNeed() && Pickaxe.tierPickaxe() < 2;
    }

    public static boolean setFull(BoryaEntity who) {
        return !WoodenThings.setNeed() || WoodenThings.craftingTableInSack(who) && net.donila.friend.box.Box.count(who.bag(), WoodenThings::stick) >= 2 && (!WoodenThings.setWithPlanks() || net.donila.friend.box.Box.count(who.bag(), WoodenThings::plank) >= 3);
    }

    public static int plankOnPrepSet(BoryaEntity who) {
        int plank2;
        if (!WoodenThings.setNeed()) {
            return 0;
        }
        int n = plank2 = WoodenThings.craftingTableInSack(who) ? 0 : 4;
        if (net.donila.friend.box.Box.count(who.bag(), WoodenThings::stick) < 2) {
            plank2 += 2;
        }
        if (WoodenThings.setWithPlanks()) {
            plank2 += Math.max(0, 3 - net.donila.friend.box.Box.count(who.bag(), WoodenThings::plank));
        }
        return plank2;
    }

    public static boolean withTakeSet(BoryaEntity who, ServerWorld world3) {
        if (!WoodenThings.setNeed()) {
            return true;
        }
        if (!WoodenThings.craftingTableInSack(who) && !WoodenThings.withDoesCraftingTable(who, world3)) {
            return false;
        }
        if (!WoodenThings.inStick(who, world3, 2, WoodenThings.setWithPlanks() ? 3 : 0)) {
            return false;
        }
        if (WoodenThings.setWithPlanks()) {
            WoodenThings.inPlank(who, world3, 3);
        }
        return WoodenThings.setFull(who);
    }

    public static boolean log(ItemStack s) {
        return s.getItem().isIn(ItemTags.LOGS);
    }

    public static boolean plank(ItemStack s) {
        return s.getItem().isIn(ItemTags.PLANKS);
    }

    public static boolean stick(ItemStack s) {
        return s.getItem() == Items.STICK;
    }

    public static boolean tree(ItemStack s) {
        return WoodenThings.log(s) || WoodenThings.plank(s) || WoodenThings.stick(s);
    }

    public static boolean ownTree(ItemStack s) {
        return WoodenThings.tree(s) || s.getItem() == Items.CRAFTING_TABLE;
    }

    public static Tree inBoxN(Inventory boxN) {
        return new Tree(net.donila.friend.box.Box.count(boxN, WoodenThings::log), net.donila.friend.box.Box.count(boxN, WoodenThings::plank), net.donila.friend.box.Box.count(boxN, WoodenThings::stick));
    }

    public static Tree inSack(BoryaEntity who) {
        return WoodenThings.inBoxN(who.bag());
    }

    public static int plankOnPrep(List<Order> thing, boolean craftingTable, int stickExists) {
        int plank2 = 0;
        int stick = 0;
        for (Order z2 : thing) {
            plank2 += z2.plank2();
            stick += z2.stick();
        }
        int stickDoes = Math.max(0, stick - stickExists);
        return (plank2 += 2 * ((stickDoes + 3) / 4)) + (craftingTable ? 4 : 0);
    }

    public static boolean grip2(Tree exists, List<Order> thing, boolean craftingTable) {
        return exists.inPlank() >= WoodenThings.plankOnPrep(thing, craftingTable, exists.stick());
    }

    public static int logNotGrip(Tree exists, List<Order> thing, boolean craftingTable) {
        int no = WoodenThings.plankOnPrep(thing, craftingTable, exists.stick()) - exists.inPlank();
        return no <= 0 ? 0 : (no + 4 - 1) / 4;
    }

    public static Tree own(BoryaEntity who, ServerWorld world3, int notHIS) {
        Tree sack = WoodenThings.inSack(who);
        Tree exists = new Tree(Math.max(0, sack.log() - notHIS), sack.plank2(), sack.stick());
        return who.home().home() == null ? exists : exists.plus(WoodenThings.inChest(who, world3));
    }

    public static boolean craftingTableExists(BoryaEntity who, ServerWorld world3) {
        HomeMemory.Home home = who.home().home();
        BlockPos where = home == null ? who.getBlockPos() : new BlockPos((double)home.x(), (double)home.lower(), (double)home.z());
        return WoodenThings.craftingTableNearby(world3, where) != null || WoodenThings.craftingTableInSack(who);
    }

    public static int logOneself(BoryaEntity who, ServerWorld world3, List<Order> need2, int notHIS) {
        Tree exists = WoodenThings.own(who, world3, notHIS);
        int no = WoodenThings.plankOnPrep(need2, !WoodenThings.craftingTableExists(who, world3), exists.stick()) + WoodenThings.plankOnPrepSet(who) + 32 - exists.inPlank();
        return no <= 0 ? 0 : (no + 4 - 1) / 4;
    }

    public static List<BlockPos> chestHome(BoryaEntity who, ServerWorld world3) {
        HomeMemory.Home home = who.home().home();
        ArrayList<BlockPos> chest2 = new ArrayList<BlockPos>();
        if (home == null) {
            return chest2;
        }
        int cx = (int)Math.floor(home.x());
        int cz = (int)Math.floor(home.z());
        for (int kx = ChunkSectionPos.getSectionCoord((int)(cx - 24)); kx <= ChunkSectionPos.getSectionCoord((int)(cx + 24)); ++kx) {
            for (int towardZ = ChunkSectionPos.getSectionCoord((int)(cz - 24)); towardZ <= ChunkSectionPos.getSectionCoord((int)(cz + 24)); ++towardZ) {
                WorldChunk piece3 = world3.getChunkManager().getWorldChunk(kx, towardZ);
                if (piece3 == null) continue;
                for (BlockEntity be : piece3.getBlockEntities().values()) {
                    BlockPos p2 = be.getPos();
                    if (!(be instanceof ChestBlockEntity) || Math.abs(p2.getX() - cx) > 24 || Math.abs(p2.getZ() - cz) > 24 || p2.getY() < home.lower() - 1 || p2.getY() > home.top() + 1 || !BoryaBed.inHome(home, p2) || net.donila.friend.box.Box.trapped((World)world3, p2)) continue;
                    chest2.add(p2.toImmutable());
                }
            }
        }
        chest2.sort(Comparator.comparingDouble(p -> p.getSquaredDistance(who.getBlockPos())));
        return chest2;
    }

    public static Tree inChest(BoryaEntity who, ServerWorld world3) {
        Tree all2 = new Tree(0, 0, 0);
        for (BlockPos p : WoodenThings.chestHome(who, world3)) {
            Inventory boxN = net.donila.friend.box.Box.at((World)world3, p);
            if (boxN == null) continue;
            all2 = all2.plus(WoodenThings.inBoxN(boxN));
        }
        return all2;
    }

    public static BlockPos chestWith(BoryaEntity who, ServerWorld world3, Predicate<ItemStack> what) {
        for (BlockPos p : WoodenThings.chestHome(who, world3)) {
            Inventory boxN = net.donila.friend.box.Box.at((World)world3, p);
            if (boxN == null || !net.donila.friend.box.Box.has(boxN, what)) continue;
            return p;
        }
        return null;
    }

    public static BlockPos chestWhereTo(BoryaEntity who, ServerWorld world3, Predicate<ItemStack> what) {
        Inventory sack = who.bag();
        for (BlockPos p : WoodenThings.chestHome(who, world3)) {
            Inventory boxN = net.donila.friend.box.Box.at((World)world3, p);
            if (boxN == null) continue;
            for (int i = 0; i < sack.size(); ++i) {
                ItemStack s = sack.getStack(i);
                if (!what.test(s) || !WoodenThings.fits(boxN, s)) continue;
                return p;
            }
        }
        return null;
    }

    private static boolean fits(Inventory boxN, ItemStack s) {
        for (int i = 0; i < boxN.size(); ++i) {
            ItemStack there2 = boxN.getStack(i);
            if ((!there2.isEmpty() || !boxN.isValid(i, s)) && (!ItemStack.areEqual((ItemStack)there2, (ItemStack)s) || there2.getCount() >= there2.getMaxCount())) continue;
            return true;
        }
        return false;
    }

    public static ItemStack readyIn(Inventory boxN, Thing in, List<ItemStack> my, Tier need) {
        ItemStack best = WoodenThings.readyIn(boxN, in, my);
        if (need == null || best.isEmpty()) {
            return best;
        }
        return WoodenThings.worse(in, List.of(best), need) ? ItemStack.EMPTY : best;
    }

    public static ItemStack readyIn(Inventory boxN, Thing in, List<ItemStack> my) {
        int bestMy = my.stream().filter(s -> !WoodenThings.almostBroke(s)).mapToInt(s -> WoodenThings.weight(in, s)).max().orElse(Integer.MIN_VALUE);
        ItemStack best = ItemStack.EMPTY;
        for (int i = 0; i < boxN.size(); ++i) {
            ItemStack s2 = boxN.getStack(i);
            if (!WoodenThings.fit(in, s2) || WoodenThings.almostBroke(s2) || WoodenThings.weight(in, s2) <= bestMy || !best.isEmpty() && WoodenThings.weight(in, s2) <= WoodenThings.weight(in, best)) continue;
            best = s2;
        }
        return best;
    }

    public static BlockPos craftingTableNearby(ServerWorld world3, BlockPos where) {
        BlockPos best2 = null;
        double nearest = 1024.0;
        int far = 32;
        for (int kx = ChunkSectionPos.getSectionCoord((int)(where.getX() - far)); kx <= ChunkSectionPos.getSectionCoord((int)(where.getX() + far)); ++kx) {
            for (int towardZ = ChunkSectionPos.getSectionCoord((int)(where.getZ() - far)); towardZ <= ChunkSectionPos.getSectionCoord((int)(where.getZ() + far)); ++towardZ) {
                WorldChunk piece3 = world3.getChunkManager().getWorldChunk(kx, towardZ);
                if (piece3 == null) continue;
                ChunkSection[] parts = piece3.getSectionArray();
                for (int ch = 0; ch < parts.length; ++ch) {
                    ChunkSection parts2 = parts[ch];
                    int lowerParts = ChunkSectionPos.getBlockCoord((int)(0 + ch));
                    if (parts2 == null || parts2.isEmpty() || Math.abs(lowerParts + 8 - where.getY()) > 24 || !parts2.hasAny(s -> s.isOf(Blocks.CRAFTING_TABLE))) continue;
                    for (int x = 0; x < 16; ++x) {
                        for (int y = 0; y < 16; ++y) {
                            for (int z = 0; z < 16; ++z) {
                                BlockPos p;
                                double d3;
                                if (!parts2.getBlockState(x, y, z).isOf(Blocks.CRAFTING_TABLE) || !((d3 = (p = new BlockPos(ChunkSectionPos.getBlockCoord((int)kx) + x, lowerParts + y, ChunkSectionPos.getBlockCoord((int)towardZ) + z)).getSquaredDistance((Vec3i)where)) <= nearest)) continue;
                                nearest = d3;
                                best2 = p;
                            }
                        }
                    }
                }
            }
        }
        return best2;
    }

    public static boolean craftingTableInSack(BoryaEntity who) {
        return net.donila.friend.box.Box.has(who.bag(), s -> s.getItem() == Items.CRAFTING_TABLE);
    }

    public static BlockPos whereSetDown(ServerWorld world3, BoryaEntity who, BlockPos near) {
        BlockPos best = null;
        double better = Double.MAX_VALUE;
        for (int dy = -1; dy <= 1; ++dy) {
            for (int dx = -2; dx <= 2; ++dx) {
                for (int dz = -2; dz <= 2; ++dz) {
                    BlockPos p = near.add(dx, dy, dz);
                    double d3 = Math.abs(Math.hypot(dx, dz) - 1.5) + (double)Math.abs(dy) * 0.7;
                    if (d3 >= better || !WoodenThings.maySetDown(world3, who, p)) continue;
                    better = d3;
                    best = p.toImmutable();
                }
            }
        }
        return best;
    }

    public static boolean maySetDown(ServerWorld world3, BoryaEntity who, BlockPos p) {
        BlockState there2 = world3.getBlockState(p);
        if (!(there2.getMaterial().isReplaceable() && there2.getFluidState().isEmpty() && world3.getBlockState(p.down()).isSideSolidFullSquare((BlockView)world3, p.down(), Direction.UP))) {
            return false;
        }
        Box cell = new Box(p);
        if (who.getBoundingBox().intersects(cell)) {
            return false;
        }
        for (PlayerEntity player : world3.getPlayers()) {
            if (!player.getBoundingBox().intersects(cell)) continue;
            return false;
        }
        return true;
    }

    public static BlockPos whereGettingUp(ServerWorld world3, BoryaEntity who, BlockPos craftingTable) {
        BlockPos best = null;
        double better = Double.MAX_VALUE;
        for (Direction sides : Direction.Type.HORIZONTAL) {
            for (int dy = -1; dy <= 1; ++dy) {
                double d3;
                BlockPos p = craftingTable.offset(sides).up(dy);
                if (!world3.getBlockState(p).getCollisionShape((BlockView)world3, p).isEmpty() || !world3.getBlockState(p.up()).getCollisionShape((BlockView)world3, p.up()).isEmpty() || !world3.getBlockState(p).getFluidState().isEmpty() || !world3.getBlockState(p.down()).isSideSolidFullSquare((BlockView)world3, p.down(), Direction.UP) || !((d3 = p.getSquaredDistance(who.getBlockPos())) < better)) continue;
                better = d3;
                best = p.toImmutable();
            }
        }
        return best != null ? best : craftingTable;
    }

    public static boolean setDownCraftingTable(BoryaEntity who, ServerWorld world3, BlockPos where) {
        if (!WoodenThings.maySetDown(world3, who, where) || Toss.take(who.bag(), new ItemStack((ItemConvertible)Items.CRAFTING_TABLE), 1).isEmpty()) {
            return false;
        }
        if (!world3.getBlockState(where).isAir()) {
            world3.breakBlock(where, false, (Entity)who);
        }
        BlockState s = Blocks.CRAFTING_TABLE.getDefaultState();
        world3.setBlockState(where, s, 3);
        world3.playSound(null, where, s.getSoundGroup().getPlaceSound(), SoundCategory.BLOCKS, 1.0f, 0.8f);
        /* 1.16.5: emitGameEvent вырезан (game events нет) */;
        who.swingHand(Hand.MAIN_HAND);
        return true;
    }

    public static boolean tookAwayCraftingTable(BoryaEntity who, ServerWorld world3, BlockPos where) {
        if (where == null || !world3.getBlockState(where).isOf(Blocks.CRAFTING_TABLE)) {
            return false;
        }
        who.swingHand(Hand.MAIN_HAND);
        world3.breakBlock(where, false, (Entity)who);
        ItemStack remainder = who.stow(new ItemStack((ItemConvertible)Items.CRAFTING_TABLE));
        if (!remainder.isEmpty()) {
            who.dropStack(remainder);
        }
        return true;
    }

    static ItemStack plankFrom(ServerWorld world3, ItemStack log) {
        CraftingInventory entrance = new CraftingInventory(null, 1, 1);
        entrance.setStack(0, Stacks.copyWithCount(log, 1));
        return world3.getRecipeManager().getFirstMatch(RecipeType.CRAFTING, entrance, (World)world3).map(r2 -> r2.craft(entrance)).filter(WoodenThings::plank).orElse(ItemStack.EMPTY);
    }

    static int inPlank(BoryaEntity who, ServerWorld world3, int must) {
        Inventory sack = who.bag();
        int went = 0;
        for (int i = 0; i < sack.size() && net.donila.friend.box.Box.count(sack, WoodenThings::plank) < must; ++i) {
            ItemStack planks;
            ItemStack s = sack.getStack(i);
            while (WoodenThings.log(s) && net.donila.friend.box.Box.count(sack, WoodenThings::plank) < must && !(planks = WoodenThings.plankFrom(world3, s)).isEmpty()) {
                s.decrement(1);
                if (s.isEmpty()) {
                    sack.setStack(i, ItemStack.EMPTY);
                }
                sack.markDirty();
                ItemStack remainder = who.stow(planks);
                if (!remainder.isEmpty()) {
                    who.dropStack(remainder);
                }
                ++went;
            }
        }
        return went;
    }

    static boolean takeOut(BoryaEntity who, Predicate<ItemStack> what, int howMany) {
        Inventory sack = who.bag();
        if (net.donila.friend.box.Box.count(sack, what) < howMany) {
            return false;
        }
        int remained = howMany;
        for (int i = 0; i < sack.size() && remained > 0; ++i) {
            ItemStack s = sack.getStack(i);
            if (!what.test(s)) continue;
            int take = Math.min(remained, s.getCount());
            s.decrement(take);
            remained -= take;
            if (!s.isEmpty()) continue;
            sack.setStack(i, ItemStack.EMPTY);
        }
        sack.markDirty();
        return true;
    }

    static boolean inStick(BoryaEntity who, ServerWorld world3, int must, int plankLeftBehind) {
        while (net.donila.friend.box.Box.count(who.bag(), WoodenThings::stick) < must) {
            WoodenThings.inPlank(who, world3, plankLeftBehind + 2);
            if (!WoodenThings.takeOut(who, WoodenThings::plank, 2)) {
                return false;
            }
            ItemStack remainder = who.stow(new ItemStack((ItemConvertible)Items.STICK, 4));
            if (remainder.isEmpty()) continue;
            who.dropStack(remainder);
        }
        return true;
    }

    public static ItemStack withDoes(BoryaEntity who, ServerWorld world3, Order z2) {
        Thing in = z2.thing2();
        if (!WoodenThings.grip2(WoodenThings.inSack(who), List.of(z2), false) || WoodenThings.stoneByHim(who) < z2.stone2()) {
            return ItemStack.EMPTY;
        }
        if (!WoodenThings.inStick(who, world3, z2.stick(), z2.plank2())) {
            return ItemStack.EMPTY;
        }
        if (z2.tier() == Tier.IRON) {
            if (IronThings.ingotByHim(who) < z2.iron() || !WoodenThings.takeOut(who, WoodenThings::stick, z2.stick())) {
                return ItemStack.EMPTY;
            }
            if (!IronThings.takeOutIngot(who, z2.iron())) {
                who.stow(new ItemStack((ItemConvertible)Items.STICK, z2.stick()));
                return ItemStack.EMPTY;
            }
            return new ItemStack((ItemConvertible)in.iron);
        }
        if (z2.tier() == Tier.STONE) {
            if (!WoodenThings.takeOut(who, WoodenThings::stick, z2.stick())) {
                return ItemStack.EMPTY;
            }
            if (!WoodenThings.takeOutStone(who, z2.stone2())) {
                who.stow(new ItemStack((ItemConvertible)Items.STICK, z2.stick()));
                return ItemStack.EMPTY;
            }
            return new ItemStack((ItemConvertible)in.stone);
        }
        WoodenThings.inPlank(who, world3, in.plank2);
        if (!WoodenThings.takeOut(who, WoodenThings::stick, in.stick)) {
            return ItemStack.EMPTY;
        }
        if (!WoodenThings.takeOut(who, WoodenThings::plank, in.plank2)) {
            who.stow(new ItemStack((ItemConvertible)Items.STICK, in.stick));
            return ItemStack.EMPTY;
        }
        return new ItemStack((ItemConvertible)in.wooden);
    }

    public static boolean withDoesCraftingTable(BoryaEntity who, ServerWorld world3) {
        WoodenThings.inPlank(who, world3, 4);
        if (!WoodenThings.takeOut(who, WoodenThings::plank, 4)) {
            return false;
        }
        ItemStack remainder = who.stow(new ItemStack((ItemConvertible)Items.CRAFTING_TABLE));
        if (!remainder.isEmpty()) {
            who.dropStack(remainder);
        }
        return true;
    }

    public static int logInSack(BoryaEntity who) {
        return net.donila.friend.box.Box.count(who.bag(), WoodenThings::log);
    }

    public static PlayerEntity youNearby(BoryaEntity who) {
        PlayerEntity you = who.getEntityWorld().getClosestPlayer((Entity)who, 16.0);
        return you != null && !you.isSpectator() && you.isAlive() ? you : null;
    }

    static {
        WALL = System.getProperty("fabric-api.gametest") != null;
    }

    public static enum Tier {
        TREE(null),
        STONE(Thing.PICKAXE),
        IRON(Thing.PICKAXE);

        public final Thing means;

        private Tier(Thing means) {
            this.means = means;
        }
    }

    public static enum Thing {
        SWORD(Items.WOODEN_SWORD, Items.STONE_SWORD, Items.IRON_SWORD, 31, 2, 1, "деревянный меч", "каменный меч", "железный меч", "делает меч"),
        PICKAXE(Items.WOODEN_PICKAXE, Items.STONE_PICKAXE, Items.IRON_PICKAXE, 27, 3, 2, "деревянная кирка", "каменная кирка", "железная кирка", "делает кирку"),
        AXE(Items.WOODEN_AXE, Items.STONE_AXE, Items.IRON_AXE, 28, 3, 2, "деревянный топор", "каменный топор", "железный топор", "делает топор"),
        SHOVEL(Items.WOODEN_SHOVEL, Items.STONE_SHOVEL, Items.IRON_SHOVEL, 29, 1, 2, "деревянная лопата", "каменная лопата", "железная лопата", "делает лопату"),
        HOE(Items.WOODEN_HOE, Items.STONE_HOE, Items.IRON_HOE, 30, 2, 2, "деревянная мотыга", "каменная мотыга", "железная мотыга", "делает мотыгу");

        public final Item wooden;
        public final Item stone;
        public final Item iron;
        public final int cellN;
        public final int plank2;
        public final int stick;
        public final String name;
        public final String nameStone;
        public final String nameIron;
        public final String task2;

        private Thing(Item wooden, Item stone, Item iron, int cellN, int plank2, int stick, String name, String nameStone, String nameIron, String task2) {
            this.wooden = wooden;
            this.stone = stone;
            this.iron = iron;
            this.nameIron = nameIron;
            this.cellN = cellN;
            this.plank2 = plank2;
            this.stick = stick;
            this.name = name;
            this.nameStone = nameStone;
            this.task2 = task2;
        }

        public Item object(Tier with) {
            return with == Tier.IRON ? this.iron : (with == Tier.STONE ? this.stone : this.wooden);
        }

        public String name(Tier with) {
            return with == Tier.IRON ? this.nameIron : (with == Tier.STONE ? this.nameStone : this.name);
        }

        public int stone2() {
            return this.plank2;
        }

        public boolean thisShe(ItemStack s) {
            if (s.isEmpty()) {
                return false;
            }
            return switch (this.ordinal()) {
                default -> throw new IllegalStateException(null, null);
                case 0 -> s.getItem() instanceof SwordItem;
                case 1 -> s.getItem() instanceof PickaxeItem;
                case 2 -> s.getItem() instanceof AxeItem;
                case 3 -> s.getItem() instanceof ShovelItem;
                case 4 -> s.getItem() instanceof HoeItem;
            };
        }

        public int bit() {
            return 1 << this.ordinal();
        }

        public static Thing from(ItemStack s) {
            for (Thing in : Thing.values()) {
                if (s.getItem() != in.wooden && s.getItem() != in.stone) continue;
                return in;
            }
            return null;
        }
    }

    public record Order(Thing thing2, Tier tier) implements Product
    {
        public static Order tree(Thing in) {
            return new Order(in, Tier.TREE);
        }

        @Override
        public Item object() {
            return this.thing2.object(this.tier);
        }

        @Override
        public String displayName() {
            return this.thing2.name(this.tier);
        }

        @Override
        public String task2() {
            return this.thing2.task2;
        }

        @Override
        public int iron() {
            return this.tier == Tier.IRON ? this.thing2.plank2 : 0;
        }

        @Override
        public int plankWithTop() {
            return 0;
        }

        public int plank2() {
            return this.tier == Tier.TREE ? this.thing2.plank2 : 0;
        }

        public int stick() {
            return this.thing2.stick;
        }

        public int stone2() {
            return this.tier == Tier.STONE ? this.thing2.stone2() : 0;
        }

        public int bit() {
            return 1 << this.thing2.ordinal() + this.tier.ordinal() * Thing.values().length;
        }

        @Override
        public String toString() {
            return this.displayName();
        }
    }

    public record Tree(int log, int plank2, int stick) {
        public int inPlank() {
            return this.log * 4 + this.plank2;
        }

        Tree plus(Tree d3) {
            return new Tree(this.log + d3.log, this.plank2 + d3.plank2, this.stick + d3.stick);
        }
    }

    public static interface Product {
        public Item object();

        public String displayName();

        public String task2();

        public Tier tier();

        public int iron();

        public int plankWithTop();
    }
}

