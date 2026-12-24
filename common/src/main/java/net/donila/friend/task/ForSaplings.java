package net.donila.friend.task;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;

public final class ForSaplings implements Task {
    static final int RANK = 1;
    public static final String NAME = "собирает саженцы";
    static final int LOOK_EVERY = 40;
    static final int GATHER = 1200;
    static final int STILL_TREE = 600;
    static final int GATHER_LONG = 3600;
    private List<Grove.Felled> decision = List.of();
    private List<Grove.Felled> goals2 = List.of();
    private ForSaplings.Step step2 = ForSaplings.Step.GATHER;
    private long lookIn = -4611686018427387904L;
    private boolean ended;
    private int began;
    private int gather;
    private final Parcel parcel = new Parcel();
    private final Planter planter = new Planter();
    private final GroveToHome home2 = new GroveToHome();

    @Override
    public String name() {
        return switch (this.step2) {
            case PLANTED -> "сажает рощу";
            case HOME2 -> "идёт домой";
            default -> "собирает саженцы";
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
            if (now2 - this.lookIn < 40L) {
                return !this.decision.isEmpty();
            }

            this.lookIn = now2;
            this.decision = List.of();
            HomeMemory.Home home = who.home().home();
            if (home != null && Grove.mayGo(world3, who) && Grove.chestWithPlace(world3, who, home) != null) {
                List<Grove.Felled> toward = who.grove().call(world3, who);
                if (toward.stream().anyMatch(with -> Grove.pours(world3, with.lower()))) {
                    return false;
                }

                this.decision = toward;
                return !this.decision.isEmpty();
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    @Override
    public void begin(BoryaEntity who) {
        this.goals2 = this.decision;
        this.decision = List.of();
        this.ended = this.goals2.isEmpty();
        this.step2 = ForSaplings.Step.GATHER;
        this.began = who.tickCount;
        this.gather = Math.min(3600, 1200 + Math.max(0, this.goals2.size() - 1) * 600);
        this.parcel.reset();
        this.planter.reset();
        if (!this.ended && who.level() instanceof ServerLevel world3) {
            who.grove().release2();
            List<net.minecraft.world.phys.AABB> var5 = this.goals2.stream().map(Grove.Felled::frameBox).toList();
            who.wanted(
                "собирает саженцы",
                e -> var5.stream().anyMatch(r2 -> r2.contains(e.position())) && Wood.fallenWithTree(e.getItem()) && !(e.getOwner() instanceof Player),
                world3.getGameTime() + this.gather + 200L
            );
            boolean moreTimeN = this.goals2.stream().allMatch(with -> with.call() > 0);
            McFriend.LOGGER
                .info(
                    "Боря: роща — иду за саженцами к деревьям ({}): {}{}{}",
                    new Object[]{
                        this.goals2.size(),
                        this.goals2.stream().map(with -> with.lower().toShortString()).collect(Collectors.joining("; ")),
                        moreTimeN ? ", ещё раз: нападало после" : "",
                        this.goals2.stream().anyMatch(Grove.Felled::inGrove) ? " (есть в роще)" : ""
                    }
                );
            if (!moreTimeN && Grove.youNearby(who)) {
                Remark.say2(who, Lines.SAPLING_GO, this, who.grove().mark2());
            }
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!this.ended && who.level() instanceof ServerLevel world3) {
            switch (this.step2) {
                case PLANTED:
                    if (this.planter.tick(world3, who, who.grove())) {
                        McFriend.LOGGER.info("Боря: роща — посадил у срубленного {}, саженцев с собой {}", this.planter.planted(), Grove.inSack(who));
                        this.far2(world3, who);
                    }
                    break;
                case HOME2:
                    if (this.home2.tick(world3, who)) {
                        this.ended = true;
                    }
                    break;
                default:
                    List<ItemEntity> lying = this.goals2.stream().flatMap(with -> Grove.lying(world3, with).stream()).distinct().toList();
                    if (!lying.isEmpty() && who.tickCount - this.began <= this.gather) {
                        ItemEntity nearest = lying.stream().min(Comparator.comparingDouble(who::distanceToSqr)).orElseThrow();
                        this.parcel.toward(who, nearest.blockPosition(), nearest.position(), 1.5);
                        return;
                    }

                    who.notWanted("собирает саженцы");
                    who.grove().withTake(this.goals2);
                    if (this.parcel.go2(who)) {
                        who.stop();
                    }

                    McFriend.LOGGER
                        .info(
                            "Боря: роща — собрал у деревьев ({}), саженцев с собой {}{}",
                            new Object[]{this.goals2.size(), Grove.inSack(who), lying.isEmpty() ? "" : ", остальное не достал"}
                        );
                    if (this.goals2.stream().anyMatch(Grove.Felled::inGrove) && Grove.inSack(who) > 0) {
                        this.planter.began2(world3, who, who.grove());
                        if (!this.planter.empty()) {
                            this.step2 = ForSaplings.Step.PLANTED;
                            return;
                        }
                    }

                    this.far2(world3, who);
            }
        }
    }

    private void far2(ServerLevel world3, BoryaEntity who) {
        if (Grove.inSack(who) > 0) {
            who.grove().hold(world3.getGameTime());
            this.ended = true;
        } else if (this.step2 == ForSaplings.Step.PLANTED && !who.stockBlock().byOwnHome(who)) {
            this.step2 = ForSaplings.Step.HOME2;
            this.home2.began2(who);
        } else {
            this.ended = true;
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        if (!(!this.ended && who.level() instanceof ServerLevel world3)) {
            return true;
        } else {
            return this.step2 == ForSaplings.Step.HOME2 ? false : Grove.timeToThrow(world3, who) || Grove.pours(world3, who.blockPosition());
        }
    }

    @Override
    public void end(BoryaEntity who) {
        who.notWanted("собирает саженцы");
        if (this.parcel.go2(who)) {
            who.stop();
        }

        this.planter.stop(who);
        this.planter.reset();
        this.home2.stop(who);
        if (who.level() instanceof ServerLevel world3) {
            if (!this.ended && Grove.pours(world3, who.blockPosition())) {
                who.grove().hold(world3.getGameTime());
            }

            this.lookIn = world3.getGameTime();
        }

        this.goals2 = List.of();
        this.step2 = ForSaplings.Step.GATHER;
        this.ended = false;
    }

    @Override
    public String doing() {
        return switch (this.step2) {
            case PLANTED -> "сажает у срубленного";
            case HOME2 -> "домой";
            default -> this.goals2.isEmpty() ? "" : "к деревьям " + this.goals2.size();
        };
    }

    private enum Step {
        GATHER,
        PLANTED,
        HOME2;
    }
}
