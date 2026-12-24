/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import net.donila.friend.entity.FriendEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.math.Box;

public class PickUpGoal
extends Goal {
    private static final double SEARCH_RANGE = 10.0;
    private static final double GRAB_RANGE = 3.2;
    private static final int GIVE_UP_TICKS = 100;
    private static final int CANDIDATES = 3;
    private final FriendEntity friend;
    private ItemEntity target;
    private int walkedTicks;
    private int failedMoves;

    public PickUpGoal(FriendEntity friend) {
        this.friend = friend;
        this.setControls(EnumSet.of(Goal.Control.MOVE, Goal.Control.LOOK));
    }

    public boolean canStart() {
        this.target = this.nearest();
        return this.target != null;
    }

    public boolean shouldContinue() {
        return this.target != null && this.target.isAlive() && !this.target.removed && this.walkedTicks < 100;
    }

    public void start() {
        this.walkedTicks = 0;
        this.failedMoves = 0;
    }

    public void stop() {
        this.target = null;
        this.friend.getNavigation().stop();
    }

    public boolean shouldRunEveryTick() {
        return true;
    }

    public void tick() {
        if (this.target == null) {
            return;
        }
        this.friend.getLookControl().lookAt((Entity)this.target, 30.0f, 30.0f);
        if (this.friend.squaredDistanceTo((Entity)this.target) <= 10.240000000000002) {
            this.friend.collect(this.target);
            this.target = null;
            return;
        }
        ++this.walkedTicks;
        if (this.friend.getNavigation().isNearPathStartPos()) {
            this.target = null;
            return;
        }
        if (!this.friend.getNavigation().isIdle()) {
            return;
        }
        if (!this.friend.getNavigation().startMovingTo((Entity)this.target, 1.1) && ++this.failedMoves > 3) {
            this.target = null;
        }
    }

    private ItemEntity nearest() {
        Box around = this.friend.getBoundingBox().expand(10.0, 4.0, 10.0);
        List<ItemEntity> items = this.friend.getEntityWorld().getEntitiesByClass(ItemEntity.class, around, item -> item.isAlive() && !item.cannotPickup() && !item.getStack().isEmpty() && this.friend.canGather(item.getStack()));
        items.sort(Comparator.comparingDouble(arg_0 -> ((FriendEntity)this.friend).squaredDistanceTo(arg_0)));
        int checked = 0;
        for (ItemEntity item2 : items) {
            if (checked++ >= 3) break;
            if (!this.friend.canWalkTo(item2.getBlockPos())) continue;
            return item2;
        }
        return null;
    }
}

