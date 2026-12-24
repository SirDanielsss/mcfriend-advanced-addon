package net.donila.friend.move;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public record Danger(List<Vec3> where) implements Hazard {
    public static final Danger NONE = new Danger(List.of());
    public static final double RADIUS = 16.0;
    static final double BEHIND_BLOCK = 2.0;

    public boolean exists() {
        return !this.where.isEmpty();
    }

    private double nearest(BlockPos feet) {
        double better = Double.MAX_VALUE;

        for (Vec3 z2 : this.where) {
            double d3 = Math.hypot(feet.getX() + 0.5 - z2.x, feet.getZ() + 0.5 - z2.z);
            if (d3 < better) {
                better = d3;
            }
        }

        return better;
    }

    public double far(BlockPos feet) {
        return this.nearest(feet);
    }

    @Override
    public int body(BlockPos feet) {
        double d3 = this.nearest(feet);
        return d3 >= 2.147483647E9 ? Integer.MAX_VALUE : (int)Math.floor(d3);
    }

    @Override
    public double toll(BlockPos feet, double walkCost) {
        if (this.where.isEmpty()) {
            return 0.0;
        }

        double d3 = this.nearest(feet);
        return d3 >= 16.0 ? 0.0 : (16.0 - d3) * 2.0 * walkCost;
    }
}
