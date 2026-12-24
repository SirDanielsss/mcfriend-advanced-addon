package net.donila.friend.module;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.platform.Platform;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

/**
 * Exposes blocks of Sable / Create Aeronautics sub-levels at their current world positions so
 * Borya's terrain checks and path search can walk on decks and treat hulls as real blocks.
 * Reflection keeps this inert when Sable is absent.
 */
public final class SableTerrain {
    private static final long WORLD_TTL_MS = 100L;
    private static final long SUB_TTL_MS = 1500L;
    private static final long MAX_SUB_VOLUME = 300_000L;
    private static final int MAX_CACHED_SUBS = 64;

    private static boolean tried;
    private static boolean available;

    private static Class<?> box3dType;
    private static Method getContainer;
    private static Method getAllSubLevels;
    private static Method isRemoved;
    private static Method getUniqueId;
    private static Method logicalPose;
    private static Method boundingBox;
    private static Method getPlot;
    private static Method getEmbedded;
    private static Method getCenterBlock;
    private static Method getBlockState;
    private static Method transformPosition;
    private static Method transformPositionInverse;
    private static Method boxMinX;
    private static Method boxMinY;
    private static Method boxMinZ;
    private static Method boxMaxX;
    private static Method boxMaxY;
    private static Method boxMaxZ;

    private record SubCache(String key, Map<Long, BlockState> blocks, long expires) {}
    private record SubInfo(Object sub, Object embedded, BlockPos center, Object box, Object pose, UUID id) {}
    private record WorldCache(Map<Long, BlockState> blocks, long builtAt) {}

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
            box3dType = Class.forName("dev.ryanhcode.sable.companion.math.BoundingBox3dc");
            Class<?> plotType = Class.forName("dev.ryanhcode.sable.sublevel.plot.LevelPlot");
            Class<?> embeddedType = Class.forName("dev.ryanhcode.sable.sublevel.plot.EmbeddedPlotLevelAccessor");
            getContainer = containerType.getMethod("getContainer", ServerLevel.class);
            getAllSubLevels = containerType.getMethod("getAllSubLevels");
            isRemoved = subLevelType.getMethod("isRemoved");
            getUniqueId = subLevelType.getMethod("getUniqueId");
            logicalPose = subLevelType.getMethod("logicalPose");
            boundingBox = subLevelType.getMethod("boundingBox");
            getPlot = subLevelType.getMethod("getPlot");
            getEmbedded = plotType.getMethod("getEmbeddedLevelAccessor");
            getCenterBlock = plotType.getMethod("getCenterBlock");
            getBlockState = embeddedType.getMethod("getBlockState", BlockPos.class);
            transformPosition = poseType.getMethod("transformPosition", Vec3.class);
            transformPositionInverse = poseType.getMethod("transformPositionInverse", Vec3.class);
            boxMinX = box3dType.getMethod("minX");
            boxMinY = box3dType.getMethod("minY");
            boxMinZ = box3dType.getMethod("minZ");
            boxMaxX = box3dType.getMethod("maxX");
            boxMaxY = box3dType.getMethod("maxY");
            boxMaxZ = box3dType.getMethod("maxZ");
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

    private static BlockState override(BlockGetter view, BlockPos pos) {
        if (!available || !(view instanceof ServerLevel server)) return null;
        if (server.getServer() == null || !server.getServer().isSameThread()) return null;
        return worldBlocks(server).get(pos.asLong());
    }

    /** Immutable copy of Sable blocks near the pathfinder's start, for the async snapshot. */
    public static Map<Long, BlockState> around(Level level, BlockPos centre, int radius) {
        if (!available || !(level instanceof ServerLevel server)) return Map.of();
        if (server.getServer() == null || !server.getServer().isSameThread()) return Map.of();
        Map<Long, BlockState> all = worldBlocks(server);
        if (all.isEmpty()) return Map.of();
        Map<Long, BlockState> near = new HashMap<>();
        int horizontal = radius + 16;
        long limit = (long) horizontal * horizontal;
        for (Map.Entry<Long, BlockState> entry : all.entrySet()) {
            BlockPos cell = BlockPos.of(entry.getKey());
            long dx = cell.getX() - centre.getX();
            long dz = cell.getZ() - centre.getZ();
            if (dx * dx + dz * dz <= limit && Math.abs(cell.getY() - centre.getY()) <= radius) {
                near.put(entry.getKey(), entry.getValue());
            }
        }
        return near.isEmpty() ? Map.of() : Map.copyOf(near);
    }

    private static Map<Long, BlockState> worldBlocks(ServerLevel server) {
        long now = System.currentTimeMillis();
        WorldCache cache = WORLDS.get(server);
        if (cache != null && now - cache.builtAt < WORLD_TTL_MS) {
            return cache.blocks;
        }
        Map<Long, BlockState> blocks = new HashMap<>();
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
                    Object box = boundingBox.invoke(sub);
                    Object pose = logicalPose.invoke(sub);
                    if (embedded == null || !(centerObject instanceof BlockPos center) || box == null || pose == null) continue;
                    UUID id = (UUID) getUniqueId.invoke(sub);
                    if (id == null) continue;
                    SubInfo info = new SubInfo(sub, embedded, center, box, pose, id);
                    Map<Long, BlockState> cells = subBlocks(info, now);
                    if (!cells.isEmpty()) blocks.putAll(cells);
                }
            }
        } catch (ReflectiveOperationException | RuntimeException trouble) {
            McFriend.LOGGER.warn("Sable terrain snapshot failed: {}", trouble.toString());
        }
        Map<Long, BlockState> frozen = blocks.isEmpty() ? Map.of() : Map.copyOf(blocks);
        WORLDS.put(server, new WorldCache(frozen, now));
        return frozen;
    }

    private static Map<Long, BlockState> subBlocks(SubInfo info, long now) throws ReflectiveOperationException {
        String key = poseKey(info.pose);
        synchronized (SUBS) {
            SubCache cached = SUBS.get(info.id);
            if (cached != null && cached.key.equals(key) && now < cached.expires) {
                return cached.blocks;
            }
        }
        Object box = info.box;
        double minXd = ((Number) boxMinX.invoke(box)).doubleValue();
        double minYd = ((Number) boxMinY.invoke(box)).doubleValue();
        double minZd = ((Number) boxMinZ.invoke(box)).doubleValue();
        double maxXd = ((Number) boxMaxX.invoke(box)).doubleValue();
        double maxYd = ((Number) boxMaxY.invoke(box)).doubleValue();
        double maxZd = ((Number) boxMaxZ.invoke(box)).doubleValue();
        if (!(maxXd >= minXd) || !(maxYd >= minYd) || !(maxZd >= minZd)) return Map.of();
        int minX = (int) Math.floor(minXd - 1.0E-4);
        int minY = (int) Math.floor(minYd - 1.0E-4);
        int minZ = (int) Math.floor(minZd - 1.0E-4);
        int maxX = (int) Math.floor(maxXd + 1.0E-4);
        int maxY = (int) Math.floor(maxYd + 1.0E-4);
        int maxZ = (int) Math.floor(maxZd + 1.0E-4);
        long volume = (long) (maxX - minX + 1) * (maxY - minY + 1) * (maxZ - minZ + 1);
        if (volume <= 0 || volume > MAX_SUB_VOLUME) {
            Long warned = WARNED.get(info.id);
            if (warned == null || now - warned > 60_000L) {
                WARNED.put(info.id, now);
                McFriend.LOGGER.warn("Sable ship {} is too large to scan for pathfinding ({} cells)", info.id, volume);
            }
            return Map.of();
        }
        Map<Long, BlockState> found = new HashMap<>();
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    Vec3 worldCentre = new Vec3(x + 0.5, y + 0.5, z + 0.5);
                    Object inverse = transformPositionInverse.invoke(info.pose, worldCentre);
                    if (!(inverse instanceof Vec3 plotPoint)) continue;
                    BlockPos plotPos = BlockPos.containing(plotPoint);
                    BlockState state = (BlockState) getBlockState.invoke(info.embedded, plotPos.subtract(info.center));
                    if (state != null && !state.isAir()) {
                        found.put(BlockPos.asLong(x, y, z), state);
                    }
                }
            }
        }
        Map<Long, BlockState> frozen = found.isEmpty() ? Map.of() : Map.copyOf(found);
        synchronized (SUBS) {
            if (SUBS.size() >= MAX_CACHED_SUBS) SUBS.clear();
            SUBS.put(info.id, new SubCache(key, frozen, now + SUB_TTL_MS));
        }
        return frozen;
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
