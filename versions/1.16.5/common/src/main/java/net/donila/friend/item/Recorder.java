/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.item;
import net.donila.friend.platform.Platform;
import net.minecraft.text.LiteralText;

import net.donila.friend.McFriend;
import net.donila.friend.debug.TraceMode;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.donila.friend.net.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class Recorder
extends Item {
    private static boolean writing;

    public Recorder(Item.Settings properties) {
        super(properties);
    }

    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack held = user.getStackInHand(hand);
        if (!world.isClient) {
            Recorder.toggle(user);
        }
        return TypedActionResult.success(held);
    }

    public ActionResult useOnBlock(ItemUsageContext context) {
        PlayerEntity player = context.getPlayer();
        if (!context.getWorld().isClient && player != null) {
            Recorder.toggle(player);
        }
        return ActionResult.SUCCESS;
    }

    private static void toggle(PlayerEntity player) {
        writing = !writing;
        String line = writing ? "самописец: пишу каждый тик — иди и прыгай" : "самописец: остановлен, итог в логе";
        McFriend.LOGGER.info(line);
        player.sendMessage((Text)new LiteralText((String)line), true);
        if (player instanceof ServerPlayerEntity) {
            ServerPlayerEntity server = (ServerPlayerEntity)player;
            Platform.get().sendToPlayer((ServerPlayerEntity)server, (CustomPayload)new TraceMode(writing));
        }
    }
}

