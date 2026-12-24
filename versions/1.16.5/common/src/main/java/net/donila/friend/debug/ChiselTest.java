/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;
import net.donila.friend.platform.Platform;
import net.minecraft.text.LiteralText;

import java.util.HashMap;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.debug.ChiselMode;
import net.donila.friend.move.Breaking;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.donila.friend.net.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public final class ChiselTest {
    private static boolean measuring;
    private static final Map<String, Long> STARTED;
    private static final Item[] SAMPLE;

    private ChiselTest() {
    }

    public static boolean measuring() {
        return measuring;
    }

    public static boolean toggle(PlayerEntity player) {
        measuring = !measuring;
        STARTED.clear();
        ChiselTest.say(player, measuring ? "зубило: замер включён — бей блоки чем угодно" : "зубило: замер выключен");
        if (player instanceof ServerPlayerEntity) {
            ServerPlayerEntity server = (ServerPlayerEntity)player;
            Platform.get().sendToPlayer((ServerPlayerEntity)server, (CustomPayload)new ChiselMode(measuring));
        }
        return measuring;
    }

    private static void tell(PlayerEntity player, String line) {
        McFriend.LOGGER.info(line);
        player.sendMessage((Text)new LiteralText((String)line), false);
    }

    private static void say(PlayerEntity player, String text) {
        player.sendMessage((Text)new LiteralText((String)("[" + text + "]")), true);
    }

    private static String key(PlayerEntity player, BlockPos pos) {
        return String.valueOf(player.getUuid()) + "@" + pos.asLong();
    }

    public static void began(PlayerEntity player, World level, BlockPos pos) {
        if (!measuring || level.isClient) {
            return;
        }
        STARTED.put(ChiselTest.key(player, pos), level.getTime());
    }

    public static void broke(PlayerEntity player, World level, BlockPos pos, BlockState state) {
        if (!measuring || level.isClient) {
            return;
        }
        Long began = STARTED.remove(ChiselTest.key(player, pos));
        ItemStack tool = player.getMainHandStack();
        double hardness = state.getHardness((BlockView)level, pos);
        double speed = tool.isEmpty() ? 1.0 : (double)tool.getMiningSpeedMultiplier(state);
        boolean needs = state.isToolRequired();
        boolean fits = !needs || !tool.isEmpty() && tool.isSuitableFor(state);
        double predicted = Breaking.ticks((BlockView)level, pos, state, (LivingEntity)player);
        long actual = began == null ? -1L : level.getTime() - began;
        ChiselTest.tell(player, String.format("=== %s · %s ===", state.getBlock().getName().getString(), tool.isEmpty() ? "рукой" : tool.getName().getString()));
        double bonus = 1.0;
        ChiselTest.tell(player, String.format("прочность %.2f | скорость предмета %.1f%s | требует инструмент: %s | годится: %s", hardness, speed, bonus > 0.0 ? String.format(" + %.0f за чары", bonus) : "", needs ? "да" : "нет", fits ? "да" : "НЕТ, делитель штрафной"));
        if (predicted >= 1000000.0) {
            ChiselTest.tell(player, "ПРЕДСКАЗАНО: сломать нельзя");
        } else if (actual < 0L) {
            ChiselTest.tell(player, String.format("ПРЕДСКАЗАНО %.2f тиков | начало удара не поймано", predicted));
        } else {
            double off = (double)actual - predicted;
            ChiselTest.tell(player, String.format("ПРЕДСКАЗАНО %.2f | вышло %d | расхождение %+.2f (%s)", predicted, actual, off, predicted < 0.01 ? "мгновенный" : String.format("%+.0f%%", off / predicted * 100.0)));
        }
        ChiselTest.table(player, level, pos, state);
    }

    private static void table(PlayerEntity player, World level, BlockPos pos, BlockState state) {
        ChiselTest.tell(player, "--- чем ломать этот блок ---");
        for (Item item : SAMPLE) {
            ItemStack stack = item == null ? ItemStack.EMPTY : new ItemStack((ItemConvertible)item);
            double t = Breaking.ticks((BlockView)level, pos, state, stack);
            ChiselTest.tell(player, String.format("%-20s %s", item == null ? "рукой" : stack.getName().getString(), t >= 1000000.0 ? "нельзя" : String.format("%7.2f тика = %.2f сек", t, t / 20.0)));
        }
    }

    static {
        STARTED = new HashMap<String, Long>();
        SAMPLE = new Item[]{null, Items.WOODEN_PICKAXE, Items.STONE_PICKAXE, Items.IRON_PICKAXE, Items.DIAMOND_PICKAXE, Items.NETHERITE_PICKAXE, Items.DIAMOND_SHOVEL, Items.DIAMOND_AXE};
    }
}

