package net.donila.friend.task;


import net.donila.friend.platform.Network;
import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
public record CraftingTableShow(boolean on, boolean furnace) implements Network.Payload {
    public static final ResourceLocation ID = McFriend.id("table_show");
    public ResourceLocation id() {
        return ID;
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeBoolean(this.on);
        buf.writeBoolean(this.furnace);
    }

    public static CraftingTableShow read(FriendlyByteBuf buf) {
        return new CraftingTableShow(buf.readBoolean(), buf.readBoolean());
    }
}
