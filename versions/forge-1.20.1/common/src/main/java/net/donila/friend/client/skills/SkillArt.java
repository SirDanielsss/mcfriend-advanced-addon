package net.donila.friend.client.skills;

import net.donila.friend.platform.ClientOnly;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.NativeImage.Format;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL30;

@ClientOnly
final class SkillArt implements AutoCloseable {
    private final List<Integer> my = new ArrayList<>();
    private final Map<String, SkillArt.Texture> texture3 = new HashMap<>();
    private final Map<String, SkillArt.Picture> picture3 = new HashMap<>();
    private static final double SCYTHE = Math.cos(0.17453292);
    private static final double SYNC = Math.sin(0.17453292);

    SkillArt.Picture picture2(ResourceLocation where) {
        String key = where.toString();
        if (this.picture3.containsKey(key)) {
            return this.picture3.get(key);
        }

        SkillArt.Picture toward = null;
        Optional<Resource> r = Minecraft.getInstance().getResourceManager().getResource(where);
        if (r.isPresent()) {
            try (InputStream in = r.get().open()) {
                NativeImage im = NativeImage.read(Format.RGBA, in);

                try {
                    int w = im.getWidth();
                    int h = im.getHeight();
                    int[] p = new int[w * h];

                    for (int y = 0; y < h; y++) {
                        for (int x = 0; x < w; x++) {
                            int c = im.getPixelRGBA(x, y);
                            p[y * w + x] = c & -16711936 | (c) << 16 | c >>> 16 & 0xFF;
                        }
                    }

                    toward = new SkillArt.Picture(w, h, p);
                } catch (Throwable var15) {
                    if (im != null) {
                        try {
                            im.close();
                        } catch (Throwable var14) {
                            var15.addSuppressed(var14);
                        }
                    }

                    throw var15;
                }

                if (im != null) {
                    im.close();
                }
            } catch (IOException trouble) {
                toward = null;
            }
        }

        this.picture3.put(key, toward);
        return toward;
    }

    SkillArt.Texture texture2(String key, SkillArt.Picture toward, int large, int floor, boolean smooth) {
        SkillArt.Texture tr = this.texture3.get(key);
        if (tr == null && toward != null) {
            tr = this.newName(toward, large, floor, smooth);
            this.texture3.put(key, tr);
        }

        return tr;
    }

    SkillArt.Texture newName(SkillArt.Picture toward, int large, int floor, boolean smooth) {
        int id = TextureUtil.generateTextureId();
        this.my.add(id);
        int w = toward.w() * large + 2 * floor;
        int h = toward.h() * large + 2 * floor;
        TextureUtil.prepareImage(id, smooth ? levelN(Math.min(w, h)) : 0, w, h);
        this.flood(id, toward, large, floor, smooth);
        return new SkillArt.Texture(id, (float)floor / (toward.w() * large));
    }

    private static int levelN(int n) {
        int k = 0;

        while (n >> k + 1 > 0) {
            k++;
        }

        return k;
    }

    void flood(SkillArt.Texture tr, SkillArt.Picture toward, int large, int floor, boolean smooth) {
        GlStateManager._bindTexture(tr.id());
        this.flood(tr.id(), toward, large, floor, smooth);
    }

    private void flood(int id, SkillArt.Picture toward, int large, int floor, boolean smooth) {
        int w = toward.w() * large + 2 * floor;
        int h = toward.h() * large + 2 * floor;
        NativeImage im = new NativeImage(w, h, true);

        try {
            for (int y = 0; y < toward.h(); y++) {
                for (int x = 0; x < toward.w(); x++) {
                    int c = toward.p()[y * toward.w() + x];
                    int a = c >>> 24;
                    if (a != 0) {
                        int r = (c >> 16 & 0xFF) * a / 255;
                        int g = (c >> 8 & 0xFF) * a / 255;
                        int b = (c) * a / 255;
                        int abgr = a << 24 | b << 16 | g << 8 | r;

                        for (int j = 0; j < large; j++) {
                            for (int i = 0; i < large; i++) {
                                im.setPixelRGBA(floor + x * large + i, floor + y * large + j, abgr);
                            }
                        }
                    }
                }
            }

            im.upload(0, 0, 0, 0, 0, w, h, smooth, true, smooth, false);
        } catch (Throwable var20) {
            try {
                im.close();
            } catch (Throwable var19) {
                var20.addSuppressed(var19);
            }

            throw var20;
        }

        im.close();
        if (smooth) {
            GL30.glGenerateMipmap(3553);
        }
    }

    static void quad(Matrix4f m, SkillArt.Texture tr, float x0, float y0, float x1, float y1, float r, float g, float b, float a, boolean stackUp) {
        quad(m, tr, x0, y0, x1, y1, r, g, b, a, stackUp ? 1 : 0);
    }

    static void quadMultiply(Matrix4f m, SkillArt.Texture tr, float x0, float y0, float x1, float y1) {
        quad(m, tr, x0, y0, x1, y1, 1.0F, 1.0F, 1.0F, 1.0F, 2);
    }

    private static void quad(Matrix4f m, SkillArt.Texture tr, float x0, float y0, float x1, float y1, float r, float g, float b, float a, int mix) {
        float pX = (x1 - x0) * tr.floor();
        float pY = (y1 - y0) * tr.floor();
        x0 -= pX;
        x1 += pX;
        y0 -= pY;
        y1 += pY;
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, tr.id());
        RenderSystem.enableBlend();
        if (mix == 1) {
            RenderSystem.blendFunc(SourceFactor.ONE, DestFactor.ONE);
        } else if (mix == 2) {
            RenderSystem.blendFuncSeparate(SourceFactor.DST_COLOR, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ZERO, DestFactor.ONE);
        } else {
            RenderSystem.blendFunc(SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA);
        }

        BufferBuilder bb = Tesselator.getInstance().getBuilder();
        bb.begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        bb.vertex(m, x0, y0, 0.0F).uv(0.0F, 0.0F).color(r, g, b, a).endVertex();
        bb.vertex(m, x0, y1, 0.0F).uv(0.0F, 1.0F).color(r, g, b, a).endVertex();
        bb.vertex(m, x1, y1, 0.0F).uv(1.0F, 1.0F).color(r, g, b, a).endVertex();
        bb.vertex(m, x1, y0, 0.0F).uv(1.0F, 0.0F).color(r, g, b, a).endVertex();
        BufferUploader.drawWithShader(bb.end());
        RenderSystem.defaultBlendFunc();
    }

    static SkillArt.Picture dimmer(SkillArt.Picture toward, double k, double grayness) {
        int[] p = new int[toward.p().length];

        for (int i = 0; i < p.length; i++) {
            int c = toward.p()[i];
            int r = c >> 16 & 0xFF;
            int g = c >> 8 & 0xFF;
            int b = c & 0xFF;
            double m = (r + g + b) / 3.0;
            p[i] = c & 0xFF000000 | (int)((r + (m - r) * grayness) * k) << 16 | (int)((g + (m - g) * grayness) * k) << 8 | (int)((b + (m - b) * grayness) * k);
        }

        return new SkillArt.Picture(toward.w(), toward.h(), p);
    }

    static SkillArt.Picture white2(SkillArt.Picture toward) {
        int[] p = new int[toward.p().length];

        for (int i = 0; i < p.length; i++) {
            p[i] = toward.p()[i] & 0xFF000000 | 16777215;
        }

        return new SkillArt.Picture(toward.w(), toward.h(), p);
    }

    @Override
    public void close() {
        for (int id : this.my) {
            TextureUtil.releaseTextureId(id);
        }

        this.my.clear();
        this.texture3.clear();
        this.picture3.clear();
    }

    static int[] underReadyShine(SkillArt.Picture tr) {
        int[] out = new int[tr.w() * tr.h()];

        for (int i = 0; i < out.length; i++) {
            int c = tr.p()[i];
            int r = (int)(Math.pow((c >> 16 & 0xFF) * 0.75, 2.0) / 255.0);
            int g = (int)(Math.pow((c >> 8 & 0xFF) * 0.75, 2.0) / 255.0);
            int b = (int)(Math.pow((c) * 0.75, 2.0) / 255.0);
            out[i] = 0xFF000000 | r << 16 | g << 8 | b;
        }

        return out;
    }

    static void shine(int[] texture2, int T, boolean[] mask, float[] color2, long now, int[] out) {
        long l = now * 4L;
        double ox = -T * (l % 110000L / 110000.0);
        double oy = T * (l % 30000L / 30000.0);
        int j = 0;
        int i = 0;

        while (j < 32) {
            for (int k = 0; k < 32; i++) {
                if (!mask[i]) {
                    out[i] = 0;
                } else {
                    double px = (k + 0.5) / 2.0;
                    double py = (j + 0.5) / 2.0;
                    double u = SCYTHE * px - SYNC * py + ox - 0.5;
                    double v = SYNC * px + SCYTHE * py + oy - 0.5;
                    int u0 = (int)Math.floor(u);
                    int v0 = (int)Math.floor(v);
                    double fu = u - u0;
                    double fv = v - v0;
                    int x0 = Math.floorMod(u0, T);
                    int y0 = Math.floorMod(v0, T);
                    int x1 = (x0 + 1) % T;
                    int y1 = (y0 + 1) % T;
                    int[] toward = new int[3];
                    int c = 0;

                    for (int shift = 16; c < 3; shift -= 8) {
                        double a = texture2[y0 * T + x0] >> shift & 0xFF;
                        double b1 = texture2[y0 * T + x1] >> shift & 0xFF;
                        double c1 = texture2[y1 * T + x0] >> shift & 0xFF;
                        double d1 = texture2[y1 * T + x1] >> shift & 0xFF;
                        toward[c] = byteName((a * (1.0 - fu) + b1 * fu) * (1.0 - fv) + (c1 * (1.0 - fu) + d1 * fu) * fv);
                        c++;
                    }

                    if (color2 != null) {
                        double y = (toward[0] + toward[1] + toward[2]) / 3.0;

                        for (int cx = 0; cx < 3; cx++) {
                            toward[cx] = byteName(y * color2[cx]);
                        }
                    }

                    out[i] = 0xFF000000 | toward[0] << 16 | toward[1] << 8 | toward[2];
                }

                k++;
            }

            j++;
        }
    }

    private static int byteName(double v) {
        return (int)Math.max(0.0, Math.min(255.0, Math.rint(v)));
    }

    static SkillArt.Picture cracks(SkillArt.Picture icon, SkillArt.Picture stage) {
        int w = icon.w();
        int h = icon.h();
        int[] p = new int[w * h];

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int c = icon.p()[y * w + x];
                int a = c >>> 24;
                if (a != 0) {
                    int t = stage.p()[y * stage.h() / h * stage.w() + x * stage.w() / w];
                    double ta = (t >>> 24) / 255.0 * 0.9;
                    int r = (int)Math.round((t >> 16 & 0xFF) * ta + (c >> 16 & 0xFF) * (1.0 - ta));
                    int g = (int)Math.round((t >> 8 & 0xFF) * ta + (c >> 8 & 0xFF) * (1.0 - ta));
                    int b = (int)Math.round((t) * ta + (c) * (1.0 - ta));
                    p[y * w + x] = a << 24 | r << 16 | g << 8 | b;
                }
            }
        }

        return new SkillArt.Picture(w, h, p);
    }

    static SkillArt.Picture cracksCircle(SkillArt.Picture stage, SkillArt.Picture locket) {
        int w = locket.w();
        int h = locket.h();
        int[] p = new int[w * h];

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int t = stage.p()[y % stage.h() * stage.w() + x % stage.w()];
                int a = (t >>> 24) * (locket.p()[y * w + x] >>> 24) / 255;
                if (a != 0) {
                    int r = Math.min(255, 2 * (t >> 16 & 0xFF));
                    int g = Math.min(255, 2 * (t >> 8 & 0xFF));
                    int b = Math.min(255, 2 * (t));
                    p[y * w + x] = a << 24 | r << 16 | g << 8 | b;
                }
            }
        }

        return new SkillArt.Picture(w, h, p);
    }

    static SkillArt.Picture circle(int n) {
        int[] p = new int[n * n];
        double r = n / 2.0;

        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                double d = Math.hypot(x + 0.5 - r, y + 0.5 - r);
                double a = Math.max(0.0, Math.min(1.0, r - d + 0.5));
                p[y * n + x] = (int)Math.round(a * 255.0) << 24 | 16777215;
            }
        }

        return new SkillArt.Picture(n, n, p);
    }

    static boolean[] mask32(SkillArt.Picture toward) {
        boolean[] m = new boolean[1024];

        for (int j = 0; j < 32; j++) {
            for (int k = 0; k < 32; k++) {
                m[j * 32 + k] = toward.p()[j * toward.h() / 32 * toward.w() + k * toward.w() / 32] >>> 24 > 127;
            }
        }

        return m;
    }

    @ClientOnly
    record Picture(int w, int h, int[] p) {
    }

    @ClientOnly
    record Texture(int id, float floor) {
    }
}
