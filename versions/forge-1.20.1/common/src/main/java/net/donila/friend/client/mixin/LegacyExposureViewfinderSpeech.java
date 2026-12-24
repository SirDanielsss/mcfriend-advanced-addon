package net.donila.friend.client.mixin;

import net.donila.friend.client.BubbleHud;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "io.github.mortuusars.exposure.camera.viewfinder.ViewfinderOverlay", remap = false)
public abstract class LegacyExposureViewfinderSpeech {
    @Inject(method = "render", at = @At("TAIL"))
    private static void mcfriend$drawSpeech(CallbackInfo ci) {
        Minecraft game = Minecraft.getInstance();
        GuiGraphics graphics = new GuiGraphics(game, game.renderBuffers().bufferSource());
        BubbleHud.drawInViewfinder(graphics);
        graphics.flush();
    }
}
