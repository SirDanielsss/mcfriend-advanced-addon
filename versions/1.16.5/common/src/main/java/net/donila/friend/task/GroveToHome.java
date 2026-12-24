/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.task.BlockStock;
import net.donila.friend.task.Parcel;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;

final class GroveToHome {
    static final int LONG = 2400;
    static final double STEPPED_TO = 1.0;
    private int began;
    private final Parcel parcel = new Parcel();

    GroveToHome() {
    }

    void began2(BoryaEntity who) {
        this.began = who.age;
        this.parcel.reset();
        McFriend.LOGGER.info("Боря: роща — посадил всё, иду домой");
    }

    boolean tick(ServerWorld world3, BoryaEntity who) {
        HomeMemory.Home home = who.home().home();
        if (home == null) {
            return true;
        }
        if (BlockStock.offFromEdgeHome(home, who.getX(), who.getZ()) <= 1.0 || who.age - this.began > 2400) {
            McFriend.LOGGER.info("Боря: роща — {}", (who.age - this.began > 2400 ? "домой не дошёл за 2 минуты" : "дома"));
            this.stop(who);
            return true;
        }
        BlockPos ts = new BlockPos((double)home.x(), (double)home.lower(), (double)home.z());
        this.parcel.toward(who, ts, Vec3d.ofBottomCenter((Vec3i)ts), 2.0);
        return false;
    }

    void stop(BoryaEntity who) {
        if (this.parcel.go2(who)) {
            who.stop();
        }
    }
}

