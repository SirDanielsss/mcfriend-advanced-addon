package net.donila.friend.entity;

import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record WorldLoaded() implements CustomPacketPayload {
    public static final Type<WorldLoaded> TYPE = new Type(McFriend.id("world_loaded"));
    public static final StreamCodec<FriendlyByteBuf, WorldLoaded> CODEC = CustomPacketPayload.codec(WorldLoaded::write, WorldLoaded::read);

    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buf) {
    }

    private static WorldLoaded read(FriendlyByteBuf buf) {
        return new WorldLoaded();
    }
}
