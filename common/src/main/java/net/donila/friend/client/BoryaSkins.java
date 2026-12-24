package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;

import java.util.List;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.settings.SettingsFile;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * Встроенные окрасы Бори и выбор, который хранится только на клиенте.
 *
 * <p>Файл {@code config/mcfriend-client.properties}, ключ {@code borya.skin}. Значение — одно из
 * {@code black}, {@code ginger}, {@code silver}, {@code calico}, {@code siamese}, {@code tuxedo};
 * нет ключа или неизвестная строка — {@code black}. Так же пишет порт 1.16.5. На сервер выбор
 * не уходит: каждый игрок видит своего Борю в выбранном окрасе. Экран настроек и первое
 * знакомство этот класс только вызывают, сами экраны здесь не собираются.
 *
 * <p>{@link #set(int)} меняет выбор в памяти, и рендер подхватывает его на следующем кадре.
 * {@link #save()} записывает текущий выбор в файл строкой из списка выше.
 */
@ClientOnly
public final class BoryaSkins {
    public static final String CONFIG_KEY = "borya.skin";
    public static final int DEFAULT_ID = 0;

    private static final List<Skin> SKINS = List.of(
        skin(0, "black", "mcfriend.skin.black"),
        skin(1, "ginger", "mcfriend.skin.ginger"),
        skin(2, "silver", "mcfriend.skin.silver"),
        skin(3, "calico", "mcfriend.skin.calico"),
        skin(4, "siamese", "mcfriend.skin.siamese"),
        skin(5, "tuxedo", "mcfriend.skin.tuxedo")
    );
    private static final Map<String, Skin> BY_KEY = Map.of(
        SKINS.get(0).key(), SKINS.get(0),
        SKINS.get(1).key(), SKINS.get(1),
        SKINS.get(2).key(), SKINS.get(2),
        SKINS.get(3).key(), SKINS.get(3),
        SKINS.get(4).key(), SKINS.get(4),
        SKINS.get(5).key(), SKINS.get(5)
    );

    private static Skin selected;

    private BoryaSkins() {
    }

    /** Шесть окрасов, id 0…5, в этом порядке. */
    public static List<Skin> skins() {
        return SKINS;
    }

    /** Текущий окрас. Первый вызов читает файл настроек. */
    public static Skin get() {
        if (selected == null) {
            selected = stored();
        }
        return selected;
    }

    public static Skin byId(int id) {
        if (id < 0 || id >= SKINS.size()) {
            return SKINS.get(DEFAULT_ID);
        }
        return SKINS.get(id);
    }

    public static Skin byKey(String key) {
        if (key == null) {
            return SKINS.get(DEFAULT_ID);
        }
        Skin found = BY_KEY.get(key);
        return found == null ? SKINS.get(DEFAULT_ID) : found;
    }

    /** Меняет выбор в памяти. Файл не трогает — для этого {@link #save()}. */
    public static void set(int id) {
        set(byId(id));
    }

    /** Меняет выбор в памяти. Файл не трогает — для этого {@link #save()}. */
    public static void set(Skin skin) {
        selected = skin == null ? SKINS.get(DEFAULT_ID) : skin;
    }

    /** Пишет текущий выбор в {@code mcfriend-client.properties} как {@code black}…{@code tuxedo}. */
    public static void save() {
        SettingsFile.client().set(CONFIG_KEY, get().key());
    }

    /** Следующий окрас по кругу и сразу запись в клиентский файл. */
    public static Skin cycle() {
        Skin next = byId(get().id() + 1);
        set(next);
        save();
        return next;
    }

    private static Skin stored() {
        String raw = SettingsFile.client().get(CONFIG_KEY, SKINS.get(DEFAULT_ID).key());
        Skin found = raw == null ? null : BY_KEY.get(raw);
        if (found != null) {
            return found;
        }
        McFriend.LOGGER.warn("Unknown Borya skin '{}', using black", raw);
        return SKINS.get(DEFAULT_ID);
    }

    private static Skin skin(int id, String key, String translationKey) {
        return new Skin(id, key, translationKey, McFriend.id("textures/entity/skins/borya_" + key + ".png"));
    }

    public static final class Skin {
        private final int id;
        private final String key;
        private final String translationKey;
        private final ResourceLocation texture;

        private Skin(int id, String key, String translationKey, ResourceLocation texture) {
            this.id = id;
            this.key = key;
            this.translationKey = translationKey;
            this.texture = texture;
        }

        public int id() {
            return this.id;
        }

        public String key() {
            return this.key;
        }

        /** Ключ перевода названия, например {@code mcfriend.skin.black}. */
        public String translationKey() {
            return this.translationKey;
        }

        public Component name() {
            return Component.translatable(this.translationKey);
        }

        public ResourceLocation texture() {
            return this.texture;
        }
    }
}
