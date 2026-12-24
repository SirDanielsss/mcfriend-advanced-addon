/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.skills;

import net.donila.friend.talk.Language;
import net.donila.friend.platform.ClientOnly;


import net.minecraft.text.LiteralText;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.client.skills.Branches;
import net.donila.friend.client.skills.FightScreen;
import net.donila.friend.client.skills.SkillSounds;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.skills.BoryaSkills;
import net.donila.friend.skills.BuildingProgress;
import net.donila.friend.skills.HomeSkillNetwork;
import net.donila.friend.skills.BranchPoints;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.util.Window;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.Vec3f;

@ClientOnly
public class BranchScreen
extends Screen {
    private static final int WIDTH = 370;
    private static final int HEIGHT = 244;
    private static final int FRAME_BOX = 9;
    private static final int HAT = 40;
    private static final int STAKE = 70;
    private static final int STEP2 = 46;
    private static final int MAP_SH = 374;
    private static final int MAP_IN = 253;
    private static final Identifier CRIT = new Identifier((String)"textures/particle/critical_hit.png");
    private static final Identifier SWING = new Identifier((String)"textures/particle/sweep_3.png");
    private static final Identifier EXPERIENCE_BACKGROUND = DrawableHelper.GUI_ICONS_TEXTURE;
    private static final Identifier EXPERIENCE = DrawableHelper.GUI_ICONS_TEXTURE;
    private final SkillsScreen parent;
    private boolean back;
    private final Branches.Branch branch;
    private static final int DEPARTURE = 160;
    private static final int RETURN = 120;
    private static final int HINT_TEXT_MS = 160;
    private static final float GROWTH_ICON = 0.12f;
    private final Map<String, Move> move2 = new HashMap<String, Move>();
    private Branches.Node under;
    private long hintTextWith;

    public BranchScreen(SkillsScreen parent, Branches.Branch branch) {
        super((Text)new LiteralText((String)branch.name()));
        this.parent = parent;
        this.branch = branch;
    }

    public void resize(MinecraftClient client, int width, int height) {
        this.parent.resize(client, width, height);
        super.resize(client, width, height);
    }

    public void onClose() {
        this.back = true;
        this.client.openScreen(this.parent);
    }

    public void removed() {
        if (!this.back) {
            this.parent.release2();
        }
    }

    public boolean isPauseScreen() {
        return false;
    }

    private Branches.Kind kind(Branches.Node n) {
        if (BoryaSkills.homeSkillIndex(n.id()) >= 0) {
            return HomeSkillNetwork.learned(n.id()) ? Branches.Kind.EXISTS : Branches.Kind.MAY;
        }
        if (n.kind() == Branches.Kind.EMPTY) {
            return Branches.Kind.EMPTY;
        }
        return OpenSkills.opens(this.branch.id(), n.id()) ? Branches.Kind.EXISTS : Branches.Kind.MAY;
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && this.under != null && this.kind(this.under) == Branches.Kind.MAY && this.may(this.under)) {
            boolean take = BoryaSkills.homeSkillIndex(this.under.id()) >= 0 ? HomeSkillNetwork.buy(this.under.id())
                : BranchPoints.own2(this.branch.id())
                ? BranchPoints.take2(this.branch.id(), this.under.id(), this.ancestor(this.under))
                : BoryaProgress.take2(this.under.id());
            if (take) {
                this.client.getSoundManager().play((SoundInstance)PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, (float)1.0f));
                SkillSounds.sound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.22, 1.1);
                SkillSounds.sound(SoundEvents.BLOCK_NOTE_BLOCK_CHIME, 0.5, 1.0);
            } else {
                SkillSounds.sound((SoundEvent)SoundEvents.BLOCK_NOTE_BLOCK_BASS, 0.35, 0.7);
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private static int ch(Branches.Node n) {
        return 10 + n.st() * 70 - 35;
    }

    private static int tsu(Branches.Node n) {
        return 72 + n.row() * 46;
    }

    private float scale() {
        Window window = this.client.getWindow();
        return (float)((double)FightScreen.pixelsOnPrepPoint(window, 370, 244) / window.getScaleFactor());
    }

    private Move move2(Branches.Node n) {
        return this.move2.computeIfAbsent(n.id(), id -> new Move());
    }

    private static double withFlight(double t) {
        double c1 = 1.70158;
        double c3 = c1 + 1.0;
        return 1.0 + c3 * Math.pow(t - 1.0, 3.0) + c1 * Math.pow(t - 1.0, 2.0);
    }

    private static double smooth(double t) {
        return t * t * (3.0 - 2.0 * t);
    }

    private static int growth(double v) {
        return v > 0.66 ? 2 : (v > 0.2 ? 1 : 0);
    }

    private void pointAt(Branches.Node above, long now) {
        for (Branches.Node n : this.branch.node()) {
            Move x = this.move2(n);
            int goals2 = n == above ? 1 : 0;
            if (x.goals2 == goals2) continue;
            x.goals2 = goals2;
            x.offFrom = x.v;
            x.t0 = now;
            x.go2 = true;
        }
    }

    private void step2(long now) {
        for (Move x : this.move2.values()) {
            if (!x.go2) continue;
            double t = Math.min(1.0, (double)(now - x.t0) / (double)(x.goals2 == 1 ? 160 : 120));
            x.v = x.goals2 == 1 ? x.offFrom + (1.0 - x.offFrom) * BranchScreen.withFlight(t) : x.offFrom * (1.0 - BranchScreen.smooth(t));
            x.go2 = t < 1.0;
        }
    }

    private Branches.Node found(double x, double y) {
        if (this.under != null && Math.hypot(x + 0.5 - (double)BranchScreen.ch(this.under), y + 0.5 - (double)BranchScreen.tsu(this.under)) <= 19.0) {
            return this.under;
        }
        for (Branches.Node n : this.branch.node()) {
            if (!(Math.hypot(x + 0.5 - (double)BranchScreen.ch(n), y + 0.5 - (double)BranchScreen.tsu(n)) <= 16.0)) continue;
            return n;
        }
        return null;
    }

    public void render(MatrixStack context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        long now = Util.getMeasuringTimeMs();
        float k = this.scale();
        Window window = this.client.getWindow();
        double gs = window.getScaleFactor();
        double p = (double)k * gs;
        float x0 = (float)(Math.floor(((double)window.getFramebufferWidth() - 370.0 * p) / 2.0) / gs);
        float y0 = (float)(Math.floor(((double)window.getFramebufferHeight() - 244.0 * p) / 2.0 + 3.0 * p) / gs);
        Branches.Node above = this.found(((float)mouseX - x0) / k, ((float)mouseY - y0) / k);
        if (above != this.under) {
            this.under = above;
            this.pointAt(above, now);
            if (above != null) {
                SkillSounds.sound((SoundEvent)SoundEvents.BLOCK_NOTE_BLOCK_HAT, 0.15, 1.6 * ((double)SkillSounds.scatter() * 0.05 + 1.0));
                this.hintTextWith = now;
            }
        }
        this.step2(now);
        MatrixStack pose = context;
        pose.push();
        pose.translate(x0, y0, 0.0f);
        pose.scale(k, k, 1.0f);
        RenderSystem.enableBlend();
        RenderSystem.enableTexture();
        SkillPanel.window(context);
        SkillPanel.plaque(context, SkillPanel.PLAQUE_X, SkillPanel.PLAQUE_Y, 1.0f);
        drawCenteredText(
            context, this.textRenderer, this.branch.name(), SkillPanel.PLAQUE_X + SkillPanel.PLAQUE_W / 2, SkillPanel.PLAQUE_Y + 9, 0xFFFFFF
        );
        this.linkN(context);
        for (Branches.Node n : this.branch.node()) {
            this.mug(context, n, BranchScreen.growth(this.move2((Branches.Node)n).v));
        }
        ArrayList<Branches.Node> alongOrder = new ArrayList<Branches.Node>(this.branch.node());
        alongOrder.sort((a, b) -> Double.compare(this.move2((Branches.Node)a).v, this.move2((Branches.Node)b).v));
        for (Branches.Node n : alongOrder) {
            this.icon(context, n, this.move2((Branches.Node)n).v);
        }
        this.experience(context);
        if (this.under != null) {
            this.hintText(context, this.under, now, ((float)this.width - x0) / k);
        }
        pose.pop();
        super.render(context, mouseX, mouseY, delta);
    }

    private void linkN(MatrixStack g) {
        for (int r = 0; r < 4; ++r) {
            if (this.branch.withoutLinkN().contains(r)) continue;
            Branches.Node item = null;
            for (int st = 1; st <= 5; ++st) {
                Branches.Node n = this.node(r, st);
                if (n == null || BoryaSkills.BUILD_UNLOCK.equals(n.id())) continue;
                if (item != null) {
                    int x1 = BranchScreen.ch(item);
                    int x2 = BranchScreen.ch(n);
                    int y = BranchScreen.tsu(n);
                    boolean on = this.kind(item) == Branches.Kind.EXISTS && this.kind(n) == Branches.Kind.EXISTS;
                    fill(g, x1 - 1, y - 1, x2 + 2, y + 2, -956301312);
                    fill(g, x1, y, x2 + 1, y + 1, on ? -1 : -8224120);
                }
                item = n;
            }
        }
    }

    private Branches.Node node(int row, int st) {
        for (Branches.Node n : this.branch.node()) {
            if (n.row() != row || n.st() != st) continue;
            return n;
        }
        return null;
    }

    private void mug(MatrixStack g, Branches.Node n, int growth) {
        int cx = BranchScreen.ch(n);
        int cy = BranchScreen.tsu(n);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        SkillArt.sprite(g, McFriend.id("skills/branch_shadow"), cx - 26, cy - 24, 52, 52);
        Branches.Kind in = this.kind(n);
        if (in == Branches.Kind.EMPTY) {
            SkillArt.sprite(g, McFriend.id("skills/branch_empty_" + growth), cx - 24, cy - 24, 48, 48);
        } else {
            SkillArt.sprite(g, SkillPanel.ring(n.st(), growth, in == Branches.Kind.EXISTS), cx - 24, cy - 24, 48, 48);
        }
    }

    private void icon(MatrixStack g, Branches.Node n, double f) {
        boolean fan;
        if (n.kind() == Branches.Kind.EMPTY) {
            drawStringWithShadow(g, this.textRenderer, "?", BranchScreen.ch(n) - 2, BranchScreen.tsu(n) - 4, 0x9A9A9A);
            return;
        }
        float cx = (float)BranchScreen.ch(n) + n.sx();
        float cy = (float)BranchScreen.tsu(n) + n.sy() - (float)Math.max(0.0, f);
        float toward = 1.0f + 0.12f * (float)f;
        float kt = 1.0f + 0.04f * (float)f;
        float shift = 2.0f + (float)Math.max(0.0, f);
        float al = (float)Math.min(1.0, Math.max(0.0, f * 4.0));
        float shadow = 0.6f - 0.1f * (float)Math.max(0.0, f);
        float tone = this.kind(n) == Branches.Kind.EXISTS ? 1.0f : 0.45f;
        boolean bl = fan = !n.fan().isEmpty() && f > 0.001;
        if (fan) {
            for (Branches.Fan in : n.fan()) {
                this.object(g, in.what(), cx + shift, cy + shift, kt, in.corner2() * (float)f, n.handX(), n.handY(), 0.0f, 0.0f, 0.0f, 0.0f, al * shadow);
            }
        }
        this.object(g, n.icon(), cx + shift, cy + shift, kt, 0.0f, n.handX(), n.handY(), 1.0f, 0.0f, 0.0f, 0.0f, shadow);
        if (fan) {
            for (Branches.Fan in : n.fan()) {
                this.object(g, in.what(), cx, cy, toward, in.corner2() * (float)f, n.handX(), n.handY(), 2.0f, tone, tone, tone, al);
            }
        }
        if (n.sign() == Branches.Sign.SWING) {
            this.alongTop(g, SWING, cx, cy, toward, 0, 0, 16, 32, 3.0f, 0.75f);
        }
        this.object(g, n.icon(), cx, cy, toward, 0.0f, n.handX(), n.handY(), 4.0f, tone, tone, tone, 1.0f);
        if (n.sign() == Branches.Sign.CRIT) {
            this.alongTop(g, CRIT, cx, cy, toward, 8, 0, 8, 8, 400.0f, 1.0f);
        }
    }

    private void object(MatrixStack g, ItemStack s, float x, float y, float scale, float corner2, float px, float py, float z, float r, float gg, float b, float a) {
        MatrixStack pose = g;
        pose.push();
        pose.translate(x + px * scale, y + py * scale, z);
        if (corner2 != 0.0f) {
            pose.multiply(Vec3f.POSITIVE_Z.getDegreesQuaternion(corner2));
        }
        pose.translate(-16.0f * scale - px * scale, -16.0f * scale - py * scale, 0.0f);
        pose.scale(2.0f * scale, 2.0f * scale, 1.0f);
        RenderSystem.color4f((float)r, (float)gg, (float)b, (float)a);
        RenderSystem.pushMatrix();
        RenderSystem.multMatrix(pose.peek().getModel());
        this.itemRenderer.renderGuiItemIcon(s, 0, 0);
        this.itemRenderer.renderGuiItemOverlay(this.textRenderer, s, 0, 0, null);
        RenderSystem.popMatrix();
        RenderSystem.color4f((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        pose.pop();
    }

    private void alongTop(MatrixStack g, Identifier tex, float x, float y, float scale, int u, int v, int size, int texture2, float z, float a) {
        MatrixStack pose = g;
        pose.push();
        pose.translate(x - 16.0f * scale, y - 16.0f * scale, z);
        pose.scale(2.0f * scale, 2.0f * scale, 1.0f);
        RenderSystem.enableBlend();
        RenderSystem.enableTexture();
        this.client.getTextureManager().bindTexture(tex);
        RenderSystem.color4f((float)1.0f, (float)1.0f, (float)1.0f, (float)a);
        DrawableHelper.drawTexture(g, u, v, size, size, 0.0f, 0.0f, texture2, texture2, texture2, texture2);
        RenderSystem.color4f((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        pose.pop();
    }

    private void experience(MatrixStack g) {
        int ox = 185;
        int oy = 40;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableTexture();
        this.client.getTextureManager().bindTexture(EXPERIENCE_BACKGROUND);
        this.drawTexture(g, ox - 91, oy, 0, 64, 182, 5);
        boolean own2 = BranchPoints.own2(this.branch.id());
        boolean building = this.branch == Branches.BUILDING;
        int earned = building ? HomeSkillNetwork.buildingEarned() : own2 ? BranchPoints.earned(this.branch.id()) : BoryaProgress.earned();
        float share2 = building ? earned / (float)BuildingProgress.MAX_POINTS : own2 ? (float)earned / 5.0f : BoryaProgress.share2();
        int pW = (int)Math.floor(182.0f * share2);
        if (pW > 0) {
            DrawableHelper.drawTexture(g, ox - 91, oy, 0, 0.0f, 69.0f, pW, 5, 256, 256);
        }
        int points = building ? HomeSkillNetwork.buildingPoints() : own2 ? BranchPoints.points(this.branch.id()) : HomeSkillNetwork.points(BoryaProgress.points());
        if (points > 0) {
            String so = Language.tr("Очки: ") + points;
            drawStringWithShadow(g, this.textRenderer, so, 353 - this.textRenderer.getWidth(so), oy - 2, 8453920);
        }
        String lvl = String.valueOf(earned);
        int ux = ox - this.textRenderer.getWidth(lvl) / 2 + 1;
        int uy = oy - 9;
        this.textRenderer.draw(g,  lvl, ux + 1, uy, 0);
        this.textRenderer.draw(g,  lvl, ux - 1, uy, 0);
        this.textRenderer.draw(g,  lvl, ux, uy + 1, 0);
        this.textRenderer.draw(g,  lvl, ux, uy - 1, 0);
        this.textRenderer.draw(g,  lvl, ux, uy, 8453920);
    }

    private String previous(Branches.Node n) {
        Branches.Node item = this.node(n.row(), n.st() - 1);
        return item == null ? "" : item.name().toLowerCase(Locale.ROOT);
    }

    private String ancestor(Branches.Node n) {
        if (this.alreadyFar(n)) {
            return null;
        }
        Branches.Node item = this.node(n.row(), n.st() - 1);
        return item == null ? null : item.id();
    }

    private boolean alreadyFar(Branches.Node n) {
        for (Branches.Node m : this.branch.node()) {
            if (m.row() == n.row() && m.st() > n.st() && OpenSkills.opens(this.branch.id(), m.id())) {
                return true;
            }
        }
        return false;
    }

    private boolean may(Branches.Node n) {
        if (BoryaSkills.homeSkillIndex(n.id()) >= 0) return HomeSkillNetwork.reachable(n.id());
        if (BranchPoints.own2(this.branch.id())) {
            return BranchPoints.reachable(this.branch.id(), n.id(), this.ancestor(n));
        }
        return BoryaProgress.reachable(n.id());
    }

    private List<String> againCarry(String text, int maxSh) {
        ArrayList<String> result = new ArrayList<String>();
        if (text == null || text.isEmpty()) {
            return result;
        }
        StringBuilder lines = new StringBuilder();
        for (String word2 : text.split(" ")) {
            String trial = lines.length() == 0 ? word2 : lines.toString() + " " + word2;
            if (lines.length() > 0 && this.textRenderer.getWidth(trial) > maxSh) {
                result.add(lines.toString());
                lines = new StringBuilder(word2);
            } else {
                lines = new StringBuilder(trial);
            }
        }
        if (lines.length() > 0) {
            result.add(lines.toString());
        }
        return result;
    }

    private List<FightScreen.TextRow> lines2(Branches.Node n) {
        FightScreen.TextRow how;
        if (n.kind() == Branches.Kind.EMPTY) {
            return List.of(new FightScreen.TextRow(Language.tr(this.branch.row().get(n.row())) + Language.tr(" — ступень ") + n.st(), 0xFFFFFF), new FightScreen.TextRow("Что здесь будет — решим.", 0xAAAAAA));
        }
        if (this.kind(n) == Branches.Kind.EXISTS) {
            how = new FightScreen.TextRow("Взято", 0x55FF55);
        } else if (!this.may(n)) {
            how = new FightScreen.TextRow(Language.tr("Сначала: ") + this.previous(n), 0x8A8A8A);
        } else {
            boolean building = this.branch == Branches.BUILDING;
            int points = building ? HomeSkillNetwork.buildingPoints() : BranchPoints.own2(this.branch.id()) ? BranchPoints.points(this.branch.id()) : HomeSkillNetwork.points(BoryaProgress.points());
            if (points <= 0 && (building || BranchPoints.own2(this.branch.id()))) {
                String than = building ? Language.tr("дай Боре закончить ремонт") : OpenSkills.GARDEN.equals(this.branch.id())
                    ? Language.tr("поработай на грядках")
                    : (OpenSkills.HERD.equals(this.branch.id()) ? Language.tr("покорми зверей") : Language.tr("заработай его делом ветки"));
                how = new FightScreen.TextRow(Language.tr("Нужно очко — ") + than, 0xFFAA00);
            } else {
                how = new FightScreen.TextRow("Можно взять — нужно очко", 0xFFAA00);
                how.tail = Language.tr(FightScreen.EASTER_EGG);
                how.tail2 = Language.tr(FightScreen.EASTER_EGG_2);
            }
        }
        ArrayList<FightScreen.TextRow> line = new ArrayList<FightScreen.TextRow>();
        line.add(new FightScreen.TextRow(n.name(), 0xFFFFFF));
        for (String piece3 : this.againCarry(n.what(), 220)) {
            line.add(new FightScreen.TextRow(piece3, 0xAAAAAA));
        }
        if ("borya".equals(this.branch.id())) {
            for (String piece3 : this.againCarry(Language.tr("Ряды независимы — любой можно начинать первым."), 220)) {
                line.add(new FightScreen.TextRow(piece3, 0x7A7A7A));
            }
        }
        if (Branches.BUGGED2.contains(n.id())) {
            line.add(new FightScreen.TextRow("Пока очень забаговано", 0xFF5555));
        }
        if (!n.place3()) {
            line.add(new FightScreen.TextRow("Место в древе — не решено", 0x8A8A8A));
        }
        line.add(how);
        return line;
    }

    private void hintText(MatrixStack g, Branches.Node n, long now, float right) {
        List<FightScreen.TextRow> lines2 = this.lines2(n);
        double τ = (double)(now - this.hintTextWith) - 6000.0;
        for (FightScreen.TextRow lines : lines2) {
            if (lines.tail == null) continue;
            lines.width = FightScreen.heldDown(τ / 300.0, 0.0, 1.0);
            lines.tailA = BranchScreen.smooth(FightScreen.heldDown((τ - 300.0) / 2500.0, 0.0, 1.0));
            double τ2 = τ - 7800.0;
            lines.wider2 = FightScreen.heldDown(τ2 / 300.0, 0.0, 1.0);
            lines.tail2A = BranchScreen.smooth(FightScreen.heldDown((τ2 - 300.0) / 2500.0, 0.0, 1.0));
        }
        int w = 0;
        for (FightScreen.TextRow s : lines2) {
            w = Math.max(w, this.width(s));
        }
        int n2 = lines2.size() == 1 ? 8 : lines2.size() * 10;
        int cx = BranchScreen.ch(n);
        int cy = BranchScreen.tsu(n);
        int ay = cy - 12;
        boolean RIGHT = (float)(cx + 12 + w + 8) <= right;
        int ox = RIGHT ? cx + 12 : cx - 12;
        int x = RIGHT ? ox + 4 : ox - w - 4;
        int y = ay - n2 - 4;
        double p = Math.min(1.0, (double)(now - this.hintTextWith) / 160.0);
        double m = Math.max(0.0, BranchScreen.withFlight(p));
        if (m < 0.01) {
            return;
        }
        MatrixStack pose = g;
        pose.push();
        pose.translate((float)ox, (float)ay, 400.0f);
        pose.scale((float)m, (float)m, 1.0f);
        pose.translate((float)(-ox), (float)(-ay), 0.0f);
        FightScreen.backgroundHintText(g, x, y, w, n2);
        int yy = y;
        for (int i = 0; i < lines2.size(); ++i) {
            FightScreen.TextRow s = lines2.get(i);
            int c = 0xFF000000 | s.c;
            drawStringWithShadow(g, this.textRenderer, s.t, x, yy, c);
            if (s.tail != null) {
                this.text(g, s.tail, x + this.textRenderer.getWidth(s.t) + 4, yy, FightScreen.withAlpha(c, s.tailA));
            }
            if (s.tail2 != null && s.tail2A > 0.0) {
                int x2 = x + this.textRenderer.getWidth(s.t) + 4 + this.textRenderer.getWidth(s.tail);
                this.text(g, s.tail2, x2, yy, FightScreen.withAlpha(c, s.tail2A));
                RenderSystem.color4f((float)1.0f, (float)1.0f, (float)1.0f, (float)((float)s.tail2A));
                FightScreen.picture2(g, FightScreen.TROLL, x2 + this.textRenderer.getWidth(s.tail2) + 4, (double)(yy + 4) - 6.0, FightScreen.PICTURE_SH, 12.0, 0, 0, 68, 64, 68, 64);
                RenderSystem.color4f((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            }
            yy += 10 + (i == 0 ? 2 : 0);
        }
        pose.pop();
    }

    private int width(FightScreen.TextRow s) {
        int w = this.textRenderer.getWidth(s.t);
        if (s.tail != null && s.width > 0.0) {
            w += (int)Math.round((double)(4 + this.textRenderer.getWidth(s.tail)) * s.width);
        }
        if (s.tail2 != null && s.wider2 > 0.0) {
            w += (int)Math.round((double)(this.textRenderer.getWidth(s.tail2) + 4 + FightScreen.PICTURE_SH) * s.wider2);
        }
        return w;
    }

    private void text(MatrixStack g, String s, int x, int y, int argb) {
        if (argb >>> 24 >= 4) {
            drawStringWithShadow(g, this.textRenderer, s, x, y, argb);
        }
    }

    @ClientOnly
    private static final class Move {
        int goals2;
        double offFrom;
        double v;
        long t0 = -1L;
        boolean go2;

        private Move() {
        }
    }
}

