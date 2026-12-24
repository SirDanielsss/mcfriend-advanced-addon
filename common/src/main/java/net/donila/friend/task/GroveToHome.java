package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

final class GroveToHome {
    static final int LONG = 2400;
    static final double STEPPED_TO = 1.0;
    private int began;
    private final Parcel parcel = new Parcel();

    void began2(BoryaEntity who) {
        this.began = who.tickCount;
        this.parcel.reset();
        McFriend.LOGGER.info("Боря: роща — посадил всё, иду домой");
    }

    boolean tick(ServerLevel world3, BoryaEntity who) {
        HomeMemory.Home home = who.home().home();
        if (home == null) {
            return true;
        } else if (!(BlockStock.offFromEdgeHome(home, who.getX(), who.getZ()) <= 1.0) && who.tickCount - this.began <= 2400) {
            BlockPos ts = BlockPos.containing(home.x(), home.lower(), home.z());
            this.parcel.toward(who, ts, Vec3.atBottomCenterOf(ts), 2.0);
            return false;
        } else {
            McFriend.LOGGER.info("Боря: роща — {}", who.tickCount - this.began > 2400 ? "домой не дошёл за 2 минуты" : "дома");
            this.stop(who);
            return true;
        }
    }

    void stop(BoryaEntity who) {
        if (this.parcel.go2(who)) {
            who.stop();
        }
    }
}
