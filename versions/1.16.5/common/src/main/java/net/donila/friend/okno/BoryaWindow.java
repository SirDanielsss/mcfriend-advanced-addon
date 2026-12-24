/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.okno;
import net.donila.friend.platform.Platform;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.BoryaSack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.Registry;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;

public final class BoryaWindow
extends ScreenHandler {
    public static final ScreenHandlerType<BoryaWindow> TYPE = net.donila.friend.platform.Platform.get().registry().screenHandler(McFriend.id("borya_window"), BoryaWindow::new);
    public static final int BORYA = 12;
    public static final int FIRST_ARMOR = 8;
    public static final EquipmentSlot[] ARMOR = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private final BoryaEntity whose;

    public BoryaWindow(int id, PlayerInventory your) {
        this(id, (Inventory)new BoryaSack(), new Armor(null), null);
    }

    public BoryaWindow(int id, PlayerInventory your, BoryaEntity borya) {
        this(id, borya.bag(), new Armor(borya), borya);
    }

    private BoryaWindow(int id, Inventory sack, Inventory armor, BoryaEntity borya) {
        super(TYPE, id);
        int i;
        this.whose = borya;
        for (i = 0; i < BoryaSack.IN_WINDOW.length; ++i) {
            this.addSlot(new Look(sack, BoryaSack.IN_WINDOW[i]));
        }
        for (i = 0; i < ARMOR.length; ++i) {
            this.addSlot(new Look(armor, i));
        }
    }

    public BoryaEntity whose() {
        return this.whose;
    }

    public ItemStack quickMove(PlayerEntity player, int slot) {
        return ItemStack.EMPTY;
    }

    public net.minecraft.item.ItemStack onSlotClick(int slotIndex, int button, SlotActionType actionType, PlayerEntity player) {
        return net.minecraft.item.ItemStack.EMPTY;
    }

    public boolean canUse(PlayerEntity player) {
        return this.whose == null || this.whose.isAlive() && !this.whose.removed;
    }

    public static final class Armor
    implements Inventory {
        private final BoryaEntity borya;
        private final DefaultedList<ItemStack> byClient = DefaultedList.ofSize((int)4, ItemStack.EMPTY);

        public Armor(BoryaEntity borya) {
            this.borya = borya;
        }

        public int size() {
            return 4;
        }

        public boolean isEmpty() {
            for (int i = 0; i < 4; ++i) {
                if (this.getStack(i).isEmpty()) continue;
                return false;
            }
            return true;
        }

        public ItemStack getStack(int slot) {
            return this.borya == null ? (ItemStack)this.byClient.get(slot) : this.borya.getEquippedStack(ARMOR[slot]);
        }

        public ItemStack removeStack(int slot, int amount) {
            ItemStack there2 = this.getStack(slot);
            if (there2.isEmpty() || amount <= 0) {
                return ItemStack.EMPTY;
            }
            ItemStack take = there2.split(amount);
            if (there2.isEmpty()) {
                this.setStack(slot, ItemStack.EMPTY);
            }
            return take;
        }

        public ItemStack removeStack(int slot) {
            ItemStack there2 = this.getStack(slot);
            this.setStack(slot, ItemStack.EMPTY);
            return there2;
        }

        public void setStack(int slot, ItemStack stack) {
            if (this.borya == null) {
                this.byClient.set(slot, stack);
            } else {
                this.borya.equipStack(ARMOR[slot], stack);
            }
        }

        public boolean isValid(int slot, ItemStack stack) {
            ItemStack thing2 = stack;
            return thing2.getItem() instanceof ArmorItem && ((ArmorItem)thing2.getItem()).getSlotType() == ARMOR[slot];
        }

        public int getMaxCountPerStack() {
            return 1;
        }

        public void markDirty() {
        }

        public boolean canPlayerUse(PlayerEntity player) {
            return true;
        }

        public void clear() {
            for (int i = 0; i < 4; ++i) {
                this.setStack(i, ItemStack.EMPTY);
            }
        }
    }

    private static final class Look
    extends Slot {
        Look(Inventory boxN, int place3) {
            super(boxN, place3, 0, 0);
        }

        public boolean canInsert(ItemStack stack) {
            return false;
        }

        public boolean canTakeItems(PlayerEntity playerEntity) {
            return false;
        }
    }
}

