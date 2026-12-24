import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import net.donila.friend.mind.Mind;
import net.donila.friend.mind.Settings;
import net.donila.friend.platform.Platform;

class LlmAcceptance {
    private static final String ANSWER = "{\"choices\":[{\"message\":{\"content\":\"Привет!\"}}]}";
    private static final int LIMIT = 256 * 1024;

    public static void main(String[] args) throws Exception {
        Path directory = Files.createTempDirectory(Path.of(args[0]), "fixture-");
        Platform.install((Platform) Proxy.newProxyInstance(Platform.class.getClassLoader(),
            new Class<?>[]{Platform.class}, (proxy, method, parameters) -> switch (method.getName()) {
                case "configDir", "gameDir" -> directory;
                default -> throw new UnsupportedOperationException(method.getName());
            }));

        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        ExecutorService handlers = Executors.newCachedThreadPool();
        server.setExecutor(handlers);
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        CountDownLatch releaseTimeout = new CountDownLatch(1);
        server.createContext("/slow", exchange -> {
            started.countDown();
            await(release);
            send(exchange, 200, ANSWER, false);
        });
        server.createContext("/short", exchange -> send(exchange, 200, ANSWER, false));
        String padded = ANSWER + " ".repeat(LIMIT - ANSWER.getBytes(StandardCharsets.UTF_8).length);
        server.createContext("/exact", exchange -> send(exchange, 200, padded, false));
        server.createContext("/large", exchange -> send(exchange, 200, padded + " ", true));
        server.createContext("/error", exchange -> send(exchange, 503, "x".repeat(LIMIT + 1), false));
        server.createContext("/timeout", exchange -> {
            try (exchange) {
                exchange.getRequestBody().readAllBytes();
                exchange.sendResponseHeaders(200, 0);
                exchange.getResponseBody().write('{');
                exchange.getResponseBody().flush();
                await(releaseTimeout);
            }
        });
        server.start();

        try {
            Settings settings = Settings.get();
            settings.enabled = true;
            settings.timeoutSeconds = 15;
            String address = "http://127.0.0.1:" + server.getAddress().getPort();
            Mind active = new Mind();
            settings.url = address + "/slow";
            require(ask(active), "first request accepted");
            require(started.await(5, TimeUnit.SECONDS), "first request reached the server");
            require(!ask(active), "one active request per companion");

            settings.url = address + "/short";
            List<Mind> queued = new ArrayList<>();
            for (int i = 0; i < 8; i++) {
                Mind mind = new Mind();
                require(ask(mind), "queue slot " + i + " accepted");
                queued.add(mind);
            }
            Mind retry = new Mind();
            require(!ask(retry), "next companion rejected at queue capacity");
            require(!retry.isThinking(), "queue rejection cleared thinking");
            release.countDown();

            expectAnswer(active);
            for (Mind mind : queued) {
                expectAnswer(mind);
            }
            require(ask(retry), "rejected companion can retry");
            expectAnswer(retry);

            settings.url = address + "/exact";
            require(ask(retry), "exact-limit request accepted");
            expectAnswer(retry);
            for (String endpoint : List.of("/large", "/error", "/timeout")) {
                settings.url = address + endpoint;
                settings.timeoutSeconds = 1;
                require(ask(retry), endpoint + " request accepted");
                waitForIdle(retry);
                require(retry.take() == null, endpoint + " did not produce speech");
                if (!endpoint.equals("/timeout")) {
                    require(Files.readString(directory.resolve("mcfriend-chat.html"))
                        .contains("ответ модели больше " + LIMIT + " байт"), endpoint + " hit the byte limit");
                }
                settings.url = address + "/short";
                require(ask(retry), "retry after " + endpoint);
                expectAnswer(retry);
            }
            System.out.println("CI_LLM_QUEUE_RESPONSE_LIMIT_RECOVERY_OK");
        } finally {
            release.countDown();
            releaseTimeout.countDown();
            server.stop(0);
            handlers.shutdownNow();
        }
    }

    private static boolean ask(Mind mind) {
        return mind.ask("TestPlayer", null, "Synthetic request");
    }

    private static void expectAnswer(Mind mind) throws InterruptedException {
        waitForIdle(mind);
        require("Привет!".equals(mind.take()), "valid UTF-8 reply delivered");
    }

    private static void waitForIdle(Mind mind) throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (mind.isThinking() && System.nanoTime() < deadline) {
            Thread.sleep(10);
        }
        require(!mind.isThinking(), "request finished");
    }

    private static void send(HttpExchange exchange, int status, String body, boolean chunked) throws IOException {
        try (exchange) {
            exchange.getRequestBody().readAllBytes();
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, chunked ? 0 : bytes.length);
            exchange.getResponseBody().write(bytes);
        }
    }

    private static void await(CountDownLatch latch) throws IOException {
        try {
            require(latch.await(15, TimeUnit.SECONDS), "fixture released");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException(e);
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
