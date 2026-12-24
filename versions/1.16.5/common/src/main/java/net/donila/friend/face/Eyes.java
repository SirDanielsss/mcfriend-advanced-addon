/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.face;
import net.donila.friend.shim.Vecs;
import net.donila.friend.shim.Heads;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.donila.friend.debug.FromWhere;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.face.Aim;
import net.donila.friend.face.Blink;
import net.donila.friend.face.EyeWand;
import net.donila.friend.face.Face;
import net.donila.friend.face.FacePanel;
import net.donila.friend.face.Trick;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.task.Faint;
import net.donila.friend.task.Gaze;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class Eyes {
    private final MobEntity who;
    private final TrackedData<NbtCompound> FACE;
    private boolean headMy = true;
    private Doll doll;
    private Entity offFromDoesWho;
    private Vec3d offFromDoesWhere;
    private boolean offFromDoesAlive;
    private boolean offFromDoesEye;
    private String fromWhereGaze;
    private String fromWhereFaceSkin;
    private Vec3d feet;
    private boolean feetWork;
    private int feetTick = Integer.MIN_VALUE;
    private Vec3d flinchWhereTo;
    private int flinchTick = 0;
    private boolean flinchNow = false;
    private boolean flinchUrgent = true;
    private boolean flinchHead = false;
    private boolean flinchLookOver = false;
    private Entity guards;
    private static final float AGAIN_TOOK_OUT = 15.0f;
    private boolean trackPast;
    private boolean taskPast;
    private Vec3d resultGoals;
    private String resultWhose = "";
    private int goalsWho = -1;
    private int sentWho = -1;
    private int clientWho = -1;
    private float lastCorner = Float.MAX_VALUE;
    private Face face = Face.CALM;
    private long blinkStarted = 0L;
    private Integer blinkKnown = null;
    private Entity hurt;
    private Vec3d hurtWhere;
    private int lookOnPrepHurt = 0;
    private static final int LOOKED_AROUND_ON_PREP_RUN = 10;
    private static final int RELEASE_ON_PREP_RUN = 4;
    private boolean urgent = false;
    private int release = 0;
    private int releaseAll = 1;
    private float sentDream = -1.0f;
    private float dreamClient;
    static final double DREAM_WITH = 5.0;
    static final float DREAM_EYELID = 40.0f;
    private static final float TIRED_HEAD = 12.0f;
    private static final float TIRED_BOUND = 18.0f;
    private static final float TILT_DOWN = 35.0f;
    static final float UP_ON_PREP_YOU_DAT = 65.0f;
    static final float DOWN_ON_PREP_YOU_DAT = 65.0f;
    static final float UP_ON_PREP_SKY = 25.0f;
    static final double SKY_FAR = 64.0;
    private final float[] tail = new float[12];
    private double tailWith = -1.0;
    private float tailBehind = 0.2f;
    private int anticWhichKnow = 0;
    private long clockTick = Long.MIN_VALUE;
    private long clockNano;
    private double clockWas;
    private static final double WATCH_RANGE = 32.0;
    private static final int WATCH_LOG = 100;
    private static final boolean WRITER_GAZE = false;
    private Vec3d writtenGoals;
    private int writerTick;
    private static final float STRAIGHT = 3.0f;
    private static final int HEAD_AFTER_EYE = 3;
    private boolean leadHead = false;
    private int askewTick = 0;
    private boolean offFromNeck = false;
    private Vec3d pastTenseDirection = null;
    private int blinkOffFromGaze = 0;
    private static final int OFF_FROM_GAZE_NOT_OFTEN = 20;
    private int offFromGazeWait = 0;
    private static final int BLINK_REST = 5;
    private static final int IDLE_FLOOR = 20;
    private int rested = 0;
    private int toNext = -1;
    private int doubleAcrossPrep = 0;
    private int notBlinkTick = 0;
    private static final double HOLD_AHEAD = 16.0;
    private static final float EYE_STOCK = 5.0f;
    private static final int RAMP = 5;
    private static final float TAIL = 20.0f;
    private static final float TAIL_STEP = 2.5f;
    private int tickLead = 0;
    private float speedAside = 1.0f;
    private float speedTilt = 1.0f;
    private float wasTurns;
    private float wasTilt;
    private int wasTick = Integer.MIN_VALUE;
    private static final double ON_PREP_MOVE = 0.05;
    private float brakingNow = 1.0f;
    private boolean placesHead = false;
    private boolean tiltWound = false;
    private float tiltNow;
    private boolean pupilWound = false;
    private float zLh;
    private float zLu;
    private float zPh;
    private float zPu;
    private long pupilWhen;
    private boolean pupilArrived = true;
    private long arrivalWhen = 0L;
    private boolean sizeWound = false;
    private float widthNow;
    private float heightNow;
    private long sizeWhen;
    private float[] eyelidNow = null;
    private long eyelidWhen;
    private boolean eyelidRides = false;
    private float swimAside;
    private float swimAloft;
    private float swimGoalsAside;
    private float swimGoalsAloft;
    private long waitTo = 0L;
    private long swimWhen = 0L;
    private int anticWhich = 0;
    private int anticNumber = 0;
    private int toAntic = -1;
    private int anticGoTick = 0;
    private Float anticHold = null;
    private boolean anticOffFromDoes = false;
    private Integer anticKnow = null;
    private double anticBegan = -1.0;
    private final float[] anticNow = new float[12];
    private boolean anticLineSpoken;
    private int waitWhich = 0;
    private float waitHold = -1.0f;
    private boolean waitLineSpoken;
    private long waitWith;
    private boolean state;
    private boolean angry;
    private int fightFaceSkin = 0;
    private long fightTo = -4611686018427387904L;
    private static final float FIGHT_HOLD = 1.0f;
    private long requiredTo = -4611686018427387904L;

    public Eyes(MobEntity who, TrackedData<NbtCompound> key) {
        this.who = who;
        this.FACE = key;
    }

    public Eyes headOwn(boolean own2) {
        this.headMy = own2;
        return this;
    }

    public void doll(Doll doll) {
        this.doll = doll;
    }

    public String fromWhereGaze() {
        return this.fromWhereGaze;
    }

    public String fromWhereFaceSkin() {
        return this.fromWhereFaceSkin;
    }

    public void fromWhereFaceSkin(String where) {
        this.fromWhereFaceSkin = where;
    }

    public void look2(Entity who2) {
        if (this.pouts(who2)) {
            return;
        }
        this.fromWhereGaze = FromWhere.where();
        this.offFromDoesWho = who2;
        this.offFromDoesWhere = null;
        this.offFromDoesAlive = who2 instanceof LivingEntity;
        this.offFromDoesEye = false;
    }

    public void look2(Vec3d whereTo, boolean alive) {
        if (this.onPrepOfThat(whereTo)) {
            return;
        }
        this.fromWhereGaze = FromWhere.where();
        this.offFromDoesWho = null;
        this.offFromDoesWhere = whereTo;
        this.offFromDoesAlive = alive;
        this.offFromDoesEye = false;
    }

    private boolean pouts(Entity who2) {
        BoryaEntity borya;
        MobEntity mobEntity = this.who;
        return mobEntity instanceof BoryaEntity && (borya = (BoryaEntity)mobEntity).poutsOnPrep(who2) && !borya.phraseYouDat();
    }

    private boolean onPrepOfThat(Vec3d whereTo) {
        BoryaEntity borya;
        MobEntity mobEntity;
        if (whereTo == null || !((mobEntity = this.who) instanceof BoryaEntity) || (borya = (BoryaEntity)mobEntity).phraseYouDat()) {
            return false;
        }
        PlayerEntity onPrep = borya.poutsOnPrepWhomGen();
        return onPrep != null && new Vec3d(onPrep.getX(), onPrep.getEyeY(), onPrep.getZ()).squaredDistanceTo(whereTo) < 2.25;
    }

    public void look(Vec3d whereTo) {
        if (this.onPrepOfThat(whereTo)) {
            return;
        }
        this.look2(whereTo, false);
        this.offFromDoesEye = true;
        if (this.flinchTick <= 0 || !this.flinchHead) {
            this.leadHead = false;
            this.askewTick = 0;
        }
    }

    public void feet(Vec3d whereTo, boolean work) {
        this.feet = whereTo;
        this.feetWork = work;
        this.feetTick = this.who.age;
    }

    private Vec3d feetNow(boolean work) {
        return this.feet != null && this.feetWork == work && this.who.age - this.feetTick <= 1 ? this.feet : null;
    }

    public void flinch(Vec3d whereTo, int tick2) {
        this.flinchWhereTo = whereTo;
        this.flinchTick = Math.max(0, tick2);
        this.flinchUrgent = true;
        this.flinchHead = false;
        this.flinchLookOver = false;
    }

    public void lookedAround2(Vec3d whereTo, int tick2) {
        if (this.onPrepOfThat(whereTo)) {
            return;
        }
        this.flinchWhereTo = whereTo;
        this.flinchTick = Math.max(0, tick2);
        this.flinchUrgent = false;
        this.flinchHead = false;
        this.flinchLookOver = false;
    }

    public void lookHead(Vec3d whereTo, int tick2) {
        if (this.onPrepOfThat(whereTo)) {
            return;
        }
        this.lookedAround2(whereTo, tick2);
        this.flinchHead = true;
    }

    public void lookOver(Vec3d whereTo, int tick2) {
        if (this.onPrepOfThat(whereTo)) {
            return;
        }
        this.lookHead(whereTo, tick2);
        this.flinchLookOver = true;
    }

    public boolean lookedAround() {
        return this.flinchTick > 0;
    }

    public Vec3d whereToLookedAround() {
        return this.flinchTick > 0 ? this.flinchWhereTo : null;
    }

    public void guards2(Entity whomGen) {
        this.guards = whomGen;
    }

    public Entity guards() {
        return this.guards;
    }

    private boolean onPrepMoveNotTurnMore(Vec3d point, boolean wasPast) {
        double dz;
        WalkerEntity MOVE;
        if (!Gaze.BODY_BY_FEET) {
            return false;
        }
        MobEntity mobEntity = this.who;
        if (!(mobEntity instanceof WalkerEntity) || !(MOVE = (WalkerEntity)mobEntity).feetInRidesBody()) {
            return false;
        }
        double dx = point.x - this.who.getX();
        if (dx * dx + (dz = point.z - this.who.getZ()) * dz < 1.0E-4) {
            return false;
        }
        float towardGoals = (float)(MathHelper.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
        float bound = (float)Heads.maxHeadRotation(this.who) - (wasPast ? 15.0f : 0.0f);
        return Math.abs(MathHelper.wrapDegrees((float)(towardGoals - this.who.bodyYaw))) > bound;
    }

    private boolean onPrepMoveNotTurnMoreHowWas(Entity angry) {
        double dz;
        double dx = this.who.getX() - this.who.prevX;
        if (Math.hypot(dx, dz = this.who.getZ() - this.who.prevZ) <= 0.05) {
            return false;
        }
        float course = (float)(MathHelper.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
        float towardAngry = (float)(MathHelper.atan2((double)(angry.getZ() - this.who.getZ()), (double)(angry.getX() - this.who.getX())) * 57.29577951308232) - 90.0f;
        return Math.abs(MathHelper.wrapDegrees((float)(towardAngry - course))) > (float)Heads.maxHeadRotation(this.who);
    }

    public String resultPast() {
        return this.taskPast ? "цель дела головой не достать" : (this.trackPast ? "злого головой не достать" : "");
    }

    public Vec3d resultGoals() {
        return this.resultGoals;
    }

    public String resultWhose() {
        return this.resultWhose;
    }

    public Vec3d point() {
        return this.offFromDoesWho == null ? this.offFromDoesWhere : null;
    }

    public Entity who2() {
        return this.offFromDoesWho;
    }

    public boolean eye3() {
        return this.offFromDoesEye;
    }

    public boolean leadHead2() {
        return this.leadHead;
    }

    public int goalsWho() {
        return this.clientWho;
    }

    public void release2() {
        this.fromWhereGaze = FromWhere.where();
        this.offFromDoesWho = null;
        this.offFromDoesWhere = null;
        this.offFromDoesEye = false;
        this.lastCorner = Float.MAX_VALUE;
    }

    public boolean onPrepGoals() {
        if (this.whereTo() == null || this.leadHead) {
            return false;
        }
        return this.lastCorner <= this.movePupil();
    }

    public float movePupil() {
        return Math.min(FacePanel.squint(), this.face.pupilReach());
    }

    private static Vec3d head(Entity who2) {
        Vec3d eye2 = new Vec3d(who2.getX(), who2.getEyeY(), who2.getZ());
        if (!(who2 instanceof AnimalEntity)) {
            return eye2;
        }
        double turns = Math.toRadians(who2.getHeadYaw());
        double AHEAD = (double)who2.getWidth() * 0.6;
        return eye2.add(-Math.sin(turns) * AHEAD, 0.0, Math.cos(turns) * AHEAD);
    }

    private Vec3d whereTo() {
        if (this.offFromDoesWho != null) {
            if (this.offFromDoesWho.removed || this.offFromDoesWho.getEntityWorld() != this.who.getEntityWorld()) {
                this.offFromDoesWho = null;
            } else {
                return Eyes.head(this.offFromDoesWho);
            }
        }
        return this.offFromDoesWhere;
    }

    public static NbtCompound began() {
        return Face.CALM.save();
    }

    public void tick() {
        boolean head;
        PlayerEntity nearby;
        Vec3d offFromDoesWhereTo;
        BoryaEntity borya;
        Vec3d whereTo;
        if (this.who.getEntityWorld().isClient) {
            if (this.anticKnow == null) {
                this.takesApartFaceSkin();
            }
            return;
        }
        Vec3d goals2 = null;
        boolean alive = false;
        this.goalsWho = -1;
        this.urgent = false;
        if (this.lookOnPrepHurt > 0) {
            --this.lookOnPrepHurt;
            whereTo = this.whereToHurt();
            if (whereTo != null) {
                goals2 = whereTo;
                alive = this.hurt != null;
                this.goalsWho = this.hurt != null ? this.hurt.getEntityId() : -1;
                this.urgent = true;
                if (this.lookOnPrepHurt == 0) {
                    BoryaEntity borya2;
                    this.releaseAll = Math.max(1, Math.round(FacePanel.face().hurtBack() * 20.0f));
                    MobEntity mobEntity = this.who;
                    if (mobEntity instanceof BoryaEntity && (borya2 = (BoryaEntity)mobEntity).runOffFromAngry()) {
                        this.releaseAll = Math.min(this.releaseAll, 4);
                    }
                    this.release = this.releaseAll;
                }
            } else {
                this.lookOnPrepHurt = 0;
                this.release = 0;
            }
        } else if (this.release > 0 && this.flinchTick > 0 && (this.flinchHead || this.who instanceof BoryaEntity && (borya = (BoryaEntity)this.who).phraseYouDat())) {
            this.release = 0;
        } else if (this.release > 0) {
            --this.release;
            Vec3d fromWhere = this.whereToHurt();
            if (fromWhere != null) {
                float share2 = Eyes.smoothOut(1.0f - (float)this.release / (float)this.releaseAll);
                goals2 = Vecs.lerp(fromWhere, this.straightBeforeSelf(), (double)share2);
                alive = false;
            } else {
                this.release = 0;
            }
        }
        this.flinchNow = false;
        if (this.flinchTick > 0) {
            --this.flinchTick;
            if (goals2 == null && this.flinchWhereTo != null) {
                goals2 = this.flinchWhereTo;
                alive = false;
                this.urgent = this.flinchUrgent;
                this.flinchNow = true;
            }
        }
        boolean offFromFeet = false;
        Vec3d work = this.feetNow(true);
        if (goals2 == null && work != null) {
            goals2 = work;
            alive = false;
            offFromFeet = true;
        }
        boolean offFromTracking = false;
        boolean angryPast = false;
        if (goals2 == null && this.guards != null) {
            if (this.guards.removed || this.guards.getEntityWorld() != this.who.getEntityWorld()) {
                this.guards = null;
            } else {
                angryPast = Gaze.BODY_BY_FEET ? this.onPrepMoveNotTurnMore(Eyes.head(this.guards), this.trackPast) : this.onPrepMoveNotTurnMoreHowWas(this.guards);
                if (!angryPast) {
                    goals2 = Eyes.head(this.guards);
                    this.goalsWho = this.guards.getEntityId();
                    alive = true;
                    offFromTracking = true;
                }
            }
        }
        this.trackPast = angryPast;
        boolean offFromDoesGoals2 = false;
        boolean goals2DoesPast = false;
        Vec3d vec3d = offFromDoesWhereTo = goals2 == null ? this.whereTo() : null;
        if (offFromDoesWhereTo != null && !(goals2DoesPast = this.onPrepMoveNotTurnMore(offFromDoesWhereTo, this.taskPast))) {
            goals2 = offFromDoesWhereTo;
            this.goalsWho = this.offFromDoesWho != null ? this.offFromDoesWho.getEntityId() : -1;
            alive = this.offFromDoesAlive;
            offFromDoesGoals2 = true;
        }
        this.taskPast = goals2DoesPast;
        Vec3d road = this.feetNow(false);
        if (road != null && this.tired()) {
            road = new Vec3d(road.x, this.who.getY(), road.z);
        }
        if (goals2 == null && road != null) {
            goals2 = road;
            alive = false;
            offFromFeet = true;
        }
        this.offFromNeck = offFromFeet;
        Vec3d offFromPointer = EyeWand.target(this.who.getEntityWorld());
        if (goals2 == null && offFromPointer != null) {
            goals2 = offFromPointer;
            alive = EyeWand.alive();
        }
        if (goals2 == null && FacePanel.watchPlayer() && (nearby = this.who.getEntityWorld().getClosestPlayer((Entity)this.who, 32.0)) != null) {
            goals2 = new Vec3d(nearby.getX(), nearby.getEyeY(), nearby.getZ());
            this.goalsWho = nearby.getEntityId();
            alive = true;
        }
        if (offFromPointer == null) {
            this.writtenGoals = null;
        }
        boolean beforeSelf = false;
        if (goals2 == null && !this.headMy && this.who.isAlive() && !this.who.isSleeping()) {
            goals2 = this.tired() ? this.underFeet() : this.straightBeforeSelf();
            alive = false;
            beforeSelf = true;
        }
        this.resultGoals = goals2;
        this.resultWhose = goals2 == null ? "" : (beforeSelf ? (this.tired() ? "под ноги, устал" : "перед собой") : (this.flinchNow ? "вздрогнул" : (work != null && goals2 == work ? "руки" : (offFromTracking ? "слежка за злым" : (offFromDoesGoals2 ? "дело" : (road != null && goals2 == road ? "дорога" : (offFromPointer != null && goals2 == offFromPointer ? "указка" : (this.lookOnPrepHurt > 0 || this.release > 0 ? "обидчик" : "игрок рядом"))))))));
        this.leadBlink(beforeSelf ? null : goals2);
        this.leadAntic();
        Face wanted = FacePanel.face().withBlink((int)(FacePanel.blinkStamp() + (long)this.blinkOffFromGaze));
        wanted = this.anticHold != null ? wanted.withTrick(this.anticWhich, this.anticNumber, this.anticHold.floatValue()) : wanted.withTrick(this.anticWhich, this.anticNumber);
        boolean fromBehindHit = this.lookOnPrepHurt > 0 || this.release > 0;
        boolean offFromDoes = this.whereTo() != null;
        boolean bl = head = goals2 != null && (fromBehindHit || this.flinchNow || offFromDoes || offFromFeet || offFromTracking || beforeSelf || this.headMy && FacePanel.turnHead());
        if (head) {
            this.leadHead3(goals2, wanted);
        } else if (goals2 != null) {
            float[] corner = this.cornerOffFromEye(goals2, this.who.getPitch(0.0f), wanted);
            this.lastCorner = Math.max(Math.abs(corner[0]), Math.abs(corner[1]));
            this.leadHead = false;
        }
        if (!head && this.headMy) {
            this.leadHead = false;
            this.askewTick = 0;
            this.tiltWound = false;
            this.who.pitch = 0.0f;
            this.who.prevPitch = 0.0f;
            this.who.setHeadYaw(this.who.bodyYaw);
            this.who.prevHeadYaw = this.who.bodyYaw;
        }
        if (goals2 != null) {
            wanted = wanted.looking(goals2, alive);
            this.written2(goals2, wanted);
        }
        float dream = this.dreamEyelid();
        wanted = wanted.withUpperLidsPlus(dream);
        if (this.eyeCloses()) {
            wanted = wanted.withTrick(0, this.anticNumber).withUpperLids(100.0f);
        }
        if (!wanted.equals(this.face) || this.goalsWho != this.sentWho || dream != this.sentDream) {
            NbtCompound bundle = wanted.save();
            bundle.putInt("кто", this.goalsWho);
            bundle.putFloat("сонные", dream);
            this.sentDream = dream;
            this.who.getDataTracker().set(this.FACE, bundle);
            this.sentWho = this.goalsWho;
            this.face = wanted;
        }
    }

    public void onPrepRun() {
        this.lookOnPrepHurt = Math.min(this.lookOnPrepHurt, 10);
        if (this.lookOnPrepHurt == 0 && this.release > 4) {
            float pastTense = 1.0f - (float)this.release / (float)this.releaseAll;
            this.release = 4;
            this.releaseAll = Math.max(this.release, Math.round((float)this.release / Math.max(0.01f, 1.0f - pastTense)));
        }
    }

    private Vec3d underFeet() {
        double turns = Math.toRadians(this.who.bodyYaw);
        return new Vec3d(this.who.getX() - Math.sin(turns) * 2.0, this.who.getY(), this.who.getZ() + Math.cos(turns) * 2.0);
    }

    private float dreamEyelid() {
        MobEntity mobEntity = this.who;
        if (!(mobEntity instanceof BoryaEntity)) {
            return 0.0f;
        }
        BoryaEntity borya = (BoryaEntity)mobEntity;
        double strength = borya.meters().value("энергия");
        if (strength >= 5.0) {
            return 0.0f;
        }
        double share2 = (5.0 - Math.max(strength, 1.0)) / 4.0;
        return Math.round(share2 * 40.0);
    }

    public float dream() {
        return this.sentDream < 0.0f ? 0.0f : this.sentDream;
    }

    public boolean eyeCloses() {
        BoryaEntity borya;
        MobEntity mobEntity;
        return this.who.isSleeping() || (mobEntity = this.who) instanceof BoryaEntity && (Faint.lying(borya = (BoryaEntity)mobEntity) || borya.perished());
    }

    private boolean tired() {
        BoryaEntity borya;
        MobEntity mobEntity = this.who;
        return mobEntity instanceof BoryaEntity && Tiredness.tired(borya = (BoryaEntity)mobEntity);
    }

    private float boundTilt() {
        float bound = FacePanel.pitchLimit();
        if (this.feetNow(true) != null) {
            return Math.max(bound, 35.0f);
        }
        if (this.flinchNow && this.flinchLookOver) {
            return Math.max(bound, 35.0f);
        }
        return this.tired() ? Math.max(bound, 18.0f) : bound;
    }

    private float boundUp(Vec3d goals2, float bound) {
        if (this.offFromDoesWho instanceof PlayerEntity) {
            return Math.max(bound, 65.0f);
        }
        if (this.flinchNow && this.flinchLookOver) {
            return Math.max(bound, 65.0f);
        }
        if (goals2.y > this.who.getEyeY() && goals2.squaredDistanceTo(new Vec3d(this.who.getX(), this.who.getEyeY(), this.who.getZ())) > 4096.0) {
            return Math.max(bound, 25.0f);
        }
        for (PlayerEntity you : this.who.getEntityWorld().getPlayers()) {
            if (!(new Vec3d(you.getX(), you.getEyeY(), you.getZ()).squaredDistanceTo(goals2) < 1.0)) continue;
            return Math.max(bound, 65.0f);
        }
        return bound;
    }

    private float boundDown(Vec3d goals2, float bound) {
        for (PlayerEntity you : this.who.getEntityWorld().getPlayers()) {
            if (!(new Vec3d(you.getX(), you.getEyeY(), you.getZ()).squaredDistanceTo(goals2) < 1.0)) continue;
            return Math.max(bound, 65.0f);
        }
        return bound;
    }

    private Vec3d straightBeforeSelf() {
        double turns = Math.toRadians(this.who.bodyYaw);
        return new Vec3d(this.who.getX() - Math.sin(turns) * 16.0, this.who.getY() + 1.501, this.who.getZ() + Math.cos(turns) * 16.0);
    }

    private static float smoothOut(float x) {
        x = Math.max(0.0f, Math.min(1.0f, x));
        return x * x * (3.0f - 2.0f * x);
    }

    private Vec3d whereToHurt() {
        if (this.hurt != null) {
            if (this.hurt.removed || this.hurt.getEntityWorld() != this.who.getEntityWorld()) {
                this.hurt = null;
            } else {
                return new Vec3d(this.hurt.getX(), this.hurt.getEyeY(), this.hurt.getZ());
            }
        }
        return this.hurtWhere;
    }

    public void hit(DamageSource fromWhere) {
        BoryaEntity borya;
        this.anticWhich = 5;
        ++this.anticNumber;
        this.anticGoTick = 0;
        this.anticHold = null;
        this.anticOffFromDoes = false;
        this.anticLineSpoken = false;
        this.woundAntic(FacePanel.trickEvery());
        this.hurt = fromWhere.getAttacker();
        this.hurtWhere = this.hurt == null ? fromWhere.getPosition() : null;
        this.lookOnPrepHurt = Math.max(1, Math.round(FacePanel.hurtLook() * 20.0f));
        MobEntity mobEntity = this.who;
        if (mobEntity instanceof BoryaEntity && (borya = (BoryaEntity)mobEntity).runOffFromAngry()) {
            this.lookOnPrepHurt = Math.min(this.lookOnPrepHurt, 10);
        }
        this.release = 0;
    }

    public void numbers2(TrackedData<?> key) {
        if (this.FACE.equals(key)) {
            this.takesApartFaceSkin();
        }
    }

    private void takesApartFaceSkin() {
        NbtCompound bundle = (NbtCompound)this.who.getDataTracker().get(this.FACE);
        this.face = Face.load(bundle);
        this.clientWho = bundle.contains("кто") ? bundle.getInt("кто") : -1;
        this.dreamClient = bundle.getFloat("сонные");
        if (this.blinkKnown == null) {
            this.blinkKnown = this.face.blink();
        } else if (this.blinkKnown.intValue() != this.face.blink()) {
            this.blinkKnown = this.face.blink();
            this.blinkStarted = System.nanoTime();
        }
        if (this.anticKnow == null) {
            this.anticKnow = this.face.trickId();
            if (this.face.trick() != 0) {
                this.anticBegan = this.clock();
            }
        } else if (this.anticKnow.intValue() != this.face.trickId()) {
            this.anticKnow = this.face.trickId();
            this.anticBegan = this.clock();
            this.tail2(this.face.trick());
        } else if (this.face.trick() == 0 && this.anticWhichKnow != 0) {
            this.tail2(0);
        }
        this.anticWhichKnow = this.face.trick();
    }

    private void tail2(int newName) {
        boolean exists = false;
        for (int i = 0; i < 12; ++i) {
            this.tail[i] = this.anticNow[i];
            exists |= this.tail[i] != 0.0f;
        }
        this.tailWith = exists ? this.clock() : -1.0;
        this.tailBehind = Trick.shiftNBehind(newName);
    }

    private double clock() {
        double now2;
        long tick = this.who.getEntityWorld().getTime();
        long nano = System.nanoTime();
        if (tick != this.clockTick) {
            this.clockTick = tick;
            this.clockNano = nano;
        }
        double share2 = Math.min(1.0, (double)(nano - this.clockNano) / 5.0E7);
        this.clockWas = now2 = Math.max(this.clockWas, ((double)tick + share2) / 20.0);
        return now2;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void leadHead3(Vec3d goals2, Face faceSkin) {
        float corner2;
        if (!this.tiltWound) {
            this.tiltNow = this.who.getPitch(0.0f);
            this.tiltWound = true;
        }
        float[] corner = this.cornerOffFromEye(goals2, this.tiltNow, faceSkin);
        float bound = this.boundTilt();
        float up = this.boundUp(goals2, bound);
        float down = this.boundDown(goals2, bound);
        float goals2Tilt = MathHelper.clamp((float)(this.tiltNow - corner[1]), (float)(-up), (float)down);
        float remainderTilt = this.tiltNow - goals2Tilt;
        this.lastCorner = corner2 = Math.max(Math.abs(corner[0]), Math.abs(remainderTilt));
        boolean head = this.flinchNow && this.flinchHead;
        boolean slightlySlightly = this.offFromDoesEye && !this.taskPast && !this.urgent && !head;
        float excessAside = 0.0f;
        float excessUpward = 0.0f;
        if (slightlySlightly) {
            float grip = Math.max(0.0f, Math.min(FacePanel.squint(), faceSkin.pupilReach()) - 5.0f);
            excessAside = Math.max(0.0f, Math.abs(corner[0]) - grip) * Math.signum(corner[0]);
            float mustUpward = Math.max(0.0f, Math.abs(corner[1]) - grip) * Math.signum(corner[1]);
            float mayTilt = MathHelper.clamp((float)(this.tiltNow - mustUpward), (float)(-up), (float)down);
            excessUpward = this.tiltNow - mayTilt;
            goals2Tilt = mayTilt;
            if (Math.max(Math.abs(excessAside), Math.abs(excessUpward)) > 3.0f) {
                ++this.askewTick;
                if (this.askewTick >= Eyes.tickEye(corner2, faceSkin)) {
                    this.leadHead = true;
                }
            } else {
                this.askewTick = 0;
                this.leadHead = false;
            }
        }
        if (!slightlySlightly) {
            if (corner2 > Math.min(FacePanel.squint(), faceSkin.pupilReach())) {
                ++this.askewTick;
                if (this.urgent || this.askewTick >= Eyes.tickEye(corner2, faceSkin)) {
                    this.leadHead = true;
                }
            } else if (corner2 > 3.0f) {
                ++this.askewTick;
                if (this.urgent || this.askewTick >= (head ? 3 : Math.round(FacePanel.patience() * 20.0f))) {
                    this.leadHead = true;
                }
            } else {
                this.askewTick = 0;
            }
        }
        if (!slightlySlightly && this.leadHead && corner2 <= 3.0f) {
            this.leadHead = false;
            this.askewTick = 0;
        }
        Vec3d whereTo = !this.leadHead ? this.whereToLook() : (slightlySlightly ? this.asideOnPrep(excessAside) : goals2);
        this.countsSpeed(slightlySlightly ? excessAside : corner[0], slightlySlightly ? excessUpward : remainderTilt);
        this.notSharpAcceleration(whereTo, this.leadHead ? goals2Tilt : this.tiltNow);
        this.placesHead = true;
        try {
            Gaze.at(this.who, whereTo);
        }
        finally {
            this.placesHead = false;
        }
        this.tiltNow = this.tired() && !this.who.isSleeping() ? Eyes.towardGoalsCorner(this.tiltNow, Math.max(this.leadHead ? goals2Tilt : this.tiltNow, 12.0f), Math.max(this.speedTilt, 2.0f)) : Eyes.towardGoalsCorner(this.tiltNow, this.leadHead ? goals2Tilt : this.tiltNow, this.speedTilt);
        this.who.pitch = this.tiltNow;
    }

    private float[] cornerOffFromEye(Vec3d goals2, float tilt, Face faceSkin) {
        Vec3d ROD = new Vec3d(this.who.getX(), this.who.getY() + 1.501, this.who.getZ());
        float[] corner = Aim.pupil(ROD.x, ROD.y, ROD.z, goals2.x, goals2.y, goals2.z, this.who.getHeadYaw(), tilt, 1.0f);
        if (!this.offFromNeck) {
            corner[1] = corner[1] - Aim.lower(goals2.distanceTo(ROD), faceSkin.eyeSideY(true));
        }
        return corner;
    }

    public void notBlink(int tick2) {
        this.notBlinkTick = Math.max(0, tick2);
        this.doubleAcrossPrep = 0;
    }

    public void blinkNow() {
        this.notBlinkTick = 0;
        this.blink2(false, "по реплике");
    }

    private void leadBlink(Vec3d goals2) {
        if (this.rested > 0) {
            --this.rested;
        }
        if (this.offFromGazeWait > 0) {
            --this.offFromGazeWait;
        }
        boolean sharply = this.sharpTranslation(goals2);
        if (this.notBlinkTick > 0) {
            --this.notBlinkTick;
            return;
        }
        if (this.doubleAcrossPrep > 0) {
            --this.doubleAcrossPrep;
            if (this.doubleAcrossPrep == 0) {
                this.blink2(false, "сдвоенное");
            }
            return;
        }
        if (sharply && this.offFromGazeWait <= 0) {
            this.blink2(false, "перевод взгляда");
            return;
        }
        float average = FacePanel.blinkEvery();
        if (average <= 0.0f) {
            this.toNext = -1;
            return;
        }
        if (this.toNext < 0) {
            this.woundClock();
            return;
        }
        if (this.toNext > 0) {
            --this.toNext;
            return;
        }
        this.blink2(true, "по времени");
    }

    private void blink2(boolean doubled, String why) {
        ++this.blinkOffFromGaze;
        this.rested = 5;
        this.offFromGazeWait = 20;
        this.woundClock();
        if (doubled && this.who.getEntityWorld().random.nextFloat() * 100.0f < FacePanel.doubleBlink()) {
            this.doubleAcrossPrep = 5;
        }
    }

    private void woundClock() {
        this.toNext = Blink.gap(this.who.getEntityWorld().random.nextDouble(), FacePanel.blinkEvery(), 20);
    }

    private boolean sharpTranslation(Vec3d goals2) {
        if (goals2 == null) {
            this.pastTenseDirection = null;
            return false;
        }
        Vec3d now = goals2.subtract(this.who.getX(), this.who.getY() + 1.501, this.who.getZ());
        Vec3d was = this.pastTenseDirection;
        this.pastTenseDirection = now;
        if (was == null || this.rested > 0 || FacePanel.blinkOnTurn() <= 0.0f) {
            return false;
        }
        float turns = Aim.between(was.x, was.y, was.z, now.x, now.y, now.z);
        return turns >= FacePanel.blinkOnTurn();
    }

    private Vec3d whereToLook() {
        double turns = Math.toRadians(this.who.getHeadYaw());
        double tilt = Math.toRadians(this.tiltNow);
        double inFar = Math.cos(tilt);
        return new Vec3d(this.who.getX() - Math.sin(turns) * inFar * 16.0, this.who.getY() + 1.501 - Math.sin(tilt) * 16.0, this.who.getZ() + Math.cos(turns) * inFar * 16.0);
    }

    private Vec3d asideOnPrep(float excess) {
        double turns = Math.toRadians(this.who.getHeadYaw() - excess);
        return new Vec3d(this.who.getX() - Math.sin(turns) * 16.0, this.who.getY() + 1.501, this.who.getZ() + Math.cos(turns) * 16.0);
    }

    private void written2(Vec3d goals2, Face faceSkin) {
    }

    private static String round(double z2) {
        return String.format(Locale.ROOT, "%.1f", z2);
    }

    private void countsSpeed(float aside, float tilt) {
        float braking;
        if (!this.leadHead) {
            this.tickLead = 0;
            this.brakingNow = 1.0f;
            this.speedAside = FacePanel.headSpeed();
            this.speedTilt = FacePanel.headSpeed();
            return;
        }
        ++this.tickLead;
        float far2 = Math.max(Math.abs(aside), Math.abs(tilt));
        float ACCELERATION = this.urgent ? 1.0f : Math.min(1.0f, (float)this.tickLead / 5.0f);
        float tail = Math.max(20.0f, FacePanel.headSpeed() * 2.5f);
        this.brakingNow = braking = Math.min(1.0f, far2 / tail);
        float common = FacePanel.headSpeed() * ACCELERATION * braking;
        if (far2 < 0.001f) {
            this.speedAside = common;
            this.speedTilt = common;
            return;
        }
        this.speedAside = Math.max(1.0f, common * Math.abs(aside) / far2);
        this.speedTilt = Math.max(1.0f, common * Math.abs(tilt) / far2);
    }

    private void notSharpAcceleration(Vec3d whereTo, float tiltGoals2) {
        double dz;
        float turns = this.who.getHeadYaw();
        boolean inARow = this.wasTick == this.who.age - 1;
        float wentAside = inARow ? MathHelper.wrapDegrees((float)(turns - this.wasTurns)) : 0.0f;
        float wentTilt = inARow ? this.tiltNow - this.wasTilt : 0.0f;
        this.wasTurns = turns;
        this.wasTilt = this.tiltNow;
        this.wasTick = this.who.age;
        if (this.urgent || Math.hypot(this.who.getX() - this.who.prevX, this.who.getZ() - this.who.prevZ) > 0.05) {
            return;
        }
        float bonus = FacePanel.headSpeed() / 5.0f * Math.max(0.2f, this.brakingNow);
        double dx = whereTo.x - this.who.getX();
        float mustAside = dx * dx + (dz = whereTo.z - this.who.getZ()) * dz < 1.0E-6 ? 0.0f : MathHelper.wrapDegrees((float)((float)(MathHelper.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f - turns));
        float mustTilt = tiltGoals2 - this.tiltNow;
        this.speedAside = Math.min(this.speedAside, Math.max(1.0f, Math.signum(mustAside) * wentAside + bonus));
        this.speedTilt = Math.min(this.speedTilt, Math.max(1.0f, Math.signum(mustTilt) * wentTilt + bonus));
    }

    public int getHeadRotSpeed() {
        return Math.max(1, Math.round(this.speedAside));
    }

    public boolean placesHead() {
        return this.placesHead;
    }

    private static float towardGoalsCorner(float fromWhere, float whereTo, float step2) {
        float difference = MathHelper.wrapDegrees((float)(whereTo - fromWhere));
        if (Math.abs(difference) <= step2) {
            return whereTo;
        }
        return fromWhere + Math.copySign(step2, difference);
    }

    private static int tickEye(float corner2, Face faceSkin) {
        float ride = Math.min(Math.abs(corner2), faceSkin.pupilReach());
        float seconds = ride / Math.max(faceSkin.eyeSpeed(), 1.0f);
        return Math.max(2, Math.round(seconds * 20.0f) + 2);
    }

    public int getMaxHeadYRot() {
        return Math.max(1, Math.round(FacePanel.headLimit()));
    }

    public void leadPupil(float lh, float lu, float ph, float pu, float speed, float span) {
        if (this.doll != null) {
            return;
        }
        long now2 = System.nanoTime();
        if (!this.pupilWound || speed <= 0.0f) {
            this.pupilWound = true;
            this.pupilWhen = now2;
            this.zLh = lh;
            this.zLu = lu;
            this.zPh = ph;
            this.zPu = pu;
            return;
        }
        float pastTense = (float)(now2 - this.pupilWhen) / 1.0E9f;
        this.pupilWhen = now2;
        if (pastTense <= 0.0f || pastTense > 0.5f) {
            this.zLh = lh;
            this.zLu = lu;
            this.zPh = ph;
            this.zPu = pu;
            return;
        }
        float step2 = speed * Math.max(span, 1.0E-4f) * pastTense;
        this.zLh = Eyes.towardGoals(this.zLh, lh, step2);
        this.zLu = Eyes.towardGoals(this.zLu, lu, step2);
        this.zPh = Eyes.towardGoals(this.zPh, ph, step2);
        this.zPu = Eyes.towardGoals(this.zPu, pu, step2);
        this.noteDownArrival(this.zLh == lh && this.zLu == lu && this.zPh == ph && this.zPu == pu, now2);
    }

    private void noteDownArrival(boolean arrived, long now2) {
        if (arrived && !this.pupilArrived) {
            this.arrivalWhen = now2;
        }
        this.pupilArrived = arrived;
    }

    private static float towardGoals(float fromWhere, float whereTo, float step2) {
        float difference = whereTo - fromWhere;
        if (Math.abs(difference) <= step2) {
            return whereTo;
        }
        return fromWhere + Math.copySign(step2, difference);
    }

    public void leadSize(float width, float height, float behind) {
        if (this.doll != null) {
            return;
        }
        long now2 = System.nanoTime();
        if (!this.sizeWound || behind <= 0.0f) {
            this.sizeWound = true;
            this.sizeWhen = now2;
            this.widthNow = width;
            this.heightNow = height;
            return;
        }
        float pastTense = (float)(now2 - this.sizeWhen) / 1.0E9f;
        this.sizeWhen = now2;
        if (pastTense <= 0.0f || pastTense > 0.5f) {
            this.widthNow = width;
            this.heightNow = height;
            return;
        }
        float share2 = Math.min(1.0f, pastTense / behind);
        this.widthNow += (width - this.widthNow) * share2;
        this.heightNow += (height - this.heightNow) * share2;
    }

    public void leadEyelid(Face faceSkin, float behind) {
        if (this.doll != null) {
            return;
        }
        float[] must = new float[]{faceSkin.leftUp(), faceSkin.leftUpTilt(), faceSkin.leftDown(), faceSkin.leftDownTilt(), faceSkin.rightUp(), faceSkin.rightUpTilt(), faceSkin.rightDown(), faceSkin.rightDownTilt()};
        long now2 = System.nanoTime();
        if (this.eyelidNow == null || behind <= 0.0f) {
            this.eyelidNow = must;
            this.eyelidWhen = now2;
            return;
        }
        float pastTense = (float)(now2 - this.eyelidWhen) / 1.0E9f;
        this.eyelidWhen = now2;
        if (pastTense <= 0.0f || pastTense > 0.5f) {
            this.eyelidNow = must;
            return;
        }
        float share2 = Math.min(1.0f, pastTense / behind);
        this.eyelidRides = false;
        for (int i = 0; i < must.length; ++i) {
            if (Math.abs(must[i] - this.eyelidNow[i]) > 0.01f) {
                this.eyelidRides = true;
            }
            int n = i;
            this.eyelidNow[n] = this.eyelidNow[n] + (must[i] - this.eyelidNow[i]) * share2;
        }
    }

    public float eyelidTop(boolean left) {
        if (this.doll != null) {
            return this.doll.top;
        }
        return this.eyelidNow[left ? 0 : 4];
    }

    public float tiltTop(boolean left) {
        if (this.doll != null) {
            return 0.0f;
        }
        return this.eyelidNow[left ? 1 : 5];
    }

    public float eyelidLower(boolean left) {
        if (this.doll != null) {
            return this.doll.lower;
        }
        return this.eyelidNow[left ? 2 : 6];
    }

    public float tiltLower(boolean left) {
        if (this.doll != null) {
            return 0.0f;
        }
        return this.eyelidNow[left ? 3 : 7];
    }

    public float widthPupil() {
        if (this.doll != null) {
            return this.doll.width;
        }
        return this.widthNow;
    }

    public float heightPupil() {
        if (this.doll != null) {
            return this.doll.height;
        }
        return this.heightNow;
    }

    public void leadSwim(Face faceSkin) {
        boolean may;
        if (this.doll != null) {
            this.swimAside = 0.0f;
            this.swimAloft = 0.0f;
            return;
        }
        long now2 = System.nanoTime();
        if (this.swimWhen == 0L) {
            this.swimWhen = now2;
            return;
        }
        float pastTense = (float)(now2 - this.swimWhen) / 1.0E9f;
        this.swimWhen = now2;
        if (pastTense <= 0.0f || pastTense > 0.5f) {
            pastTense = 0.0f;
        }
        float span = faceSkin.sway() * (faceSkin.alive() ? faceSkin.swayAlive() / 100.0f : 1.0f);
        boolean bl = may = faceSkin.aiming() && span > 0.0f && !this.eyelidRides && this.pupilArrived && !this.anticGo() && (float)(now2 - this.arrivalWhen) / 1.0E9f >= faceSkin.swayPause();
        if (!may) {
            this.swimGoalsAside = 0.0f;
            this.swimGoalsAloft = 0.0f;
            this.waitTo = 0L;
        } else if (faceSkin.swaySmooth()) {
            double tr = (double)now2 / 1.0E9 / Math.max((double)faceSkin.swayWait(), 0.01);
            this.swimGoalsAside = (float)(Math.cos(tr * 2.0 * Math.PI) * (double)span);
            this.swimGoalsAloft = (float)(Math.sin(tr * 2.0 * Math.PI) * (double)span * 0.5);
        } else {
            boolean arrived;
            boolean bl2 = arrived = Math.abs(this.swimAside - this.swimGoalsAside) < 0.01f && Math.abs(this.swimAloft - this.swimGoalsAloft) < 0.01f;
            if (arrived) {
                if (this.waitTo == 0L) {
                    int floor2 = Math.max(1, Math.round(faceSkin.swayWait() * 20.0f * 0.25f));
                    int tick2 = Blink.gap(this.who.getEntityWorld().random.nextDouble(), faceSkin.swayWait(), floor2);
                    this.waitTo = now2 + (long)((double)tick2 / 20.0 * 1.0E9);
                }
                if (now2 >= this.waitTo) {
                    double corner2 = this.who.getEntityWorld().random.nextDouble() * 2.0 * Math.PI;
                    double far = Math.sqrt(this.who.getEntityWorld().random.nextDouble()) * (double)span;
                    this.swimGoalsAside = (float)(Math.cos(corner2) * far);
                    this.swimGoalsAloft = (float)(Math.sin(corner2) * far * 0.6);
                    this.waitTo = 0L;
                }
            }
        }
        float step2 = faceSkin.swaySpeed() * pastTense;
        this.swimAside = Eyes.towardGoals(this.swimAside, this.swimGoalsAside, step2);
        this.swimAloft = Eyes.towardGoals(this.swimAloft, this.swimGoalsAloft, step2);
    }

    private void leadAntic() {
        float average;
        this.deferred();
        if (this.anticWhich != 0) {
            float hold2;
            ++this.anticGoTick;
            Face faceSkin = FacePanel.face();
            float pastTense = (float)this.anticGoTick / 20.0f;
            float f = hold2 = this.anticHold != null ? this.anticHold.floatValue() : faceSkin.trickHold();
            if (pastTense >= Trick.lasts(this.anticWhich, hold2, faceSkin.hurtBack())) {
                this.anticWhich = 0;
                this.anticHold = null;
                this.anticLineSpoken = false;
            }
        }
        if ((average = FacePanel.trickEvery()) <= 0.0f) {
            this.toAntic = -1;
            return;
        }
        if (this.toAntic < 0) {
            this.woundAntic(average);
            return;
        }
        if (this.toAntic > 0) {
            --this.toAntic;
            return;
        }
        if (this.anticOffFromDoes && this.anticWhich != 0) {
            this.woundAntic(average);
            return;
        }
        if (this.state || this.angry || this.frightPlays()) {
            this.woundAntic(average);
            return;
        }
        int which = Trick.choice(this.who.getEntityWorld().random.nextDouble(), FacePanel.trickWeights());
        if (which != 0) {
            this.anticWhich = this.who.getEntityWorld().random.nextBoolean() ? which : -which;
            ++this.anticNumber;
            this.anticGoTick = 0;
            this.anticHold = null;
            this.anticOffFromDoes = false;
        }
        this.woundAntic(average);
    }

    private void woundAntic(float average) {
        this.toAntic = Blink.gap(this.who.getEntityWorld().random.nextDouble(), average, Math.max(1, Math.round(average * 20.0f * 0.25f)));
    }

    public void leadAntic2(Face faceSkin) {
        Arrays.fill(this.anticNow, 0.0f);
        if (this.doll != null) {
            return;
        }
        this.anticNew(faceSkin);
        if (this.tailWith >= 0.0) {
            float share2 = (float)((this.clock() - this.tailWith) / (double)Math.max(0.01f, this.tailBehind));
            if (share2 >= 1.0f) {
                this.tailWith = -1.0;
            } else {
                float remainder = 1.0f - Eyes.smoothOut(share2);
                for (int i = 0; i < 12; ++i) {
                    int n = i;
                    this.anticNow[n] = this.anticNow[n] + this.tail[i] * remainder;
                }
            }
        }
    }

    private void anticNew(Face faceSkin) {
        float f;
        if (this.anticBegan < 0.0 || faceSkin.trick() == 0 || this.eyelidNow == null) {
            return;
        }
        float pastTense = (float)(this.clock() - this.anticBegan);
        MobEntity mobEntity = this.who;
        if (mobEntity instanceof BoryaEntity) {
            BoryaEntity borya = (BoryaEntity)mobEntity;
            f = borya.huntStrength();
        } else {
            f = 0.0f;
        }
        float STRENGTH = f;
        float[] step2 = Trick.step2(faceSkin.trick(), pastTense, faceSkin.trickHold(), this.eyelidNow, faceSkin.hurtBack(), this.dreamClient, STRENGTH);
        if (step2 == null) {
            return;
        }
        System.arraycopy(step2, 0, this.anticNow, 0, Math.min(step2.length, this.anticNow.length));
    }

    public boolean anticGo() {
        for (float ch : this.anticNow) {
            if (ch == 0.0f) continue;
            return true;
        }
        return false;
    }

    public float anticAside() {
        return this.anticNow[0];
    }

    public float anticAloft() {
        return this.anticNow[1];
    }

    public float anticTop(boolean left) {
        return this.anticNow[left ? 2 : 6];
    }

    public float anticLower(boolean left) {
        return this.anticNow[left ? 3 : 7];
    }

    public float anticTiltTop(boolean left) {
        return this.anticNow[left ? 8 : 10];
    }

    public float anticTiltLower(boolean left) {
        return this.anticNow[left ? 9 : 11];
    }

    public float anticGapN() {
        return this.anticNow[4];
    }

    public float anticWidth() {
        return this.anticNow[5];
    }

    public void antic(int which) {
        this.antic(which, -1.0f);
    }

    public void antic(int which, float hold2) {
        if (this.who.getEntityWorld().isClient) {
            return;
        }
        this.fromWhereFaceSkin = FromWhere.where();
        if (Math.abs(which) != 5 && (this.frightPlays() || this.anticLineSpoken && this.anticWhich != 0)) {
            this.deferred3(which, hold2, false);
            return;
        }
        this.began2(which, hold2);
    }

    private void began2(int which, float hold2) {
        this.anticLineSpoken = false;
        this.anticHold = hold2 < 0.0f ? null : Float.valueOf(hold2);
        this.anticWhich = which;
        ++this.anticNumber;
        this.anticGoTick = 0;
        this.anticOffFromDoes = true;
        this.woundAntic(Math.max(1.0f, FacePanel.trickEvery()));
    }

    public void faceSkinLineSpoken(int which, float hold2) {
        if (this.who.getEntityWorld().isClient) {
            return;
        }
        if (Math.abs(which) != 5 && this.frightPlays()) {
            this.deferred3(which, hold2, true);
            return;
        }
        this.began2(which, hold2);
        this.anticLineSpoken = true;
    }

    private void deferred3(int which, float hold2, boolean lineSpoken) {
        this.waitWhich = which;
        this.waitHold = hold2;
        this.waitLineSpoken = lineSpoken;
        this.waitWith = this.who.getEntityWorld().getTime();
    }

    private void deferred() {
        if (this.waitWhich == 0 || this.frightPlays() || !this.waitLineSpoken && this.anticLineSpoken && this.anticWhich != 0) {
            return;
        }
        int which = this.waitWhich;
        float hold2 = this.waitHold;
        boolean lineSpoken = this.waitLineSpoken;
        float pastTense = (float)(this.who.getEntityWorld().getTime() - this.waitWith) / 20.0f;
        this.waitWhich = 0;
        if (hold2 < 0.0f) {
            this.began2(which, hold2);
        } else if (hold2 - pastTense > 0.25f) {
            this.began2(which, hold2 - pastTense);
        } else {
            return;
        }
        this.anticLineSpoken = lineSpoken;
    }

    public void state(boolean hold) {
        this.state = hold;
    }

    public boolean state() {
        return this.state;
    }

    public void angry2(float remained, boolean important) {
        boolean returnName2;
        if (this.who.getEntityWorld().isClient) {
            return;
        }
        boolean bl = this.angry = remained > 0.0f;
        if (!this.angry || this.frightPlays() || this.waitWhich != 0) {
            return;
        }
        float hold2 = this.anticHold != null ? this.anticHold.floatValue() : FacePanel.face().trickHold();
        boolean bl2 = returnName2 = this.anticWhich != 0 && Trick.returnName2(this.anticWhich, (float)this.anticGoTick / 20.0f, hold2);
        if (this.anticWhich == 11 && !returnName2) {
            this.extend(11, remained);
            if (!important) {
                this.anticLineSpoken = false;
            }
            return;
        }
        if (important && this.anticWhich != 0 && !returnName2) {
            return;
        }
        this.began2(11, remained);
    }

    public boolean angry() {
        return this.angry;
    }

    public void fight(int which) {
        boolean returnName2;
        if (this.who.getEntityWorld().isClient) {
            return;
        }
        long now2 = this.who.getEntityWorld().getTime();
        this.fightFaceSkin = which;
        this.fightTo = now2 + 2L;
        if (this.frightPlays() || this.waitWhich != 0) {
            return;
        }
        float hold2 = this.anticHold != null ? this.anticHold.floatValue() : FacePanel.face().trickHold();
        boolean bl = returnName2 = this.anticWhich != 0 && Trick.returnName2(this.anticWhich, (float)this.anticGoTick / 20.0f, hold2);
        if (this.anticWhich == which && !returnName2) {
            if (now2 % 10L == 0L) {
                this.extend(which, 1.0f);
            }
            this.anticLineSpoken = false;
            return;
        }
        if (now2 < this.requiredTo && this.anticWhich != 0 && !returnName2) {
            return;
        }
        if (which == 16 && this.anticLineSpoken && this.anticWhich != 0 && !returnName2) {
            return;
        }
        this.began2(which, 1.0f);
    }

    public boolean hunt() {
        return this.fightFaceSkin == 17 && this.who.getEntityWorld().getTime() <= this.fightTo;
    }

    public boolean fightFaceSkin() {
        return this.fightFaceSkin != 0 && this.who.getEntityWorld().getTime() <= this.fightTo;
    }

    public void required(float seconds) {
        this.requiredTo = this.who.getEntityWorld().getTime() + (long)Math.round(seconds * 20.0f);
    }

    public void past(int which, float hold2) {
        if (this.state || this.angry || this.fightFaceSkin() || this.anticLineSpoken && this.anticWhich != 0 || this.frightPlays()) {
            return;
        }
        this.antic(which, hold2);
    }

    public void extinguish(int which) {
        if (!this.who.getEntityWorld().isClient && this.waitWhich == which) {
            this.waitWhich = 0;
        }
        if (this.who.getEntityWorld().isClient || this.anticWhich != which) {
            return;
        }
        float was = this.anticHold != null ? this.anticHold.floatValue() : FacePanel.face().trickHold();
        this.anticHold = Float.valueOf(Math.min(was, Trick.holdTo(which, (float)this.anticGoTick / 20.0f)));
    }

    public void extend(int which, float more) {
        if (this.who.getEntityWorld().isClient || this.anticWhich != which) {
            return;
        }
        float was = this.anticHold != null ? this.anticHold.floatValue() : FacePanel.face().trickHold();
        this.anticHold = Float.valueOf(Math.max(was, Trick.holdStill(which, (float)this.anticGoTick / 20.0f, more)));
    }

    public void extendLineSpoken(int which, float more) {
        if (this.who.getEntityWorld().isClient || this.anticWhich != which) {
            return;
        }
        this.extend(which, more);
        this.anticLineSpoken = true;
    }

    public boolean frightPlays() {
        if (Math.abs(this.anticWhich) != 5) {
            return false;
        }
        float hold2 = this.anticHold != null ? this.anticHold.floatValue() : FacePanel.face().trickHold();
        return (float)this.anticGoTick / 20.0f < Trick.frightPlays(hold2);
    }

    public int anticNow() {
        return this.anticWhich;
    }

    public float swimAside2() {
        return this.swimAside;
    }

    public float swimAloft2() {
        return this.swimAloft;
    }

    public float pupilH(boolean left) {
        if (this.doll != null) {
            return this.doll.pupil[left ? 0 : 1][0];
        }
        return left ? this.zLh : this.zPh;
    }

    public float pupilBy(boolean left) {
        if (this.doll != null) {
            return this.doll.pupil[left ? 0 : 1][1];
        }
        return left ? this.zLu : this.zPu;
    }

    public Face face() {
        if (this.doll != null) {
            return Face.CALM;
        }
        return this.face;
    }

    public float blinkAmount() {
        if (this.doll != null) {
            return this.doll.blink;
        }
        if (this.blinkStarted == 0L) {
            return 0.0f;
        }
        long passed = (System.nanoTime() - this.blinkStarted) / 1000000L;
        if (passed < 0L || passed >= 233L) {
            return 0.0f;
        }
        double done = (double)passed / 233.0;
        return (float)Math.sin(done * Math.PI) * 96.0f;
    }

    public static final class Doll {
        public final float[][] pupil = new float[2][2];
        public float top = Face.CALM.leftUp();
        public float lower = Face.CALM.leftDown();
        public float width = Face.CALM.pupilW();
        public float height = Face.CALM.pupilH();
        public float blink;
    }
}

