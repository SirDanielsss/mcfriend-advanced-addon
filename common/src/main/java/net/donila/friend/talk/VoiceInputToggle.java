package net.donila.friend.talk;

import net.donila.friend.McFriend;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record VoiceInputToggle() implements CustomPacketPayload {
    public static final Type<VoiceInputToggle> TYPE = new Type<>(McFriend.id("voice_input_toggle"));
    public static final StreamCodec<RegistryFriendlyByteBuf, VoiceInputToggle> CODEC = StreamCodec.unit(new VoiceInputToggle());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
