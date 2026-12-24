package net.donila.friend.face;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;

public record Face(
    float pupilX,
    float pupilY,
    float pupilW,
    float pupilH,
    boolean aiming,
    float aimX,
    float aimY,
    float aimZ,
    float leftUp,
    float leftUpTilt,
    float leftDown,
    float leftDownTilt,
    float rightUp,
    float rightUpTilt,
    float rightDown,
    float rightDownTilt,
    float eyeW,
    float eyeH,
    float gap,
    float band,
    float bump,
    float flare,
    float flareH,
    float reach,
    boolean lensPupil,
    float lensPad,
    float sweep,
    float eyeSpeed,
    float pupilTime,
    float lidTime,
    float glintFrom,
    float glintSize,
    float glintX,
    float glintY,
    float glintSecond,
    boolean alive,
    float sway,
    float swayAlive,
    float swayWait,
    float swayPause,
    float swaySpeed,
    boolean swaySmooth,
    int trick,
    int trickId,
    float trickHold,
    float hurtBack,
    boolean rimPupil,
    boolean rimWhole,
    float spread,
    float lift,
    float ahead,
    float thick,
    int blink
) {
    public static final long BLINK_MILLIS = 233L;
    public static final float BLINK_DEPTH = 96.0F;
    public static final Face CALM = new Face(
        0.0F,
        0.0F,
        231.0F,
        248.0F,
        false,
        0.0F,
        0.0F,
        0.0F,
        6.0F,
        0.0F,
        4.0F,
        0.0F,
        6.0F,
        0.0F,
        4.0F,
        0.0F,
        320.5F,
        503.5F,
        270.5F,
        244.5F,
        0.0F,
        0.64F,
        276.5F,
        1.0F,
        true,
        0.0F,
        1.5F,
        500.0F,
        0.03F,
        0.07F,
        240.0F,
        22.0F,
        -0.45F,
        -0.45F,
        45.0F,
        false,
        5.0F,
        35.0F,
        1.2F,
        0.5F,
        40.0F,
        false,
        0,
        0,
        0.35F,
        3.0F,
        true,
        true,
        8.0F,
        -0.95F,
        -0.83F,
        0.89F,
        0
    );
    public static final double HEAD_PIVOT = 1.501;
    public static final float FACE_MID_Y = -4.0F;

    public float leftUpWith(float blinkAmount) {
        return Math.min(100.0F, this.leftUp + blinkAmount);
    }

    public float rightUpWith(float blinkAmount) {
        return Math.min(100.0F, this.rightUp + blinkAmount);
    }

    public Face withBlink(int id) {
        return new Face(
            this.pupilX,
            this.pupilY,
            this.pupilW,
            this.pupilH,
            this.aiming,
            this.aimX,
            this.aimY,
            this.aimZ,
            this.leftUp,
            this.leftUpTilt,
            this.leftDown,
            this.leftDownTilt,
            this.rightUp,
            this.rightUpTilt,
            this.rightDown,
            this.rightDownTilt,
            this.eyeW,
            this.eyeH,
            this.gap,
            this.band,
            this.bump,
            this.flare,
            this.flareH,
            this.reach,
            this.lensPupil,
            this.lensPad,
            this.sweep,
            this.eyeSpeed,
            this.pupilTime,
            this.lidTime,
            this.glintFrom,
            this.glintSize,
            this.glintX,
            this.glintY,
            this.glintSecond,
            this.alive,
            this.sway,
            this.swayAlive,
            this.swayWait,
            this.swayPause,
            this.swaySpeed,
            this.swaySmooth,
            this.trick,
            this.trickId,
            this.trickHold,
            this.hurtBack,
            this.rimPupil,
            this.rimWhole,
            this.spread,
            this.lift,
            this.ahead,
            this.thick,
            id
        );
    }

    public Face withUpperLidsPlus(float lower) {
        return lower <= 0.0F ? this : this.withUpperLids(Math.min(100.0F, this.leftUp + lower), Math.min(100.0F, this.rightUp + lower));
    }

    public Face withUpperLids(float left, float right) {
        return this.leftUp == left && this.rightUp == right
            ? this
            : new Face(
                this.pupilX,
                this.pupilY,
                this.pupilW,
                this.pupilH,
                this.aiming,
                this.aimX,
                this.aimY,
                this.aimZ,
                left,
                this.leftUpTilt,
                this.leftDown,
                this.leftDownTilt,
                right,
                this.rightUpTilt,
                this.rightDown,
                this.rightDownTilt,
                this.eyeW,
                this.eyeH,
                this.gap,
                this.band,
                this.bump,
                this.flare,
                this.flareH,
                this.reach,
                this.lensPupil,
                this.lensPad,
                this.sweep,
                this.eyeSpeed,
                this.pupilTime,
                this.lidTime,
                this.glintFrom,
                this.glintSize,
                this.glintX,
                this.glintY,
                this.glintSecond,
                this.alive,
                this.sway,
                this.swayAlive,
                this.swayWait,
                this.swayPause,
                this.swaySpeed,
                this.swaySmooth,
                this.trick,
                this.trickId,
                this.trickHold,
                this.hurtBack,
                this.rimPupil,
                this.rimWhole,
                this.spread,
                this.lift,
                this.ahead,
                this.thick,
                this.blink
            );
    }

    public Face withUpperLids(float howMany) {
        return this.leftUp == howMany && this.rightUp == howMany
            ? this
            : new Face(
                this.pupilX,
                this.pupilY,
                this.pupilW,
                this.pupilH,
                this.aiming,
                this.aimX,
                this.aimY,
                this.aimZ,
                howMany,
                this.leftUpTilt,
                this.leftDown,
                this.leftDownTilt,
                howMany,
                this.rightUpTilt,
                this.rightDown,
                this.rightDownTilt,
                this.eyeW,
                this.eyeH,
                this.gap,
                this.band,
                this.bump,
                this.flare,
                this.flareH,
                this.reach,
                this.lensPupil,
                this.lensPad,
                this.sweep,
                this.eyeSpeed,
                this.pupilTime,
                this.lidTime,
                this.glintFrom,
                this.glintSize,
                this.glintX,
                this.glintY,
                this.glintSecond,
                this.alive,
                this.sway,
                this.swayAlive,
                this.swayWait,
                this.swayPause,
                this.swaySpeed,
                this.swaySmooth,
                this.trick,
                this.trickId,
                this.trickHold,
                this.hurtBack,
                this.rimPupil,
                this.rimWhole,
                this.spread,
                this.lift,
                this.ahead,
                this.thick,
                this.blink
            );
    }

    public Face withTrick(int which, int number, float hold2) {
        return which == this.trick && number == this.trickId && hold2 == this.trickHold
            ? this
            : new Face(
                this.pupilX,
                this.pupilY,
                this.pupilW,
                this.pupilH,
                this.aiming,
                this.aimX,
                this.aimY,
                this.aimZ,
                this.leftUp,
                this.leftUpTilt,
                this.leftDown,
                this.leftDownTilt,
                this.rightUp,
                this.rightUpTilt,
                this.rightDown,
                this.rightDownTilt,
                this.eyeW,
                this.eyeH,
                this.gap,
                this.band,
                this.bump,
                this.flare,
                this.flareH,
                this.reach,
                this.lensPupil,
                this.lensPad,
                this.sweep,
                this.eyeSpeed,
                this.pupilTime,
                this.lidTime,
                this.glintFrom,
                this.glintSize,
                this.glintX,
                this.glintY,
                this.glintSecond,
                this.alive,
                this.sway,
                this.swayAlive,
                this.swayWait,
                this.swayPause,
                this.swaySpeed,
                this.swaySmooth,
                which,
                number,
                hold2,
                this.hurtBack,
                this.rimPupil,
                this.rimWhole,
                this.spread,
                this.lift,
                this.ahead,
                this.thick,
                this.blink
            );
    }

    public Face withTrick(int which, int number) {
        return which == this.trick && number == this.trickId
            ? this
            : new Face(
                this.pupilX,
                this.pupilY,
                this.pupilW,
                this.pupilH,
                this.aiming,
                this.aimX,
                this.aimY,
                this.aimZ,
                this.leftUp,
                this.leftUpTilt,
                this.leftDown,
                this.leftDownTilt,
                this.rightUp,
                this.rightUpTilt,
                this.rightDown,
                this.rightDownTilt,
                this.eyeW,
                this.eyeH,
                this.gap,
                this.band,
                this.bump,
                this.flare,
                this.flareH,
                this.reach,
                this.lensPupil,
                this.lensPad,
                this.sweep,
                this.eyeSpeed,
                this.pupilTime,
                this.lidTime,
                this.glintFrom,
                this.glintSize,
                this.glintX,
                this.glintY,
                this.glintSecond,
                this.alive,
                this.sway,
                this.swayAlive,
                this.swayWait,
                this.swayPause,
                this.swaySpeed,
                this.swaySmooth,
                which,
                number,
                this.trickHold,
                this.hurtBack,
                this.rimPupil,
                this.rimWhole,
                this.spread,
                this.lift,
                this.ahead,
                this.thick,
                this.blink
            );
    }

    public Face looking(Vec3 at, boolean alive) {
        return new Face(
            this.pupilX,
            this.pupilY,
            this.pupilW,
            this.pupilH,
            true,
            (float)at.x,
            (float)at.y,
            (float)at.z,
            this.leftUp,
            this.leftUpTilt,
            this.leftDown,
            this.leftDownTilt,
            this.rightUp,
            this.rightUpTilt,
            this.rightDown,
            this.rightDownTilt,
            this.eyeW,
            this.eyeH,
            this.gap,
            this.band,
            this.bump,
            this.flare,
            this.flareH,
            this.reach,
            this.lensPupil,
            this.lensPad,
            this.sweep,
            this.eyeSpeed,
            this.pupilTime,
            this.lidTime,
            this.glintFrom,
            this.glintSize,
            this.glintX,
            this.glintY,
            this.glintSecond,
            alive,
            this.sway,
            this.swayAlive,
            this.swayWait,
            this.swayPause,
            this.swaySpeed,
            this.swaySmooth,
            this.trick,
            this.trickId,
            this.trickHold,
            this.hurtBack,
            this.rimPupil,
            this.rimWhole,
            this.spread,
            this.lift,
            this.ahead,
            this.thick,
            this.blink
        );
    }

    public Clip.Rect eye(boolean left) {
        return Clip.eye(left, this.eyeW, this.eyeH, this.gap);
    }

    public double eyeSideX(boolean left) {
        return (this.eye(left).midX() - 450.0) * this.inCell() / 16.0;
    }

    public double eyeSideY(boolean left) {
        return -((this.eye(left).midY() - 210.0) * this.inCell() + -4.0 - this.lift) / 16.0;
    }

    private double inCell() {
        return this.spread / 900.0;
    }

    public float pupilReach() {
        if (this.sweep <= 0.0F) {
            return Float.MAX_VALUE;
        }

        float inNumbers = Math.max(0.0F, (float)(this.eye(true).w() - this.pupilW) / 2.0F);
        return inNumbers / this.sweep;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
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

    public static Face load(CompoundTag tag) {
        return tag != null && !tag.isEmpty()
            ? new Face(
                get(tag, "зх", CALM.pupilX),
                get(tag, "зу", CALM.pupilY),
                get(tag, "зш", CALM.pupilW),
                get(tag, "зв", CALM.pupilH),
                tag.contains("целимся") && tag.getBoolean("целимся"),
                get(tag, "цх", 0.0F),
                get(tag, "цу", 0.0F),
                get(tag, "цз", 0.0F),
                get(tag, "лвв", CALM.leftUp),
                get(tag, "лвн", CALM.leftUpTilt),
                get(tag, "лнв", CALM.leftDown),
                get(tag, "лнн", CALM.leftDownTilt),
                get(tag, "пвв", CALM.rightUp),
                get(tag, "пвн", CALM.rightUpTilt),
                get(tag, "пнв", CALM.rightDown),
                get(tag, "пнн", CALM.rightDownTilt),
                get(tag, "гш", CALM.eyeW),
                get(tag, "гв", CALM.eyeH),
                get(tag, "промежуток", CALM.gap),
                get(tag, "полоса", CALM.band),
                get(tag, "выступ", CALM.bump),
                get(tag, "вылет", CALM.flare),
                get(tag, "вылетВысота", CALM.flareH),
                get(tag, "заход", CALM.reach),
                tag.contains("поЗрачку") ? tag.getBoolean("поЗрачку") : CALM.lensPupil,
                get(tag, "запас", CALM.lensPad),
                get(tag, "размах", CALM.sweep),
                get(tag, "скоростьЗрачка", CALM.eyeSpeed),
                get(tag, "размерЗа", CALM.pupilTime),
                get(tag, "векиЗа", CALM.lidTime),
                get(tag, "бликОт", CALM.glintFrom),
                get(tag, "бликРазмер", CALM.glintSize),
                get(tag, "бликХ", CALM.glintX),
                get(tag, "бликУ", CALM.glintY),
                get(tag, "бликВторой", CALM.glintSecond),
                tag.contains("живая") && tag.getBoolean("живая"),
                get(tag, "плавРазмах", CALM.sway),
                get(tag, "плавНаЖивом", CALM.swayAlive),
                get(tag, "плавЖдёт", CALM.swayWait),
                get(tag, "плавПауза", CALM.swayPause),
                get(tag, "плавСкорость", CALM.swaySpeed),
                tag.contains("плавРовно") ? tag.getBoolean("плавРовно") : CALM.swaySmooth,
                tag.getInt("выходка"),
                tag.getInt("выходкаНомер"),
                get(tag, "выходкаДержит", CALM.trickHold),
                get(tag, "отпускатьЗа", CALM.hurtBack),
                !tag.contains("торецЗрачком") || tag.getBoolean("торецЗрачком"),
                tag.contains("торецЦеликом") && tag.getBoolean("торецЦеликом"),
                get(tag, "ширина", CALM.spread),
                get(tag, "выше", CALM.lift),
                get(tag, "вперёд", CALM.ahead),
                get(tag, "толщина", CALM.thick),
                tag.getInt("моргание")
            )
            : CALM;
    }

    private static float get(CompoundTag tag, String key, float fallback) {
        return tag.contains(key) ? tag.getFloat(key) : fallback;
    }
}
