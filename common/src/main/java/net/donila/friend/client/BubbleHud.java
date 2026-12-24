package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;
import net.donila.friend.settings.SettingsFile;

import java.util.List;
import net.donila.friend.client.mixin.GuiTexts;
import net.donila.friend.module.exposure.ExposurePose;
import net.donila.friend.talk.Bubble;
import net.donila.friend.talk.CarrySpeech;
import net.donila.friend.talk.ChatReply;
import net.donila.friend.talk.Sounds;
import java.lang.ref.WeakReference;
import net.donila.friend.talk.Speaks;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

@ClientOnly
public final class BubbleHud {
    private static BubbleHud.Where where = BubbleHud.Where.ABOVE_INVENTORY;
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

    private static WeakReference<Player> listener = new WeakReference<>(null);
    private static String carryText = "";
    private static int carryUntil;

    public static void showCarrySpeech(CarrySpeech speech) {
        Player player = Minecraft.getInstance().player;
        if (player == null) return;
        listener = new WeakReference<>(player);
        carryText = speech.text();
        carryUntil = player.tickCount + Math.max(24, Math.min(240, 10 + Math.round(carryText.length() * 3.2F)));
        Sounds.meow(player, speech.mood());
    }

    public static void showChatReply(ChatReply reply) {
        Minecraft game = Minecraft.getInstance();
        if (game.player != null && (where == Where.CHAT || where == Where.AND_THERE_AND_THERE)) {
            game.gui.getChat().addMessage(Component.literal(reply.speaker() + ": " + reply.text()));
        }
    }

    private static String visibleText(Player player, boolean inViewfinder) {
        if (listener.get() == player && player.tickCount < carryUntil) return carryText;
        Entity speaker = found(player, inViewfinder);
        return speaker == null ? "" : ((Speaks)speaker).bubble().textForClient();
    }

    private BubbleHud() {
    }

    public static BubbleHud.Where where() {
        return where;
    }

    public static void where(BubbleHud.Where choice) {
        where = choice;
        SettingsFile.client().set("speech.position", choice.name());
    }

    public static boolean aboveHead() {
        return where != BubbleHud.Where.ABOVE_INVENTORY && where != BubbleHud.Where.CHAT
                && (Minecraft.getInstance().options.hideGui || !ExposurePose.isLookingThrough());
    }

    public static void draw(GuiGraphics canvas) {
        if (!ExposurePose.isLookingThrough()) draw(canvas, false);
    }

    public static void drawInViewfinder(GuiGraphics canvas) {
        if (ExposurePose.isLookingThrough()) draw(canvas, true);
    }

    private static void draw(GuiGraphics canvas, boolean inViewfinder) {
        Minecraft game = Minecraft.getInstance();
        if (game.player != null && game.level != null && !game.options.hideGui) {
            String text = visibleText(game.player, inViewfinder);
            if (!text.isEmpty()) {
                Font font = game.font;
                List<FormattedCharSequence> lines2 = font.split(Component.literal(text), 220);
                if (!lines2.isEmpty()) {
                    int middle = canvas.guiWidth() / 2;
                    int lower = inViewfinder
                            ? 16 + (lines2.size() - 1) * 11
                            : canvas.guiHeight() - 62 - (int)Math.round(lifts2(game, canvas.guiHeight(), 9));

                    for (int i = lines2.size() - 1; i >= 0; i--) {
                        FormattedCharSequence lines = lines2.get(i);
                        int width = font.width(lines);
                        int x = middle - width / 2;
                        int y = lower - (lines2.size() - 1 - i) * (9 + 2);
                        canvas.fill(x - 3, y - 2, x + width + 3, y + 9, Integer.MIN_VALUE);
                        canvas.drawString(font, lines, x, y, -1, true);
                    }
                }
            }
        }
    }

    private static double lifts2(Minecraft game, int height, int lines) {
        double need = 0.0;
        int top = height - 62 - 2;
        int lowerPlate = height - 62 + lines;
        GuiTexts gui = (GuiTexts)game.gui;
        if (gui.mcfriend$timerName() > 0 && !gui.mcfriend$objectName().isEmpty()) {
            int name = height - 59 + (game.gameMode != null && !game.gameMode.canHurtPlayer() ? 14 : 0);
            if (lowerPlate > name - 3 && top < name + lines + 2) {
                need = Math.max(need, lowerPlate - (name - 3));
            }
        }

        if (gui.mcfriend$timerLines() > 0) {
            int linesActions = height - 68 - 4;
            if (lowerPlate - need > linesActions - 4 && top - need < linesActions + lines + 2) {
                need = lowerPlate - (linesActions - 4);
            }
        }

        long now2 = Util.getMillis();
        double step2 = Math.min(1.0, (now2 - liftsIn) / 1000.0);
        liftsIn = now2;
        // The action bar and the item name appear at full opacity at once, so the line jumps up
        // to clear them in the same frame; only the way back down is smooth.
        if (need > lifts) {
            lifts = need;
        } else {
            lifts = lifts + (need - lifts) * (1.0 - Math.exp(-step2 / 0.08));
        }
        if (Math.abs(need - lifts) < 0.3) {
            lifts = need;
        }

        return lifts;
    }

    private static Entity found(Player player, boolean inViewfinder) {
        Entity best2 = null;
        double nearest = 576.0;

        for (Entity nearby : player.level().getEntities(player, player.getBoundingBox().inflate(24.0))) {
            if (nearby instanceof Speaks say && nearby instanceof LivingEntity) {
                Bubble cloud = say.bubble();
                String text = cloud.textForClient();
                if (text != null && !text.isEmpty() && (where != Where.CHAT || !cloud.chatReplyForClient())
                        && (inViewfinder || where != BubbleHud.Where.ABOVE_HEAD || !look3(player, nearby))) {
                    double far = player.distanceToSqr(nearby);
                    if (far < nearest) {
                        nearest = far;
                        best2 = nearby;
                    }
                }
            }
        }

        return best2;
    }

    private static boolean look3(Player player, Entity who2) {
        Vec3 whereTo = player.getViewVector(1.0F).normalize();
        Vec3 thereTo = who2.getEyePosition().subtract(player.getEyePosition());
        double length = thereTo.length();
        if (length < 1.0E-4) {
            return true;
        }

        double cosine = whereTo.dot(thereTo.scale(1.0 / length));
        double corner2 = Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, cosine))));
        return corner2 > 40.0 ? false : player.hasLineOfSight(who2);
    }

    @ClientOnly
    public enum Where {
        ABOVE_HEAD,
        ABOVE_INVENTORY,
        AND_THERE_AND_THERE,
        CHAT;
    }
}
