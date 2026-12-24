/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.skills;

import net.donila.friend.platform.ClientOnly;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.donila.friend.McFriend;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderEffect;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.TextureUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Matrix4f;
import org.lwjgl.opengl.GL30;

@ClientOnly
final class SkillArt
implements AutoCloseable {
    private final List<Integer> my = new ArrayList<Integer>();
    private final Map<String, Texture> texture3 = new HashMap<String, Texture>();
    private final Map<String, Picture> picture3 = new HashMap<String, Picture>();
    private static final double SCYTHE = Math.cos(0.17453292);
    private static final double SYNC = Math.sin(0.17453292);

    SkillArt() {
    }

    Picture picture2(Identifier where) {
        String key = where.toString();
        if (this.picture3.containsKey(key)) {
            return this.picture3.get(key);
        }
        Picture toward = null;
        try {
            Resource r = MinecraftClient.getInstance().getResourceManager().getResource(where);
            if (r != null) {
                try (InputStream in = r.getInputStream();
                     NativeImage im = NativeImage.read((InputStream)in);){
                    int w = im.getWidth();
                    int h = im.getHeight();
                    int[] p = new int[w * h];
                    for (int y = 0; y < h; ++y) {
                        for (int x = 0; x < w; ++x) {
                            int c = im.getPixelColor(x, y);
                            p[y * w + x] = c & 0xFF00FF00 | (c & 0xFF) << 16 | c >>> 16 & 0xFF;
                        }
                    }
                    toward = new Picture(w, h, p);
                }
            }
        }
        catch (IOException trouble) {
            toward = null;
        }
        this.picture3.put(key, toward);
        return toward;
    }

    Texture texture2(String key, Picture toward, int large, int floor, boolean smooth) {
        Texture tr = this.texture3.get(key);
        if (tr == null && toward != null) {
            tr = this.newName(toward, large, floor, smooth);
            this.texture3.put(key, tr);
        }
        return tr;
    }

    Texture newName(Picture toward, int large, int floor, boolean smooth) {
        int id = TextureUtil.generateId();
        this.my.add(id);
        int w = toward.w() * large + 2 * floor;
        int h = toward.h() * large + 2 * floor;
        TextureUtil.allocate((int)id, (int)(smooth ? SkillArt.levelN(Math.min(w, h)) : 0), (int)w, (int)h);
        this.flood(id, toward, large, floor, smooth);
        return new Texture(id, (float)floor / (float)(toward.w() * large));
    }

    private static int levelN(int n) {
        int k = 0;
        while (n >> k + 1 > 0) {
            ++k;
        }
        return k;
    }

    void flood(Texture tr, Picture toward, int large, int floor, boolean smooth) {
        GlStateManager.bindTexture((int)tr.id());
        this.flood(tr.id(), toward, large, floor, smooth);
    }

    private void flood(int id, Picture toward, int large, int floor, boolean smooth) {
        int w = toward.w() * large + 2 * floor;
        int h = toward.h() * large + 2 * floor;
        try (NativeImage im = new NativeImage(w, h, true);){
            for (int y = 0; y < toward.h(); ++y) {
                for (int x = 0; x < toward.w(); ++x) {
                    int c = toward.p()[y * toward.w() + x];
                    int a = c >>> 24;
                    if (a == 0) continue;
                    int r = (c >> 16 & 0xFF) * a / 255;
                    int g = (c >> 8 & 0xFF) * a / 255;
                    int b = (c & 0xFF) * a / 255;
                    int abgr = a << 24 | b << 16 | g << 8 | r;
                    for (int j = 0; j < large; ++j) {
                        for (int i = 0; i < large; ++i) {
                            im.setPixelColor(floor + x * large + i, floor + y * large + j, abgr);
                        }
                    }
                }
            }
            im.upload(0, 0, 0, 0, 0, w, h, smooth, true, smooth, false);
        }
        if (smooth) {
            GL30.glGenerateMipmap((int)3553);
        }
    }

    static void quad(Matrix4f m, Texture tr, float x0, float y0, float x1, float y1, float r, float g, float b, float a, boolean stackUp) {
        SkillArt.quad(m, tr, x0, y0, x1, y1, r, g, b, a, stackUp ? 1 : 0);
    }

    static void quadMultiply(Matrix4f m, Texture tr, float x0, float y0, float x1, float y1) {
        SkillArt.quad(m, tr, x0, y0, x1, y1, 1.0f, 1.0f, 1.0f, 1.0f, 2);
    }

    private static void quad(Matrix4f m, Texture tr, float x0, float y0, float x1, float y1, float r, float g, float b, float a, int mix) {
        float pX = (x1 - x0) * tr.floor();
        float pY = (y1 - y0) * tr.floor();
        x0 -= pX;
        x1 += pX;
        y0 -= pY;
        y1 += pY;
        RenderSystem.enableTexture();
        GlStateManager.bindTexture((int)tr.id());
        RenderSystem.enableBlend();
        if (mix == 1) {
            RenderSystem.blendFunc((GlStateManager.SrcFactor)GlStateManager.SrcFactor.ONE, (GlStateManager.DstFactor)GlStateManager.DstFactor.ONE);
        } else if (mix == 2) {
            RenderSystem.blendFuncSeparate((GlStateManager.SrcFactor)GlStateManager.SrcFactor.DST_COLOR, (GlStateManager.DstFactor)GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA, (GlStateManager.SrcFactor)GlStateManager.SrcFactor.ZERO, (GlStateManager.DstFactor)GlStateManager.DstFactor.ONE);
        } else {
            RenderSystem.blendFunc((GlStateManager.SrcFactor)GlStateManager.SrcFactor.ONE, (GlStateManager.DstFactor)GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA);
        }
        BufferBuilder bb = Tessellator.getInstance().getBuffer();
        bb.begin(7, VertexFormats.POSITION_TEXTURE_COLOR);
        bb.vertex(m, x0, y0, 0.0f).texture(0.0f, 0.0f).color(r, g, b, a).next();
        bb.vertex(m, x0, y1, 0.0f).texture(0.0f, 1.0f).color(r, g, b, a).next();
        bb.vertex(m, x1, y1, 0.0f).texture(1.0f, 1.0f).color(r, g, b, a).next();
        bb.vertex(m, x1, y0, 0.0f).texture(1.0f, 0.0f).color(r, g, b, a).next();
        bb.end();
        BufferRenderer.draw(bb);
        RenderSystem.defaultBlendFunc();
    }

    static Identifier spriteTexture2(Identifier sprite) {
        return new Identifier(sprite.getNamespace(), "textures/gui/sprites/" + sprite.getPath() + ".png");
    }

    static void sprite(MatrixStack g, Identifier sprite, int x, int y, int w, int h) {
        Identifier tex = SkillArt.spriteTexture2(sprite);
        MinecraftClient mc = MinecraftClient.getInstance();
        AbstractTexture t = mc.getTextureManager().getTexture(tex);
        int tw = 256;
        int th = 256;
        if (t instanceof NativeImageBackedTexture) {
            NativeImage im = ((NativeImageBackedTexture)t).getImage();
            if (im != null) {
                tw = im.getWidth();
                th = im.getHeight();
            }
        }
        RenderSystem.enableTexture();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        mc.getTextureManager().bindTexture(tex);
        DrawableHelper.drawTexture(g, x, y, w, h, 0.0f, 0.0f, tw, th, tw, th);
    }

    static void lock(MatrixStack g, Identifier sprite, int x, int y, int u, int v) {
        Identifier tex = SkillArt.spriteTexture2(sprite);
        MinecraftClient mc = MinecraftClient.getInstance();
        RenderSystem.enableTexture();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        mc.getTextureManager().bindTexture(tex);
        DrawableHelper.drawTexture(g, x, y, 0, (float)u, (float)v, 2, 2, 10, 14);
    }

    private static ShaderEffect blur;

    static void blur(MinecraftClient mc, float delta) {
        try {
            if (blur == null) {
                blur = new ShaderEffect(mc.getTextureManager(), mc.getResourceManager(), mc.getFramebuffer(), new Identifier("shaders/post/blur.json"));
            }
            blur.setupDimensions(mc.getWindow().getFramebufferWidth(), mc.getWindow().getFramebufferHeight());
            blur.render(delta);
        }
        catch (Exception trouble) {
        }
    }

    static Picture dimmer(Picture toward, double k, double grayness) {
        int[] p = new int[toward.p().length];
        for (int i = 0; i < p.length; ++i) {
            int c = toward.p()[i];
            int r = c >> 16 & 0xFF;
            int g = c >> 8 & 0xFF;
            int b = c & 0xFF;
            double m = (double)(r + g + b) / 3.0;
            p[i] = c & 0xFF000000 | (int)(((double)r + (m - (double)r) * grayness) * k) << 16 | (int)(((double)g + (m - (double)g) * grayness) * k) << 8 | (int)(((double)b + (m - (double)b) * grayness) * k);
        }
        return new Picture(toward.w(), toward.h(), p);
    }

    static Picture white2(Picture toward) {
        int[] p = new int[toward.p().length];
        for (int i = 0; i < p.length; ++i) {
            p[i] = toward.p()[i] & 0xFF000000 | 0xFFFFFF;
        }
        return new Picture(toward.w(), toward.h(), p);
    }

    @Override
    public void close() {
        for (int id : this.my) {
            TextureUtil.deleteId((int)id);
        }
        this.my.clear();
        this.texture3.clear();
        this.picture3.clear();
    }

    static int[] underReadyShine(Picture tr) {
        int[] out = new int[tr.w() * tr.h()];
        for (int i = 0; i < out.length; ++i) {
            int c = tr.p()[i];
            int r = (int)(Math.pow((double)(c >> 16 & 0xFF) * 0.75, 2.0) / 255.0);
            int g = (int)(Math.pow((double)(c >> 8 & 0xFF) * 0.75, 2.0) / 255.0);
            int b = (int)(Math.pow((double)(c & 0xFF) * 0.75, 2.0) / 255.0);
            out[i] = 0xFF000000 | r << 16 | g << 8 | b;
        }
        return out;
    }

    static void shine(int[] texture2, int T, boolean[] mask, float[] color2, long now, int[] out) {
        long l = now * 4L;
        double ox = (double)(-T) * ((double)(l % 110000L) / 110000.0);
        double oy = (double)T * ((double)(l % 30000L) / 30000.0);
        int i = 0;
        for (int j = 0; j < 32; ++j) {
            int k = 0;
            while (k < 32) {
                if (!mask[i]) {
                    out[i] = 0;
                } else {
                    double px = ((double)k + 0.5) / 2.0;
                    double py = ((double)j + 0.5) / 2.0;
                    double u = SCYTHE * px - SYNC * py + ox - 0.5;
                    double v = SYNC * px + SCYTHE * py + oy - 0.5;
                    int u0 = (int)Math.floor(u);
                    int v0 = (int)Math.floor(v);
                    double fu = u - (double)u0;
                    double fv = v - (double)v0;
                    int x0 = Math.floorMod(u0, T);
                    int y0 = Math.floorMod(v0, T);
                    int x1 = (x0 + 1) % T;
                    int y1 = (y0 + 1) % T;
                    int[] toward = new int[3];
                    int c = 0;
                    int shift = 16;
                    while (c < 3) {
                        double a = texture2[y0 * T + x0] >> shift & 0xFF;
                        double b1 = texture2[y0 * T + x1] >> shift & 0xFF;
                        double c1 = texture2[y1 * T + x0] >> shift & 0xFF;
                        double d1 = texture2[y1 * T + x1] >> shift & 0xFF;
                        toward[c] = SkillArt.byteName((a * (1.0 - fu) + b1 * fu) * (1.0 - fv) + (c1 * (1.0 - fu) + d1 * fu) * fv);
                        ++c;
                        shift -= 8;
                    }
                    if (color2 != null) {
                        double y = (double)(toward[0] + toward[1] + toward[2]) / 3.0;
                        for (int c2 = 0; c2 < 3; ++c2) {
                            toward[c2] = SkillArt.byteName(y * (double)color2[c2]);
                        }
                    }
                    out[i] = 0xFF000000 | toward[0] << 16 | toward[1] << 8 | toward[2];
                }
                ++k;
                ++i;
            }
        }
    }

    private static int byteName(double v) {
        return (int)Math.max(0.0, Math.min(255.0, Math.rint(v)));
    }

    static Picture cracks(Picture icon, Picture stage) {
        int w = icon.w();
        int h = icon.h();
        int[] p = new int[w * h];
        for (int y = 0; y < h; ++y) {
            for (int x = 0; x < w; ++x) {
                int c = icon.p()[y * w + x];
                int a = c >>> 24;
                if (a == 0) continue;
                int t = stage.p()[y * stage.h() / h * stage.w() + x * stage.w() / w];
                double ta = (double)(t >>> 24) / 255.0 * 0.9;
                int r = (int)Math.round((double)(t >> 16 & 0xFF) * ta + (double)(c >> 16 & 0xFF) * (1.0 - ta));
                int g = (int)Math.round((double)(t >> 8 & 0xFF) * ta + (double)(c >> 8 & 0xFF) * (1.0 - ta));
                int b = (int)Math.round((double)(t & 0xFF) * ta + (double)(c & 0xFF) * (1.0 - ta));
                p[y * w + x] = a << 24 | r << 16 | g << 8 | b;
            }
        }
        return new Picture(w, h, p);
    }

    static Picture cracksCircle(Picture stage, Picture locket) {
        int w = locket.w();
        int h = locket.h();
        int[] p = new int[w * h];
        for (int y = 0; y < h; ++y) {
            for (int x = 0; x < w; ++x) {
                int t = stage.p()[y % stage.h() * stage.w() + x % stage.w()];
                int a = (t >>> 24) * (locket.p()[y * w + x] >>> 24) / 255;
                if (a == 0) continue;
                int r = Math.min(255, 2 * (t >> 16 & 0xFF));
                int g = Math.min(255, 2 * (t >> 8 & 0xFF));
                int b = Math.min(255, 2 * (t & 0xFF));
                p[y * w + x] = a << 24 | r << 16 | g << 8 | b;
            }
        }
        return new Picture(w, h, p);
    }

    static Picture circle(int n) {
        int[] p = new int[n * n];
        double r = (double)n / 2.0;
        for (int y = 0; y < n; ++y) {
            for (int x = 0; x < n; ++x) {
                double d = Math.hypot((double)x + 0.5 - r, (double)y + 0.5 - r);
                double a = Math.max(0.0, Math.min(1.0, r - d + 0.5));
                p[y * n + x] = (int)Math.round(a * 255.0) << 24 | 0xFFFFFF;
            }
        }
        return new Picture(n, n, p);
    }

    static boolean[] mask32(Picture toward) {
        boolean[] m = new boolean[1024];
        for (int j = 0; j < 32; ++j) {
            for (int k = 0; k < 32; ++k) {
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

