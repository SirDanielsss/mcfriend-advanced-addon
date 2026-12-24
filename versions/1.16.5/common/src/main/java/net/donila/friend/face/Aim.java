/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.face;

public final class Aim {
    private Aim() {
    }

    public static float[] pupil(double headX, double headY, double headZ, double atX, double atY, double atZ, float headYaw, float headPitch, float sweep) {
        return Aim.pupil(headX, headY, headZ, atX, atY, atZ, headYaw, headPitch, 0.0, 0.0, sweep);
    }

    public static float[] pupil(double headX, double headY, double headZ, double atX, double atY, double atZ, float headYaw, float headPitch, double sideX, double sideY, float sweep) {
        double dx = atX - headX;
        double dy = atY - headY;
        double dz = atZ - headZ;
        double along = Math.sqrt(dx * dx + dz * dz);
        double away = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (away < 1.0E-6) {
            return new float[]{0.0f, 0.0f};
        }
        float yaw = (float)Math.toDegrees(Math.atan2(dz, dx)) - 90.0f;
        float pitch = (float)(-Math.toDegrees(Math.atan2(dy, along)));
        double a = Math.toRadians(-Aim.wrap(yaw - headYaw));
        double b = Math.toRadians(-Aim.wrap(pitch - headPitch));
        double tx = away * Math.sin(a) * Math.cos(b);
        double ty = away * Math.sin(b);
        double tz = away * Math.cos(a) * Math.cos(b);
        double ex = tx - sideX;
        double ey = ty - sideY;
        float aside = (float)Math.toDegrees(Math.atan2(ex, tz));
        float upward = (float)Math.toDegrees(Math.atan2(ey, Math.sqrt(ex * ex + tz * tz)));
        return new float[]{aside * sweep, upward * sweep};
    }

    public static float lower(double far, double lifts2) {
        if (far <= Math.abs(lifts2)) {
            return 0.0f;
        }
        return (float)Math.toDegrees(Math.asin(lifts2 / far));
    }

    public static float between(double ax, double ay, double az, double bx, double by, double bz) {
        double lengthA = Math.sqrt(ax * ax + ay * ay + az * az);
        double lengthB = Math.sqrt(bx * bx + by * by + bz * bz);
        if (lengthA < 1.0E-9 || lengthB < 1.0E-9) {
            return 0.0f;
        }
        double cosine = (ax * bx + ay * by + az * bz) / (lengthA * lengthB);
        cosine = Math.max(-1.0, Math.min(1.0, cosine));
        return (float)Math.toDegrees(Math.acos(cosine));
    }

    static float wrap(float degrees) {
        float turned = degrees % 360.0f;
        if (turned >= 180.0f) {
            turned -= 360.0f;
        }
        if (turned < -180.0f) {
            turned += 360.0f;
        }
        return turned;
    }
}

