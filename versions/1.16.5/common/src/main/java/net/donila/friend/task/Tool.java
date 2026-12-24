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
import net.donila.friend.task.Tools;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class Tool
implements Task {
    static final int RANK = 11;
    private static final float WILL_DROP = 0.085f;
    private Step step2 = Step.LOOK2;
    private PlayerEntity you;
    private Vec3d hand;
    private ItemStack wasLeft = ItemStack.EMPTY;
    private boolean hold2;
    private int takeIn;
    private int lookWith2;
    private boolean threw;
    private boolean ended;
    private Tools.Choice choice;

    @Override
    public String name() {
        return "инструмент";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public String doing() {
        if (this.step2 == Step.LOOK2) {
            return "смотрит, что дали";
        }
        return this.choice != null && this.choice.hold() ? (this.threw ? "отдал" : "говорит и отдаёт") : "говорит про инструмент";
    }

    @Override
    public boolean claims(BoryaEntity who) {
        Tools m = who.gear().tool();
        return m.waitHand(who) && (m.free(who) || who.tasks().current() instanceof Tool) && !who.bubble().say();
    }

    @Override
    public void begin(BoryaEntity who) {
        Tools m = who.gear().tool();
        this.step2 = Step.LOOK2;
        this.ended = false;
        this.threw = false;
        this.choice = null;
        this.you = null;
        this.hand = null;
        this.hold2 = false;
        this.wasLeft = ItemStack.EMPTY;
        Tools.Choice FOR_NOW = m.choice(who, Tools.Mode.HAND);
        if (FOR_NOW == null || FOR_NOW.kind() == null || FOR_NOW.inHand().isEmpty()) {
            m.withoutHand(who, Tools.Mode.WITHOUT_HAND);
            this.ended = true;
            return;
        }
        who.stop();
        this.you = FOR_NOW.offFrom();
        this.takeIn = who.age;
        this.lookWith2 = -1;
        this.wasLeft = who.getOffHandStack();
        this.inHand(who, FOR_NOW.inHand());
        who.show2(true);
        this.hand = Tool.whereHand(who);
        who.eyes().look2(this.hand, false);
    }

    private void inHand(BoryaEntity who, ItemStack what) {
        who.equipStack(EquipmentSlot.OFFHAND, Stacks.copyWithCount(what, 1));
        who.setEquipmentDropChance(EquipmentSlot.OFFHAND, 0.0f);
        this.hold2 = true;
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
            if (this.choice.hold() && !this.threw && (who.bubble().whose() == this && Tool.pieceWithHold(who) || !who.bubble().my(this))) {
                this.threw2(who);
            }
            if (this.you != null && (!this.choice.lookOnPrepThing() || this.threw)) {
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
        Tools m = who.gear().tool();
        this.choice = m.choice(who, Tools.Mode.HAND);
        if (this.choice == null) {
            this.ended = true;
            return;
        }
        m.accepted2(who, this.choice, Tools.Mode.HAND);
        if (this.choice.kind() == null) {
            this.threw2(who);
            this.ended = true;
            return;
        }
        if (!this.choice.inHand().isEmpty() && !ItemStack.areEqual((ItemStack)who.getOffHandStack(), (ItemStack)this.choice.inHand())) {
            this.inHand(who, this.choice.inHand());
        }
        who.show2(true);
        if (this.choice.lookOnPrepThing()) {
            who.lookForNowSay(this.hand, this);
        } else if (this.you != null) {
            who.eyes().look2((Entity)this.you);
        }
        if (!Remark.say2(who, this.choice.kind(), this, this.choice.mark2())) {
            this.threw2(who);
            this.ended = true;
            return;
        }
        this.step2 = Step.SAY;
    }

    private void threw2(BoryaEntity who) {
        this.threw = true;
        this.byTakeFromHand(who);
        if (this.choice != null && !this.choice.back().isEmpty()) {
            who.swingHand(Hand.OFF_HAND);
            who.gear().tool().threw2(who, this.choice);
        }
    }

    private void byTakeFromHand(BoryaEntity who) {
        if (!this.hold2) {
            return;
        }
        this.hold2 = false;
        who.show2(false);
        who.equipStack(EquipmentSlot.OFFHAND, this.wasLeft);
        who.setEquipmentDropChance(EquipmentSlot.OFFHAND, 0.085f);
        this.wasLeft = ItemStack.EMPTY;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended || this.step2 == Step.SAY && !who.bubble().my(this);
    }

    @Override
    public void end(BoryaEntity who) {
        if (!this.threw && this.choice != null) {
            this.threw2(who);
        }
        this.byTakeFromHand(who);
        Gaze.release2(who, this.hand);
        Gaze.release2(who, this.you);
        this.you = null;
        this.hand = null;
        this.choice = null;
    }

    private static enum Step {
        LOOK2,
        SAY;

    }
}

