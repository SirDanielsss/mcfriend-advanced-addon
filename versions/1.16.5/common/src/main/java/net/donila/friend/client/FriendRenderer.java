/*
 * Decompiled with CFR 0.152.
 * Ported to 1.16.5 (yarn 1.16.5+build.10).
 */
package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;

import net.donila.friend.entity.FriendEntity;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.util.Identifier;

@ClientOnly
public class FriendRenderer
extends BipedEntityRenderer<FriendEntity, PlayerEntityModel<FriendEntity>> {
    private static final Identifier TEXTURE = new Identifier("textures/entity/steve.png");

    public FriendRenderer(EntityRenderDispatcher dispatcher) {
        super(dispatcher, new PlayerEntityModel<>(0.0f, false), 0.5f);
    }

    public Identifier getTexture(FriendEntity entity) {
        return TEXTURE;
    }
}