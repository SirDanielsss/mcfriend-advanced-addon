package net.donila.friend.task;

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
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;

public class NothingToDo implements Task {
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
    static final float INSPECT_CHANCE = 0.35F;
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
    static final float ALONG_EYE = 0.5F;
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
    static final float ALONG_RETURN = 15.0F;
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
    private NothingToDo.Phase phase = NothingToDo.Phase.REST;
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
    private Vec3 beastWas;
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
    private Player player;
    private Sights.Thing sight;
    private boolean ordered;
    private int nextInspect;
    private int nextGlance;
    private int nextSky;
    private ResourceLocation sky;
    private BlockPos whereToGo;
    private NothingToDo.Phase whyGo;
    private int turnsTick;
    private int lookedAround;
    private int noticedBehind = 60;
    private int ledAway;
    private int inAnswerTick;
    private int notAnswerTo;
    private int notLookedAroundTo;
    private Vec3 youLook;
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
    private final Map<Object, Integer> seen = new HashMap<>();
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

    private Vec3 anchor(BoryaEntity who) {
        if (this.home2) {
            HomeMemory.Home home = who.home().home();
            return home == null ? null : new Vec3(home.x(), home.lower(), home.z());
        } else {
            return this.player == null ? null : this.player.position();
        }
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
        if (this.company) {
            ResourceLocation ordered2 = who.ordered2();
            if (ordered2 != null) {
                this.alongRequestWord(who, ordered2);
            }

            boolean eyeMy = this.phase == NothingToDo.Phase.REST && this.lookOnPrep == null
                || this.phase == NothingToDo.Phase.PAUSE
                || this.phase == NothingToDo.Phase.GLANCE
                || this.phase == NothingToDo.Phase.WANDER
                || this.phase == NothingToDo.Phase.TURN
                || this.phase == NothingToDo.Phase.LOOK_GO;
            this.track.tick(who, this.player, eyeMy && this.phase != NothingToDo.Phase.TURN && this.mayDistract(who), eyeMy);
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

            if (this.phase != NothingToDo.Phase.EYE
                && look3
                && this.player != null
                && gaze.piggyBank() >= this.noticedBehind
                && who.tickCount >= this.notAnswerTo
                && this.mayDistract(who)) {
                this.inAnswer(who);
            }

            this.ears(who);
            this.thereToSame(who, look3);
            this.trifles2(who);
            switch (this.phase) {
                case REST:
                    if (!this.track.crouch()) {
                        this.idle.tick(who, true);
                    }

                    boolean gazeOccupied = who.aboutRain().holdGaze();
                    if (!gazeOccupied) {
                        this.glances(who);
                    }

                    if (this.lookOnPrep == null && !gazeOccupied && !this.track.occupied()) {
                        this.inspects.tick(who);
                    }

                    boolean water = who.water().occupied(who);
                    ResourceLocation sky = !this.idle.stepping() && !water && !who.enemy().alert() ? this.timeToOnPrepSky(who) : null;
                    if (!this.idle.stepping() && !water && !gazeOccupied && this.timeToThinks(who)) {
                        this.thinks2(who);
                    } else if (sky != null) {
                        this.onPrepSky(who, sky);
                    } else if (--this.left <= 0 && !this.idle.stepping()) {
                        if (water) {
                            this.left = 20;
                        } else {
                            this.afterRest(who);
                        }
                    }
                    break;
                case LOOK_GO:
                    if (this.becameThreat(who)) {
                        return;
                    }

                    if (this.caughtUp(who)) {
                        return;
                    }

                    NothingToDo.Walk walk = this.walk(who, 600);
                    if (walk == NothingToDo.Walk.ARRIVED) {
                        this.lookAt(who);
                    } else if (walk == NothingToDo.Walk.FAILED) {
                        this.pause(who, "не подошёл к " + this.sight.what());
                        this.sight = null;
                        who.eyes().release2();
                    }
                    break;
                case LOOK_AT:
                    this.inspecting(who);
                    break;
                case GLANCE:
                    this.glancing(who);
                    break;
                case SKY:
                case MOON:
                    this.lookOnPrepSky(who);
                    break;
                case THINK:
                    this.thinks(who);
                    break;
                case TURN:
                    this.turns(who);
                    break;
                case EYE:
                    this.lookInReply(who);
                    break;
                case WANDER:
                    if (!who.water().occupied(who) && !who.aboutRain().holdGaze() && this.timeToThinks(who)) {
                        this.thinks2(who);
                    } else {
                        this.arrive(who, this.walk(who, 900));
                    }
                    break;
                case PAUSE:
                    this.idle.tick(who, false);
                    if (!who.aboutRain().holdGaze() && !this.track.occupied()) {
                        this.inspects.tick(who);
                    }

                    if (!who.water().occupied(who) && !who.aboutRain().holdGaze() && this.timeToThinks(who)) {
                        this.thinks2(who);
                    } else if (--this.left <= 0) {
                        this.roam(who);
                    }
            }

            if (this.phase != NothingToDo.Phase.REST && this.phase != NothingToDo.Phase.PAUSE) {
                this.idle.halt();
                this.inspects.reset(who);
            }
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
        if (this.phase == NothingToDo.Phase.LOOK_AT && this.surprise) {
            who.eyes().extinguish(this.gaze);
        }

        if (this.phase == NothingToDo.Phase.SKY || this.phase == NothingToDo.Phase.MOON || this.phase == NothingToDo.Phase.EYE) {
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
        } else {
            String what = this.inspects.what();
            if (this.phase == NothingToDo.Phase.REST && this.idle.stepping()) {
                return what.isEmpty() ? "переступает" : "переступает · " + what;
            } else {
                return (this.phase == NothingToDo.Phase.REST || this.phase == NothingToDo.Phase.PAUSE) && !what.isEmpty()
                    ? this.phase.label + " · " + what
                    : this.phase.label;
            }
        }
    }

    private void rest(BoryaEntity who) {
        Settings settings = Settings.get();
        this.phase = NothingToDo.Phase.REST;
        this.left = this.between(who, settings.idleStandMinTicks(), settings.idleStandMaxTicks());
        this.lookOnPrep = null;
        this.look = 0;
        this.toGaze = this.between(who, 20, 40);
        this.idle.reset(who, this.columns(who));
    }

    private void afterRest(BoryaEntity who) {
        this.notLook(who);
        Vec3 anchor = this.anchor(who);
        NothingToDo.Visit beast = anchor == null ? null : this.beastNearby(who, anchor);
        if (beast != null) {
            this.nextInspect = who.tickCount + 600;
            this.inspect(who, beast);
        } else {
            if (anchor != null && who.getRandom().nextFloat() < 0.5F) {
                NothingToDo.Visit silent = this.beastAlongEye(who, anchor);
                if (silent != null) {
                    this.inspect(who, silent);
                    return;
                }
            }

            if (who.tickCount >= this.nextInspect && who.getRandom().nextFloat() < 0.35F) {
                this.nextInspect = who.tickCount + 600;
                NothingToDo.Visit visit = anchor == null ? null : this.visit(who, anchor);
                if (visit != null) {
                    this.inspect(who, visit);
                    return;
                }
            }

            this.afterLook(who);
        }
    }

    private void inspect(BoryaEntity who, NothingToDo.Visit visit) {
        this.notLook(who);
        this.sight = visit.thing();
        this.ordered = false;
        this.seen.put(this.sight.key(), who.tickCount + 6000);
        if (visit.spot() == null) {
            this.lookAt(who);
        } else {
            McFriend.LOGGER.info("Боря: пойду посмотрю — {} в {}", this.sight.what(), this.sight.where().toShortString());
            if (this.sight.animal() != null) {
                who.eyes().look2(this.sight.animal());
                this.beastWas = this.sight.animal().position();
                this.caughtUp2 = 0;
            }

            this.go(who, visit.spot(), NothingToDo.Phase.LOOK_GO);
        }
    }

    private void lookAt(BoryaEntity who) {
        if (this.sight != null && this.sight.animal() != null && !this.visible(who, this.sight.animal())) {
            this.throwName2(who, this.sight.what() + " — отсюда не видно");
        } else {
            this.phase = NothingToDo.Phase.LOOK_AT;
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
    }

    private void inspecting(BoryaEntity who) {
        if (!this.becameThreat(who)) {
            if (this.sight == null || !this.sight.still(who, 24.0)) {
                this.sight = null;
                who.eyes().release2();
                who.crouch(false);
                this.afterLook(who);
            } else if (this.wantedSay && !this.willSay) {
                this.waitOutAndSay(who);
            } else if (who.bubble().say()) {
                this.faceSkinAlongPiece(who);
                this.listen(who);
            } else {
                if (--this.left <= 0) {
                    this.sight = null;
                    who.eyes().release2();
                    who.crouch(false);
                    this.afterLook(who);
                }
            }
        }
    }

    private void glances(BoryaEntity who) {
        if (this.lookOnPrep == null) {
            if (--this.toGaze <= 0) {
                this.toGaze = this.between(who, 40, 80);
                Entity beast = this.nearestBeast(who);
                if (beast != null) {
                    this.lookOnPrep = beast;
                    this.look = this.between(who, 30, 60);
                    who.eyes().look2(beast);
                }
            }
        } else {
            boolean lost = !this.lookOnPrep.isAlive() || this.lookOnPrep.distanceTo(who) > 15.0 || Threat.threat(this.lookOnPrep);
            if (--this.look <= 0 || lost) {
                this.notLook(who);
            }
        }
    }

    private void notLook(BoryaEntity who) {
        if (this.lookOnPrep != null) {
            who.eyes().release2();
        }

        this.lookOnPrep = null;
        this.look = 0;
    }

    private Entity nearestBeast(BoryaEntity who) {
        List<Entity> saw22 = new ArrayList<>();

        for (Entity nearby : who.level().getEntities(who, who.getBoundingBox().inflate(10.0), Sights::alive)) {
            if (this.visible(who, nearby)) {
                saw22.add(nearby);
            }
        }

        return saw22.isEmpty() ? null : saw22.get(who.getRandom().nextInt(saw22.size()));
    }

    private NothingToDo.Visit beastAlongEye(BoryaEntity who, Vec3 anchor) {
        this.seen.values().removeIf(until -> until <= who.tickCount);
        List<Sights.Thing> beast = new ArrayList<>();

        for (Sights.Thing thing2 : this.things(who)) {
            if (thing2.animal() != null
                && !this.seen.containsKey(thing2.key())
                && !Underground.firstLeftBehind(who, thing2.animal())
                && thing2.where().distToCenterSqr(anchor) <= this.room() * this.room()) {
                beast.add(thing2);
            }
        }

        while (!beast.isEmpty()) {
            Sights.Thing thing2 = beast.remove(who.getRandom().nextInt(beast.size()));
            if (this.fromHere(who, thing2)) {
                return new NothingToDo.Visit(thing2, null);
            }

            BlockPos where = this.whereGettingUp(who, thing2.where(), thing2.animal());
            if (where != null) {
                return new NothingToDo.Visit(thing2, where);
            }
        }

        return null;
    }

    private boolean caughtUp(BoryaEntity who) {
        if (this.sight != null && this.sight.animal() != null && this.beastWas != null) {
            if (++this.caughtUp2 % 10 != 0) {
                return false;
            } else {
                Entity beast = this.sight.animal();
                if (this.caughtUp2 > 600) {
                    this.throwName2(who, "догонял " + this.sight.what() + " и не догнал");
                    return true;
                } else if (this.fromHere(who, this.sight)) {
                    who.stop();
                    this.trip = -1;
                    this.lookAt(who);
                    return true;
                } else if (beast.position().distanceTo(this.beastWas) <= 2.5) {
                    return false;
                } else {
                    BlockPos where = this.whereGettingUp(who, beast.blockPosition(), beast);
                    if (where == null) {
                        this.throwName2(who, this.sight.what() + " ушла туда, где не встать рядом");
                        return true;
                    } else {
                        McFriend.LOGGER.info("Боря: {} ушла — перестраиваю дорогу к {}", this.sight.what(), where.toShortString());
                        this.beastWas = beast.position();
                        int howMany = this.caughtUp2;
                        this.go(who, where, NothingToDo.Phase.LOOK_GO);
                        this.caughtUp2 = howMany;
                        return true;
                    }
                }
            }
        } else {
            return false;
        }
    }

    private boolean fromHere(BoryaEntity who, Sights.Thing thing2) {
        double far = thing2.point().distanceTo(who.getEyePosition());
        Entity beast = thing2.animal();
        return far <= 3.5 ? beast == null || this.visible(who, beast) : beast != null && far <= 6.0 && this.throughGlass(who, beast);
    }

    private BlockPos whereGettingUp(BoryaEntity who, BlockPos where, Entity beast) {
        Predicate<BlockPos> saw22 = beast == null ? cell -> true : cell -> this.visibleFrom(who, cell, beast);
        if (who.weather().inDryByRain() && who.level() instanceof ServerLevel world3) {
            Predicate<BlockPos> fromWhere = saw22;
            saw22 = cell -> Shelter.dry(world3, cell) && fromWhere.test(cell);
        }

        BlockPos close = Spots.near(who.level(), this.columns(who), where, 1, 2, 2, 1, who.blockPosition(), who.getBbHeight(), saw22);
        return close == null && beast != null
            ? Spots.near(who.level(), this.columns(who), where, 3, 4, 2, 3, who.blockPosition(), who.getBbHeight(), saw22)
            : close;
    }

    private boolean becameThreat(BoryaEntity who) {
        if (this.sight != null && this.sight.animal() != null && Threat.threat(this.sight.animal())) {
            who.bubble().breakOff(this.masterN);
            if (this.phase == NothingToDo.Phase.LOOK_AT && this.surprise) {
                who.eyes().extinguish(this.gaze);
            }

            who.crouch(false);
            String who2 = this.called(this.sight.animal());
            who.diary().write(who.level().getGameTime(), "бросил разговор", "", "", 1, this.name(), who2 + " злится на нас", who2);
            this.throwName2(who, this.sight.what() + " злится на нас — разговор кончен");
            return true;
        } else {
            return false;
        }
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
                this.line = Lines.aboutIt(this.sight.animal(), who.met(), who.getRandom());
                this.gaze = this.line.gazeBegan();
                float hold = 0.5F + this.line.runThrough(0);
                who.eyes().antic(this.gaze, hold);
                this.surprise = true;
            }

            if (++this.sight2 >= 10) {
                this.sayAboutIt(who, this.sight.animal(), this.line);
                this.willSay = true;
            }
        } else {
            this.sight2 = 0;
            if (++this.waitSight > 100) {
                this.wantedSay = false;
            }
        }
    }

    private boolean sayMay(BoryaEntity who) {
        Entity beast = this.sight.animal();
        return beast != null && this.listen2(who) && Lines.know(beast) && who.said().may(Lines.name(beast), who.level().getGameTime());
    }

    private void sayAboutIt(BoryaEntity who, Entity beast, Lines.Phrase line) {
        if (line != null && !line.empty()) {
            boolean firstTime = who.met().met2(Lines.name(beast)) == 0;
            who.said().willSay(Lines.name(beast), who.level().getGameTime());
            who.met().met(Lines.name(beast));
            who.bubble().say2(line, this.masterN);
            this.beganPhrase(who, line);
            this.inJournal(who, beast, line, firstTime);
            this.piece3 = 0;
            this.listen(who);
            McFriend.LOGGER.info("Боря: заметил {} — «{}»", Lines.name(beast), line.text());
        }
    }

    private void trifles2(BoryaEntity who) {
        if (!who.bubble().say()) {
            String aboutIt = "";
            String what;
            switch (this.phase) {
                case REST:
                case PAUSE:
                    if (this.lookOnPrep != null) {
                        what = "поглядывал на зверей";
                        aboutIt = this.called(this.lookOnPrep);
                    } else {
                        what = "осматривался";
                        String whereTo = this.inspects.what();
                        if (whereTo.startsWith("через плечо ")) {
                            whereTo = whereTo.substring("через плечо ".length());
                        }

                        aboutIt = whereTo.startsWith("на ") ? whereTo : "";
                    }
                    break;
                case LOOK_GO:
                    what = this.sight != null && this.sight.animal() != null ? "подошёл к зверю" : "подошёл к вещи";
                    aboutIt = this.whatThis();
                    break;
                case LOOK_AT:
                    what = this.sight != null && this.sight.animal() != null ? "разглядывал зверя" : "разглядывал вещь";
                    aboutIt = this.whatThis();
                    break;
                case GLANCE:
                    what = "поглядывал на тебя";
                    break;
                case SKY:
                    what = "смотрел на солнце";
                    break;
                case MOON:
                    what = "смотрел на луну";
                    break;
                case THINK:
                default:
                    what = null;
                    break;
                case TURN:
                    if (this.whyGo == NothingToDo.Phase.LOOK_GO && this.sight != null) {
                        what = this.sight.animal() != null ? "подошёл к зверю" : "подошёл к вещи";
                        aboutIt = this.whatThis();
                    } else {
                        what = "гулял";
                    }
                    break;
                case EYE:
                    what = "смотрел на тебя";
                    break;
                case WANDER:
                    what = "гулял";
            }

            if (what != null) {
                who.diary().trifles2(who.level().getGameTime(), what, aboutIt, this.name());
            }
        }
    }

    private String whatThis() {
        if (this.sight == null) {
            return "";
        } else {
            return this.sight.animal() != null ? this.called(this.sight.animal()) : this.sight.what().toLowerCase(Locale.ROOT);
        }
    }

    private String called(Entity beast) {
        return (Lines.know(beast) ? Lines.called(Lines.name(beast)) : beast.getType().getDescription().getString()).toLowerCase(Locale.ROOT);
    }

    private void inJournal(BoryaEntity who, Entity beast, Lines.Phrase line, boolean firstTime) {
        boolean manual = Lines.manual(beast);
        String who2 = this.called(beast) + (manual ? " игрока" : "");
        String whySo = this.ordered ? "велели посмотреть из окна" : (firstTime ? "первая встреча: " : "рядом ") + who2;
        String what = line.youDat() ? "сказал игроку" : (manual ? "сказал зверю игрока" : "сказал зверю");
        who.diary().write(who.level().getGameTime(), what, "«" + line.text() + "»", "", 1, this.name(), whySo, line.youDat() ? "" : who2);
    }

    private void listen(BoryaEntity who) {
        if (this.sight != null && this.sight.animal() instanceof Hears beast) {
            beast.mcfriend$listen(who, who.level().getGameTime() + 2L);
        }
    }

    private void faceSkinAlongPiece(BoryaEntity who) {
        int now2 = who.bubble().whose() == this.masterN ? who.bubble().piece3() : -1;
        if (this.line != null && now2 >= 0 && now2 != this.piece3) {
            this.piece3 = now2;
            if (now2 < this.line.piece2().size() && this.line.piece2().get(now2).blink2()) {
                who.eyes().blinkNow();
            }

            int must = this.line.gazePiece(now2);
            if (must != this.gaze) {
                this.gaze = must;
                who.eyes().antic(must, this.line.runThrough(now2));
            }
        }
    }

    private void afterLook(BoryaEntity who) {
        if (who.tickCount >= this.nextGlance && this.player != null && this.visible(who, this.player)) {
            this.nextGlance = who.tickCount + 400;
            this.phase = NothingToDo.Phase.GLANCE;
            this.left = this.between(who, 40, 60);
        } else {
            this.decide(who);
        }
    }

    private void glancing(BoryaEntity who) {
        if (this.player != null && !this.player.isRemoved()) {
            if (--this.left <= 0) {
                this.decide(who);
            }
        } else {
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

        return switch (this.phase) {
            case REST -> this.lookOnPrep == null;
            default -> false;
            case GLANCE, WANDER, PAUSE -> true;
            case TURN -> this.whyGo == NothingToDo.Phase.WANDER;
        };
    }

    private void ears(BoryaEntity who) {
        long now2 = who.level().getGameTime();
        Ears.Sound sound = who.ears().take2(now2, z2 -> wasHeard(who, z2));
        if (sound != null && who.tickCount >= this.notLookedAroundTo && !who.eyes().lookedAround() && this.phase != NothingToDo.Phase.EYE && this.mayDistract(who)) {
            who.eyes().lookedAround2(sound.where(), 30);
            this.notLookedAroundTo = who.tickCount + 160;
            McFriend.LOGGER.info("Боря: послышалось — {}, оглянулся", Ears.word(sound.what()));
        }
    }

    private static boolean wasHeard(BoryaEntity who, Ears.Sound z2) {
        if (z2.who2() == who || z2.where().distanceTo(who.getEyePosition()) > 12.0) {
            return false;
        }

        if (z2.thisName(GameEvent.BLOCK_PLACE) && who.level().getBlockState(BlockPos.containing(z2.where())).is(Blocks.TNT)) {
            return false;
        }

        return z2.thisName(GameEvent.BLOCK_DESTROY)
            || z2.thisName(GameEvent.BLOCK_PLACE)
            || z2.thisName(GameEvent.CONTAINER_OPEN)
            || z2.thisName(GameEvent.BLOCK_OPEN)
            || z2.thisName(GameEvent.EAT);
    }

    private void thereToSame(BoryaEntity who, boolean onPrepMe) {
        if (who.tickCount % 5 == 0) {
            Vec3 whereTo = !onPrepMe && this.player != null ? this.whereToLook(who) : null;
            if (whereTo == null) {
                this.youLook = null;
                this.youLookTick = 0;
            } else if (this.youLook != null && !(this.youLook.distanceTo(whereTo) > 1.5)) {
                this.youLookTick += 5;
                if (this.youLookTick >= 40
                    && who.tickCount >= this.notThereToSameTo
                    && !who.eyes().lookedAround()
                    && this.phase != NothingToDo.Phase.EYE
                    && this.mayDistract(who)) {
                    who.eyes().lookedAround2(this.youLook, 40);
                    this.notThereToSameTo = who.tickCount + 400;
                    this.youLookTick = 0;
                    McFriend.LOGGER.info("Боря: ты куда-то смотришь — глянул туда же");
                }
            } else {
                this.youLook = whereTo;
                this.youLookTick = 0;
            }
        }
    }

    private Vec3 whereToLook(BoryaEntity who) {
        Vec3 eye2 = this.player.getEyePosition();
        Vec3 thereTo = this.player.getViewVector(1.0F).scale(24.0);
        HitResult block = this.player.pick(24.0, 1.0F, false);
        double toBlock = block.getType() == Type.MISS ? 576.0 : block.getLocation().distanceToSqr(eye2);
        EntityHitResult who2 = ProjectileUtil.getEntityHitResult(
            this.player,
            eye2,
            eye2.add(thereTo),
            this.player.getBoundingBox().expandTowards(thereTo).inflate(1.0),
            e -> e != who && e != this.player && e.isPickable(),
            toBlock
        );
        if (who2 != null) {
            return who2.getEntity().getBoundingBox().getCenter();
        } else {
            return block.getType() == Type.MISS ? null : block.getLocation();
        }
    }

    private void inAnswer(BoryaEntity who) {
        this.notLook(who);
        if (this.walking(who)) {
            who.stop();
        }

        this.trip = -1;
        who.hurry(false);
        who.crouch(false);
        this.phase = NothingToDo.Phase.EYE;
        this.ledAway = 0;
        this.inAnswerTick = 0;
        this.willSay = false;
        this.piece3 = -1;
        this.line = null;
        this.gaze = 0;
        who.eyes().look2(this.player);
        McFriend.LOGGER.info("Боря: на меня смотрят — смотрю в ответ");
    }

    private void lookInReply(BoryaEntity who) {
        this.inAnswerTick++;
        if (who.bubble().say()) {
            this.faceSkinAlongPiece(who);
        } else if (who.watched().look3()) {
            this.ledAway = 0;
            if (this.inAnswerTick >= 200) {
                this.fromLeadEye(who, 400);
            } else {
                if (!this.willSay && who.watched().piggyBank() >= 120 && this.inAnswerTick >= 20) {
                    this.willSay = true;
                    this.sayOnPrepGaze(who);
                }
            }
        } else {
            if (++this.ledAway >= 20) {
                this.fromLeadEye(who, 40);
            }
        }
    }

    private void fromLeadEye(BoryaEntity who, int notAnswer) {
        who.eyes().release2();
        if (this.gaze != 0) {
            who.eyes().extinguish(this.gaze);
        }

        this.notAnswerTo = who.tickCount + notAnswer;
        this.rest(who);
    }

    private void sayOnPrepGaze(BoryaEntity who) {
        long now2 = who.level().getGameTime();
        if (Lines.know(Lines.STARED) && who.said().may(Lines.STARED, now2)) {
            Lines.Phrase phrase = Lines.aboutIt(Lines.STARED, who, who.met(), who.getRandom());
            if (!phrase.empty()) {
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
        }
    }

    private void beganPhrase(BoryaEntity who, Lines.Phrase phrase) {
        if (phrase.notBlink()) {
            who.eyes().notBlink(Math.round(phrase.lasts() * 20.0F) + 10);
        }

        if (!phrase.piece2().isEmpty() && phrase.piece2().get(0).blink2()) {
            who.eyes().blinkNow();
        }
    }

    private boolean timeToThinks(BoryaEntity who) {
        return this.player != null
                && !this.player.isSpectator()
                && Lines.know(Lines.THOUGHT)
                && !who.isSleeping()
                && !who.angry()
                && !who.enemy().alert()
                && !who.bubble().say()
            ? who.tickCount >= this.thoughtNotEarly && who.bubble().silent() >= 3600L && who.distanceTo(this.player) <= 16.0 && Sights.sawYouDat(who, this.player)
            : false;
    }

    private void thinks2(BoryaEntity who) {
        this.thoughtNotEarly = who.tickCount + 3600;
        Lines.Phrase phrase = Lines.aboutIt(Lines.THOUGHT, who, who.met(), who.getRandom());
        if (phrase != null && !phrase.empty()) {
            this.notLook(who);
            if (this.walking(who)) {
                who.stop();
            }

            who.crouch(false);
            this.phase = NothingToDo.Phase.THINK;
            this.sight = null;
            Vec3 towardYouDat = this.player.position().subtract(who.position()).multiply(1.0, 0.0, 1.0);
            Vec3 inFar;
            if (towardYouDat.lengthSqr() < 0.25) {
                float yav = who.yBodyRot * (float) (Math.PI / 180.0);
                inFar = new Vec3(-Math.sin(yav), 0.0, Math.cos(yav));
            } else {
                double corner2 = Math.toRadians(100.0 + who.getRandom().nextDouble() * 40.0) * (who.getRandom().nextBoolean() ? 1.0 : -1.0);
                inFar = towardYouDat.normalize().yRot((float)corner2);
            }

            who.eyes().look2(who.getEyePosition().add(inFar.scale(24.0)), false);
            who.bubble().sayWithFaceSkin(phrase, this.masterN, Lines.THOUGHT.getPath());
            this.beganPhrase(who, phrase);
            who.said().willSay(Lines.THOUGHT, who.level().getGameTime());
            who.met().met(Lines.THOUGHT);
            this.left = Math.round(phrase.lasts() * 20.0F) + 60;
            McFriend.LOGGER.info("Боря: мысль вслух — «{}»", phrase.text());
        }
    }

    private void thinks(BoryaEntity who) {
        if (!who.bubble().my(this.masterN) || --this.left <= 0) {
            who.eyes().release2();
            this.afterLook(who);
        }
    }

    private ResourceLocation timeToOnPrepSky(BoryaEntity who) {
        if (this.nextSky == 0) {
            this.nextSky = who.tickCount + this.between(who, 1200, 6000);
        }

        if (who.tickCount < this.nextSky) {
            return null;
        }

        ResourceLocation what = sawSky(who);
        if (what == null) {
            this.nextSky = who.tickCount + 100;
        }

        return what;
    }

    private void onPrepSky(BoryaEntity who, ResourceLocation what) {
        this.notLook(who);
        if (this.walking(who)) {
            who.stop();
        }

        who.crouch(false);
        boolean MOON = Lines.MOON.equals(what);
        this.phase = MOON ? NothingToDo.Phase.MOON : NothingToDo.Phase.SKY;
        this.sky = what;
        this.sight = null;
        this.left = this.between(who, 60, 100);
        this.nextSky = who.tickCount + this.between(who, 1200, 6000);
        this.sight2 = 0;
        this.willSay = false;
        this.piece3 = -1;
        long now2 = who.level().getGameTime();
        this.line = this.listen2(who) && Lines.know(what) && who.said().may(what, now2) ? Lines.aboutIt(what, who, who.met(), who.getRandom()) : null;
        this.wantedSay = this.line != null && !this.line.empty();
        Vec3 thereTo = MOON ? towardMoon(who.level()) : towardSun(who.level());
        who.eyes().look2(who.getEyePosition().add(thereTo.scale(100.0)), false);
        float hold = this.left / 20.0F;
        if (this.wantedSay) {
            hold = Math.max(hold, 0.5F + this.line.lasts());
        }

        this.gaze = Lines.gaze(what);
        if (this.wantedSay) {
            who.eyes().antic(this.gaze, hold);
        } else {
            who.eyes().past(this.gaze, hold);
        }

        McFriend.LOGGER.info("Боря: смотрит на {}{}", MOON ? "луну" : "солнце", this.wantedSay ? " и скажет" : "");
    }

    private void lookOnPrepSky(BoryaEntity who) {
        this.left--;
        if (this.wantedSay && !this.willSay) {
            if (++this.sight2 >= 10 && who.eyes().guards() == null && !who.eyes().lookedAround()) {
                this.sayAboutItSky(who);
            } else if (this.sight2 >= 10 && this.left <= 0) {
                this.wantedSay = false;
            }
        } else if (who.bubble().say()) {
            this.faceSkinAlongPiece(who);
        } else {
            if (this.left <= 0) {
                who.eyes().release2();
                who.eyes().extinguish(this.gaze);
                this.afterLook(who);
            }
        }
    }

    private void sayAboutItSky(BoryaEntity who) {
        who.said().willSay(this.sky, who.level().getGameTime());
        who.met().met(this.sky);
        who.bubble().say2(this.line, this.masterN);
        this.beganPhrase(who, this.line);
        who.diary()
            .write(
                who.level().getGameTime(),
                "сказал про небо",
                "«" + this.line.text() + "»",
                "",
                1,
                this.name(),
                Lines.MOON.equals(this.sky) ? "посмотрел на луну" : "посмотрел на солнце"
            );
        this.willSay = true;
        this.piece3 = 0;
        McFriend.LOGGER.info("Боря: про {} — «{}»", this.sky.getPath(), this.line.text());
    }

    static Vec3 towardSun(Level world3) {
        double corner2 = world3.getSunAngle(1.0F);
        return new Vec3(-Math.sin(corner2), Math.cos(corner2), 0.0);
    }

    static Vec3 towardMoon(Level world3) {
        return towardSun(world3).scale(-1.0);
    }

    private static boolean skyOpens(Level world3) {
        return world3.dimensionType().hasSkyLight() && !world3.dimensionType().hasCeiling() && !world3.isRaining();
    }

    static boolean sunSaw(BoryaEntity who) {
        Level world3 = who.level();
        if (!skyOpens(world3)) {
            return false;
        }

        Vec3 thereTo = towardSun(world3);
        return thereTo.y >= 0.1 && Sights.skySaw(who, thereTo);
    }

    static boolean moonSaw(BoryaEntity who) {
        Level world3 = who.level();
        if (skyOpens(world3) && world3.getMoonPhase() != 4) {
            Vec3 thereTo = towardMoon(world3);
            return thereTo.y >= 0.1 && Sights.skySaw(who, thereTo);
        } else {
            return false;
        }
    }

    static ResourceLocation sawSky(BoryaEntity who) {
        if (sunSaw(who)) {
            return Lines.SUN;
        } else {
            return moonSaw(who) ? Lines.MOON : null;
        }
    }

    private void decide(BoryaEntity who) {
        if (who.getRandom().nextDouble() < Settings.get().idleStandAgainChance()) {
            this.rest(who);
        } else {
            this.roam(who);
        }
    }

    private void roam(BoryaEntity who) {
        Vec3 anchor = this.anchor(who);
        if (anchor != null && !this.track.occupied()) {
            this.towardLandmark = null;
            if (!(who.getRandom().nextDouble() < landmarkChance(who)) || !this.towardLandmark2(who)) {
                boolean small = Appearance.firstBottom(who.level())
                    || who.mine().self().trainingNights(who)
                    || who.getRandom().nextDouble() < Settings.get().idleShortWalkChance();
                BlockPos spot = this.wanderSpot(who, anchor, small ? 4.0 : 10.0, small ? 10.0 : 28.0);
                if (spot == null) {
                    spot = this.wanderSpot(who, anchor, 4.0, 28.0);
                }

                if (spot != null && !who.mine().mayThereTo(who, spot)) {
                    spot = null;
                }

                if (spot == null) {
                    this.pause(who, "некуда пойти");
                } else {
                    McFriend.LOGGER
                        .info("Боря: брожу — к {} ({} бл)", spot.toShortString(), String.format("%.0f", Math.sqrt(spot.distToCenterSqr(who.position()))));
                    this.go(who, spot, NothingToDo.Phase.WANDER);
                }
            }
        } else {
            this.rest(who);
        }
    }

    private static double landmarkChance(BoryaEntity who) {
        return SeasonalWork.season(who, "SPRING") || SeasonalWork.season(who, "SUMMER") ? 0.65 : 0.4;
    }

    private static boolean landmarkAllowed(BoryaEntity who, Sights.Landmark landmark) {
        return landmark == Sights.Landmark.FLOWER || landmark == Sights.Landmark.LIGHT_N || landmark == Sights.Landmark.ORE
            || landmark == Sights.Landmark.WATER && SeasonalWork.season(who, "SUMMER");
    }

    private boolean towardLandmark2(BoryaEntity who) {
        List<Sights.Notable> nearby = new ArrayList<>();
        Vec3 byHome = this.home2 ? this.anchor(who) : null;

        for (Sights.Notable p : Sights.landmark2(who.level(), who, 12, 3, who.getRandom())) {
            if (landmarkAllowed(who, p.kind())
                && who.mine().mayThereTo(who, p.where())
                && (byHome == null || !(p.where().distToCenterSqr(byHome) > this.room() * this.room()))
                && (!this.youUnderGround || this.player == null || !(p.where().distToCenterSqr(this.player.position()) > 36.0))) {
                double far = Math.hypot(p.where().getX() + 0.5 - who.getX(), p.where().getZ() + 0.5 - who.getZ());
                Integer to = this.seen.get(p.where());
                if (!(far < 3.0) && !(far > 12.0) && (to == null || who.tickCount >= to) && Sights.sawCell(who, p.where())) {
                    nearby.add(p);
                }
            }
        }

        while (!nearby.isEmpty()) {
            Sights.Notable p = nearby.remove(who.getRandom().nextInt(nearby.size()));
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
            if (gettingUp != null) {
                this.towardLandmark = p;
                this.seen.put(p.where(), who.tickCount + 6000);
                McFriend.LOGGER.info("Боря: брожу — к приметному, {} у {}", p.kind().word, p.where().toShortString());
                this.go(who, gettingUp, NothingToDo.Phase.WANDER);
                return true;
            }
        }

        return false;
    }

    private BlockPos standsBy(BoryaEntity who, BlockPos where) {
        BlockPos best = null;
        double nearest = Double.MAX_VALUE;

        for (Direction sides : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            BlockPos cell = Spots.ground(
                who.level(), where.getX() + sides.getStepX(), where.getZ() + sides.getStepZ(), where.getY(), 2, 2, who.getBbHeight()
            );
            if (cell != null) {
                double far = cell.distToCenterSqr(who.position());
                if (far < nearest) {
                    nearest = far;
                    best = cell;
                }
            }
        }

        return best;
    }

    private void arrive(BoryaEntity who, NothingToDo.Walk walk) {
        switch (walk) {
            case GOING:
            default:
                break;
            case ARRIVED:
                this.fails = 0;
                if (this.towardLandmark != null) {
                    who.eyes().lookedAround2(Vec3.atCenterOf(this.towardLandmark.where()), 40);
                    this.towardLandmark = null;
                }

                this.rest(who);
                break;
            case FAILED:
                this.pause(who, "не дошёл до " + this.target.toShortString());
        }
    }

    private void pause(BoryaEntity who, String why) {
        this.fails++;
        this.phase = NothingToDo.Phase.PAUSE;
        this.left = Math.min(600, 40 << Math.min(this.fails - 1, 10));
        this.idle.reset(who, this.columns(who));
        McFriend.LOGGER.info("Боря: {} — передышка {} с", why, this.left / 20);
    }

    private void alongRequestWord(BoryaEntity who, ResourceLocation kind) {
        if (who.water().occupied(who)) {
            McFriend.LOGGER.info("Боря: просили посмотреть на {}, а он занят водой", kind.getPath());
        } else if (!Lines.SUN.equals(kind) && !Lines.MOON.equals(kind)) {
            Entity nearest2 = null;
            double nearest = 576.0;

            for (Entity nearby : who.level().getEntities(who, who.getBoundingBox().inflate(24.0))) {
                if (kind.equals(Lines.name(nearby))) {
                    double far = who.distanceToSqr(nearby);
                    if (far < nearest) {
                        nearest = far;
                        nearest2 = nearby;
                    }
                }
            }

            if (nearest2 == null) {
                McFriend.LOGGER.info("Боря: просили посмотреть на «{}», а рядом таких нет", kind);
            } else {
                Sights.Thing thing2 = new Sights.Thing(nearest2.getType().getDescription().getString(), null, nearest2);
                if (this.fromHere(who, thing2)) {
                    this.inspect(who, new NothingToDo.Visit(thing2, null));
                    this.ordered = true;
                } else {
                    BlockPos where = this.whereGettingUp(who, thing2.where(), thing2.animal());
                    if (where == null) {
                        McFriend.LOGGER.info("Боря: к «{}» не подойти — встать негде", kind);
                    } else {
                        this.inspect(who, new NothingToDo.Visit(thing2, where));
                        this.ordered = true;
                    }
                }
            }
        } else {
            boolean saw22 = Lines.MOON.equals(kind) ? moonSaw(who) : sunSaw(who);
            if (who.bubble().say()) {
                McFriend.LOGGER.info("Боря: просили посмотреть на {}, а он договаривает", kind.getPath());
            } else if (saw22) {
                this.onPrepSky(who, kind);
            } else {
                McFriend.LOGGER.info("Боря: просили посмотреть на {}, а не видно", kind.getPath());
            }
        }
    }

    private void go(BoryaEntity who, BlockPos spot, NothingToDo.Phase then) {
        BlockPos bed = who.waitNightsBy();
        if (bed != null && spot.distSqr(bed) > 256.0) {
            this.pause(who, "жду ночи — от кровати дальше 16 блоков не иду");
        } else if ((then == NothingToDo.Phase.WANDER || then == NothingToDo.Phase.LOOK_GO) && !this.walking(who)) {
            this.alongReturn(who, spot, then);
        } else {
            this.iWillGo(who, spot, then);
        }
    }

    private void alongReturn(BoryaEntity who, BlockPos spot, NothingToDo.Phase then) {
        this.phase = NothingToDo.Phase.TURN;
        this.whereToGo = spot;
        this.whyGo = then;
        this.turnsTick = 0;
        this.lookedAround = -1;
        if (!this.goTowardBeast()) {
            who.eyes().look2(new Vec3(spot.getX() + 0.5, who.getEyeY(), spot.getZ() + 0.5), false);
        }
    }

    private boolean goTowardBeast() {
        return this.whyGo == NothingToDo.Phase.LOOK_GO && this.sight != null && this.sight.animal() != null;
    }

    private void turns(BoryaEntity who) {
        if (!this.goTowardBeast() || !this.becameThreat(who)) {
            this.turnsTick++;
            if (this.lookedAround < 0) {
                double dx = this.whereToGo.getX() + 0.5 - who.getX();
                double dz = this.whereToGo.getZ() + 0.5 - who.getZ();
                float thereTo = (float)Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
                boolean ALONG_RETURN = Math.abs(Mth.wrapDegrees(thereTo - who.yBodyRot)) <= 15.0F;
                if (ALONG_RETURN || this.turnsTick >= 40) {
                    this.lookedAround = 10;
                    if (!this.goTowardBeast()) {
                        who.eyes().look(new Vec3(this.whereToGo.getX() + 0.5, this.whereToGo.getY() + 0.1, this.whereToGo.getZ() + 0.5));
                    }
                }
            } else if (--this.lookedAround <= 0) {
                if (!this.goTowardBeast()) {
                    who.eyes().release2();
                }

                this.iWillGo(who, this.whereToGo, this.whyGo);
            }
        }
    }

    private void iWillGo(BoryaEntity who, BlockPos spot, NothingToDo.Phase then) {
        this.phase = then;
        this.target = spot;
        this.walked = 0;
        who.hurry(false);
        who.withoutShovel(then == NothingToDo.Phase.LOOK_GO);
        this.walkTo(who, spot);
        this.trip = who.trip();
    }

    private boolean walking(BoryaEntity who) {
        return this.trip >= 0 && who.trip() == this.trip;
    }

    private NothingToDo.Walk walk(BoryaEntity who, int limit) {
        if (this.walking(who)) {
            if (!who.hurrying() && who.isSprinting()) {
                McFriend.LOGGER.info("Боря: шагом до {} не дойти, а бегом незачем — бросаю", this.target.toShortString());
                return this.quit(who);
            }

            if (++this.walked <= limit) {
                return NothingToDo.Walk.GOING;
            }

            McFriend.LOGGER.info("Боря: шёл {} с и не дошёл до {} — бросаю", limit / 20, this.target.toShortString());
            return this.quit(who);
        } else {
            this.trip = -1;
            who.hurry(false);
            return this.reached(who, this.target) ? NothingToDo.Walk.ARRIVED : NothingToDo.Walk.FAILED;
        }
    }

    private NothingToDo.Walk quit(BoryaEntity who) {
        who.stop();
        who.hurry(false);
        this.trip = -1;
        return NothingToDo.Walk.FAILED;
    }

    private boolean reached(BoryaEntity who, BlockPos spot) {
        double dx = who.getX() - (spot.getX() + 0.5);
        double dz = who.getZ() - (spot.getZ() + 0.5);
        return dx * dx + dz * dz <= 6.25 && Math.abs(who.getY() - spot.getY()) <= 2.0;
    }

    private void notice(BoryaEntity who) {
        if (who.tickCount >= this.nextCheck) {
            this.nextCheck = who.tickCount + 20;
            this.player = this.home2 ? null : this.player(who);
            this.company = this.home2 || this.player != null && !who.mine().cannotBehindByYou();
            if (!this.home2 && who.byHome()) {
                this.company = false;
            }

            this.youUnderGround = this.player != null && Cramped.underGround(who.level(), this.player.blockPosition());
        }
    }

    private int between(BoryaEntity who, int least, int most) {
        return least + who.getRandom().nextInt(most - least + 1);
    }

    private BlockPos wanderSpot(BoryaEntity who, Vec3 anchor, double least, double most) {
        BlockPos bed = who.waitNightsBy();
        if (bed == null) {
            if (who.weather().inSheltered()) {
                BlockPos place3 = who.sheltered2().hid2();
                Vec3 around = place3 == null ? who.position() : Vec3.atBottomCenterOf(place3);

                for (int attempt = 0; attempt < 6; attempt++) {
                    BlockPos spot = Spots.wander(who.level(), this.columns(who), who, around, 1.0, 4.0, 4.0, 16, 6);
                    if (spot != null && who.level() instanceof ServerLevel world3 && Shelter.dry(world3, spot)) {
                        return spot;
                    }
                }

                return null;
            } else if (who.weather().inDryByRain() && who.level() instanceof ServerLevel world3) {
                for (int attempt = 0; attempt < 6; attempt++) {
                    BlockPos spot = Spots.wander(who.level(), this.columns(who), who, anchor, least, most, this.room(), 16, 6);
                    if (spot != null && Shelter.dry(world3, spot)) {
                        return spot;
                    }
                }

                return null;
            } else {
                return Spots.wander(who.level(), this.columns(who), who, anchor, least, most, this.room(), 16, 6);
            }
        } else {
            boolean dry = who.weather().inSheltered() || who.weather().inDryByRain();

            for (int attempt = 0; attempt < 6; attempt++) {
                BlockPos spot = Spots.wander(who.level(), this.columns(who), who, Vec3.atBottomCenterOf(bed), 1.0, Math.min(most, 16.0), 16.0, 16, 6);
                if (spot != null && (!dry || !(who.level() instanceof ServerLevel world3) || Shelter.dry(world3, spot))) {
                    return spot;
                }
            }

            return null;
        }
    }

    private NothingToDo.Visit beastNearby(BoryaEntity who, Vec3 anchor) {
        long now2 = who.level().getGameTime();
        Sights.Thing best2 = null;
        int importance = Integer.MIN_VALUE;
        double nearest = Double.MAX_VALUE;

        for (Sights.Thing thing2 : this.things(who)) {
            Entity beast = thing2.animal();
            if (beast != null
                && Lines.know(beast)
                && !Underground.firstLeftBehind(who, beast)
                && who.said().may(Lines.name(beast), now2)
                && !(thing2.where().distToCenterSqr(anchor) > this.room() * this.room())) {
                int HIS = Lines.priority(beast);
                double far = who.distanceToSqr(beast);
                if (HIS > importance || HIS == importance && far < nearest) {
                    best2 = thing2;
                    importance = HIS;
                    nearest = far;
                }
            }
        }

        if (best2 == null) {
            return null;
        }

        if (this.fromHere(who, best2)) {
            return new NothingToDo.Visit(best2, null);
        }

        BlockPos where = this.whereGettingUp(who, best2.where(), best2.animal());
        return where == null ? null : new NothingToDo.Visit(best2, where);
    }

    private NothingToDo.Visit visit(BoryaEntity who, Vec3 anchor) {
        this.seen.values().removeIf(until -> until <= who.tickCount);
        List<Sights.Thing> found = this.things(who);
        found.removeIf(
            thingx -> this.seen.containsKey(thingx.key())
                || thingx.where().distToCenterSqr(anchor) > this.room() * this.room()
                || Underground.firstLeftBehind(who, thingx.animal())
        );
        Spots.Columns columns = this.columns(who);

        for (int tries = 0; tries < 4 && !found.isEmpty(); tries++) {
            Sights.Thing thing = found.remove(who.getRandom().nextInt(found.size()));
            if (this.fromHere(who, thing)) {
                return new NothingToDo.Visit(thing, null);
            }

            BlockPos spot = this.whereGettingUp(who, thing.where(), thing.animal());
            if (spot != null) {
                return new NothingToDo.Visit(thing, spot);
            }
        }

        return null;
    }

    Player player(BoryaEntity who) {
        return who.level()
            .getNearestPlayer(who.getX(), who.getY(), who.getZ(), 64.0, entity -> EntitySelector.NO_SPECTATORS.test(entity) && entity.isAlive());
    }

    boolean visible(BoryaEntity who, Entity what) {
        return Sights.saw22(who, what);
    }

    boolean throughGlass(BoryaEntity who, Entity what) {
        return Sights.saw22(who, what) && !who.hasLineOfSight(what);
    }

    boolean visibleFrom(BoryaEntity who, BlockPos where, Entity what) {
        return Sights.sawFromThere(who, where, what);
    }

    Spots.Columns columns(BoryaEntity who) {
        return Spots.of(who.level());
    }

    List<Sights.Thing> things(BoryaEntity who) {
        return Sights.around(who.level(), who, 12, 4);
    }

    void walkTo(BoryaEntity who, BlockPos spot) {
        who.sendTo(spot);
    }

    enum Phase {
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

        Phase(String label) {
            this.label = label;
        }
    }

    record Visit(Sights.Thing thing, BlockPos spot) {
    }

    private enum Walk {
        GOING,
        ARRIVED,
        FAILED;
    }
}
