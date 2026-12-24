/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import net.donila.friend.McFriend;
import net.minecraft.network.PacketByteBuf;
import net.donila.friend.net.PacketCodec;
import net.donila.friend.net.CustomPayload;

public record TraceMode(boolean on) implements CustomPayload
{
    public static final CustomPayload.Id<TraceMode> TYPE = new CustomPayload.Id(McFriend.id("trace_mode"));
    public static final PacketCodec<PacketByteBuf, TraceMode> CODEC = CustomPayload.codecOf(TraceMode::write, TraceMode::read);

    public CustomPayload.Id<? extends CustomPayload> getId() {
        return TYPE;
    }

    private void write(PacketByteBuf buf) {
        buf.writeBoolean(this.on);
    }

    private static TraceMode read(PacketByteBuf buf) {
        return new TraceMode(buf.readBoolean());
    }
}

