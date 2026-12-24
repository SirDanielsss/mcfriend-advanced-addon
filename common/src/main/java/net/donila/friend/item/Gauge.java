package net.donila.friend.item;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.debug.JumpTest;
import net.donila.friend.debug.SpeedTest;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.move.Terrain;
import net.minecraft.core.BlockPos;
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

public class Gauge extends Item {
    private static final Map<UUID, BlockPos> STARTS = new HashMap<>();
    private static final Map<UUID, BlockPos> FINISHES = new HashMap<>();

    public Gauge(Properties properties) {
        super(properties);
    }

    public InteractionResult useOn(UseOnContext context) {
        if (context.getLevel().isClientSide) {
            return InteractionResult.SUCCESS;
        } else if (context.getPlayer() instanceof ServerPlayer player) {
            BlockPos var4 = Terrain.footing(context.getLevel(), context.getClickedPos().relative(context.getClickedFace()), 1.8);
            return player.isShiftKeyDown() ? this.begin(player) : this.mark(player, var4);
        } else {
            return InteractionResult.PASS;
        }
    }

    private InteractionResult mark(Player player, BlockPos spot) {
        UUID id = player.getUUID();
        if (STARTS.get(id) == null) {
            STARTS.put(id, spot);
            FINISHES.remove(id);
            say(player, "Старт: " + spot.toShortString() + ". Теперь ткни в конец");
            return InteractionResult.CONSUME;
        } else if (FINISHES.get(id) == null) {
            FINISHES.put(id, spot);
            double length = Math.sqrt(STARTS.get(id).distSqr(spot));
            say(player, "Финиш: " + spot.toShortString() + ", длина " + String.format("%.0f", length) + " бл. Шифт — поехали");
            return InteractionResult.CONSUME;
        } else {
            STARTS.put(id, spot);
            FINISHES.remove(id);
            say(player, "Начинаю заново. Старт: " + spot.toShortString());
            return InteractionResult.CONSUME;
        }
    }

    private InteractionResult begin(ServerPlayer player) {
        if (SpeedTest.running()) {
            SpeedTest.stop();
            say(player, "Прежний замер оборван");
            return InteractionResult.CONSUME;
        } else {
            BlockPos start = STARTS.get(player.getUUID());
            BlockPos finish = FINISHES.get(player.getUUID());
            if (start != null && finish != null) {
                SpeedTest.start(player, start, finish);
                return InteractionResult.CONSUME;
            } else {
                say(player, "Нужны обе точки: ткни в начало, потом в конец");
                return InteractionResult.FAIL;
            }
        }
    }

    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        ItemStack held = user.getItemInHand(hand);
        if (!world.isClientSide && user instanceof ServerPlayer server) {
            if (user.isShiftKeyDown()) {
                WalkerEntity.tracing = !WalkerEntity.tracing;
                say(user, WalkerEntity.tracing ? "След включён — теперь каждый тик пишется в лог" : "След выключен");
                return InteractionResultHolder.consume(held);
            } else if (JumpTest.running()) {
                JumpTest.stop();
                say(user, "Прежний замер прыжка оборван");
                return InteractionResultHolder.consume(held);
            } else {
                BlockPos start = STARTS.get(user.getUUID());
                BlockPos line = FINISHES.get(user.getUUID());
                if (start != null && line != null) {
                    JumpTest.start(server, start, line);
                    return InteractionResultHolder.consume(held);
                } else {
                    say(user, "Нужны обе точки: начало разбега и черта, с которой прыгать");
                    return InteractionResultHolder.fail(held);
                }
            }
        } else {
            return InteractionResultHolder.success(held);
        }
    }

    private static void say(Player player, String text) {
        player.displayClientMessage(Component.literal("[мерка] " + text), true);
    }
}
