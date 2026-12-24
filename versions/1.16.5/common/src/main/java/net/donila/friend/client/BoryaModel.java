/*
 * Decompiled with CFR 0.152.
 * Ported to 1.16.5 (yarn 1.16.5+build.10).
 */
package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;

import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.module.emotecraft.BoryaGesture;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.EntityPose;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.tag.ItemTags;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;

@ClientOnly
final class BoryaModel
extends PlayerEntityModel<WalkerEntity> {
    private static final float HAND_AHEAD = -0.8f;
    private static final float DEG = (float)(Math.PI / 180.0);
    /** 2π/40 — период idle 2 секунды. */
    private static final float IDLE_STEP = (float)(Math.PI * 2.0 / 40.0);
    /** 2π/80 — дыхание во сне, период 4 секунды. */
    private static final float SLEEP_STEP = (float)(Math.PI * 2.0 / 80.0);
    private static final float TAIL1_REST = 1.6580628f;
    private static final float TAIL2_REST = 0.7853982f;
    private static final float TAIL3_REST = 0.5235988f;
    private static final float TAIL1_TUCK = 0.2443461f;
    private static final float TAIL2_TUCK = -0.0698132f;
    private static final float TAIL3_TUCK = -0.2443461f;

    private final ModelPart tail1;
    private final ModelPart tail2;
    private final ModelPart tail3;
    /** Сглаженный вес позы «хвост прижат» на этот кадр. */
    private float tuck;

    BoryaModel(float gap) {
        super(gap, true);
        // В yarn 1.16.5 тело называется body (torso — имя более новых версий).
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.tail1 = tailBone(56, 16, 0.0f, 10.0f, 2.0f, 5.0f, TAIL1_REST);
        this.tail2 = tailBone(56, 23, 0.0f, 5.0f, 0.0f, 5.0f, TAIL2_REST);
        this.tail3 = tailBone(56, 30, 0.0f, 5.0f, 0.0f, 4.0f, TAIL3_REST);
        ModelPart tip = new ModelPart(this, 56, 36);
        tip.addCuboid(-1.0f, 4.0f, -1.0f, 2.0f, 2.0f, 2.0f);
        this.tail3.addChild(tip);
        this.tail2.addChild(this.tail3);
        this.tail1.addChild(this.tail2);
        this.body.addChild(this.tail1);
    }

    private ModelPart tailBone(int u, int v, float pivotX, float pivotY, float pivotZ, float length, float restPitch) {
        ModelPart bone = new ModelPart(this, u, v);
        bone.setPivot(pivotX, pivotY, pivotZ);
        bone.addCuboid(-1.0f, 0.0f, -1.0f, 2.0f, length, 2.0f);
        bone.pitch = restPitch;
        return bone;
    }

    @Override
    public void animateModel(WalkerEntity who, float step2, float span, float share2) {
        this.rightArmPose = who.isUsingItem() && who.getActiveItem().getItem() == Items.BOW ? BipedEntityModel.ArmPose.BOW_AND_ARROW : BipedEntityModel.ArmPose.EMPTY;
        this.leftArmPose = who.isUsingItem() && who.getActiveHand() == Hand.OFF_HAND && who.getActiveItem().getItem() == Items.SHIELD ? BipedEntityModel.ArmPose.BLOCK : BipedEntityModel.ArmPose.EMPTY;
        super.animateModel(who, step2, span, share2);
        float linear = MathHelper.lerp(share2, who.prevTailTuck(), who.tailTuck());
        this.tuck = linear * linear * (3.0f - 2.0f * linear);
    }

    @Override
    public void setAngles(WalkerEntity who, float step2, float span, float time, float head, float tilt) {
        BoryaEntity borya;
        boolean show3;
        super.setAngles(who, step2, span, time, head, tilt);
        if (who.getPose() == EntityPose.SLEEPING) {
            for (ModelPart parts2 : List.of(this.rightArm, this.leftArm, this.rightLeg, this.leftLeg)) {
                parts2.pitch = 0.0f;
                parts2.yaw = 0.0f;
                parts2.roll = 0.0f;
            }
            this.rightSleeve.copyTransform(this.rightArm);
            this.leftSleeve.copyTransform(this.leftArm);
            this.rightPants.copyTransform(this.rightLeg);
            this.leftPants.copyTransform(this.leftLeg);
        } else {
            boolean bl = show3 = who instanceof BoryaEntity && (borya = (BoryaEntity)who).show3();
            if (show3 || who.getOffHandStack().getItem().isIn(ItemTags.FLOWERS) || who.getOffHandStack().getItem().isIn(ItemTags.FISHES) || who.getOffHandStack().getItem() instanceof SwordItem || who.getOffHandStack().getItem() instanceof AxeItem) {
                this.leftArm.pitch = HAND_AHEAD;
                this.leftArm.yaw = 0.0f;
                this.leftArm.roll = 0.0f;
                this.leftSleeve.copyTransform(this.leftArm);
            }
        }
        if (who instanceof BoryaEntity && !who.isSleeping() && !who.isUsingItem()
                && !who.isTouchingWater() && !who.hasVehicle()) {
            this.animateGesture((BoryaEntity) who, time);
        }
        this.poseTail(who, step2, span, time);
    }

    private void animateGesture(BoryaEntity borya, float time) {
        BoryaGesture gesture = borya.currentGesture();
        if (gesture == null) return;
        float elapsed = MathHelper.clamp(time - borya.gestureStartedAt(), 0.0F, gesture.duration());
        float weight = MathHelper.clamp(Math.min(elapsed, gesture.duration() - elapsed) / 5.0F, 0.0F, 1.0F);
        switch (gesture) {
            case WAVE:
                this.rightArm.pitch = MathHelper.lerp(weight, this.rightArm.pitch, -2.35F);
                this.rightArm.roll += weight * (-0.55F + 0.3F * MathHelper.sin(elapsed * 0.75F));
                break;
            case DANCE:
                float swing = MathHelper.sin(elapsed * 0.44F);
                this.rightArm.pitch += weight * (-0.7F + 0.7F * swing);
                this.leftArm.pitch += weight * (-0.7F - 0.7F * swing);
                this.rightArm.roll -= weight * 0.45F;
                this.leftArm.roll += weight * 0.45F;
                this.rightLeg.pitch += weight * 0.24F * swing;
                this.leftLeg.pitch -= weight * 0.24F * swing;
                break;
            case CHEER:
                this.rightArm.pitch = MathHelper.lerp(weight, this.rightArm.pitch, -2.75F);
                this.leftArm.pitch = MathHelper.lerp(weight, this.leftArm.pitch, -2.75F);
                break;
            case STRETCH:
                this.rightArm.pitch = MathHelper.lerp(weight, this.rightArm.pitch, -2.25F);
                this.leftArm.pitch = MathHelper.lerp(weight, this.leftArm.pitch, -2.25F);
                this.rightArm.roll -= weight * 0.5F;
                this.leftArm.roll += weight * 0.5F;
                break;
        }
        this.rightSleeve.copyTransform(this.rightArm);
        this.leftSleeve.copyTransform(this.leftArm);
        this.rightPants.copyTransform(this.rightLeg);
        this.leftPants.copyTransform(this.leftLeg);
    }

    /**
     * Качание idle/walk, затем смешение с позой «прижат» (сон и плавание).
     * Амплитуды в градусах, фазы синуса — в радианах, как в tail.bbmodel.
     */
    private void poseTail(WalkerEntity who, float step, float span, float time) {
        float wi = time * IDLE_STEP;
        float ww = step * 0.6662f;
        float amount = MathHelper.clamp(span, 0.0f, 1.0f);
        float weight = this.tuck;
        float tail1Pitch = TAIL1_REST + deg(mix(amount, 2.0f * MathHelper.sin(wi + 1.05f), 4.0f * MathHelper.sin(ww * 2.0f + 0.6f)));
        float tail1Yaw = deg(mix(amount, 7.0f * MathHelper.sin(wi), 12.0f * MathHelper.sin(ww)));
        float tail2Pitch = TAIL2_REST + deg(mix(amount, 3.0f * MathHelper.sin(wi - 0.2f), 5.0f * MathHelper.sin(ww * 2.0f)));
        float tail2Roll = deg(mix(amount, 10.0f * MathHelper.sin(wi - 0.9f), 17.0f * MathHelper.sin(ww - 0.9f)));
        float tail3Pitch = TAIL3_REST + deg(mix(amount, 4.0f * MathHelper.sin(wi - 0.5f), 7.0f * MathHelper.sin(ww * 2.0f - 0.5f)));
        float tail3Roll = deg(mix(amount, 14.0f * MathHelper.sin(wi - 1.8f), 24.0f * MathHelper.sin(ww - 1.8f)));
        this.tail1.pitch = MathHelper.lerp(weight, tail1Pitch, TAIL1_TUCK);
        this.tail1.yaw = MathHelper.lerp(weight, tail1Yaw, 0.0f);
        this.tail1.roll = 0.0f;
        this.tail2.pitch = MathHelper.lerp(weight, tail2Pitch, TAIL2_TUCK);
        this.tail2.yaw = 0.0f;
        this.tail2.roll = MathHelper.lerp(weight, tail2Roll, 0.0f);
        this.tail3.pitch = MathHelper.lerp(weight, tail3Pitch, TAIL3_TUCK);
        this.tail3.yaw = 0.0f;
        this.tail3.roll = MathHelper.lerp(weight, tail3Roll, 0.0f);
        if (who.getPose() != EntityPose.SLEEPING) {
            return;
        }
        float breath = time * SLEEP_STEP;
        this.tail1.pitch += weight * deg(MathHelper.sin(breath));
        this.tail2.pitch += weight * deg(1.5f * MathHelper.sin(breath - 0.4f));
        this.tail3.pitch += weight * deg(2.5f * MathHelper.sin(breath - 0.9f));
        this.tail3.roll = weight * deg(1.5f * MathHelper.sin(breath - 1.4f));
    }

    private static float mix(float amount, float idle, float walk) {
        return MathHelper.lerp(amount, idle, walk);
    }

    private static float deg(float degrees) {
        return degrees * DEG;
    }
}
