/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;

import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.client.Heads;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.face.Aim;
import net.donila.friend.face.Clip;
import net.donila.friend.face.Eyes;
import net.donila.friend.face.Face;
import net.donila.friend.face.Faced;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

@ClientOnly
public class FaceLayer<T extends LivingEntity, M extends BipedEntityModel<T>>
extends FeatureRenderer<T, M> {
    private static final Identifier EYES = McFriend.id("textures/entity/peeper_eyes.png");
    private static final Identifier VEIN = McFriend.id("textures/entity/vein.png");
    private static final float VEIN_X = 2.4f;
    private static final float VEIN_Y = -6.4f;
    private static final float VEIN_SIZE = 1.6f;
    private static final double CANVAS_W = 900.0;
    private static final double CANVAS_H = 420.0;
    private static final float FACE_Z = -4.0f;
    private static final float FACE_MID_Y = -4.0f;
    private static final float PUPIL_AHEAD = 0.1f;
    private static final float SEAM = 0.5f;
    private static final float SHEET = 256.0f;
    private static final float WHITE_U = 0.0f;
    private static final float WHITE_V = 0.0f;
    private static final float WHITE_W = 176.0f;
    private static final float WHITE_H = 252.0f;
    private static final float PUPIL_U = 176.0f;
    private static final float PUPIL_V = 0.0f;
    private static final float PUPIL_W = 80.0f;
    private static final float PUPIL_H = 80.0f;
    private static final float GLINT_U = 176.0f;
    private static final float GLINT_V = 80.0f;
    private static final float GLINT_W = 40.0f;
    private static final float GLINT_H = 40.0f;
    private static final float SHINE_AHEAD = 0.05f;

    private static volatile boolean lasers;
    private static final float LASER = 640.0f;
    private static final double OVERLAP = 40.0;
    private static final double SQUEEZE = 0.05;

    // 1.16.5: RenderLayer.getEntityCutoutNoCull(id) is NOT memoized; the provider's
    // draw() compares layer instances by identity, so the SAME instance must be used
    // for getBuffer() and draw(). Cache one layer per texture.
    private static final RenderLayer EYES_LAYER = RenderLayer.getEntityCutoutNoCull((Identifier)EYES);
    private static final RenderLayer VEIN_LAYER = RenderLayer.getEntityCutoutNoCull((Identifier)VEIN);
    private static BufferBuilder EYE_BUFFER;

    public static void lasers(boolean on) {
        lasers = on;
    }

    public FaceLayer(FeatureRendererContext<T, M> parent) {
        super(parent);
    }

    public void render(MatrixStack pose, VertexConsumerProvider buffers, int packedLight, T who, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        BoryaEntity borya;
        float m;
        int e;
        Faced faced;
        block20: {
            block19: {
                if (!(who instanceof Faced)) break block19;
                faced = (Faced)who;
                if (!who.isInvisible()) break block20;
            }
            return;
        }
        Eyes eye2 = faced.eyes();
        Face face = eye2.face();
        if (face == null) {
            return;
        }
        double scale = (double)face.spread() / 900.0;
        int light = 0xF000F0;
        float blink = eye2.blinkAmount();
        // 1.16.5: the entity Immediate provider's layer/begin dance is unreliable here
        // (getBuffer skips begin() when the shared fallback is already active, so
        // RenderLayer.draw sees !isBuilding and draws nothing). Draw the eye geometry
        // through a self-contained Tessellator buffer with explicit fixed-function
        // state, like the mod's debug renderers, and flush it immediately.
        BufferBuilder eyeBuffer = EYE_BUFFER;
        if (eyeBuffer == null) {
            eyeBuffer = EYE_BUFFER = new BufferBuilder(2048);
        }
        eyeBuffer.begin(7, VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL);
        VertexConsumer buffer = eyeBuffer;
        pose.push();
        ((BipedEntityModel)this.getContextModel()).head.rotate(pose);
        MatrixStack.Entry spot = pose.peek();
        Clip.Rect[] whereEye = new Clip.Rect[2];
        Clip.Rect[] wherePupil = new Clip.Rect[2];
        Vec3d point = new Vec3d((double)face.aimX(), (double)face.aimY(), (double)face.aimZ());
        int who2 = eye2.goalsWho();
        if (face.aiming() && who2 >= 0) {
            Vec3d head;
            Entity beast = who.getEntityWorld().getEntityById(who2);
            Vec3d vec3d = head = beast == null ? null : Heads.where(beast, partialTick);
            if (head != null) {
                point = head;
            }
        }
        float[] goals2L = this.whereTo(who, face, point, true, partialTick, headPitch);
        float[] goals2P = this.whereTo(who, face, point, false, partialTick, headPitch);
        eye2.leadPupil(goals2L[0], goals2L[1], goals2P[0], goals2P[1], face.eyeSpeed(), face.sweep());
        eye2.leadSize(face.pupilW(), face.pupilH(), face.pupilTime());
        eye2.leadEyelid(face, face.lidTime());
        eye2.leadAntic2(face);
        eye2.leadSwim(face);
        for (e = 0; e < 2; ++e) {
            Stair stair;
            boolean left = e == 0;
            Clip.Rect eye = face.eye(left);
            float up = Math.min(100.0f, eye2.eyelidTop(left) + eye2.anticTop(left) + blink);
            float upTilt = eye2.tiltTop(left) + eye2.anticTiltTop(left);
            float down = eye2.eyelidLower(left) + eye2.anticLower(left);
            float downTilt = eye2.tiltLower(left) + eye2.anticTiltLower(left);
            double launch = scale > 0.0 ? (double)face.flare() / scale : 0.0;
            float move2X = eye2.pupilH(left) + (eye2.swimAside2() + eye2.anticAside()) * face.sweep();
            if (face.aiming()) {
                move2X = FaceLayer.heldDown(move2X, face);
            }
            float move2By = eye2.pupilBy(left) + (eye2.swimAloft2() + eye2.anticAloft()) * face.sweep();
            float GAP_N = eye2.anticGapN();
            float pupilSh = eye2.widthPupil() + (28.0f - eye2.widthPupil()) * GAP_N;
            float pupilIn = eye2.heightPupil() + (293.0f - eye2.heightPupil()) * GAP_N;
            float width = 1.0f + 0.35f * eye2.anticWidth();
            Clip.Rect pupil = Clip.pupil(eye, move2X, move2By, pupilSh *= width, pupilIn *= width, launch * (double)face.reach(), left);
            whereEye[e] = eye;
            wherePupil[e] = pupil;
            List<Clip.Point> window = Clip.window(eye, up, upTilt, down, downTilt);
            double stock = eye.h() * 0.5 / 100.0;
            List<Clip.Point> windowPupil = FaceLayer.forPupil(window, Clip.window(eye, up - 0.5f, upTilt, down - 0.5f, downTilt), stock);
            if (window.size() < 3) continue;
            float back = -4.0f - face.ahead();
            float z = back - face.thick();
            float zLedge = z - face.bump();
            this.fan(spot, buffer, window, eye, 0.0f, 0.0f, 176.0f, 252.0f, scale, face.lift(), z, light);
            double edgeTrim = left ? eye.x() : eye.right();
            List<Clip.Point> wing = List.of();
            List<Clip.Point> wingPupil = List.of();
            if (launch > 0.0 && face.flareH() > 0.0f) {
                Clip.Rect fromTheSide = new Clip.Rect(left ? edgeTrim - launch : edgeTrim, eye.midY() - (double)(face.flareH() / 2.0f), launch, face.flareH());
                wing = Clip.window(fromTheSide, eye, up, upTilt, down, downTilt);
                wingPupil = FaceLayer.forPupil(wing, Clip.window(fromTheSide, eye, up - 0.5f, upTilt, down - 0.5f, downTilt), stock);
            }
            Stair stair2 = stair = wing.size() >= 3 ? new Stair(edgeTrim, eye.midY() - (double)(face.flareH() / 2.0f), eye.midY() + (double)(face.flareH() / 2.0f), face.rimWhole()) : null;
            if (face.thick() > 0.0f) {
                this.rim(spot, buffer, window, eye, 0.0f, 0.0f, 176.0f, 252.0f, scale, face.lift(), z, back, light, pupil, face.rimPupil(), z - 0.1f, stair);
            }
            if (wing.size() >= 3) {
                this.fan(spot, buffer, wing, eye, 0.0f, 0.0f, 176.0f, 252.0f, scale, face.lift(), z, light);
                this.rim(spot, buffer, wing, eye, 0.0f, 0.0f, 176.0f, 252.0f, scale, face.lift(), z, back, light, edgeTrim, pupil, face.rimPupil(), z - 0.1f, null);
            }
            double top = eye.midY() - (double)(face.band() / 2.0f);
            double lower = eye.midY() + (double)(face.band() / 2.0f);
            Clip.Rect lens = new Clip.Rect(pupil.x() - (double)face.lensPad(), pupil.y() - (double)face.lensPad(), pupil.w() + (double)(2.0f * face.lensPad()), pupil.h() + (double)(2.0f * face.lensPad()));
            boolean lift = face.bump() > 0.0f;
            List<Clip.Point> ledgeStep = List.of();
            List<Clip.Point> ledgeStepOnPrepFlight = List.of();
            if (lift && face.lensPupil()) {
                ledgeStep = Clip.inside(window, lens);
                ledgeStepOnPrepFlight = Clip.inside(wing, lens);
            } else if (lift && face.band() > 0.0f) {
                ledgeStep = Clip.strip(window, top, lower);
            }
            this.lifts(spot, buffer, ledgeStep, eye, scale, face.lift(), zLedge, z, light, pupil, face.rimPupil(), zLedge - 0.1f);
            this.lifts(spot, buffer, ledgeStepOnPrepFlight, eye, scale, face.lift(), zLedge, z, light, pupil, face.rimPupil(), zLedge - 0.1f);
            if (face.lensPupil() && lift) {
                this.pupilOnPrep(spot, buffer, Clip.inside(windowPupil, pupil), pupil, scale, face.lift(), zLedge - 0.1f, light);
                this.pupilOnPrep(spot, buffer, Clip.inside(wingPupil, pupil), pupil, scale, face.lift(), zLedge - 0.1f, light);
                this.shine2(spot, buffer, windowPupil, wingPupil, pupil, face, scale, zLedge - 0.1f - 0.05f, light);
                continue;
            }
            this.pupilOnPrep(spot, buffer, Clip.inside(wingPupil, pupil), pupil, scale, face.lift(), z - 0.1f, light);
            List<Clip.Point> seen = Clip.inside(windowPupil, pupil);
            if (seen.size() < 3) continue;
            if (ledgeStep.isEmpty()) {
                this.fan(spot, buffer, seen, pupil, 176.0f, 0.0f, 80.0f, 80.0f, scale, face.lift(), z - 0.1f, light);
                this.shine2(spot, buffer, windowPupil, wingPupil, pupil, face, scale, z - 0.1f - 0.05f, light);
                continue;
            }
            this.pupilOnPrep(spot, buffer, Clip.strip(seen, top, lower), pupil, scale, face.lift(), zLedge - 0.1f, light);
            this.pupilOnPrep(spot, buffer, Clip.above(seen, top), pupil, scale, face.lift(), z - 0.1f, light);
            this.pupilOnPrep(spot, buffer, Clip.below(seen, lower), pupil, scale, face.lift(), z - 0.1f, light);
            this.shine2(spot, buffer, windowPupil, wingPupil, pupil, face, scale, zLedge - 0.1f - 0.05f, light);
        }
        // Draw through the RenderLayer itself: it owns startDrawing/endDrawing, so the
        // fixed-function state is set up and torn down exactly like the body draw and
        // cannot leak into GUI/menus.
        EYES_LAYER.draw(eyeBuffer, 0, 0, 0);
        if (lasers) {
            for (e = 0; e < 2; ++e) {
                if (whereEye[e] == null) continue;
                this.laser(spot, buffers, whereEye[e], wherePupil[e], scale, face.lift(), -4.0f - face.ahead() - face.thick(), face.sweep(), e == 0);
            }
        }
        if (who instanceof BoryaEntity && (m = (borya = (BoryaEntity)who).veinScale()) > 0.0f) {
            this.vein(spot, buffers, m);
        }
        pose.pop();
    }

    private void vein(MatrixStack.Entry spot, VertexConsumerProvider buffers, float scale) {
        VertexConsumer buffer = buffers.getBuffer(VEIN_LAYER);
        float h = 1.6f * scale / 2.0f;
        float z = -0.28875f;
        float x0 = (2.4f - h) / 16.0f;
        float x1 = (2.4f + h) / 16.0f;
        float y0 = (-6.4f - h) / 16.0f;
        float y1 = (-6.4f + h) / 16.0f;
        int light = 0xF000F0;
        buffer.vertex(spot.getModel(), x0, y0, z).color(255, 255, 255, 255).texture(0.0f, 0.0f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(spot.getNormal(), 0.0f, 0.0f, -1.0f).next();
        buffer.vertex(spot.getModel(), x0, y1, z).color(255, 255, 255, 255).texture(0.0f, 1.0f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(spot.getNormal(), 0.0f, 0.0f, -1.0f).next();
        buffer.vertex(spot.getModel(), x1, y1, z).color(255, 255, 255, 255).texture(1.0f, 1.0f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(spot.getNormal(), 0.0f, 0.0f, -1.0f).next();
        buffer.vertex(spot.getModel(), x1, y0, z).color(255, 255, 255, 255).texture(1.0f, 0.0f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(spot.getNormal(), 0.0f, 0.0f, -1.0f).next();
    }

    private static List<Clip.Point> forPupil(List<Clip.Point> strict, List<Clip.Point> free, double stock) {
        if (strict.size() < 3 || free.size() < 3) {
            return strict;
        }
        double top = Double.MAX_VALUE;
        double lower = -1.7976931348623157E308;
        for (Clip.Point tr : strict) {
            top = Math.min(top, tr.y());
            lower = Math.max(lower, tr.y());
        }
        List<Clip.Point> out = Clip.below(free, top - stock);
        return (out = Clip.above(out, lower + stock)).size() < 3 ? strict : out;
    }

    private static double sizeShine(double widthPupil, double heightPupil, Face faceSkin) {
        double share2 = (widthPupil - (double)faceSkin.glintFrom()) / 40.0;
        if (share2 <= 0.0 || faceSkin.glintSize() <= 0.0f) {
            return 0.0;
        }
        double size = widthPupil * (double)faceSkin.glintSize() / 100.0 * Math.min(1.0, share2);
        return Math.min(size, Math.min(widthPupil, heightPupil) * 0.8);
    }

    private static Clip.Rect shine(Clip.Rect pupil, double size, Face faceSkin, boolean far) {
        double aside = faceSkin.glintX() * (float)(far ? -1 : 1);
        double upward = faceSkin.glintY() * (float)(far ? -1 : 1);
        double withX = pupil.midX() + aside * (pupil.w() - size) / 2.0;
        double withY = pupil.midY() + upward * (pupil.h() - size) / 2.0;
        return new Clip.Rect(withX - size / 2.0, withY - size / 2.0, size, size);
    }

    private void shine2(MatrixStack.Entry spot, VertexConsumer buffer, List<Clip.Point> window, List<Clip.Point> wing, Clip.Rect pupil, Face faceSkin, double scale, float z, int light) {
        double[] dArray;
        double size = FaceLayer.sizeShine(pupil.w(), pupil.h(), faceSkin);
        if (size <= 0.0) {
            return;
        }
        if (faceSkin.glintSecond() > 0.0f) {
            double[] dArray2 = new double[2];
            dArray2[0] = size;
            dArray = dArray2;
            dArray2[1] = size * (double)faceSkin.glintSecond() / 100.0;
        } else {
            double[] dArray3 = new double[1];
            dArray = dArray3;
            dArray3[0] = size;
        }
        double[] size2 = dArray;
        for (int i = 0; i < size2.length; ++i) {
            if (size2[i] <= 0.0) continue;
            Clip.Rect where = FaceLayer.shine(pupil, size2[i], faceSkin, i == 1);
            this.fan(spot, buffer, Clip.inside(window, where), where, 176.0f, 80.0f, 40.0f, 40.0f, scale, faceSkin.lift(), z, light);
            this.fan(spot, buffer, Clip.inside(wing, where), where, 176.0f, 80.0f, 40.0f, 40.0f, scale, faceSkin.lift(), z, light);
        }
    }

    private void fan(MatrixStack.Entry spot, VertexConsumer buffer, List<Clip.Point> poly, Clip.Rect from, float u0, float v0, float uw, float vh, double scale, float lift, float z, int light) {
        for (int i = 2; i < poly.size(); ++i) {
            this.put(spot, buffer, poly.get(0), from, u0, v0, uw, vh, scale, lift, z, light);
            this.put(spot, buffer, poly.get(i - 1), from, u0, v0, uw, vh, scale, lift, z, light);
            this.put(spot, buffer, poly.get(i), from, u0, v0, uw, vh, scale, lift, z, light);
            this.put(spot, buffer, poly.get(i), from, u0, v0, uw, vh, scale, lift, z, light);
        }
    }

    private float[] whereTo(T who, Face face, Vec3d point, boolean left, float partialTick, float headPitch) {
        if (!face.aiming()) {
            return new float[]{face.pupilX(), face.pupilY()};
        }
        float[] corner = Aim.pupil(MathHelper.lerp((double)partialTick, (double)((LivingEntity)who).prevX, (double)who.getX()), MathHelper.lerp((double)partialTick, (double)((LivingEntity)who).prevY, (double)who.getY()) + 1.501, MathHelper.lerp((double)partialTick, (double)((LivingEntity)who).prevZ, (double)who.getZ()), point.x, point.y, point.z, MathHelper.lerpAngleDegrees((float)partialTick, (float)((LivingEntity)who).prevHeadYaw, (float)((LivingEntity)who).headYaw), headPitch, face.eyeSideX(left), face.eyeSideY(left), face.sweep());
        return new float[]{FaceLayer.heldDown(corner[0], face), corner[1]};
    }

    private static float heldDown(float aside, Face face) {
        float bound = face.pupilReach() * face.sweep();
        return Math.max(-bound, Math.min(bound, aside));
    }

    private static double bend(double what, double offFrom, double to) {
        if (what < offFrom) {
            return offFrom + (offFrom - what) * 0.05;
        }
        if (what > to) {
            return to - (what - to) * 0.05;
        }
        return what;
    }

    private void laser(MatrixStack.Entry spot, VertexConsumerProvider buffers, Clip.Rect eye, Clip.Rect pupil, double scale, float lift, float z, float sweep, boolean left) {
        double aside = sweep > 0.0f ? (pupil.midX() - eye.midX()) / (double)sweep : 0.0;
        double upward = sweep > 0.0f ? (eye.midY() - pupil.midY()) / (double)sweep : 0.0;
        double a = Math.toRadians(aside);
        double b = Math.toRadians(upward);
        float dx = (float)(Math.sin(a) * Math.cos(b));
        float dy = (float)(-Math.sin(b));
        float dz = (float)(-Math.cos(a) * Math.cos(b));
        float x0 = (float)((pupil.midX() - 450.0) * scale);
        float y0 = (float)((pupil.midY() - 210.0) * scale) + -4.0f - lift;
        VertexConsumer lines = buffers.getBuffer(RenderLayer.getLines());
        int r = left ? 255 : 64;
        int g = left ? 64 : 255;
        lines.vertex(spot.getModel(), x0 / 16.0f, y0 / 16.0f, z / 16.0f).color(r, g, 64, 255).normal(spot.getNormal(), dx, dy, dz).next();
        lines.vertex(spot.getModel(), (x0 + dx * 640.0f) / 16.0f, (y0 + dy * 640.0f) / 16.0f, (z + dz * 640.0f) / 16.0f).color(r, g, 64, 255).normal(spot.getNormal(), dx, dy, dz).next();
    }

    private void lifts(MatrixStack.Entry spot, VertexConsumer buffer, List<Clip.Point> piece3, Clip.Rect eye, double scale, float lift, float top, float lower, int light, Clip.Rect pupil, boolean pupilThatSame, float beforePupil) {
        if (piece3.size() < 3) {
            return;
        }
        this.fan(spot, buffer, piece3, eye, 0.0f, 0.0f, 176.0f, 252.0f, scale, lift, top, light);
        this.rim(spot, buffer, piece3, eye, 0.0f, 0.0f, 176.0f, 252.0f, scale, lift, top, lower, light, pupil, pupilThatSame, beforePupil, null);
    }

    private void pupilOnPrep(MatrixStack.Entry spot, VertexConsumer buffer, List<Clip.Point> piece3, Clip.Rect pupil, double scale, float lift, float z, int light) {
        if (piece3.size() >= 3) {
            this.fan(spot, buffer, piece3, pupil, 176.0f, 0.0f, 80.0f, 80.0f, scale, lift, z, light);
        }
    }

    private void rim(MatrixStack.Entry spot, VertexConsumer buffer, List<Clip.Point> poly, Clip.Rect from, float u0, float v0, float uw, float vh, double scale, float lift, float front, float back, int light, Clip.Rect pupil, boolean pupilThatSame, float beforePupil, Stair stair) {
        this.rim(spot, buffer, poly, from, u0, v0, uw, vh, scale, lift, front, back, light, Double.NaN, pupil, pupilThatSame, beforePupil, stair);
    }

    private void rim(MatrixStack.Entry spot, VertexConsumer buffer, List<Clip.Point> poly, Clip.Rect from, float u0, float v0, float uw, float vh, double scale, float lift, float front, float back, int light, double skip, Clip.Rect pupil, boolean pupilThatSame, float beforePupil, Stair stair) {
        for (int i = 0; i < poly.size(); ++i) {
            double[] piece3;
            double dy;
            Clip.Point a = poly.get(i);
            Clip.Point b = poly.get((i + 1) % poly.size());
            double dx = b.x() - a.x();
            double length = Math.hypot(dx, dy = b.y() - a.y());
            if (length < 1.0E-6 || !Double.isNaN(skip) && Math.abs(a.x() - skip) < 1.0E-6 && Math.abs(b.x() - skip) < 1.0E-6) continue;
            float nx = (float)(dy / length);
            float ny = (float)(-dx / length);
            if (stair != null && Math.abs(a.x() - stair.edgeTrim()) < 1.0E-6 && Math.abs(b.x() - stair.edgeTrim()) < 1.0E-6) {
                this.step(spot, buffer, a, b, stair, from, u0, v0, uw, vh, scale, lift, front, back, light, nx, ny, pupil, pupilThatSame, beforePupil);
                continue;
            }
            double[] dArray = piece3 = pupilThatSame && pupil != null ? Clip.onSegment(a, b, pupil) : null;
            if (piece3 == null) {
                this.wall(spot, buffer, a, b, from, u0, v0, uw, vh, scale, lift, front, back, light, nx, ny);
                continue;
            }
            Clip.Point with0 = Clip.along(a, b, piece3[0]);
            Clip.Point with1 = Clip.along(a, b, piece3[1]);
            if (piece3[0] > 1.0E-6) {
                this.wall(spot, buffer, a, with0, from, u0, v0, uw, vh, scale, lift, front, back, light, nx, ny);
            }
            this.wall(spot, buffer, with0, with1, pupil, 176.0f, 0.0f, 80.0f, 80.0f, scale, lift, beforePupil, back, light, nx, ny);
            if (!(piece3[1] < 0.999999)) continue;
            this.wall(spot, buffer, with1, b, from, u0, v0, uw, vh, scale, lift, front, back, light, nx, ny);
        }
    }

    private void step(MatrixStack.Entry spot, VertexConsumer buffer, Clip.Point a, Clip.Point b, Stair with, Clip.Rect from, float u0, float v0, float uw, float vh, double scale, float lift, float front, float back, int light, float nx, float ny, Clip.Rect pupil, boolean pupilThatSame, float beforePupil) {
        double[] stripe = Clip.band(a, b, with.top(), with.lower());
        for (double[] edge : new double[][]{{0.0, stripe[0]}, {stripe[1], 1.0}}) {
            double[] covered;
            if (edge[1] - edge[0] < 1.0E-6) continue;
            Clip.Point p0 = Clip.along(a, b, edge[0]);
            Clip.Point p1 = Clip.along(a, b, edge[1]);
            double[] dArray = covered = pupilThatSame && pupil != null ? Clip.onSegment(p0, p1, pupil) : null;
            if (covered == null) {
                this.wall(spot, buffer, p0, p1, from, u0, v0, uw, vh, scale, lift, front, back, light, nx, ny);
                continue;
            }
            if (with.goals()) {
                if (Clip.wholeOn(p0, p1, pupil)) {
                    this.wall(spot, buffer, p0, p1, pupil, 176.0f, 0.0f, 80.0f, 80.0f, scale, lift, beforePupil, back, light, nx, ny);
                    continue;
                }
                this.wall(spot, buffer, p0, p1, from, u0, v0, uw, vh, scale, lift, front, back, light, nx, ny);
                continue;
            }
            Clip.Point with0 = Clip.along(p0, p1, covered[0]);
            Clip.Point with1 = Clip.along(p0, p1, covered[1]);
            if (covered[0] > 1.0E-6) {
                this.wall(spot, buffer, p0, with0, from, u0, v0, uw, vh, scale, lift, front, back, light, nx, ny);
            }
            this.wall(spot, buffer, with0, with1, pupil, 176.0f, 0.0f, 80.0f, 80.0f, scale, lift, beforePupil, back, light, nx, ny);
            if (!(covered[1] < 0.999999)) continue;
            this.wall(spot, buffer, with1, p1, from, u0, v0, uw, vh, scale, lift, front, back, light, nx, ny);
        }
    }

    private void wall(MatrixStack.Entry spot, VertexConsumer buffer, Clip.Point a, Clip.Point b, Clip.Rect from, float u0, float v0, float uw, float vh, double scale, float lift, float front, float back, int light, float nx, float ny) {
        if (Math.hypot(b.x() - a.x(), b.y() - a.y()) < 1.0E-6) {
            return;
        }
        double inDeeper = 0.04 * Math.min(from.w(), from.h());
        Clip.Point aDeeper = new Clip.Point(a.x() - (double)nx * inDeeper, a.y() - (double)ny * inDeeper);
        Clip.Point bDeeper = new Clip.Point(b.x() - (double)nx * inDeeper, b.y() - (double)ny * inDeeper);
        this.put(spot, buffer, a, a, from, u0, v0, uw, vh, scale, lift, front, light, nx, ny, 0.0f);
        this.put(spot, buffer, b, b, from, u0, v0, uw, vh, scale, lift, front, light, nx, ny, 0.0f);
        this.put(spot, buffer, b, bDeeper, from, u0, v0, uw, vh, scale, lift, back, light, nx, ny, 0.0f);
        this.put(spot, buffer, a, aDeeper, from, u0, v0, uw, vh, scale, lift, back, light, nx, ny, 0.0f);
    }

    private void put(MatrixStack.Entry spot, VertexConsumer buffer, Clip.Point point, Clip.Rect from, float u0, float v0, float uw, float vh, double scale, float lift, float z, int light) {
        this.put(spot, buffer, point, point, from, u0, v0, uw, vh, scale, lift, z, light, 0.0f, 0.0f, -1.0f);
    }

    private void put(MatrixStack.Entry spot, VertexConsumer buffer, Clip.Point place3, Clip.Point fromWhere, Clip.Rect from, float u0, float v0, float uw, float vh, double scale, float lift, float z, int light, float nx, float ny, float nz) {
        float x = (float)((place3.x() - 450.0) * scale);
        float y = (float)((place3.y() - 210.0) * scale) + -4.0f - lift;
        double ux = FaceLayer.bend(fromWhere.x(), from.x(), from.right());
        double uy = FaceLayer.bend(fromWhere.y(), from.y(), from.bottom());
        float u = (u0 + (float)((ux - from.x()) / from.w()) * uw) / 256.0f;
        float v = (v0 + (float)((uy - from.y()) / from.h()) * vh) / 256.0f;
        buffer.vertex(spot.getModel(), x / 16.0f, y / 16.0f, z / 16.0f).color(255, 255, 255, 255).texture(u, v).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(spot.getNormal(), nx, ny, nz).next();
    }

    @ClientOnly
    private record Stair(double edgeTrim, double top, double lower, boolean goals) {
    }


}

