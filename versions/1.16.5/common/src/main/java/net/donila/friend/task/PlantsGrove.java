/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Task;
import net.donila.friend.task.ToTheChest;
import net.donila.friend.task.GroveToHome;
import net.donila.friend.task.Parcel;
import net.donila.friend.task.Grove;
import net.donila.friend.task.Planter;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

public final class PlantsGrove
implements Task {
    static final int RANK = 1;
    public static final String TAKE = "берёт саженцы из сундука";
    public static final String PLANTED = "сажает рощу";
    public static final String HOME2 = "идёт домой";
    static final int LOOK_EVERY = 100;
    static final int WILL_REACH = 2400;
    static final double ARRIVED_HE = 8.0;
    private Step step2 = Step.TAKE;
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
        return switch (this.step2.ordinal()) {
            case 0 -> TAKE;
            case 3 -> "кладёт саженцы в сундук";
            case 4 -> HOME2;
            default -> PLANTED;
        };
    }

    @Override
    public int rank() {
        return 1;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        ServerWorld world3;
        block7: {
            block6: {
                if (who.tasks().current() == this) {
                    return !this.ended;
                }
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block6;
                world3 = (ServerWorld)world;
                if (Grove.free(who)) break block7;
            }
            return false;
        }
        long now2 = world3.getTime();
        Grove grove = who.grove();
        if (now2 - this.lookIn < 100L && !grove.hold2(now2)) {
            return this.decision != null;
        }
        this.lookIn = now2;
        this.decision = null;
        HomeMemory.Home home = who.home().home();
        if (home == null || !grove.nearby(who) || !grove.timeToPlanted(world3, who)) {
            return false;
        }
        boolean fromChest = Grove.inChest(world3, home) > 0 && grove.must(world3) > Grove.cellInSack(who);
        this.decision = fromChest ? Grove.chestSapling(world3, home) : CHEST_NOT_NEED;
        return this.decision != null;
    }

    private void iWillGo(BoryaEntity who) {
        this.step2 = Step.GO;
        this.began = who.age;
        this.parcel.reset();
        Grove grove = who.grove();
        McFriend.LOGGER.info("Боря: роща — с собой {} саженцев, иду сажать в {}{}", new Object[]{Grove.inSack(who), grove.middle().toShortString(), grove.plantMore() ? " (досаживаю)" : ""});
        if (Grove.youNearby(who) && who.stockBlock().byOwnHome(who)) {
            Remark.say2(who, Lines.GROVE_GO, this, grove.mark2());
        }
    }

    @Override
    public void begin(BoryaEntity who) {
        this.step2 = Step.TAKE;
        this.ended = this.decision == null;
        this.backBegan = false;
        this.began = who.age;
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
        World world;
        if (this.ended || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        Grove grove = who.grove();
        switch (this.step2.ordinal()) {
            case 0: {
                ToTheChest.Result result = this.chest.tick(world3, who, boxN -> Grove.take2(who, boxN, grove.must(world3) - Grove.cellInSack(who)));
                if (result == ToTheChest.Result.GO) {
                    return;
                }
                if (result == ToTheChest.Result.NOT_STEPPED_TO || Grove.inSack(who) == 0) {
                    McFriend.LOGGER.info("Боря: роща — из сундука ничего не взял ({})", (result == ToTheChest.Result.READY ? "пусто" : "не дошёл"));
                    this.ended = true;
                    return;
                }
                this.iWillGo(who);
                break;
            }
            case 1: {
                BlockPos ts = grove.middle();
                if (ts == null) {
                    this.back();
                    return;
                }
                if (Math.hypot(who.getX() - ((double)ts.getX() + 0.5), who.getZ() - ((double)ts.getZ() + 0.5)) <= 8.0) {
                    if (this.parcel.go2(who)) {
                        who.stop();
                    }
                    this.planter.began2(world3, who, grove);
                    this.step2 = Step.PLANTED;
                    return;
                }
                if (who.age - this.began > 2400) {
                    McFriend.LOGGER.info("Боря: роща — до рощи не дошёл, несу саженцы назад");
                    this.back();
                    return;
                }
                this.parcel.toward(who, ts, Vec3d.ofBottomCenter((Vec3i)ts), 2.0);
                break;
            }
            case 2: {
                if (!this.planter.tick(world3, who, grove)) {
                    return;
                }
                McFriend.LOGGER.info("Боря: роща — посадил {}, саженцев с собой {}", this.planter.planted(), Grove.inSack(who));
                grove.plantMore(false);
                if (Grove.inSack(who) > 0) {
                    this.back();
                    break;
                }
                if (!who.stockBlock().byOwnHome(who)) {
                    this.step2 = Step.HOME2;
                    this.home2.began2(who);
                    break;
                }
                this.ended = true;
                break;
            }
            case 3: {
                if (!this.backBegan) {
                    BlockPos with;
                    HomeMemory.Home home = who.home().home();
                    BlockPos blockPos = with = home == null ? null : Grove.chestWithPlace(world3, who, home);
                    if (with == null) {
                        this.ended = true;
                        return;
                    }
                    this.chest.began2(who, with);
                    this.backBegan = true;
                }
                if (this.chest.tick(world3, who, boxN -> Box.move(who.bag(), boxN, Grove::sapling, Integer.MAX_VALUE)) == ToTheChest.Result.GO) break;
                McFriend.LOGGER.info("Боря: роща — остаток в сундук, с собой {}", Grove.inSack(who));
                this.ended = true;
                break;
            }
            case 4: {
                if (!this.home2.tick(world3, who)) break;
                this.ended = true;
            }
        }
    }

    private void back() {
        this.step2 = Step.BACK;
        this.backBegan = false;
    }

    @Override
    public boolean done(BoryaEntity who) {
        World world;
        if (this.ended || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return true;
        }
        ServerWorld world3 = (ServerWorld)world;
        if (this.step2 == Step.GO || this.step2 == Step.PLANTED) {
            return Grove.timeToThrow(world3, who) || Grove.pours(world3, who.grove().middle());
        }
        return false;
    }

    @Override
    public void end(BoryaEntity who) {
        World world;
        boolean interrupted;
        Grove grove = who.grove();
        boolean bl = interrupted = !this.ended && (this.step2 == Step.GO || this.step2 == Step.PLANTED) && Grove.inSack(who) > 0;
        if (interrupted) {
            grove.plantMore(true);
            McFriend.LOGGER.info("Боря: роща — посадку перебили, с собой {} саженцев: досажу потом", Grove.inSack(who));
        }
        if ((world = who.getEntityWorld()) instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            this.chest.closes2(world3);
            if (interrupted && Grove.pours(world3, grove.middle())) {
                grove.hold(world3.getTime());
            }
            this.lookIn = interrupted ? -4611686018427387904L : world3.getTime();
        }
        this.chest.stop(who);
        if (this.parcel.go2(who)) {
            who.stop();
        }
        this.planter.stop(who);
        this.planter.reset();
        this.home2.stop(who);
        this.ended = false;
        this.step2 = Step.TAKE;
    }

    @Override
    public String doing() {
        return this.step2.name().toLowerCase(Locale.ROOT);
    }

    private static enum Step {
        TAKE,
        GO,
        PLANTED,
        BACK,
        HOME2;

    }
}

