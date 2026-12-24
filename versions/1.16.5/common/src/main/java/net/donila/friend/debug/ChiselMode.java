/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import net.donila.friend.McFriend;
import net.minecraft.network.PacketByteBuf;
import net.donila.friend.net.PacketCodec;
import net.donila.friend.net.CustomPayload;

public record ChiselMode(boolean on) implements CustomPayload
{
    public static final CustomPayload.Id<ChiselMode> TYPE = new CustomPayload.Id(McFriend.id("chisel_mode"));
    public static final PacketCodec<PacketByteBuf, ChiselMode> CODEC = CustomPayload.codecOf(ChiselMode::write, ChiselMode::read);

    public CustomPayload.Id<? extends CustomPayload> getId() {
        return TYPE;
    }

    private void write(PacketByteBuf buf) {
        buf.writeBoolean(this.on);
    }

    private static ChiselMode read(PacketByteBuf buf) {
        return new ChiselMode(buf.readBoolean());
    }
}

