/*
 * Decompiled with CFR 0.152.
 * Порт 1.21.1 -> 1.16.5 (yarn): Fabric-ивенты/регистрации заменены на SPI Platform.get().
 * KeyBindingHelper.getBoundKeyOf -> InputUtil.fromTranslationKey(KeyBinding.getBoundKeyTranslationKey())
 * (в 1.16.5 у KeyBinding нет публичного геттера boundKey, javap).
 * CoreShaderRegistrationCallback (Fabric 1.21) в 1.16.5 нет — регистрация шейдера вынесена
 * в fabric-обёртку, см. комментарий в register() и КамераБори.поставитьШейдер.
 */
package net.donila.friend.client.okno;

import net.donila.friend.platform.ClientOnly;
import net.donila.friend.platform.Platform;

import net.donila.friend.okno.BoryaWindow;
import net.donila.friend.okno.BoryaWindowWorld;
import net.donila.friend.okno.BoryaWindowOpen;
import net.donila.friend.okno.BoryaWindowState;
import net.donila.friend.okno.SpeechHistoryPacket;
import net.donila.friend.okno.BoryaWindowBeings;
import net.donila.friend.okno.BoryaWindowFigure;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

@ClientOnly
public final class BoryaWindowClient {
    static KeyBinding key;
    static boolean heldDownWas;

    private BoryaWindowClient() {
    }

    static boolean heldDown(MinecraftClient game) {
        InputUtil.Key button = InputUtil.fromTranslationKey(key.getBoundKeyTranslationKey());
        long window = game.getWindow().getHandle();
        if (button.getCategory() == InputUtil.Type.MOUSE) {
            return GLFW.glfwGetMouseButton(window, button.getCode()) == 1;
        }
        return button.getCode() != InputUtil.UNKNOWN_KEY.getCode() && InputUtil.isKeyPressed(window, button.getCode());
    }

    public static void register() {
        Platform.get().client().registerMenuScreen(BoryaWindow.TYPE, BoryaWindowScreen::new);
        key = Platform.get().client().registerKeyBinding(new KeyBinding("key.mcfriend.borya_window", InputUtil.Type.KEYSYM, 72, "category.mcfriend"));
        Platform.get().client().tickEnd(client -> {
            boolean was = heldDownWas;
            heldDownWas = BoryaWindowClient.heldDown(client);
            boolean clicked = false;
            while (key.wasPressed()) {
                clicked = true;
            }
            if (clicked && !was && client.currentScreen == null && client.player != null) {
                Platform.get().sendToServer(new BoryaWindowOpen());
            }
        });
        Platform.get().network().onClient(SpeechHistoryPacket.TYPE, (packet, context) -> context.client().execute(() -> {
            if (context.client().currentScreen instanceof BoryaWindowScreen && packet.data() != null) {
                ((BoryaWindowScreen) context.client().currentScreen).history = packet.data().getList("entries", 10);
            }
        }));
        Platform.get().network().onClient(BoryaWindowState.TYPE, (state, context) -> context.client().execute(() -> {
            BoryaWindowScreen.state = state;
        }));
        Platform.get().network().onClient(BoryaWindowFigure.TYPE, (figure, context) -> context.client().execute(() -> BoryaWindowScreen.figure(figure)));
        Platform.get().network().onClient(BoryaWindowWorld.TYPE, (world3, context) -> context.client().execute(() -> WorldCopy.accepted2(world3)));
        Platform.get().network().onClient(BoryaWindowBeings.TYPE, (who2, context) -> context.client().execute(() -> BeingsInWindow.accepted2(who2)));
        /*
         * ЗАГЛУШКА (вынесено в fabric-обёртку, координатор уведомлён):
         * 1.21: CoreShaderRegistrationCallback.EVENT.register(ctx -> ctx.register(McFriend.id("okno_mir"),
         *         VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL, шейдер -> КамераБори.шейдер = шейдер)).
         * В 1.16.5 нет ни этого Fabric-ивента, ни SPI-хука шейдеров. Обёртка должна при инициализации клиента:
         *   JsonEffectGlShader sh = new JsonEffectGlShader(client.getResourceManager(), "okno_mir");
         *   КамераБори.поставитьШейдер(sh);
         * Ресурс: assets/mcfriend/shaders/program/okno_mir.json + okno_mir.vsh/.fsh (формат program 1.16.5).
         * Без шейдера КамераБори.можно() == false и окно рисует плоскую куклу через InventoryScreen.drawEntity.
         */
    }
}
