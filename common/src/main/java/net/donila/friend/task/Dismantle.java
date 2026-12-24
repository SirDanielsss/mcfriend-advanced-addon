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
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

final class Dismantle implements Task {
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
    private final Set<BlockPos> notBecame = new HashSet<>();
    private int trip = -1;
    private long goTo;
    private boolean ended;
    private final Map<BlockPos, Long> later = new HashMap<>();
    private final Set<BlockPos> climbedDown = new HashSet<>();
    private long lookIn = -1L;
    private boolean was;
    static final int WILL_REACH_CELL = 4000;
    static final double HOME_NEARBY = 3.5;
    static final int WILL_REACH_BEHIND_TICK = 500;
    private static final Set<BlockPos> STILL_COUNTS = Collections.unmodifiableSet(new HashSet<>());
    private BlockPos willReachFor;
    private Set<BlockPos> willReachFromWhere;
    private ArrayDeque<BlockPos> willReachQueue;
    private boolean willReachReady;
    private double willReachMs;
    private double willReachLongTick;
    private int willReachTick;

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
        if (!who.ordered() && !who.isSleeping() && !who.isInWater() && !who.building2().block2().isEmpty() && who.level() instanceof ServerLevel world3) {
            long var5 = world3.getGameTime();
            if (this.lookIn < 0L || var5 - this.lookIn >= 20L) {
                this.lookIn = var5;
                this.was = !this.what(who, world3).isEmpty();
            }

            return this.was;
        } else {
            return false;
        }
    }

    @Override
    public void begin(BoryaEntity who) {
        this.ended = false;
        this.newName();
    }

    @Override
    public void tick(BoryaEntity who) {
        if (who.level() instanceof ServerLevel world3) {
            long var8 = world3.getGameTime();
            if (this.goals2 != null && !Building.stands(world3, this.goals2)) {
                who.building2().forgets(this.goals2);
                this.newName();
            }

            if (this.goals2 == null) {
                if (!who.onGround()) {
                    return;
                }

                List<BlockPos> inWork = this.what(who, world3);
                if (inWork.isEmpty()) {
                    this.ended = true;
                    return;
                }

                this.goals2 = next(world3, inWork, new HashSet<>(who.building2().block2()));
            }

            BlockPos b = this.goals2;

            for (Player you : world3.players()) {
                if (!you.isSpectator() && you.getBoundingBox().intersects(new AABB(b).expandTowards(0.0, 1.0, 0.0))) {
                    this.deferred3(who, b, var8);
                    return;
                }
            }

            Set<BlockPos> willReach = this.willReach(world3, who, b);
            if (willReach != STILL_COUNTS) {
                if (who.onGround() && may(world3, who.position(), who.getEyePosition(), b, willReach)) {
                    if (this.trip >= 0 && who.trip() == this.trip) {
                        who.stop();
                    }

                    this.trip = -1;
                    if (Burrow.diggingOut(who, world3, b, this)) {
                        who.building2().forgets(b);
                        McFriend.LOGGER.info("Боря: разобрал свой блок {}, помню ещё {}", b.toShortString(), who.building2().block2().size());
                        this.newName();
                    }
                } else if (this.trip < 0 || who.trip() != this.trip || var8 >= this.goTo) {
                    if (this.became != null) {
                        if (this.trip >= 0 && who.trip() == this.trip) {
                            who.stop();
                        }

                        this.notBecame.add(this.became);
                        this.place++;
                    }

                    this.trip = -1;
                    this.became = this.place < 3 ? this.place3(world3, who, b, willReach) : null;
                    if (this.became == null) {
                        this.leftBehind(who, b);
                    } else {
                        who.building3(false);
                        who.swimming(false);
                        who.sendTo(this.became);
                        this.trip = who.trip();
                        this.goTo = var8 + 400L;
                    }
                }
            }
        } else {
            this.ended = true;
        }
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }

        if (this.goals2 != null) {
            who.level().destroyBlockProgress(who.getId(), this.goals2, -1);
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

    private Set<BlockPos> willReach(ServerLevel world3, BoryaEntity who, BlockPos b) {
        HomeMemory.Home home = who.home().home();
        if (home == null || this.climbedDown.contains(b) || Math.hypot(b.getX() + 0.5 - home.x(), b.getZ() + 0.5 - home.z()) > 32.0) {
            return null;
        }

        if (b.equals(this.willReachFor) && this.willReachReady) {
            return this.willReachFromWhere;
        }

        long began = System.nanoTime();
        BlockGetter kind = new Carved(world3, Set.of(b));
        double growth = who.getBbHeight();
        boolean withBegan = !b.equals(this.willReachFor) || this.willReachQueue == null;
        if (withBegan) {
            this.willReachFor = b.immutable();
            this.willReachFromWhere = new HashSet<>();
            this.willReachQueue = new ArrayDeque<>();
            this.willReachReady = false;
            this.willReachMs = 0.0;
            this.willReachLongTick = 0.0;
            this.willReachTick = 0;
        }

        ArrayDeque<BlockPos> queue = this.willReachQueue;
        Set<BlockPos> were = this.willReachFromWhere;

        for (int dx = -4; withBegan && dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos toward = BlockPos.containing(home.x() + dx, home.lower() + dy, home.z() + dz);
                    if (Math.hypot(toward.getX() + 0.5 - home.x(), toward.getZ() + 0.5 - home.z()) <= 3.5
                        && world3.hasChunkAt(toward)
                        && !Terrain.wet(world3, toward)
                        && Terrain.standable(kind, toward, growth)
                        && were.add(toward)) {
                        queue.add(toward);
                    }
                }
            }
        }

        int take = 0;

        while (!queue.isEmpty() && were.size() < 4000 && take++ < 500) {
            BlockPos hereTo = queue.poll();

            for (Direction sides : Plane.HORIZONTAL) {
                for (int dy : new int[]{0, -1, 1, 2, 3}) {
                    BlockPos fromThere = hereTo.relative(sides).above(dy);
                    if (!were.contains(fromThere) && world3.hasChunkAt(fromThere) && !Terrain.wet(world3, fromThere) && Terrain.standable(kind, fromThere, growth)) {
                        boolean empty = true;

                        for (int y = 2; y <= dy + 1 && empty; y++) {
                            BlockPos above = hereTo.above(y);
                            empty = kind.getBlockState(above).getCollisionShape(kind, above).isEmpty();
                        }

                        if (empty) {
                            were.add(fromThere);
                            queue.add(fromThere);
                        }
                    }
                }
            }
        }

        double ms = (System.nanoTime() - began) / 1000000.0;
        this.willReachMs += ms;
        this.willReachLongTick = Math.max(this.willReachLongTick, ms);
        this.willReachTick++;
        if (!queue.isEmpty() && were.size() < 4000) {
            return STILL_COUNTS;
        }

        this.willReachReady = true;
        this.willReachQueue = null;
        McFriend.LOGGER
            .info(
                "Боря: разобрать — откуда дойду до дома без блока {}: клеток {}, сосчитано за {} мс в {} тиков (самый долгий тик {} мс)",
                new Object[]{
                    b.toShortString(),
                    were.size(),
                    String.format(Locale.ROOT, "%.1f", this.willReachMs),
                    this.willReachTick,
                    String.format(Locale.ROOT, "%.1f", this.willReachLongTick)
                }
            );
        return were;
    }

    private static BlockPos turnsOut(ServerLevel world3, Vec3 feet, BlockPos b, double growth) {
        BlockPos there = BlockPos.containing(feet.x, feet.y + 0.01, feet.z);
        if (!BlockPos.containing(feet.x, feet.y - 0.01, feet.z).equals(b)) {
            return there;
        }

        BlockGetter kind = new Carved(world3, Set.of(b));
        BlockPos toward = b;

        for (int i = 0; i <= 3 && !Terrain.standable(kind, toward, growth); i++) {
            toward = toward.below();
        }

        return toward;
    }

    private List<BlockPos> what(BoryaEntity who, ServerLevel world3) {
        Building building2 = who.building2();
        long now2 = world3.getGameTime();
        List<BlockPos> exists = new ArrayList<>();

        for (BlockPos b : new ArrayList<>(building2.block2())) {
            if (world3.hasChunkAt(b)) {
                if (!Building.stands(world3, b)) {
                    building2.forgets(b);
                } else {
                    Long to = this.later.get(b);
                    if (to == null || now2 >= to) {
                        exists.add(b);
                    }
                }
            }
        }

        List<BlockPos> inWork = new ArrayList<>();
        HomeMemory.Home home = who.home().home();
        if (home != null && Math.hypot(who.getX() - home.x(), who.getZ() - home.z()) <= 48.0) {
            for (BlockPos b : exists) {
                if (Math.hypot(b.getX() + 0.5 - home.x(), b.getZ() + 0.5 - home.z()) <= 32.0) {
                    inWork.add(b);
                }
            }
        }

        this.climbedDown.addAll(up(who, exists));

        for (BlockPos b : exists) {
            if (this.climbedDown.contains(b) && !inWork.contains(b)) {
                inWork.add(b);
            }
        }

        return inWork;
    }

    private static List<BlockPos> up(BoryaEntity who, List<BlockPos> exists) {
        if (!who.onGround()) {
            return List.of();
        }

        Set<BlockPos> own = new HashSet<>(exists);
        int feet = Mth.floor(who.getY() + 0.01);

        for (BlockPos b : exists) {
            if (b.getY() <= feet - 1
                && b.getY() >= feet - 2
                && !own.contains(b.above())
                && !(Math.abs(b.getX() + 0.5 - who.getX()) > 8.0)
                && !(Math.abs(b.getZ() + 0.5 - who.getZ()) > 8.0)) {
                List<BlockPos> pillar2 = new ArrayList<>();

                for (BlockPos toward = b; own.contains(toward); toward = toward.below()) {
                    pillar2.add(toward);
                }

                if (pillar2.size() >= 3) {
                    return pillar2;
                }
            }
        }

        return List.of();
    }

    private static BlockPos next(ServerLevel world3, List<BlockPos> inWork, Set<BlockPos> own) {
        Map<BlockPos, Integer> far = offFromSupport(world3, inWork, own);
        return inWork.stream().max(Comparator.comparingInt(Vec3i::getY).thenComparingInt(b -> far.getOrDefault(b, Integer.MAX_VALUE))).orElse(null);
    }

    private static Map<BlockPos, Integer> offFromSupport(ServerLevel world3, List<BlockPos> inWork, Set<BlockPos> own) {
        Map<BlockPos, Integer> far = new HashMap<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> in = new HashSet<>(inWork);

        for (BlockPos b : inWork) {
            for (Direction sides : Direction.values()) {
                BlockPos r2 = b.relative(sides);
                if (!own.contains(r2) && !world3.getBlockState(r2).getCollisionShape(world3, r2).isEmpty()) {
                    far.put(b, 0);
                    queue.add(b);
                    break;
                }
            }
        }

        while (!queue.isEmpty()) {
            BlockPos b = queue.poll();

            for (Direction sides : Direction.values()) {
                BlockPos r2 = b.relative(sides);
                if (in.contains(r2) && !far.containsKey(r2)) {
                    far.put(r2, far.get(b) + 1);
                    queue.add(r2);
                }
            }
        }

        return far;
    }

    private static boolean may(ServerLevel world3, Vec3 feet, Vec3 eye2, BlockPos b, Set<BlockPos> willReach) {
        if (eye2.distanceTo(Vec3.atCenterOf(b)) > 4.5) {
            return false;
        } else if (willReach != null && !willReach.contains(turnsOut(world3, feet, b, eye2.y - feet.y + 0.2))) {
            return false;
        } else {
            return BlockPos.containing(feet.x, feet.y - 0.01, feet.z).equals(b)
                ? falls(world3, b) <= 3
                : (feet.y <= b.getY() + 1.01 || willReach != null) && saw22(world3, eye2, b);
        }
    }

    private static boolean saw22(ServerLevel world3, Vec3 eye2, BlockPos b) {
        double[] toward = new double[]{0.05, 0.5, 0.95};

        for (double x : toward) {
            for (double y : toward) {
                for (double z : toward) {
                    if ((x == 0.5 ? 0 : 1) + (y == 0.5 ? 0 : 1) + (z == 0.5 ? 0 : 1) != 2) {
                        Vec3 point = new Vec3(b.getX() + x, b.getY() + y, b.getZ() + z);
                        BlockHitResult ray = world3.clip(new ClipContext(eye2, point, Block.COLLIDER, Fluid.NONE, CollisionContext.empty()));
                        if (ray.getType() == net.minecraft.world.phys.HitResult.Type.MISS || ray.getBlockPos().equals(b)) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    private static int falls(ServerLevel world3, BlockPos b) {
        for (int i = 1; i <= 4; i++) {
            BlockPos toward = b.below(i);
            if (Terrain.burning(world3, toward)) {
                return Integer.MAX_VALUE;
            }

            if (!world3.getBlockState(toward).getCollisionShape(world3, toward).isEmpty()) {
                return i;
            }
        }

        return 4;
    }

    private BlockPos place3(ServerLevel world3, BoryaEntity who, BlockPos b, Set<BlockPos> willReach) {
        double growth = who.getBbHeight();
        double eye2 = who.getEyeHeight();
        BlockPos best = null;
        double nearest = Double.MAX_VALUE;

        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                for (int dy = -4; dy <= (willReach != null ? 3 : 1); dy++) {
                    BlockPos m = b.offset(dx, dy, dz);
                    if (!this.notBecame.contains(m) && world3.hasChunkAt(m) && !Terrain.wet(world3, m) && Terrain.standable(world3, m, growth)) {
                        Vec3 feet = Vec3.atBottomCenterOf(m);
                        if (may(world3, feet, feet.add(0.0, eye2, 0.0), b, willReach)) {
                            double d3 = who.position().distanceToSqr(feet);
                            if (d3 < nearest) {
                                nearest = d3;
                                best = m;
                            }
                        }
                    }
                }
            }
        }

        return best;
    }

    private void leftBehind(BoryaEntity who, BlockPos b) {
        Set<BlockPos> own = new HashSet<>(who.building2().block2());
        int howMany = 0;

        for (BlockPos toward = b; own.contains(toward); toward = toward.below()) {
            who.building2().forgets(toward);
            howMany++;
        }

        McFriend.LOGGER.info("Боря: свой блок {} не достать — оставляю его и под ним, {} бл", b.toShortString(), howMany);
        this.newName();
    }

    private void deferred3(BoryaEntity who, BlockPos b, long now2) {
        Set<BlockPos> own = new HashSet<>(who.building2().block2());

        for (BlockPos toward = b; own.contains(toward); toward = toward.below()) {
            this.later.put(toward, now2 + 1200L);
        }

        McFriend.LOGGER.info("Боря: ты стоишь на моём блоке {} — минуту не трогаю", b.toShortString());
        this.newName();
    }
}
