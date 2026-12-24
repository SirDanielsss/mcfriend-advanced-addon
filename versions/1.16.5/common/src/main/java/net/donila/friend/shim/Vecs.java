package net.donila.friend.shim;
import net.donila.friend.shim.Vecs;

import net.minecraft.util.math.Vec3d;

/** 1.16.5: Vecs.lerp(Vec3d, Vec3d, double) отсутствует. */
public final class Vecs {
    private Vecs() {}

    public static Vec3d lerp(Vec3d from, Vec3d to, double delta) {
        return from.add(to.subtract(from).multiply(delta));
    }
}