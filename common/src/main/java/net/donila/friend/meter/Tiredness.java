package net.donila.friend.meter;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Faint;
import net.minecraft.nbt.CompoundTag;

public final class Tiredness {
    public static final double DIG = 2.0;
    public static final double BUILDING = 1.5;
    public static final double SWIM = 1.5;
    public static final double RUN = 1.1;
    public static final double HUNGER = 1.2;
    public static final double VERY_HUNGER = 2.0;
    public static final double NIGHTS_TICK = 10918.0;
    public static final double BEHIND_TICK_SLEEP = 9.159186664224216E-4;
    public static final double TIRED2 = 3.0;
    public static final double WITHOUT_STRENGTH = 1.0;
    public static final double RESTED = 5.0;
    private double tookFromHunger;
    private long wasDay = -1L;
    private boolean rested;
    private boolean refusalBehindMe;

    public void tick(BoryaEntity who) {
        Meter ENERGY = who.meters().get("энергия");
        if (ENERGY != null) {
            long day = who.level().getDayTime();
            long pastTense = this.wasDay < 0L ? 1L : day - this.wasDay;
            this.wasDay = day;
            if (ENERGY.value() <= 1.0) {
                this.rested = true;
            } else if (ENERGY.value() >= 5.0) {
                this.rested = false;
                this.refusalBehindMe = false;
            }

            if (Faint.lying(who)) {
                ENERGY.speed(0.0);
                ENERGY.add(8.333333333333334E-4);
                if (pastTense > 400L && ENERGY.value() < 3.0) {
                    ENERGY.set(3.0);
                }
            } else if (who.inFaint()) {
                ENERGY.speed(0.0);
            } else if (who.isSleeping()) {
                long sleep = Math.max(1L, pastTense);
                ENERGY.speed(0.0);
                ENERGY.add(9.159186664224216E-4 * sleep);
                if (who.getHealth() < who.getMaxHealth()) {
                    who.heal((float)(who.getMaxHealth() * (float)sleep / 10918.0));
                }
            } else {
                double work = 1.0;
                if (who.digNow() || who.fightHimNow()) {
                    work = Math.max(work, 2.0);
                }

                if (who.putsNow()) {
                    work = Math.max(work, 1.5);
                }

                if (who.isInWater() && who.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4) {
                    work = Math.max(work, 1.5);
                }

                if (who.isSprinting()) {
                    work = Math.max(work, 1.1);
                }

                double satiety = who.meters().value("сытость");
                double hunger = satiety < 2.0 ? 2.0 : (satiety < 5.0 ? 1.2 : 1.0);
                ENERGY.speed(work * hunger);
                if (ENERGY.value() > ENERGY.min()) {
                    this.tookFromHunger = this.tookFromHunger + ENERGY.perMinute() * work * (hunger - 1.0) / 1200.0;
                }
            }
        }
    }

    public void ate(BoryaEntity who) {
        Meter ENERGY = who.meters().get("энергия");
        if (ENERGY != null && this.tookFromHunger > 0.0) {
            ENERGY.add(this.tookFromHunger);
        }

        this.tookFromHunger = 0.0;
    }

    public double tookFromHunger() {
        return this.tookFromHunger;
    }

    public static boolean tired(BoryaEntity who) {
        return who.meters().value("энергия") < 3.0;
    }

    public static boolean withoutStrength(BoryaEntity who) {
        return who.meters().value("энергия") <= 1.0;
    }

    public static boolean rested(BoryaEntity who) {
        return withoutStrength(who) || who.tired().rested && who.meters().value("энергия") < 5.0;
    }

    public static boolean step(BoryaEntity who) {
        return tired(who) || rested(who);
    }

    public boolean refusalBehindMe() {
        return this.refusalBehindMe;
    }

    public void refusalBehindMe(boolean refused) {
        this.refusalBehindMe = refused;
    }

    public void save(CompoundTag tag) {
        tag.putDouble("отнялГолод", this.tookFromHunger);
        tag.putBoolean("отдыхает", this.rested);
        tag.putBoolean("отказалЗаМной", this.refusalBehindMe);
    }

    public void load(CompoundTag tag) {
        this.tookFromHunger = Math.max(0.0, tag.getDouble("отнялГолод"));
        this.rested = tag.getBoolean("отдыхает");
        this.refusalBehindMe = tag.getBoolean("отказалЗаМной");
    }
}
