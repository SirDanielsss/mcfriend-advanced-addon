/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.mixin;

import net.minecraft.entity.data.DataTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={DataTracker.class})
public interface SynchedEntityDataAccess {
    @Accessor(value="entries")
    public java.util.Map<Integer, DataTracker.Entry<?>> mcfriendAll();
}

