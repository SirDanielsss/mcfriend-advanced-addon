package net.donila.friend.item;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

public final class Enchantments {
    private Enchantments() {
    }

    public static int levelN(ItemStack thing2, Enchantment enchant) {
        return EnchantmentHelper.getItemEnchantmentLevel(enchant, thing2);
    }

    public static double efficiency(ItemStack thing2) {
        int by = levelN(thing2, net.minecraft.world.item.enchantment.Enchantments.BLOCK_EFFICIENCY);
        return by > 0 ? by * by + 1.0 : 0.0;
    }
}
