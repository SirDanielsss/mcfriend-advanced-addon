/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.nodes;
import net.donila.friend.food.Food;
import net.minecraft.entity.effect.StatusEffectInstance;
import com.mojang.datafixers.util.Pair;

import java.util.function.Predicate;
import net.minecraft.item.FoodComponent;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MiningToolItem;
import net.minecraft.item.ShearsItem;
import net.minecraft.item.SwordItem;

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
            case EXCESS -> stack -> !mine(stack);
            case FOOD -> stack -> Food.edible(stack);
            case ATE_FOOD -> stack -> Food.edible(stack) && !poisons(stack);
            case POISON -> Rules::poisons;
            case TOOL -> Rules::tool;
            case WHAT_SOME -> stack -> !stack.isEmpty();
            default -> throw new IllegalArgumentException("правила «" + name + "» мод не знает");
        };
    }

    private static boolean poisons(ItemStack stack) {
        FoodComponent food = stack.getItem().getFoodComponent();
        if (food == null) {
            return false;
        }
        for (Pair<StatusEffectInstance, Float> chance : food.getStatusEffects()) {
            if (chance.getFirst().getEffectType().isBeneficial()) continue;
            return true;
        }
        return false;
    }

    private static boolean tool(ItemStack stack) {
        return stack.getItem() instanceof MiningToolItem || stack.getItem() instanceof SwordItem || stack.getItem() instanceof ShearsItem;
    }

    private static boolean mine(ItemStack stack) {
        return Rules.tool(stack) || Food.edible(stack);
    }
}

