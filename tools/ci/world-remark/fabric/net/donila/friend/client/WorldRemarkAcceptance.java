package net.donila.friend.client;

import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.settings.Onboarding;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class WorldRemarkAcceptance implements ClientModInitializer {
    private static final String TAG = "ci_addressed_chat";
    private final long started = System.nanoTime();
    private volatile int stage;
    private volatile boolean requested;
    private volatile boolean thoughtSeen;
    private volatile boolean pickupRequested;
    private volatile boolean pickupTriggered;
    private volatile boolean pickupSeen;
    private volatile int serverTicks;
    private volatile int attempts;
    private volatile int pickupAttempts;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        ServerTickEvents.START_WORLD_TICK.register(this::triggerRemark);
    }

    private void triggerRemark(ServerLevel level) {
        for (BoryaEntity extra : level.getEntities(ModEntities.BORYA, entity -> !entity.getTags().contains(TAG))) {
            extra.discard();
        }
        if (++this.serverTicks < 80) return;
        List<ServerPlayer> players = level.players();
        if (players.isEmpty()) return;
        BoryaEntity borya = level.getEntities(ModEntities.BORYA, entity -> entity.getTags().contains(TAG)).stream().findFirst().orElse(null);
        if (borya == null) return;

        if (!this.requested) {
            this.attempts++;
            if (Remark.say2(borya, Lines.THOUGHT, players.get(0))) {
                this.requested = true;
                System.out.println("CI_WORLD_REMARK_TRIGGERED attempt=" + this.attempts);
            }
            return;
        }
        if (this.pickupRequested && !this.pickupTriggered) {
            if (this.pickupAttempts++ > 100 || borya.bubble().say()) return;
            ItemStack stack = new ItemStack(Items.DIAMOND, 2);
            ItemEntity item = new ItemEntity(level, borya.getX(), borya.getY() + 0.2, borya.getZ(), stack);
            item.setPickUpDelay(0);
            level.addFreshEntity(item);
            if (borya.pull(item)) {
                this.pickupTriggered = true;
                System.out.println("CI_WORLD_REMARK_PICKUP_TRIGGERED attempt=" + this.pickupAttempts);
            } else if (item.isAlive()) {
                item.discard();
            }
        }
    }

    private void tick(Minecraft game) {
        if (this.stage == 4) return;
        if ((System.nanoTime() - this.started) / 1_000_000_000L > 170) {
            System.err.println("CI_WORLD_REMARK_TIMEOUT stage=" + this.stage + " requested=" + this.requested
                + " thoughtSeen=" + this.thoughtSeen + " pickupRequested=" + this.pickupRequested
                + " pickupTriggered=" + this.pickupTriggered + " pickupSeen=" + this.pickupSeen
                + " attempts=" + this.attempts + " pickupAttempts=" + this.pickupAttempts);
            this.stage = 4;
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
        if (this.stage == 1 && this.requested) {
            this.stage = 2;
        }
        if (this.stage == 2) {
            BoryaEntity borya = game.level.getEntitiesOfClass(BoryaEntity.class, game.player.getBoundingBox().inflate(16),
                entity -> true).stream().findFirst().orElse(null);
            if (borya == null) return;
            String bubble = borya.bubble().textForClient();
            if (!this.thoughtSeen && !bubble.isEmpty()) {
                this.thoughtSeen = true;
                System.out.println("CI_WORLD_REMARK_OK text=" + bubble.replace('\n', ' '));
            }
            if (this.thoughtSeen && !this.pickupRequested && bubble.isEmpty()) {
                this.pickupRequested = true;
                System.out.println("CI_WORLD_REMARK_PICKUP_REQUESTED");
            }
            if (this.pickupTriggered && !this.pickupSeen && !bubble.isEmpty()) {
                this.pickupSeen = true;
                System.out.println("CI_WORLD_REMARK_PICKUP_OK text=" + bubble.replace('\n', ' '));
                this.stage = 4;
                game.stop();
            }
        }
    }
}
