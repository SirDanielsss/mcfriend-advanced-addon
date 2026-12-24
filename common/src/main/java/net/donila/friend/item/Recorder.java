package net.donila.friend.item;

import net.donila.friend.platform.Platform;
import net.donila.friend.McFriend;
import net.donila.friend.debug.TraceMode;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class Recorder extends Item {
    private static boolean writing;

    public Recorder(Properties properties) {
        super(properties);
    }

    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        ItemStack held = user.getItemInHand(hand);
        if (!world.isClientSide) {
            toggle(user);
        }

        return InteractionResultHolder.success(held);
    }

    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (!context.getLevel().isClientSide && player != null) {
            toggle(player);
        }

        return InteractionResult.SUCCESS;
    }

    private static void toggle(Player player) {
        writing = !writing;
        String line = writing ? "самописец: пишу каждый тик — иди и прыгай" : "самописец: остановлен, итог в логе";
        McFriend.LOGGER.info(line);
        player.displayClientMessage(Component.literal(line), true);
        if (player instanceof ServerPlayer server) {
            Platform.get().sendToPlayer(server, new TraceMode(writing));
        }
    }
}
