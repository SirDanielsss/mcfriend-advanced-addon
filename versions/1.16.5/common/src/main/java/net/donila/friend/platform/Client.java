package net.donila.friend.platform;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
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
import net.minecraft.util.Identifier;

/** Client-side services; reachable only from {@link ClientOnly} code (1.16.5 / yarn). */
public interface Client {

    void afterEntities(Consumer<WorldRender> callback);

    void tickEnd(Consumer<MinecraftClient> callback);

    void hud(BiConsumer<InGameHud, Float> callback);

    KeyBinding registerKeyBinding(KeyBinding mapping);

    <T extends Entity> void registerEntityRenderer(EntityType<? extends T> type, EntityRendererFactory<T> factory);

    <M extends ScreenHandler, U extends HandledScreen<M>> void registerMenuScreen(ScreenHandlerType<? extends M> type, ScreenFactory<M, U> factory);

    void playJoin(BiConsumer<ClientPlayNetworkHandler, MinecraftClient> callback);

    void playDisconnect(BiConsumer<ClientPlayNetworkHandler, MinecraftClient> callback);

    void screenInit(ScreenInitHandler callback);

    void screenKeyPress(Screen screen, ScreenKeyHandler callback);

    @FunctionalInterface
    interface ScreenFactory<M extends ScreenHandler, U extends HandledScreen<M>> {
        U create(M handler, net.minecraft.entity.player.PlayerInventory inventory, net.minecraft.text.Text title);
    }

    /** Loader-neutral renderer factory; the loader wrapper adapts it to its own registry (client pass). */
    @FunctionalInterface
    interface EntityRendererFactory<T extends Entity> {
        net.minecraft.client.render.entity.EntityRenderer<T> create(net.minecraft.client.render.entity.EntityRenderDispatcher dispatcher);
    }

    @FunctionalInterface
    interface ScreenInitHandler {
        void init(MinecraftClient client, Screen screen, int width, int height);
    }

    @FunctionalInterface
    interface ScreenKeyHandler {
        void press(Screen screen, int keyCode, int scanCode, int modifiers);
    }

    interface WorldRender {
        MatrixStack matrixStack();

        Camera camera();

        VertexConsumerProvider consumers();

        ClientWorld world();
    }
}