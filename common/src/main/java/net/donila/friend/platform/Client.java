package net.donila.friend.platform;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.renderer.ShaderInstance;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

/**
 * Client-side services the shared code needs from the loader.
 *
 * <p>Everything here is client-only by definition: the classes that use it are marked
 * {@link ClientOnly} and must never be reached from a dedicated server.
 */
public interface Client {

    /** Once per frame, after entities have been drawn: the usual place for debug overlays. */
    void afterEntities(Consumer<WorldRender> callback);

    /** End of the client tick, every tick. */
    void tickEnd(Consumer<Minecraft> callback);

    /** Draw on top of the HUD. */
    void hud(BiConsumer<GuiGraphics, DeltaTracker> callback);

    /** Register a key binding and return it, so callers can keep the instance. */
    KeyMapping registerKeyBinding(KeyMapping mapping);

    /** Current key bound to a mapping, for hints in the UI. */
    InputConstants.Key boundKeyOf(KeyMapping mapping);

    /**
     * Attach a screen to a menu type.
     *
     * <p>Vanilla keeps {@code MenuScreens.register} private; Forge opens it up, NeoForge wants the
     * registration through its own event instead. So every loader does it its own way.
     */
    <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void registerMenuScreen(MenuType<? extends M> type, MenuScreens.ScreenConstructor<M, U> screen);
    /** Attach a renderer to an entity type. */
    <T extends Entity> void registerEntityRenderer(EntityType<? extends T> type, EntityRendererProvider<T> provider);

    /** A player joined the world on the client. */
    void playJoin(BiConsumer<ClientPacketListener, Minecraft> callback);

    /** The client left a world. */
    void playDisconnect(BiConsumer<ClientPacketListener, Minecraft> callback);

    /** A screen finished initialising. */
    void screenInit(ScreenInitHandler callback);

    /** A key was pressed while the given screen was open. */
    void screenKeyPress(Screen screen, ScreenKeyHandler callback);

    /** Register a core shader the mod ships. */
    void coreShader(ResourceLocation id, VertexFormat format, Consumer<ShaderInstance> loaded);

    @FunctionalInterface
    interface ScreenInitHandler {
        void init(Minecraft client, Screen screen, int width, int height);
    }

    @FunctionalInterface
    interface ScreenKeyHandler {
        void press(Screen screen, int keyCode, int scanCode, int modifiers);
    }

    /** The frame being rendered, in loader-neutral terms. */
    interface WorldRender {

        PoseStack matrixStack();

        Camera camera();

        MultiBufferSource consumers();

        ClientLevel world();
    }
}
