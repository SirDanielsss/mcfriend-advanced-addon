package net.donila.friend.home;


import net.donila.friend.platform.Network;
import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
public record PlacedMarks(long[] cells) implements Network.Payload {
    public static final ResourceLocation ID = McFriend.id("placed_marks");
    public ResourceLocation id() {
        return ID;
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeLongArray(this.cells);
    }

    public static PlacedMarks read(FriendlyByteBuf buf) {
        return new PlacedMarks(buf.readLongArray());
    }
}
