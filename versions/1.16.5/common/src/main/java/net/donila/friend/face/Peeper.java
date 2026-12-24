/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.face;
import net.minecraft.text.LiteralText;

import java.util.List;
import net.donila.friend.face.Eyes;
import net.donila.friend.face.Faced;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandler;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.world.World;

public class Peeper
extends PathAwareEntity
implements Faced {
    private static final TrackedData<NbtCompound> FACE = DataTracker.registerData(Peeper.class, (TrackedDataHandler)TrackedDataHandlerRegistry.TAG_COMPOUND);
    private final Eyes eyes = new Eyes((MobEntity)this, FACE);

    public Peeper(EntityType<? extends PathAwareEntity> type, World level) {
        super(type, level);
        this.setCustomName((Text)new LiteralText((String)"Лупоглазыч"));
        this.setCustomNameVisible(true);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return PathAwareEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.0);
    }

    @Override
    public Eyes eyes() {
        return this.eyes;
    }

    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(FACE, Eyes.began());
    }

    protected void initGoals() {
        this.goalSelector.add(0, (Goal)new SwimGoal((MobEntity)this));
    }

    public void tick() {
        super.tick();
        this.eyes.tick();
    }

    public boolean damage(DamageSource source, float amount) {
        boolean painful = super.damage(source, amount);
        if (painful && !this.getEntityWorld().isClient) {
            this.eyes.hit(source);
        }
        return painful;
    }

    public int getMaxLookYawChange() {
        return this.eyes.getHeadRotSpeed();
    }

    public int getMaxHeadRotation() {
        return this.eyes.getMaxHeadYRot();
    }

    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (this.eyes == null) {
            return;
        }
        this.eyes.numbers2(data);
    }

    public boolean isPushable() {
        return false;
    }
}

