package net.donila.friend.mixin;

import net.donila.friend.home.Placed;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public abstract class BlockItemPlacing {
    @Inject(method = "place", at = @At("HEAD"))
    private void mcfriend$began(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (context.getPlayer() != null && !context.getLevel().isClientSide()) {
            Placed.placesBegan();
        }
    }

    @Inject(method = "place", at = @At("RETURN"))
    private void mcfriend$ended(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (context.getPlayer() != null && !context.getLevel().isClientSide()) {
            Placed.placesEnded();
        }
    }
}
