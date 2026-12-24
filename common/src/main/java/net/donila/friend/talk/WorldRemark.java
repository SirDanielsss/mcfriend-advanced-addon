package net.donila.friend.talk;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.RejectedExecutionException;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Drops;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mind.BoryaPrompt;
import net.donila.friend.mind.BoryaState;
import net.donila.friend.mind.ChatHistory;
import net.donila.friend.mind.Llm;
import net.donila.friend.mind.Settings;
import net.donila.friend.mind.Transcript;
import net.donila.friend.settings.Secrets;
import net.donila.friend.task.Fish;
import net.donila.friend.task.Flowers;
import net.donila.friend.task.Tools;
import net.donila.friend.task.Valuables;
import net.donila.friend.food.Food;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;

/**
 * Реплики Бори на уже существующие события мира ({@link Remark#say2}), а также на подобранные
 * предметы, для которых в моде нет своей готовой фразы.
 *
 * <p>Событие, проверки и кулдауны остаются прежними — здесь только текст. Когда модель включена,
 * через неё идёт каждое событие (включая срочные), а выбранная готовая фраза служит лишь ориентиром
 * по тону и настроению. Запросы на одного Борю идут очередью, при ошибке модель запрашивается ещё раз.
 * Если совсем не вышло, по умолчанию Боря молчит (ошибка видна в протоколе и логе); вернуть старую
 * готовую фразу можно настройкой {@code scriptedFallback} в mcfriend.json.
 */
public final class WorldRemark {
    private static final Map<BoryaEntity, Deque<Request>> QUEUES = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Set<BoryaEntity> BUSY = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private static final Map<BoryaEntity, PickupMemory> PICKUP_SAID = Collections.synchronizedMap(new WeakHashMap<>());
    private static final int MAX_CODE_POINTS = 4000;
    private static final int MAX_EXAMPLES = 3;
    private static final int MAX_ATTEMPTS = 3;
    private static final int MAX_QUEUE = 6;
    private static final int PICKUP_GAZE = 6;
    private static final long PICKUP_COOLDOWN_TICKS = 140L;
    private static final long PICKUP_SAME_COOLDOWN_TICKS = 1200L;

    private WorldRemark() {
    }

    private record Request(Object whose, UUID listener, Lines.Phrase scripted, String place3, String eventTitle, String system, String situation, int attempt, boolean fleeting) {
    }

    private static final class PickupMemory {
        private long lastAny = Long.MIN_VALUE / 2;
        private final Map<String, Long> byItem = new HashMap<>();
    }

    /**
     * Попробовать озвучить событие через модель. Возвращает {@code true}, если запрос поставлен в очередь
     * и реплику скажет только модель; {@code false} — модель выключена или не может ответить, и тогда
     * Remark произносит готовую фразу сам.
     */
    public static boolean speak(BoryaEntity who, ResourceLocation kind, Object whose, Lines.Phrase scripted, String place3) {
        Settings settings = Settings.get();
        if (!settings.worldRemarks || !settings.enabled) {
            return false;
        }
        String scriptedText = scripted.text();
        if (scriptedText.isBlank() || scriptedText.contains("{") || scriptedText.contains("мурчит")) {
            return false;
        }
        MinecraftServer server = who.level().getServer();
        if (server == null || !who.isAlive() || who.isRemoved()) {
            return false;
        }

        Player player = whose instanceof Player nearby ? nearby : who.level().getNearestPlayer(who, Settings.get().hearingRange);
        boolean english = player != null && PlayerLanguage.english2(player);
        String playerName = player != null ? player.getName().getString() : "друг";
        String state = BoryaState.describe(who, player, english);
        String system = BoryaPrompt.world(playerName, state, BoryaState.memory(who, english), english);
        String eventTitle = Lines.called(kind);
        String doing = doing(who);
        List<String> examples = examples(kind, scriptedText, who.getRandom());
        String situation = BoryaPrompt.worldSituation(eventTitle, examples, doing, playerName, english);
        enqueue(who, whose, player == null ? null : player.getUUID(), scripted, place3, eventTitle, system, situation, false);
        return true;
    }

    /**
     * Озвучить через модель подобранный предмет, для которого нет отдельной готовой реплики.
     * Срабатывает не на каждую вещь: есть общий и по-предметный кулдауны, а очередь событий не забивается.
     */
    public static boolean pickup(BoryaEntity who, Drops.Taken taken) {
        if (taken == null || taken.what().isEmpty()) {
            return false;
        }
        Settings settings = Settings.get();
        if (!settings.enabled || !settings.worldRemarks || !settings.pickupRemarks) {
            return false;
        }
        if (!who.isAlive()
            || who.isRemoved()
            || who.isSleeping()
            || who.inFaint()
            || who.angry()
            || who.getTarget() != null
            || who.bubble().say()) {
            return false;
        }
        if (who.level().getServer() == null) {
            return false;
        }
        if (taken.from() != null
            && (Flowers.kind(taken.what()) != null
                || Valuables.mark(taken.what()) != null
                || Tools.genus(taken.what()) != null
                || Fish.fish(taken.what()))) {
            // Эти вещи от игрока уже озвучивают свои старые триггеры.
            return false;
        }
        // Не комментируем каждую подобранную мелочь: только интересное/редкое или действительно нужное сейчас.
        if (!interesting(taken.what()) && !needed(who, taken)) {
            return false;
        }

        Player player = taken.from() != null ? taken.from() : who.level().getNearestPlayer(who, settings.hearingRange);
        if (player == null || !player.isAlive() || player.isSpectator()) {
            return false;
        }

        String itemKey = BuiltInRegistries.ITEM.getKey(taken.what().getItem()).toString();
        long now = who.level().getGameTime();
        synchronized (PICKUP_SAID) {
            PickupMemory memory = PICKUP_SAID.computeIfAbsent(who, ignored -> new PickupMemory());
            Long last = memory.byItem.get(itemKey);
            if (now - memory.lastAny < PICKUP_COOLDOWN_TICKS
                || last != null && now - last < PICKUP_SAME_COOLDOWN_TICKS) {
                return false;
            }
            memory.lastAny = now;
            memory.byItem.put(itemKey, now);
        }

        boolean english = PlayerLanguage.english2(player);
        String playerName = player.getName().getString();
        String item = taken.what().getHoverName().getString();
        int count = taken.what().getCount();
        String quantity = count > 1 ? (english ? " x" + count : " ×" + count) : "";
        String eventTitle = english
            ? (taken.from() != null ? "Picked up what " + playerName + " gave you: " : "Picked up from the ground: ") + item + quantity
            : (taken.from() != null ? "Подобрал то, что дал " + playerName + ": " : "Подобрал с земли: ") + item + quantity;
        String state = BoryaState.describe(who, player, english);
        String system = BoryaPrompt.world(playerName, state, BoryaState.memory(who, english), english);
        String situation = BoryaPrompt.worldSituation(eventTitle, List.of(), doing(who), playerName, english);
        Lines.Phrase neutral = new Lines.Phrase(
            List.of(new Lines.Piece("", PICKUP_GAZE, "спокойно")),
            PICKUP_GAZE,
            "спокойно",
            Set.of("тебе")
        );
        enqueue(who, player, player.getUUID(), neutral, "pickup", eventTitle, system, situation, true);
        return true;
    }

    private static boolean interesting(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.isEnchanted() || stack.getRarity() != Rarity.COMMON) {
            return true;
        }
        return stack.is(Items.DIAMOND) || stack.is(Items.DIAMOND_BLOCK)
            || stack.is(Items.EMERALD) || stack.is(Items.EMERALD_BLOCK)
            || stack.is(Items.ANCIENT_DEBRIS) || stack.is(Items.NETHERITE_SCRAP)
            || stack.is(Items.NETHERITE_INGOT) || stack.is(Items.NETHERITE_BLOCK)
            || stack.is(Items.GOLD_INGOT) || stack.is(Items.GOLD_BLOCK)
            || stack.is(Items.NETHER_STAR) || stack.is(Items.TOTEM_OF_UNDYING)
            || stack.is(Items.ELYTRA) || stack.is(Items.TRIDENT) || stack.is(Items.HEART_OF_THE_SEA)
            || stack.is(Items.ECHO_SHARD) || stack.is(Items.OBSIDIAN) || stack.is(Items.CRYING_OBSIDIAN)
            || stack.is(Items.ENDER_PEARL) || stack.is(Items.BLAZE_ROD) || stack.is(Items.GHAST_TEAR)
            || stack.is(Items.AMETHYST_SHARD) || stack.is(Items.SHULKER_SHELL);
    }

    private static boolean needed(BoryaEntity who, Drops.Taken taken) {
        ItemStack stack = taken.what();
        if (Food.edible(stack)) {
            double satiety = who.meters() == null ? 10.0 : who.meters().value("сытость");
            if (satiety < 5.0 || who.hunger().waitAnswer()) {
                return true;
            }
        }
        if (stack.is(Items.TORCH) && who.ownMine() != null && who.ownMine().requestingTorches()) {
            return true;
        }
        // Дерево для активной просьбы «добудь дерева» — только если его дал игрок (свои брёвна не комментируем).
        return taken.from() != null
            && stack.is(ItemTags.LOGS)
            && who.firewood() != null
            && who.firewood().go2();
    }

    private static void enqueue(
        BoryaEntity who, Object whose, UUID listener, Lines.Phrase scripted, String place3, String eventTitle, String system, String situation, boolean fleeting
    ) {
        Request request = new Request(whose, listener, scripted, place3, eventTitle, system, situation, 0, fleeting);
        boolean start;
        synchronized (QUEUES) {
            Deque<Request> queue = QUEUES.computeIfAbsent(who, ignored -> new ArrayDeque<>());
            if (queue.size() >= MAX_QUEUE) {
                queue.removeFirst();
            }
            queue.addLast(request);
            start = BUSY.add(who);
        }
        if (start) {
            send(who, request);
        }
    }

    private static void send(BoryaEntity who, Request request) {
        MinecraftServer server = who.level().getServer();
        if (server == null || !who.isAlive() || who.isRemoved()) {
            giveUp(who, request, null, 0);
            return;
        }
        Settings settings = Settings.get();
        if (!settings.enabled || !settings.worldRemarks) {
            giveUp(who, request, "запросы к модели выключены", 0);
            return;
        }

        Transcript.rememberSystem(request.system);
        long started = System.currentTimeMillis();
        CompletableFuture<String> response;
        try {
            response = Llm.ask(settings.forRequest(), request.system, request.situation, ChatHistory.all(request.listener));
        } catch (RejectedExecutionException full) {
            retryOrGiveUp(who, request, "очередь запросов переполнена", 0, server);
            return;
        }

        response.whenComplete((answer, failure) -> server.execute(() -> {
            long millis = System.currentTimeMillis() - started;
            if (failure != null) {
                retryOrGiveUp(who, request, rootMessage(failure), millis, server);
                return;
            }
            String text = answer == null ? "" : clean(answer);
            if (text.isEmpty()) {
                retryOrGiveUp(who, request, "пустой ответ модели", millis, server);
                return;
            }

            Transcript.add(request.situation, text, millis, false);
            if (who.isAlive() && !who.isRemoved() && (!request.fleeting || !who.bubble().say())) {
                who.bubble().sayWithFaceSkin(withText(request.scripted, text), request.whose, request.place3);
                // Реплика на событие мира тоже становится частью контекста: в чате и в следующих событиях
                // Боря помнит, что уже буркнул вслух.
                ChatHistory.addAssistant(request.listener, text);
            }
            finish(who);
        }));
    }

    private static void retryOrGiveUp(BoryaEntity who, Request request, String why, long millis, MinecraftServer server) {
        if (request.attempt + 1 < MAX_ATTEMPTS && Settings.get().enabled) {
            Request next = new Request(
                request.whose,
                request.listener,
                request.scripted,
                request.place3,
                request.eventTitle,
                request.system,
                request.situation,
                request.attempt + 1,
                request.fleeting
            );
            server.execute(() -> send(who, next));
            return;
        }
        giveUp(who, request, why, millis);
    }

    private static void giveUp(BoryaEntity who, Request request, String why, long millis) {
        if (why != null) {
            Transcript.add(request.situation, why, millis, true);
            McFriend.LOGGER.warn("Боря: событие «{}» — модель не ответила: {}", request.eventTitle, why);
        }
        if (Settings.get().scriptedFallback
            && request.scripted != null
            && !request.scripted.text().isBlank()
            && who.isAlive()
            && !who.isRemoved()) {
            who.bubble().sayWithFaceSkin(request.scripted, request.whose, request.place3);
        }
        finish(who);
    }

    private static void finish(BoryaEntity who) {
        Request next;
        synchronized (QUEUES) {
            Deque<Request> queue = QUEUES.get(who);
            if (queue != null) {
                queue.pollFirst();
            }
            next = queue == null ? null : queue.peekFirst();
            if (next == null) {
                QUEUES.remove(who);
                BUSY.remove(who);
            }
        }
        if (next != null) {
            send(who, next);
        }
    }

    /** Несколько готовых реплик мода на этот же случай — только ориентир по тону для модели. */
    private static List<String> examples(ResourceLocation kind, String selected, RandomSource random) {
        List<String> pool = new ArrayList<>();
        for (Lines.Phrase phrase : Lines.all(kind)) {
            String text = phrase.text().strip();
            if (text.isEmpty() || text.contains("{") || text.contains("мурчит") || text.equals(selected) || pool.contains(text)) {
                continue;
            }
            pool.add(text);
        }
        Collections.shuffle(pool, new java.util.Random(random.nextLong()));
        List<String> out = new ArrayList<>();
        out.add(selected);
        for (String text : pool) {
            if (out.size() >= MAX_EXAMPLES) {
                break;
            }
            out.add(text);
        }
        return out;
    }

    private static Lines.Phrase withText(Lines.Phrase scripted, String text) {
        List<Lines.Piece> pieces = new ArrayList<>();
        pieces.add(new Lines.Piece(text, scripted.gazeBegan(), scripted.voice()));
        return new Lines.Phrase(List.copyOf(pieces), scripted.gaze(), scripted.voice(), scripted.habits());
    }

    private static String clean(String answer) {
        String text = answer.strip();
        // Иногда модель оборачивает фразу в кавычки или добавляет ремарку — убираем лишнее.
        if (text.length() >= 2) {
            char first = text.charAt(0);
            char last = text.charAt(text.length() - 1);
            if (first == '"' && last == '"' || first == '«' && last == '»' || first == '“' && last == '”') {
                text = text.substring(1, text.length() - 1).strip();
            }
        }
        text = text.replaceFirst("^(?:Боря|Borya)\\s*[:—-]\\s*", "");
        text = text.replaceAll("[*_`#]+", "").replaceAll("\\s+", " ").strip();
        int codePoints = text.codePointCount(0, text.length());
        if (codePoints > MAX_CODE_POINTS) {
            text = text.substring(0, text.offsetByCodePoints(0, MAX_CODE_POINTS)).strip() + "…";
        }
        return text;
    }

    private static String doing(BoryaEntity who) {
        try {
            return who.tasks().now();
        } catch (RuntimeException trouble) {
            return "";
        }
    }

    private static String rootMessage(Throwable e) {
        Throwable t = e;
        while (t.getCause() != null) {
            t = t.getCause();
        }
        return Secrets.redact(t.getMessage() == null ? t.getClass().getSimpleName() : t.getMessage());
    }
}
