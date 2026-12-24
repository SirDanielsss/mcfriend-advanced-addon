/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.item;
import net.minecraft.text.LiteralText;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.Executor;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.move.Surface;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class Exit
extends Item {
    private static final double SEARCH = 256.0;

    public Exit(Item.Settings properties) {
        super(properties);
    }

    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack held = user.getStackInHand(hand);
        if (world.isClient) {
            return TypedActionResult.success(held);
        }
        List<WalkerEntity> walkers = world.getNonSpectatingEntities(WalkerEntity.class, user.getBoundingBox().expand(256.0));
        if (walkers.isEmpty()) {
            Exit.say(user, "Ходока рядом нет");
            return TypedActionResult.fail(held);
        }
        walkers.sort(Comparator.comparingDouble(arg_0 -> ((PlayerEntity)user).squaredDistanceTo(arg_0)));
        WalkerEntity walker = (WalkerEntity)(walkers.get(0));
        BlockPos where = walker.getBlockPos();
        if (Surface.outside((ServerWorld)world, where)) {
            Exit.say(user, "Он и так под открытым небом");
            return TypedActionResult.fail(held);
        }
        Surface.Exit exit = Surface.near((ServerWorld)world, where);
        if (exit != null) {
            Exit.go(walker, user, where, exit);
            return TypedActionResult.success(held);
        }
        Exit.say(user, "Рядом выхода нет — ищу сушу по карте мира…");
        Surface.farLater((ServerWorld)world, where).thenAcceptAsync(far -> {
            if (!walker.isAlive() || user.removed) {
                return;
            }
            if (far == null) {
                Exit.say(user, "Выхода наверх не нашёл даже по карте мира — вокруг вода");
                return;
            }
            Exit.go(walker, user, where, far);
        }, (Executor)((ServerWorld)world).getServer());
        return TypedActionResult.success(held);
    }

    private static void go(WalkerEntity walker, PlayerEntity player, BlockPos where, Surface.Exit exit) {
        BlockPos top = exit.feet();
        walker.WalkTo(top, player);
        Exit.say(player, "Наверх, до " + top.toShortString() + " (" + (top.getY() - where.getY()) + " блоков вверх, " + exit.how() + ")");
    }

    private static void say(PlayerEntity player, String text) {
        player.sendMessage((Text)new LiteralText((String)("[выход] " + text)), true);
    }
}

