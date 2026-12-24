package net.donila.friend.talk;

import net.donila.friend.mind.Settings;
import net.donila.friend.platform.Platform;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/** Переключатель голосового ввода Бори: горячая клавиша или Shift+ПКМ по Боре. */
public final class VoiceInput {
    private VoiceInput() {
    }

    public static void register() {
        Platform.get().network().c2s(VoiceInputToggle.TYPE, VoiceInputToggle.CODEC);
        Platform.get().network().onServer(VoiceInputToggle.TYPE,
            (packet, context) -> context.server().execute(() -> toggle(context.player())));
    }

    public static boolean enabled() {
        return Settings.get().voiceInput;
    }

    public static boolean toggle(Player player) {
        Settings settings = Settings.get();
        settings.voiceInput = !settings.voiceInput;
        settings.save();
        if (player != null) {
            String key = settings.voiceInput ? "mcfriend.voice_input.on" : "mcfriend.voice_input.off";
            player.displayClientMessage(Component.translatable(key), true);
        }
        return settings.voiceInput;
    }
}
