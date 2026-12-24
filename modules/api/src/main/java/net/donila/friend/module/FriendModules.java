package net.donila.friend.module;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import net.donila.friend.settings.SettingsFile;
import net.donila.friend.module.boats.BoatModule;
import net.donila.friend.module.dynamictrees.DynamicTreesModule;
import java.util.UUID;
import java.util.function.Supplier;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.SeasonalWork;
import net.donila.friend.task.ToughAsNails;
import net.donila.friend.module.carryon.CarryOnModule;
import net.donila.friend.module.handlight.HandLightModule;
import net.donila.friend.module.patpat.PatPatModule;
import net.donila.friend.platform.Platform;

public final class FriendModules {
    private static final List<FriendModule> active = new ArrayList<>();
    private static final Map<String, String> defaults = new LinkedHashMap<>();
    private static final Map<String, String> requiredMods = new LinkedHashMap<>();
    private static SettingsFile settings;

    private FriendModules() {}

    public static void init() {
        init(() -> {});
    }

    public static void init(Runnable optionalModules) {
        active.clear();
        defaults.clear();
        requiredMods.clear();
        Path directory = Platform.get().configDir();
        SettingsFile legacy = new SettingsFile(directory.resolve("mcfriend-modules.properties"));
        Properties migrated = new Properties();
        for (String key : new String[]{"carryon", "carryon.ownerOnly", "carryon.remarks"}) {
            String value = legacy.get(key, null);
            if (value != null) migrated.setProperty(key, value);
        }
        settings = new SettingsFile(directory.resolve("mcfriend-server.properties"), migrated);
        define("carryon.ownerOnly", "true");
        define("carryon.remarks", "true");
        BoatModule.registerSettings();
        register("carryon", "carryon", CarryOnModule::new);
        ensureOn("boats");
        register("boats", null, BoatModule::new);
        define("dynamictrees.felling", "true");
        define("dynamictrees.planting", "true");
        define("exposure", "true");
        define("exposure.captions", "true");
        define("exposure.diary", "true");
        define("exposure.remarks", "true");
        define("exposure.pose", "true");
        define("farmersdelight", "true");
        define("farmersdelight.tomatoes", "true");
        define("farmersdelight.wildCrops", "true");
        define("farmersdelight.food", "true");
        define("patpat.remarks", "true");
        define("patpat.grumble", "true");
        define("patpat.diary", "true");
        define("handlight.remarks", "true");
        define("handlight.diary", "true");
        define("pingwheel", "true");
        define("pingwheel.commands", "true");
        define("pingwheel.range", "16");
        define("pingwheel.oreOffers", "true");
        define("pingwheel.hostileMobs", "true");
        define("pingwheel.remarks", "true");
        define("pingwheel.diary", "true");
        register("patpat", "patpat", PatPatModule::new);
        register("handlight", null, HandLightModule::new);
        register("dynamictrees", "dynamictrees", DynamicTreesModule::new);
        WildlifeModule.register();
        ZombieAwarenessModule.register();
        Weather2Module.register();
        SeasonalWork.register();
        ToughAsNails.register();
        SecurityCraftProtection.register();
        optionalModules.run();
        settings.createIfMissing(defaults);
        Platform.get().events().serverStarted(server -> {
            for (FriendModule module : active) module.serverStarted();
        });
    }

    /**
     * Boats have no menu toggle. A saved {@code boats=false} from the old one must not leave them off.
     */
    private static void ensureOn(String id) {
        define(id, "true");
        if (!option(id, true)) settings.set(id, "true");
    }

    public static void register(String id, String requiredMod, Supplier<FriendModule> create) {
        define(id, "true");
        requiredMods.put(id, requiredMod);
        if (!option(id, true) || (requiredMod != null && !Platform.get().isModLoaded(requiredMod))) return;
        for (FriendModule existing : active) {
            if (existing.id().equals(id)) return;
        }
        FriendModule module = create.get();
        module.init();
        active.add(module);
    }

    /**
     * The module was registered and the mod it needs, if any, is loaded, so switching it on can take effect.
     * Unlike {@link #enabled}, this stays true while the module is switched off.
     */
    public static boolean supported(String id) {
        if (!requiredMods.containsKey(id)) return false;
        String requiredMod = requiredMods.get(id);
        return requiredMod == null || Platform.get().isModLoaded(requiredMod);
    }

    public static void define(String key, String fallback) {
        defaults.putIfAbsent(key, fallback);
    }

    public static boolean defined(String key) {
        return defaults.containsKey(key);
    }

    public static void setOption(String key, boolean value) {
        if (settings == null || !defined(key)) return;
        settings.set(key, Boolean.toString(value));
    }

    public static boolean option(String key, boolean fallback) {
        String value = value(key);
        if ("true".equalsIgnoreCase(value)) return true;
        if ("false".equalsIgnoreCase(value)) return false;
        return fallback;
    }

    public static String text(String key, String fallback) {
        return settings.get(key, fallback);
    }

    static String value(String key) {
        return settings.get(key, defaults.get(key));
    }

    public static int integer(String key, int minimum, int maximum) {
        int fallback = Integer.parseInt(defaults.get(key));
        try {
            int value = Integer.parseInt(settings.get(key, Integer.toString(fallback)).trim());
            return value >= minimum && value <= maximum ? value : fallback;
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    public static boolean ridingWithPlayer(BoryaEntity borya) {
        return enabled("boats") && BoatModule.passenger(borya);
    }

    public static boolean enabled(String id) {
        for (FriendModule module : active) if (module.id().equals(id)) return true;
        return false;
    }

    public static void clientStarted() {
        for (FriendModule module : active) module.clientStarted();
    }

    public static void tick(BoryaEntity borya) {
        for (FriendModule module : active) module.tick(borya);
    }

    public static boolean canPickUp(BoryaEntity borya, UUID player) {
        for (FriendModule module : active) if (!module.canPickUp(borya, player)) return false;
        return true;
    }
}
