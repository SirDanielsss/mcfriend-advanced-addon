/*
 * Decompiled with CFR 0.152.
 * Ported to 1.16.5 yarn: fixed-function lines (POSITION_COLOR, GL_LINES),
 * WorldRenderer.drawBox via RenderLayer.getLines(), Tessellator.draw().
 */
package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.donila.friend.debug.BoxReport;
import net.donila.friend.platform.Client;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

@ClientOnly
public final class BoxRenderer {
    private static final float[] EDGE = new float[]{1.0f, 0.82f, 0.15f};
    private static final float[] FIRST = new float[]{0.35f, 0.85f, 1.0f};
    private static final float[] SECOND = new float[]{1.0f, 0.45f, 0.35f};
    private static final double FAR = 192.0;
    private static BoxReport shown = BoxReport.none();

    private BoxRenderer() {
    }

    public static void accept(BoxReport report) {
        shown = report;
    }

    public static void forget() {
        shown = BoxReport.none();
    }

    public static void render(Client.WorldRender context) {
        Box whole;
        BoxReport box = shown;
        if (!box.hasA() && !box.hasB()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        MatrixStack stack = context.matrixStack();
        if (client.world == null || stack == null) {
            return;
        }
        Vec3d camera = context.camera().getPos();
        VertexConsumerProvider consumers = context.consumers();
        stack.push();
        stack.translate(-camera.x, -camera.y, -camera.z);
        VertexConsumer lines = consumers.getBuffer(RenderLayer.getLines());
        if (box.hasA() && box.hasB() && (whole = BoxRenderer.whole(box.a(), box.b())).getCenter().distanceTo(camera) < 192.0) {
            WorldRenderer.drawBox(stack, lines, whole.contract(0.01), EDGE[0], EDGE[1], EDGE[2], 0.06f);
        }
        if (box.hasA()) {
            WorldRenderer.drawBox(stack, lines, new Box(box.a()).expand(0.01), FIRST[0], FIRST[1], FIRST[2], 0.55f);
        }
        if (box.hasB()) {
            WorldRenderer.drawBox(stack, lines, new Box(box.b()).expand(0.01), SECOND[0], SECOND[1], SECOND[2], 0.55f);
        }
        if (consumers instanceof VertexConsumerProvider.Immediate) {
            ((VertexConsumerProvider.Immediate)consumers).draw(RenderLayer.getLines());
        }
        BoxRenderer.lines(stack, box);
        stack.pop();
    }

    private static void lines(MatrixStack stack, BoxReport box) {
        if (!box.hasA() || !box.hasB()) {
            return;
        }
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate((GlStateManager.SrcFactor)GlStateManager.SrcFactor.SRC_ALPHA, (GlStateManager.DstFactor)GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA, (GlStateManager.SrcFactor)GlStateManager.SrcFactor.ONE, (GlStateManager.DstFactor)GlStateManager.DstFactor.ZERO);
        RenderSystem.lineWidth((float)3.0f);
        RenderSystem.depthMask((boolean)false);
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();
        RenderSystem.disableTexture();
        BufferBuilder buffer = Tessellator.getInstance().getBuffer();
        buffer.begin(1, VertexFormats.POSITION_COLOR);
        BoxRenderer.edges(buffer, stack, BoxRenderer.whole(box.a(), box.b()));
        Tessellator.getInstance().draw();
        RenderSystem.enableTexture();
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.depthMask((boolean)true);
        RenderSystem.disableBlend();
    }

    private static Box whole(BlockPos a, BlockPos b) {
        return new Box((double)Math.min(a.getX(), b.getX()), (double)Math.min(a.getY(), b.getY()), (double)Math.min(a.getZ(), b.getZ()), (double)Math.max(a.getX(), b.getX()) + 1.0, (double)Math.max(a.getY(), b.getY()) + 1.0, (double)Math.max(a.getZ(), b.getZ()) + 1.0);
    }

    private static void edges(BufferBuilder buffer, MatrixStack stack, Box b) {
        double[][] corners = new double[][]{{b.minX, b.minZ}, {b.maxX, b.minZ}, {b.maxX, b.maxZ}, {b.minX, b.maxZ}};
        for (int i = 0; i < 4; ++i) {
            double[] a = corners[i];
            double[] c = corners[(i + 1) % 4];
            BoxRenderer.edge(buffer, stack, a[0], b.minY, a[1], c[0], b.minY, c[1]);
            BoxRenderer.edge(buffer, stack, a[0], b.maxY, a[1], c[0], b.maxY, c[1]);
            BoxRenderer.edge(buffer, stack, a[0], b.minY, a[1], a[0], b.maxY, a[1]);
        }
    }

    private static void edge(BufferBuilder buffer, MatrixStack stack, double x1, double y1, double z1, double x2, double y2, double z2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double dz = z2 - z1;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-9) {
            return;
        }
        MatrixStack.Entry pose = stack.peek();
        buffer.vertex(pose.getModel(), (float)x1, (float)y1, (float)z1).color(EDGE[0], EDGE[1], EDGE[2], 1.0f);
        buffer.vertex(pose.getModel(), (float)x2, (float)y2, (float)z2).color(EDGE[0], EDGE[1], EDGE[2], 1.0f);
    }
}
