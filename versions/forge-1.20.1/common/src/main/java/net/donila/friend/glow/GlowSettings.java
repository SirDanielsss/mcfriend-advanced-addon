package net.donila.friend.glow;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.donila.friend.platform.Platform;
import net.donila.friend.settings.SettingsFile;

public final class GlowSettings {
    public static final int DEFAULT_GLOW = 0xFFFFFF;
    public static final int DEFAULT_MARKER = 0xFFFF55;
    private static SettingsFile preferences;
    private static int glow = DEFAULT_GLOW;
    private static int marker = DEFAULT_MARKER;

    private GlowSettings() {
    }

    private static Path file() {
        return Platform.get().configDir().resolve("borya-glow.json");
    }

    public static void load() {
        preferences = SettingsFile.client();
        Path legacy = file();
        try {
            if (Files.isRegularFile(legacy)) {
                String json = Files.readString(legacy);
                glow = color(json, "glow", DEFAULT_GLOW);
                marker = color(json, "marker", DEFAULT_MARKER);
            }
        } catch (IOException ignored) {
            glow = DEFAULT_GLOW;
            marker = DEFAULT_MARKER;
        }
        String colors = preferences.get("glow.colors", null);
        if (colors != null) {
            String[] parts = colors.split(",");
            if (parts.length == 2) {
                try {
                    glow = Integer.parseInt(parts[0], 16) & 0xFFFFFF;
                    marker = Integer.parseInt(parts[1], 16) & 0xFFFFFF;
                } catch (NumberFormatException ignored) {
                    // Retain the legacy values or defaults.
                }
            }
        }
    }

    public static int glow() {
        return glow;
    }

    public static int marker() {
        return marker;
    }

    public static void set(int glowColor, int markerColor) {
        glow = glowColor & 0xFFFFFF;
        marker = markerColor & 0xFFFFFF;
        preferences.set("glow.colors", hex(glow) + "," + hex(marker));
    }

    public static int red(int rgb) {
        return (rgb >> 16) & 255;
    }

    public static int green(int rgb) {
        return (rgb >> 8) & 255;
    }

    public static int blue(int rgb) {
        return rgb & 255;
    }

    public static String hex(int rgb) {
        return String.format("%06X", rgb & 0xFFFFFF);
    }

    private static int color(String json, String key, int fallback) {
        int at = json.indexOf("\"" + key + "\"");
        if (at < 0) {
            return fallback;
        }
        int colon = json.indexOf(':', at);
        int quote = json.indexOf('"', colon + 1);
        int end = json.indexOf('"', quote + 1);
        if (colon < 0 || quote < 0 || end < 0) {
            return fallback;
        }
        String raw = json.substring(quote + 1, end).trim();
        if (raw.startsWith("#")) {
            raw = raw.substring(1);
        }
        try {
            return Integer.parseInt(raw, 16) & 0xFFFFFF;
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }
}
