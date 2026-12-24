/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.item;
import net.minecraft.text.LiteralText;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.debug.JumpTest;
import net.donila.friend.debug.SpeedTest;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.move.Terrain;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class Gauge
extends Item {
    private static final Map<UUID, BlockPos> STARTS = new HashMap<UUID, BlockPos>();
    private static final Map<UUID, BlockPos> FINISHES = new HashMap<UUID, BlockPos>();

    public Gauge(Item.Settings properties) {
        super(properties);
    }

    public ActionResult useOnBlock(ItemUsageContext context) {
        if (context.getWorld().isClient) {
            return ActionResult.SUCCESS;
        }
        PlayerEntity playerEntity = context.getPlayer();
        if (!(playerEntity instanceof ServerPlayerEntity)) {
            return ActionResult.PASS;
        }
        ServerPlayerEntity player = (ServerPlayerEntity)playerEntity;
        BlockPos spot = Terrain.footing((BlockView)context.getWorld(), context.getBlockPos().offset(context.getSide()), 1.8);
        return player.isSneaking() ? this.begin(player) : this.mark((PlayerEntity)player, spot);
    }

    private ActionResult mark(PlayerEntity player, BlockPos spot) {
        UUID id = player.getUuid();
        if (STARTS.get(id) == null) {
            STARTS.put(id, spot);
            FINISHES.remove(id);
            Gauge.say(player, "Старт: " + spot.toShortString() + ". Теперь ткни в конец");
            return ActionResult.CONSUME;
        }
        if (FINISHES.get(id) == null) {
            FINISHES.put(id, spot);
            double length = Math.sqrt(STARTS.get(id).getSquaredDistance((Vec3i)spot));
            Gauge.say(player, "Финиш: " + spot.toShortString() + ", длина " + String.format("%.0f", length) + " бл. Шифт — поехали");
            return ActionResult.CONSUME;
        }
        STARTS.put(id, spot);
        FINISHES.remove(id);
        Gauge.say(player, "Начинаю заново. Старт: " + spot.toShortString());
        return ActionResult.CONSUME;
    }

    private ActionResult begin(ServerPlayerEntity player) {
        if (SpeedTest.running()) {
            SpeedTest.stop();
            Gauge.say((PlayerEntity)player, "Прежний замер оборван");
            return ActionResult.CONSUME;
        }
        BlockPos start = STARTS.get(player.getUuid());
        BlockPos finish = FINISHES.get(player.getUuid());
        if (start == null || finish == null) {
            Gauge.say((PlayerEntity)player, "Нужны обе точки: ткни в начало, потом в конец");
            return ActionResult.FAIL;
        }
        SpeedTest.start(player, start, finish);
        return ActionResult.CONSUME;
    }

    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack held = user.getStackInHand(hand);
        if (world.isClient || !(user instanceof ServerPlayerEntity)) {
            return TypedActionResult.success(held);
        }
        ServerPlayerEntity server = (ServerPlayerEntity)user;
        if (user.isSneaking()) {
            WalkerEntity.tracing = !WalkerEntity.tracing;
            Gauge.say(user, WalkerEntity.tracing ? "След включён — теперь каждый тик пишется в лог" : "След выключен");
            return TypedActionResult.consume(held);
        }
        if (JumpTest.running()) {
            JumpTest.stop();
            Gauge.say(user, "Прежний замер прыжка оборван");
            return TypedActionResult.consume(held);
        }
        BlockPos start = STARTS.get(user.getUuid());
        BlockPos line = FINISHES.get(user.getUuid());
        if (start == null || line == null) {
            Gauge.say(user, "Нужны обе точки: начало разбега и черта, с которой прыгать");
            return TypedActionResult.fail(held);
        }
        JumpTest.start(server, start, line);
        return TypedActionResult.consume(held);
    }

    private static void say(PlayerEntity player, String text) {
        player.sendMessage((Text)new LiteralText((String)("[мерка] " + text)), true);
    }
}

