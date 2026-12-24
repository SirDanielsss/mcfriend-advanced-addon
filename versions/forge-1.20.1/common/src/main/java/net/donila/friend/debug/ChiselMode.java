package net.donila.friend.debug;


import net.donila.friend.platform.Network;
import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
public record ChiselMode(boolean on) implements Network.Payload {
    public static final ResourceLocation ID = McFriend.id("chisel_mode");
    public ResourceLocation id() {
        return ID;
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeBoolean(this.on);
    }

    public static ChiselMode read(FriendlyByteBuf buf) {
        return new ChiselMode(buf.readBoolean());
    }
}
