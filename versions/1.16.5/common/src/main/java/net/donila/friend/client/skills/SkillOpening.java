/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.skills;

import net.donila.friend.platform.ClientOnly;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.donila.friend.client.skills.SkillBranches;
import net.donila.friend.client.skills.SkillHover;
import net.donila.friend.client.skills.SkillSounds;
import net.minecraft.sound.SoundEvents;

@ClientOnly
final class SkillOpening {
    static final long BORYA_MS = 270L;
    static final long MUG_AFTER = 180L;
    static final long BETWEEN = 85L;
    static final long FLIGHT = 940L;
    private static final double SPRINGY = 1.25;
    private static final double PERIOD = 0.8;
    private static final double WIGGLE = 1.2;
    private static final double SPEED_WIGGLE = 0.25;
    private static final double THUNDER_BORYA = 0.25;
    private static final double THUNDER_MUG = 0.1;
    static final long LENGTH_MS = 1545L;
    private final List<String> alongHourly = new ArrayList<String>();
    private long t0 = Long.MIN_VALUE;
    private boolean soundBorya;
    private final boolean[] flewOut;

    private static double[] support(String id) {
        double[] dArray;
        switch (id) {
            case "borya": {
                double[] dArray2 = new double[2];
                dArray2[0] = 0.0;
                dArray = dArray2;
                dArray2[1] = 30.0;
                break;
            }
            case "mine": {
                double[] dArray3 = new double[2];
                dArray3[0] = -5.5;
                dArray = dArray3;
                dArray3[1] = 22.0;
                break;
            }
            case "herd": {
                double[] dArray4 = new double[2];
                dArray4[0] = 5.5;
                dArray = dArray4;
                dArray4[1] = 22.0;
                break;
            }
            case "garden": {
                double[] dArray5 = new double[2];
                dArray5[0] = -2.0;
                dArray = dArray5;
                dArray5[1] = 5.0;
                break;
            }
            case "fight": {
                double[] dArray6 = new double[2];
                dArray6[0] = 2.0;
                dArray = dArray6;
                dArray6[1] = 5.0;
                break;
            }
            default: {
                double[] dArray7 = new double[2];
                dArray7[0] = 0.0;
                dArray = dArray7;
                dArray7[1] = 1.0;
            }
        }
        return dArray;
    }

    SkillOpening(List<SkillBranches.Branch> BRANCH) {
        ArrayList<SkillBranches.Branch> in = new ArrayList<SkillBranches.Branch>(BRANCH);
        in.sort(Comparator.comparingInt(x -> Math.floorMod(x.corner2(), 360)));
        for (SkillBranches.Branch x2 : in) {
            this.alongHourly.add(x2.id());
        }
        this.flewOut = new boolean[in.size()];
    }

    void frame(long now) {
        if (this.t0 == Long.MIN_VALUE) {
            this.t0 = now;
        }
        if (!this.soundBorya) {
            this.soundBorya = true;
            SkillSounds.sound(SoundEvents.ENTITY_ITEM_PICKUP, 0.15, 0.8);
        }
        long t = now - this.t0;
        for (int i = 0; i < this.flewOut.length; ++i) {
            if (this.flewOut[i] || t < 180L + (long)i * 85L) continue;
            this.flewOut[i] = true;
            SkillSounds.sound(SoundEvents.ENTITY_ITEM_PICKUP, 0.05, 1.0 + 0.1 * (double)i);
        }
    }

    boolean gettingUp(long now) {
        return this.t0 != Long.MIN_VALUE && now - this.t0 >= 1845L;
    }

    double borya(long now) {
        double p = this.t0 == Long.MIN_VALUE ? 0.0 : Math.max(0.0, Math.min(1.0, (double)(now - this.t0) / 270.0));
        return p < 1.0 ? Math.max(0.0, SkillHover.withFlight(p)) : 1.0;
    }

    double[] mug(String id, long now, double x, double y, double cx, double footY, double KBORYA, double body) {
        int i;
        long t = this.t0 == Long.MIN_VALUE ? 0L : now - this.t0;
        double q = (double)(t - 180L - (long)(i = Math.max(0, this.alongHourly.indexOf(id))) * 85L) / 940.0;
        if (q < 0.0) {
            return new double[]{0.0, 0.0, 1.0};
        }
        double dx = 0.0;
        double dy = 0.0;
        if (q < 1.0) {
            double e = SkillOpening.springy(q, 1.25, 0.8);
            double[] o = SkillOpening.support(id);
            dx = (cx + KBORYA * o[0] * Math.cos(Math.toRadians(body)) - x) * (1.0 - e);
            dy = (footY - KBORYA * o[1] - y) * (1.0 - e);
        }
        double sec = (double)now / 1000.0 * 0.25;
        double GRAIN = 11.0 + 7.3 * (double)i;
        return new double[]{dx + 1.2 * SkillHover.noise(sec, GRAIN), dy + 1.2 * SkillHover.noise(sec, GRAIN + 3.7), 0.0};
    }

    static double springy(double t, double a, double p) {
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
}

