package net.donila.friend.module;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.WeakHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Remark;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class AdAstraConditions implements FriendModule {
    private static final String ID = "ad_astra";
    private static final String API = "earth.terrarium.adastra.api.systems.";
    private static final Map<BoryaEntity, Long> NEXT_OXYGEN_WARNING = new WeakHashMap<>();
    private static Reading oxygen;
    private static Reading cold;
    private static Reading hot;
    private static Reading gravity;

    private final Map<BoryaEntity, Long> nextClimateWarning = new WeakHashMap<>();

    public static void register() {
        oxygen = cold = hot = gravity = null;
        if (!net.donila.friend.platform.Platform.get().isModLoaded(ID)) return;
        FriendModules.define(ID + ".oxygen", "true");
        FriendModules.define(ID + ".remarks", "true");
        FriendModules.register(ID, ID, AdAstraConditions::new);
    }

    @Override public String id() { return ID; }

    @Override
    public void serverStarted() {
        NEXT_OXYGEN_WARNING.clear();
        this.nextClimateWarning.clear();
        oxygen = bind("OxygenApi", "hasOxygen");
        cold = bind("TemperatureApi", "isCold");
        hot = bind("TemperatureApi", "isHot");
        gravity = bind("GravityApi", "getGravity");
    }

    public static boolean breathable(Level world, BlockPos eye) {
        return oxygen == null || !FriendModules.option(ID + ".oxygen", true) || hasOxygen(world, eye);
    }

    public static boolean breathableStep(Level world, Vec3 origin, BlockPos target, double eyeHeight) {
        if (oxygen == null || !FriendModules.option(ID + ".oxygen", true)) return true;
        Vec3 start = origin.add(0, eyeHeight, 0);
        Vec3 end = Vec3.atBottomCenterOf(target).add(0, eyeHeight, 0);
        double dx = end.x - start.x;
        double dy = end.y - start.y;
        double dz = end.z - start.z;
        int stepX = Double.compare(dx, 0.0);
        int stepY = Double.compare(dy, 0.0);
        int stepZ = Double.compare(dz, 0.0);
        double deltaX = stepX == 0 ? Double.POSITIVE_INFINITY : Math.abs(1.0 / dx);
        double deltaY = stepY == 0 ? Double.POSITIVE_INFINITY : Math.abs(1.0 / dy);
        double deltaZ = stepZ == 0 ? Double.POSITIVE_INFINITY : Math.abs(1.0 / dz);
        BlockPos cell = BlockPos.containing(start);
        int x = cell.getX();
        int y = cell.getY();
        int z = cell.getZ();
        double maxX = boundaryTime(start.x, x, dx, stepX);
        double maxY = boundaryTime(start.y, y, dy, stepY);
        double maxZ = boundaryTime(start.z, z, dz, stepZ);
        boolean oxygenSeen = hasOxygen(world, cell);

        while (true) {
            double next = Math.min(maxX, Math.min(maxY, maxZ));
            if (next > 1.0 || Double.isInfinite(next)) break;
            boolean crossX = Math.abs(maxX - next) < 1.0E-10;
            boolean crossY = Math.abs(maxY - next) < 1.0E-10;
            boolean crossZ = Math.abs(maxZ - next) < 1.0E-10;
            int crossedAxes = (crossX ? 1 : 0) | (crossY ? 2 : 0) | (crossZ ? 4 : 0);
            for (int axes = 1; axes < 8; ++axes) {
                if ((axes & crossedAxes) != axes) continue;
                BlockPos crossed = cell.offset(
                    (axes & 1) == 0 ? 0 : stepX,
                    (axes & 2) == 0 ? 0 : stepY,
                    (axes & 4) == 0 ? 0 : stepZ
                );
                boolean hasOxygen = hasOxygen(world, crossed);
                if (!hasOxygen && oxygenSeen) return false;
                oxygenSeen |= hasOxygen;
            }
            cell = cell.offset(crossX ? stepX : 0, crossY ? stepY : 0, crossZ ? stepZ : 0);
            if (crossX) maxX += deltaX;
            if (crossY) maxY += deltaY;
            if (crossZ) maxZ += deltaZ;
        }
        return oxygenSeen;
    }

    private static double boundaryTime(double coordinate, int block, double delta, int step) {
        if (step == 0) return Double.POSITIVE_INFINITY;
        double boundary = step > 0 ? block + 1.0 : block;
        return (boundary - coordinate) / delta;
    }

    private static boolean hasOxygen(Level world, BlockPos eye) {
        if (!world.hasChunkAt(eye)) return false;
        return !Boolean.FALSE.equals(read(oxygen, world, eye));
    }

    public static void warnAboutOxygen(BoryaEntity who) {
        if (!FriendModules.option(ID + ".remarks", true) || who.bubble().say()) return;
        long now = who.level().getGameTime();
        if (now >= NEXT_OXYGEN_WARNING.getOrDefault(who, 0L)
                && Remark.say2(who, McFriend.id("adastra_no_oxygen"), null)) {
            NEXT_OXYGEN_WARNING.put(who, now + 800);
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!FriendModules.option(ID + ".remarks", true) || who.tickCount % 40 != 0
                || !who.isAlive() || who.perished() || who.isSleeping() || who.inFaint() || who.bubble().say()) return;
        Level world = who.level();
        BlockPos eye = BlockPos.containing(who.getX(), who.getEyeY(), who.getZ());
        if (!breathable(world, eye)) {
            warnAboutOxygen(who);
            return;
        }
        long now = world.getGameTime();
        if (now < this.nextClimateWarning.getOrDefault(who, 0L) || world.getNearestPlayer(who, 10.0) == null) return;
        Object pull = read(gravity, world, eye);
        boolean freezing = Boolean.TRUE.equals(read(cold, world, eye));
        boolean burning = Boolean.TRUE.equals(read(hot, world, eye));
        boolean light = pull instanceof Number amount && amount.doubleValue() < 0.8;
        String remark = freezing ? "холод" : burning ? "жара" : light ? "легко" : "";
        if (!remark.isEmpty() && Remark.say2(who, McFriend.id("adastra_climate"), null,
                java.util.Set.of(remark), java.util.Set.of(remark))) {
            this.nextClimateWarning.put(who, now + 1200);
        }
    }

    private static Reading bind(String api, String method) {
        try {
            Class<?> type = Class.forName(API + api);
            return new Reading(type.getField("API").get(null), type.getMethod(method, Level.class, BlockPos.class));
        } catch (ReflectiveOperationException | LinkageError error) {
            McFriend.LOGGER.warn("Could not bind Ad Astra method {}.{}", api, method, error);
            return null;
        }
    }

    private static Object read(Reading reading, Level world, BlockPos pos) {
        if (reading == null || reading.failed) return null;
        try {
            return reading.method.invoke(reading.api, world, pos);
        } catch (ReflectiveOperationException | LinkageError error) {
            reading.failed = true;
            McFriend.LOGGER.warn("Could not read Ad Astra conditions via {}", reading.method.getName(), error);
            return null;
        }
    }

    private static final class Reading {
        final Object api;
        final Method method;
        boolean failed;

        Reading(Object api, Method method) {
            this.api = api;
            this.method = method;
        }
    }
}
