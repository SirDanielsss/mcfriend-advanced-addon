/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;
import net.minecraft.item.SwordItem;
import net.minecraft.item.HoeItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.AxeItem;
import net.minecraft.item.PickaxeItem;

import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.item.FormerOwnerPickaxe;
import net.donila.friend.item.Enchantments;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.Pickaxe;
import net.donila.friend.task.Gear;
import net.donila.friend.wood.Axes;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.ToolItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.util.registry.RegistryKey;
import net.minecraft.tag.ItemTags;
import net.minecraft.util.Identifier;

public final class BoryaSack
extends SimpleInventory {
    public static final int USUALLY2 = 27;
    public static final int PICKAXE = 27;
    public static final int AXE = 28;
    public static final int SHOVEL = 29;
    public static final int HOE = 30;
    public static final int SWORD = 31;
    public static final int BOW = 32;
    public static final int ARROW = 33;
    public static final int SHIELD = 34;
    public static final int BLOCK_1 = 35;
    public static final int BLOCK_2 = 36;
    public static final int STOCK_PICKAXE = 37;
    public static final int STOCK_AXE = 38;
    public static final int STOCK_SHOVEL = 39;
    public static final int STOCK_HOE = 40;
    public static final int STOCK_SWORD = 41;
    public static final int STOCK_BOW = 42;
    public static final int STOCK_SHIELD = 43;
    public static final int ALL = 44;
    public static final int[] IN_WINDOW = new int[]{27, 28, 29, 30, 31, 32, 33, 34};
    public static final int[] BLOCK = new int[]{35, 36};
    private static final int[] ONE_THING = new int[]{27, 28, 29, 30, 31, 32, 34};
    public static final int[] STOCK = new int[]{37, 38, 39, 40, 41, 42, 43};
    private static final int[] USUALLY = new int[27];

    public static int stock(int cellN) {
        for (int toward = 0; toward < ONE_THING.length; ++toward) {
            if (ONE_THING[toward] != cellN) continue;
            return STOCK[toward];
        }
        return -1;
    }

    public static int main(int place3) {
        for (int toward = 0; toward < STOCK.length; ++toward) {
            if (STOCK[toward] != place3) continue;
            return ONE_THING[toward];
        }
        return -1;
    }

    public BoryaSack() {
        super(44);
    }

    public static Identifier outline(int place3) {
        if (BoryaSack.main(place3) >= 0) {
            return BoryaSack.outline(BoryaSack.main(place3));
        }
        return switch (place3) {
            case 27 -> new Identifier((String)"item/empty_slot_pickaxe");
            case 28 -> new Identifier((String)"item/empty_slot_axe");
            case 29 -> new Identifier((String)"item/empty_slot_shovel");
            case 30 -> new Identifier((String)"item/empty_slot_hoe");
            case 31 -> new Identifier((String)"item/empty_slot_sword");
            case 32 -> new Identifier((String)"item/empty_slot_bow");
            case 33 -> new Identifier((String)"item/empty_slot_arrows");
            case 34 -> new Identifier((String)"item/empty_armor_slot_shield");
            case 35, 36 -> new Identifier((String)"item/empty_slot_blocks");
            default -> null;
        };
    }

    public static int own2(ItemStack s) {
        if (s.isEmpty()) {
            return -1;
        }
        if (s.getItem() instanceof PickaxeItem) {
            return 27;
        }
        if (s.getItem() instanceof AxeItem) {
            return 28;
        }
        if (s.getItem() instanceof ShovelItem) {
            return BoryaSack.shovelNotAlongStrength(s) ? -1 : 29;
        }
        if (s.getItem() instanceof HoeItem) {
            return 30;
        }
        if (s.getItem() instanceof SwordItem) {
            return 31;
        }
        if (s.getItem() == Items.BOW) {
            return 32;
        }
        if (s.getItem().isIn(ItemTags.ARROWS)) {
            return 33;
        }
        if (s.getItem() == Items.SHIELD) {
            return 34;
        }
        return BoryaSack.block(s) ? 35 : -1;
    }

    public static boolean block(ItemStack s) {
        return s.getItem() == Items.COBBLESTONE || s.getItem() == Items.DIRT;
    }

    public static boolean shovelNotAlongStrength(ItemStack s) {
        return s.getItem() instanceof ShovelItem && !BoryaSack.alongStrength(s);
    }

    public static boolean alongStrength(ItemStack s) {
        if (s.getItem() instanceof AxeItem || s.getItem() instanceof ShovelItem || s.getItem() instanceof HoeItem) {
            return BoryaSack.tier(s) <= OpenSkills.tool();
        }
        if (s.getItem() instanceof PickaxeItem) {
            return BoryaSack.tier(s) <= Pickaxe.tierPickaxe();
        }
        return true;
    }

    public static int weightTool(ItemStack s) {
        if (s.getItem() instanceof ShovelItem) {
            int with = BoryaSack.tier(s);
            return (with > 0 && with <= OpenSkills.tool() ? 10000 : 1000) + BoryaSack.rank(s, 29);
        }
        int cellN = BoryaSack.own2(s);
        return cellN == 27 || cellN == 28 || cellN == 30 ? BoryaSack.weight(cellN, s) : 0;
    }

    private static int[] place2(int own2) {
        int[] nArray;
        if (own2 == 35) {
            return BLOCK;
        }
        int stock = BoryaSack.stock(own2);
        if (stock >= 0) {
            int[] nArray2 = new int[2];
            nArray2[0] = own2;
            nArray = nArray2;
            nArray2[1] = stock;
        } else {
            int[] nArray3 = new int[1];
            nArray = nArray3;
            nArray3[0] = own2;
        }
        return nArray;
    }

    public static boolean fit(int place3, ItemStack s) {
        if (place3 < 27 || s.isEmpty()) {
            return true;
        }
        int whose = BoryaSack.own2(s);
        if (place3 == 35 || place3 == 36) {
            return whose == 35;
        }
        int genus = BoryaSack.main(place3);
        return whose == (genus >= 0 ? genus : place3);
    }

    public static boolean availableSlot(int slot) {
        return slot >= USUALLY2 || slot < net.donila.friend.skills.BoryaSkills.bagSlots();
    }

    public boolean hasOverflow() {
        for (int slot = net.donila.friend.skills.BoryaSkills.bagSlots(); slot < USUALLY2; slot++) {
            if (!this.getStack(slot).isEmpty()) return true;
        }
        return false;
    }

    public boolean isValid(int slot, ItemStack stack) {
        return availableSlot(slot) && BoryaSack.fit(slot, stack);
    }

    public void setStack(int slot, ItemStack stack) {
        if (slot < 0 || slot >= 44 || BoryaSack.fit(slot, stack)) {
            super.setStack(slot, stack);
            return;
        }
        super.setStack(slot, ItemStack.EMPTY);
        ItemStack nowhere = this.layOut(stack);
        if (!nowhere.isEmpty()) {
            // No room elsewhere: keep the rest in this slot, as common/ does. this.setStack would recurse.
            super.setStack(slot, nowhere);
        }
        this.markDirty();
    }

    public ItemStack addStack(ItemStack stack) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack remainder = this.layOut(stack.copy());
        this.markDirty();
        return remainder;
    }

    public boolean canInsert(ItemStack stack) {
        for (int i = 0; i < 44; ++i) {
            if (!availableSlot(i)) continue;
            ItemStack there2 = this.getStack(i);
            if (!(there2.isEmpty() ? BoryaSack.fit(i, stack) : ItemStack.areEqual((ItemStack)there2, (ItemStack)stack) && there2.getCount() < there2.getMaxCount())) continue;
            return true;
        }
        return false;
    }

    private ItemStack layOut(ItemStack s) {
        int whose = BoryaSack.own2(s);
        if (whose >= 0) {
            s = this.in(BoryaSack.place2(whose), s);
        }
        return s.isEmpty() ? ItemStack.EMPTY : this.in(USUALLY, s);
    }

    private ItemStack in(int[] place2, ItemStack s) {
        for (int i : place2) {
            if (!availableSlot(i)) continue;
            int fits;
            if (s.isEmpty()) {
                return ItemStack.EMPTY;
            }
            ItemStack there2 = (ItemStack)this.getStack(i);
            if (there2.isEmpty() || !ItemStack.areEqual((ItemStack)there2, (ItemStack)s) || (fits = Math.min(there2.getMaxCount(), this.getMaxCountPerStack()) - there2.getCount()) <= 0) continue;
            int n = Math.min(fits, s.getCount());
            there2.increment(n);
            s.decrement(n);
        }
        for (int i : place2) {
            if (!availableSlot(i)) continue;
            if (s.isEmpty()) {
                return ItemStack.EMPTY;
            }
            if (!((ItemStack)this.getStack(i)).isEmpty()) continue;
            int max = Math.min(s.getMaxCount(), this.getMaxCountPerStack());
            if (s.getCount() <= max) {
                this.setStack(i, s);
                return ItemStack.EMPTY;
            }
            this.setStack(i, s.split(max));
        }
        return s.isEmpty() ? ItemStack.EMPTY : s;
    }

    public boolean atTake() {
        return this.atTake(Set.of());
    }

    public boolean atTake(Set<Integer> inHand) {
        int i;
        boolean was = false;
        for (i = 27; i < 44; ++i) {
            ItemStack s = (ItemStack)this.getStack(i);
            if (s.isEmpty() || BoryaSack.fit(i, s)) continue;
            this.setStack(i, ItemStack.EMPTY);
            ItemStack nowhere = this.in(USUALLY, s);
            if (!nowhere.isEmpty()) {
                this.setStack(i, nowhere);
            }
            was = true;
        }
        for (int toward = 0; toward < ONE_THING.length; ++toward) {
            int cellN = ONE_THING[toward];
            int stock = STOCK[toward];
            if (inHand.contains(cellN)) {
                ItemStack there2 = (ItemStack)this.getStack(cellN);
                if (!there2.isEmpty()) {
                    ItemStack nowhere;
                    this.setStack(cellN, ItemStack.EMPTY);
                    ItemStack itemStack = nowhere = ((ItemStack)this.getStack(stock)).isEmpty() ? this.in(new int[]{stock}, there2) : there2;
                    if (!nowhere.isEmpty()) {
                        nowhere = this.in(USUALLY, nowhere);
                    }
                    if (nowhere.isEmpty()) {
                        was = true;
                    } else {
                        this.setStack(cellN, nowhere);
                    }
                }
                was |= this.bestIn(stock, cellN, USUALLY);
                continue;
            }
            was |= this.bestIn(cellN, cellN, new int[]{stock});
            was |= this.bestIn(cellN, cellN, USUALLY);
            was |= this.bestIn(stock, cellN, USUALLY);
        }
        for (i = 0; i < net.donila.friend.skills.BoryaSkills.bagSlots(); ++i) {
            ItemStack s = (ItemStack)this.getStack(i);
            if (BoryaSack.own2(s) != 33) continue;
            int was2 = s.getCount();
            ItemStack rem = this.in(new int[]{33}, s);
            this.setStack(i, rem);
            was |= rem.getCount() != was2 || rem.isEmpty();
        }
        if (was |= this.collectMoreBlock()) {
            this.markDirty();
        }
        return was;
    }

    private boolean bestIn(int whereTo, int genus, int[] fromWhere) {
        int best = -1;
        int bestWeight = BoryaSack.weight(genus, (ItemStack)this.getStack(whereTo));
        for (int i : fromWhere) {
            if (!availableSlot(i)) continue;
            int in;
            ItemStack s;
            if (i == whereTo || BoryaSack.own2(s = (ItemStack)this.getStack(i)) != genus || (in = BoryaSack.weight(genus, s)) <= bestWeight) continue;
            best = i;
            bestWeight = in;
        }
        if (best < 0) {
            return false;
        }
        ItemStack was = (ItemStack)this.getStack(whereTo);
        this.setStack(whereTo, ((ItemStack)this.getStack(best)));
        this.setStack(best, was);
        return true;
    }

    public boolean completeBlock() {
        if (!((ItemStack)this.getStack(35)).isEmpty() || !((ItemStack)this.getStack(36)).isEmpty()) {
            return false;
        }
        boolean movedOver = false;
        for (int i = 0; i < net.donila.friend.skills.BoryaSkills.bagSlots(); ++i) {
            ItemStack s = (ItemStack)this.getStack(i);
            if (!BoryaSack.block(s)) continue;
            int was = s.getCount();
            ItemStack rem = this.in(BLOCK, s);
            this.setStack(i, rem);
            movedOver |= rem.isEmpty() || rem.getCount() != was;
        }
        if (movedOver) {
            this.markDirty();
        }
        return movedOver;
    }

    public boolean collectMoreBlock() {
        boolean movedOver = false;
        for (Item what : new Item[]{Items.DIRT, Items.COBBLESTONE}) {
            block1: for (int ya : BLOCK) {
                if (!((ItemStack)this.getStack(ya)).isEmpty()) continue;
                for (int i = 0; i < net.donila.friend.skills.BoryaSkills.bagSlots(); ++i) {
                    ItemStack s = (ItemStack)this.getStack(i);
                    if (!((s.getItem() == what))) continue;
                    this.setStack(ya, s);
                    this.setStack(i, ItemStack.EMPTY);
                    movedOver = true;
                    continue block1;
                }
            }
        }
        for (int ya : BLOCK) {
            ItemStack there2 = (ItemStack)this.getStack(ya);
            if (!BoryaSack.block(there2)) continue;
            for (int i = 0; i < 27 && there2.getCount() < there2.getMaxCount(); ++i) {
                ItemStack s = (ItemStack)this.getStack(i);
                if (s.isEmpty() || !ItemStack.areEqual((ItemStack)there2, (ItemStack)s)) continue;
                int n = Math.min(there2.getMaxCount() - there2.getCount(), s.getCount());
                there2.increment(n);
                s.decrement(n);
                if (s.isEmpty()) {
                    this.setStack(i, ItemStack.EMPTY);
                }
                movedOver = true;
            }
        }
        if (movedOver) {
            this.markDirty();
        }
        return movedOver;
    }

    public int blockInCell() {
        int n = 0;
        for (int ya : BLOCK) {
            ItemStack s = (ItemStack)this.getStack(ya);
            if (!BoryaSack.block(s)) continue;
            n += s.getCount();
        }
        return n;
    }

    public int blockInSack() {
        int n = 0;
        for (int i = 0; i < 27; ++i) {
            ItemStack s = (ItemStack)this.getStack(i);
            if (!BoryaSack.block(s)) continue;
            n += s.getCount();
        }
        return n;
    }

    static int weight(int cellN, ItemStack s) {
        boolean can;
        if (s.isEmpty() || BoryaSack.own2(s) != cellN) {
            return 0;
        }
        if (cellN == 31) {
            int with = Gear.tierSword(s);
            boolean can2 = with > 0 && (Gear.canOnPrepWall >= with || OpenSkills.opens("fight", "м" + with));
            return (can2 ? 1000 : 100) + Math.round(Gear.strengthSword(s) * 10.0f);
        }
        if (cellN == 32) {
            return 100 + Enchantments.levelN(s, net.minecraft.enchantment.Enchantments.POWER);
        }
        if (cellN == 34) {
            return 100 + Math.max(0, s.getMaxDamage() - s.getDamage()) / 1000;
        }
        int with = BoryaSack.tier(s);
        if (cellN == 27) {
            if (Pickaxe.howWiggle()) {
                if (!BoryaSack.alongStrength(s)) {
                    return 10 + with;
                }
                if (FormerOwnerPickaxe.she(s)) {
                    return 100000;
                }
            }
            return with < 3 ? 100 + with : 1000 + BoryaSack.fast(s, Blocks.STONE.getDefaultState());
        }
        boolean bl = can = with > 0 && with <= OpenSkills.tool();
        if (cellN == 28) {
            return (can ? 10000 : 1000) + Axes.rank(s);
        }
        if (cellN == 29 || cellN == 30) {
            return (can ? 10000 : 1000) + BoryaSack.rank(s, cellN);
        }
        return (can ? 100 : 10) + with;
    }

    static int rank(ItemStack s, int cellN) {
        ToolItem t;
        BlockState along = (cellN == 29 ? Blocks.DIRT : Blocks.HAY_BLOCK).getDefaultState();
        Item item = s.getItem();
        boolean golden = item instanceof ToolItem && (t = (ToolItem)item).getMaterial() == ToolMaterials.GOLD;
        return (golden ? 1 : 500) + BoryaSack.fast(s, along);
    }

    static int fast(ItemStack s, BlockState along) {
        double speed = s.getMiningSpeedMultiplier(along);
        if (speed > 1.0) {
            speed += Enchantments.efficiency(s);
        }
        return (int)Math.min(499L, Math.round(speed * 10.0));
    }

    static int tier(ItemStack s) {
        Item item = s.getItem();
        if (!(item instanceof ToolItem)) {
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
        return t.getMaterial() == ToolMaterials.DIAMOND ? 4 : 5;
    }

    static {
        for (int i = 0; i < 27; ++i) {
            BoryaSack.USUALLY[i] = i;
        }
    }
}

