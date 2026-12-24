package net.donila.friend.client.mixin;

import net.donila.friend.platform.ClientOnly;

import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@ClientOnly
@Mixin(AgeableListModel.class)
public interface ModelHeads {
    @Invoker("headParts")
    Iterable<ModelPart> mcfriend$headParts();
}
