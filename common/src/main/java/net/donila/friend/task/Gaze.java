package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;

public final class Gaze {
    public static final float HEAD_SLACK = 10.0F;
    static final float BODY_STEP = 9.0F;
    public static boolean BODY_BY_FEET = true;
    static final double THAT_SAME_POINT = 1.0E-4;

    private Gaze() {
    }

    public static double asideTo(Mob who, Vec3 point) {
        double dx = point.x - who.getX();
        double dz = point.z - who.getZ();
        if (dx * dx + dz * dz < 1.0E-6) {
            return 0.0;
        }

        float must = (float)(Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
        return Math.abs(Mth.wrapDegrees(must - who.getYHeadRot()));
    }

    public static void eye3(BoryaEntity who, Vec3 point) {
        Vec3 was = who.eyes().point();
        if (was == null || was.distanceToSqr(point) > 1.0E-4) {
            who.eyes().look2(point, false);
        }
    }

    public static Vec3 inBoundPupil(BoryaEntity who, Vec3 point) {
        Vec3 eye2 = who.getEyePosition();
        double dx = point.x - eye2.x;
        double dz = point.z - eye2.z;
        double far = Math.hypot(dx, dz);
        if (far < 0.001) {
            return point;
        }

        float must = (float)(Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
        float past = Mth.wrapDegrees(must - who.getYHeadRot());
        float move2 = who.eyes().movePupil() * 0.9F;
        if (Math.abs(past) <= move2) {
            return point;
        }

        double turns = Math.toRadians(who.getYHeadRot() + Math.copySign(move2, past));
        return new Vec3(eye2.x - Math.sin(turns) * far, point.y, eye2.z + Math.cos(turns) * far);
    }

    public static void eye3(BoryaEntity who, Entity who2) {
        if (who.eyes().who2() != who2) {
            who.eyes().look2(who2);
        }
    }

    public static void release2(BoryaEntity who, Object whereTo) {
        if (whereTo != null) {
            Vec3 eye2 = who.eyes().point();
            boolean our = whereTo instanceof Entity who2
                ? who.eyes().who2() == who2
                : whereTo instanceof Vec3 point && eye2 != null && eye2.distanceToSqr(point) <= 1.0E-4;
            if (our) {
                who.eyes().release2();
            }
        }
    }

    public static void at(Mob who, Vec3 point) {
        if (!who.hasPose(Pose.SLEEPING)) {
            who.getLookControl().setLookAt(point.x, point.y, point.z);
            double dx = point.x - who.getX();
            double dz = point.z - who.getZ();
            if (!(dx * dx + dz * dz < 1.0E-4)) {
                float want = (float)(Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
                float off = Mth.wrapDegrees(want - who.yBodyRot);
                float reach = who.getMaxHeadYRot() - 10.0F;
                if (!(Math.abs(off) <= reach)) {
                    if (!(BODY_BY_FEET && who instanceof WalkerEntity MOVE) || !MOVE.feetInRidesBody()) {
                        if (!(who instanceof BoryaEntity borya && borya.runOffFromAngry())) {
                            float turn = Mth.clamp(off - Math.copySign(reach, off), -9.0F, 9.0F);
                            float yaw = who.yBodyRot + turn;
                            who.setYBodyRot(yaw);
                            who.setYRot(yaw);
                        }
                    }
                }
            }
        }
    }
}
