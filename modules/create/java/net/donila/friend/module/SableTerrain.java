package net.donila.friend.module;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.move.Carved;
import net.donila.friend.move.Snapshot;
import net.donila.friend.platform.Platform;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Exposes blocks of Sable / Create Aeronautics sub-levels at their current world positions so
 * Borya's terrain checks and path search can walk on decks and treat hulls as real blocks.
 * Reflection keeps this inert when Sable is absent.
 *
 * <p>Every block of a sub-level is mapped forward: its plot centre is transformed by the ship
 * pose and placed into the world cell that contains it. Forward mapping keeps vertical columns
 * consistent under yaw rotation (a deck block stays directly below the air cell above it), unlike
 * sampling world cell centres which smeared partial blocks like seats into neighbouring cells.
 */
public final class SableTerrain {
    private static final long WORLD_TTL_MS = 100L;
    private static final long SUB_TTL_MS = 1500L;
    private static final long MAX_SUB_VOLUME = 250_000L;
    private static final int MAX_CACHED_SUBS = 64;

    private static boolean tried;
    private static boolean available;

    private static Class<?> box3iType;
    private static Method getContainer;
    private static Method getAllSubLevels;
    private static Method isRemoved;
    private static Method getUniqueId;
    private static Method logicalPose;
    private static Method getPlot;
    private static Method getEmbedded;
    private static Method getCenterBlock;
    private static Method plotBounds;
    private static Method getBlockState;
    private static Method transformPosition;
    private static Method transformPositionInverse;
    private static Method boxMinX;
    private static Method boxMinY;
    private static Method boxMinZ;
    private static Method boxMaxX;
    private static Method boxMaxY;
    private static Method boxMaxZ;

    /** One ship block occupying a world cell: its state and collision shape in local (0..1) coordinates. */
    public record ShipCell(BlockState state, VoxelShape shape) {}

    /** Immutable slice of ship blocks, handed to the async pathfinder snapshot. */
    public record Patch(Map<Long, BlockState> states, Map<Long, VoxelShape> shapes) {
        public static final Patch EMPTY = new Patch(Map.of(), Map.of());

        public boolean isEmpty() {
            return this.states.isEmpty();
        }
    }

    private record SubCache(String key, Map<Long, ShipCell> cells, long expires, int loggedCount, long loggedAt) {}
    private record SubInfo(Object sub, Object embedded, BlockPos center, Object plotBox, Object pose, UUID id) {}
    private record WorldCache(Map<Long, ShipCell> cells, long builtAt) {}

    private static final Map<UUID, SubCache> SUBS = new HashMap<>();
    private static final Map<UUID, Long> WARNED = new HashMap<>();
    private static final Map<ServerLevel, WorldCache> WORLDS = new WeakHashMap<>();

    private SableTerrain() {}

    public static void bind() {
        if (tried) return;
        tried = true;
        if (!Platform.get().isModLoaded("sable")) return;
        try {
            Class<?> containerType = Class.forName("dev.ryanhcode.sable.api.sublevel.SubLevelContainer");
            Class<?> subLevelType = Class.forName("dev.ryanhcode.sable.sublevel.SubLevel");
            Class<?> poseType = Class.forName("dev.ryanhcode.sable.companion.math.Pose3dc");
            box3iType = Class.forName("dev.ryanhcode.sable.companion.math.BoundingBox3ic");
            Class<?> plotType = Class.forName("dev.ryanhcode.sable.sublevel.plot.LevelPlot");
            Class<?> embeddedType = Class.forName("dev.ryanhcode.sable.sublevel.plot.EmbeddedPlotLevelAccessor");
            getContainer = containerType.getMethod("getContainer", ServerLevel.class);
            getAllSubLevels = containerType.getMethod("getAllSubLevels");
            isRemoved = subLevelType.getMethod("isRemoved");
            getUniqueId = subLevelType.getMethod("getUniqueId");
            logicalPose = subLevelType.getMethod("logicalPose");
            getPlot = subLevelType.getMethod("getPlot");
            getEmbedded = plotType.getMethod("getEmbeddedLevelAccessor");
            getCenterBlock = plotType.getMethod("getCenterBlock");
            plotBounds = plotType.getMethod("getBoundingBox");
            getBlockState = embeddedType.getMethod("getBlockState", BlockPos.class);
            transformPosition = poseType.getMethod("transformPosition", Vec3.class);
            transformPositionInverse = poseType.getMethod("transformPositionInverse", Vec3.class);
            boxMinX = box3iType.getMethod("minX");
            boxMinY = box3iType.getMethod("minY");
            boxMinZ = box3iType.getMethod("minZ");
            boxMaxX = box3iType.getMethod("maxX");
            boxMaxY = box3iType.getMethod("maxY");
            boxMaxZ = box3iType.getMethod("maxZ");
            available = true;
            Platform.get().events().serverStarted(server -> clear());
        } catch (ReflectiveOperationException | LinkageError error) {
            available = false;
            McFriend.LOGGER.warn("Could not bind Sable terrain for pathfinding", error);
        }
    }

    public static boolean isAvailable() {
        return available;
    }

    public static void clear() {
        synchronized (SUBS) {
            SUBS.clear();
            WARNED.clear();
        }
        WORLDS.clear();
    }

    /** Block state for terrain checks: Sable sub-level blocks override ordinary world blocks. */
    public static BlockState state(BlockGetter view, BlockPos pos) {
        BlockState over = override(view, pos);
        return over != null ? over : view.getBlockState(pos);
    }

    public static FluidState fluid(BlockGetter view, BlockPos pos) {
        BlockState over = override(view, pos);
        return over != null ? over.getFluidState() : view.getFluidState(pos);
    }

    /** Is this cell occupied by a Sable ship block? Works for the live world and the planner's views. */
    public static boolean ship(BlockGetter view, BlockPos pos) {
        if (view instanceof Carved carved) {
            return !carved.replaced(pos) && ship(carved.under(), pos);
        }
        if (view instanceof Snapshot snapshot) {
            return snapshot.sable(pos);
        }
        if (view instanceof ServerLevel server) {
            if (server.getServer() == null || !server.getServer().isSameThread()) return false;
            return cells(server).containsKey(pos.asLong());
        }
        return false;
    }

    /** Collision shape of a ship block, or {@code null} when the cell is not a ship block. */
    public static VoxelShape shipShape(BlockGetter view, BlockPos pos) {
        if (view instanceof Carved carved) {
            if (carved.replaced(pos)) return null;
            return shipShape(carved.under(), pos);
        }
        if (view instanceof Snapshot snapshot) {
            return snapshot.sableShape(pos);
        }
        if (view instanceof ServerLevel server) {
            if (server.getServer() == null || !server.getServer().isSameThread()) return null;
            ShipCell cell = cells(server).get(pos.asLong());
            return cell != null ? cell.shape() : null;
        }
        return null;
    }

    /** True when this position is a ship block in an existing live world. */
    public static boolean onShip(ServerLevel level, BlockPos pos) {
        if (!available) return false;
        if (level.getServer() == null || !level.getServer().isSameThread()) return false;
        return cells(level).containsKey(pos.asLong());
    }

    private static BlockState override(BlockGetter view, BlockPos pos) {
        if (!available || !(view instanceof ServerLevel server)) return null;
        if (server.getServer() == null || !server.getServer().isSameThread()) return null;
        ShipCell cell = cells(server).get(pos.asLong());
        return cell != null ? cell.state() : null;
    }

    /** Immutable copy of Sable blocks near the pathfinder's start, for the async snapshot. */
    public static Patch around(Level level, BlockPos centre, int radius) {
        if (!available || !(level instanceof ServerLevel server)) return Patch.EMPTY;
        if (server.getServer() == null || !server.getServer().isSameThread()) return Patch.EMPTY;
        Map<Long, ShipCell> all = cells(server);
        if (all.isEmpty()) return Patch.EMPTY;
        Map<Long, BlockState> nearStates = new HashMap<>();
        Map<Long, VoxelShape> nearShapes = new HashMap<>();
        int horizontal = radius + 16;
        long limit = (long) horizontal * horizontal;
        for (Map.Entry<Long, ShipCell> entry : all.entrySet()) {
            BlockPos cell = BlockPos.of(entry.getKey());
            long dx = cell.getX() - centre.getX();
            long dz = cell.getZ() - centre.getZ();
            if (dx * dx + dz * dz <= limit && Math.abs(cell.getY() - centre.getY()) <= radius) {
                nearStates.put(entry.getKey(), entry.getValue().state());
                nearShapes.put(entry.getKey(), entry.getValue().shape());
            }
        }
        if (nearStates.isEmpty()) return Patch.EMPTY;
        return new Patch(Map.copyOf(nearStates), Map.copyOf(nearShapes));
    }

    private static Map<Long, ShipCell> cells(ServerLevel server) {
        long now = System.currentTimeMillis();
        WorldCache cache = WORLDS.get(server);
        if (cache != null && now - cache.builtAt < WORLD_TTL_MS) {
            return cache.cells;
        }
        Map<Long, ShipCell> blocks = new HashMap<>();
        try {
            Object container = getContainer.invoke(null, server);
            if (container != null) {
                Iterable<?> all = (Iterable<?>) getAllSubLevels.invoke(container);
                for (Object sub : all) {
                    if (sub == null || Boolean.TRUE.equals(isRemoved.invoke(sub))) continue;
                    Object plot = getPlot.invoke(sub);
                    if (plot == null) continue;
                    Object embedded = getEmbedded.invoke(plot);
                    Object centerObject = getCenterBlock.invoke(plot);
                    Object box = plotBounds.invoke(plot);
                    Object pose = logicalPose.invoke(sub);
                    if (embedded == null || !(centerObject instanceof BlockPos center) || box == null || pose == null) continue;
                    UUID id = (UUID) getUniqueId.invoke(sub);
                    if (id == null) continue;
                    SubInfo info = new SubInfo(sub, embedded, center, box, pose, id);
                    Map<Long, ShipCell> part = subBlocks(info, now);
                    if (!part.isEmpty()) blocks.putAll(part);
                }
            }
        } catch (ReflectiveOperationException | RuntimeException trouble) {
            McFriend.LOGGER.warn("Sable terrain snapshot failed: {}", trouble.toString());
        }
        Map<Long, ShipCell> frozen = blocks.isEmpty() ? Map.of() : Map.copyOf(blocks);
        WORLDS.put(server, new WorldCache(frozen, now));
        return frozen;
    }

    private static Map<Long, ShipCell> subBlocks(SubInfo info, long now) throws ReflectiveOperationException {
        String key = poseKey(info.pose);
        synchronized (SUBS) {
            SubCache cached = SUBS.get(info.id);
            if (cached != null && cached.key.equals(key) && now < cached.expires) {
                return cached.cells;
            }
        }
        Object box = info.plotBox;
        int minX = ((Number) boxMinX.invoke(box)).intValue();
        int minY = ((Number) boxMinY.invoke(box)).intValue();
        int minZ = ((Number) boxMinZ.invoke(box)).intValue();
        int maxX = ((Number) boxMaxX.invoke(box)).intValue();
        int maxY = ((Number) boxMaxY.invoke(box)).intValue();
        int maxZ = ((Number) boxMaxZ.invoke(box)).intValue();
        if (maxX < minX || maxY < minY || maxZ < minZ) return Map.of();
        long volume = (long)(maxX - minX + 1) * (maxY - minY + 1) * (maxZ - minZ + 1);
        if (volume <= 0 || volume > MAX_SUB_VOLUME) {
            Long warned = WARNED.get(info.id);
            if (warned == null || now - warned > 60_000L) {
                WARNED.put(info.id, now);
                McFriend.LOGGER.warn("Sable ship {} is too large to scan for pathfinding ({} cells)", info.id, volume);
            }
            return Map.of();
        }
        Map<Long, ShipCell> found = new HashMap<>();
        BlockGetter embedded = (BlockGetter) info.embedded;
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    BlockPos plotPos = new BlockPos(x, y, z);
                    BlockPos local = plotPos.subtract(info.center);
                    BlockState state = (BlockState) getBlockState.invoke(info.embedded, local);
                    if (state == null || state.isAir()) continue;
                    VoxelShape shape = state.getCollisionShape(embedded, local);
                    FluidState fluid = state.getFluidState();
                    if (shape.isEmpty() && fluid.isEmpty()) continue;
                    Vec3 centre = new Vec3(x + 0.5, y + 0.5, z + 0.5);
                    Object mapped = transformPosition.invoke(info.pose, centre);
                    if (!(mapped instanceof Vec3 world) || !Double.isFinite(world.x) || !Double.isFinite(world.y) || !Double.isFinite(world.z)) continue;
                    BlockPos cell = BlockPos.containing(world);
                    long at = cell.asLong();
                    ShipCell previous = found.get(at);
                    if (previous == null || shape.max(net.minecraft.core.Direction.Axis.Y) > previous.shape().max(net.minecraft.core.Direction.Axis.Y)) {
                        found.put(at, new ShipCell(state, shape));
                    }
                }
            }
        }
        Map<Long, ShipCell> frozen = found.isEmpty() ? Map.of() : Map.copyOf(found);
        synchronized (SUBS) {
            SubCache before = SUBS.get(info.id);
            int logged = before == null ? -1 : before.loggedCount;
            long loggedAt = before == null ? 0L : before.loggedAt;
            if (logged != frozen.size() && (now - loggedAt > 10_000L || before == null)) {
                McFriend.LOGGER.info("Sable ship {}: {} blocks mapped to world{}", info.id, frozen.size(), sample(frozen));
                logged = frozen.size();
                loggedAt = now;
            }
            if (SUBS.size() >= MAX_CACHED_SUBS) SUBS.clear();
            SUBS.put(info.id, new SubCache(key, frozen, now + SUB_TTL_MS, logged, loggedAt));
        }
        return frozen;
    }

    private static String sample(Map<Long, ShipCell> cells) {
        if (cells.isEmpty()) return "";
        StringBuilder out = new StringBuilder(" (");
        int n = 0;
        for (Map.Entry<Long, ShipCell> entry : cells.entrySet()) {
            if (n++ >= 4) break;
            if (n > 1) out.append(", ");
            BlockPos pos = BlockPos.of(entry.getKey());
            out.append(entry.getValue().state().getBlock().getName().getString()).append(" @ ").append(pos.toShortString());
        }
        if (cells.size() > n) out.append(", …");
        return out.append(')').toString();
    }

    private static String poseKey(Object pose) throws ReflectiveOperationException {
        StringBuilder key = new StringBuilder(72);
        double[][] probes = {{0.0, 0.0, 0.0}, {1.0, 0.0, 0.0}, {0.0, 1.0, 0.0}, {0.0, 0.0, 1.0}, {16.0, 0.0, 0.0}, {0.0, 0.0, 16.0}};
        for (double[] probe : probes) {
            Object out = transformPosition.invoke(pose, new Vec3(probe[0], probe[1], probe[2]));
            if (out instanceof Vec3 v) {
                key.append(Math.round(v.x * 1000.0)).append(',')
                    .append(Math.round(v.y * 1000.0)).append(',')
                    .append(Math.round(v.z * 1000.0)).append(';');
            }
        }
        return key.toString();
    }
}
