package net.donila.friend.client.okno;

import net.donila.friend.platform.ClientOnly;

import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexBuffer.Usage;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.mojang.blaze3d.vertex.VertexSorting;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.List;
import net.donila.friend.okno.BoryaWindowState;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.lwjgl.opengl.GL11;

@ClientOnly
public final class BoryaCamera {
    static ShaderInstance shader;
    static final float HALF_TURN = 40.0F;
    static final float TILT = 15.0F;
    static final float TILT_MIN = -10.0F;
    static final float TILT_MAX = 80.0F;
    static final float FAR = 4.2F;
    static final float OVERVIEW = 50.0F;
    static final float FOG_OFF_FROM = 22.0F;
    static final float FOG_TO = 30.0F;
    static final float CUTOUT = 1.25F;
    static final float CUTOUT_NOT_ON_THE_WAY = 0.45F;
    static final float CUTOUT_HIGHER_FEET = 1.05F;
    static final float[] GROUND = new float[]{0.07F, 0.06F, 0.055F};
    static final float GLOW = 0.25F;
    static final int LIGHT_N_BORYA = 11;
    static final int LIGHT_N_THING = 9;
    static final int LIGHT_N_BEING = 9;
    private static final ResourceLocation RAIN = new ResourceLocation("minecraft", "textures/environment/rain.png");
    private static final ResourceLocation SNOW = new ResourceLocation("minecraft", "textures/environment/snow.png");
    static final int PRECIPITATION_AROUND = 10;
    private static final float[] TRICKLE_X = new float[1024];
    private static final float[] TRICKLE_Z = new float[1024];
    static final long BUILDING_NS = 5000000L;
    static final float MOUSE_ASIDE = 240.0F;
    static final float MOUSE_UP = 120.0F;
    private static final float HAIL = (float) (Math.PI / 180.0);
    private static final Long2ObjectOpenHashMap<BoryaCamera.Grid> GRID;
    // По одному построителю на слой отрисовки, создаются один раз и переиспользуются для каждой секции (как пул
    // ByteBufferBuilder в common/). В 1.20.1 BufferBuilder берёт память прямым malloc LWJGL (MemoryTracker.create)
    // и освободить её не умеет, поэтому новый построитель на каждую секцию терял нативную память при каждом
    // открытии окна. Пул намеренно живёт до конца сеанса игры: это несколько МБ, а освобождение потребовало бы
    // доступа к его закрытому буферу.
    private static BufferBuilder[] builders;
    private static TextureTarget picture2;
    private static TextureTarget mask;
    private static float base;
    private static float pullsAside;
    private static float pullsUp;
    private static boolean pulls;
    private static long was;
    private static float sky;
    private static float waterTick;
    private static float waterOffFrom;
    private static float waterTo;
    static final float WATER_OFF_FROM = -8.0F;
    static final float WATER_TO = 96.0F;
    private static final BoryaCamera.ParticleCamera CAMERA_PARTICLE;

    private BoryaCamera() {
    }

    static boolean may() {
        return shader != null;
    }

    static void take2() {
        pulls = true;
    }

    static void pulls2(double alongWidth, double alongHeight) {
        pullsAside += (float)(alongWidth * 240.0);
        pullsUp = Mth.clamp(pullsUp + (float)(alongHeight * 120.0), -25.0F, 65.0F);
    }

    static void release2() {
        pulls = false;
    }

    static void closes2() {
        ObjectIterator var0 = GRID.values().iterator();

        while (var0.hasNext()) {
            BoryaCamera.Grid with = (BoryaCamera.Grid)var0.next();
            freed(with);
        }

        GRID.clear();
        WorldCopy.HE.cleared.clear();
        if (picture2 != null) {
            picture2.destroyBuffers();
            picture2 = null;
        }

        if (mask != null) {
            mask.destroyBuffers();
            mask = null;
        }

        base = Float.NaN;
        sky = Float.NaN;
        waterTick = 0.0F;
        waterTo = 0.0F;
        waterOffFrom = 0.0F;
        pullsAside = 0.0F;
        pullsUp = 0.0F;
        pulls = false;
        was = 0L;
    }

    private static void freed(BoryaCamera.Grid with) {
        for (VertexBuffer vb : with.layer()) {
            if (vb != null) {
                vb.close();
            }
        }
    }

    static void drawPic(GuiGraphics g, LivingEntity whomGen, int x1, int y1, int x2, int y2, float share2) {
        Minecraft game = Minecraft.getInstance();
        int w = x2 - x1;
        int h = y2 - y1;
        if (w > 0 && h > 0 && shader != null) {
            g.flush();
            long now2 = Util.getMillis();
            float dt = was == 0L ? 0.0F : Math.min(0.1F, (float)(now2 - was) / 1000.0F);
            was = now2;
            Vec3 he = whomGen.getPosition(share2);
            float goals2 = Mth.rotLerp(share2, whomGen.yBodyRotO, whomGen.yBodyRot) + 180.0F - 40.0F;
            base = Float.isNaN(base) ? goals2 : base + Mth.wrapDegrees(goals2 - base) * (1.0F - (float)Math.exp(-dt / 0.5F));
            if (!pulls) {
                float melts = (float)Math.exp(-dt / 0.25F);
                pullsAside *= melts;
                pullsUp *= melts;
            }

            float turns = base + pullsAside;
            float tilt = Mth.clamp(15.0F + pullsUp, -10.0F, 80.0F);
            Vec3 middle = he.add(0.0, whomGen.getBbHeight() * 0.55F, 0.0);
            Vec3 camera = middle.subtract(Vec3.directionFromRotation(tilt, turns).scale(4.2F));
            building3(camera);
            BoryaWindowState with = BoryaWindowScreen.state;
            float sun = with == null ? 0.0F : with.sun();
            float rain = with == null ? 0.0F : with.rain();
            float storm = with == null ? 0.0F : with.storm();
            WorldCopy world3 = WorldCopy.HE;
            int aboveHead = world3.getBrightness(LightLayer.SKY, BlockPos.containing(he.x, he.y + whomGen.getEyeHeight(), he.z));
            sky = Float.isNaN(sky) ? aboveHead : sky + (aboveHead - sky) * (1.0F - (float)Math.exp(-dt / 0.6F));
            float[] water = water(world3, camera, dt);
            float[] background = water != null ? water : background(world3, he, sun, rain, storm, sky / 15.0F);
            if (picture2 == null) {
                picture2 = new TextureTarget(w, h, true, Minecraft.ON_OSX);
                mask = new TextureTarget(w, h, false, Minecraft.ON_OSX);
            } else if (picture2.width != w || picture2.height != h) {
                picture2.resize(w, h, Minecraft.ON_OSX);
                mask.resize(w, h, Minecraft.ON_OSX);
            }

            picture2.setClearColor(background[0], background[1], background[2], 1.0F);
            picture2.clear(Minecraft.ON_OSX);
            picture2.bindWrite(true);
            Matrix4f projection = new Matrix4f().perspective(0.87266463F, (float)w / h, 0.05F, 128.0F);
            Matrix4f kind = new Matrix4f().rotateX(tilt * (float) (Math.PI / 180.0)).rotateY((turns + 180.0F) * (float) (Math.PI / 180.0));
            world3(game, projection, kind, camera, middle, he, background, sun, rain, storm, w, h);
            thingAndBorya(game, whomGen, projection, kind, camera, middle, he, share2, turns, tilt, background);
            opacity(game, projection, kind, camera);
            particle(game, projection, kind, camera, turns, tilt, share2, background);
            game.getMainRenderTarget().bindWrite(true);
            insert(g, game, x1, y1, x2, y2);
        }
    }

    private static float[] background(WorldCopy world3, Vec3 he, float sun, float rain, float storm, float opens) {
        Biome place3 = world3.place3(Mth.floor(he.x), Mth.floor(he.y), Mth.floor(he.z));
        int color2 = place3 != null ? place3.getSkyColor() : 7907327;
        float yar = 0.18F + 0.82F * Mth.clamp(Mth.cos(sun * (float) (Math.PI * 2)) * 2.0F + 0.5F, 0.0F, 1.0F);
        float r = (color2 >> 16 & 0xFF) / 255.0F * yar;
        float g = (color2 >> 8 & 0xFF) / 255.0F * yar;
        float b = (color2 & 0xFF) / 255.0F * yar;
        if (rain > 0.0F) {
            float grey = (r * 0.3F + g * 0.59F + b * 0.11F) * 0.6F;
            float k = 1.0F - rain * 0.75F;
            r = r * k + grey * (1.0F - k);
            g = g * k + grey * (1.0F - k);
            b = b * k + grey * (1.0F - k);
        }

        if (storm > 0.0F) {
            float grey = (r * 0.3F + g * 0.59F + b * 0.11F) * 0.2F;
            float k = 1.0F - storm * 0.75F;
            r = r * k + grey * (1.0F - k);
            g = g * k + grey * (1.0F - k);
            b = b * k + grey * (1.0F - k);
        }

        float cave = 0.035F;
        return new float[]{Mth.lerp(opens, cave, r), Mth.lerp(opens, cave, g), Mth.lerp(opens, cave * 1.25F, b)};
    }

    private static float[] water(WorldCopy world3, Vec3 camera, float dt) {
        BlockPos where = BlockPos.containing(camera);
        FluidState in = world3.getFluidState(where);
        boolean inWater = in.is(FluidTags.WATER) && camera.y < where.getY() + in.getHeight(world3, where);
        float tick2 = dt * 20.0F;
        waterTick = inWater ? Math.min(600.0F, waterTick + tick2) : Math.max(0.0F, waterTick - 10.0F * tick2);
        if (!inWater) {
            waterTo = 0.0F;
            waterOffFrom = 0.0F;
            return null;
        }

        float vision = waterTick >= 600.0F
            ? 1.0F
            : Mth.clamp(waterTick / 100.0F, 0.0F, 1.0F) * 0.6F
                + (waterTick < 100.0F ? 0.0F : Mth.clamp((waterTick - 100.0F) / 500.0F, 0.0F, 1.0F)) * 0.39999998F;
        waterOffFrom = -8.0F;
        waterTo = 96.0F * Math.max(0.25F, vision);
        Biome place3 = world3.place3(where.getX(), where.getY(), where.getZ());
        int color2 = place3 != null ? place3.getWaterFogColor() : 329011;
        float r = (color2 >> 16 & 0xFF) / 255.0F;
        float g = (color2 >> 8 & 0xFF) / 255.0F;
        float b = (color2 & 0xFF) / 255.0F;
        if (r > 0.0F && g > 0.0F && b > 0.0F) {
            float w = Math.min(1.0F / r, Math.min(1.0F / g, 1.0F / b));
            r = r * (1.0F - vision) + r * w * vision;
            g = g * (1.0F - vision) + g * w * vision;
            b = b * (1.0F - vision) + b * w * vision;
        }

        return new float[]{r, g, b};
    }

    private static float waterShare(double offFromCamera) {
        return waterTo > waterOffFrom ? (float)heldDown((offFromCamera - waterOffFrom) / (waterTo - waterOffFrom), 0.0, 1.0) : 0.0F;
    }

    private static void building3(Vec3 camera) {
        WorldCopy world3 = WorldCopy.HE;

        for (long where : world3.cleared.toLongArray()) {
            BoryaCamera.Grid with = (BoryaCamera.Grid)GRID.remove(where);
            if (with != null) {
                freed(with);
            }
        }

        world3.cleared.clear();
        long began = System.nanoTime();

        while (!world3.dirty.isEmpty() && System.nanoTime() - began < 5000000L) {
            long where = nearest2(world3.dirty, camera);
            world3.dirty.remove(where);
            BoryaCamera.Grid old = (BoryaCamera.Grid)GRID.remove(where);
            if (old != null) {
                freed(old);
            }

            BoryaCamera.Grid newName = building(world3, where, camera);
            if (newName != null) {
                GRID.put(where, newName);
            }
        }
    }

    private static long nearest2(LongOpenHashSet which, Vec3 camera) {
        long best2 = 0L;
        double nearest = Double.MAX_VALUE;
        LongIterator it = which.iterator();

        while (it.hasNext()) {
            long where = it.nextLong();
            double dx = SectionPos.sectionToBlockCoord(SectionPos.x(where)) + 8 - camera.x;
            double dy = SectionPos.sectionToBlockCoord(SectionPos.y(where)) + 8 - camera.y;
            double dz = SectionPos.sectionToBlockCoord(SectionPos.z(where)) + 8 - camera.z;
            double d = dx * dx + dy * dy + dz * dz;
            if (d < nearest) {
                nearest = d;
                best2 = where;
            }
        }

        return best2;
    }

    private static BoryaCamera.Grid building(WorldCopy world3, long where, Vec3 camera) {
        try {
            return buildingSection(world3, where, camera);
        } finally {
            if (builders != null) {
                for (int i = 0; i < builders.length; i++) {
                    readyForNext(i);
                }
            }
        }
    }

    // Готовит построитель из пула к следующему begin(). После исключения он может остаться в состоянии building
    // (следующий begin() бросил бы "Already building!") или держать незагруженную партию. После обычной сборки он уже
    // завершён и освобождён, и discard() только сбрасывает позицию записи.
    private static void readyForNext(int i) {
        BufferBuilder builder = builders[i];
        if (builder.building()) {
            try {
                BufferBuilder.RenderedBuffer rest = builder.endOrDiscardIfEmpty();
                if (rest != null) {
                    rest.release();
                }
            } catch (RuntimeException e) {
                // Партию не удаётся даже завершить: бросаем этот построитель (его память теряется) и берём новый.
                builders[i] = newBuilder(RenderType.chunkBufferLayers().get(i));
                return;
            }
        }

        builder.discard();
    }

    private static BufferBuilder newBuilder(RenderType layer2) {
        // 1.20.1: BufferBuilder(int) выделяет ёмкость * 6 байт; / 6 даёт начальные RenderType.bufferSize() байт, как
        // ByteBufferBuilder в common/. Если секции нужно больше, построитель сам растёт.
        return new BufferBuilder(layer2.bufferSize() / 6);
    }

    private static BoryaCamera.Grid buildingSection(WorldCopy world3, long where, Vec3 camera) {
        LevelChunkSection section = world3.section(where);
        if (section != null && !section.hasOnlyAir()) {
            Minecraft game = Minecraft.getInstance();
            BlockRenderDispatcher block2 = game.getBlockRenderer();
            List<RenderType> layer = RenderType.chunkBufferLayers();
            if (builders == null) {
                builders = new BufferBuilder[layer.size()];

                for (int i = 0; i < layer.size(); i++) {
                    builders[i] = newBuilder(layer.get(i));
                }
            }

            BufferBuilder[] build = new BufferBuilder[layer.size()];
            PoseStack pose = new PoseStack();
            RandomSource caseName = RandomSource.create();
            int ox = SectionPos.sectionToBlockCoord(SectionPos.x(where));
            int oy = SectionPos.sectionToBlockCoord(SectionPos.y(where));
            int oz = SectionPos.sectionToBlockCoord(SectionPos.z(where));
            MutableBlockPos p = new MutableBlockPos();
            List<BlockEntity> thing = new ArrayList<>();
            ModelBlockRenderer.enableCaching();

            try {
                for (int y = 0; y < 16; y++) {
                    for (int z = 0; z < 16; z++) {
                        for (int x = 0; x < 16; x++) {
                            BlockState block = section.getBlockState(x, y, z);
                            if (!block.isAir()) {
                                p.set(ox + x, oy + y, oz + z);
                                FluidState water = block.getFluidState();
                                if (!water.isEmpty()) {
                                    int i = layer2(layer, ItemBlockRenderTypes.getRenderLayer(water));
                                    block2.renderLiquid(p, world3, building2(build, i), block, water);
                                }

                                RenderShape form = block.getRenderShape();
                                if (form == RenderShape.MODEL) {
                                    int i = layer2(layer, ItemBlockRenderTypes.getChunkRenderType(block));
                                    pose.pushPose();
                                    pose.translate(x, y, z);
                                    block2.renderBatched(block, p, world3, pose, building2(build, i), true, caseName);
                                    pose.popPose();
                                } else if (form == RenderShape.ENTITYBLOCK_ANIMATED && block.getBlock() instanceof EntityBlock entityRef) {
                                    BlockEntity thing2 = entityRef.newBlockEntity(p.immutable(), block);
                                    if (thing2 != null) {
                                        thing2.setLevel(game.level);
                                        thing.add(thing2);
                                    }
                                }
                            }
                        }
                    }
                }
            } finally {
                ModelBlockRenderer.clearCache();
            }

            VertexBuffer[] var28 = new VertexBuffer[layer.size()];

            for (int var29 = 0; var29 < layer.size(); var29++) {
                BufferBuilder.RenderedBuffer grid = null;
                if (build[var29] != null) {
                    if (layer.get(var29) == RenderType.translucent()) {
                        // 1.20.1: RenderedBuffer.sortQuads нет — сортировка прозрачных квадов задаётся до end().
                        build[var29]
                            .setQuadSorting(
                                VertexSorting.byDistance((float)(camera.x - ox), (float)(camera.y - oy), (float)(camera.z - oz))
                            );
                    }

                    grid = build[var29].endOrDiscardIfEmpty();
                }

                if (grid != null) {
                    VertexBuffer vb = new VertexBuffer(Usage.STATIC);
                    vb.bind();
                    vb.upload(grid);
                    var28[var29] = vb;
                }
            }

            VertexBuffer.unbind();

            return new BoryaCamera.Grid(var28, thing);
        } else {
            return null;
        }
    }

    private static BufferBuilder building2(BufferBuilder[] build, int i) {
        if (build[i] == null) {
            // 1.20.1: внешнего ByteBufferBuilder нет — берём построитель слоя из пула, begin() отдельным вызовом.
            build[i] = builders[i];
            build[i].begin(Mode.QUADS, DefaultVertexFormat.BLOCK);
        }

        return build[i];
    }

    private static int layer2(List<RenderType> layer, RenderType which2) {
        int i = layer.indexOf(which2);
        return i < 0 ? 0 : i;
    }

    private static void world3(
        Minecraft game,
        Matrix4f projection,
        Matrix4f kind,
        Vec3 camera,
        Vec3 middle,
        Vec3 he,
        float[] background,
        float sun,
        float rain,
        float storm,
        int w,
        int h
    ) {
        ShaderInstance sh = shader;
        List<RenderType> layer = RenderType.chunkBufferLayers();
        float d3 = 1.0F - Mth.clamp(1.0F - (Mth.cos(sun * (float) (Math.PI * 2)) * 2.0F + 0.2F), 0.0F, 1.0F);
        d3 *= 1.0F - rain * 5.0F / 16.0F;
        d3 *= 1.0F - storm * 5.0F / 16.0F;
        float darkness = d3 * 0.8F + 0.2F;
        float shade = Mth.lerp(0.35F, darkness, 1.0F);
        Vec3 toward = middle.subtract(camera);
        sh.safeGetUniform("SkyFactor").set(darkness * 0.95F + 0.05F);
        sh.safeGetUniform("SkyTint").set(shade, shade, 1.0F);
        sh.safeGetUniform("Gamma").set(1.0F);
        sh.safeGetUniform("Lift").set(0.25F);
        sh.safeGetUniform("CutTo").set((float)toward.x, (float)toward.y, (float)toward.z);
        sh.safeGetUniform("CutRadius").set(1.25F);
        sh.safeGetUniform("CutEnd").set(1.0F - 0.45F / (float)toward.length());
        sh.safeGetUniform("CutFeet").set((float)(he.y - camera.y) + 1.05F);
        sh.safeGetUniform("CapTint").set(GROUND[0], GROUND[1], GROUND[2], 1.0F);
        // MaskSize объявлена как float(2): int-аргументы в 1.20.1 уводят Uniform в intValues, а он null.
          sh.safeGetUniform("MaskSize").set((float)w, (float)h);
        sh.safeGetUniform("FogCenter").set((float)(he.x - camera.x), (float)(middle.y - camera.y), (float)(he.z - camera.z));
        sh.safeGetUniform("FogFrom").set(22.0F);
        sh.safeGetUniform("FogTo").set(30.0F);
        sh.safeGetUniform("FogTint").set(background[0], background[1], background[2], 1.0F);
        sh.safeGetUniform("WaterFrom").set(waterOffFrom);
        sh.safeGetUniform("WaterTo").set(waterTo);
        RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_BLOCKS);
        int atlas = game.getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS).getId();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        mask.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
        mask.clear(Minecraft.ON_OSX);
        mask.bindWrite(true);
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);

        for (int i = 0; i < layer.size(); i++) {
            if (!through(layer.get(i))) {
                sketch(game, sh, layer, i, 1.0F, atlas, projection, kind, camera);
            }
        }

        picture2.bindWrite(true);
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(515);
        RenderSystem.depthMask(true);
        GL11.glCullFace(1028);
        sketch(game, sh, layer, layer.indexOf(RenderType.solid()), 2.0F, mask.getColorTextureId(), projection, kind, camera);
        GL11.glCullFace(1029);
        RenderSystem.disableBlend();

        for (int i = 0; i < layer.size(); i++) {
            if (!through(layer.get(i))) {
                sketch(game, sh, layer, i, 0.0F, atlas, projection, kind, camera);
            }
        }

        VertexBuffer.unbind();
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
    }

    private static void particle(Minecraft game, Matrix4f projection, Matrix4f kind, Vec3 camera, float turns, float tilt, float share2, float[] background) {
        if (game.level != null) {
            picture2.bindWrite(true);
            Matrix4f previousProjection = new Matrix4f(RenderSystem.getProjectionMatrix());
            VertexSorting previousSorting = RenderSystem.getVertexSorting();
            float fogStart = RenderSystem.getShaderFogStart();
            float fogEnd = RenderSystem.getShaderFogEnd();
            float[] fogColor = (float[])RenderSystem.getShaderFogColor().clone();
            FogShape fogShape = RenderSystem.getShaderFogShape();
            PoseStack stack = RenderSystem.getModelViewStack();
            RenderSystem.setProjectionMatrix(projection, VertexSorting.DISTANCE_TO_ORIGIN);
            stack.pushPose();
            stack.setIdentity();
            stack.mulPoseMatrix(kind);
            RenderSystem.applyModelViewMatrix();
            RenderSystem.setShaderFogStart(waterTo > waterOffFrom ? waterOffFrom : 26.2F);
            RenderSystem.setShaderFogEnd(waterTo > waterOffFrom ? Math.min(waterTo, 34.2F) : 34.2F);
            RenderSystem.setShaderFogColor(background[0], background[1], background[2], 1.0F);
            RenderSystem.setShaderFogShape(FogShape.SPHERE);
            RenderSystem.enableDepthTest();
            CAMERA_PARTICLE.setDown2(camera, turns, tilt);

            try {
                // 1.20.1: ParticleEngine.render сам вкладывает переданную позу в стек вида, поэтому поза
                // единичная (вид уже стоит в RenderSystem выше), и ему нужен BufferSource.
                game.particleEngine
                    .render(new PoseStack(), game.renderBuffers().bufferSource(), game.gameRenderer.lightTexture(), CAMERA_PARTICLE, share2);
            } finally {
                stack.popPose();
                RenderSystem.applyModelViewMatrix();
                RenderSystem.setProjectionMatrix(previousProjection, previousSorting);
                RenderSystem.setShaderFogStart(fogStart);
                RenderSystem.setShaderFogEnd(fogEnd);
                RenderSystem.setShaderFogColor(fogColor[0], fogColor[1], fogColor[2], fogColor[3]);
                RenderSystem.setShaderFogShape(fogShape);
                RenderSystem.disableBlend();
                RenderSystem.defaultBlendFunc();
                RenderSystem.depthMask(true);
            }
        }
    }

    private static void opacity(Minecraft game, Matrix4f projection, Matrix4f kind, Vec3 camera) {
        ShaderInstance sh = shader;
        List<RenderType> layer = RenderType.chunkBufferLayers();
        picture2.bindWrite(true);
        RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_BLOCKS);
        int atlas = game.getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS).getId();
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(515);
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(770, 771, 1, 771);
        sh.safeGetUniform("CutRadius").set(0.0F);

        for (int i = 0; i < layer.size(); i++) {
            if (through(layer.get(i))) {
                sketch(game, sh, layer, i, 0.0F, atlas, projection, kind, camera);
            }
        }

        sh.safeGetUniform("CutRadius").set(1.25F);
        VertexBuffer.unbind();
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
    }

    private static boolean through(RenderType layer2) {
        return layer2 == RenderType.translucent() || layer2 == RenderType.tripwire();
    }

    private static void sketch(
        Minecraft game, ShaderInstance sh, List<RenderType> layer, int i, float mode2, int inMask, Matrix4f projection, Matrix4f kind, Vec3 camera
    ) {
        if (i >= 0) {
            RenderType layer2 = layer.get(i);
            game.getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS).setFilter(false, layer2 != RenderType.cutout());
            installDefaults(sh, kind, projection, game.getWindow());
            // Атлас блоков привязываем сами: в 1.20.1 Sampler0 берётся из RenderSystem, а туда
            // к этому моменту успевает попасть чужая текстура — блоки рисовались «отсутствующей».
            sh.setSampler("Sampler0", game.getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS).getId());
            sh.safeGetUniform("ColorModulator").set(1.0F, 1.0F, 1.0F, 1.0F);
            sh.safeGetUniform("AlphaCut")
                .set(layer2 == RenderType.cutoutMipped() ? 0.5F : (layer2 != RenderType.cutout() && layer2 != RenderType.tripwire() ? 0.0F : 0.1F));
            sh.safeGetUniform("Mode").set(mode2);
            sh.setSampler("MaskSampler", inMask);
            sh.apply();
            Uniform shift = sh.CHUNK_OFFSET;
            ObjectIterator var11 = GRID.long2ObjectEntrySet().iterator();

            while (var11.hasNext()) {
                Entry<BoryaCamera.Grid> e = (Entry<BoryaCamera.Grid>)var11.next();
                VertexBuffer vb = ((BoryaCamera.Grid)e.getValue()).layer()[i];
                if (vb != null) {
                    long where = e.getLongKey();
                    if (shift != null) {
                        shift.set(
                            (float)(SectionPos.sectionToBlockCoord(SectionPos.x(where)) - camera.x),
                            (float)(SectionPos.sectionToBlockCoord(SectionPos.y(where)) - camera.y),
                            (float)(SectionPos.sectionToBlockCoord(SectionPos.z(where)) - camera.z)
                        );
                        shift.upload();
                    }

                    vb.bind();
                    vb.draw();
                }
            }

            if (shift != null) {
                shift.set(0.0F, 0.0F, 0.0F);
            }

            sh.clear();
        }
    }

    // 1.20.1: ShaderInstance.setDefaultUniforms(...) нет. Ставим те же стандартные юниформы, что и ванильный
    // VertexBuffer.drawWithShader перед apply(): он же и есть эквивалент setDefaultUniforms. Mode.QUADS в 1.21
    // влиял только на LineWidth (для линий), здесь режим всегда QUADS, поэтому эта ветка не нужна.
    private static void installDefaults(ShaderInstance sh, Matrix4f kind, Matrix4f projection, Window window) {
        for (int with = 0; with < 12; with++) {
            sh.setSampler("Sampler" + with, RenderSystem.getShaderTexture(with));
        }

        if (sh.MODEL_VIEW_MATRIX != null) {
            sh.MODEL_VIEW_MATRIX.set(kind);
        }

        if (sh.PROJECTION_MATRIX != null) {
            sh.PROJECTION_MATRIX.set(projection);
        }

        if (sh.INVERSE_VIEW_ROTATION_MATRIX != null) {
            sh.INVERSE_VIEW_ROTATION_MATRIX.set(RenderSystem.getInverseViewRotationMatrix());
        }

        if (sh.COLOR_MODULATOR != null) {
            sh.COLOR_MODULATOR.set(RenderSystem.getShaderColor());
        }

        if (sh.GLINT_ALPHA != null) {
            sh.GLINT_ALPHA.set(RenderSystem.getShaderGlintAlpha());
        }

        if (sh.FOG_START != null) {
            sh.FOG_START.set(RenderSystem.getShaderFogStart());
        }

        if (sh.FOG_END != null) {
            sh.FOG_END.set(RenderSystem.getShaderFogEnd());
        }

        if (sh.FOG_COLOR != null) {
            sh.FOG_COLOR.set(RenderSystem.getShaderFogColor());
        }

        if (sh.FOG_SHAPE != null) {
            sh.FOG_SHAPE.set(RenderSystem.getShaderFogShape().getIndex());
        }

        if (sh.TEXTURE_MATRIX != null) {
            sh.TEXTURE_MATRIX.set(RenderSystem.getTextureMatrix());
        }

        if (sh.GAME_TIME != null) {
            sh.GAME_TIME.set(RenderSystem.getShaderGameTime());
        }

        if (sh.SCREEN_SIZE != null) {
            sh.SCREEN_SIZE.set((float)window.getWidth(), (float)window.getHeight());
        }

        RenderSystem.setupShaderLights(sh);
    }

    private static float haze(Vec3 tr, Vec3 camera, Vec3 he, Vec3 middle) {
        double dx = tr.x - (he.x - camera.x);
        double dy = tr.y - (middle.y - camera.y);
        double dz = tr.z - (he.z - camera.z);
        double d = Math.max(Math.sqrt(dx * dx + dz * dz), Math.abs(dy));
        double q = heldDown((d - 22.0) / 8.0, 0.0, 1.0);
        return Math.max((float)(q * q * (3.0 - 2.0 * q)), waterShare(tr.length()));
    }

    private static double heldDown(double x, double a, double b) {
        return Math.max(a, Math.min(b, x));
    }

    private static void inHaze(BufferSource buffer, float share2, float[] background, Runnable what) {
        if (share2 <= 0.001F) {
            what.run();
            buffer.endBatch();
        } else {
            float previousStart = RenderSystem.getShaderFogStart();
            float previousEnd = RenderSystem.getShaderFogEnd();
            float[] previousColor = (float[])RenderSystem.getShaderFogColor().clone();
            RenderSystem.setShaderFogStart(-1.0F);
            RenderSystem.setShaderFogEnd(0.0F);
            RenderSystem.setShaderFogColor(background[0], background[1], background[2], share2);
            what.run();
            buffer.endBatch();
            RenderSystem.setShaderFogStart(previousStart);
            RenderSystem.setShaderFogEnd(previousEnd);
            RenderSystem.setShaderFogColor(previousColor[0], previousColor[1], previousColor[2], previousColor[3]);
        }
    }

    private static void thingAndBorya(
        Minecraft game,
        LivingEntity whomGen,
        Matrix4f projection,
        Matrix4f kind,
        Vec3 camera,
        Vec3 middle,
        Vec3 he,
        float share2,
        float turns,
        float tilt,
        float[] background
    ) {
        Matrix4f previousProjection = new Matrix4f(RenderSystem.getProjectionMatrix());
        VertexSorting previousSorting = RenderSystem.getVertexSorting();
        RenderSystem.setProjectionMatrix(projection, VertexSorting.DISTANCE_TO_ORIGIN);
        PoseStack stack = RenderSystem.getModelViewStack();
        stack.pushPose();
        stack.setIdentity();
        stack.mulPoseMatrix(kind);
        RenderSystem.applyModelViewMatrix();
        // 1.20.1: setupLevel принимает матрицу вида (в 1.21 аргумента не было) — передаём ту же, что в стеке.
        Lighting.setupLevel(kind);
        BufferSource buffer = game.renderBuffers().bufferSource();
        PoseStack pose = new PoseStack();
        WorldCopy world3 = WorldCopy.HE;
        Vec3 toward = middle.subtract(camera);
        float feet = (float)(he.y - camera.y);
        BlockEntityRenderDispatcher drawsThing = game.getBlockEntityRenderDispatcher();
        ObjectIterator<BoryaCamera.Grid> drawsBeings = GRID.values().iterator();

        while (drawsBeings.hasNext()) {
            BoryaCamera.Grid with = (BoryaCamera.Grid)drawsBeings.next();

            for (BlockEntity thing2 : with.thing()) {
                BlockEntityRenderer<BlockEntity> r2 = drawsThing.getRenderer(thing2);
                BlockPos p = thing2.getBlockPos();
                float fog = haze(p.getCenter().subtract(camera), camera, he, middle);
                if (r2 != null && !(fog >= 0.999F) && !cutout(p.getCenter().subtract(camera), toward, feet)) {
                    pose.pushPose();
                    pose.translate(p.getX() - camera.x, p.getY() - camera.y, p.getZ() - camera.z);
                    inHaze(buffer, fog, background, () -> {
                        try {
                            r2.render(thing2, share2, pose, buffer, lightN(world3, p, 9), OverlayTexture.NO_OVERLAY);
                        } catch (RuntimeException var8) {
                        }
                    });
                    pose.popPose();
                }
            }
        }

        EntityRenderDispatcher drawsEntity = game.getEntityRenderDispatcher();
        drawsEntity.overrideCameraOrientation(
            new Quaternionf().rotationYXZ((float) Math.PI - turns * (float) (Math.PI / 180.0), -tilt * (float) (Math.PI / 180.0), 0.0F)
        );
        drawsEntity.setRenderShadow(false);

        for (Entity who2 : BeingsInWindow.whomGen()) {
            Vec3 where = who2.getPosition(share2);
            Vec3 middleWho = where.add(0.0, who2.getBbHeight() * 0.5, 0.0).subtract(camera);
            float fog = haze(middleWho, camera, he, middle);
            BlockPos feetWho = BlockPos.containing(where.x, where.y + 0.1, where.z);
            if (!(fog >= 0.999F) && !cutout(middleWho, toward, feet) && (!world3.exists(feetWho) || !world3.getBlockState(feetWho).isSolidRender(world3, feetWho))) {
                int lightNWho = lightN(world3, BlockPos.containing(where.x, where.y + who2.getEyeHeight(), where.z), 9);
                inHaze(
                    buffer,
                    fog,
                    background,
                    () -> {
                        try {
                            RenderSystem.runAsFancy(
                                () -> drawsEntity.render(
                                    who2,
                                    where.x - camera.x,
                                    where.y - camera.y,
                                    where.z - camera.z,
                                    Mth.lerp(share2, who2.yRotO, who2.getYRot()),
                                    share2,
                                    pose,
                                    buffer,
                                    lightNWho
                                )
                            );
                        } catch (RuntimeException var9) {
                        }
                    }
                );
            }
        }

        int lightN = lightN(world3, BlockPos.containing(he.x, he.y + whomGen.getEyeHeight(), he.z), 11);
        RenderSystem.runAsFancy(
            () -> drawsEntity.render(
                whomGen, he.x - camera.x, he.y - camera.y, he.z - camera.z, Mth.rotLerp(share2, whomGen.yRotO, whomGen.getYRot()), share2, pose, buffer, lightN
            )
        );
        buffer.endBatch();
        drawsEntity.setRenderShadow(true);
        precipitation(game, world3, camera, share2);
        Lighting.setupFor3DItems();
        stack.popPose();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.setProjectionMatrix(previousProjection, previousSorting);
    }

    private static void precipitation(Minecraft game, WorldCopy world3, Vec3 camera, float share2) {
        BoryaWindowState with = BoryaWindowScreen.state;
        float STRENGTH = with == null ? 0.0F : with.rain();
        if (!(STRENGTH <= 0.0F)) {
            game.gameRenderer.lightTexture().turnOnLightLayer();
            int i = Mth.floor(camera.x);
            int j = Mth.floor(camera.y);
            int k = Mth.floor(camera.z);
            int l = 10;
            int m = -1;
            long tick2 = Util.getMillis() / 50L;
            float g = (float)tick2 + share2;
            Tesselator tr = Tesselator.getInstance();
            BufferBuilder b = null;
            RenderSystem.disableCull();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.setShader(GameRenderer::getParticleShader);
            MutableBlockPos p = new MutableBlockPos();

            for (int n = k - l; n <= k + l; n++) {
                for (int o = i - l; o <= i + l; o++) {
                    Biome place3 = world3.place3(o, j, n);
                    int q = world3.top(o, n);
                    if (place3 != null && place3.hasPrecipitation() && q != Integer.MIN_VALUE) {
                        int along = (n - k + 16) * 32 + o - i + 16;
                        double d = TRICKLE_X[along] * 0.5;
                        double e = TRICKLE_Z[along] * 0.5;
                        int r = Math.max(j - l, q);
                        int s = Math.max(j + l, q);
                        int t = Math.max(q, j);
                        if (r != s) {
                            RandomSource caseName = RandomSource.create(o * o * 3121 + o * 45238971 ^ n * n * 418711 + n * 13761);
                            p.set(o, r, n);
                            Precipitation what = place3.getPrecipitationAt(p);
                            float x1 = (float)(o - camera.x - d + 0.5);
                            float z1 = (float)(n - camera.z - e + 0.5);
                            float x2 = (float)(o - camera.x + d + 0.5);
                            float z2 = (float)(n - camera.z + e + 0.5);
                            float top = (float)(s - camera.y);
                            float lower = (float)(r - camera.y);
                            double dx = o + 0.5 - camera.x;
                            double dz = n + 0.5 - camera.z;
                            float far = (float)Math.sqrt(dx * dx + dz * dz) / l;
                            p.set(o, t, n);
                            int lightN = LevelRenderer.getLightColor(world3, p);
                            if (what == Precipitation.RAIN) {
                                if (m != 0) {
                                    if (m >= 0) {
                                        BufferUploader.drawWithShader(b.end());
                                    }

                                    m = 0;
                                    RenderSystem.setShaderTexture(0, RAIN);
                                    b = tr.getBuilder();
                                    b.begin(Mode.QUADS, DefaultVertexFormat.PARTICLE);
                                }

                                int u = (int)(tick2);
                                int v = o * o * 3121 + o * 45238971 + n * n * 418711 + n * 13761 & 0xFF;
                                float h = 3.0F + caseName.nextFloat();
                                float shift = -(u + v + share2) / 32.0F * h % 32.0F;
                                float a = ((1.0F - far * far) * 0.5F + 0.5F) * STRENGTH;
                                b.vertex(x1, top, z1).uv(0.0F, r * 0.25F + shift).color(1.0F, 1.0F, 1.0F, a).uv2(lightN).endVertex();
                                b.vertex(x2, top, z2).uv(1.0F, r * 0.25F + shift).color(1.0F, 1.0F, 1.0F, a).uv2(lightN).endVertex();
                                b.vertex(x2, lower, z2).uv(1.0F, s * 0.25F + shift).color(1.0F, 1.0F, 1.0F, a).uv2(lightN).endVertex();
                                b.vertex(x1, lower, z1).uv(0.0F, s * 0.25F + shift).color(1.0F, 1.0F, 1.0F, a).uv2(lightN).endVertex();
                            } else if (what == Precipitation.SNOW) {
                                if (m != 1) {
                                    if (m >= 0) {
                                        BufferUploader.drawWithShader(b.end());
                                    }

                                    m = 1;
                                    RenderSystem.setShaderTexture(0, SNOW);
                                    b = tr.getBuilder();
                                    b.begin(Mode.QUADS, DefaultVertexFormat.PARTICLE);
                                }

                                float falls = -((float)(tick2) + share2) / 512.0F;
                                float aside = (float)(caseName.nextDouble() + g * 0.01 * (float)caseName.nextGaussian());
                                float down = (float)(caseName.nextDouble() + g * (float)caseName.nextGaussian() * 0.001);
                                float a = ((1.0F - far * far) * 0.3F + 0.5F) * STRENGTH;
                                int sky = ((lightN >> 16 & 65535) * 3 + 240) / 4;
                                int torch = ((lightN) * 3 + 240) / 4;
                                b.vertex(x1, top, z1).uv(0.0F + aside, r * 0.25F + falls + down).color(1.0F, 1.0F, 1.0F, a).uv2(torch, sky).endVertex();
                                b.vertex(x2, top, z2).uv(1.0F + aside, r * 0.25F + falls + down).color(1.0F, 1.0F, 1.0F, a).uv2(torch, sky).endVertex();
                                b.vertex(x2, lower, z2).uv(1.0F + aside, s * 0.25F + falls + down).color(1.0F, 1.0F, 1.0F, a).uv2(torch, sky).endVertex();
                                b.vertex(x1, lower, z1).uv(0.0F + aside, s * 0.25F + falls + down).color(1.0F, 1.0F, 1.0F, a).uv2(torch, sky).endVertex();
                            }
                        }
                    }
                }
            }

            if (m >= 0) {
                BufferUploader.drawWithShader(b.end());
            }

            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            RenderSystem.depthMask(true);
            game.gameRenderer.lightTexture().turnOffLightLayer();
        }
    }

    private static int lightN(WorldCopy world3, BlockPos p, int notDarker) {
        return LightTexture.pack(Math.max(world3.getBrightness(LightLayer.BLOCK, p), notDarker), world3.getBrightness(LightLayer.SKY, p));
    }

    private static boolean cutout(Vec3 tr, Vec3 toward, float feet) {
        double l2 = toward.lengthSqr();
        if (!(l2 < 1.0E-4) && !(tr.y <= feet + 1.05F)) {
            double t = tr.dot(toward) / l2;
            return t > 0.0 && t < 1.0 - 0.45F / Math.sqrt(l2) && tr.distanceTo(toward.scale(t)) < 1.25;
        } else {
            return false;
        }
    }

    private static void insert(GuiGraphics g, Minecraft game, int x1, int y1, int x2, int y2) {
        float gs = (float)game.getWindow().getGuiScale();
        float ax = x1 / gs;
        float ay = y1 / gs;
        float bx = x2 / gs;
        float by = y2 / gs;
        Matrix4f m = g.pose().last().pose();
        RenderSystem.disableDepthTest();
        RenderSystem.disableBlend();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, picture2.getColorTextureId());
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        b.vertex(m, ax, ay, 0.0F).uv(0.0F, 1.0F).endVertex();
        b.vertex(m, ax, by, 0.0F).uv(0.0F, 0.0F).endVertex();
        b.vertex(m, bx, by, 0.0F).uv(1.0F, 0.0F).endVertex();
        b.vertex(m, bx, ay, 0.0F).uv(1.0F, 1.0F).endVertex();
        BufferUploader.drawWithShader(b.end());
        RenderSystem.enableDepthTest();
    }

    static {
        for (int i = 0; i < 32; i++) {
            for (int j = 0; j < 32; j++) {
                float f = j - 16;
                float g = i - 16;
                float h = Mth.sqrt(f * f + g * g);
                TRICKLE_X[i << 5 | j] = -g / h;
                TRICKLE_Z[i << 5 | j] = f / h;
            }
        }

        GRID = new Long2ObjectOpenHashMap();
        base = Float.NaN;
        sky = Float.NaN;
        CAMERA_PARTICLE = new BoryaCamera.ParticleCamera();
    }

    @ClientOnly
    private static final class ParticleCamera extends Camera {
        void setDown2(Vec3 where, float turns, float tilt) {
            this.setPosition(where);
            this.setRotation(turns, tilt);
        }
    }

    @ClientOnly
    private record Grid(VertexBuffer[] layer, List<BlockEntity> thing) {
    }
}
