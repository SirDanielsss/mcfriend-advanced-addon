/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.home;

import net.donila.friend.McFriend;
import net.minecraft.network.PacketByteBuf;
import net.donila.friend.net.PacketCodec;
import net.donila.friend.net.CustomPayload;

public record BoryaBeds(long[] heads) implements CustomPayload
{
    public static final CustomPayload.Id<BoryaBeds> TYPE = new CustomPayload.Id(McFriend.id("borya_beds"));
    public static final PacketCodec<PacketByteBuf, BoryaBeds> CODEC = CustomPayload.codecOf(BoryaBeds::write, BoryaBeds::read);

    public CustomPayload.Id<? extends CustomPayload> getId() {
        return TYPE;
    }

    private void write(PacketByteBuf buf) {
        buf.writeLongArray(this.heads);
    }

    private static BoryaBeds read(PacketByteBuf buf) {
        return new BoryaBeds(buf.readLongArray(null));
    }
}

