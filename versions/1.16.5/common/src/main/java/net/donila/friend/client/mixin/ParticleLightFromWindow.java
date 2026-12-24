/*
 * Decompiled with CFR 0.152.
 * Порт 1.21.1 -> 1.16.5 (yarn), сверено javap:
 * - Particle: protected double x/y/z, protected final ClientWorld world, protected int getBrightness(float) — без изменений.
 * - BlockPos.ofFloored (1.17+) -> new BlockPos(double,double,double).
 * - ClientWorld.isChunkLoaded(BlockPos) (1.21) -> isChunkLoaded(int chunkX, int chunkZ).
 * - WorldRenderer.getLightmapCoordinates(BlockRenderView, BlockPos) — есть в 1.16.5.
 */
package net.donila.friend.client.mixin;

import net.donila.friend.platform.ClientOnly;

import net.donila.friend.client.okno.WorldCopy;
import net.donila.friend.client.okno.BoryaWindowScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@ClientOnly
@Mixin(value={Particle.class})
public abstract class ParticleLightFromWindow {
    @Shadow
    protected double x;
    @Shadow
    protected double y;
    @Shadow
    protected double z;
    @Shadow
    @Final
    protected ClientWorld world;

    @Inject(method={"getBrightness"}, at={@At(value="HEAD")}, cancellable=true)
    private void mcfriendLightNWindow(float share2, CallbackInfoReturnable<Integer> answer) {
        if (!(MinecraftClient.getInstance().currentScreen instanceof BoryaWindowScreen)) {
            return;
        }
        BlockPos where = new BlockPos(this.x, this.y, this.z);
        if (!this.world.isChunkLoaded(where.getX() >> 4, where.getZ() >> 4) && WorldCopy.HE.exists(where)) {
            answer.setReturnValue(WorldRenderer.getLightmapCoordinates((BlockRenderView)WorldCopy.HE, (BlockPos)where));
        }
    }
}
