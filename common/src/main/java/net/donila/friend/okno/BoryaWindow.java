package net.donila.friend.okno;


import net.donila.friend.platform.Platform;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.BoryaSack;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;

public final class BoryaWindow extends AbstractContainerMenu {
    public static final MenuType<BoryaWindow> TYPE = (MenuType<BoryaWindow>)Platform.get().registry().register(
        BuiltInRegistries.MENU, McFriend.id("borya_window"), new MenuType(BoryaWindow::new, FeatureFlags.VANILLA_SET)
    );
    public static final int BORYA = 12;
    public static final int BAG = 12;
    public static final int FIRST_ARMOR = 8;
    public static final EquipmentSlot[] ARMOR = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private final BoryaEntity whose;
    public final WorldAroundBorya.Sent world3 = new WorldAroundBorya.Sent();

    public BoryaWindow(int id, Inventory your) {
        this(id, new BoryaSack(), new BoryaWindow.Armor(null), null);
    }

    public BoryaWindow(int id, Inventory your, BoryaEntity borya) {
        this(id, borya.bag(), new BoryaWindow.Armor(borya), borya);
    }

    private BoryaWindow(int id, Container sack, Container armor, BoryaEntity borya) {
        super(TYPE, id);
        this.whose = borya;

        for (int i = 0; i < BoryaSack.IN_WINDOW.length; i++) {
            this.addSlot(new BoryaWindow.Look(sack, BoryaSack.IN_WINDOW[i]));
        }

        for (int i = 0; i < ARMOR.length; i++) {
            this.addSlot(new BoryaWindow.Look(armor, i));
        }

        for (int i = 0; i < BoryaSack.USUALLY2; i++) {
            this.addSlot(new BoryaWindow.Look(sack, i));
        }

        for (int i = 0; i < BoryaSack.BLOCK.length; i++) {
            this.addSlot(new BoryaWindow.Look(sack, BoryaSack.BLOCK[i]));
        }

        for (int i = 0; i < BoryaSack.STOCK.length; i++) {
            this.addSlot(new BoryaWindow.Look(sack, BoryaSack.STOCK[i]));
        }
    }

    public BoryaEntity whose() {
        return this.whose;
    }

    public ItemStack quickMoveStack(Player player, int slot) {
        return ItemStack.EMPTY;
    }

    public void clicked(int slotIndex, int button, ClickType actionType, Player player) {
    }

    public boolean stillValid(Player player) {
        return this.whose == null || this.whose.isAlive() && !this.whose.isRemoved();
    }

    public static final class Armor implements Container {
        private final BoryaEntity borya;
        private final NonNullList<ItemStack> byClient = NonNullList.withSize(4, ItemStack.EMPTY);

        public Armor(BoryaEntity borya) {
            this.borya = borya;
        }

        public int getContainerSize() {
            return 4;
        }

        public boolean isEmpty() {
            for (int i = 0; i < 4; i++) {
                if (!this.getItem(i).isEmpty()) {
                    return false;
                }
            }

            return true;
        }

        public ItemStack getItem(int slot) {
            return this.borya == null ? (ItemStack)this.byClient.get(slot) : this.borya.getItemBySlot(BoryaWindow.ARMOR[slot]);
        }

        public ItemStack removeItem(int slot, int amount) {
            ItemStack there2 = this.getItem(slot);
            if (!there2.isEmpty() && amount > 0) {
                ItemStack take = there2.split(amount);
                if (there2.isEmpty()) {
                    this.setItem(slot, ItemStack.EMPTY);
                }

                return take;
            } else {
                return ItemStack.EMPTY;
            }
        }

        public ItemStack removeItemNoUpdate(int slot) {
            ItemStack there2 = this.getItem(slot);
            this.setItem(slot, ItemStack.EMPTY);
            return there2;
        }

        public void setItem(int slot, ItemStack stack) {
            if (this.borya == null) {
                this.byClient.set(slot, stack);
            } else {
                this.borya.setItemSlot(BoryaWindow.ARMOR[slot], stack);
            }
        }

        public boolean canPlaceItem(int slot, ItemStack stack) {
            Equipable in = Equipable.get(stack);
            return in != null && in.getEquipmentSlot() == BoryaWindow.ARMOR[slot];
        }

        public int getMaxStackSize() {
            return 1;
        }

        public void setChanged() {
        }

        public boolean stillValid(Player player) {
            return true;
        }

        public void clearContent() {
            for (int i = 0; i < 4; i++) {
                this.setItem(i, ItemStack.EMPTY);
            }
        }
    }

    private static final class Look extends Slot {
        Look(Container boxN, int place3) {
            super(boxN, place3, 0, 0);
        }

        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        public boolean mayPickup(Player playerEntity) {
            return false;
        }
    }
}
