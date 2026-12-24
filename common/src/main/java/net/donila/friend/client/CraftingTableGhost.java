package net.donila.friend.client;

import net.donila.friend.platform.Client;

import net.donila.friend.platform.Platform;

import net.donila.friend.platform.ClientOnly;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;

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
        if (wait2) {
            Minecraft mc = Minecraft.getInstance();
            ClientLevel world3 = context.world();
            MultiBufferSource buffers = context.consumers();
            if (world3 != null && buffers != null && mc.player != null && mc.hitResult instanceof BlockHitResult sight2 && sight2.getType() == Type.BLOCK) {
                BlockPos cell = world3.getBlockState(sight2.getBlockPos()).canBeReplaced()
                    ? sight2.getBlockPos()
                    : sight2.getBlockPos().relative(sight2.getDirection());
                BlockState craftingTable = (furnace ? Blocks.FURNACE : Blocks.CRAFTING_TABLE).defaultBlockState();
                BakedModel model = mc.getBlockRenderer().getBlockModel(craftingTable);
                Vec3 camera = context.camera().getPosition();
                PoseStack stack = context.matrixStack();
                stack.pushPose();
                stack.translate(cell.getX() - camera.x, cell.getY() - camera.y, cell.getZ() - camera.z);
                stack.translate(0.5F, 0.5F, 0.5F);
                stack.scale(0.996F, 0.996F, 0.996F);
                stack.translate(-0.5F, -0.5F, -0.5F);
                VertexConsumer brush = new CraftingTableGhost.ClearView(buffers.getBuffer(Sheets.translucentCullBlockSheet()), may(world3, cell));
                mc.getBlockRenderer()
                    .getModelRenderer()
                    .renderModel(
                        stack.last(), brush, craftingTable, model, 1.0F, 1.0F, 1.0F, LevelRenderer.getLightColor(world3, cell), OverlayTexture.NO_OVERLAY
                    );
                stack.popPose();
            }
        }
    }

    private static boolean may(ClientLevel world3, BlockPos p) {
        BlockState there2 = world3.getBlockState(p);
        return there2.canBeReplaced() && there2.getFluidState().isEmpty() && world3.getBlockState(p.below()).isFaceSturdy(world3, p.below(), Direction.UP)
            ? world3.getEntitiesOfClass(LivingEntity.class, new AABB(p), e -> e instanceof Player || e instanceof BoryaEntity).isEmpty()
            : false;
    }

    @ClientOnly
    private record ClearView(VertexConsumer brush, boolean may) implements VertexConsumer {
        private int color2(int a, int r, int g, int b) {
            int ALPHA = a * 120 / 255;
            return this.may ? ALPHA << 24 | r << 16 | g << 8 | b : ALPHA << 24 | r << 16 | g * 2 / 5 << 8 | b * 2 / 5;
        }

        public VertexConsumer addVertex(float x, float y, float z) {
            this.brush.addVertex(x, y, z);
            return this;
        }

        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            int ts = this.color2(alpha, red, green, blue);
            this.brush.setColor(ts >> 16 & 0xFF, ts >> 8 & 0xFF, ts & 0xFF, ts >>> 24);
            return this;
        }

        public VertexConsumer setUv(float u, float v) {
            this.brush.setUv(u, v);
            return this;
        }

        public VertexConsumer setUv1(int u, int v) {
            this.brush.setUv1(u, v);
            return this;
        }

        public VertexConsumer setUv2(int u, int v) {
            this.brush.setUv2(u, v);
            return this;
        }

        public VertexConsumer setNormal(float x, float y, float z) {
            this.brush.setNormal(x, y, z);
            return this;
        }

        public void addVertex(float x, float y, float z, int color, float u, float v, int overlay, int light, float normalX, float normalY, float normalZ) {
            this.brush
                .addVertex(x, y, z, this.color2(color >>> 24, color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF), u, v, overlay, light, normalX, normalY, normalZ);
        }
    }
}
