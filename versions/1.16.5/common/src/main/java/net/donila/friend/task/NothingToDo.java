/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.minecraft.world.event.GameEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.Appearance;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.mind.Settings;
import net.donila.friend.perception.Ears;
import net.donila.friend.talk.Hears;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Idle;
import net.donila.friend.task.Shelter;
import net.donila.friend.task.Sights;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Survey;
import net.donila.friend.task.Task;
import net.donila.friend.task.Threat;
import net.donila.friend.task.Watched;
import net.donila.friend.task.Underground;
import net.donila.friend.task.Watches;
import net.donila.friend.task.Cramped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class NothingToDo
implements Task {
    private final boolean home2;
    private Object masterN = this;
    static final double LEASH = 32.0;
    static final double WANDER_MIN = 4.0;
    static final double WANDER_MAX = 28.0;
    static final double FAR = 64.0;
    static final double SHORT_MAX = 10.0;
    static final int CHECK_EVERY = 20;
    static final int WATER_WAIT = 20;
    static final double ROOM = 24.0;
    static final double ROOM_UNDER_GROUND = 6.0;
    private boolean youUnderGround;
    static final int WANDER_TRIES = 16;
    static final int WANDER_SPAN = 6;
    static final double NEAR = 2.5;
    static final int PAUSE_FIRST = 40;
    static final int PAUSE_MOST = 600;
    static final int WANDER_LIMIT = 900;
    static final int LOOK_LIMIT = 600;
    static final float INSPECT_CHANCE = 0.35f;
    static final int INSPECT_GAP = 600;
    static final int SEEN_FOR = 6000;
    static final int SIGHT_RADIUS = 12;
    static final int SIGHT_HEIGHT = 4;
    static final int SIGHT_TRIES = 4;
    static final double LOOK_REACH = 3.5;
    static final double THROUGH_GLASS = 6.0;
    static final int LOOK_MIN = 30;
    static final int LOOK_MAX = 50;
    static final int GLANCE_MIN = 40;
    static final int GLANCE_MAX = 60;
    static final int GLANCE_GAP = 400;
    static final float ALONG_EYE = 0.5f;
    static final double GLANCES = 10.0;
    static final int GAZE_OFF_FROM = 40;
    static final int GAZE_TO = 80;
    static final int LOOK_OFF_FROM = 30;
    static final int LOOK_TO = 60;
    static final double REBUILD = 2.5;
    static final int CHECK = 10;
    static final int ALONG_LOOK = 10;
    static final int WAIT_SIGHT = 100;
    static final double REQUEST_WORD = 24.0;
    static final int SKY_OFF_FROM = 1200;
    static final int SKY_TO = 6000;
    static final int ON_PREP_SKY_OFF_FROM = 60;
    static final int ON_PREP_SKY_TO = 100;
    static final int SKY_AGAIN = 100;
    static final double SKY_LOWER = 0.1;
    static final double TO_SKY = 100.0;
    static final int NEW_MOON = 4;
    static final float ALONG_RETURN = 15.0f;
    static final int TURNS_LONG = 40;
    static final int LOOKED_AROUND = 10;
    static final int STARED_OFF_FROM = 40;
    static final int STARED_TO = 60;
    static final int STARED_SAY = 120;
    static final int LOOK_AND_SAY = 20;
    static final int LED_AWAY_GAZE = 20;
    static final int LOOK_LONG = 200;
    static final int NOT_ANSWER = 400;
    static final int NOT_ANSWER_AT_ONCE_NOW = 40;
    static final int LOOK_INNER = 1;
    static final int LOOK_OUTER = 2;
    static final int LOOK_DOWN = 2;
    static final int LOOK_UP = 1;
    public static final long THOUGHT_SILENT = 3600L;
    static final double THOUGHT_YOU_NEAREST = 16.0;
    static final double THOUGHT_IN_FAR = 24.0;
    private int thoughtNotEarly;
    private Phase phase = Phase.REST;
    private boolean wantedSay;
    private boolean willSay;
    private int sight2;
    private int waitSight;
    private boolean surprise;
    private int gaze = 0;
    private int piece3 = -1;
    private Entity lookOnPrep;
    private int look;
    private int toGaze;
    private Vec3d beastWas;
    private int caughtUp2;
    private Lines.Phrase line;
    private int left;
    private final Idle idle = new Idle(false);
    private final Survey inspects = new Survey();
    private final Watches track = new Watches();
    private int trip = -1;
    private BlockPos target;
    private int walked;
    private int fails;
    private boolean company;
    private int nextCheck;
    private PlayerEntity player;
    private Sights.Thing sight;
    private boolean ordered;
    private int nextInspect;
    private int nextGlance;
    private int nextSky;
    private Identifier sky;
    private BlockPos whereToGo;
    private Phase whyGo;
    private int turnsTick;
    private int lookedAround;
    private int noticedBehind = 60;
    private int ledAway;
    private int inAnswerTick;
    private int notAnswerTo;
    private int notLookedAroundTo;
    private Vec3d youLook;
    private int youLookTick;
    private int notThereToSameTo;
    static final double LISTEN = 12.0;
    static final int LOOKED_AROUND2 = 30;
    static final int NOT_LOOKED_AROUND = 160;
    static final int YOU_STARED = 40;
    static final int THERE_TO_SAME = 40;
    static final int NOT_THERE_TO_SAME = 400;
    static final double THAT_SAME = 1.5;
    static final int THERE_TO_SAME_EVERY = 5;
    static final double YOU_FAR = 24.0;
    static final double LANDMARK_OFF_FROM = 3.0;
    static final double LANDMARK_TO = 12.0;
    static final double TOWARD_LANDMARK = 0.4;
    static final int LOOK_OVER = 40;
    private Sights.Notable towardLandmark;
    private final Map<Object, Integer> seen = new HashMap<Object, Integer>();
    private boolean waitNights;
    static final int ALONG_FAR_OFF_FROM = 3;
    static final int ALONG_FAR_TO = 4;
    static final int ALONG_FAR_UP = 3;
    static final double UNDER_RAIN_FAR = 4.0;
    static final int UNDER_RAIN_ATTEMPTS = 6;

    public NothingToDo() {
        this(false);
    }

    NothingToDo(boolean home2) {
        this.home2 = home2;
    }

    void masterN(Object whose) {
        this.masterN = whose;
    }

    private Vec3d anchor(BoryaEntity who) {
        if (this.home2) {
            HomeMemory.Home home = who.home().home();
            return home == null ? null : new Vec3d(home.x(), (double)home.lower(), home.z());
        }
        return this.player == null ? null : this.player.getPos();
    }

    boolean listen2(BoryaEntity who) {
        return !this.home2 || !who.silentWithoutYouDat();
    }

    private double room() {
        return this.youUnderGround ? 6.0 : 24.0;
    }

    @Override
    public String name() {
        return "nothing to do";
    }

    @Override
    public int rank() {
        return 0;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        this.notice(who);
        return this.company;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.trip = -1;
        this.target = null;
        this.sight = null;
        this.fails = 0;
        who.hurry(false);
        this.rest(who);
    }

    @Override
    public void tick(BoryaEntity who) {
        this.waitNights = who.waitNightsBy() != null;
        this.notice(who);
        if (!this.company) {
            return;
        }
        Identifier ordered2 = who.ordered2();
        if (ordered2 != null) {
            this.alongRequestWord(who, ordered2);
        }
        boolean eyeMy = this.phase == Phase.REST && this.lookOnPrep == null || this.phase == Phase.PAUSE || this.phase == Phase.GLANCE || this.phase == Phase.WANDER || this.phase == Phase.TURN || this.phase == Phase.LOOK_GO;
        this.track.tick(who, this.player, eyeMy && this.phase != Phase.TURN && this.mayDistract(who), eyeMy);
        if (this.track.sits()) {
            if (this.walking(who)) {
                who.stop();
            }
            this.idle.halt();
            this.rest(who);
        }
        Watched gaze = who.watched();
        boolean look3 = gaze.look3();
        if (gaze.began()) {
            this.noticedBehind = this.between(who, 40, 60);
        }
        if (this.phase != Phase.EYE && look3 && this.player != null && gaze.piggyBank() >= this.noticedBehind && who.age >= this.notAnswerTo && this.mayDistract(who)) {
            this.inAnswer(who);
        }
        this.ears(who);
        this.thereToSame(who, look3);
        this.trifles2(who);
        switch (this.phase.ordinal()) {
            case 0: {
                Identifier sky;
                boolean gazeOccupied;
                if (!this.track.crouch()) {
                    this.idle.tick(who, true);
                }
                if (!(gazeOccupied = who.aboutRain().holdGaze())) {
                    this.glances(who);
                }
                if (this.lookOnPrep == null && !gazeOccupied && !this.track.occupied()) {
                    this.inspects.tick(who);
                }
                boolean water = who.water().occupied(who);
                Identifier identifier = sky = this.idle.stepping() || water || who.enemy().alert() ? null : this.timeToOnPrepSky(who);
                if (!this.idle.stepping() && !water && !gazeOccupied && this.timeToThinks(who)) {
                    this.thinks2(who);
                    break;
                }
                if (sky != null) {
                    this.onPrepSky(who, sky);
                    break;
                }
                if (--this.left > 0 || this.idle.stepping()) break;
                if (water) {
                    this.left = 20;
                    break;
                }
                this.afterRest(who);
                break;
            }
            case 1: {
                if (this.becameThreat(who)) {
                    return;
                }
                if (this.caughtUp(who)) {
                    return;
                }
                Walk walk = this.walk(who, 600);
                if (walk == Walk.ARRIVED) {
                    this.lookAt(who);
                    break;
                }
                if (walk != Walk.FAILED) break;
                this.pause(who, "не подошёл к " + this.sight.what());
                this.sight = null;
                who.eyes().release2();
                break;
            }
            case 2: {
                this.inspecting(who);
                break;
            }
            case 3: {
                this.glancing(who);
                break;
            }
            case 4: 
            case 5: {
                this.lookOnPrepSky(who);
                break;
            }
            case 6: {
                this.thinks(who);
                break;
            }
            case 7: {
                this.turns(who);
                break;
            }
            case 8: {
                this.lookInReply(who);
                break;
            }
            case 9: {
                if (!who.water().occupied(who) && !who.aboutRain().holdGaze() && this.timeToThinks(who)) {
                    this.thinks2(who);
                    break;
                }
                this.arrive(who, this.walk(who, 900));
                break;
            }
            case 10: {
                this.idle.tick(who, false);
                if (!who.aboutRain().holdGaze() && !this.track.occupied()) {
                    this.inspects.tick(who);
                }
                if (!who.water().occupied(who) && !who.aboutRain().holdGaze() && this.timeToThinks(who)) {
                    this.thinks2(who);
                    break;
                }
                if (--this.left > 0) break;
                this.roam(who);
            }
        }
        if (this.phase != Phase.REST && this.phase != Phase.PAUSE) {
            this.idle.halt();
            this.inspects.reset(who);
        }
    }

    @Override
    public void end(BoryaEntity who) {
        who.diary().summary();
        if (this.walking(who)) {
            who.stop();
        }
        who.hurry(false);
        who.withoutShovel(false);
        if (!this.company) {
            McFriend.LOGGER.info("Боря: игрока нет ближе {} блоков — стою, жду", String.format("%.0f", 64.0));
        }
        this.idle.halt();
        this.inspects.reset(who);
        this.track.ended();
        who.eyes().release2();
        who.crouch(false);
        if (this.phase == Phase.LOOK_AT && this.surprise) {
            who.eyes().extinguish(this.gaze);
        }
        if (this.phase == Phase.SKY || this.phase == Phase.MOON || this.phase == Phase.EYE) {
            who.eyes().extinguish(this.gaze);
        }
        this.trip = -1;
        this.target = null;
        this.sight = null;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return !this.company;
    }

    @Override
    public String doing() {
        String occupied = this.occupied();
        return this.waitNights ? "ждёт ночи у кровати · " + occupied : occupied;
    }

    private String occupied() {
        if (this.track.occupied()) {
            return this.track.crouch() ? "смотрит, как ты строишь" : "следит за тобой";
        }
        String what = this.inspects.what();
        if (this.phase == Phase.REST && this.idle.stepping()) {
            return what.isEmpty() ? "переступает" : "переступает · " + what;
        }
        if (!(this.phase != Phase.REST && this.phase != Phase.PAUSE || what.isEmpty())) {
            return this.phase.label + " · " + what;
        }
        return this.phase.label;
    }

    private void rest(BoryaEntity who) {
        Settings settings = Settings.get();
        this.phase = Phase.REST;
        this.left = this.between(who, settings.idleStandMinTicks(), settings.idleStandMaxTicks());
        this.lookOnPrep = null;
        this.look = 0;
        this.toGaze = this.between(who, 20, 40);
        this.idle.reset(who, this.columns(who));
    }

    private void afterRest(BoryaEntity who) {
        Visit silent;
        Visit beast;
        this.notLook(who);
        Vec3d anchor = this.anchor(who);
        Visit visit = beast = anchor == null ? null : this.beastNearby(who, anchor);
        if (beast != null) {
            this.nextInspect = who.age + 600;
            this.inspect(who, beast);
            return;
        }
        if (anchor != null && who.getEntityWorld().random.nextFloat() < 0.5f && (silent = this.beastAlongEye(who, anchor)) != null) {
            this.inspect(who, silent);
            return;
        }
        if (who.age >= this.nextInspect && who.getEntityWorld().random.nextFloat() < 0.35f) {
            Visit visit2;
            this.nextInspect = who.age + 600;
            Visit visit3 = visit2 = anchor == null ? null : this.visit(who, anchor);
            if (visit2 != null) {
                this.inspect(who, visit2);
                return;
            }
        }
        this.afterLook(who);
    }

    private void inspect(BoryaEntity who, Visit visit) {
        this.notLook(who);
        this.sight = visit.thing();
        this.ordered = false;
        this.seen.put(this.sight.key(), who.age + 6000);
        if (visit.spot() == null) {
            this.lookAt(who);
            return;
        }
        McFriend.LOGGER.info("Боря: пойду посмотрю — {} в {}", this.sight.what(), this.sight.where().toShortString());
        if (this.sight.animal() != null) {
            who.eyes().look2(this.sight.animal());
            this.beastWas = this.sight.animal().getPos();
            this.caughtUp2 = 0;
        }
        this.go(who, visit.spot(), Phase.LOOK_GO);
    }

    private void lookAt(BoryaEntity who) {
        if (this.sight != null && this.sight.animal() != null && !this.visible(who, this.sight.animal())) {
            this.throwName2(who, this.sight.what() + " — отсюда не видно");
            return;
        }
        this.phase = Phase.LOOK_AT;
        this.left = this.between(who, 30, 50);
        this.sight2 = 0;
        this.waitSight = 0;
        this.willSay = false;
        this.surprise = false;
        this.piece3 = -1;
        this.wantedSay = this.sayMay(who);
        if (this.sight.animal() != null) {
            who.eyes().look2(this.sight.animal());
            who.crouch(true);
        }
    }

    private void inspecting(BoryaEntity who) {
        if (this.becameThreat(who)) {
            return;
        }
        if (this.sight == null || !this.sight.still((Entity)who, 24.0)) {
            this.sight = null;
            who.eyes().release2();
            who.crouch(false);
            this.afterLook(who);
            return;
        }
        if (this.wantedSay && !this.willSay) {
            this.waitOutAndSay(who);
            return;
        }
        if (who.bubble().say()) {
            this.faceSkinAlongPiece(who);
            this.listen(who);
            return;
        }
        if (--this.left <= 0) {
            this.sight = null;
            who.eyes().release2();
            who.crouch(false);
            this.afterLook(who);
        }
    }

    private void glances(BoryaEntity who) {
        if (this.lookOnPrep != null) {
            boolean lost;
            boolean bl = lost = !this.lookOnPrep.isAlive() || (double)this.lookOnPrep.distanceTo((Entity)who) > 15.0 || Threat.threat(this.lookOnPrep);
            if (--this.look <= 0 || lost) {
                this.notLook(who);
            }
            return;
        }
        if (--this.toGaze > 0) {
            return;
        }
        this.toGaze = this.between(who, 40, 80);
        Entity beast = this.nearestBeast(who);
        if (beast == null) {
            return;
        }
        this.lookOnPrep = beast;
        this.look = this.between(who, 30, 60);
        who.eyes().look2(beast);
    }

    private void notLook(BoryaEntity who) {
        if (this.lookOnPrep != null) {
            who.eyes().release2();
        }
        this.lookOnPrep = null;
        this.look = 0;
    }

    private Entity nearestBeast(BoryaEntity who) {
        ArrayList<Entity> saw22 = new ArrayList<Entity>();
        for (Entity nearby : who.getEntityWorld().getOtherEntities((Entity)who, who.getBoundingBox().expand(10.0), Sights::alive)) {
            if (!this.visible(who, nearby)) continue;
            saw22.add(nearby);
        }
        return saw22.isEmpty() ? null : (Entity)saw22.get(who.getEntityWorld().random.nextInt(saw22.size()));
    }

    private Visit beastAlongEye(BoryaEntity who, Vec3d anchor) {
        this.seen.values().removeIf(until -> until <= who.age);
        ArrayList<Sights.Thing> beast = new ArrayList<Sights.Thing>();
        for (Sights.Thing thing2 : this.things(who)) {
            if (thing2.animal() == null || this.seen.containsKey(thing2.key()) || Underground.firstLeftBehind(who, thing2.animal()) || !(thing2.where().getSquaredDistance(anchor.x, anchor.y, anchor.z, false) <= this.room() * this.room())) continue;
            beast.add(thing2);
        }
        while (!beast.isEmpty()) {
            Sights.Thing thing2 = (Sights.Thing)beast.remove(who.getEntityWorld().random.nextInt(beast.size()));
            if (this.fromHere(who, thing2)) {
                return new Visit(thing2, null);
            }
            BlockPos where = this.whereGettingUp(who, thing2.where(), thing2.animal());
            if (where == null) continue;
            return new Visit(thing2, where);
        }
        return null;
    }

    private boolean caughtUp(BoryaEntity who) {
        if (this.sight == null || this.sight.animal() == null || this.beastWas == null) {
            return false;
        }
        if (++this.caughtUp2 % 10 != 0) {
            return false;
        }
        Entity beast = this.sight.animal();
        if (this.caughtUp2 > 600) {
            this.throwName2(who, "догонял " + this.sight.what() + " и не догнал");
            return true;
        }
        if (this.fromHere(who, this.sight)) {
            who.stop();
            this.trip = -1;
            this.lookAt(who);
            return true;
        }
        if (beast.getPos().distanceTo(this.beastWas) <= 2.5) {
            return false;
        }
        BlockPos where = this.whereGettingUp(who, beast.getBlockPos(), beast);
        if (where == null) {
            this.throwName2(who, this.sight.what() + " ушла туда, где не встать рядом");
            return true;
        }
        McFriend.LOGGER.info("Боря: {} ушла — перестраиваю дорогу к {}", this.sight.what(), where.toShortString());
        this.beastWas = beast.getPos();
        int howMany = this.caughtUp2;
        this.go(who, where, Phase.LOOK_GO);
        this.caughtUp2 = howMany;
        return true;
    }

    private boolean fromHere(BoryaEntity who, Sights.Thing thing2) {
        double far = thing2.point().distanceTo(new Vec3d(who.getX(), who.getEyeY(), who.getZ()));
        Entity beast = thing2.animal();
        if (far <= 3.5) {
            return beast == null || this.visible(who, beast);
        }
        return beast != null && far <= 6.0 && this.throughGlass(who, beast);
    }

    private BlockPos whereGettingUp(BoryaEntity who, BlockPos where, Entity beast) {
        BlockPos close;
        World world;
        Predicate<BlockPos> saw22;
        Predicate<BlockPos> predicate = saw22 = beast == null ? cell -> true : cell -> this.visibleFrom(who, (BlockPos)cell, beast);
        if (who.weather().inDryByRain() && (world = who.getEntityWorld()) instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            Predicate<BlockPos> fromWhere = saw22;
            saw22 = cell -> Shelter.dry(world3, cell) && fromWhere.test((BlockPos)cell);
        }
        if ((close = Spots.near((BlockView)who.getEntityWorld(), this.columns(who), where, 1, 2, 2, 1, who.getBlockPos(), who.getHeight(), saw22)) != null || beast == null) {
            return close;
        }
        return Spots.near((BlockView)who.getEntityWorld(), this.columns(who), where, 3, 4, 2, 3, who.getBlockPos(), who.getHeight(), saw22);
    }

    private boolean becameThreat(BoryaEntity who) {
        if (this.sight == null || this.sight.animal() == null || !Threat.threat(this.sight.animal())) {
            return false;
        }
        who.bubble().breakOff(this.masterN);
        if (this.phase == Phase.LOOK_AT && this.surprise) {
            who.eyes().extinguish(this.gaze);
        }
        who.crouch(false);
        String who2 = this.called(this.sight.animal());
        who.diary().write(who.getEntityWorld().getTime(), "бросил разговор", "", "", 1, this.name(), who2 + " злится на нас", who2);
        this.throwName2(who, this.sight.what() + " злится на нас — разговор кончен");
        return true;
    }

    private void throwName2(BoryaEntity who, String whySo) {
        if (this.walking(who)) {
            who.stop();
        }
        this.trip = -1;
        this.pause(who, whySo);
        this.sight = null;
        this.beastWas = null;
        who.eyes().release2();
    }

    private void waitOutAndSay(BoryaEntity who) {
        if (who.eyes().onPrepGoals()) {
            if (!this.surprise) {
                this.line = Lines.aboutIt(this.sight.animal(), who.met(), who.getEntityWorld().random);
                this.gaze = this.line.gazeBegan();
                float hold = 0.5f + this.line.runThrough(0);
                who.eyes().antic(this.gaze, hold);
                this.surprise = true;
            }
            if (++this.sight2 >= 10) {
                this.sayAboutIt(who, this.sight.animal(), this.line);
                this.willSay = true;
            }
            return;
        }
        this.sight2 = 0;
        if (++this.waitSight > 100) {
            this.wantedSay = false;
        }
    }

    private boolean sayMay(BoryaEntity who) {
        Entity beast = this.sight.animal();
        return beast != null && this.listen2(who) && Lines.know(beast) && who.said().may(Lines.name(beast), who.getEntityWorld().getTime());
    }

    private void sayAboutIt(BoryaEntity who, Entity beast, Lines.Phrase line) {
        if (line == null || line.empty()) {
            return;
        }
        boolean firstTime = who.met().met2(Lines.name(beast)) == 0;
        who.said().willSay(Lines.name(beast), who.getEntityWorld().getTime());
        who.met().met(Lines.name(beast));
        who.bubble().say2(line, this.masterN);
        this.beganPhrase(who, line);
        this.inJournal(who, beast, line, firstTime);
        this.piece3 = 0;
        this.listen(who);
        McFriend.LOGGER.info("Боря: заметил {} — «{}»", Lines.name(beast), line.text());
    }

    private void trifles2(BoryaEntity who) {
        String what;
        if (who.bubble().say()) {
            return;
        }
        String aboutIt = "";
        switch (this.phase.ordinal()) {
            case 0: 
            case 10: {
                if (this.lookOnPrep != null) {
                    what = "поглядывал на зверей";
                    aboutIt = this.called(this.lookOnPrep);
                    break;
                }
                what = "осматривался";
                String whereTo = this.inspects.what();
                if (whereTo.startsWith("через плечо ")) {
                    whereTo = whereTo.substring("через плечо ".length());
                }
                aboutIt = whereTo.startsWith("на ") ? whereTo : "";
                break;
            }
            case 9: {
                what = "гулял";
                break;
            }
            case 7: {
                if (this.whyGo == Phase.LOOK_GO && this.sight != null) {
                    what = this.sight.animal() != null ? "подошёл к зверю" : "подошёл к вещи";
                    aboutIt = this.whatThis();
                    break;
                }
                what = "гулял";
                break;
            }
            case 1: {
                what = this.sight != null && this.sight.animal() != null ? "подошёл к зверю" : "подошёл к вещи";
                aboutIt = this.whatThis();
                break;
            }
            case 2: {
                what = this.sight != null && this.sight.animal() != null ? "разглядывал зверя" : "разглядывал вещь";
                aboutIt = this.whatThis();
                break;
            }
            case 3: {
                what = "поглядывал на тебя";
                break;
            }
            case 8: {
                what = "смотрел на тебя";
                break;
            }
            case 4: {
                what = "смотрел на солнце";
                break;
            }
            case 5: {
                what = "смотрел на луну";
                break;
            }
            default: {
                what = null;
            }
        }
        if (what != null) {
            who.diary().trifles2(who.getEntityWorld().getTime(), what, aboutIt, this.name());
        }
    }

    private String whatThis() {
        if (this.sight == null) {
            return "";
        }
        return this.sight.animal() != null ? this.called(this.sight.animal()) : this.sight.what().toLowerCase(Locale.ROOT);
    }

    private String called(Entity beast) {
        return (Lines.know(beast) ? Lines.called(Lines.name(beast)) : beast.getType().getName().getString()).toLowerCase(Locale.ROOT);
    }

    private void inJournal(BoryaEntity who, Entity beast, Lines.Phrase line, boolean firstTime) {
        boolean manual = Lines.manual(beast);
        String who2 = this.called(beast) + (manual ? " игрока" : "");
        String whySo = this.ordered ? "велели посмотреть из окна" : (firstTime ? "первая встреча: " : "рядом ") + who2;
        String what = line.youDat() ? "сказал игроку" : (manual ? "сказал зверю игрока" : "сказал зверю");
        who.diary().write(who.getEntityWorld().getTime(), what, "«" + line.text() + "»", "", 1, this.name(), whySo, (String)(line.youDat() ? "" : who2));
    }

    private void listen(BoryaEntity who) {
        Entity entity;
        if (this.sight != null && (entity = this.sight.animal()) instanceof Hears) {
            Hears beast = (Hears)entity;
            beast.mcfriendListen(who, who.getEntityWorld().getTime() + 2L);
        }
    }

    private void faceSkinAlongPiece(BoryaEntity who) {
        int must;
        int now2;
        int n = now2 = who.bubble().whose() == this.masterN ? who.bubble().piece3() : -1;
        if (this.line == null || now2 < 0 || now2 == this.piece3) {
            return;
        }
        this.piece3 = now2;
        if (now2 < this.line.piece2().size() && this.line.piece2().get(now2).blink2()) {
            who.eyes().blinkNow();
        }
        if ((must = this.line.gazePiece(now2)) == this.gaze) {
            return;
        }
        this.gaze = must;
        who.eyes().antic(must, this.line.runThrough(now2));
    }

    private void afterLook(BoryaEntity who) {
        if (who.age >= this.nextGlance && this.player != null && this.visible(who, (Entity)this.player)) {
            this.nextGlance = who.age + 400;
            this.phase = Phase.GLANCE;
            this.left = this.between(who, 40, 60);
            return;
        }
        this.decide(who);
    }

    private void glancing(BoryaEntity who) {
        if (this.player == null || this.player.removed) {
            this.decide(who);
            return;
        }
        if (--this.left <= 0) {
            this.decide(who);
        }
    }

    private boolean mayDistract(BoryaEntity who) {
        if (who.bubble().say()) {
            return false;
        }
        if (who.water().occupied(who)) {
            return false;
        }
        if (who.aboutRain().holdGaze()) {
            return false;
        }
        return switch (this.phase.ordinal()) {
            case 0 -> {
                if (this.lookOnPrep == null) {
                    yield true;
                }
                yield false;
            }
            case 3, 9, 10 -> true;
            case 7 -> {
                if (this.whyGo == Phase.WANDER) {
                    yield true;
                }
                yield false;
            }
            default -> false;
        };
    }

    private void ears(BoryaEntity who) {
        long now2 = who.getEntityWorld().getTime();
        Ears.Sound sound = who.ears().take2(now2, z2 -> NothingToDo.wasHeard(who, z2));
        if (sound == null || who.age < this.notLookedAroundTo || who.eyes().lookedAround() || this.phase == Phase.EYE || !this.mayDistract(who)) {
            return;
        }
        who.eyes().lookedAround2(sound.where(), 30);
        this.notLookedAroundTo = who.age + 160;
        McFriend.LOGGER.info("Боря: послышалось — {}, оглянулся", Ears.word(sound.what()));
    }

    private static boolean wasHeard(BoryaEntity who, Ears.Sound z2) {
        if (z2.who2() == who || z2.where().distanceTo(new Vec3d(who.getX(), who.getEyeY(), who.getZ())) > 12.0) {
            return false;
        }
        return z2.thisName((RegistryEntry.Reference<GameEvent>)GameEvent.BLOCK_DESTROY) || z2.thisName((RegistryEntry.Reference<GameEvent>)GameEvent.BLOCK_PLACE) || z2.thisName((RegistryEntry.Reference<GameEvent>)GameEvent.CONTAINER_OPEN) || z2.thisName((RegistryEntry.Reference<GameEvent>)GameEvent.BLOCK_OPEN) || z2.thisName((RegistryEntry.Reference<GameEvent>)GameEvent.EAT);
    }

    private void thereToSame(BoryaEntity who, boolean onPrepMe) {
        Vec3d whereTo;
        if (who.age % 5 != 0) {
            return;
        }
        Vec3d vec3d = whereTo = onPrepMe || this.player == null ? null : this.whereToLook(who);
        if (whereTo == null) {
            this.youLook = null;
            this.youLookTick = 0;
            return;
        }
        if (this.youLook == null || this.youLook.distanceTo(whereTo) > 1.5) {
            this.youLook = whereTo;
            this.youLookTick = 0;
            return;
        }
        this.youLookTick += 5;
        if (this.youLookTick < 40 || who.age < this.notThereToSameTo || who.eyes().lookedAround() || this.phase == Phase.EYE || !this.mayDistract(who)) {
            return;
        }
        who.eyes().lookedAround2(this.youLook, 40);
        this.notThereToSameTo = who.age + 400;
        this.youLookTick = 0;
        McFriend.LOGGER.info("Боря: ты куда-то смотришь — глянул туда же");
    }

    private Vec3d whereToLook(BoryaEntity who) {
        Vec3d eye2 = new Vec3d(this.player.getX(), this.player.getEyeY(), this.player.getZ());
        Vec3d thereTo = this.player.getRotationVec(1.0f).multiply(24.0);
        HitResult block = this.player.raycast(24.0, 1.0f, false);
        double toBlock = block.getType() == HitResult.Type.MISS ? 576.0 : block.getPos().squaredDistanceTo(eye2);
        EntityHitResult who2 = ProjectileUtil.raycast((Entity)this.player, (Vec3d)eye2, (Vec3d)eye2.add(thereTo), (Box)this.player.getBoundingBox().stretch(thereTo).expand(1.0), e -> e != who && e != this.player && (e.isAlive() && !e.isSpectator()), (double)toBlock);
        if (who2 != null) {
            return who2.getEntity().getBoundingBox().getCenter();
        }
        return block.getType() == HitResult.Type.MISS ? null : block.getPos();
    }

    private void inAnswer(BoryaEntity who) {
        this.notLook(who);
        if (this.walking(who)) {
            who.stop();
        }
        this.trip = -1;
        who.hurry(false);
        who.crouch(false);
        this.phase = Phase.EYE;
        this.ledAway = 0;
        this.inAnswerTick = 0;
        this.willSay = false;
        this.piece3 = -1;
        this.line = null;
        this.gaze = 0;
        who.eyes().look2((Entity)this.player);
        McFriend.LOGGER.info("Боря: на меня смотрят — смотрю в ответ");
    }

    private void lookInReply(BoryaEntity who) {
        ++this.inAnswerTick;
        if (who.bubble().say()) {
            this.faceSkinAlongPiece(who);
            return;
        }
        if (who.watched().look3()) {
            this.ledAway = 0;
            if (this.inAnswerTick >= 200) {
                this.fromLeadEye(who, 400);
                return;
            }
            if (!this.willSay && who.watched().piggyBank() >= 120 && this.inAnswerTick >= 20) {
                this.willSay = true;
                this.sayOnPrepGaze(who);
            }
            return;
        }
        if (++this.ledAway >= 20) {
            this.fromLeadEye(who, 40);
        }
    }

    private void fromLeadEye(BoryaEntity who, int notAnswer) {
        who.eyes().release2();
        if (this.gaze != 0) {
            who.eyes().extinguish(this.gaze);
        }
        this.notAnswerTo = who.age + notAnswer;
        this.rest(who);
    }

    private void sayOnPrepGaze(BoryaEntity who) {
        long now2 = who.getEntityWorld().getTime();
        if (!Lines.know(Lines.STARED) || !who.said().may(Lines.STARED, now2)) {
            return;
        }
        Lines.Phrase phrase = Lines.aboutIt(Lines.STARED, (Entity)who, who.met(), who.getEntityWorld().random);
        if (phrase.empty()) {
            return;
        }
        this.line = phrase;
        this.gaze = phrase.gazeBegan();
        who.said().willSay(Lines.STARED, now2);
        who.met().met(Lines.STARED);
        who.eyes().antic(this.gaze, phrase.runThrough(0));
        who.bubble().sayStareQuestion(phrase, this.masterN);
        who.fish().willSay(who, phrase);
        who.diary().write(now2, "сказал игроку", "«" + phrase.text() + "»", "", 1, this.name(), "игрок смотрел на меня долго не отрываясь");
        this.beganPhrase(who, phrase);
        this.piece3 = 0;
        McFriend.LOGGER.info("Боря: на меня уставились — «{}»", phrase.text());
    }

    private void beganPhrase(BoryaEntity who, Lines.Phrase phrase) {
        if (phrase.notBlink()) {
            who.eyes().notBlink(Math.round(phrase.lasts() * 20.0f) + 10);
        }
        if (!phrase.piece2().isEmpty() && phrase.piece2().get(0).blink2()) {
            who.eyes().blinkNow();
        }
    }

    private boolean timeToThinks(BoryaEntity who) {
        if (this.player == null || this.player.isSpectator() || !Lines.know(Lines.THOUGHT) || who.isSleeping() || who.angry() || who.enemy().alert() || who.bubble().say()) {
            return false;
        }
        return who.age >= this.thoughtNotEarly && who.bubble().silent() >= 3600L && (double)who.distanceTo((Entity)this.player) <= 16.0 && Sights.sawYouDat((Entity)who, (Entity)this.player);
    }

    private void thinks2(BoryaEntity who) {
        Vec3d inFar;
        this.thoughtNotEarly = who.age + 3600;
        Lines.Phrase phrase = Lines.aboutIt(Lines.THOUGHT, (Entity)who, who.met(), who.getEntityWorld().random);
        if (phrase == null || phrase.empty()) {
            return;
        }
        this.notLook(who);
        if (this.walking(who)) {
            who.stop();
        }
        who.crouch(false);
        this.phase = Phase.THINK;
        this.sight = null;
        Vec3d towardYouDat = this.player.getPos().subtract(who.getPos()).multiply(1.0, 0.0, 1.0);
        if (towardYouDat.lengthSquared() < 0.25) {
            float yav = who.bodyYaw * ((float)Math.PI / 180);
            inFar = new Vec3d(-Math.sin(yav), 0.0, Math.cos(yav));
        } else {
            double corner2 = Math.toRadians(100.0 + who.getEntityWorld().random.nextDouble() * 40.0) * (who.getEntityWorld().random.nextBoolean() ? 1.0 : -1.0);
            inFar = towardYouDat.normalize().rotateY((float)corner2);
        }
        who.eyes().look2(new Vec3d(who.getX(), who.getEyeY(), who.getZ()).add(inFar.multiply(24.0)), false);
        who.bubble().sayWithFaceSkin(phrase, this.masterN, Lines.THOUGHT.getPath());
        this.beganPhrase(who, phrase);
        who.said().willSay(Lines.THOUGHT, who.getEntityWorld().getTime());
        who.met().met(Lines.THOUGHT);
        this.left = Math.round(phrase.lasts() * 20.0f) + 60;
        McFriend.LOGGER.info("Боря: мысль вслух — «{}»", phrase.text());
    }

    private void thinks(BoryaEntity who) {
        if (who.bubble().my(this.masterN) && --this.left > 0) {
            return;
        }
        who.eyes().release2();
        this.afterLook(who);
    }

    private Identifier timeToOnPrepSky(BoryaEntity who) {
        if (this.nextSky == 0) {
            this.nextSky = who.age + this.between(who, 1200, 6000);
        }
        if (who.age < this.nextSky) {
            return null;
        }
        Identifier what = NothingToDo.sawSky(who);
        if (what == null) {
            this.nextSky = who.age + 100;
        }
        return what;
    }

    private void onPrepSky(BoryaEntity who, Identifier what) {
        this.notLook(who);
        if (this.walking(who)) {
            who.stop();
        }
        who.crouch(false);
        boolean MOON = Lines.MOON.equals(what);
        this.phase = MOON ? Phase.MOON : Phase.SKY;
        this.sky = what;
        this.sight = null;
        this.left = this.between(who, 60, 100);
        this.nextSky = who.age + this.between(who, 1200, 6000);
        this.sight2 = 0;
        this.willSay = false;
        this.piece3 = -1;
        long now2 = who.getEntityWorld().getTime();
        this.line = this.listen2(who) && Lines.know(what) && who.said().may(what, now2) ? Lines.aboutIt(what, (Entity)who, who.met(), who.getEntityWorld().random) : null;
        this.wantedSay = this.line != null && !this.line.empty();
        Vec3d thereTo = MOON ? NothingToDo.towardMoon(who.getEntityWorld()) : NothingToDo.towardSun(who.getEntityWorld());
        who.eyes().look2(new Vec3d(who.getX(), who.getEyeY(), who.getZ()).add(thereTo.multiply(100.0)), false);
        float hold = (float)this.left / 20.0f;
        if (this.wantedSay) {
            hold = Math.max(hold, 0.5f + this.line.lasts());
        }
        this.gaze = Lines.gaze(what);
        if (this.wantedSay) {
            who.eyes().antic(this.gaze, hold);
        } else {
            who.eyes().past(this.gaze, hold);
        }
        McFriend.LOGGER.info("Боря: смотрит на {}{}", (MOON ? "луну" : "солнце"), (this.wantedSay ? " и скажет" : ""));
    }

    private void lookOnPrepSky(BoryaEntity who) {
        --this.left;
        if (this.wantedSay && !this.willSay) {
            if (++this.sight2 >= 10 && who.eyes().guards() == null && !who.eyes().lookedAround()) {
                this.sayAboutItSky(who);
            } else if (this.sight2 >= 10 && this.left <= 0) {
                this.wantedSay = false;
            }
            return;
        }
        if (who.bubble().say()) {
            this.faceSkinAlongPiece(who);
            return;
        }
        if (this.left <= 0) {
            who.eyes().release2();
            who.eyes().extinguish(this.gaze);
            this.afterLook(who);
        }
    }

    private void sayAboutItSky(BoryaEntity who) {
        who.said().willSay(this.sky, who.getEntityWorld().getTime());
        who.met().met(this.sky);
        who.bubble().say2(this.line, this.masterN);
        this.beganPhrase(who, this.line);
        who.diary().write(who.getEntityWorld().getTime(), "сказал про небо", "«" + this.line.text() + "»", "", 1, this.name(), Lines.MOON.equals(this.sky) ? "посмотрел на луну" : "посмотрел на солнце");
        this.willSay = true;
        this.piece3 = 0;
        McFriend.LOGGER.info("Боря: про {} — «{}»", this.sky.getPath(), this.line.text());
    }

    static Vec3d towardSun(World world3) {
        double corner2 = world3.getSkyAngleRadians(1.0f);
        return new Vec3d(-Math.sin(corner2), Math.cos(corner2), 0.0);
    }

    static Vec3d towardMoon(World world3) {
        return NothingToDo.towardSun(world3).multiply(-1.0);
    }

    private static boolean skyOpens(World world3) {
        return world3.getDimension().hasSkyLight() && !world3.getDimension().hasCeiling() && !world3.isRaining();
    }

    static boolean sunSaw(BoryaEntity who) {
        World world3 = who.getEntityWorld();
        if (!NothingToDo.skyOpens(world3)) {
            return false;
        }
        Vec3d thereTo = NothingToDo.towardSun(world3);
        return thereTo.y >= 0.1 && Sights.skySaw((Entity)who, thereTo);
    }

    static boolean moonSaw(BoryaEntity who) {
        World world3 = who.getEntityWorld();
        if (!NothingToDo.skyOpens(world3) || world3.getMoonPhase() == 4) {
            return false;
        }
        Vec3d thereTo = NothingToDo.towardMoon(world3);
        return thereTo.y >= 0.1 && Sights.skySaw((Entity)who, thereTo);
    }

    static Identifier sawSky(BoryaEntity who) {
        if (NothingToDo.sunSaw(who)) {
            return Lines.SUN;
        }
        return NothingToDo.moonSaw(who) ? Lines.MOON : null;
    }

    private void decide(BoryaEntity who) {
        if (who.getEntityWorld().random.nextDouble() < Settings.get().idleStandAgainChance()) {
            this.rest(who);
            return;
        }
        this.roam(who);
    }

    private void roam(BoryaEntity who) {
        Vec3d anchor = this.anchor(who);
        if (anchor == null || this.track.occupied()) {
            this.rest(who);
            return;
        }
        this.towardLandmark = null;
        if (who.getEntityWorld().random.nextDouble() < landmarkChance(who) && this.towardLandmark2(who)) {
            return;
        }
        boolean small = Appearance.firstBottom(who.getEntityWorld()) || who.mine().self().trainingNights(who) || who.getEntityWorld().random.nextDouble() < Settings.get().idleShortWalkChance();
        BlockPos spot = this.wanderSpot(who, anchor, small ? 4.0 : 10.0, small ? 10.0 : 28.0);
        if (spot == null) {
            spot = this.wanderSpot(who, anchor, 4.0, 28.0);
        }
        if (spot != null && !who.mine().mayThereTo(who, spot)) {
            spot = null;
        }
        if (spot == null) {
            this.pause(who, "некуда пойти");
            return;
        }
        McFriend.LOGGER.info("Боря: брожу — к {} ({} бл)", spot.toShortString(), String.format("%.0f", Math.sqrt(spot.getSquaredDistance(who.getBlockPos()))));
        this.go(who, spot, Phase.WANDER);
    }

    private static double landmarkChance(BoryaEntity who) {
        return SeasonalWork.season(who, "SPRING") || SeasonalWork.season(who, "SUMMER") ? 0.65 : 0.4;
    }

    private static boolean landmarkAllowed(BoryaEntity who, Sights.Landmark landmark) {
        return landmark == Sights.Landmark.FLOWER || landmark == Sights.Landmark.LIGHT_N || landmark == Sights.Landmark.ORE
            || landmark == Sights.Landmark.WATER && SeasonalWork.season(who, "SUMMER");
    }

    private boolean towardLandmark2(BoryaEntity who) {
        ArrayList<Sights.Notable> nearby = new ArrayList<Sights.Notable>();
        Vec3d byHome = this.home2 ? this.anchor(who) : null;
        for (Sights.Notable p : Sights.landmark2(who.getEntityWorld(), (Entity)who, 12, 3, who.getEntityWorld().random)) {
            if (!landmarkAllowed(who, p.kind()) || !who.mine().mayThereTo(who, p.where()) || byHome != null && p.where().getSquaredDistance(byHome.x, byHome.y, byHome.z, false) > this.room() * this.room() || this.youUnderGround && this.player != null && p.where().getSquaredDistance(this.player.getBlockPos()) > 36.0) continue;
            double far = Math.hypot((double)p.where().getX() + 0.5 - who.getX(), (double)p.where().getZ() + 0.5 - who.getZ());
            Integer to = this.seen.get(p.where());
            if (far < 3.0 || far > 12.0 || to != null && who.age < to || !Sights.sawCell((Entity)who, p.where())) continue;
            nearby.add(p);
        }
        while (!nearby.isEmpty()) {
            Sights.Notable p = (Sights.Notable)nearby.remove(who.getEntityWorld().random.nextInt(nearby.size()));
            Sights.Landmark preferred = SeasonalWork.season(who, "SPRING") ? Sights.Landmark.FLOWER
                : SeasonalWork.season(who, "SUMMER") ? Sights.Landmark.WATER : null;
            if (preferred != null && p.kind() != preferred) {
                for (int i = 0; i < nearby.size(); i++) {
                    if (nearby.get(i).kind() == preferred) {
                        p = nearby.set(i, p);
                        break;
                    }
                }
            }
            BlockPos gettingUp = this.standsBy(who, p.where());
            if (gettingUp == null) continue;
            this.towardLandmark = p;
            this.seen.put(p.where(), who.age + 6000);
            McFriend.LOGGER.info("Боря: брожу — к приметному, {} у {}", p.kind().word, p.where().toShortString());
            this.go(who, gettingUp, Phase.WANDER);
            return true;
        }
        return false;
    }

    private BlockPos standsBy(BoryaEntity who, BlockPos where) {
        BlockPos best = null;
        double nearest = Double.MAX_VALUE;
        for (Direction sides : Direction.Type.HORIZONTAL) {
            double far;
            BlockPos cell = Spots.ground((BlockView)who.getEntityWorld(), where.getX() + sides.getOffsetX(), where.getZ() + sides.getOffsetZ(), where.getY(), 2, 2, who.getHeight());
            if (cell == null || !((far = cell.getSquaredDistance(who.getBlockPos())) < nearest)) continue;
            nearest = far;
            best = cell;
        }
        return best;
    }

    private void arrive(BoryaEntity who, Walk walk) {
        switch (walk.ordinal()) {
            case 1: {
                this.fails = 0;
                if (this.towardLandmark != null) {
                    who.eyes().lookedAround2(Vec3d.ofCenter((Vec3i)this.towardLandmark.where()), 40);
                    this.towardLandmark = null;
                }
                this.rest(who);
                break;
            }
            case 2: {
                this.pause(who, "не дошёл до " + this.target.toShortString());
                break;
            }
        }
    }

    private void pause(BoryaEntity who, String why) {
        ++this.fails;
        this.phase = Phase.PAUSE;
        this.left = Math.min(600, 40 << Math.min(this.fails - 1, 10));
        this.idle.reset(who, this.columns(who));
        McFriend.LOGGER.info("Боря: {} — передышка {} с", why, (this.left / 20));
    }

    private void alongRequestWord(BoryaEntity who, Identifier kind) {
        if (who.water().occupied(who)) {
            McFriend.LOGGER.info("Боря: просили посмотреть на {}, а он занят водой", kind.getPath());
            return;
        }
        if (Lines.SUN.equals(kind) || Lines.MOON.equals(kind)) {
            boolean saw22;
            boolean bl = saw22 = Lines.MOON.equals(kind) ? NothingToDo.moonSaw(who) : NothingToDo.sunSaw(who);
            if (who.bubble().say()) {
                McFriend.LOGGER.info("Боря: просили посмотреть на {}, а он договаривает", kind.getPath());
            } else if (saw22) {
                this.onPrepSky(who, kind);
            } else {
                McFriend.LOGGER.info("Боря: просили посмотреть на {}, а не видно", kind.getPath());
            }
            return;
        }
        Entity nearest2 = null;
        double nearest = 576.0;
        for (Entity nearby : who.getEntityWorld().getOtherEntities((Entity)who, who.getBoundingBox().expand(24.0))) {
            double far;
            if (!kind.equals(Lines.name(nearby)) || !((far = who.squaredDistanceTo(nearby)) < nearest)) continue;
            nearest = far;
            nearest2 = nearby;
        }
        if (nearest2 == null) {
            McFriend.LOGGER.info("Боря: просили посмотреть на «{}», а рядом таких нет", kind);
            return;
        }
        Sights.Thing thing2 = new Sights.Thing(nearest2.getType().getName().getString(), null, nearest2);
        if (this.fromHere(who, thing2)) {
            this.inspect(who, new Visit(thing2, null));
            this.ordered = true;
            return;
        }
        BlockPos where = this.whereGettingUp(who, thing2.where(), thing2.animal());
        if (where == null) {
            McFriend.LOGGER.info("Боря: к «{}» не подойти — встать негде", kind);
            return;
        }
        this.inspect(who, new Visit(thing2, where));
        this.ordered = true;
    }

    private void go(BoryaEntity who, BlockPos spot, Phase then) {
        BlockPos bed = who.waitNightsBy();
        if (bed != null && spot.getSquaredDistance((Vec3i)bed) > 256.0) {
            this.pause(who, "жду ночи — от кровати дальше 16 блоков не иду");
            return;
        }
        if (!(then != Phase.WANDER && then != Phase.LOOK_GO || this.walking(who))) {
            this.alongReturn(who, spot, then);
            return;
        }
        this.iWillGo(who, spot, then);
    }

    private void alongReturn(BoryaEntity who, BlockPos spot, Phase then) {
        this.phase = Phase.TURN;
        this.whereToGo = spot;
        this.whyGo = then;
        this.turnsTick = 0;
        this.lookedAround = -1;
        if (!this.goTowardBeast()) {
            who.eyes().look2(new Vec3d((double)spot.getX() + 0.5, who.getEyeY(), (double)spot.getZ() + 0.5), false);
        }
    }

    private boolean goTowardBeast() {
        return this.whyGo == Phase.LOOK_GO && this.sight != null && this.sight.animal() != null;
    }

    private void turns(BoryaEntity who) {
        if (this.goTowardBeast() && this.becameThreat(who)) {
            return;
        }
        ++this.turnsTick;
        if (this.lookedAround < 0) {
            boolean ALONG_RETURN;
            double dx = (double)this.whereToGo.getX() + 0.5 - who.getX();
            double dz = (double)this.whereToGo.getZ() + 0.5 - who.getZ();
            float thereTo = (float)Math.toDegrees(Math.atan2(dz, dx)) - 90.0f;
            boolean bl = ALONG_RETURN = Math.abs(MathHelper.wrapDegrees((float)(thereTo - who.bodyYaw))) <= 15.0f;
            if (!ALONG_RETURN && this.turnsTick < 40) {
                return;
            }
            this.lookedAround = 10;
            if (!this.goTowardBeast()) {
                who.eyes().look(new Vec3d((double)this.whereToGo.getX() + 0.5, (double)this.whereToGo.getY() + 0.1, (double)this.whereToGo.getZ() + 0.5));
            }
            return;
        }
        if (--this.lookedAround > 0) {
            return;
        }
        if (!this.goTowardBeast()) {
            who.eyes().release2();
        }
        this.iWillGo(who, this.whereToGo, this.whyGo);
    }

    private void iWillGo(BoryaEntity who, BlockPos spot, Phase then) {
        this.phase = then;
        this.target = spot;
        this.walked = 0;
        who.hurry(false);
        who.withoutShovel(then == Phase.LOOK_GO);
        this.walkTo(who, spot);
        this.trip = who.trip();
    }

    private boolean walking(BoryaEntity who) {
        return this.trip >= 0 && who.trip() == this.trip;
    }

    private Walk walk(BoryaEntity who, int limit) {
        if (this.walking(who)) {
            if (!who.hurrying() && who.isSprinting()) {
                McFriend.LOGGER.info("Боря: шагом до {} не дойти, а бегом незачем — бросаю", this.target.toShortString());
                return this.quit(who);
            }
            if (++this.walked <= limit) {
                return Walk.GOING;
            }
            McFriend.LOGGER.info("Боря: шёл {} с и не дошёл до {} — бросаю", (limit / 20), this.target.toShortString());
            return this.quit(who);
        }
        this.trip = -1;
        who.hurry(false);
        return this.reached(who, this.target) ? Walk.ARRIVED : Walk.FAILED;
    }

    private Walk quit(BoryaEntity who) {
        who.stop();
        who.hurry(false);
        this.trip = -1;
        return Walk.FAILED;
    }

    private boolean reached(BoryaEntity who, BlockPos spot) {
        double dz;
        double dx = who.getX() - ((double)spot.getX() + 0.5);
        return dx * dx + (dz = who.getZ() - ((double)spot.getZ() + 0.5)) * dz <= 6.25 && Math.abs(who.getY() - (double)spot.getY()) <= 2.0;
    }

    private void notice(BoryaEntity who) {
        if (who.age < this.nextCheck) {
            return;
        }
        this.nextCheck = who.age + 20;
        this.player = this.home2 ? null : this.player(who);
        boolean bl = this.company = this.home2 || this.player != null && !who.mine().cannotBehindByYou();
        if (!this.home2 && who.byHome()) {
            this.company = false;
        }
        this.youUnderGround = this.player != null && Cramped.underGround(who.getEntityWorld(), this.player.getBlockPos());
    }

    private int between(BoryaEntity who, int least, int most) {
        return least + who.getEntityWorld().random.nextInt(most - least + 1);
    }

    private BlockPos wanderSpot(BoryaEntity who, Vec3d anchor, double least, double most) {
        World around2;
        BlockPos bed = who.waitNightsBy();
        if (bed != null) {
            boolean dry = who.weather().inSheltered() || who.weather().inDryByRain();
            for (int attempt = 0; attempt < 6; ++attempt) {
                ServerWorld world3;
                World world;
                BlockPos spot = Spots.wander((BlockView)who.getEntityWorld(), this.columns(who), (Entity)who, Vec3d.ofBottomCenter((Vec3i)bed), 1.0, Math.min(most, 16.0), 16.0, 16, 6);
                if (spot == null || dry && (world = who.getEntityWorld()) instanceof ServerWorld && !Shelter.dry(world3 = (ServerWorld)world, spot)) continue;
                return spot;
            }
            return null;
        }
        if (who.weather().inSheltered()) {
            BlockPos place3 = who.sheltered2().hid2();
            Vec3d center = place3 == null ? who.getPos() : Vec3d.ofBottomCenter((Vec3i)place3);
            for (int attempt = 0; attempt < 6; ++attempt) {
                ServerWorld world3;
                World world;
                BlockPos spot = Spots.wander((BlockView)who.getEntityWorld(), this.columns(who), (Entity)who, center, 1.0, 4.0, 4.0, 16, 6);
                if (spot == null || !((world = who.getEntityWorld()) instanceof ServerWorld) || !Shelter.dry(world3 = (ServerWorld)world, spot)) continue;
                return spot;
            }
            return null;
        }
        if (who.weather().inDryByRain() && (around2 = who.getEntityWorld()) instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)around2;
            for (int attempt = 0; attempt < 6; ++attempt) {
                BlockPos spot = Spots.wander((BlockView)who.getEntityWorld(), this.columns(who), (Entity)who, anchor, least, most, this.room(), 16, 6);
                if (spot == null || !Shelter.dry(world3, spot)) continue;
                return spot;
            }
            return null;
        }
        return Spots.wander((BlockView)who.getEntityWorld(), this.columns(who), (Entity)who, anchor, least, most, this.room(), 16, 6);
    }

    private Visit beastNearby(BoryaEntity who, Vec3d anchor) {
        long now2 = who.getEntityWorld().getTime();
        Sights.Thing best2 = null;
        int importance = Integer.MIN_VALUE;
        double nearest = Double.MAX_VALUE;
        for (Sights.Thing thing2 : this.things(who)) {
            Entity beast = thing2.animal();
            if (beast == null || !Lines.know(beast) || Underground.firstLeftBehind(who, beast) || !who.said().may(Lines.name(beast), now2) || thing2.where().getSquaredDistance(anchor.x, anchor.y, anchor.z, false) > this.room() * this.room()) continue;
            int HIS = Lines.priority(beast);
            double far = who.squaredDistanceTo(beast);
            if (HIS <= importance && (HIS != importance || !(far < nearest))) continue;
            best2 = thing2;
            importance = HIS;
            nearest = far;
        }
        if (best2 == null) {
            return null;
        }
        if (this.fromHere(who, best2)) {
            return new Visit(best2, null);
        }
        BlockPos where = this.whereGettingUp(who, best2.where(), best2.animal());
        return where == null ? null : new Visit(best2, where);
    }

    private Visit visit(BoryaEntity who, Vec3d anchor) {
        this.seen.values().removeIf(until -> until <= who.age);
        List<Sights.Thing> found = this.things(who);
        found.removeIf(thing -> this.seen.containsKey(thing.key()) || thing.where().getSquaredDistance(anchor.x, anchor.y, anchor.z, false) > this.room() * this.room() || Underground.firstLeftBehind(who, thing.animal()));
        Spots.Columns columns = this.columns(who);
        for (int tries = 0; tries < 4 && !found.isEmpty(); ++tries) {
            Sights.Thing thing2 = found.remove(who.getEntityWorld().random.nextInt(found.size()));
            if (this.fromHere(who, thing2)) {
                return new Visit(thing2, null);
            }
            BlockPos spot = this.whereGettingUp(who, thing2.where(), thing2.animal());
            if (spot == null) continue;
            return new Visit(thing2, spot);
        }
        return null;
    }

    PlayerEntity player(BoryaEntity who) {
        return who.getEntityWorld().getClosestPlayer(who.getX(), who.getY(), who.getZ(), 64.0, entity -> EntityPredicates.EXCEPT_SPECTATOR.test(entity) && entity.isAlive());
    }

    boolean visible(BoryaEntity who, Entity what) {
        return Sights.saw22((Entity)who, what);
    }

    boolean throughGlass(BoryaEntity who, Entity what) {
        return Sights.saw22((Entity)who, what) && !who.canSee(what);
    }

    boolean visibleFrom(BoryaEntity who, BlockPos where, Entity what) {
        return Sights.sawFromThere((Entity)who, where, what);
    }

    Spots.Columns columns(BoryaEntity who) {
        return Spots.of(who.getEntityWorld());
    }

    List<Sights.Thing> things(BoryaEntity who) {
        return Sights.around(who.getEntityWorld(), (Entity)who, 12, 4);
    }

    void walkTo(BoryaEntity who, BlockPos spot) {
        who.WalkTo(spot);
    }

    static enum Phase {
        REST("осматривается"),
        LOOK_GO("идёт осмотреть"),
        LOOK_AT("осматривает"),
        GLANCE("смотрит на игрока"),
        SKY("смотрит на солнце"),
        MOON("смотрит на луну"),
        THINK("думает вслух"),
        TURN("поворачивается"),
        EYE("смотрит в ответ"),
        WANDER("бродит"),
        PAUSE("передышка");

        final String label;

        private Phase(String label) {
            this.label = label;
        }
    }

    private static enum Walk {
        GOING,
        ARRIVED,
        FAILED;

    }

    record Visit(Sights.Thing thing, BlockPos spot) {
    }
}

