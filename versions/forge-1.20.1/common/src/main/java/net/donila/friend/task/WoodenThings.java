package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import net.donila.friend.box.Box;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.BoryaSack;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.item.FormerOwnerPickaxe;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.core.NonNullList;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;

public final class WoodenThings {
    public static final int CRAFTING_TABLE_FAR = 32;
    public static final int ALMOST = 10;
    public static final int STOCK = 8;
    public static final int PLANK_IN_LOG = 4;
    public static final int PLANK_ON_PREP_CRAFTING_TABLE = 4;
    public static boolean minesOnPrepWall;
    public static boolean stoneOnPrepWall;
    private static final boolean WALL = System.getProperty("fabric-api.gametest") != null;
    public static boolean ironOnPrepWall;
    public static final int SET_STICK = 2;
    public static final int SET_PLANK = 3;
    public static final double YOU_NEARBY = 16.0;

    private WoodenThings() {
    }

    public static List<WoodenThings.Order> wooden(List<WoodenThings.Thing> thing) {
        return thing.stream().map(WoodenThings.Order::tree).toList();
    }

    public static boolean mines2() {
        return minesOnPrepWall || OpenSkills.mines2();
    }

    public static boolean can(WoodenThings.Thing in) {
        return can(in, WoodenThings.Tier.TREE);
    }

    public static boolean can(WoodenThings.Thing in, WoodenThings.Tier with) {
        if ((with != WoodenThings.Tier.STONE || stoneHowWiggle()) && (with != WoodenThings.Tier.IRON || ironHowWiggle())) {
            ItemStack s = new ItemStack(in.object(with));
            return in == WoodenThings.Thing.SWORD ? Gear.canSword2(s) : BoryaSack.alongStrength(s);
        } else {
            return false;
        }
    }

    public static boolean stoneHowWiggle() {
        return !WALL || stoneOnPrepWall;
    }

    public static boolean ironHowWiggle() {
        return !WALL || ironOnPrepWall;
    }

    public static WoodenThings.Tier best(WoodenThings.Thing in) {
        if (can(in, WoodenThings.Tier.STONE)) {
            return WoodenThings.Tier.STONE;
        } else {
            return can(in, WoodenThings.Tier.TREE) ? WoodenThings.Tier.TREE : null;
        }
    }

    public static boolean fit(WoodenThings.Thing in, ItemStack s) {
        if (in.thisShe(s) && !FormerOwnerPickaxe.hid(s)) {
            return in == WoodenThings.Thing.SWORD ? Gear.canSword2(s) : BoryaSack.alongStrength(s);
        } else {
            return false;
        }
    }

    public static List<ItemStack> my(BoryaEntity who, WoodenThings.Thing in) {
        List<ItemStack> my = new ArrayList<>();

        for (ItemStack s : new ItemStack[]{who.getMainHandItem(), who.getOffhandItem()}) {
            if (fit(in, s)) {
                my.add(s);
            }
        }

        Container sack = who.bag();

        for (int i = 0; i < sack.getContainerSize(); i++) {
            ItemStack s = sack.getItem(i);
            if (fit(in, s)) {
                my.add(s);
            }
        }

        return my;
    }

    static int weight(WoodenThings.Thing in, ItemStack s) {
        return in == WoodenThings.Thing.SWORD ? Gear.tierSword(s) : BoryaSack.weightTool(s);
    }

    public static boolean worseWooden(WoodenThings.Thing in, List<ItemStack> my) {
        return worse(in, my, WoodenThings.Tier.TREE);
    }

    public static boolean worse(WoodenThings.Thing in, List<ItemStack> my, WoodenThings.Tier with) {
        ItemStack newName = new ItemStack(in.object(with));
        if (in == WoodenThings.Thing.SWORD) {
            int best2 = my.stream().mapToInt(Gear::tierSword).max().orElse(Integer.MIN_VALUE);
            return best2 < Gear.tierSword(newName);
        } else {
            int best = my.stream().mapToInt(s -> weight(in, s)).max().orElse(Integer.MIN_VALUE);
            return best < weight(in, newName);
        }
    }

    public static boolean almostBroke(ItemStack s) {
        return s.isDamageableItem() && s.getMaxDamage() - s.getDamageValue() < 10;
    }

    public static boolean need(BoryaEntity who, WoodenThings.Thing in) {
        return whichNeed(who, in) != null;
    }

    public static WoodenThings.Tier whichNeed(BoryaEntity who, WoodenThings.Thing in) {
        WoodenThings.Tier best = best(in);
        if (IronThings.needIron(who, in) && IronThings.goals2(who, in)) {
            return WoodenThings.Tier.IRON;
        } else if (best == null) {
            return null;
        } else {
            List<ItemStack> my = my(who, in);
            if (my.isEmpty()) {
                return best;
            } else {
                return !worse(in, my, best) && !my.stream().allMatch(WoodenThings::almostBroke) ? null : best;
            }
        }
    }

    public static List<WoodenThings.Order> need2(BoryaEntity who) {
        return mines2() ? needAlways(who) : new ArrayList<>();
    }

    public static List<WoodenThings.Order> needAlways(BoryaEntity who) {
        List<WoodenThings.Order> list2 = new ArrayList<>();

        for (WoodenThings.Thing in : WoodenThings.Thing.values()) {
            WoodenThings.Tier with = whichNeed(who, in);
            if (with != null) {
                list2.add(new WoodenThings.Order(in, with));
            }
        }

        return list2;
    }

    public static boolean stone2(ItemStack s) {
        return s.is(ItemTags.STONE_TOOL_MATERIALS);
    }

    public static int stoneByHim(BoryaEntity who) {
        ItemStack hand = who.getMainHandItem();
        return Box.count(who.bag(), WoodenThings::stone2) + (stone2(hand) ? hand.getCount() : 0);
    }

    public static int stoneIntoChest(BoryaEntity who, ServerLevel world3) {
        int all2 = 0;

        for (BlockPos p : chestHome(who, world3)) {
            Container boxN = Box.at(world3, p);
            if (boxN != null) {
                all2 += Box.count(boxN, WoodenThings::stone2);
            }
        }

        return all2;
    }

    public static int stoneOnPrep(List<WoodenThings.Order> order) {
        return order.stream().mapToInt(WoodenThings.Order::stone2).sum();
    }

    public static List<WoodenThings.Order> stone(List<WoodenThings.Order> order) {
        return order.stream().filter(z2 -> z2.tier() == WoodenThings.Tier.STONE).toList();
    }

    public static boolean willGetSelf(BoryaEntity who, ServerLevel world3, WoodenThings.Tier with) {
        return with != WoodenThings.Tier.STONE || Pickaxe.tierPickaxe() >= 1 && !who.stockTree().stoneNo(world3);
    }

    public static WoodenThings.Order now2(BoryaEntity who, ServerLevel world3, WoodenThings.Order goals2, int stone2Exists) {
        if (goals2.tier() == WoodenThings.Tier.IRON) {
            return IronThings.now2(who, world3, goals2.thing2()) ? goals2 : null;
        }

        if (goals2.tier() != WoodenThings.Tier.TREE && stone2Exists < goals2.stone2()) {
            if (my(who, goals2.thing2()).isEmpty() && can(goals2.thing2(), WoodenThings.Tier.TREE)) {
                boolean means = goals2.thing2() == goals2.tier().means;
                return !means && willGetSelf(who, world3, goals2.tier()) ? null : WoodenThings.Order.tree(goals2.thing2());
            } else {
                return null;
            }
        } else {
            return goals2;
        }
    }

    public static List<WoodenThings.Order> madeFrom(BoryaEntity who, ServerLevel world3, List<WoodenThings.Order> need2, int stone2Exists) {
        List<WoodenThings.Order> willMake = new ArrayList<>();
        int stone2 = stone2Exists;

        for (WoodenThings.Order z2 : need2) {
            WoodenThings.Order with = now2(who, world3, z2, stone2);
            if (with != null) {
                stone2 -= with.stone2();
                willMake.add(with);
            }
        }

        return willMake;
    }

    public static WoodenThings.Order axeNow(BoryaEntity who, ServerLevel world3) {
        WoodenThings.Tier with = best(WoodenThings.Thing.AXE);
        return with == null ? null : now2(who, world3, new WoodenThings.Order(WoodenThings.Thing.AXE, with), stoneByHim(who));
    }

    public static List<WoodenThings.Order> waitStone(List<WoodenThings.Order> need2, int stone2Exists) {
        List<WoodenThings.Order> wait = new ArrayList<>();
        int stone2 = stone2Exists;

        for (WoodenThings.Order z2 : need2) {
            if (z2.tier() == WoodenThings.Tier.STONE) {
                if (stone2 >= z2.stone2()) {
                    stone2 -= z2.stone2();
                } else {
                    wait.add(z2);
                }
            }
        }

        return wait;
    }

    public static List<WoodenThings.Order> onPrepTree(BoryaEntity who, ServerLevel world3) {
        List<WoodenThings.Order> need2 = need2(who);
        if (stone(need2).isEmpty()) {
            return need2;
        }

        int stone2 = stoneByHim(who) + (who.home().home() == null ? 0 : stoneIntoChest(who, world3));
        List<WoodenThings.Order> all = new ArrayList<>(madeFrom(who, world3, need2, stone2));

        for (WoodenThings.Order z2 : waitStone(need2, stone2)) {
            if (!all.contains(z2)) {
                all.add(z2);
            }
        }

        return all;
    }

    static boolean takeOutStone(BoryaEntity who, int howMany) {
        if (stoneByHim(who) < howMany) {
            return false;
        }

        Container sack = who.bag();
        int remained = howMany;

        for (int i = 0; i < sack.getContainerSize() && remained > 0; i++) {
            ItemStack s = sack.getItem(i);
            if (stone2(s)) {
                int take = Math.min(remained, s.getCount());
                s.shrink(take);
                remained -= take;
                if (s.isEmpty()) {
                    sack.setItem(i, ItemStack.EMPTY);
                }
            }
        }

        sack.setChanged();
        ItemStack hand = who.getMainHandItem();
        if (remained > 0 && stone2(hand)) {
            hand.shrink(Math.min(remained, hand.getCount()));
        }

        return true;
    }

    public static boolean setNeed() {
        return mines2() && stoneHowWiggle() && Pickaxe.tierPickaxe() >= 1;
    }

    public static boolean setWithPlanks() {
        return setNeed() && Pickaxe.tierPickaxe() < 2;
    }

    public static boolean setFull(BoryaEntity who) {
        return !setNeed()
            || craftingTableInSack(who) && Box.count(who.bag(), WoodenThings::stick) >= 2 && (!setWithPlanks() || Box.count(who.bag(), WoodenThings::plank) >= 3);
    }

    public static int plankOnPrepSet(BoryaEntity who) {
        if (!setNeed()) {
            return 0;
        }

        int plank2 = craftingTableInSack(who) ? 0 : 4;
        if (Box.count(who.bag(), WoodenThings::stick) < 2) {
            plank2 += 2;
        }

        if (setWithPlanks()) {
            plank2 += Math.max(0, 3 - Box.count(who.bag(), WoodenThings::plank));
        }

        return plank2;
    }

    public static boolean withTakeSet(BoryaEntity who, ServerLevel world3) {
        if (!setNeed()) {
            return true;
        }

        if (!craftingTableInSack(who) && !withDoesCraftingTable(who, world3)) {
            return false;
        }

        if (!inStick(who, world3, 2, setWithPlanks() ? 3 : 0)) {
            return false;
        }

        if (setWithPlanks()) {
            inPlank(who, world3, 3);
        }

        return setFull(who);
    }

    public static boolean log(ItemStack s) {
        return s.is(ItemTags.LOGS);
    }

    public static boolean plank(ItemStack s) {
        return s.is(ItemTags.PLANKS);
    }

    public static boolean stick(ItemStack s) {
        return s.is(Items.STICK);
    }

    public static boolean tree(ItemStack s) {
        return log(s) || plank(s) || stick(s);
    }

    public static boolean ownTree(ItemStack s) {
        return tree(s) || s.is(Items.CRAFTING_TABLE);
    }

    public static WoodenThings.Tree inBoxN(Container boxN) {
        return new WoodenThings.Tree(
            Box.count(boxN, WoodenThings::log), Box.count(boxN, WoodenThings::plank), Box.count(boxN, WoodenThings::stick)
        );
    }

    public static WoodenThings.Tree inSack(BoryaEntity who) {
        return inBoxN(who.bag());
    }

    public static int plankOnPrep(List<WoodenThings.Order> thing, boolean craftingTable, int stickExists) {
        int plank2 = 0;
        int stick = 0;

        for (WoodenThings.Order z2 : thing) {
            plank2 += z2.plank2();
            stick += z2.stick();
        }

        int stickDoes = Math.max(0, stick - stickExists);
        plank2 += 2 * ((stickDoes + 3) / 4);
        return plank2 + (craftingTable ? 4 : 0);
    }

    public static boolean grip2(WoodenThings.Tree exists, List<WoodenThings.Order> thing, boolean craftingTable) {
        return exists.inPlank() >= plankOnPrep(thing, craftingTable, exists.stick());
    }

    public static int logNotGrip(WoodenThings.Tree exists, List<WoodenThings.Order> thing, boolean craftingTable) {
        int no = plankOnPrep(thing, craftingTable, exists.stick()) - exists.inPlank();
        return no <= 0 ? 0 : (no + 4 - 1) / 4;
    }

    public static WoodenThings.Tree own(BoryaEntity who, ServerLevel world3, int notHIS) {
        WoodenThings.Tree sack = inSack(who);
        WoodenThings.Tree exists = new WoodenThings.Tree(Math.max(0, sack.log() - notHIS), sack.plank2(), sack.stick());
        return who.home().home() == null ? exists : exists.plus(inChest(who, world3));
    }

    public static boolean craftingTableExists(BoryaEntity who, ServerLevel world3) {
        HomeMemory.Home home = who.home().home();
        BlockPos where = home == null ? who.blockPosition() : BlockPos.containing(home.x(), home.lower(), home.z());
        return craftingTableNearby(world3, where) != null || craftingTableInSack(who);
    }

    public static int logOneself(BoryaEntity who, ServerLevel world3, List<WoodenThings.Order> need2, int notHIS) {
        WoodenThings.Tree exists = own(who, world3, notHIS);
        int no = plankOnPrep(need2, !craftingTableExists(who, world3), exists.stick()) + plankOnPrepSet(who) + 32 - exists.inPlank();
        return no <= 0 ? 0 : (no + 4 - 1) / 4;
    }

    public static List<BlockPos> chestHome(BoryaEntity who, ServerLevel world3) {
        HomeMemory.Home home = who.home().home();
        List<BlockPos> chest2 = new ArrayList<>();
        if (home == null) {
            return chest2;
        }

        int cx = (int)Math.floor(home.x());
        int cz = (int)Math.floor(home.z());

        for (int kx = SectionPos.blockToSectionCoord(cx - 24); kx <= SectionPos.blockToSectionCoord(cx + 24); kx++) {
            for (int towardZ = SectionPos.blockToSectionCoord(cz - 24); towardZ <= SectionPos.blockToSectionCoord(cz + 24); towardZ++) {
                LevelChunk piece3 = world3.getChunkSource().getChunkNow(kx, towardZ);
                if (piece3 != null) {
                    for (BlockEntity be : piece3.getBlockEntities().values()) {
                        BlockPos p = be.getBlockPos();
                        if (be instanceof ChestBlockEntity
                            && Math.abs(p.getX() - cx) <= 24
                            && Math.abs(p.getZ() - cz) <= 24
                            && p.getY() >= home.lower() - 1
                            && p.getY() <= home.top() + 1
                            && BoryaBed.inHome(home, p)
                            && !Box.trapped(world3, p)) {
                            chest2.add(p.immutable());
                        }
                    }
                }
            }
        }

        chest2.sort(Comparator.comparingDouble(px -> px.distToCenterSqr(who.position())));
        return chest2;
    }

    public static WoodenThings.Tree inChest(BoryaEntity who, ServerLevel world3) {
        WoodenThings.Tree all2 = new WoodenThings.Tree(0, 0, 0);

        for (BlockPos p : chestHome(who, world3)) {
            Container boxN = Box.at(world3, p);
            if (boxN != null) {
                all2 = all2.plus(inBoxN(boxN));
            }
        }

        return all2;
    }

    public static BlockPos chestWith(BoryaEntity who, ServerLevel world3, Predicate<ItemStack> what) {
        for (BlockPos p : chestHome(who, world3)) {
            Container boxN = Box.at(world3, p);
            if (boxN != null && Box.has(boxN, what)) {
                return p;
            }
        }

        return null;
    }

    public static BlockPos chestWhereTo(BoryaEntity who, ServerLevel world3, Predicate<ItemStack> what) {
        Container sack = who.bag();

        for (BlockPos p : chestHome(who, world3)) {
            Container boxN = Box.at(world3, p);
            if (boxN != null) {
                for (int i = 0; i < sack.getContainerSize(); i++) {
                    ItemStack s = sack.getItem(i);
                    if (what.test(s) && fits(boxN, s)) {
                        return p;
                    }
                }
            }
        }

        return null;
    }

    private static boolean fits(Container boxN, ItemStack s) {
        for (int i = 0; i < boxN.getContainerSize(); i++) {
            ItemStack there2 = boxN.getItem(i);
            if (there2.isEmpty() && boxN.canPlaceItem(i, s) || ItemStack.isSameItemSameTags(there2, s) && there2.getCount() < there2.getMaxStackSize()) {
                return true;
            }
        }

        return false;
    }

    public static ItemStack readyIn(Container boxN, WoodenThings.Thing in, List<ItemStack> my, WoodenThings.Tier need) {
        ItemStack best = readyIn(boxN, in, my);
        if (need != null && !best.isEmpty()) {
            return worse(in, List.of(best), need) ? ItemStack.EMPTY : best;
        } else {
            return best;
        }
    }

    public static ItemStack readyIn(Container boxN, WoodenThings.Thing in, List<ItemStack> my) {
        int bestMy = my.stream().filter(sx -> !almostBroke(sx)).mapToInt(sx -> weight(in, sx)).max().orElse(Integer.MIN_VALUE);
        ItemStack best = ItemStack.EMPTY;

        for (int i = 0; i < boxN.getContainerSize(); i++) {
            ItemStack s = boxN.getItem(i);
            if (fit(in, s) && !almostBroke(s) && weight(in, s) > bestMy && (best.isEmpty() || weight(in, s) > weight(in, best))) {
                best = s;
            }
        }

        return best;
    }

    public static BlockPos craftingTableNearby(ServerLevel world3, BlockPos where) {
        BlockPos best2 = null;
        double nearest = 1024.0;
        int far = 32;

        for (int kx = SectionPos.blockToSectionCoord(where.getX() - far); kx <= SectionPos.blockToSectionCoord(where.getX() + far); kx++) {
            for (int towardZ = SectionPos.blockToSectionCoord(where.getZ() - far); towardZ <= SectionPos.blockToSectionCoord(where.getZ() + far); towardZ++) {
                LevelChunk piece3 = world3.getChunkSource().getChunkNow(kx, towardZ);
                if (piece3 != null) {
                    LevelChunkSection[] parts = piece3.getSections();

                    for (int ch = 0; ch < parts.length; ch++) {
                        LevelChunkSection parts2 = parts[ch];
                        int lowerParts = SectionPos.sectionToBlockCoord(piece3.getMinSection() + ch);
                        if (parts2 != null && !parts2.hasOnlyAir() && Math.abs(lowerParts + 8 - where.getY()) <= 24 && parts2.maybeHas(s -> s.is(Blocks.CRAFTING_TABLE))) {
                            for (int x = 0; x < 16; x++) {
                                for (int y = 0; y < 16; y++) {
                                    for (int z = 0; z < 16; z++) {
                                        if (parts2.getBlockState(x, y, z).is(Blocks.CRAFTING_TABLE)) {
                                            BlockPos p = new BlockPos(
                                                SectionPos.sectionToBlockCoord(kx) + x, lowerParts + y, SectionPos.sectionToBlockCoord(towardZ) + z
                                            );
                                            double d3 = p.distSqr(where);
                                            if (d3 <= nearest) {
                                                nearest = d3;
                                                best2 = p;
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

        return best2;
    }

    public static boolean craftingTableInSack(BoryaEntity who) {
        return Box.has(who.bag(), s -> s.is(Items.CRAFTING_TABLE));
    }

    public static BlockPos whereSetDown(ServerLevel world3, BoryaEntity who, BlockPos near) {
        BlockPos best = null;
        double better = Double.MAX_VALUE;

        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    BlockPos p = near.offset(dx, dy, dz);
                    double d3 = Math.abs(Math.hypot(dx, dz) - 1.5) + Math.abs(dy) * 0.7;
                    if (!(d3 >= better) && maySetDown(world3, who, p)) {
                        better = d3;
                        best = p.immutable();
                    }
                }
            }
        }

        return best;
    }

    public static boolean maySetDown(ServerLevel world3, BoryaEntity who, BlockPos p) {
        BlockState there2 = world3.getBlockState(p);
        if (there2.canBeReplaced() && there2.getFluidState().isEmpty() && world3.getBlockState(p.below()).isFaceSturdy(world3, p.below(), Direction.UP)) {
            net.minecraft.world.phys.AABB cell = new net.minecraft.world.phys.AABB(p);
            if (who.getBoundingBox().intersects(cell)) {
                return false;
            }

            for (Player player : world3.players()) {
                if (player.getBoundingBox().intersects(cell)) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    public static BlockPos whereGettingUp(ServerLevel world3, BoryaEntity who, BlockPos craftingTable) {
        BlockPos best = null;
        double better = Double.MAX_VALUE;

        for (Direction sides : Plane.HORIZONTAL) {
            for (int dy = -1; dy <= 1; dy++) {
                BlockPos p = craftingTable.relative(sides).above(dy);
                if (world3.getBlockState(p).getCollisionShape(world3, p).isEmpty()
                    && world3.getBlockState(p.above()).getCollisionShape(world3, p.above()).isEmpty()
                    && world3.getBlockState(p).getFluidState().isEmpty()
                    && world3.getBlockState(p.below()).isFaceSturdy(world3, p.below(), Direction.UP)) {
                    double d3 = p.distToCenterSqr(who.position());
                    if (d3 < better) {
                        better = d3;
                        best = p.immutable();
                    }
                }
            }
        }

        return best != null ? best : craftingTable;
    }

    public static boolean setDownCraftingTable(BoryaEntity who, ServerLevel world3, BlockPos where) {
        if (maySetDown(world3, who, where) && !Toss.take(who.bag(), new ItemStack(Items.CRAFTING_TABLE), 1).isEmpty()) {
            if (!world3.getBlockState(where).isAir()) {
                world3.destroyBlock(where, false, who);
            }

            BlockState s = Blocks.CRAFTING_TABLE.defaultBlockState();
            world3.setBlock(where, s, 3);
            world3.playSound(null, where, s.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0F, 0.8F);
            world3.gameEvent(GameEvent.BLOCK_PLACE, where, Context.of(who, s));
            who.swing(InteractionHand.MAIN_HAND);
            return true;
        } else {
            return false;
        }
    }

    public static boolean tookAwayCraftingTable(BoryaEntity who, ServerLevel world3, BlockPos where) {
        if (where != null && world3.getBlockState(where).is(Blocks.CRAFTING_TABLE)) {
            who.swing(InteractionHand.MAIN_HAND);
            world3.destroyBlock(where, false, who);
            ItemStack remainder = who.stow(new ItemStack(Items.CRAFTING_TABLE));
            if (!remainder.isEmpty()) {
                who.spawnAtLocation(remainder);
            }

            return true;
        } else {
            return false;
        }
    }

    static ItemStack plankFrom(ServerLevel world3, ItemStack log) {
        // 1.20.1: CraftingInput нет — берём временный верстачный контейнер 1 на 1. Клетки кладём
        // готовым списком: setItem у него дёргает menu.slotsChanged, а menu здесь null (меню нет).
        NonNullList<ItemStack> cell2 = NonNullList.withSize(1, ItemStack.EMPTY);
        cell2.set(0, log.copyWithCount(1));
        CraftingContainer entrance = new TransientCraftingContainer(null, 1, 1, cell2);
        return world3.getRecipeManager()
            .getRecipeFor(RecipeType.CRAFTING, entrance, world3)
            .map(r2 -> r2.assemble(entrance, world3.registryAccess()))
            .filter(WoodenThings::plank)
            .orElse(ItemStack.EMPTY);
    }

    static int inPlank(BoryaEntity who, ServerLevel world3, int must) {
        Container sack = who.bag();
        int went = 0;

        for (int i = 0; i < sack.getContainerSize() && Box.count(sack, WoodenThings::plank) < must; i++) {
            for (ItemStack s = sack.getItem(i); log(s) && Box.count(sack, WoodenThings::plank) < must; went++) {
                ItemStack planks = plankFrom(world3, s);
                if (!planks.isEmpty()) {
                    s.shrink(1);
                    if (s.isEmpty()) {
                        sack.setItem(i, ItemStack.EMPTY);
                    }

                    sack.setChanged();
                    ItemStack remainder = who.stow(planks);
                    if (!remainder.isEmpty()) {
                        who.spawnAtLocation(remainder);
                    }
                    continue;
                }
            }
        }

        return went;
    }

    static boolean takeOut(BoryaEntity who, Predicate<ItemStack> what, int howMany) {
        Container sack = who.bag();
        if (Box.count(sack, what) < howMany) {
            return false;
        }

        int remained = howMany;

        for (int i = 0; i < sack.getContainerSize() && remained > 0; i++) {
            ItemStack s = sack.getItem(i);
            if (what.test(s)) {
                int take = Math.min(remained, s.getCount());
                s.shrink(take);
                remained -= take;
                if (s.isEmpty()) {
                    sack.setItem(i, ItemStack.EMPTY);
                }
            }
        }

        sack.setChanged();
        return true;
    }

    static boolean inStick(BoryaEntity who, ServerLevel world3, int must, int plankLeftBehind) {
        while (Box.count(who.bag(), WoodenThings::stick) < must) {
            inPlank(who, world3, plankLeftBehind + 2);
            if (!takeOut(who, WoodenThings::plank, 2)) {
                return false;
            }

            ItemStack remainder = who.stow(new ItemStack(Items.STICK, 4));
            if (!remainder.isEmpty()) {
                who.spawnAtLocation(remainder);
            }
        }

        return true;
    }

    public static ItemStack withDoes(BoryaEntity who, ServerLevel world3, WoodenThings.Order z2) {
        WoodenThings.Thing in = z2.thing2();
        if (!grip2(inSack(who), List.of(z2), false) || stoneByHim(who) < z2.stone2()) {
            return ItemStack.EMPTY;
        }

        if (!inStick(who, world3, z2.stick(), z2.plank2())) {
            return ItemStack.EMPTY;
        }

        if (z2.tier() == WoodenThings.Tier.IRON) {
            if (IronThings.ingotByHim(who) < z2.iron() || !takeOut(who, WoodenThings::stick, z2.stick())) {
                return ItemStack.EMPTY;
            } else if (!IronThings.takeOutIngot(who, z2.iron())) {
                who.stow(new ItemStack(Items.STICK, z2.stick()));
                return ItemStack.EMPTY;
            } else {
                return new ItemStack(in.iron);
            }
        } else if (z2.tier() != WoodenThings.Tier.STONE) {
            inPlank(who, world3, in.plank2);
            if (!takeOut(who, WoodenThings::stick, in.stick)) {
                return ItemStack.EMPTY;
            } else if (!takeOut(who, WoodenThings::plank, in.plank2)) {
                who.stow(new ItemStack(Items.STICK, in.stick));
                return ItemStack.EMPTY;
            } else {
                return new ItemStack(in.wooden);
            }
        } else if (!takeOut(who, WoodenThings::stick, z2.stick())) {
            return ItemStack.EMPTY;
        } else if (!takeOutStone(who, z2.stone2())) {
            who.stow(new ItemStack(Items.STICK, z2.stick()));
            return ItemStack.EMPTY;
        } else {
            return new ItemStack(in.stone);
        }
    }

    public static boolean withDoesCraftingTable(BoryaEntity who, ServerLevel world3) {
        inPlank(who, world3, 4);
        if (!takeOut(who, WoodenThings::plank, 4)) {
            return false;
        }

        ItemStack remainder = who.stow(new ItemStack(Items.CRAFTING_TABLE));
        if (!remainder.isEmpty()) {
            who.spawnAtLocation(remainder);
        }

        return true;
    }

    public static int logInSack(BoryaEntity who) {
        return Box.count(who.bag(), WoodenThings::log);
    }

    public static Player youNearby(BoryaEntity who) {
        Player you = who.level().getNearestPlayer(who, 16.0);
        return you != null && !you.isSpectator() && you.isAlive() ? you : null;
    }

    public enum Thing {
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

        Thing(Item wooden, Item stone, Item iron, int cellN, int plank2, int stick, String name, String nameStone, String nameIron, String task2) {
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

        public Item object(WoodenThings.Tier with) {
            return with == WoodenThings.Tier.IRON ? this.iron : (with == WoodenThings.Tier.STONE ? this.stone : this.wooden);
        }

        public String name(WoodenThings.Tier with) {
            return with == WoodenThings.Tier.IRON ? this.nameIron : (with == WoodenThings.Tier.STONE ? this.nameStone : this.name);
        }

        public int stone2() {
            return this.plank2;
        }

        public boolean thisShe(ItemStack s) {
            if (s.isEmpty()) {
                return false;
            }

            return switch (this) {
                case SWORD -> s.getItem() instanceof SwordItem;
                case PICKAXE -> s.is(ItemTags.PICKAXES);
                case AXE -> s.is(ItemTags.AXES);
                case SHOVEL -> s.is(ItemTags.SHOVELS);
                case HOE -> s.is(ItemTags.HOES);
            };
        }

        public int bit() {
            return 1 << this.ordinal();
        }

        public static WoodenThings.Thing from(ItemStack s) {
            for (WoodenThings.Thing in : values()) {
                if (s.is(in.wooden) || s.is(in.stone)) {
                    return in;
                }
            }

            return null;
        }
    }

    public record Tree(int log, int plank2, int stick) {
        public int inPlank() {
            return this.log * 4 + this.plank2;
        }

        WoodenThings.Tree plus(WoodenThings.Tree d3) {
            return new WoodenThings.Tree(this.log + d3.log, this.plank2 + d3.plank2, this.stick + d3.stick);
        }
    }

    public record Order(WoodenThings.Thing thing2, WoodenThings.Tier tier) implements WoodenThings.Product {
        public static WoodenThings.Order tree(WoodenThings.Thing in) {
            return new WoodenThings.Order(in, WoodenThings.Tier.TREE);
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
            return this.tier == WoodenThings.Tier.IRON ? this.thing2.plank2 : 0;
        }

        @Override
        public int plankWithTop() {
            return 0;
        }

        public int plank2() {
            return this.tier == WoodenThings.Tier.TREE ? this.thing2.plank2 : 0;
        }

        public int stick() {
            return this.thing2.stick;
        }

        public int stone2() {
            return this.tier == WoodenThings.Tier.STONE ? this.thing2.stone2() : 0;
        }

        public int bit() {
            return 1 << this.thing2.ordinal() + this.tier.ordinal() * WoodenThings.Thing.values().length;
        }

        @Override
        public String toString() {
            return this.displayName();
        }
    }

    public interface Product {
        Item object();

        String displayName();

        String task2();

        WoodenThings.Tier tier();

        int iron();

        int plankWithTop();
    }

    public enum Tier {
        TREE(null),
        STONE(WoodenThings.Thing.PICKAXE),
        IRON(WoodenThings.Thing.PICKAXE);

        public final WoodenThings.Thing means;

        Tier(WoodenThings.Thing means) {
            this.means = means;
        }
    }
}
