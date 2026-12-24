package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

public final class SaplingsIntoChest implements Task {
    static final int RANK = 1;
    public static final String NAME = "кладёт саженцы в сундук";
    static final int LOOK_EVERY = 40;
    private BlockPos decision;
    private boolean ended;
    private long lookIn = -4611686018427387904L;
    private final ToTheChest chest = new ToTheChest();

    @Override
    public String name() {
        return "кладёт саженцы в сундук";
    }

    @Override
    public int rank() {
        return 1;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.tasks().current() == this) {
            return !this.ended;
        }

        if (who.level() instanceof ServerLevel world3 && Grove.free(who)) {
            long now2 = world3.getGameTime();
            Grove grove = who.grove();
            boolean track = grove.hold2(now2);
            if (now2 - this.lookIn < 40L && !track) {
                return this.decision != null;
            } else {
                this.lookIn = now2;
                this.decision = null;
                HomeMemory.Home home = who.home().home();
                if (home == null || Grove.inSack(who) == 0 || !track && !who.stockBlock().byOwnHome(who)) {
                    return false;
                } else if (!grove.plantMoreStill(world3) && !grove.timeToPlanted(world3, who)) {
                    this.decision = Grove.chestWithPlace(world3, who, home);
                    return this.decision != null;
                } else {
                    return false;
                }
            }
        } else {
            return false;
        }
    }

    @Override
    public void begin(BoryaEntity who) {
        this.ended = this.decision == null;
        who.grove().release2();
        if (!this.ended) {
            this.chest.began2(who, this.decision);
            McFriend.LOGGER.info("Боря: роща — несу {} саженцев в сундук {}", Grove.inSack(who), this.decision.toShortString());
        }

        this.decision = null;
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!this.ended && who.level() instanceof ServerLevel world3) {
            ToTheChest.Result result = this.chest.tick(world3, who, boxN -> Box.move(who.bag(), boxN, Grove::sapling, Integer.MAX_VALUE));
            if (result != ToTheChest.Result.GO) {
                McFriend.LOGGER
                    .info("Боря: роща — саженцы в сундук: {}, с собой осталось {}", result == ToTheChest.Result.READY ? "положил" : "не дошёл", Grove.inSack(who));
                this.ended = true;
            }
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended;
    }

    @Override
    public void end(BoryaEntity who) {
        if (who.level() instanceof ServerLevel world3) {
            this.chest.closes2(world3);
            this.lookIn = world3.getGameTime();
        }

        this.chest.stop(who);
        this.ended = false;
    }

    @Override
    public String doing() {
        return this.chest.chest() == null ? "" : "к сундуку " + this.chest.chest().toShortString();
    }
}
