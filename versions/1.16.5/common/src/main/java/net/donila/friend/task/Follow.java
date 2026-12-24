/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.minecraft.world.event.GameEvent;
import net.minecraft.text.TranslatableText;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.Appearance;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Terrain;
import net.donila.friend.perception.Ears;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Hide;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Sights;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Survey;
import net.donila.friend.task.Task;
import net.donila.friend.task.Watched;
import net.donila.friend.task.Wood;
import net.donila.friend.task.Blocks;
import net.donila.friend.task.MakesThings;
import net.donila.friend.task.Road;
import net.donila.friend.task.DigsStone;
import net.donila.friend.task.AlongTunnel;
import net.donila.friend.task.Buildings;
import net.donila.friend.task.Cramped;
import net.donila.friend.wood.Request;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;

final class Follow
implements Task {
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
    private Vec3d notWillReachWhere;
    private boolean notWillReachSurely;
    private boolean byYourFeet;
    private PlayerEntity player;

    public PlayerEntity boatCompanion() {
        return this.player;
    }
    private boolean caughtUp;
    private BlockPos aim;
    private Vec3d aimedFrom;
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
    private Vec3d youWas;
    private int youWentTick = -1000;
    private Vec3d lookWhereTo;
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
    private Vec3d youWasInTunnel;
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

    Follow() {
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    static boolean onPrepMove(BoryaEntity who) {
        Task task = who.tasks().current();
        if (!(task instanceof Follow)) return false;
        Follow task2 = (Follow)task;
        if (task2.caughtUp) return false;
        if (task2.walking) {
            if (task2.mine(who)) return true;
        }
        if (who.age - task2.youWentTick > 20) return false;
        return true;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    static boolean standsWithYou(BoryaEntity who) {
        Task task = who.tasks().current();
        if (!(task instanceof Follow)) return false;
        Follow task2 = (Follow)task;
        if (task2.caughtUp) return false;
        if (Follow.onPrepMove(who)) return false;
        return true;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    static boolean selfStands(BoryaEntity who) {
        Task task = who.tasks().current();
        if (!(task instanceof Follow)) return false;
        Follow task2 = (Follow)task;
        if (task2.caughtUp) return false;
        if (!task2.walking) return true;
        if (task2.mine(who)) return false;
        return true;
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
        }
        if (!this.walking && !this.caughtUp) {
            return true;
        }
        return !this.caughtUp && this.player != null && (double)who.distanceTo((Entity)this.player) <= 4.5;
    }

    @Override
    public String doing() {
        if (this.rest > 0) {
            return "пережидает";
        }
        if (this.caughtUp) {
            return "догоняет тебя";
        }
        return this.walking ? "идёт за тобой" : "рядом";
    }

    private boolean behindByYou(BoryaEntity who) {
        if (who.switched("ходить за мной")) {
            return true;
        }
        if (who.inPathHome()) {
            return false;
        }
        if (this.inTunnel(who) && !Follow.firewoodAlongRequestWord(who) && !(who.tasks().current() instanceof DigsStone)) {
            return true;
        }
        if (who.age - this.askedTick >= 20) {
            this.askedTick = who.age;
            this.asked3 = Tiredness.rested(who) && !Sleep.existsWhereLieDown(who);
        }
        return this.asked3;
    }

    private static boolean firewoodAlongRequestWord(BoryaEntity who) {
        Request r2 = who.firewood();
        return r2 != null && (r2.go2() || Wood.givingNow(who));
    }

    private boolean inTunnel(BoryaEntity who) {
        return this.player != null && who.cramped() && (double)who.distanceTo((Entity)this.player) <= 16.0;
    }

    public boolean leadInTunnel(BoryaEntity who) {
        return who.age < this.aheadTo && this.walking;
    }

    private boolean aheadInTunnel(BoryaEntity who) {
        BlockPos goals2;
        int toHim;
        boolean offFromHim;
        if (!this.inTunnel(who)) {
            this.youWasInTunnel = null;
            this.aheadTo = 0;
            this.fromTheSide = null;
            return false;
        }
        boolean leads = who.age < this.aheadTo && this.walking && this.mine(who);
        Vec3d you = this.player.getPos();
        if (this.youWasInTunnel != null && who.age - this.youWasTick < 5) {
            return leads;
        }
        Vec3d wasThere = this.youWasInTunnel;
        this.youWasInTunnel = you;
        this.youWasTick = who.age;
        if (wasThere == null || this.walking && !leads) {
            return leads;
        }
        if (leads && this.fromTheSide != null) {
            if (who.getPos().distanceTo(Vec3d.ofBottomCenter((Vec3i)this.fromTheSide)) > 0.7 && who.age < this.fromTheSideTo) {
                this.aheadTo = who.age + 40;
                return true;
            }
            McFriend.LOGGER.info("Боря: в тоннеле встал сбоку, {} — пропускаю тебя", this.fromTheSide.toShortString());
            this.fromTheSide = null;
            who.stop();
            this.walking = false;
            this.aheadTo = 0;
            return false;
        }
        Vec3d towardHim = who.getPos().subtract(you).multiply(1.0, 0.0, 1.0);
        Vec3d step2 = you.subtract(wasThere).multiply(1.0, 0.0, 1.0);
        boolean GO = step2.length() >= 0.2;
        boolean bl = offFromHim = GO && towardHim.length() > 0.001 && step2.normalize().dotProduct(towardHim.normalize()) < -0.3;
        if (leads && (!GO || offFromHim)) {
            McFriend.LOGGER.info("Боря: в тоннеле ты встал — встал и я");
            who.stop();
            this.walking = false;
            this.aheadTo = 0;
            return false;
        }
        if (!GO || step2.dotProduct(towardHim) <= 0.0 || towardHim.length() > 4.5) {
            return leads;
        }
        if (leads && this.aim != null && who.getPos().distanceTo(Vec3d.ofBottomCenter((Vec3i)this.aim)) > 1.5) {
            this.aheadTo = who.age + 40;
            return true;
        }
        double growth = who.getHeight();
        BlockPos your2 = AlongTunnel.cell(who.getEntityWorld(), this.player.getBlockPos(), growth);
        BlockPos HIS = AlongTunnel.cell(who.getEntityWorld(), who.getBlockPos(), growth);
        AlongTunnel road = your2 == null || HIS == null ? null : AlongTunnel.offFrom(who.getEntityWorld(), your2, HIS, growth);
        int n = toHim = road == null ? -1 : road.step2(HIS);
        if (toHim < 0 || toHim > (leads ? 3 : 2)) {
            return leads;
        }
        List<BlockPos> path = road.pathPast(step2);
        int he = path.indexOf(HIS);
        if (he < 0 || he >= path.size() - 1) {
            if (leads) {
                who.stop();
                this.walking = false;
            }
            this.aheadTo = 0;
            return false;
        }
        BlockPos fromTheSide = road.fromTheSide(path, he, 4);
        BlockPos blockPos = goals2 = fromTheSide != null ? fromTheSide : path.get(Math.min(he + 3, path.size() - 1));
        if (fromTheSide != null) {
            McFriend.LOGGER.info("Боря: в тоннеле ты идёшь на меня — отхожу в сторону, {}, пропущу тебя", fromTheSide.toShortString());
        } else if (!leads) {
            McFriend.LOGGER.info("Боря: в тоннеле ты идёшь на меня — иду к выходу первым, {}", goals2.toShortString());
        }
        who.hurry(false);
        who.WalkTo(goals2);
        this.aim = goals2;
        this.aimedFrom = you;
        this.trip = who.trip();
        this.walking = true;
        this.walked = 0;
        this.minuteFar = this.player != null ? (double)who.distanceTo((Entity)this.player) : -1.0;
        this.nextCheck = who.age + 10;
        this.aheadTo = who.age + 40;
        this.fromTheSide = fromTheSide;
        this.fromTheSideTo = who.age + 60;
        return true;
    }

    private boolean eyeInTunnel(BoryaEntity who) {
        Ears.Sound sound;
        if (!this.inTunnel(who) || this.walking) {
            return false;
        }
        long world3 = who.getEntityWorld().getTime();
        while ((sound = who.ears().take2(world3, z2 -> z2.who2() == this.player && z2.thisName((RegistryEntry.Reference<GameEvent>)GameEvent.BLOCK_DESTROY) && z2.where().distanceTo(new Vec3d(who.getX(), who.getEyeY(), who.getZ())) <= 8.0)) != null) {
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
        int now2 = who.age;
        if (this.backIn == 0) {
            this.backIn = now2 + this.between(who, 60, 120);
        }
        if (now2 >= this.backIn) {
            Vec3d offFromYouDat = who.getPos().subtract(this.player.getPos()).multiply(1.0, 0.0, 1.0);
            if (offFromYouDat.length() > 0.001) {
                who.eyes().look2(new Vec3d(who.getX(), who.getEyeY(), who.getZ()).add(offFromYouDat.normalize().multiply(8.0)), false);
                this.backTo = now2 + this.between(who, 25, 40);
            }
            this.backIn = now2 + this.between(who, 80, 140);
        }
        return now2 < this.backTo;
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
            }
            if (DigsStone.digNearbyWithYou(who) && !DigsStone.youLeave(who) || who.stockTree().doesNearby() || MakesThings.makesNearbyWithYou(who) && !MakesThings.youLeave(who)) {
                return false;
            }
            if (Hide.withByYouHid(who)) {
                return false;
            }
            return !Sleep.timeToSleep(who);
        }
        if (Blocks.youLeave(who) || DigsStone.youLeave(who)) {
            return !Sleep.timeToSleep(who);
        }
        Task now2 = who.tasks().current();
        double LEASH = who.mine().met(who) ? 4.5 : (this.underGround ? 7.0 : (who.mine().self().trainingNights(who) ? 8.0 : (Appearance.firstBottom(who.getEntityWorld()) ? 16.0 : 32.0)));
        return !(now2 != null && !(now2 instanceof NothingToDo) || who.byHome() || !((double)who.distanceTo((Entity)this.player) > LEASH) || who.weather().inSheltered() || who.weather().inDryByRain() && who.getEntityWorld().hasRain(this.player.getBlockPos().up()) || Sleep.timeToSleep(who) || who.stockBlock().holdThere(who.getEntityWorld().getTime()) || who.grove().hold2(who.getEntityWorld().getTime()));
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
            McFriend.LOGGER.info("Боря: догоняю тебя — ты в {} бл", String.format("%.0f", Float.valueOf(who.distanceTo((Entity)this.player))));
        } else {
            McFriend.LOGGER.info("Боря: иду за тобой");
        }
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Override
    public boolean done(BoryaEntity who) {
        if (this.player == null || who.refusesHelp(this.player)) return true;
        if (who.mine().cannotBehindByYou()) {
            return true;
        }
        if (this.behindByYou(who)) {
            if (Sleep.timeToSleep(who)) return true;
            if (who.stockBlock().mayNearby()) return true;
            if (who.stockTree().stoneNearby()) return true;
            if (who.stockTree().doesNearby()) return true;
            if (!Hide.withByYouHid(who)) return false;
            return true;
        }
        if (this.swimWithYou(who) && !Sleep.timeToSleep(who)) {
            return false;
        }
        if (!this.caughtUp) return true;
        if ((double)who.distanceTo((Entity)this.player) <= (this.underGround && !this.inTunnel(who) ? 7.0 : 4.5)) return true;
        if (!Sleep.timeToSleep(who)) return false;
        return true;
    }

    private boolean swimWithYou(BoryaEntity who) {
        return this.youOnPrepWater && Follow.wet3(who) && !Tiredness.tired(who);
    }

    private static boolean wet3(BoryaEntity who) {
        return who.isTouchingWater() || Terrain.wet((BlockView)who.getEntityWorld(), who.getBlockPos()) || Terrain.wet((BlockView)who.getEntityWorld(), who.getBlockPos().down());
    }

    private BlockPos waterAboveByYou(BoryaEntity who) {
        BlockPos feet = this.player.getBlockPos();
        for (BlockPos water : List.of(feet, feet.down())) {
            if (!Terrain.wet((BlockView)who.getEntityWorld(), water)) continue;
            BlockPos top = water;
            while (Terrain.wet((BlockView)who.getEntityWorld(), top.up())) {
                top = top.up();
            }
            return top;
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
        if (this.player != null && this.player.getEntityWorld() != who.getEntityWorld()) {
            McFriend.LOGGER.info("Боря: ты в другом мире — к тебе не иду");
            this.player = null;
            this.nextLook = who.age;
        }
        this.look(who);
        if (this.player == null) {
            return;
        }
        if (this.caughtUp && this.behindByYou(who)) {
            this.caughtUp = false;
        }
        if (this.swimWithYou(who)) {
            who.swimmingTo(who.getEntityWorld().getTime() + 40L);
        }
        if (this.lagged(who)) {
            return;
        }
        if (this.release2(who)) {
            return;
        }
        if (!this.caughtUp && Wood.helpAlongButton(who)) {
            return;
        }
        if (!this.aheadInTunnel(who)) {
            this.feet(who);
        }
        this.noticed(who);
        this.eye2(who);
    }

    private void noticed(BoryaEntity who) {
        if (!Follow.onPrepMove(who)) {
            return;
        }
        Vec3d thereTo = Foe.noticedOnPrepRun(who, this);
        if (thereTo != null && !this.gazeHold(who)) {
            this.lookWhereTo = Gaze.inBoundPupil(who, thereTo);
            this.lookTo2 = who.age + 20;
            this.inspects.reset(who);
            who.eyes().look(this.lookWhereTo);
        }
    }

    private boolean gazeHold(BoryaEntity who) {
        return who.aboutRain().holdGaze() || who.water().crumples() || !"НЕТ".equals(who.water().onPrepShore());
    }

    private boolean release2(BoryaEntity who) {
        if (this.caughtUp || !who.switched("ходить за мной")) {
            return false;
        }
        long now2 = who.getEntityWorld().getTime();
        if (who.mine().locked() || who.behindMeFar()) {
            who.behindMeFromHere(this.player.getBlockPos(), now2);
            return false;
        }
        BlockPos where = who.behindMePlace();
        if (where == null || Math.hypot(this.player.getX() - (double)where.getX(), this.player.getZ() - (double)where.getZ()) > 32.0) {
            who.behindMeFromHere(this.player.getBlockPos(), now2);
            return false;
        }
        if (OpenSkills.mine()) {
            if (this.player.getBlockPos().getY() > where.getY()) {
                who.behindMeFromHere(new BlockPos(where.getX(), this.player.getBlockPos().getY(), where.getZ()), who.behindMeWith());
                where = who.behindMePlace();
            }
            if (where.getY() - this.player.getBlockPos().getY() >= 5) {
                who.behindMeFromHere(this.player.getBlockPos(), now2);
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
    }

    private boolean lagged(BoryaEntity who) {
        if (this.caughtUp || !who.switched("ходить за мной") || !Tiredness.step(who) || (double)who.distanceTo((Entity)this.player) <= 20.0 || who.mine().locked() || who.behindMeFar()) {
            this.laggedWith = -1L;
            return false;
        }
        long now2 = who.getEntityWorld().getTime();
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
        this.player.sendMessage((Text)new TranslatableText((String)"mcfriend.follow.tired", (Object[])new Object[]{who.getBlockPos().getX(), who.getBlockPos().getY(), who.getBlockPos().getZ()}), false);
        McFriend.LOGGER.info("Боря: ты убежал — отстал, за тобой больше не иду (ты в {} бл)", String.format(Locale.ROOT, "%.0f", Float.valueOf(who.distanceTo((Entity)this.player))));
        return true;
    }

    private void feet(BoryaEntity who) {
        double away = who.distanceTo((Entity)this.player);
        this.withBelievesRoad(who, away);
        if (this.rest > 0) {
            --this.rest;
            return;
        }
        if (this.nearby(who, away)) {
            this.notSteppedTo = 0;
            this.arrived(who);
            return;
        }
        if (this.walking && !this.mine(who) && this.aim != null && who.getPos().distanceTo(Vec3d.ofBottomCenter((Vec3i)this.aim)) > 1.5) {
            this.notWillReachFromHere(who);
            this.pause(who);
            if (++this.notSteppedTo >= 3) {
                this.rest = 200;
            }
            return;
        }
        if (this.walking && this.mine(who)) {
            this.onTheWay(who);
            return;
        }
        this.aimAt(who);
    }

    private void eye2(BoryaEntity who) {
        if (this.gazeHold(who)) {
            return;
        }
        if (this.lookWhereTo != null) {
            if (who.age < this.lookTo2) {
                return;
            }
            Gaze.release2(who, this.lookWhereTo);
            this.lookWhereTo = null;
        }
        if (this.walking && this.mine(who)) {
            this.onPrepYouDat(who);
            return;
        }
        int now2 = who.age;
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
            return;
        }
        Gaze.release2(who, this.player);
        if (this.eyeInTunnel(who)) {
            return;
        }
        this.inspects.tick(who);
    }

    private void onPrepYouDat(BoryaEntity who) {
        if (!this.sawYouDat(who)) {
            Gaze.release2(who, this.player);
            if (!this.walking) {
                this.inspects.tick(who);
            } else {
                this.inspects.reset(who);
            }
            return;
        }
        this.inspects.reset(who);
        Gaze.eye3(who, (Entity)this.player);
    }

    private boolean sawYouDat(BoryaEntity who) {
        if (who.age - this.sawCheck >= 10 || who.age < this.sawCheck) {
            this.sawCheck = who.age;
            this.saw2 = this.player != null && Sights.sawYouDat((Entity)who, (Entity)this.player);
        }
        return this.saw2;
    }

    private int between(BoryaEntity who, int least, int most) {
        return least + who.getEntityWorld().random.nextInt(most - least + 1);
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
            double far = who.distanceTo((Entity)this.player);
            if (this.minuteFar >= 0.0 && this.minuteFar - far >= 30.0) {
                McFriend.LOGGER.info("Боря: минуту иду за тобой, стал ближе на {} бл — иду дальше", ((int)(this.minuteFar - far)));
                this.walked = 0;
                this.minuteFar = far;
            } else {
                McFriend.LOGGER.info("Боря: за тобой не поспеть, пережду (за минуту ближе на {} бл)", (this.minuteFar >= 0.0 ? String.valueOf((int)(this.minuteFar - far)) : "?"));
                this.pause(who);
                return;
            }
        }
        if (who.age < this.nextCheck) {
            return;
        }
        this.nextCheck = who.age + 10;
        if (this.aimedFrom != null && this.player.getPos().squaredDistanceTo(this.aimedFrom) > 9.0) {
            this.aimAt(who);
        }
    }

    private BlockPos youStands(BoryaEntity who) {
        BlockPos feet = this.player.getBlockPos();
        if (this.player.isOnGround() || Follow.flies(this.player) || this.player.isTouchingWater() || this.player.isClimbing() || this.player.hasVehicle()) {
            return feet;
        }
        return Terrain.footing((BlockView)who.getEntityWorld(), feet, this.player.getHeight());
    }

    private double youHeight(BoryaEntity who) {
        BlockPos where = this.youStands(who);
        return where.equals(this.player.getBlockPos()) ? this.player.getY() : Terrain.footHeight((BlockView)who.getEntityWorld(), where);
    }

    private void aimAt(BoryaEntity who) {
        boolean onPrepMove;
        BlockPos youStands = this.youStands(who);
        Vec3d you = this.player.getPos();
        BlockPos water = Tiredness.tired(who) ? null : this.waterAboveByYou(who);
        BlockPos spot = Follow.wet3(who) ? water : null;
        Predicate<BlockPos> levelWith = Cramped.underGround(who.getEntityWorld(), who.getBlockPos()) ? this.levelWith(who).and(place3 -> !Cramped.underStalactite(who.getEntityWorld(), place3)).and(place3 -> !Buildings.bySpawner(who, place3)) : this.levelWith(who);
        boolean pillar = false;
        if (spot == null && this.inTunnel(who)) {
            spot = Spots.near((BlockView)who.getEntityWorld(), Spots.of(who.getEntityWorld()), youStands, 2, 3, 4, 3, who.getBlockPos(), who.getHeight(), levelWith);
        }
        if (spot == null && this.underGround && !this.inTunnel(who)) {
            spot = Spots.near((BlockView)who.getEntityWorld(), Spots.of(who.getEntityWorld()), youStands, 4, 6, 4, 3, who.getBlockPos(), who.getHeight(), place3 -> Vec3d.ofBottomCenter((Vec3i)place3).distanceTo(you) <= 7.0 && levelWith.test((BlockPos)place3));
        }
        if (spot == null) {
            spot = Spots.near((BlockView)who.getEntityWorld(), Spots.of(who.getEntityWorld()), youStands, 2, 4, 4, 3, who.getBlockPos(), who.getHeight(), place3 -> Vec3d.ofBottomCenter((Vec3i)place3).distanceTo(you) <= 4.5 && levelWith.test((BlockPos)place3));
        }
        if (spot == null) {
            spot = Spots.near((BlockView)who.getEntityWorld(), Spots.of(who.getEntityWorld()), youStands, 2, 4, 4, 3, who.getBlockPos(), who.getHeight(), levelWith);
        }
        if (spot == null) {
            spot = Spots.near((BlockView)who.getEntityWorld(), Spots.of(who.getEntityWorld()), youStands, 1, 4, 4, 3, who.getBlockPos(), who.getHeight(), levelWith);
        }
        if (spot == null && Buildings.bySpawner(who, youStands)) {
            this.pause(who);
            return;
        }
        if (spot == null) {
            spot = water;
        }
        if (spot == null) {
            this.notWillReachFromHere(who);
            spot = this.pillarTowardYou(who);
            pillar = spot != null;
        }
        boolean bl = this.byYourFeet = spot != null && spot.equals(who.getBlockPos());
        if (spot == null || this.byYourFeet) {
            this.pause(who);
            return;
        }
        who.hurry(true);
        who.caughtUp((double)who.distanceTo((Entity)this.player) > 6.0 || this.player.isSprinting());
        who.swimming(true);
        who.building3(true);
        boolean bl2 = onPrepMove = this.walking && this.mine(who) && who.reaim(spot, pillar);
        if (!onPrepMove) {
            if (pillar) {
                who.sendToExact(spot);
            } else {
                who.WalkTo(spot);
            }
        }
        this.aim = spot;
        this.aimedFrom = this.player.getPos();
        this.trip = who.trip();
        this.walking = true;
        this.walked = 0;
        this.minuteFar = who.distanceTo((Entity)this.player);
        this.nextCheck = who.age + 10;
    }

    private void withBelievesRoad(BoryaEntity who, double away) {
        if (this.nearby(who, away) || this.byYourFeet) {
            this.notWillReachWith = -1L;
            this.notWillReachSurely = false;
            this.notNearbyWith = -1L;
            return;
        }
        if (who.age % 20 == 0) {
            Road.Answer road = Road.askedQuestion(who, this.player);
            if (road == Road.Answer.NO) {
                this.notWillReachFromHere(who);
                this.notWillReachSurely = true;
            } else if (road == Road.Answer.EXISTS && this.notWillReachSurely) {
                this.notWillReachWith = -1L;
                this.notWillReachSurely = false;
            }
        }
        if (this.notWillReachWith >= 0L && !this.notWillReachSurely && who.getPos().distanceTo(this.notWillReachWhere) > 3.0) {
            this.notWillReachWith = -1L;
        }
        long now2 = who.getEntityWorld().getTime();
        if (away <= 8.0 || !Cramped.underGround(who.getEntityWorld(), who.getBlockPos()) && !Cramped.underGround(who.getEntityWorld(), this.player.getBlockPos())) {
            this.notNearbyWith = -1L;
        } else if (this.notNearbyWith < 0L) {
            this.notNearbyWith = now2;
        } else if (now2 - this.notNearbyWith >= 300L) {
            if (this.notWillReachWith < 0L || this.notWillReachWith > this.notNearbyWith) {
                this.notWillReachWith = this.notNearbyWith;
                this.notWillReachWhere = who.getPos();
                McFriend.LOGGER.info("Боря: под землёй дорога к тебе дольше {} с — как «дороги нет», телепорт", 15);
            }
            this.notWillReachSurely = true;
        }
    }

    private BlockPos pillarTowardYou(BoryaEntity who) {
        if (!who.existsThanBuilding() || Follow.flies(this.player)) {
            return null;
        }
        BlockPos you = this.youStands(who);
        BlockPos best = null;
        double nearest = Double.MAX_VALUE;
        for (Direction sides : Direction.Type.HORIZONTAL) {
            BlockPos toward = you.offset(sides);
            boolean empty = true;
            int y = 0;
            while ((double)y < Math.ceil(who.getHeight()) && empty) {
                BlockPos cell = toward.up(y);
                empty = who.getEntityWorld().getBlockState(cell).getCollisionShape((BlockView)who.getEntityWorld(), cell).isEmpty() && who.getEntityWorld().getFluidState(cell).isEmpty();
                ++y;
            }
            double d3 = toward.getSquaredDistance((Vec3i)who.getBlockPos());
            if (!empty || !(d3 < nearest)) continue;
            nearest = d3;
            best = toward;
        }
        if (best != null && !best.equals(this.pillarWas)) {
            McFriend.LOGGER.info("Боря: места у тебя нет — строю столб к тебе, в {}", best.toShortString());
        }
        this.pillarWas = best;
        return best;
    }

    private boolean nearby(BoryaEntity who, double away) {
        double d = this.inTunnel(who) ? 3.5 : (this.underGround ? 7.0 : 4.5);
        if (away > d) {
            return false;
        }
        if (!who.existsThanBuilding() || Follow.flies(this.player)) {
            return true;
        }
        return who.isOnGround() && this.levelWith(who).test(who.getBlockPos());
    }

    private Predicate<BlockPos> levelWith(BoryaEntity who) {
        double you = this.youHeight(who);
        return who.existsThanBuilding() && !Follow.flies(this.player) ? place3 -> (double)place3.getY() > you - 1.0 : place3 -> true;
    }

    private static boolean flies(PlayerEntity you) {
        return you.abilities.flying || you.isFallFlying();
    }

    private void notWillReachFromHere(BoryaEntity who) {
        if (this.notWillReachWith < 0L) {
            this.notWillReachWith = who.getEntityWorld().getTime();
            this.notWillReachWhere = who.getPos();
            McFriend.LOGGER.info("Боря: дороги к тебе нет, через {} с телепорт", 15);
        }
    }

    boolean notWillReach(BoryaEntity who) {
        return this.notWillReachWith >= 0L && who.getEntityWorld().getTime() - this.notWillReachWith >= 300L;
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
        if (who.age < this.nextLook) {
            return;
        }
        this.nextLook = who.age + 10;
        this.player = who.getEntityWorld().getClosestPlayer(who.getX(), who.getY(), who.getZ(), 64.0, entity -> EntityPredicates.EXCEPT_SPECTATOR.test(entity) && entity.isAlive());
        if (this.player == null && !who.wasNearby()) {
            this.player = who.getEntityWorld().getClosestPlayer(who.getX(), who.getY(), who.getZ(), -1.0, entity -> EntityPredicates.EXCEPT_SPECTATOR.test(entity) && entity.isAlive());
        }
        this.youOnPrepWater = this.player != null && this.waterAboveByYou(who) != null;
        boolean bl = this.underGround = this.player != null && Cramped.underGround(who.getEntityWorld(), this.player.getBlockPos());
        if (this.player != null) {
            Vec3d where = this.player.getPos();
            if (this.youWas != null && where.distanceTo(this.youWas) > 0.5) {
                this.youWentTick = who.age;
            }
            this.youWas = where;
        }
    }
}

