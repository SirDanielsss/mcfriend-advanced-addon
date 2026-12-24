package net.donila.friend.talk;


import net.donila.friend.platform.Network;
import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
public record CarrySpeech(String text, String mood) implements Network.Payload {
    public static final ResourceLocation ID = McFriend.id("carry_speech");
    public ResourceLocation id() {
        return ID;
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeUtf(text);
        buf.writeUtf(mood);
    }

    public static CarrySpeech read(FriendlyByteBuf buf) {
        return new CarrySpeech(buf.readUtf(32767), buf.readUtf(32767));
    }
}
