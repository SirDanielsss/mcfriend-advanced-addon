package net.donila.friend.face;

import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.DataValue;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.Level;

public class Peeper extends PathfinderMob implements Faced {
    private static final EntityDataAccessor<CompoundTag> FACE = SynchedEntityData.defineId(Peeper.class, EntityDataSerializers.COMPOUND_TAG);
    private final Eyes eyes = new Eyes(this, FACE);

    public Peeper(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setCustomName(Component.literal("Лупоглазыч"));
        this.setCustomNameVisible(true);
    }

    public static Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.MOVEMENT_SPEED, 0.0);
    }

    @Override
    public Eyes eyes() {
        return this.eyes;
    }

    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FACE, Eyes.began());
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
    }

    public void tick() {
        super.tick();
        this.eyes.tick();
    }

    public boolean hurt(DamageSource source, float amount) {
        boolean painful = super.hurt(source, amount);
        if (painful && !this.level().isClientSide) {
            this.eyes.hit(source);
        }

        return painful;
    }

    public int getHeadRotSpeed() {
        return this.eyes.getHeadRotSpeed();
    }

    public int getMaxHeadYRot() {
        return this.eyes.getMaxHeadYRot();
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
        super.onSyncedDataUpdated(data);
        if (this.eyes != null) {
            this.eyes.numbers2(data);
        }
    }

    public void onSyncedDataUpdated(List<DataValue<?>> entries) {
        super.onSyncedDataUpdated(entries);
        if (this.eyes != null) {
            this.eyes.numbers(entries);
        }
    }

    public boolean isPushable() {
        return false;
    }
}
