/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.face;

import net.donila.friend.face.Clip;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Vec3d;

public record Face(float pupilX, float pupilY, float pupilW, float pupilH, boolean aiming, float aimX, float aimY, float aimZ, float leftUp, float leftUpTilt, float leftDown, float leftDownTilt, float rightUp, float rightUpTilt, float rightDown, float rightDownTilt, float eyeW, float eyeH, float gap, float band, float bump, float flare, float flareH, float reach, boolean lensPupil, float lensPad, float sweep, float eyeSpeed, float pupilTime, float lidTime, float glintFrom, float glintSize, float glintX, float glintY, float glintSecond, boolean alive, float sway, float swayAlive, float swayWait, float swayPause, float swaySpeed, boolean swaySmooth, int trick, int trickId, float trickHold, float hurtBack, boolean rimPupil, boolean rimWhole, float spread, float lift, float ahead, float thick, int blink) {
    public static final long BLINK_MILLIS = 233L;
    public static final float BLINK_DEPTH = 96.0f;
    public static final Face CALM = new Face(0.0f, 0.0f, 231.0f, 248.0f, false, 0.0f, 0.0f, 0.0f, 6.0f, 0.0f, 4.0f, 0.0f, 6.0f, 0.0f, 4.0f, 0.0f, 320.5f, 503.5f, 270.5f, 244.5f, 0.0f, 0.64f, 276.5f, 1.0f, true, 0.0f, 1.5f, 500.0f, 0.03f, 0.07f, 240.0f, 22.0f, -0.45f, -0.45f, 45.0f, false, 5.0f, 35.0f, 1.2f, 0.5f, 40.0f, false, 0, 0, 0.35f, 3.0f, true, true, 8.0f, -0.95f, -0.83f, 0.89f, 0);
    public static final double HEAD_PIVOT = 1.501;
    public static final float FACE_MID_Y = -4.0f;

    public float leftUpWith(float blinkAmount) {
        return Math.min(100.0f, this.leftUp + blinkAmount);
    }

    public float rightUpWith(float blinkAmount) {
        return Math.min(100.0f, this.rightUp + blinkAmount);
    }

    public Face withBlink(int id) {
        return new Face(this.pupilX, this.pupilY, this.pupilW, this.pupilH, this.aiming, this.aimX, this.aimY, this.aimZ, this.leftUp, this.leftUpTilt, this.leftDown, this.leftDownTilt, this.rightUp, this.rightUpTilt, this.rightDown, this.rightDownTilt, this.eyeW, this.eyeH, this.gap, this.band, this.bump, this.flare, this.flareH, this.reach, this.lensPupil, this.lensPad, this.sweep, this.eyeSpeed, this.pupilTime, this.lidTime, this.glintFrom, this.glintSize, this.glintX, this.glintY, this.glintSecond, this.alive, this.sway, this.swayAlive, this.swayWait, this.swayPause, this.swaySpeed, this.swaySmooth, this.trick, this.trickId, this.trickHold, this.hurtBack, this.rimPupil, this.rimWhole, this.spread, this.lift, this.ahead, this.thick, id);
    }

    public Face withUpperLidsPlus(float lower) {
        return lower <= 0.0f ? this : this.withUpperLids(Math.min(100.0f, this.leftUp + lower), Math.min(100.0f, this.rightUp + lower));
    }

    public Face withUpperLids(float left, float right) {
        if (this.leftUp == left && this.rightUp == right) {
            return this;
        }
        return new Face(this.pupilX, this.pupilY, this.pupilW, this.pupilH, this.aiming, this.aimX, this.aimY, this.aimZ, left, this.leftUpTilt, this.leftDown, this.leftDownTilt, right, this.rightUpTilt, this.rightDown, this.rightDownTilt, this.eyeW, this.eyeH, this.gap, this.band, this.bump, this.flare, this.flareH, this.reach, this.lensPupil, this.lensPad, this.sweep, this.eyeSpeed, this.pupilTime, this.lidTime, this.glintFrom, this.glintSize, this.glintX, this.glintY, this.glintSecond, this.alive, this.sway, this.swayAlive, this.swayWait, this.swayPause, this.swaySpeed, this.swaySmooth, this.trick, this.trickId, this.trickHold, this.hurtBack, this.rimPupil, this.rimWhole, this.spread, this.lift, this.ahead, this.thick, this.blink);
    }

    public Face withUpperLids(float howMany) {
        if (this.leftUp == howMany && this.rightUp == howMany) {
            return this;
        }
        return new Face(this.pupilX, this.pupilY, this.pupilW, this.pupilH, this.aiming, this.aimX, this.aimY, this.aimZ, howMany, this.leftUpTilt, this.leftDown, this.leftDownTilt, howMany, this.rightUpTilt, this.rightDown, this.rightDownTilt, this.eyeW, this.eyeH, this.gap, this.band, this.bump, this.flare, this.flareH, this.reach, this.lensPupil, this.lensPad, this.sweep, this.eyeSpeed, this.pupilTime, this.lidTime, this.glintFrom, this.glintSize, this.glintX, this.glintY, this.glintSecond, this.alive, this.sway, this.swayAlive, this.swayWait, this.swayPause, this.swaySpeed, this.swaySmooth, this.trick, this.trickId, this.trickHold, this.hurtBack, this.rimPupil, this.rimWhole, this.spread, this.lift, this.ahead, this.thick, this.blink);
    }

    public Face withTrick(int which, int number, float hold2) {
        if (which == this.trick && number == this.trickId && hold2 == this.trickHold) {
            return this;
        }
        return new Face(this.pupilX, this.pupilY, this.pupilW, this.pupilH, this.aiming, this.aimX, this.aimY, this.aimZ, this.leftUp, this.leftUpTilt, this.leftDown, this.leftDownTilt, this.rightUp, this.rightUpTilt, this.rightDown, this.rightDownTilt, this.eyeW, this.eyeH, this.gap, this.band, this.bump, this.flare, this.flareH, this.reach, this.lensPupil, this.lensPad, this.sweep, this.eyeSpeed, this.pupilTime, this.lidTime, this.glintFrom, this.glintSize, this.glintX, this.glintY, this.glintSecond, this.alive, this.sway, this.swayAlive, this.swayWait, this.swayPause, this.swaySpeed, this.swaySmooth, which, number, hold2, this.hurtBack, this.rimPupil, this.rimWhole, this.spread, this.lift, this.ahead, this.thick, this.blink);
    }

    public Face withTrick(int which, int number) {
        if (which == this.trick && number == this.trickId) {
            return this;
        }
        return new Face(this.pupilX, this.pupilY, this.pupilW, this.pupilH, this.aiming, this.aimX, this.aimY, this.aimZ, this.leftUp, this.leftUpTilt, this.leftDown, this.leftDownTilt, this.rightUp, this.rightUpTilt, this.rightDown, this.rightDownTilt, this.eyeW, this.eyeH, this.gap, this.band, this.bump, this.flare, this.flareH, this.reach, this.lensPupil, this.lensPad, this.sweep, this.eyeSpeed, this.pupilTime, this.lidTime, this.glintFrom, this.glintSize, this.glintX, this.glintY, this.glintSecond, this.alive, this.sway, this.swayAlive, this.swayWait, this.swayPause, this.swaySpeed, this.swaySmooth, which, number, this.trickHold, this.hurtBack, this.rimPupil, this.rimWhole, this.spread, this.lift, this.ahead, this.thick, this.blink);
    }

    public Face looking(Vec3d at, boolean alive) {
        return new Face(this.pupilX, this.pupilY, this.pupilW, this.pupilH, true, (float)at.x, (float)at.y, (float)at.z, this.leftUp, this.leftUpTilt, this.leftDown, this.leftDownTilt, this.rightUp, this.rightUpTilt, this.rightDown, this.rightDownTilt, this.eyeW, this.eyeH, this.gap, this.band, this.bump, this.flare, this.flareH, this.reach, this.lensPupil, this.lensPad, this.sweep, this.eyeSpeed, this.pupilTime, this.lidTime, this.glintFrom, this.glintSize, this.glintX, this.glintY, this.glintSecond, alive, this.sway, this.swayAlive, this.swayWait, this.swayPause, this.swaySpeed, this.swaySmooth, this.trick, this.trickId, this.trickHold, this.hurtBack, this.rimPupil, this.rimWhole, this.spread, this.lift, this.ahead, this.thick, this.blink);
    }

    public Clip.Rect eye(boolean left) {
        return Clip.eye(left, this.eyeW, this.eyeH, this.gap);
    }

    public double eyeSideX(boolean left) {
        return (this.eye(left).midX() - 450.0) * this.inCell() / 16.0;
    }

    public double eyeSideY(boolean left) {
        return -((this.eye(left).midY() - 210.0) * this.inCell() + -4.0 - (double)this.lift) / 16.0;
    }

    private double inCell() {
        return (double)this.spread / 900.0;
    }

    public float pupilReach() {
        if (this.sweep <= 0.0f) {
            return Float.MAX_VALUE;
        }
        float inNumbers = Math.max(0.0f, (float)(this.eye(true).w() - (double)this.pupilW) / 2.0f);
        return inNumbers / this.sweep;
    }

    public NbtCompound save() {
        NbtCompound tag = new NbtCompound();
        tag.putFloat("зх", this.pupilX);
        tag.putFloat("зу", this.pupilY);
        tag.putBoolean("целимся", this.aiming);
        tag.putFloat("цх", this.aimX);
        tag.putFloat("цу", this.aimY);
        tag.putFloat("цз", this.aimZ);
        tag.putFloat("зш", this.pupilW);
        tag.putFloat("зв", this.pupilH);
        tag.putFloat("лвв", this.leftUp);
        tag.putFloat("лвн", this.leftUpTilt);
        tag.putFloat("лнв", this.leftDown);
        tag.putFloat("лнн", this.leftDownTilt);
        tag.putFloat("пвв", this.rightUp);
        tag.putFloat("пвн", this.rightUpTilt);
        tag.putFloat("пнв", this.rightDown);
        tag.putFloat("пнн", this.rightDownTilt);
        tag.putFloat("гш", this.eyeW);
        tag.putFloat("гв", this.eyeH);
        tag.putFloat("промежуток", this.gap);
        tag.putFloat("полоса", this.band);
        tag.putFloat("выступ", this.bump);
        tag.putFloat("вылет", this.flare);
        tag.putFloat("вылетВысота", this.flareH);
        tag.putFloat("заход", this.reach);
        tag.putBoolean("поЗрачку", this.lensPupil);
        tag.putFloat("запас", this.lensPad);
        tag.putFloat("размах", this.sweep);
        tag.putFloat("скоростьЗрачка", this.eyeSpeed);
        tag.putFloat("размерЗа", this.pupilTime);
        tag.putFloat("векиЗа", this.lidTime);
        tag.putFloat("бликОт", this.glintFrom);
        tag.putFloat("бликРазмер", this.glintSize);
        tag.putFloat("бликХ", this.glintX);
        tag.putFloat("бликУ", this.glintY);
        tag.putFloat("бликВторой", this.glintSecond);
        tag.putBoolean("живая", this.alive);
        tag.putFloat("плавРазмах", this.sway);
        tag.putFloat("плавНаЖивом", this.swayAlive);
        tag.putFloat("плавЖдёт", this.swayWait);
        tag.putFloat("плавПауза", this.swayPause);
        tag.putFloat("плавСкорость", this.swaySpeed);
        tag.putBoolean("плавРовно", this.swaySmooth);
        tag.putInt("выходка", this.trick);
        tag.putInt("выходкаНомер", this.trickId);
        tag.putFloat("выходкаДержит", this.trickHold);
        tag.putFloat("отпускатьЗа", this.hurtBack);
        tag.putBoolean("торецЗрачком", this.rimPupil);
        tag.putBoolean("торецЦеликом", this.rimWhole);
        tag.putFloat("ширина", this.spread);
        tag.putFloat("выше", this.lift);
        tag.putFloat("вперёд", this.ahead);
        tag.putFloat("толщина", this.thick);
        tag.putInt("моргание", this.blink);
        return tag;
    }

    public static Face load(NbtCompound tag) {
        if (tag == null || tag.isEmpty()) {
            return CALM;
        }
        return new Face(Face.get(tag, "зх", Face.CALM.pupilX), Face.get(tag, "зу", Face.CALM.pupilY), Face.get(tag, "зш", Face.CALM.pupilW), Face.get(tag, "зв", Face.CALM.pupilH), tag.contains("целимся") && tag.getBoolean("целимся"), Face.get(tag, "цх", 0.0f), Face.get(tag, "цу", 0.0f), Face.get(tag, "цз", 0.0f), Face.get(tag, "лвв", Face.CALM.leftUp), Face.get(tag, "лвн", Face.CALM.leftUpTilt), Face.get(tag, "лнв", Face.CALM.leftDown), Face.get(tag, "лнн", Face.CALM.leftDownTilt), Face.get(tag, "пвв", Face.CALM.rightUp), Face.get(tag, "пвн", Face.CALM.rightUpTilt), Face.get(tag, "пнв", Face.CALM.rightDown), Face.get(tag, "пнн", Face.CALM.rightDownTilt), Face.get(tag, "гш", Face.CALM.eyeW), Face.get(tag, "гв", Face.CALM.eyeH), Face.get(tag, "промежуток", Face.CALM.gap), Face.get(tag, "полоса", Face.CALM.band), Face.get(tag, "выступ", Face.CALM.bump), Face.get(tag, "вылет", Face.CALM.flare), Face.get(tag, "вылетВысота", Face.CALM.flareH), Face.get(tag, "заход", Face.CALM.reach), tag.contains("поЗрачку") ? tag.getBoolean("поЗрачку") : Face.CALM.lensPupil, Face.get(tag, "запас", Face.CALM.lensPad), Face.get(tag, "размах", Face.CALM.sweep), Face.get(tag, "скоростьЗрачка", Face.CALM.eyeSpeed), Face.get(tag, "размерЗа", Face.CALM.pupilTime), Face.get(tag, "векиЗа", Face.CALM.lidTime), Face.get(tag, "бликОт", Face.CALM.glintFrom), Face.get(tag, "бликРазмер", Face.CALM.glintSize), Face.get(tag, "бликХ", Face.CALM.glintX), Face.get(tag, "бликУ", Face.CALM.glintY), Face.get(tag, "бликВторой", Face.CALM.glintSecond), tag.contains("живая") && tag.getBoolean("живая"), Face.get(tag, "плавРазмах", Face.CALM.sway), Face.get(tag, "плавНаЖивом", Face.CALM.swayAlive), Face.get(tag, "плавЖдёт", Face.CALM.swayWait), Face.get(tag, "плавПауза", Face.CALM.swayPause), Face.get(tag, "плавСкорость", Face.CALM.swaySpeed), tag.contains("плавРовно") ? tag.getBoolean("плавРовно") : Face.CALM.swaySmooth, tag.getInt("выходка"), tag.getInt("выходкаНомер"), Face.get(tag, "выходкаДержит", Face.CALM.trickHold), Face.get(tag, "отпускатьЗа", Face.CALM.hurtBack), !tag.contains("торецЗрачком") || tag.getBoolean("торецЗрачком"), tag.contains("торецЦеликом") && tag.getBoolean("торецЦеликом"), Face.get(tag, "ширина", Face.CALM.spread), Face.get(tag, "выше", Face.CALM.lift), Face.get(tag, "вперёд", Face.CALM.ahead), Face.get(tag, "толщина", Face.CALM.thick), tag.getInt("моргание"));
    }

    private static float get(NbtCompound tag, String key, float fallback) {
        return tag.contains(key) ? tag.getFloat(key) : fallback;
    }
}

