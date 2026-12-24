package net.donila.friend.client;

import net.donila.friend.McFriend;
import net.donila.friend.platform.ClientOnly;
import net.donila.friend.settings.SettingsFile;
import net.minecraft.util.Identifier;

/**
 * Встроенные окрасы Бори. Выбор лежит только у клиента в
 * {@code config/mcfriend-client.properties} (ключ {@value #CONFIG_KEY}) и никуда не отправляется:
 * каждый игрок видит свой окрас на всех Борях у себя на экране.
 */
@ClientOnly
public enum BoryaSkin {
    BLACK("black", "mcfriend.skin.black"),
    GINGER("ginger", "mcfriend.skin.ginger"),
    SILVER("silver", "mcfriend.skin.silver"),
    CALICO("calico", "mcfriend.skin.calico"),
    SIAMESE("siamese", "mcfriend.skin.siamese"),
    TUXEDO("tuxedo", "mcfriend.skin.tuxedo");

    public static final String CONFIG_KEY = "borya.skin";

    private final String id;
    private final String translationKey;
    private final Identifier texture;
    private static BoryaSkin selected = BLACK;

    BoryaSkin(String id, String translationKey) {
        this.id = id;
        this.translationKey = translationKey;
        this.texture = McFriend.id("textures/entity/borya/" + id + ".png");
    }

    public String id() {
        return this.id;
    }

    public String translationKey() {
        return this.translationKey;
    }

    public Identifier texture() {
        return this.texture;
    }

    public static BoryaSkin selected() {
        return selected;
    }

    public static void load() {
        selected = byId(SettingsFile.client().get(CONFIG_KEY, BLACK.id));
    }

    /** Следующий окрас по кругу и запись в клиентский файл настроек. */
    public static BoryaSkin cycle() {
        BoryaSkin[] all = values();
        selected = all[(selected.ordinal() + 1) % all.length];
        SettingsFile.client().set(CONFIG_KEY, selected.id);
        return selected;
    }

    public static BoryaSkin byId(String id) {
        if (id == null) {
            return BLACK;
        }
        for (BoryaSkin skin : values()) {
            if (skin.id.equals(id)) {
                return skin;
            }
        }
        return BLACK;
    }
}
