package net.donila.friend.forge;

import net.donila.friend.McFriend;
import net.donila.friend.client.McFriendClient;
import net.donila.friend.platform.Platform;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/** Forge 1.16.5 entrypoint: install the platform, then run the shared mod init. */
@Mod(McFriendForge.MOD_ID)
public final class McFriendForge {

    public static final String MOD_ID = "mcfriend";

    public McFriendForge() {
        Platform.install(new ForgePlatform());

        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ForgeRegistry.CONTAINERS.register(modBus);
        modBus.register(ForgeRegistry.INSTANCE);
        modBus.addListener(this::clientSetup);

        // Forge locks its registries before common setup, so the shared init has to run here;
        // everything it registers goes through DeferredRegister from this point on.
        new McFriend().onInitialize();
        net.donila.friend.module.WildlifeModule.registerDragonFire((type, callback) ->
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL, false,
                type.asSubclass(net.minecraftforge.eventbus.api.Event.class), callback::accept));

        // Container types sit in lazily initialised classes: their deferred entries must exist
        // before Forge fires the registry events, so pull those classes in now.
        warmUpContainers();
    }

    private void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            McFriendClient.init();
            ForgeReplayCamera.init();
        }));
    }

    private static void warmUpContainers() {
        String[] classes = {
                "net.donila.friend.entity.BoryaBag",
                "net.donila.friend.okno.BoryaWindow",
        };
        for (String name : classes) {
            try {
                Class.forName(name);
            } catch (Throwable ignored) {
                // a missing screen is not worth failing the whole mod over
            }
        }
    }
}
