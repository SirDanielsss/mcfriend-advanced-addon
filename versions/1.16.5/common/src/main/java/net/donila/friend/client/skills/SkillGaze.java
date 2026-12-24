/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.skills;

import net.donila.friend.platform.ClientOnly;

import java.util.Collection;
import net.donila.friend.client.skills.SkillHover;
import net.donila.friend.client.skills.SkillSounds;
import net.donila.friend.face.Eyes;

@ClientOnly
final class SkillGaze {
    private static final double ASKEW = 25.0;
    private static final double PATIENCE = 0.6;
    private static final double SPEED_HEAD = 30.0;
    private static final double BOUND_HEAD = 75.0;
    private static final double BOUND_TILT = 9.0;
    static final double MOVE = 44.75;
    static final double SPAN = 1.5;
    private static final double SPEED_EYE = 500.0;
    private static final double STRAIGHT = 3.0;
    private static final double ACCELERATION = 5.0;
    private static final double TAIL = 20.0;
    private static final double TAIL_STEP = 2.5;
    private static final double STEP_BODY = 9.0;
    private static final double STOCK_HEAD = 10.0;
    private static final double BLINK_OFF_FROM = 20.0;
    private static final double EYE_SH = 320.5;
    private static final double PUPIL_SH = 231.0;
    private static final double PUPIL_IN = 248.0;
    private static final double TOP = 6.0;
    private static final double LOWER = 4.0;
    private static final double EYE_ASIDE = 2.6266666666666665;
    private static final double EYE_HIGHER = 3.05;
    private static final double EYE_AHEAD = 4.0;
    private static final double SHINE = 233.0;
    private static final double DEEPER = 96.0;
    private static final double SWIM_SPAN = 5.0;
    private static final double SWIM_ON_PREP_ALIVE = 0.35;
    private static final double SWIM_WAIT = 1.2;
    private static final double SWIM_PAUSE = 0.5;
    private static final double SWIM_SPEED = 40.0;
    private static final long NO = Long.MIN_VALUE;
    private double body;
    private double head;
    private double tilt;
    private double pastTenseBody;
    private double pastTenseHead;
    private double pastTenseTilt;
    private boolean lead;
    private boolean wasGoals;
    private int askew;
    private int leadTick;
    private int stands;
    private double skAside = 30.0;
    private double skTilt = 30.0;
    private double hold2;
    private double wasYaw;
    private double wasPitch;
    private long tickWhen = Long.MIN_VALUE;
    private long was = Long.MIN_VALUE;
    private double bodyNow;
    private double headNow;
    private double tiltNow;
    private final double[][] pupil = new double[2][2];
    private final double[] swim = new double[2];
    private final double[] swimGoals = new double[2];
    private long waitTo;
    private long arrivalWhen;
    private boolean wasArrived;
    private long blink2;
    private boolean doubleName;
    double surprise;
    double pinch;
    double glad;
    double click;
    double slow;
    private final double[] pastTenseFeelings = new double[]{Double.NaN, 0.0, 0.0, 0.0, 0.0};
    private long wasFeelings = Long.MIN_VALUE;

    SkillGaze() {
    }

    double body() {
        return this.bodyNow;
    }

    double head() {
        return this.headNow;
    }

    double tilt() {
        return this.tiltNow;
    }

    private static double wrap(double a) {
        return ((a + 180.0) % 360.0 + 360.0) % 360.0 - 180.0;
    }

    private static double between(double x, double a, double b) {
        return Math.max(a, Math.min(b, x));
    }

    private static double towardGoals(double offFrom, double toward, double step2) {
        return Math.abs(toward - offFrom) <= step2 ? toward : offFrom + Math.signum(toward - offFrom) * step2;
    }

    private static double notFar(double a, double b, double h) {
        return b + SkillGaze.between(SkillGaze.wrap(a - b), -h, h);
    }

    private static int tickEye(double corner2) {
        return (int)Math.max(2L, Math.round(Math.min(Math.abs(corner2), 29.833333333333332) / 500.0 * 20.0) + 2L);
    }

    private void tick(double tsYaw, double tsPitch, long now) {
        double grip;
        double aside = SkillGaze.wrap(tsYaw - this.head);
        double goals2Tilt = SkillGaze.between(tsPitch, -9.0, 9.0);
        double remTilt = goals2Tilt - this.tilt;
        double corner2 = Math.max(Math.abs(aside), Math.abs(remTilt));
        if (corner2 > (grip = Math.min(25.0, 29.833333333333332))) {
            ++this.askew;
            if (this.askew >= SkillGaze.tickEye(corner2)) {
                this.lead = true;
            }
        } else if (corner2 > 3.0) {
            ++this.askew;
            if ((long)this.askew >= Math.round(12.0)) {
                this.lead = true;
            }
        } else {
            this.askew = 0;
        }
        if (this.lead && corner2 <= 3.0) {
            this.lead = false;
            this.askew = 0;
        }
        if (!this.lead) {
            this.leadTick = 0;
            this.skTilt = 30.0;
            this.skAside = 30.0;
        } else {
            ++this.leadTick;
            double far2 = Math.max(Math.abs(aside), Math.abs(remTilt));
            double common = 30.0 * Math.min(1.0, (double)this.leadTick / 5.0) * Math.min(1.0, far2 / Math.max(20.0, 75.0));
            this.skAside = far2 < 0.001 ? common : Math.max(1.0, common * Math.abs(aside) / far2);
            this.skTilt = far2 < 0.001 ? common : Math.max(1.0, common * Math.abs(remTilt) / far2);
        }
        double wanted = this.lead ? tsYaw : this.head;
        double off = SkillGaze.wrap(wanted - this.body);
        double willReachFor = 65.0;
        if (Math.abs(off) > willReachFor) {
            this.body += SkillGaze.between(off - Math.signum(off) * willReachFor, -9.0, 9.0);
        }
        if (this.lead) {
            this.head = SkillGaze.towardGoals(this.head, this.head + aside, Math.max(1L, Math.round(this.skAside)));
        }
        this.head = SkillGaze.notFar(this.head, this.body, 75.0);
        if (this.lead) {
            this.tilt = SkillGaze.towardGoals(this.tilt, goals2Tilt, this.skTilt);
        }
        if (Math.abs(SkillGaze.wrap(this.head - this.hold2)) > 15.0) {
            this.stands = 0;
            this.hold2 = this.head;
            this.body = SkillGaze.notFar(this.body, this.head, 75.0);
        } else if (++this.stands > 10) {
            this.body = SkillGaze.notFar(this.body, this.head, 75.0 * (1.0 - SkillGaze.between((double)(this.stands - 10) / 10.0, 0.0, 1.0)));
        }
        if (this.wasGoals && Math.hypot(SkillGaze.wrap(tsYaw - this.wasYaw), tsPitch - this.wasPitch) > 20.0) {
            this.blinkNow(now);
        }
        this.wasGoals = true;
        this.wasYaw = tsYaw;
        this.wasPitch = tsPitch;
    }

    private static double[] pointAt(double[] T, double head, double tilt, double asideEye, double higherEye) {
        double a = -Math.toRadians(head);
        double b = -Math.toRadians(tilt);
        double x = T[0] * Math.cos(a) + T[2] * Math.sin(a);
        double z0 = -T[0] * Math.sin(a) + T[2] * Math.cos(a);
        double y = T[1] * Math.cos(b) + z0 * Math.sin(b);
        double z = -T[1] * Math.sin(b) + z0 * Math.cos(b);
        double ex = x - asideEye;
        double ey = y - higherEye;
        double ez = Math.max(0.3, z - 4.0);
        return new double[]{Math.toDegrees(Math.atan2(ex, ez)) * 1.5, Math.toDegrees(Math.atan2(ey, Math.hypot(ex, ez))) * 1.5};
    }

    void frame(long now, double mX, double mY, double cx, double footY, double K, Collection<SkillHover> BRANCH, Eyes.Doll doll) {
        if (this.was == Long.MIN_VALUE) {
            this.was = now;
            this.tickWhen = now;
            this.blink2 = now + 1800L;
        }
        double dt = Math.min(0.1, (double)(now - this.was) / 1000.0);
        this.was = now;
        double x = (mX - cx) / K;
        double y = (footY - mY) / K;
        double[] T = new double[]{x, y - 24.0, 7.0 + 0.8 * Math.hypot(x, y - 24.0 - 3.05)};
        double O0 = T[0];
        double O1 = T[1] - 3.05;
        double O2 = Math.max(0.3, T[2] - 4.0);
        double tsYaw = Math.toDegrees(Math.atan2(O0, O2));
        double tsPitch = Math.toDegrees(Math.atan2(O1, Math.hypot(O0, O2)));
        if (now - this.tickWhen > 1000L) {
            this.tickWhen = now;
        }
        while (now - this.tickWhen >= 50L) {
            this.pastTenseBody = this.body;
            this.pastTenseHead = this.head;
            this.pastTenseTilt = this.tilt;
            this.tick(tsYaw, tsPitch, now);
            this.tickWhen += 50L;
        }
        double share2 = (double)(now - this.tickWhen) / 50.0;
        this.bodyNow = this.pastTenseBody + (this.body - this.pastTenseBody) * share2;
        this.headNow = this.pastTenseHead + (this.head - this.pastTenseHead) * share2;
        this.tiltNow = this.pastTenseTilt + (this.tilt - this.pastTenseTilt) * share2;
        double step2 = 750.0 * dt;
        boolean arrived = true;
        for (int e = 0; e < 2; ++e) {
            double[] ts = SkillGaze.pointAt(T, this.headNow, this.tiltNow, (double)(e == 0 ? -1 : 1) * 2.6266666666666665, 3.05);
            ts[0] = SkillGaze.between(ts[0], -44.75, 44.75);
            for (int i = 0; i < 2; ++i) {
                this.pupil[e][i] = SkillGaze.towardGoals(this.pupil[e][i], ts[i], step2);
                if (this.pupil[e][i] == ts[i]) continue;
                arrived = false;
            }
        }
        SkillHover onPrepBranch = null;
        SkillHover sense = null;
        for (SkillHover h : BRANCH) {
            if (!h.wasAbove) continue;
            onPrepBranch = h;
            if (h.muzzle) continue;
            sense = h;
        }
        this.swim2(now, dt, arrived, onPrepBranch != null);
        this.feelings(now, sense);
        double f1 = SkillGaze.smoothOut(this.surprise);
        double f2 = SkillGaze.smoothOut(this.pinch);
        double f3 = SkillGaze.smoothOut(this.glad);
        double byTake = 36.0 * f2;
        double top = 6.0 + -8.0 * f1 + byTake * 0.6 + -2.0 * f3;
        double lower = 4.0 + -6.0 * f1 + byTake * 0.4 + 25.0 * f3;
        double GAP_N = Math.max(0.0, 100.0 - top - lower);
        double m = SkillGaze.smoothOut(this.slow);
        top += GAP_N * 0.6 * m;
        lower += GAP_N * 0.4 * m;
        double scale = 1.0 + 0.35 * f1 + 0.21212121212121215 * f3;
        double higher = 6.0 * f3;
        double width = 231.0 * scale * (1.0 - 0.65 * SkillGaze.smoothOut(this.click));
        double height = 248.0 * scale;
        double edge = Math.max(0.0, (320.5 - width) / 2.0);
        for (int e = 0; e < 2; ++e) {
            double aside = SkillGaze.between(this.pupil[e][0] + this.swim[0] * 1.5, -44.75, 44.75);
            doll.pupil[e][0] = (float)SkillGaze.between(aside, -edge, edge);
            doll.pupil[e][1] = (float)(this.pupil[e][1] + this.swim[1] * 1.5 + higher);
        }
        doll.top = (float)top;
        doll.lower = (float)lower;
        doll.width = (float)width;
        doll.height = (float)height;
        doll.blink = (float)this.blink(now);
    }

    private static double smoothOut(double x) {
        x = SkillGaze.between(x, 0.0, 1.0);
        return x * x * (3.0 - 2.0 * x);
    }

    private static double gap(double average) {
        double floor2 = Math.max(1.0, Math.floor(average * 20.0 * 0.25 + 0.5));
        double tick2 = Math.floor(Math.min(-Math.log(1.0 - SkillSounds.CASE.nextDouble()) * average * 20.0, average * 20.0 * 5.0) + 0.5);
        return Math.max(floor2, tick2) / 20.0;
    }

    private void swim2(long now, double dt, boolean arrived, boolean onPrepBranch) {
        boolean may;
        if (arrived && !this.wasArrived) {
            this.arrivalWhen = now;
        }
        this.wasArrived = arrived;
        double span = 5.0 * (onPrepBranch ? 1.0 : 0.35);
        double[] now2 = new double[]{this.surprise, this.pinch, this.glad, this.click, this.slow};
        boolean eyelidRides = false;
        for (int i = 0; i < now2.length; ++i) {
            if (Double.isNaN(this.pastTenseFeelings[0]) || !(Math.abs(now2[i] - this.pastTenseFeelings[i]) > 1.0E-5)) continue;
            eyelidRides = true;
        }
        System.arraycopy(now2, 0, this.pastTenseFeelings, 0, now2.length);
        boolean bl = may = span > 0.0 && arrived && !eyelidRides && (double)(now - this.arrivalWhen) / 1000.0 >= 0.5;
        if (!may) {
            this.swimGoals[1] = 0.0;
            this.swimGoals[0] = 0.0;
            this.waitTo = 0L;
        } else if (Math.abs(this.swim[0] - this.swimGoals[0]) < 0.01 && Math.abs(this.swim[1] - this.swimGoals[1]) < 0.01) {
            if (this.waitTo == 0L) {
                this.waitTo = now + (long)(SkillGaze.gap(1.2) * 1000.0);
            }
            if (now >= this.waitTo) {
                double corner2 = SkillSounds.CASE.nextDouble() * 2.0 * Math.PI;
                double far = Math.sqrt(SkillSounds.CASE.nextDouble()) * span;
                this.swimGoals[0] = Math.cos(corner2) * far;
                this.swimGoals[1] = Math.sin(corner2) * far * 0.6;
                this.waitTo = 0L;
            }
        }
        for (int i = 0; i < 2; ++i) {
            this.swim[i] = SkillGaze.towardGoals(this.swim[i], this.swimGoals[i], 40.0 * dt);
        }
    }

    private void blinkNow(long now) {
        long t = now - this.blink2;
        if (t >= 0L && (double)t <= 233.0) {
            return;
        }
        this.blink2 = now;
        this.doubleName = SkillSounds.CASE.nextDouble() < 0.2;
    }

    private double blink(long now) {
        long t = now - this.blink2;
        if (t < 0L) {
            return 0.0;
        }
        if ((double)t > 233.0) {
            if (this.doubleName) {
                this.doubleName = false;
                this.blink2 = now + 120L;
            } else {
                this.doubleName = SkillSounds.CASE.nextDouble() < 0.2;
                this.blink2 = now + 2000L + (long)(SkillSounds.CASE.nextDouble() * 4000.0);
            }
            return 0.0;
        }
        return 96.0 * Math.sin(Math.PI * (double)t / 233.0);
    }

    private void feelings(long now, SkillHover b) {
        double f;
        double dt = this.wasFeelings == Long.MIN_VALUE ? 0.0 : (double)Math.min(100L, now - this.wasFeelings) / 1000.0;
        this.wasFeelings = now;
        boolean fly = b != null && (b.endSplash == 0L || now < b.endSplash + 150L);
        double tsSurprise = 0.0;
        double tsPinch = 0.0;
        double tsGlad = 0.0;
        double tsClick = 0.0;
        if (b != null) {
            switch (b.branch.id()) {
                case "garden": {
                    if (fly) {
                        tsSurprise = 1.0;
                        break;
                    }
                    tsPinch = 1.0;
                    break;
                }
                case "mine": {
                    if (!fly && b.existsDiamond) {
                        tsGlad = 1.0;
                        break;
                    }
                    tsSurprise = 1.0;
                    break;
                }
                case "herd": {
                    if (!b.fodderWas || now < b.minesWith) break;
                    if (b.existsChicken) {
                        tsPinch = 1.0;
                        break;
                    }
                    tsGlad = 1.0;
                    break;
                }
                case "fight": {
                    tsClick = 1.0;
                    tsPinch = 0.5;
                    break;
                }
                case "friend": {
                    tsPinch = 0.25;
                    break;
                }
            }
        }
        this.surprise = SkillGaze.toward(this.surprise, tsSurprise, dt, 0.12, 0.45);
        this.pinch = SkillGaze.toward(this.pinch, tsPinch, dt, 0.12, 0.18);
        this.glad = SkillGaze.toward(this.glad, tsGlad, dt, 0.2, 0.45);
        this.click = SkillGaze.toward(this.click, tsClick, dt, 0.15, 0.35);
        this.slow = b != null && b.friendship && b.blinkBegan != Long.MIN_VALUE && now >= b.blinkBegan ? ((f = (double)(now - b.blinkBegan) / 1000.0 % 3.2) < 0.55 ? SkillHover.smooth(f / 0.55) : (f < 0.85 ? 1.0 : (f < 1.5 ? 1.0 - SkillHover.smooth((f - 0.85) / 0.65) : 0.0))) : Math.max(0.0, this.slow - dt / 0.3);
    }

    private static double toward(double now2, double goals2, double dt, double departure, double returnName) {
        return now2 < goals2 ? Math.min(goals2, now2 + dt / departure) : Math.max(goals2, now2 - dt / returnName);
    }
}

