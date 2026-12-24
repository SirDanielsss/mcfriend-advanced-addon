/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Pickup;
import net.donila.friend.task.Task;
import net.donila.friend.task.Underground;
import net.donila.friend.task.Parcel;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;

public final class PicksUpOre
implements Task {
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
        if (who.tasks().current() == this) {
            return this.what != null && this.what.isAlive();
        }
        return who.underGround().droppedItem() != null && Underground.free(who);
    }

    @Override
    public void begin(BoryaEntity who) {
        this.what = who.underGround().droppedItem();
        this.with = who.age;
        this.parcel.reset();
        if (this.what == null) {
            return;
        }
        ItemEntity thing2 = this.what;
        who.wanted("твоя руда", lying -> lying == thing2, who.getEntityWorld().getTime() + 300L + 40L);
        McFriend.LOGGER.info("Боря: под землёй — ты обронил руду ({}), подберу: {}", thing2.getStack().getName().getString(), thing2.getBlockPos().toShortString());
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.what == null || !this.what.isAlive()) {
            return;
        }
        Gaze.eye3(who, (Entity)this.what);
        if (Pickup.tookOut2(who, this.what)) {
            who.stop();
            return;
        }
        this.parcel.toward(who, this.what.getBlockPos(), this.what.getPos(), 1.5);
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.what == null || !this.what.isAlive() || who.age - this.with > 300;
    }

    @Override
    public void end(BoryaEntity who) {
        who.stop();
        who.notWanted("твоя руда");
        if (this.what != null) {
            Gaze.release2(who, this.what);
            if (this.what.isAlive() && who.age - this.with > 300) {
                who.underGround().cannotReach(this.what);
                McFriend.LOGGER.info("Боря: под землёй — твою руду не достать, оставляю: {}", this.what.getBlockPos().toShortString());
            }
        }
        this.what = null;
    }
}

