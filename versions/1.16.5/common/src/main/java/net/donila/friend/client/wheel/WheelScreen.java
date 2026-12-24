/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.wheel;

import net.donila.friend.talk.Language;
import net.donila.friend.platform.ClientOnly;



import net.donila.friend.platform.Platform;
import net.minecraft.text.LiteralText;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.donila.friend.wheel.WheelPick;
import net.donila.friend.wheel.WheelShow;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.Matrix4f;

@ClientOnly
public class WheelScreen
extends Screen {
    private static final int HEIGHT = 20;
    private static final int FLOOR = 10;
    private static final int MIN = 64;
    private static final int MAX = 200;
    private static final float QUESTION = 1.3333334f;
    private static final int LINES = 15;
    private static final int QUESTION_MAX = 150;
    private static final int RING_SHAPE = 6;
    private static final int GAP_N = 5;
    private static final int OFF_FROM_CENTER = 24;
    private static final int R_MIN = 52;
    private static final int R_MAX = 700;
    private static final float OVAL = 1.3f;
    private static final float GROWS_UP = 0.06f;
    private static final int DIMMING = 0x40000000;
    private static final int BACK = 10;
    private static final float BACK_FONT = 0.8888889f;
    private static final String BACK_TEXT = "‹ назад";
    private static final int SHIFT_N_DEPARTURE = 140;
    private static final int SHIFT_N_EXIT = 120;
    private static final Identifier WIDGETS = new Identifier((String)"textures/gui/widgets.png");
    private static final int BUTTON = 66;
    private static final int BUTTON_ABOVE = 86;
    private static final int BUTTON_CANNOT = 46;
    public static KeyBinding key;
    private static boolean waitRelease;
    private boolean keyRelease;
    private static final int EXIT = 0;
    private static final int ENTRANCE = 1;
    private final WheelShow wheel;
    private final List<Button> button = new ArrayList<Button>();
    private String folder = "";
    private final List<Button> leave3 = new ArrayList<Button>();
    private long shiftNIn = -1L;
    private boolean backSaw;
    private boolean began;
    private final Body question = new Body();
    private List<String> linesQuestion = List.of();
    private float centerW;
    private float centerH;
    private float radius;
    private float share2 = 1.0f;
    private float cx;
    private float cy;
    private boolean leave2;
    private long choiceIn = -1L;

    public static boolean mayOpens(MinecraftClient game) {
        if (waitRelease && !WheelScreen.keyPressed(game)) {
            waitRelease = false;
        }
        return !waitRelease;
    }

    private static boolean keyPressed(MinecraftClient game) {
        if (key == null) {
            return false;
        }
        InputUtil.Key toward = InputUtil.fromTranslationKey((String)key.getBoundKeyTranslationKey());
        return toward.getCategory() == InputUtil.Type.KEYSYM && toward.getCode() >= 0 && InputUtil.isKeyPressed((long)game.getWindow().getHandle(), (int)toward.getCode());
    }

    private static float bendPath(int bendPath, float p) {
        if (bendPath == 0) {
            float c1 = 1.35f;
            float c3 = c1 + 1.0f;
            return 1.0f + c3 * (float)Math.pow(p - 1.0f, 3.0) + c1 * (float)Math.pow(p - 1.0f, 2.0);
        }
        return p * p * p;
    }

    public WheelScreen(WheelShow wheel) {
        super((Text)new LiteralText((String)Language.tr(wheel.question())));
        this.wheel = wheel;
        this.keyRelease = key == null || !key.isPressed();
    }

    public boolean isPauseScreen() {
        return false;
    }

    protected void init() {
        boolean firstTime = !this.began;
        this.began = true;
        this.cx = (float)this.width / 2.0f;
        this.cy = (float)this.height / 2.0f;
        long now2 = Util.getMeasuringTimeMs();
        if (this.shiftNIn >= 0L) {
            this.arrangeFolder(now2);
            return;
        }
        this.layOut();
        if (firstTime) {
            for (WheelShow.Answer o : WheelShow.inFolder(this.wheel.answer(), this.folder)) {
                this.button.add(new Button(o));
            }
            this.layOut();
            this.question.x = this.cx;
            this.question.y = this.cy;
            this.question.o = 0.0f;
            this.question.m = 0.85f;
            this.question.alongLead(this.cx, this.cy, 1.0f, 1.0f, 180, 0, 0, now2);
            for (int i = 0; i < this.button.size(); ++i) {
                Button toward = this.button.get(i);
                toward.body.x = this.cx;
                toward.body.y = this.cy;
                toward.body.o = 0.0f;
                toward.body.m = 0.55f;
                toward.body.alongLead(toward.placeX, toward.placeY, 1.0f, 1.0f, 260, i * 32, 0, now2);
            }
        } else {
            this.question.x = this.cx;
            this.question.y = this.cy;
            for (Button toward : this.button) {
                toward.body.x = toward.placeX;
                toward.body.y = toward.placeY;
            }
        }
    }

    private void layOut() {
        int i;
        this.backSaw = !this.folder.isEmpty();
        this.linesQuestion = this.againCarry(this.backSaw ? Language.tr(WheelShow.nameFolder(this.folder)) : Language.tr(this.wheel.question()));
        this.centerW = this.backSaw ? (float)this.textRenderer.getWidth(Language.tr(BACK_TEXT)) * 0.8888889f : 0.0f;
        for (String with : this.linesQuestion) {
            this.centerW = Math.max(this.centerW, (float)this.textRenderer.getWidth(with) * 1.3333334f);
        }
        this.centerH = this.linesQuestion.size() * 15 + (this.backSaw ? 10 : 0);
        this.radius = Math.max(this.centerW, this.centerH) / 2.0f + 6.0f;
        float ban = 2.0f * this.radius;
        int n = this.button.size();
        float[] x = new float[n];
        float[] y = new float[n];
        int[] w = new int[n];
        for (int i2 = 0; i2 < n; ++i2) {
            Button toward = this.button.get(i2);
            w[i2] = toward.w = Math.min(200, Math.max(64, this.textRenderer.getWidth(Language.tr(toward.answer.text())) + 20));
        }
        for (int r = 52; r <= 700; r += 2) {
            for (int i3 = 0; i3 < n; ++i3) {
                double θ = Math.PI * 2 * (double)i3 / (double)n;
                x[i3] = (float)((double)(1.3f * (float)r) * Math.sin(θ));
                y[i3] = (float)((double)(-r) * Math.cos(θ));
            }
            if (!WheelScreen.intersect(x, y, w, ban)) break;
        }
        float width = ban / 2.0f;
        float height = ban / 2.0f;
        for (i = 0; i < n; ++i) {
            width = Math.max(width, Math.abs(x[i]) + (float)w[i] / 2.0f);
            height = Math.max(height, Math.abs(y[i]) + 10.0f);
        }
        this.share2 = Math.max(0.35f, Math.min(1.0f, Math.min(((float)this.width / 2.0f - 12.0f) / (width + 6.0f), ((float)this.height / 2.0f - 12.0f) / (height + 6.0f))));
        for (i = 0; i < n; ++i) {
            Button toward = this.button.get(i);
            toward.placeX = this.cx + x[i] * this.share2;
            toward.placeY = this.cy + y[i] * this.share2;
        }
    }

    private static boolean intersect(float[] x, float[] y, int[] w, float ban) {
        for (int i = 0; i < x.length; ++i) {
            if (Math.abs(x[i]) < ((float)w[i] + ban) / 2.0f + 24.0f && Math.abs(y[i]) < (20.0f + ban) / 2.0f + 24.0f) {
                return true;
            }
            for (int j = i + 1; j < x.length; ++j) {
                if (!(Math.abs(x[i] - x[j]) < (float)(w[i] + w[j]) / 2.0f + 5.0f) || !(Math.abs(y[i] - y[j]) < 25.0f)) continue;
                return true;
            }
        }
        return false;
    }

    private List<String> againCarry(String text) {
        ArrayList<String> lines2 = new ArrayList<String>();
        String now2 = "";
        for (String word2 : text.trim().split("\\s+")) {
            String trial;
            String string = trial = now2.isEmpty() ? word2 : now2 + " " + word2;
            if (now2.isEmpty() || (float)this.textRenderer.getWidth(trial) * 1.3333334f <= 150.0f) {
                now2 = trial;
                continue;
            }
            lines2.add(now2);
            now2 = word2;
        }
        lines2.add(now2);
        return lines2;
    }

    public void renderBackground(MatrixStack context) {
        fill(context, 0, 0, this.width, this.height, 0x40000000);
    }

    public void render(MatrixStack context, int mouseX, int mouseY, float delta) {
        long now2 = Util.getMeasuringTimeMs();
        if (this.shiftNIn >= 0L && now2 >= this.shiftNIn) {
            this.arrangeFolder(now2);
        }
        this.question.step2(now2);
        for (Button toward2 : this.leave3) {
            toward2.body.step2(now2);
            this.pointAt(toward2, false, now2);
            this.stepAim(toward2, now2);
        }
        this.leave3.removeIf(toward -> toward.body.bendPath < 0 && toward.body.o <= 0.01f);
        for (Button toward2 : this.button) {
            toward2.body.step2(now2);
            boolean above = !this.leave2 && this.shiftNIn < 0L && this.under(toward2, mouseX, mouseY);
            this.pointAt(toward2, above || toward2.pressed, now2);
            this.stepAim(toward2, now2);
        }
        this.renderBackground(context);
        this.drawPicLine(context);
        for (Button toward2 : this.leave3) {
            this.drawPicButton(context, toward2);
        }
        for (Button toward2 : this.button) {
            this.drawPicButton(context, toward2);
        }
        this.drawPicQuestion(context);
        if (!this.leave2) {
            for (Button toward2 : this.button) {
                if (toward2.answer.may() || toward2.answer.whySo().isEmpty() || !this.under(toward2, mouseX, mouseY)) continue;
                this.renderTooltip(context, (Text)new LiteralText((String)Language.tr(toward2.answer.whySo())), mouseX, mouseY);
            }
        }
    }

    private boolean under(Button toward, double mouseX, double mouseY) {
        float s = toward.growth() * this.share2;
        return toward.body.o > 0.5f && Math.abs(mouseX - (double)toward.body.x) <= (double)((float)toward.w * s / 2.0f) && Math.abs(mouseY - (double)toward.body.y) <= (double)(20.0f * s / 2.0f);
    }

    private void pointAt(Button toward, boolean above, long now2) {
        float goals2;
        float f = goals2 = above ? 1.0f : 0.0f;
        if (goals2 == toward.nTo && toward.nBegan >= 0L) {
            return;
        }
        toward.nOffFrom = toward.n2;
        toward.nTo = goals2;
        toward.nBegan = now2;
    }

    private void stepAim(Button toward, long now2) {
        if (toward.nBegan < 0L) {
            return;
        }
        float p = Math.min(1.0f, (float)(now2 - toward.nBegan) / 150.0f);
        toward.n2 = toward.nOffFrom + (toward.nTo - toward.nOffFrom) * (1.0f - (float)Math.pow(1.0f - p, 3.0));
    }

    private void drawPicButton(MatrixStack g, Button toward) {
        float o = Math.max(0.0f, Math.min(1.0f, toward.body.o));
        if (o < 0.02f) {
            return;
        }
        float s = toward.growth() * this.share2;
        int w = toward.w;
        int h = 20;
        boolean may = toward.answer.may();
        boolean aimed = may && toward.n2 > 0.5f;
        g.push();
        g.translate(toward.body.x, toward.body.y, 0.0f);
        g.scale(s, s, 1.0f);
        int shift = aimed ? 3 : 2;
        fill(g, -w / 2 + shift, -h / 2 + shift, w - w / 2 + shift, h - h / 2 + shift, WheelScreen.argb(0.55f * o, 0.0f, 0.0f, 0.0f));
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.color4f(1.0f, 1.0f, 1.0f, o);
        int v = !may ? BUTTON_CANNOT : (aimed ? BUTTON_ABOVE : BUTTON);
        RenderSystem.enableTexture();
        this.client.getTextureManager().bindTexture(WIDGETS);
        DrawableHelper.drawTexture(g, -w / 2, -h / 2, w, h, 0.0f, (float)v, 200, 20, 256, 256);
        RenderSystem.color4f(1.0f, 1.0f, 1.0f, 1.0f);
        if (o > 0.1f) {
            String text = Language.tr(toward.answer.text());
            int color2 = may ? 0xFFFFFF : 0xA0A0A0;
            drawStringWithShadow(g, this.textRenderer,  text, -this.textRenderer.getWidth(text) / 2, -4, WheelScreen.argbColor(o, color2));
        }
        g.pop();
    }

    private void drawPicQuestion(MatrixStack g) {
        float o = Math.max(0.0f, Math.min(1.0f, this.question.o));
        if (o < 0.1f) {
            return;
        }
        float lifts2 = this.backSaw ? 5.0f * this.question.m * this.share2 : 0.0f;
        float s = 1.3333334f * this.question.m * this.share2;
        g.push();
        g.translate(this.cx, this.cy - lifts2, 0.0f);
        g.scale(s, s, 1.0f);
        float all2 = (float)(this.linesQuestion.size() * 15) / 1.3333334f;
        for (int i = 0; i < this.linesQuestion.size(); ++i) {
            String with = this.linesQuestion.get(i);
            int y = Math.round(-all2 / 2.0f + (float)(i * 15) / 1.3333334f + 1.625f);
            drawStringWithShadow(g, this.textRenderer,  with, -this.textRenderer.getWidth(with) / 2, y, WheelScreen.argbColor(o, 0xFFFFFF));
        }
        g.pop();
        if (this.backSaw) {
            float sN = 0.8888889f * this.question.m * this.share2;
            float lower = (float)(this.linesQuestion.size() * 15) / 2.0f * this.question.m * this.share2 - lifts2;
            g.push();
            g.translate(this.cx, this.cy + lower + 5.0f * this.question.m * this.share2, 0.0f);
            g.scale(sN, sN, 1.0f);
            drawStringWithShadow(g, this.textRenderer,  Language.tr(BACK_TEXT), -this.textRenderer.getWidth(Language.tr(BACK_TEXT)) / 2, -4, WheelScreen.argbColor(o, 0xA0A0A0));
            g.pop();
        }
    }

    private void drawPicLine(MatrixStack g) {
        float qo = Math.max(0.0f, Math.min(1.0f, this.question.o));
        float R = this.radius * this.question.m * this.share2;
        Matrix4f m = g.peek().getModel();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableTexture();
        BufferBuilder brush = Tessellator.getInstance().getBuffer();
        brush.begin(7, VertexFormats.POSITION_COLOR);
        if (qo > 0.03f) {
            float r0 = Math.max(R, (float)Math.hypot(this.centerW * this.share2 / 2.0f + 4.0f, this.centerH * this.share2 / 2.0f + 4.0f)) * 1.8f;
            WheelScreen.spot(brush, m, this.cx, this.cy, r0, 0.34f * qo);
        }
        ArrayList<float[]> ray = new ArrayList<float[]>();
        ArrayList<Button> whose = new ArrayList<Button>();
        ArrayList<Button> all = new ArrayList<Button>(this.leave3);
        all.addAll(this.button);
        for (Button toward : all) {
            float dy;
            float dx;
            float d;
            if (toward.body.o < 0.03f || (d = (float)Math.hypot(dx = toward.body.x - this.cx, dy = toward.body.y - this.cy)) < 1.0f) continue;
            float ux = dx / d;
            float uy = dy / d;
            float s = toward.growth() * this.share2;
            float hw = (float)toward.w * s / 2.0f;
            float hh = 20.0f * s / 2.0f;
            float f = ux != 0.0f ? hw / Math.abs(ux) : Float.MAX_VALUE;
            float f2 = uy != 0.0f ? hh / Math.abs(uy) : Float.MAX_VALUE;
            float t1 = d - Math.min(f, f2) - 3.0f;
            if (!(t1 - R >= 2.0f)) continue;
            ray.add(new float[]{ux, uy, R, t1});
            whose.add(toward);
        }
        List<float[]> arc2 = qo > 0.03f ? this.arcRingShape(ray, whose, R) : List.of();
        for (int passageWay = 0; passageWay < 3; ++passageWay) {
            float shift = passageWay == 0 ? 1.5f : 0.0f;
            for (float[] arc : arc2) {
                float thickness;
                float f = thickness = passageWay == 1 ? 3.0f : 1.0f;
                int color2 = passageWay == 0 ? WheelScreen.argb(0.6f * qo, 0.0f, 0.0f, 0.0f) : (passageWay == 1 ? WheelScreen.argb(0.38f * qo, 0.0f, 0.0f, 0.0f) : WheelScreen.argb(0.62f * qo, 1.0f, 1.0f, 1.0f));
                WheelScreen.arc(brush, m, this.cx + shift, this.cy + shift, R, arc[0], arc[1], thickness, color2);
            }
            for (int i = 0; i < ray.size(); ++i) {
                float thickness;
                float[] l = (float[])ray.get(i);
                Button toward = (Button)whose.get(i);
                float o = Math.min(1.0f, toward.body.o);
                float bright = 0.62f + 0.38f * toward.n2;
                float f = thickness = passageWay == 1 ? 3.0f : 1.0f + 0.6f * toward.n2;
                int color2 = passageWay == 0 ? WheelScreen.argb(0.6f * o, 0.0f, 0.0f, 0.0f) : (passageWay == 1 ? WheelScreen.argb(0.38f * o, 0.0f, 0.0f, 0.0f) : WheelScreen.argb(bright * o, 1.0f, 1.0f, 1.0f));
                WheelScreen.line(brush, m, this.cx + l[0] * l[2] + shift, this.cy + l[1] * l[2] + shift, this.cx + l[0] * l[3] + shift, this.cy + l[1] * l[3] + shift, thickness, color2);
            }
        }
        Tessellator.getInstance().draw();
        RenderSystem.enableTexture();
    }

    private List<float[]> arcRingShape(List<float[]> ray, List<Button> whose, float R) {
        ArrayList<float[]> gaps = new ArrayList<float[]>();
        for (int i = 0; i < ray.size(); ++i) {
            float[] l = ray.get(i);
            Button toward = whose.get(i);
            float floor2 = 4.0f * (1.0f + 0.5f * toward.n2) * Math.min(1.0f, toward.body.o) / Math.max(1.0f, R);
            float φ = (float)Math.atan2((double)l[1], (double)l[0]);
            gaps.add(new float[]{φ - floor2, φ + floor2});
        }
        gaps.sort((a, b) -> Float.compare(a[0], b[0]));
        ArrayList<float[]> merged = new ArrayList<float[]>();
        Iterator<float[]> i2 = gaps.iterator();
        while (i2.hasNext()) {
            float[] last;
            float[] r2 = i2.next();
            float[] fArray = last = merged.isEmpty() ? null : (float[])merged.get(merged.size() - 1);
            if (last != null && r2[0] <= last[1]) {
                last[1] = Math.max(last[1], r2[1]);
                continue;
            }
            merged.add(new float[]{r2[0], r2[1]});
        }
        float circle = (float)Math.PI * 2;
        if (merged.size() > 1 && ((float[])merged.get(merged.size() - 1))[1] >= ((float[])merged.get(0))[0] + circle) {
            ((float[])merged.get((int)0))[0] = ((float[])merged.remove(merged.size() - 1))[0] - circle;
        }
        ArrayList<float[]> arc2 = new ArrayList<float[]>();
        if (merged.isEmpty()) {
            arc2.add(new float[]{0.0f, circle});
            return arc2;
        }
        for (int i = 0; i < merged.size(); ++i) {
            float to;
            float offFrom = ((float[])merged.get(i))[1];
            float f = to = i + 1 < merged.size() ? ((float[])merged.get(i + 1))[0] : ((float[])merged.get(0))[0] + circle;
            if (!(to > offFrom)) continue;
            arc2.add(new float[]{offFrom, to});
        }
        return arc2;
    }

    private static void line(VertexConsumer brush, Matrix4f m, float x0, float y0, float x1, float y1, float thickness, int color2) {
        float dx = x1 - x0;
        float dy = y1 - y0;
        float d = (float)Math.hypot(dx, dy);
        if (d < 0.01f) {
            return;
        }
        float nx = -dy / d * thickness / 2.0f;
        float ny = dx / d * thickness / 2.0f;
        brush.vertex(m, x0 + nx, y0 + ny, 0.0f).color(color2 >> 16 & 0xFF, color2 >> 8 & 0xFF, color2 & 0xFF, color2 >> 24 & 0xFF).next();
        brush.vertex(m, x0 - nx, y0 - ny, 0.0f).color(color2 >> 16 & 0xFF, color2 >> 8 & 0xFF, color2 & 0xFF, color2 >> 24 & 0xFF).next();
        brush.vertex(m, x1 - nx, y1 - ny, 0.0f).color(color2 >> 16 & 0xFF, color2 >> 8 & 0xFF, color2 & 0xFF, color2 >> 24 & 0xFF).next();
        brush.vertex(m, x1 + nx, y1 + ny, 0.0f).color(color2 >> 16 & 0xFF, color2 >> 8 & 0xFF, color2 & 0xFF, color2 >> 24 & 0xFF).next();
    }

    private static void arc(VertexConsumer brush, Matrix4f m, float cx, float cy, float R, float offFrom, float to, float thickness, int color2) {
        int PIECE = Math.max(1, (int)Math.ceil((double)(to - offFrom) / Math.toRadians(4.0)));
        float step2 = (to - offFrom) / (float)PIECE;
        for (int i = 0; i < PIECE; ++i) {
            float a = offFrom + (float)i * step2;
            float b = a + step2;
            WheelScreen.line(brush, m, cx + R * (float)Math.cos(a - 0.002f), cy + R * (float)Math.sin(a - 0.002f), cx + R * (float)Math.cos(b + 0.002f), cy + R * (float)Math.sin(b + 0.002f), thickness, color2);
        }
    }

    private static void spot(VertexConsumer brush, Matrix4f m, float cx, float cy, float r, float ALPHA) {
        int PIECE = 48;
        int middle = WheelScreen.argb(ALPHA, 0.0f, 0.0f, 0.0f);
        int edge = WheelScreen.argb(0.0f, 0.0f, 0.0f, 0.0f);
        for (int i = 0; i < PIECE; ++i) {
            double a = Math.PI * 2 * (double)i / (double)PIECE;
            double b = Math.PI * 2 * (double)(i + 1) / (double)PIECE;
            brush.vertex(m, cx, cy, 0.0f).color(middle >> 16 & 0xFF, middle >> 8 & 0xFF, middle & 0xFF, middle >> 24 & 0xFF).next();
            brush.vertex(m, cx + r * (float)Math.cos(a), cy + r * (float)Math.sin(a), 0.0f).color(edge >> 16 & 0xFF, edge >> 8 & 0xFF, edge & 0xFF, edge >> 24 & 0xFF).next();
            brush.vertex(m, cx + r * (float)Math.cos(b), cy + r * (float)Math.sin(b), 0.0f).color(edge >> 16 & 0xFF, edge >> 8 & 0xFF, edge & 0xFF, edge >> 24 & 0xFF).next();
            brush.vertex(m, cx, cy, 0.0f).color(middle >> 16 & 0xFF, middle >> 8 & 0xFF, middle & 0xFF, middle >> 24 & 0xFF).next();
        }
    }

    private static int argb(float a, float r, float g, float b) {
        return (int)(Math.max(0.0f, Math.min(1.0f, a)) * 255.0f) << 24 | (int)(r * 255.0f) << 16 | (int)(g * 255.0f) << 8 | (int)(b * 255.0f);
    }

    private static int argbColor(float a, int rgb) {
        return Math.max(4, (int)(Math.max(0.0f, Math.min(1.0f, a)) * 255.0f)) << 24 | rgb;
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.leave2 || this.choiceIn >= 0L || this.shiftNIn >= 0L) {
            return true;
        }
        if (button == 1) {
            if (!this.folder.isEmpty()) {
                this.opensFolder(WheelShow.higher(this.folder));
            }
            return true;
        }
        if (button != 0) {
            return true;
        }
        for (Button toward : this.button) {
            if (!this.under(toward, mouseX, mouseY) || !toward.answer.may()) continue;
            if (toward.answer.folderWhether()) {
                this.opensFolder(toward.answer.opens());
            } else {
                this.choice(toward);
            }
            return true;
        }
        if (!this.folder.isEmpty() && Math.hypot(mouseX - (double)this.cx, mouseY - (double)this.cy) <= (double)(this.radius * this.share2)) {
            this.opensFolder(WheelShow.higher(this.folder));
        }
        return true;
    }

    private void opensFolder(String path) {
        long now2 = Util.getMeasuringTimeMs();
        this.client.getSoundManager().play((SoundInstance)PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, (float)1.0f));
        for (Button toward : this.button) {
            toward.body.alongLead(this.cx, this.cy, 0.0f, 0.55f, 140, 0, 1, now2);
            this.leave3.add(toward);
        }
        this.button.clear();
        this.question.alongLead(this.cx, this.cy, 0.0f, 0.85f, 120, 0, 1, now2);
        this.folder = path;
        for (WheelShow.Answer o : WheelShow.inFolder(this.wheel.answer(), path)) {
            Button toward = new Button(o);
            toward.body.x = this.cx;
            toward.body.y = this.cy;
            toward.body.o = 0.0f;
            toward.body.m = 0.55f;
            this.button.add(toward);
        }
        this.shiftNIn = now2 + 120L;
    }

    private void arrangeFolder(long now2) {
        this.shiftNIn = -1L;
        this.layOut();
        this.question.x = this.cx;
        this.question.y = this.cy;
        this.question.o = 0.0f;
        this.question.m = 0.85f;
        this.question.alongLead(this.cx, this.cy, 1.0f, 1.0f, 180, 0, 0, now2);
        for (int i = 0; i < this.button.size(); ++i) {
            Button toward = this.button.get(i);
            toward.body.x = this.cx;
            toward.body.y = this.cy;
            toward.body.o = 0.0f;
            toward.body.m = 0.55f;
            toward.body.alongLead(toward.placeX, toward.placeY, 1.0f, 1.0f, 260, i * 32, 0, now2);
        }
    }

    private void choice(Button toward) {
        this.client.getSoundManager().play((SoundInstance)PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, (float)1.0f));
        toward.pressed = true;
        this.choiceIn = Util.getMeasuringTimeMs();
                Platform.get().sendToServer(new WheelPick(toward.answer.id(), this.wheel.bed()));
        if (this.client.player != null) {
            this.client.player.sendMessage((Text)new LiteralText((String)(Language.tr("Выбрано: ") + Language.tr(toward.answer.text()))), true);
        }
    }

    public void tick() {
        long now2 = Util.getMeasuringTimeMs();
        if (this.choiceIn >= 0L && !this.leave2 && now2 - this.choiceIn >= 140L) {
            this.leave();
        }
        if (this.leave2 && this.question.bendPath < 0 && this.button.stream().allMatch(toward -> toward.body.bendPath < 0) && this.leave3.stream().allMatch(toward -> toward.body.bendPath < 0)) {
            this.client.openScreen(null);
        }
    }

    private void leave() {
        if (this.leave2) {
            return;
        }
        this.leave2 = true;
        this.shiftNIn = -1L;
        long now2 = Util.getMeasuringTimeMs();
        this.question.alongLead(this.cx, this.cy, 0.0f, 0.85f, 150, 0, 1, now2);
        for (Button toward : this.button) {
            toward.body.alongLead(this.cx, this.cy, 0.0f, 0.55f, 150, 0, 1, now2);
        }
    }

    public void onClose() {
        this.leave();
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (key != null && key.matchesKey(keyCode, scanCode)) {
            if (this.keyRelease) {
                waitRelease = true;
                this.leave();
            }
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (key != null && key.matchesKey(keyCode, scanCode)) {
            this.keyRelease = true;
        }
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @ClientOnly
    private static final class Body {
        float x;
        float y;
        float o;
        float m;
        float offFromX;
        float offFromY;
        float offFromO;
        float offFromM;
        float toX;
        float toY;
        float toO;
        float toM;
        long began;
        int length;
        int delay;
        int bendPath = -1;

        private Body() {
        }

        void alongLead(float x, float y, float o, float m, int length, int delay, int bendPath, long now2) {
            this.offFromX = this.x;
            this.offFromY = this.y;
            this.offFromO = this.o;
            this.offFromM = this.m;
            this.toX = x;
            this.toY = y;
            this.toO = o;
            this.toM = m;
            this.length = length;
            this.delay = delay;
            this.bendPath = bendPath;
            this.began = now2;
        }

        boolean step2(long now2) {
            if (this.bendPath < 0) {
                return false;
            }
            float p = this.length <= 0 ? 1.0f : Math.min(1.0f, Math.max(0.0f, (float)(now2 - this.began - (long)this.delay) / (float)this.length));
            float e = WheelScreen.bendPath(this.bendPath, p);
            this.x = this.offFromX + (this.toX - this.offFromX) * e;
            this.y = this.offFromY + (this.toY - this.offFromY) * e;
            this.m = this.offFromM + (this.toM - this.offFromM) * e;
            float q = this.toO > this.offFromO ? Math.min(1.0f, p * 1.7f) : p;
            this.o = this.offFromO + (this.toO - this.offFromO) * q;
            if (p >= 1.0f) {
                this.bendPath = -1;
                return false;
            }
            return true;
        }
    }

    @ClientOnly
    private static final class Button {
        final WheelShow.Answer answer;
        final Body body = new Body();
        int w;
        float placeX;
        float placeY;
        float n2;
        float nOffFrom;
        float nTo;
        long nBegan = -1L;
        boolean pressed;

        Button(WheelShow.Answer answer) {
            this.answer = answer;
        }

        float growth() {
            return this.body.m * (1.0f + 0.06f * this.n2);
        }
    }
}

