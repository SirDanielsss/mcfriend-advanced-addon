package net.donila.friend.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import net.donila.friend.McFriend;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;

/**
 * Blur of the picture behind the mod's own screens.
 *
 * <p>1.21 keeps a ready blur chain inside {@code GameRenderer} and the screen just asks for it.
 * 1.20.1 has no such chain, but it does have the post-processing machinery itself, so the chain
 * ships with the mod (two-direction box blur, three passes each way) and is driven from here.
 * The chain is built once and re-sized together with the window.
 *
 * <p>If the chain cannot be built at all, the blur is simply skipped: a missing cosmetic must
 * never take a screen down.
 */
public final class Blur {

    private static final ResourceLocation CHAIN = new ResourceLocation("mcfriend", "shaders/post/blur.json");

    private static PostChain chain;
    private static int width = -1;
    private static int height = -1;
    private static boolean didNotWork;

    private Blur() {
    }

    public static void applied(float partialValues) {
        Minecraft game = Minecraft.getInstance();
        RenderTarget goals2 = game.getMainRenderTarget();
        if (didNotWork || goals2 == null) {
            return;
        }

        try {
            if (chain == null) {
                chain = new PostChain(game.getTextureManager(), game.getResourceManager(), goals2, CHAIN);
                chain.resize(goals2.width, goals2.height);
                width = goals2.width;
                height = goals2.height;
            } else if (width != goals2.width || height != goals2.height) {
                chain.resize(goals2.width, goals2.height);
                width = goals2.width;
                height = goals2.height;
            }

            chain.process(partialValues);
        } catch (Exception couldNot) {
            didNotWork = true;
            if (chain != null) {
                chain.close();
                chain = null;
            }

            McFriend.LOGGER.warn("Размытие фона недоступно, экран рисуется без него", couldNot);
        }
    }
}
