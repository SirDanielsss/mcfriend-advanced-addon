package net.donila.friend.entity;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;

final class Steering extends MoveControl {
    private boolean ownMove;

    Steering(Mob mob) {
        super(mob);
    }

    void move(float AHEAD, float aside, double speed) {
        this.strafeForwards = AHEAD;
        this.strafeRight = aside;
        this.speedModifier = speed;
        this.operation = MoveControl.Operation.STRAFE;
        this.ownMove = true;
    }

    public void setWantedPosition(double x, double y, double z, double speed) {
        super.setWantedPosition(x, y, z, speed);
        if (this.afloat()) {
            this.operation = MoveControl.Operation.MOVE_TO;
        }
    }

    public void tick() {
        if (this.operation == MoveControl.Operation.JUMPING && this.afloat()) {
            this.operation = MoveControl.Operation.WAIT;
        }

        Hop hop = this.mob.getJumpControl() instanceof Hop own ? own : null;
        boolean ours = hop != null && hop.pressed();
        boolean moving = this.operation == MoveControl.Operation.MOVE_TO;
        boolean aside = this.operation == MoveControl.Operation.STRAFE;
        if (aside && this.ownMove) {
            this.mob.setSpeed((float)(this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED)));
            this.mob.setZza(this.strafeForwards);
            this.mob.setXxa(this.strafeRight);
            this.operation = MoveControl.Operation.WAIT;
        } else {
            super.tick();
        }

        this.ownMove = false;
        if (!aside) {
            this.mob.setXxa(0.0F);
        }

        if (hop != null && moving && !ours && this.operation == MoveControl.Operation.JUMPING && Hop.needless(this.mob, this.wantedY)) {
            hop.release();
            this.operation = MoveControl.Operation.MOVE_TO;
        }
    }

    private boolean afloat() {
        return this.mob.isInWater() || this.mob.isInLava() || this.mob.onClimbable();
    }
}
