/*
 * Decompiled with CFR 0.152.
 * Ported to 1.16.5 yarn: Vec3i.getSquaredDistance(Position,boolean),
 * MatrixStack.Entry.getModel()/getNormal().
 */
package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;

import net.donila.friend.McFriend;
import net.donila.friend.home.BoryaBeds;
import net.donila.friend.platform.Client;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.BedPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.state.property.Property;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockRenderView;

@ClientOnly
public final class BedPawRenderer {
    private static final Identifier PAW = McFriend.id("textures/block/borya_paw.png");
    private static final float PIXELS = 0.015625f;
    static final float WIDTH = 0.375f;
    static final float LENGTH = 0.328125f;
    static final float OFF_FROM_HEADBOARD = 0.1015625f;
    static final float HEIGHT = 0.5665f;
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
        float towardHeadboardX = look3.getOffsetX();
        float towardHeadboardZ = look3.getOffsetZ();
        float acrossX = -towardHeadboardZ;
        float acrossZ = towardHeadboardX;
        float[][] texture2 = new float[][]{{0.0f, 0.0f}, {1.0f, 0.0f}, {1.0f, 1.0f}, {0.0f, 1.0f}};
        float[][] corner = new float[4][];
        for (int i = 0; i < 4; ++i) {
            float across = (texture2[i][0] - 0.5f) * 0.375f;
            float offFromHeadboard = 0.1015625f + texture2[i][1] * 0.328125f;
            float x = 0.5f + towardHeadboardX * (0.5f - offFromHeadboard) + acrossX * across;
            float z = 0.5f + towardHeadboardZ * (0.5f - offFromHeadboard) + acrossZ * across;
            corner[i] = new float[]{x, z, texture2[i][0], texture2[i][1]};
        }
        return corner;
    }

    public static void render(Client.WorldRender context) {
        if (bed.length == 0) {
            return;
        }
        ClientWorld world3 = context.world();
        VertexConsumerProvider buffers = context.consumers();
        if (world3 == null || buffers == null) {
            return;
        }
        Vec3d camera = context.camera().getPos();
        MatrixStack stack = context.matrixStack();
        VertexConsumer brush = null;
        for (long toward : bed) {
            BlockState s;
            BlockPos where = BlockPos.fromLong((long)toward);
            if (where.getSquaredDistance(camera, false) > 2304.0 || !((s = world3.getBlockState(where)).getBlock() instanceof BedBlock) || s.get((Property)BedBlock.PART) != BedPart.HEAD) continue;
            if (brush == null) {
                brush = buffers.getBuffer(RenderLayer.getEntityCutoutNoCull((Identifier)PAW));
            }
            int lightN = WorldRenderer.getLightmapCoordinates((BlockRenderView)world3, (BlockPos)where);
            stack.push();
            stack.translate((double)where.getX() - camera.x, (double)where.getY() - camera.y, (double)where.getZ() - camera.z);
            MatrixStack.Entry pose = stack.peek();
            for (float[] by : BedPawRenderer.corner((Direction)s.get((Property)BedBlock.FACING))) {
                brush.vertex(pose.getModel(), by[0], 0.5665f, by[1]).color(255, 255, 255, 255).texture(by[2], by[3]).overlay(OverlayTexture.DEFAULT_UV).light(lightN).normal(pose.getNormal(), 0.0f, 1.0f, 0.0f);
            }
            stack.pop();
        }
    }
}
