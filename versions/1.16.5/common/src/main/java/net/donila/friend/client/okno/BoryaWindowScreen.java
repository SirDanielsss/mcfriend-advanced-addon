/*
 * Decompiled with CFR 0.152.
 * Порт 1.21.1 -> 1.16.5 (yarn):
 * - Screen+ScreenHandlerProvider -> HandledScreen<ОкноБори> (SPI registerMenuScreen требует HandledScreen);
 *   render полностью переопределён (слоты/фон HandledScreen не рисуются, как в оригинале),
 *   mouseClicked/mouseDragged/mouseReleased не зовут super (в оригинале super = Screen без детей),
 *   tick/removed без super (HandledScreen добавил бы проверку смерти и handler.close).
 * - DrawContext -> MatrixStack + DrawableHelper/TextRenderer/ItemRenderer; drawGuiTexture -> drawTexture;
 *   drawBorder -> 4 fill; drawItemTooltip -> Screen.renderTooltip; drawSprite есть в 1.16.5 (javap).
 * - shouldPause -> isPauseScreen; close -> onClose; inventoryKey -> keyInventory;
 *   ScreenHandler.onClosed (1.21) -> close(PlayerEntity) (1.16.5, javap).
 * - InventoryScreen.drawEntity: 1.16.5 6-арг (центрX, низY, размер, mouseX-центрX, mouseY-низY, entity).
 * - SoundEvents.BLOCK_VAULT_* (1.21) -> BLOCK_CHEST_OPEN/CLOSE (ближайший аналог в 1.16.5).
 * - Иконки сердца/еды: 1.21 hud-спрайты -> регионы GUI_ICONS_TEXTURE (52,0)/(52,27) 9x9 -> 18x18.
 * - Identifier текстур: 1.16.5 bindTexture сам добавляет textures/ и .png.
 */
package net.donila.friend.client.okno;

import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtCompound;
import net.donila.friend.talk.Language;
import net.donila.friend.platform.ClientOnly;

import net.minecraft.text.LiteralText;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaSack;
import net.donila.friend.okno.BoryaDoll;
import net.donila.friend.okno.BoryaWindow;
import net.donila.friend.okno.BoryaWindowState;
import net.donila.friend.okno.BoryaWindowFigure;
import net.donila.friend.task.WoodenThings;
import net.donila.friend.task.OtherWorld;
import net.donila.friend.task.IronThings;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.Window;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.OrderedText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.World;
import net.minecraft.util.math.Matrix4f;
import org.lwjgl.opengl.GL11;

@ClientOnly
public final class BoryaWindowScreen
extends HandledScreen<BoryaWindow> {
    static volatile BoryaWindowState state;
    private static BoryaDoll doll;
    private static int dollWhose;
    private static final ArrayDeque<BoryaWindowFigure> waitDoll;
    static final int DOLL_STOCK = 3;
    private static final int WIDTH = 370;
    private static final int HEIGHT = 244;
    private static final int MAP_SH = 374;
    private static final int MAP_IN = 253;
    private static final Identifier FRAME_BOX;
    private static final Identifier TABLE;
    private static final int TABLE_SH = 84;
    private static final int TABLE_IN = 26;
    private static final int TABLE_X = 143;
    private static final int FRAME_BOX_SH = 374;
    private static final int FRAME_BOX_IN = 248;
    private static final int STRIPE = 12;
    private static final int STRIPE_LOWER = 13;
    private static final int CORNER2 = 26;
    private static final int STEP_DRAW_PIC = 16;
    private static final int CX = 185;
    private static final int CY = 122;
    private static final int SQUEEZE = 14;
    private static final double BACKGROUND_MS = 150.0;
    private static final double CORNER_MS = 160.0;
    private static final double FLIGHT = 1.4;
    private static final double TABLE_WITH = 125.0;
    private static final double TABLE_MS = 210.0;
    private static final double INSIDE_WITH = 165.0;
    private static final double INSIDE_MS = 150.0;
    private static final double SPRINGY = 1.25;
    private static final double PERIOD = 0.8;
    private static final double END;
    private static final int DARKER = -15527149;
    private static final long BEGAN = Long.MIN_VALUE;
    private long openShort = Long.MIN_VALUE;
    private long close = -1L;
    private double closeOffFrom;
    private boolean soundTable;
    private Framebuffer sharp;
    private static final Identifier HEART;
    private static final Identifier FOOD;
    private static final Identifier LIGHTNING;
    private static final int ARMOR_X = 17;
    private static final int ARMOR_Y = 30;
    private static final int ARMOR_I = 32;
    private static final int ARMOR_STEP = 38;
    private static final int BORYA_X1 = 53;
    private static final int BORYA_Y1 = 30;
    private static final int BORYA_X2 = 197;
    private static final int BORYA_Y2 = 176;
    private static final int TOOL_SHORT_X = 17;
    private static final int TOOL_SHORT_Y = 184;
    private static final int TOOL_SHORT_I = 22;
    private static final int SHIELD_X = 175;
    private static final int P_X1 = 203;
    private static final int P_X2 = 353;
    private static final int WHERE_Y1 = 30;
    private static final int WHERE_Y2 = 58;
    private static final int TASK_Y1 = 62;
    private static final int TASK_Y2 = 104;
    private static final int STRIPE_Y1 = 108;
    private static final int STRIPE_Y2 = 170;
    private static final int NEED_Y1 = 174;
    private static final int NEED_Y2 = 206;
    private static final int PARTS = 10;
    private static final int PARTS2 = 12;
    private static final int SIGNATURE = -4934476;
    private static final int WHITE = -1;
    private static final int HAND = -1522361;
    private static final Identifier[] STRENGTH;
    private final BoryaWindow menu;
    NbtList history = new NbtList();
    private boolean historyOpen;
    private int historyOffset;
    private int historyRows;
    private float k = 1.0f;
    private float x0;
    private float y0;
    private boolean pulls;

    static void figure(BoryaWindowFigure f) {
        MinecraftClient game = MinecraftClient.getInstance();
        if (game.world == null || !(game.currentScreen instanceof BoryaWindowScreen)) {
            return;
        }
        if (doll == null || doll.getEntityWorld() != game.world || dollWhose != f.borya()) {
            doll = new BoryaDoll((World)game.world);
            dollWhose = f.borya();
        }
        waitDoll.add(f);
        while (waitDoll.size() > 3) {
            waitDoll.poll();
        }
    }

    static void forgetsDoll() {
        waitDoll.clear();
    }

    public BoryaWindowScreen(BoryaWindow menu, PlayerInventory your, Text title) {
        super(menu, your, title);
        this.menu = menu;
        WorldCopy.HE.clearAway();
        BeingsInWindow.clearAway();
    }

    @Override
    public BoryaWindow getScreenHandler() {
        return this.menu;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /* HandledScreen требует abstract drawBackground; render переопределён целиком и не зовёт его. */
    @Override
    protected void drawBackground(MatrixStack g, float delta, int mouseX, int mouseY) {
    }

    private void drawHistory(MatrixStack g) {
        DrawableHelper.fill(g, 16, 212, 354, 230, 0xff303030);
        this.textRenderer.drawWithShadow(g, historyOpen ? Language.tr("‹ назад") : Language.tr("История реплик"), 22, 217, -1);
        if (!this.historyOpen) return;

        DrawableHelper.fill(g, 14, 28, 356, 208, 0xff171717);
        int row = 0;
        for (int i = 0; i < history.size(); i++) {
            NbtCompound entry = history.getCompound(i);
            NbtCompound translations = entry.getCompound("tr");
            String text = translations.getString(Language.lang());
            if (text.isEmpty()) text = translations.getString("en");
            if (text.isEmpty() || "ru".equals(Language.lang())) text = entry.getString("text");
            long seconds = Math.max(0L, (this.client.world.getTime() - entry.getLong("tick")) / 20L);
            String elapsed = String.format(java.util.Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
            String prefix = Language.tr("%s назад").replace("%s", elapsed) + " · ";
            if (entry.getBoolean("addressed")) prefix += Language.tr("говорит тебе") + " · ";
            for (net.minecraft.text.OrderedText line : this.textRenderer.wrapLines(new net.minecraft.text.LiteralText(prefix + text), 326)) {
                if (row >= historyOffset && row < historyOffset + 15) {
                    this.textRenderer.drawWithShadow(g, line, 21, 34 + (row - historyOffset) * 11, -1);
                }
                row++;
            }
            row++;
        }
        historyRows = row;
        if (history.isEmpty()) {
            this.textRenderer.drawWithShadow(g, Language.tr("Боря пока ничего не сказал"), 21, 34, -1);
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (!historyOpen) return super.mouseScrolled(mouseX, mouseY, amount);
        historyOffset = Math.max(0, Math.min(Math.max(0, historyRows - 15), historyOffset - (int)Math.signum(amount) * 3));
        return true;
    }

    private void arrangement() {
        Window window = this.client.getWindow();
        int p = (int)Math.max(1.0, Math.floor(Math.min(0.6 * (double)window.getFramebufferWidth() / 370.0, 0.75 * (double)window.getFramebufferHeight() / 244.0)));
        double gs = window.getScaleFactor();
        this.k = (float)((double)p / gs);
        this.x0 = (float)(Math.floor((double)(window.getFramebufferWidth() - 370 * p) / 2.0) / gs);
        this.y0 = (float)(Math.floor((double)(window.getFramebufferHeight() - 244 * p) / 2.0 + (double)(3 * p)) / gs);
    }

    @Override
    public void render(MatrixStack g, int mouseX, int mouseY, float delta) {
        double t = this.moment();
        if (this.close >= 0L && t <= 0.0) {
            return;
        }
        this.background(g, mouseX, mouseY, delta, BoryaWindowScreen.smooth(BoryaWindowScreen.heldDown(t / 150.0, 0.0, 1.0)));
        this.arrangement();
        BoryaWindowState with = state;
        boolean opened = t >= 160.0;
        MatrixStack pose = g;
        pose.push();
        pose.translate(this.x0, this.y0, 0.0f);
        pose.scale(this.k, this.k, 1.0f);
        RenderSystem.enableBlend();
        if (opened) {
            this.texture2(g, FRAME_BOX, -2, -7, 0.0f, 0.0f, 374, 253, 374, 253);
            if (!historyOpen) {
                this.boxN(g, 53, 30, 197, 176);
                this.armor(g);
                this.tool(g, with);
                this.right(g, with);
            }
            this.drawHistory(g);
        } else {
            this.frameBox(g, t);
        }
        pose.pop();
        if (opened) {
            if (!historyOpen) this.borya(g, with, mouseX, mouseY);
            double a = 1.0 - BoryaWindowScreen.smooth(BoryaWindowScreen.heldDown((t - 165.0) / 150.0, 0.0, 1.0));
            if (a > 0.002) {
                pose.push();
                pose.translate(this.x0, this.y0, 400.0f);
                pose.scale(this.k, this.k, 1.0f);
                DrawableHelper.fill(g, 10, 10, 360, 233, (int)Math.round(a * 255.0) << 24 | 0x131313);
                pose.pop();
            }
        }
        this.table(g, t);
        if (t >= END && this.close < 0L) {
            if (!historyOpen) this.hintText(g, mouseX, mouseY);
        }
    }

    /* 1.16.5: bindTexture + DrawableHelper.drawTexture вместо DrawContext.drawTexture(Identifier,...). */
    private void texture2(MatrixStack g, Identifier id, int x, int y, float u, float v, int w, int h, int texW, int texH) {
        this.client.getTextureManager().bindTexture(id);
        DrawableHelper.drawTexture(g, x, y, u, v, w, h, texW, texH);
    }

    /*
     * 1.16.5: drawGuiTexture(спрайт/файл) -> регионы icons.png (сердце/еда) или файл МОЛНИЯ 9x9.
     * СЕРДЦЕ/ЕДА оставлены маркерами как в оригинале; МОЛНИЯ — модовый файл 9x9 -> 18x18.
     */
    private void icon(MatrixStack g, Identifier id, int x, int y, int w, int h) {
        // Спрайт источника — 9x9. Рисуем ровно 9x9 в текстурных координатах и растягиваем
        // матрицей до w x h: иначе drawTexture(w,h,...) захватывает соседние спрайты из
        // icons.png (розовая каша) и тайлит 9x9-молнию.
        g.push();
        g.translate((double)x, (double)y, 0.0);
        g.scale((float)w / 9.0f, (float)h / 9.0f, 1.0f);
        if (id == LIGHTNING) {
            this.client.getTextureManager().bindTexture(LIGHTNING);
            DrawableHelper.drawTexture(g, 0, 0, 0.0f, 0.0f, 9, 9, 9, 9);
        } else if (id == HEART) {
            this.client.getTextureManager().bindTexture(DrawableHelper.GUI_ICONS_TEXTURE);
            DrawableHelper.drawTexture(g, 0, 0, 52.0f, 0.0f, 9, 9, 256, 256);
        } else {
            this.client.getTextureManager().bindTexture(DrawableHelper.GUI_ICONS_TEXTURE);
            DrawableHelper.drawTexture(g, 0, 0, 52.0f, 27.0f, 9, 9, 256, 256);
        }
        g.pop();
    }

    private double moment() {
        long now2 = Util.getMeasuringTimeMs();
        if (this.openShort == Long.MIN_VALUE) {
            this.openShort = now2;
            BoryaWindowScreen.sound(SoundEvents.BLOCK_CHEST_OPEN, 0.25, 1.0);
        }
        double t = Math.min((double)(now2 - this.openShort), END);
        if (this.close >= 0L) {
            return Math.max(0.0, this.closeOffFrom - (double)(now2 - this.close));
        }
        if (!this.soundTable && t >= 125.0) {
            this.soundTable = true;
            BoryaWindowScreen.sound(SoundEvents.ENTITY_ITEM_PICKUP, 0.15, 0.8);
        }
        return t;
    }

    private static void sound(SoundEvent z2, double thunder, double height) {
        MinecraftClient.getInstance().getSoundManager().play((SoundInstance)PositionedSoundInstance.master((SoundEvent)z2, (float)height, (float)thunder));
    }

    static double heldDown(double x, double a, double b) {
        return Math.max(a, Math.min(b, x));
    }

    private static double smooth(double t) {
        return t * t * (3.0 - 2.0 * t);
    }

    private static double withFlight(double t, double c1) {
        double c3 = c1 + 1.0;
        return 1.0 + c3 * Math.pow(t - 1.0, 3.0) + c1 * Math.pow(t - 1.0, 2.0);
    }

    private static double springy(double t, double a, double p) {
        if (t <= 0.0) {
            return 0.0;
        }
        if (t >= 1.0) {
            return 1.0;
        }
        a = Math.max(1.0, a);
        double s = p / (Math.PI * 2) * Math.asin(1.0 / a);
        return a * Math.pow(2.0, -10.0 * t) * Math.sin((t - s) * 2.0 * Math.PI / p) + 1.0;
    }

    private static double move2(double t, double t0, double t1) {
        double p = BoryaWindowScreen.heldDown((t - t0) / Math.max(1.0, t1 - t0), 0.0, 1.0);
        return p >= 1.0 ? 1.0 : BoryaWindowScreen.withFlight(p, 1.4);
    }

    private static int[] size(double t) {
        double ex = BoryaWindowScreen.move2(t, 0.0, 96.0);
        double ey = BoryaWindowScreen.move2(t, 64.0, 160.0);
        return new int[]{(int)Math.round(14.0 + 173.0 * ex), (int)Math.round(14.0 + 110.0 * ey)};
    }

    private void frameBox(MatrixStack g, double t) {
        int[] floor2 = BoryaWindowScreen.size(t);
        int x = 185 - floor2[0];
        int y = 122 - floor2[1];
        int w = 2 * floor2[0];
        int h = 2 * floor2[1];
        if (w > 24 && h > 25) {
            DrawableHelper.fill(g, x + 12, y + 12, x + w - 12, y + h - 13, -15527149);
        }
        this.along(g, x, y, w, 5, 12);
        this.along(g, x, y + h - 13, w, 240, 13);
        this.across(g, x, y, h, 0, 12);
        this.across(g, x + w - 12, y, h, 362, 12);
        this.texture2(g, FRAME_BOX, x, y, 0.0f, 5.0f, 26, 26, 374, 253);
        this.texture2(g, FRAME_BOX, x + w - 26, y, 348.0f, 5.0f, 26, 26, 374, 253);
        this.texture2(g, FRAME_BOX, x, y + h - 26, 0.0f, 227.0f, 26, 26, 374, 253);
        this.texture2(g, FRAME_BOX, x + w - 26, y + h - 26, 348.0f, 227.0f, 26, 26, 374, 253);
    }

    private void along(MatrixStack g, int x, int y, int w, int v, int tt) {
        int n;
        for (int d = x; d < x + w; d += n) {
            int s;
            for (s = d + 2; s < 26; s += 16) {
            }
            while (s >= 348) {
                s -= 16;
            }
            n = Math.min(x + w - d, 348 - s);
            this.texture2(g, FRAME_BOX, d, y, (float)s, (float)v, n, tt, 374, 253);
        }
    }

    private void across(MatrixStack g, int x, int y, int h, int u, int tt) {
        int n;
        for (int d = y; d < y + h; d += n) {
            int s;
            for (s = d + 7; s < 31; s += 16) {
            }
            while (s >= 227) {
                s -= 16;
            }
            n = Math.min(y + h - d, 227 - s);
            this.texture2(g, FRAME_BOX, x, d, (float)u, (float)s, tt, n, 374, 253);
        }
    }

    private void table(MatrixStack g, double t) {
        double m;
        double pt = (t - 125.0) / 210.0;
        if (pt <= 0.0) {
            return;
        }
        double d = m = pt >= 1.0 ? 1.0 : BoryaWindowScreen.springy(pt, 1.25, 0.8);
        if (Math.abs(m - 1.0) < 0.005) {
            m = 1.0;
        }
        if (m <= 0.001) {
            return;
        }
        int top = t >= 160.0 ? -2 : 122 - BoryaWindowScreen.size(t)[1];
        int trY = top - 5;
        MatrixStack pose = g;
        pose.push();
        pose.translate(this.x0, this.y0, 500.0f);
        pose.scale(this.k, this.k, 1.0f);
        RenderSystem.enableBlend();
        if (m == 1.0) {
            this.texture2(g, TABLE, 143, trY, 0.0f, 0.0f, 84, 26, 84, 26);
        } else {
            pose.translate(185.0, (double)trY + 13.0, 0.0);
            pose.scale((float)m, (float)m, 1.0f);
            this.texture2(g, TABLE, -42, -13, 0.0f, 0.0f, 84, 26, 84, 26);
        }
        pose.pop();
    }

    private void background(MatrixStack g, int mouseX, int mouseY, float share2, double af) {
        boolean melt;
        Framebuffer world3 = this.client.getFramebuffer();
        boolean bl = melt = af < 1.0;
        if (melt) {
            if (this.sharp == null || this.sharp.textureWidth != world3.textureWidth || this.sharp.textureHeight != world3.textureHeight) {
                if (this.sharp != null) {
                    this.sharp.delete();
                }
                this.sharp = new Framebuffer(world3.textureWidth, world3.textureHeight, false, MinecraftClient.IS_SYSTEM_MAC);
            }
            GlStateManager.bindFramebuffer(36008, world3.fbo);
            GlStateManager.bindFramebuffer(36009, this.sharp.fbo);
            GlStateManager.blitFramebuffer(0, 0, world3.textureWidth, world3.textureHeight, 0, 0, world3.textureWidth, world3.textureHeight, 16384, 9728);
            this.sharp.beginWrite(false);
            RenderSystem.colorMask(false, false, false, true);
            RenderSystem.clearColor(0.0f, 0.0f, 0.0f, 1.0f);
            RenderSystem.clear(16384, MinecraftClient.IS_SYSTEM_MAC);
            RenderSystem.colorMask(true, true, true, true);
            world3.beginWrite(false);
        } else if (this.sharp != null) {
            this.sharp.delete();
            this.sharp = null;
        }
        this.renderBackground(g);
        if (melt) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableTexture();
            RenderSystem.bindTexture(this.sharp.getColorAttachment());
            RenderSystem.color4f(1.0f, 1.0f, 1.0f, 1.0f);
            Matrix4f m = g.peek().getModel();
            float a = (float)(1.0 - af);
            BufferBuilder bb = Tessellator.getInstance().getBuffer();
            bb.begin(GL11.GL_QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
            bb.vertex(m, 0.0f, 0.0f, 0.0f).texture(0.0f, 1.0f).color(1.0f, 1.0f, 1.0f, a);
            bb.vertex(m, 0.0f, (float)this.height, 0.0f).texture(0.0f, 0.0f).color(1.0f, 1.0f, 1.0f, a);
            bb.vertex(m, (float)this.width, (float)this.height, 0.0f).texture(1.0f, 0.0f).color(1.0f, 1.0f, 1.0f, a);
            bb.vertex(m, (float)this.width, 0.0f, 0.0f).texture(1.0f, 1.0f).color(1.0f, 1.0f, 1.0f, a);
            bb.end();
            BufferRenderer.draw(bb);
        }
    }

    @Override
    public void tick() {
        BeingsInWindow.tick();
        BoryaWindowFigure f = waitDoll.poll();
        if (f != null && doll != null && doll.getEntityWorld() == this.client.world) {
            doll.accepted2(f);
        }
        if (this.close >= 0L && this.moment() <= 0.0 && this.client.player != null) {
            this.client.player.closeHandledScreen();
        }
    }

    private void far(MatrixStack g, BoryaWindowState with, int x, int y) {
        if (this.client.player == null) {
            return;
        }
        double dx = (double)with.x() + 0.5 - this.client.player.getX();
        double dy = (double)with.y() - this.client.player.getY();
        double dz = (double)with.z() + 0.5 - this.client.player.getZ();
        String word = BoryaWindowScreen.far2(Math.sqrt(dx * dx + dy * dy + dz * dz));
        int fits = 348 - x;
        int width = this.textRenderer.getWidth(word);
        if (width <= fits) {
            this.textRenderer.drawWithShadow(g, word, x, y, -1);
            return;
        }
        float smaller = (float)fits / (float)width;
        g.push();
        g.translate(x, y + (1.0f - smaller) * 9.0f / 2.0f, 0.0f);
        g.scale(smaller, smaller, 1.0f);
        this.textRenderer.drawWithShadow(g, word, 0, 0, -1);
        g.pop();
    }

    private boolean inEdge() {
        return this.client.world != null && OtherWorld.World.which2((World)this.client.world) == OtherWorld.World.EDGE;
    }

    private boolean inOtherWorld() {
        return this.client.world != null && !OtherWorld.top((World)this.client.world);
    }

    private void noise(MatrixStack g, int x1, int y1, int x2, int y2) {
        DrawableHelper.fill(g, x1, y1, x2, y2, -15198184);
        int step2 = Math.max(2, Math.round(this.k));
        java.util.Random lot = new java.util.Random(Util.getMeasuringTimeMs() / 50L);
        for (int y = y1; y < y2; y += step2) {
            for (int x = x1; x < x2; x += step2) {
                int v = 40 + lot.nextInt(200);
                DrawableHelper.fill(g, x, y, Math.min(x + step2, x2), Math.min(y + step2, y2), 0xFF000000 | v << 16 | v << 8 | v);
            }
        }
    }

    static String far2(double block) {
        long n = Math.round(block);
        if (block < 1.0) {
            return Language.tr("рядом с тобой");
        }

        if (!Language.isRussian()) {
            // Свой формат расстояния у языка из ui_<код>.json; у английского и без перевода — английский с «block/blocks».
            String format = Language.english2() ? null : Language.lookup(Language.lang(), "в %d блоках от тебя");
            if (format != null) {
                return String.format(Locale.ROOT, format, n);
            }
            return n + (n == 1L ? " block" : " blocks") + " away";
        }

        boolean one = n % 10L == 1L && n % 100L != 11L;
        return "в " + n + (one ? " блоке" : " блоках") + " от тебя";
    }

    private void boxN(MatrixStack g, int x1, int y1, int x2, int y2) {
        DrawableHelper.fill(g, x1, y1, x2, y2, -10855846);
        DrawableHelper.fill(g, x1, y1, x2 - 1, y2 - 1, -16053493);
        DrawableHelper.fill(g, x1 + 1, y1 + 1, x2 - 1, y2 - 1, -1072557550);
    }

    private void cellN(MatrixStack g, int x, int y, int ya) {
        DrawableHelper.fill(g, x, y, x + ya, y + ya, -9539986);
        DrawableHelper.fill(g, x, y, x + ya - 1, y + ya - 1, -15066598);
        DrawableHelper.fill(g, x + 1, y + 1, x + ya - 1, y + ya - 1, -13750738);
    }

    private void thing2(MatrixStack g, ItemStack what, int x, int y, float scale) {
        if (what.isEmpty()) {
            return;
        }
        // 1.16.5 ItemRenderer.renderInGui НЕ читает MatrixStack — он рисует в RenderSystem
        // model-view. Поэтому переносим текущую позу панели в RenderSystem, иначе предметы
        // улетают в (0,0) экрана (голова-Боря/инструменты в левом верхнем углу).
        RenderSystem.pushMatrix();
        RenderSystem.multMatrix(g.peek().getModel());
        RenderSystem.translatef((float)x, (float)y, 0.0f);
        RenderSystem.scalef(scale, scale, 1.0f);
        this.itemRenderer.renderInGui(what, 0, 0);
        this.itemRenderer.renderGuiItemOverlay(this.textRenderer, what, 0, 0);
        RenderSystem.popMatrix();
    }

    private void armor(MatrixStack g) {
        for (int i = 0; i < 4; ++i) {
            int x = 17;
            int y = 30 + i * 38;
            ItemStack what = this.menu.getSlot(8 + i).getStack();
            this.cellN(g, x, y, 32);
            if (what.isEmpty()) {
                RenderSystem.enableBlend();
                // 1.16.5: bind the slot silhouette directly instead of an atlas sprite lookup.
                this.texture2(g, STRENGTH[i], x + 8, y + 8, 0.0f, 0.0f, 16, 16, 16, 16);
                continue;
            }
            this.thing2(g, what, x + 4, y + 4, 1.5f);
        }
    }

    private static int toolX(int i) {
        return i < 7 ? 17 + i * 22 : 175;
    }

    private void tool(MatrixStack g, BoryaWindowState with) {
        for (int i = 0; i < BoryaSack.IN_WINDOW.length; ++i) {
            ItemStack inHand;
            int x = BoryaWindowScreen.toolX(i);
            int y = 184;
            ItemStack what = this.menu.getSlot(i).getStack();
            this.cellN(g, x, y, 22);
            if (!what.isEmpty()) {
                this.thing2(g, what, x + 3, y + 3, 1.0f);
                continue;
            }
            ItemStack itemStack = inHand = with == null ? ItemStack.EMPTY : BoryaWindowScreen.inHandFor(with, BoryaSack.IN_WINDOW[i]);
            if (!inHand.isEmpty()) {
                this.border(g, x + 1, y + 1, 20, 20, -1522361);
                this.thing2(g, inHand, x + 3, y + 3, 1.0f);
                continue;
            }
            Identifier outline = pathOutline(BoryaSack.outline(BoryaSack.IN_WINDOW[i]));
            if (outline == null) continue;
            RenderSystem.enableBlend();
            this.texture2(g, outline, x + 3, y + 3, 0.0f, 0.0f, 16, 16, 16, 16);
        }
    }

    /*
     * Slot outlines are stored as short sprite ids. 1.16.5 bindTexture needs a full
     * path, and the bow/arrows/blocks outlines ship with the mod, not with vanilla.
     */
    private static Identifier pathOutline(Identifier sp) {
        String p = sp.getPath();
        String name = p.substring(p.lastIndexOf('/') + 1);
        // Tool outlines are 1.21 vanilla sprites; they were copied into the mod's own
        // textures so 1.16.5 has them too. Armor outlines exist in 1.16.5 vanilla.
        if (name.startsWith("empty_armor_slot_")) {
            return new Identifier("minecraft", "textures/" + p + ".png");
        }
        return new Identifier("mcfriend", "textures/" + p + ".png");
    }

    /* DrawContext.drawBorder (1.21) -> 4 полоски fill (1.16.5). */
    private void border(MatrixStack g, int x, int y, int w, int h, int color2) {
        DrawableHelper.fill(g, x, y, x + w, y + 1, color2);
        DrawableHelper.fill(g, x, y + h - 1, x + w, y + h, color2);
        DrawableHelper.fill(g, x, y + 1, x + 1, y + h - 1, color2);
        DrawableHelper.fill(g, x + w - 1, y + 1, x + w, y + h - 1, color2);
    }

    private static ItemStack inHandFor(BoryaWindowState with, int cellN) {
        for (ItemStack what : new ItemStack[]{with.inHand(), with.inLeftSide()}) {
            int own2 = BoryaSack.own2(what);
            if (own2 != cellN || own2 == 35) continue;
            return what;
        }
        return ItemStack.EMPTY;
    }

    private void right(MatrixStack g, BoryaWindowState with) {
        int x = 208;
        this.boxN(g, 203, 30, 353, 58);
        String where = Language.tr("Где он:");
        String what = Language.tr("Что делает:");
        String need = Language.tr("Ему нужно:");
        this.textRenderer.drawWithShadow(g, where, x, 35, -4934476);
        this.boxN(g, 203, 62, 353, 104);
        this.textRenderer.drawWithShadow(g, what, x, 67, -4934476);
        this.boxN(g, 203, 108, 353, 170);
        this.boxN(g, 203, 174, 353, 206);
        this.textRenderer.drawWithShadow(g, need, x, 179, -4934476);
        if (with == null) {
            return;
        }
        if (this.inEdge()) {
            this.textRenderer.drawWithShadow(g, "X: ?   Y: ?   Z: ?", x, 47, -1);
        } else {
            this.textRenderer.drawWithShadow(g, "X: " + with.x() + "   Y: " + with.y() + "   Z: " + with.z(), x, 47, -1);
        }
        if (!this.inOtherWorld()) {
            this.far(g, with, x + this.textRenderer.getWidth(where + " "), 35);
        }
        int ty = 80;
        int trX = x + 20;
        this.iconDoes(g, with, x, ty);
        List<OrderedText> lines2 = this.textRenderer.wrapLines((StringVisitable)new LiteralText((String)Language.tr(with.task2())), 348 - trX);
        if (lines2.size() == 1) {
            this.textRenderer.drawWithShadow(g, (OrderedText)lines2.get(0), trX, ty + 4, -1);
        } else {
            for (int i = 0; i < Math.min(2, lines2.size()); ++i) {
                this.textRenderer.drawWithShadow(g, (OrderedText)lines2.get(i), trX, ty + i * 10, -1);
            }
        }
        this.stripe(g, HEART, 112, BoryaWindowScreen.share2(with.health(), with.healthFrom()), -2086872, -38310, -7466992);
        this.stripe(g, FOOD, 131, BoryaWindowScreen.share2(with.satiety(), with.satietyFrom()), -1010146, -15254, -6663672);
        this.stripe(g, LIGHTNING, 150, BoryaWindowScreen.share2(with.strength(), with.strengthFrom()), -13719312, -7415553, -15442278);
        if (with.block2() >= 0.0f) {
            int ny = 188;
            this.thing2(g, new ItemStack((ItemConvertible)Items.DIRT), x, ny, 1.0f);
            this.textRenderer.drawWithShadow(g, Language.tr("Блоки"), x + 20, ny + 4, -1);
            int full = with.block2() <= 0.0f ? 0 : Math.max(1, Math.round(with.block2() * 10.0f));
            int px = x + 22 + this.textRenderer.getWidth(Language.tr("Блоки")) + 6;
            int py = ny + 3;
            int parts2 = Math.max(4, Math.min(12, (348 - px) / 10));
            for (int i = 0; i < 10; ++i) {
                int x1 = px + i * parts2;
                int x2 = x1 + parts2 - 1;
                DrawableHelper.fill(g, x1, py, x2, py + 10, -16119286);
                if (i < full) {
                    DrawableHelper.fill(g, x1 + 1, py + 1, x2 - 1, py + 9, -7644629);
                    DrawableHelper.fill(g, x1 + 1, py + 1, x2 - 1, py + 3, -4617643);
                    DrawableHelper.fill(g, x1 + 1, py + 7, x2 - 1, py + 9, -10864616);
                    continue;
                }
                DrawableHelper.fill(g, x1 + 1, py + 1, x2 - 1, py + 9, -14277082);
            }
        }
        if (with.thing() != 0) {
            boolean fine = with.block2() >= 0.0f;
            float scale = fine ? 0.75f : 1.0f;
            int step2 = fine ? 13 : 18;
            int vx = fine ? x + this.textRenderer.getWidth(need) + 6 : x;
            int vy = fine ? 176 : 188;
            for (WoodenThings.Thing thing2 : WoodenThings.Thing.values()) {
                for (WoodenThings.Tier st : WoodenThings.Tier.values()) {
                    WoodenThings.Order z2 = new WoodenThings.Order(thing2, st);
                    if ((with.thing() & z2.bit()) == 0 || vx + step2 > 351) continue;
                    this.thing2(g, new ItemStack((ItemConvertible)z2.object()), vx, vy, scale);
                    vx += step2;
                }
            }
            for (IronThings.ArmorPiece d3 : IronThings.ArmorPiece.values()) {
                if ((with.thing() & d3.bit()) == 0 || vx + step2 > 351) continue;
                this.thing2(g, new ItemStack((ItemConvertible)d3.object()), vx, vy, scale);
                vx += step2;
            }
        }
    }

    private void iconDoes(MatrixStack g, BoryaWindowState with, int x, int y) {
        if (with.iconSpecial() == 1 || with.iconSpecial() == 2) {
            RenderSystem.enableBlend();
            this.icon(g, with.iconSpecial() == 1 ? HEART : LIGHTNING, x - 1, y - 1, 18, 18);
        } else {
            this.thing2(g, with.icon(), x, y, 1.0f);
        }
    }

    private static float share2(float howMany, float from) {
        return from <= 0.0f ? 0.0f : Math.max(0.0f, Math.min(1.0f, howMany / from));
    }

    private void stripe(MatrixStack g, Identifier icon, int y, float share2, int color2, int lightN, int shadow) {
        int x = 208;
        RenderSystem.enableBlend();
        this.icon(g, icon, x, y, 18, 18);
        int full = share2 <= 0.0f ? 0 : Math.max(1, Math.round(share2 * 10.0f));
        int px = x + 24;
        int py = y + 4;
        for (int i = 0; i < 10; ++i) {
            int x1 = px + i * 12;
            int x2 = x1 + 12 - 1;
            DrawableHelper.fill(g, x1, py, x2, py + 10, -16119286);
            if (i < full) {
                DrawableHelper.fill(g, x1 + 1, py + 1, x2 - 1, py + 9, color2);
                DrawableHelper.fill(g, x1 + 1, py + 1, x2 - 1, py + 3, lightN);
                DrawableHelper.fill(g, x1 + 1, py + 7, x2 - 1, py + 9, shadow);
                continue;
            }
            DrawableHelper.fill(g, x1 + 1, py + 1, x2 - 1, py + 9, -14277082);
        }
    }

    private void borya(MatrixStack g, BoryaWindowState with, int mouseX, int mouseY) {
        BoryaDoll copies = doll;
        int whose = with != null ? with.borya() : (copies != null ? dollWhose : -1);
        Entity found = whose < 0 || this.client.world == null ? null : this.client.world.getEntityById(whose);
        BoryaDoll whomGen = found instanceof BoryaDoll ? (BoryaDoll)found : copies;
        if (this.inEdge()) {
            this.noise(g, Math.round(this.x0 + 54.0f * this.k), Math.round(this.y0 + 31.0f * this.k), Math.round(this.x0 + 196.0f * this.k), Math.round(this.y0 + 175.0f * this.k));
            return;
        }
        if (whomGen == null) {
            return;
        }
        if (BoryaCamera.may()) {
            double gs = this.client.getWindow().getScaleFactor();
            BoryaCamera.drawPic(g, (LivingEntity)whomGen, (int)Math.round((double)(this.x0 + 54.0f * this.k) * gs), (int)Math.round((double)(this.y0 + 31.0f * this.k) * gs), (int)Math.round((double)(this.x0 + 196.0f * this.k) * gs), (int)Math.round((double)(this.y0 + 175.0f * this.k) * gs), this.client.getTickDelta());
            return;
        }
        int x1 = Math.round(this.x0 + 55.0f * this.k);
        int y1 = Math.round(this.y0 + 32.0f * this.k);
        int x2 = Math.round(this.x0 + 195.0f * this.k);
        int y2 = Math.round(this.y0 + 174.0f * this.k);
        int scale = Math.round((float)(y2 - y1) * 0.42f);
        int cx = (x1 + x2) / 2;
        // 1.16.5 drawEntity() places the model's FEET at (x, y); to centre the model in the
        // panel rect, drop the feet by half the model height below the rect centre.
        int cy = (y1 + y2) / 2 + Math.round((float)scale * 0.85f);
        InventoryScreen.drawEntity(cx, cy, scale, (float)(cx - mouseX), (float)(cy - mouseY), (LivingEntity)whomGen);
    }

    private void hintText(MatrixStack g, int mouseX, int mouseY) {
        int x;
        int i;
        float mx = ((float)mouseX - this.x0) / this.k;
        float my = ((float)mouseY - this.y0) / this.k;
        ItemStack above = ItemStack.EMPTY;
        for (i = 0; i < 4; ++i) {
            x = 17;
            int y = 30 + i * 38;
            if (!(mx >= (float)x) || !(mx < (float)(x + 32)) || !(my >= (float)y) || !(my < (float)(y + 32))) continue;
            above = this.menu.getSlot(8 + i).getStack();
        }
        for (i = 0; i < BoryaSack.IN_WINDOW.length; ++i) {
            x = BoryaWindowScreen.toolX(i);
            if (!(mx >= (float)x) || !(mx < (float)(x + 22)) || !(my >= 184.0f) || !(my < 206.0f)) continue;
            above = this.menu.getSlot(i).getStack();
            BoryaWindowState with = state;
            if (!above.isEmpty() || with == null) continue;
            above = BoryaWindowScreen.inHandFor(with, BoryaSack.IN_WINDOW[i]);
        }
        if (!above.isEmpty()) {
            this.renderTooltip(g, above, mouseX, mouseY);
        }
    }

    private boolean inCamera(double mouseX, double mouseY) {
        double mx = (mouseX - (double)this.x0) / (double)this.k;
        double my = (mouseY - (double)this.y0) / (double)this.k;
        return mx >= 54.0 && mx < 196.0 && my >= 31.0 && my < 175.0;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        double tabX = (mouseX - x0) / k;
        double tabY = (mouseY - y0) / k;
        if (button == 0 && tabX >= 16 && tabX < 354 && tabY >= 212 && tabY < 230) {
            historyOpen = !historyOpen;
            historyOffset = 0;
            return true;
        }
        if (historyOpen) return true;

        if (this.close >= 0L) {
            return true;
        }
        if (button == 0 && BoryaCamera.may() && this.inCamera(mouseX, mouseY)) {
            this.pulls = true;
            BoryaCamera.take2();
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (this.pulls) {
            BoryaCamera.pulls2(deltaX / (double)(144.0f * this.k), deltaY / (double)(146.0f * this.k));
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && this.pulls) {
            this.pulls = false;
            BoryaCamera.release2();
            return true;
        }
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.close >= 0L) {
            return true;
        }
        if (BoryaWindowClient.key != null && BoryaWindowClient.key.matchesKey(keyCode, scanCode)) {
            if (!BoryaWindowClient.heldDownWas) {
                this.onClose();
            }
            return true;
        }
        if (this.client.options.keyInventory.matchesKey(keyCode, scanCode)) {
            this.onClose();
            return true;
        }
        /* Хвост Screen.keyPressed (1.16.5): ESC; детей-виджетов у экрана нет, Tab-навигация пуста. */
        if (keyCode == 256 && this.shouldCloseOnEsc()) {
            this.onClose();
            return true;
        }
        return false;
    }

    @Override
    public void onClose() {
        if (this.close >= 0L) {
            return;
        }
        if (this.openShort == Long.MIN_VALUE) {
            this.client.player.closeHandledScreen();
            return;
        }
        this.close = Util.getMeasuringTimeMs();
        this.closeOffFrom = Math.min((double)(this.close - this.openShort), END);
        this.pulls = false;
        BoryaCamera.release2();
        BoryaWindowScreen.sound(SoundEvents.BLOCK_CHEST_CLOSE, 0.25, 1.0);
    }

    @Override
    public void removed() {
        if (this.client.player != null) {
            this.menu.close((PlayerEntity)this.client.player);
        }
        doll = null;
        WorldCopy.HE.clearAway();
        BeingsInWindow.clearAway();
        BoryaCamera.closes2();
        if (this.sharp != null) {
            this.sharp.delete();
            this.sharp = null;
        }
    }

    static {
        waitDoll = new ArrayDeque();
        // 1.16.5 bindTexture takes the full texture path; the short sprite form
        // ("gui/okno/x") only resolves on 1.21.2+, and here it yields the missing texture.
        FRAME_BOX = McFriend.id("textures/gui/okno/borya_window_frame.png");
        TABLE = McFriend.id("textures/gui/okno/borya_window_plaque.png");
        END = Math.max(335.0, 315.0);
        HEART = new Identifier("hud/heart/full");
        FOOD = new Identifier("hud/food_full");
        LIGHTNING = McFriend.id("textures/gui/sprites/okno/energy.png");
        // Vanilla stores these as short sprite ids; 1.16.5 bindTexture needs the full path.
        STRENGTH = new Identifier[]{
                new Identifier("textures/item/empty_armor_slot_helmet.png"),
                new Identifier("textures/item/empty_armor_slot_chestplate.png"),
                new Identifier("textures/item/empty_armor_slot_leggings.png"),
                new Identifier("textures/item/empty_armor_slot_boots.png")};
    }
}
