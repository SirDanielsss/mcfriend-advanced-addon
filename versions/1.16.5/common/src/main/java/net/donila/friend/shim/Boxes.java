package net.donila.friend.shim;
import net.donila.friend.shim.Boxes;

import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** 1.16.5 helpers for 1.21 Box API shapes. */
public final class Boxes {
    private Boxes() {
    }

    /** 1.21 Boxes.squaredDistanceTo(Box, Vec3d): squared distance from point to box (0 inside). */
    public static double squaredDistanceTo(Box box, Vec3d v) {
        double dx = Math.max(Math.max(box.minX - v.x, 0.0), v.x - box.maxX);
        double dy = Math.max(Math.max(box.minY - v.y, 0.0), v.y - box.maxY);
        double dz = Math.max(Math.max(box.minZ - v.z, 0.0), v.z - box.maxZ);
        return dx * dx + dy * dy + dz * dz;
    }
}