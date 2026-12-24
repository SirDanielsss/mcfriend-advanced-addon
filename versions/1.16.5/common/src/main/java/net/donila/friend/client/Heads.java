/*
 * Decompiled with CFR 0.152.
 * Ported to 1.16.5 (yarn 1.16.5+build.10).
 */
package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;

import java.nio.FloatBuffer;
import java.util.Iterator;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.donila.friend.client.mixin.ModelCuboids;
import net.donila.friend.client.mixin.ModelHeads;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.AnimalModel;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.ModelWithHead;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Matrix4f;
import net.minecraft.util.math.Quaternion;
import net.minecraft.util.math.Vec3f;
import net.minecraft.util.math.Vec3d;

@ClientOnly
public final class Heads {
    private static final float ROD = 1.501f;

    private Heads() {
    }

    public static Vec3d where(Entity who2, float share2) {
        LivingEntity alive;
        if (!(who2 instanceof LivingEntity) || (alive = (LivingEntity)who2).isBaby()) {
            return null;
        }
        EntityRenderer draws = MinecraftClient.getInstance().getEntityRenderDispatcher().getRenderer(who2);
        if (!(draws instanceof LivingEntityRenderer)) {
            return null;
        }
        LivingEntityRenderer aliveDraws = (LivingEntityRenderer)draws;
        EntityModel model = aliveDraws.getModel();
        float body = MathHelper.lerpAngleDegrees((float)share2, (float)alive.prevBodyYaw, (float)alive.bodyYaw);
        float head = MathHelper.lerpAngleDegrees((float)share2, (float)alive.prevHeadYaw, (float)alive.headYaw);
        float tilt = MathHelper.lerp((float)share2, (float)alive.prevPitch, (float)alive.pitch);
        Heads.setDown2(model, alive, share2, MathHelper.wrapDegrees((float)(head - body)), tilt);
        MatrixStack stack = new MatrixStack();
        stack.translate(MathHelper.lerp((double)share2, (double)alive.prevX, (double)alive.getX()), MathHelper.lerp((double)share2, (double)alive.prevY, (double)alive.getY()), MathHelper.lerp((double)share2, (double)alive.prevZ, (double)alive.getZ()));
        stack.multiply(new Quaternion(Vec3f.POSITIVE_Y, 180.0f - body, true));
        stack.scale(-1.0f, -1.0f, 1.0f);
        stack.scale(alive.getScaleFactor(), alive.getScaleFactor(), alive.getScaleFactor());
        stack.translate(0.0f, -1.501f, 0.0f);
        Best best2 = new Best();
        if (model instanceof ModelWithHead) {
            ModelWithHead withHead = (ModelWithHead)model;
            Heads.goAround(withHead.getHead(), stack, best2, false);
        } else if (model instanceof AnimalModel) {
            AnimalModel list2 = (AnimalModel)model;
            Iterator<ModelPart> head2 = ((ModelHeads)list2).mcfriend$headParts().iterator();
            while (head2.hasNext()) {
                Heads.goAround(head2.next(), stack, best2, false);
            }
        }
        if (best2.volume < 0.0f) {
            return null;
        }
        return new Vec3d((double)best2.middle.getX(), (double)best2.middle.getY(), (double)best2.middle.getZ());
    }

    private static void goAround(ModelPart detail, MatrixStack stack, Best best2, boolean onlyHead) {
        Heads.goAroundParts(detail, stack, best2, onlyHead, "root");
    }

    private static void goAroundParts(ModelPart parts2, MatrixStack stack, Best best2, boolean onlyHead, String path) {
        stack.push();
        parts2.rotate(stack);
        MatrixStack.Entry pose = stack.peek();
        ModelCuboids access = (ModelCuboids)parts2;
        ObjectList<ModelPart.Cuboid> cube2 = access.mcfriend$cuboids();
        for (int number = 0; number < cube2.size(); ++number) {
            ModelPart.Cuboid cube = cube2.get(number);
            if (onlyHead && !path.contains("head")) {
                continue;
            }
            float volume = (cube.maxX - cube.minX) * (cube.maxY - cube.minY) * (cube.maxZ - cube.minZ);
            if (volume <= best2.volume) {
                continue;
            }
            best2.volume = volume;
            best2.middle.set((cube.minX + cube.maxX) / 32.0f, (cube.minY + cube.maxY) / 32.0f, (cube.minZ + cube.maxZ) / 32.0f);
            Heads.shift(pose.getModel(), best2.middle);
        }
        ObjectList<ModelPart> children = access.mcfriend$children();
        for (int number = 0; number < children.size(); ++number) {
            Heads.goAroundParts(children.get(number), stack, best2, onlyHead, path + "/" + number);
        }
        stack.pop();
    }

    private static void shift(Matrix4f matrix, Vec3f point) {
        FloatBuffer buffer = FloatBuffer.allocate(16);
        matrix.writeRowFirst(buffer);
        float x = point.getX();
        float y = point.getY();
        float z = point.getZ();
        point.set(buffer.get(0) * x + buffer.get(1) * y + buffer.get(2) * z + buffer.get(3), buffer.get(4) * x + buffer.get(5) * y + buffer.get(6) * z + buffer.get(7), buffer.get(8) * x + buffer.get(9) * y + buffer.get(10) * z + buffer.get(11));
    }

    private static void setDown2(EntityModel model, LivingEntity alive, float share2, float headAside, float tilt) {
        float step2 = alive.limbAngle - alive.limbDistance * (1.0f - share2);
        float span = Math.min(1.0f, MathHelper.lerp(share2, alive.lastLimbDistance, alive.limbDistance));
        float age = (float)alive.age + share2;
        model.animateModel((Entity)alive, step2, span, share2);
        model.setAngles((Entity)alive, step2, span, age, headAside, tilt);
    }

    @ClientOnly
    private static final class Best {
        float volume = -1.0f;
        final Vec3f middle = new Vec3f();

        private Best() {
        }
    }
}