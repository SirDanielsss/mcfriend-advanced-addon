/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.drop;
import net.donila.friend.shim.Stacks;

import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

public final class Toss {
    public static final float SPEED = 0.3f;
    public static final float LIFT = 0.1f;
    public static final int DELAY = 40;
    static final double FAR_ON_PREP_SPEED = 11.1;
    static final int UNDER_FEET_WAIT = 10;
    static final float UNDER_FEET_FAR = 0.5f;
    static final double UP_CLOSE = 1.2;
    static final double UP_NOT_SHARP = 1.0;
    static final double UP_ASIDE_NOT_SHARP = 0.6;

    private Toss() {
    }

    public static ItemEntity toss(LivingEntity who, ItemStack what, Vec3d where) {
        return Toss.throwName2(who, what, where, 0.3f, 40);
    }

    public static ItemEntity underFeet(LivingEntity who, ItemStack what, Vec3d where) {
        double far = Math.hypot(where.x - who.getX(), where.z - who.getZ());
        return Toss.throwName2(who, what, where, (float)Math.min(0.5, far / 11.1), 10);
    }

    public static ItemEntity up(LivingEntity who, ItemStack what, Vec3d where) {
        if (what == null || what.isEmpty()) {
            return null;
        }
        Vec3d hand = new Vec3d(who.getX(), who.getEyeY() - 0.3, who.getZ());
        Vec3d arc = Toss.arcUp(who, hand, where);
        if (arc == null) {
            return null;
        }
        ItemEntity thrown = new ItemEntity(who.getEntityWorld(), hand.x, hand.y, hand.z, what.copy());
        thrown.setVelocity(arc);
        thrown.setThrower(who.getUuid());
        thrown.setPickupDelay(0);
        who.getEntityWorld().spawnEntity((Entity)thrown);
        who.swingHand(Hand.MAIN_HAND);
        return thrown;
    }

    public static boolean mayUp(LivingEntity who, Vec3d where) {
        return Toss.arcUp(who, new Vec3d(who.getX(), who.getEyeY() - 0.3, who.getZ()), where) != null;
    }

    private static Vec3d arcUp(LivingEntity who, Vec3d hand, Vec3d where) {
        boolean close = Math.hypot(where.x - hand.x, where.z - hand.z) <= 1.2;
        Vec3d whereTo = close ? new Vec3d(hand.x, where.y + 0.3, hand.z) : where.add(0.0, 0.3, 0.0);
        double asideX = whereTo.x - hand.x;
        double asideZ = whereTo.z - hand.z;
        double aside = Math.hypot(asideX, asideZ);
        double up = whereTo.y - hand.y;
        double g = 0.04;
        double d = 0.98;
        double bound = -g / (1.0 - d);
        for (int tick2 = 6; tick2 <= 40; ++tick2) {
            double wz;
            double sum = (1.0 - Math.pow(d, tick2)) / (1.0 - d);
            double v0 = g + bound + (up - (double)tick2 * bound) / sum;
            double w0 = aside / sum;
            double approach = bound + (v0 - g - bound) * Math.pow(d, tick2 - 1);
            if (approach > -0.05 || v0 > 1.0 || w0 > 0.6) continue;
            double wx = aside < 1.0E-4 ? 0.0 : asideX / aside * w0;
            double d2 = wz = aside < 1.0E-4 ? 0.0 : asideZ / aside * w0;
            if (!Toss.clean(who, hand, wx, v0, wz, tick2)) continue;
            return new Vec3d(wx, v0, wz);
        }
        return null;
    }

    private static boolean clean(LivingEntity who, Vec3d offFrom, double wx, double vy, double wz, int tick2) {
        Vec3d was = offFrom;
        double x = wx;
        double y = vy;
        double z = wz;
        if (!who.getEntityWorld().isSpaceEmpty(new Box(offFrom.x - 0.25, offFrom.y - 0.25, offFrom.z - 0.25, offFrom.x + 0.25, offFrom.y + 0.25, offFrom.z + 0.25))) {
            return false;
        }
        for (int tr = 0; tr < tick2; ++tr) {
            Vec3d became = was.add(x, y -= 0.04, z);
            if (who.getEntityWorld().raycast(new RaycastContext(was, became, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, (Entity)who)).getType() != HitResult.Type.MISS || !who.getEntityWorld().isSpaceEmpty(new Box(became.x - 0.25, became.y - 0.25, became.z - 0.25, became.x + 0.25, became.y + 0.25, became.z + 0.25))) {
                return false;
            }
            was = became;
            x *= 0.98;
            y *= 0.98;
            z *= 0.98;
        }
        return true;
    }

    private static ItemEntity throwName2(LivingEntity who, ItemStack what, Vec3d where, float speed, int wait2) {
        if (what == null || what.isEmpty()) {
            return null;
        }
        ItemEntity thrown = new ItemEntity(who.getEntityWorld(), who.getX(), who.getEyeY() - 0.3, who.getZ(), what.copy());
        Vec3d aim = where == null ? who.getRotationVector() : where.subtract(who.getX(), who.getEyeY() - 0.3, who.getZ());
        Vec3d flat = new Vec3d(aim.x, 0.0, aim.z);
        Vec3d push = flat.lengthSquared() < 1.0E-4 ? new Vec3d(0.0, (double)0.1f, 0.0) : flat.normalize().multiply((double)speed).add(0.0, (double)0.1f, 0.0);
        thrown.setVelocity(push);
        thrown.setThrower(who.getUuid());
        thrown.setPickupDelay(wait2);
        who.getEntityWorld().spawnEntity((Entity)thrown);
        who.swingHand(Hand.MAIN_HAND);
        return thrown;
    }

    public static ItemStack take(Inventory bag, ItemStack like, int howMany) {
        if (bag == null || like == null || like.isEmpty() || howMany <= 0) {
            return ItemStack.EMPTY;
        }
        ItemStack out = ItemStack.EMPTY;
        int left = howMany;
        for (int slot = 0; slot < bag.size() && left > 0; ++slot) {
            ItemStack there = bag.getStack(slot);
            if (there.isEmpty() || !ItemStack.areEqual((ItemStack)there, (ItemStack)like)) continue;
            int taken = Math.min(left, there.getCount());
            if (out.isEmpty()) {
                out = Stacks.copyWithCount(there, taken);
            } else {
                out.increment(taken);
            }
            there.decrement(taken);
            left -= taken;
            if (!there.isEmpty()) continue;
            bag.setStack(slot, ItemStack.EMPTY);
        }
        if (!out.isEmpty()) {
            bag.markDirty();
        }
        return out;
    }

    public static String name(ItemStack what) {
        if (what == null || what.isEmpty()) {
            return "ничего";
        }
        String label = what.getName().getString();
        return what.getCount() > 1 ? label + " ×" + what.getCount() : label;
    }
}

