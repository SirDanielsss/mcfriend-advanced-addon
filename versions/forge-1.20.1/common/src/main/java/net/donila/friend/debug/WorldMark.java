package net.donila.friend.debug;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.stream.Stream;
import net.donila.friend.platform.Platform;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.storage.ChunkSerializer;
import net.minecraft.world.level.storage.LevelResource;

public final class WorldMark {
    static final int PIECE = 2;
    private static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    private WorldMark() {
    }

    public static Path folder() {
        return Platform.get().gameDir().resolve("mcfriend").resolve("отметки");
    }

    public static void saved(MinecraftServer server, int number) {
        long began = System.nanoTime();

        try {
            Path whereTo = folder().resolve(LocalDateTime.now().format(WHEN) + "_" + number);
            Files.createDirectories(whereTo);
            Map<ServerLevel, Set<ChunkPos>> piece2 = new LinkedHashMap<>();
            StringBuilder what = new StringBuilder();
            ServerLevel top = server.overworld();
            what.append(
                String.format(
                    Locale.ROOT,
                    "отметка %d; мир «%s», зерно %d; игровое время %d, день %d, время дня %d, %s%n",
                    number,
                    server.getWorldData().getLevelName(),
                    top.getSeed(),
                    top.getGameTime(),
                    top.getDayTime() / 24000L,
                    top.getDayTime() % 24000L,
                    top.isThundering() ? "гроза" : (top.isRaining() ? "дождь" : "ясно")
                )
            );

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                around(piece2, player.serverLevel(), player.chunkPosition());
                NbtIo.writeCompressed(player.saveWithoutId(new CompoundTag()), whereTo.resolve("ты.nbt").toFile());
                what.append(
                    String.format(
                        Locale.ROOT, "ты: %.2f %.2f %.2f, %s%n", player.getX(), player.getY(), player.getZ(), player.serverLevel().dimension().location()
                    )
                );
            }

            int struggle = 0;

            for (ServerLevel world3 : server.getAllLevels()) {
                for (BoryaEntity borya : world3.getEntities(ModEntities.BORYA, who2 -> true)) {
                    struggle++;
                    around(piece2, world3, borya.chunkPosition());
                    CompoundTag entire = borya.saveWithoutId(new CompoundTag());
                    entire.putString("id", EntityType.getKey(borya.getType()).toString());
                    NbtIo.writeCompressed(entire, whereTo.resolve("боря-" + struggle + ".nbt").toFile());
                    what.append(
                        String.format(
                            Locale.ROOT,
                            "Боря %d: %.2f %.2f %.2f, %s, дело «%s»%n",
                            struggle,
                            borya.getX(),
                            borya.getY(),
                            borya.getZ(),
                            world3.dimension().location(),
                            borya.tasks().now()
                        )
                    );
                }
            }

            int all2 = 0;

            for (Entry<ServerLevel, Set<ChunkPos>> one : piece2.entrySet()) {
                ServerLevel world3 = one.getKey();
                ListTag list2 = new ListTag();

                for (ChunkPos p : one.getValue()) {
                    LevelChunk piece3 = world3.getChunkSource().getChunkNow(p.x, p.z);
                    if (piece3 != null) {
                        list2.add(ChunkSerializer.write(world3, piece3));
                    }
                }

                CompoundTag all = new CompoundTag();
                all.putString("мир", world3.dimension().location().toString());
                all.put("куски", list2);
                NbtIo.writeCompressed(all, whereTo.resolve("куски-" + nameFile(world3) + ".nbt").toFile());
                all2 += list2.size();
                what.append(String.format(Locale.ROOT, "куски %s: %d из %d%n", world3.dimension().location(), list2.size(), one.getValue().size()));
            }

            top.getDataStorage().save();
            Path data = server.getWorldPath(LevelResource.ROOT).resolve("data");
            Path destinationData = whereTo.resolve("данные");
            Files.createDirectories(destinationData);
            if (Files.isDirectory(data)) {
                try (Stream<Path> file = Files.list(data)) {
                    for (Path f : (Iterable<Path>)file::iterator) {
                        if (f.getFileName().toString().startsWith("mcfriend_")) {
                            Files.copy(f, destinationData.resolve(f.getFileName()));
                        }
                    }
                }
            }

            Files.writeString(whereTo.resolve("что.txt"), what.toString());

            long byteName;
            try (Stream<Path> all = Files.walk(whereTo)) {
                byteName = all.filter(x$0 -> Files.isRegularFile(x$0)).mapToLong(f -> f.toFile().length()).sum();
            }

            McFriend.LOGGER
                .info(
                    "ОТМЕТКА {} | снимок мира: {} — кусков {}, Борь {}, {} КБ, {} мс",
                    new Object[]{number, whereTo.getFileName(), all2, struggle, byteName / 1024L, (System.nanoTime() - began) / 1000000L}
                );
        } catch (Exception trouble) {
            McFriend.LOGGER.warn("ОТМЕТКА {} | снимок мира не сохранился: {}", number, trouble.toString());
        }
    }

    private static void around(Map<ServerLevel, Set<ChunkPos>> piece2, ServerLevel world3, ChunkPos middle) {
        Set<ChunkPos> own = piece2.computeIfAbsent(world3, m -> new LinkedHashSet<>());

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                own.add(new ChunkPos(middle.x + dx, middle.z + dz));
            }
        }
    }

    private static String nameFile(ServerLevel world3) {
        return world3.dimension().location().toString().replace(':', '_').replace('/', '_');
    }
}
