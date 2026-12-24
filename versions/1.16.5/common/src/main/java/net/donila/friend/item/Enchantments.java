/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.item;
import net.minecraft.enchantment.EnchantmentHelper;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;
import net.minecraft.util.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;

public final class Enchantments {
    private Enchantments() {
    }

    public static int levelN(ItemStack thing2, Enchantment enchant) {
        return EnchantmentHelper.getLevel(enchant, thing2);
    }

    public static double efficiency(ItemStack thing2) {
        int by = Enchantments.levelN(thing2, net.minecraft.enchantment.Enchantments.EFFICIENCY);
        return by > 0 ? (double)(by * by) + 1.0 : 0.0;
    }
}

