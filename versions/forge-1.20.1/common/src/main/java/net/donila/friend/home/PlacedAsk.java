package net.donila.friend.home;


import net.donila.friend.platform.Network;
import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
public record PlacedAsk(int radius) implements Network.Payload {
    public static final ResourceLocation ID = McFriend.id("placed_ask");
    public ResourceLocation id() {
        return ID;
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(this.radius);
    }

    public static PlacedAsk read(FriendlyByteBuf buf) {
        return new PlacedAsk(buf.readVarInt());
    }
}
