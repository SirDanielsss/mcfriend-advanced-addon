/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.move;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.donila.friend.move.Breaking;
import net.minecraft.block.BlockState;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;

public final class Tools {
    public static final Tools BARE = new Tools(List.of(), 0.0);
    private final List<ItemStack> kit;
    private final double efficiency;
    private final Map<BlockState, ItemStack> memory = new ConcurrentHashMap<BlockState, ItemStack>();

    private Tools(List<ItemStack> kit, double efficiency) {
        this.kit = kit;
        this.efficiency = efficiency;
    }

    public static Tools of(ItemStack hand, Inventory bag, double efficiency) {
        ArrayList<ItemStack> kit = new ArrayList<ItemStack>();
        Tools.add(kit, hand);
        if (bag != null) {
            for (int slot = 0; slot < bag.size(); ++slot) {
                Tools.add(kit, bag.getStack(slot));
            }
        }
        return new Tools(List.copyOf(kit), efficiency);
    }

    public static Tools of(ItemStack hand, Inventory bag, double efficiency, Predicate<ItemStack> may) {
        ArrayList<ItemStack> kit = new ArrayList<ItemStack>();
        if (may.test(hand)) {
            Tools.add(kit, hand);
        }
        if (bag != null) {
            for (int slot = 0; slot < bag.size(); ++slot) {
                ItemStack stack = bag.getStack(slot);
                if (!may.test(stack)) continue;
                Tools.add(kit, stack);
            }
        }
        return new Tools(List.copyOf(kit), efficiency);
    }

    public static Tools of(List<ItemStack> stacks, double efficiency) {
        ArrayList<ItemStack> kit = new ArrayList<ItemStack>();
        for (ItemStack stack : stacks) {
            Tools.add(kit, stack);
        }
        return new Tools(List.copyOf(kit), efficiency);
    }

    private static void add(List<ItemStack> kit, ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        for (ItemStack had : kit) {
            if (!ItemStack.areEqual((ItemStack)had, (ItemStack)stack)) continue;
            return;
        }
        kit.add(stack.copy());
    }

    public ItemStack best(BlockState state) {
        if (this.kit.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack known = this.memory.get(state);
        if (known != null) {
            return known;
        }
        ItemStack pick = ItemStack.EMPTY;
        double cheapest = Breaking.perHardness(state, ItemStack.EMPTY, this.efficiency, 1.0, true);
        boolean mines2 = Breaking.withMines(state, ItemStack.EMPTY);
        for (ItemStack stack : this.kit) {
            double price = Breaking.perHardness(state, stack, this.efficiency, 1.0, true);
            boolean withMines = Breaking.withMines(state, stack);
            if (!Breaking.bestForMines(withMines, price, mines2, cheapest)) continue;
            cheapest = price;
            pick = stack;
            mines2 = withMines;
        }
        this.memory.put(state, pick);
        return pick;
    }

    public boolean isEmpty() {
        return this.kit.isEmpty();
    }

    public int size() {
        return this.kit.size();
    }

    public String toString() {
        if (this.kit.isEmpty()) {
            return "набор пуст";
        }
        StringBuilder sb = new StringBuilder("набор из " + this.kit.size() + ": ");
        for (int i = 0; i < this.kit.size(); ++i) {
            sb.append(i == 0 ? "" : ", ").append(this.kit.get(i).getItem());
        }
        return sb.toString();
    }
}

