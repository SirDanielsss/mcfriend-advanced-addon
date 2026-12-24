package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Iterator;
import net.donila.friend.client.mixin.ModelHeads;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

@ClientOnly
public final class Heads {
    private static final float ROD = 1.501F;

    private Heads() {
    }

    public static Vec3 where(Entity who2, float share2) {
        if (!(who2 instanceof LivingEntity alive && !alive.isBaby())) {
            return null;
        } else if (!(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(who2) instanceof LivingEntityRenderer<?, ?> aliveDraws)) {
            return null;
        } else {
            EntityModel model = aliveDraws.getModel();
            float body = Mth.rotLerp(share2, alive.yBodyRotO, alive.yBodyRot);
            float head = Mth.rotLerp(share2, alive.yHeadRotO, alive.yHeadRot);
            float tilt = Mth.lerp(share2, alive.xRotO, alive.getXRot());
            setDown2(model, alive, share2, Mth.wrapDegrees(head - body), tilt);
            PoseStack stack = new PoseStack();
            stack.translate(
                Mth.lerp(share2, alive.xo, alive.getX()),
                Mth.lerp(share2, alive.yo, alive.getY()),
                Mth.lerp(share2, alive.zo, alive.getZ())
            );
            stack.mulPose(Axis.YP.rotationDegrees(180.0F - body));
            stack.scale(-1.0F, -1.0F, 1.0F);
            stack.scale(alive.getScale(), alive.getScale(), alive.getScale());
            stack.translate(0.0F, -1.501F, 0.0F);
            Heads.Best best2 = new Heads.Best();
            if (model instanceof HeadedModel withHead) {
                goAround(withHead.getHead(), stack, best2, false);
            } else if (model instanceof HierarchicalModel<?> tree) {
                goAround(tree.root(), stack, best2, true);
            } else if (model instanceof AgeableListModel<?> list2) {
                Iterator<ModelPart> head2 = ((ModelHeads)list2).mcfriend$headParts().iterator();

                while (head2.hasNext()) {
                    goAround(head2.next(), stack, best2, false);
                }
            }

            return best2.volume < 0.0F ? null : new Vec3(best2.middle.x(), best2.middle.y(), best2.middle.z());
        }
    }

    private static void goAround(ModelPart detail, PoseStack stack, Heads.Best best2, boolean onlyHead) {
        detail.visit(stack, (pose, path, number, cube) -> {
            if (!onlyHead || path.contains("head")) {
                float volume = (cube.maxX - cube.minX) * (cube.maxY - cube.minY) * (cube.maxZ - cube.minZ);
                if (!(volume <= best2.volume)) {
                    best2.volume = volume;
                    best2.middle.set((cube.minX + cube.maxX) / 32.0F, (cube.minY + cube.maxY) / 32.0F, (cube.minZ + cube.maxZ) / 32.0F);
                    pose.pose().transformPosition(best2.middle);
                }
            }
        });
    }

    private static void setDown2(EntityModel model, LivingEntity alive, float share2, float headAside, float tilt) {
        float step2 = alive.walkAnimation.position(share2);
        float span = Math.min(1.0F, alive.walkAnimation.speed(share2));
        float age = alive.tickCount + share2;
        model.prepareMobModel(alive, step2, span, share2);
        model.setupAnim(alive, step2, span, age, headAside, tilt);
    }

    @ClientOnly
    private static final class Best {
        float volume = -1.0F;
        final Vector3f middle = new Vector3f();
    }
}
