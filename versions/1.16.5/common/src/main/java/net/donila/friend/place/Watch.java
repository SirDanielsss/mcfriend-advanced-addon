/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.place;
import net.donila.friend.platform.Platform;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.place.Book;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;

public final class Watch {
    private static final List<Pending> waiting = new ArrayList<Pending>();

    private Watch() {
    }

    public static void register() {
        Platform.get().events().useBlock((player, level, hand, hit) -> {
            BlockItem item;
            if (level.isClient || !(level instanceof ServerWorld)) {
                return ActionResult.PASS;
            }
            ServerWorld server = (ServerWorld)level;
            ItemStack held = player.getStackInHand(hand);
            Item patt0$temp = held.getItem();
            if (!(patt0$temp instanceof BlockItem) || !((item = (BlockItem)patt0$temp).getBlock() instanceof BlockEntityProvider)) {
                return ActionResult.PASS;
            }
            Watch.watch(server, hit.getBlockPos(), player);
            Watch.watch(server, hit.getBlockPos().offset(hit.getSide()), player);
            return ActionResult.PASS;
        });
        Platform.get().events().serverTickEnd(server -> Watch.look());
    }

    private static void watch(ServerWorld level, BlockPos where, PlayerEntity who) {
        if (Watch.box(level, where) != null) {
            return;
        }
        waiting.add(new Pending(level, where.toImmutable(), who));
    }

    private static void look() {
        if (waiting.isEmpty()) {
            return;
        }
        for (Pending one : waiting) {
            if (Watch.box(one.level(), one.where()) == null) continue;
            Book.of(one.level()).own(one.where(), Book.Whose.OWN);
            McFriend.LOGGER.info("Места: {} поставил ящик в {} — теперь он хозяйский", one.who().getName().getString(), one.where().toShortString());
        }
        waiting.clear();
    }

    private static Inventory box(ServerWorld level, BlockPos where) {
        Inventory container;
        BlockEntity blockEntity = level.getBlockEntity(where);
        return blockEntity instanceof Inventory ? (container = (Inventory)blockEntity) : null;
    }

    private record Pending(ServerWorld level, BlockPos where, PlayerEntity who) {
    }
}

