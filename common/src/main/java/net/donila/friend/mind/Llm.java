package net.donila.friend.mind;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import net.donila.friend.settings.AiChecks;
import net.donila.friend.settings.Secrets;

public final class Llm {
    private static final int MAX_PENDING_REQUESTS = 8;
    private static final int MAX_RESPONSE_BYTES = 256 * 1024;

    private static final ExecutorService POOL = new ThreadPoolExecutor(
        1, 1, 0L, TimeUnit.MILLISECONDS, new ArrayBlockingQueue<>(MAX_PENDING_REQUESTS),
        runnable -> {
            Thread thread = new Thread(runnable, "mcfriend-mind");
            thread.setDaemon(true);
            return thread;
        },
        new ThreadPoolExecutor.AbortPolicy()
    );
    private static final ExecutorService PROBE_POOL = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "mcfriend-llm-probe");
        thread.setDaemon(true);
        return thread;
    });

    private Llm() {
    }

    public static CompletableFuture<String> ask(Llm.Settings settings, String system, String user) {
        return ask(settings, system, user, List.of());
    }

    /** То же, но с историей прошлых реплик: в контекст попадает столько, сколько помещается в окно модели. */
    public static CompletableFuture<String> ask(Llm.Settings settings, String system, String user, List<ChatHistory.Message> history) {
        List<ChatHistory.Message> kept = history == null ? List.of() : List.copyOf(history);
        return CompletableFuture.supplyAsync(() -> call(settings, system, user, kept), POOL);
    }

    /**
     * Запрос в чат с инструментами (OpenAI function calling). Если модель вызвала инструмент,
     * ответ содержит {@link Reply#calls()}, а {@link Reply#messages()} уже готов для {@link #continueChat}.
     */
    public static CompletableFuture<Reply> askWithTools(
        Llm.Settings settings, String system, String user, List<ChatHistory.Message> history, JsonArray tools
    ) {
        List<ChatHistory.Message> kept = history == null ? List.of() : List.copyOf(history);
        return CompletableFuture.supplyAsync(
            () -> requestChat(settings, buildMessages(settings, system, user, kept), tools), POOL
        );
    }

    /** Продолжить диалог после выполнения инструментов: результаты уходят как сообщения role=tool. */
    public static CompletableFuture<Reply> continueChat(
        Llm.Settings settings, Reply previous, List<ToolResult> results, JsonArray tools
    ) {
        return CompletableFuture.supplyAsync(() -> {
            JsonArray messages = previous.messages().deepCopy();
            for (ToolResult result : results) {
                JsonObject tool = new JsonObject();
                tool.addProperty("role", "tool");
                tool.addProperty("tool_call_id", result.callId());
                tool.addProperty("content", result.content());
                messages.add(tool);
            }
            return requestChat(settings, messages, tools);
        }, POOL);
    }

    /** Checks the real server: lists models and, if needed, sends a tiny chat request. */
    public static CompletableFuture<Llm.Probe> probe(Llm.Settings settings) {
        return CompletableFuture.supplyAsync(() -> probeNow(settings), PROBE_POOL);
    }

    private static String call(Llm.Settings settings, String system, String user, List<ChatHistory.Message> history) {
        Reply reply = requestChat(settings, buildMessages(settings, system, user, history), null);
        if (reply.text() == null || reply.text().isBlank()) {
            throw new Llm.LlmUnavailable("модель вернула пустой ответ");
        }
        return reply.text();
    }

    private static Reply requestChat(Llm.Settings settings, JsonArray messages, JsonArray tools) {
        String url = AiChecks.normalizeUrl(settings.url());
        try {
            HttpResult result = request("POST", url, buildBody(settings, messages, tools), settings,
                settings.timeoutSeconds() * 1000);
            if (result.code() == 200) {
                return parseReply(result.body(), messages);
            }
            String extra = result.code() == 404 ? withModels(settings) : "";
            throw new Llm.LlmUnavailable("модель ответила кодом " + result.code() + ": "
                + Secrets.redact(shorten(result.body())) + extra);
        } catch (Llm.LlmUnavailable e) {
            throw e;
        } catch (Exception e) {
            throw new Llm.LlmUnavailable("не достучался до модели: " + Secrets.redact(e.getMessage()), e);
        }
    }

    private static Llm.Probe probeNow(Llm.Settings settings) {
        String chatUrl = AiChecks.normalizeUrl(settings.url());
        if (!AiChecks.validUrl(chatUrl)) {
            return new Llm.Probe(false, "адрес не похож на ссылку http или https");
        }
        String modelsUrl = AiChecks.modelsUrl(chatUrl);
        String modelsProblem = null;
        if (modelsUrl != null) {
            try {
                HttpResult listed = request("GET", modelsUrl, null, settings, 8000);
                if (listed.code() == 200) {
                    List<String> ids = modelIds(listed.body());
                    if (ids.isEmpty()) {
                        return new Llm.Probe(true, "сервер ответил, но список моделей пуст. Проверь, что модель загружена.");
                    }
                    if (findModel(ids, settings.model()) != null) {
                        return new Llm.Probe(true, "связь есть, модель «" + settings.model() + "» найдена.");
                    }
                    return new Llm.Probe(false, "связь есть, но модель «" + settings.model()
                        + "» не найдена. Доступны: " + listModels(ids));
                }
                modelsProblem = "список моделей: HTTP " + listed.code() + " " + shorten(listed.body());
            } catch (Exception e) {
                modelsProblem = "список моделей: " + Secrets.redact(shorten(rootMessage(e)));
            }
        }

        try {
            Llm.Settings ping = new Llm.Settings(chatUrl, settings.model(), 0.0, 8,
                Math.min(15, Math.max(1, settings.timeoutSeconds())), settings.apiKey(), settings.contextTokens(),
                settings.provider(), "off");
            String answer = call(ping, "Отвечай одним словом.", "Ответь: ок", List.of());
            return new Llm.Probe(true, "модель ответила: " + shorten(answer));
        } catch (Exception e) {
            String chatProblem = Secrets.redact(shorten(rootMessage(e)));
            String message = modelsProblem == null ? chatProblem : modelsProblem + "; запрос: " + chatProblem;
            return new Llm.Probe(false, message);
        }
    }

    private static HttpResult request(String method, String url, String body, Llm.Settings settings, int timeoutMs)
        throws Exception {
        HttpURLConnection connection = (HttpURLConnection)URI.create(url).toURL().openConnection();

        try {
            connection.setRequestMethod(method);
            connection.setConnectTimeout(Math.min(5000, Math.max(1000, timeoutMs)));
            connection.setReadTimeout(Math.max(1000, timeoutMs));
            connection.setRequestProperty("Accept", "application/json");
            String apiKey = settings.apiKey();
            if (apiKey != null && !apiKey.isBlank()) {
                connection.setRequestProperty("Authorization", "Bearer " + apiKey);
            }
            if (body != null) {
                byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                connection.setFixedLengthStreamingMode(bytes.length);
                try (OutputStream out = connection.getOutputStream()) {
                    out.write(bytes);
                }
            }
            int code = connection.getResponseCode();
            InputStream stream = code >= 200 && code < 300
                ? connection.getInputStream()
                : connection.getErrorStream();
            return new HttpResult(code, read(stream));
        } finally {
            connection.disconnect();
        }
    }

    private static String withModels(Llm.Settings settings) {
        String modelsUrl = AiChecks.modelsUrl(AiChecks.normalizeUrl(settings.url()));
        if (modelsUrl == null) return "";
        try {
            HttpResult result = request("GET", modelsUrl, null, settings, 5000);
            if (result.code() != 200) return "";
            List<String> ids = modelIds(result.body());
            return ids.isEmpty() ? "" : " (доступные модели: " + listModels(ids) + ")";
        } catch (Exception ignored) {
            return "";
        }
    }

    private static List<String> modelIds(String json) {
        List<String> ids = new ArrayList<>();
        try {
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            JsonArray data = root.getAsJsonArray("data");
            if (data == null) return ids;
            for (JsonElement element : data) {
                if (!element.isJsonObject()) continue;
                JsonObject item = element.getAsJsonObject();
                String id = string(item, "id");
                if (id == null || id.isBlank()) id = string(item, "name");
                if (id != null && !id.isBlank() && !ids.contains(id)) ids.add(id);
            }
        } catch (Exception ignored) {
        }
        return ids;
    }

    private static String string(JsonObject object, String key) {
        JsonElement value = object.get(key);
        return value != null && value.isJsonPrimitive() ? value.getAsString() : null;
    }

    private static String findModel(List<String> ids, String wanted) {
        if (wanted == null) return null;
        String model = wanted.trim();
        if (model.isEmpty()) return null;
        for (String id : ids) {
            if (id.equalsIgnoreCase(model)) return id;
        }
        for (String id : ids) {
            String shortId = id.contains("/") ? id.substring(id.lastIndexOf('/') + 1) : id;
            if (shortId.equalsIgnoreCase(model) || model.equalsIgnoreCase(shortId)) return id;
        }
        for (String id : ids) {
            if (id.toLowerCase(Locale.ROOT).contains(model.toLowerCase(Locale.ROOT))) return id;
        }
        return null;
    }

    private static String listModels(List<String> ids) {
        int shown = Math.min(6, ids.size());
        String joined = String.join(", ", ids.subList(0, shown));
        return ids.size() > shown ? joined + "…" : joined;
    }

    private static String rootMessage(Throwable e) {
        Throwable t = e;
        while (t.getCause() != null) {
            t = t.getCause();
        }
        return t.getMessage() == null ? t.getClass().getSimpleName() : t.getMessage();
    }

    private static String read(InputStream in) throws Exception {
        if (in == null) {
            return "";
        }

        try (InputStream stream = in) {
            byte[] body = stream.readNBytes(MAX_RESPONSE_BYTES + 1);
            if (body.length > MAX_RESPONSE_BYTES) {
                throw new Llm.LlmUnavailable("ответ модели больше " + MAX_RESPONSE_BYTES + " байт");
            }
            return new String(body, StandardCharsets.UTF_8);
        }
    }

    private static final String HISTORY_NOTE =
        "(Context note: the following are your own recent remarks and earlier turns, not a question. "
            + "Do not reply to this note; remember them and continue with the new message.)";

    private static JsonArray buildMessages(Llm.Settings settings, String system, String user, List<ChatHistory.Message> history) {
        JsonArray messages = new JsonArray();
        messages.add(message("system", system));
        List<ChatHistory.Message> turns = new ArrayList<>(fitHistory(settings, system, user, history));
        if (!turns.isEmpty() && "user".equals(turns.get(turns.size() - 1).role())) {
            ChatHistory.Message last = turns.remove(turns.size() - 1);
            turns.add(new ChatHistory.Message("user", last.content() + "\n\n" + user));
        } else {
            turns.add(new ChatHistory.Message("user", user));
        }
        for (ChatHistory.Message turn : turns) {
            messages.add(message(turn.role(), turn.content()));
        }
        return messages;
    }

    /**
     * Берём самые свежие реплики, пока они помещаются в контекст модели вместе с промптом и ответом.
     * Роли приводятся к чередованию user/assistant: шаблоны локальных моделей (Gemma) не принимают
     * историю, начинающуюся с реплики ассистента. Если старшая реплика — наша (событие мира),
     * перед ней добавляется короткая служебная ремарка-контекст от лица пользователя.
     */
    private static List<ChatHistory.Message> fitHistory(
        Llm.Settings settings, String system, String user, List<ChatHistory.Message> history
    ) {
        if (history.isEmpty()) {
            return List.of();
        }
        int context = settings.contextTokens() > 0 ? settings.contextTokens() : contextTokens(settings);
        int budget = context - estimateTokens(system) - estimateTokens(user) - Math.max(1, settings.maxTokens())
            - 64 - estimateTokens(HISTORY_NOTE) - 8;
        if (budget <= 0) {
            return List.of();
        }
        List<ChatHistory.Message> kept = new ArrayList<>();
        int used = 0;
        for (int i = history.size() - 1; i >= 0; i--) {
            ChatHistory.Message turn = history.get(i);
            int cost = estimateTokens(turn.content()) + 4;
            if (used + cost > budget) {
                break;
            }
            kept.add(turn);
            used += cost;
        }
        Collections.reverse(kept);
        List<ChatHistory.Message> merged = new ArrayList<>();
        for (ChatHistory.Message turn : kept) {
            if (!merged.isEmpty() && merged.get(merged.size() - 1).role().equals(turn.role())) {
                ChatHistory.Message previous = merged.remove(merged.size() - 1);
                merged.add(new ChatHistory.Message(previous.role(), previous.content() + " " + turn.content()));
            } else {
                merged.add(turn);
            }
        }
        if (!merged.isEmpty() && !"user".equals(merged.get(0).role())) {
            merged.add(0, new ChatHistory.Message("user", HISTORY_NOTE));
        }
        return merged;
    }

    private static String buildBody(Llm.Settings settings, JsonArray messages, JsonArray tools) {
        JsonObject root = new JsonObject();
        root.addProperty("model", settings.model());
        root.addProperty("temperature", settings.temperature());
        root.addProperty("max_tokens", settings.maxTokens());
        root.addProperty("stream", false);
        root.add("messages", messages.deepCopy());
        if (tools != null && !tools.isEmpty()) {
            root.add("tools", tools.deepCopy());
        }
        if ("deepseek".equalsIgnoreCase(settings.provider())) {
            String effort = reasoning(settings.reasoning());
            JsonObject thinking = new JsonObject();
            thinking.addProperty("type", "off".equals(effort) ? "disabled" : "enabled");
            root.add("thinking", thinking);
            if (!"off".equals(effort)) {
                root.addProperty("reasoning_effort", effort);
            }
        }
        return root.toString();
    }

    private static String reasoning(String value) {
        if ("low".equals(value) || "high".equals(value) || "max".equals(value)) return value;
        return "off";
    }

    /** Грубая оценка токенов: латиница ~4 символа на токен, кириллица ~2. */
    private static int estimateTokens(String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }
        int ascii = 0;
        int other = 0;
        for (int i = 0; i < text.length(); ) {
            int codePoint = text.codePointAt(i);
            i += Character.charCount(codePoint);
            if (codePoint < 128) {
                ascii++;
            } else {
                other++;
            }
        }
        return (ascii + 3) / 4 + (other + 1) / 2 + 4;
    }

    private static volatile String contextKey = "";
    private static volatile int contextValue;
    private static volatile long contextAt;

    /**
     * Длина контекста загруженной модели. Для LM Studio читается из `/api/v0/models`
     * ({@code loaded_context_length}) — именно то значение, что выставлено в настройках LM Studio.
     */
    private static int contextTokens(Llm.Settings settings) {
        String key = settings.url() + "|" + settings.model();
        long now = System.currentTimeMillis();
        if (key.equals(contextKey) && now - contextAt < 60_000L) {
            return contextValue;
        }
        int found = detectLmStudioContext(settings);
        if (found <= 0 && "deepseek".equalsIgnoreCase(settings.provider())) {
            found = 1_000_000;
        }
        if (found <= 0) {
            found = 8192;
        }
        contextKey = key;
        contextValue = found;
        contextAt = now;
        return found;
    }

    private static int detectLmStudioContext(Llm.Settings settings) {
        String chat = AiChecks.normalizeUrl(settings.url());
        int question = chat.indexOf('?');
        String path = question >= 0 ? chat.substring(0, question) : chat;
        String suffix = "/chat/completions";
        if (!path.endsWith(suffix)) {
            return 0;
        }
        String root = path.substring(0, path.length() - suffix.length());
        if (root.endsWith("/v1")) {
            root = root.substring(0, root.length() - 3);
        }
        try {
            HttpResult result = request("GET", root + "/api/v0/models", null, settings, 1500);
            if (result.code() != 200) {
                return 0;
            }
            JsonObject response = JsonParser.parseString(result.body()).getAsJsonObject();
            JsonArray data = response.getAsJsonArray("data");
            if (data == null) {
                return 0;
            }
            int fallback = 0;
            for (JsonElement element : data) {
                if (!element.isJsonObject()) {
                    continue;
                }
                JsonObject model = element.getAsJsonObject();
                String id = string(model, "id");
                int loaded = intValue(model, "loaded_context_length");
                int max = intValue(model, "max_context_length");
                if (id != null && id.equalsIgnoreCase(settings.model()) && loaded > 0) {
                    return loaded;
                }
                if (id != null && id.equalsIgnoreCase(settings.model()) && max > 0) {
                    fallback = max;
                }
            }
            return fallback;
        } catch (Exception ignored) {
            return 0;
        }
    }

    private static int intValue(JsonObject object, String key) {
        JsonElement value = object.get(key);
        if (value == null || !value.isJsonPrimitive()) {
            return 0;
        }
        try {
            return value.getAsInt();
        } catch (RuntimeException trouble) {
            return 0;
        }
    }

    private static JsonObject message(String role, String content) {
        JsonObject m = new JsonObject();
        m.addProperty("role", role);
        m.addProperty("content", content);
        return m;
    }

    private static Reply parseReply(String json, JsonArray baseMessages) {
        try {
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            JsonArray choices = root.getAsJsonArray("choices");
            if (choices == null || choices.isEmpty()) {
                throw new Llm.LlmUnavailable("модель вернула пустой ответ");
            }
            JsonObject first = choices.get(0).getAsJsonObject();
            JsonObject message = first.getAsJsonObject("message");
            String text = null;
            if (message != null) {
                String raw = content(message.get("content"));
                if (raw != null) {
                    String tidy = tidy(raw);
                    if (!tidy.isBlank()) text = tidy;
                }
            }
            if (text == null) {
                String fallback = string(first, "text");
                if (fallback != null) {
                    String tidy = tidy(fallback);
                    if (!tidy.isBlank()) text = tidy;
                }
            }
            List<ToolCall> calls = toolCalls(message);
            if (calls.isEmpty()) {
                if (text == null) {
                    throw new Llm.LlmUnavailable("модель вернула пустой ответ");
                }
                return new Reply(text, List.of(), baseMessages);
            }
            JsonArray messages = baseMessages == null ? new JsonArray() : baseMessages.deepCopy();
            JsonObject assistant = new JsonObject();
            assistant.addProperty("role", "assistant");
            assistant.addProperty("content", text == null ? "" : text);
            JsonArray toolArray = new JsonArray();
            for (ToolCall call : calls) {
                JsonObject item = new JsonObject();
                item.addProperty("id", call.id());
                item.addProperty("type", "function");
                JsonObject function = new JsonObject();
                function.addProperty("name", call.name());
                function.addProperty("arguments", call.arguments());
                item.add("function", function);
                toolArray.add(item);
            }
            assistant.add("tool_calls", toolArray);
            messages.add(assistant);
            return new Reply(text, List.copyOf(calls), messages);
        } catch (Llm.LlmUnavailable e) {
            throw e;
        } catch (Exception e) {
            throw new Llm.LlmUnavailable("не разобрал ответ модели: " + Secrets.redact(shorten(json)), e);
        }
    }

    private static List<ToolCall> toolCalls(JsonObject message) {
        List<ToolCall> calls = new ArrayList<>();
        if (message == null) {
            return calls;
        }
        JsonArray array = message.getAsJsonArray("tool_calls");
        if (array != null) {
            int index = 0;
            for (JsonElement element : array) {
                index++;
                if (!element.isJsonObject()) {
                    continue;
                }
                JsonObject item = element.getAsJsonObject();
                String id = string(item, "id");
                if (id == null || id.isBlank()) {
                    id = "call_" + index;
                }
                JsonObject function = item.getAsJsonObject("function");
                String name = function != null ? string(function, "name") : string(item, "name");
                if (name == null || name.isBlank()) {
                    continue;
                }
                String arguments = function != null
                    ? arguments(function.get("arguments"))
                    : arguments(item.get("arguments"));
                calls.add(new ToolCall(id, name, arguments == null ? "{}" : arguments));
            }
        }
        if (calls.isEmpty()) {
            JsonElement single = message.get("function_call");
            if (single != null && single.isJsonObject()) {
                JsonObject function = single.getAsJsonObject();
                String name = string(function, "name");
                if (name != null && !name.isBlank()) {
                    String arguments = arguments(function.get("arguments"));
                    calls.add(new ToolCall("call_1", name, arguments == null ? "{}" : arguments));
                }
            }
        }
        return calls;
    }

    private static String arguments(JsonElement element) {
        if (element == null || element.isJsonNull()) return "{}";
        if (element.isJsonPrimitive()) return element.getAsString();
        return element.toString();
    }

    private static String content(JsonElement element) {
        if (element == null || element.isJsonNull()) return null;
        if (element.isJsonPrimitive()) return element.getAsString();
        if (element.isJsonArray()) {
            StringBuilder text = new StringBuilder();
            for (JsonElement part : element.getAsJsonArray()) {
                if (part.isJsonObject()) {
                    String piece = string(part.getAsJsonObject(), "text");
                    if (piece != null) text.append(piece);
                } else if (part.isJsonPrimitive()) {
                    text.append(part.getAsString());
                }
            }
            return text.toString();
        }
        return null;
    }

    private static String tidy(String raw) {
        String text = raw.strip();

        while (text.length() > 1 && (
            text.startsWith("\"") && text.endsWith("\"")
                || text.startsWith("«") && text.endsWith("»")
                || text.startsWith("“") && text.endsWith("”")
        )) {
            text = text.substring(1, text.length() - 1).strip();
        }

        while (text.startsWith("—") || text.startsWith("–") || text.startsWith("-")) {
            text = text.substring(1).strip();
        }

        return text;
    }

    private static String shorten(String s) {
        return s == null ? "(пусто)" : (s.length() > 200 ? s.substring(0, 200) + "…" : s);
    }

    public record Probe(boolean ok, String message) {
    }

    private record HttpResult(int code, String body) {
    }

    public static class LlmUnavailable extends RuntimeException {
        public LlmUnavailable(String message) {
            super(message);
        }

        public LlmUnavailable(String message, Throwable cause) {
            super(message, cause);
        }
    }

    public record ToolCall(String id, String name, String arguments) {
    }

    public record ToolResult(String callId, String content) {
    }

    public static final class Reply {
        private final String text;
        private final List<ToolCall> calls;
        private final JsonArray messages;

        public Reply(String text, List<ToolCall> calls, JsonArray messages) {
            this.text = text;
            this.calls = calls == null ? List.of() : List.copyOf(calls);
            this.messages = messages;
        }

        public String text() {
            return this.text;
        }

        public List<ToolCall> calls() {
            return this.calls;
        }

        public boolean hasCalls() {
            return !this.calls.isEmpty();
        }

        public JsonArray messages() {
            return this.messages;
        }
    }

    public record Settings(String url, String model, double temperature, int maxTokens, int timeoutSeconds, String apiKey, int contextTokens,
                           String provider, String reasoning) {
        public Settings(String url, String model, double temperature, int maxTokens, int timeoutSeconds, String apiKey, int contextTokens) {
            this(url, model, temperature, maxTokens, timeoutSeconds, apiKey, contextTokens, "", "off");
        }
    }
}
