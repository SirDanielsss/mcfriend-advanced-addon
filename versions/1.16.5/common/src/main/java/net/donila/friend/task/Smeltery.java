/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.WoodenThings;
import net.donila.friend.task.IronThings;
import net.donila.friend.task.IronStock;
import net.donila.friend.task.Furnace;
import net.minecraft.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;

final class Smeltery {
    static final double CLOSE = 2.0;
    static final int WILL_REACH = 1200;
    static final int LOOK2 = 10;
    private final BlockPos furnace;
    private Step step2 = Step.GO;
    private int tick2;
    private int trip = -1;
    private long goNotEarly;
    private long willReachTo = -1L;
    private int notLeftPlace;
    String whySo = "";

    Smeltery(BlockPos furnace) {
        this.furnace = furnace.toImmutable();
    }

    Step step2() {
        return this.step2;
    }

    boolean tick(BoryaEntity who, ServerWorld world3, Object whose) {
        if (this.step2 == Step.READY || this.step2 == Step.NOT_LEFT_PLACE) {
            return true;
        }
        IronStock emph = who.stockIron();
        AbstractFurnaceBlockEntity furnace2 = Furnace.there(world3, this.furnace);
        if (furnace2 == null) {
            return this.ended(who, Step.NOT_LEFT_PLACE, "печки нет");
        }
        if (emph.debt() > 0) {
            return this.ended(who, Step.READY, "ты забрал из печки");
        }
        if (who.answer3()) {
            return false;
        }
        Vec3d center = Vec3d.ofCenter((Vec3i)this.furnace);
        switch (this.step2.ordinal()) {
            case 0: {
                if (this.willReachTo < 0L) {
                    this.willReachTo = world3.getTime() + 1200L;
                }
                if (this.alongWillReach(who, world3)) {
                    if (this.trip >= 0 && who.trip() == this.trip) {
                        who.stop();
                    }
                    this.trip = -1;
                    this.step2 = Step.ALONG_RETURN;
                    this.tick2 = 0;
                    break;
                }
                if (this.notLeftPlace < 3 && world3.getTime() <= this.willReachTo) break;
                return this.ended(who, Step.NOT_LEFT_PLACE, "не дошёл до печки");
            }
            case 1: {
                Gaze.eye3(who, center);
                if (++this.tick2 < 6 || !(Gaze.asideTo((MobEntity)who, center) <= 15.0) && this.tick2 < 30) break;
                this.step2 = Step.PLACED;
                this.tick2 = 0;
                break;
            }
            case 2: {
                Gaze.eye3(who, center);
                emph.recount();
                IronThings.Spread r2 = emph.spread(who, world3);
                int put = Math.min(Math.max(0, r2.onPrepGoals - r2.ingot - r2.inFurnace), r2.raw);
                if (put > 0) {
                    boolean grip2;
                    if (emph.smelter2() == null) {
                        if (!Furnace.free(world3, this.furnace)) {
                            return this.ended(who, Step.NOT_LEFT_PLACE, "печка занята");
                        }
                        emph.began2(world3, this.furnace);
                    }
                    if (!(grip2 = Furnace.heatIt(who, world3, furnace2, Furnace.ore(furnace2) + put)) && Furnace.fire(world3, furnace2) <= 0) {
                        if (emph.myInFurnace() <= 0) {
                            emph.ended();
                        }
                        return this.ended(who, Step.NOT_LEFT_PLACE, "топить нечем");
                    }
                    int lay = Furnace.placedOre(who, furnace2, put);
                    emph.placedOre(world3, lay);
                    who.swingHand(Hand.MAIN_HAND);
                    world3.playSound(null, this.furnace, SoundEvents.BLOCK_STONE_PLACE, SoundCategory.BLOCKS, 0.5f, 1.3f);
                    McFriend.LOGGER.info("Боря: железо — положил в печку {} сырья {} (хотел {}), огня хватает: {}", new Object[]{this.furnace.toShortString(), lay, put, grip2});
                }
                if (emph.smelter2() == null) {
                    return this.ended(who, Step.READY, "плавить нечего");
                }
                this.step2 = Step.STANDS;
                this.tick2 = 0;
                break;
            }
            case 3: {
                boolean all;
                Gaze.eye3(who, center);
                ++this.tick2;
                if (this.tick2 == 30 && !emph.willSayFurnace()) {
                    emph.willSayFurnace(true);
                    Remark.say2(who, Lines.FURNACE_WAIT, whose);
                }
                if (this.tick2 % 10 != 0) {
                    return false;
                }
                if (emph.fuelTookAway() > 0) {
                    boolean slippedUnder;
                    int was = Furnace.fire(world3, furnace2);
                    boolean grip2 = Furnace.heatIt(who, world3, furnace2, Furnace.ore(furnace2));
                    boolean bl = slippedUnder = Furnace.fire(world3, furnace2) > was;
                    if (slippedUnder) {
                        Remark.say2(who, Lines.FURNACE_FUEL, whose);
                        who.swingHand(Hand.MAIN_HAND);
                        if (grip2) {
                            emph.fuelSlippedUnder();
                        }
                    } else if (grip2) {
                        emph.fuelSlippedUnder();
                    } else if (Furnace.fire(world3, furnace2) <= 0) {
                        emph.debtBehindFuel();
                        return this.ended(who, Step.READY, "топливо забрали, топить нечем");
                    }
                }
                int ore = Furnace.ore(furnace2);
                int ready = Math.min(Furnace.ingot(furnace2), emph.myInFurnace());
                if (ore > 0 && Furnace.fire(world3, furnace2) <= 0 && !Furnace.heatIt(who, world3, furnace2, ore) && Furnace.fire(world3, furnace2) <= 0 && ready <= 0) {
                    return this.ended(who, Step.NOT_LEFT_PLACE, "огонь погас, топить нечем");
                }
                IronThings.Spread r2 = emph.spread(who, world3);
                boolean grip = r2.firstWait > 0 && ready + r2.ingotUnderHerAcc >= r2.firstWait;
                boolean bl = all = ore <= 0 || emph.myInFurnace() <= ready;
                if (ready > 0 && (grip || all)) {
                    int take = Furnace.takeIngot(who, furnace2, ready);
                    emph.tookAwayIngot(world3, take);
                    who.swingHand(Hand.MAIN_HAND);
                    world3.playSound(null, who.getBlockPos(), SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.NEUTRAL, 0.3f, 1.2f);
                    McFriend.LOGGER.info("Боря: железо — взял из печки {} слитков, в печке моего ещё {}", take, emph.myInFurnace());
                    return this.ended(who, Step.READY, "");
                }
                if (ready <= 0 && all) {
                    emph.ended();
                    return this.ended(who, Step.READY, "в печке моего нет");
                }
                if (!r2.existsNow()) break;
                return this.ended(who, Step.READY, "");
            }
        }
        return false;
    }

    private boolean ended(BoryaEntity who, Step than, String whySo) {
        this.whySo = whySo;
        this.step2 = than;
        this.throwName2(who);
        if (!whySo.isEmpty()) {
            McFriend.LOGGER.info("Боря: железо — у печки {}: {}", this.furnace.toShortString(), whySo);
        }
        return true;
    }

    void throwName2(BoryaEntity who) {
        Gaze.release2(who, Vec3d.ofCenter((Vec3i)this.furnace));
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        this.trip = -1;
    }

    private boolean alongWillReach(BoryaEntity who, ServerWorld world3) {
        boolean go2;
        double dz;
        double dx = who.getX() - ((double)this.furnace.getX() + 0.5);
        if (Math.hypot(dx, dz = who.getZ() - ((double)this.furnace.getZ() + 0.5)) <= 2.0 && Math.abs(who.getY() - (double)this.furnace.getY()) < 2.5) {
            return true;
        }
        long now2 = world3.getTime();
        boolean bl = go2 = this.trip >= 0 && who.trip() == this.trip;
        if (!go2 && now2 >= this.goNotEarly) {
            BlockPos whereTo = WoodenThings.whereGettingUp(world3, who, this.furnace);
            if (whereTo != null && who.WalkTo(whereTo)) {
                this.trip = who.trip();
            } else {
                ++this.notLeftPlace;
            }
            this.goNotEarly = now2 + 20L;
        }
        return false;
    }

    static enum Step {
        GO,
        ALONG_RETURN,
        PLACED,
        STANDS,
        READY,
        NOT_LEFT_PLACE;

    }
}

