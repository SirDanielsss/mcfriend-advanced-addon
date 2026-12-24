package net.minecraft.world.event;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** 1.16.5 compatibility shim for the 1.17+ position source API. */
public class EntityPositionSource implements PositionSource {
    private final Entity entity;
    private final float yOffset;

    public EntityPositionSource(Entity entity, float yOffset) {
        this.entity = entity;
        this.yOffset = yOffset;
    }

    @Override
    public Vec3d getPos(World world) {
        return this.entity.getPos().add(0.0, this.yOffset, 0.0);
    }

    public Entity sourceEntity() {
        return this.entity;
    }
}
