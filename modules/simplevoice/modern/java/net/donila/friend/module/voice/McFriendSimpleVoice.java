package net.donila.friend.module.voice;

import java.util.UUID;
import de.maxhenkel.voicechat.api.ForgeVoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatServerApi;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.MicrophonePacketEvent;
import de.maxhenkel.voicechat.api.events.VoicechatServerStartedEvent;
import de.maxhenkel.voicechat.api.events.VoicechatServerStoppedEvent;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;

@ForgeVoicechatPlugin
public final class McFriendSimpleVoice implements VoicechatPlugin {
    private static final String PROVIDER = "voicechat";
    private static final String CATEGORY = "mcfriend_borya";
    private volatile VoicechatServerApi voiceApi;

    @Override
    public String getPluginId() {
        return "mcfriend";
    }

    @Override
    public void registerEvents(EventRegistration registration) {
        registration.registerEvent(VoicechatServerStartedEvent.class, this::started);
        registration.registerEvent(VoicechatServerStoppedEvent.class, this::stopped);
        registration.registerEvent(MicrophonePacketEvent.class, this::speaking);
    }

    private void started(VoicechatServerStartedEvent event) {
        VoicechatServerApi api = event.getVoicechat();
        this.voiceApi = api;
        VoiceSpeech.start(api);
        if (!BoryaVoice.connect(PROVIDER, (borya, distance, samples) -> play(api, borya, distance, samples))) return;
        api.registerVolumeCategory(api.volumeCategoryBuilder().setId(CATEGORY).setName("Borya")
            .setDescription("Borya's voice").build());
        McFriend.LOGGER.info("Borya Simple Voice Chat adapter ready");
    }

    private void stopped(VoicechatServerStoppedEvent event) {
        this.voiceApi = null;
        BoryaVoice.disconnect(PROVIDER);
        VoiceSpeech.stop();
    }

    private void speaking(MicrophonePacketEvent event) {
        var connection = event.getSenderConnection();
        if (connection == null || connection.isInGroup() || connection.isDisabled() || event.isCancelled()) return;
        BoryaVoice.speaking(PROVIDER, connection.getPlayer().getUuid(), event.getPacket().isWhispering());
        VoiceSpeech.heard(this.voiceApi, connection.getPlayer().getUuid(), event.getPacket());
    }

    private static void play(VoicechatServerApi api, BoryaEntity borya, float distance, short[] samples) {
        var channel = api.createLocationalAudioChannel(UUID.randomUUID(), api.fromServerLevel(borya.level()),
            api.createPosition(borya.getX(), borya.getEyeY(), borya.getZ()));
        if (channel == null) return;
        channel.setCategory(CATEGORY);
        channel.setDistance(distance);
        var encoder = api.createEncoder();
        try {
            var player = api.createAudioPlayer(channel, encoder, samples);
            player.setOnStopped(encoder::close);
            player.startPlaying();
        } catch (RuntimeException error) {
            encoder.close();
            McFriend.LOGGER.warn("Could not play Borya's voice", error);
        }
    }
}
