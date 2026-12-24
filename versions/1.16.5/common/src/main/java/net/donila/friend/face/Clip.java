/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.face;

import java.util.ArrayList;
import java.util.List;

public final class Clip {
    public static final double CANVAS_W = 900.0;
    public static final double CANVAS_H = 420.0;

    private Clip() {
    }

    public static Rect eye(boolean left, double eyeW, double eyeH, double gap) {
        double x = left ? 450.0 - gap / 2.0 - eyeW : 450.0 + gap / 2.0;
        return new Rect(x, 210.0 - eyeH / 2.0, eyeW, eyeH);
    }

    public static List<Point> window(Rect eye, double upShare, double upTilt, double downShare, double downTilt) {
        return Clip.window(eye, eye, upShare, upTilt, downShare, downTilt);
    }

    public static List<Point> window(Rect shape, Rect lidsFrom, double upShare, double upTilt, double downShare, double downTilt) {
        List<Point> poly = new ArrayList<Point>(6);
        poly.add(new Point(shape.x(), shape.y()));
        poly.add(new Point(shape.right(), shape.y()));
        poly.add(new Point(shape.right(), shape.bottom()));
        poly.add(new Point(shape.x(), shape.bottom()));
        poly = Clip.cut(poly, Clip.lid(lidsFrom, upShare, upTilt, true));
        if (poly.size() < 3) {
            return List.of();
        }
        return (poly = Clip.cut(poly, Clip.lid(lidsFrom, 100.0 - downShare, downTilt, false))).size() < 3 ? List.of() : poly;
    }

    public static List<Point> inside(List<Point> window, Rect pupil) {
        if (window.size() < 3) {
            return List.of();
        }
        List<Point> poly = window;
        poly = Clip.cut(poly, new double[]{1.0, 0.0, -pupil.x()});
        poly = Clip.cut(poly, new double[]{-1.0, 0.0, pupil.right()});
        poly = Clip.cut(poly, new double[]{0.0, 1.0, -pupil.y()});
        return (poly = Clip.cut(poly, new double[]{0.0, -1.0, pupil.bottom()})).size() < 3 ? List.of() : poly;
    }

    public static List<Point> above(List<Point> poly, double y) {
        if (poly.size() < 3) {
            return List.of();
        }
        List<Point> out = Clip.cut(poly, new double[]{0.0, -1.0, y});
        return out.size() < 3 ? List.of() : out;
    }

    public static List<Point> below(List<Point> poly, double y) {
        if (poly.size() < 3) {
            return List.of();
        }
        List<Point> out = Clip.cut(poly, new double[]{0.0, 1.0, -y});
        return out.size() < 3 ? List.of() : out;
    }

    public static List<Point> strip(List<Point> poly, double top, double bottom) {
        return Clip.above(Clip.below(poly, top), bottom);
    }

    public static Rect pupil(Rect eye, double px, double py, double pw, double ph) {
        return Clip.pupil(eye, px, py, pw, ph, 0.0, true);
    }

    public static Rect pupil(Rect eye, double px, double py, double pw, double ph, double outward, boolean left) {
        double limit = (eye.w() - pw) / 2.0;
        double LEFT = left ? limit + Math.max(0.0, outward) : limit;
        double RIGHT = left ? limit : limit + Math.max(0.0, outward);
        double sx = Math.max(-LEFT, Math.min(RIGHT, px));
        double sy = Math.max(-eye.h(), Math.min(eye.h(), -py));
        return new Rect(eye.midX() + sx - pw / 2.0, eye.midY() + sy - ph / 2.0, pw, ph);
    }

    public static double[] onSegment(Point a, Point b, Rect r) {
        double[] dArray;
        double dx = b.x() - a.x();
        double dy = b.y() - a.y();
        double[] p = new double[]{-dx, dx, -dy, dy};
        double[] toward = new double[]{a.x() - r.x(), r.right() - a.x(), a.y() - r.y(), r.bottom() - a.y()};
        double offFrom = 0.0;
        double to = 1.0;
        for (int i = 0; i < 4; ++i) {
            if (Math.abs(p[i]) < 1.0E-9) {
                if (!(toward[i] < 0.0)) continue;
                return null;
            }
            double t = toward[i] / p[i];
            if (p[i] < 0.0) {
                if (t > to) {
                    return null;
                }
                if (!(t > offFrom)) continue;
                offFrom = t;
                continue;
            }
            if (t < offFrom) {
                return null;
            }
            if (!(t < to)) continue;
            to = t;
        }
        if (to - offFrom > 1.0E-6) {
            double[] dArray2 = new double[2];
            dArray2[0] = offFrom;
            dArray = dArray2;
            dArray2[1] = to;
        } else {
            dArray = null;
        }
        return dArray;
    }

    public static double[] band(Point a, Point b, double top, double lower) {
        double dy = b.y() - a.y();
        if (Math.abs(dy) < 1.0E-6) {
            double[] dArray;
            if (a.y() > top && a.y() < lower) {
                double[] dArray2 = new double[2];
                dArray2[0] = 0.0;
                dArray = dArray2;
                dArray2[1] = 1.0;
            } else {
                double[] dArray3 = new double[2];
                dArray3[0] = 0.0;
                dArray = dArray3;
                dArray3[1] = 0.0;
            }
            return dArray;
        }
        double d1 = (top - a.y()) / dy;
        double d22 = (lower - a.y()) / dy;
        return new double[]{Math.max(0.0, Math.min(d1, d22)), Math.min(1.0, Math.max(d1, d22))};
    }

    public static boolean wholeOn(Point a, Point b, Rect r) {
        double[] toward = Clip.onSegment(a, b, r);
        return toward != null && toward[0] <= 1.0E-6 && toward[1] >= 0.999999;
    }

    public static Point along(Point a, Point b, double share2) {
        return new Point(a.x() + (b.x() - a.x()) * share2, a.y() + (b.y() - a.y()) * share2);
    }

    private static double[] lid(Rect eye, double share, double tiltDeg, boolean keepBelow) {
        double mid = eye.y() + eye.h() * share / 100.0;
        double skew = Math.tan(Math.toRadians(tiltDeg)) * eye.w() / 2.0;
        double left = mid - skew;
        double right = mid + skew;
        double slope = (right - left) / eye.w();
        double[] plane = new double[]{-slope, 1.0, slope * eye.x() - left};
        if (!keepBelow) {
            plane[0] = -plane[0];
            plane[1] = -plane[1];
            plane[2] = -plane[2];
        }
        return plane;
    }

    private static List<Point> cut(List<Point> poly, double[] plane) {
        ArrayList<Point> out = new ArrayList<Point>(poly.size() + 2);
        for (int i = 0; i < poly.size(); ++i) {
            Point a = poly.get(i);
            Point b = poly.get((i + 1) % poly.size());
            double da = plane[0] * a.x() + plane[1] * a.y() + plane[2];
            double db = plane[0] * b.x() + plane[1] * b.y() + plane[2];
            if (da >= 0.0) {
                out.add(a);
            }
            if (da >= 0.0 == db >= 0.0) continue;
            double t = da / (da - db);
            out.add(new Point(a.x() + (b.x() - a.x()) * t, a.y() + (b.y() - a.y()) * t));
        }
        return out;
    }

    public record Rect(double x, double y, double w, double h) {
        public double right() {
            return this.x + this.w;
        }

        public double bottom() {
            return this.y + this.h;
        }

        public double midX() {
            return this.x + this.w / 2.0;
        }

        public double midY() {
            return this.y + this.h / 2.0;
        }
    }

    public record Point(double x, double y) {
    }
}

