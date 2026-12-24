/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.mixin;

import net.donila.friend.platform.ClientOnly;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.AnimalModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@ClientOnly
@Mixin(value={AnimalModel.class})
public interface ModelHeads {
    @Invoker(value="getHeadParts")
    public Iterable<ModelPart> mcfriend$headParts();
}

