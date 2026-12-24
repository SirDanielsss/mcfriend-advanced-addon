package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Remark;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class Flower implements Task {
    static final int RANK = 11;
    static final int LOOK2 = 10;
    static final int TURN_MORE = 12;
    static final int LONG = 200;
    static final int YOU_EVERY = 10;
    static final int NOT_RETURN = 40;
    private static final float WILL_DROP = 0.085F;
    private Flower.Step step2 = Flower.Step.LOOK2;
    private ItemEntity flower;
    private Player you;
    private Vec3 hand;
    private Vec3 youWas;
    private int with;
    private final Parcel parcel = new Parcel();
    private int takeIn;
    private int lookWith2;
    private int notGoTo;
    private boolean ended;

    @Override
    public String name() {
        return "цветок";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public String doing() {
        return switch (this.step2) {
            case GO -> "идёт к цветку";
            case LOOK2 -> "смотрит на цветок";
            case SAY -> "говорит про цветок";
        };
    }

    @Override
    public boolean claims(BoryaEntity who) {
        return who.flowers().wait2(who.level().getGameTime())
            ? Flowers.free(who) && !who.bubble().say()
            : who.tickCount >= this.notGoTo && Follow.standsWithYou(who) && lying(who) != null;
    }

    private static ItemEntity lying(BoryaEntity who) {
        ItemEntity e = who.throwMe(s -> Flowers.kind(s) != null);
        return e != null && Flowers.kind(e.getItem()) != null && !who.flowerTrash(e) && Pickup.lying(e) && !Pickup.tookOut2(who, e) && e.distanceTo(who) <= 8.0
            ? e
            : null;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.with = who.tickCount;
        this.ended = false;
        this.you = null;
        this.hand = null;
        this.youWas = null;
        if (who.flowers().wait2(who.level().getGameTime())) {
            this.look2(who);
        } else {
            this.step2 = Flower.Step.GO;
            this.flower = lying(who);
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
            case SAY:
                if (this.you != null) {
                    Gaze.eye3(who, this.you);
                }
        }
    }

    private void go2(BoryaEntity who) {
        if (who.flowers().wait2(who.level().getGameTime())) {
            this.look2(who);
        } else if (this.flower != null && this.flower.isAlive()) {
            if (this.youIWillGo(who)) {
                this.notGoTo = who.tickCount + 40;
                this.ended = true;
            } else {
                Gaze.eye3(who, this.flower);
                if (Pickup.tookOut2(who, this.flower)) {
                    who.stop();
                } else {
                    this.parcel.toward(who, this.flower.blockPosition(), this.flower.position(), 1.5);
                }
            }
        }
    }

    private boolean youIWillGo(BoryaEntity who) {
        if (this.flower.getOwner() instanceof Player throwName && (who.tickCount - this.with) % 10 == 0) {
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
        Flowers.Gift first = who.flowers().first();
        this.step2 = Flower.Step.LOOK2;
        this.you = first.offFrom();
        this.takeIn = who.tickCount;
        this.lookWith2 = -1;
        this.inHand(who, first.what());
        this.hand = whereHand(who);
        who.eyes().look2(this.hand, false);
    }

    private void inHand(BoryaEntity who, ItemStack what) {
        who.setItemSlot(EquipmentSlot.OFFHAND, what.copyWithCount(1));
        who.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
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

        if (who.tickCount - this.lookWith2 >= 10) {
            this.say2(who);
        }
    }

    private void say2(BoryaEntity who) {
        Flowers flowers = who.flowers();
        if (!flowers.wait2(who.level().getGameTime())) {
            this.ended = true;
        } else {
            ResourceLocation STOCK = flowers.first().kind();
            Flowers.Choice choice = flowers.choice(who);
            if (choice == null) {
                this.faceSkin(who, STOCK);
            } else {
                this.inHand(who, choice.inHand());
                if (this.you != null) {
                    who.eyes().look2(this.you);
                }

                if (!Remark.say2(who, choice.kind(), this, choice.exists())) {
                    McFriend.LOGGER.info("Боря: цветок, сказать не вышло: {}", choice.kind().getPath());
                    this.faceSkin(who, STOCK);
                } else {
                    flowers.willSay(who, choice);
                    this.step2 = Flower.Step.SAY;
                }
            }
        }
    }

    private void faceSkin(BoryaEntity who, ResourceLocation kind) {
        who.flowers().forgets();
        who.eyes().antic(Flowers.faceSkin(kind), 1.5F);
        this.ended = true;
    }

    @Override
    public boolean done(BoryaEntity who) {
        if (this.ended) {
            return true;
        }

        return switch (this.step2) {
            case GO -> !who.flowers().wait2(who.level().getGameTime())
                && (this.flower == null || !this.flower.isAlive() || who.tickCount - this.with > 200 || this.flower.distanceTo(who) > 12.0);
            case LOOK2 -> false;
            case SAY -> !who.bubble().my(this);
        };
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.step2 == Flower.Step.GO) {
            who.stop();
            Gaze.release2(who, this.flower);
        }

        who.flowers().forgets();
        byTakeFromHand(who);
        Gaze.release2(who, this.hand);
        Gaze.release2(who, this.you);
        this.flower = null;
        this.you = null;
        this.hand = null;
    }

    public static void byTakeFromHand(BoryaEntity who) {
        if (who.getOffhandItem().is(ItemTags.FLOWERS)) {
            who.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            who.setDropChance(EquipmentSlot.OFFHAND, 0.085F);
        }
    }

    private enum Step {
        GO,
        LOOK2,
        SAY;
    }
}
