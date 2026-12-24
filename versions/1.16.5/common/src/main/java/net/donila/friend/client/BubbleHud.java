/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;
import net.donila.friend.settings.SettingsFile;


import net.minecraft.text.LiteralText;
import java.util.List;
import java.util.Objects;
import net.donila.friend.client.mixin.GuiTexts;
import net.donila.friend.talk.Bubble;
import net.donila.friend.talk.CarrySpeech;
import net.donila.friend.talk.Sounds;
import java.lang.ref.WeakReference;
import net.donila.friend.talk.Speaks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.OrderedText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import net.minecraft.util.math.Vec3d;

@ClientOnly
public final class BubbleHud {
    private static Where where = Where.ABOVE_INVENTORY;
    private static final double FAR = 24.0;
    private static final double PAST = 40.0;
    private static final int ABOVE_LOWER = 62;
    private static final int WIDTH = 220;
    private static final int WHITE = -1;
    private static final int BACKGROUND = Integer.MIN_VALUE;
    private static double lifts;
    private static long liftsIn;

    public static void loadSettings() {
        try {
            where = Where.valueOf(SettingsFile.client().get("speech.position", Where.ABOVE_INVENTORY.name()));
        } catch (IllegalArgumentException ignored) {
            where = Where.ABOVE_INVENTORY;
        }
    }

    private static WeakReference<PlayerEntity> listener = new WeakReference<>(null);
    private static String carryText = "";
    private static int carryUntil;

    public static void showCarrySpeech(CarrySpeech speech) {
        PlayerEntity player = MinecraftClient.getInstance().player;
        if (player == null) return;
        listener = new WeakReference<>(player);
        carryText = speech.text();
        carryUntil = player.age + Math.max(24, Math.min(240, 10 + Math.round(carryText.length() * 3.2F)));
        Sounds.meow(player, speech.mood());
    }

    private static String visibleText(PlayerEntity player) {
        if (listener.get() == player && player.age < carryUntil) return carryText;
        Entity speaker = found(player);
        return speaker == null ? "" : ((Speaks)speaker).bubble().textForClient();
    }

    private BubbleHud() {
    }

    public static Where where() {
        return where;
    }

    public static void where(Where choice) {
        where = choice;
        SettingsFile.client().set("speech.position", choice.name());
    }

    public static boolean aboveHead() {
        return where != Where.ABOVE_INVENTORY;
    }

    public static void draw(MatrixStack canvas) {
        MinecraftClient game = MinecraftClient.getInstance();
        if (game.player == null || game.world == null || game.options.hudHidden) {
            return;
        }
        String text = visibleText(game.player);
        if (text.isEmpty()) {
            return;
        }
        TextRenderer font = game.textRenderer;
        List lines2 = font.wrapLines((StringVisitable)new LiteralText((String)text), 220);
        if (lines2.isEmpty()) {
            return;
        }
        int middle = game.getWindow().getScaledWidth() / 2;
        int n = game.getWindow().getScaledHeight() - 62;
        int n2 = game.getWindow().getScaledHeight();
        Objects.requireNonNull(font);
        int lower = n - (int)Math.round(BubbleHud.lifts2(game, n2, 9));
        for (int i = lines2.size() - 1; i >= 0; --i) {
            OrderedText lines = (OrderedText)lines2.get(i);
            int width = font.getWidth(lines);
            int x = middle - width / 2;
            int n3 = lines2.size() - 1 - i;
            Objects.requireNonNull(font);
            int y = lower - n3 * (9 + 2);
            Objects.requireNonNull(font);
            DrawableHelper.fill(canvas, x - 3, y - 2, x + width + 3, y + 9, Integer.MIN_VALUE);
            font.drawWithShadow(canvas, lines, x, y, -1);
        }
    }

    private static double lifts2(MinecraftClient game, int height, int lines) {
        int linesActions;
        int name;
        double need = 0.0;
        int top = height - 62 - 2;
        int lowerPlate = height - 62 + lines;
        GuiTexts gui = (GuiTexts)game.inGameHud;
        if (gui.mcfriendTimerName() > 0 && !gui.mcfriendObjectName().isEmpty() && lowerPlate > (name = height - 59 + (game.interactionManager != null && !game.interactionManager.hasStatusBars() ? 14 : 0)) - 3 && top < name + lines + 2) {
            need = Math.max(need, (double)(lowerPlate - (name - 3)));
        }
        if (gui.mcfriendTimerLines() > 0 && (double)lowerPlate - need > (double)((linesActions = height - 68 - 4) - 4) && (double)top - need < (double)(linesActions + lines + 2)) {
            need = lowerPlate - (linesActions - 4);
        }
        long now2 = Util.getMeasuringTimeMs();
        double step2 = Math.min(1.0, (double)(now2 - liftsIn) / 1000.0);
        liftsIn = now2;
        if (Math.abs(need - (lifts += (need - lifts) * (1.0 - Math.exp(-step2 / 0.08)))) < 0.3) {
            lifts = need;
        }
        return lifts;
    }

    private static Entity found(PlayerEntity player) {
        Entity best2 = null;
        double nearest = 576.0;
        for (Entity nearby : player.getEntityWorld().getOtherEntities((Entity)player, player.getBoundingBox().expand(24.0), entity -> true)) {
            double far;
            Bubble cloud;
            String text;
            if (!(nearby instanceof Speaks)) continue;
            Speaks say = (Speaks)nearby;
            if (!(nearby instanceof LivingEntity) || (text = (cloud = say.bubble()).textForClient()) == null || text.isEmpty() || where == Where.ABOVE_HEAD && BubbleHud.look3(player, nearby) || !((far = player.squaredDistanceTo(nearby)) < nearest)) continue;
            nearest = far;
            best2 = nearby;
        }
        return best2;
    }

    private static boolean look3(PlayerEntity player, Entity who2) {
        Vec3d whereTo = player.getRotationVec(1.0f).normalize();
        Vec3d thereTo = who2.getCameraPosVec(1.0f).subtract(player.getCameraPosVec(1.0f));
        double length = thereTo.length();
        if (length < 1.0E-4) {
            return true;
        }
        double cosine = whereTo.dotProduct(thereTo.multiply(1.0 / length));
        double corner2 = Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, cosine))));
        if (corner2 > 40.0) {
            return false;
        }
        return player.canSee(who2);
    }

    @ClientOnly
    public static enum Where {
        ABOVE_HEAD,
        ABOVE_INVENTORY,
        AND_THERE_AND_THERE;

    }
}

