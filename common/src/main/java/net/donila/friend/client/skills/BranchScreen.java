package net.donila.friend.client.skills;

import net.donila.friend.talk.Language;
import net.donila.friend.platform.ClientOnly;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.module.recovery.RecoveryNetwork;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.skills.HomeSkillNetwork;
import net.donila.friend.skills.BoryaSkills;
import net.donila.friend.skills.BuildingProgress;
import net.donila.friend.skills.BranchPoints;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.opengl.GL11;

@ClientOnly
public class BranchScreen extends Screen {
    private static final int WIDTH = 370;
    private static final int HEIGHT = 244;
    private static final int FRAME_BOX = 9;
    private static final int HAT = 40;
    private static final int STAKE = 70;
    private static final int STEP2 = 46;
    private static final int MAP_SH = 374;
    private static final int MAP_IN = 253;
    private static final ResourceLocation CRIT = ResourceLocation.withDefaultNamespace("textures/particle/critical_hit.png");
    private static final ResourceLocation SWING = ResourceLocation.withDefaultNamespace("textures/particle/sweep_3.png");
    private static final ResourceLocation EXPERIENCE_BACKGROUND = ResourceLocation.withDefaultNamespace("hud/experience_bar_background");
    private static final ResourceLocation EXPERIENCE = ResourceLocation.withDefaultNamespace("hud/experience_bar_progress");
    private final SkillsScreen parent;
    private boolean back;
    private final Branches.Branch branch;
    private static final int DEPARTURE = 160;
    private static final int RETURN = 120;
    private static final int HINT_TEXT_MS = 160;
    private static final float GROWTH_ICON = 0.12F;
    private final Map<String, BranchScreen.Move> move2 = new HashMap<>();
    private Branches.Node under;
    private long hintTextWith;
    private float frameX;
    private float frameY;
    private float frameScale;

    public BranchScreen(SkillsScreen parent, Branches.Branch branch) {
        super(Component.literal(branch.name()));
        this.parent = parent;
        this.branch = branch;
    }

    public void resize(Minecraft client, int width, int height) {
        this.parent.resize(client, width, height);
        super.resize(client, width, height);
    }

    @Override
    protected void init() {
        Window window = this.minecraft.getWindow();
        int pixels = FightScreen.pixelsOnPrepPoint(window, WIDTH, HEIGHT);
        double guiScale = window.getGuiScale();
        this.frameScale = (float)(pixels / guiScale);
        this.frameX = (float)(Math.floor((window.getWidth() - WIDTH * pixels) / 2.0) / guiScale);
        this.frameY = (float)(Math.floor((window.getHeight() - HEIGHT * pixels) / 2.0 + 3.0 * pixels) / guiScale);

        if (this.branch == Branches.BORYA) {
            addBranchButton("mcfriend.build.branch", this::openBuilding, true);
            if (HomeSkillNetwork.taczAvailable()) {
                addBranchButton("mcfriend.tacz.branch", () -> {
                    this.back = true;
                    this.minecraft.setScreen(new BranchScreen(this.parent, Branches.TACZ));
                }, false);
            }
        }
    }

    private void addBranchButton(String key, Runnable action, boolean right) {
        Component label = Component.translatable(key);
        int width = Math.max(this.font.width(label) + 10, Math.round(120 * this.frameScale));
        int height = Math.max(14, Math.round(20 * this.frameScale));
        int x = right ? Math.round(this.frameX + (WIDTH - 16) * this.frameScale) - width
            : Math.round(this.frameX + 16 * this.frameScale);
        int y = Math.round(this.frameY + 13 * this.frameScale);
        this.addRenderableWidget(Button.builder(label, button -> action.run()).bounds(x, y, width, height).build());
    }

    private void openBuilding() {
        this.back = true;
        this.minecraft.setScreen(new BranchScreen(this.parent, Branches.BUILDING));
    }

    public void onClose() {
        this.back = true;
        this.minecraft.setScreen(this.branch == Branches.TACZ ? new BranchScreen(this.parent, Branches.BORYA) : this.parent);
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
        } else {
            boolean learned = this.recovery(n) ? RecoveryNetwork.learned(n.id()) : OpenSkills.opens(this.branch.id(), n.id());
            return learned ? Branches.Kind.EXISTS : Branches.Kind.MAY;
        }
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && this.under != null && this.kind(this.under) == Branches.Kind.MAY && this.may(this.under)) {
            boolean take = BoryaSkills.homeSkillIndex(this.under.id()) >= 0 ? HomeSkillNetwork.buy(this.under.id())
                : this.recovery(this.under) ? RecoveryNetwork.buy(this.under.id()) : BranchPoints.own2(this.branch.id())
                ? BranchPoints.take2(this.branch.id(), this.under.id(), this.ancestor(this.under))
                : BoryaProgress.take2(this.under.id());
            if (take) {
                this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                SkillSounds.sound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.22, 1.1);
                SkillSounds.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.5, 1.0);
            } else {
                SkillSounds.sound((SoundEvent)SoundEvents.NOTE_BLOCK_BASS.value(), 0.35, 0.7);
            }

            return true;
        } else {
            return super.mouseClicked(mouseX, mouseY, button);
        }
    }

    private static int ch(Branches.Node n) {
        return 10 + n.st() * 70 - 35;
    }

    private static int tsu(Branches.Node n) {
        return 72 + n.row() * 46;
    }

    private BranchScreen.Move move2(Branches.Node n) {
        return this.move2.computeIfAbsent(n.id(), id -> new BranchScreen.Move());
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
            BranchScreen.Move x = this.move2(n);
            int goals2 = n == above ? 1 : 0;
            if (x.goals2 != goals2) {
                x.goals2 = goals2;
                x.offFrom = x.v;
                x.t0 = now;
                x.go2 = true;
            }
        }
    }

    private void step2(long now) {
        for (BranchScreen.Move x : this.move2.values()) {
            if (x.go2) {
                double t = Math.min(1.0, (double)(now - x.t0) / (x.goals2 == 1 ? 160 : 120));
                x.v = x.goals2 == 1 ? x.offFrom + (1.0 - x.offFrom) * withFlight(t) : x.offFrom * (1.0 - smooth(t));
                x.go2 = t < 1.0;
            }
        }
    }

    private Branches.Node found(double x, double y) {
        if (this.under != null && this.shown(this.under) && Math.hypot(x + 0.5 - ch(this.under), y + 0.5 - tsu(this.under)) <= 19.0) {
            return this.under;
        }

        for (Branches.Node n : this.branch.node()) {
            if (this.shown(n) && Math.hypot(x + 0.5 - ch(n), y + 0.5 - tsu(n)) <= 16.0) {
                return n;
            }
        }

        return null;
    }

    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        this.backdrop(context, delta);
        long now = Util.getMillis();
        float k = this.frameScale;
        float x0 = this.frameX;
        float y0 = this.frameY;
        Branches.Node above = this.found((mouseX - x0) / k, (mouseY - y0) / k);
        if (above != this.under) {
            this.under = above;
            this.pointAt(above, now);
            if (above != null) {
                SkillSounds.sound((SoundEvent)SoundEvents.NOTE_BLOCK_HAT.value(), 0.15, 1.6 * (SkillSounds.scatter() * 0.05 + 1.0));
                this.hintTextWith = now;
            }
        }

        this.step2(now);
        PoseStack pose = context.pose();
        pose.pushPose();
        pose.translate(x0, y0, 0.0F);
        pose.scale(k, k, 1.0F);
        RenderSystem.enableBlend();
        SkillPanel.window(context);
        SkillPanel.plaque(context, SkillPanel.PLAQUE_X, SkillPanel.PLAQUE_Y, 1.0F);
        context.drawCenteredString(
            this.font, this.branch.name(), SkillPanel.PLAQUE_X + SkillPanel.PLAQUE_W / 2, SkillPanel.PLAQUE_Y + 9, 0xFFFFFFFF
        );
        this.linkN(context);

        for (Branches.Node n : this.branch.node()) {
            if (this.shown(n)) {
                this.mug(context, n, growth(this.move2(n).v));
            }
        }

        List<Branches.Node> alongOrder = new ArrayList<>();
        for (Branches.Node n : this.branch.node()) {
            if (this.shown(n)) {
                alongOrder.add(n);
            }
        }
        alongOrder.sort((a, b) -> Double.compare(this.move2(a).v, this.move2(b).v));

        for (Branches.Node n : alongOrder) {
            this.icon(context, n, this.move2(n).v);
        }

        this.experience(context);
        if (this.under != null) {
            this.hintText(context, this.under, now, (this.width - x0) / k);
        }

        pose.popPose();
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void renderBackground(GuiGraphics context, int mouseX, int mouseY, float delta) {
        // The tree is drawn and dimmed in backdrop without the vanilla menu effect.
    }

    private void backdrop(GuiGraphics g, float partialTick) {
        if (this.parent != null) {
            this.parent.render(g, -10000, -10000, partialTick);
        }
        g.flush();
        RenderSystem.depthMask(true);
        RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
        SkillPanel.backdrop(g, this.width, this.height);
    }

    private void linkN(GuiGraphics g) {
        for (int r = 0; r < 4; r++) {
            if (!this.branch.withoutLinkN().contains(r)) {
                Branches.Node item = null;

                for (int st = 1; st <= 5; st++) {
                    Branches.Node n = this.node(r, st);
                    if (n != null && this.shown(n) && !BoryaSkills.BUILD_UNLOCK.equals(n.id())) {
                        if (item != null) {
                            int x1 = ch(item);
                            int x2 = ch(n);
                            int y = tsu(n);
                            boolean on = this.kind(item) == Branches.Kind.EXISTS && this.kind(n) == Branches.Kind.EXISTS;
                            g.fill(x1 - 1, y - 1, x2 + 2, y + 2, -956301312);
                            g.fill(x1, y, x2 + 1, y + 1, on ? -1 : -8224120);
                        }

                        item = n;
                    }
                }
            }
        }
    }

    private Branches.Node node(int row, int st) {
        for (Branches.Node n : this.branch.node()) {
            if (n.row() == row && n.st() == st) {
                return n;
            }
        }

        return null;
    }

    private void mug(GuiGraphics g, Branches.Node n, int growth) {
        int cx = ch(n);
        int cy = tsu(n);
        g.flush();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.blitSprite(McFriend.id("skills/branch_shadow"), cx - 26, cy - 24, 52, 52);
        Branches.Kind in = this.kind(n);
        if (in == Branches.Kind.EMPTY) {
            g.blitSprite(McFriend.id("skills/branch_empty_" + growth), cx - 24, cy - 24, 48, 48);
        } else {
            g.blitSprite(SkillPanel.ring(n.st(), growth, in == Branches.Kind.EXISTS), cx - 24, cy - 24, 48, 48);
        }
    }

    private void icon(GuiGraphics g, Branches.Node n, double f) {
        if (n.kind() == Branches.Kind.EMPTY) {
            g.drawString(this.font, "?", ch(n) - 2, tsu(n) - 4, 10132122, true);
        } else {
            float cx = ch(n) + n.sx();
            float cy = tsu(n) + n.sy() - (float)Math.max(0.0, f);
            float toward = 1.0F + 0.12F * (float)f;
            float kt = 1.0F + 0.04F * (float)f;
            float shift = 2.0F + (float)Math.max(0.0, f);
            float al = (float)Math.min(1.0, Math.max(0.0, f * 4.0));
            float shadow = 0.6F - 0.1F * (float)Math.max(0.0, f);
            float tone = this.kind(n) == Branches.Kind.EXISTS ? 1.0F : 0.45F;
            boolean fan = !n.fan().isEmpty() && f > 0.001;
            if (fan) {
                for (Branches.Fan in : n.fan()) {
                    this.object(g, in.what(), cx + shift, cy + shift, kt, in.corner2() * (float)f, n.handX(), n.handY(), 0.0F, 0.0F, 0.0F, 0.0F, al * shadow);
                }
            }

            this.object(g, n.icon(), cx + shift, cy + shift, kt, 0.0F, n.handX(), n.handY(), 1.0F, 0.0F, 0.0F, 0.0F, shadow);
            if (fan) {
                for (Branches.Fan in : n.fan()) {
                    this.object(g, in.what(), cx, cy, toward, in.corner2() * (float)f, n.handX(), n.handY(), 2.0F, tone, tone, tone, al);
                }
            }

            if (n.sign() == Branches.Sign.SWING) {
                this.alongTop(g, SWING, cx, cy, toward, 0, 0, 16, 32, 3.0F, 0.75F);
            }

            this.object(g, n.icon(), cx, cy, toward, 0.0F, n.handX(), n.handY(), 4.0F, tone, tone, tone, 1.0F);
            if (n.sign() == Branches.Sign.CRIT) {
                this.alongTop(g, CRIT, cx, cy, toward, 8, 0, 8, 8, 400.0F, 1.0F);
            }
        }
    }

    private void object(GuiGraphics g, ItemStack s, float x, float y, float scale, float corner2, float px, float py, float z, float r, float gg, float b, float a) {
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(x + px * scale, y + py * scale, z);
        if (corner2 != 0.0F) {
            pose.mulPose(Axis.ZP.rotationDegrees(corner2));
        }

        pose.translate(-16.0F * scale - px * scale, -16.0F * scale - py * scale, 0.0F);
        pose.scale(2.0F * scale, 2.0F * scale, 1.0F);
        RenderSystem.setShaderColor(r, gg, b, a);
        g.renderItem(s, 0, 0);
        g.flush();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        pose.popPose();
    }

    private void alongTop(GuiGraphics g, ResourceLocation tex, float x, float y, float scale, int u, int v, int size, int texture2, float z, float a) {
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(x - 16.0F * scale, y - 16.0F * scale, z);
        pose.scale(2.0F * scale, 2.0F * scale, 1.0F);
        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, a);
        g.blit(tex, u, v, size, size, 0.0F, 0.0F, texture2, texture2, texture2, texture2);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        pose.popPose();
    }

    private void experience(GuiGraphics g) {
        int ox = 185;
        int oy = 40;
        g.flush();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.blitSprite(EXPERIENCE_BACKGROUND, ox - 91, oy, 182, 5);
        boolean own2 = BranchPoints.own2(this.branch.id());
        boolean building = this.branch == Branches.BUILDING;
        int earned = building ? HomeSkillNetwork.buildingEarned() : own2 ? BranchPoints.earned(this.branch.id()) : BoryaProgress.earned();
        float share2 = building ? earned / (float)BuildingProgress.MAX_POINTS : own2 ? (float)earned / 5.0F : BoryaProgress.share2();
        int pW = (int)Math.floor(182.0F * share2);
        if (pW > 0) {
            g.blitSprite(EXPERIENCE, 182, 5, 0, 0, ox - 91, oy, pW, 5);
        }

        int points = building ? HomeSkillNetwork.buildingPoints() : own2 ? BranchPoints.points(this.branch.id()) : RecoveryNetwork.points(HomeSkillNetwork.points(BoryaProgress.points()));
        if (points > 0) {
            String so = Language.tr("Очки: ") + points;
            g.drawString(this.font, so, 353 - this.font.width(so), oy - 2, 8453920, true);
        }

        String lvl = String.valueOf(earned);
        int ux = ox - this.font.width(lvl) / 2 + 1;
        int uy = oy - 9;
        g.drawString(this.font, lvl, ux + 1, uy, 0, false);
        g.drawString(this.font, lvl, ux - 1, uy, 0, false);
        g.drawString(this.font, lvl, ux, uy + 1, 0, false);
        g.drawString(this.font, lvl, ux, uy - 1, 0, false);
        g.drawString(this.font, lvl, ux, uy, 8453920, false);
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

    private boolean recovery(Branches.Node n) {
        return OpenSkills.BORYA.equals(this.branch.id()) && BoryaSkills.bit(n.id()) != 0;
    }

    /** Без Corpse, GraveStone и PlayerRevive узлы помощи не рисуются. Очки и сохранения не трогаем. */
    private boolean shown(Branches.Node n) {
        return !this.recovery(n) || RecoveryNetwork.modsPresent();
    }

    private boolean may(Branches.Node n) {
        if (BoryaSkills.homeSkillIndex(n.id()) >= 0) return HomeSkillNetwork.reachable(n.id());
        if (this.recovery(n)) return RecoveryNetwork.available(n.id());
        if (BranchPoints.own2(this.branch.id())) {
            return BranchPoints.reachable(this.branch.id(), n.id(), this.ancestor(n));
        }
        return BoryaProgress.reachable(n.id());
    }

    private List<String> againCarry(String text, int maxSh) {
        List<String> result = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return result;
        }
        StringBuilder lines = new StringBuilder();
        for (String word2 : text.split(" ")) {
            String trial = lines.isEmpty() ? word2 : lines + " " + word2;
            if (!lines.isEmpty() && this.font.width(trial) > maxSh) {
                result.add(lines.toString());
                lines = new StringBuilder(word2);
            } else {
                lines = new StringBuilder(trial);
            }
        }
        if (!lines.isEmpty()) {
            result.add(lines.toString());
        }
        return result;
    }

    private List<FightScreen.TextRow> lines2(Branches.Node n) {
        if (n.kind() == Branches.Kind.EMPTY) {
            return List.of(
                new FightScreen.TextRow(Language.tr(this.branch.row().get(n.row())) + Language.tr(" — ступень ") + n.st(), 16777215),
                new FightScreen.TextRow("Что здесь будет — решим.", 11184810)
            );
        }

        FightScreen.TextRow how;
        if (this.recovery(n) && !RecoveryNetwork.available(n.id())) {
            String key = BoryaSkills.FIRST_AID.equals(n.id())
                ? "mcfriend.recovery.unavailable.first_aid" : "mcfriend.recovery.unavailable.return_items";
            how = new FightScreen.TextRow(Component.translatable(key).getString(), 9079434);
        } else if (this.kind(n) == Branches.Kind.EXISTS) {
            how = new FightScreen.TextRow("Взято", 5635925);
        } else if (!this.may(n)) {
            how = new FightScreen.TextRow(Language.tr("Сначала: ") + this.previous(n), 9079434);
        } else {
            boolean building = this.branch == Branches.BUILDING;
            int points = building ? HomeSkillNetwork.buildingPoints() : BranchPoints.own2(this.branch.id()) ? BranchPoints.points(this.branch.id()) : HomeSkillNetwork.points(BoryaProgress.points());
            if (points <= 0 && (building || BranchPoints.own2(this.branch.id()))) {
                String than = Language.tr(switch (this.branch.id()) {
                    case BuildingProgress.BRANCH -> "дай Боре закончить ремонт";
                    case OpenSkills.GARDEN -> "поработай на грядках";
                    case OpenSkills.HERD -> "покорми зверей";
                    default -> "заработай его делом ветки";
                });
                how = new FightScreen.TextRow(Language.tr("Нужно очко — ") + than, 16755200);
            } else {
                how = new FightScreen.TextRow("Можно взять — нужно очко", 16755200);
                how.tail = Language.tr(FightScreen.EASTER_EGG);
                how.tail2 = Language.tr(FightScreen.EASTER_EGG_2);
            }
        }

        List<FightScreen.TextRow> line = new ArrayList<>();
        line.add(new FightScreen.TextRow(n.name(), 16777215));
        for (String piece3 : this.againCarry(n.what(), 220)) {
            line.add(new FightScreen.TextRow(piece3, 11184810));
        }
        if ("borya".equals(this.branch.id())) {
            for (String piece3 : this.againCarry(Language.tr("Ряды независимы — любой можно начинать первым."), 220)) {
                line.add(new FightScreen.TextRow(piece3, 8026746));
            }
        }
        if (Branches.BUGGED2.contains(n.id())) {
            line.add(new FightScreen.TextRow("Пока очень забаговано", 16733525));
        }

        if (!n.place3()) {
            line.add(new FightScreen.TextRow("Место в древе — не решено", 9079434));
        }

        line.add(how);
        return line;
    }

    private void hintText(GuiGraphics g, Branches.Node n, long now, float right) {
        List<FightScreen.TextRow> lines2 = this.lines2(n);
        double τ = now - this.hintTextWith - 6000.0;

        for (FightScreen.TextRow s : lines2) {
            if (s.tail != null) {
                s.width = FightScreen.heldDown(τ / 300.0, 0.0, 1.0);
                s.tailA = smooth(FightScreen.heldDown((τ - 300.0) / 2500.0, 0.0, 1.0));
                double τ2 = τ - 7800.0;
                s.wider2 = FightScreen.heldDown(τ2 / 300.0, 0.0, 1.0);
                s.tail2A = smooth(FightScreen.heldDown((τ2 - 300.0) / 2500.0, 0.0, 1.0));
            }
        }

        int w = 0;

        for (FightScreen.TextRow s : lines2) {
            w = Math.max(w, this.width(s));
        }

        int h = lines2.size() == 1 ? 8 : lines2.size() * 10;
        int cx = ch(n);
        int cy = tsu(n);
        int ay = cy - 12;
        boolean RIGHT = cx + 12 + w + 8 <= right;
        int ox = RIGHT ? cx + 12 : cx - 12;
        int x = RIGHT ? ox + 4 : ox - w - 4;
        int y = ay - h - 4;
        double p = Math.min(1.0, (now - this.hintTextWith) / 160.0);
        double m = Math.max(0.0, withFlight(p));
        if (!(m < 0.01)) {
            PoseStack pose = g.pose();
            pose.pushPose();
            pose.translate(ox, ay, 400.0F);
            pose.scale((float)m, (float)m, 1.0F);
            pose.translate(-ox, -ay, 0.0F);
            TooltipRenderUtil.renderTooltipBackground(g, x, y, w, h, 0);
            int yy = y;

            for (int i = 0; i < lines2.size(); i++) {
                FightScreen.TextRow s = lines2.get(i);
                int c = 0xFF000000 | s.c;
                g.drawString(this.font, s.t, x, yy, c, true);
                if (s.tail != null) {
                    this.text(g, s.tail, x + this.font.width(s.t) + 4, yy, FightScreen.withAlpha(c, s.tailA));
                }

                if (s.tail2 != null && s.tail2A > 0.0) {
                    int x2 = x + this.font.width(s.t) + 4 + this.font.width(s.tail);
                    this.text(g, s.tail2, x2, yy, FightScreen.withAlpha(c, s.tail2A));
                    RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, (float)s.tail2A);
                    FightScreen.picture2(
                        g, FightScreen.TROLL, x2 + this.font.width(s.tail2) + 4, yy + 4 - 6.0, FightScreen.PICTURE_SH, 12.0, 0, 0, 68, 64, 68, 64
                    );
                    RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                }

                yy += 10 + (i == 0 ? 2 : 0);
            }

            pose.popPose();
        }
    }

    private int width(FightScreen.TextRow s) {
        int w = this.font.width(s.t);
        if (s.tail != null && s.width > 0.0) {
            w += (int)Math.round((4 + this.font.width(s.tail)) * s.width);
        }

        if (s.tail2 != null && s.wider2 > 0.0) {
            w += (int)Math.round((this.font.width(s.tail2) + 4 + FightScreen.PICTURE_SH) * s.wider2);
        }

        return w;
    }

    private void text(GuiGraphics g, String s, int x, int y, int argb) {
        if (argb >>> 24 >= 4) {
            g.drawString(this.font, s, x, y, argb, true);
        }
    }

    @ClientOnly
    private static final class Move {
        int goals2;
        double offFrom;
        double v;
        long t0 = -1L;
        boolean go2;
    }
}
