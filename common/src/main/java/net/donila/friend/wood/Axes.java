package net.donila.friend.wood;

import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.item.Enchantments;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.Blocks;

public final class Axes {
    private Axes() {
    }

    public static int tier(ItemStack than) {
        if (!(!than.isEmpty() && than.getItem() instanceof AxeItem && than.getItem() instanceof TieredItem t)) {
            return 0;
        } else if (t.getTier() == Tiers.WOOD) {
            return 1;
        } else if (t.getTier() == Tiers.STONE || t.getTier() == Tiers.GOLD) {
            return 2;
        } else if (t.getTier() == Tiers.IRON) {
            return 3;
        } else {
            return t.getTier() == Tiers.DIAMOND ? 4 : 5;
        }
    }

    public static int can() {
        return OpenSkills.tool();
    }

    public static boolean fit(ItemStack than) {
        int with = tier(than);
        return with > 0 && with <= can();
    }

    public static double speed(ItemStack axe) {
        double with = axe.getDestroySpeed(Blocks.OAK_LOG.defaultBlockState());
        return with > 1.0 ? with + Enchantments.efficiency(axe) : with;
    }

    public static int rank(ItemStack axe) {
        if (tier(axe) == 0) {
            return 0;
        }

        int fast = (int)Math.min(499L, Math.round(speed(axe) * 10.0));
        return (gold(axe) ? 1 : 500) + fast;
    }

    private static boolean gold(ItemStack axe) {
        return axe.getItem() instanceof TieredItem t && t.getTier() == Tiers.GOLD;
    }

    public static ItemStack best2(WalkerEntity who) {
        ItemStack best2 = fit(who.getMainHandItem()) ? who.getMainHandItem() : ItemStack.EMPTY;

        for (int i = 0; i < who.bag().getContainerSize(); i++) {
            ItemStack s = who.bag().getItem(i);
            if (fit(s) && rank(s) > rank(best2)) {
                best2 = s;
            }
        }

        return best2;
    }

    public static int tierBy(WalkerEntity who) {
        int with = fit(who.getMainHandItem()) ? tier(who.getMainHandItem()) : 0;

        for (int i = 0; i < who.bag().getContainerSize(); i++) {
            ItemStack s = who.bag().getItem(i);
            if (fit(s)) {
                with = Math.max(with, tier(s));
            }
        }

        return with;
    }

    public static int howMany(int tier, int choice) {
        if (tier < 4) {
            return tier >= 2 ? 32 : 16;
        }

        boolean may = choice == 16 || choice == 32 || choice == 64 || tier >= 5 && choice == 128;
        return may ? choice : 32;
    }
}
