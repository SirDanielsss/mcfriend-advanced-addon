/*
 * Decompiled with CFR 0.152.
 */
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
import net.donila.friend.move.Carved;
import net.donila.friend.move.Heat;
import net.donila.friend.move.Move;
import net.donila.friend.move.Moves;
import net.donila.friend.move.Route;
import net.donila.friend.move.Snapshot;
import net.donila.friend.move.Terrain;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;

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

    public static Route find(BlockView level, BlockPos start, BlockPos goal, Moves.Body body) {
        return Router.find(level, start, goal, body, null);
    }

    public static Route find(BlockView level, BlockPos start, BlockPos goal, Moves.Body body, Watcher watcher) {
        Search search = Router.begin(level, start, goal, body, watcher);
        search.grind();
        return search.route();
    }

    public static Search begin(BlockView level, BlockPos start, BlockPos goal, Moves.Body body) {
        return Router.begin(level, start, goal, body, null);
    }

    public static Search begin(BlockView level, BlockPos start, BlockPos goal, Moves.Body body, Watcher watcher) {
        return new Search(level, start, goal, body, watcher);
    }

    private static Route build(Map<BlockPos, Move> cameFrom, BlockPos start, BlockPos end, boolean reached, int visited, boolean exhausted, int clipped) {
        if (end.equals(start)) {
            return new Route(List.of(), reached, visited, exhausted, clipped);
        }
        ArrayList<Move> moves = new ArrayList<Move>();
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

    private static boolean underwater(BlockView level, BlockPos feet) {
        return level.getFluidState(feet.up()).isIn(FluidTags.WATER);
    }

    private static Boolean opens(Snapshot snapshot, BlockView here, BlockPos pos) {
        int top = snapshot.top(pos.getX(), pos.getZ());
        if (top == Integer.MIN_VALUE) {
            return null;
        }
        return pos.getY() + (here.getFluidState(pos).isEmpty() ? 0 : 1) >= top;
    }

    private static double heuristic(BlockPos from, BlockPos to, Moves.Body body) {
        return Math.sqrt(from.getSquaredDistance((Vec3i)to)) * body.walkCost();
    }

    public static interface Watcher {
        public void opened(BlockPos var1, double var2);
    }

    public static final class Search {
        private final BlockView level;
        private final BlockPos start;
        private final BlockPos goal;
        private final Moves.Body body;
        private final Watcher watcher;
        private final Map<BlockPos, Double> best = new HashMap<BlockPos, Double>();
        private final Map<BlockPos, Move> cameFrom = new HashMap<BlockPos, Move>();
        private final Set<BlockPos> done = new HashSet<BlockPos>();
        private final Map<BlockPos, Set<BlockPos>> carved = new HashMap<BlockPos, Set<BlockPos>>();
        private final Map<BlockPos, Set<BlockPos>> laid = new HashMap<BlockPos, Set<BlockPos>>();
        private final Map<BlockPos, Set<BlockPos>> drained = new HashMap<BlockPos, Set<BlockPos>>();
        private final PriorityQueue<Step> queue = new PriorityQueue<Step>(Comparator.comparingDouble(Step::estimate));
        private final List<Move> moves = new ArrayList<Move>(12);
        private final List<BlockPos> cells = new ArrayList<BlockPos>(4);
        private BlockPos closest;
        private double closestDistance = Double.MAX_VALUE;
        private final BlockPos[] aim = new BlockPos[GREED.length];
        private final double[] aimScore = new double[GREED.length];
        private final BlockPos[] aimAny = new BlockPos[GREED.length];
        private final double[] aimAnyScore = new double[GREED.length];
        private BlockPos closestAny;
        private double closestAnyDistance = Double.MAX_VALUE;
        private final boolean alongGround;
        private int radiusAlongTop = -2;
        private int visited;
        private int clipped;
        private int nodes = 10000;
        private Set<BlockPos> sticky = Set.of();
        private double stickyOff = 1.0;
        private Set<Leap> avoid = Set.of();
        private final Heat heat;
        private static final double LONG_LEAP = 2.5;
        private boolean reached;
        private boolean over;
        private double pull = 1.0;
        private Moves.Body spent;

        private boolean deepGap(BlockView here, Move move) {
            double dz;
            BlockPos from = move.from();
            BlockPos to = move.to();
            double dx = to.getX() - from.getX();
            if (Math.sqrt(dx * dx + (dz = (double)(to.getZ() - from.getZ())) * dz) < 2.5) {
                return false;
            }
            int steps = (int)Math.ceil(Math.sqrt(dx * dx + dz * dz) * 2.0);
            int y = Math.max(from.getY(), to.getY());
            for (int i = 1; i < steps; ++i) {
                double t = (double)i / (double)steps;
                BlockPos cell = new BlockPos((double)((double)from.getX() + 0.5 + dx * t), (double)y, (double)((double)from.getZ() + 0.5 + dz * t));
                if (cell.getX() == from.getX() && cell.getZ() == from.getZ() || cell.getX() == to.getX() && cell.getZ() == to.getZ()) continue;
                boolean bottom = false;
                for (int d = 1; d <= 4 && !bottom; ++d) {
                    BlockPos under = cell.down(d);
                    bottom = !here.getBlockState(under).getCollisionShape(here, under).isEmpty() || Terrain.wet(here, under);
                }
                if (bottom) continue;
                return true;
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
            for (int i = 1; i < steps; ++i) {
                double t = (double)i / (double)steps;
                BlockPos cell = new BlockPos((double)((double)from.getX() + 0.5 + dx * t), (double)y, (double)((double)from.getZ() + 0.5 + dz * t));
                if (cell.equals(last) || cell.equals(to) || cell.getX() == from.getX() && cell.getZ() == from.getZ()) continue;
                last = cell;
                sum += this.heat.toll(cell, this.body.walkCost());
            }
            return sum;
        }

        Search(BlockView level, BlockPos start, BlockPos goal, Moves.Body body, Watcher watcher) {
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
                return;
            }
            this.best.put(start, 0.0);
            this.carved.put(start, Set.of());
            this.laid.put(start, Set.of());
            this.drained.put(start, Set.of());
            this.queue.add(new Step(start, Router.heuristic(start, goal, body)));
            Arrays.fill(this.aimScore, Double.MAX_VALUE);
            Arrays.fill(this.aimAnyScore, Double.MAX_VALUE);
        }

        public Search avoid(Set<Leap> banned) {
            this.avoid = banned;
            return this;
        }

        public Search sticky(Set<BlockPos> cells, double off) {
            this.sticky = cells;
            this.stickyOff = off;
            return this;
        }

        public Search cap(int limit) {
            this.nodes = limit;
            return this;
        }

        public Search pull(double weight) {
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
                if (!this.open()) continue;
                this.over = true;
                this.reached = true;
                return true;
            }
            if (this.queue.isEmpty() || this.visited >= this.nodes) {
                this.over = true;
                return true;
            }
            return false;
        }

        private boolean run(boolean timed, long until) {
            if (this.over) {
                return true;
            }
            while (!this.queue.isEmpty() && this.visited < this.nodes) {
                if (timed && System.nanoTime() >= until) {
                    return false;
                }
                if (!this.open()) continue;
                this.over = true;
                this.reached = true;
                return true;
            }
            this.over = true;
            return true;
        }

        private boolean open() {
            Step step = this.queue.poll();
            if (!this.done.add(step.pos())) {
                return false;
            }
            ++this.visited;
            if (this.watcher != null) {
                Double paidHere = this.best.get(step.pos());
                this.watcher.opened(step.pos(), paidHere == null ? 0.0 : paidHere);
            }
            if (step.pos().equals(this.goal)) {
                return true;
            }
            double distance = Math.sqrt(step.pos().getSquaredDistance((Vec3i)this.goal));
            Set<BlockPos> gone = this.carved.get(step.pos());
            Set<BlockPos> put = this.laid.get(step.pos());
            Set<BlockPos> dry = this.drained.get(step.pos());
            BlockView here = this.view(gone, put, dry);
            if (!Terrain.climbable(this.level, step.pos()) && !Router.underwater(here, step.pos())) {
                double nearest;
                Double stands;
                Double d = stands = this.alongGround ? this.best.get(step.pos()) : null;
                nearest = this.alongGround ? Math.hypot(step.pos().getX() - this.goal.getX(), step.pos().getZ() - this.goal.getZ()) + 1.0E-6 * (stands == null ? 0.0 : stands) : distance;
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
            if (!this.start.isWithinDistance((Vec3i)step.pos(), 512.0)) {
                ++this.clipped;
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

        private BlockView view(Set<BlockPos> gone, Set<BlockPos> put, Set<BlockPos> dry) {
            if (gone.isEmpty() && put.isEmpty() && dry.isEmpty()) {
                return this.level;
            }
            BlockState brick = this.body.laying().state();
            return new Carved(this.level, gone, put, brick != null ? brick : Blocks.DIRT.getDefaultState(), dry);
        }

        private void relax(BlockView here, Set<BlockPos> gone, Set<BlockPos> put, Set<BlockPos> dry, Move move, double paid) {
            List<BlockPos> broken;
            if (this.done.contains(move.to())) {
                return;
            }
            if (this.body.laying().careful() && Moves.placed(move) != null && this.heat.body(move.to()) <= 3) {
                return;
            }
            if (this.body.laying().careful() && (move.kind() == Move.Kind.JUMP || move.kind() == Move.Kind.DROP) && put != null && put.contains(move.from().down())) {
                return;
            }
            if (this.body.laying().careful() && move.kind() == Move.Kind.JUMP && this.deepGap(here, move)) {
                return;
            }
            if (!this.avoid.isEmpty() && this.avoid.contains(new Leap(move.from(), move.to()))) {
                return;
            }
            double cost = paid + move.cost() * (this.sticky.contains(move.to()) ? this.stickyOff : 1.0) + this.heat.toll(move.to(), this.body.walkCost()) + this.body.danger().toll(move.to(), this.body.walkCost()) + this.overHeat(move);
            Double known = this.best.get(move.to());
            if (known != null && known <= cost) {
                return;
            }
            Set<BlockPos> after = gone;
            if (move.kind() == Move.Kind.JUMP || move.kind() == Move.Kind.DROP || move.kind() == Move.Kind.DRY_SHAFT) {
                broken = move.breaks();
            } else {
                this.cells.clear();
                Moves.broken(here, move.from(), move.to(), this.body.height(), this.body.width(), move.kind(), this.cells);
                broken = this.cells;
            }
            if (!broken.isEmpty()) {
                HashSet<BlockPos> bigger = new HashSet<BlockPos>(gone);
                for (BlockPos cell : broken) {
                    bigger.add(cell.toImmutable());
                }
                after = bigger;
            }
            Set<BlockPos> afterLaid = put;
            BlockPos brick = Moves.placed(move);
            if (brick != null) {
                HashSet<BlockPos> bigger = new HashSet<BlockPos>(put);
                bigger.add(brick.toImmutable());
                afterLaid = bigger;
            }
            Set<BlockPos> afterDry = dry;
            if (move.kind() == Move.Kind.DRY_SHAFT) {
                HashSet<BlockPos> bigger = new HashSet<BlockPos>(afterLaid);
                bigger.addAll(Moves.shaftWalls(here, move.from()));
                afterLaid = bigger;
                HashSet<BlockPos> drier = new HashSet<BlockPos>(dry);
                drier.add(move.from().toImmutable());
                drier.add(move.from().up().toImmutable());
                afterDry = drier;
            }
            if (!(after.isEmpty() && afterLaid.isEmpty() && afterDry.isEmpty() || Terrain.standable(this.view(after, afterLaid, afterDry), move.to(), this.body.height()))) {
                return;
            }
            this.best.put(move.to(), cost);
            this.cameFrom.put(move.to(), move);
            this.carved.put(move.to(), after);
            this.laid.put(move.to(), afterLaid);
            this.drained.put(move.to(), afterDry);
            this.queue.add(new Step(move.to(), cost + Router.heuristic(move.to(), this.goal, this.body) * this.pull));
        }

        public String candidates() {
            StringBuilder said = new StringBuilder();
            for (int i = 0; i < GREED.length; ++i) {
                if (this.aim[i] == null) continue;
                if (said.length() > 0) {
                    said.append(" · ");
                }
                said.append(String.format(Locale.ROOT, "%.1f→%s %.0f", GREED[i], this.aim[i].toShortString(), this.aimScore[i]));
            }
            return said.length() == 0 ? "нет" : said.toString();
        }

        private void aimAt(BlockPos pos, double distance, BlockPos[] aim, double[] aimScore) {
            double paid = this.best.get(pos);
            double left = distance * this.body.walkCost();
            for (int i = 0; i < GREED.length; ++i) {
                double score = paid + GREED[i] * left;
                if (!(score < aimScore[i])) continue;
                aimScore[i] = score;
                aim[i] = pos;
            }
        }

        private boolean alongTop(BlockView here, BlockPos pos) {
            long dz;
            long dx;
            BlockView blockView = this.level;
            if (!(blockView instanceof Snapshot)) {
                return true;
            }
            Snapshot snapshot = (Snapshot)blockView;
            if (this.radiusAlongTop == -2) {
                int n = this.radiusAlongTop = Router.opens(snapshot, this.level, this.goal) == Boolean.FALSE ? 30 : 200;
            }
            if ((dx = (long)(pos.getX() - this.goal.getX())) * dx + (dz = (long)(pos.getZ() - this.goal.getZ())) * dz <= (long)this.radiusAlongTop * (long)this.radiusAlongTop) {
                return true;
            }
            Boolean opens = Router.opens(snapshot, here, pos);
            return opens == null || opens != false;
        }

        public Route aiming() {
            if (this.reached) {
                return this.route();
            }
            for (BlockPos[] ends : new BlockPos[][]{this.aim, this.aimAny}) {
                for (int i = 0; i < GREED.length; ++i) {
                    if (ends[i] == null || Math.sqrt(ends[i].getSquaredDistance((Vec3i)this.start)) <= 5.0) continue;
                    return Router.build(this.cameFrom, this.start, ends[i], false, this.visited, this.queue.isEmpty(), this.clipped);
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

    public record Leap(BlockPos from, BlockPos to) {
    }
}

