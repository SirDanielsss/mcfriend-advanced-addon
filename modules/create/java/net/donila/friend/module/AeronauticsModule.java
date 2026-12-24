package net.donila.friend.module;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Create Aeronautics / Sable: Borya recognises airships and other sub-level vessels and can sit on
 * a free Create seat on board when the player says "поехали со мной", then stand up on request.
 *
 * <p>Sable ships are not Create contraption entities: their blocks live in a {@code SubLevel} plot and
 * the ship is moved by a {@code Pose3d}. Borya is kept seated by transforming the saved local seat
 * position through the current ship pose every tick. Reflection keeps this module compilable without
 * Sable or Create on the classpath; it stays inert when those mods are absent.
 */
public final class AeronauticsModule implements FriendModule {
    private static final String RIDE = "mcfriend.aeronautics.ship:";
    private static final String WALK = "mcfriend.aeronautics.walk:";
    private static final String SEAT = "mcfriend.aeronautics.seat:";
    private static final String OWNER = "mcfriend.aeronautics.owner:";
    private static final String TRIP = "mcfriend.aeronautics.trip:";
    private static final double SIT_HORIZONTAL = 2.25;
    private static final double SIT_VERTICAL = 1.5;
    /**
     * Create's SeatEntity puts a player at seat block bottom + SeatEntity height (0.35) + 0.0625
     * minus the player's vehicle attachment (0.6): B - 0.1875. Borya's own model is player-sized, so
     * use the same height instead of sitting at block-bottom + 0.0625 like on a full block.
     */
    private static final double SEAT_Y_OFFSET = 0.35 + 0.0625 - 0.6;
    private static final long SEAT_CACHE_MS = 5000L;
    private static final double SHIP_SEARCH_RADIUS = 24.0;
    private static final Map<UUID, Seats> CACHE = new HashMap<>();
    private static volatile boolean available;

    private static Class<?> poseType;
    private static Class<?> box3dType;
    private static Class<?> box3iType;
    private static Method getContainer;
    private static Method getAllSubLevels;
    private static Method getSubLevel;
    private static Method logicalPose;
    private static Method boundingBox;
    private static Method getPlot;
    private static Method isRemoved;
    private static Method getUniqueId;
    private static Method getEmbedded;
    private static Method getCenterBlock;
    private static Method plotBounds;
    private static Method getBlockState;
    private static Method posePosition;
    private static Method poseNormal;
    private static Method contains;
    private static Method boxMinX;
    private static Method boxMinY;
    private static Method boxMinZ;
    private static Method boxMaxX;
    private static Method boxMaxY;
    private static Method boxMaxZ;
    private static Method iMinX;
    private static Method iMinY;
    private static Method iMinZ;
    private static Method iMaxX;
    private static Method iMaxY;
    private static Method iMaxZ;
    private static Class<?> seatBlockType;

    public static void register() {
        FriendModules.define("aeronautics", "true");
        FriendModules.define("aeronautics.boardDistance", "24");
        FriendModules.register("aeronautics", "sable", AeronauticsModule::new);
    }

    public static boolean isAvailable() {
        return available && FriendModules.enabled("aeronautics");
    }

    public record Offer(boolean may, String why) {}

    private record Seats(List<BlockPos> positions, long expires) {}

    @Override
    public String id() {
        return "aeronautics";
    }

    @Override
    public void init() {
        try {
            Class<?> containerType = Class.forName("dev.ryanhcode.sable.api.sublevel.SubLevelContainer");
            Class<?> subLevelType = Class.forName("dev.ryanhcode.sable.sublevel.SubLevel");
            poseType = Class.forName("dev.ryanhcode.sable.companion.math.Pose3dc");
            box3dType = Class.forName("dev.ryanhcode.sable.companion.math.BoundingBox3dc");
            box3iType = Class.forName("dev.ryanhcode.sable.companion.math.BoundingBox3ic");
            Class<?> plotType = Class.forName("dev.ryanhcode.sable.sublevel.plot.LevelPlot");
            Class<?> embeddedType = Class.forName("dev.ryanhcode.sable.sublevel.plot.EmbeddedPlotLevelAccessor");
            getContainer = containerType.getMethod("getContainer", ServerLevel.class);
            getAllSubLevels = containerType.getMethod("getAllSubLevels");
            getSubLevel = containerType.getMethod("getSubLevel", UUID.class);
            logicalPose = subLevelType.getMethod("logicalPose");
            boundingBox = subLevelType.getMethod("boundingBox");
            getPlot = subLevelType.getMethod("getPlot");
            isRemoved = subLevelType.getMethod("isRemoved");
            getUniqueId = subLevelType.getMethod("getUniqueId");
            getEmbedded = plotType.getMethod("getEmbeddedLevelAccessor");
            getCenterBlock = plotType.getMethod("getCenterBlock");
            plotBounds = plotType.getMethod("getBoundingBox");
            getBlockState = embeddedType.getMethod("getBlockState", BlockPos.class);
            posePosition = poseType.getMethod("transformPosition", Vec3.class);
            poseNormal = poseType.getMethod("transformNormal", Vec3.class);
            contains = box3dType.getMethod("contains", double.class, double.class, double.class);
            boxMinX = box3dType.getMethod("minX");
            boxMinY = box3dType.getMethod("minY");
            boxMinZ = box3dType.getMethod("minZ");
            boxMaxX = box3dType.getMethod("maxX");
            boxMaxY = box3dType.getMethod("maxY");
            boxMaxZ = box3dType.getMethod("maxZ");
            iMinX = box3iType.getMethod("minX");
            iMinY = box3iType.getMethod("minY");
            iMinZ = box3iType.getMethod("minZ");
            iMaxX = box3iType.getMethod("maxX");
            iMaxY = box3iType.getMethod("maxY");
            iMaxZ = box3iType.getMethod("maxZ");
            seatBlockType = Class.forName("com.simibubi.create.content.contraptions.actors.seat.SeatBlock");
            available = true;
        } catch (ReflectiveOperationException | LinkageError error) {
            available = false;
            McFriend.LOGGER.warn("Could not bind Sable ship hooks for Create Aeronautics", error);
        }
    }

    @Override
    public void serverStarted() {
        CACHE.clear();
    }

    /** Is Borya currently attached to a ship seat? */
    public static boolean riding(net.minecraft.world.entity.Entity entity) {
        if (entity == null) return false;
        for (String tag : entity.getTags()) {
            if (tag.startsWith(RIDE)) return true;
        }
        return false;
    }

    /** Is Borya walking to a ship seat, not seated yet? */
    public static boolean walking(net.minecraft.world.entity.Entity entity) {
        if (entity == null) return false;
        for (String tag : entity.getTags()) {
            if (tag.startsWith(WALK)) return true;
        }
        return false;
    }

    /** Wheel/LLM entry: is there a ship nearby and can Borya board it? */
    public static Offer offer(BoryaEntity borya, ServerPlayer player) {
        if (!isAvailable() || borya.perished() || riding(borya)) return null;
        if (!(borya.level() instanceof ServerLevel level) || player.level() != level) return null;
        Found found = findSeat(level, player);
        if (found == null) return null;
        String why = "";
        if (borya.isSleeping()) {
            why = "Боря спит";
        } else if (borya.inFaint()) {
            why = "Боря в обмороке";
        } else if (!borya.isAlive()) {
            why = "Боря не в себе";
        } else if (borya.distanceToSqr(found.seatWorld) > maxBoardDistanceSqr()) {
            why = "Боря далеко";
        }
        return new Offer(why.isEmpty(), why);
    }

    /** Sit Borya on the nearest free seat of the player's ship, walking there first. */
    public static boolean board(BoryaEntity borya, ServerPlayer player) {
        if (!isAvailable() || riding(borya) || borya.perished()) return false;
        if (!(borya.level() instanceof ServerLevel level) || player.level() != level) return false;
        if (borya.isSleeping() || borya.inFaint() || !borya.isAlive()) return false;
        Found found = findSeat(level, player);
        if (found == null) {
            McFriend.LOGGER.info("Боря: не нашёл рядом корабль со свободным сиденьем (игрок {})", player.blockPosition().toShortString());
            return false;
        }
        double toSeat = Math.sqrt(borya.distanceToSqr(found.seatWorld));
        if (toSeat * toSeat > maxBoardDistanceSqr()) {
            McFriend.LOGGER.info("Боря: до сиденья {} бл — далеко (Боря {}, сиденье {})", Math.round(toSeat * 10.0) / 10.0, borya.blockPosition().toShortString(), found.seatWorld);
            return false;
        }
        if (closeToSeat(borya, found.seatWorld)) {
            if (borya.getVehicle() != null) borya.stopRiding();
            borya.stop();
            borya.getNavigation().stop();
            mount(borya, found.uuid, found.pose, found.seat, found.seatWorld, player);
            return true;
        }
        DeckSpot spot = deckSpot(found.sub, found.pose, found.seat);
        if (borya.getVehicle() != null) borya.stopRiding();
        borya.getNavigation().stop();
        clearTags(borya);
        BlockPos seat = found.seat;
        borya.addTag(WALK + found.uuid);
        borya.addTag(SEAT + seat.getX() + ":" + seat.getY() + ":" + seat.getZ());
        borya.addTag(OWNER + player.getUUID());
        boolean sent = borya.sendTo(spot.worldCell, player);
        if (!sent) {
            clearTags(borya);
            McFriend.LOGGER.info("Боря: не смог пойти к кораблю {} в {}", found.uuid, seat.toShortString());
            return false;
        }
        borya.addTag(TRIP + borya.trip());
        borya.answer2(McFriend.id("create_ship_board"), player);
        McFriend.LOGGER.info(
            "Боря: иду к сиденью корабля {} в {} (цель {}, мир {})",
            new Object[]{found.uuid, seat.toShortString(), spot.worldCell.toShortString(), found.seatWorld}
        );
        return true;
    }

    private static boolean closeToSeat(BoryaEntity borya, Vec3 seatWorld) {
        double dx = borya.getX() - seatWorld.x;
        double dz = borya.getZ() - seatWorld.z;
        return dx * dx + dz * dz <= SIT_HORIZONTAL * SIT_HORIZONTAL && Math.abs(borya.getY() - seatWorld.y) <= SIT_VERTICAL;
    }

    private static void mount(BoryaEntity borya, UUID uuid, Object pose, BlockPos seat, Vec3 seatWorld, ServerPlayer player) {
        sit(borya, uuid, pose, seat, seatWorld, player != null ? player : null, true, "сажусь на корабль");
    }

    private static void sit(
            BoryaEntity borya, UUID uuid, Object pose, BlockPos seat, Vec3 seatWorld, ServerPlayer player, boolean announce, String why) {
        clearTags(borya);
        if (borya.getVehicle() != null) borya.stopRiding();
        borya.addTag(RIDE + uuid);
        borya.addTag(SEAT + seat.getX() + ":" + seat.getY() + ":" + seat.getZ());
        borya.setNoGravity(true);
        borya.noPhysics = true;
        seatAt(borya, pose, seat);
        borya.setPose(Pose.SITTING);
        if (announce && player != null) borya.answer2(McFriend.id("create_ship_board"), player);
        McFriend.LOGGER.info("Боря: {} {} в {} (мир {})", why, uuid, seat.toShortString(), seatWorld);
    }

    /** A Create seat block captured Borya as a vanilla passenger; take him over so he follows the moving ship. */
    private static boolean adoptSeat(BoryaEntity borya) {
        Entity vehicle = borya.getVehicle();
        if (vehicle == null || !isCreateSeat(vehicle) || !(borya.level() instanceof ServerLevel level)) return false;
        Found found = findSeatNear(level, borya.position(), 6.0);
        if (found == null) return false;
        Object pose = pose(found.sub);
        if (pose == null) return false;
        borya.stopRiding();
        clearTags(borya);
        borya.stop();
        borya.getNavigation().stop();
        sit(borya, found.uuid, pose, found.seat, found.seatWorld, null, false, "сел на сиденье корабля");
        return true;
    }

    private static boolean isCreateSeat(Entity entity) {
        if (entity == null) return false;
        var id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        if (id != null && "create".equals(id.getNamespace()) && "seat".equals(id.getPath())) return true;
        return entity.getClass().getName().equals("com.simibubi.create.content.contraptions.actors.seat.SeatEntity");
    }

    /** Stand Borya up from the ship seat, leaving him standing on the ship deck. */
    public static boolean leave(BoryaEntity borya, ServerPlayer player) {
        if (!riding(borya)) {
            if (!walking(borya)) return false;
            clearTags(borya);
            if (borya.getVehicle() != null) borya.stopRiding();
            borya.stop();
            borya.getNavigation().stop();
            if (player != null) borya.answer2(McFriend.id("create_ship_leave"), player);
            McFriend.LOGGER.info("Боря: отменяю посадку на корабль");
            return true;
        }
        ShipTag tag = readTag(borya);
        Vec3 stood = null;
        if (tag != null && borya.level() instanceof ServerLevel level) {
            Object sub = findSubLevel(level, tag.uuid);
            if (sub != null) {
                Object pose = pose(sub);
                if (pose != null) {
                    stood = standWorld(sub, pose, tag.seat);
                    borya.setPos(stood.x, stood.y, stood.z);
                    borya.xo = stood.x;
                    borya.yo = stood.y;
                    borya.zo = stood.z;
                    borya.setOnGround(true);
                    faceShip(borya, pose);
                }
            }
        }
        clearTags(borya);
        if (borya.getVehicle() != null) borya.stopRiding();
        borya.stop();
        borya.getNavigation().stop();
        borya.setNoGravity(false);
        borya.noPhysics = false;
        borya.setPose(Pose.STANDING);
        borya.setDeltaMovement(Vec3.ZERO);
        borya.resetFallDistance();
        if (player != null) borya.answer2(McFriend.id("create_ship_leave"), player);
        McFriend.LOGGER.info("Боря: встаю с сиденья корабля (мир {})", stood);
        return true;
    }

    /**
     * Find a deck spot next to the seat to stand on. Leaving Borya right above the seat block would
     * make Create's seat logic sit him down again as soon as he touches it.
     */
    private record DeckSpot(BlockPos local, Vec3 worldFeet, BlockPos worldCell) {}

    private static DeckSpot deckSpot(Object sub, Object pose, BlockPos seat) {
        try {
            Object plot = getPlot.invoke(sub);
            Object embedded = plot == null ? null : getEmbedded.invoke(plot);
            Object centerObject = plot == null ? null : getCenterBlock.invoke(plot);
            if (embedded != null && centerObject instanceof BlockPos center) {
                int[][] offsets = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}, {2, 0}, {-2, 0}, {0, 2}, {0, -2}};
                for (int[] d : offsets) {
                    BlockPos spot = seat.offset(d[0], 0, d[1]);
                    BlockPos local = spot.subtract(center);
                    BlockState here = (BlockState) getBlockState.invoke(embedded, local);
                    BlockState above = (BlockState) getBlockState.invoke(embedded, local.above());
                    BlockState below = (BlockState) getBlockState.invoke(embedded, local.below());
                    if (here == null || above == null || below == null) continue;
                    boolean seatBelow = seatBlockType != null && seatBlockType.isInstance(below.getBlock());
                    if (here.isAir() && above.isAir() && !below.isAir() && !seatBelow) {
                        Vec3 feet = transform(pose, new Vec3(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5));
                        Vec3 middle = transform(pose, new Vec3(spot.getX() + 0.5, spot.getY() + 0.5, spot.getZ() + 0.5));
                        return new DeckSpot(spot.immutable(), feet, BlockPos.containing(middle));
                    }
                }
            }
        } catch (ReflectiveOperationException | RuntimeException trouble) {
            McFriend.LOGGER.warn("Боря: не удалось найти место рядом с сиденьем: {}", trouble.toString());
        }
        Vec3 feet = transform(pose, new Vec3(seat.getX() + 1.5, seat.getY() + 0.0625, seat.getZ() + 0.5));
        Vec3 middle = transform(pose, new Vec3(seat.getX() + 1.5, seat.getY() + 0.5, seat.getZ() + 0.5));
        return new DeckSpot(seat.offset(1, 0, 0), feet, BlockPos.containing(middle));
    }

    private static Vec3 standWorld(Object sub, Object pose, BlockPos seat) {
        return deckSpot(sub, pose, seat).worldFeet;
    }

    @Override
    public void tick(BoryaEntity borya) {
        if (!isAvailable()) return;
        if (!riding(borya)) {
            if (walking(borya)) {
                tickWalk(borya);
            } else {
                adoptSeat(borya);
            }
            return;
        }
        ShipTag tag = readTag(borya);
        if (tag == null || !(borya.level() instanceof ServerLevel level)) {
            clearTags(borya);
            release(borya);
            return;
        }
        Object sub = findSubLevel(level, tag.uuid);
        Object pose = sub == null ? null : pose(sub);
        if (pose == null) {
            clearTags(borya);
            borya.stop();
            release(borya);
            return;
        }
        if (!stillSeat(sub, tag.seat)) {
            McFriend.LOGGER.info("Боря: сиденье на корабле сломано — встаю");
            leave(borya, null);
            return;
        }
        seatAt(borya, pose, tag.seat);
        if (!borya.hasPose(Pose.SITTING)) borya.setPose(Pose.SITTING);
        if (!borya.isNoGravity()) borya.setNoGravity(true);
        borya.noPhysics = true;
        borya.setDeltaMovement(Vec3.ZERO);
        borya.getNavigation().stop();
        borya.resetFallDistance();
    }

    private void tickWalk(BoryaEntity borya) {
        if (borya.perished() || borya.isSleeping() || borya.inFaint() || !borya.isAlive()) {
            clearTags(borya);
            borya.stop();
            return;
        }
        ShipTag tag = readTag(borya);
        if (tag == null || !(borya.level() instanceof ServerLevel level)) {
            clearTags(borya);
            return;
        }
        if (borya.getVehicle() != null) {
            if (isCreateSeat(borya.getVehicle())) {
                adoptSeat(borya);
                return;
            }
            clearTags(borya);
            borya.stop();
            McFriend.LOGGER.info("Боря: посадка на корабль отменена — я на транспорте");
            return;
        }
        Object sub = findSubLevel(level, tag.uuid);
        Object pose = sub == null ? null : pose(sub);
        if (pose == null) {
            clearTags(borya);
            borya.stop();
            release(borya);
            McFriend.LOGGER.info("Боря: корабль исчез — посадка отменена");
            return;
        }
        Vec3 seatWorld = transform(pose, seatRest(tag.seat));
        if (closeToSeat(borya, seatWorld)) {
            clearTags(borya);
            borya.stop();
            borya.getNavigation().stop();
            mount(borya, tag.uuid, pose, tag.seat, seatWorld, owner(level, borya));
            return;
        }
        DeckSpot spot = deckSpot(sub, pose, tag.seat);
        int trip = readTrip(borya);
        if (trip >= 0 && borya.trip() != trip) {
            BlockPos goal = borya.goalsMove();
            boolean sameOrder = goal == null || goal.distSqr(spot.worldCell) <= 16.0;
            if (!sameOrder) {
                clearTags(borya);
                McFriend.LOGGER.info("Боря: отменил посадку на корабль — новая команда");
                return;
            }
            // Route finished or an idle task called stop() — keep boarding, just refresh the ticket.
            removePrefix(borya, TRIP);
            borya.addTag(TRIP + borya.trip());
        }
        if (borya.tickCount % 10 == 0) {
            BlockPos target = spot.worldCell;
            BlockPos goal = borya.goalsMove();
            if (goal == null || goal.distSqr(target) > 4.0) {
                ServerPlayer player = owner(level, borya);
                if (player == null) {
                    clearTags(borya);
                    borya.stop();
                    McFriend.LOGGER.info("Боря: хозяин корабля пропал — посадка отменена");
                    return;
                }
                removePrefix(borya, TRIP);
                boolean sent = borya.sendTo(target, player);
                if (!sent) {
                    clearTags(borya);
                    return;
                }
                borya.addTag(TRIP + borya.trip());
            }
        }
    }

    private static ServerPlayer owner(ServerLevel level, BoryaEntity borya) {
        UUID id = readOwner(borya);
        if (id == null || level.getServer() == null) return null;
        return level.getServer().getPlayerList().getPlayer(id);
    }

    private static int readTrip(BoryaEntity borya) {
        for (String tag : borya.getTags()) {
            if (tag.startsWith(TRIP)) {
                try {
                    return Integer.parseInt(tag.substring(TRIP.length()));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return -1;
    }

    private static UUID readOwner(BoryaEntity borya) {
        for (String tag : borya.getTags()) {
            if (tag.startsWith(OWNER)) {
                try {
                    return UUID.fromString(tag.substring(OWNER.length()));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        return null;
    }

    private static void removePrefix(BoryaEntity borya, String prefix) {
        for (String tag : new ArrayList<>(borya.getTags())) {
            if (tag.startsWith(prefix)) borya.removeTag(tag);
        }
    }

    private static double maxBoardDistanceSqr() {
        double d = FriendModules.integer("aeronautics.boardDistance", 3, 64);
        return d * d;
    }

    private static void seatAt(BoryaEntity borya, Object pose, BlockPos seat) {
        Vec3 where = transform(pose, seatRest(seat));
        borya.setPos(where.x, where.y, where.z);
        borya.xo = where.x;
        borya.yo = where.y;
        borya.zo = where.z;
        borya.setOnGround(true);
        borya.resetFallDistance();
        faceShip(borya, pose);
    }

    /** Position of the seat block in Sable's plot coordinates: bottom centre of the block, raised by {@code yOffset}. */
    private static Vec3 seatVec(BlockPos seat, double yOffset) {
        return new Vec3(seat.getX() + 0.5, seat.getY() + yOffset, seat.getZ() + 0.5);
    }

    /** Rider height matching a player sitting on Create's SeatEntity. */
    private static Vec3 seatRest(BlockPos seat) {
        return seatVec(seat, SEAT_Y_OFFSET);
    }

    private static boolean stillSeat(Object sub, BlockPos seat) {
        try {
            Object plot = getPlot.invoke(sub);
            Object embedded = plot == null ? null : getEmbedded.invoke(plot);
            Object centerObject = plot == null ? null : getCenterBlock.invoke(plot);
            if (embedded == null || !(centerObject instanceof BlockPos center) || seatBlockType == null) return true;
            BlockState state = (BlockState) getBlockState.invoke(embedded, seat.subtract(center));
            return state != null && seatBlockType.isInstance(state.getBlock());
        } catch (ReflectiveOperationException | RuntimeException trouble) {
            return true;
        }
    }

    private static void release(BoryaEntity borya) {
        borya.setNoGravity(false);
        borya.noPhysics = false;
        borya.setPose(Pose.STANDING);
        borya.setDeltaMovement(Vec3.ZERO);
        borya.resetFallDistance();
    }

    private static void faceShip(BoryaEntity borya, Object pose) {
        try {
            Object normal = poseNormal.invoke(pose, new Vec3(0.0, 0.0, 1.0));
            if (normal instanceof Vec3 forward) {
                float yaw = (float) (Math.atan2(-forward.x, forward.z) * 180.0 / Math.PI);
                borya.setYRot(yaw);
                borya.yRotO = yaw;
                borya.setYBodyRot(yaw);
                borya.yBodyRotO = yaw;
                borya.setYHeadRot(yaw);
                borya.yHeadRotO = yaw;
                borya.setXRot(0.0F);
                borya.xRotO = 0.0F;
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // Orientation is cosmetic; keep the old one if the pose is unavailable.
        }
    }

    private record Found(UUID uuid, Object sub, Object pose, BlockPos seat, Vec3 seatWorld) {}

    private static Found findSeat(ServerLevel level, ServerPlayer player) {
        return findSeat(level, player.position(), player.getY() + player.getBbHeight() * 0.5, SHIP_SEARCH_RADIUS, true);
    }

    private static Found findSeatNear(ServerLevel level, Vec3 at, double radius) {
        return findSeat(level, at, at.y, radius, false);
    }

    private static Found findSeat(ServerLevel level, Vec3 at, double pointY, double radius, boolean skipPlayersSeat) {
        try {
            Object container = getContainer.invoke(null, level);
            if (container == null) return null;
            Object chosen = null;
            double best = Double.MAX_VALUE;
            Iterable<?> all = (Iterable<?>) getAllSubLevels.invoke(container);
            for (Object sub : all) {
                if (removed(sub)) continue;
                Object box = boundingBox.invoke(sub);
                if (box == null) continue;
                double px = at.x;
                double py = pointY;
                double pz = at.z;
                double distance;
                if (Boolean.TRUE.equals(contains.invoke(box, px, py, pz))) {
                    distance = 0.0;
                } else {
                    double dx = clampDistance(box, boxMinX, boxMaxX, px);
                    double dy = clampDistance(box, boxMinY, boxMaxY, py);
                    double dz = clampDistance(box, boxMinZ, boxMaxZ, pz);
                    distance = dx * dx + dy * dy + dz * dz;
                }
                if (distance < best && distance <= radius * radius) {
                    best = distance;
                    chosen = sub;
                }
            }
            if (chosen == null) return null;
            Object pose = pose(chosen);
            if (pose == null) return null;
            UUID uuid = (UUID) getUniqueId.invoke(chosen);
            List<BlockPos> seats = seats(chosen);
            if (seats.isEmpty()) return null;
            BlockPos pick = null;
            BlockPos fallback = null;
            double nearest = Double.MAX_VALUE;
            double nearestAny = Double.MAX_VALUE;
            for (BlockPos seat : seats) {
                Vec3 world = transform(pose, seatRest(seat));
                double horizontal = Math.hypot(world.x - at.x, world.z - at.z);
                double vertical = Math.abs(world.y - at.y);
                double score = horizontal + vertical * 0.25;
                if (score < nearestAny) {
                    nearestAny = score;
                    fallback = seat;
                }
                boolean playersSeat = skipPlayersSeat && horizontal < 0.75 && vertical < 1.5;
                if (!playersSeat && score < nearest) {
                    nearest = score;
                    pick = seat;
                }
            }
            if (pick == null) pick = fallback;
            if (pick == null) return null;
            Vec3 seatWorld = transform(pose, seatRest(pick));
            return new Found(uuid, chosen, pose, pick.immutable(), seatWorld);
        } catch (ReflectiveOperationException | RuntimeException trouble) {
            McFriend.LOGGER.warn("Боря: не удалось найти сиденье на корабле: {}", trouble.toString());
            return null;
        }
    }

    private static double clampDistance(Object box, Method low, Method high, double value) throws ReflectiveOperationException {
        double lo = ((Number) low.invoke(box)).doubleValue();
        double hi = ((Number) high.invoke(box)).doubleValue();
        if (value < lo) return lo - value;
        if (value > hi) return value - hi;
        return 0.0;
    }

    private static List<BlockPos> seats(Object sub) throws ReflectiveOperationException {
        UUID uuid = (UUID) getUniqueId.invoke(sub);
        long now = System.currentTimeMillis();
        Seats cached = CACHE.get(uuid);
        if (cached != null && now < cached.expires) {
            return cached.positions;
        }
        Object plot = getPlot.invoke(sub);
        if (plot == null) return List.of();
        Object embedded = getEmbedded.invoke(plot);
        Object centerObject = getCenterBlock.invoke(plot);
        Object box = plotBounds.invoke(plot);
        if (embedded == null || !(centerObject instanceof BlockPos center) || box == null) return List.of();
        int minX = ((Number) iMinX.invoke(box)).intValue() - center.getX();
        int minY = ((Number) iMinY.invoke(box)).intValue() - center.getY();
        int minZ = ((Number) iMinZ.invoke(box)).intValue() - center.getZ();
        int maxX = ((Number) iMaxX.invoke(box)).intValue() - center.getX();
        int maxY = ((Number) iMaxY.invoke(box)).intValue() - center.getY();
        int maxZ = ((Number) iMaxZ.invoke(box)).intValue() - center.getZ();
        if (maxX < minX || maxY < minY || maxZ < minZ) return List.of();
        long volume = (long) (maxX - minX + 1) * (maxY - minY + 1) * (maxZ - minZ + 1);
        if (volume > 262_144L) {
            maxX = Math.min(maxX, minX + 63);
            maxY = Math.min(maxY, minY + 63);
            maxZ = Math.min(maxZ, minZ + 63);
        }
        List<BlockPos> found = new ArrayList<>();
        for (BlockPos local : BlockPos.betweenClosed(minX, minY, minZ, maxX, maxY, maxZ)) {
            BlockState state = (BlockState) getBlockState.invoke(embedded, local);
            if (state != null && seatBlockType != null && seatBlockType.isInstance(state.getBlock())) {
                found.add(local.offset(center).immutable());
            }
        }
        List<BlockPos> result = List.copyOf(found);
        CACHE.put(uuid, new Seats(result, now + SEAT_CACHE_MS));
        if (CACHE.size() > 64) CACHE.clear();
        return result;
    }

    private static Object findSubLevel(ServerLevel level, UUID uuid) {
        try {
            Object container = getContainer.invoke(null, level);
            Object sub = container == null ? null : getSubLevel.invoke(container, uuid);
            if (sub != null && removed(sub)) return null;
            return sub;
        } catch (ReflectiveOperationException | RuntimeException over) {
            McFriend.LOGGER.warn("Боря: не удалось найти корабль по UUID: {}", over.toString());
            return null;
        }
    }

    private static Object pose(Object sub) {
        try {
            return logicalPose.invoke(sub);
        } catch (ReflectiveOperationException | RuntimeException over) {
            McFriend.LOGGER.warn("Боря: не удалось прочитать положение корабля: {}", over.toString());
            return null;
        }
    }

    private static boolean removed(Object sub) throws ReflectiveOperationException {
        return Boolean.TRUE.equals(isRemoved.invoke(sub));
    }

    private static Vec3 transform(Object pose, Vec3 local) {
        try {
            Object out = posePosition.invoke(pose, local);
            return out instanceof Vec3 v ? v : local;
        } catch (ReflectiveOperationException | RuntimeException over) {
            return local;
        }
    }

    private record ShipTag(UUID uuid, BlockPos seat) {}

    private static ShipTag readTag(BoryaEntity borya) {
        UUID uuid = null;
        BlockPos seat = null;
        for (String tag : borya.getTags()) {
            if (tag.startsWith(RIDE) || tag.startsWith(WALK)) {
                String prefix = tag.startsWith(RIDE) ? RIDE : WALK;
                try {
                    uuid = UUID.fromString(tag.substring(prefix.length()));
                } catch (IllegalArgumentException ignored) {
                }
            } else if (tag.startsWith(SEAT)) {
                String[] bits = tag.substring(SEAT.length()).split(":");
                if (bits.length == 3) {
                    try {
                        seat = new BlockPos(Integer.parseInt(bits[0]), Integer.parseInt(bits[1]), Integer.parseInt(bits[2]));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }
        if (uuid == null || seat == null) return null;
        return new ShipTag(uuid, seat);
    }

    private static void clearTags(BoryaEntity borya) {
        for (String tag : new ArrayList<>(borya.getTags())) {
            if (tag.startsWith(RIDE) || tag.startsWith(WALK) || tag.startsWith(SEAT) || tag.startsWith(OWNER) || tag.startsWith(TRIP)) {
                borya.removeTag(tag);
            }
        }
    }
}
