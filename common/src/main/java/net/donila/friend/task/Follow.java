package net.donila.friend.task;

import net.donila.friend.module.AdAstraConditions;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.Appearance;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Terrain;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.wood.Request;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

final class Follow implements Task {
    static final int RANK = 10;
    static final int INNER = 2;
    static final int OUTER = 4;
    static final double CLOSE = 4.5;
    static final double REAIM = 3.0;
    static final int CHECK = 10;
    static final int GIVE_UP = 1200;
    static final double MINUTE_NEAREST = 30.0;
    static final int REST = 40;
    static final int NOT_STEPPED_TO = 3;
    static final int REST_LONG = 200;
    static final int DOWN = 4;
    static final int UP = 3;
    static final int ALONG_LOOK_OFF_FROM = 100;
    static final int ALONG_LOOK_TO = 240;
    static final int LOOK_OFF_FROM = 30;
    static final int LOOK_TO = 60;
    static final int NOTICED = 40;
    static final double RUN_FAR = 6.0;
    static final int WATCHED_UNTIL = 20;
    static final double LAGGED_FAR = 20.0;
    static final int LAGGED_TICK = 60;
    static final long LAGGED_REMEMBERS = 6000L;
    static final double YOU_GO = 0.5;
    static final int YOU_WENT_RECENTLY = 20;
    static final int LOOK = 20;
    static final int NOT_WILL_REACH_TICK = 300;
    static final double NOT_WILL_REACH_SHIFT = 3.0;
    static final int NOT_WILL_REACH_LOOK = 20;
    private long notWillReachWith = -1L;
    private Vec3 notWillReachWhere;
    private boolean notWillReachSurely;
    private boolean byYourFeet;
    private Player player;

    public Player boatCompanion() {
        return this.player;
    }
    private boolean caughtUp;
    private BlockPos aim;
    private Vec3 aimedFrom;
    private int trip = -1;
    private int walked;
    private double minuteFar = -1.0;
    private int rest;
    private int notSteppedTo;
    private int nextCheck;
    private final Survey inspects = new Survey();
    private int alongLook;
    private int lookTo;
    private boolean onPrepGazeWillSay;
    private boolean walking;
    private long laggedWith = -1L;
    private Vec3 youWas;
    private int youWentTick = -1000;
    private Vec3 lookWhereTo;
    private int lookTo2;
    static final double LEASH_FIRST_BOTTOM = 16.0;
    static final double LEASH_TRAINING = 8.0;
    static final long RELEASE_TICK = 600L;
    static final double RELEASE_FAR = 32.0;
    static final int RELEASE_DOWN = 5;
    private boolean asked3;
    private int askedTick = -1000;
    static final double TUNNEL_FAR = 16.0;
    static final double GO_ON_PREP_HIM = 2.0;
    static final int AHEAD = 3;
    static final int TUNNEL_RING_SHAPE = 3;
    static final double TUNNEL_NEAREST = 3.5;
    static final int GO_ON_PREP_HIM_STEP = 2;
    static final int ASIDE_FAR = 4;
    static final int FROM_THE_SIDE_LONG = 60;
    private BlockPos fromTheSide;
    private int fromTheSideTo;
    private Vec3 youWasInTunnel;
    private int youWasTick;
    private int backTo;
    private int backIn;
    private final LongArrayList youBreaks2 = new LongArrayList();
    static final int DIG_BREAKS = 3;
    static final int DIG_BEHIND = 200;
    static final double WIDTH_NEAREST = 7.0;
    static final int WIDTH_OFF_FROM = 4;
    static final int WIDTH_TO = 6;
    private boolean underGround;
    private int aheadTo;
    private boolean youOnPrepWater;
    private boolean saw2 = true;
    private int sawCheck = -1000;
    static final int SAW_TIME_N_IN = 10;
    private long notNearbyWith = -1L;
    private BlockPos pillarWas;
    private int nextLook;

    static boolean onPrepMove(BoryaEntity who) {
        return who.tasks().current() instanceof Follow task2 && !task2.caughtUp && (task2.walking && task2.mine(who) || who.tickCount - task2.youWentTick <= 20);
    }

    static boolean standsWithYou(BoryaEntity who) {
        return who.tasks().current() instanceof Follow task2 && !task2.caughtUp && !onPrepMove(who);
    }

    static boolean selfStands(BoryaEntity who) {
        return who.tasks().current() instanceof Follow task2 && !task2.caughtUp && (!task2.walking || !task2.mine(who));
    }

    @Override
    public String name() {
        return "ходить за мной";
    }

    @Override
    public int rank() {
        return 10;
    }

    boolean standsNearby(BoryaEntity who) {
        if (this.leadInTunnel(who)) {
            return false;
        } else {
            return !this.walking && !this.caughtUp ? true : !this.caughtUp && this.player != null && who.distanceTo(this.player) <= 4.5;
        }
    }

    @Override
    public String doing() {
        if (this.rest > 0) {
            return "пережидает";
        } else if (this.caughtUp) {
            return "догоняет тебя";
        } else {
            return this.walking ? "идёт за тобой" : "рядом";
        }
    }

    private boolean behindByYou(BoryaEntity who) {
        if (who.switched("ходить за мной")) {
            return true;
        }

        if (who.inPathHome()) {
            return false;
        }

        if (this.inTunnel(who) && !firewoodAlongRequestWord(who) && !(who.tasks().current() instanceof DigsStone)) {
            return true;
        }

        if (who.tickCount - this.askedTick >= 20) {
            this.askedTick = who.tickCount;
            this.asked3 = Tiredness.rested(who) && !Sleep.existsWhereLieDown(who);
        }

        return this.asked3;
    }

    private static boolean firewoodAlongRequestWord(BoryaEntity who) {
        Request r2 = who.firewood();
        return r2 != null && (r2.go2() || Wood.givingNow(who));
    }

    private boolean inTunnel(BoryaEntity who) {
        return this.player != null && who.cramped() && who.distanceTo(this.player) <= 16.0;
    }

    public boolean leadInTunnel(BoryaEntity who) {
        return who.tickCount < this.aheadTo && this.walking;
    }

    private boolean aheadInTunnel(BoryaEntity who) {
        if (!this.inTunnel(who)) {
            this.youWasInTunnel = null;
            this.aheadTo = 0;
            this.fromTheSide = null;
            return false;
        }

        boolean leads = who.tickCount < this.aheadTo && this.walking && this.mine(who);
        Vec3 you = this.player.position();
        if (this.youWasInTunnel != null && who.tickCount - this.youWasTick < 5) {
            return leads;
        }

        Vec3 wasThere = this.youWasInTunnel;
        this.youWasInTunnel = you;
        this.youWasTick = who.tickCount;
        if (wasThere != null && (!this.walking || leads)) {
            if (!leads || this.fromTheSide == null) {
                Vec3 towardHim = who.position().subtract(you).multiply(1.0, 0.0, 1.0);
                Vec3 step2 = you.subtract(wasThere).multiply(1.0, 0.0, 1.0);
                boolean GO = step2.length() >= 0.2;
                boolean offFromHim = GO && towardHim.length() > 0.001 && step2.normalize().dot(towardHim.normalize()) < -0.3;
                if (!leads || GO && !offFromHim) {
                    if (!GO || step2.dot(towardHim) <= 0.0 || towardHim.length() > 4.5) {
                        return leads;
                    }

                    if (leads && this.aim != null && who.position().distanceTo(Vec3.atBottomCenterOf(this.aim)) > 1.5) {
                        this.aheadTo = who.tickCount + 40;
                        return true;
                    }

                    double growth = who.getBbHeight();
                    BlockPos your2 = AlongTunnel.cell(who.level(), this.player.blockPosition(), growth);
                    BlockPos HIS = AlongTunnel.cell(who.level(), who.blockPosition(), growth);
                    AlongTunnel road = your2 != null && HIS != null ? AlongTunnel.offFrom(who.level(), your2, HIS, growth) : null;
                    int toHim = road == null ? -1 : road.step2(HIS);
                    if (toHim >= 0 && toHim <= (leads ? 3 : 2)) {
                        List<BlockPos> path = road.pathPast(step2);
                        int he = path.indexOf(HIS);
                        if (he >= 0 && he < path.size() - 1) {
                            BlockPos fromTheSide = road.fromTheSide(path, he, 4);
                            BlockPos goals2 = fromTheSide != null ? fromTheSide : path.get(Math.min(he + 3, path.size() - 1));
                            if (fromTheSide != null) {
                                McFriend.LOGGER.info("Боря: в тоннеле ты идёшь на меня — отхожу в сторону, {}, пропущу тебя", fromTheSide.toShortString());
                            } else if (!leads) {
                                McFriend.LOGGER.info("Боря: в тоннеле ты идёшь на меня — иду к выходу первым, {}", goals2.toShortString());
                            }

                            who.hurry(false);
                            who.sendTo(goals2);
                            this.aim = goals2;
                            this.aimedFrom = you;
                            this.trip = who.trip();
                            this.walking = true;
                            this.walked = 0;
                            this.minuteFar = this.player != null ? who.distanceTo(this.player) : -1.0;
                            this.nextCheck = who.tickCount + 10;
                            this.aheadTo = who.tickCount + 40;
                            this.fromTheSide = fromTheSide;
                            this.fromTheSideTo = who.tickCount + 60;
                            return true;
                        } else {
                            if (leads) {
                                who.stop();
                                this.walking = false;
                            }

                            this.aheadTo = 0;
                            return false;
                        }
                    } else {
                        return leads;
                    }
                } else {
                    McFriend.LOGGER.info("Боря: в тоннеле ты встал — встал и я");
                    who.stop();
                    this.walking = false;
                    this.aheadTo = 0;
                    return false;
                }
            } else if (who.position().distanceTo(Vec3.atBottomCenterOf(this.fromTheSide)) > 0.7 && who.tickCount < this.fromTheSideTo) {
                this.aheadTo = who.tickCount + 40;
                return true;
            } else {
                McFriend.LOGGER.info("Боря: в тоннеле встал сбоку, {} — пропускаю тебя", this.fromTheSide.toShortString());
                this.fromTheSide = null;
                who.stop();
                this.walking = false;
                this.aheadTo = 0;
                return false;
            }
        } else {
            return leads;
        }
    }

    private boolean eyeInTunnel(BoryaEntity who) {
        if (this.inTunnel(who) && !this.walking) {
            long world3 = who.level().getGameTime();

            while (who.ears().take2(world3, z2 -> z2.who2() == this.player && z2.thisName(GameEvent.BLOCK_DESTROY) && z2.where().distanceTo(who.getEyePosition()) <= 8.0) != null) {
                this.youBreaks2.add(world3);
            }

            while (!this.youBreaks2.isEmpty() && world3 - this.youBreaks2.getLong(0) > 200L) {
                this.youBreaks2.removeLong(0);
            }

            if (this.youBreaks2.size() >= 3) {
                who.crouch(true);
            } else if (this.youBreaks2.isEmpty()) {
                who.crouch(false);
            }

            int now2 = who.tickCount;
            if (this.backIn == 0) {
                this.backIn = now2 + this.between(who, 60, 120);
            }

            if (now2 >= this.backIn) {
                Vec3 offFromYouDat = who.position().subtract(this.player.position()).multiply(1.0, 0.0, 1.0);
                if (offFromYouDat.length() > 0.001) {
                    who.eyes().look2(who.getEyePosition().add(offFromYouDat.normalize().scale(8.0)), false);
                    this.backTo = now2 + this.between(who, 25, 40);
                }

                this.backIn = now2 + this.between(who, 80, 140);
            }

            return now2 < this.backTo;
        } else {
            return false;
        }
    }

    @Override
    public boolean claims(BoryaEntity who) {
        this.look(who);
        if (this.player == null || who.refusesHelp(this.player)) {
            return false;
        }

        if (who.mine().cannotBehindByYou()) {
            return false;
        }

        if (who.inPathHome()) {
            return false;
        }

        if (!who.switched("ходить за мной") && Wood.givingNow(who)) {
            return false;
        }

        if (who.ownMine().inTrip()) {
            return false;
        }

        if (this.behindByYou(who)) {
            if (Blocks.digNearbyWithYou(who) && !Blocks.youLeave(who)) {
                return false;
            } else if ((!DigsStone.digNearbyWithYou(who) || DigsStone.youLeave(who))
                && !who.stockTree().doesNearby()
                && (!MakesThings.makesNearbyWithYou(who) || MakesThings.youLeave(who))) {
                return Hide.withByYouHid(who) ? false : !Sleep.timeToSleep(who);
            } else {
                return false;
            }
        } else if (!Blocks.youLeave(who) && !DigsStone.youLeave(who)) {
            Task now2 = who.tasks().current();
            double LEASH = who.mine().met(who)
                ? 4.5
                : (this.underGround ? 7.0 : (who.mine().self().trainingNights(who) ? 8.0 : (Appearance.firstBottom(who.level()) ? 16.0 : 32.0)));
            return (now2 == null || now2 instanceof NothingToDo)
                && !who.byHome()
                && who.distanceTo(this.player) > LEASH
                && !who.weather().inSheltered()
                && (!who.weather().inDryByRain() || !who.level().isRainingAt(this.player.blockPosition().above()))
                && !Sleep.timeToSleep(who)
                && !who.stockBlock().holdThere(who.level().getGameTime())
                && !who.grove().hold2(who.level().getGameTime());
        } else {
            return !Sleep.timeToSleep(who);
        }
    }

    @Override
    public void begin(BoryaEntity who) {
        this.aim = null;
        this.aimedFrom = null;
        this.trip = -1;
        this.walked = 0;
        this.minuteFar = -1.0;
        this.rest = 0;
        this.notSteppedTo = 0;
        this.nextCheck = 0;
        this.walking = false;
        this.notWillReachWith = -1L;
        this.notWillReachSurely = false;
        this.notNearbyWith = -1L;
        this.byYourFeet = false;
        this.caughtUp = !this.behindByYou(who);
        this.alongLook = 0;
        this.lookTo = 0;
        this.laggedWith = -1L;
        this.lookWhereTo = null;
        if (this.caughtUp) {
            McFriend.LOGGER.info("Боря: догоняю тебя — ты в {} бл", String.format("%.0f", who.distanceTo(this.player)));
        } else {
            McFriend.LOGGER.info("Боря: иду за тобой");
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        if (this.player == null || who.refusesHelp(this.player) || who.mine().cannotBehindByYou()) {
            return true;
        } else if (this.behindByYou(who)) {
            return Sleep.timeToSleep(who)
                || who.stockBlock().mayNearby()
                || who.stockTree().stoneNearby()
                || who.stockTree().doesNearby()
                || Hide.withByYouHid(who);
        } else {
            return this.swimWithYou(who) && !Sleep.timeToSleep(who)
                ? false
                : !this.caughtUp || who.distanceTo(this.player) <= (this.underGround && !this.inTunnel(who) ? 7.0 : 4.5) || Sleep.timeToSleep(who);
        }
    }

    private boolean swimWithYou(BoryaEntity who) {
        return this.youOnPrepWater && wet3(who) && !Tiredness.tired(who);
    }

    private static boolean wet3(BoryaEntity who) {
        return who.isInWater() || Terrain.wet(who.level(), who.blockPosition()) || Terrain.wet(who.level(), who.blockPosition().below());
    }

    private BlockPos waterAboveByYou(BoryaEntity who) {
        BlockPos feet = this.player.blockPosition();

        for (BlockPos water : List.of(feet, feet.below())) {
            if (Terrain.wet(who.level(), water)) {
                BlockPos top = water;

                while (Terrain.wet(who.level(), top.above())) {
                    top = top.above();
                }

                return top;
            }
        }

        return null;
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.mine(who)) {
            who.stop();
        }

        who.hurry(false);
        who.caughtUp(false);
        who.swimming(false);
        who.building3(false);
        this.inspects.reset(who);
        Gaze.release2(who, this.player);
        Gaze.release2(who, this.lookWhereTo);
        this.lookWhereTo = null;
        this.aim = null;
        this.aimedFrom = null;
        this.trip = -1;
        this.walking = false;
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.player != null && this.player.level() != who.level()) {
            McFriend.LOGGER.info("Боря: ты в другом мире — к тебе не иду");
            this.player = null;
            this.nextLook = who.tickCount;
        }

        this.look(who);
        if (this.player != null) {
            if (!AdAstraConditions.breathable(who.level(), BlockPos.containing(
                    this.player.getX(), this.player.getEyeY(), this.player.getZ()))) {
                who.stop();
                AdAstraConditions.warnAboutOxygen(who);
                return;
            }
            if (this.caughtUp && this.behindByYou(who)) {
                this.caughtUp = false;
            }

            if (this.swimWithYou(who)) {
                who.swimmingTo(who.level().getGameTime() + 40L);
            }

            if (!this.lagged(who)) {
                if (!this.release2(who)) {
                    if (this.caughtUp || !Wood.helpAlongButton(who)) {
                        if (!this.aheadInTunnel(who)) {
                            this.feet(who);
                        }

                        this.noticed(who);
                        this.eye2(who);
                    }
                }
            }
        }
    }

    private void noticed(BoryaEntity who) {
        if (onPrepMove(who)) {
            Vec3 thereTo = Foe.noticedOnPrepRun(who, this);
            if (thereTo != null && !this.gazeHold(who)) {
                this.lookWhereTo = Gaze.inBoundPupil(who, thereTo);
                this.lookTo2 = who.tickCount + 20;
                this.inspects.reset(who);
                who.eyes().look(this.lookWhereTo);
            }
        }
    }

    private boolean gazeHold(BoryaEntity who) {
        return who.aboutRain().holdGaze() || who.water().crumples() || !"НЕТ".equals(who.water().onPrepShore());
    }

    private boolean release2(BoryaEntity who) {
        if (!this.caughtUp && who.switched("ходить за мной")) {
            long now2 = who.level().getGameTime();
            if (!who.mine().locked() && !who.behindMeFar()) {
                BlockPos where = who.behindMePlace();
                if (where != null && !(Math.hypot(this.player.getX() - where.getX(), this.player.getZ() - where.getZ()) > 32.0)) {
                    if (OpenSkills.mine()) {
                        if (this.player.getBlockY() > where.getY()) {
                            who.behindMeFromHere(new BlockPos(where.getX(), this.player.getBlockY(), where.getZ()), who.behindMeWith());
                            where = who.behindMePlace();
                        }

                        if (where.getY() - this.player.getBlockY() >= 5) {
                            who.behindMeFromHere(this.player.blockPosition(), now2);
                            return false;
                        }
                    }

                    if (now2 - who.behindMeWith() < 600L) {
                        return false;
                    }

                    who.flip("ходить за мной", false);
                    Remark.say2(who, Lines.BEHIND_ME_GRIP, this);
                    McFriend.LOGGER.info("Боря: ты остановился — «иди за мной» выключилась, живу рядом сам");
                    return true;
                } else {
                    who.behindMeFromHere(this.player.blockPosition(), now2);
                    return false;
                }
            } else {
                who.behindMeFromHere(this.player.blockPosition(), now2);
                return false;
            }
        } else {
            return false;
        }
    }

    private boolean lagged(BoryaEntity who) {
        if (!this.caughtUp
            && who.switched("ходить за мной")
            && Tiredness.step(who)
            && !(who.distanceTo(this.player) <= 20.0)
            && !who.mine().locked()
            && !who.behindMeFar()) {
            long now2 = who.level().getGameTime();
            if (this.laggedWith < 0L) {
                this.laggedWith = now2;
                return false;
            }

            if (now2 - this.laggedWith < 60L) {
                return false;
            }

            this.laggedWith = -1L;
            who.flip("ходить за мной", false);
            who.willSayWhenYouWillCome(Lines.LAGGED, this.player, 6000L);
            this.player.displayClientMessage(Component.translatable("mcfriend.follow.tired", new Object[]{who.getBlockX(), who.getBlockY(), who.getBlockZ()}), false);
            McFriend.LOGGER
                .info("Боря: ты убежал — отстал, за тобой больше не иду (ты в {} бл)", String.format(Locale.ROOT, "%.0f", who.distanceTo(this.player)));
            return true;
        } else {
            this.laggedWith = -1L;
            return false;
        }
    }

    private void feet(BoryaEntity who) {
        double away = who.distanceTo(this.player);
        this.withBelievesRoad(who, away);
        if (this.rest > 0) {
            this.rest--;
        } else if (this.nearby(who, away)) {
            this.notSteppedTo = 0;
            this.arrived(who);
        } else if (this.walking && !this.mine(who) && this.aim != null && who.position().distanceTo(Vec3.atBottomCenterOf(this.aim)) > 1.5) {
            this.notWillReachFromHere(who);
            this.pause(who);
            if (++this.notSteppedTo >= 3) {
                this.rest = 200;
            }
        } else if (this.walking && this.mine(who)) {
            this.onTheWay(who);
        } else {
            this.aimAt(who);
        }
    }

    private void eye2(BoryaEntity who) {
        if (!this.gazeHold(who)) {
            if (this.lookWhereTo != null) {
                if (who.tickCount < this.lookTo2) {
                    return;
                }

                Gaze.release2(who, this.lookWhereTo);
                this.lookWhereTo = null;
            }

            if (this.walking && this.mine(who)) {
                this.onPrepYouDat(who);
            } else {
                int now2 = who.tickCount;
                Watched gaze = who.watched();
                if (gaze.look3() && gaze.who2() == this.player && gaze.piggyBank() >= 40) {
                    this.lookTo = Math.max(this.lookTo, now2 + 20);
                    if (!this.onPrepGazeWillSay && gaze.piggyBank() >= 120) {
                        this.onPrepGazeWillSay = true;
                        Remark.say2(who, Lines.STARED, this);
                    }
                } else if (gaze.piggyBank() < 40) {
                    this.onPrepGazeWillSay = false;
                }

                if (this.alongLook == 0) {
                    this.alongLook = now2 + this.between(who, 100, 240);
                }

                if (now2 >= this.alongLook) {
                    this.lookTo = Math.max(this.lookTo, now2 + this.between(who, 30, 60));
                    this.alongLook = now2 + this.between(who, 100, 240);
                }

                if (now2 < this.lookTo) {
                    this.onPrepYouDat(who);
                } else {
                    Gaze.release2(who, this.player);
                    if (!this.eyeInTunnel(who)) {
                        this.inspects.tick(who);
                    }
                }
            }
        }
    }

    private void onPrepYouDat(BoryaEntity who) {
        if (!this.sawYouDat(who)) {
            Gaze.release2(who, this.player);
            if (!this.walking) {
                this.inspects.tick(who);
            } else {
                this.inspects.reset(who);
            }
        } else {
            this.inspects.reset(who);
            Gaze.eye3(who, this.player);
        }
    }

    private boolean sawYouDat(BoryaEntity who) {
        if (who.tickCount - this.sawCheck >= 10 || who.tickCount < this.sawCheck) {
            this.sawCheck = who.tickCount;
            this.saw2 = this.player != null && Sights.sawYouDat(who, this.player);
        }

        return this.saw2;
    }

    private int between(BoryaEntity who, int least, int most) {
        return least + who.getRandom().nextInt(most - least + 1);
    }

    private void arrived(BoryaEntity who) {
        if (this.walking) {
            if (this.mine(who)) {
                who.stop();
            }

            who.hurry(false);
            who.caughtUp(false);
            this.walking = false;
            this.aim = null;
            this.aimedFrom = null;
            this.trip = -1;
        }
    }

    private void onTheWay(BoryaEntity who) {
        if (++this.walked > 1200) {
            double far = who.distanceTo(this.player);
            if (!(this.minuteFar >= 0.0) || !(this.minuteFar - far >= 30.0)) {
                McFriend.LOGGER
                    .info(
                        "Боря: за тобой не поспеть, пережду (за минуту ближе на {} бл)",
                        this.minuteFar >= 0.0 ? String.valueOf((int)(this.minuteFar - far)) : "?"
                    );
                this.pause(who);
                return;
            }

            McFriend.LOGGER.info("Боря: минуту иду за тобой, стал ближе на {} бл — иду дальше", (int)(this.minuteFar - far));
            this.walked = 0;
            this.minuteFar = far;
        }

        if (who.tickCount >= this.nextCheck) {
            this.nextCheck = who.tickCount + 10;
            if (this.aimedFrom != null && this.player.position().distanceToSqr(this.aimedFrom) > 9.0) {
                this.aimAt(who);
            }
        }
    }

    private BlockPos youStands(BoryaEntity who) {
        BlockPos feet = this.player.blockPosition();
        if (Terrain.sable(who.level(), feet)) {
            BlockPos fixed = Terrain.footing(who.level(), feet, this.player.getBbHeight());
            if (!fixed.equals(feet)) {
                feet = fixed;
            }
        }
        return !this.player.onGround() && !flies(this.player) && !this.player.isInWater() && !this.player.onClimbable() && !this.player.isPassenger()
            ? Terrain.footing(who.level(), feet, this.player.getBbHeight())
            : feet;
    }

    private double youHeight(BoryaEntity who) {
        BlockPos where = this.youStands(who);
        return where.equals(this.player.blockPosition()) ? this.player.getY() : Terrain.footHeight(who.level(), where);
    }

    private void aimAt(BoryaEntity who) {
        BlockPos youStands = this.youStands(who);
        Vec3 you = this.player.position();
        BlockPos water = Tiredness.tired(who) ? null : this.waterAboveByYou(who);
        BlockPos spot = wet3(who) ? water : null;
        Predicate<BlockPos> levelWith = Cramped.underGround(who.level(), who.blockPosition())
            ? this.levelWith(who).and(place3 -> !Cramped.underStalactite(who.level(), place3)).and(place3 -> !Buildings.bySpawner(who, place3))
            : this.levelWith(who);
        boolean pillar = false;
        if (spot == null && this.inTunnel(who)) {
            spot = Spots.near(who.level(), Spots.of(who.level()), youStands, 2, 3, 4, 3, who.blockPosition(), who.getBbHeight(), levelWith);
        }

        if (spot == null && this.underGround && !this.inTunnel(who)) {
            spot = Spots.near(
                who.level(),
                Spots.of(who.level()),
                youStands,
                4,
                6,
                4,
                3,
                who.blockPosition(),
                who.getBbHeight(),
                place3 -> Vec3.atBottomCenterOf(place3).distanceTo(you) <= 7.0 && levelWith.test(place3)
            );
        }

        if (spot == null) {
            spot = Spots.near(
                who.level(),
                Spots.of(who.level()),
                youStands,
                2,
                4,
                4,
                3,
                who.blockPosition(),
                who.getBbHeight(),
                place3 -> Vec3.atBottomCenterOf(place3).distanceTo(you) <= 4.5 && levelWith.test(place3)
            );
        }

        if (spot == null) {
            spot = Spots.near(who.level(), Spots.of(who.level()), youStands, 2, 4, 4, 3, who.blockPosition(), who.getBbHeight(), levelWith);
        }

        if (spot == null) {
            spot = Spots.near(who.level(), Spots.of(who.level()), youStands, 1, 4, 4, 3, who.blockPosition(), who.getBbHeight(), levelWith);
        }

        if (spot == null && Buildings.bySpawner(who, youStands)) {
            this.pause(who);
        } else {
            if (spot == null) {
                spot = water;
            }

            if (spot == null) {
                this.notWillReachFromHere(who);
                spot = this.pillarTowardYou(who);
                pillar = spot != null;
            }

            this.byYourFeet = spot != null && spot.equals(who.blockPosition());
            if (spot != null && !this.byYourFeet) {
                who.hurry(true);
                who.caughtUp(who.distanceTo(this.player) > 6.0 || this.player.isSprinting());
                who.swimming(true);
                who.building3(true);
                boolean onPrepMove = this.walking && this.mine(who) && who.reaim(spot, pillar);
                if (!onPrepMove) {
                    if (pillar) {
                        who.sendToExact(spot);
                    } else {
                        who.sendTo(spot);
                    }
                }

                this.aim = spot;
                this.aimedFrom = this.player.position();
                this.trip = who.trip();
                this.walking = true;
                this.walked = 0;
                this.minuteFar = who.distanceTo(this.player);
                this.nextCheck = who.tickCount + 10;
            } else {
                this.pause(who);
            }
        }
    }

    private void withBelievesRoad(BoryaEntity who, double away) {
        if (!this.nearby(who, away) && !this.byYourFeet) {
            if (who.tickCount % 20 == 0) {
                Road.Answer road = Road.askedQuestion(who, this.player);
                if (road == Road.Answer.NO) {
                    this.notWillReachFromHere(who);
                    this.notWillReachSurely = true;
                } else if (road == Road.Answer.EXISTS && this.notWillReachSurely) {
                    this.notWillReachWith = -1L;
                    this.notWillReachSurely = false;
                }
            }

            if (this.notWillReachWith >= 0L && !this.notWillReachSurely && who.position().distanceTo(this.notWillReachWhere) > 3.0) {
                this.notWillReachWith = -1L;
            }

            long now2 = who.level().getGameTime();
            if (!(away <= 8.0) && (Cramped.underGround(who.level(), who.blockPosition()) || Cramped.underGround(who.level(), this.player.blockPosition()))) {
                if (this.notNearbyWith < 0L) {
                    this.notNearbyWith = now2;
                } else if (now2 - this.notNearbyWith >= 300L) {
                    if (this.notWillReachWith < 0L || this.notWillReachWith > this.notNearbyWith) {
                        this.notWillReachWith = this.notNearbyWith;
                        this.notWillReachWhere = who.position();
                        McFriend.LOGGER.info("Боря: под землёй дорога к тебе дольше {} с — как «дороги нет», телепорт", 15);
                    }

                    this.notWillReachSurely = true;
                }
            } else {
                this.notNearbyWith = -1L;
            }
        } else {
            this.notWillReachWith = -1L;
            this.notWillReachSurely = false;
            this.notNearbyWith = -1L;
        }
    }

    private BlockPos pillarTowardYou(BoryaEntity who) {
        if (who.existsThanBuilding() && !flies(this.player)) {
            BlockPos you = this.youStands(who);
            BlockPos best = null;
            double nearest = Double.MAX_VALUE;

            int height = (int) Math.ceil(who.getBbHeight());

            for (Direction sides : Plane.HORIZONTAL) {
                BlockPos toward = you.relative(sides);
                boolean empty = true;

                for (int y = 0; y < height && empty; y++) {
                    BlockPos cell = toward.above(y);
                    empty = who.level().getBlockState(cell).getCollisionShape(who.level(), cell).isEmpty()
                        && who.level().getFluidState(cell).isEmpty();
                }

                double d3 = toward.distSqr(who.blockPosition());
                if (empty && d3 < nearest) {
                    nearest = d3;
                    best = toward;
                }
            }

            if (best != null && !best.equals(this.pillarWas)) {
                McFriend.LOGGER.info("Боря: места у тебя нет — строю столб к тебе, в {}", best.toShortString());
            }

            this.pillarWas = best;
            return best;
        } else {
            return null;
        }
    }

    private boolean nearby(BoryaEntity who, double away) {
        if (away > (this.inTunnel(who) ? 3.5 : (this.underGround ? 7.0 : 4.5))) {
            return false;
        } else {
            return who.existsThanBuilding() && !flies(this.player) ? who.onGround() && this.levelWith(who).test(who.blockPosition()) : true;
        }
    }

    private Predicate<BlockPos> levelWith(BoryaEntity who) {
        double you = this.youHeight(who);
        return who.existsThanBuilding() && !flies(this.player) ? place3 -> place3.getY() > you - 1.0 : place3 -> true;
    }

    private static boolean flies(Player you) {
        return you.getAbilities().flying || you.isFallFlying();
    }

    private void notWillReachFromHere(BoryaEntity who) {
        if (this.notWillReachWith < 0L) {
            this.notWillReachWith = who.level().getGameTime();
            this.notWillReachWhere = who.position();
            McFriend.LOGGER.info("Боря: дороги к тебе нет, через {} с телепорт", 15);
        }
    }

    boolean notWillReach(BoryaEntity who) {
        return this.notWillReachWith >= 0L && who.level().getGameTime() - this.notWillReachWith >= 300L;
    }

    private void pause(BoryaEntity who) {
        if (this.mine(who)) {
            who.stop();
        }

        who.hurry(false);
        who.caughtUp(false);
        this.walking = false;
        this.aim = null;
        this.aimedFrom = null;
        this.trip = -1;
        this.rest = 40;
    }

    private boolean mine(BoryaEntity who) {
        return this.trip >= 0 && who.trip() == this.trip;
    }

    private void look(BoryaEntity who) {
        if (who.tickCount >= this.nextLook) {
            this.nextLook = who.tickCount + 10;
            this.player = who.level()
                .getNearestPlayer(who.getX(), who.getY(), who.getZ(), 64.0, entity -> EntitySelector.NO_SPECTATORS.test(entity) && entity.isAlive());
            if (this.player == null && !who.wasNearby()) {
                this.player = who.level()
                    .getNearestPlayer(who.getX(), who.getY(), who.getZ(), -1.0, entity -> EntitySelector.NO_SPECTATORS.test(entity) && entity.isAlive());
            }

            this.youOnPrepWater = this.player != null && this.waterAboveByYou(who) != null;
            this.underGround = this.player != null && Cramped.underGround(who.level(), this.player.blockPosition());
            if (this.player != null) {
                Vec3 where = this.player.position();
                if (this.youWas != null && where.distanceTo(this.youWas) > 0.5) {
                    this.youWentTick = who.tickCount;
                }

                this.youWas = where;
            }
        }
    }
}
