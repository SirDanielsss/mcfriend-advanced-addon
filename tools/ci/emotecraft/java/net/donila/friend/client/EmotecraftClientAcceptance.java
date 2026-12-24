package net.donila.friend.client;

import java.lang.reflect.Method;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.module.emotecraft.BoryaGesture;
import net.minecraft.client.Minecraft;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class EmotecraftClientAcceptance implements ClientModInitializer {
    private static final UUID WAVE = UUID.fromString("33b912f8-0aa0-45e6-a2d4-9b5677e6f35c");
    private static final UUID DANCE = UUID.fromString("01a53a42-2fd2-418c-8e46-e4ee1ff9ee6a");
    private static final UUID OTHER_DANCE = UUID.fromString("f9f6669d-f1b3-4170-8bc5-475a9a600439");
    private final boolean present = !"absent".equals(System.getenv("EMOTE_CASE"));
    private final boolean enabled = "enabled".equals(System.getenv("EMOTE_CASE"));
    private int tick;
    private boolean waved;
    private int danceStarted = -1;
    private boolean modelAnimated;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft client) {
        if (client.level == null || client.player == null) return;
        if (client.screen != null) client.setScreen(null);
        var nearby = client.level.getEntitiesOfClass(BoryaEntity.class, client.player.getBoundingBox().inflate(32));
        BoryaEntity near = named(nearby, "EmoteNear");
        BoryaEntity far = named(nearby, "EmoteFar");
        if (near == null || far == null) return;

        try {
            ++this.tick;
            switch (this.tick) {
                case 40 -> this.play(WAVE);
                case 140, 148 -> this.play(DANCE);
                case 250 -> this.play(null);
                case 315 -> {
                    if (this.enabled) {
                        require(this.waved, "expected the wave gesture");
                        require(this.danceStarted >= 0, "expected the dance gesture");
                        require(this.modelAnimated, "expected the near Borya renderer to show the wave pose");
                    }
                    client.player.connection.sendCommand("emotecraft_acceptance_finish");
                }
                case 345 -> {
                    McFriend.LOGGER.info("CI_EMOTECRAFT_CLIENT_OK");
                    client.stop();
                }
                default -> { }
            }
            require(far.currentGesture() == null, "far Borya received a gesture");
            BoryaGesture gesture = near.currentGesture();
            if (gesture == null) return;
            require(this.enabled, "Borya gestured with the module disabled");
            if (gesture == BoryaGesture.WAVE) {
                require(this.tick < 120, "unexpected wave");
                this.waved = true;
                if (client.getEntityRenderDispatcher().getRenderer(near) instanceof BoryaRenderer renderer
                        && renderer.getModel() instanceof BoryaModel model && model.rightArm.xRot < -1.5F) {
                    this.modelAnimated = true;
                }
            } else if (gesture == BoryaGesture.DANCE) {
                require(this.tick >= 140 && this.tick < 220, "unexpected dance");
                require(this.danceStarted < 0 || this.danceStarted == near.gestureStartedAt(), "duplicate dance");
                this.danceStarted = near.gestureStartedAt();
            } else {
                throw new IllegalStateException("Unexpected gesture: " + gesture);
            }
        } catch (Exception error) {
            McFriend.LOGGER.error("CI_EMOTECRAFT_FAILED", error);
            client.stop();
        }
    }

    private void play(UUID requested) throws ReflectiveOperationException {
        if (!this.present) return;
        Class<?> api = Class.forName("io.github.kosmx.emotes.api.events.client.ClientEmoteAPI");
        Class<?> type = Class.forName("dev.kosmx.playerAnim.core.data.KeyframeAnimation");
        Method getId = type.getMethod("getUuid");
        Method play = api.getMethod("playEmote", type);
        Collection<?> animations = (Collection<?>) api.getMethod("clientEmoteList").invoke(null);
        for (Object animation : animations) {
            UUID id = (UUID) getId.invoke(animation);
            if (requested == null ? !id.equals(WAVE) && !id.equals(DANCE) && !id.equals(OTHER_DANCE) : id.equals(requested)) {
                api.getMethod("stopEmote").invoke(null);
                require(Boolean.TRUE.equals(play.invoke(null, animation)), "Emotecraft rejected " + id);
                return;
            }
        }
        throw new IllegalStateException("Missing Emotecraft fixture " + requested);
    }

    private static BoryaEntity named(List<BoryaEntity> entities, String name) {
        return entities.stream().filter(borya -> borya.getName().getString().equals(name)).findFirst().orElse(null);
    }

    private static void require(boolean condition, String reason) {
        if (!condition) throw new IllegalStateException(reason);
    }
}
