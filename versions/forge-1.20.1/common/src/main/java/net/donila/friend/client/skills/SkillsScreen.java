package net.donila.friend.client.skills;


import net.donila.friend.client.Blur;
import net.donila.friend.client.Sprites;import net.donila.friend.talk.Language;
import net.donila.friend.platform.ClientOnly;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.face.Eyes;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.skills.BoryaSkills;
import net.donila.friend.skills.BuildingProgress;
import net.donila.friend.skills.BranchPerks;
import net.donila.friend.skills.BranchPoints;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.HomeSkillNetwork;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.skills.SkillSync;
import net.donila.friend.skills.SkillTiers;
import net.minecraft.Util;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

@ClientOnly
public class SkillsScreen extends Screen {
    private static final int R1 = 15;
    private static final int S = 48;
    private static final int C = 24;
    private static final int GROWTH = 33;
    private static final int SMOOTH_OUT = 3;
    private static final float GROWTH_ICON = 0.3F;
    private static final float WIGGLE_SHIFT = 1.2F;
    private static final double WIGGLE_TURNS = Math.toRadians(6.0);
    private static final int FLOOR = 8;
    private static final float[] GOLD_SHINE = new float[]{1.25F, 1.05F, 0.5F};
    public static KeyMapping key;
    private static boolean waitRelease;
    private boolean keyRelease;
    public static volatile boolean mineAtOnceNow;
    private SkillArt art;
    private SkillClip clip;
    private SkillUpgrades promotion;
    private SkillOpening appeared;
    private final SkillGaze gaze = new SkillGaze();
    private final Eyes.Doll doll = new Eyes.Doll();
    private long opens = Long.MIN_VALUE;
    private final Map<String, double[]> shift = new HashMap<>();
    private final Map<String, SkillHover> aim = new LinkedHashMap<>();
    private final Map<String, Boolean> above = new HashMap<>();
    private int W = 400;
    private int H = 260;
    private int s = 1;
    private double f = 1.0;
    private static final List<List<SkillsScreen.Point>> RING_SHAPE = List.of(ringShape2(0), ringShape2(1), ringShape2(2));
    private static final long GROWS_DIM_MS = 300L;
    private TextureTarget sharp;
    private final Map<String, long[]> shake = new HashMap<>();
    private final Map<String, Boolean> aboveLocked = new HashMap<>();
    private final Map<String, SkillArt.Picture> muzzle2 = new HashMap<>();
    private SkillArt.Texture aliveTr;
    private SkillArt.Texture aliveToward;
    private String aliveKey;
    private double iconDx;
    private double iconDy;
    private final Map<String, SkillArt.Texture> cracks = new HashMap<>();
    private final Map<String, SkillArt.Texture> cracksCircle = new HashMap<>();
    private final Map<String, String> cracksKey = new HashMap<>();
    private int[] textureShine;
    private final Map<String, boolean[]> mask = new HashMap<>();
    private final Map<String, SkillArt.Texture> shine2 = new HashMap<>();
    private final int[] pixelsShine = new int[1024];
    private int sizeShine = 128;
    private static final ResourceLocation LOCK = new ResourceLocation("minecraft", "container/cartography_table/locked");
    private static final long BREAKS_MS = 900L;
    private final Map<String, SkillArt.Picture> dimmer = new HashMap<>();
    private static final List<double[]> SHARD_LOCK = new ArrayList<>();
    private static final List<double[]> SPARK_LOCK = new ArrayList<>();
    private static final String[] LOCK_CELL = new String[]{".###.", "#####", "##.##", "#####", "#####", "#####", "#####"};
    private BoryaEntity borya;
    private TextureTarget layer2;
    private boolean behindUs;

    public SkillsScreen() {
        super(Component.translatable("screen.mcfriend.skills"));
        this.keyRelease = key == null || !key.isDown();
    }

    private static boolean keyPressed(Minecraft game) {
        if (key == null) {
            return false;
        }

        Key toward = InputConstants.getKey(key.saveString());
        return toward.getType() == Type.KEYSYM && toward.getValue() >= 0 && InputConstants.isKeyDown(game.getWindow().getWindow(), toward.getValue());
    }

    public void mineIfMay() {
        if (mineAtOnceNow
            && this.minecraft != null
            && this.minecraft.screen == this
            && this.appeared != null
            && this.appeared.gettingUp(Util.getMillis())
            && !this.locked2()) {
            mineAtOnceNow = false;
            this.behindUs = true;
            this.minecraft.setScreen(new MineScreen(this));
        }
    }

    public static boolean mayOpens(Minecraft game) {
        if (waitRelease && !keyPressed(game)) {
            waitRelease = false;
        }

        return !waitRelease;
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (key != null && key.matches(keyCode, scanCode)) {
            if (this.keyRelease) {
                waitRelease = true;
                this.onClose();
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

    public boolean isPauseScreen() {
        return this.promotion != null && this.promotion.occupied();
    }

    public boolean shouldCloseOnEsc() {
        return true;
    }

    private boolean locked2() {
        return this.promotion != null && this.promotion.occupied();
    }

    protected void init() {
        if (this.art == null) {
            this.art = new SkillArt();
            this.clip = SkillClip.loaded(this.minecraft.getResourceManager());

            for (SkillBranches.Branch in : SkillBranches.ALL) {
                this.aim.put(in.id(), new SkillHover(in));
            }

            this.promotion = new SkillUpgrades(this.aim.values());
            this.appeared = new SkillOpening(SkillBranches.ALL);
            this.stockUp();
        }
    }

    private void stockUp() {
        for (SkillBranches.Branch in : SkillBranches.ALL) {
            for (int tier = SkillTiers.show2(in.id()); tier <= SkillTiers.tier(in.id()); tier++) {
                SkillBranches.Tier with = in.step().get(tier - 1);
                String key = in.id() + tier;
                SkillArt.Picture toward = this.pictureIcon(with, tier);
                this.iconAlongPoint(key, toward);
                this.iconLarge(key, toward);

                for (SkillBranches.Share d3 : with.loot()) {
                    if (!d3.what().equals("шерсть")) {
                        this.object(d3.what());
                    }
                }

                if (in.id().equals("borya") && tier >= 2) {
                    this.collar(tier);
                }
            }
        }

        if (SkillTiers.tier("borya") > SkillTiers.show2("borya")) {
            this.iconLarge("borya1", this.muzzle(1, false));
        }

        for (int i = 0; i < 10; i++) {
            this.stage(i);
        }

        this.white2();
        this.flared();
        this.object("poisonous_potato");

        for (String WOOL : new String[]{"white_wool", "light_gray_wool", "gray_wool", "black_wool", "brown_wool", "pink_wool"}) {
            this.cube(WOOL);
        }

        if (this.clip != null) {
            for (int i = 0; i < this.clip.frame; i++) {
                if (this.clip.effect[i]) {
                    this.slash(i);
                }
            }
        }

        this.particleGame("heart");
        this.particleGame("critical_hit");
    }

    private SkillArt.Texture object(String name) {
        return this.art.texture2("пр_" + name, this.art.picture2(new ResourceLocation("minecraft", "textures/item/" + name + ".png")), 1, 0, false);
    }

    private SkillArt.Texture cube(String name) {
        return this.art.texture2("куб_" + name, this.art.picture2(McFriend.id("textures/gui/skills/cube_" + name + ".png")), 1, 0, true);
    }

    private SkillArt.Texture slash(int i) {
        return this.art.texture2("slash_" + i, this.art.picture2(McFriend.id("textures/gui/skills/slash_" + i + ".png")), 1, 0, true);
    }

    private SkillArt.Picture stage(int i) {
        return this.art.picture2(new ResourceLocation("minecraft", "textures/block/destroy_stage_" + i + ".png"));
    }

    private SkillArt.Texture white2() {
        return this.art.texture2("белая", new SkillArt.Picture(1, 1, new int[]{-1}), 1, 0, false);
    }

    private SkillArt.Texture flared() {
        return this.art.texture2("вспышка", SkillArt.circle(64), 1, 2, true);
    }

    private SkillArt.Texture collar(int tier) {
        return this.art.texture2("ошейник" + tier, this.muzzle(tier, true), 2, 8, true);
    }

    private SkillArt.Texture particleGame(String name) {
        return this.art.texture2("ч_" + name, this.art.picture2(new ResourceLocation("minecraft", "textures/particle/" + name + ".png")), 1, 0, false);
    }

    private void scale() {
        Window window = this.minecraft.getWindow();
        int PW = window.getWidth();
        int PH = window.getHeight();
        int s = 1;

        while (PW / (s + 1) >= 420 && PH / (s + 1) >= 300) {
            s++;
        }

        this.s = s;
        this.W = PW / s;
        this.H = PH / s;
        this.f = s / window.getGuiScale();
    }

    private double[] mouse() {
        if (this.behindUs) {
            return new double[]{-10000.0, -10000.0};
        }

        Window window = this.minecraft.getWindow();
        double px = this.minecraft.mouseHandler.xpos() * window.getWidth() / Math.max(1, window.getScreenWidth());
        double py = this.minecraft.mouseHandler.ypos() * window.getHeight() / Math.max(1, window.getScreenHeight());
        return new double[]{Math.floor(px / this.s), Math.floor(py / this.s)};
    }

    private int doneX() {
        return (this.W - SkillPanel.PLAQUE_W) / 2;
    }

    private int doneY() {
        return this.H - 8 - SkillPanel.PLAQUE_H;
    }

    private float alongPoint(double v) {
        return (float)(Math.floor(v * this.s + 0.5) / this.s);
    }

    private SkillsScreen.Arrangement arrangement() {
        double yT = 46.0;
        double yB = this.H - 63;
        double cx = Math.floor(this.W / 2.0);
        double cy = (yT + yB) / 2.0;
        double ry = Math.min((yB - yT) / 2.0, cx - 58.0);
        double rx = ry;
        double withTop = cy - ry + 15.0 + 16.0;
        double fromBelow = cy + ry - 15.0 - 8.0;
        double K = Math.max(1.5, Math.min((fromBelow - withTop) / 33.0, (rx * Math.sin(Math.PI / 3) - 15.0 - 12.0) / 7.0));
        int footY = (int)Math.round((withTop + fromBelow) / 2.0 + 16.0 * K);
        List<SkillsScreen.Place> place2 = new ArrayList<>();

        for (SkillBranches.Branch in : SkillBranches.ALL) {
            double a = Math.toRadians(in.corner2());
            place2.add(new SkillsScreen.Place(in, (int)Math.round(cx + rx * Math.sin(a)), (int)Math.round(cy - ry * Math.cos(a))));
        }

        return new SkillsScreen.Arrangement(K, (int)cx, footY, place2);
    }

    private boolean aboveBranch(SkillsScreen.Place m, SkillHover h, double mX, double mY) {
        int z2 = h.wasAbove ? 3 : 0;
        double floor2 = Math.max(this.font.width(m.branch().name()) / 2.0 + 2.0, 10.5) + z2;
        return Math.hypot(mX - m.x(), mY - m.y()) <= 19 + z2 || Math.abs(mX - m.x()) <= floor2 && mY >= m.y() && mY <= m.y() + 15 + 16 + z2;
    }

    private static List<SkillsScreen.Point> ringShape2(int growth) {
        SkillsScreen.Circle stroke = new SkillsScreen.Circle(15.5 + growth);
        SkillsScreen.Circle edge = new SkillsScreen.Circle(18 + growth);
        List<SkillsScreen.Point> list2 = new ArrayList<>();

        for (int py = 0; py < 48; py++) {
            for (int px = 0; px < 48; px++) {
                boolean onPrepEdge = edge.onPrep(px, py);
                boolean gauge = edge.inside(px, py) && !stroke.onPrep(px, py) && !stroke.inside(px, py);
                if (onPrepEdge || gauge) {
                    double corner2 = Math.atan2(px + 0.5 - 24.0, -(py + 0.5 - 24.0));
                    if (corner2 < 0.0) {
                        corner2 += Math.PI * 2;
                    }

                    list2.add(new SkillsScreen.Point(px, py, (float)(corner2 / (Math.PI * 2)), onPrepEdge));
                }
            }
        }

        return list2;
    }

    public void renderBackground(GuiGraphics context) {
        double q = this.opens == Long.MIN_VALUE ? 1.0 : SkillHover.smooth(Math.max(0.0, Math.min(1.0, (Util.getMillis() - this.opens) / 300.0)));
        if (!(q >= 1.0) && this.minecraft.level != null) {
            RenderTarget world3 = this.minecraft.getMainRenderTarget();
            if (this.sharp == null || this.sharp.width != world3.width || this.sharp.height != world3.height) {
                if (this.sharp != null) {
                    this.sharp.destroyBuffers();
                }

                this.sharp = new TextureTarget(world3.width, world3.height, false, Minecraft.ON_OSX);
            }

            context.flush();
            GlStateManager._glBindFramebuffer(36008, world3.frameBufferId);
            GlStateManager._glBindFramebuffer(36009, this.sharp.frameBufferId);
            GlStateManager._glBlitFrameBuffer(0, 0, world3.width, world3.height, 0, 0, world3.width, world3.height, 16384, 9728);
            this.sharp.bindWrite(false);
            RenderSystem.colorMask(false, false, false, true);
            RenderSystem.clearColor(0.0F, 0.0F, 0.0F, 1.0F);
            RenderSystem.clear(16384, Minecraft.ON_OSX);
            RenderSystem.colorMask(true, true, true, true);
            Blur.applied(this.minecraft.getFrameTime());
            world3.bindWrite(false);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
            RenderSystem.setShaderTexture(0, this.sharp.getColorTextureId());
            Matrix4f m = context.pose().last().pose();
            float a = (float)(1.0 - q);
            BufferBuilder bb = Tesselator.getInstance().getBuilder();
            bb.begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
            bb.vertex(m, 0.0F, 0.0F, 0.0F).uv(0.0F, 1.0F).color(1.0F, 1.0F, 1.0F, a).endVertex();
            bb.vertex(m, 0.0F, this.height, 0.0F).uv(0.0F, 0.0F).color(1.0F, 1.0F, 1.0F, a).endVertex();
            bb.vertex(m, this.width, this.height, 0.0F).uv(1.0F, 0.0F).color(1.0F, 1.0F, 1.0F, a).endVertex();
            bb.vertex(m, this.width, 0.0F, 0.0F).uv(1.0F, 1.0F).color(1.0F, 1.0F, 1.0F, a).endVertex();
            BufferUploader.drawWithShader(bb.end());
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, (float)q);
            SkillPanel.backdrop(context, this.width, this.height);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        } else {
            if (this.sharp != null) {
                this.sharp.destroyBuffers();
                this.sharp = null;
            }

            SkillPanel.backdrop(context, this.width, this.height);
        }
    }

    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        long now = Util.getMillis();
        if (this.opens == Long.MIN_VALUE) {
            this.opens = now;
        }

        this.renderBackground(context);
        this.scale();
        SkillsScreen.Arrangement L = this.arrangement();
        double[] mouse = this.mouse();
        this.appeared.frame(now);
        double growthBorya = this.appeared.borya(now);

        for (SkillsScreen.Place m : L.place2()) {
            this.shift.put(m.branch().id(), this.appeared.mug(m.branch().id(), now, m.x(), m.y(), L.cx(), L.footY(), L.K() * growthBorya, this.gaze.body()));
        }

        if (!this.behindUs) {
            this.promotion.frame(now, this::oldIcon);
        }

        this.lockFear(now);

        for (SkillsScreen.Place m : L.place2()) {
            SkillHover h = this.aim.get(m.branch().id());
            boolean above = !this.hidden(m) && this.aboveBranch(m, h, mouse[0], mouse[1]);
            if (locked(m.branch().id())) {
                if (above && !Boolean.TRUE.equals(this.aboveLocked.get(m.branch().id()))) {
                    h.twitch = now;
                    SkillSounds.sound(SoundEvents.CHEST_LOCKED, 0.35, 1.0);
                }

                this.aboveLocked.put(m.branch().id(), above);
                above = false;
            }

            this.above.put(m.branch().id(), above);
            h.frame(above, now, this.clip);
        }

        this.gaze.frame(now, mouse[0], mouse[1], L.cx(), L.footY(), L.K(), this.aim.values(), this.doll);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        PoseStack pose = context.pose();
        pose.pushPose();
        pose.scale((float)this.f, (float)this.f, 1.0F);
        int lightN = (int)Math.round(46.0 * L.K());
        Sprites.blitImage(        context, McFriend.id("skills/glow"), L.cx() - lightN, (int)Math.round(L.footY() - 14.0 * L.K()) - lightN, 2 * lightN, 2 * lightN);
        int trW = (int)Math.round(20.0 * L.K() * growthBorya);
        int trH = Math.max(2, (int)Math.round(4.4 * L.K() * growthBorya));
        if (trW >= 2) {
            Sprites.blitImage(            context, McFriend.id("skills/shadow"), L.cx() - trW / 2, L.footY() - trH / 2, trW, trH);
        }

        for (SkillsScreen.Place m : L.place2()) {
            this.particle(pose, m, now);
        }

        for (SkillsScreen.Place m : L.place2()) {
            this.mug(context, m, now);
        }

        context.flush();

        for (SkillsScreen.Place m : L.place2()) {
            this.icon(pose, m, now, mouse);
        }

        for (SkillsScreen.Place m : L.place2()) {
            this.lockOnPrepMug(context, m, now);
        }

        for (SkillsScreen.Place m : L.place2()) {
            this.heartAndStars(pose, m, now);
        }

        pose.pushPose();
        pose.translate(0.0F, 0.0F, 300.0F);

        for (SkillsScreen.Place m : L.place2()) {
            this.label(context, m, now);
        }

        int titleX = (this.W - SkillPanel.PLAQUE_W) / 2;
        SkillPanel.plaque(context, titleX, 4, 1.0F);
        context.drawCenteredString(this.font, this.title, titleX + SkillPanel.PLAQUE_W / 2, 13, 16777215);
        int bx = this.doneX();
        int by = this.doneY();
        boolean locked2 = this.locked2();
        SkillPanel.plaque(context, bx, by, locked2 ? 0.55F : 1.0F);
        context.drawCenteredString(this.font, CommonComponents.GUI_DONE, bx + SkillPanel.PLAQUE_W / 2, by + 9, locked2 ? 10526880 : 16777215);
        pose.popPose();
        pose.popPose();
        this.borya(context, L, growthBorya);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            this.scale();
            double[] mouse = this.mouse();
            int bx = this.doneX();
            int by = this.doneY();
            if (mouse[0] >= bx && mouse[0] < bx + SkillPanel.PLAQUE_W && mouse[1] >= by && mouse[1] < by + SkillPanel.PLAQUE_H) {
                if (this.locked2()) {
                    return true;
                }

                this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                this.onClose();
                return true;
            }

            if (!this.locked2()) {
                if (Boolean.TRUE.equals(this.above.get("fight")) && OpenSkills.fight() && !this.darker(this.aim.get("fight"))) {
                    this.behindUs = true;
                    this.minecraft.setScreen(new FightScreen(this));
                    return true;
                }

                if (Boolean.TRUE.equals(this.above.get("mine")) && !locked("mine") && !this.darker(this.aim.get("mine"))) {
                    this.behindUs = true;
                    this.minecraft.setScreen(new MineScreen(this));
                    return true;
                }

                Branches.Branch window = Boolean.TRUE.equals(this.above.get("borya")) ? Branches.BORYA : null;
                if (window == null) {
                    for (SkillBranches.Branch in : SkillBranches.ALL) {
                        if ((BuildingProgress.BRANCH.equals(in.id()) || BranchPoints.own2(in.id()))
                            && Boolean.TRUE.equals(this.above.get(in.id()))
                            && !locked(in.id())
                            && !this.darker(this.aim.get(in.id()))) {
                            window = BuildingProgress.BRANCH.equals(in.id()) ? Branches.BUILDING : branchFor(in);
                            break;
                        }
                    }
                }
                if (window != null) {
                    this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                    this.behindUs = true;
                    this.minecraft.setScreen(new BranchScreen(this, window));
                    return true;
                }
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private long[] shake(SkillHover h, long now) {
        long[] tr = this.shake.computeIfAbsent(h.branch.id(), k -> new long[3]);
        if (now >= h.shakeTo) {
            tr[0] = tr[1] = 0L;
        } else if (now >= tr[2] || tr[2] - now > 17L) {
            tr[0] = Math.round(SkillSounds.rand(-1.0, 1.0));
            tr[1] = Math.round(SkillSounds.rand(-1.0, 1.0));
            tr[2] = now + 17L;
        }

        return tr;
    }

    private boolean hidden(SkillsScreen.Place m) {
        double[] d3 = this.shift.get(m.branch().id());
        return d3 != null && d3[2] != 0.0;
    }

    private void mug(GuiGraphics g, SkillsScreen.Place m, long now) {
        if (!this.hidden(m)) {
            double[] d3 = this.shift.get(m.branch().id());
            g.pose().pushPose();
            g.pose().translate(this.alongPoint(m.x() + d3[0]) - m.x(), this.alongPoint(m.y() + d3[1]) - m.y(), 0.0F);
            this.mugOnPrepPlace(g, m, now);
            g.pose().popPose();
        }
    }

    private void mugOnPrepPlace(GuiGraphics g, SkillsScreen.Place m, long now) {
        SkillBranches.Branch in = m.branch();
        SkillHover h = this.aim.get(in.id());
        boolean above = this.above.get(in.id());
        int growth = h.growth(above);
        long[] tr = this.shake(h, now);
        int x0 = m.x() - 24 + (int)tr[0];
        int y0 = m.y() - 24 + (int)tr[1];

        for (SkillsScreen.Point tr2 : RING_SHAPE.get(growth)) {
            int color2 = tr2.edge() ? (above ? -1 : -1728053248) : (tr2.share2() < experience(in) ? 0xFF000000 | in.color2() : 1795162112);
            g.fill(x0 + tr2.x(), y0 + tr2.y(), x0 + tr2.x() + 1, y0 + tr2.y() + 1, color2);
        }

        boolean darker = this.darker(h);
        String background = BuildingProgress.BRANCH.equals(in.id()) ? "borya" : in.id();
        String locket = background + "_" + h.saw() + "_" + growth;
        if (!darker && !this.breaks(h, now)) {
            Sprites.blitImage(            g, McFriend.id("skills/" + locket), x0, y0, 48, 48);
        } else {
            this.locketFear(g, locket, x0, y0, darker, pop(h, now), white(h, now));
        }

        if (h.pov != null && !h.pov.smashed && now - h.pov.t0 < 690L) {
            SkillArt.Texture tr3 = this.cracksCircle(in.id(), h.pov.old, growth, stageCracks(now - h.pov.t0));
            if (tr3 != null) {
                SkillArt.quadMultiply(g.pose().last().pose(), tr3, x0, y0, x0 + 48, y0 + 48);
            }
        }

        g.drawCenteredString(this.font, in.name(), m.x(), m.y() + 15 + 7, above ? 16777045 : (darker ? 9079434 : 16777215));
        if (locked(in.id()) && Boolean.TRUE.equals(this.aboveLocked.get(in.id()))) {
            g.drawCenteredString(this.font, Language.tr("Откроется позже"), m.x(), m.y() + 15 + 18, 11184810);
        }
    }

    private void label(GuiGraphics g, SkillsScreen.Place m, long now) {
        if (!this.hidden(m)) {
            double[] d3 = this.shift.get(m.branch().id());
            g.pose().pushPose();
            g.pose().translate(this.alongPoint(m.x() + d3[0]) - m.x(), this.alongPoint(m.y() + d3[1]) - m.y(), 0.0F);
            this.labelOnPrepPlace(g, m, now);
            g.pose().popPose();
        }
    }

    private void labelOnPrepPlace(GuiGraphics g, SkillsScreen.Place m, long now) {
        SkillBranches.Branch in = m.branch();
        SkillHover h = this.aim.get(in.id());
        if (!locked(in.id())) {
            String ls = String.valueOf(levelN(in));
            int bw = this.font.width(ls) + 5;
            int bx = m.x() + 5;
            int by = m.y() + 6;
            g.fill(bx - 1, by - 1, bx + bw + 1, by + 11, 0xFF000000 | in.color2());
            g.fill(bx, by, bx + bw, by + 10, -15987698);
            g.drawString(this.font, ls, bx + 3, by + 1, 8453920, true);
            if (points(in) > 0) {
                int hop = Math.sin(now / 260.0) > 0.0 ? -1 : 0;
                Sprites.blitImage(                g, McFriend.id("skills/plus"), m.x() - 4, m.y() - 15 - 13 - h.growth(this.above.get(in.id())) + hop, 8, 8);
            }
        }
    }

    static boolean locked(String id) {
        return switch (id) {
            case "mine" -> !OpenSkills.mine();
            case "garden" -> !OpenSkills.garden();
            case "herd" -> !OpenSkills.husbandry();
            case BuildingProgress.BRANCH -> !HomeSkillNetwork.learned(BoryaSkills.BUILD_UNLOCK);
            case "friend" -> true;
            default -> false;
        };
    }

    private static Branches.Branch branchFor(SkillBranches.Branch in) {
        List<Branches.Node> node = new ArrayList<>();
        List<String> codes = BranchPerks.orderly(in.id());
        int st = 0;
        for (SkillBranches.Tier with : in.step()) {
            st++;
            String id = st <= codes.size() ? codes.get(st - 1) : with.icon();
            ItemStack icon = ItemStack.EMPTY;
            if (!with.sprite()) {
                ResourceLocation rl = ResourceLocation.tryParse(with.icon());
                if (rl != null) {
                    Item object = BuiltInRegistries.ITEM.get(rl);
                    icon = new ItemStack(object);
                }
            }
            if (icon.isEmpty()) {
                icon = new ItemStack(Items.BOOK);
            }
            if (with.shine()) {
                icon.enchant(Enchantments.UNBREAKING, 1);
            }
            node.add(
                new Branches.Node(
                    id,
                    0,
                    st,
                    Branches.Kind.MAY,
                    icon,
                    0.0F,
                    0.0F,
                    -11.0F,
                    13.0F,
                    List.of(),
                    true,
                    Branches.Sign.NOTHING,
                    nameStepBranch(in.id(), st),
                    descriptionStepBranch(in.id(), st)
                )
            );
        }
        return new Branches.Branch(
            in.id(),
            in.name(),
            McFriend.id("textures/gui/skills/branch_borya.png"),
            List.copyOf(node),
            List.of(in.name(), Language.tr("Ступень 1"), Language.tr("Ступень 2"), Language.tr("Ступень 3")),
            Set.of()
        );
    }

    private static String nameStepBranch(String branch, int st) {
        if (OpenSkills.GARDEN.equals(branch)) {
            return switch (st) {
                case 1 -> "Первые грядки";
                case 2 -> "Умелая мотыга";
                case 3 -> "Проворные руки";
                case 4 -> "Бережливый посев";
                default -> "Мастер садоводства";
            };
        }
        if (OpenSkills.HERD.equals(branch)) {
            return switch (st) {
                case 1 -> "Добрый пастух";
                case 2 -> "Заботливые ножницы";
                case 3 -> "Полный загон";
                case 4 -> "Щедрый приплод";
                default -> "Повелитель стада";
            };
        }
        return Language.tr("Ступень ") + st;
    }

    private static String descriptionStepBranch(String branch, int st) {
        if (OpenSkills.GARDEN.equals(branch)) {
            return switch (st) {
                case 1 -> "Боря собирает спелый урожай, арбузы, тыквы и тростник, а также сажает семена на пашню. Радиус 6 блоков.";
                case 2 -> "Боря вскапывает увлажнённую землю мотыгой рядом с водой и грядками. Радиус 7 блоков, серия 5 действий.";
                case 3 -> "Боря быстрее работает на грядках и реже отдыхает. Радиус 8 блоков, серия 6 действий.";
                case 4 -> "С вероятностью 30 % Боря не тратит семя при посадке. Радиус 9 блоков, серия 7 действий.";
                default -> "Экономия семян растёт до 50 %, а пауза между работами минимальна. Радиус 10 блоков, серия 8 действий.";
            };
        }
        if (OpenSkills.HERD.equals(branch)) {
            return switch (st) {
                case 1 -> "Боря кормит животных подходящим кормом и сводит пары. Радиус 10 блоков.";
                case 2 -> "Боря стрижёт нестриженых овец ножницами и подбирает шерсть. Радиус 12 блоков.";
                case 3 -> "Боря кормит больше пар за раз и работает проворнее. Радиус 14 блоков.";
                case 4 -> "Ещё больше пар за заход и 35 % шанс сберечь корм. Радиус 16 блоков.";
                default -> "Пауза между кормлениями на 20 % короче, максимальный радиус 18 блоков.";
            };
        }
        return Language.tr("Прокачка Бори. Уровень ") + st + ".";
    }

    private static int levelN(SkillBranches.Branch in) {
        return switch (in.id()) {
            case BuildingProgress.BRANCH -> HomeSkillNetwork.buildingEarned();
            case "fight" -> FightProgress.levelN();
            case "mine" -> MineProgress.levelN();
            case "borya" -> BoryaProgress.earned();
            case "garden", "herd" -> BranchPoints.earned(in.id());
            default -> 0;
        };
    }

    private static float experience(SkillBranches.Branch in) {
        return switch (in.id()) {
            case BuildingProgress.BRANCH -> HomeSkillNetwork.buildingEarned() / (float)BuildingProgress.MAX_POINTS;
            case "fight" -> FightProgress.share2();
            case "mine" -> MineProgress.share2();
            case "borya" -> BoryaProgress.share2();
            case "garden", "herd" -> BranchPoints.earned(in.id()) / 5.0F;
            default -> 0.0F;
        };
    }

    private static int points(SkillBranches.Branch in) {
        return switch (in.id()) {
            case BuildingProgress.BRANCH -> HomeSkillNetwork.buildingPoints();
            case "fight" -> FightProgress.points();
            case "mine" -> MineProgress.points();
            case "borya" -> BoryaProgress.points();
            case "garden", "herd" -> BranchPoints.points(in.id());
            default -> 0;
        };
    }

    private SkillArt.Picture pictureIcon(SkillBranches.Tier with, int tier) {
        if (!with.sprite()) {
            return this.art.picture2(new ResourceLocation("minecraft", "textures/item/" + with.texture2() + ".png"));
        } else {
            return with.icon().startsWith("face_")
                ? this.muzzle(tier, false)
                : this.art.picture2(McFriend.id("textures/gui/sprites/skills/" + with.icon() + ".png"));
        }
    }

    private SkillArt.Picture muzzle(int tier, boolean onlyCollar) {
        return this.muzzle2
            .computeIfAbsent(
                tier + (onlyCollar ? "о" : ""),
                k -> {
                    SkillArt.Picture hide = this.art.picture2(McFriend.id("textures/entity/borya2.png"));
                    return hide == null
                        ? null
                        : new SkillArt.Picture(64, 64, BoryaFace.sketch(hide.p(), hide.w(), tier, new double[2][2], 0.0, onlyCollar));
                }
            );
    }

    private SkillArt.Texture iconAlongPoint(String key, SkillArt.Picture toward) {
        return toward == null ? null : this.art.texture2(key + "|т", toward, 1, 0, false);
    }

    private SkillArt.Texture iconLarge(String key, SkillArt.Picture toward) {
        return toward == null ? null : this.art.texture2(key + "|к", toward, Math.max(1, 128 / toward.w()), 8, true);
    }

    private void icon(PoseStack pose, SkillsScreen.Place m, long now, double[] mouse) {
        if (!this.hidden(m)) {
            double[] d3 = this.shift.get(m.branch().id());
            this.iconDx = d3[0];
            this.iconDy = d3[1];
            pose.pushPose();
            pose.translate((float)d3[0], (float)d3[1], 0.0F);
            double pop = pop(this.aim.get(m.branch().id()), now);
            if (pop != 1.0) {
                pose.translate(m.x(), m.y(), 0.0F);
                pose.scale((float)pop, (float)pop, 1.0F);
                pose.translate(-m.x(), -m.y(), 0.0F);
            }

            this.iconOnPrepPlace(pose, m, now, mouse);
            pose.popPose();
        }
    }

    private void iconOnPrepPlace(PoseStack pose, SkillsScreen.Place m, long now, double[] mouse) {
        SkillBranches.Branch in = m.branch();
        SkillHover h = this.aim.get(in.id());
        boolean above = this.above.get(in.id());
        int tier = h.saw();
        SkillBranches.Tier with = in.step().get(tier - 1);
        double f = h.f(above);
        SkillHover.LevelUp pov = h.pov;
        long tP = pov == null ? 2305843009213693951L : now - pov.t0;
        if (h.fight && this.clip != null && pov == null && this.swordClip(pose, m, h, with, tier, above, now)) {
            this.shardAndFlash(pose, m, h, now);
        } else {
            boolean CRACKLE = pov != null && tP < 690L;
            double appear = pov != null && !CRACKLE ? Math.min(1.0, (tP - 690L) / 420.0) : 1.0;
            boolean muzzlePov = h.muzzle && pov != null && (CRACKLE || appear < 1.0);
            double scale = muzzlePov
                ? (CRACKLE ? 1.0 : 1.0 - 0.25 * Math.pow(1.0 - appear, 3.0) + 0.3 * Math.sin(Math.PI * appear) * (1.0 - appear))
                : (appear < 1.0 ? Math.max(0.0, SkillHover.withFlight(appear)) : 1.0);
            double SHIVER = CRACKLE ? 1.6 * tP / 690.0 : 0.0;
            double eyelidPov = !muzzlePov ? 0.0 : (CRACKLE ? 0.6 * SkillHover.smooth(tP / 690.0) : (appear < 0.3 ? 1.0 : 0.0));
            double sx0 = with.dx();
            double sy0 = with.dy();
            if (muzzlePov && !CRACKLE) {
                SkillBranches.Tier was = in.step().get(pov.old - 1);
                double q = SkillHover.smooth(appear);
                sx0 = was.dx() + (sx0 - was.dx()) * q;
                sy0 = was.dy() + (sy0 - was.dy()) * q;
            }

            double sx = SHIVER > 0.0 ? sx0 + SkillSounds.rand(-SHIVER, SHIVER) : sx0;
            double sy = SHIVER > 0.0 ? sy0 + SkillSounds.rand(-SHIVER, SHIVER) : sy0;
            double pr = h.drag(above, now);
            double bt = h.beat(above, now);
            double kk = (1.0 + h.n2.drag() * pr) * (1.0 + 0.16 * bt);
            double cx = m.x() + sx;
            double cy = m.y() + sy - 1.5 * f + 1.5 * pr;
            double z = 32.0 * (1.0 + 0.3F * f) * scale * kk;
            double zTr = 32.0 * (1.0 + 0.1 * f) * scale;
            double shift = 2.0 + 2.0 * f;
            double sec = now / 1000.0 * h.n2.speedWiggle();
            double STRENGTH = h.n2.strengthWiggle() * f;
            double wx = 1.2F * STRENGTH * SkillHover.noise(sec, 1.37);
            double wy = 1.2F * STRENGTH * SkillHover.noise(sec, 2.71);
            double dt = h.iconWas == Long.MIN_VALUE ? 0.0 : Math.min(100L, now - h.iconWas);
            h.iconWas = now;
            h.cornerPickaxe = above ? h.cornerHit(now) : h.cornerPickaxe * Math.pow(0.8, dt * 60.0 / 1000.0);
            double wr = WIGGLE_TURNS * STRENGTH * SkillHover.noise(sec, 5.19) + h.cornerPickaxe;
            double r2 = 1.0 + 0.3F * f;
            double ox = !h.hit && !h.fight ? 0.0 : -10.0 * r2;
            double oy = !h.hit && !h.fight ? 0.0 : 13.0 * r2;
            boolean smooth = f > 0.001 || Math.abs(h.cornerPickaxe) > 0.001 || bt > 0.001 || pov != null;
            SkillArt.Texture tr;
            SkillArt.Texture so;
            SkillArt.Texture shadow;
            if (CRACKLE && !muzzlePov) {
                SkillBranches.Tier was = in.step().get(pov.old - 1);
                SkillArt.Picture OLD = this.pictureIcon(was, pov.old);
                tr = so = this.cracksIcon(in.id(), in.id() + pov.old, OLD, stageCracks(tP));
                shadow = this.iconLarge(in.id() + pov.old, OLD);
            } else if (h.muzzle) {
                int faceSkin = muzzlePov ? 1 : tier;
                double eyelid = Math.max(h.aliveMuzzle(above, mouse[0], mouse[1], m.x() + this.iconDx + sx, m.y() + this.iconDy + sy, f, now), eyelidPov);
                boolean alive = eyelid != 0.0 || h.mzr[0][0] != 0.0 || h.mzr[0][1] != 0.0 || h.mzr[1][0] != 0.0 || h.mzr[1][1] != 0.0;
                if (alive && this.aliveMuzzle(faceSkin, h.mzr, eyelid)) {
                    tr = this.aliveTr;
                    so = this.aliveToward;
                } else {
                    tr = this.iconAlongPoint("borya" + faceSkin, this.muzzle(faceSkin, false));
                    so = this.iconLarge("borya" + faceSkin, this.muzzle(faceSkin, false));
                }

                shadow = this.iconLarge("borya" + faceSkin, this.muzzle(faceSkin, false));
            } else {
                boolean darker = this.darker(h);
                String key = in.id() + tier + (darker ? "|тёмный" : "");
                SkillArt.Picture toward = darker ? this.darkerIcon(with, tier) : this.pictureIcon(with, tier);
                tr = this.iconAlongPoint(key, toward);
                so = shadow = this.iconLarge(key, toward);
            }

            if (tr != null && so != null && shadow != null) {
                if (!smooth) {
                    float X = this.alongPoint(cx);
                    float Y = this.alongPoint(cy);
                    float XTr = this.alongPoint(m.x() + sx + 2.0);
                    float YTr = this.alongPoint(m.y() + sy + 2.0);
                    Matrix4f base = pose.last().pose();
                    SkillArt.quad(base, tr, XTr - 16.0F, YTr - 16.0F, XTr + 16.0F, YTr + 16.0F, 0.0F, 0.0F, 0.0F, 0.6F, false);
                    SkillArt.quad(base, tr, X - 16.0F, Y - 16.0F, X + 16.0F, Y + 16.0F, 1.0F, 1.0F, 1.0F, 1.0F, false);
                    if (with.shine() && !this.darker(h)) {
                        this.shine(base, h, with, tier, X - 16.0F, Y - 16.0F, X + 16.0F, Y + 16.0F, now);
                    }

                    this.shardAndFlash(pose, m, h, now);
                } else {
                    float tn = (float)(0.6 - 0.15 * f);
                    this.turns(
                        pose,
                        shadow,
                        m.x() + sx + wx + shift,
                        m.y() + sy + wy + shift,
                        zTr,
                        wr,
                        ox * zTr / Math.max(z, 1.0E-6),
                        oy * zTr / Math.max(z, 1.0E-6),
                        0.0F,
                        0.0F,
                        0.0F,
                        tn
                    );
                    double X = cx + wx;
                    double Y = cy + wy;
                    if (z > 0.0) {
                        this.turns(pose, so, X, Y, z, wr, ox, oy, 1.0F, 1.0F, 1.0F, 1.0F);
                        if (muzzlePov) {
                            this.collarPromotion(pose, h, tP, X, Y, z, wr);
                        } else if (with.shine() && !CRACKLE && !this.darker(h)) {
                            pose.pushPose();
                            pose.translate((float)(X + ox), (float)(Y + oy), 0.0F);
                            pose.mulPose(Axis.ZP.rotation((float)wr));
                            this.shine(
                                pose.last().pose(),
                                h,
                                with,
                                tier,
                                (float)(-z / 2.0 - ox),
                                (float)(-z / 2.0 - oy),
                                (float)(z / 2.0 - ox),
                                (float)(z / 2.0 - oy),
                                now
                            );
                            pose.popPose();
                        }
                    }

                    this.shardAndFlash(pose, m, h, now);
                }
            }
        }
    }

    private static int stageCracks(long tP) {
        return (int)Math.max(0.0, Math.min(9.0, Math.floor(10.0 * tP / 690.0)));
    }

    private SkillArt.Picture oldIcon(SkillHover h) {
        int old = h.pov.old;
        return h.muzzle ? this.muzzle(old, true) : this.pictureIcon(h.branch.step().get(old - 1), old);
    }

    private SkillArt.Texture cracksIcon(String id, String key, SkillArt.Picture icon, int stage) {
        SkillArt.Picture st = this.stage(stage);
        if (icon != null && st != null) {
            String toward = key + "|" + stage;
            SkillArt.Texture tr = this.cracks.get(id);
            int large = Math.max(1, 128 / icon.w());
            if (tr == null) {
                tr = this.art.newName(SkillArt.cracks(icon, st), large, 8, true);
                this.cracks.put(id, tr);
            } else if (!toward.equals(this.cracksKey.get("з" + id))) {
                this.art.flood(tr, SkillArt.cracks(icon, st), large, 8, true);
            }

            this.cracksKey.put("з" + id, toward);
            return tr;
        } else {
            return null;
        }
    }

    private SkillArt.Texture cracksCircle(String id, int old, int growth, int stage) {
        SkillArt.Picture st = this.stage(stage);
        SkillArt.Picture locket = this.art.picture2(McFriend.id("textures/gui/sprites/skills/" + id + "_" + old + "_" + growth + ".png"));
        if (st != null && locket != null) {
            String toward = old + "|" + growth + "|" + stage;
            SkillArt.Texture tr = this.cracksCircle.get(id);
            if (tr == null) {
                tr = this.art.newName(SkillArt.cracksCircle(st, locket), 1, 0, false);
                this.cracksCircle.put(id, tr);
            } else if (!toward.equals(this.cracksKey.get("к" + id))) {
                this.art.flood(tr, SkillArt.cracksCircle(st, locket), 1, 0, false);
            }

            this.cracksKey.put("к" + id, toward);
            return tr;
        } else {
            return null;
        }
    }

    private void collarPromotion(PoseStack pose, SkillHover h, long tP, double X, double Y, double z, double wr) {
        SkillHover.LevelUp p = h.pov;
        double scale = 1.0;
        SkillArt.Texture tr;
        if (tP < 690L) {
            if (p.old < 2) {
                return;
            }

            tr = this.cracksIcon("borya", "ошейник" + p.old, this.muzzle(p.old, true), stageCracks(tP));
        } else {
            tr = this.collar(p.in);
            scale = Math.max(0.0, SkillHover.withFlight(Math.min(1.0, (tP - 690L) / 420.0)));
        }

        if (tr != null) {
            double ox = 0.0 * z;
            double oy = 0.359375 * z;
            pose.pushPose();
            pose.translate((float)X, (float)Y, 0.0F);
            pose.mulPose(Axis.ZP.rotation((float)wr));
            pose.translate((float)ox, (float)oy, 0.0F);
            pose.scale((float)scale, (float)scale, 1.0F);
            SkillArt.quad(
                pose.last().pose(),
                tr,
                (float)(-z / 2.0 - ox),
                (float)(-z / 2.0 - oy),
                (float)(z / 2.0 - ox),
                (float)(z / 2.0 - oy),
                1.0F,
                1.0F,
                1.0F,
                1.0F,
                false
            );
            pose.popPose();
        }
    }

    private void shardAndFlash(PoseStack pose, SkillsScreen.Place m, SkillHover h, long now) {
        Matrix4f base = pose.last().pose();
        if (h.pov != null && h.pov.smashed) {
            double t = now - h.pov.t0 - 690L;
            SkillArt.Texture in = this.flared();
            if (t >= 0.0 && t < 260.0 && in != null) {
                float a = (float)(0.8 * (1.0 - t / 260.0));
                float r = 18.5F;
                SkillArt.quad(base, in, m.x() - r, m.y() - r, m.x() + r, m.y() + r, a, a, a, a, false);
            }
        }

        List<double[]> shard = h.shardFrame(now);
        SkillArt.Texture white2 = shard.isEmpty() ? null : this.white2();

        for (double[] o : shard) {
            float a = (float)o[2];
            int c = (int)((long)o[3]);
            float x = this.alongPoint(m.x() + o[0]);
            float y = this.alongPoint(m.y() + o[1]);
            SkillArt.quad(base, white2, x, y, x + 2.0F, y + 2.0F, (c >> 16 & 0xFF) / 255.0F * a, (c >> 8 & 0xFF) / 255.0F * a, (c) / 255.0F * a, a, false);
        }
    }

    private void turns(
        PoseStack pose, SkillArt.Texture tr, double x, double y, double z, double corner2, double ox, double oy, float r, float g, float b, float a
    ) {
        pose.pushPose();
        pose.translate((float)(x + ox), (float)(y + oy), 0.0F);
        pose.mulPose(Axis.ZP.rotation((float)corner2));
        float h = (float)(z / 2.0);
        SkillArt.quad(pose.last().pose(), tr, (float)(-h - ox), (float)(-h - oy), (float)(h - ox), (float)(h - oy), r * a, g * a, b * a, a, false);
        pose.popPose();
    }

    private boolean aliveMuzzle(int tier, double[][] zr, double eyelid) {
        String key = BoryaFace.key(tier, zr, eyelid);
        if (!key.equals(this.aliveKey)) {
            SkillArt.Picture hide = this.art.picture2(McFriend.id("textures/entity/borya2.png"));
            if (hide == null) {
                return false;
            }

            SkillArt.Picture toward = new SkillArt.Picture(64, 64, BoryaFace.sketch(hide.p(), hide.w(), tier, zr, eyelid, false));
            if (this.aliveTr == null) {
                this.aliveTr = this.art.newName(toward, 1, 0, false);
                this.aliveToward = this.art.newName(toward, 2, 8, true);
            } else {
                this.art.flood(this.aliveTr, toward, 1, 0, false);
                this.art.flood(this.aliveToward, toward, 2, 8, true);
            }

            this.aliveKey = key;
        }

        return true;
    }

    private void shine(Matrix4f m, SkillHover h, SkillBranches.Tier with, int tier, float x0, float y0, float x1, float y1, long now) {
        if (this.textureShine == null) {
            SkillArt.Picture tr = this.art.picture2(new ResourceLocation("minecraft", "textures/misc/enchanted_glint_item.png"));
            if (tr == null || tr.w() != tr.h()) {
                return;
            }

            this.textureShine = SkillArt.underReadyShine(tr);
            this.sizeShine = tr.w();
        }

        String key = h.branch.id() + tier;
        boolean[] mask = this.mask.computeIfAbsent(key, k -> {
            SkillArt.Picture toward = h.muzzle ? this.muzzle(tier, true) : this.pictureIcon(with, tier);
            return toward == null ? null : SkillArt.mask32(toward);
        });
        if (mask != null) {
            SkillArt.shine(this.textureShine, this.sizeShine, mask, with.gold() ? GOLD_SHINE : null, now, this.pixelsShine);
            SkillArt.Picture frame = new SkillArt.Picture(32, 32, this.pixelsShine);
            SkillArt.Texture tr = this.shine2.get(h.branch.id());
            if (tr == null) {
                tr = this.art.newName(frame, 1, 0, false);
                this.shine2.put(h.branch.id(), tr);
            } else {
                this.art.flood(tr, frame, 1, 0, false);
            }

            SkillArt.quad(m, tr, x0, y0, x1, y1, 1.0F, 1.0F, 1.0F, 1.0F, true);
        }
    }

    private static double[] calmSword(SkillsScreen.Place m, SkillBranches.Tier with) {
        double x = m.x() + with.dx();
        double y = m.y() + with.dy();
        return new double[]{x - 16.0, y - 16.0, x + 16.0, y - 16.0, x - 16.0, y + 16.0};
    }

    private static Matrix4f alongCorner(Matrix4f base, double[] tr, double dx, double dy) {
        return new Matrix4f(base)
            .mul(
                new Matrix4f(
                    (float)(tr[2] - tr[0]),
                    (float)(tr[3] - tr[1]),
                    0.0F,
                    0.0F,
                    (float)(tr[4] - tr[0]),
                    (float)(tr[5] - tr[1]),
                    0.0F,
                    0.0F,
                    0.0F,
                    0.0F,
                    1.0F,
                    0.0F,
                    (float)(tr[0] + dx),
                    (float)(tr[1] + dy),
                    0.0F,
                    1.0F
                )
            );
    }

    private boolean swordClip(PoseStack pose, SkillsScreen.Place m, SkillHover h, SkillBranches.Tier with, int tier, boolean above, long now) {
        SkillClip toward = this.clip;
        SkillHover.SwordFrame mk = h.swordFrame(above, now, toward, m.x(), m.y(), calmSword(m, with));
        if (mk == null) {
            return false;
        }

        double[] tr = mk.tr();
        boolean darker = this.darker(h);
        String key = h.branch.id() + tier + (darker ? "|тёмный" : "");
        SkillArt.Texture so = this.iconLarge(key, darker ? this.darkerIcon(with, tier) : this.pictureIcon(with, tier));
        if (so == null) {
            return false;
        }

        double tn = mk.tn();
        double sd = 2.0 + 2.0 * tn;
        Matrix4f base = pose.last().pose();
        float shadow = (float)((0.6 - 0.15 * tn) * mk.opacity());
        float p = (float)mk.opacity();
        SkillArt.quad(alongCorner(base, tr, sd, sd), so, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.0F, shadow, false);
        if (toward.under) {
            this.effectClip(base, m, h, now);
        }

        Matrix4f mm = alongCorner(base, tr, 0.0, 0.0);
        SkillArt.quad(mm, so, 0.0F, 0.0F, 1.0F, 1.0F, p, p, p, p, false);
        if (with.shine() && !darker) {
            this.shine(mm, h, with, tier, 0.0F, 0.0F, 1.0F, 1.0F, now);
        }

        return true;
    }

    private void effectClip(Matrix4f base, SkillsScreen.Place m, SkillHover h, long now) {
        if (h.clipBegan != Long.MIN_VALUE && !h.clipBack && h.slash) {
            SkillClip toward = this.clip;
            int i = h.frameClip(now, toward);
            if (i >= 0 && i < toward.frame && toward.effect[i]) {
                SkillArt.Texture tr = this.slash(i);
                if (tr != null) {
                    SkillArt.quad(base, tr, m.x() + toward.ex, m.y() + toward.ey, m.x() + toward.ex + toward.ew, m.y() + toward.ey + toward.eh, 1.0F, 1.0F, 1.0F, 1.0F, false);
                }

                h.effectFrame = now;
            }
        }
    }

    private void lockFear(long now) {
        SkillHover h = this.aim.get("fight");
        if (h != null) {
            if (!OpenSkills.fight()) {
                if (FightProgress.lockBroke(false)) {
                    SkillSync.notice(SkillSync.FIGHT_LOCK_CLOSED);
                }
                h.lock = SkillHover.Lock.LOCKED;
                h.broke = Long.MIN_VALUE;
            } else {
                if (h.broke != Long.MIN_VALUE && !FightProgress.lockBroke()) {
                    FightProgress.lockBroke(true);
                    SkillSync.notice(SkillSync.FIGHT_LOCK_BROKE);
                }

                if (FightProgress.lockBroke()) {
                    h.lock = SkillHover.Lock.NO;
                } else {
                    h.lock = SkillHover.Lock.BREAKS;
                    if (!h.self
                        && h.clipBegan == Long.MIN_VALUE
                        && !h.clipBack
                        && h.pov == null
                        && this.clip != null
                        && !this.promotion.occupied()
                        && this.appeared.gettingUp(now)) {
                        h.clipSelf(now);
                    }
                }
            }
        }
    }

    private boolean darker(SkillHover h) {
        return h.fight && h.lock != SkillHover.Lock.NO && h.broke == Long.MIN_VALUE || locked(h.branch.id());
    }

    private boolean breaks(SkillHover h, long now) {
        return h.fight && h.broke != Long.MIN_VALUE && now - h.broke < 900L;
    }

    private static double pop(SkillHover h, long now) {
        if (h != null && h.fight && h.broke != Long.MIN_VALUE) {
            double τ = now - h.broke;
            double p = τ < 70.0
                ? 1.0 + 0.16 * (1.0 - Math.pow(1.0 - τ / 70.0, 2.0))
                : 1.0 + FightScreen.swingIdle((τ - 70.0) / 1000.0, 0.16, 9.0, 24.1660973353061);
            return Math.abs(p - 1.0) < 0.004 ? 1.0 : p;
        } else {
            return 1.0;
        }
    }

    private static double white(SkillHover h, long now) {
        if (h != null && h.fight && h.broke != Long.MIN_VALUE) {
            double τ = now - h.broke;
            return τ < 260.0 ? 0.9 * Math.pow(1.0 - τ / 260.0, 2.0) : 0.0;
        } else {
            return 0.0;
        }
    }

    private void locketFear(GuiGraphics g, String name, int x0, int y0, boolean darker, double pop, double white) {
        SkillArt.Picture toward = this.art.picture2(McFriend.id("textures/gui/sprites/skills/" + name + ".png"));
        if (toward != null) {
            SkillArt.Texture tr = darker
                ? this.art.texture2(name + "|тёмный", this.dimmer.computeIfAbsent(name, i2 -> SkillArt.dimmer(toward, 0.45, 0.35)), 1, 0, false)
                : this.art.texture2(name + "|т", toward, 1, 0, false);
            PoseStack pose = g.pose();
            pose.pushPose();
            float cx = x0 + 24.0F;
            float cy = y0 + 24.0F;
            pose.translate(cx, cy, 0.0F);
            pose.scale((float)pop, (float)pop, 1.0F);
            pose.translate(-cx, -cy, 0.0F);
            SkillArt.quad(pose.last().pose(), tr, x0, y0, x0 + 48, y0 + 48, 1.0F, 1.0F, 1.0F, 1.0F, false);
            if (white > 0.0) {
                SkillArt.Texture b = this.art.texture2(name + "|белый", SkillArt.white2(toward), 1, 0, false);
                float a = (float)white;
                SkillArt.quad(pose.last().pose(), b, x0, y0, x0 + 48, y0 + 48, a, a, a, a, false);
            }

            pose.popPose();
        }
    }

    private SkillArt.Picture darkerIcon(SkillBranches.Tier with, int tier) {
        SkillArt.Picture toward = this.pictureIcon(with, tier);
        return toward == null ? null : this.dimmer.computeIfAbsent("значок" + with.icon() + tier, i2 -> SkillArt.dimmer(toward, 0.45, 0.45));
    }

    private void lockOnPrepMug(GuiGraphics g, SkillsScreen.Place m, long now) {
        SkillHover h = this.aim.get(m.branch().id());
        boolean lock = this.darker(h);
        boolean breaks = this.breaks(h, now);
        if ((lock || breaks) && !this.hidden(m)) {
            double[] d3 = this.shift.get(m.branch().id());
            PoseStack pose = g.pose();
            pose.pushPose();
            pose.translate(this.alongPoint(m.x() + d3[0]) - m.x(), this.alongPoint(m.y() + d3[1]) - m.y(), 0.0F);
            int cx = m.x();
            int cy = m.y();
            g.flush();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            if (lock) {
                int dx = 0;
                int dy = 0;
                if (h.twitch != Long.MIN_VALUE && now - h.twitch < 300L) {
                    double etc = now - h.twitch;
                    double a = 1.5 * (1.0 - etc / 300.0);
                    dx = (int)Math.round(a * Math.sin(etc * 0.11));
                    dy = (int)Math.round(a * 0.6 * Math.cos(etc * 0.17));
                }

                RenderSystem.setShaderColor(0.0F, 0.0F, 0.0F, 0.7F);
                Sprites.blitImage(                g, LOCK, cx - 4 + dx, cy - 6 + dy, 10, 14);
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                Sprites.blitImage(                g, LOCK, cx - 5 + dx, cy - 7 + dy, 10, 14);
            }

            if (breaks) {
                double timeOffset = now - h.broke;
                double τ = timeOffset / 1000.0;
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, (float)(timeOffset < 600.0 ? 1.0 : Math.max(0.0, 1.0 - (timeOffset - 600.0) / 300.0)));

                for (double[] o : SHARD_LOCK) {
                    pose.pushPose();
                    pose.translate(this.alongPoint(cx + o[2] + o[4] * τ), this.alongPoint(cy + o[3] + o[5] * τ + 450.0 * τ * τ), 0.0F);
                    g.blit(Sprites.texture2(LOCK), (int)o[0], (int)o[1], 2, 2, (float)(0), (float)(0), 2, 2, 10, 14);
                    pose.popPose();
                }

                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                SkillArt.Texture white2 = this.white2();

                for (double[] i2 : SPARK_LOCK) {
                    if (!(timeOffset > i2[4])) {
                        double q = timeOffset / i2[4];
                        float a = (float)(q < 0.7 ? 1.0 : Math.max(0.0, 1.0 - (q - 0.7) / 0.3));
                        float x = this.alongPoint(cx + i2[0] + i2[2] * τ);
                        float y = this.alongPoint(cy + i2[1] + i2[3] * τ + 450.0 * τ * τ);
                        int c = (int)i2[6];
                        SkillArt.quad(
                            pose.last().pose(),
                            white2,
                            x,
                            y,
                            x + (float)i2[5],
                            y + (float)i2[5],
                            (c >> 16 & 0xFF) / 255.0F * a,
                            (c >> 8 & 0xFF) / 255.0F * a,
                            (c) / 255.0F * a,
                            a,
                            false
                        );
                    }
                }
            }

            pose.popPose();
        }
    }

    private void particle(PoseStack pose, SkillsScreen.Place m, long now) {
        SkillHover h = this.aim.get(m.branch().id());
        Matrix4f base = pose.last().pose();

        for (SkillHover.Visible in : h.particleFrame(now)) {
            SkillHover.Particle ch = in.ch();
            float a = (float)in.a();
            SkillArt.Texture tr = ch.cube ? this.cube(ch.name) : this.object(ch.name);
            float x = this.alongPoint(m.x() + in.x() - 8.0);
            float y = this.alongPoint(m.y() + in.y() - 8.0);
            if (tr != null) {
                SkillArt.quad(base, tr, x, y, x + 16.0F, y + 16.0F, a, a, a, a, false);
            }
        }
    }

    private void heartAndStars(PoseStack pose, SkillsScreen.Place m, long now) {
        SkillHover h = this.aim.get(m.branch().id());
        Matrix4f base = pose.last().pose();
        List<double[]> heart = h.heartFrame(now);
        if (!heart.isEmpty()) {
            SkillArt.Texture tr = this.particleGame("heart");

            for (double[] with : heart) {
                float a = (float)with[2];
                float x = this.alongPoint(m.x() + with[0] - 4.0);
                float y = this.alongPoint(m.y() + with[1] - 4.0);
                if (tr != null) {
                    SkillArt.quad(base, tr, x, y, x + 8.0F, y + 8.0F, a, a, a, a, false);
                }
            }
        }

        if (h.fight && this.clip != null && h.clipBegan != Long.MIN_VALUE && h.effectFrame != now) {
            this.effectClip(base, m, h, now);
        }

        List<double[]> star = h.starFrame(now);
        if (!star.isEmpty()) {
            SkillArt.Texture tr = this.particleGame("critical_hit");

            for (double[] z2 : star) {
                float a = (float)z2[2];
                float x = this.alongPoint(m.x() + z2[0] - 4.0);
                float y = this.alongPoint(m.y() + z2[1] - 4.0);
                if (tr != null) {
                    SkillArt.quad(base, tr, x, y, x + 8.0F, y + 8.0F, a, a, a, a, false);
                }
            }
        }
    }

    private BoryaEntity ownBorya() {
        if (this.borya == null && this.minecraft.level != null) {
            this.borya = (BoryaEntity)ModEntities.BORYA.create(this.minecraft.level);
            if (this.borya != null) {
                this.borya.eyes().doll(this.doll);
            }
        }

        if (this.borya != null) {
            this.borya.tickCount = (int)(Util.getMillis() / 50L);
            float body = (float)(180.0 - this.gaze.body());
            float head = (float)(180.0 - this.gaze.head());
            float tilt = (float)(-this.gaze.tilt());
            this.borya.yBodyRot = this.borya.yBodyRotO = body;
            this.borya.setYRot(body);
            this.borya.yRotO = body;
            this.borya.yHeadRot = this.borya.yHeadRotO = head;
            this.borya.setXRot(tilt);
            this.borya.xRotO = tilt;
        }

        return this.borya;
    }

    private void borya(GuiGraphics g, SkillsScreen.Arrangement L, double growth) {
        BoryaEntity borya = this.ownBorya();
        if (borya != null && !(L.K() * growth * this.s < 0.05)) {
            float K = (float)L.K();
            float x0 = (float)((L.cx() - 13.0F * K) * this.f);
            float x1 = (float)((L.cx() + 13.0F * K) * this.f);
            float y0 = (float)((L.footY() - 37.0F * K) * this.f);
            float y1 = (float)((L.footY() + 3.0F * K) * this.f);
            double scaleGames = this.minecraft.getWindow().getGuiScale();
            int tw = Math.max(1, (int)Math.ceil((x1 - x0) * scaleGames * 3.0));
            int th = Math.max(1, (int)Math.ceil((y1 - y0) * scaleGames * 3.0));
            if (this.layer2 == null || this.layer2.width != tw || this.layer2.height != th) {
                if (this.layer2 != null) {
                    this.layer2.destroyBuffers();
                }

                this.layer2 = new TextureTarget(tw, th, true, Minecraft.ON_OSX);
            }

            g.flush();
            Matrix4f projection = new Matrix4f(RenderSystem.getProjectionMatrix());
            VertexSorting sorting = RenderSystem.getVertexSorting();
            this.layer2.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
            this.layer2.clear(Minecraft.ON_OSX);
            this.layer2.bindWrite(true);
            RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(x0, x1, y1, y0, 1000.0F, 21000.0F), VertexSorting.ORTHOGRAPHIC_Z);
            RenderSystem.defaultBlendFunc();

            try {
                g.pose().pushPose();
                g.pose().scale((float)this.f, (float)this.f, 1.0F);
                // 1.20.1: у renderEntityInInventory нет сдвига Vector3f (в 1.21 там передавался нулевой —
                // сдвига не было), а масштаб — int; якорь (cx, footY) — низ-центр фигуры, как в ванильном инвентаре.
                InventoryScreen.renderEntityInInventory(
                    g, L.cx(), L.footY(), (int)Math.round(16.0F * K * growth), new Quaternionf().rotateZ((float) Math.PI), new Quaternionf(), borya
                );
                g.pose().popPose();
            } finally {
                this.minecraft.getMainRenderTarget().bindWrite(true);
                RenderSystem.setProjectionMatrix(projection, sorting);
            }

            RenderSystem.bindTexture(this.layer2.getColorTextureId());
            GL30.glGenerateMipmap(3553);
            GL11.glTexParameteri(3553, 10241, 9987);
            GL11.glTexParameteri(3553, 10240, 9729);
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA);
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderTexture(0, this.layer2.getColorTextureId());
            g.pose().pushPose();
            g.pose().translate(0.0F, 0.0F, 400.0F);
            Matrix4f m = g.pose().last().pose();
            BufferBuilder bb = Tesselator.getInstance().getBuilder();
            bb.begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
            bb.vertex(m, x0, y0, 0.0F).uv(0.0F, 1.0F).endVertex();
            bb.vertex(m, x0, y1, 0.0F).uv(0.0F, 0.0F).endVertex();
            bb.vertex(m, x1, y1, 0.0F).uv(1.0F, 0.0F).endVertex();
            bb.vertex(m, x1, y0, 0.0F).uv(1.0F, 1.0F).endVertex();
            BufferUploader.drawWithShader(bb.end());
            g.pose().popPose();
            RenderSystem.defaultBlendFunc();
        }
    }

    public void added() {
        this.behindUs = false;
    }

    void release2() {
        this.behindUs = false;
        this.removed();
    }

    public void removed() {
        if (!this.behindUs) {
            mineAtOnceNow = false;
            if (this.promotion != null) {
                this.promotion.counted();
            }
            if (this.layer2 != null) {
                this.layer2.destroyBuffers();
                this.layer2 = null;
            }

            if (this.sharp != null) {
                this.sharp.destroyBuffers();
                this.sharp = null;
            }

            if (this.art != null) {
                this.art.close();
                this.art = null;
            }

            this.aliveTr = this.aliveToward = null;
            this.aliveKey = null;
            this.shine2.clear();
            this.cracks.clear();
            this.cracksCircle.clear();
            this.cracksKey.clear();
            super.removed();
        }
    }

    static {
        FightScreen.Case with = new FightScreen.Case(12345.0);

        for (int j = 0; j < 7; j++) {
            for (int i = 0; i < 5; i++) {
                if (LOCK_CELL[j].charAt(i) == '#') {
                    double xx = 2 * i;
                    double y = 2 * j;
                    double dx = xx + 1.0 - 5.0;
                    double dy = y + 1.0 - 7.0;
                    double len = Math.hypot(dx, dy);
                    double sk = 40.0 + 50.0 * with.next();
                    len = len == 0.0 ? 1.0 : len;
                    SHARD_LOCK.add(
                        new double[]{xx, y, xx - 5.0, y - 7.0, dx / len * sk + 25.0 + (with.next() - 0.5) * 30.0, dy / len * sk * 0.5 - 90.0 - 60.0 * with.next()}
                    );
                }
            }
        }

        int[] CV = new int[]{-1, -7859, -3168};

        for (int i = 0; i < 12; i++) {
            double by = (-200.0 + 220.0 * (i + with.next()) / 12.0) * Math.PI / 180.0;
            double sk = 55.0 + 50.0 * with.next();
            SPARK_LOCK.add(
                new double[]{
                    13.0 * Math.cos(by),
                    13.0 * Math.sin(by),
                    Math.cos(by) * sk,
                    Math.sin(by) * sk - 50.0 - 60.0 * with.next(),
                    520.0 + 240.0 * with.next(),
                    with.next() < 0.7 ? 2.0 : 1.0,
                    CV[i % 3]
                }
            );
        }
    }

    @ClientOnly
    private static final class Circle {
        private final Set<Long> onPrep = new HashSet<>();
        private final Map<Integer, int[]> row = new HashMap<>();

        Circle(double ρ) {
            int x = 0;

            while (true) {
                int y = (int)Math.round(Math.sqrt(Math.max(0.0, ρ * ρ - (x + 0.5) * (x + 0.5))) - 0.5);
                if (x > y) {
                    return;
                }

                for (int[] ab : new int[][]{{x, y}, {y, x}}) {
                    this.point(24 + ab[0], 24 + ab[1]);
                    this.point(23 - ab[0], 24 + ab[1]);
                    this.point(24 + ab[0], 23 - ab[1]);
                    this.point(23 - ab[0], 23 - ab[1]);
                }

                x++;
            }
        }

        private static long key(int x, int y) {
            return (long)x << 32 ^ y & 4294967295L;
        }

        private void point(int x, int y) {
            this.onPrep.add(key(x, y));
            int[] r = this.row.computeIfAbsent(y, k -> new int[]{x, x});
            r[0] = Math.min(r[0], x);
            r[1] = Math.max(r[1], x);
        }

        boolean onPrep(int x, int y) {
            return this.onPrep.contains(key(x, y));
        }

        boolean inside(int x, int y) {
            int[] r = this.row.get(y);
            return r != null && x > r[0] && x < r[1] && !this.onPrep(x, y);
        }
    }

    @ClientOnly
    private record Place(SkillBranches.Branch branch, int x, int y) {
    }

    @ClientOnly
    private record Arrangement(double K, int cx, int footY, List<SkillsScreen.Place> place2) {
    }

    @ClientOnly
    private record Point(int x, int y, float share2, boolean edge) {
    }
}
