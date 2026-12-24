/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import net.donila.friend.move.Moves;
import net.minecraft.block.BlockState;
import net.minecraft.command.argument.BlockArgumentParser;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class Cut {
    private static final Path FOLDER = Path.of("Z:/polygon/срезы", new String[0]);
    public static final long MAX_CELLS = 2000000L;

    private Cut() {
    }

    public static Done write(World level, BlockPos a, BlockPos b, BlockPos start, BlockPos goal, Moves.Body body, String tool, String name) throws IOException {
        BlockPos low = new BlockPos(Math.min(a.getX(), b.getX()), Math.min(a.getY(), b.getY()), Math.min(a.getZ(), b.getZ()));
        BlockPos high = new BlockPos(Math.max(a.getX(), b.getX()), Math.max(a.getY(), b.getY()), Math.max(a.getZ(), b.getZ()));
        StringBuilder out = new StringBuilder(65536);
        out.append("{\n");
        out.append("  \"формат\": \"срез-из-игры\",\n");
        out.append("  \"версия\": 1,\n");
        out.append("  \"снят\": \"").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\",\n");
        out.append("  \"начало\": ").append(Cut.cell(start)).append(",\n");
        out.append("  \"цель\": ").append(Cut.cell(goal)).append(",\n");
        Cut.body(out, body, tool);
        LinkedHashMap<String, Integer> words = new LinkedHashMap<String, Integer>();
        ArrayList<String> cells = new ArrayList<String>();
        for (int x = low.getX(); x <= high.getX(); ++x) {
            for (int y = low.getY(); y <= high.getY(); ++y) {
                for (int z = low.getZ(); z <= high.getZ(); ++z) {
                    BlockPos at = new BlockPos(x, y, z);
                    BlockState state = level.getBlockState(at);
                    if (state.isAir()) continue;
                    String spec = BlockArgumentParser.stringifyBlockState((BlockState)state);
                    int index = words.computeIfAbsent(spec, key -> words.size());
                    cells.add(String.format(Locale.ROOT, "[%d,%d,%d,%d]", x, y, z, index));
                }
            }
        }
        out.append("  \"мир\": {\n");
        out.append("    \"от\": ").append(Cut.cell(low)).append(",\n");
        out.append("    \"до\": ").append(Cut.cell(high)).append(",\n");
        out.append("    \"словарь\": [");
        int written = 0;
        for (String spec : words.keySet()) {
            out.append(written++ > 0 ? ",\n      " : "\n      ").append('\"').append(spec.replace("\"", "\\\"")).append('\"');
        }
        out.append("\n    ],\n");
        out.append("    \"блоки\": [");
        for (int i = 0; i < cells.size(); ++i) {
            out.append(i > 0 ? "," : "").append(i % 8 == 0 ? "\n      " : " ").append((String)cells.get(i));
        }
        out.append("\n    ]\n");
        out.append("  }\n");
        out.append("}\n");
        Files.createDirectories(FOLDER, new FileAttribute[0]);
        String file = name + ".json";
        Files.writeString(FOLDER.resolve(file), (CharSequence)out.toString(), StandardCharsets.UTF_8, new OpenOption[0]);
        Files.writeString(FOLDER.resolve("последний.json"), (CharSequence)out.toString(), StandardCharsets.UTF_8, new OpenOption[0]);
        long total = (long)(high.getX() - low.getX() + 1) * (long)(high.getY() - low.getY() + 1) * (long)(high.getZ() - low.getZ() + 1);
        return new Done(file, cells.size(), total);
    }

    public static long cells(BlockPos a, BlockPos b) {
        return (long)(Math.abs(a.getX() - b.getX()) + 1) * (long)(Math.abs(a.getY() - b.getY()) + 1) * (long)(Math.abs(a.getZ() - b.getZ()) + 1);
    }

    private static void body(StringBuilder out, Moves.Body body, String tool) {
        out.append("  \"тело\": {\n");
        out.append(Cut.num("ценаШага", body.walkCost())).append(",\n");
        out.append(Cut.num("шаг", body.stepHeight())).append(",\n");
        out.append(Cut.num("рост", body.height())).append(",\n");
        out.append(Cut.num("ширина", body.width())).append(",\n");
        out.append(Cut.num("дольВВоздухе", body.airKeep())).append(",\n");
        out.append("    \"прыгает\": ").append(body.canJump()).append(",\n");
        out.append("    \"честнаяОпора\": ").append(body.honest()).append(",\n");
        out.append("    \"копает\": ").append(body.digging().allowed()).append(",\n");
        out.append(Cut.num("эффективность", body.digging().mining())).append(",\n");
        out.append(Cut.num("спешка", body.digging().haste())).append(",\n");
        out.append("    \"инструмент\": \"").append(tool == null ? "" : tool).append("\"\n");
        out.append("  },\n");
    }

    private static String num(String key, double value) {
        return String.format(Locale.ROOT, "    \"%s\": %.6f", key, value);
    }

    private static String cell(BlockPos pos) {
        return String.format(Locale.ROOT, "[%d, %d, %d]", pos.getX(), pos.getY(), pos.getZ());
    }

    public record Done(String name, int blocks, long cells) {
    }
}

