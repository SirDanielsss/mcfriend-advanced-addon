/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.donila.friend.shim.Stacks;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.donila.friend.task.Flowers;
import net.donila.friend.task.Valuables;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class HoldsValuable
implements Task {
    static final int RANK = 11;
    private static final float WILL_DROP = 0.085f;
    private Step step2 = Step.LOOK2;
    private Valuables.Gift gift2;
    private PlayerEntity you;
    private Vec3d hand;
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
        return this.step2 == Step.LOOK2 ? "смотрит, что дали" : "говорит про ценное";
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.tasks().current() instanceof HoldsValuable) {
            return true;
        }
        return (Flowers.free(who) || Follow.selfStands(who)) && !who.bubble().say() && who.valuable().first(who) != null;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.step2 = Step.LOOK2;
        this.ended = false;
        this.hold2 = false;
        this.wasLeft = ItemStack.EMPTY;
        this.gift2 = who.valuable().first(who);
        if (this.gift2 == null) {
            this.ended = true;
            return;
        }
        who.stop();
        this.you = this.gift2.offFrom();
        this.takeIn = who.age;
        this.lookWith2 = -1;
        this.wasLeft = who.getOffHandStack();
        who.equipStack(EquipmentSlot.OFFHAND, Stacks.copyWithCount(this.gift2.thing2(), 1));
        who.setEquipmentDropChance(EquipmentSlot.OFFHAND, 0.0f);
        this.hold2 = true;
        who.show2(true);
        this.hand = HoldsValuable.whereHand(who);
        who.eyes().look2(this.hand, false);
    }

    private static Vec3d whereHand(BoryaEntity who) {
        float corner2 = who.bodyYaw * ((float)Math.PI / 180);
        double AHEAD = 0.55;
        double LEFT = 0.3;
        return new Vec3d(who.getX() - (double)MathHelper.sin((float)corner2) * AHEAD + (double)MathHelper.cos((float)corner2) * LEFT, who.getY() + (double)who.getHeight() * 0.58, who.getZ() + (double)MathHelper.cos((float)corner2) * AHEAD + (double)MathHelper.sin((float)corner2) * LEFT);
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.ended) {
            return;
        }
        if (this.step2 == Step.SAY) {
            if (this.you != null) {
                Gaze.eye3(who, (Entity)this.you);
            }
            return;
        }
        if (this.lookWith2 < 0) {
            if (!who.eyes().onPrepGoals() && who.age - this.takeIn < 12) {
                return;
            }
            this.lookWith2 = who.age;
        }
        if (who.age - this.lookWith2 < 10) {
            return;
        }
        if (this.you != null) {
            who.eyes().look2((Entity)this.you);
        }
        Valuables ts = who.valuable();
        if (!Remark.say2(who, Valuables.kind(this.gift2), this, Valuables.mark2(this.gift2), Valuables.mark2(this.gift2))) {
            ts.forgets(this.gift2);
            this.ended = true;
            return;
        }
        ts.willSay(this.gift2, who.getEntityWorld().getTime());
        this.step2 = Step.SAY;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended || this.step2 == Step.SAY && !who.bubble().my(this);
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.hold2) {
            this.hold2 = false;
            who.show2(false);
            who.equipStack(EquipmentSlot.OFFHAND, this.wasLeft);
            who.setEquipmentDropChance(EquipmentSlot.OFFHAND, 0.085f);
            this.wasLeft = ItemStack.EMPTY;
        }
        Gaze.release2(who, this.hand);
        Gaze.release2(who, this.you);
        this.you = null;
        this.hand = null;
        this.gift2 = null;
    }

    private static enum Step {
        LOOK2,
        SAY;

    }
}

