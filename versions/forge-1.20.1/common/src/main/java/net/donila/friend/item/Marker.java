package net.donila.friend.item;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.platform.Platform;
import net.donila.friend.McFriend;
import net.donila.friend.debug.RouteReport;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.move.Moves;
import net.donila.friend.move.Route;
import net.donila.friend.move.Router;
import net.donila.friend.move.Terrain;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

public class Marker extends Item {
    private static final int MAX_POINTS = 16;
    public static final int CHANNEL = 2;
    private static final Map<UUID, List<BlockPos>> POINTS = new HashMap<>();

    public Marker(Properties properties) {
        super(properties);
    }

    public InteractionResult useOn(UseOnContext context) {
        if (context.getLevel().isClientSide) {
            return InteractionResult.SUCCESS;
        }

        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }

        BlockPos spot = Terrain.footing(context.getLevel(), context.getClickedPos().relative(context.getClickedFace()), 1.8);
        return player.isShiftKeyDown() ? this.finish(player) : this.add(player, spot);
    }

    private InteractionResult add(Player player, BlockPos spot) {
        List<BlockPos> points = POINTS.computeIfAbsent(player.getUUID(), id -> new ArrayList<>());
        if (points.size() >= 16) {
            say(player, "Точек уже 16. Заверши шифтом");
            return InteractionResult.FAIL;
        } else {
            points.add(spot);
            draw(player, points);
            say(player, "Точка " + points.size() + ": " + spot.toShortString() + " (шифт — закончить)");
            return InteractionResult.CONSUME;
        }
    }

    private InteractionResult finish(Player player) {
        List<BlockPos> points = POINTS.remove(player.getUUID());
        if (points != null && !points.isEmpty()) {
            if (points.size() < 2) {
                say(player, "Нужно хотя бы две точки");
                draw(player, List.of());
                return InteractionResult.FAIL;
            } else {
                report(player, points);
                say(player, "Разметка из " + points.size() + " точек — разбор в логе");
                return InteractionResult.CONSUME;
            }
        } else {
            say(player, "Разметка пуста");
            return InteractionResult.FAIL;
        }
    }

    private static void report(Player player, List<BlockPos> points) {
        Moves.Body body = WalkerEntity.defaultBody().jumping();
        McFriend.LOGGER.info("=== РАЗМЕТКА ЧЕЛОВЕКА: {} точек ===", points.size());

        for (int i = 0; i < points.size(); i++) {
            McFriend.LOGGER.info("точка {}: {}", i + 1, points.get(i).toShortString());
        }

        McFriend.LOGGER.info("--- проверка по отрезкам ---");
        int passed = 0;
        double total = 0.0;

        for (int i = 0; i + 1 < points.size(); i++) {
            BlockPos from = points.get(i);
            BlockPos to = points.get(i + 1);
            Route leg = Router.find(player.level(), from, to, body);
            if (leg.reached()) {
                passed++;
                total += leg.cost();
            }

            McFriend.LOGGER
                .info(
                    "отрезок {} ({} -> {}): {} | {} ходов, цена {}, клеток {}",
                    new Object[]{i + 1, from.toShortString(), to.toShortString(), leg.why(), leg.size(), String.format("%.1f", leg.cost()), leg.visited()}
                );
        }

        int legs = points.size() - 1;
        McFriend.LOGGER.info("ИТОГ РАЗМЕТКИ: прошло {} отрезков из {}, суммарная цена {} тиков", new Object[]{passed, legs, String.format("%.1f", total)});
        if (passed == legs) {
            McFriend.LOGGER.info("ВЫВОД: по частям дорога есть вся. Значит целиком её не находит сам ПОИСК, а не мир.");
        } else {
            McFriend.LOGGER.info("ВЫВОД: {} отрезков не проходятся и по отдельности. Значит дело в каталоге ходов, а не в поиске.", legs - passed);
        }
    }

    private static void draw(Player player, List<BlockPos> points) {
        if (player instanceof ServerPlayer server) {
            Platform.get().sendToPlayer(server, new RouteReport(player.getId(), List.copyOf(points), List.of(), -1, null, 2));
        }
    }

    private static void say(Player player, String text) {
        player.displayClientMessage(Component.literal("[разметка] " + text), true);
    }
}
