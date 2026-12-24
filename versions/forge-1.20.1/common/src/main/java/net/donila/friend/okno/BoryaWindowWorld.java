package net.donila.friend.okno;


import net.donila.friend.platform.Network;
import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
public record BoryaWindowWorld(int borya, List<BoryaWindowWorld.Piece> piece2, long[] byTake) implements Network.Payload {
    public static final ResourceLocation ID = McFriend.id("borya_window_world");
    public static void written2(FriendlyByteBuf buf, BoryaWindowWorld m) {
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

    public static BoryaWindowWorld readIt(FriendlyByteBuf buf) {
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

    public ResourceLocation id() {
        return ID;
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        written2(buf, this);
    }

    public record Piece(long where, byte[] block2, byte[] sky, byte[] lightN) {
    }
}
