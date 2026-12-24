/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.donila.friend.shim.ItemOwner;
import net.donila.friend.shim.Stacks;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Pickup;
import net.donila.friend.task.Task;
import net.donila.friend.task.Parcel;
import net.donila.friend.task.Flowers;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.tag.ItemTags;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class Flower
implements Task {
    static final int RANK = 11;
    static final int LOOK2 = 10;
    static final int TURN_MORE = 12;
    static final int LONG = 200;
    static final int YOU_EVERY = 10;
    static final int NOT_RETURN = 40;
    private static final float WILL_DROP = 0.085f;
    private Step step2 = Step.LOOK2;
    private ItemEntity flower;
    private PlayerEntity you;
    private Vec3d hand;
    private Vec3d youWas;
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
        return switch (this.step2.ordinal()) {
            default -> throw new IllegalStateException(null, null);
            case 0 -> "идёт к цветку";
            case 1 -> "смотрит на цветок";
            case 2 -> "говорит про цветок";
        };
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.flowers().wait2(who.getEntityWorld().getTime())) {
            return Flowers.free(who) && !who.bubble().say();
        }
        return who.age >= this.notGoTo && Follow.standsWithYou(who) && Flower.lying(who) != null;
    }

    private static ItemEntity lying(BoryaEntity who) {
        ItemEntity e = who.throwMe(s -> Flowers.kind(s) != null);
        return e != null && Flowers.kind(e.getStack()) != null && !who.flowerTrash(e) && Pickup.lying(e) && !Pickup.tookOut2(who, e) && (double)e.distanceTo((Entity)who) <= 8.0 ? e : null;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.with = who.age;
        this.ended = false;
        this.you = null;
        this.hand = null;
        this.youWas = null;
        if (who.flowers().wait2(who.getEntityWorld().getTime())) {
            this.look2(who);
            return;
        }
        this.step2 = Step.GO;
        this.flower = Flower.lying(who);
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
                if (this.you == null) break;
                Gaze.eye3(who, (Entity)this.you);
            }
        }
    }

    private void go2(BoryaEntity who) {
        if (who.flowers().wait2(who.getEntityWorld().getTime())) {
            this.look2(who);
            return;
        }
        if (this.flower == null || !this.flower.isAlive()) {
            return;
        }
        if (this.youIWillGo(who)) {
            this.notGoTo = who.age + 40;
            this.ended = true;
            return;
        }
        Gaze.eye3(who, (Entity)this.flower);
        if (Pickup.tookOut2(who, this.flower)) {
            who.stop();
            return;
        }
        this.parcel.toward(who, this.flower.getBlockPos(), this.flower.getPos(), 1.5);
    }

    private boolean youIWillGo(BoryaEntity who) {
        PlayerEntity throwName;
        block3: {
            block2: {
                Entity entity = ItemOwner.of(this.flower);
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
        Flowers.Gift first = who.flowers().first();
        this.step2 = Step.LOOK2;
        this.you = first.offFrom();
        this.takeIn = who.age;
        this.lookWith2 = -1;
        this.inHand(who, first.what());
        this.hand = Flower.whereHand(who);
        who.eyes().look2(this.hand, false);
    }

    private void inHand(BoryaEntity who, ItemStack what) {
        who.equipStack(EquipmentSlot.OFFHAND, Stacks.copyWithCount(what, 1));
        who.setEquipmentDropChance(EquipmentSlot.OFFHAND, 0.0f);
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
        if (who.age - this.lookWith2 >= 10) {
            this.say2(who);
        }
    }

    private void say2(BoryaEntity who) {
        Flowers flowers = who.flowers();
        if (!flowers.wait2(who.getEntityWorld().getTime())) {
            this.ended = true;
            return;
        }
        Identifier STOCK = flowers.first().kind();
        Flowers.Choice choice = flowers.choice(who);
        if (choice == null) {
            this.faceSkin(who, STOCK);
            return;
        }
        this.inHand(who, choice.inHand());
        if (this.you != null) {
            who.eyes().look2((Entity)this.you);
        }
        if (!Remark.say2(who, choice.kind(), this, choice.exists())) {
            McFriend.LOGGER.info("Боря: цветок, сказать не вышло: {}", choice.kind().getPath());
            this.faceSkin(who, STOCK);
            return;
        }
        flowers.willSay(who, choice);
        this.step2 = Step.SAY;
    }

    private void faceSkin(BoryaEntity who, Identifier kind) {
        who.flowers().forgets();
        who.eyes().antic(Flowers.faceSkin(kind), 1.5f);
        this.ended = true;
    }

    @Override
    public boolean done(BoryaEntity who) {
        if (this.ended) {
            return true;
        }
        return switch (this.step2.ordinal()) {
            default -> throw new IllegalStateException(null, null);
            case 0 -> {
                if (!(who.flowers().wait2(who.getEntityWorld().getTime()) || this.flower != null && this.flower.isAlive() && who.age - this.with <= 200 && !((double)this.flower.distanceTo((Entity)who) > 12.0))) {
                    yield true;
                }
                yield false;
            }
            case 1 -> false;
            case 2 -> !who.bubble().my(this);
        };
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.step2 == Step.GO) {
            who.stop();
            Gaze.release2(who, this.flower);
        }
        who.flowers().forgets();
        Flower.byTakeFromHand(who);
        Gaze.release2(who, this.hand);
        Gaze.release2(who, this.you);
        this.flower = null;
        this.you = null;
        this.hand = null;
    }

    public static void byTakeFromHand(BoryaEntity who) {
        if (who.getOffHandStack().getItem().isIn(ItemTags.FLOWERS)) {
            who.equipStack(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            who.setEquipmentDropChance(EquipmentSlot.OFFHAND, 0.085f);
        }
    }

    private static enum Step {
        GO,
        LOOK2,
        SAY;

    }
}

