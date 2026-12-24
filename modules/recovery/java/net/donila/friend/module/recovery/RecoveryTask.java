package net.donila.friend.module.recovery;

import java.util.function.Predicate;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.donila.friend.task.Task;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

public final class RecoveryTask implements Task {
    private static final int STEP_RANGE = 12;
    private static final int[] STEP_LENGTHS = {STEP_RANGE, 8, 4, 2};
    private static final int[] SIDE_STEPS = {0, 2, -2};
    private static final int[] HEIGHT_OFFSETS = {0, 1, -1, 2, -2, 3, -3};
    private int trip = -1;
    private int nextPath;

    @Override public String name() { return "Помощь после падения"; }
    @Override public int rank() { return 16; }

    @Override
    public boolean claims(BoryaEntity borya) {
        return RecoveryModule.destination(borya) != null;
    }

    @Override
    public void begin(BoryaEntity borya) {
        nextPath = 0;
        trip = -1;
    }

    @Override
    public void tick(BoryaEntity borya) {
        BlockPos pos = RecoveryModule.destination(borya);
        if (pos == null || pos.equals(borya.blockPosition())) {
            stop(borya);
            return;
        }
        if (borya.tickCount < nextPath) return;
        nextPath = borya.tickCount + 20;
        BlockPos from = borya.blockPosition();
        BlockPos footing = borya.level().hasChunkAt(pos) && planarDistance(from, pos) <= STEP_RANGE
            ? footing(borya, pos) : null;
        if (footing == null) {
            footing = waypoint(from, pos, candidate -> safe(borya, candidate));
        }
        if (footing != null && !footing.equals(borya.blockPosition())) {
            borya.sendTo(footing);
            trip = borya.trip();
        }
    }

    @Override public void end(BoryaEntity borya) { stop(borya); }
    @Override public boolean done(BoryaEntity borya) { return !claims(borya); }

    private void stop(BoryaEntity borya) {
        if (trip == borya.trip()) borya.stop();
        trip = -1;
    }

    static BlockPos waypoint(BlockPos from, BlockPos target, Predicate<BlockPos> safe) {
        double remaining = planarDistance(from, target);
        if (remaining < 1) return null;
        double dx = (target.getX() - (double) from.getX()) / remaining;
        double dz = (target.getZ() - (double) from.getZ()) / remaining;
        for (int length : STEP_LENGTHS) {
            if (length > remaining) continue;
            for (int side : SIDE_STEPS) {
                BlockPos column = BlockPos.containing(from.getX() + 0.5 + dx * length - dz * side, from.getY(),
                    from.getZ() + 0.5 + dz * length + dx * side);
                if (planarDistance(column, target) >= remaining) continue;
                for (int height : HEIGHT_OFFSETS) {
                    BlockPos candidate = column.offset(0, height, 0);
                    if (safe.test(candidate)) return candidate;
                }
            }
        }
        return null;
    }

    private static double planarDistance(BlockPos from, BlockPos to) {
        return Math.hypot(to.getX() - (double) from.getX(), to.getZ() - (double) from.getZ());
    }

    private static BlockPos footing(BoryaEntity borya, BlockPos point) {
        if (safe(borya, point)) return point;
        if (safe(borya, point.above())) return point.above();
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos next = point.relative(side);
            if (safe(borya, next)) return next;
            if (safe(borya, next.below())) return next.below();
        }
        return null;
    }

    private static boolean safe(BoryaEntity borya, BlockPos pos) {
        Level level = borya.level();
        return level.hasChunkAt(pos) && level.getWorldBorder().isWithinBounds(pos)
            && level.getFluidState(pos).isEmpty() && level.getFluidState(pos.below()).isEmpty()
            && !Terrain.painStands(level, pos) && Terrain.standable(level, pos, borya.getBbHeight());
    }
}
