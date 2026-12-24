/*
 * Decompiled with CFR 0.152.
 * Порт 1.21.1 -> 1.16.5 (yarn): Fabric-ивенты заменены на SPI Platform.get().client();
 * создание мира: createIntegratedServerLoader/WorldPresets/DataConfiguration (1.21) ->
 * startIntegratedServer(String)/createWorld(String,LevelInfo,DynamicRegistryManager.Impl,GeneratorOptions)
 * + GeneratorOptions.getDefaultOptions(...).withHardcore(false, OptionalLong.of(ЗЕРНО)) (1.16.5).
 */
package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;
import net.donila.friend.platform.Platform;

import java.io.IOException;
import java.util.OptionalLong;
import net.donila.friend.McFriend;
import net.donila.friend.debug.Check;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.resource.DataPackSettings;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.util.registry.DynamicRegistryManager;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.level.LevelInfo;
import net.minecraft.world.level.storage.LevelStorage;

@ClientOnly
public final class ClientCheck {
    private static KeyBinding key;
    private static int enteredTick;
    private static final int GIVE_LOAD_THROUGH = 40;
    private static boolean deleteDeparture;
    private static int deleteAcrossPrep;

    private ClientCheck() {
    }

    public static void register() {
        if (!Platform.get().isDevelopment()) {
            return;
        }
        key = Platform.get().client().registerKeyBinding(new KeyBinding("key.mcfriend.check", InputUtil.Type.KEYSYM, 79, "category.mcfriend"));
        Platform.get().client().tickEnd(ClientCheck::tick);
        Platform.get().client().screenInit((game, SCREEN_N, width, height) -> {
            if (SCREEN_N instanceof TitleScreen) {
                Platform.get().client().screenKeyPress(SCREEN_N, (eh, code, scan, mods) -> {
                    if (key.matchesKey(code, scan) && game.currentScreen == eh) {
                        if (Screen.hasControlDown() && Screen.hasShiftDown()) {
                            ClientCheck.opensDeparture(game);
                        } else {
                            ClientCheck.opens2(game);
                        }
                    }
                });
            }
        });
    }

    private static void tick(MinecraftClient game) {
        IntegratedServer go2 = game.getServer();
        if (go2 != null && Check.trash((MinecraftServer)go2)) {
            deleteDeparture = true;
        }
        if (deleteDeparture && go2 == null && game.currentScreen instanceof TitleScreen && --deleteAcrossPrep <= 0) {
            deleteAcrossPrep = 20;
            boolean bl = deleteDeparture = !ClientCheck.deleteWorldLeave(game);
        }
        while (key.wasPressed()) {
            if (game.currentScreen != null || game.player == null) continue;
            ClientCheck.setDown2(game, Screen.hasShiftDown());
        }
        if (enteredTick >= 0 && game.player != null && game.currentScreen == null && ++enteredTick >= 40) {
            enteredTick = -1;
            ClientCheck.setDown2(game, false);
        }
    }

    private static void setDown2(MinecraftClient game, boolean far2) {
        IntegratedServer server = game.getServer();
        if (server != null) {
            server.execute(() -> Check.key((MinecraftServer)server, far2));
        }
    }

    private static void opensDeparture(MinecraftClient game) {
        if (!ClientCheck.deleteWorldLeave(game)) {
            return;
        }
        enteredTick = 0;
        LevelInfo settings = new LevelInfo("Боря: проверка ухода", GameMode.SURVIVAL, false, Difficulty.NORMAL, true, new GameRules(), DataPackSettings.SAFE_MODE);
        ClientCheck.createWorld(game, "borya-uhod-proverka", settings);
    }

    private static boolean deleteWorldLeave(MinecraftClient game) {
        if (!game.getLevelStorage().levelExists("borya-uhod-proverka")) {
            return true;
        }
        try (LevelStorage.Session access = game.getLevelStorage().createSession("borya-uhod-proverka")) {
            access.deleteSessionLock();
            McFriend.LOGGER.info("ПРОВЕРКА | мусорный мир «{}» удалён", "Боря: проверка ухода");
            return true;
        }
        catch (IOException | RuntimeException trouble) {
            McFriend.LOGGER.warn("ПРОВЕРКА | мусорный мир «{}» не удалил: {}", "Боря: проверка ухода", trouble.toString());
            return false;
        }
    }

    private static void opens2(MinecraftClient game) {
        enteredTick = 0;
        if (game.getLevelStorage().levelExists("Проверка")) {
            game.startIntegratedServer("Проверка");
            return;
        }
        LevelInfo settings = new LevelInfo("Проверка", GameMode.SURVIVAL, false, Difficulty.NORMAL, true, new GameRules(), DataPackSettings.SAFE_MODE);
        ClientCheck.createWorld(game, "Проверка", settings);
    }

    /*
     * 1.16.5: демо-пресета WorldPresets.createDemoOptions нет; ближайший эквивалент —
     * дефолтные измерения с фиксированным зерном (structures=true, bonusChest=false, как в 1.21-вызове).
     * createWorld сам открывает TitleScreen при неудаче (колбэк 1.21 не нужен).
     */
    private static void createWorld(MinecraftClient game, String name, LevelInfo settings) {
        DynamicRegistryManager.Impl registries = new DynamicRegistryManager.Impl();
        GeneratorOptions dimensions = GeneratorOptions.getDefaultOptions(
                registries.get(Registry.DIMENSION_TYPE_KEY),
                registries.get(Registry.BIOME_KEY),
                registries.get(Registry.NOISE_SETTINGS_WORLDGEN))
            .withHardcore(false, OptionalLong.of(20261031L));
        game.createWorld(name, settings, registries, dimensions);
    }

    static {
        enteredTick = -1;
    }
}
