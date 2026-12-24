/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.task.BedShelter;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

public final class BedCarry
implements Task {
    static final int RANK = 15;
    static final int GO = 1800;
    static final int ATTEMPTS = 3;
    static final double STEPPED_TO = 1.0;
    static final double FAR = 100.0;
    private final BedShelter canopy = new BedShelter();
    private final Set<BlockPos> bad = new HashSet<BlockPos>();
    private BedShelter.Place place3;
    private int places = -1;
    private Vec3d gaze;
    static final int SIGHT = 6;
    static final double LOOK = 15.0;
    private boolean search2;
    private boolean ended;
    private int trip = -1;
    private int went;
    private int attempts;

    @Override
    public String name() {
        return "нести кровать";
    }

    @Override
    public int rank() {
        return 15;
    }

    @Override
    public String doing() {
        return this.place3 == null ? "ищет навес" : "к " + this.place3.head().toShortString();
    }

    @Override
    public boolean claims(BoryaEntity who) {
        return who.getEntityWorld() instanceof ServerWorld && who.bed().carry2();
    }

    @Override
    public void begin(BoryaEntity who) {
        BlockPos gettingUp;
        this.ended = false;
        this.search2 = false;
        this.place3 = null;
        this.places = -1;
        this.trip = -1;
        this.went = 0;
        this.attempts = 0;
        this.bad.clear();
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            this.ended = true;
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        who.withoutShovel(true);
        who.swimming(true);
        BoryaBed toward = who.bed();
        if (toward.carryIn() != null && toward.carryLook() != null && (gettingUp = BedShelter.fit(world3, toward.carryIn(), toward.carryLook(), who.getHeight())) != null) {
            double far = toward.takeFromHere() == null ? 0.0 : Math.sqrt(toward.carryIn().getSquaredDistance((Vec3i)toward.takeFromHere()));
            this.go(who, world3, new BedShelter.Place(toward.carryIn(), toward.carryLook(), gettingUp, false, far));
            return;
        }
        this.search(who, world3);
    }

    private void search(BoryaEntity who, ServerWorld world3) {
        BlockPos fromWhere = who.bed().takeFromHere();
        if (fromWhere == null) {
            fromWhere = who.getBlockPos();
        }
        if (who.getPos().distanceTo(Vec3d.ofCenter((Vec3i)fromWhere)) > 100.0) {
            this.placedNearby(who, world3, "унесло далеко от старого места");
            return;
        }
        this.place3 = null;
        this.search2 = true;
        this.canopy.search(who, fromWhere, this.bad);
    }

    private void go(BoryaEntity who, ServerWorld world3, BedShelter.Place whereTo) {
        this.place3 = whereTo;
        this.went = 0;
        this.places = -1;
        who.bed().carryIn(whereTo.head(), whereTo.look3());
        if (!who.WalkTo(whereTo.gettingUp())) {
            this.notSteppedTo(who, world3, "ноги не взяли цель");
            return;
        }
        this.trip = who.trip();
        McFriend.LOGGER.info("Боря: несу кровать — {}", whereTo.word());
    }

    @Override
    public void tick(BoryaEntity who) {
        World world;
        if (this.ended || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        if (!who.bed().carry2()) {
            this.ended = true;
            return;
        }
        if (this.search2) {
            this.canopy.tick(who);
            if (this.canopy.place3() != null) {
                this.search2 = false;
                this.go(who, world3, this.canopy.place3());
            } else if (this.canopy.no()) {
                this.search2 = false;
                this.placedNearby(who, world3, "навеса нет: " + this.canopy.result());
            }
            return;
        }
        if (this.place3 == null) {
            return;
        }
        if (this.places >= 0 || this.steppedTo2(who)) {
            if (this.go2(who)) {
                who.stop();
            }
            Vec3d goals2 = BoryaBed.middle(this.place3.head(), this.place3.look3());
            Gaze.eye3(who, goals2);
            this.gaze = who.eyes().point();
            if (++this.places >= 6 && (Gaze.asideTo((MobEntity)who, goals2) <= 15.0 || this.places >= 30)) {
                this.setDown2(who, world3);
            }
            return;
        }
        if (!this.go2(who)) {
            this.notSteppedTo(who, world3, String.format(Locale.ROOT, "ноги встали в %.1f бл от места", who.getPos().distanceTo(Vec3d.ofBottomCenter((Vec3i)this.place3.gettingUp()))));
            return;
        }
        if (++this.went > 1800) {
            who.stop();
            this.notSteppedTo(who, world3, "за 90 с не дошёл");
        }
    }

    private boolean steppedTo2(BoryaEntity who) {
        double dz;
        Vec3d toward = Vec3d.ofBottomCenter((Vec3i)this.place3.gettingUp());
        double dx = who.getX() - toward.x;
        return Math.sqrt(dx * dx + (dz = who.getZ() - toward.z) * dz) <= 1.0 && Math.abs(who.getY() - toward.y) <= 1.0;
    }

    private void setDown2(BoryaEntity who, ServerWorld world3) {
        BedShelter.Place m = this.place3;
        if (BedShelter.fit(world3, m.head(), m.look3(), who.getHeight()) == null || !BoryaBed.nobody(world3, who, m.head(), m.feet())) {
            this.notSteppedTo(who, world3, "место заняли");
            return;
        }
        double past = Gaze.asideTo((MobEntity)who, BoryaBed.middle(m.head(), m.look3()));
        who.bed().pastSetDown(past);
        McFriend.LOGGER.info(String.format(Locale.ROOT, "Боря: ставлю кровать — взгляд мимо места на %.0f° (поворачивался %d тиков)", past, this.places));
        Gaze.release2(who, this.gaze);
        this.gaze = null;
        who.swingHand(Hand.OFF_HAND);
        BoryaBed.setDown2(world3, who, who.bed().carry(), m.head(), m.look3());
        who.bed().setDown(who, m.head(), "под навес");
        if (who.getBoundingBox().intersects(new Box(m.head()).union(new Box(m.feet())))) {
            who.setPosition((double)m.head().getX() + 0.5, (double)m.head().getY() + 0.5625, (double)m.head().getZ() + 0.5);
        }
        this.ended = true;
    }

    private void notSteppedTo(BoryaEntity who, ServerWorld world3, String whySo) {
        McFriend.LOGGER.info("Боря: с кроватью до {} не дошёл — {}", (this.place3 == null ? "места" : this.place3.head().toShortString()), whySo);
        if (this.place3 != null) {
            this.bad.add(this.place3.head());
        }
        this.place3 = null;
        this.places = -1;
        this.trip = -1;
        Gaze.release2(who, this.gaze);
        this.gaze = null;
        if (++this.attempts >= 3) {
            this.placedNearby(who, world3, whySo);
            return;
        }
        this.search(who, world3);
    }

    private void placedNearby(BoryaEntity who, ServerWorld world3, String whySo) {
        who.bed().placedNearby(who, world3, whySo);
        this.ended = true;
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.go2(who)) {
            who.stop();
        }
        this.canopy.throwName2();
        who.withoutShovel(false);
        who.swimming(false);
        this.search2 = false;
        this.place3 = null;
        this.places = -1;
        this.trip = -1;
        Gaze.release2(who, this.gaze);
        this.gaze = null;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended;
    }

    private boolean go2(BoryaEntity who) {
        return this.trip >= 0 && who.trip() == this.trip;
    }
}

