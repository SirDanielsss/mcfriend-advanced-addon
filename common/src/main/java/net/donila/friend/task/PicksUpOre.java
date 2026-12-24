package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.entity.item.ItemEntity;

public final class PicksUpOre implements Task {
    static final int RANK = 11;
    static final int LONG = 300;
    private ItemEntity what;
    private int with;
    private final Parcel parcel = new Parcel();

    @Override
    public String name() {
        return "подбирает твою руду";
    }

    @Override
    public String doing() {
        return "идёт за рудой";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        return who.tasks().current() == this ? this.what != null && this.what.isAlive() : who.underGround().droppedItem() != null && Underground.free(who);
    }

    @Override
    public void begin(BoryaEntity who) {
        this.what = who.underGround().droppedItem();
        this.with = who.tickCount;
        this.parcel.reset();
        if (this.what != null) {
            ItemEntity thing2 = this.what;
            who.wanted("твоя руда", lying -> lying == thing2, who.level().getGameTime() + 300L + 40L);
            McFriend.LOGGER
                .info("Боря: под землёй — ты обронил руду ({}), подберу: {}", thing2.getItem().getHoverName().getString(), thing2.blockPosition().toShortString());
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.what != null && this.what.isAlive()) {
            Gaze.eye3(who, this.what);
            if (Pickup.tookOut2(who, this.what)) {
                who.stop();
            } else {
                this.parcel.toward(who, this.what.blockPosition(), this.what.position(), 1.5);
            }
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.what == null || !this.what.isAlive() || who.tickCount - this.with > 300;
    }

    @Override
    public void end(BoryaEntity who) {
        who.stop();
        who.notWanted("твоя руда");
        if (this.what != null) {
            Gaze.release2(who, this.what);
            if (this.what.isAlive() && who.tickCount - this.with > 300) {
                who.underGround().cannotReach(this.what);
                McFriend.LOGGER.info("Боря: под землёй — твою руду не достать, оставляю: {}", this.what.blockPosition().toShortString());
            }
        }

        this.what = null;
    }
}
