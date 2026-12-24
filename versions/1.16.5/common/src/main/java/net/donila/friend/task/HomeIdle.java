/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Task;
import net.donila.friend.task.Teleport;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class HomeIdle
implements Task {
    static final int RANK = 0;
    public static final double AROUND = 32.0;
    private static final int STANDS_OFF_FROM = 100;
    private static final int STANDS_TO = 400;
    private int trip = -1;
    private long standsTo;
    private long goNotEarly;
    private int notLeftPlace;
    private String makes = "";
    private final NothingToDo alive2 = new NothingToDo(true);
    private boolean alive;
    private boolean firstOfAllHome;
    private Set<UUID> goAround;
    private long goAroundIn;
    private static final double NEW_ANGRY = 24.0;
    private static final long RECOUNT_IN_CIRCLE = 40L;
    private static final double STEPPED_TO = 6.0;

    public HomeIdle() {
        this.alive2.masterN(this);
        this.goAround = Set.of();
    }

    boolean alive() {
        return this.alive;
    }

    private void throwAlive(BoryaEntity who) {
        if (this.alive) {
            this.alive = false;
            this.alive2.end(who);
        }
    }

    private static Set<UUID> knowAngry(BoryaEntity who) {
        HashSet<UUID> who2 = new HashSet<UUID>();
        for (MobEntity m : who.enemy().angry2()) {
            if (!m.isAlive() || m.removed || !((double)m.distanceTo((Entity)who) <= 24.0) || !who.enemy().know(m)) continue;
            who2.add(m.getUuid());
        }
        return who2;
    }

    private boolean goAroundAnew(BoryaEntity who, long now2) {
        boolean inCircle = false;
        for (MobEntity m : who.enemy().angry2()) {
            if (!m.isAlive() || m.removed || (double)m.distanceTo((Entity)who) > 24.0 || !who.enemy().know(m)) continue;
            if (!this.goAround.contains(m.getUuid())) {
                return true;
            }
            inCircle |= (double)m.distanceTo((Entity)who) < 16.0;
        }
        return inCircle && now2 - this.goAroundIn >= 40L;
    }

    @Override
    public String name() {
        return "дома";
    }

    @Override
    public int rank() {
        return 0;
    }

    @Override
    public String doing() {
        return this.alive ? this.alive2.doing() : this.makes;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        return who.byHome() && who.home().home() != null && !who.isSleeping() && !who.inFaint();
    }

    @Override
    public void begin(BoryaEntity who) {
        this.trip = -1;
        this.standsTo = 0L;
        this.makes = "";
        this.firstOfAllHome = true;
        this.notLeftPlace = 0;
        this.alive = false;
        who.homeSteppedTo(false);
        McFriend.LOGGER.info("Боря: дома — тебя рядом нет, я у дома");
    }

    @Override
    public void tick(BoryaEntity who) {
        double offFromHome2;
        World world;
        HomeMemory.Home home = who.home().home();
        if (home == null || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        boolean go2 = this.trip >= 0 && who.trip() == this.trip;
        int way = WalkerEntity.WAY_ANGRY;
        if (way >= 1 && who.searchRoad()) {
            this.goAroundIn = world3.getTime();
        }
        if (way <= 2 && go2 && who.age % 10 == 0 && who.inPathHome() && (way < 1 || !who.searchRoad()) && this.goAroundAnew(who, world3.getTime())) {
            this.trip = -1;
            this.goNotEarly = 0L;
            go2 = false;
        }
        if ((offFromHome2 = Math.hypot(who.getX() - home.x(), who.getZ() - home.z())) <= 6.0 || offFromHome2 <= 32.0 && this.notLeftPlace > 1) {
            this.firstOfAllHome = false;
            who.homeSteppedTo(true);
        }
        if (offFromHome2 > 32.0 || this.firstOfAllHome) {
            this.throwAlive(who);
            if (world3.getTime() % 20L == 0L && (this.notLeftPlace > 1 || who.mine().cannotBehindByYou() && who.mine().heDeeper()) && Teleport.choice2(who, home)) {
                this.trip = -1;
                this.notLeftPlace = 0;
                this.goNotEarly = 0L;
                return;
            }
            if (!go2 && world3.getTime() >= this.goNotEarly) {
                BlockPos whereTo = new BlockPos((double)home.x(), (double)home.lower(), (double)home.z());
                if (this.trip >= 0) {
                    ++this.notLeftPlace;
                }
                who.hurry(true);
                who.swimming(!Tiredness.tired(who));
                this.goAround = HomeIdle.knowAngry(who);
                this.goAroundIn = world3.getTime();
                int n = this.trip = who.WalkTo(whereTo) ? who.trip() : -1;
                if (this.trip < 0) {
                    ++this.notLeftPlace;
                }
                this.goNotEarly = world3.getTime() + (long)(this.notLeftPlace > 1 ? 200 : 40);
                this.makes = this.notLeftPlace > 1 ? "не может дойти домой" : "идёт домой";
            }
            return;
        }
        this.notLeftPlace = 0;
        if (go2 && !this.alive) {
            return;
        }
        if (!this.alive) {
            this.alive = true;
            this.trip = -1;
            who.hurry(false);
            who.swimming(false);
            this.alive2.begin(who);
        }
        this.alive2.tick(who);
    }

    @Override
    public void end(BoryaEntity who) {
        this.throwAlive(who);
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        who.hurry(false);
        who.swimming(false);
        this.trip = -1;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return !this.claims(who);
    }
}

