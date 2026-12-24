/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.HashMap;
import java.util.PriorityQueue;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.donila.friend.task.Faint;
import net.donila.friend.task.Fallen;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Task;
import net.donila.friend.task.WalledIn;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public final class GoesOut
implements Task {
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
        Foe foe;
        if (!who.isOnFire() || who.isTouchingWater() || who.isInLava() || who.isSleeping() || who.inFaint() || who.hasVehicle() || who.age < this.notSearchTo) {
            return false;
        }
        Task task2 = who.tasks().current();
        if (task2 instanceof Fight || who.fightHimNow() || task2 instanceof Foe && !(foe = (Foe)task2).conduct2() || task2 instanceof Faint || task2 instanceof Fallen || task2 instanceof WalledIn || who.enemy().aim(who) != null || who.enemy().nearest2(who, 8.0) != null) {
            return false;
        }
        if (who.age - this.searchIn >= 5) {
            this.searchIn = who.age;
            this.found2 = GoesOut.whereTo(who);
        }
        return this.found2 != null;
    }

    static BlockPos whereTo(BoryaEntity who) {
        World world3 = who.getEntityWorld();
        double growth = who.getHeight();
        boolean rain = world3.isRaining();
        BlockPos startN = who.getBlockPos();
        PriorityQueue<Path> queue = new PriorityQueue<Path>((a, b) -> Double.compare(a.block(), b.block()));
        HashMap<BlockPos, Double> better = new HashMap<BlockPos, Double>();
        queue.add(new Path(startN, 0.0));
        better.put(startN, 0.0);
        while (!queue.isEmpty()) {
            Path p = (Path)queue.poll();
            BlockPos where = p.where();
            if (p.block() > better.getOrDefault(where, (Double)Double.MAX_VALUE)) continue;
            if (p.block() > 0.0 && (Terrain.wet((BlockView)world3, where) || rain && world3.hasRain(where.up()))) {
                return where;
            }
            for (int dx = -1; dx <= 1; ++dx) {
                for (int dz = -1; dz <= 1; ++dz) {
                    BlockPos nearby;
                    boolean diagonal;
                    if (dx == 0 && dz == 0) continue;
                    boolean bl = diagonal = dx != 0 && dz != 0;
                    if (diagonal && (!GoesOut.free(world3, where.add(dx, 0, 0)) || !GoesOut.free(world3, where.add(0, 0, dz)))) continue;
                    double block = p.block() + (diagonal ? DIAGONALLY : 1.0);
                    BlockPos blockPos = nearby = block <= 8.0 ? GoesOut.next(world3, where.add(dx, 0, dz), growth) : null;
                    if (nearby == null || !(block < better.getOrDefault(nearby, (Double)Double.MAX_VALUE))) continue;
                    better.put(nearby, block);
                    queue.add(new Path(nearby, block));
                }
            }
        }
        return null;
    }

    private static boolean free(World world3, BlockPos cell) {
        return Terrain.passable((BlockView)world3, cell) && Terrain.passable((BlockView)world3, cell.up());
    }

    private static BlockPos next(World world3, BlockPos cell, double growth) {
        if (GoesOut.fit(world3, cell, growth)) {
            return cell;
        }
        if (Terrain.passable((BlockView)world3, cell.up(2)) && GoesOut.fit(world3, cell.up(), growth)) {
            return cell.up();
        }
        if (!Terrain.passable((BlockView)world3, cell)) {
            return null;
        }
        for (int down = 1; down <= 3; ++down) {
            BlockPos lower = cell.down(down);
            if (GoesOut.fit(world3, lower, growth)) {
                return lower;
            }
            if (Terrain.passable((BlockView)world3, lower)) continue;
            return null;
        }
        return null;
    }

    private static boolean fit(World world3, BlockPos feet, double growth) {
        return Terrain.wet((BlockView)world3, feet) && Terrain.passable((BlockView)world3, feet.up()) || Terrain.standable((BlockView)world3, feet, growth);
    }

    @Override
    public void begin(BoryaEntity who) {
        this.with = who.age;
        this.ended = false;
        BlockPos blockPos = this.whereTo = this.found2 != null ? this.found2 : GoesOut.whereTo(who);
        if (this.whereTo == null) {
            this.ended = true;
            return;
        }
        this.underRain = !Terrain.wet((BlockView)who.getEntityWorld(), this.whereTo);
        who.swimming(true);
        if (!who.WalkTo(this.whereTo)) {
            this.ended = true;
            this.notSearchTo = who.age + 60;
            return;
        }
        McFriend.LOGGER.info("Боря: горю — бегу {} {}", (this.underRain ? "под дождь" : "в воду"), this.whereTo.toShortString());
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!who.isOnFire()) {
            McFriend.LOGGER.info("Боря: потушился за {} тиков{}", (who.age - this.with), (who.isTouchingWater() ? ", в воде" : ""));
            this.ended = true;
            return;
        }
        if (who.age - this.with > 160) {
            McFriend.LOGGER.info("Боря: горю — к {} не добежал за {} с, бросаю", this.whereTo.toShortString(), 8);
            this.ended = true;
            this.notSearchTo = who.age + 60;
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

