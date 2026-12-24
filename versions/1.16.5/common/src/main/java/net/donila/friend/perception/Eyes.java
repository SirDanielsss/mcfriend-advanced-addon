/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.perception;
import net.donila.friend.platform.Platform;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.entity.FriendEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

public final class Eyes {
    private static final int RADIUS = 6;
    private static final double FIELD_OF_VIEW = 0.5;
    private static final int MIN_LIGHT = 5;

    private Eyes() {
    }

    public static boolean isOre(BlockState state) {
        return state.isIn(Platform.get().registry().conventionalOres());
    }

    public static Vec3d gaze(FriendEntity friend) {
        return Vec3d.fromPolar(friend.getPitch(0.0f), friend.getHeadYaw());
    }

    public static List<Sighting> look(FriendEntity friend) {
        ArrayList<Sighting> seen = new ArrayList<Sighting>();
        for (Sighting sighting : Eyes.inspect(friend)) {
            if (sighting.verdict() != Verdict.SEEN) continue;
            seen.add(sighting);
        }
        return seen;
    }

    public static List<Sighting> inspect(FriendEntity friend) {
        World level = friend.getEntityWorld();
        BlockPos center = friend.getBlockPos();
        Vec3d eye = new Vec3d(friend.getX(), friend.getEyeY(), friend.getZ());
        Vec3d look = Eyes.gaze(friend);
        ArrayList<Sighting> result = new ArrayList<Sighting>();
        for (BlockPos pos : BlockPos.iterate((BlockPos)center.add(-6, -6, -6), (BlockPos)center.add(6, 6, 6))) {
            BlockState state = level.getBlockState(pos);
            if (!Eyes.isOre(state)) continue;
            BlockPos here = pos.toImmutable();
            Block block = state.getBlock();
            Vec3d target = Vec3d.ofCenter((Vec3i)here);
            double distance = eye.distanceTo(target);
            BlockPos air = Eyes.exposedFace(level, here);
            if (air == null) {
                result.add(new Sighting(here, block, Verdict.BURIED, distance));
                continue;
            }
            Vec3d toTarget = target.subtract(eye).normalize();
            if (look.dotProduct(toTarget) < 0.5) {
                result.add(new Sighting(here, block, Verdict.OUT_OF_VIEW, distance));
                continue;
            }
            BlockHitResult hit = level.raycast(new RaycastContext(eye, target, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, (Entity)friend));
            if (hit.getType() != HitResult.Type.BLOCK || !hit.getBlockPos().equals(here)) {
                result.add(new Sighting(here, block, Verdict.BLOCKED, distance));
                continue;
            }
            if (level.getLightLevel(air) < 5) {
                result.add(new Sighting(here, block, Verdict.TOO_DARK, distance));
                continue;
            }
            result.add(new Sighting(here, block, Verdict.SEEN, distance));
        }
        return result;
    }

    private static BlockPos exposedFace(World level, BlockPos pos) {
        for (Direction dir : Direction.values()) {
            BlockPos side = pos.offset(dir);
            if (!level.getBlockState(side).isAir()) continue;
            return side.toImmutable();
        }
        return null;
    }

    public record Sighting(BlockPos pos, Block block, Verdict verdict, double distance) {
    }

    public static enum Verdict {
        SEEN,
        BURIED,
        OUT_OF_VIEW,
        BLOCKED,
        TOO_DARK;

    }
}

