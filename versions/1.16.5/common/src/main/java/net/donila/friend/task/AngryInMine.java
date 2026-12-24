/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.Placed;
import net.donila.friend.move.Moves;
import net.donila.friend.task.Burrow;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Passage;
import net.donila.friend.task.OwnMine;
import net.donila.friend.task.HostileMove;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

public final class AngryInMine {
    static final int FAR = 20;
    static final int CELL2 = 15000;
    static final int STEP = 40;
    static final int STEP_LAGGED = 80;
    static final int BELIEVES_WALL = 200;
    static final int FAR_LAGGED = 40;
    static final int CELL_LAGGED = 20000;
    static final int WALL_NOT_MORE = 4;
    static final int WALL_OFF_FROM = 2;
    static final int WALL_TO = 8;
    static final int EARLY_ANGRY = 3;
    static final double MOVE_OFF_FROM = 40.0;
    static final int RECOUNT = 10;
    static final long IN_BOX = 600L;
    static final int RETREAT2 = 8;
    static final int OFF_FROM_ARROW = 3;
    static final int OFF_FROM_ARROW_STEP = 8;
    static final double ORE_NOT_NEAREST = 10.0;
    static final double CAVE_NOT_NEAREST = 12.0;
    static final int DROVE_AWAY_HOME = 3;
    static final long DROVE_AWAY_TIME_N_IN = 600L;
    private static final Map<UUID, long[]> TOOK_OUT = new HashMap<UUID, long[]>();
    private static final Map<UUID, Integer> BEHIND_WALL_TO = new HashMap<UUID, Integer>();
    private static final List<HostileMove> MOVE = new ArrayList<HostileMove>();
    static final int MANY = 2;
    static final double MANY_NEAREST = 16.0;
    static final int ON_FOOT_STEP = 40;
    static final int ON_FOOT_DOWN = 8;
    static final int ON_FOOT_CELL = 6000;
    static final int ON_FOOT_FAR = 24;
    static final int ON_FOOT_TIME_N_IN = 20;
    public static volatile boolean ALONG_AIR;
    private static final Map<UUID, long[]> ON_FOOT;
    static final int NOT_RETREAT = 200;
    static final int NOT_STEPPED_TO_TIME_N = 3;
    private static final Map<UUID, long[]> RETREAT;

    private AngryInMine() {
    }

    public static boolean own(BoryaEntity who) {
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return false;
        }
        ServerWorld world3 = (ServerWorld)world;
        OwnMine sh = who.ownMine();
        OwnMine.Expedition p = sh.trip();
        if (p == null || p.step2 != OwnMine.Step.DOWN && p.step2 != OwnMine.Step.UP || !sh.exists() || Foe.player(who, 32.0) != null) {
            return false;
        }
        BlockPos ya = who.getBlockPos();
        return Where.underGround(world3, ya) || ya.getY() <= sh.entrance().getY() - 3 && (AngryInMine.inOwnMove(sh, who) || world3.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, ya.getX(), ya.getZ()) > ya.getY() + 2);
    }

    public static MobEntity angryBy(BoryaEntity who, BlockPos where, double r) {
        if (!AngryInMine.own(who)) {
            return null;
        }
        for (MobEntity m : who.enemy().angry2()) {
            if (!m.isAlive() || !who.enemy().know(m) || Fight.willTake(who, m) || !m.getBlockPos().isWithinDistance((Vec3i)where, r)) continue;
            return m;
        }
        return null;
    }

    static boolean inOwnMove(OwnMine sh, BoryaEntity who) {
        return sh.place3(who.getBlockPos()) || sh.whereI(who) >= 0 || sh.storeyWhere(who) >= 0;
    }

    private static boolean opens(ServerWorld world3, BlockPos toward) {
        return world3.canSetBlock(toward) && world3.getBlockState(toward).getCollisionShape((BlockView)world3, toward).isEmpty();
    }

    private static boolean willFitThrough(ServerWorld world3, BlockPos.Mutable toward) {
        if (!AngryInMine.opens(world3, (BlockPos)toward)) {
            return false;
        }
        int y = toward.getY();
        boolean above = AngryInMine.opens(world3, new BlockPos(toward.getX(), y + 1, toward.getZ()));
        boolean under = above || AngryInMine.opens(world3, new BlockPos(toward.getX(), y - 1, toward.getZ()));
        toward.setY(y);
        return under;
    }

    private static Search search(ServerWorld world3, BoryaEntity who, Box goals2, Set<Long> closes2, int far2, int notMore, int step2NOTMore) {
        BlockPos offFrom = who.getBlockPos();
        HashSet<Long> goals = new HashSet<Long>();
        Box box = goals2.contract(0.1);
        for (int x = MathHelper.floor((double)box.minX); x <= MathHelper.floor((double)box.maxX); ++x) {
            for (int y = MathHelper.floor((double)box.minY); y <= MathHelper.floor((double)box.maxY); ++y) {
                for (int z = MathHelper.floor((double)box.minZ); z <= MathHelper.floor((double)box.maxZ); ++z) {
                    goals.add(BlockPos.asLong((int)x, (int)y, (int)z));
                }
            }
        }
        int CX = MathHelper.floor((double)((goals2.minX + goals2.maxX) / 2.0));
        int CY = MathHelper.floor((double)goals2.minY);
        int tsZ = MathHelper.floor((double)((goals2.minZ + goals2.maxZ) / 2.0));
        PriorityQueue<Node> queue = new PriorityQueue<Node>();
        HashMap<Long, Long> fromWhere = new HashMap<Long, Long>();
        HashMap<Long, Integer> step = new HashMap<Long, Integer>();
        int number = 0;
        for (BlockPos startN : new BlockPos[]{offFrom, offFrom.up()}) {
            long toward = startN.asLong();
            if (closes2.contains(toward)) continue;
            step.put(toward, 0);
            queue.add(new Node(Math.abs(startN.getX() - CX) + Math.abs(startN.getY() - CY) + Math.abs(startN.getZ() - tsZ), 0, toward, number++));
        }
        BlockPos.Mutable thereTo = new BlockPos.Mutable();
        int cell2 = 0;
        while (!queue.isEmpty()) {
            Node by = (Node)queue.poll();
            if (step.getOrDefault(by.where, Integer.MAX_VALUE) < by.step2) continue;
            if (goals.contains(by.where)) {
                ArrayList<BlockPos> path = new ArrayList<BlockPos>();
                Long toward = by.where;
                while (toward != null) {
                    path.add(BlockPos.fromLong((long)toward));
                    toward = (Long)fromWhere.get(toward);
                }
                Collections.reverse(path);
                return new Search(Result.YES, path);
            }
            if (cell2++ > notMore) {
                return new Search(Result.NOT_KNOW, null);
            }
            int x = BlockPos.unpackLongX((long)by.where);
            int y = BlockPos.unpackLongY((long)by.where);
            int z = BlockPos.unpackLongZ((long)by.where);
            for (Direction d : Direction.values()) {
                int nx = x + d.getOffsetX();
                int ny = y + d.getOffsetY();
                int nz = z + d.getOffsetZ();
                if (Math.abs(nx - offFrom.getX()) > far2 || Math.abs(ny - offFrom.getY()) > far2 || Math.abs(nz - offFrom.getZ()) > far2) continue;
                long toward = BlockPos.asLong((int)nx, (int)ny, (int)nz);
                if (by.step2 + 1 > step2NOTMore || closes2.contains(toward) || step.getOrDefault(toward, Integer.MAX_VALUE) <= by.step2 + 1) continue;
                thereTo.set(nx, ny, nz);
                if (!goals.contains(toward) && !AngryInMine.willFitThrough(world3, thereTo)) continue;
                step.put(toward, by.step2 + 1);
                fromWhere.put(toward, by.where);
                queue.add(new Node(by.step2 + 1 + Math.abs(nx - CX) + Math.abs(ny - CY) + Math.abs(nz - tsZ), by.step2 + 1, toward, number++));
            }
        }
        return new Search(Result.NO, null);
    }

    public static boolean behindWall(BoryaEntity who, MobEntity m) {
        long[] was;
        if (m == null || !m.isAlive() || !AngryInMine.own(who)) {
            return false;
        }
        Integer believes = BEHIND_WALL_TO.get(m.getUuid());
        if (believes != null) {
            if (who.age < believes && believes - who.age <= 200) {
                return true;
            }
            BEHIND_WALL_TO.remove(m.getUuid());
        }
        if ((was = TOOK_OUT.get(m.getUuid())) != null && (long)who.age >= was[0] && (long)who.age - was[0] < 10L) {
            return was[1] == 0L;
        }
        if (TOOK_OUT.size() > 64) {
            TOOK_OUT.clear();
        }
        Result result = AngryInMine.search((ServerWorld)((ServerWorld)who.getEntityWorld()), (BoryaEntity)who, (Box)m.getBoundingBox(), Set.of(), (int)20, (int)15000, (int)40).result;
        TOOK_OUT.put(m.getUuid(), new long[]{who.age, result == Result.NO ? 0L : 1L});
        return result == Result.NO;
    }

    private static int block(BoryaEntity who) {
        int all2 = Moves.canLayWith(who.getMainHandStack()) ? who.getMainHandStack().getCount() : 0;
        for (int i = 0; i < who.bag().size(); ++i) {
            ItemStack with = who.bag().getStack(i);
            if (!Moves.canLayWith(with)) continue;
            all2 += with.getCount();
        }
        return all2;
    }

    private static List<BlockPos> section(ServerWorld world3, BlockPos cell, Direction.Axis axis) {
        ArrayList<BlockPos> wall = new ArrayList<BlockPos>();
        HashSet<Long> was = new HashSet<Long>();
        wall.add(cell.toImmutable());
        was.add(cell.asLong());
        for (int i = 0; i < wall.size(); ++i) {
            for (Direction d : Direction.values()) {
                BlockPos nearby;
                if (d.getAxis() == axis || !was.add((nearby = ((BlockPos)wall.get(i)).offset(d)).asLong()) || !AngryInMine.opens(world3, nearby)) continue;
                wall.add(nearby);
                if (wall.size() <= 4) continue;
                return null;
            }
        }
        return wall;
    }

    private static List<BlockPos> wall(ServerWorld world3, BoryaEntity who, Box goals2, int far2, int notMore, int step2) {
        BlockPos with;
        Search path = AngryInMine.search(world3, who, goals2, Set.of(), far2, notMore, step2);
        if (path.result == Result.NO) {
            return List.of();
        }
        if (path.result != Result.YES) {
            return null;
        }
        int exists = AngryInMine.block(who);
        BlockPos ya = who.getBlockPos();
        List<BlockPos> best = null;
        for (int i = 2; i <= Math.min(path.path.size() - 2, 8); ++i) {
            BlockPos toward = path.path.get(i);
            BlockPos item = path.path.get(i - 1);
            Direction.Axis axis = toward.getX() != item.getX() ? Direction.Axis.X : (toward.getY() != item.getY() ? Direction.Axis.Y : Direction.Axis.Z);
            List<BlockPos> wall = AngryInMine.section(world3, toward, axis);
            if (wall == null || wall.size() > exists || best != null && wall.size() >= best.size()) continue;
            HashSet<Long> closes2 = new HashSet<Long>();
            boolean occupied = false;
            for (BlockPos with2 : wall) {
                closes2.add(with2.asLong());
                occupied |= with2.equals(ya) || with2.equals(ya.up()) || !world3.getNonSpectatingEntities(LivingEntity.class, new Box(with2)).isEmpty();
            }
            if (occupied || AngryInMine.search((ServerWorld)world3, (BoryaEntity)who, (Box)goals2, closes2, (int)far2, (int)notMore, (int)step2).result != Result.NO) continue;
            best = wall;
            if (wall.size() <= 2) break;
        }
        if (best == null) {
            return null;
        }
        best.sort((a, b) -> Integer.compare(a.getY(), b.getY()));
        Placed your = Placed.of(world3);
        ArrayList<BlockPos> setDown = new ArrayList<BlockPos>();
        Iterator iterator = best.iterator();
        while (iterator.hasNext() && Burrow.setDown2(who, world3, with = (BlockPos)iterator.next())) {
            your.noteDown(with);
            who.ownMine().wall(with);
            setDown.add(with);
        }
        TOOK_OUT.clear();
        return setDown.size() == best.size() ? setDown : null;
    }

    public static boolean moveExists() {
        return !MOVE.isEmpty();
    }

    static Passage passage(BoryaEntity who, ServerWorld world3) {
        BlockPos ya = who.getBlockPos();
        ArrayList<Vec3d> angry2 = new ArrayList<Vec3d>();
        for (MobEntity m : who.enemy().angry2()) {
            if (!m.isAlive() || !who.enemy().know(m) || Fight.willTake(who, m) || !m.getBlockPos().isWithinDistance((Vec3i)ya, 40.0)) continue;
            angry2.add(m.getPos());
        }
        return new Passage(world3, who, who.ownMine(), ya, MOVE, angry2);
    }

    public static void moveAngry(BoryaEntity who, ServerWorld world3, int stone2) {
        OwnMine sh = who.ownMine();
        BlockPos ya = who.getBlockPos();
        ArrayList<BlockPos> place2 = new ArrayList<BlockPos>();
        for (MobEntity m : who.enemy().angry2()) {
            if (!m.isAlive() || !who.enemy().know(m) || Fight.willTake(who, m) || !m.getBlockPos().isWithinDistance((Vec3i)ya, 40.0)) continue;
            place2.add(m.getBlockPos());
        }
        for (BlockPos o : sh.danger()) {
            if (!o.isWithinDistance((Vec3i)ya, 40.0)) continue;
            place2.add(o);
        }
        HashSet<BlockPos> wall2 = new HashSet<BlockPos>();
        ArrayList<HostileMove> move22 = new ArrayList<HostileMove>();
        int cell2 = 0;
        int common = 0;
        block2: for (BlockPos place3 : place2) {
            for (HostileMove wasThere : move22) {
                if (!wasThere.exists(place3) && !wasThere.exists(place3.up())) continue;
                continue block2;
            }
            HostileMove move2 = HostileMove.offFrom(world3, place3, ya);
            if (move2.empty()) continue;
            move22.add(move2);
            if (move2.common()) {
                ++common;
                continue;
            }
            cell2 += move2.cell2();
            move2.wall2(world3, stone2, wall2);
        }
        boolean changed = wall2.size() != sh.notDig().size();
        sh.ban(wall2);
        MOVE.clear();
        for (HostileMove move2 : move22) {
            if (move2.common()) continue;
            MOVE.add(move2);
        }
        if (changed) {
            McFriend.LOGGER.info("Боря: своя шахта — ход злых: мест {}, ходов {} (в одном ходе со мной {}), клеток {}; камень у хода не ломаю: {} бл, держу {} бл; я в {}", new Object[]{place2.size(), move22.size(), common, cell2, wall2.size(), stone2, ya.toShortString()});
        }
    }

    private static String name(MobEntity m) {
        return m.getType().getName().getString();
    }

    private static String far(BoryaEntity who, MobEntity m) {
        return String.format(Locale.ROOT, "%.1f", Float.valueOf(m.distanceTo((Entity)who)));
    }

    public static boolean filledIn(BoryaEntity who, ServerWorld world3, MobEntity m) {
        if (m == null || !m.isAlive() || !AngryInMine.own(who)) {
            return false;
        }
        OwnMine sh = who.ownMine();
        Enemies enemy = who.enemy();
        if (enemy.aim(who) == null && enemy.arrow2(who) == null && (m.squaredDistanceTo((Entity)who) > 256.0 || AngryInMine.behindWall(who, m))) {
            AngryInMine.lagged(who, world3, m);
            return true;
        }
        List<BlockPos> wall = AngryInMine.wall(world3, who, m.getBoundingBox(), 20, 15000, 40);
        if (wall == null) {
            return false;
        }
        if (wall.isEmpty()) {
            McFriend.LOGGER.info("Боря: своя шахта — {} в {} бл до меня не достанет (прохода нет): не бегу; я в {}", new Object[]{AngryInMine.name(m), AngryInMine.far(who, m), who.getBlockPos().toShortString()});
            return true;
        }
        BlockPos where = m.getBlockPos();
        sh.dangerous(where);
        sh.droveAway(where, wall, world3.getTime());
        BEHIND_WALL_TO.put(m.getUuid(), who.age + 200);
        McFriend.LOGGER.info("Боря: своя шахта — {} в {} бл, отбиться не могу: закладываю ход, блоков {}, в {}; злой в {}, я в {}", new Object[]{AngryInMine.name(m), AngryInMine.far(who, m), wall.size(), wall.get(0).toShortString(), where.toShortString(), who.getBlockPos().toShortString()});
        who.eyes().antic(5, 1.0f);
        return true;
    }

    public static BlockPos whereToRun(BoryaEntity who, ServerWorld world3, MobEntity m) {
        return AngryInMine.whereToRun(who, world3, m, false);
    }

    public static BlockPos whereToRun(BoryaEntity who, ServerWorld world3, MobEntity m, boolean nearby) {
        if (m == null || !AngryInMine.own(who)) {
            return null;
        }
        long[] was = RETREAT.get(who.getUuid());
        if (was != null && (long)who.age < was[5] && was[5] - (long)who.age <= 200L) {
            return null;
        }
        OwnMine sh = who.ownMine();
        BlockPos ya = who.getBlockPos();
        boolean shoots = Enemies.arrow2(m) && m.isAlive() && m.canSee((Entity)who);
        boolean underArrows = nearby || shoots;
        int last2 = sh.step().size() - 1;
        int storey;
        ArrayList<BlockPos> place2 = new ArrayList<BlockPos>();
        if (!AngryInMine.inOwnMove(sh, who)) {
            BlockPos window = sh.window();
            if (window != null) {
                storey = sh.storeyCell(window);
                int w = sh.step().indexOf(window);
                if (storey >= 0 && sh.storey(storey).began()) {
                    place2.add(sh.storey(storey).platform());
                }
                if (w >= 0) {
                    if (underArrows) {
                        place2.add(sh.step().get(Math.max(0, w - 3)));
                        place2.add(sh.step().get(Math.min(last2, w + 3)));
                    }
                    place2.add(sh.step().get(Math.max(0, w - 8)));
                    place2.add(sh.step().get(Math.min(last2, w + 8)));
                }
                place2.add(window);
            }
            place2.add(sh.step().get(sh.nearest2(who)));
        } else {
            int k = sh.whereI(who);
            int n = storey = k < 0 ? sh.storeyWhere(who) : -1;
            if (k < 0) {
                int n2 = k = storey >= 0 && sh.storey(storey).began() ? sh.step().indexOf(sh.storey(storey).platform()) : sh.nearest2(who);
            }
            if (k < 0) {
                return null;
            }
            if (underArrows) {
                place2.add(sh.step().get(Math.max(0, k - 3)));
            }
            place2.add(sh.step().get(Math.max(0, k - 8)));
            place2.add(sh.step().get(Math.min(last2, k + 8)));
            if (storey >= 0 && sh.storey(storey).began()) {
                place2.add(sh.storey(storey).platform());
            }
        }
        HostileMove move2 = HostileMove.offFrom(world3, m.getBlockPos(), ya);
        BlockPos goals2 = null;
        int far2 = -1;
        block0: for (BlockPos place3 : place2) {
            if (place3.isWithinDistance((Vec3i)ya, 2.5)) continue;
            Search path = AngryInMine.search(world3, who, new Box(place3).contract(0.2), Set.of(), 20, 15000, 40);
            if (path.result != Result.YES || underArrows && path.path.size() > 8) continue;
            for (int i = 0; i < path.path.size(); ++i) {
                int angry = move2.step2(path.path.get(i));
                if (angry >= 0 && angry < i + 3) continue block0;
            }
            int angry = move2.step2(place3);
            int far = angry < 0 ? Integer.MAX_VALUE : angry;
            if (far <= far2) continue;
            goals2 = place3;
            far2 = far;
        }
        if (goals2 == null) {
            if (shoots) {
                McFriend.LOGGER.info("Боря: своя шахта — {} в {} бл видит меня и стреляет: своего хода рядом нет, не бегу, закрываюсь тут; я в {}", new Object[]{AngryInMine.name(m), AngryInMine.far(who, m), ya.toShortString()});
            }
            return null;
        }
        McFriend.LOGGER.info(shoots ? "Боря: своя шахта — {} в {} бл видит меня и стреляет: свой ход рядом — туда, к {}, и заложу за собой; я в {}" : (nearby ? "Боря: своя шахта — злых рядом несколько, ближний {} в {} бл: в пещеру не выхожу, отхожу в свой ход, к {}, и заложу за собой; я в {}" : "Боря: своя шахта — {} в {} бл, тут не заложить: отступаю в свой ход, к {}; я в {}"), new Object[]{AngryInMine.name(m), AngryInMine.far(who, m), goals2.toShortString(), ya.toShortString()});
        RETREAT.put(who.getUuid(), new long[]{who.age, ya.getX(), ya.getY(), ya.getZ(), was == null ? 0L : was[4], 0L});
        return goals2;
    }

    public static boolean homeOffFromEntrance(BoryaEntity who, ServerWorld world3, MobEntity m, BlockPos whereTo) {
        OwnMine sh = who.ownMine();
        if (!sh.exists() || !whereTo.isWithinDistance((Vec3i)sh.entrance(), 2.5)) {
            return false;
        }
        OwnMine.Expedition p = sh.trip();
        if (p != null && p.step2 == OwnMine.Step.DOWN) {
            BlockPos where = m.getBlockPos();
            sh.dangerous(where);
            sh.droveAway(where, List.of(), world3.getTime());
        }
        McFriend.LOGGER.info("Боря: своя шахта — {} в {} бл, отступать по своей лестнице — до самого входа ({}): бегу домой, как на земле; я в {}", new Object[]{AngryInMine.name(m), AngryInMine.far(who, m), whereTo.toShortString(), who.getBlockPos().toShortString()});
        return true;
    }

    public static MobEntity manyAngry(BoryaEntity who, ServerWorld world3) {
        if (!AngryInMine.own(who)) {
            return null;
        }
        ArrayList<MobEntity> nearby = new ArrayList<MobEntity>();
        for (MobEntity m2 : who.enemy().angry2()) {
            if (!AngryInMine.inTally(who, world3, m2)) continue;
            nearby.add(m2);
        }
        if (nearby.size() < 2) {
            return null;
        }
        nearby.sort(Comparator.comparingDouble(m -> m.squaredDistanceTo((Entity)who)));
        return (MobEntity)nearby.get(0);
    }

    private static boolean inTally(BoryaEntity who, ServerWorld world3, MobEntity m) {
        return m.isAlive() && who.enemy().know(m) && !Fight.willTake(who, m) && m.squaredDistanceTo((Entity)who) <= 256.0 && Where.underGround(world3, m.getBlockPos()) && AngryInMine.willReach(who, world3, m);
    }

    public static int angryNearby(BoryaEntity who) {
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return 0;
        }
        ServerWorld world3 = (ServerWorld)world;
        int howMany = 0;
        for (MobEntity m : who.enemy().angry2()) {
            if (!AngryInMine.inTally(who, world3, m)) continue;
            ++howMany;
        }
        return howMany;
    }

    static boolean willReach(BoryaEntity who, ServerWorld world3, MobEntity m) {
        if (ALONG_AIR) {
            return !AngryInMine.behindWall(who, m);
        }
        if (Enemies.arrow2(m) && m.canSee((Entity)who)) {
            return true;
        }
        if (m instanceof SpiderEntity) {
            return !AngryInMine.behindWall(who, m);
        }
        long[] was = ON_FOOT.get(m.getUuid());
        if (was != null && (long)who.age >= was[0] && (long)who.age - was[0] < 20L) {
            return was[1] != 0L;
        }
        if (ON_FOOT.size() > 64) {
            ON_FOOT.clear();
        }
        boolean yes = AngryInMine.onFoot(world3, m.getBlockPos(), who.getBlockPos());
        ON_FOOT.put(m.getUuid(), new long[]{who.age, yes ? 1L : 0L});
        return yes;
    }

    private static boolean stands2(ServerWorld world3, BlockPos.Mutable toward) {
        int y = toward.getY();
        boolean yes = AngryInMine.opens(world3, (BlockPos)toward) && AngryInMine.opens(world3, new BlockPos(toward.getX(), y + 1, toward.getZ())) && !AngryInMine.opens(world3, new BlockPos(toward.getX(), y - 1, toward.getZ()));
        toward.setY(y);
        return yes;
    }

    private static boolean onFoot(ServerWorld world3, BlockPos offFrom, BlockPos goals2) {
        BlockPos.Mutable toward = new BlockPos.Mutable();
        long startN = Long.MIN_VALUE;
        for (int dy = 0; dy <= 3 && startN == Long.MIN_VALUE; ++dy) {
            if (!AngryInMine.stands2(world3, toward.set(offFrom.getX(), offFrom.getY() - dy, offFrom.getZ()))) continue;
            startN = toward.asLong();
        }
        if (startN == Long.MIN_VALUE) {
            return false;
        }
        Long2IntOpenHashMap step = new Long2IntOpenHashMap();
        LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
        step.defaultReturnValue(-1);
        step.put(startN, 0);
        queue.enqueue(startN);
        while (!queue.isEmpty() && step.size() < 6000) {
            long there = queue.dequeueLong();
            int step2 = step.get(there);
            int x = BlockPos.unpackLongX((long)there);
            int y = BlockPos.unpackLongY((long)there);
            int z = BlockPos.unpackLongZ((long)there);
            if (Math.abs(x - goals2.getX()) + Math.abs(z - goals2.getZ()) <= 1 && Math.abs(y - goals2.getY()) <= 1) {
                return true;
            }
            if (step2 >= 40) continue;
            boolean up = AngryInMine.opens(world3, (BlockPos)toward.set(x, y + 2, z));
            block2: for (Direction d : Direction.Type.HORIZONTAL) {
                int nx = x + d.getOffsetX();
                int nz = z + d.getOffsetZ();
                if (Math.abs(nx - offFrom.getX()) > 24 || Math.abs(nz - offFrom.getZ()) > 24) continue;
                if (up && AngryInMine.stands2(world3, toward.set(nx, y + 1, nz))) {
                    long thereTo = toward.asLong();
                    if (step.containsKey(thereTo)) continue;
                    step.put(thereTo, step2 + 1);
                    queue.enqueue(thereTo);
                    continue;
                }
                if (!AngryInMine.opens(world3, (BlockPos)toward.set(nx, y, nz)) || !AngryInMine.opens(world3, (BlockPos)toward.set(nx, y + 1, nz))) continue;
                for (int down = 0; down <= 8; ++down) {
                    if (AngryInMine.opens(world3, (BlockPos)toward.set(nx, y - down - 1, nz))) continue;
                    long thereTo = BlockPos.asLong((int)nx, (int)(y - down), (int)nz);
                    if (step.containsKey(thereTo)) continue block2;
                    step.put(thereTo, step2 + 1);
                    queue.enqueue(thereTo);
                    continue block2;
                }
            }
        }
        return false;
    }

    public static void notRanTo(BoryaEntity who, BlockPos whereTo) {
        long[] was = RETREAT.get(who.getUuid());
        if (was == null || whereTo == null) {
            return;
        }
        BlockPos ya = who.getBlockPos();
        boolean onPrepPlace = ya.isWithinDistance((Vec3i)new BlockPos((int)was[1], (int)was[2], (int)was[3]), 1.5);
        if (!onPrepPlace && whereTo.isWithinDistance((Vec3i)ya, 2.5)) {
            was[4] = 0L;
            return;
        }
        was[4] = was[4] + 1L;
        if (onPrepPlace || was[4] >= 3L) {
            was[4] = 0L;
            was[5] = who.age + 200;
            McFriend.LOGGER.info("Боря: своя шахта — отступить не вышло ({}), до точки {} далеко: не отступаю, коробка тут; я в {}", new Object[]{onPrepPlace ? "дороги бегом нет" : "не дошёл который раз", whereTo.toShortString(), ya.toShortString()});
        }
    }

    public static boolean onPrepRun(BoryaEntity who, ServerWorld world3, MobEntity mob) {
        boolean nearby;
        MobEntity offFrom;
        if (!AngryInMine.own(who)) {
            return false;
        }
        OwnMine sh = who.ownMine();
        Enemies enemy = who.enemy();
        MobEntity chases = enemy.aim(who);
        MobEntity mobEntity = offFrom = chases != null ? chases : mob;
        if (who.age % 5 == 0 && offFrom != null && offFrom.isAlive() && AngryInMine.filledIn(who, world3, offFrom)) {
            sh.calmWith(-1L);
            return true;
        }
        boolean bl = nearby = mob != null && mob.isAlive() && mob.squaredDistanceTo((Entity)who) <= 100.0 && !AngryInMine.behindWall(who, mob);
        if (chases != null || nearby || who.wounded() && enemy.nearest2(who, 16.0) != null) {
            sh.calmWith(-1L);
            return false;
        }
        long now2 = world3.getTime();
        if (sh.calmWith() < 0L) {
            sh.calmWith(now2);
        }
        if (now2 - sh.calmWith() < 40L) {
            return false;
        }
        sh.calmWith(-1L);
        AngryInMine.lagged(who, world3, mob);
        return true;
    }

    private static void lagged(BoryaEntity who, ServerWorld world3, MobEntity m) {
        List<BlockPos> wall;
        OwnMine sh = who.ownMine();
        if (m == null) {
            McFriend.LOGGER.info("Боря: своя шахта — за мной никто не гонится: останавливаюсь; я в {}", who.getBlockPos().toShortString());
            return;
        }
        BlockPos where = m.getBlockPos();
        List<BlockPos> list = wall = m.isAlive() ? AngryInMine.wall(world3, who, m.getBoundingBox(), 40, 20000, 80) : null;
        if (wall != null && !wall.isEmpty()) {
            BEHIND_WALL_TO.put(m.getUuid(), who.age + 200);
        }
        sh.dangerous(where);
        sh.droveAway(where, wall, world3.getTime());
        McFriend.LOGGER.info("Боря: своя шахта — {} отстал (до него {} бл): останавливаюсь, туда больше не пойду; {}; злой в {}, я в {}", new Object[]{AngryInMine.name(m), AngryInMine.far(who, m), wall == null ? "ход за собой заложить не вышло" : (wall.isEmpty() ? "прохода ко мне и так нет" : "ход за собой заложил, блоков " + wall.size()), where.toShortString(), who.getBlockPos().toShortString()});
    }

    public static boolean fromBoxUp(BoryaEntity who, ServerWorld world3, boolean quiet) {
        if (!AngryInMine.own(who)) {
            return false;
        }
        OwnMine sh = who.ownMine();
        long now2 = world3.getTime();
        if (sh.boxWith() < 0L || now2 - sh.boxSaw() > 40L) {
            sh.boxWith(now2);
        }
        sh.boxSaw(now2);
        if (quiet || now2 - sh.boxWith() < 600L) {
            return false;
        }
        OwnMine.Expedition p = sh.trip();
        sh.boxWith(-1L);
        sh.dangerous(who.getBlockPos());
        if (p.throwName.isEmpty()) {
            p.throwName = "злые";
        }
        p.step2 = OwnMine.Step.UP;
        sh.upSelf(true);
        McFriend.LOGGER.info("Боря: своя шахта — {} с в коробке, злые не уходят: выкапываюсь наверх и домой; руды {} из {} ({}/{}/{}), я в {}", new Object[]{30L, p.all2(), p.norm, p.mines[0], p.mines[1], p.mines[2], who.getBlockPos().toShortString()});
        return true;
    }

    static {
        ON_FOOT = new HashMap<UUID, long[]>();
        RETREAT = new HashMap<UUID, long[]>();
    }

    private record Node(int rate, int step2, long where, int number) implements Comparable<Node>
    {
        @Override
        public int compareTo(Node other) {
            return this.rate != other.rate ? Integer.compare(this.rate, other.rate) : Integer.compare(this.number, other.number);
        }
    }

    private record Search(Result result, List<BlockPos> path) {
    }

    private static enum Result {
        YES,
        NO,
        NOT_KNOW;

    }
}

