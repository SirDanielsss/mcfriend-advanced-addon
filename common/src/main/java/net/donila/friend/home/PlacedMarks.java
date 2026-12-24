package net.donila.friend.home;

import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record PlacedMarks(long[] cells) implements CustomPacketPayload {
    public static final Type<PlacedMarks> TYPE = new Type(McFriend.id("placed_marks"));
    public static final StreamCodec<FriendlyByteBuf, PlacedMarks> CODEC = CustomPacketPayload.codec(PlacedMarks::write, PlacedMarks::read);

    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeLongArray(this.cells);
    }

    private static PlacedMarks read(FriendlyByteBuf buf) {
        return new PlacedMarks(buf.readLongArray());
    }
}
