package net.donila.friend.debug;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.platform.Platform;
import net.donila.friend.McFriend;







import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public final class PlayerTrace {
    private static final DateTimeFormatter NAME = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final Map<UUID, BufferedWriter> WRITER = new HashMap<>();

    private PlayerTrace() {
    }

    public static void register() {
        Platform.get().events().registerCommands(
                (dispatcher, registry, environment) -> dispatcher.register(
                    (LiteralArgumentBuilder)Commands.literal("record").executes(c -> {
                        ServerPlayer who2 = ((CommandSourceStack)c.getSource()).getPlayerOrException();
                        ((CommandSourceStack)c.getSource()).sendSuccess(() -> Component.literal(againKey(who2)), false);
                        return 1;
                    })
                )
            );
        Platform.get().events().serverTickEnd(PlayerTrace::tick);
        Platform.get().events().serverStopping(server -> closesAll());
        Platform.get().events().playerJoin((connection, server) -> {
            if (!WRITER.containsKey(connection.getUUID())) {
                began2(connection);
            }
        });
        Platform.get().events().playerDisconnect((connection, server) -> {
            BufferedWriter wasThere = WRITER.remove(connection.getUUID());
            if (wasThere != null) {
                closes2(wasThere);
            }
        });
        Platform.get().events().blockBroken(
                (world3, player, where, what, block) -> {
                    if (player instanceof ServerPlayer who2) {
                        lines(
                            who2,
                            String.format(
                                Locale.ROOT, "ломает %d %d %d %d %s", who2.serverLevel().getGameTime(), where.getX(), where.getY(), where.getZ(), name(what.getBlock())
                            )
                        );
                    }
                }
            );
        Platform.get().events().useBlock(
                (player, world3, hand, hit) -> {
                    if (!world3.isClientSide && player instanceof ServerPlayer who2) {
                        BlockPos where = hit.getBlockPos();
                        lines(
                            who2,
                            String.format(
                                Locale.ROOT,
                                "ставит %d %s | нажал %d %d %d %s | там %s",
                                who2.serverLevel().getGameTime(),
                                object(player.getItemInHand(hand)),
                                where.getX(),
                                where.getY(),
                                where.getZ(),
                                hit.getDirection().getName(),
                                name(world3.getBlockState(where).getBlock())
                            )
                        );
                    }

                    return InteractionResult.PASS;
                }
            );
        Platform.get().events().useItem((player, world3, hand) -> {
            if (!world3.isClientSide && player instanceof ServerPlayer who2) {
                lines(who2, String.format(Locale.ROOT, "жмёт %d %s", who2.serverLevel().getGameTime(), object(player.getItemInHand(hand))));
            }

            return InteractionResultHolder.pass(player.getItemInHand(hand));
        });
    }

    private static String againKey(ServerPlayer who2) {
        BufferedWriter wasThere = WRITER.remove(who2.getUUID());
        if (wasThere != null) {
            closes2(wasThere);
            return "Запись выключена.";
        } else {
            String file = began2(who2);
            return file.startsWith("Не вышло") ? file : "Запись включена: " + file + ". Выключить — /record.";
        }
    }

    private static String began2(ServerPlayer who2) {
        try {
            Path folder = Platform.get().gameDir().resolve("mcfriend").resolve("игрок");
            Files.createDirectories(folder);
            Path file = folder.resolve(LocalDateTime.now().format(NAME) + ".txt");
            BufferedWriter in = Files.newBufferedWriter(file, StandardCharsets.UTF_8);
            in.write(
                "# запись игрока "
                    + who2.getName().getString()
                    + ", мир "
                    + who2.serverLevel().dimension().location()
                    + ", начало "
                    + LocalDateTime.now()
                    + "\n"
            );
            WRITER.put(who2.getUUID(), in);
            McFriend.LOGGER.info("Запись игрока: {}", file);
            return file.getFileName().toString();
        } catch (IOException failure) {
            return "Не вышло завести файл записи: " + failure.getMessage();
        }
    }

    private static void tick(MinecraftServer server) {
        if (!WRITER.isEmpty() && server.getTickCount() % 2 == 0) {
            for (ServerPlayer who2 : server.getPlayerList().getPlayers()) {
                if (WRITER.containsKey(who2.getUUID())) {
                    lines(
                        who2,
                        String.format(
                            Locale.ROOT,
                            "т %d %.2f %.2f %.2f %.0f %.0f | вода %s голова %s воздух %d земля %s крадётся %s бежит %s плывёт %s | хп %.1f | %s",
                            who2.serverLevel().getGameTime(),
                            who2.getX(),
                            who2.getY(),
                            who2.getZ(),
                            who2.getYRot(),
                            who2.getXRot(),
                            yes(who2.isInWater()),
                            yes(who2.isEyeInFluid(FluidTags.WATER)),
                            who2.getAirSupply(),
                            yes(who2.onGround()),
                            yes(who2.isShiftKeyDown()),
                            yes(who2.isSprinting()),
                            yes(who2.isSwimming()),
                            who2.getHealth(),
                            object(who2.getMainHandItem())
                        )
                    );
                }
            }
        }
    }

    private static void lines(ServerPlayer who2, String text) {
        BufferedWriter in = WRITER.get(who2.getUUID());
        if (in != null) {
            try {
                in.write(LocalTime.now().format(CLOCK));
                in.write(32);
                in.write(text);
                in.write(10);
                in.flush();
            } catch (IOException failure) {
                WRITER.remove(who2.getUUID());
                closes2(in);
            }
        }
    }

    private static void closesAll() {
        for (BufferedWriter in : WRITER.values()) {
            closes2(in);
        }

        WRITER.clear();
    }

    private static void closes2(BufferedWriter in) {
        try {
            in.close();
        } catch (IOException var2) {
        }
    }

    private static String yes(boolean b) {
        return b ? "да" : "нет";
    }

    private static String name(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).getPath();
    }

    private static String object(ItemStack what) {
        return what.isEmpty() ? "пусто" : BuiltInRegistries.ITEM.getKey(what.getItem()).getPath() + "×" + what.getCount();
    }
}
