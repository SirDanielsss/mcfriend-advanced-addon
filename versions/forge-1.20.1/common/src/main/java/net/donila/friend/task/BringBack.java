package net.donila.friend.task;

import java.util.Locale;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Remark;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class BringBack implements Task {
    static final int RANK = 11;
    static final int WAIT = 60;
    private BringBack.Step step2 = BringBack.Step.LOOK2;
    private Player you;
    private Vec3 hand;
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
        return this.step2 == BringBack.Step.LOOK2 ? "смотрит, что дали" : (this.threw ? "отдал" : "говорит, что не умеет");
    }

    @Override
    public boolean claims(BoryaEntity who) {
        Gear.Back o = who.gear().back();
        if (o == null) {
            return false;
        } else if (who.level().getGameTime() - o.whenName() > 60L) {
            who.gear().returnAlongOld(who);
            return false;
        } else {
            return may(who) && !who.bubble().say();
        }
    }

    @Override
    public void begin(BoryaEntity who) {
        Gear.Back o = who.gear().back();
        this.step2 = BringBack.Step.LOOK2;
        this.ended = o == null;
        this.threw = false;
        this.you = null;
        this.hand = null;
        this.wasLeft = ItemStack.EMPTY;
        if (o != null) {
            who.stop();
            this.you = o.offFrom();
            this.takeIn = who.tickCount;
            this.lookWith2 = -1;
            this.wasLeft = who.getOffhandItem();
            who.setItemSlot(EquipmentSlot.OFFHAND, o.what().copyWithCount(1));
            who.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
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
        if (this.step2 != BringBack.Step.SAY) {
            if (this.lookWith2 < 0) {
                if (!who.eyes().onPrepGoals() && who.tickCount - this.takeIn < 12) {
                    return;
                }

                this.lookWith2 = who.tickCount;
            }

            if (who.tickCount - this.lookWith2 >= 10) {
                this.say2(who);
            }
        } else {
            if (!this.threw && (who.bubble().whose() == this && pieceWithHold(who) || !who.bubble().my(this))) {
                this.threw2(who);
            }

            if (this.threw && this.you != null) {
                Gaze.eye3(who, this.you);
            }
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
        } else {
            who.lookForNowSay(this.hand, this);
            if (!Remark.say2(who, Gear.notCan(o.what()), this, o.mark2())) {
                this.threw2(who);
                this.ended = true;
            } else {
                this.step2 = BringBack.Step.SAY;
            }
        }
    }

    private void threw2(BoryaEntity who) {
        this.threw = true;
        this.byTakeFromHand(who);
        who.swing(InteractionHand.OFF_HAND);
        who.gear().returnNow(who);
    }

    private void byTakeFromHand(BoryaEntity who) {
        who.show2(false);
        who.setItemSlot(EquipmentSlot.OFFHAND, this.wasLeft);
        who.setDropChance(EquipmentSlot.OFFHAND, 0.085F);
        this.wasLeft = ItemStack.EMPTY;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended || this.step2 == BringBack.Step.SAY && this.threw && !who.bubble().my(this);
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

    private enum Step {
        LOOK2,
        SAY;
    }
}
