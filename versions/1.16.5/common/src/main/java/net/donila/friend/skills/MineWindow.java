/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.skills;

import net.donila.friend.McFriend;
import net.minecraft.network.PacketByteBuf;
import net.donila.friend.net.PacketCodec;
import net.donila.friend.net.CustomPayload;

public record MineWindow() implements CustomPayload
{
    public static final CustomPayload.Id<MineWindow> TYPE = new CustomPayload.Id(McFriend.id("mine_window_open"));
    public static final PacketCodec<PacketByteBuf, MineWindow> CODEC = CustomPayload.codecOf(MineWindow::write, MineWindow::read);

    public CustomPayload.Id<? extends CustomPayload> getId() {
        return TYPE;
    }

    private void write(PacketByteBuf buf) {
    }

    private static MineWindow read(PacketByteBuf buf) {
        return new MineWindow();
    }
}

