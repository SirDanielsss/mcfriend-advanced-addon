package net.donila.friend.talk;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.RejectedExecutionException;
import java.util.regex.Pattern;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.mind.BoryaPrompt;
import net.donila.friend.mind.BoryaState;
import net.donila.friend.mind.ChatHistory;
import net.donila.friend.mind.Llm;
import net.donila.friend.mind.Settings;
import net.donila.friend.mind.Transcript;
import net.donila.friend.platform.Platform;
import net.donila.friend.settings.AiProvider;
import net.donila.friend.settings.Secrets;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class BoryaChat {
    private static final Pattern ADDRESS = Pattern.compile(
        "^(?:@?(?:Боря|Borya)\\s*[,!:—-]\\s*|@(?:Боря|Borya)\\s+)(\\S.*)$",
        Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CHARACTER_CLASS
    );
    private static final int MAX_REPLY_CODE_POINTS = 4000;
    private static final int MAX_QUEUED = 5;
    private static final int MAX_TOOL_ROUNDS = 3;
    private static final Set<BoryaEntity> PENDING = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private static final Map<UUID, Deque<Queued>> QUEUES = new HashMap<>();

    private record Queued(ServerPlayer from, String question, boolean report) {
    }

    private BoryaChat() {
    }

    public static void onMessage(ServerPlayer from, String message) {
        var addressed = ADDRESS.matcher(message.strip());
        if (!addressed.matches() || from.isSpectator()) return;
        ask(from, addressed.group(1), false);
    }

    /** Explicit question, e.g. from /mcfriend ask or recognized voice. Reports every failure in chat. */
    public static boolean ask(ServerPlayer from, String question) {
        return ask(from, question, true);
    }

    private static boolean ask(ServerPlayer from, String question, boolean report) {
        MinecraftServer server = from.serverLevel().getServer();
        if (server.isSameThread()) {
            return request(server, from, question, report);
        }
        String text = question;
        server.execute(() -> request(server, from, text, report));
        return true;
    }

    private static boolean request(MinecraftServer server, ServerPlayer from, String question, boolean report) {
        Settings settings = Settings.get();
        double range = Math.min(24.0, settings.hearingRange);
        if (!settings.enabled || !(range > 0) || server.getPlayerList().getPlayer(from.getUUID()) != from) {
            if (report) tell(from, "Боря: запросы к модели выключены или недоступны в настройках.");
            return false;
        }

        double maxDistance = range * range;
        BoryaEntity borya = from.serverLevel().getEntities(ModEntities.BORYA, candidate ->
                canAnswer(from, candidate, maxDistance))
            .stream().min(Comparator.comparingDouble(from::distanceToSqr)).orElse(null);
        if (borya == null) {
            if (report) tell(from, "Боря: рядом нет Бори, который мог бы ответить.");
            return false;
        }
        if (!PENDING.add(borya)) {
            Deque<Queued> queue = QUEUES.computeIfAbsent(borya.getUUID(), ignored -> new ArrayDeque<>());
            if (queue.size() >= MAX_QUEUED) {
                if (report) tell(from, "Боря: слишком много вопросов в очереди, подожди чуть-чуть.");
                return false;
            }
            queue.addLast(new Queued(from, question, report));
            if (report) tell(from, "Боря: услышал, отвечу, когда закончу с прошлым.");
            return true;
        }

        boolean english = PlayerLanguage.english2(from);
        String state = BoryaState.describe(borya, from, english);
        String memory = BoryaState.memory(borya, english);
        String system = BoryaPrompt.chat(from.getName().getString(), state, memory, english);
        Llm.Settings provider = settings.forRequest();
        AiProvider type = AiProvider.fromId(settings.provider);
        boolean nativeTools = settings.chatTools && type != null && type.nativeTools();
        JsonArray toolDefinitions = null;
        if (settings.chatTools) {
            if (nativeTools) {
                toolDefinitions = BoryaTools.definitions(from, borya);
                if (toolDefinitions.isEmpty()) {
                    toolDefinitions = null;
                } else {
                    system = system + "\n" + BoryaTools.rules(english, true) + "\n";
                }
            } else {
                String commands = BoryaTools.prompt(from, borya, english);
                if (!commands.isBlank()) {
                    system = system + "\n" + BoryaTools.rules(english, false) + "\n" + commands + "\n";
                }
            }
        }
        final JsonArray tools = toolDefinitions;
        final boolean useNative = tools != null;
        String prompt = question;
        if (settings.chatTools) {
            prompt = question + "\n\n" + BoryaTools.reminder(english, useNative);
        }
        final String promptText = prompt;

        Transcript.rememberSystem(system);
        List<ChatHistory.Message> history = ChatHistory.all(from.getUUID());
        long started = System.currentTimeMillis();
        CompletableFuture<Llm.Reply> response;
        try {
            if (useNative) {
                response = Llm.askWithTools(provider, system, promptText, history, tools);
            } else {
                response = Llm.ask(provider, system, promptText, history)
                    .thenApply(text -> new Llm.Reply(text, List.of(), null));
            }
        } catch (RejectedExecutionException full) {
            release(server, borya);
            if (report) tell(from, "Боря: очередь запросов переполнена, попробуй чуть позже.");
            return false;
        }
        ChatHistory.addUser(from.getUUID(), question);

        response.whenComplete((reply, failure) -> server.execute(() -> {
            if (failure != null) {
                fail(server, from, borya, question, started, failure);
                return;
            }
            if (reply == null || (!reply.hasCalls() && (reply.text() == null || reply.text().isBlank()))) {
                fail(server, from, borya, question, started, new IllegalStateException("модель вернула пустой ответ"));
                return;
            }
            Settings current = Settings.get();
            if (!current.enabled || !provider.equals(current.forRequest())
                || server.getPlayerList().getPlayer(from.getUUID()) != from || !canAnswer(from, borya, maxDistance)) {
                release(server, borya);
                return;
            }
            if (useNative && reply.hasCalls()) {
                continueWithTools(server, from, borya, question, started, provider, reply, tools, maxDistance, english, 0);
                return;
            }
            String text = reply.text() == null ? "" : reply.text();
            if (useNative) {
                text = applyGuess(question, from, borya, text, english);
            } else {
                BoryaTools.Tagged tagged = BoryaTools.parseTag(text);
                if (tagged.command() != null) {
                    BoryaTools.RunResult run = BoryaTools.run(from, borya, tagged.command());
                    McFriend.LOGGER.info("Боря: команда из чата/голоса «{}» — {}", tagged.command(), run.toolMessage());
                    if (run.recognized()) {
                        text = tagged.text().isBlank() ? run.fallback(english) : tagged.text();
                    } else {
                        text = tagged.text().isBlank() ? text : tagged.text();
                    }
                } else {
                    text = applyGuess(question, from, borya, text, english);
                }
            }
            finish(server, from, borya, question, started, provider, text, maxDistance);
        }));
        return true;
    }

    private static void continueWithTools(
        MinecraftServer server, ServerPlayer from, BoryaEntity borya, String question, long started,
        Llm.Settings provider, Llm.Reply reply, JsonArray tools, double maxDistance, boolean english, int round
    ) {
        List<Llm.ToolResult> results = new ArrayList<>();
        List<BoryaTools.RunResult> runs = new ArrayList<>();
        for (Llm.ToolCall call : reply.calls()) {
            ParsedCall parsed = parseCall(call);
            String command = parsed.command();
            BoryaTools.RunResult run = BoryaTools.run(from, borya, command, parsed.item(), parsed.count());
            McFriend.LOGGER.info("Боря: команда из чата/голоса «{}»{} — {}", command,
                parsed.item() == null || parsed.item().isBlank() ? "" : " (" + parsed.item() + " ×" + parsed.count() + ")",
                run.toolMessage());
            runs.add(run);
            results.add(new Llm.ToolResult(call.id(), run.toolMessage()));
        }
        CompletableFuture<Llm.Reply> follow;
        try {
            follow = Llm.continueChat(provider, reply, results, tools);
        } catch (RejectedExecutionException full) {
            BoryaTools.RunResult first = runs.isEmpty() ? null : runs.get(0);
            finish(server, from, borya, question, started, provider,
                first == null ? "" : first.fallback(english), maxDistance);
            return;
        }
        follow.whenComplete((next, failure) -> server.execute(() -> {
            if (failure != null) {
                fail(server, from, borya, question, started, failure);
                return;
            }
            if (next != null && next.hasCalls() && round + 1 < MAX_TOOL_ROUNDS) {
                if (server.getPlayerList().getPlayer(from.getUUID()) != from || !canAnswer(from, borya, maxDistance)) {
                    release(server, borya);
                    return;
                }
                continueWithTools(server, from, borya, question, started, provider, next, tools, maxDistance, english, round + 1);
                return;
            }
            String text = next == null ? "" : next.text();
            if (text == null || text.isBlank()) {
                BoryaTools.RunResult first = runs.isEmpty() ? null : runs.get(0);
                text = first != null ? first.fallback(english)
                    : (reply.text() == null || reply.text().isBlank() ? "" : reply.text());
            }
            finish(server, from, borya, question, started, provider, text, maxDistance);
        }));
    }

    /** Если модель просто ответила текстом, но фраза игрока — явный приказ, всё равно запускаем действие. */
    private static String applyGuess(String question, ServerPlayer from, BoryaEntity borya, String text, boolean english) {
        String guessed = BoryaTools.guess(question);
        if (guessed == null) {
            return text;
        }
        BoryaTools.RunResult run = BoryaTools.run(from, borya, guessed);
        McFriend.LOGGER.info("Боря: фраза понята как команда «{}» (без вызова модели) — {}", guessed, run.toolMessage());
        if (run.ok() && (text == null || text.isBlank() || soundsLikeRefusal(text))) {
            return run.fallback(english);
        }
        return text;
    }

    private static boolean soundsLikeRefusal(String text) {
        String lower = text.toLowerCase(Locale.ROOT);
        return lower.contains("не могу") || lower.contains("не буду") || lower.contains("нельзя")
            || lower.contains("не пойду") || lower.contains("не хочу") || lower.contains("нет сил")
            || lower.contains("голод") || lower.contains("не сейчас") || lower.contains("не получится");
    }

    private record ParsedCall(String command, String item, int count) {
    }

    private static ParsedCall parseCall(Llm.ToolCall call) {
        if (call == null || !BoryaTools.TOOL_NAME.equals(call.name())) {
            return new ParsedCall("", null, 0);
        }
        try {
            JsonElement parsed = JsonParser.parseString(call.arguments());
            if (!parsed.isJsonObject()) {
                return new ParsedCall("", null, 0);
            }
            JsonObject object = parsed.getAsJsonObject();
            String command = "";
            JsonElement name = object.get("command");
            if (name != null && name.isJsonPrimitive()) {
                command = name.getAsString();
            }
            String item = null;
            JsonElement what = object.get("item");
            if (what != null && what.isJsonPrimitive()) {
                item = what.getAsString();
            }
            int count = 0;
            JsonElement howMany = object.get("count");
            if (howMany != null && howMany.isJsonPrimitive()) {
                try {
                    count = Math.max(0, howMany.getAsInt());
                } catch (RuntimeException ignored) {
                }
            }
            return new ParsedCall(command, item, count);
        } catch (RuntimeException trouble) {
            return new ParsedCall("", null, 0);
        }
    }

    private static void finish(
        MinecraftServer server, ServerPlayer from, BoryaEntity borya, String question, long started,
        Llm.Settings provider, String answer, double maxDistance
    ) {
        long millis = System.currentTimeMillis() - started;
        if (answer == null || answer.isBlank()) {
            fail(server, from, borya, question, started, new IllegalStateException("модель вернула пустой ответ"));
            return;
        }
        Settings current = Settings.get();
        if (!current.enabled || !provider.equals(current.forRequest())
            || server.getPlayerList().getPlayer(from.getUUID()) != from || !canAnswer(from, borya, maxDistance)) {
            release(server, borya);
            return;
        }

        String text = answer.strip().replaceAll("\\s+", " ");
        int codePoints = text.codePointCount(0, text.length());
        if (codePoints > MAX_REPLY_CODE_POINTS) {
            String cut = text.substring(0, text.offsetByCodePoints(0, MAX_REPLY_CODE_POINTS));
            int end = cut.lastIndexOf(' ');
            if (end > MAX_REPLY_CODE_POINTS / 2) {
                cut = cut.substring(0, end);
            }
            text = cut.strip() + "…";
        }
        Transcript.add(question, text, millis, false);
        ChatHistory.addAssistant(from.getUUID(), text);
        borya.bubble().say2(text, "спокойно", BoryaChat.class);
        Platform.get().sendToPlayer(from, new ChatReply(borya.getName().getString(), text));
        release(server, borya);
    }

    private static void fail(MinecraftServer server, ServerPlayer from, BoryaEntity borya, String question, long started, Throwable failure) {
        long millis = System.currentTimeMillis() - started;
        String why = rootMessage(failure);
        Transcript.add(question, why, millis, true);
        McFriend.LOGGER.warn("Боря: модель не ответила: {}", why);
        tell(from, "Боря: модель не ответила — " + why);
        release(server, borya);
    }

    /** Освободить Борю и сразу взять следующий вопрос из очереди, если он есть. */
    private static void release(MinecraftServer server, BoryaEntity borya) {
        PENDING.remove(borya);
        Deque<Queued> queue = QUEUES.get(borya.getUUID());
        while (queue != null && !queue.isEmpty()) {
            Queued next = queue.pollFirst();
            ServerPlayer player = server.getPlayerList().getPlayer(next.from().getUUID());
            if (player == null || !player.isAlive() || player.isSpectator()) {
                continue;
            }
            if (request(server, player, next.question(), next.report())) {
                return;
            }
        }
        if (queue != null) {
            QUEUES.remove(borya.getUUID());
        }
    }

    private static void tell(ServerPlayer to, String text) {
        to.sendSystemMessage(Component.literal(text).withStyle(ChatFormatting.GRAY));
    }

    private static String rootMessage(Throwable e) {
        Throwable t = e;
        while (t.getCause() != null) {
            t = t.getCause();
        }
        return Secrets.redact(t.getMessage() == null ? t.getClass().getSimpleName() : t.getMessage());
    }

    private static boolean canAnswer(ServerPlayer from, BoryaEntity borya, double maxDistance) {
        return from.isAlive() && !from.isSpectator() && borya.isAlive() && !borya.isSleeping() && !borya.inFaint()
            && borya.level() == from.level() && borya.distanceToSqr(from) <= maxDistance;
    }
}
