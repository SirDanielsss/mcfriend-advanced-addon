/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.talk;

import net.donila.friend.McFriend;
import net.minecraft.network.PacketByteBuf;
import net.donila.friend.net.PacketCodec;
import net.donila.friend.net.CustomPayload;

public record CarrySpeech(String text, String mood) implements CustomPayload
{
    public static final CustomPayload.Id<CarrySpeech> TYPE = new CustomPayload.Id(McFriend.id("carry_speech"));
    public static final PacketCodec<PacketByteBuf, CarrySpeech> CODEC = CustomPayload.codecOf(CarrySpeech::write, CarrySpeech::read);

    public CustomPayload.Id<? extends CustomPayload> getId() {
        return TYPE;
    }

    private void write(PacketByteBuf buf) {
        buf.writeString(text);
        buf.writeString(mood);
    }

    private static CarrySpeech read(PacketByteBuf buf) {
        return new CarrySpeech(buf.readString(32767), buf.readString(32767));
    }
}

