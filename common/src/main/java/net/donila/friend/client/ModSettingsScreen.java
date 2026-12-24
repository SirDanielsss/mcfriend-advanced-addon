package net.donila.friend.client;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.donila.friend.client.glow.GlowConfigScreen;
import net.donila.friend.mind.Llm;
import net.donila.friend.mind.Settings;
import net.donila.friend.platform.ClientOnly;
import net.donila.friend.settings.AiProvider;
import net.donila.friend.settings.AiSettings;
import net.donila.friend.settings.BoryaPreferences;
import net.donila.friend.settings.HitReactions;
import net.donila.friend.settings.IntegrationOptions;
import net.donila.friend.settings.Onboarding;
import net.donila.friend.settings.Secrets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

@ClientOnly
public final class ModSettingsScreen extends Screen {
    private static final int STEPS = 6;
    /** Welcome, appearance, finish. */
    private static final int REMOTE_STEPS = 3;
    private static final int HEADER = 24;
    private static final int PAD = 14;
    private static boolean pending;

    private final Screen parent;
    private final boolean onboarding;
    private final boolean remote;
    private View view;
    private final List<Caption> captions = new ArrayList<>();
    private EditBox modelBox;
    private EditBox urlBox;
    private EditBox keyBox;
    private EditBox temperatureBox;
    private EditBox tokensBox;
    private EditBox timeoutBox;
    private EditBox contextBox;
    private SpeechSpeedSlider speechSlider;
    private boolean speechDirty;
    private int panelX;
    private int panelY;
    private int panelW;
    private int panelH;
    private int contentY;
    private int footerY;
    private int ruleY = -1;
    private int row = 26;
    private int statusY;
    private int probeY = -1;
    private int probeToken;
    private Component probeText;
    private int probeColor = 0xFFC8B48A;
    private boolean probing;
    private int noteY = -1;
    private String statusKey = "mcfriend.settings.ai.ok";

    public ModSettingsScreen(Screen parent) {
        this(parent, false, View.HUB);
    }

    private ModSettingsScreen(Screen parent, boolean onboarding) {
        this(parent, onboarding, onboarding ? View.WELCOME : View.HUB);
    }

    private ModSettingsScreen(Screen parent, boolean onboarding, View view) {
        super(Component.translatable("mcfriend.settings.title"));
        this.parent = parent;
        this.onboarding = onboarding;
        this.remote = onRemoteServer();
        this.view = view;
    }

    /**
     * On someone else's server Borya reads the AI, behavior and integration settings from the server's own config,
     * so here only this computer's pages are shown.
     */
    private static boolean onRemoteServer() {
        Minecraft client = Minecraft.getInstance();
        return client.level != null && !client.hasSingleplayerServer();
    }

    public static void joined() {
        if (forgeAcceptance() || Onboarding.done()) return;
        pending = true;
    }

    /** The Forge 1.20.1 acceptance client waits for an empty screen while the world loads. */
    private static boolean forgeAcceptance() {
        try {
            Class.forName("net.donila.friend.client.skills.ForgeClientAcceptance");
            return true;
        } catch (ClassNotFoundException ignored) {
            return false;
        }
    }

    public static void openIfNeeded(Minecraft client) {
        if (!pending || Onboarding.done() || client.player == null || client.screen != null) return;
        pending = false;
        client.setScreen(new ModSettingsScreen(null, true));
    }

    @Override
    public void onClose() {
        if (view != View.HUB && !(onboarding && view == View.WELCOME)) {
            back();
            return;
        }
        if (this.minecraft != null) this.minecraft.setScreen(parent);
    }

    @Override
    protected void init() {
        flushSpeech();
        captions.clear();
        modelBox = null;
        urlBox = null;
        keyBox = null;
        temperatureBox = null;
        tokensBox = null;
        timeoutBox = null;
        contextBox = null;
        speechSlider = null;
        probeY = -1;
        probeText = null;
        probeColor = 0xFFC8B48A;
        probing = false;
        probeToken++;
        noteY = -1;
        ruleY = -1;
        row = this.height < 280 ? 22 : 26;
        switch (view) {
            case HUB -> initHub();
            case WELCOME -> initWelcome();
            case APPEARANCE -> initAppearance();
            case AI -> initAi();
            case BEHAVIOR -> initBehavior();
            case INTEGRATIONS -> initIntegrations();
            case FINISH -> initFinish();
        }
    }

    private void initHub() {
        int body = remote ? row + 26 + 16 + 2 * row : 4 * row + 16 + 2 * row;
        place(body, false);
        int x = innerX();
        int w = innerW();
        int y = contentY;
        y = link(x, y, w, "mcfriend.settings.group.appearance", View.APPEARANCE);
        if (remote) {
            noteY = y + 2;
            y += 26;
        } else {
            y = link(x, y, w, "mcfriend.settings.group.ai", View.AI);
            y = link(x, y, w, "mcfriend.settings.group.behavior", View.BEHAVIOR);
            y = link(x, y, w, "mcfriend.settings.group.integrations", View.INTEGRATIONS);
        }
        ruleY = y + 2;
        y += 16;
        addPress(Component.translatable("mcfriend.settings.onboarding"), button -> {
            if (this.minecraft != null) this.minecraft.setScreen(new ModSettingsScreen(this, true));
        }, x, y, w);
        y += row;
        addPress(Component.translatable("gui.done"), button -> closeToParent(), x, y, w);
    }

    private void initWelcome() {
        place(64, true);
        nav(false, true, false);
    }

    private void initFinish() {
        place(64, true);
        nav(true, false, true);
    }

    private void initAppearance() {
        place(3 * row, true);
        int x = innerX();
        int w = innerW();
        int y = contentY;
        addCoatButton(x, y, w);
        y += row;
        addPress(speechLabel(), button -> {
            BubbleHud.Where[] choices = BubbleHud.Where.values();
            BubbleHud.where(choices[(BubbleHud.where().ordinal() + 1) % choices.length]);
            button.setMessage(speechLabel());
        }, x, y, w);
        y += row;
        addPress(Component.translatable("mcfriend.settings.glow"), button -> {
            if (this.minecraft != null) this.minecraft.setScreen(new GlowConfigScreen(this));
        }, x, y, w);
        nav(true, onboarding, false);
    }

    private void initBehavior() {
        place(7 * row, true);
        int x = innerX();
        int w = innerW();
        int y = contentY;
        addHint(hearingLine(), button -> {
            BoryaPreferences.cycleHearing();
            button.setMessage(hearingLine());
        }, x, y, w, "mcfriend.settings.behavior.hearing.hint");
        y += row;
        speechSlider = new SpeechSpeedSlider(x, y, w, 20, BoryaPreferences.speechSpeed());
        speechSlider.setTooltip(Tooltip.create(Component.translatable("mcfriend.settings.behavior.speech.hint")));
        addRenderableWidget(speechSlider);
        y += row;
        y = toggle(x, y, w, "mcfriend.settings.behavior.voiceInput", "mcfriend.settings.behavior.voiceInput.hint",
            BoryaPreferences::voiceInput, BoryaPreferences::toggleVoiceInput);
        y = toggle(x, y, w, "mcfriend.settings.behavior.explain", "mcfriend.settings.behavior.explain.hint",
            BoryaPreferences::explain, BoryaPreferences::toggleExplain);
        y = toggle(x, y, w, "mcfriend.settings.behavior.paths", "mcfriend.settings.behavior.paths.hint",
            BoryaPreferences::showPaths, BoryaPreferences::togglePaths);
        y = toggle(x, y, w, "mcfriend.settings.behavior.lay", "mcfriend.settings.behavior.lay.hint",
            BoryaPreferences::lay, BoryaPreferences::toggleLay);
        toggle(x, y, w, "mcfriend.settings.behavior.hits", "mcfriend.settings.behavior.hits.hint",
            HitReactions::enabled, HitReactions::toggle);
        nav(true, onboarding, false);
    }

    private void initIntegrations() {
        List<String> ids = IntegrationOptions.available();
        int columns = ids.size() > 1 ? 2 : 1;
        int gridRows = ids.isEmpty() ? 0 : (ids.size() + columns - 1) / columns;
        place(ids.isEmpty() ? 36 : gridRows * row + 28, true);
        int x = innerX();
        int w = innerW();
        int y = contentY;
        if (ids.isEmpty()) {
            noteY = y;
        } else {
            int gap = 8;
            int colW = columns == 2 ? (w - gap) / 2 : w;
            for (int i = 0; i < ids.size(); i++) {
                String id = ids.get(i);
                int col = i % columns;
                int gridRow = i / columns;
                int buttonX = x + col * (colW + gap);
                int buttonW = col == columns - 1 ? w - col * (colW + gap) : colW;
                addPress(integrationLine(id), button -> {
                    IntegrationOptions.toggle(id);
                    button.setMessage(integrationLine(id));
                }, buttonX, y + gridRow * row, buttonW);
            }
            noteY = y + gridRows * row + 4;
        }
        nav(true, onboarding, false);
    }

    private void initAi() {
        AiProvider shown = AiSettings.displayed();
        boolean urlEdit = shown != null && shown.editsUrl();
        boolean urlFixed = shown != null && !urlEdit && shown.fixedUrl() != null;
        boolean key = shown != null && shown.usesKey();
        boolean deepseek = shown == AiProvider.DEEPSEEK;
        int body = row * 2 + 22 + (urlEdit || urlFixed ? 22 : 0) + (key ? 22 : 0) + 12 + 22 + 24 + row + 48;
        place(body, true);
        int x = innerX();
        int w = innerW();
        int y = contentY;
        addPress(providerLine(), button -> {
            AiSettings.cycle();
            rebuildWidgets();
        }, x, y, w);
        y += row;
        addPress(line("mcfriend.settings.ai.enabled", AiSettings.enabled()), button -> {
            AiSettings.toggleEnabled();
            button.setMessage(line("mcfriend.settings.ai.enabled", AiSettings.enabled()));
            refreshStatus();
        }, x, y, w);
        y += row;
        int labelW = labelWidth("mcfriend.settings.ai.model", "mcfriend.settings.ai.url", "mcfriend.settings.ai.key");
        int boxX = x + labelW;
        int boxW = Math.max(40, w - labelW);
        modelBox = sideBox(x, boxX, y, boxW, "mcfriend.settings.ai.model", AiSettings.model(), 128);
        modelBox.setResponder(value -> {
            AiSettings.tryModel(value);
            refreshStatus();
        });
        y += 22;
        if (urlEdit) {
            urlBox = sideBox(x, boxX, y, boxW, "mcfriend.settings.ai.url", AiSettings.url(), 512);
            urlBox.setResponder(value -> {
                AiSettings.tryUrl(value);
                refreshStatus();
            });
            y += 22;
        } else if (urlFixed) {
            captions.add(new Caption(x, y + 6, Component.translatable("mcfriend.settings.line",
                Component.translatable("mcfriend.settings.ai.url"), Component.literal(shown.fixedUrl()))));
            y += 22;
        }
        if (key) {
            captions.add(new Caption(x, y + 6, Component.translatable("mcfriend.settings.ai.key")));
            keyBox = new SecretBox(this.font, boxX, y, boxW, 20);
            keyBox.setValue(AiSettings.apiKey());
            keyBox.setResponder(value -> {
                AiSettings.setApiKey(value);
                refreshStatus();
            });
            addRenderableWidget(keyBox);
            y += 22;
        }
        y += 12;
        int gap = 6;
        int column = (w - gap * 2) / 3;
        int last = w - column * 2 - gap * 2;
        temperatureBox = aboveBox(x, y, column, "mcfriend.settings.ai.temperature", AiSettings.temperatureText());
        tokensBox = aboveBox(x + column + gap, y, column, "mcfriend.settings.ai.tokens", AiSettings.tokensText());
        timeoutBox = aboveBox(x + (column + gap) * 2, y, last, "mcfriend.settings.ai.timeout", AiSettings.timeoutText());
        temperatureBox.setResponder(value -> {
            AiSettings.tryTemperature(value);
            refreshStatus();
        });
        tokensBox.setResponder(value -> {
            AiSettings.tryTokens(value);
            refreshStatus();
        });
        timeoutBox.setResponder(value -> {
            AiSettings.tryTimeout(value);
            refreshStatus();
        });
        y += 24;
        if (deepseek) {
            int half = (w - gap) / 2;
            contextBox = aboveBox(x, y, half, "mcfriend.settings.ai.context", AiSettings.contextText());
            contextBox.setResponder(value -> {
                AiSettings.tryContext(value);
                refreshStatus();
            });
            addPress(thinkingLine(), button -> {
                AiSettings.cycleReasoning();
                button.setMessage(thinkingLine());
            }, x + half + gap, y + 6, w - half - gap);
        } else {
            contextBox = aboveBox(x, y, w, "mcfriend.settings.ai.context", AiSettings.contextText());
            contextBox.setResponder(value -> {
                AiSettings.tryContext(value);
                refreshStatus();
            });
        }
        y += 24;
        addPress(Component.translatable("mcfriend.settings.ai.test"), button -> runProbe(), x, y, w);
        y += row;
        statusY = y;
        y += 24;
        probeY = y;
        refreshStatus();
        nav(true, onboarding, false);
    }

    private void runProbe() {
        if (probing) return;
        int token = ++probeToken;
        probing = true;
        probeText = Component.translatable("mcfriend.settings.ai.test.wait");
        probeColor = 0xFFC8B48A;
        Llm.Settings request = Settings.get().forRequest();
        Llm.probe(request).whenComplete((result, error) -> {
            if (this.minecraft == null) return;
            this.minecraft.execute(() -> {
                if (token != probeToken || this.minecraft.screen != this) return;
                probing = false;
                if (result == null) {
                    probeColor = 0xFF5555;
                    String why = error == null ? "неизвестно" : Secrets.redact(error.getMessage());
                    probeText = Component.literal("Ошибка проверки: " + why);
                } else {
                    probeColor = result.ok() ? 0x55FF55 : 0xFF5555;
                    probeText = Component.literal(result.message());
                }
            });
        });
    }

    private void place(int body, boolean footer) {
        int top = HEADER + 6;
        int bottom = footer ? 32 : 10;
        panelW = Math.min(348, this.width - 16);
        if (panelW < 160) panelW = Math.max(120, this.width - 8);
        int wanted = top + body + bottom;
        int limit = Math.max(120, this.height - 16);
        panelH = Math.min(wanted, limit);
        panelX = (this.width - panelW) / 2;
        panelY = Math.max(8, (this.height - panelH) / 2);
        contentY = panelY + top;
        footerY = panelY + panelH - 26;
    }

    private int innerX() {
        return panelX + PAD;
    }

    private int innerW() {
        return panelW - PAD * 2;
    }

    private int link(int x, int y, int w, String key, View next) {
        addPress(Component.translatable(key), button -> open(next), x, y, w);
        return y + row;
    }

    private int toggle(int x, int y, int w, String nameKey, String hintKey, BooleanSupplier read, Runnable flip) {
        addHint(line(nameKey, read.getAsBoolean()), button -> {
            flip.run();
            button.setMessage(line(nameKey, read.getAsBoolean()));
        }, x, y, w, hintKey);
        return y + row;
    }

    private void addPress(Component label, Button.OnPress press, int x, int y, int w) {
        addRenderableWidget(Button.builder(label, press).bounds(x, y, w, 20).build());
    }

    private void addHint(Component label, Button.OnPress press, int x, int y, int w, String hintKey) {
        addRenderableWidget(Button.builder(label, press)
            .bounds(x, y, w, 20)
            .tooltip(Tooltip.create(Component.translatable(hintKey)))
            .build());
    }

    private int labelWidth(String... keys) {
        int width = 48;
        for (String key : keys) {
            width = Math.max(width, this.font.width(Component.translatable(key)) + 8);
        }
        return Math.min(width, Math.max(48, innerW() / 2));
    }

    private EditBox sideBox(int labelX, int boxX, int y, int width, String labelKey, String value, int max) {
        captions.add(new Caption(labelX, y + 6, Component.translatable(labelKey)));
        return input(boxX, y, width, labelKey, value, max);
    }

    private EditBox aboveBox(int x, int y, int width, String labelKey, String value) {
        captions.add(new Caption(x, y - 11, Component.translatable(labelKey)));
        return input(x, y, width, labelKey, value, 8);
    }

    private EditBox input(int x, int y, int width, String labelKey, String value, int max) {
        EditBox field = new EditBox(this.font, x, y, width, 20, Component.translatable(labelKey));
        field.setMaxLength(max);
        field.setValue(value);
        addRenderableWidget(field);
        return field;
    }

    private void nav(boolean back, boolean next, boolean finish) {
        int y = footerY;
        int x = innerX();
        int w = innerW();
        if (back && (next || finish)) {
            int half = (w - 8) / 2;
            int right = w - half - 8;
            addPress(Component.translatable("mcfriend.settings.back"), button -> back(), x, y, half);
            if (finish) {
                addPress(Component.translatable("mcfriend.settings.onboarding.finish"), button -> {
                    Onboarding.markDone();
                    pending = false;
                    closeToParent();
                }, x + half + 8, y, right);
            } else {
                addPress(Component.translatable("mcfriend.settings.next"), button -> next(), x + half + 8, y, right);
            }
            return;
        }
        if (next) {
            addPress(Component.translatable("mcfriend.settings.next"), button -> next(), x, y, w);
            return;
        }
        if (back) {
            addPress(Component.translatable("mcfriend.settings.back"), button -> back(), x, y, w);
        }
    }

    private void open(View next) {
        view = next;
        rebuildWidgets();
    }

    private void back() {
        if (!onboarding) {
            view = View.HUB;
            rebuildWidgets();
            return;
        }
        view = switch (view) {
            case APPEARANCE -> View.WELCOME;
            case AI -> View.APPEARANCE;
            case BEHAVIOR -> View.AI;
            case INTEGRATIONS -> View.BEHAVIOR;
            case FINISH -> remote ? View.APPEARANCE : View.INTEGRATIONS;
            case WELCOME, HUB -> view;
        };
        rebuildWidgets();
    }

    private void next() {
        view = switch (view) {
            case WELCOME -> View.APPEARANCE;
            case APPEARANCE -> remote ? View.FINISH : View.AI;
            case AI -> View.BEHAVIOR;
            case BEHAVIOR -> View.INTEGRATIONS;
            case INTEGRATIONS -> View.FINISH;
            case FINISH, HUB -> view;
        };
        rebuildWidgets();
    }

    private void closeToParent() {
        if (this.minecraft != null) this.minecraft.setScreen(parent);
    }

    private void refreshStatus() {
        statusKey = AiSettings.status(
            urlBox != null ? urlBox.getValue() : AiSettings.url(),
            modelBox != null ? modelBox.getValue() : AiSettings.model(),
            keyBox != null ? keyBox.getValue() : AiSettings.apiKey(),
            temperatureBox != null ? temperatureBox.getValue() : AiSettings.temperatureText(),
            tokensBox != null ? tokensBox.getValue() : AiSettings.tokensText(),
            timeoutBox != null ? timeoutBox.getValue() : AiSettings.timeoutText(),
            contextBox != null ? contextBox.getValue() : AiSettings.contextText());
    }

    private static Component thinkingLine() {
        return Component.translatable("mcfriend.settings.ai.reasoning", reasoningValue());
    }

    private static Component reasoningValue() {
        return switch (AiSettings.reasoning()) {
            case "low" -> Component.translatable("mcfriend.settings.ai.reasoning.low");
            case "high" -> Component.translatable("mcfriend.settings.ai.reasoning.high");
            case "max" -> Component.translatable("mcfriend.settings.ai.reasoning.max");
            default -> Component.translatable("mcfriend.settings.ai.reasoning.off");
        };
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(graphics, mouseX, mouseY, delta);
        drawPanel(graphics);
        if (ruleY >= 0) {
            graphics.fill(innerX(), ruleY, innerX() + innerW(), ruleY + 1, 0xFF5A4520);
        }
        drawHeader(graphics);
        super.render(graphics, mouseX, mouseY, delta);
        for (Caption caption : captions) {
            graphics.drawString(this.font, caption.text, caption.x, caption.y, 0xFFC8B48A);
        }
        switch (view) {
            case WELCOME -> drawWrapped(graphics, Component.translatable(remote
                ? "mcfriend.settings.onboarding.welcome.server"
                : "mcfriend.settings.onboarding.welcome"), contentY, 0xFFE6D7B8);
            case FINISH -> drawWrapped(graphics, Component.translatable("mcfriend.settings.onboarding.done"), contentY, 0xFFE6D7B8);
            case AI -> {
                if (!"mcfriend.settings.ai.off".equals(statusKey)) {
                    drawWrapped(graphics, statusText(statusKey), statusY, statusColor(statusKey));
                }
                if (probeText != null && probeY >= 0) {
                    drawWrapped(graphics, probeText, probeY, probeColor);
                }
            }
            case INTEGRATIONS -> {
                if (noteY >= 0) {
                    Component note = IntegrationOptions.available().isEmpty()
                        ? Component.translatable("mcfriend.settings.integration.none")
                        : Component.translatable("mcfriend.settings.integration.restart");
                    drawWrapped(graphics, note, Math.min(noteY, footerY - 24), 0xFFC8B48A);
                }
            }
            case HUB -> {
                if (noteY >= 0) {
                    drawWrapped(graphics, Component.translatable("mcfriend.settings.server"), noteY, 0xFFC8B48A);
                }
            }
            case APPEARANCE, BEHAVIOR -> {
            }
        }
    }

    private void drawPanel(GuiGraphics graphics) {
        int x1 = panelX;
        int y1 = panelY;
        int x2 = panelX + panelW;
        int y2 = panelY + panelH;
        graphics.fill(x1, y1, x2, y2, 0xF01B1409);
        graphics.fill(x1 + 1, y1 + 1, x2 - 1, y1 + HEADER, 0xFF24180C);
        graphics.fill(x1, y1, x2, y1 + 1, 0xFFC9A24A);
        graphics.fill(x1, y2 - 1, x2, y2, 0xFFC9A24A);
        graphics.fill(x1, y1, x1 + 1, y2, 0xFFC9A24A);
        graphics.fill(x2 - 1, y1, x2, y2, 0xFFC9A24A);
        graphics.fill(x1 + 1, y1 + 1, x2 - 1, y1 + 2, 0xFF5A4520);
        graphics.fill(x1 + 1, y2 - 2, x2 - 1, y2 - 1, 0xFF5A4520);
        graphics.fill(x1 + 1, y1 + 1, x1 + 2, y2 - 1, 0xFF5A4520);
        graphics.fill(x2 - 2, y1 + 1, x2 - 1, y2 - 1, 0xFF5A4520);
        graphics.fill(x1 + 2, y1 + HEADER, x2 - 2, y1 + HEADER + 1, 0xFF5A4520);
    }

    private void drawHeader(GuiGraphics graphics) {
        int titleY = panelY + 8;
        int stepW = 0;
        if (onboarding) {
            Component step = Component.translatable("mcfriend.settings.step", stepNumber(), remote ? REMOTE_STEPS : STEPS);
            stepW = this.font.width(step);
            graphics.drawString(this.font, step, panelX + panelW - PAD - stepW, titleY, 0xFFC8B48A);
        }
        graphics.drawString(this.font, header(), panelX + PAD, titleY, 0xFFFFD966);
    }

    private int drawWrapped(GuiGraphics graphics, Component text, int y, int color) {
        int shown = y;
        int center = panelX + panelW / 2;
        for (FormattedCharSequence line : this.font.split(text, Math.max(40, innerW()))) {
            graphics.drawCenteredString(this.font, line, center, shown, color);
            shown += 11;
        }
        return shown;
    }

    private Component header() {
        return switch (view) {
            case HUB -> Component.translatable("mcfriend.settings.title");
            case WELCOME -> Component.translatable("mcfriend.settings.onboarding.title");
            case FINISH -> Component.translatable("mcfriend.settings.onboarding.ready");
            case APPEARANCE -> Component.translatable("mcfriend.settings.group.appearance");
            case AI -> Component.translatable("mcfriend.settings.group.ai");
            case BEHAVIOR -> Component.translatable("mcfriend.settings.group.behavior");
            case INTEGRATIONS -> Component.translatable("mcfriend.settings.group.integrations");
        };
    }

    private int stepNumber() {
        return switch (view) {
            case WELCOME -> 1;
            case APPEARANCE -> 2;
            case AI -> 3;
            case BEHAVIOR -> 4;
            case INTEGRATIONS -> 5;
            case FINISH -> remote ? REMOTE_STEPS : STEPS;
            case HUB -> 1;
        };
    }

    /** Same coat cycle as the button #154 added: {@code BoryaSkins.cycle()} writes {@code borya.skin} at once. */
    private void addCoatButton(int x, int y, int w) {
        addPress(skinLabel(), button -> {
            BoryaSkins.cycle();
            button.setMessage(skinLabel());
        }, x, y, w);
    }

    private static Component skinLabel() {
        return Component.translatable("mcfriend.settings.skin", BoryaSkins.get().name());
    }

    private static Component speechLabel() {
        String key = switch (BubbleHud.where()) {
            case ABOVE_HEAD -> "mcfriend.settings.speech.head";
            case ABOVE_INVENTORY -> "mcfriend.settings.speech.inventory";
            case AND_THERE_AND_THERE -> "mcfriend.settings.speech.both";
            case CHAT -> "mcfriend.settings.speech.chat";
        };
        return Component.translatable(key);
    }

    private void flushSpeech() {
        if (speechDirty) {
            speechDirty = false;
            BoryaPreferences.saveSpeechSpeed();
        }
    }

    @Override
    public void removed() {
        flushSpeech();
        super.removed();
    }

    private final class SpeechSpeedSlider extends AbstractSliderButton {
        private SpeechSpeedSlider(int x, int y, int width, int height, double initial) {
            super(x, y, width, height, Component.empty(),
                (initial - BoryaPreferences.MIN_SPEECH) / (BoryaPreferences.MAX_SPEECH - BoryaPreferences.MIN_SPEECH));
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable("mcfriend.settings.behavior.speech", BoryaPreferences.speechText()));
        }

        @Override
        protected void applyValue() {
            double span = BoryaPreferences.MAX_SPEECH - BoryaPreferences.MIN_SPEECH;
            double speed = BoryaPreferences.MIN_SPEECH + Math.round(this.value * span * 10.0) / 10.0;
            BoryaPreferences.setSpeechSpeed(speed);
            speechDirty = true;
            updateMessage();
        }

        @Override
        public void onRelease(double mouseX, double mouseY) {
            super.onRelease(mouseX, mouseY);
            flushSpeech();
        }
    }

    private static Component hearingLine() {
        return Component.translatable("mcfriend.settings.behavior.hearing", BoryaPreferences.hearingText());
    }

    private static Component line(String nameKey, boolean on) {
        return Component.translatable("mcfriend.settings.line", Component.translatable(nameKey), onOff(on));
    }

    private static Component onOff(boolean on) {
        return Component.translatable(on ? "mcfriend.settings.on" : "mcfriend.settings.off");
    }

    private static Component providerLine() {
        AiProvider provider = AiSettings.displayed();
        Component name = provider == null
            ? Component.translatable("mcfriend.settings.ai.provider.unknown", AiSettings.providerId())
            : providerName(provider);
        return Component.translatable("mcfriend.settings.ai.provider", name);
    }

    private static Component providerName(AiProvider provider) {
        return switch (provider) {
            case OLLAMA -> Component.translatable("mcfriend.settings.ai.provider.ollama");
            case OPENAI -> Component.translatable("mcfriend.settings.ai.provider.openai");
            case DEEPSEEK -> Component.translatable("mcfriend.settings.ai.provider.deepseek");
            case OPENROUTER -> Component.translatable("mcfriend.settings.ai.provider.openrouter");
            case LMSTUDIO -> Component.translatable("mcfriend.settings.ai.provider.lmstudio");
            case COMPATIBLE -> Component.translatable("mcfriend.settings.ai.provider.compatible");
        };
    }

    private static Component integrationLine(String id) {
        return Component.translatable("mcfriend.settings.line", integrationName(id), onOff(IntegrationOptions.enabled(id)));
    }

    private static Component integrationName(String id) {
        return switch (id) {
            case "carryon" -> Component.translatable("mcfriend.settings.integration.carryon");
            case "farmersdelight" -> Component.translatable("mcfriend.settings.integration.delight");
            case "dynamictrees" -> Component.translatable("mcfriend.settings.integration.dynamictrees");
            case "emotecraft" -> Component.translatable("mcfriend.settings.integration.emotecraft");
            case "exposure" -> Component.translatable("mcfriend.settings.integration.exposure");
            case "handlight" -> Component.translatable("mcfriend.settings.integration.handlight");
            case "patpat" -> Component.translatable("mcfriend.settings.integration.patpat");
            case "pingwheel" -> Component.translatable("mcfriend.settings.integration.pingwheel");
            case "playerrevive" -> Component.translatable("mcfriend.settings.integration.playerrevive");
            case "gravestone" -> Component.translatable("mcfriend.settings.integration.gravestone");
            case "corpse" -> Component.translatable("mcfriend.settings.integration.corpse");
            case "toughasnails" -> Component.translatable("mcfriend.settings.integration.toughasnails");
            default -> Component.translatable("mcfriend.settings.integration.none");
        };
    }

    private static Component statusText(String key) {
        return switch (key) {
            case "mcfriend.settings.ai.ok" -> Component.translatable("mcfriend.settings.ai.ok");
            case "mcfriend.settings.ai.off" -> Component.translatable("mcfriend.settings.ai.off");
            case "mcfriend.settings.ai.error.provider" -> Component.translatable("mcfriend.settings.ai.error.provider");
            case "mcfriend.settings.ai.error.url" -> Component.translatable("mcfriend.settings.ai.error.url");
            case "mcfriend.settings.ai.error.model" -> Component.translatable("mcfriend.settings.ai.error.model");
            case "mcfriend.settings.ai.error.key" -> Component.translatable("mcfriend.settings.ai.error.key");
            case "mcfriend.settings.ai.error.temperature" -> Component.translatable("mcfriend.settings.ai.error.temperature");
            case "mcfriend.settings.ai.error.tokens" -> Component.translatable("mcfriend.settings.ai.error.tokens");
            case "mcfriend.settings.ai.error.timeout" -> Component.translatable("mcfriend.settings.ai.error.timeout");
            case "mcfriend.settings.ai.error.context" -> Component.translatable("mcfriend.settings.ai.error.context");
            default -> Component.translatable("mcfriend.settings.ai.error.provider");
        };
    }

    private static int statusColor(String key) {
        if ("mcfriend.settings.ai.ok".equals(key)) return 0x55FF55;
        if ("mcfriend.settings.ai.off".equals(key)) return 0xFFCC55;
        return 0xFF5555;
    }

    private enum View {
        HUB,
        WELCOME,
        APPEARANCE,
        AI,
        BEHAVIOR,
        INTEGRATIONS,
        FINISH
    }

    private static final class Caption {
        private final int x;
        private final int y;
        private final Component text;

        private Caption(int x, int y, Component text) {
            this.x = x;
            this.y = y;
            this.text = text;
        }
    }

    private static final class SecretBox extends EditBox {
        private SecretBox(Font font, int x, int y, int width, int height) {
            super(font, x, y, width, height, Component.translatable("mcfriend.settings.ai.key"));
            setMaxLength(512);
            setFormatter((text, offset) -> FormattedCharSequence.forward(Secrets.mask(text == null ? "" : text), Style.EMPTY));
        }

        @Override
        protected MutableComponent createNarrationMessage() {
            return Component.translatable("mcfriend.settings.ai.key");
        }
    }
}
