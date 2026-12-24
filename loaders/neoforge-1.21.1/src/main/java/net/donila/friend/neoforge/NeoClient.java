package net.donila.friend.neoforge;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.donila.friend.platform.Client;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * NeoForge-реализация клиентских сервисов.
 *
 * <p>Загружается только на клиенте: точка входа ставит его за проверкой дистрибутива, поэтому
 * выделенный сервер этих классов не касается.
 */
public final class NeoClient implements Client {

    private static final Logger LOGGER = LoggerFactory.getLogger("mcfriend");

    private static final ResourceLocation HUD_LAYER = ResourceLocation.fromNamespaceAndPath("mcfriend", "hud");

    private static final List<Consumer<WorldRender>> AFTER_ENTITIES = new CopyOnWriteArrayList<>();
    private static final List<Consumer<Minecraft>> TICK_END = new CopyOnWriteArrayList<>();
    private static final List<BiConsumer<GuiGraphics, DeltaTracker>> HUD = new CopyOnWriteArrayList<>();
    private static final List<KeyMapping> KEY_MAPPINGS = new CopyOnWriteArrayList<>();
    private static final List<Consumer<EntityRenderersEvent.RegisterRenderers>> RENDERERS = new CopyOnWriteArrayList<>();
    private static final List<Consumer<RegisterMenuScreensEvent>> MENU_SCREENS = new CopyOnWriteArrayList<>();
    private static final List<BiConsumer<ClientPacketListener, Minecraft>> PLAY_JOIN = new CopyOnWriteArrayList<>();
    private static final List<BiConsumer<ClientPacketListener, Minecraft>> PLAY_DISCONNECT = new CopyOnWriteArrayList<>();
    private static final List<ScreenInitHandler> SCREEN_INIT = new CopyOnWriteArrayList<>();
    private static final List<ScreenKeyRegistration> SCREEN_KEYS = new CopyOnWriteArrayList<>();
    private static final List<Consumer<RegisterShadersEvent>> SHADERS = new CopyOnWriteArrayList<>();

    private record ScreenKeyRegistration(Screen screen, ScreenKeyHandler handler) {
    }

    static Client install(IEventBus modBus) {
        NeoClient client = new NeoClient();

        modBus.addListener((RegisterKeyMappingsEvent event) -> KEY_MAPPINGS.forEach(event::register));
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> RENDERERS.forEach(registration -> registration.accept(event)));
        modBus.addListener((RegisterMenuScreensEvent event) -> MENU_SCREENS.forEach(registration -> registration.accept(event)));
        modBus.addListener((RegisterShadersEvent event) -> SHADERS.forEach(shader -> shader.accept(event)));

        // В Forge слой HUD вешался на AddGuiOverlayLayersEvent; в NeoForge это RegisterGuiLayersEvent
        // с тем же LayeredDraw.
        modBus.addListener((RegisterGuiLayersEvent event) -> event.registerAboveAll(HUD_LAYER, (graphics, tracker) -> {
            for (var callback : HUD) {
                callback.accept(graphics, tracker);
            }
        }));

        NeoForge.EVENT_BUS.addListener((RenderLevelStageEvent event) -> {
            if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
                return;
            }
            Frame frame = new Frame(event);
            for (var callback : AFTER_ENTITIES) {
                callback.accept(frame);
            }
        });

        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> {
            for (var callback : TICK_END) {
                callback.accept(Minecraft.getInstance());
            }
        });

        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingIn event) -> {
            Minecraft minecraft = Minecraft.getInstance();
            for (var callback : PLAY_JOIN) {
                callback.accept(minecraft.getConnection(), minecraft);
            }
        });

        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> {
            Minecraft minecraft = Minecraft.getInstance();
            for (var callback : PLAY_DISCONNECT) {
                callback.accept(minecraft.getConnection(), minecraft);
            }
        });

        NeoForge.EVENT_BUS.addListener((ScreenEvent.Init.Post event) -> {
            for (var callback : SCREEN_INIT) {
                callback.init(Minecraft.getInstance(), event.getScreen(), event.getScreen().width, event.getScreen().height);
            }
        });

        NeoForge.EVENT_BUS.addListener((ScreenEvent.KeyPressed.Post event) -> {
            for (var registration : SCREEN_KEYS) {
                if (registration.screen == event.getScreen()) {
                    registration.handler.press(event.getScreen(), event.getKeyCode(), event.getScanCode(), event.getModifiers());
                }
            }
        });

        return client;
    }

    @Override
    public void afterEntities(Consumer<WorldRender> callback) {
        AFTER_ENTITIES.add(callback);
    }

    @Override
    public void tickEnd(Consumer<Minecraft> callback) {
        TICK_END.add(callback);
    }

    @Override
    public void hud(BiConsumer<GuiGraphics, DeltaTracker> callback) {
        HUD.add(callback);
    }

    @Override
    public KeyMapping registerKeyBinding(KeyMapping mapping) {
        KEY_MAPPINGS.add(mapping);
        return mapping;
    }

    @Override
    public InputConstants.Key boundKeyOf(KeyMapping mapping) {
        return mapping.getKey();
    }

    @Override
    public <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void registerMenuScreen(
            MenuType<? extends M> type, MenuScreens.ScreenConstructor<M, U> screen) {
        // Ванильный MenuScreens.register в NeoForge закрыт, экраны цепляются на RegisterMenuScreensEvent,
        // а он приходит позже конструктора мода — поэтому регистрация откладывается до него.
        MENU_SCREENS.add(event -> event.register(type, screen));
    }

    @Override
    public <T extends Entity> void registerEntityRenderer(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
        RENDERERS.add(event -> event.registerEntityRenderer(type, provider));
    }

    @Override
    public void playJoin(BiConsumer<ClientPacketListener, Minecraft> callback) {
        PLAY_JOIN.add(callback);
    }

    @Override
    public void playDisconnect(BiConsumer<ClientPacketListener, Minecraft> callback) {
        PLAY_DISCONNECT.add(callback);
    }

    @Override
    public void screenInit(ScreenInitHandler callback) {
        SCREEN_INIT.add(callback);
    }

    @Override
    public void screenKeyPress(Screen screen, ScreenKeyHandler callback) {
        SCREEN_KEYS.add(new ScreenKeyRegistration(screen, callback));
    }

    @Override
    public void coreShader(ResourceLocation id, VertexFormat format, Consumer<ShaderInstance> loaded) {
        SHADERS.add(event -> {
            try {
                event.registerShader(new ShaderInstance(event.getResourceProvider(), id, format), loaded);
            } catch (IOException failure) {
                LOGGER.error("could not load the core shader {}", id, failure);
            }
        });
    }

    /**
     * Запускает общую клиентскую инициализацию.
     *
     * <p>Fabric делает это в своей клиентской точке входа после общей; у NeoForge точка входа одна,
     * поэтому клиентская половина идёт здесь сразу после общего init.
     */
    static void initSharedClient() {
        net.donila.friend.client.McFriendClient.init();
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.ItemTooltipEvent event) ->
            net.donila.friend.module.exposure.ExposureModule.tooltip(event.getItemStack(), event.getToolTip()));
    }

    /** Кадр, который сейчас рисуется, в нейтральных к загрузчику терминах. */
    private record Frame(RenderLevelStageEvent event) implements WorldRender {

        @Override
        public PoseStack matrixStack() {
            // NeoForge отдаёт настоящий стек кадра (как Fabric), поэтому копия не нужна.
            return event.getPoseStack();
        }

        @Override
        public Camera camera() {
            return event.getCamera();
        }

        @Override
        public MultiBufferSource consumers() {
            return Minecraft.getInstance().renderBuffers().bufferSource();
        }

        @Override
        public ClientLevel world() {
            return Minecraft.getInstance().level;
        }
    }
}
