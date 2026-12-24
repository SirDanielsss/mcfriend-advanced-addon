package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;
import net.donila.friend.platform.Platform;
import net.donila.friend.talk.Language;
import net.donila.friend.talk.PlayerLanguage;
import net.minecraft.client.Minecraft;

/** Язык клиента: ставит его для интерфейса и сообщает серверу при входе в мир и при смене. */
@ClientOnly
public final class ClientLanguage {
    private static String sent;
    private static Object world3;

    private ClientLanguage() {
    }

    public static void tick(Minecraft game) {
        // При инициализации клиента options ещё null, поэтому язык читаем на тике.
        if (game.options == null) {
            return;
        }

        String code = game.options.languageCode;
        Language.install(code);
        if (game.player == null || game.level == null) {
            world3 = null;
            sent = null;
        } else if ((world3 != game.level || !code.equals(sent)) && Platform.get().canSendToServer(PlayerLanguage.TYPE)) {
            world3 = game.level;
            sent = code;
            Platform.get().sendToServer(new PlayerLanguage(code));
        }
    }
}
