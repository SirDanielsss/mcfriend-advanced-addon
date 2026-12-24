/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.mixin;

import net.minecraft.block.BlockState;
import net.minecraft.entity.FallingBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={FallingBlockEntity.class})
public interface FallingBlockAccess {
    @Accessor(value="block")
    @Mutable
    public void mcfriendBlock(BlockState var1);
}

