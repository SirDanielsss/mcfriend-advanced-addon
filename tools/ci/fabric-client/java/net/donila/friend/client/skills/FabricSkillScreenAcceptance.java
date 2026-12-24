package net.donila.friend.client.skills;

import com.mojang.blaze3d.platform.NativeImage;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import net.donila.friend.settings.Onboarding;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.resources.language.I18n;

public final class FabricSkillScreenAcceptance implements ClientModInitializer {
    private static final Path OUTPUT = Path.of("ci-screenshots");
    private Stage stage = Stage.TITLE;
    private long started = System.nanoTime();
    private SkillsScreen tree;
    private BranchScreen branch;

    private enum Stage { TITLE, SELECT_WORLD, CREATE_WORLD, LOAD_WORLD, TREE, BRANCH, BUILDING, DONE }

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft game) {
        if (this.stage == Stage.DONE) return;
        try {
            long elapsed = (System.nanoTime() - this.started) / 1_000_000;
            require(elapsed < (this.stage == Stage.LOAD_WORLD ? 180_000 : 25_000),
                "timed out in " + this.stage + ", screen=" + game.screen);
            switch (this.stage) {
                case TITLE -> {
                    if (game.screen instanceof TitleScreen) {
                        Onboarding.markDone();
                        game.setScreen(new SelectWorldScreen(game.screen));
                        next(Stage.SELECT_WORLD);
                    }
                }
                case SELECT_WORLD -> {
                    if (game.screen instanceof CreateWorldScreen) {
                        next(Stage.CREATE_WORLD);
                    } else if (game.screen instanceof SelectWorldScreen) {
                        click(game.screen, button(game.screen, "selectWorld.create"));
                    }
                }
                case CREATE_WORLD -> {
                    if (click(game.screen, button(game.screen, "selectWorld.create"))) next(Stage.LOAD_WORLD);
                }
                case LOAD_WORLD -> {
                    if (game.player != null && game.getSingleplayerServer() != null && game.screen == null) {
                        require(game.options.menuBackgroundBlurriness().get() > 0, "vanilla menu blur is enabled");
                        this.tree = new SkillsScreen();
                        game.setScreen(this.tree);
                        next(Stage.TREE);
                    }
                }
                case TREE -> {
                    if (elapsed < 1000) return;
                    require(game.screen == this.tree, "skill tree stayed open");
                    screenshot(game, "tree");
                    Field behind = SkillsScreen.class.getDeclaredField("behindUs");
                    behind.setAccessible(true);
                    behind.setBoolean(this.tree, true);
                    this.branch = new BranchScreen(this.tree, Branches.BORYA);
                    game.setScreen(this.branch);
                    next(Stage.BRANCH);
                }
                case BRANCH -> {
                    if (elapsed < 1000) return;
                    require(game.screen == this.branch, "Borya branch stayed open");
                    AbstractButton building = button(this.branch, "mcfriend.build.branch");
                    require(building != null, "Building button is present");
                    var window = game.getWindow();
                    double scale = window.getGuiScale();
                    int pixels = FightScreen.pixelsOnPrepPoint(window, SkillPanel.WIDTH, SkillPanel.HEIGHT);
                    int left = (int)Math.floor((window.getWidth() - SkillPanel.WIDTH * pixels) / 2.0 / scale);
                    int right = (int)Math.ceil(left + SkillPanel.WIDTH * pixels / scale);
                    int top = (int)Math.floor(((window.getHeight() - SkillPanel.HEIGHT * pixels) / 2.0 + 3 * pixels) / scale);
                    int headerEnd = (int)Math.ceil(top + 50 * pixels / scale);
                    require(building.getX() >= left && building.getX() + building.getWidth() <= right
                        && building.getY() >= top && building.getY() + building.getHeight() <= headerEnd,
                        "Building button is inside the panel header");
                    screenshot(game, "borya-branch");
                    require(click(this.branch, building), "Building button receives input");
                    next(Stage.BUILDING);
                }
                case BUILDING -> {
                    if (elapsed < 800) return;
                    require(game.screen instanceof BranchScreen screen && screen != this.branch
                        && screen.getTitle().getString().equals(Branches.BUILDING.name()), "Building branch opened");
                    screenshot(game, "building");
                    System.out.println("CI_FABRIC_SKILL_PANEL_OK");
                    next(Stage.DONE);
                    game.stop();
                }
                default -> { }
            }
        } catch (Exception failure) {
            System.err.println("CI_FABRIC_SKILL_PANEL_FAILED " + this.stage);
            failure.printStackTrace();
            next(Stage.DONE);
            game.stop();
        }
    }

    private void next(Stage stage) {
        this.stage = stage;
        this.started = System.nanoTime();
    }

    private static AbstractButton button(Screen screen, String key) {
        if (screen == null) return null;
        for (var widget : screen.children()) {
            if (widget instanceof AbstractButton button && button.active && button.getMessage().getString().equals(I18n.get(key))) {
                return button;
            }
        }
        return null;
    }

    private static boolean click(Screen screen, AbstractButton button) {
        return button != null && screen.mouseClicked(button.getX() + button.getWidth() / 2.0,
            button.getY() + button.getHeight() / 2.0, 0);
    }

    private static void screenshot(Minecraft game, String name) throws Exception {
        Files.createDirectories(OUTPUT);
        try (NativeImage image = Screenshot.takeScreenshot(game.getMainRenderTarget())) {
            image.writeToFile(OUTPUT.resolve(name + ".png"));
        }
    }

    private static void require(boolean passed, String detail) {
        if (!passed) throw new IllegalStateException(detail);
    }
}
