package net.donila.friend.move;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;

public record Route(List<Move> moves, boolean reached, int visited, boolean exhausted, int clipped) {
    public static final Route NONE = new Route(List.of(), false, 0, false, 0);

    public String why() {
        if (this.reached) {
            return "дошёл";
        } else if (this.clipped > 0) {
            return "уперся в предел разбега (" + this.clipped + " клеток за краем)";
        } else {
            return this.exhausted ? "обшарил всё достижимое — дороги правда нет" : "кончился лимит работы (" + this.visited + " клеток)";
        }
    }

    public Route splice(Route tail, int from) {
        List<Move> together = new ArrayList<>(this.moves.size() + Math.max(0, tail.size() - from));
        together.addAll(this.moves);

        for (int i = from; i < tail.size(); i++) {
            together.add(tail.move(i));
        }

        return new Route(List.copyOf(together), tail.reached(), this.visited, this.exhausted, this.clipped);
    }

    public boolean isEmpty() {
        return this.moves.isEmpty();
    }

    public int size() {
        return this.moves.size();
    }

    public Move move(int index) {
        return this.moves.get(index);
    }

    public BlockPos target(int index) {
        return this.moves.get(index).to();
    }

    public List<BlockPos> positions() {
        List<BlockPos> points = new ArrayList<>(this.moves.size() + 1);
        if (!this.moves.isEmpty()) {
            points.add(this.moves.get(0).from());
        }

        for (Move move : this.moves) {
            points.add(move.to());
        }

        return points;
    }

    public double cost() {
        double total = 0.0;

        for (Move move : this.moves) {
            total += move.cost();
        }

        return total;
    }
}
