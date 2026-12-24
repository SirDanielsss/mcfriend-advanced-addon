package net.donila.friend.debug;


import net.donila.friend.platform.Network;
import net.donila.friend.McFriend;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
public record BoxReport(boolean hasA, BlockPos a, boolean hasB, BlockPos b) implements Network.Payload {
    public static final ResourceLocation ID = McFriend.id("box");
    public static BoxReport none() {
        return new BoxReport(false, BlockPos.ZERO, false, BlockPos.ZERO);
    }

    public ResourceLocation id() {
        return ID;
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeBoolean(this.hasA);
        buf.writeBlockPos(this.a);
        buf.writeBoolean(this.hasB);
        buf.writeBlockPos(this.b);
    }

    public static BoxReport read(FriendlyByteBuf buf) {
        return new BoxReport(buf.readBoolean(), buf.readBlockPos(), buf.readBoolean(), buf.readBlockPos());
    }
}
