package net.donila.friend.talk;

import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ChatReply(String speaker, String text) implements CustomPacketPayload {
    public static final Type<ChatReply> TYPE = new Type<>(McFriend.id("chat_reply"));
    public static final StreamCodec<FriendlyByteBuf, ChatReply> CODEC = CustomPacketPayload.codec(ChatReply::write, ChatReply::read);

    @Override
    public Type<ChatReply> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buffer) {
        buffer.writeUtf(speaker, 256);
        buffer.writeUtf(text, 8192);
    }

    private static ChatReply read(FriendlyByteBuf buffer) {
        return new ChatReply(buffer.readUtf(256), buffer.readUtf(8192));
    }
}
