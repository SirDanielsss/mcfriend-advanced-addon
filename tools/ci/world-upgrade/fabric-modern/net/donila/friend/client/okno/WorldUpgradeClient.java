package net.donila.friend.client.okno;

import net.donila.friend.okno.BoryaWindowOpen;
import net.donila.friend.okno.BoryaWindowState;
import net.donila.friend.platform.Platform;
import net.donila.friend.skills.BoryaSkills;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.donila.friend.settings.Onboarding;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.world.item.Items;

public final class WorldUpgradeClient implements ClientModInitializer {
    private Stage stage = Stage.TITLE;
    private long started = System.nanoTime();

    private enum Stage { TITLE, WORLD, WINDOW, DONE }

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft game) {
        if (this.stage == Stage.DONE) return;
        try {
            long elapsed = (System.nanoTime() - this.started) / 1_000_000;
            require(elapsed < (this.stage == Stage.WORLD ? 180_000 : 25_000),
                "timed out in " + this.stage + ", screen=" + game.screen);
            if (this.stage == Stage.TITLE && game.screen instanceof TitleScreen) {
                Onboarding.markDone();
                game.createWorldOpenFlows().openWorld("ci-upgrade", () -> game.setScreen(new TitleScreen()));
                next(Stage.WORLD);
            } else if (this.stage == Stage.WORLD && game.player != null && game.screen == null) {
                Platform.get().sendToServer(new BoryaWindowOpen());
                next(Stage.WINDOW);
            } else if (this.stage == Stage.WINDOW && game.screen instanceof BoryaWindowScreen window) {
                BoryaWindowState state = BoryaWindowScreen.state;
                if (state == null || elapsed < 750) return;
                require(state.x() == 5 && state.y() == 101 && state.z() == 5, "read the saved companion position");
                require(state.inHand().is(Items.WOODEN_AXE), "read the saved main-hand equipment");
                var arrows = window.getMenu().getSlot(6).getItem();
                require(arrows.is(Items.ARROW) && arrows.getCount() == 13, "read the saved ammunition slot");
                require(BoryaSkills.bagSlots() == 18, "read the saved bag skill");
                System.out.println("CI_WORLD_UPGRADE_CLIENT_OK");
                next(Stage.DONE);
                game.stop();
            }
        } catch (Exception failure) {
            System.err.println("CI_WORLD_UPGRADE_CLIENT_FAILED " + this.stage);
            failure.printStackTrace();
            next(Stage.DONE);
            game.stop();
        }
    }

    private void next(Stage stage) {
        this.stage = stage;
        this.started = System.nanoTime();
    }

    private static void require(boolean passed, String detail) {
        if (!passed) throw new IllegalStateException(detail);
    }
}
