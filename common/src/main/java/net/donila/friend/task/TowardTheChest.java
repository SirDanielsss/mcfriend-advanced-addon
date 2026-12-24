package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;

final class TowardTheChest {
    static final int WILL_REACH_LONG = 1200;
    static final int BY_CHEST = 10;
    static final int CHEST = 4;
    private final double far;
    private BlockPos chest;
    private BlockPos opens;
    private boolean byChest;
    private boolean overflowOnly;
    private boolean movedOver;
    private long pauseTo;
    private long stepWith;
    private int trip = -1;
    private BlockPos sentOff;
    private long goNotEarly;
    private int notLeftPlace;
    private double farSentOff = Double.MAX_VALUE;
    private int chest2;
    int placed;

    TowardTheChest(double far) {
        this.far = far;
    }

    void began2(BoryaEntity who, BlockPos chest, long now2) {
        this.overflowOnly = who.hasBagOverflow();
        this.chest = chest;
        this.stepWith = now2;
        this.byChest = false;
        this.movedOver = false;
        this.trip = -1;
        this.sentOff = null;
        this.goNotEarly = 0L;
        this.notLeftPlace = 0;
        this.farSentOff = Double.MAX_VALUE;
        this.chest2 = 1;
        this.placed = 0;
    }

    BlockPos chest() {
        return this.chest;
    }

    TowardTheChest.Result tick(BoryaEntity who, ServerLevel world3, long now2) {
        if (this.overflowOnly && !who.hasBagOverflow()) return Result.READY;
        if (!Excess.whole(who, world3, this.chest)) {
            return this.next(who, world3, now2) ? TowardTheChest.Result.GO : this.finished(who);
        }

        if (!this.byChest) {
            if (!this.alongWillReach(who, this.chest, 1.8)) {
                if (now2 - this.stepWith <= 1200L && this.notLeftPlace < 3) {
                    return TowardTheChest.Result.GO;
                }

                McFriend.LOGGER.info("Боря: инвентарь — до сундука {} не дошёл", this.chest.toShortString());
                return TowardTheChest.Result.NOT_STEPPED_TO;
            } else {
                this.stop(who);
                Box.open(world3, this.chest);
                this.opens = this.chest;
                Gaze.eye3(who, Vec3.atCenterOf(this.chest));
                this.byChest = true;
                this.pauseTo = now2 + 10L;
                return TowardTheChest.Result.GO;
            }
        } else {
            Gaze.eye3(who, Vec3.atCenterOf(this.chest));
            if (now2 < this.pauseTo) {
                return TowardTheChest.Result.GO;
            } else if (!this.movedOver) {
                Container boxN = Box.at(world3, this.chest);
                int n = boxN == null ? 0 : Excess.placed2(who, boxN, Butchercraft.meatStock(world3, this.chest));
                this.placed += n;
                McFriend.LOGGER
                    .info(
                        "Боря: инвентарь — положил лишнее в сундук {}: {} шт., лишнего осталось мест {}",
                        new Object[]{this.chest.toShortString(), n, Excess.place(who)}
                    );
                who.swing(InteractionHand.MAIN_HAND);
                this.movedOver = true;
                this.pauseTo = now2 + 10L;
                return TowardTheChest.Result.GO;
            } else {
                this.closes2(world3);
                return this.next(who, world3, now2) ? TowardTheChest.Result.GO : this.finished(who);
            }
        }
    }

    private boolean next(BoryaEntity who, ServerLevel world3, long now2) {
        if (this.chest2 < 4 && Excess.place(who) != 0) {
            BlockPos other = this.overflowOnly ? who.inventory().chest(who, world3, this.far) : Excess.chest(who, world3, this.far);
            if (other == null) {
                return false;
            }

            int was = this.chest2;
            int placed = this.placed;
            this.began2(who, other, now2);
            this.chest2 = was + 1;
            this.placed = placed;
            return true;
        } else {
            return false;
        }
    }

    // Ничего не положил, а лишнее осталось: выбранное место не приняло (или в нём не нашлось места).
    // Для зовущего это то же, что «не дошёл»: пауза на этот сундук, иначе разгрузка берётся заново
    // каждые пару секунд, а забитый Боря не выкидывает хлам и не берёт еду.
    private TowardTheChest.Result finished(BoryaEntity who) {
        if (this.placed == 0 && !Excess.excess(who).isEmpty()) {
            McFriend.LOGGER.info("Боря: инвентарь — в сундук {} ничего не положил, лишнее осталось", this.chest == null ? "-" : this.chest.toShortString());
            return TowardTheChest.Result.NOT_STEPPED_TO;
        }

        return TowardTheChest.Result.READY;
    }

    boolean alongWillReach(BoryaEntity who, BlockPos whereTo, double nearest) {
        double dx = who.getX() - (whereTo.getX() + 0.5);
        double dz = who.getZ() - (whereTo.getZ() + 0.5);
        if (Math.hypot(dx, dz) <= nearest && Math.abs(who.getY() - whereTo.getY()) < 2.5) {
            return true;
        }

        boolean go2 = this.trip >= 0 && who.trip() == this.trip;
        boolean went = this.sentOff == null || this.sentOff.distSqr(whereTo) > 9.0;
        long now2 = who.level().getGameTime();
        if ((!go2 || went) && now2 >= this.goNotEarly) {
            double far = Math.hypot(dx, dz);
            if (!go2 && !went && this.trip >= 0 && far > this.farSentOff - 1.0) {
                this.notLeftPlace++;
            }

            if (who.sendTo(whereTo)) {
                this.trip = who.trip();
                this.sentOff = whereTo.immutable();
            } else {
                this.notLeftPlace++;
            }

            this.farSentOff = far;
            this.goNotEarly = now2 + 20L;
        }

        return false;
    }

    void anew(long now2) {
        this.trip = -1;
        this.sentOff = null;
        this.goNotEarly = 0L;
        this.notLeftPlace = 0;
        this.farSentOff = Double.MAX_VALUE;
        this.stepWith = now2;
    }

    boolean notLeftPlace(long now2) {
        return now2 - this.stepWith > 1200L || this.notLeftPlace >= 3;
    }

    void stop(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }

        this.trip = -1;
    }

    void closes2(ServerLevel world3) {
        if (this.opens != null) {
            Box.close(world3, this.opens);
            this.opens = null;
        }
    }

    enum Result {
        GO,
        READY,
        NOT_STEPPED_TO;
    }
}
