package net.donila.friend.task;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.food.Food;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/**
 * Просьба «дай / скинь / выбрось предмет»: Боря находит подходящие вещи в сумке (и в лапах/на себе),
 * достаёт их и несёт игроку, а дойдя — кидает ему. Ничего не теряется: если не дошёл, вещи возвращаются в сумку.
 */
public final class GiveItem implements Task {
    static final int RANK = 14;
    static final double NEAREST = 2.5;
    static final int TRAVEL_TICKS = 600;
    private static final Map<UUID, GiveItem.Pending> REQUESTS = new LinkedHashMap<>();
    private static final Pattern NUMBER = Pattern.compile("^(?:x|х)?\\s*(\\d+)$");

    private static final List<GiveItem.Alias> ALIASES = List.of(
        alias(new String[]{"дерев", "дров", "бревн"}, new String[]{"log", "wood"},
            s -> s.is(ItemTags.LOGS)),
        alias(new String[]{"доск"}, new String[]{"planks"}, s -> s.is(ItemTags.PLANKS)),
        alias(new String[]{"палк"}, new String[]{"stick"}, null, Items.STICK),
        alias(new String[]{"булыж", "булыг"}, new String[]{"cobblestone"}, null, Items.COBBLESTONE),
        alias(new String[]{"камен", "камн"}, new String[]{"stone", "cobblestone"},
            s -> s.is(Items.COBBLESTONE) || s.is(Items.STONE) || s.is(Items.DEEPSLATE) || s.is(Items.ANDESITE)
                || s.is(Items.DIORITE) || s.is(Items.GRANITE) || s.is(Items.TUFF) || s.is(Items.NETHERRACK)),
        alias(new String[]{"земл"}, new String[]{"dirt"}, null, Items.DIRT),
        alias(new String[]{"песок", "песк"}, new String[]{"sand"}, null, Items.SAND, Items.RED_SAND),
        alias(new String[]{"грави"}, new String[]{"gravel"}, null, Items.GRAVEL),
        alias(new String[]{"угл", "уголь"}, new String[]{"coal"}, null, Items.COAL, Items.CHARCOAL),
        alias(new String[]{"желез"}, new String[]{"iron"},
            s -> id(s).contains("iron"), Items.IRON_INGOT, Items.RAW_IRON, Items.IRON_ORE, Items.DEEPSLATE_IRON_ORE),
        alias(new String[]{"золот"}, new String[]{"gold"},
            s -> id(s).contains("gold"), Items.GOLD_INGOT, Items.RAW_GOLD, Items.GOLD_ORE, Items.DEEPSLATE_GOLD_ORE),
        alias(new String[]{"алмаз"}, new String[]{"diamond"},
            s -> id(s).contains("diamond"), Items.DIAMOND, Items.DIAMOND_BLOCK),
        alias(new String[]{"изумруд"}, new String[]{"emerald"}, null, Items.EMERALD, Items.EMERALD_BLOCK),
        alias(new String[]{"мед", "медн"}, new String[]{"copper"},
            s -> id(s).contains("copper"), Items.COPPER_INGOT, Items.RAW_COPPER, Items.COPPER_ORE, Items.DEEPSLATE_COPPER_ORE),
        alias(new String[]{"незерит"}, new String[]{"netherite"}, null, Items.NETHERITE_INGOT, Items.NETHERITE_SCRAP),
        alias(new String[]{"редстоун", "редстон"}, new String[]{"redstone"}, null, Items.REDSTONE),
        alias(new String[]{"лазурит"}, new String[]{"lapis"}, null, Items.LAPIS_LAZULI),
        alias(new String[]{"кварц"}, new String[]{"quartz"}, null, Items.QUARTZ),
        alias(new String[]{"руда", "руду", "руды", "рудой"}, new String[]{"ore", "raw"},
            s -> id(s).contains("_ore") || id(s).startsWith("raw_") || id(s).contains("raw_")),
        alias(new String[]{"слиток", "слитк"}, new String[]{"ingot"}, s -> id(s).endsWith("_ingot")),
        alias(new String[]{"еда", "еды", "еду", "едой", "еде", "поесть", "пожрат"}, new String[]{"food"},
            Food::edible),
        alias(new String[]{"стейк"}, new String[]{"steak", "beef", "cooked_beef"}, null, Items.COOKED_BEEF),
        alias(new String[]{"говядин"}, new String[]{"beef"}, null, Items.BEEF, Items.COOKED_BEEF),
        alias(new String[]{"свинин"}, new String[]{"porkchop"}, null, Items.PORKCHOP, Items.COOKED_PORKCHOP),
        alias(new String[]{"куриц", "курятин"}, new String[]{"chicken"}, null, Items.CHICKEN, Items.COOKED_CHICKEN),
        alias(new String[]{"баран", "баранин"}, new String[]{"mutton"}, null, Items.MUTTON, Items.COOKED_MUTTON),
        alias(new String[]{"рыб", "рыбу", "рыбы"}, new String[]{"fish", "cod", "salmon"},
            s -> id(s).contains("fish") || id(s).equals("cod") || id(s).equals("salmon") || id(s).contains("cod") || id(s).contains("salmon")),
        alias(new String[]{"хлеб"}, new String[]{"bread"}, null, Items.BREAD),
        alias(new String[]{"яблок"}, new String[]{"apple"}, null, Items.APPLE, Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE),
        alias(new String[]{"морков"}, new String[]{"carrot"}, null, Items.CARROT, Items.GOLDEN_CARROT),
        alias(new String[]{"картофел", "картошк"}, new String[]{"potato"}, null, Items.POTATO, Items.BAKED_POTATO),
        alias(new String[]{"свекл"}, new String[]{"beetroot"}, null, Items.BEETROOT, Items.BEETROOT_SEEDS),
        alias(new String[]{"пшениц"}, new String[]{"wheat"}, null, Items.WHEAT, Items.WHEAT_SEEDS),
        alias(new String[]{"семен", "семян"}, new String[]{"seeds"}, s -> id(s).endsWith("_seeds") || id(s).equals("seeds")),
        alias(new String[]{"сажен"}, new String[]{"sapling"}, s -> id(s).contains("sapling")),
        alias(new String[]{"тыкв"}, new String[]{"pumpkin"}, null, Items.PUMPKIN, Items.CARVED_PUMPKIN, Items.PUMPKIN_PIE),
        alias(new String[]{"арбуз"}, new String[]{"melon"}, null, Items.MELON_SLICE, Items.MELON, Items.GLISTERING_MELON_SLICE),
        alias(new String[]{"торт", "пирог"}, new String[]{"cake", "pie"}, s -> id(s).contains("pie") || s.is(Items.CAKE)),
        alias(new String[]{"кирк"}, new String[]{"pickaxe"}, s -> s.is(ItemTags.PICKAXES)),
        alias(new String[]{"топор"}, new String[]{"axe"}, s -> s.is(ItemTags.AXES)),
        alias(new String[]{"лопат"}, new String[]{"shovel"}, s -> s.is(ItemTags.SHOVELS)),
        alias(new String[]{"меч"}, new String[]{"sword"}, s -> s.is(ItemTags.SWORDS)),
        alias(new String[]{"лук"}, new String[]{"bow"}, null, Items.BOW),
        alias(new String[]{"стрел"}, new String[]{"arrow"}, null, Items.ARROW),
        alias(new String[]{"щит"}, new String[]{"shield"}, null, Items.SHIELD),
        alias(new String[]{"брон"}, new String[]{"armor", "helmet", "chestplate", "leggings", "boots"},
            s -> id(s).endsWith("_helmet") || id(s).endsWith("_chestplate") || id(s).endsWith("_leggings")
                || id(s).endsWith("_boots") || s.is(Items.SHIELD)),
        alias(new String[]{"шлем"}, new String[]{"helmet"}, null, Items.LEATHER_HELMET, Items.CHAINMAIL_HELMET,
            Items.IRON_HELMET, Items.GOLDEN_HELMET, Items.DIAMOND_HELMET, Items.NETHERITE_HELMET, Items.TURTLE_HELMET),
        alias(new String[]{"нагруд"}, new String[]{"chestplate"}, null, Items.LEATHER_CHESTPLATE, Items.CHAINMAIL_CHESTPLATE,
            Items.IRON_CHESTPLATE, Items.GOLDEN_CHESTPLATE, Items.DIAMOND_CHESTPLATE, Items.NETHERITE_CHESTPLATE),
        alias(new String[]{"штаны", "понож"}, new String[]{"leggings"}, null, Items.LEATHER_LEGGINGS, Items.CHAINMAIL_LEGGINGS,
            Items.IRON_LEGGINGS, Items.GOLDEN_LEGGINGS, Items.DIAMOND_LEGGINGS, Items.NETHERITE_LEGGINGS),
        alias(new String[]{"ботин", "сапог"}, new String[]{"boots"}, null, Items.LEATHER_BOOTS, Items.CHAINMAIL_BOOTS,
            Items.IRON_BOOTS, Items.GOLDEN_BOOTS, Items.DIAMOND_BOOTS, Items.NETHERITE_BOOTS),
        alias(new String[]{"факел"}, new String[]{"torch"}, null, Items.TORCH, Items.SOUL_TORCH),
        alias(new String[]{"кроват"}, new String[]{"bed"}, s -> id(s).endsWith("_bed")),
        alias(new String[]{"верстак"}, new String[]{"crafting_table"}, null, Items.CRAFTING_TABLE),
        alias(new String[]{"печк"}, new String[]{"furnace"}, null, Items.FURNACE, Items.BLAST_FURNACE, Items.SMOKER),
        alias(new String[]{"сундук"}, new String[]{"chest"}, null, Items.CHEST, Items.TRAPPED_CHEST, Items.BARREL),
        alias(new String[]{"ведр"}, new String[]{"bucket"}, s -> id(s).contains("bucket")),
        alias(new String[]{"ножниц"}, new String[]{"shears"}, null, Items.SHEARS),
        alias(new String[]{"удочк"}, new String[]{"fishing_rod"}, null, Items.FISHING_ROD),
        alias(new String[]{"компас"}, new String[]{"compass"}, null, Items.COMPASS),
        alias(new String[]{"бумаг"}, new String[]{"paper"}, null, Items.PAPER),
        alias(new String[]{"кож"}, new String[]{"leather"}, null, Items.LEATHER),
        alias(new String[]{"нитк", "нитей"}, new String[]{"string"}, null, Items.STRING),
        alias(new String[]{"перо", "перь"}, new String[]{"feather"}, null, Items.FEATHER),
        alias(new String[]{"кост"}, new String[]{"bone"}, null, Items.BONE, Items.BONE_MEAL),
        alias(new String[]{"порох"}, new String[]{"gunpowder"}, null, Items.GUNPOWDER),
        alias(new String[]{"снежк"}, new String[]{"snowball"}, null, Items.SNOWBALL),
        alias(new String[]{"глин"}, new String[]{"clay"}, null, Items.CLAY_BALL, Items.CLAY),
        alias(new String[]{"стекл"}, new String[]{"glass"}, null, Items.GLASS, Items.GLASS_PANE),
        alias(new String[]{"шерст"}, new String[]{"wool"}, s -> id(s).endsWith("_wool"))
    );

    private static final java.util.Set<String> FILLER = java.util.Set.of(
        "мне", "нам", "пожалуйста", "пж", "ка", "из", "с", "со", "сумки", "сумке", "инвентаря", "инвентаре",
        "мешка", "свои", "своё", "свое", "свою", "своих", "своей", "твои", "твою", "твоих", "твоей", "ты", "у", "тебя",
        "есть", "можешь", "можно", "давай", "ну", "а", "же", "немного", "чуть", "чуть-чуть", "несколько", "штук", "штуки",
        "штучек", "предмет", "предметы", "вещь", "вещи", "the", "a", "an", "some", "me", "please", "from", "bag",
        "inventory", "your", "of", "item", "items", "borya", "боря", "боре", "кот", "пжлст"
    );

    private static final Map<String, Integer> NUMBERS = Map.ofEntries(
        Map.entry("один", 1), Map.entry("одна", 1), Map.entry("одно", 1), Map.entry("одну", 1), Map.entry("одного", 1),
        Map.entry("два", 2), Map.entry("две", 2), Map.entry("двух", 2), Map.entry("пару", 2), Map.entry("пары", 2),
        Map.entry("три", 3), Map.entry("трех", 3), Map.entry("четыре", 4), Map.entry("четырех", 4),
        Map.entry("пять", 5), Map.entry("пяти", 5), Map.entry("шесть", 6), Map.entry("семь", 7),
        Map.entry("восемь", 8), Map.entry("девять", 9), Map.entry("десять", 10), Map.entry("дюжину", 12),
        Map.entry("дюжина", 12), Map.entry("all", 0), Map.entry("все", 0),
        Map.entry("целиком", 0), Map.entry("остальное", 0), Map.entry("остальные", 0), Map.entry("everything", 0)
    );

    private Player you;
    private List<ItemStack> stacks = new ArrayList<>();
    private int with;
    private final Parcel parcel = new Parcel();
    private int trip = -1;
    private boolean ended;
    private boolean delivered;

    public static Ask parseAsk(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String text = raw.toLowerCase(Locale.ROOT).replace('ё', 'е').replaceAll("[^a-zа-я0-9\\s-]", " ")
            .replaceAll("\\s+", " ").strip();
        text = text.replaceFirst("^(?:(?:эй|ну|а|пожалуйста)\\s+)*(?:боря|боре|borya|кот)\\s+", "").strip();
        Matcher verb = Pattern.compile(
            "^(?:(?:ну|а|давай|пожалуйста|можешь|можно|слушай)\\s+)*"
                + "(?:дай|скинь|брось|выбрось|выкинь|кинь|отдай|передай|поделись|поделиться|give|drop|throw|hand)(?=\\s|$)(.*)$"
        ).matcher(text);
        if (!verb.matches()) {
            return null;
        }
        String rest = verb.group(1).replaceAll("^(?:\\s+(?:мне|нам|сюда|пожалуйста|ка))\\s*", " ").strip();
        if (rest.isEmpty()) {
            return null;
        }
        int count = -1;
        List<String> kept = new ArrayList<>();
        for (String word : rest.split("\\s+")) {
            if (word.isBlank()) {
                continue;
            }
            Integer number = NUMBERS.get(word);
            Matcher digits = NUMBER.matcher(word);
            if (number != null) {
                if (count < 0) {
                    count = number;
                }
                continue;
            }
            if (digits.matches()) {
                try {
                    if (count < 0) {
                        count = Integer.parseInt(digits.group(1));
                    }
                    continue;
                } catch (NumberFormatException ignored) {
                }
            }
            if (FILLER.contains(word)) {
                continue;
            }
            kept.add(word);
        }
        if (kept.isEmpty()) {
            return null;
        }
        return new Ask(String.join(" ", kept), Math.max(0, count));
    }

    public static boolean hasItems(BoryaEntity who) {
        if (who == null) {
            return false;
        }
        Container bag = who.bag();
        for (int i = 0; i < bag.getContainerSize(); i++) {
            if (!bag.getItem(i).isEmpty()) {
                return true;
            }
        }
        if (!who.getMainHandItem().isEmpty() || !who.getOffhandItem().isEmpty()) {
            return true;
        }
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (!who.getItemBySlot(slot).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public static Asked give(BoryaEntity who, Player you, String query, int count) {
        if (who == null || !who.isAlive()) {
            return new Asked(false, query, "Бори нет рядом");
        }
        if (you == null || !you.isAlive() || you.isSpectator()) {
            return new Asked(false, query, "игрок недоступен");
        }
        if (who.isSleeping()) {
            return new Asked(false, query, "Боря спит");
        }
        if (who.inFaint()) {
            return new Asked(false, query, "Боря в обмороке");
        }
        if (you.level() != who.level()) {
            return new Asked(false, query, "вы в разных мирах");
        }
        String q = query == null ? "" : query.strip();
        if (q.isEmpty()) {
            return new Asked(false, q, "не сказано, какой предмет дать");
        }
        long now = who.level().getGameTime();
        GiveItem.Pending previous = REQUESTS.get(who.getUUID());
        if (previous != null) {
            if (now <= previous.expires()) {
                return new Asked(false, q, "я ещё не донёс прошлое");
            }
            restore(who, previous.stacks());
            REQUESTS.remove(who.getUUID());
        }
        if (!hasItems(who)) {
            return new Asked(false, q, "сумка пуста");
        }
        List<ItemStack> taken = takeMatching(who, q, Math.max(0, count));
        if (taken.isEmpty()) {
            return new Asked(false, q, "такого предмета в сумке нет");
        }
        int total = 0;
        for (ItemStack stack : taken) {
            total += stack.getCount();
        }
        String what = describe(taken);
        who.stop();
        REQUESTS.put(who.getUUID(), new GiveItem.Pending(you.getUUID(), now + TRAVEL_TICKS, taken));
        McFriend.LOGGER.info("Боря: по просьбе «{}» даёт тебе {} ×{}", q, what, total);
        return new Asked(true, what + " ×" + total, "");
    }

    /** Проверка: подходит ли предмет под запрос игрока (для тестов и подсказок). */
    public static boolean matchesQuery(ItemStack stack, String query) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        List<String> rawTokens = tokens(query);
        if (rawTokens.isEmpty()) {
            return false;
        }
        List<String> translated = new ArrayList<>();
        List<GiveItem.Alias> aliases = new ArrayList<>();
        collect(rawTokens, translated, aliases);
        return score(stack, rawTokens, translated, aliases) > 0;
    }

    private static void collect(List<String> rawTokens, List<String> translated, List<GiveItem.Alias> aliases) {
        for (String token : rawTokens) {
            for (GiveItem.Alias alias : ALIASES) {
                if (alias.matchesStem(token)) {
                    aliases.add(alias);
                    for (String word : alias.words()) {
                        if (word != null && !word.isBlank()) {
                            translated.add(word);
                        }
                    }
                }
            }
        }
    }

    public static List<ItemStack> takeMatching(BoryaEntity who, String query, int count) {
        List<GiveItem.Candidate> candidates = candidates(who);
        List<String> rawTokens = tokens(query);
        if (rawTokens.isEmpty()) {
            return List.of();
        }
        List<String> translated = new ArrayList<>();
        List<GiveItem.Alias> aliases = new ArrayList<>();
        collect(rawTokens, translated, aliases);
        int best = 0;
        for (GiveItem.Candidate candidate : candidates) {
            candidate.score = score(candidate.stack, rawTokens, translated, aliases);
            if (candidate.score > best) {
                best = candidate.score;
            }
        }
        if (best <= 0) {
            return List.of();
        }
        int threshold = best >= 180 ? Math.max(1, best * 3 / 4) : Math.max(1, best * 2 / 3);
        int left = count <= 0 ? Integer.MAX_VALUE : count;
        List<ItemStack> out = new ArrayList<>();
        for (GiveItem.Candidate candidate : candidates) {
            if (left <= 0) {
                break;
            }
            if (candidate.score < threshold) {
                continue;
            }
            ItemStack taken = takeFromCandidate(who, candidate, Math.min(left, candidate.stack.getCount()));
            if (!taken.isEmpty()) {
                out.add(taken);
                left -= taken.getCount();
            }
        }
        return out;
    }

    private static List<GiveItem.Candidate> candidates(BoryaEntity who) {
        List<GiveItem.Candidate> out = new ArrayList<>();
        Container bag = who.bag();
        for (int i = 0; i < bag.getContainerSize(); i++) {
            ItemStack stack = bag.getItem(i);
            if (!stack.isEmpty()) {
                out.add(new GiveItem.Candidate(stack, 0, 0, i));
            }
        }
        if (!who.getMainHandItem().isEmpty()) {
            out.add(new GiveItem.Candidate(who.getMainHandItem(), 0, 1, 0));
        }
        if (!who.getOffhandItem().isEmpty()) {
            out.add(new GiveItem.Candidate(who.getOffhandItem(), 0, 2, 0));
        }
        EquipmentSlot[] armor = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int i = 0; i < armor.length; i++) {
            ItemStack stack = who.getItemBySlot(armor[i]);
            if (!stack.isEmpty()) {
                out.add(new GiveItem.Candidate(stack, 0, 3, i));
            }
        }
        return out;
    }

    private static ItemStack takeFromCandidate(BoryaEntity who, GiveItem.Candidate candidate, int amount) {
        if (amount <= 0 || candidate.stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        int take = Math.min(amount, candidate.stack.getCount());
        ItemStack out = candidate.stack.copyWithCount(take);
        if (candidate.kind == 0) {
            Container bag = who.bag();
            ItemStack stack = bag.getItem(candidate.index);
            stack.shrink(take);
            if (stack.isEmpty()) {
                bag.setItem(candidate.index, ItemStack.EMPTY);
            }
            bag.setChanged();
        } else if (candidate.kind == 1) {
            ItemStack stack = who.getMainHandItem();
            stack.shrink(take);
            who.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, stack.isEmpty() ? ItemStack.EMPTY : stack);
        } else if (candidate.kind == 2) {
            ItemStack stack = who.getOffhandItem();
            stack.shrink(take);
            who.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, stack.isEmpty() ? ItemStack.EMPTY : stack);
        } else {
            EquipmentSlot[] armor = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            ItemStack stack = who.getItemBySlot(armor[candidate.index]);
            stack.shrink(take);
            who.setItemSlot(armor[candidate.index], stack.isEmpty() ? ItemStack.EMPTY : stack);
        }
        return out;
    }

    private static int score(ItemStack stack, List<String> rawTokens, List<String> translated, List<GiveItem.Alias> aliases) {
        List<String> names = names(stack);
        int score = 0;
        for (String token : rawTokens) {
            int own = nameScore(names, token);
            int better = own;
            for (String word : translated) {
                better = Math.max(better, nameScore(names, word));
            }
            boolean aliasHit = false;
            for (GiveItem.Alias alias : aliases) {
                if (alias.matches(stack)) {
                    aliasHit = true;
                    score += alias.bonus(stack);
                    break;
                }
            }
            if (better <= 0 && !aliasHit) {
                return 0;
            }
            score += better;
        }
        return score;
    }

    private static int nameScore(List<String> names, String token) {
        if (token == null || token.isBlank()) {
            return 0;
        }
        String needle = token.toLowerCase(Locale.ROOT).replace('ё', 'е');
        if (needle.length() < 2) {
            return 0;
        }
        int best = 0;
        for (String name : names) {
            if (name.equals(needle)) {
                best = Math.max(best, 150);
                continue;
            }
            for (String word : name.split("[\\s_]+")) {
                if (word.equals(needle)) {
                    best = Math.max(best, 100);
                } else if (word.length() >= 3 && needle.length() >= 3 && (word.startsWith(needle) || needle.startsWith(word))) {
                    best = Math.max(best, 70);
                } else if (needle.length() >= 4 && word.contains(needle)) {
                    best = Math.max(best, 50);
                }
            }
            if (needle.length() >= 4 && name.contains(needle)) {
                best = Math.max(best, 40);
            }
        }
        return best;
    }

    private static List<String> names(ItemStack stack) {
        List<String> out = new ArrayList<>();
        String hover = stack.getHoverName().getString().toLowerCase(Locale.ROOT).replace('ё', 'е').replace('_', ' ').strip();
        if (!hover.isEmpty()) {
            out.add(hover);
        }
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().toLowerCase(Locale.ROOT).replace('_', ' ');
        if (!path.isEmpty() && !out.contains(path)) {
            out.add(path);
        }
        String full = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().toLowerCase(Locale.ROOT).replace('_', ' ');
        if (!full.isEmpty() && !out.contains(full)) {
            out.add(full);
        }
        return out;
    }

    private static List<String> tokens(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        String text = raw.toLowerCase(Locale.ROOT).replace('ё', 'е').replaceAll("[^a-zа-я0-9\\s]", " ")
            .replaceAll("\\s+", " ").strip();
        List<String> out = new ArrayList<>();
        for (String word : text.split("\\s+")) {
            if (!word.isBlank() && !FILLER.contains(word) && !NUMBERS.containsKey(word) && !word.matches("^(?:x|х)?\\d+$")) {
                out.add(word);
            }
        }
        return out;
    }

    private static String describe(List<ItemStack> stacks) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (ItemStack stack : stacks) {
            counts.merge(stack.getHoverName().getString(), stack.getCount(), Integer::sum);
        }
        List<String> parts = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            parts.add(entry.getKey() + " ×" + entry.getValue());
        }
        return String.join(", ", parts);
    }

    private static String id(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
    }

    private static GiveItem.Alias alias(String[] stems, String[] words, Predicate<ItemStack> any, Item... preferred) {
        return new GiveItem.Alias(stems, words, any, List.of(preferred));
    }

    private record Alias(String[] stems, String[] words, Predicate<ItemStack> any, List<Item> preferred) {
        boolean matchesStem(String token) {
            if (token == null || token.isBlank()) {
                return false;
            }
            String word = token.toLowerCase(Locale.ROOT).replace('ё', 'е');
            for (String stem : this.stems) {
                if (word.startsWith(stem) || stem.startsWith(word) && Math.min(word.length(), stem.length()) >= 3) {
                    return true;
                }
            }
            return false;
        }

        boolean matches(ItemStack stack) {
            if (this.any != null && this.any.test(stack)) {
                return true;
            }
            for (Item item : this.preferred) {
                if (stack.is(item)) {
                    return true;
                }
            }
            return false;
        }

        int bonus(ItemStack stack) {
            for (int i = 0; i < this.preferred.size(); i++) {
                if (stack.is(this.preferred.get(i))) {
                    return 220 - Math.min(120, i * 15);
                }
            }
            if (this.any != null && this.any.test(stack)) {
                return 150;
            }
            return 0;
        }
    }

    private static final class Candidate {
        final ItemStack stack;
        final int kind;
        final int index;
        int score;

        Candidate(ItemStack stack, int score, int kind, int index) {
            this.stack = stack;
            this.score = score;
            this.kind = kind;
            this.index = index;
        }
    }

    private record Pending(UUID player, long expires, List<ItemStack> stacks) {
    }

    public record Ask(String item, int count) {
    }

    public record Asked(boolean ok, String label, String reason) {
    }

    public static void requestRestore(BoryaEntity who, List<ItemStack> stacks) {
        restore(who, stacks);
    }

    private static void restore(BoryaEntity who, List<ItemStack> stacks) {
        if (who == null || stacks == null || stacks.isEmpty()) {
            return;
        }
        for (ItemStack stack : stacks) {
            if (stack == null || stack.isEmpty()) {
                continue;
            }
            ItemStack rest = who.stow(stack.copy());
            if (!rest.isEmpty()) {
                Toss.underFeet(who, rest, who.position());
            }
        }
        who.bag().setChanged();
    }

    @Override
    public String name() {
        return "отдаёт вещь";
    }

    @Override
    public String doing() {
        return "несёт тебе вещь";
    }

    @Override
    public int rank() {
        return RANK;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.tasks().current() == this) {
            return !this.ended;
        }
        GiveItem.Pending pending = REQUESTS.get(who.getUUID());
        if (pending == null) {
            return false;
        }
        long now = who.level().getGameTime();
        Player target = who.level().getPlayerByUUID(pending.player());
        if (now > pending.expires() || target == null || !target.isAlive() || target.isSpectator() || target.level() != who.level()) {
            REQUESTS.remove(who.getUUID());
            restore(who, pending.stacks());
            return false;
        }
        if (who.isSleeping() || who.inFaint()) {
            return false;
        }
        return true;
    }

    @Override
    public void begin(BoryaEntity who) {
        GiveItem.Pending pending = REQUESTS.remove(who.getUUID());
        this.stacks = new ArrayList<>();
        this.ended = true;
        this.delivered = false;
        this.with = who.tickCount;
        this.parcel.reset();
        this.trip = -1;
        this.you = pending == null ? null : who.level().getPlayerByUUID(pending.player());
        if (pending == null || this.you == null || !this.you.isAlive() || this.you.isSpectator()) {
            if (pending != null) {
                restore(who, pending.stacks());
            }
            return;
        }
        for (ItemStack stack : pending.stacks()) {
            if (stack != null && !stack.isEmpty()) {
                this.stacks.add(stack.copy());
            }
        }
        this.ended = this.stacks.isEmpty();
        if (!this.ended) {
            who.stop();
            McFriend.LOGGER.info("Боря: взялся отдать {} по просьбе", describe(this.stacks));
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.ended || this.you == null) {
            return;
        }
        if (!this.you.isAlive() || this.you.isSpectator() || this.you.level() != who.level()
            || who.tickCount - this.with > TRAVEL_TICKS) {
            McFriend.LOGGER.info("Боря: не донёс вещи — возвращаю в сумку");
            restore(who, this.stacks);
            this.stacks.clear();
            this.ended = true;
            return;
        }
        if (who.distanceTo(this.you) <= NEAREST) {
            who.stop();
            Gaze.at(who, this.you.getEyePosition());
            int gave = 0;
            for (ItemStack stack : this.stacks) {
                if (stack == null || stack.isEmpty()) {
                    continue;
                }
                ItemStack copy = stack.copy();
                ItemEntity thrown = Toss.up(who, copy, this.you.position());
                if (thrown == null) {
                    thrown = Toss.toss(who, copy, this.you.position());
                }
                if (thrown != null) {
                    gave += copy.getCount();
                } else {
                    ItemStack rest = who.stow(copy);
                    if (!rest.isEmpty()) {
                        Toss.underFeet(who, rest, who.position());
                    }
                }
            }
            this.delivered = true;
            this.stacks.clear();
            this.ended = true;
            McFriend.LOGGER.info("Боря: отдал тебе {} шт.", gave);
            return;
        }
        if (this.parcel.timeTo(who, this.you.position(), 2.0)) {
            BlockPos toward = Spots.near(who.level(), Spots.of(who.level()), this.you.blockPosition(), 1, 2, 2, 2, who.blockPosition(), who.getBbHeight());
            this.parcel.towardYouDat(who, toward != null ? toward : this.you.blockPosition(), this.you.position(), 2.0);
            this.trip = who.trip();
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended || this.you == null || !this.you.isAlive() || this.you.isSpectator()
            || who.tickCount - this.with > TRAVEL_TICKS;
    }

    @Override
    public void end(BoryaEntity who) {
        if (!this.delivered && !this.stacks.isEmpty()) {
            restore(who, this.stacks);
            this.stacks.clear();
        }
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        Gaze.release2(who, this.you != null ? this.you.getEyePosition() : null);
        this.you = null;
        this.trip = -1;
    }
}
