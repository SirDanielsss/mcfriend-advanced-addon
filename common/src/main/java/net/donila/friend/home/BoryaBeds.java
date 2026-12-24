package net.donila.friend.home;

import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record BoryaBeds(long[] heads) implements CustomPacketPayload {
    public static final Type<BoryaBeds> TYPE = new Type(McFriend.id("borya_beds"));
    public static final StreamCodec<FriendlyByteBuf, BoryaBeds> CODEC = CustomPacketPayload.codec(BoryaBeds::write, BoryaBeds::read);

    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeLongArray(this.heads);
    }

    private static BoryaBeds read(FriendlyByteBuf buf) {
        return new BoryaBeds(buf.readLongArray());
    }
}
