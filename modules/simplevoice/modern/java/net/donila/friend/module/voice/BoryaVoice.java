package net.donila.friend.module.voice;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.module.FriendModule;
import net.donila.friend.module.FriendModules;
import net.donila.friend.platform.Platform;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class BoryaVoice implements FriendModule {
    private static final String ID = "boryaVoice";
    private static final long SPEECH_PAUSE = TimeUnit.MILLISECONDS.toNanos(280);
    private static final long EXPIRY = TimeUnit.SECONDS.toNanos(2);
    private static final long REPLY_PAUSE = 20 * 12;
    private static volatile BoryaVoice active;
    private final Map<String, Playback> providers = new ConcurrentHashMap<>();
    private final Map<Speaker, Signal> signals = new ConcurrentHashMap<>();
    private final Map<BoryaEntity, Long> nextReply = new WeakHashMap<>();

    public static void register() {
        active = null;
        FriendModules.define(ID, "true");
        FriendModules.define(ID + ".provider", "auto");
        FriendModules.define(ID + ".reactions", "true");
        FriendModules.define(ID + ".playback", "true");
        FriendModules.define(ID + ".whispers", "true");
        if (Platform.get().isModLoaded("voicechat") || Platform.get().isModLoaded("plasmovoice")) {
            FriendModules.register(ID, null, BoryaVoice::new);
        }
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public void init() {
        active = this;
        Platform.get().events().serverTickEnd(server -> {
            if (server.getTickCount() % 20 == 0) {
                long time = System.nanoTime();
                signals.values().removeIf(signal -> time - signal.lastPacket() >= EXPIRY);
            }
        });
        Platform.get().events().serverStopped(server -> {
            signals.clear();
            nextReply.clear();
            providers.clear();
        });
    }

    public static boolean connect(String provider, Playback playback) {
        BoryaVoice module = active;
        if (module == null) return false;
        module.providers.put(provider, playback);
        return true;
    }

    public static void disconnect(String provider) {
        BoryaVoice module = active;
        if (module != null) {
            module.providers.remove(provider);
            module.signals.keySet().removeIf(speaker -> speaker.provider().equals(provider));
        }
    }

    public static void speaking(String provider, UUID speaker, boolean whisper) {
        BoryaVoice module = active;
        if (module == null || !module.providers.containsKey(provider)) return;
        long time = System.nanoTime();
        module.signals.put(new Speaker(provider, speaker), new Signal(time, whisper));
    }

    private String selectedProvider() {
        String configured = FriendModules.text(ID + ".provider", "auto").trim();
        if (!configured.equals("auto")) return configured;
        return providers.containsKey("voicechat") ? "voicechat" : "plasmovoice";
    }

    @Override
    public void tick(BoryaEntity borya) {
        if (borya.tickCount % 5 != 0 || !FriendModules.option(ID, true)
            || !FriendModules.option(ID + ".reactions", true) || !(borya.level() instanceof ServerLevel level)
            || !borya.isAlive() || borya.isSleeping() || borya.inFaint() || borya.fightHimNow() || borya.runsAwayNow()
            || borya.getTarget() != null || borya.bubble().say()) return;
        String provider = selectedProvider();
        Playback playback = providers.get(provider);
        if (playback == null) return;
        boolean hearWhispers = FriendModules.option(ID + ".whispers", true);
        long now = System.nanoTime();
        ServerPlayer speaker = null;
        Signal heard = null;
        double nearest = 144;
        for (ServerPlayer player : level.players()) {
            Signal signal = signals.get(new Speaker(provider, player.getUUID()));
            if (signal == null || now - signal.lastPacket() >= EXPIRY
                || (signal.whisper() && !hearWhispers) || !player.isAlive() || player.isSpectator()) continue;
            double distance = player.distanceToSqr(borya);
            if (distance >= nearest || signal.whisper() && distance > 16 || !borya.hasLineOfSight(player)) continue;
            speaker = player;
            heard = signal;
            nearest = distance;
        }
        if (speaker == null) return;
        borya.getLookControl().setLookAt(speaker, 30F, 30F);
        if (now - heard.lastPacket() < SPEECH_PAUSE || !FriendModules.option(ID + ".playback", true)
            || level.getGameTime() < nextReply.getOrDefault(borya, 0L)
            || !signals.remove(new Speaker(provider, speaker.getUUID()), heard)) return;
        nextReply.put(borya, level.getGameTime() + REPLY_PAUSE);
        playback.play(borya, heard.whisper() ? 4F : 12F, VoiceReply.samples(heard.whisper()));
    }

    @FunctionalInterface
    public interface Playback {
        void play(BoryaEntity borya, float distance, short[] samples);
    }

    private record Speaker(String provider, UUID id) {}
    private record Signal(long lastPacket, boolean whisper) {}
}
