package net.donila.friend.client.skills;

import net.donila.friend.talk.Language;
import net.donila.friend.platform.ClientOnly;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.mojang.math.Axis;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.skills.FightProgress;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.GuiSpriteManager;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.metadata.gui.GuiSpriteScaling.Stretch;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@ClientOnly
public class FightScreen extends Screen {
    static final int OSH = 370;
    static final int SHEEP_PLURAL = 244;
    static final int F = 9;
    static final int SHP = 40;
    static final int STAKE = 70;
    static final int STEP2 = 46;
    static final int IW = 352;
    static final int IH = 226;
    static final int STOCK = 128;
    static final int TOP = 49;
    static final int DH = 10;
    static final int LOWER = 235;
    static final int TABLE_SH = 72;
    static final int TABLE_IN = 26;
    static final int CORNER2 = 26;
    static final int SQUEEZE = 14;
    static final int CHAIN_LIFTS = 16;
    static final float CX = 185.0F;
    static final float CY = 122.0F;
    private static final Map<String, ResourceLocation> PICTURE = new HashMap<>();
    static final ResourceLocation FRAME_BOX = tr("frame");
    static final ResourceLocation FRAME_BOX_WIDTH = tr("frame_wide");
    static final ResourceLocation TABLE = tr("plaque");
    static final ResourceLocation TABLE_LETTERS = tr("plaque_letters");
    static final ResourceLocation TABLE_SHADOW = tr("plaque_shadow");
    static final ResourceLocation HAT = tr("header");
    static final ResourceLocation STEP = tr("steps");
    static final ResourceLocation SHADOW_WINDOW = tr("window_shadow");
    static final ResourceLocation CHAIN = tr("chain");
    static final ResourceLocation TROLL = tr("troll");
    static final ResourceLocation DIMMING = tr("backdrop");
    static final ResourceLocation LOCK_ZERO = tr("lock_wall_0");
    private static final ResourceLocation[] CORNER = new ResourceLocation[]{tr("corner_tl"), tr("corner_tr"), tr("corner_bl"), tr("corner_br")};
    private static final ResourceLocation LOCK = ResourceLocation.withDefaultNamespace("container/cartography_table/locked");
    private static final ResourceLocation SHADOW_MUG = McFriend.id("skills/branch_shadow");
    private static final ResourceLocation EXPERIENCE_BACKGROUND = ResourceLocation.withDefaultNamespace("hud/experience_bar_background");
    private static final ResourceLocation EXPERIENCE = ResourceLocation.withDefaultNamespace("hud/experience_bar_progress");
    static final List<FightScreen.Node> NODE = List.of(
        sword(
            "м1",
            1,
            "wooden_sword",
            List.of(),
            "Деревянный меч",
            "Боря уже взрослый кот! Пора бы ему научиться пользоваться мечом! Пока игрушечным, но и им можно неплохо так отпинать врага!",
            "Боря научится пользоваться деревянным мечом."
        ),
        sword(
            "м2",
            2,
            "stone_sword",
            List.of(),
            "Каменный меч",
            "Деревянный был для тренировки. Каменный тяжелее и бьёт больнее. Пора драться по-взрослому!",
            "Боря научится пользоваться каменным мечом."
        ),
        sword(
            "м3",
            3,
            "iron_sword",
            List.of(new FightScreen.Fan("golden_sword", -32.0F)),
            "Железный и золотой меч",
            "Настоящее оружие! Железный надёжный, золотой красивый, но быстро ломается. Боря возьмёт тот, что найдётся.",
            "Боря научится пользоваться железным и золотым мечом."
        ),
        sword(
            "м4",
            4,
            "diamond_sword",
            List.of(),
            "Алмазный меч",
            "Острый, прочный и очень дорогой! Боря будет начищать его каждый вечер, чтобы блестел.",
            "Боря научится пользоваться алмазным мечом."
        ),
        sword(
            "м5",
            5,
            "netherite_sword",
            List.of(),
            "Незеритовый меч",
            "Самый крепкий меч на свете, его не берёт даже лава! Сам Боря такой никогда не скрафтит. Только если ты подаришь.",
            "Боря научится пользоваться незеритовым мечом."
        ),
        armor(
            "б1",
            1,
            "leather_chestplate",
            List.of(new FightScreen.Fan("chainmail_chestplate", 30.0F)),
            "Кожаная и кольчужная броня",
            "Первая броня Бори! Кожаная мягкая и тёплая, кольчужная звенит при каждом шаге. Уже не так страшно!",
            "Боря научится носить кожаную и кольчужную броню."
        ),
        armor(
            "б2",
            2,
            "iron_chestplate",
            List.of(new FightScreen.Fan("golden_chestplate", 30.0F)),
            "Железная и золотая броня",
            "Броня как у настоящего воина! Золотая, правда, больше для красоты.",
            "Боря научится носить железную и золотую броню."
        ),
        armor(
            "б3",
            3,
            "diamond_chestplate",
            List.of(),
            "Алмазная броня",
            "Крепкая и красивая! Мобам теперь придётся очень постараться, чтобы Боре было больно.",
            "Боря научится носить алмазную броню."
        ),
        armor(
            "б4",
            4,
            "netherite_chestplate",
            List.of(),
            "Незеритовая броня",
            "Самая прочная броня на свете! Сам Боря такую никогда не скрафтит. Только если ты подаришь.",
            "Боря научится носить незеритовую броню."
        ),
        new FightScreen.Node(
            "лук",
            2,
            2,
            "bow",
            false,
            -1,
            -1,
            0.0F,
            13.0F,
            List.of(),
            32,
            null,
            "Лук",
            "Врага можно бить издалека и не подходить близко! Для Бори это просто мечта.",
            "Боря научится стрелять из лука."
        ),
        new FightScreen.Node(
            "скелеты",
            2,
            3,
            "skeleton",
            true,
            0,
            0,
            0.0F,
            13.0F,
            List.of(),
            32,
            null,
            "Скелеты",
            "Скелеты целятся всю ночь, а попасть не могут. Боре их даже немного жалко.",
            "Боря научится уворачиваться от стрел."
        ),
        new FightScreen.Node(
            "крипер",
            2,
            4,
            "creeper",
            true,
            0,
            0,
            0.0F,
            13.0F,
            List.of(),
            32,
            null,
            "Крипер",
            "Крипера Боря всё ещё боится. Зато придумал свою собственную технику, как победить его и не взорваться! Ну, или подсмотрел у кое-кого.",
            "Боря научится побеждать криперов."
        ),
        new FightScreen.Node(
            "размах",
            3,
            2,
            "sword_sweep",
            false,
            0,
            0,
            -11.0F,
            13.0F,
            List.of(),
            32,
            "м1",
            "Размашистый удар",
            "Зачем бить по одному, если можно всех сразу? Зомби, которые пришли толпой, сильно пожалеют!",
            "Боря научится бить с размаху, задевая всех мобов рядом."
        ),
        new FightScreen.Node(
            "щит",
            3,
            3,
            "shield",
            false,
            0,
            0,
            0.0F,
            13.0F,
            List.of(),
            32,
            null,
            "Щит",
            "Стрелы и удары зомби теперь достаются щиту! А Боря за ним цел и невредим.",
            "Боря научится закрываться щитом."
        ),
        new FightScreen.Node(
            "прыжок",
            3,
            4,
            "sword_jump",
            false,
            0,
            0,
            0.0F,
            13.0F,
            List.of(),
            48,
            null,
            "Удар в прыжке",
            "Секретная техника Бори! Подпрыгнуть, замахнуться и ударить сверху. Только никому не рассказывай!",
            "Боря научится бить в прыжке. Такой удар сильнее обычного."
        )
    );
    private static final Set<Integer> WITHOUT_LINK_N = Set.of(2, 3);
    private final Set<Integer> showWall = new HashSet<>();
    private final Set<String> showNode = new HashSet<>();
    private static final double BACKGROUND_MS = 300.0;
    private static final double CORNER_MS = 320.0;
    private static final double FLIGHT = 1.4;
    private static final double TABLE_WITH = 250.0;
    private static final double TABLE_MS = 420.0;
    private static final double STEP_WITH = 330.0;
    private static final double STEP_BETWEEN = 70.0;
    private static final double STEP_MS = 180.0;
    private static final double MUG_WITH = 420.0;
    private static final double MUG_BETWEEN = 80.0;
    private static final double ROW_BETWEEN = 30.0;
    private static final double MUG_MS = 600.0;
    private static final double SPRINGY = 1.25;
    private static final double PERIOD = 0.8;
    private static final double THUNDER_CORNER = 0.25;
    private static final double THUNDER_TABLE = 0.25;
    private static final double THUNDER_MUG = 0.1;
    private static final double THUNDER_LOCK = 0.25;
    private static final double SHAKE_MS = 450.0;
    private static final double SHAKE_STRENGTH = 1.5;
    private static final double BREAKS_MS = 900.0;
    private static final double LIFTS_MS = 900.0;
    private static final double CHAIN_ACCELERATION = 0.45;
    private static final double CHAIN_SPRINGY = 1.0;
    private static final double CHAIN_PERIOD = 0.45;
    private static final double LIGHT_N_MS = 400.0;
    private static final double LIFTS_WITH = 530.0;
    private static final double LIGHT_N_WITH = 750.0;
    private static final double NODE_WITH = 1150.0;
    private static final double SHAKE_NODE = 250.0;
    private static final double BETWEEN_LOCK = 300.0;
    private static final double BETWEEN_TAKE = 150.0;
    private static final double WEIGHT_N = 900.0;
    private static final double[] DARKER = new double[]{0.0, 0.45, 0.65, 0.8, 0.9};
    private static final double FLARED_MS = 760.0;
    private static final String[] LOCK_CELL = new String[]{".###.", "#####", "##.##", "#####", "#####", "#####", "#####"};
    private static final List<List<FightScreen.Shard>> SHARD_WALL = new ArrayList<>();
    private static final List<List<FightScreen.Shard>> SHARD_NODE = new ArrayList<>();
    private final SkillsScreen parent;
    private static final long BEGAN = Long.MIN_VALUE;
    private long openShort = Long.MIN_VALUE;
    private final Set<String> wasOpenShort = new HashSet<>();
    private boolean back;
    private FightScreen.Unlock unlock;
    private FightScreen.Taking take;
    static final double SHARE_SH = 0.6;
    static final double SHARE_IN = 0.75;
    private float k = 1.0F;
    private float x0;
    private float y0;
    private double p = 1.0;
    private double mouseX = -1.0;
    private double mouseY = -1.0;
    private static final int DEPARTURE = 160;
    private static final int RETURN = 120;
    private static final int HINT_TEXT_MS = 160;
    private final Map<String, FightScreen.Move> move2 = new HashMap<>();
    private FightScreen.Node under;
    private long hintTextWith = -1L;
    private TextureTarget sharp;
    private static final double INSIDE = 0.015625;
    private final Deque<int[]> shears = new ArrayDeque<>();
    private static List<FightScreen.Bond> linkNAll;
    private static final double GROWTH_ICON = 0.12;
    static final String EASTER_EGG = "твое";
    static final String EASTER_EGG_2 = ". Нагибайся";
    static final double EASTER_EGG_WITH = 6000.0;
    static final double EASTER_EGG_WIDTH = 300.0;
    static final double EASTER_EGG_MS = 2500.0;
    static final double EASTER_EGG_2_WITH = 5000.0;
    static final double EASTER_EGG_START_2 = 7800.0;
    static final int PICTURE_IN = 12;
    static final int PICTURE_SH;
    private static final int TRANSFER = 190;

    private static ResourceLocation tr(String name) {
        return PICTURE.computeIfAbsent(name, i2 -> McFriend.id("textures/gui/skills/fight/" + i2 + ".png"));
    }

    private static FightScreen.Node sword(String id, int st, String icon, List<FightScreen.Fan> fan, String name, String joke, String give) {
        return new FightScreen.Node(id, 0, st, icon, false, 0, 0, -11.0F, 13.0F, fan, 32, null, name, joke, give);
    }

    private static FightScreen.Node armor(String id, int st, String icon, List<FightScreen.Fan> fan, String name, String joke, String give) {
        return new FightScreen.Node(id, 1, st, icon, false, 0, 0, 0.0F, 13.0F, fan, 32, null, name, joke, give);
    }

    private static FightScreen.Node node(String id) {
        for (FightScreen.Node n : NODE) {
            if (n.id().equals(id)) {
                return n;
            }
        }

        return null;
    }

    private static FightScreen.Node previous(FightScreen.Node n) {
        if (n.need() != null) {
            return node(n.need());
        }

        if (WITHOUT_LINK_N.contains(n.row())) {
            return null;
        }

        for (FightScreen.Node m : NODE) {
            if (m.row() == n.row() && m.st() == n.st() - 1) {
                return m;
            }
        }

        return null;
    }

    private static boolean onlyWall(FightScreen.Node n) {
        FightScreen.Node p = previous(n);
        return p == null || FightProgress.take(p.id());
    }

    private static int takeTo(int st) {
        int k = 0;

        for (FightScreen.Node n : NODE) {
            if (n.st() <= st && FightProgress.take(n.id())) {
                k++;
            }
        }

        return k;
    }

    private static int remained(int after) {
        return Math.max(0, FightProgress.NEED[after - 1] - takeTo(after));
    }

    private static boolean wallOpens(int after) {
        return remained(after) == 0;
    }

    private static boolean reachable(FightScreen.Node n) {
        if (FightProgress.take(n.id())) {
            return false;
        }

        for (int with = 1; with < n.st(); with++) {
            if (!wallOpens(with)) {
                return false;
            }
        }

        return onlyWall(n);
    }

    private boolean closes(int after) {
        return !this.showWall.contains(after);
    }

    private boolean behindWall(int st) {
        for (int with = 1; with < st; with++) {
            if (this.closes(with)) {
                return true;
            }
        }

        return false;
    }

    private FightScreen.Kind kind(FightScreen.Node n) {
        if (this.take != null && this.take.n == n && !this.take.flared) {
            return FightScreen.Kind.MAY;
        } else if (FightProgress.take(n.id())) {
            return FightScreen.Kind.EXISTS;
        } else {
            return this.showNode.contains(n.id()) ? FightScreen.Kind.MAY : FightScreen.Kind.NO;
        }
    }

    private boolean opens(FightScreen.Node n) {
        return this.kind(n) != FightScreen.Kind.NO;
    }

    private void rememberShow() {
        FightProgress.show2(new ArrayList<>(this.showWall), new ArrayList<>(this.showNode));
    }

    static double heldDown(double x, double a, double b) {
        return Math.max(a, Math.min(b, x));
    }

    private static double withFlight(double t, double c1) {
        double c3 = c1 + 1.0;
        return 1.0 + c3 * Math.pow(t - 1.0, 3.0) + c1 * Math.pow(t - 1.0, 2.0);
    }

    private static double withFlight(double t) {
        return withFlight(t, 1.70158);
    }

    private static double smooth(double t) {
        return t * t * (3.0 - 2.0 * t);
    }

    private static double springy(double t, double a, double p) {
        if (t <= 0.0) {
            return 0.0;
        }

        if (t >= 1.0) {
            return 1.0;
        }

        a = Math.max(1.0, a);
        double s = p / (Math.PI * 2) * Math.asin(1.0 / a);
        return a * Math.pow(2.0, -10.0 * t) * Math.sin((t - s) * 2.0 * Math.PI / p) + 1.0;
    }

    static double swingIdle(double τ, double a, double k, double ω) {
        return a * Math.exp(-k * τ) * (Math.cos(ω * τ) + k / ω * Math.sin(ω * τ));
    }

    private static double move2(double t, double t0, double t1) {
        double p = heldDown((t - t0) / Math.max(1.0, t1 - t0), 0.0, 1.0);
        return p >= 1.0 ? 1.0 : withFlight(p, 1.4);
    }

    private static double[] sizeWindow(double t) {
        double ex = move2(t, 0.0, 192.0);
        double ey = move2(t, 128.0, 320.0);
        return new double[]{14.0 + 171.0 * ex, 14.0 + 108.0 * ey};
    }

    private static double beganMug(int st, int row) {
        return 420.0 + (st - 1) * 80.0 + row * 30.0;
    }

    private static double endOpens() {
        double t = Math.max(Math.max(300.0, 320.0), Math.max(670.0, 790.0));
        t = Math.max(t, 530.0);

        for (FightScreen.Node n : NODE) {
            t = Math.max(t, beganMug(n.st(), n.row()) + 600.0);
        }

        return t;
    }

    private static double chainMove(double p) {
        if (p <= 0.0) {
            return 0.0;
        } else if (p >= 1.0) {
            return 1.0;
        } else {
            double a = heldDown(0.45, 0.05, 0.95);
            if (p < a) {
                double q = p / a;
                return q * q;
            } else {
                double τ = (p - a) / (1.0 - a);
                double ω = (Math.PI * 2) / Math.max(0.05, 0.45);
                double v0 = 2.0 * (1.0 - a) / a;
                return 1.0 + 1.0 * v0 / ω * Math.exp(-5.0 * τ) * Math.sin(ω * τ);
            }
        }
    }

    private static List<FightScreen.Shard> shard(int piece, long GRAIN) {
        FightScreen.Case with = new FightScreen.Case(GRAIN);
        List<FightScreen.Shard> out = new ArrayList<>();
        double SH = 5 * piece;
        double IN = 7 * piece;

        for (int j = 0; j < LOCK_CELL.length; j++) {
            for (int i = 0; i < 5; i++) {
                if (LOCK_CELL[j].charAt(i) == '#') {
                    double xx = i * piece;
                    double y = j * piece;
                    double dx = xx + piece / 2.0 - SH / 2.0;
                    double dy = y + piece / 2.0 - IN / 2.0;
                    double len = Math.hypot(dx, dy);
                    if (len == 0.0) {
                        len = 1.0;
                    }

                    double sk = (piece == 4 ? 45 : 35) + 50.0 * with.next();
                    out.add(
                        new FightScreen.Shard(
                            i * piece, j * piece, xx - SH / 2.0, y - IN / 2.0, dx / len * sk + (with.next() - 0.5) * 30.0, dy / len * sk * 0.5 - 90.0 - 60.0 * with.next()
                        )
                    );
                }
            }
        }

        return out;
    }

    private static List<FightScreen.Spark> spark(FightScreen.Node n) {
        double h = 7.0;

        for (char c : n.id().toCharArray()) {
            h = (h * 31.0 + c) % 2.147483647E9;
        }

        FightScreen.Case with = new FightScreen.Case(h);
        int[] CV = new int[]{-1, -7859, -3168};
        List<FightScreen.Spark> out = new ArrayList<>();

        for (int i = 0; i < 12; i++) {
            double by = (-200.0 + 220.0 * (i + with.next()) / 12.0) * Math.PI / 180.0;
            double sk = 55.0 + 50.0 * with.next();
            out.add(
                new FightScreen.Spark(
                    13.0 * Math.cos(by),
                    13.0 * Math.sin(by),
                    Math.cos(by) * sk,
                    Math.sin(by) * sk - 50.0 - 60.0 * with.next(),
                    520.0 + 240.0 * with.next(),
                    with.next() < 0.7 ? 2 : 1,
                    CV[i % 3]
                )
            );
        }

        return out;
    }

    public FightScreen(SkillsScreen parent) {
        super(Component.literal(Language.tr("Бой")));
        this.parent = parent;
        List<Integer> with = FightProgress.showWall();
        List<String> by = FightProgress.showNode();
        if (with != null && by != null) {
            this.showWall.addAll(with);
            this.showNode.addAll(by);
        } else {
            for (int i = 1; i <= 4; i++) {
                if (wallOpens(i)) {
                    this.showWall.add(i);
                }
            }

            for (FightScreen.Node n : NODE) {
                if (reachable(n)) {
                    this.showNode.add(n.id());
                }
            }

            this.rememberShow();
        }
    }

    public void resize(Minecraft client, int width, int height) {
        this.parent.resize(client, width, height);
        super.resize(client, width, height);
    }

    public void onClose() {
        this.back = true;
        this.minecraft.setScreen(this.parent);
    }

    public void removed() {
        this.countedAll();
        if (this.sharp != null) {
            this.sharp.destroyBuffers();
            this.sharp = null;
        }

        if (!this.back) {
            this.parent.release2();
        }
    }

    public boolean isPauseScreen() {
        return false;
    }

    private void countedAll() {
        for (int i = 1; i <= 4; i++) {
            if (wallOpens(i)) {
                this.showWall.add(i);
            }
        }

        for (FightScreen.Node n : NODE) {
            if (reachable(n) || FightProgress.take(n.id())) {
                this.showNode.add(n.id());
            }
        }

        this.unlock = null;
        this.rememberShow();
    }

    static int pixelsOnPrepPoint(Window window, int sh, int in) {
        return (int)Math.max(1.0, Math.floor(Math.min(0.6 * window.getWidth() / sh, 0.75 * window.getHeight() / in)));
    }

    private void arrangement() {
        Window window = this.minecraft.getWindow();
        int p = pixelsOnPrepPoint(window, 370, 244);
        double gs = window.getGuiScale();
        this.k = (float)(p / gs);
        this.x0 = (float)(Math.floor((window.getWidth() - 370 * p) / 2.0) / gs);
        this.y0 = (float)(Math.floor((window.getHeight() - 244 * p) / 2.0 + 3 * p) / gs);
        this.p = p;
    }

    private double pks(double v) {
        return Math.round(v * this.p) / this.p;
    }

    private FightScreen.Move move2(FightScreen.Node n) {
        return this.move2.computeIfAbsent(n.id(), id -> new FightScreen.Move());
    }

    private static int growth(double v) {
        return v > 0.66 ? 2 : (v > 0.2 ? 1 : 0);
    }

    private void pointAt(FightScreen.Node above, long now) {
        for (FightScreen.Node n : NODE) {
            FightScreen.Move x = this.move2(n);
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
        for (FightScreen.Move x : this.move2.values()) {
            if (x.go2) {
                double t = Math.min(1.0, (double)(now - x.t0) / (x.goals2 == 1 ? 160 : 120));
                x.v = x.goals2 == 1 ? x.offFrom + (1.0 - x.offFrom) * withFlight(t) : x.offFrom * (1.0 - smooth(t));
                x.go2 = t < 1.0;
            }
        }
    }

    private FightScreen.Node found() {
        if (this.openShort == -1L && this.unlock == null) {
            if (this.under != null && Math.hypot(this.mouseX + 0.5 - this.under.cx(), this.mouseY + 0.5 - this.under.cy()) <= 19.0) {
                return this.under;
            }

            for (FightScreen.Node n : NODE) {
                if (Math.hypot(this.mouseX + 0.5 - n.cx(), this.mouseY + 0.5 - n.cy()) <= 16.0) {
                    return n;
                }
            }

            return null;
        } else {
            return null;
        }
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            this.arrangement();
            this.mouseX = Math.floor((mouseX - this.x0) / this.k);
            this.mouseY = Math.floor((mouseY - this.y0) / this.k);
            FightScreen.Node n = this.found();
            if (n != null) {
                this.take2(n);
                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void take2(FightScreen.Node n) {
        if (this.openShort == -1L && this.unlock == null && this.take == null && this.kind(n) == FightScreen.Kind.MAY) {
            if (!FightProgress.take2(n.id())) {
                z2((SoundEvent)SoundEvents.NOTE_BLOCK_BASS.value(), 0.35, 0.7);
            } else {
                this.take = new FightScreen.Taking(n, Util.getMillis());
            }
        }
    }

    private void next() {
        if (this.openShort == -1L && this.unlock == null) {
            int with = 0;

            for (int i = 1; i <= 4; i++) {
                if (this.closes(i) && wallOpens(i)) {
                    with = i;
                    break;
                }
            }

            List<FightScreen.Node> who2 = new ArrayList<>();

            for (FightScreen.Node n : NODE) {
                if (!this.showNode.contains(n.id()) && reachable(n) && (with > 0 ? n.st() == with + 1 : !this.behindWall(n.st()))) {
                    who2.add(n);
                }
            }

            if (with > 0) {
                who2.sort(Comparator.comparingInt(FightScreen.Node::row));
            } else {
                if (who2.isEmpty()) {
                    return;
                }

                who2.sort(Comparator.comparingInt(FightScreen.Node::st).thenComparingInt(FightScreen.Node::row));
            }

            List<FightScreen.Breaks> breaks = new ArrayList<>();

            for (int j = 0; j < who2.size(); j++) {
                breaks.add(new FightScreen.Breaks(who2.get(j), (with > 0 ? 1150.0 : 150.0) + j * 300.0));
            }

            this.under = null;
            this.pointAt(null, Util.getMillis());
            this.unlock = new FightScreen.Unlock(with, breaks);
        }
    }

    private double endUnlock() {
        double t = this.unlock.with > 0 ? Math.max(1350.0, Math.max(1430.0, 1150.0)) : 0.0;

        for (FightScreen.Breaks l : this.unlock.breaks) {
            t = Math.max(t, l.t() + 250.0 + 900.0);
        }

        return t;
    }

    private void unlocked() {
        FightScreen.Unlock o = this.unlock;
        this.unlock = null;
        if (o.with > 0 && wallOpens(o.with)) {
            this.showWall.add(o.with);
        }

        for (FightScreen.Breaks l : o.breaks) {
            if (reachable(l.n()) || FightProgress.take(l.n().id())) {
                this.showNode.add(l.n().id());
            }
        }

        this.rememberShow();
        this.next();
    }

    private static void timeN(Set<String> was, String key, double whenName, double t, Runnable what) {
        if (t >= whenName && was.add(key)) {
            what.run();
        }
    }

    private static void z2(SoundEvent z2, double thunder, double height) {
        SkillSounds.sound(z2, thunder, height);
    }

    private static double scatter(double k) {
        return 1.0 + SkillSounds.scatter() * k;
    }

    private void soundCall() {
        z2((SoundEvent)SoundEvents.NOTE_BLOCK_HAT.value(), 0.15, 1.6 * scatter(0.05));
    }

    private void soundOpens(double t) {
        timeN(this.wasOpenShort, "уголки", 0.0, t, () -> z2(SoundEvents.VAULT_OPEN_SHUTTER, 0.25, 1.0));
        timeN(this.wasOpenShort, "табличка", 250.0, t, () -> z2(SoundEvents.ITEM_PICKUP, 0.15, 0.8));

        for (int i = 0; i < 5; i++) {
            int ii = i;
            timeN(this.wasOpenShort, "кружки" + i, 420.0 + i * 80.0, t, () -> z2(SoundEvents.ITEM_PICKUP, 0.05, 1.0 + 0.1 * ii));
        }
    }

    private void soundUnlock(double sight) {
        FightScreen.Unlock o = this.unlock;
        if (o.with > 0) {
            timeN(o.was, "тряска", 0.0, sight, () -> z2((SoundEvent)SoundEvents.ARMOR_EQUIP_CHAIN.value(), 0.25, scatter(0.05)));
            timeN(o.was, "поломка", 450.0, sight, () -> z2(SoundEvents.ITEM_BREAK, 0.25, 0.9));
            timeN(o.was, "цепь", 530.0, sight, () -> z2(SoundEvents.VAULT_OPEN_SHUTTER, 0.25, 1.0));
        }

        for (int j = 0; j < o.breaks.size(); j++) {
            FightScreen.Breaks l = o.breaks.get(j);
            int jj = j;
            timeN(o.was, "узел-тряска" + j, l.t(), sight, () -> z2((SoundEvent)SoundEvents.ARMOR_EQUIP_CHAIN.value(), 0.125, 1.25));
            timeN(o.was, "узел-ломка" + j, l.t() + 250.0, sight, () -> z2(SoundEvents.ITEM_BREAK, 0.15, 1.15 + 0.1 * jj));
        }
    }

    private void soundTake(double tr) {
        FightScreen.Taking in = this.take;
        timeN(in.was, "взял", 0.0, tr, () -> z2(SoundEvents.SMITHING_TABLE_USE, 0.4, scatter(0.05)));
        timeN(in.was, "очко", 30.0, tr, () -> z2(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.22, 1.1));
    }

    private void clock(long now) {
        if (this.openShort == Long.MIN_VALUE) {
            this.openShort = now;
        }

        if (this.openShort != -1L) {
            double t = now - this.openShort;
            this.soundOpens(t);
            if (t >= endOpens()) {
                this.openShort = -1L;
                this.next();
            }
        } else if (this.take != null) {
            double tr = now - this.take.t0;
            this.soundTake(tr);
            this.take.flared = true;
            if (tr >= 760.0) {
                this.take = null;
                this.next();
            }
        } else if (this.unlock != null) {
            if (this.unlock.t0 < 0L) {
                this.unlock.t0 = now;
            }

            double sight = now - this.unlock.t0;
            this.soundUnlock(sight);
            if (sight >= this.endUnlock()) {
                this.unlocked();
            }
        }

        FightScreen.Node n2 = this.found();
        if (n2 != this.under) {
            this.under = n2;
            this.pointAt(n2, now);
            if (n2 != null) {
                this.soundCall();
                this.hintTextWith = now;
            }
        }

        this.step2(now);
    }

    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        long now = Util.getMillis();
        this.arrangement();
        this.mouseX = Math.floor((mouseX - this.x0) / this.k);
        this.mouseY = Math.floor((mouseY - this.y0) / this.k);
        this.clock(now);
        double t = this.openShort == -1L ? Double.POSITIVE_INFINITY : now - this.openShort;
        double sight = this.unlock != null && this.unlock.t0 >= 0L ? now - this.unlock.t0 : -1.0;
        double af = Double.isInfinite(t) ? 1.0 : smooth(heldDown(t / 300.0, 0.0, 1.0));
        this.background(context, delta, af);
        PoseStack pose = context.pose();
        pose.pushPose();
        pose.translate(this.x0, this.y0, 0.0F);
        pose.scale(this.k, this.k, 1.0F);
        this.scene(context, t, sight, now);
        if (Double.isInfinite(t) && this.unlock == null && this.under != null) {
            this.hintText(context, this.under, now, (this.width - this.x0) / this.k);
        }

        pose.popPose();
        resetColor();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    private void background(GuiGraphics g, float partialTick, double af) {
        this.parent.render(g, -10000, -10000, partialTick);
        g.flush();
        // Keep the parent as a backdrop, including its model, but discard its depth.
        RenderSystem.depthMask(true);
        RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
        RenderTarget world3 = this.minecraft.getMainRenderTarget();
        boolean melt = af < 1.0;
        if (melt) {
            if (this.sharp == null || this.sharp.width != world3.width || this.sharp.height != world3.height) {
                if (this.sharp != null) {
                    this.sharp.destroyBuffers();
                }

                this.sharp = new TextureTarget(world3.width, world3.height, false, Minecraft.ON_OSX);
            }

            GlStateManager._glBindFramebuffer(36008, world3.frameBufferId);
            GlStateManager._glBindFramebuffer(36009, this.sharp.frameBufferId);
            GlStateManager._glBlitFrameBuffer(0, 0, world3.width, world3.height, 0, 0, world3.width, world3.height, 16384, 9728);
            this.sharp.bindWrite(false);
            RenderSystem.colorMask(false, false, false, true);
            RenderSystem.clearColor(0.0F, 0.0F, 0.0F, 1.0F);
            RenderSystem.clear(16384, Minecraft.ON_OSX);
            RenderSystem.colorMask(true, true, true, true);
        } else if (this.sharp != null) {
            this.sharp.destroyBuffers();
            this.sharp = null;
        }

        this.minecraft.gameRenderer.processBlurEffect(partialTick);
        world3.bindWrite(false);
        picture2(g, DIMMING, 0.0, 0.0, this.width, this.height, 0, 0, 512, 288, 512, 288);
        if (melt) {
            mix();
            RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
            RenderSystem.setShaderTexture(0, this.sharp.getColorTextureId());
            Matrix4f m = g.pose().last().pose();
            float a = (float)(1.0 - af);
            BufferBuilder bb = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
            bb.addVertex(m, 0.0F, 0.0F, 0.0F).setUv(0.0F, 1.0F).setColor(1.0F, 1.0F, 1.0F, a);
            bb.addVertex(m, 0.0F, this.height, 0.0F).setUv(0.0F, 0.0F).setColor(1.0F, 1.0F, 1.0F, a);
            bb.addVertex(m, this.width, this.height, 0.0F).setUv(1.0F, 0.0F).setColor(1.0F, 1.0F, 1.0F, a);
            bb.addVertex(m, this.width, 0.0F, 0.0F).setUv(1.0F, 1.0F).setColor(1.0F, 1.0F, 1.0F, a);
            BufferUploader.drawWithShader(bb.buildOrThrow());
        }
    }

    private static void mix() {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
    }

    private static void piece3(
        GuiGraphics g, ResourceLocation tex, double x0, double y0, double x1, double y1, double u0, double v0, double u1, double v1, int tw, int th
    ) {
        if (!(x1 <= x0) && !(y1 <= y0)) {
            mix();
            RenderSystem.setShaderTexture(0, tex);
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            Matrix4f m = g.pose().last().pose();
            float a0 = (float)(u0 / tw);
            float a1 = (float)(u1 / tw);
            float b0 = (float)(v0 / th);
            float b1 = (float)(v1 / th);
            BufferBuilder bb = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
            bb.addVertex(m, (float)x0, (float)y0, 0.0F).setUv(a0, b0);
            bb.addVertex(m, (float)x0, (float)y1, 0.0F).setUv(a0, b1);
            bb.addVertex(m, (float)x1, (float)y1, 0.0F).setUv(a1, b1);
            bb.addVertex(m, (float)x1, (float)y0, 0.0F).setUv(a1, b0);
            BufferUploader.drawWithShader(bb.buildOrThrow());
        }
    }

    static void picture2(GuiGraphics g, ResourceLocation tex, double x, double y, double w, double h, int u, int v, int uw, int vh, int tw, int th) {
        piece3(g, tex, x, y, x + w, y + h, u, v, u + uw, v + vh, tw, th);
    }

    private static void sprite(GuiGraphics g, ResourceLocation s, int x, int y, int w, int h) {
        GuiSpriteManager atlas = Minecraft.getInstance().getGuiSprites();
        TextureAtlasSprite sp = atlas.getSprite(s);
        if (!(atlas.getSpriteScaling(sp) instanceof Stretch)) {
            mix();
            g.blitSprite(s, x, y, w, h);
        } else {
            double du = (sp.getU1() - sp.getU0()) / sp.contents().width() * 0.015625;
            double dv = (sp.getV1() - sp.getV0()) / sp.contents().height() * 0.015625;
            piece3(g, sp.atlasLocation(), x, y, x + w, y + h, sp.getU0() + du, sp.getV0() + dv, sp.getU1() - du, sp.getV1() - dv, 1, 1);
        }
    }

    private static void spriteFromTheLeft(GuiGraphics g, ResourceLocation s, int x, int y, int w, int h, int parts2) {
        TextureAtlasSprite sp = Minecraft.getInstance().getGuiSprites().getSprite(s);
        double du = (sp.getU1() - sp.getU0()) / sp.contents().width() * 0.015625;
        double dv = (sp.getV1() - sp.getV0()) / sp.contents().height() * 0.015625;
        double u1 = parts2 >= w ? sp.getU1() - du : sp.getU0() + (sp.getU1() - sp.getU0()) * parts2 / w;
        piece3(g, sp.atlasLocation(), x, y, x + Math.min(parts2, w), y + h, sp.getU0() + du, sp.getV0() + dv, u1, sp.getV1() - dv, 1, 1);
    }

    private static void flood(GuiGraphics g, double x0, double y0, double x1, double y1, int argb) {
        if (!(x1 <= x0) && !(y1 <= y0)) {
            PoseStack pose = g.pose();
            pose.pushPose();
            pose.translate(x0, y0, 0.0);
            pose.scale((float)(x1 - x0), (float)(y1 - y0), 1.0F);
            g.fill(0, 0, 1, 1, argb);
            pose.popPose();
        }
    }

    static int withAlpha(int argb, double a) {
        int aa = (int)Math.round((argb >>> 24 & 0xFF) * heldDown(a, 0.0, 1.0));
        return aa << 24 | argb & 16777215;
    }

    private static void color2(double r, double gg, double b, double a) {
        RenderSystem.setShaderColor((float)r, (float)gg, (float)b, (float)a);
    }

    private static void resetColor() {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void shears(GuiGraphics g, double x0, double y0, double x1, double y1) {
        g.flush();
        Matrix4f m = g.pose().last().pose();
        Vector3f a = m.transformPosition((float)x0, (float)y0, 0.0F, new Vector3f());
        Vector3f b = m.transformPosition((float)x1, (float)y1, 0.0F, new Vector3f());
        double s = this.minecraft.getWindow().getGuiScale();
        int[] r = new int[]{
            (int)Math.round(Math.min(a.x, b.x) * s),
            (int)Math.round(Math.min(a.y, b.y) * s),
            (int)Math.round(Math.max(a.x, b.x) * s),
            (int)Math.round(Math.max(a.y, b.y) * s)
        };
        int[] above = this.shears.peek();
        if (above != null) {
            r = new int[]{Math.max(r[0], above[0]), Math.max(r[1], above[1]), Math.min(r[2], above[2]), Math.min(r[3], above[3])};
        }

        this.shears.push(r);
        this.shears(r);
    }

    private void withoutShears(GuiGraphics g) {
        g.flush();
        this.shears.pop();
        int[] above = this.shears.peek();
        if (above == null) {
            RenderSystem.disableScissor();
        } else {
            this.shears(above);
        }
    }

    private void shears(int[] r) {
        int H = this.minecraft.getWindow().getHeight();
        RenderSystem.enableScissor(r[0], H - r[3], Math.max(0, r[2] - r[0]), Math.max(0, r[3] - r[1]));
    }

    private void text(GuiGraphics g, String s, double x, double y, int argb, boolean shadow) {
        if (argb >>> 24 >= 4) {
            PoseStack pose = g.pose();
            pose.pushPose();
            pose.translate(x, y, 0.0);
            g.drawString(this.font, s, 0, 0, argb, shadow);
            pose.popPose();
        }
    }

    private void traceAround(GuiGraphics g, String s, double x, double y, int argb, double a) {
        int black = withAlpha(-16777216, a);
        this.text(g, s, x + 1.0, y, black, false);
        this.text(g, s, x - 1.0, y, black, false);
        this.text(g, s, x, y + 1.0, black, false);
        this.text(g, s, x, y - 1.0, black, false);
        this.text(g, s, x, y, withAlpha(argb, a), false);
    }

    private void scene(GuiGraphics g, double t, double sight, long now) {
        boolean opens = Double.isInfinite(t);
        double[] floor2 = opens ? new double[]{185.0, 122.0} : sizeWindow(t);
        double X = 185.0 - floor2[0];
        double Y = 122.0 - floor2[1];
        double w = 2.0 * floor2[0];
        double h = 2.0 * floor2[1];
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(185.0F, 122.0F, 0.0F);
        pose.scale((float)(floor2[0] / 185.0), (float)(floor2[1] / 122.0), 1.0F);
        picture2(g, SHADOW_WINDOW, -205.0, -142.0, 410.0, 284.0, 0, 0, 820, 568, 820, 568);
        pose.popPose();
        double inX = X + 9.0;
        double inY = Y + 9.0;
        double inW = w - 18.0;
        double inH = h - 18.0;
        if (inW > 0.0 && inH > 0.0) {
            flood(g, this.pks(inX), this.pks(inY), this.pks(inX + inW), this.pks(inY + inH), -15856624);
            this.shears(g, inX, inY, inX + inW, inY + inH);
            picture2(g, HAT, -119.0, this.pks(inY), 608.0, 40.0, 0, 0, 608, 40, 608, 40);

            for (int i = 0; i < 5; i++) {
                double a = smooth(heldDown((t - 330.0 - i * 70.0) / 180.0, 0.0, 1.0));
                if (!(a <= 0.0)) {
                    int xa = i == 0 ? 0 : 1 + i * 70;
                    int xb = i == 4 ? 352 : 1 + (i + 1) * 70;
                    color2(1.0, 1.0, 1.0, a);
                    picture2(g, STEP, 9 + xa, 49.0, xb - xa, 186.0, xa * 4, 0, (xb - xa) * 4, 744, 1408, 744);
                    resetColor();
                }
            }

            this.withoutShears(g);
        }

        if (w == 370.0 && h == 244.0) {
            picture2(g, FRAME_BOX, this.pks(X - 2.0), this.pks(Y - 2.0), 374.0, 248.0, 0, 0, 374, 248, 374, 248);
        } else {
            double RSH = 626.0;
            double RV = 500.0;
            double B = 11.0;
            double dW = Math.min(w + 2.0, RSH + 2.0);
            double dH = Math.min(h + 2.0, RV + 2.0);
            this.stripe(g, 1.0, 2.0 + RV / 2.0 - dH / 2.0, B, dH, X - 1.0, 122.0 - dH / 2.0);
            this.stripe(g, 2.0 + RSH - 9.0 - 1.0, 2.0 + RV / 2.0 - dH / 2.0, B, dH, X + w - 9.0 - 1.0, 122.0 - dH / 2.0);
            this.stripe(g, 2.0 + RSH / 2.0 - dW / 2.0, 1.0, dW, B, 185.0 - dW / 2.0, Y - 1.0);
            this.stripe(g, 2.0 + RSH / 2.0 - dW / 2.0, 2.0 + RV - 9.0 - 1.0, dW, B, 185.0 - dW / 2.0, Y + h - 9.0 - 1.0);
        }

        this.corner(g, 0, X - 2.0, Y - 2.0);
        this.corner(g, 1, X + w + 2.0 - 26.0, Y - 2.0);
        this.corner(g, 2, X - 2.0, Y + h + 2.0 - 26.0);
        this.corner(g, 3, X + w + 2.0 - 26.0, Y + h + 2.0 - 26.0);
        double ao = smooth(heldDown((t - 330.0) / 200.0, 0.0, 1.0));
        if (ao > 0.0) {
            this.experience(g, ao);
        }

        this.linkN(g, t);
        List<FightScreen.Node> visible = new ArrayList<>();
        Map<FightScreen.Node, double[]> measure = new HashMap<>();

        for (FightScreen.Node n : NODE) {
            double q = opens ? 1.0 : (t - beganMug(n.st(), n.row())) / 600.0;
            double m = q <= 0.0 ? 0.0 : (q >= 1.0 ? 1.0 : springy(q, 1.25, 0.8));
            if (Math.abs(m - 1.0) < 0.005) {
                m = 1.0;
            }

            if (m > 0.001) {
                visible.add(n);
                measure.put(n, new double[]{m, heldDown(q * 4.0, 0.0, 1.0)});
            }
        }

        FightScreen.Node isTaken = this.take != null && opens ? this.take.n : null;

        for (FightScreen.Node n : visible) {
            if (n != isTaken) {
                double[] ma = measure.get(n);
                pose.pushPose();
                pose.translate(n.cx(), n.cy() + 2.0F, 0.0F);
                pose.scale((float)ma[0], (float)ma[0], 1.0F);
                color2(1.0, 1.0, 1.0, ma[1]);
                sprite(g, SHADOW_MUG, -26, -26, 52, 52);
                resetColor();
                pose.popPose();
            }
        }

        for (FightScreen.Node n : visible) {
            if (n != isTaken) {
                double m = measure.get(n)[0];
                pose.pushPose();
                pose.translate(n.cx(), n.cy(), 0.0F);
                pose.scale((float)m, (float)m, 1.0F);
                sprite(g, this.ringShape2(n, opens ? growth(this.move2(n).v) : 0, false), -24, -24, 48, 48);
                pose.popPose();
            }
        }

        List<FightScreen.Node> alongOrder = new ArrayList<>(visible);
        alongOrder.sort(Comparator.comparingDouble(nx -> this.move2(nx).v));
        int layer2 = 0;

        for (FightScreen.Node n : alongOrder) {
            pose.pushPose();
            pose.translate(0.0F, 0.0F, 30 + 30 * layer2++);
            double m = measure.get(n)[0];
            if (n == isTaken) {
                this.takeFrame(g, n, now);
            } else if (m < 1.0) {
                pose.pushPose();
                pose.translate(n.cx(), n.cy(), 0.0F);
                pose.scale((float)m, (float)m, 1.0F);
                pose.translate(-n.cx(), -n.cy(), 0.0F);
                this.iconAtRest(g, n);
                this.lock(g, n, sight);
                pose.popPose();
            } else {
                this.tool(g, n, opens ? this.move2(n).v : 0.0);
                this.lock(g, n, sight);
            }

            pose.popPose();
        }

        pose.pushPose();
        pose.translate(0.0F, 0.0F, 600.0F);
        this.veil(g, t, sight, X, Y, w, h);
        double pt = opens ? 1.0 : (t - 250.0) / 420.0;
        if (pt > 0.0) {
            double m = pt >= 1.0 ? 1.0 : springy(pt, 1.25, 0.8);
            if (Math.abs(m - 1.0) < 0.005) {
                m = 1.0;
            }

            double trX = 149.0;
            double trY = Y - 7.0;
            if (m == 1.0) {
                this.table(g, this.pks(trX), this.pks(trY));
            } else if (m > 0.001) {
                pose.pushPose();
                pose.translate(trX + 36.0, trY + 13.0, 0.0);
                pose.scale((float)m, (float)m, 1.0F);
                this.table(g, -36.0, -13.0);
                pose.popPose();
            }
        }

        if (sight >= 0.0) {
            this.shardLock(g, sight);
        }

        pose.popPose();
    }

    private void stripe(GuiGraphics g, double sx, double sy, double sw, double sh, double dx, double dy) {
        if (sw > 0.0 && sh > 0.0) {
            piece3(g, FRAME_BOX_WIDTH, this.pks(dx), this.pks(dy), this.pks(dx + sw), this.pks(dy + sh), sx, sy, sx + sw, sy + sh, 630, 504);
        }
    }

    private void corner(GuiGraphics g, int i, double x, double y) {
        picture2(g, CORNER[i], this.pks(x), this.pks(y), 26.0, 26.0, 0, 0, 26, 26, 26, 26);
    }

    private void table(GuiGraphics g, double x, double y) {
        picture2(g, TABLE, x, y, 72.0, 26.0, 0, 0, 72, 26, 72, 26);
        if (Language.isRussian()) {
            // The shadow picture is only the shadow of the letters "Бой".
            picture2(g, TABLE_SHADOW, x, y, 72.0, 26.0, 0, 0, 288, 104, 288, 104);
            picture2(g, TABLE_LETTERS, x, y, 72.0, 26.0, 0, 0, 72, 26, 72, 26);
        } else {
            g.drawCenteredString(this.font, this.title, (int)Math.round(x + 36), (int)Math.round(y + 9), 0xFFFFFFFF);
            g.flush();
        }
    }

    private void experience(GuiGraphics g, double a) {
        int ox = 185;
        int oy = 40;
        color2(1.0, 1.0, 1.0, a);
        sprite(g, EXPERIENCE_BACKGROUND, ox - 91, oy, 182, 5);
        int pW = (int)Math.floor(182.0F * FightProgress.share2());
        if (pW > 0) {
            spriteFromTheLeft(g, EXPERIENCE, ox - 91, oy, 182, 5, pW);
        }

        resetColor();
        String lvl = String.valueOf(FightProgress.levelN());
        this.traceAround(g, lvl, ox - this.font.width(lvl) / 2 + 1, oy - 9, -8323296, a);
        int points = FightProgress.points();
        if (points > 0) {
            String so = Language.tr("Очки: ") + points;
            this.text(g, so, 353 - this.font.width(so), oy - 2, withAlpha(-8323296, a), true);
        }
    }

    private static List<int[]> pointPath(int[][] p) {
        List<int[]> out = new ArrayList<>();

        for (int k = 1; k < p.length; k++) {
            int x0 = p[k - 1][0];
            int y0 = p[k - 1][1];
            int x1 = p[k][0];
            int y1 = p[k][1];
            int dx = Integer.signum(x1 - x0);
            int dy = Integer.signum(y1 - y0);
            int n = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));

            for (int i = k == 1 ? 0 : 1; i <= n; i++) {
                out.add(new int[]{x0 + dx * i, y0 + dy * i});
            }
        }

        return out;
    }

    private static List<FightScreen.Bond> linkN() {
        if (linkNAll != null) {
            return linkNAll;
        }

        List<FightScreen.Bond> all = new ArrayList<>();

        for (int r = 0; r < 4; r++) {
            if (!WITHOUT_LINK_N.contains(r)) {
                List<FightScreen.Node> row = new ArrayList<>();

                for (FightScreen.Node n : NODE) {
                    if (n.row() == r) {
                        row.add(n);
                    }
                }

                row.sort(Comparator.comparingInt(FightScreen.Node::st));

                for (int k = 1; k < row.size(); k++) {
                    FightScreen.Node a = row.get(k - 1);
                    FightScreen.Node b = row.get(k);
                    all.add(new FightScreen.Bond(a, b, pointPath(new int[][]{{(int)a.cx(), (int)a.cy()}, {(int)b.cx(), (int)b.cy()}})));
                }
            }
        }

        for (FightScreen.Node n : NODE) {
            if (n.need() != null) {
                FightScreen.Node a = node(n.need());
                int ax = (int)a.cx();
                int ay = (int)a.cy();
                int bx = (int)n.cx();
                int by = (int)n.cy();
                int d = 4;
                int x = ax - 26;
                int vn = by == ay ? 1 : Integer.signum(by - ay);
                all.add(new FightScreen.Bond(a, n, pointPath(new int[][]{{ax, ay}, {x + d, ay}, {x, ay + vn * d}, {x, by - vn * d}, {x + d, by}, {bx, by}})));
            }
        }

        linkNAll = all;
        return all;
    }

    private void linkN(GuiGraphics g, double t) {
        boolean opens = Double.isInfinite(t);
        List<FightScreen.Bond> all = linkN();
        int[] howMany = new int[all.size()];

        for (int i = 0; i < all.size(); i++) {
            FightScreen.Bond with = all.get(i);
            double share2 = 1.0;
            if (!opens) {
                double t0 = beganMug(with.a().st(), with.a().row()) + 150.0;
                double t1 = beganMug(with.b().st(), with.b().row()) + 150.0;
                share2 = heldDown((t - t0) / Math.max(1.0, t1 - t0), 0.0, 1.0);
            }

            howMany[i] = (int)Math.ceil(with.point2().size() * share2);
        }

        g.drawManaged(() -> {
            for (int ixx = 0; ixx < all.size(); ixx++) {
                for (int j = 0; j < howMany[ixx]; j++) {
                    int[] p = all.get(ixx).point2().get(j);
                    g.fill(p[0] - 1, p[1] - 1, p[0] + 2, p[1] + 2, -956301312);
                }
            }

            for (int ix = 0; ix < all.size(); ix++) {
                FightScreen.Bond withX = all.get(ix);
                int c = this.opens(withX.a()) && this.opens(withX.b()) ? -1 : -8224120;

                for (int j = 0; j < howMany[ix]; j++) {
                    int[] p = withX.point2().get(j);
                    g.fill(p[0], p[1], p[0] + 1, p[1] + 1, c);
                }
            }
        });
    }

    private ResourceLocation ringShape2(FightScreen.Node n, int growth, boolean white) {
        return McFriend.id("skills/fight/ring_" + n.st() + "_" + growth + (white ? "_white" : (this.kind(n) == FightScreen.Kind.EXISTS ? "" : "_dark")));
    }

    private void object(
        GuiGraphics g,
        String name,
        boolean volume,
        int floor,
        float handX,
        float handY,
        double x,
        double y,
        double scale,
        double corner2,
        boolean darker,
        double shadow,
        double a
    ) {
        if (!(a <= 0.001)) {
            PoseStack pose = g.pose();
            pose.pushPose();
            double px = handX * scale;
            double py = handY * scale;
            pose.translate(x + px, y + py, 0.0);
            if (corner2 != 0.0) {
                pose.mulPose(Axis.ZP.rotationDegrees((float)corner2));
            }

            pose.translate(-floor / 2.0 * scale - px, -floor / 2.0 * scale - py, 0.0);
            String dim = darker && shadow <= 0.0 ? "_dark" : "";
            ResourceLocation tex;
            int sh;
            if (volume) {
                int N = (int)Math.max(1L, Math.min(8L, Math.round(this.p * scale)));
                sh = 32 * N;
                tex = tr("icon_" + name + "_" + N + dim);
            } else if (shadow > 0.0 && name.equals("sword_jump")) {
                sh = 192;
                tex = tr("icon_sword_jump_shadow");
            } else {
                sh = floor == 48 ? 192 : 128;
                tex = tr("icon_" + name + dim);
            }

            if (shadow > 0.0 && name.equals("sword_jump")) {
                color2(1.0, 1.0, 1.0, shadow / 0.6 * a);
            } else if (shadow > 0.0) {
                color2(0.0, 0.0, 0.0, shadow * a);
            } else {
                color2(1.0, 1.0, 1.0, a);
            }

            picture2(g, tex, 0.0, 0.0, floor * scale, floor * scale, 0, 0, sh, sh, sh, sh);
            resetColor();
            pose.popPose();
        }
    }

    private void iconAtRest(GuiGraphics g, FightScreen.Node n) {
        boolean darker = this.kind(n) != FightScreen.Kind.EXISTS;
        double x = n.cx() + n.sx();
        double y = n.cy() + n.sy();
        this.object(g, n.icon(), n.volume(), n.floor(), n.handX(), n.handY(), x, y + 2.0, 1.0, 0.0, false, 0.6, 1.0);
        this.object(g, n.icon(), n.volume(), n.floor(), n.handX(), n.handY(), x, y, 1.0, 0.0, darker, 0.0, 1.0);
    }

    private void tool(GuiGraphics g, FightScreen.Node n, double f) {
        if (f <= 0.001) {
            this.iconAtRest(g, n);
        } else {
            FightScreen.Kind in = this.kind(n);
            boolean darker = in != FightScreen.Kind.EXISTS;
            double lightN = in == FightScreen.Kind.MAY ? Math.min(1.0, Math.max(0.0, f)) : 0.0;
            double cx = n.cx() + n.sx();
            double cy = n.cy() + n.sy() - f;
            double toward = 1.0 + 0.12 * f;
            double kt = 1.0 + 0.04 * f;
            double shift = 2.0 + f;
            double al = Math.min(1.0, Math.max(0.0, f * 4.0));
            double shadow = 0.6 - 0.1 * f;
            boolean pair = n.fan().size() == 1;
            double own = pair ? -n.fan().get(0).corner2() / 2.0F : 0.0;

            for (FightScreen.Fan time : n.fan()) {
                double corner2 = (pair ? time.corner2() / 2.0F : time.corner2()) * f;
                this.object(g, time.icon(), false, 32, n.handX(), n.handY(), cx, cy + shift, kt, corner2, false, shadow, al);
            }

            this.object(g, n.icon(), n.volume(), n.floor(), n.handX(), n.handY(), cx, cy + shift, kt, own * f, false, shadow, 1.0);

            for (FightScreen.Fan time : n.fan()) {
                double corner2 = (pair ? time.corner2() / 2.0F : time.corner2()) * f;
                this.object(g, time.icon(), false, 32, n.handX(), n.handY(), cx, cy, toward, corner2, darker, 0.0, al);
                if (lightN > 0.0) {
                    this.object(g, time.icon(), false, 32, n.handX(), n.handY(), cx, cy, toward, corner2, false, 0.0, al * lightN);
                }
            }

            this.object(g, n.icon(), n.volume(), n.floor(), n.handX(), n.handY(), cx, cy, toward, own * f, darker, 0.0, 1.0);
            if (lightN > 0.0) {
                this.object(g, n.icon(), n.volume(), n.floor(), n.handX(), n.handY(), cx, cy, toward, own * f, false, 0.0, lightN);
            }
        }
    }

    private void lock(GuiGraphics g, FightScreen.Node n, double sight) {
        if (this.kind(n) == FightScreen.Kind.NO) {
            double dx = 0.0;
            double dy = 0.0;
            if (this.unlock != null && sight >= 0.0) {
                for (FightScreen.Breaks l : this.unlock.breaks) {
                    if (l.n() == n) {
                        if (sight >= l.t() + 250.0) {
                            return;
                        }

                        if (sight >= l.t()) {
                            double τ = sight - l.t();
                            dx = 0.8 * Math.sin(τ / 40.0 * 2.0 * Math.PI);
                            dy = 0.3 * Math.sin(τ / 33.0 * 2.0 * Math.PI);
                        }
                    }
                }
            }

            PoseStack pose = g.pose();
            pose.pushPose();
            pose.translate(n.cx() - 5.0F + dx, n.cy() - 7.0F + dy, 0.0);
            color2(0.0, 0.0, 0.0, 0.7);
            sprite(g, LOCK, 1, 1, 10, 14);
            resetColor();
            sprite(g, LOCK, 0, 0, 10, 14);
            pose.popPose();
        }
    }

    private double dimmer(int st, double sight) {
        int k = 0;
        boolean withUnlock = false;

        for (int with = 1; with < st; with++) {
            if (this.closes(with)) {
                k++;
                if (this.unlock != null && this.unlock.with == with) {
                    withUnlock = true;
                }
            }
        }

        if (k == 0) {
            return 0.0;
        } else if (withUnlock && sight >= 0.0) {
            double p = smooth(heldDown((sight - 750.0) / 400.0, 0.0, 1.0));
            return DARKER[k] + (DARKER[k - 1] - DARKER[k]) * p;
        } else {
            return DARKER[k];
        }
    }

    private void veil(GuiGraphics g, double t, double sight, double X, double Y, double w, double h) {
        boolean opens = Double.isInfinite(t);
        double x0 = 9.0;
        double y0 = 9.0;
        double x1 = 361.0;
        double y1 = 235.0;
        if (!opens) {
            x0 = Math.max(x0, X + 9.0);
            x1 = Math.max(x0, Math.min(x1, X + w - 9.0));
            y0 = Math.max(y0, Y + 9.0);
            y1 = Math.max(y0, Math.min(y1, Y + h - 9.0));
        }

        this.shears(g, x0, y0, x1, y1);

        for (int i = 1; i < 5; i++) {
            double ts = this.dimmer(i + 1, sight);
            if (!(ts <= 0.0)) {
                double a = opens ? 1.0 : smooth(heldDown((t - 330.0 - i * 70.0) / 180.0, 0.0, 1.0));
                if (!(a <= 0.0)) {
                    int xa = 1 + i * 70;
                    int xb = i == 4 ? 352 : 1 + (i + 1) * 70;
                    g.fill(9 + xa, 49, 9 + xb, 235, withAlpha(-16251382, ts));
                }
            }
        }

        this.wall2(g, t, sight);
        this.withoutShears(g);
        this.lockWall(g, t, sight);
    }

    private void wall2(GuiGraphics g, double t, double sight) {
        boolean opens = Double.isInfinite(t);
        int lifts = 65;
        int vc = (int)Math.ceil(19.5) * 12;

        for (int with = 1; with <= 4; with++) {
            double a = opens ? 1.0 : smooth(heldDown((t - 330.0 - with * 70.0) / 180.0, 0.0, 1.0));
            if (!(a <= 0.0)) {
                double end = this.closes(with) ? 235.0 : lifts;
                if (this.unlock != null && sight >= 0.0 && this.unlock.with == with) {
                    end = 235.0 - (235 - lifts) * chainMove((sight - 530.0) / 900.0);
                }

                double kind = end - 49.0;
                if (!(kind <= 0.0)) {
                    int SEAM = 10 + with * 70;
                    double ys = 49.0 - (vc - kind) % 12.0;

                    for (int shadow = 1; shadow >= 0; shadow--) {
                        this.shears(g, SEAM - 3 + shadow, 49 + shadow, SEAM + 3 + shadow, 49 + shadow + kind);
                        if (shadow == 1) {
                            color2(0.0, 0.0, 0.0, 0.5 * a);
                        } else {
                            color2(1.0, 1.0, 1.0, a);
                        }

                        for (double y = ys; y < 49.0 + kind; y += 12.0) {
                            picture2(g, CHAIN, SEAM - 3 + shadow, y + shadow, 6.0, 12.0, 0, 0, 6, 12, 6, 12);
                        }

                        resetColor();
                        this.withoutShears(g);
                    }
                }
            }
        }
    }

    private void lockWall(GuiGraphics g, double t, double sight) {
        boolean opens = Double.isInfinite(t);
        double ser = 142.0;
        PoseStack pose = g.pose();

        for (int with = 1; with <= 4; with++) {
            boolean unlock = this.unlock != null && sight >= 0.0 && this.unlock.with == with;
            if ((this.closes(with) || unlock) && (!unlock || !(sight >= 450.0))) {
                double q = opens ? 1.0 : (t - beganMug(with + 1, 0)) / 600.0;
                double m = q <= 0.0 ? 0.0 : (q >= 1.0 ? 1.0 : springy(q, 1.25, 0.8));
                if (Math.abs(m - 1.0) < 0.005) {
                    m = 1.0;
                }

                if (!(m <= 0.001)) {
                    double dx = 0.0;
                    double dy = 0.0;
                    if (unlock) {
                        double STRENGTH = 1.5 * Math.min(1.0, 0.35 + sight / 450.0);
                        dx = STRENGTH * Math.sin(sight / 45.0 * 2.0 * Math.PI);
                        dy = 0.35 * STRENGTH * Math.sin(sight / 37.0 * 2.0 * Math.PI);
                    }

                    String numbers2 = String.valueOf(unlock ? 0 : remained(with));
                    pose.pushPose();
                    pose.translate(10 + with * 70 + dx, ser + dy, 0.0);
                    pose.scale((float)m, (float)m, 1.0F);
                    pose.translate(-10.0F, -14.0F, 0.0F);
                    pose.pushPose();
                    pose.scale(2.0F, 2.0F, 1.0F);
                    color2(0.0, 0.0, 0.0, 0.48999999999999994);
                    sprite(g, LOCK, 1, 1, 10, 14);
                    resetColor();
                    sprite(g, LOCK, 0, 0, 10, 14);
                    pose.popPose();
                    this.traceAround(g, numbers2, Math.round(10.0 - (this.font.width(numbers2) - 1) / 2.0), 17.0, -1, 1.0);
                    pose.popPose();
                }
            }
        }
    }

    private void shardLock(GuiGraphics g, double sight) {
        if (this.unlock != null) {
            double T = 0.9;
            this.shears(g, 9.0, 9.0, 361.0, 235.0);
            if (this.unlock.with > 0) {
                this.heap(g, SHARD_WALL.get(this.unlock.with - 1), 10 + this.unlock.with * 70, 142.0, (sight - 450.0) / 1000.0, 4, T);
            }

            for (int j = 0; j < this.unlock.breaks.size(); j++) {
                FightScreen.Breaks l = this.unlock.breaks.get(j);
                this.heap(g, SHARD_NODE.get(j % SHARD_NODE.size()), l.n().cx(), l.n().cy(), (sight - l.t() - 250.0) / 1000.0, 2, T);
            }

            this.withoutShears(g);
        }
    }

    private void heap(GuiGraphics g, List<FightScreen.Shard> piece2, double x0, double y0, double τ, int piece, double T) {
        if (!(τ < 0.0) && !(τ > T)) {
            double a = τ < T * 0.66 ? 1.0 : Math.max(0.0, 1.0 - (τ - T * 0.66) / (T * 0.34));
            PoseStack pose = g.pose();
            color2(1.0, 1.0, 1.0, a);

            for (FightScreen.Shard o : piece2) {
                double x = this.pks(x0 + o.x0() + o.vx() * τ);
                double y = this.pks(y0 + o.y0() + o.vy() * τ + 450.0 * τ * τ);
                if (piece == 4) {
                    picture2(g, LOCK_ZERO, x, y, 4.0, 4.0, o.u(), o.v(), 4, 4, 20, 28);
                } else {
                    pose.pushPose();
                    pose.translate(x, y, 0.0);
                    mix();
                    g.blitSprite(LOCK, 10, 14, o.u(), o.v(), 0, 0, 2, 2);
                    pose.popPose();
                }
            }

            resetColor();
        }
    }

    private void takeFrame(GuiGraphics g, FightScreen.Node n, long now) {
        double tr = now - this.take.t0;
        double s = tr < 70.0 ? 1.0 + 0.16 * (1.0 - Math.pow(1.0 - tr / 70.0, 2.0)) : 1.0 + swingIdle((tr - 70.0) / 1000.0, 0.16, 9.0, 24.1660973353061);
        if (Math.abs(s - 1.0) < 0.004) {
            s = 1.0;
        }

        double white = tr < 260.0 ? 0.9 * Math.pow(1.0 - tr / 260.0, 2.0) : 0.0;
        double f = this.move2(n).v;
        int r2 = growth(f);
        float cx = n.cx();
        float cy = n.cy();
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(cx, cy, 0.0F);
        pose.scale((float)s, (float)s, 1.0F);
        pose.translate(-cx, -cy, 0.0F);
        sprite(g, SHADOW_MUG, (int)cx - 26, (int)cy - 24, 52, 52);
        sprite(g, this.ringShape2(n, r2, false), (int)cx - 24, (int)cy - 24, 48, 48);
        if (white > 0.0) {
            color2(1.0, 1.0, 1.0, white);
            sprite(g, this.ringShape2(n, r2, true), (int)cx - 24, (int)cy - 24, 48, 48);
            resetColor();
        }

        this.tool(g, n, f);
        pose.popPose();
        this.shears(g, 9.0, 9.0, 361.0, 235.0);

        for (FightScreen.Spark i2 : this.take.spark) {
            if (!(tr > i2.alive2())) {
                double τ = tr / 1000.0;
                double q = tr / i2.alive2();
                double x = this.pks(cx + i2.x0() + i2.vx() * τ);
                double y = this.pks(cy + i2.y0() + i2.vy() * τ + 450.0 * τ * τ);
                double a = q < 0.7 ? 1.0 : Math.max(0.0, 1.0 - (q - 0.7) / 0.3);
                flood(g, x, y, x + i2.r2(), y + i2.r2(), withAlpha(i2.cv(), a));
            }
        }

        this.withoutShears(g);
    }

    private List<String> transfer(String text) {
        List<String> cameOut = new ArrayList<>();
        String tr = "";

        for (String word2 : text.split(" ")) {
            String n2 = tr.isEmpty() ? word2 : tr + " " + word2;
            if (!tr.isEmpty() && this.font.width(n2) > 190) {
                cameOut.add(tr);
                tr = word2;
            } else {
                tr = n2;
            }
        }

        if (!tr.isEmpty()) {
            cameOut.add(tr);
        }

        return cameOut;
    }

    private List<FightScreen.TextRow> lines2(FightScreen.Node n) {
        List<FightScreen.TextRow> line = new ArrayList<>();
        line.add(new FightScreen.TextRow(n.name(), 16777215));

        for (String s : this.transfer(n.joke())) {
            line.add(new FightScreen.TextRow(s, 11184810));
        }

        for (String s : this.transfer(n.give())) {
            line.add(new FightScreen.TextRow(s, 5636095));
        }

        FightScreen.Kind in = this.kind(n);
        if (in != FightScreen.Kind.EXISTS && (this.take == null || this.take.n != n)) {
            if (in == FightScreen.Kind.MAY) {
                FightScreen.TextRow s = new FightScreen.TextRow("Можно взять — нужно очко", 16755200);
                s.tail = Language.tr(EASTER_EGG);
                s.tail2 = Language.tr(EASTER_EGG_2);
                line.add(s);
            } else {
                if (this.behindWall(n.st())) {
                    line.add(new FightScreen.TextRow("Откроется позже", 9079434));
                }

                FightScreen.Node p = previous(n);
                if (p != null && !FightProgress.take(p.id())) {
                    line.add(new FightScreen.TextRow(Language.tr("Требуется навык: «") + p.name() + Language.tr("»"), 9079434));
                }
            }
        } else {
            line.add(new FightScreen.TextRow("Взято", 5635925));
        }

        return line;
    }

    private int width(FightScreen.TextRow s) {
        int w = this.font.width(s.t);
        if (s.tail != null && s.width > 0.0) {
            w += (int)Math.round((4 + this.font.width(s.tail)) * s.width);
        }

        if (s.tail2 != null && s.wider2 > 0.0) {
            w += (int)Math.round((this.font.width(s.tail2) + 4 + PICTURE_SH) * s.wider2);
        }

        return w;
    }

    private void hintText(GuiGraphics g, FightScreen.Node n, long now, float right) {
        List<FightScreen.TextRow> lines2 = this.lines2(n);
        double τ = this.hintTextWith < 0L ? -1.0 : now - this.hintTextWith - 6000.0;

        for (FightScreen.TextRow s : lines2) {
            if (s.tail != null) {
                s.width = heldDown(τ / 300.0, 0.0, 1.0);
                s.tailA = smooth(heldDown((τ - 300.0) / 2500.0, 0.0, 1.0));
                double τ2 = τ - 7800.0;
                s.wider2 = heldDown(τ2 / 300.0, 0.0, 1.0);
                s.tail2A = smooth(heldDown((τ2 - 300.0) / 2500.0, 0.0, 1.0));
            }
        }

        int w = 0;

        for (FightScreen.TextRow s : lines2) {
            w = Math.max(w, this.width(s));
        }

        int h = lines2.size() == 1 ? 8 : lines2.size() * 10;
        int cx = (int)n.cx();
        int cy = (int)n.cy();
        int ay = cy - 12;
        boolean RIGHT = cx + 12 + w + 8 <= right;
        int ox = RIGHT ? cx + 12 : cx - 12;
        int x = RIGHT ? ox + 4 : ox - w - 4;
        int y = ay - h - 4;
        double p = Math.min(1.0, (now - this.hintTextWith) / 160.0);
        double m = Math.max(0.0, withFlight(p));
        if (!(m <= 0.01)) {
            PoseStack pose = g.pose();
            pose.pushPose();
            pose.translate(ox, ay, 700.0F);
            pose.scale((float)m, (float)m, 1.0F);
            pose.translate(-ox, -ay, 0.0F);
            TooltipRenderUtil.renderTooltipBackground(g, x, y, w, h, 0);
            int yy = y;

            for (int i = 0; i < lines2.size(); i++) {
                FightScreen.TextRow s = lines2.get(i);
                int c = 0xFF000000 | s.c;
                this.text(g, s.t, x, yy, c, true);
                if (s.tail != null) {
                    this.text(g, s.tail, x + this.font.width(s.t) + 4, yy, withAlpha(c, s.tailA), true);
                }

                if (s.tail2 != null && s.tail2A > 0.0) {
                    int x2 = x + this.font.width(s.t) + 4 + this.font.width(s.tail);
                    this.text(g, s.tail2, x2, yy, withAlpha(c, s.tail2A), true);
                    color2(1.0, 1.0, 1.0, s.tail2A);
                    picture2(g, TROLL, x2 + this.font.width(s.tail2) + 4, yy + 4 - 6.0, PICTURE_SH, 12.0, 0, 0, 68, 64, 68, 64);
                    resetColor();
                }

                yy += 10 + (i == 0 ? 2 : 0);
            }

            pose.popPose();
        }
    }

    static {
        for (int i = 0; i < 4; i++) {
            SHARD_WALL.add(shard(4, 7 + 13 * i));
            SHARD_NODE.add(shard(2, 101 + 17 * i));
        }

        PICTURE_SH = Math.round(12.75F);
    }

    @ClientOnly
    record Fan(String icon, float corner2) {
    }

    @ClientOnly
    private static final class Taking {
        final FightScreen.Node n;
        final long t0;
        boolean flared;
        final Set<String> was = new HashSet<>();
        final List<FightScreen.Spark> spark;

        Taking(FightScreen.Node n, long t0) {
            this.n = n;
            this.t0 = t0;
            this.spark = FightScreen.spark(n);
        }
    }

    @ClientOnly
    enum Kind {
        EXISTS,
        MAY,
        NO;
    }

    @ClientOnly
    private record Spark(double x0, double y0, double vx, double vy, double alive2, int r2, int cv) {
    }

    @ClientOnly
    private record Breaks(FightScreen.Node n, double t) {
    }

    @ClientOnly
    private record Shard(int u, int v, double x0, double y0, double vx, double vy) {
    }

    @ClientOnly
    private static final class Unlock {
        final int with;
        final List<FightScreen.Breaks> breaks;
        long t0 = -1L;
        final Set<String> was = new HashSet<>();

        Unlock(int with, List<FightScreen.Breaks> breaks) {
            this.with = with;
            this.breaks = breaks;
        }
    }

    @ClientOnly
    private record Bond(FightScreen.Node a, FightScreen.Node b, List<int[]> point2) {
    }

    @ClientOnly
    static final class Case {
        double sl;

        Case(double GRAIN) {
            this.sl = GRAIN;
        }

        double next() {
            this.sl = (this.sl * 1.103515245E9 + 12345.0) % 2.1474836E9F;
            return this.sl / 2.1474836E9F;
        }
    }

    @ClientOnly
    static final class TextRow {
        final String t;
        final int c;
        String tail;
        String tail2;
        double width;
        double tailA;
        double wider2;
        double tail2A;

        TextRow(String t, int c) {
            this.t = Language.tr(t);
            this.c = c;
        }
    }

    @ClientOnly
    record Node(
        String id,
        int row,
        int st,
        String icon,
        boolean volume,
        int sx,
        int sy,
        float handX,
        float handY,
        List<FightScreen.Fan> fan,
        int floor,
        String need,
        String name,
        String joke,
        String give
    ) {
        public String name() {
            return Language.tr(this.name);
        }

        public String joke() {
            return Language.tr(this.joke);
        }

        public String give() {
            return Language.tr(this.give);
        }

        float cx() {
            return 10 + this.st * 70 - 35.0F;
        }

        float cy() {
            return 72.0F + this.row * 46;
        }
    }

    @ClientOnly
    private static final class Move {
        int goals2;
        double offFrom;
        double v;
        long t0;
        boolean go2;
    }
}
