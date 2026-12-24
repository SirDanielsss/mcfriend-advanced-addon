package net.donila.friend.client;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Supplier;
import net.donila.friend.McFriend;
import net.donila.friend.platform.ClientOnly;
import net.donila.friend.tab.BoryaTab;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.PlayerSkin;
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

    private static Field skinField;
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
     * Поставщик скина у записи закрыт и задаётся только в конструкторе, поэтому подменяем его через поле.
     * Ищем по типу, а не по имени: имена в Fabric и Forge разные. Не вышло, значит остаётся голова по умолчанию.
     */
    private static void replaceSkin(PlayerInfo info) {
        try {
            if (skinField == null) {
                skinField = findSkinField();
            }
            PlayerSkin skin = new PlayerSkin(TEXTURE, null, null, null, PlayerSkin.Model.WIDE, true);
            Supplier<PlayerSkin> lookup = () -> skin;
            skinField.set(info, lookup);
        } catch (ReflectiveOperationException | RuntimeException e) {
            broken = true;
            McFriend.LOGGER.warn("Таб: не удалось подменить голову Бори, останется голова по умолчанию: {}", e.toString());
        }
    }

    private static Field findSkinField() throws NoSuchFieldException {
        for (Field field : PlayerInfo.class.getDeclaredFields()) {
            if (field.getType() == Supplier.class) {
                field.setAccessible(true);
                return field;
            }
        }
        throw new NoSuchFieldException("Supplier field in " + PlayerInfo.class.getName());
    }
}
