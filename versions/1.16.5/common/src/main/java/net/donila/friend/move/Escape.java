/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.move;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;
import net.donila.friend.move.Carved;
import net.donila.friend.move.Hazard;
import net.donila.friend.move.Heat;
import net.donila.friend.move.Move;
import net.donila.friend.move.Moves;
import net.donila.friend.move.Route;
import net.donila.friend.move.Router;
import net.donila.friend.move.Terrain;
import net.minecraft.block.Blocks;
import net.minecraft.fluid.FluidState;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;

public final class Escape {
    private static final int NODES = 800;
    private static final int RADIUS = 10;

    private Escape() {
    }

    public static Route find(BlockView level, BlockPos start, Moves.Body body, Heat heat) {
        return Escape.find(level, start, body, heat, 5);
    }

    public static Route find(BlockView level, BlockPos start, Moves.Body body, Hazard heat, int enough) {
        return Escape.find(level, start, body, heat, enough, 10, 800);
    }

    public static Route find(BlockView level, BlockPos start, Moves.Body body, Hazard heat, int enough, int radius, int cell2) {
        return Escape.find(level, start, body, heat, enough, radius, cell2, Set.of());
    }

    public static Hazard danger(final BlockView level) {
        return new Hazard(){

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
                }
                return levelHere == 1 ? 5.0 * walkCost : 0.0;
            }
        };
    }

    public static Route find(BlockView level, BlockPos start, Moves.Body body, Hazard heat, int enough, int radius, int cell2, Set<Router.Leap> cannot) {
        Moves.Body light = new Moves.Body(body.walkCost(), body.stepHeight(), body.height(), false, body.width(), body.honest(), body.airKeep(), Moves.Digging.NO, Moves.Laying.NO, false);
        HashSet<BlockPos> carved = new HashSet<BlockPos>();
        boolean hot = false;
        for (BlockPos cell : List.of(start, start.up())) {
            boolean burns = Terrain.burning(level, cell) || level.getBlockState(cell).isOf(Blocks.FIRE) || level.getBlockState(cell).isOf(Blocks.SOUL_FIRE) || Terrain.litCampfire(level.getBlockState(cell));
            if (burns) {
                hot = true;
            }
            if (burns || Terrain.wounded(level, cell)) {
                carved.add(cell.toImmutable());
            }
        }
        if (hot) {
            for (BlockPos cell : BlockPos.iterate((BlockPos)start.add(-3, -1, -3), (BlockPos)start.add(3, 2, 3))) {
                FluidState fluid = level.getFluidState(cell);
                boolean flowing = fluid.isIn(FluidTags.LAVA) && !fluid.isStill();
                if (!flowing && !level.getBlockState(cell).isOf(Blocks.FIRE) && !level.getBlockState(cell).isOf(Blocks.SOUL_FIRE)) continue;
                carved.add(cell.toImmutable());
            }
        }
        if (!carved.isEmpty()) {
            level = new Carved(level, carved);
        }
        PriorityQueue<Node> open = new PriorityQueue<Node>(Comparator.comparingDouble(Node::cost));
        HashMap<BlockPos, Double> best = new HashMap<BlockPos, Double>();
        ArrayList<Move> moves = new ArrayList<Move>(16);
        Node first = new Node(start, 0.0, null, null);
        open.add(first);
        best.put(start, 0.0);
        int startHeat = heat.body(start);
        Node warmer = null;
        int warmerHeat = startHeat;
        int visited = 0;
        while (!open.isEmpty() && visited < cell2) {
            Node node = open.poll();
            if (node.cost() > (Double)best.get(node.pos())) continue;
            ++visited;
            int here = heat.body(node.pos());
            if (node != first && here >= enough) {
                return Escape.route(node, visited);
            }
            if (node != first && here > warmerHeat) {
                warmer = node;
                warmerHeat = here;
            }
            moves.clear();
            Moves.from(level, node.pos(), light, moves);
            for (Move move : moves) {
                if (move.kind() == Move.Kind.JUMP || move.kind() == Move.Kind.DROP || !cannot.isEmpty() && cannot.contains(new Router.Leap(move.from(), move.to())) || !start.isWithinDistance((Vec3i)move.to(), (double)radius)) continue;
                double cost = node.cost() + move.cost() + heat.toll(move.to(), light.walkCost());
                Double known = (Double)best.get(move.to());
                if (known != null && known <= cost) continue;
                best.put(move.to(), cost);
                open.add(new Node(move.to(), cost, node, move));
            }
        }
        return warmer == null ? Route.NONE : Escape.route(warmer, visited);
    }

    private static Route route(Node end, int visited) {
        ArrayList<Move> moves = new ArrayList<Move>();
        Node node = end;
        while (node.move() != null) {
            moves.add(node.move());
            node = node.parent();
        }
        Collections.reverse(moves);
        return new Route(moves, true, visited, false, 0);
    }

    private record Node(BlockPos pos, double cost, Node parent, Move move) {
    }
}

