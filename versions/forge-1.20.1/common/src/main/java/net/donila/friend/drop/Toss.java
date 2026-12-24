package net.donila.friend.drop;

import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;

public final class Toss {
    public static final float SPEED = 0.3F;
    public static final float LIFT = 0.1F;
    public static final int DELAY = 40;
    static final double FAR_ON_PREP_SPEED = 11.1;
    static final int UNDER_FEET_WAIT = 10;
    static final float UNDER_FEET_FAR = 0.5F;
    static final double UP_CLOSE = 1.2;
    static final double UP_NOT_SHARP = 1.0;
    static final double UP_ASIDE_NOT_SHARP = 0.6;

    private Toss() {
    }

    public static ItemEntity toss(LivingEntity who, ItemStack what, Vec3 where) {
        return throwName2(who, what, where, 0.3F, 40);
    }

    public static ItemEntity underFeet(LivingEntity who, ItemStack what, Vec3 where) {
        double far = Math.hypot(where.x - who.getX(), where.z - who.getZ());
        return throwName2(who, what, where, (float)Math.min(0.5, far / 11.1), 10);
    }

    public static ItemEntity up(LivingEntity who, ItemStack what, Vec3 where) {
        if (what != null && !what.isEmpty()) {
            Vec3 hand = new Vec3(who.getX(), who.getEyeY() - 0.3, who.getZ());
            Vec3 arc = arcUp(who, hand, where);
            if (arc == null) {
                return null;
            }

            ItemEntity thrown = new ItemEntity(who.level(), hand.x, hand.y, hand.z, what.copy());
            thrown.setDeltaMovement(arc);
            thrown.setThrower(who.getUUID());
            thrown.setPickUpDelay(0);
            who.level().addFreshEntity(thrown);
            who.swing(InteractionHand.MAIN_HAND);
            return thrown;
        } else {
            return null;
        }
    }

    public static boolean mayUp(LivingEntity who, Vec3 where) {
        return arcUp(who, new Vec3(who.getX(), who.getEyeY() - 0.3, who.getZ()), where) != null;
    }

    private static Vec3 arcUp(LivingEntity who, Vec3 hand, Vec3 where) {
        boolean close = Math.hypot(where.x - hand.x, where.z - hand.z) <= 1.2;
        Vec3 whereTo = close ? new Vec3(hand.x, where.y + 0.3, hand.z) : where.add(0.0, 0.3, 0.0);
        double asideX = whereTo.x - hand.x;
        double asideZ = whereTo.z - hand.z;
        double aside = Math.hypot(asideX, asideZ);
        double up = whereTo.y - hand.y;
        double g = 0.04;
        double d = 0.98;
        double bound = -g / (1.0 - d);

        for (int tick2 = 6; tick2 <= 40; tick2++) {
            double sum = (1.0 - Math.pow(d, tick2)) / (1.0 - d);
            double v0 = g + bound + (up - tick2 * bound) / sum;
            double w0 = aside / sum;
            double approach = bound + (v0 - g - bound) * Math.pow(d, tick2 - 1);
            if (!(approach > -0.05) && !(v0 > 1.0) && !(w0 > 0.6)) {
                double wx = aside < 1.0E-4 ? 0.0 : asideX / aside * w0;
                double wz = aside < 1.0E-4 ? 0.0 : asideZ / aside * w0;
                if (clean(who, hand, wx, v0, wz, tick2)) {
                    return new Vec3(wx, v0, wz);
                }
            }
        }

        return null;
    }

    private static boolean clean(LivingEntity who, Vec3 offFrom, double wx, double vy, double wz, int tick2) {
        Vec3 was = offFrom;
        double x = wx;
        double y = vy;
        double z = wz;
        if (!who.level().noCollision(AABB.ofSize(offFrom, 0.25, 0.25, 0.25))) {
            return false;
        }

        for (int tr = 0; tr < tick2; tr++) {
            y -= 0.04;
            Vec3 became = was.add(x, y, z);
            if (who.level().clip(new ClipContext(was, became, Block.COLLIDER, Fluid.NONE, who)).getType() != Type.MISS
                || !who.level().noCollision(AABB.ofSize(became, 0.25, 0.25, 0.25))) {
                return false;
            }

            was = became;
            x *= 0.98;
            y *= 0.98;
            z *= 0.98;
        }

        return true;
    }

    private static ItemEntity throwName2(LivingEntity who, ItemStack what, Vec3 where, float speed, int wait2) {
        if (what != null && !what.isEmpty()) {
            ItemEntity thrown = new ItemEntity(who.level(), who.getX(), who.getEyeY() - 0.3, who.getZ(), what.copy());
            Vec3 aim = where == null ? who.getLookAngle() : where.subtract(who.getX(), who.getEyeY() - 0.3, who.getZ());
            Vec3 flat = new Vec3(aim.x, 0.0, aim.z);
            Vec3 push = flat.lengthSqr() < 1.0E-4 ? new Vec3(0.0, 0.1F, 0.0) : flat.normalize().scale(speed).add(0.0, 0.1F, 0.0);
            thrown.setDeltaMovement(push);
            thrown.setThrower(who.getUUID());
            thrown.setPickUpDelay(wait2);
            who.level().addFreshEntity(thrown);
            who.swing(InteractionHand.MAIN_HAND);
            return thrown;
        } else {
            return null;
        }
    }

    public static ItemStack take(Container bag, ItemStack like, int howMany) {
        if (bag != null && like != null && !like.isEmpty() && howMany > 0) {
            ItemStack out = ItemStack.EMPTY;
            int left = howMany;

            for (int slot = 0; slot < bag.getContainerSize() && left > 0; slot++) {
                ItemStack there = bag.getItem(slot);
                if (!there.isEmpty() && ItemStack.isSameItemSameTags(there, like)) {
                    int taken = Math.min(left, there.getCount());
                    if (out.isEmpty()) {
                        out = there.copyWithCount(taken);
                    } else {
                        out.grow(taken);
                    }

                    there.shrink(taken);
                    left -= taken;
                    if (there.isEmpty()) {
                        bag.setItem(slot, ItemStack.EMPTY);
                    }
                }
            }

            if (!out.isEmpty()) {
                bag.setChanged();
            }

            return out;
        } else {
            return ItemStack.EMPTY;
        }
    }

    public static String name(ItemStack what) {
        if (what != null && !what.isEmpty()) {
            String label = what.getHoverName().getString();
            return what.getCount() > 1 ? label + " ×" + what.getCount() : label;
        } else {
            return "ничего";
        }
    }
}
