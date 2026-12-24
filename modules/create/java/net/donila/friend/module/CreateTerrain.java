package net.donila.friend.module;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.platform.Platform;
import net.donila.friend.talk.Remark;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Collision shapes and active mechanisms used by Borya's route search. */
public final class CreateTerrain {
    private static final double BORYA_HALF_WIDTH = 0.3;
    private static final double EPSILON = 1.0E-6;
    private static final Map<BoryaEntity, Long> NEXT_WARNING = new WeakHashMap<>();
    private static boolean enabled;
    private static Class<?> contraptionType;
    private static Method contactMotion;
    private static final ClassValue<Optional<Method>> KINETIC_SPEED = new ClassValue<>() {
        @Override
        protected Optional<Method> computeValue(Class<?> type) {
            try {
                return Optional.of(type.getMethod("getSpeed"));
            } catch (NoSuchMethodException unavailable) {
                McFriend.LOGGER.warn("Cannot read Create kinetic speed from {}", type.getName());
                return Optional.empty();
            }
        }
    };

    private CreateTerrain() {}

    public static void register() {
        FriendModules.define("create", "true");
        FriendModules.define("create.warnings", "true");
        enabled = Platform.get().isModLoaded("create") && FriendModules.option("create", true);
        contraptionType = null;
        contactMotion = null;
        if (!enabled) return;
        Platform.get().events().serverStarted(server -> NEXT_WARNING.clear());
        try {
            contraptionType = Class.forName("com.simibubi.create.content.contraptions.AbstractContraptionEntity");
            contactMotion = contraptionType.getMethod("getContactPointMotion", Vec3.class);
        } catch (ReflectiveOperationException | LinkageError error) {
            McFriend.LOGGER.warn("Could not bind Create contraption movement", error);
        }
    }

    public static boolean partial(BlockState state) {
        if (!enabled) return false;
        return switch (state.getBlock().getDescriptionId()) {
            case "block.create.copycat_panel", "block.create.copycat_step",
                "block.create.shaft", "block.create.powered_shaft" -> true;
            default -> false;
        };
    }

    public static boolean dangerous(BlockGetter level, BlockPos pos, BlockState state) {
        if (!enabled) return false;
        switch (state.getBlock().getDescriptionId()) {
            case "block.create.mechanical_saw", "block.create.mechanical_drill":
                return turning(level.getBlockEntity(pos));
            case "block.create.crushing_wheel_controller":
                return state.getValues().entrySet().stream().anyMatch(property ->
                    property.getKey().getName().equals("valid") && Boolean.TRUE.equals(property.getValue()));
            default:
                BlockPos above = pos.above();
                return level.getBlockState(above).getBlock().getDescriptionId().equals("block.create.mechanical_press")
                    && turning(level.getBlockEntity(above));
        }
    }

    private static boolean turning(BlockEntity mechanism) {
        if (mechanism == null) return true;
        Method speed = KINETIC_SPEED.get(mechanism.getClass()).orElse(null);
        if (speed == null) return true;
        try {
            return ((Number) speed.invoke(mechanism)).doubleValue() != 0;
        } catch (ReflectiveOperationException | ClassCastException unavailable) {
            return true;
        }
    }

    public static boolean coversCenter(AABB part) {
        return part.maxX > 0.5 - BORYA_HALF_WIDTH && part.minX < 0.5 + BORYA_HALF_WIDTH
            && part.maxZ > 0.5 - BORYA_HALF_WIDTH && part.minZ < 0.5 + BORYA_HALF_WIDTH;
    }

    public static boolean clearStep(BlockGetter level, BlockPos from, BlockPos to,
                                    double floor, double height, double width) {
        if (!enabled) return true;
        Vec3 start = new Vec3(from.getX() + 0.5, floor, from.getZ() + 0.5);
        Vec3 finish = new Vec3(to.getX() + 0.5, floor, to.getZ() + 0.5);
        double half = width * 0.5 - EPSILON;
        BlockPos first = blockAt(Math.min(start.x, finish.x) - half,
            floor + EPSILON, Math.min(start.z, finish.z) - half);
        BlockPos last = blockAt(Math.max(start.x, finish.x) + half,
            floor + height - EPSILON, Math.max(start.z, finish.z) + half);
        for (BlockPos cell : BlockPos.betweenClosed(first, last)) {
            BlockState state = level.getBlockState(cell);
            if (!partial(state)) continue;
            VoxelShape shape = state.getCollisionShape(level, cell);
            for (AABB part : shape.toAabbs()) {
                AABB world = part.move(cell.getX(), cell.getY(), cell.getZ());
                if (world.maxY <= floor + EPSILON || world.minY >= floor + height - EPSILON) continue;
                AABB expanded = new AABB(world.minX - half, floor - 1, world.minZ - half,
                    world.maxX + half, floor + 1, world.maxZ + half);
                if (expanded.contains(start) || expanded.contains(finish) || expanded.clip(start, finish).isPresent()) return false;
            }
        }
        return true;
    }

    private static BlockPos blockAt(double x, double y, double z) {
        return new BlockPos((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z));
    }

    public static boolean blockedNow(BoryaEntity who, BlockPos to) {
        if (!enabled) return false;
        Level level = who.level();
        Vec3 destination = Vec3.atBottomCenterOf(to);
        Vec3 start = who.position();
        int samples = Math.max(1, (int) Math.ceil(start.distanceTo(destination) * 2));
        for (int step = 1; step <= samples; ++step) {
            Vec3 point = start.lerp(destination, (double) step / samples);
            BlockPos body = BlockPos.containing(point.x, point.y + 0.1, point.z);
            if (dangerous(level, body, level.getBlockState(body))
                    || dangerous(level, body.above(), level.getBlockState(body.above()))) return true;
        }
        if (contactMotion == null) return false;
        AABB path = who.getBoundingBox().expandTowards(destination.subtract(start)).inflate(0.15);
        for (Entity platform : level.getEntities(who, path,
                candidate -> candidate.isAlive() && contraptionType.isInstance(candidate))) {
            if (moving(platform, start) || moving(platform, destination)) return true;
        }
        return false;
    }

    private static boolean moving(Entity platform, Vec3 point) {
        try {
            return contactMotion.invoke(platform, point) instanceof Vec3 motion && motion.lengthSqr() > 1.0E-6;
        } catch (ReflectiveOperationException | LinkageError error) {
            McFriend.LOGGER.warn("Could not read the movement of a Create contraption", error);
            contactMotion = null;
            return true;
        }
    }

    public static void warn(BoryaEntity who) {
        if (!FriendModules.option("create.warnings", true) || who.bubble().say()) return;
        long now = who.level().getGameTime();
        if (now >= NEXT_WARNING.getOrDefault(who, 0L)
                && Remark.say2(who, McFriend.id("create_moving"), null)) {
            NEXT_WARNING.put(who, now + 240);
        }
    }
}
