/*
 * Порт 1.21.1 -> 1.16.5 (yarn): CustomPacketPayload/StreamCodec -> CustomPayload/PacketCodec (SPI Network).
 */
package net.donila.friend.okno;

import net.donila.friend.McFriend;
import net.donila.friend.net.CustomPayload;
import net.donila.friend.net.PacketCodec;
import net.minecraft.network.PacketByteBuf;

public record BoryaWindowOpen() implements CustomPayload {
    public static final CustomPayload.Id<BoryaWindowOpen> TYPE = new CustomPayload.Id<>(McFriend.id("borya_window_open"));
    public static final PacketCodec<PacketByteBuf, BoryaWindowOpen> CODEC = PacketCodec.unit(new BoryaWindowOpen());

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return TYPE;
    }
}