/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;


import net.minecraft.text.LiteralText;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.donila.friend.talk.Bubble;
import net.donila.friend.talk.Sounds;
import net.donila.friend.talk.Speaks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.text.OrderedText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Text;

@ClientOnly
public final class Bubbles {
    private static final float HIGHER = 0.5f;
    private static final double FAR = 24.0;
    private static final double LISTEN2 = 32.0;
    private static final int WIDTH = 140;
    private static final int LINES = 3;
    private static final int BACKGROUND = Integer.MIN_VALUE;
    private static final int WHITE = -1;
    private static final int EMPTY = 0;
    private static final int BRIGHT = 0xF000F0;
    private static final Map<Integer, Integer> WILL_SAY = new HashMap<Integer, Integer>();

    private Bubbles() {
    }

    public static void draw(Entity who, MatrixStack pose, VertexConsumerProvider buffers, int light) {
        Speaks speaker;
        block8: {
            block7: {
                if (!(who instanceof Speaks)) break block7;
                speaker = (Speaks)who;
                if (!who.isInvisible()) break block8;
            }
            return;
        }
        Bubble cloud = speaker.bubble();
        String text = cloud.textForClient();
        if (text == null || text.isEmpty()) {
            return;
        }
        MinecraftClient game = MinecraftClient.getInstance();
        EntityRenderDispatcher draws = game.getEntityRenderDispatcher();
        if (draws.getSquaredDistanceToCamera(who) > 576.0) {
            return;
        }
        TextRenderer font = game.textRenderer;
        List lines2 = font.wrapLines((StringVisitable)new LiteralText((String)text), 140);
        if (lines2.isEmpty()) {
            return;
        }
        int all2 = Math.min(3, lines2.size());
        pose.push();
        pose.translate(0.0f, who.getHeight() + 0.5f, 0.0f);
        pose.multiply(draws.getRotation());
        pose.scale(0.025f, -0.025f, 0.025f);
        Objects.requireNonNull(font);
        int height = all2 * 9;
        for (int i = 0; i < all2; ++i) {
            OrderedText lines = (OrderedText)lines2.get(i);
            float left = (float)(-font.getWidth(lines)) / 2.0f;
            Objects.requireNonNull(font);
            float withTop = i * 9 - height;
            font.draw(lines, left, withTop, 0, false, pose.peek().getModel(), buffers, false, Integer.MIN_VALUE, 0xF000F0);
            font.draw(lines, left, withTop, -1, true, pose.peek().getModel(), buffers, false, 0, 0xF000F0);
        }
        pose.pop();
    }

    public static void listen(MinecraftClient game) {
        if (game.player == null || game.world == null) {
            return;
        }
        for (Entity nearby : game.world.getEntities()) {
            if (!(nearby instanceof Speaks)) continue;
            Speaks say = (Speaks)nearby;
            if (nearby.squaredDistanceTo((Entity)game.player) > 1024.0) continue;
            Bubble cloud = say.bubble();
            int number = cloud.number();
            Integer was = WILL_SAY.put(nearby.getEntityId(), number);
            if (was == null || was == number || cloud.textForClient().isEmpty() && !"мурчит".equals(cloud.mood())) continue;
            Sounds.meow(nearby, cloud.mood());
        }
    }
}

