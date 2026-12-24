package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;

import com.mojang.blaze3d.vertex.PoseStack;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.module.exposure.ExposurePose;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

@ClientOnly
public class BoryaRenderer extends WalkerRenderer {
    public BoryaRenderer(Context context) {
        super(context, BoryaSkins.byId(BoryaSkins.DEFAULT_ID).texture(), new BoryaModel(BoryaModel.createBodyLayer().bakeRoot()));
        this.addLayer(new FaceLayer(this));
        this.addLayer(
            new HumanoidArmorLayer(
                this,
                new HumanoidModel(context.bakeLayer(ModelLayers.PLAYER_SLIM_INNER_ARMOR)),
                new HumanoidModel(context.bakeLayer(ModelLayers.PLAYER_SLIM_OUTER_ARMOR)),
                context.getModelManager()
            )
        );
    }

    public ResourceLocation getTextureLocation(WalkerEntity who) {
        return BoryaSkins.get().texture();
    }

    public Vec3 getRenderOffset(WalkerEntity who, float share2Frame) {
        return who.isCrouching() ? new Vec3(0.0, -0.125, 0.0) : super.getRenderOffset(who, share2Frame);
    }

    public void render(WalkerEntity who, float turns, float share2Frame, PoseStack pose, MultiBufferSource buffers, int lightN) {
        ((PlayerModel)this.getModel()).crouching = who.isCrouching();
        Vec3 camera = who instanceof BoryaEntity borya ? ExposurePose.toward(borya) : null;
        if (camera != null && who instanceof BoryaEntity borya) {
            float head = who.yHeadRot;
            float lastHead = who.yHeadRotO;
            float pitch = who.getXRot();
            float lastPitch = who.xRotO;
            try {
                ExposurePose.face(borya, camera);
                super.render(who, turns, share2Frame, pose, buffers, lightN);
            } finally {
                who.yHeadRot = head;
                who.yHeadRotO = lastHead;
                who.setXRot(pitch);
                who.xRotO = lastPitch;
            }
        } else {
            super.render(who, turns, share2Frame, pose, buffers, lightN);
        }
        if (BubbleHud.aboveHead()) {
            Bubbles.draw(who, pose, buffers, lightN);
        }
    }
}
