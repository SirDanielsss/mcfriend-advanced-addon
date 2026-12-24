package net.donila.friend.forge;

import com.mojang.blaze3d.matrix.MatrixStack;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.donila.friend.platform.Client;
import net.minecraft.client.MainWindow;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.IngameGui;
import net.minecraft.client.gui.ScreenManager;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.network.play.ClientPlayNetHandler;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.ContainerType;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.RenderingRegistry;

/** Forge 1.16.5 implementation of the client SPI (MCP names). */
public final class ForgeClient implements Client {

    private final List<Consumer<WorldRender>> afterEntities = new ArrayList<>();
    private final List<Consumer<Minecraft>> tickEnd = new ArrayList<>();
    private final List<BiConsumer<IngameGui, Float>> hud = new ArrayList<>();
    private final List<BiConsumer<ClientPlayNetHandler, Minecraft>> playJoin = new ArrayList<>();
    private final List<BiConsumer<ClientPlayNetHandler, Minecraft>> playDisconnect = new ArrayList<>();
    private final List<ScreenInitHandler> screenInit = new ArrayList<>();
    private final Map<Screen, List<ScreenKeyHandler>> screenKeyPress = new IdentityHashMap<>();

    public ForgeClient() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public void afterEntities(Consumer<WorldRender> callback) {
        afterEntities.add(callback);
    }

    @Override
    public void tickEnd(Consumer<Minecraft> callback) {
        tickEnd.add(callback);
    }

    @Override
    public void hud(BiConsumer<IngameGui, Float> callback) {
        hud.add(callback);
    }

    @Override
    public KeyBinding registerKeyBinding(KeyBinding mapping) {
        ClientRegistry.registerKeyBinding(mapping);
        return mapping;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends Entity> void registerEntityRenderer(EntityType<? extends T> type,
                                                          EntityRendererFactory<T> factory) {
        EntityType<T> key = (EntityType<T>) type;
        EntityRendererManager manager = Minecraft.getInstance().getEntityRenderDispatcher();
        if (manager == null) {
            RenderingRegistry.registerEntityRenderingHandler(key,
                    (EntityRendererManager dispatcher) -> (EntityRenderer<T>) factory.create(dispatcher));
            return;
        }
        // RenderingRegistry only fills the map the manager copies at construction time, so the
        // live dispatcher is registered into directly.
        manager.register(key, (EntityRenderer<? super T>) factory.create(manager));
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public <M extends Container, U extends ContainerScreen<M>> void registerMenuScreen(
            ContainerType<? extends M> type, ScreenFactory<M, U> factory) {
        ScreenManager.<M, U>register(type,
                (container, inventory, title) -> factory.create(container, inventory, title));
    }

    @Override
    public void playJoin(BiConsumer<ClientPlayNetHandler, Minecraft> callback) {
        playJoin.add(callback);
    }

    @Override
    public void playDisconnect(BiConsumer<ClientPlayNetHandler, Minecraft> callback) {
        playDisconnect.add(callback);
    }

    @Override
    public void screenInit(ScreenInitHandler callback) {
        screenInit.add(callback);
    }

    @Override
    public void screenKeyPress(Screen screen, ScreenKeyHandler callback) {
        screenKeyPress.computeIfAbsent(screen, key -> new ArrayList<>()).add(callback);
    }

    // ---------------------------------------------------------------- handlers

    @SubscribeEvent
    public void onRenderWorldLast(RenderWorldLastEvent event) {
        if (afterEntities.isEmpty()) {
            return;
        }
        ForgeWorldRender view = new ForgeWorldRender(event);
        for (Consumer<WorldRender> callback : afterEntities) {
            callback.accept(view);
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || tickEnd.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        for (Consumer<Minecraft> callback : tickEnd) {
            callback.accept(minecraft);
        }
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (hud.isEmpty() || event.getType() != RenderGameOverlayEvent.ElementType.ALL) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        for (BiConsumer<IngameGui, Float> callback : hud) {
            callback.accept(minecraft.gui, event.getPartialTicks());
        }
    }

    @SubscribeEvent
    public void onLoggedIn(ClientPlayerNetworkEvent.LoggedInEvent event) {
        if (playJoin.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        for (BiConsumer<ClientPlayNetHandler, Minecraft> callback : playJoin) {
            callback.accept(minecraft.getConnection(), minecraft);
        }
    }

    @SubscribeEvent
    public void onLoggedOut(ClientPlayerNetworkEvent.LoggedOutEvent event) {
        if (playDisconnect.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        for (BiConsumer<ClientPlayNetHandler, Minecraft> callback : playDisconnect) {
            callback.accept(minecraft.getConnection(), minecraft);
        }
    }

    /** Реплика Бори поверх любого экрана: HUD рисуется ДО экрана и прячется за фоном. */
    @SubscribeEvent
    public void onDrawScreenPost(GuiScreenEvent.DrawScreenEvent.Post event) {
        net.donila.friend.client.BubbleHud.draw(event.getMatrixStack());
    }

    @SubscribeEvent
    public void onInitGui(GuiScreenEvent.InitGuiEvent.Post event) {
        if (screenInit.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        MainWindow window = minecraft.getWindow();
        for (ScreenInitHandler callback : screenInit) {
            callback.init(minecraft, event.getGui(),
                    window.getGuiScaledWidth(), window.getGuiScaledHeight());
        }
    }

    @SubscribeEvent
    public void onKeyPressed(GuiScreenEvent.KeyboardKeyPressedEvent event) {
        List<ScreenKeyHandler> handlers = screenKeyPress.get(event.getGui());
        if (handlers == null) {
            return;
        }
        for (ScreenKeyHandler handler : handlers) {
            handler.press(event.getGui(), event.getKeyCode(), event.getScanCode(), event.getModifiers());
        }
    }

    /** Adapts a Forge world-render event to the loader-neutral Client.WorldRender view. */
    private static final class ForgeWorldRender implements WorldRender {
        private final RenderWorldLastEvent event;

        ForgeWorldRender(RenderWorldLastEvent event) {
            this.event = event;
        }

        @Override
        public MatrixStack matrixStack() {
            return event.getMatrixStack();
        }

        @Override
        public ActiveRenderInfo camera() {
            return Minecraft.getInstance().gameRenderer.getMainCamera();
        }

        @Override
        public IRenderTypeBuffer consumers() {
            return Minecraft.getInstance().renderBuffers().bufferSource();
        }

        @Override
        public ClientWorld world() {
            return Minecraft.getInstance().level;
        }
    }
}
