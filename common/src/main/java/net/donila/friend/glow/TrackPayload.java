package net.donila.friend.glow;

import net.donila.friend.McFriend;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record TrackPayload(int action, double x, double y, double z, boolean valid) implements CustomPacketPayload {
    public static final int PASSIVE = 0;
    public static final int SEARCH_ON = 1;
    public static final int SEARCH_OFF = 2;
    public static final int SEARCH_FOUND = 3;
    public static final int POS = 4;

    public TrackPayload(int action) {
        this(action, 0.0, 0.0, 0.0, false);
    }

    public static final Type<TrackPayload> TYPE = new Type<>(McFriend.id("track"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TrackPayload> CODEC = StreamCodec.of(
        (buf, payload) -> {
            buf.writeByte(payload.action);
            if (payload.action == POS) {
                buf.writeBoolean(payload.valid);
                if (payload.valid) {
                    buf.writeDouble(payload.x);
                    buf.writeDouble(payload.y);
                    buf.writeDouble(payload.z);
                }
            }
        },
        buf -> {
            int action = buf.readUnsignedByte();
            if (action == POS) {
                boolean valid = buf.readBoolean();
                if (valid) {
                    return new TrackPayload(action, buf.readDouble(), buf.readDouble(), buf.readDouble(), true);
                }
                return new TrackPayload(action, 0.0, 0.0, 0.0, false);
            }
            return new TrackPayload(action);
        }
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
