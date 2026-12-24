package net.donila.friend.okno;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record BoryaWindowWorld(int borya, List<BoryaWindowWorld.Piece> piece2, long[] byTake) implements CustomPacketPayload {
    public static final Type<BoryaWindowWorld> TYPE = new Type(McFriend.id("borya_window_world"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BoryaWindowWorld> CODEC = StreamCodec.of(BoryaWindowWorld::written2, BoryaWindowWorld::readIt);

    private static void written2(RegistryFriendlyByteBuf buf, BoryaWindowWorld m) {
        buf.writeVarInt(m.borya);
        buf.writeVarInt(m.piece2.size());

        for (BoryaWindowWorld.Piece toward : m.piece2) {
            buf.writeLong(toward.where);
            buf.writeByteArray(toward.block2);
            buf.writeByteArray(toward.sky);
            buf.writeByteArray(toward.lightN);
        }

        buf.writeVarInt(m.byTake.length);

        for (long where : m.byTake) {
            buf.writeLong(where);
        }
    }

    private static BoryaWindowWorld readIt(RegistryFriendlyByteBuf buf) {
        int borya = buf.readVarInt();
        int howMany = buf.readVarInt();
        List<BoryaWindowWorld.Piece> piece2 = new ArrayList<>(howMany);

        for (int i = 0; i < howMany; i++) {
            piece2.add(new BoryaWindowWorld.Piece(buf.readLong(), buf.readByteArray(), buf.readByteArray(), buf.readByteArray()));
        }

        long[] byTake = new long[buf.readVarInt()];

        for (int i = 0; i < byTake.length; i++) {
            byTake[i] = buf.readLong();
        }

        return new BoryaWindowWorld(borya, piece2, byTake);
    }

    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public record Piece(long where, byte[] block2, byte[] sky, byte[] lightN) {
    }
}
