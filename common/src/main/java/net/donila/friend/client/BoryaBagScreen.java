package net.donila.friend.client;

import net.donila.friend.talk.Language;
import net.donila.friend.platform.ClientOnly;

import net.donila.friend.entity.BoryaBag;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

@ClientOnly
public final class BoryaBagScreen extends AbstractContainerScreen<BoryaBag> {
    private static final ResourceLocation CHEST = ResourceLocation.withDefaultNamespace("textures/gui/container/generic_54.png");
    private static final String SIGNATURE = "в руке";
    private static final String ARMOR = "броня";
    private static final int LEFT = 12;
    private static final int UP = 18;
    private static final int RIGHT = 28;
    private static final int DOWN = 107;

    public BoryaBagScreen(BoryaBag menu, Inventory your, Component title) {
        super(menu, your, title);
        this.imageHeight = 204;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        this.renderTooltip(context, mouseX, mouseY);
    }

    protected void renderBg(GuiGraphics context, float delta, int mouseX, int mouseY) {
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        int ROW = 5;
        context.blit(CHEST, x, y, 0, 0, this.imageWidth, ROW * 18 + 17);
        context.blit(CHEST, x, y + ROW * 18 + 17, 0, 126, this.imageWidth, 96);
        context.fill(x + 7 + 144, y + 17 + 54, x + 7 + 162, y + 17 + 72, -3750202);
        int sx = x + -30;
        int sy = y + 18;
        int l = sx - 12;
        int in = sy - 18;
        int p = sx + 28;
        int n2 = sy + 107;
        context.fill(l, in, p, n2, -16777216);
        context.fill(l + 1, in + 1, p - 1, n2 - 1, -3750202);
        context.fill(l + 1, in + 1, p - 2, in + 2, -1);
        context.fill(l + 1, in + 1, l + 2, n2 - 2, -1);
        context.fill(l + 2, n2 - 2, p - 1, n2 - 1, -11184811);
        context.fill(p - 2, in + 2, p - 1, n2 - 1, -11184811);
        context.blit(CHEST, sx - 1, sy - 1, 7, 17, 18, 18);

        for (int i = 0; i < 4; i++) {
            context.blit(CHEST, sx - 1, y + 48 + i * 18 - 1, 7, 17, 18, 18);
        }
    }

    protected void renderLabels(GuiGraphics context, int mouseX, int mouseY) {
        super.renderLabels(context, mouseX, mouseY);
        String inHand = Language.tr(SIGNATURE);
        String armor = Language.tr(ARMOR);
        int width = this.font.width(inHand);
        context.drawString(this.font, inHand, -22 - width / 2, 7, -12566464, false);
        width = this.font.width(armor);
        context.drawString(this.font, armor, -22 - width / 2, 38, -12566464, false);
    }

    protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top, int button) {
        int sx = left + -30;
        int sy = top + 18;
        boolean onPrepPlate = mouseX >= sx - 12 && mouseX < sx + 28 && mouseY >= sy - 18 && mouseY < sy + 107;
        return !onPrepPlate && super.hasClickedOutside(mouseX, mouseY, left, top, button);
    }
}
