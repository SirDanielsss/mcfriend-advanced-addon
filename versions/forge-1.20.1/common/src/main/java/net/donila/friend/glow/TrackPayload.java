package net.donila.friend.glow;

import net.donila.friend.McFriend;
import net.donila.friend.platform.Network;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record TrackPayload(int action, double x, double y, double z, boolean valid) implements Network.Payload {
    public static final int PASSIVE = 0;
    public static final int SEARCH_ON = 1;
    public static final int SEARCH_OFF = 2;
    public static final int SEARCH_FOUND = 3;
    public static final int POS = 4;

    public TrackPayload(int action) {
        this(action, 0.0, 0.0, 0.0, false);
    }

    public static final ResourceLocation ID = McFriend.id("track");
    public static final Network.Type<TrackPayload> TYPE = new Network.Type<>(TrackPayload.class, ID, TrackPayload::read);

    @Override
    public ResourceLocation id() {
        return ID;
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeByte(this.action);
        if (this.action == POS) {
            buf.writeBoolean(this.valid);
            if (this.valid) {
                buf.writeDouble(this.x);
                buf.writeDouble(this.y);
                buf.writeDouble(this.z);
            }
        }
    }

    public static TrackPayload read(FriendlyByteBuf buf) {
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
}
