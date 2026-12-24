/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.box;
import net.donila.friend.shim.Stacks;

import java.util.function.Predicate;
import net.minecraft.block.BarrelBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.TrappedChestBlock;
import net.minecraft.block.enums.ChestType;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.property.Properties;
import net.minecraft.state.property.Property;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

public final class Box {
    private Box() {
    }

    public static Inventory at(World level, BlockPos where) {
        Inventory box;
        if (Box.trapped(level, where)) {
            return null;
        }
        BlockState state = level.getBlockState(where);
        Block block = state.getBlock();
        if (block instanceof ChestBlock) {
            ChestBlock chest = (ChestBlock)block;
            return ChestBlock.getInventory((ChestBlock)chest, (BlockState)state, (World)level, (BlockPos)where, (boolean)true);
        }
        BlockEntity entity = level.getBlockEntity(where);
        return entity instanceof Inventory ? (box = (Inventory)entity) : null;
    }

    public static boolean trapped(World level, BlockPos where) {
        return level.getBlockState(where).getBlock() instanceof TrappedChestBlock;
    }

    public static boolean visible(World level, Vec3d eyes, BlockPos where) {
        BlockHitResult hit = level.raycast(new RaycastContext(eyes, Vec3d.ofCenter((Vec3i)where), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, (net.minecraft.entity.Entity)null));
        return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().equals(where);
    }

    public static int moveOne(Inventory from, Inventory into, Predicate<ItemStack> fits) {
        if (from == null || into == null) {
            return 0;
        }
        for (int slot = 0; slot < from.size(); ++slot) {
            int left;
            int was;
            int went;
            ItemStack stack = from.getStack(slot);
            if (stack.isEmpty() || !fits.test(stack) || (went = (was = stack.getCount()) - (left = Box.fit(into, Stacks.copyWithCount(stack, was)))) == 0) continue;
            stack.decrement(went);
            from.setStack(slot, stack.isEmpty() ? ItemStack.EMPTY : stack);
            from.markDirty();
            into.markDirty();
            return went;
        }
        return 0;
    }

    public static void open(World level, BlockPos where) {
        Box.lid(level, where, true);
    }

    public static void close(World level, BlockPos where) {
        Box.lid(level, where, false);
    }

    private static void lid(World level, BlockPos where, boolean open) {
        BlockState state = level.getBlockState(where);
        if (state.getBlock() instanceof ChestBlock) {
            level.addSyncedBlockEvent(where, state.getBlock(), 1, open ? 1 : 0);
            Direction other = ChestBlock.getFacing((BlockState)state);
            if (state.get((Property)Properties.CHEST_TYPE) != ChestType.SINGLE) {
                BlockPos half = where.offset(other);
                level.addSyncedBlockEvent(half, level.getBlockState(half).getBlock(), 1, open ? 1 : 0);
            }
            Box.sound(level, where, open ? SoundEvents.BLOCK_CHEST_OPEN : SoundEvents.BLOCK_CHEST_CLOSE);
            return;
        }
        if (state.getBlock() instanceof BarrelBlock) {
            // У бочки крышка - свойство OPEN блока, а не blockEvent, как у сундука; ставим его так же, как сама бочка, когда её открывает игрок.
            if (state.get(BarrelBlock.OPEN) != open) {
                level.setBlockState(where, (BlockState)state.with((Property)BarrelBlock.OPEN, (Comparable)Boolean.valueOf(open)), 3);
            }
            Box.sound(level, where, open ? SoundEvents.BLOCK_BARREL_OPEN : SoundEvents.BLOCK_BARREL_CLOSE);
        }
    }

    private static void sound(World level, BlockPos where, SoundEvent what) {
        level.playSound(null, (double)where.getX() + 0.5, (double)where.getY() + 0.5, (double)where.getZ() + 0.5, what, SoundCategory.BLOCKS, 0.5f, level.getRandom().nextFloat() * 0.1f + 0.9f);
    }

    public static int count(Inventory box, Predicate<ItemStack> fits) {
        if (box == null) {
            return 0;
        }
        int total = 0;
        for (int slot = 0; slot < box.size(); ++slot) {
            ItemStack stack = box.getStack(slot);
            if (stack.isEmpty() || !fits.test(stack)) continue;
            total += stack.getCount();
        }
        return total;
    }

    public static boolean has(Inventory box, Predicate<ItemStack> fits) {
        if (box == null) {
            return false;
        }
        for (int slot = 0; slot < box.size(); ++slot) {
            ItemStack stack = box.getStack(slot);
            if (stack.isEmpty() || !fits.test(stack)) continue;
            return true;
        }
        return false;
    }

    public static int move(Inventory from, Inventory into, Predicate<ItemStack> fits, int howMany) {
        if (from == null || into == null || howMany <= 0) {
            return 0;
        }
        int moved = 0;
        for (int slot = 0; slot < from.size() && moved < howMany; ++slot) {
            ItemStack part;
            int left;
            ItemStack stack = from.getStack(slot);
            if (stack.isEmpty() || !fits.test(stack)) continue;
            int want = Math.min(stack.getCount(), howMany - moved);
            int went = want - (left = Box.fit(into, part = Stacks.copyWithCount(stack, want)));
            if (went == 0) break;
            stack.decrement(went);
            if (stack.isEmpty()) {
                from.setStack(slot, ItemStack.EMPTY);
            } else {
                from.setStack(slot, stack);
            }
            moved += went;
        }
        if (moved > 0) {
            from.markDirty();
            into.markDirty();
        }
        return moved;
    }

    private static int fit(Inventory into, ItemStack stack) {
        int slot;
        int left = stack.getCount();
        for (slot = 0; slot < into.size() && left > 0; ++slot) {
            int room;
            ItemStack there = into.getStack(slot);
            if (there.isEmpty() || !ItemStack.areEqual((ItemStack)there, (ItemStack)stack) || (room = Math.min(there.getMaxCount(), into.getMaxCountPerStack()) - there.getCount()) <= 0) continue;
            int put = Math.min(room, left);
            there.increment(put);
            into.setStack(slot, there);
            left -= put;
        }
        for (slot = 0; slot < into.size() && left > 0; ++slot) {
            ItemStack part;
            if (!into.getStack(slot).isEmpty() || !into.isValid(slot, part = Stacks.copyWithCount(stack, 1))) continue;
            int put = Math.min(Math.min(stack.getMaxCount(), into.getMaxCountPerStack()), left);
            into.setStack(slot, Stacks.copyWithCount(stack, put));
            left -= put;
        }
        return left;
    }
}

