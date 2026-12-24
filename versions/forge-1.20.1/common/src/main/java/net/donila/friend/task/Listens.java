package net.donila.friend.task;

import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class Listens implements Task {
    static final int RANK = 11;
    static final int LONG = 120;
    static final int FREEZES = 25;
    static final int LISTEN_OFF_FROM = 20;
    static final int LISTEN_TO = 40;
    private int sayIn;
    private boolean willSay;
    static final double YOU_I_WILL_GO = 0.6;
    static final double BETWEEN = 1.5;
    static final double HUDDLES = 1.2;
    private Mob mob;
    private Vec3 sound;
    private Player you;
    private boolean notAfraid;
    private boolean ended;
    private int with;
    private Vec3 youWhere;
    private int youIWillGoIn;
    private int trip = -1;
    private boolean onPrepPlace;

    @Override
    public String name() {
        return "прислушивается";
    }

    @Override
    public String doing() {
        return this.notAfraid ? "встал между тобой и звуком" : "жмётся к тебе";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        return who.tasks().current() == this ? !this.ended : who.underGround().heard(who) != null;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.mob = who.underGround().takeHeard();
        this.you = Underground.you(who);
        this.with = who.tickCount;
        this.ended = this.mob == null || this.you == null;
        this.trip = -1;
        this.onPrepPlace = false;
        this.youIWillGoIn = -1;
        if (!this.ended) {
            who.underGround().listen(who, this.mob);
            who.enemy().lookedAround2(this.mob);
            this.sound = this.mob.getEyePosition();
            this.notAfraid = Underground.notAfraid(who, this.mob);
            this.youWhere = this.you.position();
            who.stop();
            who.eyes().look2(this.sound, false);
            this.willSay = false;
            this.sayIn = this.with + 20 + who.getRandom().nextInt(21);
            McFriend.LOGGER
                .info(
                    "Боря: под землёй слышу злого, не вижу — {} в {} бл: {}",
                    new Object[]{
                        this.mob.getType().getDescription().getString(),
                        String.format(Locale.ROOT, "%.1f", this.mob.distanceTo(who)),
                        this.notAfraid ? "встаю между тобой и звуком" : "жмусь к тебе"
                    }
                );
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!this.ended && this.you != null) {
            who.eyes().fight(this.notAfraid ? 10 : 15);
            Gaze.at(who, this.sound);
            boolean iWillGo = this.you.position().distanceTo(this.youWhere) > 0.6;
            if (iWillGo && this.youIWillGoIn < 0) {
                this.youIWillGoIn = who.tickCount;
            }

            if (!this.willSay && (who.tickCount >= this.sayIn || this.youIWillGoIn >= 0 && who.tickCount - this.youIWillGoIn >= 25)) {
                this.willSay = true;
                long early = who.underGround().aboutItKindEarly(who, this.mob);
                boolean said = early < 0L && Underground.sayAboutItAngry(who, this.mob, this, false, this.notAfraid);
                if (said) {
                    who.underGround().aboutItKindWillSay(who, this.mob);
                }

                McFriend.LOGGER
                    .info(
                        "Боря: дослушал — слышно злых, не видных: {}{}",
                        who.enemy().listenUnseen(),
                        said ? "" : (early >= 0L ? ", промолчал: про этот вид говорил " + early + " с назад" : ", промолчал")
                    );
            }

            if (iWillGo) {
                if (who.tickCount - this.youIWillGoIn >= 25) {
                    this.ended = true;
                }
            } else {
                if (this.trip < 0 && !this.onPrepPlace && who.tickCount - this.with >= 10) {
                    BlockPos place3 = this.place3(who);
                    if (place3 != null && !(who.position().distanceTo(Vec3.atBottomCenterOf(place3)) <= 0.8)) {
                        who.sendTo(place3);
                        this.trip = who.trip();
                    } else {
                        this.onPrepPlace = true;
                    }
                }
            }
        }
    }

    private BlockPos place3(BoryaEntity who) {
        Vec3 tr = this.you.position();
        Vec3 towardSound = this.sound.subtract(tr).multiply(1.0, 0.0, 1.0);
        if (towardSound.length() < 0.001) {
            towardSound = who.position().subtract(tr).multiply(1.0, 0.0, 1.0);
        }

        if (towardSound.length() < 0.001) {
            return null;
        }

        Vec3 point = tr.add(towardSound.normalize().scale(this.notAfraid ? 1.5 : -1.2));
        BlockPos ts = BlockPos.containing(point);
        BlockPos best = null;
        double nearest = Double.MAX_VALUE;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos toward = ts.offset(dx, dy, dz);
                    if (!toward.equals(this.you.blockPosition()) && Terrain.standable(who.level(), toward, who.getBbHeight())) {
                        double far = Vec3.atBottomCenterOf(toward).distanceToSqr(point);
                        if (far < nearest) {
                            nearest = far;
                            best = toward;
                        }
                    }
                }
            }
        }

        return best;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended || this.you == null || !this.you.isAlive() || this.mob == null || who.tickCount - this.with > 120 || who.enemy().saw2(this.mob);
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }

        if (this.sound != null) {
            Gaze.release2(who, this.sound);
        }

        this.mob = null;
        this.you = null;
        this.trip = -1;
    }
}
