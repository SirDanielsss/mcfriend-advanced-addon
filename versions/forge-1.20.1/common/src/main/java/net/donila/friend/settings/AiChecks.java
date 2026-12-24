package net.donila.friend.settings;

import java.net.URI;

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
        String address = provider.fixedUrl() != null ? provider.fixedUrl() : url;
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
