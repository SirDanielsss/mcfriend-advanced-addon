package net.donila.friend.face;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.donila.friend.debug.FromWhere;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.task.Faint;
import net.donila.friend.task.Gaze;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData.DataValue;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class Eyes {
    private final Mob who;
    private final EntityDataAccessor<CompoundTag> FACE;
    private boolean headMy = true;
    private Eyes.Doll doll;
    private Entity offFromDoesWho;
    private Vec3 offFromDoesWhere;
    private boolean offFromDoesAlive;
    private boolean offFromDoesEye;
    private String fromWhereGaze;
    private String fromWhereFaceSkin;
    private Vec3 feet;
    private boolean feetWork;
    private int feetTick = Integer.MIN_VALUE;
    private Vec3 flinchWhereTo;
    private int flinchTick = 0;
    private boolean flinchNow = false;
    private boolean flinchUrgent = true;
    private boolean flinchHead = false;
    private boolean flinchLookOver = false;
    private Entity guards;
    private static final float AGAIN_TOOK_OUT = 15.0F;
    private boolean trackPast;
    private boolean taskPast;
    private Vec3 resultGoals;
    private String resultWhose = "";
    private int goalsWho = -1;
    private int sentWho = -1;
    private int clientWho = -1;
    private float lastCorner = Float.MAX_VALUE;
    private Face face = Face.CALM;
    private long blinkStarted = 0L;
    private Integer blinkKnown = null;
    private Entity hurt;
    private Vec3 hurtWhere;
    private int lookOnPrepHurt = 0;
    private static final int LOOKED_AROUND_ON_PREP_RUN = 10;
    private static final int RELEASE_ON_PREP_RUN = 4;
    private boolean urgent = false;
    private int release = 0;
    private int releaseAll = 1;
    private float sentDream = -1.0F;
    private float dreamClient;
    static final double DREAM_WITH = 5.0;
    static final float DREAM_EYELID = 40.0F;
    private static final float TIRED_HEAD = 12.0F;
    private static final float TIRED_BOUND = 18.0F;
    private static final float TILT_DOWN = 35.0F;
    static final float UP_ON_PREP_YOU_DAT = 65.0F;
    static final float DOWN_ON_PREP_YOU_DAT = 65.0F;
    static final float UP_ON_PREP_SKY = 25.0F;
    static final double SKY_FAR = 64.0;
    private final float[] tail = new float[12];
    private double tailWith = -1.0;
    private float tailBehind = 0.2F;
    private int anticWhichKnow = 0;
    private long clockTick = Long.MIN_VALUE;
    private long clockNano;
    private double clockWas;
    private static final double WATCH_RANGE = 32.0;
    private static final int WATCH_LOG = 100;
    private static final boolean WRITER_GAZE = false;
    private Vec3 writtenGoals;
    private int writerTick;
    private static final float STRAIGHT = 3.0F;
    private static final int HEAD_AFTER_EYE = 3;
    private boolean leadHead = false;
    private int askewTick = 0;
    private boolean offFromNeck = false;
    private Vec3 pastTenseDirection = null;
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
    private static final float EYE_STOCK = 5.0F;
    private static final int RAMP = 5;
    private static final float TAIL = 20.0F;
    private static final float TAIL_STEP = 2.5F;
    private int tickLead = 0;
    private float speedAside = 1.0F;
    private float speedTilt = 1.0F;
    private float wasTurns;
    private float wasTilt;
    private int wasTick = Integer.MIN_VALUE;
    private static final double ON_PREP_MOVE = 0.05;
    private float brakingNow = 1.0F;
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
    private float waitHold = -1.0F;
    private boolean waitLineSpoken;
    private long waitWith;
    private boolean state;
    private boolean angry;
    private int fightFaceSkin = 0;
    private long fightTo = -4611686018427387904L;
    private static final float FIGHT_HOLD = 1.0F;
    private long requiredTo = -4611686018427387904L;

    public Eyes(Mob who, EntityDataAccessor<CompoundTag> key) {
        this.who = who;
        this.FACE = key;
    }

    public Eyes headOwn(boolean own2) {
        this.headMy = own2;
        return this;
    }

    public void doll(Eyes.Doll doll) {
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
        if (!this.pouts(who2)) {
            this.fromWhereGaze = FromWhere.where();
            this.offFromDoesWho = who2;
            this.offFromDoesWhere = null;
            this.offFromDoesAlive = who2 instanceof LivingEntity;
            this.offFromDoesEye = false;
        }
    }

    public void look2(Vec3 whereTo, boolean alive) {
        if (!this.onPrepOfThat(whereTo)) {
            this.fromWhereGaze = FromWhere.where();
            this.offFromDoesWho = null;
            this.offFromDoesWhere = whereTo;
            this.offFromDoesAlive = alive;
            this.offFromDoesEye = false;
        }
    }

    private boolean pouts(Entity who2) {
        return this.who instanceof BoryaEntity borya && borya.poutsOnPrep(who2) && !borya.phraseYouDat();
    }

    private boolean onPrepOfThat(Vec3 whereTo) {
        if (whereTo != null && this.who instanceof BoryaEntity borya && !borya.phraseYouDat()) {
            Player onPrep = borya.poutsOnPrepWhomGen();
            return onPrep != null && onPrep.getEyePosition().distanceToSqr(whereTo) < 2.25;
        } else {
            return false;
        }
    }

    public void look(Vec3 whereTo) {
        if (!this.onPrepOfThat(whereTo)) {
            this.look2(whereTo, false);
            this.offFromDoesEye = true;
            if (this.flinchTick <= 0 || !this.flinchHead) {
                this.leadHead = false;
                this.askewTick = 0;
            }
        }
    }

    public void feet(Vec3 whereTo, boolean work) {
        this.feet = whereTo;
        this.feetWork = work;
        this.feetTick = this.who.tickCount;
    }

    private Vec3 feetNow(boolean work) {
        return this.feet != null && this.feetWork == work && this.who.tickCount - this.feetTick <= 1 ? this.feet : null;
    }

    public void flinch(Vec3 whereTo, int tick2) {
        this.flinchWhereTo = whereTo;
        this.flinchTick = Math.max(0, tick2);
        this.flinchUrgent = true;
        this.flinchHead = false;
        this.flinchLookOver = false;
    }

    public void lookedAround2(Vec3 whereTo, int tick2) {
        if (!this.onPrepOfThat(whereTo)) {
            this.flinchWhereTo = whereTo;
            this.flinchTick = Math.max(0, tick2);
            this.flinchUrgent = false;
            this.flinchHead = false;
            this.flinchLookOver = false;
        }
    }

    public void lookHead(Vec3 whereTo, int tick2) {
        if (!this.onPrepOfThat(whereTo)) {
            this.lookedAround2(whereTo, tick2);
            this.flinchHead = true;
        }
    }

    public void lookOver(Vec3 whereTo, int tick2) {
        if (!this.onPrepOfThat(whereTo)) {
            this.lookHead(whereTo, tick2);
            this.flinchLookOver = true;
        }
    }

    public boolean lookedAround() {
        return this.flinchTick > 0;
    }

    public Vec3 whereToLookedAround() {
        return this.flinchTick > 0 ? this.flinchWhereTo : null;
    }

    public void guards2(Entity whomGen) {
        this.guards = whomGen;
    }

    public Entity guards() {
        return this.guards;
    }

    private boolean onPrepMoveNotTurnMore(Vec3 point, boolean wasPast) {
        if (!Gaze.BODY_BY_FEET) {
            return false;
        }

        if (this.who instanceof WalkerEntity MOVE && MOVE.feetInRidesBody()) {
            double dx = point.x - this.who.getX();
            double dz = point.z - this.who.getZ();
            if (dx * dx + dz * dz < 1.0E-4) {
                return false;
            }

            float towardGoals = (float)(Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
            float bound = this.who.getMaxHeadYRot() - (wasPast ? 15.0F : 0.0F);
            return Math.abs(Mth.wrapDegrees(towardGoals - this.who.yBodyRot)) > bound;
        } else {
            return false;
        }
    }

    private boolean onPrepMoveNotTurnMoreHowWas(Entity angry) {
        double dx = this.who.getX() - this.who.xo;
        double dz = this.who.getZ() - this.who.zo;
        if (Math.hypot(dx, dz) <= 0.05) {
            return false;
        }

        float course = (float)(Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
        float towardAngry = (float)(Mth.atan2(angry.getZ() - this.who.getZ(), angry.getX() - this.who.getX()) * (180.0 / Math.PI)) - 90.0F;
        return Math.abs(Mth.wrapDegrees(towardAngry - course)) > this.who.getMaxHeadYRot();
    }

    public String resultPast() {
        return this.taskPast ? "цель дела головой не достать" : (this.trackPast ? "злого головой не достать" : "");
    }

    public Vec3 resultGoals() {
        return this.resultGoals;
    }

    public String resultWhose() {
        return this.resultWhose;
    }

    public Vec3 point() {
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
        return this.whereTo() != null && !this.leadHead ? this.lastCorner <= this.movePupil() : false;
    }

    public float movePupil() {
        return Math.min(FacePanel.squint(), this.face.pupilReach());
    }

    private static Vec3 head(Entity who2) {
        Vec3 eye2 = who2.getEyePosition();
        if (!(who2 instanceof Animal)) {
            return eye2;
        }

        double turns = Math.toRadians(who2.getYHeadRot());
        double AHEAD = who2.getBbWidth() * 0.6;
        return eye2.add(-Math.sin(turns) * AHEAD, 0.0, Math.cos(turns) * AHEAD);
    }

    private Vec3 whereTo() {
        if (this.offFromDoesWho != null) {
            if (!this.offFromDoesWho.isRemoved() && this.offFromDoesWho.level() == this.who.level()) {
                return head(this.offFromDoesWho);
            }

            this.offFromDoesWho = null;
        }

        return this.offFromDoesWhere;
    }

    public static CompoundTag began() {
        return Face.CALM.save();
    }

    public void tick() {
        if (this.who.level().isClientSide) {
            if (this.anticKnow == null) {
                this.takesApartFaceSkin();
            }
        } else {
            Vec3 goals2 = null;
            boolean alive = false;
            this.goalsWho = -1;
            this.urgent = false;
            if (this.lookOnPrepHurt > 0) {
                this.lookOnPrepHurt--;
                Vec3 whereTo = this.whereToHurt();
                if (whereTo != null) {
                    goals2 = whereTo;
                    alive = this.hurt != null;
                    this.goalsWho = this.hurt != null ? this.hurt.getId() : -1;
                    this.urgent = true;
                    if (this.lookOnPrepHurt == 0) {
                        this.releaseAll = Math.max(1, Math.round(FacePanel.face().hurtBack() * 20.0F));
                        if (this.who instanceof BoryaEntity borya && borya.runOffFromAngry()) {
                            this.releaseAll = Math.min(this.releaseAll, 4);
                        }

                        this.release = this.releaseAll;
                    }
                } else {
                    this.lookOnPrepHurt = 0;
                    this.release = 0;
                }
            } else if (this.release <= 0 || this.flinchTick <= 0 || !this.flinchHead && !(this.who instanceof BoryaEntity borya && borya.phraseYouDat())
                )
             {
                if (this.release > 0) {
                    this.release--;
                    Vec3 fromWhere = this.whereToHurt();
                    if (fromWhere != null) {
                        float share2 = smoothOut(1.0F - (float)this.release / this.releaseAll);
                        goals2 = fromWhere.lerp(this.straightBeforeSelf(), share2);
                        alive = false;
                    } else {
                        this.release = 0;
                    }
                }
            } else {
                this.release = 0;
            }

            this.flinchNow = false;
            if (this.flinchTick > 0) {
                this.flinchTick--;
                if (goals2 == null && this.flinchWhereTo != null) {
                    goals2 = this.flinchWhereTo;
                    alive = false;
                    this.urgent = this.flinchUrgent;
                    this.flinchNow = true;
                }
            }

            boolean offFromFeet = false;
            Vec3 work = this.feetNow(true);
            if (goals2 == null && work != null) {
                goals2 = work;
                alive = false;
                offFromFeet = true;
            }

            boolean offFromTracking = false;
            boolean angryPast = false;
            if (goals2 == null && this.guards != null) {
                if (!this.guards.isRemoved() && this.guards.level() == this.who.level()) {
                    if (!(
                        angryPast = Gaze.BODY_BY_FEET
                            ? this.onPrepMoveNotTurnMore(head(this.guards), this.trackPast)
                            : this.onPrepMoveNotTurnMoreHowWas(this.guards)
                    )) {
                        goals2 = head(this.guards);
                        this.goalsWho = this.guards.getId();
                        alive = true;
                        offFromTracking = true;
                    }
                } else {
                    this.guards = null;
                }
            }

            this.trackPast = angryPast;
            boolean offFromDoesGoals2 = false;
            boolean goals2DoesPast = false;
            Vec3 offFromDoesWhereTo = goals2 == null ? this.whereTo() : null;
            if (offFromDoesWhereTo != null && !(goals2DoesPast = this.onPrepMoveNotTurnMore(offFromDoesWhereTo, this.taskPast))) {
                goals2 = offFromDoesWhereTo;
                this.goalsWho = this.offFromDoesWho != null ? this.offFromDoesWho.getId() : -1;
                alive = this.offFromDoesAlive;
                offFromDoesGoals2 = true;
            }

            this.taskPast = goals2DoesPast;
            Vec3 road = this.feetNow(false);
            if (road != null && this.tired()) {
                road = new Vec3(road.x, this.who.getY(), road.z);
            }

            if (goals2 == null && road != null) {
                goals2 = road;
                alive = false;
                offFromFeet = true;
            }

            this.offFromNeck = offFromFeet;
            Vec3 offFromPointer = EyeWand.target(this.who.level());
            if (goals2 == null && offFromPointer != null) {
                goals2 = offFromPointer;
                alive = EyeWand.alive();
            }

            if (goals2 == null && FacePanel.watchPlayer()) {
                Player nearby = this.who.level().getNearestPlayer(this.who, 32.0);
                if (nearby != null) {
                    goals2 = nearby.getEyePosition();
                    this.goalsWho = nearby.getId();
                    alive = true;
                }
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
            this.resultWhose = goals2 == null
                ? ""
                : (
                    beforeSelf
                        ? (this.tired() ? "под ноги, устал" : "перед собой")
                        : (
                            this.flinchNow
                                ? "вздрогнул"
                                : (
                                    work != null && goals2 == work
                                        ? "руки"
                                        : (
                                            offFromTracking
                                                ? "слежка за злым"
                                                : (
                                                    offFromDoesGoals2
                                                        ? "дело"
                                                        : (
                                                            road != null && goals2 == road
                                                                ? "дорога"
                                                                : (
                                                                    offFromPointer != null && goals2 == offFromPointer
                                                                        ? "указка"
                                                                        : (this.lookOnPrepHurt <= 0 && this.release <= 0 ? "игрок рядом" : "обидчик")
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                );
            this.leadBlink(beforeSelf ? null : goals2);
            this.leadAntic();
            Face wanted = FacePanel.face().withBlink((int)(FacePanel.blinkStamp() + this.blinkOffFromGaze));
            wanted = this.anticHold != null
                ? wanted.withTrick(this.anticWhich, this.anticNumber, this.anticHold)
                : wanted.withTrick(this.anticWhich, this.anticNumber);
            boolean fromBehindHit = this.lookOnPrepHurt > 0 || this.release > 0;
            boolean offFromDoes = this.whereTo() != null;
            boolean head = goals2 != null
                && (fromBehindHit || this.flinchNow || offFromDoes || offFromFeet || offFromTracking || beforeSelf || this.headMy && FacePanel.turnHead());
            if (head) {
                this.leadHead3(goals2, wanted);
            } else if (goals2 != null) {
                float[] corner = this.cornerOffFromEye(goals2, this.who.getXRot(), wanted);
                this.lastCorner = Math.max(Math.abs(corner[0]), Math.abs(corner[1]));
                this.leadHead = false;
            }

            if (!head && this.headMy) {
                this.leadHead = false;
                this.askewTick = 0;
                this.tiltWound = false;
                this.who.setXRot(0.0F);
                this.who.xRotO = 0.0F;
                this.who.setYHeadRot(this.who.yBodyRot);
                this.who.yHeadRotO = this.who.yBodyRot;
            }

            if (goals2 != null) {
                wanted = wanted.looking(goals2, alive);
                this.written2(goals2, wanted);
            }

            float dream = this.dreamEyelid();
            wanted = wanted.withUpperLidsPlus(dream);
            if (this.eyeCloses()) {
                wanted = wanted.withTrick(0, this.anticNumber).withUpperLids(100.0F);
            }

            if (!wanted.equals(this.face) || this.goalsWho != this.sentWho || dream != this.sentDream) {
                CompoundTag bundle = wanted.save();
                bundle.putInt("кто", this.goalsWho);
                bundle.putFloat("сонные", dream);
                this.sentDream = dream;
                this.who.getEntityData().set(this.FACE, bundle);
                this.sentWho = this.goalsWho;
                this.face = wanted;
            }
        }
    }

    public void onPrepRun() {
        this.lookOnPrepHurt = Math.min(this.lookOnPrepHurt, 10);
        if (this.lookOnPrepHurt == 0 && this.release > 4) {
            float pastTense = 1.0F - (float)this.release / this.releaseAll;
            this.release = 4;
            this.releaseAll = Math.max(this.release, Math.round(this.release / Math.max(0.01F, 1.0F - pastTense)));
        }
    }

    private Vec3 underFeet() {
        double turns = Math.toRadians(this.who.yBodyRot);
        return new Vec3(this.who.getX() - Math.sin(turns) * 2.0, this.who.getY(), this.who.getZ() + Math.cos(turns) * 2.0);
    }

    private float dreamEyelid() {
        if (this.who instanceof BoryaEntity borya) {
            double strength = borya.meters().value("энергия");
            if (strength >= 5.0) {
                return 0.0F;
            }

            double share2 = (5.0 - Math.max(strength, 1.0)) / 4.0;
            return (float)Math.round(share2 * 40.0);
        } else {
            return 0.0F;
        }
    }

    public float dream() {
        return this.sentDream < 0.0F ? 0.0F : this.sentDream;
    }

    public boolean eyeCloses() {
        return this.who.isSleeping() || this.who instanceof BoryaEntity borya && (Faint.lying(borya) || borya.perished());
    }

    private boolean tired() {
        return this.who instanceof BoryaEntity borya && Tiredness.tired(borya);
    }

    private float boundTilt() {
        float bound = FacePanel.pitchLimit();
        if (this.feetNow(true) != null) {
            return Math.max(bound, 35.0F);
        } else if (this.flinchNow && this.flinchLookOver) {
            return Math.max(bound, 35.0F);
        } else {
            return this.tired() ? Math.max(bound, 18.0F) : bound;
        }
    }

    private float boundUp(Vec3 goals2, float bound) {
        if (this.offFromDoesWho instanceof Player) {
            return Math.max(bound, 65.0F);
        }

        if (this.flinchNow && this.flinchLookOver) {
            return Math.max(bound, 65.0F);
        }

        if (goals2.y > this.who.getEyeY() && goals2.distanceToSqr(this.who.getEyePosition()) > 4096.0) {
            return Math.max(bound, 25.0F);
        }

        for (Player you : this.who.level().players()) {
            if (you.getEyePosition().distanceToSqr(goals2) < 1.0) {
                return Math.max(bound, 65.0F);
            }
        }

        return bound;
    }

    private float boundDown(Vec3 goals2, float bound) {
        for (Player you : this.who.level().players()) {
            if (you.getEyePosition().distanceToSqr(goals2) < 1.0) {
                return Math.max(bound, 65.0F);
            }
        }

        return bound;
    }

    private Vec3 straightBeforeSelf() {
        double turns = Math.toRadians(this.who.yBodyRot);
        return new Vec3(this.who.getX() - Math.sin(turns) * 16.0, this.who.getY() + 1.501, this.who.getZ() + Math.cos(turns) * 16.0);
    }

    private static float smoothOut(float x) {
        x = Math.max(0.0F, Math.min(1.0F, x));
        return x * x * (3.0F - 2.0F * x);
    }

    private Vec3 whereToHurt() {
        if (this.hurt != null) {
            if (!this.hurt.isRemoved() && this.hurt.level() == this.who.level()) {
                return this.hurt.getEyePosition();
            }

            this.hurt = null;
        }

        return this.hurtWhere;
    }

    public void hit(DamageSource fromWhere) {
        this.anticWhich = 5;
        this.anticNumber++;
        this.anticGoTick = 0;
        this.anticHold = null;
        this.anticOffFromDoes = false;
        this.anticLineSpoken = false;
        this.woundAntic(FacePanel.trickEvery());
        this.hurt = fromWhere.getEntity();
        this.hurtWhere = this.hurt == null ? fromWhere.getSourcePosition() : null;
        this.lookOnPrepHurt = Math.max(1, Math.round(FacePanel.hurtLook() * 20.0F));
        if (this.who instanceof BoryaEntity borya && borya.runOffFromAngry()) {
            this.lookOnPrepHurt = Math.min(this.lookOnPrepHurt, 10);
        }

        this.release = 0;
    }

    public void numbers2(EntityDataAccessor<?> key) {
        if (this.FACE.equals(key)) {
            this.takesApartFaceSkin();
        }
    }

    public void numbers(List<DataValue<?>> list2) {
        for (DataValue<?> ch : list2) {
            if (ch.id() == this.FACE.getId()) {
                this.takesApartFaceSkin();
                return;
            }
        }
    }

    private void takesApartFaceSkin() {
        CompoundTag bundle = (CompoundTag)this.who.getEntityData().get(this.FACE);
        this.face = Face.load(bundle);
        this.clientWho = bundle.contains("кто") ? bundle.getInt("кто") : -1;
        this.dreamClient = bundle.getFloat("сонные");
        if (this.blinkKnown == null) {
            this.blinkKnown = this.face.blink();
        } else if (this.blinkKnown != this.face.blink()) {
            this.blinkKnown = this.face.blink();
            this.blinkStarted = System.nanoTime();
        }

        if (this.anticKnow == null) {
            this.anticKnow = this.face.trickId();
            if (this.face.trick() != 0) {
                this.anticBegan = this.clock();
            }
        } else if (this.anticKnow != this.face.trickId()) {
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

        for (int i = 0; i < 12; i++) {
            this.tail[i] = this.anticNow[i];
            exists |= this.tail[i] != 0.0F;
        }

        this.tailWith = exists ? this.clock() : -1.0;
        this.tailBehind = Trick.shiftNBehind(newName);
    }

    private double clock() {
        long tick = this.who.level().getGameTime();
        long nano = System.nanoTime();
        if (tick != this.clockTick) {
            this.clockTick = tick;
            this.clockNano = nano;
        }

        double share2 = Math.min(1.0, (nano - this.clockNano) / 5.0E7);
        double now2 = Math.max(this.clockWas, (tick + share2) / 20.0);
        this.clockWas = now2;
        return now2;
    }

    private void leadHead3(Vec3 goals2, Face faceSkin) {
        if (!this.tiltWound) {
            this.tiltNow = this.who.getXRot();
            this.tiltWound = true;
        }

        float[] corner = this.cornerOffFromEye(goals2, this.tiltNow, faceSkin);
        float bound = this.boundTilt();
        float up = this.boundUp(goals2, bound);
        float down = this.boundDown(goals2, bound);
        float goals2Tilt = Mth.clamp(this.tiltNow - corner[1], -up, down);
        float remainderTilt = this.tiltNow - goals2Tilt;
        float corner2 = Math.max(Math.abs(corner[0]), Math.abs(remainderTilt));
        this.lastCorner = corner2;
        boolean head = this.flinchNow && this.flinchHead;
        boolean slightlySlightly = this.offFromDoesEye && !this.taskPast && !this.urgent && !head;
        float excessAside = 0.0F;
        float excessUpward = 0.0F;
        if (slightlySlightly) {
            float grip = Math.max(0.0F, Math.min(FacePanel.squint(), faceSkin.pupilReach()) - 5.0F);
            excessAside = Math.max(0.0F, Math.abs(corner[0]) - grip) * Math.signum(corner[0]);
            float mustUpward = Math.max(0.0F, Math.abs(corner[1]) - grip) * Math.signum(corner[1]);
            float mayTilt = Mth.clamp(this.tiltNow - mustUpward, -up, down);
            excessUpward = this.tiltNow - mayTilt;
            goals2Tilt = mayTilt;
            if (Math.max(Math.abs(excessAside), Math.abs(excessUpward)) > 3.0F) {
                this.askewTick++;
                if (this.askewTick >= tickEye(corner2, faceSkin)) {
                    this.leadHead = true;
                }
            } else {
                this.askewTick = 0;
                this.leadHead = false;
            }
        }

        if (!slightlySlightly) {
            if (corner2 > Math.min(FacePanel.squint(), faceSkin.pupilReach())) {
                this.askewTick++;
                if (this.urgent || this.askewTick >= tickEye(corner2, faceSkin)) {
                    this.leadHead = true;
                }
            } else if (corner2 > 3.0F) {
                this.askewTick++;
                if (this.urgent || this.askewTick >= (head ? 3 : Math.round(FacePanel.patience() * 20.0F))) {
                    this.leadHead = true;
                }
            } else {
                this.askewTick = 0;
            }
        }

        if (!slightlySlightly && this.leadHead && corner2 <= 3.0F) {
            this.leadHead = false;
            this.askewTick = 0;
        }

        Vec3 whereTo = !this.leadHead ? this.whereToLook() : (slightlySlightly ? this.asideOnPrep(excessAside) : goals2);
        this.countsSpeed(slightlySlightly ? excessAside : corner[0], slightlySlightly ? excessUpward : remainderTilt);
        this.notSharpAcceleration(whereTo, this.leadHead ? goals2Tilt : this.tiltNow);
        this.placesHead = true;

        try {
            Gaze.at(this.who, whereTo);
        } finally {
            this.placesHead = false;
        }

        if (this.tired() && !this.who.isSleeping()) {
            this.tiltNow = towardGoalsCorner(
                this.tiltNow, Math.max(this.leadHead ? goals2Tilt : this.tiltNow, 12.0F), Math.max(this.speedTilt, 2.0F)
            );
        } else {
            this.tiltNow = towardGoalsCorner(this.tiltNow, this.leadHead ? goals2Tilt : this.tiltNow, this.speedTilt);
        }

        this.who.setXRot(this.tiltNow);
    }

    private float[] cornerOffFromEye(Vec3 goals2, float tilt, Face faceSkin) {
        Vec3 ROD = new Vec3(this.who.getX(), this.who.getY() + 1.501, this.who.getZ());
        float[] corner = Aim.pupil(ROD.x, ROD.y, ROD.z, goals2.x, goals2.y, goals2.z, this.who.getYHeadRot(), tilt, 1.0F);
        if (!this.offFromNeck) {
            corner[1] -= Aim.lower(goals2.distanceTo(ROD), faceSkin.eyeSideY(true));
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

    private void leadBlink(Vec3 goals2) {
        if (this.rested > 0) {
            this.rested--;
        }

        if (this.offFromGazeWait > 0) {
            this.offFromGazeWait--;
        }

        boolean sharply = this.sharpTranslation(goals2);
        if (this.notBlinkTick > 0) {
            this.notBlinkTick--;
        } else if (this.doubleAcrossPrep > 0) {
            this.doubleAcrossPrep--;
            if (this.doubleAcrossPrep == 0) {
                this.blink2(false, "сдвоенное");
            }
        } else if (sharply && this.offFromGazeWait <= 0) {
            this.blink2(false, "перевод взгляда");
        } else {
            float average = FacePanel.blinkEvery();
            if (average <= 0.0F) {
                this.toNext = -1;
            } else if (this.toNext < 0) {
                this.woundClock();
            } else if (this.toNext > 0) {
                this.toNext--;
            } else {
                this.blink2(true, "по времени");
            }
        }
    }

    private void blink2(boolean doubled, String why) {
        this.blinkOffFromGaze++;
        this.rested = 5;
        this.offFromGazeWait = 20;
        this.woundClock();
        if (doubled && this.who.getRandom().nextFloat() * 100.0F < FacePanel.doubleBlink()) {
            this.doubleAcrossPrep = 5;
        }
    }

    private void woundClock() {
        this.toNext = Blink.gap(this.who.getRandom().nextDouble(), FacePanel.blinkEvery(), 20);
    }

    private boolean sharpTranslation(Vec3 goals2) {
        if (goals2 == null) {
            this.pastTenseDirection = null;
            return false;
        } else {
            Vec3 now = goals2.subtract(this.who.getX(), this.who.getY() + 1.501, this.who.getZ());
            Vec3 was = this.pastTenseDirection;
            this.pastTenseDirection = now;
            if (was != null && this.rested <= 0 && !(FacePanel.blinkOnTurn() <= 0.0F)) {
                float turns = Aim.between(was.x, was.y, was.z, now.x, now.y, now.z);
                return turns >= FacePanel.blinkOnTurn();
            } else {
                return false;
            }
        }
    }

    private Vec3 whereToLook() {
        double turns = Math.toRadians(this.who.getYHeadRot());
        double tilt = Math.toRadians(this.tiltNow);
        double inFar = Math.cos(tilt);
        return new Vec3(
            this.who.getX() - Math.sin(turns) * inFar * 16.0,
            this.who.getY() + 1.501 - Math.sin(tilt) * 16.0,
            this.who.getZ() + Math.cos(turns) * inFar * 16.0
        );
    }

    private Vec3 asideOnPrep(float excess) {
        double turns = Math.toRadians(this.who.getYHeadRot() - excess);
        return new Vec3(this.who.getX() - Math.sin(turns) * 16.0, this.who.getY() + 1.501, this.who.getZ() + Math.cos(turns) * 16.0);
    }

    private void written2(Vec3 goals2, Face faceSkin) {
    }

    private static String round(double z2) {
        return String.format(Locale.ROOT, "%.1f", z2);
    }

    private void countsSpeed(float aside, float tilt) {
        if (!this.leadHead) {
            this.tickLead = 0;
            this.brakingNow = 1.0F;
            this.speedAside = FacePanel.headSpeed();
            this.speedTilt = FacePanel.headSpeed();
        } else {
            this.tickLead++;
            float far2 = Math.max(Math.abs(aside), Math.abs(tilt));
            float ACCELERATION = this.urgent ? 1.0F : Math.min(1.0F, this.tickLead / 5.0F);
            float tail = Math.max(20.0F, FacePanel.headSpeed() * 2.5F);
            float braking = Math.min(1.0F, far2 / tail);
            this.brakingNow = braking;
            float common = FacePanel.headSpeed() * ACCELERATION * braking;
            if (far2 < 0.001F) {
                this.speedAside = common;
                this.speedTilt = common;
            } else {
                this.speedAside = Math.max(1.0F, common * Math.abs(aside) / far2);
                this.speedTilt = Math.max(1.0F, common * Math.abs(tilt) / far2);
            }
        }
    }

    private void notSharpAcceleration(Vec3 whereTo, float tiltGoals2) {
        float turns = this.who.getYHeadRot();
        boolean inARow = this.wasTick == this.who.tickCount - 1;
        float wentAside = inARow ? Mth.wrapDegrees(turns - this.wasTurns) : 0.0F;
        float wentTilt = inARow ? this.tiltNow - this.wasTilt : 0.0F;
        this.wasTurns = turns;
        this.wasTilt = this.tiltNow;
        this.wasTick = this.who.tickCount;
        if (!this.urgent && !(Math.hypot(this.who.getX() - this.who.xo, this.who.getZ() - this.who.zo) > 0.05)) {
            float bonus = FacePanel.headSpeed() / 5.0F * Math.max(0.2F, this.brakingNow);
            double dx = whereTo.x - this.who.getX();
            double dz = whereTo.z - this.who.getZ();
            float mustAside = dx * dx + dz * dz < 1.0E-6
                ? 0.0F
                : Mth.wrapDegrees((float)(Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F - turns);
            float mustTilt = tiltGoals2 - this.tiltNow;
            this.speedAside = Math.min(this.speedAside, Math.max(1.0F, Math.signum(mustAside) * wentAside + bonus));
            this.speedTilt = Math.min(this.speedTilt, Math.max(1.0F, Math.signum(mustTilt) * wentTilt + bonus));
        }
    }

    public int getHeadRotSpeed() {
        return Math.max(1, Math.round(this.speedAside));
    }

    public boolean placesHead() {
        return this.placesHead;
    }

    private static float towardGoalsCorner(float fromWhere, float whereTo, float step2) {
        float difference = Mth.wrapDegrees(whereTo - fromWhere);
        return Math.abs(difference) <= step2 ? whereTo : fromWhere + Math.copySign(step2, difference);
    }

    private static int tickEye(float corner2, Face faceSkin) {
        float ride = Math.min(Math.abs(corner2), faceSkin.pupilReach());
        float seconds = ride / Math.max(faceSkin.eyeSpeed(), 1.0F);
        return Math.max(2, Math.round(seconds * 20.0F) + 2);
    }

    public int getMaxHeadYRot() {
        return Math.max(1, Math.round(FacePanel.headLimit()));
    }

    public void leadPupil(float lh, float lu, float ph, float pu, float speed, float span) {
        if (this.doll == null) {
            long now2 = System.nanoTime();
            if (this.pupilWound && !(speed <= 0.0F)) {
                float pastTense = (float)(now2 - this.pupilWhen) / 1.0E9F;
                this.pupilWhen = now2;
                if (!(pastTense <= 0.0F) && !(pastTense > 0.5F)) {
                    float step2 = speed * Math.max(span, 1.0E-4F) * pastTense;
                    this.zLh = towardGoals(this.zLh, lh, step2);
                    this.zLu = towardGoals(this.zLu, lu, step2);
                    this.zPh = towardGoals(this.zPh, ph, step2);
                    this.zPu = towardGoals(this.zPu, pu, step2);
                    this.noteDownArrival(this.zLh == lh && this.zLu == lu && this.zPh == ph && this.zPu == pu, now2);
                } else {
                    this.zLh = lh;
                    this.zLu = lu;
                    this.zPh = ph;
                    this.zPu = pu;
                }
            } else {
                this.pupilWound = true;
                this.pupilWhen = now2;
                this.zLh = lh;
                this.zLu = lu;
                this.zPh = ph;
                this.zPu = pu;
            }
        }
    }

    private void noteDownArrival(boolean arrived, long now2) {
        if (arrived && !this.pupilArrived) {
            this.arrivalWhen = now2;
        }

        this.pupilArrived = arrived;
    }

    private static float towardGoals(float fromWhere, float whereTo, float step2) {
        float difference = whereTo - fromWhere;
        return Math.abs(difference) <= step2 ? whereTo : fromWhere + Math.copySign(step2, difference);
    }

    public void leadSize(float width, float height, float behind) {
        if (this.doll == null) {
            long now2 = System.nanoTime();
            if (this.sizeWound && !(behind <= 0.0F)) {
                float pastTense = (float)(now2 - this.sizeWhen) / 1.0E9F;
                this.sizeWhen = now2;
                if (!(pastTense <= 0.0F) && !(pastTense > 0.5F)) {
                    float share2 = Math.min(1.0F, pastTense / behind);
                    this.widthNow = this.widthNow + (width - this.widthNow) * share2;
                    this.heightNow = this.heightNow + (height - this.heightNow) * share2;
                } else {
                    this.widthNow = width;
                    this.heightNow = height;
                }
            } else {
                this.sizeWound = true;
                this.sizeWhen = now2;
                this.widthNow = width;
                this.heightNow = height;
            }
        }
    }

    public void leadEyelid(Face faceSkin, float behind) {
        if (this.doll == null) {
            float[] must = new float[]{
                faceSkin.leftUp(),
                faceSkin.leftUpTilt(),
                faceSkin.leftDown(),
                faceSkin.leftDownTilt(),
                faceSkin.rightUp(),
                faceSkin.rightUpTilt(),
                faceSkin.rightDown(),
                faceSkin.rightDownTilt()
            };
            long now2 = System.nanoTime();
            if (this.eyelidNow != null && !(behind <= 0.0F)) {
                float pastTense = (float)(now2 - this.eyelidWhen) / 1.0E9F;
                this.eyelidWhen = now2;
                if (!(pastTense <= 0.0F) && !(pastTense > 0.5F)) {
                    float share2 = Math.min(1.0F, pastTense / behind);
                    this.eyelidRides = false;

                    for (int i = 0; i < must.length; i++) {
                        if (Math.abs(must[i] - this.eyelidNow[i]) > 0.01F) {
                            this.eyelidRides = true;
                        }

                        this.eyelidNow[i] = this.eyelidNow[i] + (must[i] - this.eyelidNow[i]) * share2;
                    }
                } else {
                    this.eyelidNow = must;
                }
            } else {
                this.eyelidNow = must;
                this.eyelidWhen = now2;
            }
        }
    }

    public float eyelidTop(boolean left) {
        return this.doll != null ? this.doll.top : this.eyelidNow[left ? 0 : 4];
    }

    public float tiltTop(boolean left) {
        return this.doll != null ? 0.0F : this.eyelidNow[left ? 1 : 5];
    }

    public float eyelidLower(boolean left) {
        return this.doll != null ? this.doll.lower : this.eyelidNow[left ? 2 : 6];
    }

    public float tiltLower(boolean left) {
        return this.doll != null ? 0.0F : this.eyelidNow[left ? 3 : 7];
    }

    public float widthPupil() {
        return this.doll != null ? this.doll.width : this.widthNow;
    }

    public float heightPupil() {
        return this.doll != null ? this.doll.height : this.heightNow;
    }

    public void leadSwim(Face faceSkin) {
        if (this.doll != null) {
            this.swimAside = 0.0F;
            this.swimAloft = 0.0F;
        } else {
            long now2 = System.nanoTime();
            if (this.swimWhen == 0L) {
                this.swimWhen = now2;
            } else {
                float pastTense = (float)(now2 - this.swimWhen) / 1.0E9F;
                this.swimWhen = now2;
                if (pastTense <= 0.0F || pastTense > 0.5F) {
                    pastTense = 0.0F;
                }

                float span = faceSkin.sway() * (faceSkin.alive() ? faceSkin.swayAlive() / 100.0F : 1.0F);
                boolean may = faceSkin.aiming()
                    && span > 0.0F
                    && !this.eyelidRides
                    && this.pupilArrived
                    && !this.anticGo()
                    && (float)(now2 - this.arrivalWhen) / 1.0E9F >= faceSkin.swayPause();
                if (!may) {
                    this.swimGoalsAside = 0.0F;
                    this.swimGoalsAloft = 0.0F;
                    this.waitTo = 0L;
                } else if (faceSkin.swaySmooth()) {
                    double tr = now2 / 1.0E9 / Math.max(faceSkin.swayWait(), 0.01);
                    this.swimGoalsAside = (float)(Math.cos(tr * 2.0 * Math.PI) * span);
                    this.swimGoalsAloft = (float)(Math.sin(tr * 2.0 * Math.PI) * span * 0.5);
                } else {
                    boolean arrived = Math.abs(this.swimAside - this.swimGoalsAside) < 0.01F && Math.abs(this.swimAloft - this.swimGoalsAloft) < 0.01F;
                    if (arrived) {
                        if (this.waitTo == 0L) {
                            int floor2 = Math.max(1, Math.round(faceSkin.swayWait() * 20.0F * 0.25F));
                            int tick2 = Blink.gap(this.who.getRandom().nextDouble(), faceSkin.swayWait(), floor2);
                            this.waitTo = now2 + (long)(tick2 / 20.0 * 1.0E9);
                        }

                        if (now2 >= this.waitTo) {
                            double corner2 = this.who.getRandom().nextDouble() * 2.0 * Math.PI;
                            double far = Math.sqrt(this.who.getRandom().nextDouble()) * span;
                            this.swimGoalsAside = (float)(Math.cos(corner2) * far);
                            this.swimGoalsAloft = (float)(Math.sin(corner2) * far * 0.6);
                            this.waitTo = 0L;
                        }
                    }
                }

                float step2 = faceSkin.swaySpeed() * pastTense;
                this.swimAside = towardGoals(this.swimAside, this.swimGoalsAside, step2);
                this.swimAloft = towardGoals(this.swimAloft, this.swimGoalsAloft, step2);
            }
        }
    }

    private void leadAntic() {
        this.deferred();
        if (this.anticWhich != 0) {
            this.anticGoTick++;
            Face faceSkin = FacePanel.face();
            float pastTense = this.anticGoTick / 20.0F;
            float hold2 = this.anticHold != null ? this.anticHold : faceSkin.trickHold();
            if (pastTense >= Trick.lasts(this.anticWhich, hold2, faceSkin.hurtBack())) {
                this.anticWhich = 0;
                this.anticHold = null;
                this.anticLineSpoken = false;
            }
        }

        float average = FacePanel.trickEvery();
        if (average <= 0.0F) {
            this.toAntic = -1;
        } else if (this.toAntic < 0) {
            this.woundAntic(average);
        } else if (this.toAntic > 0) {
            this.toAntic--;
        } else if (this.anticOffFromDoes && this.anticWhich != 0) {
            this.woundAntic(average);
        } else if (!this.state && !this.angry && !this.frightPlays()) {
            int which = Trick.choice(this.who.getRandom().nextDouble(), FacePanel.trickWeights());
            if (which != 0) {
                this.anticWhich = this.who.getRandom().nextBoolean() ? which : -which;
                this.anticNumber++;
                this.anticGoTick = 0;
                this.anticHold = null;
                this.anticOffFromDoes = false;
            }

            this.woundAntic(average);
        } else {
            this.woundAntic(average);
        }
    }

    private void woundAntic(float average) {
        this.toAntic = Blink.gap(this.who.getRandom().nextDouble(), average, Math.max(1, Math.round(average * 20.0F * 0.25F)));
    }

    public void leadAntic2(Face faceSkin) {
        Arrays.fill(this.anticNow, 0.0F);
        if (this.doll == null) {
            this.anticNew(faceSkin);
            if (this.tailWith >= 0.0) {
                float share2 = (float)((this.clock() - this.tailWith) / Math.max(0.01F, this.tailBehind));
                if (share2 >= 1.0F) {
                    this.tailWith = -1.0;
                } else {
                    float remainder = 1.0F - smoothOut(share2);

                    for (int i = 0; i < 12; i++) {
                        this.anticNow[i] = this.anticNow[i] + this.tail[i] * remainder;
                    }
                }
            }
        }
    }

    private void anticNew(Face faceSkin) {
        if (!(this.anticBegan < 0.0) && faceSkin.trick() != 0 && this.eyelidNow != null) {
            float pastTense = (float)(this.clock() - this.anticBegan);
            float STRENGTH = this.who instanceof BoryaEntity borya ? borya.huntStrength() : 0.0F;
            float[] step2 = Trick.step2(faceSkin.trick(), pastTense, faceSkin.trickHold(), this.eyelidNow, faceSkin.hurtBack(), this.dreamClient, STRENGTH);
            if (step2 != null) {
                System.arraycopy(step2, 0, this.anticNow, 0, Math.min(step2.length, this.anticNow.length));
            }
        }
    }

    public boolean anticGo() {
        for (float ch : this.anticNow) {
            if (ch != 0.0F) {
                return true;
            }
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
        this.antic(which, -1.0F);
    }

    public void antic(int which, float hold2) {
        if (!this.who.level().isClientSide) {
            this.fromWhereFaceSkin = FromWhere.where();
            if (Math.abs(which) == 5 || !this.frightPlays() && (!this.anticLineSpoken || this.anticWhich == 0)) {
                this.began2(which, hold2);
            } else {
                this.deferred3(which, hold2, false);
            }
        }
    }

    private void began2(int which, float hold2) {
        this.anticLineSpoken = false;
        this.anticHold = hold2 < 0.0F ? null : hold2;
        this.anticWhich = which;
        this.anticNumber++;
        this.anticGoTick = 0;
        this.anticOffFromDoes = true;
        this.woundAntic(Math.max(1.0F, FacePanel.trickEvery()));
    }

    public void faceSkinLineSpoken(int which, float hold2) {
        if (!this.who.level().isClientSide) {
            if (Math.abs(which) != 5 && this.frightPlays()) {
                this.deferred3(which, hold2, true);
            } else {
                this.began2(which, hold2);
                this.anticLineSpoken = true;
            }
        }
    }

    private void deferred3(int which, float hold2, boolean lineSpoken) {
        this.waitWhich = which;
        this.waitHold = hold2;
        this.waitLineSpoken = lineSpoken;
        this.waitWith = this.who.level().getGameTime();
    }

    private void deferred() {
        if (this.waitWhich != 0 && !this.frightPlays() && (this.waitLineSpoken || !this.anticLineSpoken || this.anticWhich == 0)) {
            int which = this.waitWhich;
            float hold2 = this.waitHold;
            boolean lineSpoken = this.waitLineSpoken;
            float pastTense = (float)(this.who.level().getGameTime() - this.waitWith) / 20.0F;
            this.waitWhich = 0;
            if (hold2 < 0.0F) {
                this.began2(which, hold2);
            } else {
                if (!(hold2 - pastTense > 0.25F)) {
                    return;
                }

                this.began2(which, hold2 - pastTense);
            }

            this.anticLineSpoken = lineSpoken;
        }
    }

    public void state(boolean hold) {
        this.state = hold;
    }

    public boolean state() {
        return this.state;
    }

    public void angry2(float remained, boolean important) {
        if (!this.who.level().isClientSide) {
            this.angry = remained > 0.0F;
            if (this.angry && !this.frightPlays() && this.waitWhich == 0) {
                float hold2 = this.anticHold != null ? this.anticHold : FacePanel.face().trickHold();
                boolean returnName2 = this.anticWhich != 0 && Trick.returnName2(this.anticWhich, this.anticGoTick / 20.0F, hold2);
                if (this.anticWhich == 11 && !returnName2) {
                    this.extend(11, remained);
                    if (!important) {
                        this.anticLineSpoken = false;
                    }
                } else if (!important || this.anticWhich == 0 || returnName2) {
                    this.began2(11, remained);
                }
            }
        }
    }

    public boolean angry() {
        return this.angry;
    }

    public void fight(int which) {
        if (!this.who.level().isClientSide) {
            long now2 = this.who.level().getGameTime();
            this.fightFaceSkin = which;
            this.fightTo = now2 + 2L;
            if (!this.frightPlays() && this.waitWhich == 0) {
                float hold2 = this.anticHold != null ? this.anticHold : FacePanel.face().trickHold();
                boolean returnName2 = this.anticWhich != 0 && Trick.returnName2(this.anticWhich, this.anticGoTick / 20.0F, hold2);
                if (this.anticWhich == which && !returnName2) {
                    if (now2 % 10L == 0L) {
                        this.extend(which, 1.0F);
                    }

                    this.anticLineSpoken = false;
                } else if (now2 >= this.requiredTo || this.anticWhich == 0 || returnName2) {
                    if (which != 16 || !this.anticLineSpoken || this.anticWhich == 0 || returnName2) {
                        this.began2(which, 1.0F);
                    }
                }
            }
        }
    }

    public boolean hunt() {
        return this.fightFaceSkin == 17 && this.who.level().getGameTime() <= this.fightTo;
    }

    public boolean fightFaceSkin() {
        return this.fightFaceSkin != 0 && this.who.level().getGameTime() <= this.fightTo;
    }

    public void required(float seconds) {
        this.requiredTo = this.who.level().getGameTime() + Math.round(seconds * 20.0F);
    }

    public void past(int which, float hold2) {
        if (!this.state && !this.angry && !this.fightFaceSkin() && (!this.anticLineSpoken || this.anticWhich == 0) && !this.frightPlays()) {
            this.antic(which, hold2);
        }
    }

    public void extinguish(int which) {
        if (!this.who.level().isClientSide && this.waitWhich == which) {
            this.waitWhich = 0;
        }

        if (!this.who.level().isClientSide && this.anticWhich == which) {
            float was = this.anticHold != null ? this.anticHold : FacePanel.face().trickHold();
            this.anticHold = Math.min(was, Trick.holdTo(which, this.anticGoTick / 20.0F));
        }
    }

    public void extend(int which, float more) {
        if (!this.who.level().isClientSide && this.anticWhich == which) {
            float was = this.anticHold != null ? this.anticHold : FacePanel.face().trickHold();
            this.anticHold = Math.max(was, Trick.holdStill(which, this.anticGoTick / 20.0F, more));
        }
    }

    public void extendLineSpoken(int which, float more) {
        if (!this.who.level().isClientSide && this.anticWhich == which) {
            this.extend(which, more);
            this.anticLineSpoken = true;
        }
    }

    public boolean frightPlays() {
        if (Math.abs(this.anticWhich) != 5) {
            return false;
        }

        float hold2 = this.anticHold != null ? this.anticHold : FacePanel.face().trickHold();
        return this.anticGoTick / 20.0F < Trick.frightPlays(hold2);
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
        } else {
            return left ? this.zLh : this.zPh;
        }
    }

    public float pupilBy(boolean left) {
        if (this.doll != null) {
            return this.doll.pupil[left ? 0 : 1][1];
        } else {
            return left ? this.zLu : this.zPu;
        }
    }

    public Face face() {
        return this.doll != null ? Face.CALM : this.face;
    }

    public float blinkAmount() {
        if (this.doll != null) {
            return this.doll.blink;
        } else if (this.blinkStarted == 0L) {
            return 0.0F;
        } else {
            long passed = (System.nanoTime() - this.blinkStarted) / 1000000L;
            if (passed >= 0L && passed < 233L) {
                double done = passed / 233.0;
                return (float)Math.sin(done * Math.PI) * 96.0F;
            } else {
                return 0.0F;
            }
        }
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
