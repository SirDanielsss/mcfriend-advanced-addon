/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import net.donila.friend.talk.Language;
import net.donila.friend.platform.ClientOnly;

import net.donila.friend.entity.BoryaBag;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

@ClientOnly
public final class BoryaBagScreen
extends HandledScreen<BoryaBag> {
    private static final Identifier CHEST = new Identifier((String)"textures/gui/container/generic_54.png");
    private static final String SIGNATURE = "в руке";
    private static final String ARMOR = "броня";
    private static final int LEFT = 12;
    private static final int UP = 18;
    private static final int RIGHT = 28;
    private static final int DOWN = 107;

    public BoryaBagScreen(BoryaBag menu, PlayerInventory your, Text title) {
        super(menu, your, title);
        this.backgroundHeight = 204;
        this.playerInventoryTitleY = this.backgroundHeight - 94;
    }

    public void render(MatrixStack g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        this.drawMouseoverTooltip(g, mouseX, mouseY);
    }

    protected void drawBackground(MatrixStack g, float delta, int mouseX, int mouseY) {
        int x = (this.width - this.backgroundWidth) / 2;
        int y = (this.height - this.backgroundHeight) / 2;
        int ROW = 5;
        this.drawTexture(g, x, y, 0, 0, this.backgroundWidth, ROW * 18 + 17);
        this.drawTexture(g, x, y + ROW * 18 + 17, 0, 126, this.backgroundWidth, 96);
        BoryaBagScreen.fill(g, x + 7 + 144, y + 17 + 54, x + 7 + 162, y + 17 + 72, -3750202);
        int sx = x + -30;
        int sy = y + 18;
        int l = sx - 12;
        int in = sy - 18;
        int p = sx + 28;
        int n2 = sy + 107;
        BoryaBagScreen.fill(g, l, in, p, n2, -16777216);
        BoryaBagScreen.fill(g, l + 1, in + 1, p - 1, n2 - 1, -3750202);
        BoryaBagScreen.fill(g, l + 1, in + 1, p - 2, in + 2, -1);
        BoryaBagScreen.fill(g, l + 1, in + 1, l + 2, n2 - 2, -1);
        BoryaBagScreen.fill(g, l + 2, n2 - 2, p - 1, n2 - 1, -11184811);
        BoryaBagScreen.fill(g, p - 2, in + 2, p - 1, n2 - 1, -11184811);
        this.drawTexture(g, sx - 1, sy - 1, 7, 17, 18, 18);
        for (int i = 0; i < 4; ++i) {
            this.drawTexture(g, sx - 1, y + 48 + i * 18 - 1, 7, 17, 18, 18);
        }
    }

    protected void drawForeground(MatrixStack g, int mouseX, int mouseY) {
        super.drawForeground(g, mouseX, mouseY);
        String inHand = Language.tr(SIGNATURE);
        String armor = Language.tr(ARMOR);
        int width = this.textRenderer.getWidth(inHand);
        this.textRenderer.draw(g, inHand, (float)(-22 - width / 2), 7.0f, -12566464);
        width = this.textRenderer.getWidth(armor);
        this.textRenderer.draw(g, armor, (float)(-22 - width / 2), 38.0f, -12566464);
    }

    protected boolean isClickOutsideBounds(double mouseX, double mouseY, int left, int top, int button) {
        int sx = left + -30;
        int sy = top + 18;
        boolean onPrepPlate = mouseX >= (double)(sx - 12) && mouseX < (double)(sx + 28) && mouseY >= (double)(sy - 18) && mouseY < (double)(sy + 107);
        return !onPrepPlate && super.isClickOutsideBounds(mouseX, mouseY, left, top, button);
    }
}