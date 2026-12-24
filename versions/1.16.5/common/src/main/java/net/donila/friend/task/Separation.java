/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Sights;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.predicate.entity.EntityPredicates;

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
        if (who.getEntityWorld().isClient() || who.age % 20 != 0) {
            return;
        }
        PlayerEntity you = who.getEntityWorld().getClosestPlayer(who.getX(), who.getY(), who.getZ(), -1.0, who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2) && who2.isAlive());
        if (you == null) {
            return;
        }
        double far = who.distanceTo((Entity)you);
        long now2 = who.getEntityWorld().getTime();
        if (far > 60.0) {
            this.nearbyWith = -1L;
            if (!Separation.wait2(who)) {
                this.apart += 20L;
            }
            return;
        }
        if (this.apart < 12000L) {
            this.apart = 0L;
            this.nearbyWith = -1L;
            return;
        }
        if (this.nearbyWith < 0L) {
            this.nearbyWith = now2;
        }
        if (far <= 8.0 && !who.isSleeping() && !who.inFaint() && Sights.sawYouDat((Entity)who, (Entity)you)) {
            long minutes = this.apart / 1200L;
            if (Remark.say2(who, Lines.LONG_PATH, null)) {
                McFriend.LOGGER.info("Боря: долго шёл к тебе — {} мин врозь, дошёл: радуюсь", minutes);
                this.apart = 0L;
                this.nearbyWith = -1L;
            }
            return;
        }
        if (now2 - this.nearbyWith > 3600L) {
            McFriend.LOGGER.info("Боря: долгая разлука — пришёл ближе {} бл, а встречи нет 3 мин: забыл", 60);
            this.apart = 0L;
            this.nearbyWith = -1L;
        }
    }

    static boolean wait2(BoryaEntity who) {
        return who.byHome() || who.mine().cannotBehindByYou() || who.isSleeping();
    }

    public void save(NbtCompound tag) {
        tag.putLong("РазлукаВрозь", this.apart);
    }

    public void load(NbtCompound tag) {
        this.apart = tag.getLong("РазлукаВрозь");
        this.nearbyWith = -1L;
    }
}

