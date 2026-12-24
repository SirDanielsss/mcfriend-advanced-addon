package net.donila.friend.task;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class BedCarry implements Task {
    static final int RANK = 15;
    static final int GO = 1800;
    static final int ATTEMPTS = 3;
    static final double STEPPED_TO = 1.0;
    static final double FAR = 100.0;
    private final BedShelter canopy = new BedShelter();
    private final Set<BlockPos> bad = new HashSet<>();
    private BedShelter.Place place3;
    private int places = -1;
    private Vec3 gaze;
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
        return who.level() instanceof ServerLevel && who.bed().carry2();
    }

    @Override
    public void begin(BoryaEntity who) {
        this.ended = false;
        this.search2 = false;
        this.place3 = null;
        this.places = -1;
        this.trip = -1;
        this.went = 0;
        this.attempts = 0;
        this.bad.clear();
        if (who.level() instanceof ServerLevel world3) {
            who.withoutShovel(true);
            who.swimming(true);
            BoryaBed toward = who.bed();
            if (toward.carryIn() != null && toward.carryLook() != null) {
                BlockPos gettingUp = BedShelter.fit(world3, toward.carryIn(), toward.carryLook(), who.getBbHeight());
                if (gettingUp != null) {
                    double far = toward.takeFromHere() == null ? 0.0 : Math.sqrt(toward.carryIn().distSqr(toward.takeFromHere()));
                    this.go(who, world3, new BedShelter.Place(toward.carryIn(), toward.carryLook(), gettingUp, false, far));
                    return;
                }
            }

            this.search(who, world3);
        } else {
            this.ended = true;
        }
    }

    private void search(BoryaEntity who, ServerLevel world3) {
        BlockPos fromWhere = who.bed().takeFromHere();
        if (fromWhere == null) {
            fromWhere = who.blockPosition();
        }

        if (who.position().distanceTo(Vec3.atCenterOf(fromWhere)) > 100.0) {
            this.placedNearby(who, world3, "унесло далеко от старого места");
        } else {
            this.place3 = null;
            this.search2 = true;
            this.canopy.search(who, fromWhere, this.bad);
        }
    }

    private void go(BoryaEntity who, ServerLevel world3, BedShelter.Place whereTo) {
        this.place3 = whereTo;
        this.went = 0;
        this.places = -1;
        who.bed().carryIn(whereTo.head(), whereTo.look3());
        if (!who.sendTo(whereTo.gettingUp())) {
            this.notSteppedTo(who, world3, "ноги не взяли цель");
        } else {
            this.trip = who.trip();
            McFriend.LOGGER.info("Боря: несу кровать — {}", whereTo.word());
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!this.ended && who.level() instanceof ServerLevel world3) {
            if (!who.bed().carry2()) {
                this.ended = true;
            } else if (this.search2) {
                this.canopy.tick(who);
                if (this.canopy.place3() != null) {
                    this.search2 = false;
                    this.go(who, world3, this.canopy.place3());
                } else if (this.canopy.no()) {
                    this.search2 = false;
                    this.placedNearby(who, world3, "навеса нет: " + this.canopy.result());
                }
            } else if (this.place3 != null) {
                if (this.places < 0 && !this.steppedTo2(who)) {
                    if (!this.go2(who)) {
                        this.notSteppedTo(
                            who,
                            world3,
                            String.format(Locale.ROOT, "ноги встали в %.1f бл от места", who.position().distanceTo(Vec3.atBottomCenterOf(this.place3.gettingUp())))
                        );
                    } else {
                        if (++this.went > 1800) {
                            who.stop();
                            this.notSteppedTo(who, world3, "за 90 с не дошёл");
                        }
                    }
                } else {
                    if (this.go2(who)) {
                        who.stop();
                    }

                    Vec3 goals2 = BoryaBed.middle(this.place3.head(), this.place3.look3());
                    Gaze.eye3(who, goals2);
                    this.gaze = who.eyes().point();
                    if (++this.places >= 6 && (Gaze.asideTo(who, goals2) <= 15.0 || this.places >= 30)) {
                        this.setDown2(who, world3);
                    }
                }
            }
        }
    }

    private boolean steppedTo2(BoryaEntity who) {
        Vec3 toward = Vec3.atBottomCenterOf(this.place3.gettingUp());
        double dx = who.getX() - toward.x;
        double dz = who.getZ() - toward.z;
        return Math.sqrt(dx * dx + dz * dz) <= 1.0 && Math.abs(who.getY() - toward.y) <= 1.0;
    }

    private void setDown2(BoryaEntity who, ServerLevel world3) {
        BedShelter.Place m = this.place3;
        if (BedShelter.fit(world3, m.head(), m.look3(), who.getBbHeight()) != null && BoryaBed.nobody(world3, who, m.head(), m.feet())) {
            double past = Gaze.asideTo(who, BoryaBed.middle(m.head(), m.look3()));
            who.bed().pastSetDown(past);
            McFriend.LOGGER.info(String.format(Locale.ROOT, "Боря: ставлю кровать — взгляд мимо места на %.0f° (поворачивался %d тиков)", past, this.places));
            Gaze.release2(who, this.gaze);
            this.gaze = null;
            who.swing(InteractionHand.OFF_HAND);
            BoryaBed.setDown2(world3, who, who.bed().carry(), m.head(), m.look3());
            who.bed().setDown(who, m.head(), "под навес");
            if (who.getBoundingBox().intersects(new AABB(m.head()).minmax(new AABB(m.feet())))) {
                who.setPos(m.head().getX() + 0.5, m.head().getY() + 0.5625, m.head().getZ() + 0.5);
            }

            this.ended = true;
        } else {
            this.notSteppedTo(who, world3, "место заняли");
        }
    }

    private void notSteppedTo(BoryaEntity who, ServerLevel world3, String whySo) {
        McFriend.LOGGER.info("Боря: с кроватью до {} не дошёл — {}", this.place3 == null ? "места" : this.place3.head().toShortString(), whySo);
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
        } else {
            this.search(who, world3);
        }
    }

    private void placedNearby(BoryaEntity who, ServerLevel world3, String whySo) {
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
