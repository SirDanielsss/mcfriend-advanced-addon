package net.donila.friend.module.voice;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.module.FriendModules;
import su.plo.voice.api.addon.AddonInitializer;
import su.plo.voice.api.addon.InjectPlasmoVoice;
import su.plo.voice.api.addon.annotation.Addon;
import su.plo.voice.api.event.EventSubscribe;
import su.plo.voice.api.server.PlasmoVoiceServer;
import su.plo.voice.api.server.audio.line.ServerSourceLine;
import su.plo.voice.api.server.audio.provider.ArrayAudioFrameProvider;
import su.plo.voice.api.server.event.audio.capture.PlayerServerActivationEvent;

@Addon(id = "mcfriend-borya", name = "Borya", version = "1.0", authors = {"DoNila"})
public final class McFriendPlasmoVoice implements AddonInitializer {
    private static final String PROVIDER = "plasmovoice";

    @InjectPlasmoVoice
    private PlasmoVoiceServer voiceServer;

    private ServerSourceLine line;

    public static void load() {
        if (!FriendModules.enabled("boryaVoice")) return;
        try {
            PlasmoVoiceServer.getAddonsLoader().load(new McFriendPlasmoVoice());
        } catch (LinkageError | RuntimeException error) {
            McFriend.LOGGER.warn("Could not load Borya's Plasmo Voice adapter", error);
        }
    }

    @Override
    public void onAddonInitialize() {
        line = voiceServer.getSourceLineManager().createBuilder(this, "mcfriend_borya", "mcfriend.voice.borya",
            "plasmovoice:textures/icons/speaker_priority.png", 15).build();
        if (BoryaVoice.connect(PROVIDER, this::play)) McFriend.LOGGER.info("Borya Plasmo Voice adapter ready");
    }

    @Override
    public void onAddonShutdown() {
        BoryaVoice.disconnect(PROVIDER);
        line = null;
    }

    @EventSubscribe
    public void speaking(PlayerServerActivationEvent event) {
        String activation = event.getActivation().getName();
        if (!(activation.equals("proximity") || activation.equals("whisper"))
            || event.getPlayer().isVoiceDisabled() || event.getPlayer().isMicrophoneMuted()) return;
        BoryaVoice.speaking(PROVIDER, event.getPlayer().getInstance().getUuid(), activation.equals("whisper"));
    }

    private void play(BoryaEntity borya, float distance, short[] samples) {
        ServerSourceLine current = line;
        if (current == null) return;
        var entity = voiceServer.getMinecraftServer().getEntityByInstance(borya);
        var source = current.createEntitySource(entity, false);
        var frames = new ArrayAudioFrameProvider(voiceServer, false);
        try {
            var sender = source.createAudioSender(frames, (short) distance);
            frames.addSamples(samples);
            sender.onStop(() -> {
                frames.close();
                source.remove();
            });
            sender.start();
        } catch (RuntimeException error) {
            frames.close();
            source.remove();
            McFriend.LOGGER.warn("Could not play Borya's Plasmo Voice reply", error);
        }
    }
}
