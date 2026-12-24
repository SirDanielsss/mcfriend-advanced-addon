package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;

public final class Separation {
    static final double APART = 60.0;
    static final long LONG = 12000L;
    static final double MET = 8.0;
    static final long WAIT_MET = 3600L;
    static final int TIME_N_IN = 20;
    private long apart;
    private long nearbyWith = -1L;

    public long apart() {
        return this.apart;
    }

    public void apart(long tick2) {
        this.apart = tick2;
        this.nearbyWith = -1L;
    }

    public void tick(BoryaEntity who) {
        if (!who.level().isClientSide() && who.tickCount % 20 == 0) {
            Player you = who.level()
                .getNearestPlayer(who.getX(), who.getY(), who.getZ(), -1.0, who2 -> EntitySelector.NO_SPECTATORS.test(who2) && who2.isAlive());
            if (you != null) {
                double far = who.distanceTo(you);
                long now2 = who.level().getGameTime();
                if (far > 60.0) {
                    this.nearbyWith = -1L;
                    if (!wait2(who)) {
                        this.apart += 20L;
                    }
                } else if (this.apart < 12000L) {
                    this.apart = 0L;
                    this.nearbyWith = -1L;
                } else {
                    if (this.nearbyWith < 0L) {
                        this.nearbyWith = now2;
                    }

                    if (far <= 8.0 && !who.isSleeping() && !who.inFaint() && Sights.sawYouDat(who, you)) {
                        long minutes = this.apart / 1200L;
                        if (Remark.say2(who, Lines.LONG_PATH, null)) {
                            McFriend.LOGGER.info("Боря: долго шёл к тебе — {} мин врозь, дошёл: радуюсь", minutes);
                            this.apart = 0L;
                            this.nearbyWith = -1L;
                        }
                    } else {
                        if (now2 - this.nearbyWith > 3600L) {
                            McFriend.LOGGER.info("Боря: долгая разлука — пришёл ближе {} бл, а встречи нет 3 мин: забыл", 60);
                            this.apart = 0L;
                            this.nearbyWith = -1L;
                        }
                    }
                }
            }
        }
    }

    static boolean wait2(BoryaEntity who) {
        return who.byHome() || who.mine().cannotBehindByYou() || who.isSleeping();
    }

    public void save(CompoundTag tag) {
        tag.putLong("РазлукаВрозь", this.apart);
    }

    public void load(CompoundTag tag) {
        this.apart = tag.getLong("РазлукаВрозь");
        this.nearbyWith = -1L;
    }
}
