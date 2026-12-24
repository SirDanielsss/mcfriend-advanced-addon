/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Task;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

public final class Ashore
implements Task {
    static final int RANK = 20;
    static final int INNER = 1;
    static final int OUTER = 3;
    static final int DOWN = 4;
    static final int UP = 3;
    static final double ALONG_STEPPED_TO = 3.5;
    static final int GO = 160;
    private Lines.Phrase phrase;
    private PlayerEntity you;
    private int trip = -1;
    private int wait2;

    @Override
    public String name() {
        return "вылез из воды";
    }

    @Override
    public int rank() {
        return 20;
    }

    @Override
    public String doing() {
        return this.phrase == null ? "" : "подходит к тебе";
    }

    @Override
    public boolean claims(BoryaEntity who) {
        return who.water().waitAlongWillReach() && !who.isTouchingWater();
    }

    @Override
    public void begin(BoryaEntity who) {
        BlockPos whereTo;
        this.you = who.water().whomDat();
        this.phrase = who.water().takeAlongWillReach();
        this.trip = -1;
        this.wait2 = 160;
        if (this.you == null || this.phrase == null) {
            this.phrase = null;
            return;
        }
        BlockPos blockPos = whereTo = who.mine().cannotBehindByYou() ? null : Spots.near((BlockView)who.getEntityWorld(), Spots.of(who.getEntityWorld()), this.you.getBlockPos(), 1, 3, 4, 3, who.getBlockPos(), who.getHeight());
        if (whereTo == null) {
            return;
        }
        who.hurry(false);
        who.swimming(false);
        who.withoutShovel(true);
        who.WalkTo(whereTo);
        this.trip = who.trip();
        McFriend.LOGGER.info("Боря: вылез из воды — подхожу к тебе, ты в {} бл", String.format(Locale.ROOT, "%.1f", Float.valueOf(who.distanceTo((Entity)this.you))));
    }

    @Override
    public void tick(BoryaEntity who) {
        boolean ALONG_STEPPED_TO;
        if (this.phrase == null) {
            return;
        }
        boolean bl = ALONG_STEPPED_TO = (double)who.distanceTo((Entity)this.you) <= 3.5;
        if (!ALONG_STEPPED_TO && this.go2(who) && --this.wait2 > 0) {
            return;
        }
        if (this.go2(who)) {
            who.stop();
        }
        this.trip = -1;
        who.water().sayOnPrepShore(who, this.phrase, this.you, ALONG_STEPPED_TO ? "подошёл к тебе" : "не дошёл до тебя");
        this.phrase = null;
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.go2(who)) {
            who.stop();
        }
        who.withoutShovel(false);
        this.phrase = null;
        this.you = null;
        this.trip = -1;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.phrase == null;
    }

    private boolean go2(BoryaEntity who) {
        return this.trip >= 0 && who.trip() == this.trip;
    }
}

