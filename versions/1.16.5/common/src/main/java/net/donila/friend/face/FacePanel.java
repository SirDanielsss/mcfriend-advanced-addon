/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.face;
import net.donila.friend.platform.Platform;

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
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import net.donila.friend.McFriend;
import net.donila.friend.face.Face;

public final class FacePanel {
    private static final int PORT = 7660;
    private static final int TRIES = 5;
    private static HttpServer server;
    private static int port;
    private static volatile Face face;
    private static final AtomicLong blinks;
    private static volatile boolean watchPlayer;
    private static volatile boolean turnHead;
    private static volatile float squint;
    private static volatile float patience;
    private static volatile float headSpeed;
    private static volatile float headLimit;
    private static volatile float pitchLimit;
    private static volatile float blinkOnTurn;
    private static volatile float blinkEvery;
    private static volatile float doubleBlink;
    private static volatile float trickEvery;
    private static final float[] trickWeights;
    private static volatile float hurtLook;
    private static final byte[] PNG_MARK;
    private static final int SKIN_LIMIT = 0x100000;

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
        if (!Platform.get().isDevelopment()) {
            return;
        }
        for (int step = 0; step < 5 && server == null; ++step) {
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
                continue;
            }
            catch (IOException fresh) {
                // empty catch block
            }
        }
        if (server == null) {
            McFriend.LOGGER.warn("Глаза: окно не поднялось, свободного порта не нашлось");
            return;
        }
        McFriend.LOGGER.info("Глаза, окно на этом компьютере: http://127.0.0.1:{}/", port);
        for (String host : FacePanel.lanAddresses()) {
            McFriend.LOGGER.info("Глаза, окно с телефона (тот же вайфай): http://{}:{}/", host, port);
        }
    }

    public static void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
        }
    }

    public static List<String> lanAddresses() {
        ArrayList<String> found = new ArrayList<String>();
        try {
            for (NetworkInterface net : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!net.isUp() || net.isLoopback()) continue;
                for (InetAddress address : Collections.list(net.getInetAddresses())) {
                    if (!(address instanceof Inet4Address) || !address.isSiteLocalAddress()) continue;
                    found.add(address.getHostAddress());
                }
            }
        }
        catch (Exception exception) {
            // empty catch block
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
        try (InputStream in = FacePanel.class.getClassLoader().getResourceAsStream("assets/mcfriend/peeper.html");){
            if (in == null) {
                FacePanel.send(exchange, 404, "text/plain; charset=utf-8", "peeper.html не нашлась в моде".getBytes(StandardCharsets.UTF_8));
                return;
            }
            body = in.readAllBytes();
        }
        FacePanel.send(exchange, 200, "text/html; charset=utf-8", body);
    }

    private static void read(HttpExchange exchange) throws IOException {
        Face f = face;
        String json = "{\"px\":" + f.pupilX() + ",\"py\":" + f.pupilY() + ",\"pw\":" + f.pupilW() + ",\"ph\":" + f.pupilH() + ",\"lu\":" + f.leftUp() + ",\"lut\":" + f.leftUpTilt() + ",\"ld\":" + f.leftDown() + ",\"ldt\":" + f.leftDownTilt() + ",\"ru\":" + f.rightUp() + ",\"rut\":" + f.rightUpTilt() + ",\"rd\":" + f.rightDown() + ",\"rdt\":" + f.rightDownTilt() + ",\"ew\":" + f.eyeW() + ",\"eh\":" + f.eyeH() + ",\"gap\":" + f.gap() + ",\"bd\":" + f.band() + ",\"bp\":" + f.bump() + ",\"fl\":" + f.flare() + ",\"fh\":" + f.flareH() + ",\"rc\":" + f.reach() + ",\"lens\":" + f.lensPupil() + ",\"lp\":" + f.lensPad() + ",\"sw\":" + f.sweep() + ",\"es\":" + f.eyeSpeed() + ",\"pt\":" + f.pupilTime() + ",\"lt\":" + f.lidTime() + ",\"gf\":" + f.glintFrom() + ",\"gs\":" + f.glintSize() + ",\"gx\":" + f.glintX() + ",\"gy\":" + f.glintY() + ",\"g2\":" + f.glintSecond() + ",\"ys\":" + f.sway() + ",\"ya\":" + f.swayAlive() + ",\"yw\":" + f.swayWait() + ",\"yp\":" + f.swayPause() + ",\"yv\":" + f.swaySpeed() + ",\"yr\":" + f.swaySmooth() + ",\"tho\":" + f.trickHold() + ",\"rp\":" + f.rimPupil() + ",\"rw\":" + f.rimWhole() + ",\"te\":" + trickEvery + ",\"tw1\":" + trickWeights[0] + ",\"tw2\":" + trickWeights[1] + ",\"tw3\":" + trickWeights[2] + ",\"tw4\":" + trickWeights[3] + ",\"hl2\":" + hurtLook + ",\"hr\":" + f.hurtBack() + ",\"spread\":" + f.spread() + ",\"lift\":" + f.lift() + ",\"ahead\":" + f.ahead() + ",\"th\":" + f.thick() + ",\"watch\":" + watchPlayer + ",\"turn\":" + turnHead + ",\"sq\":" + squint + ",\"pat\":" + patience + ",\"hs\":" + headSpeed + ",\"hl\":" + headLimit + ",\"hp\":" + pitchLimit + ",\"bt\":" + blinkOnTurn + ",\"be\":" + blinkEvery + ",\"db\":" + doubleBlink + "}";
        FacePanel.send(exchange, 200, "application/json; charset=utf-8", json.getBytes(StandardCharsets.UTF_8));
    }

    private static void edit(HttpExchange exchange) throws IOException {
        Map<String, String> q = FacePanel.query(exchange);
        Face was = face;
        if (q.containsKey("watch")) {
            watchPlayer = "1".equals(q.get("watch"));
        }
        if (q.containsKey("turn")) {
            turnHead = "1".equals(q.get("turn"));
        }
        squint = FacePanel.num(q, "sq", squint);
        patience = FacePanel.num(q, "pat", patience);
        headSpeed = FacePanel.num(q, "hs", headSpeed);
        headLimit = FacePanel.num(q, "hl", headLimit);
        pitchLimit = FacePanel.num(q, "hp", pitchLimit);
        blinkOnTurn = FacePanel.num(q, "bt", blinkOnTurn);
        blinkEvery = FacePanel.num(q, "be", blinkEvery);
        trickEvery = FacePanel.num(q, "te", trickEvery);
        hurtLook = FacePanel.num(q, "hl2", hurtLook);
        for (int i = 0; i < trickWeights.length; ++i) {
            FacePanel.trickWeights[i] = FacePanel.num(q, "tw" + (i + 1), trickWeights[i]);
        }
        doubleBlink = FacePanel.num(q, "db", doubleBlink);
        face = new Face(FacePanel.num(q, "px", was.pupilX()), FacePanel.num(q, "py", was.pupilY()), FacePanel.num(q, "pw", was.pupilW()), FacePanel.num(q, "ph", was.pupilH()), was.aiming(), was.aimX(), was.aimY(), was.aimZ(), FacePanel.num(q, "lu", was.leftUp()), FacePanel.num(q, "lut", was.leftUpTilt()), FacePanel.num(q, "ld", was.leftDown()), FacePanel.num(q, "ldt", was.leftDownTilt()), FacePanel.num(q, "ru", was.rightUp()), FacePanel.num(q, "rut", was.rightUpTilt()), FacePanel.num(q, "rd", was.rightDown()), FacePanel.num(q, "rdt", was.rightDownTilt()), FacePanel.num(q, "ew", was.eyeW()), FacePanel.num(q, "eh", was.eyeH()), FacePanel.num(q, "gap", was.gap()), FacePanel.num(q, "bd", was.band()), FacePanel.num(q, "bp", was.bump()), FacePanel.num(q, "fl", was.flare()), FacePanel.num(q, "fh", was.flareH()), FacePanel.num(q, "rc", was.reach()), q.containsKey("lens") ? "1".equals(q.get("lens")) : was.lensPupil(), FacePanel.num(q, "lp", was.lensPad()), FacePanel.num(q, "sw", was.sweep()), FacePanel.num(q, "es", was.eyeSpeed()), FacePanel.num(q, "pt", was.pupilTime()), FacePanel.num(q, "lt", was.lidTime()), FacePanel.num(q, "gf", was.glintFrom()), FacePanel.num(q, "gs", was.glintSize()), FacePanel.num(q, "gx", was.glintX()), FacePanel.num(q, "gy", was.glintY()), FacePanel.num(q, "g2", was.glintSecond()), was.alive(), FacePanel.num(q, "ys", was.sway()), FacePanel.num(q, "ya", was.swayAlive()), FacePanel.num(q, "yw", was.swayWait()), FacePanel.num(q, "yp", was.swayPause()), FacePanel.num(q, "yv", was.swaySpeed()), q.containsKey("yr") ? "1".equals(q.get("yr")) : was.swaySmooth(), was.trick(), was.trickId(), FacePanel.num(q, "tho", was.trickHold()), FacePanel.num(q, "hr", was.hurtBack()), q.containsKey("rp") ? "1".equals(q.get("rp")) : was.rimPupil(), q.containsKey("rw") ? "1".equals(q.get("rw")) : was.rimWhole(), FacePanel.num(q, "spread", was.spread()), FacePanel.num(q, "lift", was.lift()), FacePanel.num(q, "ahead", was.ahead()), FacePanel.num(q, "th", was.thick()), 0);
        FacePanel.send(exchange, 200, "text/plain; charset=utf-8", "ок".getBytes(StandardCharsets.UTF_8));
    }

    private static void blink(HttpExchange exchange) throws IOException {
        blinks.incrementAndGet();
        FacePanel.send(exchange, 200, "text/plain; charset=utf-8", "ок".getBytes(StandardCharsets.UTF_8));
    }

    private static Path skinSource() {
        return Platform.get().gameDir().getParent().resolve("../common/src/main/resources/assets/mcfriend/textures/entity/borya/black.png");
    }

    private static Path skinBuilt() {
        return Platform.get().gameDir().getParent().resolve("build/resources/main/assets/mcfriend/textures/entity/borya/black.png");
    }

    private static void skinPage(HttpExchange exchange) throws IOException {
        byte[] body;
        try (InputStream in = FacePanel.class.getClassLoader().getResourceAsStream("assets/mcfriend/skin.html");){
            if (in == null) {
                FacePanel.send(exchange, 404, "text/plain; charset=utf-8", "skin.html не нашлась в моде".getBytes(StandardCharsets.UTF_8));
                return;
            }
            body = in.readAllBytes();
        }
        FacePanel.send(exchange, 200, "text/html; charset=utf-8", body);
    }

    private static void skinFile(HttpExchange exchange) throws IOException {
        Path source = FacePanel.skinSource();
        if ("GET".equals(exchange.getRequestMethod())) {
            if (!Files.isRegularFile(source, new LinkOption[0])) {
                FacePanel.send(exchange, 404, "text/plain; charset=utf-8", ("шкура не нашлась: " + String.valueOf(source)).getBytes(StandardCharsets.UTF_8));
                return;
            }
            FacePanel.send(exchange, 200, "image/png", Files.readAllBytes(source));
            return;
        }
        if (!"POST".equals(exchange.getRequestMethod())) {
            FacePanel.send(exchange, 405, "text/plain; charset=utf-8", "так нельзя".getBytes(StandardCharsets.UTF_8));
            return;
        }
        byte[] body = exchange.getRequestBody().readNBytes(0x100001);
        if (body.length > 0x100000 || !FacePanel.startsWith(body, PNG_MARK)) {
            FacePanel.send(exchange, 400, "text/plain; charset=utf-8", "это не похоже на PNG".getBytes(StandardCharsets.UTF_8));
            return;
        }
        Files.write(source, body, new OpenOption[0]);
        Path built = FacePanel.skinBuilt();
        String also = "";
        if (Files.isRegularFile(built, new LinkOption[0])) {
            Files.write(built, body, new OpenOption[0]);
            also = " и в собранную";
        }
        McFriend.LOGGER.info("Шкура Лупоглазыча переписана из окна: {}", source);
        FacePanel.send(exchange, 200, "text/plain; charset=utf-8", ("записано" + also).getBytes(StandardCharsets.UTF_8));
    }

    private static boolean startsWith(byte[] body, byte[] mark) {
        if (body.length < mark.length) {
            return false;
        }
        for (int i = 0; i < mark.length; ++i) {
            if (body[i] == mark[i]) continue;
            return false;
        }
        return true;
    }

    private static float num(Map<String, String> q, String key, float fallback) {
        String raw = q.get(key);
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return Float.parseFloat(raw);
        }
        catch (NumberFormatException junk) {
            return fallback;
        }
    }

    private static Map<String, String> query(HttpExchange exchange) {
        HashMap<String, String> out = new HashMap<String, String>();
        String raw = exchange.getRequestURI().getRawQuery();
        if (raw == null || raw.isEmpty()) {
            return out;
        }
        for (String pair : raw.split("&")) {
            int eq = pair.indexOf(61);
            if (eq <= 0) continue;
            out.put(URLDecoder.decode(pair.substring(0, eq), StandardCharsets.UTF_8), URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8));
        }
        return out;
    }

    private static void send(HttpExchange exchange, int code, String type, byte[] body) throws IOException {
        exchange.getResponseHeaders().add("Content-Type", type);
        exchange.getResponseHeaders().add("Cache-Control", "no-store");
        exchange.sendResponseHeaders(code, body.length);
        try (OutputStream out = exchange.getResponseBody();){
            out.write(body);
        }
    }

    static {
        face = Face.CALM;
        blinks = new AtomicLong();
        watchPlayer = false;
        turnHead = true;
        squint = 25.0f;
        patience = 0.6f;
        headSpeed = 30.0f;
        headLimit = 75.0f;
        pitchLimit = 9.0f;
        blinkOnTurn = 20.0f;
        blinkEvery = 4.0f;
        doubleBlink = 15.0f;
        trickEvery = 11.5f;
        trickWeights = new float[]{30.0f, 3.0f, 9.0f, 10.0f};
        hurtLook = 2.0f;
        PNG_MARK = new byte[]{-119, 80, 78, 71, 13, 10, 26, 10};
    }
}

