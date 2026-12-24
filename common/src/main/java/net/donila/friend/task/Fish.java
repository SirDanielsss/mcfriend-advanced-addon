package net.donila.friend.task;

import java.util.Locale;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Drops;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class Fish {
    public static final long MINUTE = 1200L;
    static final long WAIT = 300L;
    private long waitTo = -1L;
    private Fish.Gift gift2;
    private long takeIn = Long.MIN_VALUE;
    private UUID takeOffFrom;

    public boolean task2(BoryaEntity.PickedUp p) {
        return fish(p.what()) && p.offFrom() != null && p.offFrom().getUUID().equals(this.takeOffFrom) && p.whenName() >= this.takeIn && p.whenName() - this.takeIn <= 1200L;
    }

    public static boolean fish(ItemStack what) {
        return what.is(Items.COD) || what.is(Items.COOKED_COD) || what.is(Items.SALMON) || what.is(Items.COOKED_SALMON) || what.is(Items.TROPICAL_FISH);
    }

    public static boolean aboutItFish(Lines.Phrase phrase) {
        return phrase != null && !phrase.empty() && phrase.text().toLowerCase(Locale.ROOT).contains("сколько дашь рыбы");
    }

    public void willSay(BoryaEntity who, Lines.Phrase phrase) {
        if (aboutItFish(phrase)) {
            this.waitTo = who.level().getGameTime() + Math.round(phrase.lasts() * 20.0F) + 1200L;
            this.gift2 = null;
            McFriend.LOGGER.info("Боря: сказал про рыбу — минуту жду рыбу, до тика {}", this.waitTo);
        }
    }

    public boolean wait2(long now2) {
        return this.waitTo >= 0L && now2 <= this.waitTo;
    }

    public void pickedUp(BoryaEntity who, Drops.Taken take) {
        long now2 = who.level().getGameTime();
        if (this.wait2(now2) && take.from() != null && fish(take.what())) {
            this.waitTo = -1L;
            this.takeIn = now2;
            this.takeOffFrom = take.from().getUUID();
            Task task2 = who.tasks().current();
            if (task2 instanceof Eat food && food.asked3()) {
                McFriend.LOGGER.info("Боря: рыба — ответ на просьбу еды, без «я в деле»");
            } else if (Flowers.trouble(who)) {
                McFriend.LOGGER.info("Боря: рыба молча, беда: {}", task2 == null ? "-" : task2.name());
            } else if (task2 instanceof Follow && !Flowers.free(who)) {
                who.eyes().antic(9, 1.5F);
                this.gift2 = new Fish.Gift(take.what().copyWithCount(1), take.from(), now2 + 200L);
                McFriend.LOGGER.info("Боря: рыба на ходу: улыбка, встанете за 10 с — «я в деле»");
            } else if (!Flowers.free(who) && !(task2 instanceof Grumble) && !(task2 instanceof GivesWay)) {
                who.eyes().antic(9, 1.5F);
                McFriend.LOGGER.info("Боря: рыба молча, занят: {}", task2 == null ? "-" : task2.name());
            } else {
                this.gift2 = new Fish.Gift(take.what().copyWithCount(1), take.from(), now2 + 300L);
                McFriend.LOGGER.info("Боря: рыба — сейчас «я в деле»");
            }
        }
    }

    boolean existsGift(long now2) {
        if (this.gift2 != null && now2 > this.gift2.to()) {
            this.gift2 = null;
        }

        return this.gift2 != null;
    }

    Fish.Gift gift2() {
        return this.gift2;
    }

    void forgets() {
        this.gift2 = null;
    }

    public void reset() {
        this.waitTo = -1L;
        this.gift2 = null;
    }

    public void save(CompoundTag tag) {
        tag.putLong("РыбаДо", this.waitTo);
    }

    public void load(CompoundTag tag) {
        this.waitTo = tag.contains("РыбаДо") ? tag.getLong("РыбаДо") : -1L;
        this.gift2 = null;
    }

    record Gift(ItemStack what, Player offFrom, long to) {
    }
}
