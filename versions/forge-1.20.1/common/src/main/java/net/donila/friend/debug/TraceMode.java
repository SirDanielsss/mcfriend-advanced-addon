package net.donila.friend.debug;


import net.donila.friend.platform.Network;
import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
public record TraceMode(boolean on) implements Network.Payload {
    public static final ResourceLocation ID = McFriend.id("trace_mode");
    public ResourceLocation id() {
        return ID;
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeBoolean(this.on);
    }

    public static TraceMode read(FriendlyByteBuf buf) {
        return new TraceMode(buf.readBoolean());
    }
}
