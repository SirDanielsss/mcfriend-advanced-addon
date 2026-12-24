package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.donila.friend.talk.Bubble;
import net.donila.friend.talk.Sounds;
import net.donila.friend.talk.Speaks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.Entity;

@ClientOnly
public final class Bubbles {
    private static final float HIGHER = 0.5F;
    private static final double FAR = 24.0;
    private static final double LISTEN2 = 32.0;
    private static final int WIDTH = 140;
    private static final int LINES = 3;
    private static final int BACKGROUND = Integer.MIN_VALUE;
    private static final int WHITE = -1;
    private static final int EMPTY = 0;
    private static final int BRIGHT = 15728880;
    private static final Map<Integer, Integer> WILL_SAY = new HashMap<>();

    private Bubbles() {
    }

    public static void draw(Entity who, PoseStack pose, MultiBufferSource buffers, int light) {
        if (who instanceof Speaks speaker && !who.isInvisible()) {
            Bubble cloud = speaker.bubble();
            String text = cloud.textForClient();
            if (text != null && !text.isEmpty()) {
                Minecraft game = Minecraft.getInstance();
                EntityRenderDispatcher draws = game.getEntityRenderDispatcher();
                if (!(draws.distanceToSqr(who) > 576.0)) {
                    Font font = game.font;
                    List<FormattedCharSequence> lines2 = font.split(Component.literal(text), 140);
                    if (!lines2.isEmpty()) {
                        int all2 = Math.min(3, lines2.size());
                        pose.pushPose();
                        pose.translate(0.0F, who.getBbHeight() + 0.5F, 0.0F);
                        pose.mulPose(draws.cameraOrientation());
                        pose.scale(0.025F, -0.025F, 0.025F);
                        int height = all2 * 9;

                        for (int i = 0; i < all2; i++) {
                            FormattedCharSequence lines = lines2.get(i);
                            float left = -font.width(lines) / 2.0F;
                            float withTop = i * 9 - height;
                            font.drawInBatch(
                                lines, left, withTop, 0, false, pose.last().pose(), buffers, DisplayMode.NORMAL, Integer.MIN_VALUE, 15728880
                            );
                            font.drawInBatch(lines, left, withTop, -1, true, pose.last().pose(), buffers, DisplayMode.NORMAL, 0, 15728880);
                        }

                        pose.popPose();
                    }
                }
            }
        }
    }

    public static void listen(Minecraft game) {
        if (game.player != null && game.level != null) {
            for (Entity nearby : game.level.entitiesForRendering()) {
                if (nearby instanceof Speaks say && !(nearby.distanceToSqr(game.player) > 1024.0)) {
                    Bubble cloud = say.bubble();
                    int number = cloud.number();
                    Integer was = WILL_SAY.put(nearby.getId(), number);
                    if (was != null && was != number && (!cloud.textForClient().isEmpty() || "мурчит".equals(cloud.mood()))) {
                        Sounds.meow(nearby, cloud.mood());
                    }
                }
            }
        }
    }
}
