package net.donila.friend.talk;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.platform.Platform;
import net.donila.friend.net.CustomPayload;
import net.donila.friend.net.PacketCodec;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Язык игрока для сервера: клиент присылает его при входе в мир и при каждой смене.
 *
 * <p>Язык хранится на каждого игрока отдельно (по UUID), общего «языка сервера» нет. Пока клиент ничего
 * не прислал, берётся русский: в 1.16.5 сервер язык из данных клиента не хранит. При выходе игрока запись убирается. Так в одном мире, в том числе по сети с гостями, у каждого свой язык.
 *
 * <p>Реплики Бори этим классом не переводятся: их текст идёт всем игрокам рядом сразу на всех языках с переводом
 * (см. {@link Bubble}). Здесь язык нужен там, где сервер сам пишет игроку: названия окон, ответы команд.
 */
public record PlayerLanguage(String language) implements CustomPayload {
    public static final CustomPayload.Id<PlayerLanguage> TYPE = new CustomPayload.Id<PlayerLanguage>(McFriend.id("player_language"));
    public static final PacketCodec<PacketByteBuf, PlayerLanguage> CODEC = CustomPayload.codecOf(PlayerLanguage::write, PlayerLanguage::read);
    private static final int MAX = 32;
    private static final String ALONG_DEFAULT = "ru_ru";
    private static final Map<UUID, String> LANGUAGE = new ConcurrentHashMap<>();

    public CustomPayload.Id<? extends CustomPayload> getId() {
        return TYPE;
    }

    private void write(PacketByteBuf buf) {
        buf.writeString(this.language, MAX);
    }

    private static PlayerLanguage read(PacketByteBuf buf) {
        return new PlayerLanguage(buf.readString(MAX));
    }

    public static void register() {
        Platform.get().network().c2s(TYPE, CODEC);
        Platform.get().network().onServer(TYPE, (packet, context) -> context.server().execute(() -> remember(context.player(), packet.language())));
        Platform.get().events().playerDisconnect((player, server) -> forgets(player.getUuid()));
    }

    private static void remember(ServerPlayerEntity player, String language) {
        if (player != null) {
            remember(player.getUuid(), player.getGameProfile().getName(), language);
        }
    }

    static void remember(UUID player, String name, String language) {
        if (player == null || language == null || language.isBlank()) {
            return;
        }

        if (!Language.validLocale(language)) {
            // Не похоже на локаль: прежний язык игрока остаётся, в память ничего не пишется.
            return;
        }

        String newName = language.trim().toLowerCase(Locale.ROOT);
        String wasThere = LANGUAGE.put(player, newName);
        if (!newName.equals(wasThere)) {
            McFriend.LOGGER.info("Боря: язык игрока {} — {}", name, newName);
        }
    }

    /** Забыть игрока (он вышел). */
    static void forgets(UUID player) {
        LANGUAGE.remove(player);
    }

    /** Код языка игрока; для неизвестного игрока и не-игрока — русский. */
    public static String code(PlayerEntity player) {
        return player == null ? ALONG_DEFAULT : code(player.getUuid());
    }

    public static String code(UUID player) {
        String code = player == null ? null : LANGUAGE.get(player);
        return code == null ? ALONG_DEFAULT : code;
    }

    public static boolean english2(PlayerEntity player) {
        return Language.english2(code(player));
    }

    public static boolean english2(UUID player) {
        return Language.english2(code(player));
    }

    /** Строка интерфейса на языке этого игрока. */
    public static String tr(PlayerEntity player, String russian) {
        return Language.translate(code(player), russian);
    }
}
