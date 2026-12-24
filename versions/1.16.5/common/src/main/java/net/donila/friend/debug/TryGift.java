/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import net.minecraft.entity.player.PlayerEntity;

public final class TryGift {
    public static final String TAG = "mcfriend.proba_podarka";
    public static double last = -1.0;
    public static int alongCounted;

    private TryGift() {
    }

    public static void say2(PlayerEntity who2, String what, double p, boolean gift2, double corner2, double gaze, double far, double nearest, double fallen, double nearby, double speed, double STANDS) {
        last = p;
        ++alongCounted;
    }
}

