/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Diary;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Heat;
import net.donila.friend.move.Move;
import net.donila.friend.move.Terrain;
import net.donila.friend.perception.Weather;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.talk.Sounds;
import net.donila.friend.task.Afar;
import net.donila.friend.task.Boom;
import net.donila.friend.task.Foe;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Task;
import net.donila.friend.task.GoesOut;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.tag.FluidTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import java.util.Random;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public final class Water {
    static final int LOOK = 20;
    static final int PAUSE_MIN = 40;
    static final int PAUSE_MAX = 60;
    static final int WAIT_WATER = 200;
    static final double DEEPER = 0.3;
    static final int ENDURANCE = 5;
    static final int CLIMBED_OUT = 20;
    static final float ANGRY = 2.0f;
    static final int UNHAPPY = 200;
    static final int RELEASE = 100;
    static final int STOCK = 60;
    static final double NEARBY = 5.0;
    static final double ALONG_WILL_REACH = 10.0;
    static final int ALONG_LOOK = 10;
    static final int WAIT_DOES = 60;
    static final int GETTING_UP = 30;
    static final double BY_MIDDLE = 0.5;
    static final double ON_PREP_CELL = 0.9;
    static final int LEVEL_N = 15;
    static final int WET = 300;
    static final double DRIPPED_ON_PREP_1 = 2.0;
    static final double DRIPPED_ON_PREP_15 = 80.0;
    static final double GROWTH = 2.0;
    static final double GROWTH_CROUCH = 1.75;
    static final double UNDER_CROWN = 0.1;
    public static final String CRUMPLES = "мялся у воды";
    public static final String USEFUL = "полез в воду";
    public static final String FALLEN = "упал в воду";
    public static final String ESCAPED = "прыгнул в воду от огня";
    public static final String CLIMBED_OUT_FROM_WATER = "вылез из воды";
    private long crumplesWith = -1L;
    private Vec3d onPrepWater;
    private Lines.Phrase beforeWater;
    private boolean willSay;
    private long waitWaterTo = -1L;
    private boolean inWater;
    private int wetTick;
    private int dryTick;
    private boolean escaped;
    private boolean run;
    private boolean offFromHeat;
    private long climbedOutWith = -1L;
    private int wet2;
    private boolean pours;
    private boolean underRain;
    private long faceSkinTo = -1L;
    private long tick;
    private boolean willSayClimbedOut;
    private PlayerEntity pushed;
    static final long PUSHED_TICK = 40L;
    static final long POUTS_BEHIND_WATER = 1200L;
    private Shore shore = Shore.NO;
    private long shoreWith;
    private PlayerEntity you;
    private Lines.Phrase climbedOutPhrase;
    private String howOnPrepShore = "";
    private int climbedOutWillSay;
    private boolean holdOnPrepShore;
    private double soakedTo;
    private double dripped4;
    private int dripped2;
    private double drippedTo;
    private Lines.Phrase say;
    private int piece3 = -1;
    private int gaze = 0;
    private int hitches;
    private int splashIn2;
    private int phrase;
    private String last = "";

    public boolean standAWhile(BoryaEntity who, Move move) {
        long now2 = who.getEntityWorld().getTime();
        if (this.shore == Shore.LOOK2 || this.shore == Shore.SAY) {
            if (!this.holdOnPrepShore) {
                Vec3d middle = Vec3d.ofBottomCenter((Vec3i)move.from());
                double toMiddle = Math.hypot(who.getX() - middle.x, who.getZ() - middle.z);
                boolean jump = move.kind() == Move.Kind.JUMP || move.kind() == Move.Kind.DROP;
                this.holdOnPrepShore = toMiddle <= 0.5 || jump && who.isOnGround() && toMiddle <= 0.9;
            }
            return this.holdOnPrepShore;
        }
        if (this.crumplesWith >= 0L) {
            if (Water.enters(who, move) && !this.timeToGo(who, now2)) {
                return true;
            }
            this.grip2(who, Water.enters(who, move) ? "пошёл в воду" : "дорога увела от воды");
            return false;
        }
        if (!Water.enters(who, move) || who.isTouchingWater()) {
            return false;
        }
        if (who.tasks().current() instanceof Foe) {
            return false;
        }
        if (who.tasks().current() instanceof GoesOut) {
            return false;
        }
        if (!who.said().may(Lines.BEFORE_WATER, now2)) {
            return false;
        }
        this.crumples2(who, move, now2);
        return true;
    }

    static boolean enters(BoryaEntity who, Move move) {
        return !Terrain.wet((BlockView)who.getEntityWorld(), move.from()) && !Terrain.pocket((BlockView)who.getEntityWorld(), move.from()) && Terrain.wet((BlockView)who.getEntityWorld(), move.to());
    }

    private boolean timeToGo(BoryaEntity who, long now2) {
        long stands = now2 - this.crumplesWith;
        if (stands < 40L) {
            return false;
        }
        return stands >= 60L || this.willSay && !who.bubble().my(this);
    }

    private void crumples2(BoryaEntity who, Move move, long now2) {
        this.crumplesWith = now2;
        this.willSay = false;
        this.waitWaterTo = now2 + 60L + 200L;
        this.onPrepWater = Vec3d.ofCenter((Vec3i)move.to());
        ++this.hitches;
        who.said().was(Lines.BEFORE_WATER, now2);
        this.beforeWater = Lines.aboutIt(Lines.BEFORE_WATER, (Entity)who, who.met(), who.getEntityWorld().random);
        who.eyes().look2(this.onPrepWater, false);
        int tick2 = Math.max(40, 20 + Math.round(this.beforeWater.hold(0) * 20.0f));
        this.faceSkin(who, this.beforeWater.gazeBegan(), (float)tick2 / 20.0f);
        McFriend.LOGGER.info("Боря: вода — мнусь у края {}, впереди вода {}", move.from().toShortString(), move.to().toShortString());
    }

    private void grip2(BoryaEntity who, String whySo) {
        McFriend.LOGGER.info("Боря: вода — мялся {} тиков, {}", (who.getEntityWorld().getTime() - this.crumplesWith), whySo);
        if (!this.willSay) {
            who.eyes().extinguish(this.gaze);
            this.written2(who, CRUMPLES, "молча — " + whySo, "дорога легла через воду", who.getEntityWorld().getTime());
        }
        if (this.onPrepWater != null && this.onPrepWater.equals(who.eyes().point())) {
            who.eyes().release2();
        }
        this.crumplesWith = -1L;
        this.onPrepWater = null;
    }

    public void tick(BoryaEntity who) {
        long now2;
        this.tick = now2 = who.getEntityWorld().getTime();
        if (this.crumplesWith >= 0L) {
            if (!who.stands() && !who.pondering()) {
                this.grip2(who, "дорогу бросили");
            } else if (!this.willSay && now2 - this.crumplesWith >= 20L) {
                this.sayBeforeWater(who, now2);
            }
        }
        if (who.perished() || who.inFaint()) {
            if (this.inWater || this.shore != Shore.NO) {
                this.inWater = false;
                this.wetTick = 0;
                this.dryTick = 0;
                this.willSayClimbedOut = false;
                this.forgetsShore();
            }
            this.wet(who);
            who.eyes().state(false);
            return;
        }
        this.faceSkinAlongPiece(who);
        this.water(who, now2);
        this.wet(who);
        if (!who.isSleeping()) {
            this.dripped(who, now2);
        }
        this.onPrepShore(who, now2);
        who.eyes().state(this.wet3());
        this.unhappy(who, now2);
    }

    private void sayBeforeWater(BoryaEntity who, long now2) {
        this.willSay = true;
        if (this.beforeWater.empty()) {
            Sounds.voice((Entity)who, this.beforeWater.voice());
            this.written2(who, CRUMPLES, "молча — фраз нет", "дорога легла через воду", now2);
            return;
        }
        this.say2(who, this.beforeWater, Lines.BEFORE_WATER, CRUMPLES, "дорога легла через воду", now2);
    }

    private void water(BoryaEntity who, long now2) {
        boolean wet = who.getFluidHeight(FluidTags.WATER) > 0.3;
        boolean run2 = who.fleeing();
        if (run2 && !this.run) {
            this.offFromHeat = Heat.of((BlockView)who.getEntityWorld()).body(who.getBlockPos()) < 5;
        }
        this.run = run2;
        if (this.inWater) {
            int n = this.dryTick = wet ? 0 : this.dryTick + 1;
            if (this.dryTick == 1) {
                this.climbedOutWith = now2;
            }
            if (this.dryTick >= 20) {
                this.inWater = false;
                this.wetTick = 0;
                this.climbedOut(who, now2);
            }
            return;
        }
        if (!wet) {
            this.wetTick = 0;
            if (!who.isTouchingWater()) {
                this.escaped = run2 && this.offFromHeat || who.tasks().current() instanceof GoesOut;
            }
            return;
        }
        if (++this.wetTick < 5 && now2 > this.waitWaterTo) {
            return;
        }
        this.inWater = true;
        this.dryTick = 0;
        this.splashIn(who, now2);
    }

    private void splashIn(BoryaEntity who, long now2) {
        boolean owInRemark;
        String whySo;
        HomeIdle home2;
        ++this.splashIn2;
        boolean afterHesitation = now2 <= this.waitWaterTo;
        this.waitWaterTo = -1L;
        Task task2 = who.tasks().current();
        if (task2 instanceof NothingToDo || task2 instanceof Afar || task2 instanceof HomeIdle && (home2 = (HomeIdle)task2).alive()) {
            who.tasks().interrupted(who, "плюхнулся в воду");
        }
        this.willSayClimbedOut = false;
        boolean self = afterHesitation || !who.getRoute().isEmpty() && !who.fleeing();
        String event = self ? USEFUL : FALLEN;
        String string = whySo = self ? "дорога легла через воду" : "не сам: провалился или столкнули";
        if (this.escaped) {
            Sounds.ow((Entity)who);
            this.last = "спасался";
            this.written2(who, ESCAPED, "одно «ай»", "огонь рядом", now2);
            McFriend.LOGGER.info("Боря: вода — плюхнулся, спасаясь от жара: одно «ай»");
            return;
        }
        if (Tiredness.withoutStrength(who) && Remark.say2(who, Lines.IN_WATER_WITHOUT_STRENGTH, null)) {
            this.last = "без сил";
            this.written2(who, event, "«сил плыть нет»", whySo, now2);
            McFriend.LOGGER.info("Боря: вода — плюхнулся без сил: «сил плыть нет»");
            return;
        }
        PlayerEntity pushed = who.pushed(40L);
        if (pushed != null) {
            Sounds.ow((Entity)who);
            this.faceSkin(who, 11, 2.0f);
            this.last = "столкнул";
            this.willSayClimbedOut = true;
            this.pushed = pushed;
            this.written2(who, FALLEN, "«ай» и злость", "столкнул " + pushed.getName().getString() + ": удар или толчок не раньше 2 с", now2);
            McFriend.LOGGER.info("Боря: вода — меня столкнул {}: «ай» и злость, вылезу — скажу", pushed.getName().getString());
            return;
        }
        if (!afterHesitation) {
            if (!who.said().may(Lines.BEFORE_WATER, now2)) {
                Sounds.ow((Entity)who);
                this.last = "перерыв";
                this.written2(who, event, "молча, одно «ай» — пяти минут не прошло", whySo, now2);
                McFriend.LOGGER.info("Боря: вода — плюхнулся, пяти минут не прошло: одно «ай»");
                return;
            }
            who.said().was(Lines.BEFORE_WATER, now2);
        }
        this.last = "злится";
        this.willSayClimbedOut = true;
        Lines.Phrase f = Lines.aboutIt(Lines.SPLASH_IN, (Entity)who, who.met(), who.getEntityWorld().random, Set.of(afterHesitation ? "нарочно" : "случайно"));
        boolean bl = owInRemark = !f.empty() && f.piece2().get(0).pause() == 0 && "урон".equals(f.piece2().get(0).voice());
        if (!owInRemark) {
            Sounds.ow((Entity)who);
        }
        this.faceSkin(who, f.gazeBegan(), f.empty() ? 2.0f : f.hold(0));
        if (f.empty()) {
            this.written2(who, event, "«ай» и обида, молча — фраз нет", whySo, now2);
            McFriend.LOGGER.info("Боря: вода — плюхнулся: «ай» и злость, фраз в water_in.md нет");
            return;
        }
        this.say2(who, f, Lines.SPLASH_IN, event, whySo, now2);
    }

    private void climbedOut(BoryaEntity who, long now2) {
        double far;
        if (!this.willSayClimbedOut) {
            this.written2(who, CLIMBED_OUT_FROM_WATER, "молча — заходил без слов", "вылез мокрым", now2);
            return;
        }
        this.willSayClimbedOut = false;
        Lines.Phrase f = Lines.aboutIt(this.pushed != null ? Lines.WATER_PUSHED : Lines.CLIMBED_OUT, (Entity)who, who.met(), who.getEntityWorld().random);
        if (f.empty()) {
            this.pushed = null;
            this.written2(who, CLIMBED_OUT_FROM_WATER, "молча — фраз нет", "вылез мокрым", now2);
            return;
        }
        PlayerEntity you = this.pushed != null && this.pushed.isAlive() && this.pushed.getEntityWorld() == who.getEntityWorld() ? this.pushed : Boom.player(who);
        double d = far = you == null ? Double.MAX_VALUE : (double)who.distanceTo((Entity)you);
        if (far <= 5.0 || far <= 10.0 && who.ordered()) {
            this.sayOnPrepShore(who, f, you, "встал рядом с тобой");
            return;
        }
        if (far <= 10.0) {
            this.shore = Shore.WAIT_ALONG_WILL_REACH;
            this.shoreWith = now2;
            this.you = you;
            this.climbedOutPhrase = f;
            return;
        }
        this.sayClimbedOut(who, f, "на ходу — тебя рядом нет", now2);
    }

    public void sayOnPrepShore(BoryaEntity who, Lines.Phrase f, PlayerEntity you, String how) {
        if (f == null || f.empty()) {
            return;
        }
        if (you == null) {
            this.sayClimbedOut(who, f, "на ходу — тебя рядом нет", who.getEntityWorld().getTime());
            return;
        }
        this.shore = Shore.LOOK2;
        this.shoreWith = who.getEntityWorld().getTime();
        this.you = you;
        this.climbedOutPhrase = f;
        this.howOnPrepShore = how;
        who.eyes().look2((Entity)you);
    }

    private void sayClimbedOut(BoryaEntity who, Lines.Phrase f, String how, long now2) {
        ++this.climbedOutWillSay;
        PlayerEntity pushed = this.pushed;
        this.say2(who, f, pushed != null ? Lines.WATER_PUSHED : Lines.CLIMBED_OUT, CLIMBED_OUT_FROM_WATER, "вылез из воды — " + how, now2);
        if (pushed != null) {
            this.pushed = null;
            who.hurtBehindWater(now2 + 1200L);
            who.pouts(pushed, now2 + 1200L);
            McFriend.LOGGER.info("Боря: вода — {} меня столкнул: минуту злюсь и дуюсь", pushed.getName().getString());
        }
    }

    private void onPrepShore(BoryaEntity who, long now2) {
        switch (this.shore.ordinal()) {
            case 1: {
                boolean gettingUp;
                who.eyes().look2((Entity)this.you);
                long pastTense = now2 - this.shoreWith;
                boolean bl = gettingUp = who.stands() || who.getRoute().isEmpty();
                if (!who.eyes().onPrepGoals() && pastTense < 10L || !gettingUp && pastTense < 30L) break;
                this.sayClimbedOut(who, this.climbedOutPhrase, this.howOnPrepShore, now2);
                this.shore = Shore.SAY;
                break;
            }
            case 2: {
                if (who.bubble().my(this)) {
                    who.eyes().look2((Entity)this.you);
                    return;
                }
                if (this.you != null && who.eyes().who2() == this.you) {
                    who.eyes().release2();
                }
                this.forgetsShore();
                break;
            }
            case 3: {
                if (now2 - this.shoreWith <= 60L) break;
                this.sayClimbedOut(who, this.climbedOutPhrase, "на ходу — подойти не вышло", now2);
                this.forgetsShore();
                break;
            }
        }
    }

    private void forgetsShore() {
        this.shore = Shore.NO;
        this.you = null;
        this.climbedOutPhrase = null;
        this.holdOnPrepShore = false;
    }

    public boolean waitAlongWillReach() {
        return this.shore == Shore.WAIT_ALONG_WILL_REACH;
    }

    public PlayerEntity whomDat() {
        return this.you;
    }

    public Lines.Phrase takeAlongWillReach() {
        Lines.Phrase f = this.climbedOutPhrase;
        this.forgetsShore();
        return f;
    }

    private void dripped(BoryaEntity who, long now2) {
        World world;
        int levelN;
        double DEEPER = who.getFluidHeight(FluidTags.WATER);
        if (DEEPER > 0.3) {
            this.soakedTo = Math.max(this.soakedTo, who.isSwimming() ? 2.0 : Math.min(2.0, DEEPER));
            this.dripped4 = 0.0;
            return;
        }
        if (this.underRain) {
            this.soakedTo = 2.0;
        }
        if ((levelN = this.levelN()) <= 0) {
            if (!this.wet3()) {
                this.soakedTo = 0.0;
            }
            return;
        }
        if (this.soakedTo <= 0.0 || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        double inSeconds = 2.0 * Math.pow(40.0, (double)(levelN - 1) / 14.0);
        this.dripped4 += inSeconds / 20.0;
        while (this.dripped4 >= 1.0) {
            this.dripped4 -= 1.0;
            Vec3d where = Water.dripped3(who, this.soakedTo);
            world3.spawnParticles((ParticleEffect)ParticleTypes.FALLING_WATER, where.x, where.y, where.z, 1, 0.0, 0.0, 0.0, 0.0);
            ++this.dripped2;
            this.drippedTo = Math.max(this.drippedTo, where.y - Math.min(who.prevY, who.getY()));
        }
    }

    private void wet(BoryaEntity who) {
        boolean rain;
        boolean inWater = who.getFluidHeight(FluidTags.WATER) > 0.3;
        Weather.Summary weather = who.weather().now2();
        this.underRain = rain = weather.where() == Weather.Where.ON_PREP_HIM_LOC && weather.what() != Weather.Precipitation.SNOW;
        boolean bl = this.pours = this.inWater || inWater || rain;
        this.wet2 = inWater ? 300 : (rain ? Math.min(300, this.wet2 + 1) : Math.max(0, this.wet2 - 1));
    }

    public int levelN() {
        return (this.wet2 + 19) / 20;
    }

    private static Vec3d dripped3(BoryaEntity who, double howFar) {
        double z;
        double x;
        double inDeeper;
        double aside;
        Random lot = who.getEntityWorld().random;
        double share2 = (who.isInSneakingPose() ? 1.75 : 2.0) / 2.0;
        double y = lot.nextDouble() * Math.min(1.9 * share2, howFar * share2);
        if (y < 0.75 * share2) {
            aside = 0.25;
            inDeeper = 0.125;
        } else if (y < 1.5 * share2) {
            aside = 0.4375;
            inDeeper = 0.125;
        } else {
            aside = 0.25;
            inDeeper = 0.25;
        }
        double edge = lot.nextDouble() * 2.0 * ((aside += 0.03) + (inDeeper += 0.03));
        if (edge < 2.0 * aside) {
            x = edge - aside;
            z = lot.nextBoolean() ? inDeeper : -inDeeper;
        } else {
            z = edge - 2.0 * aside - inDeeper;
            x = lot.nextBoolean() ? aside : -aside;
        }
        double turns = Math.toRadians(who.bodyYaw);
        double forwardX = -Math.sin(turns);
        double forwardZ = Math.cos(turns);
        double rightX = -Math.cos(turns);
        double rightZ = -Math.sin(turns);
        return new Vec3d(who.prevX + rightX * x + forwardX * z, Math.min(who.prevY, who.getY()) + y, who.prevZ + rightZ * x + forwardZ * z);
    }

    public boolean occupied(BoryaEntity who) {
        return this.wet3() || this.crumplesWith >= 0L || this.shore != Shore.NO || who.bubble().my(this);
    }

    public boolean wet3() {
        return this.inWater || this.wet2 > 0;
    }

    private void unhappy(BoryaEntity who, long now2) {
        long hold;
        if (now2 < who.hurtTo()) {
            return;
        }
        if (this.pours) {
            hold = now2 + 60L;
        } else if (this.wet2 > 100) {
            hold = now2 + (long)this.wet2 - 100L;
        } else {
            return;
        }
        int go2 = who.eyes().anticNow();
        if (go2 == 0) {
            who.eyes().antic(14, (float)(hold - now2) / 20.0f);
            this.faceSkinTo = hold;
            return;
        }
        if (go2 != 14) {
            return;
        }
        if (this.pours ? this.faceSkinTo - now2 < 20L : this.faceSkinTo < hold) {
            who.eyes().extend(14, (float)(hold - now2) / 20.0f);
            this.faceSkinTo = hold;
        }
    }

    private void say2(BoryaEntity who, Lines.Phrase f, Identifier kind, String event, String whySo, long now2) {
        who.bubble().say2(f, this);
        who.met().met(kind);
        this.say = f;
        this.piece3 = -1;
        ++this.phrase;
        who.diary().write(now2, f.youDat() ? "сказал игроку" : event, "«" + f.text() + "»", "", 1, Water.task2(who), whySo);
        McFriend.LOGGER.info("Боря: вода — «{}» ({})", f.text(), whySo);
    }

    private void written2(BoryaEntity who, String event, String what, String whySo, long now2) {
        who.diary().write(now2, event, what, "", 1, Water.task2(who), whySo);
    }

    private static String task2(BoryaEntity who) {
        return who.ordered() ? "приказ человека" : who.tasks().now();
    }

    private void faceSkinAlongPiece(BoryaEntity who) {
        int faceSkin;
        if (this.say == null) {
            return;
        }
        if (who.bubble().whose() != this) {
            this.say = null;
            return;
        }
        int now2 = who.bubble().piece3();
        if (now2 < 0 || now2 == this.piece3) {
            return;
        }
        this.piece3 = now2;
        if (now2 < this.say.piece2().size() && this.say.piece2().get(now2).blink2()) {
            who.eyes().blinkNow();
        }
        if ((faceSkin = this.say.gazePiece(now2)) != this.gaze) {
            this.faceSkin(who, faceSkin, this.say.hold(now2));
        }
    }

    private void faceSkin(BoryaEntity who, int faceSkin, float seconds) {
        this.gaze = faceSkin;
        if (faceSkin == 0) {
            return;
        }
        if (who.eyes().anticNow() == faceSkin) {
            who.eyes().extend(faceSkin, seconds);
        } else {
            who.eyes().antic(faceSkin, seconds);
        }
    }

    public boolean crumples() {
        return this.crumplesWith >= 0L;
    }

    public boolean inWater() {
        return this.inWater;
    }

    public long climbedOut() {
        return this.climbedOutWith;
    }

    public int climbedOutWillSay() {
        return this.climbedOutWillSay;
    }

    public int dripped2() {
        return this.dripped2;
    }

    public double drippedTo() {
        return this.drippedTo;
    }

    public double soakedTo() {
        return this.soakedTo;
    }

    public String onPrepShore() {
        return this.shore.name();
    }

    public int hitches() {
        return this.hitches;
    }

    public int splashIn2() {
        return this.splashIn2;
    }

    public int phrase() {
        return this.phrase;
    }

    public String last() {
        return this.last;
    }

    static {
        Diary.category2(CRUMPLES, Diary.Category.IMPRESSIONS);
        Diary.category2(USEFUL, Diary.Category.IMPRESSIONS);
        Diary.category2(FALLEN, Diary.Category.DANGER);
        Diary.category2(ESCAPED, Diary.Category.DANGER);
        Diary.category2(CLIMBED_OUT_FROM_WATER, Diary.Category.IMPRESSIONS);
    }

    private static enum Shore {
        NO,
        LOOK2,
        SAY,
        WAIT_ALONG_WILL_REACH;

    }
}

