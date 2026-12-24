package net.donila.friend.wheel;


import net.donila.friend.platform.Network;
import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
public record WheelPick(String choice, long bed) implements Network.Payload {
    public static final ResourceLocation ID = McFriend.id("wheel_pick");
    public ResourceLocation id() {
        return ID;
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeUtf(this.choice);
        buf.writeLong(this.bed);
    }

    public static WheelPick read(FriendlyByteBuf buf) {
        return new WheelPick(buf.readUtf(), buf.readLong());
    }
}
