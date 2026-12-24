package net.donila.friend.client;

import net.donila.friend.platform.Client;

import net.donila.friend.platform.Platform;

import net.donila.friend.platform.ClientOnly;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.donila.friend.McFriend;
import net.donila.friend.home.BoryaBeds;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.Vec3;

@ClientOnly
public final class BedPawRenderer {
    private static final ResourceLocation PAW = McFriend.id("textures/block/borya_paw.png");
    private static final float PIXELS = 0.015625F;
    static final float WIDTH = 0.375F;
    static final float LENGTH = 0.328125F;
    static final float OFF_FROM_HEADBOARD = 0.1015625F;
    static final float HEIGHT = 0.5665F;
    private static final double SAW = 48.0;
    private static long[] bed = new long[0];

    private BedPawRenderer() {
    }

    public static void accept(BoryaBeds packet) {
        bed = packet.heads();
    }

    public static void forget() {
        bed = new long[0];
    }

    static float[][] corner(Direction look3) {
        float towardHeadboardX = look3.getStepX();
        float towardHeadboardZ = look3.getStepZ();
        float acrossX = -towardHeadboardZ;
        float acrossZ = towardHeadboardX;
        float[][] texture2 = new float[][]{{0.0F, 0.0F}, {1.0F, 0.0F}, {1.0F, 1.0F}, {0.0F, 1.0F}};
        float[][] corner = new float[4][];

        for (int i = 0; i < 4; i++) {
            float across = (texture2[i][0] - 0.5F) * 0.375F;
            float offFromHeadboard = 0.1015625F + texture2[i][1] * 0.328125F;
            float x = 0.5F + towardHeadboardX * (0.5F - offFromHeadboard) + acrossX * across;
            float z = 0.5F + towardHeadboardZ * (0.5F - offFromHeadboard) + acrossZ * across;
            corner[i] = new float[]{x, z, texture2[i][0], texture2[i][1]};
        }

        return corner;
    }

    public static void render(Client.WorldRender context) {
        if (bed.length != 0) {
            ClientLevel world3 = context.world();
            MultiBufferSource buffers = context.consumers();
            if (world3 != null && buffers != null) {
                Vec3 camera = context.camera().getPosition();
                PoseStack stack = context.matrixStack();
                VertexConsumer brush = null;

                for (long toward : bed) {
                    BlockPos where = BlockPos.of(toward);
                    if (!(where.distToCenterSqr(camera) > 2304.0)) {
                        BlockState s = world3.getBlockState(where);
                        if (s.getBlock() instanceof BedBlock && s.getValue(BedBlock.PART) == BedPart.HEAD) {
                            if (brush == null) {
                                brush = buffers.getBuffer(RenderType.entityCutoutNoCull(PAW));
                            }

                            int lightN = LevelRenderer.getLightColor(world3, where);
                            stack.pushPose();
                            stack.translate(where.getX() - camera.x, where.getY() - camera.y, where.getZ() - camera.z);
                            Pose pose = stack.last();

                            for (float[] by : corner((Direction)s.getValue(BedBlock.FACING))) {
                                brush.addVertex(pose, by[0], 0.5665F, by[1])
                                    .setColor(255, 255, 255, 255)
                                    .setUv(by[2], by[3])
                                    .setOverlay(OverlayTexture.NO_OVERLAY)
                                    .setLight(lightN)
                                    .setNormal(pose, 0.0F, 1.0F, 0.0F);
                            }

                            stack.popPose();
                        }
                    }
                }
            }
        }
    }
}
