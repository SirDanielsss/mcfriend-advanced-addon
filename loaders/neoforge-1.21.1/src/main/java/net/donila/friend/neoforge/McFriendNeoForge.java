package net.donila.friend.neoforge;

import net.donila.friend.McFriend;
import net.donila.friend.module.emotecraft.EmotecraftBridge;
import net.donila.friend.talk.BoryaChat;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Точка входа NeoForge.
 *
 * <p>Порядок важен: сначала ставится платформа, чтобы общий код мог говорить с загрузчиком,
 * потом подключаются хуки загрузчика, и только затем {@link McFriend#init()} запускает общую
 * регистрацию. Сетевые каналы завершаются последними: общий код объявляет свои типы полезной
 * нагрузки во время инициализации.
 *
 * <p>Отличие от Forge — в способе доставки шины: NeoForge передаёт шину мода прямо в конструктор
 * мода, поэтому {@code FMLJavaModLoadingContext} не нужен.
 */
@Mod(McFriendNeoForge.MOD_ID)
public final class McFriendNeoForge {

    public static final String MOD_ID = "mcfriend";

    private static final Logger LOGGER = LoggerFactory.getLogger("mcfriend");

    public McFriendNeoForge(IEventBus modBus) {
        NeoPlatform platform = new NeoPlatform(modBus);
        net.donila.friend.platform.Platform.install(platform);

        NeoRegistry.init(modBus);
        NeoEvents.init();

        boolean client = FMLEnvironment.dist.isClient();
        if (client) {
            platform.installClient(NeoClient.install(modBus));
        }

        // Общий код строит свои типы сущностей во время инициализации; NeoForge терпит это только
        // на открытом реестре, а настоящие записи проигрываются на RegisterEvent.
        NeoRegistry.openRegistries();
        net.donila.friend.module.recovery.RecoveryModule.enablePlatform();
        net.donila.friend.task.TaczCombat.enableMagazineAccess();
        McFriend.init(() -> {
            EmotecraftBridge.register();
            net.donila.friend.module.voice.BoryaVoice.register();
        });
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (ServerChatEvent event) ->
            BoryaChat.onMessage(event.getPlayer(), event.getRawText()));
        if (platform.isModLoaded("plasmovoice")) {
            net.donila.friend.module.voice.McFriendPlasmoVoice.load();
        }
        modBus.addListener(TaczBoryaAmmoSlots::register);
        net.donila.friend.module.exposure.ExposureModule.register((type, callback) ->
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.NORMAL, false,
                type.asSubclass(net.neoforged.bus.api.Event.class), callback::accept), "neoforge");
        DelightInteraction.register();

        // Обработчики клиентских пакетов объявляются здесь, поэтому канал закрывается после них.
        if (client) {
            NeoClient.initSharedClient();
        }

        platform.neoNetwork().finish();

        LOGGER.info("mcfriend {} ready on NeoForge ({})", platform.modVersion(), FMLEnvironment.dist);
    }
}
