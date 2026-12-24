package net.donila.friend.move;

import net.donila.friend.module.SecurityCraftProtection;
import net.donila.friend.module.CreateTerrain;
import net.donila.friend.module.SableTerrain;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.core.Direction.Plane;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BasePressurePlateBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class Terrain {
    private static final double FULL = 0.99;
    private static final double SHALLOW = 0.4;
    private static final double SIDEWAYS = 0.05;
    public static final int FALLING_STACK = 32;
    public static final double SLIPPERY = 0.61;
    private static final int CLIMB_COLUMN = 64;
    private static final int RANK_PLATE = 0;
    private static final int RANK_LEVER = 1;
    private static final int RANK_BUTTON = 2;
    private static final int RANK_NONE = 3;

    private Terrain() {
    }

    /** Block state including Sable / Create Aeronautics ship blocks at their current world position. */
    public static BlockState state(BlockGetter level, BlockPos pos) {
        return SableTerrain.state(level, pos);
    }

    public static FluidState fluid(BlockGetter level, BlockPos pos) {
        return SableTerrain.fluid(level, pos);
    }

    /** Is this cell occupied by a Sable ship block (which Borya must never dig or place into)? */
    public static boolean sable(BlockGetter level, BlockPos pos) {
        return SableTerrain.ship(level, pos);
    }

    /** Collision shape including Sable ship blocks with their own local shape. */
    public static VoxelShape shape(BlockGetter level, BlockPos pos, BlockState state) {
        VoxelShape ship = SableTerrain.shipShape(level, pos);
        return ship != null ? ship : state.getCollisionShape(level, pos);
    }

    public static boolean passable(BlockGetter level, BlockPos pos) {
        return passable(level, pos, state(level, pos));
    }

    public static boolean passable(BlockGetter level, BlockPos pos, BlockState state) {
        if (SecurityCraftProtection.trap(state.getBlock())) return false;
        if (CreateTerrain.dangerous(level, pos, state)) return false;
        if (state.isAir()) {
            return true;
        } else if (state.is(BlockTags.CLIMBABLE)) {
            return true;
        } else if (burning(level, pos) || hurts(state)) {
            return false;
        } else if (litCampfire(state)) {
            return false;
        } else if (state.is(Blocks.STONE_PRESSURE_PLATE) && tntBelow(level, pos)) {
            return false;
        } else if (!wet(level, pos) && !state.getFluidState().isEmpty()) {
            return false;
        } else if (openableDoor(state)) {
            return true;
        } else {
            return openableGate(state) ? true : top(level, pos, state) < 0.99;
        }
    }

    public static boolean fits(BlockGetter level, BlockPos feet, double height) {
        return fits(level, feet, height, state(level, feet));
    }

    public static boolean fits(BlockGetter level, BlockPos feet, double height, BlockState state) {
        return litCampfire(state) ? false : enters(level, feet, footHeight(level, feet, state) + height, state);
    }

    public static boolean litCampfire(BlockState state) {
        return state.getBlock() instanceof CampfireBlock && (Boolean)state.getValue(CampfireBlock.LIT);
    }

    public static boolean enters(BlockGetter level, BlockPos feet, double head) {
        return enters(level, feet, head, state(level, feet));
    }

    public static boolean enters(BlockGetter level, BlockPos feet, double head, BlockState feetState) {
        if (!passable(level, feet, feetState)) {
            return false;
        }

        int headEnd = (int) Math.ceil(head);
        for (int y = feet.getY() + 1; y < headEnd; y++) {
            BlockPos cell = new BlockPos(feet.getX(), y, feet.getZ());
            BlockState state = state(level, cell);
            if (hurts(state) || burning(level, cell) || CreateTerrain.dangerous(level, cell, state)) {
                return false;
            }

            if (!wet(level, cell) && !state.getFluidState().isEmpty()) {
                return false;
            }

            if (!openableDoor(state) && !state.is(BlockTags.CLIMBABLE) && bottom(level, cell, state) < head - y) {
                return false;
            }
        }

        return true;
    }

    public static double footHeight(BlockGetter level, BlockPos feet) {
        return footHeight(level, feet, state(level, feet));
    }

    public static double footHeight(BlockGetter level, BlockPos feet, BlockState state) {
        double inside = top(level, feet, state);
        if (inside > 0.0 && inside < 0.99) {
            return feet.getY() + inside;
        }

        double under = top(level, feet.below());
        return under > 1.0 ? feet.getY() + (under - 1.0) : feet.getY();
    }

    public static boolean supported(BlockGetter level, BlockPos feet) {
        return supported(level, feet, state(level, feet));
    }

    public static boolean unknown(BlockState state) {
        return state.is(Blocks.BARRIER);
    }

    public static boolean supported(BlockGetter level, BlockPos feet, BlockState state) {
        return holds(level, feet, state) && top(level, feet, state) < 0.99
            ? !drowned(level, feet, state)
            : holds(level, feet.below()) && top(level, feet.below()) >= 0.99;
    }

    private static boolean drowned(BlockGetter level, BlockPos feet, BlockState state) {
        BlockPos above = feet.above();
        FluidState water = fluid(level, above);
        return !water.is(FluidTags.WATER) ? false : 1.0 + water.getHeight(level, above) - top(level, feet, state) > 0.4;
    }

    private static boolean holds(BlockGetter level, BlockPos pos) {
        return holds(level, pos, state(level, pos));
    }

    private static boolean holds(BlockGetter level, BlockPos pos, BlockState state) {
        if (unknown(state) || CreateTerrain.dangerous(level, pos, state)) {
            return false;
        } else if (state.isAir() || hurts(state) || burns(state)) {
            return false;
        } else if (!wet(level, pos) && !state.getFluidState().isEmpty()) {
            return false;
        } else {
            return state.is(BlockTags.CLIMBABLE) ? false : top(level, pos, state) > 0.0;
        }
    }

    public static boolean clearBand(BlockGetter level, BlockPos column, double low, double high) {
        for (int y = (int)Math.floor(low); y <= (int)Math.floor(high); y++) {
            if (intrudes(level, new BlockPos(column.getX(), y, column.getZ()), low, high)) {
                return false;
            }
        }

        return true;
    }

    public static boolean intrudes(BlockGetter level, BlockPos cell, double low, double high) {
        BlockState state = state(level, cell);
        if (SecurityCraftProtection.trap(state.getBlock())) return true;
        if (CreateTerrain.dangerous(level, cell, state)) return true;
        if (state.isAir()) {
            return false;
        } else if (hurts(state) || burning(level, cell)) {
            return true;
        } else if (!wet(level, cell) && !state.getFluidState().isEmpty()) {
            return true;
        } else {
            return state.is(BlockTags.CLIMBABLE) ? false : cell.getY() + bottom(level, cell, state) < high && cell.getY() + top(level, cell, state) > low;
        }
    }

    public static BlockPos footing(BlockGetter level, BlockPos pos, double height) {
        if (SableTerrain.ship(level, pos) && !standable(level, pos, height)) {
            for (int up = 1; up <= 4; up++) {
                BlockPos above = pos.above(up);
                if (standable(level, above, height)) {
                    return above;
                }
            }
        }

        for (int drop = 0; drop <= 2; drop++) {
            BlockPos cell = pos.below(drop);
            if (standable(level, cell, height)) {
                return cell;
            }
        }

        return pos;
    }

    public static boolean standable(BlockGetter level, BlockPos feet, double height) {
        return standable(level, feet, height, state(level, feet));
    }

    public static boolean standable(BlockGetter level, BlockPos feet, double height, BlockState state) {
        if (climbable(state) && !hanging(level, feet)) {
            return fits(level, feet, height, state);
        } else if (wet(state)) {
            if (painUnder(level, feet.below())) {
                return false;
            }
            return !wet(level, feet.above())
                ? fits(level, feet, height, state)
                : Moves.WATER_REPAIRS && underTrickle(level, feet, state) && fits(level, feet, height, state);
        } else {
            return fits(level, feet, height, state) && supported(level, feet, state);
        }
    }

    public static boolean underTrickle(BlockGetter level, BlockPos feet, BlockState state) {
        FluidState there = state.getFluidState();
        if (there.is(FluidTags.WATER) && !there.isSource()) {
            FluidState above = fluid(level, feet.above());
            if (above.is(FluidTags.WATER) && !above.isSource()) {
                BlockPos lower = feet.below();
                BlockState floor2 = state(level, lower);
                return !wet(floor2) && holds(level, lower, floor2) && top(level, lower, floor2) >= 0.99;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public static boolean wet(BlockGetter level, BlockPos pos) {
        return fluid(level, pos).is(FluidTags.WATER);
    }

    public static boolean wet(BlockState state) {
        return state.getFluidState().is(FluidTags.WATER);
    }

    public static boolean flowing(BlockGetter level, BlockPos pos) {
        Vec3 flow = sweep(level, pos);
        return flow.x * flow.x + flow.z * flow.z > 0.0025000000000000005;
    }

    public static Vec3 sweep(BlockGetter level, BlockPos pos) {
        FluidState fluid = fluid(level, pos);
        if (fluid.is(FluidTags.WATER) && !fluid.isSource()) {
            Vec3 flow = fluid.getFlow(level, pos);
            return new Vec3(flow.x, 0.0, flow.z);
        } else {
            return Vec3.ZERO;
        }
    }

    public static boolean burning(BlockGetter level, BlockPos pos) {
        return fluid(level, pos).is(FluidTags.LAVA);
    }

    public static boolean surface(BlockGetter level, BlockPos pos) {
        return wet(level, pos) && !wet(level, pos.above());
    }

    public static boolean pocket(BlockGetter level, BlockPos feet) {
        if (!(state(level, feet).getBlock() instanceof DoorBlock)) {
            return false;
        }

        if (wet(level, feet.above(2))) {
            return true;
        }

        int around = 0;

        for (Direction side : Plane.HORIZONTAL) {
            if (wet(level, feet.relative(side))) {
                around++;
            }
        }

        return around >= 3;
    }

    public static boolean natural(BlockState state) {
        return state.is(BlockTags.DIRT)
            || state.is(BlockTags.SAND)
            || state.is(BlockTags.BASE_STONE_OVERWORLD)
            || state.is(BlockTags.BASE_STONE_NETHER)
            || state.is(BlockTags.LEAVES)
            || state.is(BlockTags.SNOW)
            || state.is(Blocks.GRAVEL)
            || state.is(Blocks.CLAY);
    }

    public static boolean leaky(BlockGetter level, BlockPos pos, BlockState state) {
        if (state.is(Blocks.ICE) || state.getBlock() instanceof InfestedBlock) {
            return true;
        }

        if (sides(level, pos)) {
            return true;
        }

        BlockPos up = pos.above();

        for (int i = 0; i < 32 && state(level, up).getBlock() instanceof FallingBlock; i++) {
            if (sides(level, up)) {
                return true;
            }

            up = up.above();
        }

        if (!(state(level, up).getBlock() instanceof DoorBlock)) {
            return leaks(level, up, true);
        }

        BlockPos top = up.above();
        return sides(level, up) || sides(level, top) || leaks(level, top.above(), true);
    }

    private static boolean sides(BlockGetter level, BlockPos pos) {
        return leaks(level, pos.east(), false) || leaks(level, pos.west(), false) || leaks(level, pos.south(), false) || leaks(level, pos.north(), false);
    }

    private static boolean leaks(BlockGetter level, BlockPos pos, boolean above) {
        BlockState state = state(level, pos);
        if (!above && state.getBlock() instanceof FallingBlock && FallingBlock.isFree(state(level, pos.below()))) {
            return true;
        } else {
            FluidState fluid = state.getFluidState();
            if (fluid.isEmpty()) {
                return false;
            } else {
                return !above && !fluid.isSource() ? fluid(level, pos.below()).isEmpty() : true;
            }
        }
    }

    public static boolean climbable(BlockGetter level, BlockPos pos) {
        return climbable(state(level, pos));
    }

    public static boolean slippery(BlockGetter level, BlockPos feet) {
        return state(level, feet.below()).getBlock().getFriction() > 0.61;
    }

    public static boolean climbable(BlockState state) {
        return state.is(BlockTags.CLIMBABLE);
    }

    public static boolean climbTop(BlockGetter level, BlockPos pos) {
        return climbSafe(level, pos) && !climbable(level, pos.above());
    }

    public static boolean climbFoot(BlockGetter level, BlockPos pos) {
        return climbSafe(level, pos) && !climbable(level, pos.below());
    }

    public static boolean climbSafe(BlockGetter level, BlockPos pos) {
        return climbable(level, pos) && !hanging(level, pos);
    }

    public static boolean hanging(BlockGetter level, BlockPos pos) {
        BlockPos foot = pos;

        for (int i = 0; i < 64 && climbable(level, foot.below()); i++) {
            foot = foot.below();
        }

        for (int depth = 0; depth <= 3; depth++) {
            BlockPos feet = foot.below(depth);
            BlockState state = state(level, feet);
            if (wet(state) || supported(level, feet, state)) {
                return false;
            }
        }

        return true;
    }

    public static BlockPos support(BlockGetter level, BlockPos feet) {
        return holds(level, feet) ? feet : feet.below();
    }

    public static double edgeHeight(BlockGetter level, BlockPos pos, Direction from) {
        BlockState state = state(level, pos);
        if (state.isAir()) {
            return 0.0;
        }

        VoxelShape shape = shape(level, pos, state);
        if (shape.isEmpty()) {
            return 0.0;
        }

        double highest = 0.0;
        boolean reaches = false;

        for (AABB box : shape.toAabbs()) {
            if (touches(box, from)) {
                reaches = true;
                highest = Math.max(highest, box.maxY);
            }
        }

        return reaches ? highest : shape.max(Axis.Y);
    }

    public static double supportReach(BlockGetter level, BlockPos pos, double ux, double uz, double top) {
        BlockState state = state(level, pos);
        if (state.isAir()) {
            return 0.0;
        }

        VoxelShape shape = shape(level, pos, state);
        if (shape.isEmpty()) {
            return 0.0;
        }

        double furthest = 0.0;

        for (AABB box : shape.toAabbs()) {
            if (!(box.maxY < top - 1.0E-4)) {
                double x = (ux > 0.0 ? box.maxX : box.minX) - 0.5;
                double z = (uz > 0.0 ? box.maxZ : box.minZ) - 0.5;
                furthest = Math.max(furthest, x * ux + z * uz);
            }
        }

        return furthest;
    }

    public static double footingReach(BlockGetter level, BlockPos feet, double ux, double uz) {
        BlockPos stands = support(level, feet);
        double top = footHeight(level, feet) - stands.getY();
        return supportReach(level, stands, ux, uz, top);
    }

    public static double supportReach(BlockGetter level, BlockPos pos, double ux, double uz) {
        BlockState state = state(level, pos);
        if (state.isAir()) {
            return 0.0;
        }

        VoxelShape shape = shape(level, pos, state);
        return shape.isEmpty() ? 0.0 : supportReach(level, pos, ux, uz, shape.max(Axis.Y));
    }

    private static boolean touches(AABB box, Direction side) {
        double edge = 1.0E-4;

        return switch (side) {
            case NORTH -> box.minZ <= edge;
            case SOUTH -> box.maxZ >= 1.0 - edge;
            case WEST -> box.minX <= edge;
            case EAST -> box.maxX >= 1.0 - edge;
            default -> true;
        };
    }

    static double top(BlockGetter level, BlockPos pos) {
        return top(level, pos, state(level, pos));
    }

    private static double top(BlockGetter level, BlockPos pos, BlockState state) {
        if (state.isAir()) {
            return 0.0;
        }

        VoxelShape shape = shape(level, pos, state);
        if (CreateTerrain.partial(state)) {
            double highest = 0.0;
            for (AABB part : shape.toAabbs()) {
                if (CreateTerrain.coversCenter(part)) highest = Math.max(highest, part.maxY);
            }
            return highest;
        }
        return shape.isEmpty() ? 0.0 : shape.max(Axis.Y);
    }

    private static double bottom(BlockGetter level, BlockPos pos, BlockState state) {
        if (state.isAir()) {
            return Double.MAX_VALUE;
        }

        VoxelShape shape = shape(level, pos, state);
        if (CreateTerrain.partial(state)) {
            double lowest = Double.MAX_VALUE;
            for (AABB part : shape.toAabbs()) {
                if (CreateTerrain.coversCenter(part)) lowest = Math.min(lowest, part.minY);
            }
            return lowest;
        }
        return shape.isEmpty() ? Double.MAX_VALUE : shape.min(Axis.Y);
    }

    public static boolean openableDoor(BlockState state) {
        if (SecurityCraftProtection.protectedObject(state.getBlock())) return false;
        return state.getBlock() instanceof DoorBlock && DoorBlock.isWoodenDoor(state);
    }

    public static boolean door(BlockGetter level, BlockPos pos) {
        return state(level, pos).getBlock() instanceof DoorBlock;
    }

    public static boolean openableGate(BlockState state) {
        if (SecurityCraftProtection.protectedObject(state.getBlock())) return false;
        return state.getBlock() instanceof FenceGateBlock;
    }

    public static boolean shutGate(BlockGetter level, BlockPos pos) {
        BlockState state = state(level, pos);
        return openableGate(state) && !(Boolean)state.getValue(FenceGateBlock.OPEN);
    }

    public static BlockPos mechPos(BlockGetter level, BlockPos door, BlockPos from) {
        if (!door(level, door)) {
            return null;
        }

        BlockPos found = null;
        int best = 3;

        for (int dy = 0; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx != 0 || dz != 0) {
                        BlockPos cell = door.offset(dx, dy, dz);
                        if (onSide(cell, from)) {
                            int rank = rank(state(level, cell));
                            if ((rank != 0 || cell.equals(from)) && rank < best) {
                                best = rank;
                                found = cell;
                            }
                        }
                    }
                }
            }
        }

        return found;
    }

    private static int rank(BlockState state) {
        if (state.getBlock() instanceof BasePressurePlateBlock) {
            return 0;
        } else if (state.getBlock() instanceof LeverBlock) {
            return 1;
        } else {
            return state.getBlock() instanceof ButtonBlock ? 2 : 3;
        }
    }

    public static boolean tntBelow(BlockGetter level, BlockPos plate) {
        for (int dy = 1; dy <= 3; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (state(level, plate.offset(dx, -dy, dz)).is(Blocks.TNT)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public static boolean plate(BlockState state) {
        return state.getBlock() instanceof BasePressurePlateBlock;
    }

    private static boolean onSide(BlockPos mech, BlockPos from) {
        int dy = mech.getY() - from.getY();
        return Math.abs(mech.getX() - from.getX()) <= 1 && Math.abs(mech.getZ() - from.getZ()) <= 1 && dy >= 0 && dy <= 1;
    }

    public static boolean mechNear(BlockGetter level, BlockPos door) {
        if (!door(level, door)) {
            return false;
        }

        for (int dy = 0; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if ((dx != 0 || dz != 0) && mechanism(state(level, door.offset(dx, dy, dz)))) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public static boolean mechanism(BlockState state) {
        return state.getBlock() instanceof BasePressurePlateBlock || state.getBlock() instanceof ButtonBlock || state.getBlock() instanceof LeverBlock;
    }

    public static BlockPos doorTwin(BlockGetter level, BlockPos pos) {
        BlockState state = state(level, pos);
        if (!(state.getBlock() instanceof DoorBlock)) {
            return null;
        } else {
            return state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER ? pos.above() : pos.below();
        }
    }

    public static boolean shut(BlockState state) {
        return state.getBlock() instanceof DoorBlock && !(Boolean)state.getValue(DoorBlock.OPEN);
    }

    public static boolean doorBars(BlockGetter level, BlockPos cell, Direction side, boolean entering, double width) {
        BlockState state = state(level, cell);
        if (!(state.getBlock() instanceof DoorBlock)) {
            return false;
        } else {
            VoxelShape shape = shape(level, cell, state);
            if (shape.isEmpty()) {
                return false;
            } else {
                double half = width / 2.0;
                Axis aside = side.getClockWise().getAxis();
                if (!(shape.max(aside) <= 0.5 - half) && !(shape.min(aside) >= 0.5 + half)) {
                    Axis along = side.getAxis();
                    boolean forward = side.getAxisDirection() == AxisDirection.POSITIVE;
                    boolean low = entering == forward;
                    double from = low ? 0.0 : 0.5 - half;
                    double to = low ? 0.5 + half : 1.0;
                    return shape.max(along) > from && shape.min(along) < to;
                } else {
                    return false;
                }
            }
        }
    }

    public static boolean narrow(BlockGetter level, BlockPos pos) {
        BlockState state = state(level, pos);
        if (state.isAir()) {
            return false;
        }

        VoxelShape shape = shape(level, pos, state);
        if (shape.isEmpty()) {
            return false;
        }

        double wide = shape.max(Axis.X) - shape.min(Axis.X);
        double deep = shape.max(Axis.Z) - shape.min(Axis.Z);
        return Math.min(wide, deep) < 0.5;
    }

    public static boolean uneven(BlockGetter level, BlockPos pos) {
        BlockState state = state(level, pos);
        if (state.isAir()) {
            return false;
        }

        VoxelShape shape = shape(level, pos, state);
        if (shape.isEmpty()) {
            return false;
        }

        double high = shape.max(Axis.Y);

        for (AABB part : shape.toAabbs()) {
            if (part.maxY < high - 1.0E-6) {
                return true;
            }
        }

        return false;
    }

    private static boolean hurts(BlockState state) {
        if (SecurityCraftProtection.trap(state.getBlock())) return true;
        return state.is(Blocks.COBWEB)
            || state.is(Blocks.BIG_DRIPLEAF)
            || state.is(Blocks.SWEET_BERRY_BUSH)
            || state.is(Blocks.POWDER_SNOW)
            || state.is(Blocks.FIRE)
            || state.is(Blocks.SOUL_FIRE)
            || state.is(Blocks.CACTUS)
            || state.is(Blocks.WITHER_ROSE)
            || litCampfire(state)
            || state.is(Blocks.END_PORTAL)
            || state.is(Blocks.NETHER_PORTAL)
            || state.is(Blocks.BUBBLE_COLUMN)
            || state.is(Blocks.POINTED_DRIPSTONE);
    }

    public static boolean wounded(BlockGetter level, BlockPos cell) {
        BlockState state = state(level, cell);
        if (SecurityCraftProtection.trap(state.getBlock())) return true;
        return CreateTerrain.dangerous(level, cell, state) || !state.isAir() && (hurts(state) || burning(level, cell));
    }

    public static boolean painIn(BlockGetter level, BlockPos cell) {
        if (burning(level, cell)) {
            return true;
        } else {
            BlockState state = state(level, cell);
            return CreateTerrain.dangerous(level, cell, state) || state.is(Blocks.FIRE)
                || state.is(Blocks.SOUL_FIRE)
                || state.is(Blocks.CACTUS)
                || state.is(Blocks.SWEET_BERRY_BUSH)
                || state.is(Blocks.WITHER_ROSE)
                || state.is(Blocks.POWDER_SNOW)
                || state.is(Blocks.POINTED_DRIPSTONE)
                || litCampfire(state);
        }
    }

    public static boolean painUnder(BlockGetter level, BlockPos under) {
        if (burning(level, under)) {
            return true;
        } else {
            BlockState state = state(level, under);
            return CreateTerrain.dangerous(level, under, state) || state.is(Blocks.MAGMA_BLOCK)
                || state.is(Blocks.CACTUS)
                || state.is(Blocks.POINTED_DRIPSTONE)
                || litCampfire(state);
        }
    }

    public static boolean painStands(BlockGetter level, BlockPos feet) {
        return painIn(level, feet) || painIn(level, feet.above()) || painUnder(level, feet.below());
    }

    public static boolean byThorns(BlockGetter level, BlockPos feet) {
        if (painStands(level, feet)) {
            return true;
        }

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx != 0 || dz != 0) {
                    BlockPos near = feet.offset(dx, 0, dz);
                    if (painIn(level, near) || painIn(level, near.above())) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private static boolean burns(BlockState state) {
        return state.is(Blocks.MAGMA_BLOCK)
            || state.is(Blocks.CAMPFIRE)
            || state.is(Blocks.SOUL_CAMPFIRE)
            || state.is(Blocks.CACTUS)
            || state.is(Blocks.HONEY_BLOCK);
    }
}
