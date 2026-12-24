package net.donila.friend.shim;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** 1.16.5: World.getBlockCollisions(Entity, Box) нет в yarn build.10 — собираем collision shapes вручную. */
public final class Collisions {
    private Collisions() {}

    public static Iterable<VoxelShape> blockShapes(World world, Entity entity, Box box) {
        List<VoxelShape> shapes = new ArrayList<>();
        for (BlockPos pos : BlockPos.iterate((int) box.minX, (int) box.minY, (int) box.minZ, (int) box.maxX, (int) box.maxY, (int) box.maxZ)) {
            VoxelShape shape = world.getBlockState(pos).getCollisionShape((BlockView) world, pos, net.minecraft.block.ShapeContext.of(entity));
            if (!shape.isEmpty()) {
                shapes.add(shape.offset(pos.getX(), pos.getY(), pos.getZ()));
            }
        }
        return shapes;
    }
}