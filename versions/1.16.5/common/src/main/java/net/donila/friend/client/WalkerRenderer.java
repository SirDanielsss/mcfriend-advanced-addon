/*
 * Decompiled with CFR 0.152.
 * Ported to 1.16.5 (yarn 1.16.5+build.10).
 */
package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;

import net.donila.friend.entity.WalkerEntity;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Quaternion;
import net.minecraft.util.math.Vec3f;

@ClientOnly
public class WalkerRenderer
extends BipedEntityRenderer<WalkerEntity, PlayerEntityModel<WalkerEntity>> {
    private static final Identifier TEXTURE = new Identifier("textures/entity/alex.png");
    private final Identifier skin;

    public WalkerRenderer(EntityRenderDispatcher dispatcher) {
        this(dispatcher, TEXTURE);
    }

    protected WalkerRenderer(EntityRenderDispatcher dispatcher, Identifier skin) {
        this(dispatcher, skin, new PlayerEntityModel<>(0.0f, true));
    }

    protected WalkerRenderer(EntityRenderDispatcher dispatcher, Identifier skin, PlayerEntityModel<WalkerEntity> model) {
        super(dispatcher, model, 0.5f);
        this.skin = skin;
    }

    public Identifier getTexture(WalkerEntity entity) {
        return this.skin;
    }

    @Override
    protected void setupTransforms(WalkerEntity walker, MatrixStack stack, float bob, float bodyRot, float partial) {
        float swim = walker.getLeaningPitch(partial);
        if (swim <= 0.0f) {
            super.setupTransforms(walker, stack, bob, bodyRot, partial);
            return;
        }
        super.setupTransforms(walker, stack, bob, bodyRot, partial);
        float lie = walker.isTouchingWater() ? -90.0f - walker.getPitch(partial) : -90.0f;
        stack.multiply(new Quaternion(Vec3f.POSITIVE_X, MathHelper.lerp(swim, 0.0f, lie), true));
        if (walker.isInSwimmingPose()) {
            stack.translate(0.0f, -1.0f, 0.3f);
        }
    }
}