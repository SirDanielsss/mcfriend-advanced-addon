package net.donila.friend.mind;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.platform.Platform;

/**
 * История разговоров с Борей для контекста модели: что сказал игрок и что ответил или
 * пробормотал себе под нос Боря (чат, события мира, подобранные вещи).
 *
 * <p>Хранится в {@code config/mcfriend/chat-history.json} и переживает перезапуск игры.
 * В запрос уходит столько последних сообщений, сколько помещается в контекст модели
 * (длина контекста LM Studio определяется автоматически, см. {@link Llm}).
 */
public final class ChatHistory {
    private static final int MAX_PER_PLAYER = 5000;
    private static Map<String, List<Message>> history;

    private ChatHistory() {
    }

    public record Message(String role, String content) {
    }

    public static synchronized List<Message> all(UUID player) {
        if (player == null) {
            return List.of();
        }
        List<Message> messages = load().get(player.toString());
        return messages == null ? List.of() : List.copyOf(messages);
    }

    public static synchronized void addUser(UUID player, String text) {
        add(player, "user", text);
    }

    public static synchronized void addAssistant(UUID player, String text) {
        add(player, "assistant", text);
    }

    private static void add(UUID player, String role, String text) {
        if (player == null || text == null || text.isBlank()) {
            return;
        }
        List<Message> messages = load().computeIfAbsent(player.toString(), ignored -> new ArrayList<>());
        String content = text.strip();
        int last = messages.size() - 1;
        if (last >= 0 && role.equals(messages.get(last).role())) {
            // Мир и чат могут дать две реплики Бори подряд; склеиваем, чтобы роли чередовались
            // (шаблоны чата локальных моделей не принимают assistant-assistant).
            Message previous = messages.get(last);
            messages.set(last, new Message(role, previous.content() + " " + content));
        } else {
            messages.add(new Message(role, content));
        }
        int excess = messages.size() - MAX_PER_PLAYER;
        if (excess > 0) {
            messages.subList(0, excess).clear();
        }
        save();
    }

    private static Map<String, List<Message>> load() {
        if (history != null) {
            return history;
        }
        history = new LinkedHashMap<>();
        Path file = file();
        if (file == null || !Files.isRegularFile(file)) {
            return history;
        }
        try {
            String json = Files.readString(file, StandardCharsets.UTF_8);
            JsonElement root = JsonParser.parseString(json);
            if (!root.isJsonObject()) {
                return history;
            }
            for (var player : root.getAsJsonObject().entrySet()) {
                if (!player.getValue().isJsonArray()) {
                    continue;
                }
                List<Message> messages = new ArrayList<>();
                for (JsonElement item : player.getValue().getAsJsonArray()) {
                    if (!item.isJsonObject()) {
                        continue;
                    }
                    JsonObject object = item.getAsJsonObject();
                    String role = string(object, "role");
                    String content = string(object, "content");
                    if (role != null && content != null && !content.isBlank()) {
                        messages.add(new Message(role, content));
                    }
                }
                if (!messages.isEmpty()) {
                    history.put(player.getKey(), messages);
                }
            }
        } catch (Exception trouble) {
            McFriend.LOGGER.warn("История разговоров не прочиталась: {}", trouble.toString());
        }
        return history;
    }

    private static void save() {
        Path file = file();
        if (file == null) {
            return;
        }
        JsonObject root = new JsonObject();
        for (var player : load().entrySet()) {
            JsonArray array = new JsonArray();
            for (Message message : player.getValue()) {
                JsonObject object = new JsonObject();
                object.addProperty("role", message.role());
                object.addProperty("content", message.content());
                array.add(object);
            }
            root.add(player.getKey(), array);
        }
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, root.toString(), StandardCharsets.UTF_8);
        } catch (Exception trouble) {
            McFriend.LOGGER.warn("История разговоров не записалась: {}", trouble.toString());
        }
    }

    private static Path file() {
        try {
            return Platform.get().configDir().resolve("mcfriend").resolve("chat-history.json");
        } catch (RuntimeException trouble) {
            return null;
        }
    }

    private static String string(JsonObject object, String key) {
        JsonElement value = object.get(key);
        return value != null && value.isJsonPrimitive() ? value.getAsString() : null;
    }
}
