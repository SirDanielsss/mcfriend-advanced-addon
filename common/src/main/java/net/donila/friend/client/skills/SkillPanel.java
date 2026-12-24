package net.donila.friend.client.skills;

import com.mojang.blaze3d.systems.RenderSystem;
import net.donila.friend.McFriend;
import net.donila.friend.platform.ClientOnly;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * Окно навыка в том же сборе, что у боя и шахты: тень, тёмное поле, шапка,
 * цветные ступени, рама и табличка. Бой и шахта рисуют это у себя и не трогаются.
 */
@ClientOnly
final class SkillPanel {
    static final int WIDTH = 370;
    static final int HEIGHT = 244;
    static final int PLAQUE_W = 144;
    static final int PLAQUE_H = 26;
    static final int PLAQUE_X = (WIDTH - PLAQUE_W) / 2;
    static final int PLAQUE_Y = -7;
    private static final int INTERIOR = -15856624;
    private static final ResourceLocation SHADOW = tex("fight/window_shadow");
    private static final ResourceLocation HEADER = tex("fight/header");
    private static final ResourceLocation STEPS = tex("fight/steps");
    private static final ResourceLocation FRAME = tex("fight/frame");
    private static final ResourceLocation[] CORNER = new ResourceLocation[]{
        tex("fight/corner_tl"), tex("fight/corner_tr"), tex("fight/corner_bl"), tex("fight/corner_br")
    };
    private static final ResourceLocation PLAQUE = tex("mine/plaque");
    private static final ResourceLocation PLAQUE_SHADOW = tex("mine/plaque_shadow");

    private SkillPanel() {
    }

    static void backdrop(GuiGraphics g, int width, int height) {
        FightScreen.picture2(g, FightScreen.DIMMING, 0.0, 0.0, width, height, 0, 0, 512, 288, 512, 288);
    }

    /** Окно 370×244 в локальных координатах, уже сдвинутых и масштабированных вызывающим. */
    static void window(GuiGraphics g) {
        FightScreen.picture2(g, SHADOW, -20.0, -20.0, 410.0, 284.0, 0, 0, 820, 568, 820, 568);
        g.fill(9, 9, 361, 235, INTERIOR);
        FightScreen.picture2(g, HEADER, 9.0, 9.0, 352.0, 40.0, 128, 0, 352, 40, 608, 40);
        for (int i = 0; i < 5; i++) {
            int xa = i == 0 ? 0 : 1 + i * 70;
            int xb = i == 4 ? 352 : 1 + (i + 1) * 70;
            FightScreen.picture2(g, STEPS, 9 + xa, 49.0, xb - xa, 186.0, xa * 4, 0, (xb - xa) * 4, 744, 1408, 744);
        }
        FightScreen.picture2(g, FRAME, -2.0, -2.0, 374.0, 248.0, 0, 0, 374, 248, 374, 248);
        FightScreen.picture2(g, CORNER[0], -2.0, -2.0, 26.0, 26.0, 0, 0, 26, 26, 26, 26);
        FightScreen.picture2(g, CORNER[1], 346.0, -2.0, 26.0, 26.0, 0, 0, 26, 26, 26, 26);
        FightScreen.picture2(g, CORNER[2], -2.0, 220.0, 26.0, 26.0, 0, 0, 26, 26, 26, 26);
        FightScreen.picture2(g, CORNER[3], 346.0, 220.0, 26.0, 26.0, 0, 0, 26, 26, 26, 26);
    }

    static void plaque(GuiGraphics g, int x, int y, float tone) {
        RenderSystem.setShaderColor(tone, tone, tone, 1.0F);
        FightScreen.picture2(g, PLAQUE, x, y, PLAQUE_W, PLAQUE_H, 0, 0, PLAQUE_W, PLAQUE_H, PLAQUE_W, PLAQUE_H);
        FightScreen.picture2(g, PLAQUE_SHADOW, x, y, PLAQUE_W, PLAQUE_H, 0, 0, 576, 104, 576, 104);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    static ResourceLocation ring(int column, int growth, boolean learned) {
        int st = Math.max(1, Math.min(5, column));
        int stage = Math.max(0, Math.min(2, growth));
        return McFriend.id("skills/fight/ring_" + st + "_" + stage + (learned ? "" : "_dark"));
    }

    private static ResourceLocation tex(String name) {
        return McFriend.id("textures/gui/skills/" + name + ".png");
    }
}
