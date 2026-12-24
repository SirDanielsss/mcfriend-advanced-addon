/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;

import java.util.EnumSet;
import net.donila.friend.entity.FriendEntity;
import net.donila.friend.shim.FuzzyTargeting;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class SearchGoal
extends Goal {
    private static final int RANGE_H = 12;
    private static final int RANGE_V = 5;
    private static final int WALK_BEFORE_PAUSE = 160;
    private static final int TURN_STEPS = 5;
    private static final float TURN_SPEED = 7.0f;
    private static final float HEAD_SIDE = 60.0f;
    private final FriendEntity friend;
    private Vec3d destination;
    private int walkTicks;
    private boolean pausing;
    private int turnStep;
    private float wantedBodyYaw;
    private int holdTicks;
    private float headOffset;
    private float headPitch;
    private int aimTicks;
    private boolean looked;

    public SearchGoal(FriendEntity friend) {
        this.friend = friend;
        this.setControls(EnumSet.of(Goal.Control.MOVE, Goal.Control.LOOK));
    }

    public boolean canStart() {
        return this.friend.isWorking() && this.friend.getMiningTarget() == null;
    }

    public boolean shouldContinue() {
        return this.canStart();
    }

    public boolean shouldRunEveryTick() {
        return true;
    }

    public void start() {
        this.pausing = false;
        this.walkTicks = 0;
        this.aimTicks = 0;
        this.headOffset = 0.0f;
        this.headPitch = 10.0f;
        this.pickDestination();
    }

    public void stop() {
        this.friend.getNavigation().stop();
        this.destination = null;
    }

    public void tick() {
        if (this.pausing) {
            this.lookAround();
        } else {
            this.walk();
        }
        this.holdGaze();
    }

    private void walk() {
        ++this.walkTicks;
        if ((this.destination == null || this.friend.getNavigation().isIdle()) && !this.pickDestination()) {
            this.beginLookAround();
            return;
        }
        if (this.walkTicks > 160) {
            this.beginLookAround();
            return;
        }
        if (--this.aimTicks <= 0) {
            this.headOffset = (this.friend.getRandom().nextFloat() - 0.5f) * 2.0f * 60.0f;
            this.headPitch = SearchGoal.tilt(this.friend);
            this.aimTicks = 12 + this.friend.getRandom().nextInt(10);
            this.looked = false;
        }
    }

    private boolean pickDestination() {
        Vec3d pos = FuzzyTargeting.find((PathAwareEntity)this.friend, (int)12, (int)5);
        if (pos == null) {
            pos = FuzzyTargeting.find((PathAwareEntity)this.friend, (int)4, (int)2);
        }
        if (pos == null) {
            this.destination = null;
            return false;
        }
        this.destination = pos;
        this.friend.getNavigation().startMovingTo(pos.x, pos.y, pos.z, 1.0);
        return true;
    }

    private void beginLookAround() {
        this.pausing = true;
        this.turnStep = 0;
        this.holdTicks = 0;
        this.headOffset = 0.0f;
        this.friend.getNavigation().stop();
        this.nextTurn();
    }

    private void lookAround() {
        float current = this.friend.getYaw(0.0f);
        float diff = MathHelper.subtractAngles((float)current, (float)this.wantedBodyYaw);
        if (Math.abs(diff) > 2.0f) {
            float next = current + MathHelper.clamp((float)diff, (float)-7.0f, (float)7.0f);
            this.friend.yaw = next;
            this.friend.setBodyYaw(next);
            this.looked = false;
            return;
        }
        if (--this.holdTicks > 0) {
            return;
        }
        ++this.turnStep;
        if (this.turnStep >= 5) {
            this.walkTicks = 0;
            this.aimTicks = 0;
            if (this.pickDestination()) {
                this.pausing = false;
            } else {
                this.turnStep = 0;
            }
            return;
        }
        this.nextTurn();
    }

    private void nextTurn() {
        float jitter = (this.friend.getRandom().nextFloat() - 0.5f) * 24.0f;
        this.wantedBodyYaw = this.friend.getYaw(0.0f) + 72.0f + jitter;
        this.headPitch = SearchGoal.tilt(this.friend);
        this.holdTicks = 8 + this.friend.getRandom().nextInt(8);
        this.looked = false;
    }

    private static float tilt(FriendEntity friend) {
        return switch (friend.getRandom().nextInt(4)) {
            case 0 -> -0f;
            case 1 -> 0f;
            default -> 14.0f;
        };
    }

    private void holdGaze() {
        float actual;
        float yaw = this.friend.getYaw(0.0f) + this.headOffset;
        double radYaw = Math.toRadians(yaw);
        double radPitch = Math.toRadians(this.headPitch);
        double horizontal = Math.cos(radPitch);
        Vec3d eye = new Vec3d(this.friend.getX(), this.friend.getEyeY(), this.friend.getZ());
        this.friend.getLookControl().lookAt(eye.x - Math.sin(radYaw) * horizontal * 8.0, eye.y - Math.sin(radPitch) * 8.0, eye.z + Math.cos(radYaw) * horizontal * 8.0);
        if (!this.looked && Math.abs(actual = MathHelper.subtractAngles((float)this.friend.getHeadYaw(), (float)yaw)) < 12.0f) {
            this.looked = true;
            this.friend.requestLook();
        }
    }
}

