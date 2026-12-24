package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.phys.Vec3;

final class Smeltery {
    static final double CLOSE = 2.0;
    static final int WILL_REACH = 1200;
    static final int LOOK2 = 10;
    private final BlockPos furnace;
    private Smeltery.Step step2 = Smeltery.Step.GO;
    private int tick2;
    private int trip = -1;
    private long goNotEarly;
    private long willReachTo = -1L;
    private int notLeftPlace;
    String whySo = "";

    Smeltery(BlockPos furnace) {
        this.furnace = furnace.immutable();
    }

    Smeltery.Step step2() {
        return this.step2;
    }

    boolean tick(BoryaEntity who, ServerLevel world3, Object whose) {
        if (this.step2 != Smeltery.Step.READY && this.step2 != Smeltery.Step.NOT_LEFT_PLACE) {
            IronStock emph = who.stockIron();
            AbstractFurnaceBlockEntity furnace2 = Furnace.there(world3, this.furnace);
            if (furnace2 == null) {
                return this.ended(who, Smeltery.Step.NOT_LEFT_PLACE, "печки нет");
            }

            if (emph.debt() > 0) {
                return this.ended(who, Smeltery.Step.READY, "ты забрал из печки");
            }

            if (who.answer3()) {
                return false;
            }

            Vec3 center = Vec3.atCenterOf(this.furnace);
            switch (this.step2) {
                case GO:
                    if (this.willReachTo < 0L) {
                        this.willReachTo = world3.getGameTime() + 1200L;
                    }

                    if (this.alongWillReach(who, world3)) {
                        if (this.trip >= 0 && who.trip() == this.trip) {
                            who.stop();
                        }

                        this.trip = -1;
                        this.step2 = Smeltery.Step.ALONG_RETURN;
                        this.tick2 = 0;
                    } else if (this.notLeftPlace >= 3 || world3.getGameTime() > this.willReachTo) {
                        return this.ended(who, Smeltery.Step.NOT_LEFT_PLACE, "не дошёл до печки");
                    }
                    break;
                case ALONG_RETURN:
                    Gaze.eye3(who, center);
                    if (++this.tick2 >= 6 && (Gaze.asideTo(who, center) <= 15.0 || this.tick2 >= 30)) {
                        this.step2 = Smeltery.Step.PLACED;
                        this.tick2 = 0;
                    }
                    break;
                case PLACED:
                    Gaze.eye3(who, center);
                    emph.recount();
                    IronThings.Spread r2 = emph.spread(who, world3);
                    int put = Math.min(Math.max(0, r2.onPrepGoals - r2.ingot - r2.inFurnace), r2.raw);
                    if (put > 0) {
                        if (emph.smelter2() == null) {
                            if (!Furnace.free(world3, this.furnace)) {
                                return this.ended(who, Smeltery.Step.NOT_LEFT_PLACE, "печка занята");
                            }

                            emph.began2(world3, this.furnace);
                        }

                        boolean grip2 = Furnace.heatIt(who, world3, furnace2, Furnace.ore(furnace2) + put);
                        if (!grip2 && Furnace.fire(world3, furnace2) <= 0) {
                            if (emph.myInFurnace() <= 0) {
                                emph.ended();
                            }

                            return this.ended(who, Smeltery.Step.NOT_LEFT_PLACE, "топить нечем");
                        }

                        int lay = Furnace.placedOre(who, furnace2, put);
                        emph.placedOre(world3, lay);
                        who.swing(InteractionHand.MAIN_HAND);
                        world3.playSound(null, this.furnace, SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 0.5F, 1.3F);
                        McFriend.LOGGER
                            .info(
                                "Боря: железо — положил в печку {} сырья {} (хотел {}), огня хватает: {}",
                                new Object[]{this.furnace.toShortString(), lay, put, grip2}
                            );
                    }

                    if (emph.smelter2() == null) {
                        return this.ended(who, Smeltery.Step.READY, "плавить нечего");
                    }

                    this.step2 = Smeltery.Step.STANDS;
                    this.tick2 = 0;
                    break;
                case STANDS:
                    Gaze.eye3(who, center);
                    this.tick2++;
                    if (this.tick2 == 30 && !emph.willSayFurnace()) {
                        emph.willSayFurnace(true);
                        Remark.say2(who, Lines.FURNACE_WAIT, whose);
                    }

                    if (this.tick2 % 10 != 0) {
                        return false;
                    }

                    if (emph.fuelTookAway() > 0) {
                        int was = Furnace.fire(world3, furnace2);
                        boolean grip2 = Furnace.heatIt(who, world3, furnace2, Furnace.ore(furnace2));
                        boolean slippedUnder = Furnace.fire(world3, furnace2) > was;
                        if (slippedUnder) {
                            Remark.say2(who, Lines.FURNACE_FUEL, whose);
                            who.swing(InteractionHand.MAIN_HAND);
                            if (grip2) {
                                emph.fuelSlippedUnder();
                            }
                        } else if (grip2) {
                            emph.fuelSlippedUnder();
                        } else if (Furnace.fire(world3, furnace2) <= 0) {
                            emph.debtBehindFuel();
                            return this.ended(who, Smeltery.Step.READY, "топливо забрали, топить нечем");
                        }
                    }

                    int ore = Furnace.ore(furnace2);
                    int ready = Math.min(Furnace.ingot(furnace2), emph.myInFurnace());
                    if (ore > 0 && Furnace.fire(world3, furnace2) <= 0 && !Furnace.heatIt(who, world3, furnace2, ore) && Furnace.fire(world3, furnace2) <= 0 && ready <= 0) {
                        return this.ended(who, Smeltery.Step.NOT_LEFT_PLACE, "огонь погас, топить нечем");
                    }

                    IronThings.Spread secondResult = emph.spread(who, world3);
                    boolean grip = secondResult.firstWait > 0 && ready + secondResult.ingotUnderHerAcc >= secondResult.firstWait;
                    boolean all = ore <= 0 || emph.myInFurnace() <= ready;
                    if (ready > 0 && (grip || all)) {
                        int take = Furnace.takeIngot(who, furnace2, ready);
                        emph.tookAwayIngot(world3, take);
                        who.swing(InteractionHand.MAIN_HAND);
                        world3.playSound(null, who.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.3F, 1.2F);
                        McFriend.LOGGER.info("Боря: железо — взял из печки {} слитков, в печке моего ещё {}", take, emph.myInFurnace());
                        return this.ended(who, Smeltery.Step.READY, "");
                    }

                    if (ready <= 0 && all) {
                        emph.ended();
                        return this.ended(who, Smeltery.Step.READY, "в печке моего нет");
                    }

                    if (secondResult.existsNow()) {
                        return this.ended(who, Smeltery.Step.READY, "");
                    }
            }

            return false;
        } else {
            return true;
        }
    }

    private boolean ended(BoryaEntity who, Smeltery.Step than, String whySo) {
        this.whySo = whySo;
        this.step2 = than;
        this.throwName2(who);
        if (!whySo.isEmpty()) {
            McFriend.LOGGER.info("Боря: железо — у печки {}: {}", this.furnace.toShortString(), whySo);
        }

        return true;
    }

    void throwName2(BoryaEntity who) {
        Gaze.release2(who, Vec3.atCenterOf(this.furnace));
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }

        this.trip = -1;
    }

    private boolean alongWillReach(BoryaEntity who, ServerLevel world3) {
        double dx = who.getX() - (this.furnace.getX() + 0.5);
        double dz = who.getZ() - (this.furnace.getZ() + 0.5);
        if (Math.hypot(dx, dz) <= 2.0 && Math.abs(who.getY() - this.furnace.getY()) < 2.5) {
            return true;
        }

        long now2 = world3.getGameTime();
        boolean go2 = this.trip >= 0 && who.trip() == this.trip;
        if (!go2 && now2 >= this.goNotEarly) {
            BlockPos whereTo = WoodenThings.whereGettingUp(world3, who, this.furnace);
            if (whereTo != null && who.sendTo(whereTo)) {
                this.trip = who.trip();
            } else {
                this.notLeftPlace++;
            }

            this.goNotEarly = now2 + 20L;
        }

        return false;
    }

    enum Step {
        GO,
        ALONG_RETURN,
        PLACED,
        STANDS,
        READY,
        NOT_LEFT_PLACE;
    }
}
