package net.donila.friend.settings;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.module.FriendModules;
import net.donila.friend.platform.Platform;

/** Enable flags of modules that can run in this game: missing mods are omitted. Boats stay on and are not listed. */
public final class IntegrationOptions {
    private static final String EMOTECRAFT = "emotecraft";
    private static final String[] IDS = {
        "carryon",
        "farmersdelight",
        "dynamictrees",
        EMOTECRAFT,
        "exposure",
        "handlight",
        "patpat",
        "pingwheel",
        "playerrevive",
        "gravestone",
        "corpse",
        "toughasnails"
    };

    private IntegrationOptions() {
    }

    public static List<String> available() {
        List<String> ids = new ArrayList<String>();
        for (String id : IDS) {
            if (supported(id)) ids.add(id);
        }
        return ids;
    }

    private static boolean supported(String id) {
        // EmotecraftBridge skips FriendModules.register while the toggle is off, so its requirement is checked here.
        if (EMOTECRAFT.equals(id)) return FriendModules.defined(id) && Platform.get().isModLoaded(id);
        return FriendModules.supported(id);
    }

    public static boolean enabled(String id) {
        return FriendModules.option(id, true);
    }

    public static void toggle(String id) {
        FriendModules.setOption(id, !enabled(id));
    }
}
