package net.donila.friend.task;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.Placed;
import net.donila.friend.move.Escape;
import net.donila.friend.move.Route;
import net.donila.friend.move.Construction;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class GivesWay implements Task {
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
    private GivesWay.Step step2 = GivesWay.Step.LOOK;
    private boolean ended;
    private int tick2;
    private Vec3 point;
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
        if (who.tasks().current() == this) {
            return !this.ended;
        }

        if (who.level() instanceof ServerLevel world3 && !who.isSleeping() && !who.inFaint() && !who.ordered() && who.tasks().withoutDoes()) {
            long now2 = world3.getGameTime();
            if (this.lookIn == 0L) {
                this.lookIn = now2;
                return false;
            }

            long withOfWhat = Math.max(this.lookIn, now2 - 200L);
            this.lookIn = now2;
            if (who.aimedIn() != null && who.aimedWhen() >= withOfWhat) {
                this.newName = who.aimedIn();
                this.cell = this.newName;
                this.aimed = true;
                return true;
            }

            if (who.cramped()) {
                return false;
            }

            if (who.brokeWhere() != null && who.brokeWhen() >= withOfWhat && onPrepHisHeight(who, who.brokeWhere())) {
                this.newName = who.brokeWhere();
                this.cell = this.newName;
                this.aimed = false;
                return true;
            }

            List<BlockPos> newOnes = new ArrayList<>(Placed.of(world3).fresh(who.blockPosition(), 2, withOfWhat));
            newOnes.removeIf(block -> !onPrepHisHeight(who, block));
            if (newOnes.isEmpty()) {
                return false;
            }

            this.newName = newOnes.get(newOnes.size() - 1);
            this.cell = null;
            this.aimed = false;
            return true;
        } else {
            return false;
        }
    }

    static boolean onPrepHisHeight(BoryaEntity who, BlockPos block) {
        int higher = block.getY() - who.getBlockY();
        return higher >= -2 && higher <= 1;
    }

    @Override
    public void begin(BoryaEntity who) {
        long now2 = who.level().getGameTime();
        this.ended = false;
        this.step2 = GivesWay.Step.LOOK;
        this.tick2 = 0;
        this.trip = -1;
        who.stop();
        who.sneaks(true);
        Player you = this.aimed ? who.level().getNearestPlayer(who, 8.0) : null;
        this.point = you != null ? you.getEyePosition() : Vec3.atCenterOf(this.newName);
        who.eyes().look2(this.point, false);
        if (this.needTimeN == 0 || now2 - this.timeNIn > 1200L) {
            this.timeN = 0;
            this.needTimeN = 3 + who.getRandom().nextInt(3);
        }

        this.timeN++;
        this.timeNIn = now2;
        McFriend.LOGGER
            .info(
                "Боря: мешаю строить — {} {}, пятюсь, {}-й раз из {}",
                new Object[]{
                    this.aimed ? "ты целишься в мою клетку" : (this.cell != null ? "ты сломал блок" : "твой блок"),
                    this.newName.toShortString(),
                    this.timeN,
                    this.needTimeN
                }
            );
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!(who.level() instanceof ServerLevel world3)) {
            this.ended = true;
        } else {
            this.tick2++;
            switch (this.step2) {
                case LOOK:
                    who.eyes().look2(this.point, false);
                    if (Gaze.asideTo(who, this.point) <= 30.0 || this.tick2 >= 20) {
                        this.step2 = GivesWay.Step.BACKS_AWAY;
                        this.tick2 = 0;
                    }
                    break;
                case BACKS_AWAY:
                    Construction building = this.building(world3, who);
                    if (building.body(who.blockPosition()) >= 3) {
                        this.stepAway(who, world3, building);
                    } else if ((this.tick2 > 80 || !Fear.stepBack(who, this.point)) && !this.iWillGo(who, world3, building, 3, GivesWay.Step.GO_AROUND)) {
                        this.ended = true;
                    }
                    break;
                case GO_AROUND:
                    if (who.trip() != this.trip || this.tick2 > 200) {
                        this.stepAway(who, world3, this.building(world3, who));
                    }
                    break;
                case ALONG_FAR:
                    if (who.trip() != this.trip || this.tick2 > 200) {
                        this.ended = true;
                    }
            }
        }
    }

    private void stepAway(BoryaEntity who, ServerLevel world3, Construction building) {
        if (this.timeN >= this.needTimeN && !who.switched("ходить за мной") && !who.cramped() && this.iWillGo(who, world3, building, 8, GivesWay.Step.ALONG_FAR)) {
            McFriend.LOGGER.info("Боря: мешаю строить — пятился {} раз, ухожу подальше", this.timeN);
            this.timeN = 0;
            this.needTimeN = 0;
        } else {
            this.ended = true;
        }
    }

    private boolean iWillGo(BoryaEntity who, ServerLevel world3, Construction building, int howFar, GivesWay.Step which2) {
        Route whereTo = Escape.find(world3, who.blockPosition(), who.body(), building, howFar);
        if (whereTo.moves().isEmpty()) {
            return false;
        } else {
            BlockPos end = whereTo.moves().get(whereTo.moves().size() - 1).to();
            if (building.body(end) >= howFar && who.sendTo(end)) {
                who.sneaks(false);
                who.eyes().release2();
                this.step2 = which2;
                this.tick2 = 0;
                this.trip = who.trip();
                return true;
            } else {
                return false;
            }
        }
    }

    private Construction building(ServerLevel world3, BoryaEntity who) {
        List<BlockPos> block2 = new ArrayList<>(Placed.of(world3).fresh(who.blockPosition(), 16, world3.getGameTime() - 200L));
        block2.removeIf(block -> !onPrepHisHeight(who, block));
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

    private enum Step {
        LOOK("глядит, что там"),
        BACKS_AWAY("пятится"),
        GO_AROUND("обходит"),
        ALONG_FAR("уходит подальше");

        final String word;

        Step(String word) {
            this.word = word;
        }
    }
}
