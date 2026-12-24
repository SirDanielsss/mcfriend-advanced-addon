/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;

import net.donila.friend.McFriend;
import net.minecraft.network.PacketByteBuf;
import net.donila.friend.net.PacketCodec;
import net.donila.friend.net.CustomPayload;

public record WorldLoaded() implements CustomPayload
{
    public static final CustomPayload.Id<WorldLoaded> TYPE = new CustomPayload.Id(McFriend.id("world_loaded"));
    public static final PacketCodec<PacketByteBuf, WorldLoaded> CODEC = CustomPayload.codecOf(WorldLoaded::write, WorldLoaded::read);

    public CustomPayload.Id<? extends CustomPayload> getId() {
        return TYPE;
    }

    private void write(PacketByteBuf buf) {
    }

    private static WorldLoaded read(PacketByteBuf buf) {
        return new WorldLoaded();
    }
}

