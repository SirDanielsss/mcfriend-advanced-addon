/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.face;

public final class Blink {
    private Blink() {
    }

    public static int gap(double even, float average, int floor2) {
        if (average <= 0.0f) {
            return floor2;
        }
        double share2 = -Math.log(1.0 - even);
        double CEILING = (double)average * 20.0 * 5.0;
        long tick2 = Math.round(Math.min(share2 * (double)average * 20.0, CEILING));
        return (int)Math.max((long)floor2, Math.min(Integer.MAX_VALUE, tick2));
    }
}

