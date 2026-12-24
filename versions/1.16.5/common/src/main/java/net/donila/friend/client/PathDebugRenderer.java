/*
 * Decompiled with CFR 0.152.
 * Ported to 1.16.5 yarn: RenderLayer.getLines() (POSITION_COLOR, no normals),
 * WorldRenderer.drawBox, DebugRenderer.drawString(String,double,double,double,int).
 */
package net.donila.friend.client;

import net.donila.friend.talk.Language;
import net.donila.friend.platform.ClientOnly;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.donila.friend.debug.PathReport;
import net.donila.friend.platform.Client;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.debug.DebugRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;

@ClientOnly
public final class PathDebugRenderer {
    private static final RenderLayer LINES = RenderLayer.getLines();
    private static final Map<Integer, PathReport> REPORTS = new HashMap<Integer, PathReport>();
    private static boolean enabled = false;

    private PathDebugRenderer() {
    }

    public static void toggle() {
        enabled = !enabled;
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void accept(PathReport report) {
        REPORTS.put(report.entityId(), report);
    }

    public static void forget() {
        REPORTS.clear();
    }

    public static void render(Client.WorldRender context) {
        if (!enabled || REPORTS.isEmpty()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        MatrixStack stack = context.matrixStack();
        if (client.world == null || stack == null) {
            return;
        }
        Vec3d camera = context.camera().getPos();
        VertexConsumerProvider consumers = context.consumers();
        for (Map.Entry<Integer, PathReport> entry : REPORTS.entrySet()) {
            Entity friend = client.world.getEntityById(entry.getKey().intValue());
            if (friend == null) continue;
            PathReport report = entry.getValue();
            stack.push();
            PathDebugRenderer.labels(stack, consumers, report);
            stack.pop();
            stack.push();
            stack.translate(-camera.x, -camera.y, -camera.z);
            Vec3d from = friend.getPos().add(0.0, 0.6, 0.0);
            PathDebugRenderer.boxes(stack, consumers, report);
            PathDebugRenderer.route(stack, consumers, report, from);
            PathDebugRenderer.attempt(stack, consumers, report, from);
            if (consumers instanceof VertexConsumerProvider.Immediate) {
                ((VertexConsumerProvider.Immediate)consumers).draw(LINES);
            }
            stack.pop();
        }
    }

    private static void boxes(MatrixStack stack, VertexConsumerProvider consumers, PathReport report) {
        VertexConsumer lines = consumers.getBuffer(LINES);
        for (BlockPos pos : report.rejected()) {
            WorldRenderer.drawBox(stack, lines, new Box(pos).expand(0.004), 1.0f, 0.15f, 0.15f, 0.4f);
        }
        for (BlockPos pos : report.queued()) {
            WorldRenderer.drawBox(stack, lines, new Box(pos).expand(0.004), 1.0f, 0.9f, 0.2f, 0.3f);
        }
        if (report.target() != null) {
            WorldRenderer.drawBox(stack, lines, new Box(report.target()).expand(0.02), 0.2f, 1.0f, 0.35f, 0.55f);
        }
    }

    private static void route(MatrixStack stack, VertexConsumerProvider consumers, PathReport report, Vec3d from) {
        List<BlockPos> points = report.route();
        if (points.isEmpty()) {
            if (report.target() != null) {
                PathDebugRenderer.strip(stack, consumers, List.of(from, Vec3d.ofCenter((Vec3i)report.target())), 0.2f, 1.0f, 0.35f);
            }
            return;
        }
        ArrayList<Vec3d> line = new ArrayList<Vec3d>();
        line.add(from);
        for (BlockPos pos : points) {
            line.add(PathDebugRenderer.step(pos));
        }
        PathDebugRenderer.strip(stack, consumers, line, 0.2f, 1.0f, 0.35f);
        VertexConsumer lines = consumers.getBuffer(LINES);
        for (int i = 0; i < points.size(); ++i) {
            boolean passed = i < report.nextNode();
            WorldRenderer.drawBox(stack, lines, PathDebugRenderer.box(points.get(i)), 0.2f, 1.0f, 0.35f, passed ? 0.15f : 0.45f);
        }
    }

    private static void attempt(MatrixStack stack, VertexConsumerProvider consumers, PathReport report, Vec3d from) {
        List<BlockPos> points = report.attempt();
        if (points.isEmpty()) {
            return;
        }
        ArrayList<Vec3d> line = new ArrayList<Vec3d>();
        line.add(from);
        for (BlockPos pos : points) {
            line.add(PathDebugRenderer.step(pos));
        }
        PathDebugRenderer.strip(stack, consumers, line, 1.0f, 0.45f, 0.05f);
        WorldRenderer.drawBox(stack, consumers.getBuffer(LINES), PathDebugRenderer.box(points.get(points.size() - 1)).contract(0.28), 1.0f, 0.25f, 0.05f, 0.85f);
    }

    private static Vec3d step(BlockPos pos) {
        return new Vec3d((double)pos.getX() + 0.5, (double)pos.getY() + 0.15, (double)pos.getZ() + 0.5);
    }

    private static Box box(BlockPos pos) {
        return new Box((double)pos.getX() + 0.25, (double)pos.getY() + 0.02, (double)pos.getZ() + 0.25, (double)pos.getX() + 0.75, (double)pos.getY() + 0.1, (double)pos.getZ() + 0.75);
    }

    private static void strip(MatrixStack stack, VertexConsumerProvider consumers, List<Vec3d> points, float r, float g, float b) {
        if (points.size() < 2) {
            return;
        }
        VertexConsumer lines = consumers.getBuffer(LINES);
        MatrixStack.Entry pose = stack.peek();
        for (int i = 0; i < points.size(); ++i) {
            Vec3d point = points.get(i);
            lines.vertex(pose.getModel(), (float)point.x, (float)point.y, (float)point.z).color(r, g, b, 0.9f);
        }
        if (consumers instanceof VertexConsumerProvider.Immediate) {
            VertexConsumerProvider.Immediate source = (VertexConsumerProvider.Immediate)consumers;
            source.draw(LINES);
        }
    }

    private static void labels(MatrixStack stack, VertexConsumerProvider consumers, PathReport report) {
        if (report.target() != null) {
            PathDebugRenderer.text(stack, consumers, Language.tr("ЦЕЛЬ"), report.target(), -13369515);
        }
        for (BlockPos pos : report.rejected()) {
            PathDebugRenderer.text(stack, consumers, Language.tr("НЕТ ПУТИ"), pos, -48060);
        }
        for (BlockPos pos : report.queued()) {
            PathDebugRenderer.text(stack, consumers, Language.tr("в очереди"), pos, -8909);
        }
    }

    private static void text(MatrixStack stack, VertexConsumerProvider consumers, String label, BlockPos pos, int color) {
        DebugRenderer.drawString(label, (double)pos.getX() + 0.5, (double)pos.getY() + 1.1, (double)pos.getZ() + 0.5, color);
    }
}
