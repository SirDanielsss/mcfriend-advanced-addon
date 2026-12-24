/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Set;
import java.util.stream.Collectors;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.donila.friend.task.Underground;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;

public final class ShowsOre
implements Task {
    static final int RANK = 11;
    static final int ON_PREP_MOVE = 30;
    static final int YOU_STANDS = 30;
    static final double YOU_I_WILL_GO = 0.6;
    static final int TRANSLATION = 40;
    static final int LONG = 200;
    static final int AFTER_PHRASE = 120;
    static final double OFF_FROM_ORE = 5.0;
    private Underground.Display show;
    private PlayerEntity you;
    private int with;
    private int finishedSayingIn = -1;
    private boolean ended;
    private Vec3d youWhere;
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
        if (who.tasks().current() == this) {
            return !this.ended;
        }
        return who.underGround().wait2() != null && Underground.free(who) && ShowsOre.your(who) != null && !who.bubble().say() && !who.youDatNotSaw(this) && who.underGround().showFit(who, 5.0);
    }

    private static PlayerEntity your(BoryaEntity who) {
        return who.getEntityWorld().getClosestPlayer(who.getX(), who.getY(), who.getZ(), 16.0, who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2) && who2.isAlive());
    }

    @Override
    public void begin(BoryaEntity who) {
        Set<String> need;
        this.show = who.underGround().takeNow(who);
        this.you = ShowsOre.your(who);
        this.with = who.age;
        this.ended = this.show == null || this.you == null;
        this.towardOre = null;
        this.trip = -1;
        this.onPrepYouDat = false;
        this.againLeadIn = who.age + 40;
        this.finishedSayingIn = -1;
        if (this.ended) {
            return;
        }
        this.youWhere = this.you.getPos();
        this.youStandsWith = who.age;
        who.stop();
        who.crouch(true);
        who.lookForNowSay(this.show.point(), this);
        who.bubble().notFar(this, who.getPos(), 5.0);
        Set<String> set = need = this.show.need().contains("под") ? this.show.need().stream().filter(m -> !"под".equals(m)).collect(Collectors.toUnmodifiableSet()) : this.show.need();
        if (!Remark.say2(who, this.show.kind(), this, this.show.need(), need, this.show.word(), this.show.gaze(), this.show.voice())) {
            who.bubble().withoutPlace(this);
            this.ended = true;
            return;
        }
        who.pickaxe().show(who, this.show.where(), Underground.ore(who.getEntityWorld().getBlockState(this.show.where())));
        McFriend.LOGGER.info("Боря: под землёй — показываю руду {}, {}", this.show.need(), this.show.where().toShortString());
    }

    @Override
    public void tick(BoryaEntity who) {
        boolean byOre;
        boolean lava;
        boolean GO;
        if (this.ended || this.show == null || this.you == null) {
            return;
        }
        int now2 = who.age;
        if (this.finishedSayingIn < 0 && !who.bubble().my(this)) {
            this.finishedSayingIn = now2;
        }
        Vec3d point = this.show.point();
        boolean bl = GO = this.you.getPos().distanceTo(this.youWhere) > 0.6;
        if (GO) {
            this.youWhere = this.you.getPos();
            this.youStandsWith = now2;
            if (this.towardOre != null || now2 - this.with >= 30 && !who.bubble().my(this)) {
                this.ended = true;
                return;
            }
        }
        boolean bl2 = lava = Lines.MINE_LAVA_BY.equals(this.show.kind()) || Lines.MINE_LAVA_BEHIND.equals(this.show.kind());
        if (!(this.towardOre != null || GO || lava || now2 - this.youStandsWith < 30 || who.bubble().say())) {
            this.towardOre = this.cellAtOre(who);
            if (this.towardOre == null) {
                this.ended = true;
                return;
            }
            who.crouch(false);
            who.WalkTo(this.towardOre);
            this.trip = who.trip();
        }
        boolean bl3 = byOre = this.towardOre != null && who.getPos().distanceTo(Vec3d.ofBottomCenter((Vec3i)this.towardOre)) <= 1.2;
        if (this.towardOre != null && !byOre) {
            Gaze.at((MobEntity)who, point);
            return;
        }
        if (byOre) {
            who.crouch(true);
            if (now2 >= this.againLeadIn) {
                this.onPrepYouDat = !this.onPrepYouDat;
                this.againLeadIn = now2 + 40;
            }
            Gaze.at((MobEntity)who, this.onPrepYouDat ? new Vec3d(this.you.getX(), this.you.getEyeY(), this.you.getZ()) : point);
            return;
        }
        who.crouch(true);
        Gaze.at((MobEntity)who, point);
    }

    private BlockPos cellAtOre(BoryaEntity who) {
        BlockPos ore = this.show.where();
        Vec3d center = Vec3d.ofCenter((Vec3i)ore);
        BlockPos best = null;
        double bestTowardOre = Double.MAX_VALUE;
        for (int dx = -2; dx <= 2; ++dx) {
            for (int dy = -2; dy <= 1; ++dy) {
                for (int dz = -2; dz <= 2; ++dz) {
                    BlockPos toward = ore.add(dx, dy, dz);
                    if (toward.equals(ore) || !Terrain.standable((BlockView)who.getEntityWorld(), toward, who.getHeight())) continue;
                    double towardOre = Vec3d.ofBottomCenter((Vec3i)toward).add(0.0, 0.5, 0.0).distanceTo(center);
                    if (best != null && !(towardOre < bestTowardOre - 0.01) && (!(towardOre < bestTowardOre + 0.01) || !(toward.getSquaredDistance((Vec3i)who.getBlockPos()) < best.getSquaredDistance((Vec3i)who.getBlockPos())))) continue;
                    best = toward;
                    bestTowardOre = towardOre;
                }
            }
        }
        return best;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended || this.you == null || !this.you.isAlive() || (double)who.distanceTo((Entity)this.you) > 16.0 || who.age - this.with > 200 && this.finishedSayingIn >= 0 && who.age - this.finishedSayingIn > 120;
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

