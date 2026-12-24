package net.donila.friend.task;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

final class Pillar {
    static final int ABOVE_ZOMBIE = 3;
    static final int NOT_HIGHER = 5;
    static final int PUT_UNDER = 12;
    static final int PAUSE = 4;
    static final int NOT_ON_PREP_GROUND = 20;
    static final double ON_PREP_PILLAR = 0.8;
    final BlockPos lower;
    final int height;
    final List<BlockPos> block2 = new ArrayList<>();
    boolean willSay;
    private BlockPos jumpWith;
    private long jumpIn;
    private long pauseTo;
    private int notOnPrepGround;

    private Pillar(BlockPos lower, int height) {
        this.lower = lower.immutable();
        this.height = height;
    }

    static Pillar under(BoryaEntity who, ServerLevel world3, Mob offFrom) {
        if (!who.isInWater() && !who.isInLava()) {
            BlockPos lower = who.blockPosition();

            for (int i = 0; i < 3 && world3.getBlockState(lower.below()).getCollisionShape(world3, lower.below()).isEmpty(); i++) {
                lower = lower.below();
            }

            double angry = Math.max(offFrom.getY(), stair(world3, lower, offFrom));
            int height = Math.max(3, Mth.ceil(angry + 3.0 - lower.getY() - 0.01));
            if (height <= 5 && Burrow.block(who) >= height) {
                BlockState inFeet = world3.getBlockState(lower);
                if (!inFeet.isAir() && !inFeet.canBeReplaced()) {
                    return null;
                }

                int growth = Mth.ceil(who.getBbHeight());

                for (int i = 1; i <= height + growth; i++) {
                    BlockPos above = lower.above(i);
                    if (!world3.getBlockState(above).getCollisionShape(world3, above).isEmpty()) {
                        return null;
                    }
                }

                return new Pillar(lower, height);
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    static Pillar up(BoryaEntity who, ServerLevel world3, int height) {
        if (!who.isInWater() && !who.isInLava() && height > 0 && Burrow.block(who) >= height) {
            BlockPos lower = who.blockPosition();
            BlockState inFeet = world3.getBlockState(lower);
            if (!inFeet.isAir() && !inFeet.canBeReplaced()) {
                return null;
            }

            int growth = Mth.ceil(who.getBbHeight());

            for (int i = 1; i <= height + growth; i++) {
                BlockPos above = lower.above(i);
                if (!world3.getBlockState(above).getCollisionShape(world3, above).isEmpty()) {
                    return null;
                }
            }

            return new Pillar(lower, height);
        } else {
            return null;
        }
    }

    static double stair(ServerLevel world3, BlockPos lower, Mob offFrom) {
        int growth = Math.max(1, Mth.ceil(offFrom.getBbHeight()));
        double top = Double.NEGATIVE_INFINITY;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx != 0 || dz != 0) {
                    BlockPos block = lower.offset(dx, 0, dz);
                    VoxelShape form = world3.getBlockState(block).getCollisionShape(world3, block);
                    if (!form.isEmpty() && !(form.max(Axis.Y) > 1.0)) {
                        boolean gettingUp = true;

                        for (int i = 1; i <= growth && gettingUp; i++) {
                            BlockPos above = block.above(i);
                            gettingUp = world3.getBlockState(above).getCollisionShape(world3, above).isEmpty();
                        }

                        if (gettingUp) {
                            top = Math.max(top, block.getY() + form.max(Axis.Y));
                        }
                    }
                }
            }
        }

        return top;
    }

    boolean ready() {
        return this.block2.size() >= this.height && this.jumpWith == null;
    }

    boolean onPrepPillar2(BoryaEntity who) {
        double dx = who.getX() - (this.lower.getX() + 0.5);
        double dz = who.getZ() - (this.lower.getZ() + 0.5);
        double above = who.getY() - this.lower.getY();
        return dx * dx + dz * dz <= 0.6400000000000001 && above >= -0.1 && above <= this.block2.size() + 1.5;
    }

    void hold(BoryaEntity who) {
        Vec3 v = who.getDeltaMovement();
        who.setDeltaMovement(0.0, v.y, 0.0);
        who.moveTo(this.lower.getX() + 0.5, who.getY(), this.lower.getZ() + 0.5, who.getYRot(), who.getXRot());
    }

    boolean building3(BoryaEntity who, ServerLevel world3) {
        long now2 = world3.getGameTime();
        if (this.jumpWith != null) {
            return this.jump(who, world3, now2);
        }

        this.hold(who);
        if (now2 >= this.pauseTo && (who.onGround() || this.notOnPrepGround++ >= 20)) {
            this.notOnPrepGround = 0;
            BlockPos feet = who.blockPosition();
            int growth = Mth.ceil(who.getBbHeight());

            for (int i = 1; i <= growth; i++) {
                BlockPos above = feet.above(i);
                if (!world3.getBlockState(above).getCollisionShape(world3, above).isEmpty()) {
                    McFriend.LOGGER.info("Боря: столб от зомби — над головой {}", world3.getBlockState(above).getBlock());
                    return false;
                }
            }

            if (Burrow.block(who) == 0) {
                McFriend.LOGGER.info("Боря: столб от зомби — блоки кончились на {}", this.block2.size());
                return false;
            } else {
                who.stop();
                who.getJumpControl().jump();
                this.jumpWith = feet.immutable();
                this.jumpIn = now2;
                return true;
            }
        } else {
            return true;
        }
    }

    private boolean jump(BoryaEntity who, ServerLevel world3, long now2) {
        BlockPos cell = this.jumpWith;
        Vec3 v = who.getDeltaMovement();
        who.setDeltaMovement(0.0, v.y, 0.0);
        who.moveTo(cell.getX() + 0.5, who.getY(), cell.getZ() + 0.5, who.getYRot(), who.getXRot());
        boolean higher = who.getY() >= cell.getY() + 1.0;
        if (!higher && now2 - this.jumpIn <= 12L) {
            return true;
        }

        this.jumpWith = null;
        BlockState inFeet = world3.getBlockState(cell);
        if (!inFeet.isAir() && inFeet.canBeReplaced()) {
            world3.destroyBlock(cell, false, who);
        }

        if (world3.getBlockState(cell).isAir() && Burrow.setDown2(who, world3, cell)) {
            this.block2.add(cell.immutable());
            McFriend.LOGGER
                .info(
                    "Боря: столб от зомби — блок {} из {} в {} ({})",
                    new Object[]{this.block2.size(), this.height, cell.toShortString(), higher ? "в прыжке" : "подставил"}
                );
            if (!higher) {
                who.moveTo(cell.getX() + 0.5, cell.getY() + 1.0, cell.getZ() + 0.5, who.getYRot(), who.getXRot());
            }

            this.pauseTo = now2 + 4L;
            return true;
        } else {
            McFriend.LOGGER.info("Боря: столб от зомби — не поставил в {} ({})", cell.toShortString(), world3.getBlockState(cell).getBlock());
            return false;
        }
    }

    boolean takesApart(BoryaEntity who, ServerLevel world3) {
        this.block2.removeIf(b -> world3.getBlockState(b).isAir());
        if (this.block2.isEmpty()) {
            return true;
        }

        if (!who.onGround()) {
            return false;
        }

        BlockPos under = who.blockPosition().below();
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

        double turns = Math.toRadians(who.getYHeadRot());
        who.eyes().feet(new Vec3(under.getX() + 0.5 - Math.sin(turns) * 0.35, under.getY() + 1.0, under.getZ() + 0.5 + Math.cos(turns) * 0.35), true);
        return this.block2.isEmpty();
    }
}
