/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.skills;

import net.donila.friend.platform.ClientOnly;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.donila.friend.client.skills.SkillArt;
import net.donila.friend.client.skills.SkillBranches;
import net.donila.friend.client.skills.SkillClip;
import net.donila.friend.client.skills.SkillSounds;
import net.donila.friend.skills.SkillTiers;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

@ClientOnly
final class SkillHover {
    static final long NO = Long.MIN_VALUE;
    final SkillBranches.Branch branch;
    final Tuning n2;
    final boolean muzzle;
    final boolean mines2;
    final boolean hit;
    final boolean fodder;
    final boolean harvest;
    final boolean fight;
    final boolean friendship;
    static final double ENTRANCE = 160.0;
    static final double EXIT = 120.0;
    double nav;
    boolean wasAbove;
    private long wasFrame = Long.MIN_VALUE;
    final List<Particle> particle = new ArrayList<Particle>();
    final List<Heart> heart = new ArrayList<Heart>();
    final List<Star> star = new ArrayList<Star>();
    long endSplash;
    boolean existsDiamond;
    boolean existsChicken;
    long hitBegan = Long.MIN_VALUE;
    long shakeTo;
    boolean hitWas;
    long fodderBegan = Long.MIN_VALUE;
    long minesWith;
    long trackHeart;
    boolean fodderWas;
    long beatBegan = Long.MIN_VALUE;
    long purrBegan;
    long blinkBegan = Long.MIN_VALUE;
    int hitHeart;
    double mouseX;
    double mouseY;
    long downTo;
    long trackDown;
    long trackBlink;
    long blinkWith = Long.MIN_VALUE;
    long voiceWas = Long.MIN_VALUE;
    long muzzleWas = Long.MIN_VALUE;
    final double[][] mzr = new double[2][2];
    double cornerPickaxe;
    long iconWas = Long.MIN_VALUE;
    long clipBegan = Long.MIN_VALUE;
    long effectFrame = Long.MIN_VALUE;
    double clipBackT0;
    double clipBackOffFrom;
    boolean clipBack;
    boolean clipPlayedOut;
    double[] clipPoint;
    SkillClip.Breakdown clipDepartureOffFrom;
    SkillClip.Breakdown clipMixOffFrom;
    long clipDepartureT0;
    long clipMixT0;
    boolean clipDeparture;
    boolean clipMix;
    boolean clipMixAim;
    boolean clipWait;
    double clipDepartureOpacity;
    double clipOpacity = 1.0;
    Lock lock = Lock.NO;
    boolean self;
    boolean slash = true;
    long twitch = Long.MIN_VALUE;
    long broke = Long.MIN_VALUE;
    private static final Set<String> CHICKEN = Set.of("chicken", "feather", "egg");
    static final Set<String> GEMS = Set.of("diamond", "emerald", "amethyst_shard", "lapis_lazuli");
    private static final List<SkillBranches.Share> WOOL = List.of(new SkillBranches.Share("white_wool", 81.836), new SkillBranches.Share("light_gray_wool", 5.0), new SkillBranches.Share("gray_wool", 5.0), new SkillBranches.Share("black_wool", 5.0), new SkillBranches.Share("brown_wool", 3.0), new SkillBranches.Share("pink_wool", 0.164));
    private static final double CHICKEN_CHANCE_N = 0.25;
    static final long FODDER_WAIT = 120L;
    static final long FODDER_AHEAD = 130L;
    static final long FODDER_BACK = 260L;
    static final long FODDER_MINES = 250L;
    static final long BEAT_MS = 860L;
    static final double HANDLE_X = -10.0;
    static final double HANDLE_Y = 13.0;
    private static final double WINDUP_MS = 140.0;
    private static final double HIT_MS = 70.0;
    static final long MUZZLE_WAIT = 1000L;
    private static final double MUZZLE_SPEED = 9.0;
    private static final double[][] MUZZLE_EYE = new double[][]{{1.375, 5.0}, {6.625, 5.0}};
    private static final double[][] MUZZLE_MOVE = new double[][]{{-1.04, 0.4}, {-0.4, 1.04}};
    private static final long SHINE = 233L;
    private static final double BACK_FASTER = 1.5;
    static final long DEPARTURE_MS = 150L;
    static final long CRACKLE_MS = 690L;
    static final long APPEARED_MS = 420L;
    static final long TAIL_MS = 300L;
    private static final double THUNDER_RISER = 0.15;
    LevelUp pov;
    final List<Shard> shard = new ArrayList<Shard>();
    private final List<Deferred> deferred2 = new ArrayList<Deferred>();

    private static Tuning tuning(String id) {
        return switch (id) {
            case "garden" -> new Tuning(false, 200.0, 1.0, 0.5, 0.0, 1.0, 0.0, 0.5, 0.25);
            case "mine" -> new Tuning(true, 200.0, 0.6, 0.5, 35.0, 0.75, 0.0, 0.25, 0.35);
            case "herd" -> new Tuning(false, 200.0, 0.6, 0.5, 0.0, 1.0, 0.29, 0.55, 0.4);
            case "fight" -> new Tuning(false, 200.0, 0.6, 0.5, 40.0, 0.9, 0.0, 0.3, 0.35);
            case "friend" -> new Tuning(false, 200.0, 0.4, 0.5, 0.0, 1.0, 0.0, 0.0, 0.2);
            default -> new Tuning(false, 200.0, 0.4, 0.5, 0.0, 1.0, 0.0, 0.4, 0.5);
        };
    }

    SkillHover(SkillBranches.Branch branch) {
        this.branch = branch;
        this.n2 = SkillHover.tuning(branch.id());
        String id = branch.id();
        this.muzzle = id.equals("borya");
        this.mines2 = this.hit = id.equals("mine");
        this.fodder = id.equals("herd");
        this.harvest = id.equals("garden");
        this.fight = id.equals("fight");
        this.friendship = id.equals("friend");
    }

    int saw() {
        if (this.pov != null) {
            return this.pov.smashed ? this.pov.in : this.pov.old;
        }
        return SkillTiers.show2(this.branch.id());
    }

    SkillBranches.Tier tier() {
        return this.branch.step().get(this.saw() - 1);
    }

    static double withFlight(double t) {
        double c1 = 1.70158;
        double c3 = c1 + 1.0;
        return 1.0 + c3 * Math.pow(t - 1.0, 3.0) + c1 * Math.pow(t - 1.0, 2.0);
    }

    static double smooth(double t) {
        return t * t * (3.0 - 2.0 * t);
    }

    static double noise(double t, double GRAIN) {
        double[] r = new double[7];
        for (int n = 1; n <= 6; ++n) {
            double v = StrictMath.sin(GRAIN * 12.9898 + (double)n * 78.233) * 43758.5453;
            r[n] = v - Math.floor(v);
        }
        return 0.5 * Math.sin(t * (1.5 + r[1]) * 2.0 + r[2] * 6.283) + 0.3 * Math.sin(t * (2.6 + r[3]) * 2.0 + r[4] * 6.283) + 0.2 * Math.sin(t * (4.1 + r[5]) * 2.0 + r[6] * 6.283);
    }

    double f(boolean above) {
        return above ? SkillHover.withFlight(this.nav) : SkillHover.smooth(this.nav);
    }

    int growth(boolean above) {
        return (int)Math.min(2.0, Math.max(0.0, Math.floor(2.0 * this.f(above) + 0.5)));
    }

    void frame(boolean above, long now, SkillClip clip) {
        Iterator<Deferred> it = this.deferred2.iterator();
        while (it.hasNext()) {
            Deferred o = it.next();
            if (now < o.whenName()) continue;
            SkillSounds.sound(o.z2(), o.thunder(), o.height());
            it.remove();
        }
        long dt = Math.min(100L, this.wasFrame == Long.MIN_VALUE ? 0L : now - this.wasFrame);
        this.wasFrame = now;
        this.nav = Math.max(0.0, Math.min(1.0, this.nav + (above ? (double)dt / 160.0 : (double)(-dt) / 120.0)));
        if (above && !this.wasAbove) {
            SkillHover.tickAim();
        }
        if (above != this.wasAbove) {
            this.pointed(above, now, clip);
        }
        this.wasAbove = above;
        if (this.hit && above && this.hitBegan != Long.MIN_VALUE && !this.hitWas && (double)now >= (double)this.hitBegan + this.momentHit()) {
            this.hitWas = true;
            this.splash(now);
            SkillSounds.sound(SoundEvents.BLOCK_STONE_BREAK, 1.0 * this.n2.thunderIcon(), SkillSounds.rand(0.75, 0.85));
            this.shakeTo = now + 120L;
        }
        if (this.fodder && above && this.fodderBegan != Long.MIN_VALUE && !this.fodderWas && now >= this.fodderBegan + 130L) {
            this.fodderWas = true;
            this.splash(now + 250L);
            SkillSounds.sound(SoundEvents.ENTITY_GENERIC_EAT, (0.5 + 0.5 * SkillSounds.CASE.nextDouble()) * this.n2.thunderIcon(), (double)SkillSounds.scatter() * 0.2 + 1.0);
            this.minesWith = now + 250L;
            long t = 0L;
            int i = 0;
            while (i < 5) {
                this.heart2(now + t);
                ++i;
                t += (long)SkillSounds.rand(40.0, 90.0);
            }
            this.trackHeart = now + (long)SkillSounds.rand(700.0, 1300.0);
        }
        if (this.fodder && above && this.fodderWas && now >= this.trackHeart) {
            this.heart2(now);
            this.trackHeart = now + (long)SkillSounds.rand(700.0, 1300.0);
        }
        if (this.friendship && above && this.beatBegan != Long.MIN_VALUE) {
            int KNOCK = (int)((now - this.beatBegan) / 860L);
            if (KNOCK >= this.hitHeart) {
                this.hitHeart = KNOCK + 1;
                SkillSounds.sound(SoundEvents.BLOCK_NOTE_BLOCK_BASEDRUM, 0.7 * this.n2.thunderIcon(), 1.35);
            }
            if (now - this.purrBegan >= 2800L) {
                this.purrBegan = now;
                this.purr();
            }
        }
        if (this.fight && clip != null && this.pov != null) {
            if (this.clipBegan != Long.MIN_VALUE || this.clipBack || this.clipPoint != null) {
                this.clipBegan = Long.MIN_VALUE;
                this.clipBack = false;
                this.clipPlayedOut = false;
                this.clipPoint = null;
                this.clipDeparture = false;
                this.clipMix = false;
                this.self = false;
            }
            if (above) {
                this.clipWait = true;
            }
        } else if (this.fight && clip != null && this.clipWait) {
            this.clipWait = false;
            if (above) {
                this.clipPointed(now, clip);
            }
        }
        if (this.fight && clip != null && (above || this.self) && this.clipBegan != Long.MIN_VALUE && !this.hitWas && this.frameClip(now, clip) >= clip.hit) {
            this.hitWas = true;
            this.hitAlongLock(now);
        }
    }

    private void hitAlongLock(long now) {
        switch (this.lock.ordinal()) {
            case 1: {
                this.slash = false;
                this.twitch = now;
                SkillSounds.sound((SoundEvent)SoundEvents.BLOCK_NOTE_BLOCK_BASS, 0.35, 0.7);
                break;
            }
            case 2: {
                this.broke = now;
                this.hitSword(now);
                SkillSounds.sound(SoundEvents.ENTITY_ITEM_BREAK, 0.3, 1.0);
                SkillSounds.sound(SoundEvents.BLOCK_SMITHING_TABLE_USE, 0.4, 1.0);
                this.deferred2.add(new Deferred(now + 30L, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.22, 1.1));
                break;
            }
            default: {
                this.hitSword(now);
                this.shakeTo = now + 120L;
            }
        }
    }

    void clipSelf(long now) {
        this.self = true;
        this.clipBack = false;
        this.clipPlayedOut = false;
        this.clipDeparture = false;
        this.clipMix = false;
        this.hitWas = false;
        this.slash = true;
        this.clipBegan = now;
    }

    private void pointed(boolean above, long now, SkillClip clip) {
        if (above) {
            this.endSplash = 0L;
            this.existsDiamond = false;
            if (this.hit || this.fight) {
                this.hitBegan = now;
                if (!this.self) {
                    this.hitWas = false;
                }
                if (this.fight && clip != null && !this.self) {
                    this.clipPointed(now, clip);
                }
            } else if (this.fodder) {
                this.fodderBegan = now + 120L;
                this.fodderWas = false;
                this.existsChicken = false;
            } else if (this.friendship) {
                this.beatBegan = now;
                this.hitHeart = 0;
                this.purrBegan = now;
                this.blinkBegan = now + 450L;
                this.purr();
            } else if (this.muzzle) {
                this.downTo = 0L;
                this.trackDown = now + 1000L;
                this.trackBlink = now + (long)SkillSounds.rand(900.0, 2200.0);
                if (this.voiceWas == Long.MIN_VALUE || now - this.voiceWas < 0L || now - this.voiceWas >= 2000L) {
                    this.voiceWas = now;
                    SkillSounds.sound(SoundEvents.ENTITY_CAT_PURREOW, 3.0 * this.n2.thunderIcon(), (double)SkillSounds.scatter() * 0.2 + 1.0);
                }
            } else {
                this.splash(now);
                SkillSounds.sound(SoundEvents.ITEM_HOE_TILL, 0.8 * this.n2.thunderIcon(), 1.0);
            }
        } else {
            this.release2(now);
            this.hitBegan = Long.MIN_VALUE;
            this.fodderBegan = Long.MIN_VALUE;
            this.beatBegan = Long.MIN_VALUE;
            if (this.fight && clip != null && (!this.self || this.hitWas)) {
                this.clipLeave(now, clip);
            }
        }
    }

    private static void tickAim() {
        SkillSounds.sound((SoundEvent)SoundEvents.BLOCK_NOTE_BLOCK_HAT, 0.15, 1.6 * ((double)SkillSounds.scatter() * 0.05 + 1.0));
    }

    private void purr() {
        SkillSounds.sound(SkillSounds.PURR, 0.8 * this.n2.thunderIcon(), (double)SkillSounds.scatter() * 0.1 + 1.0);
    }

    private static List<String> withWeight(List<SkillBranches.Share> list2, int n) {
        ArrayList<SkillBranches.Share> remainder = new ArrayList<SkillBranches.Share>(list2);
        ArrayList<String> out = new ArrayList<String>();
        while (out.size() < n && !remainder.isEmpty()) {
            double all2 = 0.0;
            for (SkillBranches.Share d3 : remainder) {
                all2 += d3.weight();
            }
            double r = SkillSounds.CASE.nextDouble() * all2;
            int i = 0;
            while (true) {
                r -= ((SkillBranches.Share)remainder.get(i)).weight();
                if (!(r > 0.0) || i >= remainder.size() - 1) break;
                ++i;
            }
            out.add(((SkillBranches.Share)remainder.remove(i)).what());
        }
        return out;
    }

    private List<String> setLivestock(List<SkillBranches.Share> list2, int n) {
        ArrayList<SkillBranches.Share> NOT = new ArrayList<SkillBranches.Share>();
        ArrayList<SkillBranches.Share> course = new ArrayList<SkillBranches.Share>();
        for (SkillBranches.Share d3 : list2) {
            (CHICKEN.contains(d3.what()) ? course : NOT).add(d3);
        }
        List<String> SET = SkillHover.withWeight(NOT, n);
        if (!course.isEmpty() && SkillSounds.CASE.nextDouble() < 0.25) {
            String toward = SkillHover.withWeight(course, 1).get(0);
            if (SET.size() >= n) {
                SET.set(SkillSounds.CASE.nextInt(SET.size()), toward);
            } else {
                SET.add(SkillSounds.CASE.nextInt(SET.size() + 1), toward);
            }
        }
        return SET;
    }

    void splash(long now) {
        double[] dArray;
        List<String> SET;
        int n = 5 + SkillSounds.CASE.nextInt(3);
        List<SkillBranches.Share> list2 = this.tier().loot();
        List<String> list = SET = this.fodder ? this.setLivestock(list2, n) : SkillHover.withWeight(list2, n);
        if (this.harvest && !SET.isEmpty() && list2.stream().anyMatch(d3 -> d3.what().equals("potato")) && SkillSounds.CASE.nextDouble() < 0.08) {
            SET.set(0, "poisonous_potato");
        }
        for (int i = 0; i < SET.size(); ++i) {
            if (!SET.get(i).equals("шерсть")) continue;
            SET.set(i, SkillHover.withWeight(WOOL, 1).get(0));
        }
        this.existsDiamond = SET.contains("diamond");
        this.existsChicken = SET.stream().anyMatch(CHICKEN::contains);
        ArrayList<Double> corner = new ArrayList<Double>();
        for (int i = 0; i < SET.size(); ++i) {
            corner.add(Math.toRadians(-105.0 + 210.0 * ((double)i + 0.5) / (double)SET.size() + (double)SkillSounds.rand(-14.0, 14.0)));
        }
        Collections.shuffle(corner);
        double toward = this.n2.timeFlight() / 490.0;
        if (this.hit) {
            double[] dArray2 = new double[2];
            dArray2[0] = 15.0;
            dArray = dArray2;
            dArray2[1] = 60.0;
        } else {
            double[] dArray3 = new double[2];
            dArray3[0] = 45.0;
            dArray = dArray3;
            dArray3[1] = 160.0;
        }
        double[] GAP_N = dArray;
        double t = (double)now + (double)SkillSounds.rand(0.0, this.hit ? 15.0 : 50.0) * toward;
        for (int i = 0; i < SET.size(); ++i) {
            this.particle.add(new Particle(SET.get(i), (long)t, this.n2.timeFlight() * (double)SkillSounds.rand(0.85, 1.15), (Double)corner.get(i)));
            t += (double)SkillSounds.rand(GAP_N[0], GAP_N[1]) * toward;
        }
        long end = 0L;
        for (Particle ch : this.particle) {
            if (ch.departure != null) continue;
            end = Math.max(end, ch.t0 + (long)ch.flight);
        }
        this.endSplash = end;
    }

    private void release2(long now) {
        double toward = this.n2.timeFlight() / 490.0;
        ArrayList<Particle> my = new ArrayList<Particle>();
        for (Particle ch : this.particle) {
            if (ch.departure != null) continue;
            my.add(ch);
        }
        Collections.shuffle(my);
        double t = now;
        for (Particle ch : my) {
            if (ch.t0 > now) {
                ch.dead = true;
                continue;
            }
            ch.departure = new Departure(this.n2.falls(), (long)t, toward, this.n2.timeFlight() * (double)SkillSounds.rand(0.85, 1.15));
            t += (double)SkillSounds.rand(20.0, 110.0) * toward;
        }
    }

    double[] whereParticle(Particle ch, long now) {
        if (ch.departure == null || now < ch.departure.t0) {
            double[] p = SkillHover.flight(ch, now);
            return new double[]{p[0], p[1], 1.0, 0.0};
        }
        Departure by = ch.departure;
        if (by.from == null) {
            by.from = SkillHover.flight(ch, by.t0);
        }
        double fx = by.from[0];
        double fy = by.from[1];
        if (by.falls) {
            double d = (double)(now - by.t0) / 1000.0 / by.toward;
            return new double[]{fx + by.vx * d, fy + by.vy * d + 450.0 * d * d / 2.0, 1.0 - d / 0.6, 0.0};
        }
        double q = Math.max(0.0, Math.min(1.0, (double)(now - by.t0) / by.dur));
        double e = q * q;
        return new double[]{fx - fx * e, fy - fy * e, q > 0.6 ? 1.0 - (q - 0.6) / 0.4 : 1.0, q >= 1.0 ? 1.0 : 0.0};
    }

    private static double[] flight(Particle ch, long time) {
        double p = Math.max(0.0, Math.min(1.0, (double)(time - ch.t0) / ch.flight));
        double e = 1.0 - Math.pow(1.0 - p, 3.0);
        double bx = Math.sin((double)time / 1000.0 * ch.ω + ch.phase) * ch.amp * e;
        double by = Math.cos((double)time / 1000.0 * ch.ω * 0.8 + ch.phase2) * ch.amp * 0.7 * e;
        return new double[]{Math.sin(ch.a) * ch.far * e + bx, -Math.cos(ch.a) * ch.far * e + by};
    }

    List<Visible> particleFrame(long now) {
        ArrayList<Visible> out = new ArrayList<Visible>();
        for (int k = this.particle.size() - 1; k >= 0; --k) {
            Particle ch = this.particle.get(k);
            if (ch.dead) {
                this.particle.remove(k);
                continue;
            }
            if (now < ch.t0) continue;
            double[] p = this.whereParticle(ch, now);
            if (ch.departure != null && now >= ch.departure.t0 && !ch.departure.sound && (ch.departure.falls || p[3] == 1.0)) {
                ch.departure.sound = true;
                this.soundLeave();
            }
            if (p[2] <= 0.0 || p[3] == 1.0) {
                this.particle.remove(k);
                continue;
            }
            if (!ch.popSound) {
                ch.popSound = true;
                this.soundAppeared(ch);
            }
            out.add(new Visible(ch, p[0], p[1], Math.min(1.0, p[2])));
        }
        return out;
    }

    List<double[]> heartFrame(long now) {
        ArrayList<double[]> out = new ArrayList<double[]>();
        for (int k = this.heart.size() - 1; k >= 0; --k) {
            Heart with = this.heart.get(k);
            double t = now - with.t0();
            if (t > with.alive2()) {
                this.heart.remove(k);
                continue;
            }
            if (t < 0.0) continue;
            double p = t / with.alive2();
            double e = 1.0 - (1.0 - p) * (1.0 - p);
            out.add(new double[]{with.x() + Math.sin(t / 180.0 + with.swingIdle()) * 0.8, with.y() - with.lifts2() * e, p > 0.7 ? (1.0 - p) / 0.3 : 1.0});
        }
        return out;
    }

    List<double[]> starFrame(long now) {
        ArrayList<double[]> out = new ArrayList<double[]>();
        for (int k = this.star.size() - 1; k >= 0; --k) {
            Star z2 = this.star.get(k);
            double t = now - z2.t0();
            if (t >= z2.alive2()) {
                this.star.remove(k);
                continue;
            }
            if (t < 0.0) continue;
            double sec = t / 1000.0;
            double tor = (1.0 - Math.exp(-4.0 * sec)) / 4.0;
            out.add(new double[]{12.0 + z2.vx() * tor, -12.0 + z2.vy() * tor + 40.0 * sec * sec, z2.grey() * (1.0 - t / z2.alive2())});
        }
        return out;
    }

    void soundAppeared(Particle ch) {
        if (this.mines2 && GEMS.contains(ch.name)) {
            SkillSounds.sound(SkillSounds.AMETHYST, 0.5 * this.n2.thunderLoot(), SkillSounds.rand(0.9, 1.3));
        } else {
            SkillSounds.sound(SoundEvents.ENTITY_ITEM_PICKUP, 0.2 * this.n2.thunderLoot(), ((double)SkillSounds.scatter() * 0.7 + 1.0) * 2.0);
        }
        if (this.fodder && CHICKEN.contains(ch.name)) {
            SkillSounds.sound(SoundEvents.ENTITY_CHICKEN_AMBIENT, 1.6 * this.n2.thunderIcon(), (double)SkillSounds.scatter() * 0.2 + 1.0);
        }
    }

    void soundLeave() {
        SkillSounds.sound(SoundEvents.ENTITY_ITEM_PICKUP, 0.2 * this.n2.thunderLoot(), ((double)SkillSounds.scatter() * 0.4 + 1.0) * 1.1);
    }

    private void heart2(long t0) {
        this.heart.add(new Heart(t0, SkillSounds.rand(-13.0, 13.0), SkillSounds.rand(-16.0, -8.0), SkillSounds.rand(12.0, 20.0), SkillSounds.rand(700.0, 950.0), SkillSounds.rand(0.0, 6.283)));
    }

    private void hitSword(long now) {
        SkillBranches.Tier with = this.tier();
        SkillSounds.sound(switch (with.soundSword() == null ? "weak" : with.soundSword()) {
            case "strong" -> SoundEvents.ENTITY_PLAYER_ATTACK_STRONG;
            case "sweep" -> SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP;
            default -> SoundEvents.ENTITY_PLAYER_ATTACK_WEAK;
        }, this.n2.thunderIcon(), 1.0);
        if (with.crit()) {
            SkillSounds.sound(SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, this.n2.thunderIcon(), 1.0);
            for (int i = 0; i < 14; ++i) {
                double a = SkillSounds.rand(0.0, 6.283);
                double v = SkillSounds.rand(30.0, 80.0);
                this.star.add(new Star(now + (long)SkillSounds.rand(0.0, 40.0), Math.cos(a) * v, Math.sin(a) * v - 15.0, SkillSounds.rand(300.0, 500.0), SkillSounds.rand(0.7, 1.0)));
            }
        }
    }

    double drag(boolean above, long now) {
        if (!this.fodder || !above || this.fodderBegan == Long.MIN_VALUE) {
            return 0.0;
        }
        long t = now - this.fodderBegan;
        if (t < 0L) {
            return 0.0;
        }
        if (t < 130L) {
            return SkillHover.smooth((double)t / 130.0);
        }
        if (t < 390L) {
            return 1.0 - SkillHover.withFlight((double)(t - 130L) / 260.0);
        }
        return 0.0;
    }

    double beat(boolean above, long now) {
        if (!this.friendship) {
            return 0.0;
        }
        if (above && this.beatBegan != Long.MIN_VALUE) {
            return SkillHover.pushed((now - this.beatBegan) % 860L);
        }
        if (this.tier().shine()) {
            return 0.35 * SkillHover.pushed(now % 1100L);
        }
        return 0.0;
    }

    private static double pushed(long t) {
        return t >= 0L && t < 110L ? Math.sin(Math.PI * (double)t / 110.0) : 0.0;
    }

    private double momentHit() {
        return 210.0 / this.n2.speedHit();
    }

    double cornerHit(long now) {
        if (!this.hit || this.hitBegan == Long.MIN_VALUE) {
            return 0.0;
        }
        double sk = this.n2.speedHit();
        double A = Math.toRadians(this.n2.windup());
        double t = now - this.hitBegan;
        double T1 = 140.0 / sk;
        double T2 = 70.0 / sk;
        if (t < T1) {
            return -A * (1.0 - Math.pow(1.0 - t / T1, 2.0));
        }
        if (t < T1 + T2) {
            double q = (t - T1) / T2;
            return -A + A * 1.35 * q * q;
        }
        double τ = (t - T1 - T2) / 1000.0 * sk;
        return A * 0.35 * Math.exp(-9.0 * τ) * Math.cos(30.0 * τ);
    }

    private static double gap(double average) {
        double floor2 = Math.max(1.0, Math.floor(average * 20.0 * 0.25 + 0.5));
        double tick2 = Math.floor(Math.min(-Math.log(1.0 - SkillSounds.CASE.nextDouble()) * average * 20.0, average * 20.0 * 5.0) + 0.5);
        return Math.max(floor2, tick2) / 20.0;
    }

    private static double towardGoals(double offFrom, double toward, double step2) {
        return Math.abs(toward - offFrom) <= step2 ? toward : offFrom + Math.signum(toward - offFrom) * step2;
    }

    double aliveMuzzle(boolean above, double mX, double mY, double cx, double cy, double f, long now) {
        double dt = Math.min(0.1, (double)Math.max(0L, this.muzzleWas == Long.MIN_VALUE ? 0L : now - this.muzzleWas) / 1000.0);
        this.muzzleWas = now;
        double[][] goals = new double[2][2];
        if (above) {
            if (mX != this.mouseX || mY != this.mouseY) {
                this.mouseX = mX;
                this.mouseY = mY;
                this.downTo = 0L;
                this.trackDown = now + 1000L;
            }
            if (now >= this.downTo && now >= this.trackDown) {
                this.downTo = now + (long)SkillSounds.rand(1000.0, 1400.0);
                this.trackDown = this.downTo + (long)SkillSounds.rand(2500.0, 4500.0);
            }
            if (now >= this.downTo) {
                double growth = 1.0 + 0.3 * f;
                double cell = 2.5 * growth;
                double u = 4.0 + (mX + 0.5 - cx) / cell;
                double v = 4.0 + (mY + 0.5 - (cy - 1.5 * f - 1.5 * growth)) / cell;
                for (int e = 0; e < 2; ++e) {
                    goals[e][0] = (u - MUZZLE_EYE[e][0]) / 2.4;
                    goals[e][1] = (v - MUZZLE_EYE[e][1]) / 2.4;
                }
            } else {
                goals[1][1] = 0.75;
                goals[0][1] = 0.75;
            }
            if (this.blinkWith == Long.MIN_VALUE && now >= this.trackBlink) {
                this.blinkWith = now;
                this.trackBlink = now + 233L + (long)(SkillHover.gap(3.0) * 1000.0);
            }
        }
        for (int e = 0; e < 2; ++e) {
            this.mzr[e][0] = SkillHover.towardGoals(this.mzr[e][0], Math.max(MUZZLE_MOVE[e][0], Math.min(MUZZLE_MOVE[e][1], goals[e][0])), 9.0 * dt);
            this.mzr[e][1] = SkillHover.towardGoals(this.mzr[e][1], Math.max(-0.85, Math.min(0.75, goals[e][1])), 9.0 * dt);
        }
        double eyelid = 0.0;
        if (this.blinkWith != Long.MIN_VALUE) {
            double t = (double)(now - this.blinkWith) / 233.0;
            if (t >= 1.0 || t < 0.0) {
                this.blinkWith = Long.MIN_VALUE;
            } else {
                eyelid = t < 0.4 ? t / 0.4 : (1.0 - t) / 0.6;
            }
        }
        return eyelid;
    }

    int frameClip(long now, SkillClip clip) {
        return (int)Math.floor((double)((now - this.clipBegan) * (long)clip.fps) / 1000.0 + 0.5);
    }

    private double frameBack(long now, SkillClip clip) {
        return this.clipBackOffFrom - ((double)now - this.clipBackT0) * (double)clip.fps / 1000.0 * 1.5;
    }

    private void clipPointed(long now, SkillClip clip) {
        if (this.pov != null) {
            this.clipWait = true;
            return;
        }
        if (this.clipBegan != Long.MIN_VALUE) {
            this.clipPlayedOut = false;
            return;
        }
        double f = this.clipBack ? Math.max(0.0, this.frameBack(now, clip)) : 0.0;
        this.clipMix = false;
        if (!this.clipBack) {
            if (this.clipPoint != null) {
                this.clipMix = true;
                this.clipMixAim = false;
                this.clipMixOffFrom = SkillClip.takesApart(this.clipPoint);
                this.clipMixT0 = now;
            } else if (this.nav > 0.5) {
                this.clipMix = true;
                this.clipMixAim = true;
                this.clipMixT0 = now;
            }
        }
        this.clipBack = false;
        this.clipPlayedOut = false;
        this.hitWas = false;
        this.slash = true;
        this.clipDeparture = false;
        this.clipBegan = now - (long)(f * 1000.0 / (double)clip.fps);
    }

    private void clipLeave(long now, SkillClip clip) {
        this.clipWait = false;
        if (this.clipBegan == Long.MIN_VALUE) {
            return;
        }
        int f = Math.max(0, Math.min(clip.frame - 1, this.frameClip(now, clip)));
        if (!this.hitWas && f < clip.hit) {
            this.clipBack = true;
            this.clipBackT0 = now;
            this.clipBackOffFrom = f;
            this.clipBegan = Long.MIN_VALUE;
        } else {
            if (!this.hitWas) {
                this.hitWas = true;
                this.hitAlongLock(now);
            }
            this.clipPlayedOut = true;
        }
    }

    int clipFrame(boolean above, long now, SkillClip clip) {
        if (this.clipBack) {
            double f = this.frameBack(now, clip);
            if (f <= 0.0) {
                this.clipBack = false;
                this.clipPoint = null;
                return -1;
            }
            return (int)Math.max(0.0, Math.min((double)(clip.frame - 1), Math.floor(f + 0.5)));
        }
        if (this.clipBegan == Long.MIN_VALUE) {
            return -1;
        }
        int i = this.frameClip(now, clip);
        if (!above && i >= clip.freeze) {
            this.clipBegan = Long.MIN_VALUE;
            this.clipPlayedOut = false;
            this.self = false;
            return -1;
        }
        return Math.max(0, Math.min(clip.frame - 1, i));
    }

    private static double[] pointFrame(SkillClip clip, int k, double mx, double my) {
        float[] toward = clip.sword[k];
        return new double[]{mx + (double)toward[0], my + (double)toward[1], mx + (double)toward[2], my + (double)toward[3], mx + (double)toward[4], my + (double)toward[5]};
    }

    SwordFrame swordFrame(boolean above, long now, SkillClip clip, double mx, double my, double[] calm) {
        double[] tr;
        double q = 0.0;
        int i = this.clipFrame(above, now, clip);
        if (i >= 0) {
            tr = SkillHover.pointFrame(clip, i, mx, my);
            if (this.clipMix) {
                double q0 = Math.max(0.0, Math.min(1.0, (double)(now - this.clipMixT0) / 120.0));
                if (q0 >= 1.0) {
                    this.clipMix = false;
                } else {
                    SkillClip.Breakdown offFrom = this.clipMixAim ? SkillClip.takesApart(SkillHover.pointFrame(clip, clip.frame - 1, mx, my)) : this.clipMixOffFrom;
                    tr = SkillClip.withTake(SkillClip.mix(offFrom, SkillClip.takesApart(tr), SkillHover.smooth(q0)));
                }
            }
            this.clipOpacity = clip.sword[i][6];
            this.clipPoint = tr;
            this.clipDeparture = false;
        } else if (this.clipPoint != null) {
            if (!this.clipDeparture) {
                this.clipDeparture = true;
                this.clipDepartureT0 = now;
                this.clipDepartureOffFrom = SkillClip.takesApart(this.clipPoint);
                this.clipDepartureOpacity = this.clipOpacity;
            }
            if ((q = Math.max(0.0, Math.min(1.0, (double)(now - this.clipDepartureT0) / 150.0))) >= 1.0) {
                this.clipPoint = null;
                this.clipDeparture = false;
                return null;
            }
            double e = 1.0 - Math.pow(1.0 - q, 3.0);
            tr = SkillClip.withTake(SkillClip.mix(this.clipDepartureOffFrom, SkillClip.takesApart(calm), e));
            this.clipOpacity = this.clipDepartureOpacity + (1.0 - this.clipDepartureOpacity) * e;
        } else {
            return null;
        }
        double tn = i >= 0 ? Math.max(0.0, Math.min(1.0, (double)i * 1000.0 / (double)clip.fps / 160.0)) : 1.0 - q;
        return new SwordFrame(tr, this.clipOpacity, tn);
    }

    void beganPromotion(long now) {
        int old = SkillTiers.show2(this.branch.id());
        this.pov = new LevelUp(old, old + 1, now);
        SkillSounds.sound(SkillSounds.RISER, 0.3, 1.0);
        int[] stages = new int[]{1, 3, 5, 7, 9};
        for (int k = 0; k < stages.length; ++k) {
            long whenName = now + Math.round((double)(690L * (long)stages[k]) / 10.0);
            this.deferred2.add(this.harvest ? new Deferred(whenName, SoundEvents.ITEM_HOE_TILL, (0.9 + 0.3 * (double)k) * 0.15, 0.8 + 0.1 * (double)k) : new Deferred(whenName, SkillSounds.KNOCK, (0.6 + 0.15 * (double)k) * 0.15, 0.5 + 0.08 * (double)k));
        }
    }

    void smashed(long now, SkillArt.Picture OLD) {
        this.pov.smashed = true;
        if (OLD != null) {
            int w = OLD.w();
            double mz = 32.0 / (double)w;
            double share2 = this.muzzle ? 0.22 : 0.45 * Math.pow(16.0 / (double)w, 2.0);
            SkillBranches.Tier with = this.branch.step().get(this.pov.old - 1);
            for (int y = 0; y < OLD.h(); ++y) {
                for (int x = 0; x < w; ++x) {
                    int c = OLD.p()[y * w + x];
                    if (c >>> 24 == 0 || SkillSounds.CASE.nextDouble() > share2) continue;
                    double ox = ((double)x + 0.5 - (double)w / 2.0) * mz + (double)with.dx();
                    double oy = ((double)y + 0.5 - (double)w / 2.0) * mz + (double)with.dy();
                    double d = Math.hypot(ox, oy);
                    double STRENGTH = SkillSounds.rand(50.0, 150.0);
                    d = d == 0.0 ? 1.0 : d;
                    this.shard.add(new Shard(now, ox, oy, ox / d * STRENGTH + (double)SkillSounds.rand(-30.0, 30.0), oy / d * STRENGTH - (double)SkillSounds.rand(40.0, 110.0), SkillSounds.rand(450.0, 800.0), 0xFF000000 | c & 0xFFFFFF));
                }
            }
        }
        SkillSounds.sound(SoundEvents.ENTITY_ITEM_BREAK, 0.8 * this.n2.thunderIcon(), SkillSounds.rand(0.8, 1.2));
        SkillSounds.sound(SoundEvents.ENTITY_PLAYER_LEVELUP, 0.6 * this.n2.thunderIcon(), 1.0);
    }

    boolean playedOut(long now) {
        return this.pov != null && now - this.pov.t0 > 1410L;
    }

    void tookOffPromotion() {
        this.pov = null;
        this.deferred2.clear();
    }

    List<double[]> shardFrame(long now) {
        ArrayList<double[]> out = new ArrayList<double[]>();
        for (int k = this.shard.size() - 1; k >= 0; --k) {
            Shard o = this.shard.get(k);
            double d = (double)(now - o.t0()) / 1000.0;
            if (d * 1000.0 > o.alive2()) {
                this.shard.remove(k);
                continue;
            }
            if (d < 0.0) continue;
            out.add(new double[]{o.x() + o.vx() * d, o.y() + o.vy() * d + 600.0 * d * d / 2.0, 1.0 - d * 1000.0 / o.alive2(), o.color2()});
        }
        return out;
    }

    @ClientOnly
    record Tuning(boolean falls, double timeFlight, double strengthWiggle, double speedWiggle, double windup, double speedHit, double drag, double thunderLoot, double thunderIcon) {
    }

    @ClientOnly
    static enum Lock {
        NO,
        LOCKED,
        BREAKS;

    }

    @ClientOnly
    static final class LevelUp {
        final int old;
        final int in;
        final long t0;
        boolean smashed;

        LevelUp(int old, int in, long t0) {
            this.old = old;
            this.in = in;
            this.t0 = t0;
        }
    }

    @ClientOnly
    private record Deferred(long whenName, SoundEvent z2, double thunder, double height) {
    }

    @ClientOnly
    static final class Particle {
        final String name;
        final boolean cube;
        final long t0;
        final double flight;
        final double a;
        final double far;
        final double phase;
        final double phase2;
        final double ω;
        final double amp;
        Departure departure;
        boolean popSound;
        boolean dead;

        Particle(String name, long t0, double flight, double a) {
            this.name = name;
            this.cube = name.endsWith("_wool");
            this.t0 = t0;
            this.flight = flight;
            this.a = a;
            this.far = SkillSounds.rand(24.0, 38.0);
            this.phase = SkillSounds.rand(0.0, 6.283);
            this.phase2 = SkillSounds.rand(0.0, 6.283);
            this.ω = SkillSounds.rand(1.8, 3.4);
            this.amp = SkillSounds.rand(1.0, 2.2);
        }
    }

    @ClientOnly
    static final class Departure {
        final boolean falls;
        final long t0;
        final double toward;
        final double vx;
        final double vy;
        final double dur;
        double[] from;
        boolean sound;

        Departure(boolean falls, long t0, double toward, double dur) {
            this.falls = falls;
            this.t0 = t0;
            this.toward = toward;
            this.vx = SkillSounds.rand(-25.0, 25.0);
            this.vy = SkillSounds.rand(-70.0, -30.0);
            this.dur = dur;
        }
    }

    @ClientOnly
    record Visible(Particle ch, double x, double y, double a) {
    }

    @ClientOnly
    record Heart(long t0, double x, double y, double lifts2, double alive2, double swingIdle) {
    }

    @ClientOnly
    record Star(long t0, double vx, double vy, double alive2, double grey) {
    }

    @ClientOnly
    record SwordFrame(double[] tr, double opacity, double tn) {
    }

    @ClientOnly
    record Shard(long t0, double x, double y, double vx, double vy, double alive2, int color2) {
    }
}

