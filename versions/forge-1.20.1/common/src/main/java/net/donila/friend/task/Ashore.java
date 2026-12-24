package net.donila.friend.task;

import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

public final class Ashore implements Task {
    static final int RANK = 20;
    static final int INNER = 1;
    static final int OUTER = 3;
    static final int DOWN = 4;
    static final int UP = 3;
    static final double ALONG_STEPPED_TO = 3.5;
    static final int GO = 160;
    private Lines.Phrase phrase;
    private Player you;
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
        return who.water().waitAlongWillReach() && !who.isInWater();
    }

    @Override
    public void begin(BoryaEntity who) {
        this.you = who.water().whomDat();
        this.phrase = who.water().takeAlongWillReach();
        this.trip = -1;
        this.wait2 = 160;
        if (this.you != null && this.phrase != null) {
            BlockPos whereTo = who.mine().cannotBehindByYou()
                ? null
                : Spots.near(who.level(), Spots.of(who.level()), this.you.blockPosition(), 1, 3, 4, 3, who.blockPosition(), who.getBbHeight());
            if (whereTo != null) {
                who.hurry(false);
                who.swimming(false);
                who.withoutShovel(true);
                who.sendTo(whereTo);
                this.trip = who.trip();
                McFriend.LOGGER.info("Боря: вылез из воды — подхожу к тебе, ты в {} бл", String.format(Locale.ROOT, "%.1f", who.distanceTo(this.you)));
            }
        } else {
            this.phrase = null;
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.phrase != null) {
            boolean ALONG_STEPPED_TO = who.distanceTo(this.you) <= 3.5;
            if (ALONG_STEPPED_TO || !this.go2(who) || --this.wait2 <= 0) {
                if (this.go2(who)) {
                    who.stop();
                }

                this.trip = -1;
                who.water().sayOnPrepShore(who, this.phrase, this.you, ALONG_STEPPED_TO ? "подошёл к тебе" : "не дошёл до тебя");
                this.phrase = null;
            }
        }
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
