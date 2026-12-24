package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public final class PickaxeGrief implements Task {
    static final int RANK = 12;
    static final long NOT_FEW = 60L;
    static final long NOT_LONG = 120L;
    private long with;
    private boolean ended;
    private Vec3 hand;

    @Override
    public String name() {
        return "грустит о кирке хозяйки";
    }

    @Override
    public int rank() {
        return 12;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        return who.tasks().current() == this
            ? !this.ended
            : who.level() instanceof ServerLevel world3 && who.pickaxe().griefTo > world3.getGameTime() && !who.isInWater();
    }

    @Override
    public void begin(BoryaEntity who) {
        this.with = who.level().getGameTime();
        this.ended = false;
        who.stop();
        this.hand = LearnsToDig.whereHand(who);
        who.eyes().look2(this.hand, false);
        McFriend.LOGGER.info("Боря: кирка хозяйки сломалась — стою, грущу");
    }

    @Override
    public void tick(BoryaEntity who) {
        long now2 = who.level().getGameTime();
        who.stop();
        who.eyes().look2(this.hand, false);
        if (now2 >= who.pickaxe().griefTo && (!who.bubble().say() || now2 - this.with >= 120L)) {
            this.ended = true;
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended;
    }

    @Override
    public void end(BoryaEntity who) {
        who.pickaxe().griefTo = -1L;
        if (this.hand != null) {
            Gaze.release2(who, this.hand);
        }

        this.hand = null;
        McFriend.LOGGER.info("Боря: погрустил о кирке хозяйки {} с", (who.level().getGameTime() - this.with) / 20L);
    }
}
