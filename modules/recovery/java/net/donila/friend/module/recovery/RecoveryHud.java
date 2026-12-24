package net.donila.friend.module.recovery;

import net.donila.friend.McFriend;
import net.donila.friend.platform.ClientOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

@ClientOnly
public final class RecoveryHud {
    private static final ResourceLocation DOT = McFriend.id("textures/gui/glow/dot_0.png");

    private RecoveryHud() {}

    public static void render(GuiGraphics graphics) {
        Minecraft client = Minecraft.getInstance();
        BlockPos pos = RecoveryNetwork.marker();
        if (pos == null || client.player == null || client.options.hideGui || client.screen != null) return;
        Vec3 target = Vec3.atCenterOf(pos);
        Vec3 delta = target.subtract(client.player.getEyePosition());
        double bearing = Mth.atan2(-delta.x, delta.z) * Mth.RAD_TO_DEG;
        float yaw = Mth.wrapDegrees((float) bearing - client.gameRenderer.getMainCamera().getYRot());
        int center = graphics.guiWidth() / 2;
        int marker = center + Math.round(Mth.clamp(yaw, -60, 60) * 1.4F);
        int y = graphics.guiHeight() - 69;
        graphics.blit(DOT, marker - 4, y, 0.0F, 0.0F, 9, 9, 9, 9);
        Component label = Component.translatable("mcfriend.recovery.marker", Math.round(delta.length()));
        graphics.drawString(client.font, label, center - client.font.width(label) / 2, y + 11, 0xFFE2A0, true);
    }
}
