/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.move;

import java.util.List;
import net.minecraft.util.math.BlockPos;

public record Move(BlockPos from, BlockPos to, double cost, Kind kind, List<BlockPos> breaks) {
    public Move(BlockPos from, BlockPos to, double cost, Kind kind) {
        this(from, to, cost, kind, List.of());
    }

    public Move breaking(List<BlockPos> cells) {
        return new Move(this.from, this.to, this.cost, this.kind, cells.isEmpty() ? List.of() : List.copyOf(cells));
    }

    public static enum Kind {
        WALK,
        DIAGONAL,
        ASCEND,
        DESCEND,
        JUMP,
        DROP,
        DIG,
        DOOR,
        SWIM,
        LADDER,
        BRIDGE,
        PILLAR,
        STEP_OUT,
        DRY_SHAFT;

    }
}

