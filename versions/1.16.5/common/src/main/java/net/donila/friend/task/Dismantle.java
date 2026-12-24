/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.move.Carved;
import net.donila.friend.move.Terrain;
import net.donila.friend.task.Burrow;
import net.donila.friend.task.Task;
import net.donila.friend.task.Building;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

final class Dismantle
implements Task {
    static final int RANK = 1;
    static final double HOME_NEAREST = 32.0;
    static final double OWN_YARD = 48.0;
    static final int PILLAR = 3;
    static final double NEARBY_WITH_TOP = 8.0;
    static final double HAND = 4.5;
    static final int FALLS = 3;
    static final int GO_LONG = 400;
    static final int PLACE = 3;
    static final int YOU_ON_PREP_HIM_LOC = 1200;
    static final int LOOK_EVERY = 20;
    private BlockPos goals2;
    private BlockPos became;
    private int place;
    private final Set<BlockPos> notBecame = new HashSet<BlockPos>();
    private int trip = -1;
    private long goTo;
    private boolean ended;
    private final Map<BlockPos, Long> later = new HashMap<BlockPos, Long>();
    private final Set<BlockPos> climbedDown = new HashSet<BlockPos>();
    private long lookIn = -1L;
    private boolean was;
    static final int WILL_REACH_CELL = 4000;
    static final double HOME_NEARBY = 3.5;
    static final int WILL_REACH_BEHIND_TICK = 500;
    private static final Set<BlockPos> STILL_COUNTS = Collections.unmodifiableSet(new HashSet());
    private BlockPos willReachFor;
    private Set<BlockPos> willReachFromWhere;
    private ArrayDeque<BlockPos> willReachQueue;
    private boolean willReachReady;
    private double willReachMs;
    private double willReachLongTick;
    private int willReachTick;

    Dismantle() {
    }

    @Override
    public String name() {
        return "разобрать стройку";
    }

    @Override
    public int rank() {
        return 1;
    }

    @Override
    public String doing() {
        return this.goals2 == null ? "разбирает своё" : "разбирает свой блок " + this.goals2.toShortString();
    }

    @Override
    public boolean claims(BoryaEntity who) {
        World world;
        if (who.ordered() || who.isSleeping() || who.isTouchingWater() || who.building2().block2().isEmpty() || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return false;
        }
        ServerWorld world3 = (ServerWorld)world;
        long now2 = world3.getTime();
        if (this.lookIn < 0L || now2 - this.lookIn >= 20L) {
            this.lookIn = now2;
            this.was = !this.what(who, world3).isEmpty();
        }
        return this.was;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.ended = false;
        this.newName();
    }

    @Override
    public void tick(BoryaEntity who) {
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            this.ended = true;
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        long now2 = world3.getTime();
        if (this.goals2 != null && !Building.stands((World)world3, this.goals2)) {
            who.building2().forgets(this.goals2);
            this.newName();
        }
        if (this.goals2 == null) {
            if (!who.isOnGround()) {
                return;
            }
            List<BlockPos> inWork = this.what(who, world3);
            if (inWork.isEmpty()) {
                this.ended = true;
                return;
            }
            this.goals2 = Dismantle.next(world3, inWork, new HashSet<BlockPos>(who.building2().block2()));
        }
        BlockPos b = this.goals2;
        for (PlayerEntity you : world3.getPlayers()) {
            if (you.isSpectator() || !you.getBoundingBox().intersects(new Box(b).stretch(0.0, 1.0, 0.0))) continue;
            this.deferred3(who, b, now2);
            return;
        }
        Set<BlockPos> willReach = this.willReach(world3, who, b);
        if (willReach == STILL_COUNTS) {
            return;
        }
        if (who.isOnGround() && Dismantle.may(world3, who.getPos(), new Vec3d(who.getX(), who.getEyeY(), who.getZ()), b, willReach)) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
            }
            this.trip = -1;
            if (Burrow.diggingOut(who, world3, b, this)) {
                who.building2().forgets(b);
                McFriend.LOGGER.info("Боря: разобрал свой блок {}, помню ещё {}", b.toShortString(), who.building2().block2().size());
                this.newName();
            }
            return;
        }
        if (this.trip >= 0 && who.trip() == this.trip && now2 < this.goTo) {
            return;
        }
        if (this.became != null) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
            }
            this.notBecame.add(this.became);
            ++this.place;
        }
        this.trip = -1;
        BlockPos blockPos = this.became = this.place < 3 ? this.place3(world3, who, b, willReach) : null;
        if (this.became == null) {
            this.leftBehind(who, b);
            return;
        }
        who.building3(false);
        who.swimming(false);
        who.WalkTo(this.became);
        this.trip = who.trip();
        this.goTo = now2 + 400L;
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        if (this.goals2 != null) {
            who.getEntityWorld().setBlockBreakingInfo(who.getEntityId(), this.goals2, -1);
        }
        this.newName();
        this.climbedDown.clear();
        this.trip = -1;
        this.lookIn = -1L;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended;
    }

    private void newName() {
        this.goals2 = null;
        this.became = null;
        this.place = 0;
        this.notBecame.clear();
        this.willReachFor = null;
        this.willReachFromWhere = null;
        this.willReachQueue = null;
        this.willReachReady = false;
    }

    private Set<BlockPos> willReach(ServerWorld world3, BoryaEntity who, BlockPos b) {
        boolean withBegan;
        HomeMemory.Home home = who.home().home();
        if (home == null || this.climbedDown.contains(b) || Math.hypot((double)b.getX() + 0.5 - home.x(), (double)b.getZ() + 0.5 - home.z()) > 32.0) {
            return null;
        }
        if (b.equals(this.willReachFor) && this.willReachReady) {
            return this.willReachFromWhere;
        }
        long began = System.nanoTime();
        Carved kind = new Carved((BlockView)world3, Set.of(b));
        double growth = who.getHeight();
        boolean bl = withBegan = !b.equals(this.willReachFor) || this.willReachQueue == null;
        if (withBegan) {
            this.willReachFor = b.toImmutable();
            this.willReachFromWhere = new HashSet<BlockPos>();
            this.willReachQueue = new ArrayDeque();
            this.willReachReady = false;
            this.willReachMs = 0.0;
            this.willReachLongTick = 0.0;
            this.willReachTick = 0;
        }
        ArrayDeque<BlockPos> queue = this.willReachQueue;
        Set<BlockPos> were = this.willReachFromWhere;
        for (int dx = -4; withBegan && dx <= 4; ++dx) {
            for (int dz = -4; dz <= 4; ++dz) {
                for (int dy = -1; dy <= 1; ++dy) {
                    BlockPos toward = new BlockPos((double)(home.x() + (double)dx), (double)(home.lower() + dy), (double)(home.z() + (double)dz));
                    if (!(Math.hypot((double)toward.getX() + 0.5 - home.x(), (double)toward.getZ() + 0.5 - home.z()) <= 3.5) || !world3.isChunkLoaded(toward) || Terrain.wet((BlockView)world3, toward) || !Terrain.standable(kind, toward, growth) || !were.add(toward)) continue;
                    queue.add(toward);
                }
            }
        }
        int take = 0;
        while (!queue.isEmpty() && were.size() < 4000 && take++ < 500) {
            BlockPos hereTo = queue.poll();
            for (Direction sides : Direction.Type.HORIZONTAL) {
                for (int dy : new int[]{0, -1, 1, 2, 3}) {
                    BlockPos fromThere = hereTo.offset(sides).up(dy);
                    if (were.contains(fromThere) || !world3.isChunkLoaded(fromThere) || Terrain.wet((BlockView)world3, fromThere) || !Terrain.standable(kind, fromThere, growth)) continue;
                    boolean empty = true;
                    for (int y = 2; y <= dy + 1 && empty; ++y) {
                        BlockPos above = hereTo.up(y);
                        empty = kind.getBlockState(above).getCollisionShape((BlockView)kind, above).isEmpty();
                    }
                    if (!empty) continue;
                    were.add(fromThere);
                    queue.add(fromThere);
                }
            }
        }
        double ms = (double)(System.nanoTime() - began) / 1000000.0;
        this.willReachMs += ms;
        this.willReachLongTick = Math.max(this.willReachLongTick, ms);
        ++this.willReachTick;
        if (!queue.isEmpty() && were.size() < 4000) {
            return STILL_COUNTS;
        }
        this.willReachReady = true;
        this.willReachQueue = null;
        McFriend.LOGGER.info("Боря: разобрать — откуда дойду до дома без блока {}: клеток {}, сосчитано за {} мс в {} тиков (самый долгий тик {} мс)", new Object[]{b.toShortString(), were.size(), String.format(Locale.ROOT, "%.1f", this.willReachMs), this.willReachTick, String.format(Locale.ROOT, "%.1f", this.willReachLongTick)});
        return were;
    }

    private static BlockPos turnsOut(ServerWorld world3, Vec3d feet, BlockPos b, double growth) {
        BlockPos there = new BlockPos((double)feet.x, (double)(feet.y + 0.01), (double)feet.z);
        if (!new BlockPos((double)feet.x, (double)(feet.y - 0.01), (double)feet.z).equals(b)) {
            return there;
        }
        Carved kind = new Carved((BlockView)world3, Set.of(b));
        BlockPos toward = b;
        for (int i = 0; i <= 3 && !Terrain.standable(kind, toward, growth); ++i) {
            toward = toward.down();
        }
        return toward;
    }

    private List<BlockPos> what(BoryaEntity who, ServerWorld world3) {
        Building building2 = who.building2();
        long now2 = world3.getTime();
        ArrayList<BlockPos> exists = new ArrayList<BlockPos>();
        for (BlockPos b : new ArrayList<BlockPos>(building2.block2())) {
            if (!world3.isChunkLoaded(b)) continue;
            if (!Building.stands((World)world3, b)) {
                building2.forgets(b);
                continue;
            }
            Long to = this.later.get(b);
            if (to != null && now2 < to) continue;
            exists.add(b);
        }
        ArrayList<BlockPos> inWork = new ArrayList<BlockPos>();
        HomeMemory.Home home = who.home().home();
        if (home != null && Math.hypot(who.getX() - home.x(), who.getZ() - home.z()) <= 48.0) {
            for (BlockPos b : exists) {
                if (!(Math.hypot((double)b.getX() + 0.5 - home.x(), (double)b.getZ() + 0.5 - home.z()) <= 32.0)) continue;
                inWork.add(b);
            }
        }
        this.climbedDown.addAll(Dismantle.up(who, exists));
        for (BlockPos b : exists) {
            if (!this.climbedDown.contains(b) || inWork.contains(b)) continue;
            inWork.add(b);
        }
        return inWork;
    }

    private static List<BlockPos> up(BoryaEntity who, List<BlockPos> exists) {
        if (!who.isOnGround()) {
            return List.of();
        }
        HashSet<BlockPos> own = new HashSet<BlockPos>(exists);
        int feet = MathHelper.floor((double)(who.getY() + 0.01));
        for (BlockPos b : exists) {
            if (b.getY() > feet - 1 || b.getY() < feet - 2 || own.contains(b.up()) || Math.abs((double)b.getX() + 0.5 - who.getX()) > 8.0 || Math.abs((double)b.getZ() + 0.5 - who.getZ()) > 8.0) continue;
            ArrayList<BlockPos> pillar2 = new ArrayList<BlockPos>();
            BlockPos toward = b;
            while (own.contains(toward)) {
                pillar2.add(toward);
                toward = toward.down();
            }
            if (pillar2.size() < 3) continue;
            return pillar2;
        }
        return List.of();
    }

    private static BlockPos next(ServerWorld world3, List<BlockPos> inWork, Set<BlockPos> own) {
        Map<BlockPos, Integer> far = Dismantle.offFromSupport(world3, inWork, own);
        return inWork.stream().max(Comparator.comparingInt(Vec3i::getY).thenComparingInt(b -> far.getOrDefault(b, Integer.MAX_VALUE))).orElse(null);
    }

    private static Map<BlockPos, Integer> offFromSupport(ServerWorld world3, List<BlockPos> inWork, Set<BlockPos> own) {
        HashMap<BlockPos, Integer> far = new HashMap<BlockPos, Integer>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<BlockPos>();
        HashSet<BlockPos> in = new HashSet<BlockPos>(inWork);
        block0: for (BlockPos b : inWork) {
            Direction[] directionArray = Direction.values();
            int n = directionArray.length;
            for (int i = 0; i < n; ++i) {
                Direction sides = directionArray[i];
                BlockPos r2 = b.offset(sides);
                if (own.contains(r2) || world3.getBlockState(r2).getCollisionShape((BlockView)world3, r2).isEmpty()) continue;
                far.put(b, 0);
                queue.add(b);
                continue block0;
            }
        }
        while (!queue.isEmpty()) {
            BlockPos b = (BlockPos)queue.poll();
            for (Direction sides : Direction.values()) {
                BlockPos r2 = b.offset(sides);
                if (!in.contains(r2) || far.containsKey(r2)) continue;
                far.put(r2, (Integer)far.get(b) + 1);
                queue.add(r2);
            }
        }
        return far;
    }

    private static boolean may(ServerWorld world3, Vec3d feet, Vec3d eye2, BlockPos b, Set<BlockPos> willReach) {
        if (eye2.distanceTo(Vec3d.ofCenter((Vec3i)b)) > 4.5) {
            return false;
        }
        if (willReach != null && !willReach.contains(Dismantle.turnsOut(world3, feet, b, eye2.y - feet.y + 0.2))) {
            return false;
        }
        if (new BlockPos((double)feet.x, (double)(feet.y - 0.01), (double)feet.z).equals(b)) {
            return Dismantle.falls(world3, b) <= 3;
        }
        return (feet.y <= (double)b.getY() + 1.01 || willReach != null) && Dismantle.saw22(world3, eye2, b);
    }

    private static boolean saw22(ServerWorld world3, Vec3d eye2, BlockPos b) {
        double[] toward;
        for (double x : toward = new double[]{0.05, 0.5, 0.95}) {
            for (double y : toward) {
                for (double z : toward) {
                    Vec3d point;
                    BlockHitResult ray;
                    if ((x == 0.5 ? 0 : 1) + (y == 0.5 ? 0 : 1) + (z == 0.5 ? 0 : 1) == 2 || (ray = world3.raycast(new RaycastContext(eye2, point = new Vec3d((double)b.getX() + x, (double)b.getY() + y, (double)b.getZ() + z), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, (net.minecraft.entity.Entity)null))).getType() != HitResult.Type.MISS && !ray.getBlockPos().equals(b)) continue;
                    return true;
                }
            }
        }
        return false;
    }

    private static int falls(ServerWorld world3, BlockPos b) {
        for (int i = 1; i <= 4; ++i) {
            BlockPos toward = b.down(i);
            if (Terrain.burning((BlockView)world3, toward)) {
                return Integer.MAX_VALUE;
            }
            if (world3.getBlockState(toward).getCollisionShape((BlockView)world3, toward).isEmpty()) continue;
            return i;
        }
        return 4;
    }

    private BlockPos place3(ServerWorld world3, BoryaEntity who, BlockPos b, Set<BlockPos> willReach) {
        double growth = who.getHeight();
        double eye2 = who.getStandingEyeHeight();
        BlockPos best = null;
        double nearest = Double.MAX_VALUE;
        for (int dx = -4; dx <= 4; ++dx) {
            for (int dz = -4; dz <= 4; ++dz) {
                for (int dy = -4; dy <= (willReach != null ? 3 : 1); ++dy) {
                    double d3;
                    Vec3d feet;
                    BlockPos m = b.add(dx, dy, dz);
                    if (this.notBecame.contains(m) || !world3.isChunkLoaded(m) || Terrain.wet((BlockView)world3, m) || !Terrain.standable((BlockView)world3, m, growth) || !Dismantle.may(world3, feet = Vec3d.ofBottomCenter((Vec3i)m), feet.add(0.0, eye2, 0.0), b, willReach) || !((d3 = who.getPos().squaredDistanceTo(feet)) < nearest)) continue;
                    nearest = d3;
                    best = m;
                }
            }
        }
        return best;
    }

    private void leftBehind(BoryaEntity who, BlockPos b) {
        HashSet<BlockPos> own = new HashSet<BlockPos>(who.building2().block2());
        int howMany = 0;
        BlockPos toward = b;
        while (own.contains(toward)) {
            who.building2().forgets(toward);
            ++howMany;
            toward = toward.down();
        }
        McFriend.LOGGER.info("Боря: свой блок {} не достать — оставляю его и под ним, {} бл", b.toShortString(), howMany);
        this.newName();
    }

    private void deferred3(BoryaEntity who, BlockPos b, long now2) {
        HashSet<BlockPos> own = new HashSet<BlockPos>(who.building2().block2());
        BlockPos toward = b;
        while (own.contains(toward)) {
            this.later.put(toward, now2 + 1200L);
            toward = toward.down();
        }
        McFriend.LOGGER.info("Боря: ты стоишь на моём блоке {} — минуту не трогаю", b.toShortString());
        this.newName();
    }
}

