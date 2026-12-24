package net.donila.friend.item;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;
import net.donila.friend.McFriend;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class Stamp extends Item {
    private static final Path FOLDER = Path.of("Z:/polygon/следы");
    private static final Map<UUID, Integer> PICKED = new HashMap<>();
    private static final int MAX_BLOCKS = 20000;

    public Stamp(Properties properties) {
        super(properties);
    }

    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (!level.isClientSide && player != null) {
            List<Path> worlds = worlds(player);
            if (worlds.isEmpty()) {
                return InteractionResult.SUCCESS;
            } else if (player.isShiftKeyDown()) {
                next(player, worlds);
                return InteractionResult.SUCCESS;
            } else {
                this.put(level, player, worlds.get(pick(player, worlds)), context.getClickedPos().above());
                return InteractionResult.SUCCESS;
            }
        } else {
            return InteractionResult.SUCCESS;
        }
    }

    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        ItemStack held = user.getItemInHand(hand);
        if (world.isClientSide) {
            return InteractionResultHolder.success(held);
        }

        List<Path> worlds = worlds(user);
        if (worlds.isEmpty()) {
            return InteractionResultHolder.success(held);
        }

        int now = pick(user, worlds);
        say(user, "Оттиск. Выбран: " + name(worlds.get(now)), ChatFormatting.GOLD);

        for (int i = 0; i < worlds.size(); i++) {
            say(user, (i == now ? "  > " : "    ") + name(worlds.get(i)), i == now ? ChatFormatting.YELLOW : ChatFormatting.GRAY);
        }

        say(user, "тычок по блоку — поставить, шифт-тычок — следующий", ChatFormatting.DARK_GRAY);
        return InteractionResultHolder.success(held);
    }

    private void put(Level level, Player player, Path file, BlockPos where) {
        JsonObject root;
        try {
            root = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException e) {
            say(player, "не прочёлся файл: " + e.getMessage(), ChatFormatting.RED);
            return;
        }

        JsonArray blocks = root.getAsJsonObject("мир").getAsJsonArray("блоки");
        if (blocks.size() > 20000) {
            say(player, "слишком большой мир: " + blocks.size() + " блоков, предел 20000", ChatFormatting.RED);
        } else {
            int lowX = Integer.MAX_VALUE;
            int lowY = Integer.MAX_VALUE;
            int lowZ = Integer.MAX_VALUE;

            for (JsonElement each : blocks) {
                JsonArray at = each.getAsJsonObject().getAsJsonArray("м");
                lowX = Math.min(lowX, at.get(0).getAsInt());
                lowY = Math.min(lowY, at.get(1).getAsInt());
                lowZ = Math.min(lowZ, at.get(2).getAsInt());
            }

            int shiftX = where.getX() - lowX;
            int shiftY = where.getY() - lowY;
            int shiftZ = where.getZ() - lowZ;
            int placed = 0;
            int failed = 0;

            for (JsonElement each : blocks) {
                JsonObject block = each.getAsJsonObject();
                JsonArray at = block.getAsJsonArray("м");
                BlockPos to = new BlockPos(at.get(0).getAsInt() + shiftX, at.get(1).getAsInt() + shiftY, at.get(2).getAsInt() + shiftZ);
                BlockState state = state(block);
                if (state == null) {
                    failed++;
                } else {
                    level.setBlock(to, state, 3);
                    placed++;
                }
            }

            mark(level, root, "старт", shiftX, shiftY, shiftZ, Blocks.LIME_STAINED_GLASS);
            mark(level, root, "цель", shiftX, shiftY, shiftZ, Blocks.RED_STAINED_GLASS);
            say(player, "Поставлен «" + name(file) + "»: блоков " + placed + (failed > 0 ? ", не понял " + failed : ""), ChatFormatting.GREEN);
            say(player, "зелёный столбик — начало, красный — цель", ChatFormatting.GRAY);
            McFriend.LOGGER.info("Оттиск: {} — {} блоков в {}", new Object[]{name(file), placed, where});
        }
    }

    private static BlockState state(JsonObject block) {
        if (block.has("состояние")) {
            try {
                return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), block.get("состояние").getAsString(), false).blockState();
            } catch (Exception e) {
                return null;
            }
        } else {
            if (!block.has("id")) {
                return null;
            }

            Optional<Block> found = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(block.get("id").getAsString()));
            return found.<BlockState>map(Block::defaultBlockState).orElse(null);
        }
    }

    private static void mark(Level level, JsonObject root, String which, int shiftX, int shiftY, int shiftZ, Block glass) {
        JsonObject search = root.getAsJsonObject("поиск");
        if (search != null && search.has(which)) {
            JsonArray at = search.getAsJsonArray(which);
            BlockPos to = new BlockPos(at.get(0).getAsInt() + shiftX, at.get(1).getAsInt() + shiftY, at.get(2).getAsInt() + shiftZ);

            for (int up = 0; up < 3; up++) {
                BlockPos cell = to.above(up);
                if (level.getBlockState(cell).isAir()) {
                    level.setBlock(cell, glass.defaultBlockState(), 3);
                }
            }
        }
    }

    private static List<Path> worlds(Player player) {
        List<Path> out = new ArrayList<>();

        try (Stream<Path> list = Files.list(FOLDER)) {
            list.filter(each -> {
                String name = each.getFileName().toString();
                return name.startsWith("след-") && name.endsWith(".json");
            }).sorted().forEach(out::add);
        } catch (IOException e) {
            say(player, "не читается папка " + FOLDER + ": " + e.getMessage(), ChatFormatting.RED);
        }

        if (out.isEmpty()) {
            say(player, "в " + FOLDER + " нет ни одного следа", ChatFormatting.RED);
        }

        return out;
    }

    private static int pick(Player player, List<Path> worlds) {
        return PICKED.getOrDefault(player.getUUID(), 0) % worlds.size();
    }

    private static void next(Player player, List<Path> worlds) {
        int now = (pick(player, worlds) + 1) % worlds.size();
        PICKED.put(player.getUUID(), now);
        say(player, "Оттиск: выбран «" + name(worlds.get(now)) + "»", ChatFormatting.YELLOW);
    }

    private static String name(Path file) {
        String full = file.getFileName().toString();
        return full.substring("след-".length(), full.length() - ".json".length());
    }

    private static void say(Player player, String what, ChatFormatting colour) {
        player.displayClientMessage(Component.literal(what).withStyle(colour), false);
    }
}
