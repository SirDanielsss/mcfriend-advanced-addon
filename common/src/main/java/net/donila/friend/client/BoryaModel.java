package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;

import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.module.emotecraft.BoryaGesture;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.Items;

/**
 * Тонкая модель игрока и хвост из трёх костей, потомок {@code body}.
 * Сечение 2×2, длина с кончиком ровно 1 блок. Полоса UV x56…63, y16…47 той же текстуры 64×64.
 */
@ClientOnly
final class BoryaModel extends PlayerModel<WalkerEntity> {
    private static final float DEG = (float) (Math.PI / 180.0);
    /** Покой: назад и чуть вверх, затем загиб. Углы в радианах. */
    private static final float REST_1 = 1.6580628F;
    private static final float REST_2 = 0.7853982F;
    private static final float REST_3 = 0.5235988F;
    /** Сон и плавание: хвост вдоль ног, кончик чуть внутрь. */
    private static final float TUCK_1 = 0.2443461F;
    private static final float TUCK_2 = -0.0698132F;
    private static final float TUCK_3 = -0.2443461F;
    private static final float IDLE_STEP = (float) (Math.PI * 2.0 / 40.0);
    private static final float WALK_SWING = 0.6662F;
    private static final float BREATH_STEP = (float) (Math.PI * 2.0 / 80.0);

    private final ModelPart tail1;
    private final ModelPart tail2;
    private final ModelPart tail3;
    /** Сглаженный вес прижатия на этот кадр, 0…1. */
    private float tailBlend;

    BoryaModel(ModelPart root) {
        super(root, true);
        this.tail1 = this.body.getChild("tail_1");
        this.tail2 = this.tail1.getChild("tail_2");
        this.tail3 = this.tail2.getChild("tail_3");
    }

    static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = PlayerModel.createMesh(CubeDeformation.NONE, true);
        PartDefinition body = mesh.getRoot().getChild("body");
        PartDefinition tail1 = body.addOrReplaceChild(
            "tail_1",
            CubeListBuilder.create().texOffs(56, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, 10.0F, 2.0F, REST_1, 0.0F, 0.0F)
        );
        PartDefinition tail2 = tail1.addOrReplaceChild(
            "tail_2",
            CubeListBuilder.create().texOffs(56, 23).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, REST_2, 0.0F, 0.0F)
        );
        tail2.addOrReplaceChild(
            "tail_3",
            CubeListBuilder.create()
                .texOffs(56, 30)
                .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F)
                .texOffs(56, 36)
                .addBox(-1.0F, 4.0F, -1.0F, 2.0F, 2.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, REST_3, 0.0F, 0.0F)
        );
        return LayerDefinition.create(mesh, 64, 64);
    }

    public void prepareMobModel(WalkerEntity who, float step2, float span, float share2) {
        this.rightArmPose = who.isUsingItem() && who.getUseItem().is(Items.BOW) ? ArmPose.BOW_AND_ARROW : ArmPose.EMPTY;
        this.leftArmPose = who.isUsingItem() && who.getUsedItemHand() == InteractionHand.OFF_HAND && who.getUseItem().is(Items.SHIELD) ? ArmPose.BLOCK : ArmPose.EMPTY;
        super.prepareMobModel(who, step2, span, share2);
        float raw = who.tailTuckAmount(share2);
        this.tailBlend = raw * raw * (3.0F - 2.0F * raw);
    }

    public void setupAnim(WalkerEntity who, float step2, float span, float time, float head, float tilt) {
        super.setupAnim(who, step2, span, time, head, tilt);
        if (who.hasPose(Pose.SLEEPING)) {
            for (ModelPart parts2 : List.of(this.rightArm, this.leftArm, this.rightLeg, this.leftLeg)) {
                parts2.xRot = 0.0F;
                parts2.yRot = 0.0F;
                parts2.zRot = 0.0F;
            }

            this.rightSleeve.copyFrom(this.rightArm);
            this.leftSleeve.copyFrom(this.leftArm);
            this.rightPants.copyFrom(this.rightLeg);
            this.leftPants.copyFrom(this.leftLeg);
        } else if (who.hasPose(Pose.SITTING)) {
            this.rightLeg.xRot = -1.4137167F;
            this.rightLeg.yRot = 0.31415927F;
            this.rightLeg.zRot = 0.07853982F;
            this.leftLeg.xRot = -1.4137167F;
            this.leftLeg.yRot = -0.31415927F;
            this.leftLeg.zRot = -0.07853982F;
            this.rightArm.xRot = -0.35F;
            this.leftArm.xRot = -0.35F;
            this.rightArm.zRot = 0.05F;
            this.leftArm.zRot = -0.05F;
            this.rightSleeve.copyFrom(this.rightArm);
            this.leftSleeve.copyFrom(this.leftArm);
            this.rightPants.copyFrom(this.rightLeg);
            this.leftPants.copyFrom(this.leftLeg);
        } else {
            boolean show3 = who instanceof BoryaEntity borya && borya.show3();
            if (show3
                || who.getOffhandItem().is(ItemTags.FLOWERS)
                || who.getOffhandItem().is(ItemTags.FISHES)
                || who.getOffhandItem().is(ItemTags.SWORDS)
                || who.getOffhandItem().is(ItemTags.AXES)) {
                this.leftArm.xRot = -0.8F;
                this.leftArm.yRot = 0.0F;
                this.leftArm.zRot = 0.0F;
                this.leftSleeve.copyFrom(this.leftArm);
            }
        }
        if (who instanceof BoryaEntity borya && !who.isSleeping() && !who.isUsingItem()
                && !who.isInWater() && !who.isPassenger() && !who.hasPose(Pose.SITTING)) {
            this.animateGesture(borya, time);
        }
        this.swayTail(who, step2, span, time);
    }

    private void animateGesture(BoryaEntity borya, float time) {
        BoryaGesture gesture = borya.currentGesture();
        if (gesture == null) return;
        float elapsed = Mth.clamp(time - borya.gestureStartedAt(), 0.0F, gesture.duration());
        float weight = Mth.clamp(Math.min(elapsed, gesture.duration() - elapsed) / 5.0F, 0.0F, 1.0F);
        switch (gesture) {
            case WAVE -> {
                this.rightArm.xRot = Mth.lerp(weight, this.rightArm.xRot, -2.35F);
                this.rightArm.zRot += weight * (-0.55F + 0.3F * Mth.sin(elapsed * 0.75F));
            }
            case DANCE -> {
                float swing = Mth.sin(elapsed * 0.44F);
                this.rightArm.xRot += weight * (-0.7F + 0.7F * swing);
                this.leftArm.xRot += weight * (-0.7F - 0.7F * swing);
                this.rightArm.zRot -= weight * 0.45F;
                this.leftArm.zRot += weight * 0.45F;
                this.rightLeg.xRot += weight * 0.24F * swing;
                this.leftLeg.xRot -= weight * 0.24F * swing;
            }
            case CHEER -> {
                this.rightArm.xRot = Mth.lerp(weight, this.rightArm.xRot, -2.75F);
                this.leftArm.xRot = Mth.lerp(weight, this.leftArm.xRot, -2.75F);
            }
            case STRETCH -> {
                this.rightArm.xRot = Mth.lerp(weight, this.rightArm.xRot, -2.25F);
                this.leftArm.xRot = Mth.lerp(weight, this.leftArm.xRot, -2.25F);
                this.rightArm.zRot -= weight * 0.5F;
                this.leftArm.zRot += weight * 0.5F;
            }
        }
        this.rightSleeve.copyFrom(this.rightArm);
        this.leftSleeve.copyFrom(this.leftArm);
        this.rightPants.copyFrom(this.rightLeg);
        this.leftPants.copyFrom(this.leftLeg);
    }

    /**
     * Покачивание в покое и на ходу, с переходом к прижатой позе.
     * Амплитуды в градусах: первая кость вокруг вертикали (yRot), вторая и третья вбок (zRot).
     */
    private void swayTail(WalkerEntity who, float step2, float span, float time) {
        float amount = Mth.clamp(span, 0.0F, 1.0F);
        float idle = time * IDLE_STEP;
        float walk = step2 * WALK_SWING;
        float t = this.tailBlend;

        float sway1X = REST_1 + degrees(amount, 2.0F * Mth.sin(idle + 1.05F), 4.0F * Mth.sin(2.0F * walk + 0.6F));
        float sway1Y = degrees(amount, 7.0F * Mth.sin(idle), 12.0F * Mth.sin(walk));
        float sway2X = REST_2 + degrees(amount, 3.0F * Mth.sin(idle - 0.2F), 5.0F * Mth.sin(2.0F * walk));
        float sway2Z = degrees(amount, 10.0F * Mth.sin(idle - 0.9F), 17.0F * Mth.sin(walk - 0.9F));
        float sway3X = REST_3 + degrees(amount, 4.0F * Mth.sin(idle - 0.5F), 7.0F * Mth.sin(2.0F * walk - 0.5F));
        float sway3Z = degrees(amount, 14.0F * Mth.sin(idle - 1.8F), 24.0F * Mth.sin(walk - 1.8F));

        this.tail1.xRot = Mth.lerp(t, sway1X, TUCK_1);
        this.tail1.yRot = Mth.lerp(t, sway1Y, 0.0F);
        this.tail1.zRot = 0.0F;
        this.tail2.xRot = Mth.lerp(t, sway2X, TUCK_2);
        this.tail2.yRot = 0.0F;
        this.tail2.zRot = Mth.lerp(t, sway2Z, 0.0F);
        this.tail3.xRot = Mth.lerp(t, sway3X, TUCK_3);
        this.tail3.yRot = 0.0F;
        this.tail3.zRot = Mth.lerp(t, sway3Z, 0.0F);

        if (who.hasPose(Pose.SLEEPING)) {
            float breath = time * BREATH_STEP;
            this.tail1.xRot += Mth.sin(breath) * DEG * t;
            this.tail2.xRot += Mth.sin(breath - 0.4F) * 1.5F * DEG * t;
            this.tail3.xRot += Mth.sin(breath - 0.9F) * 2.5F * DEG * t;
            this.tail3.zRot += Mth.sin(breath - 1.4F) * 1.5F * DEG * t;
        }
    }

    private static float degrees(float amount, float idleDeg, float walkDeg) {
        return Mth.lerp(amount, idleDeg, walkDeg) * DEG;
    }
}
