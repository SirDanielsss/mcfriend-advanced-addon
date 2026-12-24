package net.donila.friend.fabric.mixin;

import net.donila.friend.fabric.FabricRegistry;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.util.collection.DefaultedList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 1.16.5 Fabric API 0.42 lacks ItemGroupEvents — append mod entries via ItemGroup.appendStacks. */
@Mixin(ItemGroup.class)
public abstract class ItemGroupAppendStacksMixin {

    @Inject(method = "appendStacks", at = @At("RETURN"))
    private void mcfriend$append(DefaultedList<ItemStack> stacks, CallbackInfo ci) {
        FabricRegistry.fireTab((ItemGroup) (Object) this, stacks);
    }
}