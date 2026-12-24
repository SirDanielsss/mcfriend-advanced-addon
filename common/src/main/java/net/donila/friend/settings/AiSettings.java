package net.donila.friend.settings;

import java.util.LinkedHashMap;
import java.util.Map;
import net.donila.friend.mind.Settings;

/** Reads and writes the AI block of mcfriend.json without logging the API key. */
public final class AiSettings {
    private AiSettings() {
    }

    public static String providerId() {
        String id = Settings.get().provider;
        return id == null ? "" : id;
    }

    /** Empty id is shown as the custom provider and is not written until the player chooses one. */
    public static AiProvider displayed() {
        String id = providerId();
        if (id.isEmpty()) return AiProvider.COMPATIBLE;
        return AiProvider.fromId(id);
    }

    public static void cycle() {
        AiProvider[] all = AiProvider.values();
        AiProvider current = displayed();
        int index = current == null ? -1 : current.ordinal();
        select(all[(index + 1) % all.length]);
    }

    public static void select(AiProvider next) {
        Settings settings = Settings.get();
        AiProvider previous = AiProvider.fromId(settings.provider);
        keepKey(settings);
        settings.provider = next.id();
        settings.url = next.selectedUrl(previous, settings.url);
        if (previous != next && !next.suggestedModel().isEmpty()) {
            settings.model = next.suggestedModel();
        }
        settings.apiKey = next.usesKey() ? storedKey(settings, next) : "";
        settings.save();
    }

    public static boolean nativeTools() {
        return displayed() != null && displayed().nativeTools();
    }

    public static boolean enabled() {
        return Settings.get().enabled;
    }

    public static void toggleEnabled() {
        Settings settings = Settings.get();
        settings.enabled = !settings.enabled;
        settings.save();
    }

    public static String url() {
        String url = Settings.get().url;
        return url == null ? "" : url;
    }

    public static String model() {
        String model = Settings.get().model;
        return model == null ? "" : model;
    }

    public static String apiKey() {
        String key = Settings.get().apiKey;
        return key == null ? "" : key;
    }

    public static String temperatureText() {
        return trimNumber(Settings.get().temperature);
    }

    public static String tokensText() {
        return Integer.toString(Settings.get().maxTokens);
    }

    public static String timeoutText() {
        return Integer.toString(Settings.get().timeoutSeconds);
    }

    public static String contextText() {
        return Integer.toString(Settings.get().contextTokens);
    }

    public static String reasoning() {
        String value = Settings.get().reasoning;
        if ("low".equals(value) || "high".equals(value) || "max".equals(value)) return value;
        return "off";
    }

    public static void cycleReasoning() {
        String next = switch (reasoning()) {
            case "off" -> "low";
            case "low" -> "high";
            case "high" -> "max";
            default -> "off";
        };
        Settings settings = Settings.get();
        settings.reasoning = next;
        settings.save();
    }

    public static boolean tryModel(String text) {
        if (text == null || text.trim().isEmpty()) return false;
        Settings settings = Settings.get();
        settings.model = text.trim();
        settings.save();
        return true;
    }

    public static boolean tryUrl(String text) {
        String normalized = AiChecks.normalizeUrl(text);
        if (text == null || !AiChecks.validUrl(normalized)) return false;
        Settings settings = Settings.get();
        settings.url = normalized;
        settings.save();
        return true;
    }

    public static boolean tryTemperature(String text) {
        if (!AiChecks.validTemperature(text)) return false;
        Settings settings = Settings.get();
        settings.temperature = AiChecks.parseDouble(text);
        settings.save();
        return true;
    }

    public static boolean tryTokens(String text) {
        if (!AiChecks.validInt(text, 1, 8192)) return false;
        Settings settings = Settings.get();
        settings.maxTokens = AiChecks.parseInt(text);
        settings.save();
        return true;
    }

    public static boolean tryTimeout(String text) {
        if (!AiChecks.validInt(text, 1, 600)) return false;
        Settings settings = Settings.get();
        settings.timeoutSeconds = AiChecks.parseInt(text);
        settings.save();
        return true;
    }

    public static boolean tryContext(String text) {
        if (!AiChecks.validInt(text, 0, 2_000_000)) return false;
        Settings settings = Settings.get();
        settings.contextTokens = AiChecks.parseInt(text);
        settings.save();
        return true;
    }

    public static void setApiKey(String text) {
        Settings settings = Settings.get();
        settings.apiKey = text == null ? "" : text;
        keepKey(settings);
        settings.save();
    }

    /** Remembers the live key under the provider that owns it. Empty provider counts as custom. */
    private static void keepKey(Settings settings) {
        if (settings.apiKey == null) settings.apiKey = "";
        AiProvider owner = AiProvider.fromId(settings.provider);
        if (owner == null) owner = AiProvider.COMPATIBLE;
        if (!owner.usesKey()) return;
        keys(settings).put(owner.id(), settings.apiKey);
    }

    private static String storedKey(Settings settings, AiProvider provider) {
        String saved = keys(settings).get(provider.id());
        return saved == null ? "" : saved;
    }

    private static Map<String, String> keys(Settings settings) {
        if (settings.providerKeys == null) settings.providerKeys = new LinkedHashMap<String, String>();
        return settings.providerKeys;
    }

    public static String status(String url, String model, String apiKey, String temperature, String tokens, String timeout) {
        Settings settings = Settings.get();
        return AiChecks.status(settings.provider, settings.enabled, url, model, apiKey, temperature, tokens, timeout);
    }

    public static String status(String url, String model, String apiKey, String temperature, String tokens, String timeout, String context) {
        Settings settings = Settings.get();
        String state = AiChecks.status(settings.provider, settings.enabled, url, model, apiKey, temperature, tokens, timeout);
        if (!"mcfriend.settings.ai.ok".equals(state)) return state;
        if (!AiChecks.validInt(context, 0, 2_000_000)) return "mcfriend.settings.ai.error.context";
        return state;
    }

    private static String trimNumber(double value) {
        String text = Double.toString(value);
        if (text.endsWith(".0")) return text.substring(0, text.length() - 2);
        return text;
    }
}
