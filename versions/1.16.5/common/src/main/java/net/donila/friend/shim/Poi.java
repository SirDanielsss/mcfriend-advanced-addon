package net.donila.friend.shim;

import java.util.Comparator;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.poi.PointOfInterest;
import net.minecraft.world.poi.PointOfInterestStorage;
import net.minecraft.world.poi.PointOfInterestType;

/**
 * 1.16.5 POI helpers. 1.21 getNearestPosition/getSortedTypesAndPositions take a position
 * predicate; 1.16.5 getInSquare does not, so filtering by position is done here. The
 * caller's selection logic (nearest free bed, etc.) is preserved.
 */
public final class Poi {
    private Poi() {
    }

    public static Stream<BlockPos> positions(ServerWorld world3, Predicate<PointOfInterestType> type,
                                             Predicate<BlockPos> where, BlockPos offFrom, int radius,
                                             PointOfInterestStorage.OccupationStatus status) {
        return world3.getPointOfInterestStorage().getInSquare(type, offFrom, radius, status)
                .map(PointOfInterest::getPos)
                .filter(where);
    }

    public static BlockPos nearest(ServerWorld world3, Predicate<PointOfInterestType> type,
                                   Predicate<BlockPos> where, BlockPos offFrom, int radius,
                                   PointOfInterestStorage.OccupationStatus status) {
        return positions(world3, type, where, offFrom, radius, status)
                .min(Comparator.comparingDouble(p -> p.getSquaredDistance(offFrom)))
                .orElse(null);
    }
}