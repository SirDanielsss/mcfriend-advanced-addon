package net.donila.friend.move;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class Router {
    private static final int MAX_NODES = 10000;
    private static final int MAX_RADIUS = 512;
    private static final double[] GREED = new double[]{1.5, 2.0, 2.5, 3.0, 4.0, 5.0, 10.0};
    private static final double MIN_STEP = 5.0;
    public static final int FAR = 200;
    static final double ALONG_GROUND_FAR = 32.0;
    public static final int NEAREST = 30;

    private Router() {
    }

    public static Route find(BlockGetter level, BlockPos start, BlockPos goal, Moves.Body body) {
        return find(level, start, goal, body, null);
    }

    public static Route find(BlockGetter level, BlockPos start, BlockPos goal, Moves.Body body, Router.Watcher watcher) {
        Router.Search search = begin(level, start, goal, body, watcher);
        search.grind();
        return search.route();
    }

    public static Router.Search begin(BlockGetter level, BlockPos start, BlockPos goal, Moves.Body body) {
        return begin(level, start, goal, body, null);
    }

    public static Router.Search begin(BlockGetter level, BlockPos start, BlockPos goal, Moves.Body body, Router.Watcher watcher) {
        return new Router.Search(level, start, goal, body, watcher);
    }

    private static Route build(Map<BlockPos, Move> cameFrom, BlockPos start, BlockPos end, boolean reached, int visited, boolean exhausted, int clipped) {
        if (end.equals(start)) {
            return new Route(List.of(), reached, visited, exhausted, clipped);
        }

        List<Move> moves = new ArrayList<>();
        BlockPos at = end;

        while (!at.equals(start)) {
            Move move = cameFrom.get(at);
            if (move == null) {
                return new Route(List.of(), false, visited, exhausted, clipped);
            }

            moves.add(move);
            at = move.from();
        }

        Collections.reverse(moves);
        return new Route(moves, reached, visited, exhausted, clipped);
    }

    private static boolean underwater(BlockGetter level, BlockPos feet) {
        return level.getFluidState(feet.above()).is(FluidTags.WATER);
    }

    private static Boolean opens(Snapshot snapshot, BlockGetter here, BlockPos pos) {
        int top = snapshot.top(pos.getX(), pos.getZ());
        return top == Integer.MIN_VALUE ? null : pos.getY() + (here.getFluidState(pos).isEmpty() ? 0 : 1) >= top;
    }

    private static double heuristic(BlockPos from, BlockPos to, Moves.Body body) {
        return Math.sqrt(from.distSqr(to)) * body.walkCost();
    }

    public record Leap(BlockPos from, BlockPos to) {
    }

    public static final class Search {
        private final BlockGetter level;
        private final BlockPos start;
        private final BlockPos goal;
        private final Moves.Body body;
        private final Router.Watcher watcher;
        private final Map<BlockPos, Double> best = new HashMap<>();
        private final Map<BlockPos, Move> cameFrom = new HashMap<>();
        private final Set<BlockPos> done = new HashSet<>();
        private final Map<BlockPos, Set<BlockPos>> carved = new HashMap<>();
        private final Map<BlockPos, Set<BlockPos>> laid = new HashMap<>();
        private final Map<BlockPos, Set<BlockPos>> drained = new HashMap<>();
        private final PriorityQueue<Router.Step> queue = new PriorityQueue<>(Comparator.comparingDouble(Router.Step::estimate));
        private final List<Move> moves = new ArrayList<>(12);
        private final List<BlockPos> cells = new ArrayList<>(4);
        private BlockPos closest;
        private double closestDistance = Double.MAX_VALUE;
        private final BlockPos[] aim = new BlockPos[Router.GREED.length];
        private final double[] aimScore = new double[Router.GREED.length];
        private final BlockPos[] aimAny = new BlockPos[Router.GREED.length];
        private final double[] aimAnyScore = new double[Router.GREED.length];
        private BlockPos closestAny;
        private double closestAnyDistance = Double.MAX_VALUE;
        private final boolean alongGround;
        private int radiusAlongTop = -2;
        private int visited;
        private int clipped;
        private int nodes = 10000;
        private Set<BlockPos> sticky = Set.of();
        private double stickyOff = 1.0;
        private Set<Router.Leap> avoid = Set.of();
        private final Heat heat;
        private static final double LONG_LEAP = 2.5;
        private boolean reached;
        private boolean over;
        private double pull = 1.0;
        private Moves.Body spent;

        private boolean deepGap(BlockGetter here, Move move) {
            BlockPos from = move.from();
            BlockPos to = move.to();
            double dx = to.getX() - from.getX();
            double dz = to.getZ() - from.getZ();
            if (Math.sqrt(dx * dx + dz * dz) < 2.5) {
                return false;
            }

            int steps = (int)Math.ceil(Math.sqrt(dx * dx + dz * dz) * 2.0);
            int y = Math.max(from.getY(), to.getY());

            for (int i = 1; i < steps; i++) {
                double t = (double)i / steps;
                BlockPos cell = BlockPos.containing(from.getX() + 0.5 + dx * t, y, from.getZ() + 0.5 + dz * t);
                if ((cell.getX() != from.getX() || cell.getZ() != from.getZ()) && (cell.getX() != to.getX() || cell.getZ() != to.getZ())) {
                    boolean bottom = false;

                    for (int d = 1; d <= 4 && !bottom; d++) {
                        BlockPos under = cell.below(d);
                        bottom = !here.getBlockState(under).getCollisionShape(here, under).isEmpty() || Terrain.wet(here, under);
                    }

                    if (!bottom) {
                        return true;
                    }
                }
            }

            return false;
        }

        private double overHeat(Move move) {
            if (move.kind() != Move.Kind.JUMP && move.kind() != Move.Kind.DROP) {
                return 0.0;
            }

            BlockPos from = move.from();
            BlockPos to = move.to();
            double dx = to.getX() - from.getX();
            double dz = to.getZ() - from.getZ();
            int steps = (int)Math.ceil(Math.sqrt(dx * dx + dz * dz) * 2.0);
            int y = Math.max(from.getY(), to.getY());
            BlockPos last = from;
            double sum = 0.0;

            for (int i = 1; i < steps; i++) {
                double t = (double)i / steps;
                BlockPos cell = BlockPos.containing(from.getX() + 0.5 + dx * t, y, from.getZ() + 0.5 + dz * t);
                if (!cell.equals(last) && !cell.equals(to) && (cell.getX() != from.getX() || cell.getZ() != from.getZ())) {
                    last = cell;
                    sum += this.heat.toll(cell, this.body.walkCost());
                }
            }

            return sum;
        }

        Search(BlockGetter level, BlockPos start, BlockPos goal, Moves.Body body, Router.Watcher watcher) {
            this.level = level;
            this.start = start;
            this.goal = goal;
            this.body = body;
            this.watcher = watcher;
            this.closest = start;
            this.closestAny = start;
            this.alongGround = Math.hypot(goal.getX() - start.getX(), goal.getZ() - start.getZ()) > 32.0;
            this.heat = Heat.of(level);
            if (start.equals(goal)) {
                this.over = true;
            } else {
                this.best.put(start, 0.0);
                this.carved.put(start, Set.of());
                this.laid.put(start, Set.of());
                this.drained.put(start, Set.of());
                this.queue.add(new Router.Step(start, Router.heuristic(start, goal, body)));
                Arrays.fill(this.aimScore, Double.MAX_VALUE);
                Arrays.fill(this.aimAnyScore, Double.MAX_VALUE);
            }
        }

        public Router.Search avoid(Set<Router.Leap> banned) {
            this.avoid = banned;
            return this;
        }

        public Router.Search sticky(Set<BlockPos> cells, double off) {
            this.sticky = cells;
            this.stickyOff = off;
            return this;
        }

        public Router.Search cap(int limit) {
            this.nodes = limit;
            return this;
        }

        public Router.Search pull(double weight) {
            this.pull = weight;
            return this;
        }

        public boolean done() {
            return this.over;
        }

        public boolean reached() {
            return this.reached;
        }

        public int visited() {
            return this.visited;
        }

        public boolean grind() {
            return this.run(false, 0L);
        }

        public boolean think(double millis) {
            return this.run(true, System.nanoTime() + (long)(millis * 1000000.0));
        }

        public boolean thinkUpTo(int cells) {
            if (this.over) {
                return true;
            }

            while (!this.queue.isEmpty() && this.visited < this.nodes && this.visited < cells) {
                if (this.open()) {
                    this.over = true;
                    this.reached = true;
                    return true;
                }
            }

            if (!this.queue.isEmpty() && this.visited < this.nodes) {
                return false;
            }

            this.over = true;
            return true;
        }

        private boolean run(boolean timed, long until) {
            if (this.over) {
                return true;
            }

            while (!this.queue.isEmpty() && this.visited < this.nodes) {
                if (timed && System.nanoTime() >= until) {
                    return false;
                }

                if (this.open()) {
                    this.over = true;
                    this.reached = true;
                    return true;
                }
            }

            this.over = true;
            return true;
        }

        private boolean open() {
            Router.Step step = this.queue.poll();
            if (!this.done.add(step.pos())) {
                return false;
            }

            this.visited++;
            if (this.watcher != null) {
                Double paidHere = this.best.get(step.pos());
                this.watcher.opened(step.pos(), paidHere == null ? 0.0 : paidHere);
            }

            if (step.pos().equals(this.goal)) {
                return true;
            }

            double distance = Math.sqrt(step.pos().distSqr(this.goal));
            Set<BlockPos> gone = this.carved.get(step.pos());
            Set<BlockPos> put = this.laid.get(step.pos());
            Set<BlockPos> dry = this.drained.get(step.pos());
            BlockGetter here = this.view(gone, put, dry);
            if (!Terrain.climbable(this.level, step.pos()) && !Router.underwater(here, step.pos())) {
                Double stands = this.alongGround ? this.best.get(step.pos()) : null;
                double nearest = this.alongGround
                    ? Math.hypot(step.pos().getX() - this.goal.getX(), step.pos().getZ() - this.goal.getZ()) + 1.0E-6 * (stands == null ? 0.0 : stands)
                    : distance;
                if (this.alongTop(here, step.pos())) {
                    if (nearest < this.closestDistance) {
                        this.closestDistance = nearest;
                        this.closest = step.pos();
                    }

                    this.aimAt(step.pos(), distance, this.aim, this.aimScore);
                }

                if (nearest < this.closestAnyDistance) {
                    this.closestAnyDistance = nearest;
                    this.closestAny = step.pos();
                }

                this.aimAt(step.pos(), distance, this.aimAny, this.aimAnyScore);
            }

            if (!this.start.closerThan(step.pos(), 512.0)) {
                this.clipped++;
                return false;
            }

            Moves.Body body = put.size() >= this.body.laying().stock() ? this.spent() : this.body;
            this.moves.clear();
            Moves.from(here, step.pos(), body, this.moves);
            double paid = this.best.get(step.pos());

            for (Move move : this.moves) {
                this.relax(here, gone, put, dry, move, paid);
            }

            return false;
        }

        private Moves.Body spent() {
            if (this.spent == null) {
                this.spent = this.body.laying(Moves.Laying.NO);
            }

            return this.spent;
        }

        public void pending(Set<BlockPos> gone, Set<BlockPos> put) {
            this.pending(gone, put, Set.of());
        }

        public void pending(Set<BlockPos> gone, Set<BlockPos> put, Set<BlockPos> dry) {
            this.carved.put(this.start, Set.copyOf(gone));
            this.laid.put(this.start, Set.copyOf(put));
            this.drained.put(this.start, Set.copyOf(dry));
        }

        private BlockGetter view(Set<BlockPos> gone, Set<BlockPos> put, Set<BlockPos> dry) {
            if (gone.isEmpty() && put.isEmpty() && dry.isEmpty()) {
                return this.level;
            }

            BlockState brick = this.body.laying().state();
            return new Carved(this.level, gone, put, brick != null ? brick : Blocks.DIRT.defaultBlockState(), dry);
        }

        private void relax(BlockGetter here, Set<BlockPos> gone, Set<BlockPos> put, Set<BlockPos> dry, Move move, double paid) {
            if (!this.done.contains(move.to())) {
                if (!this.body.laying().careful() || Moves.placed(move) == null || this.heat.body(move.to()) > 3) {
                    if (!this.body.laying().careful()
                        || move.kind() != Move.Kind.JUMP && move.kind() != Move.Kind.DROP
                        || put == null
                        || !put.contains(move.from().below())) {
                        if (!this.body.laying().careful() || move.kind() != Move.Kind.JUMP || !this.deepGap(here, move)) {
                            if (this.avoid.isEmpty() || !this.avoid.contains(new Router.Leap(move.from(), move.to()))) {
                                double cost = paid
                                    + move.cost() * (this.sticky.contains(move.to()) ? this.stickyOff : 1.0)
                                    + this.heat.toll(move.to(), this.body.walkCost())
                                    + this.body.danger().toll(move.to(), this.body.walkCost())
                                    + this.overHeat(move);
                                Double known = this.best.get(move.to());
                                if (known == null || !(known <= cost)) {
                                    Set<BlockPos> after = gone;
                                    List<BlockPos> broken;
                                    if (move.kind() != Move.Kind.JUMP && move.kind() != Move.Kind.DROP && move.kind() != Move.Kind.DRY_SHAFT) {
                                        this.cells.clear();
                                        Moves.broken(here, move.from(), move.to(), this.body.height(), this.body.width(), move.kind(), this.cells);
                                        broken = this.cells;
                                    } else {
                                        broken = move.breaks();
                                    }

                                    if (!broken.isEmpty()) {
                                        Set<BlockPos> bigger = new HashSet<>(gone);

                                        for (BlockPos cell : broken) {
                                            bigger.add(cell.immutable());
                                        }

                                        after = bigger;
                                    }

                                    Set<BlockPos> afterLaid = put;
                                    BlockPos brick = Moves.placed(move);
                                    if (brick != null) {
                                        Set<BlockPos> bigger = new HashSet<>(put);
                                        bigger.add(brick.immutable());
                                        afterLaid = bigger;
                                    }

                                    Set<BlockPos> afterDry = dry;
                                    if (move.kind() == Move.Kind.DRY_SHAFT) {
                                        Set<BlockPos> bigger = new HashSet<>(afterLaid);
                                        bigger.addAll(Moves.shaftWalls(here, move.from()));
                                        afterLaid = bigger;
                                        Set<BlockPos> drier = new HashSet<>(dry);
                                        drier.add(move.from().immutable());
                                        drier.add(move.from().above().immutable());
                                        afterDry = drier;
                                    }

                                    if (after.isEmpty() && afterLaid.isEmpty() && afterDry.isEmpty()
                                        || Terrain.standable(this.view(after, afterLaid, afterDry), move.to(), this.body.height())) {
                                        this.best.put(move.to(), cost);
                                        this.cameFrom.put(move.to(), move);
                                        this.carved.put(move.to(), after);
                                        this.laid.put(move.to(), afterLaid);
                                        this.drained.put(move.to(), afterDry);
                                        this.queue.add(new Router.Step(move.to(), cost + Router.heuristic(move.to(), this.goal, this.body) * this.pull));
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        public String candidates() {
            StringBuilder said = new StringBuilder();

            for (int i = 0; i < Router.GREED.length; i++) {
                if (this.aim[i] != null) {
                    if (said.length() > 0) {
                        said.append(" · ");
                    }

                    said.append(String.format(Locale.ROOT, "%.1f→%s %.0f", Router.GREED[i], this.aim[i].toShortString(), this.aimScore[i]));
                }
            }

            return said.length() == 0 ? "нет" : said.toString();
        }

        private void aimAt(BlockPos pos, double distance, BlockPos[] aim, double[] aimScore) {
            double paid = this.best.get(pos);
            double left = distance * this.body.walkCost();

            for (int i = 0; i < Router.GREED.length; i++) {
                double score = paid + Router.GREED[i] * left;
                if (score < aimScore[i]) {
                    aimScore[i] = score;
                    aim[i] = pos;
                }
            }
        }

        private boolean alongTop(BlockGetter here, BlockPos pos) {
            if (!(this.level instanceof Snapshot snapshot)) {
                return true;
            } else {
                if (this.radiusAlongTop == -2) {
                    this.radiusAlongTop = Router.opens(snapshot, this.level, this.goal) == Boolean.FALSE ? 30 : 200;
                }

                long dx = pos.getX() - this.goal.getX();
                long dz = pos.getZ() - this.goal.getZ();
                if (dx * dx + dz * dz <= (long)this.radiusAlongTop * this.radiusAlongTop) {
                    return true;
                }

                Boolean opens = Router.opens(snapshot, here, pos);
                return opens == null || opens;
            }
        }

        public Route aiming() {
            if (this.reached) {
                return this.route();
            }

            for (BlockPos[] ends : new BlockPos[][]{this.aim, this.aimAny}) {
                for (int i = 0; i < Router.GREED.length; i++) {
                    if (ends[i] != null && !(Math.sqrt(ends[i].distSqr(this.start)) <= 5.0)) {
                        return Router.build(this.cameFrom, this.start, ends[i], false, this.visited, this.queue.isEmpty(), this.clipped);
                    }
                }
            }

            return new Route(List.of(), false, this.visited, this.queue.isEmpty(), this.clipped);
        }

        public Route route() {
            if (this.start.equals(this.goal)) {
                return Route.NONE;
            }

            BlockPos end = this.reached ? this.goal : (this.closest.equals(this.start) ? this.closestAny : this.closest);
            return Router.build(this.cameFrom, this.start, end, this.reached, this.visited, this.queue.isEmpty(), this.clipped);
        }
    }

    private record Step(BlockPos pos, double estimate) {
    }

    public interface Watcher {
        void opened(BlockPos var1, double var2);
    }
}
