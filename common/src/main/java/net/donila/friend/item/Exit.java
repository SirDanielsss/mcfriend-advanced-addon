package net.donila.friend.item;

import java.util.Comparator;
import java.util.List;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.move.Surface;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class Exit extends Item {
    private static final double SEARCH = 256.0;

    public Exit(Properties properties) {
        super(properties);
    }

    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        ItemStack held = user.getItemInHand(hand);
        if (world.isClientSide) {
            return InteractionResultHolder.success(held);
        } else {
            List<WalkerEntity> walkers = world.getEntitiesOfClass(WalkerEntity.class, user.getBoundingBox().inflate(256.0));
            if (walkers.isEmpty()) {
                say(user, "Ходока рядом нет");
                return InteractionResultHolder.fail(held);
            } else {
                walkers.sort(Comparator.comparingDouble(user::distanceToSqr));
                WalkerEntity walker = walkers.get(0);
                BlockPos where = walker.blockPosition();
                if (Surface.outside((ServerLevel)world, where)) {
                    say(user, "Он и так под открытым небом");
                    return InteractionResultHolder.fail(held);
                } else {
                    Surface.Exit exit = Surface.near((ServerLevel)world, where);
                    if (exit != null) {
                        go(walker, user, where, exit);
                        return InteractionResultHolder.success(held);
                    } else {
                        say(user, "Рядом выхода нет — ищу сушу по карте мира…");
                        Surface.farLater((ServerLevel)world, where).thenAcceptAsync(far -> {
                            if (walker.isAlive() && !user.isRemoved()) {
                                if (far == null) {
                                    say(user, "Выхода наверх не нашёл даже по карте мира — вокруг вода");
                                } else {
                                    go(walker, user, where, far);
                                }
                            }
                        }, ((ServerLevel)world).getServer());
                        return InteractionResultHolder.success(held);
                    }
                }
            }
        }
    }

    private static void go(WalkerEntity walker, Player player, BlockPos where, Surface.Exit exit) {
        BlockPos top = exit.feet();
        walker.sendTo(top, player);
        say(player, "Наверх, до " + top.toShortString() + " (" + (top.getY() - where.getY()) + " блоков вверх, " + exit.how() + ")");
    }

    private static void say(Player player, String text) {
        player.displayClientMessage(Component.literal("[выход] " + text), true);
    }
}
