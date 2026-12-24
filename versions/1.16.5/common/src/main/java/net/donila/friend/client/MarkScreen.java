/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;

import net.minecraft.text.TranslatableText;
import net.minecraft.text.LiteralText;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.debug.Mark;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.text.OrderedText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Text;

@ClientOnly
public final class MarkScreen
extends Screen {
    private static final int WIDTH = 360;
    private static final int HEIGHT = 80;
    private final int number;
    private TextFieldWidget floor;
    private String gathered = "";

    private MarkScreen(int number) {
        super((Text)new TranslatableText((String)"mcfriend.mark.title"));
        this.number = number;
    }

    public static void opens2(MinecraftClient game) {
        int number = Mark.next();
        McFriend.LOGGER.info("ОТМЕТКА {} | ==== нажал клавишу, {} ====", number, game.fpsDebugString);
        IntegratedServer server = game.getServer();
        if (server != null) {
            server.execute(() -> Mark.snapshot((MinecraftServer)server, number));
        }
        game.openScreen((Screen)new MarkScreen(number));
    }

    protected void init() {
        if (this.floor != null) {
            this.gathered = this.floor.getText();
        }
        int width = Math.min(360, this.width - 40);
        int left = (this.width - width) / 2;
        int withTop = this.height / 2 - 40;
        this.floor = new TextFieldWidget(this.textRenderer, left, withTop, width, 80, (Text)new LiteralText(""));
        this.floor.setMaxLength(2000);
        this.floor.setText(this.gathered);
        this.addButton(this.floor);
        this.setFocused(this.floor);
        this.floor.setTextFieldFocused(true);
        this.addButton(new ButtonWidget(this.width / 2 - 60, withTop + 80 + 8, 120, 20, (Text)new TranslatableText((String)"mcfriend.mark.save"), button -> this.onClose()));
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!(keyCode != 257 && keyCode != 335 || Screen.hasShiftDown())) {
            this.onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    public void onClose() {
        Mark.text(this.number, this.floor.getText());
        if (this.client != null && this.client.player != null) {
            this.client.player.sendMessage((Text)new TranslatableText((String)"mcfriend.mark.saved", (Object[])new Object[]{this.number}), false);
        }
        super.onClose();
    }

    public void render(MatrixStack g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int withTop = this.floor.y;
        List<OrderedText> lines2 = this.textRenderer.wrapLines((StringVisitable)new TranslatableText((String)"mcfriend.mark.hint"), Math.min(360, this.width - 40));
        int n = lines2.size();
        int where = withTop - 8 - n * (9 + 1);
        int n2 = this.width / 2;
        MarkScreen.drawCenteredText(g, this.textRenderer, this.title, n2, where - 9 - 6, 0xFFFFFF);
        for (OrderedText lines : lines2) {
            this.textRenderer.drawWithShadow(g, lines, (float)(this.width / 2 - this.textRenderer.getWidth(lines) / 2), (float)where, 0xC0C0C0);
            where += 9 + 1;
        }
    }
}