package net.donila.friend.item;

import java.util.Comparator;
import java.util.List;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class Call extends Item {
    private static final double SEARCH = 1024.0;
    private static final double ASIDE = 1.0;

    public Call(Properties properties) {
        super(properties);
    }

    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        ItemStack held = user.getItemInHand(hand);
        if (world.isClientSide) {
            return InteractionResultHolder.success(held);
        }

        List<WalkerEntity> walkers = world.getEntitiesOfClass(WalkerEntity.class, user.getBoundingBox().inflate(1024.0));
        if (walkers.isEmpty()) {
            say(user, "Ходока поблизости нет — может, кусок мира не загружен");
            return InteractionResultHolder.fail(held);
        }

        walkers.sort(Comparator.comparingDouble(user::distanceToSqr));
        WalkerEntity walker = walkers.get(0);
        int away = (int)Math.round(Math.sqrt(user.distanceToSqr(walker)));
        if (user.isShiftKeyDown()) {
            this.bring(world, user, walker, away);
        } else {
            this.go(world, user, walker, away);
        }

        return InteractionResultHolder.success(held);
    }

    private void go(Level level, Player player, WalkerEntity walker, int away) {
        if (player instanceof ServerPlayer server && level instanceof ServerLevel world) {
            double x = walker.getX() + 1.0;
            double z = walker.getZ();
            server.teleportTo(world, x, walker.getY(), z, server.getYRot(), server.getXRot());
            this.puff(level, walker.blockPosition());
            this.puff(level, BlockPos.containing(x, walker.getY(), z));
            say(player, "Ты у Ходока (было " + away + " бл)");
        }
    }

    private void bring(Level level, Player player, WalkerEntity walker, int away) {
        BlockPos where = player.blockPosition();
        walker.stop();
        walker.teleportTo(where.getX() + 0.5, where.getY(), where.getZ() + 0.5);
        this.puff(level, where);
        say(player, "Ходок здесь (был в " + away + " бл), приказ снят");
    }

    private void puff(Level level, BlockPos where) {
        level.playSound(null, where, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.6F, 1.4F);
    }

    private static void say(Player player, String text) {
        player.displayClientMessage(Component.literal("[зов] " + text), true);
    }
}
