/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import net.donila.friend.McFriend;
import net.minecraft.network.PacketByteBuf;
import net.donila.friend.net.PacketCodec;
import net.donila.friend.net.CustomPayload;

public record HoldKeys(boolean forward, boolean sprint, boolean jump) implements CustomPayload
{
    public static final CustomPayload.Id<HoldKeys> TYPE = new CustomPayload.Id(McFriend.id("hold_keys"));
    public static final PacketCodec<PacketByteBuf, HoldKeys> CODEC = CustomPayload.codecOf(HoldKeys::write, HoldKeys::read);

    public CustomPayload.Id<? extends CustomPayload> getId() {
        return TYPE;
    }

    private void write(PacketByteBuf buf) {
        buf.writeBoolean(this.forward);
        buf.writeBoolean(this.sprint);
        buf.writeBoolean(this.jump);
    }

    private static HoldKeys read(PacketByteBuf buf) {
        return new HoldKeys(buf.readBoolean(), buf.readBoolean(), buf.readBoolean());
    }
}

