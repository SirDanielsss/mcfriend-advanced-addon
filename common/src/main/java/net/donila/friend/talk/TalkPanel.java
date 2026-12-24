package net.donila.friend.talk;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicReference;
import net.donila.friend.platform.Platform;
import net.donila.friend.McFriend;
import net.donila.friend.debug.SkillsPanel;
import net.donila.friend.debug.WeatherPanel;
import net.donila.friend.entity.BoryaEntity;

import net.minecraft.resources.ResourceLocation;

public final class TalkPanel {
    private static final int PORT = 7670;
    private static final int TRIES = 20;
    private static HttpServer server;
    private static int port;
    private static final AtomicReference<String[]> SAY = new AtomicReference<>();
    private static final AtomicReference<Boolean> BEHIND_ME = new AtomicReference<>();
    private static final AtomicReference<ResourceLocation> ATTENTION = new AtomicReference<>();
    private static final AtomicReference<String> FORGETS = new AtomicReference<>();
    private static final AtomicReference<String> RESET = new AtomicReference<>();
    private static volatile Map<ResourceLocation, Integer> MET = Map.of();
    private static volatile Map<ResourceLocation, Long> SILENT = Map.of();

    private TalkPanel() {
    }

    public static void take(BoryaEntity who) {
        Boolean behind = BEHIND_ME.getAndSet(null);
        if (behind != null) {
            who.flip("ходить за мной", behind);
        }

        String forgets = FORGETS.getAndSet(null);
        if (forgets != null) {
            if ("всех".equals(forgets)) {
                who.said().forgets();
            } else {
                ResourceLocation kind = ResourceLocation.tryParse(forgets);
                if (kind != null) {
                    who.said().forgets(kind);
                }
            }
        }

        String reset2 = RESET.getAndSet(null);
        if (reset2 != null) {
            ResourceLocation kind = ResourceLocation.tryParse(reset2);
            if (kind != null) {
                who.met().forgets(kind);
                who.said().forgets(kind);
                McFriend.LOGGER.info("Внимание: встречи с «{}» сброшены", kind);
            }
        }

        if (who.tickCount % 20 == 0) {
            MET = who.met().snapshot();
            SILENT = silent(who);
        }

        ResourceLocation whomGen = ATTENTION.getAndSet(null);
        if (whomGen != null) {
            who.ordered2(whomGen);
            McFriend.LOGGER.info("Внимание: велено посмотреть на «{}»", whomGen);
        }

        String[] phrase = SAY.getAndSet(null);
        if (phrase != null) {
            who.bubble().say2(phrase[0], phrase[1]);
            McFriend.LOGGER.info("Речь: Боря {} говорит «{}» голосом «{}»", new Object[]{who.getId(), phrase[0], phrase[1]});
        }
    }

    public static void start() {
        if (Platform.get().isDevelopment()) {
            for (int step = 0; step < 20 && server == null; step++) {
                try {
                    HttpServer fresh = HttpServer.create(new InetSocketAddress("0.0.0.0", 7670 + step), 0);
                    fresh.createContext("/", TalkPanel::page);
                    fresh.createContext("/сказать", TalkPanel::say);
                    fresh.createContext("/выключатель", TalkPanel::flip);
                    fresh.createContext("/живое", TalkPanel::alivePage);
                    fresh.createContext("/звери", TalkPanel::alive);
                    fresh.createContext("/внимание", TalkPanel::notice);
                    fresh.createContext("/забыть", TalkPanel::forget);
                    fresh.createContext("/сбросить-встречи", TalkPanel::resetMet);
                    WeatherPanel.routes(fresh);
                    SkillsPanel.routes(fresh);
                    fresh.setExecutor(null);
                    fresh.start();
                    server = fresh;
                    port = 7670 + step;
                } catch (IOException var2) {
                }
            }

            if (server == null) {
                McFriend.LOGGER.warn("Речь: окно не поднялось, свободного порта не нашлось");
            } else {
                McFriend.LOGGER.info("Речь, окно на этом компьютере: http://127.0.0.1:{}/", port);

                for (String host : lan()) {
                    McFriend.LOGGER.info("Речь, окно с телефона (тот же вайфай): http://{}:{}/", host, port);
                }

                WeatherPanel.address(port, lan());
                SkillsPanel.address(port, lan());
            }
        }
    }

    public static void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
        }
    }

    private static List<String> lan() {
        List<String> found = new ArrayList<>();

        try {
            for (NetworkInterface net : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (net.isUp() && !net.isLoopback()) {
                    for (InetAddress address : Collections.list(net.getInetAddresses())) {
                        if (address instanceof Inet4Address && address.isSiteLocalAddress()) {
                            found.add(address.getHostAddress());
                        }
                    }
                }
            }
        } catch (Exception var5) {
        }

        return found;
    }

    private static void page(HttpExchange exchange) throws IOException {
        page(exchange, "assets/mcfriend/talk.html");
    }

    private static void page(HttpExchange exchange, String path) throws IOException {
        byte[] body;
        try (InputStream in = TalkPanel.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null) {
                send(exchange, 404, "text/plain; charset=utf-8", "страница не нашлась".getBytes(StandardCharsets.UTF_8));
                return;
            }

            body = in.readAllBytes();
        }

        send(exchange, 200, "text/html; charset=utf-8", body);
    }

    private static void say(HttpExchange exchange) throws IOException {
        Map<String, String> exists = query(exchange);
        String what = exists.getOrDefault("что", "").trim();
        if (what.isEmpty()) {
            send(exchange, 400, "text/plain; charset=utf-8", "нечего говорить".getBytes(StandardCharsets.UTF_8));
        } else {
            SAY.set(new String[]{what, exists.getOrDefault("как", "спокойно")});
            McFriend.LOGGER.info("Речь: из окна пришло «{}»", what);
            send(exchange, 200, "text/plain; charset=utf-8", "ок".getBytes(StandardCharsets.UTF_8));
        }
    }

    private static void alivePage(HttpExchange exchange) throws IOException {
        page(exchange, "assets/mcfriend/alive.html");
    }

    private static Map<ResourceLocation, Long> silent(BoryaEntity who) {
        Map<ResourceLocation, Long> snapshot = new HashMap<>();
        long now2 = who.level().getGameTime();

        for (ResourceLocation kind : Lines.beast().keySet()) {
            long tick2 = who.said().wait2(kind, now2);
            if (tick2 > 0L) {
                snapshot.put(kind, (tick2 + 19L) / 20L);
            }
        }

        return snapshot;
    }

    private static void alive(HttpExchange exchange) throws IOException {
        StringBuilder json = new StringBuilder("[");
        boolean first = true;

        for (Entry<ResourceLocation, String> beast : Lines.beast().entrySet()) {
            ResourceLocation kind = beast.getKey();
            if (!Lines.SPLASH_IN.equals(kind) && !Lines.CLIMBED_OUT.equals(kind)) {
                boolean water = Lines.BEFORE_WATER.equals(kind);
                boolean alive = !Lines.notBeast(kind);
                boolean sky = Lines.SUN.equals(kind) || Lines.MOON.equals(kind);
                String called = water ? "Вода — у края, плюхнулся, вылез" : beast.getValue();
                int lineCount = water ? Lines.howMany(Lines.BEFORE_WATER) + Lines.howMany(Lines.SPLASH_IN) + Lines.howMany(Lines.CLIMBED_OUT) : Lines.howMany(kind);
                if (!first) {
                    json.append(',');
                }

                first = false;
                json.append("{\"вид\":\"")
                    .append(kind)
                    .append("\",\"зовут\":\"")
                    .append(inJson(called))
                    .append("\",\"группа\":\"")
                    .append(alive ? "звери" : "остальное")
                    .append("\",\"смотреть\":")
                    .append(alive || sky)
                    .append(",\"сброс\":")
                    .append(alive || sky)
                    .append(",\"реплик\":")
                    .append(lineCount)
                    .append(",\"встреч\":")
                    .append(MET.getOrDefault(kind, 0))
                    .append(",\"молчит\":")
                    .append(SILENT.getOrDefault(kind, 0L))
                    .append('}');
            }
        }

        json.append(']');
        send(exchange, 200, "application/json; charset=utf-8", json.toString().getBytes(StandardCharsets.UTF_8));
    }

    private static String inJson(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static void notice(HttpExchange exchange) throws IOException {
        String kind = query(exchange).getOrDefault("вид", "").trim();
        ResourceLocation who2 = ResourceLocation.tryParse(kind);
        if (who2 == null) {
            send(exchange, 400, "text/plain; charset=utf-8", "не тот вид".getBytes(StandardCharsets.UTF_8));
        } else {
            ATTENTION.set(who2);
            send(exchange, 200, "text/plain; charset=utf-8", "ок".getBytes(StandardCharsets.UTF_8));
        }
    }

    private static void forget(HttpExchange exchange) throws IOException {
        FORGETS.set(query(exchange).getOrDefault("вид", "всех").trim());
        send(exchange, 200, "text/plain; charset=utf-8", "ок".getBytes(StandardCharsets.UTF_8));
    }

    private static void resetMet(HttpExchange exchange) throws IOException {
        RESET.set(query(exchange).getOrDefault("вид", "").trim());
        send(exchange, 200, "text/plain; charset=utf-8", "ок".getBytes(StandardCharsets.UTF_8));
    }

    private static void flip(HttpExchange exchange) throws IOException {
        String how = query(exchange).getOrDefault("как", "0");
        BEHIND_ME.set("1".equals(how) || "да".equals(how) || "true".equals(how));
        send(exchange, 200, "text/plain; charset=utf-8", "ок".getBytes(StandardCharsets.UTF_8));
    }

    private static Map<String, String> query(HttpExchange exchange) {
        Map<String, String> exists = new HashMap<>();
        String lines = exchange.getRequestURI().getRawQuery();
        if (lines == null) {
            return exists;
        }

        for (String piece3 : lines.split("&")) {
            int sign = piece3.indexOf(61);
            if (sign > 0) {
                exists.put(
                    URLDecoder.decode(piece3.substring(0, sign), StandardCharsets.UTF_8), URLDecoder.decode(piece3.substring(sign + 1), StandardCharsets.UTF_8)
                );
            }
        }

        return exists;
    }

    private static void send(HttpExchange exchange, int code, String type, byte[] body) throws IOException {
        exchange.getResponseHeaders().add("Content-Type", type);
        exchange.getResponseHeaders().add("Cache-Control", "no-store");
        exchange.sendResponseHeaders(code, body.length);

        try (OutputStream out = exchange.getResponseBody()) {
            out.write(body);
        }
    }
}
