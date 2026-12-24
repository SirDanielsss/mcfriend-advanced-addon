package net.donila.friend.shim;

import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.util.math.Vec3d;

/** 1.16.5: net.minecraft.entity.ai.FuzzyTargeting (1.19.4+) нет — аналог TargetFinder.findGroundTarget. */
public final class FuzzyTargeting {
    private FuzzyTargeting() {}

    public static Vec3d find(PathAwareEntity entity, int horizontalRange, int verticalRange) {
        return TargetFinder.findGroundTarget(entity, horizontalRange, verticalRange);
    }
}