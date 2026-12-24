package net.donila.friend.neoforge;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.BoryaSkills;
import net.donila.friend.task.TaczCombat;
import net.minecraft.world.item.ItemStack;
import net.donila.friend.entity.ModEntities;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;

final class TaczBoryaAmmoSlots implements IItemHandler {
    private final BoryaEntity borya;

    private TaczBoryaAmmoSlots(BoryaEntity borya) {
        this.borya = borya;
    }

    static void register(RegisterCapabilitiesEvent event) {
        event.registerEntity(Capabilities.ItemHandler.ENTITY, ModEntities.BORYA,
            (borya, side) -> side == null && TaczCombat.exposesAmmo(borya) ? new TaczBoryaAmmoSlots(borya) : null);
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
