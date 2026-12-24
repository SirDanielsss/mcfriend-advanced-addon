package net.donila.friend.shim;
import net.donila.friend.shim.Stacks;

import net.minecraft.item.ItemStack;

/** 1.16.5 helpers for 1.20.5+ ItemStack API shapes. */
public final class Stacks {
    private Stacks() {
    }

    /** 1.20.5 Stacks.copyWithCount(ItemStack, int): copy then set count. */
    public static ItemStack copyWithCount(ItemStack stack, int count) {
        ItemStack copy = stack.copy();
        copy.setCount(count);
        return copy;
    }
}