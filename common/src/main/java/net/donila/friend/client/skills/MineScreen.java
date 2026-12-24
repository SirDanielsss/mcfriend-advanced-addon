package net.donila.friend.client.skills;

import net.donila.friend.talk.Language;
import net.donila.friend.platform.ClientOnly;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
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
import net.donila.friend.skills.MineProgress;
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
public class MineScreen extends Screen {
    static final int OSH = 376;
    static final int SHEEP_PLURAL = 250;
    static final int F = 12;
    static final int SHP = 40;
    static final int STAKE = 70;
    static final int STEP2 = 46;
    static final int IW = 352;
    static final int IH = 226;
    static final int STOCK = 128;
    static final int TOP = 52;
    static final int DH = 13;
    static final int LOWER = 238;
    static final int TABLE_SH = 144;
    static final int TABLE_IN = 26;
    static final int CORNER2 = 30;
    static final int SQUEEZE = 14;
    static final int CHAIN_LIFTS = 16;
    static final int BRACKET = 7;
    static final int LEDGE_TOP = 6;
    static final int SHELF = 25;
    static final int RAILS_WITH_TOP = 4;
    static final int RAILS_FLOOR = 4;
    static final int RAILS_OFF_FROM_EDGE = 74;
    static final double RAILS_SHADOW_DH = 1.0;
    static final float CX = 188.0F;
    static final float CY = 125.0F;
    private static final Map<String, ResourceLocation> PICTURE = new HashMap<>();
    static final ResourceLocation FRAME_BOX = tr("frame");
    static final ResourceLocation FRAME_BOX_WIDTH = tr("frame_wide");
    static final ResourceLocation TABLE = tr("plaque");
    static final ResourceLocation TABLE_LETTERS = tr("plaque_letters");
    static final ResourceLocation TABLE_SHADOW = tr("plaque_shadow");
    static final ResourceLocation HAT = tr("header");
    static final ResourceLocation STEP = tr("steps");
    static final ResourceLocation SHADOW_WINDOW = tr("window_shadow");
    static final ResourceLocation BRACKET_RACK = tr("bracket_post");
    static final ResourceLocation BRACKET_BEAM = tr("bracket_beam");
    static final ResourceLocation RAILS_L = tr("rails_left");
    static final ResourceLocation RAILS_P = tr("rails_right");
    static final ResourceLocation SHADOW_RAILS_L = tr("rails_shadow_left");
    static final ResourceLocation SHADOW_RAILS_P = tr("rails_shadow_right");
    static final ResourceLocation LEDGE_LOWER = tr("ledge_low");
    static final ResourceLocation LEDGE_PLANK = tr("ledge_top");
    static final ResourceLocation LANTERN = tr("lantern");
    static final ResourceLocation HANDLE = tr("lantern_handle");
    static final ResourceLocation BODY = tr("lantern_body");
    static final ResourceLocation HOOK_L = tr("hook_left");
    static final ResourceLocation HOOK_P = tr("hook_right");
    static final ResourceLocation LINK = tr("chain_link");
    static final ResourceLocation RIB = tr("chain_edge");
    static final ResourceLocation LIGHT_N = tr("lantern_light");
    static final ResourceLocation CORE = tr("lantern_core");
    static final ResourceLocation CHAIN = fight("chain");
    static final ResourceLocation TROLL = fight("troll");
    static final ResourceLocation DIMMING = fight("backdrop");
    static final ResourceLocation LOCK_ZERO = fight("lock_wall_0");
    private static final ResourceLocation[] CORNER = new ResourceLocation[]{tr("corner_tl"), tr("corner_tr"), tr("corner_bl"), tr("corner_br")};
    private static final ResourceLocation LOCK = ResourceLocation.withDefaultNamespace("container/cartography_table/locked");
    private static final ResourceLocation SHADOW_MUG = McFriend.id("skills/branch_shadow");
    private static final ResourceLocation EXPERIENCE_BACKGROUND = ResourceLocation.withDefaultNamespace("hud/experience_bar_background");
    private static final ResourceLocation EXPERIENCE = ResourceLocation.withDefaultNamespace("hud/experience_bar_progress");
    private static final int SHADOW_SH = 832;
    private static final int SHADOW_IN = 580;
    static final List<MineScreen.Node> NODE = List.of(
        pickaxe(
            "к1",
            1,
            "wooden_pickaxe",
            List.of(),
            "Деревянная кирка",
            "Старая кирка ведьмы так и лежала у Бори без дела. Боря посмотрел, как ты копаешь, и решил попробовать сам!",
            "Боря научится пользоваться деревянной киркой."
        ),
        pickaxe(
            "к2",
            2,
            "stone_pickaxe",
            List.of(new MineScreen.Fan("golden_pickaxe", -32.0F)),
            "Каменная и золотая кирка",
            "Каменная кирка крепче старой и берёт уже железо! Золотая копает быстрее всех, но ломается почти сразу.",
            "Боря научится пользоваться каменной и золотой киркой."
        ),
        pickaxe(
            "к3",
            3,
            "iron_pickaxe",
            List.of(),
            "Железная кирка",
            "Настоящая кирка шахтёра! С ней Боре по силам и золото, и алмазы. Главное, не кричать от радости на всю пещеру, когда увидишь эти самые алмазы.",
            "Боря научится пользоваться железной киркой."
        ),
        pickaxe(
            "к4",
            4,
            "diamond_pickaxe",
            List.of(),
            "Алмазная кирка",
            "Кирка из алмазов, чтобы добывать алмазы! Боря так и не понял, как это работает. Но копать ей одно удовольствие.",
            "Боря научится пользоваться алмазной киркой."
        ),
        pickaxe(
            "к5",
            5,
            "netherite_pickaxe",
            List.of(),
            "Незеритовая кирка",
            "Самая крепкая кирка на свете, её не берёт даже лава! Сам Боря такую никогда не скрафтит. Только если ты подаришь.",
            "Боря научится пользоваться незеритовой киркой."
        ),
        thing2(
            "сам",
            2,
            3,
            "lantern",
            "к3",
            "Сам ходит в шахту",
            "Боря больше не боится темноты! Теперь он сам ходит в шахту, когда ему нужна руда. Или когда ты очень попросишь.",
            "Боря научится ходить в шахту без тебя, сам или по твоей просьбе."
        ),
        thing2(
            "удача1",
            0,
            3,
            "rabbit_foot",
            "Удача I",
            "Зачарование «Удача» на Борю почему-то не работает. Но Боря кот, поэтому у него есть своя удача. Не спрашивай, как это работает.",
            "Боря научится иногда добывать с блока больше руды."
        ),
        thing2(
            "удача2",
            0,
            4,
            "rabbit_foot",
            "Удача II",
            "Удача Бори растёт! Руда будто сама просится к нему в лапы.",
            "Боря будет чаще добывать с блока больше руды."
        ),
        thing2(
            "удача3",
            0,
            5,
            "rabbit_foot",
            "Удача III",
            "Самый везучий кот во всей шахте! Руда у него выпадает двойной так часто, что Боря перестал удивляться.",
            "Боря будет ещё чаще добывать с блока больше руды."
        ),
        thing2(
            "находки",
            2,
            4,
            "enchanted_book",
            "Находки",
            "Все коты носят друзьям подарки. Только Боря вместо мышей тащит из шахты кое-что поинтереснее!",
            "Боря научится приносить из шахты находки: зачарованные книги, золотые яблоки и пластинки."
        )
    );
    private static final Set<Integer> WITHOUT_LINK_N = Set.of(3);
    private final Set<Integer> showWall = new HashSet<>();
    private final Set<String> showNode = new HashSet<>();
    private boolean pickaxeFlared;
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
    private static final List<List<MineScreen.Shard>> SHARD_WALL = new ArrayList<>();
    private static final List<List<MineScreen.Shard>> SHARD_NODE = new ArrayList<>();
    private final SkillsScreen parent;
    private static final long BEGAN = Long.MIN_VALUE;
    private long openShort = Long.MIN_VALUE;
    private final Set<String> wasOpenShort = new HashSet<>();
    private boolean back;
    private MineScreen.Unlock unlock;
    private MineScreen.Taking take;
    private float k = 1.0F;
    private float x0;
    private float y0;
    private double p = 1.0;
    private double mouseX = -1.0;
    private double mouseY = -1.0;
    private static final int DEPARTURE = 160;
    private static final int RETURN = 120;
    private static final int HINT_TEXT_MS = 160;
    private final Map<String, MineScreen.Move> move2 = new HashMap<>();
    private MineScreen.Node under;
    private long hintTextWith = -1L;
    private TextureTarget sharp;
    private static final double INSIDE = 0.015625;
    private final Deque<int[]> shears = new ArrayDeque<>();
    private static List<MineScreen.Bond> linkNAll;
    private static final double GROWTH_ICON = 0.12;
    private static final MineScreen.ChainLink[] LINK_TOP;
    private static final MineScreen.ChainLink[] LINK_SIDE;
    private static final double LANTERN_BY_CORNER = 36.0;
    private static final double LANTERN_G = 1000.0;
    private static final double LANTERN_DIED_OUT = 1.4;
    private static final double LANTERN_OFF_FROM_WINDOW = 0.12;
    private static final int LANTERN_PASSAGE_WAY = 12;
    private static final double HAND_BOUND = Math.PI * 5.0 / 9.0;
    private static final double THROW_BOUND = Math.PI * 2.0 / 3.0;
    private static final double TAIL_OFF_FROM = 1.5;
    private static final double TAIL_DIED_OUT = 7.0;
    private final MineScreen.Lantern[] lantern = new MineScreen.Lantern[]{
        new MineScreen.Lantern(), new MineScreen.Lantern(), new MineScreen.Lantern(), new MineScreen.Lantern()
    };
    private long lanternT = -1L;
    private int grip = -1;
    private static final int TRANSFER = 190;

    private static ResourceLocation tr(String name) {
        return PICTURE.computeIfAbsent(name, i2 -> McFriend.id("textures/gui/skills/mine/" + i2 + ".png"));
    }

    private static ResourceLocation fight(String name) {
        return McFriend.id("textures/gui/skills/fight/" + name + ".png");
    }

    private static MineScreen.Node pickaxe(String id, int st, String icon, List<MineScreen.Fan> fan, String name, String joke, String give) {
        return new MineScreen.Node(id, 1, st, icon, -1, -2, -11.0F, 13.0F, fan, null, name, joke, give);
    }

    private static MineScreen.Node thing2(String id, int row, int st, String icon, String name, String joke, String give) {
        return thing2(id, row, st, icon, null, name, joke, give);
    }

    private static MineScreen.Node thing2(String id, int row, int st, String icon, String need, String name, String joke, String give) {
        return new MineScreen.Node(id, row, st, icon, 0, 0, 0.0F, 13.0F, List.of(), need, name, joke, give);
    }

    private static boolean pickaxe(MineScreen.Node n) {
        return "к1".equals(n.id());
    }

    private static MineScreen.Node node(String id) {
        for (MineScreen.Node n : NODE) {
            if (n.id().equals(id)) {
                return n;
            }
        }

        return null;
    }

    private static MineScreen.Node previous(MineScreen.Node n) {
        if (n.need() != null) {
            return node(n.need());
        }

        if (WITHOUT_LINK_N.contains(n.row())) {
            return null;
        }

        for (MineScreen.Node m : NODE) {
            if (m.row() == n.row() && m.st() == n.st() - 1) {
                return m;
            }
        }

        return null;
    }

    private static boolean onlyWall(MineScreen.Node n) {
        MineScreen.Node p = previous(n);
        return p == null || MineProgress.take(p.id());
    }

    private static int takeTo(int st) {
        int k = 0;

        for (MineScreen.Node n : NODE) {
            if (n.st() <= st && MineProgress.take(n.id())) {
                k++;
            }
        }

        return k;
    }

    private static int remained(int after) {
        return Math.max(0, MineProgress.NEED[after - 1] - takeTo(after));
    }

    private static boolean wallOpens(int after) {
        return remained(after) == 0;
    }

    private static boolean reachable(MineScreen.Node n) {
        if (MineProgress.take(n.id())) {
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

    private MineScreen.Kind kind(MineScreen.Node n) {
        if (this.take != null && this.take.n == n && !this.take.flared) {
            return MineScreen.Kind.MAY;
        } else if (this.pickaxeFlared && pickaxe(n)) {
            return MineScreen.Kind.MAY;
        } else if (MineProgress.take(n.id())) {
            return MineScreen.Kind.EXISTS;
        } else {
            return this.showNode.contains(n.id()) ? MineScreen.Kind.MAY : MineScreen.Kind.NO;
        }
    }

    private boolean opens(MineScreen.Node n) {
        return this.kind(n) != MineScreen.Kind.NO;
    }

    private void rememberShow() {
        MineProgress.show2(new ArrayList<>(this.showWall), new ArrayList<>(this.showNode));
    }

    private static double heldDown(double x, double a, double b) {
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

    private static double move2(double t, double t0, double t1) {
        double p = heldDown((t - t0) / Math.max(1.0, t1 - t0), 0.0, 1.0);
        return p >= 1.0 ? 1.0 : withFlight(p, 1.4);
    }

    private static double[] sizeWindow(double t) {
        double ex = move2(t, 0.0, 192.0);
        double ey = move2(t, 128.0, 320.0);
        return new double[]{14.0 + 174.0 * ex, 14.0 + 111.0 * ey};
    }

    private static double beganMug(int st, int row) {
        return 420.0 + (st - 1) * 80.0 + row * 30.0;
    }

    private static double endOpens() {
        double t = Math.max(Math.max(300.0, 320.0), Math.max(670.0, 790.0));
        t = Math.max(t, 530.0);

        for (MineScreen.Node n : NODE) {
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

    private static List<MineScreen.Shard> shard(int piece, long GRAIN) {
        FightScreen.Case with = new FightScreen.Case(GRAIN);
        List<MineScreen.Shard> out = new ArrayList<>();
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
                        new MineScreen.Shard(
                            i * piece, j * piece, xx - SH / 2.0, y - IN / 2.0, dx / len * sk + (with.next() - 0.5) * 30.0, dy / len * sk * 0.5 - 90.0 - 60.0 * with.next()
                        )
                    );
                }
            }
        }

        return out;
    }

    private static List<MineScreen.Spark> spark(MineScreen.Node n) {
        double h = 7.0;

        for (char c : n.id().toCharArray()) {
            h = (h * 31.0 + c) % 2.147483647E9;
        }

        FightScreen.Case with = new FightScreen.Case(h);
        int[] CV = new int[]{-1, -7859, -3168};
        List<MineScreen.Spark> out = new ArrayList<>();

        for (int i = 0; i < 12; i++) {
            double by = (-200.0 + 220.0 * (i + with.next()) / 12.0) * Math.PI / 180.0;
            double sk = 55.0 + 50.0 * with.next();
            out.add(
                new MineScreen.Spark(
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

    public MineScreen(SkillsScreen parent) {
        super(Component.literal(Language.tr("Шахта")));
        this.parent = parent;
        List<Integer> with = MineProgress.showWall();
        List<String> by = MineProgress.showNode();
        if (with != null && by != null) {
            this.showWall.addAll(with);
            this.showNode.addAll(by);
        } else {
            for (int i = 1; i <= 4; i++) {
                if (wallOpens(i)) {
                    this.showWall.add(i);
                }
            }

            for (MineScreen.Node n : NODE) {
                if (reachable(n)) {
                    this.showNode.add(n.id());
                }
            }

            this.rememberShow();
        }

        this.pickaxeFlared = MineProgress.take("к1") && !MineProgress.pickaxeShow();
        MineProgress.windowMineOpens();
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

        for (MineScreen.Node n : NODE) {
            if (reachable(n) || MineProgress.take(n.id())) {
                this.showNode.add(n.id());
            }
        }

        this.unlock = null;
        this.rememberShow();
        if (MineProgress.take("к1")) {
            MineProgress.showPickaxe();
            this.pickaxeFlared = false;
        }
    }

    private void arrangement() {
        Window window = this.minecraft.getWindow();
        int p = FightScreen.pixelsOnPrepPoint(window, 376, 250);
        double gs = window.getGuiScale();
        this.k = (float)(p / gs);
        this.x0 = (float)(Math.floor((window.getWidth() - 376 * p) / 2.0) / gs);
        this.y0 = (float)(Math.floor((window.getHeight() - 250 * p) / 2.0 + 3 * p) / gs);
        this.p = p;
    }

    private double pks(double v) {
        return Math.round(v * this.p) / this.p;
    }

    private MineScreen.Move move2(MineScreen.Node n) {
        return this.move2.computeIfAbsent(n.id(), id -> new MineScreen.Move());
    }

    private static int growth(double v) {
        return v > 0.66 ? 2 : (v > 0.2 ? 1 : 0);
    }

    private void pointAt(MineScreen.Node above, long now) {
        for (MineScreen.Node n : NODE) {
            MineScreen.Move x = this.move2(n);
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
        for (MineScreen.Move x : this.move2.values()) {
            if (x.go2) {
                double t = Math.min(1.0, (double)(now - x.t0) / (x.goals2 == 1 ? 160 : 120));
                x.v = x.goals2 == 1 ? x.offFrom + (1.0 - x.offFrom) * withFlight(t) : x.offFrom * (1.0 - smooth(t));
                x.go2 = t < 1.0;
            }
        }
    }

    private MineScreen.Node found() {
        if (this.openShort == -1L && this.unlock == null && this.grip < 0) {
            if (this.under != null && Math.hypot(this.mouseX + 0.5 - this.under.cx(), this.mouseY + 0.5 - this.under.cy()) <= 19.0) {
                return this.under;
            }

            for (MineScreen.Node n : NODE) {
                if (Math.hypot(this.mouseX + 0.5 - n.cx(), this.mouseY + 0.5 - n.cy()) <= 16.0) {
                    return n;
                }
            }

            return null;
        } else {
            return null;
        }
    }

    private void mouse(double mouseX, double mouseY) {
        this.arrangement();
        this.mouseX = Math.floor((mouseX - this.x0) / this.k);
        this.mouseY = Math.floor((mouseY - this.y0) / this.k);
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            this.mouse(mouseX, mouseY);
            if (this.openShort == -1L && this.unlock == null) {
                int i = this.lanternUnderMouse();
                if (i >= 0) {
                    this.grip = i;
                    this.under = null;
                    this.pointAt(null, Util.getMillis());
                    return true;
                }
            }

            MineScreen.Node n = this.found();
            if (n != null) {
                this.take2(n);
                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (this.grip >= 0) {
            this.mouse(mouseX, mouseY);
            return true;
        } else {
            return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
        }
    }

    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && this.grip >= 0) {
            this.grip = -1;
            return true;
        } else {
            return super.mouseReleased(mouseX, mouseY, button);
        }
    }

    private void take2(MineScreen.Node n) {
        if (this.openShort == -1L && this.unlock == null && this.take == null && this.kind(n) == MineScreen.Kind.MAY) {
            if (!pickaxe(n) && MineProgress.take2(n.id())) {
                this.take = new MineScreen.Taking(n, Util.getMillis());
            } else {
                z2((SoundEvent)SoundEvents.NOTE_BLOCK_BASS.value(), 0.35, 0.7);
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

            List<MineScreen.Node> who2 = new ArrayList<>();

            for (MineScreen.Node n : NODE) {
                if (!this.showNode.contains(n.id()) && reachable(n) && (with > 0 ? n.st() == with + 1 : !this.behindWall(n.st()))) {
                    who2.add(n);
                }
            }

            if (with > 0) {
                who2.sort(Comparator.comparingInt(MineScreen.Node::row));
            } else {
                if (who2.isEmpty()) {
                    return;
                }

                who2.sort(Comparator.comparingInt(MineScreen.Node::st).thenComparingInt(MineScreen.Node::row));
            }

            List<MineScreen.Breaks> breaks = new ArrayList<>();

            for (int j = 0; j < who2.size(); j++) {
                breaks.add(new MineScreen.Breaks(who2.get(j), (with > 0 ? 1150.0 : 150.0) + j * 300.0));
            }

            this.under = null;
            this.pointAt(null, Util.getMillis());
            this.unlock = new MineScreen.Unlock(with, breaks);
        }
    }

    private double endUnlock() {
        double t = this.unlock.with > 0 ? Math.max(1350.0, Math.max(1430.0, 1150.0)) : 0.0;

        for (MineScreen.Breaks l : this.unlock.breaks) {
            t = Math.max(t, l.t() + 250.0 + 900.0);
        }

        return t;
    }

    private void unlocked() {
        MineScreen.Unlock o = this.unlock;
        this.unlock = null;
        if (o.with > 0 && wallOpens(o.with)) {
            this.showWall.add(o.with);
        }

        for (MineScreen.Breaks l : o.breaks) {
            if (reachable(l.n()) || MineProgress.take(l.n().id())) {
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
        MineScreen.Unlock o = this.unlock;
        if (o.with > 0) {
            timeN(o.was, "тряска", 0.0, sight, () -> z2((SoundEvent)SoundEvents.ARMOR_EQUIP_CHAIN.value(), 0.25, scatter(0.05)));
            timeN(o.was, "поломка", 450.0, sight, () -> z2(SoundEvents.ITEM_BREAK, 0.25, 0.9));
            timeN(o.was, "цепь", 530.0, sight, () -> z2(SoundEvents.VAULT_OPEN_SHUTTER, 0.25, 1.0));
        }

        for (int j = 0; j < o.breaks.size(); j++) {
            MineScreen.Breaks l = o.breaks.get(j);
            int jj = j;
            timeN(o.was, "узел-тряска" + j, l.t(), sight, () -> z2((SoundEvent)SoundEvents.ARMOR_EQUIP_CHAIN.value(), 0.125, 1.25));
            timeN(o.was, "узел-ломка" + j, l.t() + 250.0, sight, () -> z2(SoundEvents.ITEM_BREAK, 0.15, 1.15 + 0.1 * jj));
        }
    }

    private void soundTake(double tr) {
        MineScreen.Taking in = this.take;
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
                if (this.pickaxeFlared) {
                    this.pickaxeFlared = false;
                    MineProgress.showPickaxe();
                    this.take = new MineScreen.Taking(node("к1"), now);
                } else {
                    this.next();
                }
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

        MineScreen.Node n2 = this.found();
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
        if (this.grip < 0) {
            this.mouseX = Math.floor((mouseX - this.x0) / this.k);
            this.mouseY = Math.floor((mouseY - this.y0) / this.k);
        }

        this.clock(now);
        this.lanternStep(now);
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
            this.hintText(context, this.under, now, (this.width - this.x0) / this.k, -this.y0 / this.k);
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
            quad(g, x0, y0, x1, y1, (float)(u0 / tw), (float)(v0 / th), (float)(u1 / tw), (float)(v1 / th));
        }
    }

    private static void quad(GuiGraphics g, double x0, double y0, double x1, double y1, float a0, float b0, float a1, float b1) {
        Matrix4f m = g.pose().last().pose();
        BufferBuilder bb = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        bb.addVertex(m, (float)x0, (float)y0, 0.0F).setUv(a0, b0);
        bb.addVertex(m, (float)x0, (float)y1, 0.0F).setUv(a0, b1);
        bb.addVertex(m, (float)x1, (float)y1, 0.0F).setUv(a1, b1);
        bb.addVertex(m, (float)x1, (float)y0, 0.0F).setUv(a1, b0);
        BufferUploader.drawWithShader(bb.buildOrThrow());
    }

    private static void picture2(GuiGraphics g, ResourceLocation tex, double x, double y, double w, double h, int u, int v, int uw, int vh, int tw, int th) {
        piece3(g, tex, x, y, x + w, y + h, u, v, u + uw, v + vh, tw, th);
    }

    private static void goals(GuiGraphics g, ResourceLocation tex, double x, double y, int w, int h) {
        picture2(g, tex, x, y, w, h, 0, 0, w, h, w, h);
    }

    private static void lightN(GuiGraphics g, ResourceLocation tex, double x0, double y0, double x1, double y1) {
        RenderSystem.enableBlend();
        RenderSystem.setShaderTexture(0, tex);
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.blendFuncSeparate(SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_COLOR, SourceFactor.ZERO, DestFactor.ONE);
        quad(g, x0, y0, x1, y1, 0.0F, 0.0F, 1.0F, 1.0F);
        RenderSystem.defaultBlendFunc();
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

    private static int withAlpha(int argb, double a) {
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
        double[] floor2 = opens ? new double[]{188.0, 125.0} : sizeWindow(t);
        double X = 188.0 - floor2[0];
        double Y = 125.0 - floor2[1];
        double w = 2.0 * floor2[0];
        double h = 2.0 * floor2[1];
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(188.0F, 125.0F, 0.0F);
        pose.scale((float)(floor2[0] / 188.0), (float)(floor2[1] / 125.0), 1.0F);
        picture2(g, SHADOW_WINDOW, -208.0, -145.0, 416.0, 290.0, 0, 0, 832, 580, 832, 580);
        pose.popPose();
        double inX = X + 12.0;
        double inY = Y + 12.0;
        double inW = w - 24.0;
        double inH = h - 24.0;
        if (inW > 0.0 && inH > 0.0) {
            flood(g, this.pks(inX), this.pks(inY), this.pks(inX + inW), this.pks(inY + inH), -15856624);
            this.shears(g, inX, inY, inX + inW, inY + inH);
            picture2(g, HAT, -116.0, this.pks(inY), 608.0, 40.0, 0, 0, 608, 40, 608, 40);
            this.railsInHat(g, X, w, inX, inY, inW, Math.min(inH, 40.0));
            this.ledgeHat(g, inY);

            for (int i = 0; i < 5; i++) {
                double a = smooth(heldDown((t - 330.0 - i * 70.0) / 180.0, 0.0, 1.0));
                if (!(a <= 0.0)) {
                    int xa = i == 0 ? 0 : 1 + i * 70;
                    int xb = i == 4 ? 352 : 1 + (i + 1) * 70;
                    color2(1.0, 1.0, 1.0, a);
                    picture2(g, STEP, 12 + xa, 52.0, xb - xa, 186.0, xa * 4, 0, (xb - xa) * 4, 744, 1408, 744);
                    resetColor();
                }
            }

            this.withoutShears(g);
        }

        if (w == 376.0 && h == 250.0) {
            picture2(g, FRAME_BOX, this.pks(X - 2.0), this.pks(Y - 2.0), 380.0, 254.0, 0, 0, 380, 254, 380, 254);
        } else {
            double RSH = 632.0;
            double RV = 506.0;
            double B = 14.0;
            double bt = B + 2.0;
            double dW = Math.min(w + 2.0, RSH + 2.0);
            double dH = Math.min(h + 2.0, RV + 2.0);
            this.stripe(g, 1.0, 2.0 + RV / 2.0 - dH / 2.0, bt, dH, X - 1.0, 125.0 - dH / 2.0);
            this.stripe(g, 2.0 + RSH - 12.0 - 1.0, 2.0 + RV / 2.0 - dH / 2.0, B, dH, X + w - 12.0 - 1.0, 125.0 - dH / 2.0);
            this.stripe(g, 2.0 + RSH / 2.0 - dW / 2.0, 1.0, dW, bt, 188.0 - dW / 2.0, Y - 1.0);
            this.stripe(g, 2.0 + RSH / 2.0 - dW / 2.0, 2.0 + RV - 12.0 - 1.0, dW, B, 188.0 - dW / 2.0, Y + h - 12.0 - 1.0);
        }

        this.bracket(g, X, Y, w, h);
        this.corner(g, 0, X - 2.0, Y - 2.0);
        this.corner(g, 1, X + w + 2.0 - 30.0, Y - 2.0);
        this.corner(g, 2, X - 2.0, Y + h + 2.0 - 30.0);
        this.corner(g, 3, X + w + 2.0 - 30.0, Y + h + 2.0 - 30.0);
        double ao = smooth(heldDown((t - 330.0) / 200.0, 0.0, 1.0));
        if (ao > 0.0) {
            this.experience(g, ao);
        }

        this.linkN(g, t);
        List<MineScreen.Node> visible = new ArrayList<>();
        Map<MineScreen.Node, double[]> measure = new HashMap<>();

        for (MineScreen.Node n : NODE) {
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

        MineScreen.Node isTaken = this.take != null && opens ? this.take.n : null;

        for (MineScreen.Node n : visible) {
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

        for (MineScreen.Node n : visible) {
            if (n != isTaken) {
                double m = measure.get(n)[0];
                pose.pushPose();
                pose.translate(n.cx(), n.cy(), 0.0F);
                pose.scale((float)m, (float)m, 1.0F);
                sprite(g, this.ringShape2(n, opens ? growth(this.move2(n).v) : 0, false), -24, -24, 48, 48);
                pose.popPose();
            }
        }

        List<MineScreen.Node> alongOrder = new ArrayList<>(visible);
        alongOrder.sort(Comparator.comparingDouble(nx -> this.move2(nx).v));
        int layer2 = 0;

        for (MineScreen.Node n : alongOrder) {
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
        g.flush();
        this.drawPicLantern(g, X, Y, w, h);
        double pt = opens ? 1.0 : (t - 250.0) / 420.0;
        if (pt > 0.0) {
            double m = pt >= 1.0 ? 1.0 : springy(pt, 1.25, 0.8);
            if (Math.abs(m - 1.0) < 0.005) {
                m = 1.0;
            }

            double trX = 116.0;
            double trY = Y - 7.0;
            if (m == 1.0) {
                this.table(g, this.pks(trX), this.pks(trY));
            } else if (m > 0.001) {
                pose.pushPose();
                pose.translate(trX + 72.0, trY + 13.0, 0.0);
                pose.scale((float)m, (float)m, 1.0F);
                this.table(g, -72.0, -13.0);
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
            piece3(g, FRAME_BOX_WIDTH, this.pks(dx), this.pks(dy), this.pks(dx + sw), this.pks(dy + sh), sx, sy, sx + sw, sy + sh, 636, 510);
        }
    }

    private void corner(GuiGraphics g, int i, double x, double y) {
        picture2(g, CORNER[i], this.pks(x), this.pks(y), 30.0, 30.0, 0, 0, 30, 30, 30, 30);
    }

    private void bracket(GuiGraphics g, double X, double Y, double w, double h) {
        int floor2 = 3;

        for (double sy : new double[]{Y + 12.0 + 40.0 - floor2, Y + 12.0 + 40.0 + Math.floor((h - 24.0 - 40.0) / 2.0) - floor2}) {
            if (sy > Y + 30.0 && sy + 7.0 < Y + h - 30.0) {
                goals(g, BRACKET_RACK, this.pks(X - 2.0), this.pks(sy - 1.0), 16, 9);
                goals(g, BRACKET_RACK, this.pks(X + w - 12.0 - 2.0), this.pks(sy - 1.0), 16, 9);
            }
        }

        for (double sx : new double[]{X + Math.floor(w / 4.0) - floor2, X + Math.floor(3.0 * w / 4.0) - floor2}) {
            if (sx > X + 30.0 && sx + 7.0 < X + w - 30.0) {
                goals(g, BRACKET_BEAM, this.pks(sx - 1.0), this.pks(Y - 2.0), 9, 16);
                goals(g, BRACKET_BEAM, this.pks(sx - 1.0), this.pks(Y + h - 12.0 - 2.0), 9, 16);
            }
        }
    }

    private void railsInHat(GuiGraphics g, double X, double w, double inX, double inY, double inW, double shH) {
        if (!(shH <= 0.0)) {
            this.shears(g, inX, inY, inX + inW, inY + shH);
            double trW = 64.0;
            double trH = 34.0;
            double y = inY + 4.0;

            for (int sides = 0; sides < 2; sides++) {
                double cx = sides == 0 ? X + 74.0 : X + w - 74.0;
                double x = Math.round(cx - 28.0);
                double trX = sides == 0 ? x - 4.0 : x - 4.0 + 2.0;
                picture2(g, sides == 0 ? SHADOW_RAILS_L : SHADOW_RAILS_P, trX, y - 4.0, trW, trH, 0, 0, 256, 136, 256, 136);
                goals(g, sides == 0 ? RAILS_L : RAILS_P, this.pks(x), this.pks(y), 56, 26);
            }

            this.withoutShears(g);
        }
    }

    private void ledgeHat(GuiGraphics g, double inY) {
        picture2(g, LEDGE_LOWER, -116.0, this.pks(inY + 25.0), 608.0, 13.0, 0, 0, 608, 13, 608, 13);
        picture2(g, LEDGE_PLANK, -116.0, this.pks(inY), 608.0, 9.0, 0, 0, 608, 9, 608, 9);
    }

    private void table(GuiGraphics g, double x, double y) {
        picture2(g, TABLE, x, y, 144.0, 26.0, 0, 0, 144, 26, 144, 26);
        if (Language.isRussian()) {
            picture2(g, TABLE_SHADOW, x, y, 144.0, 26.0, 0, 0, 576, 104, 576, 104);
            picture2(g, TABLE_LETTERS, x, y, 144.0, 26.0, 0, 0, 144, 26, 144, 26);
        } else {
            // The shadow and letters pictures spell "Шахта" between x 39 and 108: keep only the pickaxes at the ends.
            picture2(g, TABLE_SHADOW, x, y, 39.0, 26.0, 0, 0, 156, 104, 576, 104);
            picture2(g, TABLE_SHADOW, x + 108.0, y, 36.0, 26.0, 432, 0, 144, 104, 576, 104);
            picture2(g, TABLE_LETTERS, x, y, 39.0, 26.0, 0, 0, 39, 26, 144, 26);
            picture2(g, TABLE_LETTERS, x + 108.0, y, 36.0, 26.0, 108, 0, 36, 26, 144, 26);
            g.drawCenteredString(this.font, this.title, (int)Math.round(x + 72), (int)Math.round(y + 9), 0xFFFFFFFF);
            g.flush();
        }
    }

    private void experience(GuiGraphics g, double a) {
        int ox = 188;
        int oy = 43;
        color2(1.0, 1.0, 1.0, a);
        sprite(g, EXPERIENCE_BACKGROUND, ox - 91, oy, 182, 5);
        int pW = (int)Math.floor(182.0F * MineProgress.share2());
        if (pW > 0) {
            spriteFromTheLeft(g, EXPERIENCE, ox - 91, oy, 182, 5, pW);
        }

        resetColor();
        String lvl = String.valueOf(MineProgress.levelN());
        this.traceAround(g, lvl, ox - this.font.width(lvl) / 2 + 1, oy - 9, -8323296, a);
        int points = MineProgress.points();
        if (points > 0) {
            String so = Language.tr("Очки: ") + points;
            this.text(g, so, 356 - this.font.width(so), oy - 2, withAlpha(-8323296, a), true);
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

    private static List<MineScreen.Bond> linkN() {
        if (linkNAll != null) {
            return linkNAll;
        }

        List<MineScreen.Bond> all = new ArrayList<>();

        for (int r = 0; r < 4; r++) {
            if (!WITHOUT_LINK_N.contains(r)) {
                List<MineScreen.Node> row = new ArrayList<>();

                for (MineScreen.Node n : NODE) {
                    if (n.row() == r) {
                        row.add(n);
                    }
                }

                row.sort(Comparator.comparingInt(MineScreen.Node::st));

                for (int k = 1; k < row.size(); k++) {
                    MineScreen.Node a = row.get(k - 1);
                    MineScreen.Node b = row.get(k);
                    all.add(new MineScreen.Bond(a, b, pointPath(new int[][]{{(int)a.cx(), (int)a.cy()}, {(int)b.cx(), (int)b.cy()}})));
                }
            }
        }

        for (MineScreen.Node n : NODE) {
            if (n.need() != null) {
                MineScreen.Node a = node(n.need());
                int ax = (int)a.cx();
                int ay = (int)a.cy();
                int bx = (int)n.cx();
                int by = (int)n.cy();
                int d = 4;
                int x = ax - 26;
                int vn = by == ay ? 1 : Integer.signum(by - ay);
                all.add(new MineScreen.Bond(a, n, pointPath(new int[][]{{ax, ay}, {x + d, ay}, {x, ay + vn * d}, {x, by - vn * d}, {x + d, by}, {bx, by}})));
            }
        }

        linkNAll = all;
        return all;
    }

    private void linkN(GuiGraphics g, double t) {
        boolean opens = Double.isInfinite(t);
        List<MineScreen.Bond> all = linkN();
        int[] howMany = new int[all.size()];

        for (int i = 0; i < all.size(); i++) {
            MineScreen.Bond with = all.get(i);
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
                MineScreen.Bond withX = all.get(ix);
                int c = this.opens(withX.a()) && this.opens(withX.b()) ? -1 : -8224120;

                for (int j = 0; j < howMany[ix]; j++) {
                    int[] p = withX.point2().get(j);
                    g.fill(p[0], p[1], p[0] + 1, p[1] + 1, c);
                }
            }
        });
    }

    private ResourceLocation ringShape2(MineScreen.Node n, int growth, boolean white) {
        return McFriend.id("skills/fight/ring_" + n.st() + "_" + growth + (white ? "_white" : (this.kind(n) == MineScreen.Kind.EXISTS ? "" : "_dark")));
    }

    private void object(GuiGraphics g, String name, float handX, float handY, double x, double y, double scale, double corner2, boolean darker, double shadow, double a) {
        if (!(a <= 0.001)) {
            PoseStack pose = g.pose();
            pose.pushPose();
            double px = handX * scale;
            double py = handY * scale;
            pose.translate(x + px, y + py, 0.0);
            if (corner2 != 0.0) {
                pose.mulPose(Axis.ZP.rotationDegrees((float)corner2));
            }

            pose.translate(-16.0 * scale - px, -16.0 * scale - py, 0.0);
            ResourceLocation tex = tr("icon_" + name + (darker && shadow <= 0.0 ? "_dark" : ""));
            if (shadow > 0.0) {
                color2(0.0, 0.0, 0.0, shadow * a);
            } else {
                color2(1.0, 1.0, 1.0, a);
            }

            picture2(g, tex, 0.0, 0.0, 32.0 * scale, 32.0 * scale, 0, 0, 128, 128, 128, 128);
            resetColor();
            pose.popPose();
        }
    }

    private void iconAtRest(GuiGraphics g, MineScreen.Node n) {
        boolean darker = this.kind(n) != MineScreen.Kind.EXISTS;
        double x = n.cx() + n.sx();
        double y = n.cy() + n.sy();
        this.object(g, n.icon(), n.handX(), n.handY(), x, y + 2.0, 1.0, 0.0, false, 0.6, 1.0);
        this.object(g, n.icon(), n.handX(), n.handY(), x, y, 1.0, 0.0, darker, 0.0, 1.0);
    }

    private void tool(GuiGraphics g, MineScreen.Node n, double f) {
        if (f <= 0.001) {
            this.iconAtRest(g, n);
        } else {
            MineScreen.Kind in = this.kind(n);
            boolean darker = in != MineScreen.Kind.EXISTS;
            double lightN = in == MineScreen.Kind.MAY ? Math.min(1.0, Math.max(0.0, f)) : 0.0;
            double cx = n.cx() + n.sx();
            double cy = n.cy() + n.sy() - f;
            double toward = 1.0 + 0.12 * f;
            double kt = 1.0 + 0.04 * f;
            double shift = 2.0 + f;
            double al = Math.min(1.0, Math.max(0.0, f * 4.0));
            double shadow = 0.6 - 0.1 * f;
            boolean pair = n.fan().size() == 1;
            double own = pair ? -n.fan().get(0).corner2() / 2.0F : 0.0;

            for (MineScreen.Fan time : n.fan()) {
                double corner2 = (pair ? time.corner2() / 2.0F : time.corner2()) * f;
                this.object(g, time.icon(), n.handX(), n.handY(), cx, cy + shift, kt, corner2, false, shadow, al);
            }

            this.object(g, n.icon(), n.handX(), n.handY(), cx, cy + shift, kt, own * f, false, shadow, 1.0);

            for (MineScreen.Fan time : n.fan()) {
                double corner2 = (pair ? time.corner2() / 2.0F : time.corner2()) * f;
                this.object(g, time.icon(), n.handX(), n.handY(), cx, cy, toward, corner2, darker, 0.0, al);
                if (lightN > 0.0) {
                    this.object(g, time.icon(), n.handX(), n.handY(), cx, cy, toward, corner2, false, 0.0, al * lightN);
                }
            }

            this.object(g, n.icon(), n.handX(), n.handY(), cx, cy, toward, own * f, darker, 0.0, 1.0);
            if (lightN > 0.0) {
                this.object(g, n.icon(), n.handX(), n.handY(), cx, cy, toward, own * f, false, 0.0, lightN);
            }
        }
    }

    private void lock(GuiGraphics g, MineScreen.Node n, double sight) {
        if (this.kind(n) == MineScreen.Kind.NO) {
            double dx = 0.0;
            double dy = 0.0;
            if (this.unlock != null && sight >= 0.0) {
                for (MineScreen.Breaks l : this.unlock.breaks) {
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
        double x0 = 12.0;
        double y0 = 12.0;
        double x1 = 364.0;
        double y1 = 238.0;
        if (!opens) {
            x0 = Math.max(x0, X + 12.0);
            x1 = Math.max(x0, Math.min(x1, X + w - 12.0));
            y0 = Math.max(y0, Y + 12.0);
            y1 = Math.max(y0, Math.min(y1, Y + h - 12.0));
        }

        this.shears(g, x0, y0, x1, y1);

        for (int i = 1; i < 5; i++) {
            double ts = this.dimmer(i + 1, sight);
            if (!(ts <= 0.0)) {
                double a = opens ? 1.0 : smooth(heldDown((t - 330.0 - i * 70.0) / 180.0, 0.0, 1.0));
                if (!(a <= 0.0)) {
                    int xa = 1 + i * 70;
                    int xb = i == 4 ? 352 : 1 + (i + 1) * 70;
                    g.fill(12 + xa, 52, 12 + xb, 238, withAlpha(-16251382, ts));
                }
            }
        }

        this.wall2(g, t, sight);
        this.withoutShears(g);
        this.lockWall(g, t, sight);
    }

    private void wall2(GuiGraphics g, double t, double sight) {
        boolean opens = Double.isInfinite(t);
        int lifts = 68;
        int vc = (int)Math.ceil(19.5) * 12;

        for (int with = 1; with <= 4; with++) {
            double a = opens ? 1.0 : smooth(heldDown((t - 330.0 - with * 70.0) / 180.0, 0.0, 1.0));
            if (!(a <= 0.0)) {
                double end = this.closes(with) ? 238.0 : lifts;
                if (this.unlock != null && sight >= 0.0 && this.unlock.with == with) {
                    end = 238.0 - (238 - lifts) * chainMove((sight - 530.0) / 900.0);
                }

                double kind = end - 52.0;
                if (!(kind <= 0.0)) {
                    int SEAM = 13 + with * 70;
                    double ys = 52.0 - (vc - kind) % 12.0;

                    for (int shadow = 1; shadow >= 0; shadow--) {
                        this.shears(g, SEAM - 3 + shadow, 52 + shadow, SEAM + 3 + shadow, 52 + shadow + kind);
                        if (shadow == 1) {
                            color2(0.0, 0.0, 0.0, 0.5 * a);
                        } else {
                            color2(1.0, 1.0, 1.0, a);
                        }

                        for (double y = ys; y < 52.0 + kind; y += 12.0) {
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
        double ser = 145.0;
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
                    pose.translate(13 + with * 70 + dx, ser + dy, 0.0);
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
            this.shears(g, 12.0, 12.0, 364.0, 238.0);
            if (this.unlock.with > 0) {
                this.heap(g, SHARD_WALL.get(this.unlock.with - 1), 13 + this.unlock.with * 70, 145.0, (sight - 450.0) / 1000.0, 4, T);
            }

            for (int j = 0; j < this.unlock.breaks.size(); j++) {
                MineScreen.Breaks l = this.unlock.breaks.get(j);
                this.heap(g, SHARD_NODE.get(j % SHARD_NODE.size()), l.n().cx(), l.n().cy(), (sight - l.t() - 250.0) / 1000.0, 2, T);
            }

            this.withoutShears(g);
        }
    }

    private void heap(GuiGraphics g, List<MineScreen.Shard> piece2, double x0, double y0, double τ, int piece, double T) {
        if (!(τ < 0.0) && !(τ > T)) {
            double a = τ < T * 0.66 ? 1.0 : Math.max(0.0, 1.0 - (τ - T * 0.66) / (T * 0.34));
            PoseStack pose = g.pose();
            color2(1.0, 1.0, 1.0, a);

            for (MineScreen.Shard o : piece2) {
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

    private void takeFrame(GuiGraphics g, MineScreen.Node n, long now) {
        double tr = now - this.take.t0;
        double s = tr < 70.0 ? 1.0 + 0.16 * (1.0 - Math.pow(1.0 - tr / 70.0, 2.0)) : 1.0 + FightScreen.swingIdle((tr - 70.0) / 1000.0, 0.16, 9.0, 24.1660973353061);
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
        this.shears(g, 12.0, 12.0, 364.0, 238.0);

        for (MineScreen.Spark i2 : this.take.spark) {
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

    private static MineScreen.Place[] placeLantern(double X, double Y, double w, double h) {
        MineScreen.Place[] all = new MineScreen.Place[4];
        int floor2 = 3;
        if (w >= 104.0 && h >= 64.0) {
            double pY = Y + 12.0 + 1.0 + 6.0;
            all[0] = new MineScreen.Place(X + 36.0, pY, 0, LINK_TOP, 1, null, 0.0, 0.0);
            all[1] = new MineScreen.Place(X + w - 36.0, pY, 0, LINK_TOP, 1, null, 0.0, 0.0);
        }

        double sy = Y + 12.0 + 40.0 + Math.floor((h - 24.0 - 40.0) / 2.0) - floor2;
        if (sy > Y + 30.0 && sy + 50.0 < Y + h - 30.0) {
            int chain = 12;
            all[2] = new MineScreen.Place(X + 12.0 + 7.0, sy + 7.0, chain, LINK_SIDE, 2, HOOK_L, X + 12.0 - 1.0, sy);
            all[3] = new MineScreen.Place(X + w - 12.0 - 8.0, sy + 7.0, chain, LINK_SIDE, 2, HOOK_P, X + w - 12.0 - 10.0, sy);
        }

        return all;
    }

    private static double length(MineScreen.Place m) {
        double s = 0.0;

        for (MineScreen.ChainLink z2 : m.link()) {
            s += z2.L();
        }

        return s;
    }

    private static double[][] pointLantern(MineScreen.Place m, double[] corner) {
        int n = m.link().length;
        double[] xs = new double[n];
        double[] ys = new double[n];
        double x = m.px();
        double y = m.py();

        for (int k = 0; k < n; k++) {
            double a = corner != null ? corner[k] : 0.0;
            x += m.link()[k].L() * Math.sin(a);
            y += m.link()[k].L() * Math.cos(a);
            xs[k] = x;
            ys[k] = y;
        }

        return new double[][]{xs, ys};
    }

    private static double[] cornerLantern(MineScreen.Place m, MineScreen.Lantern f) {
        int n = m.link().length;
        double[] out = new double[n];
        double x = m.px();
        double y = m.py();

        for (int k = 0; k < n; k++) {
            out[k] = Math.atan2(f.x[k] - x, f.y[k] - y);
            x = f.x[k];
            y = f.y[k];
        }

        return out;
    }

    private static double[] glassLantern(MineScreen.Place m, MineScreen.Lantern f) {
        double[][] tr = f != null && f.x != null && f.x.length == m.link().length ? pointLantern(m, cornerLantern(m, f)) : pointLantern(m, null);
        int n = tr[0].length;
        return new double[]{tr[0][n - 1], tr[1][n - 1]};
    }

    private double[] goalsHand(MineScreen.Place m, MineScreen.Lantern f) {
        double R = 0.0;

        for (int k = 0; k <= m.gripBehind(); k++) {
            R += m.link()[k].L();
        }

        double cmX = f.offset ? f.cmX : 0.0;
        double cmY = f.offset ? f.cmY : 0.0;
        double x = this.mouseX + 0.5 + cmX - m.px();
        double y = this.mouseY + 0.5 + cmY - m.py();
        double a = Math.max(-Math.PI * 5.0 / 9.0, Math.min(Math.PI * 5.0 / 9.0, Math.atan2(x, y)));
        double r = Math.max(3.0, Math.min(R - 0.05, Math.hypot(x, y)));
        return new double[]{m.px() + r * Math.sin(a), m.py() + r * Math.cos(a)};
    }

    private double[] windowNow(long now) {
        if (this.openShort != -1L && this.openShort != Long.MIN_VALUE) {
            double[] floor2 = sizeWindow(now - this.openShort);
            return new double[]{188.0 - floor2[0], 125.0 - floor2[1], 2.0 * floor2[0], 2.0 * floor2[1]};
        } else {
            return new double[]{0.0, 0.0, 376.0, 250.0};
        }
    }

    private void lanternStep(long now) {
        double dt = this.lanternT < 0L ? 0.0 : Math.min((now - this.lanternT) / 1000.0, 0.03333333333333333);
        this.lanternT = now;
        double[] o = this.windowNow(now);
        MineScreen.Place[] place2 = placeLantern(o[0], o[1], o[2], o[3]);

        for (int i = 0; i < 4; i++) {
            MineScreen.Place m = place2[i];
            MineScreen.Lantern f = this.lantern[i];
            if (m == null) {
                f.x = null;
            } else {
                MineScreen.ChainLink[] zv = m.link();
                int n = zv.length;
                int with = n - 1;
                double R = length(m);
                boolean caught = this.grip == i;
                if (f.x == null || f.x.length != n) {
                    double[][] tr = pointLantern(m, null);
                    f.x = tr[0];
                    f.y = tr[1];
                    f.hp = (double[])tr[0].clone();
                    f.upShort = (double[])tr[1].clone();
                    f.x0 = m.px();
                    f.y0 = m.py();
                    f.calm = true;
                    f.hold = false;
                    f.span = 0.0;
                    if (this.openShort != -1L && m.hook() != null) {
                        for (int k = 0; k < n; k++) {
                            double d3 = (f.y[k] - m.py()) / R;
                            f.hp[k] = f.hp[k] + (i == 2 ? 1 : -1) * 0.8 * d3 * d3;
                        }

                        f.calm = false;
                    }
                }

                if (!f.calm || caught || m.px() != f.x0 || m.py() != f.y0) {
                    double nose = 0.88;
                    double dx = (m.px() - f.x0) * nose;
                    double dy = (m.py() - f.y0) * nose;
                    f.x0 = m.px();
                    f.y0 = m.py();

                    for (int k = 0; k < n; k++) {
                        f.x[k] = f.x[k] + dx;
                        f.y[k] = f.y[k] + dy;
                        f.hp[k] = f.hp[k] + dx;
                        f.upShort[k] = f.upShort[k] + dy;
                    }

                    if (dt > 0.0) {
                        if (f.hold && !caught) {
                            double stock = Math.max(0.0, f.y[with] - (m.py() + R * Math.cos(Math.PI * 2.0 / 3.0)));
                            double may = dt * Math.sqrt(2000.0 * stock);
                            double v = Math.hypot(f.x[with] - f.hp[with], f.y[with] - f.upShort[with]);
                            if (v > may) {
                                double toward = may / v;

                                for (int k = 0; k < n; k++) {
                                    f.hp[k] = f.x[k] - (f.x[k] - f.hp[k]) * toward;
                                    f.upShort[k] = f.y[k] - (f.y[k] - f.upShort[k]) * toward;
                                }
                            }
                        }

                        double tail = !caught && this.openShort == -1L ? Math.max(0.0, 1.0 - f.span / 1.5) : 0.0;
                        double zat = Math.exp(-(1.4 + 7.0 * tail) * dt);
                        double gg = 1000.0 * dt * dt;

                        for (int k = 0; k < n; k++) {
                            double vx = (f.x[k] - f.hp[k]) * zat;
                            double vy = (f.y[k] - f.upShort[k]) * zat;
                            f.hp[k] = f.x[k];
                            f.upShort[k] = f.y[k];
                            f.x[k] = f.x[k] + vx;
                            f.y[k] = f.y[k] + (vy + gg);
                        }

                        int h = m.gripBehind();
                        if (caught && !f.hold) {
                            double[][] along = pointLantern(m, cornerLantern(m, f));
                            f.offset = h != n - 1;
                            if (f.offset) {
                                f.cmX = along[0][h] - this.mouseX - 0.5;
                                f.cmY = along[1][h] - this.mouseY - 0.5;
                            }
                        }

                        if (caught) {
                            double[] r2 = this.goalsHand(m, f);
                            f.x[h] = r2[0];
                            f.y[h] = r2[1];
                        }

                        double[] obr = new double[n];

                        for (int k = 0; k < n; k++) {
                            obr[k] = caught && k == h ? 0.0 : 1.0 / zv[k].m();
                        }

                        for (int passageWay = 0; passageWay < 12; passageWay++) {
                            for (int j = 0; j < n; j++) {
                                int k = passageWay % 2 == 1 ? n - 1 - j : j;
                                double ax = k > 0 ? f.x[k - 1] : m.px();
                                double ay = k > 0 ? f.y[k - 1] : m.py();
                                double wa = k > 0 ? obr[k - 1] : 0.0;
                                double wb = obr[k];
                                if (wa + wb != 0.0) {
                                    double ex = f.x[k] - ax;
                                    double ey = f.y[k] - ay;
                                    double d = Math.hypot(ex, ey);
                                    if (d == 0.0) {
                                        d = 1.0E-6;
                                    }

                                    double misc = (d - zv[k].L()) / d / (wa + wb);
                                    if (k > 0) {
                                        f.x[k - 1] = f.x[k - 1] + ex * misc * wa;
                                        f.y[k - 1] = f.y[k - 1] + ey * misc * wa;
                                    }

                                    f.x[k] = f.x[k] - ex * misc * wb;
                                    f.y[k] = f.y[k] - ey * misc * wb;
                                }
                            }
                        }
                    }

                    double[][] tr = pointLantern(m, null);
                    double[][] along = pointLantern(m, cornerLantern(m, f));
                    double disable = 0.0;
                    double speed = 0.0;

                    for (int k = 0; k < n; k++) {
                        disable = Math.max(disable, Math.hypot(along[0][k] - tr[0][k], along[1][k] - tr[1][k]));
                        speed = Math.max(speed, Math.hypot(f.x[k] - f.hp[k], f.y[k] - f.upShort[k]));
                    }

                    f.hold = caught;
                    if (!caught && disable < 0.1 && speed < 0.02) {
                        f.x = tr[0];
                        f.y = tr[1];
                        f.hp = (double[])tr[0].clone();
                        f.upShort = (double[])tr[1].clone();
                        f.calm = true;
                        f.span = 0.0;
                    } else {
                        f.calm = false;
                        if (dt > 0.0) {
                            double v = Math.hypot(f.x[with] - f.hp[with], f.y[with] - f.upShort[with]) / dt;
                            double H = Math.max(0.0, tr[1][with] - f.y[with]) + v * v / 2000.0;
                            f.span = Math.sqrt(2.0 * R * H);
                        }
                    }
                }
            }
        }
    }

    private void drawPicLantern(GuiGraphics g, double X, double Y, double w, double h) {
        MineScreen.Place[] place2 = placeLantern(X, Y, w, h);

        for (int i = 0; i < 4; i++) {
            MineScreen.Place m = place2[i];
            if (m != null) {
                double[] with = glassLantern(m, this.lantern[i]);
                lightN(g, LIGHT_N, with[0] - 26.0, with[1] - 26.0, with[0] + 26.0, with[1] + 26.0);
                lightN(g, CORE, with[0] - 9.0, with[1] - 9.0, with[0] + 9.0, with[1] + 9.0);
            }
        }

        PoseStack pose = g.pose();

        for (int i = 0; i < 4; i++) {
            MineScreen.Place m = place2[i];
            if (m != null) {
                MineScreen.Lantern f = this.lantern[i];
                if (m.hook() != null) {
                    goals(g, m.hook(), this.pks(m.kx()), this.pks(m.ky()), 11, 8);
                }

                if (f.x != null && !f.calm && f.x.length == m.link().length) {
                    double[] corner = cornerLantern(m, f);
                    double x = m.px();
                    double y = m.py();

                    for (int k = 0; k < m.link().length; k++) {
                        MineScreen.ChainLink z2 = m.link()[k];
                        pose.pushPose();
                        pose.translate(x, y, 0.0);
                        pose.mulPose(Axis.ZP.rotation((float)(-corner[k])));
                        picture2(g, z2.tex(), z2.ox(), z2.oy(), z2.w(), z2.h(), 0, 0, z2.w(), z2.h(), z2.w(), z2.h());
                        pose.popPose();
                        x += z2.L() * Math.sin(corner[k]);
                        y += z2.L() * Math.cos(corner[k]);
                    }
                } else {
                    if (m.chain() > 0) {
                        goals(g, CHAIN, this.pks(m.px() - 3.0), this.pks(m.py()), 6, 12);
                    }

                    goals(g, LANTERN, this.pks(m.px() - 16.0), this.pks(m.py() + m.chain() - 2.0), 32, 32);
                }
            }
        }
    }

    private int lanternUnderMouse() {
        if (this.openShort == -1L && this.unlock == null) {
            MineScreen.Place[] place2 = placeLantern(0.0, 0.0, 376.0, 250.0);

            for (int i = 0; i < 4; i++) {
                MineScreen.Place m = place2[i];
                if (m != null) {
                    double[] with = glassLantern(m, this.lantern[i]);
                    if (Math.hypot(this.mouseX + 0.5 - with[0], this.mouseY + 0.5 - with[1]) <= 11.0) {
                        return i;
                    }
                }
            }

            return -1;
        } else {
            return -1;
        }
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

    private List<FightScreen.TextRow> lines2(MineScreen.Node n) {
        List<FightScreen.TextRow> line = new ArrayList<>();
        line.add(new FightScreen.TextRow(n.name(), 16777215));

        for (String s : this.transfer(n.joke())) {
            line.add(new FightScreen.TextRow(s, 11184810));
        }

        for (String s : this.transfer(n.give())) {
            line.add(new FightScreen.TextRow(s, 5636095));
        }

        if ("сам".equals(n.id())) {
            line.add(new FightScreen.TextRow("Пока очень забаговано", 16733525));
        }

        MineScreen.Kind in = this.kind(n);
        if (in != MineScreen.Kind.EXISTS && (this.take == null || this.take.n != n)) {
            if (pickaxe(n)) {
                line.add(new FightScreen.TextRow("Откроется сама, в шахте с тобой", 9079434));
            } else if (MineProgress.soon(n.id())) {
                line.add(new FightScreen.TextRow("Скоро", 9079434));
            } else if (in == MineScreen.Kind.MAY) {
                FightScreen.TextRow s = new FightScreen.TextRow("Можно взять — нужно очко", 16755200);
                s.tail = Language.tr(FightScreen.EASTER_EGG);
                s.tail2 = Language.tr(FightScreen.EASTER_EGG_2);
                line.add(s);
            } else {
                if (this.behindWall(n.st())) {
                    line.add(new FightScreen.TextRow("Откроется позже", 9079434));
                }

                MineScreen.Node p = previous(n);
                if (p != null && !MineProgress.take(p.id())) {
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
            w += (int)Math.round((this.font.width(s.tail2) + 4 + FightScreen.PICTURE_SH) * s.wider2);
        }

        return w;
    }

    private void hintText(GuiGraphics g, MineScreen.Node n, long now, float right, float withTop) {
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
        boolean down = cy - 12 - h - 4 < withTop + 4.0F;
        int ay = down ? cy + 12 : cy - 12;
        boolean RIGHT = cx + 12 + w + 8 <= right;
        int ox = RIGHT ? cx + 12 : cx - 12;
        int x = RIGHT ? ox + 4 : ox - w - 4;
        int y = down ? ay + 4 : ay - h - 4;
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
                    picture2(g, TROLL, x2 + this.font.width(s.tail2) + 4, yy + 4 - 6.0, FightScreen.PICTURE_SH, 12.0, 0, 0, 68, 64, 68, 64);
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

        LINK_TOP = new MineScreen.ChainLink[]{new MineScreen.ChainLink(8.0, 1.0, HANDLE, 32, 10, -16, -2), new MineScreen.ChainLink(10.0, 4.0, BODY, 32, 22, -16, 0)};
        LINK_SIDE = new MineScreen.ChainLink[]{
            new MineScreen.ChainLink(8.0, 1.0, LINK, 6, 8, -3, 0),
            new MineScreen.ChainLink(4.0, 1.0, RIB, 6, 4, -3, 0),
            new MineScreen.ChainLink(8.0, 1.0, HANDLE, 32, 10, -16, -2),
            new MineScreen.ChainLink(10.0, 2.0, BODY, 32, 22, -16, 0)
        };
    }

    @ClientOnly
    record Fan(String icon, float corner2) {
    }

    @ClientOnly
    private static final class Taking {
        final MineScreen.Node n;
        final long t0;
        boolean flared;
        final Set<String> was = new HashSet<>();
        final List<MineScreen.Spark> spark;

        Taking(MineScreen.Node n, long t0) {
            this.n = n;
            this.t0 = t0;
            this.spark = MineScreen.spark(n);
        }
    }

    @ClientOnly
    enum Kind {
        EXISTS,
        MAY,
        NO;
    }

    @ClientOnly
    private record ChainLink(double L, double m, ResourceLocation tex, int w, int h, int ox, int oy) {
    }

    @ClientOnly
    private record Spark(double x0, double y0, double vx, double vy, double alive2, int r2, int cv) {
    }

    @ClientOnly
    private record Breaks(MineScreen.Node n, double t) {
    }

    @ClientOnly
    private record Place(double px, double py, int chain, MineScreen.ChainLink[] link, int gripBehind, ResourceLocation hook, double kx, double ky) {
    }

    @ClientOnly
    private record Shard(int u, int v, double x0, double y0, double vx, double vy) {
    }

    @ClientOnly
    private static final class Unlock {
        final int with;
        final List<MineScreen.Breaks> breaks;
        long t0 = -1L;
        final Set<String> was = new HashSet<>();

        Unlock(int with, List<MineScreen.Breaks> breaks) {
            this.with = with;
            this.breaks = breaks;
        }
    }

    @ClientOnly
    private record Bond(MineScreen.Node a, MineScreen.Node b, List<int[]> point2) {
    }

    @ClientOnly
    record Node(
        String id,
        int row,
        int st,
        String icon,
        int sx,
        int sy,
        float handX,
        float handY,
        List<MineScreen.Fan> fan,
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
            return 13 + this.st * 70 - 35.0F;
        }

        float cy() {
            return 75.0F + this.row * 46;
        }
    }

    @ClientOnly
    private static final class Lantern {
        double[] x;
        double[] y;
        double[] hp;
        double[] upShort;
        double x0;
        double y0;
        double span;
        double cmX;
        double cmY;
        boolean calm = true;
        boolean hold;
        boolean offset;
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
