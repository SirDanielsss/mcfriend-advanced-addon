/*
 * Decompiled with CFR 0.152.
 * Ported to 1.16.5 yarn: BlockState.getMaterial().isReplaceable(),
 * VertexConsumer 1.16.5 (vertex(double...), next(), float-color full vertex).
 */
package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.platform.Client;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.TexturedRenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockRenderView;
import net.minecraft.world.BlockView;

@ClientOnly
public final class CraftingTableGhost {
    private static final int ALPHA = 120;
    private static boolean wait2;
    private static boolean furnace;

    private CraftingTableGhost() {
    }

    public static void show(boolean on, boolean furnace2) {
        wait2 = on;
        furnace = furnace2;
    }

    public static void forget() {
        wait2 = false;
    }

    public static void render(Client.WorldRender context) {
        BlockHitResult sight2;
        HitResult hitResult;
        if (!wait2) {
            return;
        }
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientWorld world3 = context.world();
        VertexConsumerProvider buffers = context.consumers();
        if (world3 == null || buffers == null || mc.player == null || !((hitResult = mc.crosshairTarget) instanceof BlockHitResult) || (sight2 = (BlockHitResult)hitResult).getType() != HitResult.Type.BLOCK) {
            return;
        }
        BlockPos cell = world3.getBlockState(sight2.getBlockPos()).getMaterial().isReplaceable() ? sight2.getBlockPos() : sight2.getBlockPos().offset(sight2.getSide());
        BlockState craftingTable = (furnace ? Blocks.FURNACE : Blocks.CRAFTING_TABLE).getDefaultState();
        BakedModel model = mc.getBlockRenderManager().getModel(craftingTable);
        Vec3d camera = context.camera().getPos();
        MatrixStack stack = context.matrixStack();
        stack.push();
        stack.translate((double)cell.getX() - camera.x, (double)cell.getY() - camera.y, (double)cell.getZ() - camera.z);
        stack.translate(0.5f, 0.5f, 0.5f);
        stack.scale(0.996f, 0.996f, 0.996f);
        stack.translate(-0.5f, -0.5f, -0.5f);
        ClearView brush = new ClearView(buffers.getBuffer(TexturedRenderLayers.getEntityTranslucentCull()), CraftingTableGhost.may(world3, cell));
        mc.getBlockRenderManager().getModelRenderer().render(stack.peek(), (VertexConsumer)brush, craftingTable, model, 1.0f, 1.0f, 1.0f, WorldRenderer.getLightmapCoordinates((BlockRenderView)world3, (BlockPos)cell), OverlayTexture.DEFAULT_UV);
        stack.pop();
    }

    private static boolean may(ClientWorld world3, BlockPos p) {
        BlockState there2 = world3.getBlockState(p);
        if (!(there2.getMaterial().isReplaceable() && there2.getFluidState().isEmpty() && world3.getBlockState(p.down()).isSideSolidFullSquare((BlockView)world3, p.down(), Direction.UP))) {
            return false;
        }
        return world3.getEntitiesByClass(LivingEntity.class, new Box(p), e -> e instanceof PlayerEntity || e instanceof BoryaEntity).isEmpty();
    }

    @ClientOnly
    private record ClearView(VertexConsumer brush, boolean may) implements VertexConsumer
    {
        private int color2(int a, int r, int g, int b) {
            int ALPHA = a * 120 / 255;
            return this.may ? ALPHA << 24 | r << 16 | g << 8 | b : ALPHA << 24 | r << 16 | g * 2 / 5 << 8 | b * 2 / 5;
        }

        public VertexConsumer vertex(double x, double y, double z) {
            this.brush.vertex(x, y, z);
            return this;
        }

        public VertexConsumer color(int red, int green, int blue, int alpha) {
            int ts = this.color2(alpha, red, green, blue);
            this.brush.color(ts >> 16 & 0xFF, ts >> 8 & 0xFF, ts & 0xFF, ts >>> 24);
            return this;
        }

        public VertexConsumer texture(float u, float v) {
            this.brush.texture(u, v);
            return this;
        }

        public VertexConsumer overlay(int u, int v) {
            this.brush.overlay(u, v);
            return this;
        }

        public VertexConsumer light(int u, int v) {
            this.brush.light(u, v);
            return this;
        }

        public VertexConsumer normal(float x, float y, float z) {
            this.brush.normal(x, y, z);
            return this;
        }

        public void next() {
            this.brush.next();
        }

        public void vertex(float x, float y, float z, float red, float green, float blue, float alpha, float u, float v, int overlay, int light, float normalX, float normalY, float normalZ) {
            int ts = this.color2((int)(alpha * 255.0f), (int)(red * 255.0f), (int)(green * 255.0f), (int)(blue * 255.0f));
            this.brush.vertex(x, y, z, (float)(ts >> 16 & 0xFF) / 255.0f, (float)(ts >> 8 & 0xFF) / 255.0f, (float)(ts & 0xFF) / 255.0f, (float)(ts >>> 24) / 255.0f, u, v, overlay, light, normalX, normalY, normalZ);
        }
    }
}
