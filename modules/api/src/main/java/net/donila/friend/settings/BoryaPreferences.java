package net.donila.friend.settings;

import java.util.Locale;
import net.donila.friend.mind.Settings;

/** Player-facing behaviour flags already stored in mcfriend.json. */
public final class BoryaPreferences {
    private static final double[] HEARING = {4, 8, 16, 32, 64};
    public static final double MIN_SPEECH = 0.5;
    public static final double MAX_SPEECH = 4.0;

    private BoryaPreferences() {
    }

    public static String hearingText() {
        double value = Settings.get().hearingRange;
        if (value == Math.rint(value)) return Long.toString(Math.round(value));
        return Double.toString(value);
    }

    public static void cycleHearing() {
        Settings settings = Settings.get();
        double current = settings.hearingRange;
        double next = HEARING[0];
        for (double step : HEARING) {
            if (current < step - 0.01) {
                next = step;
                break;
            }
        }
        settings.hearingRange = next;
        settings.save();
    }

    public static double speechSpeed() {
        return Settings.get().speechSpeed();
    }

    public static String speechText() {
        return String.format(Locale.ROOT, "%.1f", speechSpeed());
    }

    public static void setSpeechSpeed(double value) {
        Settings.get().speechSpeed = Math.max(MIN_SPEECH, Math.min(MAX_SPEECH, value));
    }

    public static void saveSpeechSpeed() {
        Settings.get().save();
    }

    public static boolean voiceInput() {
        return Settings.get().voiceInput;
    }

    public static void toggleVoiceInput() {
        Settings settings = Settings.get();
        settings.voiceInput = !settings.voiceInput;
        settings.save();
    }

    public static boolean explain() {
        return Settings.get().explain;
    }

    public static void toggleExplain() {
        Settings settings = Settings.get();
        settings.explain = !settings.explain;
        settings.save();
    }

    public static boolean showPaths() {
        return Settings.get().showPaths;
    }

    public static void togglePaths() {
        Settings settings = Settings.get();
        settings.showPaths = !settings.showPaths;
        settings.save();
    }

    public static boolean lay() {
        return Settings.get().lay;
    }

    public static void toggleLay() {
        Settings settings = Settings.get();
        settings.lay = !settings.lay;
        settings.save();
    }
}
