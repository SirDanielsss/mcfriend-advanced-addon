/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Excess;
import net.minecraft.inventory.Inventory;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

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

    Result tick(BoryaEntity who, ServerWorld world3, long now2) {
        if (this.overflowOnly && !who.hasBagOverflow()) return Result.READY;
        if (!Excess.whole(world3, this.chest)) {
            return this.next(who, world3, now2) ? Result.GO : Result.READY;
        }
        if (!this.byChest) {
            if (!this.alongWillReach(who, this.chest, 1.8)) {
                if (now2 - this.stepWith > 1200L || this.notLeftPlace >= 3) {
                    McFriend.LOGGER.info("Боря: инвентарь — до сундука {} не дошёл", this.chest.toShortString());
                    return Result.NOT_STEPPED_TO;
                }
                return Result.GO;
            }
            this.stop(who);
            Box.open((World)world3, this.chest);
            this.opens = this.chest;
            Gaze.eye3(who, Vec3d.ofCenter((Vec3i)this.chest));
            this.byChest = true;
            this.pauseTo = now2 + 10L;
            return Result.GO;
        }
        Gaze.eye3(who, Vec3d.ofCenter((Vec3i)this.chest));
        if (now2 < this.pauseTo) {
            return Result.GO;
        }
        if (!this.movedOver) {
            Inventory boxN = Box.at((World)world3, this.chest);
            int n = boxN == null ? 0 : Excess.placed2(who, boxN);
            this.placed += n;
            McFriend.LOGGER.info("Боря: инвентарь — положил лишнее в сундук {}: {} шт., лишнего осталось мест {}", new Object[]{this.chest.toShortString(), n, Excess.place(who)});
            who.swingHand(Hand.MAIN_HAND);
            this.movedOver = true;
            this.pauseTo = now2 + 10L;
            return Result.GO;
        }
        this.closes2(world3);
        return this.next(who, world3, now2) ? Result.GO : Result.READY;
    }

    private boolean next(BoryaEntity who, ServerWorld world3, long now2) {
        if (this.chest2 >= 4 || Excess.place(who) == 0) {
            return false;
        }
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
    }

    boolean alongWillReach(BoryaEntity who, BlockPos whereTo, double nearest) {
        double dz;
        double dx = who.getX() - ((double)whereTo.getX() + 0.5);
        if (Math.hypot(dx, dz = who.getZ() - ((double)whereTo.getZ() + 0.5)) <= nearest && Math.abs(who.getY() - (double)whereTo.getY()) < 2.5) {
            return true;
        }
        boolean go2 = this.trip >= 0 && who.trip() == this.trip;
        boolean went = this.sentOff == null || this.sentOff.getSquaredDistance((Vec3i)whereTo) > 9.0;
        long now2 = who.getEntityWorld().getTime();
        if ((!go2 || went) && now2 >= this.goNotEarly) {
            double far = Math.hypot(dx, dz);
            if (!go2 && !went && this.trip >= 0 && far > this.farSentOff - 1.0) {
                ++this.notLeftPlace;
            }
            if (who.WalkTo(whereTo)) {
                this.trip = who.trip();
                this.sentOff = whereTo.toImmutable();
            } else {
                ++this.notLeftPlace;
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

    void closes2(ServerWorld world3) {
        if (this.opens != null) {
            Box.close((World)world3, this.opens);
            this.opens = null;
        }
    }

    static enum Result {
        GO,
        READY,
        NOT_STEPPED_TO;

    }
}

