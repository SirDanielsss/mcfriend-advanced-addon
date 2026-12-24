/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.donila.friend.shim.ItemOwner;
import net.donila.friend.shim.Stacks;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Pickup;
import net.donila.friend.task.Task;
import net.donila.friend.task.Parcel;
import net.donila.friend.task.Fish;
import net.donila.friend.task.Flowers;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class HoldsFish
implements Task {
    static final int RANK = 11;
    static final int LOOK2 = 60;
    static final int LOOK = 40;
    static final int TURN_MORE = 12;
    static final int LONG = 200;
    static final int YOU_EVERY = 10;
    static final int NOT_RETURN = 40;
    static final float PINCH_SECONDS = 12.0f;
    private static final float WILL_DROP = 0.085f;
    private Step step2 = Step.LOOK2;
    private ItemEntity fish;
    private PlayerEntity you;
    private Vec3d hand;
    private Vec3d youWas;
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
        return switch (this.step2.ordinal()) {
            default -> throw new IllegalStateException(null, null);
            case 0 -> "идёт к рыбе";
            case 1 -> "смотрит на рыбу";
            case 2 -> "держит рыбу, глядит на тебя";
            case 3 -> "«я в деле»";
        };
    }

    @Override
    public boolean claims(BoryaEntity who) {
        long now2 = who.getEntityWorld().getTime();
        if (who.fish().existsGift(now2)) {
            return Flowers.free(who) && !who.bubble().say();
        }
        return who.age >= this.notGoTo && who.fish().wait2(now2) && Follow.standsWithYou(who) && HoldsFish.lying(who) != null;
    }

    private static ItemEntity lying(BoryaEntity who) {
        ItemEntity e = who.throwMe(Fish::fish);
        return e != null && Fish.fish(e.getStack()) && !who.flowerTrash(e) && Pickup.lying(e) && !Pickup.tookOut2(who, e) && (double)e.distanceTo((Entity)who) <= 8.0 ? e : null;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.with = who.age;
        this.ended = false;
        this.you = null;
        this.hand = null;
        this.youWas = null;
        if (who.fish().existsGift(who.getEntityWorld().getTime())) {
            this.look2(who);
            return;
        }
        this.step2 = Step.GO;
        this.fish = HoldsFish.lying(who);
        this.parcel.reset();
    }

    @Override
    public void tick(BoryaEntity who) {
        switch (this.step2.ordinal()) {
            case 0: {
                this.go2(who);
                break;
            }
            case 1: {
                this.look3(who);
                break;
            }
            case 2: {
                this.look(who);
                break;
            }
            case 3: {
                if (this.you == null) break;
                Gaze.eye3(who, (Entity)this.you);
            }
        }
    }

    private void go2(BoryaEntity who) {
        if (who.fish().existsGift(who.getEntityWorld().getTime())) {
            this.look2(who);
            return;
        }
        if (this.fish == null || !this.fish.isAlive()) {
            return;
        }
        if (this.youIWillGo(who)) {
            this.notGoTo = who.age + 40;
            this.ended = true;
            return;
        }
        Gaze.eye3(who, (Entity)this.fish);
        if (Pickup.tookOut2(who, this.fish)) {
            who.stop();
            return;
        }
        this.parcel.toward(who, this.fish.getBlockPos(), this.fish.getPos(), 1.5);
    }

    private boolean youIWillGo(BoryaEntity who) {
        PlayerEntity throwName;
        block3: {
            block2: {
                Entity entity = ItemOwner.of(this.fish);
                if (!(entity instanceof PlayerEntity)) break block2;
                throwName = (PlayerEntity)entity;
                if ((who.age - this.with) % 10 == 0) break block3;
            }
            return false;
        }
        Vec3d where = throwName.getPos();
        boolean iWillGo = this.youWas != null && where.distanceTo(this.youWas) > 0.5;
        this.youWas = where;
        return iWillGo;
    }

    private void look2(BoryaEntity who) {
        who.stop();
        Fish.Gift gift2 = who.fish().gift2();
        this.step2 = Step.LOOK2;
        this.you = gift2.offFrom();
        this.takeIn = who.age;
        this.lookWith2 = -1;
        who.equipStack(EquipmentSlot.OFFHAND, Stacks.copyWithCount(gift2.what(), 1));
        who.setEquipmentDropChance(EquipmentSlot.OFFHAND, 0.0f);
        who.fish().forgets();
        this.hand = HoldsFish.whereHand(who);
        who.eyes().look2(this.hand, false);
        who.eyes().antic(3, 12.0f);
        McFriend.LOGGER.info("Боря: держу рыбу, смотрю на неё");
    }

    private static Vec3d whereHand(BoryaEntity who) {
        float corner2 = who.bodyYaw * ((float)Math.PI / 180);
        double AHEAD = 0.55;
        double LEFT = 0.3;
        return new Vec3d(who.getX() - (double)MathHelper.sin((float)corner2) * AHEAD + (double)MathHelper.cos((float)corner2) * LEFT, who.getY() + (double)who.getHeight() * 0.58, who.getZ() + (double)MathHelper.cos((float)corner2) * AHEAD + (double)MathHelper.sin((float)corner2) * LEFT);
    }

    private void look3(BoryaEntity who) {
        if (this.lookWith2 < 0) {
            if (!who.eyes().onPrepGoals() && who.age - this.takeIn < 12) {
                return;
            }
            this.lookWith2 = who.age;
        }
        if (who.age - this.lookWith2 < 60) {
            return;
        }
        Gaze.release2(who, this.hand);
        if (this.you == null || !this.you.isAlive() || this.you.getEntityWorld() != who.getEntityWorld()) {
            this.say2(who);
            return;
        }
        this.step2 = Step.LOOK;
        this.lookWith = who.age;
        who.eyes().look2((Entity)this.you);
    }

    private void look(BoryaEntity who) {
        Gaze.eye3(who, (Entity)this.you);
        if (who.age - this.lookWith >= 40) {
            this.say2(who);
        }
    }

    private void say2(BoryaEntity who) {
        if (!Remark.say2(who, Lines.FISH_IN_DOES, this)) {
            McFriend.LOGGER.info("Боря: рыба, «я в деле» сказать не вышло");
            this.ended = true;
            return;
        }
        McFriend.LOGGER.info("Боря: рыба — «я в деле»");
        this.step2 = Step.SAY;
    }

    @Override
    public boolean done(BoryaEntity who) {
        if (this.ended) {
            return true;
        }
        return switch (this.step2.ordinal()) {
            default -> throw new IllegalStateException(null, null);
            case 0 -> {
                if (!(who.fish().existsGift(who.getEntityWorld().getTime()) || this.fish != null && this.fish.isAlive() && who.age - this.with <= 200 && !((double)this.fish.distanceTo((Entity)who) > 12.0))) {
                    yield true;
                }
                yield false;
            }
            case 1, 2 -> false;
            case 3 -> !who.bubble().my(this);
        };
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.step2 == Step.GO) {
            who.stop();
            Gaze.release2(who, this.fish);
        }
        who.fish().forgets();
        if (this.step2 != Step.GO) {
            who.eyes().extinguish(3);
        }
        HoldsFish.byTakeFromHand(who);
        Gaze.release2(who, this.hand);
        Gaze.release2(who, this.you);
        this.fish = null;
        this.you = null;
        this.hand = null;
    }

    public static void byTakeFromHand(BoryaEntity who) {
        ItemStack in = who.getOffHandStack();
        if (!in.isEmpty() && Fish.fish(in)) {
            who.equipStack(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            who.setEquipmentDropChance(EquipmentSlot.OFFHAND, 0.085f);
        }
    }

    private static enum Step {
        GO,
        LOOK2,
        LOOK,
        SAY;

    }
}

