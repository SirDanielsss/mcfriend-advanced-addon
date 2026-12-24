package net.donila.friend.task;

import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public final class GoesOut implements Task {
    static final int RANK = 57;
    static final int STEP = 8;
    static final int DOWN = 3;
    static final double ANGRY_NEAREST = 8.0;
    private static final double DIAGONALLY = Math.sqrt(2.0);
    static final int SEARCH_EVERY = 5;
    static final int RUN = 160;
    static final int NOT_SEARCH = 60;
    private BlockPos whereTo;
    private boolean underRain;
    private int with;
    private int searchIn = -1073741824;
    private BlockPos found2;
    private int notSearchTo;
    private boolean ended;

    @Override
    public String name() {
        return "тушится";
    }

    @Override
    public int rank() {
        return 57;
    }

    @Override
    public String doing() {
        return this.underRain ? "горит, бежит под дождь" : "горит, бежит в воду";
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.isOnFire()
            && !who.isInWater()
            && !who.isInLava()
            && !who.isSleeping()
            && !who.inFaint()
            && !who.isPassenger()
            && who.tickCount >= this.notSearchTo) {
            Task task2 = who.tasks().current();
            if (!(task2 instanceof Fight)
                && !who.fightHimNow()
                && !(task2 instanceof Foe foe && !foe.conduct2())
                && !(task2 instanceof Faint)
                && !(task2 instanceof Fallen)
                && !(task2 instanceof WalledIn)
                && who.enemy().aim(who) == null
                && who.enemy().nearest2(who, 8.0) == null) {
                if (who.tickCount - this.searchIn >= 5) {
                    this.searchIn = who.tickCount;
                    this.found2 = whereTo(who);
                }

                return this.found2 != null;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    static BlockPos whereTo(BoryaEntity who) {
        Level world3 = who.level();
        double growth = who.getBbHeight();
        boolean rain = world3.isRaining();
        BlockPos startN = who.blockPosition();
        PriorityQueue<GoesOut.Path> queue = new PriorityQueue<>((a, b) -> Double.compare(a.block(), b.block()));
        Map<BlockPos, Double> better = new HashMap<>();
        queue.add(new GoesOut.Path(startN, 0.0));
        better.put(startN, 0.0);

        while (!queue.isEmpty()) {
            GoesOut.Path p = queue.poll();
            BlockPos where = p.where();
            if (!(p.block() > better.getOrDefault(where, Double.MAX_VALUE))) {
                if (p.block() > 0.0 && (Terrain.wet(world3, where) || rain && world3.isRainingAt(where.above()))) {
                    return where;
                }

                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx != 0 || dz != 0) {
                            boolean DIAGONALLY = dx != 0 && dz != 0;
                            if (!DIAGONALLY || free(world3, where.offset(dx, 0, 0)) && free(world3, where.offset(0, 0, dz))) {
                                double block = p.block() + (DIAGONALLY ? GoesOut.DIAGONALLY : 1.0);
                                BlockPos nearby = block <= 8.0 ? next(world3, where.offset(dx, 0, dz), growth) : null;
                                if (nearby != null && block < better.getOrDefault(nearby, Double.MAX_VALUE)) {
                                    better.put(nearby, block);
                                    queue.add(new GoesOut.Path(nearby, block));
                                }
                            }
                        }
                    }
                }
            }
        }

        return null;
    }

    private static boolean free(Level world3, BlockPos cell) {
        return Terrain.passable(world3, cell) && Terrain.passable(world3, cell.above());
    }

    private static BlockPos next(Level world3, BlockPos cell, double growth) {
        if (fit(world3, cell, growth)) {
            return cell;
        }

        if (Terrain.passable(world3, cell.above(2)) && fit(world3, cell.above(), growth)) {
            return cell.above();
        }

        if (!Terrain.passable(world3, cell)) {
            return null;
        }

        for (int down = 1; down <= 3; down++) {
            BlockPos lower = cell.below(down);
            if (fit(world3, lower, growth)) {
                return lower;
            }

            if (!Terrain.passable(world3, lower)) {
                return null;
            }
        }

        return null;
    }

    private static boolean fit(Level world3, BlockPos feet, double growth) {
        return Terrain.wet(world3, feet) && Terrain.passable(world3, feet.above()) || Terrain.standable(world3, feet, growth);
    }

    @Override
    public void begin(BoryaEntity who) {
        this.with = who.tickCount;
        this.ended = false;
        this.whereTo = this.found2 != null ? this.found2 : whereTo(who);
        if (this.whereTo == null) {
            this.ended = true;
        } else {
            this.underRain = !Terrain.wet(who.level(), this.whereTo);
            who.swimming(true);
            if (!who.sendTo(this.whereTo)) {
                this.ended = true;
                this.notSearchTo = who.tickCount + 60;
            } else {
                McFriend.LOGGER.info("Боря: горю — бегу {} {}", this.underRain ? "под дождь" : "в воду", this.whereTo.toShortString());
            }
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!who.isOnFire()) {
            McFriend.LOGGER.info("Боря: потушился за {} тиков{}", who.tickCount - this.with, who.isInWater() ? ", в воде" : "");
            this.ended = true;
        } else {
            if (who.tickCount - this.with > 160) {
                McFriend.LOGGER.info("Боря: горю — к {} не добежал за {} с, бросаю", this.whereTo.toShortString(), 8);
                this.ended = true;
                this.notSearchTo = who.tickCount + 60;
            }
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended || !who.isOnFire();
    }

    @Override
    public void end(BoryaEntity who) {
        who.swimming(false);
        who.stop();
        this.whereTo = null;
        this.found2 = null;
    }

    private record Path(BlockPos where, double block) {
    }
}
