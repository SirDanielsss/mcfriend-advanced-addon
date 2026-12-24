package net.donila.friend.perception;

import net.donila.friend.platform.Platform;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.entity.FriendEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;

public final class Eyes {
    private static final int RADIUS = 6;
    private static final double FIELD_OF_VIEW = 0.5;
    private static final int MIN_LIGHT = 5;

    private Eyes() {
    }

    public static boolean isOre(BlockState state) {
        return state.is(Platform.get().registry().conventionalOres());
    }

    public static Vec3 gaze(FriendEntity friend) {
        // В 1.20.1 Entity.calculateViewVector protected, поэтому считаем в точности то же самое руками.
        // getViewVector() не подходит: внутри он берёт getYRot() (поворот тела), а нужен getYHeadRot().
        return new Vec3(0.0, 0.0, 1.0)
            .xRot(-friend.getXRot() * ((float)Math.PI / 180.0F))
            .yRot(-friend.getYHeadRot() * ((float)Math.PI / 180.0F));
    }

    public static List<Eyes.Sighting> look(FriendEntity friend) {
        List<Eyes.Sighting> seen = new ArrayList<>();

        for (Eyes.Sighting sighting : inspect(friend)) {
            if (sighting.verdict() == Eyes.Verdict.SEEN) {
                seen.add(sighting);
            }
        }

        return seen;
    }

    public static List<Eyes.Sighting> inspect(FriendEntity friend) {
        Level level = friend.level();
        BlockPos center = friend.blockPosition();
        Vec3 eye = friend.getEyePosition();
        Vec3 look = gaze(friend);
        List<Eyes.Sighting> result = new ArrayList<>();

        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-6, -6, -6), center.offset(6, 6, 6))) {
            BlockState state = level.getBlockState(pos);
            if (isOre(state)) {
                BlockPos here = pos.immutable();
                Block block = state.getBlock();
                Vec3 target = Vec3.atCenterOf(here);
                double distance = eye.distanceTo(target);
                BlockPos air = exposedFace(level, here);
                if (air == null) {
                    result.add(new Eyes.Sighting(here, block, Eyes.Verdict.BURIED, distance));
                } else {
                    Vec3 toTarget = target.subtract(eye).normalize();
                    if (look.dot(toTarget) < 0.5) {
                        result.add(new Eyes.Sighting(here, block, Eyes.Verdict.OUT_OF_VIEW, distance));
                    } else {
                        BlockHitResult hit = level.clip(new ClipContext(eye, target, net.minecraft.world.level.ClipContext.Block.COLLIDER, Fluid.NONE, friend));
                        if (hit.getType() != Type.BLOCK || !hit.getBlockPos().equals(here)) {
                            result.add(new Eyes.Sighting(here, block, Eyes.Verdict.BLOCKED, distance));
                        } else if (level.getMaxLocalRawBrightness(air) < 5) {
                            result.add(new Eyes.Sighting(here, block, Eyes.Verdict.TOO_DARK, distance));
                        } else {
                            result.add(new Eyes.Sighting(here, block, Eyes.Verdict.SEEN, distance));
                        }
                    }
                }
            }
        }

        return result;
    }

    private static BlockPos exposedFace(Level level, BlockPos pos) {
        for (Direction dir : Direction.values()) {
            BlockPos side = pos.relative(dir);
            if (level.getBlockState(side).isAir()) {
                return side.immutable();
            }
        }

        return null;
    }

    public record Sighting(BlockPos pos, Block block, Eyes.Verdict verdict, double distance) {
    }

    public enum Verdict {
        SEEN,
        BURIED,
        OUT_OF_VIEW,
        BLOCKED,
        TOO_DARK;
    }
}
