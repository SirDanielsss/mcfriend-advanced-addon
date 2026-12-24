package net.donila.friend.forge;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.BoryaSkills;
import net.donila.friend.task.TaczCombat;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;

public final class TaczBoryaAmmoSlots implements IItemHandler {
    private final BoryaEntity borya;

    public TaczBoryaAmmoSlots(BoryaEntity borya) {
        this.borya = borya;
    }

    @Override
    public int getSlots() {
        return BoryaSkills.bagSlots();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        if (slot < 0 || slot >= getSlots() || !TaczCombat.exposesAmmo(borya)) return ItemStack.EMPTY;
        ItemStack stack = borya.bag().getItem(slot);
        return TaczCombat.compatibleAmmo(borya, stack) ? stack : ItemStack.EMPTY;
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return stack;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        ItemStack stack = getStackInSlot(slot);
        if (amount <= 0 || stack.isEmpty()) return ItemStack.EMPTY;
        int taken = Math.min(amount, stack.getCount());
        if (!simulate) return borya.bag().removeItem(slot, taken);
        return stack.copyWithCount(taken);
    }

    @Override
    public int getSlotLimit(int slot) {
        return 64;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return false;
    }
}
