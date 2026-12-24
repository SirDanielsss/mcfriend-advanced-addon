/*
 * Порт 1.21.1 -> 1.16.5 (yarn), сверено javap:
 * - DataValue/DataItem (1.21) -> DataTracker.Entry<?>; assignValues -> writeUpdatedEntries(List<Entry<?>>);
 *   mcfriend$все() = Map<Integer, Entry<?>>; сравнение сериализатора = getData().getType().
 * - xo/yo/zo, yRotO/xRotO, yBodyRotO/yHeadRotO -> prevX/prevY/prevZ, prevYaw/prevPitch, prevBodyYaw/prevHeadYaw;
 *   setPos/setYRot/setXRot -> setPosition и публичные поля yaw/pitch (setYaw/setPitch в 1.16.5 нет).
 * - calculateEntityAnimation(false) (1.21) = LivingEntity.method_29242(this,false) (1.16.5, не маппится);
 *   формула воспроизведена inline по байткоду (lastLimbDistance/limbDistance/limbAngle, sqrt(dx²+dz²)*4, clamp 1, lerp 0.4).
 * - walkAnimation.setSpeed(1.5F): WalkAnimationState в 1.16.5 НЕТ (поля только limbDistance/limbAngle) —
 *   буст скорости анимации не выражается, ветка сохранена как комментарий (единственное неполное место, см. отчёт).
 * - oAttackAnim/attackAnim/swingingArm/useItemRemaining/tickCount ->
 *   lastHandSwingProgress/handSwingProgress/preferredHand/itemUseTimeLeft/age.
 * - getSwimAmount -> getLeaningPitch; isInWater -> isTouchingWater; getBedOrientation -> getSleepingDirection;
 *   Direction.from2DDataValue -> Direction.fromHorizontal; Mth.lerp -> MathHelper.lerp.
 * - level().isClientSide -> getEntityWorld().isClient; eyes() — модовый Eyes (net.donila.friend.face), tick() есть.
 */
package net.donila.friend.okno;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.mixin.SynchedEntityDataAccess;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class BoryaDoll extends BoryaEntity {
    private float swim;
    private float swimAbout;
    private boolean inWater;
    private Direction bed;
    private boolean accepted;

    public BoryaDoll(World world3) {
        super(ModEntities.BORYA, world3);
    }

    public void accepted2(BoryaWindowFigure f) {
        for (int i = 0; i < BoryaWindowFigure.PLACE.size() && i < f.thing().size(); i++) {
            EquipmentSlot place3 = BoryaWindowFigure.PLACE.get(i);
            ItemStack came = f.thing().get(i);
            if (!ItemStack.areEqual(this.getEquippedStack(place3), came)) {
                this.equipStack(place3, came.copy());
            }
        }

        Map<Integer, DataTracker.Entry<?>> my = ((SynchedEntityDataAccess)this.getDataTracker()).mcfriendAll();
        List<DataTracker.Entry<?>> newOnes = new ArrayList<>();

        for (DataTracker.Entry<?> ch : f.numbers()) {
            int id = ch.getData().getId();
            DataTracker.Entry<?> my2 = id >= 0 ? my.get(id) : null;
            if (my2 != null && my2.getData().getType() == ch.getData().getType() && !equal(my2.get(), ch.get())) {
                newOnes.add(ch);
            }
        }

        if (!newOnes.isEmpty()) {
            this.getDataTracker().writeUpdatedEntries(newOnes);
        }

        if (this.accepted) {
            this.prevX = this.getX();
            this.prevY = this.getY();
            this.prevZ = this.getZ();
        } else {
            this.prevX = f.x();
            this.prevY = f.y();
            this.prevZ = f.z();
        }

        this.setPosition(f.x(), f.y(), f.z());
        this.prevYaw = this.accepted ? this.yaw : f.turns();
        this.prevPitch = this.accepted ? this.pitch : f.tilt();
        this.prevBodyYaw = this.accepted ? this.bodyYaw : f.body();
        this.prevHeadYaw = this.accepted ? this.headYaw : f.head();
        this.yaw = f.turns();
        this.pitch = f.tilt();
        this.bodyYaw = f.body();
        this.headYaw = f.head();
        this.updateLimbs();
        if (this.accepted && f.pain() > this.hurtTime) {
            // 1.21: this.walkAnimation.setSpeed(1.5F). В 1.16.5 WalkAnimationState нет:
            // фаза/амплитуда (limbAngle/limbDistance) задаются только движением, буст скорости не выражается.
        }

        this.lastHandSwingProgress = this.accepted ? this.handSwingProgress : f.windup();
        this.handSwingProgress = f.windup();
        this.preferredHand = f.rightSide() ? Hand.MAIN_HAND : Hand.OFF_HAND;
        this.hurtTime = f.pain();
        this.deathTime = f.deaths();
        this.swimAbout = this.accepted ? this.swim : f.swim();
        this.swim = f.swim();
        this.inWater = f.inWater();
        this.itemUseTimeLeft = f.pulls();
        this.bed = f.bed() >= 0 ? Direction.fromHorizontal(f.bed()) : null;
        this.age = f.tick();
        this.accepted = true;
        if (this.getEntityWorld().isClient) {
            this.eyes().tick();
        }
        this.snapTailTuck();
    }

    /* calculateEntityAnimation(false) 1.21 == LivingEntity.method_29242(this, false) 1.16.5 (байткод сверен). */
    private void updateLimbs() {
        this.lastLimbDistance = this.limbDistance;
        double dx = this.getX() - this.prevX;
        double dz = this.getZ() - this.prevZ;
        float g = MathHelper.sqrt(dx * dx + dz * dz) * 4.0F;
        if (g > 1.0F) {
            g = 1.0F;
        }
        this.limbDistance += (g - this.limbDistance) * 0.4F;
        this.limbAngle += this.limbDistance;
    }

    private static boolean equal(Object was, Object arrived) {
        return was instanceof ItemStack a && arrived instanceof ItemStack b ? ItemStack.areEqual(a, b) : Objects.equals(was, arrived);
    }

    /* 1.21 getSwimAmount(float); в 1.16.5 рендереры зовут getLeaningPitch. */
    @Override
    public float getLeaningPitch(float tickDelta) {
        return MathHelper.lerp(tickDelta, this.swimAbout, this.swim);
    }

    /* 1.21 isInWater(). */
    @Override
    public boolean isTouchingWater() {
        return this.inWater;
    }

    /* 1.21 getBedOrientation(). */
    @Override
    public Direction getSleepingDirection() {
        return this.bed;
    }
}