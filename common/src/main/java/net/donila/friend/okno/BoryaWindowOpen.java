package net.donila.friend.okno;

import net.donila.friend.McFriend;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record BoryaWindowOpen() implements CustomPacketPayload {
    public static final Type<BoryaWindowOpen> TYPE = new Type(McFriend.id("borya_window_open"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BoryaWindowOpen> CODEC = StreamCodec.unit(new BoryaWindowOpen());

    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
