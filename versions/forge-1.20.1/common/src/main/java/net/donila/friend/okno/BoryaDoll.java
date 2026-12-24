package net.donila.friend.okno;

import java.util.ArrayList;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.List;
import java.util.Objects;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.mixin.SynchedEntityDataAccess;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.SynchedEntityData.DataItem;
import net.minecraft.network.syncher.SynchedEntityData.DataValue;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class BoryaDoll extends BoryaEntity {
    private float swim;
    private float swimAbout;
    private boolean inWater;
    private Direction bed;
    private boolean accepted;

    public BoryaDoll(Level world3) {
        super(ModEntities.BORYA, world3);
    }

    public void accepted2(BoryaWindowFigure f) {
        for (int i = 0; i < BoryaWindowFigure.PLACE.size() && i < f.thing().size(); i++) {
            EquipmentSlot place3 = BoryaWindowFigure.PLACE.get(i);
            ItemStack came = f.thing().get(i);
            if (!ItemStack.matches(this.getItemBySlot(place3), came)) {
                this.setItemSlot(place3, came.copy());
            }
        }

        Int2ObjectMap<DataItem<?>> my = ((SynchedEntityDataAccess)this.getEntityData()).mcfriend$all();
        List<DataValue<?>> newOnes = new ArrayList<>();

        for (DataValue<?> ch : f.numbers()) {
            DataItem<?> my2 = my.get(ch.id());
            if (my2 != null && my2.getAccessor().getSerializer() == ch.serializer() && !equal(my2.getValue(), ch.value())) {
                newOnes.add(ch);
            }
        }

        if (!newOnes.isEmpty()) {
            this.getEntityData().assignValues(newOnes);
        }

        if (this.accepted) {
            this.xo = this.getX();
            this.yo = this.getY();
            this.zo = this.getZ();
        } else {
            this.xo = f.x();
            this.yo = f.y();
            this.zo = f.z();
        }

        this.setPos(f.x(), f.y(), f.z());
        this.yRotO = this.accepted ? this.getYRot() : f.turns();
        this.xRotO = this.accepted ? this.getXRot() : f.tilt();
        this.yBodyRotO = this.accepted ? this.yBodyRot : f.body();
        this.yHeadRotO = this.accepted ? this.yHeadRot : f.head();
        this.setYRot(f.turns());
        this.setXRot(f.tilt());
        this.yBodyRot = f.body();
        this.yHeadRot = f.head();
        this.calculateEntityAnimation(false);
        if (this.accepted && f.pain() > this.hurtTime) {
            this.walkAnimation.setSpeed(1.5F);
        }

        this.oAttackAnim = this.accepted ? this.attackAnim : f.windup();
        this.attackAnim = f.windup();
        this.swingingArm = f.rightSide() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        this.hurtTime = f.pain();
        this.deathTime = f.deaths();
        this.swimAbout = this.accepted ? this.swim : f.swim();
        this.swim = f.swim();
        this.inWater = f.inWater();
        this.useItemRemaining = f.pulls();
        this.bed = f.bed() >= 0 ? Direction.from2DDataValue(f.bed()) : null;
        this.tickCount = f.tick();
        this.accepted = true;
        if (this.level().isClientSide) {
            this.eyes().tick();
        }
    }

    public void freeze() {
        if (this.accepted) {
            this.xo = this.getX();
            this.yo = this.getY();
            this.zo = this.getZ();
            this.yRotO = this.getYRot();
            this.xRotO = this.getXRot();
            this.yBodyRotO = this.yBodyRot;
            this.yHeadRotO = this.yHeadRot;
            this.oAttackAnim = this.attackAnim;
            this.swimAbout = this.swim;
            this.calculateEntityAnimation(false);
        }
    }

    private static boolean equal(Object was, Object arrived) {
        return was instanceof ItemStack a && arrived instanceof ItemStack b ? ItemStack.matches(a, b) : Objects.equals(was, arrived);
    }

    public float getSwimAmount(float tickDelta) {
        return Mth.lerp(tickDelta, this.swimAbout, this.swim);
    }

    public boolean isInWater() {
        return this.inWater;
    }

    @Override
    public Direction getBedOrientation() {
        return this.bed;
    }
}
