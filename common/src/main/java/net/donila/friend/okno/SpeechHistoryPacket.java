package net.donila.friend.okno;

import net.donila.friend.McFriend;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.nbt.CompoundTag;

public record SpeechHistoryPacket(CompoundTag data) implements CustomPacketPayload {
    public static final Type<SpeechHistoryPacket> TYPE = new Type(McFriend.id("speech_history"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SpeechHistoryPacket> CODEC = StreamCodec.of(SpeechHistoryPacket::writePacket, SpeechHistoryPacket::readPacket);

    public static void writePacket(RegistryFriendlyByteBuf buf, SpeechHistoryPacket packet) {
        buf.writeNbt(packet.data);
    }

    public static SpeechHistoryPacket readPacket(RegistryFriendlyByteBuf buf) {
        return new SpeechHistoryPacket(buf.readNbt());
    }

    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
