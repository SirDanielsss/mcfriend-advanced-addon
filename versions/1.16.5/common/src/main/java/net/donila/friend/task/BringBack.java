/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.donila.friend.shim.Stacks;

import java.util.Locale;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.donila.friend.task.Received;
import net.donila.friend.task.Gear;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class BringBack
implements Task {
    static final int RANK = 11;
    static final int WAIT = 60;
    private Step step2 = Step.LOOK2;
    private PlayerEntity you;
    private Vec3d hand;
    private ItemStack wasLeft = ItemStack.EMPTY;
    private int takeIn;
    private int lookWith2;
    private boolean threw;
    private boolean ended;

    static boolean may(BoryaEntity who) {
        return Received.may(who) || who.tasks().current() instanceof BringBack;
    }

    @Override
    public String name() {
        return "отдаёт обратно";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public String doing() {
        return this.step2 == Step.LOOK2 ? "смотрит, что дали" : (this.threw ? "отдал" : "говорит, что не умеет");
    }

    @Override
    public boolean claims(BoryaEntity who) {
        Gear.Back o = who.gear().back();
        if (o == null) {
            return false;
        }
        if (who.getEntityWorld().getTime() - o.whenName() > 60L) {
            who.gear().returnAlongOld(who);
            return false;
        }
        return BringBack.may(who) && !who.bubble().say();
    }

    @Override
    public void begin(BoryaEntity who) {
        Gear.Back o = who.gear().back();
        this.step2 = Step.LOOK2;
        this.ended = o == null;
        this.threw = false;
        this.you = null;
        this.hand = null;
        this.wasLeft = ItemStack.EMPTY;
        if (o == null) {
            return;
        }
        who.stop();
        this.you = o.offFrom();
        this.takeIn = who.age;
        this.lookWith2 = -1;
        this.wasLeft = who.getOffHandStack();
        who.equipStack(EquipmentSlot.OFFHAND, Stacks.copyWithCount(o.what(), 1));
        who.setEquipmentDropChance(EquipmentSlot.OFFHAND, 0.0f);
        who.show2(true);
        this.hand = BringBack.whereHand(who);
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
        if (this.step2 == Step.SAY) {
            if (!this.threw && (who.bubble().whose() == this && BringBack.pieceWithHold(who) || !who.bubble().my(this))) {
                this.threw2(who);
            }
            if (this.threw && this.you != null) {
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
        if (who.age - this.lookWith2 >= 10) {
            this.say2(who);
        }
    }

    private static boolean pieceWithHold(BoryaEntity who) {
        String text = who.bubble().text();
        return text != null && text.toLowerCase(Locale.ROOT).contains("держи");
    }

    private void say2(BoryaEntity who) {
        Gear.Back o = who.gear().back();
        if (o == null) {
            this.ended = true;
            return;
        }
        who.lookForNowSay(this.hand, this);
        if (!Remark.say2(who, Gear.notCan(o.what()), this, o.mark2())) {
            this.threw2(who);
            this.ended = true;
            return;
        }
        this.step2 = Step.SAY;
    }

    private void threw2(BoryaEntity who) {
        this.threw = true;
        this.byTakeFromHand(who);
        who.swingHand(Hand.OFF_HAND);
        who.gear().returnNow(who);
    }

    private void byTakeFromHand(BoryaEntity who) {
        who.show2(false);
        who.equipStack(EquipmentSlot.OFFHAND, this.wasLeft);
        who.setEquipmentDropChance(EquipmentSlot.OFFHAND, 0.085f);
        this.wasLeft = ItemStack.EMPTY;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended || this.step2 == Step.SAY && this.threw && !who.bubble().my(this);
    }

    @Override
    public void end(BoryaEntity who) {
        if (!this.threw && who.gear().back() != null) {
            this.threw2(who);
        }
        Gaze.release2(who, this.hand);
        Gaze.release2(who, this.you);
        this.you = null;
        this.hand = null;
    }

    private static enum Step {
        LOOK2,
        SAY;

    }
}

