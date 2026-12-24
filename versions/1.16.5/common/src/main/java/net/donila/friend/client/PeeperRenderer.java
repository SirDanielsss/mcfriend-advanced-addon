/*
 * Decompiled with CFR 0.152.
 * Ported to 1.16.5 (yarn 1.16.5+build.10).
 */
package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;

import net.donila.friend.face.Peeper;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.util.Identifier;

@ClientOnly
public class PeeperRenderer
extends BipedEntityRenderer<Peeper, PlayerEntityModel<Peeper>> {
    public PeeperRenderer(EntityRenderDispatcher dispatcher) {
        super(dispatcher, new PlayerEntityModel<>(0.0f, true), 0.5f);
        this.addFeature(new FaceLayer<>(this));
    }

    @Override
    public Identifier getTexture(Peeper peeper) {
        return BoryaSkin.selected().texture();
    }
}