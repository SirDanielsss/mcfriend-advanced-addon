package net.donila.friend.tab;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.platform.Platform;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.Action;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.Entry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameType;

/**
 * Показывает Борю в списке игроков (Tab) как обычную запись.
 *
 * <p>Идея и исходный код: Megrmdir (обсуждение #79, issue #80). Здесь код переписан под нашу
 * платформу: события идут через {@link Platform}, а не через чужой API.
 *
 * <p>Сервер шлёт всем игрокам обычный пакет добавления игрока с UUID Бори и меткой
 * {@link #ICON_MARK} в профиле; по метке клиент (см. {@code BoryaTabIcon}) подменяет голову на лицо Бори.
 * Игрок без мода увидит запись «Borya» с головой по умолчанию.
 */
public final class BoryaTab {
    /** Свойство профиля, по которому клиент узнаёт запись Бори. */
    public static final String ICON_MARK = "mcfriend_icon";

    /** Имя профиля: латиницей, потому что у сервера нет переводов мода, а в профиле максимум 16 символов. */
    private static final String PROFILE_NAME = "Borya";

    /** Пинг в Tab: ноль рисуется как полная зелёная шкала. */
    private static final int LATENCY_MS = 0;

    /** Записи, которые уже показаны игрокам: нужны тем, кто зайдёт позже. */
    private static final Map<UUID, Entry> SHOWN = new LinkedHashMap<>();

    private static Field entriesField;
    private static boolean broken;

    private BoryaTab() {
    }

    public static void register() {
        Platform.get().events().entityLoad((entity, level) -> {
            if (entity instanceof BoryaEntity borya) {
                add(borya, level.getServer());
            }
        });
        Platform.get().events().entityUnload((entity, level) -> {
            if (entity instanceof BoryaEntity borya) {
                removeUnlessMoved(borya.getUUID(), level.getServer());
            }
        });
        Platform.get().events().playerJoin((player, server) -> {
            for (Entry entry : SHOWN.values()) {
                send(player, addPacket(entry));
            }
        });
        Platform.get().events().serverStopped(server -> SHOWN.clear());
    }

    private static void add(BoryaEntity borya, MinecraftServer server) {
        UUID id = borya.getUUID();
        // Уход.register отбрасывает Борю того, кто ушёл навсегда: такого в Tab показывать незачем.
        if (borya.isRemoved() || SHOWN.containsKey(id)) {
            return;
        }

        GameProfile profile = new GameProfile(id, PROFILE_NAME);
        profile.getProperties().put(ICON_MARK, new Property(ICON_MARK, "1"));
        // Имя берём компонентом: перевод «Боря»/«Borya» клиент сделает по своему языку.
        Entry entry = new Entry(id, profile, true, LATENCY_MS, GameType.SURVIVAL, borya.getName(), null);

        Packet<?> packet = addPacket(entry);
        if (packet == null) {
            return;
        }
        SHOWN.put(id, entry);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            send(player, packet);
        }
    }

    /**
     * При смене мира Боря выгружается в старом мире и загружается в новом, причём порядок событий
     * зависит от лоадера. Поэтому запись убираем только на следующем тике и только если Бори нигде нет.
     */
    private static void removeUnlessMoved(UUID id, MinecraftServer server) {
        server.execute(() -> {
            for (ServerLevel level : server.getAllLevels()) {
                Entity entity = level.getEntity(id);
                if (entity != null && !entity.isRemoved()) {
                    return;
                }
            }
            remove(id, server);
        });
    }

    private static void remove(UUID id, MinecraftServer server) {
        if (SHOWN.remove(id) == null) {
            return;
        }
        Packet<?> packet = new ClientboundPlayerInfoRemovePacket(List.of(id));
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            send(player, packet);
        }
    }

    private static void send(ServerPlayer player, Packet<?> packet) {
        if (packet != null && player.connection != null) {
            player.connection.send(packet);
        }
    }

    /**
     * Конструктор пакета с готовыми записями в игре закрыт (он принимает только настоящих игроков),
     * поэтому собираем пустой пакет и кладём запись в поле. Поле ищем по типу, а не по имени:
     * имена в Fabric и Forge разные. Если не вышло, Боря просто не появится в Tab, остальной мод не страдает.
     */
    private static Packet<?> addPacket(Entry entry) {
        if (broken) {
            return null;
        }
        try {
            EnumSet<Action> actions = EnumSet.of(
                Action.ADD_PLAYER, Action.UPDATE_LISTED, Action.UPDATE_LATENCY,
                Action.UPDATE_GAME_MODE, Action.UPDATE_DISPLAY_NAME
            );
            ClientboundPlayerInfoUpdatePacket packet =
                new ClientboundPlayerInfoUpdatePacket(actions, Collections.<ServerPlayer>emptyList());
            if (entriesField == null) {
                entriesField = findEntriesField();
            }
            entriesField.set(packet, List.of(entry));
            return packet;
        } catch (ReflectiveOperationException | RuntimeException e) {
            broken = true;
            McFriend.LOGGER.warn("Таб: не удалось собрать пакет записи Бори, в списке игроков его не будет: {}", e.toString());
            return null;
        }
    }

    private static Field findEntriesField() throws NoSuchFieldException {
        for (Field field : ClientboundPlayerInfoUpdatePacket.class.getDeclaredFields()) {
            if (field.getType() == List.class) {
                field.setAccessible(true);
                return field;
            }
        }
        throw new NoSuchFieldException("List field in " + ClientboundPlayerInfoUpdatePacket.class.getName());
    }
}
