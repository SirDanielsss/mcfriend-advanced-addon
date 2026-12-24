package net.donila.friend.home;

import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record PlacedAsk(int radius) implements CustomPacketPayload {
    public static final Type<PlacedAsk> TYPE = new Type(McFriend.id("placed_ask"));
    public static final StreamCodec<FriendlyByteBuf, PlacedAsk> CODEC = CustomPacketPayload.codec(PlacedAsk::write, PlacedAsk::read);

    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeVarInt(this.radius);
    }

    private static PlacedAsk read(FriendlyByteBuf buf) {
        return new PlacedAsk(buf.readVarInt());
    }
}
