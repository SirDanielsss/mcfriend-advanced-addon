/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.minecraft.world.event.GameEvent;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.perception.Ears;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.Vec3d;

final class Watches {
    static final double NEAREST = 10.0;
    static final int TOP_OFF_FROM = 160;
    static final int TOP_TO = 300;
    static final int YOU_GETTING_UP = 40;
    static final int ON_PREP_BLOCK = 30;
    static final int TRANSLATION_ACROSS_PREP = 10;
    static final int BLOCK = 3;
    static final int BLOCK_BEHIND = 200;
    static final int GETTING_UP = 80;
    static final double MOVED = 0.03;
    static final int SAW_EVERY = 10;
    private int piggyBank;
    private int top;
    private boolean bored;
    private long wasTick = -1L;
    private Vec3d youWas;
    private long movedIn = -4611686018427387904L;
    private Vec3d block;
    private long blockIn = -4611686018427387904L;
    private long translationIn = -4611686018427387904L;
    private final LongArrayList block2 = new LongArrayList();
    private boolean saw22;
    private boolean look3;
    private boolean crouch;
    private boolean sits;

    Watches() {
    }

    boolean occupied() {
        return this.look3;
    }

    boolean crouch() {
        return this.crouch;
    }

    boolean sits() {
        boolean wasThere = this.sits;
        this.sits = false;
        return wasThere;
    }

    void tick(BoryaEntity who, PlayerEntity you, boolean may, boolean eyeMy) {
        boolean onPrepYouDat;
        boolean nearby;
        Ears.Sound sound;
        long now2 = who.getEntityWorld().getTime();
        if (this.wasTick >= 0L && now2 - this.wasTick > 1L) {
            this.byWas((int)Math.min(now2 - this.wasTick - 1L, Integer.MAX_VALUE));
        }
        this.wasTick = now2;
        while ((sound = who.ears().take2(now2, z2 -> Watches.yourBlock(who, z2))) != null) {
            this.blockIn = now2;
            this.block2.add(now2);
            if (now2 - this.translationIn < 10L) continue;
            this.block = sound.where();
            this.translationIn = now2;
        }
        while (!this.block2.isEmpty() && now2 - this.block2.getLong(0) > 200L) {
            this.block2.removeLong(0);
        }
        if (you != null) {
            if (this.youWas != null && you.getPos().squaredDistanceTo(this.youWas) > 9.0E-4) {
                this.movedIn = now2;
            }
            this.youWas = you.getPos();
        }
        boolean bl = nearby = you != null && !you.isSpectator() && (double)you.distanceTo((Entity)who) <= 10.0;
        if (!nearby) {
            this.saw22 = false;
        } else if (who.age % 10 == 0) {
            this.saw22 = who.canSee((Entity)you);
        }
        boolean onPrepBlock = now2 - this.blockIn < 30L;
        boolean work = now2 - this.blockIn < 80L && (this.crouch || this.block2.size() >= 3);
        boolean bl2 = onPrepYouDat = nearby && this.saw22 && now2 - this.movedIn < 40L;
        if (!may || this.bored || !onPrepBlock && !work && !onPrepYouDat) {
            this.stopDoing(who, eyeMy);
            this.byWas(1);
            return;
        }
        if (this.top == 0) {
            this.top = 160 + who.getEntityWorld().random.nextInt(141);
        }
        if (++this.piggyBank >= this.top) {
            this.bored = true;
            this.block2.clear();
            this.stopDoing(who, eyeMy);
            McFriend.LOGGER.info("Боря: насмотрелся на тебя за {} с, занимаюсь своим", (this.piggyBank / 20));
            return;
        }
        if (!this.look3) {
            McFriend.LOGGER.info("Боря: слежу за тобой — {}", (onPrepBlock ? "твой блок" : (work ? "ты строишь" : "ты бегаешь рядом")));
        }
        this.look3 = true;
        if (work != this.crouch) {
            this.crouch = work;
            this.sits = work;
            who.crouch(work);
            McFriend.LOGGER.info("Боря: {}", (work ? "присел смотреть, как ты строишь" : "встал: ты больше не строишь"));
        }
        if (onPrepBlock || you == null) {
            who.eyes().look2(this.block, false);
        } else {
            who.eyes().look2((Entity)you);
        }
    }

    private void byWas(int howMany) {
        this.piggyBank = Math.max(0, this.piggyBank - howMany);
        if (this.piggyBank == 0) {
            this.bored = false;
            this.top = 0;
        }
    }

    private void stopDoing(BoryaEntity who, boolean eyeMy) {
        if (this.look3 && eyeMy) {
            who.eyes().release2();
        }
        if (this.crouch) {
            who.crouch(false);
        }
        this.look3 = false;
        this.crouch = false;
    }

    void ended() {
        this.look3 = false;
        this.crouch = false;
    }

    private static boolean yourBlock(BoryaEntity who, Ears.Sound z2) {
        return z2.who2() instanceof PlayerEntity && (z2.thisName((RegistryEntry.Reference<GameEvent>)GameEvent.BLOCK_PLACE) || z2.thisName((RegistryEntry.Reference<GameEvent>)GameEvent.BLOCK_DESTROY)) && z2.where().distanceTo(new Vec3d(who.getX(), who.getEyeY(), who.getZ())) <= 10.0;
    }
}

