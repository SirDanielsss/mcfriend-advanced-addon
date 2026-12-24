package net.donila.friend.entity;


import net.donila.friend.platform.Network;
import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
public record WorldLoaded() implements Network.Payload {
    public static final ResourceLocation ID = McFriend.id("world_loaded");
    public ResourceLocation id() {
        return ID;
    }

    public void write(FriendlyByteBuf buf) {
    }

    public static WorldLoaded read(FriendlyByteBuf buf) {
        return new WorldLoaded();
    }
}
