package net.donila.friend.okno;


import net.donila.friend.platform.Network;
import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.nbt.CompoundTag;

public record SpeechHistoryPacket(CompoundTag data) implements Network.Payload {
    public static final ResourceLocation ID = McFriend.id("speech_history");
    public static void writePacket(FriendlyByteBuf buf, SpeechHistoryPacket packet) {
        buf.writeNbt(packet.data);
    }

    public static SpeechHistoryPacket readPacket(FriendlyByteBuf buf) {
        return new SpeechHistoryPacket(buf.readNbt());
    }

    public ResourceLocation id() {
        return ID;
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        writePacket(buf, this);
    }
}
