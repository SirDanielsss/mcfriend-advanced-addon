package net.donila.friend.wheel;

import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record WheelAsk(long look) implements CustomPacketPayload {
    public static final long NOWHERE = Long.MIN_VALUE;
    public static final Type<WheelAsk> TYPE = new Type(McFriend.id("wheel_ask"));
    public static final StreamCodec<FriendlyByteBuf, WheelAsk> CODEC = CustomPacketPayload.codec(WheelAsk::write, WheelAsk::read);

    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeLong(this.look);
    }

    private static WheelAsk read(FriendlyByteBuf buf) {
        return new WheelAsk(buf.readLong());
    }
}
