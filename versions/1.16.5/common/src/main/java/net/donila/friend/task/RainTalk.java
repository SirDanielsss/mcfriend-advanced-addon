/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Diary;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.perception.Weather;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Ashore;
import net.donila.friend.task.BedCarry;
import net.donila.friend.task.Boom;
import net.donila.friend.task.Fallen;
import net.donila.friend.task.Fear;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Hide;
import net.donila.friend.task.Shelter;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.donila.friend.task.Tell;
import net.donila.friend.task.Water;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.state.property.Property;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.Heightmap;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

public final class RainTalk {
    static final int BETWEEN = 80;
    static final double RUN_STILL = 5.0;
    static final int AGAIN_WAIT_OFF_FROM = 2400;
    static final int AGAIN_WAIT_TO = 3600;
    static final int WAIT_SAY = 160;
    static final int WAIT_DRIED = 400;
    static final int WAIT_BEGAN = 100;
    static final int NEW_RAIN = 600;
    static final int LOOK = 20;
    static final int BRING_TO = 20;
    static final int SEARCH_STREET = 8;
    static final double YOU_NEARBY = 16.0;
    public static final String ABOUT_IT_WEATHER = "сказал про погоду";
    private static final AtomicInteger RESET;
    private int withThrow = RESET.get();
    private boolean rain;
    private long rainWas = -1L;
    private boolean beganReady;
    private long beganWaitWith = -1L;
    private boolean runWillSay;
    private boolean hid;
    private Shelter.Kind ranToTo;
    private long ranToWhen = -1L;
    private long waitsOutWith = -1L;
    private boolean nowhereSaid;
    private long nowhereWith = -1L;
    private boolean driedSaid;
    private long driedWaitWith = -1L;
    private boolean wetIntoThisRain;
    private long endWaitWith = -1L;
    private long snowWas = -1L;
    private boolean snowWait;
    private Skit scene;
    private Vec3d lookOnPrepPoint;
    private PlayerEntity lookOnPrepYouDat;
    private long last2 = -1L;
    private Lines.Phrase say;
    private int piece3 = -1;
    private int gaze = Integer.MIN_VALUE;
    private final List<Identifier> story = new ArrayList<Identifier>();
    private Lines.Phrase lastPhrase;

    public static void reset() {
        RESET.incrementAndGet();
    }

    public void tick(BoryaEntity who) {
        Weather weather;
        boolean outside;
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        long now2 = world3.getTime();
        if (this.withThrow != RESET.get()) {
            this.withThrow = RESET.get();
            this.reset2(who, now2);
        }
        this.faceSkinAlongPiece(who);
        if (who.bubble().my(this)) {
            this.last2 = now2;
        }
        boolean onPrepHim = (outside = (weather = who.weather()).outsideRain()) && weather.now2().where() == Weather.Where.ON_PREP_HIM_LOC;
        boolean hid = who.tasks().current() instanceof Hide;
        if (outside) {
            if (!this.rain || now2 - this.rainWas > 600L) {
                this.newRain();
            }
            this.rain = true;
            this.rainWas = now2;
        } else if (this.rain && !world3.isRaining()) {
            this.rain = false;
            this.ended(who, now2);
        }
        this.scene(who, now2, hid);
        if (this.rain) {
            this.beganAndRun(who, now2, onPrepHim, hid);
            this.ranTo(who, now2);
            this.dried(who, now2, hid);
            this.waitsOut(who, now2, hid);
            this.nowhere(who, now2, onPrepHim, hid);
        } else {
            this.end(who, now2);
        }
        this.snow(who, now2);
        this.hid = hid;
    }

    private void newRain() {
        this.beganReady = false;
        this.beganWaitWith = -1L;
        this.waitsOutWith = -1L;
        this.nowhereSaid = false;
        this.nowhereWith = -1L;
        this.driedSaid = false;
        this.driedWaitWith = -1L;
        this.wetIntoThisRain = false;
        this.endWaitWith = -1L;
    }

    private void beganAndRun(BoryaEntity who, long now2, boolean onPrepHim, boolean hid) {
        if (!this.beganReady && onPrepHim) {
            if (this.beganWaitWith < 0L) {
                this.beganWaitWith = now2;
            }
            if (!who.said().may(Lines.RAIN_BEGAN, now2) || now2 - this.beganWaitWith > 100L) {
                this.beganReady = true;
            } else if (this.may(who, now2) && this.atOnceNow(who, Lines.RAIN_BEGAN, "первые капли", now2)) {
                this.beganReady = true;
            }
        }
        if (hid && !this.hid) {
            this.runWillSay = false;
        }
        if (!hid || this.runWillSay || !who.said().may(Lines.RAIN_RUN, now2)) {
            return;
        }
        Shelter.Place m = who.sheltered2().place3();
        if (m != null && Math.sqrt(who.getBlockPos().getSquaredDistance((Vec3i)m.where())) > 5.0 && this.may(who, now2)) {
            this.runWillSay = this.atOnceNow(who, Lines.RAIN_RUN, "бежит в укрытие: " + m.word(), now2);
        }
    }

    void hid2(BoryaEntity who, Shelter.Kind kind) {
        this.ranToTo = kind;
        this.ranToWhen = who.getEntityWorld().getTime();
    }

    private void ranTo(BoryaEntity who, long now2) {
        Identifier kind;
        if (this.ranToTo == null) {
            return;
        }
        if (now2 - this.ranToWhen > 160L) {
            this.ranToTo = null;
            return;
        }
        if (!this.may(who, now2)) {
            return;
        }
        boolean home = this.ranToTo == Shelter.Kind.HOME || this.ranToTo == Shelter.Kind.HOME_BY_FURNACE;
        Identifier identifier = kind = home ? Lines.RAIN_HOME : Lines.RAIN_SHELTERED;
        if (who.said().may(kind, now2)) {
            this.look(who, kind, Set.of(), "спрятался: " + this.ranToTo.word2, false, now2);
        }
        this.ranToTo = null;
        this.waitsOutWith = now2 + (long)this.acrossPrep(who);
    }

    private void dried(BoryaEntity who, long now2, boolean hid) {
        int levelN = who.water().levelN();
        if (levelN > 0) {
            this.wetIntoThisRain = true;
        }
        if (!this.driedSaid && this.driedWaitWith < 0L && this.wetIntoThisRain && levelN == 0 && who.weather().inDryByRain() && !hid) {
            this.driedWaitWith = now2;
            this.wetIntoThisRain = false;
            this.ranToTo = null;
        }
        if (this.driedWaitWith < 0L) {
            return;
        }
        if (now2 - this.driedWaitWith > 400L || !who.weather().inDryByRain()) {
            this.driedWaitWith = -1L;
            return;
        }
        if (this.may(who, now2)) {
            Identifier kind = Shelter.home2(who) ? Lines.RAIN_HOME : Lines.RAIN_SHELTERED;
            this.look(who, kind, Set.of("сухой"), "высох в укрытии", false, now2);
            this.driedSaid = true;
            this.driedWaitWith = -1L;
        }
    }

    private void waitsOut(BoryaEntity who, long now2, boolean hid) {
        if (!who.weather().inDryByRain() || hid) {
            return;
        }
        if (this.waitsOutWith < 0L) {
            this.waitsOutWith = now2 + (long)this.acrossPrep(who);
            return;
        }
        if (now2 >= this.waitsOutWith && this.may(who, now2) && who.said().may(Lines.RAIN_WAIT, now2)) {
            this.look(who, Lines.RAIN_WAIT, Set.of(), "пережидает дождь", false, now2);
            this.waitsOutWith = now2 + (long)this.acrossPrep(who);
        }
    }

    private void nowhere(BoryaEntity who, long now2, boolean onPrepHim, boolean hid) {
        boolean timeTo;
        if (!onPrepHim || hid || !who.sheltered2().no()) {
            return;
        }
        boolean bl = timeTo = !this.nowhereSaid || now2 >= this.nowhereWith;
        if (timeTo && this.may(who, now2) && who.said().may(Lines.RAIN_NOWHERE, now2)) {
            this.atOnceNow(who, Lines.RAIN_NOWHERE, "укрытия нет", now2);
            this.nowhereSaid = true;
            this.nowhereWith = now2 + (long)this.acrossPrep(who);
        }
    }

    private void ended(BoryaEntity who, long now2) {
        this.ranToTo = null;
        this.driedWaitWith = -1L;
        if (this.scene != null && this.scene.step2 != Step.SAY) {
            this.throwName2(who);
        }
        if (who.said().may(Lines.RAIN_ENDED, now2)) {
            this.endWaitWith = now2;
        }
    }

    private void end(BoryaEntity who, long now2) {
        if (this.endWaitWith < 0L) {
            return;
        }
        if (now2 - this.endWaitWith > 160L) {
            this.endWaitWith = -1L;
            return;
        }
        if (this.may(who, now2)) {
            this.endWaitWith = -1L;
            this.look(who, Lines.RAIN_ENDED, Set.of(), "дождь кончился", true, now2);
        }
    }

    private void snow(BoryaEntity who, long now2) {
        boolean onPrepHim;
        Weather.Summary with = who.weather().now2();
        boolean bl = onPrepHim = with.what() == Weather.Precipitation.SNOW && with.where() == Weather.Where.ON_PREP_HIM_LOC;
        if (onPrepHim) {
            SeasonalWork.firstSnow(who, now2);
            if (this.snowWas < 0L || now2 - this.snowWas > 600L) {
                this.snowWait = true;
            }
            this.snowWas = now2;
        }
        if (!this.snowWait) {
            return;
        }
        if (!onPrepHim || !who.said().may(Lines.SNOW, now2)) {
            this.snowWait = false;
            return;
        }
        if (this.may(who, now2)) {
            this.atOnceNow(who, Lines.SNOW, "пошёл снег", now2);
            this.snowWait = false;
        }
    }

    private boolean atOnceNow(BoryaEntity who, Identifier kind, String whySo, long now2) {
        Lines.Phrase f = Lines.aboutIt(kind, (Entity)who, who.met(), who.getEntityWorld().random, this.exists(who));
        if (f.empty()) {
            return false;
        }
        Skit with = new Skit(kind, f, whySo);
        with.you = f.youDat() ? this.you(who) : null;
        this.say2(who, with, now2);
        return true;
    }

    private void look(BoryaEntity who, Identifier kind, Set<String> need, String whySo, boolean alongLook, long now2) {
        Lines.Phrase f = Lines.aboutIt(kind, (Entity)who, who.met(), who.getEntityWorld().random, this.exists(who), need);
        if (f.empty()) {
            return;
        }
        Skit with = new Skit(kind, f, whySo);
        PlayerEntity you = this.you(who);
        Vec3d street = RainTalk.street(who);
        if (alongLook && street != null) {
            with.step2 = Step.STREET;
            with.point = street;
            with.you = f.youDat() ? you : null;
        } else {
            with.step2 = Step.TURNS;
            if (f.youDat() && you != null) {
                with.you = you;
            } else if (street != null) {
                with.point = street;
            } else {
                with.you = you;
            }
        }
        if (!with.existsWhereTo()) {
            this.say2(who, with, now2);
            return;
        }
        with.with = now2;
        this.scene = with;
        this.look2(who, with);
    }

    private void scene(BoryaEntity who, long now2, boolean hid) {
        Skit with = this.scene;
        if (with == null) {
            return;
        }
        Task task2 = who.tasks().current();
        if (task2 instanceof Boom || task2 instanceof Fear || task2 instanceof Foe || task2 instanceof Fallen || who.ordered() || hid || RainTalk.occupiedBed(task2) || who.grumblingOnPrep() != null) {
            this.throwName2(who);
            return;
        }
        long pastTense = now2 - with.with;
        switch (with.step2.ordinal()) {
            case 0: {
                this.look2(who, with);
                if (!(who.eyes().onPrepGoals() && pastTense >= 20L || pastTense >= 40L)) {
                    return;
                }
                if (with.you != null) {
                    with.point = null;
                    with.step2 = Step.TURNS;
                    with.with = now2;
                    this.look2(who, with);
                    return;
                }
                this.sayInScene(who, with, now2);
                break;
            }
            case 1: {
                this.look2(who, with);
                if (!who.eyes().onPrepGoals() && pastTense < 20L) break;
                this.sayInScene(who, with, now2);
                break;
            }
            case 2: {
                if (who.bubble().my(this)) {
                    this.look2(who, with);
                    return;
                }
                this.throwName2(who);
            }
        }
    }

    private void sayInScene(BoryaEntity who, Skit with, long now2) {
        if (who.bubble().say()) {
            if (now2 - with.with > 160L) {
                this.throwName2(who);
            }
            return;
        }
        this.say2(who, with, now2);
    }

    private void look2(BoryaEntity who, Skit with) {
        if (with.step2 == Step.STREET && with.point != null) {
            who.eyes().look2(with.point, false);
        } else if (with.you != null) {
            who.eyes().look2((Entity)with.you);
        } else if (with.point != null) {
            who.eyes().look2(with.point, false);
        }
    }

    private void throwName2(BoryaEntity who) {
        boolean our;
        Skit with = this.scene;
        this.scene = null;
        if (with == null) {
            return;
        }
        boolean bl = our = with.you != null && who.eyes().who2() == with.you || with.point != null && who.eyes().point() == with.point;
        if (our) {
            who.eyes().release2();
        }
    }

    public boolean holdGaze() {
        return this.scene != null && this.scene.existsWhereTo();
    }

    private boolean may(BoryaEntity who, long now2) {
        if (this.scene != null || who.bubble().say() || this.last2 >= 0L && now2 - this.last2 < 80L) {
            return false;
        }
        Water water = who.water();
        if (water.inWater() || water.crumples() || !"НЕТ".equals(water.onPrepShore())) {
            return false;
        }
        Task task2 = who.tasks().current();
        return !(task2 instanceof Boom) && !(task2 instanceof Fear) && !(task2 instanceof Foe) && !(task2 instanceof Fallen) && !(task2 instanceof Tell) && !(task2 instanceof Ashore) && !RainTalk.occupiedBed(task2) && who.grumblingOnPrep() == null;
    }

    private static boolean occupiedBed(Task task2) {
        Sleep sleep;
        return task2 instanceof BedCarry || task2 instanceof Sleep && (sleep = (Sleep)task2).occupiedBed();
    }

    private void say2(BoryaEntity who, Skit with, long now2) {
        Lines.Phrase f = with.f;
        who.bubble().say2(f, this);
        who.said().willSay(with.kind, now2);
        who.met().met(with.kind);
        this.say = f;
        this.piece3 = -1;
        this.gaze = Integer.MIN_VALUE;
        this.last2 = now2;
        this.story.add(with.kind);
        this.lastPhrase = f;
        this.lookOnPrepPoint = with.you == null ? with.point : null;
        this.lookOnPrepYouDat = with.you;
        if (with.existsWhereTo()) {
            with.step2 = Step.SAY;
            with.with = now2;
            this.scene = with;
            this.look2(who, with);
        }
        who.diary().write(now2, f.youDat() ? "сказал игроку" : ABOUT_IT_WEATHER, "«" + f.text() + "»", "", 1, who.ordered() ? "приказ человека" : who.tasks().now(), with.whySo);
        McFriend.LOGGER.info("Боря: погода — «{}» ({}, {}; глядя {})", new Object[]{f.text(), with.kind.getPath(), with.whySo, with.you != null ? "на тебя" : (with.point != null ? "на улицу" : "как есть")});
    }

    private Set<String> exists(BoryaEntity who) {
        Weather.Roof than;
        BlockPos furnace;
        HashSet<String> exists = new HashSet<String>();
        ServerWorld world3 = (ServerWorld)who.getEntityWorld();
        if (who.water().levelN() == 0 && !who.water().inWater()) {
            exists.add("сухой");
        } else {
            exists.add("мокрый");
        }
        PlayerEntity you = this.you(who);
        if (you != null && (world3.hasRain(you.getBlockPos()) || world3.hasRain(new BlockPos((double)you.getX(), (double)you.getBoundingBox().maxY, (double)you.getZ())))) {
            exists.add("ты под дождём");
        }
        if (!Shelter.home2(who)) {
            exists.add("не дома");
        }
        if ((furnace = Shelter.furnaceHome(who)) != null) {
            exists.add("есть печка");
            BlockState block = world3.getBlockState(furnace);
            if (block.contains((Property)Properties.LIT) && ((Boolean)block.get((Property)Properties.LIT)).booleanValue()) {
                exists.add("печка горит");
            }
        }
        if ((than = who.weather().now2().than()) == Weather.Roof.LEAF) {
            exists.add("под деревом");
        } else if (than == Weather.Roof.ROOF || than == Weather.Roof.WATER) {
            exists.add("не под деревом");
        }
        return exists;
    }

    private PlayerEntity you(BoryaEntity who) {
        return who.getEntityWorld().getClosestPlayer(who.getX(), who.getY(), who.getZ(), 16.0, who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2) && who2.isAlive());
    }

    private int acrossPrep(BoryaEntity who) {
        return 2400 + who.getEntityWorld().random.nextInt(1201);
    }

    static Vec3d street(BoryaEntity who) {
        ServerWorld world3 = (ServerWorld)who.getEntityWorld();
        Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        BlockPos feet = who.getBlockPos();
        if (!Shelter.underRoof(world3, feet)) {
            return eye2.add(Vec3d.fromPolar((float)-45.0f, (float)who.getHeadYaw()).multiply(6.0));
        }
        ArrayList<BlockPos> opens2 = new ArrayList<BlockPos>();
        for (int dx = -8; dx <= 8; ++dx) {
            for (int dz = -8; dz <= 8; ++dz) {
                int z;
                int x;
                if (dx == 0 && dz == 0 || world3.getTopY(Heightmap.Type.MOTION_BLOCKING, x = feet.getX() + dx, z = feet.getZ() + dz) > feet.getY() + 1) continue;
                opens2.add(new BlockPos(x, feet.getY(), z));
            }
        }
        opens2.sort(Comparator.comparingDouble(toward -> toward.getSquaredDistance((Vec3i)feet)));
        for (BlockPos toward2 : opens2) {
            Vec3d goals2 = new Vec3d((double)toward2.getX() + 0.5, eye2.y, (double)toward2.getZ() + 0.5);
            BlockHitResult hit = world3.raycast(new RaycastContext(eye2, goals2, RaycastContext.ShapeType.VISUAL, RaycastContext.FluidHandling.NONE, (Entity)who));
            if (hit.getType() != HitResult.Type.MISS) continue;
            return goals2.add(goals2.subtract(eye2).normalize().multiply(2.0));
        }
        return null;
    }

    private void reset2(BoryaEntity who, long now2) {
        who.said().forgets();
        this.last2 = -1L;
        this.beganReady = false;
        this.beganWaitWith = -1L;
        this.driedSaid = false;
        this.nowhereSaid = false;
        this.snowWait = this.snowWas >= 0L;
        this.waitsOutWith = now2 + 100L;
        this.nowhereWith = now2 + 100L;
        McFriend.LOGGER.info("Боря: молчание сброшено — из окна");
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
            this.gaze = faceSkin;
            if (faceSkin != 0) {
                float seconds = this.say.hold(now2);
                if (who.eyes().anticNow() == faceSkin) {
                    who.eyes().extend(faceSkin, seconds);
                } else {
                    who.eyes().antic(faceSkin, seconds);
                }
            }
        }
    }

    public List<Identifier> story() {
        return this.story;
    }

    public Vec3d streetNow() {
        Skit with = this.scene;
        if (with == null) {
            return null;
        }
        return with.step2 == Step.STREET || with.you == null ? with.point : null;
    }

    public Lines.Phrase lastPhrase() {
        return this.lastPhrase;
    }

    public Vec3d lookOnPrepPoint() {
        return this.lookOnPrepPoint;
    }

    public PlayerEntity lookOnPrepYouDat() {
        return this.lookOnPrepYouDat;
    }

    static {
        Diary.category2(ABOUT_IT_WEATHER, Diary.Category.IMPRESSIONS);
        RESET = new AtomicInteger();
    }

    private static final class Skit {
        final Identifier kind;
        final Lines.Phrase f;
        final String whySo;
        Step step2;
        long with;
        Vec3d point;
        PlayerEntity you;

        Skit(Identifier kind, Lines.Phrase f, String whySo) {
            this.kind = kind;
            this.f = f;
            this.whySo = whySo;
        }

        boolean existsWhereTo() {
            return this.point != null || this.you != null;
        }
    }

    private static enum Step {
        STREET,
        TURNS,
        SAY;

    }
}

