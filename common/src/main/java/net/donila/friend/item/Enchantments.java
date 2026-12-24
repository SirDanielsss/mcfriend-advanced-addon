package net.donila.friend.item;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

public final class Enchantments {
    private Enchantments() {
    }

    public static int levelN(ItemStack thing2, ResourceKey<Enchantment> enchant) {
        for (Entry<Holder<Enchantment>> ch : thing2.getEnchantments().entrySet()) {
            if (((Holder)ch.getKey()).is(enchant)) {
                return ch.getIntValue();
            }
        }

        return 0;
    }

    public static double efficiency(ItemStack thing2) {
        int by = levelN(thing2, net.minecraft.world.item.enchantment.Enchantments.EFFICIENCY);
        return by > 0 ? by * by + 1.0 : 0.0;
    }
}
