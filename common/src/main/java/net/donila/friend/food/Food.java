package net.donila.friend.food;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class Food {
    public static final double SCALE = 2.0;

    private Food() {
    }

    public static boolean edible(ItemStack stack) {
        return !stack.isEmpty() && !brew(stack) && stack.has(DataComponents.FOOD);
    }

    public static boolean brew(ItemStack stack) {
        return stack.is(Items.POTION)
            || stack.is(Items.SPLASH_POTION)
            || stack.is(Items.LINGERING_POTION)
            || stack.is(Items.OMINOUS_BOTTLE);
    }

    public static double restores(ItemStack stack) {
        FoodProperties food = (FoodProperties)stack.get(DataComponents.FOOD);
        return food == null ? 0.0 : food.nutrition() / 2.0;
    }

    public static ItemStack best(Container bag, double room) {
        ItemStack best = ItemStack.EMPTY;
        double most = 0.0;
        if (bag != null && !(room <= 0.0)) {
            for (int slot = 0; slot < bag.getContainerSize(); slot++) {
                ItemStack stack = bag.getItem(slot);
                if (edible(stack)) {
                    double gives = restores(stack);
                    if (gives <= room && gives > most) {
                        most = gives;
                        best = stack;
                    }
                }
            }

            return best;
        } else {
            return best;
        }
    }

    public static ItemStack modest(Container bag, double room) {
        ItemStack best = ItemStack.EMPTY;
        double least = Double.MAX_VALUE;
        if (bag != null && !(room <= 0.0)) {
            for (int slot = 0; slot < bag.getContainerSize(); slot++) {
                ItemStack stack = bag.getItem(slot);
                if (edible(stack)) {
                    double gives = restores(stack);
                    if (gives <= room && gives < least) {
                        least = gives;
                        best = stack;
                    }
                }
            }

            return best;
        } else {
            return best;
        }
    }

    public static ItemStack smallest(Container bag) {
        ItemStack best = ItemStack.EMPTY;
        double least = Double.MAX_VALUE;
        if (bag == null) {
            return best;
        }

        for (int slot = 0; slot < bag.getContainerSize(); slot++) {
            ItemStack stack = bag.getItem(slot);
            if (edible(stack)) {
                double gives = restores(stack);
                if (gives < least) {
                    least = gives;
                    best = stack;
                }
            }
        }

        return best;
    }

    public static int chewTicks(ItemStack stack) {
        FoodProperties food = (FoodProperties)stack.get(DataComponents.FOOD);
        return food == null ? 0 : Math.max(1, Math.round(food.eatSeconds() * 20.0F));
    }

    public static double eat(Container bag, ItemStack stack) {
        if (bag != null && edible(stack)) {
            double gives = restores(stack);
            stack.shrink(1);

            for (int slot = 0; slot < bag.getContainerSize(); slot++) {
                if (bag.getItem(slot) == stack && stack.isEmpty()) {
                    bag.setItem(slot, ItemStack.EMPTY);
                    break;
                }
            }

            bag.setChanged();
            return gives;
        } else {
            return 0.0;
        }
    }
}
