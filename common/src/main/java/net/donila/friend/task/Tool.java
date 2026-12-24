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

public final class Tool implements Task {
    static final int RANK = 11;
    private static final float WILL_DROP = 0.085F;
    private Tool.Step step2 = Tool.Step.LOOK2;
    private Player you;
    private Vec3 hand;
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
        if (this.step2 == Tool.Step.LOOK2) {
            return "смотрит, что дали";
        } else {
            return this.choice != null && this.choice.hold() ? (this.threw ? "отдал" : "говорит и отдаёт") : "говорит про инструмент";
        }
    }

    @Override
    public boolean claims(BoryaEntity who) {
        Tools m = who.gear().tool();
        return m.waitHand(who) && (m.free(who) || who.tasks().current() instanceof Tool) && !who.bubble().say();
    }

    @Override
    public void begin(BoryaEntity who) {
        Tools m = who.gear().tool();
        this.step2 = Tool.Step.LOOK2;
        this.ended = false;
        this.threw = false;
        this.choice = null;
        this.you = null;
        this.hand = null;
        this.hold2 = false;
        this.wasLeft = ItemStack.EMPTY;
        Tools.Choice FOR_NOW = m.choice(who, Tools.Mode.HAND);
        if (FOR_NOW != null && FOR_NOW.kind() != null && !FOR_NOW.inHand().isEmpty()) {
            who.stop();
            this.you = FOR_NOW.offFrom();
            this.takeIn = who.tickCount;
            this.lookWith2 = -1;
            this.wasLeft = who.getOffhandItem();
            this.inHand(who, FOR_NOW.inHand());
            who.show2(true);
            this.hand = whereHand(who);
            who.eyes().look2(this.hand, false);
        } else {
            m.withoutHand(who, Tools.Mode.WITHOUT_HAND);
            this.ended = true;
        }
    }

    private void inHand(BoryaEntity who, ItemStack what) {
        who.setItemSlot(EquipmentSlot.OFFHAND, what.copyWithCount(1));
        who.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
        this.hold2 = true;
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
        if (this.step2 != Tool.Step.SAY) {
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
            if (this.choice.hold() && !this.threw && (who.bubble().whose() == this && pieceWithHold(who) || !who.bubble().my(this))) {
                this.threw2(who);
            }

            if (this.you != null && (!this.choice.lookOnPrepThing() || this.threw)) {
                Gaze.eye3(who, this.you);
            }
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
        } else {
            m.accepted2(who, this.choice, Tools.Mode.HAND);
            if (this.choice.kind() == null) {
                this.threw2(who);
                this.ended = true;
            } else {
                if (!this.choice.inHand().isEmpty() && !ItemStack.isSameItemSameComponents(who.getOffhandItem(), this.choice.inHand())) {
                    this.inHand(who, this.choice.inHand());
                }

                who.show2(true);
                if (this.choice.lookOnPrepThing()) {
                    who.lookForNowSay(this.hand, this);
                } else if (this.you != null) {
                    who.eyes().look2(this.you);
                }

                if (!Remark.say2(who, this.choice.kind(), this, this.choice.mark2())) {
                    this.threw2(who);
                    this.ended = true;
                } else {
                    this.step2 = Tool.Step.SAY;
                }
            }
        }
    }

    private void threw2(BoryaEntity who) {
        this.threw = true;
        this.byTakeFromHand(who);
        if (this.choice != null && !this.choice.back().isEmpty()) {
            who.swing(InteractionHand.OFF_HAND);
            who.gear().tool().threw2(who, this.choice);
        }
    }

    private void byTakeFromHand(BoryaEntity who) {
        if (this.hold2) {
            this.hold2 = false;
            who.show2(false);
            who.setItemSlot(EquipmentSlot.OFFHAND, this.wasLeft);
            who.setDropChance(EquipmentSlot.OFFHAND, 0.085F);
            this.wasLeft = ItemStack.EMPTY;
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended || this.step2 == Tool.Step.SAY && !who.bubble().my(this);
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

    private enum Step {
        LOOK2,
        SAY;
    }
}
