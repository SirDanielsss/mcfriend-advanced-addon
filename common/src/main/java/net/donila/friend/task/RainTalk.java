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
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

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
    private static final AtomicInteger RESET = new AtomicInteger();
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
    private RainTalk.Skit scene;
    private Vec3 lookOnPrepPoint;
    private Player lookOnPrepYouDat;
    private long last2 = -1L;
    private Lines.Phrase say;
    private int piece3 = -1;
    private int gaze = Integer.MIN_VALUE;
    private final List<ResourceLocation> story = new ArrayList<>();
    private Lines.Phrase lastPhrase;

    public static void reset() {
        RESET.incrementAndGet();
    }

    public void tick(BoryaEntity who) {
        if (who.level() instanceof ServerLevel world3) {
            long var9 = world3.getGameTime();
            if (this.withThrow != RESET.get()) {
                this.withThrow = RESET.get();
                this.reset2(who, var9);
            }

            this.faceSkinAlongPiece(who);
            if (who.bubble().my(this)) {
                this.last2 = var9;
            }

            Weather weather = who.weather();
            boolean outside = weather.outsideRain() && !weather.stormImposed();
            boolean onPrepHim = outside && weather.now2().where() == Weather.Where.ON_PREP_HIM_LOC;
            boolean hid = who.tasks().current() instanceof Hide;
            if (outside) {
                if (!this.rain || var9 - this.rainWas > 600L) {
                    this.newRain();
                }

                this.rain = true;
                this.rainWas = var9;
            } else if (this.rain && !world3.isRaining()) {
                this.rain = false;
                this.ended(who, var9);
            }

            this.scene(who, var9, hid);
            if (this.rain) {
                this.beganAndRun(who, var9, onPrepHim, hid);
                this.ranTo(who, var9);
                this.dried(who, var9, hid);
                this.waitsOut(who, var9, hid);
                this.nowhere(who, var9, onPrepHim, hid);
            } else {
                this.end(who, var9);
            }

            this.snow(who, var9);
            this.hid = hid;
        }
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

        if (hid && !this.runWillSay && who.said().may(Lines.RAIN_RUN, now2)) {
            Shelter.Place m = who.sheltered2().place3();
            if (m != null && Math.sqrt(who.blockPosition().distSqr(m.where())) > 5.0 && this.may(who, now2)) {
                this.runWillSay = this.atOnceNow(who, Lines.RAIN_RUN, "бежит в укрытие: " + m.word(), now2);
            }
        }
    }

    void hid2(BoryaEntity who, Shelter.Kind kind) {
        this.ranToTo = kind;
        this.ranToWhen = who.level().getGameTime();
    }

    private void ranTo(BoryaEntity who, long now2) {
        if (this.ranToTo != null) {
            if (now2 - this.ranToWhen > 160L) {
                this.ranToTo = null;
            } else if (this.may(who, now2)) {
                boolean home = this.ranToTo == Shelter.Kind.HOME || this.ranToTo == Shelter.Kind.HOME_BY_FURNACE;
                ResourceLocation kind = home ? Lines.RAIN_HOME : Lines.RAIN_SHELTERED;
                if (who.said().may(kind, now2)) {
                    this.look(who, kind, Set.of(), "спрятался: " + this.ranToTo.word2, false, now2);
                }

                this.ranToTo = null;
                this.waitsOutWith = now2 + this.acrossPrep(who);
            }
        }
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

        if (this.driedWaitWith >= 0L) {
            if (now2 - this.driedWaitWith <= 400L && who.weather().inDryByRain()) {
                if (this.may(who, now2)) {
                    ResourceLocation kind = Shelter.home2(who) ? Lines.RAIN_HOME : Lines.RAIN_SHELTERED;
                    this.look(who, kind, Set.of("сухой"), "высох в укрытии", false, now2);
                    this.driedSaid = true;
                    this.driedWaitWith = -1L;
                }
            } else {
                this.driedWaitWith = -1L;
            }
        }
    }

    private void waitsOut(BoryaEntity who, long now2, boolean hid) {
        if (who.weather().inDryByRain() && !hid) {
            if (this.waitsOutWith < 0L) {
                this.waitsOutWith = now2 + this.acrossPrep(who);
            } else {
                if (now2 >= this.waitsOutWith && this.may(who, now2) && who.said().may(Lines.RAIN_WAIT, now2)) {
                    this.look(who, Lines.RAIN_WAIT, Set.of(), "пережидает дождь", false, now2);
                    this.waitsOutWith = now2 + this.acrossPrep(who);
                }
            }
        }
    }

    private void nowhere(BoryaEntity who, long now2, boolean onPrepHim, boolean hid) {
        if (onPrepHim && !hid && who.sheltered2().no()) {
            boolean timeTo = !this.nowhereSaid || now2 >= this.nowhereWith;
            if (timeTo && this.may(who, now2) && who.said().may(Lines.RAIN_NOWHERE, now2)) {
                this.atOnceNow(who, Lines.RAIN_NOWHERE, "укрытия нет", now2);
                this.nowhereSaid = true;
                this.nowhereWith = now2 + this.acrossPrep(who);
            }
        }
    }

    private void ended(BoryaEntity who, long now2) {
        this.ranToTo = null;
        this.driedWaitWith = -1L;
        if (this.scene != null && this.scene.step2 != RainTalk.Step.SAY) {
            this.throwName2(who);
        }

        if (who.said().may(Lines.RAIN_ENDED, now2)) {
            this.endWaitWith = now2;
        }
    }

    private void end(BoryaEntity who, long now2) {
        if (this.endWaitWith >= 0L) {
            if (now2 - this.endWaitWith > 160L) {
                this.endWaitWith = -1L;
            } else {
                if (this.may(who, now2)) {
                    this.endWaitWith = -1L;
                    this.look(who, Lines.RAIN_ENDED, Set.of(), "дождь кончился", true, now2);
                }
            }
        }
    }

    private void snow(BoryaEntity who, long now2) {
        Weather.Summary with = who.weather().now2();
        boolean onPrepHim = with.what() == Weather.Precipitation.SNOW && with.where() == Weather.Where.ON_PREP_HIM_LOC;
        if (onPrepHim) {
            SeasonalWork.firstSnow(who, now2);
            if (this.snowWas < 0L || now2 - this.snowWas > 600L) {
                this.snowWait = true;
            }

            this.snowWas = now2;
        }

        if (this.snowWait) {
            if (onPrepHim && who.said().may(Lines.SNOW, now2)) {
                if (this.may(who, now2)) {
                    this.atOnceNow(who, Lines.SNOW, "пошёл снег", now2);
                    this.snowWait = false;
                }
            } else {
                this.snowWait = false;
            }
        }
    }

    private boolean atOnceNow(BoryaEntity who, ResourceLocation kind, String whySo, long now2) {
        Lines.Phrase f = Lines.aboutIt(kind, who, who.met(), who.getRandom(), this.exists(who));
        if (f.empty()) {
            return false;
        }

        RainTalk.Skit with = new RainTalk.Skit(kind, f, whySo);
        with.you = f.youDat() ? this.you(who) : null;
        this.say2(who, with, now2);
        return true;
    }

    private void look(BoryaEntity who, ResourceLocation kind, Set<String> need, String whySo, boolean alongLook, long now2) {
        Lines.Phrase f = Lines.aboutIt(kind, who, who.met(), who.getRandom(), this.exists(who), need);
        if (!f.empty()) {
            RainTalk.Skit with = new RainTalk.Skit(kind, f, whySo);
            Player you = this.you(who);
            Vec3 street = street(who);
            if (alongLook && street != null) {
                with.step2 = RainTalk.Step.STREET;
                with.point = street;
                with.you = f.youDat() ? you : null;
            } else {
                with.step2 = RainTalk.Step.TURNS;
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
            } else {
                with.with = now2;
                this.scene = with;
                this.look2(who, with);
            }
        }
    }

    private void scene(BoryaEntity who, long now2, boolean hid) {
        RainTalk.Skit with = this.scene;
        if (with != null) {
            Task task2 = who.tasks().current();
            if (!(task2 instanceof Boom)
                && !(task2 instanceof Fear)
                && !(task2 instanceof Foe)
                && !(task2 instanceof Fallen)
                && !who.ordered()
                && !hid
                && !occupiedBed(task2)
                && who.grumblingOnPrep() == null) {
                long pastTense = now2 - with.with;
                switch (with.step2) {
                    case STREET:
                        this.look2(who, with);
                        if ((!who.eyes().onPrepGoals() || pastTense < 20L) && pastTense < 40L) {
                            return;
                        }

                        if (with.you != null) {
                            with.point = null;
                            with.step2 = RainTalk.Step.TURNS;
                            with.with = now2;
                            this.look2(who, with);
                            return;
                        }

                        this.sayInScene(who, with, now2);
                        break;
                    case TURNS:
                        this.look2(who, with);
                        if (who.eyes().onPrepGoals() || pastTense >= 20L) {
                            this.sayInScene(who, with, now2);
                        }
                        break;
                    case SAY:
                        if (who.bubble().my(this)) {
                            this.look2(who, with);
                            return;
                        }

                        this.throwName2(who);
                }
            } else {
                this.throwName2(who);
            }
        }
    }

    private void sayInScene(BoryaEntity who, RainTalk.Skit with, long now2) {
        if (who.bubble().say()) {
            if (now2 - with.with > 160L) {
                this.throwName2(who);
            }
        } else {
            this.say2(who, with, now2);
        }
    }

    private void look2(BoryaEntity who, RainTalk.Skit with) {
        if (with.step2 == RainTalk.Step.STREET && with.point != null) {
            who.eyes().look2(with.point, false);
        } else if (with.you != null) {
            who.eyes().look2(with.you);
        } else if (with.point != null) {
            who.eyes().look2(with.point, false);
        }
    }

    private void throwName2(BoryaEntity who) {
        RainTalk.Skit with = this.scene;
        this.scene = null;
        if (with != null) {
            boolean our = with.you != null && who.eyes().who2() == with.you || with.point != null && who.eyes().point() == with.point;
            if (our) {
                who.eyes().release2();
            }
        }
    }

    public boolean holdGaze() {
        return this.scene != null && this.scene.existsWhereTo();
    }

    private boolean may(BoryaEntity who, long now2) {
        if (this.scene == null && !who.bubble().say() && (this.last2 < 0L || now2 - this.last2 >= 80L)) {
            Water water = who.water();
            if (!water.inWater() && !water.crumples() && "НЕТ".equals(water.onPrepShore())) {
                Task task2 = who.tasks().current();
                return !(task2 instanceof Boom)
                    && !(task2 instanceof Fear)
                    && !(task2 instanceof Foe)
                    && !(task2 instanceof Fallen)
                    && !(task2 instanceof Tell)
                    && !(task2 instanceof Ashore)
                    && !occupiedBed(task2)
                    && who.grumblingOnPrep() == null;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private static boolean occupiedBed(Task task2) {
        return task2 instanceof BedCarry || task2 instanceof Sleep sleep && sleep.occupiedBed();
    }

    private void say2(BoryaEntity who, RainTalk.Skit with, long now2) {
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
            with.step2 = RainTalk.Step.SAY;
            with.with = now2;
            this.scene = with;
            this.look2(who, with);
        }

        who.diary()
            .write(
                now2,
                f.youDat() ? "сказал игроку" : "сказал про погоду",
                "«" + f.text() + "»",
                "",
                1,
                who.ordered() ? "приказ человека" : who.tasks().now(),
                with.whySo
            );
        McFriend.LOGGER
            .info(
                "Боря: погода — «{}» ({}, {}; глядя {})",
                new Object[]{f.text(), with.kind.getPath(), with.whySo, with.you != null ? "на тебя" : (with.point != null ? "на улицу" : "как есть")}
            );
    }

    private Set<String> exists(BoryaEntity who) {
        Set<String> exists = new HashSet<>();
        ServerLevel world3 = (ServerLevel)who.level();
        if (who.water().levelN() == 0 && !who.water().inWater()) {
            exists.add("сухой");
        } else {
            exists.add("мокрый");
        }

        Player you = this.you(who);
        if (you != null && (world3.isRainingAt(you.blockPosition()) || world3.isRainingAt(BlockPos.containing(you.getX(), you.getBoundingBox().maxY, you.getZ())))) {
            exists.add("ты под дождём");
        }

        if (!Shelter.home2(who)) {
            exists.add("не дома");
        }

        BlockPos furnace = Shelter.furnaceHome(who);
        if (furnace != null) {
            exists.add("есть печка");
            BlockState block = world3.getBlockState(furnace);
            if (block.hasProperty(BlockStateProperties.LIT) && (Boolean)block.getValue(BlockStateProperties.LIT)) {
                exists.add("печка горит");
            }
        }

        Weather.Roof than = who.weather().now2().than();
        if (than == Weather.Roof.LEAF) {
            exists.add("под деревом");
        } else if (than == Weather.Roof.ROOF || than == Weather.Roof.WATER) {
            exists.add("не под деревом");
        }

        return exists;
    }

    private Player you(BoryaEntity who) {
        return who.level().getNearestPlayer(who.getX(), who.getY(), who.getZ(), 16.0, who2 -> EntitySelector.NO_SPECTATORS.test(who2) && who2.isAlive());
    }

    private int acrossPrep(BoryaEntity who) {
        return 2400 + who.getRandom().nextInt(1201);
    }

    static Vec3 street(BoryaEntity who) {
        ServerLevel world3 = (ServerLevel)who.level();
        Vec3 eye2 = who.getEyePosition();
        BlockPos feet = who.blockPosition();
        if (!Shelter.underRoof(world3, feet)) {
            return eye2.add(Vec3.directionFromRotation(-45.0F, who.getYHeadRot()).scale(6.0));
        }

        List<BlockPos> opens2 = new ArrayList<>();

        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                if (dx != 0 || dz != 0) {
                    int x = feet.getX() + dx;
                    int z = feet.getZ() + dz;
                    if (world3.getHeight(Types.MOTION_BLOCKING, x, z) <= feet.getY() + 1) {
                        opens2.add(new BlockPos(x, feet.getY(), z));
                    }
                }
            }
        }

        opens2.sort(Comparator.comparingDouble(kx -> kx.distSqr(feet)));

        for (BlockPos toward : opens2) {
            Vec3 goals2 = new Vec3(toward.getX() + 0.5, eye2.y, toward.getZ() + 0.5);
            HitResult hit = world3.clip(new ClipContext(eye2, goals2, Block.VISUAL, Fluid.NONE, who));
            if (hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS) {
                return goals2.add(goals2.subtract(eye2).normalize().scale(2.0));
            }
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
        if (this.say != null) {
            if (who.bubble().whose() != this) {
                this.say = null;
            } else {
                int now2 = who.bubble().piece3();
                if (now2 >= 0 && now2 != this.piece3) {
                    this.piece3 = now2;
                    if (now2 < this.say.piece2().size() && this.say.piece2().get(now2).blink2()) {
                        who.eyes().blinkNow();
                    }

                    int faceSkin = this.say.gazePiece(now2);
                    if (faceSkin != this.gaze) {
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
            }
        }
    }

    public List<ResourceLocation> story() {
        return this.story;
    }

    public Vec3 streetNow() {
        RainTalk.Skit with = this.scene;
        if (with == null) {
            return null;
        } else {
            return with.step2 != RainTalk.Step.STREET && with.you != null ? null : with.point;
        }
    }

    public Lines.Phrase lastPhrase() {
        return this.lastPhrase;
    }

    public Vec3 lookOnPrepPoint() {
        return this.lookOnPrepPoint;
    }

    public Player lookOnPrepYouDat() {
        return this.lookOnPrepYouDat;
    }

    static {
        Diary.category2("сказал про погоду", Diary.Category.IMPRESSIONS);
    }

    private static final class Skit {
        final ResourceLocation kind;
        final Lines.Phrase f;
        final String whySo;
        RainTalk.Step step2;
        long with;
        Vec3 point;
        Player you;

        Skit(ResourceLocation kind, Lines.Phrase f, String whySo) {
            this.kind = kind;
            this.f = f;
            this.whySo = whySo;
        }

        boolean existsWhereTo() {
            return this.point != null || this.you != null;
        }
    }

    private enum Step {
        STREET,
        TURNS,
        SAY;
    }
}
