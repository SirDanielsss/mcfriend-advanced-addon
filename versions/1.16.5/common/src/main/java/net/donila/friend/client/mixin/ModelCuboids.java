/*
 * Accessor for 1.16.5 ModelPart private cuboid/children lists (forEachCuboid is 1.17+).
 * Used by Heads to walk head cuboids. Needs registration in the client mixin config.
 */
package net.donila.friend.client.mixin;

import net.donila.friend.platform.ClientOnly;

import it.unimi.dsi.fastutil.objects.ObjectList;
import net.minecraft.client.model.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@ClientOnly
@Mixin(value={ModelPart.class})
public interface ModelCuboids {
    @Accessor(value="cuboids")
    public ObjectList<ModelPart.Cuboid> mcfriend$cuboids();

    @Accessor(value="children")
    public ObjectList<ModelPart> mcfriend$children();
}