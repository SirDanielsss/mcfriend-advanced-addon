package net.donila.friend.okno;

import net.donila.friend.McFriend;
import net.donila.friend.net.CustomPayload;
import net.donila.friend.net.PacketCodec;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.nbt.NbtCompound;

public record SpeechHistoryPacket(NbtCompound data) implements CustomPayload {
    public static final CustomPayload.Id<SpeechHistoryPacket> TYPE = new CustomPayload.Id<>(McFriend.id("speech_history"));
    public static final PacketCodec<PacketByteBuf, SpeechHistoryPacket> CODEC = CustomPayload.codecOf(SpeechHistoryPacket::writePacket, SpeechHistoryPacket::readPacket);

    private void writePacket(PacketByteBuf buf) {
        buf.writeNbt(data);
    }

    public static SpeechHistoryPacket readPacket(PacketByteBuf buf) {
        return new SpeechHistoryPacket(buf.readNbt());
    }

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return TYPE;
    }
}