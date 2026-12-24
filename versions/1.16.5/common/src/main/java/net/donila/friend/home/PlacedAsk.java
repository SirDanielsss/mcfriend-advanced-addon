/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.home;

import net.donila.friend.McFriend;
import net.minecraft.network.PacketByteBuf;
import net.donila.friend.net.PacketCodec;
import net.donila.friend.net.CustomPayload;

public record PlacedAsk(int radius) implements CustomPayload
{
    public static final CustomPayload.Id<PlacedAsk> TYPE = new CustomPayload.Id(McFriend.id("placed_ask"));
    public static final PacketCodec<PacketByteBuf, PlacedAsk> CODEC = CustomPayload.codecOf(PlacedAsk::write, PlacedAsk::read);

    public CustomPayload.Id<? extends CustomPayload> getId() {
        return TYPE;
    }

    private void write(PacketByteBuf buf) {
        buf.writeVarInt(this.radius);
    }

    private static PlacedAsk read(PacketByteBuf buf) {
        return new PlacedAsk(buf.readVarInt());
    }
}

