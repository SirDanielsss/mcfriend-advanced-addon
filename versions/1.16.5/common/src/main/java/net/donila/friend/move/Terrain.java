/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.move;

import net.donila.friend.module.SecurityCraftProtection;
import net.donila.friend.move.Moves;
import net.minecraft.block.AbstractPressurePlateBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.AbstractButtonBlock;
import net.minecraft.block.CampfireBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.InfestedBlock;
import net.minecraft.block.LeverBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.fluid.FluidState;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.FluidTags;
import net.minecraft.state.property.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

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

    public static boolean passable(BlockView level, BlockPos pos) {
        return Terrain.passable(level, pos, level.getBlockState(pos));
    }

    public static boolean passable(BlockView level, BlockPos pos, BlockState state) {
        if (SecurityCraftProtection.trap(state.getBlock())) return false;
        if (state.isAir()) {
            return true;
        }
        if (state.getBlock().isIn(BlockTags.CLIMBABLE)) {
            return true;
        }
        if (Terrain.burning(level, pos) || Terrain.hurts(state)) {
            return false;
        }
        if (Terrain.litCampfire(state)) {
            return false;
        }
        if (state.isOf(Blocks.STONE_PRESSURE_PLATE) && Terrain.tntBelow(level, pos)) {
            return false;
        }
        if (!Terrain.wet(level, pos) && !state.getFluidState().isEmpty()) {
            return false;
        }
        if (Terrain.openableDoor(state)) {
            return true;
        }
        if (Terrain.openableGate(state)) {
            return true;
        }
        return Terrain.top(level, pos, state) < 0.99;
    }

    public static boolean fits(BlockView level, BlockPos feet, double height) {
        return Terrain.fits(level, feet, height, level.getBlockState(feet));
    }

    public static boolean fits(BlockView level, BlockPos feet, double height, BlockState state) {
        if (Terrain.litCampfire(state)) {
            return false;
        }
        return Terrain.enters(level, feet, Terrain.footHeight(level, feet, state) + height, state);
    }

    public static boolean litCampfire(BlockState state) {
        return state.getBlock() instanceof CampfireBlock && (Boolean)state.get((Property)CampfireBlock.LIT) != false;
    }

    public static boolean enters(BlockView level, BlockPos feet, double head) {
        return Terrain.enters(level, feet, head, level.getBlockState(feet));
    }

    public static boolean enters(BlockView level, BlockPos feet, double head, BlockState feetState) {
        if (!Terrain.passable(level, feet, feetState)) {
            return false;
        }
        int y = feet.getY() + 1;
        while ((double)y < head) {
            BlockPos cell = new BlockPos(feet.getX(), y, feet.getZ());
            BlockState state = level.getBlockState(cell);
            if (Terrain.hurts(state) || Terrain.burning(level, cell)) {
                return false;
            }
            if (!Terrain.wet(level, cell) && !state.getFluidState().isEmpty()) {
                return false;
            }
            if (!Terrain.openableDoor(state) && !state.getBlock().isIn(BlockTags.CLIMBABLE) && Terrain.bottom(level, cell, state) < head - (double)y) {
                return false;
            }
            ++y;
        }
        return true;
    }

    public static double footHeight(BlockView level, BlockPos feet) {
        return Terrain.footHeight(level, feet, level.getBlockState(feet));
    }

    public static double footHeight(BlockView level, BlockPos feet, BlockState state) {
        double inside = Terrain.top(level, feet, state);
        if (inside > 0.0 && inside < 0.99) {
            return (double)feet.getY() + inside;
        }
        double under = Terrain.top(level, feet.down());
        if (under > 1.0) {
            return (double)feet.getY() + (under - 1.0);
        }
        return feet.getY();
    }

    public static boolean supported(BlockView level, BlockPos feet) {
        return Terrain.supported(level, feet, level.getBlockState(feet));
    }

    public static boolean unknown(BlockState state) {
        return state.isOf(Blocks.BARRIER);
    }

    public static boolean supported(BlockView level, BlockPos feet, BlockState state) {
        if (Terrain.holds(level, feet, state) && Terrain.top(level, feet, state) < 0.99) {
            return !Terrain.drowned(level, feet, state);
        }
        return Terrain.holds(level, feet.down()) && Terrain.top(level, feet.down()) >= 0.99;
    }

    private static boolean drowned(BlockView level, BlockPos feet, BlockState state) {
        BlockPos above = feet.up();
        FluidState water = level.getFluidState(above);
        if (!water.isIn(FluidTags.WATER)) {
            return false;
        }
        return 1.0 + (double)water.getHeight(level, above) - Terrain.top(level, feet, state) > 0.4;
    }

    private static boolean holds(BlockView level, BlockPos pos) {
        return Terrain.holds(level, pos, level.getBlockState(pos));
    }

    private static boolean holds(BlockView level, BlockPos pos, BlockState state) {
        if (Terrain.unknown(state)) {
            return false;
        }
        if (state.isAir() || Terrain.hurts(state) || Terrain.burns(state)) {
            return false;
        }
        if (!Terrain.wet(level, pos) && !state.getFluidState().isEmpty()) {
            return false;
        }
        if (state.getBlock().isIn(BlockTags.CLIMBABLE)) {
            return false;
        }
        return Terrain.top(level, pos, state) > 0.0;
    }

    public static boolean clearBand(BlockView level, BlockPos column, double low, double high) {
        for (int y = (int)Math.floor(low); y <= (int)Math.floor(high); ++y) {
            if (!Terrain.intrudes(level, new BlockPos(column.getX(), y, column.getZ()), low, high)) continue;
            return false;
        }
        return true;
    }

    public static boolean intrudes(BlockView level, BlockPos cell, double low, double high) {
        BlockState state = level.getBlockState(cell);
        if (SecurityCraftProtection.trap(state.getBlock())) return true;
        if (state.isAir()) {
            return false;
        }
        if (Terrain.hurts(state) || Terrain.burning(level, cell)) {
            return true;
        }
        if (!Terrain.wet(level, cell) && !state.getFluidState().isEmpty()) {
            return true;
        }
        if (state.getBlock().isIn(BlockTags.CLIMBABLE)) {
            return false;
        }
        return (double)cell.getY() + Terrain.bottom(level, cell, state) < high && (double)cell.getY() + Terrain.top(level, cell, state) > low;
    }

    public static BlockPos footing(BlockView level, BlockPos pos, double height) {
        for (int drop = 0; drop <= 2; ++drop) {
            BlockPos cell = pos.down(drop);
            if (!Terrain.standable(level, cell, height)) continue;
            return cell;
        }
        return pos;
    }

    public static boolean standable(BlockView level, BlockPos feet, double height) {
        return Terrain.standable(level, feet, height, level.getBlockState(feet));
    }

    public static boolean standable(BlockView level, BlockPos feet, double height, BlockState state) {
        if (Terrain.climbable(state) && !Terrain.hanging(level, feet)) {
            return Terrain.fits(level, feet, height, state);
        }
        if (Terrain.wet(state)) {
            if (Terrain.painUnder(level, feet.down())) {
                return false;
            }
            if (!Terrain.wet(level, feet.up())) {
                return Terrain.fits(level, feet, height, state);
            }
            return Moves.WATER_REPAIRS && Terrain.underTrickle(level, feet, state) && Terrain.fits(level, feet, height, state);
        }
        return Terrain.fits(level, feet, height, state) && Terrain.supported(level, feet, state);
    }

    public static boolean underTrickle(BlockView level, BlockPos feet, BlockState state) {
        FluidState there = state.getFluidState();
        if (!there.isIn(FluidTags.WATER) || there.isStill()) {
            return false;
        }
        FluidState above = level.getFluidState(feet.up());
        if (!above.isIn(FluidTags.WATER) || above.isStill()) {
            return false;
        }
        BlockPos lower = feet.down();
        BlockState floor2 = level.getBlockState(lower);
        return !Terrain.wet(floor2) && Terrain.holds(level, lower, floor2) && Terrain.top(level, lower, floor2) >= 0.99;
    }

    public static boolean wet(BlockView level, BlockPos pos) {
        return level.getFluidState(pos).isIn(FluidTags.WATER);
    }

    public static boolean wet(BlockState state) {
        return state.getFluidState().isIn(FluidTags.WATER);
    }

    public static boolean flowing(BlockView level, BlockPos pos) {
        Vec3d flow = Terrain.sweep(level, pos);
        return flow.x * flow.x + flow.z * flow.z > 0.0025000000000000005;
    }

    public static Vec3d sweep(BlockView level, BlockPos pos) {
        FluidState fluid = level.getFluidState(pos);
        if (!fluid.isIn(FluidTags.WATER) || fluid.isStill()) {
            return Vec3d.ZERO;
        }
        Vec3d flow = fluid.getVelocity(level, pos);
        return new Vec3d(flow.x, 0.0, flow.z);
    }

    public static boolean burning(BlockView level, BlockPos pos) {
        return level.getFluidState(pos).isIn(FluidTags.LAVA);
    }

    public static boolean surface(BlockView level, BlockPos pos) {
        return Terrain.wet(level, pos) && !Terrain.wet(level, pos.up());
    }

    public static boolean pocket(BlockView level, BlockPos feet) {
        if (!(level.getBlockState(feet).getBlock() instanceof DoorBlock)) {
            return false;
        }
        if (Terrain.wet(level, feet.up(2))) {
            return true;
        }
        int around = 0;
        for (Direction side : Direction.Type.HORIZONTAL) {
            if (!Terrain.wet(level, feet.offset(side))) continue;
            ++around;
        }
        return around >= 3;
    }

    public static boolean natural(BlockState state) {
        return (state.isOf(Blocks.DIRT) || state.isOf(Blocks.GRASS_BLOCK) || state.isOf(Blocks.COARSE_DIRT) || state.isOf(Blocks.PODZOL) || state.isOf(Blocks.MYCELIUM)) || state.getBlock().isIn(BlockTags.SAND) || state.getBlock().isIn(BlockTags.BASE_STONE_OVERWORLD) || state.getBlock().isIn(BlockTags.BASE_STONE_NETHER) || state.getBlock().isIn(BlockTags.LEAVES) || (state.isOf(Blocks.SNOW) || state.isOf(Blocks.SNOW_BLOCK)) || state.isOf(Blocks.GRAVEL) || state.isOf(Blocks.CLAY);
    }

    public static boolean leaky(BlockView level, BlockPos pos, BlockState state) {
        if (state.isOf(Blocks.ICE) || state.getBlock() instanceof InfestedBlock) {
            return true;
        }
        if (Terrain.sides(level, pos)) {
            return true;
        }
        BlockPos up = pos.up();
        for (int i = 0; i < 32 && level.getBlockState(up).getBlock() instanceof FallingBlock; ++i) {
            if (Terrain.sides(level, up)) {
                return true;
            }
            up = up.up();
        }
        if (level.getBlockState(up).getBlock() instanceof DoorBlock) {
            BlockPos top = up.up();
            return Terrain.sides(level, up) || Terrain.sides(level, top) || Terrain.leaks(level, top.up(), true);
        }
        return Terrain.leaks(level, up, true);
    }

    private static boolean sides(BlockView level, BlockPos pos) {
        return Terrain.leaks(level, pos.east(), false) || Terrain.leaks(level, pos.west(), false) || Terrain.leaks(level, pos.south(), false) || Terrain.leaks(level, pos.north(), false);
    }

    private static boolean leaks(BlockView level, BlockPos pos, boolean above) {
        BlockState state = level.getBlockState(pos);
        if (!above && state.getBlock() instanceof FallingBlock && FallingBlock.canFallThrough((BlockState)level.getBlockState(pos.down()))) {
            return true;
        }
        FluidState fluid = state.getFluidState();
        if (fluid.isEmpty()) {
            return false;
        }
        if (above || fluid.isStill()) {
            return true;
        }
        return level.getFluidState(pos.down()).isEmpty();
    }

    public static boolean climbable(BlockView level, BlockPos pos) {
        return Terrain.climbable(level.getBlockState(pos));
    }

    public static boolean slippery(BlockView level, BlockPos feet) {
        return (double)level.getBlockState(feet.down()).getBlock().getSlipperiness() > 0.61;
    }

    public static boolean climbable(BlockState state) {
        return state.getBlock().isIn(BlockTags.CLIMBABLE);
    }

    public static boolean climbTop(BlockView level, BlockPos pos) {
        return Terrain.climbSafe(level, pos) && !Terrain.climbable(level, pos.up());
    }

    public static boolean climbFoot(BlockView level, BlockPos pos) {
        return Terrain.climbSafe(level, pos) && !Terrain.climbable(level, pos.down());
    }

    public static boolean climbSafe(BlockView level, BlockPos pos) {
        return Terrain.climbable(level, pos) && !Terrain.hanging(level, pos);
    }

    public static boolean hanging(BlockView level, BlockPos pos) {
        BlockPos foot = pos;
        for (int i = 0; i < 64 && Terrain.climbable(level, foot.down()); ++i) {
            foot = foot.down();
        }
        for (int depth = 0; depth <= 3; ++depth) {
            BlockPos feet = foot.down(depth);
            BlockState state = level.getBlockState(feet);
            if (!Terrain.wet(state) && !Terrain.supported(level, feet, state)) continue;
            return false;
        }
        return true;
    }

    public static BlockPos support(BlockView level, BlockPos feet) {
        return Terrain.holds(level, feet) ? feet : feet.down();
    }

    public static double edgeHeight(BlockView level, BlockPos pos, Direction from) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) {
            return 0.0;
        }
        VoxelShape shape = state.getCollisionShape(level, pos);
        if (shape.isEmpty()) {
            return 0.0;
        }
        double highest = 0.0;
        boolean reaches = false;
        for (Box box : shape.getBoundingBoxes()) {
            if (!Terrain.touches(box, from)) continue;
            reaches = true;
            highest = Math.max(highest, box.maxY);
        }
        return reaches ? highest : shape.getMax(Direction.Axis.Y);
    }

    public static double supportReach(BlockView level, BlockPos pos, double ux, double uz, double top) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) {
            return 0.0;
        }
        VoxelShape shape = state.getCollisionShape(level, pos);
        if (shape.isEmpty()) {
            return 0.0;
        }
        double furthest = 0.0;
        for (Box box : shape.getBoundingBoxes()) {
            if (box.maxY < top - 1.0E-4) continue;
            double x = (ux > 0.0 ? box.maxX : box.minX) - 0.5;
            double z = (uz > 0.0 ? box.maxZ : box.minZ) - 0.5;
            furthest = Math.max(furthest, x * ux + z * uz);
        }
        return furthest;
    }

    public static double footingReach(BlockView level, BlockPos feet, double ux, double uz) {
        BlockPos stands = Terrain.support(level, feet);
        double top = Terrain.footHeight(level, feet) - (double)stands.getY();
        return Terrain.supportReach(level, stands, ux, uz, top);
    }

    public static double supportReach(BlockView level, BlockPos pos, double ux, double uz) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) {
            return 0.0;
        }
        VoxelShape shape = state.getCollisionShape(level, pos);
        return shape.isEmpty() ? 0.0 : Terrain.supportReach(level, pos, ux, uz, shape.getMax(Direction.Axis.Y));
    }

    private static boolean touches(Box box, Direction side) {
        double edge = 1.0E-4;
        return switch (side) {
            case NORTH -> {
                if (box.minZ <= edge) {
                    yield true;
                }
                yield false;
            }
            case SOUTH -> {
                if (box.maxZ >= 1.0 - edge) {
                    yield true;
                }
                yield false;
            }
            case WEST -> {
                if (box.minX <= edge) {
                    yield true;
                }
                yield false;
            }
            case EAST -> {
                if (box.maxX >= 1.0 - edge) {
                    yield true;
                }
                yield false;
            }
            default -> true;
        };
    }

    static double top(BlockView level, BlockPos pos) {
        return Terrain.top(level, pos, level.getBlockState(pos));
    }

    private static double top(BlockView level, BlockPos pos, BlockState state) {
        if (state.isAir()) {
            return 0.0;
        }
        VoxelShape shape = state.getCollisionShape(level, pos);
        return shape.isEmpty() ? 0.0 : shape.getMax(Direction.Axis.Y);
    }

    private static double bottom(BlockView level, BlockPos pos, BlockState state) {
        if (state.isAir()) {
            return Double.MAX_VALUE;
        }
        VoxelShape shape = state.getCollisionShape(level, pos);
        return shape.isEmpty() ? Double.MAX_VALUE : shape.getMin(Direction.Axis.Y);
    }

    public static boolean openableDoor(BlockState state) {
        if (SecurityCraftProtection.protectedObject(state.getBlock())) return false;
        return state.getBlock() instanceof DoorBlock && DoorBlock.isWoodenDoor(state);
    }

    public static boolean door(BlockView level, BlockPos pos) {
        return level.getBlockState(pos).getBlock() instanceof DoorBlock;
    }

    public static boolean openableGate(BlockState state) {
        if (SecurityCraftProtection.protectedObject(state.getBlock())) return false;
        return state.getBlock() instanceof FenceGateBlock;
    }

    public static boolean shutGate(BlockView level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return Terrain.openableGate(state) && (Boolean)state.get((Property)FenceGateBlock.OPEN) == false;
    }

    public static BlockPos mechPos(BlockView level, BlockPos door, BlockPos from) {
        if (!Terrain.door(level, door)) {
            return null;
        }
        BlockPos found = null;
        int best = 3;
        for (int dy = 0; dy <= 1; ++dy) {
            for (int dx = -1; dx <= 1; ++dx) {
                for (int dz = -1; dz <= 1; ++dz) {
                    int rank;
                    BlockPos cell;
                    if (dx == 0 && dz == 0 || !Terrain.onSide(cell = door.add(dx, dy, dz), from) || (rank = Terrain.rank(level.getBlockState(cell))) == 0 && !cell.equals(from) || rank >= best) continue;
                    best = rank;
                    found = cell;
                }
            }
        }
        return found;
    }

    private static int rank(BlockState state) {
        if (state.getBlock() instanceof AbstractPressurePlateBlock) {
            return 0;
        }
        if (state.getBlock() instanceof LeverBlock) {
            return 1;
        }
        if (state.getBlock() instanceof AbstractButtonBlock) {
            return 2;
        }
        return 3;
    }

    public static boolean tntBelow(BlockView level, BlockPos plate) {
        for (int dy = 1; dy <= 3; ++dy) {
            for (int dx = -1; dx <= 1; ++dx) {
                for (int dz = -1; dz <= 1; ++dz) {
                    if (!level.getBlockState(plate.add(dx, -dy, dz)).isOf(Blocks.TNT)) continue;
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean plate(BlockState state) {
        return state.getBlock() instanceof AbstractPressurePlateBlock;
    }

    private static boolean onSide(BlockPos mech, BlockPos from) {
        int dy = mech.getY() - from.getY();
        return Math.abs(mech.getX() - from.getX()) <= 1 && Math.abs(mech.getZ() - from.getZ()) <= 1 && dy >= 0 && dy <= 1;
    }

    public static boolean mechNear(BlockView level, BlockPos door) {
        if (!Terrain.door(level, door)) {
            return false;
        }
        for (int dy = 0; dy <= 1; ++dy) {
            for (int dx = -1; dx <= 1; ++dx) {
                for (int dz = -1; dz <= 1; ++dz) {
                    if (dx == 0 && dz == 0 || !Terrain.mechanism(level.getBlockState(door.add(dx, dy, dz)))) continue;
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean mechanism(BlockState state) {
        return state.getBlock() instanceof AbstractPressurePlateBlock || state.getBlock() instanceof AbstractButtonBlock || state.getBlock() instanceof LeverBlock;
    }

    public static BlockPos doorTwin(BlockView level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof DoorBlock)) {
            return null;
        }
        return state.get((Property)DoorBlock.HALF) == DoubleBlockHalf.LOWER ? pos.up() : pos.down();
    }

    public static boolean shut(BlockState state) {
        return state.getBlock() instanceof DoorBlock && (Boolean)state.get((Property)DoorBlock.OPEN) == false;
    }

    public static boolean doorBars(BlockView level, BlockPos cell, Direction side, boolean entering, double width) {
        BlockState state = level.getBlockState(cell);
        if (!(state.getBlock() instanceof DoorBlock)) {
            return false;
        }
        VoxelShape shape = state.getCollisionShape(level, cell);
        if (shape.isEmpty()) {
            return false;
        }
        double half = width / 2.0;
        Direction.Axis aside = side.rotateYClockwise().getAxis();
        if (shape.getMax(aside) <= 0.5 - half || shape.getMin(aside) >= 0.5 + half) {
            return false;
        }
        Direction.Axis along = side.getAxis();
        boolean forward = side.getDirection() == Direction.AxisDirection.POSITIVE;
        boolean low = entering == forward;
        double from = low ? 0.0 : 0.5 - half;
        double to = low ? 0.5 + half : 1.0;
        return shape.getMax(along) > from && shape.getMin(along) < to;
    }

    public static boolean narrow(BlockView level, BlockPos pos) {
        double deep;
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) {
            return false;
        }
        VoxelShape shape = state.getCollisionShape(level, pos);
        if (shape.isEmpty()) {
            return false;
        }
        double wide = shape.getMax(Direction.Axis.X) - shape.getMin(Direction.Axis.X);
        return Math.min(wide, deep = shape.getMax(Direction.Axis.Z) - shape.getMin(Direction.Axis.Z)) < 0.5;
    }

    public static boolean uneven(BlockView level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) {
            return false;
        }
        VoxelShape shape = state.getCollisionShape(level, pos);
        if (shape.isEmpty()) {
            return false;
        }
        double high = shape.getMax(Direction.Axis.Y);
        for (Box part : shape.getBoundingBoxes()) {
            if (!(part.maxY < high - 1.0E-6)) continue;
            return true;
        }
        return false;
    }

    private static boolean hurts(BlockState state) {
        if (SecurityCraftProtection.trap(state.getBlock())) return true;
        return state.isOf(Blocks.COBWEB) || state.isOf(Blocks.SWEET_BERRY_BUSH) || state.isOf(Blocks.FIRE) || state.isOf(Blocks.SOUL_FIRE) || state.isOf(Blocks.CACTUS) || state.isOf(Blocks.WITHER_ROSE) || Terrain.litCampfire(state) || state.isOf(Blocks.END_PORTAL) || state.isOf(Blocks.NETHER_PORTAL) || state.isOf(Blocks.BUBBLE_COLUMN);
    }

    public static boolean wounded(BlockView level, BlockPos cell) {
        BlockState state = level.getBlockState(cell);
        if (SecurityCraftProtection.trap(state.getBlock())) return true;
        return !state.isAir() && (Terrain.hurts(state) || Terrain.burning(level, cell));
    }

    public static boolean painIn(BlockView level, BlockPos cell) {
        if (Terrain.burning(level, cell)) {
            return true;
        }
        BlockState state = level.getBlockState(cell);
        return state.isOf(Blocks.FIRE) || state.isOf(Blocks.SOUL_FIRE) || state.isOf(Blocks.CACTUS) || state.isOf(Blocks.SWEET_BERRY_BUSH) || state.isOf(Blocks.WITHER_ROSE) || Terrain.litCampfire(state);
    }

    public static boolean painUnder(BlockView level, BlockPos under) {
        if (Terrain.burning(level, under)) {
            return true;
        }
        BlockState state = level.getBlockState(under);
        return state.isOf(Blocks.MAGMA_BLOCK) || state.isOf(Blocks.CACTUS) || Terrain.litCampfire(state);
    }

    public static boolean painStands(BlockView level, BlockPos feet) {
        return Terrain.painIn(level, feet) || Terrain.painIn(level, feet.up()) || Terrain.painUnder(level, feet.down());
    }

    public static boolean byThorns(BlockView level, BlockPos feet) {
        if (Terrain.painStands(level, feet)) {
            return true;
        }
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dz = -1; dz <= 1; ++dz) {
                if (dx != 0 || dz != 0) {
                    BlockPos near = feet.add(dx, 0, dz);
                    if (Terrain.painIn(level, near) || Terrain.painIn(level, near.up())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean burns(BlockState state) {
        return state.isOf(Blocks.MAGMA_BLOCK) || state.isOf(Blocks.CAMPFIRE) || state.isOf(Blocks.SOUL_CAMPFIRE) || state.isOf(Blocks.CACTUS) || state.isOf(Blocks.HONEY_BLOCK);
    }
}

