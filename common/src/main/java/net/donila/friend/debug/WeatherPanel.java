package net.donila.friend.debug;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicReference;
import net.donila.friend.platform.Platform;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.perception.Weather;
import net.donila.friend.task.RainTalk;


import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.phys.Vec3;

public final class WeatherPanel {
    private static final int LONG = 72000;
    private static final int CAST = 10;
    private static final long OLD = 3000L;
    private static boolean on;
    private static String code = "";
    private static int port;
    private static List<String> net = List.of();
    private static final AtomicReference<String> BUTTON = new AtomicReference<>();
    private static volatile String world3 = "{}";
    private static final Map<Integer, Object[]> BORYA = new ConcurrentHashMap<>();
    private static final int LIGHTNING_FAR_NO = 48;

    private WeatherPanel() {
    }

    public static void register() {
        if (Platform.get().isDevelopment()) {
            on = true;
            code = woundCode();
            Platform.get().events().serverTickEnd(WeatherPanel::tick);
        }
    }

    public static void routes(HttpServer server) {
        if (on) {
            server.createContext("/pogoda", WeatherPanel::page);
            server.createContext("/pogoda/data", WeatherPanel::data);
            server.createContext("/pogoda/set", WeatherPanel::button);
        }
    }

    public static void address(int port, List<String> net) {
        if (on) {
            port = port;
            WeatherPanel.net = List.copyOf(net);
            StringBuilder file = new StringBuilder("Окно погоды. Код: " + code + "\n\n");
            String here = "http://127.0.0.1:" + port + "/pogoda";
            McFriend.LOGGER.info("Погода, окно на этом компьютере: {}", here);
            file.append("На этом компьютере: ").append(here).append('\n');

            for (String host : net) {
                String there2 = "http://" + host + ":" + port + "/pogoda?k=" + code;
                McFriend.LOGGER.info("Погода, окно с телефона (тот же вайфай): {}", there2);
                file.append("С телефона (тот же вайфай): ").append(there2).append('\n');
            }

            try {
                Path path = Platform.get().gameDir().resolve("mcfriend").resolve("окно-погоды.txt");
                Files.createDirectories(path.getParent());
                Files.writeString(path, file.toString(), StandardCharsets.UTF_8);
            } catch (IOException trouble) {
                McFriend.LOGGER.warn("Погода: не записал окно-погоды.txt — {}", trouble.getMessage());
            }
        }
    }

    private static String woundCode() {
        try {
            Path path = Platform.get().gameDir().resolve("mcfriend").resolve("окно-погоды.txt");
            if (Files.exists(path)) {
                String first = Files.readAllLines(path, StandardCharsets.UTF_8).get(0);
                String wasThere = first.replaceAll("\\D", "");
                if (wasThere.length() == 4) {
                    return wasThere;
                }
            }
        } catch (Exception var3) {
        }

        return String.format(Locale.ROOT, "%04d", ThreadLocalRandom.current().nextInt(10000));
    }

    public static String codeWindow() {
        return code;
    }

    public static int port() {
        return port;
    }

    public static List<String> net() {
        return net;
    }

    private static void tick(MinecraftServer server) {
        ServerLevel top = server.overworld();
        String button = BUTTON.getAndSet(null);
        if (button != null) {
            pressed(top, button);
        }

        if (top.getGameTime() % 10L == 0L) {
            world3 = castWorld(top, (ServerLevelData)top.getLevelData());
        }
    }

    private static void pressed(ServerLevel top, String button) {
        if (button.startsWith("bolt-")) {
            lightning(top, Integer.parseInt(button.substring(5)));
        } else {
            switch (button) {
                case "clear":
                    top.setWeatherParameters(72000, 0, false, false);
                    Weather.imposed = null;
                    break;
                case "rain":
                    top.setWeatherParameters(0, 72000, true, false);
                    Weather.imposed = Precipitation.RAIN;
                    break;
                case "thunder":
                    top.setWeatherParameters(0, 72000, true, true);
                    Weather.imposed = Precipitation.RAIN;
                    break;
                case "snow":
                    top.setWeatherParameters(0, 72000, true, false);
                    Weather.imposed = Precipitation.SNOW;
                    break;
                case "biome":
                    Weather.imposed = null;
                    break;
                default:
                    return;
            }

            McFriend.LOGGER.info("Погода: из окна — {}", button);
        }
    }

    private static void lightning(ServerLevel world3, int far) {
        far = Mth.clamp(far, 2, 48);
        Player you = world3.players().isEmpty() ? null : (Player)world3.players().get(0);
        BoryaEntity borya = null;
        double better = Double.MAX_VALUE;

        for (Entity e : world3.getAllEntities()) {
            if (e instanceof BoryaEntity b && b.isAlive()) {
                double d3 = you == null ? 0.0 : b.distanceToSqr(you);
                if (d3 < better) {
                    better = d3;
                    borya = b;
                }
            }
        }

        if (borya == null) {
            McFriend.LOGGER.info("Погода: молния из окна — Бори в мире нет, не бью");
        } else {
            Vec3 he = borya.position();
            Vec3 away = you == null ? Vec3.ZERO : new Vec3(he.x - you.getX(), 0.0, he.z - you.getZ());
            Vec3 whereTo = he.add((away.lengthSqr() < 1.0 ? new Vec3(1.0, 0.0, 0.0) : away.normalize()).scale(far));
            int x = Mth.floor(whereTo.x);
            int z = Mth.floor(whereTo.z);
            int y = world3.getHeight(Types.MOTION_BLOCKING, x, z);
            LightningBolt hit = (LightningBolt)EntityType.LIGHTNING_BOLT.create(world3);
            if (hit != null) {
                hit.moveTo(x + 0.5, y, z + 0.5);
                hit.setVisualOnly(true);
                world3.addFreshEntity(hit);
                McFriend.LOGGER.info("Погода: молния из окна — {} блоков от Бори, в {} {} {}", new Object[]{far, x, y, z});
            }
        }
    }

    private static String castWorld(ServerLevel top, ServerLevelData data) {
        Precipitation imposed = Weather.imposed;
        int more = data.isRaining() ? data.getRainTime() : data.getClearWeatherTime();
        return String.format(
            Locale.ROOT,
            "{\"дождь\":%b,\"гроза\":%b,\"сила\":%.2f,\"силаГрозы\":%.2f,\"навязано\":%s,\"минут\":%d}",
            data.isRaining(),
            data.isThundering(),
            top.getRainLevel(1.0F),
            top.getThunderLevel(1.0F),
            Panel.quote(imposed == null ? "" : (imposed == Precipitation.SNOW ? "снег везде" : "дождь везде")),
            more / 1200
        );
    }

    public static void borya(BoryaEntity who) {
        if (on && !who.level().isClientSide && who.level().getGameTime() % 10L == 0L) {
            Weather.Summary with = who.weather().now2();
            BlockPos feet = who.blockPosition();
            BlockPos head = Weather.head(who);
            boolean game = who.level().isRainingAt(feet) || who.level().isRainingAt(head);
            String biome = who.level().getBiome(feet).unwrapKey().map(toward -> toward.location().getPath()).orElse("?");
            String json = String.format(
                Locale.ROOT,
                "{\"кто\":%d,\"словами\":%s,\"что\":%s,\"где\":%s,\"чем\":%s,\"даль\":%.0f,\"биом\":%s,\"игра\":%b,\"мокрый\":%b,\"уровень\":%d,\"укрытие\":%s,\"x\":%d,\"y\":%d,\"z\":%d}",
                who.getId(),
                Panel.quote(with.word()),
                Panel.quote(with.what().word2),
                Panel.quote(with.where().word2),
                Panel.quote(with.than().word2),
                with.far(),
                Panel.quote(biome),
                game,
                who.water().wet3(),
                who.water().levelN(),
                Panel.quote(who.sheltered2().word()),
                feet.getX(),
                feet.getY(),
                feet.getZ()
            );
            BORYA.put(who.getId(), new Object[]{System.currentTimeMillis(), json});
        }
    }

    private static boolean own(HttpExchange exchange) {
        InetAddress fromWhere = exchange.getRemoteAddress().getAddress();
        if (fromWhere != null && fromWhere.isLoopbackAddress()) {
            return true;
        }

        String request = exchange.getRequestURI().getRawQuery();
        return request != null && request.matches("(.*&)?k=" + code + "(&.*)?");
    }

    private static void page(HttpExchange exchange) throws IOException {
        if (!"/pogoda".equals(exchange.getRequestURI().getPath()) && !"/pogoda/".equals(exchange.getRequestURI().getPath())) {
            fromGive(exchange, 404, "text/plain; charset=utf-8", "нет такого".getBytes(StandardCharsets.UTF_8));
        } else if (!own(exchange)) {
            fromGive(exchange, 403, "text/plain; charset=utf-8", "нужен код: ?k=…".getBytes(StandardCharsets.UTF_8));
        } else {
            try (InputStream in = WeatherPanel.class.getClassLoader().getResourceAsStream("assets/mcfriend/weather.html")) {
                if (in == null) {
                    fromGive(exchange, 404, "text/plain; charset=utf-8", "weather.html не нашлась".getBytes(StandardCharsets.UTF_8));
                    return;
                }

                fromGive(exchange, 200, "text/html; charset=utf-8", in.readAllBytes());
            }
        }
    }

    private static void data(HttpExchange exchange) throws IOException {
        if (!own(exchange)) {
            fromGive(exchange, 403, "text/plain; charset=utf-8", "нужен код".getBytes(StandardCharsets.UTF_8));
        } else {
            long now2 = System.currentTimeMillis();
            StringBuilder json = new StringBuilder("{\"мир\":").append(world3).append(",\"бори\":[");
            boolean first = true;

            for (Object[] snapshot : BORYA.values()) {
                if (now2 - (Long)snapshot[0] <= 3000L) {
                    json.append(first ? "" : ",").append((String)snapshot[1]);
                    first = false;
                }
            }

            json.append("]}");
            fromGive(exchange, 200, "application/json; charset=utf-8", json.toString().getBytes(StandardCharsets.UTF_8));
        }
    }

    private static void button(HttpExchange exchange) throws IOException {
        if (!own(exchange)) {
            fromGive(exchange, 403, "text/plain; charset=utf-8", "нужен код".getBytes(StandardCharsets.UTF_8));
        } else {
            String request = exchange.getRequestURI().getRawQuery();
            String how = "";

            for (String pair : request == null ? new String[0] : request.split("&")) {
                if (pair.startsWith("how=")) {
                    how = pair.substring(4);
                }
            }

            if ("reset".equals(how)) {
                RainTalk.reset();
                fromGive(exchange, 200, "text/plain; charset=utf-8", "ок".getBytes(StandardCharsets.UTF_8));
            } else if (!how.matches("bolt-\\d{1,2}") && !List.of("clear", "rain", "thunder", "snow", "biome").contains(how)) {
                fromGive(exchange, 400, "text/plain; charset=utf-8", "не понял кнопку".getBytes(StandardCharsets.UTF_8));
            } else {
                BUTTON.set(how);
                fromGive(exchange, 200, "text/plain; charset=utf-8", "ок".getBytes(StandardCharsets.UTF_8));
            }
        }
    }

    private static void fromGive(HttpExchange exchange, int status, String type, byte[] body) throws IOException {
        exchange.getResponseHeaders().add("Content-Type", type);
        exchange.getResponseHeaders().add("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, body.length);

        try (OutputStream out = exchange.getResponseBody()) {
            out.write(body);
        }
    }
}
