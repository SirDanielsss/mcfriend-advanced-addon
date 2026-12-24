/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.donila.friend.shim.Stacks;

import java.util.Locale;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Drops;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Grumble;
import net.donila.friend.task.Task;
import net.donila.friend.task.Eat;
import net.donila.friend.task.GivesWay;
import net.donila.friend.task.Flowers;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;

public final class Fish {
    public static final long MINUTE = 1200L;
    static final long WAIT = 300L;
    private long waitTo = -1L;
    private Gift gift2;
    private long takeIn = Long.MIN_VALUE;
    private UUID takeOffFrom;

    public boolean task2(BoryaEntity.PickedUp p) {
        return Fish.fish(p.what()) && p.offFrom() != null && p.offFrom().getUuid().equals(this.takeOffFrom) && p.whenName() >= this.takeIn && p.whenName() - this.takeIn <= 1200L;
    }

    public static boolean fish(ItemStack what) {
        return what.getItem() == Items.COD || what.getItem() == Items.COOKED_COD || what.getItem() == Items.SALMON || what.getItem() == Items.COOKED_SALMON || what.getItem() == Items.TROPICAL_FISH;
    }

    public static boolean aboutItFish(Lines.Phrase phrase) {
        return phrase != null && !phrase.empty() && phrase.text().toLowerCase(Locale.ROOT).contains("сколько дашь рыбы");
    }

    public void willSay(BoryaEntity who, Lines.Phrase phrase) {
        if (!Fish.aboutItFish(phrase)) {
            return;
        }
        this.waitTo = who.getEntityWorld().getTime() + (long)Math.round(phrase.lasts() * 20.0f) + 1200L;
        this.gift2 = null;
        McFriend.LOGGER.info("Боря: сказал про рыбу — минуту жду рыбу, до тика {}", this.waitTo);
    }

    public boolean wait2(long now2) {
        return this.waitTo >= 0L && now2 <= this.waitTo;
    }

    public void pickedUp(BoryaEntity who, Drops.Taken take) {
        Eat food;
        long now2 = who.getEntityWorld().getTime();
        if (!this.wait2(now2) || take.from() == null || !Fish.fish(take.what())) {
            return;
        }
        this.waitTo = -1L;
        this.takeIn = now2;
        this.takeOffFrom = take.from().getUuid();
        Task task2 = who.tasks().current();
        if (task2 instanceof Eat && (food = (Eat)task2).asked3()) {
            McFriend.LOGGER.info("Боря: рыба — ответ на просьбу еды, без «я в деле»");
            return;
        }
        if (Flowers.trouble(who)) {
            McFriend.LOGGER.info("Боря: рыба молча, беда: {}", (task2 == null ? "-" : task2.name()));
            return;
        }
        if (task2 instanceof Follow && !Flowers.free(who)) {
            who.eyes().antic(9, 1.5f);
            this.gift2 = new Gift(Stacks.copyWithCount(take.what(), 1), take.from(), now2 + 200L);
            McFriend.LOGGER.info("Боря: рыба на ходу: улыбка, встанете за 10 с — «я в деле»");
            return;
        }
        if (!(Flowers.free(who) || task2 instanceof Grumble || task2 instanceof GivesWay)) {
            who.eyes().antic(9, 1.5f);
            McFriend.LOGGER.info("Боря: рыба молча, занят: {}", (task2 == null ? "-" : task2.name()));
            return;
        }
        this.gift2 = new Gift(Stacks.copyWithCount(take.what(), 1), take.from(), now2 + 300L);
        McFriend.LOGGER.info("Боря: рыба — сейчас «я в деле»");
    }

    boolean existsGift(long now2) {
        if (this.gift2 != null && now2 > this.gift2.to()) {
            this.gift2 = null;
        }
        return this.gift2 != null;
    }

    Gift gift2() {
        return this.gift2;
    }

    void forgets() {
        this.gift2 = null;
    }

    public void reset() {
        this.waitTo = -1L;
        this.gift2 = null;
    }

    public void save(NbtCompound tag) {
        tag.putLong("РыбаДо", this.waitTo);
    }

    public void load(NbtCompound tag) {
        this.waitTo = tag.contains("РыбаДо") ? tag.getLong("РыбаДо") : -1L;
        this.gift2 = null;
    }

    record Gift(ItemStack what, PlayerEntity offFrom, long to) {
    }
}

