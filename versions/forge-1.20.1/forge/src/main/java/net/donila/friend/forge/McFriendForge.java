package net.donila.friend.forge;

import net.donila.friend.McFriend;
import net.donila.friend.module.emotecraft.EmotecraftBridge;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Forge entrypoint.
 *
 * <p>Order matters: the platform is installed first so the shared code can talk to the
 * loader, then the loader hooks are wired, and only then {@link McFriend#init()} runs the
 * shared registration. The payload channel is built last because the shared code declares
 * its payload types while initialising.
 */
public final class McFriendForge {

    public static final String MOD_ID = "mcfriend";

    private static final Logger LOGGER = LoggerFactory.getLogger("mcfriend");

    private McFriendForge() {
    }

    static void initialize(IEventBus modBus) {
        ForgePlatform platform = new ForgePlatform();
        net.donila.friend.platform.Platform.install(platform);

        ForgeRegistry.init(modBus);
        ForgeEvents.init();

        boolean client = FMLEnvironment.dist == Dist.CLIENT;
        if (client) {
            platform.installClient(ForgeClient.install(modBus));
        }

        // The shared code builds its entity types while initialising; Forge only tolerates that
        // with the registry open, and the real entries are replayed during RegisterEvent.
        ForgeRegistry.openRegistries();
        McFriend.init(() -> {
            EmotecraftBridge.register();
            net.donila.friend.module.voice.BoryaVoice.register();
        });
        net.donila.friend.module.WildlifeModule.registerDragonFire((type, callback) ->
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL, false,
                type.asSubclass(net.minecraftforge.eventbus.api.Event.class), callback::accept));
        net.donila.friend.module.exposure.ExposureModule.register((type, callback) ->
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL, false,
                type.asSubclass(net.minecraftforge.eventbus.api.Event.class), callback::accept), "forge", net.minecraft.world.item.ItemStack::getTag);
        DelightInteraction.register();

        // Client-side payload handlers are declared here, so the channel must be built after it.
        if (client) {
            ForgeClient.initSharedClient();
        }

        platform.forgeNetwork().finish();

        LOGGER.info("mcfriend {} ready on Forge ({})", platform.modVersion(), FMLEnvironment.dist);
    }
}
