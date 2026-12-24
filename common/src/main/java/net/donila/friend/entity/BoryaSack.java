package net.donila.friend.entity;

import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.item.FormerOwnerPickaxe;
import net.donila.friend.item.Enchantments;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.Pickaxe;
import net.donila.friend.task.Gear;
import net.donila.friend.wood.Axes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class BoryaSack extends SimpleContainer {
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
        for (int toward = 0; toward < ONE_THING.length; toward++) {
            if (ONE_THING[toward] == cellN) {
                return STOCK[toward];
            }
        }

        return -1;
    }

    public static int main(int place3) {
        for (int toward = 0; toward < STOCK.length; toward++) {
            if (STOCK[toward] == place3) {
                return ONE_THING[toward];
            }
        }

        return -1;
    }

    public BoryaSack() {
        super(44);
    }

    public static ResourceLocation outline(int place3) {
        if (main(place3) >= 0) {
            return outline(main(place3));
        }

        return switch (place3) {
            case 27 -> ResourceLocation.withDefaultNamespace("item/empty_slot_pickaxe");
            case 28 -> ResourceLocation.withDefaultNamespace("item/empty_slot_axe");
            case 29 -> ResourceLocation.withDefaultNamespace("item/empty_slot_shovel");
            case 30 -> ResourceLocation.withDefaultNamespace("item/empty_slot_hoe");
            case 31 -> ResourceLocation.withDefaultNamespace("item/empty_slot_sword");
            case 32 -> McFriend.id("item/empty_slot_bow");
            case 33 -> McFriend.id("item/empty_slot_arrows");
            case 34 -> ResourceLocation.withDefaultNamespace("item/empty_armor_slot_shield");
            case 35, 36 -> McFriend.id("item/empty_slot_blocks");
            default -> null;
        };
    }

    public static int own2(ItemStack s) {
        if (s.isEmpty()) {
            return -1;
        } else if (s.is(ItemTags.PICKAXES)) {
            return 27;
        } else if (s.is(ItemTags.AXES)) {
            return 28;
        } else if (s.is(ItemTags.SHOVELS)) {
            return shovelNotAlongStrength(s) ? -1 : 29;
        } else if (s.is(ItemTags.HOES)) {
            return 30;
        } else if (s.is(ItemTags.SWORDS)) {
            return 31;
        } else if (s.is(Items.BOW)) {
            return 32;
        } else if (s.is(ItemTags.ARROWS)) {
            return 33;
        } else if (s.is(Items.SHIELD)) {
            return 34;
        } else {
            return block(s) ? 35 : -1;
        }
    }

    public static boolean block(ItemStack s) {
        return s.is(Items.COBBLESTONE) || s.is(Items.DIRT);
    }

    public static boolean shovelNotAlongStrength(ItemStack s) {
        return s.is(ItemTags.SHOVELS) && !alongStrength(s);
    }

    public static boolean alongStrength(ItemStack s) {
        if (s.is(ItemTags.AXES) || s.is(ItemTags.SHOVELS) || s.is(ItemTags.HOES)) {
            return tier(s) <= OpenSkills.tool();
        } else {
            return s.is(ItemTags.PICKAXES) ? tier(s) <= Pickaxe.tierPickaxe() : true;
        }
    }

    public static int weightTool(ItemStack s) {
        if (s.is(ItemTags.SHOVELS)) {
            int with = tier(s);
            return (with > 0 && with <= OpenSkills.tool() ? 10000 : 1000) + rank(s, 29);
        } else {
            int cellN = own2(s);
            return cellN != 27 && cellN != 28 && cellN != 30 ? 0 : weight(cellN, s);
        }
    }

    private static int[] place2(int own2) {
        if (own2 == 35) {
            return BLOCK;
        }

        int stock = stock(own2);
        return stock >= 0 ? new int[]{own2, stock} : new int[]{own2};
    }

    public static boolean fit(int place3, ItemStack s) {
        if (place3 >= 27 && !s.isEmpty()) {
            int whose = own2(s);
            if (place3 != 35 && place3 != 36) {
                int genus = main(place3);
                return whose == (genus >= 0 ? genus : place3);
            } else {
                return whose == 35;
            }
        } else {
            return true;
        }
    }

    public static boolean availableSlot(int slot) {
        return slot >= USUALLY2 || slot < net.donila.friend.skills.BoryaSkills.bagSlots();
    }

    public boolean hasOverflow() {
        for (int slot = net.donila.friend.skills.BoryaSkills.bagSlots(); slot < USUALLY2; slot++) {
            if (!this.getItem(slot).isEmpty()) return true;
        }
        return false;
    }

    public boolean canPlaceItem(int slot, ItemStack stack) {
        return availableSlot(slot) && fit(slot, stack);
    }

    public void setItem(int slot, ItemStack stack) {
        if (slot >= 0 && slot < 44 && !fit(slot, stack)) {
            this.getItems().set(slot, ItemStack.EMPTY);
            ItemStack nowhere = this.layOut(stack);
            if (!nowhere.isEmpty()) {
                this.getItems().set(slot, nowhere);
            }

            this.setChanged();
        } else {
            super.setItem(slot, stack);
        }
    }

    public ItemStack addItem(ItemStack stack) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }

        ItemStack remainder = this.layOut(stack.copy());
        this.setChanged();
        return remainder;
    }

    public boolean canAddItem(ItemStack stack) {
        for (int i = 0; i < 44; i++) {
            if (!availableSlot(i)) continue;
            ItemStack there2 = this.getItem(i);
            if (there2.isEmpty() ? fit(i, stack) : ItemStack.isSameItemSameComponents(there2, stack) && there2.getCount() < there2.getMaxStackSize()) {
                return true;
            }
        }

        return false;
    }

    private ItemStack layOut(ItemStack s) {
        int whose = own2(s);
        if (whose >= 0) {
            s = this.in(place2(whose), s);
        }

        return s.isEmpty() ? ItemStack.EMPTY : this.in(USUALLY, s);
    }

    private ItemStack in(int[] place2, ItemStack s) {
        for (int i : place2) {
            if (!availableSlot(i)) continue;
            if (s.isEmpty()) {
                return ItemStack.EMPTY;
            }

            ItemStack there2 = (ItemStack)this.getItems().get(i);
            if (!there2.isEmpty() && ItemStack.isSameItemSameComponents(there2, s)) {
                int fits = Math.min(there2.getMaxStackSize(), this.getMaxStackSize()) - there2.getCount();
                if (fits > 0) {
                    int n = Math.min(fits, s.getCount());
                    there2.grow(n);
                    s.shrink(n);
                }
            }
        }

        for (int i : place2) {
            if (!availableSlot(i)) continue;
            if (s.isEmpty()) {
                return ItemStack.EMPTY;
            }

            if (((ItemStack)this.getItems().get(i)).isEmpty()) {
                int max = Math.min(s.getMaxStackSize(), this.getMaxStackSize());
                if (s.getCount() <= max) {
                    this.getItems().set(i, s);
                    return ItemStack.EMPTY;
                }

                this.getItems().set(i, s.split(max));
            }
        }

        return s.isEmpty() ? ItemStack.EMPTY : s;
    }

    public boolean atTake() {
        return this.atTake(Set.of());
    }

    public boolean atTake(Set<Integer> inHand) {
        boolean was = false;

        for (int i = 27; i < 44; i++) {
            ItemStack s = (ItemStack)this.getItems().get(i);
            if (!s.isEmpty() && !fit(i, s)) {
                this.getItems().set(i, ItemStack.EMPTY);
                ItemStack nowhere = this.in(USUALLY, s);
                if (!nowhere.isEmpty()) {
                    this.getItems().set(i, nowhere);
                }

                was = true;
            }
        }

        for (int toward = 0; toward < ONE_THING.length; toward++) {
            int cellN = ONE_THING[toward];
            int stock = STOCK[toward];
            if (inHand.contains(cellN)) {
                ItemStack there2 = (ItemStack)this.getItems().get(cellN);
                if (!there2.isEmpty()) {
                    this.getItems().set(cellN, ItemStack.EMPTY);
                    ItemStack nowhere = ((ItemStack)this.getItems().get(stock)).isEmpty() ? this.in(new int[]{stock}, there2) : there2;
                    if (!nowhere.isEmpty()) {
                        nowhere = this.in(USUALLY, nowhere);
                    }

                    if (nowhere.isEmpty()) {
                        was = true;
                    } else {
                        this.getItems().set(cellN, nowhere);
                    }
                }

                was |= this.bestIn(stock, cellN, USUALLY);
            } else {
                was |= this.bestIn(cellN, cellN, new int[]{stock});
                was |= this.bestIn(cellN, cellN, USUALLY);
                was |= this.bestIn(stock, cellN, USUALLY);
            }
        }

        for (int i = 0; i < net.donila.friend.skills.BoryaSkills.bagSlots(); i++) {
            ItemStack s = (ItemStack)this.getItems().get(i);
            if (own2(s) == 33) {
                int was2 = s.getCount();
                ItemStack rem = this.in(new int[]{33}, s);
                this.getItems().set(i, rem);
                was |= rem.getCount() != was2 || rem.isEmpty();
            }
        }

        was |= this.collectMoreBlock();
        if (was) {
            this.setChanged();
        }

        return was;
    }

    private boolean bestIn(int whereTo, int genus, int[] fromWhere) {
        int best = -1;
        int bestWeight = weight(genus, (ItemStack)this.getItems().get(whereTo));

        for (int i : fromWhere) {
            if (!availableSlot(i)) continue;
            if (i != whereTo) {
                ItemStack s = (ItemStack)this.getItems().get(i);
                if (own2(s) == genus) {
                    int in = weight(genus, s);
                    if (in > bestWeight) {
                        best = i;
                        bestWeight = in;
                    }
                }
            }
        }

        if (best < 0) {
            return false;
        }

        ItemStack was = (ItemStack)this.getItems().get(whereTo);
        this.getItems().set(whereTo, (ItemStack)this.getItems().get(best));
        this.getItems().set(best, was);
        return true;
    }

    public boolean completeBlock() {
        if (((ItemStack)this.getItems().get(35)).isEmpty() && ((ItemStack)this.getItems().get(36)).isEmpty()) {
            boolean movedOver = false;

            for (int i = 0; i < net.donila.friend.skills.BoryaSkills.bagSlots(); i++) {
                ItemStack s = (ItemStack)this.getItems().get(i);
                if (block(s)) {
                    int was = s.getCount();
                    ItemStack rem = this.in(BLOCK, s);
                    this.getItems().set(i, rem);
                    movedOver |= rem.isEmpty() || rem.getCount() != was;
                }
            }

            if (movedOver) {
                this.setChanged();
            }

            return movedOver;
        } else {
            return false;
        }
    }

    public boolean collectMoreBlock() {
        boolean movedOver = false;

        for (Item what : new Item[]{Items.DIRT, Items.COBBLESTONE}) {
            for (int ya : BLOCK) {
                if (((ItemStack)this.getItems().get(ya)).isEmpty()) {
                    for (int i = 0; i < net.donila.friend.skills.BoryaSkills.bagSlots(); i++) {
                        ItemStack s = (ItemStack)this.getItems().get(i);
                        if (s.is(what)) {
                            this.getItems().set(ya, s);
                            this.getItems().set(i, ItemStack.EMPTY);
                            movedOver = true;
                            break;
                        }
                    }
                }
            }
        }

        for (int ya : BLOCK) {
            ItemStack there2 = (ItemStack)this.getItems().get(ya);
            if (block(there2)) {
                for (int i = 0; i < 27 && there2.getCount() < there2.getMaxStackSize(); i++) {
                    ItemStack s = (ItemStack)this.getItems().get(i);
                    if (!s.isEmpty() && ItemStack.isSameItemSameComponents(there2, s)) {
                        int n = Math.min(there2.getMaxStackSize() - there2.getCount(), s.getCount());
                        there2.grow(n);
                        s.shrink(n);
                        if (s.isEmpty()) {
                            this.getItems().set(i, ItemStack.EMPTY);
                        }

                        movedOver = true;
                    }
                }
            }
        }

        if (movedOver) {
            this.setChanged();
        }

        return movedOver;
    }

    public int blockInCell() {
        int n = 0;

        for (int ya : BLOCK) {
            ItemStack s = (ItemStack)this.getItems().get(ya);
            if (block(s)) {
                n += s.getCount();
            }
        }

        return n;
    }

    public int blockInSack() {
        int n = 0;

        for (int i = 0; i < 27; i++) {
            ItemStack s = (ItemStack)this.getItems().get(i);
            if (block(s)) {
                n += s.getCount();
            }
        }

        return n;
    }

    static int weight(int cellN, ItemStack s) {
        if (s.isEmpty() || own2(s) != cellN) {
            return 0;
        }

        if (cellN == 31) {
            int with = Gear.tierSword(s);
            boolean can = with > 0 && (Gear.canOnPrepWall >= with || OpenSkills.opens("fight", "м" + with));
            return (can ? 1000 : 100) + Math.round(Gear.strengthSword(s) * 10.0F);
        }

        if (cellN == 32) {
            return 100 + Enchantments.levelN(s, net.minecraft.world.item.enchantment.Enchantments.POWER);
        }

        if (cellN == 34) {
            return 100 + Math.max(0, s.getMaxDamage() - s.getDamageValue()) / 1000;
        }

        int with = tier(s);
        if (cellN == 27) {
            if (Pickaxe.howWiggle()) {
                if (!alongStrength(s)) {
                    return 10 + with;
                }

                if (FormerOwnerPickaxe.she(s)) {
                    return 100000;
                }
            }

            return with < 3 ? 100 + with : 1000 + fast(s, Blocks.STONE.defaultBlockState());
        } else {
            boolean can = with > 0 && with <= OpenSkills.tool();
            if (cellN == 28) {
                return (can ? 10000 : 1000) + Axes.rank(s);
            } else {
                return cellN != 29 && cellN != 30 ? (can ? 100 : 10) + with : (can ? 10000 : 1000) + rank(s, cellN);
            }
        }
    }

    static int rank(ItemStack s, int cellN) {
        BlockState along = (cellN == 29 ? Blocks.DIRT : Blocks.HAY_BLOCK).defaultBlockState();
        boolean golden = s.getItem() instanceof TieredItem t && t.getTier() == Tiers.GOLD;
        return (golden ? 1 : 500) + fast(s, along);
    }

    static int fast(ItemStack s, BlockState along) {
        double speed = s.getDestroySpeed(along);
        if (speed > 1.0) {
            speed += Enchantments.efficiency(s);
        }

        return (int)Math.min(499L, Math.round(speed * 10.0));
    }

    static int tier(ItemStack s) {
        if (s.getItem() instanceof TieredItem t) {
            if (t.getTier() == Tiers.WOOD) {
                return 1;
            } else if (t.getTier() == Tiers.STONE || t.getTier() == Tiers.GOLD) {
                return 2;
            } else if (t.getTier() == Tiers.IRON) {
                return 3;
            } else {
                return t.getTier() == Tiers.DIAMOND ? 4 : 5;
            }
        } else {
            return 0;
        }
    }

    static {
        int i = 0;

        while (i < 27) {
            USUALLY[i] = i++;
        }
    }
}
