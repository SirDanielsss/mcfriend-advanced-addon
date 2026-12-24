/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.home;

import net.donila.friend.McFriend;
import net.minecraft.network.PacketByteBuf;
import net.donila.friend.net.PacketCodec;
import net.donila.friend.net.CustomPayload;

public record PlacedMarks(long[] cells) implements CustomPayload
{
    public static final CustomPayload.Id<PlacedMarks> TYPE = new CustomPayload.Id(McFriend.id("placed_marks"));
    public static final PacketCodec<PacketByteBuf, PlacedMarks> CODEC = CustomPayload.codecOf(PlacedMarks::write, PlacedMarks::read);

    public CustomPayload.Id<? extends CustomPayload> getId() {
        return TYPE;
    }

    private void write(PacketByteBuf buf) {
        buf.writeLongArray(this.cells);
    }

    private static PlacedMarks read(PacketByteBuf buf) {
        return new PlacedMarks(buf.readLongArray(null));
    }
}

