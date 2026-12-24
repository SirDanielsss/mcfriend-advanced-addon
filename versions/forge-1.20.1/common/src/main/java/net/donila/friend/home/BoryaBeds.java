package net.donila.friend.home;


import net.donila.friend.platform.Network;
import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
public record BoryaBeds(long[] heads) implements Network.Payload {
    public static final ResourceLocation ID = McFriend.id("borya_beds");
    public ResourceLocation id() {
        return ID;
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeLongArray(this.heads);
    }

    public static BoryaBeds read(FriendlyByteBuf buf) {
        return new BoryaBeds(buf.readLongArray());
    }
}
