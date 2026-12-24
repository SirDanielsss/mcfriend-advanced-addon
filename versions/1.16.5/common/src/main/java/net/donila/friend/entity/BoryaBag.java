/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;
import net.donila.friend.platform.Platform;
import net.minecraft.text.LiteralText;

import com.mojang.datafixers.util.Pair;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.BoryaSack;
import net.donila.friend.okno.BoryaWindow;
import net.donila.friend.talk.PlayerLanguage;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.Registry;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;

public final class BoryaBag
extends ScreenHandler {
    public static final ScreenHandlerType<BoryaBag> TYPE = net.donila.friend.platform.Platform.get().registry().screenHandler(McFriend.id("borya_bag"), BoryaBag::new);
    static final int SACK = 27;
    public static final int HAND = 27;
    public static final int ARMOR = 28;
    public static final int CELL_N = 32;
    public static final int BORYA = 42 + BoryaSack.STOCK.length;
    public static final int HAND_X = -30;
    public static final int HAND_Y = 18;
    public static final int ARMOR_Y = 48;
    public static final int ROW = 5;
    private final Inventory sack;
    private final BoryaEntity whose;
    private static final Identifier[] STRENGTH_ARMOR = new Identifier[]{PlayerScreenHandler.EMPTY_HELMET_SLOT_TEXTURE, PlayerScreenHandler.EMPTY_CHESTPLATE_SLOT_TEXTURE, PlayerScreenHandler.EMPTY_LEGGINGS_SLOT_TEXTURE, PlayerScreenHandler.EMPTY_BOOTS_SLOT_TEXTURE};

    public static void register() {
        Platform.get().events().attackEntity((player, world3, hand, who2, landed) -> {
            BoryaEntity borya;
            block5: {
                block4: {
                    if (!(who2 instanceof BoryaEntity)) break block4;
                    borya = (BoryaEntity)who2;
                    if (BoryaBag.may(player)) break block5;
                }
                return ActionResult.PASS;
            }
            if (!world3.isClient) {
                BoryaBag.opens2(player, borya);
            }
            return ActionResult.SUCCESS;
        });
    }

    public static boolean may(PlayerEntity player) {
        return player.isSneaking() && player.abilities.creativeMode && !player.isSpectator();
    }

    public static void opens2(PlayerEntity player, BoryaEntity borya) {
        player.openHandledScreen((NamedScreenHandlerFactory)new SimpleNamedScreenHandlerFactory((id, your, who2) -> new BoryaBag(id, your, borya), (Text)new net.minecraft.text.TranslatableText("mcfriend.bag.capacity", net.donila.friend.skills.BoryaSkills.bagSlots())));
    }

    public BoryaBag(int id, PlayerInventory your) {
        this(id, your, (Inventory)new BoryaSack(), (Inventory)new SimpleInventory(1), new BoryaWindow.Armor(null), null);
    }

    public BoryaBag(int id, PlayerInventory your, BoryaEntity borya) {
        this(id, your, borya.bag(), new Hand(borya), new BoryaWindow.Armor(borya), borya);
    }

    private BoryaBag(int id, PlayerInventory your, Inventory sack, Inventory hand, Inventory armor, BoryaEntity borya) {
        super(TYPE, id);
        int i;
        int i2;
        this.sack = sack;
        this.whose = borya;
        sack.onOpen(your.player);
        for (int row = 0; row < 3; ++row) {
            for (i2 = 0; i2 < 9; ++i2) {
                int slot = i2 + row * 9;
                this.addSlot(new Slot(sack, slot, 8 + i2 * 18, 18 + row * 18) {
                    @Override public boolean canInsert(ItemStack stack) {
                        return slot < (borya == null ? net.donila.friend.skills.HomeSkillNetwork.slots()
                            : net.donila.friend.skills.BoryaSkills.bagSlots());
                    }
                });
            }
        }
        this.addSlot(new Slot(hand, 0, -30, 18));
        for (i = 0; i < 4; ++i) {
            this.addSlot(new OwnThing(armor, i, -30, 48 + i * 18, STRENGTH_ARMOR[i]));
        }
        for (i = 0; i < BoryaSack.IN_WINDOW.length; ++i) {
            this.addSlot(new OwnThing(sack, BoryaSack.IN_WINDOW[i], 8 + i * 18, 72, BoryaSack.outline(BoryaSack.IN_WINDOW[i])));
        }
        this.addSlot(new OwnThing(sack, 35, 8, 90, BoryaSack.outline(35)));
        this.addSlot(new OwnThing(sack, 36, 26, 90, BoryaSack.outline(36)));
        for (i = 0; i < BoryaSack.STOCK.length; ++i) {
            this.addSlot(new OwnThing(sack, BoryaSack.STOCK[i], 8 + (2 + i) * 18, 90, BoryaSack.outline(BoryaSack.STOCK[i])));
        }
        int down = 18;
        for (int row = 0; row < 3; ++row) {
            for (int i3 = 0; i3 < 9; ++i3) {
                this.addSlot(new Slot((Inventory)your, i3 + row * 9 + 9, 8 + i3 * 18, 103 + down + row * 18));
            }
        }
        for (i2 = 0; i2 < 9; ++i2) {
            this.addSlot(new Slot((Inventory)your, i2, 8 + i2 * 18, 161 + down));
        }
    }

    public ItemStack quickMove(PlayerEntity player, int slot) {
        Slot slot2 = (Slot)this.slots.get(slot);
        if (slot2 == null || !slot2.hasStack()) {
            return ItemStack.EMPTY;
        }
        ItemStack s = slot2.getStack();
        ItemStack was = s.copy();
        if (slot < BORYA ? !this.insertItem(s, BORYA, this.slots.size(), true) : !this.insertItem(s, 0, net.donila.friend.skills.BoryaSkills.bagSlots(), false)) {
            return ItemStack.EMPTY;
        }
        if (s.isEmpty()) {
            slot2.setStack(ItemStack.EMPTY);
        } else {
            slot2.markDirty();
        }
        return was;
    }

    public boolean canUse(PlayerEntity player) {
        return this.whose == null || this.whose.isAlive() && player.squaredDistanceTo((Entity)this.whose) <= 64.0 && player.abilities.creativeMode;
    }

    public void close(PlayerEntity player) {
        super.close(player);
        this.sack.onClose(player);
    }

    private static final class Hand
    implements Inventory {
        private final BoryaEntity borya;

        Hand(BoryaEntity borya) {
            this.borya = borya;
        }

        public int size() {
            return 1;
        }

        public boolean isEmpty() {
            return this.borya.getMainHandStack().isEmpty();
        }

        public ItemStack getStack(int slot) {
            return this.borya.getMainHandStack();
        }

        public ItemStack removeStack(int slot, int amount) {
            ItemStack inHand = this.borya.getMainHandStack();
            if (inHand.isEmpty() || amount <= 0) {
                return ItemStack.EMPTY;
            }
            ItemStack take = inHand.split(amount);
            if (inHand.isEmpty()) {
                this.borya.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, ItemStack.EMPTY);
            }
            return take;
        }

        public ItemStack removeStack(int slot) {
            ItemStack inHand = this.borya.getMainHandStack();
            this.borya.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, ItemStack.EMPTY);
            return inHand;
        }

        public void setStack(int slot, ItemStack stack) {
            this.borya.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, stack);
            this.borya.setEquipmentDropChance(EquipmentSlot.MAINHAND, 2.0f);
        }

        public void markDirty() {
        }

        public boolean canPlayerUse(PlayerEntity player) {
            return true;
        }

        public void clear() {
            this.borya.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, ItemStack.EMPTY);
        }
    }

    private static final class OwnThing
    extends Slot {
        private final Identifier outline;

        OwnThing(Inventory boxN, int place3, int x, int y, Identifier outline) {
            super(boxN, place3, x, y);
            this.outline = outline;
        }

        public boolean canInsert(ItemStack stack) {
            return this.inventory.isValid(this.id, stack);
        }

        public Pair<Identifier, Identifier> getBackgroundSprite() {
            return this.outline == null ? null : Pair.of(PlayerScreenHandler.BLOCK_ATLAS_TEXTURE, this.outline);
        }
    }
}

