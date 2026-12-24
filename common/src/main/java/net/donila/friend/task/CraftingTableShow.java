package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record CraftingTableShow(boolean on, boolean furnace) implements CustomPacketPayload {
    public static final Type<CraftingTableShow> TYPE = new Type(McFriend.id("table_show"));
    public static final StreamCodec<FriendlyByteBuf, CraftingTableShow> CODEC = CustomPacketPayload.codec(CraftingTableShow::write, CraftingTableShow::read);

    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeBoolean(this.on);
        buf.writeBoolean(this.furnace);
    }

    private static CraftingTableShow read(FriendlyByteBuf buf) {
        return new CraftingTableShow(buf.readBoolean(), buf.readBoolean());
    }
}
