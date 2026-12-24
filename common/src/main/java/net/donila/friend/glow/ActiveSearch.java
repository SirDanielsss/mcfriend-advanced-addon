package net.donila.friend.glow;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.okno.BoryaWindowServer;
import net.donila.friend.platform.Platform;
import net.donila.friend.talk.PlayerLanguage;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;

public final class ActiveSearch {
    private static final double FOUND_DISTANCE = 8.0;
    private static final int FOUND_TICKS = 50;
    private static final int GLOW_TICKS = 60;
    private static final Map<UUID, State> ACTIVE = new HashMap<>();
    private static final Set<UUID> PASSIVE = new HashSet<>();

    private ActiveSearch() {
    }

    public static void togglePassive(ServerPlayer player) {
        UUID id = player.getUUID();
        boolean on;
        if (PASSIVE.contains(id)) {
            PASSIVE.remove(id);
            on = false;
        } else {
            PASSIVE.add(id);
            on = true;
        }
        Platform.get().sendToPlayer(player, new TrackPayload(TrackPayload.PASSIVE));
        if (on) {
            sendPos(player);
        }
    }

    public static void toggle(ServerPlayer player) {
        if (ACTIVE.containsKey(player.getUUID())) {
            stop(player, false);
            return;
        }

        State state = new State();
        ACTIVE.put(player.getUUID(), state);
        BoryaEntity borya = BoryaWindowServer.whose(player);
        if (borya != null) {
            state.borya = borya.getUUID();
            glow(borya);
            state.greeted = true;
            BoryaQuips.glow(player, borya);
        }
        Platform.get().sendToPlayer(player, new TrackPayload(TrackPayload.SEARCH_ON));
        sendPos(player);
        tell(player, "Активный поиск включён");
    }

    public static void stop(ServerPlayer player, boolean found) {
        State state = ACTIVE.remove(player.getUUID());
        if (state == null) {
            return;
        }
        release(player, state.borya);
        Platform.get().sendToPlayer(player, new TrackPayload(found ? TrackPayload.SEARCH_FOUND : TrackPayload.SEARCH_OFF));
        tell(player, found ? "Боря найден" : "Активный поиск выключен");
    }

    public static void disconnect(ServerPlayer player) {
        PASSIVE.remove(player.getUUID());
        State state = ACTIVE.remove(player.getUUID());
        if (state != null) {
            release(player, state.borya);
        }
    }

    private static void sendPos(ServerPlayer player) {
        BoryaEntity borya = BoryaWindowServer.whose(player);
        if (borya != null && borya.level() == player.level()) {
            Platform.get().sendToPlayer(player, new TrackPayload(TrackPayload.POS, borya.getX(), borya.getY(), borya.getZ(), true));
        } else {
            Platform.get().sendToPlayer(player, new TrackPayload(TrackPayload.POS, 0.0, 0.0, 0.0, false));
        }
    }

    public static void tick(MinecraftServer server) {
        Iterator<Map.Entry<UUID, State>> entries = ACTIVE.entrySet().iterator();
        while (entries.hasNext()) {
            Map.Entry<UUID, State> entry = entries.next();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (player == null) {
                entries.remove();
                continue;
            }
            State state = entry.getValue();
            if (follow(player, state)) {
                entries.remove();
                release(player, state.borya);
                Platform.get().sendToPlayer(player, new TrackPayload(TrackPayload.SEARCH_FOUND));
                tell(player, "Боря найден");
            }
        }

        if (server.getTickCount() % 10 == 0 && (!ACTIVE.isEmpty() || !PASSIVE.isEmpty())) {
            Set<UUID> watchers = new HashSet<>(PASSIVE);
            watchers.addAll(ACTIVE.keySet());
            for (UUID id : watchers) {
                ServerPlayer player = server.getPlayerList().getPlayer(id);
                if (player == null) {
                    PASSIVE.remove(id);
                    continue;
                }
                sendPos(player);
            }
        }
    }

    private static boolean follow(ServerPlayer player, State state) {
        BoryaEntity borya = BoryaWindowServer.whose(player);
        UUID next = borya == null ? null : borya.getUUID();
        if (state.borya != null && !state.borya.equals(next)) {
            UUID previous = state.borya;
            state.borya = null;
            state.seen = 0;
            release(player, previous);
        }
        if (borya == null) {
            return false;
        }

        state.borya = next;
        glow(borya);
        if (!state.greeted) {
            state.greeted = true;
            BoryaQuips.glow(player, borya);
        }
        if (borya.level() == player.level() && spotted(player, borya)) {
            state.seen++;
            if (state.seen >= FOUND_TICKS) {
                BoryaQuips.found(borya);
                return true;
            }
            return false;
        }
        state.seen = 0;
        return false;
    }

    private static boolean spotted(ServerPlayer player, BoryaEntity borya) {
        return player.distanceTo(borya) <= FOUND_DISTANCE && player.hasLineOfSight(borya) && inView(player, borya);
    }

    private static boolean inView(ServerPlayer player, BoryaEntity borya) {
        Vec3 eyes = player.getEyePosition();
        Vec3 center = borya.getBoundingBox().getCenter();
        double dx = center.x - eyes.x;
        double dy = center.y - eyes.y;
        double dz = center.z - eyes.z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float yawTo = (float) Math.toDegrees(Mth.atan2(dz, dx)) - 90.0F;
        float yaw = Math.abs(Mth.wrapDegrees(yawTo - player.getYRot()));
        float pitchTo = (float) Math.toDegrees(Math.atan2(dy, horizontal));
        float pitch = Math.abs(Mth.wrapDegrees(pitchTo + player.getXRot()));
        return yaw <= 70.0F && pitch <= 50.0F;
    }

    private static void glow(BoryaEntity borya) {
        MobEffectInstance current = borya.getEffect(MobEffects.GLOWING);
        if (current == null || current.getDuration() < 30) {
            borya.addEffect(new MobEffectInstance(MobEffects.GLOWING, GLOW_TICKS, 0, false, true, true));
        }
    }

    private static void release(ServerPlayer player, UUID boryaId) {
        if (boryaId == null || stillTracked(boryaId)) {
            return;
        }
        for (BoryaEntity borya : player.serverLevel().getEntities(ModEntities.BORYA, b -> boryaId.equals(b.getUUID()))) {
            borya.removeEffect(MobEffects.GLOWING);
            return;
        }
    }

    private static boolean stillTracked(UUID boryaId) {
        for (State state : ACTIVE.values()) {
            if (boryaId.equals(state.borya)) {
                return true;
            }
        }
        return false;
    }

    /** Текст — русская строка-ключ: игрок видит её на своём языке. */
    private static void tell(ServerPlayer player, String text) {
        player.displayClientMessage(Component.literal(PlayerLanguage.tr(player, text)), true);
    }

    private static final class State {
        private UUID borya;
        private int seen;
        private boolean greeted;
    }
}
