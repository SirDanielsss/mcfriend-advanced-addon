package net.donila.friend.settings;

import java.net.URI;
import java.util.Locale;

/** Pure checks for the AI page. Returns a translation key, never a secret. */
public final class AiChecks {
    private AiChecks() {
    }

    public static String status(String providerId, boolean enabled, String url, String model, String apiKey,
                                String temperature, String maxTokens, String timeout) {
        if (!enabled) return "mcfriend.settings.ai.off";
        if (providerId != null && !providerId.isEmpty() && AiProvider.fromId(providerId) == null) {
            return "mcfriend.settings.ai.error.provider";
        }
        AiProvider provider = AiProvider.fromId(providerId);
        if (provider == null) provider = AiProvider.COMPATIBLE;
        String address = provider.fixedUrl() != null ? provider.fixedUrl() : normalizeUrl(url);
        if (!validUrl(address)) return "mcfriend.settings.ai.error.url";
        if (model == null || model.trim().isEmpty()) return "mcfriend.settings.ai.error.model";
        if (provider.requiresKey() && (apiKey == null || apiKey.isEmpty())) return "mcfriend.settings.ai.error.key";
        if (!validTemperature(temperature)) return "mcfriend.settings.ai.error.temperature";
        if (!validInt(maxTokens, 1, 8192)) return "mcfriend.settings.ai.error.tokens";
        if (!validInt(timeout, 1, 600)) return "mcfriend.settings.ai.error.timeout";
        return "mcfriend.settings.ai.ok";
    }

    public static boolean validUrl(String url) {
        if (url == null) return false;
        String trimmed = url.trim();
        if (trimmed.isEmpty() || trimmed.indexOf(' ') >= 0) return false;
        try {
            URI uri = URI.create(trimmed);
            String scheme = uri.getScheme();
            if (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme)) return false;
            String host = uri.getHost();
            return host != null && !host.isEmpty();
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Accepts what people actually paste: a bare host:port, a base URL, /v1 or a full chat completions URL.
     * The result is always the chat completions endpoint when the input looks like an OpenAI-compatible base.
     */
    public static String normalizeUrl(String url) {
        if (url == null) return "";
        String text = url.trim();
        if (text.isEmpty()) return text;
        if (!text.matches("(?i)^[a-z][a-z0-9+.-]*://.*")) {
            text = "http://" + text;
        }
        String query = "";
        int question = text.indexOf('?');
        if (question >= 0) {
            query = text.substring(question);
            text = text.substring(0, question);
        }
        while (text.endsWith("/")) {
            text = text.substring(0, text.length() - 1);
        }
        String lower = text.toLowerCase(Locale.ROOT);
        if (lower.endsWith("/chat/completions")) return text + query;
        if (lower.endsWith("/models")) {
            return text.substring(0, text.length() - "/models".length()) + "/chat/completions" + query;
        }
        if (lower.endsWith("/v1")) return text + "/chat/completions" + query;
        int scheme = text.indexOf("://");
        String authorityAndPath = scheme >= 0 ? text.substring(scheme + 3) : text;
        if (authorityAndPath.indexOf('/') < 0) {
            return text + "/v1/chat/completions" + query;
        }
        return text + query;
    }

    /** Returns the /models URL for a chat completions endpoint, or null for a custom path. */
    public static String modelsUrl(String url) {
        String normalized = normalizeUrl(url);
        int question = normalized.indexOf('?');
        String path = question >= 0 ? normalized.substring(0, question) : normalized;
        String query = question >= 0 ? normalized.substring(question) : "";
        String lower = path.toLowerCase(Locale.ROOT);
        if (!lower.endsWith("/chat/completions")) return null;
        return path.substring(0, path.length() - "/chat/completions".length()) + "/models" + query;
    }

    public static boolean validTemperature(String text) {
        Double value = parseDouble(text);
        return value != null && value >= 0.0 && value <= 2.0;
    }

    public static boolean validInt(String text, int least, int most) {
        Integer value = parseInt(text);
        return value != null && value >= least && value <= most;
    }

    public static Double parseDouble(String text) {
        if (text == null) return null;
        try {
            return Double.valueOf(text.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Integer parseInt(String text) {
        if (text == null) return null;
        try {
            return Integer.valueOf(text.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
