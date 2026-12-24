package net.donila.friend.task;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

final class Planter {
    static final double HAND = 4.0;
    static final int PAUSE = 12;
    static final int TOWARD_HOLE_PLANT = 400;
    private final List<Grove.SeedHole> plan = new ArrayList<>();
    private Grove.SeedHole now2;
    private int pause;
    private int began;
    private int planted;
    private final Parcel parcel = new Parcel();

    void began2(ServerLevel world3, BoryaEntity who, Grove grove) {
        this.reset();
        this.plan.addAll(grove.plan(world3, who, who.getRandom()));
        McFriend.LOGGER.info("Боря: роща — сажать {} лунок, саженцев с собой {}", this.plan.size(), Grove.inSack(who));
    }

    boolean empty() {
        return this.plan.isEmpty() && this.now2 == null;
    }

    int planted() {
        return this.planted;
    }

    void reset() {
        this.plan.clear();
        this.now2 = null;
        this.pause = 0;
        this.planted = 0;
        this.parcel.reset();
    }

    void stop(BoryaEntity who) {
        if (this.parcel.go2(who)) {
            who.stop();
        }
    }

    boolean tick(ServerLevel world3, BoryaEntity who, Grove grove) {
        if (this.pause > 0) {
            this.pause--;
            return false;
        }

        if (this.now2 == null) {
            if (this.plan.isEmpty()) {
                return true;
            }

            this.now2 = this.plan.remove(0);
            this.began = who.tickCount;
            this.parcel.reset();
        }

        BlockPos ts = this.now2.where().get(0);
        Vec3 whereTo = this.now2.where().size() > 1 ? Vec3.atLowerCornerOf(ts).add(1.0, 0.5, 1.0) : Vec3.atCenterOf(ts);
        if (who.getEyePosition().distanceTo(whereTo) > 4.0) {
            if (who.tickCount - this.began > 400) {
                McFriend.LOGGER.info("Боря: роща — до лунки {} не дошёл, следующая", ts.toShortString());
                this.now2 = null;
                return false;
            } else {
                this.parcel.toward(who, ts, whereTo, 1.5);
                return false;
            }
        } else {
            this.stop(who);
            if (grove.planted(world3, who, this.now2)) {
                this.planted++;
            }

            this.now2 = null;
            this.pause = 12;
            return false;
        }
    }
}
