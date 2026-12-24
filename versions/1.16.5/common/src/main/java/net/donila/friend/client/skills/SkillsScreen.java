/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.skills;

import net.donila.friend.talk.Language;
import net.donila.friend.platform.ClientOnly;


import net.minecraft.text.TranslatableText;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.client.skills.BoryaFace;
import net.donila.friend.client.skills.BranchScreen;
import net.donila.friend.client.skills.Branches;
import net.donila.friend.client.skills.FightScreen;
import net.donila.friend.client.skills.MineScreen;
import net.donila.friend.client.skills.SkillArt;
import net.donila.friend.client.skills.SkillBranches;
import net.donila.friend.client.skills.SkillClip;
import net.donila.friend.client.skills.SkillGaze;
import net.donila.friend.client.skills.SkillHover;
import net.donila.friend.client.skills.SkillOpening;
import net.donila.friend.client.skills.SkillSounds;
import net.donila.friend.client.skills.SkillUpgrades;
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
import net.donila.friend.skills.SkillTiers;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.registry.Registry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ScreenTexts;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.Window;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.Vec3f;
import net.minecraft.world.World;
import net.minecraft.util.math.Matrix4f;
import net.minecraft.util.math.Quaternion;
import java.nio.FloatBuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

@ClientOnly
public class SkillsScreen
extends Screen {
    private static final int R1 = 15;
    private static final int S = 48;
    private static final int C = 24;
    private static final int GROWTH = 33;
    private static final int SMOOTH_OUT = 3;
    private static final float GROWTH_ICON = 0.3f;
    private static final float WIGGLE_SHIFT = 1.2f;
    private static final double WIGGLE_TURNS;
    private static final int FLOOR = 8;
    private static final float[] GOLD_SHINE;
    public static KeyBinding key;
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
    private final Map<String, double[]> shift = new HashMap<String, double[]>();
    private final Map<String, SkillHover> aim = new LinkedHashMap<String, SkillHover>();
    private final Map<String, Boolean> above = new HashMap<String, Boolean>();
    private int W = 400;
    private int H = 260;
    private int s = 1;
    private double f = 1.0;
    private static final List<List<Point>> RING_SHAPE;
    private static final long GROWS_DIM_MS = 300L;
    private Framebuffer sharp;
    private final Map<String, long[]> shake = new HashMap<String, long[]>();
    private final Map<String, Boolean> aboveLocked = new HashMap<String, Boolean>();
    private final Map<String, SkillArt.Picture> muzzle2 = new HashMap<String, SkillArt.Picture>();
    private SkillArt.Texture aliveTr;
    private SkillArt.Texture aliveToward;
    private String aliveKey;
    private double iconDx;
    private double iconDy;
    private final Map<String, SkillArt.Texture> cracks = new HashMap<String, SkillArt.Texture>();
    private final Map<String, SkillArt.Texture> cracksCircle = new HashMap<String, SkillArt.Texture>();
    private final Map<String, String> cracksKey = new HashMap<String, String>();
    private int[] textureShine;
    private final Map<String, boolean[]> mask = new HashMap<String, boolean[]>();
    private final Map<String, SkillArt.Texture> shine2 = new HashMap<String, SkillArt.Texture>();
    private final int[] pixelsShine = new int[1024];
    private int sizeShine = 128;
    private static final Identifier LOCK;
    private static final long BREAKS_MS = 900L;
    private final Map<String, SkillArt.Picture> dimmer = new HashMap<String, SkillArt.Picture>();
    private static final List<double[]> SHARD_LOCK;
    private static final List<double[]> SPARK_LOCK;
    private static final String[] LOCK_CELL;
    private BoryaEntity borya;
    private Framebuffer layer2;
    private boolean behindUs;

    public SkillsScreen() {
        super((Text)new TranslatableText((String)"screen.mcfriend.skills"));
        this.keyRelease = key == null || !key.isPressed();
    }

    private static boolean keyPressed(MinecraftClient game) {
        if (key == null) {
            return false;
        }
        InputUtil.Key toward = InputUtil.fromTranslationKey((String)key.getBoundKeyTranslationKey());
        return toward.getCategory() == InputUtil.Type.KEYSYM && toward.getCode() >= 0 && InputUtil.isKeyPressed((long)game.getWindow().getHandle(), (int)toward.getCode());
    }

    public void mineIfMay() {
        if (!mineAtOnceNow || this.client == null || this.client.currentScreen != this || this.appeared == null || !this.appeared.gettingUp(Util.getMeasuringTimeMs()) || this.locked2()) {
            return;
        }
        mineAtOnceNow = false;
        this.behindUs = true;
        this.client.openScreen((Screen)new MineScreen(this));
    }

    public static boolean mayOpens(MinecraftClient game) {
        if (waitRelease && !SkillsScreen.keyPressed(game)) {
            waitRelease = false;
        }
        return !waitRelease;
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (key != null && key.matchesKey(keyCode, scanCode)) {
            if (this.keyRelease && !this.locked2()) {
                waitRelease = true;
                this.onClose();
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

    public boolean isPauseScreen() {
        return this.promotion != null && this.promotion.occupied();
    }

    public boolean shouldCloseOnEsc() {
        return !this.locked2();
    }

    private boolean locked2() {
        return this.promotion != null && this.promotion.occupied();
    }

    protected void init() {
        // init() runs on every openScreen(), including returning from a sub-screen; reset
        // the "behind" flag so the main menu renders and accepts input again.
        this.behindUs = false;
        if (this.art == null) {
            this.art = new SkillArt();
            this.clip = SkillClip.loaded(this.client.getResourceManager());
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
            for (int tier = SkillTiers.show2(in.id()); tier <= SkillTiers.tier(in.id()); ++tier) {
                SkillBranches.Tier with = in.step().get(tier - 1);
                String key = in.id() + tier;
                SkillArt.Picture toward = this.pictureIcon(with, tier);
                this.iconAlongPoint(key, toward);
                this.iconLarge(key, toward);
                for (SkillBranches.Share d3 : with.loot()) {
                    if (d3.what().equals("шерсть")) continue;
                    this.object(d3.what());
                }
                if (!in.id().equals("borya") || tier < 2) continue;
                this.collar(tier);
            }
        }
        if (SkillTiers.tier("borya") > SkillTiers.show2("borya")) {
            this.iconLarge("borya1", this.muzzle(1, false));
        }
        for (int i = 0; i < 10; ++i) {
            this.stage(i);
        }
        this.white2();
        this.flared();
        this.object("poisonous_potato");
        for (String WOOL : new String[]{"white_wool", "light_gray_wool", "gray_wool", "black_wool", "brown_wool", "pink_wool"}) {
            this.cube(WOOL);
        }
        if (this.clip != null) {
            for (int i = 0; i < this.clip.frame; ++i) {
                if (!this.clip.effect[i]) continue;
                this.slash(i);
            }
        }
        this.particleGame("heart");
        this.particleGame("critical_hit");
    }

    private SkillArt.Texture object(String name) {
        return this.art.texture2("пр_" + name, this.art.picture2(new Identifier((String)("textures/item/" + name + ".png"))), 1, 0, false);
    }

    private SkillArt.Texture cube(String name) {
        return this.art.texture2("куб_" + name, this.art.picture2(McFriend.id("textures/gui/skills/cube_" + name + ".png")), 1, 0, true);
    }

    private SkillArt.Texture slash(int i) {
        return this.art.texture2("slash_" + i, this.art.picture2(McFriend.id("textures/gui/skills/slash_" + i + ".png")), 1, 0, true);
    }

    private SkillArt.Picture stage(int i) {
        return this.art.picture2(new Identifier((String)("textures/block/destroy_stage_" + i + ".png")));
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
        return this.art.texture2("ч_" + name, this.art.picture2(new Identifier((String)("textures/particle/" + name + ".png"))), 1, 0, false);
    }

    private void scale() {
        Window window = this.client.getWindow();
        int PW = window.getFramebufferWidth();
        int PH = window.getFramebufferHeight();
        int s = 1;
        while (PW / (s + 1) >= 420 && PH / (s + 1) >= 300) {
            ++s;
        }
        this.s = s;
        this.W = PW / s;
        this.H = PH / s;
        this.f = (double)s / window.getScaleFactor();
    }

    private double[] mouse() {
        if (this.behindUs) {
            return new double[]{-10000.0, -10000.0};
        }
        Window window = this.client.getWindow();
        double px = this.client.mouse.getX() * (double)window.getFramebufferWidth() / (double)Math.max(1, window.getWidth());
        double py = this.client.mouse.getY() * (double)window.getFramebufferHeight() / (double)Math.max(1, window.getHeight());
        return new double[]{Math.floor(px / (double)this.s), Math.floor(py / (double)this.s)};
    }

    private int doneX() {
        return (this.W - SkillPanel.PLAQUE_W) / 2;
    }

    private int doneY() {
        return this.H - 8 - SkillPanel.PLAQUE_H;
    }

    private float alongPoint(double v) {
        return (float)(Math.floor(v * (double)this.s + 0.5) / (double)this.s);
    }

    private Arrangement arrangement() {
        double ry;
        double yT = 46.0;
        double yB = this.H - 63;
        double cx = Math.floor((double)this.W / 2.0);
        double cy = (yT + yB) / 2.0;
        double rx = ry = Math.min((yB - yT) / 2.0, cx - 58.0);
        double withTop = cy - ry + 15.0 + 16.0;
        double fromBelow = cy + ry - 15.0 - 8.0;
        double K = Math.max(1.5, Math.min((fromBelow - withTop) / 33.0, (rx * Math.sin(1.0471975511965976) - 15.0 - 12.0) / 7.0));
        int footY = (int)Math.round((withTop + fromBelow) / 2.0 + 16.0 * K);
        ArrayList<Place> place2 = new ArrayList<Place>();
        for (SkillBranches.Branch in : SkillBranches.ALL) {
            double a = Math.toRadians(in.corner2());
            place2.add(new Place(in, (int)Math.round(cx + rx * Math.sin(a)), (int)Math.round(cy - ry * Math.cos(a))));
        }
        return new Arrangement(K, (int)cx, footY, place2);
    }

    private boolean aboveBranch(Place m, SkillHover h, double mX, double mY) {
        int z2 = h.wasAbove ? 3 : 0;
        double floor2 = Math.max((double)this.textRenderer.getWidth(m.branch().name()) / 2.0 + 2.0, 10.5) + (double)z2;
        return Math.hypot(mX - (double)m.x(), mY - (double)m.y()) <= (double)(19 + z2) || Math.abs(mX - (double)m.x()) <= floor2 && mY >= (double)m.y() && mY <= (double)(m.y() + 15 + 16 + z2);
    }

    private static List<Point> ringShape2(int growth) {
        Circle stroke = new Circle(15.5 + (double)growth);
        Circle edge = new Circle(18 + growth);
        ArrayList<Point> list2 = new ArrayList<Point>();
        for (int py = 0; py < 48; ++py) {
            for (int px = 0; px < 48; ++px) {
                boolean gauge;
                boolean onPrepEdge = edge.onPrep(px, py);
                boolean bl = gauge = edge.inside(px, py) && !stroke.onPrep(px, py) && !stroke.inside(px, py);
                if (!onPrepEdge && !gauge) continue;
                double corner2 = Math.atan2((double)px + 0.5 - 24.0, -((double)py + 0.5 - 24.0));
                if (corner2 < 0.0) {
                    corner2 += Math.PI * 2;
                }
                list2.add(new Point(px, py, (float)(corner2 / (Math.PI * 2)), onPrepEdge));
            }
        }
        return list2;
    }

    public void renderBackground(MatrixStack context) {
        // Simple background like BranchScreen/FightScreen: standard dim, no blur
        // ShaderEffect and no custom framebuffer (post-processing left GL state dirty).
        super.renderBackground(context);
    }

    public void render(MatrixStack context, int mouseX, int mouseY, float delta) {
        long now = Util.getMeasuringTimeMs();
        if (this.opens == Long.MIN_VALUE) {
            this.opens = now;
        }
        this.renderBackground(context);
        this.scale();
        Arrangement L = this.arrangement();
        double[] mouse = this.mouse();
        this.appeared.frame(now);
        double growthBorya = this.appeared.borya(now);
        for (Place m : L.place2()) {
            this.shift.put(m.branch().id(), this.appeared.mug(m.branch().id(), now, m.x(), m.y(), L.cx(), L.footY(), L.K() * growthBorya, this.gaze.body()));
        }
        if (!this.behindUs) {
            this.promotion.frame(now, this::oldIcon);
        }
        this.lockFear(now);
        for (Place m : L.place2()) {
            boolean above;
            SkillHover h = this.aim.get(m.branch().id());
            boolean bl = above = !this.hidden(m) && this.aboveBranch(m, h, mouse[0], mouse[1]);
            if (SkillsScreen.locked(m.branch().id())) {
                if (above && !Boolean.TRUE.equals(this.aboveLocked.get(m.branch().id()))) {
                    h.twitch = now;
                    SkillSounds.sound(SoundEvents.BLOCK_CHEST_LOCKED, 0.35, 1.0);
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
        MatrixStack pose = context;
        pose.push();
        pose.scale((float)this.f, (float)this.f, 1.0f);
        int lightN = (int)Math.round(46.0 * L.K());
        SkillArt.sprite(context, McFriend.id("skills/glow"), L.cx() - lightN, (int)Math.round((double)L.footY() - 14.0 * L.K()) - lightN, 2 * lightN, 2 * lightN);
        int trW = (int)Math.round(20.0 * L.K() * growthBorya);
        int trH = Math.max(2, (int)Math.round(4.4 * L.K() * growthBorya));
        if (trW >= 2) {
            SkillArt.sprite(context, McFriend.id("skills/shadow"), L.cx() - trW / 2, L.footY() - trH / 2, trW, trH);
        }
        for (Place m : L.place2()) {
            this.particle(pose, m, now);
        }
        for (Place m : L.place2()) {
            this.mug(context, m, now);
        }
        this.client.getBufferBuilders().getEntityVertexConsumers().draw();
        for (Place m : L.place2()) {
            this.icon(pose, m, now, mouse);
        }
        for (Place m : L.place2()) {
            this.lockOnPrepMug(context, m, now);
        }
        for (Place m : L.place2()) {
            this.heartAndStars(pose, m, now);
        }
        pose.push();
        pose.translate(0.0f, 0.0f, 300.0f);
        for (Place m : L.place2()) {
            this.label(context, m, now);
        }
        int titleX = (this.W - SkillPanel.PLAQUE_W) / 2;
        SkillPanel.plaque(context, titleX, 4, 1.0f);
        drawCenteredText(context, this.textRenderer, this.title, titleX + SkillPanel.PLAQUE_W / 2, 13, 0xFFFFFF);
        int bx = this.doneX();
        int by = this.doneY();
        boolean locked2 = this.locked2();
        RenderSystem.enableTexture();
        SkillPanel.plaque(context, bx, by, locked2 ? 0.55f : 1.0f);
        drawCenteredText(context, this.textRenderer, ScreenTexts.DONE, bx + SkillPanel.PLAQUE_W / 2, by + 9, locked2 ? 0xA0A0A0 : 0xFFFFFF);
        pose.pop();
        pose.pop();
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
            if (mouse[0] >= (double)bx && mouse[0] < (double)(bx + SkillPanel.PLAQUE_W) && mouse[1] >= (double)by && mouse[1] < (double)(by + SkillPanel.PLAQUE_H)) {
                if (this.locked2()) {
                    return true;
                }
                this.client.getSoundManager().play((SoundInstance)PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, (float)1.0f));
                this.onClose();
                return true;
            }
            if (!this.locked2()) {
                Branches.Branch window;
                if (Boolean.TRUE.equals(this.above.get("fight")) && OpenSkills.fight() && !this.darker(this.aim.get("fight"))) {
                    this.behindUs = true;
                    this.client.openScreen((Screen)new FightScreen(this));
                    return true;
                }
                if (Boolean.TRUE.equals(this.above.get("mine")) && !SkillsScreen.locked("mine") && !this.darker(this.aim.get("mine"))) {
                    this.behindUs = true;
                    this.client.openScreen((Screen)new MineScreen(this));
                    return true;
                }
                Branches.Branch branch = window = Boolean.TRUE.equals(this.above.get("borya")) ? Branches.BORYA : null;
                if (window == null) {
                    for (SkillBranches.Branch in : SkillBranches.ALL) {
                        if ((BuildingProgress.BRANCH.equals(in.id()) || BranchPoints.own2(in.id()))
                            && Boolean.TRUE.equals(this.above.get(in.id()))
                            && !SkillsScreen.locked(in.id())
                            && !this.darker(this.aim.get(in.id()))) {
                            window = BuildingProgress.BRANCH.equals(in.id()) ? Branches.BUILDING : SkillsScreen.branchFor(in);
                            break;
                        }
                    }
                }
                if (window != null) {
                    this.client.getSoundManager().play((SoundInstance)PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, (float)1.0f));
                    this.behindUs = true;
                    this.client.openScreen((Screen)new BranchScreen(this, window));
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private long[] shake(SkillHover h, long now) {
        long[] tr = this.shake.computeIfAbsent(h.branch.id(), k -> new long[3]);
        if (now >= h.shakeTo) {
            tr[1] = 0L;
            tr[0] = 0L;
        } else if (now >= tr[2] || tr[2] - now > 17L) {
            tr[0] = Math.round(SkillSounds.rand(-1.0, 1.0));
            tr[1] = Math.round(SkillSounds.rand(-1.0, 1.0));
            tr[2] = now + 17L;
        }
        return tr;
    }

    private boolean hidden(Place m) {
        double[] d3 = this.shift.get(m.branch().id());
        return d3 != null && d3[2] != 0.0;
    }

    private void mug(MatrixStack g, Place m, long now) {
        if (this.hidden(m)) {
            return;
        }
        double[] d3 = this.shift.get(m.branch().id());
        g.push();
        g.translate(this.alongPoint((double)m.x() + d3[0]) - (float)m.x(), this.alongPoint((double)m.y() + d3[1]) - (float)m.y(), 0.0f);
        this.mugOnPrepPlace(g, m, now);
        g.pop();
    }

    private void mugOnPrepPlace(MatrixStack g, Place m, long now) {
        SkillArt.Texture tr3;
        SkillBranches.Branch in = m.branch();
        SkillHover h = this.aim.get(in.id());
        boolean above = this.above.get(in.id());
        int growth = h.growth(above);
        long[] tr = this.shake(h, now);
        int x0 = m.x() - 24 + (int)tr[0];
        int y0 = m.y() - 24 + (int)tr[1];
        for (Point tr2 : RING_SHAPE.get(growth)) {
            int color2 = tr2.edge() ? (above ? -1 : -1728053248) : (tr2.share2() < SkillsScreen.experience(in) ? 0xFF000000 | in.color2() : 0x6B000000);
            fill(g, x0 + tr2.x(), y0 + tr2.y(), x0 + tr2.x() + 1, y0 + tr2.y() + 1, color2);
        }
        boolean darker = this.darker(h);
        String background = BuildingProgress.BRANCH.equals(in.id()) ? "borya" : in.id();
        String locket = background + "_" + h.saw() + "_" + growth;
        if (darker || this.breaks(h, now)) {
            this.locketFear(g, locket, x0, y0, darker, SkillsScreen.pop(h, now), SkillsScreen.white(h, now));
        } else {
            SkillArt.sprite(g, McFriend.id("skills/" + locket), x0, y0, 48, 48);
        }
        if (h.pov != null && !h.pov.smashed && now - h.pov.t0 < 690L && (tr3 = this.cracksCircle(in.id(), h.pov.old, growth, SkillsScreen.stageCracks(now - h.pov.t0))) != null) {
            SkillArt.quadMultiply(g.peek().getModel(), tr3, x0, y0, x0 + 48, y0 + 48);
        }
        drawCenteredText(g, this.textRenderer, in.name(), m.x(), m.y() + 15 + 7, above ? 0xFFFF55 : (darker ? 0x8A8A8A : 0xFFFFFF));
        if (SkillsScreen.locked(in.id()) && Boolean.TRUE.equals(this.aboveLocked.get(in.id()))) {
            drawCenteredText(g, this.textRenderer, Language.tr("Откроется позже"), m.x(), m.y() + 15 + 18, 0xAAAAAA);
        }
    }

    private void label(MatrixStack g, Place m, long now) {
        if (this.hidden(m)) {
            return;
        }
        double[] d3 = this.shift.get(m.branch().id());
        g.push();
        g.translate(this.alongPoint((double)m.x() + d3[0]) - (float)m.x(), this.alongPoint((double)m.y() + d3[1]) - (float)m.y(), 0.0f);
        this.labelOnPrepPlace(g, m, now);
        g.pop();
    }

    private void labelOnPrepPlace(MatrixStack g, Place m, long now) {
        SkillBranches.Branch in = m.branch();
        SkillHover h = this.aim.get(in.id());
        if (SkillsScreen.locked(in.id())) {
            return;
        }
        String ls = String.valueOf(SkillsScreen.levelN(in));
        int bw = this.textRenderer.getWidth(ls) + 5;
        int bx = m.x() + 5;
        int by = m.y() + 6;
        fill(g, bx - 1, by - 1, bx + bw + 1, by + 11, 0xFF000000 | in.color2());
        fill(g, bx, by, bx + bw, by + 10, -15987698);
        drawStringWithShadow(g, this.textRenderer, ls, bx + 3, by + 1, 8453920);
        if (SkillsScreen.points(in) > 0) {
            int hop = Math.sin((double)now / 260.0) > 0.0 ? -1 : 0;
            SkillArt.sprite(g, McFriend.id("skills/plus"), m.x() - 4, m.y() - 15 - 13 - h.growth(this.above.get(in.id())) + hop, 8, 8);
        }
    }

    static boolean locked(String id) {
        if ("mine".equals(id)) {
            return !OpenSkills.mine();
        }
        if ("garden".equals(id)) {
            return !OpenSkills.garden();
        }
        if ("herd".equals(id)) {
            return !OpenSkills.husbandry();
        }
        if (BuildingProgress.BRANCH.equals(id)) {
            return !HomeSkillNetwork.learned(BoryaSkills.BUILD_UNLOCK);
        }
        if ("friend".equals(id)) {
            return true;
        }
        return false;
    }

    private static Branches.Branch branchFor(SkillBranches.Branch in) {
        List<Branches.Node> node = new ArrayList<Branches.Node>();
        List<String> codes = BranchPerks.orderly(in.id());
        int st = 0;
        for (SkillBranches.Tier with : in.step()) {
            ++st;
            String id = st <= codes.size() ? codes.get(st - 1) : with.icon();
            ItemStack icon = ItemStack.EMPTY;
            if (!with.sprite()) {
                Identifier rl = Identifier.tryParse((String)with.icon());
                if (rl != null && Registry.ITEM.containsId(rl)) {
                    Item object = (Item)Registry.ITEM.get(rl);
                    icon = new ItemStack((ItemConvertible)object);
                }
            }
            if (icon.isEmpty()) {
                icon = new ItemStack((ItemConvertible)Items.BOOK);
            }
            if (with.shine()) {
                icon.addEnchantment(Enchantments.UNBREAKING, 1);
            }
            node.add(new Branches.Node(id, 0, st, Branches.Kind.MAY, icon, 0.0f, 0.0f, -11.0f, 13.0f, List.of(), true, Branches.Sign.NOTHING, SkillsScreen.nameStepBranch(in.id(), st), SkillsScreen.descriptionStepBranch(in.id(), st)));
        }
        return new Branches.Branch(in.id(), in.name(), McFriend.id("textures/gui/skills/branch_borya.png"), List.copyOf(node), List.of(in.name(), Language.tr("Ступень 1"), Language.tr("Ступень 2"), Language.tr("Ступень 3")), Set.of());
    }

    private static String nameStepBranch(String branch, int st) {
        if (OpenSkills.GARDEN.equals(branch)) {
            if (st == 1) return "Первые грядки";
            if (st == 2) return "Умелая мотыга";
            if (st == 3) return "Проворные руки";
            if (st == 4) return "Бережливый посев";
            return "Мастер садоводства";
        }
        if (OpenSkills.HERD.equals(branch)) {
            if (st == 1) return "Добрый пастух";
            if (st == 2) return "Заботливые ножницы";
            if (st == 3) return "Полный загон";
            if (st == 4) return "Щедрый приплод";
            return "Повелитель стада";
        }
        return Language.tr("Ступень ") + st;
    }

    private static String descriptionStepBranch(String branch, int st) {
        if (OpenSkills.GARDEN.equals(branch)) {
            if (st == 1) return "Боря собирает спелый урожай, арбузы, тыквы и тростник, а также сажает семена на пашню. Радиус 6 блоков.";
            if (st == 2) return "Боря вскапывает увлажнённую землю мотыгой рядом с водой и грядками. Радиус 7 блоков, серия 5 действий.";
            if (st == 3) return "Боря быстрее работает на грядках и реже отдыхает. Радиус 8 блоков, серия 6 действий.";
            if (st == 4) return "С вероятностью 30 % Боря не тратит семя при посадке. Радиус 9 блоков, серия 7 действий.";
            return "Экономия семян растёт до 50 %, а пауза между работами минимальна. Радиус 10 блоков, серия 8 действий.";
        }
        if (OpenSkills.HERD.equals(branch)) {
            if (st == 1) return "Боря кормит животных подходящим кормом и сводит пары. Радиус 10 блоков.";
            if (st == 2) return "Боря стрижёт нестриженых овец ножницами и подбирает шерсть. Радиус 12 блоков.";
            if (st == 3) return "Боря кормит больше пар за раз и работает проворнее. Радиус 14 блоков.";
            if (st == 4) return "Ещё больше пар за заход и 35 % шанс сберечь корм. Радиус 16 блоков.";
            return "Пауза между кормлениями на 20 % короче, максимальный радиус 18 блоков.";
        }
        return Language.tr("Прокачка Бори. Уровень ") + st + ".";
    }

    private static int levelN(SkillBranches.Branch in) {
        if (BuildingProgress.BRANCH.equals(in.id())) return HomeSkillNetwork.buildingEarned();
        if ("fight".equals(in.id())) return FightProgress.levelN();
        if ("mine".equals(in.id())) return MineProgress.levelN();
        if ("borya".equals(in.id())) return BoryaProgress.earned();
        if ("garden".equals(in.id()) || "herd".equals(in.id())) return BranchPoints.earned(in.id());
        return 0;
    }

    private static float experience(SkillBranches.Branch in) {
        if (BuildingProgress.BRANCH.equals(in.id())) return HomeSkillNetwork.buildingEarned() / (float)BuildingProgress.MAX_POINTS;
        if ("fight".equals(in.id())) return FightProgress.share2();
        if ("mine".equals(in.id())) return MineProgress.share2();
        if ("borya".equals(in.id())) return BoryaProgress.share2();
        if ("garden".equals(in.id()) || "herd".equals(in.id())) return (float)BranchPoints.earned(in.id()) / 5.0f;
        return 0.0f;
    }

    private static int points(SkillBranches.Branch in) {
        if (BuildingProgress.BRANCH.equals(in.id())) return HomeSkillNetwork.buildingPoints();
        if ("fight".equals(in.id())) return FightProgress.points();
        if ("mine".equals(in.id())) return MineProgress.points();
        if ("borya".equals(in.id())) return BoryaProgress.points();
        if ("garden".equals(in.id()) || "herd".equals(in.id())) return BranchPoints.points(in.id());
        return 0;
    }

    private SkillArt.Picture pictureIcon(SkillBranches.Tier with, int tier) {
        if (!with.sprite()) {
            return this.art.picture2(new Identifier((String)("textures/item/" + with.texture2() + ".png")));
        }
        if (with.icon().startsWith("face_")) {
            return this.muzzle(tier, false);
        }
        return this.art.picture2(McFriend.id("textures/gui/sprites/skills/" + with.icon() + ".png"));
    }

    private SkillArt.Picture muzzle(int tier, boolean onlyCollar) {
        return this.muzzle2.computeIfAbsent(tier + (onlyCollar ? "о" : ""), k -> {
            SkillArt.Picture hide = this.art.picture2(McFriend.id("textures/entity/borya/black.png"));
            if (hide == null) {
                return null;
            }
            return new SkillArt.Picture(64, 64, BoryaFace.sketch(hide.p(), hide.w(), tier, new double[2][2], 0.0, onlyCollar));
        });
    }

    private SkillArt.Texture iconAlongPoint(String key, SkillArt.Picture toward) {
        return toward == null ? null : this.art.texture2(key + "|т", toward, 1, 0, false);
    }

    private SkillArt.Texture iconLarge(String key, SkillArt.Picture toward) {
        return toward == null ? null : this.art.texture2(key + "|к", toward, Math.max(1, 128 / toward.w()), 8, true);
    }

    private void icon(MatrixStack pose, Place m, long now, double[] mouse) {
        if (this.hidden(m)) {
            return;
        }
        double[] d3 = this.shift.get(m.branch().id());
        this.iconDx = d3[0];
        this.iconDy = d3[1];
        pose.push();
        pose.translate((float)d3[0], (float)d3[1], 0.0f);
        double pop = SkillsScreen.pop(this.aim.get(m.branch().id()), now);
        if (pop != 1.0) {
            pose.translate((float)m.x(), (float)m.y(), 0.0f);
            pose.scale((float)pop, (float)pop, 1.0f);
            pose.translate((float)(-m.x()), (float)(-m.y()), 0.0f);
        }
        this.iconOnPrepPlace(pose, m, now, mouse);
        pose.pop();
    }

    private void iconOnPrepPlace(MatrixStack pose, Place m, long now, double[] mouse) {
        SkillArt.Texture shadow;
        SkillArt.Texture tr;
        SkillArt.Texture so;
        boolean smooth;
        double SHIVER;
        boolean muzzlePov;
        long tP;
        SkillBranches.Branch in = m.branch();
        SkillHover h = this.aim.get(in.id());
        boolean above = this.above.get(in.id());
        int tier = h.saw();
        SkillBranches.Tier with = in.step().get(tier - 1);
        double f = h.f(above);
        SkillHover.LevelUp pov = h.pov;
        long l = tP = pov == null ? 0x1FFFFFFFFFFFFFFFL : now - pov.t0;
        if (h.fight && this.clip != null && pov == null && this.swordClip(pose, m, h, with, tier, above, now)) {
            this.shardAndFlash(pose, m, h, now);
            return;
        }
        boolean CRACKLE = pov != null && tP < 690L;
        double appear = pov != null && !CRACKLE ? Math.min(1.0, (double)(tP - 690L) / 420.0) : 1.0;
        boolean bl = muzzlePov = h.muzzle && pov != null && (CRACKLE || appear < 1.0);
        double scale = muzzlePov ? (CRACKLE ? 1.0 : 1.0 - 0.25 * Math.pow(1.0 - appear, 3.0) + 0.3 * Math.sin(Math.PI * appear) * (1.0 - appear)) : (appear < 1.0 ? Math.max(0.0, SkillHover.withFlight(appear)) : 1.0);
        double d = SHIVER = CRACKLE ? 1.6 * (double)tP / 690.0 : 0.0;
        double eyelidPov = !muzzlePov ? 0.0 : (CRACKLE ? 0.6 * SkillHover.smooth((double)tP / 690.0) : (appear < 0.3 ? 1.0 : 0.0));
        double sx0 = with.dx();
        double sy0 = with.dy();
        if (muzzlePov && !CRACKLE) {
            SkillBranches.Tier was = in.step().get(pov.old - 1);
            double q = SkillHover.smooth(appear);
            sx0 = (double)was.dx() + (sx0 - (double)was.dx()) * q;
            sy0 = (double)was.dy() + (sy0 - (double)was.dy()) * q;
        }
        double sx = SHIVER > 0.0 ? sx0 + (double)SkillSounds.rand(-SHIVER, SHIVER) : sx0;
        double sy = SHIVER > 0.0 ? sy0 + (double)SkillSounds.rand(-SHIVER, SHIVER) : sy0;
        double pr = h.drag(above, now);
        double bt = h.beat(above, now);
        double kk = (1.0 + h.n2.drag() * pr) * (1.0 + 0.16 * bt);
        double cx = (double)m.x() + sx;
        double cy = (double)m.y() + sy - 1.5 * f + 1.5 * pr;
        double z = 32.0 * (1.0 + (double)0.3f * f) * scale * kk;
        double zTr = 32.0 * (1.0 + 0.1 * f) * scale;
        double shift = 2.0 + 2.0 * f;
        double sec = (double)now / 1000.0 * h.n2.speedWiggle();
        double STRENGTH = h.n2.strengthWiggle() * f;
        double wx = (double)1.2f * STRENGTH * SkillHover.noise(sec, 1.37);
        double wy = (double)1.2f * STRENGTH * SkillHover.noise(sec, 2.71);
        double dt = h.iconWas == Long.MIN_VALUE ? 0.0 : (double)Math.min(100L, now - h.iconWas);
        h.iconWas = now;
        h.cornerPickaxe = above ? h.cornerHit(now) : h.cornerPickaxe * Math.pow(0.8, dt * 60.0 / 1000.0);
        double wr = WIGGLE_TURNS * STRENGTH * SkillHover.noise(sec, 5.19) + h.cornerPickaxe;
        double r2 = 1.0 + (double)0.3f * f;
        double ox = h.hit || h.fight ? -10.0 * r2 : 0.0;
        double oy = h.hit || h.fight ? 13.0 * r2 : 0.0;
        boolean bl2 = smooth = f > 0.001 || Math.abs(h.cornerPickaxe) > 0.001 || bt > 0.001 || pov != null;
        if (CRACKLE && !muzzlePov) {
            SkillBranches.Tier was = in.step().get(pov.old - 1);
            SkillArt.Picture OLD = this.pictureIcon(was, pov.old);
            tr = so = this.cracksIcon(in.id(), in.id() + pov.old, OLD, SkillsScreen.stageCracks(tP));
            shadow = this.iconLarge(in.id() + pov.old, OLD);
        } else if (h.muzzle) {
            boolean alive;
            int faceSkin = muzzlePov ? 1 : tier;
            double eyelid = Math.max(h.aliveMuzzle(above, mouse[0], mouse[1], (double)m.x() + this.iconDx + sx, (double)m.y() + this.iconDy + sy, f, now), eyelidPov);
            boolean bl3 = alive = eyelid != 0.0 || h.mzr[0][0] != 0.0 || h.mzr[0][1] != 0.0 || h.mzr[1][0] != 0.0 || h.mzr[1][1] != 0.0;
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
        if (tr == null || so == null || shadow == null) {
            return;
        }
        if (!smooth) {
            float X = this.alongPoint(cx);
            float Y = this.alongPoint(cy);
            float XTr = this.alongPoint((double)m.x() + sx + 2.0);
            float YTr = this.alongPoint((double)m.y() + sy + 2.0);
            Matrix4f base = pose.peek().getModel();
            SkillArt.quad(base, tr, XTr - 16.0f, YTr - 16.0f, XTr + 16.0f, YTr + 16.0f, 0.0f, 0.0f, 0.0f, 0.6f, false);
            SkillArt.quad(base, tr, X - 16.0f, Y - 16.0f, X + 16.0f, Y + 16.0f, 1.0f, 1.0f, 1.0f, 1.0f, false);
            if (with.shine() && !this.darker(h)) {
                this.shine(base, h, with, tier, X - 16.0f, Y - 16.0f, X + 16.0f, Y + 16.0f, now);
            }
            this.shardAndFlash(pose, m, h, now);
            return;
        }
        float tn = (float)(0.6 - 0.15 * f);
        this.turns(pose, shadow, (double)m.x() + sx + wx + shift, (double)m.y() + sy + wy + shift, zTr, wr, ox * zTr / Math.max(z, 1.0E-6), oy * zTr / Math.max(z, 1.0E-6), 0.0f, 0.0f, 0.0f, tn);
        double X = cx + wx;
        double Y = cy + wy;
        if (z > 0.0) {
            this.turns(pose, so, X, Y, z, wr, ox, oy, 1.0f, 1.0f, 1.0f, 1.0f);
            if (muzzlePov) {
                this.collarPromotion(pose, h, tP, X, Y, z, wr);
            } else if (with.shine() && !CRACKLE && !this.darker(h)) {
                pose.push();
                pose.translate((float)(X + ox), (float)(Y + oy), 0.0f);
                pose.multiply(Vec3f.POSITIVE_Z.getRadialQuaternion((float)wr));
                this.shine(pose.peek().getModel(), h, with, tier, (float)(-z / 2.0 - ox), (float)(-z / 2.0 - oy), (float)(z / 2.0 - ox), (float)(z / 2.0 - oy), now);
                pose.pop();
            }
        }
        this.shardAndFlash(pose, m, h, now);
    }

    private static int stageCracks(long tP) {
        return (int)Math.max(0.0, Math.min(9.0, Math.floor(10.0 * (double)tP / 690.0)));
    }

    private SkillArt.Picture oldIcon(SkillHover h) {
        int old = h.pov.old;
        return h.muzzle ? this.muzzle(old, true) : this.pictureIcon(h.branch.step().get(old - 1), old);
    }

    private SkillArt.Texture cracksIcon(String id, String key, SkillArt.Picture icon, int stage) {
        SkillArt.Picture st = this.stage(stage);
        if (icon == null || st == null) {
            return null;
        }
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
    }

    private SkillArt.Texture cracksCircle(String id, int old, int growth, int stage) {
        SkillArt.Picture st = this.stage(stage);
        SkillArt.Picture locket = this.art.picture2(McFriend.id("textures/gui/sprites/skills/" + id + "_" + old + "_" + growth + ".png"));
        if (st == null || locket == null) {
            return null;
        }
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
    }

    private void collarPromotion(MatrixStack pose, SkillHover h, long tP, double X, double Y, double z, double wr) {
        SkillArt.Texture tr;
        SkillHover.LevelUp p = h.pov;
        double scale = 1.0;
        if (tP < 690L) {
            if (p.old < 2) {
                return;
            }
            tr = this.cracksIcon("borya", "ошейник" + p.old, this.muzzle(p.old, true), SkillsScreen.stageCracks(tP));
        } else {
            tr = this.collar(p.in);
            scale = Math.max(0.0, SkillHover.withFlight(Math.min(1.0, (double)(tP - 690L) / 420.0)));
        }
        if (tr == null) {
            return;
        }
        double ox = 0.0 * z;
        double oy = 0.359375 * z;
        pose.push();
        pose.translate((float)X, (float)Y, 0.0f);
        pose.multiply(Vec3f.POSITIVE_Z.getRadialQuaternion((float)wr));
        pose.translate((float)ox, (float)oy, 0.0f);
        pose.scale((float)scale, (float)scale, 1.0f);
        SkillArt.quad(pose.peek().getModel(), tr, (float)(-z / 2.0 - ox), (float)(-z / 2.0 - oy), (float)(z / 2.0 - ox), (float)(z / 2.0 - oy), 1.0f, 1.0f, 1.0f, 1.0f, false);
        pose.pop();
    }

    private void shardAndFlash(MatrixStack pose, Place m, SkillHover h, long now) {
        List<double[]> shard;
        Matrix4f base = pose.peek().getModel();
        if (h.pov != null && h.pov.smashed) {
            double t = now - h.pov.t0 - 690L;
            SkillArt.Texture in = this.flared();
            if (t >= 0.0 && t < 260.0 && in != null) {
                float a = (float)(0.8 * (1.0 - t / 260.0));
                float r = 18.5f;
                SkillArt.quad(base, in, (float)m.x() - r, (float)m.y() - r, (float)m.x() + r, (float)m.y() + r, a, a, a, a, false);
            }
        }
        SkillArt.Texture white2 = (shard = h.shardFrame(now)).isEmpty() ? null : this.white2();
        for (double[] o : shard) {
            float a = (float)o[2];
            int c = (int)o[3];
            float x = this.alongPoint((double)m.x() + o[0]);
            float y = this.alongPoint((double)m.y() + o[1]);
            SkillArt.quad(base, white2, x, y, x + 2.0f, y + 2.0f, (float)(c >> 16 & 0xFF) / 255.0f * a, (float)(c >> 8 & 0xFF) / 255.0f * a, (float)(c & 0xFF) / 255.0f * a, a, false);
        }
    }

    private void turns(MatrixStack pose, SkillArt.Texture tr, double x, double y, double z, double corner2, double ox, double oy, float r, float g, float b, float a) {
        pose.push();
        pose.translate((float)(x + ox), (float)(y + oy), 0.0f);
        pose.multiply(Vec3f.POSITIVE_Z.getRadialQuaternion((float)corner2));
        float h = (float)(z / 2.0);
        SkillArt.quad(pose.peek().getModel(), tr, (float)((double)(-h) - ox), (float)((double)(-h) - oy), (float)((double)h - ox), (float)((double)h - oy), r * a, g * a, b * a, a, false);
        pose.pop();
    }

    private boolean aliveMuzzle(int tier, double[][] zr, double eyelid) {
        String key = BoryaFace.key(tier, zr, eyelid);
        if (!key.equals(this.aliveKey)) {
            SkillArt.Picture hide = this.art.picture2(McFriend.id("textures/entity/borya/black.png"));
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
        String key;
        boolean[] mask;
        if (this.textureShine == null) {
            SkillArt.Picture tr = this.art.picture2(new Identifier((String)"textures/misc/enchanted_glint_item.png"));
            if (tr == null || tr.w() != tr.h()) {
                return;
            }
            this.textureShine = SkillArt.underReadyShine(tr);
            this.sizeShine = tr.w();
        }
        if ((mask = this.mask.computeIfAbsent(key = h.branch.id() + tier, k -> {
            SkillArt.Picture toward = h.muzzle ? this.muzzle(tier, true) : this.pictureIcon(with, tier);
            return toward == null ? null : SkillArt.mask32(toward);
        })) == null) {
            return;
        }
        SkillArt.shine(this.textureShine, this.sizeShine, mask, (float[])(with.gold() ? GOLD_SHINE : null), now, this.pixelsShine);
        SkillArt.Picture frame = new SkillArt.Picture(32, 32, this.pixelsShine);
        SkillArt.Texture tr = this.shine2.get(h.branch.id());
        if (tr == null) {
            tr = this.art.newName(frame, 1, 0, false);
            this.shine2.put(h.branch.id(), tr);
        } else {
            this.art.flood(tr, frame, 1, 0, false);
        }
        SkillArt.quad(m, tr, x0, y0, x1, y1, 1.0f, 1.0f, 1.0f, 1.0f, true);
    }

    private static double[] calmSword(Place m, SkillBranches.Tier with) {
        double x = (float)m.x() + with.dx();
        double y = (float)m.y() + with.dy();
        return new double[]{x - 16.0, y - 16.0, x + 16.0, y - 16.0, x - 16.0, y + 16.0};
    }

    private static Matrix4f alongCorner(Matrix4f base, double[] tr, double dx, double dy) {
        double ux = tr[2] - tr[0];
        double uy = tr[3] - tr[1];
        double vx = tr[4] - tr[0];
        double vy = tr[5] - tr[1];
        double su = Math.hypot(ux, uy);
        double a = Math.atan2(uy, ux);
        double sv = su < 1.0E-9 ? 0.0 : (ux * vy - uy * vx) / su;
        Matrix4f m = new Matrix4f((Matrix4f)base);
        m.multiply(Matrix4f.translate((float)(tr[0] + dx), (float)(tr[1] + dy), 0.0f));
        m.multiply(new Quaternion(Vec3f.POSITIVE_Z, (float)a, false));
        m.multiply(Matrix4f.scale((float)su, (float)sv, 1.0f));
        return m;
    }

    private boolean swordClip(MatrixStack pose, Place m, SkillHover h, SkillBranches.Tier with, int tier, boolean above, long now) {
        SkillClip toward = this.clip;
        SkillHover.SwordFrame mk = h.swordFrame(above, now, toward, m.x(), m.y(), SkillsScreen.calmSword(m, with));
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
        Matrix4f base = pose.peek().getModel();
        float shadow = (float)((0.6 - 0.15 * tn) * mk.opacity());
        float p = (float)mk.opacity();
        SkillArt.quad(SkillsScreen.alongCorner(base, tr, sd, sd), so, 0.0f, 0.0f, 1.0f, 1.0f, 0.0f, 0.0f, 0.0f, shadow, false);
        if (toward.under) {
            this.effectClip(base, m, h, now);
        }
        Matrix4f mm = SkillsScreen.alongCorner(base, tr, 0.0, 0.0);
        SkillArt.quad(mm, so, 0.0f, 0.0f, 1.0f, 1.0f, p, p, p, p, false);
        if (with.shine() && !darker) {
            this.shine(mm, h, with, tier, 0.0f, 0.0f, 1.0f, 1.0f, now);
        }
        return true;
    }

    private void effectClip(Matrix4f base, Place m, SkillHover h, long now) {
        if (h.clipBegan == Long.MIN_VALUE || h.clipBack || !h.slash) {
            return;
        }
        SkillClip toward = this.clip;
        int i = h.frameClip(now, toward);
        if (i < 0 || i >= toward.frame || !toward.effect[i]) {
            return;
        }
        SkillArt.Texture tr = this.slash(i);
        if (tr != null) {
            SkillArt.quad(base, tr, (float)m.x() + toward.ex, (float)m.y() + toward.ey, (float)m.x() + toward.ex + toward.ew, (float)m.y() + toward.ey + toward.eh, 1.0f, 1.0f, 1.0f, 1.0f, false);
        }
        h.effectFrame = now;
    }

    private void lockFear(long now) {
        SkillHover h = this.aim.get("fight");
        if (h == null) {
            return;
        }
        if (!OpenSkills.fight()) {
            FightProgress.lockBroke(false);
            h.lock = SkillHover.Lock.LOCKED;
            h.broke = Long.MIN_VALUE;
            return;
        }
        if (h.broke != Long.MIN_VALUE && !FightProgress.lockBroke()) {
            FightProgress.lockBroke(true);
        }
        if (FightProgress.lockBroke()) {
            h.lock = SkillHover.Lock.NO;
            return;
        }
        h.lock = SkillHover.Lock.BREAKS;
        if (!h.self && h.clipBegan == Long.MIN_VALUE && !h.clipBack && h.pov == null && this.clip != null && !this.promotion.occupied() && this.appeared.gettingUp(now)) {
            h.clipSelf(now);
        }
    }

    private boolean darker(SkillHover h) {
        return h.fight && h.lock != SkillHover.Lock.NO && h.broke == Long.MIN_VALUE || SkillsScreen.locked(h.branch.id());
    }

    private boolean breaks(SkillHover h, long now) {
        return h.fight && h.broke != Long.MIN_VALUE && now - h.broke < 900L;
    }

    private static double pop(SkillHover h, long now) {
        if (h == null || !h.fight || h.broke == Long.MIN_VALUE) {
            return 1.0;
        }
        double τ = now - h.broke;
        double p = τ < 70.0 ? 1.0 + 0.16 * (1.0 - Math.pow(1.0 - τ / 70.0, 2.0)) : 1.0 + FightScreen.swingIdle((τ - 70.0) / 1000.0, 0.16, 9.0, 24.1660973353061);
        return Math.abs(p - 1.0) < 0.004 ? 1.0 : p;
    }

    private static double white(SkillHover h, long now) {
        if (h == null || !h.fight || h.broke == Long.MIN_VALUE) {
            return 0.0;
        }
        double τ = now - h.broke;
        return τ < 260.0 ? 0.9 * Math.pow(1.0 - τ / 260.0, 2.0) : 0.0;
    }

    private void locketFear(MatrixStack g, String name, int x0, int y0, boolean darker, double pop, double white) {
        SkillArt.Picture toward = this.art.picture2(McFriend.id("textures/gui/sprites/skills/" + name + ".png"));
        if (toward == null) {
            return;
        }
        SkillArt.Texture tr = darker ? this.art.texture2(name + "|тёмный", this.dimmer.computeIfAbsent(name, i2 -> SkillArt.dimmer(toward, 0.45, 0.35)), 1, 0, false) : this.art.texture2(name + "|т", toward, 1, 0, false);
        MatrixStack pose = g;
        pose.push();
        float cx = (float)x0 + 24.0f;
        float cy = (float)y0 + 24.0f;
        pose.translate(cx, cy, 0.0f);
        pose.scale((float)pop, (float)pop, 1.0f);
        pose.translate(-cx, -cy, 0.0f);
        SkillArt.quad(pose.peek().getModel(), tr, (float)x0, (float)y0, (float)(x0 + 48), (float)(y0 + 48), 1.0f, 1.0f, 1.0f, 1.0f, false);
        if (white > 0.0) {
            SkillArt.Texture b = this.art.texture2(name + "|белый", SkillArt.white2(toward), 1, 0, false);
            float a = (float)white;
            SkillArt.quad(pose.peek().getModel(), b, (float)x0, (float)y0, (float)(x0 + 48), (float)(y0 + 48), a, a, a, a, false);
        }
        pose.pop();
    }

    private SkillArt.Picture darkerIcon(SkillBranches.Tier with, int tier) {
        SkillArt.Picture toward = this.pictureIcon(with, tier);
        return toward == null ? null : this.dimmer.computeIfAbsent("значок" + with.icon() + tier, i2 -> SkillArt.dimmer(toward, 0.45, 0.45));
    }

    private void lockOnPrepMug(MatrixStack g, Place m, long now) {
        SkillHover h = this.aim.get(m.branch().id());
        boolean lock = this.darker(h);
        boolean breaks = this.breaks(h, now);
        if (!lock && !breaks || this.hidden(m)) {
            return;
        }
        double[] d3 = this.shift.get(m.branch().id());
        MatrixStack pose = g;
        pose.push();
        pose.translate(this.alongPoint((double)m.x() + d3[0]) - (float)m.x(), this.alongPoint((double)m.y() + d3[1]) - (float)m.y(), 0.0f);
        int cx = m.x();
        int cy = m.y();
        this.client.getBufferBuilders().getEntityVertexConsumers().draw();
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
            RenderSystem.color4f((float)0.0f, (float)0.0f, (float)0.0f, (float)0.7f);
            SkillArt.sprite(g, LOCK, cx - 4 + dx, cy - 6 + dy, 10, 14);
            RenderSystem.color4f((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            SkillArt.sprite(g, LOCK, cx - 5 + dx, cy - 7 + dy, 10, 14);
        }
        if (breaks) {
            double τIn = now - h.broke;
            double τ = τIn / 1000.0;
            RenderSystem.color4f((float)1.0f, (float)1.0f, (float)1.0f, (float)((float)(τIn < 600.0 ? 1.0 : Math.max(0.0, 1.0 - (τIn - 600.0) / 300.0))));
            for (double[] o : SHARD_LOCK) {
                pose.push();
                pose.translate(this.alongPoint((double)cx + o[2] + o[4] * τ), this.alongPoint((double)cy + o[3] + o[5] * τ + 450.0 * τ * τ), 0.0f);
                SkillArt.lock(g, LOCK, (int)o[0], (int)o[1], 0, 0);
                pose.pop();
            }
            RenderSystem.color4f((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            SkillArt.Texture white2 = this.white2();
            for (double[] i2 : SPARK_LOCK) {
                if (τIn > i2[4]) continue;
                double q = τIn / i2[4];
                float a = (float)(q < 0.7 ? 1.0 : Math.max(0.0, 1.0 - (q - 0.7) / 0.3));
                float x = this.alongPoint((double)cx + i2[0] + i2[2] * τ);
                float y = this.alongPoint((double)cy + i2[1] + i2[3] * τ + 450.0 * τ * τ);
                int c = (int)i2[6];
                SkillArt.quad(pose.peek().getModel(), white2, x, y, x + (float)i2[5], y + (float)i2[5], (float)(c >> 16 & 0xFF) / 255.0f * a, (float)(c >> 8 & 0xFF) / 255.0f * a, (float)(c & 0xFF) / 255.0f * a, a, false);
            }
        }
        pose.pop();
    }

    private void particle(MatrixStack pose, Place m, long now) {
        SkillHover h = this.aim.get(m.branch().id());
        Matrix4f base = pose.peek().getModel();
        for (SkillHover.Visible in : h.particleFrame(now)) {
            SkillHover.Particle ch = in.ch();
            float a = (float)in.a();
            SkillArt.Texture tr = ch.cube ? this.cube(ch.name) : this.object(ch.name);
            float x = this.alongPoint((double)m.x() + in.x() - 8.0);
            float y = this.alongPoint((double)m.y() + in.y() - 8.0);
            if (tr == null) continue;
            SkillArt.quad(base, tr, x, y, x + 16.0f, y + 16.0f, a, a, a, a, false);
        }
    }

    private void heartAndStars(MatrixStack pose, Place m, long now) {
        List<double[]> star;
        SkillHover h = this.aim.get(m.branch().id());
        Matrix4f base = pose.peek().getModel();
        List<double[]> heart = h.heartFrame(now);
        if (!heart.isEmpty()) {
            SkillArt.Texture tr = this.particleGame("heart");
            for (double[] with : heart) {
                float a = (float)with[2];
                float x = this.alongPoint((double)m.x() + with[0] - 4.0);
                float y = this.alongPoint((double)m.y() + with[1] - 4.0);
                if (tr == null) continue;
                SkillArt.quad(base, tr, x, y, x + 8.0f, y + 8.0f, a, a, a, a, false);
            }
        }
        if (h.fight && this.clip != null && h.clipBegan != Long.MIN_VALUE && h.effectFrame != now) {
            this.effectClip(base, m, h, now);
        }
        if (!(star = h.starFrame(now)).isEmpty()) {
            SkillArt.Texture tr = this.particleGame("critical_hit");
            for (double[] z2 : star) {
                float a = (float)z2[2];
                float x = this.alongPoint((double)m.x() + z2[0] - 4.0);
                float y = this.alongPoint((double)m.y() + z2[1] - 4.0);
                if (tr == null) continue;
                SkillArt.quad(base, tr, x, y, x + 8.0f, y + 8.0f, a, a, a, a, false);
            }
        }
    }

    private BoryaEntity ownBorya() {
        if (this.borya == null && this.client.world != null) {
            this.borya = (BoryaEntity)ModEntities.BORYA.create((World)this.client.world);
            if (this.borya != null) {
                this.borya.eyes().doll(this.doll);
            }
        }
        if (this.borya != null) {
            this.borya.age = (int)(Util.getMeasuringTimeMs() / 50L);
            float body = (float)(180.0 - this.gaze.body());
            float head = (float)(180.0 - this.gaze.head());
            float tilt = (float)(-this.gaze.tilt());
            this.borya.bodyYaw = this.borya.prevBodyYaw = body;
            this.borya.yaw = body;
            this.borya.prevYaw = body;
            this.borya.headYaw = this.borya.prevHeadYaw = head;
            this.borya.pitch = tilt;
            this.borya.prevPitch = tilt;
        }
        return this.borya;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void borya(MatrixStack g, Arrangement L, double growth) {
        BoryaEntity borya = this.ownBorya();
        if (borya == null || L.K() * growth * (double)this.s < 0.05) {
            return;
        }
        float K = (float)L.K();
        float x0 = (float)((double)((float)L.cx() - 13.0f * K) * this.f);
        float x1 = (float)((double)((float)L.cx() + 13.0f * K) * this.f);
        float y0 = (float)((double)((float)L.footY() - 37.0f * K) * this.f);
        float y1 = (float)((double)((float)L.footY() + 3.0f * K) * this.f);
        double scaleGames = this.client.getWindow().getScaleFactor();
        int tw = Math.max(1, (int)Math.ceil((double)(x1 - x0) * scaleGames * 3.0));
        int th = Math.max(1, (int)Math.ceil((double)(y1 - y0) * scaleGames * 3.0));
        if (this.layer2 == null || this.layer2.textureWidth != tw || this.layer2.textureHeight != th) {
            if (this.layer2 != null) {
                this.layer2.delete();
            }
            this.layer2 = new Framebuffer(tw, th, true, MinecraftClient.IS_SYSTEM_MAC);
        }
        this.client.getBufferBuilders().getEntityVertexConsumers().draw();
        this.layer2.setClearColor(0.0f, 0.0f, 0.0f, 0.0f);
        this.layer2.clear(MinecraftClient.IS_SYSTEM_MAC);
        this.layer2.beginWrite(true);
        RenderSystem.matrixMode(GL11.GL_PROJECTION);
        RenderSystem.pushMatrix();
        RenderSystem.loadIdentity();
        RenderSystem.ortho((double)x0, (double)x1, (double)y1, (double)y0, 1000.0, 21000.0);
        RenderSystem.matrixMode(GL11.GL_MODELVIEW);
        RenderSystem.defaultBlendFunc();
        try {
            this.drawPicBorya((float)L.cx() * (float)this.f, (float)L.footY() * (float)this.f, (float)(16.0f * K * growth) * (float)this.f, borya);
        }
        finally {
            this.client.getFramebuffer().beginWrite(true);
            RenderSystem.matrixMode(GL11.GL_PROJECTION);
            RenderSystem.popMatrix();
            RenderSystem.matrixMode(GL11.GL_MODELVIEW);
        }
        RenderSystem.enableTexture();
        RenderSystem.bindTexture((int)this.layer2.getColorAttachment());
        GL30.glGenerateMipmap((int)3553);
        GL11.glTexParameteri((int)3553, (int)10241, (int)9987);
        GL11.glTexParameteri((int)3553, (int)10240, (int)9729);
        RenderSystem.enableBlend();
        RenderSystem.blendFunc((GlStateManager.SrcFactor)GlStateManager.SrcFactor.ONE, (GlStateManager.DstFactor)GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA);
        RenderSystem.bindTexture((int)this.layer2.getColorAttachment());
        g.push();
        g.translate(0.0f, 0.0f, 400.0f);
        Matrix4f m = g.peek().getModel();
        BufferBuilder bb = Tessellator.getInstance().getBuffer();
        bb.begin(7, VertexFormats.POSITION_TEXTURE);
        bb.vertex(m, x0, y0, 0.0f).texture(0.0f, 1.0f).next();
        bb.vertex(m, x0, y1, 0.0f).texture(0.0f, 0.0f).next();
        bb.vertex(m, x1, y1, 0.0f).texture(1.0f, 0.0f).next();
        bb.vertex(m, x1, y0, 0.0f).texture(1.0f, 1.0f).next();
        bb.end();
        BufferRenderer.draw(bb);
        g.pop();
        RenderSystem.defaultBlendFunc();
    }

    private void drawPicBorya(float x, float y, float size, BoryaEntity borya) {
        RenderSystem.pushMatrix();
        RenderSystem.translatef(x, y, 1050.0f);
        RenderSystem.scalef(1.0f, 1.0f, -1.0f);
        MatrixStack stack = new MatrixStack();
        stack.translate(0.0, 0.0, 1000.0);
        stack.scale(size, size, size);
        stack.multiply(Vec3f.POSITIVE_Z.getDegreesQuaternion(180.0f));
        EntityRenderDispatcher dispatcher = this.client.getEntityRenderDispatcher();
        Quaternion old = dispatcher.getRotation().copy();
        dispatcher.setRotation(new Quaternion(0.0f, 0.0f, 0.0f, 1.0f));
        dispatcher.setRenderShadows(false);
        VertexConsumerProvider.Immediate consumers = this.client.getBufferBuilders().getEntityVertexConsumers();
        dispatcher.render(borya, 0.0, 0.0, 0.0, 0.0f, 1.0f, stack, consumers, 0xF000F0);
        consumers.draw();
        dispatcher.setRenderShadows(true);
        dispatcher.setRotation(old);
        RenderSystem.popMatrix();
    }

    public void onDisplayed() {
        this.behindUs = false;
    }

    void release2() {
        this.behindUs = false;
        this.removed();
    }

    public void removed() {
        if (this.behindUs) {
            return;
        }
        if (this.layer2 != null) {
            this.layer2.delete();
            this.layer2 = null;
        }
        if (this.sharp != null) {
            this.sharp.delete();
            this.sharp = null;
        }
        if (this.art != null) {
            this.art.close();
            this.art = null;
        }
        this.aliveToward = null;
        this.aliveTr = null;
        this.aliveKey = null;
        this.shine2.clear();
        this.cracks.clear();
        this.cracksCircle.clear();
        this.cracksKey.clear();
        super.removed();
    }

    static {
        int i;
        WIGGLE_TURNS = Math.toRadians(6.0);
        GOLD_SHINE = new float[]{1.25f, 1.05f, 0.5f};
        RING_SHAPE = List.of(SkillsScreen.ringShape2(0), SkillsScreen.ringShape2(1), SkillsScreen.ringShape2(2));
        LOCK = McFriend.id("container/cartography_table/locked");
        SHARD_LOCK = new ArrayList<double[]>();
        SPARK_LOCK = new ArrayList<double[]>();
        LOCK_CELL = new String[]{".###.", "#####", "##.##", "#####", "#####", "#####", "#####"};
        FightScreen.Case with = new FightScreen.Case(12345.0);
        for (int j = 0; j < 7; ++j) {
            for (i = 0; i < 5; ++i) {
                if (LOCK_CELL[j].charAt(i) != '#') continue;
                double xx = 2 * i;
                double y = 2 * j;
                double dx = xx + 1.0 - 5.0;
                double dy = y + 1.0 - 7.0;
                double len = Math.hypot(dx, dy);
                double sk = 40.0 + 50.0 * with.next();
                len = len == 0.0 ? 1.0 : len;
                SHARD_LOCK.add(new double[]{xx, y, xx - 5.0, y - 7.0, dx / len * sk + 25.0 + (with.next() - 0.5) * 30.0, dy / len * sk * 0.5 - 90.0 - 60.0 * with.next()});
            }
        }
        int[] CV = new int[]{-1, -7859, -3168};
        for (i = 0; i < 12; ++i) {
            double by = (-200.0 + 220.0 * ((double)i + with.next()) / 12.0) * Math.PI / 180.0;
            double sk = 55.0 + 50.0 * with.next();
            SPARK_LOCK.add(new double[]{13.0 * Math.cos(by), 13.0 * Math.sin(by), Math.cos(by) * sk, Math.sin(by) * sk - 50.0 - 60.0 * with.next(), 520.0 + 240.0 * with.next(), with.next() < 0.7 ? 2.0 : 1.0, CV[i % 3]});
        }
    }

    @ClientOnly
    private record Place(SkillBranches.Branch branch, int x, int y) {
    }

    @ClientOnly
    private record Arrangement(double K, int cx, int footY, List<Place> place2) {
    }

    @ClientOnly
    private static final class Circle {
        private final Set<Long> onPrep = new HashSet<Long>();
        private final Map<Integer, int[]> row = new HashMap<Integer, int[]>();

        Circle(double ρ) {
            int y;
            for (int x = 0; x <= (y = (int)Math.round(Math.sqrt(Math.max(0.0, ρ * ρ - ((double)x + 0.5) * ((double)x + 0.5))) - 0.5)); ++x) {
                for (int[] ab : new int[][]{{x, y}, {y, x}}) {
                    this.point(24 + ab[0], 24 + ab[1]);
                    this.point(23 - ab[0], 24 + ab[1]);
                    this.point(24 + ab[0], 23 - ab[1]);
                    this.point(23 - ab[0], 23 - ab[1]);
                }
            }
        }

        private static long key(int x, int y) {
            return (long)x << 32 ^ (long)y & 0xFFFFFFFFL;
        }

        private void point(int x, int y) {
            this.onPrep.add(Circle.key(x, y));
            int[] r = this.row.computeIfAbsent(y, k -> new int[]{x, x});
            r[0] = Math.min(r[0], x);
            r[1] = Math.max(r[1], x);
        }

        boolean onPrep(int x, int y) {
            return this.onPrep.contains(Circle.key(x, y));
        }

        boolean inside(int x, int y) {
            int[] r = this.row.get(y);
            return r != null && x > r[0] && x < r[1] && !this.onPrep(x, y);
        }
    }

    @ClientOnly
    private record Point(int x, int y, float share2, boolean edge) {
    }
}

