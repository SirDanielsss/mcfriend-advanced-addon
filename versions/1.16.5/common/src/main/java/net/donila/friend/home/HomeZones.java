/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.home;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.HomeMemory;
import net.minecraft.network.PacketByteBuf;
import net.donila.friend.net.PacketCodec;
import net.donila.friend.net.CustomPayload;

public record HomeZones(List<Zone> zones2) implements CustomPayload
{
    public static final CustomPayload.Id<HomeZones> TYPE = new CustomPayload.Id(McFriend.id("home_zones"));
    public static final PacketCodec<PacketByteBuf, HomeZones> CODEC = CustomPayload.codecOf(HomeZones::write, HomeZones::read);

    public static HomeZones from(List<HomeGuess.Score> scores) {
        return HomeZones.from(scores, null);
    }

    public static HomeZones from(List<HomeGuess.Score> scores, HomeMemory.Home home) {
        ArrayList<Zone> zones2 = new ArrayList<Zone>();
        for (HomeGuess.Score o : scores) {
            float[] x = new float[o.zones().x().length];
            float[] z = new float[x.length];
            for (int i = 0; i < x.length; ++i) {
                x[i] = (float)o.zones().x()[i];
                z[i] = (float)o.zones().z()[i];
            }
            zones2.add(new Zone(x, z, o.zones().lower(), o.zones().top(), (float)o.chance(), o.clue(), (float[])o.features().share().clone(), o.features().nature(), o.features().livedIn(), home != null && HomeGuess.inside(o.zones(), home.x(), home.z()) ? home.tier().ordinal() : -1));
        }
        return new HomeZones(zones2);
    }

    public CustomPayload.Id<? extends CustomPayload> getId() {
        return TYPE;
    }

    private void write(PacketByteBuf buf) {
        buf.writeVarInt(this.zones2.size());
        for (Zone z2 : this.zones2) {
            buf.writeVarInt(z2.x().length);
            for (int i = 0; i < z2.x().length; ++i) {
                buf.writeFloat(z2.x()[i]);
                buf.writeFloat(z2.z()[i]);
            }
            buf.writeVarInt(z2.lower());
            buf.writeVarInt(z2.top());
            buf.writeFloat(z2.chance());
            buf.writeVarInt(z2.clue());
            for (float share2 : z2.share()) {
                buf.writeFloat(share2);
            }
            buf.writeFloat(z2.nature());
            buf.writeFloat(z2.livedIn());
            buf.writeVarInt(z2.borya() + 1);
        }
    }

    private static HomeZones read(PacketByteBuf buf) {
        int howMany = buf.readVarInt();
        ArrayList<Zone> zones2 = new ArrayList<Zone>(howMany);
        for (int k = 0; k < howMany; ++k) {
            int n = buf.readVarInt();
            float[] x = new float[n];
            float[] z = new float[n];
            for (int i = 0; i < n; ++i) {
                x[i] = buf.readFloat();
                z[i] = buf.readFloat();
            }
            int lower = buf.readVarInt();
            int top = buf.readVarInt();
            float chance = buf.readFloat();
            int clue = buf.readVarInt();
            float[] share = new float[HomeGuess.Material.values().length];
            for (int i = 0; i < share.length; ++i) {
                share[i] = buf.readFloat();
            }
            float nature = buf.readFloat();
            float livedIn = buf.readFloat();
            zones2.add(new Zone(x, z, lower, top, chance, clue, share, nature, livedIn, buf.readVarInt() - 1));
        }
        return new HomeZones(zones2);
    }

    public record Zone(float[] x, float[] z, int lower, int top, float chance, int clue, float[] share, float nature, float livedIn, int borya) {
    }
}

