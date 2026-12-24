package net.donila.friend.mixin;

import net.donila.friend.module.pingwheel.PingWheelModule;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "nx.pingwheel.common.core.ServerCore", remap = false)
public abstract class PingWheelReceiver {
    // The packet reaches this factory only after Ping Wheel's validation, channel checks and rate limit.
    @Inject(method = "onPingLocation", at = @At(value = "INVOKE",
            target = "Lnx/pingwheel/common/network/PingLocationS2CPacket;fromClientPacket(Lnx/pingwheel/common/network/PingLocationC2SPacket;Ljava/util/UUID;)Lnx/pingwheel/common/network/PingLocationS2CPacket;"),
            require = 0, remap = false)
    private static void mcfriend$onPing(MinecraftServer server, ServerPlayer player, @Coerce Object packet,
                                        CallbackInfo callback) {
        server.execute(() -> PingWheelModule.receive(player, packet));
    }
}
