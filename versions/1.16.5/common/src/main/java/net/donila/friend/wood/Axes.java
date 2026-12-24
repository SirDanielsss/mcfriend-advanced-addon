/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.wood;

import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.item.Enchantments;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.block.Blocks;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ToolItem;
import net.minecraft.item.ToolMaterials;

public final class Axes {
    private Axes() {
    }

    public static int tier(ItemStack than) {
        Item item;
        if (than.isEmpty() || !(than.getItem() instanceof AxeItem) || !((item = than.getItem()) instanceof ToolItem)) {
            return 0;
        }
        ToolItem t = (ToolItem)item;
        if (t.getMaterial() == ToolMaterials.WOOD) {
            return 1;
        }
        if (t.getMaterial() == ToolMaterials.STONE || t.getMaterial() == ToolMaterials.GOLD) {
            return 2;
        }
        if (t.getMaterial() == ToolMaterials.IRON) {
            return 3;
        }
        if (t.getMaterial() == ToolMaterials.DIAMOND) {
            return 4;
        }
        return 5;
    }

    public static int can() {
        return OpenSkills.tool();
    }

    public static boolean fit(ItemStack than) {
        int with = Axes.tier(than);
        return with > 0 && with <= Axes.can();
    }

    public static double speed(ItemStack axe) {
        double with = axe.getMiningSpeedMultiplier(Blocks.OAK_LOG.getDefaultState());
        return with > 1.0 ? with + Enchantments.efficiency(axe) : with;
    }

    public static int rank(ItemStack axe) {
        if (Axes.tier(axe) == 0) {
            return 0;
        }
        int fast = (int)Math.min(499L, Math.round(Axes.speed(axe) * 10.0));
        return (Axes.gold(axe) ? 1 : 500) + fast;
    }

    private static boolean gold(ItemStack axe) {
        ToolItem t;
        Item item = axe.getItem();
        return item instanceof ToolItem && (t = (ToolItem)item).getMaterial() == ToolMaterials.GOLD;
    }

    public static ItemStack best2(WalkerEntity who) {
        ItemStack best2 = Axes.fit(who.getMainHandStack()) ? who.getMainHandStack() : ItemStack.EMPTY;
        for (int i = 0; i < who.bag().size(); ++i) {
            ItemStack s = who.bag().getStack(i);
            if (!Axes.fit(s) || Axes.rank(s) <= Axes.rank(best2)) continue;
            best2 = s;
        }
        return best2;
    }

    public static int tierBy(WalkerEntity who) {
        int with = Axes.fit(who.getMainHandStack()) ? Axes.tier(who.getMainHandStack()) : 0;
        for (int i = 0; i < who.bag().size(); ++i) {
            ItemStack s = who.bag().getStack(i);
            if (!Axes.fit(s)) continue;
            with = Math.max(with, Axes.tier(s));
        }
        return with;
    }

    public static int howMany(int tier, int choice) {
        if (tier >= 4) {
            boolean may = choice == 16 || choice == 32 || choice == 64 || tier >= 5 && choice == 128;
            return may ? choice : 32;
        }
        return tier >= 2 ? 32 : 16;
    }
}

