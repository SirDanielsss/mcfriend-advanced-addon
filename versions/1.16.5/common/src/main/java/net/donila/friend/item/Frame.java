/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.item;
import net.donila.friend.platform.Platform;
import net.minecraft.text.LiteralText;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.debug.BoxReport;
import net.donila.friend.debug.Cut;
import net.donila.friend.item.ModItems;
import net.donila.friend.move.Moves;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.donila.friend.net.CustomPayload;
import net.minecraft.util.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class Frame
extends Item {
    private static final Map<UUID, BlockPos[]> BOXES = new HashMap<UUID, BlockPos[]>();

    public Frame(Item.Settings properties) {
        super(properties);
    }

    public ActionResult useOnBlock(ItemUsageContext context) {
        PlayerEntity player = context.getPlayer();
        if (context.getWorld().isClient || !(player instanceof ServerPlayerEntity)) {
            return ActionResult.SUCCESS;
        }
        ServerPlayerEntity server = (ServerPlayerEntity)player;
        if (player.isSneaking()) {
            BOXES.remove(player.getUuid());
            Frame.show(server);
            Frame.say(server, "выделение сброшено");
            return ActionResult.CONSUME;
        }
        BlockPos[] box = BOXES.computeIfAbsent(player.getUuid(), key -> new BlockPos[2]);
        BlockPos at = context.getBlockPos();
        if (box[0] == null || box[1] != null) {
            box[0] = at;
            box[1] = null;
            Frame.say(server, "угол A: " + at.toShortString());
        } else {
            box[1] = at;
            Frame.say(server, String.format("угол B: %s · коробка %s", at.toShortString(), Frame.size(box[0], box[1])));
        }
        Frame.show(server);
        return ActionResult.CONSUME;
    }

    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack held = user.getStackInHand(hand);
        if (world.isClient || !(user instanceof ServerPlayerEntity)) {
            return TypedActionResult.success(held);
        }
        ServerPlayerEntity server = (ServerPlayerEntity)user;
        this.save(server);
        return TypedActionResult.consume(held);
    }

    private void save(ServerPlayerEntity player) {
        BlockPos[] box = BOXES.get(player.getUuid());
        if (box == null || box[0] == null || box[1] == null) {
            Frame.say(player, "сперва обведи область: два тычка по блокам");
            return;
        }
        BlockPos[] pair = ModItems.Wand.lastPair((PlayerEntity)player);
        if (pair == null) {
            Frame.say(player, "сперва проложи маршрут Указкой: шифт-тычок начало, шифт-тычок конец");
            return;
        }
        long cells = Cut.cells(box[0], box[1]);
        if (cells > 2000000L) {
            Frame.say(player, String.format("коробка великовата: %d клеток, больше %d нельзя", cells, 2000000L));
            return;
        }
        if (!Frame.inside(box, pair[0]) || !Frame.inside(box, pair[1])) {
            Frame.say(player, "начало или цель вне рамки — расширь её");
            return;
        }
        Moves.Body body = ModItems.Wand.bodyFor((PlayerEntity)player, true);
        String tool = player.getOffHandStack().isEmpty() ? "" : Registry.ITEM.getId(player.getOffHandStack().getItem()).toString();
        String name = "срез-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("MM-dd-HH-mm-ss"));
        try {
            Cut.Done done = Cut.write(player.getEntityWorld(), box[0], box[1], pair[0], pair[1], body, tool, name);
            Frame.say(player, String.format("записано: %s · %d блоков из %d клеток", done.name(), done.blocks(), done.cells()));
            McFriend.LOGGER.info("Рамка: записан срез {} — {} блоков, коробка {} клеток, начало {}, цель {}", new Object[]{done.name(), done.blocks(), done.cells(), pair[0].toShortString(), pair[1].toShortString()});
        }
        catch (IOException problem) {
            Frame.say(player, "не записалось: " + problem.getMessage());
            McFriend.LOGGER.warn("Рамка: не записалось", (Throwable)problem);
        }
    }

    private static boolean inside(BlockPos[] box, BlockPos at) {
        return at.getX() >= Math.min(box[0].getX(), box[1].getX()) && at.getX() <= Math.max(box[0].getX(), box[1].getX()) && at.getY() >= Math.min(box[0].getY(), box[1].getY()) && at.getY() <= Math.max(box[0].getY(), box[1].getY()) && at.getZ() >= Math.min(box[0].getZ(), box[1].getZ()) && at.getZ() <= Math.max(box[0].getZ(), box[1].getZ());
    }

    private static String size(BlockPos a, BlockPos b) {
        return String.format("%d×%d×%d = %d клеток", Math.abs(a.getX() - b.getX()) + 1, Math.abs(a.getY() - b.getY()) + 1, Math.abs(a.getZ() - b.getZ()) + 1, Cut.cells(a, b));
    }

    private static void show(ServerPlayerEntity player) {
        BlockPos[] box = BOXES.get(player.getUuid());
        BoxReport report = box == null ? BoxReport.none() : new BoxReport(box[0] != null, box[0] == null ? BlockPos.ORIGIN : box[0], box[1] != null, box[1] == null ? BlockPos.ORIGIN : box[1]);
        Platform.get().sendToPlayer((ServerPlayerEntity)player, (CustomPayload)report);
    }

    private static void say(ServerPlayerEntity player, String text) {
        player.sendMessage((Text)new LiteralText((String)("[рамка] " + text)), true);
    }
}

