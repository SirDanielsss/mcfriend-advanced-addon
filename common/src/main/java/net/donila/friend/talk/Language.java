package net.donila.friend.talk;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import net.donila.friend.McFriend;

/**
 * Язык интерфейса клиента и словари переводов.
 *
 * <p>Состояние здесь — язык <b>этого клиента</b>, его ставит клиент из настроек игры. Оно нужно
 * только для рисования интерфейса: {@link #т(String)} подставляет перевод из {@code lang/ui_<код>.json}.
 * Сервер им не пользуется: язык игрока на сервере хранит {@link ЯзыкИгрока}, а в данные Бори кладутся
 * тексты реплики на всех языках, для которых есть перевод: показывает нужный клиент. Иначе в одиночной
 * игре встроенный сервер и клиент делили бы один язык, а гости по сети не получили бы свой.
 *
 * <p>Код языка мода — часть локали Minecraft до «_»: {@code fr_fr} и {@code fr_ca} → {@code fr},
 * {@code pt_br} и {@code pt_pt} → {@code pt}. Русский ({@code ru}) — исходник: ключи словарей и реплики
 * в {@code lines/} написаны по-русски. Цепочка запасных вариантов: свой язык → английский → русский.
 * Нет строки в {@code ui_fr.json} — берётся из {@code ui_en.json}, нет и там — русская как есть.
 */
public final class Language {
    /** Исходный язык: ключи словарей и реплики {@code lines/}. */
    public static final String SOURCE = "ru";
    /** Запасной язык для всех переводов. */
    public static final String FALLBACK = "en";
    /**
     * Языки, которые мод умеет показывать кроме русского: реплики сервер читает из {@code lines_<код>/}
     * и кладёт в облачко, словарь интерфейса — {@code ui_<код>.json}. Любой другой код сразу считается
     * английским. Новый язык добавляется сюда.
     */
    public static final List<String> LANGUAGES = List.of("en", "fr", "pt", "de", "zh", "ja");
    /** Самая длинная локаль, которую мод запоминает: столько же пропускает пакет {@code player_language}. */
    public static final int MAX_LOCALE_LENGTH = 32;
    private static final Pattern LOCALE = Pattern.compile("[a-z0-9]+([_-][a-z0-9]+)*");
    private static final String DICTIONARY = "assets/mcfriend/lang/ui_%s.json";
    private static final Gson GSON = new Gson();
    private static volatile String code = "ru_ru";
    private static final Map<String, Map<String, String>> DICTIONARIES = new ConcurrentHashMap<>();

    private Language() {
    }

    /** Запомнить язык клиента (только на клиенте). */
    public static void install(String language) {
        if (language == null || language.isBlank()) {
            return;
        }
        String newName = language.trim().toLowerCase(Locale.ROOT);
        if (!newName.equals(code)) {
            code = newName;
            McFriend.LOGGER.info("Боря: язык клиента — {}", newName);
        }
    }

    /** Локаль Minecraft этого клиента ({@code ru_ru}, {@code en_us}, {@code pt_br}…). */
    public static String code() {
        return code;
    }

    /**
     * Годится ли строка в локаль Minecraft: не длиннее {@link #MAX_LOCALE_LENGTH}, только латинские буквы,
     * цифры, «_» и «-» между ними ({@code pt_br}). Регистр не важен.
     */
    public static boolean validLocale(String locale) {
        if (locale == null) {
            return false;
        }
        String lower = locale.trim().toLowerCase(Locale.ROOT);
        return !lower.isEmpty() && lower.length() <= MAX_LOCALE_LENGTH && LOCALE.matcher(lower).matches();
    }

    /**
     * Код языка мода по локали Minecraft: {@code pt_br} → {@code pt}; пустая локаль — русский.
     * Код не из {@link #LANGUAGES} и не русский заменяется на английский: словарь для него всё равно
     * не читается, а так он не попадает в кеш словарей.
     */
    public static String lang(String locale) {
        String code = rawLang(locale);
        return SOURCE.equals(code) || LANGUAGES.contains(code) ? code : FALLBACK;
    }

    private static String rawLang(String locale) {
        if (locale == null || locale.isBlank()) {
            return SOURCE;
        }
        String lower = locale.trim().toLowerCase(Locale.ROOT);
        int cut = lower.indexOf('_');
        if (cut < 0) {
            cut = lower.indexOf('-');
        }
        return cut > 0 ? lower.substring(0, cut) : lower;
    }

    /** Код языка мода этого клиента. */
    public static String lang() {
        return lang(code);
    }

    /** Английский ли язык этого клиента. Серверному коду это не нужно: см. {@link ЯзыкИгрока}. */
    public static boolean english2() {
        return english2(code);
    }

    /** Английский ли язык с таким кодом ({@code en_us}, {@code en_gb}…). */
    public static boolean english2(String code) {
        return FALLBACK.equals(lang(code));
    }

    /** Русский ли язык этого клиента: тогда текст показывается как есть, без словарей. */
    public static boolean isRussian() {
        return isRussian(code);
    }

    /** Русский ли язык с таким кодом локали ({@code ru_ru}). */
    public static boolean isRussian(String locale) {
        return SOURCE.equals(lang(locale));
    }

    /** Перевод для интерфейса клиента: по его языку. Русский и незнакомые строки не трогаем. */
    public static String tr(String russian) {
        return translate(code, russian);
    }

    /** Английский перевод строки из словаря, какой бы язык ни был выбран. Нет перевода — исходная строка. */
    public static String english(String russian) {
        return translate(FALLBACK, russian);
    }

    /**
     * Перевод строки на язык локали {@code locale} по цепочке: свой словарь → английский → русский.
     * Для русской локали строка возвращается как есть.
     */
    public static String translate(String locale, String russian) {
        if (russian == null || russian.isEmpty()) {
            return russian;
        }
        String target = lang(locale);
        if (SOURCE.equals(target)) {
            return russian;
        }
        String found = lookup(target, russian);
        if (found == null && !FALLBACK.equals(target)) {
            found = lookup(FALLBACK, russian);
        }
        return found == null ? russian : found;
    }

    /** Перевод только из словаря языка {@code lang} (код мода: {@code en}, {@code fr}…), без запасных; нет — {@code null}. */
    public static String lookup(String lang, String russian) {
        if (russian == null || russian.isEmpty() || lang == null || SOURCE.equals(lang)) {
            return null;
        }
        String found = dictionary(lang).get(russian);
        return found == null || found.isEmpty() ? null : found;
    }

    private static Map<String, String> dictionary(String lang) {
        // Только коды из LANGUAGES: иначе каждый новый код от клиента навсегда оставлял бы в кеше пустую карту.
        if (!LANGUAGES.contains(lang)) {
            return Map.of();
        }
        Map<String, String> ready = DICTIONARIES.get(lang);
        if (ready != null) {
            return ready;
        }
        String path = String.format(Locale.ROOT, DICTIONARY, lang);
        Map<String, String> loaded = new HashMap<>();
        try (InputStream in = Language.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null) {
                if (FALLBACK.equals(lang)) {
                    McFriend.LOGGER.warn("Боря: {} не найден, интерфейс останется русским", path);
                }
            } else {
                Map<String, String> read = GSON.fromJson(
                    new InputStreamReader(in, StandardCharsets.UTF_8),
                    new TypeToken<Map<String, String>>() {}.getType());
                if (read != null) {
                    loaded.putAll(read);
                }
            }
        } catch (Exception e) {
            McFriend.LOGGER.warn("Боря: {} не прочитался — {}", path, e.toString());
        }
        Map<String, String> result = Collections.unmodifiableMap(loaded);
        DICTIONARIES.putIfAbsent(lang, result);
        return DICTIONARIES.get(lang);
    }
}
