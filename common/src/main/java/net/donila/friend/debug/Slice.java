package net.donila.friend.debug;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.donila.friend.McFriend;
import net.donila.friend.move.Moves;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class Slice {
    private static final int WIDE = 4;
    private static final int DOWN = 2;
    private static final int UP = 5;

    private Slice() {
    }

    public static void dump(Player player, BlockPos centre) {
        Level level = player.level();
        Direction look = player.getDirection();
        boolean alongX = look.getAxis() == Axis.X;
        Map<String, String> found = new LinkedHashMap<>();
        McFriend.LOGGER.info("=== СРЕЗ вокруг {} · вдоль {} · смотришь на {} ===", new Object[]{centre.toShortString(), alongX ? "X" : "Z", side(look)});
        StringBuilder head = new StringBuilder("        ");

        for (int d = -4; d <= 4; d++) {
            head.append(String.format("%4d", (alongX ? centre.getX() : centre.getZ()) + d));
        }

        McFriend.LOGGER.info(head.toString());

        for (int y = centre.getY() + 5; y >= centre.getY() - 2; y--) {
            StringBuilder row = new StringBuilder(String.format("%6d  ", y));

            for (int d = -4; d <= 4; d++) {
                BlockPos pos = alongX ? new BlockPos(centre.getX() + d, y, centre.getZ()) : new BlockPos(centre.getX(), y, centre.getZ() + d);
                BlockState state = level.getBlockState(pos);
                String mark = mark(level, pos, state);
                if (!state.isAir()) {
                    found.putIfAbsent(mark + " " + state.getBlock().getName().getString(), describe(level, pos, state));
                }

                boolean hit = d == 0 && y == centre.getY();
                row.append(String.format(hit ? " [%s]" : "  %s ", mark));
            }

            McFriend.LOGGER.info(row.toString());
        }

        McFriend.LOGGER.info("        неподвижная ось: {} = {}", alongX ? "z" : "x", alongX ? centre.getZ() : centre.getX());
        layers(level, centre, found);
        McFriend.LOGGER.info("--- что стоит ---");

        for (Entry<String, String> e : found.entrySet()) {
            McFriend.LOGGER.info("{}  {}", e.getKey(), e.getValue());
        }

        if (found.isEmpty()) {
            McFriend.LOGGER.info("пусто, один воздух");
        }

        McFriend.LOGGER.info("--- знаки ---");
        McFriend.LOGGER.info(".  воздух    ~ проходимо, но не воздух    # полный блок");
        McFriend.LOGGER.info("=  верх 0,5..1    _ низкий, до 0,5    ^ висит сверху    T выше своей клетки");
        player.displayClientMessage(Component.literal("[срез вокруг " + centre.toShortString() + " — в логе]"), true);
    }

    private static void layers(Level level, BlockPos centre, Map<String, String> found) {
        McFriend.LOGGER.info("--- то же слоями, вид сверху ---");
        McFriend.LOGGER
            .info("столбцы: x от {} до {} · строки: z от {} до {}", new Object[]{centre.getX() - 4, centre.getX() + 4, centre.getZ() - 4, centre.getZ() + 4});

        for (int y = centre.getY() + 5; y >= centre.getY() - 2; y--) {
            McFriend.LOGGER.info("слой y={}:", y);

            for (int z = centre.getZ() - 4; z <= centre.getZ() + 4; z++) {
                StringBuilder row = new StringBuilder("  ");

                for (int x = centre.getX() - 4; x <= centre.getX() + 4; x++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    BlockState state = level.getBlockState(pos);
                    String sign = mark(level, pos, state);
                    if (!state.isAir()) {
                        found.putIfAbsent(sign + " " + state.getBlock().getName().getString(), describe(level, pos, state));
                    }

                    row.append(' ').append(sign);
                }

                McFriend.LOGGER.info(row.toString());
            }
        }
    }

    private static String mark(Level level, BlockPos pos, BlockState state) {
        if (state.isAir()) {
            return ".";
        } else {
            VoxelShape shape = state.getCollisionShape(level, pos);
            if (shape.isEmpty()) {
                return "~";
            } else {
                double top = shape.max(Axis.Y);
                double bottom = shape.min(Axis.Y);
                if (top > 1.0) {
                    return "T";
                } else if (bottom > 0.01) {
                    return "^";
                } else if (top >= 0.999) {
                    return "#";
                } else {
                    return top > 0.5 ? "=" : "_";
                }
            }
        }
    }

    private static String describe(Level level, BlockPos pos, BlockState state) {
        VoxelShape shape = state.getCollisionShape(level, pos);
        return shape.isEmpty()
            ? String.format("прочн %.2f · не держит и не мешает", state.getDestroySpeed(level, pos))
            : String.format(
                "прочн %.2f · верх %.2f · низ %.2f%s",
                state.getDestroySpeed(level, pos),
                shape.max(Axis.Y),
                shape.min(Axis.Y),
                state.getDestroySpeed(level, pos) < 0.0 ? " · НЕ СЛОМАТЬ" : ""
            );
    }

    public static String overJump(Level level, BlockPos from, BlockPos to, Moves.Body body) {
        List<BlockPos> blocked = new ArrayList<>(4);
        Moves.corridor(level, from, to, body.height(), body.width(), blocked);
        if (blocked.isEmpty()) {
            return "   коридор чист";
        }

        double price = Moves.clearing(level, from, to, body);
        StringBuilder sb = new StringBuilder();

        for (BlockPos cell : blocked) {
            sb.append(sb.length() == 0 ? "" : " · ")
                .append(level.getBlockState(cell).getBlock().getName().getString())
                .append(' ')
                .append(cell.toShortString());
        }

        return String.format(
            "   коридор: %d помех, убрать %s — %s",
            blocked.size(),
            price >= 1000000.0 ? "НЕЛЬЗЯ (не ломается или не дотянуться)" : String.format("%.1f тиков", price),
            sb
        );
    }

    private static String side(Direction look) {
        return switch (look) {
            case NORTH -> "север";
            case SOUTH -> "юг";
            case WEST -> "запад";
            default -> "восток";
        };
    }
}
