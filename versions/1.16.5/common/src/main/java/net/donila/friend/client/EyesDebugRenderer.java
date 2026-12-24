/*
 * Decompiled with CFR 0.152.
 * Ported to 1.16.5 yarn: RenderLayer.getLines() (POSITION_COLOR, no normals),
 * WorldRenderer.drawBox, Entity.getEntityId()/getCameraPosVec(1.0f).
 */
package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.donila.friend.entity.FriendEntity;
import net.donila.friend.perception.Eyes;
import net.donila.friend.platform.Client;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

@ClientOnly
public final class EyesDebugRenderer {
    private static final double MAX_DISTANCE = 48.0;
    private static final long RECOUNT_EVERY_MS = 100L;
    private static final double FIELD_OF_VIEW = 0.5;
    private static final double CONE_LENGTH = 3.0;
    private static final double AXIS_LENGTH = 4.5;
    private static final int CONE_SEGMENTS = 16;
    private static final RenderLayer LINES = RenderLayer.getLines();
    private static boolean enabled = false;
    private static final Map<Integer, List<Eyes.Sighting>> CACHE = new HashMap<Integer, List<Eyes.Sighting>>();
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
        if (!enabled) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        MatrixStack stack = context.matrixStack();
        if (client.world == null || stack == null) {
            return;
        }
        Vec3d camera = context.camera().getPos();
        VertexConsumerProvider consumers = context.consumers();
        if (System.currentTimeMillis() - lastRecount >= 100L) {
            lastRecount = System.currentTimeMillis();
            CACHE.clear();
        }
        stack.push();
        stack.translate(-camera.x, -camera.y, -camera.z);
        for (Entity entity : client.world.getEntities()) {
            FriendEntity friend;
            if (!(entity instanceof FriendEntity) || (friend = (FriendEntity)entity).squaredDistanceTo(camera) > 2304.0) continue;
            List<Eyes.Sighting> sightings = CACHE.computeIfAbsent(friend.getEntityId(), id -> Eyes.inspect(friend));
            VertexConsumer lines = consumers.getBuffer(LINES);
            for (Eyes.Sighting sighting : sightings) {
                float[] rgb = EyesDebugRenderer.colorOf(sighting.verdict());
                Box box = new Box(sighting.pos()).expand(0.002);
                WorldRenderer.drawBox(stack, lines, box, rgb[0], rgb[1], rgb[2], 0.35f);
            }
            EyesDebugRenderer.drawViewCone(stack, consumers, friend.getCameraPosVec(1.0f), Eyes.gaze(friend));
        }
        stack.pop();
    }

    private static void drawViewCone(MatrixStack stack, VertexConsumerProvider consumers, Vec3d eye, Vec3d look) {
        Vec3d axis = look.normalize();
        Vec3d helper = Math.abs(axis.y) > 0.99 ? new Vec3d(1.0, 0.0, 0.0) : new Vec3d(0.0, 1.0, 0.0);
        Vec3d right = axis.crossProduct(helper).normalize();
        Vec3d up = axis.crossProduct(right).normalize();
        double cos = 0.5;
        double sin = Math.sqrt(1.0 - cos * cos);
        ArrayList<Vec3d> rim = new ArrayList<Vec3d>(16);
        for (int i = 0; i < 16; ++i) {
            double angle = Math.PI * 2 * (double)i / 16.0;
            Vec3d direction = axis.multiply(cos).add(right.multiply(sin * Math.cos(angle))).add(up.multiply(sin * Math.sin(angle)));
            rim.add(eye.add(direction.multiply(3.0)));
        }
        ArrayList<Vec3d> path = new ArrayList<Vec3d>();
        for (Vec3d point : rim) {
            path.add(eye);
            path.add(point);
        }
        path.add(eye);
        path.add(eye.add(axis.multiply(4.5)));
        path.add(eye);
        path.addAll(rim);
        path.add((Vec3d)rim.get(0));
        VertexConsumer lines = consumers.getBuffer(LINES);
        MatrixStack.Entry pose = stack.peek();
        for (int i = 0; i < path.size(); ++i) {
            Vec3d point = (Vec3d)path.get(i);
            lines.vertex(pose.getModel(), (float)point.x, (float)point.y, (float)point.z).color(1.0f, 0.95f, 0.35f, 0.85f);
        }
        if (consumers instanceof VertexConsumerProvider.Immediate) {
            VertexConsumerProvider.Immediate source = (VertexConsumerProvider.Immediate)consumers;
            source.draw(LINES);
        }
    }

    private static float[] colorOf(Eyes.Verdict verdict) {
        switch (verdict) {
            case SEEN: {
                return new float[]{0.2f, 1.0f, 0.3f};
            }
            case BURIED: {
                return new float[]{0.5f, 0.5f, 0.5f};
            }
            case OUT_OF_VIEW: {
                return new float[]{0.25f, 0.6f, 1.0f};
            }
            case BLOCKED: {
                return new float[]{1.0f, 0.55f, 0.1f};
            }
            case TOO_DARK: {
                return new float[]{0.7f, 0.25f, 0.95f};
            }
            default: {
                throw new IncompatibleClassChangeError();
            }
        }
    }
}
