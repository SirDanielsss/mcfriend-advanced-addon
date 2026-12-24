package net.donila.friend.debug;

import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record TraceMode(boolean on) implements CustomPacketPayload {
    public static final Type<TraceMode> TYPE = new Type(McFriend.id("trace_mode"));
    public static final StreamCodec<FriendlyByteBuf, TraceMode> CODEC = CustomPacketPayload.codec(TraceMode::write, TraceMode::read);

    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeBoolean(this.on);
    }

    private static TraceMode read(FriendlyByteBuf buf) {
        return new TraceMode(buf.readBoolean());
    }
}
