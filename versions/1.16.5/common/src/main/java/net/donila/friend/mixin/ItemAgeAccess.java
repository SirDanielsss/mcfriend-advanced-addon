/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.mixin;

import net.minecraft.entity.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={ItemEntity.class})
public interface ItemAgeAccess {
    @Accessor(value="itemAge")
    public void mcfriendAge(int var1);
}

