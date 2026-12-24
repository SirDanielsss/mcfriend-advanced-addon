/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.mixin;

import net.donila.friend.home.Placed;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={WorldChunk.class})
public abstract class ChunkBlockChange {
    @Inject(method={"setBlockState"}, at={@At(value="RETURN")})
    private void mcfriendShiftN(BlockPos pos, BlockState state, boolean moved, CallbackInfoReturnable<BlockState> cir) {
        World world;
        BlockState was = (BlockState)cir.getReturnValue();
        if (was != null && was.getBlock() != state.getBlock() && (world = ((WorldChunk)(Object)this).getWorld()) instanceof ServerWorld) {
            ServerWorld server = (ServerWorld)world;
            Placed.shiftN(server, pos, was, state);
        }
    }
}

