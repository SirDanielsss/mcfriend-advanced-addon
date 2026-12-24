package net.donila.friend.nodes;

import net.donila.friend.food.Food;
import java.util.function.Predicate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.FoodProperties.PossibleEffect;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.SwordItem;

final class Rules {
    static final String EXCESS = "лишнее";
    static final String FOOD = "еда";
    static final String ATE_FOOD = "съедобная еда";
    static final String POISON = "отрава";
    static final String TOOL = "инструмент";
    static final String WHAT_SOME = "что-нибудь";

    private Rules() {
    }

    static Predicate<ItemStack> of(String name) {
        return switch (name) {
            case "лишнее" -> stack -> !mine(stack);
            case "еда" -> stack -> Food.edible(stack);
            case "съедобная еда" -> stack -> Food.edible(stack) && !poisons(stack);
            case "отрава" -> Rules::poisons;
            case "инструмент" -> Rules::tool;
            case "что-нибудь" -> stack -> !stack.isEmpty();
            default -> throw new IllegalArgumentException("правила «" + name + "» мод не знает");
        };
    }

    private static boolean poisons(ItemStack stack) {
        FoodProperties food = (FoodProperties)stack.get(DataComponents.FOOD);
        if (food == null) {
            return false;
        }

        for (PossibleEffect chance : food.effects()) {
            if (!((MobEffect)chance.effect().getEffect().value()).isBeneficial()) {
                return true;
            }
        }

        return false;
    }

    private static boolean tool(ItemStack stack) {
        return stack.getItem() instanceof DiggerItem || stack.getItem() instanceof SwordItem || stack.getItem() instanceof ShearsItem;
    }

    private static boolean mine(ItemStack stack) {
        return tool(stack) || Food.edible(stack);
    }
}
