package net.donila.friend.module.recovery;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.module.FriendModule;
import net.donila.friend.module.FriendModules;
import net.donila.friend.platform.Platform;
import net.donila.friend.skills.BoryaSkills;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

final class PlayerReviveModule implements FriendModule {
    static final String ID = "playerrevive";
    private static PlayerReviveModule active;

    private final Map<BoryaEntity, Companion> companions = new WeakHashMap<>();
    private final Map<UUID, Attempt> attempts = new java.util.HashMap<>();
    private Method getBleeding;
    private Method isBleeding;
    private Method helpers;
    private Method selfReviving;
    private Method revive;
    private boolean ready;

    @Override public String id() { return ID; }

    @Override
    public void init() {
        try {
            Class<?> server = Class.forName("team.creative.playerrevive.server.PlayerReviveServer");
            getBleeding = server.getMethod("getBleeding", Player.class);
            revive = server.getMethod("revive", Player.class);
            Class<?> bleeding = getBleeding.getReturnType();
            isBleeding = bleeding.getMethod("isBleeding");
            helpers = bleeding.getMethod("revivingPlayers");
            try {
                selfReviving = bleeding.getMethod("isSelfReviving");
            } catch (NoSuchMethodException absentOnForge1201) {
                selfReviving = null;
            }
            ready = true;
            active = this;
            Platform.get().events().serverStopped(serverStopped -> {
                companions.clear();
                attempts.clear();
            });
            Platform.get().events().playerDisconnect((player, game) -> attempts.remove(player.getUUID()));
        } catch (ReflectiveOperationException | LinkageError failure) {
            disable(failure);
        }
    }

    static boolean available() {
        return active != null && active.ready && FriendModules.option(ID + ".assist", true);
    }

    static boolean downed(Player player) {
        if (!(player instanceof ServerPlayer) || active == null || !active.ready) return false;
        try {
            Object status = active.getBleeding.invoke(null, player);
            return status != null && (boolean) active.isBleeding.invoke(status);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            active.disable(failure);
            return false;
        }
    }

    static BlockPos destination(BoryaEntity borya) {
        if (!available() || !(borya.level() instanceof ServerLevel level)) return null;
        Companion companion = active.companions.get(borya);
        if (companion == null) return null;
        Attempt attempt = active.attempts.get(companion.player());
        if (attempt == null || !attempt.borya.equals(borya.getUUID())
                || !(level.getPlayerByUUID(companion.player()) instanceof ServerPlayer player)) return null;
        if (attempt.walk) return player.blockPosition();
        return attempt.startedAt >= 0 ? borya.blockPosition() : null;
    }

    @Override
    public void tick(BoryaEntity borya) {
        if (!available() || !BoryaSkills.learned(BoryaSkills.FIRST_AID)
                || !(borya.level() instanceof ServerLevel level)) return;
        long now = level.getGameTime();
        if (borya.tasks().boatCompanion() instanceof ServerPlayer followed) {
            companions.put(borya, new Companion(followed.getUUID(), now));
        }
        Companion companion = companions.get(borya);
        if (companion == null) return;
        UUID id = companion.player();
        Attempt attempt = attempts.get(id);
        if (!(level.getPlayerByUUID(id) instanceof ServerPlayer player) || player.isSpectator()) {
            if (attempt != null && attempt.borya.equals(borya.getUUID())) attempts.remove(id);
            companions.remove(borya);
            return;
        }
        if (attempt != null && !attempt.borya.equals(borya.getUUID()) && now - attempt.lastSeen < 20) return;
        if (attempt == null && (now - companion.at() > 200 || borya.distanceToSqr(player) > 24 * 24)) return;
        try {
            Object status = getBleeding.invoke(null, player);
            if (player.isDeadOrDying() || status == null || !(boolean) isBleeding.invoke(status)) {
                attempts.remove(id);
                if (attempt != null && player.isDeadOrDying()) {
                    RecoveryModule.say(player, ID, "revive_failed");
                    RecoveryModule.note(borya, player, ID, "revive_failed");
                }
                return;
            }
            if (attempt == null || !attempt.borya.equals(borya.getUUID())) {
                attempt = new Attempt(borya.getUUID());
                attempts.put(id, attempt);
                RecoveryModule.say(player, ID, "revive_hold");
            }
            attempt.lastSeen = now;
            boolean threat = RecoveryModule.danger(borya, player.blockPosition());
            boolean human = !((List<?>) helpers.invoke(status)).isEmpty()
                || (selfReviving != null && (boolean) selfReviving.invoke(status));
            boolean able = RecoveryModule.able(borya) && borya.distanceToSqr(player) <= 24 * 24;
            double distance = borya.distanceToSqr(player);
            attempt.walk = !attempt.finished && !human && !threat && able
                && (distance > 9 || !borya.hasLineOfSight(player));
            if (threat && now >= attempt.callsAgain) {
                for (ServerPlayer nearby : level.players()) {
                    if (!nearby.isSpectator() && nearby.distanceToSqr(player) <= 24 * 24) {
                        RecoveryModule.say(nearby, ID, "revive_call");
                    }
                }
                attempt.callsAgain = now + 100;
            }
            if (attempt.finished || human || threat || !able || attempt.walk) {
                attempt.startedAt = -1;
                return;
            }
            if (attempt.startedAt < 0) {
                attempt.startedAt = now;
                RecoveryModule.say(player, ID, "revive_start");
                return;
            }
            int duration = FriendModules.integer(ID + ".durationTicks", 20, 600);
            if (now - attempt.startedAt < duration) return;
            attempt.finished = true;
            if (borya.getRandom().nextInt(100) < FriendModules.integer(ID + ".successChance", 0, 100)) {
                revive.invoke(null, player);
                if (!(boolean) isBleeding.invoke(getBleeding.invoke(null, player))) {
                    RecoveryModule.note(borya, player, ID, "revive_done");
                    RecoveryModule.say(player, ID, "revive_done");
                    attempts.remove(id);
                }
            }
        } catch (ReflectiveOperationException | RuntimeException failure) {
            disable(failure);
        }
    }

    private void disable(Throwable failure) {
        ready = false;
        companions.clear();
        attempts.clear();
        McFriend.LOGGER.warn("PlayerRevive integration is unavailable", failure);
    }

    private record Companion(UUID player, long at) {}

    private static final class Attempt {
        final UUID borya;
        long lastSeen;
        long startedAt = -1;
        long callsAgain;
        boolean walk;
        boolean finished;

        Attempt(UUID borya) {
            this.borya = borya;
        }
    }
}
