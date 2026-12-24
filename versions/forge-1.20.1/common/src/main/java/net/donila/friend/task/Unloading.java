package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

public final class Unloading implements Task {
    static final int RANK = 1;
    static final int LOOK_EVERY = 20;
    static final int NO_CHEST = 180;
    static final double FAR = 64.0;
    private final TowardTheChest trip = new TowardTheChest(64.0);
    private BlockPos decision;
    private long lookIn = -4611686018427387904L;
    private boolean ended;

    @Override
    public String name() {
        return "кладёт лишнее в сундук";
    }

    @Override
    public String doing() {
        return this.trip.chest() == null ? "" : "сундук " + this.trip.chest().toShortString();
    }

    @Override
    public int rank() {
        return 1;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.tasks().current() == this) {
            return !this.ended;
        }

        if (!who.ordered() && !who.isSleeping() && !who.isInWater() && !who.inFaint() && who.level() instanceof ServerLevel world3) {
            Task now2 = who.tasks().current();
            if (now2 != null && !(now2 instanceof NothingToDo) && !(now2 instanceof HomeIdle)) {
                return false;
            }

            long t = world3.getGameTime();
            if (t - this.lookIn < 20L) {
                return this.decision != null;
            }

            this.lookIn = t;
            this.decision = null;
            if (who.home().home() != null && who.stockBlock().byOwnHome(who) && (Excess.place(who) >= 9 || Excess.hasMeatToStore(who))) {
                this.decision = who.inventory().chest(who, world3, 64.0);
                if (this.decision == null) {
                    this.lookIn = t + 180L;
                }

                return this.decision != null;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    @Override
    public void begin(BoryaEntity who) {
        this.ended = false;
        long now2 = who.level().getGameTime();
        if (this.decision == null) {
            this.ended = true;
        } else {
            McFriend.LOGGER.info("Боря: инвентарь — лишнего {} мест, несу в сундук {}", Excess.place(who), this.decision.toShortString());
            this.trip.began2(who, this.decision, now2);
            this.decision = null;
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!this.ended && who.level() instanceof ServerLevel world3) {
            long var5 = world3.getGameTime();
            switch (this.trip.tick(who, world3, var5)) {
                case GO:
                default:
                    break;
                case READY:
                    this.ended = true;
                    break;
                case NOT_STEPPED_TO:
                    who.inventory().notSteppedTo(var5);
                    this.ended = true;
            }
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended;
    }

    @Override
    public void end(BoryaEntity who) {
        this.trip.stop(who);
        if (who.level() instanceof ServerLevel world3) {
            this.trip.closes2(world3);
        }

        if (this.trip.placed > 0) {
            who.inventory().unloaded();
        }

        this.trip.placed = 0;
        this.lookIn = who.level().getGameTime();
    }
}
