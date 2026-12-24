/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.donila.friend.shim.ItemOwner;
import net.minecraft.item.ShovelItem;
import net.donila.friend.shim.Stacks;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.donila.friend.box.Box;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.BoryaSack;
import net.donila.friend.food.Food;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.task.WoodenThings;
import net.donila.friend.task.IronThings;
import net.donila.friend.task.Underground;
import net.donila.friend.task.Eat;
import net.donila.friend.task.Valuables;
import net.minecraft.block.ChestBlock;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.tag.ItemTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

public final class Excess {
    public static final int ROW = 9;
    static final double FOOD_ONESELF = 10.0;
    static final int SIMPLE = 0;
    static final int WITH_BEAST = 1;
    static final int STOCK = 2;
    static final int OTHER_STUFF = 3;
    static final int NEVER = -1;

    private Excess() {
    }

    public static int[] own(BoryaEntity who) {
        Inventory sack = who.bag();
        int[] own = new int[27];
        ArrayList<Integer> food = new ArrayList<Integer>();
        for (int i = 0; i < 27; ++i) {
            ItemStack s = sack.getStack(i);
            if (s.isEmpty()) continue;
            if (Excess.yourOrNeed(who, s)) {
                own[i] = s.getCount();
                continue;
            }
            if (!Eat.maySelf(s)) continue;
            food.add(i);
        }
        food.sort((a, b) -> Double.compare(Food.restores(sack.getStack(a.intValue())), Food.restores(sack.getStack(b.intValue()))));
        double gathered = 0.0;
        Iterator iterator = food.iterator();
        while (iterator.hasNext()) {
            int must;
            int i = (Integer)iterator.next();
            if (gathered >= 10.0) break;
            ItemStack s = sack.getStack(i);
            double give = Math.max(0.1, Food.restores(s));
            own[i] = must = Math.min(s.getCount(), (int)Math.ceil((10.0 - gathered) / give));
            gathered += (double)must * give;
        }
        return own;
    }

    static boolean yourOrNeed(BoryaEntity who, ItemStack s) {
        if (s.getItem().isIn(ItemTags.BEDS)) {
            return true;
        }
        if (who.firewood() != null && s.getItem().isIn(ItemTags.LOGS)) {
            return true;
        }
        if (WoodenThings.mines2() && (WoodenThings.ownTree(s) || IronThings.own(who, s))) {
            return true;
        }
        return who.underGround().existsYour() && Underground.ore2(s);
    }

    public static int place(BoryaEntity who) {
        int[] own = Excess.own(who);
        int n = 0;
        for (int i = 0; i < 27; ++i) {
            if (who.bag().getStack(i).getCount() <= own[i]) continue;
            ++n;
        }
        return n;
    }

    public static boolean packed(BoryaEntity who) {
        for (int i = 0; i < net.donila.friend.skills.BoryaSkills.bagSlots(); ++i) {
            if (!who.bag().getStack(i).isEmpty()) continue;
            return false;
        }
        return true;
    }

    static int tier(ItemStack s) {
        if (s.getItem().isFood() || Valuables.mark(s) != null || s.getItem().isIn(ItemTags.BEDS)) {
            return -1;
        }
        if (s.getItem() == Items.GRAVEL || s.getItem() == Items.SAND || s.getItem() == Items.RED_SAND || s.getItem() == Items.FLINT || s.getItem().isIn(ItemTags.SAPLINGS) || s.getItem() == Items.STICK || (s.getItem() == Items.BEETROOT_SEEDS || s.getItem() == Items.PUMPKIN_SEEDS || s.getItem() == Items.MELON_SEEDS || s.getItem() == Items.POTATO || s.getItem() == Items.CARROT) || s.getItem() == Items.WHEAT_SEEDS || BoryaSack.block(s) || s.getItem() == Items.ANDESITE || s.getItem() == Items.DIORITE || s.getItem() == Items.GRANITE || s.getItem() == Items.NETHERRACK || s.getItem() == Items.DEAD_BUSH || s.getItem() == Items.GRASS || s.getItem() == Items.FERN || s.getItem() == Items.CLAY_BALL || s.getItem() == Items.STONE) {
            return 0;
        }
        if (s.getItem() == Items.LEATHER || s.getItem() == Items.FEATHER || s.getItem().isIn(ItemTags.WOOL)) {
            return 1;
        }
        if (s.getItem() instanceof ArmorItem || BoryaSack.own2(s) >= 0 || s.getItem() instanceof ShovelItem) {
            return 2;
        }
        return 3;
    }

    public static ItemStack tossed(BoryaEntity who) {
        Inventory sack = who.bag();
        int[] own = Excess.own(who);
        int best = -1;
        int tierBest = Integer.MAX_VALUE;
        for (int i = 0; i < 27; ++i) {
            int with;
            ItemStack s = sack.getStack(i);
            if (s.isEmpty() || own[i] > 0 || (with = Excess.tier(s)) == -1 || with >= tierBest && (with != tierBest || s.getCount() >= sack.getStack(best).getCount())) continue;
            best = i;
            tierBest = with;
        }
        if (best < 0) {
            return ItemStack.EMPTY;
        }
        ItemStack what = sack.getStack(best).copy();
        sack.setStack(best, ItemStack.EMPTY);
        sack.markDirty();
        Vec3d gaze = who.getRotationVector();
        Vec3d aside = new Vec3d(-gaze.z, 0.0, gaze.x);
        Vec3d whereTo = aside.lengthSquared() < 1.0E-4 ? who.getPos().add(1.3, 0.0, 0.0) : who.getPos().add(aside.normalize().multiply(1.3));
        Toss.underFeet((LivingEntity)who, what, whereTo);
        return what;
    }

    public static BlockPos chest(BoryaEntity who, ServerWorld world3, double far) {
        return chest(who, world3, far, pos -> true);
    }

    static BlockPos chest(BoryaEntity who, ServerWorld world3, double far, java.util.function.Predicate<BlockPos> candidate) {
        HomeMemory.Home home = who.home().home();
        if (home == null || Math.hypot(who.getX() - home.x(), who.getZ() - home.z()) > far + 24.0) {
            return null;
        }
        List<ItemStack> excess = Excess.excess(who);
        if (excess.isEmpty()) {
            return null;
        }
        int cx = MathHelper.floor((double)home.x());
        int cz = MathHelper.floor((double)home.z());
        BlockPos best2 = null;
        double nearest = far * far;
        for (BlockPos p : BlockPos.iterate((int)(cx - 24), (int)(home.lower() - 1), (int)(cz - 24), (int)(cx + 24), (int)(home.top() + 1), (int)(cz + 24))) {
            if (!candidate.test(p)) continue;
            Inventory boxN;
            double d;
            if (!world3.canSetBlock(p) || !(world3.getBlockState(p).getBlock() instanceof ChestBlock) || Box.trapped((World)world3, p) || !BoryaBed.inHome(home, p) || (d = who.squaredDistanceTo(Vec3d.ofCenter((Vec3i)p))) > nearest || (boxN = Box.at((World)world3, p)) == null || !Excess.placeExists(boxN, excess)) continue;
            best2 = p.toImmutable();
            nearest = d;
        }
        return best2;
    }

    static List<ItemStack> excess(BoryaEntity who) {
        Inventory sack = who.bag();
        int[] own = Excess.own(who);
        ArrayList<ItemStack> all = new ArrayList<ItemStack>();
        boolean overflow = ((BoryaSack) who.bag()).hasOverflow();
        int slots = net.donila.friend.skills.BoryaSkills.bagSlots();
        for (int i = overflow ? slots : 0; i < (overflow ? 27 : slots); ++i) {
            ItemStack s = sack.getStack(i);
            if (s.getCount() <= (overflow ? 0 : own[i])) continue;
            all.add(net.donila.friend.shim.Stacks.copyWithCount(s, s.getCount() - (overflow ? 0 : own[i])));
        }
        return all;
    }

    static boolean placeExists(Inventory boxN, List<ItemStack> what) {
        for (int i = 0; i < boxN.size(); ++i) {
            ItemStack there2 = boxN.getStack(i);
            for (ItemStack s : what) {
                if (!(there2.isEmpty() ? boxN.isValid(i, s) : ItemStack.areEqual((ItemStack)there2, (ItemStack)s) && there2.getCount() < there2.getMaxCount() && boxN.isValid(i, s))) continue;
                return true;
            }
        }
        return false;
    }

    public static int placed2(BoryaEntity who, Inventory boxN) {
        Inventory sack = who.bag();
        int[] own = Excess.own(who);
        int placed = 0;
        boolean overflow = ((BoryaSack) who.bag()).hasOverflow();
        int slots = net.donila.friend.skills.BoryaSkills.bagSlots();
        for (int i = overflow ? slots : 0; i < (overflow ? 27 : slots); ++i) {
            ItemStack parts2;
            int lay;
            ItemStack s = sack.getStack(i);
            int excess = s.getCount() - (overflow ? 0 : own[i]);
            if (excess <= 0 || (lay = excess - Excess.inBoxN(boxN, parts2 = Stacks.copyWithCount(s, excess)).getCount()) <= 0) continue;
            s.decrement(lay);
            placed += lay;
            if (!s.isEmpty()) continue;
            sack.setStack(i, ItemStack.EMPTY);
        }
        sack.markDirty();
        boxN.markDirty();
        return placed;
    }

    static ItemStack inBoxN(Inventory boxN, ItemStack s) {
        int i;
        for (i = 0; i < boxN.size() && !s.isEmpty(); ++i) {
            ItemStack there2 = boxN.getStack(i);
            if (there2.isEmpty() || !ItemStack.areEqual((ItemStack)there2, (ItemStack)s) || there2.getCount() >= there2.getMaxCount() || !boxN.isValid(i, s)) continue;
            int n = Math.min(there2.getMaxCount() - there2.getCount(), s.getCount());
            there2.increment(n);
            s.decrement(n);
        }
        for (i = 0; i < boxN.size() && !s.isEmpty(); ++i) {
            if (!boxN.getStack(i).isEmpty() || !boxN.isValid(i, s)) continue;
            int n = Math.min(s.getCount(), Math.min(s.getMaxCount(), boxN.getMaxCountPerStack()));
            boxN.setStack(i, Stacks.copyWithCount(s, n));
            s.decrement(n);
        }
        return s;
    }

    static boolean whole(ServerWorld world3, BlockPos p) {
        return p != null && world3.canSetBlock(p) && world3.getBlockState(p).getBlock() instanceof ChestBlock;
    }

    static boolean needDoes(BoryaEntity who, ItemEntity e) {
        ItemStack s = e.getStack();
        return s.getItem().isFood() || s.getItem().isIn(ItemTags.LOGS) || Underground.ore2(s) || ItemOwner.of(e) == who;
    }
}

