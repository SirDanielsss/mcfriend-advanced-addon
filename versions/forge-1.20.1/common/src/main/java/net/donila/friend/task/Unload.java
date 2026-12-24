package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;

public final class Unload implements Task {
    static final int RANK = 12;
    static final int LOOK_EVERY = 20;
    static final double BACK_FAR_NO = 64.0;
    static final long BREAK_TIME_BEHIND_ME = 600L;
    private TowardTheChest trip = new TowardTheChest(64.0);
    private Unload.Step step2;
    private BlockPos decision;
    private Inventory.Request decisionRequest;
    private boolean button;
    private boolean behindMe;
    private ItemEntity thing2;
    private long lookIn = -4611686018427387904L;
    private long finishedBehindMeIn = -4611686018427387904L;
    private boolean ended;

    @Override
    public String name() {
        return "идёт разгрузиться";
    }

    @Override
    public String doing() {
        return this.step2 == Unload.Step.BACK ? "назад за вещью" : (this.trip.chest() == null ? "" : "к сундуку " + this.trip.chest().toShortString());
    }

    @Override
    public int rank() {
        return 12;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.tasks().current() == this) {
            return !this.ended;
        }

        if (!who.ordered() && !who.isSleeping() && !who.isInWater() && !who.inFaint() && who.level() instanceof ServerLevel world3) {
            Task var8 = who.tasks().current();
            long t = world3.getGameTime();
            if (who.hasBagOverflow()) {
                if (t - this.lookIn < 100L) return false;
                this.lookIn = t;
                this.decision = who.inventory().chest(who, world3, 64.0);
                this.decisionRequest = null;
                return this.decision != null;
            }
            Inventory.Request z2 = who.inventory().request();
            if (z2 != null && t - z2.whenName() <= 40L && interrupted(var8)) {
                BlockPos chest = who.inventory().chest(who, world3, z2.far());
                if (chest != null) {
                    this.decision = chest;
                    this.decisionRequest = z2;
                    return true;
                }
            }

            if (!who.switched("ходить за мной") || !(var8 instanceof Follow) || t - this.finishedBehindMeIn < 600L) {
                return false;
            }

            if (t - this.lookIn < 20L) {
                return false;
            }

            this.lookIn = t;
            if (Excess.packed(who) && Excess.place(who) != 0) {
                BlockPos chest = who.inventory().chest(who, world3, 32.0);
                if (chest == null) {
                    this.lookIn = t + 80L;
                    return false;
                } else {
                    this.decision = chest;
                    this.decisionRequest = null;
                    return true;
                }
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private static boolean interrupted(Task now2) {
        return now2 == null
            || now2 instanceof Wood
            || now2 instanceof Eat
            || now2 instanceof PicksUpOre
            || now2 instanceof Pickup
            || now2 instanceof Follow
            || now2 instanceof NothingToDo
            || now2 instanceof HomeIdle
            || now2 instanceof AtEntrance;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.ended = false;
        this.step2 = Unload.Step.TOWARD_CHEST;
        long now2 = who.level().getGameTime();
        if (this.decision == null) {
            this.ended = true;
        } else {
            Inventory.Request z2 = this.decisionRequest;
            this.behindMe = z2 == null;
            this.button = z2 == null || z2.button();
            this.thing2 = z2 == null ? null : z2.thing2();
            this.trip = new TowardTheChest(who.hasBagOverflow() ? 64.0 : z2 == null ? 32.0 : z2.far());
            this.trip.began2(who, this.decision, now2);
            who.inventory().tookOffRequest();
            who.hurry(this.button);
            Player you = Inventory.you(who);
            if (you != null && !who.angry()) {
                who.answer2(this.button ? Lines.INV_CAUGHT_UP : Lines.INV_HOME, you);
            }

            McFriend.LOGGER
                .info(
                    "Боря: инвентарь — иду разгрузиться в сундук {}{}{}",
                    new Object[]{
                        this.decision.toShortString(),
                        this.button ? ", с «Иди за мной» — потом догоню" : "",
                        this.thing2 == null ? "" : ", потом назад за " + this.thing2.getItem().getHoverName().getString()
                    }
                );
            this.decision = null;
            this.decisionRequest = null;
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!this.ended && who.level() instanceof ServerLevel world3) {
            long var5 = world3.getGameTime();
            if (this.step2 == Unload.Step.TOWARD_CHEST) {
                switch (this.trip.tick(who, world3, var5)) {
                    case GO:
                    default:
                        break;
                    case READY:
                        this.back(who, var5);
                        break;
                    case NOT_STEPPED_TO:
                        who.inventory().chestUnreachable(who, this.trip.chest(), var5);
                        this.ended = true;
                }
            } else if (this.thing2 != null && this.thing2.isAlive()) {
                Gaze.eye3(who, this.thing2);
                if (Pickup.tookOut2(who, this.thing2)) {
                    this.trip.stop(who);
                    who.pull(this.thing2);
                    this.ended = true;
                } else {
                    if (!this.trip.alongWillReach(who, this.thing2.blockPosition(), 1.2) && this.trip.notLeftPlace(var5)) {
                        McFriend.LOGGER.info("Боря: инвентарь — назад к {} не дошёл, дело найдёт само", this.thing2.getItem().getHoverName().getString());
                        this.ended = true;
                    }
                }
            } else {
                this.ended = true;
            }
        }
    }

    private void back(BoryaEntity who, long now2) {
        if (this.thing2 != null && this.thing2.isAlive() && !(this.thing2.distanceTo(who) > 64.0)) {
            this.step2 = Unload.Step.BACK;
            this.trip.anew(now2);
        } else {
            this.ended = true;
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

        if (this.thing2 != null) {
            Gaze.release2(who, this.thing2);
        }

        if (this.trip.placed > 0) {
            who.inventory().unloaded();
        }

        if (this.behindMe) {
            this.finishedBehindMeIn = who.level().getGameTime();
        }

        who.hurry(false);
        this.trip.placed = 0;
        this.thing2 = null;
        this.step2 = null;
    }

    private enum Step {
        TOWARD_CHEST,
        BACK;
    }
}
