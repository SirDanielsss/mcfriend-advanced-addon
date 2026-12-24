package net.donila.friend.module.pingwheel;

import java.lang.reflect.Method;
import java.util.Comparator;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.module.FriendModule;
import net.donila.friend.module.FriendModules;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Underground;
import net.donila.friend.wheel.Wheel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class PingWheelModule implements FriendModule {
    public static final String ID = "pingwheel";
    private static final Map<BoryaEntity, Intent> intents = new WeakHashMap<>();
    private static Method position;
    private static Method entityId;
    private static Method dimension;
    private static boolean incompatible;

    @Override public String id() { return ID; }
    @Override public void serverStarted() { intents.clear(); }

    public static void receive(ServerPlayer player, Object packet) {
        if (!FriendModules.enabled(ID) || !FriendModules.option(ID + ".commands", true)
                || !player.isAlive() || player.isSpectator() || incompatible) return;
        try {
            if (position == null) {
                entityId = packet.getClass().getMethod("entity");
                dimension = packet.getClass().getMethod("dimension");
                position = packet.getClass().getMethod("pos");
            }
            if ((int) dimension.invoke(packet) == player.level().dimension().location().hashCode()
                    && position.invoke(packet) instanceof Vec3 point) {
                respond(player, point, (UUID) entityId.invoke(packet));
            }
        } catch (ReflectiveOperationException | ClassCastException failure) {
            incompatible = true;
            McFriend.LOGGER.warn("Could not read the Ping Wheel packet. Commands are unavailable.", failure);
        }
    }

    private static void respond(ServerPlayer player, Vec3 point, UUID tracked) {
        int range = range();
        if (!Double.isFinite(point.x) || !Double.isFinite(point.y) || !Double.isFinite(point.z)
                || point.distanceToSqr(player.position()) > range * range) return;
        ServerLevel level = (ServerLevel) player.level();
        Entity entity = tracked == null ? null : level.getEntity(tracked);
        if (tracked != null && (!(entity instanceof LivingEntity) || !entity.isAlive()
                || entity instanceof BoryaEntity || entity.distanceToSqr(point) > 16)) return;
        BlockPos target = entity == null ? markedBlock(player, point) : entity.blockPosition();
        if (!level.hasChunkAt(target) || !level.getWorldBorder().isWithinBounds(target)) return;

        BoryaEntity borya = level.getEntitiesOfClass(BoryaEntity.class, player.getBoundingBox().inflate(range),
                who -> available(who, player) && who.distanceToSqr(point) <= range * range)
            .stream().min(Comparator.comparingDouble(who -> who.distanceToSqr(player))).orElse(null);
        if (borya == null) return;

        long now = level.getGameTime();
        Intent intent = intents.computeIfAbsent(borya, ignored -> new Intent());
        if (now < intent.nextPing) {
            if (now >= intent.nextGrumble && say(borya, "pingwheel_enough")) intent.nextGrumble = now + 200;
            return;
        }
        if (borya.ordered() || Wheel.waitAnswer(borya) || intent.ore != null || intent.hostile != null) return;
        intent.nextPing = now + 60;

        if (!level.getFluidState(target).isEmpty() || Terrain.painIn(level, target)) {
            say(borya, "pingwheel_refuse");
            return;
        }
        BlockPos footing = footing(borya, level, target);
        if (footing == null) {
            say(borya, "pingwheel_refuse");
            return;
        }
        if (entity == null && Underground.ore(level.getBlockState(target)) != null
                && FriendModules.option(ID + ".oreOffers", true)) {
            if (!borya.bubble().say() && Remark.say2(borya, McFriend.id("pingwheel_ore"), null)) {
                intent.ore = target;
                intent.player = player.getUUID();
                intent.expires = now + 400;
            }
            return;
        }
        if (entity instanceof Mob mob && Enemies.angry(mob) && borya.hasLineOfSight(mob)
                && FriendModules.option(ID + ".hostileMobs", true)) {
            intent.hostile = mob.getUUID();
            intent.expires = now + 200;
            say(borya, "pingwheel_ack");
            return;
        }
        walk(borya, player, footing, intent);
    }

    private static int range() {
        return FriendModules.integer(ID + ".range", 4, 48);
    }

    private static BlockPos markedBlock(ServerPlayer player, Vec3 point) {
        // Ping Wheel sends the block face intersection, which can fall in the adjacent block.
        Vec3 eyes = player.getEyePosition();
        Vec3 beyond = point.add(point.subtract(eyes).normalize().scale(0.05));
        BlockHitResult hit = player.level().clip(new ClipContext(eyes, beyond,
            ClipContext.Block.OUTLINE, ClipContext.Fluid.ANY, player));
        return hit.getType() == HitResult.Type.BLOCK && hit.getLocation().distanceToSqr(point) <= 0.04
            ? hit.getBlockPos() : BlockPos.containing(point);
    }

    private static boolean available(BoryaEntity borya, ServerPlayer player) {
        var home = borya.home().home();
        int distance = range();
        return player.level() == borya.level() && player.distanceToSqr(borya) <= distance * distance
            && (home == null || home.whose() == null || home.whose().equals(player.getUUID()))
            && borya.isAlive() && !borya.perished() && !borya.isSleeping() && !borya.inFaint()
            && borya.getTarget() == null && !borya.fightHimNow() && !borya.runsAwayNow()
            && !borya.isPassenger() && borya.tasks().withoutDoes();
    }

    private static BlockPos footing(BoryaEntity borya, ServerLevel level, BlockPos target) {
        if (safe(borya, level, target)) return target;
        if (safe(borya, level, target.above())) return target.above();
        BlockPos best = null;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos neighbor = target.relative(direction);
            if (safe(borya, level, neighbor)
                    && (best == null || neighbor.distSqr(borya.blockPosition()) < best.distSqr(borya.blockPosition()))) {
                best = neighbor;
            }
        }
        return best;
    }

    private static boolean safe(BoryaEntity borya, ServerLevel level, BlockPos cell) {
        return level.hasChunkAt(cell) && level.getWorldBorder().isWithinBounds(cell)
            && level.getFluidState(cell).isEmpty() && level.getFluidState(cell.below()).isEmpty()
            && !Terrain.painStands(level, cell) && Terrain.standable(level, cell, borya.getBbHeight());
    }

    private static void walk(BoryaEntity borya, ServerPlayer player, BlockPos destination, Intent intent) {
        if (!borya.sendTo(destination, player)) {
            say(borya, "pingwheel_refuse");
            return;
        }
        say(borya, "pingwheel_ack");
        intent.destination = destination;
        intent.trip = borya.trip();
        intent.arrivalDeadline = borya.level().getGameTime() + 400;
        intent.walker = player.getGameProfile().getName();
    }

    public static boolean hasOreOffer(BoryaEntity borya, ServerPlayer player) {
        Intent intent = intents.get(borya);
        return intent != null && intent.ore != null && player.getUUID().equals(intent.player)
            && borya.level().getGameTime() < intent.expires && available(borya, player);
    }

    public static void answerOre(BoryaEntity borya, ServerPlayer player, boolean accept) {
        if (!hasOreOffer(borya, player)) return;
        Intent intent = intents.get(borya);
        BlockPos ore = intent.ore;
        intent.ore = null;
        if (!accept || borya.ordered()) return;

        ServerLevel level = (ServerLevel) borya.level();
        BlockPos destination = level.hasChunkAt(ore) && Underground.ore(level.getBlockState(ore)) != null
            ? footing(borya, level, ore) : null;
        int distance = range();
        if (destination == null || borya.distanceToSqr(Vec3.atCenterOf(ore)) > distance * distance) {
            say(borya, "pingwheel_refuse");
        } else {
            walk(borya, player, destination, intent);
            if (destination.equals(intent.destination)) intent.oreToShow = ore;
        }
    }

    public static Mob hostileTarget(BoryaEntity borya) {
        Intent intent = intents.get(borya);
        if (intent == null || intent.hostile == null || borya.level().getGameTime() >= intent.expires
                || !(borya.level() instanceof ServerLevel level)) return null;
        return level.getEntity(intent.hostile) instanceof Mob mob && mob.isAlive() && Enemies.angry(mob)
                && borya.distanceToSqr(mob) <= 256 && borya.hasLineOfSight(mob) ? mob : null;
    }

    @Override
    public void tick(BoryaEntity borya) {
        Intent intent = intents.get(borya);
        if (intent == null) return;
        long now = borya.level().getGameTime();
        if (now >= intent.expires) {
            intent.ore = null;
            intent.hostile = null;
        }
        if (intent.destination == null) return;
        if (borya.trip() != intent.trip && borya.goalsMove() != null) {
            intent.destination = null;
            intent.oreToShow = null;
            return;
        }
        if (borya.distanceToSqr(Vec3.atBottomCenterOf(intent.destination)) <= 2.25) {
            if (intent.oreToShow != null && borya.level().hasChunkAt(intent.oreToShow)) {
                var ore = Underground.ore(borya.level().getBlockState(intent.oreToShow));
                if (ore != null) borya.pickaxe().show(borya, intent.oreToShow, ore);
            }
            if (FriendModules.option(ID + ".diary", true)) {
                borya.diary().write(now, "показали место", intent.walker + " показал мне место", "", 1, "Дорога");
            }
        } else if (now >= intent.arrivalDeadline || borya.goalsMove() == null) {
            if (borya.trip() == intent.trip) borya.stop();
            say(borya, "pingwheel_refuse");
        } else if (borya.trip() == intent.trip) {
            return;
        }
        intent.destination = null;
        intent.oreToShow = null;
    }

    private static boolean say(BoryaEntity borya, String key) {
        return FriendModules.option(ID + ".remarks", true) && !borya.bubble().say()
            && Remark.say2(borya, McFriend.id(key), null);
    }

    private static final class Intent {
        long nextPing;
        long nextGrumble;
        long expires;
        UUID player;
        BlockPos ore;
        UUID hostile;
        BlockPos destination;
        BlockPos oreToShow;
        long arrivalDeadline;
        int trip;
        String walker;
    }
}
