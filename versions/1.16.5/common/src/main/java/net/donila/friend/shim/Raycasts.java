package net.donila.friend.shim;

import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;

/**
 * 1.16.5: generic BlockView.raycast(Vec3d, Vec3d, Entity, BiFunction, Function) (1.19+) нет.
 * DDA-обход вокселей как в vanilla raycast: blockHit возвращает null чтобы продолжить,
 * non-null чтобы остановиться; miss — значение если луч ничего не задел.
 */
public final class Raycasts {
    private Raycasts() {}

    public static <T> T traverse(BlockView world, Vec3d from, Vec3d to, Entity entity,
                                 BiFunction<ShapeContext, BlockPos, T> blockHit, Function<ShapeContext, T> miss) {
        ShapeContext ctx = ShapeContext.of(entity);
        if (from.equals(to)) {
            return miss.apply(ctx);
        }
        int x = MathHelper.floor(from.x);
        int y = MathHelper.floor(from.y);
        int z = MathHelper.floor(from.z);
        BlockPos.Mutable pos = new BlockPos.Mutable(x, y, z);
        T first = blockHit.apply(ctx, pos);
        if (first != null) {
            return first;
        }
        double dx = to.x - from.x;
        double dy = to.y - from.y;
        double dz = to.z - from.z;
        int sx = (int) Math.signum(dx);
        int sy = (int) Math.signum(dy);
        int sz = (int) Math.signum(dz);
        double stepX = sx == 0 ? Double.MAX_VALUE : (double) sx / dx;
        double stepY = sy == 0 ? Double.MAX_VALUE : (double) sy / dy;
        double stepZ = sz == 0 ? Double.MAX_VALUE : (double) sz / dz;
        double nextX = stepX * (sx > 0 ? 1.0 - MathHelper.fractionalPart(from.x) : MathHelper.fractionalPart(from.x));
        double nextY = stepY * (sy > 0 ? 1.0 - MathHelper.fractionalPart(from.y) : MathHelper.fractionalPart(from.y));
        double nextZ = stepZ * (sz > 0 ? 1.0 - MathHelper.fractionalPart(from.z) : MathHelper.fractionalPart(from.z));
        T result;
        do {
            if (nextX > 1.0 && nextY > 1.0 && nextZ > 1.0) {
                return miss.apply(ctx);
            }
            if (nextX < nextY) {
                if (nextX < nextZ) {
                    x += sx;
                    nextX += stepX;
                } else {
                    z += sz;
                    nextZ += stepZ;
                }
            } else if (nextY < nextZ) {
                y += sy;
                nextY += stepY;
            } else {
                z += sz;
                nextZ += stepZ;
            }
            pos.set(x, y, z);
            result = blockHit.apply(ctx, pos);
        } while (result == null);
        return result;
    }
}