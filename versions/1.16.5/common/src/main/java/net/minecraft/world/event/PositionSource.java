package net.minecraft.world.event;

import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** 1.16.5 compatibility shim for the 1.17+ position source API. */
public interface PositionSource {
    Vec3d getPos(World world);
}
