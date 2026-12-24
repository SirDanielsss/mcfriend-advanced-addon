/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.item;
import net.minecraft.text.LiteralText;

import java.util.Comparator;
import java.util.List;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class Call
extends Item {
    private static final double SEARCH = 1024.0;
    private static final double ASIDE = 1.0;

    public Call(Item.Settings properties) {
        super(properties);
    }

    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack held = user.getStackInHand(hand);
        if (world.isClient) {
            return TypedActionResult.success(held);
        }
        List<WalkerEntity> walkers = world.getNonSpectatingEntities(WalkerEntity.class, user.getBoundingBox().expand(1024.0));
        if (walkers.isEmpty()) {
            Call.say(user, "Ходока поблизости нет — может, кусок мира не загружен");
            return TypedActionResult.fail(held);
        }
        walkers.sort(Comparator.comparingDouble(arg_0 -> ((PlayerEntity)user).squaredDistanceTo(arg_0)));
        WalkerEntity walker = (WalkerEntity)(walkers.get(0));
        int away = (int)Math.round(Math.sqrt(user.squaredDistanceTo((Entity)walker)));
        if (user.isSneaking()) {
            this.bring(world, user, walker, away);
        } else {
            this.go(world, user, walker, away);
        }
        return TypedActionResult.success(held);
    }

    private void go(World level, PlayerEntity player, WalkerEntity walker, int away) {
        ServerPlayerEntity server;
        block3: {
            block2: {
                if (!(player instanceof ServerPlayerEntity)) break block2;
                server = (ServerPlayerEntity)player;
                if (level instanceof ServerWorld) break block3;
            }
            return;
        }
        ServerWorld world = (ServerWorld)level;
        double x = walker.getX() + 1.0;
        double z = walker.getZ();
        server.teleport(world, x, walker.getY(), z, server.getYaw(0.0f), server.getPitch(0.0f));
        this.puff(level, walker.getBlockPos());
        this.puff(level, new BlockPos((double)x, (double)walker.getY(), (double)z));
        Call.say(player, "Ты у Ходока (было " + away + " бл)");
    }

    private void bring(World level, PlayerEntity player, WalkerEntity walker, int away) {
        BlockPos where = player.getBlockPos();
        walker.stop();
        walker.requestTeleport((double)where.getX() + 0.5, where.getY(), (double)where.getZ() + 0.5);
        this.puff(level, where);
        Call.say(player, "Ходок здесь (был в " + away + " бл), приказ снят");
    }

    private void puff(World level, BlockPos where) {
        level.playSound(null, where, SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.6f, 1.4f);
    }

    private static void say(PlayerEntity player, String text) {
        player.sendMessage((Text)new LiteralText((String)("[зов] " + text)), true);
    }
}

