package net.donila.friend.client;

import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.platform.ClientOnly;
import net.donila.friend.tab.BoryaTab;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.resources.ResourceLocation;

/**
 * Подменяет голову в Tab у записи Бори (см. {@link BoryaTab}) на его лицо.
 *
 * <p>Идея и исходный код: Megrmdir (обсуждение #79, issue #80); текстура его же.
 */
@ClientOnly
public final class BoryaTabIcon {
    private static final ResourceLocation TEXTURE = McFriend.id("textures/gui/borya_tab.png");

    /** Записи, у которых голова уже подменена; слабые ссылки, чтобы не держать записи ушедших игроков. */
    private static final Set<PlayerInfo> DONE = Collections.newSetFromMap(new WeakHashMap<>());

    private static Field texturesField;
    private static Field pendingField;
    private static boolean broken;

    private BoryaTabIcon() {
    }

    public static void tick(Minecraft game) {
        if (broken || game.getConnection() == null) {
            return;
        }
        for (PlayerInfo info : game.getConnection().getOnlinePlayers()) {
            if (!DONE.contains(info) && info.getProfile().getProperties().containsKey(BoryaTab.ICON_MARK)) {
                DONE.add(info);
                replaceSkin(info);
            }
        }
    }

    /**
     * В 1.20.1 скины записи лежат в закрытой таблице, а флаг «текстуры уже запрошены» не даёт игре
     * идти за скином Бори к серверу Mojang (его UUID там никто не знает). Ставим флаг и кладём свою текстуру.
     * Поля ищем по типу, а не по имени: имена в Forge и Fabric разные. Не вышло, значит остаётся голова по умолчанию.
     */
    @SuppressWarnings("unchecked")
    private static void replaceSkin(PlayerInfo info) {
        try {
            if (texturesField == null) {
                texturesField = findField(Map.class);
                pendingField = findField(boolean.class);
            }
            pendingField.setBoolean(info, true);
            ((Map<MinecraftProfileTexture.Type, ResourceLocation>) texturesField.get(info))
                .put(MinecraftProfileTexture.Type.SKIN, TEXTURE);
        } catch (ReflectiveOperationException | RuntimeException e) {
            broken = true;
            McFriend.LOGGER.warn("Таб: не удалось подменить голову Бори, останется голова по умолчанию: {}", e.toString());
        }
    }

    private static Field findField(Class<?> type) throws NoSuchFieldException {
        for (Field field : PlayerInfo.class.getDeclaredFields()) {
            if (field.getType() == type) {
                field.setAccessible(true);
                return field;
            }
        }
        throw new NoSuchFieldException(type.getName() + " field in " + PlayerInfo.class.getName());
    }
}
