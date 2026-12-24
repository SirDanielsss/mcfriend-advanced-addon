/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.item;

import net.donila.friend.debug.ChiselTest;
import net.donila.friend.debug.Slice;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class Chisel
extends Item {
    public Chisel(Item.Settings properties) {
        super(properties);
    }

    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack held = user.getStackInHand(hand);
        if (!world.isClient) {
            ChiselTest.toggle(user);
        }
        return TypedActionResult.success(held);
    }

    public ActionResult useOnBlock(ItemUsageContext context) {
        PlayerEntity player = context.getPlayer();
        if (context.getWorld().isClient || player == null) {
            return ActionResult.SUCCESS;
        }
        if (player.isSneaking()) {
            Slice.dump(player, context.getBlockPos());
        } else {
            ChiselTest.toggle(player);
        }
        return ActionResult.SUCCESS;
    }
}

