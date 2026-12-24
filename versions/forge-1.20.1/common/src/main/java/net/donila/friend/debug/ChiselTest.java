package net.donila.friend.debug;


import net.donila.friend.item.Enchantments;import java.util.HashMap;
import java.util.Map;
import net.donila.friend.platform.Platform;
import net.donila.friend.McFriend;
import net.donila.friend.move.Breaking;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class ChiselTest {
    private static boolean measuring;
    private static final Map<String, Long> STARTED = new HashMap<>();
    private static final Item[] SAMPLE = new Item[]{
        null,
        Items.WOODEN_PICKAXE,
        Items.STONE_PICKAXE,
        Items.IRON_PICKAXE,
        Items.DIAMOND_PICKAXE,
        Items.NETHERITE_PICKAXE,
        Items.DIAMOND_SHOVEL,
        Items.DIAMOND_AXE
    };

    private ChiselTest() {
    }

    public static boolean measuring() {
        return measuring;
    }

    public static boolean toggle(Player player) {
        measuring = !measuring;
        STARTED.clear();
        say(player, measuring ? "зубило: замер включён — бей блоки чем угодно" : "зубило: замер выключен");
        if (player instanceof ServerPlayer server) {
            Platform.get().sendToPlayer(server, new ChiselMode(measuring));
        }

        return measuring;
    }

    private static void tell(Player player, String line) {
        McFriend.LOGGER.info(line);
        player.sendSystemMessage(Component.literal(line));
    }

    private static void say(Player player, String text) {
        player.displayClientMessage(Component.literal("[" + text + "]"), true);
    }

    private static String key(Player player, BlockPos pos) {
        return player.getUUID() + "@" + pos.asLong();
    }

    public static void began(Player player, Level level, BlockPos pos) {
        if (measuring && !level.isClientSide) {
            STARTED.put(key(player, pos), level.getGameTime());
        }
    }

    public static void broke(Player player, Level level, BlockPos pos, BlockState state) {
        if (measuring && !level.isClientSide) {
            Long began = STARTED.remove(key(player, pos));
            ItemStack tool = player.getMainHandItem();
            double hardness = state.getDestroySpeed(level, pos);
            double speed = tool.isEmpty() ? 1.0 : tool.getDestroySpeed(state);
            boolean needs = state.requiresCorrectToolForDrops();
            boolean fits = !needs || !tool.isEmpty() && tool.isCorrectToolForDrops(state);
            double predicted = Breaking.ticks(level, pos, state, player);
            long actual = began == null ? -1L : level.getGameTime() - began;
            tell(player, String.format("=== %s · %s ===", state.getBlock().getName().getString(), tool.isEmpty() ? "рукой" : tool.getHoverName().getString()));
            double bonus = Enchantments.efficiency(player.getMainHandItem());
            tell(
                player,
                String.format(
                    "прочность %.2f | скорость предмета %.1f%s | требует инструмент: %s | годится: %s",
                    hardness,
                    speed,
                    bonus > 0.0 ? String.format(" + %.0f за чары", bonus) : "",
                    needs ? "да" : "нет",
                    fits ? "да" : "НЕТ, делитель штрафной"
                )
            );
            if (predicted >= 1000000.0) {
                tell(player, "ПРЕДСКАЗАНО: сломать нельзя");
            } else if (actual < 0L) {
                tell(player, String.format("ПРЕДСКАЗАНО %.2f тиков | начало удара не поймано", predicted));
            } else {
                double off = actual - predicted;
                tell(
                    player,
                    String.format(
                        "ПРЕДСКАЗАНО %.2f | вышло %d | расхождение %+.2f (%s)",
                        predicted,
                        actual,
                        off,
                        predicted < 0.01 ? "мгновенный" : String.format("%+.0f%%", off / predicted * 100.0)
                    )
                );
            }

            table(player, level, pos, state);
        }
    }

    private static void table(Player player, Level level, BlockPos pos, BlockState state) {
        tell(player, "--- чем ломать этот блок ---");

        for (Item item : SAMPLE) {
            ItemStack stack = item == null ? ItemStack.EMPTY : new ItemStack(item);
            double t = Breaking.ticks(level, pos, state, stack);
            tell(
                player,
                String.format(
                    "%-20s %s",
                    item == null ? "рукой" : stack.getHoverName().getString(),
                    t >= 1000000.0 ? "нельзя" : String.format("%7.2f тика = %.2f сек", t, t / 20.0)
                )
            );
        }
    }
}
