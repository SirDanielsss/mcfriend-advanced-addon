package net.donila.friend.forge;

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
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import org.joml.Matrix4f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Forge implementation of the client-side services.
 *
 * <p>Loaded only on the client: the entrypoint installs it behind a distribution check, so a
 * dedicated server never touches these classes.
 */
public final class ForgeClient implements Client {

    private static final Logger LOGGER = LoggerFactory.getLogger("mcfriend");

    private static final ResourceLocation HUD_LAYER = ResourceLocation.fromNamespaceAndPath("mcfriend", "hud");

    private static final List<Consumer<WorldRender>> AFTER_ENTITIES = new CopyOnWriteArrayList<>();
    private static final List<Consumer<Minecraft>> TICK_END = new CopyOnWriteArrayList<>();
    private static final List<BiConsumer<GuiGraphics, DeltaTracker>> HUD = new CopyOnWriteArrayList<>();
    private static final List<KeyMapping> KEY_MAPPINGS = new CopyOnWriteArrayList<>();
    private static final List<RendererRegistration<?>> RENDERERS = new CopyOnWriteArrayList<>();
    private static final List<BiConsumer<ClientPacketListener, Minecraft>> PLAY_JOIN = new CopyOnWriteArrayList<>();
    private static final List<BiConsumer<ClientPacketListener, Minecraft>> PLAY_DISCONNECT = new CopyOnWriteArrayList<>();
    private static final List<ScreenInitHandler> SCREEN_INIT = new CopyOnWriteArrayList<>();
    private static final List<ScreenKeyRegistration> SCREEN_KEYS = new CopyOnWriteArrayList<>();
    private static final List<ShaderRegistration> SHADERS = new CopyOnWriteArrayList<>();

    private record RendererRegistration<T extends Entity>(
            EntityType<? extends T> type, EntityRendererProvider<T> provider) {

        void register(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(type, provider);
        }
    }

    private record ScreenKeyRegistration(Screen screen, ScreenKeyHandler handler) {
    }

    private record ShaderRegistration(ResourceLocation id, VertexFormat format, Consumer<ShaderInstance> loaded) {

        void register(RegisterShadersEvent event) {
            try {
                event.registerShader(new ShaderInstance(event.getResourceProvider(), id, format), loaded);
            } catch (IOException failure) {
                LOGGER.error("could not load the core shader {}", id, failure);
            }
        }
    }

    static Client install(IEventBus modBus) {
        ForgeClient client = new ForgeClient();

        modBus.addListener((RegisterKeyMappingsEvent event) -> KEY_MAPPINGS.forEach(event::register));
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> RENDERERS.forEach(registration -> registration.register(event)));
        modBus.addListener((RegisterShadersEvent event) -> SHADERS.forEach(shader -> shader.register(event)));
        modBus.addListener((AddGuiOverlayLayersEvent event) -> event.getLayeredDraw().add(HUD_LAYER, (graphics, tracker) -> {
            for (var callback : HUD) {
                callback.accept(graphics, tracker);
            }
        }));

        MinecraftForge.EVENT_BUS.addListener((RenderLevelStageEvent event) -> {
            if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
                return;
            }
            Frame frame = new Frame(event);
            for (var callback : AFTER_ENTITIES) {
                callback.accept(frame);
            }
        });

        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent.Post event) -> {
            for (var callback : TICK_END) {
                callback.accept(Minecraft.getInstance());
            }
        });

        MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingIn event) -> {
            Minecraft minecraft = Minecraft.getInstance();
            for (var callback : PLAY_JOIN) {
                callback.accept(minecraft.getConnection(), minecraft);
            }
        });

        MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> {
            Minecraft minecraft = Minecraft.getInstance();
            for (var callback : PLAY_DISCONNECT) {
                callback.accept(minecraft.getConnection(), minecraft);
            }
        });

        MinecraftForge.EVENT_BUS.addListener((ScreenEvent.Init.Post event) -> {
            for (var callback : SCREEN_INIT) {
                callback.init(Minecraft.getInstance(), event.getScreen(), event.getScreen().width, event.getScreen().height);
            }
        });

        MinecraftForge.EVENT_BUS.addListener((ScreenEvent.KeyPressed.Post event) -> {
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
        MenuType<? extends M> type, MenuScreens.ScreenConstructor<M, U> screen
    ) {
        // Forge открывает ванильный MenuScreens.register (в ванилле он приватный).
        MenuScreens.register(type, screen);
    }

    public <T extends Entity> void registerEntityRenderer(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
        RENDERERS.add(new RendererRegistration<>(type, provider));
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
        SHADERS.add(new ShaderRegistration(id, format, loaded));
    }

    /**
     * Runs the shared client initialisation.
     *
     * <p>Fabric does this in its client entrypoint after the common one; Forge has a single
     * entrypoint, so the client half runs here right after the shared common init.
     */
    static void initSharedClient() {
        net.donila.friend.client.McFriendClient.init();
    }

    /** The frame being rendered, in loader-neutral terms. */
    private record Frame(RenderLevelStageEvent event) implements WorldRender {

        @Override
        public PoseStack matrixStack() {
            PoseStack stack = new PoseStack();
            stack.mulPose(new Matrix4f(event.getPoseStack()));
            return stack;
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
