package net.donila.friend.task;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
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
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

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
    private static final Map<UUID, long[]> TOOK_OUT = new HashMap<>();
    private static final Map<UUID, Integer> BEHIND_WALL_TO = new HashMap<>();
    private static final List<HostileMove> MOVE = new ArrayList<>();
    static final int MANY = 2;
    static final double MANY_NEAREST = 16.0;
    static final int ON_FOOT_STEP = 40;
    static final int ON_FOOT_DOWN = 8;
    static final int ON_FOOT_CELL = 6000;
    static final int ON_FOOT_FAR = 24;
    static final int ON_FOOT_TIME_N_IN = 20;
    public static volatile boolean ALONG_AIR;
    private static final Map<UUID, long[]> ON_FOOT = new HashMap<>();
    static final int NOT_RETREAT = 200;
    static final int NOT_STEPPED_TO_TIME_N = 3;
    private static final Map<UUID, long[]> RETREAT = new HashMap<>();

    private AngryInMine() {
    }

    public static boolean own(BoryaEntity who) {
        if (!(who.level() instanceof ServerLevel world3)) {
            return false;
        } else {
            OwnMine sh = who.ownMine();
            OwnMine.Expedition p = sh.trip();
            if (p != null && (p.step2 == OwnMine.Step.DOWN || p.step2 == OwnMine.Step.UP) && sh.exists() && Foe.player(who, 32.0) == null) {
                BlockPos ya = who.blockPosition();
                return Where.underGround(world3, ya)
                    || ya.getY() <= sh.entrance().getY() - 3
                        && (inOwnMove(sh, who) || world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, ya.getX(), ya.getZ()) > ya.getY() + 2);
            } else {
                return false;
            }
        }
    }

    public static Mob angryBy(BoryaEntity who, BlockPos where, double r) {
        if (!own(who)) {
            return null;
        }

        for (Mob m : who.enemy().angry2()) {
            if (m.isAlive()
                && who.enemy().know(m)
                && !Fight.willTake(who, m)
                && m.blockPosition().closerThan(where, r)
                && (who.level() instanceof ServerLevel world3 ? willReach(who, world3, m) : !behindWall(who, m))) {
                return m;
            }
        }

        return null;
    }

    static boolean inOwnMove(OwnMine sh, BoryaEntity who) {
        return sh.place3(who.blockPosition()) || sh.whereI(who) >= 0 || sh.storeyWhere(who) >= 0;
    }

    private static boolean opens(ServerLevel world3, BlockPos toward) {
        return world3.isLoaded(toward) && world3.getBlockState(toward).getCollisionShape(world3, toward).isEmpty();
    }

    private static boolean willFitThrough(ServerLevel world3, MutableBlockPos toward) {
        if (!opens(world3, toward)) {
            return false;
        }

        int y = toward.getY();
        boolean above = opens(world3, toward.setY(y + 1));
        boolean under = above || opens(world3, toward.setY(y - 1));
        toward.setY(y);
        return under;
    }

    private static AngryInMine.Search search(ServerLevel world3, BoryaEntity who, AABB goals2, Set<Long> closes2, int far2, int notMore, int step2NOTMore) {
        BlockPos offFrom = who.blockPosition();
        Set<Long> goals = new HashSet<>();
        AABB box = goals2.deflate(0.1);

        for (int x = Mth.floor(box.minX); x <= Mth.floor(box.maxX); x++) {
            for (int y = Mth.floor(box.minY); y <= Mth.floor(box.maxY); y++) {
                for (int z = Mth.floor(box.minZ); z <= Mth.floor(box.maxZ); z++) {
                    goals.add(BlockPos.asLong(x, y, z));
                }
            }
        }

        int CX = Mth.floor((goals2.minX + goals2.maxX) / 2.0);
        int CY = Mth.floor(goals2.minY);
        int tsZ = Mth.floor((goals2.minZ + goals2.maxZ) / 2.0);
        PriorityQueue<AngryInMine.Node> queue = new PriorityQueue<>();
        Map<Long, Long> fromWhere = new HashMap<>();
        Map<Long, Integer> step = new HashMap<>();
        int number = 0;

        for (BlockPos startN : new BlockPos[]{offFrom, offFrom.above()}) {
            long toward = startN.asLong();
            if (!closes2.contains(toward)) {
                step.put(toward, 0);
                queue.add(new AngryInMine.Node(Math.abs(startN.getX() - CX) + Math.abs(startN.getY() - CY) + Math.abs(startN.getZ() - tsZ), 0, toward, number++));
            }
        }

        MutableBlockPos thereTo = new MutableBlockPos();
        int cell2 = 0;

        while (!queue.isEmpty()) {
            AngryInMine.Node by = queue.poll();
            if (step.getOrDefault(by.where, Integer.MAX_VALUE) >= by.step2) {
                if (goals.contains(by.where)) {
                    List<BlockPos> path = new ArrayList<>();

                    for (Long toward = by.where; toward != null; toward = fromWhere.get(toward)) {
                        path.add(BlockPos.of(toward));
                    }

                    Collections.reverse(path);
                    return new AngryInMine.Search(AngryInMine.Result.YES, path);
                }

                if (cell2++ > notMore) {
                    return new AngryInMine.Search(AngryInMine.Result.NOT_KNOW, null);
                }

                int x = BlockPos.getX(by.where);
                int y = BlockPos.getY(by.where);
                int z = BlockPos.getZ(by.where);

                for (Direction d : Direction.values()) {
                    int nx = x + d.getStepX();
                    int ny = y + d.getStepY();
                    int nz = z + d.getStepZ();
                    if (Math.abs(nx - offFrom.getX()) <= far2 && Math.abs(ny - offFrom.getY()) <= far2 && Math.abs(nz - offFrom.getZ()) <= far2) {
                        long toward = BlockPos.asLong(nx, ny, nz);
                        if (by.step2 + 1 <= step2NOTMore && !closes2.contains(toward) && step.getOrDefault(toward, Integer.MAX_VALUE) > by.step2 + 1) {
                            thereTo.set(nx, ny, nz);
                            if (goals.contains(toward) || willFitThrough(world3, thereTo)) {
                                step.put(toward, by.step2 + 1);
                                fromWhere.put(toward, by.where);
                                queue.add(
                                    new AngryInMine.Node(by.step2 + 1 + Math.abs(nx - CX) + Math.abs(ny - CY) + Math.abs(nz - tsZ), by.step2 + 1, toward, number++)
                                );
                            }
                        }
                    }
                }
            }
        }

        return new AngryInMine.Search(AngryInMine.Result.NO, null);
    }

    public static boolean behindWall(BoryaEntity who, Mob m) {
        if (m != null && m.isAlive() && own(who)) {
            Integer believes = BEHIND_WALL_TO.get(m.getUUID());
            if (believes != null) {
                if (who.tickCount < believes && believes - who.tickCount <= 200) {
                    return true;
                }

                BEHIND_WALL_TO.remove(m.getUUID());
            }

            long[] was = TOOK_OUT.get(m.getUUID());
            if (was != null && who.tickCount >= was[0] && who.tickCount - was[0] < 10L) {
                return was[1] == 0L;
            }

            if (TOOK_OUT.size() > 64) {
                TOOK_OUT.clear();
            }

            AngryInMine.Result result = search((ServerLevel)who.level(), who, m.getBoundingBox(), Set.of(), 20, 15000, 40).result;
            TOOK_OUT.put(m.getUUID(), new long[]{who.tickCount, result == AngryInMine.Result.NO ? 0L : 1L});
            return result == AngryInMine.Result.NO;
        } else {
            return false;
        }
    }

    private static int block(BoryaEntity who) {
        int all2 = Moves.canLayWith(who.getMainHandItem()) ? who.getMainHandItem().getCount() : 0;

        for (int i = 0; i < who.bag().getContainerSize(); i++) {
            ItemStack with = who.bag().getItem(i);
            if (Moves.canLayWith(with)) {
                all2 += with.getCount();
            }
        }

        return all2;
    }

    private static List<BlockPos> section(ServerLevel world3, BlockPos cell, Axis axis) {
        List<BlockPos> wall = new ArrayList<>();
        Set<Long> was = new HashSet<>();
        wall.add(cell.immutable());
        was.add(cell.asLong());

        for (int i = 0; i < wall.size(); i++) {
            for (Direction d : Direction.values()) {
                if (d.getAxis() != axis) {
                    BlockPos nearby = wall.get(i).relative(d);
                    if (was.add(nearby.asLong()) && opens(world3, nearby)) {
                        wall.add(nearby);
                        if (wall.size() > 4) {
                            return null;
                        }
                    }
                }
            }
        }

        return wall;
    }

    private static List<BlockPos> wall(ServerLevel world3, BoryaEntity who, AABB goals2, int far2, int notMore, int step2) {
        AngryInMine.Search path = search(world3, who, goals2, Set.of(), far2, notMore, step2);
        if (path.result == AngryInMine.Result.NO) {
            return List.of();
        }

        if (path.result != AngryInMine.Result.YES) {
            return null;
        }

        int exists = block(who);
        BlockPos ya = who.blockPosition();
        List<BlockPos> best = null;

        for (int i = 2; i <= Math.min(path.path.size() - 2, 8); i++) {
            BlockPos toward = path.path.get(i);
            BlockPos item = path.path.get(i - 1);
            Axis axis = toward.getX() != item.getX() ? Axis.X : (toward.getY() != item.getY() ? Axis.Y : Axis.Z);
            List<BlockPos> wall = section(world3, toward, axis);
            if (wall != null && wall.size() <= exists && (best == null || wall.size() < best.size())) {
                Set<Long> closes2 = new HashSet<>();
                boolean occupied = false;

                for (BlockPos with : wall) {
                    closes2.add(with.asLong());
                    occupied |= with.equals(ya) || with.equals(ya.above()) || !world3.getEntitiesOfClass(LivingEntity.class, new AABB(with)).isEmpty();
                }

                if (!occupied && search(world3, who, goals2, closes2, far2, notMore, step2).result == AngryInMine.Result.NO) {
                    best = wall;
                    if (wall.size() <= 2) {
                        break;
                    }
                }
            }
        }

        if (best == null) {
            return null;
        }

        best.sort((a, b) -> Integer.compare(a.getY(), b.getY()));
        Placed your = Placed.of(world3);
        List<BlockPos> setDown = new ArrayList<>();

        for (BlockPos with : best) {
            if (!Burrow.setDown2(who, world3, with)) {
                break;
            }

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

    static Passage passage(BoryaEntity who, ServerLevel world3) {
        BlockPos ya = who.blockPosition();
        List<Vec3> angry2 = new ArrayList<>();

        for (Mob m : who.enemy().angry2()) {
            if (m.isAlive() && who.enemy().know(m) && !Fight.willTake(who, m) && m.blockPosition().closerThan(ya, 40.0)) {
                angry2.add(m.position());
            }
        }

        return new Passage(world3, who, who.ownMine(), ya, MOVE, angry2);
    }

    public static void moveAngry(BoryaEntity who, ServerLevel world3, int stone2) {
        OwnMine sh = who.ownMine();
        BlockPos ya = who.blockPosition();
        List<BlockPos> place2 = new ArrayList<>();

        for (Mob m : who.enemy().angry2()) {
            if (m.isAlive() && who.enemy().know(m) && !Fight.willTake(who, m) && m.blockPosition().closerThan(ya, 40.0)) {
                place2.add(m.blockPosition());
            }
        }

        for (BlockPos o : sh.danger()) {
            if (o.closerThan(ya, 40.0)) {
                place2.add(o);
            }
        }

        Set<BlockPos> wall2 = new HashSet<>();
        List<HostileMove> move22 = new ArrayList<>();
        int cell2 = 0;
        int common = 0;

        label69:
        for (BlockPos place3 : place2) {
            for (HostileMove wasThere : move22) {
                if (wasThere.exists(place3) || wasThere.exists(place3.above())) {
                    continue label69;
                }
            }

            HostileMove move2 = HostileMove.offFrom(world3, place3, ya);
            if (!move2.empty()) {
                move22.add(move2);
                if (move2.common()) {
                    common++;
                } else {
                    cell2 += move2.cell2();
                    move2.wall2(world3, stone2, wall2);
                }
            }
        }

        boolean changed = wall2.size() != sh.notDig().size();
        sh.ban(wall2);
        MOVE.clear();

        for (HostileMove move2 : move22) {
            if (!move2.common()) {
                MOVE.add(move2);
            }
        }

        if (changed) {
            McFriend.LOGGER
                .info(
                    "Боря: своя шахта — ход злых: мест {}, ходов {} (в одном ходе со мной {}), клеток {}; камень у хода не ломаю: {} бл, держу {} бл; я в {}",
                    new Object[]{place2.size(), move22.size(), common, cell2, wall2.size(), stone2, ya.toShortString()}
                );
        }
    }

    private static String name(Mob m) {
        return m.getType().getDescription().getString();
    }

    private static String far(BoryaEntity who, Mob m) {
        return String.format(Locale.ROOT, "%.1f", m.distanceTo(who));
    }

    public static boolean filledIn(BoryaEntity who, ServerLevel world3, Mob m) {
        if (m != null && m.isAlive() && own(who)) {
            OwnMine sh = who.ownMine();
            Enemies enemy = who.enemy();
            if (enemy.aim(who) != null || enemy.arrow2(who) != null || !(m.distanceToSqr(who) > 256.0) && !behindWall(who, m)) {
                List<BlockPos> wall = wall(world3, who, m.getBoundingBox(), 20, 15000, 40);
                if (wall == null) {
                    return false;
                } else if (wall.isEmpty()) {
                    McFriend.LOGGER
                        .info(
                            "Боря: своя шахта — {} в {} бл до меня не достанет (прохода нет): не бегу; я в {}",
                            new Object[]{name(m), far(who, m), who.blockPosition().toShortString()}
                        );
                    return true;
                } else {
                    BlockPos where = m.blockPosition();
                    sh.dangerous(where);
                    sh.droveAway(where, wall, world3.getGameTime());
                    BEHIND_WALL_TO.put(m.getUUID(), who.tickCount + 200);
                    McFriend.LOGGER
                        .info(
                            "Боря: своя шахта — {} в {} бл, отбиться не могу: закладываю ход, блоков {}, в {}; злой в {}, я в {}",
                            new Object[]{
                                name(m), far(who, m), wall.size(), wall.get(0).toShortString(), where.toShortString(), who.blockPosition().toShortString()
                            }
                        );
                    who.eyes().antic(5, 1.0F);
                    return true;
                }
            } else {
                lagged(who, world3, m);
                return true;
            }
        } else {
            return false;
        }
    }

    public static BlockPos whereToRun(BoryaEntity who, ServerLevel world3, Mob m) {
        return whereToRun(who, world3, m, false);
    }

    public static BlockPos whereToRun(BoryaEntity who, ServerLevel world3, Mob m, boolean nearby) {
        if (m != null && own(who)) {
            long[] was = RETREAT.get(who.getUUID());
            if (was != null && who.tickCount < was[5] && was[5] - who.tickCount <= 200L) {
                return null;
            }

            OwnMine sh = who.ownMine();
            BlockPos ya = who.blockPosition();
            boolean shoots = Enemies.arrow2(m) && m.isAlive() && m.hasLineOfSight(who);
            boolean underArrows = nearby || shoots;
            int last2 = sh.step().size() - 1;
            List<BlockPos> place2 = new ArrayList<>();
            if (!inOwnMove(sh, who)) {
                BlockPos window = sh.window();
                if (window != null) {
                    int storey = sh.storeyCell(window);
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
                int storey = k < 0 ? sh.storeyWhere(who) : -1;
                if (k < 0) {
                    k = storey >= 0 && sh.storey(storey).began() ? sh.step().indexOf(sh.storey(storey).platform()) : sh.nearest2(who);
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

            HostileMove move2 = HostileMove.offFrom(world3, m.blockPosition(), ya);
            BlockPos goals2 = null;
            int far2 = -1;

            label138:
            for (BlockPos place3 : place2) {
                if (!place3.closerThan(ya, 2.5)) {
                    AngryInMine.Search path = search(world3, who, new AABB(place3).deflate(0.2), Set.of(), 20, 15000, 40);
                    if (path.result == AngryInMine.Result.YES && (!underArrows || path.path.size() <= 8)) {
                        for (int i = 0; i < path.path.size(); i++) {
                            int angry = move2.step2(path.path.get(i));
                            if (angry >= 0 && angry < i + 3) {
                                continue label138;
                            }
                        }

                        int angry = move2.step2(place3);
                        int far = angry < 0 ? Integer.MAX_VALUE : angry;
                        if (far > far2) {
                            goals2 = place3;
                            far2 = far;
                        }
                    }
                }
            }

            if (goals2 == null) {
                if (shoots) {
                    McFriend.LOGGER
                        .info(
                            "Боря: своя шахта — {} в {} бл видит меня и стреляет: своего хода рядом нет, не бегу, закрываюсь тут; я в {}",
                            new Object[]{name(m), far(who, m), ya.toShortString()}
                        );
                }

                return null;
            } else {
                McFriend.LOGGER
                    .info(
                        shoots
                            ? "Боря: своя шахта — {} в {} бл видит меня и стреляет: свой ход рядом — туда, к {}, и заложу за собой; я в {}"
                            : (
                                nearby
                                    ? "Боря: своя шахта — злых рядом несколько, ближний {} в {} бл: в пещеру не выхожу, отхожу в свой ход, к {}, и заложу за собой; я в {}"
                                    : "Боря: своя шахта — {} в {} бл, тут не заложить: отступаю в свой ход, к {}; я в {}"
                            ),
                        new Object[]{name(m), far(who, m), goals2.toShortString(), ya.toShortString()}
                    );
                RETREAT.put(who.getUUID(), new long[]{who.tickCount, ya.getX(), ya.getY(), ya.getZ(), was == null ? 0L : was[4], 0L});
                return goals2;
            }
        } else {
            return null;
        }
    }

    public static boolean homeOffFromEntrance(BoryaEntity who, ServerLevel world3, Mob m, BlockPos whereTo) {
        OwnMine sh = who.ownMine();
        if (sh.exists() && whereTo.closerThan(sh.entrance(), 2.5)) {
            OwnMine.Expedition p = sh.trip();
            if (p != null && p.step2 == OwnMine.Step.DOWN) {
                BlockPos where = m.blockPosition();
                sh.dangerous(where);
                sh.droveAway(where, List.of(), world3.getGameTime());
            }

            McFriend.LOGGER
                .info(
                    "Боря: своя шахта — {} в {} бл, отступать по своей лестнице — до самого входа ({}): бегу домой, как на земле; я в {}",
                    new Object[]{name(m), far(who, m), whereTo.toShortString(), who.blockPosition().toShortString()}
                );
            return true;
        } else {
            return false;
        }
    }

    public static Mob manyAngry(BoryaEntity who, ServerLevel world3) {
        if (!own(who)) {
            return null;
        }

        List<Mob> nearby = new ArrayList<>();

        for (Mob m : who.enemy().angry2()) {
            if (inTally(who, world3, m)) {
                nearby.add(m);
            }
        }

        if (nearby.size() < 2) {
            return null;
        }

        nearby.sort(Comparator.comparingDouble(mX -> mX.distanceToSqr(who)));
        return nearby.get(0);
    }

    private static boolean inTally(BoryaEntity who, ServerLevel world3, Mob m) {
        return m.isAlive()
            && who.enemy().know(m)
            && !Fight.willTake(who, m)
            && m.distanceToSqr(who) <= 256.0
            && Where.underGround(world3, m.blockPosition())
            && willReach(who, world3, m);
    }

    public static int angryNearby(BoryaEntity who) {
        if (who.level() instanceof ServerLevel world3) {
            int var5 = 0;

            for (Mob m : who.enemy().angry2()) {
                if (inTally(who, world3, m)) {
                    var5++;
                }
            }

            return var5;
        } else {
            return 0;
        }
    }

    static boolean willReach(BoryaEntity who, ServerLevel world3, Mob m) {
        if (ALONG_AIR) {
            return !behindWall(who, m);
        }

        if (Enemies.arrow2(m) && m.hasLineOfSight(who)) {
            return true;
        }

        if (m instanceof Spider && m.hasLineOfSight(who)) {
            return true;
        }

        long[] was = ON_FOOT.get(m.getUUID());
        if (was != null && who.tickCount >= was[0] && who.tickCount - was[0] < 20L) {
            return was[1] != 0L;
        }

        if (ON_FOOT.size() > 64) {
            ON_FOOT.clear();
        }

        boolean yes = onFoot(world3, m.blockPosition(), who.blockPosition());
        ON_FOOT.put(m.getUUID(), new long[]{who.tickCount, yes ? 1L : 0L});
        return yes;
    }

    private static boolean stands2(ServerLevel world3, MutableBlockPos toward) {
        int y = toward.getY();
        boolean yes = opens(world3, toward) && opens(world3, toward.setY(y + 1)) && !opens(world3, toward.setY(y - 1));
        toward.setY(y);
        return yes;
    }

    private static boolean onFoot(ServerLevel world3, BlockPos offFrom, BlockPos goals2) {
        MutableBlockPos toward = new MutableBlockPos();
        long startN = Long.MIN_VALUE;

        for (int dy = 0; dy <= 3 && startN == Long.MIN_VALUE; dy++) {
            if (stands2(world3, toward.set(offFrom.getX(), offFrom.getY() - dy, offFrom.getZ()))) {
                startN = toward.asLong();
            }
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
            int x = BlockPos.getX(there);
            int y = BlockPos.getY(there);
            int z = BlockPos.getZ(there);
            if (Math.abs(x - goals2.getX()) + Math.abs(z - goals2.getZ()) <= 1 && Math.abs(y - goals2.getY()) <= 1) {
                return true;
            }

            if (step2 < 40) {
                boolean up = opens(world3, toward.set(x, y + 2, z));

                for (Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                    int nx = x + d.getStepX();
                    int nz = z + d.getStepZ();
                    if (Math.abs(nx - offFrom.getX()) <= 24 && Math.abs(nz - offFrom.getZ()) <= 24) {
                        if (up && stands2(world3, toward.set(nx, y + 1, nz))) {
                            long thereTo = toward.asLong();
                            if (!step.containsKey(thereTo)) {
                                step.put(thereTo, step2 + 1);
                                queue.enqueue(thereTo);
                            }
                        } else if (opens(world3, toward.set(nx, y, nz)) && opens(world3, toward.set(nx, y + 1, nz))) {
                            for (int down = 0; down <= 8; down++) {
                                if (!opens(world3, toward.set(nx, y - down - 1, nz))) {
                                    long thereTo = BlockPos.asLong(nx, y - down, nz);
                                    if (!step.containsKey(thereTo)) {
                                        step.put(thereTo, step2 + 1);
                                        queue.enqueue(thereTo);
                                    }
                                    break;
                                }
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    public static void notRanTo(BoryaEntity who, BlockPos whereTo) {
        long[] was = RETREAT.get(who.getUUID());
        if (was != null && whereTo != null) {
            BlockPos ya = who.blockPosition();
            boolean onPrepPlace = ya.closerThan(new BlockPos((int)was[1], (int)was[2], (int)was[3]), 1.5);
            if (!onPrepPlace && whereTo.closerThan(ya, 2.5)) {
                was[4] = 0L;
            } else {
                was[4]++;
                if (onPrepPlace || was[4] >= 3L) {
                    was[4] = 0L;
                    was[5] = who.tickCount + 200;
                    McFriend.LOGGER
                        .info(
                            "Боря: своя шахта — отступить не вышло ({}), до точки {} далеко: не отступаю, коробка тут; я в {}",
                            new Object[]{onPrepPlace ? "дороги бегом нет" : "не дошёл который раз", whereTo.toShortString(), ya.toShortString()}
                        );
                }
            }
        }
    }

    public static boolean onPrepRun(BoryaEntity who, ServerLevel world3, Mob mob) {
        if (!own(who)) {
            return false;
        }

        OwnMine sh = who.ownMine();
        Enemies enemy = who.enemy();
        Mob chases = enemy.aim(who);
        Mob offFrom = chases != null ? chases : mob;
        if (who.tickCount % 5 == 0 && offFrom != null && offFrom.isAlive() && filledIn(who, world3, offFrom)) {
            sh.calmWith(-1L);
            return true;
        }

        boolean nearby = mob != null && mob.isAlive() && mob.distanceToSqr(who) <= 100.0 && !behindWall(who, mob);
        if (chases == null && !nearby && (!who.wounded() || enemy.nearest2(who, 16.0) == null)) {
            long now2 = world3.getGameTime();
            if (sh.calmWith() < 0L) {
                sh.calmWith(now2);
            }

            if (now2 - sh.calmWith() < 40L) {
                return false;
            }

            sh.calmWith(-1L);
            lagged(who, world3, mob);
            return true;
        } else {
            sh.calmWith(-1L);
            return false;
        }
    }

    private static void lagged(BoryaEntity who, ServerLevel world3, Mob m) {
        OwnMine sh = who.ownMine();
        if (m == null) {
            McFriend.LOGGER.info("Боря: своя шахта — за мной никто не гонится: останавливаюсь; я в {}", who.blockPosition().toShortString());
        } else {
            BlockPos where = m.blockPosition();
            List<BlockPos> wall = m.isAlive() ? wall(world3, who, m.getBoundingBox(), 40, 20000, 80) : null;
            if (wall != null && !wall.isEmpty()) {
                BEHIND_WALL_TO.put(m.getUUID(), who.tickCount + 200);
            }

            sh.dangerous(where);
            sh.droveAway(where, wall, world3.getGameTime());
            McFriend.LOGGER
                .info(
                    "Боря: своя шахта — {} отстал (до него {} бл): останавливаюсь, туда больше не пойду; {}; злой в {}, я в {}",
                    new Object[]{
                        name(m),
                        far(who, m),
                        wall == null
                            ? "ход за собой заложить не вышло"
                            : (wall.isEmpty() ? "прохода ко мне и так нет" : "ход за собой заложил, блоков " + wall.size()),
                        where.toShortString(),
                        who.blockPosition().toShortString()
                    }
                );
        }
    }

    public static boolean fromBoxUp(BoryaEntity who, ServerLevel world3, boolean quiet) {
        if (!own(who)) {
            return false;
        }

        OwnMine sh = who.ownMine();
        long now2 = world3.getGameTime();
        if (sh.boxWith() < 0L || now2 - sh.boxSaw() > 40L) {
            sh.boxWith(now2);
        }

        sh.boxSaw(now2);
        if (!quiet && now2 - sh.boxWith() >= 600L) {
            OwnMine.Expedition p = sh.trip();
            sh.boxWith(-1L);
            sh.dangerous(who.blockPosition());
            if (p.throwName.isEmpty()) {
                p.throwName = "злые";
            }

            p.step2 = OwnMine.Step.UP;
            sh.upSelf(true);
            McFriend.LOGGER
                .info(
                    "Боря: своя шахта — {} с в коробке, злые не уходят: выкапываюсь наверх и домой; руды {} из {} ({}/{}/{}), я в {}",
                    new Object[]{30L, p.all2(), p.norm, p.mines[0], p.mines[1], p.mines[2], who.blockPosition().toShortString()}
                );
            return true;
        } else {
            return false;
        }
    }

    private enum Result {
        YES,
        NO,
        NOT_KNOW;
    }

    private record Search(AngryInMine.Result result, List<BlockPos> path) {
    }

    private record Node(int rate, int step2, long where, int number) implements Comparable<AngryInMine.Node> {
        public int compareTo(AngryInMine.Node other) {
            return this.rate != other.rate ? Integer.compare(this.rate, other.rate) : Integer.compare(this.number, other.number);
        }
    }
}
