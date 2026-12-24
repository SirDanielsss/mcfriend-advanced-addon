package net.donila.friend.task;

import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public final class PlantsGrove implements Task {
    static final int RANK = 1;
    public static final String TAKE = "берёт саженцы из сундука";
    public static final String PLANTED = "сажает рощу";
    public static final String HOME2 = "идёт домой";
    static final int LOOK_EVERY = 100;
    static final int WILL_REACH = 2400;
    static final double ARRIVED_HE = 8.0;
    private PlantsGrove.Step step2 = PlantsGrove.Step.TAKE;
    private BlockPos decision;
    private boolean ended;
    private boolean backBegan;
    private long lookIn = -4611686018427387904L;
    private int began;
    private final ToTheChest chest = new ToTheChest();
    private final Parcel parcel = new Parcel();
    private final Planter planter = new Planter();
    private final GroveToHome home2 = new GroveToHome();
    private static final BlockPos CHEST_NOT_NEED = new BlockPos(0, -10000, 0);

    @Override
    public String name() {
        return switch (this.step2) {
            case TAKE -> "берёт саженцы из сундука";
            default -> "сажает рощу";
            case BACK -> "кладёт саженцы в сундук";
            case HOME2 -> "идёт домой";
        };
    }

    @Override
    public int rank() {
        return 1;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.tasks().current() == this) {
            return !this.ended;
        }

        if (who.level() instanceof ServerLevel world3 && Grove.free(who)) {
            long now2 = world3.getGameTime();
            Grove grove = who.grove();
            if (now2 - this.lookIn < 100L && !grove.hold2(now2)) {
                return this.decision != null;
            } else {
                this.lookIn = now2;
                this.decision = null;
                HomeMemory.Home home = who.home().home();
                if (home != null && grove.nearby(who) && grove.timeToPlanted(world3, who)) {
                    boolean fromChest = Grove.inChest(world3, home) > 0 && grove.must(world3) > Grove.cellInSack(who);
                    this.decision = fromChest ? Grove.chestSapling(world3, home) : CHEST_NOT_NEED;
                    return this.decision != null;
                } else {
                    return false;
                }
            }
        } else {
            return false;
        }
    }

    private void iWillGo(BoryaEntity who) {
        this.step2 = PlantsGrove.Step.GO;
        this.began = who.tickCount;
        this.parcel.reset();
        Grove grove = who.grove();
        McFriend.LOGGER
            .info(
                "Боря: роща — с собой {} саженцев, иду сажать в {}{}",
                new Object[]{Grove.inSack(who), grove.middle().toShortString(), grove.plantMore() ? " (досаживаю)" : ""}
            );
        if (Grove.youNearby(who) && who.stockBlock().byOwnHome(who)) {
            Remark.say2(who, Lines.GROVE_GO, this, grove.mark2());
        }
    }

    @Override
    public void begin(BoryaEntity who) {
        this.step2 = PlantsGrove.Step.TAKE;
        this.ended = this.decision == null;
        this.backBegan = false;
        this.began = who.tickCount;
        this.parcel.reset();
        this.planter.reset();
        who.grove().release2();
        if (!this.ended) {
            if (this.decision == CHEST_NOT_NEED) {
                this.iWillGo(who);
            } else {
                this.chest.began2(who, this.decision);
                McFriend.LOGGER.info("Боря: роща — беру саженцы из сундука {}, с собой {}", this.decision.toShortString(), Grove.inSack(who));
            }
        }

        this.decision = null;
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!this.ended && who.level() instanceof ServerLevel world3) {
            Grove var6 = who.grove();
            switch (this.step2) {
                case TAKE:
                    ToTheChest.Result result = this.chest.tick(world3, who, boxN -> Grove.take2(who, boxN, var6.must(world3) - Grove.cellInSack(who)));
                    if (result == ToTheChest.Result.GO) {
                        return;
                    }

                    if (result != ToTheChest.Result.NOT_STEPPED_TO && Grove.inSack(who) != 0) {
                        this.iWillGo(who);
                        break;
                    }

                    McFriend.LOGGER.info("Боря: роща — из сундука ничего не взял ({})", result == ToTheChest.Result.READY ? "пусто" : "не дошёл");
                    this.ended = true;
                    return;
                case GO:
                    BlockPos ts = var6.middle();
                    if (ts == null) {
                        this.back();
                        return;
                    }

                    if (Math.hypot(who.getX() - (ts.getX() + 0.5), who.getZ() - (ts.getZ() + 0.5)) <= 8.0) {
                        if (this.parcel.go2(who)) {
                            who.stop();
                        }

                        this.planter.began2(world3, who, var6);
                        this.step2 = PlantsGrove.Step.PLANTED;
                        return;
                    }

                    if (who.tickCount - this.began > 2400) {
                        McFriend.LOGGER.info("Боря: роща — до рощи не дошёл, несу саженцы назад");
                        this.back();
                        return;
                    }

                    this.parcel.toward(who, ts, Vec3.atBottomCenterOf(ts), 2.0);
                    break;
                case PLANTED:
                    if (!this.planter.tick(world3, who, var6)) {
                        return;
                    }

                    McFriend.LOGGER.info("Боря: роща — посадил {}, саженцев с собой {}", this.planter.planted(), Grove.inSack(who));
                    var6.plantMore(false);
                    if (Grove.inSack(who) > 0) {
                        this.back();
                    } else if (!who.stockBlock().byOwnHome(who)) {
                        this.step2 = PlantsGrove.Step.HOME2;
                        this.home2.began2(who);
                    } else {
                        this.ended = true;
                    }
                    break;
                case BACK:
                    if (!this.backBegan) {
                        HomeMemory.Home home = who.home().home();
                        BlockPos with = home == null ? null : Grove.chestWithPlace(world3, who, home);
                        if (with == null) {
                            this.ended = true;
                            return;
                        }

                        this.chest.began2(who, with);
                        this.backBegan = true;
                    }

                    if (this.chest.tick(world3, who, boxN -> Box.move(who.bag(), boxN, Grove::sapling, Integer.MAX_VALUE)) != ToTheChest.Result.GO) {
                        McFriend.LOGGER.info("Боря: роща — остаток в сундук, с собой {}", Grove.inSack(who));
                        this.ended = true;
                    }
                    break;
                case HOME2:
                    if (this.home2.tick(world3, who)) {
                        this.ended = true;
                    }
            }
        }
    }

    private void back() {
        this.step2 = PlantsGrove.Step.BACK;
        this.backBegan = false;
    }

    @Override
    public boolean done(BoryaEntity who) {
        if (!(!this.ended && who.level() instanceof ServerLevel world3)) {
            return true;
        } else {
            return this.step2 != PlantsGrove.Step.GO && this.step2 != PlantsGrove.Step.PLANTED
                ? false
                : Grove.timeToThrow(world3, who) || Grove.pours(world3, who.grove().middle());
        }
    }

    @Override
    public void end(BoryaEntity who) {
        Grove grove = who.grove();
        boolean interrupted = !this.ended && (this.step2 == PlantsGrove.Step.GO || this.step2 == PlantsGrove.Step.PLANTED) && Grove.inSack(who) > 0;
        if (interrupted) {
            grove.plantMore(true);
            McFriend.LOGGER.info("Боря: роща — посадку перебили, с собой {} саженцев: досажу потом", Grove.inSack(who));
        }

        if (who.level() instanceof ServerLevel world3) {
            this.chest.closes2(world3);
            if (interrupted && Grove.pours(world3, grove.middle())) {
                grove.hold(world3.getGameTime());
            }

            this.lookIn = interrupted ? -4611686018427387904L : world3.getGameTime();
        }

        this.chest.stop(who);
        if (this.parcel.go2(who)) {
            who.stop();
        }

        this.planter.stop(who);
        this.planter.reset();
        this.home2.stop(who);
        this.ended = false;
        this.step2 = PlantsGrove.Step.TAKE;
    }

    @Override
    public String doing() {
        return this.step2.name().toLowerCase(Locale.ROOT);
    }

    private enum Step {
        TAKE,
        GO,
        PLANTED,
        BACK,
        HOME2;
    }
}
