/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.donila.friend.shim.ItemOwner;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Task;
import net.donila.friend.task.Wood;
import net.donila.friend.task.GroveToHome;
import net.donila.friend.task.Parcel;
import net.donila.friend.task.Grove;
import net.donila.friend.task.Planter;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public final class ForSaplings
implements Task {
    static final int RANK = 1;
    public static final String NAME = "собирает саженцы";
    static final int LOOK_EVERY = 40;
    static final int GATHER = 1200;
    static final int STILL_TREE = 600;
    static final int GATHER_LONG = 3600;
    private List<Grove.Felled> decision = List.of();
    private List<Grove.Felled> goals2 = List.of();
    private Step step2 = Step.GATHER;
    private long lookIn = -4611686018427387904L;
    private boolean ended;
    private int began;
    private int gather;
    private final Parcel parcel = new Parcel();
    private final Planter planter = new Planter();
    private final GroveToHome home2 = new GroveToHome();

    @Override
    public String name() {
        return switch (this.step2.ordinal()) {
            case 1 -> "сажает рощу";
            case 2 -> "идёт домой";
            default -> NAME;
        };
    }

    @Override
    public int rank() {
        return 1;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        ServerWorld world3;
        block8: {
            block7: {
                if (who.tasks().current() == this) {
                    return !this.ended;
                }
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block7;
                world3 = (ServerWorld)world;
                if (Grove.free(who)) break block8;
            }
            return false;
        }
        long now2 = world3.getTime();
        if (now2 - this.lookIn < 40L) {
            return !this.decision.isEmpty();
        }
        this.lookIn = now2;
        this.decision = List.of();
        HomeMemory.Home home = who.home().home();
        if (home == null || !Grove.mayGo(world3, who) || Grove.chestWithPlace(world3, who, home) == null) {
            return false;
        }
        List<Grove.Felled> toward = who.grove().call(world3, who);
        if (toward.stream().anyMatch(with -> Grove.pours(world3, with.lower()))) {
            return false;
        }
        this.decision = toward;
        return !this.decision.isEmpty();
    }

    @Override
    public void begin(BoryaEntity who) {
        World world;
        this.goals2 = this.decision;
        this.decision = List.of();
        this.ended = this.goals2.isEmpty();
        this.step2 = Step.GATHER;
        this.began = who.age;
        this.gather = Math.min(3600, 1200 + Math.max(0, this.goals2.size() - 1) * 600);
        this.parcel.reset();
        this.planter.reset();
        if (this.ended || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        who.grove().release2();
        List<Box> frameBox = this.goals2.stream().map(Grove.Felled::frameBox).toList();
        who.wanted(NAME, e -> frameBox.stream().anyMatch(r2 -> r2.contains(e.getPos())) && Wood.fallenWithTree(e.getStack()) && !(ItemOwner.of(e) instanceof PlayerEntity), world3.getTime() + (long)this.gather + 200L);
        boolean moreTimeN = this.goals2.stream().allMatch(with -> with.call() > 0);
        McFriend.LOGGER.info("Боря: роща — иду за саженцами к деревьям ({}): {}{}{}", new Object[]{this.goals2.size(), this.goals2.stream().map(with -> with.lower().toShortString()).collect(Collectors.joining("; ")), moreTimeN ? ", ещё раз: нападало после" : "", this.goals2.stream().anyMatch(Grove.Felled::inGrove) ? " (есть в роще)" : ""});
        if (!moreTimeN && Grove.youNearby(who)) {
            Remark.say2(who, Lines.SAPLING_GO, this, who.grove().mark2());
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        World world;
        if (this.ended || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        switch (this.step2.ordinal()) {
            case 1: {
                if (!this.planter.tick(world3, who, who.grove())) break;
                McFriend.LOGGER.info("Боря: роща — посадил у срубленного {}, саженцев с собой {}", this.planter.planted(), Grove.inSack(who));
                this.far2(world3, who);
                break;
            }
            case 2: {
                if (!this.home2.tick(world3, who)) break;
                this.ended = true;
                break;
            }
            default: {
                List<ItemEntity> lying = this.goals2.stream().flatMap(with -> Grove.lying(world3, with).stream()).distinct().toList();
                if (!lying.isEmpty() && who.age - this.began <= this.gather) {
                    ItemEntity nearest = lying.stream().min(Comparator.comparingDouble(arg_0 -> ((BoryaEntity)who).squaredDistanceTo(arg_0))).orElseThrow();
                    this.parcel.toward(who, nearest.getBlockPos(), nearest.getPos(), 1.5);
                    return;
                }
                who.notWanted(NAME);
                who.grove().withTake(this.goals2);
                if (this.parcel.go2(who)) {
                    who.stop();
                }
                McFriend.LOGGER.info("Боря: роща — собрал у деревьев ({}), саженцев с собой {}{}", new Object[]{this.goals2.size(), Grove.inSack(who), lying.isEmpty() ? "" : ", остальное не достал"});
                if (this.goals2.stream().anyMatch(Grove.Felled::inGrove) && Grove.inSack(who) > 0) {
                    this.planter.began2(world3, who, who.grove());
                    if (!this.planter.empty()) {
                        this.step2 = Step.PLANTED;
                        return;
                    }
                }
                this.far2(world3, who);
            }
        }
    }

    private void far2(ServerWorld world3, BoryaEntity who) {
        if (Grove.inSack(who) > 0) {
            who.grove().hold(world3.getTime());
            this.ended = true;
            return;
        }
        if (this.step2 == Step.PLANTED && !who.stockBlock().byOwnHome(who)) {
            this.step2 = Step.HOME2;
            this.home2.began2(who);
            return;
        }
        this.ended = true;
    }

    @Override
    public boolean done(BoryaEntity who) {
        World world;
        if (this.ended || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return true;
        }
        ServerWorld world3 = (ServerWorld)world;
        if (this.step2 == Step.HOME2) {
            return false;
        }
        return Grove.timeToThrow(world3, who) || Grove.pours(world3, who.getBlockPos());
    }

    @Override
    public void end(BoryaEntity who) {
        who.notWanted(NAME);
        if (this.parcel.go2(who)) {
            who.stop();
        }
        this.planter.stop(who);
        this.planter.reset();
        this.home2.stop(who);
        World world = who.getEntityWorld();
        if (world instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            if (!this.ended && Grove.pours(world3, who.getBlockPos())) {
                who.grove().hold(world3.getTime());
            }
            this.lookIn = world3.getTime();
        }
        this.goals2 = List.of();
        this.step2 = Step.GATHER;
        this.ended = false;
    }

    @Override
    public String doing() {
        return switch (this.step2.ordinal()) {
            case 1 -> "сажает у срубленного";
            case 2 -> "домой";
            default -> this.goals2.isEmpty() ? "" : "к деревьям " + this.goals2.size();
        };
    }

    private static enum Step {
        GATHER,
        PLANTED,
        HOME2;

    }
}

