package net.donila.friend.settings;

import java.util.regex.Pattern;

/** Hides API keys in text that might be logged. Never pass a raw key to a logger. */
public final class Secrets {
    private static final Pattern KEY_FIELD = Pattern.compile("\"apiKey\"\\s*:\\s*\"(?:\\\\.|[^\"\\\\])*\"");
    private static final Pattern BEARER = Pattern.compile("(?i)bearer\\s+\\S+");
    private static final Pattern SK = Pattern.compile("sk-[A-Za-z0-9_\\-]{6,}");

    private Secrets() {
    }

    public static String redact(String message) {
        if (message == null || message.isEmpty()) return "";
        String cleaned = KEY_FIELD.matcher(message).replaceAll("\"apiKey\":\"***\"");
        cleaned = BEARER.matcher(cleaned).replaceAll("Bearer ***");
        return SK.matcher(cleaned).replaceAll("sk-***");
    }

    public static String mask(String secret) {
        if (secret == null || secret.isEmpty()) return "";
        StringBuilder out = new StringBuilder(secret.length());
        for (int i = 0; i < secret.length(); i++) out.append('\u2022');
        return out.toString();
    }
}
