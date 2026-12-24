/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Parcel;
import net.donila.friend.task.Grove;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;

final class Planter {
    static final double HAND = 4.0;
    static final int PAUSE = 12;
    static final int TOWARD_HOLE_PLANT = 400;
    private final List<Grove.SeedHole> plan = new ArrayList<Grove.SeedHole>();
    private Grove.SeedHole now2;
    private int pause;
    private int began;
    private int planted;
    private final Parcel parcel = new Parcel();

    Planter() {
    }

    void began2(ServerWorld world3, BoryaEntity who, Grove grove) {
        this.reset();
        this.plan.addAll(grove.plan(world3, who, who.getEntityWorld().random));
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

    boolean tick(ServerWorld world3, BoryaEntity who, Grove grove) {
        Vec3d whereTo;
        if (this.pause > 0) {
            --this.pause;
            return false;
        }
        if (this.now2 == null) {
            if (this.plan.isEmpty()) {
                return true;
            }
            this.now2 = this.plan.remove(0);
            this.began = who.age;
            this.parcel.reset();
        }
        BlockPos ts = this.now2.where().get(0);
        Vec3d vec3d = whereTo = this.now2.where().size() > 1 ? Vec3d.of((Vec3i)ts).add(1.0, 0.5, 1.0) : Vec3d.ofCenter((Vec3i)ts);
        if (new Vec3d(who.getX(), who.getEyeY(), who.getZ()).distanceTo(whereTo) > 4.0) {
            if (who.age - this.began > 400) {
                McFriend.LOGGER.info("Боря: роща — до лунки {} не дошёл, следующая", ts.toShortString());
                this.now2 = null;
                return false;
            }
            this.parcel.toward(who, ts, whereTo, 1.5);
            return false;
        }
        this.stop(who);
        if (grove.planted(world3, who, this.now2)) {
            ++this.planted;
        }
        this.now2 = null;
        this.pause = 12;
        return false;
    }
}

