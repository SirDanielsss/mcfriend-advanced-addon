package net.donila.friend.skills;

import net.donila.friend.McFriend;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SkillEdit(CompoundTag data) implements CustomPacketPayload {
    public static final Type<SkillEdit> TYPE = new Type<>(McFriend.id("skills_edit"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SkillEdit> CODEC =
            StreamCodec.composite(ByteBufCodecs.COMPOUND_TAG, SkillEdit::data, SkillEdit::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
