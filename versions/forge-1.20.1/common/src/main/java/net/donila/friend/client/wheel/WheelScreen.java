package net.donila.friend.client.wheel;


import net.donila.friend.talk.Language;
import net.donila.friend.client.Sprites;
import net.donila.friend.platform.ClientOnly;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.donila.friend.client.glow.PointerHud;
import net.donila.friend.client.skills.SkillsScreen;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.okno.BoryaWindowOpen;
import net.donila.friend.platform.Platform;
import net.donila.friend.wheel.WheelPick;
import net.donila.friend.wheel.WheelShow;
import net.minecraft.Util;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import org.joml.Matrix4f;

@ClientOnly
public class WheelScreen extends Screen {
    private static final int HEIGHT = 20;
    private static final int FLOOR = 10;
    private static final int MIN = 64;
    private static final int MAX = 200;
    private static final float QUESTION = 1.3333334F;
    private static final int LINES = 15;
    private static final int QUESTION_MAX = 150;
    private static final int RING_SHAPE = 6;
    private static final int GAP_N = 5;
    private static final int OFF_FROM_CENTER = 24;
    private static final int R_MIN = 52;
    private static final int R_MAX = 700;
    private static final float OVAL = 1.3F;
    private static final float GROWS_UP = 0.06F;
    private static final int DIMMING = 1073741824;
    private static final int BACK = 10;
    private static final float BACK_FONT = 0.8888889F;
    private static final String BACK_TEXT = "‹ назад";
    private static final int SHIFT_N_DEPARTURE = 140;
    private static final int SHIFT_N_EXIT = 120;
    private static final ResourceLocation BUTTON = new ResourceLocation("minecraft", "widget/button");
    private static final ResourceLocation BUTTON_ABOVE = new ResourceLocation("minecraft", "widget/button_highlighted");
    private static final ResourceLocation BUTTON_CANNOT = new ResourceLocation("minecraft", "widget/button_disabled");
    public static KeyMapping key;
    private static boolean waitRelease;
    private boolean keyRelease;
    private static final int EXIT = 0;
    private static final int ENTRANCE = 1;
    private final WheelShow wheel;
    private final List<WheelScreen.Button> button = new ArrayList<>();
    private String folder = "";
    private final List<WheelScreen.Button> leave3 = new ArrayList<>();
    private long shiftNIn = -1L;
    private boolean backSaw;
    private boolean began;
    private final WheelScreen.Body question = new WheelScreen.Body();
    private List<String> linesQuestion = List.of();
    private float centerW;
    private float centerH;
    private float radius;
    private float share2 = 1.0F;
    private float cx;
    private float cy;
    private boolean leave2;
    private long choiceIn = -1L;
    private BoryaEntity dollCenter;

    public static boolean mayOpens(Minecraft game) {
        if (waitRelease && !keyPressed(game)) {
            waitRelease = false;
        }

        return !waitRelease;
    }

    private static boolean keyPressed(Minecraft game) {
        if (key == null) {
            return false;
        }

        Key toward = InputConstants.getKey(key.saveString());
        return toward.getType() == Type.KEYSYM && toward.getValue() >= 0 && InputConstants.isKeyDown(game.getWindow().getWindow(), toward.getValue());
    }

    private static float bendPath(int bendPath, float p) {
        if (bendPath == 0) {
            float c1 = 1.35F;
            float c3 = c1 + 1.0F;
            return 1.0F + c3 * (float)Math.pow(p - 1.0F, 3.0) + c1 * (float)Math.pow(p - 1.0F, 2.0);
        } else {
            return p * p * p;
        }
    }

    public WheelScreen(WheelShow wheel) {
        super(Component.literal(Language.tr(wheel.question())));
        this.wheel = wheel;
        this.keyRelease = key == null || !key.isDown();
    }

    public boolean isPauseScreen() {
        return false;
    }

    protected void init() {
        boolean firstTime = !this.began;
        if (firstTime) {
            this.wheel.answer().removeIf(answer -> {
                String id = answer.id();
                return "подсветить".equals(id) || "указать".equals(id) || "пассив".equals(id) || "актив".equals(id);
            });
            boolean hasAction = this.wheel.answer().stream().anyMatch(a -> a.folder().startsWith("Действие…"));
            String searchFolder = hasAction ? "Действие…/Отслеживание…" : "Отслеживание";
            this.wheel.answer().add(new WheelShow.Answer(
                "пассив",
                PointerHud.passiveOn() ? "Пассивное отслеживание · вкл" : "Пассивное отслеживание",
                true,
                "",
                searchFolder
            ));
            this.wheel.answer().add(new WheelShow.Answer(
                "актив",
                PointerHud.searching() ? "Активный поиск · вкл" : "Активный поиск",
                true,
                "",
                searchFolder
            ));
        }
        this.began = true;
        this.cx = this.width / 2.0F;
        this.cy = this.height / 2.0F;
        long now2 = Util.getMillis();
        if (this.shiftNIn >= 0L) {
            this.arrangeFolder(now2);
        } else {
            this.layOut();
            if (firstTime) {
                for (WheelShow.Answer o : WheelShow.inFolder(this.wheel.answer(), this.folder)) {
                    this.button.add(new WheelScreen.Button(o));
                }

                this.layOut();
                this.question.x = this.cx;
                this.question.y = this.cy;
                this.question.o = 0.0F;
                this.question.m = 0.85F;
                this.question.alongLead(this.cx, this.cy, 1.0F, 1.0F, 180, 0, 0, now2);

                for (int i = 0; i < this.button.size(); i++) {
                    WheelScreen.Button toward = this.button.get(i);
                    toward.body.x = this.cx;
                    toward.body.y = this.cy;
                    toward.body.o = 0.0F;
                    toward.body.m = 0.55F;
                    toward.body.alongLead(toward.placeX, toward.placeY, 1.0F, 1.0F, 260, i * 32, 0, now2);
                }
            } else {
                this.question.x = this.cx;
                this.question.y = this.cy;

                for (WheelScreen.Button toward : this.button) {
                    toward.body.x = toward.placeX;
                    toward.body.y = toward.placeY;
                }
            }
        }
    }

    private void layOut() {
        this.backSaw = !this.folder.isEmpty();
        this.linesQuestion = this.againCarry(this.backSaw ? Language.tr(WheelShow.nameFolder(this.folder)) : Language.tr(this.wheel.question()));
        this.centerW = this.backSaw ? this.font.width(Language.tr(BACK_TEXT)) * 0.8888889F : 0.0F;

        for (String with : this.linesQuestion) {
            this.centerW = Math.max(this.centerW, this.font.width(with) * 1.3333334F);
        }

        this.centerH = this.linesQuestion.size() * 15 + (this.backSaw ? 10 : 0);
        if (this.folder.isEmpty()) {
            this.centerW = Math.max(this.centerW, 56.0F);
            this.centerH = Math.max(this.centerH, 68.0F);
        }
        this.radius = Math.max(this.centerW, this.centerH) / 2.0F + 6.0F;
        float ban = 2.0F * this.radius;
        int n = this.button.size();
        float[] x = new float[n];
        float[] y = new float[n];
        int[] w = new int[n];

        for (int i = 0; i < n; i++) {
            WheelScreen.Button toward = this.button.get(i);
            toward.w = Math.min(200, Math.max(64, this.font.width(Language.tr(toward.answer.text())) + 20));
            w[i] = toward.w;
        }

        for (int r = 52; r <= 700; r += 2) {
            for (int i = 0; i < n; i++) {
                double θ = (Math.PI * 2) * i / n;
                x[i] = (float)(1.3F * r * Math.sin(θ));
                y[i] = (float)(-r * Math.cos(θ));
            }

            if (!intersect(x, y, w, ban)) {
                break;
            }
        }

        float width = ban / 2.0F;
        float height = ban / 2.0F;

        for (int i = 0; i < n; i++) {
            width = Math.max(width, Math.abs(x[i]) + w[i] / 2.0F);
            height = Math.max(height, Math.abs(y[i]) + 10.0F);
        }

        this.share2 = Math.max(0.35F, Math.min(1.0F, Math.min((this.width / 2.0F - 12.0F) / (width + 6.0F), (this.height / 2.0F - 12.0F) / (height + 6.0F))));

        for (int i = 0; i < n; i++) {
            WheelScreen.Button toward = this.button.get(i);
            toward.placeX = this.cx + x[i] * this.share2;
            toward.placeY = this.cy + y[i] * this.share2;
        }
    }

    private static boolean intersect(float[] x, float[] y, int[] w, float ban) {
        for (int i = 0; i < x.length; i++) {
            if (Math.abs(x[i]) < (w[i] + ban) / 2.0F + 24.0F && Math.abs(y[i]) < (20.0F + ban) / 2.0F + 24.0F) {
                return true;
            }

            for (int j = i + 1; j < x.length; j++) {
                if (Math.abs(x[i] - x[j]) < (w[i] + w[j]) / 2.0F + 5.0F && Math.abs(y[i] - y[j]) < 25.0F) {
                    return true;
                }
            }
        }

        return false;
    }

    private List<String> againCarry(String text) {
        List<String> lines2 = new ArrayList<>();
        String now2 = "";

        for (String word2 : text.trim().split("\\s+")) {
            String trial = now2.isEmpty() ? word2 : now2 + " " + word2;
            if (!now2.isEmpty() && !(this.font.width(trial) * 1.3333334F <= 150.0F)) {
                lines2.add(now2);
                now2 = word2;
            } else {
                now2 = trial;
            }
        }

        lines2.add(now2);
        return lines2;
    }

    public void renderBackground(GuiGraphics context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 1073741824);
    }

    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        long now2 = Util.getMillis();
        if (this.shiftNIn >= 0L && now2 >= this.shiftNIn) {
            this.arrangeFolder(now2);
        }

        this.question.step2(now2);

        for (WheelScreen.Button toward : this.leave3) {
            toward.body.step2(now2);
            this.pointAt(toward, false, now2);
            this.stepAim(toward, now2);
        }

        this.leave3.removeIf(kx -> kx.body.bendPath < 0 && kx.body.o <= 0.01F);

        for (WheelScreen.Button toward : this.button) {
            toward.body.step2(now2);
            boolean above = !this.leave2 && this.shiftNIn < 0L && this.under(toward, mouseX, mouseY);
            this.pointAt(toward, above || toward.pressed, now2);
            this.stepAim(toward, now2);
        }

        this.renderBackground(context, mouseX, mouseY, delta);
        this.drawPicLine(context);

        for (WheelScreen.Button toward : this.leave3) {
            this.drawPicButton(context, toward);
        }

        for (WheelScreen.Button toward : this.button) {
            this.drawPicButton(context, toward);
        }

        this.drawPicQuestion(context, mouseX, mouseY);
        if (!this.leave2) {
            for (WheelScreen.Button toward : this.button) {
                if (!toward.answer.may() && !toward.answer.whySo().isEmpty() && this.under(toward, mouseX, mouseY)) {
                    context.renderTooltip(this.font, Component.literal(Language.tr(toward.answer.whySo())), mouseX, mouseY);
                }
            }
        }
    }

    private boolean under(WheelScreen.Button toward, double mouseX, double mouseY) {
        float s = toward.growth() * this.share2;
        return toward.body.o > 0.5F && Math.abs(mouseX - toward.body.x) <= toward.w * s / 2.0F && Math.abs(mouseY - toward.body.y) <= 20.0F * s / 2.0F;
    }

    private void pointAt(WheelScreen.Button toward, boolean above, long now2) {
        float goals2 = above ? 1.0F : 0.0F;
        if (goals2 != toward.nTo || toward.nBegan < 0L) {
            toward.nOffFrom = toward.n2;
            toward.nTo = goals2;
            toward.nBegan = now2;
        }
    }

    private void stepAim(WheelScreen.Button toward, long now2) {
        if (toward.nBegan >= 0L) {
            float p = Math.min(1.0F, (float)(now2 - toward.nBegan) / 150.0F);
            toward.n2 = toward.nOffFrom + (toward.nTo - toward.nOffFrom) * (1.0F - (float)Math.pow(1.0F - p, 3.0));
        }
    }

    private void drawPicButton(GuiGraphics g, WheelScreen.Button toward) {
        float o = Math.max(0.0F, Math.min(1.0F, toward.body.o));
        if (!(o < 0.02F)) {
            float s = toward.growth() * this.share2;
            int w = toward.w;
            int h = 20;
            boolean may = toward.answer.may();
            boolean aimed = may && toward.n2 > 0.5F;
            g.pose().pushPose();
            g.pose().translate(toward.body.x, toward.body.y, 0.0F);
            g.pose().scale(s, s, 1.0F);
            int shift = aimed ? 3 : 2;
            g.fill(-w / 2 + shift, -h / 2 + shift, w - w / 2 + shift, h - h / 2 + shift, argb(0.55F * o, 0.0F, 0.0F, 0.0F));
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            g.setColor(1.0F, 1.0F, 1.0F, o);
            Sprites.blitImage(            g, !may ? BUTTON_CANNOT : (aimed ? BUTTON_ABOVE : BUTTON), -w / 2, -h / 2, w, h);
            g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            if (o > 0.1F) {
                String text = Language.tr(toward.answer.text());
                int color2 = may ? 16777215 : 10526880;
                g.drawString(this.font, text, -this.font.width(text) / 2, -4, argbColor(o, color2), true);
            }

            g.pose().popPose();
        }
    }

    private BoryaEntity centeredBorya() {
        if (this.minecraft == null || this.minecraft.level == null) {
            return null;
        }
        if (this.dollCenter == null || this.dollCenter.level() != this.minecraft.level) {
            this.dollCenter = new BoryaEntity(ModEntities.BORYA, this.minecraft.level);
        }
        return this.dollCenter;
    }

    private void drawPicQuestion(GuiGraphics g, int mouseX, int mouseY) {
        float o = Math.max(0.0F, Math.min(1.0F, this.question.o));
        if (!(o < 0.1F)) {
            if (this.folder.isEmpty()) {
                BoryaEntity borya = this.centeredBorya();
                if (borya != null) {
                    int scale = Math.max(12, Math.round(25.0F * this.question.m * this.share2));
                    // 1.20.1 ставит фигуру ступнями на точку, а не в прямоугольник, как 1.21 (см. BoryaWindowScreen):
                    // ступни опускаются на полроста от центра, углы взгляда считаются от центра.
                    int centerX = Math.round(this.cx);
                    int centerY = Math.round(this.cy);
                    int feetPos = centerY + Math.round(borya.getBbHeight() * scale / 2.0F);
                    InventoryScreen.renderEntityInInventoryFollowsMouse(
                        g, centerX, feetPos, scale, (float)(centerX - mouseX), (float)(centerY - mouseY), borya
                    );
                    return;
                }
            }
            float lifts2 = this.backSaw ? 5.0F * this.question.m * this.share2 : 0.0F;
            float s = 1.3333334F * this.question.m * this.share2;
            g.pose().pushPose();
            g.pose().translate(this.cx, this.cy - lifts2, 0.0F);
            g.pose().scale(s, s, 1.0F);
            float all2 = this.linesQuestion.size() * 15 / 1.3333334F;

            for (int i = 0; i < this.linesQuestion.size(); i++) {
                String with = this.linesQuestion.get(i);
                int y = Math.round(-all2 / 2.0F + i * 15 / 1.3333334F + 1.625F);
                g.drawString(this.font, with, -this.font.width(with) / 2, y, argbColor(o, 16777215), true);
            }

            g.pose().popPose();
            if (this.backSaw) {
                float sN = 0.8888889F * this.question.m * this.share2;
                float lower = this.linesQuestion.size() * 15 / 2.0F * this.question.m * this.share2 - lifts2;
                g.pose().pushPose();
                g.pose().translate(this.cx, this.cy + lower + 5.0F * this.question.m * this.share2, 0.0F);
                g.pose().scale(sN, sN, 1.0F);
                g.drawString(this.font, Language.tr(BACK_TEXT), -this.font.width(Language.tr(BACK_TEXT)) / 2, -4, argbColor(o, 10526880), true);
                g.pose().popPose();
            }
        }
    }

    private void drawPicLine(GuiGraphics g) {
        float qo = Math.max(0.0F, Math.min(1.0F, this.question.o));
        float R = this.radius * this.question.m * this.share2;
        Matrix4f m = g.pose().last().pose();
        VertexConsumer brush = g.bufferSource().getBuffer(RenderType.gui());
        if (qo > 0.03F) {
            float r0 = Math.max(R, (float)Math.hypot(this.centerW * this.share2 / 2.0F + 4.0F, this.centerH * this.share2 / 2.0F + 4.0F)) * 1.8F;
            spot(brush, m, this.cx, this.cy, r0, 0.34F * qo);
        }

        List<float[]> ray = new ArrayList<>();
        List<WheelScreen.Button> whose = new ArrayList<>();
        List<WheelScreen.Button> all = new ArrayList<>(this.leave3);
        all.addAll(this.button);

        for (WheelScreen.Button toward : all) {
            if (!(toward.body.o < 0.03F)) {
                float dx = toward.body.x - this.cx;
                float dy = toward.body.y - this.cy;
                float d = (float)Math.hypot(dx, dy);
                if (!(d < 1.0F)) {
                    float ux = dx / d;
                    float uy = dy / d;
                    float s = toward.growth() * this.share2;
                    float hw = toward.w * s / 2.0F;
                    float hh = 20.0F * s / 2.0F;
                    float t1 = d - Math.min(ux != 0.0F ? hw / Math.abs(ux) : Float.MAX_VALUE, uy != 0.0F ? hh / Math.abs(uy) : Float.MAX_VALUE) - 3.0F;
                    if (t1 - R >= 2.0F) {
                        ray.add(new float[]{ux, uy, R, t1});
                        whose.add(toward);
                    }
                }
            }
        }

        List<float[]> arc2 = qo > 0.03F ? this.arcRingShape(ray, whose, R) : List.of();

        for (int passageWay = 0; passageWay < 3; passageWay++) {
            float shift = passageWay == 0 ? 1.5F : 0.0F;

            for (float[] arc : arc2) {
                float thickness = passageWay == 1 ? 3.0F : 1.0F;
                int color2 = passageWay == 0
                    ? argb(0.6F * qo, 0.0F, 0.0F, 0.0F)
                    : (passageWay == 1 ? argb(0.38F * qo, 0.0F, 0.0F, 0.0F) : argb(0.62F * qo, 1.0F, 1.0F, 1.0F));
                arc(brush, m, this.cx + shift, this.cy + shift, R, arc[0], arc[1], thickness, color2);
            }

            for (int i = 0; i < ray.size(); i++) {
                float[] l = ray.get(i);
                WheelScreen.Button toward = whose.get(i);
                float o = Math.min(1.0F, toward.body.o);
                float bright = 0.62F + 0.38F * toward.n2;
                float thickness = passageWay == 1 ? 3.0F : 1.0F + 0.6F * toward.n2;
                int color2 = passageWay == 0
                    ? argb(0.6F * o, 0.0F, 0.0F, 0.0F)
                    : (passageWay == 1 ? argb(0.38F * o, 0.0F, 0.0F, 0.0F) : argb(bright * o, 1.0F, 1.0F, 1.0F));
                line(
                    brush,
                    m,
                    this.cx + l[0] * l[2] + shift,
                    this.cy + l[1] * l[2] + shift,
                    this.cx + l[0] * l[3] + shift,
                    this.cy + l[1] * l[3] + shift,
                    thickness,
                    color2
                );
            }
        }

        g.flush();
    }

    private List<float[]> arcRingShape(List<float[]> ray, List<WheelScreen.Button> whose, float R) {
        List<float[]> gaps = new ArrayList<>();

        for (int i = 0; i < ray.size(); i++) {
            float[] l = ray.get(i);
            WheelScreen.Button toward = whose.get(i);
            float floor2 = 4.0F * (1.0F + 0.5F * toward.n2) * Math.min(1.0F, toward.body.o) / Math.max(1.0F, R);
            float φ = (float)Math.atan2(l[1], l[0]);
            gaps.add(new float[]{φ - floor2, φ + floor2});
        }

        gaps.sort((a, b) -> Float.compare(a[0], b[0]));
        List<float[]> merged = new ArrayList<>();

        for (float[] r2 : gaps) {
            float[] last = merged.isEmpty() ? null : merged.get(merged.size() - 1);
            if (last != null && r2[0] <= last[1]) {
                last[1] = Math.max(last[1], r2[1]);
            } else {
                merged.add(new float[]{r2[0], r2[1]});
            }
        }

        float circle = (float) (Math.PI * 2);
        if (merged.size() > 1 && merged.get(merged.size() - 1)[1] >= merged.get(0)[0] + circle) {
            merged.get(0)[0] = merged.remove(merged.size() - 1)[0] - circle;
        }

        List<float[]> arc2 = new ArrayList<>();
        if (merged.isEmpty()) {
            arc2.add(new float[]{0.0F, circle});
            return arc2;
        }

        for (int i = 0; i < merged.size(); i++) {
            float offFrom = merged.get(i)[1];
            float to = i + 1 < merged.size() ? merged.get(i + 1)[0] : merged.get(0)[0] + circle;
            if (to > offFrom) {
                arc2.add(new float[]{offFrom, to});
            }
        }

        return arc2;
    }

    private static void line(VertexConsumer brush, Matrix4f m, float x0, float y0, float x1, float y1, float thickness, int color2) {
        float dx = x1 - x0;
        float dy = y1 - y0;
        float d = (float)Math.hypot(dx, dy);
        if (!(d < 0.01F)) {
            float nx = -dy / d * thickness / 2.0F;
            float ny = dx / d * thickness / 2.0F;
            brush.vertex(m, x0 + nx, y0 + ny, 0.0F).color(color2).endVertex();
            brush.vertex(m, x0 - nx, y0 - ny, 0.0F).color(color2).endVertex();
            brush.vertex(m, x1 - nx, y1 - ny, 0.0F).color(color2).endVertex();
            brush.vertex(m, x1 + nx, y1 + ny, 0.0F).color(color2).endVertex();
        }
    }

    private static void arc(VertexConsumer brush, Matrix4f m, float cx, float cy, float R, float offFrom, float to, float thickness, int color2) {
        int PIECE = Math.max(1, (int)Math.ceil((to - offFrom) / Math.toRadians(4.0)));
        float step2 = (to - offFrom) / PIECE;

        for (int i = 0; i < PIECE; i++) {
            float a = offFrom + i * step2;
            float b = a + step2;
            line(
                brush,
                m,
                cx + R * (float)Math.cos(a - 0.002F),
                cy + R * (float)Math.sin(a - 0.002F),
                cx + R * (float)Math.cos(b + 0.002F),
                cy + R * (float)Math.sin(b + 0.002F),
                thickness,
                color2
            );
        }
    }

    private static void spot(VertexConsumer brush, Matrix4f m, float cx, float cy, float r, float ALPHA) {
        int PIECE = 48;
        int middle = argb(ALPHA, 0.0F, 0.0F, 0.0F);
        int edge = argb(0.0F, 0.0F, 0.0F, 0.0F);

        for (int i = 0; i < PIECE; i++) {
            double a = (Math.PI * 2) * i / PIECE;
            double b = (Math.PI * 2) * (i + 1) / PIECE;
            brush.vertex(m, cx, cy, 0.0F).color(middle).endVertex();
            brush.vertex(m, cx + r * (float)Math.cos(a), cy + r * (float)Math.sin(a), 0.0F).color(edge).endVertex();
            brush.vertex(m, cx + r * (float)Math.cos(b), cy + r * (float)Math.sin(b), 0.0F).color(edge).endVertex();
            brush.vertex(m, cx, cy, 0.0F).color(middle).endVertex();
        }
    }

    private static int argb(float a, float r, float g, float b) {
        return (int)(Math.max(0.0F, Math.min(1.0F, a)) * 255.0F) << 24 | (int)(r * 255.0F) << 16 | (int)(g * 255.0F) << 8 | (int)(b * 255.0F);
    }

    private static int argbColor(float a, int rgb) {
        return Math.max(4, (int)(Math.max(0.0F, Math.min(1.0F, a)) * 255.0F)) << 24 | rgb;
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!this.leave2 && this.choiceIn < 0L && this.shiftNIn < 0L) {
            if (button == 1) {
                if (!this.folder.isEmpty()) {
                    this.opensFolder(WheelShow.higher(this.folder));
                }

                return true;
            } else {
                if (button != 0) {
                    return true;
                }

                for (WheelScreen.Button toward : this.button) {
                    if (this.under(toward, mouseX, mouseY) && toward.answer.may()) {
                        if (toward.answer.folderWhether()) {
                            this.opensFolder(toward.answer.opens());
                        } else {
                            this.choice(toward);
                        }

                        return true;
                    }
                }

                if (Math.hypot(mouseX - this.cx, mouseY - this.cy) <= this.radius * this.share2) {
                    if (!this.folder.isEmpty()) {
                        this.opensFolder(WheelShow.higher(this.folder));
                    } else {
                        this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                        this.minecraft.setScreen(null);
                        Platform.get().sendToServer(new BoryaWindowOpen());
                    }
                }

                return true;
            }
        } else {
            return true;
        }
    }

    private void opensFolder(String path) {
        long now2 = Util.getMillis();
        this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));

        for (WheelScreen.Button toward : this.button) {
            toward.body.alongLead(this.cx, this.cy, 0.0F, 0.55F, 140, 0, 1, now2);
            this.leave3.add(toward);
        }

        this.button.clear();
        this.question.alongLead(this.cx, this.cy, 0.0F, 0.85F, 120, 0, 1, now2);
        this.folder = path;

        for (WheelShow.Answer o : WheelShow.inFolder(this.wheel.answer(), path)) {
            WheelScreen.Button toward = new WheelScreen.Button(o);
            toward.body.x = this.cx;
            toward.body.y = this.cy;
            toward.body.o = 0.0F;
            toward.body.m = 0.55F;
            this.button.add(toward);
        }

        this.shiftNIn = now2 + 120L;
    }

    private void arrangeFolder(long now2) {
        this.shiftNIn = -1L;
        this.layOut();
        this.question.x = this.cx;
        this.question.y = this.cy;
        this.question.o = 0.0F;
        this.question.m = 0.85F;
        this.question.alongLead(this.cx, this.cy, 1.0F, 1.0F, 180, 0, 0, now2);

        for (int i = 0; i < this.button.size(); i++) {
            WheelScreen.Button toward = this.button.get(i);
            toward.body.x = this.cx;
            toward.body.y = this.cy;
            toward.body.o = 0.0F;
            toward.body.m = 0.55F;
            toward.body.alongLead(toward.placeX, toward.placeY, 1.0F, 1.0F, 260, i * 32, 0, now2);
        }
    }

    private void choice(WheelScreen.Button toward) {
        this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        if ("навыки".equals(toward.answer.id())) {
            this.minecraft.setScreen(new SkillsScreen());
            return;
        }
        toward.pressed = true;
        this.choiceIn = Util.getMillis();
        Platform.get().sendToServer(new WheelPick(toward.answer.id(), this.wheel.bed()));
        if (this.minecraft.player != null) {
            this.minecraft.player.displayClientMessage(Component.literal(Language.tr("Выбрано: ") + Language.tr(toward.answer.text())), true);
        }
    }

    public void tick() {
        long now2 = Util.getMillis();
        if (this.choiceIn >= 0L && !this.leave2 && now2 - this.choiceIn >= 140L) {
            this.leave();
        }

        if (this.leave2
            && this.question.bendPath < 0
            && this.button.stream().allMatch(toward -> toward.body.bendPath < 0)
            && this.leave3.stream().allMatch(toward -> toward.body.bendPath < 0)) {
            this.minecraft.setScreen(null);
        }
    }

    private void leave() {
        if (!this.leave2) {
            this.leave2 = true;
            this.shiftNIn = -1L;
            long now2 = Util.getMillis();
            this.question.alongLead(this.cx, this.cy, 0.0F, 0.85F, 150, 0, 1, now2);

            for (WheelScreen.Button toward : this.button) {
                toward.body.alongLead(this.cx, this.cy, 0.0F, 0.55F, 150, 0, 1, now2);
            }
        }
    }

    public void onClose() {
        this.leave();
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (key != null && key.matches(keyCode, scanCode)) {
            if (this.keyRelease) {
                waitRelease = true;
                this.leave();
            }

            return true;
        } else {
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
    }

    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (key != null && key.matches(keyCode, scanCode)) {
            this.keyRelease = true;
        }

        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @ClientOnly
    private static final class Button {
        final WheelShow.Answer answer;
        final WheelScreen.Body body = new WheelScreen.Body();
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
            return this.body.m * (1.0F + 0.06F * this.n2);
        }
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
            } else {
                float p = this.length <= 0 ? 1.0F : Math.min(1.0F, Math.max(0.0F, (float)(now2 - this.began - this.delay) / this.length));
                float e = WheelScreen.bendPath(this.bendPath, p);
                this.x = this.offFromX + (this.toX - this.offFromX) * e;
                this.y = this.offFromY + (this.toY - this.offFromY) * e;
                this.m = this.offFromM + (this.toM - this.offFromM) * e;
                float q = this.toO > this.offFromO ? Math.min(1.0F, p * 1.7F) : p;
                this.o = this.offFromO + (this.toO - this.offFromO) * q;
                if (p >= 1.0F) {
                    this.bendPath = -1;
                    return false;
                } else {
                    return true;
                }
            }
        }
    }
}
