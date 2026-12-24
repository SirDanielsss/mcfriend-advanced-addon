/*
 * Decompiled with CFR 0.152.
 * Ported to 1.16.5 yarn: SPI Platform.get().sendToServer, fixed-function
 * Tessellator lines (POSITION_COLOR, GL_LINES), no shader programs.
 */
package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;


import net.minecraft.text.LiteralText;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.List;
import java.util.Locale;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.HomeZones;
import net.donila.friend.home.PlacedAsk;
import net.donila.friend.home.PlacedMarks;
import net.donila.friend.platform.Client;
import net.donila.friend.platform.Platform;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

@ClientOnly
public final class PlacedRenderer {
    private static final int AROUND_SHORT = 48;
    private static final int EVERY = 20;
    private static final float[] COLOR = new float[]{1.0f, 0.78f, 0.25f};
    private static int mode2;
    private static int wait2;
    private static LongOpenHashSet cell2;
    private static int[] rib;
    private static List<HomeZones.Zone> zones2;

    private PlacedRenderer() {
    }

    public static int toggle() {
        mode2 = (mode2 + 1) % 3;
        wait2 = 0;
        if (mode2 == 0) {
            PlacedRenderer.forget();
        }
        return mode2;
    }

    public static void forget() {
        cell2 = new LongOpenHashSet();
        rib = new int[0];
        zones2 = List.of();
    }

    public static void tick(MinecraftClient client) {
        if (mode2 == 0 || client.player == null || client.getNetworkHandler() == null) {
            return;
        }
        if (--wait2 > 0) {
            return;
        }
        wait2 = 20;
        Platform.get().sendToServer(new PlacedAsk(48));
    }

    public static void accept(PlacedMarks marks) {
        if (mode2 == 0) {
            return;
        }
        LongOpenHashSet newOnes = new LongOpenHashSet(marks.cells());
        if (!newOnes.equals(cell2)) {
            cell2 = newOnes;
            rib = PlacedRenderer.outline(newOnes);
        }
    }

    public static void accept(HomeZones scores) {
        if (mode2 == 0) {
            return;
        }
        zones2 = scores.zones2();
        MinecraftClient client = MinecraftClient.getInstance();
        if (mode2 != 2 || client.player == null) {
            return;
        }
        HomeZones.Zone here = PlacedRenderer.where(client.player.getX(), client.player.getZ());
        client.player.sendMessage((Text)new LiteralText((String)(here == null ? "[дом] зон рядом нет" : String.format(Locale.ROOT, "[дом] %.0f%%, %s — %s%s", (double)here.chance() * 100.0, HomeGuess.tier((double)((double)here.chance())).word2, HomeGuess.word(here.clue()), HomeGuess.material2(here.share()).isEmpty() ? "" : "; " + HomeGuess.material2(here.share())) + (here.nature() < 0.05f ? "" : String.format(Locale.ROOT, "; стены природные %.0f%%", Float.valueOf(here.nature() * 100.0f))) + (here.livedIn() < 0.05f ? "" : String.format(Locale.ROOT, "; обжито %.0f%%", Float.valueOf(here.livedIn() * 100.0f))) + (String)(here.borya() < 0 ? "" : "; Боря: «" + HomeGuess.Tier.values()[here.borya()].word2 + "»"))), true);
    }

    private static HomeZones.Zone where(double px, double pz) {
        HomeZones.Zone nearest = null;
        double better = Double.MAX_VALUE;
        for (HomeZones.Zone z2 : zones2) {
            if (PlacedRenderer.inside(z2, px, pz)) {
                return z2;
            }
            double cx = 0.0;
            double cz = 0.0;
            for (int i = 0; i < z2.x().length; ++i) {
                cx += (double)(z2.x()[i] / (float)z2.x().length);
                cz += (double)(z2.z()[i] / (float)z2.z().length);
            }
            double d3 = (cx - px) * (cx - px) + (cz - pz) * (cz - pz);
            if (!(d3 < better)) continue;
            better = d3;
            nearest = z2;
        }
        return nearest;
    }

    private static boolean inside(HomeZones.Zone z2, double px, double pz) {
        int n = z2.x().length;
        for (int i = 0; i < n; ++i) {
            int j = (i + 1) % n;
            if (!((double)(z2.x()[j] - z2.x()[i]) * (pz - (double)z2.z()[i]) - (double)(z2.z()[j] - z2.z()[i]) * (px - (double)z2.x()[i]) < 0.0)) continue;
            return false;
        }
        return true;
    }

    public static int[] outline(LongOpenHashSet s) {
        IntArrayList out = new IntArrayList();
        LongOpenHashSet[] saw = new LongOpenHashSet[]{new LongOpenHashSet(), new LongOpenHashSet(), new LongOpenHashSet()};
        LongIterator longIterator = s.iterator();
        while (longIterator.hasNext()) {
            long toward = (Long)longIterator.next();
            int x = BlockPos.unpackLongX((long)toward);
            int y = BlockPos.unpackLongY((long)toward);
            int z = BlockPos.unpackLongZ((long)toward);
            for (int axis = 0; axis < 3; ++axis) {
                for (int a = 0; a <= 1; ++a) {
                    for (int b = 0; b <= 1; ++b) {
                        boolean p11;
                        boolean p01;
                        boolean p10;
                        boolean p00;
                        int ez;
                        int ey;
                        int ex = x + (axis == 0 ? 0 : a);
                        if (!saw[axis].add(BlockPos.asLong((int)ex, (int)(ey = y + (axis == 1 ? 0 : (axis == 0 ? a : b))), (int)(ez = z + (axis == 2 ? 0 : b))))) continue;
                        if (axis == 0) {
                            p00 = s.contains(BlockPos.asLong((int)ex, (int)(ey - 1), (int)(ez - 1)));
                            p10 = s.contains(BlockPos.asLong((int)ex, (int)ey, (int)(ez - 1)));
                            p01 = s.contains(BlockPos.asLong((int)ex, (int)(ey - 1), (int)ez));
                            p11 = s.contains(BlockPos.asLong((int)ex, (int)ey, (int)ez));
                        } else if (axis == 1) {
                            p00 = s.contains(BlockPos.asLong((int)(ex - 1), (int)ey, (int)(ez - 1)));
                            p10 = s.contains(BlockPos.asLong((int)ex, (int)ey, (int)(ez - 1)));
                            p01 = s.contains(BlockPos.asLong((int)(ex - 1), (int)ey, (int)ez));
                            p11 = s.contains(BlockPos.asLong((int)ex, (int)ey, (int)ez));
                        } else {
                            p00 = s.contains(BlockPos.asLong((int)(ex - 1), (int)(ey - 1), (int)ez));
                            p10 = s.contains(BlockPos.asLong((int)ex, (int)(ey - 1), (int)ez));
                            p01 = s.contains(BlockPos.asLong((int)(ex - 1), (int)ey, (int)ez));
                            p11 = s.contains(BlockPos.asLong((int)ex, (int)ey, (int)ez));
                        }
                        int n = (p00 ? 1 : 0) + (p10 ? 1 : 0) + (p01 ? 1 : 0) + (p11 ? 1 : 0);
                        if (n != 1 && n != 3 && (n != 2 || p00 != p11)) continue;
                        out.add(ex);
                        out.add(ey);
                        out.add(ez);
                        out.add(ex + (axis == 0 ? 1 : 0));
                        out.add(ey + (axis == 1 ? 1 : 0));
                        out.add(ez + (axis == 2 ? 1 : 0));
                    }
                }
            }
        }
        return out.toIntArray();
    }

    public static void render(Client.WorldRender context) {
        if (mode2 == 0 || (mode2 == 1 ? rib.length == 0 : zones2.isEmpty())) {
            return;
        }
        MatrixStack stack = context.matrixStack();
        Vec3d camera = context.camera().getPos();
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate((GlStateManager.SrcFactor)GlStateManager.SrcFactor.SRC_ALPHA, (GlStateManager.DstFactor)GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA, (GlStateManager.SrcFactor)GlStateManager.SrcFactor.ONE, (GlStateManager.DstFactor)GlStateManager.DstFactor.ZERO);
        RenderSystem.lineWidth((float)2.5f);
        RenderSystem.depthMask((boolean)false);
        RenderSystem.disableCull();
        RenderSystem.disableTexture();
        RenderSystem.disableDepthTest();
        PlacedRenderer.show2(stack, camera, 0.3f);
        RenderSystem.enableDepthTest();
        PlacedRenderer.show2(stack, camera, 1.0f);
        RenderSystem.enableTexture();
        RenderSystem.enableCull();
        RenderSystem.depthMask((boolean)true);
        RenderSystem.disableBlend();
    }

    private static void show2(MatrixStack stack, Vec3d camera, float ALPHA) {
        BufferBuilder buffer = Tessellator.getInstance().getBuffer();
        buffer.begin(1, VertexFormats.POSITION_COLOR);
        MatrixStack.Entry pose = stack.peek();
        if (mode2 == 1) {
            int i = 0;
            while (i + 5 < rib.length) {
                PlacedRenderer.line(buffer, pose, camera, COLOR, ALPHA, rib[i], rib[i + 1], rib[i + 2], rib[i + 3], rib[i + 4], rib[i + 5]);
                i += 6;
            }
        } else {
            for (HomeZones.Zone z2 : zones2) {
                float[] color2 = PlacedRenderer.color2(z2.chance());
                int n = z2.x().length;
                for (int i = 0; i < n; ++i) {
                    int j = (i + 1) % n;
                    PlacedRenderer.line(buffer, pose, camera, color2, ALPHA, z2.x()[i], z2.lower(), z2.z()[i], z2.x()[j], z2.lower(), z2.z()[j]);
                    PlacedRenderer.line(buffer, pose, camera, color2, ALPHA, z2.x()[i], z2.top(), z2.z()[i], z2.x()[j], z2.top(), z2.z()[j]);
                    PlacedRenderer.line(buffer, pose, camera, color2, ALPHA, z2.x()[i], z2.lower(), z2.z()[i], z2.x()[i], z2.top(), z2.z()[i]);
                }
            }
        }
        Tessellator.getInstance().draw();
    }

    private static float[] color2(float p) {
        switch (HomeGuess.tier(p)) {
            case BUILDING: {
                return new float[]{0.6f, 0.6f, 0.6f};
            }
            case SHACK: {
                return new float[]{1.0f, 0.65f, 0.2f};
            }
            case ALMOST_HOME: {
                return new float[]{0.75f, 0.95f, 0.3f};
            }
            case HOME: {
                return new float[]{0.25f, 1.0f, 0.35f};
            }
            default: {
                throw new IncompatibleClassChangeError();
            }
        }
    }

    private static void line(BufferBuilder buffer, MatrixStack.Entry pose, Vec3d camera, float[] color2, float ALPHA, double x1, double y1, double z1, double x2, double y2, double z2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double dz = z2 - z1;
        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (length < 1.0E-9) {
            return;
        }
        buffer.vertex(pose.getModel(), (float)(x1 - camera.x), (float)(y1 - camera.y), (float)(z1 - camera.z)).color(color2[0], color2[1], color2[2], ALPHA);
        buffer.vertex(pose.getModel(), (float)(x2 - camera.x), (float)(y2 - camera.y), (float)(z2 - camera.z)).color(color2[0], color2[1], color2[2], ALPHA);
    }

    static {
        cell2 = new LongOpenHashSet();
        rib = new int[0];
        zones2 = List.of();
    }
}
