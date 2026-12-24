package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mind.Settings;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

final class Idle {
    private final boolean head;
    private final float turnRange;
    private static final double LOOK_DISTANCE = 8.0;
    private static final float TURN_MOST = 135.0F;
    private static final float PITCH_MOST = 35.0F;
    private static final float PITCH_STEP = 4.0F;
    private static final double STEP_SPEED = 0.8;
    private static final double STEP_DONE = 0.25;
    private static final double STEP_SLOW_FROM = 0.8;
    private static final double STEP_SLOWEST = 0.4;
    private static final int STEP_LIMIT = 40;
    private static final int AFTER_STEP_MIN = 8;
    private static final int AFTER_STEP_MAX = 20;
    private int nextTurn;
    private boolean looking;
    private float yaw;
    private float pitch;
    private float shownPitch;
    private BlockPos step;
    private int stepTicks;
    private Spots.Columns columns;

    Idle() {
        this(true);
    }

    Idle(boolean head) {
        this(head, TURN_MOST);
    }

    Idle(boolean head, float turnRange) {
        this.head = head;
        this.turnRange = turnRange;
    }

    void reset(BoryaEntity who, Spots.Columns columns) {
        this.columns = columns;
        this.looking = false;
        this.step = null;
        this.nextTurn = this.interval(who);
    }

    boolean stepping() {
        return this.step != null;
    }

    void halt() {
        this.step = null;
        this.looking = false;
    }

    void tick(BoryaEntity who, boolean mayStep) {
        if (who.eyes().lookedAround()) {
            this.step = null;
            this.looking = false;
        } else if (this.step != null) {
            this.shuffle(who);
        } else {
            if (--this.nextTurn <= 0) {
                this.nextTurn = this.interval(who);
                if (mayStep && who.getRandom().nextDouble() < Settings.get().idleStepAsideChance()) {
                    BlockPos spot = Spots.aside(who.level(), this.columns, who);
                    if (spot != null && who.weather().inDryByRain() && !(who.level() instanceof ServerLevel world3 && Shelter.dry(world3, spot))) {
                        spot = null;
                    }

                    if (spot != null) {
                        this.step = spot;
                        this.stepTicks = 0;
                        this.shuffle(who);
                        return;
                    }
                }

                this.turn(who);
            }

            if (this.looking && this.head) {
                this.shownPitch = this.shownPitch + Mth.clamp(this.pitch - this.shownPitch, -4.0F, 4.0F);
                Vec3 eye = who.getEyePosition();
                Gaze.at(who, eye.add(Vec3.directionFromRotation(this.shownPitch, this.yaw).scale(8.0)));
            }
        }
    }

    private void turn(BoryaEntity who) {
        this.yaw = who.yBodyRot + (who.getRandom().nextFloat() * 2.0F - 1.0F) * this.turnRange;
        this.pitch = (who.getRandom().nextFloat() - who.getRandom().nextFloat()) * 35.0F;
        if (!this.looking) {
            this.shownPitch = who.getXRot();
            this.looking = true;
        }
    }

    private void shuffle(BoryaEntity who) {
        Vec3 centre = Vec3.atBottomCenterOf(this.step);
        double dx = centre.x - who.getX();
        double dz = centre.z - who.getZ();
        double gap = Math.sqrt(dx * dx + dz * dz);
        if (!(gap <= 0.25) && ++this.stepTicks <= 40) {
            double speed = 0.8 * Mth.clamp(gap / 0.8, 0.4, 1.0);
            who.getMoveControl().setWantedPosition(centre.x, centre.y, centre.z, speed);
            if (this.head) {
                who.getLookControl().setLookAt(centre.x, who.getEyeY(), centre.z);
            }
        } else {
            this.step = null;
            this.looking = false;
            this.nextTurn = 8 + who.getRandom().nextInt(13);
        }
    }

    private int interval(BoryaEntity who) {
        Settings settings = Settings.get();
        int least = settings.idleLookAroundMinTicks();
        int most = settings.idleLookAroundMaxTicks();
        return least + who.getRandom().nextInt(most - least + 1);
    }
}
