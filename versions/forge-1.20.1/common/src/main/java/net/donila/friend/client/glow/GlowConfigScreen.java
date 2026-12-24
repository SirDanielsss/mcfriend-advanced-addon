package net.donila.friend.client.glow;

import java.util.function.IntConsumer;
import net.donila.friend.glow.GlowSettings;
import net.donila.friend.platform.ClientOnly;
import net.donila.friend.talk.Language;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

@ClientOnly
public final class GlowConfigScreen extends Screen {
    private final Screen parent;
    private int glowR;
    private int glowG;
    private int glowB;
    private int markerR;
    private int markerG;
    private int markerB;

    public GlowConfigScreen(Screen parent) {
        super(Component.literal(Language.tr("Боря: Подсветка")));
        this.parent = parent;
        int glow = GlowSettings.glow();
        int marker = GlowSettings.marker();
        glowR = GlowSettings.red(glow);
        glowG = GlowSettings.green(glow);
        glowB = GlowSettings.blue(glow);
        markerR = GlowSettings.red(marker);
        markerG = GlowSettings.green(marker);
        markerB = GlowSettings.blue(marker);
    }

    @Override
    protected void init() {
        int x = this.width / 2 - 100;
        addRenderableWidget(slider(x, 34, Language.tr("Красный"), glowR, value -> {
            glowR = value;
            persist();
        }));
        addRenderableWidget(slider(x, 54, Language.tr("Зелёный"), glowG, value -> {
            glowG = value;
            persist();
        }));
        addRenderableWidget(slider(x, 74, Language.tr("Синий"), glowB, value -> {
            glowB = value;
            persist();
        }));
        addRenderableWidget(slider(x, 116, Language.tr("Красный"), markerR, value -> {
            markerR = value;
            persist();
        }));
        addRenderableWidget(slider(x, 136, Language.tr("Зелёный"), markerG, value -> {
            markerG = value;
            persist();
        }));
        addRenderableWidget(slider(x, 156, Language.tr("Синий"), markerB, value -> {
            markerB = value;
            persist();
        }));

        int buttons = this.height - 28;
        addRenderableWidget(Button.builder(Component.literal(Language.tr("Сбросить")), button -> reset())
            .bounds(this.width / 2 - 154, buttons, 150, 20)
            .build());
        addRenderableWidget(Button.builder(Component.literal(Language.tr("Готово")), button -> onClose())
            .bounds(this.width / 2 + 4, buttons, 150, 20)
            .build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 6, 0xFFFFFF);
        int left = this.width / 2 - 100;
        graphics.drawString(this.font, Language.tr("Подсветка при поиске") + "  #" + GlowSettings.hex(glowColor()), left, 20, 0xFFFFFF);
        swatch(graphics, left + 188, 16, glowColor());
        graphics.drawString(this.font, Language.tr("Метка на локаторе") + "  #" + GlowSettings.hex(markerColor()), left, 102, 0xFFFFFF);
        swatch(graphics, left + 188, 98, markerColor());
    }

    @Override
    public void onClose() {
        GlowSettings.set(glowColor(), markerColor());
        if (this.minecraft != null) {
            this.minecraft.setScreen(parent);
        }
    }

    private void reset() {
        GlowSettings.set(GlowSettings.DEFAULT_GLOW, GlowSettings.DEFAULT_MARKER);
        if (this.minecraft != null) {
            this.minecraft.setScreen(new GlowConfigScreen(parent));
        }
    }

    private void persist() {
        GlowSettings.set(glowColor(), markerColor());
    }

    private int glowColor() {
        return (glowR << 16) | (glowG << 8) | glowB;
    }

    private int markerColor() {
        return (markerR << 16) | (markerG << 8) | markerB;
    }

    private static void swatch(GuiGraphics graphics, int x, int y, int rgb) {
        graphics.fill(x - 1, y - 1, x + 17, y + 17, 0xFF000000);
        graphics.fill(x, y, x + 16, y + 16, 0xFF000000 | rgb);
    }

    private static AbstractSliderButton slider(int x, int y, String label, int component, IntConsumer apply) {
        return new ChannelSlider(x, y, label, component, apply);
    }

    private static final class ChannelSlider extends AbstractSliderButton {
        private final String label;
        private final IntConsumer apply;

        private ChannelSlider(int x, int y, String label, int component, IntConsumer apply) {
            super(x, y, 200, 18, Component.empty(), component / 255.0);
            this.label = label;
            this.apply = apply;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            if (label == null) {
                return;
            }
            setMessage(Component.literal(label + ": " + Math.round(value * 255.0)));
        }

        @Override
        protected void applyValue() {
            if (apply != null) {
                apply.accept((int) Math.round(value * 255.0));
            }
        }
    }
}
