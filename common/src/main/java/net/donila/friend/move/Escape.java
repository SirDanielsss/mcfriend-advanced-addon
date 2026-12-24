package net.donila.friend.move;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.FluidState;

public final class Escape {
    private static final int NODES = 800;
    private static final int RADIUS = 10;

    private Escape() {
    }

    public static Route find(BlockGetter level, BlockPos start, Moves.Body body, Heat heat) {
        return find(level, start, body, heat, 5);
    }

    public static Route find(BlockGetter level, BlockPos start, Moves.Body body, Hazard heat, int enough) {
        return find(level, start, body, heat, enough, 10, 800);
    }

    public static Route find(BlockGetter level, BlockPos start, Moves.Body body, Hazard heat, int enough, int radius, int cell2) {
        return find(level, start, body, heat, enough, radius, cell2, Set.of());
    }

    public static Hazard danger(BlockGetter level) {
        return new Hazard() {
            @Override
            public int body(BlockPos feet) {
                if (Terrain.painStands(level, feet)) {
                    return 0;
                }

                return Terrain.byThorns(level, feet) ? 1 : 2;
            }

            @Override
            public double toll(BlockPos feet, double walkCost) {
                int levelHere = this.body(feet);
                if (levelHere == 0) {
                    return 100.0 * walkCost;
                } else {
                    return levelHere == 1 ? 5.0 * walkCost : 0.0;
                }
            }
        };
    }

    public static Route find(BlockGetter level, BlockPos start, Moves.Body body, Hazard heat, int enough, int radius, int cell2, Set<Router.Leap> cannot) {
        Moves.Body light = new Moves.Body(
            body.walkCost(), body.stepHeight(), body.height(), false, body.width(), body.honest(), body.airKeep(), Moves.Digging.NO, Moves.Laying.NO, false
        );
        Set<BlockPos> carved = new HashSet<>();
        boolean hot = false;

        for (BlockPos cell : List.of(start, start.above())) {
            boolean burns = Terrain.burning(level, cell)
                || Terrain.state(level, cell).is(Blocks.FIRE)
                || Terrain.state(level, cell).is(Blocks.SOUL_FIRE)
                || Terrain.litCampfire(Terrain.state(level, cell));
            if (burns) {
                hot = true;
            }
            if (burns || Terrain.wounded(level, cell)) {
                carved.add(cell.immutable());
            }
        }

        if (hot) {
            for (BlockPos cell : BlockPos.betweenClosed(start.offset(-3, -1, -3), start.offset(3, 2, 3))) {
                FluidState fluid = Terrain.fluid(level, cell);
                boolean flowing = fluid.is(FluidTags.LAVA) && !fluid.isSource();
                if (flowing || Terrain.state(level, cell).is(Blocks.FIRE) || Terrain.state(level, cell).is(Blocks.SOUL_FIRE)) {
                    carved.add(cell.immutable());
                }
            }
        }

        if (!carved.isEmpty()) {
            level = new Carved(level, carved);
        }

        PriorityQueue<Escape.Node> open = new PriorityQueue<>(Comparator.comparingDouble(Escape.Node::cost));
        Map<BlockPos, Double> best = new HashMap<>();
        List<Move> moves = new ArrayList<>(16);
        Escape.Node first = new Escape.Node(start, 0.0, null, null);
        open.add(first);
        best.put(start, 0.0);
        int startHeat = heat.body(start);
        Escape.Node warmer = null;
        int warmerHeat = startHeat;
        int visited = 0;

        while (!open.isEmpty() && visited < cell2) {
            Escape.Node node = open.poll();
            if (!(node.cost() > best.get(node.pos()))) {
                visited++;
                int here = heat.body(node.pos());
                if (node != first && here >= enough) {
                    return route(node, visited);
                }

                if (node != first && here > warmerHeat) {
                    warmer = node;
                    warmerHeat = here;
                }

                moves.clear();
                Moves.from(level, node.pos(), light, moves);

                for (Move move : moves) {
                    if (move.kind() != Move.Kind.JUMP
                        && move.kind() != Move.Kind.DROP
                        && (cannot.isEmpty() || !cannot.contains(new Router.Leap(move.from(), move.to())))
                        && start.closerThan(move.to(), radius)) {
                        double cost = node.cost() + move.cost() + heat.toll(move.to(), light.walkCost());
                        Double known = best.get(move.to());
                        if (known == null || !(known <= cost)) {
                            best.put(move.to(), cost);
                            open.add(new Escape.Node(move.to(), cost, node, move));
                        }
                    }
                }
            }
        }

        return warmer == null ? Route.NONE : route(warmer, visited);
    }

    private static Route route(Escape.Node end, int visited) {
        List<Move> moves = new ArrayList<>();

        for (Escape.Node node = end; node.move() != null; node = node.parent()) {
            moves.add(node.move());
        }

        Collections.reverse(moves);
        return new Route(moves, true, visited, false, 0);
    }

    private record Node(BlockPos pos, double cost, Escape.Node parent, Move move) {
    }
}
