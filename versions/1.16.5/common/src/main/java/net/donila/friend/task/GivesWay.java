/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.Placed;
import net.donila.friend.move.Escape;
import net.donila.friend.move.Route;
import net.donila.friend.move.Construction;
import net.donila.friend.task.Fear;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public final class GivesWay
implements Task {
    static final int RANK = 11;
    public static final int NEAREST = 2;
    static final int DOWN = 2;
    static final int UP = 1;
    static final int STEP_AWAY = 3;
    static final long REMEMBERS = 200L;
    static final int OVERVIEW = 16;
    static final double ALONG_RETURN = 30.0;
    static final int LOOK_TICK = 20;
    static final int BACKS_AWAY_TICK = 80;
    static final long TALLY_REMEMBERS = 1200L;
    static final int TIME_N_OFF_FROM = 3;
    static final int TIME_N_TO = 5;
    static final int ALONG_FAR = 8;
    static final int GO_TICK = 200;
    private Step step2 = Step.LOOK;
    private boolean ended;
    private int tick2;
    private Vec3d point;
    private BlockPos newName;
    private boolean aimed;
    private BlockPos cell;
    private long lookIn;
    private int timeN;
    private long timeNIn;
    private int needTimeN;
    private int trip = -1;

    @Override
    public String name() {
        return "уступает";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public String doing() {
        return this.step2.word;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        ServerWorld world3;
        block10: {
            block9: {
                if (who.tasks().current() == this) {
                    return !this.ended;
                }
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block9;
                world3 = (ServerWorld)world;
                if (!who.isSleeping() && !who.inFaint() && !who.ordered() && who.tasks().withoutDoes()) break block10;
            }
            return false;
        }
        long now2 = world3.getTime();
        if (this.lookIn == 0L) {
            this.lookIn = now2;
            return false;
        }
        long withOfWhat = Math.max(this.lookIn, now2 - 200L);
        this.lookIn = now2;
        if (who.aimedIn() != null && who.aimedWhen() >= withOfWhat) {
            this.cell = this.newName = who.aimedIn();
            this.aimed = true;
            return true;
        }
        if (who.cramped()) {
            return false;
        }
        if (who.brokeWhere() != null && who.brokeWhen() >= withOfWhat && GivesWay.onPrepHisHeight(who, who.brokeWhere())) {
            this.cell = this.newName = who.brokeWhere();
            this.aimed = false;
            return true;
        }
        ArrayList<BlockPos> newOnes = new ArrayList<BlockPos>(Placed.of(world3).fresh(who.getBlockPos(), 2, withOfWhat));
        newOnes.removeIf(block -> !GivesWay.onPrepHisHeight(who, block));
        if (newOnes.isEmpty()) {
            return false;
        }
        this.newName = (BlockPos)newOnes.get(newOnes.size() - 1);
        this.cell = null;
        this.aimed = false;
        return true;
    }

    static boolean onPrepHisHeight(BoryaEntity who, BlockPos block) {
        int higher = block.getY() - who.getBlockPos().getY();
        return higher >= -2 && higher <= 1;
    }

    @Override
    public void begin(BoryaEntity who) {
        long now2 = who.getEntityWorld().getTime();
        this.ended = false;
        this.step2 = Step.LOOK;
        this.tick2 = 0;
        this.trip = -1;
        who.stop();
        who.sneaks(true);
        PlayerEntity you = this.aimed ? who.getEntityWorld().getClosestPlayer((Entity)who, 8.0) : null;
        this.point = you != null ? new Vec3d(you.getX(), you.getEyeY(), you.getZ()) : Vec3d.ofCenter((Vec3i)this.newName);
        who.eyes().look2(this.point, false);
        if (this.needTimeN == 0 || now2 - this.timeNIn > 1200L) {
            this.timeN = 0;
            this.needTimeN = 3 + who.getEntityWorld().random.nextInt(3);
        }
        ++this.timeN;
        this.timeNIn = now2;
        McFriend.LOGGER.info("Боря: мешаю строить — {} {}, пятюсь, {}-й раз из {}", new Object[]{this.aimed ? "ты целишься в мою клетку" : (this.cell != null ? "ты сломал блок" : "твой блок"), this.newName.toShortString(), this.timeN, this.needTimeN});
    }

    @Override
    public void tick(BoryaEntity who) {
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            this.ended = true;
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        ++this.tick2;
        switch (this.step2.ordinal()) {
            case 0: {
                who.eyes().look2(this.point, false);
                if (!(Gaze.asideTo((MobEntity)who, this.point) <= 30.0) && this.tick2 < 20) break;
                this.step2 = Step.BACKS_AWAY;
                this.tick2 = 0;
                break;
            }
            case 1: {
                Construction building = this.building(world3, who);
                if (building.body(who.getBlockPos()) >= 3) {
                    this.stepAway(who, world3, building);
                    break;
                }
                if (this.tick2 <= 80 && Fear.stepBack(who, this.point) || this.iWillGo(who, world3, building, 3, Step.GO_AROUND)) break;
                this.ended = true;
                break;
            }
            case 2: {
                if (who.trip() == this.trip && this.tick2 <= 200) break;
                this.stepAway(who, world3, this.building(world3, who));
                break;
            }
            case 3: {
                if (who.trip() == this.trip && this.tick2 <= 200) break;
                this.ended = true;
            }
        }
    }

    private void stepAway(BoryaEntity who, ServerWorld world3, Construction building) {
        if (this.timeN >= this.needTimeN && !who.switched("ходить за мной") && !who.cramped() && this.iWillGo(who, world3, building, 8, Step.ALONG_FAR)) {
            McFriend.LOGGER.info("Боря: мешаю строить — пятился {} раз, ухожу подальше", this.timeN);
            this.timeN = 0;
            this.needTimeN = 0;
            return;
        }
        this.ended = true;
    }

    private boolean iWillGo(BoryaEntity who, ServerWorld world3, Construction building, int howFar, Step which2) {
        Route whereTo = Escape.find((BlockView)world3, who.getBlockPos(), who.body(), building, howFar);
        if (whereTo.moves().isEmpty()) {
            return false;
        }
        BlockPos end = whereTo.moves().get(whereTo.moves().size() - 1).to();
        if (building.body(end) < howFar || !who.WalkTo(end)) {
            return false;
        }
        who.sneaks(false);
        who.eyes().release2();
        this.step2 = which2;
        this.tick2 = 0;
        this.trip = who.trip();
        return true;
    }

    private Construction building(ServerWorld world3, BoryaEntity who) {
        ArrayList<BlockPos> block2 = new ArrayList<BlockPos>(Placed.of(world3).fresh(who.getBlockPos(), 16, world3.getTime() - 200L));
        block2.removeIf(block -> !GivesWay.onPrepHisHeight(who, block));
        if (this.cell != null) {
            block2.add(this.cell);
        }
        return new Construction(block2);
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        who.sneaks(false);
        who.eyes().release2();
        this.ended = false;
        this.trip = -1;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended;
    }

    private static enum Step {
        LOOK("глядит, что там"),
        BACKS_AWAY("пятится"),
        GO_AROUND("обходит"),
        ALONG_FAR("уходит подальше");

        final String word;

        private Step(String word) {
            this.word = word;
        }
    }
}

