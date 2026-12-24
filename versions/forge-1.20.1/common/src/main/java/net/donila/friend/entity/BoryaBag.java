package net.donila.friend.entity;

import net.donila.friend.talk.PlayerLanguage;
import net.donila.friend.platform.Platform;

import com.mojang.datafixers.util.Pair;
import net.donila.friend.McFriend;
import net.donila.friend.okno.BoryaWindow;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class BoryaBag extends AbstractContainerMenu {
    public static final MenuType<BoryaBag> TYPE = (MenuType<BoryaBag>)Platform.get().registry().register(
        BuiltInRegistries.MENU, McFriend.id("borya_bag"), new MenuType(BoryaBag::new, FeatureFlags.VANILLA_SET)
    );
    static final int SACK = 27;
    public static final int HAND = 27;
    public static final int ARMOR = 28;
    public static final int CELL_N = 32;
    public static final int BORYA = 42 + BoryaSack.STOCK.length;
    public static final int HAND_X = -30;
    public static final int HAND_Y = 18;
    public static final int ARMOR_Y = 48;
    public static final int ROW = 5;
    private final Container sack;
    private final BoryaEntity whose;
    private static final ResourceLocation[] STRENGTH_ARMOR = new ResourceLocation[]{
        InventoryMenu.EMPTY_ARMOR_SLOT_HELMET,
        InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE,
        InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS,
        InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS
    };

    public static void register() {
        Platform.get().events().attackEntity((player, world3, hand, who2, landed) -> {
            if (who2 instanceof BoryaEntity borya && may(player)) {
                if (!world3.isClientSide) {
                    opens2(player, borya);
                }

                return InteractionResult.SUCCESS;
            } else {
                return InteractionResult.PASS;
            }
        });
    }

    public static boolean may(Player player) {
        return player.isShiftKeyDown() && player.getAbilities().instabuild && !player.isSpectator();
    }

    public static void opens2(Player player, BoryaEntity borya) {
        player.openMenu(new SimpleMenuProvider((id, your, who2) -> new BoryaBag(id, your, borya), Component.translatable("mcfriend.bag.capacity", net.donila.friend.skills.BoryaSkills.bagSlots())));
    }

    public BoryaBag(int id, Inventory your) {
        this(id, your, new BoryaSack(), new SimpleContainer(1), new BoryaWindow.Armor(null), null);
    }

    public BoryaBag(int id, Inventory your, BoryaEntity borya) {
        this(id, your, borya.bag(), new BoryaBag.Hand(borya), new BoryaWindow.Armor(borya), borya);
    }

    private BoryaBag(int id, Inventory your, Container sack, Container hand, Container armor, BoryaEntity borya) {
        super(TYPE, id);
        this.sack = sack;
        this.whose = borya;
        sack.startOpen(your.player);

        for (int row = 0; row < 3; row++) {
            for (int i = 0; i < 9; i++) {
                int slot = i + row * 9;
                this.addSlot(new Slot(sack, slot, 8 + i * 18, 18 + row * 18) {
                    @Override public boolean mayPlace(ItemStack stack) {
                        return slot < (borya == null ? net.donila.friend.skills.HomeSkillNetwork.slots()
                            : net.donila.friend.skills.BoryaSkills.bagSlots());
                    }
                });
            }
        }

        this.addSlot(new Slot(hand, 0, -30, 18));

        for (int i = 0; i < 4; i++) {
            this.addSlot(new BoryaBag.OwnThing(armor, i, -30, 48 + i * 18, STRENGTH_ARMOR[i]));
        }

        for (int i = 0; i < BoryaSack.IN_WINDOW.length; i++) {
            this.addSlot(new BoryaBag.OwnThing(sack, BoryaSack.IN_WINDOW[i], 8 + i * 18, 72, BoryaSack.outline(BoryaSack.IN_WINDOW[i])));
        }

        this.addSlot(new BoryaBag.OwnThing(sack, 35, 8, 90, BoryaSack.outline(35)));
        this.addSlot(new BoryaBag.OwnThing(sack, 36, 26, 90, BoryaSack.outline(36)));

        for (int i = 0; i < BoryaSack.STOCK.length; i++) {
            this.addSlot(new BoryaBag.OwnThing(sack, BoryaSack.STOCK[i], 8 + (2 + i) * 18, 90, BoryaSack.outline(BoryaSack.STOCK[i])));
        }

        int down = 18;

        for (int row = 0; row < 3; row++) {
            for (int i = 0; i < 9; i++) {
                this.addSlot(new Slot(your, i + row * 9 + 9, 8 + i * 18, 103 + down + row * 18));
            }
        }

        for (int i = 0; i < 9; i++) {
            this.addSlot(new Slot(your, i, 8 + i * 18, 161 + down));
        }
    }

    public ItemStack quickMoveStack(Player player, int slot) {
        Slot slotx = (Slot)this.slots.get(slot);
        if (slotx != null && slotx.hasItem()) {
            ItemStack s = slotx.getItem();
            ItemStack was = s.copy();
            if (slot < BORYA) {
                if (!this.moveItemStackTo(s, BORYA, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(s, 0, net.donila.friend.skills.BoryaSkills.bagSlots(), false)) {
                return ItemStack.EMPTY;
            }

            if (s.isEmpty()) {
                slotx.setByPlayer(ItemStack.EMPTY);
            } else {
                slotx.setChanged();
            }

            return was;
        } else {
            return ItemStack.EMPTY;
        }
    }

    public boolean stillValid(Player player) {
        return this.whose == null || this.whose.isAlive() && player.distanceToSqr(this.whose) <= 64.0 && player.getAbilities().instabuild;
    }

    public void removed(Player player) {
        super.removed(player);
        this.sack.stopOpen(player);
    }

    private static final class Hand implements Container {
        private final BoryaEntity borya;

        Hand(BoryaEntity borya) {
            this.borya = borya;
        }

        public int getContainerSize() {
            return 1;
        }

        public boolean isEmpty() {
            return this.borya.getMainHandItem().isEmpty();
        }

        public ItemStack getItem(int slot) {
            return this.borya.getMainHandItem();
        }

        public ItemStack removeItem(int slot, int amount) {
            ItemStack inHand = this.borya.getMainHandItem();
            if (!inHand.isEmpty() && amount > 0) {
                ItemStack take = inHand.split(amount);
                if (inHand.isEmpty()) {
                    this.borya.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                }

                return take;
            } else {
                return ItemStack.EMPTY;
            }
        }

        public ItemStack removeItemNoUpdate(int slot) {
            ItemStack inHand = this.borya.getMainHandItem();
            this.borya.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            return inHand;
        }

        public void setItem(int slot, ItemStack stack) {
            this.borya.setItemInHand(InteractionHand.MAIN_HAND, stack);
            this.borya.setDropChance(EquipmentSlot.MAINHAND, 2.0F);
        }

        public void setChanged() {
        }

        public boolean stillValid(Player player) {
            return true;
        }

        public void clearContent() {
            this.borya.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        }
    }

    private static final class OwnThing extends Slot {
        private final ResourceLocation outline;

        OwnThing(Container boxN, int place3, int x, int y, ResourceLocation outline) {
            super(boxN, place3, x, y);
            this.outline = outline;
        }

        public boolean mayPlace(ItemStack stack) {
            return this.container.canPlaceItem(this.getContainerSlot(), stack);
        }

        public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
            return this.outline == null ? null : Pair.of(InventoryMenu.BLOCK_ATLAS, this.outline);
        }
    }
}
