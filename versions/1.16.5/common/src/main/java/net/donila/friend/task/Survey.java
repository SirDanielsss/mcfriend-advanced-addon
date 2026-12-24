/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Sights;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;

final class Survey {
    static final int RADIUS = 12;
    static final int HEIGHT = 6;
    static final int AGAIN_LOOK = 40;
    static final int NOT_OFTEN = 600;
    static final int PAUSE_OFF_FROM = 4;
    static final int PAUSE_TO = 10;
    static final int UNDER_FEET_OFF_FROM = 25;
    static final int UNDER_FEET_TO = 50;
    static final int LANDMARK_OFF_FROM = 25;
    static final int LANDMARK_TO = 70;
    static final int IN_FAR_OFF_FROM = 50;
    static final int IN_FAR_TO = 100;
    static final int SHOULDER_OFF_FROM = 20;
    static final int SHOULDER_TO = 35;
    static final float LONG = 0.08f;
    static final int SCAN_POINT_OFF_FROM = 3;
    static final int SCAN_POINT_TO = 5;
    static final int SCAN_OFF_FROM = 8;
    static final int SCAN_TO = 14;
    static final float SCAN_STEP_OFF_FROM = 6.0f;
    static final float SCAN_STEP_TO = 9.0f;
    static final float SCAN = 0.35f;
    static final float SQUINTS = 0.3f;
    static final double OPENS = 12.0;
    static final double FAR = 32.0;
    static final double UNDER_FEET_NEAREST = 2.0;
    static final double UNDER_FEET_FAR = 4.0;
    static final float EYE = 20.0f;
    static final float WIDTH = 55.0f;
    static final float NEARBY_SHARE = 0.8f;
    static final int HOLD_OFF_FROM = 40;
    static final int HOLD_TO = 100;
    static final float ASIDE_OFF_FROM = 20.0f;
    static final float ASIDE_TO = 60.0f;
    static final float ANOTHER = 15.0f;
    static final float TILT_OFF_FROM = 5.0f;
    static final float TILT_TO = 20.0f;
    static final float HIGHER = 0.3f;
    static final float LOWER = 0.3f;
    static final int TURNS_OFF_FROM = 20;
    static final int TURNS_TO = 35;
    static final double WALL = 2.0;
    static final int SIDES = 16;
    static final float CAUGHT_UP = 10.0f;
    static final int OFF_FROM_WALL_TO = 60;
    static final int LOOKED_AROUND_OFF_FROM = 400;
    static final int LOOKED_AROUND_TO = 800;
    static final int WEIGHT_LANDMARK = 5;
    static final int WEIGHT_IN_FAR = 3;
    static final int WEIGHT_UNDER_FEET = 2;
    static final int TRY_ON = 6;
    static final int LONG_AGO = 900;
    static final double NEW_THING = 2.0;
    static final double NEW_KIND = 1.5;
    private Vec3d point;
    private int left;
    private String what = "";
    private boolean squints;
    private final List<Vec3d> scan = new ArrayList<Vec3d>();
    private int pause;
    private int lookedAround2;
    private final Map<Long, Integer> saw = new HashMap<Long, Integer>();
    private final Map<Sights.Landmark, Integer> kindLast = new HashMap<Sights.Landmark, Integer>();
    private float holdAside;
    private float holdTilt;
    private int holdTo;
    private boolean lookedAround;
    private boolean began;
    private boolean turnsAway;
    private int turnsAwayWith;
    private List<Sights.Notable> landmark2 = List.of();
    private int searchAgain;
    private BlockPos searchWhere;

    Survey() {
    }

    void tick(BoryaEntity who) {
        if (this.point != null && who.eyes().point() != this.point) {
            this.forgets(who);
        }
        if (!this.began) {
            this.began = true;
            this.holdTo = 0;
        }
        if (this.turnsAway) {
            if (!this.fromReturn(who)) {
                return;
            }
            this.turnsAway = false;
            this.holdTo = who.age + this.between(who, 40, 100);
            this.watchedUntil(who);
            this.pause = this.between(who, 4, 10);
        }
        who.inspects2();
        if (who.age >= this.holdTo && !this.lookedAround) {
            if (this.offFromWall(who)) {
                return;
            }
            if (!Tiredness.tired(who)) {
                this.newSides(who);
                return;
            }
            this.holdTo = who.age + this.between(who, 40, 100);
        }
        if (this.pause > 0) {
            --this.pause;
            return;
        }
        if (this.point != null && this.left > 0) {
            if (--this.left > 0) {
                return;
            }
            if (!this.scan.isEmpty()) {
                this.thereTo(who, this.scan.remove(0), this.between(who, 8, 14), this.what, true);
                return;
            }
            this.watchedUntil(who);
            this.pause = this.between(who, 4, 10);
            return;
        }
        this.choice(who);
    }

    void reset(BoryaEntity who) {
        if (this.point != null) {
            this.ended(who);
        }
        this.pause = 0;
        this.began = false;
        this.turnsAway = false;
        this.lookedAround = false;
    }

    String what() {
        return this.point == null || this.left <= 0 ? "" : this.what;
    }

    private void choice(BoryaEntity who) {
        if (Tiredness.tired(who)) {
            this.underFeet(who);
            return;
        }
        boolean nights = who.getEntityWorld().isNight();
        if (this.lookedAround2 == 0) {
            this.lookedAround2 = who.age + this.whenLookedAround(who, nights);
        }
        if (who.age >= this.lookedAround2) {
            this.lookedAround2 = who.age + this.whenLookedAround(who, nights);
            this.acrossPrepShoulder(who);
            return;
        }
        Sights.Notable thing2 = this.landmark2(who, nights);
        double weightLandmark = thing2 == null ? 0.0 : 5.0 * this.noticed(who, thing2.where()) * (this.longAgo(who, thing2.kind()) ? 1.5 : 1.0);
        double lot = who.getEntityWorld().random.nextDouble() * (weightLandmark + 3.0 + 2.0);
        if (lot < weightLandmark) {
            this.onPrepLandmark(who, thing2);
            return;
        }
        if (lot < weightLandmark + 3.0 && !who.enemy().alert() && this.inFar(who)) {
            return;
        }
        this.underFeet(who);
    }

    private void underFeet(BoryaEntity who) {
        float turns = this.support(who);
        for (int attempt = 0; attempt < 4; ++attempt) {
            float may = this.support(who) + this.aside(who);
            if (!(this.opens(who, may) >= 2.0)) continue;
            turns = may;
            break;
        }
        double far = 2.0 + who.getEntityWorld().random.nextDouble() * 2.0;
        double corner2 = Math.toRadians(turns);
        Vec3d whereTo = who.getPos().add(-Math.sin(corner2) * far, 0.1, Math.cos(corner2) * far);
        this.thereTo(who, whereTo, this.length(who, 25, 50), "под ноги", true);
    }

    private boolean inFar(BoryaEntity who) {
        for (int attempt = 0; attempt < 4; ++attempt) {
            int all2;
            float turns = this.support(who) + this.aside(who);
            float tilt = this.holdTilt - who.getEntityWorld().random.nextFloat() * 4.0f;
            Vec3d sides = Vec3d.fromPolar((float)tilt, (float)turns);
            if (!Sights.opens((Entity)who, sides, 12.0)) continue;
            if (who.getEntityWorld().random.nextFloat() < 0.35f) {
                int points = this.between(who, 3, 5);
                float step2 = 6.0f + who.getEntityWorld().random.nextFloat() * 3.0f;
                if (who.getEntityWorld().random.nextBoolean()) {
                    step2 = -step2;
                }
                float began = turns - step2 * (float)(points - 1) / 2.0f;
                this.scan.clear();
                for (int i = 1; i < points; ++i) {
                    this.scan.add(this.inFar(who, tilt, began + step2 * (float)i));
                }
                int first = this.between(who, 8, 14);
                this.thereTo(who, this.inFar(who, tilt, began), first, "вдаль", true);
                all2 = first + (points - 1) * 14;
            } else {
                all2 = this.length(who, 50, 100);
                this.thereTo(who, new Vec3d(who.getX(), who.getEyeY(), who.getZ()).add(sides.multiply(32.0)), all2, "вдаль", true);
            }
            if (who.getEntityWorld().random.nextFloat() < 0.3f) {
                this.pinch(who, all2);
            }
            return true;
        }
        return false;
    }

    private Vec3d inFar(BoryaEntity who, float tilt, float turns) {
        return new Vec3d(who.getX(), who.getEyeY(), who.getZ()).add(Vec3d.fromPolar((float)tilt, (float)turns).multiply(32.0));
    }

    private void acrossPrepShoulder(BoryaEntity who) {
        Sights.Notable behindUs = this.behindUs(who);
        if (behindUs != null) {
            int howMany = this.between(who, 20, 35) + 10;
            this.saw.put(behindUs.where().asLong(), who.age + 600);
            this.kindLast.put(behindUs.kind(), who.age);
            this.thereTo(who, Vec3d.ofCenter((Vec3i)behindUs.where()), howMany, "через плечо " + behindUs.kind().word, false);
            this.lookedAround = true;
            if (behindUs.kind() == Sights.Landmark.WATER) {
                this.pinch(who, howMany);
            }
            return;
        }
        for (int attempt = 0; attempt < 4; ++attempt) {
            float turns = who.bodyYaw + 180.0f + (who.getEntityWorld().random.nextFloat() * 2.0f - 1.0f) * 40.0f;
            if (this.opens(who, turns) < 2.0) continue;
            Vec3d whereTo = new Vec3d(who.getX(), who.getEyeY(), who.getZ()).add(Vec3d.fromPolar((float)0.0f, (float)turns).multiply(8.0));
            this.thereTo(who, whereTo, this.between(who, 20, 35), "через плечо", false);
            this.lookedAround = true;
            return;
        }
        this.underFeet(who);
    }

    private Sights.Notable behindUs(BoryaEntity who) {
        this.search(who);
        ArrayList<Sights.Notable> may = new ArrayList<Sights.Notable>();
        for (Sights.Notable thing2 : this.landmark2) {
            Integer to = this.saw.get(thing2.where().asLong());
            if (to != null && to > who.age || this.onPrepKind(who, thing2.where()) > 0.15 || thing2.kind() == Sights.Landmark.LEAF) continue;
            may.add(thing2);
        }
        for (int attempt = 0; attempt < 6 && !may.isEmpty(); ++attempt) {
            Sights.Notable thing2;
            thing2 = (Sights.Notable)may.remove(who.getEntityWorld().random.nextInt(may.size()));
            if (!Sights.sawCell((Entity)who, thing2.where())) continue;
            return thing2;
        }
        return null;
    }

    private void onPrepLandmark(BoryaEntity who, Sights.Notable thing2) {
        Vec3d whereTo;
        BlockPos where = thing2.where();
        int howMany = switch (thing2.kind()) {
            case WATER -> {
                whereTo = new Vec3d((double)where.getX() + 0.5, (double)where.getY() + 0.9, (double)where.getZ() + 0.5);
                yield this.length(who, 25, 50);
            }
            case LEAF -> {
                whereTo = new Vec3d((double)where.getX() + 0.5, (double)where.getY(), (double)where.getZ() + 0.5);
                yield this.length(who, 25, 50);
            }
            default -> {
                whereTo = Vec3d.ofCenter((Vec3i)where);
                yield this.length(who, 25, 70);
            }
        };
        this.saw.put(where.asLong(), who.age + 600);
        this.kindLast.put(thing2.kind(), who.age);
        this.thereTo(who, whereTo, howMany, thing2.kind().word, true);
        if (thing2.kind() == Sights.Landmark.WATER) {
            this.pinch(who, howMany);
        }
    }

    private Sights.Notable landmark2(BoryaEntity who, boolean nights) {
        this.search(who);
        ArrayList<Sights.Notable> may = new ArrayList<Sights.Notable>();
        ArrayList<Double> weight = new ArrayList<Double>();
        double eyeHeight = who.getEyeY();
        for (Sights.Notable thing2 : this.landmark2) {
            Integer to = this.saw.get(thing2.where().asLong());
            if (to != null && to > who.age || thing2.kind() == Sights.Landmark.LEAF && (double)thing2.where().getY() < eyeHeight + 1.0 || thing2.kind() == Sights.Landmark.WATER && !who.getEntityWorld().getFluidState(thing2.where().up()).isEmpty()) continue;
            double far = Math.sqrt(thing2.where().getSquaredDistance(new BlockPos(who.getX(), who.getEyeY(), who.getZ())));
            may.add(thing2);
            weight.add(this.weight(thing2.kind(), nights) / (1.0 + far / 6.0) * this.onPrepKind(who, thing2.where()) * (this.longAgo(who, thing2.kind()) ? 2.0 : 1.0));
        }
        for (int attempt = 0; attempt < 6 && !may.isEmpty(); ++attempt) {
            int i = this.atRandom(who, weight);
            Sights.Notable thing2 = (Sights.Notable)may.remove(i);
            weight.remove(i);
            if (!Sights.sawCell((Entity)who, thing2.where())) continue;
            return thing2;
        }
        return null;
    }

    private double onPrepKind(BoryaEntity who, BlockPos where) {
        double dx = (double)where.getX() + 0.5 - who.getX();
        double dz = (double)where.getZ() + 0.5 - who.getZ();
        float thereTo = (float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float corner2 = Math.abs(MathHelper.wrapDegrees((float)(thereTo - this.support(who))));
        if (corner2 <= 25.0f) {
            return 3.0;
        }
        return corner2 <= 70.0f ? 0.6 : 0.1;
    }

    private boolean longAgo(BoryaEntity who, Sights.Landmark kind) {
        Integer whenName = this.kindLast.get(kind);
        return whenName == null || who.age - whenName > 900;
    }

    private double noticed(BoryaEntity who, BlockPos where) {
        double onPrepKind = this.onPrepKind(who, where);
        return onPrepKind >= 3.0 ? 1.0 : (onPrepKind >= 0.6 ? 0.4 : 0.1);
    }

    private double weight(Sights.Landmark kind, boolean nights) {
        return switch (kind) {
            default -> throw new IllegalStateException(null, null);
            case ORE -> 0;
            case LIGHT_N -> {
                if (nights) {
                    yield 4.0;
                }
                yield 2.0;
            }
            case FLOWER -> 0;
            case WATER, LEAF, THING -> 0;
        };
    }

    private void search(BoryaEntity who) {
        BlockPos here = who.getBlockPos();
        if (who.age < this.searchAgain && this.searchWhere != null && here.getManhattanDistance((Vec3i)this.searchWhere) <= 2) {
            return;
        }
        this.landmark2 = Sights.landmark2(who.getEntityWorld(), (Entity)who, 12, 6, who.getEntityWorld().random);
        this.searchAgain = who.age + 40;
        this.searchWhere = here;
        this.saw.values().removeIf(to -> to <= who.age);
    }

    private void thereTo(BoryaEntity who, Vec3d whereTo, int tick2, String what, boolean eye3) {
        this.point = whereTo;
        this.left = Math.max(1, tick2);
        this.what = what;
        if (eye3) {
            who.eyes().look(whereTo);
        } else {
            who.eyes().look2(whereTo, false);
        }
    }

    private void pinch(BoryaEntity who, int tick2) {
        who.eyes().past(3, (float)tick2 / 20.0f);
        this.squints = true;
    }

    private void watchedUntil(BoryaEntity who) {
        if (this.squints) {
            who.eyes().extinguish(3);
        }
        this.squints = false;
        this.lookedAround = false;
        this.scan.clear();
        this.left = 0;
        this.what = "";
    }

    private void ended(BoryaEntity who) {
        if (who.eyes().point() == this.point) {
            who.eyes().release2();
        }
        this.forgets(who);
    }

    private void forgets(BoryaEntity who) {
        if (this.squints) {
            who.eyes().extinguish(3);
        }
        this.squints = false;
        this.lookedAround = false;
        this.turnsAway = false;
        this.point = null;
        this.scan.clear();
        this.what = "";
    }

    private float support(BoryaEntity who) {
        return who.bodyYaw + this.holdAside;
    }

    private void newSides(BoryaEntity who) {
        float aside = Float.NaN;
        float nearby = Float.NaN;
        float farAside = this.holdAside;
        double far2 = -1.0;
        for (int attempt = 0; attempt < 8; ++attempt) {
            float corner2 = 20.0f + who.getEntityWorld().random.nextFloat() * 40.0f;
            float may = who.getEntityWorld().random.nextBoolean() ? corner2 : -corner2;
            double far = this.opens(who, who.bodyYaw + may);
            if (far >= 2.0) {
                if (Math.abs(may - this.holdAside) >= 15.0f) {
                    aside = may;
                    break;
                }
                if (Float.isNaN(nearby)) {
                    nearby = may;
                }
            }
            if (!(far > far2)) continue;
            far2 = far;
            farAside = may;
        }
        if (Float.isNaN(aside)) {
            aside = Float.isNaN(nearby) ? farAside : nearby;
        }
        float r = who.getEntityWorld().random.nextFloat();
        float tilt = 5.0f + who.getEntityWorld().random.nextFloat() * 15.0f;
        this.holdAside = aside;
        this.holdTilt = r < 0.3f ? -tilt : (r < 0.6f ? tilt : 0.0f);
        this.holdTo = who.age + this.between(who, 40, 100);
        this.watchedUntil(who);
        this.pause = 0;
        Vec3d whereTo = new Vec3d(who.getX(), who.getEyeY(), who.getZ()).add(Vec3d.fromPolar((float)this.holdTilt, (float)this.support(who)).multiply(8.0));
        this.thereTo(who, whereTo, this.between(who, 20, 35), "по сторонам", false);
    }

    private double opens(BoryaEntity who, float turns) {
        return Sights.opensOnPrep((Entity)who, Vec3d.fromPolar((float)0.0f, (float)turns), 12.0);
    }

    private boolean offFromWall(BoryaEntity who) {
        if (this.opens(who, who.bodyYaw) >= 2.0) {
            return false;
        }
        double[] far = new double[16];
        double far2 = 0.0;
        for (int i = 1; i < 16; ++i) {
            far[i] = this.opens(who, who.bodyYaw + (float)i * 360.0f / 16.0f);
            far2 = Math.max(far2, far[i]);
        }
        if (far2 < 2.0) {
            return false;
        }
        int better = -1;
        for (int i = 1; i < 16; ++i) {
            if (!(far[i] >= far2 - 0.5) || better >= 0 && Math.min(i, 16 - i) >= Math.min(better, 16 - better)) continue;
            better = i;
        }
        float turns = who.bodyYaw + (float)better * 360.0f / 16.0f;
        Vec3d whereTo = new Vec3d(who.getX(), who.getEyeY(), who.getZ()).add(Vec3d.fromPolar((float)0.0f, (float)turns).multiply(8.0));
        this.holdAside = 0.0f;
        this.holdTilt = 0.0f;
        this.turnsAway = true;
        this.turnsAwayWith = who.age;
        this.thereTo(who, whereTo, 60, "отворачивается от стены", false);
        McFriend.LOGGER.info("Боря: встал лицом к стене ({} бл) — поворачиваюсь на {}°, там открыто на {} бл", new Object[]{String.format(Locale.ROOT, "%.1f", this.opens(who, who.bodyYaw)), Math.round(MathHelper.wrapDegrees((float)((float)better * 360.0f / 16.0f))), String.format(Locale.ROOT, "%.0f", far[better])});
        return true;
    }

    private boolean fromReturn(BoryaEntity who) {
        if (this.point == null || who.age - this.turnsAwayWith >= 60) {
            return true;
        }
        return Gaze.asideTo((MobEntity)who, this.point) <= 10.0 && Math.abs(MathHelper.wrapDegrees((float)(who.getHeadYaw() - who.bodyYaw))) <= 10.0f;
    }

    private float aside(BoryaEntity who) {
        float span = who.getEntityWorld().random.nextFloat() < 0.8f ? 20.0f : 55.0f;
        return (who.getEntityWorld().random.nextFloat() * 2.0f - 1.0f) * span;
    }

    private int length(BoryaEntity who, int offFrom, int to) {
        double r = who.getEntityWorld().random.nextDouble();
        int howMany = offFrom + (int)Math.round((double)(to - offFrom) * r * r);
        return who.getEntityWorld().random.nextFloat() < 0.08f ? howMany * 2 : howMany;
    }

    private int whenLookedAround(BoryaEntity who, boolean nights) {
        int howMany = this.between(who, 400, 800);
        return nights ? howMany / 2 : howMany;
    }

    private int atRandom(BoryaEntity who, List<Double> weight) {
        double all2 = 0.0;
        for (double in : weight) {
            all2 += in;
        }
        double r = who.getEntityWorld().random.nextDouble() * all2;
        for (int i = 0; i < weight.size(); ++i) {
            if (!((r -= weight.get(i).doubleValue()) < 0.0)) continue;
            return i;
        }
        return weight.size() - 1;
    }

    private int between(BoryaEntity who, int least, int most) {
        return least + who.getEntityWorld().random.nextInt(most - least + 1);
    }
}

