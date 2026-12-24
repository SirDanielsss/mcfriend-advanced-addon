/*
 * Decompiled with CFR 0.152.
 * Порт 1.21.1 -> 1.16.5 (yarn), сверено javap:
 * - ShaderProgram (1.17+) -> net.minecraft.client.gl.JsonEffectGlShader (1.16.5):
 *   getUniformOrDefault -> getUniformByNameOrDummy, addSampler -> bindSampler(String, IntSupplier),
 *   bind/unbind -> enable/disable, chunkOffset -> getUniformByName("ChunkOffset"),
 *   initializeUniforms -> ручная установка ModelViewMat/ProjMat/ScreenSize + GL-матрицы.
 *   Регистрация шейдера вынесена в fabric-обёртку (см. ОкноБориКлиент.register и поставитьШейдер).
 * - RenderSystem fixed-function: нет setShader, setProjectionMatrix, getModelViewStack, ShaderFog-методов;
 *   матрицы через matrixMode/pushMatrix/loadIdentity/multMatrix/popMatrix, туман через fogStart/fogEnd/fog.
 * - Tessellator/BufferBuilder 1.16.5: begin(int GLmode, VertexFormat), end() void, sortQuads(f,f,f),
 *   VertexBuffer(VertexFormat).upload(BufferBuilder).draw(Matrix4f, int); нет BuiltBuffer/BufferAllocator/VertexSorter.
 * - org.joml -> net.minecraft.util.math: perspective -> Matrix4f.viewboxMatrix(fovDeg,aspect,near,far),
 *   rotateX/rotateY -> Quaternion(Vec3f, deg, true), rotationYXZ -> hamiltonProduct.
 * - DiffuseLighting.disableForLevel(Matrix4f); ParticleManager.renderParticles(MatrixStack, Immediate, Lightmap, Camera, float).
 * - BlockPos.ofFloored -> new BlockPos(...); toCenterPos -> Vec3d.ofCenter; Random.create -> new Random.
 * - Biome.getPrecipitation() без аргумента (1.16.5); hasPrecipitation -> getPrecipitation() != NONE.
 * - FogShape.SPHERE (1.18+) -> линейный GL-туман + setupNvFogDistance (радиальный, если драйвер поддерживает).
 * - вДымке: покадровый fog-альфа-бленд шейдера не выражается в fixed-function — приближение линейным
 *   туманом fogEnd = 30*(1-доля) цветом фона (помечено как отклонение в отчёте).
 */
package net.donila.friend.client.okno;

import net.donila.friend.platform.ClientOnly;

import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.List;
import net.donila.friend.okno.BoryaWindowState;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.GlUniform;
import net.minecraft.client.gl.JsonEffectGlShader;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.VertexBuffer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.block.BlockModelRenderer;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import java.util.Random;
import net.minecraft.world.BlockRenderView;
import net.minecraft.world.BlockView;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.util.math.Matrix4f;
import net.minecraft.util.math.Quaternion;
import net.minecraft.util.math.Vec3f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

@ClientOnly
public final class BoryaCamera {
    static JsonEffectGlShader shader;
    static final float HALF_TURN = 40.0f;
    static final float TILT = 15.0f;
    static final float TILT_MIN = -10.0f;
    static final float TILT_MAX = 80.0f;
    static final float FAR = 4.2f;
    static final float OVERVIEW = 50.0f;
    static final float FOG_OFF_FROM = 22.0f;
    static final float FOG_TO = 30.0f;
    static final float CUTOUT = 1.25f;
    static final float CUTOUT_NOT_ON_THE_WAY = 0.45f;
    static final float CUTOUT_HIGHER_FEET = 1.05f;
    static final float[] GROUND;
    static final float GLOW = 0.25f;
    static final int LIGHT_N_BORYA = 11;
    static final int LIGHT_N_THING = 9;
    static final int LIGHT_N_BEING = 9;
    private static final Identifier RAIN;
    private static final Identifier SNOW;
    static final int PRECIPITATION_AROUND = 10;
    private static final float[] TRICKLE_X;
    private static final float[] TRICKLE_Z;
    static final long BUILDING_NS = 5000000L;
    static final float MOUSE_ASIDE = 240.0f;
    static final float MOUSE_UP = 120.0f;
    private static final float HAIL = (float)Math.PI / 180;
    private static final Long2ObjectOpenHashMap<Grid> GRID;
    private static Framebuffer picture2;
    private static Framebuffer mask;
    private static float base;
    private static float pullsAside;
    private static float pullsUp;
    private static boolean pulls;
    private static long was;
    private static float sky;
    private static float waterTick;
    private static float waterOffFrom;
    private static float waterTo;
    static final float WATER_OFF_FROM = -8.0f;
    static final float WATER_TO = 96.0f;
    private static final ParticleCamera CAMERA_PARTICLE;

    private BoryaCamera() {
    }

    /*
     * Точка входа для fabric-обёртки: в 1.16.5 нет CoreShaderRegistrationCallback/SPI-хука шейдеров.
     * Обёртка создаёт new JsonEffectGlShader(resourceManager, "okno_mir") и зовёт этот сеттер.
     */
    public static void setDown2Shader(JsonEffectGlShader program) {
        shader = program;
    }

    static boolean may() {
        return shader != null;
    }

    static void take2() {
        pulls = true;
    }

    static void pulls2(double alongWidth, double alongHeight) {
        pullsAside += (float)(alongWidth * 240.0);
        pullsUp = MathHelper.clamp((float)(pullsUp + (float)(alongHeight * 120.0)), -25.0f, 65.0f);
    }

    static void release2() {
        pulls = false;
    }

    static void closes2() {
        for (Grid with : GRID.values()) {
            BoryaCamera.freed(with);
        }
        GRID.clear();
        WorldCopy.HE.cleared.clear();
        if (picture2 != null) {
            picture2.delete();
            picture2 = null;
        }
        if (mask != null) {
            mask.delete();
            mask = null;
        }
        base = Float.NaN;
        sky = Float.NaN;
        waterTick = 0.0f;
        waterTo = 0.0f;
        waterOffFrom = 0.0f;
        pullsAside = 0.0f;
        pullsUp = 0.0f;
        pulls = false;
        was = 0L;
    }

    private static void freed(Grid with) {
        for (VertexBuffer vb : with.layer()) {
            if (vb == null) continue;
            vb.close();
        }
    }

    static void drawPic(MatrixStack g, LivingEntity whomGen, int x1, int y1, int x2, int y2, float share2) {
        float[] background;
        MinecraftClient game = MinecraftClient.getInstance();
        int w = x2 - x1;
        int h = y2 - y1;
        if (w <= 0 || h <= 0 || shader == null) {
            return;
        }
        long now2 = Util.getMeasuringTimeMs();
        float dt = was == 0L ? 0.0f : Math.min(0.1f, (float)(now2 - was) / 1000.0f);
        was = now2;
        Vec3d he = new Vec3d(MathHelper.lerp(share2, whomGen.prevX, whomGen.getX()), MathHelper.lerp(share2, whomGen.prevY, whomGen.getY()), MathHelper.lerp(share2, whomGen.prevZ, whomGen.getZ()));
        float goals2 = MathHelper.lerpAngleDegrees(share2, whomGen.prevBodyYaw, whomGen.bodyYaw) + 180.0f - 40.0f;
        float f = base = Float.isNaN(base) ? goals2 : base + MathHelper.wrapDegrees(goals2 - base) * (1.0f - (float)Math.exp(-dt / 0.5f));
        if (!pulls) {
            float melts = (float)Math.exp(-dt / 0.25f);
            pullsAside *= melts;
            pullsUp *= melts;
        }
        float turns = base + pullsAside;
        float tilt = MathHelper.clamp(15.0f + pullsUp, -10.0f, 80.0f);
        Vec3d middle = he.add(0.0, (double)(whomGen.getHeight() * 0.55f), 0.0);
        Vec3d camera = middle.subtract(Vec3d.fromPolar(tilt, turns).multiply(4.2f));
        BoryaCamera.building3(camera);
        BoryaWindowState with = BoryaWindowScreen.state;
        float sun = with == null ? 0.0f : with.sun();
        float rain = with == null ? 0.0f : with.rain();
        float storm = with == null ? 0.0f : with.storm();
        WorldCopy world3 = WorldCopy.HE;
        int aboveHead = world3.getLightLevel(LightType.SKY, new BlockPos(he.x, he.y + (double)whomGen.getStandingEyeHeight(), he.z));
        sky = Float.isNaN(sky) ? (float)aboveHead : sky + ((float)aboveHead - sky) * (1.0f - (float)Math.exp(-dt / 0.6f));
        float[] water = BoryaCamera.water(world3, camera, dt);
        float[] fArray = background = water != null ? water : BoryaCamera.background(world3, he, sun, rain, storm, sky / 15.0f);
        if (picture2 == null) {
            picture2 = new Framebuffer(w, h, true, MinecraftClient.IS_SYSTEM_MAC);
            mask = new Framebuffer(w, h, false, MinecraftClient.IS_SYSTEM_MAC);
        } else if (BoryaCamera.picture2.textureWidth != w || BoryaCamera.picture2.textureHeight != h) {
            picture2.resize(w, h, MinecraftClient.IS_SYSTEM_MAC);
            mask.resize(w, h, MinecraftClient.IS_SYSTEM_MAC);
        }
        picture2.setClearColor(background[0], background[1], background[2], 1.0f);
        picture2.clear(MinecraftClient.IS_SYSTEM_MAC);
        picture2.beginWrite(true);
        Matrix4f projection = Matrix4f.viewboxMatrix(OVERVIEW, (float)w / (float)h, 0.05f, 128.0f);
        Matrix4f kind = new Matrix4f();
        kind.multiply(new Quaternion(Vec3f.POSITIVE_X, tilt, true));
        kind.multiply(new Quaternion(Vec3f.POSITIVE_Y, turns + 180.0f, true));
        BoryaCamera.world3(game, projection, kind, camera, middle, he, background, sun, rain, storm, w, h);
        BoryaCamera.thingAndBorya(game, whomGen, projection, kind, camera, middle, he, share2, turns, tilt, background);
        BoryaCamera.opacity(game, projection, kind, camera);
        BoryaCamera.particle(game, projection, kind, camera, turns, tilt, share2, background);
        game.getFramebuffer().beginWrite(true);
        BoryaCamera.insert(g, game, x1, y1, x2, y2);
    }

    private static float[] background(WorldCopy world3, Vec3d he, float sun, float rain, float storm, float opens) {
        float k;
        float grey;
        Biome place3 = world3.place3(MathHelper.floor(he.x), MathHelper.floor(he.y), MathHelper.floor(he.z));
        int color2 = place3 != null ? place3.getSkyColor() : 7907327;
        float yar = 0.18f + 0.82f * MathHelper.clamp(MathHelper.cos(sun * ((float)Math.PI * 2)) * 2.0f + 0.5f, 0.0f, 1.0f);
        float r = (float)(color2 >> 16 & 0xFF) / 255.0f * yar;
        float g = (float)(color2 >> 8 & 0xFF) / 255.0f * yar;
        float b = (float)(color2 & 0xFF) / 255.0f * yar;
        if (rain > 0.0f) {
            grey = (r * 0.3f + g * 0.59f + b * 0.11f) * 0.6f;
            k = 1.0f - rain * 0.75f;
            r = r * k + grey * (1.0f - k);
            g = g * k + grey * (1.0f - k);
            b = b * k + grey * (1.0f - k);
        }
        if (storm > 0.0f) {
            grey = (r * 0.3f + g * 0.59f + b * 0.11f) * 0.2f;
            k = 1.0f - storm * 0.75f;
            r = r * k + grey * (1.0f - k);
            g = g * k + grey * (1.0f - k);
            b = b * k + grey * (1.0f - k);
        }
        float cave = 0.035f;
        return new float[]{MathHelper.lerp(opens, cave, r), MathHelper.lerp(opens, cave, g), MathHelper.lerp(opens, cave * 1.25f, b)};
    }

    private static float[] water(WorldCopy world3, Vec3d camera, float dt) {
        BlockPos where = new BlockPos(camera);
        FluidState in = world3.getFluidState(where);
        boolean inWater = in.isIn(FluidTags.WATER) && camera.y < (double)((float)where.getY() + in.getHeight((BlockView)world3, where));
        float tick2 = dt * 20.0f;
        float f = waterTick = inWater ? Math.min(600.0f, waterTick + tick2) : Math.max(0.0f, waterTick - 10.0f * tick2);
        if (!inWater) {
            waterTo = 0.0f;
            waterOffFrom = 0.0f;
            return null;
        }
        float vision = waterTick >= 600.0f ? 1.0f : MathHelper.clamp(waterTick / 100.0f, 0.0f, 1.0f) * 0.6f + (waterTick < 100.0f ? 0.0f : MathHelper.clamp((waterTick - 100.0f) / 500.0f, 0.0f, 1.0f)) * 0.39999998f;
        waterOffFrom = -8.0f;
        waterTo = 96.0f * Math.max(0.25f, vision);
        Biome place3 = world3.place3(where.getX(), where.getY(), where.getZ());
        int color2 = place3 != null ? place3.getWaterFogColor() : 329011;
        float r = (float)(color2 >> 16 & 0xFF) / 255.0f;
        float g = (float)(color2 >> 8 & 0xFF) / 255.0f;
        float b = (float)(color2 & 0xFF) / 255.0f;
        if (r > 0.0f && g > 0.0f && b > 0.0f) {
            float w = Math.min(1.0f / r, Math.min(1.0f / g, 1.0f / b));
            r = r * (1.0f - vision) + r * w * vision;
            g = g * (1.0f - vision) + g * w * vision;
            b = b * (1.0f - vision) + b * w * vision;
        }
        return new float[]{r, g, b};
    }

    private static float waterShare(double offFromCamera) {
        return waterTo > waterOffFrom ? (float)BoryaCamera.heldDown((offFromCamera - (double)waterOffFrom) / (double)(waterTo - waterOffFrom), 0.0, 1.0) : 0.0f;
    }

    private static void building3(Vec3d camera) {
        WorldCopy world3 = WorldCopy.HE;
        for (long where : world3.cleared.toLongArray()) {
            Grid with = (Grid)GRID.remove(where);
            if (with == null) continue;
            BoryaCamera.freed(with);
        }
        world3.cleared.clear();
        long began = System.nanoTime();
        while (!world3.dirty.isEmpty() && System.nanoTime() - began < 5000000L) {
            Grid newName;
            long where = BoryaCamera.nearest2(world3.dirty, camera);
            world3.dirty.remove(where);
            Grid old = (Grid)GRID.remove(where);
            if (old != null) {
                BoryaCamera.freed(old);
            }
            if ((newName = BoryaCamera.building(world3, where, camera)) == null) continue;
            GRID.put(where, newName);
        }
    }

    private static long nearest2(LongOpenHashSet which, Vec3d camera) {
        long best2 = 0L;
        double nearest = Double.MAX_VALUE;
        LongIterator it = which.iterator();
        while (it.hasNext()) {
            double dz;
            double dy;
            long where = it.nextLong();
            double dx = (double)(ChunkSectionPos.getBlockCoord(ChunkSectionPos.unpackX(where)) + 8) - camera.x;
            double d = dx * dx + (dy = (double)(ChunkSectionPos.getBlockCoord(ChunkSectionPos.unpackY(where)) + 8) - camera.y) * dy + (dz = (double)(ChunkSectionPos.getBlockCoord(ChunkSectionPos.unpackZ(where)) + 8) - camera.z) * dz;
            if (!(d < nearest)) continue;
            nearest = d;
            best2 = where;
        }
        return best2;
    }

    /*
     * 1.16.5: BufferBuilder сам владеет памятью (нет BufferAllocator); begin(int, VertexFormat);
     * sortQuads(f,f,f) до end(); end() void; VertexBuffer(VertexFormat).upload(BufferBuilder).
     * Пустой слой даёт VertexBuffer с 0 вершин (draw — no-op), в 1.21 endNullable возвращал null.
     */
    private static Grid building(WorldCopy world3, long where, Vec3d camera) {
        ChunkSection section = world3.section(where);
        if (section == null || section.isEmpty()) {
            return null;
        }
        MinecraftClient game = MinecraftClient.getInstance();
        BlockRenderManager block2 = game.getBlockRenderManager();
        List<RenderLayer> layer = RenderLayer.getBlockLayers();
        BufferBuilder[] build = new BufferBuilder[layer.size()];
        MatrixStack pose = new MatrixStack();
        Random caseName = new Random();
        int ox = ChunkSectionPos.getBlockCoord(ChunkSectionPos.unpackX(where));
        int oy = ChunkSectionPos.getBlockCoord(ChunkSectionPos.unpackY(where));
        int oz = ChunkSectionPos.getBlockCoord(ChunkSectionPos.unpackZ(where));
        BlockPos.Mutable p = new BlockPos.Mutable();
        ArrayList<BlockEntity> thing = new ArrayList<BlockEntity>();
        BlockModelRenderer.enableBrightnessCache();
        try {
            for (int y = 0; y < 16; ++y) {
                for (int z = 0; z < 16; ++z) {
                    for (int x = 0; x < 16; ++x) {
                        BlockEntity thing2;
                        BlockRenderType form;
                        BlockState block = section.getBlockState(x, y, z);
                        if (block.isAir()) continue;
                        p.set(ox + x, oy + y, oz + z);
                        FluidState water = block.getFluidState();
                        if (!water.isEmpty()) {
                            int i2 = BoryaCamera.layer2(layer, RenderLayers.getFluidLayer(water));
                            block2.renderFluid(p, (BlockRenderView)world3, (VertexConsumer)BoryaCamera.building2(build, i2, layer), water);
                        }
                        if ((form = block.getRenderType()) == BlockRenderType.MODEL) {
                            int layerBlock = BoryaCamera.layer2(layer, RenderLayers.getBlockLayer(block));
                            pose.push();
                            pose.translate((float)x, (float)y, (float)z);
                            block2.renderBlock(block, p, (BlockRenderView)world3, pose, (VertexConsumer)BoryaCamera.building2(build, layerBlock, layer), true, caseName);
                            pose.pop();
                            continue;
                        }
                        if (form != BlockRenderType.ENTITYBLOCK_ANIMATED || !(block.getBlock() instanceof BlockEntityProvider) || (thing2 = ((BlockEntityProvider)block.getBlock()).createBlockEntity((BlockView)world3)) == null) continue;
                        thing2.setLocation((World)game.world, p.toImmutable());
                        thing.add(thing2);
                    }
                }
            }
        }
        finally {
            BlockModelRenderer.disableBrightnessCache();
        }
        VertexBuffer[] ready = new VertexBuffer[layer.size()];
        for (int i = 0; i < layer.size(); ++i) {
            if (build[i] == null) continue;
            if (layer.get(i) == RenderLayer.getTranslucent()) {
                build[i].sortQuads((float)(camera.x - (double)ox), (float)(camera.y - (double)oy), (float)(camera.z - (double)oz));
            }
            build[i].end();
            VertexBuffer vb = new VertexBuffer(VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL);
            vb.bind();
            vb.upload(build[i]);
            ready[i] = vb;
        }
        VertexBuffer.unbind();
        return new Grid(ready, thing);
    }

    private static BufferBuilder building2(BufferBuilder[] build, int i, List<RenderLayer> layer) {
        if (build[i] == null) {
            build[i] = new BufferBuilder(layer.get(i).getExpectedBufferSize());
            build[i].begin(GL11.GL_QUADS, VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL);
        }
        return build[i];
    }

    private static int layer2(List<RenderLayer> layer, RenderLayer which2) {
        int i = layer.indexOf(which2);
        return i < 0 ? 0 : i;
    }

    /*
     * 1.16.5 fixed-function: проекция/вид ставятся в GL-матрицы (шейдер может читать
     * gl_ModelViewProjectionMatrix) и дублируются в uniform ModelViewMat/ProjMat (стиль 1.21).
     * ChunkOffset остаётся uniform-ом (контракт шейдера okno_mir), vb.draw получает чистый вид.
     */
    private static void world3(MinecraftClient game, Matrix4f projection, Matrix4f kind, Vec3d camera, Vec3d middle, Vec3d he, float[] background, float sun, float rain, float storm, int w, int h) {
        int i;
        JsonEffectGlShader sh = shader;
        List<RenderLayer> layer = RenderLayer.getBlockLayers();
        float d3 = 1.0f - MathHelper.clamp(1.0f - (MathHelper.cos(sun * ((float)Math.PI * 2)) * 2.0f + 0.2f), 0.0f, 1.0f);
        d3 *= 1.0f - rain * 5.0f / 16.0f;
        float darkness = (d3 *= 1.0f - storm * 5.0f / 16.0f) * 0.8f + 0.2f;
        float shade = MathHelper.lerp(0.35f, darkness, 1.0f);
        Vec3d toward = middle.subtract(camera);
        sh.getUniformByNameOrDummy("SkyFactor").set(darkness * 0.95f + 0.05f);
        sh.getUniformByNameOrDummy("SkyTint").set(shade, shade, 1.0f);
        sh.getUniformByNameOrDummy("Gamma").set(1.0f);
        sh.getUniformByNameOrDummy("Lift").set(0.25f);
        sh.getUniformByNameOrDummy("CutTo").set((float)toward.x, (float)toward.y, (float)toward.z);
        sh.getUniformByNameOrDummy("CutRadius").set(1.25f);
        sh.getUniformByNameOrDummy("CutEnd").set(1.0f - 0.45f / (float)toward.length());
        sh.getUniformByNameOrDummy("CutFeet").set((float)(he.y - camera.y) + 1.05f);
        sh.getUniformByNameOrDummy("CapTint").set(GROUND[0], GROUND[1], GROUND[2], 1.0f);
        sh.getUniformByNameOrDummy("MaskSize").set((float)w, (float)h);
        sh.getUniformByNameOrDummy("FogCenter").set((float)(he.x - camera.x), (float)(middle.y - camera.y), (float)(he.z - camera.z));
        sh.getUniformByNameOrDummy("FogFrom").set(22.0f);
        sh.getUniformByNameOrDummy("FogTo").set(30.0f);
        sh.getUniformByNameOrDummy("FogTint").set(background[0], background[1], background[2], 1.0f);
        sh.getUniformByNameOrDummy("WaterFrom").set(waterOffFrom);
        sh.getUniformByNameOrDummy("WaterTo").set(waterTo);
        RenderSystem.enableTexture();
        RenderSystem.activeTexture(GL13.GL_TEXTURE0);
        int atlas = game.getTextureManager().getTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE).getGlId();
        RenderSystem.bindTexture(atlas);
        sh.bindSampler("DiffuseSampler", () -> atlas);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        mask.setClearColor(0.0f, 0.0f, 0.0f, 0.0f);
        mask.clear(MinecraftClient.IS_SYSTEM_MAC);
        mask.beginWrite(true);
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.matrixMode(GL11.GL_PROJECTION);
        RenderSystem.pushMatrix();
        RenderSystem.loadIdentity();
        RenderSystem.multMatrix(projection);
        RenderSystem.matrixMode(GL11.GL_MODELVIEW);
        RenderSystem.pushMatrix();
        RenderSystem.loadIdentity();
        RenderSystem.multMatrix(kind);
        for (i = 0; i < layer.size(); ++i) {
            if (BoryaCamera.through(layer.get(i))) continue;
            BoryaCamera.sketch(game, sh, layer, i, 1.0f, atlas, projection, kind, camera);
        }
        picture2.beginWrite(true);
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(515);
        RenderSystem.depthMask(true);
        GL11.glCullFace(1028);
        BoryaCamera.sketch(game, sh, layer, layer.indexOf(RenderLayer.getSolid()), 2.0f, mask.getColorAttachment(), projection, kind, camera);
        GL11.glCullFace(1029);
        RenderSystem.disableBlend();
        for (i = 0; i < layer.size(); ++i) {
            if (BoryaCamera.through(layer.get(i))) continue;
            BoryaCamera.sketch(game, sh, layer, i, 0.0f, atlas, projection, kind, camera);
        }
        VertexBuffer.unbind();
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.matrixMode(GL11.GL_PROJECTION);
        RenderSystem.popMatrix();
        RenderSystem.matrixMode(GL11.GL_MODELVIEW);
        RenderSystem.popMatrix();
    }

    private static void particle(MinecraftClient game, Matrix4f projection, Matrix4f kind, Vec3d camera, float turns, float tilt, float share2, float[] background) {
        if (game.world == null) {
            return;
        }
        picture2.beginWrite(true);
        RenderSystem.matrixMode(GL11.GL_PROJECTION);
        RenderSystem.pushMatrix();
        RenderSystem.loadIdentity();
        RenderSystem.multMatrix(projection);
        RenderSystem.matrixMode(GL11.GL_MODELVIEW);
        RenderSystem.pushMatrix();
        RenderSystem.loadIdentity();
        RenderSystem.multMatrix(kind);
        RenderSystem.setupNvFogDistance();
        RenderSystem.enableFog();
        RenderSystem.fogMode(GL11.GL_LINEAR);
        RenderSystem.fogStart(waterTo > waterOffFrom ? waterOffFrom : 26.2f);
        RenderSystem.fogEnd(waterTo > waterOffFrom ? Math.min(waterTo, 34.2f) : 34.2f);
        RenderSystem.fog(GL11.GL_FOG_COLOR, background[0], background[1], background[2], 1.0f);
        RenderSystem.enableDepthTest();
        CAMERA_PARTICLE.setDown2(camera, turns, tilt);
        try {
            MatrixStack pose = new MatrixStack();
            pose.multiply(CAMERA_PARTICLE.getRotation());
            VertexConsumerProvider.Immediate buffer = game.getBufferBuilders().getEntityVertexConsumers();
            game.particleManager.renderParticles(pose, buffer, game.gameRenderer.getLightmapTextureManager(), CAMERA_PARTICLE, share2);
            buffer.draw();
        }
        finally {
            RenderSystem.matrixMode(GL11.GL_PROJECTION);
            RenderSystem.popMatrix();
            RenderSystem.matrixMode(GL11.GL_MODELVIEW);
            RenderSystem.popMatrix();
            RenderSystem.disableFog();
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.depthMask(true);
        }
    }

    private static void opacity(MinecraftClient game, Matrix4f projection, Matrix4f kind, Vec3d camera) {
        JsonEffectGlShader sh = shader;
        List<RenderLayer> layer = RenderLayer.getBlockLayers();
        picture2.beginWrite(true);
        RenderSystem.enableTexture();
        RenderSystem.activeTexture(GL13.GL_TEXTURE0);
        int atlas = game.getTextureManager().getTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE).getGlId();
        RenderSystem.bindTexture(atlas);
        sh.bindSampler("DiffuseSampler", () -> atlas);
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(515);
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(770, 771, 1, 771);
        sh.getUniformByNameOrDummy("CutRadius").set(0.0f);
        RenderSystem.matrixMode(GL11.GL_PROJECTION);
        RenderSystem.pushMatrix();
        RenderSystem.loadIdentity();
        RenderSystem.multMatrix(projection);
        RenderSystem.matrixMode(GL11.GL_MODELVIEW);
        RenderSystem.pushMatrix();
        RenderSystem.loadIdentity();
        RenderSystem.multMatrix(kind);
        for (int i = 0; i < layer.size(); ++i) {
            if (!BoryaCamera.through(layer.get(i))) continue;
            BoryaCamera.sketch(game, sh, layer, i, 0.0f, atlas, projection, kind, camera);
        }
        sh.getUniformByNameOrDummy("CutRadius").set(1.25f);
        VertexBuffer.unbind();
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.matrixMode(GL11.GL_PROJECTION);
        RenderSystem.popMatrix();
        RenderSystem.matrixMode(GL11.GL_MODELVIEW);
        RenderSystem.popMatrix();
    }

    private static boolean through(RenderLayer layer2) {
        return layer2 == RenderLayer.getTranslucent() || layer2 == RenderLayer.getTripwire();
    }

    private static void sketch(MinecraftClient game, JsonEffectGlShader sh, List<RenderLayer> layer, int i, float mode2, int inMask, Matrix4f projection, Matrix4f kind, Vec3d camera) {
        if (i < 0) {
            return;
        }
        RenderLayer layer2 = layer.get(i);
        game.getTextureManager().getTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE).setFilter(false, layer2 != RenderLayer.getCutout());
        sh.getUniformByNameOrDummy("ModelViewMat").set(kind);
        sh.getUniformByNameOrDummy("ProjMat").set(projection);
        sh.getUniformByNameOrDummy("ScreenSize").set((float)game.getWindow().getFramebufferWidth(), (float)game.getWindow().getFramebufferHeight());
        sh.getUniformByNameOrDummy("ColorModulator").set(1.0f, 1.0f, 1.0f, 1.0f);
        sh.getUniformByNameOrDummy("AlphaCut").set(layer2 == RenderLayer.getCutoutMipped() ? 0.5f : (layer2 == RenderLayer.getCutout() || layer2 == RenderLayer.getTripwire() ? 0.1f : 0.0f));
        sh.getUniformByNameOrDummy("Mode").set(mode2);
        sh.bindSampler("MaskSampler", () -> inMask);
        sh.enable();
        GlUniform shift = sh.getUniformByName("ChunkOffset");
        for (Long2ObjectMap.Entry<Grid> e : GRID.long2ObjectEntrySet()) {
            VertexBuffer vb = e.getValue().layer()[i];
            if (vb == null) continue;
            long where = e.getLongKey();
            if (shift != null) {
                shift.set((float)((double)ChunkSectionPos.getBlockCoord(ChunkSectionPos.unpackX(where)) - camera.x), (float)((double)ChunkSectionPos.getBlockCoord(ChunkSectionPos.unpackY(where)) - camera.y), (float)((double)ChunkSectionPos.getBlockCoord(ChunkSectionPos.unpackZ(where)) - camera.z));
                shift.upload();
            }
            vb.bind();
            VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL.startDrawing(0L);
            vb.draw(kind, GL11.GL_QUADS);
            VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL.endDrawing();
        }
        if (shift != null) {
            shift.set(0.0f, 0.0f, 0.0f);
        }
        sh.disable();
    }

    private static float haze(Vec3d tr, Vec3d camera, Vec3d he, Vec3d middle) {
        double dx = tr.x - (he.x - camera.x);
        double dy = tr.y - (middle.y - camera.y);
        double dz = tr.z - (he.z - camera.z);
        double d = Math.max(Math.sqrt(dx * dx + dz * dz), Math.abs(dy));
        double q = BoryaCamera.heldDown((d - 22.0) / 8.0, 0.0, 1.0);
        return Math.max((float)(q * q * (3.0 - 2.0 * q)), BoryaCamera.waterShare(tr.length()));
    }

    private static double heldDown(double x, double a, double b) {
        return Math.max(a, Math.min(b, x));
    }

    /*
     * Отклонение (fixed-function): шейдер 1.21 смешивал цвет сущности с туманом по alpha=доля.
     * GL-туман не умеет постоянный фактор; приближение: fogEnd = 30*(1-доля), цвет фона — чем дальше
     * и больше доля, тем сильнее сущность уходит в фон.
     */
    private static void inHaze(VertexConsumerProvider.Immediate buffer, float share2, float[] background, Runnable what) {
        if (share2 <= 0.001f) {
            what.run();
            buffer.draw();
            return;
        }
        RenderSystem.enableFog();
        RenderSystem.fogMode(GL11.GL_LINEAR);
        RenderSystem.fogStart(0.0f);
        RenderSystem.fogEnd(Math.max(0.001f, 30.0f * (1.0f - share2)));
        RenderSystem.fog(GL11.GL_FOG_COLOR, background[0], background[1], background[2], 1.0f);
        what.run();
        buffer.draw();
        RenderSystem.disableFog();
    }

    private static void thingAndBorya(MinecraftClient game, LivingEntity whomGen, Matrix4f projection, Matrix4f kind, Vec3d camera, Vec3d middle, Vec3d he, float share2, float turns, float tilt, float[] background) {
        RenderSystem.matrixMode(GL11.GL_PROJECTION);
        RenderSystem.pushMatrix();
        RenderSystem.loadIdentity();
        RenderSystem.multMatrix(projection);
        RenderSystem.matrixMode(GL11.GL_MODELVIEW);
        RenderSystem.pushMatrix();
        RenderSystem.loadIdentity();
        RenderSystem.multMatrix(kind);
        DiffuseLighting.disableForLevel(kind);
        VertexConsumerProvider.Immediate buffer = game.getBufferBuilders().getEntityVertexConsumers();
        MatrixStack pose = new MatrixStack();
        WorldCopy world3 = WorldCopy.HE;
        Vec3d toward = middle.subtract(camera);
        float feet = (float)(he.y - camera.y);
        BlockEntityRenderDispatcher drawsThing = BlockEntityRenderDispatcher.INSTANCE;
        for (Grid with : GRID.values()) {
            for (BlockEntity thing2 : with.thing()) {
                BlockEntityRenderer<BlockEntity> r2 = drawsThing.get(thing2);
                BlockPos p = thing2.getPos();
                float fog = BoryaCamera.haze(Vec3d.ofCenter(p).subtract(camera), camera, he, middle);
                if (r2 == null || fog >= 0.999f || BoryaCamera.cutout(Vec3d.ofCenter(p).subtract(camera), toward, feet)) continue;
                pose.push();
                pose.translate((double)p.getX() - camera.x, (double)p.getY() - camera.y, (double)p.getZ() - camera.z);
                BoryaCamera.inHaze(buffer, fog, background, () -> {
                    try {
                        r2.render(thing2, share2, pose, (VertexConsumerProvider)buffer, BoryaCamera.lightN(world3, p, 9), OverlayTexture.DEFAULT_UV);
                    }
                    catch (RuntimeException runtimeException) {
                        // empty catch block
                    }
                });
                pose.pop();
            }
        }
        EntityRenderDispatcher drawsBeings = game.getEntityRenderDispatcher();
        Quaternion turnsCamera = new Quaternion(Vec3f.POSITIVE_Y, 180.0f - turns, true);
        turnsCamera.hamiltonProduct(new Quaternion(Vec3f.POSITIVE_X, -tilt, true));
        drawsBeings.setRotation(turnsCamera);
        drawsBeings.setRenderShadows(false);
        for (Entity who2 : BeingsInWindow.whomGen()) {
            Vec3d where = new Vec3d(MathHelper.lerp(share2, who2.prevX, who2.getX()), MathHelper.lerp(share2, who2.prevY, who2.getY()), MathHelper.lerp(share2, who2.prevZ, who2.getZ()));
            Vec3d middleWho = where.add(0.0, (double)who2.getHeight() * 0.5, 0.0).subtract(camera);
            float fog = BoryaCamera.haze(middleWho, camera, he, middle);
            BlockPos feetWho = new BlockPos(where.x, where.y + 0.1, where.z);
            if (fog >= 0.999f || BoryaCamera.cutout(middleWho, toward, feet) || world3.exists(feetWho) && world3.getBlockState(feetWho).isOpaqueFullCube((BlockView)world3, feetWho)) continue;
            int lightNWho = BoryaCamera.lightN(world3, new BlockPos(where.x, where.y + (double)who2.getStandingEyeHeight(), where.z), 9);
            BoryaCamera.inHaze(buffer, fog, background, () -> {
                try {
                    RenderSystem.runAsFancy(() -> drawsBeings.render(who2, where.x - camera.x, where.y - camera.y, where.z - camera.z, MathHelper.lerp(share2, who2.prevYaw, who2.yaw), share2, pose, (VertexConsumerProvider)buffer, lightNWho));
                }
                catch (RuntimeException runtimeException) {
                    // empty catch block
                }
            });
        }
        int lightN = BoryaCamera.lightN(world3, new BlockPos(he.x, he.y + (double)whomGen.getStandingEyeHeight(), he.z), 11);
        RenderSystem.runAsFancy(() -> drawsBeings.render((Entity)whomGen, he.x - camera.x, he.y - camera.y, he.z - camera.z, MathHelper.lerp(share2, whomGen.prevYaw, whomGen.yaw), share2, pose, (VertexConsumerProvider)buffer, lightN));
        buffer.draw();
        drawsBeings.setRenderShadows(true);
        BoryaCamera.precipitation(game, world3, camera, share2);
        DiffuseLighting.enableGuiDepthLighting();
        RenderSystem.matrixMode(GL11.GL_PROJECTION);
        RenderSystem.popMatrix();
        RenderSystem.matrixMode(GL11.GL_MODELVIEW);
        RenderSystem.popMatrix();
    }

    private static void precipitation(MinecraftClient game, WorldCopy world3, Vec3d camera, float share2) {
        float STRENGTH;
        BoryaWindowState with = BoryaWindowScreen.state;
        float f = STRENGTH = with == null ? 0.0f : with.rain();
        if (STRENGTH <= 0.0f) {
            return;
        }
        game.gameRenderer.getLightmapTextureManager().enable();
        int i = MathHelper.floor(camera.x);
        int j = MathHelper.floor(camera.y);
        int k = MathHelper.floor(camera.z);
        int l = 10;
        int m = -1;
        long tick2 = Util.getMeasuringTimeMs() / 50L;
        float g = (float)tick2 + share2;
        Tessellator tr = Tessellator.getInstance();
        BufferBuilder b = null;
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableTexture();
        BlockPos.Mutable p = new BlockPos.Mutable();
        for (int n = k - l; n <= k + l; ++n) {
            for (int o = i - l; o <= i + l; ++o) {
                Biome place3 = world3.place3(o, j, n);
                int q = world3.top(o, n);
                if (place3 == null || place3.getPrecipitation() == Biome.Precipitation.NONE || q == Integer.MIN_VALUE) continue;
                int along = (n - k + 16) * 32 + o - i + 16;
                double d = (double)TRICKLE_X[along] * 0.5;
                double e = (double)TRICKLE_Z[along] * 0.5;
                int r = Math.max(j - l, q);
                int s = Math.max(j + l, q);
                int t = Math.max(q, j);
                if (r == s) continue;
                Random caseName = new Random((long)(o * o * 3121 + o * 45238971 ^ n * n * 418711 + n * 13761));
                p.set(o, r, n);
                Biome.Precipitation what = place3.getPrecipitation();
                float x1 = (float)((double)o - camera.x - d + 0.5);
                float z1 = (float)((double)n - camera.z - e + 0.5);
                float x2 = (float)((double)o - camera.x + d + 0.5);
                float z2 = (float)((double)n - camera.z + e + 0.5);
                float top = (float)((double)s - camera.y);
                float lower = (float)((double)r - camera.y);
                double dx = (double)o + 0.5 - camera.x;
                double dz = (double)n + 0.5 - camera.z;
                float far = (float)Math.sqrt(dx * dx + dz * dz) / (float)l;
                p.set(o, t, n);
                int lightN = WorldRenderer.getLightmapCoordinates((BlockRenderView)world3, p);
                if (what == Biome.Precipitation.RAIN) {
                    if (m != 0) {
                        if (m >= 0) {
                            tr.draw();
                        }
                        m = 0;
                        game.getTextureManager().bindTexture(RAIN);
                        b = tr.getBuffer();
                        b.begin(GL11.GL_QUADS, VertexFormats.POSITION_TEXTURE_COLOR_LIGHT);
                    }
                    int u = (int)(tick2 & 0x1FFFFL);
                    int v = o * o * 3121 + o * 45238971 + n * n * 418711 + n * 13761 & 0xFF;
                    float h = 3.0f + caseName.nextFloat();
                    float shift = -((float)(u + v) + share2) / 32.0f * h % 32.0f;
                    float a = ((1.0f - far * far) * 0.5f + 0.5f) * STRENGTH;
                    b.vertex(x1, top, z1).texture(0.0f, (float)r * 0.25f + shift).color(1.0f, 1.0f, 1.0f, a).light(lightN);
                    b.vertex(x2, top, z2).texture(1.0f, (float)r * 0.25f + shift).color(1.0f, 1.0f, 1.0f, a).light(lightN);
                    b.vertex(x2, lower, z2).texture(1.0f, (float)s * 0.25f + shift).color(1.0f, 1.0f, 1.0f, a).light(lightN);
                    b.vertex(x1, lower, z1).texture(0.0f, (float)s * 0.25f + shift).color(1.0f, 1.0f, 1.0f, a).light(lightN);
                    continue;
                }
                if (what != Biome.Precipitation.SNOW) continue;
                if (m != 1) {
                    if (m >= 0) {
                        tr.draw();
                    }
                    m = 1;
                    game.getTextureManager().bindTexture(SNOW);
                    b = tr.getBuffer();
                    b.begin(GL11.GL_QUADS, VertexFormats.POSITION_TEXTURE_COLOR_LIGHT);
                }
                float falls = -((float)(tick2 & 0x1FFL) + share2) / 512.0f;
                float aside = (float)(caseName.nextDouble() + (double)g * 0.01 * (double)((float)caseName.nextGaussian()));
                float down = (float)(caseName.nextDouble() + (double)(g * (float)caseName.nextGaussian()) * 0.001);
                float a = ((1.0f - far * far) * 0.3f + 0.5f) * STRENGTH;
                int sky = ((lightN >> 16 & 0xFFFF) * 3 + 240) / 4;
                int torch = ((lightN & 0xFFFF) * 3 + 240) / 4;
                b.vertex(x1, top, z1).texture(0.0f + aside, (float)r * 0.25f + falls + down).color(1.0f, 1.0f, 1.0f, a).light(torch, sky);
                b.vertex(x2, top, z2).texture(1.0f + aside, (float)r * 0.25f + falls + down).color(1.0f, 1.0f, 1.0f, a).light(torch, sky);
                b.vertex(x2, lower, z2).texture(1.0f + aside, (float)s * 0.25f + falls + down).color(1.0f, 1.0f, 1.0f, a).light(torch, sky);
                b.vertex(x1, lower, z1).texture(0.0f + aside, (float)s * 0.25f + falls + down).color(1.0f, 1.0f, 1.0f, a).light(torch, sky);
            }
        }
        if (m >= 0) {
            tr.draw();
        }
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        game.gameRenderer.getLightmapTextureManager().disable();
    }

    private static int lightN(WorldCopy world3, BlockPos p, int notDarker) {
        return LightmapTextureManager.pack(Math.max(world3.getLightLevel(LightType.BLOCK, p), notDarker), world3.getLightLevel(LightType.SKY, p));
    }

    private static boolean cutout(Vec3d tr, Vec3d toward, float feet) {
        double l2 = toward.lengthSquared();
        if (l2 < 1.0E-4 || tr.y <= (double)(feet + 1.05f)) {
            return false;
        }
        double t = tr.dotProduct(toward) / l2;
        return t > 0.0 && t < 1.0 - (double)0.45f / Math.sqrt(l2) && tr.distanceTo(toward.multiply(t)) < 1.25;
    }

    private static void insert(MatrixStack g, MinecraftClient game, int x1, int y1, int x2, int y2) {
        float gs = (float)game.getWindow().getScaleFactor();
        float ax = (float)x1 / gs;
        float ay = (float)y1 / gs;
        float bx = (float)x2 / gs;
        float by = (float)y2 / gs;
        Matrix4f m = g.peek().getModel();
        RenderSystem.disableDepthTest();
        RenderSystem.disableBlend();
        RenderSystem.enableTexture();
        RenderSystem.activeTexture(GL13.GL_TEXTURE0);
        RenderSystem.bindTexture(picture2.getColorAttachment());
        RenderSystem.color4f(1.0f, 1.0f, 1.0f, 1.0f);
        BufferBuilder b = Tessellator.getInstance().getBuffer();
        b.begin(GL11.GL_QUADS, VertexFormats.POSITION_TEXTURE);
        b.vertex(m, ax, ay, 0.0f).texture(0.0f, 1.0f);
        b.vertex(m, ax, by, 0.0f).texture(0.0f, 0.0f);
        b.vertex(m, bx, by, 0.0f).texture(1.0f, 0.0f);
        b.vertex(m, bx, ay, 0.0f).texture(1.0f, 1.0f);
        b.end();
        BufferRenderer.draw(b);
        RenderSystem.enableDepthTest();
    }

    static {
        GROUND = new float[]{0.07f, 0.06f, 0.055f};
        RAIN = new Identifier("textures/environment/rain.png");
        SNOW = new Identifier("textures/environment/snow.png");
        TRICKLE_X = new float[1024];
        TRICKLE_Z = new float[1024];
        for (int i = 0; i < 32; ++i) {
            for (int j = 0; j < 32; ++j) {
                float f = j - 16;
                float g = i - 16;
                float h = MathHelper.sqrt(f * f + g * g);
                BoryaCamera.TRICKLE_X[i << 5 | j] = -g / h;
                BoryaCamera.TRICKLE_Z[i << 5 | j] = f / h;
            }
        }
        GRID = new Long2ObjectOpenHashMap();
        base = Float.NaN;
        sky = Float.NaN;
        CAMERA_PARTICLE = new ParticleCamera();
    }

    @ClientOnly
    private record Grid(VertexBuffer[] layer, List<BlockEntity> thing) {
    }

    @ClientOnly
    private static final class ParticleCamera
    extends Camera {
        private ParticleCamera() {
        }

        void setDown2(Vec3d where, float turns, float tilt) {
            this.setPos(where);
            this.setRotation(turns, tilt);
        }
    }
}
