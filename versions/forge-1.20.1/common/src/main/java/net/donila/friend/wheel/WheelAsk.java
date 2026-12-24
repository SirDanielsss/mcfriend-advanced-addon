package net.donila.friend.wheel;


import net.donila.friend.platform.Network;
import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
public record WheelAsk(long look) implements Network.Payload {
    public static final long NOWHERE = Long.MIN_VALUE;
    public static final ResourceLocation ID = McFriend.id("wheel_ask");
    public ResourceLocation id() {
        return ID;
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeLong(this.look);
    }

    public static WheelAsk read(FriendlyByteBuf buf) {
        return new WheelAsk(buf.readLong());
    }
}
