/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.skills;

import net.donila.friend.talk.Language;
import net.donila.friend.platform.ClientOnly;


import net.minecraft.text.LiteralText;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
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
import net.donila.friend.client.skills.FightScreen;
import net.donila.friend.client.skills.SkillSounds;
import net.donila.friend.client.skills.SkillsScreen;
import net.donila.friend.skills.MineProgress;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.Window;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.Vec3f;
import net.minecraft.util.math.Matrix4f;
import java.nio.FloatBuffer;

@ClientOnly
public class MineScreen
extends Screen {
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
    static final float CX = 188.0f;
    static final float CY = 125.0f;
    private static final Map<String, Identifier> PICTURE = new HashMap<String, Identifier>();
    static final Identifier FRAME_BOX = MineScreen.tr("frame");
    static final Identifier FRAME_BOX_WIDTH = MineScreen.tr("frame_wide");
    static final Identifier TABLE = MineScreen.tr("plaque");
    static final Identifier TABLE_LETTERS = MineScreen.tr("plaque_letters");
    static final Identifier TABLE_SHADOW = MineScreen.tr("plaque_shadow");
    static final Identifier HAT = MineScreen.tr("header");
    static final Identifier STEP = MineScreen.tr("steps");
    static final Identifier SHADOW_WINDOW = MineScreen.tr("window_shadow");
    static final Identifier BRACKET_RACK = MineScreen.tr("bracket_post");
    static final Identifier BRACKET_BEAM = MineScreen.tr("bracket_beam");
    static final Identifier RAILS_L = MineScreen.tr("rails_left");
    static final Identifier RAILS_P = MineScreen.tr("rails_right");
    static final Identifier SHADOW_RAILS_L = MineScreen.tr("rails_shadow_left");
    static final Identifier SHADOW_RAILS_P = MineScreen.tr("rails_shadow_right");
    static final Identifier LEDGE_LOWER = MineScreen.tr("ledge_low");
    static final Identifier LEDGE_PLANK = MineScreen.tr("ledge_top");
    static final Identifier LANTERN = MineScreen.tr("lantern");
    static final Identifier HANDLE = MineScreen.tr("lantern_handle");
    static final Identifier BODY = MineScreen.tr("lantern_body");
    static final Identifier HOOK_L = MineScreen.tr("hook_left");
    static final Identifier HOOK_P = MineScreen.tr("hook_right");
    static final Identifier LINK = MineScreen.tr("chain_link");
    static final Identifier RIB = MineScreen.tr("chain_edge");
    static final Identifier LIGHT_N = MineScreen.tr("lantern_light");
    static final Identifier CORE = MineScreen.tr("lantern_core");
    static final Identifier CHAIN = MineScreen.fight("chain");
    static final Identifier TROLL = MineScreen.fight("troll");
    static final Identifier DIMMING = MineScreen.fight("backdrop");
    static final Identifier LOCK_ZERO = MineScreen.fight("lock_wall_0");
    private static final Identifier[] CORNER = new Identifier[]{MineScreen.tr("corner_tl"), MineScreen.tr("corner_tr"), MineScreen.tr("corner_bl"), MineScreen.tr("corner_br")};
    private static final Identifier LOCK = McFriend.id("container/cartography_table/locked");
    private static final Identifier SHADOW_MUG = McFriend.id("skills/branch_shadow");
    private static final Identifier EXPERIENCE_BACKGROUND = DrawableHelper.GUI_ICONS_TEXTURE;
    private static final Identifier EXPERIENCE = DrawableHelper.GUI_ICONS_TEXTURE;
    private static final int SHADOW_SH = 832;
    private static final int SHADOW_IN = 580;
    static final List<Node> NODE = List.of(MineScreen.pickaxe("к1", 1, "wooden_pickaxe", List.of(), "Деревянная кирка", "Старая кирка ведьмы так и лежала у Бори без дела. Боря посмотрел, как ты копаешь, и решил попробовать сам!", "Боря научится пользоваться деревянной киркой."), MineScreen.pickaxe("к2", 2, "stone_pickaxe", List.of(new Fan("golden_pickaxe", -32.0f)), "Каменная и золотая кирка", "Каменная кирка крепче старой и берёт уже железо! Золотая копает быстрее всех, но ломается почти сразу.", "Боря научится пользоваться каменной и золотой киркой."), MineScreen.pickaxe("к3", 3, "iron_pickaxe", List.of(), "Железная кирка", "Настоящая кирка шахтёра! С ней Боре по силам и золото, и алмазы. Главное, не кричать от радости на всю пещеру, когда увидишь эти самые алмазы.", "Боря научится пользоваться железной киркой."), MineScreen.pickaxe("к4", 4, "diamond_pickaxe", List.of(), "Алмазная кирка", "Кирка из алмазов, чтобы добывать алмазы! Боря так и не понял, как это работает. Но копать ей одно удовольствие.", "Боря научится пользоваться алмазной киркой."), MineScreen.pickaxe("к5", 5, "netherite_pickaxe", List.of(), "Незеритовая кирка", "Самая крепкая кирка на свете, её не берёт даже лава! Сам Боря такую никогда не скрафтит. Только если ты подаришь.", "Боря научится пользоваться незеритовой киркой."), MineScreen.thing2("сам", 2, 3, "lantern", "к3", "Сам ходит в шахту", "Боря больше не боится темноты! Теперь он сам ходит в шахту, когда ему нужна руда. Или когда ты очень попросишь.", "Боря научится ходить в шахту без тебя, сам или по твоей просьбе."), MineScreen.thing2("удача1", 0, 3, "rabbit_foot", "Удача I", "Зачарование «Удача» на Борю почему-то не работает. Но Боря кот, поэтому у него есть своя удача. Не спрашивай, как это работает.", "Боря научится иногда добывать с блока больше руды."), MineScreen.thing2("удача2", 0, 4, "rabbit_foot", "Удача II", "Удача Бори растёт! Руда будто сама просится к нему в лапы.", "Боря будет чаще добывать с блока больше руды."), MineScreen.thing2("удача3", 0, 5, "rabbit_foot", "Удача III", "Самый везучий кот во всей шахте! Руда у него выпадает двойной так часто, что Боря перестал удивляться.", "Боря будет ещё чаще добывать с блока больше руды."), MineScreen.thing2("находки", 2, 4, "enchanted_book", "Находки", "Все коты носят друзьям подарки. Только Боря вместо мышей тащит из шахты кое-что поинтереснее!", "Боря научится приносить из шахты находки: зачарованные книги, золотые яблоки и пластинки."));
    private static final Set<Integer> WITHOUT_LINK_N = Set.of(Integer.valueOf(3));
    private final Set<Integer> showWall = new HashSet<Integer>();
    private final Set<String> showNode = new HashSet<String>();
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
    private static final List<List<Shard>> SHARD_WALL = new ArrayList<List<Shard>>();
    private static final List<List<Shard>> SHARD_NODE = new ArrayList<List<Shard>>();
    private final SkillsScreen parent;
    private static final long BEGAN = Long.MIN_VALUE;
    private long openShort = Long.MIN_VALUE;
    private final Set<String> wasOpenShort = new HashSet<String>();
    private boolean back;
    private Unlock unlock;
    private Taking take;
    private float k = 1.0f;
    private float x0;
    private float y0;
    private double p = 1.0;
    private double mouseX = -1.0;
    private double mouseY = -1.0;
    private static final int DEPARTURE = 160;
    private static final int RETURN = 120;
    private static final int HINT_TEXT_MS = 160;
    private final Map<String, Move> move2 = new HashMap<String, Move>();
    private Node under;
    private long hintTextWith = -1L;
    private Framebuffer sharp;
    private static final double INSIDE = 0.015625;
    private final Deque<int[]> shears = new ArrayDeque<int[]>();
    // CPU clip rect (local coords) — GL scissor is unreliable in this 1.16.5/LWJGL setup.
    private static double[] CLIP;
    private static final Deque<double[]> CLIP_STACK = new ArrayDeque<double[]>();
    private static List<Bond> linkNAll;
    private static final double GROWTH_ICON = 0.12;
    private static final ChainLink[] LINK_TOP;
    private static final ChainLink[] LINK_SIDE;
    private static final double LANTERN_BY_CORNER = 36.0;
    private static final double LANTERN_G = 1000.0;
    private static final double LANTERN_DIED_OUT = 1.4;
    private static final double LANTERN_OFF_FROM_WINDOW = 0.12;
    private static final int LANTERN_PASSAGE_WAY = 12;
    private static final double HAND_BOUND = 1.7453292519943295;
    private static final double THROW_BOUND = 2.0943951023931953;
    private static final double TAIL_OFF_FROM = 1.5;
    private static final double TAIL_DIED_OUT = 7.0;
    private final Lantern[] lantern = new Lantern[]{new Lantern(), new Lantern(), new Lantern(), new Lantern()};
    private long lanternT = -1L;
    private int grip = -1;
    private static final int TRANSFER = 190;

    private static Identifier tr(String name) {
        return PICTURE.computeIfAbsent(name, i2 -> McFriend.id("textures/gui/skills/mine/" + i2 + ".png"));
    }

    private static Identifier fight(String name) {
        return McFriend.id("textures/gui/skills/fight/" + name + ".png");
    }

    private static Node pickaxe(String id, int st, String icon, List<Fan> fan, String name, String joke, String give) {
        return new Node(id, 1, st, icon, -1, -2, -11.0f, 13.0f, fan, null, name, joke, give);
    }

    private static Node thing2(String id, int row, int st, String icon, String name, String joke, String give) {
        return MineScreen.thing2(id, row, st, icon, null, name, joke, give);
    }

    private static Node thing2(String id, int row, int st, String icon, String need, String name, String joke, String give) {
        return new Node(id, row, st, icon, 0, 0, 0.0f, 13.0f, List.of(), need, name, joke, give);
    }

    private static boolean pickaxe(Node n) {
        return "к1".equals(n.id());
    }

    private static Node node(String id) {
        for (Node n : NODE) {
            if (!n.id().equals(id)) continue;
            return n;
        }
        return null;
    }

    private static Node previous(Node n) {
        if (n.need() != null) {
            return MineScreen.node(n.need());
        }
        if (WITHOUT_LINK_N.contains(n.row())) {
            return null;
        }
        for (Node m : NODE) {
            if (m.row() != n.row() || m.st() != n.st() - 1) continue;
            return m;
        }
        return null;
    }

    private static boolean onlyWall(Node n) {
        Node p = MineScreen.previous(n);
        return p == null || MineProgress.take(p.id());
    }

    private static int takeTo(int st) {
        int k = 0;
        for (Node n : NODE) {
            if (n.st() > st || !MineProgress.take(n.id())) continue;
            ++k;
        }
        return k;
    }

    private static int remained(int after) {
        return Math.max(0, MineProgress.NEED[after - 1] - MineScreen.takeTo(after));
    }

    private static boolean wallOpens(int after) {
        return MineScreen.remained(after) == 0;
    }

    private static boolean reachable(Node n) {
        if (MineProgress.take(n.id())) {
            return false;
        }
        for (int with = 1; with < n.st(); ++with) {
            if (MineScreen.wallOpens(with)) continue;
            return false;
        }
        return MineScreen.onlyWall(n);
    }

    private boolean closes(int after) {
        return !this.showWall.contains(after);
    }

    private boolean behindWall(int st) {
        for (int with = 1; with < st; ++with) {
            if (!this.closes(with)) continue;
            return true;
        }
        return false;
    }

    private Kind kind(Node n) {
        if (this.take != null && this.take.n == n && !this.take.flared) {
            return Kind.MAY;
        }
        if (this.pickaxeFlared && MineScreen.pickaxe(n)) {
            return Kind.MAY;
        }
        if (MineProgress.take(n.id())) {
            return Kind.EXISTS;
        }
        return this.showNode.contains(n.id()) ? Kind.MAY : Kind.NO;
    }

    private boolean opens(Node n) {
        return this.kind(n) != Kind.NO;
    }

    private void rememberShow() {
        MineProgress.show2(new ArrayList<Integer>(this.showWall), new ArrayList<String>(this.showNode));
    }

    private static double heldDown(double x, double a, double b) {
        return Math.max(a, Math.min(b, x));
    }

    private static double withFlight(double t, double c1) {
        double c3 = c1 + 1.0;
        return 1.0 + c3 * Math.pow(t - 1.0, 3.0) + c1 * Math.pow(t - 1.0, 2.0);
    }

    private static double withFlight(double t) {
        return MineScreen.withFlight(t, 1.70158);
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
        double p = MineScreen.heldDown((t - t0) / Math.max(1.0, t1 - t0), 0.0, 1.0);
        return p >= 1.0 ? 1.0 : MineScreen.withFlight(p, 1.4);
    }

    private static double[] sizeWindow(double t) {
        double ex = MineScreen.move2(t, 0.0, 192.0);
        double ey = MineScreen.move2(t, 128.0, 320.0);
        return new double[]{14.0 + 174.0 * ex, 14.0 + 111.0 * ey};
    }

    private static double beganMug(int st, int row) {
        return 420.0 + (double)(st - 1) * 80.0 + (double)row * 30.0;
    }

    private static double endOpens() {
        double t = Math.max(Math.max(300.0, 320.0), Math.max(670.0, 790.0));
        t = Math.max(t, 530.0);
        for (Node n : NODE) {
            t = Math.max(t, MineScreen.beganMug(n.st(), n.row()) + 600.0);
        }
        return t;
    }

    private static double chainMove(double p) {
        if (p <= 0.0) {
            return 0.0;
        }
        if (p >= 1.0) {
            return 1.0;
        }
        double a = MineScreen.heldDown(0.45, 0.05, 0.95);
        if (p < a) {
            double q = p / a;
            return q * q;
        }
        double τ = (p - a) / (1.0 - a);
        double ω = Math.PI * 2 / Math.max(0.05, 0.45);
        double v0 = 2.0 * (1.0 - a) / a;
        return 1.0 + 1.0 * v0 / ω * Math.exp(-5.0 * τ) * Math.sin(ω * τ);
    }

    private static List<Shard> shard(int piece, long GRAIN) {
        FightScreen.Case with = new FightScreen.Case(GRAIN);
        ArrayList<Shard> out = new ArrayList<Shard>();
        double SH = 5 * piece;
        double IN = 7 * piece;
        for (int j = 0; j < LOCK_CELL.length; ++j) {
            for (int i = 0; i < 5; ++i) {
                if (LOCK_CELL[j].charAt(i) != '#') continue;
                double xx = i * piece;
                double dx = xx + (double)piece / 2.0 - SH / 2.0;
                double y = j * piece;
                double dy = y + (double)piece / 2.0 - IN / 2.0;
                double len = Math.hypot(dx, dy);
                if (len == 0.0) {
                    len = 1.0;
                }
                double sk = (double)(piece == 4 ? 45 : 35) + 50.0 * with.next();
                out.add(new Shard(i * piece, j * piece, xx - SH / 2.0, y - IN / 2.0, dx / len * sk + (with.next() - 0.5) * 30.0, dy / len * sk * 0.5 - 90.0 - 60.0 * with.next()));
            }
        }
        return out;
    }

    private static List<Spark> spark(Node n) {
        double h = 7.0;
        for (char c : n.id().toCharArray()) {
            h = (h * 31.0 + (double)c) % 2.147483647E9;
        }
        FightScreen.Case with = new FightScreen.Case(h);
        int[] CV = new int[]{-1, -7859, -3168};
        ArrayList<Spark> out = new ArrayList<Spark>();
        for (int i = 0; i < 12; ++i) {
            double by = (-200.0 + 220.0 * ((double)i + with.next()) / 12.0) * Math.PI / 180.0;
            double sk = 55.0 + 50.0 * with.next();
            out.add(new Spark(13.0 * Math.cos(by), 13.0 * Math.sin(by), Math.cos(by) * sk, Math.sin(by) * sk - 50.0 - 60.0 * with.next(), 520.0 + 240.0 * with.next(), with.next() < 0.7 ? 2 : 1, CV[i % 3]));
        }
        return out;
    }

    public MineScreen(SkillsScreen parent) {
        super((Text)new LiteralText((String)Language.tr("Шахта")));
        this.parent = parent;
        List<Integer> with = MineProgress.showWall();
        List<String> by = MineProgress.showNode();
        if (with == null || by == null) {
            for (int i = 1; i <= 4; ++i) {
                if (!MineScreen.wallOpens(i)) continue;
                this.showWall.add(i);
            }
            for (Node n : NODE) {
                if (!MineScreen.reachable(n)) continue;
                this.showNode.add(n.id());
            }
            this.rememberShow();
        } else {
            this.showWall.addAll(with);
            this.showNode.addAll(by);
        }
        this.pickaxeFlared = MineProgress.take("к1") && !MineProgress.pickaxeShow();
        MineProgress.windowMineOpens();
    }

    public void resize(MinecraftClient client, int width, int height) {
        this.parent.resize(client, width, height);
        super.resize(client, width, height);
    }

    public void onClose() {
        this.back = true;
        this.client.openScreen((Screen)this.parent);
    }

    public void removed() {
        this.countedAll();
        if (this.sharp != null) {
            this.sharp.delete();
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
        for (int i = 1; i <= 4; ++i) {
            if (!MineScreen.wallOpens(i)) continue;
            this.showWall.add(i);
        }
        for (Node n : NODE) {
            if (!MineScreen.reachable(n) && !MineProgress.take(n.id())) continue;
            this.showNode.add(n.id());
        }
        this.unlock = null;
        this.rememberShow();
        if (MineProgress.take("к1")) {
            MineProgress.showPickaxe();
            this.pickaxeFlared = false;
        }
    }

    private void arrangement() {
        Window window = this.client.getWindow();
        int p = FightScreen.pixelsOnPrepPoint(window, 376, 250);
        double gs = window.getScaleFactor();
        this.k = (float)((double)p / gs);
        this.x0 = (float)(Math.floor((double)(window.getFramebufferWidth() - 376 * p) / 2.0) / gs);
        this.y0 = (float)(Math.floor((double)(window.getFramebufferHeight() - 250 * p) / 2.0 + (double)(3 * p)) / gs);
        this.p = p;
    }

    private double pks(double v) {
        return (double)Math.round(v * this.p) / this.p;
    }

    private Move move2(Node n) {
        return this.move2.computeIfAbsent(n.id(), id -> new Move());
    }

    private static int growth(double v) {
        return v > 0.66 ? 2 : (v > 0.2 ? 1 : 0);
    }

    private void pointAt(Node above, long now) {
        for (Node n : NODE) {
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
            x.v = x.goals2 == 1 ? x.offFrom + (1.0 - x.offFrom) * MineScreen.withFlight(t) : x.offFrom * (1.0 - MineScreen.smooth(t));
            x.go2 = t < 1.0;
        }
    }

    private Node found() {
        if (this.openShort != -1L || this.unlock != null || this.grip >= 0) {
            return null;
        }
        if (this.under != null && Math.hypot(this.mouseX + 0.5 - (double)this.under.cx(), this.mouseY + 0.5 - (double)this.under.cy()) <= 19.0) {
            return this.under;
        }
        for (Node n : NODE) {
            if (!(Math.hypot(this.mouseX + 0.5 - (double)n.cx(), this.mouseY + 0.5 - (double)n.cy()) <= 16.0)) continue;
            return n;
        }
        return null;
    }

    private void mouse(double mouseX, double mouseY) {
        this.arrangement();
        this.mouseX = Math.floor((mouseX - (double)this.x0) / (double)this.k);
        this.mouseY = Math.floor((mouseY - (double)this.y0) / (double)this.k);
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int i;
            this.mouse(mouseX, mouseY);
            if (this.openShort == -1L && this.unlock == null && (i = this.lanternUnderMouse()) >= 0) {
                this.grip = i;
                this.under = null;
                this.pointAt(null, Util.getMeasuringTimeMs());
                return true;
            }
            Node n = this.found();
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
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && this.grip >= 0) {
            this.grip = -1;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void take2(Node n) {
        if (this.openShort != -1L || this.unlock != null || this.take != null || this.kind(n) != Kind.MAY) {
            return;
        }
        if (MineScreen.pickaxe(n) || !MineProgress.take2(n.id())) {
            MineScreen.z2((SoundEvent)SoundEvents.BLOCK_NOTE_BLOCK_BASS, 0.35, 0.7);
            return;
        }
        this.take = new Taking(n, Util.getMeasuringTimeMs());
    }

    private void next() {
        if (this.openShort != -1L || this.unlock != null) {
            return;
        }
        int with = 0;
        for (int i = 1; i <= 4; ++i) {
            if (!this.closes(i) || !MineScreen.wallOpens(i)) continue;
            with = i;
            break;
        }
        ArrayList<Node> who2 = new ArrayList<Node>();
        for (Node n : NODE) {
            if (this.showNode.contains(n.id()) || !MineScreen.reachable(n) || !(with > 0 ? n.st() == with + 1 : !this.behindWall(n.st()))) continue;
            who2.add(n);
        }
        if (with > 0) {
            who2.sort(Comparator.comparingInt(Node::row));
        } else {
            if (who2.isEmpty()) {
                return;
            }
            who2.sort(Comparator.comparingInt(Node::st).thenComparingInt(Node::row));
        }
        ArrayList<Breaks> breaks = new ArrayList<Breaks>();
        for (int j = 0; j < who2.size(); ++j) {
            breaks.add(new Breaks((Node)who2.get(j), (with > 0 ? 1150.0 : 150.0) + (double)j * 300.0));
        }
        this.under = null;
        this.pointAt(null, Util.getMeasuringTimeMs());
        this.unlock = new Unlock(with, breaks);
    }

    private double endUnlock() {
        double t = this.unlock.with > 0 ? Math.max(1350.0, Math.max(1430.0, 1150.0)) : 0.0;
        for (Breaks l : this.unlock.breaks) {
            t = Math.max(t, l.t() + 250.0 + 900.0);
        }
        return t;
    }

    private void unlocked() {
        Unlock o = this.unlock;
        this.unlock = null;
        if (o.with > 0 && MineScreen.wallOpens(o.with)) {
            this.showWall.add(o.with);
        }
        for (Breaks l : o.breaks) {
            if (!MineScreen.reachable(l.n()) && !MineProgress.take(l.n().id())) continue;
            this.showNode.add(l.n().id());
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
        return 1.0 + (double)SkillSounds.scatter() * k;
    }

    private void soundCall() {
        MineScreen.z2((SoundEvent)SoundEvents.BLOCK_NOTE_BLOCK_HAT, 0.15, 1.6 * MineScreen.scatter(0.05));
    }

    private void soundOpens(double t) {
        MineScreen.timeN(this.wasOpenShort, "уголки", 0.0, t, () -> MineScreen.z2(SoundEvents.BLOCK_CHEST_OPEN, 0.25, 1.0));
        MineScreen.timeN(this.wasOpenShort, "табличка", 250.0, t, () -> MineScreen.z2(SoundEvents.ENTITY_ITEM_PICKUP, 0.15, 0.8));
        for (int i = 0; i < 5; ++i) {
            int ii = i;
            MineScreen.timeN(this.wasOpenShort, "кружки" + i, 420.0 + (double)i * 80.0, t, () -> MineScreen.z2(SoundEvents.ENTITY_ITEM_PICKUP, 0.05, 1.0 + 0.1 * (double)ii));
        }
    }

    private void soundUnlock(double sight) {
        Unlock o = this.unlock;
        if (o.with > 0) {
            MineScreen.timeN(o.was, "тряска", 0.0, sight, () -> MineScreen.z2((SoundEvent)SoundEvents.ITEM_ARMOR_EQUIP_CHAIN, 0.25, MineScreen.scatter(0.05)));
            MineScreen.timeN(o.was, "поломка", 450.0, sight, () -> MineScreen.z2(SoundEvents.ENTITY_ITEM_BREAK, 0.25, 0.9));
            MineScreen.timeN(o.was, "цепь", 530.0, sight, () -> MineScreen.z2(SoundEvents.BLOCK_CHEST_OPEN, 0.25, 1.0));
        }
        for (int j = 0; j < o.breaks.size(); ++j) {
            Breaks l = o.breaks.get(j);
            int jj = j;
            MineScreen.timeN(o.was, "узел-тряска" + j, l.t(), sight, () -> MineScreen.z2((SoundEvent)SoundEvents.ITEM_ARMOR_EQUIP_CHAIN, 0.125, 1.25));
            MineScreen.timeN(o.was, "узел-ломка" + j, l.t() + 250.0, sight, () -> MineScreen.z2(SoundEvents.ENTITY_ITEM_BREAK, 0.15, 1.15 + 0.1 * (double)jj));
        }
    }

    private void soundTake(double tr) {
        Taking in = this.take;
        MineScreen.timeN(in.was, "взял", 0.0, tr, () -> MineScreen.z2(SoundEvents.BLOCK_SMITHING_TABLE_USE, 0.4, MineScreen.scatter(0.05)));
        MineScreen.timeN(in.was, "очко", 30.0, tr, () -> MineScreen.z2(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.22, 1.1));
    }

    private void clock(long now) {
        if (this.openShort == Long.MIN_VALUE) {
            this.openShort = now;
        }
        if (this.openShort != -1L) {
            double t = now - this.openShort;
            this.soundOpens(t);
            if (t >= MineScreen.endOpens()) {
                this.openShort = -1L;
                if (this.pickaxeFlared) {
                    this.pickaxeFlared = false;
                    MineProgress.showPickaxe();
                    this.take = new Taking(MineScreen.node("к1"), now);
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
        Node n2 = this.found();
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

    public void render(MatrixStack context, int mouseX, int mouseY, float delta) {
        CLIP = null;
        CLIP_STACK.clear();
        RenderSystem.disableScissor();
        long now = Util.getMeasuringTimeMs();
        this.arrangement();
        if (this.grip < 0) {
            this.mouseX = Math.floor(((float)mouseX - this.x0) / this.k);
            this.mouseY = Math.floor(((float)mouseY - this.y0) / this.k);
        }
        this.clock(now);
        this.lanternStep(now);
        double t = this.openShort == -1L ? Double.POSITIVE_INFINITY : (double)(now - this.openShort);
        double sight = this.unlock != null && this.unlock.t0 >= 0L ? (double)(now - this.unlock.t0) : -1.0;
        double af = Double.isInfinite(t) ? 1.0 : MineScreen.smooth(MineScreen.heldDown(t / 300.0, 0.0, 1.0));
        this.background(context, delta, af);
        MatrixStack pose = context;
        pose.push();
        pose.translate(this.x0, this.y0, 0.0f);
        pose.scale(this.k, this.k, 1.0f);
        this.scene(context, t, sight, now);
        if (Double.isInfinite(t) && this.unlock == null && this.under != null) {
            this.hintText(context, this.under, now, ((float)this.width - this.x0) / this.k, -this.y0 / this.k);
        }
        pose.pop();
        MineScreen.resetColor();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    private void background(MatrixStack g, float partialTick, double af) {
        // Same simple background as BranchScreen/FightScreen: vanilla dim, no parent
        // re-render, no blur ShaderEffect, no custom framebuffer.
        this.renderBackground(g);
    }

    private static void mix() {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
    }

    private static void piece3(MatrixStack g, Identifier tex, double x0, double y0, double x1, double y1, double u0, double v0, double u1, double v1, int tw, int th) {
        if (x1 <= x0 || y1 <= y0) {
            return;
        }
        if (CLIP != null) {
            double nx0 = Math.max(x0, CLIP[0]);
            double ny0 = Math.max(y0, CLIP[1]);
            double nx1 = Math.min(x1, CLIP[2]);
            double ny1 = Math.min(y1, CLIP[3]);
            if (nx1 <= nx0 || ny1 <= ny0) {
                return;
            }
            double fx0 = (nx0 - x0) / (x1 - x0);
            double fx1 = (nx1 - x0) / (x1 - x0);
            double fy0 = (ny0 - y0) / (y1 - y0);
            double fy1 = (ny1 - y0) / (y1 - y0);
            double nu0 = u0 + (u1 - u0) * fx0;
            double nu1 = u0 + (u1 - u0) * fx1;
            double nv0 = v0 + (v1 - v0) * fy0;
            double nv1 = v0 + (v1 - v0) * fy1;
            x0 = nx0; y0 = ny0; x1 = nx1; y1 = ny1;
            u0 = nu0; v0 = nv0; u1 = nu1; v1 = nv1;
        }
        MineScreen.mix();
        RenderSystem.enableTexture();
        MinecraftClient.getInstance().getTextureManager().bindTexture(tex);
        MineScreen.quad(g, x0, y0, x1, y1, (float)(u0 / (double)tw), (float)(v0 / (double)th), (float)(u1 / (double)tw), (float)(v1 / (double)th));
    }

    private static void quad(MatrixStack g, double x0, double y0, double x1, double y1, float a0, float b0, float a1, float b1) {
        Matrix4f m = g.peek().getModel();
        BufferBuilder bb = Tessellator.getInstance().getBuffer();
        bb.begin(7, VertexFormats.POSITION_TEXTURE);
        bb.vertex(m, (float)x0, (float)y0, 0.0f).texture(a0, b0).next();
        bb.vertex(m, (float)x0, (float)y1, 0.0f).texture(a0, b1).next();
        bb.vertex(m, (float)x1, (float)y1, 0.0f).texture(a1, b1).next();
        bb.vertex(m, (float)x1, (float)y0, 0.0f).texture(a1, b0).next();
        bb.end();
        BufferRenderer.draw(bb);
    }

    private static void picture2(MatrixStack g, Identifier tex, double x, double y, double w, double h, int u, int v, int uw, int vh, int tw, int th) {
        MineScreen.piece3(g, tex, x, y, x + w, y + h, u, v, u + uw, v + vh, tw, th);
    }

    private static void goals(MatrixStack g, Identifier tex, double x, double y, int w, int h) {
        MineScreen.picture2(g, tex, x, y, w, h, 0, 0, w, h, w, h);
    }

    private static void lightN(MatrixStack g, Identifier tex, double x0, double y0, double x1, double y1) {
        RenderSystem.enableBlend();
        RenderSystem.enableTexture();
        MinecraftClient.getInstance().getTextureManager().bindTexture(tex);
        RenderSystem.blendFuncSeparate((GlStateManager.SrcFactor)GlStateManager.SrcFactor.ONE, (GlStateManager.DstFactor)GlStateManager.DstFactor.ONE_MINUS_SRC_COLOR, (GlStateManager.SrcFactor)GlStateManager.SrcFactor.ZERO, (GlStateManager.DstFactor)GlStateManager.DstFactor.ONE);
        MineScreen.quad(g, x0, y0, x1, y1, 0.0f, 0.0f, 1.0f, 1.0f);
        RenderSystem.defaultBlendFunc();
    }

    private static void sprite(MatrixStack g, Identifier s, int x, int y, int w, int h) {
        SkillArt.sprite(g, s, x, y, w, h);
    }

    private static void spriteFromTheLeft(MatrixStack g, Identifier s, int x, int y, int w, int h, int parts2) {
        SkillArt.sprite(g, s, x, y, Math.min(parts2, w), h);
    }

    private static void flood(MatrixStack g, double x0, double y0, double x1, double y1, int argb) {
        if (x1 <= x0 || y1 <= y0) {
            return;
        }
        MatrixStack pose = g;
        pose.push();
        pose.translate(x0, y0, 0.0);
        pose.scale((float)(x1 - x0), (float)(y1 - y0), 1.0f);
        fill(g, 0, 0, 1, 1, argb);
        pose.pop();
    }

    private static int withAlpha(int argb, double a) {
        int aa = (int)Math.round((double)(argb >>> 24 & 0xFF) * MineScreen.heldDown(a, 0.0, 1.0));
        return aa << 24 | argb & 0xFFFFFF;
    }

    private static void color2(double r, double gg, double b, double a) {
        RenderSystem.color4f((float)((float)r), (float)((float)gg), (float)((float)b), (float)((float)a));
    }

    private static void resetColor() {
        RenderSystem.color4f((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
    }

    private void shears(MatrixStack g, double x0, double y0, double x1, double y1) {
        this.client.getBufferBuilders().getEntityVertexConsumers().draw();
        double lx0 = Math.min(x0, x1), ly0 = Math.min(y0, y1);
        double lx1 = Math.max(x0, x1), ly1 = Math.max(y0, y1);
        if (CLIP != null) {
            lx0 = Math.max(lx0, CLIP[0]);
            ly0 = Math.max(ly0, CLIP[1]);
            lx1 = Math.min(lx1, CLIP[2]);
            ly1 = Math.min(ly1, CLIP[3]);
        }
        CLIP_STACK.push(CLIP == null ? new double[0] : CLIP);
        CLIP = new double[]{lx0, ly0, lx1, ly1};
    }

    private void withoutShears(MatrixStack g) {
        this.client.getBufferBuilders().getEntityVertexConsumers().draw();
        if (CLIP_STACK.isEmpty()) {
            CLIP = null;
        } else {
            double[] p = CLIP_STACK.pop();
            CLIP = p.length == 0 ? null : p;
        }
    }

    private void shears(int[] r) {
        int H = this.client.getWindow().getFramebufferHeight();
        RenderSystem.enableScissor((int)r[0], (int)(H - r[3]), (int)Math.max(0, r[2] - r[0]), (int)Math.max(0, r[3] - r[1]));
    }

    private void text(MatrixStack g, String s, double x, double y, int argb, boolean shadow) {
        if (argb >>> 24 < 4) {
            return;
        }
        MatrixStack pose = g;
        pose.push();
        pose.translate(x, y, 0.0);
        if (shadow) {
            drawStringWithShadow(g, this.textRenderer, s, 0, 0, argb);
        } else {
            this.textRenderer.draw(g, s, 0.0f, 0.0f, argb);
        }
        pose.pop();
    }

    private void traceAround(MatrixStack g, String s, double x, double y, int argb, double a) {
        int black = MineScreen.withAlpha(-16777216, a);
        this.text(g, s, x + 1.0, y, black, false);
        this.text(g, s, x - 1.0, y, black, false);
        this.text(g, s, x, y + 1.0, black, false);
        this.text(g, s, x, y - 1.0, black, false);
        this.text(g, s, x, y, MineScreen.withAlpha(argb, a), false);
    }

    /*
     * WARNING - void declaration
     */
    private void scene(MatrixStack g, double t, double sight, long now) {
        double pt;
        double m;
        double d;
        double[] dArray;
        boolean opens = Double.isInfinite(t);
        if (opens) {
            double[] dArray2 = new double[2];
            dArray2[0] = 188.0;
            dArray = dArray2;
            dArray2[1] = 125.0;
        } else {
            dArray = MineScreen.sizeWindow(t);
        }
        double[] floor2 = dArray;
        double X = 188.0 - floor2[0];
        double Y = 125.0 - floor2[1];
        double w = 2.0 * floor2[0];
        double h = 2.0 * floor2[1];
        MatrixStack pose = g;
        pose.push();
        pose.translate(188.0f, 125.0f, 0.0f);
        pose.scale((float)(floor2[0] / 188.0), (float)(floor2[1] / 125.0), 1.0f);
        MineScreen.picture2(g, SHADOW_WINDOW, -208.0, -145.0, 416.0, 290.0, 0, 0, 832, 580, 832, 580);
        pose.pop();
        double inX = X + 12.0;
        double inY = Y + 12.0;
        double inW = w - 24.0;
        double inH = h - 24.0;
        if (inW > 0.0 && inH > 0.0) {
            MineScreen.flood(g, this.pks(inX), this.pks(inY), this.pks(inX + inW), this.pks(inY + inH), -15856624);
            this.shears(g, inX, inY, inX + inW, inY + inH);
            MineScreen.picture2(g, HAT, -116.0, this.pks(inY), 608.0, 40.0, 0, 0, 608, 40, 608, 40);
            this.railsInHat(g, X, w, inX, inY, inW, Math.min(inH, 40.0));
            this.ledgeHat(g, inY);
            for (int i = 0; i < 5; ++i) {
                double a = MineScreen.smooth(MineScreen.heldDown((t - 330.0 - (double)i * 70.0) / 180.0, 0.0, 1.0));
                if (a <= 0.0) continue;
                int xa = i == 0 ? 0 : 1 + i * 70;
                int xb = i == 4 ? 352 : 1 + (i + 1) * 70;
                MineScreen.color2(1.0, 1.0, 1.0, a);
                MineScreen.picture2(g, STEP, 12 + xa, 52.0, xb - xa, 186.0, xa * 4, 0, (xb - xa) * 4, 744, 1408, 744);
                MineScreen.resetColor();
            }
            this.withoutShears(g);
        }
        if (w == 376.0 && h == 250.0) {
            MineScreen.picture2(g, FRAME_BOX, this.pks(X - 2.0), this.pks(Y - 2.0), 380.0, 254.0, 0, 0, 380, 254, 380, 254);
        } else {
            double RSH = 632.0;
            double RV = 506.0;
            double B = 14.0;
            d = B + 2.0;
            double dW = Math.min(w + 2.0, RSH + 2.0);
            double dH = Math.min(h + 2.0, RV + 2.0);
            this.stripe(g, 1.0, 2.0 + RV / 2.0 - dH / 2.0, d, dH, X - 1.0, 125.0 - dH / 2.0);
            this.stripe(g, 2.0 + RSH - 12.0 - 1.0, 2.0 + RV / 2.0 - dH / 2.0, B, dH, X + w - 12.0 - 1.0, 125.0 - dH / 2.0);
            this.stripe(g, 2.0 + RSH / 2.0 - dW / 2.0, 1.0, dW, d, 188.0 - dW / 2.0, Y - 1.0);
            this.stripe(g, 2.0 + RSH / 2.0 - dW / 2.0, 2.0 + RV - 12.0 - 1.0, dW, B, 188.0 - dW / 2.0, Y + h - 12.0 - 1.0);
        }
        this.bracket(g, X, Y, w, h);
        this.corner(g, 0, X - 2.0, Y - 2.0);
        this.corner(g, 1, X + w + 2.0 - 30.0, Y - 2.0);
        this.corner(g, 2, X - 2.0, Y + h + 2.0 - 30.0);
        this.corner(g, 3, X + w + 2.0 - 30.0, Y + h + 2.0 - 30.0);
        double ao = MineScreen.smooth(MineScreen.heldDown((t - 330.0) / 200.0, 0.0, 1.0));
        if (ao > 0.0) {
            this.experience(g, ao);
        }
        this.linkN(g, t);
        ArrayList<Node> visible = new ArrayList<Node>();
        HashMap<Node, double[]> measure = new HashMap<Node, double[]>();
        for (Node node : NODE) {
            double m2;
            double d2 = d = opens ? 1.0 : (t - MineScreen.beganMug(node.st(), node.row())) / 600.0;
            m2 = d <= 0.0 ? 0.0 : (d >= 1.0 ? 1.0 : MineScreen.springy(d, 1.25, 0.8));
            if (Math.abs(m2 - 1.0) < 0.005) {
                m2 = 1.0;
            }
            if (!(m2 > 0.001)) continue;
            visible.add(node);
            measure.put(node, new double[]{m2, MineScreen.heldDown(d * 4.0, 0.0, 1.0)});
        }
        Node isTaken = this.take != null && opens ? this.take.n : null;
        for (Node node : visible) {
            if (node == isTaken) continue;
            double[] ma = (double[])measure.get(node);
            pose.push();
            pose.translate(node.cx(), node.cy() + 2.0f, 0.0f);
            pose.scale((float)ma[0], (float)ma[0], 1.0f);
            MineScreen.color2(1.0, 1.0, 1.0, ma[1]);
            MineScreen.sprite(g, SHADOW_MUG, -26, -26, 52, 52);
            MineScreen.resetColor();
            pose.pop();
        }
        for (Node node : visible) {
            if (node == isTaken) continue;
            double m3 = ((double[])measure.get(node))[0];
            pose.push();
            pose.translate(node.cx(), node.cy(), 0.0f);
            pose.scale((float)m3, (float)m3, 1.0f);
            MineScreen.sprite(g, this.ringShape2(node, opens ? MineScreen.growth(this.move2((Node)node).v) : 0, false), -24, -24, 48, 48);
            pose.pop();
        }
        ArrayList<Node> arrayList = new ArrayList<Node>(visible);
        arrayList.sort(Comparator.comparingDouble(n -> this.move2((Node)n).v));
        int var33_31 = -1;
        for (Node n5 : arrayList) {
            pose.push();
            pose.translate(0.0f, 0.0f, (float)(30 + 30 * ++var33_31));
            m = ((double[])measure.get(n5))[0];
            if (n5 == isTaken) {
                this.takeFrame(g, n5, now);
            } else if (m < 1.0) {
                pose.push();
                pose.translate(n5.cx(), n5.cy(), 0.0f);
                pose.scale((float)m, (float)m, 1.0f);
                pose.translate(-n5.cx(), -n5.cy(), 0.0f);
                this.iconAtRest(g, n5);
                this.lock(g, n5, sight);
                pose.pop();
            } else {
                this.tool(g, n5, opens ? this.move2((Node)n5).v : 0.0);
                this.lock(g, n5, sight);
            }
            pose.pop();
        }
        pose.push();
        pose.translate(0.0f, 0.0f, 600.0f);
        this.veil(g, t, sight, X, Y, w, h);
        this.client.getBufferBuilders().getEntityVertexConsumers().draw();
        this.drawPicLantern(g, X, Y, w, h);
        double d4 = pt = opens ? 1.0 : (t - 250.0) / 420.0;
        if (pt > 0.0) {
            double d5 = m = pt >= 1.0 ? 1.0 : MineScreen.springy(pt, 1.25, 0.8);
            if (Math.abs(m - 1.0) < 0.005) {
                m = 1.0;
            }
            double trX = 116.0;
            double trY = Y - 7.0;
            if (m == 1.0) {
                this.table(g, this.pks(trX), this.pks(trY));
            } else if (m > 0.001) {
                pose.push();
                pose.translate(trX + 72.0, trY + 13.0, 0.0);
                pose.scale((float)m, (float)m, 1.0f);
                this.table(g, -72.0, -13.0);
                pose.pop();
            }
        }
        if (sight >= 0.0) {
            this.shardLock(g, sight);
        }
        pose.pop();
    }

    private void stripe(MatrixStack g, double sx, double sy, double sw, double sh, double dx, double dy) {
        if (sw > 0.0 && sh > 0.0) {
            MineScreen.piece3(g, FRAME_BOX_WIDTH, this.pks(dx), this.pks(dy), this.pks(dx + sw), this.pks(dy + sh), sx, sy, sx + sw, sy + sh, 636, 510);
        }
    }

    private void corner(MatrixStack g, int i, double x, double y) {
        MineScreen.picture2(g, CORNER[i], this.pks(x), this.pks(y), 30.0, 30.0, 0, 0, 30, 30, 30, 30);
    }

    private void bracket(MatrixStack g, double X, double Y, double w, double h) {
        int floor2 = 3;
        for (double sy : new double[]{Y + 12.0 + 40.0 - (double)floor2, Y + 12.0 + 40.0 + Math.floor((h - 24.0 - 40.0) / 2.0) - (double)floor2}) {
            if (!(sy > Y + 30.0) || !(sy + 7.0 < Y + h - 30.0)) continue;
            MineScreen.goals(g, BRACKET_RACK, this.pks(X - 2.0), this.pks(sy - 1.0), 16, 9);
            MineScreen.goals(g, BRACKET_RACK, this.pks(X + w - 12.0 - 2.0), this.pks(sy - 1.0), 16, 9);
        }
        for (double sx : new double[]{X + Math.floor(w / 4.0) - (double)floor2, X + Math.floor(3.0 * w / 4.0) - (double)floor2}) {
            if (!(sx > X + 30.0) || !(sx + 7.0 < X + w - 30.0)) continue;
            MineScreen.goals(g, BRACKET_BEAM, this.pks(sx - 1.0), this.pks(Y - 2.0), 9, 16);
            MineScreen.goals(g, BRACKET_BEAM, this.pks(sx - 1.0), this.pks(Y + h - 12.0 - 2.0), 9, 16);
        }
    }

    private void railsInHat(MatrixStack g, double X, double w, double inX, double inY, double inW, double shH) {
        if (shH <= 0.0) {
            return;
        }
        this.shears(g, inX, inY, inX + inW, inY + shH);
        double trW = 64.0;
        double trH = 34.0;
        double y = inY + 4.0;
        for (int sides = 0; sides < 2; ++sides) {
            double cx = sides == 0 ? X + 74.0 : X + w - 74.0;
            double x = Math.round(cx - 28.0);
            double trX = sides == 0 ? x - 4.0 : x - 4.0 + 2.0;
            MineScreen.picture2(g, sides == 0 ? SHADOW_RAILS_L : SHADOW_RAILS_P, trX, y - 4.0, trW, trH, 0, 0, 256, 136, 256, 136);
            MineScreen.goals(g, sides == 0 ? RAILS_L : RAILS_P, this.pks(x), this.pks(y), 56, 26);
        }
        this.withoutShears(g);
    }

    private void ledgeHat(MatrixStack g, double inY) {
        MineScreen.picture2(g, LEDGE_LOWER, -116.0, this.pks(inY + 25.0), 608.0, 13.0, 0, 0, 608, 13, 608, 13);
        MineScreen.picture2(g, LEDGE_PLANK, -116.0, this.pks(inY), 608.0, 9.0, 0, 0, 608, 9, 608, 9);
    }

    private void table(MatrixStack g, double x, double y) {
        MineScreen.picture2(g, TABLE, x, y, 144.0, 26.0, 0, 0, 144, 26, 144, 26);
        MineScreen.picture2(g, TABLE_SHADOW, x, y, 144.0, 26.0, 0, 0, 576, 104, 576, 104);
        MineScreen.picture2(g, TABLE_LETTERS, x, y, 144.0, 26.0, 0, 0, 144, 26, 144, 26);
    }

    private void experience(MatrixStack g, double a) {
        int ox = 188;
        int oy = 43;
        MineScreen.color2(1.0, 1.0, 1.0, a);
        RenderSystem.enableTexture();
        this.client.getTextureManager().bindTexture(EXPERIENCE_BACKGROUND);
        this.drawTexture(g, ox - 91, oy, 0, 64, 182, 5);
        int pW = (int)Math.floor(182.0f * MineProgress.share2());
        if (pW > 0) {
            DrawableHelper.drawTexture(g, ox - 91, oy, 0, 0.0f, 69.0f, pW, 5, 256, 256);
        }
        MineScreen.resetColor();
        String lvl = String.valueOf(MineProgress.levelN());
        this.traceAround(g, lvl, ox - this.textRenderer.getWidth(lvl) / 2 + 1, oy - 9, -8323296, a);
        int points = MineProgress.points();
        if (points > 0) {
            String so = Language.tr("Очки: ") + points;
            this.text(g, so, 356 - this.textRenderer.getWidth(so), oy - 2, MineScreen.withAlpha(-8323296, a), true);
        }
    }

    private static List<int[]> pointPath(int[][] p) {
        ArrayList<int[]> out = new ArrayList<int[]>();
        for (int k = 1; k < p.length; ++k) {
            int i;
            int x0 = p[k - 1][0];
            int y0 = p[k - 1][1];
            int x1 = p[k][0];
            int y1 = p[k][1];
            int dx = Integer.signum(x1 - x0);
            int dy = Integer.signum(y1 - y0);
            int n = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
            int n2 = i = k == 1 ? 0 : 1;
            while (i <= n) {
                out.add(new int[]{x0 + dx * i, y0 + dy * i});
                ++i;
            }
        }
        return out;
    }

    private static List<Bond> linkN() {
        if (linkNAll != null) {
            return linkNAll;
        }
        ArrayList<Bond> all = new ArrayList<Bond>();
        for (int r = 0; r < 4; ++r) {
            if (WITHOUT_LINK_N.contains(r)) continue;
            ArrayList<Node> row = new ArrayList<Node>();
            for (Node n : NODE) {
                if (n.row() != r) continue;
                row.add(n);
            }
            row.sort(Comparator.comparingInt(Node::st));
            for (int k = 1; k < row.size(); ++k) {
                Node a = (Node)row.get(k - 1);
                Node b = (Node)row.get(k);
                all.add(new Bond(a, b, MineScreen.pointPath(new int[][]{{(int)a.cx(), (int)a.cy()}, {(int)b.cx(), (int)b.cy()}})));
            }
        }
        for (Node n : NODE) {
            if (n.need() == null) continue;
            Node a = MineScreen.node(n.need());
            int ax = (int)a.cx();
            int ay = (int)a.cy();
            int bx = (int)n.cx();
            int by = (int)n.cy();
            int d = 4;
            int x = ax - 26;
            int vn = by == ay ? 1 : Integer.signum(by - ay);
            all.add(new Bond(a, n, MineScreen.pointPath(new int[][]{{ax, ay}, {x + d, ay}, {x, ay + vn * d}, {x, by - vn * d}, {x + d, by}, {bx, by}})));
        }
        linkNAll = all;
        return linkNAll;
    }

    private void linkN(MatrixStack g, double t) {
        boolean opens = Double.isInfinite(t);
        List<Bond> all = MineScreen.linkN();
        int[] howMany = new int[all.size()];
        for (int i = 0; i < all.size(); ++i) {
            Bond with = all.get(i);
            double share2 = 1.0;
            if (!opens) {
                double t0 = MineScreen.beganMug(with.a().st(), with.a().row()) + 150.0;
                double t1 = MineScreen.beganMug(with.b().st(), with.b().row()) + 150.0;
                share2 = MineScreen.heldDown((t - t0) / Math.max(1.0, t1 - t0), 0.0, 1.0);
            }
            howMany[i] = (int)Math.ceil((double)with.point2().size() * share2);
        }
        this.client.getBufferBuilders().getEntityVertexConsumers().draw();
        {
            int i;
            for (i = 0; i < all.size(); ++i) {
                for (int j = 0; j < howMany[i]; ++j) {
                    int[] p = ((Bond)all.get(i)).point2().get(j);
                    fill(g, p[0] - 1, p[1] - 1, p[0] + 2, p[1] + 2, -956301312);
                }
            }
            for (i = 0; i < all.size(); ++i) {
                Bond with = (Bond)all.get(i);
                int c = this.opens(with.a()) && this.opens(with.b()) ? -1 : -8224120;
                for (int j = 0; j < howMany[i]; ++j) {
                    int[] p = with.point2().get(j);
                    fill(g, p[0], p[1], p[0] + 1, p[1] + 1, c);
                }
            }
        }
    }

    private Identifier ringShape2(Node n, int growth, boolean white) {
        return McFriend.id("skills/fight/ring_" + n.st() + "_" + growth + (white ? "_white" : (this.kind(n) == Kind.EXISTS ? "" : "_dark")));
    }

    private void object(MatrixStack g, String name, float handX, float handY, double x, double y, double scale, double corner2, boolean darker, double shadow, double a) {
        if (a <= 0.001) {
            return;
        }
        MatrixStack pose = g;
        pose.push();
        double px = (double)handX * scale;
        double py = (double)handY * scale;
        pose.translate(x + px, y + py, 0.0);
        if (corner2 != 0.0) {
            pose.multiply(Vec3f.POSITIVE_Z.getDegreesQuaternion((float)corner2));
        }
        pose.translate(-16.0 * scale - px, -16.0 * scale - py, 0.0);
        Identifier tex = MineScreen.tr("icon_" + name + (darker && shadow <= 0.0 ? "_dark" : ""));
        if (shadow > 0.0) {
            MineScreen.color2(0.0, 0.0, 0.0, shadow * a);
        } else {
            MineScreen.color2(1.0, 1.0, 1.0, a);
        }
        MineScreen.picture2(g, tex, 0.0, 0.0, 32.0 * scale, 32.0 * scale, 0, 0, 128, 128, 128, 128);
        MineScreen.resetColor();
        pose.pop();
    }

    private void iconAtRest(MatrixStack g, Node n) {
        boolean darker = this.kind(n) != Kind.EXISTS;
        double x = n.cx() + (float)n.sx();
        double y = n.cy() + (float)n.sy();
        this.object(g, n.icon(), n.handX(), n.handY(), x, y + 2.0, 1.0, 0.0, false, 0.6, 1.0);
        this.object(g, n.icon(), n.handX(), n.handY(), x, y, 1.0, 0.0, darker, 0.0, 1.0);
    }

    private void tool(MatrixStack g, Node n, double f) {
        double corner2;
        if (f <= 0.001) {
            this.iconAtRest(g, n);
            return;
        }
        Kind in = this.kind(n);
        boolean darker = in != Kind.EXISTS;
        double lightN = in == Kind.MAY ? Math.min(1.0, Math.max(0.0, f)) : 0.0;
        double cx = n.cx() + (float)n.sx();
        double cy = (double)(n.cy() + (float)n.sy()) - f;
        double toward = 1.0 + 0.12 * f;
        double kt = 1.0 + 0.04 * f;
        double shift = 2.0 + f;
        double al = Math.min(1.0, Math.max(0.0, f * 4.0));
        double shadow = 0.6 - 0.1 * f;
        boolean pair = n.fan().size() == 1;
        double own = pair ? (double)(-n.fan().get(0).corner2() / 2.0f) : 0.0;
        for (Fan time : n.fan()) {
            corner2 = (double)(pair ? time.corner2() / 2.0f : time.corner2()) * f;
            this.object(g, time.icon(), n.handX(), n.handY(), cx, cy + shift, kt, corner2, false, shadow, al);
        }
        this.object(g, n.icon(), n.handX(), n.handY(), cx, cy + shift, kt, own * f, false, shadow, 1.0);
        for (Fan time : n.fan()) {
            corner2 = (double)(pair ? time.corner2() / 2.0f : time.corner2()) * f;
            this.object(g, time.icon(), n.handX(), n.handY(), cx, cy, toward, corner2, darker, 0.0, al);
            if (!(lightN > 0.0)) continue;
            this.object(g, time.icon(), n.handX(), n.handY(), cx, cy, toward, corner2, false, 0.0, al * lightN);
        }
        this.object(g, n.icon(), n.handX(), n.handY(), cx, cy, toward, own * f, darker, 0.0, 1.0);
        if (lightN > 0.0) {
            this.object(g, n.icon(), n.handX(), n.handY(), cx, cy, toward, own * f, false, 0.0, lightN);
        }
    }

    private void lock(MatrixStack g, Node n, double sight) {
        if (this.kind(n) != Kind.NO) {
            return;
        }
        double dx = 0.0;
        double dy = 0.0;
        if (this.unlock != null && sight >= 0.0) {
            for (Breaks l : this.unlock.breaks) {
                if (l.n() != n) continue;
                if (sight >= l.t() + 250.0) {
                    return;
                }
                if (!(sight >= l.t())) continue;
                double τ = sight - l.t();
                dx = 0.8 * Math.sin(τ / 40.0 * 2.0 * Math.PI);
                dy = 0.3 * Math.sin(τ / 33.0 * 2.0 * Math.PI);
            }
        }
        MatrixStack pose = g;
        pose.push();
        pose.translate((double)(n.cx() - 5.0f) + dx, (double)(n.cy() - 7.0f) + dy, 0.0);
        MineScreen.color2(0.0, 0.0, 0.0, 0.7);
        MineScreen.sprite(g, LOCK, 1, 1, 10, 14);
        MineScreen.resetColor();
        MineScreen.sprite(g, LOCK, 0, 0, 10, 14);
        pose.pop();
    }

    private double dimmer(int st, double sight) {
        int k = 0;
        boolean withUnlock = false;
        for (int with = 1; with < st; ++with) {
            if (!this.closes(with)) continue;
            ++k;
            if (this.unlock == null || this.unlock.with != with) continue;
            withUnlock = true;
        }
        if (k == 0) {
            return 0.0;
        }
        if (withUnlock && sight >= 0.0) {
            double p = MineScreen.smooth(MineScreen.heldDown((sight - 750.0) / 400.0, 0.0, 1.0));
            return DARKER[k] + (DARKER[k - 1] - DARKER[k]) * p;
        }
        return DARKER[k];
    }

    private void veil(MatrixStack g, double t, double sight, double X, double Y, double w, double h) {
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
        for (int i = 1; i < 5; ++i) {
            double a;
            double ts = this.dimmer(i + 1, sight);
            if (ts <= 0.0) continue;
            double d = a = opens ? 1.0 : MineScreen.smooth(MineScreen.heldDown((t - 330.0 - (double)i * 70.0) / 180.0, 0.0, 1.0));
            if (a <= 0.0) continue;
            int xa = 1 + i * 70;
            int xb = i == 4 ? 352 : 1 + (i + 1) * 70;
            fill(g, 12 + xa, 52, 12 + xb, 238, MineScreen.withAlpha(-16251382, ts));
        }
        this.wall2(g, t, sight);
        this.withoutShears(g);
        this.lockWall(g, t, sight);
    }

    private void wall2(MatrixStack g, double t, double sight) {
        boolean opens = Double.isInfinite(t);
        int lifts = 68;
        int vc = (int)Math.ceil(19.5) * 12;
        for (int with = 1; with <= 4; ++with) {
            double kind;
            double end;
            double a;
            double d = a = opens ? 1.0 : MineScreen.smooth(MineScreen.heldDown((t - 330.0 - (double)with * 70.0) / 180.0, 0.0, 1.0));
            if (a <= 0.0) continue;
            double d2 = end = this.closes(with) ? 238.0 : (double)lifts;
            if (this.unlock != null && sight >= 0.0 && this.unlock.with == with) {
                end = 238.0 - (double)(238 - lifts) * MineScreen.chainMove((sight - 530.0) / 900.0);
            }
            if ((kind = end - 52.0) <= 0.0) continue;
            int SEAM = 13 + with * 70;
            double ys = 52.0 - ((double)vc - kind) % 12.0;
            for (int shadow = 1; shadow >= 0; --shadow) {
                this.shears(g, SEAM - 3 + shadow, 52 + shadow, SEAM + 3 + shadow, (double)(52 + shadow) + kind);
                if (shadow == 1) {
                    MineScreen.color2(0.0, 0.0, 0.0, 0.5 * a);
                } else {
                    MineScreen.color2(1.0, 1.0, 1.0, a);
                }
                for (double y = ys; y < 52.0 + kind; y += 12.0) {
                    MineScreen.picture2(g, CHAIN, SEAM - 3 + shadow, y + (double)shadow, 6.0, 12.0, 0, 0, 6, 12, 6, 12);
                }
                MineScreen.resetColor();
                this.withoutShears(g);
            }
        }
    }

    private void lockWall(MatrixStack g, double t, double sight) {
        boolean opens = Double.isInfinite(t);
        double ser = 145.0;
        MatrixStack pose = g;
        for (int with = 1; with <= 4; ++with) {
            double m;
            double q;
            boolean unlock;
            boolean bl = unlock = this.unlock != null && sight >= 0.0 && this.unlock.with == with;
            if (!this.closes(with) && !unlock || unlock && sight >= 450.0) continue;
            double d = q = opens ? 1.0 : (t - MineScreen.beganMug(with + 1, 0)) / 600.0;
            m = q <= 0.0 ? 0.0 : (q >= 1.0 ? 1.0 : MineScreen.springy(q, 1.25, 0.8));
            if (Math.abs(m - 1.0) < 0.005) {
                m = 1.0;
            }
            if (m <= 0.001) continue;
            double dx = 0.0;
            double dy = 0.0;
            if (unlock) {
                double STRENGTH = 1.5 * Math.min(1.0, 0.35 + sight / 450.0);
                dx = STRENGTH * Math.sin(sight / 45.0 * 2.0 * Math.PI);
                dy = 0.35 * STRENGTH * Math.sin(sight / 37.0 * 2.0 * Math.PI);
            }
            String numbers2 = String.valueOf(unlock ? 0 : MineScreen.remained(with));
            pose.push();
            pose.translate((double)(13 + with * 70) + dx, ser + dy, 0.0);
            pose.scale((float)m, (float)m, 1.0f);
            pose.translate(-10.0f, -14.0f, 0.0f);
            pose.push();
            pose.scale(2.0f, 2.0f, 1.0f);
            MineScreen.color2(0.0, 0.0, 0.0, 0.48999999999999994);
            MineScreen.sprite(g, LOCK, 1, 1, 10, 14);
            MineScreen.resetColor();
            MineScreen.sprite(g, LOCK, 0, 0, 10, 14);
            pose.pop();
            this.traceAround(g, numbers2, Math.round(10.0 - (double)(this.textRenderer.getWidth(numbers2) - 1) / 2.0), 17.0, -1, 1.0);
            pose.pop();
        }
    }

    private void shardLock(MatrixStack g, double sight) {
        if (this.unlock == null) {
            return;
        }
        double T = 0.9;
        this.shears(g, 12.0, 12.0, 364.0, 238.0);
        if (this.unlock.with > 0) {
            this.heap(g, SHARD_WALL.get(this.unlock.with - 1), 13 + this.unlock.with * 70, 145.0, (sight - 450.0) / 1000.0, 4, T);
        }
        for (int j = 0; j < this.unlock.breaks.size(); ++j) {
            Breaks l = this.unlock.breaks.get(j);
            this.heap(g, SHARD_NODE.get(j % SHARD_NODE.size()), l.n().cx(), l.n().cy(), (sight - l.t() - 250.0) / 1000.0, 2, T);
        }
        this.withoutShears(g);
    }

    private void heap(MatrixStack g, List<Shard> piece2, double x0, double y0, double τ, int piece, double T) {
        if (τ < 0.0 || τ > T) {
            return;
        }
        double a = τ < T * 0.66 ? 1.0 : Math.max(0.0, 1.0 - (τ - T * 0.66) / (T * 0.34));
        MatrixStack pose = g;
        MineScreen.color2(1.0, 1.0, 1.0, a);
        for (Shard o : piece2) {
            double x = this.pks(x0 + o.x0() + o.vx() * τ);
            double y = this.pks(y0 + o.y0() + o.vy() * τ + 450.0 * τ * τ);
            if (piece == 4) {
                MineScreen.picture2(g, LOCK_ZERO, x, y, 4.0, 4.0, o.u(), o.v(), 4, 4, 20, 28);
                continue;
            }
            pose.push();
            pose.translate(x, y, 0.0);
            MineScreen.mix();
            SkillArt.lock(g, LOCK, o.u(), o.v(), 0, 0);
            pose.pop();
        }
        MineScreen.resetColor();
    }

    private void takeFrame(MatrixStack g, Node n, long now) {
        double s;
        double tr = now - this.take.t0;
        double d = s = tr < 70.0 ? 1.0 + 0.16 * (1.0 - Math.pow(1.0 - tr / 70.0, 2.0)) : 1.0 + FightScreen.swingIdle((tr - 70.0) / 1000.0, 0.16, 9.0, 24.1660973353061);
        if (Math.abs(s - 1.0) < 0.004) {
            s = 1.0;
        }
        double white = tr < 260.0 ? 0.9 * Math.pow(1.0 - tr / 260.0, 2.0) : 0.0;
        double f = this.move2((Node)n).v;
        int r2 = MineScreen.growth(f);
        float cx = n.cx();
        float cy = n.cy();
        MatrixStack pose = g;
        pose.push();
        pose.translate(cx, cy, 0.0f);
        pose.scale((float)s, (float)s, 1.0f);
        pose.translate(-cx, -cy, 0.0f);
        MineScreen.sprite(g, SHADOW_MUG, (int)cx - 26, (int)cy - 24, 52, 52);
        MineScreen.sprite(g, this.ringShape2(n, r2, false), (int)cx - 24, (int)cy - 24, 48, 48);
        if (white > 0.0) {
            MineScreen.color2(1.0, 1.0, 1.0, white);
            MineScreen.sprite(g, this.ringShape2(n, r2, true), (int)cx - 24, (int)cy - 24, 48, 48);
            MineScreen.resetColor();
        }
        this.tool(g, n, f);
        pose.pop();
        this.shears(g, 12.0, 12.0, 364.0, 238.0);
        for (Spark i2 : this.take.spark) {
            if (tr > i2.alive2()) continue;
            double τ = tr / 1000.0;
            double q = tr / i2.alive2();
            double x = this.pks((double)cx + i2.x0() + i2.vx() * τ);
            double y = this.pks((double)cy + i2.y0() + i2.vy() * τ + 450.0 * τ * τ);
            double a = q < 0.7 ? 1.0 : Math.max(0.0, 1.0 - (q - 0.7) / 0.3);
            MineScreen.flood(g, x, y, x + (double)i2.r2(), y + (double)i2.r2(), MineScreen.withAlpha(i2.cv(), a));
        }
        this.withoutShears(g);
    }

    private static Place[] placeLantern(double X, double Y, double w, double h) {
        double sy;
        Place[] all = new Place[4];
        int floor2 = 3;
        if (w >= 104.0 && h >= 64.0) {
            double pY = Y + 12.0 + 1.0 + 6.0;
            all[0] = new Place(X + 36.0, pY, 0, LINK_TOP, 1, null, 0.0, 0.0);
            all[1] = new Place(X + w - 36.0, pY, 0, LINK_TOP, 1, null, 0.0, 0.0);
        }
        if ((sy = Y + 12.0 + 40.0 + Math.floor((h - 24.0 - 40.0) / 2.0) - (double)floor2) > Y + 30.0 && sy + 50.0 < Y + h - 30.0) {
            int chain = 12;
            all[2] = new Place(X + 12.0 + 7.0, sy + 7.0, chain, LINK_SIDE, 2, HOOK_L, X + 12.0 - 1.0, sy);
            all[3] = new Place(X + w - 12.0 - 8.0, sy + 7.0, chain, LINK_SIDE, 2, HOOK_P, X + w - 12.0 - 10.0, sy);
        }
        return all;
    }

    private static double length(Place m) {
        double s = 0.0;
        for (ChainLink z2 : m.link()) {
            s += z2.L();
        }
        return s;
    }

    private static double[][] pointLantern(Place m, double[] corner) {
        int n = m.link().length;
        double[] xs = new double[n];
        double[] ys = new double[n];
        double x = m.px();
        double y = m.py();
        for (int k = 0; k < n; ++k) {
            double a = corner != null ? corner[k] : 0.0;
            xs[k] = x += m.link()[k].L() * Math.sin(a);
            ys[k] = y += m.link()[k].L() * Math.cos(a);
        }
        return new double[][]{xs, ys};
    }

    private static double[] cornerLantern(Place m, Lantern f) {
        int n = m.link().length;
        double[] out = new double[n];
        double x = m.px();
        double y = m.py();
        for (int k = 0; k < n; ++k) {
            out[k] = Math.atan2(f.x[k] - x, f.y[k] - y);
            x = f.x[k];
            y = f.y[k];
        }
        return out;
    }

    private static double[] glassLantern(Place m, Lantern f) {
        double[][] tr = f != null && f.x != null && f.x.length == m.link().length ? MineScreen.pointLantern(m, MineScreen.cornerLantern(m, f)) : MineScreen.pointLantern(m, null);
        int n = tr[0].length;
        return new double[]{tr[0][n - 1], tr[1][n - 1]};
    }

    private double[] goalsHand(Place m, Lantern f) {
        double R = 0.0;
        for (int k = 0; k <= m.gripBehind(); ++k) {
            R += m.link()[k].L();
        }
        double cmX = f.offset ? f.cmX : 0.0;
        double cmY = f.offset ? f.cmY : 0.0;
        double x = this.mouseX + 0.5 + cmX - m.px();
        double y = this.mouseY + 0.5 + cmY - m.py();
        double a = Math.max(-1.7453292519943295, Math.min(1.7453292519943295, Math.atan2(x, y)));
        double r = Math.max(3.0, Math.min(R - 0.05, Math.hypot(x, y)));
        return new double[]{m.px() + r * Math.sin(a), m.py() + r * Math.cos(a)};
    }

    private double[] windowNow(long now) {
        if (this.openShort != -1L && this.openShort != Long.MIN_VALUE) {
            double[] floor2 = MineScreen.sizeWindow(now - this.openShort);
            return new double[]{188.0 - floor2[0], 125.0 - floor2[1], 2.0 * floor2[0], 2.0 * floor2[1]};
        }
        return new double[]{0.0, 0.0, 376.0, 250.0};
    }

    private void lanternStep(long now) {
        double dt = this.lanternT < 0L ? 0.0 : Math.min((double)(now - this.lanternT) / 1000.0, 0.03333333333333333);
        this.lanternT = now;
        double[] o = this.windowNow(now);
        Place[] place2 = MineScreen.placeLantern(o[0], o[1], o[2], o[3]);
        for (int i = 0; i < 4; ++i) {
            boolean caught;
            Place m = place2[i];
            Lantern f = this.lantern[i];
            if (m == null) {
                f.x = null;
                continue;
            }
            ChainLink[] zv = m.link();
            int n = zv.length;
            int with = n - 1;
            double R = MineScreen.length(m);
            boolean bl = caught = this.grip == i;
            if (f.x == null || f.x.length != n) {
                double[][] tr = MineScreen.pointLantern(m, null);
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
                    for (int k = 0; k < n; ++k) {
                        double d3 = (f.y[k] - m.py()) / R;
                        int n2 = k;
                        f.hp[n2] = f.hp[n2] + (double)(i == 2 ? 1 : -1) * 0.8 * d3 * d3;
                    }
                    f.calm = false;
                }
            }
            if (f.calm && !caught && m.px() == f.x0 && m.py() == f.y0) continue;
            double nose = 0.88;
            double dx = (m.px() - f.x0) * nose;
            double dy = (m.py() - f.y0) * nose;
            f.x0 = m.px();
            f.y0 = m.py();
            int k = 0;
            while (k < n) {
                int n3 = k;
                f.x[n3] = f.x[n3] + dx;
                int n4 = k;
                f.y[n4] = f.y[n4] + dy;
                int n5 = k;
                f.hp[n5] = f.hp[n5] + dx;
                int n6 = k++;
                f.upShort[n6] = f.upShort[n6] + dy;
            }
            if (dt > 0.0) {
                int k2;
                if (f.hold && !caught) {
                    double stock = Math.max(0.0, f.y[with] - (m.py() + R * Math.cos(2.0943951023931953)));
                    double may = dt * Math.sqrt(2000.0 * stock);
                    double v = Math.hypot(f.x[with] - f.hp[with], f.y[with] - f.upShort[with]);
                    if (v > may) {
                        double toward = may / v;
                        for (k2 = 0; k2 < n; ++k2) {
                            f.hp[k2] = f.x[k2] - (f.x[k2] - f.hp[k2]) * toward;
                            f.upShort[k2] = f.y[k2] - (f.y[k2] - f.upShort[k2]) * toward;
                        }
                    }
                }
                double tail = !caught && this.openShort == -1L ? Math.max(0.0, 1.0 - f.span / 1.5) : 0.0;
                double zat = Math.exp(-(1.4 + 7.0 * tail) * dt);
                double gg = 1000.0 * dt * dt;
                int k3 = 0;
                while (k3 < n) {
                    double vx = (f.x[k3] - f.hp[k3]) * zat;
                    double vy = (f.y[k3] - f.upShort[k3]) * zat;
                    f.hp[k3] = f.x[k3];
                    f.upShort[k3] = f.y[k3];
                    int n7 = k3;
                    f.x[n7] = f.x[n7] + vx;
                    int n8 = k3++;
                    f.y[n8] = f.y[n8] + (vy + gg);
                }
                int h = m.gripBehind();
                if (caught && !f.hold) {
                    double[][] along = MineScreen.pointLantern(m, MineScreen.cornerLantern(m, f));
                    boolean bl2 = f.offset = h != n - 1;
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
                for (k2 = 0; k2 < n; ++k2) {
                    obr[k2] = caught && k2 == h ? 0.0 : 1.0 / zv[k2].m();
                }
                for (int passageWay = 0; passageWay < 12; ++passageWay) {
                    for (int j = 0; j < n; ++j) {
                        double wb;
                        int k4 = passageWay % 2 == 1 ? n - 1 - j : j;
                        double ax = k4 > 0 ? f.x[k4 - 1] : m.px();
                        double ay = k4 > 0 ? f.y[k4 - 1] : m.py();
                        double wa = k4 > 0 ? obr[k4 - 1] : 0.0;
                        if (wa + (wb = obr[k4]) == 0.0) continue;
                        double ex = f.x[k4] - ax;
                        double ey = f.y[k4] - ay;
                        double d = Math.hypot(ex, ey);
                        if (d == 0.0) {
                            d = 1.0E-6;
                        }
                        double misc = (d - zv[k4].L()) / d / (wa + wb);
                        if (k4 > 0) {
                            int n9 = k4 - 1;
                            f.x[n9] = f.x[n9] + ex * misc * wa;
                            int n10 = k4 - 1;
                            f.y[n10] = f.y[n10] + ey * misc * wa;
                        }
                        int n11 = k4;
                        f.x[n11] = f.x[n11] - ex * misc * wb;
                        int n12 = k4;
                        f.y[n12] = f.y[n12] - ey * misc * wb;
                    }
                }
            }
            double[][] tr = MineScreen.pointLantern(m, null);
            double[][] along = MineScreen.pointLantern(m, MineScreen.cornerLantern(m, f));
            double disable = 0.0;
            double speed = 0.0;
            for (int k5 = 0; k5 < n; ++k5) {
                disable = Math.max(disable, Math.hypot(along[0][k5] - tr[0][k5], along[1][k5] - tr[1][k5]));
                speed = Math.max(speed, Math.hypot(f.x[k5] - f.hp[k5], f.y[k5] - f.upShort[k5]));
            }
            f.hold = caught;
            if (!caught && disable < 0.1 && speed < 0.02) {
                f.x = tr[0];
                f.y = tr[1];
                f.hp = (double[])tr[0].clone();
                f.upShort = (double[])tr[1].clone();
                f.calm = true;
                f.span = 0.0;
                continue;
            }
            f.calm = false;
            if (!(dt > 0.0)) continue;
            double v = Math.hypot(f.x[with] - f.hp[with], f.y[with] - f.upShort[with]) / dt;
            double H = Math.max(0.0, tr[1][with] - f.y[with]) + v * v / 2000.0;
            f.span = Math.sqrt(2.0 * R * H);
        }
    }

    private void drawPicLantern(MatrixStack g, double X, double Y, double w, double h) {
        Place[] place2 = MineScreen.placeLantern(X, Y, w, h);
        for (int i = 0; i < 4; ++i) {
            Place m = place2[i];
            if (m == null) continue;
            double[] with = MineScreen.glassLantern(m, this.lantern[i]);
            MineScreen.lightN(g, LIGHT_N, with[0] - 26.0, with[1] - 26.0, with[0] + 26.0, with[1] + 26.0);
            MineScreen.lightN(g, CORE, with[0] - 9.0, with[1] - 9.0, with[0] + 9.0, with[1] + 9.0);
        }
        MatrixStack pose = g;
        for (int i = 0; i < 4; ++i) {
            Place m = place2[i];
            if (m == null) continue;
            Lantern f = this.lantern[i];
            if (m.hook() != null) {
                MineScreen.goals(g, m.hook(), this.pks(m.kx()), this.pks(m.ky()), 11, 8);
            }
            if (f.x == null || f.calm || f.x.length != m.link().length) {
                if (m.chain() > 0) {
                    MineScreen.goals(g, CHAIN, this.pks(m.px() - 3.0), this.pks(m.py()), 6, 12);
                }
                MineScreen.goals(g, LANTERN, this.pks(m.px() - 16.0), this.pks(m.py() + (double)m.chain() - 2.0), 32, 32);
                continue;
            }
            double[] corner = MineScreen.cornerLantern(m, f);
            double x = m.px();
            double y = m.py();
            for (int k = 0; k < m.link().length; ++k) {
                ChainLink z2 = m.link()[k];
                pose.push();
                pose.translate(x, y, 0.0);
                pose.multiply(Vec3f.POSITIVE_Z.getRadialQuaternion((float)(-corner[k])));
                MineScreen.picture2(g, z2.tex(), z2.ox(), z2.oy(), z2.w(), z2.h(), 0, 0, z2.w(), z2.h(), z2.w(), z2.h());
                pose.pop();
                x += z2.L() * Math.sin(corner[k]);
                y += z2.L() * Math.cos(corner[k]);
            }
        }
    }

    private int lanternUnderMouse() {
        if (this.openShort != -1L || this.unlock != null) {
            return -1;
        }
        Place[] place2 = MineScreen.placeLantern(0.0, 0.0, 376.0, 250.0);
        for (int i = 0; i < 4; ++i) {
            double[] with;
            Place m = place2[i];
            if (m == null || !(Math.hypot(this.mouseX + 0.5 - (with = MineScreen.glassLantern(m, this.lantern[i]))[0], this.mouseY + 0.5 - with[1]) <= 11.0)) continue;
            return i;
        }
        return -1;
    }

    private List<String> transfer(String text) {
        ArrayList<String> cameOut = new ArrayList<String>();
        String tr = "";
        for (String word2 : text.split(" ")) {
            String n2;
            String string = n2 = tr.isEmpty() ? word2 : tr + " " + word2;
            if (tr.isEmpty() || this.textRenderer.getWidth(n2) <= 190) {
                tr = n2;
                continue;
            }
            cameOut.add(tr);
            tr = word2;
        }
        if (!tr.isEmpty()) {
            cameOut.add(tr);
        }
        return cameOut;
    }

    private List<FightScreen.TextRow> lines2(Node n) {
        Kind in;
        ArrayList<FightScreen.TextRow> line = new ArrayList<FightScreen.TextRow>();
        line.add(new FightScreen.TextRow(n.name(), 0xFFFFFF));
        for (String string : this.transfer(n.joke())) {
            line.add(new FightScreen.TextRow(string, 0xAAAAAA));
        }
        for (String string : this.transfer(n.give())) {
            line.add(new FightScreen.TextRow(string, 0x55FFFF));
        }
        if ("сам".equals(n.id())) {
            line.add(new FightScreen.TextRow("Пока очень забаговано", 0xFF5555));
        }
        if ((in = this.kind(n)) == Kind.EXISTS || this.take != null && this.take.n == n) {
            line.add(new FightScreen.TextRow("Взято", 0x55FF55));
        } else if (MineScreen.pickaxe(n)) {
            line.add(new FightScreen.TextRow("Откроется сама, в шахте с тобой", 0x8A8A8A));
        } else if (MineProgress.soon(n.id())) {
            line.add(new FightScreen.TextRow("Скоро", 0x8A8A8A));
        } else if (in == Kind.MAY) {
            FightScreen.TextRow lines = new FightScreen.TextRow("Можно взять — нужно очко", 0xFFAA00);
            lines.tail = Language.tr(FightScreen.EASTER_EGG);
            lines.tail2 = Language.tr(FightScreen.EASTER_EGG_2);
            line.add(lines);
        } else {
            Node node;
            if (this.behindWall(n.st())) {
                line.add(new FightScreen.TextRow("Откроется позже", 0x8A8A8A));
            }
            if ((node = MineScreen.previous(n)) != null && !MineProgress.take(node.id())) {
                line.add(new FightScreen.TextRow(Language.tr("Требуется навык: «") + node.name() + Language.tr("»"), 0x8A8A8A));
            }
        }
        return line;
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

    private void hintText(MatrixStack g, Node n, long now, float right, float withTop) {
        List<FightScreen.TextRow> lines2 = this.lines2(n);
        double τ = this.hintTextWith < 0L ? -1.0 : (double)(now - this.hintTextWith) - 6000.0;
        for (FightScreen.TextRow lines : lines2) {
            if (lines.tail == null) continue;
            lines.width = MineScreen.heldDown(τ / 300.0, 0.0, 1.0);
            lines.tailA = MineScreen.smooth(MineScreen.heldDown((τ - 300.0) / 2500.0, 0.0, 1.0));
            double τ2 = τ - 7800.0;
            lines.wider2 = MineScreen.heldDown(τ2 / 300.0, 0.0, 1.0);
            lines.tail2A = MineScreen.smooth(MineScreen.heldDown((τ2 - 300.0) / 2500.0, 0.0, 1.0));
        }
        int w = 0;
        for (FightScreen.TextRow s : lines2) {
            w = Math.max(w, this.width(s));
        }
        int n2 = lines2.size() == 1 ? 8 : lines2.size() * 10;
        int cx = (int)n.cx();
        int cy = (int)n.cy();
        boolean down = (float)(cy - 12 - n2 - 4) < withTop + 4.0f;
        int ay = down ? cy + 12 : cy - 12;
        boolean RIGHT = (float)(cx + 12 + w + 8) <= right;
        int ox = RIGHT ? cx + 12 : cx - 12;
        int x = RIGHT ? ox + 4 : ox - w - 4;
        int y = down ? ay + 4 : ay - n2 - 4;
        double p = Math.min(1.0, (double)(now - this.hintTextWith) / 160.0);
        double m = Math.max(0.0, MineScreen.withFlight(p));
        if (m <= 0.01) {
            return;
        }
        MatrixStack pose = g;
        pose.push();
        pose.translate((float)ox, (float)ay, 700.0f);
        pose.scale((float)m, (float)m, 1.0f);
        pose.translate((float)(-ox), (float)(-ay), 0.0f);
        FightScreen.backgroundHintText(g, x, y, w, n2);
        int yy = y;
        for (int i = 0; i < lines2.size(); ++i) {
            FightScreen.TextRow s = lines2.get(i);
            int c = 0xFF000000 | s.c;
            this.text(g, s.t, x, yy, c, true);
            if (s.tail != null) {
                this.text(g, s.tail, x + this.textRenderer.getWidth(s.t) + 4, yy, MineScreen.withAlpha(c, s.tailA), true);
            }
            if (s.tail2 != null && s.tail2A > 0.0) {
                int x2 = x + this.textRenderer.getWidth(s.t) + 4 + this.textRenderer.getWidth(s.tail);
                this.text(g, s.tail2, x2, yy, MineScreen.withAlpha(c, s.tail2A), true);
                MineScreen.color2(1.0, 1.0, 1.0, s.tail2A);
                MineScreen.picture2(g, TROLL, x2 + this.textRenderer.getWidth(s.tail2) + 4, (double)(yy + 4) - 6.0, FightScreen.PICTURE_SH, 12.0, 0, 0, 68, 64, 68, 64);
                MineScreen.resetColor();
            }
            yy += 10 + (i == 0 ? 2 : 0);
        }
        pose.pop();
    }

    static {
        for (int i = 0; i < 4; ++i) {
            SHARD_WALL.add(MineScreen.shard(4, 7 + 13 * i));
            SHARD_NODE.add(MineScreen.shard(2, 101 + 17 * i));
        }
        LINK_TOP = new ChainLink[]{new ChainLink(8.0, 1.0, HANDLE, 32, 10, -16, -2), new ChainLink(10.0, 4.0, BODY, 32, 22, -16, 0)};
        LINK_SIDE = new ChainLink[]{new ChainLink(8.0, 1.0, LINK, 6, 8, -3, 0), new ChainLink(4.0, 1.0, RIB, 6, 4, -3, 0), new ChainLink(8.0, 1.0, HANDLE, 32, 10, -16, -2), new ChainLink(10.0, 2.0, BODY, 32, 22, -16, 0)};
    }

    @ClientOnly
    record Node(String id, int row, int st, String icon, int sx, int sy, float handX, float handY, List<Fan> fan, String need, String name, String joke, String give) {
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
            return (float)(13 + this.st * 70) - 35.0f;
        }

        float cy() {
            return 75.0f + (float)(this.row * 46);
        }
    }

    @ClientOnly
    private static final class Taking {
        final Node n;
        final long t0;
        boolean flared;
        final Set<String> was = new HashSet<String>();
        final List<Spark> spark;

        Taking(Node n, long t0) {
            this.n = n;
            this.t0 = t0;
            this.spark = MineScreen.spark(n);
        }
    }

    @ClientOnly
    static enum Kind {
        EXISTS,
        MAY,
        NO;

    }

    @ClientOnly
    private record Shard(int u, int v, double x0, double y0, double vx, double vy) {
    }

    @ClientOnly
    private record Spark(double x0, double y0, double vx, double vy, double alive2, int r2, int cv) {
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

        private Lantern() {
        }
    }

    @ClientOnly
    private static final class Unlock {
        final int with;
        final List<Breaks> breaks;
        long t0 = -1L;
        final Set<String> was = new HashSet<String>();

        Unlock(int with, List<Breaks> breaks) {
            this.with = with;
            this.breaks = breaks;
        }
    }

    @ClientOnly
    private static final class Move {
        int goals2;
        double offFrom;
        double v;
        long t0;
        boolean go2;

        private Move() {
        }
    }

    @ClientOnly
    private record Breaks(Node n, double t) {
    }

    @ClientOnly
    private record Bond(Node a, Node b, List<int[]> point2) {
    }

    @ClientOnly
    record Fan(String icon, float corner2) {
    }

    @ClientOnly
    private record Place(double px, double py, int chain, ChainLink[] link, int gripBehind, Identifier hook, double kx, double ky) {
    }

    @ClientOnly
    private record ChainLink(double L, double m, Identifier tex, int w, int h, int ox, int oy) {
    }
}

