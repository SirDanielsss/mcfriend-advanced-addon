package net.donila.friend.move;

import net.donila.friend.module.CreateTerrain;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;

public final class Moves {
    public static final double NO_WAY = 1000000.0;
    public static final double MAX_FALL = 3.0;
    public static final int WATER_FALL = 16;
    public static final double JUMP_HEIGHT = 1.25;
    private static final double SHAFT_DOOR = 40.0;
    private static final int SHAFT_DEPTH = 4;
    public static final double PLACE_COST = 20.0;
    public static final double STEP_OUT_COST = 3.0;
    public static volatile boolean FLOW_ALONG_MOVE = true;
    public static volatile double SHARE_FLOW = 0.3333333333333333;
    public static volatile boolean WATER_REPAIRS = true;
    private static final double SWEEP_SPEED = 0.07;
    private static final double HALF_CELL = 0.5;
    private static final double CLIMB_UP = 8.5034;
    private static final double CLIMB_DOWN = 6.6667;
    private static final double CLIMB_STEP = 6.0;
    private static final int PILLAR_UP = 32;
    private static final int PILLAR_DOWN = 48;
    private static final int MAX_JUMP = 4;
    private static final double LONGEST_JUMP = 4.8;
    public static final double AIR_WALK = 0.818;
    public static final double AIR_RUN = 1.1385;
    private static final double TAKEOFF_EDGE = 0.7;
    private static final double LAND_EDGE = 0.7;
    private static final int LOOK_DOWN = 3;
    private static final double JUMP_APEX = 1.2521;
    public static final double REACH = 3.2;
    private static final double HEAD_SLACK = 0.0;
    private static final double SHAKY_COST = 20.0;
    private static final double NARROW_LAND = 20.0;
    private static final double NARROW_STEP = 8.0;
    private static final double RISK_LENGTH = 3.0;
    private static final double RISK_DEPTH = 5.0;
    private static final double DEADLY_DEPTH = 15.0;
    private static final double RISK_COST = 40.0;
    private static final double DEADLY_COST = 120.0;
    private static final double FOOTHOLD = 0.1;
    private static final double REACH_SLACK = 0.25;
    private static final double OPEN_COST = 6.0;
    private static final double SWIM_COST = 5.0;
    private static final double WADE_COST = 8.77;
    private static final double CURRENT = 2.23;
    private static final double ACROSS = 2.94;
    private static final double ALONG_ENOUGH = 0.5;
    private static final double FEAR = 40.0;
    public static final double DETOUR = 30.0;
    public static final double UNDER_ONESELF_FAST = 30.0;
    private static volatile double fear = 40.0;
    private static volatile boolean fearOnEntry = true;
    private static volatile double detour = 30.0;
    private static final double SWIM_UP = 8.43;
    private static final double SWIM_DOWN = 5.5;
    private static final double BANK_COST = 5.0;
    private static final double BANK_LIP = 0.2;
    private static final double BANK_TOP = 1.2;
    private static final double UNDER_TRICKLE = 10.0;
    private static final double WILD_TAX = 2.0;
    private static final double MADE_TAX = 30.0;

    private Moves() {
    }

    public static void from(BlockGetter level, BlockPos at, Moves.Body body, List<Move> out) {
        int was = out.size();

        for (Direction side : Plane.HORIZONTAL) {
            straight(level, at, side, body, out);
        }

        diagonals(level, at, body, out);
        parkour(level, at, body, out);

        for (Direction side : Plane.HORIZONTAL) {
            climb(level, at, side, body, out);
        }

        ladder(level, at, body, out);
        swim(level, at, body, out);
        laying(level, at, body, out);
        stepOut(level, at, body, out);
        underfoot(level, at, body, out);
        dryShaft(level, at, body, out);
        swept(level, at, out, was);
        underTrickleWithoutWork(level, at, body, out, was);
        if (body.fearsWater()) {
            dry(level, at, out, was);
        }
    }

    private static void underTrickleWithoutWork(BlockGetter level, BlockPos at, Moves.Body body, List<Move> out, int was) {
        if (WATER_REPAIRS && out.size() != was && Terrain.wet(level, at) && Terrain.wet(level, at.above()) && Terrain.underTrickle(level, at, Terrain.state(level, at))) {
            List<BlockPos> breaks = new ArrayList<>();

            for (int i = out.size() - 1; i >= was; i--) {
                Move move = out.get(i);
                Move.Kind kind = move.kind();
                boolean work = kind == Move.Kind.DIG || kind == Move.Kind.DRY_SHAFT || placed(move) != null || !move.breaks().isEmpty();
                if (!work && kind != Move.Kind.JUMP && kind != Move.Kind.DROP) {
                    breaks.clear();
                    broken(level, move.from(), move.to(), body.height(), body.width(), kind, breaks);
                    work = !breaks.isEmpty();
                }

                if (work) {
                    out.remove(i);
                }
            }
        }
    }

    private static void dryShaft(BlockGetter level, BlockPos at, Moves.Body body, List<Move> out) {
        Moves.Digging digs = body.digging();
        if (digs.allowed() && digs.shaft() && wet(level, at)) {
            BlockPos below = at.below();
            if (Terrain.top(level, below) >= 0.99) {
                Set<BlockPos> walls = Set.copyOf(shaftWalls(level, at));
                BlockState dirt = Blocks.DIRT.defaultBlockState();
                Set<BlockPos> drained = Set.of(at.immutable(), at.above().immutable());
                List<BlockPos> tilled = new ArrayList<>(4);
                double cost = walls.size() * 20.0 + 40.0;

                for (int depth = 1; depth <= 4; depth++) {
                    BlockPos cell = at.below(depth).immutable();
                    double dig = price(new Carved(level, Set.copyOf(tilled), walls, dirt, drained), cell, digs);
                    if (dig >= 1000000.0) {
                        return;
                    }

                    tilled.add(cell);
                    BlockGetter dug = new Carved(level, Set.copyOf(tilled), walls, dirt, drained);
                    if (!Terrain.standable(dug, cell, body.height()) || wet(dug, cell) || lavaBelow(level, cell)) {
                        return;
                    }

                    cost += dig + (depth > 1 ? body.walkCost() : 0.0);
                    if (onward(dug, cell, body)) {
                        out.add(new Move(at, cell, cost, Move.Kind.DRY_SHAFT).breaking(List.copyOf(tilled)));
                        return;
                    }
                }
            }
        }
    }

    private static boolean lavaBelow(BlockGetter level, BlockPos cell) {
        for (int down = 1; down <= 2; down++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (Terrain.fluid(level, cell.offset(dx, -down, dz)).is(FluidTags.LAVA)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private static boolean onward(BlockGetter level, BlockPos at, Moves.Body body) {
        List<Move> next = new ArrayList<>();
        from(level, at, body, next);

        for (Move move : next) {
            if (move.to().getY() <= at.getY()) {
                List<BlockPos> cells;
                if (move.kind() != Move.Kind.JUMP && move.kind() != Move.Kind.DROP && move.kind() != Move.Kind.DRY_SHAFT) {
                    cells = new ArrayList<>(3);
                    broken(level, move.from(), move.to(), body.height(), body.width(), move.kind(), cells);
                } else {
                    cells = move.breaks();
                }

                if (cells.isEmpty() || Terrain.standable(new Carved(level, Set.copyOf(cells)), move.to(), body.height())) {
                    return true;
                }
            }
        }

        return false;
    }

    public static List<BlockPos> shaftWalls(BlockGetter level, BlockPos at) {
        List<BlockPos> walls = new ArrayList<>(13);

        for (int up = -1; up <= 1; up++) {
            for (Direction side : Plane.HORIZONTAL) {
                BlockPos cell = at.above(up).relative(side);
                if (!Terrain.fluid(level, cell).isEmpty()) {
                    walls.add(cell.immutable());
                }
            }
        }

        BlockPos roof = at.above(2);
        if (!Terrain.fluid(level, roof).isEmpty()) {
            walls.add(roof.immutable());
        }

        return walls;
    }

    private static void dry(BlockGetter level, BlockPos at, List<Move> out, int was) {
        if (!wet(level, at)) {
            for (int i = out.size() - 1; i >= was; i--) {
                Move move = out.get(i);
                if (move.kind() == Move.Kind.SWIM || wet(level, move.to())) {
                    if (Terrain.pocket(level, at)) {
                        return;
                    }

                    out.remove(i);
                }
            }
        }
    }

    private static boolean wet(BlockGetter level, BlockPos feet) {
        return Terrain.fluid(level, feet).getType().isSame(Fluids.WATER) || Terrain.fluid(level, feet.above()).getType().isSame(Fluids.WATER);
    }

    private static void laying(BlockGetter level, BlockPos at, Moves.Body body, List<Move> out) {
        Moves.Laying laying = body.laying();
        if (laying.allowed() && laying.state() != null) {
            if (!canReplace(level, at.below())) {
                for (Direction side : Plane.HORIZONTAL) {
                    BlockPos ahead = at.relative(side);
                    BlockPos under = ahead.below();
                    if (canReplace(level, under) && canReplace(level, ahead)) {
                        BlockGetter after = new Carved(level, Set.of(), Set.of(under.immutable()), laying.state());
                        if (Terrain.standable(after, ahead, body.height()) && headroom(after, at, ahead, body)) {
                            double wet = intoWater(level, at, ahead, body);
                            if (!(wet >= 1000000.0)) {
                                offer(out, new Move(at, ahead, body.walkCost() + 20.0 + wet, Move.Kind.BRIDGE));
                            }
                        }
                    }
                }

                if (body.canJump() && !Terrain.wet(level, at)) {
                    BlockPos up = at.above();
                    BlockPos over = up.above();
                    if (canReplace(level, at) && canReplace(level, up) && canReplace(level, over)) {
                        BlockGetter after = new Carved(level, Set.of(), Set.of(at.immutable()), laying.state());
                        double wet = intoWater(level, at, up, body);
                        if (Terrain.standable(after, up, body.height()) && wet < 1000000.0) {
                            offer(out, new Move(at, up, body.jumpCost() + 20.0 + wet, Move.Kind.PILLAR));
                        }
                    }
                }
            }
        }
    }

    private static double intoWater(BlockGetter level, BlockPos from, BlockPos to, Moves.Body body) {
        double wet = wetExtra(level, from, to, body);
        return wet >= 1000000.0 ? 1000000.0 : wet + entryToll(level, from, to, body);
    }

    private static void stepOut(BlockGetter level, BlockPos at, Moves.Body body, List<Move> out) {
        Moves.Laying laying = body.laying();
        if (laying.allowed() && laying.state() != null) {
            if (Terrain.wet(level, at) && !Terrain.wet(level, at.above())) {
                for (Direction side : Plane.HORIZONTAL) {
                    BlockPos cell = at.relative(side);
                    BlockPos up = cell.above();
                    if (Terrain.wet(level, cell) && canReplace(level, cell) && !Terrain.wet(level, up) && leanOn(level, cell, at) != null) {
                        BlockGetter after = new Carved(level, Set.of(), Set.of(cell.immutable()), laying.state());
                        if (Terrain.standable(after, up, body.height()) && Terrain.fits(after, at.above(), body.height()) && headroom(after, at, up, body)) {
                            Move exit = classify(after, at, up, side, body, body.walkCost(), Move.Kind.WALK);
                            if (exit != null) {
                                out.add(new Move(at, up, exit.cost() + 3.0, Move.Kind.STEP_OUT));
                            }
                        }
                    }
                }
            }
        }
    }

    public static BlockPos leanOn(BlockGetter level, BlockPos cell, BlockPos from) {
        BlockPos below = cell.below();
        if (leanable(level, below)) {
            return below;
        }

        for (Direction side : Plane.HORIZONTAL) {
            BlockPos wall = cell.relative(side);
            if (!wall.equals(from) && leanable(level, wall)) {
                return wall;
            }
        }

        return null;
    }

    private static boolean leanable(BlockGetter level, BlockPos cell) {
        BlockState state = Terrain.state(level, cell);
        return !state.canBeReplaced() && !Terrain.unknown(state);
    }

    private static boolean canReplace(BlockGetter level, BlockPos cell) {
        return Terrain.state(level, cell).canBeReplaced();
    }

    public static boolean canLayWith(ItemStack stack) {
        if (!stack.isEmpty() && stack.getItem() instanceof BlockItem item) {
            Block block = item.getBlock();
            return block instanceof FallingBlock
                ? false
                : Block.isShapeFullBlock(block.defaultBlockState().getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO));
        } else {
            return false;
        }
    }

    public static BlockPos placed(Move move) {
        return switch (move.kind()) {
            case BRIDGE, STEP_OUT -> move.to().below();
            case PILLAR -> move.from();
            default -> null;
        };
    }

    private static double weaker(double multiplier) {
        return SHARE_FLOW >= 1.0 ? multiplier : 1.0 + (multiplier - 1.0) * SHARE_FLOW;
    }

    private static void swept(BlockGetter level, BlockPos at, List<Move> out, int was) {
        if (!FLOW_ALONG_MOVE) {
            Vec3 flow = Terrain.sweep(level, at);
            if (!(flow.lengthSqr() < 1.0E-6)) {
                double length = flow.length();

                for (int i = out.size() - 1; i >= was; i--) {
                    Move move = out.get(i);
                    if (move.kind() != Move.Kind.SWIM) {
                        double dx = move.to().getX() - move.from().getX();
                        double dz = move.to().getZ() - move.from().getZ();
                        double way = Math.sqrt(dx * dx + dz * dz);
                        if (!(way < 1.0E-6)) {
                            double across = Math.abs(dx * flow.z - dz * flow.x) / (way * length);
                            double ticks = swimCost(level, at, move.to()) * way;
                            double aside = 0.07 * Math.min(1.0, SHARE_FLOW) * ticks * across;
                            if (aside > 0.5) {
                                out.remove(i);
                            }
                        }
                    }
                }
            }
        }
    }

    private static void swim(BlockGetter level, BlockPos at, Moves.Body body, List<Move> out) {
        if (!Terrain.wet(level, at)) {
            for (Direction side : Plane.HORIZONTAL) {
                BlockPos ahead = at.relative(side);
                if (Terrain.wet(level, ahead)
                    && !Terrain.surface(level, ahead)
                    && Terrain.fits(level, ahead, body.height())
                    && headroom(level, at, ahead, body)) {
                    out.add(new Move(at, ahead, swimCost(level, at, ahead) + (fearOnEntry ? entryToll(level, at, ahead, body) : fear), Move.Kind.SWIM));
                }
            }
        } else {
            BlockPos up = at.above();
            double scared = fearOnEntry ? 0.0 : fear;
            if (Terrain.wet(level, up) && Terrain.fits(level, up, body.height()) && !height(level, at, 1, 32)) {
                out.add(new Move(at, up, 8.43 + scared, Move.Kind.SWIM));
            }

            BlockPos down = at.below();
            if (Terrain.wet(level, down) && Terrain.fits(level, down, body.height()) && !height(level, at, -1, 48)) {
                out.add(new Move(at, down, 5.5 + scared, Move.Kind.SWIM));
            }
        }
    }

    private static boolean height(BlockGetter level, BlockPos at, int step2, int bound) {
        if (WATER_REPAIRS && !Terrain.fluid(level, at).isSource()) {
            MutableBlockPos toward = at.mutable();

            for (int i = 0; i <= bound; i++) {
                toward.move(0, step2, 0);
                if (!Terrain.wet(level, toward)) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    private static void ladder(BlockGetter level, BlockPos at, Moves.Body body, List<Move> out) {
        if (!Terrain.climbSafe(level, at)) {
            BlockPos below = at.below();
            if (Terrain.climbSafe(level, below) && Terrain.fits(level, below, body.height())) {
                out.add(new Move(at, below, 6.6667, Move.Kind.LADDER));
            }

            for (Direction side : Plane.HORIZONTAL) {
                BlockPos rung = at.relative(side).below();
                if (Terrain.climbTop(level, rung) && Terrain.fits(level, rung, body.height()) && Terrain.fits(level, at.relative(side), body.height())) {
                    out.add(new Move(at, rung, 12.666699999999999, Move.Kind.LADDER));
                }
            }
        } else {
            BlockPos up = at.above();
            if (Terrain.climbSafe(level, up) && Terrain.fits(level, up, body.height())) {
                out.add(new Move(at, up, 8.5034, Move.Kind.LADDER));
            } else if (Terrain.climbSafe(level, up) && body.digging().allowed()) {
                double price = rungClearing(level, at, up, body);
                if (price < 1000000.0) {
                    out.add(new Move(at, up, 8.5034 + price, Move.Kind.LADDER));
                }
            }

            if (Terrain.climbTop(level, at) && body.digging().allowed()) {
                clearedExits(level, at, body, out);
            }

            BlockPos down = at.below();
            if ((Terrain.climbSafe(level, down) || Terrain.standable(level, down, body.height())) && Terrain.fits(level, down, body.height())) {
                out.add(new Move(at, down, 6.6667, Move.Kind.LADDER));
            } else if (!Terrain.climbable(level, down)) {
                BlockPos floor = letGo(level, at, body);
                if (floor != null) {
                    double wet = Terrain.wet(level, floor) ? intoWater(level, at, floor, body) : 0.0;
                    if (wet < 1000000.0) {
                        out.add(new Move(at, floor, 6.6667 * (at.getY() - floor.getY()) + wet, Move.Kind.LADDER));
                    }
                }
            }

            if (Terrain.climbTop(level, at)) {
                for (Direction side : Plane.HORIZONTAL) {
                    BlockPos onto = up.relative(side);
                    if (Terrain.standable(level, onto, body.height())
                        && !Terrain.climbable(level, onto)
                        && !(Terrain.footHeight(level, onto) > up.getY() + 0.01)
                        && Terrain.fits(level, up, body.height())) {
                        out.add(new Move(at, onto, 14.5034, Move.Kind.LADDER));
                    }
                }
            }
        }
    }

    private static void clearedExits(BlockGetter level, BlockPos at, Moves.Body body, List<Move> out) {
        BlockPos up = at.above();

        for (Direction side : Plane.HORIZONTAL) {
            BlockPos onto = up.relative(side);
            if (!Terrain.climbable(level, onto)) {
                List<BlockPos> blocked = new ArrayList<>(4);
                rungBlocked(level, at, up, onto, body.height(), blocked);
                if (!blocked.isEmpty()) {
                    double price = 0.0;

                    for (BlockPos cell : blocked) {
                        price += price(level, cell, body.digging());
                        if (price >= 1000000.0) {
                            break;
                        }
                    }

                    price += fallen(level, blocked, body.digging());
                    if (!(price >= 1000000.0)) {
                        BlockGetter after = new Carved(level, Set.copyOf(blocked), Set.of(), null);
                        if (Terrain.standable(after, onto, body.height())
                            && !(Terrain.footHeight(after, onto) > up.getY() + 0.01)
                            && Terrain.fits(after, up, body.height())) {
                            out.add(new Move(at, onto, 14.5034 + price, Move.Kind.LADDER));
                        }
                    }
                }
            }
        }
    }

    private static double rungClearing(BlockGetter level, BlockPos at, BlockPos to, Moves.Body body) {
        List<BlockPos> blocked = new ArrayList<>(3);
        rungBlocked(level, at, to, to, body.height(), blocked);
        double price = 0.0;

        for (BlockPos cell : blocked) {
            price += price(level, cell, body.digging());
            if (price >= 1000000.0) {
                return 1000000.0;
            }
        }

        return price + fallen(level, blocked, body.digging());
    }

    static void rungBlocked(BlockGetter level, BlockPos from, BlockPos through, BlockPos to, double height, List<BlockPos> out) {
        if (to.getY() >= from.getY()) {
            List<BlockPos> found = new ArrayList<>(4);
            double top = to.getY() + height;
            column(level, to, to.getY(), top, found);
            if (to.getY() > from.getY()) {
                column(level, from, from.getY(), top, found);
                if (!through.equals(to) && !through.equals(from)) {
                    column(level, through, through.getY(), top, found);
                }
            }

            for (BlockPos cell : found) {
                if (!Terrain.climbable(level, cell) && !out.contains(cell)) {
                    out.add(cell);
                }
            }
        }
    }

    public static double rungFloor(BlockGetter level, BlockPos to) {
        return !Terrain.climbable(level, to) && !Terrain.wet(level, to) ? Math.max(to.getY(), Terrain.footHeight(level, to)) : to.getY();
    }

    private static BlockPos letGo(BlockGetter level, BlockPos at, Moves.Body body) {
        for (int depth = 1; depth <= 3; depth++) {
            BlockPos feet = at.below(depth);
            if (!Terrain.fits(level, feet, body.height())) {
                return null;
            }

            if (Terrain.standable(level, feet, body.height()) || Terrain.wet(level, feet)) {
                return feet;
            }
        }

        return null;
    }

    public static double jumpTicks(double rise) {
        return riseTicks(1.2521) + fallTicks(1.2521 - rise);
    }

    private static double airSteps(double ticks, double rise) {
        return rise > 0.0 ? ticks : Math.ceil(ticks);
    }

    public static double riseTicks(double blocks) {
        if (blocks <= 0.0) {
            return 0.0;
        }

        double left = blocks;

        for (int ticks = 1; ticks <= 20; ticks++) {
            double perTick = -3.92 + 4.34 * Math.pow(0.98, ticks - 1);
            if (perTick <= 0.0) {
                return ticks - 1;
            }

            if (left <= perTick) {
                return ticks - 1 + left / perTick;
            }

            left -= perTick;
        }

        return 20.0;
    }

    private static void parkour(BlockGetter level, BlockPos at, Moves.Body body, List<Move> out) {
        if (body.canJump()) {
            boolean opens = openAllAround(level, at, body);
            if (!opens || body.hops()) {
                if (!Terrain.climbable(level, at)) {
                    if (!Terrain.wet(level, at)) {
                        if (!Terrain.slippery(level, at)) {
                            double takeoff = Terrain.footHeight(level, at);
                            List<BlockPos> blocked = new ArrayList<>(4);

                            for (int dx = -4; dx <= 4; dx++) {
                                for (int dz = -4; dz <= 4; dz++) {
                                    if (Math.max(Math.abs(dx), Math.abs(dz)) >= 2 && !(Math.sqrt(dx * dx + dz * dz) > 4.8)) {
                                        BlockPos column = at.offset(dx, 0, dz);
                                        int was = out.size();
                                        land(level, at, column, takeoff, body, blocked, out);
                                        if (opens) {
                                            for (int i = out.size() - 1; i >= was; i--) {
                                                Move jump = out.get(i);
                                                if (jump.kind() != Move.Kind.JUMP || Math.abs(Terrain.footHeight(level, jump.to()) - takeoff) > 0.001) {
                                                    out.remove(i);
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private static boolean openAllAround(BlockGetter level, BlockPos at, Moves.Body body) {
        for (Direction side : Plane.HORIZONTAL) {
            if (!Terrain.standable(level, at.relative(side), body.height())) {
                return false;
            }
        }

        return true;
    }

    private static boolean reachable(BlockPos at, BlockPos cell, Moves.Body body) {
        double dx = cell.getX() - at.getX();
        double dz = cell.getZ() - at.getZ();
        double dy = cell.getY() + 0.5 - (at.getY() + body.height() * 0.9);
        return dx * dx + dy * dy + dz * dz <= 10.240000000000002;
    }

    public static void corridor(BlockGetter level, BlockPos at, BlockPos landing, double height, double width, List<BlockPos> out) {
        sweep(level, at, landing, height, width, true, out);
    }

    public static void slide(BlockGetter level, BlockPos at, BlockPos landing, double height, double width, List<BlockPos> out) {
        sweep(level, at, landing, height, width, false, out);
    }

    private static void sweep(BlockGetter level, BlockPos at, BlockPos landing, double height, double width, boolean rising, List<BlockPos> out) {
        double low = Terrain.footHeight(level, at);
        double halfWidth = width / 2.0;
        double fromX = at.getX() + 0.5;
        double fromZ = at.getZ() + 0.5;
        double dx = landing.getX() + 0.5 - fromX;
        double dz = landing.getZ() + 0.5 - fromZ;
        double length = Math.sqrt(dx * dx + dz * dz);
        int steps = Math.max(1, (int)Math.ceil(length / 0.25));
        double landFloor = Terrain.footHeight(level, landing);
        double totalDrop = Math.max(0.0, low - landFloor);
        double totalTicks = rising ? 0.0 : fallTicks(totalDrop);
        long[] seen = new long[64];
        double[] lows = new double[64];
        double[] firsts = new double[64];
        double[] highs = new double[64];
        int seenCount = 0;
        double[] arcs = new double[64];
        boolean hazards = rising && landFloor < low - 0.01;
        double jumpTotal = hazards ? Math.ceil(jumpTicks(landFloor - low)) : 0.0;
        double jumpUp = hazards ? riseTicks(1.2521) : 0.0;
        MutableBlockPos probe = new MutableBlockPos();

        for (int i = 0; i <= steps; i++) {
            double part = (double)i / steps;
            double cx = fromX + dx * part;
            double cz = fromZ + dz * part;
            double hereFloor = totalTicks <= 0.0 ? low : low - fallAfter(part * totalTicks);
            double top = hereFloor + height + (rising ? 1.2521 : 0.0);
            int fromCellX = (int)Math.floor(cx - halfWidth);
            int toCellX = (int)Math.floor(cx + halfWidth);
            int fromCellZ = (int)Math.floor(cz - halfWidth);
            int toCellZ = (int)Math.floor(cz + halfWidth);

            for (int x = fromCellX; x <= toCellX; x++) {
                for (int z = fromCellZ; z <= toCellZ; z++) {
                    long key = (long)x << 32 ^ z & 4294967295L;
                    int known = -1;

                    for (int k = 0; k < seenCount; k++) {
                        if (seen[k] == key) {
                            known = k;
                            break;
                        }
                    }

                    boolean overLanding = x == landing.getX() && z == landing.getZ();
                    double bottom = overLanding ? landFloor : hereFloor;
                    double ceiling = overLanding && !rising ? low + height : top;
                    double arc = bottom;
                    if (hazards && !overLanding) {
                        double ticks = Math.min(1.0, part + 1.0 / steps) * jumpTotal;
                        if (ticks > jumpUp) {
                            arc = Math.min(bottom, Math.max(landFloor, low + 1.2521 - fallAfter(ticks - jumpUp)));
                        }
                    }

                    if (known >= 0) {
                        lows[known] = Math.min(lows[known], bottom);
                        arcs[known] = Math.min(arcs[known], arc);
                    } else if (seenCount < seen.length) {
                        seen[seenCount] = key;
                        lows[seenCount] = bottom;
                        firsts[seenCount] = bottom;
                        highs[seenCount] = ceiling;
                        arcs[seenCount] = arc;
                        seenCount++;
                    } else {
                        intruders(level, x, z, bottom, bottom, ceiling, low, probe, out);
                    }
                }
            }
        }

        for (int k = 0; k < seenCount; k++) {
            intruders(level, (int)(seen[k] >> 32), (int)(seen[k] & 4294967295L), lows[k], firsts[k], highs[k], low, probe, out);
            if (hazards && arcs[k] < lows[k] - 0.01) {
                int x = (int)(seen[k] >> 32);
                int z = (int)(seen[k] & 4294967295L);

                for (int y = (int)Math.floor(arcs[k]); y < (int)Math.floor(lows[k]); y++) {
                    probe.set(x, y, z);
                    if (Terrain.wounded(level, probe) && (Terrain.top(level, probe) <= 0.0 || y + Terrain.top(level, probe) > arcs[k] + 0.01)) {
                        out.add(probe.immutable());
                    }
                }
            }
        }
    }

    private static void intruders(BlockGetter level, int x, int z, double bottom, double first, double ceiling, double low, MutableBlockPos probe, List<BlockPos> out) {
        for (int y = (int)Math.floor(bottom); y <= (int)Math.floor(ceiling); y++) {
            probe.set(x, y, z);
            if (Terrain.intrudes(level, probe, first, ceiling)) {
                out.add(probe.immutable());
            } else if (bottom < first && Terrain.intrudes(level, probe, bottom, ceiling) && y + Terrain.top(level, probe) < low - 0.01) {
                out.add(probe.immutable());
            }
        }
    }

    public static double clearing(BlockGetter level, BlockPos at, BlockPos landing, Moves.Body body) {
        return clearing(level, at, landing, body, true);
    }

    public static double clearing(BlockGetter level, BlockPos at, BlockPos landing, Moves.Body body, boolean rising) {
        return clearing(level, at, landing, body, rising, new ArrayList<>(4));
    }

    public static double clearing(BlockGetter level, BlockPos at, BlockPos landing, Moves.Body body, boolean rising, List<BlockPos> blocked) {
        blocked.clear();
        if (rising) {
            corridor(level, at, landing, body.height(), body.width(), blocked);
        } else {
            slide(level, at, landing, body.height(), body.width(), blocked);
        }

        if (blocked.isEmpty()) {
            return 0.0;
        }

        Moves.Digging digs = body.digging();
        if (!digs.allowed()) {
            return 1000000.0;
        }

        double price = 0.0;

        for (BlockPos cell : blocked) {
            if (!reachable(at, cell, body)) {
                return 1000000.0;
            }

            double ticks = price(level, cell, digs);
            if (ticks >= 1000000.0) {
                return 1000000.0;
            }

            price += ticks;
        }

        return price + fallen(level, blocked, digs);
    }

    private static void land(BlockGetter level, BlockPos at, BlockPos column, double takeoff, Moves.Body body, List<BlockPos> blocked, List<Move> out) {
        Move leap = null;
        boolean needLeap = true;
        boolean needSlip = true;
        int known = 0;

        for (int dy = 1; dy >= -3 && (needLeap || needSlip); dy--) {
            BlockPos cell = new BlockPos(column.getX(), column.getY() + dy, column.getZ());
            if (Terrain.standable(level, cell, body.height())) {
                known |= 1 << 1 - dy;
                if (!Terrain.door(level, cell) && !Terrain.shutGate(level, cell) && !Terrain.climbable(level, cell)) {
                    double rise = Terrain.footHeight(level, cell) - takeoff;
                    if (needLeap) {
                        leap = flight(level, at, cell, takeoff, rise, body, true, blocked);
                        if (leap != null) {
                            out.add(leap);
                            needLeap = false;
                        }
                    }

                    if (needSlip && -rise > body.stepHeight()) {
                        Move slip = flight(level, at, cell, takeoff, rise, body, false, blocked);
                        if (slip != null) {
                            if (leap == null || !slip.to().equals(leap.to()) || slip.cost() < leap.cost()) {
                                out.add(slip);
                            }

                            needSlip = false;
                        }
                    }
                }
            }
        }

        if ((needLeap || needSlip) && body.digging().allowed()) {
            carved(level, at, column, takeoff, body, needLeap, needSlip, known, out);
        }
    }

    private static void carved(
        BlockGetter level, BlockPos at, BlockPos column, double takeoff, Moves.Body body, boolean needLeap, boolean needSlip, int known, List<Move> out
    ) {
        for (int dy = 1; dy >= -3; dy--) {
            BlockPos cell = new BlockPos(column.getX(), column.getY() + dy, column.getZ());
            if ((known & 1 << 1 - dy) != 0) {
                return;
            }

            if (Terrain.supported(level, cell)) {
                if (!Terrain.door(level, cell) && !Terrain.shutGate(level, cell) && !Terrain.climbable(level, cell)) {
                    List<BlockPos> lift = new ArrayList<>(3);
                    column(level, cell, cell.getY(), cell.getY() + body.height(), lift);
                    if (lift.isEmpty()) {
                        return;
                    }

                    double toll = 0.0;

                    for (BlockPos each : lift) {
                        if (!reachable(at, each, body)) {
                            return;
                        }

                        double ticks = price(level, each, body.digging());
                        if (ticks >= 1000000.0) {
                            return;
                        }

                        toll += ticks;
                    }

                    toll += fallen(level, lift, body.digging());
                    if (toll >= 1000000.0) {
                        return;
                    }

                    BlockGetter after = new Carved(level, Set.copyOf(lift));
                    if (!Terrain.standable(after, cell, body.height())) {
                        return;
                    }

                    double rise = Terrain.footHeight(after, cell) - takeoff;
                    if (needLeap) {
                        dug(out, flight(after, at, cell, takeoff, rise, body, true, new ArrayList<>(4)), toll, lift);
                    }

                    if (needSlip && -rise > body.stepHeight()) {
                        dug(out, flight(after, at, cell, takeoff, rise, body, false, new ArrayList<>(4)), toll, lift);
                    }

                    return;
                }

                return;
            }
        }
    }

    private static void dug(List<Move> out, Move move, double toll, List<BlockPos> lift) {
        if (move != null) {
            List<BlockPos> all = new ArrayList<>(move.breaks());
            all.addAll(lift);
            out.add(new Move(move.from(), move.to(), move.cost() + toll, move.kind()).breaking(all));
        }
    }

    private static Move flight(
        BlockGetter level, BlockPos at, BlockPos cell, double takeoff, double rise, Moves.Body body, boolean rising, List<BlockPos> blocked
    ) {
        if (rising && Terrain.slippery(level, cell)) {
            return null;
        }

        double aside = cell.getX() - at.getX();
        double ahead = cell.getZ() - at.getZ();
        double travel = Math.sqrt(aside * aside + ahead * ahead);
        double air = rising ? jumpTicks(rise) : fallTicks(-rise);
        double speed = rising ? airSpeed(body) : 1.0 / body.walkCost();
        double reach = rising ? (body.honest() ? honestReach(level, at, cell, rise, travel, body) : maxReach(rise, body)) : speed * air + 0.7 + 0.7;
        if (travel > reach) {
            return null;
        }

        if (Terrain.wet(level, cell) && travel > 1.5) {
            return null;
        }

        if (!Terrain.wet(level, cell) && -rise + (rising ? 1.25 : 0.0) > 3.0) {
            return null;
        }

        double overhead = clearing(level, at, cell, body, rising, blocked);
        if (overhead >= 1000000.0) {
            return null;
        }

        double ground = Math.max(0.0, travel - speed * air);
        double entry = entryToll(level, at, cell, body);
        return new Move(
                at,
                cell,
                air + ground * body.walkCost() + overhead + risky(level, at, cell, travel, takeoff) + shaky(level, cell) + entry,
                rising ? Move.Kind.JUMP : Move.Kind.DROP
            )
            .breaking(blocked);
    }

    private static double shaky(BlockGetter level, BlockPos landing) {
        BlockPos under = Terrain.support(level, landing);
        if (!Terrain.uneven(level, under) && !Terrain.uneven(level, landing)) {
            return !Terrain.narrow(level, under) && !Terrain.narrow(level, landing) ? 0.0 : 20.0;
        } else {
            return 20.0;
        }
    }

    private static double perch(BlockGetter level, BlockPos to) {
        BlockPos under = Terrain.support(level, to);
        return !Terrain.narrow(level, under) && !Terrain.narrow(level, to) ? 0.0 : 8.0;
    }

    private static double risky(BlockGetter level, BlockPos at, BlockPos landing, double travel, double takeoff) {
        if (travel < 3.0) {
            return 0.0;
        }

        double fromX = at.getX() + 0.5;
        double fromZ = at.getZ() + 0.5;
        double dx = landing.getX() + 0.5 - fromX;
        double dz = landing.getZ() + 0.5 - fromZ;
        double worst = 0.0;
        int steps = Math.max(2, (int)Math.ceil(travel * 2.0));
        int wasX = Integer.MIN_VALUE;
        int wasZ = Integer.MIN_VALUE;

        for (int i = 1; i < steps; i++) {
            double part = (double)i / steps;
            BlockPos column = new BlockPos((int)Math.floor(fromX + dx * part), at.getY(), (int)Math.floor(fromZ + dz * part));
            if (column.getX() != wasX || column.getZ() != wasZ) {
                wasX = column.getX();
                wasZ = column.getZ();
                if ((column.getX() != at.getX() || column.getZ() != at.getZ()) && (column.getX() != landing.getX() || column.getZ() != landing.getZ())) {
                    worst = Math.max(worst, depth(level, column, takeoff));
                }
            }
        }

        if (worst >= 15.0) {
            return 120.0;
        } else {
            return worst >= 5.0 ? 40.0 : 0.0;
        }
    }

    private static double depth(BlockGetter level, BlockPos column, double from) {
        for (int drop = 0; drop <= 16; drop++) {
            BlockPos cell = new BlockPos(column.getX(), (int)Math.floor(from) - drop, column.getZ());
            if (!Terrain.passable(level, cell)) {
                return Math.max(0.0, from - (cell.getY() + 1.0));
            }
        }

        return 15.0;
    }

    private static double maxReach(double rise, Moves.Body body) {
        return rise > 1.25 ? 0.0 : airSpeed(body) * airSteps(jumpTicks(rise), rise) + 0.7 + 0.7 - 0.25;
    }

    public static double airSpeed(Moves.Body body) {
        return body.airKeep() / body.walkCost();
    }

    private static double honestReach(BlockGetter level, BlockPos at, BlockPos cell, double rise, double travel, Moves.Body body) {
        if (rise > 1.25) {
            return 0.0;
        }

        double half = body.width() / 2.0;
        double ux = (cell.getX() - at.getX()) / travel;
        double uz = (cell.getZ() - at.getZ()) / travel;
        double takeoff = Terrain.footingReach(level, at, ux, uz);
        double landing = Terrain.footingReach(level, cell, -ux, -uz);
        return airSpeed(body) * airSteps(jumpTicks(rise), rise) + Math.max(0.0, takeoff + half - 0.1) + Math.max(0.0, landing + half - 0.1) - 0.25;
    }

    private static void straight(BlockGetter level, BlockPos at, Direction side, Moves.Body body, List<Move> out) {
        BlockPos ahead = at.relative(side);
        if (Terrain.climbSafe(level, at) || Terrain.climbSafe(level, ahead)) {
            rungStep(level, at, ahead, side, body, out);
        } else if (!Terrain.door(level, ahead) && !Terrain.door(level, at) && !Terrain.shutGate(level, ahead) && !Terrain.shutGate(level, at)) {
            if (Terrain.standable(level, ahead, body.height()) && headroom(level, at, ahead, body)) {
                offer(out, classify(level, at, ahead, side, body, body.walkCost(), Move.Kind.WALK));
                stair(level, at, ahead, side, body, out);
            } else {
                BlockPos up = ahead.above();
                if (Terrain.standable(level, up, body.height()) && Terrain.fits(level, at.above(), body.height())) {
                    if (Terrain.door(level, up) || Terrain.shutGate(level, up)) {
                        door(level, at, up, side, body, out);
                        return;
                    }

                    Move step = headroom(level, at, up, body) ? classify(level, at, up, side, body, body.walkCost(), Move.Kind.WALK) : null;
                    if (step != null) {
                        out.add(step);
                    }
                }

                if (Terrain.fits(level, ahead, body.height())) {
                    descend(level, at, ahead, side, body, out);
                } else {
                    dig(level, at, ahead, side, body, out);
                    stair(level, at, ahead, side, body, out);
                }
            }
        } else {
            if (!door(level, at, ahead, side, body, out)) {
                descend(level, at, ahead, side, body, out);
                dig(level, at, ahead, side, body, out);
                stair(level, at, ahead, side, body, out);
            }
        }
    }

    private static boolean door(BlockGetter level, BlockPos at, BlockPos ahead, Direction side, Moves.Body body, List<Move> out) {
        boolean mechAhead = Terrain.mechNear(level, ahead);
        boolean mechAt = Terrain.mechNear(level, at);
        double toll = doorToll(level, at, at.relative(side.getOpposite()), side, false, body.width()) + doorToll(level, ahead, at, side, true, body.width());
        if (toll >= 1000000.0) {
            return false;
        }

        BlockGetter room = level;
        if (mechAhead || mechAt) {
            Set<BlockPos> off = new HashSet<>(4);
            if (mechAhead) {
                off.add(ahead);
                off.add(ahead.above());
            }

            if (mechAt) {
                off.add(at);
                off.add(at.above());
            }

            room = new Carved(level, off);
        }

        if (Terrain.standable(room, ahead, body.height()) && headroom(room, at, ahead, body)) {
            double bank = bankToll(level, at, ahead);
            if (bank >= 1000000.0) {
                return false;
            }

            if (bank == 0.0 && Math.abs(rise(level, at, ahead)) > body.stepHeight()) {
                return false;
            }

            out.add(new Move(at, ahead, body.walkCost() + toll + bank, Move.Kind.DOOR));
            return true;
        } else {
            return false;
        }
    }

    private static double doorToll(BlockGetter level, BlockPos cell, BlockPos from, Direction side, boolean entering, double width) {
        if (Terrain.shutGate(level, cell)) {
            return entering ? 6.0 : 0.0;
        }

        if (!Terrain.door(level, cell)) {
            return 0.0;
        }

        if (!Terrain.doorBars(level, cell, side, entering, width)) {
            return 0.0;
        }

        BlockPos mech = Terrain.mechPos(level, cell, from);
        if (mech != null) {
            return Terrain.plate(Terrain.state(level, mech)) ? 0.0 : 6.0;
        }

        BlockState state = Terrain.state(level, cell);
        return Terrain.openableDoor(state) && Terrain.shut(state) ? 6.0 : 1000000.0;
    }

    public static void setFear(double ticks) {
        fear = ticks;
    }

    public static void setFearOnEntry(boolean once) {
        fearOnEntry = once;
    }

    public static void setDetour(double blocks) {
        detour = blocks;
    }

    public static void resetFear() {
        fear = 40.0;
        fearOnEntry = true;
        detour = 30.0;
    }

    private static double entryToll(BlockGetter level, BlockPos from, BlockPos to, Moves.Body body) {
        return fearOnEntry && !Terrain.wet(level, from) && Terrain.wet(level, to) ? detour * body.walkCost() : 0.0;
    }

    private static double swimCost(BlockGetter level, BlockPos from, BlockPos to) {
        if (FLOW_ALONG_MOVE) {
            boolean deeper = Terrain.wet(level, to.below());
            double own2 = deeper ? 5.0 : 8.77;
            Vec3 current = Terrain.sweep(level, from).add(Terrain.sweep(level, to));
            double ddx = to.getX() - from.getX();
            double ddz = to.getZ() - from.getZ();
            double path = Math.sqrt(ddx * ddx + ddz * ddz);
            if (!(current.lengthSqr() < 1.0E-6) && !(path < 1.0E-6)) {
                double along = (ddx * current.x + ddz * current.z) / (path * current.length());
                double k = SHARE_FLOW * 0.014 / (deeper ? 0.02 : 0.0114);
                return own2 / Math.max(0.2, 1.0 + k * along);
            } else {
                return own2;
            }
        } else {
            Vec3 flow = Terrain.sweep(level, to);
            if (flow.lengthSqr() < 1.0E-6) {
                return Terrain.wet(level, to.below()) ? 5.0 : 8.77;
            }

            double dx = to.getX() - from.getX();
            double dz = to.getZ() - from.getZ();
            double way = Math.sqrt(dx * dx + dz * dz);
            if (way < 1.0E-6) {
                return 5.0 * weaker(2.23);
            }

            double cos = (dx * flow.x + dz * flow.z) / (way * flow.length());
            return 5.0 * weaker(Math.abs(cos) >= 0.5 ? 2.23 : 2.94);
        }
    }

    private static double wetExtra(BlockGetter level, BlockPos from, BlockPos to, Moves.Body body) {
        boolean here = Terrain.wet(level, from);
        boolean there = Terrain.wet(level, to);
        if (!here && !there) {
            return 0.0;
        } else if (fearOnEntry) {
            double honest = swimCost(level, from, to) - body.walkCost();
            return honest >= 1000000.0 ? 1000000.0 : (here && there ? honest : honest / 2.0) + underTrickle(level, to);
        } else {
            double dearer = swimCost(level, from, to) + fear - body.walkCost();
            if (dearer >= 1000000.0) {
                return 1000000.0;
            } else {
                return here && there ? dearer + underTrickle(level, to) : dearer / 2.0 + underTrickle(level, to);
            }
        }
    }

    private static double underTrickle(BlockGetter level, BlockPos to) {
        return WATER_REPAIRS && Terrain.wet(level, to) && Terrain.wet(level, to.above()) && !Terrain.wet(level, to.below()) ? 10.0 : 0.0;
    }

    private static double bankToll(BlockGetter level, BlockPos from, BlockPos to) {
        if (Terrain.wet(level, from) && !Terrain.wet(level, to)) {
            double rise = Terrain.footHeight(level, to) - Terrain.footHeight(level, from);
            if (rise <= 0.2) {
                return 5.0;
            } else {
                return rise <= 1.2 ? 5.0 : 1000000.0;
            }
        } else {
            return 0.0;
        }
    }

    private static boolean trapped(BlockGetter level, BlockPos from, BlockPos to) {
        return bankToll(level, from, to) >= 1000000.0;
    }

    private static void rungStep(BlockGetter level, BlockPos at, BlockPos ahead, Direction side, Moves.Body body, List<Move> out) {
        if (!Terrain.climbSafe(level, at) || Terrain.climbTop(level, at) || Terrain.climbFoot(level, at)) {
            if (Terrain.standable(level, ahead, body.height()) && headroom(level, at, ahead, body)) {
                if (!(Math.abs(rise(level, at, ahead)) > body.stepHeight())) {
                    out.add(new Move(at, ahead, body.walkCost() + 6.0 + perch(level, ahead), Move.Kind.LADDER));
                }
            }
        }
    }

    private static void descend(BlockGetter level, BlockPos at, BlockPos ahead, Direction side, Moves.Body body, List<Move> out) {
        for (int depth = 1; depth <= 16; depth++) {
            BlockPos below = ahead.below(depth);
            BlockState state = Terrain.state(level, below);
            if (Terrain.standable(level, below, body.height(), state)) {
                if (depth > 3.0 && !Terrain.wet(state)) {
                    return;
                }

                if (headroom(level, at, below, body)) {
                    offer(out, classify(level, at, below, side, body, body.walkCost(), Move.Kind.WALK));
                }

                return;
            }

            if (!Terrain.passable(level, below, state)) {
                return;
            }
        }
    }

    private static void column(BlockGetter level, BlockPos at, double low, double high, List<BlockPos> out) {
        for (int y = (int)Math.floor(low); y <= (int)Math.floor(high); y++) {
            BlockPos cell = new BlockPos(at.getX(), y, at.getZ());
            if (Terrain.intrudes(level, cell, low, high)) {
                out.add(cell);
            }
        }

        twins(level, out);
    }

    private static void twins(BlockGetter level, List<BlockPos> out) {
        for (int i = out.size() - 1; i >= 0; i--) {
            BlockPos twin = Terrain.doorTwin(level, out.get(i));
            if (twin != null && !out.contains(twin)) {
                out.add(twin);
            }
        }
    }

    private static double clearing(BlockGetter level, BlockPos at, double low, double high, Moves.Digging digs) {
        List<BlockPos> blocked = new ArrayList<>(3);
        column(level, at, low, high, blocked);
        double price = 0.0;

        for (BlockPos cell : blocked) {
            BlockPos twin = Terrain.doorTwin(level, cell);
            if (twin == null || blocked.indexOf(twin) >= blocked.indexOf(cell)) {
                double ticks = price(level, cell, digs);
                if (ticks >= 1000000.0) {
                    return 1000000.0;
                }

                price += ticks;
            }
        }

        return price + fallen(level, blocked, digs);
    }

    private static double price(BlockGetter level, BlockPos cell, Moves.Digging digs) {
        if (Terrain.sable(level, cell)) {
            return 1000000.0;
        }

        BlockState state = Terrain.state(level, cell);
        if (Terrain.leaky(level, cell, state)) {
            return 1000000.0;
        }

        if (!digs.lets(cell, state)) {
            return 1000000.0;
        }

        double ticks = Breaking.ticks(level, cell, state, digs.kit().best(state), digs.mining(), digs.haste(), true);
        return ticks >= 1000000.0 ? ticks : ticks + tax(state);
    }

    private static double fallen(BlockGetter level, List<BlockPos> cells, Moves.Digging digs) {
        double price = 0.0;

        for (BlockPos cell : cells) {
            BlockPos up = cell.above();
            if (!cells.contains(up)) {
                for (int i = 0; i < 32; i++) {
                    BlockState state = Terrain.state(level, up);
                    if (!(state.getBlock() instanceof FallingBlock)) {
                        break;
                    }

                    if (!digs.lets(up, state)) {
                        return 1000000.0;
                    }

                    double ticks = Breaking.ticks(level, up, state, digs.kit().best(state), digs.mining(), digs.haste(), true);
                    if (ticks >= 1000000.0) {
                        return 1000000.0;
                    }

                    price += ticks + tax(state);
                    up = up.above();
                }
            }
        }

        return price;
    }

    private static double tax(BlockState state) {
        if (state.is(BlockTags.BASE_STONE_OVERWORLD)
            || state.is(BlockTags.BASE_STONE_NETHER)
            || state.is(BlockTags.STONE_ORE_REPLACEABLES)
            || state.is(BlockTags.DEEPSLATE_ORE_REPLACEABLES)
            || state.is(BlockTags.DIRT)
            || state.is(BlockTags.SAND)
            || state.is(BlockTags.SNOW)
            || state.is(BlockTags.TERRACOTTA)
            || state.is(BlockTags.LEAVES)
            || state.is(Blocks.GRAVEL)) {
            return 2.0;
        } else {
            return !state.is(BlockTags.COAL_ORES)
                    && !state.is(BlockTags.IRON_ORES)
                    && !state.is(BlockTags.COPPER_ORES)
                    && !state.is(BlockTags.GOLD_ORES)
                    && !state.is(BlockTags.REDSTONE_ORES)
                    && !state.is(BlockTags.LAPIS_ORES)
                    && !state.is(BlockTags.DIAMOND_ORES)
                    && !state.is(BlockTags.EMERALD_ORES)
                ? 30.0
                : 2.0;
        }
    }

    public static void broken(BlockGetter level, BlockPos from, BlockPos to, double height, List<BlockPos> out) {
        broken(level, from, to, height, 0.6, Move.Kind.WALK, out);
    }

    public static void broken(BlockGetter level, BlockPos from, BlockPos to, double height, double width, Move.Kind kind, List<BlockPos> out) {
        if (kind != Move.Kind.DRY_SHAFT) {
            if (kind != Move.Kind.DOOR) {
                if (kind == Move.Kind.LADDER) {
                    rungBlocked(level, from, from, to, height, out);
                } else if (kind != Move.Kind.JUMP && kind != Move.Kind.DROP) {
                    if (to.getY() < from.getY()) {
                        column(level, to, Terrain.footHeight(level, to), Terrain.footHeight(level, from) + height, out);
                    } else {
                        double floor = Terrain.footHeight(level, to);
                        column(level, to, floor, floor + height, out);
                        if (to.getY() > from.getY()) {
                            column(level, from, floor, floor + height, out);
                        }
                    }
                } else {
                    if (kind == Move.Kind.JUMP) {
                        corridor(level, from, to, height, width, out);
                    } else {
                        slide(level, from, to, height, width, out);
                    }

                    landing(level, to, height, out);
                }
            }
        } else {
            if (Terrain.state(level, from).isAir() && Terrain.state(level, from.above()).isAir()) {
                for (BlockPos cell = from.below(); cell.getY() >= to.getY(); cell = cell.below()) {
                    if (!Terrain.shape(level, cell, Terrain.state(level, cell)).isEmpty()) {
                        out.add(cell);
                        break;
                    }
                }
            }
        }
    }

    private static void landing(BlockGetter level, BlockPos to, double height, List<BlockPos> out) {
        if (!Terrain.door(level, to) && !Terrain.shutGate(level, to) && !Terrain.climbable(level, to)) {
            BlockGetter after = out.isEmpty() ? level : new Carved(level, Set.copyOf(out));
            if (!Terrain.standable(after, to, height)) {
                List<BlockPos> lift = new ArrayList<>(3);
                column(after, to, to.getY(), to.getY() + height, lift);

                for (BlockPos each : lift) {
                    if (!out.contains(each)) {
                        out.add(each);
                    }
                }
            }
        }
    }

    private static void climb(BlockGetter level, BlockPos at, Direction side, Moves.Body body, List<Move> out) {
        Moves.Digging digs = body.digging();
        if (digs.allowed()) {
            if (!Terrain.climbable(level, at)) {
                BlockPos ahead = at.relative(side);
                BlockPos up = ahead.above();
                if (Terrain.supported(level, up)) {
                    double floor = Terrain.footHeight(level, up);
                    double head = floor + body.height();
                    double price = clearing(level, at, floor, head, digs);
                    if (!(price >= 1000000.0)) {
                        double there = clearing(level, up, floor, head, digs);
                        if (!(there >= 1000000.0)) {
                            price += there;
                            if (!(price <= 0.0)) {
                                double rise = floor - Terrain.footHeight(level, at);
                                if (!(rise > 1.25)) {
                                    double cost = body.walkCost() + price + (rise > body.stepHeight() ? body.jumpCost() : 0.0);
                                    out.add(new Move(at, up, cost, Move.Kind.ASCEND));
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private static void dig(BlockGetter level, BlockPos at, BlockPos ahead, Direction side, Moves.Body body, List<Move> out) {
        Moves.Digging digs = body.digging();
        if (digs.allowed()) {
            if (Terrain.supported(level, ahead)) {
                double floor = Terrain.footHeight(level, ahead);
                double price = clearing(level, ahead, floor, floor + body.height(), digs);
                if (!(price >= 1000000.0) && !(price <= 0.0)) {
                    double rise = floor - Terrain.footHeight(level, at);
                    if (!(rise > 1.25)) {
                        double wet = intoWater(level, at, ahead, body);
                        if (!(wet >= 1000000.0)) {
                            double cost = body.walkCost() + price + wet + (rise > body.stepHeight() ? body.jumpCost() : 0.0);
                            out.add(new Move(at, ahead, cost, Move.Kind.DIG));
                        }
                    }
                }
            } else {
                for (int depth = 1; depth <= 3; depth++) {
                    BlockPos below = ahead.below(depth);
                    if (!Terrain.passable(level, below)) {
                        return;
                    }

                    if (Terrain.supported(level, below)) {
                        double price = clearing(level, below, Terrain.footHeight(level, below), Terrain.footHeight(level, at) + body.height(), digs);
                        if (!(price >= 1000000.0) && !(price <= 0.0)) {
                            offer(out, digging(classify(level, at, below, side, body, body.walkCost() + price, Move.Kind.WALK)));
                            return;
                        }

                        return;
                    }
                }
            }
        }
    }

    private static void stair(BlockGetter level, BlockPos at, BlockPos ahead, Direction side, Moves.Body body, List<Move> out) {
        Moves.Digging digs = body.digging();
        if (digs.allowed()) {
            BlockPos step = ahead.below();
            if (!Terrain.passable(level, step)) {
                if (Terrain.supported(level, step)) {
                    List<BlockPos> lift = new ArrayList<>(3);
                    column(level, step, step.getY(), Terrain.footHeight(level, at) + body.height(), lift);
                    if (!lift.isEmpty()) {
                        double price = 0.0;

                        for (BlockPos cell : lift) {
                            if (!reachable(at, cell, body)) {
                                return;
                            }

                            double ticks = price(level, cell, digs);
                            if (ticks >= 1000000.0) {
                                return;
                            }

                            price += ticks;
                        }

                        price += fallen(level, lift, digs);
                        if (!(price >= 1000000.0)) {
                            BlockGetter after = new Carved(level, Set.copyOf(lift));
                            if (Terrain.standable(after, step, body.height())) {
                                Move made = classify(after, at, step, side, body, body.walkCost() + price, Move.Kind.WALK);
                                if (made != null) {
                                    out.add(digging(made).breaking(lift));
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private static void underfoot(BlockGetter level, BlockPos at, Moves.Body body, List<Move> out) {
        Moves.Digging digs = body.digging();
        if (digs.underfoot()) {
            BlockPos floor = at.below();
            if (!Terrain.passable(level, floor)) {
                double ticks = price(level, floor, digs);
                if (!(ticks >= 1000000.0)) {
                    if (digs.allowed() || !(ticks > 30.0) || digs.own().contains(floor)) {
                        if (digs.allowed() || digs.own().contains(floor) || space(level, floor)) {
                            if (Terrain.standable(new Carved(level, Set.of(floor)), floor, body.height())) {
                                out.add(new Move(at, floor, body.walkCost() + ticks + 30.0 * body.walkCost(), Move.Kind.DIG).breaking(List.of(floor)));
                            }
                        }
                    }
                }
            }
        }
    }

    private static boolean space(BlockGetter level, BlockPos cell) {
        for (Direction side : Plane.HORIZONTAL) {
            BlockPos nearby = cell.relative(side);
            if (Terrain.passable(level, nearby) || Terrain.state(level, nearby).is(BlockTags.LEAVES)) {
                return true;
            }
        }

        return false;
    }

    private static Move digging(Move move) {
        return move == null ? null : new Move(move.from(), move.to(), move.cost(), Move.Kind.DIG);
    }

    private static void diagonals(BlockGetter level, BlockPos at, Moves.Body body, List<Move> out) {
        for (Direction first : Plane.HORIZONTAL) {
            Direction second = first.getClockWise();
            BlockPos corner = at.relative(first).relative(second);
            if (!Terrain.door(level, corner)
                && !Terrain.door(level, at)
                && !Terrain.door(level, at.relative(first))
                && !Terrain.door(level, at.relative(second))
                && !Terrain.shutGate(level, corner)
                && !Terrain.shutGate(level, at.relative(first))
                && !Terrain.shutGate(level, at.relative(second))
                && !Terrain.climbable(level, corner)
                && !Terrain.climbable(level, at)
                && !trapped(level, at, corner)
                && Terrain.standable(level, corner, body.height())
                && Terrain.fits(level, at.relative(first), body.height())
                && Terrain.fits(level, at.relative(second), body.height())
                && !(Math.abs(rise(level, at, corner)) > body.stepHeight())
                && headroom(level, at, corner, body)) {
                out.add(
                    new Move(
                        at, corner, body.diagonalCost() + wetExtra(level, at, corner, body) * 1.4142 + entryToll(level, at, corner, body), Move.Kind.DIAGONAL
                    )
                );
            }
        }
    }

    private static void offer(List<Move> out, Move move) {
        if (move != null) {
            out.add(move);
        }
    }

    private static double rise(BlockGetter level, BlockPos from, BlockPos to) {
        return Terrain.footHeight(level, to) - Terrain.footHeight(level, from);
    }

    private static boolean headroom(BlockGetter level, BlockPos from, BlockPos to, Moves.Body body) {
        double fromFloor = Terrain.footHeight(level, from);
        double toFloor = Terrain.footHeight(level, to);
        return Terrain.enters(level, to, fromFloor + body.height())
            && Terrain.enters(level, from, toFloor + body.height())
            && CreateTerrain.clearStep(level, from, to, Math.max(fromFloor, toFloor), body.height(), body.width());
    }

    private static Move classify(BlockGetter level, BlockPos from, BlockPos to, Direction side, Moves.Body body, double base, Move.Kind flat) {
        if (trapped(level, from, to)) {
            return null;
        }

        double narrow = perch(level, to) + wetExtra(level, from, to, body) + entryToll(level, from, to, body);
        double rise = rise(level, from, to);
        double bank = bankToll(level, from, to);
        if (bank > 0.0) {
            return new Move(from, to, base + narrow + bank, flat);
        }

        if (rise > body.stepHeight()) {
            BlockPos support = Terrain.support(level, to);
            double lip = support.getY() + Terrain.edgeHeight(level, support, side.getOpposite());
            double climb = lip - Terrain.footHeight(level, from);
            if (climb <= body.stepHeight()) {
                return new Move(from, to, base + narrow, flat);
            } else {
                return climb > 1.25 ? null : new Move(from, to, base + body.jumpCost() + narrow, Move.Kind.ASCEND);
            }
        } else if (rise < -body.stepHeight()) {
            return -rise > 3.0 && !Terrain.wet(level, to) ? null : new Move(from, to, Math.max(base, fallTicks(-rise)) + narrow, Move.Kind.DESCEND);
        } else {
            return new Move(from, to, base + narrow, flat);
        }
    }

    public static double fallAfter(double ticks) {
        double sum = 0.0;
        int whole = (int)Math.floor(ticks);

        for (int t = 1; t <= whole && t < 200; t++) {
            sum += (Math.pow(0.98, t) - 1.0) * -3.92;
        }

        double rest = ticks - whole;
        if (rest > 0.0 && whole < 200) {
            sum += rest * (Math.pow(0.98, whole + 1) - 1.0) * -3.92;
        }

        return sum;
    }

    public static double fallTicks(double blocks) {
        if (blocks <= 0.0) {
            return 0.0;
        }

        double left = blocks;
        int ticks = 0;

        while (ticks < 200) {
            ticks++;
            double perTick = (Math.pow(0.98, ticks) - 1.0) * -3.92;
            if (left <= perTick) {
                return ticks - 1 + left / perTick;
            }

            left -= perTick;
        }

        return ticks;
    }

    public record Body(
        double walkCost,
        double stepHeight,
        double height,
        boolean canJump,
        double width,
        boolean honest,
        double airKeep,
        Moves.Digging digging,
        Moves.Laying laying,
        boolean fearsWater,
        boolean hops,
        Danger danger
    ) {
        public Body(
            double walkCost,
            double stepHeight,
            double height,
            boolean canJump,
            double width,
            boolean honest,
            double airKeep,
            Moves.Digging digging,
            Moves.Laying laying,
            boolean fearsWater,
            boolean hops
        ) {
            this(walkCost, stepHeight, height, canJump, width, honest, airKeep, digging, laying, fearsWater, hops, Danger.NONE);
        }

        public Body(
            double walkCost,
            double stepHeight,
            double height,
            boolean canJump,
            double width,
            boolean honest,
            double airKeep,
            Moves.Digging digging,
            Moves.Laying laying
        ) {
            this(walkCost, stepHeight, height, canJump, width, honest, airKeep, digging, laying, false);
        }

        public Body(
            double walkCost,
            double stepHeight,
            double height,
            boolean canJump,
            double width,
            boolean honest,
            double airKeep,
            Moves.Digging digging,
            Moves.Laying laying,
            boolean fearsWater
        ) {
            this(walkCost, stepHeight, height, canJump, width, honest, airKeep, digging, laying, fearsWater, false);
        }

        public Body(double walkCost, double stepHeight, double height, boolean canJump, double width) {
            this(walkCost, stepHeight, height, canJump, width, false, 0.818, Moves.Digging.NO, Moves.Laying.NO);
        }

        public Body(double walkCost, double stepHeight, double height, boolean canJump, double width, double airKeep) {
            this(walkCost, stepHeight, height, canJump, width, false, airKeep, Moves.Digging.NO, Moves.Laying.NO);
        }

        public Body(double walkCost, double stepHeight, double height, boolean canJump, double width, boolean honest, double airKeep, Moves.Digging digging) {
            this(walkCost, stepHeight, height, canJump, width, honest, airKeep, digging, Moves.Laying.NO);
        }

        public Moves.Body danger(Danger with) {
            return new Moves.Body(
                this.walkCost,
                this.stepHeight,
                this.height,
                this.canJump,
                this.width,
                this.honest,
                this.airKeep,
                this.digging,
                this.laying,
                this.fearsWater,
                this.hops,
                with
            );
        }

        public Moves.Body digging(Moves.Digging with) {
            return new Moves.Body(
                this.walkCost,
                this.stepHeight,
                this.height,
                this.canJump,
                this.width,
                this.honest,
                this.airKeep,
                with,
                this.laying,
                this.fearsWater,
                this.hops,
                this.danger
            );
        }

        public Moves.Body laying(Moves.Laying with) {
            return new Moves.Body(
                this.walkCost,
                this.stepHeight,
                this.height,
                this.canJump,
                this.width,
                this.honest,
                this.airKeep,
                this.digging,
                with,
                this.fearsWater,
                this.hops,
                this.danger
            );
        }

        public Moves.Body jumping() {
            return new Moves.Body(
                this.walkCost,
                this.stepHeight,
                this.height,
                true,
                this.width,
                this.honest,
                this.airKeep,
                this.digging,
                this.laying,
                this.fearsWater,
                this.hops,
                this.danger
            );
        }

        public Moves.Body afraidOfWater() {
            return new Moves.Body(
                this.walkCost,
                this.stepHeight,
                this.height,
                this.canJump,
                this.width,
                this.honest,
                this.airKeep,
                this.digging,
                this.laying,
                true,
                this.hops,
                this.danger
            );
        }

        public Moves.Body hopping() {
            return new Moves.Body(
                this.walkCost,
                this.stepHeight,
                this.height,
                this.canJump,
                this.width,
                this.honest,
                this.airKeep,
                this.digging,
                this.laying,
                this.fearsWater,
                true,
                this.danger
            );
        }

        public Moves.Body honestly() {
            return new Moves.Body(
                this.walkCost,
                this.stepHeight,
                this.height,
                this.canJump,
                this.width,
                true,
                this.airKeep,
                this.digging,
                this.laying,
                this.fearsWater,
                this.hops,
                this.danger
            );
        }

        public double jumpCost() {
            return 3.0;
        }

        public double diagonalCost() {
            return this.walkCost * 1.4142;
        }
    }

    public record Digging(
        boolean allowed,
        ItemStack tool,
        double mining,
        double haste,
        Tools kit,
        Moves.Only only,
        boolean underfoot,
        boolean shaft,
        Set<BlockPos> own,
        Set<BlockPos> foreign
    ) {
        public static final Moves.Digging NO = new Moves.Digging(false, ItemStack.EMPTY, 0.0, 1.0);

        public Digging(
            boolean allowed, ItemStack tool, double mining, double haste, Tools kit, Moves.Only only, boolean underfoot, boolean shaft, Set<BlockPos> own
        ) {
            this(allowed, tool, mining, haste, kit, only, underfoot, shaft, own, Set.of());
        }

        public Digging(boolean allowed, ItemStack tool, double mining, double haste, Tools kit, Moves.Only only, boolean underfoot, boolean shaft) {
            this(allowed, tool, mining, haste, kit, only, underfoot, shaft, Set.of());
        }

        public Digging(boolean allowed, ItemStack tool, double mining, double haste, Tools kit, Moves.Only only, boolean underfoot) {
            this(allowed, tool, mining, haste, kit, only, underfoot, false);
        }

        public Digging(boolean allowed, ItemStack tool, double mining, double haste, Tools kit, Moves.Only only) {
            this(allowed, tool, mining, haste, kit, only, false);
        }

        public Digging(boolean allowed, ItemStack tool, double mining, double haste, Tools kit) {
            this(allowed, tool, mining, haste, kit, Moves.Only.ANY);
        }

        public Digging(boolean allowed, ItemStack tool, double mining, double haste) {
            this(allowed, tool, mining, haste, tool.isEmpty() ? Tools.BARE : Tools.of(List.of(tool), mining));
        }

        public Moves.Digging withShaft() {
            return new Moves.Digging(this.allowed, this.tool, this.mining, this.haste, this.kit, this.only, this.underfoot, true, this.own, this.foreign);
        }

        public Moves.Digging underfootOnly() {
            return new Moves.Digging(false, this.tool, this.mining, this.haste, this.kit, this.only, true, this.shaft, this.own, this.foreign);
        }

        public Moves.Digging lastResort() {
            return new Moves.Digging(this.allowed, this.tool, this.mining, this.haste, this.kit, this.only, true, this.shaft, this.own, this.foreign);
        }

        public Moves.Digging only(Moves.Only what) {
            return new Moves.Digging(this.allowed, this.tool, this.mining, this.haste, this.kit, what, this.underfoot, this.shaft, this.own, this.foreign);
        }

        public Moves.Digging own(Collection<BlockPos> cells) {
            return new Moves.Digging(
                this.allowed, this.tool, this.mining, this.haste, this.kit, this.only, this.underfoot, this.shaft, Set.copyOf(cells), this.foreign
            );
        }

        public Moves.Digging foreign(Collection<BlockPos> cells) {
            return new Moves.Digging(
                this.allowed, this.tool, this.mining, this.haste, this.kit, this.only, this.underfoot, this.shaft, this.own, Set.copyOf(cells)
            );
        }

        public boolean lets(BlockPos cell, BlockState state) {
            return !this.foreign.contains(cell) && (this.only.lets(state) || this.own.contains(cell));
        }
    }

    public record Laying(boolean allowed, ItemStack brick, BlockState state, int stock, boolean careful) {
        public static final Moves.Laying NO = new Moves.Laying(false, ItemStack.EMPTY, null, 0);

        public Laying(boolean allowed, ItemStack brick, BlockState state, int stock) {
            this(allowed, brick, state, stock, false);
        }

        public Laying(boolean allowed, ItemStack brick, BlockState state) {
            this(allowed, brick, state, Integer.MAX_VALUE);
        }

        public Moves.Laying cautious() {
            return new Moves.Laying(this.allowed, this.brick, this.state, this.stock, true);
        }
    }

    public enum Only {
        ANY,
        NATURE,
        SOFT;

        public boolean lets(BlockState state) {
            return switch (this) {
                case ANY -> true;
                case NATURE -> Terrain.natural(state);
                case SOFT -> state.is(BlockTags.DIRT)
                    || state.is(BlockTags.SAND)
                    || state.is(Blocks.GRAVEL)
                    || state.is(Blocks.SUSPICIOUS_GRAVEL)
                    || state.is(Blocks.CLAY);
            };
        }
    }
}
