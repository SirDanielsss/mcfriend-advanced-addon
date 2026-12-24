package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.face.Aim;
import net.donila.friend.face.Clip;
import net.donila.friend.face.Eyes;
import net.donila.friend.face.Face;
import net.donila.friend.face.Faced;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

@ClientOnly
public class FaceLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
    private static final ResourceLocation EYES = McFriend.id("textures/entity/peeper_eyes.png");
    private static final ResourceLocation VEIN = McFriend.id("textures/entity/vein.png");
    private static final float VEIN_X = 2.4F;
    private static final float VEIN_Y = -6.4F;
    private static final float VEIN_SIZE = 1.6F;
    private static final double CANVAS_W = 900.0;
    private static final double CANVAS_H = 420.0;
    private static final float FACE_Z = -4.0F;
    private static final float FACE_MID_Y = -4.0F;
    private static final float PUPIL_AHEAD = 0.1F;
    private static final float SEAM = 0.5F;
    private static final float SHEET = 256.0F;
    private static final float WHITE_U = 0.0F;
    private static final float WHITE_V = 0.0F;
    private static final float WHITE_W = 176.0F;
    private static final float WHITE_H = 252.0F;
    private static final float PUPIL_U = 176.0F;
    private static final float PUPIL_V = 0.0F;
    private static final float PUPIL_W = 80.0F;
    private static final float PUPIL_H = 80.0F;
    private static final float GLINT_U = 176.0F;
    private static final float GLINT_V = 80.0F;
    private static final float GLINT_W = 40.0F;
    private static final float GLINT_H = 40.0F;
    private static final float SHINE_AHEAD = 0.05F;
    private static volatile boolean lasers;
    private static final float LASER = 640.0F;
    private static final double OVERLAP = 40.0;
    private static final double SQUEEZE = 0.05;

    public static void lasers(boolean on) {
        lasers = on;
    }

    public FaceLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    public void render(
        PoseStack pose,
        MultiBufferSource buffers,
        int packedLight,
        T who,
        float limbSwing,
        float limbSwingAmount,
        float partialTick,
        float ageInTicks,
        float netHeadYaw,
        float headPitch
    ) {
        if (who instanceof Faced faced && !who.isInvisible()) {
            Eyes eye2 = faced.eyes();
            Face face = eye2.face();
            if (face != null) {
                double scale = face.spread() / 900.0;
                int light = 15728880;
                float blink = eye2.blinkAmount();
                VertexConsumer buffer = buffers.getBuffer(RenderType.entityCutoutNoCull(EYES));
                pose.pushPose();
                ((HumanoidModel)this.getParentModel()).head.translateAndRotate(pose);
                Pose spot = pose.last();
                Clip.Rect[] whereEye = new Clip.Rect[2];
                Clip.Rect[] wherePupil = new Clip.Rect[2];
                Vec3 point = new Vec3(face.aimX(), face.aimY(), face.aimZ());
                int who2 = eye2.goalsWho();
                if (face.aiming() && who2 >= 0) {
                    Entity beast = who.level().getEntity(who2);
                    Vec3 head = beast == null ? null : Heads.where(beast, partialTick);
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

                for (int e = 0; e < 2; e++) {
                    boolean left = e == 0;
                    Clip.Rect eye = face.eye(left);
                    float up = Math.min(100.0F, eye2.eyelidTop(left) + eye2.anticTop(left) + blink);
                    float upTilt = eye2.tiltTop(left) + eye2.anticTiltTop(left);
                    float down = eye2.eyelidLower(left) + eye2.anticLower(left);
                    float downTilt = eye2.tiltLower(left) + eye2.anticTiltLower(left);
                    double launch = scale > 0.0 ? face.flare() / scale : 0.0;
                    float move2X = eye2.pupilH(left) + (eye2.swimAside2() + eye2.anticAside()) * face.sweep();
                    if (face.aiming()) {
                        move2X = heldDown(move2X, face);
                    }

                    float move2By = eye2.pupilBy(left) + (eye2.swimAloft2() + eye2.anticAloft()) * face.sweep();
                    float GAP_N = eye2.anticGapN();
                    float pupilSh = eye2.widthPupil() + (28.0F - eye2.widthPupil()) * GAP_N;
                    float pupilIn = eye2.heightPupil() + (293.0F - eye2.heightPupil()) * GAP_N;
                    float width = 1.0F + 0.35F * eye2.anticWidth();
                    pupilSh *= width;
                    pupilIn *= width;
                    Clip.Rect pupil = Clip.pupil(eye, move2X, move2By, pupilSh, pupilIn, launch * face.reach(), left);
                    whereEye[e] = eye;
                    wherePupil[e] = pupil;
                    List<Clip.Point> window = Clip.window(eye, up, upTilt, down, downTilt);
                    double stock = eye.h() * 0.5 / 100.0;
                    List<Clip.Point> windowPupil = forPupil(window, Clip.window(eye, up - 0.5F, upTilt, down - 0.5F, downTilt), stock);
                    if (window.size() >= 3) {
                        float back = -4.0F - face.ahead();
                        float z = back - face.thick();
                        float zLedge = z - face.bump();
                        this.fan(spot, buffer, window, eye, 0.0F, 0.0F, 176.0F, 252.0F, scale, face.lift(), z, light);
                        double edgeTrim = left ? eye.x() : eye.right();
                        List<Clip.Point> wing = List.of();
                        List<Clip.Point> wingPupil = List.of();
                        if (launch > 0.0 && face.flareH() > 0.0F) {
                            Clip.Rect fromTheSide = new Clip.Rect(left ? edgeTrim - launch : edgeTrim, eye.midY() - face.flareH() / 2.0F, launch, face.flareH());
                            wing = Clip.window(fromTheSide, eye, up, upTilt, down, downTilt);
                            wingPupil = forPupil(wing, Clip.window(fromTheSide, eye, up - 0.5F, upTilt, down - 0.5F, downTilt), stock);
                        }

                        FaceLayer.Stair stair = wing.size() >= 3
                            ? new FaceLayer.Stair(edgeTrim, eye.midY() - face.flareH() / 2.0F, eye.midY() + face.flareH() / 2.0F, face.rimWhole())
                            : null;
                        if (face.thick() > 0.0F) {
                            this.rim(
                                spot,
                                buffer,
                                window,
                                eye,
                                0.0F,
                                0.0F,
                                176.0F,
                                252.0F,
                                scale,
                                face.lift(),
                                z,
                                back,
                                light,
                                pupil,
                                face.rimPupil(),
                                z - 0.1F,
                                stair
                            );
                        }

                        if (wing.size() >= 3) {
                            this.fan(spot, buffer, wing, eye, 0.0F, 0.0F, 176.0F, 252.0F, scale, face.lift(), z, light);
                            this.rim(
                                spot,
                                buffer,
                                wing,
                                eye,
                                0.0F,
                                0.0F,
                                176.0F,
                                252.0F,
                                scale,
                                face.lift(),
                                z,
                                back,
                                light,
                                edgeTrim,
                                pupil,
                                face.rimPupil(),
                                z - 0.1F,
                                null
                            );
                        }

                        double top = eye.midY() - face.band() / 2.0F;
                        double lower = eye.midY() + face.band() / 2.0F;
                        Clip.Rect lens = new Clip.Rect(
                            pupil.x() - face.lensPad(), pupil.y() - face.lensPad(), pupil.w() + 2.0F * face.lensPad(), pupil.h() + 2.0F * face.lensPad()
                        );
                        boolean lift = face.bump() > 0.0F;
                        List<Clip.Point> ledgeStep = List.of();
                        List<Clip.Point> ledgeStepOnPrepFlight = List.of();
                        if (lift && face.lensPupil()) {
                            ledgeStep = Clip.inside(window, lens);
                            ledgeStepOnPrepFlight = Clip.inside(wing, lens);
                        } else if (lift && face.band() > 0.0F) {
                            ledgeStep = Clip.strip(window, top, lower);
                        }

                        this.lifts(spot, buffer, ledgeStep, eye, scale, face.lift(), zLedge, z, light, pupil, face.rimPupil(), zLedge - 0.1F);
                        this.lifts(spot, buffer, ledgeStepOnPrepFlight, eye, scale, face.lift(), zLedge, z, light, pupil, face.rimPupil(), zLedge - 0.1F);
                        if (face.lensPupil() && lift) {
                            this.pupilOnPrep(spot, buffer, Clip.inside(windowPupil, pupil), pupil, scale, face.lift(), zLedge - 0.1F, light);
                            this.pupilOnPrep(spot, buffer, Clip.inside(wingPupil, pupil), pupil, scale, face.lift(), zLedge - 0.1F, light);
                            this.shine2(spot, buffer, windowPupil, wingPupil, pupil, face, scale, zLedge - 0.1F - 0.05F, light);
                        } else {
                            this.pupilOnPrep(spot, buffer, Clip.inside(wingPupil, pupil), pupil, scale, face.lift(), z - 0.1F, light);
                            List<Clip.Point> seen = Clip.inside(windowPupil, pupil);
                            if (seen.size() >= 3) {
                                if (ledgeStep.isEmpty()) {
                                    this.fan(spot, buffer, seen, pupil, 176.0F, 0.0F, 80.0F, 80.0F, scale, face.lift(), z - 0.1F, light);
                                    this.shine2(spot, buffer, windowPupil, wingPupil, pupil, face, scale, z - 0.1F - 0.05F, light);
                                } else {
                                    this.pupilOnPrep(spot, buffer, Clip.strip(seen, top, lower), pupil, scale, face.lift(), zLedge - 0.1F, light);
                                    this.pupilOnPrep(spot, buffer, Clip.above(seen, top), pupil, scale, face.lift(), z - 0.1F, light);
                                    this.pupilOnPrep(spot, buffer, Clip.below(seen, lower), pupil, scale, face.lift(), z - 0.1F, light);
                                    this.shine2(spot, buffer, windowPupil, wingPupil, pupil, face, scale, zLedge - 0.1F - 0.05F, light);
                                }
                            }
                        }
                    }
                }

                if (lasers) {
                    for (int e = 0; e < 2; e++) {
                        if (whereEye[e] != null) {
                            this.laser(spot, buffers, whereEye[e], wherePupil[e], scale, face.lift(), -4.0F - face.ahead() - face.thick(), face.sweep(), e == 0);
                        }
                    }
                }

                if (who instanceof BoryaEntity borya) {
                    float m = borya.veinScale();
                    if (m > 0.0F) {
                        this.vein(spot, buffers, m);
                    }
                }

                pose.popPose();
            }
        }
    }

    private void vein(Pose spot, MultiBufferSource buffers, float scale) {
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityCutoutNoCull(VEIN));
        float h = 1.6F * scale / 2.0F;
        float z = -0.28875F;
        float x0 = (2.4F - h) / 16.0F;
        float x1 = (2.4F + h) / 16.0F;
        float y0 = (-6.4F - h) / 16.0F;
        float y1 = (-6.4F + h) / 16.0F;
        int light = 15728880;
        buffer.vertex(spot.pose(), x0, y0, z).color(-1).uv(0.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0.0F, 0.0F, -1.0F).endVertex();
        buffer.vertex(spot.pose(), x0, y1, z).color(-1).uv(0.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0.0F, 0.0F, -1.0F).endVertex();
        buffer.vertex(spot.pose(), x1, y1, z).color(-1).uv(1.0F, 1.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0.0F, 0.0F, -1.0F).endVertex();
        buffer.vertex(spot.pose(), x1, y0, z).color(-1).uv(1.0F, 0.0F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0.0F, 0.0F, -1.0F).endVertex();
    }

    private static List<Clip.Point> forPupil(List<Clip.Point> strict, List<Clip.Point> free, double stock) {
        if (strict.size() >= 3 && free.size() >= 3) {
            double top = Double.MAX_VALUE;
            double lower = -Double.MAX_VALUE;

            for (Clip.Point tr : strict) {
                top = Math.min(top, tr.y());
                lower = Math.max(lower, tr.y());
            }

            List<Clip.Point> out = Clip.below(free, top - stock);
            out = Clip.above(out, lower + stock);
            return out.size() < 3 ? strict : out;
        } else {
            return strict;
        }
    }

    private static double sizeShine(double widthPupil, double heightPupil, Face faceSkin) {
        double share2 = (widthPupil - faceSkin.glintFrom()) / 40.0;
        if (!(share2 <= 0.0) && !(faceSkin.glintSize() <= 0.0F)) {
            double size = widthPupil * faceSkin.glintSize() / 100.0 * Math.min(1.0, share2);
            return Math.min(size, Math.min(widthPupil, heightPupil) * 0.8);
        } else {
            return 0.0;
        }
    }

    private static Clip.Rect shine(Clip.Rect pupil, double size, Face faceSkin, boolean far) {
        double aside = faceSkin.glintX() * (far ? -1 : 1);
        double upward = faceSkin.glintY() * (far ? -1 : 1);
        double withX = pupil.midX() + aside * (pupil.w() - size) / 2.0;
        double withY = pupil.midY() + upward * (pupil.h() - size) / 2.0;
        return new Clip.Rect(withX - size / 2.0, withY - size / 2.0, size, size);
    }

    private void shine2(
        Pose spot, VertexConsumer buffer, List<Clip.Point> window, List<Clip.Point> wing, Clip.Rect pupil, Face faceSkin, double scale, float z, int light
    ) {
        double size = sizeShine(pupil.w(), pupil.h(), faceSkin);
        if (!(size <= 0.0)) {
            double[] size2 = faceSkin.glintSecond() > 0.0F ? new double[]{size, size * faceSkin.glintSecond() / 100.0} : new double[]{size};

            for (int i = 0; i < size2.length; i++) {
                if (!(size2[i] <= 0.0)) {
                    Clip.Rect where = shine(pupil, size2[i], faceSkin, i == 1);
                    this.fan(spot, buffer, Clip.inside(window, where), where, 176.0F, 80.0F, 40.0F, 40.0F, scale, faceSkin.lift(), z, light);
                    this.fan(spot, buffer, Clip.inside(wing, where), where, 176.0F, 80.0F, 40.0F, 40.0F, scale, faceSkin.lift(), z, light);
                }
            }
        }
    }

    private void fan(
        Pose spot,
        VertexConsumer buffer,
        List<Clip.Point> poly,
        Clip.Rect from,
        float u0,
        float v0,
        float uw,
        float vh,
        double scale,
        float lift,
        float z,
        int light
    ) {
        for (int i = 2; i < poly.size(); i++) {
            this.put(spot, buffer, poly.get(0), from, u0, v0, uw, vh, scale, lift, z, light);
            this.put(spot, buffer, poly.get(i - 1), from, u0, v0, uw, vh, scale, lift, z, light);
            this.put(spot, buffer, poly.get(i), from, u0, v0, uw, vh, scale, lift, z, light);
            this.put(spot, buffer, poly.get(i), from, u0, v0, uw, vh, scale, lift, z, light);
        }
    }

    private float[] whereTo(T who, Face face, Vec3 point, boolean left, float partialTick, float headPitch) {
        if (!face.aiming()) {
            return new float[]{face.pupilX(), face.pupilY()};
        }

        float[] corner = Aim.pupil(
            Mth.lerp(partialTick, who.xo, who.getX()),
            Mth.lerp(partialTick, who.yo, who.getY()) + 1.501,
            Mth.lerp(partialTick, who.zo, who.getZ()),
            point.x,
            point.y,
            point.z,
            Mth.rotLerp(partialTick, who.yHeadRotO, who.yHeadRot),
            headPitch,
            face.eyeSideX(left),
            face.eyeSideY(left),
            face.sweep()
        );
        return new float[]{heldDown(corner[0], face), corner[1]};
    }

    private static float heldDown(float aside, Face face) {
        float bound = face.pupilReach() * face.sweep();
        return Math.max(-bound, Math.min(bound, aside));
    }

    private static double bend(double what, double offFrom, double to) {
        if (what < offFrom) {
            return offFrom + (offFrom - what) * 0.05;
        } else {
            return what > to ? to - (what - to) * 0.05 : what;
        }
    }

    private void laser(Pose spot, MultiBufferSource buffers, Clip.Rect eye, Clip.Rect pupil, double scale, float lift, float z, float sweep, boolean left) {
        double aside = sweep > 0.0F ? (pupil.midX() - eye.midX()) / sweep : 0.0;
        double upward = sweep > 0.0F ? (eye.midY() - pupil.midY()) / sweep : 0.0;
        double a = Math.toRadians(aside);
        double b = Math.toRadians(upward);
        float dx = (float)(Math.sin(a) * Math.cos(b));
        float dy = (float)(-Math.sin(b));
        float dz = (float)(-Math.cos(a) * Math.cos(b));
        float x0 = (float)((pupil.midX() - 450.0) * scale);
        float y0 = (float)((pupil.midY() - 210.0) * scale) + -4.0F - lift;
        VertexConsumer lines = buffers.getBuffer(RenderType.lines());
        int r = left ? 255 : 64;
        int g = left ? 64 : 255;
        lines.vertex(spot.pose(), x0 / 16.0F, y0 / 16.0F, z / 16.0F).color(r, g, 64, 255).normal(dx, dy, dz).endVertex();
        lines.vertex(spot.pose(), (x0 + dx * 640.0F) / 16.0F, (y0 + dy * 640.0F) / 16.0F, (z + dz * 640.0F) / 16.0F).color(r, g, 64, 255).normal(dx, dy, dz).endVertex();
    }

    private void lifts(
        Pose spot,
        VertexConsumer buffer,
        List<Clip.Point> piece3,
        Clip.Rect eye,
        double scale,
        float lift,
        float top,
        float lower,
        int light,
        Clip.Rect pupil,
        boolean pupilThatSame,
        float beforePupil
    ) {
        if (piece3.size() >= 3) {
            this.fan(spot, buffer, piece3, eye, 0.0F, 0.0F, 176.0F, 252.0F, scale, lift, top, light);
            this.rim(spot, buffer, piece3, eye, 0.0F, 0.0F, 176.0F, 252.0F, scale, lift, top, lower, light, pupil, pupilThatSame, beforePupil, null);
        }
    }

    private void pupilOnPrep(Pose spot, VertexConsumer buffer, List<Clip.Point> piece3, Clip.Rect pupil, double scale, float lift, float z, int light) {
        if (piece3.size() >= 3) {
            this.fan(spot, buffer, piece3, pupil, 176.0F, 0.0F, 80.0F, 80.0F, scale, lift, z, light);
        }
    }

    private void rim(
        Pose spot,
        VertexConsumer buffer,
        List<Clip.Point> poly,
        Clip.Rect from,
        float u0,
        float v0,
        float uw,
        float vh,
        double scale,
        float lift,
        float front,
        float back,
        int light,
        Clip.Rect pupil,
        boolean pupilThatSame,
        float beforePupil,
        FaceLayer.Stair stair
    ) {
        this.rim(spot, buffer, poly, from, u0, v0, uw, vh, scale, lift, front, back, light, Double.NaN, pupil, pupilThatSame, beforePupil, stair);
    }

    private void rim(
        Pose spot,
        VertexConsumer buffer,
        List<Clip.Point> poly,
        Clip.Rect from,
        float u0,
        float v0,
        float uw,
        float vh,
        double scale,
        float lift,
        float front,
        float back,
        int light,
        double skip,
        Clip.Rect pupil,
        boolean pupilThatSame,
        float beforePupil,
        FaceLayer.Stair stair
    ) {
        for (int i = 0; i < poly.size(); i++) {
            Clip.Point a = poly.get(i);
            Clip.Point b = poly.get((i + 1) % poly.size());
            double dx = b.x() - a.x();
            double dy = b.y() - a.y();
            double length = Math.hypot(dx, dy);
            if (!(length < 1.0E-6) && (Double.isNaN(skip) || !(Math.abs(a.x() - skip) < 1.0E-6) || !(Math.abs(b.x() - skip) < 1.0E-6))) {
                float nx = (float)(dy / length);
                float ny = (float)(-dx / length);
                if (stair != null && Math.abs(a.x() - stair.edgeTrim()) < 1.0E-6 && Math.abs(b.x() - stair.edgeTrim()) < 1.0E-6) {
                    this.step(
                        spot, buffer, a, b, stair, from, u0, v0, uw, vh, scale, lift, front, back, light, nx, ny, pupil, pupilThatSame, beforePupil
                    );
                } else {
                    double[] piece3 = pupilThatSame && pupil != null ? Clip.onSegment(a, b, pupil) : null;
                    if (piece3 == null) {
                        this.wall(spot, buffer, a, b, from, u0, v0, uw, vh, scale, lift, front, back, light, nx, ny);
                    } else {
                        Clip.Point with0 = Clip.along(a, b, piece3[0]);
                        Clip.Point with1 = Clip.along(a, b, piece3[1]);
                        if (piece3[0] > 1.0E-6) {
                            this.wall(spot, buffer, a, with0, from, u0, v0, uw, vh, scale, lift, front, back, light, nx, ny);
                        }

                        this.wall(spot, buffer, with0, with1, pupil, 176.0F, 0.0F, 80.0F, 80.0F, scale, lift, beforePupil, back, light, nx, ny);
                        if (piece3[1] < 0.999999) {
                            this.wall(spot, buffer, with1, b, from, u0, v0, uw, vh, scale, lift, front, back, light, nx, ny);
                        }
                    }
                }
            }
        }
    }

    private void step(
        Pose spot,
        VertexConsumer buffer,
        Clip.Point a,
        Clip.Point b,
        FaceLayer.Stair with,
        Clip.Rect from,
        float u0,
        float v0,
        float uw,
        float vh,
        double scale,
        float lift,
        float front,
        float back,
        int light,
        float nx,
        float ny,
        Clip.Rect pupil,
        boolean pupilThatSame,
        float beforePupil
    ) {
        double[] stripe = Clip.band(a, b, with.top(), with.lower());

        for (double[] edge : new double[][]{{0.0, stripe[0]}, {stripe[1], 1.0}}) {
            if (!(edge[1] - edge[0] < 1.0E-6)) {
                Clip.Point p0 = Clip.along(a, b, edge[0]);
                Clip.Point p1 = Clip.along(a, b, edge[1]);
                double[] covered = pupilThatSame && pupil != null ? Clip.onSegment(p0, p1, pupil) : null;
                if (covered == null) {
                    this.wall(spot, buffer, p0, p1, from, u0, v0, uw, vh, scale, lift, front, back, light, nx, ny);
                } else if (with.goals()) {
                    if (Clip.wholeOn(p0, p1, pupil)) {
                        this.wall(spot, buffer, p0, p1, pupil, 176.0F, 0.0F, 80.0F, 80.0F, scale, lift, beforePupil, back, light, nx, ny);
                    } else {
                        this.wall(spot, buffer, p0, p1, from, u0, v0, uw, vh, scale, lift, front, back, light, nx, ny);
                    }
                } else {
                    Clip.Point with0 = Clip.along(p0, p1, covered[0]);
                    Clip.Point with1 = Clip.along(p0, p1, covered[1]);
                    if (covered[0] > 1.0E-6) {
                        this.wall(spot, buffer, p0, with0, from, u0, v0, uw, vh, scale, lift, front, back, light, nx, ny);
                    }

                    this.wall(spot, buffer, with0, with1, pupil, 176.0F, 0.0F, 80.0F, 80.0F, scale, lift, beforePupil, back, light, nx, ny);
                    if (covered[1] < 0.999999) {
                        this.wall(spot, buffer, with1, p1, from, u0, v0, uw, vh, scale, lift, front, back, light, nx, ny);
                    }
                }
            }
        }
    }

    private void wall(
        Pose spot,
        VertexConsumer buffer,
        Clip.Point a,
        Clip.Point b,
        Clip.Rect from,
        float u0,
        float v0,
        float uw,
        float vh,
        double scale,
        float lift,
        float front,
        float back,
        int light,
        float nx,
        float ny
    ) {
        if (!(Math.hypot(b.x() - a.x(), b.y() - a.y()) < 1.0E-6)) {
            double inDeeper = 0.04 * Math.min(from.w(), from.h());
            Clip.Point aDeeper = new Clip.Point(a.x() - nx * inDeeper, a.y() - ny * inDeeper);
            Clip.Point bDeeper = new Clip.Point(b.x() - nx * inDeeper, b.y() - ny * inDeeper);
            this.put(spot, buffer, a, a, from, u0, v0, uw, vh, scale, lift, front, light, nx, ny, 0.0F);
            this.put(spot, buffer, b, b, from, u0, v0, uw, vh, scale, lift, front, light, nx, ny, 0.0F);
            this.put(spot, buffer, b, bDeeper, from, u0, v0, uw, vh, scale, lift, back, light, nx, ny, 0.0F);
            this.put(spot, buffer, a, aDeeper, from, u0, v0, uw, vh, scale, lift, back, light, nx, ny, 0.0F);
        }
    }

    private void put(
        Pose spot,
        VertexConsumer buffer,
        Clip.Point point,
        Clip.Rect from,
        float u0,
        float v0,
        float uw,
        float vh,
        double scale,
        float lift,
        float z,
        int light
    ) {
        this.put(spot, buffer, point, point, from, u0, v0, uw, vh, scale, lift, z, light, 0.0F, 0.0F, -1.0F);
    }

    private void put(
        Pose spot,
        VertexConsumer buffer,
        Clip.Point place3,
        Clip.Point fromWhere,
        Clip.Rect from,
        float u0,
        float v0,
        float uw,
        float vh,
        double scale,
        float lift,
        float z,
        int light,
        float nx,
        float ny,
        float nz
    ) {
        float x = (float)((place3.x() - 450.0) * scale);
        float y = (float)((place3.y() - 210.0) * scale) + -4.0F - lift;
        double ux = bend(fromWhere.x(), from.x(), from.right());
        double uy = bend(fromWhere.y(), from.y(), from.bottom());
        float u = (u0 + (float)((ux - from.x()) / from.w()) * uw) / 256.0F;
        float v = (v0 + (float)((uy - from.y()) / from.h()) * vh) / 256.0F;
        buffer.vertex(spot.pose(), x / 16.0F, y / 16.0F, z / 16.0F).color(-1).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(nx, ny, nz).endVertex();
    }

    @ClientOnly
    private record Stair(double edgeTrim, double top, double lower, boolean goals) {
    }
}
