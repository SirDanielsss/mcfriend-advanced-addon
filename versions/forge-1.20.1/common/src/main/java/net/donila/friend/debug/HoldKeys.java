package net.donila.friend.debug;


import net.donila.friend.platform.Network;
import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
public record HoldKeys(boolean forward, boolean sprint, boolean jump) implements Network.Payload {
    public static final ResourceLocation ID = McFriend.id("hold_keys");
    public ResourceLocation id() {
        return ID;
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeBoolean(this.forward);
        buf.writeBoolean(this.sprint);
        buf.writeBoolean(this.jump);
    }

    public static HoldKeys read(FriendlyByteBuf buf) {
        return new HoldKeys(buf.readBoolean(), buf.readBoolean(), buf.readBoolean());
    }
}
