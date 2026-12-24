package net.donila.friend.task;

import java.util.Set;
import java.util.stream.Collectors;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class ShowsOre implements Task {
    static final int RANK = 11;
    static final int ON_PREP_MOVE = 30;
    static final int YOU_STANDS = 30;
    static final double YOU_I_WILL_GO = 0.6;
    static final int TRANSLATION = 40;
    static final int LONG = 200;
    static final int AFTER_PHRASE = 120;
    static final double OFF_FROM_ORE = 5.0;
    private Underground.Display show;
    private Player you;
    private int with;
    private int finishedSayingIn = -1;
    private boolean ended;
    private Vec3 youWhere;
    private int youStandsWith;
    private BlockPos towardOre;
    private int trip = -1;
    private boolean onPrepYouDat;
    private int againLeadIn;

    @Override
    public String name() {
        return "показывает руду";
    }

    @Override
    public String doing() {
        return this.towardOre != null ? "подошёл к руде" : "глядит на руду";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        return who.tasks().current() == this
            ? !this.ended
            : who.underGround().wait2() != null
                && Underground.free(who)
                && your(who) != null
                && !who.bubble().say()
                && !who.youDatNotSaw(this)
                && who.underGround().showFit(who, 5.0);
    }

    private static Player your(BoryaEntity who) {
        return who.level().getNearestPlayer(who.getX(), who.getY(), who.getZ(), 16.0, who2 -> EntitySelector.NO_SPECTATORS.test(who2) && who2.isAlive());
    }

    @Override
    public void begin(BoryaEntity who) {
        this.show = who.underGround().takeNow(who);
        this.you = your(who);
        this.with = who.tickCount;
        this.ended = this.show == null || this.you == null;
        this.towardOre = null;
        this.trip = -1;
        this.onPrepYouDat = false;
        this.againLeadIn = who.tickCount + 40;
        this.finishedSayingIn = -1;
        if (!this.ended) {
            this.youWhere = this.you.position();
            this.youStandsWith = who.tickCount;
            who.stop();
            who.crouch(true);
            who.lookForNowSay(this.show.point(), this);
            who.bubble().notFar(this, who.position(), 5.0);
            Set<String> need = this.show.need().contains("под")
                ? this.show.need().stream().filter(m -> !"под".equals(m)).collect(Collectors.toUnmodifiableSet())
                : this.show.need();
            if (!Remark.say2(who, this.show.kind(), this, this.show.need(), need, this.show.word(), this.show.gaze(), this.show.voice())) {
                who.bubble().withoutPlace(this);
                this.ended = true;
            } else {
                who.pickaxe().show(who, this.show.where(), Underground.ore(who.level().getBlockState(this.show.where())));
                McFriend.LOGGER.info("Боря: под землёй — показываю руду {}, {}", this.show.need(), this.show.where().toShortString());
            }
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!this.ended && this.show != null && this.you != null) {
            int now2 = who.tickCount;
            if (this.finishedSayingIn < 0 && !who.bubble().my(this)) {
                this.finishedSayingIn = now2;
            }

            Vec3 point = this.show.point();
            boolean GO = this.you.position().distanceTo(this.youWhere) > 0.6;
            if (GO) {
                this.youWhere = this.you.position();
                this.youStandsWith = now2;
                if (this.towardOre != null || now2 - this.with >= 30 && !who.bubble().my(this)) {
                    this.ended = true;
                    return;
                }
            }

            boolean lava = Lines.MINE_LAVA_BY.equals(this.show.kind()) || Lines.MINE_LAVA_BEHIND.equals(this.show.kind());
            if (this.towardOre == null && !GO && !lava && now2 - this.youStandsWith >= 30 && !who.bubble().say()) {
                this.towardOre = this.cellAtOre(who);
                if (this.towardOre == null) {
                    this.ended = true;
                    return;
                }

                who.crouch(false);
                who.sendTo(this.towardOre);
                this.trip = who.trip();
            }

            boolean byOre = this.towardOre != null && who.position().distanceTo(Vec3.atBottomCenterOf(this.towardOre)) <= 1.2;
            if (this.towardOre != null && !byOre) {
                Gaze.at(who, point);
            } else if (byOre) {
                who.crouch(true);
                if (now2 >= this.againLeadIn) {
                    this.onPrepYouDat = !this.onPrepYouDat;
                    this.againLeadIn = now2 + 40;
                }

                Gaze.at(who, this.onPrepYouDat ? this.you.getEyePosition() : point);
            } else {
                who.crouch(true);
                Gaze.at(who, point);
            }
        }
    }

    private BlockPos cellAtOre(BoryaEntity who) {
        BlockPos ore = this.show.where();
        Vec3 center = Vec3.atCenterOf(ore);
        BlockPos best = null;
        double bestTowardOre = Double.MAX_VALUE;

        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -2; dy <= 1; dy++) {
                for (int dz = -2; dz <= 2; dz++) {
                    BlockPos toward = ore.offset(dx, dy, dz);
                    if (!toward.equals(ore) && Terrain.standable(who.level(), toward, who.getBbHeight())) {
                        double towardOre = Vec3.atBottomCenterOf(toward).add(0.0, 0.5, 0.0).distanceTo(center);
                        if (best == null
                            || towardOre < bestTowardOre - 0.01
                            || towardOre < bestTowardOre + 0.01 && toward.distSqr(who.blockPosition()) < best.distSqr(who.blockPosition())) {
                            best = toward;
                            bestTowardOre = towardOre;
                        }
                    }
                }
            }
        }

        return best;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended
            || this.you == null
            || !this.you.isAlive()
            || who.distanceTo(this.you) > 16.0
            || who.tickCount - this.with > 200 && this.finishedSayingIn >= 0 && who.tickCount - this.finishedSayingIn > 120;
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }

        who.crouch(false);
        if (this.show != null) {
            Gaze.release2(who, this.show.point());
        }

        this.show = null;
        this.you = null;
        this.towardOre = null;
        this.trip = -1;
    }
}
