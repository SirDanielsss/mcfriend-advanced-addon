package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Remark;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class HoldsValuable implements Task {
    static final int RANK = 11;
    private static final float WILL_DROP = 0.085F;
    private HoldsValuable.Step step2 = HoldsValuable.Step.LOOK2;
    private Valuables.Gift gift2;
    private Player you;
    private Vec3 hand;
    private ItemStack wasLeft = ItemStack.EMPTY;
    private boolean hold2;
    private int takeIn;
    private int lookWith2;
    private boolean ended;

    @Override
    public String name() {
        return "ценное";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public String doing() {
        return this.step2 == HoldsValuable.Step.LOOK2 ? "смотрит, что дали" : "говорит про ценное";
    }

    @Override
    public boolean claims(BoryaEntity who) {
        return who.tasks().current() instanceof HoldsValuable
            ? true
            : (Flowers.free(who) || Follow.selfStands(who)) && !who.bubble().say() && who.valuable().first(who) != null;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.step2 = HoldsValuable.Step.LOOK2;
        this.ended = false;
        this.hold2 = false;
        this.wasLeft = ItemStack.EMPTY;
        this.gift2 = who.valuable().first(who);
        if (this.gift2 == null) {
            this.ended = true;
        } else {
            who.stop();
            this.you = this.gift2.offFrom();
            this.takeIn = who.tickCount;
            this.lookWith2 = -1;
            this.wasLeft = who.getOffhandItem();
            who.setItemSlot(EquipmentSlot.OFFHAND, this.gift2.thing2().copyWithCount(1));
            who.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
            this.hold2 = true;
            who.show2(true);
            this.hand = whereHand(who);
            who.eyes().look2(this.hand, false);
        }
    }

    private static Vec3 whereHand(BoryaEntity who) {
        float corner2 = who.yBodyRot * (float) (Math.PI / 180.0);
        double AHEAD = 0.55;
        double LEFT = 0.3;
        return new Vec3(
            who.getX() - Mth.sin(corner2) * AHEAD + Mth.cos(corner2) * LEFT,
            who.getY() + who.getBbHeight() * 0.58,
            who.getZ() + Mth.cos(corner2) * AHEAD + Mth.sin(corner2) * LEFT
        );
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!this.ended) {
            if (this.step2 == HoldsValuable.Step.SAY) {
                if (this.you != null) {
                    Gaze.eye3(who, this.you);
                }
            } else {
                if (this.lookWith2 < 0) {
                    if (!who.eyes().onPrepGoals() && who.tickCount - this.takeIn < 12) {
                        return;
                    }

                    this.lookWith2 = who.tickCount;
                }

                if (who.tickCount - this.lookWith2 >= 10) {
                    if (this.you != null) {
                        who.eyes().look2(this.you);
                    }

                    Valuables ts = who.valuable();
                    if (!Remark.say2(who, Valuables.kind(this.gift2), this, Valuables.mark2(this.gift2), Valuables.mark2(this.gift2))) {
                        ts.forgets(this.gift2);
                        this.ended = true;
                    } else {
                        ts.willSay(this.gift2, who.level().getGameTime());
                        this.step2 = HoldsValuable.Step.SAY;
                    }
                }
            }
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended || this.step2 == HoldsValuable.Step.SAY && !who.bubble().my(this);
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.hold2) {
            this.hold2 = false;
            who.show2(false);
            who.setItemSlot(EquipmentSlot.OFFHAND, this.wasLeft);
            who.setDropChance(EquipmentSlot.OFFHAND, 0.085F);
            this.wasLeft = ItemStack.EMPTY;
        }

        Gaze.release2(who, this.hand);
        Gaze.release2(who, this.you);
        this.you = null;
        this.hand = null;
        this.gift2 = null;
    }

    private enum Step {
        LOOK2,
        SAY;
    }
}
