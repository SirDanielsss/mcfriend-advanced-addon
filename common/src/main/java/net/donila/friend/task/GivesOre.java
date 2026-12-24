package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

public final class GivesOre implements Task {
    static final int RANK = 11;
    static final double NEAREST = 2.5;
    static final int LONG = 300;
    private Player you;
    private int with;
    private final Parcel parcel = new Parcel();
    private int trip = -1;
    private boolean ended;

    @Override
    public String name() {
        return "отдаёт твою руду";
    }

    @Override
    public String doing() {
        return "несёт тебе руду";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        return who.tasks().current() == this ? !this.ended : who.underGround().timeToFromGive(who) && Underground.free(who);
    }

    @Override
    public void begin(BoryaEntity who) {
        this.you = Underground.youForOre(who);
        this.with = who.tickCount;
        this.parcel.reset();
        this.trip = -1;
        this.ended = this.you == null;
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!this.ended && this.you != null) {
            if (who.distanceTo(this.you) <= 2.5) {
                who.stop();
                Gaze.at(who, this.you.getEyePosition());
                who.underGround().fromGive(who, this.you);
                this.ended = true;
            } else {
                if (this.parcel.timeTo(who, this.you.position(), 2.0)) {
                    BlockPos toward = Spots.near(who.level(), Spots.of(who.level()), this.you.blockPosition(), 1, 2, 2, 2, who.blockPosition(), who.getBbHeight());
                    this.parcel.towardYouDat(who, toward != null ? toward : this.you.blockPosition(), this.you.position(), 2.0);
                    this.trip = who.trip();
                }
            }
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended || this.you == null || !this.you.isAlive() || who.tickCount - this.with > 300;
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }

        Gaze.release2(who, this.you != null ? this.you.getEyePosition() : null);
        this.you = null;
        this.trip = -1;
    }
}
