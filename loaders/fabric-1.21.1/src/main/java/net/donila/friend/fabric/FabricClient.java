package net.donila.friend.fabric;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.renderer.ShaderInstance;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.donila.friend.platform.Client;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

/** Fabric implementation of the client services used by the shared code. */
public final class FabricClient implements Client {

    @Override
    public void afterEntities(Consumer<WorldRender> callback) {
        WorldRenderEvents.AFTER_ENTITIES.register(context -> callback.accept(new Frame(context)));
    }

    @Override
    public void tickEnd(Consumer<Minecraft> callback) {
        ClientTickEvents.END_CLIENT_TICK.register(callback::accept);
    }

    @Override
    public void hud(BiConsumer<GuiGraphics, DeltaTracker> callback) {
        HudRenderCallback.EVENT.register(callback::accept);
    }

    @Override
    public KeyMapping registerKeyBinding(KeyMapping mapping) {
        return KeyBindingHelper.registerKeyBinding(mapping);
    }

    @Override
    public InputConstants.Key boundKeyOf(KeyMapping mapping) {
        return KeyBindingHelper.getBoundKeyOf(mapping);
    }

    @Override
    public <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void registerMenuScreen(
        MenuType<? extends M> type, MenuScreens.ScreenConstructor<M, U> screen
    ) {
        MenuScreens.register(type, screen);
    }

    public <T extends Entity> void registerEntityRenderer(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
        EntityRendererRegistry.register(type, provider);
    }

    @Override
    public void playJoin(BiConsumer<ClientPacketListener, Minecraft> callback) {
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> callback.accept(handler, client));
    }

    @Override
    public void playDisconnect(BiConsumer<ClientPacketListener, Minecraft> callback) {
        ClientPlayConnectionEvents.DISCONNECT.register(callback::accept);
    }

    @Override
    public void screenInit(ScreenInitHandler callback) {
        ScreenEvents.AFTER_INIT.register(callback::init);
    }

    @Override
    public void screenKeyPress(Screen screen, ScreenKeyHandler callback) {
        ScreenKeyboardEvents.afterKeyPress(screen).register(callback::press);
    }

    @Override
    public void coreShader(ResourceLocation id, VertexFormat format, Consumer<ShaderInstance> loaded) {
        CoreShaderRegistrationCallback.EVENT.register(context -> context.register(id, format, loaded));
    }

    private record Frame(WorldRenderContext context) implements WorldRender {

        @Override
        public PoseStack matrixStack() {
            return context.matrixStack();
        }

        @Override
        public Camera camera() {
            return context.camera();
        }

        @Override
        public MultiBufferSource consumers() {
            return context.consumers();
        }

        @Override
        public ClientLevel world() {
            return context.world();
        }
    }
}
