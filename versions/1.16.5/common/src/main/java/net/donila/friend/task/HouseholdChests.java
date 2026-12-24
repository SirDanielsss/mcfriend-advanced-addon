package net.donila.friend.task;

import java.util.List;
import java.util.function.Predicate;
import net.donila.friend.box.Box;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.shim.Stacks;
import net.minecraft.block.BarrelBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

/** Общие проверки, работа с мешком и добор расходников из сундуков для хозяйства (1.16.5). */
final class HouseholdChests {
    static final int SLOT_SACK = 27;

    private HouseholdChests() {
    }

    static boolean mayWork(BoryaEntity who) {
        return who.isAlive()
            && !who.perished()
            && !who.inFaint()
            && !who.isSleeping()
            && !who.isTouchingWater()
            && !who.ordered()
            && !who.fightHimNow()
            && !who.runsAwayNow()
            && !Tiredness.rested(who);
    }

    static PlayerEntity playerNearby(BoryaEntity who, double far) {
        return who.getEntityWorld().getClosestPlayer(
            who.getX(),
            who.getY(),
            who.getZ(),
            far,
            who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2) && who2.isAlive()
        );
    }

    static BlockPos center(BoryaEntity who) {
        PlayerEntity nearby = playerNearby(who, 24.0);
        if (nearby != null) {
            return nearby.getBlockPos();
        }
        HomeMemory.Home home = who.home().home();
        if (home != null && who.byHome()) {
            return new BlockPos(home.x(), (double)Math.round(who.getY()), home.z());
        }
        return null;
    }

    static boolean existsInSack(BoryaEntity who, Predicate<ItemStack> filter) {
        return foundSlotInSack(who.bag(), filter, true) >= 0;
    }

    static int howManyInSack(BoryaEntity who, Predicate<ItemStack> filter) {
        Inventory bag = who.bag();
        int all2 = 0;
        for (int i = 0; i < bag.size(); i++) {
            ItemStack s = bag.getStack(i);
            if (!s.isEmpty() && filter.test(s)) {
                all2 += s.getCount();
            }
        }
        return all2;
    }

    static ItemStack firstInSack(BoryaEntity who, Predicate<ItemStack> filter) {
        int slot = foundSlotInSack(who.bag(), filter, true);
        return slot >= 0 ? who.bag().getStack(slot) : ItemStack.EMPTY;
    }

    static boolean spendConsumable(BoryaEntity who, Predicate<ItemStack> filter, int howMany) {
        Inventory bag = who.bag();
        int remained = howMany;
        for (int i = 0; i < SLOT_SACK && i < bag.size() && remained > 0; i++) {
            ItemStack s = bag.getStack(i);
            if (!s.isEmpty() && filter.test(s)) {
                int take2 = Math.min(s.getCount(), remained);
                s.decrement(take2);
                if (s.isEmpty()) {
                    bag.setStack(i, ItemStack.EMPTY);
                } else {
                    bag.setStack(i, s);
                }
                remained -= take2;
            }
        }
        if (remained < howMany) {
            bag.markDirty();
        }
        return remained == 0;
    }

    static void wearTool(BoryaEntity who, Predicate<ItemStack> filter) {
        Inventory bag = who.bag();
        int slot = foundSlotInSack(bag, filter, true);
        if (slot < 0) {
            return;
        }
        ItemStack stack = bag.getStack(slot);
        stack.damage(1, who, e -> {});
        if (stack.isEmpty()) {
            bag.setStack(slot, ItemStack.EMPTY);
        }
        bag.markDirty();
    }

    static BlockPos foundChest(BoryaEntity who, ServerWorld world3, Predicate<ItemStack> filter) {
        HomeMemory.Home home = who.home().home();
        BlockPos center = home != null ? new BlockPos(home.x(), who.getY(), home.z()) : who.getBlockPos();
        int radius = home != null ? 24 : 16;
        int minY = home != null ? home.lower() - 1 : MathHelper.floor(who.getY()) - 4;
        int maxY = home != null ? home.top() + 1 : MathHelper.floor(who.getY()) + 4;

        BlockPos best2 = null;
        double nearest = 32.0 * 32.0;
        for (BlockPos p : BlockPos.iterate(
            center.getX() - radius, minY, center.getZ() - radius,
            center.getX() + radius, maxY, center.getZ() + radius
        )) {
            if (!world3.isChunkLoaded(p)) {
                continue;
            }
            BlockState st = world3.getBlockState(p);
            if (!(st.getBlock() instanceof ChestBlock) && !(st.getBlock() instanceof BarrelBlock)) {
                continue;
            }
            if (Box.trapped((World)world3, p) || (home != null && !BoryaBed.inHome(home, p))) {
                continue;
            }
            double d = who.getPos().squaredDistanceTo(Vec3d.ofCenter((Vec3i)p));
            if (d < nearest) {
                Inventory boxN = Box.at((World)world3, p);
                if (boxN != null && Box.has(boxN, filter)) {
                    best2 = p.toImmutable();
                    nearest = d;
                }
            }
        }
        return best2;
    }

    static int takeFromBoxN(BoryaEntity who, Inventory boxN, Predicate<ItemStack> filter, int max) {
        return Box.move(boxN, who.bag(), filter, max);
    }

    static void placedDrop(BoryaEntity who, List<ItemStack> loot) {
        for (ItemStack s : loot) {
            placedThing(who, s);
        }
    }

    static void placedThing(BoryaEntity who, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        ItemStack remainder = stack.copy();
        Inventory bag = who.bag();
        for (int i = 0; i < SLOT_SACK && i < bag.size() && !remainder.isEmpty(); i++) {
            ItemStack there2 = bag.getStack(i);
            if (!there2.isEmpty() && ItemStack.areEqual(there2, remainder) && there2.getCount() < there2.getMaxCount()) {
                int n = Math.min(there2.getMaxCount() - there2.getCount(), remainder.getCount());
                there2.increment(n);
                remainder.decrement(n);
            }
        }
        for (int i = 0; i < SLOT_SACK && i < bag.size() && !remainder.isEmpty(); i++) {
            if (bag.getStack(i).isEmpty()) {
                int n = Math.min(remainder.getCount(), Math.min(remainder.getMaxCount(), bag.getMaxCountPerStack()));
                bag.setStack(i, Stacks.copyWithCount(remainder, n));
                remainder.decrement(n);
            }
        }
        bag.markDirty();
        if (!remainder.isEmpty()) {
            Toss.underFeet(who, remainder, who.getPos());
        }
    }

    private static int foundSlotInSack(Inventory bag, Predicate<ItemStack> filter, boolean includingSlotsTool) {
        int bound = includingSlotsTool ? bag.size() : Math.min(SLOT_SACK, bag.size());
        for (int i = 0; i < bound; i++) {
            ItemStack s = bag.getStack(i);
            if (!s.isEmpty() && filter.test(s)) {
                return i;
            }
        }
        return -1;
    }
}
