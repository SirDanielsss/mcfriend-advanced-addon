package net.donila.friend.client;

import net.donila.friend.platform.Client;

import net.donila.friend.platform.Platform;

import net.donila.friend.platform.ClientOnly;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.donila.friend.entity.FriendEntity;
import net.donila.friend.perception.Eyes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

@ClientOnly
public final class EyesDebugRenderer {
    private static final double MAX_DISTANCE = 48.0;
    private static final long RECOUNT_EVERY_MS = 100L;
    private static final double FIELD_OF_VIEW = 0.5;
    private static final double CONE_LENGTH = 3.0;
    private static final double AXIS_LENGTH = 4.5;
    private static final int CONE_SEGMENTS = 16;
    private static final RenderType LINES = RenderType.debugLineStrip(2.0);
    private static boolean enabled = false;
    private static final Map<Integer, List<Eyes.Sighting>> CACHE = new HashMap<>();
    private static long lastRecount = 0L;

    private EyesDebugRenderer() {
    }

    public static void toggle() {
        enabled = !enabled;
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void render(Client.WorldRender context) {
        if (enabled) {
            Minecraft client = Minecraft.getInstance();
            PoseStack stack = context.matrixStack();
            if (client.level != null && stack != null) {
                Vec3 camera = context.camera().getPosition();
                MultiBufferSource consumers = context.consumers();
                if (System.currentTimeMillis() - lastRecount >= 100L) {
                    lastRecount = System.currentTimeMillis();
                    CACHE.clear();
                }

                stack.pushPose();
                stack.translate(-camera.x, -camera.y, -camera.z);

                for (Entity entity : client.level.entitiesForRendering()) {
                    if (entity instanceof FriendEntity friend && !(friend.distanceToSqr(camera) > 2304.0)) {
                        for (Eyes.Sighting sighting : CACHE.computeIfAbsent(friend.getId(), id -> Eyes.inspect(friend))) {
                            float[] rgb = colorOf(sighting.verdict());
                            AABB box = new AABB(sighting.pos()).inflate(0.002);
                            DebugRenderer.renderFilledBox(stack, consumers, box, rgb[0], rgb[1], rgb[2], 0.35F);
                        }

                        drawViewCone(stack, consumers, friend.getEyePosition(), Eyes.gaze(friend));
                    }
                }

                stack.popPose();
            }
        }
    }

    private static void drawViewCone(PoseStack stack, MultiBufferSource consumers, Vec3 eye, Vec3 look) {
        Vec3 axis = look.normalize();
        Vec3 helper = Math.abs(axis.y) > 0.99 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
        Vec3 right = axis.cross(helper).normalize();
        Vec3 up = axis.cross(right).normalize();
        double cos = 0.5;
        double sin = Math.sqrt(1.0 - cos * cos);
        List<Vec3> rim = new ArrayList<>(16);

        for (int i = 0; i < 16; i++) {
            double angle = (Math.PI * 2) * i / 16.0;
            Vec3 direction = axis.scale(cos).add(right.scale(sin * Math.cos(angle))).add(up.scale(sin * Math.sin(angle)));
            rim.add(eye.add(direction.scale(3.0)));
        }

        List<Vec3> path = new ArrayList<>();

        for (Vec3 point : rim) {
            path.add(eye);
            path.add(point);
        }

        path.add(eye);
        path.add(eye.add(axis.scale(4.5)));
        path.add(eye);
        path.addAll(rim);
        path.add(rim.get(0));
        VertexConsumer lines = consumers.getBuffer(LINES);
        Pose pose = stack.last();

        for (int i = 0; i < path.size(); i++) {
            Vec3 point = path.get(i);
            Vec3 next = path.get(Math.min(i + 1, path.size() - 1));
            Vec3 normal = next.subtract(point);
            if (normal.lengthSqr() < 1.0E-6) {
                normal = axis;
            } else {
                normal = normal.normalize();
            }

            lines.vertex(pose.pose(), (float)point.x, (float)point.y, (float)point.z)
                .color(1.0F, 0.95F, 0.35F, 0.85F)
                .normal((float)normal.x, (float)normal.y, (float)normal.z).endVertex();
        }

        if (consumers instanceof BufferSource source) {
            source.endBatch(LINES);
        }
    }

    private static float[] colorOf(Eyes.Verdict verdict) {
        return switch (verdict) {
            case SEEN -> new float[]{0.2F, 1.0F, 0.3F};
            case BURIED -> new float[]{0.5F, 0.5F, 0.5F};
            case OUT_OF_VIEW -> new float[]{0.25F, 0.6F, 1.0F};
            case BLOCKED -> new float[]{1.0F, 0.55F, 0.1F};
            case TOO_DARK -> new float[]{0.7F, 0.25F, 0.95F};
        };
    }
}
