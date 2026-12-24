package net.donila.friend.face;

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
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import net.donila.friend.platform.Platform;
import net.donila.friend.McFriend;


public final class FacePanel {
    private static final int PORT = 7660;
    private static final int TRIES = 5;
    private static HttpServer server;
    private static int port;
    private static volatile Face face = Face.CALM;
    private static final AtomicLong blinks = new AtomicLong();
    private static volatile boolean watchPlayer = false;
    private static volatile boolean turnHead = true;
    private static volatile float squint = 25.0F;
    private static volatile float patience = 0.6F;
    private static volatile float headSpeed = 30.0F;
    private static volatile float headLimit = 75.0F;
    private static volatile float pitchLimit = 9.0F;
    private static volatile float blinkOnTurn = 20.0F;
    private static volatile float blinkEvery = 4.0F;
    private static volatile float doubleBlink = 15.0F;
    private static volatile float trickEvery = 11.5F;
    private static final float[] trickWeights = new float[]{30.0F, 3.0F, 9.0F, 10.0F};
    private static volatile float hurtLook = 2.0F;
    private static final byte[] PNG_MARK = new byte[]{-119, 80, 78, 71, 13, 10, 26, 10};
    private static final int SKIN_LIMIT = 1048576;

    public static boolean watchPlayer() {
        return watchPlayer;
    }

    public static boolean turnHead() {
        return turnHead;
    }

    public static float squint() {
        return squint;
    }

    public static float patience() {
        return patience;
    }

    public static float headSpeed() {
        return headSpeed;
    }

    public static float headLimit() {
        return headLimit;
    }

    public static float pitchLimit() {
        return pitchLimit;
    }

    public static float blinkOnTurn() {
        return blinkOnTurn;
    }

    public static float blinkEvery() {
        return blinkEvery;
    }

    public static float doubleBlink() {
        return doubleBlink;
    }

    public static float trickEvery() {
        return trickEvery;
    }

    public static float hurtLook() {
        return hurtLook;
    }

    public static float[] trickWeights() {
        return (float[])trickWeights.clone();
    }

    private FacePanel() {
    }

    public static Face face() {
        return face;
    }

    public static long blinkStamp() {
        return blinks.get();
    }

    public static void start() {
        if (Platform.get().isDevelopment()) {
            for (int step = 0; step < 5 && server == null; step++) {
                try {
                    HttpServer fresh = HttpServer.create(new InetSocketAddress("0.0.0.0", 7660 + step), 0);
                    fresh.createContext("/", FacePanel::page);
                    fresh.createContext("/лицо", FacePanel::read);
                    fresh.createContext("/правка", FacePanel::edit);
                    fresh.createContext("/моргнуть", FacePanel::blink);
                    fresh.createContext("/шкура", FacePanel::skinPage);
                    fresh.createContext("/шкура.png", FacePanel::skinFile);
                    fresh.setExecutor(null);
                    fresh.start();
                    server = fresh;
                    port = 7660 + step;
                } catch (IOException var2) {
                }
            }

            if (server == null) {
                McFriend.LOGGER.warn("Глаза: окно не поднялось, свободного порта не нашлось");
            } else {
                McFriend.LOGGER.info("Глаза, окно на этом компьютере: http://127.0.0.1:{}/", port);

                for (String host : lanAddresses()) {
                    McFriend.LOGGER.info("Глаза, окно с телефона (тот же вайфай): http://{}:{}/", host, port);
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

    public static List<String> lanAddresses() {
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

    public static int port() {
        return port;
    }

    public static boolean running() {
        return server != null;
    }

    private static void page(HttpExchange exchange) throws IOException {
        byte[] body;
        try (InputStream in = FacePanel.class.getClassLoader().getResourceAsStream("assets/mcfriend/peeper.html")) {
            if (in == null) {
                send(exchange, 404, "text/plain; charset=utf-8", "peeper.html не нашлась в моде".getBytes(StandardCharsets.UTF_8));
                return;
            }

            body = in.readAllBytes();
        }

        send(exchange, 200, "text/html; charset=utf-8", body);
    }

    private static void read(HttpExchange exchange) throws IOException {
        Face f = face;
        String json = "{\"px\":"
            + f.pupilX()
            + ",\"py\":"
            + f.pupilY()
            + ",\"pw\":"
            + f.pupilW()
            + ",\"ph\":"
            + f.pupilH()
            + ",\"lu\":"
            + f.leftUp()
            + ",\"lut\":"
            + f.leftUpTilt()
            + ",\"ld\":"
            + f.leftDown()
            + ",\"ldt\":"
            + f.leftDownTilt()
            + ",\"ru\":"
            + f.rightUp()
            + ",\"rut\":"
            + f.rightUpTilt()
            + ",\"rd\":"
            + f.rightDown()
            + ",\"rdt\":"
            + f.rightDownTilt()
            + ",\"ew\":"
            + f.eyeW()
            + ",\"eh\":"
            + f.eyeH()
            + ",\"gap\":"
            + f.gap()
            + ",\"bd\":"
            + f.band()
            + ",\"bp\":"
            + f.bump()
            + ",\"fl\":"
            + f.flare()
            + ",\"fh\":"
            + f.flareH()
            + ",\"rc\":"
            + f.reach()
            + ",\"lens\":"
            + f.lensPupil()
            + ",\"lp\":"
            + f.lensPad()
            + ",\"sw\":"
            + f.sweep()
            + ",\"es\":"
            + f.eyeSpeed()
            + ",\"pt\":"
            + f.pupilTime()
            + ",\"lt\":"
            + f.lidTime()
            + ",\"gf\":"
            + f.glintFrom()
            + ",\"gs\":"
            + f.glintSize()
            + ",\"gx\":"
            + f.glintX()
            + ",\"gy\":"
            + f.glintY()
            + ",\"g2\":"
            + f.glintSecond()
            + ",\"ys\":"
            + f.sway()
            + ",\"ya\":"
            + f.swayAlive()
            + ",\"yw\":"
            + f.swayWait()
            + ",\"yp\":"
            + f.swayPause()
            + ",\"yv\":"
            + f.swaySpeed()
            + ",\"yr\":"
            + f.swaySmooth()
            + ",\"tho\":"
            + f.trickHold()
            + ",\"rp\":"
            + f.rimPupil()
            + ",\"rw\":"
            + f.rimWhole()
            + ",\"te\":"
            + trickEvery
            + ",\"tw1\":"
            + trickWeights[0]
            + ",\"tw2\":"
            + trickWeights[1]
            + ",\"tw3\":"
            + trickWeights[2]
            + ",\"tw4\":"
            + trickWeights[3]
            + ",\"hl2\":"
            + hurtLook
            + ",\"hr\":"
            + f.hurtBack()
            + ",\"spread\":"
            + f.spread()
            + ",\"lift\":"
            + f.lift()
            + ",\"ahead\":"
            + f.ahead()
            + ",\"th\":"
            + f.thick()
            + ",\"watch\":"
            + watchPlayer
            + ",\"turn\":"
            + turnHead
            + ",\"sq\":"
            + squint
            + ",\"pat\":"
            + patience
            + ",\"hs\":"
            + headSpeed
            + ",\"hl\":"
            + headLimit
            + ",\"hp\":"
            + pitchLimit
            + ",\"bt\":"
            + blinkOnTurn
            + ",\"be\":"
            + blinkEvery
            + ",\"db\":"
            + doubleBlink
            + "}";
        send(exchange, 200, "application/json; charset=utf-8", json.getBytes(StandardCharsets.UTF_8));
    }

    private static void edit(HttpExchange exchange) throws IOException {
        Map<String, String> q = query(exchange);
        Face was = face;
        if (q.containsKey("watch")) {
            watchPlayer = "1".equals(q.get("watch"));
        }

        if (q.containsKey("turn")) {
            turnHead = "1".equals(q.get("turn"));
        }

        squint = num(q, "sq", squint);
        patience = num(q, "pat", patience);
        headSpeed = num(q, "hs", headSpeed);
        headLimit = num(q, "hl", headLimit);
        pitchLimit = num(q, "hp", pitchLimit);
        blinkOnTurn = num(q, "bt", blinkOnTurn);
        blinkEvery = num(q, "be", blinkEvery);
        trickEvery = num(q, "te", trickEvery);
        hurtLook = num(q, "hl2", hurtLook);

        for (int i = 0; i < trickWeights.length; i++) {
            trickWeights[i] = num(q, "tw" + (i + 1), trickWeights[i]);
        }

        doubleBlink = num(q, "db", doubleBlink);
        face = new Face(
            num(q, "px", was.pupilX()),
            num(q, "py", was.pupilY()),
            num(q, "pw", was.pupilW()),
            num(q, "ph", was.pupilH()),
            was.aiming(),
            was.aimX(),
            was.aimY(),
            was.aimZ(),
            num(q, "lu", was.leftUp()),
            num(q, "lut", was.leftUpTilt()),
            num(q, "ld", was.leftDown()),
            num(q, "ldt", was.leftDownTilt()),
            num(q, "ru", was.rightUp()),
            num(q, "rut", was.rightUpTilt()),
            num(q, "rd", was.rightDown()),
            num(q, "rdt", was.rightDownTilt()),
            num(q, "ew", was.eyeW()),
            num(q, "eh", was.eyeH()),
            num(q, "gap", was.gap()),
            num(q, "bd", was.band()),
            num(q, "bp", was.bump()),
            num(q, "fl", was.flare()),
            num(q, "fh", was.flareH()),
            num(q, "rc", was.reach()),
            q.containsKey("lens") ? "1".equals(q.get("lens")) : was.lensPupil(),
            num(q, "lp", was.lensPad()),
            num(q, "sw", was.sweep()),
            num(q, "es", was.eyeSpeed()),
            num(q, "pt", was.pupilTime()),
            num(q, "lt", was.lidTime()),
            num(q, "gf", was.glintFrom()),
            num(q, "gs", was.glintSize()),
            num(q, "gx", was.glintX()),
            num(q, "gy", was.glintY()),
            num(q, "g2", was.glintSecond()),
            was.alive(),
            num(q, "ys", was.sway()),
            num(q, "ya", was.swayAlive()),
            num(q, "yw", was.swayWait()),
            num(q, "yp", was.swayPause()),
            num(q, "yv", was.swaySpeed()),
            q.containsKey("yr") ? "1".equals(q.get("yr")) : was.swaySmooth(),
            was.trick(),
            was.trickId(),
            num(q, "tho", was.trickHold()),
            num(q, "hr", was.hurtBack()),
            q.containsKey("rp") ? "1".equals(q.get("rp")) : was.rimPupil(),
            q.containsKey("rw") ? "1".equals(q.get("rw")) : was.rimWhole(),
            num(q, "spread", was.spread()),
            num(q, "lift", was.lift()),
            num(q, "ahead", was.ahead()),
            num(q, "th", was.thick()),
            0
        );
        send(exchange, 200, "text/plain; charset=utf-8", "ок".getBytes(StandardCharsets.UTF_8));
    }

    private static void blink(HttpExchange exchange) throws IOException {
        blinks.incrementAndGet();
        send(exchange, 200, "text/plain; charset=utf-8", "ок".getBytes(StandardCharsets.UTF_8));
    }

    private static Path skinSource() {
        return Platform.get().gameDir().getParent().resolve("src/main/resources/assets/mcfriend/textures/entity/borya2.png");
    }

    private static Path skinBuilt() {
        return Platform.get().gameDir().getParent().resolve("build/resources/main/assets/mcfriend/textures/entity/borya2.png");
    }

    private static void skinPage(HttpExchange exchange) throws IOException {
        byte[] body;
        try (InputStream in = FacePanel.class.getClassLoader().getResourceAsStream("assets/mcfriend/skin.html")) {
            if (in == null) {
                send(exchange, 404, "text/plain; charset=utf-8", "skin.html не нашлась в моде".getBytes(StandardCharsets.UTF_8));
                return;
            }

            body = in.readAllBytes();
        }

        send(exchange, 200, "text/html; charset=utf-8", body);
    }

    private static void skinFile(HttpExchange exchange) throws IOException {
        Path source = skinSource();
        if ("GET".equals(exchange.getRequestMethod())) {
            if (!Files.isRegularFile(source)) {
                send(exchange, 404, "text/plain; charset=utf-8", ("шкура не нашлась: " + source).getBytes(StandardCharsets.UTF_8));
            } else {
                send(exchange, 200, "image/png", Files.readAllBytes(source));
            }
        } else if (!"POST".equals(exchange.getRequestMethod())) {
            send(exchange, 405, "text/plain; charset=utf-8", "так нельзя".getBytes(StandardCharsets.UTF_8));
        } else {
            byte[] body = exchange.getRequestBody().readNBytes(1048577);
            if (body.length <= 1048576 && startsWith(body, PNG_MARK)) {
                Files.write(source, body);
                Path built = skinBuilt();
                String also = "";
                if (Files.isRegularFile(built)) {
                    Files.write(built, body);
                    also = " и в собранную";
                }

                McFriend.LOGGER.info("Шкура Лупоглазыча переписана из окна: {}", source);
                send(exchange, 200, "text/plain; charset=utf-8", ("записано" + also).getBytes(StandardCharsets.UTF_8));
            } else {
                send(exchange, 400, "text/plain; charset=utf-8", "это не похоже на PNG".getBytes(StandardCharsets.UTF_8));
            }
        }
    }

    private static boolean startsWith(byte[] body, byte[] mark) {
        if (body.length < mark.length) {
            return false;
        }

        for (int i = 0; i < mark.length; i++) {
            if (body[i] != mark[i]) {
                return false;
            }
        }

        return true;
    }

    private static float num(Map<String, String> q, String key, float fallback) {
        String raw = q.get(key);
        if (raw != null && !raw.isBlank()) {
            try {
                return Float.parseFloat(raw);
            } catch (NumberFormatException junk) {
                return fallback;
            }
        } else {
            return fallback;
        }
    }

    private static Map<String, String> query(HttpExchange exchange) {
        Map<String, String> out = new HashMap<>();
        String raw = exchange.getRequestURI().getRawQuery();
        if (raw != null && !raw.isEmpty()) {
            for (String pair : raw.split("&")) {
                int eq = pair.indexOf(61);
                if (eq > 0) {
                    out.put(URLDecoder.decode(pair.substring(0, eq), StandardCharsets.UTF_8), URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8));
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
}
