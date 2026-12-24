/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.minecraft.network.PacketByteBuf;
import net.donila.friend.net.PacketCodec;
import net.donila.friend.net.CustomPayload;

public record CraftingTableShow(boolean on, boolean furnace) implements CustomPayload
{
    public static final CustomPayload.Id<CraftingTableShow> TYPE = new CustomPayload.Id(McFriend.id("table_show"));
    public static final PacketCodec<PacketByteBuf, CraftingTableShow> CODEC = CustomPayload.codecOf(CraftingTableShow::write, CraftingTableShow::read);

    public CustomPayload.Id<? extends CustomPayload> getId() {
        return TYPE;
    }

    private void write(PacketByteBuf buf) {
        buf.writeBoolean(this.on);
        buf.writeBoolean(this.furnace);
    }

    private static CraftingTableShow read(PacketByteBuf buf) {
        return new CraftingTableShow(buf.readBoolean(), buf.readBoolean());
    }
}

