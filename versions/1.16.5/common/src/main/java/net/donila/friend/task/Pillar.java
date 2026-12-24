/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Burrow;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

final class Pillar {
    static final int ABOVE_ZOMBIE = 3;
    static final int NOT_HIGHER = 5;
    static final int PUT_UNDER = 12;
    static final int PAUSE = 4;
    static final int NOT_ON_PREP_GROUND = 20;
    static final double ON_PREP_PILLAR = 0.8;
    final BlockPos lower;
    final int height;
    final List<BlockPos> block2 = new ArrayList<BlockPos>();
    boolean willSay;
    private BlockPos jumpWith;
    private long jumpIn;
    private long pauseTo;
    private int notOnPrepGround;

    private Pillar(BlockPos lower, int height) {
        this.lower = lower.toImmutable();
        this.height = height;
    }

    static Pillar under(BoryaEntity who, ServerWorld world3, MobEntity offFrom) {
        if (who.isTouchingWater() || who.isInLava()) {
            return null;
        }
        BlockPos lower = who.getBlockPos();
        for (int i = 0; i < 3 && world3.getBlockState(lower.down()).getCollisionShape((BlockView)world3, lower.down()).isEmpty(); ++i) {
            lower = lower.down();
        }
        double angry = Math.max(offFrom.getY(), Pillar.stair(world3, lower, offFrom));
        int height = Math.max(3, MathHelper.ceil((double)(angry + 3.0 - (double)lower.getY() - 0.01)));
        if (height > 5 || Burrow.block(who) < height) {
            return null;
        }
        BlockState inFeet = world3.getBlockState(lower);
        if (!inFeet.isAir() && !inFeet.getMaterial().isReplaceable()) {
            return null;
        }
        int growth = MathHelper.ceil((float)who.getHeight());
        for (int i = 1; i <= height + growth; ++i) {
            BlockPos above = lower.up(i);
            if (world3.getBlockState(above).getCollisionShape((BlockView)world3, above).isEmpty()) continue;
            return null;
        }
        return new Pillar(lower, height);
    }

    static Pillar up(BoryaEntity who, ServerWorld world3, int height) {
        if (who.isTouchingWater() || who.isInLava() || height <= 0 || Burrow.block(who) < height) {
            return null;
        }
        BlockPos lower = who.getBlockPos();
        BlockState inFeet = world3.getBlockState(lower);
        if (!inFeet.isAir() && !inFeet.getMaterial().isReplaceable()) {
            return null;
        }
        int growth = MathHelper.ceil((float)who.getHeight());
        for (int i = 1; i <= height + growth; ++i) {
            BlockPos above = lower.up(i);
            if (world3.getBlockState(above).getCollisionShape((BlockView)world3, above).isEmpty()) continue;
            return null;
        }
        return new Pillar(lower, height);
    }

    static double stair(ServerWorld world3, BlockPos lower, MobEntity offFrom) {
        int growth = Math.max(1, MathHelper.ceil((float)offFrom.getHeight()));
        double top = Double.NEGATIVE_INFINITY;
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dz = -1; dz <= 1; ++dz) {
                BlockPos block;
                VoxelShape form;
                if (dx == 0 && dz == 0 || (form = world3.getBlockState(block = lower.add(dx, 0, dz)).getCollisionShape((BlockView)world3, block)).isEmpty() || form.getMax(Direction.Axis.Y) > 1.0) continue;
                boolean gettingUp = true;
                for (int i = 1; i <= growth && gettingUp; ++i) {
                    BlockPos above = block.up(i);
                    gettingUp = world3.getBlockState(above).getCollisionShape((BlockView)world3, above).isEmpty();
                }
                if (!gettingUp) continue;
                top = Math.max(top, (double)block.getY() + form.getMax(Direction.Axis.Y));
            }
        }
        return top;
    }

    boolean ready() {
        return this.block2.size() >= this.height && this.jumpWith == null;
    }

    boolean onPrepPillar2(BoryaEntity who) {
        double dx = who.getX() - ((double)this.lower.getX() + 0.5);
        double dz = who.getZ() - ((double)this.lower.getZ() + 0.5);
        double above = who.getY() - (double)this.lower.getY();
        return dx * dx + dz * dz <= 0.6400000000000001 && above >= -0.1 && above <= (double)this.block2.size() + 1.5;
    }

    void hold(BoryaEntity who) {
        Vec3d v = who.getVelocity();
        who.setVelocity(0.0, v.y, 0.0);
        who.refreshPositionAndAngles((double)this.lower.getX() + 0.5, who.getY(), (double)this.lower.getZ() + 0.5, who.getYaw(0.0f), who.getPitch(0.0f));
    }

    boolean building3(BoryaEntity who, ServerWorld world3) {
        long now2 = world3.getTime();
        if (this.jumpWith != null) {
            return this.jump(who, world3, now2);
        }
        this.hold(who);
        if (now2 < this.pauseTo || !who.isOnGround() && this.notOnPrepGround++ < 20) {
            return true;
        }
        this.notOnPrepGround = 0;
        BlockPos feet = who.getBlockPos();
        int growth = MathHelper.ceil((float)who.getHeight());
        for (int i = 1; i <= growth; ++i) {
            BlockPos above = feet.up(i);
            if (world3.getBlockState(above).getCollisionShape((BlockView)world3, above).isEmpty()) continue;
            McFriend.LOGGER.info("Боря: столб от зомби — над головой {}", world3.getBlockState(above).getBlock());
            return false;
        }
        if (Burrow.block(who) == 0) {
            McFriend.LOGGER.info("Боря: столб от зомби — блоки кончились на {}", this.block2.size());
            return false;
        }
        who.stop();
        who.getJumpControl().setActive();
        this.jumpWith = feet.toImmutable();
        this.jumpIn = now2;
        return true;
    }

    private boolean jump(BoryaEntity who, ServerWorld world3, long now2) {
        boolean higher;
        BlockPos cell = this.jumpWith;
        Vec3d v = who.getVelocity();
        who.setVelocity(0.0, v.y, 0.0);
        who.refreshPositionAndAngles((double)cell.getX() + 0.5, who.getY(), (double)cell.getZ() + 0.5, who.getYaw(0.0f), who.getPitch(0.0f));
        boolean bl = higher = who.getY() >= (double)cell.getY() + 1.0;
        if (!higher && now2 - this.jumpIn <= 12L) {
            return true;
        }
        this.jumpWith = null;
        BlockState inFeet = world3.getBlockState(cell);
        if (!inFeet.isAir() && inFeet.getMaterial().isReplaceable()) {
            world3.breakBlock(cell, false, (Entity)who);
        }
        if (!world3.getBlockState(cell).isAir() || !Burrow.setDown2(who, world3, cell)) {
            McFriend.LOGGER.info("Боря: столб от зомби — не поставил в {} ({})", cell.toShortString(), world3.getBlockState(cell).getBlock());
            return false;
        }
        this.block2.add(cell.toImmutable());
        McFriend.LOGGER.info("Боря: столб от зомби — блок {} из {} в {} ({})", new Object[]{this.block2.size(), this.height, cell.toShortString(), higher ? "в прыжке" : "подставил"});
        if (!higher) {
            who.refreshPositionAndAngles((double)cell.getX() + 0.5, (double)cell.getY() + 1.0, (double)cell.getZ() + 0.5, who.getYaw(0.0f), who.getPitch(0.0f));
        }
        this.pauseTo = now2 + 4L;
        return true;
    }

    boolean takesApart(BoryaEntity who, ServerWorld world3) {
        this.block2.removeIf(b -> world3.getBlockState(b).isAir());
        if (this.block2.isEmpty()) {
            return true;
        }
        if (!who.isOnGround()) {
            return false;
        }
        BlockPos under = who.getBlockPos().down();
        int i = this.block2.indexOf(under);
        if (i < 0) {
            McFriend.LOGGER.info("Боря: столб от зомби — стою не на нём, {} блоков осталось", this.block2.size());
            this.block2.clear();
            return true;
        }
        this.hold(who);
        if (Burrow.diggingOut(who, world3, under, this)) {
            this.block2.remove(i);
        }
        double turns = Math.toRadians(who.getHeadYaw());
        who.eyes().feet(new Vec3d((double)under.getX() + 0.5 - Math.sin(turns) * 0.35, (double)under.getY() + 1.0, (double)under.getZ() + 0.5 + Math.cos(turns) * 0.35), true);
        return this.block2.isEmpty();
    }
}

