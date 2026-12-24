package net.donila.friend.task;

import java.util.List;
import java.util.function.Predicate;
import net.donila.friend.box.Box;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Tiredness;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Общие проверки, работа с мешком и добор расходников из сундуков для хозяйства. */
final class HouseholdChests {
    static final int SLOT_SACK = 27;

    private HouseholdChests() {
    }

    static boolean mayWork(BoryaEntity who) {
        return who.isAlive()
            && !who.perished()
            && !who.inFaint()
            && !who.isSleeping()
            && !who.isInWater()
            && !who.ordered()
            && !who.fightHimNow()
            && !who.runsAwayNow()
            && !Tiredness.rested(who);
    }

    static Player playerNearby(BoryaEntity who, double far) {
        return who.level().getNearestPlayer(
            who.getX(),
            who.getY(),
            who.getZ(),
            far,
            who2 -> EntitySelector.NO_SPECTATORS.test(who2) && who2.isAlive()
        );
    }

    static BlockPos center(BoryaEntity who) {
        Player nearby = playerNearby(who, 24.0);
        if (nearby != null) {
            return nearby.blockPosition();
        }
        HomeMemory.Home home = who.home().home();
        if (home != null && who.byHome()) {
            return BlockPos.containing(home.x(), Math.round(who.getY()), home.z());
        }
        return null;
    }

    static boolean existsInSack(BoryaEntity who, Predicate<ItemStack> filter) {
        return foundSlotInSack(who.bag(), filter, true) >= 0;
    }

    static int howManyInSack(BoryaEntity who, Predicate<ItemStack> filter) {
        Container bag = who.bag();
        int all2 = 0;
        for (int i = 0; i < bag.getContainerSize(); i++) {
            ItemStack s = bag.getItem(i);
            if (!s.isEmpty() && filter.test(s)) {
                all2 += s.getCount();
            }
        }
        return all2;
    }

    static ItemStack firstInSack(BoryaEntity who, Predicate<ItemStack> filter) {
        int slot = foundSlotInSack(who.bag(), filter, true);
        return slot >= 0 ? who.bag().getItem(slot) : ItemStack.EMPTY;
    }

    static boolean spendConsumable(BoryaEntity who, Predicate<ItemStack> filter, int howMany) {
        Container bag = who.bag();
        int remained = howMany;
        for (int i = 0; i < SLOT_SACK && i < bag.getContainerSize() && remained > 0; i++) {
            ItemStack s = bag.getItem(i);
            if (!s.isEmpty() && filter.test(s)) {
                int take2 = Math.min(s.getCount(), remained);
                s.shrink(take2);
                if (s.isEmpty()) {
                    bag.setItem(i, ItemStack.EMPTY);
                } else {
                    bag.setItem(i, s);
                }
                remained -= take2;
            }
        }
        if (remained < howMany) {
            bag.setChanged();
        }
        return remained == 0;
    }

    static void wearTool(BoryaEntity who, Predicate<ItemStack> filter) {
        Container bag = who.bag();
        int slot = foundSlotInSack(bag, filter, true);
        if (slot < 0) {
            return;
        }
        ItemStack stack = bag.getItem(slot);
        stack.hurtAndBreak(1, who, EquipmentSlot.MAINHAND);
        if (stack.isEmpty()) {
            bag.setItem(slot, ItemStack.EMPTY);
        }
        bag.setChanged();
    }

    static BlockPos foundChest(BoryaEntity who, ServerLevel world3, Predicate<ItemStack> filter) {
        HomeMemory.Home home = who.home().home();
        BlockPos center = home != null ? BlockPos.containing(home.x(), who.getY(), home.z()) : who.blockPosition();
        int radius = home != null ? 24 : 16;
        int minY = home != null ? home.lower() - 1 : Mth.floor(who.getY()) - 4;
        int maxY = home != null ? home.top() + 1 : Mth.floor(who.getY()) + 4;

        BlockPos best2 = null;
        double nearest = 32.0 * 32.0;
        for (BlockPos p : BlockPos.betweenClosed(
            center.getX() - radius, minY, center.getZ() - radius,
            center.getX() + radius, maxY, center.getZ() + radius
        )) {
            if (!world3.isLoaded(p)) {
                continue;
            }
            BlockState st = world3.getBlockState(p);
            if (!(st.getBlock() instanceof ChestBlock) && !(st.getBlock() instanceof BarrelBlock)) {
                continue;
            }
            if (Box.trapped(world3, p) || (home != null && !BoryaBed.inHome(home, p))) {
                continue;
            }
            double d = who.distanceToSqr(Vec3.atCenterOf(p));
            if (d < nearest) {
                Container boxN = Box.at(world3, p);
                if (boxN != null && Box.has(boxN, filter)) {
                    best2 = p.immutable();
                    nearest = d;
                }
            }
        }
        return best2;
    }

    static int takeFromBoxN(BoryaEntity who, Container boxN, Predicate<ItemStack> filter, int max) {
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
        if (who.bag() instanceof SimpleContainer sc) {
            remainder = sc.addItem(remainder);
        } else {
            Container bag = who.bag();
            for (int i = 0; i < SLOT_SACK && i < bag.getContainerSize() && !remainder.isEmpty(); i++) {
                ItemStack there2 = bag.getItem(i);
                if (there2.isEmpty()) {
                    bag.setItem(i, remainder.copy());
                    remainder = ItemStack.EMPTY;
                } else if (ItemStack.isSameItemSameComponents(there2, remainder) && there2.getCount() < there2.getMaxStackSize()) {
                    int n = Math.min(there2.getMaxStackSize() - there2.getCount(), remainder.getCount());
                    there2.grow(n);
                    remainder.shrink(n);
                }
            }
            bag.setChanged();
        }
        if (!remainder.isEmpty()) {
            Toss.underFeet(who, remainder, who.position());
        }
    }

    private static int foundSlotInSack(Container bag, Predicate<ItemStack> filter, boolean includingSlotsTool) {
        int bound = includingSlotsTool ? bag.getContainerSize() : Math.min(SLOT_SACK, bag.getContainerSize());
        for (int i = 0; i < bound; i++) {
            ItemStack s = bag.getItem(i);
            if (!s.isEmpty() && filter.test(s)) {
                return i;
            }
        }
        return -1;
    }
}
