package net.donila.friend.skills;

import net.donila.friend.McFriend;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SkillSnapshot(CompoundTag data) implements CustomPacketPayload {
    public static final Type<SkillSnapshot> TYPE = new Type<>(McFriend.id("skills_snapshot"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SkillSnapshot> CODEC =
            StreamCodec.composite(ByteBufCodecs.COMPOUND_TAG, SkillSnapshot::data, SkillSnapshot::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
