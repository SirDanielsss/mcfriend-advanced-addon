package net.donila.friend.client;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.mind.Settings;
import net.donila.friend.settings.Onboarding;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.server.level.ServerLevel;

public final class BoryaChatAcceptance implements ClientModInitializer {
    private static final String TAG = "ci_addressed_chat";
    private final long started = System.nanoTime();
    private volatile int stage;
    private int ticks;
    private volatile boolean move;
    private volatile boolean moved;
    private volatile boolean disabled;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        ServerTickEvents.START_WORLD_TICK.register(this::moveCompanion);
    }

    private void moveCompanion(ServerLevel level) {
        for (BoryaEntity extra : level.getEntities(ModEntities.BORYA, entity -> !entity.getTags().contains(TAG))) {
            extra.discard();
        }
        if (!this.move) return;
        for (BoryaEntity borya : level.getEntities(ModEntities.BORYA, entity -> entity.getTags().contains(TAG))) {
            double previous = borya.getX();
            double x = level.getGameTime() % 2 == 0 ? 7.5 : 8.5;
            borya.setPos(x, 101, 5.5);
            borya.setDeltaMovement(x > previous ? 0.1 : -0.1, 0, 0);
            if (previous != x) this.moved = true;
        }
    }

    private void tick(Minecraft game) {
        if (this.stage == 8) return;
        if ((System.nanoTime() - this.started) / 1_000_000_000L > 170) {
            System.err.println("CI_BORYA_CHAT_TIMEOUT stage=" + this.stage);
            this.stage = 8;
            game.stop();
            return;
        }
        if (this.stage == 0 && game.screen instanceof TitleScreen) {
            Onboarding.markDone();
            game.createWorldOpenFlows().openWorld("world", () -> game.setScreen(new TitleScreen()));
            this.stage++;
            return;
        }
        if (game.player == null || game.level == null || game.screen != null || game.getConnection() == null) return;

        BoryaEntity borya = game.level.getEntitiesOfClass(BoryaEntity.class, game.player.getBoundingBox().inflate(16),
            entity -> true).stream().findFirst().orElse(null);
        if (borya == null) return;

        String bubble = borya.bubble().textForClient();
        switch (this.stage) {
            case 1 -> {
                BubbleHud.where(BubbleHud.Where.CHAT);
                game.getConnection().sendChat("Боря сейчас рядом.");
                game.getConnection().sendChat("Боряня, это не обращение.");
                game.getConnection().sendChat("Боря, расскажи короткую историю!");
                this.stage++;
            }
            case 2 -> {
                if (!bubble.contains("CI_REPLY_CHAT") || !borya.bubble().chatReplyForClient()) return;
                if (BubbleHud.aboveHead()) throw new IllegalStateException("chat mode unexpectedly renders above the head");
                this.move = true;
                this.stage++;
            }
            case 3 -> {
                if (bubble.contains("CI_REPLY_CHAT") || !this.moved) return;
                BubbleHud.where(BubbleHud.Where.ABOVE_HEAD);
                game.getConnection().sendChat("Borya: tell me a story while you move!");
                this.stage++;
            }
            case 4 -> {
                if (!bubble.contains("CI_REPLY_HEAD") || !borya.bubble().chatReplyForClient()) return;
                if (!BubbleHud.aboveHead()) throw new IllegalStateException("head mode did not enable the bubble");
                this.move = false;
                System.out.println("CI_BORYA_CHAT_MOVING_HEAD_OK");
                this.stage++;
            }
            case 5 -> {
                if (bubble.contains("CI_REPLY_HEAD")) return;
                BubbleHud.where(BubbleHud.Where.AND_THERE_AND_THERE);
                game.getConnection().sendChat("@Боря: расскажи ещё одну историю!");
                this.stage++;
            }
            case 6 -> {
                if (!bubble.contains("CI_REPLY_BOTH") || !borya.bubble().chatReplyForClient()) return;
                if (!BubbleHud.aboveHead()) throw new IllegalStateException("both mode did not enable the bubble");
                game.getSingleplayerServer().execute(() -> {
                    Settings.get().enabled = false;
                    this.disabled = true;
                });
                this.stage++;
            }
            case 7 -> {
                if (!this.disabled || bubble.contains("CI_REPLY_BOTH")) return;
                this.ticks++;
                if (this.ticks == 1) game.getConnection().sendChat("Боря, это сообщение при выключенном ИИ!");
                if (this.ticks < 65) return;
                System.out.println("CI_BORYA_CHAT_MODES_OK");
                this.stage++;
                game.stop();
            }
            default -> { }
        }
    }
}
