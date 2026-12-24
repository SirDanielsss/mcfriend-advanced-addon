/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Sights;
import net.donila.friend.task.Task;
import net.donila.friend.task.Threat;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;

public final class Afar
implements Task {
    static final int RANK = 1;
    static final double FAR = 32.0;
    static final int CHECK = 4;
    static final int AFTER_THAT = 20;
    private Entity who2;
    private boolean willSay;
    private int afterThat;
    private boolean ended = true;

    @Override
    public String name() {
        return "издали";
    }

    @Override
    public int rank() {
        return 1;
    }

    @Override
    public String doing() {
        return this.who2 == null ? "" : "смотрит на " + this.who2.getType().getName().getString();
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.age % 4 != 0) {
            return false;
        }
        if (who.notToTalk()) {
            return false;
        }
        if (who.water().occupied(who)) {
            return false;
        }
        if (who.weather().inDryByRain()) {
            return false;
        }
        Task now2 = who.tasks().current();
        if (now2 != null && !(now2 instanceof NothingToDo)) {
            return false;
        }
        return Afar.whomGen(who) != null;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.who2 = Afar.whomGen(who);
        this.willSay = false;
        this.afterThat = 20;
        boolean bl = this.ended = this.who2 == null;
        if (this.ended) {
            return;
        }
        Identifier kind = Lines.name(this.who2);
        long now2 = who.getEntityWorld().getTime();
        Lines.Phrase phrase = Lines.aboutIt(this.who2, who.met(), who.getEntityWorld().random);
        if (phrase.empty()) {
            this.ended = true;
            return;
        }
        who.said().willSay(kind, now2);
        who.met().met(kind);
        who.bubble().say2(phrase, this);
        who.eyes().look2(this.who2);
        who.eyes().antic(phrase.gazeBegan(), phrase.runThrough(0));
        this.willSay = true;
        McFriend.LOGGER.info("Боря: заметил издалека {} — «{}»", kind, phrase.text());
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.ended) {
            return;
        }
        if (this.who2 == null || !this.who2.isAlive() || this.who2.removed) {
            this.ended = true;
            return;
        }
        who.eyes().look2(this.who2);
        if (who.bubble().say()) {
            return;
        }
        if (--this.afterThat <= 0) {
            this.ended = true;
        }
    }

    @Override
    public void end(BoryaEntity who) {
        who.eyes().release2();
        this.who2 = null;
        this.ended = true;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended;
    }

    static Entity whomGen(BoryaEntity who) {
        long now2 = who.getEntityWorld().getTime();
        List<MobEntity> nearby = who.getEntityWorld().getEntitiesByClass(MobEntity.class, who.getBoundingBox().expand(32.0), who2 -> who2.isAlive() && Lines.fromAfar((Entity)who2) && !Threat.threat((Entity)who2) && (double)who2.distanceTo((Entity)who) <= Lines.fromAfarFar((Entity)who2) && who.said().may(Lines.name((Entity)who2), now2));
        MobEntity nearest2 = null;
        double nearest = 1024.0;
        for (MobEntity who2 : nearby) {
            double far = who2.squaredDistanceTo((Entity)who);
            if (!(far <= nearest) || !Sights.saw22((Entity)who, (Entity)who2)) continue;
            nearest = far;
            nearest2 = who2;
        }
        return nearest2;
    }
}

