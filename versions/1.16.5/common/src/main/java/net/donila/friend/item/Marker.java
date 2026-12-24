/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.item;
import net.donila.friend.platform.Platform;
import net.minecraft.text.LiteralText;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.debug.RouteReport;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.move.Moves;
import net.donila.friend.move.Route;
import net.donila.friend.move.Router;
import net.donila.friend.move.Terrain;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.donila.friend.net.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

public class Marker
extends Item {
    private static final int MAX_POINTS = 16;
    public static final int CHANNEL = 2;
    private static final Map<UUID, List<BlockPos>> POINTS = new HashMap<UUID, List<BlockPos>>();

    public Marker(Item.Settings properties) {
        super(properties);
    }

    public ActionResult useOnBlock(ItemUsageContext context) {
        if (context.getWorld().isClient) {
            return ActionResult.SUCCESS;
        }
        PlayerEntity player = context.getPlayer();
        if (player == null) {
            return ActionResult.PASS;
        }
        BlockPos spot = Terrain.footing((BlockView)context.getWorld(), context.getBlockPos().offset(context.getSide()), 1.8);
        return player.isSneaking() ? this.finish(player) : this.add(player, spot);
    }

    private ActionResult add(PlayerEntity player, BlockPos spot) {
        List points = POINTS.computeIfAbsent(player.getUuid(), id -> new ArrayList());
        if (points.size() >= 16) {
            Marker.say(player, "Точек уже 16. Заверши шифтом");
            return ActionResult.FAIL;
        }
        points.add(spot);
        Marker.draw(player, points);
        Marker.say(player, "Точка " + points.size() + ": " + spot.toShortString() + " (шифт — закончить)");
        return ActionResult.CONSUME;
    }

    private ActionResult finish(PlayerEntity player) {
        List<BlockPos> points = POINTS.remove(player.getUuid());
        if (points == null || points.isEmpty()) {
            Marker.say(player, "Разметка пуста");
            return ActionResult.FAIL;
        }
        if (points.size() < 2) {
            Marker.say(player, "Нужно хотя бы две точки");
            Marker.draw(player, List.of());
            return ActionResult.FAIL;
        }
        Marker.report(player, points);
        Marker.say(player, "Разметка из " + points.size() + " точек — разбор в логе");
        return ActionResult.CONSUME;
    }

    private static void report(PlayerEntity player, List<BlockPos> points) {
        Moves.Body body = WalkerEntity.defaultBody().jumping();
        McFriend.LOGGER.info("=== РАЗМЕТКА ЧЕЛОВЕКА: {} точек ===", points.size());
        for (int i = 0; i < points.size(); ++i) {
            McFriend.LOGGER.info("точка {}: {}", (i + 1), points.get(i).toShortString());
        }
        McFriend.LOGGER.info("--- проверка по отрезкам ---");
        int passed = 0;
        double total = 0.0;
        int i = 0;
        while (i + 1 < points.size()) {
            BlockPos from = points.get(i);
            BlockPos to = points.get(i + 1);
            Route leg = Router.find((BlockView)player.getEntityWorld(), from, to, body);
            if (leg.reached()) {
                ++passed;
                total += leg.cost();
            }
            McFriend.LOGGER.info("отрезок {} ({} -> {}): {} | {} ходов, цена {}, клеток {}", new Object[]{i + 1, from.toShortString(), to.toShortString(), leg.why(), leg.size(), String.format("%.1f", leg.cost()), leg.visited()});
            ++i;
        }
        int legs = points.size() - 1;
        McFriend.LOGGER.info("ИТОГ РАЗМЕТКИ: прошло {} отрезков из {}, суммарная цена {} тиков", new Object[]{passed, legs, String.format("%.1f", total)});
        if (passed == legs) {
            McFriend.LOGGER.info("ВЫВОД: по частям дорога есть вся. Значит целиком её не находит сам ПОИСК, а не мир.");
        } else {
            McFriend.LOGGER.info("ВЫВОД: {} отрезков не проходятся и по отдельности. Значит дело в каталоге ходов, а не в поиске.", (legs - passed));
        }
    }

    private static void draw(PlayerEntity player, List<BlockPos> points) {
        if (!(player instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity server = (ServerPlayerEntity)player;
        Platform.get().sendToPlayer((ServerPlayerEntity)server, (CustomPayload)new RouteReport(player.getEntityId(), List.copyOf(points), List.of(), -1, null, 2));
    }

    private static void say(PlayerEntity player, String text) {
        player.sendMessage((Text)new LiteralText((String)("[разметка] " + text)), true);
    }
}

