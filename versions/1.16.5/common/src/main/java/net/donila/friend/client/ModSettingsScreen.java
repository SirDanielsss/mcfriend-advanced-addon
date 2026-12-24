package net.donila.friend.client;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.donila.friend.platform.ClientOnly;
import net.donila.friend.settings.BoryaPreferences;
import net.donila.friend.settings.HitReactions;
import net.donila.friend.settings.IntegrationOptions;
import net.donila.friend.settings.Onboarding;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

/**
 * Settings and first-join introduction on 1.16.5.
 * There is no glow screen and no LLM client here, so those pages are omitted.
 */
@ClientOnly
public final class ModSettingsScreen extends Screen {
    private static final int STEPS = 5;
    /** Welcome, appearance, finish. */
    private static final int REMOTE_STEPS = 3;
    private static final int HEADER = 24;
    private static final int PAD = 14;
    private static boolean pending;

    private final Screen parent;
    private final boolean onboarding;
    private final boolean remote;
    private View view;
    private final List<ButtonWidget> hinted = new ArrayList<ButtonWidget>();
    private final List<Text> hintText = new ArrayList<Text>();
    private int panelX;
    private int panelY;
    private int panelW;
    private int panelH;
    private int contentY;
    private int footerY;
    private int ruleY = -1;
    private int row = 26;
    private int noteY = -1;

    public ModSettingsScreen(Screen parent) {
        this(parent, false, View.HUB);
    }

    private ModSettingsScreen(Screen parent, boolean onboarding) {
        this(parent, onboarding, onboarding ? View.WELCOME : View.HUB);
    }

    private ModSettingsScreen(Screen parent, boolean onboarding, View view) {
        super(new TranslatableText("mcfriend.settings.title"));
        this.parent = parent;
        this.onboarding = onboarding;
        this.remote = onRemoteServer();
        this.view = view;
    }

    /**
     * On someone else's server Borya reads the behavior and integration settings from the server's own config,
     * so here only this computer's pages are shown.
     */
    private static boolean onRemoteServer() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.world != null && !client.isInSingleplayer();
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

    public static void openIfNeeded(MinecraftClient client) {
        if (!pending || Onboarding.done() || client.player == null || client.currentScreen != null) return;
        pending = false;
        client.openScreen(new ModSettingsScreen(null, true));
    }

    @Override
    public void onClose() {
        if (view != View.HUB && !(onboarding && view == View.WELCOME)) {
            back();
            return;
        }
        if (this.client != null) this.client.openScreen(parent);
    }

    @Override
    protected void init() {
        hinted.clear();
        hintText.clear();
        noteY = -1;
        ruleY = -1;
        row = this.height < 280 ? 22 : 26;
        switch (view) {
            case HUB:
                initHub();
                break;
            case WELCOME:
                place(64, true);
                nav(false, true, false);
                break;
            case APPEARANCE:
                initAppearance();
                break;
            case BEHAVIOR:
                initBehavior();
                break;
            case INTEGRATIONS:
                initIntegrations();
                break;
            case FINISH:
                place(64, true);
                nav(true, false, true);
                break;
            default:
                break;
        }
    }

    private void initHub() {
        int body = remote ? row + 26 + 16 + 2 * row : 3 * row + 16 + 2 * row;
        place(body, false);
        int x = innerX();
        int w = innerW();
        int y = contentY;
        y = link(x, y, w, "mcfriend.settings.group.appearance", View.APPEARANCE);
        if (remote) {
            noteY = y + 2;
            y += 26;
        } else {
            y = link(x, y, w, "mcfriend.settings.group.behavior", View.BEHAVIOR);
            y = link(x, y, w, "mcfriend.settings.group.integrations", View.INTEGRATIONS);
        }
        ruleY = y + 2;
        y += 16;
        addButton(new ButtonWidget(x, y, w, 20, new TranslatableText("mcfriend.settings.onboarding"), button -> {
            if (this.client != null) this.client.openScreen(new ModSettingsScreen(this, true));
        }));
        y += row;
        addButton(new ButtonWidget(x, y, w, 20, new TranslatableText("gui.done"), button -> closeToParent()));
    }

    private void initAppearance() {
        place(2 * row, true);
        int x = innerX();
        int w = innerW();
        int y = contentY;
        addCoatButton(x, y, w);
        y += row;
        addButton(new ButtonWidget(x, y, w, 20, speechLabel(), button -> {
            BubbleHud.Where[] choices = BubbleHud.Where.values();
            BubbleHud.where(choices[(BubbleHud.where().ordinal() + 1) % choices.length]);
            button.setMessage(speechLabel());
        }));
        nav(true, onboarding, false);
    }

    private void initBehavior() {
        place(5 * row, true);
        int x = innerX();
        int w = innerW();
        int y = contentY;
        rememberHint(new ButtonWidget(x, y, w, 20, hearingLine(), button -> {
            BoryaPreferences.cycleHearing();
            button.setMessage(hearingLine());
        }), "mcfriend.settings.behavior.hearing.hint");
        y += row;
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
                addButton(new ButtonWidget(buttonX, y + gridRow * row, buttonW, 20, integrationLine(id), button -> {
                    IntegrationOptions.toggle(id);
                    button.setMessage(integrationLine(id));
                }));
            }
            noteY = y + gridRows * row + 4;
        }
        nav(true, onboarding, false);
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

    private int link(int x, int y, int w, String key, View nextView) {
        addButton(new ButtonWidget(x, y, w, 20, new TranslatableText(key), button -> open(nextView)));
        return y + row;
    }

    private int toggle(int x, int y, int w, String nameKey, String hintKey, BooleanSupplier read, Runnable flip) {
        rememberHint(new ButtonWidget(x, y, w, 20, line(nameKey, read.getAsBoolean()), button -> {
            flip.run();
            button.setMessage(line(nameKey, read.getAsBoolean()));
        }), hintKey);
        return y + row;
    }

    private void rememberHint(ButtonWidget button, String hintKey) {
        hinted.add(button);
        hintText.add(new TranslatableText(hintKey));
        addButton(button);
    }

    private void nav(boolean back, boolean next, boolean finish) {
        int y = footerY;
        int x = innerX();
        int w = innerW();
        if (back && (next || finish)) {
            int half = (w - 8) / 2;
            int right = w - half - 8;
            addButton(new ButtonWidget(x, y, half, 20, new TranslatableText("mcfriend.settings.back"), button -> back()));
            if (finish) {
                addButton(new ButtonWidget(x + half + 8, y, right, 20, new TranslatableText("mcfriend.settings.onboarding.finish"), button -> {
                    Onboarding.markDone();
                    pending = false;
                    closeToParent();
                }));
            } else {
                addButton(new ButtonWidget(x + half + 8, y, right, 20, new TranslatableText("mcfriend.settings.next"), button -> next()));
            }
            return;
        }
        if (next) {
            addButton(new ButtonWidget(x, y, w, 20, new TranslatableText("mcfriend.settings.next"), button -> next()));
            return;
        }
        if (back) {
            addButton(new ButtonWidget(x, y, w, 20, new TranslatableText("mcfriend.settings.back"), button -> back()));
        }
    }

    private void open(View nextView) {
        view = nextView;
        if (this.client != null) this.init(this.client, this.width, this.height);
    }

    private void back() {
        if (!onboarding) {
            view = View.HUB;
            if (this.client != null) this.init(this.client, this.width, this.height);
            return;
        }
        switch (view) {
            case APPEARANCE:
                view = View.WELCOME;
                break;
            case BEHAVIOR:
                view = View.APPEARANCE;
                break;
            case INTEGRATIONS:
                view = View.BEHAVIOR;
                break;
            case FINISH:
                view = remote ? View.APPEARANCE : View.INTEGRATIONS;
                break;
            case WELCOME:
            case HUB:
            default:
                break;
        }
        if (this.client != null) this.init(this.client, this.width, this.height);
    }

    private void next() {
        switch (view) {
            case WELCOME:
                view = View.APPEARANCE;
                break;
            case APPEARANCE:
                view = remote ? View.FINISH : View.BEHAVIOR;
                break;
            case BEHAVIOR:
                view = View.INTEGRATIONS;
                break;
            case INTEGRATIONS:
                view = View.FINISH;
                break;
            case FINISH:
            case HUB:
            default:
                break;
        }
        if (this.client != null) this.init(this.client, this.width, this.height);
    }

    private void closeToParent() {
        if (this.client != null) this.client.openScreen(parent);
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        this.renderBackground(matrices);
        drawPanel(matrices);
        if (ruleY >= 0) {
            fill(matrices, innerX(), ruleY, innerX() + innerW(), ruleY + 1, 0xFF5A4520);
        }
        drawHeader(matrices);
        super.render(matrices, mouseX, mouseY, delta);
        switch (view) {
            case WELCOME:
                drawWrapped(matrices, new TranslatableText(remote
                    ? "mcfriend.settings.onboarding.welcome.server"
                    : "mcfriend.settings.onboarding.welcome"), contentY, 0xFFE6D7B8);
                break;
            case FINISH:
                drawWrapped(matrices, new TranslatableText("mcfriend.settings.onboarding.done"), contentY, 0xFFE6D7B8);
                break;
            case INTEGRATIONS:
                if (noteY >= 0) {
                    Text note = IntegrationOptions.available().isEmpty()
                        ? new TranslatableText("mcfriend.settings.integration.none")
                        : new TranslatableText("mcfriend.settings.integration.restart");
                    drawWrapped(matrices, note, Math.min(noteY, footerY - 24), 0xFFC8B48A);
                }
                break;
            case HUB:
                if (noteY >= 0) {
                    drawWrapped(matrices, new TranslatableText("mcfriend.settings.server"), noteY, 0xFFC8B48A);
                }
                break;
            case APPEARANCE:
            case BEHAVIOR:
            default:
                break;
        }
        for (int i = 0; i < hinted.size(); i++) {
            if (hinted.get(i).isHovered()) {
                this.renderOrderedTooltip(matrices, this.textRenderer.wrapLines(hintText.get(i), 200), mouseX, mouseY);
                break;
            }
        }
    }

    private void drawPanel(MatrixStack matrices) {
        int x1 = panelX;
        int y1 = panelY;
        int x2 = panelX + panelW;
        int y2 = panelY + panelH;
        fill(matrices, x1, y1, x2, y2, 0xF01B1409);
        fill(matrices, x1 + 1, y1 + 1, x2 - 1, y1 + HEADER, 0xFF24180C);
        fill(matrices, x1, y1, x2, y1 + 1, 0xFFC9A24A);
        fill(matrices, x1, y2 - 1, x2, y2, 0xFFC9A24A);
        fill(matrices, x1, y1, x1 + 1, y2, 0xFFC9A24A);
        fill(matrices, x2 - 1, y1, x2, y2, 0xFFC9A24A);
        fill(matrices, x1 + 1, y1 + 1, x2 - 1, y1 + 2, 0xFF5A4520);
        fill(matrices, x1 + 1, y2 - 2, x2 - 1, y2 - 1, 0xFF5A4520);
        fill(matrices, x1 + 1, y1 + 1, x1 + 2, y2 - 1, 0xFF5A4520);
        fill(matrices, x2 - 2, y1 + 1, x2 - 1, y2 - 1, 0xFF5A4520);
        fill(matrices, x1 + 2, y1 + HEADER, x2 - 2, y1 + HEADER + 1, 0xFF5A4520);
    }

    private void drawHeader(MatrixStack matrices) {
        int titleY = panelY + 8;
        if (onboarding) {
            Text step = new TranslatableText("mcfriend.settings.step", stepNumber(), remote ? REMOTE_STEPS : STEPS);
            int stepW = this.textRenderer.getWidth(step);
            this.textRenderer.draw(matrices, step, panelX + panelW - PAD - stepW, titleY, 0xFFC8B48A);
        }
        this.textRenderer.draw(matrices, header(), panelX + PAD, titleY, 0xFFFFD966);
    }

    private void drawWrapped(MatrixStack matrices, Text text, int y, int color) {
        int shown = y;
        int center = panelX + panelW / 2;
        for (OrderedText line : this.textRenderer.wrapLines(text, Math.max(40, innerW()))) {
            int x = center - this.textRenderer.getWidth(line) / 2;
            this.textRenderer.draw(matrices, line, x, shown, color);
            shown += 11;
        }
    }

    private Text header() {
        switch (view) {
            case WELCOME:
                return new TranslatableText("mcfriend.settings.onboarding.title");
            case FINISH:
                return new TranslatableText("mcfriend.settings.onboarding.ready");
            case APPEARANCE:
                return new TranslatableText("mcfriend.settings.group.appearance");
            case BEHAVIOR:
                return new TranslatableText("mcfriend.settings.group.behavior");
            case INTEGRATIONS:
                return new TranslatableText("mcfriend.settings.group.integrations");
            case HUB:
            default:
                return new TranslatableText("mcfriend.settings.title");
        }
    }

    private int stepNumber() {
        switch (view) {
            case WELCOME:
                return 1;
            case APPEARANCE:
                return 2;
            case BEHAVIOR:
                return 3;
            case INTEGRATIONS:
                return 4;
            case FINISH:
                return remote ? REMOTE_STEPS : STEPS;
            case HUB:
            default:
                return 1;
        }
    }

    /** Same coat cycle as #153: {@code BoryaSkin.cycle()} writes {@code borya.skin} at once. */
    private void addCoatButton(int x, int y, int w) {
        addButton(new ButtonWidget(x, y, w, 20, skinLabel(), button -> {
            BoryaSkin.cycle();
            button.setMessage(skinLabel());
        }));
    }

    private static Text skinLabel() {
        return new TranslatableText("mcfriend.settings.skin", new TranslatableText(BoryaSkin.selected().translationKey()));
    }

    private static Text speechLabel() {
        switch (BubbleHud.where()) {
            case ABOVE_HEAD:
                return new TranslatableText("mcfriend.settings.speech.head");
            case AND_THERE_AND_THERE:
                return new TranslatableText("mcfriend.settings.speech.both");
            case ABOVE_INVENTORY:
            default:
                return new TranslatableText("mcfriend.settings.speech.inventory");
        }
    }

    private static Text hearingLine() {
        return new TranslatableText("mcfriend.settings.behavior.hearing", BoryaPreferences.hearingText());
    }

    private static Text line(String nameKey, boolean on) {
        return new TranslatableText("mcfriend.settings.line", new TranslatableText(nameKey), onOff(on));
    }

    private static Text onOff(boolean on) {
        return new TranslatableText(on ? "mcfriend.settings.on" : "mcfriend.settings.off");
    }

    private static Text integrationLine(String id) {
        return new TranslatableText("mcfriend.settings.line", integrationName(id), onOff(IntegrationOptions.enabled(id)));
    }

    private static Text integrationName(String id) {
        switch (id) {
            case "carryon":
                return new TranslatableText("mcfriend.settings.integration.carryon");
            case "farmersdelight":
                return new TranslatableText("mcfriend.settings.integration.delight");
            case "dynamictrees":
                return new TranslatableText("mcfriend.settings.integration.dynamictrees");
            case "exposure":
                return new TranslatableText("mcfriend.settings.integration.exposure");
            case "handlight":
                return new TranslatableText("mcfriend.settings.integration.handlight");
            case "emotecraft":
                return new TranslatableText("mcfriend.settings.integration.emotecraft");
            case "patpat":
                return new TranslatableText("mcfriend.settings.integration.patpat");
            case "pingwheel":
                return new TranslatableText("mcfriend.settings.integration.pingwheel");
            case "playerrevive":
                return new TranslatableText("mcfriend.settings.integration.playerrevive");
            case "gravestone":
                return new TranslatableText("mcfriend.settings.integration.gravestone");
            case "corpse":
                return new TranslatableText("mcfriend.settings.integration.corpse");
            case "toughasnails":
                return new TranslatableText("mcfriend.settings.integration.toughasnails");
            default:
                return new TranslatableText("mcfriend.settings.integration.none");
        }
    }

    private enum View {
        HUB,
        WELCOME,
        APPEARANCE,
        BEHAVIOR,
        INTEGRATIONS,
        FINISH
    }
}
