package net.donila.friend.settings;

import net.donila.friend.mind.Settings;

/**
 * On/off switch for reactions when a player hits Borya (#141).
 * Default is on. Stored as {@code reactToHits} in mcfriend.json.
 */
public final class HitReactions {
    private HitReactions() {
    }

    public static boolean enabled() {
        return Settings.get().reactToHits;
    }

    public static void setEnabled(boolean enabled) {
        Settings settings = Settings.get();
        settings.reactToHits = enabled;
        settings.save();
    }

    public static void toggle() {
        setEnabled(!enabled());
    }
}
