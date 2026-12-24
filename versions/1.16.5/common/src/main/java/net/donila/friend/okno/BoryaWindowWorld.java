/*
 * Порт 1.21.1 -> 1.16.5 (yarn), сверено javap:
 * - CustomPacketPayload/StreamCodec/RegistryFriendlyByteBuf (1.21) -> модовые CustomPayload/PacketCodec
 *   и PacketByteBuf (транспорт через SPI Network, как в ОкноШахты).
 * - Кусок.блоки = байты ChunkSection.toPacket (1.16.5, без биомов); клиент читает ChunkSection.fromPacket.
 */
package net.donila.friend.okno;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.net.CustomPayload;
import net.donila.friend.net.PacketCodec;
import net.minecraft.network.PacketByteBuf;

public record BoryaWindowWorld(int borya, List<BoryaWindowWorld.Piece> piece2, long[] byTake) implements CustomPayload {
    public static final CustomPayload.Id<BoryaWindowWorld> TYPE = new CustomPayload.Id<>(McFriend.id("borya_window_world"));
    public static final PacketCodec<PacketByteBuf, BoryaWindowWorld> CODEC = CustomPayload.codecOf(BoryaWindowWorld::written2, BoryaWindowWorld::readIt);

    private void written2(PacketByteBuf buf) {
        buf.writeVarInt(this.borya);
        buf.writeVarInt(this.piece2.size());

        for (BoryaWindowWorld.Piece toward : this.piece2) {
            buf.writeLong(toward.where);
            buf.writeByteArray(toward.block2);
            buf.writeByteArray(toward.sky);
            buf.writeByteArray(toward.lightN);
        }

        buf.writeVarInt(this.byTake.length);

        for (long where : this.byTake) {
            buf.writeLong(where);
        }
    }

    private static BoryaWindowWorld readIt(PacketByteBuf buf) {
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

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return TYPE;
    }

    public record Piece(long where, byte[] block2, byte[] sky, byte[] lightN) {
    }
}