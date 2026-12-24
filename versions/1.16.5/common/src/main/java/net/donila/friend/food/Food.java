/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.food;

import net.minecraft.item.FoodComponent;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public final class Food {
    public static final double SCALE = 2.0;

    private Food() {
    }

    public static boolean edible(ItemStack stack) {
        return !stack.isEmpty() && !brew(stack) && stack.getItem().getFoodComponent() != null;
    }

    public static boolean brew(ItemStack stack) {
        return stack.getItem() == Items.POTION
            || stack.getItem() == Items.SPLASH_POTION
            || stack.getItem() == Items.LINGERING_POTION;
    }

    public static double restores(ItemStack stack) {
        FoodComponent food = stack.getItem().getFoodComponent();
        return food == null ? 0.0 : (double)food.getHunger() / 2.0;
    }

    public static ItemStack best(Inventory bag, double room) {
        ItemStack best = ItemStack.EMPTY;
        double most = 0.0;
        if (bag == null || room <= 0.0) {
            return best;
        }
        for (int slot = 0; slot < bag.size(); ++slot) {
            double gives;
            ItemStack stack = bag.getStack(slot);
            if (!Food.edible(stack) || !((gives = Food.restores(stack)) <= room) || !(gives > most)) continue;
            most = gives;
            best = stack;
        }
        return best;
    }

    public static ItemStack modest(Inventory bag, double room) {
        ItemStack best = ItemStack.EMPTY;
        double least = Double.MAX_VALUE;
        if (bag == null || room <= 0.0) {
            return best;
        }
        for (int slot = 0; slot < bag.size(); ++slot) {
            double gives;
            ItemStack stack = bag.getStack(slot);
            if (!Food.edible(stack) || !((gives = Food.restores(stack)) <= room) || !(gives < least)) continue;
            least = gives;
            best = stack;
        }
        return best;
    }

    public static ItemStack smallest(Inventory bag) {
        ItemStack best = ItemStack.EMPTY;
        double least = Double.MAX_VALUE;
        if (bag == null) {
            return best;
        }
        for (int slot = 0; slot < bag.size(); ++slot) {
            double gives;
            ItemStack stack = bag.getStack(slot);
            if (!Food.edible(stack) || !((gives = Food.restores(stack)) < least)) continue;
            least = gives;
            best = stack;
        }
        return best;
    }

    public static int chewTicks(ItemStack stack) {
        FoodComponent food = stack.getItem().getFoodComponent();
        if (food == null) {
            return 0;
        }
        // 1.16.5: у FoodComponent нет eatSeconds(); стандартное время еды — 32 тика.
        return 32;
    }

    public static double eat(Inventory bag, ItemStack stack) {
        if (bag == null || !Food.edible(stack)) {
            return 0.0;
        }
        double gives = Food.restores(stack);
        stack.decrement(1);
        for (int slot = 0; slot < bag.size(); ++slot) {
            if (bag.getStack(slot) != stack || !stack.isEmpty()) continue;
            bag.setStack(slot, ItemStack.EMPTY);
            break;
        }
        bag.markDirty();
        return gives;
    }
}

