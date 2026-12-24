package net.donila.friend.fabric;

import net.donila.friend.client.McFriendClient;
import net.donila.friend.fabric.client.ReplayCamera;
import net.donila.friend.platform.Client;
import net.donila.friend.platform.Platform;
import net.fabricmc.api.ClientModInitializer;

/**
 * Fabric client entrypoint.
 *
 * <p>Runs the shared client initialisation and then the pieces that exist only on Fabric —
 * the client-side command lives here because no other loader has a client command API.
 */
public final class McFriendClientFabric implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        Client client = Platform.get().client();
        McFriendClient.init();
        net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback.EVENT.register((stack, context, flag, lines) ->
            net.donila.friend.module.exposure.ExposureModule.tooltip(stack, lines));
        ReplayCamera.init(client);
    }
}
