/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.minecraft.item.SwordItem;
import net.minecraft.item.AxeItem;
import net.donila.friend.shim.Stacks;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.donila.friend.task.Wood;
import net.donila.friend.task.Tools;
import net.donila.friend.task.Gear;
import net.donila.friend.task.Flowers;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.tag.ItemTags;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class Received
implements Task {
    static final int RANK = 11;
    static final int LOOK2 = 10;
    static final int TURN_MORE = 12;
    static final int WAIT = 60;
    private static final float WILL_DROP = 0.085f;
    private Step step2 = Step.LOOK2;
    private PlayerEntity you;
    private Vec3d hand;
    private int takeIn;
    private int lookWith2;
    private boolean ended;

    static boolean may(BoryaEntity who) {
        return Flowers.free(who) || Follow.selfStands(who) || who.tasks().current() instanceof Wood || who.tasks().current() instanceof Received;
    }

    @Override
    public String name() {
        return "получил";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public String doing() {
        return this.step2 == Step.LOOK2 ? "смотрит, что дали" : "говорит спасибо";
    }

    @Override
    public boolean claims(BoryaEntity who) {
        Gear.ReceivedStack far2 = who.gear().received();
        if (far2 == null) {
            return false;
        }
        if (who.getEntityWorld().getTime() - far2.whenName() > 60L) {
            who.gear().forgetsReceived();
            who.answer2(far2.kind(), far2.offFrom(), far2.mark2());
            return false;
        }
        return Received.may(who) && !who.bubble().say();
    }

    @Override
    public void begin(BoryaEntity who) {
        Gear.ReceivedStack far2 = who.gear().received();
        this.step2 = Step.LOOK2;
        this.ended = far2 == null;
        this.you = null;
        this.hand = null;
        if (far2 == null) {
            return;
        }
        who.stop();
        this.you = far2.offFrom();
        this.takeIn = who.age;
        this.lookWith2 = -1;
        who.equipStack(EquipmentSlot.OFFHAND, Stacks.copyWithCount(far2.what(), 1));
        who.setEquipmentDropChance(EquipmentSlot.OFFHAND, 0.0f);
        this.hand = Received.whereHand(who);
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
        if (who.age - this.lookWith2 >= 10) {
            this.say2(who);
        }
    }

    private void say2(BoryaEntity who) {
        Gear.ReceivedStack far2 = who.gear().received();
        who.gear().forgetsReceived();
        if (far2 == null) {
            this.ended = true;
            return;
        }
        if (this.you != null) {
            who.eyes().look2((Entity)this.you);
        }
        if (!Remark.say2(who, far2.kind(), this, far2.mark2())) {
            this.ended = true;
            return;
        }
        this.step2 = Step.SAY;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended || this.step2 == Step.SAY && !who.bubble().my(this);
    }

    @Override
    public void end(BoryaEntity who) {
        Received.byTakeFromHand(who);
        Gaze.release2(who, this.hand);
        Gaze.release2(who, this.you);
        this.you = null;
        this.hand = null;
    }

    public static void byTakeFromHand(BoryaEntity who) {
        ItemStack in = who.getOffHandStack();
        if (in.getItem() instanceof SwordItem || in.getItem() instanceof AxeItem || Tools.genus(in) != null) {
            who.equipStack(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            who.setEquipmentDropChance(EquipmentSlot.OFFHAND, 0.085f);
        }
    }

    private static enum Step {
        LOOK2,
        SAY;

    }
}

