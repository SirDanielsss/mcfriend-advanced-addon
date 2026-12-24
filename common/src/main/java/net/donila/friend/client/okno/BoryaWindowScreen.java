package net.donila.friend.client.okno;

import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.CompoundTag;
import net.donila.friend.talk.Language;
import net.donila.friend.platform.ClientOnly;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaSack;
import net.donila.friend.okno.BoryaDoll;
import net.donila.friend.okno.BoryaWindow;
import net.donila.friend.okno.BoryaWindowState;
import net.donila.friend.okno.BoryaWindowFigure;
import net.donila.friend.task.WoodenThings;
import net.donila.friend.task.OtherWorld;
import net.donila.friend.task.IronThings;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Matrix4f;

@ClientOnly
public final class BoryaWindowScreen extends Screen implements MenuAccess<BoryaWindow> {
    static volatile BoryaWindowState state;
    private static BoryaDoll doll;
    private static int dollWhose;
    private static final ArrayDeque<BoryaWindowFigure> waitDoll = new ArrayDeque<>();
    static final int DOLL_STOCK = 3;
    private static final int WIDTH = 370;
    private static final int HEIGHT = 244;
    private static final int MAP_SH = 374;
    private static final int MAP_IN = 253;
    private static final ResourceLocation FRAME_BOX = McFriend.id("textures/gui/okno/borya_window_frame.png");
    private static final ResourceLocation TABLE = McFriend.id("textures/gui/okno/borya_window_plaque.png");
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
    private static final double END = Math.max(335.0, 315.0);
    private static final int DARKER = -15527149;
    private static final long BEGAN = Long.MIN_VALUE;
    private long openShort = Long.MIN_VALUE;
    private long close = -1L;
    private double closeOffFrom;
    private boolean soundTable;
    private TextureTarget sharp;
    private static final ResourceLocation HEART = ResourceLocation.withDefaultNamespace("hud/heart/full");
    private static final ResourceLocation FOOD = ResourceLocation.withDefaultNamespace("hud/food_full");
    private static final ResourceLocation LIGHTNING = McFriend.id("okno/energy");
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
    private static final ResourceLocation[] STRENGTH = new ResourceLocation[]{
        InventoryMenu.EMPTY_ARMOR_SLOT_HELMET,
        InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE,
        InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS,
        InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS
    };
    private final BoryaWindow menu;
    ListTag history = new ListTag();
    private boolean historyOpen;
    private boolean inventoryOpen;
    private int historyOffset;
    private int historyRows;
    private float k = 1.0F;
    private float x0;
    private float y0;
    private boolean pulls;
    private int previousLiveTick = -1;
    private int liveFrozen;
    /** Сколько тиков окна подряд живой Боря тикал сам. */
    private int liveSteady;
    /**
     * Окно рисует снимок с сервера вместо живого Бори. Переключение с гистерезисом: моды вроде Entity Culling
     * тикают сущность вне поля зрения лишь изредка, и без него окно мигало бы между живым Борей и снимком,
     * а голова прыгала бы между их поворотами.
     */
    private boolean onDoll;
    /** Столько тиков подряд живой Боря должен тикать, чтобы окно вернулось к нему со снимка. */
    private static final int LIVE_STEADY_TICKS = 20;

    static void figure(BoryaWindowFigure f) {
        Minecraft game = Minecraft.getInstance();
        if (game.level != null && game.screen instanceof BoryaWindowScreen) {
            if (doll == null || doll.level() != game.level || dollWhose != f.borya()) {
                doll = new BoryaDoll(game.level);
                dollWhose = f.borya();
            }

            waitDoll.add(f);

            while (waitDoll.size() > 3) {
                waitDoll.poll();
            }
        }
    }

    static void forgetsDoll() {
        waitDoll.clear();
        doll = null;
        dollWhose = -1;
    }

    public BoryaWindowScreen(BoryaWindow menu, Inventory your, Component title) {
        super(title);
        this.menu = menu;
        WorldCopy.HE.clearAway();
        BeingsInWindow.clearAway();
    }

    public BoryaWindow getMenu() {
        return this.menu;
    }

    public boolean isPauseScreen() {
        return false;
    }

    private void tabs(GuiGraphics g) {
        g.fill(16, 212, 354, 230, 0xff303030);
        g.fill(184, 213, 186, 229, 0xff555555);
        String left = this.historyOpen ? Language.tr("‹ назад") : Language.tr("История реплик");
        String right = this.inventoryOpen ? Language.tr("‹ назад") : Language.tr("Инвентарь");
        g.drawCenteredString(this.font, left, 100, 217, this.historyOpen ? 0xFFFFE08A : -1);
        g.drawCenteredString(this.font, right, 270, 217, this.inventoryOpen ? 0xFFFFE08A : -1);
    }

    private void drawHistory(GuiGraphics g) {
        if (!this.historyOpen) return;

        g.fill(14, 28, 356, 208, 0xff171717);
        int row = 0;
        for (int i = 0; i < history.size(); i++) {
            CompoundTag entry = history.getCompound(i);
            CompoundTag translations = entry.getCompound("tr");
            String text = translations.getString(Language.lang());
            if (text.isEmpty()) text = translations.getString("en");
            if (text.isEmpty() || "ru".equals(Language.lang())) text = entry.getString("text");
            long seconds = Math.max(0L, (this.minecraft.level.getGameTime() - entry.getLong("tick")) / 20L);
            String elapsed = String.format(java.util.Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
            String prefix = Language.tr("%s назад").replace("%s", elapsed) + " · ";
            if (entry.getBoolean("addressed")) prefix += Language.tr("говорит тебе") + " · ";
            for (net.minecraft.util.FormattedCharSequence line : this.font.split(Component.literal(prefix + text), 326)) {
                if (row >= historyOffset && row < historyOffset + 15) {
                    g.drawString(this.font, line, 21, 34 + (row - historyOffset) * 11, -1, true);
                }
                row++;
            }
            row++;
        }
        historyRows = row;
        if (history.isEmpty()) {
            g.drawString(this.font, Language.tr("Боря пока ничего не сказал"), 21, 34, -1, true);
        }
    }

    private void drawInventory(GuiGraphics g, BoryaWindowState with) {
        if (!this.inventoryOpen) return;
        g.fill(14, 28, 356, 208, 0xff171717);
        boolean any = false;

        for (int i = 0; i < 4; i++) {
            int x = 20 + i * 27;
            ItemStack what = this.menu.getSlot(8 + i).getItem();
            any |= !what.isEmpty();
            this.inventoryCell(g, what, x, 36, 24);
        }
        for (int i = 0; i < BoryaSack.IN_WINDOW.length; i++) {
            int x = 20 + (4 + i) * 27;
            ItemStack what = this.menu.getSlot(i).getItem();
            if (what.isEmpty() && with != null) {
                what = inHandFor(with, BoryaSack.IN_WINDOW[i]);
            }
            any |= !what.isEmpty();
            this.inventoryCell(g, what, x, 36, 24);
        }

        for (int i = 0; i < BoryaSack.USUALLY2; i++) {
            int x = 54 + (i % 9) * 29;
            int y = 72 + (i / 9) * 29;
            ItemStack what = this.menu.getSlot(BoryaWindow.BAG + i).getItem();
            any |= !what.isEmpty();
            this.inventoryCell(g, what, x, y, 26);
        }
        for (int i = 0; i < BoryaSack.BLOCK.length; i++) {
            int x = 54 + i * 29;
            ItemStack what = this.menu.getSlot(BoryaWindow.BAG + 27 + i).getItem();
            any |= !what.isEmpty();
            this.inventoryCell(g, what, x, 159, 26);
        }
        for (int i = 0; i < BoryaSack.STOCK.length; i++) {
            int x = 54 + (2 + i) * 29;
            ItemStack what = this.menu.getSlot(BoryaWindow.BAG + 29 + i).getItem();
            any |= !what.isEmpty();
            this.inventoryCell(g, what, x, 159, 26);
        }

        if (!any) {
            g.drawCenteredString(this.font, Language.tr("Сумка пуста"), 185, 112, -1);
        }
    }

    private void inventoryCell(GuiGraphics g, ItemStack what, int x, int y, int size) {
        this.cellN(g, x, y, size);
        if (what != null && !what.isEmpty()) {
            this.thing2(g, what, x + (size - 16) / 2, y + (size - 16) / 2, 1.0F);
        }
    }

    private int inventorySlotAt(double mx, double my) {
        for (int col = 0; col < 12; col++) {
            double x = 20 + col * 27;
            if (mx >= x && mx < x + 24 && my >= 36 && my < 60) {
                return col < 4 ? 8 + col : col - 4;
            }
        }
        for (int i = 0; i < 27; i++) {
            double x = 54 + (i % 9) * 29;
            double y = 72 + (i / 9) * 29;
            if (mx >= x && mx < x + 26 && my >= y && my < y + 26) {
                return BoryaWindow.BAG + i;
            }
        }
        for (int i = 0; i < 9; i++) {
            double x = 54 + i * 29;
            if (mx >= x && mx < x + 26 && my >= 159 && my < 185) {
                return i < 2 ? BoryaWindow.BAG + 27 + i : BoryaWindow.BAG + 29 + (i - 2);
            }
        }
        return -1;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double amount) {
        if (this.inventoryOpen) return true;
        if (!historyOpen) return super.mouseScrolled(mouseX, mouseY, horizontal, amount);
        historyOffset = Math.max(0, Math.min(Math.max(0, historyRows - 15), historyOffset - (int)Math.signum(amount) * 3));
        return true;
    }

    private void arrangement() {
        Window window = this.minecraft.getWindow();
        int p = (int)Math.max(1.0, Math.floor(Math.min(0.6 * window.getWidth() / 370.0, 0.75 * window.getHeight() / 244.0)));
        double gs = window.getGuiScale();
        this.k = (float)(p / gs);
        this.x0 = (float)(Math.floor((window.getWidth() - 370 * p) / 2.0) / gs);
        this.y0 = (float)(Math.floor((window.getHeight() - 244 * p) / 2.0 + 3 * p) / gs);
    }

    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        double t = this.moment();
        if (this.close < 0L || !(t <= 0.0)) {
            this.background(context, mouseX, mouseY, delta, smooth(heldDown(t / 150.0, 0.0, 1.0)));
            this.arrangement();
            BoryaWindowState with = state;
            boolean opened = t >= 160.0;
            PoseStack pose = context.pose();
            pose.pushPose();
            pose.translate(this.x0, this.y0, 0.0F);
            pose.scale(this.k, this.k, 1.0F);
            RenderSystem.enableBlend();
            if (opened) {
                context.blit(FRAME_BOX, -2, -7, 0.0F, 0.0F, 374, 253, 374, 253);
                if (!historyOpen && !inventoryOpen) {
                    this.boxN(context, 53, 30, 197, 176);
                    this.armor(context);
                    this.tool(context, with);
                    this.right(context, with);
                }
                if (historyOpen) {
                    this.drawHistory(context);
                } else if (inventoryOpen) {
                    this.drawInventory(context, with);
                }
                this.tabs(context);
            } else {
                this.frameBox(context, t);
            }

            pose.popPose();
            if (opened) {
                if (!historyOpen && !inventoryOpen) this.borya(context, with, mouseX, mouseY);
                double a = 1.0 - smooth(heldDown((t - 165.0) / 150.0, 0.0, 1.0));
                if (a > 0.002) {
                    pose.pushPose();
                    pose.translate(this.x0, this.y0, 400.0F);
                    pose.scale(this.k, this.k, 1.0F);
                    context.fill(10, 10, 360, 233, (int)Math.round(a * 255.0) << 24 | 1250067);
                    pose.popPose();
                }
            }

            this.table(context, t);
            if (t >= END && this.close < 0L) {
                if (!historyOpen) this.hintText(context, mouseX, mouseY);
            }
        }
    }

    private double moment() {
        long now2 = Util.getMillis();
        if (this.openShort == Long.MIN_VALUE) {
            this.openShort = now2;
            sound(SoundEvents.VAULT_OPEN_SHUTTER, 0.25, 1.0);
        }

        double t = Math.min(now2 - this.openShort, END);
        if (this.close >= 0L) {
            return Math.max(0.0, this.closeOffFrom - (now2 - this.close));
        }

        if (!this.soundTable && t >= 125.0) {
            this.soundTable = true;
            sound(SoundEvents.ITEM_PICKUP, 0.15, 0.8);
        }

        return t;
    }

    private static void sound(SoundEvent z2, double thunder, double height) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(z2, (float)height, (float)thunder));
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
        double p = heldDown((t - t0) / Math.max(1.0, t1 - t0), 0.0, 1.0);
        return p >= 1.0 ? 1.0 : withFlight(p, 1.4);
    }

    private static int[] size(double t) {
        double ex = move2(t, 0.0, 96.0);
        double ey = move2(t, 64.0, 160.0);
        return new int[]{(int)Math.round(14.0 + 173.0 * ex), (int)Math.round(14.0 + 110.0 * ey)};
    }

    private void frameBox(GuiGraphics g, double t) {
        int[] floor2 = size(t);
        int x = 185 - floor2[0];
        int y = 122 - floor2[1];
        int w = 2 * floor2[0];
        int h = 2 * floor2[1];
        if (w > 24 && h > 25) {
            g.fill(x + 12, y + 12, x + w - 12, y + h - 13, -15527149);
        }

        this.along(g, x, y, w, 5, 12);
        this.along(g, x, y + h - 13, w, 240, 13);
        this.across(g, x, y, h, 0, 12);
        this.across(g, x + w - 12, y, h, 362, 12);
        g.blit(FRAME_BOX, x, y, 0.0F, 5.0F, 26, 26, 374, 253);
        g.blit(FRAME_BOX, x + w - 26, y, 348.0F, 5.0F, 26, 26, 374, 253);
        g.blit(FRAME_BOX, x, y + h - 26, 0.0F, 227.0F, 26, 26, 374, 253);
        g.blit(FRAME_BOX, x + w - 26, y + h - 26, 348.0F, 227.0F, 26, 26, 374, 253);
    }

    private void along(GuiGraphics g, int x, int y, int w, int v, int tt) {
        int d = x;

        while (d < x + w) {
            int s = d + 2;

            while (s < 26) {
                s += 16;
            }

            while (s >= 348) {
                s -= 16;
            }

            int n = Math.min(x + w - d, 348 - s);
            g.blit(FRAME_BOX, d, y, s, v, n, tt, 374, 253);
            d += n;
        }
    }

    private void across(GuiGraphics g, int x, int y, int h, int u, int tt) {
        int d = y;

        while (d < y + h) {
            int s = d + 7;

            while (s < 31) {
                s += 16;
            }

            while (s >= 227) {
                s -= 16;
            }

            int n = Math.min(y + h - d, 227 - s);
            g.blit(FRAME_BOX, x, d, u, s, tt, n, 374, 253);
            d += n;
        }
    }

    private void table(GuiGraphics g, double t) {
        double pt = (t - 125.0) / 210.0;
        if (!(pt <= 0.0)) {
            double m = pt >= 1.0 ? 1.0 : springy(pt, 1.25, 0.8);
            if (Math.abs(m - 1.0) < 0.005) {
                m = 1.0;
            }

            if (!(m <= 0.001)) {
                int top = t >= 160.0 ? -2 : 122 - size(t)[1];
                int trY = top - 5;
                PoseStack pose = g.pose();
                pose.pushPose();
                pose.translate(this.x0, this.y0, 500.0F);
                pose.scale(this.k, this.k, 1.0F);
                RenderSystem.enableBlend();
                pose.translate(185.0, trY + 13.0, 0.0);
                pose.scale((float)m, (float)m, 1.0F);
                if (Language.isRussian()) {
                    g.blit(TABLE, -42, -13, 0.0F, 0.0F, 84, 26, 84, 26);
                } else {
                    // Repeat the unlettered panel between the original end caps.
                    g.blit(TABLE, -42, -13, 0.0F, 0.0F, 16, 26, 84, 26);
                    for (int x = -26; x < 26; x += 8) {
                        g.blit(TABLE, x, -13, 6.0F, 0.0F, Math.min(8, 26 - x), 26, 84, 26);
                    }
                    g.blit(TABLE, 26, -13, 68.0F, 0.0F, 16, 26, 84, 26);
                    g.drawCenteredString(this.font, Language.tr("Боря"), 0, -4, 0xFFFFFFFF);
                }
                pose.popPose();
            }
        }
    }

    private void background(GuiGraphics g, int mouseX, int mouseY, float share2, double af) {
        RenderTarget world3 = this.minecraft.getMainRenderTarget();
        boolean melt = af < 1.0;
        if (melt) {
            if (this.sharp == null || this.sharp.width != world3.width || this.sharp.height != world3.height) {
                if (this.sharp != null) {
                    this.sharp.destroyBuffers();
                }

                this.sharp = new TextureTarget(world3.width, world3.height, false, Minecraft.ON_OSX);
            }

            GlStateManager._glBindFramebuffer(36008, world3.frameBufferId);
            GlStateManager._glBindFramebuffer(36009, this.sharp.frameBufferId);
            GlStateManager._glBlitFrameBuffer(0, 0, world3.width, world3.height, 0, 0, world3.width, world3.height, 16384, 9728);
            this.sharp.bindWrite(false);
            RenderSystem.colorMask(false, false, false, true);
            RenderSystem.clearColor(0.0F, 0.0F, 0.0F, 1.0F);
            RenderSystem.clear(16384, Minecraft.ON_OSX);
            RenderSystem.colorMask(true, true, true, true);
            world3.bindWrite(false);
        } else if (this.sharp != null) {
            this.sharp.destroyBuffers();
            this.sharp = null;
        }

        this.renderBackground(g, mouseX, mouseY, share2);
        g.flush();
        if (melt) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
            RenderSystem.setShaderTexture(0, this.sharp.getColorTextureId());
            Matrix4f m = g.pose().last().pose();
            float a = (float)(1.0 - af);
            BufferBuilder bb = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
            bb.addVertex(m, 0.0F, 0.0F, 0.0F).setUv(0.0F, 1.0F).setColor(1.0F, 1.0F, 1.0F, a);
            bb.addVertex(m, 0.0F, this.height, 0.0F).setUv(0.0F, 0.0F).setColor(1.0F, 1.0F, 1.0F, a);
            bb.addVertex(m, this.width, this.height, 0.0F).setUv(1.0F, 0.0F).setColor(1.0F, 1.0F, 1.0F, a);
            bb.addVertex(m, this.width, 0.0F, 0.0F).setUv(1.0F, 1.0F).setColor(1.0F, 1.0F, 1.0F, a);
            BufferUploader.drawWithShader(bb.buildOrThrow());
        }
    }

    public void tick() {
        super.tick();
        BeingsInWindow.tick();
        BoryaWindowFigure f = waitDoll.poll();
        if (doll != null && doll.level() == this.minecraft.level) {
            if (f != null) {
                doll.accepted2(f);
            } else {
                doll.freeze();
            }
        }

        BoryaWindowState with = state;
        int whose = with != null ? with.borya() : (doll != null ? dollWhose : -1);
        if (whose >= 0 && this.minecraft.level != null && this.minecraft.level.getEntity(whose) instanceof LivingEntity alive) {
            if (alive.tickCount == this.previousLiveTick) {
                this.liveFrozen = Math.min(10, this.liveFrozen + 1);
                this.liveSteady = 0;
            } else {
                this.previousLiveTick = alive.tickCount;
                this.liveFrozen = 0;
                this.liveSteady = Math.min(LIVE_STEADY_TICKS, this.liveSteady + 1);
            }

            if (this.liveFrozen >= 2) {
                this.onDoll = true;
            } else if (this.liveSteady >= LIVE_STEADY_TICKS) {
                this.onDoll = false;
            }
        } else {
            this.previousLiveTick = -1;
            this.liveFrozen = 0;
            this.liveSteady = 0;
            this.onDoll = false;
        }

        if (this.close >= 0L && this.moment() <= 0.0 && this.minecraft.player != null) {
            this.minecraft.player.closeContainer();
        }
    }

    private void far(GuiGraphics g, BoryaWindowState with, int x, int y) {
        if (this.minecraft.player != null) {
            double dx = with.x() + 0.5 - this.minecraft.player.getX();
            double dy = with.y() - this.minecraft.player.getY();
            double dz = with.z() + 0.5 - this.minecraft.player.getZ();
            String word = far2(Math.sqrt(dx * dx + dy * dy + dz * dz));
            int fits = 348 - x;
            int width = this.font.width(word);
            if (width <= fits) {
                g.drawString(this.font, word, x, y, -1, true);
            } else {
                float smaller = (float)fits / width;
                g.pose().pushPose();
                g.pose().translate(x, y + (1.0F - smaller) * 9.0F / 2.0F, 0.0F);
                g.pose().scale(smaller, smaller, 1.0F);
                g.drawString(this.font, word, 0, 0, -1, true);
                g.pose().popPose();
            }
        }
    }

    private boolean inEdge() {
        return this.minecraft.level != null && OtherWorld.World.which2(this.minecraft.level) == OtherWorld.World.EDGE;
    }

    private boolean inOtherWorld() {
        return this.minecraft.level != null && !OtherWorld.top(this.minecraft.level);
    }

    private void noise(GuiGraphics g, int x1, int y1, int x2, int y2) {
        g.fill(x1, y1, x2, y2, -15198184);
        int step2 = Math.max(2, Math.round(this.k));
        Random lot = new Random(Util.getMillis() / 50L);

        for (int y = y1; y < y2; y += step2) {
            for (int x = x1; x < x2; x += step2) {
                int v = 40 + lot.nextInt(200);
                g.fill(x, y, Math.min(x + step2, x2), Math.min(y + step2, y2), 0xFF000000 | v << 16 | v << 8 | v);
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

    private void boxN(GuiGraphics g, int x1, int y1, int x2, int y2) {
        g.fill(x1, y1, x2, y2, -10855846);
        g.fill(x1, y1, x2 - 1, y2 - 1, -16053493);
        g.fill(x1 + 1, y1 + 1, x2 - 1, y2 - 1, -1072557550);
    }

    private void cellN(GuiGraphics g, int x, int y, int ya) {
        g.fill(x, y, x + ya, y + ya, -9539986);
        g.fill(x, y, x + ya - 1, y + ya - 1, -15066598);
        g.fill(x + 1, y + 1, x + ya - 1, y + ya - 1, -13750738);
    }

    private void thing2(GuiGraphics g, ItemStack what, int x, int y, float scale) {
        if (!what.isEmpty()) {
            PoseStack pose = g.pose();
            pose.pushPose();
            pose.translate(x, y, 0.0F);
            pose.scale(scale, scale, 1.0F);
            g.renderItem(what, 0, 0);
            g.renderItemDecorations(this.font, what, 0, 0);
            pose.popPose();
        }
    }

    private void armor(GuiGraphics g) {
        for (int i = 0; i < 4; i++) {
            int x = 17;
            int y = 30 + i * 38;
            ItemStack what = this.menu.getSlot(8 + i).getItem();
            this.cellN(g, x, y, 32);
            if (what.isEmpty()) {
                RenderSystem.enableBlend();
                g.blit(x + 4, y + 4, 0, 24, 24, (TextureAtlasSprite)this.minecraft.getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(STRENGTH[i]));
            } else {
                this.thing2(g, what, x + 4, y + 4, 1.5F);
            }
        }
    }

    private static int toolX(int i) {
        return i < 7 ? 17 + i * 22 : 175;
    }

    private void tool(GuiGraphics g, BoryaWindowState with) {
        for (int i = 0; i < BoryaSack.IN_WINDOW.length; i++) {
            int x = toolX(i);
            int y = 184;
            ItemStack what = this.menu.getSlot(i).getItem();
            this.cellN(g, x, y, 22);
            if (!what.isEmpty()) {
                this.thing2(g, what, x + 3, y + 3, 1.0F);
            } else {
                ItemStack inHand = with == null ? ItemStack.EMPTY : inHandFor(with, BoryaSack.IN_WINDOW[i]);
                if (!inHand.isEmpty()) {
                    g.renderOutline(x + 1, y + 1, 20, 20, -1522361);
                    this.thing2(g, inHand, x + 3, y + 3, 1.0F);
                } else {
                    RenderSystem.enableBlend();
                    g.blit(
                        x + 3,
                        y + 3,
                        0,
                        16,
                        16,
                        (TextureAtlasSprite)this.minecraft.getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(BoryaSack.outline(BoryaSack.IN_WINDOW[i]))
                    );
                }
            }
        }
    }

    private static ItemStack inHandFor(BoryaWindowState with, int cellN) {
        for (ItemStack what : new ItemStack[]{with.inHand(), with.inLeftSide()}) {
            int own2 = BoryaSack.own2(what);
            if (own2 == cellN && own2 != 35) {
                return what;
            }
        }

        return ItemStack.EMPTY;
    }

    private void right(GuiGraphics g, BoryaWindowState with) {
        int x = 208;
        this.boxN(g, 203, 30, 353, 58);
        String where = Language.tr("Где он:");
        String what = Language.tr("Что делает:");
        String need = Language.tr("Ему нужно:");
        g.drawString(this.font, where, x, 35, -4934476, true);
        this.boxN(g, 203, 62, 353, 104);
        g.drawString(this.font, what, x, 67, -4934476, true);
        this.boxN(g, 203, 108, 353, 170);
        this.boxN(g, 203, 174, 353, 206);
        g.drawString(this.font, need, x, 179, -4934476, true);
        if (with != null) {
            if (this.inEdge()) {
                g.drawString(this.font, "X: ?   Y: ?   Z: ?", x, 47, -1, true);
            } else {
                g.drawString(this.font, "X: " + with.x() + "   Y: " + with.y() + "   Z: " + with.z(), x, 47, -1, true);
            }

            if (!this.inOtherWorld()) {
                this.far(g, with, x + this.font.width(where + " "), 35);
            }

            int ty = 80;
            int trX = x + 20;
            this.iconDoes(g, with, x, ty);
            List<FormattedCharSequence> lines2 = this.font.split(Component.literal(Language.tr(with.task2())), 348 - trX);
            if (lines2.size() == 1) {
                g.drawString(this.font, lines2.get(0), trX, ty + 4, -1, true);
            } else {
                for (int i = 0; i < Math.min(2, lines2.size()); i++) {
                    g.drawString(this.font, lines2.get(i), trX, ty + i * 10, -1, true);
                }
            }

            this.stripe(g, HEART, 112, share2(with.health(), with.healthFrom()), -2086872, -38310, -7466992);
            this.stripe(g, FOOD, 131, share2(with.satiety(), with.satietyFrom()), -1010146, -15254, -6663672);
            this.stripe(g, LIGHTNING, 150, share2(with.strength(), with.strengthFrom()), -13719312, -7415553, -15442278);
            if (with.block2() >= 0.0F) {
                int ny = 188;
                this.thing2(g, new ItemStack(Items.DIRT), x, ny, 1.0F);
                g.drawString(this.font, Language.tr("Блоки"), x + 20, ny + 4, -1, true);
                int full = with.block2() <= 0.0F ? 0 : Math.max(1, Math.round(with.block2() * 10.0F));
                int px = x + 22 + this.font.width(Language.tr("Блоки")) + 6;
                int py = ny + 3;
                int parts2 = Math.max(4, Math.min(12, (348 - px) / 10));

                for (int i = 0; i < 10; i++) {
                    int x1 = px + i * parts2;
                    int x2 = x1 + parts2 - 1;
                    g.fill(x1, py, x2, py + 10, -16119286);
                    if (i < full) {
                        g.fill(x1 + 1, py + 1, x2 - 1, py + 9, -7644629);
                        g.fill(x1 + 1, py + 1, x2 - 1, py + 3, -4617643);
                        g.fill(x1 + 1, py + 7, x2 - 1, py + 9, -10864616);
                    } else {
                        g.fill(x1 + 1, py + 1, x2 - 1, py + 9, -14277082);
                    }
                }
            }

            if (with.thing() != 0) {
                boolean fine = with.block2() >= 0.0F;
                float scale = fine ? 0.75F : 1.0F;
                int step2 = fine ? 13 : 18;
                int vx = fine ? x + this.font.width(need) + 6 : x;
                int vy = fine ? 176 : 188;

                for (WoodenThings.Thing in : WoodenThings.Thing.values()) {
                    for (WoodenThings.Tier st : WoodenThings.Tier.values()) {
                        WoodenThings.Order z2 = new WoodenThings.Order(in, st);
                        if ((with.thing() & z2.bit()) != 0 && vx + step2 <= 351) {
                            this.thing2(g, new ItemStack(z2.object()), vx, vy, scale);
                            vx += step2;
                        }
                    }
                }

                for (IronThings.ArmorPiece d3 : IronThings.ArmorPiece.values()) {
                    if ((with.thing() & d3.bit()) != 0 && vx + step2 <= 351) {
                        this.thing2(g, new ItemStack(d3.object()), vx, vy, scale);
                        vx += step2;
                    }
                }
            }
        }
    }

    private void iconDoes(GuiGraphics g, BoryaWindowState with, int x, int y) {
        if (with.iconSpecial() != 1 && with.iconSpecial() != 2) {
            this.thing2(g, with.icon(), x, y, 1.0F);
        } else {
            RenderSystem.enableBlend();
            g.blitSprite(with.iconSpecial() == 1 ? HEART : LIGHTNING, x - 1, y - 1, 18, 18);
        }
    }

    private static float share2(float howMany, float from) {
        return from <= 0.0F ? 0.0F : Math.max(0.0F, Math.min(1.0F, howMany / from));
    }

    private void stripe(GuiGraphics g, ResourceLocation icon, int y, float share2, int color2, int lightN, int shadow) {
        int x = 208;
        RenderSystem.enableBlend();
        g.blitSprite(icon, x, y, 18, 18);
        int full = share2 <= 0.0F ? 0 : Math.max(1, Math.round(share2 * 10.0F));
        int px = x + 24;
        int py = y + 4;

        for (int i = 0; i < 10; i++) {
            int x1 = px + i * 12;
            int x2 = x1 + 12 - 1;
            g.fill(x1, py, x2, py + 10, -16119286);
            if (i < full) {
                g.fill(x1 + 1, py + 1, x2 - 1, py + 9, color2);
                g.fill(x1 + 1, py + 1, x2 - 1, py + 3, lightN);
                g.fill(x1 + 1, py + 7, x2 - 1, py + 9, shadow);
            } else {
                g.fill(x1 + 1, py + 1, x2 - 1, py + 9, -14277082);
            }
        }
    }

    private void borya(GuiGraphics g, BoryaWindowState with, int mouseX, int mouseY) {
        BoryaDoll copies = doll;
        int whose = with != null ? with.borya() : (copies != null ? dollWhose : -1);
        LivingEntity alive = whose >= 0 && this.minecraft.level != null && this.minecraft.level.getEntity(whose) instanceof LivingEntity emph ? emph : null;
        LivingEntity whomGen = alive != null && (copies == null || !this.onDoll) ? alive : copies;
        if (this.inEdge()) {
            this.noise(
                g,
                Math.round(this.x0 + 54.0F * this.k),
                Math.round(this.y0 + 31.0F * this.k),
                Math.round(this.x0 + 196.0F * this.k),
                Math.round(this.y0 + 175.0F * this.k)
            );
        } else if (whomGen != null) {
            if (BoryaCamera.may()) {
                double gs = this.minecraft.getWindow().getGuiScale();
                BoryaCamera.drawPic(
                    g,
                    whomGen,
                    (int)Math.round((this.x0 + 54.0F * this.k) * gs),
                    (int)Math.round((this.y0 + 31.0F * this.k) * gs),
                    (int)Math.round((this.x0 + 196.0F * this.k) * gs),
                    (int)Math.round((this.y0 + 175.0F * this.k) * gs),
                    this.minecraft.getTimer().getGameTimeDeltaPartialTick(false)
                );
            } else {
                int x1 = Math.round(this.x0 + 55.0F * this.k);
                int y1 = Math.round(this.y0 + 32.0F * this.k);
                int x2 = Math.round(this.x0 + 195.0F * this.k);
                int y2 = Math.round(this.y0 + 174.0F * this.k);
                int scale = Math.round((y2 - y1) * 0.42F);
                InventoryScreen.renderEntityInInventoryFollowsMouse(g, x1, y1, x2, y2, scale, 0.0625F, mouseX, mouseY, whomGen);
            }
        }
    }

    private void hintText(GuiGraphics g, int mouseX, int mouseY) {
        float mx = (mouseX - this.x0) / this.k;
        float my = (mouseY - this.y0) / this.k;
        ItemStack above = ItemStack.EMPTY;

        if (this.inventoryOpen) {
            int slot = this.inventorySlotAt(mx, my);
            if (slot >= 0 && slot < this.menu.slots.size()) {
                above = this.menu.getSlot(slot).getItem();
                BoryaWindowState with = state;
                if (above.isEmpty() && slot < BoryaSack.IN_WINDOW.length && with != null) {
                    above = inHandFor(with, BoryaSack.IN_WINDOW[slot]);
                }
            }
            if (!above.isEmpty()) {
                g.renderTooltip(this.font, above, mouseX, mouseY);
            }
            return;
        }

        for (int i = 0; i < 4; i++) {
            int x = 17;
            int y = 30 + i * 38;
            if (mx >= x && mx < x + 32 && my >= y && my < y + 32) {
                above = this.menu.getSlot(8 + i).getItem();
            }
        }

        for (int i = 0; i < BoryaSack.IN_WINDOW.length; i++) {
            int x = toolX(i);
            if (mx >= x && mx < x + 22 && my >= 184.0F && my < 206.0F) {
                above = this.menu.getSlot(i).getItem();
                BoryaWindowState with = state;
                if (above.isEmpty() && with != null) {
                    above = inHandFor(with, BoryaSack.IN_WINDOW[i]);
                }
            }
        }

        if (!above.isEmpty()) {
            g.renderTooltip(this.font, above, mouseX, mouseY);
        }
    }

    private boolean inCamera(double mouseX, double mouseY) {
        double mx = (mouseX - this.x0) / this.k;
        double my = (mouseY - this.y0) / this.k;
        return mx >= 54.0 && mx < 196.0 && my >= 31.0 && my < 175.0;
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        double tabX = (mouseX - x0) / k;
        double tabY = (mouseY - y0) / k;
        if (button == 0 && tabX >= 16 && tabX < 354 && tabY >= 212 && tabY < 230) {
            if (tabX < 185) {
                if (historyOpen) {
                    historyOpen = false;
                } else {
                    historyOpen = true;
                    inventoryOpen = false;
                    historyOffset = 0;
                }
            } else {
                if (inventoryOpen) {
                    inventoryOpen = false;
                } else {
                    inventoryOpen = true;
                    historyOpen = false;
                }
            }
            return true;
        }
        if (historyOpen || inventoryOpen) return true;

        if (this.close >= 0L) {
            return true;
        } else if (button == 0 && BoryaCamera.may() && this.inCamera(mouseX, mouseY)) {
            this.pulls = true;
            BoryaCamera.take2();
            return true;
        } else {
            return super.mouseClicked(mouseX, mouseY, button);
        }
    }

    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (this.pulls) {
            BoryaCamera.pulls2(deltaX / (144.0F * this.k), deltaY / (146.0F * this.k));
            return true;
        } else {
            return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
        }
    }

    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && this.pulls) {
            this.pulls = false;
            BoryaCamera.release2();
            return true;
        } else {
            return super.mouseReleased(mouseX, mouseY, button);
        }
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.close >= 0L) {
            return true;
        }

        if (BoryaWindowClient.key != null && BoryaWindowClient.key.matches(keyCode, scanCode)) {
            if (!BoryaWindowClient.heldDownWas) {
                this.onClose();
            }

            return true;
        } else if (this.minecraft.options.keyInventory.matches(keyCode, scanCode)) {
            this.onClose();
            return true;
        } else {
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
    }

    public void onClose() {
        if (this.close < 0L) {
            if (this.openShort == Long.MIN_VALUE) {
                this.minecraft.player.closeContainer();
            } else {
                this.close = Util.getMillis();
                this.closeOffFrom = Math.min(this.close - this.openShort, END);
                this.pulls = false;
                BoryaCamera.release2();
                sound(SoundEvents.VAULT_CLOSE_SHUTTER, 0.25, 1.0);
            }
        }
    }

    public void removed() {
        if (this.minecraft.player != null) {
            this.menu.removed(this.minecraft.player);
        }

        doll = null;
        WorldCopy.HE.clearAway();
        BeingsInWindow.clearAway();
        BoryaCamera.closes2();
        if (this.sharp != null) {
            this.sharp.destroyBuffers();
            this.sharp = null;
        }
    }
}
