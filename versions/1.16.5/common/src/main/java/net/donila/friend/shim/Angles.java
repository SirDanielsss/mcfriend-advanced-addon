package net.donila.friend.shim;

import net.minecraft.util.math.MathHelper;

/** 1.16.5: MathHelper.clampAngle(angle, center, range) отсутствует (добавлен позже). */
public final class Angles {
    private Angles() {}

    /** Прижимает angle к центру center в пределах range (с учётом.wrap градусов). */
    public static float clampAngle(float angle, float center, float range) {
        float delta = MathHelper.wrapDegrees(angle - center);
        delta = MathHelper.clamp(delta, -range, range);
        return center + delta;
    }
}