package net.donila.friend.client.skills;

import net.donila.friend.platform.ClientOnly;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.sounds.SoundEvents;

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
    private final List<String> alongHourly = new ArrayList<>();
    private long t0 = Long.MIN_VALUE;
    private boolean soundBorya;
    private final boolean[] flewOut;

    private static double[] support(String id) {
        return switch (id) {
            case "borya" -> new double[]{0.0, 30.0};
            case "mine" -> new double[]{-5.5, 22.0};
            case "herd" -> new double[]{5.5, 22.0};
            case "garden" -> new double[]{-2.0, 5.0};
            case "fight" -> new double[]{2.0, 5.0};
            default -> new double[]{0.0, 1.0};
        };
    }

    SkillOpening(List<SkillBranches.Branch> BRANCH) {
        List<SkillBranches.Branch> in = new ArrayList<>(BRANCH);
        in.sort(Comparator.comparingInt(xx -> Math.floorMod(xx.corner2(), 360)));

        for (SkillBranches.Branch x : in) {
            this.alongHourly.add(x.id());
        }

        this.flewOut = new boolean[in.size()];
    }

    void frame(long now) {
        if (this.t0 == Long.MIN_VALUE) {
            this.t0 = now;
        }

        if (!this.soundBorya) {
            this.soundBorya = true;
            SkillSounds.sound(SoundEvents.ITEM_PICKUP, 0.15, 0.8);
        }

        long t = now - this.t0;

        for (int i = 0; i < this.flewOut.length; i++) {
            if (!this.flewOut[i] && t >= 180L + i * 85L) {
                this.flewOut[i] = true;
                SkillSounds.sound(SoundEvents.ITEM_PICKUP, 0.05, 1.0 + 0.1 * i);
            }
        }
    }

    boolean gettingUp(long now) {
        return this.t0 != Long.MIN_VALUE && now - this.t0 >= 1845L;
    }

    double borya(long now) {
        double p = this.t0 == Long.MIN_VALUE ? 0.0 : Math.max(0.0, Math.min(1.0, (now - this.t0) / 270.0));
        return p < 1.0 ? Math.max(0.0, SkillHover.withFlight(p)) : 1.0;
    }

    double[] mug(String id, long now, double x, double y, double cx, double footY, double KBORYA, double body) {
        int i = Math.max(0, this.alongHourly.indexOf(id));
        long t = this.t0 == Long.MIN_VALUE ? 0L : now - this.t0;
        double q = (t - 180L - i * 85L) / 940.0;
        if (q < 0.0) {
            return new double[]{0.0, 0.0, 1.0};
        }

        double dx = 0.0;
        double dy = 0.0;
        if (q < 1.0) {
            double e = springy(q, 1.25, 0.8);
            double[] o = support(id);
            dx = (cx + KBORYA * o[0] * Math.cos(Math.toRadians(body)) - x) * (1.0 - e);
            dy = (footY - KBORYA * o[1] - y) * (1.0 - e);
        }

        double sec = now / 1000.0 * 0.25;
        double GRAIN = 11.0 + 7.3 * i;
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
