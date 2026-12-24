package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class HoldsFish implements Task {
    static final int RANK = 11;
    static final int LOOK2 = 60;
    static final int LOOK = 40;
    static final int TURN_MORE = 12;
    static final int LONG = 200;
    static final int YOU_EVERY = 10;
    static final int NOT_RETURN = 40;
    static final float PINCH_SECONDS = 12.0F;
    private static final float WILL_DROP = 0.085F;
    private HoldsFish.Step step2 = HoldsFish.Step.LOOK2;
    private ItemEntity fish;
    private Player you;
    private Vec3 hand;
    private Vec3 youWas;
    private int with;
    private final Parcel parcel = new Parcel();
    private int takeIn;
    private int lookWith2;
    private int lookWith;
    private int notGoTo;
    private boolean ended;

    @Override
    public String name() {
        return "рыба";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public String doing() {
        return switch (this.step2) {
            case GO -> "идёт к рыбе";
            case LOOK2 -> "смотрит на рыбу";
            case LOOK -> "держит рыбу, глядит на тебя";
            case SAY -> "«я в деле»";
        };
    }

    @Override
    public boolean claims(BoryaEntity who) {
        long now2 = who.level().getGameTime();
        return who.fish().existsGift(now2)
            ? Flowers.free(who) && !who.bubble().say()
            : who.tickCount >= this.notGoTo && who.fish().wait2(now2) && Follow.standsWithYou(who) && lying(who) != null;
    }

    private static ItemEntity lying(BoryaEntity who) {
        ItemEntity e = who.throwMe(Fish::fish);
        return e != null && Fish.fish(e.getItem()) && !who.flowerTrash(e) && Pickup.lying(e) && !Pickup.tookOut2(who, e) && e.distanceTo(who) <= 8.0 ? e : null;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.with = who.tickCount;
        this.ended = false;
        this.you = null;
        this.hand = null;
        this.youWas = null;
        if (who.fish().existsGift(who.level().getGameTime())) {
            this.look2(who);
        } else {
            this.step2 = HoldsFish.Step.GO;
            this.fish = lying(who);
            this.parcel.reset();
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        switch (this.step2) {
            case GO:
                this.go2(who);
                break;
            case LOOK2:
                this.look3(who);
                break;
            case LOOK:
                this.look(who);
                break;
            case SAY:
                if (this.you != null) {
                    Gaze.eye3(who, this.you);
                }
        }
    }

    private void go2(BoryaEntity who) {
        if (who.fish().existsGift(who.level().getGameTime())) {
            this.look2(who);
        } else if (this.fish != null && this.fish.isAlive()) {
            if (this.youIWillGo(who)) {
                this.notGoTo = who.tickCount + 40;
                this.ended = true;
            } else {
                Gaze.eye3(who, this.fish);
                if (Pickup.tookOut2(who, this.fish)) {
                    who.stop();
                } else {
                    this.parcel.toward(who, this.fish.blockPosition(), this.fish.position(), 1.5);
                }
            }
        }
    }

    private boolean youIWillGo(BoryaEntity who) {
        if (this.fish.getOwner() instanceof Player throwName && (who.tickCount - this.with) % 10 == 0) {
            Vec3 where = throwName.position();
            boolean iWillGo = this.youWas != null && where.distanceTo(this.youWas) > 0.5;
            this.youWas = where;
            return iWillGo;
        } else {
            return false;
        }
    }

    private void look2(BoryaEntity who) {
        who.stop();
        Fish.Gift gift2 = who.fish().gift2();
        this.step2 = HoldsFish.Step.LOOK2;
        this.you = gift2.offFrom();
        this.takeIn = who.tickCount;
        this.lookWith2 = -1;
        who.setItemSlot(EquipmentSlot.OFFHAND, gift2.what().copyWithCount(1));
        who.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
        who.fish().forgets();
        this.hand = whereHand(who);
        who.eyes().look2(this.hand, false);
        who.eyes().antic(3, 12.0F);
        McFriend.LOGGER.info("Боря: держу рыбу, смотрю на неё");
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

    private void look3(BoryaEntity who) {
        if (this.lookWith2 < 0) {
            if (!who.eyes().onPrepGoals() && who.tickCount - this.takeIn < 12) {
                return;
            }

            this.lookWith2 = who.tickCount;
        }

        if (who.tickCount - this.lookWith2 >= 60) {
            Gaze.release2(who, this.hand);
            if (this.you != null && this.you.isAlive() && this.you.level() == who.level()) {
                this.step2 = HoldsFish.Step.LOOK;
                this.lookWith = who.tickCount;
                who.eyes().look2(this.you);
            } else {
                this.say2(who);
            }
        }
    }

    private void look(BoryaEntity who) {
        Gaze.eye3(who, this.you);
        if (who.tickCount - this.lookWith >= 40) {
            this.say2(who);
        }
    }

    private void say2(BoryaEntity who) {
        if (!Remark.say2(who, Lines.FISH_IN_DOES, this)) {
            McFriend.LOGGER.info("Боря: рыба, «я в деле» сказать не вышло");
            this.ended = true;
        } else {
            McFriend.LOGGER.info("Боря: рыба — «я в деле»");
            this.step2 = HoldsFish.Step.SAY;
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        if (this.ended) {
            return true;
        }

        return switch (this.step2) {
            case GO -> !who.fish().existsGift(who.level().getGameTime())
                && (this.fish == null || !this.fish.isAlive() || who.tickCount - this.with > 200 || this.fish.distanceTo(who) > 12.0);
            case LOOK2, LOOK -> false;
            case SAY -> !who.bubble().my(this);
        };
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.step2 == HoldsFish.Step.GO) {
            who.stop();
            Gaze.release2(who, this.fish);
        }

        who.fish().forgets();
        if (this.step2 != HoldsFish.Step.GO) {
            who.eyes().extinguish(3);
        }

        byTakeFromHand(who);
        Gaze.release2(who, this.hand);
        Gaze.release2(who, this.you);
        this.fish = null;
        this.you = null;
        this.hand = null;
    }

    public static void byTakeFromHand(BoryaEntity who) {
        ItemStack in = who.getOffhandItem();
        if (!in.isEmpty() && Fish.fish(in)) {
            who.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            who.setDropChance(EquipmentSlot.OFFHAND, 0.085F);
        }
    }

    private enum Step {
        GO,
        LOOK2,
        LOOK,
        SAY;
    }
}
