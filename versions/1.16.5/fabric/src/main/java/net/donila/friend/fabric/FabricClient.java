package net.donila.friend.fabric;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.donila.friend.platform.Client;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendereregistry.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screenhandler.v1.ScreenRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;

/** Fabric implementation of the client SPI (1.16.5). Adapts loader-neutral hooks to Fabric API. */
public final class FabricClient implements Client {

    @Override
    public void afterEntities(Consumer<WorldRender> callback) {
        WorldRenderEvents.AFTER_ENTITIES.register(context -> callback.accept(new FabricWorldRender(context)));
    }

    @Override
    public void tickEnd(Consumer<MinecraftClient> callback) {
        ClientTickEvents.END_CLIENT_TICK.register(callback::accept);
    }

    @Override
    public void hud(BiConsumer<InGameHud, Float> callback) {
        HudRenderCallback.EVENT.register((matrices, tickDelta) -> callback.accept(MinecraftClient.getInstance().inGameHud, tickDelta));
    }

    @Override
    public KeyBinding registerKeyBinding(KeyBinding mapping) {
        return KeyBindingHelper.registerKeyBinding(mapping);
    }

    @Override
    public <T extends Entity> void registerEntityRenderer(EntityType<? extends T> type, EntityRendererFactory<T> factory) {
        EntityRendererRegistry.INSTANCE.register(type, (dispatcher, context) -> factory.create(dispatcher));
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public <M extends ScreenHandler, U extends HandledScreen<M>> void registerMenuScreen(ScreenHandlerType<? extends M> type, ScreenFactory<M, U> factory) {
        ScreenRegistry.register((ScreenHandlerType) type, (ScreenRegistry.Factory) (handler, inventory, title) -> factory.create((M) handler, inventory, title));
    }

    @Override
    public void playJoin(BiConsumer<ClientPlayNetworkHandler, MinecraftClient> callback) {
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> callback.accept(handler, client));
    }

    @Override
    public void playDisconnect(BiConsumer<ClientPlayNetworkHandler, MinecraftClient> callback) {
        ClientPlayConnectionEvents.DISCONNECT.register(callback::accept);
    }

    @Override
    public void screenInit(ScreenInitHandler callback) {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> callback.init(client, screen, width, height));
    }

    @Override
    public void screenKeyPress(Screen screen, ScreenKeyHandler callback) {
        ScreenKeyboardEvents.allowKeyPress(screen).register((s, keyCode, scanCode, modifiers) -> {
            callback.press(s, keyCode, scanCode, modifiers);
            return true;
        });
    }

    /** Adapts a Fabric WorldRenderContext to the loader-neutral Client.WorldRender view. */
    private static final class FabricWorldRender implements WorldRender {
        private final WorldRenderContext context;

        FabricWorldRender(WorldRenderContext context) {
            this.context = context;
        }

        @Override
        public MatrixStack matrixStack() {
            return this.context.matrixStack();
        }

        @Override
        public Camera camera() {
            return this.context.camera();
        }

        @Override
        public VertexConsumerProvider consumers() {
            return this.context.consumers();
        }

        @Override
        public ClientWorld world() {
            return this.context.world();
        }
    }
}