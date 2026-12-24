package net.donila.friend.task;

import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

public final class Afar implements Task {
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
        return this.who2 == null ? "" : "смотрит на " + this.who2.getType().getDescription().getString();
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.tickCount % 4 != 0) {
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
        return now2 != null && !(now2 instanceof NothingToDo) ? false : whomGen(who) != null;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.who2 = whomGen(who);
        this.willSay = false;
        this.afterThat = 20;
        this.ended = this.who2 == null;
        if (!this.ended) {
            ResourceLocation kind = Lines.name(this.who2);
            long now2 = who.level().getGameTime();
            Lines.Phrase phrase = Lines.aboutIt(this.who2, who.met(), who.getRandom());
            if (phrase.empty()) {
                this.ended = true;
            } else {
                who.said().willSay(kind, now2);
                who.met().met(kind);
                who.bubble().say2(phrase, this);
                who.eyes().look2(this.who2);
                who.eyes().antic(phrase.gazeBegan(), phrase.runThrough(0));
                this.willSay = true;
                McFriend.LOGGER.info("Боря: заметил издалека {} — «{}»", kind, phrase.text());
            }
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!this.ended) {
            if (this.who2 != null && this.who2.isAlive() && !this.who2.isRemoved()) {
                who.eyes().look2(this.who2);
                if (!who.bubble().say()) {
                    if (--this.afterThat <= 0) {
                        this.ended = true;
                    }
                }
            } else {
                this.ended = true;
            }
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
        long now2 = who.level().getGameTime();
        List<Mob> nearby = who.level()
            .getEntitiesOfClass(
                Mob.class,
                who.getBoundingBox().inflate(32.0),
                actorValue -> actorValue.isAlive()
                    && Lines.fromAfar(actorValue)
                    && !Threat.threat(actorValue)
                    && actorValue.distanceTo(who) <= Lines.fromAfarFar(actorValue)
                    && who.said().may(Lines.name(actorValue), now2)
            );
        Entity nearest2 = null;
        double nearest = 1024.0;

        for (Mob who2 : nearby) {
            double far = who2.distanceToSqr(who);
            if (far <= nearest && Sights.saw22(who, who2)) {
                nearest = far;
                nearest2 = who2;
            }
        }

        return nearest2;
    }
}
