package net.donila.friend.fabric;

import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;

/**
 * Minimal 1.16.5 mob renderer used to bring the client up before the full client pass
 * (custom models/features) is ported. Renders the entity with a biped/player model and a skin.
 */
public class SimpleMobRenderer<T extends MobEntity, M extends BipedEntityModel<T>> extends MobEntityRenderer<T, M> {

    private final Identifier texture;

    public SimpleMobRenderer(EntityRenderDispatcher dispatcher, M model, float shadowRadius, Identifier texture) {
        super(dispatcher, model, shadowRadius);
        this.texture = texture;
    }

    @Override
    public Identifier getTexture(T entity) {
        return this.texture;
    }
}