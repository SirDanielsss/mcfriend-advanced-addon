package net.donila.friend.debug;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.OwnMine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.block.state.BlockState;

final class SceneRecording {
    private static final int ASIDE_X = 18;
    private static final int ASIDE_Z = 14;
    private static final int DOWN = 6;
    private static final int UP = 32;
    private static int scene;
    private static Writer file;
    private static BlockPos corner2;
    private static int dx;
    private static int dy;
    private static int dz;
    private static char[] was;
    private static int banWas = -1;
    private static long began;

    private SceneRecording() {
    }

    static void began2(ServerLevel world3, BoryaEntity b) {
        String path = System.getenv("SAM_ZAPIS");
        if (path != null && !path.isBlank()) {
            closes2();
            scene++;

            try {
                Path whereTo = Path.of(path.trim() + "-" + scene + ".jsonl");
                if (whereTo.getParent() != null) {
                    Files.createDirectories(whereTo.getParent());
                }

                file = Files.newBufferedWriter(whereTo, StandardCharsets.UTF_8);
            } catch (IOException e) {
                McFriend.LOGGER.warn("ПРОВЕРКА | запись сцены: файл {} не открыть: {}", path, e.toString());
                file = null;
                return;
            }

            BlockPos ya = b.blockPosition();
            corner2 = new BlockPos(ya.getX() - 18, ya.getY() - 6, ya.getZ() - 14);
            dx = 37;
            dy = 39;
            dz = 29;
            was = new char[dx * dy * dz];
            banWas = -1;
            began = world3.getGameTime();
            lines(
                String.format(
                    Locale.ROOT,
                    "{\"вид\":\"шапка\",\"угол\":[%d,%d,%d],\"размер\":[%d,%d,%d],\"z\":%d}",
                    corner2.getX(),
                    corner2.getY(),
                    corner2.getZ(),
                    dx,
                    dy,
                    dz,
                    ya.getZ()
                )
            );
            block2(world3, b, true);
            McFriend.LOGGER.info("ПРОВЕРКА | запись сцены {} начата: коробка от {} размером {}×{}×{}", new Object[]{scene, corner2.toShortString(), dx, dy, dz});
            Check.wait2(who2 -> {
                tick(world3, who2);
                return false;
            }, who2 -> {});
        }
    }

    private static void tick(ServerLevel world3, BoryaEntity b) {
        if (file != null) {
            long t = world3.getGameTime() - began;
            if (t % 2L == 0L) {
                if (t % 4L == 0L) {
                    block2(world3, b, false);
                    ban(b, t);
                }

                StringBuilder with = new StringBuilder(160);
                with.append(
                    String.format(
                        Locale.ROOT,
                        "{\"вид\":\"кадр\",\"t\":%d,\"б\":[%.2f,%.2f,%.2f],\"hp\":%.0f,\"дело\":\"%s\",\"злые\":[",
                        t,
                        b.getX(),
                        b.getY(),
                        b.getZ(),
                        b.getHealth(),
                        b.tasks().now().replace("\\", "/").replace("\"", "'")
                    )
                );
                boolean first = true;

                for (Mob m : world3.getEntitiesOfClass(Mob.class, b.getBoundingBox().inflate(48.0), who2 -> who2 instanceof Enemy && who2.isAlive())) {
                    with.append(first ? "" : ",")
                        .append(
                            String.format(
                                Locale.ROOT, "[%.2f,%.2f,%.2f,\"%s\"]", m.getX(), m.getY(), m.getZ(), BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).getPath()
                            )
                        );
                    first = false;
                }

                lines(with.append("]}").toString());
            }
        }
    }

    private static void block2(ServerLevel world3, BoryaEntity b, boolean all) {
        Set<BlockPos> wall2 = new HashSet<>(b.ownMine().wall2());
        StringBuilder with = new StringBuilder();
        MutableBlockPos toward = new MutableBlockPos();
        int i = 0;

        for (int z = 0; z < dz; z++) {
            for (int y = 0; y < dy; y++) {
                for (int x = 0; x < dx; i++) {
                    toward.set(corner2.getX() + x, corner2.getY() + y, corner2.getZ() + z);
                    BlockState block = world3.getBlockState(toward);
                    char sign = (char)(wall2.contains(toward) && !block.isAir()
                        ? 87
                        : (!block.getFluidState().isEmpty() ? 126 : (block.getCollisionShape(world3, toward).isEmpty() ? 46 : 35)));
                    if (all) {
                        was[i] = sign;
                    } else if (was[i] != sign) {
                        was[i] = sign;
                        with.append(with.length() == 0 ? "" : ",").append("[").append(i).append(",\"").append(sign).append("\"]");
                    }

                    x++;
                }
            }
        }

        if (all) {
            lines("{\"вид\":\"блоки\",\"t\":0,\"все\":\"" + new String(was) + "\"}");
        } else if (with.length() > 0) {
            lines("{\"вид\":\"блоки\",\"t\":" + (world3.getGameTime() - began) + ",\"смена\":[" + with + "]}");
        }
    }

    private static void ban(BoryaEntity b, long t) {
        OwnMine sh = b.ownMine();
        int now2 = sh.notDig().size();
        if (now2 != banWas) {
            banWas = now2;
            StringBuilder with = new StringBuilder();

            for (BlockPos toward : sh.notDig()) {
                int x = toward.getX() - corner2.getX();
                int y = toward.getY() - corner2.getY();
                int z = toward.getZ() - corner2.getZ();
                if (x >= 0 && x < dx && y >= 0 && y < dy && z >= 0 && z < dz) {
                    with.append(with.length() == 0 ? "" : ",").append(z * dx * dy + y * dx + x);
                }
            }

            lines("{\"вид\":\"запреты\",\"t\":" + t + ",\"всего\":" + now2 + ",\"клетки\":[" + with + "]}");
        }
    }

    private static void lines(String what) {
        try {
            file.write(what);
            file.write(10);
            file.flush();
        } catch (IOException e) {
            McFriend.LOGGER.warn("ПРОВЕРКА | запись сцены: не пишется: {}", e.toString());
            closes2();
        }
    }

    private static void closes2() {
        if (file != null) {
            try {
                file.close();
            } catch (IOException var1) {
            }

            file = null;
        }
    }
}
