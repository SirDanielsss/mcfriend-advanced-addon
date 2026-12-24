package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;

import net.donila.friend.McFriend;
import net.donila.friend.face.Peeper;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

@ClientOnly
public class PeeperRenderer extends HumanoidMobRenderer<Peeper, PlayerModel<Peeper>> {
    private static final ResourceLocation SKIN = McFriend.id("textures/entity/borya2.png");

    public PeeperRenderer(Context context) {
        super(context, new PlayerModel(context.bakeLayer(ModelLayers.PLAYER_SLIM), true), 0.5F);
        this.addLayer(new FaceLayer(this));
    }

    public ResourceLocation getTextureLocation(Peeper peeper) {
        return SKIN;
    }
}
