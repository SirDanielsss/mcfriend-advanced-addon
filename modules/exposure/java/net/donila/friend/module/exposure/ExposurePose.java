package net.donila.friend.module.exposure;

import java.lang.reflect.Method;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.module.FriendModules;
import net.donila.friend.platform.ClientOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

@ClientOnly
public final class ExposurePose {
    private static Method viewfinder;
    private static Method looking;
    private static boolean unavailable;

    private ExposurePose() {}

    public static Vec3 toward(BoryaEntity borya) {
        if (unavailable || !FriendModules.enabled("exposure") || !FriendModules.option("exposure.pose", true)
                || !ExposureModule.available(borya)) return null;
        Entity camera = Minecraft.getInstance().getCameraEntity();
        if (camera == null || camera.distanceToSqr(borya) > 144) return null;
        Vec3 eye = camera.getEyePosition();
        Vec3 toBorya = borya.getEyePosition().subtract(eye);
        if (toBorya.lengthSqr() < 0.01 || toBorya.normalize().dot(camera.getViewVector(1.0F)) < 0.97) return null;
        return isLookingThrough() ? eye.subtract(borya.getEyePosition()) : null;
    }

    public static boolean isLookingThrough() {
        if (unavailable || !FriendModules.enabled("exposure")) return false;
        try {
            if (looking == null) {
                try {
                    Class<?> cameraClient = Class.forName("io.github.mortuusars.exposure.client.camera.CameraClient");
                    viewfinder = cameraClient.getMethod("viewfinder");
                    looking = viewfinder.getReturnType().getMethod("isLookingThrough");
                } catch (ClassNotFoundException legacy) {
                    Class<?> finder = Class.forName("io.github.mortuusars.exposure.camera.viewfinder.Viewfinder");
                    looking = finder.getMethod("isLookingThrough");
                }
            }
            if (viewfinder == null) return Boolean.TRUE.equals(looking.invoke(null));
            Object finder = viewfinder.invoke(null);
            return finder != null && Boolean.TRUE.equals(looking.invoke(finder));
        } catch (ReflectiveOperationException | LinkageError e) {
            unavailable = true;
            return false;
        }
    }

    public static void face(BoryaEntity borya, Vec3 offset) {
        float head = (float)Math.toDegrees(Math.atan2(-offset.x, offset.z));
        borya.yHeadRot = borya.yHeadRotO = borya.yBodyRot + Mth.clamp(Mth.wrapDegrees(head - borya.yBodyRot), -75.0F, 75.0F);
        borya.setXRot((float)-Math.toDegrees(Math.atan2(offset.y, offset.horizontalDistance())));
        borya.xRotO = borya.getXRot();
    }
}
