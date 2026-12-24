package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Remark;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class Received implements Task {
    static final int RANK = 11;
    static final int LOOK2 = 10;
    static final int TURN_MORE = 12;
    static final int WAIT = 60;
    private static final float WILL_DROP = 0.085F;
    private Received.Step step2 = Received.Step.LOOK2;
    private Player you;
    private Vec3 hand;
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
        return this.step2 == Received.Step.LOOK2 ? "смотрит, что дали" : "говорит спасибо";
    }

    @Override
    public boolean claims(BoryaEntity who) {
        Gear.ReceivedStack far2 = who.gear().received();
        if (far2 == null) {
            return false;
        } else if (who.level().getGameTime() - far2.whenName() > 60L) {
            who.gear().forgetsReceived();
            who.answer2(far2.kind(), far2.offFrom(), far2.mark2());
            return false;
        } else {
            return may(who) && !who.bubble().say();
        }
    }

    @Override
    public void begin(BoryaEntity who) {
        Gear.ReceivedStack far2 = who.gear().received();
        this.step2 = Received.Step.LOOK2;
        this.ended = far2 == null;
        this.you = null;
        this.hand = null;
        if (far2 != null) {
            who.stop();
            this.you = far2.offFrom();
            this.takeIn = who.tickCount;
            this.lookWith2 = -1;
            who.setItemSlot(EquipmentSlot.OFFHAND, far2.what().copyWithCount(1));
            who.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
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
        if (this.step2 == Received.Step.SAY) {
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
                this.say2(who);
            }
        }
    }

    private void say2(BoryaEntity who) {
        Gear.ReceivedStack far2 = who.gear().received();
        who.gear().forgetsReceived();
        if (far2 == null) {
            this.ended = true;
        } else {
            if (this.you != null) {
                who.eyes().look2(this.you);
            }

            if (!Remark.say2(who, far2.kind(), this, far2.mark2())) {
                this.ended = true;
            } else {
                this.step2 = Received.Step.SAY;
            }
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended || this.step2 == Received.Step.SAY && !who.bubble().my(this);
    }

    @Override
    public void end(BoryaEntity who) {
        byTakeFromHand(who);
        Gaze.release2(who, this.hand);
        Gaze.release2(who, this.you);
        this.you = null;
        this.hand = null;
    }

    public static void byTakeFromHand(BoryaEntity who) {
        ItemStack in = who.getOffhandItem();
        if (in.is(ItemTags.SWORDS) || in.is(ItemTags.AXES) || Tools.genus(in) != null) {
            who.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            who.setDropChance(EquipmentSlot.OFFHAND, 0.085F);
        }
    }

    private enum Step {
        LOOK2,
        SAY;
    }
}
