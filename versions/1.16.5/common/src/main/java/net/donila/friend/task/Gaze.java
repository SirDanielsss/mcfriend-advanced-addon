/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.donila.friend.shim.Heads;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class Gaze {
    public static final float HEAD_SLACK = 10.0f;
    static final float BODY_STEP = 9.0f;
    public static boolean BODY_BY_FEET = true;
    static final double THAT_SAME_POINT = 1.0E-4;

    private Gaze() {
    }

    public static double asideTo(MobEntity who, Vec3d point) {
        double dz;
        double dx = point.x - who.getX();
        if (dx * dx + (dz = point.z - who.getZ()) * dz < 1.0E-6) {
            return 0.0;
        }
        float must = (float)(MathHelper.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
        return Math.abs(MathHelper.wrapDegrees((float)(must - who.getHeadYaw())));
    }

    public static void eye3(BoryaEntity who, Vec3d point) {
        Vec3d was = who.eyes().point();
        if (was == null || was.squaredDistanceTo(point) > 1.0E-4) {
            who.eyes().look2(point, false);
        }
    }

    public static Vec3d inBoundPupil(BoryaEntity who, Vec3d point) {
        Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        double dx = point.x - eye2.x;
        double dz = point.z - eye2.z;
        double far = Math.hypot(dx, dz);
        if (far < 0.001) {
            return point;
        }
        float must = (float)(MathHelper.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
        float past = MathHelper.wrapDegrees((float)(must - who.getHeadYaw()));
        float move2 = who.eyes().movePupil() * 0.9f;
        if (Math.abs(past) <= move2) {
            return point;
        }
        double turns = Math.toRadians(who.getHeadYaw() + Math.copySign(move2, past));
        return new Vec3d(eye2.x - Math.sin(turns) * far, point.y, eye2.z + Math.cos(turns) * far);
    }

    public static void eye3(BoryaEntity who, Entity who2) {
        if (who.eyes().who2() != who2) {
            who.eyes().look2(who2);
        }
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static void release2(BoryaEntity who, Object whereTo) {
        boolean bl;
        if (whereTo == null) {
            return;
        }
        Vec3d eye2 = who.eyes().point();
        if (whereTo instanceof Entity) {
            Entity who2 = (Entity)whereTo;
            if (who.eyes().who2() != who2) return;
            bl = true;
        } else {
            if (!(whereTo instanceof Vec3d)) return;
            Vec3d point = (Vec3d)whereTo;
            if (eye2 == null) return;
            if (!(eye2.squaredDistanceTo(point) <= 1.0E-4)) return;
            bl = true;
        }
        boolean our = bl;
        if (!our) return;
        who.eyes().release2();
    }

    public static void at(MobEntity who, Vec3d point) {
        BoryaEntity borya;
        WalkerEntity MOVE;
        if (who.getPose() == EntityPose.SLEEPING) {
            return;
        }
        who.getLookControl().lookAt(point.x, point.y, point.z);
        double dx = point.x - who.getX();
        double dz = point.z - who.getZ();
        if (dx * dx + dz * dz < 1.0E-4) {
            return;
        }
        float want = (float)(MathHelper.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
        float off = MathHelper.wrapDegrees((float)(want - who.bodyYaw));
        float reach = (float)Heads.maxHeadRotation(who) - 10.0f;
        if (Math.abs(off) <= reach) {
            return;
        }
        if (BODY_BY_FEET && who instanceof WalkerEntity && (MOVE = (WalkerEntity)who).feetInRidesBody()) {
            return;
        }
        if (who instanceof BoryaEntity && (borya = (BoryaEntity)who).runOffFromAngry()) {
            return;
        }
        float turn = MathHelper.clamp((float)(off - Math.copySign(reach, off)), (float)-9.0f, (float)9.0f);
        float yaw = who.bodyYaw + turn;
        who.setBodyYaw(yaw);
        who.yaw = yaw;
    }
}

