package net.donila.friend.talk;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.GiveItem;
import net.donila.friend.wheel.Wheel;
import net.donila.friend.wheel.WheelPick;
import net.donila.friend.wheel.WheelShow;
import net.donila.friend.wood.Request;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Инструменты для LLM: уже готовые действия из меню-колеса Бори (иди за мной, найди еды,
 * добудь дерева, сходи в шахту и т.д.) по обычной просьбе в чате или голосом.
 *
 * <p>Для провайдеров с надёжным function calling (DeepSeek, OpenAI, OpenRouter) отдаётся
 * OpenAI-инструмент {@code borya_command}. Для локальных моделей (Gemma и др.), которые не
 * умеют native tool calls, список команд добавляется в промпт, а модель отвечает маркером
 * {@code [КОМАНДА:имя]} / {@code [COMMAND:name]}. В обоих случаях выполняется тот же
 * {@link Wheel#choice}, что и из игрового меню, только без дублирующей реплики.
 */
public final class BoryaTools {
    public static final String TOOL_NAME = "borya_command";
    private static final Pattern TAG = Pattern.compile(
        "\\[\\s*(?:КОМАНДА|COMMAND)\\s*:\\s*([a-zA-Z0-9_]+)(?:\\s*[:\\s]\\s*([^\\]]*?))?\\s*\\]",
        Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );
    private static final Map<String, Mapping> MAPPING = new LinkedHashMap<>();
    private static final Map<UUID, Deferred> DEFERRED = new HashMap<>();
    private static final int RETRY_TICKS = 5;

    static {
        map("иди", "follow_me", "follow the player / go with them", "иди за мной");
        map("поехали", "board_ship", "board the ship/airship and sit in a free seat with the player", "поехали со мной (на корабле)");
        map("слезь", "leave_ship", "stand up and leave the ship seat", "встань / слезь с корабля");
        map("не_ходи", "stop_following", "stop following the player, go about your own business", "можешь не ходить за мной");
        map("домой", "go_home", "go home", "иди домой");
        map("вести_домой", "lead_home", "lead the player back home", "выведи нас домой");
        map("хватит_вести", "stop_leading_home", "stop leading the player home", "хватит вести домой");
        map("еды", "find_food", "go find/gather food", "найди еды");
        map("дерево", "gather_wood", "go chop/gather wood", "добудь дерева");
        map("грядки", "garden_work", "work in the garden and harvest crops", "поработай на грядках");
        map("звери", "feed_animals", "feed and tend the animals", "покорми зверей");
        map("в_шахту", "mine_any", "go to the mine for various ores", "сходи в шахту за рудой");
        map("в_шахту:все", "mine_any", "go to the mine for various ores", "сходи в шахту за разной рудой");
        map("в_шахту:верх", "mine_coal_iron", "go to the mine for coal and iron", "сходи в шахту за углём и железом");
        map("в_шахту:алмазы", "mine_diamonds", "go to the mine for diamonds", "сходи в шахту за алмазами");
        map("шахта_хватит", "stop_mining", "stop mining and come back up", "хватит копать");
        map("отдай_руду", "give_ore", "give the mined ore to the player", "отдай руду игроку");
        map("разбудить", "wake_up", "wake Borya up", "разбуди Борю");
        map("оживить", "revive", "revive Borya", "воскреси Борю");
        map("наш_дом", "set_home", "mark this place as our home", "это наш дом");
        map("дом_да", "confirm_home", "confirm that this is your home now", "да, теперь живём тут");
        map("дом_времянка", "temporary_home", "say that this place is only a temporary home", "просто времянка");
        map("шахта_отмена_кирки", "cancel_mine_diamonds", "cancel the diamond mining trip", "не надо за алмазами");
        map("шахта_отмена_дождя", "cancel_mine_rain", "cancel the mine trip because of rain", "не надо в шахту");
        map("шахта_факелы_дам", "give_torches", "give Borya torches", "держи факелы");
        map("шахта_факелы_нет", "no_torches", "say you have no torches to give", "нет факелов");
        map("кровать", "set_bed", "assign the bed the player is looking at as Borya's bed", "это твоя кровать");
        map("дрова_хватит", "stop_wood", "stop chopping wood", "хватит рубить дерево");
        map("дрова_не_надо", "dont_help_wood", "don't help with wood gathering", "не надо помогать с деревом");
        map("дрова_руками", "chop_by_hand", "chop wood by hand", "руби дерево руками");
        map("дрова_можно", "may_chop", "permission to chop those trees", "можно рубить эти деревья");
        map("дрова_нельзя", "dont_chop", "do not touch those trees", "не трогай эти деревья");
        map("дрова_отдай", "give_wood", "hand over the wood", "отдай дерево");
        map("дрова_пусть", "keep_wood", "keep the wood", "пусть дерево будет у тебя");
        map("провожу", "escort_yes", "agree to escort the player", "провожу");
        map("не_провожу", "escort_no", "refuse to escort the player", "не провожу");
        map("шахта_пошли", "mine_yes", "agree to go to the mine", "пошли в шахту");
        map("шахта_нет", "mine_no", "refuse the mine trip", "не пойдём в шахту");
        map("снаряжение_пока", "gear_later", "keep current gear for now", "пока так");
        map("еда_нет", "no_food", "decline the food request", "еды нет");
        map("верстак_покажу", "show_crafting_table", "show where the crafting table should go", "сейчас покажу место для верстака");
        map("верстак_где_хочешь", "craft_table_anywhere", "put the crafting table wherever you want", "ставь верстак где хочешь");
        map("это_тебе", "gift_to_you", "the nearby item is a gift for the player", "это тебе");
        map("пинг_руда_да", "ore_offer_yes", "accept the ore offer", "пойдём к руде");
        map("пинг_руда_нет", "ore_offer_no", "decline the ore offer", "пропустим руду");
        map("pingwheel_ore_yes", "ore_offer_yes", "accept the ore offer", "пойдём к руде");
        map("pingwheel_ore_no", "ore_offer_no", "decline the ore offer", "пропустим руду");
    }

    private BoryaTools() {
    }

    private static void map(String wheelId, String name, String en, String ru) {
        MAPPING.put(wheelId, new Mapping(wheelId, name, en, ru));
    }

    public record Tagged(String command, String text) {
    }

    public record RunResult(boolean recognized, boolean ok, String label, String reason) {
        public String toolMessage() {
            if (!this.recognized) {
                return "Unknown command.";
            }
            if (this.ok) {
                return "Success: Borya has started \"" + this.label + "\".";
            }
            return "Cannot do \"" + this.label + "\""
                + (this.reason == null || this.reason.isBlank() ? "." : ": " + this.reason);
        }

        public String fallback(boolean english) {
            if (this.ok) {
                return english ? "On it." : "Сделаю.";
            }
            return english ? "Can't do that right now." : "Сейчас не могу.";
        }
    }

    private record Mapping(String wheelId, String name, String en, String ru) {
        String description() {
            return this.en + " / " + this.ru;
        }
    }

    private record Available(String name, String wheelId, String label, String description, boolean may, String whySo) {
    }

    /** OpenAI-совместимое описание инструмента; пустой массив, если у Бори вообще нет действий. */
    public static JsonArray definitions(ServerPlayer player, BoryaEntity borya) {
        JsonArray result = new JsonArray();
        List<Available> all = commands(Wheel.answer(player, borya, lookedAtBed(player)));
        if (all.isEmpty()) {
            return result;
        }
        StringBuilder description = new StringBuilder(
            "Use this whenever the player asks Borya to do something. Always call this tool to actually start the action; "
                + "never just promise it in text. You may call it more than once, in order. "
                + "For give_item fill item and count; for other commands only command is needed. Commands: "
        );
        JsonArray names = new JsonArray();
        boolean first = true;
        for (Available item : all) {
            if (!first) {
                description.append("; ");
            }
            first = false;
            description.append(item.name).append(" = ").append(item.description());
            if (!item.may) {
                description.append(" [currently unavailable: ").append(why(item)).append("]");
            }
            names.add(item.name);
        }
        JsonObject tool = new JsonObject();
        tool.addProperty("type", "function");
        JsonObject function = new JsonObject();
        function.addProperty("name", TOOL_NAME);
        function.addProperty("description", description.toString());
        JsonObject parameters = new JsonObject();
        parameters.addProperty("type", "object");
        JsonObject properties = new JsonObject();
        JsonObject command = new JsonObject();
        command.addProperty("type", "string");
        command.add("enum", names);
        command.addProperty("description", "Command name from the list, e.g. follow_me, gather_wood, find_food, go_home, mine_any, give_item.");
        properties.add("command", command);
        JsonObject item = new JsonObject();
        item.addProperty("type", "string");
        item.addProperty("description", "Only for give_item: which item to give (the player's words or a name from your bag list), e.g. cobblestone, coal, bread.");
        properties.add("item", item);
        JsonObject count = new JsonObject();
        count.addProperty("type", "integer");
        count.addProperty("description", "Only for give_item: how many to give; 0 or omit means all matching items.");
        properties.add("count", count);
        parameters.add("properties", properties);
        JsonArray required = new JsonArray();
        required.add("command");
        parameters.add("required", required);
        function.add("parameters", parameters);
        tool.add("function", function);
        result.add(tool);
        return result;
    }

    /** Правила поведения для команд: модель обязана вызвать инструмент/маркер, а не просто пообещать. */
    public static String rules(boolean english, boolean nativeTool) {
        if (english) {
            return "ACTIONS ON REQUEST\n"
                + "When the player asks or orders you to do something (come/follow, go home, chop or \"dig\" a tree, find food, "
                + "work in the garden, feed animals, go mining, hand over ore, wake up, etc.), you MUST actually perform it in this reply: "
                + (nativeTool
                    ? "call the borya_command tool (you may call it several times, in order);"
                    : "start your reply with the marker [COMMAND:name] using the exact command name from the list below;")
                + " never just say you will do it without the call. Voice recognition may garble words: understand the intent "
                + "(\"dig a tree\" = gather wood, \"come here\"/\"let's go\" = follow me, \"get something to eat\" = find food). "
                + "Do not invent refusals or excuses like hunger or tiredness: if a command truly cannot run right now, the tool "
                + "returns the real reason — briefly tell the player that reason. If the player is on a ship/airship and invites "
                + "you aboard (e.g. \"let's go with me\"), call board_ship; when they ask you to get up/off the seat, call leave_ship. "
                + "A plain \"let's go\" on foot is still follow_me. If you just asked the player a question "
                + "(for example \"Will you feed me?\") and they give you a new command instead of answering — treat it as \"not now\" "
                + "and do the command. To give/drop an item the player asked for, call give_item with item and count (0 = all) "
                + "using your bag list from your state; if you don't have it, the tool will say so. To answer what is in your bag, "
                + "just read your bag list from your state. After calling, briefly say what you are doing in your own voice.";
        }
        return "ДЕЙСТВИЯ ПО ПРОСЬБЕ\n"
            + "Если игрок просит или приказывает тебе что-то сделать (подойти / идти за ним, идти домой, нарубить или «накопать» "
            + "дерева, найти еды, поработать на грядках, покормить зверей, сходить в шахту, отдать руду, разбудить и т.п.), ты ОБЯЗАН "
            + "выполнить это в этом же ответе: "
            + (nativeTool
                ? "вызови инструмент borya_command (можно несколько раз подряд, по порядку);"
                : "начни ответ с маркера [КОМАНДА:имя] точным именем из списка ниже;")
            + " нельзя просто пообещать «сейчас нарублю» без вызова — это значит, что просьба не выполнена. "
            + "Голос может распознаваться с ошибками: понимай по смыслу («копай дерево» = рубить дерево, «подойди»/«пойдём» = иди за мной, "
            + "«добудь поесть» = найди еды). Не придумывай отказы и причины вроде голода или усталости: если действие сейчас правда нельзя, "
            + "команда вернёт настоящую причину — коротко передай её игроку. Если игрок на корабле/дирижабле и зовёт тебя с собой "
            + "(«поехали со мной»), вызови board_ship; если просит встать/слезть с сиденья — leave_ship. Обычное «пошли/поехали» "
            + "пешком — это follow_me. Если ты только что задал игроку вопрос (например, «Покормишь?»), "
            + "а он вместо ответа даёт новую команду — считай это ответом «не сейчас» и выполни команду. После вызова коротко скажи, "
            + "что делаешь, своим голосом. Если игрок просит дать/скинуть/бросить предмет — вызови give_item, укажи item и count "
            + "(0 — все подходящие) по списку своей сумки из состояния; если такого нет, инструмент сам скажет. На вопрос «что у тебя "
            + "в сумке» просто ответь по списку сумки из состояния.";
    }

    /** Короткое напоминание в конце последнего сообщения игрока: история перебивает системный промпт. */
    public static String reminder(boolean english, boolean nativeTool) {
        if (english) {
            return "[SYSTEM NOTE: this is the player's new message. If they ask or order you to do something, "
                + (nativeTool
                    ? "you MUST call the borya_command tool"
                    : "you MUST start your reply with the marker [COMMAND:name]")
                + " — promising it in text is not enough. Do not repeat old lines from the chat history; "
                + "they were said on other occasions.]";
        }
        return "[СЛУЖЕБНАЯ ПОМЕТКА: это новое сообщение игрока. Если он просит или приказывает тебе что-то сделать — "
            + (nativeTool
                ? "вызови инструмент borya_command"
                : "начни ответ с маркера [КОМАНДА:имя]")
            + ", одного обещания в тексте недостаточно. Не повторяй старые фразы из истории разговора — "
            + "они были сказаны по другому поводу.]";
    }

    /**
     * Простая подстраховка на случай, если модель не вызвала инструмент, хотя игрок явно приказал действие.
     * Срабатывает только на однозначные повелительные фразы, отрицания разбираются отдельно.
     */
    public static String guess(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String text = raw.toLowerCase(Locale.ROOT)
            .replace('ё', 'е')
            .replaceAll("[^a-zа-я0-9\\s]", " ")
            .replaceAll("\\s+", " ")
            .strip();
        // убрать обращение в начале: «боря, ...», «кот, ...»
        text = text.replaceFirst("^(?:(?:эй|ну|а)\\s+)*(?:боря|боре|borya|кот)\\s+", "").strip();
        if (text.isEmpty()) {
            return null;
        }
        // отрицания и отмены — раньше положительных команд
        if (text.matches(".*(?:не\\s+(?:ходи|иди|следуй)|отстань|не\\s+надо\\s+ходить)\\s*(?:за\\s+мной|за\\s+мною).*")
            || text.matches("^(?:отстань|не\\s+ходи\\s+за\\s+мной|можешь\\s+не\\s+ходить\\s+за\\s+мной).*")) {
            return "stop_following";
        }
        if (text.matches(".*(?:хватит|перестань|прекрати|не\\s+надо|не)\\s+(?:рубить|руби|валить|пилить|копать|копай)\\s*(?:дерев.*|дров.*|брев.*)?.*")
            || text.matches("^(?:хватит|перестань|прекрати)\\s+(?:рубить|руби).*")) {
            return text.contains("копать") || text.contains("копай") ? "stop_mining" : "stop_wood";
        }
        if (text.matches(".*(?:хватит|перестань|прекрати|не\\s+копай)\\s*(?:копать|копай)?.*") && text.contains("коп")) {
            return "stop_mining";
        }
        if (text.matches(".*(?:не\\s+надо|не\\s+ходи|не\\s+иди|отмени|отмена).*шахт.*")) {
            return text.contains("алмаз") ? "cancel_mine_diamonds" : "cancel_mine_rain";
        }
        if (text.matches(".*(?:не\\s+надо|не\\s+помогай|хватит)\\s*(?:помогать)?\\s*(?:с\\s+)?(?:дерев.*|дров.*).*")) {
            return "dont_help_wood";
        }
        if (text.matches(".*не\\s+трогай.*(?:дерев.*|дров.*|лес).*")) {
            return "dont_chop";
        }
        // положительные
        if (text.matches(".*(?:кулаками|руками).*") && text.matches(".*(?:рубить|руби|рубка).*")) {
            return "chop_by_hand";
        }
        if (text.matches("^(?:можно|разрешаю|разреши|давай)\\s+(?:тебе\\s+)?(?:рубить|порубить|срубить)\\s*(?:эти\\s+|те\\s+)?(?:дерев.*|дров.*).*")) {
            return "may_chop";
        }
        if (text.matches("^(?:отдай|верни|дай)\\s+(?:мне\\s+)?(?:дерево|дрова|деревья).*")) {
            return "give_wood";
        }
        if (text.matches("^(?:пусть|оставь)\\s+(?:дерево|дрова)\\s+(?:будет\\s+)?(?:у\\s+тебя|себе).*")) {
            return "keep_wood";
        }
        if (text.matches("^(?:(?:иди|пойди|пошли|отправляйся|спустись|давай|сходи)\\s+)*(?:в\\s+)?шахт.*")
            || text.matches("^(?:сходи|иди|пойди|пошли|отправляйся)\\s+за\\s+(?:углем|железом|алмазами|рудой).*")) {
            if (text.contains("алмаз")) return "mine_diamonds";
            if (text.contains("угл") || text.contains("желез") || text.contains("верх")) return "mine_coal_iron";
            return "mine_any";
        }
        if (text.matches("^(?:хватит|перестань|прекрати)\\s+коп.*") || text.matches("^не\\s+копай.*")) {
            return "stop_mining";
        }
        if (text.matches("^(?:отдай|дай)\\s+(?:мне\\s+)?руду.*")) {
            return "give_ore";
        }
        if (text.matches("^(?:(?:ну|давай|пожалуйста)\\s+)*(?:иди\\s+)?(?:копай|накопай|наруби|поруби|сруби|руби|добудь|принеси|заготовь|наколи)\\s+.*(?:дерев|дров|бревн).*")
            || text.matches("^(?:иди|пойди|давай|ну)\\s+(?:копай|наруби|руби)\\s+.*(?:дерев|дров|бревн).*")) {
            return "gather_wood";
        }
        if (text.matches("^(?:(?:ну|давай|пожалуйста)\\s+)*(?:иди\\s+)?(?:найди|добудь|принеси|раздобудь|поищи|ищи|поймай)\\s+.*(?:ед[аыуо]|поесть|пожрат|пищ|еду).*")) {
            return "find_food";
        }
        if (text.matches("^(?:еды\\s+нет|нет\\s+еды).*")) {
            return "no_food";
        }
        if (text.matches("^(?:(?:ну|давай|пожалуйста)\\s+)*(?:иди|пойди|пошли)\\s+домой.*")
            || text.matches("^домой.*")) {
            return "go_home";
        }
        if (text.matches("^(?:выведи|проводи|отведи|покажи\\s+дорогу)\\s+.*домой.*")) {
            return "lead_home";
        }
        if (text.matches("^(?:хватит|перестань|прекрати)\\s+вести.*")) {
            return "stop_leading_home";
        }
        if (text.matches("^(?:(?:ну|давай|пожалуйста)\\s+)*(?:иди\\s+)?(?:за\\s+мной|за\\s+мною|ко\\s+мне|сюда).*")
            || text.matches("^(?:пойдем|пошли)\\s*(?:за\\s+мной|со\\s+мной)?\\s*$")
            || text.matches("^следуй\\s+за\\s+мной.*")
            || text.matches("^подойди\\s+(?:ко\\s+мне|сюда).*")) {
            return "follow_me";
        }
        if (text.matches("^(?:(?:ну|давай|пожалуйста)\\s+)*(?:поработай|займись|помоги|иди|пойди|сделай|почини|поправь|восстанови|обработай|прополи|собери|убери)\\s+.*грядк.*")) {
            return "garden_work";
        }
        if (text.matches("^(?:покорми|накорми|позаботься|займись|иди)\\s+.*(?:звер|животн|скот|кур|коров|овец|свин).*")) {
            return "feed_animals";
        }
        if (text.matches("^(?:разбуди|буди)\\s*(?:борю|его)?.*")) {
            return "wake_up";
        }
        if (text.matches("^(?:воскреси|оживи)\\s*(?:борю|его)?.*")) {
            return "revive";
        }
        if (text.matches("^(?:держи|вот|дай)\\s+(?:тебе\\s+)?факел.*")) {
            return "give_torches";
        }
        if (text.matches("^(?:нет|без)\\s+факел.*")) {
            return "no_torches";
        }
        if (text.matches("^(?:это\\s+)?(?:наш|мой)\\s+дом.*")) {
            return "set_home";
        }
        if (text.matches("^(?:да\\s+)?(?:теперь\\s+)?живем\\s+тут.*")) {
            return "confirm_home";
        }
        if (text.matches("^(?:это\\s+)?(?:просто\\s+)?времянка.*")) {
            return "temporary_home";
        }
        if (text.matches("^(?:это\\s+)?твоя\\s+кровать.*")) {
            return "set_bed";
        }
        if (text.matches("^(?:это\\s+)?тебе\\s*$") || text.matches("^(?:это\\s+)?тебе\\s+.*")) {
            return "gift_to_you";
        }
        GiveItem.Ask ask = GiveItem.parseAsk(raw);
        if (ask != null) {
            return "give_item:" + ask.item() + ":" + ask.count();
        }
        return null;
    }

    /** Текст для локальных моделей без native tool calling: список команд и формат маркера. */
    public static String prompt(ServerPlayer player, BoryaEntity borya, boolean english) {
        List<Available> all = commands(Wheel.answer(player, borya, lookedAtBed(player)));
        if (all.isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder();
        if (english) {
            out.append("COMMANDS YOU CAN GIVE YOURSELF\n");
            out.append("If the person clearly asks or orders you to do something from this list, start your reply with ")
                .append("[COMMAND:name] ").append("(exact command name) and briefly say what you are doing. ")
                .append("For give_item use [COMMAND:give_item:item:count] (0 = all). ")
                .append("Otherwise reply normally, with no marker.\n");
        } else {
            out.append("КОМАНДЫ, КОТОРЫЕ ТЫ МОЖЕШЬ СЕБЕ ДАТЬ\n");
            out.append("Если человек явно просит или приказывает тебе сделать что-то из этого списка, начни ответ с ")
                .append("[КОМАНДА:имя] ").append("(точное имя команды) и коротко скажи, что делаешь. ")
                .append("Для give_item формат [КОМАНДА:give_item:предмет:количество] (0 — все). ")
                .append("Иначе отвечай обычно, без маркера.\n");
        }
        for (Available item : all) {
            out.append("- ").append(item.name).append(" — ").append(item.description());
            if (!item.may) {
                out.append(english ? " (unavailable now: " : " (сейчас нельзя: ").append(why(item)).append(')');
            }
            out.append('\n');
        }
        return out.toString().strip();
    }

    private static String why(Available item) {
        return item.whySo == null || item.whySo.isBlank() ? "not now" : item.whySo;
    }

    /** Разобрать маркер [КОМАНДА:имя] / [COMMAND:name] из текста модели. */
    public static Tagged parseTag(String raw) {
        if (raw == null) {
            return new Tagged(null, "");
        }
        Matcher matcher = TAG.matcher(raw);
        String command = null;
        StringBuilder rest = new StringBuilder();
        int last = 0;
        while (matcher.find()) {
            if (command == null) {
                command = matcher.group(1).toLowerCase(Locale.ROOT);
                String args = matcher.group(2);
                if (args != null && !args.isBlank()) {
                    command = command + ":" + args.strip();
                }
            }
            rest.append(raw, last, matcher.start());
            last = matcher.end();
        }
        if (command == null) {
            return new Tagged(null, raw.strip());
        }
        rest.append(raw, last, raw.length());
        String text = rest.toString().replaceFirst("^[\\s:—–-]+", "").replaceAll("\\s+", " ").strip();
        return new Tagged(command, text);
    }

    /** Выполнить команду тем же путём, что и выбор в колесе, но без старой озвучки. */
    public static RunResult run(ServerPlayer player, BoryaEntity borya, String commandName) {
        return run(player, borya, commandName, null, 0, false);
    }

    public static RunResult run(ServerPlayer player, BoryaEntity borya, String commandName, String itemName, int count) {
        return run(player, borya, commandName, itemName, count, false);
    }

    private static RunResult run(ServerPlayer player, BoryaEntity borya, String commandName, String itemName, int count, boolean retried) {
        if (commandName == null || commandName.isBlank()) {
            return new RunResult(false, false, "", "пустая команда");
        }
        String wanted = commandName.trim().toLowerCase(Locale.ROOT);
        if (wanted.equals("give_item") || wanted.startsWith("give_item:")) {
            String what = itemName;
            int howMany = Math.max(0, count);
            if (wanted.startsWith("give_item:")) {
                String rest = commandName.trim().substring("give_item:".length()).strip();
                Matcher tail = Pattern.compile("^(.*?)(?:\\s*[:|]\\s*|\\s+)(\\d+)$").matcher(rest);
                if (tail.matches()) {
                    rest = tail.group(1).strip();
                    if (howMany <= 0) {
                        try {
                            howMany = Integer.parseInt(tail.group(2));
                        } catch (NumberFormatException ignored) {
                        }
                    }
                } else if (rest.matches("\\d+") && (what == null || what.isBlank())) {
                    try {
                        howMany = Integer.parseInt(rest);
                    } catch (NumberFormatException ignored) {
                    }
                    rest = "";
                }
                if (what == null || what.isBlank()) {
                    what = rest;
                }
            }
            GiveItem.Asked asked = GiveItem.give(borya, player, what, howMany);
            String label = asked.ok() ? asked.label()
                : (what == null || what.isBlank() ? "дать предмет" : what.strip());
            return new RunResult(true, asked.ok(), label, asked.reason());
        }
        BlockPos bed = lookedAtBed(player);
        List<WheelShow.Answer> answers = Wheel.answer(player, borya, bed);
        Available found = commands(answers).stream().filter(item -> item.name.equals(wanted)).findFirst().orElse(null);
        if (found == null) {
            String wheelId = wheelIdForName(wanted);
            if (wheelId == null) {
                return new RunResult(false, false, "", "неизвестная команда");
            }
            WheelShow.Answer answer = byId(answers, wheelId);
            String label = answer == null ? wheelId : answer.text();
            String reason = answer == null || answer.whySo().isBlank() ? "сейчас так нельзя" : answer.whySo();
            return new RunResult(true, false, label, reason);
        }
        if (!found.may && !retried && "Сначала ответь Боре".equals(found.whySo) && !isPendingAnswer(found.wheelId)) {
            if (resolvePending(player, borya, bed)) {
                DEFERRED.put(player.getUUID(), new Deferred(wanted, player.serverLevel().getGameTime() + RETRY_TICKS));
                McFriend.LOGGER.info("Боря: команда «{}» отложена на {} тиков — снимаю свой вопрос", wanted, RETRY_TICKS);
                return new RunResult(true, true, found.label, "");
            }
        }
        if (!found.may) {
            return new RunResult(true, false, found.label, found.whySo == null || found.whySo.isBlank() ? "сейчас так нельзя" : found.whySo);
        }
        Boolean ok = SpeechMute.quiet(() -> {
            try {
                return Wheel.choice(player, new WheelPick(found.wheelId, bed == null ? Long.MIN_VALUE : bed.asLong()));
            } catch (RuntimeException trouble) {
                McFriend.LOGGER.warn("Боря: команда из чата/голоса «{}» упала: {}", found.name, trouble.toString());
                return false;
            }
        });
        if (!Boolean.TRUE.equals(ok)) {
            return new RunResult(true, false, found.label, "не получилось выполнить");
        }
        return new RunResult(true, true, found.label, "");
    }

    private static boolean isPendingAnswer(String wheelId) {
        return "еда_нет".equals(wheelId)
            || "не_провожу".equals(wheelId) || "провожу".equals(wheelId)
            || "шахта_нет".equals(wheelId) || "шахта_пошли".equals(wheelId)
            || "снаряжение_пока".equals(wheelId)
            || "верстак_покажу".equals(wheelId) || "верстак_где_хочешь".equals(wheelId)
            || "дрова_руками".equals(wheelId) || "дрова_можно".equals(wheelId) || "дрова_нельзя".equals(wheelId)
            || "дрова_отдай".equals(wheelId) || "дрова_пусть".equals(wheelId);
    }

    /** Игрок дал новую команду вместо ответа на вопрос Бори — отвечаем «не сейчас» и освобождаем колесо. */
    private static boolean resolvePending(ServerPlayer player, BoryaEntity borya, BlockPos bed) {
        List<String> ids = new ArrayList<>();
        if (borya.hunger().waitAnswer()) ids.add("еда_нет");
        if (borya.conduct() == BoryaEntity.SeeOff.ASKED) ids.add("не_провожу");
        if (borya.mine().waitAnswer()) ids.add("шахта_нет");
        if (borya.gear().wait2()) ids.add("снаряжение_пока");
        if (borya.stockTree().waitYourAnswer()) ids.add("верстак_где_хочешь");
        Request wood = borya.firewood();
        if (wood != null && !wood.question.isEmpty() && wood.answer.isEmpty()) {
            if ("топор".equals(wood.question)) ids.add("дрова_руками");
            else if ("твоё".equals(wood.question)) ids.add("дрова_нельзя");
        }
        if (ids.isEmpty()) {
            return false;
        }
        long bedValue = bed == null ? Long.MIN_VALUE : bed.asLong();
        boolean any = false;
        for (String id : ids) {
            any |= Boolean.TRUE.equals(SpeechMute.quiet(() -> {
                try {
                    return Wheel.choice(player, new WheelPick(id, bedValue));
                } catch (RuntimeException trouble) {
                    return false;
                }
            }));
        }
        return any;
    }

    /** Повтор отложенных команд после того, как Боря ответил на свой вопрос. */
    public static void tick(MinecraftServer server) {
        if (DEFERRED.isEmpty()) {
            return;
        }
        var iterator = DEFERRED.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            Deferred deferred = entry.getValue();
            if (player == null || !player.isAlive() || player.isSpectator()) {
                iterator.remove();
                continue;
            }
            if (player.serverLevel().getGameTime() < deferred.dueTick()) {
                continue;
            }
            iterator.remove();
            BoryaEntity borya = Wheel.nearest2(player);
            if (borya == null || !borya.isAlive()) {
                continue;
            }
            RunResult result = run(player, borya, deferred.command(), null, 0, true);
            McFriend.LOGGER.info("Боря: отложенная команда «{}» — {}", deferred.command(), result.toolMessage());
        }
    }

    private record Deferred(String command, long dueTick) {
    }

    private static List<Available> commands(List<WheelShow.Answer> answers) {
        List<Available> out = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (WheelShow.Answer answer : answers) {
            if (answer.folderWhether()) {
                continue;
            }
            String id = answer.id();
            if (id.startsWith("дерево:")) {
                String suffix = id.substring("дерево:".length());
                add(out, seen, new Available(
                    "gather_wood_" + suffix, id, answer.text(),
                    "gather wood (" + suffix + ") / добыть дерева (" + suffix + ")", answer.may(), answer.whySo()
                ));
                if ("16".equals(suffix)) {
                    add(out, seen, new Available(
                        "gather_wood", id, answer.text(),
                        "go chop/gather wood / добудь дерева", answer.may(), answer.whySo()
                    ));
                }
                continue;
            }
            Mapping mapping = MAPPING.get(id);
            if (mapping != null) {
                add(out, seen, new Available(
                    mapping.name, id, answer.text(), mapping.description(), answer.may(), answer.whySo()
                ));
            }
        }
        add(out, seen, new Available(
            "give_item", "give_item", "дать предмет",
            "give/drop an item from your bag to the player: set item (what to give, from the player's words or your bag list) "
                + "and count (how many; 0 or omitted = all)",
            true, ""
        ));
        return out;
    }

    private static void add(List<Available> out, Set<String> seen, Available item) {
        if (seen.add(item.name)) {
            out.add(item);
        }
    }

    private static WheelShow.Answer byId(List<WheelShow.Answer> answers, String id) {
        for (WheelShow.Answer answer : answers) {
            if (answer.id().equals(id)) {
                return answer;
            }
        }
        return null;
    }

    private static String wheelIdForName(String name) {
        for (Mapping mapping : MAPPING.values()) {
            if (mapping.name.equals(name)) {
                return mapping.wheelId;
            }
        }
        if ("gather_wood".equals(name)) {
            return "дерево";
        }
        if (name.startsWith("gather_wood_")) {
            return "дерево:" + name.substring("gather_wood_".length());
        }
        return null;
    }

    private static BlockPos lookedAtBed(ServerPlayer player) {
        try {
            HitResult hit = player.pick(6.0, 0.0F, false);
            if (hit instanceof BlockHitResult block && hit.getType() == HitResult.Type.BLOCK
                && player.level().getBlockState(block.getBlockPos()).getBlock() instanceof BedBlock) {
                return Wheel.bed(player, block.getBlockPos().asLong());
            }
        } catch (RuntimeException ignored) {
        }
        return null;
    }
}
