package net.donila.friend.debug;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.awt.Desktop;
import java.awt.Desktop.Action;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.donila.friend.platform.Platform;
import net.donila.friend.McFriend;
import net.donila.friend.task.RainTalk;


public final class Panel {
    private static final int PORT = 7654;
    private static final int TRIES = 5;
    private static HttpServer server;
    private static int port;
    private static final Map<Integer, String> snapshots = new ConcurrentHashMap<>();
    private static final ConcurrentLinkedQueue<Panel.Edit> edits = new ConcurrentLinkedQueue<>();
    private static final ConcurrentLinkedQueue<Panel.Flip> flips = new ConcurrentLinkedQueue<>();
    private static final ConcurrentLinkedQueue<Panel.Forget> forgets = new ConcurrentLinkedQueue<>();
    private static final String[] BROWSERS = new String[]{
        "C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe",
        "C:\\Program Files (x86)\\Google\\Chrome\\Application\\chrome.exe",
        System.getenv("LOCALAPPDATA") + "\\Google\\Chrome\\Application\\chrome.exe",
        "C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe",
        "C:\\Program Files\\Microsoft\\Edge\\Application\\msedge.exe",
        "chrome",
        "msedge"
    };

    private Panel() {
    }

    public static boolean running() {
        return server != null;
    }

    public static String address() {
        return "http://127.0.0.1:" + port + "/";
    }

    public static void start(boolean openBrowser) {
        if (Platform.get().isDevelopment()) {
            for (int step = 0; step < 5 && server == null; step++) {
                try {
                    HttpServer fresh = HttpServer.create(new InetSocketAddress("127.0.0.1", 7654 + step), 0);
                    fresh.createContext("/", Panel::page);
                    fresh.createContext("/данные", Panel::data);
                    fresh.createContext("/правка", Panel::edit);
                    fresh.createContext("/выключатель", Panel::flip);
                    fresh.createContext("/забыть", Panel::forget);
                    fresh.createContext("/сброс", Panel::reset);
                    fresh.setExecutor(null);
                    fresh.start();
                    server = fresh;
                    port = 7654 + step;
                } catch (IOException var3) {
                }
            }

            if (server == null) {
                McFriend.LOGGER.warn("Отладочное окно: не нашлось свободного порта, пропускаю");
            } else {
                McFriend.LOGGER.info("Отладочное окно: {}", address());
                if (openBrowser) {
                    open();
                }
            }
        }
    }

    public static void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
        }
    }

    private static void open() {
        for (String browser : BROWSERS) {
            if (browser != null) {
                boolean bare = !browser.contains("\\") && !browser.contains("/");
                if (bare || Files.isExecutable(Path.of(browser))) {
                    try {
                        new ProcessBuilder(browser, "--app=" + address(), "--window-size=780,920").start();
                        McFriend.LOGGER.info("Отладочное окно: открыл отдельным окном");
                        return;
                    } catch (Exception var7) {
                    }
                }
            }
        }

        try {
            Desktop desktop = Desktop.isDesktopSupported() ? Desktop.getDesktop() : null;
            if (desktop != null && desktop.isSupported(Action.BROWSE)) {
                desktop.browse(URI.create(address()));
                McFriend.LOGGER.info("Отладочное окно: браузера для отдельного окна не нашлось, открыл вкладкой");
                return;
            }
        } catch (Throwable var6) {
        }

        McFriend.LOGGER.info("Отладочное окно: открой сам — {}", address());
    }

    public static void publish(int who, String json) {
        snapshots.put(who, json);
    }

    public static void forget(int who) {
        snapshots.remove(who);
    }

    public static List<Panel.Edit> take(int who) {
        List<Panel.Edit> mine = null;

        for (int left = edits.size(); left > 0; left--) {
            Panel.Edit one = edits.poll();
            if (one == null) {
                break;
            }

            if (one.who() != who) {
                edits.add(one);
            } else {
                if (mine == null) {
                    mine = new ArrayList<>(1);
                }

                mine.add(one);
            }
        }

        return mine == null ? List.of() : mine;
    }

    public static List<Panel.Forget> forgets(int who) {
        List<Panel.Forget> mine = null;

        for (int left = forgets.size(); left > 0; left--) {
            Panel.Forget one = forgets.poll();
            if (one == null) {
                break;
            }

            if (one.who() != who) {
                forgets.add(one);
            } else {
                if (mine == null) {
                    mine = new ArrayList<>(1);
                }

                mine.add(one);
            }
        }

        return mine == null ? List.of() : mine;
    }

    public static List<Panel.Flip> flips(int who) {
        List<Panel.Flip> mine = null;

        for (int left = flips.size(); left > 0; left--) {
            Panel.Flip one = flips.poll();
            if (one == null) {
                break;
            }

            if (one.who() != who) {
                flips.add(one);
            } else {
                if (mine == null) {
                    mine = new ArrayList<>(1);
                }

                mine.add(one);
            }
        }

        return mine == null ? List.of() : mine;
    }

    private static void page(HttpExchange exchange) throws IOException {
        byte[] body;
        try (InputStream in = Panel.class.getClassLoader().getResourceAsStream("assets/mcfriend/panel.html")) {
            if (in == null) {
                send(exchange, 404, "text/plain; charset=utf-8", "panel.html не нашлась в моде".getBytes(StandardCharsets.UTF_8));
                return;
            }

            body = in.readAllBytes();
        }

        send(exchange, 200, "text/html; charset=utf-8", body);
    }

    private static void data(HttpExchange exchange) throws IOException {
        StringBuilder json = new StringBuilder("[");
        boolean first = true;

        for (String one : snapshots.values()) {
            if (!first) {
                json.append(',');
            }

            json.append(one);
            first = false;
        }

        json.append(']');
        send(exchange, 200, "application/json; charset=utf-8", json.toString().getBytes(StandardCharsets.UTF_8));
    }

    private static void edit(HttpExchange exchange) throws IOException {
        Map<String, String> query = parse(exchange.getRequestURI().getRawQuery());

        try {
            int who = Integer.parseInt(query.getOrDefault("кто", ""));
            String what = query.getOrDefault("что", "");
            double much = Double.parseDouble(query.getOrDefault("сколько", ""));
            if (what.isEmpty()) {
                throw new IllegalArgumentException("без имени показателя");
            }

            edits.add(new Panel.Edit(who, what, much));
            send(exchange, 200, "text/plain; charset=utf-8", "принято".getBytes(StandardCharsets.UTF_8));
        } catch (RuntimeException wrong) {
            send(exchange, 400, "text/plain; charset=utf-8", ("не понял правку: " + wrong.getMessage()).getBytes(StandardCharsets.UTF_8));
        }
    }

    private static void forget(HttpExchange exchange) throws IOException {
        Map<String, String> query = parse(exchange.getRequestURI().getRawQuery());

        try {
            int who = Integer.parseInt(query.getOrDefault("кто", ""));
            long what = Long.parseLong(query.getOrDefault("что", ""));
            forgets.add(new Panel.Forget(who, what));
            send(exchange, 200, "text/plain; charset=utf-8", "принято".getBytes(StandardCharsets.UTF_8));
        } catch (RuntimeException wrong) {
            send(exchange, 400, "text/plain; charset=utf-8", ("не понял крестик: " + wrong.getMessage()).getBytes(StandardCharsets.UTF_8));
        }
    }

    private static void flip(HttpExchange exchange) throws IOException {
        Map<String, String> query = parse(exchange.getRequestURI().getRawQuery());

        try {
            int who = Integer.parseInt(query.getOrDefault("кто", ""));
            String what = query.getOrDefault("что", "");
            String how = query.getOrDefault("как", "");
            if (what.isEmpty()) {
                throw new IllegalArgumentException("без имени выключателя");
            }

            if (!how.equals("0") && !how.equals("1")) {
                throw new IllegalArgumentException("«как» должно быть 0 или 1");
            }

            flips.add(new Panel.Flip(who, what, how.equals("1")));
            send(exchange, 200, "text/plain; charset=utf-8", "принято".getBytes(StandardCharsets.UTF_8));
        } catch (RuntimeException wrong) {
            send(exchange, 400, "text/plain; charset=utf-8", ("не понял выключатель: " + wrong.getMessage()).getBytes(StandardCharsets.UTF_8));
        }
    }

    private static void reset(HttpExchange exchange) throws IOException {
        RainTalk.reset();
        send(exchange, 200, "text/plain; charset=utf-8", "принято".getBytes(StandardCharsets.UTF_8));
    }

    private static Map<String, String> parse(String query) {
        Map<String, String> out = new HashMap<>();
        if (query != null && !query.isEmpty()) {
            for (String pair : query.split("&")) {
                int at = pair.indexOf(61);
                if (at > 0) {
                    out.put(URLDecoder.decode(pair.substring(0, at), StandardCharsets.UTF_8), URLDecoder.decode(pair.substring(at + 1), StandardCharsets.UTF_8));
                }
            }

            return out;
        } else {
            return out;
        }
    }

    private static void send(HttpExchange exchange, int code, String type, byte[] body) throws IOException {
        exchange.getResponseHeaders().add("Content-Type", type);
        exchange.getResponseHeaders().add("Cache-Control", "no-store");
        exchange.sendResponseHeaders(code, body.length);

        try (OutputStream out = exchange.getResponseBody()) {
            out.write(body);
        }
    }

    public static String quote(String raw) {
        StringBuilder out = new StringBuilder("\"");

        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            switch (c) {
                case '\t':
                    out.append("\\t");
                    break;
                case '\n':
                    out.append("\\n");
                    break;
                case '\r':
                    out.append("\\r");
                    break;
                case '"':
                    out.append("\\\"");
                    break;
                case '\\':
                    out.append("\\\\");
                    break;
                default:
                    if (c < ' ') {
                        out.append(String.format("\\u%04x", Integer.valueOf(c)));
                    } else {
                        out.append(c);
                    }
            }
        }

        return out.append('"').toString();
    }

    public record Edit(int who, String meter, double value) {
    }

    public record Flip(int who, String name, boolean on) {
    }

    public record Forget(int who, long entry) {
    }
}
