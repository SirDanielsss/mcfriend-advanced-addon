package net.donila.friend.client;

import net.donila.friend.module.FriendModules;
import net.donila.friend.platform.ClientOnly;
import net.donila.friend.platform.Platform;
import net.donila.friend.talk.Language;
import net.donila.friend.client.okno.BoryaWindowClient;
import net.donila.friend.client.skills.SkillsScreen;
import net.donila.friend.client.wheel.WheelScreen;
import net.donila.friend.debug.BoxReport;
import net.donila.friend.debug.ChiselMode;
import net.donila.friend.talk.CarrySpeech;
import net.donila.friend.debug.HoldKeys;
import net.donila.friend.debug.PathReport;
import net.donila.friend.debug.RouteReport;
import net.donila.friend.debug.TraceMode;
import net.donila.friend.entity.BoryaBag;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.face.Peepers;
import net.donila.friend.home.BoryaBeds;
import net.donila.friend.home.HomeZones;
import net.donila.friend.home.PlacedMarks;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.MineWindow;
import net.donila.friend.task.CraftingTableShow;
import net.donila.friend.wheel.WheelAsk;
import net.donila.friend.wheel.WheelShow;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.LiteralText;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

/**
 * Shared, loader-neutral client initialisation (1.16.5 / yarn). Registration and events go
 * through the platform SPI so common stays loader-neutral; the Fabric entrypoint calls init().
 */
@ClientOnly
public class McFriendClient {
    private static KeyBinding toggleEyes;
    private static KeyBinding togglePaths;
    private static KeyBinding toggleRoute;
    private static KeyBinding togglePlaced;
    private static KeyBinding openSkills;
    private static KeyBinding openWheel;
    private static KeyBinding openMark;

    public static void init() {
        FriendModules.clientStarted();
        Platform.get().client().registerEntityRenderer(ModEntities.FRIEND, FriendRenderer::new);
        Platform.get().client().registerEntityRenderer(ModEntities.WALKER, WalkerRenderer::new);
        Platform.get().client().registerEntityRenderer(ModEntities.BORYA, BoryaRenderer::new);
        Platform.get().client().registerMenuScreen(BoryaBag.TYPE, BoryaBagScreen::new);
        Platform.get().client().registerEntityRenderer(Peepers.PEEPER, PeeperRenderer::new);
        if (Platform.get().isDevelopment()) {
            toggleEyes = Platform.get().client().registerKeyBinding(new KeyBinding("key.mcfriend.toggle_eyes", InputUtil.Type.KEYSYM, 295, "category.mcfriend"));
            togglePaths = Platform.get().client().registerKeyBinding(new KeyBinding("key.mcfriend.toggle_paths", InputUtil.Type.KEYSYM, 296, "category.mcfriend"));
            toggleRoute = Platform.get().client().registerKeyBinding(new KeyBinding("key.mcfriend.toggle_route", InputUtil.Type.KEYSYM, 297, "category.mcfriend"));
            togglePlaced = Platform.get().client().registerKeyBinding(new KeyBinding("key.mcfriend.toggle_placed", InputUtil.Type.KEYSYM, 298, "category.mcfriend"));
        }

        openSkills = Platform.get().client().registerKeyBinding(new KeyBinding("key.mcfriend.skills", InputUtil.Type.KEYSYM, 75, "category.mcfriend"));
        SkillsScreen.key = openSkills;
        openWheel = Platform.get().client().registerKeyBinding(new KeyBinding("key.mcfriend.wheel", InputUtil.Type.KEYSYM, 82, "category.mcfriend"));
        BubbleHud.loadSettings();
        BoryaSkin.load();
        Platform.get().client().playJoin((handler, client) -> ModSettingsScreen.joined());
        Platform.get().client().tickEnd(ModSettingsScreen::openIfNeeded);
        WheelScreen.key = openWheel;
        ClientCheck.register();
        openMark = Platform.get().client().registerKeyBinding(new KeyBinding("key.mcfriend.mark", InputUtil.Type.KEYSYM, 66, "category.mcfriend"));
        BoryaWindowClient.register();
        net.donila.friend.skills.HomeSkillNetwork.registerClient();
        Platform.get().network().onClient(MineWindow.TYPE, (payload, context) -> context.client().execute(() -> SkillsScreen.mineAtOnceNow = true));
        Platform.get().network().onClient(WheelShow.TYPE, (payload, context) -> context.client().execute(() -> {
            if (context.client().currentScreen == null) {
                context.client().openScreen(new WheelScreen(payload));
            }
        }));
        Platform.get().network().onClient(PathReport.TYPE, (payload, context) -> context.client().execute(() -> PathDebugRenderer.accept(payload)));
        Platform.get().network().onClient(RouteReport.TYPE, (payload, context) -> context.client().execute(() -> RouteDebugRenderer.accept(payload)));
        Platform.get().network().onClient(ChiselMode.TYPE, (payload, context) -> context.client().execute(() -> ChiselRenderer.showing(payload.on())));
        Platform.get().network().onClient(CarrySpeech.TYPE, (payload, context) -> context.client().execute(() -> BubbleHud.showCarrySpeech(payload)));
        Platform.get().network().onClient(TraceMode.TYPE, (payload, context) -> context.client().execute(() -> Tracer.set(context.client(), payload.on())));
        Platform.get().network().onClient(BoxReport.TYPE, (payload, context) -> context.client().execute(() -> BoxRenderer.accept(payload)));
        Platform.get().network().onClient(PlacedMarks.TYPE, (payload, context) -> context.client().execute(() -> PlacedRenderer.accept(payload)));
        Platform.get().network().onClient(BoryaBeds.TYPE, (payload, context) -> context.client().execute(() -> BedPawRenderer.accept(payload)));
        Platform.get().network().onClient(CraftingTableShow.TYPE, (payload, context) -> context.client().execute(() -> CraftingTableGhost.show(payload.on(), payload.furnace())));
        Platform.get().network().onClient(HomeZones.TYPE, (payload, context) -> context.client().execute(() -> PlacedRenderer.accept(payload)));
        Platform.get().network().onClient(HoldKeys.TYPE, (payload, context) -> context.client().execute(() -> {
            MinecraftClient client = context.client();
            client.options.keyForward.setPressed(payload.forward());
            client.options.keySprint.setPressed(payload.sprint());
            client.options.keyJump.setPressed(payload.jump());
            if (client.player != null) {
                client.player.setSprinting(payload.sprint());
            }
        }));
        Platform.get().client().playDisconnect((handler, client) -> {
            PathDebugRenderer.forget();
            RouteDebugRenderer.forget();
            BoxRenderer.forget();
            PlacedRenderer.forget();
            BedPawRenderer.forget();
            CraftingTableGhost.forget();
            client.options.keyForward.setPressed(false);
            client.options.keySprint.setPressed(false);
            client.options.keyJump.setPressed(false);
        });
        Platform.get().client().tickEnd(ClientLanguage::tick);
        Platform.get().client().tickEnd(Bubbles::listen);
        Platform.get().client().tickEnd(ClientWorldLoaded::tick);
        Platform.get().client().hud((canvas, share2) -> BubbleHud.draw(new net.minecraft.client.util.math.MatrixStack()));
        Platform.get().client().tickEnd(client -> {
            WalkerWatch.tick(client);
            Tracer.tick(client);
            boolean may = SkillsScreen.mayOpens(client);
            while (openSkills.wasPressed()) {
                if (may && client.currentScreen == null) {
                    client.openScreen(new SkillsScreen());
                }
            }
            if (client.currentScreen == null && client.player != null) {
                MineProgress.inGame();
            }
            if (SkillsScreen.mineAtOnceNow && client.player != null) {
                if (client.currentScreen == null) {
                    client.openScreen(new SkillsScreen());
                } else if (client.currentScreen instanceof SkillsScreen) {
                    ((SkillsScreen) client.currentScreen).mineIfMay();
                }
            }
            while (openMark.wasPressed()) {
                if (client.currentScreen == null && client.player != null) {
                    MarkScreen.opens2(client);
                }
            }
            boolean wheelMay = WheelScreen.mayOpens(client);
            while (openWheel.wasPressed()) {
                if (wheelMay && client.currentScreen == null && client.player != null) {
                    long look = client.crosshairTarget instanceof BlockHitResult
                            && ((BlockHitResult) client.crosshairTarget).getType() == HitResult.Type.BLOCK
                            ? ((BlockHitResult) client.crosshairTarget).getBlockPos().asLong()
                            : Long.MIN_VALUE;
                    Platform.get().sendToServer(new WheelAsk(look));
                }
            }
            while (togglePlaced != null && togglePlaced.wasPressed()) {
                int mode2 = PlacedRenderer.toggle();
                if (client.player != null) {
                    client.player.sendMessage(new LiteralText(Language.tr(mode2 == 1 ? "[дом] поставленное игроком" : mode2 == 2 ? "[дом] примерная зона" : "[дом] скрыто")), true);
                }
            }
            PlacedRenderer.tick(client);
            while (toggleRoute != null && toggleRoute.wasPressed()) {
                int mode = RouteDebugRenderer.cycle();
                FaceLayer.lasers(mode != 0);
                if (client.player != null) {
                    client.player.sendMessage(new LiteralText(Language.tr(mode == 1 ? "[маршрут] плитки" : mode == 2 ? "[маршрут] плитки с номерами" : "[маршрут] выключено")), true);
                }
            }
            while (togglePaths != null && togglePaths.wasPressed()) {
                PathDebugRenderer.toggle();
                if (client.player != null) {
                    client.player.sendMessage(new LiteralText(Language.tr(PathDebugRenderer.isEnabled() ? "[маршруты] показ включён" : "[маршруты] показ выключен")), true);
                }
            }
            while (toggleEyes != null && toggleEyes.wasPressed()) {
                EyesDebugRenderer.toggle();
                if (client.player != null) {
                    client.player.sendMessage(new LiteralText(Language.tr(EyesDebugRenderer.isEnabled() ? "[глаза] показ фильтров включён" : "[глаза] показ фильтров выключен")), true);
                }
            }
        });
        Platform.get().client().afterEntities(FrameMeter::frame);
        Platform.get().client().afterEntities(ChiselRenderer::render);
        Platform.get().client().afterEntities(EyesDebugRenderer::render);
        Platform.get().client().afterEntities(PathDebugRenderer::render);
        Platform.get().client().afterEntities(BoxRenderer::render);
        Platform.get().client().afterEntities(RouteDebugRenderer::render);
        Platform.get().client().afterEntities(PlacedRenderer::render);
        Platform.get().client().afterEntities(BedPawRenderer::render);
        Platform.get().client().afterEntities(CraftingTableGhost::render);
    }
}